package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.piston.PistonHeadBlock;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.PistonType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class PistonHeadRenderer implements BlockEntityRenderer<PistonMovingBlockEntity> {
   private final BlockRenderDispatcher blockRenderer;

   public PistonHeadRenderer(BlockEntityRendererProvider.Context arg0_m3da92109d17b451b) {
      this.blockRenderer = arg0_m3da92109d17b451b.getBlockRenderDispatcher();
   }

   @Override
   public int getViewDistance() {
      return 68;
   }

   public void render(
      PistonMovingBlockEntity arg0_mfff5cf02781ad166,
      float arg1_mfff5cf02781ad166,
      PoseStack arg2_mfff5cf02781ad166,
      MultiBufferSource arg3_mfff5cf02781ad166,
      int arg4_mfff5cf02781ad166,
      int arg5_mfff5cf02781ad166
   ) {
      Level local7_1_mfff5cf02781ad166 = arg0_mfff5cf02781ad166.getLevel();
      if (local7_1_mfff5cf02781ad166 != null) {
         BlockPos local8_2_mfff5cf02781ad166 = arg0_mfff5cf02781ad166.getBlockPos().relative(arg0_mfff5cf02781ad166.getMovementDirection().getOpposite());
         BlockState local9_3_mfff5cf02781ad166 = arg0_mfff5cf02781ad166.getMovedState();
         if (!local9_3_mfff5cf02781ad166.isAir()) {
            ModelBlockRenderer.enableCaching();
            arg2_mfff5cf02781ad166.pushPose();
            arg2_mfff5cf02781ad166.translate(
               arg0_mfff5cf02781ad166.getXOff(arg1_mfff5cf02781ad166),
               arg0_mfff5cf02781ad166.getYOff(arg1_mfff5cf02781ad166),
               arg0_mfff5cf02781ad166.getZOff(arg1_mfff5cf02781ad166)
            );
            if (local9_3_mfff5cf02781ad166.is(Blocks.PISTON_HEAD) && arg0_mfff5cf02781ad166.getProgress(arg1_mfff5cf02781ad166) <= 4.0F) {
               local9_3_mfff5cf02781ad166 = local9_3_mfff5cf02781ad166.setValue(
                  PistonHeadBlock.SHORT, arg0_mfff5cf02781ad166.getProgress(arg1_mfff5cf02781ad166) <= 0.5F
               );
               this.renderBlock(
                  local8_2_mfff5cf02781ad166,
                  local9_3_mfff5cf02781ad166,
                  arg2_mfff5cf02781ad166,
                  arg3_mfff5cf02781ad166,
                  local7_1_mfff5cf02781ad166,
                  false,
                  arg5_mfff5cf02781ad166
               );
            } else if (arg0_mfff5cf02781ad166.isSourcePiston() && !arg0_mfff5cf02781ad166.isExtending()) {
               PistonType local10_9_mfff5cf02781ad166 = local9_3_mfff5cf02781ad166.is(Blocks.STICKY_PISTON) ? PistonType.STICKY : PistonType.DEFAULT;
               BlockState local11_10_mfff5cf02781ad166 = Blocks.PISTON_HEAD
                  .defaultBlockState()
                  .setValue(PistonHeadBlock.TYPE, local10_9_mfff5cf02781ad166)
                  .setValue(PistonHeadBlock.FACING, local9_3_mfff5cf02781ad166.getValue(PistonBaseBlock.FACING));
               local11_10_mfff5cf02781ad166 = local11_10_mfff5cf02781ad166.setValue(
                  PistonHeadBlock.SHORT, arg0_mfff5cf02781ad166.getProgress(arg1_mfff5cf02781ad166) >= 0.5F
               );
               this.renderBlock(
                  local8_2_mfff5cf02781ad166,
                  local11_10_mfff5cf02781ad166,
                  arg2_mfff5cf02781ad166,
                  arg3_mfff5cf02781ad166,
                  local7_1_mfff5cf02781ad166,
                  false,
                  arg5_mfff5cf02781ad166
               );
               BlockPos local12_13_mfff5cf02781ad166 = local8_2_mfff5cf02781ad166.relative(arg0_mfff5cf02781ad166.getMovementDirection());
               arg2_mfff5cf02781ad166.popPose();
               arg2_mfff5cf02781ad166.pushPose();
               local9_3_mfff5cf02781ad166 = local9_3_mfff5cf02781ad166.setValue(PistonBaseBlock.EXTENDED, true);
               this.renderBlock(
                  local12_13_mfff5cf02781ad166,
                  local9_3_mfff5cf02781ad166,
                  arg2_mfff5cf02781ad166,
                  arg3_mfff5cf02781ad166,
                  local7_1_mfff5cf02781ad166,
                  true,
                  arg5_mfff5cf02781ad166
               );
            } else {
               this.renderBlock(
                  local8_2_mfff5cf02781ad166,
                  local9_3_mfff5cf02781ad166,
                  arg2_mfff5cf02781ad166,
                  arg3_mfff5cf02781ad166,
                  local7_1_mfff5cf02781ad166,
                  false,
                  arg5_mfff5cf02781ad166
               );
            }

            arg2_mfff5cf02781ad166.popPose();
            ModelBlockRenderer.clearCache();
         }
      }
   }

   private void renderBlock(
      BlockPos arg0_mb5a497077d8b884e,
      BlockState arg1_mb5a497077d8b884e,
      PoseStack arg2_mb5a497077d8b884e,
      MultiBufferSource arg3_mb5a497077d8b884e,
      Level arg4_mb5a497077d8b884e,
      boolean arg5_mb5a497077d8b884e,
      int arg6_mb5a497077d8b884e
   ) {
      RenderType local8_1_mb5a497077d8b884e = ItemBlockRenderTypes.getMovingBlockRenderType(arg1_mb5a497077d8b884e);
      VertexConsumer local9_2_mb5a497077d8b884e = arg3_mb5a497077d8b884e.getBuffer(local8_1_mb5a497077d8b884e);
      this.blockRenderer
         .getModelRenderer()
         .tesselateBlock(
            arg4_mb5a497077d8b884e,
            this.blockRenderer.getBlockModel(arg1_mb5a497077d8b884e),
            arg1_mb5a497077d8b884e,
            arg0_mb5a497077d8b884e,
            arg2_mb5a497077d8b884e,
            local9_2_mb5a497077d8b884e,
            arg5_mb5a497077d8b884e,
            RandomSource.create(),
            arg1_mb5a497077d8b884e.getSeed(arg0_mb5a497077d8b884e),
            arg6_mb5a497077d8b884e
         );
   }
}
