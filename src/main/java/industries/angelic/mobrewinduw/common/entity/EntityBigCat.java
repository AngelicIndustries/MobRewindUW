/*
 * Derived from Untamed Wilds by RayTrace082 and contributors (GPL-3.0).
 * Modified for Minecraft 1.7.10 by the Mob Rewind contributors.
 */
package industries.angelic.mobrewinduw.common.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.init.Items;
import net.minecraft.world.World;
import net.minecraftforge.common.BiomeDictionary.Type;

import com.github.alexthe666.citadel.animation.Animation;
import com.github.alexthe666.citadel.animation.AnimationHandler;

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
 * Untamed Wilds' big cat, in nine species from the puma to the cave lion. A meat eater that hunts when hungry and
 * pounces on prey as tall as itself; lions and cave lions live in prides, which follow their oldest.
 */
public final class EntityBigCat extends EntityUntamed {

    public static final int DIMORPHISM = 1, FLUFFY_TAIL = 2, MEOWS = 4;

    public static final Species[] SPECIES = {
        Species.of("cave_lion", 1.1F, 1, 9, 45, Activity.DIURNAL, 3, 0, "minecraft:beef", Type.CONIFEROUS, Type.SNOWY)
            .notIn(Type.MOUNTAIN)
            .flag(DIMORPHISM),
        Species.of("jaguar", 0.9F, 5, 8, 40, Activity.CREPUSCULAR, 1, 30, "minecraft:porkchop", Type.JUNGLE),
        Species.of(
            "leopard",
            0.9F,
            5,
            7,
            40,
            Activity.DIURNAL,
            1,
            30,
            "minecraft:porkchop",
            Type.CONIFEROUS,
            Type.SAVANNA,
            Type.JUNGLE),
        Species.of("lion", 1.0F, 3, 8, 40, Activity.DIURNAL, 4, 20, "minecraft:beef", Type.SAVANNA)
            .notIn(Type.JUNGLE)
            .flag(DIMORPHISM),
        Species.of("marsupial_lion", 0.8F, 1, 6, 25, Activity.NOCTURNAL, 1, 0, "minecraft:chicken")
            .inBiomesNamed("eucalyptus", "outback")
            .flag(MEOWS),
        Species
            .of(
                "puma",
                0.8F,
                8,
                6,
                30,
                Activity.CREPUSCULAR,
                1,
                0,
                "etfuturum:rabbit,minecraft:chicken",
                Type.MOUNTAIN,
                Type.MESA,
                Type.FOREST,
                Type.CONIFEROUS)
            .notIn(Type.SNOWY)
            .flag(MEOWS),
        Species.of("sabertooth", 1.0F, 1, 9, 40, Activity.DIURNAL, 1, 0, "minecraft:beef", Type.CONIFEROUS),
        Species
            .of("snow_leopard", 0.8F, 5, 8, 30, Activity.NOCTURNAL, 1, 0, "minecraft:beef", Type.SNOWY, Type.CONIFEROUS)
            .flag(FLUFFY_TAIL | MEOWS),
        Species.of("tiger", 1.1F, 3, 9, 40, Activity.DIURNAL, 1, 0, "minecraft:porkchop", Type.JUNGLE, Type.CONIFEROUS)
            .inBiomesNamed("bamboo") };

    public static final Animation ATTACK_POUNCE = Animation.create(42);
    public static final Animation ATTACK_MAUL = Animation.create(22);
    public static final Animation IDLE_TALK = Animation.create(20);
    public static final Animation IDLE_STRETCH = Animation.create(110);
    private static final Animation[] ANIMATIONS = { NO_ANIMATION, ATTACK_POUNCE, ATTACK_MAUL, IDLE_TALK, IDLE_STRETCH };

    private static final NavProfile NAV = NavProfile.MODERN_WALKER;

