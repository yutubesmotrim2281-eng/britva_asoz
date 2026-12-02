package net.minecraft.client.model;

import net.minecraft.client.animation.definitions.BatAnimation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.state.BatRenderState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BatModel extends EntityModel<BatRenderState> {
   private final ModelPart head;
   private final ModelPart body;
   private final ModelPart rightWing;
   private final ModelPart leftWing;
   private final ModelPart rightWingTip;
   private final ModelPart leftWingTip;
   private final ModelPart feet;

   public BatModel(ModelPart arg0_m39db117ef8f7ede2) {
      super(arg0_m39db117ef8f7ede2, RenderType::entityCutout);
      this.body = arg0_m39db117ef8f7ede2.getChild("body");
      this.head = arg0_m39db117ef8f7ede2.getChild("head");
      this.rightWing = this.body.getChild("right_wing");
      this.rightWingTip = this.rightWing.getChild("right_wing_tip");
      this.leftWing = this.body.getChild("left_wing");
      this.leftWingTip = this.leftWing.getChild("left_wing_tip");
      this.feet = this.body.getChild("feet");
   }

   public void setupAnim(BatRenderState arg0_m340fc949fd26d27f) {
      super.setupAnim(arg0_m340fc949fd26d27f);
      if (arg0_m340fc949fd26d27f.isResting) {
         this.applyHeadRotation(arg0_m340fc949fd26d27f.yRot);
      }

      this.animate(arg0_m340fc949fd26d27f.flyAnimationState, BatAnimation.BAT_FLYING, arg0_m340fc949fd26d27f.ageInTicks, 1.0F);
      this.animate(arg0_m340fc949fd26d27f.restAnimationState, BatAnimation.BAT_RESTING, arg0_m340fc949fd26d27f.ageInTicks, 1.0F);
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_m175f03c562763ddb = new MeshDefinition();
      PartDefinition local1_1_m175f03c562763ddb = local0_0_m175f03c562763ddb.getRoot();
      PartDefinition local2_2_m175f03c562763ddb = local1_1_m175f03c562763ddb.addOrReplaceChild(
         "body", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, 0.0F, -1.0F, 3.0F, 5.0F, 2.0F), PartPose.offset(0.0F, 17.0F, 0.0F)
      );
      PartDefinition local3_3_m175f03c562763ddb = local1_1_m175f03c562763ddb.addOrReplaceChild(
         "head", CubeListBuilder.create().texOffs(0, 7).addBox(-2.0F, -3.0F, -1.0F, 4.0F, 3.0F, 2.0F), PartPose.offset(0.0F, 17.0F, 0.0F)
      );
      local3_3_m175f03c562763ddb.addOrReplaceChild(
         "right_ear", CubeListBuilder.create().texOffs(1, 15).addBox(-2.5F, -4.0F, 0.0F, 3.0F, 5.0F, 0.0F), PartPose.offset(-1.5F, -2.0F, 0.0F)
      );
      local3_3_m175f03c562763ddb.addOrReplaceChild(
         "left_ear", CubeListBuilder.create().texOffs(8, 15).addBox(-0.1F, -3.0F, 0.0F, 3.0F, 5.0F, 0.0F), PartPose.offset(1.1F, -3.0F, 0.0F)
      );
      PartDefinition local4_4_m175f03c562763ddb = local2_2_m175f03c562763ddb.addOrReplaceChild(
         "right_wing", CubeListBuilder.create().texOffs(12, 0).addBox(-2.0F, -2.0F, 0.0F, 2.0F, 7.0F, 0.0F), PartPose.offset(-1.5F, 0.0F, 0.0F)
      );
      local4_4_m175f03c562763ddb.addOrReplaceChild(
         "right_wing_tip", CubeListBuilder.create().texOffs(16, 0).addBox(-6.0F, -2.0F, 0.0F, 6.0F, 8.0F, 0.0F), PartPose.offset(-2.0F, 0.0F, 0.0F)
      );
      PartDefinition local5_5_m175f03c562763ddb = local2_2_m175f03c562763ddb.addOrReplaceChild(
         "left_wing", CubeListBuilder.create().texOffs(12, 7).addBox(0.0F, -2.0F, 0.0F, 2.0F, 7.0F, 0.0F), PartPose.offset(1.5F, 0.0F, 0.0F)
      );
      local5_5_m175f03c562763ddb.addOrReplaceChild(
         "left_wing_tip", CubeListBuilder.create().texOffs(16, 8).addBox(0.0F, -2.0F, 0.0F, 6.0F, 8.0F, 0.0F), PartPose.offset(2.0F, 0.0F, 0.0F)
      );
      local2_2_m175f03c562763ddb.addOrReplaceChild(
         "feet", CubeListBuilder.create().texOffs(16, 16).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 2.0F, 0.0F), PartPose.offset(0.0F, 5.0F, 0.0F)
      );
      return LayerDefinition.create(local0_0_m175f03c562763ddb, 32, 32);
   }

   private void applyHeadRotation(float arg0_m7bea5876a3b49992) {
      this.head.yRot = arg0_m7bea5876a3b49992 * (float) (Math.PI / 180.0);
   }
}
