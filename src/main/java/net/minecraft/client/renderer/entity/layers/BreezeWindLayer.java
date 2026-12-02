package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.BreezeModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.BreezeRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.BreezeRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BreezeWindLayer extends RenderLayer<BreezeRenderState, BreezeModel> {
   private static final ResourceLocation TEXTURE_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/breeze/breeze_wind.png");
   private final BreezeModel model;

   public void render(
      PoseStack arg0_m20370ba38d01e8b3,
      MultiBufferSource arg1_m20370ba38d01e8b3,
      int arg2_m20370ba38d01e8b3,
      BreezeRenderState arg3_m20370ba38d01e8b3,
      float arg4_m20370ba38d01e8b3,
      float arg5_m20370ba38d01e8b3
   ) {
      VertexConsumer local7_1_m20370ba38d01e8b3 = arg1_m20370ba38d01e8b3.getBuffer(
         RenderType.breezeWind(TEXTURE_LOCATION, this.xOffset(arg3_m20370ba38d01e8b3.ageInTicks) % 1.0F, 0.0F)
      );
      this.model.setupAnim(arg3_m20370ba38d01e8b3);
      BreezeRenderer.enable(this.model, this.model.wind())
         .renderToBuffer(arg0_m20370ba38d01e8b3, local7_1_m20370ba38d01e8b3, arg2_m20370ba38d01e8b3, OverlayTexture.NO_OVERLAY);
   }

   public BreezeWindLayer(EntityRendererProvider.Context arg0_m48c47c2efec44682, RenderLayerParent<BreezeRenderState, BreezeModel> arg1_m48c47c2efec44682) {
      super(arg1_m48c47c2efec44682);
      this.model = new BreezeModel(arg0_m48c47c2efec44682.bakeLayer(ModelLayers.BREEZE_WIND));
   }

   private float xOffset(float arg0_m7d3f7b3f0d6599a4) {
      return arg0_m7d3f7b3f0d6599a4 * 0.02F;
   }
}
