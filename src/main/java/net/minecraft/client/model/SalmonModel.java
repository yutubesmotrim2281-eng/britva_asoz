package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.SalmonRenderState;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SalmonModel extends EntityModel<SalmonRenderState> {
   public static final MeshTransformer SMALL_TRANSFORMER = MeshTransformer.scaling(0.5F);
   public static final MeshTransformer LARGE_TRANSFORMER = MeshTransformer.scaling(1.5F);
   private static final String BODY_FRONT = "body_front";
   private static final String BODY_BACK = "body_back";
   private static final float Z_OFFSET = -7.2F;
   private final ModelPart bodyBack;

   public SalmonModel(ModelPart arg0_mbc3a58b3e6cbcf54) {
      super(arg0_mbc3a58b3e6cbcf54);
      this.bodyBack = arg0_mbc3a58b3e6cbcf54.getChild("body_back");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_m69e4a4606de5b048 = new MeshDefinition();
      PartDefinition local1_1_m69e4a4606de5b048 = local0_0_m69e4a4606de5b048.getRoot();
      int local2_2_m69e4a4606de5b048 = 20;
      PartDefinition local3_3_m69e4a4606de5b048 = local1_1_m69e4a4606de5b048.addOrReplaceChild(
         "body_front", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -2.5F, 0.0F, 3.0F, 5.0F, 8.0F), PartPose.offset(0.0F, 20.0F, -7.2F)
      );
      PartDefinition local4_4_m69e4a4606de5b048 = local1_1_m69e4a4606de5b048.addOrReplaceChild(
         "body_back", CubeListBuilder.create().texOffs(0, 13).addBox(-1.5F, -2.5F, 0.0F, 3.0F, 5.0F, 8.0F), PartPose.offset(0.0F, 20.0F, 0.8000002F)
      );
      local1_1_m69e4a4606de5b048.addOrReplaceChild(
         "head", CubeListBuilder.create().texOffs(22, 0).addBox(-1.0F, -2.0F, -3.0F, 2.0F, 4.0F, 3.0F), PartPose.offset(0.0F, 20.0F, -7.2F)
      );
      local4_4_m69e4a4606de5b048.addOrReplaceChild(
         "back_fin", CubeListBuilder.create().texOffs(20, 10).addBox(0.0F, -2.5F, 0.0F, 0.0F, 5.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 8.0F)
      );
      local3_3_m69e4a4606de5b048.addOrReplaceChild(
         "top_front_fin", CubeListBuilder.create().texOffs(2, 1).addBox(0.0F, 0.0F, 0.0F, 0.0F, 2.0F, 3.0F), PartPose.offset(0.0F, -4.5F, 5.0F)
      );
      local4_4_m69e4a4606de5b048.addOrReplaceChild(
         "top_back_fin", CubeListBuilder.create().texOffs(0, 2).addBox(0.0F, 0.0F, 0.0F, 0.0F, 2.0F, 4.0F), PartPose.offset(0.0F, -4.5F, -1.0F)
      );
      local1_1_m69e4a4606de5b048.addOrReplaceChild(
         "right_fin",
         CubeListBuilder.create().texOffs(-4, 0).addBox(-2.0F, 0.0F, 0.0F, 2.0F, 0.0F, 2.0F),
         PartPose.offsetAndRotation(-1.5F, 21.5F, -7.2F, 0.0F, 0.0F, (float) (-Math.PI / 4))
      );
      local1_1_m69e4a4606de5b048.addOrReplaceChild(
         "left_fin",
         CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, 0.0F, 2.0F, 0.0F, 2.0F),
         PartPose.offsetAndRotation(1.5F, 21.5F, -7.2F, 0.0F, 0.0F, (float) (Math.PI / 4))
      );
      return LayerDefinition.create(local0_0_m69e4a4606de5b048, 32, 32);
   }

   public void setupAnim(SalmonRenderState arg0_m57da24de7db196cb) {
      super.setupAnim(arg0_m57da24de7db196cb);
      float local2_1_m57da24de7db196cb = 1.0F;
      float local3_2_m57da24de7db196cb = 1.0F;
      if (!arg0_m57da24de7db196cb.isInWater) {
         local2_1_m57da24de7db196cb = 1.3F;
         local3_2_m57da24de7db196cb = 1.7F;
      }

      this.bodyBack.yRot = -local2_1_m57da24de7db196cb * 0.25F * Mth.sin(local3_2_m57da24de7db196cb * 0.6F * arg0_m57da24de7db196cb.ageInTicks);
   }
}
