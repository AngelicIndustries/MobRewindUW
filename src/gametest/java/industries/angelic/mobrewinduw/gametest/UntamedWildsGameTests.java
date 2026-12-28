package industries.angelic.mobrewinduw.gametest;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;

import com.github.alexthe666.citadel.animation.AnimationHandler;

import industries.angelic.behavioral.entity.ItemMobSpawnEgg;
import industries.angelic.behavioral.gametest.CrowdCost;
import industries.angelic.behavioral.gametest.GameTest;
import industries.angelic.behavioral.gametest.TestContext;
import industries.angelic.behavioral.gametest.TestPlayer;
import industries.angelic.mobrewinduw.common.entity.EntityBear;
import industries.angelic.mobrewinduw.common.entity.EntityBigCat;
import industries.angelic.mobrewinduw.common.entity.EntityBlindBear;
import industries.angelic.mobrewinduw.common.entity.EntityCamel;
import industries.angelic.mobrewinduw.common.entity.EntityGiantSalamander;
import industries.angelic.mobrewinduw.common.entity.EntityHippo;
import industries.angelic.mobrewinduw.common.entity.EntityManatee;
import industries.angelic.mobrewinduw.common.entity.EntityUntamed;
import industries.angelic.mobrewinduw.common.entity.EntityWildebeest;
import industries.angelic.mobrewinduw.common.entity.Species;
import industries.angelic.mobrewinduw.common.entity.SpeciesPicker;
import industries.angelic.mobrewinduw.common.item.UWItems;
import industries.angelic.mobrewinduw.config.UWConfig;

/** What each animal is known for, saving, and what a crowd costs. */
public final class UntamedWildsGameTests {

    private static final int BLACK_BEAR = 0, BLIND = 1, CAVE_BEAR = 3, PANDA = 4, TIGER = 8, DROMEDARY = 1;

    private UntamedWildsGameTests() {}

    private static <E extends EntityUntamed> E spawn(TestContext t, Function<World, E> factory, int variant, double dx,
        double dz) {
        E mob = t.spawn(factory, dx, dz);
        mob.becomeSpecies(variant);
        t.always(
            "its brain runs",
            () -> !t.brain(mob)
                .hasFailed());
        t.always(
            "nothing but its motor moves it",
            () -> t.brain(mob)
                .foreignWrites() == 0);
        return mob;
    }

    /** A mix of its species, as a world has them. */
    private static <E extends EntityUntamed> Function<World, E> mixed(Function<World, E> factory) {
        return world -> {
            E mob = factory.apply(world);
            mob.becomeSpecies(
                mob.getRNG()
                    .nextInt(mob.allSpecies().length));
            return mob;
        };
    }

    @GameTest(timeout = 600, description = "a hungry cave bear hunts a cow and hits it")
    public static void hungryBearHunts(TestContext t) {
        EntityBear bear = spawn(t, EntityBear::new, CAVE_BEAR, 0, 0);
        EntityCow cow = t.spawn(EntityCow::new, 7, 0);
        bear.addHunger(-200);
        t.sequence()
            .waitUntil("it goes for the cow", () -> bear.getAttackTarget() == cow, 200)
            .waitUntil("it hits the cow", () -> cow.getHealth() < cow.getMaxHealth() || cow.isDead, 300)
            .succeed();
    }

    @GameTest(timeout = 300, description = "a bear's pound throws it forward at its target")
    public static void bearPoundLunges(TestContext t) {
        EntityBear bear = spawn(t, EntityBear::new, CAVE_BEAR, 0, 0);
        EntityCow cow = t.spawn(EntityCow::new, 12, 0);
        double[] step = new double[3];
        t.always("it is tracked", () -> {
            double dx = bear.posX - step[0], dz = bear.posZ - step[1];
            if (step[0] != 0) step[2] = Math.max(step[2], Math.sqrt(dx * dx + dz * dz));
            step[0] = bear.posX;
            step[1] = bear.posZ;
            return true;
        });
        t.sequence()
            .then(() -> bear.setAttackTarget(cow))
            .waitTicks(20)
            .then(() -> {
                step[2] = 0;
                AnimationHandler.INSTANCE.sendAnimationMessage(bear, EntityBear.ATTACK_POUND);
            })
            .waitTicks(16)
            .then(() -> t.check(step[2] > 0.33D, "it didn't lunge: its fastest step was " + step[2]))
            .succeed();
    }

    @GameTest(timeout = 500, description = "a manatee on dry land breathes air and takes no harm")
    public static void manateeOnLand(TestContext t) {
        EntityManatee manatee = t.spawn(EntityManatee::new, 0, 0);
        t.sequence()
            .waitTicks(400)
            .then(
                () -> t.check(
                    manatee.isEntityAlive() && manatee.getHealth() >= manatee.getMaxHealth(),
                    "it lost health on land: " + manatee.getHealth()))
            .succeed();
    }

    @GameTest(timeout = 20, description = "each spawn egg spawns the species it is named for, wherever it is used")
    public static void speciesEggs(TestContext t) {
        // Big cats in the arena's plains, where none of them lives, and bears below y 53 out of the sky, where a
        // natural spawn is always a blind bear.
        eggs(t, UWItems.BIG_CAT_SPAWN_EGG, EntityBigCat.SPECIES, EntityBigCat.class, "big_cat", 0);
        t.fill(-10, 3, -2, 10, 3, 6, Blocks.stone);
        eggs(t, UWItems.BEAR_SPAWN_EGG, EntityBear.SPECIES, EntityBear.class, "bear", 4);
        eggs(t, UWItems.MANATEE_SPAWN_EGG, EntityManatee.SPECIES, EntityManatee.class, "manatee", -4);
        eggs(
            t,
            UWItems.GIANT_SALAMANDER_SPAWN_EGG,
            EntityGiantSalamander.SPECIES,
            EntityGiantSalamander.class,
            "giant_salamander",
            -8);
        eggs(t, UWItems.WILDEBEEST_SPAWN_EGG, EntityWildebeest.SPECIES, EntityWildebeest.class, "wildebeest", -12);
        ItemStack hippo = new ItemStack(UWItems.HIPPO_SPAWN_EGG, 1, 0);
        t.check(
            hippo.getUnlocalizedName()
                .equals("item.spawn_egg_hippo"),
            "the hippo egg is named " + hippo.getUnlocalizedName());
        t.sequence()
            .succeed();
    }

    private static void eggs(TestContext t, Item item, Species[] species, Class<? extends EntityUntamed> type,
        String kind, double dz) {
        ItemMobSpawnEgg egg = (ItemMobSpawnEgg) item;
        for (int i = 0; i < species.length; i++) {
            ItemStack stack = new ItemStack(egg, 1, i);
            double x = t.x(2 * i - 8), y = t.y(0), z = t.z(dz);
            t.check(egg.spawn(t.world(), stack, x, y, z), kind + " egg " + i + " spawned nothing");
            EntityUntamed mob = nearest(t, type, x, y, z);
            t.check(
                mob != null && mob.getVariant() == i,
                kind + " egg " + i + " spawned " + (mob == null ? "nothing" : mob.getSpecies().name));
            String id = mob instanceof EntityBlindBear ? "blind_bear" : kind;
            t.check(("mobrewinduw." + id).equals(EntityList.getEntityString(mob)), "wrong entity id for " + id);
            t.check(
                stack.getUnlocalizedName()
                    .equals("item.spawn_egg_" + kind + "." + species[i].name),
                kind + " egg " + i + " is named " + stack.getUnlocalizedName());
        }
    }

