package industries.angelic.mobrewinduw.common.entity;

import net.minecraft.block.material.Material;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import industries.angelic.behavioral.entity.DolphinMotor;
import industries.angelic.behavioral.entity.MobLocomotion;
import industries.angelic.mobrewinduw.SpawnRules;

/** Water spawns keep the shared animal breeding and species code. */
public abstract class EntityUntamedAquatic extends EntityUntamed {

    EntityUntamedAquatic(World world, float width, float height) {
        super(world, width, height);
    }

    @Override
    public boolean isCreatureType(EnumCreatureType type, boolean forSpawnCount) {
        return forSpawnCount ? type == EnumCreatureType.waterCreature : super.isCreatureType(type, false);
    }

    @Override
    public boolean getCanSpawnHere() {
        if (!SpawnRules.builtin(getClass())) return SpawnRules.accepts(this);
        if (!spawnsHere()) return false;
        int x = MathHelper.floor_double(posX), y = MathHelper.floor_double(boundingBox.minY),
            z = MathHelper.floor_double(posZ);
        int depth = depth(worldObj, x, y, z);
        int surface = y + depth;
        if (depth == 0 || depth > 8 || !suitableWater(x, surface, z, depth)) return false;
        // Ice can cover a stream. Check light above the lid.
        if (worldObj.getBlock(x, surface, z)
            .getMaterial() == Material.ice) surface++;
        return worldObj.getFullBlockLightValue(x, surface, z) > 8 && worldObj.checkNoEntityCollision(boundingBox)
            && worldObj.getCollidingBoundingBoxes(this, boundingBox)
                .isEmpty();
    }

    public static int depth(World world, int x, int y, int z) {
        int depth = 0;
        while (depth < 9 && world.getBlock(x, y + depth, z)
            .getMaterial() == Material.water) depth++;
        return depth;
    }

    protected abstract boolean suitableWater(int x, int surface, int z, int depth);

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
    public void moveEntityWithHeading(float strafe, float forward) {
        if (!isInWater()) super.moveEntityWithHeading(strafe, forward);
        else if (worldObj.isRemote) MobLocomotion.updateHorizontalGait(this);
        else DolphinMotor.travel(this, false);
    }

    @Override
    protected void idle(int roll) {}

    @Override
    protected float hungerHeal() {
        return 1;
    }
}
