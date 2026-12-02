package net.minecraft.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.ZombieVillagerRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ZombieVillagerModel<S extends ZombieVillagerRenderState> extends HumanoidModel<S> implements VillagerLikeModel {
   private final ModelPart hatRim = this.hat.getChild("hat_rim");

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_m5e70e9da888f1e15 = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
      PartDefinition local1_1_m5e70e9da888f1e15 = local0_0_m5e70e9da888f1e15.getRoot();
      PartDefinition local2_2_m5e70e9da888f1e15 = local1_1_m5e70e9da888f1e15.addOrReplaceChild(
         "head",
         new CubeListBuilder().texOffs(0, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F).texOffs(24, 0).addBox(-1.0F, -3.0F, -6.0F, 2.0F, 4.0F, 2.0F),
         PartPose.ZERO
      );
      PartDefinition local3_3_m5e70e9da888f1e15 = local2_2_m5e70e9da888f1e15.addOrReplaceChild(
         "hat", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F, new CubeDeformation(0.5F)), PartPose.ZERO
      );
      local3_3_m5e70e9da888f1e15.addOrReplaceChild(
         "hat_rim",
         CubeListBuilder.create().texOffs(30, 47).addBox(-8.0F, -8.0F, -6.0F, 16.0F, 16.0F, 1.0F),
         PartPose.rotation((float) (-Math.PI / 2), 0.0F, 0.0F)
      );
      local1_1_m5e70e9da888f1e15.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(16, 20)
            .addBox(-4.0F, 0.0F, -3.0F, 8.0F, 12.0F, 6.0F)
            .texOffs(0, 38)
            .addBox(-4.0F, 0.0F, -3.0F, 8.0F, 20.0F, 6.0F, new CubeDeformation(0.05F)),
         PartPose.ZERO
      );
      local1_1_m5e70e9da888f1e15.addOrReplaceChild(
         "right_arm", CubeListBuilder.create().texOffs(44, 22).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(-5.0F, 2.0F, 0.0F)
      );
      local1_1_m5e70e9da888f1e15.addOrReplaceChild(
         "left_arm", CubeListBuilder.create().texOffs(44, 22).mirror().addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(5.0F, 2.0F, 0.0F)
      );
      local1_1_m5e70e9da888f1e15.addOrReplaceChild(
         "right_leg", CubeListBuilder.create().texOffs(0, 22).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(-2.0F, 12.0F, 0.0F)
      );
      local1_1_m5e70e9da888f1e15.addOrReplaceChild(
         "left_leg", CubeListBuilder.create().texOffs(0, 22).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(2.0F, 12.0F, 0.0F)
      );
      return LayerDefinition.create(local0_0_m5e70e9da888f1e15, 64, 64);
   }

   public ZombieVillagerModel(ModelPart arg0_md22f36c88636ccea) {
      super(arg0_md22f36c88636ccea);
   }

   @Override
   public void translateToArms(PoseStack arg0_m58b74f0506dc7632) {
      this.translateToHand(HumanoidArm.RIGHT, arg0_m58b74f0506dc7632);
   }

   public static LayerDefinition createArmorLayer(CubeDeformation arg0_mf69ddfeb707101c5) {
      MeshDefinition local1_1_mf69ddfeb707101c5 = HumanoidModel.createMesh(arg0_mf69ddfeb707101c5, 0.0F);
      PartDefinition local2_2_mf69ddfeb707101c5 = local1_1_mf69ddfeb707101c5.getRoot();
      PartDefinition local3_3_mf69ddfeb707101c5 = local2_2_mf69ddfeb707101c5.addOrReplaceChild(
         "head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 8.0F, 8.0F, arg0_mf69ddfeb707101c5), PartPose.ZERO
      );
      local2_2_mf69ddfeb707101c5.addOrReplaceChild(
         "body", CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, arg0_mf69ddfeb707101c5.extend(0.1F)), PartPose.ZERO
      );
      local2_2_mf69ddfeb707101c5.addOrReplaceChild(
         "right_leg",
         CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, arg0_mf69ddfeb707101c5.extend(0.1F)),
         PartPose.offset(-2.0F, 12.0F, 0.0F)
      );
      local2_2_mf69ddfeb707101c5.addOrReplaceChild(
         "left_leg",
         CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, arg0_mf69ddfeb707101c5.extend(0.1F)),
         PartPose.offset(2.0F, 12.0F, 0.0F)
      );
      local3_3_mf69ddfeb707101c5.getChild("hat").addOrReplaceChild("hat_rim", CubeListBuilder.create(), PartPose.ZERO);
      return LayerDefinition.create(local1_1_mf69ddfeb707101c5, 64, 32);
   }

   public void setupAnim(S arg0_ma74067ac9fed5d91) {
      super.setupAnim(arg0_ma74067ac9fed5d91);
      float local2_1_ma74067ac9fed5d91 = arg0_ma74067ac9fed5d91.attackTime;
      AnimationUtils.animateZombieArms(
         this.leftArm, this.rightArm, arg0_ma74067ac9fed5d91.isAggressive, local2_1_ma74067ac9fed5d91, arg0_ma74067ac9fed5d91.ageInTicks
      );
   }

   @Override
   public void hatVisible(boolean arg0_m05860385a2ca7f65) {
      this.head.visible = arg0_m05860385a2ca7f65;
      this.hat.visible = arg0_m05860385a2ca7f65;
      this.hatRim.visible = arg0_m05860385a2ca7f65;
   }
}
