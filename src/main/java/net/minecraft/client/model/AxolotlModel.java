package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.AxolotlRenderState;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class AxolotlModel extends EntityModel<AxolotlRenderState> {
   public static final float SWIMMING_LEG_XROT = 1.8849558F;
   public static final MeshTransformer BABY_TRANSFORMER = MeshTransformer.scaling(0.5F);
   private final ModelPart tail;
   private final ModelPart leftHindLeg;
   private final ModelPart rightHindLeg;
   private final ModelPart leftFrontLeg;
   private final ModelPart rightFrontLeg;
   private final ModelPart body;
   private final ModelPart head;
   private final ModelPart topGills;
   private final ModelPart leftGills;
   private final ModelPart rightGills;

   private void setupLayStillOnGroundAnimation(float arg0_m99071a96fa0391f5, float arg1_m99071a96fa0391f5) {
      if (!(arg1_m99071a96fa0391f5 <= 1.0E-5F)) {
         float local3_1_m99071a96fa0391f5 = arg0_m99071a96fa0391f5 * 0.09F;
         float local4_2_m99071a96fa0391f5 = Mth.sin(local3_1_m99071a96fa0391f5);
         float local5_3_m99071a96fa0391f5 = Mth.cos(local3_1_m99071a96fa0391f5);
         float local6_4_m99071a96fa0391f5 = local4_2_m99071a96fa0391f5 * local4_2_m99071a96fa0391f5 - 2.0F * local4_2_m99071a96fa0391f5;
         float local7_5_m99071a96fa0391f5 = local5_3_m99071a96fa0391f5 * local5_3_m99071a96fa0391f5 - 3.0F * local4_2_m99071a96fa0391f5;
         this.head.xRot += -0.09F * local6_4_m99071a96fa0391f5 * arg1_m99071a96fa0391f5;
         this.head.zRot += -0.2F * arg1_m99071a96fa0391f5;
         this.tail.yRot += (-0.1F + 0.1F * local6_4_m99071a96fa0391f5) * arg1_m99071a96fa0391f5;
         float local8_6_m99071a96fa0391f5 = (0.6F + 0.05F * local7_5_m99071a96fa0391f5) * arg1_m99071a96fa0391f5;
         this.topGills.xRot += local8_6_m99071a96fa0391f5;
         this.leftGills.yRot -= local8_6_m99071a96fa0391f5;
         this.rightGills.yRot += local8_6_m99071a96fa0391f5;
         this.leftHindLeg.xRot += 1.1F * arg1_m99071a96fa0391f5;
         this.leftHindLeg.yRot += 1.0F * arg1_m99071a96fa0391f5;
         this.leftFrontLeg.xRot += 0.8F * arg1_m99071a96fa0391f5;
         this.leftFrontLeg.yRot += 2.3F * arg1_m99071a96fa0391f5;
         this.leftFrontLeg.zRot -= 0.5F * arg1_m99071a96fa0391f5;
      }
   }

   private void applyMirrorLegRotations(float arg0_m76c8f6c8b023ec14) {
      if (!(arg0_m76c8f6c8b023ec14 <= 1.0E-5F)) {
         this.rightHindLeg.xRot = this.rightHindLeg.xRot + this.leftHindLeg.xRot * arg0_m76c8f6c8b023ec14;
         ModelPart local2_1_m76c8f6c8b023ec14 = this.rightHindLeg;
         local2_1_m76c8f6c8b023ec14.yRot = local2_1_m76c8f6c8b023ec14.yRot + -this.leftHindLeg.yRot * arg0_m76c8f6c8b023ec14;
         local2_1_m76c8f6c8b023ec14 = this.rightHindLeg;
         local2_1_m76c8f6c8b023ec14.zRot = local2_1_m76c8f6c8b023ec14.zRot + -this.leftHindLeg.zRot * arg0_m76c8f6c8b023ec14;
         this.rightFrontLeg.xRot = this.rightFrontLeg.xRot + this.leftFrontLeg.xRot * arg0_m76c8f6c8b023ec14;
         local2_1_m76c8f6c8b023ec14 = this.rightFrontLeg;
         local2_1_m76c8f6c8b023ec14.yRot = local2_1_m76c8f6c8b023ec14.yRot + -this.leftFrontLeg.yRot * arg0_m76c8f6c8b023ec14;
         local2_1_m76c8f6c8b023ec14 = this.rightFrontLeg;
         local2_1_m76c8f6c8b023ec14.zRot = local2_1_m76c8f6c8b023ec14.zRot + -this.leftFrontLeg.zRot * arg0_m76c8f6c8b023ec14;
      }
   }

   private void setupGroundCrawlingAnimation(float arg0_m406c19c7c57faaa6, float arg1_m406c19c7c57faaa6) {
      if (!(arg1_m406c19c7c57faaa6 <= 1.0E-5F)) {
         float local3_1_m406c19c7c57faaa6 = arg0_m406c19c7c57faaa6 * 0.11F;
         float local4_2_m406c19c7c57faaa6 = Mth.cos(local3_1_m406c19c7c57faaa6);
         float local5_3_m406c19c7c57faaa6 = (local4_2_m406c19c7c57faaa6 * local4_2_m406c19c7c57faaa6 - 2.0F * local4_2_m406c19c7c57faaa6) / 5.0F;
         float local6_4_m406c19c7c57faaa6 = 0.7F * local4_2_m406c19c7c57faaa6;
         float local7_5_m406c19c7c57faaa6 = 0.09F * local4_2_m406c19c7c57faaa6 * arg1_m406c19c7c57faaa6;
         this.head.yRot += local7_5_m406c19c7c57faaa6;
         this.tail.yRot += local7_5_m406c19c7c57faaa6;
         float local8_6_m406c19c7c57faaa6 = (
               0.6F - 0.08F * (local4_2_m406c19c7c57faaa6 * local4_2_m406c19c7c57faaa6 + 2.0F * Mth.sin(local3_1_m406c19c7c57faaa6))
            )
            * arg1_m406c19c7c57faaa6;
         this.topGills.xRot += local8_6_m406c19c7c57faaa6;
         this.leftGills.yRot -= local8_6_m406c19c7c57faaa6;
         this.rightGills.yRot += local8_6_m406c19c7c57faaa6;
         float local9_7_m406c19c7c57faaa6 = 0.9424779F * arg1_m406c19c7c57faaa6;
         float local10_8_m406c19c7c57faaa6 = 1.0995574F * arg1_m406c19c7c57faaa6;
         this.leftHindLeg.xRot += local9_7_m406c19c7c57faaa6;
         this.leftHindLeg.yRot += (1.5F - local5_3_m406c19c7c57faaa6) * arg1_m406c19c7c57faaa6;
         this.leftHindLeg.zRot += -0.1F * arg1_m406c19c7c57faaa6;
         this.leftFrontLeg.xRot += local10_8_m406c19c7c57faaa6;
         this.leftFrontLeg.yRot += ((float) (Math.PI / 2) - local6_4_m406c19c7c57faaa6) * arg1_m406c19c7c57faaa6;
         this.rightHindLeg.xRot += local9_7_m406c19c7c57faaa6;
         this.rightHindLeg.yRot += (-1.0F - local5_3_m406c19c7c57faaa6) * arg1_m406c19c7c57faaa6;
         this.rightFrontLeg.xRot += local10_8_m406c19c7c57faaa6;
         this.rightFrontLeg.yRot += ((float) (-Math.PI / 2) - local6_4_m406c19c7c57faaa6) * arg1_m406c19c7c57faaa6;
      }
   }

   private void setupWaterHoveringAnimation(float arg0_m22048d6329e7fc83, float arg1_m22048d6329e7fc83) {
      if (!(arg1_m22048d6329e7fc83 <= 1.0E-5F)) {
         float local3_1_m22048d6329e7fc83 = arg0_m22048d6329e7fc83 * 0.075F;
         float local4_2_m22048d6329e7fc83 = Mth.cos(local3_1_m22048d6329e7fc83);
         float local5_3_m22048d6329e7fc83 = Mth.sin(local3_1_m22048d6329e7fc83) * 0.15F;
         float local6_4_m22048d6329e7fc83 = (-0.15F + 0.075F * local4_2_m22048d6329e7fc83) * arg1_m22048d6329e7fc83;
         this.body.xRot += local6_4_m22048d6329e7fc83;
         this.body.y -= local5_3_m22048d6329e7fc83 * arg1_m22048d6329e7fc83;
         this.head.xRot -= local6_4_m22048d6329e7fc83;
         this.topGills.xRot += 0.2F * local4_2_m22048d6329e7fc83 * arg1_m22048d6329e7fc83;
         float local7_5_m22048d6329e7fc83 = (-0.3F * local4_2_m22048d6329e7fc83 - 0.19F) * arg1_m22048d6329e7fc83;
         this.leftGills.yRot += local7_5_m22048d6329e7fc83;
         this.rightGills.yRot -= local7_5_m22048d6329e7fc83;
         this.leftHindLeg.xRot += ((float) (Math.PI * 3.0 / 4.0) - local4_2_m22048d6329e7fc83 * 0.11F) * arg1_m22048d6329e7fc83;
         this.leftHindLeg.yRot += 0.47123894F * arg1_m22048d6329e7fc83;
         this.leftHindLeg.zRot += 1.7278761F * arg1_m22048d6329e7fc83;
         this.leftFrontLeg.xRot += ((float) (Math.PI / 4) - local4_2_m22048d6329e7fc83 * 0.2F) * arg1_m22048d6329e7fc83;
         this.leftFrontLeg.yRot += 2.042035F * arg1_m22048d6329e7fc83;
         this.tail.yRot += 0.5F * local4_2_m22048d6329e7fc83 * arg1_m22048d6329e7fc83;
      }
   }

   public AxolotlModel(ModelPart arg0_m05ea8d34229d61cc) {
      super(arg0_m05ea8d34229d61cc);
      this.body = arg0_m05ea8d34229d61cc.getChild("body");
      this.head = this.body.getChild("head");
      this.rightHindLeg = this.body.getChild("right_hind_leg");
      this.leftHindLeg = this.body.getChild("left_hind_leg");
      this.rightFrontLeg = this.body.getChild("right_front_leg");
      this.leftFrontLeg = this.body.getChild("left_front_leg");
      this.tail = this.body.getChild("tail");
      this.topGills = this.head.getChild("top_gills");
      this.leftGills = this.head.getChild("left_gills");
      this.rightGills = this.head.getChild("right_gills");
   }

   private void setupPlayDeadAnimation(float arg0_m308efb88b85d827d) {
      if (!(arg0_m308efb88b85d827d <= 1.0E-5F)) {
         this.leftHindLeg.xRot += 1.4137167F * arg0_m308efb88b85d827d;
         this.leftHindLeg.yRot += 1.0995574F * arg0_m308efb88b85d827d;
         this.leftHindLeg.zRot += (float) (Math.PI / 4) * arg0_m308efb88b85d827d;
         this.leftFrontLeg.xRot += (float) (Math.PI / 4) * arg0_m308efb88b85d827d;
         this.leftFrontLeg.yRot += 2.042035F * arg0_m308efb88b85d827d;
         this.body.xRot += -0.15F * arg0_m308efb88b85d827d;
         this.body.zRot += 0.35F * arg0_m308efb88b85d827d;
      }
   }

   public void setupAnim(AxolotlRenderState arg0_ma559fdaf98f71ebb) {
      super.setupAnim(arg0_ma559fdaf98f71ebb);
      float local2_1_ma559fdaf98f71ebb = arg0_ma559fdaf98f71ebb.playingDeadFactor;
      float local3_2_ma559fdaf98f71ebb = arg0_ma559fdaf98f71ebb.inWaterFactor;
      float local4_3_ma559fdaf98f71ebb = arg0_ma559fdaf98f71ebb.onGroundFactor;
      float local5_4_ma559fdaf98f71ebb = arg0_ma559fdaf98f71ebb.movingFactor;
      float local6_5_ma559fdaf98f71ebb = 1.0F - local5_4_ma559fdaf98f71ebb;
      float local7_6_ma559fdaf98f71ebb = 1.0F - Math.min(local4_3_ma559fdaf98f71ebb, local5_4_ma559fdaf98f71ebb);
      this.body.yRot = this.body.yRot + arg0_ma559fdaf98f71ebb.yRot * (float) (Math.PI / 180.0);
      this.setupSwimmingAnimation(
         arg0_ma559fdaf98f71ebb.ageInTicks, arg0_ma559fdaf98f71ebb.xRot, Math.min(local5_4_ma559fdaf98f71ebb, local3_2_ma559fdaf98f71ebb)
      );
      this.setupWaterHoveringAnimation(arg0_ma559fdaf98f71ebb.ageInTicks, Math.min(local6_5_ma559fdaf98f71ebb, local3_2_ma559fdaf98f71ebb));
      this.setupGroundCrawlingAnimation(arg0_ma559fdaf98f71ebb.ageInTicks, Math.min(local5_4_ma559fdaf98f71ebb, local4_3_ma559fdaf98f71ebb));
      this.setupLayStillOnGroundAnimation(arg0_ma559fdaf98f71ebb.ageInTicks, Math.min(local6_5_ma559fdaf98f71ebb, local4_3_ma559fdaf98f71ebb));
      this.setupPlayDeadAnimation(local2_1_ma559fdaf98f71ebb);
      this.applyMirrorLegRotations(local7_6_ma559fdaf98f71ebb);
   }

   private void setupSwimmingAnimation(float arg0_mc7a67a11e43e3ff0, float arg1_mc7a67a11e43e3ff0, float arg2_mc7a67a11e43e3ff0) {
      if (!(arg2_mc7a67a11e43e3ff0 <= 1.0E-5F)) {
         float local4_1_mc7a67a11e43e3ff0 = arg0_mc7a67a11e43e3ff0 * 0.33F;
         float local5_2_mc7a67a11e43e3ff0 = Mth.sin(local4_1_mc7a67a11e43e3ff0);
         float local6_3_mc7a67a11e43e3ff0 = Mth.cos(local4_1_mc7a67a11e43e3ff0);
         float local7_4_mc7a67a11e43e3ff0 = 0.13F * local5_2_mc7a67a11e43e3ff0;
         this.body.xRot += (arg1_mc7a67a11e43e3ff0 * (float) (Math.PI / 180.0) + local7_4_mc7a67a11e43e3ff0) * arg2_mc7a67a11e43e3ff0;
         this.head.xRot -= local7_4_mc7a67a11e43e3ff0 * 1.8F * arg2_mc7a67a11e43e3ff0;
         this.body.y -= 0.45F * local6_3_mc7a67a11e43e3ff0 * arg2_mc7a67a11e43e3ff0;
         this.topGills.xRot += (-0.5F * local5_2_mc7a67a11e43e3ff0 - 0.8F) * arg2_mc7a67a11e43e3ff0;
         float local8_5_mc7a67a11e43e3ff0 = (0.3F * local5_2_mc7a67a11e43e3ff0 + 0.9F) * arg2_mc7a67a11e43e3ff0;
         this.leftGills.yRot += local8_5_mc7a67a11e43e3ff0;
         this.rightGills.yRot -= local8_5_mc7a67a11e43e3ff0;
         this.tail.yRot = this.tail.yRot + 0.3F * Mth.cos(local4_1_mc7a67a11e43e3ff0 * 0.9F) * arg2_mc7a67a11e43e3ff0;
         this.leftHindLeg.xRot += 1.8849558F * arg2_mc7a67a11e43e3ff0;
         this.leftHindLeg.yRot += -0.4F * local5_2_mc7a67a11e43e3ff0 * arg2_mc7a67a11e43e3ff0;
         this.leftHindLeg.zRot += (float) (Math.PI / 2) * arg2_mc7a67a11e43e3ff0;
         this.leftFrontLeg.xRot += 1.8849558F * arg2_mc7a67a11e43e3ff0;
         this.leftFrontLeg.yRot += (-0.2F * local6_3_mc7a67a11e43e3ff0 - 0.1F) * arg2_mc7a67a11e43e3ff0;
         this.leftFrontLeg.zRot += (float) (Math.PI / 2) * arg2_mc7a67a11e43e3ff0;
      }
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_m736fa7d88ce93e54 = new MeshDefinition();
      PartDefinition local1_1_m736fa7d88ce93e54 = local0_0_m736fa7d88ce93e54.getRoot();
      PartDefinition local2_2_m736fa7d88ce93e54 = local1_1_m736fa7d88ce93e54.addOrReplaceChild(
         "body",
         CubeListBuilder.create().texOffs(0, 11).addBox(-4.0F, -2.0F, -9.0F, 8.0F, 4.0F, 10.0F).texOffs(2, 17).addBox(0.0F, -3.0F, -8.0F, 0.0F, 5.0F, 9.0F),
         PartPose.offset(0.0F, 20.0F, 5.0F)
      );
      CubeDeformation local3_3_m736fa7d88ce93e54 = new CubeDeformation(0.001F);
      PartDefinition local4_4_m736fa7d88ce93e54 = local2_2_m736fa7d88ce93e54.addOrReplaceChild(
         "head",
         CubeListBuilder.create().texOffs(0, 1).addBox(-4.0F, -3.0F, -5.0F, 8.0F, 5.0F, 5.0F, local3_3_m736fa7d88ce93e54),
         PartPose.offset(0.0F, 0.0F, -9.0F)
      );
      CubeListBuilder local5_5_m736fa7d88ce93e54 = CubeListBuilder.create()
         .texOffs(3, 37)
         .addBox(-4.0F, -3.0F, 0.0F, 8.0F, 3.0F, 0.0F, local3_3_m736fa7d88ce93e54);
      CubeListBuilder local6_6_m736fa7d88ce93e54 = CubeListBuilder.create()
         .texOffs(0, 40)
         .addBox(-3.0F, -5.0F, 0.0F, 3.0F, 7.0F, 0.0F, local3_3_m736fa7d88ce93e54);
      CubeListBuilder local7_7_m736fa7d88ce93e54 = CubeListBuilder.create()
         .texOffs(11, 40)
         .addBox(0.0F, -5.0F, 0.0F, 3.0F, 7.0F, 0.0F, local3_3_m736fa7d88ce93e54);
      local4_4_m736fa7d88ce93e54.addOrReplaceChild("top_gills", local5_5_m736fa7d88ce93e54, PartPose.offset(0.0F, -3.0F, -1.0F));
      local4_4_m736fa7d88ce93e54.addOrReplaceChild("left_gills", local6_6_m736fa7d88ce93e54, PartPose.offset(-4.0F, 0.0F, -1.0F));
      local4_4_m736fa7d88ce93e54.addOrReplaceChild("right_gills", local7_7_m736fa7d88ce93e54, PartPose.offset(4.0F, 0.0F, -1.0F));
      CubeListBuilder local8_8_m736fa7d88ce93e54 = CubeListBuilder.create()
         .texOffs(2, 13)
         .addBox(-1.0F, 0.0F, 0.0F, 3.0F, 5.0F, 0.0F, local3_3_m736fa7d88ce93e54);
      CubeListBuilder local9_9_m736fa7d88ce93e54 = CubeListBuilder.create()
         .texOffs(2, 13)
         .addBox(-2.0F, 0.0F, 0.0F, 3.0F, 5.0F, 0.0F, local3_3_m736fa7d88ce93e54);
      local2_2_m736fa7d88ce93e54.addOrReplaceChild("right_hind_leg", local9_9_m736fa7d88ce93e54, PartPose.offset(-3.5F, 1.0F, -1.0F));
      local2_2_m736fa7d88ce93e54.addOrReplaceChild("left_hind_leg", local8_8_m736fa7d88ce93e54, PartPose.offset(3.5F, 1.0F, -1.0F));
      local2_2_m736fa7d88ce93e54.addOrReplaceChild("right_front_leg", local9_9_m736fa7d88ce93e54, PartPose.offset(-3.5F, 1.0F, -8.0F));
      local2_2_m736fa7d88ce93e54.addOrReplaceChild("left_front_leg", local8_8_m736fa7d88ce93e54, PartPose.offset(3.5F, 1.0F, -8.0F));
      local2_2_m736fa7d88ce93e54.addOrReplaceChild(
         "tail", CubeListBuilder.create().texOffs(2, 19).addBox(0.0F, -3.0F, 0.0F, 0.0F, 5.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 1.0F)
      );
      return LayerDefinition.create(local0_0_m736fa7d88ce93e54, 64, 64);
   }
}
