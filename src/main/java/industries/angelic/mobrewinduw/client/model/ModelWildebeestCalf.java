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

import industries.angelic.mobrewinduw.common.entity.EntityWildebeest;

public class ModelWildebeestCalf extends AdvancedEntityModel<EntityWildebeest> {

    public AdvancedModelBox main_body;
    public AdvancedModelBox head_neck;
    public AdvancedModelBox arm_left_1;
    public AdvancedModelBox arm_right_1;
    public AdvancedModelBox leg_left_thigh;
    public AdvancedModelBox leg_right_thigh;
    public AdvancedModelBox body_tail;
    public AdvancedModelBox head_face;
    public AdvancedModelBox head_ear_left;
    public AdvancedModelBox head_ear_right;
    public AdvancedModelBox eye_left;
    public AdvancedModelBox eye_right;
    public AdvancedModelBox arm_left_2;
    public AdvancedModelBox arm_right_2;
    public AdvancedModelBox leg_left_calf;
    public AdvancedModelBox leg_right_calf;

    public ModelWildebeestCalf() {
        this.texWidth = 64;
        this.texHeight = 64;
        this.arm_left_1 = new AdvancedModelBox(this, 58, 48);
        this.arm_left_1.setRotationPoint(1.5f, 0.5f, -3.0f);
        this.arm_left_1.addBox(0.0f, -0.5f, -1.0f, 1.0f, 4.0f, 2.0f, 0.0f);
        this.arm_left_1.mirror = true;
        this.body_tail = new AdvancedModelBox(this, 36, 52);
        this.body_tail.setRotationPoint(0.0f, -1.0f, 4.51f);
        this.body_tail.addBox(-1.0f, 0.0f, 0.0f, 2.0f, 6.0f, 1.0f, 0.0f);
        this.setRotateAngle(this.body_tail, 0.27314404f, 0.0f, 0.0f);
        this.head_ear_right = new AdvancedModelBox(this, 15, 38);
        this.head_ear_right.mirror = true;
        this.head_ear_right.setRotationPoint(-1.5f, -1.0f, 1.0f);
        this.head_ear_right.addBox(-3.0f, -1.0f, 0.0f, 3.0f, 2.0f, 1.0f, 0.0f);
        this.setRotateAngle(this.head_ear_right, -0.13665928f, 0.63739425f, 0.31869712f);
        this.eye_left = new AdvancedModelBox(this, 14, 34);
        this.eye_left.mirror = true;
        this.eye_left.setRotationPoint(2.01f, -0.5f, 0.0f);
        this.eye_left.addBox(0.0f, -0.5f, -1.0f, 0.0f, 1.0f, 2.0f, 0.0f);
        this.head_ear_left = new AdvancedModelBox(this, 15, 38);
        this.head_ear_left.mirror = true;
        this.head_ear_left.setRotationPoint(1.5f, -1.0f, 1.0f);
        this.head_ear_left.addBox(0.0f, -1.0f, 0.0f, 3.0f, 2.0f, 1.0f, 0.0f);
        this.setRotateAngle(this.head_ear_left, -0.13665928f, -0.63739425f, -0.31869712f);
        this.head_neck = new AdvancedModelBox(this, 0, 55);
        this.head_neck.setRotationPoint(0.0f, 0.5f, -2.5f);
        this.head_neck.addBox(-1.5f, -1.5f, -6.0f, 3.0f, 4.0f, 5.0f, 0.0f);
        this.setRotateAngle(this.head_neck, -0.68294734f, 0.0f, 0.0f);
        this.arm_right_1 = new AdvancedModelBox(this, 58, 48);
        this.arm_right_1.setRotationPoint(-1.5f, 0.5f, -3.0f);
        this.arm_right_1.addBox(-1.0f, -0.5f, -1.0f, 1.0f, 4.0f, 2.0f, 0.0f);
        this.leg_left_calf = new AdvancedModelBox(this, 58, 48);
        this.leg_left_calf.mirror = true;
        this.leg_left_calf.setRotationPoint(1.01f, 1.5f, 0.0f);
        this.leg_left_calf.addBox(0.0f, 0.0f, 0.0f, 1.0f, 9.0f, 2.0f, 0.0f);
        this.leg_right_calf = new AdvancedModelBox(this, 58, 48);
        this.leg_right_calf.setRotationPoint(-1.01f, 1.5f, 0.0f);
        this.leg_right_calf.addBox(-1.0f, 0.0f, 0.0f, 1.0f, 9.0f, 2.0f, 0.0f);
        this.leg_right_thigh = new AdvancedModelBox(this, 54, 38);
        this.leg_right_thigh.setRotationPoint(-0.5f, 0.5f, 5.0f);
        this.leg_right_thigh.addBox(-2.0f, -1.5f, -2.5f, 2.0f, 5.0f, 3.0f, 0.0f);
        this.arm_right_2 = new AdvancedModelBox(this, 58, 50);
        this.arm_right_2.setRotationPoint(0.01f, 3.5f, 0.01f);
        this.arm_right_2.addBox(-1.0f, 0.0f, -1.0f, 1.0f, 7.0f, 2.0f, 0.0f);
        this.leg_left_thigh = new AdvancedModelBox(this, 54, 38);
        this.leg_left_thigh.mirror = true;
        this.leg_left_thigh.setRotationPoint(0.5f, 0.5f, 5.0f);
        this.leg_left_thigh.addBox(0.0f, -1.5f, -2.5f, 2.0f, 5.0f, 3.0f, 0.0f);
        this.eye_right = new AdvancedModelBox(this, 14, 34);
        this.eye_right.mirror = true;
        this.eye_right.setRotationPoint(-2.01f, -0.5f, 0.0f);
        this.eye_right.addBox(0.0f, -0.5f, -1.0f, 0.0f, 1.0f, 2.0f, 0.0f);
        this.arm_left_2 = new AdvancedModelBox(this, 58, 50);
        this.arm_left_2.setRotationPoint(0.01f, 3.5f, 0.01f);
        this.arm_left_2.addBox(0.0f, 0.0f, -1.0f, 1.0f, 7.0f, 2.0f, 0.0f);
        this.arm_left_2.mirror = true;
        this.head_face = new AdvancedModelBox(this, 16, 55);
        this.head_face.setRotationPoint(0.0f, 0.5f, -6.0f);
        this.head_face.addBox(-2.0f, -2.0f, -4.0f, 4.0f, 3.0f, 6.0f, 0.0f);
        this.setRotateAngle(this.head_face, 1.4570009f, 0.0f, 0.0f);
        this.main_body = new AdvancedModelBox(this, 36, 49);
        this.main_body.setRotationPoint(0.0f, 13.0f, 0.0f);
        this.main_body.addBox(-2.0f, -2.0f, -5.0f, 4.0f, 5.0f, 10.0f, 0.0f);
        this.main_body.addChild(this.arm_left_1);
        this.main_body.addChild(this.body_tail);
        this.head_face.addChild(this.head_ear_right);
        this.head_face.addChild(this.eye_left);
        this.head_face.addChild(this.head_ear_left);
        this.main_body.addChild(this.head_neck);
        this.main_body.addChild(this.arm_right_1);
        this.leg_left_thigh.addChild(this.leg_left_calf);
        this.leg_right_thigh.addChild(this.leg_right_calf);
        this.main_body.addChild(this.leg_right_thigh);
        this.arm_right_1.addChild(this.arm_right_2);
        this.main_body.addChild(this.leg_left_thigh);
        this.head_face.addChild(this.eye_right);
        this.arm_left_1.addChild(this.arm_left_2);
        this.head_neck.addChild(this.head_face);
        this.updateDefaultPose();
    }

