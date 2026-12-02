package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.state.FallingBlockRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class FallingBlockRenderer extends EntityRenderer<FallingBlockEntity, FallingBlockRenderState> {
   private final BlockRenderDispatcher dispatcher;

   public void render(
      FallingBlockRenderState arg0_m96f475cc939b8b52, PoseStack arg1_m96f475cc939b8b52, MultiBufferSource arg2_m96f475cc939b8b52, int arg3_m96f475cc939b8b52
   ) {
      BlockState local5_1_m96f475cc939b8b52 = arg0_m96f475cc939b8b52.blockState;
      if (local5_1_m96f475cc939b8b52.getRenderShape() == RenderShape.MODEL) {
         arg1_m96f475cc939b8b52.pushPose();
         arg1_m96f475cc939b8b52.translate(-0.5, 0.0, -0.5);
         this.dispatcher
            .getModelRenderer()
            .tesselateBlock(
               arg0_m96f475cc939b8b52,
               this.dispatcher.getBlockModel(local5_1_m96f475cc939b8b52),
               local5_1_m96f475cc939b8b52,
               arg0_m96f475cc939b8b52.blockPos,
               arg1_m96f475cc939b8b52,
               arg2_m96f475cc939b8b52.getBuffer(ItemBlockRenderTypes.getMovingBlockRenderType(local5_1_m96f475cc939b8b52)),
               false,
               RandomSource.create(),
               local5_1_m96f475cc939b8b52.getSeed(arg0_m96f475cc939b8b52.startBlockPos),
               OverlayTexture.NO_OVERLAY
            );
         arg1_m96f475cc939b8b52.popPose();
         super.render(arg0_m96f475cc939b8b52, arg1_m96f475cc939b8b52, arg2_m96f475cc939b8b52, arg3_m96f475cc939b8b52);
      }
   }

   public FallingBlockRenderer(EntityRendererProvider.Context arg0_meb8b61d9ea93cd5d) {
      super(arg0_meb8b61d9ea93cd5d);
      this.shadowRadius = 0.5F;
      this.dispatcher = arg0_meb8b61d9ea93cd5d.getBlockRenderDispatcher();
   }

   public boolean shouldRender(
      FallingBlockEntity arg0_m0a11d0de3b4d82e8,
      Frustum arg1_m0a11d0de3b4d82e8,
      double arg2_m0a11d0de3b4d82e8,
      double arg3_m0a11d0de3b4d82e8,
      double arg4_m0a11d0de3b4d82e8
   ) {
      return !super.shouldRender(arg0_m0a11d0de3b4d82e8, arg1_m0a11d0de3b4d82e8, arg2_m0a11d0de3b4d82e8, arg3_m0a11d0de3b4d82e8, arg4_m0a11d0de3b4d82e8)
         ? false
         : arg0_m0a11d0de3b4d82e8.getBlockState() != arg0_m0a11d0de3b4d82e8.level().getBlockState(arg0_m0a11d0de3b4d82e8.blockPosition());
   }

   public FallingBlockRenderState createRenderState() {
      return new FallingBlockRenderState();
   }

   public void extractRenderState(FallingBlockEntity arg0_ma4ab103f39657513, FallingBlockRenderState arg1_ma4ab103f39657513, float arg2_ma4ab103f39657513) {
      super.extractRenderState(arg0_ma4ab103f39657513, arg1_ma4ab103f39657513, arg2_ma4ab103f39657513);
      BlockPos local4_1_ma4ab103f39657513 = BlockPos.containing(
         arg0_ma4ab103f39657513.getX(), arg0_ma4ab103f39657513.getBoundingBox().maxY, arg0_ma4ab103f39657513.getZ()
      );
      arg1_ma4ab103f39657513.startBlockPos = arg0_ma4ab103f39657513.getStartPos();
      arg1_ma4ab103f39657513.blockPos = local4_1_ma4ab103f39657513;
      arg1_ma4ab103f39657513.blockState = arg0_ma4ab103f39657513.getBlockState();
      arg1_ma4ab103f39657513.biome = arg0_ma4ab103f39657513.level().getBiome(local4_1_ma4ab103f39657513);
      arg1_ma4ab103f39657513.level = arg0_ma4ab103f39657513.level();
   }
}
