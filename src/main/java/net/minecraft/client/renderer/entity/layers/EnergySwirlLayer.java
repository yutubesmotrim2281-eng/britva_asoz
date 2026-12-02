package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class EnergySwirlLayer<S extends EntityRenderState, M extends EntityModel<S>> extends RenderLayer<S, M> {
   @Override
   public void render(
      PoseStack arg0_md7fbc1e3c4b7073f,
      MultiBufferSource arg1_md7fbc1e3c4b7073f,
      int arg2_md7fbc1e3c4b7073f,
      S arg3_md7fbc1e3c4b7073f,
      float arg4_md7fbc1e3c4b7073f,
      float arg5_md7fbc1e3c4b7073f
   ) {
      if (this.isPowered(arg3_md7fbc1e3c4b7073f)) {
         float local7_1_md7fbc1e3c4b7073f = arg3_md7fbc1e3c4b7073f.ageInTicks;
         M local8_2_md7fbc1e3c4b7073f = this.model();
         VertexConsumer local9_3_md7fbc1e3c4b7073f = arg1_md7fbc1e3c4b7073f.getBuffer(
            RenderType.energySwirl(this.getTextureLocation(), this.xOffset(local7_1_md7fbc1e3c4b7073f) % 1.0F, local7_1_md7fbc1e3c4b7073f * 0.01F % 1.0F)
         );
         local8_2_md7fbc1e3c4b7073f.setupAnim(arg3_md7fbc1e3c4b7073f);
         local8_2_md7fbc1e3c4b7073f.renderToBuffer(
            arg0_md7fbc1e3c4b7073f, local9_3_md7fbc1e3c4b7073f, arg2_md7fbc1e3c4b7073f, OverlayTexture.NO_OVERLAY, -8355712
         );
      }
   }

   protected abstract M model();

   protected abstract float xOffset(float var1);

   public EnergySwirlLayer(RenderLayerParent<S, M> arg0_m8b64b61b038850f6) {
      super(arg0_m8b64b61b038850f6);
   }

   protected abstract boolean isPowered(S var1);

   protected abstract ResourceLocation getTextureLocation();
}
