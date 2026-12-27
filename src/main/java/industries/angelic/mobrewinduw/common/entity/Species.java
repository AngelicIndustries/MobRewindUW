package industries.angelic.mobrewinduw.common.entity;

import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;

import cpw.mods.fml.common.registry.GameRegistry;

/**
 * One species of a mob, as Untamed Wilds' data files describe it: its size, how common it is, its stats, when it
 * sleeps, what it eats and where it lives. Skins are numbered textures, {@code <name>_1.png} and up, or a single
 * {@code <name>.png}; rare ones end in {@code r}.
 */
public final class Species {

    public final String name;
    public final float scale;
    /** Its weight among the species that fit a biome; 0 never spawns naturally. */
    public final int rarity;
    public final float attack, health;
    public final Activity activity;
    /** How many spawn together. */
    public final int group;
    final int commonSkins, rareSkins;
    final Set<BiomeDictionary.Type> biomes;
    /** Types it shuns even where one of its own applies, such as snowy mountains for pumas. */
    final Set<BiomeDictionary.Type> shunned = EnumSet.noneOf(BiomeDictionary.Type.class);
    /** Words in the names of biomes it owns, lower case, such as Untamed Wilds' panda and bamboo jungles. */
    String[] biomeNames = new String[0];
    Set<Habitat.Water> waters;

    private final String[] foods;
    private Item food;
    private int foodMeta;
    private boolean foodResolved;
    int flags;

    private Species(String name, float scale, int rarity, float attack, float health, Activity activity, int group,
        int skins, String[] foods, Set<BiomeDictionary.Type> biomes) {
        this.name = name;
        this.scale = scale;
        this.rarity = rarity;
        this.attack = attack;
        this.health = health;
        this.activity = activity;
        this.group = group;
        // As Untamed Wilds packs them: tens are common skins, units rare ones.
        this.commonSkins = Math.max(skins / 10, 1);
        this.rareSkins = skins % 10;
        this.foods = foods;
        this.biomes = biomes;
    }

    public static Species of(String name, float scale, int rarity, float attack, float health, Activity activity,
        int group, int skins, String food, BiomeDictionary.Type... biomes) {
        return new Species(
            name,
            scale,
            rarity,
            attack,
            health,
            activity,
            group,
            skins,
            food.split(","),
            biomes.length == 0 ? EnumSet.noneOf(BiomeDictionary.Type.class) : EnumSet.of(biomes[0], biomes));
    }

    Species inWater(Habitat.Water first, Habitat.Water... others) {
        waters = EnumSet.of(first, others);
        return this;
    }

    /** Biomes whose names hold one of these words are its own: there it is picked before the others. */
    Species inBiomesNamed(String... words) {
        biomeNames = words;
        return this;
    }

    /** Never in biomes of these types. */
    Species notIn(BiomeDictionary.Type... types) {
        for (BiomeDictionary.Type type : types) shunned.add(type);
        return this;
    }

    /** Whether it lives in the biome: one it owns by name, or one of its types and none it shuns. */
    public boolean livesIn(BiomeGenBase biome) {
        if (waters != null) return biome != null && waters.contains(Habitat.water(biome));
        return ownsBiome(biome) || matches(Habitat.types(biome));
    }

    boolean matches(Set<BiomeDictionary.Type> types) {
        for (BiomeDictionary.Type type : shunned) if (types.contains(type)) return false;
        for (BiomeDictionary.Type type : biomes) if (types.contains(type)) return true;
        return false;
    }

    /** Whether the biome's name holds one of its words. */
    public boolean ownsBiome(BiomeGenBase biome) {
        if (biome == null || biome.biomeName == null || biomeNames.length == 0) return false;
        String name = biome.biomeName.toLowerCase(Locale.ROOT);
        for (String word : biomeNames) if (name.contains(word)) return true;
        return false;
    }

    Species flag(int flag) {
        flags |= flag;
        return this;
    }

    public boolean has(int flag) {
        return (flags & flag) != 0;
    }

    /** Whether it is the species' favourite food: the first of its foods, {@code mod:item@meta}, that exists. */
    public boolean isFood(ItemStack stack) {
        if (stack == null) return false;
        if (!foodResolved) {
            foodResolved = true;
            for (String candidate : foods) {
                String id = candidate.trim();
                int at = id.indexOf('@');
                int meta = at < 0 ? -1 : Integer.parseInt(id.substring(at + 1));
                if (at >= 0) id = id.substring(0, at);
                int colon = id.indexOf(':');
                Item item = GameRegistry.findItem(id.substring(0, colon), id.substring(colon + 1));
                if (item != null) {
                    food = item;
                    foodMeta = meta;
                    break;
                }
            }
        }
        return food != null && stack.getItem() == food && (foodMeta < 0 || stack.getItemDamage() == foodMeta);
    }
}