    /** The original's goals; taming, which only cubs allowed, is left out. */
    public static final Behavior<EntityBigCat> BEHAVIOR = Behavior
        .builder(
            Nodes.parallel(
                "ai",
                ModernGoals.<EntityBigCat>targetSelector()
                    .add(1, "hurtBy", p -> new UntamedGoals.HurtBy<>(p, NAV, false))
                    .add(2, "angrySleeper", p -> new UntamedGoals.AngrySleeper<>(p, NAV))
                    .add(
                        3,
                        "protectYoung",
                        p -> new UntamedGoals.ProtectYoung<>(p, NAV, (cat, other) -> !(other instanceof EntityBigCat)))
                    .add(
                        4,
                        "hunt",
                        p -> new UntamedGoals.Hunt<>(p, NAV, 30, (cat, other) -> ecoLevel(other) < ecoLevel(cat)))
                    .build(),
                ModernGoals.<EntityBigCat>goalSelector()
                    .add(1, "float", p -> new FloatGoal<>(p, NAV))
                    .add(2, "findFood", p -> new UntamedGoals.FindFood<>(p, NAV, true))
                    // 4.0.4: it flees sooner and faster, and backs off when badly hurt.
                    .add(2, "avoid", p -> UntamedGoals.AvoidStronger.of(p, NAV, 1.8D, 2.3D))
                    .add(
                        3,
                        "melee",
                        p -> new UntamedGoals.Melee<EntityBigCat>(p, NAV, 2.3D, false, 1).jumper()
                            .lunge(ATTACK_POUNCE, 10, 0.5D, 0.42D)
                            .retreatsAt(0.4F))
                    .add(4, "breed", p -> ModernGoals.onlyWhen(cat -> !cat.isSleeping(), new BreedGoal<>(p, NAV, 1.0D)))
                    .add(4, "sleep", p -> new UntamedGoals.Sleep<>(p, NAV, 1.0D))
                    .add(4, "followParent", p -> new UntamedGoals.FollowParent<>(p, NAV, 1.25D))
                    .add(5, "wander", p -> new UntamedGoals.Wander<>(p, NAV, 1.0D, 120, RandomPos.Where.LAND))
                    .add(
                        6,
                        "lookAt",
                        p -> ModernGoals.onlyWhen(
                            cat -> !cat.isSleeping(),
                            new LookGoals.LookAtPlayer<>(p, NAV, EntityLivingBase.class, 10.0F)))
                    .add(
                        7,
                        "lookAround",
                        p -> ModernGoals.onlyWhen(cat -> !cat.isSleeping(), new LookGoals.RandomLookAround<>(p, NAV)))
                    .build(),
                ModernGoals.controls()))
        .walk(WalkProfile.NATURAL)
        .build();

    /** Client: how far into its angry look it is, 0 to 40. */
    public int aggroProgress;

    public EntityBigCat(World world) {
        super(world, 1.2F, 1.0F);
        stepHeight = 1;
    }

    @Override
    public Species[] allSpecies() {
        return SPECIES;
    }

    /** Prides: lions and cave lions count their pride, which makes them bold enough to hunt a healthy player. */
    @Override
    protected boolean herds() {
        return true;
    }

    @Override
    protected String textureFolder() {
        return "big_cat";
    }

    @Override
    protected boolean dimorphic() {
        return has(DIMORPHISM);
    }

    public boolean hasFluffyTail() {
        return has(FLUFFY_TAIL);
    }

    @Override
    protected EntityUntamed newborn() {
        return new EntityBigCat(worldObj);
    }

    @Override
    protected int hungerLoss() {
        return 3;
    }

    @Override
    protected float attackKnockback() {
        return 0.8F;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(8);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.16D);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(32);
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(40);
        getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(0.8D);
    }

    @Override
    public void onLivingUpdate() {
        if (worldObj.isRemote) {
            if (isAngry() ? aggroProgress < 40 : aggroProgress > 0) aggroProgress += isAngry() ? 1 : -1;
        }
        super.onLivingUpdate();
    }

    @Override
    protected void idle(int roll) {
        if (roll == 2 && canMove() && isNotMoving() && !isInWater() && !isChild())
            AnimationHandler.INSTANCE.sendAnimationMessage(this, IDLE_STRETCH);
        else super.idle(roll);
    }

    @Override
    protected Animation talkAnimation() {
        return IDLE_TALK;
    }

    /** It mauls what is shorter than itself and pounces on the rest. */
    @Override
    protected Animation attackAnimation(Entity target) {
        return target.height < height ? ATTACK_MAUL : ATTACK_POUNCE;
    }

    @Override
    protected void animationEvent(Animation animation, int tick) {
        if (animation == ATTACK_MAUL && tick == 10) playSound("mobrewinduw:bite", 1.5F, 0.8F);
    }

    /** It lands softly: half the fall, less three blocks. */
    @Override
    protected void fall(float distance) {
        super.fall(distance * 0.5F);
    }

    @Override
    public float getEyeHeight() {
        return height * 0.9F;
    }

    @Override
    public boolean isPushedByWater() {
        return false;
    }

    @Override
    protected String getLivingSound() {
        if (isChild()) return "mob.cat.meow";
        return has(MEOWS) ? "mob.cat.meow" : "mobrewinduw:big_cat.ambient";
    }

    @Override
    protected String getHurtSound() {
        return isChild() ? "mob.cat.hitt" : "mobrewinduw:big_cat.hurt";
    }

    @Override
    protected String getDeathSound() {
        return isChild() ? "mob.cat.hitt" : "mobrewinduw:big_cat.death";
    }

    @Override
    protected void func_145780_a(int x, int y, int z, net.minecraft.block.Block block) {
        playSound("mob.wolf.step", 0.15F, 1.0F);
    }

    @Override
    public int getTalkInterval() {
        return 300;
    }

    @Override
    protected void dropFewItems(boolean byPlayer, int looting) {
        drop(Items.bone, 0, 2, 4, looting);
        drop(Items.leather, 0, 2, 3, looting);
    }

    @Override
    protected net.minecraft.item.Item spawnEgg() {
        return UWItems.BIG_CAT_SPAWN_EGG;
    }

    @Override
    public Animation[] getAnimations() {
        return ANIMATIONS;
    }
}
