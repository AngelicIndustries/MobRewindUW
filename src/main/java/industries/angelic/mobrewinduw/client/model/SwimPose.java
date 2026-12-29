package industries.angelic.mobrewinduw.client.model;

import net.minecraft.util.MathHelper;

import com.github.alexthe666.citadel.client.model.AdvancedModelBox;

/** Swimming mammals tread water at rest and lean only slightly when looking up or down. */
final class SwimPose {

    private SwimPose() {}

    static void tilt(AdvancedModelBox body, float headPitch, float swim) {
        float pitch = MathHelper.clamp_float(headPitch * 0.25F - 10F, -25F, 25F);
        body.rotateAngleX += ((float) Math.toRadians(pitch) - body.defaultRotationX) * swim;
    }

    static float stroke(float swim, float movement) {
        return swim * Math.min(0.5F, 0.18F + movement);
    }
}
