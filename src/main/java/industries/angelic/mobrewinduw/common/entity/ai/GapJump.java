package industries.angelic.mobrewinduw.common.entity.ai;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * Untamed Wilds' gap jump from {@code SmartMeleeAttackGoal}: a chaser standing at a drop with its prey in sight leaps
 * to
 * firm ground five blocks ahead, if that is closer to the prey. The arc is vanilla's long jump (frogs, goats): the
 * flattest of 20 to 50 degrees that lands there without hitting anything on the way.
 */
final class GapJump {

    private static final double GRAVITY = 0.08D;

    private GapJump() {}

    /**
     * The launch velocity for a jump across a gap in front of {@code mob} toward {@code target}, or null if there is no
     * gap, no place to land or no clear arc.
     */
    static double[] across(EntityLiving mob, EntityLivingBase target) {
        World world = mob.worldObj;
        double yaw = Math.toRadians(mob.rotationYaw);
        double dirX = -Math.sin(yaw), dirZ = Math.cos(yaw);
        int y = MathHelper.floor_double(mob.posY + 0.01D);
        int nearX = MathHelper.floor_double(mob.posX + dirX * 1.2D),
            nearZ = MathHelper.floor_double(mob.posZ + dirZ * 1.2D);
        if (!world.isAirBlock(nearX, y - 1, nearZ) || !world.isAirBlock(nearX, y - 2, nearZ)) return null;
        double farX = mob.posX + dirX * 5, farZ = mob.posZ + dirZ * 5;
        if (target.getDistanceSq(farX, mob.posY, farZ) >= mob.getDistanceSqToEntity(target)) return null;
        int x = MathHelper.floor_double(farX), z = MathHelper.floor_double(farZ);
        for (int dy : new int[] { 0, 1, -1, -2 }) {
            if (!standsOn(world, x, y + dy, z)) continue;
            double[] jump = optimal(mob, x + 0.5D, y + dy, z + 0.5D);
            if (jump == null) continue;
            // As the original: the horizontal speed is raised to make up for the drag in the air.
            double speed = Math.sqrt(jump[0] * jump[0] + jump[1] * jump[1] + jump[2] * jump[2]);
            double scale = (1 + speed) / speed;
            return new double[] { jump[0] * scale, jump[1], jump[2] * scale };
        }
        return null;
    }

    private static boolean standsOn(World world, int x, int y, int z) {
        return World.doesBlockHaveSolidTopSurface(world, x, y - 1, z) && world.isAirBlock(x, y, z)
            && world.isAirBlock(x, y + 1, z);
    }

    private static double[] optimal(EntityLiving mob, double x, double y, double z) {
        double[] best = null;
        for (int angle = 20; angle < 55; angle += 5) {
            double[] jump = forAngle(mob, x, y, z, angle);
            if (jump != null && (best == null || lengthSq(jump) < lengthSq(best))) best = jump;
        }
        return best;
    }

    private static double lengthSq(double[] v) {
        return v[0] * v[0] + v[1] * v[1] + v[2] * v[2];
    }

    private static double[] forAngle(EntityLiving mob, double x, double y, double z, int degrees) {
        double horizontalX = x - mob.posX, horizontalZ = z - mob.posZ;
        double length = Math.sqrt(horizontalX * horizontalX + horizontalZ * horizontalZ);
        if (length < 1.0E-4D) return null;
        // Aim half a block short of the middle of the landing block.
        x -= horizontalX / length * 0.5D;
        z -= horizontalZ / length * 0.5D;
        double dx = x - mob.posX, dy = y - mob.posY, dz = z - mob.posZ;
        double angle = Math.toRadians(degrees);
        double heading = Math.atan2(dz, dx);
        double distanceSq = dx * dx + dz * dz, distance = Math.sqrt(distanceSq);
        double sin = Math.sin(angle), cos = Math.cos(angle);
        double speedSq = distanceSq * GRAVITY / (distance * Math.sin(2 * angle) - 2 * dy * cos * cos);
        if (speedSq < 0) return null;
        double speed = Math.sqrt(speedSq);
        double forward = speed * cos, up = speed * sin;
        double headingSin = Math.sin(heading), headingCos = Math.cos(heading);
        int steps = MathHelper.ceiling_double_int(distance / forward) * 2;
        double travelled = 0, lastX = mob.posX, lastY = mob.posY, lastZ = mob.posZ;
        for (int i = 0; i < steps - 1; i++) {
            travelled += distance / steps;
            double rise = sin / cos * travelled - travelled * travelled * GRAVITY / (2 * speedSq * cos * cos);
            double nextX = mob.posX + travelled * headingCos, nextY = mob.posY + rise,
                nextZ = mob.posZ + travelled * headingSin;
            if (i > 0 && !clear(mob, lastX, lastY, lastZ, nextX, nextY, nextZ)) return null;
            lastX = nextX;
            lastY = nextY;
            lastZ = nextZ;
        }
        return new double[] { forward * headingCos * 0.95D, up * 0.95D, forward * headingSin * 0.95D };
    }

    /** Whether the mob's box can move from one point to the next without hitting a block. */
    private static boolean clear(EntityLiving mob, double x0, double y0, double z0, double x1, double y1, double z1) {
        double size = Math.min(mob.width, mob.height);
        double dx = x1 - x0, dy = y1 - y0, dz = z1 - z0;
        double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
        int steps = Math.max(MathHelper.ceiling_double_int(length / size), 1);
        double half = mob.width / 2;
        for (int i = 1; i <= steps; i++) {
            double f = i == steps ? 1 : i * size * 0.9D / length;
            double x = x0 + dx * f, y = y0 + dy * f, z = z0 + dz * f;
            AxisAlignedBB box = AxisAlignedBB.getBoundingBox(x - half, y, z - half, x + half, y + mob.height, z + half);
            if (!mob.worldObj.func_147461_a(box)
                .isEmpty()) return false;
        }
        return true;
    }
}
