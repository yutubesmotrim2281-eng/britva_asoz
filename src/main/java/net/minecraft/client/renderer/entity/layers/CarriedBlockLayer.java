package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EndermanModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.EndermanRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class CarriedBlockLayer extends RenderLayer<EndermanRenderState, EndermanModel<EndermanRenderState>> {
   private final BlockRenderDispatcher blockRenderer;

   public void render(
      PoseStack arg0_m9e9e11393eec081e,
      MultiBufferSource arg1_m9e9e11393eec081e,
      int arg2_m9e9e11393eec081e,
      EndermanRenderState arg3_m9e9e11393eec081e,
      float arg4_m9e9e11393eec081e,
      float arg5_m9e9e11393eec081e
   ) {
      BlockState local7_1_m9e9e11393eec081e = arg3_m9e9e11393eec081e.carriedBlock;
      if (local7_1_m9e9e11393eec081e != null) {
         arg0_m9e9e11393eec081e.pushPose();
         arg0_m9e9e11393eec081e.translate(0.0F, 0.6875F, -0.75F);
         arg0_m9e9e11393eec081e.mulPose(com.mojang.math.Axis.XP.rotationDegrees(20.0F));
         arg0_m9e9e11393eec081e.mulPose(com.mojang.math.Axis.YP.rotationDegrees(45.0F));
         arg0_m9e9e11393eec081e.translate(0.25F, 0.1875F, 0.25F);
         float local8_2_m9e9e11393eec081e = 0.5F;
         arg0_m9e9e11393eec081e.scale(-0.5F, -0.5F, 0.5F);
         arg0_m9e9e11393eec081e.mulPose(com.mojang.math.Axis.YP.rotationDegrees(90.0F));
         this.blockRenderer
            .renderSingleBlock(local7_1_m9e9e11393eec081e, arg0_m9e9e11393eec081e, arg1_m9e9e11393eec081e, arg2_m9e9e11393eec081e, OverlayTexture.NO_OVERLAY);
         arg0_m9e9e11393eec081e.popPose();
      }
   }

   public CarriedBlockLayer(
      RenderLayerParent<EndermanRenderState, EndermanModel<EndermanRenderState>> arg0_m2e0278c8e47ff932, BlockRenderDispatcher arg1_m2e0278c8e47ff932
   ) {
      super(arg0_m2e0278c8e47ff932);
      this.blockRenderer = arg1_m2e0278c8e47ff932;
   }
}
