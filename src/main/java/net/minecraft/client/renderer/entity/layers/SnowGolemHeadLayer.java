package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.SnowGolemModel;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.SnowGolemRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class SnowGolemHeadLayer extends RenderLayer<SnowGolemRenderState, SnowGolemModel> {
   private final BlockRenderDispatcher blockRenderer;

   public SnowGolemHeadLayer(RenderLayerParent<SnowGolemRenderState, SnowGolemModel> arg0_mb26832dd7e6315e3, BlockRenderDispatcher arg1_mb26832dd7e6315e3) {
      super(arg0_mb26832dd7e6315e3);
      this.blockRenderer = arg1_mb26832dd7e6315e3;
   }

   public void render(
      PoseStack arg0_m8b01e64f6a53acbe,
      MultiBufferSource arg1_m8b01e64f6a53acbe,
      int arg2_m8b01e64f6a53acbe,
      SnowGolemRenderState arg3_m8b01e64f6a53acbe,
      float arg4_m8b01e64f6a53acbe,
      float arg5_m8b01e64f6a53acbe
   ) {
      if (arg3_m8b01e64f6a53acbe.hasPumpkin && (!arg3_m8b01e64f6a53acbe.isInvisible || arg3_m8b01e64f6a53acbe.appearsGlowing)) {
         arg0_m8b01e64f6a53acbe.pushPose();
         this.getParentModel().getHead().translateAndRotate(arg0_m8b01e64f6a53acbe);
         float local7_2_m8b01e64f6a53acbe = 0.625F;
         arg0_m8b01e64f6a53acbe.translate(0.0F, -0.34375F, 0.0F);
         arg0_m8b01e64f6a53acbe.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180.0F));
         arg0_m8b01e64f6a53acbe.scale(0.625F, -0.625F, -0.625F);
         BlockState local8_3_m8b01e64f6a53acbe = Blocks.CARVED_PUMPKIN.defaultBlockState();
         BakedModel local9_4_m8b01e64f6a53acbe = this.blockRenderer.getBlockModel(local8_3_m8b01e64f6a53acbe);
         int local10_5_m8b01e64f6a53acbe = LivingEntityRenderer.getOverlayCoords(arg3_m8b01e64f6a53acbe, 0.0F);
         arg0_m8b01e64f6a53acbe.translate(-0.5F, -0.5F, -0.5F);
         VertexConsumer local11_8_m8b01e64f6a53acbe = arg3_m8b01e64f6a53acbe.appearsGlowing && arg3_m8b01e64f6a53acbe.isInvisible
            ? arg1_m8b01e64f6a53acbe.getBuffer(RenderType.outline(TextureAtlas.LOCATION_BLOCKS))
            : arg1_m8b01e64f6a53acbe.getBuffer(ItemBlockRenderTypes.getRenderType(local8_3_m8b01e64f6a53acbe));
         this.blockRenderer
            .getModelRenderer()
            .renderModel(
               arg0_m8b01e64f6a53acbe.last(),
               local11_8_m8b01e64f6a53acbe,
               local8_3_m8b01e64f6a53acbe,
               local9_4_m8b01e64f6a53acbe,
               0.0F,
               0.0F,
               0.0F,
               arg2_m8b01e64f6a53acbe,
               local10_5_m8b01e64f6a53acbe
            );
         arg0_m8b01e64f6a53acbe.popPose();
      }
   }
}
