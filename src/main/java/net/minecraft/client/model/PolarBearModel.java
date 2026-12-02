package net.minecraft.client.model;

import java.util.Set;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.PolarBearRenderState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class PolarBearModel extends QuadrupedModel<PolarBearRenderState> {
   private static final float BABY_HEAD_SCALE = 2.25F;
   public static final MeshTransformer BABY_TRANSFORMER = new BabyModelTransform(true, 16.0F, 4.0F, 2.25F, 2.0F, 24.0F, Set.of("head"));

   public PolarBearModel(ModelPart arg0_m29a218e7a89ad217) {
      super(arg0_m29a218e7a89ad217);
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_m6640506481970b2b = new MeshDefinition();
      PartDefinition local1_1_m6640506481970b2b = local0_0_m6640506481970b2b.getRoot();
      local1_1_m6640506481970b2b.addOrReplaceChild(
         "head",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-3.5F, -3.0F, -3.0F, 7.0F, 7.0F, 7.0F)
            .texOffs(0, 44)
            .addBox("mouth", -2.5F, 1.0F, -6.0F, 5.0F, 3.0F, 3.0F)
            .texOffs(26, 0)
            .addBox("right_ear", -4.5F, -4.0F, -1.0F, 2.0F, 2.0F, 1.0F)
            .texOffs(26, 0)
            .mirror()
            .addBox("left_ear", 2.5F, -4.0F, -1.0F, 2.0F, 2.0F, 1.0F),
         PartPose.offset(0.0F, 10.0F, -16.0F)
      );
      local1_1_m6640506481970b2b.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(0, 19)
            .addBox(-5.0F, -13.0F, -7.0F, 14.0F, 14.0F, 11.0F)
            .texOffs(39, 0)
            .addBox(-4.0F, -25.0F, -7.0F, 12.0F, 12.0F, 10.0F),
         PartPose.offsetAndRotation(-2.0F, 9.0F, 12.0F, (float) (Math.PI / 2), 0.0F, 0.0F)
      );
      int local2_2_m6640506481970b2b = 10;
      CubeListBuilder local3_3_m6640506481970b2b = CubeListBuilder.create().texOffs(50, 22).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 8.0F);
      local1_1_m6640506481970b2b.addOrReplaceChild("right_hind_leg", local3_3_m6640506481970b2b, PartPose.offset(-4.5F, 14.0F, 6.0F));
      local1_1_m6640506481970b2b.addOrReplaceChild("left_hind_leg", local3_3_m6640506481970b2b, PartPose.offset(4.5F, 14.0F, 6.0F));
      CubeListBuilder local4_4_m6640506481970b2b = CubeListBuilder.create().texOffs(50, 40).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 6.0F);
      local1_1_m6640506481970b2b.addOrReplaceChild("right_front_leg", local4_4_m6640506481970b2b, PartPose.offset(-3.5F, 14.0F, -8.0F));
      local1_1_m6640506481970b2b.addOrReplaceChild("left_front_leg", local4_4_m6640506481970b2b, PartPose.offset(3.5F, 14.0F, -8.0F));
      return LayerDefinition.create(local0_0_m6640506481970b2b, 128, 64).apply(MeshTransformer.scaling(1.2F));
   }

   public void setupAnim(PolarBearRenderState arg0_m0b75d9d79500a296) {
      super.setupAnim(arg0_m0b75d9d79500a296);
      float local2_1_m0b75d9d79500a296 = arg0_m0b75d9d79500a296.standScale * arg0_m0b75d9d79500a296.standScale;
      float local3_2_m0b75d9d79500a296 = arg0_m0b75d9d79500a296.ageScale;
      float local4_5_m0b75d9d79500a296 = arg0_m0b75d9d79500a296.isBaby ? 0.44444445F : 1.0F;
      this.body.xRot -= local2_1_m0b75d9d79500a296 * (float) Math.PI * 0.35F;
      this.body.y += local2_1_m0b75d9d79500a296 * local3_2_m0b75d9d79500a296 * 2.0F;
      this.rightFrontLeg.y -= local2_1_m0b75d9d79500a296 * local3_2_m0b75d9d79500a296 * 20.0F;
      this.rightFrontLeg.z += local2_1_m0b75d9d79500a296 * local3_2_m0b75d9d79500a296 * 4.0F;
      this.rightFrontLeg.xRot -= local2_1_m0b75d9d79500a296 * (float) Math.PI * 0.45F;
      this.leftFrontLeg.y = this.rightFrontLeg.y;
      this.leftFrontLeg.z = this.rightFrontLeg.z;
      this.leftFrontLeg.xRot -= local2_1_m0b75d9d79500a296 * (float) Math.PI * 0.45F;
      this.head.y -= local2_1_m0b75d9d79500a296 * local4_5_m0b75d9d79500a296 * 24.0F;
      this.head.z += local2_1_m0b75d9d79500a296 * local4_5_m0b75d9d79500a296 * 13.0F;
      this.head.xRot += local2_1_m0b75d9d79500a296 * (float) Math.PI * 0.15F;
   }
}
