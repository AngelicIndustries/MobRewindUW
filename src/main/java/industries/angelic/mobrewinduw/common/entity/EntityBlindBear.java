/*
 * Derived from Untamed Wilds by RayTrace082 and contributors (GPL-3.0).
 * Modified for Minecraft 1.7.10 by the Mob Rewind contributors.
 */
package industries.angelic.mobrewinduw.common.entity;

import net.minecraft.block.material.Material;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import industries.angelic.mobrewinduw.SpawnRules;

/**
 * The blind cave bear, which Untamed Wilds places in caves, as a mob of its own so spawners can treat it apart from
 * bears on the surface: it spawns on stone or earth under deep cover and in the dark.
 */
public final class EntityBlindBear extends EntityBear {

    /** Its species among the bears'. */
    public static final int VARIANT = 1;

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
        if (!SpawnRules.builtin(getClass())) return SpawnRules.accepts(this);
        return spawnsHere() && inCave() && hasRoom();
    }

    private boolean inCave() {
        int x = MathHelper.floor_double(posX), y = MathHelper.floor_double(boundingBox.minY),
            z = MathHelper.floor_double(posZ);
        Material below = worldObj.getBlock(x, y - 1, z)
            .getMaterial();
        if (below != Material.rock && below != Material.ground) return false;
        if (worldObj.canBlockSeeTheSky(x, y, z) || worldObj.getBlockLightValue(x, y, z) >= 8) return false;
        // About ten blocks below the surface. Count nearby ground, not trees or a sky island far overhead.
        int cover = 0;
        for (int dy = 1; dy <= 24; dy++) {
            Material roof = worldObj.getBlock(x, y + dy, z)
                .getMaterial();
            if (roof == Material.rock || roof == Material.ground
                || roof == Material.grass
                || roof == Material.sand
                || roof == Material.clay) {
                if (++cover == 8) return true;
            }
        }
        return false;
    }

    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
        data = super.onSpawnWithEgg(data);
        // World generation skips getCanSpawnHere.
        if (!spawningFromEgg && !worldObj.isRemote && SpawnRules.builtin(getClass()) && !inCave()) setDead();
        return data;
    }
}
