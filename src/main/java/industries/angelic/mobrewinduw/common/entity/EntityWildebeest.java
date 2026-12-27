/*
 * Derived from Untamed Wilds by RayTrace082 and contributors (GPL-3.0).
 * Modified for Minecraft 1.7.10 by the Mob Rewind contributors.
 */
package industries.angelic.mobrewinduw.common.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.world.World;
import net.minecraftforge.common.BiomeDictionary.Type;

import com.github.alexthe666.citadel.animation.Animation;
import com.github.alexthe666.citadel.animation.AnimationHandler;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.RandomPos;
import industries.angelic.behavioral.compat.modern.goal.BreedGoal;
import industries.angelic.behavioral.compat.modern.goal.FloatGoal;
import industries.angelic.behavioral.compat.modern.goal.LookGoals;
import industries.angelic.behavioral.compat.modern.goal.PanicGoal;
import industries.angelic.behavioral.core.motion.WalkProfile;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.nav.NavProfile;
import industries.angelic.mobrewinduw.common.entity.ai.UntamedGoals;
import industries.angelic.mobrewinduw.common.item.UWItems;

public final class EntityWildebeest extends EntityUntamed {

    public static final Species[] SPECIES = {
        Species.of("black", 1, 6, 4, 20, Activity.DIURNAL, 4, 0, "minecraft:tallgrass@1", Type.SAVANNA)
            .notIn(Type.JUNGLE),
        Species.of("blue", 1, 6, 4, 20, Activity.DIURNAL, 4, 0, "minecraft:tallgrass@1", Type.SAVANNA)
            .notIn(Type.JUNGLE) };

    public static final Animation IDLE_TALK = Animation.create(20);
    public static final Animation IDLE_SHAKE = Animation.create(80);
    public static final Animation HOP = Animation.create(30);
    public static final Animation EAT = Animation.create(76);
    private static final Animation[] ANIMATIONS = { NO_ANIMATION, IDLE_TALK, IDLE_SHAKE, HOP, EAT };
    private static final NavProfile NAV = NavProfile.MODERN_WALKER;

    public static final Behavior<EntityWildebeest> BEHAVIOR = Behavior
        .builder(
            Nodes.parallel(
                "ai",
                ModernGoals.<EntityWildebeest>targetSelector()
                    .add(1, "hurtBy", p -> new UntamedGoals.HurtBy<>(p, NAV, false, false))
                    .add(
                        2,
                        "protectYoung",
                        p -> new UntamedGoals.ProtectYoung<>(
                            p,
                            NAV,
                            (parent, other) -> !(other instanceof EntityWildebeest)
                                && ecoLevel(other) > ecoLevel(parent)))
                    .build(),
                ModernGoals.<EntityWildebeest>goalSelector()
                    .add(1, "float", p -> new FloatGoal<>(p, NAV))
                    .add(2, "panic", p -> new PanicGoal<>(p, NAV, 2.3))
                    .add(3, "avoid", p -> UntamedGoals.AvoidStronger.of(p, NAV))
                    .add(3, "breed", p -> ModernGoals.onlyWhen(mob -> !mob.isSleeping(), new BreedGoal<>(p, NAV, 0.8)))
                    .add(3, "graze", p -> new UntamedGoals.Graze<>(p, NAV, 10))
                    .add(4, "followParent", p -> new UntamedGoals.FollowParent<>(p, NAV, 1.25))
                    .add(4, "sleep", p -> new UntamedGoals.Sleep<>(p, NAV, 1))
                    .add(5, "wander", p -> new UntamedGoals.Wander<>(p, NAV, 1, 120, RandomPos.Where.LAND))
                    .add(
                        6,
                        "lookAt",
                        p -> ModernGoals.onlyWhen(
                            mob -> !mob.isSleeping(),
                            new LookGoals.LookAtPlayer<>(p, NAV, EntityLivingBase.class, 10)))
                    .build(),
                ModernGoals.controls()))
        .walk(WalkProfile.NATURAL)
        .build();

    public EntityWildebeest(World world) {
        super(world, 1.2F, 1.2F);
        stepHeight = 1;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(4);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.23D);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(16);
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(20);
    }

    @Override
    protected void idle(int roll) {
        if (getAIMoveSpeed() > 0.24F && !isNotMoving()) AnimationHandler.INSTANCE.sendAnimationMessage(this, HOP);
        else if (roll == 13 && !isInWater() && isNotMoving() && canMove()) setSitting(true);
        else if (roll == 14 && isSitting()) setSitting(false);
        else if (roll > 2960 && !isChild()) {
            AnimationHandler.INSTANCE.sendAnimationMessage(this, (roll & 1) == 0 ? IDLE_SHAKE : IDLE_TALK);
            if (getAnimation() == IDLE_TALK) playLivingSound();
        }
    }

    @Override
    public Species[] allSpecies() {
        return SPECIES;
    }

    @Override
    protected boolean herds() {
        return true;
    }

    @Override
    protected String textureFolder() {
        return "wildebeest";
    }

    @Override
    protected EntityUntamed newborn() {
        return new EntityWildebeest(worldObj);
    }

    @Override
    protected Item spawnEgg() {
        return UWItems.WILDEBEEST_SPAWN_EGG;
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
        return 1;
    }

    @Override
    public Animation eatAnimation() {
        return EAT;
    }

    @Override
    public Animation[] getAnimations() {
        return ANIMATIONS;
    }

    @Override
    protected String getLivingSound() {
        return "mobrewinduw:wildebeest.ambient";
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
    protected void dropFewItems(boolean byPlayer, int looting) {
        drop(isBurning() ? Items.cooked_beef : Items.beef, 0, 1, 2, looting);
        drop(Items.bone, 0, 1, 2, looting);
        drop(Items.leather, 0, 1, 1, looting);
    }
}
