/*
 * Derived from Untamed Wilds by RayTrace082 and contributors (GPL-3.0).
 * Modified for Minecraft 1.7.10 by the Mob Rewind contributors.
 */
package industries.angelic.mobrewinduw.client.model;

import com.github.alexthe666.citadel.animation.IAnimatedEntity;
import com.github.alexthe666.citadel.client.model.AdvancedEntityModel;
import com.github.alexthe666.citadel.client.model.AdvancedModelBox;
import com.github.alexthe666.citadel.client.model.ModelAnimator;
import com.github.alexthe666.citadel.client.model.basic.BasicModelPart;
import com.google.common.collect.ImmutableList;

import industries.angelic.mobrewinduw.common.entity.EntityWildebeest;

public class ModelWildebeest extends AdvancedEntityModel<EntityWildebeest> {

    public AdvancedModelBox body_main;
    public AdvancedModelBox leg_right_thigh;
    public AdvancedModelBox leg_left_thigh;
    public AdvancedModelBox arm_right_1;
    public AdvancedModelBox arm_left_1;
    public AdvancedModelBox body_tail;
    public AdvancedModelBox head_neck;
    public AdvancedModelBox body_back;
    public AdvancedModelBox leg_right_calf;
    public AdvancedModelBox leg_left_calf;
    public AdvancedModelBox arm_right_2;
    public AdvancedModelBox arm_left_2;
    public AdvancedModelBox body_tail_hair;
    public AdvancedModelBox head_main;
    public AdvancedModelBox shape15;
    public AdvancedModelBox shape84;
    public AdvancedModelBox head_snout;
    public AdvancedModelBox head_jaw;
    public AdvancedModelBox head_ear_right;
    public AdvancedModelBox head_ear_left;
    public AdvancedModelBox head_eye_right;
    public AdvancedModelBox eye_left;
    public AdvancedModelBox head_horn_left;
    public AdvancedModelBox head_horn_right;
    private final ModelAnimator animator;

