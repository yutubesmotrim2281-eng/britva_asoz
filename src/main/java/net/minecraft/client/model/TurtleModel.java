package net.minecraft.client.model;

import java.util.Set;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.TurtleRenderState;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TurtleModel extends QuadrupedModel<TurtleRenderState> {
   private static final String EGG_BELLY = "egg_belly";
   public static final MeshTransformer BABY_TRANSFORMER = new BabyModelTransform(true, 120.0F, 0.0F, 9.0F, 6.0F, 120.0F, Set.of("head"));
   private final ModelPart eggBelly;

   public TurtleModel(ModelPart arg0_ma128878a463eac43) {
      super(arg0_ma128878a463eac43);
      this.eggBelly = arg0_ma128878a463eac43.getChild("egg_belly");
   }

   public void setupAnim(TurtleRenderState arg0_m7873a421db0181a3) {
      super.setupAnim(arg0_m7873a421db0181a3);
      float local2_1_m7873a421db0181a3 = arg0_m7873a421db0181a3.walkAnimationPos;
      float local3_2_m7873a421db0181a3 = arg0_m7873a421db0181a3.walkAnimationSpeed;
      if (arg0_m7873a421db0181a3.isOnLand) {
         float local4_5_m7873a421db0181a3 = arg0_m7873a421db0181a3.isLayingEgg ? 4.0F : 1.0F;
         float local5_8_m7873a421db0181a3 = arg0_m7873a421db0181a3.isLayingEgg ? 2.0F : 1.0F;
         float local6_9_m7873a421db0181a3 = local2_1_m7873a421db0181a3 * 5.0F;
         float local7_10_m7873a421db0181a3 = Mth.cos(local4_5_m7873a421db0181a3 * local6_9_m7873a421db0181a3);
         float local8_11_m7873a421db0181a3 = Mth.cos(local6_9_m7873a421db0181a3);
         this.rightFrontLeg.yRot = -local7_10_m7873a421db0181a3 * 8.0F * local3_2_m7873a421db0181a3 * local5_8_m7873a421db0181a3;
         this.leftFrontLeg.yRot = local7_10_m7873a421db0181a3 * 8.0F * local3_2_m7873a421db0181a3 * local5_8_m7873a421db0181a3;
         this.rightHindLeg.yRot = -local8_11_m7873a421db0181a3 * 3.0F * local3_2_m7873a421db0181a3;
         this.leftHindLeg.yRot = local8_11_m7873a421db0181a3 * 3.0F * local3_2_m7873a421db0181a3;
      } else {
         float local4_14_m7873a421db0181a3 = 0.5F * local3_2_m7873a421db0181a3;
         float local5_15_m7873a421db0181a3 = Mth.cos(local2_1_m7873a421db0181a3 * 0.6662F * 0.6F) * local4_14_m7873a421db0181a3;
         this.rightHindLeg.xRot = local5_15_m7873a421db0181a3;
         this.leftHindLeg.xRot = -local5_15_m7873a421db0181a3;
         this.rightFrontLeg.zRot = -local5_15_m7873a421db0181a3;
         this.leftFrontLeg.zRot = local5_15_m7873a421db0181a3;
      }

      this.eggBelly.visible = arg0_m7873a421db0181a3.hasEgg;
      if (this.eggBelly.visible) {
         this.root.y--;
      }
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_madea566f4ae6c237 = new MeshDefinition();
      PartDefinition local1_1_madea566f4ae6c237 = local0_0_madea566f4ae6c237.getRoot();
      local1_1_madea566f4ae6c237.addOrReplaceChild(
         "head", CubeListBuilder.create().texOffs(3, 0).addBox(-3.0F, -1.0F, -3.0F, 6.0F, 5.0F, 6.0F), PartPose.offset(0.0F, 19.0F, -10.0F)
      );
      local1_1_madea566f4ae6c237.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(7, 37)
            .addBox("shell", -9.5F, 3.0F, -10.0F, 19.0F, 20.0F, 6.0F)
            .texOffs(31, 1)
            .addBox("belly", -5.5F, 3.0F, -13.0F, 11.0F, 18.0F, 3.0F),
         PartPose.offsetAndRotation(0.0F, 11.0F, -10.0F, (float) (Math.PI / 2), 0.0F, 0.0F)
      );
      local1_1_madea566f4ae6c237.addOrReplaceChild(
         "egg_belly",
         CubeListBuilder.create().texOffs(70, 33).addBox(-4.5F, 3.0F, -14.0F, 9.0F, 18.0F, 1.0F),
         PartPose.offsetAndRotation(0.0F, 11.0F, -10.0F, (float) (Math.PI / 2), 0.0F, 0.0F)
      );
      int local2_2_madea566f4ae6c237 = 1;
      local1_1_madea566f4ae6c237.addOrReplaceChild(
         "right_hind_leg", CubeListBuilder.create().texOffs(1, 23).addBox(-2.0F, 0.0F, 0.0F, 4.0F, 1.0F, 10.0F), PartPose.offset(-3.5F, 22.0F, 11.0F)
      );
      local1_1_madea566f4ae6c237.addOrReplaceChild(
         "left_hind_leg", CubeListBuilder.create().texOffs(1, 12).addBox(-2.0F, 0.0F, 0.0F, 4.0F, 1.0F, 10.0F), PartPose.offset(3.5F, 22.0F, 11.0F)
      );
      local1_1_madea566f4ae6c237.addOrReplaceChild(
         "right_front_leg", CubeListBuilder.create().texOffs(27, 30).addBox(-13.0F, 0.0F, -2.0F, 13.0F, 1.0F, 5.0F), PartPose.offset(-5.0F, 21.0F, -4.0F)
      );
      local1_1_madea566f4ae6c237.addOrReplaceChild(
         "left_front_leg", CubeListBuilder.create().texOffs(27, 24).addBox(0.0F, 0.0F, -2.0F, 13.0F, 1.0F, 5.0F), PartPose.offset(5.0F, 21.0F, -4.0F)
      );
      return LayerDefinition.create(local0_0_madea566f4ae6c237, 128, 64);
   }
}
