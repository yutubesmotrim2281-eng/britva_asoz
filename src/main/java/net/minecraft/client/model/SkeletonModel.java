package net.minecraft.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SkeletonModel<S extends SkeletonRenderState> extends HumanoidModel<S> {
   protected static void createDefaultSkeletonMesh(PartDefinition arg0_m22661ddc05e8951c) {
      arg0_m22661ddc05e8951c.addOrReplaceChild(
         "right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offset(-5.0F, 2.0F, 0.0F)
      );
      arg0_m22661ddc05e8951c.addOrReplaceChild(
         "left_arm", CubeListBuilder.create().texOffs(40, 16).mirror().addBox(-1.0F, -2.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offset(5.0F, 2.0F, 0.0F)
      );
      arg0_m22661ddc05e8951c.addOrReplaceChild(
         "right_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offset(-2.0F, 12.0F, 0.0F)
      );
      arg0_m22661ddc05e8951c.addOrReplaceChild(
         "left_leg", CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offset(2.0F, 12.0F, 0.0F)
      );
   }

   public SkeletonModel(ModelPart arg0_m2138d93472e673c6) {
      super(arg0_m2138d93472e673c6);
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_m43283ec2df7cc688 = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
      PartDefinition local1_1_m43283ec2df7cc688 = local0_0_m43283ec2df7cc688.getRoot();
      createDefaultSkeletonMesh(local1_1_m43283ec2df7cc688);
      return LayerDefinition.create(local0_0_m43283ec2df7cc688, 64, 32);
   }

   @Override
   public void translateToHand(HumanoidArm arg0_m1bf83c9127bb6b5d, PoseStack arg1_m1bf83c9127bb6b5d) {
      this.root().translateAndRotate(arg1_m1bf83c9127bb6b5d);
      float local3_3_m1bf83c9127bb6b5d = arg0_m1bf83c9127bb6b5d == HumanoidArm.RIGHT ? 1.0F : -1.0F;
      ModelPart local4_4_m1bf83c9127bb6b5d = this.getArm(arg0_m1bf83c9127bb6b5d);
      local4_4_m1bf83c9127bb6b5d.x += local3_3_m1bf83c9127bb6b5d;
      local4_4_m1bf83c9127bb6b5d.translateAndRotate(arg1_m1bf83c9127bb6b5d);
      local4_4_m1bf83c9127bb6b5d.x -= local3_3_m1bf83c9127bb6b5d;
   }

   public void setupAnim(S arg0_m4232575da213bf1f) {
      super.setupAnim(arg0_m4232575da213bf1f);
      if (arg0_m4232575da213bf1f.isAggressive && !arg0_m4232575da213bf1f.isHoldingBow) {
         float local2_1_m4232575da213bf1f = arg0_m4232575da213bf1f.attackTime;
         float local3_2_m4232575da213bf1f = Mth.sin(local2_1_m4232575da213bf1f * (float) Math.PI);
         float local4_3_m4232575da213bf1f = Mth.sin((1.0F - (1.0F - local2_1_m4232575da213bf1f) * (1.0F - local2_1_m4232575da213bf1f)) * (float) Math.PI);
         this.rightArm.zRot = 0.0F;
         this.leftArm.zRot = 0.0F;
         this.rightArm.yRot = -(0.1F - local3_2_m4232575da213bf1f * 0.6F);
         this.leftArm.yRot = 0.1F - local3_2_m4232575da213bf1f * 0.6F;
         this.rightArm.xRot = (float) (-Math.PI / 2);
         this.leftArm.xRot = (float) (-Math.PI / 2);
         this.rightArm.xRot -= local3_2_m4232575da213bf1f * 1.2F - local4_3_m4232575da213bf1f * 0.4F;
         this.leftArm.xRot -= local3_2_m4232575da213bf1f * 1.2F - local4_3_m4232575da213bf1f * 0.4F;
         AnimationUtils.bobArms(this.rightArm, this.leftArm, arg0_m4232575da213bf1f.ageInTicks);
      }
   }
}