    /** Whether an item of this kind lies within {@code range} of the entity. */
    private static boolean itemNear(TestContext t, Item item, Entity near, double range) {
        for (Object o : t.world()
            .getEntitiesWithinAABB(EntityItem.class, near.boundingBox.expand(range, range, range)))
            if (((EntityItem) o).getEntityItem()
                .getItem() == item) return true;
        return false;
    }

    /** Sets a game rule for the test, and puts it back after. */
    private static void gameRule(TestContext t, String rule, boolean value) {
        net.minecraft.world.GameRules rules = t.world()
            .getGameRules();
        String was = rules.getGameRuleStringValue(rule);
        t.onEnd(() -> rules.setOrCreateGameRule(rule, was));
        rules.setOrCreateGameRule(rule, Boolean.toString(value));
    }

    private static <E extends Entity> E nearest(TestContext t, Class<E> type, double x, double y, double z) {
        E best = null;
        for (Object o : t.world()
            .getEntitiesWithinAABB(type, AxisAlignedBB.getBoundingBox(x - 1, y - 1, z - 1, x + 1, y + 6, z + 1))) {
            E e = type.cast(o);
            if (best == null || e.getDistanceSq(x, y, z) < best.getDistanceSq(x, y, z)) best = e;
        }
        return best;
    }

    @GameTest(timeout = 100, description = "bears that spawn in a bamboo biome are pandas")
    public static void pandasOwnBamboo(TestContext t) {
        BiomeGenBase[] biomes = BiomeGenBase.getBiomeGenArray();
        // 255 in a chunk's biome array means not generated yet.
        int free = biomes.length - 2;
        while (free > 0 && biomes[free] != null) free--;
        int id = free;
        BiomeGenBase bamboo = new BiomeGenBase(id) {}.setBiomeName("Test Bamboo Forest");
        Chunk chunk = t.world()
            .getChunkFromBlockCoords((int) Math.floor(t.x(0)), (int) Math.floor(t.z(0)));
        byte[] saved = chunk.getBiomeArray()
            .clone();
        t.onEnd(() -> {
            System.arraycopy(saved, 0, chunk.getBiomeArray(), 0, saved.length);
            BiomeGenBase.getBiomeGenArray()[id] = null;
        });
        Arrays.fill(chunk.getBiomeArray(), (byte) id);
        t.check(
            t.world()
                .getBiomeGenForCoords((int) Math.floor(t.x(0)), (int) Math.floor(t.z(0))) == bamboo,
            "the biome didn't take");
        for (int i = 0; i < 10; i++) {
            EntityBear bear = new EntityBear(t.world());
            bear.setLocationAndAngles(t.x(0), t.y(0), t.z(0), 0, 0);
            bear.onSpawnWithEgg(null);
            t.check(bear.getVariant() == PANDA, "a " + bear.getSpecies().name + " came instead of a panda");
        }
        t.sequence()
            .succeed();
    }

    @GameTest(timeout = 20, description = "each group rolls from the column biome and keeps its first member's species")
    public static void speciesByColumn(TestContext t) {
        Chunk chunk = t.world()
            .getChunkFromBlockCoords((int) Math.floor(t.x(0)), (int) Math.floor(t.z(0)));
        byte[] saved = chunk.getBiomeArray()
            .clone();
        t.onEnd(() -> System.arraycopy(saved, 0, chunk.getBiomeArray(), 0, saved.length));
        Arrays.fill(chunk.getBiomeArray(), (byte) BiomeGenBase.savanna.biomeID);
        EntityBigCat cat = new EntityBigCat(t.world());
        cat.setLocationAndAngles(t.x(0), t.y(0), t.z(0), 0, 0);
        cat.getRNG()
            .setSeed(7L);
        IEntityLivingData pride = null;
        int lions = 0;
        for (int i = 0; i < 64; i++) {
            IEntityLivingData group = cat.onSpawnWithEgg(null);
            String name = cat.getSpecies().name;
            if (name.equals("lion")) {
                pride = group;
                lions++;
            } else t.check(name.equals("leopard"), "a savanna rolled " + name);
        }
        t.check(lions > 0 && lions < 64, "only one savanna species rolled");
        Arrays.fill(chunk.getBiomeArray(), (byte) BiomeGenBase.forest.biomeID);
        EntityBigCat other = new EntityBigCat(t.world());
        other.setLocationAndAngles(t.x(0), t.y(0), t.z(0), 0, 0);
        other.onSpawnWithEgg(pride);
        t.check(
            !other.isDead && other.getSpecies().name.equals("lion"),
            "the group changed species across the biome boundary");
        other.onSpawnWithEgg(null);
        t.check(other.getSpecies().name.equals("puma"), "a fresh group ignored the new biome");
        t.sequence()
            .succeed();
    }

    // Forge looks types up by id. Borrow them without registering a new biome or changing the dictionary.
    private static BiomeGenBase biome(BiomeGenBase like, String name, float temperature, float rain) {
        BiomeGenBase biome = new BiomeGenBase(like.biomeID, false) {};
        biome.biomeName = name;
        biome.temperature = temperature;
        biome.rainfall = rain;
        return biome;
    }

    private static void choices(TestContext t, BiomeGenBase biome, Species[] kind, String... expected) {
        List<String> names = new ArrayList<>();
        for (Species species : SpeciesPicker.matching(kind, biome)) names.add(species.name);
        t.check(
            names.equals(Arrays.asList(expected)),
            biome.biomeName + " gave " + names + ", expected " + Arrays.toString(expected));
    }

