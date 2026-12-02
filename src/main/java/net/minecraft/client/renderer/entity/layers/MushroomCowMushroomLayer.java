package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.CowModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.MushroomCowRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class MushroomCowMushroomLayer extends RenderLayer<MushroomCowRenderState, CowModel> {
   private final BlockRenderDispatcher blockRenderer;

   private void renderMushroomBlock(
      PoseStack arg0_mae39f360bc3c3eef,
      MultiBufferSource arg1_mae39f360bc3c3eef,
      int arg2_mae39f360bc3c3eef,
      boolean arg3_mae39f360bc3c3eef,
      BlockState arg4_mae39f360bc3c3eef,
      int arg5_mae39f360bc3c3eef,
      BakedModel arg6_mae39f360bc3c3eef
   ) {
      if (arg3_mae39f360bc3c3eef) {
         this.blockRenderer
            .getModelRenderer()
            .renderModel(
               arg0_mae39f360bc3c3eef.last(),
               arg1_mae39f360bc3c3eef.getBuffer(RenderType.outline(TextureAtlas.LOCATION_BLOCKS)),
               arg4_mae39f360bc3c3eef,
               arg6_mae39f360bc3c3eef,
               0.0F,
               0.0F,
               0.0F,
               arg2_mae39f360bc3c3eef,
               arg5_mae39f360bc3c3eef
            );
      } else {
         this.blockRenderer
            .renderSingleBlock(arg4_mae39f360bc3c3eef, arg0_mae39f360bc3c3eef, arg1_mae39f360bc3c3eef, arg2_mae39f360bc3c3eef, arg5_mae39f360bc3c3eef);
      }
   }

   public MushroomCowMushroomLayer(RenderLayerParent<MushroomCowRenderState, CowModel> arg0_m471647218c3afdd3, BlockRenderDispatcher arg1_m471647218c3afdd3) {
      super(arg0_m471647218c3afdd3);
      this.blockRenderer = arg1_m471647218c3afdd3;
   }

   public void render(
      PoseStack arg0_m9d41e9f0c8a30c1c,
      MultiBufferSource arg1_m9d41e9f0c8a30c1c,
      int arg2_m9d41e9f0c8a30c1c,
      MushroomCowRenderState arg3_m9d41e9f0c8a30c1c,
      float arg4_m9d41e9f0c8a30c1c,
      float arg5_m9d41e9f0c8a30c1c
   ) {
      if (!arg3_m9d41e9f0c8a30c1c.isBaby) {
         boolean local7_3_m9d41e9f0c8a30c1c = arg3_m9d41e9f0c8a30c1c.appearsGlowing && arg3_m9d41e9f0c8a30c1c.isInvisible;
         if (!arg3_m9d41e9f0c8a30c1c.isInvisible || local7_3_m9d41e9f0c8a30c1c) {
            BlockState local8_5_m9d41e9f0c8a30c1c = arg3_m9d41e9f0c8a30c1c.variant.getBlockState();
            int local9_6_m9d41e9f0c8a30c1c = LivingEntityRenderer.getOverlayCoords(arg3_m9d41e9f0c8a30c1c, 0.0F);
            BakedModel local10_7_m9d41e9f0c8a30c1c = this.blockRenderer.getBlockModel(local8_5_m9d41e9f0c8a30c1c);
            arg0_m9d41e9f0c8a30c1c.pushPose();
            arg0_m9d41e9f0c8a30c1c.translate(0.2F, -0.35F, 0.5F);
            arg0_m9d41e9f0c8a30c1c.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-48.0F));
            arg0_m9d41e9f0c8a30c1c.scale(-1.0F, -1.0F, 1.0F);
            arg0_m9d41e9f0c8a30c1c.translate(-0.5F, -0.5F, -0.5F);
            this.renderMushroomBlock(
               arg0_m9d41e9f0c8a30c1c,
               arg1_m9d41e9f0c8a30c1c,
               arg2_m9d41e9f0c8a30c1c,
               local7_3_m9d41e9f0c8a30c1c,
               local8_5_m9d41e9f0c8a30c1c,
               local9_6_m9d41e9f0c8a30c1c,
               local10_7_m9d41e9f0c8a30c1c
            );
            arg0_m9d41e9f0c8a30c1c.popPose();
            arg0_m9d41e9f0c8a30c1c.pushPose();
            arg0_m9d41e9f0c8a30c1c.translate(0.2F, -0.35F, 0.5F);
            arg0_m9d41e9f0c8a30c1c.mulPose(com.mojang.math.Axis.YP.rotationDegrees(42.0F));
            arg0_m9d41e9f0c8a30c1c.translate(0.1F, 0.0F, -0.6F);
            arg0_m9d41e9f0c8a30c1c.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-48.0F));
            arg0_m9d41e9f0c8a30c1c.scale(-1.0F, -1.0F, 1.0F);
            arg0_m9d41e9f0c8a30c1c.translate(-0.5F, -0.5F, -0.5F);
            this.renderMushroomBlock(
               arg0_m9d41e9f0c8a30c1c,
               arg1_m9d41e9f0c8a30c1c,
               arg2_m9d41e9f0c8a30c1c,
               local7_3_m9d41e9f0c8a30c1c,
               local8_5_m9d41e9f0c8a30c1c,
               local9_6_m9d41e9f0c8a30c1c,
               local10_7_m9d41e9f0c8a30c1c
            );
            arg0_m9d41e9f0c8a30c1c.popPose();
            arg0_m9d41e9f0c8a30c1c.pushPose();
            this.getParentModel().getHead().translateAndRotate(arg0_m9d41e9f0c8a30c1c);
            arg0_m9d41e9f0c8a30c1c.translate(0.0F, -0.7F, -0.2F);
            arg0_m9d41e9f0c8a30c1c.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-78.0F));
            arg0_m9d41e9f0c8a30c1c.scale(-1.0F, -1.0F, 1.0F);
            arg0_m9d41e9f0c8a30c1c.translate(-0.5F, -0.5F, -0.5F);
            this.renderMushroomBlock(
               arg0_m9d41e9f0c8a30c1c,
               arg1_m9d41e9f0c8a30c1c,
               arg2_m9d41e9f0c8a30c1c,
               local7_3_m9d41e9f0c8a30c1c,
               local8_5_m9d41e9f0c8a30c1c,
               local9_6_m9d41e9f0c8a30c1c,
               local10_7_m9d41e9f0c8a30c1c
            );
            arg0_m9d41e9f0c8a30c1c.popPose();
         }
      }
   }
}
