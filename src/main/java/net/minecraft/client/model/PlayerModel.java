package net.minecraft.client.model;

import britva.client.command.impl.MemeSoundCommand;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class PlayerModel extends HumanoidModel<PlayerRenderState> {
   private static final String LEFT_SLEEVE = "left_sleeve";
   private static final String RIGHT_SLEEVE = "right_sleeve";
   private static final String LEFT_PANTS = "left_pants";
   private static final String RIGHT_PANTS = "right_pants";
   private final List<ModelPart> bodyParts;
   public final ModelPart leftSleeve;
   public final ModelPart rightSleeve;
   public final ModelPart leftPants;
   public final ModelPart rightPants;
   public final ModelPart jacket;
   public final ModelPart leftForearm;
   public final ModelPart rightForearm;
   public final ModelPart leftUpperArm;
   public final ModelPart rightUpperArm;
   public final ModelPart leftArmBox;
   public final ModelPart rightArmBox;
   private final boolean slim;

   public PlayerModel(ModelPart arg0_m1460d93fe1f66893, boolean arg1_m1460d93fe1f66893) {
      super(arg0_m1460d93fe1f66893, RenderType::entityTranslucent);
      this.slim = arg1_m1460d93fe1f66893;
      this.leftSleeve = this.leftArm.getChild("left_sleeve");
      this.rightSleeve = this.rightArm.getChild("right_sleeve");
      this.leftPants = this.leftLeg.getChild("left_pants");
      this.rightPants = this.rightLeg.getChild("right_pants");
      this.jacket = this.body.getChild("jacket");
      this.leftForearm = this.leftArm.getChild("left_forearm");
      this.rightForearm = this.rightArm.getChild("right_forearm");
      this.leftUpperArm = this.leftArm.getChild("left_upper_arm");
      this.rightUpperArm = this.rightArm.getChild("right_upper_arm");
      this.leftArmBox = this.leftArm.getChild("left_arm_box");
      this.rightArmBox = this.rightArm.getChild("right_arm_box");
      this.bodyParts = List.of(this.head, this.body, this.leftArm, this.rightArm, this.leftLeg, this.rightLeg);
   }

   public static MeshDefinition createMesh(CubeDeformation arg0_m64e03273db2ec0d2, boolean arg1_m64e03273db2ec0d2) {
      MeshDefinition local2_1_m64e03273db2ec0d2 = HumanoidModel.createMesh(arg0_m64e03273db2ec0d2, 0.0F);
      PartDefinition local3_2_m64e03273db2ec0d2 = local2_1_m64e03273db2ec0d2.getRoot();
      float local4_3_m64e03273db2ec0d2 = 0.25F;
      if (arg1_m64e03273db2ec0d2) {
         PartDefinition local5_4_m64e03273db2ec0d2 = local3_2_m64e03273db2ec0d2.addOrReplaceChild(
            "left_arm", CubeListBuilder.create(), PartPose.offset(5.0F, 2.0F, 0.0F)
         );
         PartDefinition local6_5_m64e03273db2ec0d2 = local3_2_m64e03273db2ec0d2.addOrReplaceChild(
            "right_arm", CubeListBuilder.create(), PartPose.offset(-5.0F, 2.0F, 0.0F)
         );
         local5_4_m64e03273db2ec0d2.addOrReplaceChild(
            "left_arm_box", CubeListBuilder.create().texOffs(32, 48).addBox(-1.0F, -2.0F, -2.0F, 3.0F, 12.0F, 4.0F, arg0_m64e03273db2ec0d2), PartPose.ZERO
         );
         local6_5_m64e03273db2ec0d2.addOrReplaceChild(
            "right_arm_box", CubeListBuilder.create().texOffs(40, 16).addBox(-2.0F, -2.0F, -2.0F, 3.0F, 12.0F, 4.0F, arg0_m64e03273db2ec0d2), PartPose.ZERO
         );
         local5_4_m64e03273db2ec0d2.addOrReplaceChild(
            "left_sleeve",
            CubeListBuilder.create().texOffs(48, 48).addBox(-1.0F, -2.0F, -2.0F, 3.0F, 12.0F, 4.0F, arg0_m64e03273db2ec0d2.extend(0.25F)),
            PartPose.ZERO
         );
         local6_5_m64e03273db2ec0d2.addOrReplaceChild(
            "right_sleeve",
            CubeListBuilder.create().texOffs(40, 32).addBox(-2.0F, -2.0F, -2.0F, 3.0F, 12.0F, 4.0F, arg0_m64e03273db2ec0d2.extend(0.25F)),
            PartPose.ZERO
         );
         local5_4_m64e03273db2ec0d2.addOrReplaceChild(
            "left_upper_arm", CubeListBuilder.create().texOffs(32, 48).addBox(-1.0F, -2.0F, -2.0F, 3.0F, 10.0F, 4.0F, arg0_m64e03273db2ec0d2), PartPose.ZERO
         );
         local6_5_m64e03273db2ec0d2.addOrReplaceChild(
            "right_upper_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-2.0F, -2.0F, -2.0F, 3.0F, 10.0F, 4.0F, arg0_m64e03273db2ec0d2), PartPose.ZERO
         );
         local5_4_m64e03273db2ec0d2.addOrReplaceChild(
            "left_forearm",
            CubeListBuilder.create().texOffs(32, 54).addBox(-1.0F, 0.0F, -2.0F, 3.0F, 6.0F, 4.0F, arg0_m64e03273db2ec0d2),
            PartPose.offset(0.0F, 6.0F, -2.0F)
         );
         local6_5_m64e03273db2ec0d2.addOrReplaceChild(
            "right_forearm",
            CubeListBuilder.create().texOffs(40, 22).addBox(-2.0F, 0.0F, -2.0F, 3.0F, 6.0F, 4.0F, arg0_m64e03273db2ec0d2),
            PartPose.offset(0.0F, 6.0F, -2.0F)
         );
      } else {
         PartDefinition local5_8_m64e03273db2ec0d2 = local3_2_m64e03273db2ec0d2.addOrReplaceChild(
            "left_arm", CubeListBuilder.create(), PartPose.offset(5.0F, 2.0F, 0.0F)
         );
         PartDefinition local6_9_m64e03273db2ec0d2 = local3_2_m64e03273db2ec0d2.addOrReplaceChild(
            "right_arm", CubeListBuilder.create(), PartPose.offset(-5.0F, 2.0F, 0.0F)
         );
         local5_8_m64e03273db2ec0d2.addOrReplaceChild(
            "left_arm_box", CubeListBuilder.create().texOffs(32, 48).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, arg0_m64e03273db2ec0d2), PartPose.ZERO
         );
         local6_9_m64e03273db2ec0d2.addOrReplaceChild(
            "right_arm_box", CubeListBuilder.create().texOffs(40, 16).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, arg0_m64e03273db2ec0d2), PartPose.ZERO
         );
         local5_8_m64e03273db2ec0d2.addOrReplaceChild(
            "left_sleeve",
            CubeListBuilder.create().texOffs(48, 48).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, arg0_m64e03273db2ec0d2.extend(0.25F)),
            PartPose.ZERO
         );
         local6_9_m64e03273db2ec0d2.addOrReplaceChild(
            "right_sleeve",
            CubeListBuilder.create().texOffs(40, 32).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, arg0_m64e03273db2ec0d2.extend(0.25F)),
            PartPose.ZERO
         );
         local5_8_m64e03273db2ec0d2.addOrReplaceChild(
            "left_upper_arm", CubeListBuilder.create().texOffs(32, 48).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 10.0F, 4.0F, arg0_m64e03273db2ec0d2), PartPose.ZERO
         );
         local6_9_m64e03273db2ec0d2.addOrReplaceChild(
            "right_upper_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 10.0F, 4.0F, arg0_m64e03273db2ec0d2), PartPose.ZERO
         );
         local5_8_m64e03273db2ec0d2.addOrReplaceChild(
            "left_forearm",
            CubeListBuilder.create().texOffs(32, 54).addBox(-1.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F, arg0_m64e03273db2ec0d2),
            PartPose.offset(0.0F, 6.0F, -2.0F)
         );
         local6_9_m64e03273db2ec0d2.addOrReplaceChild(
            "right_forearm",
            CubeListBuilder.create().texOffs(40, 22).addBox(-3.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F, arg0_m64e03273db2ec0d2),
            PartPose.offset(0.0F, 6.0F, -2.0F)
         );
      }

      PartDefinition local5_11_m64e03273db2ec0d2 = local3_2_m64e03273db2ec0d2.addOrReplaceChild(
         "left_leg",
         CubeListBuilder.create().texOffs(16, 48).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, arg0_m64e03273db2ec0d2),
         PartPose.offset(1.9F, 12.0F, 0.0F)
      );
      PartDefinition local6_12_m64e03273db2ec0d2 = local3_2_m64e03273db2ec0d2.getChild("right_leg");
      local5_11_m64e03273db2ec0d2.addOrReplaceChild(
         "left_pants",
         CubeListBuilder.create().texOffs(0, 48).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, arg0_m64e03273db2ec0d2.extend(0.25F)),
         PartPose.ZERO
      );
      local6_12_m64e03273db2ec0d2.addOrReplaceChild(
         "right_pants",
         CubeListBuilder.create().texOffs(0, 32).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, arg0_m64e03273db2ec0d2.extend(0.25F)),
         PartPose.ZERO
      );
      PartDefinition local7_13_m64e03273db2ec0d2 = local3_2_m64e03273db2ec0d2.getChild("body");
      local7_13_m64e03273db2ec0d2.addOrReplaceChild(
         "jacket", CubeListBuilder.create().texOffs(16, 32).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, arg0_m64e03273db2ec0d2.extend(0.25F)), PartPose.ZERO
      );
      return local2_1_m64e03273db2ec0d2;
   }

   @Override
   public void translateToHand(HumanoidArm arg0_mc7b8809736038267, PoseStack arg1_mc7b8809736038267) {
      this.root().translateAndRotate(arg1_mc7b8809736038267);
      ModelPart local3_1_mc7b8809736038267 = this.getArm(arg0_mc7b8809736038267);
      if (this.slim) {
         float local4_4_mc7b8809736038267 = 0.5F * (arg0_mc7b8809736038267 == HumanoidArm.RIGHT ? 1 : -1);
         local3_1_mc7b8809736038267.x += local4_4_mc7b8809736038267;
         local3_1_mc7b8809736038267.translateAndRotate(arg1_mc7b8809736038267);
         local3_1_mc7b8809736038267.x -= local4_4_mc7b8809736038267;
      } else {
         local3_1_mc7b8809736038267.translateAndRotate(arg1_mc7b8809736038267);
      }

      ModelPart local4_10_mc7b8809736038267 = arg0_mc7b8809736038267 == HumanoidArm.RIGHT ? this.rightForearm : this.leftForearm;
      if (local4_10_mc7b8809736038267.visible) {
         local4_10_mc7b8809736038267.translateAndRotate(arg1_mc7b8809736038267);
      }
   }

   public void setupAnim(PlayerRenderState arg0_mc8a5d5d1637946a4) {
      boolean local2_3_mc8a5d5d1637946a4 = !arg0_mc8a5d5d1637946a4.isSpectator;
      this.body.visible = local2_3_mc8a5d5d1637946a4;
      this.rightArm.visible = local2_3_mc8a5d5d1637946a4;
      this.leftArm.visible = local2_3_mc8a5d5d1637946a4;
      this.rightLeg.visible = local2_3_mc8a5d5d1637946a4;
      this.leftLeg.visible = local2_3_mc8a5d5d1637946a4;
      this.hat.visible = arg0_mc8a5d5d1637946a4.showHat;
      this.jacket.visible = arg0_mc8a5d5d1637946a4.showJacket;
      this.leftPants.visible = arg0_mc8a5d5d1637946a4.showLeftPants;
      this.rightPants.visible = arg0_mc8a5d5d1637946a4.showRightPants;
      this.leftSleeve.visible = arg0_mc8a5d5d1637946a4.showLeftSleeve;
      this.rightSleeve.visible = arg0_mc8a5d5d1637946a4.showRightSleeve;
      int local3_4_mc8a5d5d1637946a4 = toplesModeFor(arg0_mc8a5d5d1637946a4);
      boolean local4_7_mc8a5d5d1637946a4 = local3_4_mc8a5d5d1637946a4 == 1;
      this.leftForearm.visible = local4_7_mc8a5d5d1637946a4;
      this.rightForearm.visible = local4_7_mc8a5d5d1637946a4;
      this.leftUpperArm.visible = local4_7_mc8a5d5d1637946a4;
      this.rightUpperArm.visible = local4_7_mc8a5d5d1637946a4;
      this.leftArmBox.visible = !local4_7_mc8a5d5d1637946a4;
      this.rightArmBox.visible = !local4_7_mc8a5d5d1637946a4;
      super.setupAnim(arg0_mc8a5d5d1637946a4);
      if (MemeSoundCommand.sixSevenEnabled) {
         float local5_12_mc8a5d5d1637946a4 = arg0_mc8a5d5d1637946a4.ageInTicks * 0.35F;
         float local6_13_mc8a5d5d1637946a4 = Mth.sin(local5_12_mc8a5d5d1637946a4) * 0.7F;
         this.rightSleeve.visible = false;
         this.leftSleeve.visible = false;
         this.rightArm.zRot = 0.25F;
         this.leftArm.zRot = -0.25F;
         this.rightArm.xRot = -1.3F + local6_13_mc8a5d5d1637946a4;
         this.leftArm.xRot = -1.3F - local6_13_mc8a5d5d1637946a4;
         this.rightArm.yRot = 0.0F;
         this.leftArm.yRot = 0.0F;
      }

      if (local4_7_mc8a5d5d1637946a4) {
         float local5_15_mc8a5d5d1637946a4 = arg0_mc8a5d5d1637946a4.ageInTicks % 20.0F / 20.0F;
         float local6_17_mc8a5d5d1637946a4;
         if (local5_15_mc8a5d5d1637946a4 < 0.5F) {
            float local7_16_mc8a5d5d1637946a4 = local5_15_mc8a5d5d1637946a4 / 0.5F;
            local6_17_mc8a5d5d1637946a4 = local7_16_mc8a5d5d1637946a4 * local7_16_mc8a5d5d1637946a4 * (3.0F - 2.0F * local7_16_mc8a5d5d1637946a4);
         } else {
            float local7_19_mc8a5d5d1637946a4 = (local5_15_mc8a5d5d1637946a4 - 0.5F) / 0.5F;
            float local8_20_mc8a5d5d1637946a4 = 1.0F
               - (1.0F - local7_19_mc8a5d5d1637946a4) * (1.0F - local7_19_mc8a5d5d1637946a4) * (1.0F - local7_19_mc8a5d5d1637946a4);
            local6_17_mc8a5d5d1637946a4 = 1.0F - local8_20_mc8a5d5d1637946a4;
         }

         float local7_22_mc8a5d5d1637946a4 = -25.0F;
         float local8_23_mc8a5d5d1637946a4 = 100.0F;
         float local9_24_mc8a5d5d1637946a4 = local7_22_mc8a5d5d1637946a4
            + local6_17_mc8a5d5d1637946a4 * (local8_23_mc8a5d5d1637946a4 - local7_22_mc8a5d5d1637946a4);
         float local10_25_mc8a5d5d1637946a4 = (float)Math.toRadians(local9_24_mc8a5d5d1637946a4);
         float local11_26_mc8a5d5d1637946a4 = (float)Math.toRadians(90.0);
         this.rightSleeve.visible = false;
         this.leftSleeve.visible = false;
         this.rightArm.xRot = -local10_25_mc8a5d5d1637946a4;
         this.leftArm.xRot = -local10_25_mc8a5d5d1637946a4;
         this.rightArm.yRot = 0.0F;
         this.leftArm.yRot = 0.0F;
         this.rightArm.zRot = 0.0F;
         this.leftArm.zRot = 0.0F;
         this.rightForearm.xRot = -local11_26_mc8a5d5d1637946a4;
         this.leftForearm.xRot = -local11_26_mc8a5d5d1637946a4;
         this.rightForearm.yRot = 0.0F;
         this.leftForearm.yRot = 0.0F;
         this.rightForearm.zRot = 0.0F;
         this.leftForearm.zRot = 0.0F;
         float local12_27_mc8a5d5d1637946a4 = local6_17_mc8a5d5d1637946a4 * (float)Math.toRadians(5.0);
         this.body.xRot += local12_27_mc8a5d5d1637946a4;
         this.rightLeg.z += local6_17_mc8a5d5d1637946a4 * 1.5F;
         this.leftLeg.z += local6_17_mc8a5d5d1637946a4 * 1.5F;
      } else if (local3_4_mc8a5d5d1637946a4 == 2) {
         float local5_30_mc8a5d5d1637946a4 = arg0_mc8a5d5d1637946a4.ageInTicks % 20.0F / 20.0F;
         float local6_32_mc8a5d5d1637946a4;
         if (local5_30_mc8a5d5d1637946a4 < 0.5F) {
            float local7_31_mc8a5d5d1637946a4 = local5_30_mc8a5d5d1637946a4 / 0.5F;
            local6_32_mc8a5d5d1637946a4 = local7_31_mc8a5d5d1637946a4 * local7_31_mc8a5d5d1637946a4 * (3.0F - 2.0F * local7_31_mc8a5d5d1637946a4);
         } else {
            float local7_34_mc8a5d5d1637946a4 = (local5_30_mc8a5d5d1637946a4 - 0.5F) / 0.5F;
            float local8_35_mc8a5d5d1637946a4 = 1.0F
               - (1.0F - local7_34_mc8a5d5d1637946a4) * (1.0F - local7_34_mc8a5d5d1637946a4) * (1.0F - local7_34_mc8a5d5d1637946a4);
            local6_32_mc8a5d5d1637946a4 = 1.0F - local8_35_mc8a5d5d1637946a4;
         }

         float local7_37_mc8a5d5d1637946a4 = local6_32_mc8a5d5d1637946a4 * (float)Math.toRadians(10.0);
         this.body.xRot += local7_37_mc8a5d5d1637946a4;
         this.rightLeg.z += local6_32_mc8a5d5d1637946a4 * 1.5F;
         this.leftLeg.z += local6_32_mc8a5d5d1637946a4 * 1.5F;
         this.rightForearm.xRot = 0.0F;
         this.leftForearm.xRot = 0.0F;
      } else {
         this.rightForearm.xRot = 0.0F;
         this.leftForearm.xRot = 0.0F;
         this.rightForearm.yRot = 0.0F;
         this.leftForearm.yRot = 0.0F;
         this.rightForearm.zRot = 0.0F;
         this.leftForearm.zRot = 0.0F;
      }
   }

   private static int toplesModeFor(PlayerRenderState arg0_m59a4d73e47780f7c) {
      if (!MemeSoundCommand.toplesEnabled) {
         return 0;
      }

      try {
         Minecraft local1_2_m59a4d73e47780f7c = Minecraft.getInstance();
         if (local1_2_m59a4d73e47780f7c != null && local1_2_m59a4d73e47780f7c.player != null) {
            if (arg0_m59a4d73e47780f7c.id == local1_2_m59a4d73e47780f7c.player.getId()) {
               return 1;
            }

            double local2_8_m59a4d73e47780f7c = arg0_m59a4d73e47780f7c.x - local1_2_m59a4d73e47780f7c.player.getX();
            double local4_9_m59a4d73e47780f7c = arg0_m59a4d73e47780f7c.y - local1_2_m59a4d73e47780f7c.player.getY();
            double local6_10_m59a4d73e47780f7c = arg0_m59a4d73e47780f7c.z - local1_2_m59a4d73e47780f7c.player.getZ();
            double local8_11_m59a4d73e47780f7c = local2_8_m59a4d73e47780f7c * local2_8_m59a4d73e47780f7c
               + local4_9_m59a4d73e47780f7c * local4_9_m59a4d73e47780f7c
               + local6_10_m59a4d73e47780f7c * local6_10_m59a4d73e47780f7c;
            return local8_11_m59a4d73e47780f7c > 4.0 ? 1 : 2;
         } else {
            return 1;
         }
      } catch (Throwable local1_15_m59a4d73e47780f7c) {
         return 1;
      }
   }

   @Override
   public void setAllVisible(boolean arg0_m78eab3418d80d3c2) {
      super.setAllVisible(arg0_m78eab3418d80d3c2);
      this.leftSleeve.visible = arg0_m78eab3418d80d3c2;
      this.rightSleeve.visible = arg0_m78eab3418d80d3c2;
      this.leftPants.visible = arg0_m78eab3418d80d3c2;
      this.rightPants.visible = arg0_m78eab3418d80d3c2;
      this.jacket.visible = arg0_m78eab3418d80d3c2;
      this.leftForearm.visible = arg0_m78eab3418d80d3c2;
      this.rightForearm.visible = arg0_m78eab3418d80d3c2;
      this.leftUpperArm.visible = arg0_m78eab3418d80d3c2;
      this.rightUpperArm.visible = arg0_m78eab3418d80d3c2;
      this.leftArmBox.visible = arg0_m78eab3418d80d3c2;
      this.rightArmBox.visible = arg0_m78eab3418d80d3c2;
   }

   public ModelPart getRandomBodyPart(RandomSource arg0_mb7398385ffd4ce7f) {
      return Util.getRandom(this.bodyParts, arg0_mb7398385ffd4ce7f);
   }
}