    @GameTest(timeout = 20, description = "savannas, wet forests and bamboo take precedence over generic forest tags")
    public static void tropicalSpecies(TestContext t) {
        for (BiomeGenBase savanna : new BiomeGenBase[] { BiomeGenBase.savanna,
            biome(BiomeGenBase.forest, "Baobab Savanna", 2, 0.35F), biome(BiomeGenBase.forest, "Dry Bushland", 1.5F, 0),
            biome(BiomeGenBase.forest, "Scrub", 1.2F, 0.1F) }) {
            choices(t, savanna, EntityBigCat.SPECIES, "leopard", "lion");
            choices(t, savanna, EntityBear.SPECIES);
            choices(t, savanna, EntityHippo.SPECIES, "common");
        }
        for (BiomeGenBase jungle : new BiomeGenBase[] { BiomeGenBase.jungleEdge,
            biome(BiomeGenBase.forest, "Rainforest", 0.95F, 0.9F),
            biome(BiomeGenBase.savanna, "Watery Wilds", 1.1F, 0.45F),
            biome(BiomeGenBase.forest, "Lowland", 1.1F, 0.95F) }) {
            choices(t, jungle, EntityBigCat.SPECIES, "jaguar", "leopard", "tiger");
            choices(t, jungle, EntityBear.SPECIES, "panda", "sun");
        }
        choices(t, biome(BiomeGenBase.savanna, "Watery Wilds", 1.1F, 0.45F), EntityHippo.SPECIES, "common");
        choices(
            t,
            biome(BiomeGenBase.savanna, "Floodplain", 1.1F, 0.95F),
            EntityBigCat.SPECIES,
            "jaguar",
            "leopard",
            "tiger");
        BiomeGenBase bamboo = biome(BiomeGenBase.extremeHills, "Bamboo Basin", 1.1F, 0.45F);
        choices(t, bamboo, EntityBigCat.SPECIES, "tiger");
        choices(t, bamboo, EntityBear.SPECIES, "panda");
        t.sequence()
            .succeed();
    }

    @GameTest(timeout = 20, description = "forests, taiga, snowy mountains and deserts get their own species")
    public static void forestMountainAndDesertSpecies(TestContext t) {
        choices(t, BiomeGenBase.forest, EntityBigCat.SPECIES, "puma");
        choices(t, BiomeGenBase.forest, EntityBear.SPECIES, "black");
        choices(t, BiomeGenBase.extremeHills, EntityBigCat.SPECIES, "puma");
        choices(t, BiomeGenBase.extremeHills, EntityBear.SPECIES, "brown", "cave", "spectacled");
        choices(t, BiomeGenBase.iceMountains, EntityBigCat.SPECIES, "snow_leopard");
        BiomeGenBase peaks = biome(BiomeGenBase.extremeHills, "High Crags", 0.05F, 0.72F);
        choices(t, peaks, EntityBigCat.SPECIES, "snow_leopard");
        choices(t, peaks, EntityBear.SPECIES, "polar");
        BiomeGenBase taiga = biome(BiomeGenBase.forest, "Boreal Taiga", 0.5F, 0.4F);
        choices(t, taiga, EntityBear.SPECIES, "black", "brown", "cave");
        choices(t, taiga, EntityBigCat.SPECIES, "cave_lion", "leopard", "puma", "sabertooth", "snow_leopard", "tiger");
        choices(t, BiomeGenBase.coldTaiga, EntityBear.SPECIES, "polar");
        choices(t, biome(BiomeGenBase.forest, "Eucalyptus Forest", 1, 0.6F), EntityBigCat.SPECIES, "marsupial_lion");
        choices(t, BiomeGenBase.mesa, EntityCamel.SPECIES);
        choices(t, BiomeGenBase.icePlains, EntityCamel.SPECIES);
        choices(t, BiomeGenBase.desert, EntityCamel.SPECIES, "dromedary", "wild_bactrian");
        choices(
            t,
            biome(BiomeGenBase.plains, "Desert Dunes", 1.1F, 0.45F),
            EntityCamel.SPECIES,
            "dromedary",
            "wild_bactrian");
        choices(
            t,
            biome(BiomeGenBase.desert, "Salt Flats", 1.1F, 0.45F),
            EntityCamel.SPECIES,
            "bactrian",
            "dromedary",
            "wild_bactrian");
        choices(t, biome(BiomeGenBase.plains, "Wasteland", 0.6F, 0.05F), EntityCamel.SPECIES, "bactrian");
        t.sequence()
            .succeed();
    }

    @GameTest(timeout = 20, description = "an exact biome override takes priority per kind, even over bamboo")
    public static void speciesOverrides(TestContext t) {
        String[] saved = UWConfig.speciesOverrides;
        t.onEnd(() -> {
            UWConfig.speciesOverrides = saved;
            SpeciesPicker.loadOverrides();
        });
        UWConfig.speciesOverrides = new String[] { " Test Bamboo = lion, leopard, lion, brown", "Plains=blind",
            "Forest=lion,black,wildebeest.black,dugong,japanese" };
        SpeciesPicker.loadOverrides();
        BiomeGenBase bamboo = biome(BiomeGenBase.forest, "Test Bamboo", 0.9F, 0.9F);
        choices(t, bamboo, EntityBear.SPECIES, "brown");
        choices(t, bamboo, EntityBigCat.SPECIES, "leopard", "lion");
        choices(t, BiomeGenBase.plains, EntityBear.SPECIES);
        choices(t, BiomeGenBase.forest, EntityBear.SPECIES, "black");
        choices(t, BiomeGenBase.forest, EntityBigCat.SPECIES, "lion");
        choices(t, BiomeGenBase.forest, EntityWildebeest.SPECIES, "black");
        choices(t, BiomeGenBase.forest, EntityManatee.SPECIES, "dugong");
        choices(t, BiomeGenBase.forest, EntityGiantSalamander.SPECIES, "japanese");
        choices(t, BiomeGenBase.birchForest, EntityBigCat.SPECIES, "puma");
        t.sequence()
            .succeed();
    }

    @GameTest(timeout = 20, description = "blind bears need a dark cave under deep cover at any height")
    public static void blindBearsLiveUnderground(TestContext t) {
        for (int y : new int[] { 0, 160 - (int) t.y(0) }) {
            t.fill(-2, y - 1, -2, 2, y + 3, 2, Blocks.stone);
            t.fill(-1, y, -1, 1, y + 2, 1, Blocks.air);
            EntityBlindBear shallow = new EntityBlindBear(t.world());
            shallow.setLocationAndAngles(t.x(0), t.y(y), t.z(0), 0, 0);
            t.check(!shallow.getCanSpawnHere(), "a thin roof counts as a cave");
            shallow.onSpawnWithEgg(null);
            t.check(shallow.isDead, "world generation could put one under a thin roof");
            t.fill(0, y + 4, 0, 0, y + 10, 0, Blocks.stone);
            EntityBlindBear cave = new EntityBlindBear(t.world());
            cave.setLocationAndAngles(t.x(0), t.y(y), t.z(0), 0, 0);
            t.check(cave.getCanSpawnHere(), "it may not spawn in a dark cave at " + t.y(y));
            cave.onSpawnWithEgg(null);
            t.check(cave.getVariant() == BLIND && !cave.isDead, "it isn't a living blind bear in the cave");
            t.setBlock(1, y + 1, 0, Blocks.glowstone);
            t.check(!cave.getCanSpawnHere(), "it may spawn in a lit cave");
            t.fill(-2, y - 1, -2, 2, y + 10, 2, Blocks.air);
            if (y == 0) t.fill(-2, -1, -2, 2, -1, 2, Blocks.grass);
        }
        EntityBlindBear open = new EntityBlindBear(t.world());
        open.setLocationAndAngles(t.x(10), t.y(0), t.z(10), 0, 0);
        t.check(!open.getCanSpawnHere(), "it may spawn under the sky");
        open.onSpawnWithEgg(null);
        t.check(open.isDead, "world generation could put one under the sky");
        // Ordinary bears are never blind, wherever they come.
        for (int i = 0; i < 20; i++) {
            EntityBear bear = new EntityBear(t.world());
            bear.setLocationAndAngles(t.x(0), t.y(0), t.z(0), 0, 0);
            bear.onSpawnWithEgg(null);
            t.check(bear.getVariant() != BLIND, "an ordinary bear came out blind");
        }
        t.check(new EntityBear(t.world()) {

            {
                setLocationAndAngles(t.x(10), t.y(0), t.z(10), 0, 0);
            }
        }.getCanSpawnHere(), "a bear may not spawn on grass in daylight");
        t.sequence()
            .succeed();
    }

