package net.minecraft.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.ArmorStandRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ArmorStandModel extends ArmorStandArmorModel {
   private static final String RIGHT_BODY_STICK = "right_body_stick";
   private static final String LEFT_BODY_STICK = "left_body_stick";
   private static final String SHOULDER_STICK = "shoulder_stick";
   private static final String BASE_PLATE = "base_plate";
   private final ModelPart rightBodyStick;
   private final ModelPart leftBodyStick;
   private final ModelPart shoulderStick;
   private final ModelPart basePlate;

   @Override
   public void translateToHand(HumanoidArm arg0_m36096f7c2cbeae7c, PoseStack arg1_m36096f7c2cbeae7c) {
      ModelPart local3_1_m36096f7c2cbeae7c = this.getArm(arg0_m36096f7c2cbeae7c);
      boolean local4_2_m36096f7c2cbeae7c = local3_1_m36096f7c2cbeae7c.visible;
      local3_1_m36096f7c2cbeae7c.visible = true;
      super.translateToHand(arg0_m36096f7c2cbeae7c, arg1_m36096f7c2cbeae7c);
      local3_1_m36096f7c2cbeae7c.visible = local4_2_m36096f7c2cbeae7c;
   }

   public ArmorStandModel(ModelPart arg0_m1a604db5d393d14b) {
      super(arg0_m1a604db5d393d14b);
      this.rightBodyStick = arg0_m1a604db5d393d14b.getChild("right_body_stick");
      this.leftBodyStick = arg0_m1a604db5d393d14b.getChild("left_body_stick");
      this.shoulderStick = arg0_m1a604db5d393d14b.getChild("shoulder_stick");
      this.basePlate = arg0_m1a604db5d393d14b.getChild("base_plate");
      this.hat.visible = false;
   }

   @Override
   public void setupAnim(ArmorStandRenderState arg0_m123b61ba9a2eaad4) {
      super.setupAnim(arg0_m123b61ba9a2eaad4);
      this.basePlate.yRot = (float) (Math.PI / 180.0) * -arg0_m123b61ba9a2eaad4.yRot;
      this.leftArm.visible = arg0_m123b61ba9a2eaad4.showArms;
      this.rightArm.visible = arg0_m123b61ba9a2eaad4.showArms;
      this.basePlate.visible = arg0_m123b61ba9a2eaad4.showBasePlate;
      this.rightBodyStick.xRot = (float) (Math.PI / 180.0) * arg0_m123b61ba9a2eaad4.bodyPose.getX();
      this.rightBodyStick.yRot = (float) (Math.PI / 180.0) * arg0_m123b61ba9a2eaad4.bodyPose.getY();
      this.rightBodyStick.zRot = (float) (Math.PI / 180.0) * arg0_m123b61ba9a2eaad4.bodyPose.getZ();
      this.leftBodyStick.xRot = (float) (Math.PI / 180.0) * arg0_m123b61ba9a2eaad4.bodyPose.getX();
      this.leftBodyStick.yRot = (float) (Math.PI / 180.0) * arg0_m123b61ba9a2eaad4.bodyPose.getY();
      this.leftBodyStick.zRot = (float) (Math.PI / 180.0) * arg0_m123b61ba9a2eaad4.bodyPose.getZ();
      this.shoulderStick.xRot = (float) (Math.PI / 180.0) * arg0_m123b61ba9a2eaad4.bodyPose.getX();
      this.shoulderStick.yRot = (float) (Math.PI / 180.0) * arg0_m123b61ba9a2eaad4.bodyPose.getY();
      this.shoulderStick.zRot = (float) (Math.PI / 180.0) * arg0_m123b61ba9a2eaad4.bodyPose.getZ();
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_mb569f5a583965536 = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
      PartDefinition local1_1_mb569f5a583965536 = local0_0_mb569f5a583965536.getRoot();
      local1_1_mb569f5a583965536.addOrReplaceChild(
         "head", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 7.0F, 2.0F), PartPose.offset(0.0F, 1.0F, 0.0F)
      );
      local1_1_mb569f5a583965536.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 26).addBox(-6.0F, 0.0F, -1.5F, 12.0F, 3.0F, 3.0F), PartPose.ZERO);
      local1_1_mb569f5a583965536.addOrReplaceChild(
         "right_arm", CubeListBuilder.create().texOffs(24, 0).addBox(-2.0F, -2.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offset(-5.0F, 2.0F, 0.0F)
      );
      local1_1_mb569f5a583965536.addOrReplaceChild(
         "left_arm", CubeListBuilder.create().texOffs(32, 16).mirror().addBox(0.0F, -2.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offset(5.0F, 2.0F, 0.0F)
      );
      local1_1_mb569f5a583965536.addOrReplaceChild(
         "right_leg", CubeListBuilder.create().texOffs(8, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 11.0F, 2.0F), PartPose.offset(-1.9F, 12.0F, 0.0F)
      );
      local1_1_mb569f5a583965536.addOrReplaceChild(
         "left_leg", CubeListBuilder.create().texOffs(40, 16).mirror().addBox(-1.0F, 0.0F, -1.0F, 2.0F, 11.0F, 2.0F), PartPose.offset(1.9F, 12.0F, 0.0F)
      );
      local1_1_mb569f5a583965536.addOrReplaceChild(
         "right_body_stick", CubeListBuilder.create().texOffs(16, 0).addBox(-3.0F, 3.0F, -1.0F, 2.0F, 7.0F, 2.0F), PartPose.ZERO
      );
      local1_1_mb569f5a583965536.addOrReplaceChild(
         "left_body_stick", CubeListBuilder.create().texOffs(48, 16).addBox(1.0F, 3.0F, -1.0F, 2.0F, 7.0F, 2.0F), PartPose.ZERO
      );
      local1_1_mb569f5a583965536.addOrReplaceChild(
         "shoulder_stick", CubeListBuilder.create().texOffs(0, 48).addBox(-4.0F, 10.0F, -1.0F, 8.0F, 2.0F, 2.0F), PartPose.ZERO
      );
      local1_1_mb569f5a583965536.addOrReplaceChild(
         "base_plate", CubeListBuilder.create().texOffs(0, 32).addBox(-6.0F, 11.0F, -6.0F, 12.0F, 1.0F, 12.0F), PartPose.offset(0.0F, 12.0F, 0.0F)
      );
      return LayerDefinition.create(local0_0_mb569f5a583965536, 64, 64);
   }
}
