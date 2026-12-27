/*
 * Derived from Untamed Wilds by RayTrace082 and contributors (GPL-3.0).
 * Modified for Minecraft 1.7.10 by the Mob Rewind contributors.
 */
package industries.angelic.mobrewinduw.client.model;

import net.minecraft.util.MathHelper;

import com.github.alexthe666.citadel.client.model.AdvancedEntityModel;
import com.github.alexthe666.citadel.client.model.AdvancedModelBox;
import com.github.alexthe666.citadel.client.model.basic.BasicModelPart;
import com.google.common.collect.ImmutableList;

import industries.angelic.mobrewinduw.common.entity.EntityManatee;

public class ModelManatee extends AdvancedEntityModel<EntityManatee> {

    public AdvancedModelBox body_main;
    public AdvancedModelBox body_torso;
    public AdvancedModelBox body_tail_1;
    public AdvancedModelBox head_face;
    public AdvancedModelBox arm_right;
    public AdvancedModelBox arm_left;
    public AdvancedModelBox head_snout_1;
    public AdvancedModelBox head_jaw;
    public AdvancedModelBox head_snout_2;
    public AdvancedModelBox body_tail_2;
    public AdvancedModelBox body_tail_3;
    public AdvancedModelBox body_tail_4;
    public AdvancedModelBox body_tail_5;
    public AdvancedModelBox body_tail_6;

    public ModelManatee() {
        this.texWidth = 128;
        this.texHeight = 64;
        this.head_jaw = new AdvancedModelBox(this, 0, 56);
        this.head_jaw.setRotationPoint(0.0f, 2.0f, -4.0f);
        this.head_jaw.addBox(-2.0f, 0.0f, -4.0f, 4.0f, 1.0f, 4.0f, 0.0f);
        this.setRotateAngle(this.head_jaw, -0.13665928f, 0.0f, 0.0f);
        this.body_tail_4 = new AdvancedModelBox(this, 84, 14);
        this.body_tail_4.setRotationPoint(0.0f, 0.0f, 3.0f);
        this.body_tail_4.addBox(-6.0f, -1.0f, 0.0f, 12.0f, 2.0f, 10.0f, 0.0f);
        this.head_snout_1 = new AdvancedModelBox(this, 28, 42);
        this.head_snout_1.setRotationPoint(0.0f, -0.99f, -6.0f);
        this.head_snout_1.addBox(-3.5f, -3.0f, -4.0f, 7.0f, 6.0f, 4.0f, 0.0f);
        this.body_main = new AdvancedModelBox(this, 0, 0);
        this.body_main.setRotationPoint(0.0f, 13.0f, 0.0f);
        this.body_main.addBox(-7.0f, -6.0f, -6.0f, 14.0f, 12.0f, 12.0f, 0.0f);
        this.arm_right = new AdvancedModelBox(this, 52, 34);
        this.arm_right.mirror = true;
        this.arm_right.setRotationPoint(-6.0f, 4.5f, -5.0f);
        this.arm_right.addBox(-6.0f, -0.5f, -2.0f, 6.0f, 2.0f, 5.0f, 0.0f);
        this.setRotateAngle(this.arm_right, 0.045553092f, 0.0f, -2.3675392f);
        this.body_tail_1 = new AdvancedModelBox(this, 52, 0);
        this.body_tail_1.setRotationPoint(0.0f, 0.0f, 5.0f);
        this.body_tail_1.addBox(-6.0f, -5.0f, 0.0f, 12.0f, 10.0f, 8.0f, 0.0f);
        this.setRotateAngle(this.body_tail_1, -0.091106184f, 0.0f, 0.0f);
        this.body_torso = new AdvancedModelBox(this, 0, 24);
        this.body_torso.setRotationPoint(0.0f, 0.0f, -6.0f);
        this.body_torso.addBox(-6.0f, -5.0f, -7.0f, 12.0f, 10.0f, 8.0f, 0.0f);
        this.setRotateAngle(this.body_torso, 0.045553092f, 0.0f, 0.0f);
        this.arm_left = new AdvancedModelBox(this, 52, 34);
        this.arm_left.setRotationPoint(6.0f, 4.5f, -5.0f);
        this.arm_left.addBox(0.0f, -0.5f, -2.0f, 6.0f, 2.0f, 5.0f, 0.0f);
        this.setRotateAngle(this.arm_left, 0.045553092f, 0.0f, 2.3675392f);
        this.body_tail_3 = new AdvancedModelBox(this, 92, 0);
        this.body_tail_3.setRotationPoint(0.0f, -0.5f, 7.0f);
        this.body_tail_3.addBox(-3.0f, -2.5f, 0.0f, 6.0f, 5.0f, 8.0f, 0.0f);
        this.setRotateAngle(this.body_tail_3, 0.091106184f, 0.0f, 0.0f);
        this.head_face = new AdvancedModelBox(this, 0, 42);
        this.head_face.setRotationPoint(0.0f, 0.0f, -6.0f);
        this.head_face.addBox(-4.0f, -4.0f, -6.0f, 8.0f, 7.0f, 6.0f, 0.0f);
        this.setRotateAngle(this.head_face, 0.045553092f, 0.0f, 0.0f);
        this.body_tail_5 = new AdvancedModelBox(this, 90, 26);
        this.body_tail_5.mirror = true;
        this.body_tail_5.setRotationPoint(0.0f, 0.0f, 3.0f);
        this.body_tail_5.addBox(-14.0f, -1.0f, -1.0f, 12.0f, 2.0f, 6.0f, 0.0f);
        this.setRotateAngle(this.body_tail_5, 0.0f, 0.59184116f, 0.0f);
        this.body_tail_6 = new AdvancedModelBox(this, 90, 26);
        this.body_tail_6.setRotationPoint(0.0f, 0.0f, 3.0f);
        this.body_tail_6.addBox(2.0f, -1.0f, -1.0f, 12.0f, 2.0f, 6.0f, 0.0f);
        this.setRotateAngle(this.body_tail_6, 0.0f, -0.59184116f, 0.0f);
        this.head_snout_2 = new AdvancedModelBox(this, 30, 54);
        this.head_snout_2.setRotationPoint(0.0f, 0.82f, -0.8f);
        this.head_snout_2.addBox(-4.0f, -3.0f, -4.0f, 8.0f, 6.0f, 4.0f, 0.0f);
        this.setRotateAngle(this.head_snout_2, -0.22759093f, 0.0f, 0.0f);
        this.body_tail_2 = new AdvancedModelBox(this, 52, 18);
        this.body_tail_2.setRotationPoint(0.0f, 0.0f, 7.0f);
        this.body_tail_2.addBox(-5.0f, -4.0f, 0.0f, 10.0f, 7.0f, 8.0f, 0.0f);
        this.setRotateAngle(this.body_tail_2, -0.091106184f, 0.0f, 0.0f);
        this.head_face.addChild(this.head_jaw);
        this.body_tail_3.addChild(this.body_tail_4);
        this.head_face.addChild(this.head_snout_1);
        this.body_torso.addChild(this.arm_right);
        this.body_main.addChild(this.body_tail_1);
        this.body_main.addChild(this.body_torso);
        this.body_torso.addChild(this.arm_left);
        this.body_tail_2.addChild(this.body_tail_3);
        this.body_torso.addChild(this.head_face);
        this.body_tail_3.addChild(this.body_tail_5);
        this.body_tail_3.addChild(this.body_tail_6);
        this.head_snout_1.addChild(this.head_snout_2);
        this.body_tail_1.addChild(this.body_tail_2);
        this.updateDefaultPose();
    }

