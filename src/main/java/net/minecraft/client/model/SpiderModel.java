package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SpiderModel extends EntityModel<LivingEntityRenderState> {
   private static final String BODY_0 = "body0";
   private static final String BODY_1 = "body1";
   private static final String RIGHT_MIDDLE_FRONT_LEG = "right_middle_front_leg";
   private static final String LEFT_MIDDLE_FRONT_LEG = "left_middle_front_leg";
   private static final String RIGHT_MIDDLE_HIND_LEG = "right_middle_hind_leg";
   private static final String LEFT_MIDDLE_HIND_LEG = "left_middle_hind_leg";
   private final ModelPart head;
   private final ModelPart rightHindLeg;
   private final ModelPart leftHindLeg;
   private final ModelPart rightMiddleHindLeg;
   private final ModelPart leftMiddleHindLeg;
   private final ModelPart rightMiddleFrontLeg;
   private final ModelPart leftMiddleFrontLeg;
   private final ModelPart rightFrontLeg;
   private final ModelPart leftFrontLeg;

   public void setupAnim(LivingEntityRenderState arg0_mb261044909b107e5) {
      super.setupAnim(arg0_mb261044909b107e5);
      this.head.yRot = arg0_mb261044909b107e5.yRot * (float) (Math.PI / 180.0);
      this.head.xRot = arg0_mb261044909b107e5.xRot * (float) (Math.PI / 180.0);
      float local2_1_mb261044909b107e5 = arg0_mb261044909b107e5.walkAnimationPos * 0.6662F;
      float local3_2_mb261044909b107e5 = arg0_mb261044909b107e5.walkAnimationSpeed;
      float local4_3_mb261044909b107e5 = -(Mth.cos(local2_1_mb261044909b107e5 * 2.0F + 0.0F) * 0.4F) * local3_2_mb261044909b107e5;
      float local5_4_mb261044909b107e5 = -(Mth.cos(local2_1_mb261044909b107e5 * 2.0F + (float) Math.PI) * 0.4F) * local3_2_mb261044909b107e5;
      float local6_5_mb261044909b107e5 = -(Mth.cos(local2_1_mb261044909b107e5 * 2.0F + (float) (Math.PI / 2)) * 0.4F) * local3_2_mb261044909b107e5;
      float local7_6_mb261044909b107e5 = -(Mth.cos(local2_1_mb261044909b107e5 * 2.0F + (float) (Math.PI * 3.0 / 2.0)) * 0.4F) * local3_2_mb261044909b107e5;
      float local8_7_mb261044909b107e5 = Math.abs(Mth.sin(local2_1_mb261044909b107e5 + 0.0F) * 0.4F) * local3_2_mb261044909b107e5;
      float local9_8_mb261044909b107e5 = Math.abs(Mth.sin(local2_1_mb261044909b107e5 + (float) Math.PI) * 0.4F) * local3_2_mb261044909b107e5;
      float local10_9_mb261044909b107e5 = Math.abs(Mth.sin(local2_1_mb261044909b107e5 + (float) (Math.PI / 2)) * 0.4F) * local3_2_mb261044909b107e5;
      float local11_10_mb261044909b107e5 = Math.abs(Mth.sin(local2_1_mb261044909b107e5 + (float) (Math.PI * 3.0 / 2.0)) * 0.4F) * local3_2_mb261044909b107e5;
      this.rightHindLeg.yRot += local4_3_mb261044909b107e5;
      this.leftHindLeg.yRot -= local4_3_mb261044909b107e5;
      this.rightMiddleHindLeg.yRot += local5_4_mb261044909b107e5;
      this.leftMiddleHindLeg.yRot -= local5_4_mb261044909b107e5;
      this.rightMiddleFrontLeg.yRot += local6_5_mb261044909b107e5;
      this.leftMiddleFrontLeg.yRot -= local6_5_mb261044909b107e5;
      this.rightFrontLeg.yRot += local7_6_mb261044909b107e5;
      this.leftFrontLeg.yRot -= local7_6_mb261044909b107e5;
      this.rightHindLeg.zRot += local8_7_mb261044909b107e5;
      this.leftHindLeg.zRot -= local8_7_mb261044909b107e5;
      this.rightMiddleHindLeg.zRot += local9_8_mb261044909b107e5;
      this.leftMiddleHindLeg.zRot -= local9_8_mb261044909b107e5;
      this.rightMiddleFrontLeg.zRot += local10_9_mb261044909b107e5;
      this.leftMiddleFrontLeg.zRot -= local10_9_mb261044909b107e5;
      this.rightFrontLeg.zRot += local11_10_mb261044909b107e5;
      this.leftFrontLeg.zRot -= local11_10_mb261044909b107e5;
   }

   public SpiderModel(ModelPart arg0_m8376ac3bf40aefa6) {
      super(arg0_m8376ac3bf40aefa6);
      this.head = arg0_m8376ac3bf40aefa6.getChild("head");
      this.rightHindLeg = arg0_m8376ac3bf40aefa6.getChild("right_hind_leg");
      this.leftHindLeg = arg0_m8376ac3bf40aefa6.getChild("left_hind_leg");
      this.rightMiddleHindLeg = arg0_m8376ac3bf40aefa6.getChild("right_middle_hind_leg");
      this.leftMiddleHindLeg = arg0_m8376ac3bf40aefa6.getChild("left_middle_hind_leg");
      this.rightMiddleFrontLeg = arg0_m8376ac3bf40aefa6.getChild("right_middle_front_leg");
      this.leftMiddleFrontLeg = arg0_m8376ac3bf40aefa6.getChild("left_middle_front_leg");
      this.rightFrontLeg = arg0_m8376ac3bf40aefa6.getChild("right_front_leg");
      this.leftFrontLeg = arg0_m8376ac3bf40aefa6.getChild("left_front_leg");
   }

   public static LayerDefinition createSpiderBodyLayer() {
      MeshDefinition local0_0_meeca78fa6b475688 = new MeshDefinition();
      PartDefinition local1_1_meeca78fa6b475688 = local0_0_meeca78fa6b475688.getRoot();
      int local2_2_meeca78fa6b475688 = 15;
      local1_1_meeca78fa6b475688.addOrReplaceChild(
         "head", CubeListBuilder.create().texOffs(32, 4).addBox(-4.0F, -4.0F, -8.0F, 8.0F, 8.0F, 8.0F), PartPose.offset(0.0F, 15.0F, -3.0F)
      );
      local1_1_meeca78fa6b475688.addOrReplaceChild(
         "body0", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F), PartPose.offset(0.0F, 15.0F, 0.0F)
      );
      local1_1_meeca78fa6b475688.addOrReplaceChild(
         "body1", CubeListBuilder.create().texOffs(0, 12).addBox(-5.0F, -4.0F, -6.0F, 10.0F, 8.0F, 12.0F), PartPose.offset(0.0F, 15.0F, 9.0F)
      );
      CubeListBuilder local3_3_meeca78fa6b475688 = CubeListBuilder.create().texOffs(18, 0).addBox(-15.0F, -1.0F, -1.0F, 16.0F, 2.0F, 2.0F);
      CubeListBuilder local4_4_meeca78fa6b475688 = CubeListBuilder.create().texOffs(18, 0).mirror().addBox(-1.0F, -1.0F, -1.0F, 16.0F, 2.0F, 2.0F);
      float local5_5_meeca78fa6b475688 = (float) (Math.PI / 4);
      float local6_6_meeca78fa6b475688 = (float) (Math.PI / 8);
      local1_1_meeca78fa6b475688.addOrReplaceChild(
         "right_hind_leg", local3_3_meeca78fa6b475688, PartPose.offsetAndRotation(-4.0F, 15.0F, 2.0F, 0.0F, (float) (Math.PI / 4), (float) (-Math.PI / 4))
      );
      local1_1_meeca78fa6b475688.addOrReplaceChild(
         "left_hind_leg", local4_4_meeca78fa6b475688, PartPose.offsetAndRotation(4.0F, 15.0F, 2.0F, 0.0F, (float) (-Math.PI / 4), (float) (Math.PI / 4))
      );
      local1_1_meeca78fa6b475688.addOrReplaceChild(
         "right_middle_hind_leg", local3_3_meeca78fa6b475688, PartPose.offsetAndRotation(-4.0F, 15.0F, 1.0F, 0.0F, (float) (Math.PI / 8), -0.58119464F)
      );
      local1_1_meeca78fa6b475688.addOrReplaceChild(
         "left_middle_hind_leg", local4_4_meeca78fa6b475688, PartPose.offsetAndRotation(4.0F, 15.0F, 1.0F, 0.0F, (float) (-Math.PI / 8), 0.58119464F)
      );
      local1_1_meeca78fa6b475688.addOrReplaceChild(
         "right_middle_front_leg", local3_3_meeca78fa6b475688, PartPose.offsetAndRotation(-4.0F, 15.0F, 0.0F, 0.0F, (float) (-Math.PI / 8), -0.58119464F)
      );
      local1_1_meeca78fa6b475688.addOrReplaceChild(
         "left_middle_front_leg", local4_4_meeca78fa6b475688, PartPose.offsetAndRotation(4.0F, 15.0F, 0.0F, 0.0F, (float) (Math.PI / 8), 0.58119464F)
      );
      local1_1_meeca78fa6b475688.addOrReplaceChild(
         "right_front_leg", local3_3_meeca78fa6b475688, PartPose.offsetAndRotation(-4.0F, 15.0F, -1.0F, 0.0F, (float) (-Math.PI / 4), (float) (-Math.PI / 4))
      );
      local1_1_meeca78fa6b475688.addOrReplaceChild(
         "left_front_leg", local4_4_meeca78fa6b475688, PartPose.offsetAndRotation(4.0F, 15.0F, -1.0F, 0.0F, (float) (Math.PI / 4), (float) (Math.PI / 4))
      );
      return LayerDefinition.create(local0_0_meeca78fa6b475688, 64, 32);
   }
}
