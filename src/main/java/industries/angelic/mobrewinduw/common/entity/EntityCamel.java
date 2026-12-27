/*
 * Derived from Untamed Wilds by RayTrace082 and contributors (GPL-3.0).
 * Modified for Minecraft 1.7.10 by the Mob Rewind contributors.
 */
package industries.angelic.mobrewinduw.common.entity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraftforge.common.BiomeDictionary.Type;

import com.github.alexthe666.citadel.animation.Animation;
import com.github.alexthe666.citadel.animation.AnimationHandler;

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
import industries.angelic.behavioral.entity.nav.NavProfile;
import industries.angelic.mobrewinduw.common.entity.ai.UntamedGoals;
import industries.angelic.mobrewinduw.common.item.UWItems;

/**
 * Untamed Wilds' camel: the dromedary and two bactrians. Herds graze and wander after their oldest, defend their
 * calves from what outranks them, and now and then spit at a player or a small animal nearby.
 */
public final class EntityCamel extends EntityUntamed {

    public static final Species[] SPECIES = {
        Species.of("bactrian", 1.1F, 6, 7, 35, Activity.DIURNAL, 2, 0, "minecraft:cactus", Type.WASTELAND),
        // Deserts only: mesas are sandy too in 1.7.10.
        Species.of("dromedary", 1.0F, 6, 7, 35, Activity.DIURNAL, 2, 20, "minecraft:cactus", Type.SANDY)
            .notIn(Type.MESA),
        Species.of("wild_bactrian", 1.0F, 1, 7, 35, Activity.DIURNAL, 2, 0, "minecraft:cactus", Type.SANDY)
            .notIn(Type.MESA) };

    public static final Animation IDLE_TALK = Animation.create(20);
    public static final Animation ATTACK_SPIT = Animation.create(20);
    private static final Animation[] ANIMATIONS = { NO_ANIMATION, IDLE_TALK, ATTACK_SPIT };

    private static final NavProfile NAV = NavProfile.MODERN_WALKER;

    /** The original's goals; taming, which only calves allowed, is left out. */
    public static final Behavior<EntityCamel> BEHAVIOR = Behavior.builder(
        Nodes.parallel(
            "ai",
            ModernGoals.<EntityCamel>targetSelector()
                // Vanilla's goal in the original: a hurt calf calls no one.
                .add(1, "hurtBy", p -> new UntamedGoals.HurtBy<>(p, NAV, false, false))
                .add(
                    2,
                    "protectYoung",
                    p -> new UntamedGoals.ProtectYoung<>(
                        p,
                        NAV,
                        (camel, other) -> !(other instanceof EntityCamel) && ecoLevel(other) > ecoLevel(camel)))
                .build(),
            ModernGoals.<EntityCamel>goalSelector()
                .add(1, "float", p -> new FloatGoal<>(p, NAV))
                .add(2, "melee", p -> new UntamedGoals.Melee<>(p, NAV, 1.6D, false, 0))
                .add(3, "breed", p -> ModernGoals.onlyWhen(camel -> !camel.isSleeping(), new BreedGoal<>(p, NAV, 0.8D)))
                .add(3, "graze", p -> new UntamedGoals.Graze<>(p, NAV, 10))
                .add(3, "spit", Spit::new)
                .add(4, "sleep", p -> new UntamedGoals.Sleep<>(p, NAV, 1.0D))
                .add(5, "wander", p -> new UntamedGoals.Wander<>(p, NAV, 1.0D, 120, RandomPos.Where.LAND))
                .add(
                    6,
                    "lookAt",
                    p -> ModernGoals.onlyWhen(
                        camel -> !camel.isSleeping(),
                        new LookGoals.LookAtPlayer<>(p, NAV, EntityLivingBase.class, 10.0F)))
                .add(
                    7,
                    "lookAround",
                    p -> ModernGoals.onlyWhen(camel -> !camel.isSleeping(), new LookGoals.RandomLookAround<>(p, NAV)))
                .build(),
            ModernGoals.controls()))
        .walk(WalkProfile.NATURAL)
        .build();

    public EntityCamel(World world) {
        super(world, 1.8F, 2.0F);
        stepHeight = 1;
    }

    @Override
    public Species[] allSpecies() {
        return SPECIES;
    }

    /** Herds: a camel counts its herd, so a healthy player doesn't outrank a camel family. */
    @Override
    protected boolean herds() {
        return true;
    }

    @Override
    protected String textureFolder() {
        return "camel";
    }

