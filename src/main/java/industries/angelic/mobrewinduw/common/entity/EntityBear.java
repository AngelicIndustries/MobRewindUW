/*
 * Derived from Untamed Wilds by RayTrace082 and contributors (GPL-3.0).
 * Modified for Minecraft 1.7.10 by the Mob Rewind contributors.
 */
package industries.angelic.mobrewinduw.common.entity;

import java.util.EnumSet;
import java.util.UUID;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.BiomeDictionary.Type;

import com.github.alexthe666.citadel.animation.Animation;

import industries.angelic.behavioral.compat.modern.Flag;
import industries.angelic.behavioral.compat.modern.ModernGoal;
import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.RandomPos;
import industries.angelic.behavioral.compat.modern.goal.BreedGoal;
import industries.angelic.behavioral.compat.modern.goal.FloatGoal;
import industries.angelic.behavioral.compat.modern.goal.LookGoals;
import industries.angelic.behavioral.core.motion.WalkProfile;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.act.BlockEdits;
import industries.angelic.behavioral.entity.nav.NavProfile;
import industries.angelic.mobrewinduw.common.entity.ai.UntamedGoals;
import industries.angelic.mobrewinduw.common.item.UWItems;
import industries.angelic.mobrewinduw.config.UWConfig;

public class EntityBear extends EntityUntamed {

    public static final int SHORT_SNOUT = 1, HUMP = 2, PANDA = 4;

    public static final Species[] SPECIES = {
        Species
            .of(
                "black",
                0.8F,
                5,
                5,
                30,
                Activity.CREPUSCULAR,
                1,
                41,
                "etfuturum:sweet_berries,minecraft:apple",
                Type.FOREST,
                Type.CONIFEROUS)
            .notIn(Type.SNOWY),
        // Never picked by biome: it is EntityBlindBear's, which spawns in caves.
        Species.of("blind", 1.1F, 0, 7, 45, Activity.CATHEMERAL, 1, 0, "minecraft:beef")
            .flag(SHORT_SNOUT),
        Species.of("brown", 1.1F, 3, 7, 40, Activity.DIURNAL, 1, 40, "minecraft:fish@1", Type.CONIFEROUS, Type.MOUNTAIN)
            .notIn(Type.SNOWY)
            .flag(HUMP),
        Species
            .of("cave", 1.3F, 1, 9, 50, Activity.CREPUSCULAR, 1, 0, "minecraft:potato", Type.CONIFEROUS, Type.MOUNTAIN)
            .notIn(Type.SNOWY)
            .flag(HUMP),
        // Untamed Wilds gives it rarity 0, so its bamboo jungles never get one; here it owns bamboo biomes (Biomes O'
        // Plenty's, Regions Unexplored's, ...) and is one bear in four in other jungles.
        Species.of("panda", 0.7F, 1, 4, 25, Activity.CREPUSCULAR, 1, 0, "etfuturum:bamboo,minecraft:reeds", Type.JUNGLE)
            .inBiomesNamed("bamboo")
            .flag(SHORT_SNOUT | PANDA),
        Species.of("polar", 1.3F, 1, 8, 45, Activity.DIURNAL, 1, 0, "minecraft:fish@0", Type.SNOWY),
        Species.of("spectacled", 0.8F, 1, 5, 30, Activity.CREPUSCULAR, 1, 0, "minecraft:apple", Type.MOUNTAIN)
            .notIn(Type.SNOWY)
            .flag(SHORT_SNOUT),
        Species.of("sun", 0.6F, 3, 4, 15, Activity.DIURNAL, 3, 0, "etfuturum:honeycomb,minecraft:sugar", Type.JUNGLE) };

    /** Badly hurt, it hits harder: Untamed Wilds' Strength I, which is +3 damage in 1.20 but times 2.3 here. */
    private static final UUID BEARSERK = UUID.fromString("5f2b6a1c-8c39-4d47-9b1e-2f6c1f0d7a31");
    private static final AttributeModifier BEARSERK_BONUS = new AttributeModifier(BEARSERK, "Bearserk", 3, 0)
        .setSaved(false);

    public static final Animation ANIMATION_ROAR = Animation.create(50);
    public static final Animation IDLE_TALK = Animation.create(20);
    public static final Animation IDLE_STAND = Animation.create(148);
    public static final Animation ANIMATION_EAT = Animation.create(104);
    public static final Animation ATTACK_BITE = Animation.create(18);
    public static final Animation ATTACK_MAUL = Animation.create(76);
    public static final Animation ATTACK_SWIPE = Animation.create(26);
    public static final Animation ATTACK_POUND = Animation.create(28);
    private static final Animation[] ANIMATIONS = { NO_ANIMATION, ANIMATION_ROAR, IDLE_STAND, IDLE_TALK, ANIMATION_EAT,
        ATTACK_MAUL, ATTACK_BITE, ATTACK_SWIPE, ATTACK_POUND };