    @GameTest(timeout = 20, description = "outside the configured dimensions nothing spawns but from an egg")
    public static void spawnsKeepToTheOverworld(TestContext t) {
        int[] dimensions = UWConfig.spawnDimensions;
        t.onEnd(() -> UWConfig.spawnDimensions = dimensions);
        UWConfig.spawnDimensions = new int[] { 7 };
        EntityBear bear = new EntityBear(t.world());
        bear.setLocationAndAngles(t.x(0), t.y(0), t.z(0), 0, 0);
        t.check(!bear.getCanSpawnHere(), "it may spawn in another dimension");
        bear.onSpawnWithEgg(null);
        t.check(bear.isDead, "world generation could put one in another dimension");
        ItemMobSpawnEgg egg = (ItemMobSpawnEgg) UWItems.BEAR_SPAWN_EGG;
        t.check(egg.spawn(t.world(), new ItemStack(egg, 1, 0), t.x(4), t.y(0), t.z(0)), "the egg spawned nothing");
        EntityBear hatched = nearest(t, EntityBear.class, t.x(4), t.y(0), t.z(0));
        t.check(hatched != null && !hatched.isDead, "the egg's bear didn't stay");
        t.sequence()
            .succeed();
    }

    @GameTest(timeout = 20, description = "species keep to their biomes: no camels in mesas, no black bears in jungles")
    public static void speciesKeepToTheirBiomes(TestContext t) {
        t.check(!EntityCamel.SPECIES[DROMEDARY].livesIn(BiomeGenBase.mesa), "dromedaries live in mesas");
        t.check(EntityCamel.SPECIES[DROMEDARY].livesIn(BiomeGenBase.desert), "dromedaries don't live in deserts");
        t.check(!EntityBear.SPECIES[BLACK_BEAR].livesIn(BiomeGenBase.jungleEdge), "black bears live in jungle edges");
        t.check(EntityBear.SPECIES[BLACK_BEAR].livesIn(BiomeGenBase.forest), "black bears don't live in forests");
        t.check(EntityBear.SPECIES[PANDA].livesIn(BiomeGenBase.jungle), "pandas don't live in jungles");
        t.sequence()
            .succeed();
    }

    @GameTest(timeout = 40, description = "a badly hurt bear hits 3 harder, not more than twice as hard")
    public static void bearserkAddsThree(TestContext t) {
        // A player in range, so it doesn't rest as an idle mob far from everyone does.
        TestPlayer player = t.player("Hunter", -6, 0)
            .undying();
        EntityBear bear = spawn(t, EntityBear::new, CAVE_BEAR, 0, 0);
        double normal = bear.getEntityAttribute(SharedMonsterAttributes.attackDamage)
            .getAttributeValue();
        t.sequence()
            .waitTicks(2)
            .then(() -> {
                player.attack(bear);
                bear.setHealth(bear.getMaxHealth() / 3);
            })
            .waitTicks(2)
            .then(() -> {
                double hurt = bear.getEntityAttribute(SharedMonsterAttributes.attackDamage)
                    .getAttributeValue();
                t.check(Math.abs(hurt - normal - 3) < 0.01, "it hits for " + hurt + " against " + normal);
            })
            .succeed();
    }

    @GameTest(timeout = 1300, description = "a hungry bear raids a chest: it throws out the stone and eats the apples")
    public static void bearRaidsChest(TestContext t) {
        // A cave bear, which a player doesn't scare off, hungry for the chest but not for the player; the player keeps
        // it from resting as idle mobs far from everyone do.
        t.player("Keeper", -10, 0)
            .undying()
            .sneak(true);
        gameRule(t, "mobGriefing", true);
        EntityBear bear = spawn(t, EntityBear::new, CAVE_BEAR, 0, 0);
        bear.addHunger(-29);
        bear.forceSleep = -2000;
        t.setBlock(4, 0, 0, Blocks.chest);
        IInventory chest = (IInventory) t.world()
            .getTileEntity((int) Math.floor(t.x(4)), (int) Math.floor(t.y(0)), (int) Math.floor(t.z(0)));
        chest.setInventorySlotContents(0, new ItemStack(Blocks.cobblestone));
        chest.setInventorySlotContents(1, new ItemStack(Items.apple, 3));
        t.sequence()
            .waitUntil("the stone is thrown out", () -> chest.getStackInSlot(0) == null, 1100)
            .waitUntil(
                "it eats an apple",
                () -> chest.getStackInSlot(1) == null || chest.getStackInSlot(1).stackSize < 3,
                150)
            .then(() -> t.check(itemNear(t, Item.getItemFromBlock(Blocks.cobblestone), bear, 6), "the stone vanished"))
            .succeed();
    }

    @GameTest(timeout = 300, description = "a tiger losing a fight breaks off and backs away")
    public static void hurtTigerRetreats(TestContext t) {
        TestPlayer player = t.player("Hunter", 0, 0)
            .undying();
        EntityBigCat tiger = spawn(t, EntityBigCat::new, TIGER, 4, 0);
        t.sequence()
            .waitTicks(2)
            .then(() -> player.attack(tiger))
            .waitUntil("it fights back", () -> tiger.getAttackTarget() == player.entity(), 40)
            .then(() -> tiger.setHealth(tiger.getMaxHealth() * 0.3F))
            .waitUntil("it gives up", () -> tiger.getAttackTarget() == null, 40)
            .waitUntil("it backs away", () -> player.distanceTo(tiger) > 9, 200)
            .succeed();
    }

    @GameTest(timeout = 300, description = "camels with a calf leave a healthy player be, even when the calf is hit")
    public static void camelHerdTolerates(TestContext t) {
        TestPlayer player = t.player("Tourist", 0, 0)
            .undying();
        EntityCamel calf = spawn(t, EntityCamel::new, DROMEDARY, 3, 0);
        calf.setGrowingAge(-24000);
        EntityCamel mother = spawn(t, EntityCamel::new, DROMEDARY, 4, 2);
        EntityCamel other = spawn(t, EntityCamel::new, DROMEDARY, 4, -2);
        t.always(
            "no adult goes for the player",
            () -> mother.getAttackTarget() != player.entity() && other.getAttackTarget() != player.entity());
        t.sequence()
            .waitTicks(100)
            .then(() -> player.attack(calf))
            .waitTicks(100)
            .succeed();
    }

