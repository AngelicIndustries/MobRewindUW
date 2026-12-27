/*
 * Derived from Untamed Wilds by RayTrace082 and contributors (GPL-3.0).
 * Modified for Minecraft 1.7.10 by the Mob Rewind contributors.
 */
package industries.angelic.mobrewinduw.common.entity;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.item.Item;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.github.alexthe666.citadel.animation.Animation;
import com.github.alexthe666.citadel.animation.AnimationHandler;

import industries.angelic.behavioral.compat.alexsmobs.SemiAquatic;
import industries.angelic.behavioral.compat.alexsmobs.goal.AnimalAIFindWater;
import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.BreedGoal;
import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.core.motion.WalkProfile;
import industries.angelic.behavioral.core.nav.Either;
import industries.angelic.behavioral.core.nav.Free;
import industries.angelic.behavioral.core.nav.Ground;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.DolphinMotor;
import industries.angelic.behavioral.entity.SwitchMotor;
import industries.angelic.behavioral.entity.nav.NavProfile;
import industries.angelic.mobrewinduw.common.entity.Habitat.Water;
import industries.angelic.mobrewinduw.common.entity.ai.UntamedGoals;
import industries.angelic.mobrewinduw.common.item.UWItems;

public final class EntityGiantSalamander extends EntityUntamedAquatic implements SemiAquatic {

    public static final Species[] SPECIES = {
        Species.of("chinese", 1.2F, 3, 3, 14, Activity.CATHEMERAL, 1, 0, "minecraft:fish")
            .inWater(Water.STREAM, Water.RIVER),
        Species.of("hellbender", 0.8F, 1, 1, 6, Activity.CATHEMERAL, 1, 0, "minecraft:fish")
            .inWater(Water.STREAM, Water.RIVER),
        Species.of("japanese", 1, 2, 2, 10, Activity.CATHEMERAL, 1, 30, "minecraft:fish")
            .inWater(Water.STREAM, Water.RIVER) };
    public static final Animation ATTACK_SWALLOW = Animation.create(15);
    private static final Animation[] ANIMATIONS = { NO_ANIMATION, ATTACK_SWALLOW };
    private static final NavProfile NAV = NavProfile.of(Either.of(Ground.walker(), Free.swimmer()))
        .withBudget(384, 96);

    public static final Behavior<EntityGiantSalamander> BEHAVIOR = Behavior
        .builder(
            Nodes.parallel(
                "ai",
                ModernGoals.<EntityGiantSalamander>targetSelector()
                    .add(1, "hurtBy", p -> new UntamedGoals.HurtBy<>(p, NAV, false, false))
                    .add(
                        3,
                        "hunt",
                        p -> new UntamedGoals.Hunt<>(
                            p,
                            NAV,
                            200,
                            (salamander, other) -> other.isInWater() && ecoLevel(other) < ecoLevel(salamander)))
                    .build(),
                ModernGoals.<EntityGiantSalamander>goalSelector()
                    .add(2, "melee", p -> new UntamedGoals.Melee<>(p, NAV, 1.4, false, 0))
                    .add(2, "breed", p -> new BreedGoal<>(p, NAV, 0.7))
                    .add(2, "avoid", p -> UntamedGoals.AvoidStronger.of(p, NAV, 8, 1, 1.1))
                    .add(3, "findWater", p -> new AnimalAIFindWater<>(p, NAV))
                    .add(4, "swim", p -> new RandomSwimmingGoal<>(p, NAV, 0.7, 400))
                    .build(),
                ModernGoals.controls()))
        .motor(
            SwitchMotor
                .steering(EntityGiantSalamander::isInWater, DolphinMotor.of(DolphinMotor.Profile.sinking(1, 1, 20))))
        .walk(WalkProfile.NATURAL)
        .headAlongBody()
        .build();

    public int swimProgress;
    public float offset;

    public EntityGiantSalamander(World world) {
        super(world, 1, 0.6F);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(2);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.24D);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(8);
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(10);
    }

    @Override
    protected boolean suitableWater(int x, int surface, int z, int depth) {
        if (depth > 4) return false;
        for (int i = 1; i <= 6; i++) {
            if (bank(x + i, surface, z) || bank(x - i, surface, z)
                || bank(x, surface, z + i)
                || bank(x, surface, z - i)) return true;
        }
        return false;
    }

    private boolean bank(int x, int surface, int z) {
        if (!worldObj.blockExists(x, surface, z)) return false;
        Material ground = worldObj.getBlock(x, surface - 1, z)
            .getMaterial();
        return ground.isSolid() && ground != Material.ice;
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        if (!super.attackEntityAsMob(target)) return false;
        if (!worldObj.isRemote && target instanceof EntityLiving
            && target.width * target.height < 0.4F
            && !(target instanceof EntityTameable && ((EntityTameable) target).isTamed())) {
            AnimationHandler.INSTANCE.sendAnimationMessage(this, ATTACK_SWALLOW);
            playSound("random.eat", 1, 1);
            huntingCooldown = 12000;
            target.setDead();
        }
        return true;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (worldObj.isRemote) {
            offset += 0.05F * (MathHelper.wrapAngleTo180_float(rotationYaw - prevRotationYaw) - offset);
            if (isInWater() && !isNotMoving()) swimProgress = Math.min(20, swimProgress + 1);
            else if (swimProgress > 0) swimProgress--;
        }
    }

    @Override
    public boolean shouldEnterWater() {
        return canMove();
    }

    @Override
    public boolean shouldLeaveWater() {
        return false;
    }

    @Override
    public boolean shouldStopMoving() {
        return !canMove();
    }

    @Override
    public int getWaterSearchRange() {
        return 14;
    }

    @Override
    public Species[] allSpecies() {
        return SPECIES;
    }

    @Override
    protected String textureFolder() {
        return "giant_salamander";
    }

    @Override
    protected EntityUntamed newborn() {
        return new EntityGiantSalamander(worldObj);
    }

    @Override
    protected Item spawnEgg() {
        return UWItems.GIANT_SALAMANDER_SPAWN_EGG;
    }

    @Override
    protected int hungerLoss() {
        return 0;
    }

    @Override
    protected float attackKnockback() {
        return 0.1F;
    }

    @Override
    public Animation[] getAnimations() {
        return ANIMATIONS;
    }
}
