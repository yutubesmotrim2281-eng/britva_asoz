package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class DrownedModel extends ZombieModel<ZombieRenderState> {
   public DrownedModel(ModelPart arg0_m3a9b999593f66fe7) {
      super(arg0_m3a9b999593f66fe7);
   }

   public static LayerDefinition createBodyLayer(CubeDeformation arg0_m2dc266e42f241896) {
      MeshDefinition local1_1_m2dc266e42f241896 = HumanoidModel.createMesh(arg0_m2dc266e42f241896, 0.0F);
      PartDefinition local2_2_m2dc266e42f241896 = local1_1_m2dc266e42f241896.getRoot();
      local2_2_m2dc266e42f241896.addOrReplaceChild(
         "left_arm",
         CubeListBuilder.create().texOffs(32, 48).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, arg0_m2dc266e42f241896),
         PartPose.offset(5.0F, 2.0F, 0.0F)
      );
      local2_2_m2dc266e42f241896.addOrReplaceChild(
         "left_leg",
         CubeListBuilder.create().texOffs(16, 48).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, arg0_m2dc266e42f241896),
         PartPose.offset(1.9F, 12.0F, 0.0F)
      );
      return LayerDefinition.create(local1_1_m2dc266e42f241896, 64, 64);
   }

   @Override
   public void setupAnim(ZombieRenderState arg0_m5a876d5751dbc388) {
      super.setupAnim(arg0_m5a876d5751dbc388);
      if (arg0_m5a876d5751dbc388.leftArmPose == HumanoidModel.ArmPose.THROW_SPEAR) {
         this.leftArm.xRot = this.leftArm.xRot * 0.5F - (float) Math.PI;
         this.leftArm.yRot = 0.0F;
      }

      if (arg0_m5a876d5751dbc388.rightArmPose == HumanoidModel.ArmPose.THROW_SPEAR) {
         this.rightArm.xRot = this.rightArm.xRot * 0.5F - (float) Math.PI;
         this.rightArm.yRot = 0.0F;
      }

      float local2_3_m5a876d5751dbc388 = arg0_m5a876d5751dbc388.swimAmount;
      if (local2_3_m5a876d5751dbc388 > 0.0F) {
         this.rightArm.xRot = Mth.rotLerpRad(local2_3_m5a876d5751dbc388, this.rightArm.xRot, (float) (-Math.PI * 4.0 / 5.0))
            + local2_3_m5a876d5751dbc388 * 0.35F * Mth.sin(0.1F * arg0_m5a876d5751dbc388.ageInTicks);
         this.leftArm.xRot = Mth.rotLerpRad(local2_3_m5a876d5751dbc388, this.leftArm.xRot, (float) (-Math.PI * 4.0 / 5.0))
            - local2_3_m5a876d5751dbc388 * 0.35F * Mth.sin(0.1F * arg0_m5a876d5751dbc388.ageInTicks);
         this.rightArm.zRot = Mth.rotLerpRad(local2_3_m5a876d5751dbc388, this.rightArm.zRot, -0.15F);
         this.leftArm.zRot = Mth.rotLerpRad(local2_3_m5a876d5751dbc388, this.leftArm.zRot, 0.15F);
         this.leftLeg.xRot = this.leftLeg.xRot - local2_3_m5a876d5751dbc388 * 0.55F * Mth.sin(0.1F * arg0_m5a876d5751dbc388.ageInTicks);
         this.rightLeg.xRot = this.rightLeg.xRot + local2_3_m5a876d5751dbc388 * 0.55F * Mth.sin(0.1F * arg0_m5a876d5751dbc388.ageInTicks);
         this.head.xRot = 0.0F;
      }
   }
}
