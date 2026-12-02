package net.minecraft.client.model;

import java.util.Set;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.RabbitRenderState;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RabbitModel extends EntityModel<RabbitRenderState> {
   private static final float REAR_JUMP_ANGLE = 50.0F;
   private static final float FRONT_JUMP_ANGLE = -40.0F;
   private static final float NEW_SCALE = 0.6F;
   private static final MeshTransformer ADULT_TRANSFORMER = MeshTransformer.scaling(0.6F);
   private static final MeshTransformer BABY_TRANSFORMER = new BabyModelTransform(
      true, 22.0F, 2.0F, 2.65F, 2.5F, 36.0F, Set.of("head", "left_ear", "right_ear", "nose")
   );
   private static final String LEFT_HAUNCH = "left_haunch";
   private static final String RIGHT_HAUNCH = "right_haunch";
   private final ModelPart leftHaunch;
   private final ModelPart rightHaunch;
   private final ModelPart leftFrontLeg;
   private final ModelPart rightFrontLeg;
   private final ModelPart head;

   public RabbitModel(ModelPart arg0_m2cbfebcdb9f2ef71) {
      super(arg0_m2cbfebcdb9f2ef71);
      this.leftHaunch = arg0_m2cbfebcdb9f2ef71.getChild("left_haunch");
      this.rightHaunch = arg0_m2cbfebcdb9f2ef71.getChild("right_haunch");
      this.leftFrontLeg = arg0_m2cbfebcdb9f2ef71.getChild("left_front_leg");
      this.rightFrontLeg = arg0_m2cbfebcdb9f2ef71.getChild("right_front_leg");
      this.head = arg0_m2cbfebcdb9f2ef71.getChild("head");
   }

   public static LayerDefinition createBodyLayer(boolean arg0_m9e0dc87129702e5b) {
      MeshDefinition local1_1_m9e0dc87129702e5b = new MeshDefinition();
      PartDefinition local2_2_m9e0dc87129702e5b = local1_1_m9e0dc87129702e5b.getRoot();
      PartDefinition local3_3_m9e0dc87129702e5b = local2_2_m9e0dc87129702e5b.addOrReplaceChild(
         "left_haunch",
         CubeListBuilder.create().texOffs(30, 15).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 4.0F, 5.0F),
         PartPose.offsetAndRotation(3.0F, 17.5F, 3.7F, -0.36651915F, 0.0F, 0.0F)
      );
      PartDefinition local4_4_m9e0dc87129702e5b = local2_2_m9e0dc87129702e5b.addOrReplaceChild(
         "right_haunch",
         CubeListBuilder.create().texOffs(16, 15).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 4.0F, 5.0F),
         PartPose.offsetAndRotation(-3.0F, 17.5F, 3.7F, -0.36651915F, 0.0F, 0.0F)
      );
      local3_3_m9e0dc87129702e5b.addOrReplaceChild(
         "left_hind_foot", CubeListBuilder.create().texOffs(26, 24).addBox(-1.0F, 5.5F, -3.7F, 2.0F, 1.0F, 7.0F), PartPose.rotation(0.36651915F, 0.0F, 0.0F)
      );
      local4_4_m9e0dc87129702e5b.addOrReplaceChild(
         "right_hind_foot", CubeListBuilder.create().texOffs(8, 24).addBox(-1.0F, 5.5F, -3.7F, 2.0F, 1.0F, 7.0F), PartPose.rotation(0.36651915F, 0.0F, 0.0F)
      );
      local2_2_m9e0dc87129702e5b.addOrReplaceChild(
         "body",
         CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -2.0F, -10.0F, 6.0F, 5.0F, 10.0F),
         PartPose.offsetAndRotation(0.0F, 19.0F, 8.0F, (float) (-Math.PI / 9), 0.0F, 0.0F)
      );
      local2_2_m9e0dc87129702e5b.addOrReplaceChild(
         "left_front_leg",
         CubeListBuilder.create().texOffs(8, 15).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F),
         PartPose.offsetAndRotation(3.0F, 17.0F, -1.0F, -0.19198622F, 0.0F, 0.0F)
      );
      local2_2_m9e0dc87129702e5b.addOrReplaceChild(
         "right_front_leg",
         CubeListBuilder.create().texOffs(0, 15).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F),
         PartPose.offsetAndRotation(-3.0F, 17.0F, -1.0F, -0.19198622F, 0.0F, 0.0F)
      );
      PartDefinition local5_5_m9e0dc87129702e5b = local2_2_m9e0dc87129702e5b.addOrReplaceChild(
         "head", CubeListBuilder.create().texOffs(32, 0).addBox(-2.5F, -4.0F, -5.0F, 5.0F, 4.0F, 5.0F), PartPose.offset(0.0F, 16.0F, -1.0F)
      );
      local5_5_m9e0dc87129702e5b.addOrReplaceChild(
         "right_ear",
         CubeListBuilder.create().texOffs(52, 0).addBox(-2.5F, -9.0F, -1.0F, 2.0F, 5.0F, 1.0F),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 12), 0.0F)
      );
      local5_5_m9e0dc87129702e5b.addOrReplaceChild(
         "left_ear",
         CubeListBuilder.create().texOffs(58, 0).addBox(0.5F, -9.0F, -1.0F, 2.0F, 5.0F, 1.0F),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 12), 0.0F)
      );
      local2_2_m9e0dc87129702e5b.addOrReplaceChild(
         "tail",
         CubeListBuilder.create().texOffs(52, 6).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 2.0F),
         PartPose.offsetAndRotation(0.0F, 20.0F, 7.0F, -0.3490659F, 0.0F, 0.0F)
      );
      local5_5_m9e0dc87129702e5b.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(32, 9).addBox(-0.5F, -2.5F, -5.5F, 1.0F, 1.0F, 1.0F), PartPose.ZERO);
      return LayerDefinition.create(local1_1_m9e0dc87129702e5b, 64, 32).apply(arg0_m9e0dc87129702e5b ? BABY_TRANSFORMER : ADULT_TRANSFORMER);
   }

   public void setupAnim(RabbitRenderState arg0_m34dc3a66e16e8d8a) {
      super.setupAnim(arg0_m34dc3a66e16e8d8a);
      this.head.xRot = arg0_m34dc3a66e16e8d8a.xRot * (float) (Math.PI / 180.0);
      this.head.yRot = arg0_m34dc3a66e16e8d8a.yRot * (float) (Math.PI / 180.0);
      float local2_1_m34dc3a66e16e8d8a = Mth.sin(arg0_m34dc3a66e16e8d8a.jumpCompletion * (float) Math.PI);
      this.leftHaunch.xRot += local2_1_m34dc3a66e16e8d8a * 50.0F * (float) (Math.PI / 180.0);
      this.rightHaunch.xRot += local2_1_m34dc3a66e16e8d8a * 50.0F * (float) (Math.PI / 180.0);
      this.leftFrontLeg.xRot += local2_1_m34dc3a66e16e8d8a * -40.0F * (float) (Math.PI / 180.0);
      this.rightFrontLeg.xRot += local2_1_m34dc3a66e16e8d8a * -40.0F * (float) (Math.PI / 180.0);
   }
}