    public ModelWildebeest() {
        this.texWidth = 64;
        this.texHeight = 64;
        this.head_jaw = new AdvancedModelBox(this, 14, 46);
        this.head_jaw.setRotationPoint(0.0f, 0.0f, -5.0f);
        this.head_jaw.addBox(-2.0f, 0.0f, -3.0f, 4.0f, 1.0f, 3.0f, 0.0f);
        this.head_eye_right = new AdvancedModelBox(this, 14, 34);
        this.head_eye_right.setRotationPoint(-2.01f, -1.5f, -2.0f);
        this.head_eye_right.addBox(0.0f, -0.5f, -1.0f, 0.0f, 1.0f, 2.0f, 0.0f);
        this.leg_right_thigh = new AdvancedModelBox(this, 42, 0);
        this.leg_right_thigh.setRotationPoint(-1.3f, 1.5f, 7.6f);
        this.leg_right_thigh.addBox(-2.0f, -2.5f, -2.5f, 2.0f, 7.0f, 5.0f, 0.0f);
        this.setRotateAngle(this.leg_right_thigh, -4.3404586E-16f, 0.0f, 0.0f);
        this.head_ear_right = new AdvancedModelBox(this, 14, 38);
        this.head_ear_right.setRotationPoint(-2.0f, 0.0f, 0.0f);
        this.head_ear_right.addBox(-3.0f, -1.0f, -1.0f, 3.0f, 1.0f, 2.0f, 0.0f);
        this.setRotateAngle(this.head_ear_right, 0.7740535f, -0.31869712f, -0.045553092f);
        this.arm_right_1 = new AdvancedModelBox(this, 46, 12);
        this.arm_right_1.setRotationPoint(-2.0f, 1.5f, -4.5f);
        this.arm_right_1.addBox(-1.0f, -1.5f, -1.0f, 2.0f, 7.0f, 2.0f, 0.0f);
        this.arm_right_2 = new AdvancedModelBox(this, 54, 12);
        this.arm_right_2.setRotationPoint(-0.01f, 4.5f, 0.01f);
        this.arm_right_2.addBox(-1.0f, -1.0f, -1.0f, 2.0f, 9.0f, 2.0f, 0.0f);
        this.head_neck = new AdvancedModelBox(this, 38, 22);
        this.head_neck.setRotationPoint(0.0f, -3.0f, -7.0f);
        this.head_neck.addBox(-1.5f, -2.0f, -5.0f, 3.0f, 6.0f, 9.0f, 0.0f);
        this.setRotateAngle(this.head_neck, -0.4098033f, 0.0f, 0.0f);
        this.leg_left_thigh = new AdvancedModelBox(this, 42, 0);
        this.leg_left_thigh.mirror = true;
        this.leg_left_thigh.setRotationPoint(1.3f, 1.5f, 7.6f);
        this.leg_left_thigh.addBox(0.0f, -2.5f, -2.5f, 2.0f, 7.0f, 5.0f, 0.0f);
        this.setRotateAngle(this.leg_left_thigh, -3.7203932E-16f, 0.0f, 0.0f);
        this.head_snout = new AdvancedModelBox(this, 0, 46);
        this.head_snout.setRotationPoint(0.0f, -2.0f, -5.0f);
        this.head_snout.addBox(-2.0f, -1.0f, -3.0f, 4.0f, 3.0f, 3.0f, 0.0f);
        this.head_horn_left = new AdvancedModelBox(this, 18, 0);
        this.head_horn_left.setRotationPoint(1.0f, -2.0f, -0.5f);
        this.head_horn_left.addBox(0.0f, -1.0f, 0.0f, 4.0f, 2.0f, 2.0f, 0.0f);
        this.setRotateAngle(this.head_horn_left, 0.045553092f, 0.091106184f, -0.3642502f);
        this.body_tail = new AdvancedModelBox(this, 31, 0);
        this.body_tail.setRotationPoint(0.0f, -2.0f, 9.5f);
        this.body_tail.addBox(-1.0f, 0.0f, -1.0f, 2.0f, 3.0f, 2.0f, 0.0f);
        this.setRotateAngle(this.body_tail, 0.18203785f, 0.0f, 0.0f);
        this.head_main = new AdvancedModelBox(this, 0, 36);
        this.head_main.setRotationPoint(0.0f, -1.0f, -4.0f);
        this.head_main.addBox(-2.0f, -3.0f, -5.0f, 4.0f, 4.0f, 6.0f, 0.0f);
        this.setRotateAngle(this.head_main, 1.3658947f, 0.0f, 0.0f);
        this.body_back = new AdvancedModelBox(this, 0, 17);
        this.body_back.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.body_back.addBox(-2.5f, -4.0f, 1.0f, 5.0f, 8.0f, 9.0f, 0.0f);
        this.eye_left = new AdvancedModelBox(this, 14, 34);
        this.eye_left.mirror = true;
        this.eye_left.setRotationPoint(2.01f, -1.5f, -2.0f);
        this.eye_left.addBox(0.0f, -0.5f, -1.0f, 0.0f, 1.0f, 2.0f, 0.0f);
        this.leg_left_calf = new AdvancedModelBox(this, 56, 0);
        this.leg_left_calf.mirror = true;
        this.leg_left_calf.setRotationPoint(0.9f, 2.5f, 2.0f);
        this.leg_left_calf.addBox(-1.0f, 0.0f, -1.0f, 2.0f, 10.0f, 2.0f, 0.0f);
        this.setRotateAngle(this.leg_left_calf, 6.200655E-17f, 0.0f, 0.0f);
        this.head_horn_right = new AdvancedModelBox(this, 18, 0);
        this.head_horn_right.mirror = true;
        this.head_horn_right.setRotationPoint(-1.0f, -2.0f, -0.5f);
        this.head_horn_right.addBox(-4.0f, -1.0f, 0.0f, 4.0f, 2.0f, 2.0f, 0.0f);
        this.setRotateAngle(this.head_horn_right, 0.045553092f, -0.091106184f, 0.3642502f);
        this.arm_left_1 = new AdvancedModelBox(this, 46, 12);
        this.arm_left_1.mirror = true;
        this.arm_left_1.setRotationPoint(2.0f, 1.5f, -4.5f);
        this.arm_left_1.addBox(-1.0f, -1.5f, -1.0f, 2.0f, 7.0f, 2.0f, 0.0f);
        this.setRotateAngle(this.arm_left_1, -6.200655E-17f, 0.0f, 0.0f);
        this.body_tail_hair = new AdvancedModelBox(this, 30, 5);
        this.body_tail_hair.setRotationPoint(0.0f, 2.0f, 0.0f);
        this.body_tail_hair.addBox(-1.5f, 0.0f, -1.5f, 3.0f, 10.0f, 3.0f, 0.0f);
        this.shape15 = new AdvancedModelBox(this, 32, 37);
        this.shape15.setRotationPoint(0.0f, -2.0f, -1.0f);
        this.shape15.addBox(-1.0f, -2.0f, -5.0f, 2.0f, 2.0f, 10.0f, 0.0f);
        this.arm_left_2 = new AdvancedModelBox(this, 54, 12);
        this.arm_left_2.mirror = true;
        this.arm_left_2.setRotationPoint(0.01f, 4.5f, 0.01f);
        this.arm_left_2.addBox(-1.0f, -1.0f, -1.0f, 2.0f, 9.0f, 2.0f, 0.0f);
        this.head_ear_left = new AdvancedModelBox(this, 14, 38);
        this.head_ear_left.mirror = true;
        this.head_ear_left.setRotationPoint(2.0f, 0.0f, 0.0f);
        this.head_ear_left.addBox(0.0f, -1.0f, -1.0f, 3.0f, 1.0f, 2.0f, 0.0f);
        this.setRotateAngle(this.head_ear_left, 0.7740535f, 0.31869712f, 0.045553092f);
        this.body_main = new AdvancedModelBox(this, 0, 0);
        this.body_main.setRotationPoint(0.0f, 10.0f, 0.0f);
        this.body_main.addBox(-2.5f, -5.0f, -7.0f, 5.0f, 9.0f, 8.0f, 0.0f);
        this.setRotateAngle(this.body_main, 4.960524E-16f, 0.0f, 0.0f);
        this.leg_right_calf = new AdvancedModelBox(this, 56, 0);
        this.leg_right_calf.setRotationPoint(-0.9f, 2.5f, 2.0f);
        this.leg_right_calf.addBox(-1.0f, 0.0f, -1.0f, 2.0f, 10.0f, 2.0f, 0.0f);
        this.setRotateAngle(this.leg_right_calf, 6.200655E-17f, 0.0f, 0.0f);
        this.shape84 = new AdvancedModelBox(this, 24, 30);
        this.shape84.setRotationPoint(0.0f, 3.5f, -2.5f);
        this.shape84.addBox(0.0f, 0.0f, -2.0f, 0.0f, 4.0f, 6.0f, 0.0f);
        this.setRotateAngle(this.shape84, 0.18203785f, 0.0f, 0.0f);
        this.head_main.addChild(this.head_jaw);
        this.head_main.addChild(this.head_eye_right);
        this.body_main.addChild(this.leg_right_thigh);
        this.head_main.addChild(this.head_ear_right);
        this.body_main.addChild(this.arm_right_1);
        this.arm_right_1.addChild(this.arm_right_2);
        this.body_main.addChild(this.head_neck);
        this.body_main.addChild(this.leg_left_thigh);
        this.head_main.addChild(this.head_snout);
        this.head_main.addChild(this.head_horn_left);
        this.body_main.addChild(this.body_tail);
        this.head_neck.addChild(this.head_main);
        this.body_main.addChild(this.body_back);
        this.head_main.addChild(this.eye_left);
        this.leg_left_thigh.addChild(this.leg_left_calf);
        this.head_main.addChild(this.head_horn_right);
        this.body_main.addChild(this.arm_left_1);
        this.body_tail.addChild(this.body_tail_hair);
        this.head_neck.addChild(this.shape15);
        this.arm_left_1.addChild(this.arm_left_2);
        this.head_main.addChild(this.head_ear_left);
        this.leg_right_thigh.addChild(this.leg_right_calf);
        this.head_neck.addChild(this.shape84);
        this.animator = ModelAnimator.create();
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
            this.leg_right_thigh,
            this.leg_left_thigh,
            this.arm_right_1,
            this.arm_left_1,
            this.body_tail,
            this.head_neck,
            this.body_back,
            this.leg_right_calf,
            this.leg_left_calf,
            this.arm_right_2,
            this.arm_left_2,
            this.body_tail_hair,
            this.head_main,
            this.shape15,
            this.shape84,
            this.head_snout,
            this.head_jaw,
            this.head_ear_right,
            this.head_ear_left,
            this.head_eye_right,
            this.eye_left,
            this.head_horn_left,
            this.head_horn_right);
    }

    private void animate(IAnimatedEntity entityIn) {
        this.animator.update(entityIn);
        this.animator.setAnimation(EntityWildebeest.IDLE_TALK);
        this.animator.startKeyframe(10);
        this.rotate(this.animator, this.head_neck, -5.22f, 0.0f, 0.0f);
        this.rotate(this.animator, this.head_jaw, 26.09f, 0.0f, 0.0f);
        this.rotate(this.animator, this.head_main, -26.09f, 0.0f, 0.0f);
        this.animator.endKeyframe();
        this.animator.resetKeyframe(10);
        this.animator.setAnimation(EntityWildebeest.IDLE_SHAKE);
        this.animator.startKeyframe(8);
        this.animator.move(this.head_neck, 0.0f, 0.0f, -1.0f);
        this.rotate(this.animator, this.head_neck, 5.22f, 28.7f, -15.65f);
        this.rotate(this.animator, this.head_main, 20.87f, -20.87f, -15.65f);
        this.animator.endKeyframe();
        int head_offset = -1;
        for (int i = 0; i < 6; ++i) {
            this.animator.startKeyframe(4);
            this.rotate(this.animator, this.head_neck, 5.22f, 28.7f * head_offset, -15.65f * head_offset);
            this.rotate(this.animator, this.head_main, 20.87f, -20.87f * head_offset, -15.65f * head_offset);
            head_offset *= -1;
            this.animator.endKeyframe();
        }
        this.animator.resetKeyframe(8);
        this.animator.setAnimation(EntityWildebeest.HOP);
        this.animator.startKeyframe(4);
        this.animator.move(this.body_main, 0.0f, 0.0f, 3.0f);
        this.rotate(this.animator, this.body_main, -20.87f, 0.0f, 0.0f);
        this.rotate(this.animator, this.head_neck, 20.87f, 0.0f, 0.0f);
        this.animator.move(this.leg_right_thigh, 0.0f, -1.5f, 0.0f);
        this.rotate(this.animator, this.leg_right_thigh, -7.83f, 0.0f, 0.0f);
        this.rotate(this.animator, this.leg_right_calf, 13.04f, 0.0f, 0.0f);
        this.animator.move(this.leg_left_thigh, 0.0f, -1.5f, 0.0f);
        this.rotate(this.animator, this.leg_left_thigh, -7.83f, 0.0f, 0.0f);
        this.rotate(this.animator, this.leg_left_calf, 13.04f, 0.0f, 0.0f);
        this.rotate(this.animator, this.arm_right_1, -62.61f, 0.0f, 0.0f);
        this.rotate(this.animator, this.arm_right_2, 78.26f, 0.0f, 0.0f);
        this.rotate(this.animator, this.arm_left_1, -33.91f, 0.0f, 0.0f);
        this.rotate(this.animator, this.arm_left_2, 65.22f, 0.0f, 0.0f);
        this.animator.endKeyframe();
        this.animator.startKeyframe(4);
        this.animator.move(this.body_main, 0.0f, -6.0f, 0.0f);
        this.rotate(this.animator, this.body_main, 13.04f, 0.0f, 0.0f);
        this.rotate(this.animator, this.head_neck, 20.87f, 0.0f, 0.0f);
        this.rotate(this.animator, this.leg_right_thigh, 20.87f, 0.0f, 0.0f);
        this.rotate(this.animator, this.leg_right_calf, 18.26f, 0.0f, 0.0f);
        this.rotate(this.animator, this.leg_left_thigh, 20.87f, 0.0f, 0.0f);
        this.rotate(this.animator, this.leg_left_calf, 18.26f, 0.0f, 0.0f);
        this.rotate(this.animator, this.arm_right_1, -62.61f, 0.0f, 0.0f);
        this.rotate(this.animator, this.arm_right_2, 13.04f, 0.0f, 0.0f);
        this.rotate(this.animator, this.arm_left_1, -62.61f, 0.0f, 0.0f);
        this.rotate(this.animator, this.arm_left_2, 13.04f, 0.0f, 0.0f);
        this.rotate(this.animator, this.body_tail, 62.61f, 0.0f, 0.0f);
        this.animator.endKeyframe();
        this.animator.startKeyframe(4);
        this.animator.move(this.body_main, 0.0f, 1.0f, 0.0f);
        this.rotate(this.animator, this.body_main, 26.09f, 0.0f, 0.0f);
        this.rotate(this.animator, this.leg_right_thigh, -18.26f, 0.0f, 0.0f);
        this.rotate(this.animator, this.leg_right_calf, 18.26f, 0.0f, 0.0f);
        this.rotate(this.animator, this.leg_left_thigh, -18.26f, 0.0f, 0.0f);
        this.rotate(this.animator, this.leg_left_calf, 18.26f, 0.0f, 0.0f);
        this.rotate(this.animator, this.arm_right_1, -62.61f, 0.0f, 0.0f);
        this.rotate(this.animator, this.arm_right_2, 13.04f, 0.0f, 0.0f);
        this.rotate(this.animator, this.arm_left_1, -62.61f, 0.0f, 0.0f);
        this.rotate(this.animator, this.arm_left_2, 13.04f, 0.0f, 0.0f);
        this.animator.endKeyframe();
        this.animator.resetKeyframe(3);
        this.animator.setAnimation(EntityWildebeest.EAT);
        this.animator.startKeyframe(10);
        this.animator.move(this.body_main, 0.0f, 2.3f, 0.0f);
        this.rotate(this.animator, this.body_main, 26.09f, 0.0f, 0.0f);
        this.rotate(this.animator, this.leg_right_thigh, -26.09f, 0.0f, 0.0f);
        this.rotate(this.animator, this.leg_left_thigh, -26.09f, 0.0f, 0.0f);
        this.animator.move(this.arm_right_1, 0.0f, -2.0f, 1.0f);
        this.rotate(this.animator, this.arm_right_1, 0.0f, 0.0f, 15.65f);
        this.rotate(this.animator, this.arm_right_2, -41.74f, 0.0f, 0.0f);
        this.animator.move(this.arm_left_1, 0.0f, -2.0f, 1.0f);
        this.rotate(this.animator, this.arm_left_1, 0.0f, 0.0f, -15.65f);
        this.rotate(this.animator, this.arm_left_2, -41.74f, 0.0f, 0.0f);
        this.animator.endKeyframe();
        this.animator.startKeyframe(8);
        this.animator.move(this.body_main, 0.0f, 2.3f, 0.0f);
        this.rotate(this.animator, this.body_main, 26.09f, 0.0f, 0.0f);
        this.rotate(this.animator, this.head_neck, 65.21f, 10.43f, 0.0f);
        this.rotate(this.animator, this.head_main, -36.52f, 0.0f, 0.0f);
        this.rotate(this.animator, this.head_jaw, 23.48f, 0.0f, 0.0f);
        this.rotate(this.animator, this.leg_right_thigh, -26.09f, 0.0f, 0.0f);
        this.rotate(this.animator, this.leg_left_thigh, -26.09f, 0.0f, 0.0f);
        this.animator.move(this.arm_right_1, 0.0f, -2.0f, 1.0f);
        this.rotate(this.animator, this.arm_right_1, 0.0f, 0.0f, 15.65f);
        this.rotate(this.animator, this.arm_right_2, -41.74f, 0.0f, 0.0f);
        this.animator.move(this.arm_left_1, 0.0f, -2.0f, 1.0f);
        this.rotate(this.animator, this.arm_left_1, 0.0f, 0.0f, -15.65f);
        this.rotate(this.animator, this.arm_left_2, -41.74f, 0.0f, 0.0f);
        this.animator.endKeyframe();
        this.animator.startKeyframe(6);
        this.animator.move(this.body_main, 0.0f, 2.3f, 0.0f);
        this.rotate(this.animator, this.body_main, 26.09f, 0.0f, 0.0f);
        this.rotate(this.animator, this.head_neck, 65.21f, 0.0f, 0.0f);
        this.rotate(this.animator, this.head_main, -36.52f, 0.0f, 0.0f);
        this.rotate(this.animator, this.head_jaw, 0.0f, 0.0f, 0.0f);
        this.rotate(this.animator, this.leg_right_thigh, -26.09f, 0.0f, 0.0f);
        this.rotate(this.animator, this.leg_left_thigh, -26.09f, 0.0f, 0.0f);
        this.animator.move(this.arm_right_1, 0.0f, -2.0f, 1.0f);
        this.rotate(this.animator, this.arm_right_1, 0.0f, 0.0f, 15.65f);
        this.rotate(this.animator, this.arm_right_2, -41.74f, 0.0f, 0.0f);
        this.animator.move(this.arm_left_1, 0.0f, -2.0f, 1.0f);
        this.rotate(this.animator, this.arm_left_1, 0.0f, 0.0f, -15.65f);
        this.rotate(this.animator, this.arm_left_2, -41.74f, 0.0f, 0.0f);
        this.animator.endKeyframe();
        this.animator.startKeyframe(6);
        this.animator.move(this.body_main, 0.0f, 2.3f, 0.0f);
        this.rotate(this.animator, this.body_main, 26.09f, 0.0f, 0.0f);
        this.rotate(this.animator, this.head_neck, 65.21f, -10.43f, 0.0f);
        this.rotate(this.animator, this.head_main, -36.52f, 0.0f, 0.0f);
        this.rotate(this.animator, this.head_jaw, 23.48f, 0.0f, 0.0f);
        this.rotate(this.animator, this.leg_right_thigh, -26.09f, 0.0f, 0.0f);
        this.rotate(this.animator, this.leg_left_thigh, -26.09f, 0.0f, 0.0f);
        this.animator.move(this.arm_right_1, 0.0f, -2.0f, 1.0f);
        this.rotate(this.animator, this.arm_right_1, 0.0f, 0.0f, 15.65f);
        this.rotate(this.animator, this.arm_right_2, -41.74f, 0.0f, 0.0f);
        this.animator.move(this.arm_left_1, 0.0f, -2.0f, 1.0f);
        this.rotate(this.animator, this.arm_left_1, 0.0f, 0.0f, -15.65f);
        this.rotate(this.animator, this.arm_left_2, -41.74f, 0.0f, 0.0f);
        this.animator.endKeyframe();
        this.animator.resetKeyframe(8);
    }

    @Override
    public void setupAnim(EntityWildebeest wildebeest, float limbSwing, float limbSwingAmount, float ageInTicks,
        float netHeadYaw, float headPitch) {
        this.resetToDefaultPose();
        this.animate(wildebeest);
        float globalSpeed = 2.0f;
        float globalDegree = 1.0f;
        limbSwingAmount *= 4.0f;
        if (limbSwingAmount > 0.3f) {
            limbSwingAmount = 0.3f;
        }
        this.head_neck.setScale(0.9f, 1, 1);
        if (!wildebeest.shouldRenderEyes()) {
            this.head_eye_right.setRotationPoint(-1.0f, -1.5f, -2.0f);
            this.eye_left.setRotationPoint(1.0f, -1.5f, -2.0f);
        }
        if (!wildebeest.isSleeping()) {
            this.faceTarget(netHeadYaw, headPitch, 3.0f, this.head_neck);
            this.faceTarget(netHeadYaw, headPitch, 3.0f, this.head_main);
        }
        this.body_main.setScale(
            (float) (1.0 + Math.sin(ageInTicks / 20.0f) * 0.06),
            (float) (1.0 + Math.sin(ageInTicks / 16.0f) * 0.06),
            1.0f);
        this.body_back.setScale(
            (float) (1.0 + Math.sin(ageInTicks / 20.0f) * 0.06),
            (float) (1.0 + Math.sin(ageInTicks / 16.0f) * 0.06),
            1.0f);
        this.bob(this.body_main, 0.4f * globalSpeed, 0.03f, false, ageInTicks / 20.0f, 2.0f);
        this.bob(this.arm_right_1, 0.4f * globalSpeed, 0.03f, false, -ageInTicks / 20.0f, 2.0f);
        this.bob(this.arm_left_1, 0.4f * globalSpeed, 0.03f, false, -ageInTicks / 20.0f, 2.0f);
        this.bob(this.leg_right_thigh, 0.4f * globalSpeed, 0.03f, false, -ageInTicks / 20.0f, 2.0f);
        this.bob(this.leg_left_thigh, 0.4f * globalSpeed, 0.03f, false, -ageInTicks / 20.0f, 2.0f);
        this.walk(
            this.head_neck,
            0.4f * globalSpeed,
            0.03f * globalDegree,
            false,
            0.0f,
            0.0f,
            ageInTicks / 20.0f,
            2.0f);
        if (wildebeest.canMove()) {
            this.walk(this.arm_right_1, 0.5f * globalSpeed, globalDegree, true, 0.0f, 0.0f, limbSwing, limbSwingAmount);
            this.walk(
                this.arm_right_2,
                0.5f * globalSpeed,
                0.6f * globalDegree,
                true,
                0.2f,
                0.2f,
                limbSwing,
                limbSwingAmount);
            this.bob(this.arm_left_1, 0.5f * globalSpeed, 0.8f, false, limbSwing, limbSwingAmount);
            this.walk(this.arm_left_1, 0.5f * globalSpeed, globalDegree, true, 1.6f, 0.0f, limbSwing, limbSwingAmount);
            this.walk(
                this.arm_left_2,
                0.5f * globalSpeed,
                0.6f * globalDegree,
                true,
                2.6f,
                0.2f,
                limbSwing,
                limbSwingAmount);
            this.bob(this.leg_right_thigh, 0.5f * globalSpeed, 0.8f, false, limbSwing, limbSwingAmount);
            this.walk(
                this.leg_right_thigh,
                0.5f * globalSpeed,
                globalDegree,
                true,
                0.2f,
                0.0f,
                limbSwing,
                limbSwingAmount);
            this.walk(
                this.leg_right_calf,
                0.5f * globalSpeed,
                0.6f * globalDegree,
                true,
                0.4f,
                0.2f,
                limbSwing,
                limbSwingAmount);
            this.bob(this.leg_left_thigh, 0.5f * globalSpeed, 0.8f, false, limbSwing, limbSwingAmount);
            this.walk(
                this.leg_left_thigh,
                0.5f * globalSpeed,
                globalDegree,
                true,
                1.8f,
                0.0f,
                limbSwing,
                limbSwingAmount);
            this.walk(
                this.leg_left_calf,
                0.5f * globalSpeed,
                0.6f * globalDegree,
                true,
                2.8f,
                0.2f,
                limbSwing,
                limbSwingAmount);
            this.walk(
                this.head_neck,
                0.6f * globalSpeed,
                0.4f * globalDegree,
                false,
                0.0f,
                0.0f,
                limbSwing,
                limbSwingAmount);
            this.walk(
                this.head_main,
                0.6f * globalSpeed,
                0.3f * globalDegree,
                true,
                0.0f,
                0.0f,
                limbSwing,
                limbSwingAmount);
            this.bob(this.body_main, 1.0f * globalSpeed, 0.3f * globalDegree, true, limbSwing, limbSwingAmount);
        }
        if (wildebeest.sitProgress != 0) {
            this.progressPosition(this.body_main, wildebeest.sitProgress, 0.0f, 21.0f, 0.0f, 40.0f);
            this.progressRotation(this.body_main, wildebeest.sitProgress, 0.0f, 0.0f, 0.0f, 40.0f);
            this.progressRotation(this.leg_right_thigh, wildebeest.sitProgress, -1.57f, 0.14f, 0.0f, 40.0f);
            this.progressRotation(this.leg_left_thigh, wildebeest.sitProgress, -1.57f, -0.14f, 0.0f, 40.0f);
            this.progressRotation(this.arm_right_1, wildebeest.sitProgress, -1.04f, 0.0f, 0.0f, 40.0f);
            this.progressRotation(this.arm_right_2, wildebeest.sitProgress, 2.62f, 0.0f, 0.0f, 40.0f);
            this.progressRotation(this.arm_left_1, wildebeest.sitProgress, -1.04f, 0.0f, 0.0f, 40.0f);
            this.progressRotation(this.arm_left_2, wildebeest.sitProgress, 2.62f, 0.0f, 0.0f, 40.0f);
        }
        if (wildebeest.sleepProgress != 0) {
            this.progressPosition(this.body_main, wildebeest.sleepProgress, 0.0f, 21.0f, 0.0f, 40.0f);
            this.progressRotation(this.body_main, wildebeest.sleepProgress, 0.0f, 0.0f, 0.0f, 40.0f);
            this.progressRotation(this.leg_right_thigh, wildebeest.sleepProgress, -1.57f, 0.14f, 0.0f, 40.0f);
            this.progressRotation(this.leg_left_thigh, wildebeest.sleepProgress, -1.57f, -0.14f, 0.0f, 40.0f);
            this.progressRotation(this.arm_right_1, wildebeest.sleepProgress, -1.04f, 0.0f, 0.0f, 40.0f);
            this.progressRotation(this.arm_right_2, wildebeest.sleepProgress, 2.62f, 0.0f, 0.0f, 40.0f);
            this.progressRotation(this.arm_left_1, wildebeest.sleepProgress, -1.04f, 0.0f, 0.0f, 40.0f);
            this.progressRotation(this.arm_left_2, wildebeest.sleepProgress, 2.62f, 0.0f, 0.0f, 40.0f);
        }
    }
}
