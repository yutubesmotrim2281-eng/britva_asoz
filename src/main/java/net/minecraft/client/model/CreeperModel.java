package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CreeperModel extends EntityModel<CreeperRenderState> {
   private final ModelPart head;
   private final ModelPart rightHindLeg;
   private final ModelPart leftHindLeg;
   private final ModelPart rightFrontLeg;
   private final ModelPart leftFrontLeg;
   private static final int Y_OFFSET = 6;

   public void setupAnim(CreeperRenderState arg0_m31805a62718b196d) {
      super.setupAnim(arg0_m31805a62718b196d);
      this.head.yRot = arg0_m31805a62718b196d.yRot * (float) (Math.PI / 180.0);
      this.head.xRot = arg0_m31805a62718b196d.xRot * (float) (Math.PI / 180.0);
      float local2_1_m31805a62718b196d = arg0_m31805a62718b196d.walkAnimationSpeed;
      float local3_2_m31805a62718b196d = arg0_m31805a62718b196d.walkAnimationPos;
      this.rightHindLeg.xRot = Mth.cos(local3_2_m31805a62718b196d * 0.6662F) * 1.4F * local2_1_m31805a62718b196d;
      this.leftHindLeg.xRot = Mth.cos(local3_2_m31805a62718b196d * 0.6662F + (float) Math.PI) * 1.4F * local2_1_m31805a62718b196d;
      this.rightFrontLeg.xRot = Mth.cos(local3_2_m31805a62718b196d * 0.6662F + (float) Math.PI) * 1.4F * local2_1_m31805a62718b196d;
      this.leftFrontLeg.xRot = Mth.cos(local3_2_m31805a62718b196d * 0.6662F) * 1.4F * local2_1_m31805a62718b196d;
   }

   public static LayerDefinition createBodyLayer(CubeDeformation arg0_m1c569ff29d1edea5) {
      MeshDefinition local1_1_m1c569ff29d1edea5 = new MeshDefinition();
      PartDefinition local2_2_m1c569ff29d1edea5 = local1_1_m1c569ff29d1edea5.getRoot();
      local2_2_m1c569ff29d1edea5.addOrReplaceChild(
         "head",
         CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, arg0_m1c569ff29d1edea5),
         PartPose.offset(0.0F, 6.0F, 0.0F)
      );
      local2_2_m1c569ff29d1edea5.addOrReplaceChild(
         "body",
         CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, arg0_m1c569ff29d1edea5),
         PartPose.offset(0.0F, 6.0F, 0.0F)
      );
      CubeListBuilder local3_3_m1c569ff29d1edea5 = CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F, arg0_m1c569ff29d1edea5);
      local2_2_m1c569ff29d1edea5.addOrReplaceChild("right_hind_leg", local3_3_m1c569ff29d1edea5, PartPose.offset(-2.0F, 18.0F, 4.0F));
      local2_2_m1c569ff29d1edea5.addOrReplaceChild("left_hind_leg", local3_3_m1c569ff29d1edea5, PartPose.offset(2.0F, 18.0F, 4.0F));
      local2_2_m1c569ff29d1edea5.addOrReplaceChild("right_front_leg", local3_3_m1c569ff29d1edea5, PartPose.offset(-2.0F, 18.0F, -4.0F));
      local2_2_m1c569ff29d1edea5.addOrReplaceChild("left_front_leg", local3_3_m1c569ff29d1edea5, PartPose.offset(2.0F, 18.0F, -4.0F));
      return LayerDefinition.create(local1_1_m1c569ff29d1edea5, 64, 32);
   }

   public CreeperModel(ModelPart arg0_m82870be7fac47a7d) {
      super(arg0_m82870be7fac47a7d);
      this.head = arg0_m82870be7fac47a7d.getChild("head");
      this.leftHindLeg = arg0_m82870be7fac47a7d.getChild("right_hind_leg");
      this.rightHindLeg = arg0_m82870be7fac47a7d.getChild("left_hind_leg");
      this.leftFrontLeg = arg0_m82870be7fac47a7d.getChild("right_front_leg");
      this.rightFrontLeg = arg0_m82870be7fac47a7d.getChild("left_front_leg");
   }
}
