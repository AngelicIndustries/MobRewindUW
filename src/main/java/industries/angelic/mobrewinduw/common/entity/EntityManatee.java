/*
 * Derived from Untamed Wilds by RayTrace082 and contributors (GPL-3.0).
 * Modified for Minecraft 1.7.10 by the Mob Rewind contributors.
 */
package industries.angelic.mobrewinduw.common.entity;

import java.util.EnumSet;

import net.minecraft.block.Block;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.github.alexthe666.citadel.animation.Animation;
import com.github.alexthe666.citadel.animation.AnimationHandler;

import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.behavioral.compat.modern.Flag;
import industries.angelic.behavioral.compat.modern.ModernGoal;
import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.BreedGoal;
import industries.angelic.behavioral.compat.modern.goal.PanicGoal;
import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.compat.modern.goal.TryFindWaterGoal;
import industries.angelic.behavioral.core.nav.Free;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.DolphinMotor;
import industries.angelic.behavioral.entity.act.BlockEdits;
import industries.angelic.behavioral.entity.nav.NavProfile;
import industries.angelic.mobrewinduw.common.entity.Habitat.Water;
import industries.angelic.mobrewinduw.common.item.UWItems;
import industries.angelic.mobrewinduw.config.UWConfig;

public final class EntityManatee extends EntityUntamedAquatic {

    private static final String GRASS = "biomic:seagrass,minecraft:waterlily";
    public static final Species[] SPECIES = { Species.of("african", 1, 5, 1, 25, Activity.DIURNAL, 1, 0, GRASS)
        .inWater(Water.WARM_RIVER, Water.COAST, Water.TROPICAL_SEA),
        Species.of("amazon", 0.8F, 5, 1, 20, Activity.DIURNAL, 1, 0, GRASS)
            .inWater(Water.JUNGLE, Water.WARM_RIVER),
        Species.of("dugong", 0.9F, 5, 1, 25, Activity.DIURNAL, 1, 0, GRASS)
            .inWater(Water.TROPICAL_SEA),
        Species.of("steller", 1.9F, 3, 1, 60, Activity.DIURNAL, 1, 0, "biomic:kelp,minecraft:waterlily")
            .inWater(Water.COLD_SEA),
        Species.of("west", 1.1F, 5, 1, 30, Activity.DIURNAL, 1, 0, GRASS)
            .inWater(Water.WARM_RIVER, Water.COAST, Water.TROPICAL_SEA) };

    private static final Animation EAT = Animation.create(40);
    private static final Animation[] ANIMATIONS = { NO_ANIMATION, EAT };
    private static final NavProfile NAV = NavProfile.of(Free.swimmer())
        .withBudget(256, 64);

    public static final Behavior<EntityManatee> BEHAVIOR = Behavior
        .builder(
            Nodes.parallel(
                "ai",
                ModernGoals.<EntityManatee>goalSelector()
                    .add(0, "panic", p -> new PanicGoal<>(p, NAV, 1.25D))
                    .add(
                        1,
                        "stranded",
                        p -> ModernGoals.onlyWhen(EntityManatee::lookForWater, new TryFindWaterGoal<>(p, NAV)))
                    .add(2, "breed", p -> new BreedGoal<>(p, NAV, 1))
                    .add(3, "graze", Feed::new)
                    .add(
                        4,
                        "swim",
                        p -> ModernGoals.onlyWhen(EntityManatee::isInWater, new RandomSwimmingGoal<>(p, NAV, 1, 20)))
                    .build(),
                ModernGoals.controls()))
        .motor(
            DolphinMotor.of(
                DolphinMotor.Profile.dolphin()
                    .holdingDepth()))
        .headAlongBody()
        .build();

    private final float[] yawHistory;
    private int current;
    private int dryTicks;
    private int nextWaterCheck;

