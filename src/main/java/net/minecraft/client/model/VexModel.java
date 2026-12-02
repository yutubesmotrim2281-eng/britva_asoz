package net.minecraft.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.state.VexRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class VexModel extends EntityModel<VexRenderState> implements ArmedModel {
   private final ModelPart body = this.root.getChild("body");
   private final ModelPart rightArm = this.body.getChild("right_arm");
   private final ModelPart leftArm = this.body.getChild("left_arm");
   private final ModelPart rightWing = this.body.getChild("right_wing");
   private final ModelPart leftWing = this.body.getChild("left_wing");
   private final ModelPart head = this.root.getChild("head");

   @Override
   public void translateToHand(HumanoidArm arg0_m49716461ec76b5c7, PoseStack arg1_m49716461ec76b5c7) {
      boolean local3_3_m49716461ec76b5c7 = arg0_m49716461ec76b5c7 == HumanoidArm.RIGHT;
      ModelPart local4_6_m49716461ec76b5c7 = local3_3_m49716461ec76b5c7 ? this.rightArm : this.leftArm;
      this.root.translateAndRotate(arg1_m49716461ec76b5c7);
      this.body.translateAndRotate(arg1_m49716461ec76b5c7);
      local4_6_m49716461ec76b5c7.translateAndRotate(arg1_m49716461ec76b5c7);
      arg1_m49716461ec76b5c7.scale(0.55F, 0.55F, 0.55F);
      this.offsetStackPosition(arg1_m49716461ec76b5c7, local3_3_m49716461ec76b5c7);
   }

   public void setupAnim(VexRenderState arg0_me39d87f7b2ec8885) {
      super.setupAnim(arg0_me39d87f7b2ec8885);
      this.head.yRot = arg0_me39d87f7b2ec8885.yRot * (float) (Math.PI / 180.0);
      this.head.xRot = arg0_me39d87f7b2ec8885.xRot * (float) (Math.PI / 180.0);
      float local2_1_me39d87f7b2ec8885 = Mth.cos(arg0_me39d87f7b2ec8885.ageInTicks * 5.5F * (float) (Math.PI / 180.0)) * 0.1F;
      this.rightArm.zRot = (float) (Math.PI / 5) + local2_1_me39d87f7b2ec8885;
      this.leftArm.zRot = -((float) (Math.PI / 5) + local2_1_me39d87f7b2ec8885);
      if (arg0_me39d87f7b2ec8885.isCharging) {
         this.body.xRot = 0.0F;
         this.setArmsCharging(!arg0_me39d87f7b2ec8885.rightHandItem.isEmpty(), !arg0_me39d87f7b2ec8885.leftHandItem.isEmpty(), local2_1_me39d87f7b2ec8885);
      } else {
         this.body.xRot = (float) (Math.PI / 20);
      }

      this.leftWing.yRot = 1.0995574F + Mth.cos(arg0_me39d87f7b2ec8885.ageInTicks * 45.836624F * (float) (Math.PI / 180.0)) * (float) (Math.PI / 180.0) * 16.2F;
      this.rightWing.yRot = -this.leftWing.yRot;
      this.leftWing.xRot = 0.47123888F;
      this.leftWing.zRot = -0.47123888F;
      this.rightWing.xRot = 0.47123888F;
      this.rightWing.zRot = 0.47123888F;
   }

   private void offsetStackPosition(PoseStack arg0_m4dfd3285871af83e, boolean arg1_m4dfd3285871af83e) {
      if (arg1_m4dfd3285871af83e) {
         arg0_m4dfd3285871af83e.translate(0.046875, -0.15625, 0.078125);
      } else {
         arg0_m4dfd3285871af83e.translate(-0.046875, -0.15625, 0.078125);
      }
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_m5dafb2cccdbc0f2d = new MeshDefinition();
      PartDefinition local1_1_m5dafb2cccdbc0f2d = local0_0_m5dafb2cccdbc0f2d.getRoot();
      PartDefinition local2_2_m5dafb2cccdbc0f2d = local1_1_m5dafb2cccdbc0f2d.addOrReplaceChild(
         "root", CubeListBuilder.create(), PartPose.offset(0.0F, -2.5F, 0.0F)
      );
      local2_2_m5dafb2cccdbc0f2d.addOrReplaceChild(
         "head",
         CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -5.0F, -2.5F, 5.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, 20.0F, 0.0F)
      );
      PartDefinition local3_3_m5dafb2cccdbc0f2d = local2_2_m5dafb2cccdbc0f2d.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(0, 10)
            .addBox(-1.5F, 0.0F, -1.0F, 3.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
            .texOffs(0, 16)
            .addBox(-1.5F, 1.0F, -1.0F, 3.0F, 5.0F, 2.0F, new CubeDeformation(-0.2F)),
         PartPose.offset(0.0F, 20.0F, 0.0F)
      );
      local3_3_m5dafb2cccdbc0f2d.addOrReplaceChild(
         "right_arm",
         CubeListBuilder.create().texOffs(23, 0).addBox(-1.25F, -0.5F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(-0.1F)),
         PartPose.offset(-1.75F, 0.25F, 0.0F)
      );
      local3_3_m5dafb2cccdbc0f2d.addOrReplaceChild(
         "left_arm",
         CubeListBuilder.create().texOffs(23, 6).addBox(-0.75F, -0.5F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(-0.1F)),
         PartPose.offset(1.75F, 0.25F, 0.0F)
      );
      local3_3_m5dafb2cccdbc0f2d.addOrReplaceChild(
         "left_wing",
         CubeListBuilder.create().texOffs(16, 14).mirror().addBox(0.0F, 0.0F, 0.0F, 0.0F, 5.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false),
         PartPose.offset(0.5F, 1.0F, 1.0F)
      );
      local3_3_m5dafb2cccdbc0f2d.addOrReplaceChild(
         "right_wing",
         CubeListBuilder.create().texOffs(16, 14).addBox(0.0F, 0.0F, 0.0F, 0.0F, 5.0F, 8.0F, new CubeDeformation(0.0F)),
         PartPose.offset(-0.5F, 1.0F, 1.0F)
      );
      return LayerDefinition.create(local0_0_m5dafb2cccdbc0f2d, 32, 32);
   }

   private void setArmsCharging(boolean arg0_m7139479c0e0f41ed, boolean arg1_m7139479c0e0f41ed, float arg2_m7139479c0e0f41ed) {
      if (!arg0_m7139479c0e0f41ed && !arg1_m7139479c0e0f41ed) {
         this.rightArm.xRot = -1.2217305F;
         this.rightArm.yRot = (float) (Math.PI / 12);
         this.rightArm.zRot = -0.47123888F - arg2_m7139479c0e0f41ed;
         this.leftArm.xRot = -1.2217305F;
         this.leftArm.yRot = (float) (-Math.PI / 12);
         this.leftArm.zRot = 0.47123888F + arg2_m7139479c0e0f41ed;
      } else {
         if (arg0_m7139479c0e0f41ed) {
            this.rightArm.xRot = (float) (Math.PI * 7.0 / 6.0);
            this.rightArm.yRot = (float) (Math.PI / 12);
            this.rightArm.zRot = -0.47123888F - arg2_m7139479c0e0f41ed;
         }

         if (arg1_m7139479c0e0f41ed) {
            this.leftArm.xRot = (float) (Math.PI * 7.0 / 6.0);
            this.leftArm.yRot = (float) (-Math.PI / 12);
            this.leftArm.zRot = 0.47123888F + arg2_m7139479c0e0f41ed;
         }
      }
   }

   public VexModel(ModelPart arg0_me7b1edf436fbe572) {
      super(arg0_me7b1edf436fbe572.getChild("root"), RenderType::entityTranslucent);
   }
}
