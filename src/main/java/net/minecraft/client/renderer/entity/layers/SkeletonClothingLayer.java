package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.SkeletonModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SkeletonClothingLayer<S extends SkeletonRenderState, M extends EntityModel<S>> extends RenderLayer<S, M> {
   private final SkeletonModel<S> layerModel;
   private final ResourceLocation clothesLocation;

   public void render(
      PoseStack arg0_mbb00202dd4a8107b,
      MultiBufferSource arg1_mbb00202dd4a8107b,
      int arg2_mbb00202dd4a8107b,
      S arg3_mbb00202dd4a8107b,
      float arg4_mbb00202dd4a8107b,
      float arg5_mbb00202dd4a8107b
   ) {
      coloredCutoutModelCopyLayerRender(
         this.layerModel, this.clothesLocation, arg0_mbb00202dd4a8107b, arg1_mbb00202dd4a8107b, arg2_mbb00202dd4a8107b, arg3_mbb00202dd4a8107b, -1
      );
   }

   public SkeletonClothingLayer(
      RenderLayerParent<S, M> arg0_m922323debd9ded1b,
      EntityModelSet arg1_m922323debd9ded1b,
      ModelLayerLocation arg2_m922323debd9ded1b,
      ResourceLocation arg3_m922323debd9ded1b
   ) {
      super(arg0_m922323debd9ded1b);
      this.clothesLocation = arg3_m922323debd9ded1b;
      this.layerModel = new SkeletonModel<>(arg1_m922323debd9ded1b.bakeLayer(arg2_m922323debd9ded1b));
   }
}
