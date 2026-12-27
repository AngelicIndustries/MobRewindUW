/*
 * Derived from Untamed Wilds by RayTrace082 and contributors (GPL-3.0).
 * Modified for Minecraft 1.7.10 by the Mob Rewind contributors.
 */
package industries.angelic.mobrewinduw.common.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraftforge.common.BiomeDictionary.Type;

import com.github.alexthe666.citadel.animation.Animation;
import com.github.alexthe666.citadel.animation.AnimationHandler;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.RandomPos;
import industries.angelic.behavioral.compat.modern.goal.BreedGoal;
import industries.angelic.behavioral.compat.modern.goal.LookGoals;
import industries.angelic.behavioral.core.motion.WalkProfile;
import industries.angelic.behavioral.core.nav.Either;
import industries.angelic.behavioral.core.nav.Free;
import industries.angelic.behavioral.core.nav.Ground;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.entity.AquaticMotor;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.MobLocomotion;
import industries.angelic.behavioral.entity.SwitchMotor;
import industries.angelic.behavioral.entity.nav.NavProfile;
import industries.angelic.mobrewinduw.common.entity.ai.UntamedGoals;
import industries.angelic.mobrewinduw.common.item.UWItems;

/**
 * Untamed Wilds' hippo: it grazes on land while awake and rests in the water, walking the bottom. In the water it
 * defends its patch against anything that doesn't outrank it, and its bite breaks boats.
 */
public final class EntityHippo extends EntityUntamed {

    public static final Species[] SPECIES = { Species
        .of("common", 1.2F, 1, 9, 60, Activity.CATHEMERAL, 2, 30, "minecraft:waterlily", Type.SAVANNA, Type.SWAMP) };

    public static final Animation IDLE_YAWN = Animation.create(36);
    public static final Animation IDLE_LOOK = Animation.create(128);
    public static final Animation IDLE_TALK = Animation.create(20);
    public static final Animation EAT = Animation.create(48);
    public static final Animation ATTACK = Animation.create(24);
    private static final Animation[] ANIMATIONS = { NO_ANIMATION, EAT, IDLE_YAWN, IDLE_LOOK, IDLE_TALK, ATTACK };

    /** The original's {@code WaterBoundPathNavigation} with amphibious nodes: it walks, and swims where it must. */
    private static final NavProfile NAV = NavProfile.of(Either.of(Ground.walker(), Free.swimmer()));

    /** The original's goals; swimming and walking ashore are one wander, to water or land by the hour. */
    public static final Behavior<EntityHippo> BEHAVIOR = Behavior.builder(
        Nodes.parallel(
            "ai",
            ModernGoals.<EntityHippo>targetSelector()
                .add(1, "hurtBy", p -> new UntamedGoals.HurtBy<>(p, NAV, true))
                .add(
                    3,
                    "territory",
                    // It starts a fight only from the water and in good health, as 4.0.4, but follows it ashore.
                    // Anything that doesn't outrank it, other Untamed Wilds animals included, but not fish or squid.
                    p -> new UntamedGoals.Hunt<EntityHippo>(
                        p,
                        NAV,
                        Integer.MAX_VALUE,
                        (hippo, other) -> !(other instanceof EntityHippo) && !(other instanceof EntityWaterMob)
                            && ecoLevel(other) <= ecoLevel(hippo)) {

                        @Override
                        public boolean canUse() {
                            return mob.isInWater() && mob.getHealth() >= mob.getMaxHealth() / 2 && super.canUse();
                        }
                    }.territorial())
                .build(),
            ModernGoals.<EntityHippo>goalSelector()
                .add(2, "melee", p -> new UntamedGoals.Melee<>(p, NAV, 1.4D, false, 0))
                .add(3, "breed", p -> ModernGoals.onlyWhen(hippo -> !hippo.isSleeping(), new BreedGoal<>(p, NAV, 0.8D)))
                .add(3, "graze", p -> new UntamedGoals.Graze<>(p, NAV, 10))
                // No sleep goal: resting, it heads for the water and only naps there (see idle), as the original.
                .add(5, "wander", Wander::new)
                .add(
                    6,
                    "lookAt",
                    p -> ModernGoals.onlyWhen(
                        hippo -> !hippo.isSleeping(),
                        new LookGoals.LookAtPlayer<>(p, NAV, EntityLivingBase.class, 10.0F)))
                .add(
                    7,
                    "lookAround",
                    p -> ModernGoals.onlyWhen(hippo -> !hippo.isSleeping(), new LookGoals.RandomLookAround<>(p, NAV)))
                .build(),
            ModernGoals.controls()))
        // The original's swimming move control in any water, the bottom included, walking on land. Its water travel
        // pushes by a quarter of its speed and keeps 0.3 of its motion: about 0.4 blocks a tick chasing and 0.23
        // wandering. 2.1 gives about that under 1.7.10's water drag.
        .motor(SwitchMotor.steering(EntityHippo::isInWater, AquaticMotor.of(2.1F)))
        .walk(WalkProfile.NATURAL)
        .build();

    /** Client: how far into its angry look it is, 0 to 40. */
    public int angryProgress;

    public EntityHippo(World world) {
        super(world, 1.8F, 1.8F);
        stepHeight = 1;
    }

    @Override
    public Species[] allSpecies() {
        return SPECIES;
    }