    private static final NavProfile NAV = NavProfile.MODERN_WALKER;

    /** The original's goals; taming, which only cubs allowed, is left out. */
    public static final Behavior<EntityBear> BEHAVIOR = Behavior
        .builder(
            Nodes.parallel(
                "ai",
                ModernGoals.<EntityBear>targetSelector()
                    .add(1, "hurtBy", p -> new UntamedGoals.HurtBy<>(p, NAV, false))
                    .add(
                        2,
                        "protectYoung",
                        p -> new UntamedGoals.ProtectYoung<>(p, NAV, (bear, other) -> !(other instanceof EntityBear)))
                    .add(
                        3,
                        "hunt",
                        p -> new UntamedGoals.Hunt<>(p, NAV, 30, (bear, other) -> ecoLevel(other) < ecoLevel(bear)))
                    .add(4, "angrySleeper", p -> new UntamedGoals.AngrySleeper<>(p, NAV))
                    .build(),
                ModernGoals.<EntityBear>goalSelector()
                    .add(1, "float", p -> new FloatGoal<>(p, NAV))
                    .add(2, "findFood", p -> new UntamedGoals.FindFood<>(p, NAV, false))
                    .add(
                        2,
                        "melee",
                        p -> new UntamedGoals.Melee<EntityBear>(p, NAV, 2.3D, false, 1)
                            .lunge(ATTACK_POUND, 10, 0.4D, 0))
                    .add(3, "avoid", p -> UntamedGoals.AvoidStronger.of(p, NAV))
                    .add(
                        4,
                        "breed",
                        p -> ModernGoals.onlyWhen(bear -> !bear.isSleeping(), new BreedGoal<>(p, NAV, 1.0D)))
                    .add(4, "sleep", p -> new UntamedGoals.Sleep<>(p, NAV, 1.0D))
                    .add(4, "followParent", p -> new UntamedGoals.FollowParent<>(p, NAV, 1.25D))
                    .add(5, "raid", RaidContainers::new)
                    .add(6, "wander", p -> new UntamedGoals.Wander<>(p, NAV, 1.0D, 120, RandomPos.Where.LAND))
                    .add(
                        7,
                        "lookAt",
                        p -> ModernGoals.onlyWhen(
                            bear -> !bear.isSleeping(),
                            new LookGoals.LookAtPlayer<>(p, NAV, EntityLivingBase.class, 10.0F)))
                    .add(
                        8,
                        "lookAround",
                        p -> ModernGoals.onlyWhen(bear -> !bear.isSleeping(), new LookGoals.RandomLookAround<>(p, NAV)))
                    .build(),
                ModernGoals.controls()))
        .walk(WalkProfile.NATURAL.withHead(10F, 8F, 75F))
        .build();

    private int nextRoar;

    public EntityBear(World world) {
        super(world, 1.3F, 1.3F);
        stepHeight = 1;
    }

    @Override
    public Species[] allSpecies() {
        return SPECIES;
    }

    @Override
    protected String textureFolder() {
        return "bear";
    }

    public boolean hasShortSnout() {
        return has(SHORT_SNOUT);
    }

    public boolean hasHump() {
        return has(HUMP);
    }

    public boolean isPanda() {
        return has(PANDA);
    }

    @Override
    protected EntityUntamed newborn() {
        return new EntityBear(worldObj);
    }

    @Override
    protected int hungerLoss() {
        return 2;
    }

