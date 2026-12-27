/*
 * Derived from Untamed Wilds by RayTrace082 and contributors (GPL-3.0).
 * Modified for Minecraft 1.7.10 by the Mob Rewind contributors.
 */
package industries.angelic.mobrewinduw.common.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

/** A camel's spit: a point of damage and ten seconds of nausea for whatever it hits, but not another camel. */
public final class EntityCamelSpit extends EntityThrowable {

    public EntityCamelSpit(World world) {
        super(world);
        setSize(0.25F, 0.25F);
    }

    public EntityCamelSpit(World world, EntityLivingBase camel) {
        super(world, camel);
        setSize(0.25F, 0.25F);
    }

    @Override
    protected float getGravityVelocity() {
        return 0.06F;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (worldObj.isRemote) worldObj.spawnParticle("snowshovel", posX, posY, posZ, 0, 0, 0);
        else if (isInWater() || ticksExisted > 100) setDead();
    }

    @Override
    protected void onImpact(MovingObjectPosition hit) {
        if (worldObj.isRemote) return;
        if (hit.entityHit instanceof EntityLivingBase && !(hit.entityHit instanceof EntityCamel)) {
            EntityLivingBase target = (EntityLivingBase) hit.entityHit;
            target.attackEntityFrom(DamageSource.causeThrownDamage(this, getThrower()), 1);
            target.addPotionEffect(new PotionEffect(Potion.confusion.id, 200, 0));
        }
        if (hit.entityHit == null || !(hit.entityHit instanceof EntityCamel)) setDead();
    }
}