    @Override
    protected String textureFolder() {
        return "hippo";
    }

    @Override
    protected EntityUntamed newborn() {
        return new EntityHippo(worldObj);
    }

    @Override
    protected int hungerLoss() {
        return 10;
    }

    @Override
    protected float hungerHeal() {
        return 1;
    }

    @Override
    protected float attackKnockback() {
        return 1.6F;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(9);
        // The original's 0.8 under a move control that takes 0.3 of it on land.
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.24D);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(24);
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(60);
        getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(1);
    }

    @Override
    public boolean sleepsInWater() {
        return true;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean isPushedByWater() {
        return false;
    }

    @Override
    public void onLivingUpdate() {
        if (worldObj.isRemote) {
            if (isAngry() ? angryProgress < 40 : angryProgress > 0) angryProgress += isAngry() ? 4 : -4;
        } else if (isSleeping() && forceSleep <= 0 && rand.nextInt(400) == 0) {
            // Its naps are short: the original's sleep goal woke it at random, as nothing else here does.
            setSleeping(false);
        }
        super.onLivingUpdate();
    }

    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        // In water the client was moved by the tracker; only its gait is left to update.
        if (worldObj.isRemote && isInWater()) {
            MobLocomotion.updateHorizontalGait(this);
            return;
        }
        super.moveEntityWithHeading(strafe, forward);
        if (!isInWater()) return;
        // Without a target it sinks and walks the bottom; against a bank it climbs, as the crocodile does.
        if (getAttackTarget() == null) motionY -= 0.01D;
        if (isCollidedHorizontally) motionY = Math.max(motionY, 0.1D);
    }

    @Override
    protected void idle(int roll) {
        if (roll <= 8) {
            if (!isInWater() && !isSleeping()) startAnimation(IDLE_YAWN);
        } else if (roll <= 12 && !isSleeping()) startAnimation(IDLE_LOOK);
        else if (roll == 13 && !isInWater() && isNotMoving() && canMove()) setSitting(true);
        else if (roll == 14 && isSitting()) setSitting(false);
        else if (roll == 15 && !isActive() && !isSleeping() && isInWater()) {
            startAnimation(IDLE_YAWN);
            setSleeping(true);
            forceSleep = -800 - rand.nextInt(1200);
        } else if (roll > 2980 && !isChild()) {
            startAnimation(IDLE_TALK);
            playLivingSound();
        }
    }

    private void startAnimation(Animation next) {
        AnimationHandler.INSTANCE.sendAnimationMessage(this, next);
    }

    @Override
    public Animation eatAnimation() {
        return EAT;
    }

    @Override
    protected Animation attackAnimation(Entity target) {
        return ATTACK;
    }

    /** Late in its bite it hits again whatever is still in its jaws, and breaks the boat under it. */
    @Override
    protected void animationEvent(Animation animation, int tick) {
        EntityLivingBase target = getAttackTarget();
        if (animation != ATTACK || tick <= 8 || target == null) return;
        if (!boundingBox.expand(1.2D, 1.0D, 1.2D)
            .isVecInside(net.minecraft.util.Vec3.createVectorHelper(target.posX, target.posY, target.posZ))) return;
        target.attackEntityFrom(
            DamageSource.causeMobDamage(this),
            (float) getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue());
        if (target.ridingEntity instanceof EntityBoat) breakBoat((EntityBoat) target.ridingEntity);
    }

    /** Smashes the boat into planks and sticks, as the original; 1.7.10's boat would drop itself whole. */
    private void breakBoat(EntityBoat boat) {
        if (boat.isDead) return;
        boat.setDead();
        playSound("random.break", 1, 0.8F);
        if (!worldObj.getGameRules()
            .getGameRuleBooleanValue("doEntityDrops")) return;
        boat.entityDropItem(new ItemStack(net.minecraft.init.Blocks.planks, 3), 0);
        boat.entityDropItem(new ItemStack(Items.stick, 2), 0);
    }

    @Override
    protected String getLivingSound() {
        return "mobrewinduw:hippo.ambient";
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
    public int getTalkInterval() {
        return 300;
    }

    @Override
    protected void dropFewItems(boolean byPlayer, int looting) {
        drop(isBurning() ? Items.cooked_beef : Items.beef, 0, 3, 8, looting * 2);
        drop(Items.bone, 0, 2, 5, looting);
        drop(Items.leather, 0, 1, 4, looting);
    }

    @Override
    protected net.minecraft.item.Item spawnEgg() {
        return UWItems.HIPPO_SPAWN_EGG;
    }

    @Override
    public Animation[] getAnimations() {
        return ANIMATIONS;
    }

    /** {@code AmphibiousTransition} and its wanders: awake it heads for land, resting for water. */
    private static final class Wander extends UntamedGoals.Wander<EntityHippo> {

        Wander(String path) {
            super(path, NAV, 1.0D, 120, RandomPos.Where.ANY);
        }

        /** Resting on land, it heads back to the water as soon as an awake one would wander. */
        @Override
        protected int restingSlowdown() {
            return mob.isInWater() ? 5 : 1;
        }

        @Override
        protected RandomPos.Where where() {
            return mob.isActive() ? RandomPos.Where.LAND : RandomPos.Where.WATER;
        }
    }
}