    public EntityManatee(World world) {
        super(world, 1.8F, 2);
        yawHistory = world != null && world.isRemote ? new float[32] : null;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.45D);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(8);
        getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(1);
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(30);
    }

    @Override
    protected int hungerLoss() {
        return 5;
    }

    @Override
    protected boolean suitableWater(int x, int surface, int z, int depth) {
        return depth >= 2;
    }

    private boolean lookForWater() {
        if (isInWater() || !onGround || ticksExisted < nextWaterCheck) return false;
        nextWaterCheck = ticksExisted + 100 + rand.nextInt(20);
        return true;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (worldObj.isRemote) {
            if (ticksExisted == 1) java.util.Arrays.fill(yawHistory, rotationYaw);
            current = (current + 1) & 31;
            yawHistory[current] = rotationYaw;
        } else if (isWet()) dryTicks = 0;
        else if (++dryTicks >= 320) {
            dryTicks = 300;
            attackEntityFrom(DamageSource.drown, 2);
        }
    }

    /** Delayed turns for the tail, on the client only. */
    public float tailYaw(int delay, float partial) {
        float previous = yawHistory[(current - delay - 1) & 31];
        return previous + partial * MathHelper.wrapAngleTo180_float(yawHistory[(current - delay) & 31] - previous);
    }

    @Override
    public Species[] allSpecies() {
        return SPECIES;
    }

    @Override
    protected String textureFolder() {
        return "manatee";
    }

    @Override
    protected EntityUntamed newborn() {
        return new EntityManatee(worldObj);
    }

    @Override
    protected Item spawnEgg() {
        return UWItems.MANATEE_SPAWN_EGG;
    }

    @Override
    protected float attackKnockback() {
        return 0;
    }

    @Override
    public int getTotalArmorValue() {
        return Math.min(20, super.getTotalArmorValue() + 2);
    }

    @Override
    protected String getLivingSound() {
        return "mob.cow.say";
    }

    @Override
    protected String getHurtSound() {
        return "mob.cow.hurt";
    }

    @Override
    protected String getDeathSound() {
        return "mob.cow.hurt";
    }

    @Override
    protected void dropFewItems(boolean byPlayer, int looting) {
        drop(isBurning() ? Items.cooked_beef : Items.beef, 0, 2, 6, looting * 2);
        drop(Items.bone, 0, 2, 5, looting);
        drop(Items.leather, 0, 1, 4, looting);
    }

    @Override
    public Animation[] getAnimations() {
        return ANIMATIONS;
    }

    @Override
    public Animation eatAnimation() {
        return EAT;
    }

    public boolean isEating() {
        return getAnimation() == EAT;
    }

    /** Biomic plants grow underwater. A vanilla lily pad is reached from below. */
    private static final class Feed extends ModernGoal<EntityManatee> {

        private static final Block KELP = GameRegistry.findBlock("biomic", "kelp");
        private static final Block SEAGRASS = GameRegistry.findBlock("biomic", "seagrass");
        private int nextSearch = -1, x, y, z, targetY, chew, timeout;

        Feed(String path) {
            super(path, NAV);
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        private boolean plant(int bx, int by, int bz) {
            Block block = mob.worldObj.getBlock(bx, by, bz);
            return block == Blocks.waterlily || block == KELP || block == SEAGRASS;
        }

        @Override
        public boolean canUse() {
            if (!mob.canMove() || !mob.isInWater() || mob.getHunger() > 100) return false;
            if (nextSearch < 0) nextSearch = mob.ticksExisted + random().nextInt(120);
            if (mob.ticksExisted < nextSearch) return false;
            nextSearch = mob.ticksExisted + 180 + random().nextInt(120);
            int[] spot = BlockEdits.nearest(mob, 5, 8, pos -> plant(pos[0], pos[1], pos[2]));
            if (spot == null) return false;
            x = spot[0];
            y = spot[1];
            z = spot[2];
            targetY = mob.worldObj.getBlock(x, y, z) == Blocks.waterlily ? y - MathHelper.ceiling_float_int(mob.height)
                : y;
            return true;
        }

        @Override
        public void start() {
            chew = 0;
            timeout = mob.ticksExisted + 300;
            navigation().moveTo(x + 0.5, targetY, z + 0.5, 1.5);
        }

        @Override
        public boolean canContinueToUse() {
            return mob.ticksExisted < timeout && mob.isInWater()
                && mob.worldObj.blockExists(x, y, z)
                && plant(x, y, z)
                && (close() || !navigation().isDone());
        }

        private boolean close() {
            return mob.getDistanceSq(x + 0.5, targetY, z + 0.5) <= mob.width * mob.width + 1;
        }

        @Override
        public void tick() {
            if (!close()) return;
            navigation().stop();
            lookControl().setLookAt(x + 0.5, y, z + 0.5, 30, 30);
            if (chew == 0) chew = mob.ticksExisted + 30 + random().nextInt(20);
            if (mob.ticksExisted < chew) return;
            if (UWConfig.grazerGriefing) {
                if (mob.worldObj.getBlock(x, y, z) == Blocks.waterlily) BlockEdits.breakBlock(mob, x, y, z, false);
                else if (BlockEdits.mayBreak(mob, x, y, z)) mob.worldObj.setBlock(x, y, z, Blocks.water);
            }
            mob.addHunger(16);
            mob.eatGrassBonus();
            AnimationHandler.INSTANCE.sendAnimationMessage(mob, EAT);
            mob.playSound("random.eat", 1, 1);
            timeout = 0;
        }

        @Override
        public void stop() {
            navigation().stop();
            nextSearch = mob.ticksExisted + 180 + random().nextInt(120);
        }
    }
}
