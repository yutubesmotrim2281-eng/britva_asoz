package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.state.MinecartTntRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.MinecartTNT;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TntMinecartRenderer extends AbstractMinecartRenderer<MinecartTNT, MinecartTntRenderState> {
   private final BlockRenderDispatcher blockRenderer;

   public static void renderWhiteSolidBlock(
      BlockRenderDispatcher arg0_m55dda6e07c5123f9,
      BlockState arg1_m55dda6e07c5123f9,
      PoseStack arg2_m55dda6e07c5123f9,
      MultiBufferSource arg3_m55dda6e07c5123f9,
      int arg4_m55dda6e07c5123f9,
      boolean arg5_m55dda6e07c5123f9
   ) {
      int local6_1_m55dda6e07c5123f9;
      if (arg5_m55dda6e07c5123f9) {
         local6_1_m55dda6e07c5123f9 = OverlayTexture.pack(OverlayTexture.u(1.0F), 10);
      } else {
         local6_1_m55dda6e07c5123f9 = OverlayTexture.NO_OVERLAY;
      }

      arg0_m55dda6e07c5123f9.renderSingleBlock(
         arg1_m55dda6e07c5123f9, arg2_m55dda6e07c5123f9, arg3_m55dda6e07c5123f9, arg4_m55dda6e07c5123f9, local6_1_m55dda6e07c5123f9
      );
   }

   public MinecartTntRenderState createRenderState() {
      return new MinecartTntRenderState();
   }

   public TntMinecartRenderer(EntityRendererProvider.Context arg0_m3115449ffe952282) {
      super(arg0_m3115449ffe952282, ModelLayers.TNT_MINECART);
      this.blockRenderer = arg0_m3115449ffe952282.getBlockRenderDispatcher();
   }

   public void extractRenderState(MinecartTNT arg0_m5ab8ebb97cce5237, MinecartTntRenderState arg1_m5ab8ebb97cce5237, float arg2_m5ab8ebb97cce5237) {
      super.extractRenderState(arg0_m5ab8ebb97cce5237, arg1_m5ab8ebb97cce5237, arg2_m5ab8ebb97cce5237);
      arg1_m5ab8ebb97cce5237.fuseRemainingInTicks = arg0_m5ab8ebb97cce5237.getFuse() > -1
         ? arg0_m5ab8ebb97cce5237.getFuse() - arg2_m5ab8ebb97cce5237 + 1.0F
         : -1.0F;
   }

   protected void renderMinecartContents(
      MinecartTntRenderState arg0_m26831ee2d8a1aa26,
      BlockState arg1_m26831ee2d8a1aa26,
      PoseStack arg2_m26831ee2d8a1aa26,
      MultiBufferSource arg3_m26831ee2d8a1aa26,
      int arg4_m26831ee2d8a1aa26
   ) {
      float local6_1_m26831ee2d8a1aa26 = arg0_m26831ee2d8a1aa26.fuseRemainingInTicks;
      if (local6_1_m26831ee2d8a1aa26 > -1.0F && local6_1_m26831ee2d8a1aa26 < 10.0F) {
         float local7_2_m26831ee2d8a1aa26 = 1.0F - local6_1_m26831ee2d8a1aa26 / 10.0F;
         local7_2_m26831ee2d8a1aa26 = Mth.clamp(local7_2_m26831ee2d8a1aa26, 0.0F, 1.0F);
         local7_2_m26831ee2d8a1aa26 *= local7_2_m26831ee2d8a1aa26;
         local7_2_m26831ee2d8a1aa26 *= local7_2_m26831ee2d8a1aa26;
         float local8_3_m26831ee2d8a1aa26 = 1.0F + local7_2_m26831ee2d8a1aa26 * 0.3F;
         arg2_m26831ee2d8a1aa26.scale(local8_3_m26831ee2d8a1aa26, local8_3_m26831ee2d8a1aa26, local8_3_m26831ee2d8a1aa26);
      }

      renderWhiteSolidBlock(
         this.blockRenderer,
         arg1_m26831ee2d8a1aa26,
         arg2_m26831ee2d8a1aa26,
         arg3_m26831ee2d8a1aa26,
         arg4_m26831ee2d8a1aa26,
         local6_1_m26831ee2d8a1aa26 > -1.0F && (int)local6_1_m26831ee2d8a1aa26 / 5 % 2 == 0
      );
   }
}