    @GameTest(timeout = 1500, description = "a camel left with a player spits at them about every 20 seconds")
    public static void camelSpitsOften(TestContext t) {
        t.player("Tourist", 0, 0)
            .undying();
        // Penned, so it can't wander out of range of the player.
        // One high: a fence holds it, and still lets it see over.
        t.fill(1, 0, -3, 7, 0, 3, Blocks.fence);
        t.fill(2, 0, -2, 6, 0, 2, Blocks.air);
        EntityCamel camel = spawn(t, EntityCamel::new, DROMEDARY, 4, 0);
        int[] spits = new int[1];
        boolean[] spitting = new boolean[1];
        t.always("count", () -> {
            boolean now = camel.getAnimation() == EntityCamel.ATTACK_SPIT;
            if (now && !spitting[0]) spits[0]++;
            spitting[0] = now;
            return true;
        });
        t.sequence()
            .waitUntil("it spits", () -> spits[0] >= 1, 600)
            .waitUntil("it spits again", () -> spits[0] >= 2, 850)
            .succeed();
    }

    @GameTest(timeout = 700, description = "a resting hippo ashore goes back to the water instead of sleeping on land")
    public static void restingHippoWallows(TestContext t) {
        EntityHippo hippo = pond(t);
        hippo.setPosition(t.x(10), t.y(3), t.z(0));
        // Past its first active spell: it rests now.
        hippo.ticksExisted = 5000;
        t.always("it never sleeps ashore", () -> !hippo.isSleeping() || hippo.isInWater());
        t.sequence()
            .waitTicks(2)
            .then(() -> t.check(!hippo.isActive(), "it is awake by the hour"))
            .waitUntil("it is in the water", hippo::isInWater, 600)
            .succeed();
    }

    @GameTest(timeout = 400, description = "a resting hippo still goes for a player swimming in its pond")
    public static void restingHippoDefends(TestContext t) {
        EntityHippo hippo = pond(t);
        hippo.ticksExisted = 5000;
        hippo.forceSleep = 100;
        TestPlayer player = t.player("Swimmer", -2, 0)
            .undying();
        t.sequence()
            .waitUntil("it goes for the player", () -> hippo.getAttackTarget() == player.entity(), 300)
            .succeed();
    }

    @GameTest(timeout = 500, description = "a hippo smashes the boat of a player rowing in its pond into planks")
    public static void hippoSmashesBoats(TestContext t) {
        gameRule(t, "doEntityDrops", true);
        EntityHippo hippo = pond(t);
        EntityBoat boat = new EntityBoat(t.world(), t.x(-2), t.y(2), t.z(0));
        t.world()
            .spawnEntityInWorld(boat);
        TestPlayer player = t.player("Rower", -2, 0)
            .undying();
        t.sequence()
            .waitTicks(5)
            .then(() -> player.ride(boat))
            .waitUntil("the boat breaks", () -> boat.isDead, 450)
            .waitTicks(10)
            .then(() -> {
                // The rower may have picked the pieces up already.
                Item planks = Item.getItemFromBlock(Blocks.planks);
                boolean pieces = player.entity().inventory.hasItem(planks) || itemNear(t, planks, boat, 6);
                t.check(pieces, "no planks came of it");
                t.check(!player.entity().inventory.hasItem(Items.boat), "the boat dropped whole");
            })
            .succeed();
    }

    @GameTest(
        timeout = 20,
        description = "wild animals refuse leads, pick-block gives their own species' egg, and they go by their species' name")
    public static void smallRules(TestContext t) {
        EntityBigCat tiger = spawn(t, EntityBigCat::new, TIGER, 0, 0);
        t.check(!tiger.allowLeashing(), "it takes a lead");
        ItemStack picked = tiger.getPickedResult(null);
        t.check(
            picked.getItem() == UWItems.BIG_CAT_SPAWN_EGG && picked.getItemDamage() == TIGER,
            "pick-block gave " + picked);
        t.check("Tiger".equals(tiger.getCommandSenderName()), "a tiger is called " + tiger.getCommandSenderName());
        EntityBear panda = spawn(t, EntityBear::new, PANDA, 3, 0);
        t.check(
            "Giant Panda".equals(panda.getCommandSenderName()),
            "a panda is called " + panda.getCommandSenderName());
        EntityBlindBear blind = spawn(t, EntityBlindBear::new, BLIND, -3, 0);
        t.check(
            "Blind Cave Bear".equals(blind.getCommandSenderName()),
            "a blind bear is called " + blind.getCommandSenderName());
        EntityHippo hippo = spawn(t, EntityHippo::new, 0, 0, 3);
        t.check("Hippo".equals(hippo.getCommandSenderName()), "a hippo is called " + hippo.getCommandSenderName());
        panda.setCustomNameTag("Bao");
        t.check("Bao".equals(panda.getCommandSenderName()), "a name tag gave " + panda.getCommandSenderName());
        t.sequence()
            .succeed();
    }

    @GameTest(timeout = 400, description = "a hungry tiger leaps a moat to reach a cow on an island")
    public static void tigerLeapsGap(TestContext t) {
        // Built up from the floor, since the arena may lie too near the bottom of the world to dig: a plateau three
        // high, a moat three wide around an island, a cow fenced in on the island.
        t.fill(-6, 0, -8, 16, 2, 8, Blocks.stone);
        t.fill(4, 0, -6, 16, 2, 6, Blocks.air);
        t.fill(7, 0, -3, 13, 2, 3, Blocks.stone);
        t.fill(9, 3, -1, 11, 3, 1, Blocks.fence);
        t.setBlock(10, 3, 0, Blocks.air);
        EntityBigCat tiger = t.spawnAt(EntityBigCat::new, -2, 3, 0, false);
        tiger.becomeSpecies(TIGER);
        t.always(
            "nothing but its motor moves it",
            () -> t.brain(tiger)
                .foreignWrites() == 0);
        EntityCow cow = t.spawnAt(EntityCow::new, 10, 3, 0, false);
        tiger.addHunger(-200);
        double top = t.y(3);
        t.always("it never falls into the moat", () -> tiger.posY > top - 0.5D);
        t.sequence()
            .waitUntil("it goes for the cow", () -> tiger.getAttackTarget() == cow, 100)
            .waitUntil("it is across", () -> tiger.posX > t.x(5) && tiger.onGround, 250)
            .succeed();
    }

    @GameTest(timeout = 300, description = "a fed bear leaves a cow alone")
    public static void fedBearIgnoresCow(TestContext t) {
        EntityBear bear = spawn(t, EntityBear::new, CAVE_BEAR, 0, 0);
        EntityCow cow = t.spawn(EntityCow::new, 7, 0);
        t.always("it leaves the cow alone", () -> bear.getAttackTarget() != cow);
        t.sequence()
            .waitTicks(200)
            .succeed();
    }

