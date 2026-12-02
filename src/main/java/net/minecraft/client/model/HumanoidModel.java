package net.minecraft.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class HumanoidModel<T extends HumanoidRenderState> extends EntityModel<T> implements ArmedModel, HeadedModel {
   public static final MeshTransformer BABY_TRANSFORMER = new BabyModelTransform(true, 16.0F, 0.0F, 2.0F, 2.0F, 24.0F, Set.of("head"));
   public static final float OVERLAY_SCALE = 0.25F;
   public static final float HAT_OVERLAY_SCALE = 0.5F;
   public static final float LEGGINGS_OVERLAY_SCALE = -0.1F;
   private static final float DUCK_WALK_ROTATION = 0.005F;
   private static final float SPYGLASS_ARM_ROT_Y = (float) (Math.PI / 12);
   private static final float SPYGLASS_ARM_ROT_X = 1.9198622F;
   private static final float SPYGLASS_ARM_CROUCH_ROT_X = (float) (Math.PI / 12);
   private static final float HIGHEST_SHIELD_BLOCKING_ANGLE = (float) (-Math.PI * 4.0 / 9.0);
   private static final float LOWEST_SHIELD_BLOCKING_ANGLE = 0.43633232F;
   private static final float HORIZONTAL_SHIELD_MOVEMENT_LIMIT = (float) (Math.PI / 6);
   public static final float TOOT_HORN_XROT_BASE = 1.4835298F;
   public static final float TOOT_HORN_YROT_BASE = (float) (Math.PI / 6);
   public final ModelPart head;
   public final ModelPart hat;
   public final ModelPart body;
   public final ModelPart rightArm;
   public final ModelPart leftArm;
   public final ModelPart rightLeg;
   public final ModelPart leftLeg;

   private void poseRightArm(T arg0_m988bc108ec0e9d69, HumanoidModel.ArmPose arg1_m988bc108ec0e9d69) {
      switch (arg1_m988bc108ec0e9d69) {
         case EMPTY:
            this.rightArm.yRot = 0.0F;
            break;
         case ITEM:
            this.rightArm.xRot = this.rightArm.xRot * 0.5F - (float) (Math.PI / 10);
            this.rightArm.yRot = 0.0F;
            break;
         case BLOCK:
            this.poseBlockingArm(this.rightArm, true);
            break;
         case BOW_AND_ARROW:
            this.rightArm.yRot = -0.1F + this.head.yRot;
            this.leftArm.yRot = 0.1F + this.head.yRot + 0.4F;
            this.rightArm.xRot = (float) (-Math.PI / 2) + this.head.xRot;
            this.leftArm.xRot = (float) (-Math.PI / 2) + this.head.xRot;
            break;
         case THROW_SPEAR:
            this.rightArm.xRot = this.rightArm.xRot * 0.5F - (float) Math.PI;
            this.rightArm.yRot = 0.0F;
            break;
         case CROSSBOW_CHARGE:
            AnimationUtils.animateCrossbowCharge(
               this.rightArm, this.leftArm, arg0_m988bc108ec0e9d69.maxCrossbowChargeDuration, arg0_m988bc108ec0e9d69.ticksUsingItem, true
            );
            break;
         case CROSSBOW_HOLD:
            AnimationUtils.animateCrossbowHold(this.rightArm, this.leftArm, this.head, true);
            break;
         case SPYGLASS:
            this.rightArm.xRot = Mth.clamp(this.head.xRot - 1.9198622F - (arg0_m988bc108ec0e9d69.isCrouching ? (float) (Math.PI / 12) : 0.0F), -2.4F, 3.3F);
            this.rightArm.yRot = this.head.yRot - (float) (Math.PI / 12);
            break;
         case TOOT_HORN:
            this.rightArm.xRot = Mth.clamp(this.head.xRot, -1.2F, 1.2F) - 1.4835298F;
            this.rightArm.yRot = this.head.yRot - (float) (Math.PI / 6);
            break;
         case BRUSH:
            this.rightArm.xRot = this.rightArm.xRot * 0.5F - (float) (Math.PI / 5);
            this.rightArm.yRot = 0.0F;
      }
   }

   private void poseBlockingArm(ModelPart arg0_m69c8ac6bb64ee151, boolean arg1_m69c8ac6bb64ee151) {
      arg0_m69c8ac6bb64ee151.xRot = arg0_m69c8ac6bb64ee151.xRot * 0.5F - 0.9424779F + Mth.clamp(this.head.xRot, (float) (-Math.PI * 4.0 / 9.0), 0.43633232F);
      arg0_m69c8ac6bb64ee151.yRot = (arg1_m69c8ac6bb64ee151 ? -30.0F : 30.0F) * (float) (Math.PI / 180.0)
         + Mth.clamp(this.head.yRot, (float) (-Math.PI / 6), (float) (Math.PI / 6));
   }

   @Override
   public ModelPart getHead() {
      return this.head;
   }

   public void setupAnim(T arg0_m28099941cc2e7cc4) {
      super.setupAnim(arg0_m28099941cc2e7cc4);
      HumanoidModel.ArmPose local2_1_m28099941cc2e7cc4 = arg0_m28099941cc2e7cc4.leftArmPose;
      HumanoidModel.ArmPose local3_2_m28099941cc2e7cc4 = arg0_m28099941cc2e7cc4.rightArmPose;
      float local4_3_m28099941cc2e7cc4 = arg0_m28099941cc2e7cc4.swimAmount;
      boolean local5_4_m28099941cc2e7cc4 = arg0_m28099941cc2e7cc4.isFallFlying;
      this.head.xRot = arg0_m28099941cc2e7cc4.xRot * (float) (Math.PI / 180.0);
      this.head.yRot = arg0_m28099941cc2e7cc4.yRot * (float) (Math.PI / 180.0);
      if (local5_4_m28099941cc2e7cc4) {
         this.head.xRot = (float) (-Math.PI / 4);
      } else if (local4_3_m28099941cc2e7cc4 > 0.0F) {
         this.head.xRot = Mth.rotLerpRad(local4_3_m28099941cc2e7cc4, this.head.xRot, (float) (-Math.PI / 4));
      }

      float local6_7_m28099941cc2e7cc4 = arg0_m28099941cc2e7cc4.walkAnimationPos;
      float local7_8_m28099941cc2e7cc4 = arg0_m28099941cc2e7cc4.walkAnimationSpeed;
      this.rightArm.xRot = Mth.cos(local6_7_m28099941cc2e7cc4 * 0.6662F + (float) Math.PI)
         * 2.0F
         * local7_8_m28099941cc2e7cc4
         * 0.5F
         / arg0_m28099941cc2e7cc4.speedValue;
      this.leftArm.xRot = Mth.cos(local6_7_m28099941cc2e7cc4 * 0.6662F) * 2.0F * local7_8_m28099941cc2e7cc4 * 0.5F / arg0_m28099941cc2e7cc4.speedValue;
      this.rightLeg.xRot = Mth.cos(local6_7_m28099941cc2e7cc4 * 0.6662F) * 1.4F * local7_8_m28099941cc2e7cc4 / arg0_m28099941cc2e7cc4.speedValue;
      this.leftLeg.xRot = Mth.cos(local6_7_m28099941cc2e7cc4 * 0.6662F + (float) Math.PI)
         * 1.4F
         * local7_8_m28099941cc2e7cc4
         / arg0_m28099941cc2e7cc4.speedValue;
      this.rightLeg.yRot = 0.005F;
      this.leftLeg.yRot = -0.005F;
      this.rightLeg.zRot = 0.005F;
      this.leftLeg.zRot = -0.005F;
      if (arg0_m28099941cc2e7cc4.isPassenger) {
         this.rightArm.xRot += (float) (-Math.PI / 5);
         this.leftArm.xRot += (float) (-Math.PI / 5);
         this.rightLeg.xRot = -1.4137167F;
         this.rightLeg.yRot = (float) (Math.PI / 10);
         this.rightLeg.zRot = 0.07853982F;
         this.leftLeg.xRot = -1.4137167F;
         this.leftLeg.yRot = (float) (-Math.PI / 10);
         this.leftLeg.zRot = -0.07853982F;
      }

      boolean local8_12_m28099941cc2e7cc4 = arg0_m28099941cc2e7cc4.mainArm == HumanoidArm.RIGHT;
      if (arg0_m28099941cc2e7cc4.isUsingItem) {
         boolean local9_15_m28099941cc2e7cc4 = arg0_m28099941cc2e7cc4.useItemHand == InteractionHand.MAIN_HAND;
         if (local9_15_m28099941cc2e7cc4 == local8_12_m28099941cc2e7cc4) {
            this.poseRightArm(arg0_m28099941cc2e7cc4, local3_2_m28099941cc2e7cc4);
         } else {
            this.poseLeftArm(arg0_m28099941cc2e7cc4, local2_1_m28099941cc2e7cc4);
         }
      } else {
         boolean local9_21_m28099941cc2e7cc4 = local8_12_m28099941cc2e7cc4
            ? local2_1_m28099941cc2e7cc4.isTwoHanded()
            : local3_2_m28099941cc2e7cc4.isTwoHanded();
         if (local8_12_m28099941cc2e7cc4 != local9_21_m28099941cc2e7cc4) {
            this.poseLeftArm(arg0_m28099941cc2e7cc4, local2_1_m28099941cc2e7cc4);
            this.poseRightArm(arg0_m28099941cc2e7cc4, local3_2_m28099941cc2e7cc4);
         } else {
            this.poseRightArm(arg0_m28099941cc2e7cc4, local3_2_m28099941cc2e7cc4);
            this.poseLeftArm(arg0_m28099941cc2e7cc4, local2_1_m28099941cc2e7cc4);
         }
      }

      this.setupAttackAnimation(arg0_m28099941cc2e7cc4, arg0_m28099941cc2e7cc4.ageInTicks);
      if (arg0_m28099941cc2e7cc4.isCrouching) {
         this.body.xRot = 0.5F;
         this.rightArm.xRot += 0.4F;
         this.leftArm.xRot += 0.4F;
         this.rightLeg.z += 4.0F;
         this.leftLeg.z += 4.0F;
         this.head.y += 4.2F;
         this.body.y += 3.2F;
         this.leftArm.y += 3.2F;
         this.rightArm.y += 3.2F;
      }

      if (local3_2_m28099941cc2e7cc4 != HumanoidModel.ArmPose.SPYGLASS) {
         AnimationUtils.bobModelPart(this.rightArm, arg0_m28099941cc2e7cc4.ageInTicks, 1.0F);
      }

      if (local2_1_m28099941cc2e7cc4 != HumanoidModel.ArmPose.SPYGLASS) {
         AnimationUtils.bobModelPart(this.leftArm, arg0_m28099941cc2e7cc4.ageInTicks, -1.0F);
      }

      if (local4_3_m28099941cc2e7cc4 > 0.0F) {
         float local9_27_m28099941cc2e7cc4 = local6_7_m28099941cc2e7cc4 % 26.0F;
         HumanoidArm local10_28_m28099941cc2e7cc4 = arg0_m28099941cc2e7cc4.attackArm;
         float local11_31_m28099941cc2e7cc4 = local10_28_m28099941cc2e7cc4 == HumanoidArm.RIGHT && arg0_m28099941cc2e7cc4.attackTime > 0.0F
            ? 0.0F
            : local4_3_m28099941cc2e7cc4;
         float local12_34_m28099941cc2e7cc4 = local10_28_m28099941cc2e7cc4 == HumanoidArm.LEFT && arg0_m28099941cc2e7cc4.attackTime > 0.0F
            ? 0.0F
            : local4_3_m28099941cc2e7cc4;
         if (!arg0_m28099941cc2e7cc4.isUsingItem) {
            if (local9_27_m28099941cc2e7cc4 < 14.0F) {
               this.leftArm.xRot = Mth.rotLerpRad(local12_34_m28099941cc2e7cc4, this.leftArm.xRot, 0.0F);
               this.rightArm.xRot = Mth.lerp(local11_31_m28099941cc2e7cc4, this.rightArm.xRot, 0.0F);
               this.leftArm.yRot = Mth.rotLerpRad(local12_34_m28099941cc2e7cc4, this.leftArm.yRot, (float) Math.PI);
               this.rightArm.yRot = Mth.lerp(local11_31_m28099941cc2e7cc4, this.rightArm.yRot, (float) Math.PI);
               this.leftArm.zRot = Mth.rotLerpRad(
                  local12_34_m28099941cc2e7cc4,
                  this.leftArm.zRot,
                  (float) Math.PI + 1.8707964F * this.quadraticArmUpdate(local9_27_m28099941cc2e7cc4) / this.quadraticArmUpdate(14.0F)
               );
               this.rightArm.zRot = Mth.lerp(
                  local11_31_m28099941cc2e7cc4,
                  this.rightArm.zRot,
                  (float) Math.PI - 1.8707964F * this.quadraticArmUpdate(local9_27_m28099941cc2e7cc4) / this.quadraticArmUpdate(14.0F)
               );
            } else if (local9_27_m28099941cc2e7cc4 >= 14.0F && local9_27_m28099941cc2e7cc4 < 22.0F) {
               float local13_36_m28099941cc2e7cc4 = (local9_27_m28099941cc2e7cc4 - 14.0F) / 8.0F;
               this.leftArm.xRot = Mth.rotLerpRad(local12_34_m28099941cc2e7cc4, this.leftArm.xRot, (float) (Math.PI / 2) * local13_36_m28099941cc2e7cc4);
               this.rightArm.xRot = Mth.lerp(local11_31_m28099941cc2e7cc4, this.rightArm.xRot, (float) (Math.PI / 2) * local13_36_m28099941cc2e7cc4);
               this.leftArm.yRot = Mth.rotLerpRad(local12_34_m28099941cc2e7cc4, this.leftArm.yRot, (float) Math.PI);
               this.rightArm.yRot = Mth.lerp(local11_31_m28099941cc2e7cc4, this.rightArm.yRot, (float) Math.PI);
               this.leftArm.zRot = Mth.rotLerpRad(local12_34_m28099941cc2e7cc4, this.leftArm.zRot, 5.012389F - 1.8707964F * local13_36_m28099941cc2e7cc4);
               this.rightArm.zRot = Mth.lerp(local11_31_m28099941cc2e7cc4, this.rightArm.zRot, 1.2707963F + 1.8707964F * local13_36_m28099941cc2e7cc4);
            } else if (local9_27_m28099941cc2e7cc4 >= 22.0F && local9_27_m28099941cc2e7cc4 < 26.0F) {
               float local13_39_m28099941cc2e7cc4 = (local9_27_m28099941cc2e7cc4 - 22.0F) / 4.0F;
               this.leftArm.xRot = Mth.rotLerpRad(
                  local12_34_m28099941cc2e7cc4, this.leftArm.xRot, (float) (Math.PI / 2) - (float) (Math.PI / 2) * local13_39_m28099941cc2e7cc4
               );
               this.rightArm.xRot = Mth.lerp(
                  local11_31_m28099941cc2e7cc4, this.rightArm.xRot, (float) (Math.PI / 2) - (float) (Math.PI / 2) * local13_39_m28099941cc2e7cc4
               );
               this.leftArm.yRot = Mth.rotLerpRad(local12_34_m28099941cc2e7cc4, this.leftArm.yRot, (float) Math.PI);
               this.rightArm.yRot = Mth.lerp(local11_31_m28099941cc2e7cc4, this.rightArm.yRot, (float) Math.PI);
               this.leftArm.zRot = Mth.rotLerpRad(local12_34_m28099941cc2e7cc4, this.leftArm.zRot, (float) Math.PI);
               this.rightArm.zRot = Mth.lerp(local11_31_m28099941cc2e7cc4, this.rightArm.zRot, (float) Math.PI);
            }
         }

         float local13_41_m28099941cc2e7cc4 = 0.3F;
         float local14_42_m28099941cc2e7cc4 = 0.33333334F;
         this.leftLeg.xRot = Mth.lerp(local4_3_m28099941cc2e7cc4, this.leftLeg.xRot, 0.3F * Mth.cos(local6_7_m28099941cc2e7cc4 * 0.33333334F + (float) Math.PI));
         this.rightLeg.xRot = Mth.lerp(local4_3_m28099941cc2e7cc4, this.rightLeg.xRot, 0.3F * Mth.cos(local6_7_m28099941cc2e7cc4 * 0.33333334F));
      }
   }

   public void setAllVisible(boolean arg0_mb74a4b787a536542) {
      this.head.visible = arg0_mb74a4b787a536542;
      this.hat.visible = arg0_mb74a4b787a536542;
      this.body.visible = arg0_mb74a4b787a536542;
      this.rightArm.visible = arg0_mb74a4b787a536542;
      this.leftArm.visible = arg0_mb74a4b787a536542;
      this.rightLeg.visible = arg0_mb74a4b787a536542;
      this.leftLeg.visible = arg0_mb74a4b787a536542;
   }

   private void poseLeftArm(T arg0_mf5b48d197570d0ec, HumanoidModel.ArmPose arg1_mf5b48d197570d0ec) {
      switch (arg1_mf5b48d197570d0ec) {
         case EMPTY:
            this.leftArm.yRot = 0.0F;
            break;
         case ITEM:
            this.leftArm.xRot = this.leftArm.xRot * 0.5F - (float) (Math.PI / 10);
            this.leftArm.yRot = 0.0F;
            break;
         case BLOCK:
            this.poseBlockingArm(this.leftArm, false);
            break;
         case BOW_AND_ARROW:
            this.rightArm.yRot = -0.1F + this.head.yRot - 0.4F;
            this.leftArm.yRot = 0.1F + this.head.yRot;
            this.rightArm.xRot = (float) (-Math.PI / 2) + this.head.xRot;
            this.leftArm.xRot = (float) (-Math.PI / 2) + this.head.xRot;
            break;
         case THROW_SPEAR:
            this.leftArm.xRot = this.leftArm.xRot * 0.5F - (float) Math.PI;
            this.leftArm.yRot = 0.0F;
            break;
         case CROSSBOW_CHARGE:
            AnimationUtils.animateCrossbowCharge(
               this.rightArm, this.leftArm, arg0_mf5b48d197570d0ec.maxCrossbowChargeDuration, arg0_mf5b48d197570d0ec.ticksUsingItem, false
            );
            break;
         case CROSSBOW_HOLD:
            AnimationUtils.animateCrossbowHold(this.rightArm, this.leftArm, this.head, false);
            break;
         case SPYGLASS:
            this.leftArm.xRot = Mth.clamp(this.head.xRot - 1.9198622F - (arg0_mf5b48d197570d0ec.isCrouching ? (float) (Math.PI / 12) : 0.0F), -2.4F, 3.3F);
            this.leftArm.yRot = this.head.yRot + (float) (Math.PI / 12);
            break;
         case TOOT_HORN:
            this.leftArm.xRot = Mth.clamp(this.head.xRot, -1.2F, 1.2F) - 1.4835298F;
            this.leftArm.yRot = this.head.yRot + (float) (Math.PI / 6);
            break;
         case BRUSH:
            this.leftArm.xRot = this.leftArm.xRot * 0.5F - (float) (Math.PI / 5);
            this.leftArm.yRot = 0.0F;
      }
   }

   public static MeshDefinition createMesh(CubeDeformation arg0_m7f6b7f6d2971e220, float arg1_m7f6b7f6d2971e220) {
      MeshDefinition local2_1_m7f6b7f6d2971e220 = new MeshDefinition();
      PartDefinition local3_2_m7f6b7f6d2971e220 = local2_1_m7f6b7f6d2971e220.getRoot();
      PartDefinition local4_3_m7f6b7f6d2971e220 = local3_2_m7f6b7f6d2971e220.addOrReplaceChild(
         "head",
         CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, arg0_m7f6b7f6d2971e220),
         PartPose.offset(0.0F, 0.0F + arg1_m7f6b7f6d2971e220, 0.0F)
      );
      local4_3_m7f6b7f6d2971e220.addOrReplaceChild(
         "hat", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, arg0_m7f6b7f6d2971e220.extend(0.5F)), PartPose.ZERO
      );
      local3_2_m7f6b7f6d2971e220.addOrReplaceChild(
         "body",
         CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, arg0_m7f6b7f6d2971e220),
         PartPose.offset(0.0F, 0.0F + arg1_m7f6b7f6d2971e220, 0.0F)
      );
      local3_2_m7f6b7f6d2971e220.addOrReplaceChild(
         "right_arm",
         CubeListBuilder.create().texOffs(40, 16).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, arg0_m7f6b7f6d2971e220),
         PartPose.offset(-5.0F, 2.0F + arg1_m7f6b7f6d2971e220, 0.0F)
      );
      local3_2_m7f6b7f6d2971e220.addOrReplaceChild(
         "left_arm",
         CubeListBuilder.create().texOffs(40, 16).mirror().addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, arg0_m7f6b7f6d2971e220),
         PartPose.offset(5.0F, 2.0F + arg1_m7f6b7f6d2971e220, 0.0F)
      );
      local3_2_m7f6b7f6d2971e220.addOrReplaceChild(
         "right_leg",
         CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, arg0_m7f6b7f6d2971e220),
         PartPose.offset(-1.9F, 12.0F + arg1_m7f6b7f6d2971e220, 0.0F)
      );
      local3_2_m7f6b7f6d2971e220.addOrReplaceChild(
         "left_leg",
         CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, arg0_m7f6b7f6d2971e220),
         PartPose.offset(1.9F, 12.0F + arg1_m7f6b7f6d2971e220, 0.0F)
      );
      return local2_1_m7f6b7f6d2971e220;
   }

   @Override
   public void translateToHand(HumanoidArm arg0_me55ed67ba43320f6, PoseStack arg1_me55ed67ba43320f6) {
      this.root.translateAndRotate(arg1_me55ed67ba43320f6);
      this.getArm(arg0_me55ed67ba43320f6).translateAndRotate(arg1_me55ed67ba43320f6);
   }

   public void copyPropertiesTo(HumanoidModel<T> arg0_md4be61580e22add1) {
      arg0_md4be61580e22add1.head.copyFrom(this.head);
      arg0_md4be61580e22add1.body.copyFrom(this.body);
      arg0_md4be61580e22add1.rightArm.copyFrom(this.rightArm);
      arg0_md4be61580e22add1.leftArm.copyFrom(this.leftArm);
      arg0_md4be61580e22add1.rightLeg.copyFrom(this.rightLeg);
      arg0_md4be61580e22add1.leftLeg.copyFrom(this.leftLeg);
   }

   public HumanoidModel(ModelPart arg0_mccb15a41bb12ebed) {
      this(arg0_mccb15a41bb12ebed, RenderType::entityCutoutNoCull);
   }

   protected void setupAttackAnimation(T arg0_m37f8816fcf1c296d, float arg1_m37f8816fcf1c296d) {
      float local3_1_m37f8816fcf1c296d = arg0_m37f8816fcf1c296d.attackTime;
      if (!(local3_1_m37f8816fcf1c296d <= 0.0F)) {
         HumanoidArm local4_2_m37f8816fcf1c296d = arg0_m37f8816fcf1c296d.attackArm;
         ModelPart local5_3_m37f8816fcf1c296d = this.getArm(local4_2_m37f8816fcf1c296d);
         this.body.yRot = Mth.sin(Mth.sqrt(local3_1_m37f8816fcf1c296d) * (float) (Math.PI * 2)) * 0.2F;
         if (local4_2_m37f8816fcf1c296d == HumanoidArm.LEFT) {
            this.body.yRot *= -1.0F;
         }

         float local6_5_m37f8816fcf1c296d = arg0_m37f8816fcf1c296d.ageScale;
         this.rightArm.z = Mth.sin(this.body.yRot) * 5.0F * local6_5_m37f8816fcf1c296d;
         this.rightArm.x = -Mth.cos(this.body.yRot) * 5.0F * local6_5_m37f8816fcf1c296d;
         this.leftArm.z = -Mth.sin(this.body.yRot) * 5.0F * local6_5_m37f8816fcf1c296d;
         this.leftArm.x = Mth.cos(this.body.yRot) * 5.0F * local6_5_m37f8816fcf1c296d;
         this.rightArm.yRot = this.rightArm.yRot + this.body.yRot;
         this.leftArm.yRot = this.leftArm.yRot + this.body.yRot;
         this.leftArm.xRot = this.leftArm.xRot + this.body.yRot;
         float local7_6_m37f8816fcf1c296d = 1.0F - local3_1_m37f8816fcf1c296d;
         local7_6_m37f8816fcf1c296d *= local7_6_m37f8816fcf1c296d;
         local7_6_m37f8816fcf1c296d *= local7_6_m37f8816fcf1c296d;
         local7_6_m37f8816fcf1c296d = 1.0F - local7_6_m37f8816fcf1c296d;
         float local8_7_m37f8816fcf1c296d = Mth.sin(local7_6_m37f8816fcf1c296d * (float) Math.PI);
         float local9_8_m37f8816fcf1c296d = Mth.sin(local3_1_m37f8816fcf1c296d * (float) Math.PI) * -(this.head.xRot - 0.7F) * 0.75F;
         local5_3_m37f8816fcf1c296d.xRot -= local8_7_m37f8816fcf1c296d * 1.2F + local9_8_m37f8816fcf1c296d;
         local5_3_m37f8816fcf1c296d.yRot = local5_3_m37f8816fcf1c296d.yRot + this.body.yRot * 2.0F;
         local5_3_m37f8816fcf1c296d.zRot = local5_3_m37f8816fcf1c296d.zRot + Mth.sin(local3_1_m37f8816fcf1c296d * (float) Math.PI) * -0.4F;
      }
   }

   private float quadraticArmUpdate(float arg0_m0df3824c30921f5e) {
      return -65.0F * arg0_m0df3824c30921f5e + arg0_m0df3824c30921f5e * arg0_m0df3824c30921f5e;
   }

   protected ModelPart getArm(HumanoidArm arg0_m4b90c3f14d702c4f) {
      return arg0_m4b90c3f14d702c4f == HumanoidArm.LEFT ? this.leftArm : this.rightArm;
   }

   public HumanoidModel(ModelPart arg0_mbfa3492552256749, Function<ResourceLocation, RenderType> arg1_mbfa3492552256749) {
      super(arg0_mbfa3492552256749, arg1_mbfa3492552256749);
      this.head = arg0_mbfa3492552256749.getChild("head");
      this.hat = this.head.getChild("hat");
      this.body = arg0_mbfa3492552256749.getChild("body");
      this.rightArm = arg0_mbfa3492552256749.getChild("right_arm");
      this.leftArm = arg0_mbfa3492552256749.getChild("left_arm");
      this.rightLeg = arg0_mbfa3492552256749.getChild("right_leg");
      this.leftLeg = arg0_mbfa3492552256749.getChild("left_leg");
   }

   @OnlyIn(Dist.CLIENT)
   public enum ArmPose {
      EMPTY(false),
      ITEM(false),
      BLOCK(false),
      BOW_AND_ARROW(true),
      THROW_SPEAR(false),
      CROSSBOW_CHARGE(true),
      CROSSBOW_HOLD(true),
      SPYGLASS(false),
      TOOT_HORN(false),
      BRUSH(false);

      private final boolean twoHanded;

      ArmPose(boolean arg2_m59e5435e45bd5efa) {
         this.twoHanded = arg2_m59e5435e45bd5efa;
      }

      public boolean isTwoHanded() {
         return this.twoHanded;
      }
   }
}
