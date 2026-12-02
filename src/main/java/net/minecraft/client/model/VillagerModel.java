package net.minecraft.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.VillagerRenderState;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class VillagerModel extends EntityModel<VillagerRenderState> implements HeadedModel, VillagerLikeModel {
   public static final MeshTransformer BABY_TRANSFORMER = MeshTransformer.scaling(0.5F);
   private final ModelPart head;
   private final ModelPart hat;
   private final ModelPart hatRim;
   private final ModelPart rightLeg;
   private final ModelPart leftLeg;
   private final ModelPart arms;

   public void setupAnim(VillagerRenderState arg0_m645884ef7b8f075c) {
      super.setupAnim(arg0_m645884ef7b8f075c);
      this.head.yRot = arg0_m645884ef7b8f075c.yRot * (float) (Math.PI / 180.0);
      this.head.xRot = arg0_m645884ef7b8f075c.xRot * (float) (Math.PI / 180.0);
      if (arg0_m645884ef7b8f075c.isUnhappy) {
         this.head.zRot = 0.3F * Mth.sin(0.45F * arg0_m645884ef7b8f075c.ageInTicks);
         this.head.xRot = 0.4F;
      } else {
         this.head.zRot = 0.0F;
      }

      this.rightLeg.xRot = Mth.cos(arg0_m645884ef7b8f075c.walkAnimationPos * 0.6662F) * 1.4F * arg0_m645884ef7b8f075c.walkAnimationSpeed * 0.5F;
      this.leftLeg.xRot = Mth.cos(arg0_m645884ef7b8f075c.walkAnimationPos * 0.6662F + (float) Math.PI)
         * 1.4F
         * arg0_m645884ef7b8f075c.walkAnimationSpeed
         * 0.5F;
      this.rightLeg.yRot = 0.0F;
      this.leftLeg.yRot = 0.0F;
   }

   public static MeshDefinition createBodyModel() {
      MeshDefinition local0_0_m59384061dcd88ec8 = new MeshDefinition();
      PartDefinition local1_1_m59384061dcd88ec8 = local0_0_m59384061dcd88ec8.getRoot();
      float local2_2_m59384061dcd88ec8 = 0.5F;
      PartDefinition local3_3_m59384061dcd88ec8 = local1_1_m59384061dcd88ec8.addOrReplaceChild(
         "head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F), PartPose.ZERO
      );
      PartDefinition local4_4_m59384061dcd88ec8 = local3_3_m59384061dcd88ec8.addOrReplaceChild(
         "hat", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F, new CubeDeformation(0.51F)), PartPose.ZERO
      );
      local4_4_m59384061dcd88ec8.addOrReplaceChild(
         "hat_rim",
         CubeListBuilder.create().texOffs(30, 47).addBox(-8.0F, -8.0F, -6.0F, 16.0F, 16.0F, 1.0F),
         PartPose.rotation((float) (-Math.PI / 2), 0.0F, 0.0F)
      );
      local3_3_m59384061dcd88ec8.addOrReplaceChild(
         "nose", CubeListBuilder.create().texOffs(24, 0).addBox(-1.0F, -1.0F, -6.0F, 2.0F, 4.0F, 2.0F), PartPose.offset(0.0F, -2.0F, 0.0F)
      );
      PartDefinition local5_5_m59384061dcd88ec8 = local1_1_m59384061dcd88ec8.addOrReplaceChild(
         "body", CubeListBuilder.create().texOffs(16, 20).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 12.0F, 6.0F), PartPose.ZERO
      );
      local5_5_m59384061dcd88ec8.addOrReplaceChild(
         "jacket", CubeListBuilder.create().texOffs(0, 38).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 20.0F, 6.0F, new CubeDeformation(0.5F)), PartPose.ZERO
      );
      local1_1_m59384061dcd88ec8.addOrReplaceChild(
         "arms",
         CubeListBuilder.create()
            .texOffs(44, 22)
            .addBox(-8.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F)
            .texOffs(44, 22)
            .addBox(4.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F, true)
            .texOffs(40, 38)
            .addBox(-4.0F, 2.0F, -2.0F, 8.0F, 4.0F, 4.0F),
         PartPose.offsetAndRotation(0.0F, 3.0F, -1.0F, -0.75F, 0.0F, 0.0F)
      );
      local1_1_m59384061dcd88ec8.addOrReplaceChild(
         "right_leg", CubeListBuilder.create().texOffs(0, 22).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(-2.0F, 12.0F, 0.0F)
      );
      local1_1_m59384061dcd88ec8.addOrReplaceChild(
         "left_leg", CubeListBuilder.create().texOffs(0, 22).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(2.0F, 12.0F, 0.0F)
      );
      return local0_0_m59384061dcd88ec8;
   }

   @Override
   public ModelPart getHead() {
      return this.head;
   }

   public VillagerModel(ModelPart arg0_mbf0157fbfbb24206) {
      super(arg0_mbf0157fbfbb24206);
      this.head = arg0_mbf0157fbfbb24206.getChild("head");
      this.hat = this.head.getChild("hat");
      this.hatRim = this.hat.getChild("hat_rim");
      this.rightLeg = arg0_mbf0157fbfbb24206.getChild("right_leg");
      this.leftLeg = arg0_mbf0157fbfbb24206.getChild("left_leg");
      this.arms = arg0_mbf0157fbfbb24206.getChild("arms");
   }

   @Override
   public void translateToArms(PoseStack arg0_md48b091a6ddba3cf) {
      this.root.translateAndRotate(arg0_md48b091a6ddba3cf);
      this.arms.translateAndRotate(arg0_md48b091a6ddba3cf);
   }

   @Override
   public void hatVisible(boolean arg0_medba9343c5056a0c) {
      this.head.visible = arg0_medba9343c5056a0c;
      this.hat.visible = arg0_medba9343c5056a0c;
      this.hatRim.visible = arg0_medba9343c5056a0c;
   }
}