    @GameTest(timeout = 300, description = "a black bear runs from a player, who outranks it")
    public static void blackBearRunsFromPlayer(TestContext t) {
        TestPlayer player = t.player("Ranger", 0, 0);
        EntityBear bear = spawn(t, EntityBear::new, BLACK_BEAR, 6, 0);
        t.sequence()
            .waitUntil("it is 13 blocks off", () -> player.distanceTo(bear) > 13, 250)
            .succeed();
    }

    @GameTest(timeout = 200, description = "a sleeping bear lies still, and wakes and fights back when hit")
    public static void sleepingBearWakesWhenHit(TestContext t) {
        TestPlayer player = t.player("Poker", 0, 0)
            .undying();
        EntityBear bear = spawn(t, EntityBear::new, CAVE_BEAR, 3, 0);
        bear.forceSleep = 400;
        double[] at = new double[2];
        t.sequence()
            .waitTicks(5)
            .then(() -> {
                t.check(bear.isSleeping(), "it didn't fall asleep");
                at[0] = bear.posX;
                at[1] = bear.posZ;
            })
            .waitTicks(60)
            .then(() -> {
                t.check(bear.isSleeping(), "it woke on its own");
                t.check(Math.abs(bear.posX - at[0]) + Math.abs(bear.posZ - at[1]) < 0.2, "it moved in its sleep");
                bear.forceSleep = 0;
                player.attack(bear);
            })
            .waitUntil("it wakes", () -> !bear.isSleeping(), 20)
            .waitUntil("it hits back", player::wasHurt, 100)
            .succeed();
    }

    @GameTest(timeout = 600, description = "a hungry tiger pounces on a cow, which is taller than it")
    public static void hungryTigerPounces(TestContext t) {
        EntityBigCat tiger = spawn(t, EntityBigCat::new, TIGER, 0, 0);
        // An average tiger: a big one stands taller than a cow and mauls it instead.
        tiger.setMobSize(1.0F);
        EntityCow cow = t.spawn(EntityCow::new, 7, 0);
        tiger.addHunger(-200);
        t.sequence()
            .waitUntil("it pounces", () -> tiger.getAnimation() == EntityBigCat.ATTACK_POUNCE, 400)
            .waitUntil("the cow is hurt", () -> cow.getHealth() < cow.getMaxHealth() || cow.isDead, 40)
            .succeed();
    }

    @GameTest(timeout = 100, description = "a camel's spit hurts a player and makes them sick")
    public static void camelSpitNauseates(TestContext t) {
        TestPlayer player = t.player("Tourist", 0, 0)
            .undying();
        EntityCamel camel = spawn(t, EntityCamel::new, DROMEDARY, 3, 0);
        t.sequence()
            .waitTicks(5)
            .then(() -> camel.spitAt(player.entity()))
            .waitUntil(
                "the player is sick",
                () -> player.entity()
                    .isPotionActive(Potion.confusion),
                40)
            .then(() -> t.check(player.wasHurt(), "the spit did no damage"))
            .succeed();
    }

    @GameTest(timeout = 400, description = "a hippo in its pond goes for a player swimming in it")
    public static void hippoDefendsItsWater(TestContext t) {
        EntityHippo hippo = pond(t);
        TestPlayer player = t.player("Swimmer", -2, 0)
            .undying();
        t.sequence()
            .waitUntil("it goes for the player", () -> hippo.getAttackTarget() == player.entity(), 200)
            .waitUntil("it bites", player::wasHurt, 200)
            .succeed();
    }

    @GameTest(timeout = 700, description = "a hippo chases a player from its pond up onto the bank and bites")
    public static void hippoChasesAshore(TestContext t) {
        EntityHippo hippo = pond(t);
        TestPlayer player = t.player("Swimmer", -2, 0)
            .undying();
        t.sequence()
            .waitUntil("it goes for the player", () -> hippo.getAttackTarget() == player.entity(), 200)
            .then(
                () -> player.entity()
                    .setPositionAndUpdate(t.x(10), t.y(3), t.z(0)))
            .waitUntil("it climbs out", () -> !hippo.isInWater() && hippo.posY > t.y(2.5), 300)
            .waitUntil("it bites the player on the bank", player::wasHurt, 150)
            .succeed();
    }

    /**
     * Built up from the floor, since the arena may lie too near the bottom of the world to dig: a pond three deep, its
     * bank three high, and a hippo on the bottom.
     */
    private static EntityHippo pond(TestContext t) {
        t.fill(-9, 0, -5, 14, 2, 5, Blocks.stone);
        t.fill(-8, 0, -4, 5, 2, 4, Blocks.water);
        EntityHippo hippo = t.spawnAt(EntityHippo::new, -7, 0, 0, false);
        hippo.becomeSpecies(0);
        t.always(
            "its brain runs",
            () -> !t.brain(hippo)
                .hasFailed());
        t.always(
            "nothing but its motor moves it",
            () -> t.brain(hippo)
                .foreignWrites() == 0);
        return hippo;
    }

    private static <E extends EntityUntamed> void reloads(TestContext t, Function<World, E> factory) {
        E mob = t.spawn(mixed(factory), 0, 0);
        mob.forceSleep = 300;
        t.sequence()
            .waitTicks(5)
            .then(() -> {
                int variant = mob.getVariant(), skin = mob.getSkin();
                float size = mob.getMobSize(), health = mob.getMaxHealth();
                boolean male = mob.isMale(), sleeping = mob.isSleeping();
                E fresh = Reload.of(t, mob);
                t.check(fresh.getVariant() == variant, "its species changed");
                t.check(fresh.getSkin() == skin, "its skin changed");
                t.check(fresh.getMobSize() == size, "its size changed");
                t.check(fresh.isMale() == male, "its gender changed");
                t.check(fresh.getMaxHealth() == health, "its health changed");
                t.check(fresh.isSleeping() == sleeping, "it woke up");
            })
            .succeed();
    }

    @GameTest(timeout = 40, description = "a bear keeps its species, skin, size and sleep through a reload")
    public static void bearReloads(TestContext t) {
        reloads(t, EntityBear::new);
    }

    @GameTest(timeout = 40, description = "a big cat keeps its species, skin, size and sleep through a reload")
    public static void bigCatReloads(TestContext t) {
        reloads(t, EntityBigCat::new);
    }

    @GameTest(timeout = 40, description = "a camel keeps its species, skin, size and sleep through a reload")
    public static void camelReloads(TestContext t) {
        reloads(t, EntityCamel::new);
    }

    @GameTest(timeout = 40, description = "a hippo keeps its species, skin, size and sleep through a reload")
    public static void hippoReloads(TestContext t) {
        reloads(t, EntityHippo::new);
    }

