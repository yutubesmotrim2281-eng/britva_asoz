package net.minecraft.client.model.dragon;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.EnderDragonRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.boss.enderdragon.DragonFlightHistory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class EnderDragonModel extends EntityModel<EnderDragonRenderState> {
   private static final int NECK_PART_COUNT = 5;
   private static final int TAIL_PART_COUNT = 12;
   private final ModelPart head;
   private final ModelPart[] neckParts = new ModelPart[5];
   private final ModelPart[] tailParts = new ModelPart[12];
   private final ModelPart jaw;
   private final ModelPart body;
   private final ModelPart leftWing;
   private final ModelPart leftWingTip;
   private final ModelPart leftFrontLeg;
   private final ModelPart leftFrontLegTip;
   private final ModelPart leftFrontFoot;
   private final ModelPart leftRearLeg;
   private final ModelPart leftRearLegTip;
   private final ModelPart leftRearFoot;
   private final ModelPart rightWing;
   private final ModelPart rightWingTip;
   private final ModelPart rightFrontLeg;
   private final ModelPart rightFrontLegTip;
   private final ModelPart rightFrontFoot;
   private final ModelPart rightRearLeg;
   private final ModelPart rightRearLegTip;
   private final ModelPart rightRearFoot;

   public EnderDragonModel(ModelPart arg0_mb94b80f19e6fef15) {
      super(arg0_mb94b80f19e6fef15);
      this.head = arg0_mb94b80f19e6fef15.getChild("head");
      this.jaw = this.head.getChild("jaw");

      for (int local2_1_mb94b80f19e6fef15 = 0; local2_1_mb94b80f19e6fef15 < this.neckParts.length; local2_1_mb94b80f19e6fef15++) {
         this.neckParts[local2_1_mb94b80f19e6fef15] = arg0_mb94b80f19e6fef15.getChild(neckName(local2_1_mb94b80f19e6fef15));
      }

      for (int local2_3_mb94b80f19e6fef15 = 0; local2_3_mb94b80f19e6fef15 < this.tailParts.length; local2_3_mb94b80f19e6fef15++) {
         this.tailParts[local2_3_mb94b80f19e6fef15] = arg0_mb94b80f19e6fef15.getChild(tailName(local2_3_mb94b80f19e6fef15));
      }

      this.body = arg0_mb94b80f19e6fef15.getChild("body");
      this.leftWing = this.body.getChild("left_wing");
      this.leftWingTip = this.leftWing.getChild("left_wing_tip");
      this.leftFrontLeg = this.body.getChild("left_front_leg");
      this.leftFrontLegTip = this.leftFrontLeg.getChild("left_front_leg_tip");
      this.leftFrontFoot = this.leftFrontLegTip.getChild("left_front_foot");
      this.leftRearLeg = this.body.getChild("left_hind_leg");
      this.leftRearLegTip = this.leftRearLeg.getChild("left_hind_leg_tip");
      this.leftRearFoot = this.leftRearLegTip.getChild("left_hind_foot");
      this.rightWing = this.body.getChild("right_wing");
      this.rightWingTip = this.rightWing.getChild("right_wing_tip");
      this.rightFrontLeg = this.body.getChild("right_front_leg");
      this.rightFrontLegTip = this.rightFrontLeg.getChild("right_front_leg_tip");
      this.rightFrontFoot = this.rightFrontLegTip.getChild("right_front_foot");
      this.rightRearLeg = this.body.getChild("right_hind_leg");
      this.rightRearLegTip = this.rightRearLeg.getChild("right_hind_leg_tip");
      this.rightRearFoot = this.rightRearLegTip.getChild("right_hind_foot");
   }

   private void poseLimbs(
      float arg0_mf9f93851e29cf24b,
      ModelPart arg1_mf9f93851e29cf24b,
      ModelPart arg2_mf9f93851e29cf24b,
      ModelPart arg3_mf9f93851e29cf24b,
      ModelPart arg4_mf9f93851e29cf24b,
      ModelPart arg5_mf9f93851e29cf24b,
      ModelPart arg6_mf9f93851e29cf24b
   ) {
      arg4_mf9f93851e29cf24b.xRot = 1.0F + arg0_mf9f93851e29cf24b * 0.1F;
      arg5_mf9f93851e29cf24b.xRot = 0.5F + arg0_mf9f93851e29cf24b * 0.1F;
      arg6_mf9f93851e29cf24b.xRot = 0.75F + arg0_mf9f93851e29cf24b * 0.1F;
      arg1_mf9f93851e29cf24b.xRot = 1.3F + arg0_mf9f93851e29cf24b * 0.1F;
      arg2_mf9f93851e29cf24b.xRot = -0.5F - arg0_mf9f93851e29cf24b * 0.1F;
      arg3_mf9f93851e29cf24b.xRot = 0.75F + arg0_mf9f93851e29cf24b * 0.1F;
   }

   private static String tailName(int arg0_m043d8ff43e157eca) {
      return "tail" + arg0_m043d8ff43e157eca;
   }

   public void setupAnim(EnderDragonRenderState arg0_m4ab78bb536a8368a) {
      super.setupAnim(arg0_m4ab78bb536a8368a);
      float local2_1_m4ab78bb536a8368a = arg0_m4ab78bb536a8368a.flapTime * (float) (Math.PI * 2);
      this.jaw.xRot = (Mth.sin(local2_1_m4ab78bb536a8368a) + 1.0F) * 0.2F;
      float local3_2_m4ab78bb536a8368a = Mth.sin(local2_1_m4ab78bb536a8368a - 1.0F) + 1.0F;
      local3_2_m4ab78bb536a8368a = (local3_2_m4ab78bb536a8368a * local3_2_m4ab78bb536a8368a + local3_2_m4ab78bb536a8368a * 2.0F) * 0.05F;
      this.root.y = (local3_2_m4ab78bb536a8368a - 2.0F) * 16.0F;
      this.root.z = -48.0F;
      this.root.xRot = local3_2_m4ab78bb536a8368a * 2.0F * (float) (Math.PI / 180.0);
      float local4_3_m4ab78bb536a8368a = this.neckParts[0].x;
      float local5_4_m4ab78bb536a8368a = this.neckParts[0].y;
      float local6_5_m4ab78bb536a8368a = this.neckParts[0].z;
      float local7_6_m4ab78bb536a8368a = 1.5F;
      DragonFlightHistory.Sample local8_7_m4ab78bb536a8368a = arg0_m4ab78bb536a8368a.getHistoricalPos(6);
      float local9_8_m4ab78bb536a8368a = Mth.wrapDegrees(arg0_m4ab78bb536a8368a.getHistoricalPos(5).yRot() - arg0_m4ab78bb536a8368a.getHistoricalPos(10).yRot());
      float local10_9_m4ab78bb536a8368a = Mth.wrapDegrees(arg0_m4ab78bb536a8368a.getHistoricalPos(5).yRot() + local9_8_m4ab78bb536a8368a / 2.0F);

      for (int local11_10_m4ab78bb536a8368a = 0; local11_10_m4ab78bb536a8368a < 5; local11_10_m4ab78bb536a8368a++) {
         ModelPart local12_11_m4ab78bb536a8368a = this.neckParts[local11_10_m4ab78bb536a8368a];
         DragonFlightHistory.Sample local13_12_m4ab78bb536a8368a = arg0_m4ab78bb536a8368a.getHistoricalPos(5 - local11_10_m4ab78bb536a8368a);
         float local14_13_m4ab78bb536a8368a = Mth.cos(local11_10_m4ab78bb536a8368a * 0.45F + local2_1_m4ab78bb536a8368a) * 0.15F;
         local12_11_m4ab78bb536a8368a.yRot = Mth.wrapDegrees(local13_12_m4ab78bb536a8368a.yRot() - local8_7_m4ab78bb536a8368a.yRot())
            * (float) (Math.PI / 180.0)
            * 1.5F;
         local12_11_m4ab78bb536a8368a.xRot = local14_13_m4ab78bb536a8368a
            + arg0_m4ab78bb536a8368a.getHeadPartYOffset(local11_10_m4ab78bb536a8368a, local8_7_m4ab78bb536a8368a, local13_12_m4ab78bb536a8368a)
               * (float) (Math.PI / 180.0)
               * 1.5F
               * 5.0F;
         local12_11_m4ab78bb536a8368a.zRot = -Mth.wrapDegrees(local13_12_m4ab78bb536a8368a.yRot() - local10_9_m4ab78bb536a8368a)
            * (float) (Math.PI / 180.0)
            * 1.5F;
         local12_11_m4ab78bb536a8368a.y = local5_4_m4ab78bb536a8368a;
         local12_11_m4ab78bb536a8368a.z = local6_5_m4ab78bb536a8368a;
         local12_11_m4ab78bb536a8368a.x = local4_3_m4ab78bb536a8368a;
         local4_3_m4ab78bb536a8368a -= Mth.sin(local12_11_m4ab78bb536a8368a.yRot) * Mth.cos(local12_11_m4ab78bb536a8368a.xRot) * 10.0F;
         local5_4_m4ab78bb536a8368a += Mth.sin(local12_11_m4ab78bb536a8368a.xRot) * 10.0F;
         local6_5_m4ab78bb536a8368a -= Mth.cos(local12_11_m4ab78bb536a8368a.yRot) * Mth.cos(local12_11_m4ab78bb536a8368a.xRot) * 10.0F;
      }

      this.head.y = local5_4_m4ab78bb536a8368a;
      this.head.z = local6_5_m4ab78bb536a8368a;
      this.head.x = local4_3_m4ab78bb536a8368a;
      DragonFlightHistory.Sample local11_16_m4ab78bb536a8368a = arg0_m4ab78bb536a8368a.getHistoricalPos(0);
      this.head.yRot = Mth.wrapDegrees(local11_16_m4ab78bb536a8368a.yRot() - local8_7_m4ab78bb536a8368a.yRot()) * (float) (Math.PI / 180.0);
      this.head.xRot = Mth.wrapDegrees(arg0_m4ab78bb536a8368a.getHeadPartYOffset(6, local8_7_m4ab78bb536a8368a, local11_16_m4ab78bb536a8368a))
         * (float) (Math.PI / 180.0)
         * 1.5F
         * 5.0F;
      this.head.zRot = -Mth.wrapDegrees(local11_16_m4ab78bb536a8368a.yRot() - local10_9_m4ab78bb536a8368a) * (float) (Math.PI / 180.0);
      this.body.zRot = -local9_8_m4ab78bb536a8368a * 1.5F * (float) (Math.PI / 180.0);
      this.leftWing.xRot = 0.125F - Mth.cos(local2_1_m4ab78bb536a8368a) * 0.2F;
      this.leftWing.yRot = -0.25F;
      this.leftWing.zRot = -(Mth.sin(local2_1_m4ab78bb536a8368a) + 0.125F) * 0.8F;
      this.leftWingTip.zRot = (Mth.sin(local2_1_m4ab78bb536a8368a + 2.0F) + 0.5F) * 0.75F;
      this.rightWing.xRot = this.leftWing.xRot;
      this.rightWing.yRot = -this.leftWing.yRot;
      this.rightWing.zRot = -this.leftWing.zRot;
      this.rightWingTip.zRot = -this.leftWingTip.zRot;
      this.poseLimbs(
         local3_2_m4ab78bb536a8368a, this.leftFrontLeg, this.leftFrontLegTip, this.leftFrontFoot, this.leftRearLeg, this.leftRearLegTip, this.leftRearFoot
      );
      this.poseLimbs(
         local3_2_m4ab78bb536a8368a,
         this.rightFrontLeg,
         this.rightFrontLegTip,
         this.rightFrontFoot,
         this.rightRearLeg,
         this.rightRearLegTip,
         this.rightRearFoot
      );
      float local12_17_m4ab78bb536a8368a = 0.0F;
      local5_4_m4ab78bb536a8368a = this.tailParts[0].y;
      local6_5_m4ab78bb536a8368a = this.tailParts[0].z;
      local4_3_m4ab78bb536a8368a = this.tailParts[0].x;
      local8_7_m4ab78bb536a8368a = arg0_m4ab78bb536a8368a.getHistoricalPos(11);

      for (int local13_18_m4ab78bb536a8368a = 0; local13_18_m4ab78bb536a8368a < 12; local13_18_m4ab78bb536a8368a++) {
         DragonFlightHistory.Sample local14_19_m4ab78bb536a8368a = arg0_m4ab78bb536a8368a.getHistoricalPos(12 + local13_18_m4ab78bb536a8368a);
         local12_17_m4ab78bb536a8368a += Mth.sin(local13_18_m4ab78bb536a8368a * 0.45F + local2_1_m4ab78bb536a8368a) * 0.05F;
         ModelPart local15_20_m4ab78bb536a8368a = this.tailParts[local13_18_m4ab78bb536a8368a];
         local15_20_m4ab78bb536a8368a.yRot = (Mth.wrapDegrees(local14_19_m4ab78bb536a8368a.yRot() - local8_7_m4ab78bb536a8368a.yRot()) * 1.5F + 180.0F)
            * (float) (Math.PI / 180.0);
         local15_20_m4ab78bb536a8368a.xRot = local12_17_m4ab78bb536a8368a
            + (float)(local14_19_m4ab78bb536a8368a.y() - local8_7_m4ab78bb536a8368a.y()) * (float) (Math.PI / 180.0) * 1.5F * 5.0F;
         local15_20_m4ab78bb536a8368a.zRot = Mth.wrapDegrees(local14_19_m4ab78bb536a8368a.yRot() - local10_9_m4ab78bb536a8368a)
            * (float) (Math.PI / 180.0)
            * 1.5F;
         local15_20_m4ab78bb536a8368a.y = local5_4_m4ab78bb536a8368a;
         local15_20_m4ab78bb536a8368a.z = local6_5_m4ab78bb536a8368a;
         local15_20_m4ab78bb536a8368a.x = local4_3_m4ab78bb536a8368a;
         local5_4_m4ab78bb536a8368a += Mth.sin(local15_20_m4ab78bb536a8368a.xRot) * 10.0F;
         local6_5_m4ab78bb536a8368a -= Mth.cos(local15_20_m4ab78bb536a8368a.yRot) * Mth.cos(local15_20_m4ab78bb536a8368a.xRot) * 10.0F;
         local4_3_m4ab78bb536a8368a -= Mth.sin(local15_20_m4ab78bb536a8368a.yRot) * Mth.cos(local15_20_m4ab78bb536a8368a.xRot) * 10.0F;
      }
   }

   private static String neckName(int arg0_m79f30bb4637691fc) {
      return "neck" + arg0_m79f30bb4637691fc;
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_m62508712d18491b8 = new MeshDefinition();
      PartDefinition local1_1_m62508712d18491b8 = local0_0_m62508712d18491b8.getRoot();
      float local2_2_m62508712d18491b8 = -16.0F;
      PartDefinition local3_3_m62508712d18491b8 = local1_1_m62508712d18491b8.addOrReplaceChild(
         "head",
         CubeListBuilder.create()
            .addBox("upperlip", -6.0F, -1.0F, -24.0F, 12, 5, 16, 176, 44)
            .addBox("upperhead", -8.0F, -8.0F, -10.0F, 16, 16, 16, 112, 30)
            .mirror()
            .addBox("scale", -5.0F, -12.0F, -4.0F, 2, 4, 6, 0, 0)
            .addBox("nostril", -5.0F, -3.0F, -22.0F, 2, 2, 4, 112, 0)
            .mirror()
            .addBox("scale", 3.0F, -12.0F, -4.0F, 2, 4, 6, 0, 0)
            .addBox("nostril", 3.0F, -3.0F, -22.0F, 2, 2, 4, 112, 0),
         PartPose.offset(0.0F, 20.0F, -62.0F)
      );
      local3_3_m62508712d18491b8.addOrReplaceChild(
         "jaw", CubeListBuilder.create().addBox("jaw", -6.0F, 0.0F, -16.0F, 12, 4, 16, 176, 65), PartPose.offset(0.0F, 4.0F, -8.0F)
      );
      CubeListBuilder local4_4_m62508712d18491b8 = CubeListBuilder.create()
         .addBox("box", -5.0F, -5.0F, -5.0F, 10, 10, 10, 192, 104)
         .addBox("scale", -1.0F, -9.0F, -3.0F, 2, 4, 6, 48, 0);

      for (int local5_5_m62508712d18491b8 = 0; local5_5_m62508712d18491b8 < 5; local5_5_m62508712d18491b8++) {
         local1_1_m62508712d18491b8.addOrReplaceChild(
            neckName(local5_5_m62508712d18491b8), local4_4_m62508712d18491b8, PartPose.offset(0.0F, 20.0F, -12.0F - local5_5_m62508712d18491b8 * 10.0F)
         );
      }

      for (int local5_7_m62508712d18491b8 = 0; local5_7_m62508712d18491b8 < 12; local5_7_m62508712d18491b8++) {
         local1_1_m62508712d18491b8.addOrReplaceChild(
            tailName(local5_7_m62508712d18491b8), local4_4_m62508712d18491b8, PartPose.offset(0.0F, 10.0F, 60.0F + local5_7_m62508712d18491b8 * 10.0F)
         );
      }

      PartDefinition local5_9_m62508712d18491b8 = local1_1_m62508712d18491b8.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .addBox("body", -12.0F, 1.0F, -16.0F, 24, 24, 64, 0, 0)
            .addBox("scale", -1.0F, -5.0F, -10.0F, 2, 6, 12, 220, 53)
            .addBox("scale", -1.0F, -5.0F, 10.0F, 2, 6, 12, 220, 53)
            .addBox("scale", -1.0F, -5.0F, 30.0F, 2, 6, 12, 220, 53),
         PartPose.offset(0.0F, 3.0F, 8.0F)
      );
      PartDefinition local6_10_m62508712d18491b8 = local5_9_m62508712d18491b8.addOrReplaceChild(
         "left_wing",
         CubeListBuilder.create().mirror().addBox("bone", 0.0F, -4.0F, -4.0F, 56, 8, 8, 112, 88).addBox("skin", 0.0F, 0.0F, 2.0F, 56, 0, 56, -56, 88),
         PartPose.offset(12.0F, 2.0F, -6.0F)
      );
      local6_10_m62508712d18491b8.addOrReplaceChild(
         "left_wing_tip",
         CubeListBuilder.create().mirror().addBox("bone", 0.0F, -2.0F, -2.0F, 56, 4, 4, 112, 136).addBox("skin", 0.0F, 0.0F, 2.0F, 56, 0, 56, -56, 144),
         PartPose.offset(56.0F, 0.0F, 0.0F)
      );
      PartDefinition local7_11_m62508712d18491b8 = local5_9_m62508712d18491b8.addOrReplaceChild(
         "left_front_leg",
         CubeListBuilder.create().addBox("main", -4.0F, -4.0F, -4.0F, 8, 24, 8, 112, 104),
         PartPose.offsetAndRotation(12.0F, 17.0F, -6.0F, 1.3F, 0.0F, 0.0F)
      );
      PartDefinition local8_12_m62508712d18491b8 = local7_11_m62508712d18491b8.addOrReplaceChild(
         "left_front_leg_tip",
         CubeListBuilder.create().addBox("main", -3.0F, -1.0F, -3.0F, 6, 24, 6, 226, 138),
         PartPose.offsetAndRotation(0.0F, 20.0F, -1.0F, -0.5F, 0.0F, 0.0F)
      );
      local8_12_m62508712d18491b8.addOrReplaceChild(
         "left_front_foot",
         CubeListBuilder.create().addBox("main", -4.0F, 0.0F, -12.0F, 8, 4, 16, 144, 104),
         PartPose.offsetAndRotation(0.0F, 23.0F, 0.0F, 0.75F, 0.0F, 0.0F)
      );
      PartDefinition local9_13_m62508712d18491b8 = local5_9_m62508712d18491b8.addOrReplaceChild(
         "left_hind_leg",
         CubeListBuilder.create().addBox("main", -8.0F, -4.0F, -8.0F, 16, 32, 16, 0, 0),
         PartPose.offsetAndRotation(16.0F, 13.0F, 34.0F, 1.0F, 0.0F, 0.0F)
      );
      PartDefinition local10_14_m62508712d18491b8 = local9_13_m62508712d18491b8.addOrReplaceChild(
         "left_hind_leg_tip",
         CubeListBuilder.create().addBox("main", -6.0F, -2.0F, 0.0F, 12, 32, 12, 196, 0),
         PartPose.offsetAndRotation(0.0F, 32.0F, -4.0F, 0.5F, 0.0F, 0.0F)
      );
      local10_14_m62508712d18491b8.addOrReplaceChild(
         "left_hind_foot",
         CubeListBuilder.create().addBox("main", -9.0F, 0.0F, -20.0F, 18, 6, 24, 112, 0),
         PartPose.offsetAndRotation(0.0F, 31.0F, 4.0F, 0.75F, 0.0F, 0.0F)
      );
      PartDefinition local11_15_m62508712d18491b8 = local5_9_m62508712d18491b8.addOrReplaceChild(
         "right_wing",
         CubeListBuilder.create().addBox("bone", -56.0F, -4.0F, -4.0F, 56, 8, 8, 112, 88).addBox("skin", -56.0F, 0.0F, 2.0F, 56, 0, 56, -56, 88),
         PartPose.offset(-12.0F, 2.0F, -6.0F)
      );
      local11_15_m62508712d18491b8.addOrReplaceChild(
         "right_wing_tip",
         CubeListBuilder.create().addBox("bone", -56.0F, -2.0F, -2.0F, 56, 4, 4, 112, 136).addBox("skin", -56.0F, 0.0F, 2.0F, 56, 0, 56, -56, 144),
         PartPose.offset(-56.0F, 0.0F, 0.0F)
      );
      PartDefinition local12_16_m62508712d18491b8 = local5_9_m62508712d18491b8.addOrReplaceChild(
         "right_front_leg",
         CubeListBuilder.create().addBox("main", -4.0F, -4.0F, -4.0F, 8, 24, 8, 112, 104),
         PartPose.offsetAndRotation(-12.0F, 17.0F, -6.0F, 1.3F, 0.0F, 0.0F)
      );
      PartDefinition local13_17_m62508712d18491b8 = local12_16_m62508712d18491b8.addOrReplaceChild(
         "right_front_leg_tip",
         CubeListBuilder.create().addBox("main", -3.0F, -1.0F, -3.0F, 6, 24, 6, 226, 138),
         PartPose.offsetAndRotation(0.0F, 20.0F, -1.0F, -0.5F, 0.0F, 0.0F)
      );
      local13_17_m62508712d18491b8.addOrReplaceChild(
         "right_front_foot",
         CubeListBuilder.create().addBox("main", -4.0F, 0.0F, -12.0F, 8, 4, 16, 144, 104),
         PartPose.offsetAndRotation(0.0F, 23.0F, 0.0F, 0.75F, 0.0F, 0.0F)
      );
      PartDefinition local14_18_m62508712d18491b8 = local5_9_m62508712d18491b8.addOrReplaceChild(
         "right_hind_leg",
         CubeListBuilder.create().addBox("main", -8.0F, -4.0F, -8.0F, 16, 32, 16, 0, 0),
         PartPose.offsetAndRotation(-16.0F, 13.0F, 34.0F, 1.0F, 0.0F, 0.0F)
      );
      PartDefinition local15_19_m62508712d18491b8 = local14_18_m62508712d18491b8.addOrReplaceChild(
         "right_hind_leg_tip",
         CubeListBuilder.create().addBox("main", -6.0F, -2.0F, 0.0F, 12, 32, 12, 196, 0),
         PartPose.offsetAndRotation(0.0F, 32.0F, -4.0F, 0.5F, 0.0F, 0.0F)
      );
      local15_19_m62508712d18491b8.addOrReplaceChild(
         "right_hind_foot",
         CubeListBuilder.create().addBox("main", -9.0F, 0.0F, -20.0F, 18, 6, 24, 112, 0),
         PartPose.offsetAndRotation(0.0F, 31.0F, 4.0F, 0.75F, 0.0F, 0.0F)
      );
      return LayerDefinition.create(local0_0_m62508712d18491b8, 256, 256);
   }
}
