package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.StriderRenderState;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class StriderModel extends EntityModel<StriderRenderState> {
   public static final MeshTransformer BABY_TRANSFORMER = MeshTransformer.scaling(0.5F);
   private static final String RIGHT_BOTTOM_BRISTLE = "right_bottom_bristle";
   private static final String RIGHT_MIDDLE_BRISTLE = "right_middle_bristle";
   private static final String RIGHT_TOP_BRISTLE = "right_top_bristle";
   private static final String LEFT_TOP_BRISTLE = "left_top_bristle";
   private static final String LEFT_MIDDLE_BRISTLE = "left_middle_bristle";
   private static final String LEFT_BOTTOM_BRISTLE = "left_bottom_bristle";
   private final ModelPart rightLeg;
   private final ModelPart leftLeg;
   private final ModelPart body;
   private final ModelPart rightBottomBristle;
   private final ModelPart rightMiddleBristle;
   private final ModelPart rightTopBristle;
   private final ModelPart leftTopBristle;
   private final ModelPart leftMiddleBristle;
   private final ModelPart leftBottomBristle;

   public StriderModel(ModelPart arg0_m3ba935ffe44ae520) {
      super(arg0_m3ba935ffe44ae520);
      this.rightLeg = arg0_m3ba935ffe44ae520.getChild("right_leg");
      this.leftLeg = arg0_m3ba935ffe44ae520.getChild("left_leg");
      this.body = arg0_m3ba935ffe44ae520.getChild("body");
      this.rightBottomBristle = this.body.getChild("right_bottom_bristle");
      this.rightMiddleBristle = this.body.getChild("right_middle_bristle");
      this.rightTopBristle = this.body.getChild("right_top_bristle");
      this.leftTopBristle = this.body.getChild("left_top_bristle");
      this.leftMiddleBristle = this.body.getChild("left_middle_bristle");
      this.leftBottomBristle = this.body.getChild("left_bottom_bristle");
   }

   public void setupAnim(StriderRenderState arg0_m7ca3602f37a9962b) {
      super.setupAnim(arg0_m7ca3602f37a9962b);
      float local2_1_m7ca3602f37a9962b = arg0_m7ca3602f37a9962b.walkAnimationPos;
      float local3_2_m7ca3602f37a9962b = Math.min(arg0_m7ca3602f37a9962b.walkAnimationSpeed, 0.25F);
      if (!arg0_m7ca3602f37a9962b.isRidden) {
         this.body.xRot = arg0_m7ca3602f37a9962b.xRot * (float) (Math.PI / 180.0);
         this.body.yRot = arg0_m7ca3602f37a9962b.yRot * (float) (Math.PI / 180.0);
      } else {
         this.body.xRot = 0.0F;
         this.body.yRot = 0.0F;
      }

      float local4_5_m7ca3602f37a9962b = 1.5F;
      this.body.zRot = 0.1F * Mth.sin(local2_1_m7ca3602f37a9962b * 1.5F) * 4.0F * local3_2_m7ca3602f37a9962b;
      this.body.y = 2.0F;
      this.body.y = this.body.y - 2.0F * Mth.cos(local2_1_m7ca3602f37a9962b * 1.5F) * 2.0F * local3_2_m7ca3602f37a9962b;
      this.leftLeg.xRot = Mth.sin(local2_1_m7ca3602f37a9962b * 1.5F * 0.5F) * 2.0F * local3_2_m7ca3602f37a9962b;
      this.rightLeg.xRot = Mth.sin(local2_1_m7ca3602f37a9962b * 1.5F * 0.5F + (float) Math.PI) * 2.0F * local3_2_m7ca3602f37a9962b;
      this.leftLeg.zRot = (float) (Math.PI / 18) * Mth.cos(local2_1_m7ca3602f37a9962b * 1.5F * 0.5F) * local3_2_m7ca3602f37a9962b;
      this.rightLeg.zRot = (float) (Math.PI / 18) * Mth.cos(local2_1_m7ca3602f37a9962b * 1.5F * 0.5F + (float) Math.PI) * local3_2_m7ca3602f37a9962b;
      this.leftLeg.y = 8.0F + 2.0F * Mth.sin(local2_1_m7ca3602f37a9962b * 1.5F * 0.5F + (float) Math.PI) * 2.0F * local3_2_m7ca3602f37a9962b;
      this.rightLeg.y = 8.0F + 2.0F * Mth.sin(local2_1_m7ca3602f37a9962b * 1.5F * 0.5F) * 2.0F * local3_2_m7ca3602f37a9962b;
      this.rightBottomBristle.zRot = -1.2217305F;
      this.rightMiddleBristle.zRot = -1.134464F;
      this.rightTopBristle.zRot = -0.87266463F;
      this.leftTopBristle.zRot = 0.87266463F;
      this.leftMiddleBristle.zRot = 1.134464F;
      this.leftBottomBristle.zRot = 1.2217305F;
      float local5_6_m7ca3602f37a9962b = Mth.cos(local2_1_m7ca3602f37a9962b * 1.5F + (float) Math.PI) * local3_2_m7ca3602f37a9962b;
      this.rightBottomBristle.zRot += local5_6_m7ca3602f37a9962b * 1.3F;
      this.rightMiddleBristle.zRot += local5_6_m7ca3602f37a9962b * 1.2F;
      this.rightTopBristle.zRot += local5_6_m7ca3602f37a9962b * 0.6F;
      this.leftTopBristle.zRot += local5_6_m7ca3602f37a9962b * 0.6F;
      this.leftMiddleBristle.zRot += local5_6_m7ca3602f37a9962b * 1.2F;
      this.leftBottomBristle.zRot += local5_6_m7ca3602f37a9962b * 1.3F;
      float local6_7_m7ca3602f37a9962b = 1.0F;
      float local7_8_m7ca3602f37a9962b = 1.0F;
      this.rightBottomBristle.zRot = this.rightBottomBristle.zRot + 0.05F * Mth.sin(arg0_m7ca3602f37a9962b.ageInTicks * 1.0F * -0.4F);
      this.rightMiddleBristle.zRot = this.rightMiddleBristle.zRot + 0.1F * Mth.sin(arg0_m7ca3602f37a9962b.ageInTicks * 1.0F * 0.2F);
      this.rightTopBristle.zRot = this.rightTopBristle.zRot + 0.1F * Mth.sin(arg0_m7ca3602f37a9962b.ageInTicks * 1.0F * 0.4F);
      this.leftTopBristle.zRot = this.leftTopBristle.zRot + 0.1F * Mth.sin(arg0_m7ca3602f37a9962b.ageInTicks * 1.0F * 0.4F);
      this.leftMiddleBristle.zRot = this.leftMiddleBristle.zRot + 0.1F * Mth.sin(arg0_m7ca3602f37a9962b.ageInTicks * 1.0F * 0.2F);
      this.leftBottomBristle.zRot = this.leftBottomBristle.zRot + 0.05F * Mth.sin(arg0_m7ca3602f37a9962b.ageInTicks * 1.0F * -0.4F);
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_m34c3b0121e39e3d2 = new MeshDefinition();
      PartDefinition local1_1_m34c3b0121e39e3d2 = local0_0_m34c3b0121e39e3d2.getRoot();
      local1_1_m34c3b0121e39e3d2.addOrReplaceChild(
         "right_leg", CubeListBuilder.create().texOffs(0, 32).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 16.0F, 4.0F), PartPose.offset(-4.0F, 8.0F, 0.0F)
      );
      local1_1_m34c3b0121e39e3d2.addOrReplaceChild(
         "left_leg", CubeListBuilder.create().texOffs(0, 55).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 16.0F, 4.0F), PartPose.offset(4.0F, 8.0F, 0.0F)
      );
      PartDefinition local2_2_m34c3b0121e39e3d2 = local1_1_m34c3b0121e39e3d2.addOrReplaceChild(
         "body", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -6.0F, -8.0F, 16.0F, 14.0F, 16.0F), PartPose.offset(0.0F, 1.0F, 0.0F)
      );
      local2_2_m34c3b0121e39e3d2.addOrReplaceChild(
         "right_bottom_bristle",
         CubeListBuilder.create().texOffs(16, 65).addBox(-12.0F, 0.0F, 0.0F, 12.0F, 0.0F, 16.0F, true),
         PartPose.offsetAndRotation(-8.0F, 4.0F, -8.0F, 0.0F, 0.0F, -1.2217305F)
      );
      local2_2_m34c3b0121e39e3d2.addOrReplaceChild(
         "right_middle_bristle",
         CubeListBuilder.create().texOffs(16, 49).addBox(-12.0F, 0.0F, 0.0F, 12.0F, 0.0F, 16.0F, true),
         PartPose.offsetAndRotation(-8.0F, -1.0F, -8.0F, 0.0F, 0.0F, -1.134464F)
      );
      local2_2_m34c3b0121e39e3d2.addOrReplaceChild(
         "right_top_bristle",
         CubeListBuilder.create().texOffs(16, 33).addBox(-12.0F, 0.0F, 0.0F, 12.0F, 0.0F, 16.0F, true),
         PartPose.offsetAndRotation(-8.0F, -5.0F, -8.0F, 0.0F, 0.0F, -0.87266463F)
      );
      local2_2_m34c3b0121e39e3d2.addOrReplaceChild(
         "left_top_bristle",
         CubeListBuilder.create().texOffs(16, 33).addBox(0.0F, 0.0F, 0.0F, 12.0F, 0.0F, 16.0F),
         PartPose.offsetAndRotation(8.0F, -6.0F, -8.0F, 0.0F, 0.0F, 0.87266463F)
      );
      local2_2_m34c3b0121e39e3d2.addOrReplaceChild(
         "left_middle_bristle",
         CubeListBuilder.create().texOffs(16, 49).addBox(0.0F, 0.0F, 0.0F, 12.0F, 0.0F, 16.0F),
         PartPose.offsetAndRotation(8.0F, -2.0F, -8.0F, 0.0F, 0.0F, 1.134464F)
      );
      local2_2_m34c3b0121e39e3d2.addOrReplaceChild(
         "left_bottom_bristle",
         CubeListBuilder.create().texOffs(16, 65).addBox(0.0F, 0.0F, 0.0F, 12.0F, 0.0F, 16.0F),
         PartPose.offsetAndRotation(8.0F, 3.0F, -8.0F, 0.0F, 0.0F, 1.2217305F)
      );
      return LayerDefinition.create(local0_0_m34c3b0121e39e3d2, 64, 128);
   }
}