    @Override
    public Iterable<BasicModelPart> parts() {
        return ImmutableList.of(this.main_body);
    }

    @Override
    public Iterable<AdvancedModelBox> getAllParts() {
        return ImmutableList.of(
            this.main_body,
            this.head_neck,
            this.arm_left_1,
            this.arm_right_1,
            this.leg_left_thigh,
            this.leg_right_thigh,
            this.body_tail,
            this.head_face,
            this.head_ear_left,
            this.head_ear_right,
            this.eye_left,
            this.eye_right,
            this.arm_left_2,
            this.arm_right_2,
            this.leg_left_calf,
            this.leg_right_calf);
    }

    @Override
    public void setupAnim(EntityWildebeest wildebeest, float limbSwing, float limbSwingAmount, float ageInTicks,
        float netHeadYaw, float headPitch) {
        this.resetToDefaultPose();
        this.main_body.setScale(
            (float) (1.0 + Math.sin(ageInTicks / 20.0f) * 0.06),
            (float) (1.0 + Math.sin(ageInTicks / 16.0f) * 0.06),
            1.0f);
        this.bob(this.main_body, 0.6f, 0.03f, false, ageInTicks / 20.0f, 2.0f);
        this.bob(this.arm_right_1, 0.6f, 0.03f, false, -ageInTicks / 20.0f, 2.0f);
        this.bob(this.arm_left_1, 0.6f, 0.03f, false, -ageInTicks / 20.0f, 2.0f);
        this.bob(this.leg_right_thigh, 0.6f, 0.03f, false, -ageInTicks / 20.0f, 2.0f);
        this.bob(this.leg_left_thigh, 0.6f, 0.03f, false, -ageInTicks / 20.0f, 2.0f);
        if (!wildebeest.isSleeping()) {
            this.faceTarget(netHeadYaw, headPitch, 3.0f, this.head_neck);
            this.faceTarget(netHeadYaw, headPitch, 3.0f, this.head_face);
        }
        if (!wildebeest.shouldRenderEyes()) {
            this.eye_right.setRotationPoint(-1.0f, -0.5f, 0.0f);
            this.eye_left.setRotationPoint(1.0f, -0.5f, 0.0f);
        }
        if (wildebeest.canMove()) {
            this.arm_right_1.rotateAngleX = MathHelper.cos((float) (limbSwing * 0.5f)) * 1.4f * limbSwingAmount;
            this.arm_left_1.rotateAngleX = MathHelper.cos((float) (limbSwing * 0.5f + (float) Math.PI)) * 1.4f
                * limbSwingAmount;
            this.leg_left_thigh.rotateAngleX = MathHelper.cos((float) (limbSwing * 0.5f + (float) Math.PI)) * 1.4f
                * limbSwingAmount;
            this.leg_right_thigh.rotateAngleX = MathHelper.cos((float) (limbSwing * 0.5f)) * 1.4f * limbSwingAmount;
        }
        if (wildebeest.sitProgress != 0) {
            this.progressRotation(this.leg_right_thigh, wildebeest.sitProgress, -1.5707964f, 0.13665928f, 0.0f, 40.0f);
            this.progressRotation(this.leg_left_thigh, wildebeest.sitProgress, -1.5707964f, -0.13665928f, 0.0f, 40.0f);
            this.progressRotation(this.arm_left_1, wildebeest.sitProgress, -0.91053826f, 0.0f, 0.0f, 40.0f);
            this.progressRotation(this.arm_right_1, wildebeest.sitProgress, -0.91053826f, 0.0f, 0.0f, 40.0f);
            this.progressRotation(this.arm_left_2, wildebeest.sitProgress, 2.4586453f, 0.0f, 0.0f, 40.0f);
            this.progressRotation(this.arm_right_2, wildebeest.sitProgress, 2.4586453f, 0.0f, 0.0f, 40.0f);
            this.progressPosition(this.main_body, wildebeest.sitProgress, 0.0f, 21.0f, 0.0f, 40.0f);
            this.progressPosition(this.arm_left_2, wildebeest.sitProgress, 0.01f, 3.5f, 0.01f, 40.0f);
            this.progressPosition(this.arm_right_2, wildebeest.sitProgress, 0.01f, 3.5f, 0.01f, 40.0f);
        }
        if (wildebeest.sleepProgress != 0) {
            this.progressRotation(
                this.leg_right_thigh,
                wildebeest.sleepProgress,
                -1.5707964f,
                0.13665928f,
                0.0f,
                40.0f);
            this.progressRotation(
                this.leg_left_thigh,
                wildebeest.sleepProgress,
                -1.5707964f,
                -0.13665928f,
                0.0f,
                40.0f);
            this.progressRotation(this.arm_left_1, wildebeest.sleepProgress, -0.91053826f, 0.0f, 0.0f, 40.0f);
            this.progressRotation(this.arm_right_1, wildebeest.sleepProgress, -0.91053826f, 0.0f, 0.0f, 40.0f);
            this.progressRotation(this.arm_left_2, wildebeest.sleepProgress, 2.4586453f, 0.0f, 0.0f, 40.0f);
            this.progressRotation(this.arm_right_2, wildebeest.sleepProgress, 2.4586453f, 0.0f, 0.0f, 40.0f);
            this.progressPosition(this.main_body, wildebeest.sleepProgress, 0.0f, 21.0f, 0.0f, 40.0f);
            this.progressPosition(this.arm_left_2, wildebeest.sleepProgress, 0.01f, 3.5f, 0.01f, 40.0f);
            this.progressPosition(this.arm_right_2, wildebeest.sleepProgress, 0.01f, 3.5f, 0.01f, 40.0f);
        }
    }
}