    @GameTest(timeout = 20, description = "sirenians, stream salamanders and savanna herds choose by habitat")
    public static void waterAndSavannaSpecies(TestContext t) {
        choices(
            t,
            biome(BiomeGenBase.river, "Warm River", 1, 0.6F),
            EntityManatee.SPECIES,
            "african",
            "amazon",
            "west");
        choices(t, BiomeGenBase.jungle, EntityManatee.SPECIES, "amazon");
        choices(
            t,
            biome(BiomeGenBase.swampland, "Mangrove Swamp", 0.8F, 1),
            EntityManatee.SPECIES,
            "african",
            "dugong",
            "west");
        choices(t, BiomeGenBase.beach, EntityManatee.SPECIES, "african", "west");
        choices(
            t,
            biome(BiomeGenBase.ocean, "Lukewarm Ocean", 0.5F, 0.5F),
            EntityManatee.SPECIES,
            "african",
            "dugong",
            "west");
        choices(t, biome(BiomeGenBase.ocean, "Cold Ocean", 0.5F, 0.5F), EntityManatee.SPECIES, "steller");
        choices(t, BiomeGenBase.frozenOcean, EntityManatee.SPECIES, "steller");
        choices(t, BiomeGenBase.frozenRiver, EntityManatee.SPECIES);
        for (BiomeGenBase biome : new BiomeGenBase[] { BiomeGenBase.frozenRiver, BiomeGenBase.river,
            BiomeGenBase.extremeHills, BiomeGenBase.forest, biome(BiomeGenBase.plains, "Alpine Creek", 0.3F, 0.6F) })
            choices(t, biome, EntityGiantSalamander.SPECIES, "chinese", "hellbender", "japanese");
        choices(t, BiomeGenBase.ocean, EntityGiantSalamander.SPECIES);
        choices(t, BiomeGenBase.savanna, EntityWildebeest.SPECIES, "black", "blue");
        choices(t, biome(BiomeGenBase.forest, "Acacia Scrub", 1, 0.1F), EntityWildebeest.SPECIES, "black", "blue");
        choices(t, BiomeGenBase.forest, EntityWildebeest.SPECIES);
        t.sequence()
            .succeed();
    }

    @GameTest(timeout = 20, description = "swimmers use the water cap and wildebeest spawn in herds of two to four")
    public static void waterAndHerdSpawnLists(TestContext t) {
        EnumCreatureType water = EnumCreatureType.waterCreature;
        t.check(listed(BiomeGenBase.frozenOcean, water, EntityManatee.class, 1, 1), "no sea cows in the frozen ocean");
        t.check(listed(BiomeGenBase.forest, water, EntityGiantSalamander.class, 1, 1), "no forest stream salamanders");
        t.check(
            listed(BiomeGenBase.savanna, EnumCreatureType.creature, EntityWildebeest.class, 2, 4),
            "no savanna herds");
        t.check(
            new EntityManatee(t.world()).isCreatureType(water, true)
                && new EntityGiantSalamander(t.world()).isCreatureType(water, true),
            "wrong spawn cap");
        t.sequence()
            .succeed();
    }

    private static boolean listed(BiomeGenBase biome, EnumCreatureType cap, Class<?> type, int min, int max) {
        for (BiomeGenBase.SpawnListEntry entry : biome.getSpawnableList(cap))
            if (entry.entityClass == type) return entry.minGroupCount == min && entry.maxGroupCount == max;
        return false;
    }

    @GameTest(timeout = 20, description = "water depth and stream banks work at both sea levels")
    public static void waterSpawns(TestContext t) {
        EntityManatee manatee = new EntityManatee(t.world());
        EntityGiantSalamander salamander = new EntityGiantSalamander(t.world());
        for (int surface : new int[] { 63, 190 }) {
            int y = surface - (int) t.y(0);
            t.fill(-7, y - 10, -7, 7, y - 1, 7, Blocks.water);
            manatee.setLocationAndAngles(t.x(0), surface - 3, t.z(0), 0, 0);
            salamander.setLocationAndAngles(t.x(0), surface - 2, t.z(0), 0, 0);
            t.check(manatee.getCanSpawnHere(), "manatee refused open water at " + surface);
            t.check(!salamander.getCanSpawnHere(), "salamander without a bank");
            t.fill(4, y - 5, -1, 4, y, 1, Blocks.stone);
            t.check(salamander.getCanSpawnHere(), "salamander refused the bank at " + surface);
            manatee.setPosition(t.x(0), surface - 1, t.z(0));
            t.check(!manatee.getCanSpawnHere(), "manatee in one block of water");
            manatee.setPosition(t.x(0), surface - 9, t.z(0));
            salamander.setPosition(t.x(0), surface - 6, t.z(0));
            t.check(!manatee.getCanSpawnHere() && !salamander.getCanSpawnHere(), "too deep");
            t.fill(-7, y - 10, -7, 7, y, 7, Blocks.air);
        }
        t.sequence()
            .succeed();
    }

    private static void pool(TestContext t, int radius, int depth) {
        t.fill(-radius - 1, 0, -radius - 1, radius + 1, depth - 1, radius + 1, Blocks.stone);
        t.fill(-radius, 0, -radius, radius, depth - 1, radius, Blocks.water);
    }

    @GameTest(timeout = 1300, description = "a manatee swims around a rock to graze a lily pad")
    public static void manateeGrazes(TestContext t) {
        gameRule(t, "mobGriefing", true);
        pool(t, 5, 4);
        t.fill(0, 0, -1, 0, 3, 1, Blocks.stone);
        t.setBlock(2, 4, 0, Blocks.waterlily);
        EntityManatee mob = spawn(t, EntityManatee::new, 0, -2, 0);
        mob.setMobSize(0.95F);
        int hunger = mob.getHunger();
        t.sequence()
            .waitUntil("it rounds the rock", () -> mob.posX > t.x(0.5), 850)
            .waitUntil("it feeds", () -> mob.getHunger() > hunger && mob.isEating(), 400)
            .then(
                () -> t.check(
                    t.world()
                        .isAirBlock((int) Math.floor(t.x(2)), (int) t.y(4), (int) Math.floor(t.z(0))),
                    "the pad remains"))
            .succeed();
    }

    @GameTest(timeout = 700, description = "a sea cow feeds without breaking plants when mobGriefing is off")
    public static void manateeLeavesPlants(TestContext t) {
        gameRule(t, "mobGriefing", false);
        pool(t, 4, 4);
        t.setBlock(0, 4, 0, Blocks.waterlily);
        EntityManatee mob = spawn(t, EntityManatee::new, 3, 0, 0);
        mob.setMobSize(1.9F);
        int hunger = mob.getHunger();
        t.sequence()
            .waitUntil("it grazes", () -> mob.getHunger() > hunger, 650)
            .then(
                () -> t.check(
                    t.world()
                        .getBlock((int) Math.floor(t.x(0)), (int) t.y(4), (int) Math.floor(t.z(0))) == Blocks.waterlily,
                    "it ate the pad"))
            .succeed();
    }

    @GameTest(timeout = 500, description = "a giant salamander hunts small prey in water and swallows it whole")
    public static void giantSalamanderSwallows(TestContext t) {
        pool(t, 6, 3);
        EntityGiantSalamander salamander = spawn(t, EntityGiantSalamander::new, 0, -3, 0);
        salamander.setMobSize(1.2F);
        EntityChicken prey = t.spawn(EntityChicken::new, 3, 0);
        t.sequence()
            .waitUntil("it hunts", () -> salamander.getAttackTarget() == prey, 150)
            .then(() -> t.fill(0, 0, -1, 0, 3, 1, Blocks.stone))
            .waitUntil(
                "it gets around the rock and swallows",
                () -> prey.isDead && salamander.huntingCooldown > 11000,
                300)
            .then(
                () -> t
                    .check(salamander.getAnimation() == EntityGiantSalamander.ATTACK_SWALLOW, "no swallow animation"))
            .succeed();
    }

