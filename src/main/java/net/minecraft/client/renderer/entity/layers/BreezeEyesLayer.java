package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.BreezeModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.BreezeRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.BreezeRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BreezeEyesLayer extends RenderLayer<BreezeRenderState, BreezeModel> {
   private static final RenderType BREEZE_EYES = RenderType.breezeEyes(ResourceLocation.withDefaultNamespace("textures/entity/breeze/breeze_eyes.png"));

   public void render(
      PoseStack arg0_mc1564f055ba44f26,
      MultiBufferSource arg1_mc1564f055ba44f26,
      int arg2_mc1564f055ba44f26,
      BreezeRenderState arg3_mc1564f055ba44f26,
      float arg4_mc1564f055ba44f26,
      float arg5_mc1564f055ba44f26
   ) {
      VertexConsumer local7_1_mc1564f055ba44f26 = arg1_mc1564f055ba44f26.getBuffer(BREEZE_EYES);
      BreezeModel local8_2_mc1564f055ba44f26 = this.getParentModel();
      BreezeRenderer.enable(local8_2_mc1564f055ba44f26, local8_2_mc1564f055ba44f26.head(), local8_2_mc1564f055ba44f26.eyes())
         .renderToBuffer(arg0_mc1564f055ba44f26, local7_1_mc1564f055ba44f26, arg2_mc1564f055ba44f26, OverlayTexture.NO_OVERLAY);
   }

   public BreezeEyesLayer(RenderLayerParent<BreezeRenderState, BreezeModel> arg0_ma6a5cd8f981d5b6d) {
      super(arg0_ma6a5cd8f981d5b6d);
   }
}
