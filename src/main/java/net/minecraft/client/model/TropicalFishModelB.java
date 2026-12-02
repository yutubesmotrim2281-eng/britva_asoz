package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.TropicalFishRenderState;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TropicalFishModelB extends EntityModel<TropicalFishRenderState> {
   private final ModelPart tail;

   public TropicalFishModelB(ModelPart arg0_m889f3f11f61d6dc3) {
      super(arg0_m889f3f11f61d6dc3);
      this.tail = arg0_m889f3f11f61d6dc3.getChild("tail");
   }

   public void setupAnim(TropicalFishRenderState arg0_m52ab9526379a97ae) {
      super.setupAnim(arg0_m52ab9526379a97ae);
      float local2_3_m52ab9526379a97ae = arg0_m52ab9526379a97ae.isInWater ? 1.0F : 1.5F;
      this.tail.yRot = -local2_3_m52ab9526379a97ae * 0.45F * Mth.sin(0.6F * arg0_m52ab9526379a97ae.ageInTicks);
   }

   public static LayerDefinition createBodyLayer(CubeDeformation arg0_mb681bc95068f8ee4) {
      MeshDefinition local1_1_mb681bc95068f8ee4 = new MeshDefinition();
      PartDefinition local2_2_mb681bc95068f8ee4 = local1_1_mb681bc95068f8ee4.getRoot();
      int local3_3_mb681bc95068f8ee4 = 19;
      local2_2_mb681bc95068f8ee4.addOrReplaceChild(
         "body",
         CubeListBuilder.create().texOffs(0, 20).addBox(-1.0F, -3.0F, -3.0F, 2.0F, 6.0F, 6.0F, arg0_mb681bc95068f8ee4),
         PartPose.offset(0.0F, 19.0F, 0.0F)
      );
      local2_2_mb681bc95068f8ee4.addOrReplaceChild(
         "tail",
         CubeListBuilder.create().texOffs(21, 16).addBox(0.0F, -3.0F, 0.0F, 0.0F, 6.0F, 5.0F, arg0_mb681bc95068f8ee4),
         PartPose.offset(0.0F, 19.0F, 3.0F)
      );
      local2_2_mb681bc95068f8ee4.addOrReplaceChild(
         "right_fin",
         CubeListBuilder.create().texOffs(2, 16).addBox(-2.0F, 0.0F, 0.0F, 2.0F, 2.0F, 0.0F, arg0_mb681bc95068f8ee4),
         PartPose.offsetAndRotation(-1.0F, 20.0F, 0.0F, 0.0F, (float) (Math.PI / 4), 0.0F)
      );
      local2_2_mb681bc95068f8ee4.addOrReplaceChild(
         "left_fin",
         CubeListBuilder.create().texOffs(2, 12).addBox(0.0F, 0.0F, 0.0F, 2.0F, 2.0F, 0.0F, arg0_mb681bc95068f8ee4),
         PartPose.offsetAndRotation(1.0F, 20.0F, 0.0F, 0.0F, (float) (-Math.PI / 4), 0.0F)
      );
      local2_2_mb681bc95068f8ee4.addOrReplaceChild(
         "top_fin",
         CubeListBuilder.create().texOffs(20, 11).addBox(0.0F, -4.0F, 0.0F, 0.0F, 4.0F, 6.0F, arg0_mb681bc95068f8ee4),
         PartPose.offset(0.0F, 16.0F, -3.0F)
      );
      local2_2_mb681bc95068f8ee4.addOrReplaceChild(
         "bottom_fin",
         CubeListBuilder.create().texOffs(20, 21).addBox(0.0F, 0.0F, 0.0F, 0.0F, 4.0F, 6.0F, arg0_mb681bc95068f8ee4),
         PartPose.offset(0.0F, 22.0F, -3.0F)
      );
      return LayerDefinition.create(local1_1_mb681bc95068f8ee4, 32, 32);
   }
}
