package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class EyesLayer<S extends EntityRenderState, M extends EntityModel<S>> extends RenderLayer<S, M> {
   public EyesLayer(RenderLayerParent<S, M> arg0_m77a2ca21a360f753) {
      super(arg0_m77a2ca21a360f753);
   }

   public abstract RenderType renderType();

   @Override
   public void render(
      PoseStack arg0_m002843b139d5984c,
      MultiBufferSource arg1_m002843b139d5984c,
      int arg2_m002843b139d5984c,
      S arg3_m002843b139d5984c,
      float arg4_m002843b139d5984c,
      float arg5_m002843b139d5984c
   ) {
      VertexConsumer local7_1_m002843b139d5984c = arg1_m002843b139d5984c.getBuffer(this.renderType());
      this.getParentModel().renderToBuffer(arg0_m002843b139d5984c, local7_1_m002843b139d5984c, arg2_m002843b139d5984c, OverlayTexture.NO_OVERLAY);
   }
}
