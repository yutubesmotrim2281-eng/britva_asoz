package net.minecraft.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.WitchRenderState;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class WitchModel extends EntityModel<WitchRenderState> implements HeadedModel, VillagerLikeModel {
   protected final ModelPart nose;
   private final ModelPart head;
   private final ModelPart hat;
   private final ModelPart hatRim;
   private final ModelPart rightLeg;
   private final ModelPart leftLeg;
   private final ModelPart arms;

   public void setupAnim(WitchRenderState arg0_m6fb8988bcb75e2c1) {
      super.setupAnim(arg0_m6fb8988bcb75e2c1);
      this.head.yRot = arg0_m6fb8988bcb75e2c1.yRot * (float) (Math.PI / 180.0);
      this.head.xRot = arg0_m6fb8988bcb75e2c1.xRot * (float) (Math.PI / 180.0);
      this.rightLeg.xRot = Mth.cos(arg0_m6fb8988bcb75e2c1.walkAnimationPos * 0.6662F) * 1.4F * arg0_m6fb8988bcb75e2c1.walkAnimationSpeed * 0.5F;
      this.leftLeg.xRot = Mth.cos(arg0_m6fb8988bcb75e2c1.walkAnimationPos * 0.6662F + (float) Math.PI)
         * 1.4F
         * arg0_m6fb8988bcb75e2c1.walkAnimationSpeed
         * 0.5F;
      float local2_1_m6fb8988bcb75e2c1 = 0.01F * (arg0_m6fb8988bcb75e2c1.entityId % 10);
      this.nose.xRot = Mth.sin(arg0_m6fb8988bcb75e2c1.ageInTicks * local2_1_m6fb8988bcb75e2c1) * 4.5F * (float) (Math.PI / 180.0);
      this.nose.zRot = Mth.cos(arg0_m6fb8988bcb75e2c1.ageInTicks * local2_1_m6fb8988bcb75e2c1) * 2.5F * (float) (Math.PI / 180.0);
      if (arg0_m6fb8988bcb75e2c1.isHoldingItem) {
         this.nose.setPos(0.0F, 1.0F, -1.5F);
         this.nose.xRot = -0.9F;
      }
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_mac75b5413e4bd0b5 = VillagerModel.createBodyModel();
      PartDefinition local1_1_mac75b5413e4bd0b5 = local0_0_mac75b5413e4bd0b5.getRoot();
      PartDefinition local2_2_mac75b5413e4bd0b5 = local1_1_mac75b5413e4bd0b5.addOrReplaceChild(
         "head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F), PartPose.ZERO
      );
      PartDefinition local3_3_mac75b5413e4bd0b5 = local2_2_mac75b5413e4bd0b5.addOrReplaceChild(
         "hat", CubeListBuilder.create().texOffs(0, 64).addBox(0.0F, 0.0F, 0.0F, 10.0F, 2.0F, 10.0F), PartPose.offset(-5.0F, -10.03125F, -5.0F)
      );
      PartDefinition local4_4_mac75b5413e4bd0b5 = local3_3_mac75b5413e4bd0b5.addOrReplaceChild(
         "hat2",
         CubeListBuilder.create().texOffs(0, 76).addBox(0.0F, 0.0F, 0.0F, 7.0F, 4.0F, 7.0F),
         PartPose.offsetAndRotation(1.75F, -4.0F, 2.0F, -0.05235988F, 0.0F, 0.02617994F)
      );
      PartDefinition local5_5_mac75b5413e4bd0b5 = local4_4_mac75b5413e4bd0b5.addOrReplaceChild(
         "hat3",
         CubeListBuilder.create().texOffs(0, 87).addBox(0.0F, 0.0F, 0.0F, 4.0F, 4.0F, 4.0F),
         PartPose.offsetAndRotation(1.75F, -4.0F, 2.0F, -0.10471976F, 0.0F, 0.05235988F)
      );
      local5_5_mac75b5413e4bd0b5.addOrReplaceChild(
         "hat4",
         CubeListBuilder.create().texOffs(0, 95).addBox(0.0F, 0.0F, 0.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.25F)),
         PartPose.offsetAndRotation(1.75F, -2.0F, 2.0F, (float) (-Math.PI / 15), 0.0F, 0.10471976F)
      );
      PartDefinition local6_6_mac75b5413e4bd0b5 = local2_2_mac75b5413e4bd0b5.getChild("nose");
      local6_6_mac75b5413e4bd0b5.addOrReplaceChild(
         "mole",
         CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 3.0F, -6.75F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.25F)),
         PartPose.offset(0.0F, -2.0F, 0.0F)
      );
      return LayerDefinition.create(local0_0_mac75b5413e4bd0b5, 64, 128);
   }

   @Override
   public void translateToArms(PoseStack arg0_m46be57752a31f44d) {
      this.root.translateAndRotate(arg0_m46be57752a31f44d);
      this.arms.translateAndRotate(arg0_m46be57752a31f44d);
   }

   @Override
   public void hatVisible(boolean arg0_m40f091bd30ade8c8) {
      this.head.visible = arg0_m40f091bd30ade8c8;
      this.hat.visible = arg0_m40f091bd30ade8c8;
      this.hatRim.visible = arg0_m40f091bd30ade8c8;
   }

   public WitchModel(ModelPart arg0_m7549215760f64245) {
      super(arg0_m7549215760f64245);
      this.head = arg0_m7549215760f64245.getChild("head");
      this.hat = this.head.getChild("hat");
      this.hatRim = this.hat.getChild("hat_rim");
      this.nose = this.head.getChild("nose");
      this.rightLeg = arg0_m7549215760f64245.getChild("right_leg");
      this.leftLeg = arg0_m7549215760f64245.getChild("left_leg");
      this.arms = arg0_m7549215760f64245.getChild("arms");
   }

   @Override
   public ModelPart getHead() {
      return this.head;
   }

   public ModelPart getNose() {
      return this.nose;
   }
}