    @Override
    protected float attackKnockback() {
        return 1;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(5);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.15D);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(24);
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(30);
        getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(1);
    }

    @Override
    public int getTotalArmorValue() {
        return Math.min(20, super.getTotalArmorValue() + 4);
    }

    private int bearserkUntil;

    @Override
    public void onLivingUpdate() {
        if (!worldObj.isRemote) {
            // Badly hurt, it gets stronger and won't sleep, until a minute after it has healed.
            if (getHealth() < getMaxHealth() / 2) {
                bearserkUntil = ticksExisted + 1200;
                forceSleep = -1200;
            }
            IAttributeInstance attack = getEntityAttribute(SharedMonsterAttributes.attackDamage);
            boolean bearserk = ticksExisted < bearserkUntil;
            if (bearserk != (attack.getModifier(BEARSERK) != null)) {
                if (bearserk) attack.applyModifier(BEARSERK_BONUS);
                else attack.removeModifier(BEARSERK_BONUS);
            }
            if (getAttackTarget() != null && getAnimation() == NO_ANIMATION && ticksExisted >= nextRoar) {
                nextRoar = ticksExisted + 100;
                startAnimation(ANIMATION_ROAR);
            }
        }
        super.onLivingUpdate();
    }

    private void startAnimation(Animation next) {
        com.github.alexthe666.citadel.animation.AnimationHandler.INSTANCE.sendAnimationMessage(this, next);
    }

    @Override
    protected void idle(int roll) {
        if (roll == 2 && canMove() && !isInWater() && !isChild() && !isSitting()) startAnimation(IDLE_STAND);
        else super.idle(roll);
    }

    @Override
    protected Animation talkAnimation() {
        return IDLE_TALK;
    }

    @Override
    public Animation eatAnimation() {
        return ANIMATION_EAT;
    }

    @Override
    protected Animation attackAnimation(Entity target) {
        switch (rand.nextInt(4)) {
            case 0:
                return ATTACK_SWIPE;
            case 1:
                return ATTACK_BITE;
            case 2:
                return ATTACK_MAUL;
            default:
                return ATTACK_POUND;
        }
    }

    @Override
    protected void animationEvent(Animation animation, int tick) {
        if (animation == ATTACK_BITE && tick == 1) playSound("mobrewinduw:bite", 1.5F, 0.8F);
        // The original's sweep, which 1.7.10 lacks.
        else if (animation == ATTACK_SWIPE && tick == 8 || animation == ATTACK_POUND && tick == 10)
            playSound("mob.irongolem.throw", 0.8F, 0.7F);
        else if (animation == ATTACK_MAUL && tick == 10 || animation == ANIMATION_ROAR && tick == 7)
            playSound("mobrewinduw:bear.warning", getSoundVolume(), getSoundPitch());
        else if (animation == ATTACK_MAUL && tick == 20) {
            playSound("damage.fallsmall", 1.5F, 0.8F);
            int x = MathHelper.floor_double(posX), y = MathHelper.floor_double(posY - 0.2D),
                z = MathHelper.floor_double(posZ);
            Block ground = worldObj.getBlock(x, y, z);
            if (!ground.isAir(worldObj, x, y, z)) worldObj.playAuxSFX(2001, x, y, z, Block.getIdFromBlock(ground));
        } else if (animation == ANIMATION_EAT && (tick == 10 || tick == 20 || tick == 30))
            playSound("mob.horse.eat", 1.5F, 0.8F);
    }

    /** Soft steps, as the original's at 0.15 volume. */
    @Override
    protected void func_145780_a(int x, int y, int z, Block block) {
        Block.SoundType step = block.stepSound;
        playSound(step.getStepResourcePath(), step.getVolume() * 0.15F, step.getPitch());
    }

    @Override
    public float getEyeHeight() {
        return height * 0.85F;
    }

    @Override
    public boolean isPushedByWater() {
        return false;
    }

    @Override
    protected String getLivingSound() {
        return isChild() ? "mobrewinduw:bear.baby.ambient" : "mobrewinduw:bear.ambient";
    }

    @Override
    protected String getHurtSound() {
        return isChild() ? "mobrewinduw:bear.baby.cry" : "mobrewinduw:bear.hurt";
    }

    @Override
    protected String getDeathSound() {
        return "mobrewinduw:bear.death";
    }

    @Override
    public int getTalkInterval() {
        return 300;
    }

    @Override
    protected void dropFewItems(boolean byPlayer, int looting) {
        drop(isBurning() ? Items.cooked_beef : Items.beef, 0, 2, 4, looting);
        drop(Items.bone, 0, 2, 5, looting);
        drop(Items.leather, 0, 2, 3, looting);
    }

    @Override
    protected Item spawnEgg() {
        return UWItems.BEAR_SPAWN_EGG;
    }

    @Override
    public Animation[] getAnimations() {
        return ANIMATIONS;
    }

    /**
     * 4.0.4's {@code BearRaidChestsGoal}: a hungry bear walks to a container within 10 blocks, sits by it and every
     * five seconds takes one item: food it eats, potions it drinks, the rest it throws out. Containers with sides,
     * machines and furnaces, are left alone; the original duplicated their items. Only where mobGriefing and claims
     * allow it.
     */
    static final class RaidContainers extends ModernGoal<EntityBear> {

        private int nextSearch = -1, nextTake, ticks;
        private int x, y, z;
        private boolean open;

        RaidContainers(String path) {
            super(path, NAV);
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (!UWConfig.bearsRaidContainers || mob.isChild()
                || !mob.onGround
                || mob.getHunger() > 60
                || mob.isSleeping()
                || mob.getAttackTarget() != null) return false;
            if (nextSearch < 0) nextSearch = mob.ticksExisted + random().nextInt(200);
            if (mob.ticksExisted < nextSearch) return false;
            nextSearch = mob.ticksExisted + 600 + random().nextInt(600);
            return find();
        }

        /** The nearest container with something in it, from the loaded chunks' block entities, not a block scan. */
        private boolean find() {
            int bx = MathHelper.floor_double(mob.posX), by = MathHelper.floor_double(mob.posY),
                bz = MathHelper.floor_double(mob.posZ);
            double best = Double.MAX_VALUE;
            boolean found = false;
            for (int cx = (bx - 10) >> 4; cx <= (bx + 10) >> 4; cx++) {
                for (int cz = (bz - 10) >> 4; cz <= (bz + 10) >> 4; cz++) {
                    if (!mob.worldObj.getChunkProvider()
                        .chunkExists(cx, cz)) continue;
                    for (Object o : mob.worldObj.getChunkFromChunkCoords(cx, cz).chunkTileEntityMap.values()) {
                        TileEntity tile = (TileEntity) o;
                        if (!raidable(tile) || Math.abs(tile.yCoord - by) > 3
                            || Math.abs(tile.xCoord - bx) > 10
                            || Math.abs(tile.zCoord - bz) > 10) continue;
                        double distance = mob.getDistanceSq(tile.xCoord + 0.5D, tile.yCoord, tile.zCoord + 0.5D);
                        if (distance < best && BlockEdits.mayBreak(mob, tile.xCoord, tile.yCoord, tile.zCoord)) {
                            best = distance;
                            x = tile.xCoord;
                            y = tile.yCoord;
                            z = tile.zCoord;
                            found = true;
                        }
                    }
                }
            }
            return found;
        }

        private static boolean raidable(TileEntity tile) {
            return tile instanceof IInventory && !(tile instanceof ISidedInventory)
                && !tile.isInvalid()
                && firstSlot((IInventory) tile) >= 0;
        }

        private static int firstSlot(IInventory inventory) {
            for (int i = 0; i < inventory.getSizeInventory(); i++) if (inventory.getStackInSlot(i) != null) return i;
            return -1;
        }

        private IInventory container() {
            TileEntity tile = mob.worldObj.getTileEntity(x, y, z);
            return raidable(tile) ? (IInventory) tile : null;
        }

        @Override
        public void start() {
            ticks = 0;
            open = false;
            navigation().moveTo(x + 0.5D, y, z + 0.5D, 1);
        }

        @Override
        public boolean canContinueToUse() {
            return ticks < 1200 && mob.getHunger() < 60 && mob.getAttackTarget() == null && container() != null;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            ticks++;
            if (mob.getDistanceSq(x + 0.5D, y + 0.5D, z + 0.5D) > 6.25D) {
                if (ticks % 20 == 0) navigation().moveTo(x + 0.5D, y, z + 0.5D, 1);
                return;
            }
            lookControl().setLookAt(x + 0.5D, y + 0.5D, z + 0.5D, 30, 30);
            if (!open) {
                open = true;
                navigation().stop();
                mob.setSitting(true);
                nextTake = mob.ticksExisted + 100;
                mob.playSound("random.chestopen", 0.5F, 0.9F);
            }
            if (mob.ticksExisted < nextTake) return;
            nextTake = mob.ticksExisted + 100;
            IInventory inventory = container();
            int slot = inventory == null ? -1 : firstSlot(inventory);
            if (slot < 0) return;
            // Taken out before it is used, so nothing can be had twice.
            ItemStack taken = inventory.decrStackSize(slot, 1);
            inventory.markDirty();
            if (taken == null) return;
            if (taken.getItem() instanceof ItemFood) {
                mob.addHunger(Math.max(((ItemFood) taken.getItem()).func_150905_g(taken) * 10, 10));
                mob.playSound("random.eat", 1, 1);
                startAnimationOn(mob, ANIMATION_EAT);
            } else if (taken.getItem() instanceof ItemPotion) {
                java.util.List<?> effects = ((ItemPotion) taken.getItem()).getEffects(taken);
                if (effects != null)
                    for (Object effect : effects) mob.addPotionEffect(new PotionEffect((PotionEffect) effect));
                mob.playSound("random.drink", 0.5F, 0.9F);
            } else mob.entityDropItem(taken, 0.5F);
        }

        @Override
        public void stop() {
            if (open) mob.playSound("random.chestclosed", 0.5F, 0.9F);
            open = false;
            mob.setSitting(false);
            navigation().stop();
        }

        private static void startAnimationOn(EntityBear bear, Animation animation) {
            if (bear.getAnimation() == NO_ANIMATION)
                com.github.alexthe666.citadel.animation.AnimationHandler.INSTANCE.sendAnimationMessage(bear, animation);
        }
    }
}