    @Override
    protected EntityUntamed newborn() {
        return new EntityCamel(worldObj);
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
        return 1.5F;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(7);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.2D);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(12);
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(35);
        getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(1);
    }

    @Override
    public int getTotalArmorValue() {
        return Math.min(20, super.getTotalArmorValue() + 2);
    }

    @Override
    protected void idle(int roll) {
        if (roll == 13 && !isInWater() && isNotMoving() && canMove()) setSitting(true);
        else if (roll == 14 && isSitting()) setSitting(false);
        else if (roll > 2980 && !isChild()) {
            AnimationHandler.INSTANCE.sendAnimationMessage(this, IDLE_TALK);
            playLivingSound();
        }
    }

    /** Cactus doesn't hurt it. */
    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        return source != DamageSource.cactus && super.attackEntityFrom(source, amount);
    }

    /** Spits at the target: the original's ranged attack, a point of damage and nausea. */
    public void spitAt(EntityLivingBase target) {
        EntityCamelSpit spit = new EntityCamelSpit(worldObj, this);
        // Cuts off its idle chatter, so a spit never goes unseen.
        if (getAnimation() != ATTACK_SPIT) AnimationHandler.INSTANCE.sendAnimationMessage(this, ATTACK_SPIT);
        double dx = target.posX - posX, dz = target.posZ - posZ;
        double dy = target.posY + target.height / 3 - spit.posY;
        spit.setThrowableHeading(dx, dy + Math.sqrt(dx * dx + dz * dz) * 0.2D, dz, 1.5F, 10.0F);
        playSound("mobrewinduw:camel.spit", 1, 1 + (rand.nextFloat() - rand.nextFloat()) * 0.2F);
        worldObj.spawnEntityInWorld(spit);
    }

    @Override
    protected String getLivingSound() {
        return "mobrewinduw:camel.ambient";
    }

    @Override
    protected String getHurtSound() {
        return "mobrewinduw:camel.hurt";
    }

    @Override
    protected String getDeathSound() {
        return "mobrewinduw:camel.death";
    }

    @Override
    public int getTalkInterval() {
        return 300;
    }

    @Override
    protected void dropFewItems(boolean byPlayer, int looting) {
        drop(isBurning() ? Items.cooked_beef : Items.beef, 0, 1, 3, looting);
        drop(Items.bone, 0, 1, 4, looting);
        drop(Item.getItemFromBlock(Blocks.wool), 12, 2, 4, looting);
    }

    @Override
    protected net.minecraft.item.Item spawnEgg() {
        return UWItems.CAMEL_SPAWN_EGG;
    }

    @Override
    public Animation[] getAnimations() {
        return ANIMATIONS;
    }

    /**
     * {@code BeAnAssTarget}: about every 20 seconds, as the original's one chance in 200 every other tick, it spits at
     * the nearest player, or animal of less than half its rank, within its follow range.
     */
    private static final class Spit extends ModernGoal<EntityCamel> {

        private EntityLivingBase target;
        /** Game ticks, so a camel thinking less often under load still looks as often: the original's 1 in 200. */
        private int nextLook = -1;

        Spit(String path) {
            super(path, NAV);
            setFlags(EnumSet.of(Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (nextLook < 0) nextLook = mob.ticksExisted + random().nextInt(200);
            if (mob.ticksExisted < nextLook) return false;
            nextLook = mob.ticksExisted + 100 + random().nextInt(200);
            if (mob.isChild() || mob.isSleeping() || mob.getHealth() < mob.getMaxHealth() / 2) return false;
            double range = mob.getEntityAttribute(SharedMonsterAttributes.followRange)
                .getAttributeValue();
            int own = ecoLevel(mob);
            List<EntityLivingBase> candidates = new ArrayList<>();
            for (Object o : mob.worldObj
                .getEntitiesWithinAABB(EntityLivingBase.class, mob.boundingBox.expand(range, 4, range))) {
                EntityLivingBase other = (EntityLivingBase) o;
                if (other instanceof EntityCamel || !other.isEntityAlive()
                    || mob.getDistanceSqToEntity(other) > range * range) continue;
                if (other instanceof EntityPlayer ? !((EntityPlayer) other).capabilities.disableDamage
                    : ecoLevel(other) < own / 2) candidates.add(other);
            }
            // Nearest first, so only the one it spits at costs a sight check, or the few hidden before it.
            candidates.sort(Comparator.comparingDouble(mob::getDistanceSqToEntity));
            target = null;
            for (EntityLivingBase candidate : candidates) {
                if (mob.getEntitySenses()
                    .canSee(candidate)) {
                    target = candidate;
                    return true;
                }
            }
            return false;
        }

        @Override
        public void start() {
            nextLook = mob.ticksExisted + 300 + random().nextInt(200);
            lookControl().setLookAt(target, 30, 30);
            mob.spitAt(target);
            target = null;
        }

        @Override
        public boolean canContinueToUse() {
            return false;
        }
    }
}
