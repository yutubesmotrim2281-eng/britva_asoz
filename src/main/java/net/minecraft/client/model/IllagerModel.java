package net.minecraft.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.IllagerRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.monster.AbstractIllager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class IllagerModel<S extends IllagerRenderState> extends EntityModel<S> implements ArmedModel, HeadedModel {
   private final ModelPart head;
   private final ModelPart hat;
   private final ModelPart arms;
   private final ModelPart leftLeg;
   private final ModelPart rightLeg;
   private final ModelPart rightArm;
   private final ModelPart leftArm;

   @Override
   public void translateToHand(HumanoidArm arg0_m42c60868b2d7acfd, PoseStack arg1_m42c60868b2d7acfd) {
      this.root.translateAndRotate(arg1_m42c60868b2d7acfd);
      this.getArm(arg0_m42c60868b2d7acfd).translateAndRotate(arg1_m42c60868b2d7acfd);
   }

   public IllagerModel(ModelPart arg0_mbf34f1336cf7ec65) {
      super(arg0_mbf34f1336cf7ec65);
      this.head = arg0_mbf34f1336cf7ec65.getChild("head");
      this.hat = this.head.getChild("hat");
      this.hat.visible = false;
      this.arms = arg0_mbf34f1336cf7ec65.getChild("arms");
      this.leftLeg = arg0_mbf34f1336cf7ec65.getChild("left_leg");
      this.rightLeg = arg0_mbf34f1336cf7ec65.getChild("right_leg");
      this.leftArm = arg0_mbf34f1336cf7ec65.getChild("left_arm");
      this.rightArm = arg0_mbf34f1336cf7ec65.getChild("right_arm");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_m01f1700e937c15c2 = new MeshDefinition();
      PartDefinition local1_1_m01f1700e937c15c2 = local0_0_m01f1700e937c15c2.getRoot();
      PartDefinition local2_2_m01f1700e937c15c2 = local1_1_m01f1700e937c15c2.addOrReplaceChild(
         "head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      local2_2_m01f1700e937c15c2.addOrReplaceChild(
         "hat", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 12.0F, 8.0F, new CubeDeformation(0.45F)), PartPose.ZERO
      );
      local2_2_m01f1700e937c15c2.addOrReplaceChild(
         "nose", CubeListBuilder.create().texOffs(24, 0).addBox(-1.0F, -1.0F, -6.0F, 2.0F, 4.0F, 2.0F), PartPose.offset(0.0F, -2.0F, 0.0F)
      );
      local1_1_m01f1700e937c15c2.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(16, 20)
            .addBox(-4.0F, 0.0F, -3.0F, 8.0F, 12.0F, 6.0F)
            .texOffs(0, 38)
            .addBox(-4.0F, 0.0F, -3.0F, 8.0F, 20.0F, 6.0F, new CubeDeformation(0.5F)),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      PartDefinition local3_3_m01f1700e937c15c2 = local1_1_m01f1700e937c15c2.addOrReplaceChild(
         "arms",
         CubeListBuilder.create().texOffs(44, 22).addBox(-8.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F).texOffs(40, 38).addBox(-4.0F, 2.0F, -2.0F, 8.0F, 4.0F, 4.0F),
         PartPose.offsetAndRotation(0.0F, 3.0F, -1.0F, -0.75F, 0.0F, 0.0F)
      );
      local3_3_m01f1700e937c15c2.addOrReplaceChild(
         "left_shoulder", CubeListBuilder.create().texOffs(44, 22).mirror().addBox(4.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F), PartPose.ZERO
      );
      local1_1_m01f1700e937c15c2.addOrReplaceChild(
         "right_leg", CubeListBuilder.create().texOffs(0, 22).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(-2.0F, 12.0F, 0.0F)
      );
      local1_1_m01f1700e937c15c2.addOrReplaceChild(
         "left_leg", CubeListBuilder.create().texOffs(0, 22).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(2.0F, 12.0F, 0.0F)
      );
      local1_1_m01f1700e937c15c2.addOrReplaceChild(
         "right_arm", CubeListBuilder.create().texOffs(40, 46).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(-5.0F, 2.0F, 0.0F)
      );
      local1_1_m01f1700e937c15c2.addOrReplaceChild(
         "left_arm", CubeListBuilder.create().texOffs(40, 46).mirror().addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(5.0F, 2.0F, 0.0F)
      );
      return LayerDefinition.create(local0_0_m01f1700e937c15c2, 64, 64);
   }

   private ModelPart getArm(HumanoidArm arg0_mcce791eea658b6a7) {
      return arg0_mcce791eea658b6a7 == HumanoidArm.LEFT ? this.leftArm : this.rightArm;
   }

   @Override
   public ModelPart getHead() {
      return this.head;
   }

   public ModelPart getHat() {
      return this.hat;
   }

   public void setupAnim(S arg0_mce7985f20c5c4f61) {
      super.setupAnim(arg0_mce7985f20c5c4f61);
      this.head.yRot = arg0_mce7985f20c5c4f61.yRot * (float) (Math.PI / 180.0);
      this.head.xRot = arg0_mce7985f20c5c4f61.xRot * (float) (Math.PI / 180.0);
      if (arg0_mce7985f20c5c4f61.isRiding) {
         this.rightArm.xRot = (float) (-Math.PI / 5);
         this.rightArm.yRot = 0.0F;
         this.rightArm.zRot = 0.0F;
         this.leftArm.xRot = (float) (-Math.PI / 5);
         this.leftArm.yRot = 0.0F;
         this.leftArm.zRot = 0.0F;
         this.rightLeg.xRot = -1.4137167F;
         this.rightLeg.yRot = (float) (Math.PI / 10);
         this.rightLeg.zRot = 0.07853982F;
         this.leftLeg.xRot = -1.4137167F;
         this.leftLeg.yRot = (float) (-Math.PI / 10);
         this.leftLeg.zRot = -0.07853982F;
      } else {
         float local2_2_mce7985f20c5c4f61 = arg0_mce7985f20c5c4f61.walkAnimationSpeed;
         float local3_3_mce7985f20c5c4f61 = arg0_mce7985f20c5c4f61.walkAnimationPos;
         this.rightArm.xRot = Mth.cos(local3_3_mce7985f20c5c4f61 * 0.6662F + (float) Math.PI) * 2.0F * local2_2_mce7985f20c5c4f61 * 0.5F;
         this.rightArm.yRot = 0.0F;
         this.rightArm.zRot = 0.0F;
         this.leftArm.xRot = Mth.cos(local3_3_mce7985f20c5c4f61 * 0.6662F) * 2.0F * local2_2_mce7985f20c5c4f61 * 0.5F;
         this.leftArm.yRot = 0.0F;
         this.leftArm.zRot = 0.0F;
         this.rightLeg.xRot = Mth.cos(local3_3_mce7985f20c5c4f61 * 0.6662F) * 1.4F * local2_2_mce7985f20c5c4f61 * 0.5F;
         this.rightLeg.yRot = 0.0F;
         this.rightLeg.zRot = 0.0F;
         this.leftLeg.xRot = Mth.cos(local3_3_mce7985f20c5c4f61 * 0.6662F + (float) Math.PI) * 1.4F * local2_2_mce7985f20c5c4f61 * 0.5F;
         this.leftLeg.yRot = 0.0F;
         this.leftLeg.zRot = 0.0F;
      }

      AbstractIllager.IllagerArmPose local2_5_mce7985f20c5c4f61 = arg0_mce7985f20c5c4f61.armPose;
      if (local2_5_mce7985f20c5c4f61 == AbstractIllager.IllagerArmPose.ATTACKING) {
         if (arg0_mce7985f20c5c4f61.getMainHandItem().isEmpty()) {
            AnimationUtils.animateZombieArms(this.leftArm, this.rightArm, true, arg0_mce7985f20c5c4f61.attackAnim, arg0_mce7985f20c5c4f61.ageInTicks);
         } else {
            AnimationUtils.swingWeaponDown(
               this.rightArm, this.leftArm, arg0_mce7985f20c5c4f61.mainArm, arg0_mce7985f20c5c4f61.attackAnim, arg0_mce7985f20c5c4f61.ageInTicks
            );
         }
      } else if (local2_5_mce7985f20c5c4f61 == AbstractIllager.IllagerArmPose.SPELLCASTING) {
         this.rightArm.z = 0.0F;
         this.rightArm.x = -5.0F;
         this.leftArm.z = 0.0F;
         this.leftArm.x = 5.0F;
         this.rightArm.xRot = Mth.cos(arg0_mce7985f20c5c4f61.ageInTicks * 0.6662F) * 0.25F;
         this.leftArm.xRot = Mth.cos(arg0_mce7985f20c5c4f61.ageInTicks * 0.6662F) * 0.25F;
         this.rightArm.zRot = (float) (Math.PI * 3.0 / 4.0);
         this.leftArm.zRot = (float) (-Math.PI * 3.0 / 4.0);
         this.rightArm.yRot = 0.0F;
         this.leftArm.yRot = 0.0F;
      } else if (local2_5_mce7985f20c5c4f61 == AbstractIllager.IllagerArmPose.BOW_AND_ARROW) {
         this.rightArm.yRot = -0.1F + this.head.yRot;
         this.rightArm.xRot = (float) (-Math.PI / 2) + this.head.xRot;
         this.leftArm.xRot = -0.9424779F + this.head.xRot;
         this.leftArm.yRot = this.head.yRot - 0.4F;
         this.leftArm.zRot = (float) (Math.PI / 2);
      } else if (local2_5_mce7985f20c5c4f61 == AbstractIllager.IllagerArmPose.CROSSBOW_HOLD) {
         AnimationUtils.animateCrossbowHold(this.rightArm, this.leftArm, this.head, true);
      } else if (local2_5_mce7985f20c5c4f61 == AbstractIllager.IllagerArmPose.CROSSBOW_CHARGE) {
         AnimationUtils.animateCrossbowCharge(
            this.rightArm, this.leftArm, arg0_mce7985f20c5c4f61.maxCrossbowChargeDuration, arg0_mce7985f20c5c4f61.ticksUsingItem, true
         );
      } else if (local2_5_mce7985f20c5c4f61 == AbstractIllager.IllagerArmPose.CELEBRATING) {
         this.rightArm.z = 0.0F;
         this.rightArm.x = -5.0F;
         this.rightArm.xRot = Mth.cos(arg0_mce7985f20c5c4f61.ageInTicks * 0.6662F) * 0.05F;
         this.rightArm.zRot = 2.670354F;
         this.rightArm.yRot = 0.0F;
         this.leftArm.z = 0.0F;
         this.leftArm.x = 5.0F;
         this.leftArm.xRot = Mth.cos(arg0_mce7985f20c5c4f61.ageInTicks * 0.6662F) * 0.05F;
         this.leftArm.zRot = (float) (-Math.PI * 3.0 / 4.0);
         this.leftArm.yRot = 0.0F;
      }

      boolean local3_15_mce7985f20c5c4f61 = local2_5_mce7985f20c5c4f61 == AbstractIllager.IllagerArmPose.CROSSED;
      this.arms.visible = local3_15_mce7985f20c5c4f61;
      this.leftArm.visible = !local3_15_mce7985f20c5c4f61;
      this.rightArm.visible = !local3_15_mce7985f20c5c4f61;
   }
}
