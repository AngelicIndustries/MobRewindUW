/*
 * Derived from Untamed Wilds by RayTrace082 and contributors (GPL-3.0).
 * Modified for Minecraft 1.7.10 by the Mob Rewind contributors.
 */
package industries.angelic.mobrewinduw.common.entity;

import net.minecraft.block.material.Material;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * The blind cave bear, which Untamed Wilds places in caves, as a mob of its own so spawners can treat it apart from
 * bears on the surface: it spawns on stone or earth below y 53, out of the sky and in the dark.
 */
public final class EntityBlindBear extends EntityBear {

    /** Its species among the bears'. */
    public static final int VARIANT = 1;
    /** It spawns below this height. */
    public static final int UNDERGROUND = 53;

    public EntityBlindBear(World world) {
        super(world);
    }

    @Override
    protected int pickSpecies() {
        return VARIANT;
    }

    @Override
    protected EntityUntamed newborn() {
        return new EntityBlindBear(worldObj);
    }

    @Override
    public boolean getCanSpawnHere() {
        if (!spawnsHere()) return false;
        int x = MathHelper.floor_double(posX), y = MathHelper.floor_double(boundingBox.minY),
            z = MathHelper.floor_double(posZ);
        if (y >= UNDERGROUND || worldObj.canBlockSeeTheSky(x, y, z)) return false;
        Material below = worldObj.getBlock(x, y - 1, z)
            .getMaterial();
        return (below == Material.rock || below == Material.ground) && worldObj.getBlockLightValue(x, y, z) < 8
            && hasRoom();
    }

    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
        data = super.onSpawnWithEgg(data);
        // World generation puts animals on the surface, where it doesn't belong.
        if (!spawningFromEgg && !worldObj.isRemote
            && worldObj.canBlockSeeTheSky(
                MathHelper.floor_double(posX),
                MathHelper.floor_double(posY),
                MathHelper.floor_double(posZ)))
            setDead();
        return data;
    }
}
