package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.EndermanRenderState;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class EndermanModel<T extends EndermanRenderState> extends HumanoidModel<T> {
   public void setupAnim(T arg0_m8f9584e6c338d914) {
      super.setupAnim(arg0_m8f9584e6c338d914);
      this.head.visible = true;
      this.rightArm.xRot *= 0.5F;
      this.leftArm.xRot *= 0.5F;
      this.rightLeg.xRot *= 0.5F;
      this.leftLeg.xRot *= 0.5F;
      float local2_1_m8f9584e6c338d914 = 0.4F;
      this.rightArm.xRot = Mth.clamp(this.rightArm.xRot, -0.4F, 0.4F);
      this.leftArm.xRot = Mth.clamp(this.leftArm.xRot, -0.4F, 0.4F);
      this.rightLeg.xRot = Mth.clamp(this.rightLeg.xRot, -0.4F, 0.4F);
      this.leftLeg.xRot = Mth.clamp(this.leftLeg.xRot, -0.4F, 0.4F);
      if (arg0_m8f9584e6c338d914.carriedBlock != null) {
         this.rightArm.xRot = -0.5F;
         this.leftArm.xRot = -0.5F;
         this.rightArm.zRot = 0.05F;
         this.leftArm.zRot = -0.05F;
      }

      if (arg0_m8f9584e6c338d914.isCreepy) {
         float local3_3_m8f9584e6c338d914 = 5.0F;
         this.head.y -= 5.0F;
         this.hat.y += 5.0F;
      }
   }

   public static LayerDefinition createBodyLayer() {
      float local0_0_mcb59074663091db7 = -14.0F;
      MeshDefinition local1_1_mcb59074663091db7 = HumanoidModel.createMesh(CubeDeformation.NONE, -14.0F);
      PartDefinition local2_2_mcb59074663091db7 = local1_1_mcb59074663091db7.getRoot();
      PartDefinition local3_3_mcb59074663091db7 = local2_2_mcb59074663091db7.addOrReplaceChild(
         "head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offset(0.0F, -13.0F, 0.0F)
      );
      local3_3_mcb59074663091db7.addOrReplaceChild(
         "hat", CubeListBuilder.create().texOffs(0, 16).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(-0.5F)), PartPose.ZERO
      );
      local2_2_mcb59074663091db7.addOrReplaceChild(
         "body", CubeListBuilder.create().texOffs(32, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F), PartPose.offset(0.0F, -14.0F, 0.0F)
      );
      local2_2_mcb59074663091db7.addOrReplaceChild(
         "right_arm", CubeListBuilder.create().texOffs(56, 0).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 30.0F, 2.0F), PartPose.offset(-5.0F, -12.0F, 0.0F)
      );
      local2_2_mcb59074663091db7.addOrReplaceChild(
         "left_arm", CubeListBuilder.create().texOffs(56, 0).mirror().addBox(-1.0F, -2.0F, -1.0F, 2.0F, 30.0F, 2.0F), PartPose.offset(5.0F, -12.0F, 0.0F)
      );
      local2_2_mcb59074663091db7.addOrReplaceChild(
         "right_leg", CubeListBuilder.create().texOffs(56, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 30.0F, 2.0F), PartPose.offset(-2.0F, -5.0F, 0.0F)
      );
      local2_2_mcb59074663091db7.addOrReplaceChild(
         "left_leg", CubeListBuilder.create().texOffs(56, 0).mirror().addBox(-1.0F, 0.0F, -1.0F, 2.0F, 30.0F, 2.0F), PartPose.offset(2.0F, -5.0F, 0.0F)
      );
      return LayerDefinition.create(local1_1_mcb59074663091db7, 64, 32);
   }

   public EndermanModel(ModelPart arg0_m5a7980452f755a78) {
      super(arg0_m5a7980452f755a78);
   }
}
