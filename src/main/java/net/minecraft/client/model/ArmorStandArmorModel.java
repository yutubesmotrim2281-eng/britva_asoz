package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.ArmorStandRenderState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ArmorStandArmorModel extends HumanoidModel<ArmorStandRenderState> {
   public void setupAnim(ArmorStandRenderState var1) {
      super.setupAnim(var1);
      this.head.xRot = (float) (Math.PI / 180.0) * var1.headPose.getX();
      this.head.yRot = (float) (Math.PI / 180.0) * var1.headPose.getY();
      this.head.zRot = (float) (Math.PI / 180.0) * var1.headPose.getZ();
      this.body.xRot = (float) (Math.PI / 180.0) * var1.bodyPose.getX();
      this.body.yRot = (float) (Math.PI / 180.0) * var1.bodyPose.getY();
      this.body.zRot = (float) (Math.PI / 180.0) * var1.bodyPose.getZ();
      this.leftArm.xRot = (float) (Math.PI / 180.0) * var1.leftArmPose.getX();
      this.leftArm.yRot = (float) (Math.PI / 180.0) * var1.leftArmPose.getY();
      this.leftArm.zRot = (float) (Math.PI / 180.0) * var1.leftArmPose.getZ();
      this.rightArm.xRot = (float) (Math.PI / 180.0) * var1.rightArmPose.getX();
      this.rightArm.yRot = (float) (Math.PI / 180.0) * var1.rightArmPose.getY();
      this.rightArm.zRot = (float) (Math.PI / 180.0) * var1.rightArmPose.getZ();
      this.leftLeg.xRot = (float) (Math.PI / 180.0) * var1.leftLegPose.getX();
      this.leftLeg.yRot = (float) (Math.PI / 180.0) * var1.leftLegPose.getY();
      this.leftLeg.zRot = (float) (Math.PI / 180.0) * var1.leftLegPose.getZ();
      this.rightLeg.xRot = (float) (Math.PI / 180.0) * var1.rightLegPose.getX();
      this.rightLeg.yRot = (float) (Math.PI / 180.0) * var1.rightLegPose.getY();
      this.rightLeg.zRot = (float) (Math.PI / 180.0) * var1.rightLegPose.getZ();
   }

   public ArmorStandArmorModel(ModelPart var1) {
      super(var1);
   }

   public static LayerDefinition createBodyLayer(CubeDeformation var0) {
      MeshDefinition var1 = HumanoidModel.createMesh(var0, 0.0F);
      PartDefinition var2 = var1.getRoot();
      PartDefinition var3 = var2.addOrReplaceChild(
         "head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, var0), PartPose.offset(0.0F, 1.0F, 0.0F)
      );
      var3.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, var0.extend(0.5F)), PartPose.ZERO);
      var2.addOrReplaceChild(
         "right_leg",
         CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, var0.extend(-0.1F)),
         PartPose.offset(-1.9F, 11.0F, 0.0F)
      );
      var2.addOrReplaceChild(
         "left_leg",
         CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, var0.extend(-0.1F)),
         PartPose.offset(1.9F, 11.0F, 0.0F)
      );
      return LayerDefinition.create(var1, 64, 32);
   }
}