    @GameTest(timeout = 600, description = "a salamander walks back into its stream from the bank")
    public static void giantSalamanderReturns(TestContext t) {
        t.fill(1, -2, -6, 8, -1, 6, Blocks.water);
        EntityGiantSalamander salamander = spawn(t, EntityGiantSalamander::new, 2, -2, 0);
        t.sequence()
            .waitUntil("it enters the stream", salamander::isInWater, 550)
            .succeed();
    }

    @GameTest(timeout = 500, description = "wildebeest count only their own herd and graze the savanna")
    public static void wildebeestHerd(TestContext t) {
        gameRule(t, "mobGriefing", true);
        t.fill(-12, -1, -12, 12, -1, 12, Blocks.grass);
        EntityWildebeest one = spawn(t, EntityWildebeest::new, 1, 0, 0);
        spawn(t, EntityWildebeest::new, 1, 4, 0);
        spawn(t, EntityWildebeest::new, 0, -4, 0);
        int hunger = one.getHunger();
        t.sequence()
            .waitTicks(4)
            .then(() -> t.check(EntityUntamed.ecoLevel(one) == 5, "wrong herd strength"))
            .waitUntil("it grazes", () -> one.getHunger() > hunger, 450)
            .succeed();
    }

    @GameTest(timeout = 250, description = "a wildebeest calf follows its own herd past another species")
    public static void wildebeestCalfFollows(TestContext t) {
        EntityWildebeest mother = spawn(t, EntityWildebeest::new, 1, 7, 0);
        mother.forceSleep = 300;
        spawn(t, EntityWildebeest::new, 0, -2, 0).forceSleep = 300;
        EntityWildebeest calf = spawn(t, EntityWildebeest::new, 1, 0, 0);
        calf.setGrowingAge(-24000);
        t.sequence()
            .waitUntil("the calf joins the blue wildebeest", () -> calf.getDistanceToEntity(mother) < 3, 220)
            .succeed();
    }

    @GameTest(timeout = 200, description = "a hurt wildebeest bolts from its attacker")
    public static void wildebeestPanics(TestContext t) {
        EntityWildebeest mob = spawn(t, EntityWildebeest::new, 0, 0, 0);
        TestPlayer player = t.player("Hunter", 0, -2)
            .undying();
        t.sequence()
            .waitTicks(2)
            .then(() -> player.attack(mob))
            .waitUntil("it runs away", () -> player.distanceTo(mob) > 9, 160)
            .succeed();
    }

    @GameTest(timeout = 500, description = "a hungry lion hunts and hits a wildebeest even in a herd of four")
    public static void lionHuntsWildebeest(TestContext t) {
        EntityBigCat lion = spawn(t, EntityBigCat::new, 3, -4, 0);
        lion.addHunger(-200);
        for (int z : new int[] { -3, -1, 1, 3 }) spawn(t, EntityWildebeest::new, 0, 2, z);
        EntityWildebeest[] prey = new EntityWildebeest[1];
        t.sequence()
            .waitUntil("the lion hunts", () -> lion.getAttackTarget() instanceof EntityWildebeest, 150)
            .then(() -> prey[0] = (EntityWildebeest) lion.getAttackTarget())
            .waitUntil("the lion hits", () -> prey[0].getHealth() < prey[0].getMaxHealth(), 300)
            .succeed();
    }

    @GameTest(timeout = 350, description = "a hungry bear treats a wildebeest as prey too")
    public static void bearHuntsWildebeest(TestContext t) {
        t.lanes(1, 8);
        EntityBear bear = spawn(t, EntityBear::new, CAVE_BEAR, -3, 0);
        EntityWildebeest prey = spawn(t, EntityWildebeest::new, 1, 2, 0);
        bear.addHunger(-200);
        t.sequence()
            .waitUntil("it targets the wildebeest", () -> bear.getAttackTarget() == prey, 150)
            .waitUntil("it hits", () -> prey.getHealth() < prey.getMaxHealth(), 180)
            .succeed();
    }

    @GameTest(timeout = 40, description = "a manatee keeps its species, skin, size and sleep through a reload")
    public static void manateeReloads(TestContext t) {
        reloads(t, EntityManatee::new);
    }

    @GameTest(timeout = CrowdCost.TIMEOUT, description = "a hundred manatees against a hundred zombies")
    public static void manateeCrowdCost(TestContext t) {
        pool(t, 19, 5);
        CrowdCost.check(t, 100, 3, mixed(EntityManatee::new));
    }

    @GameTest(timeout = 40, description = "a giant salamander keeps its species, skin, size and sleep through a reload")
    public static void giantSalamanderReloads(TestContext t) {
        reloads(t, EntityGiantSalamander::new);
    }

    @GameTest(timeout = CrowdCost.TIMEOUT, description = "a hundred giant salamanders against a hundred zombies")
    public static void giantSalamanderCrowdCost(TestContext t) {
        pool(t, 19, 5);
        CrowdCost.check(t, 100, 1.5, mixed(EntityGiantSalamander::new));
    }

    @GameTest(timeout = 40, description = "a wildebeest keeps its species, skin, size and sleep through a reload")
    public static void wildebeestReloads(TestContext t) {
        reloads(t, EntityWildebeest::new);
    }

    @GameTest(timeout = CrowdCost.TIMEOUT, description = "a hundred wildebeest against a hundred zombies")
    public static void wildebeestCrowdCost(TestContext t) {
        CrowdCost.check(t, 100, 1.5, mixed(EntityWildebeest::new));
    }

    @GameTest(timeout = CrowdCost.TIMEOUT, description = "a hundred bears cost at most three times what zombies do")
    public static void bearCrowdCost(TestContext t) {
        CrowdCost.check(t, 100, 3, mixed(EntityBear::new));
    }

    @GameTest(timeout = CrowdCost.TIMEOUT, description = "a hundred big cats cost at most 1.5 times what zombies do")
    public static void bigCatCrowdCost(TestContext t) {
        CrowdCost.check(t, 100, 1.5, mixed(EntityBigCat::new));
    }

    @GameTest(timeout = CrowdCost.TIMEOUT, description = "a hundred camels cost at most three times what zombies do")
    public static void camelCrowdCost(TestContext t) {
        CrowdCost.check(t, 100, 3, mixed(EntityCamel::new));
    }

    @GameTest(timeout = CrowdCost.TIMEOUT, description = "a hundred hippos cost at most three times what zombies do")
    public static void hippoCrowdCost(TestContext t) {
        CrowdCost.check(t, 100, 3, mixed(EntityHippo::new));
    }

}