    @Override
    public Iterable<BasicModelPart> parts() {
        return ImmutableList.of(this.body_main);
    }

    @Override
    public Iterable<AdvancedModelBox> getAllParts() {
        return ImmutableList.of(
            this.body_main,
            this.body_torso,
            this.body_tail_1,
            this.head_face,
            this.arm_right,
            this.arm_left,
            this.head_snout_1,
            this.head_jaw,
            this.head_snout_2,
            this.body_tail_2,
            this.body_tail_3,
            this.body_tail_4,
            this.body_tail_5,
            this.body_tail_6);
    }

    @Override
    public void setupAnim(EntityManatee manatee, float limbSwing, float limbSwingAmount, float ageInTicks,
        float netHeadYaw, float headPitch) {
        float f = ageInTicks - (float) manatee.ticksExisted / 20.0f;
        this.resetToDefaultPose();
        float globalSpeed = 0.6f;
        float globalDegree = 0.6f;
        this.head_snout_2.setScale(1, 1, 1);
        if (manatee.isEating()) {
            this.head_snout_2.setScale(
                (float) (1.0 + Math.sin(ageInTicks / 6.0f) * (double) 0.08f
                    + Math.sin(ageInTicks / 2.0f) * (double) 0.1f),
                (float) (1.0 + Math.sin(ageInTicks / 8.0f) * (double) 0.04f),
                1.0f);
        }
        if (manatee.isInWater()) {
            this.setRotateAngle(this.body_main, manatee.rotationPitch * ((float) Math.PI / 180), 0.0f, 0.0f);
        }
        float partialTicks = ageInTicks - (float) manatee.ticksExisted;
        float renderYaw = manatee.tailYaw(0, partialTicks);
        this.body_tail_1.rotateAngleY += this.smartClamp(manatee.tailYaw(15, partialTicks) - renderYaw, -40, 40)
            * ((float) Math.PI / 180)
            * 0.3f;
        this.body_tail_2.rotateAngleY += this.smartClamp(manatee.tailYaw(17, partialTicks) - renderYaw, -40, 40)
            * ((float) Math.PI / 180)
            * 0.3f;
        this.body_main.rotateAngleZ += this.smartClamp(manatee.tailYaw(7, partialTicks) - renderYaw, -20, 20)
            * ((float) Math.PI / 180)
            * 0.3f;
        this.walk(
            this.body_main,
            globalSpeed * 0.2f,
            globalDegree * 0.2f,
            true,
            0.0f,
            0.0f,
            f,
            Math.max(0.4f, limbSwingAmount));
        this.walk(
            this.body_tail_1,
            globalSpeed * 0.2f,
            globalDegree * 0.6f,
            true,
            1.2f,
            0.0f,
            f,
            Math.max(0.4f, limbSwingAmount));
        this.walk(
            this.body_tail_2,
            globalSpeed * 0.2f,
            globalDegree * 0.6f,
            true,
            2.4f,
            0.0f,
            f,
            Math.max(0.4f, limbSwingAmount));
        this.walk(
            this.body_tail_3,
            globalSpeed * 0.2f,
            globalDegree * 0.4f,
            true,
            3.6f,
            0.0f,
            f,
            Math.max(0.4f, limbSwingAmount));
    }

    private static float smartClamp(float angle, int min, int max) {
        return MathHelper.clamp_float(MathHelper.wrapAngleTo180_float(angle), min, max);
    }
}
