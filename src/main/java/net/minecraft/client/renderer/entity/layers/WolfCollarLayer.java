package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.WolfModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.WolfRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class WolfCollarLayer extends RenderLayer<WolfRenderState, WolfModel> {
   private static final ResourceLocation WOLF_COLLAR_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/wolf/wolf_collar.png");

   public WolfCollarLayer(RenderLayerParent<WolfRenderState, WolfModel> arg0_m34ba28934bd14cc9) {
      super(arg0_m34ba28934bd14cc9);
   }

   public void render(
      PoseStack arg0_m16f4ca9e223fc660,
      MultiBufferSource arg1_m16f4ca9e223fc660,
      int arg2_m16f4ca9e223fc660,
      WolfRenderState arg3_m16f4ca9e223fc660,
      float arg4_m16f4ca9e223fc660,
      float arg5_m16f4ca9e223fc660
   ) {
      DyeColor local7_1_m16f4ca9e223fc660 = arg3_m16f4ca9e223fc660.collarColor;
      if (local7_1_m16f4ca9e223fc660 != null && !arg3_m16f4ca9e223fc660.isInvisible) {
         int local8_2_m16f4ca9e223fc660 = local7_1_m16f4ca9e223fc660.getTextureDiffuseColor();
         VertexConsumer local9_3_m16f4ca9e223fc660 = arg1_m16f4ca9e223fc660.getBuffer(RenderType.entityCutoutNoCull(WOLF_COLLAR_LOCATION));
         this.getParentModel()
            .renderToBuffer(arg0_m16f4ca9e223fc660, local9_3_m16f4ca9e223fc660, arg2_m16f4ca9e223fc660, OverlayTexture.NO_OVERLAY, local8_2_m16f4ca9e223fc660);
      }
   }
}
