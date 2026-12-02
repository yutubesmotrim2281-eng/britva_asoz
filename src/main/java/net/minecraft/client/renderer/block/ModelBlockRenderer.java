package net.minecraft.client.renderer.block;

import britva.client.BritvaClient;
import britva.client.event.impl.BlockRenderEvent;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.longs.Long2FloatLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2IntLinkedOpenHashMap;
import java.util.BitSet;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ModelBlockRenderer {
   private static final int FACE_CUBIC = 0;
   private static final int FACE_PARTIAL = 1;
   static final Direction[] DIRECTIONS = Direction.values();
   private final BlockColors blockColors;
   private static final int CACHE_SIZE = 100;
   static final ThreadLocal<ModelBlockRenderer.Cache> CACHE = ThreadLocal.withInitial(ModelBlockRenderer.Cache::new);

   public ModelBlockRenderer(BlockColors arg0_mee59d2bd4ad87e32) {
      this.blockColors = arg0_mee59d2bd4ad87e32;
   }

   public void renderModel(
      PoseStack.Pose arg0_m058c639151ce28d1,
      VertexConsumer arg1_m058c639151ce28d1,
      @Nullable BlockState arg2_m058c639151ce28d1,
      BakedModel arg3_m058c639151ce28d1,
      float arg4_m058c639151ce28d1,
      float arg5_m058c639151ce28d1,
      float arg6_m058c639151ce28d1,
      int arg7_m058c639151ce28d1,
      int arg8_m058c639151ce28d1
   ) {
      RandomSource local10_1_m058c639151ce28d1 = RandomSource.create();
      long local11_2_m058c639151ce28d1 = 42L;

      for (Direction local16_4_m058c639151ce28d1 : DIRECTIONS) {
         local10_1_m058c639151ce28d1.setSeed(42L);
         renderQuadList(
            arg0_m058c639151ce28d1,
            arg1_m058c639151ce28d1,
            arg4_m058c639151ce28d1,
            arg5_m058c639151ce28d1,
            arg6_m058c639151ce28d1,
            arg3_m058c639151ce28d1.getQuads(arg2_m058c639151ce28d1, local16_4_m058c639151ce28d1, local10_1_m058c639151ce28d1),
            arg7_m058c639151ce28d1,
            arg8_m058c639151ce28d1
         );
      }

      local10_1_m058c639151ce28d1.setSeed(42L);
      renderQuadList(
         arg0_m058c639151ce28d1,
         arg1_m058c639151ce28d1,
         arg4_m058c639151ce28d1,
         arg5_m058c639151ce28d1,
         arg6_m058c639151ce28d1,
         arg3_m058c639151ce28d1.getQuads(arg2_m058c639151ce28d1, null, local10_1_m058c639151ce28d1),
         arg7_m058c639151ce28d1,
         arg8_m058c639151ce28d1
      );
   }

   public void tesselateWithAO(
      BlockAndTintGetter arg0_m72dcce31238f5668,
      BakedModel arg1_m72dcce31238f5668,
      BlockState arg2_m72dcce31238f5668,
      BlockPos arg3_m72dcce31238f5668,
      PoseStack arg4_m72dcce31238f5668,
      VertexConsumer arg5_m72dcce31238f5668,
      boolean arg6_m72dcce31238f5668,
      RandomSource arg7_m72dcce31238f5668,
      long arg8_m72dcce31238f5668,
      int arg9_m72dcce31238f5668
   ) {
      float[] local12_1_m72dcce31238f5668 = new float[DIRECTIONS.length * 2];
      BitSet local13_2_m72dcce31238f5668 = new BitSet(3);
      ModelBlockRenderer.AmbientOcclusionFace local14_3_m72dcce31238f5668 = new ModelBlockRenderer.AmbientOcclusionFace();
      BlockPos.MutableBlockPos local15_4_m72dcce31238f5668 = arg3_m72dcce31238f5668.mutable();

      for (Direction local19_6_m72dcce31238f5668 : DIRECTIONS) {
         arg7_m72dcce31238f5668.setSeed(arg8_m72dcce31238f5668);
         List<BakedQuad> local20_7_m72dcce31238f5668 = arg1_m72dcce31238f5668.getQuads(
            arg2_m72dcce31238f5668, local19_6_m72dcce31238f5668, arg7_m72dcce31238f5668
         );
         if (!local20_7_m72dcce31238f5668.isEmpty()) {
            local15_4_m72dcce31238f5668.setWithOffset(arg3_m72dcce31238f5668, local19_6_m72dcce31238f5668);
            if (!arg6_m72dcce31238f5668
               || Block.shouldRenderFace(arg2_m72dcce31238f5668, arg0_m72dcce31238f5668.getBlockState(local15_4_m72dcce31238f5668), local19_6_m72dcce31238f5668)
               )
             {
               this.renderModelFaceAO(
                  arg0_m72dcce31238f5668,
                  arg2_m72dcce31238f5668,
                  arg3_m72dcce31238f5668,
                  arg4_m72dcce31238f5668,
                  arg5_m72dcce31238f5668,
                  local20_7_m72dcce31238f5668,
                  local12_1_m72dcce31238f5668,
                  local13_2_m72dcce31238f5668,
                  local14_3_m72dcce31238f5668,
                  arg9_m72dcce31238f5668
               );
            }
         }
      }

      arg7_m72dcce31238f5668.setSeed(arg8_m72dcce31238f5668);
      List<BakedQuad> local16_11_m72dcce31238f5668 = arg1_m72dcce31238f5668.getQuads(arg2_m72dcce31238f5668, null, arg7_m72dcce31238f5668);
      if (!local16_11_m72dcce31238f5668.isEmpty()) {
         this.renderModelFaceAO(
            arg0_m72dcce31238f5668,
            arg2_m72dcce31238f5668,
            arg3_m72dcce31238f5668,
            arg4_m72dcce31238f5668,
            arg5_m72dcce31238f5668,
            local16_11_m72dcce31238f5668,
            local12_1_m72dcce31238f5668,
            local13_2_m72dcce31238f5668,
            local14_3_m72dcce31238f5668,
            arg9_m72dcce31238f5668
         );
      }
   }

   public void tesselateBlock(
      BlockAndTintGetter arg0_m94143f1804c3c2a9,
      BakedModel arg1_m94143f1804c3c2a9,
      BlockState arg2_m94143f1804c3c2a9,
      BlockPos arg3_m94143f1804c3c2a9,
      PoseStack arg4_m94143f1804c3c2a9,
      VertexConsumer arg5_m94143f1804c3c2a9,
      boolean arg6_m94143f1804c3c2a9,
      RandomSource arg7_m94143f1804c3c2a9,
      long arg8_m94143f1804c3c2a9,
      int arg9_m94143f1804c3c2a9
   ) {
      boolean local12_3_m94143f1804c3c2a9 = Minecraft.useAmbientOcclusion()
         && arg2_m94143f1804c3c2a9.getLightEmission() == 0
         && arg1_m94143f1804c3c2a9.useAmbientOcclusion();
      arg4_m94143f1804c3c2a9.translate(arg2_m94143f1804c3c2a9.getOffset(arg3_m94143f1804c3c2a9));

      try {
         if (local12_3_m94143f1804c3c2a9) {
            this.tesselateWithAO(
               arg0_m94143f1804c3c2a9,
               arg1_m94143f1804c3c2a9,
               arg2_m94143f1804c3c2a9,
               arg3_m94143f1804c3c2a9,
               arg4_m94143f1804c3c2a9,
               arg5_m94143f1804c3c2a9,
               arg6_m94143f1804c3c2a9,
               arg7_m94143f1804c3c2a9,
               arg8_m94143f1804c3c2a9,
               arg9_m94143f1804c3c2a9
            );
         } else {
            this.tesselateWithoutAO(
               arg0_m94143f1804c3c2a9,
               arg1_m94143f1804c3c2a9,
               arg2_m94143f1804c3c2a9,
               arg3_m94143f1804c3c2a9,
               arg4_m94143f1804c3c2a9,
               arg5_m94143f1804c3c2a9,
               arg6_m94143f1804c3c2a9,
               arg7_m94143f1804c3c2a9,
               arg8_m94143f1804c3c2a9,
               arg9_m94143f1804c3c2a9
            );
         }
      } catch (Throwable local13_8_m94143f1804c3c2a9) {
         CrashReport local14_9_m94143f1804c3c2a9 = CrashReport.forThrowable(local13_8_m94143f1804c3c2a9, "Tesselating block model");
         CrashReportCategory local15_10_m94143f1804c3c2a9 = local14_9_m94143f1804c3c2a9.addCategory("Block model being tesselated");
         CrashReportCategory.populateBlockDetails(local15_10_m94143f1804c3c2a9, arg0_m94143f1804c3c2a9, arg3_m94143f1804c3c2a9, arg2_m94143f1804c3c2a9);
         local15_10_m94143f1804c3c2a9.setDetail("Using AO", local12_3_m94143f1804c3c2a9);
         throw new ReportedException(local14_9_m94143f1804c3c2a9);
      }
   }

   private void renderModelFaceFlat(
      BlockAndTintGetter arg0_m7f3b04c3c0e2335f,
      BlockState arg1_m7f3b04c3c0e2335f,
      BlockPos arg2_m7f3b04c3c0e2335f,
      int arg3_m7f3b04c3c0e2335f,
      int arg4_m7f3b04c3c0e2335f,
      boolean arg5_m7f3b04c3c0e2335f,
      PoseStack arg6_m7f3b04c3c0e2335f,
      VertexConsumer arg7_m7f3b04c3c0e2335f,
      List<BakedQuad> arg8_m7f3b04c3c0e2335f,
      BitSet arg9_m7f3b04c3c0e2335f
   ) {
      BlockRenderEvent local11_1_m7f3b04c3c0e2335f = new BlockRenderEvent(arg6_m7f3b04c3c0e2335f, arg1_m7f3b04c3c0e2335f, arg2_m7f3b04c3c0e2335f);
      BritvaClient.getInstance().getEventBus().post(local11_1_m7f3b04c3c0e2335f);
      if (!local11_1_m7f3b04c3c0e2335f.isCancelled()) {
         for (BakedQuad local13_4_m7f3b04c3c0e2335f : arg8_m7f3b04c3c0e2335f) {
            if (arg5_m7f3b04c3c0e2335f) {
               this.calculateShape(
                  arg0_m7f3b04c3c0e2335f,
                  arg1_m7f3b04c3c0e2335f,
                  arg2_m7f3b04c3c0e2335f,
                  local13_4_m7f3b04c3c0e2335f.getVertices(),
                  local13_4_m7f3b04c3c0e2335f.getDirection(),
                  null,
                  arg9_m7f3b04c3c0e2335f
               );
               BlockPos local14_7_m7f3b04c3c0e2335f = arg9_m7f3b04c3c0e2335f.get(0)
                  ? arg2_m7f3b04c3c0e2335f.relative(local13_4_m7f3b04c3c0e2335f.getDirection())
                  : arg2_m7f3b04c3c0e2335f;
               arg3_m7f3b04c3c0e2335f = LevelRenderer.getLightColor(arg0_m7f3b04c3c0e2335f, arg1_m7f3b04c3c0e2335f, local14_7_m7f3b04c3c0e2335f);
            }

            float local14_9_m7f3b04c3c0e2335f = arg0_m7f3b04c3c0e2335f.getShade(
               local13_4_m7f3b04c3c0e2335f.getDirection(), local13_4_m7f3b04c3c0e2335f.isShade()
            );
            this.putQuadData(
               arg0_m7f3b04c3c0e2335f,
               arg1_m7f3b04c3c0e2335f,
               arg2_m7f3b04c3c0e2335f,
               arg7_m7f3b04c3c0e2335f,
               arg6_m7f3b04c3c0e2335f.last(),
               local13_4_m7f3b04c3c0e2335f,
               local14_9_m7f3b04c3c0e2335f,
               local14_9_m7f3b04c3c0e2335f,
               local14_9_m7f3b04c3c0e2335f,
               local14_9_m7f3b04c3c0e2335f,
               arg3_m7f3b04c3c0e2335f,
               arg3_m7f3b04c3c0e2335f,
               arg3_m7f3b04c3c0e2335f,
               arg3_m7f3b04c3c0e2335f,
               arg4_m7f3b04c3c0e2335f
            );
         }
      }
   }

   private void putQuadData(
      BlockAndTintGetter arg0_m4481761ba93b6b69,
      BlockState arg1_m4481761ba93b6b69,
      BlockPos arg2_m4481761ba93b6b69,
      VertexConsumer arg3_m4481761ba93b6b69,
      PoseStack.Pose arg4_m4481761ba93b6b69,
      BakedQuad arg5_m4481761ba93b6b69,
      float arg6_m4481761ba93b6b69,
      float arg7_m4481761ba93b6b69,
      float arg8_m4481761ba93b6b69,
      float arg9_m4481761ba93b6b69,
      int arg10_m4481761ba93b6b69,
      int arg11_m4481761ba93b6b69,
      int arg12_m4481761ba93b6b69,
      int arg13_m4481761ba93b6b69,
      int arg14_m4481761ba93b6b69
   ) {
      float local16_2_m4481761ba93b6b69;
      float local17_3_m4481761ba93b6b69;
      float local18_4_m4481761ba93b6b69;
      if (arg5_m4481761ba93b6b69.isTinted()) {
         int local19_1_m4481761ba93b6b69 = this.blockColors
            .getColor(arg1_m4481761ba93b6b69, arg0_m4481761ba93b6b69, arg2_m4481761ba93b6b69, arg5_m4481761ba93b6b69.getTintIndex());
         local16_2_m4481761ba93b6b69 = (local19_1_m4481761ba93b6b69 >> 16 & 0xFF) / 255.0F;
         local17_3_m4481761ba93b6b69 = (local19_1_m4481761ba93b6b69 >> 8 & 0xFF) / 255.0F;
         local18_4_m4481761ba93b6b69 = (local19_1_m4481761ba93b6b69 & 0xFF) / 255.0F;
      } else {
         local16_2_m4481761ba93b6b69 = 1.0F;
         local17_3_m4481761ba93b6b69 = 1.0F;
         local18_4_m4481761ba93b6b69 = 1.0F;
      }

      arg3_m4481761ba93b6b69.putBulkData(
         arg4_m4481761ba93b6b69,
         arg5_m4481761ba93b6b69,
         new float[]{arg6_m4481761ba93b6b69, arg7_m4481761ba93b6b69, arg8_m4481761ba93b6b69, arg9_m4481761ba93b6b69},
         local16_2_m4481761ba93b6b69,
         local17_3_m4481761ba93b6b69,
         local18_4_m4481761ba93b6b69,
         1.0F,
         new int[]{arg10_m4481761ba93b6b69, arg11_m4481761ba93b6b69, arg12_m4481761ba93b6b69, arg13_m4481761ba93b6b69},
         arg14_m4481761ba93b6b69,
         true
      );
   }

   private void renderModelFaceAO(
      BlockAndTintGetter arg0_m9b67bdaa78a31ea1,
      BlockState arg1_m9b67bdaa78a31ea1,
      BlockPos arg2_m9b67bdaa78a31ea1,
      PoseStack arg3_m9b67bdaa78a31ea1,
      VertexConsumer arg4_m9b67bdaa78a31ea1,
      List<BakedQuad> arg5_m9b67bdaa78a31ea1,
      float[] arg6_m9b67bdaa78a31ea1,
      BitSet arg7_m9b67bdaa78a31ea1,
      ModelBlockRenderer.AmbientOcclusionFace arg8_m9b67bdaa78a31ea1,
      int arg9_m9b67bdaa78a31ea1
   ) {
      BlockRenderEvent local11_1_m9b67bdaa78a31ea1 = new BlockRenderEvent(arg3_m9b67bdaa78a31ea1, arg1_m9b67bdaa78a31ea1, arg2_m9b67bdaa78a31ea1);
      BritvaClient.getInstance().getEventBus().post(local11_1_m9b67bdaa78a31ea1);
      if (!local11_1_m9b67bdaa78a31ea1.isCancelled()) {
         for (BakedQuad local13_4_m9b67bdaa78a31ea1 : arg5_m9b67bdaa78a31ea1) {
            this.calculateShape(
               arg0_m9b67bdaa78a31ea1,
               arg1_m9b67bdaa78a31ea1,
               arg2_m9b67bdaa78a31ea1,
               local13_4_m9b67bdaa78a31ea1.getVertices(),
               local13_4_m9b67bdaa78a31ea1.getDirection(),
               arg6_m9b67bdaa78a31ea1,
               arg7_m9b67bdaa78a31ea1
            );
            arg8_m9b67bdaa78a31ea1.calculate(
               arg0_m9b67bdaa78a31ea1,
               arg1_m9b67bdaa78a31ea1,
               arg2_m9b67bdaa78a31ea1,
               local13_4_m9b67bdaa78a31ea1.getDirection(),
               arg6_m9b67bdaa78a31ea1,
               arg7_m9b67bdaa78a31ea1,
               local13_4_m9b67bdaa78a31ea1.isShade()
            );
            this.putQuadData(
               arg0_m9b67bdaa78a31ea1,
               arg1_m9b67bdaa78a31ea1,
               arg2_m9b67bdaa78a31ea1,
               arg4_m9b67bdaa78a31ea1,
               arg3_m9b67bdaa78a31ea1.last(),
               local13_4_m9b67bdaa78a31ea1,
               arg8_m9b67bdaa78a31ea1.brightness[0],
               arg8_m9b67bdaa78a31ea1.brightness[1],
               arg8_m9b67bdaa78a31ea1.brightness[2],
               arg8_m9b67bdaa78a31ea1.brightness[3],
               arg8_m9b67bdaa78a31ea1.lightmap[0],
               arg8_m9b67bdaa78a31ea1.lightmap[1],
               arg8_m9b67bdaa78a31ea1.lightmap[2],
               arg8_m9b67bdaa78a31ea1.lightmap[3],
               arg9_m9b67bdaa78a31ea1
            );
         }
      }
   }

   private void calculateShape(
      BlockAndTintGetter arg0_me713d7b2d5381b38,
      BlockState arg1_me713d7b2d5381b38,
      BlockPos arg2_me713d7b2d5381b38,
      int[] arg3_me713d7b2d5381b38,
      Direction arg4_me713d7b2d5381b38,
      @Nullable float[] arg5_me713d7b2d5381b38,
      BitSet arg6_me713d7b2d5381b38
   ) {
      float local8_1_me713d7b2d5381b38 = 32.0F;
      float local9_2_me713d7b2d5381b38 = 32.0F;
      float local10_3_me713d7b2d5381b38 = 32.0F;
      float local11_4_me713d7b2d5381b38 = -32.0F;
      float local12_5_me713d7b2d5381b38 = -32.0F;
      float local13_6_me713d7b2d5381b38 = -32.0F;

      for (int local14_7_me713d7b2d5381b38 = 0; local14_7_me713d7b2d5381b38 < 4; local14_7_me713d7b2d5381b38++) {
         float local15_8_me713d7b2d5381b38 = Float.intBitsToFloat(arg3_me713d7b2d5381b38[local14_7_me713d7b2d5381b38 * 8]);
         float local16_9_me713d7b2d5381b38 = Float.intBitsToFloat(arg3_me713d7b2d5381b38[local14_7_me713d7b2d5381b38 * 8 + 1]);
         float local17_10_me713d7b2d5381b38 = Float.intBitsToFloat(arg3_me713d7b2d5381b38[local14_7_me713d7b2d5381b38 * 8 + 2]);
         local8_1_me713d7b2d5381b38 = Math.min(local8_1_me713d7b2d5381b38, local15_8_me713d7b2d5381b38);
         local9_2_me713d7b2d5381b38 = Math.min(local9_2_me713d7b2d5381b38, local16_9_me713d7b2d5381b38);
         local10_3_me713d7b2d5381b38 = Math.min(local10_3_me713d7b2d5381b38, local17_10_me713d7b2d5381b38);
         local11_4_me713d7b2d5381b38 = Math.max(local11_4_me713d7b2d5381b38, local15_8_me713d7b2d5381b38);
         local12_5_me713d7b2d5381b38 = Math.max(local12_5_me713d7b2d5381b38, local16_9_me713d7b2d5381b38);
         local13_6_me713d7b2d5381b38 = Math.max(local13_6_me713d7b2d5381b38, local17_10_me713d7b2d5381b38);
      }

      if (arg5_me713d7b2d5381b38 != null) {
         arg5_me713d7b2d5381b38[Direction.WEST.get3DDataValue()] = local8_1_me713d7b2d5381b38;
         arg5_me713d7b2d5381b38[Direction.EAST.get3DDataValue()] = local11_4_me713d7b2d5381b38;
         arg5_me713d7b2d5381b38[Direction.DOWN.get3DDataValue()] = local9_2_me713d7b2d5381b38;
         arg5_me713d7b2d5381b38[Direction.UP.get3DDataValue()] = local12_5_me713d7b2d5381b38;
         arg5_me713d7b2d5381b38[Direction.NORTH.get3DDataValue()] = local10_3_me713d7b2d5381b38;
         arg5_me713d7b2d5381b38[Direction.SOUTH.get3DDataValue()] = local13_6_me713d7b2d5381b38;
         int local14_13_me713d7b2d5381b38 = DIRECTIONS.length;
         arg5_me713d7b2d5381b38[Direction.WEST.get3DDataValue() + local14_13_me713d7b2d5381b38] = 1.0F - local8_1_me713d7b2d5381b38;
         arg5_me713d7b2d5381b38[Direction.EAST.get3DDataValue() + local14_13_me713d7b2d5381b38] = 1.0F - local11_4_me713d7b2d5381b38;
         arg5_me713d7b2d5381b38[Direction.DOWN.get3DDataValue() + local14_13_me713d7b2d5381b38] = 1.0F - local9_2_me713d7b2d5381b38;
         arg5_me713d7b2d5381b38[Direction.UP.get3DDataValue() + local14_13_me713d7b2d5381b38] = 1.0F - local12_5_me713d7b2d5381b38;
         arg5_me713d7b2d5381b38[Direction.NORTH.get3DDataValue() + local14_13_me713d7b2d5381b38] = 1.0F - local10_3_me713d7b2d5381b38;
         arg5_me713d7b2d5381b38[Direction.SOUTH.get3DDataValue() + local14_13_me713d7b2d5381b38] = 1.0F - local13_6_me713d7b2d5381b38;
      }

      float local14_15_me713d7b2d5381b38 = 1.0E-4F;
      float local15_16_me713d7b2d5381b38 = 0.9999F;
      switch (arg4_me713d7b2d5381b38) {
         case DOWN:
            arg6_me713d7b2d5381b38.set(
               1,
               local8_1_me713d7b2d5381b38 >= 1.0E-4F
                  || local10_3_me713d7b2d5381b38 >= 1.0E-4F
                  || local11_4_me713d7b2d5381b38 <= 0.9999F
                  || local13_6_me713d7b2d5381b38 <= 0.9999F
            );
            arg6_me713d7b2d5381b38.set(
               0,
               local9_2_me713d7b2d5381b38 == local12_5_me713d7b2d5381b38
                  && (local9_2_me713d7b2d5381b38 < 1.0E-4F || arg1_me713d7b2d5381b38.isCollisionShapeFullBlock(arg0_me713d7b2d5381b38, arg2_me713d7b2d5381b38))
            );
            break;
         case UP:
            arg6_me713d7b2d5381b38.set(
               1,
               local8_1_me713d7b2d5381b38 >= 1.0E-4F
                  || local10_3_me713d7b2d5381b38 >= 1.0E-4F
                  || local11_4_me713d7b2d5381b38 <= 0.9999F
                  || local13_6_me713d7b2d5381b38 <= 0.9999F
            );
            arg6_me713d7b2d5381b38.set(
               0,
               local9_2_me713d7b2d5381b38 == local12_5_me713d7b2d5381b38
                  && (local12_5_me713d7b2d5381b38 > 0.9999F || arg1_me713d7b2d5381b38.isCollisionShapeFullBlock(arg0_me713d7b2d5381b38, arg2_me713d7b2d5381b38))
            );
            break;
         case NORTH:
            arg6_me713d7b2d5381b38.set(
               1,
               local8_1_me713d7b2d5381b38 >= 1.0E-4F
                  || local9_2_me713d7b2d5381b38 >= 1.0E-4F
                  || local11_4_me713d7b2d5381b38 <= 0.9999F
                  || local12_5_me713d7b2d5381b38 <= 0.9999F
            );
            arg6_me713d7b2d5381b38.set(
               0,
               local10_3_me713d7b2d5381b38 == local13_6_me713d7b2d5381b38
                  && (local10_3_me713d7b2d5381b38 < 1.0E-4F || arg1_me713d7b2d5381b38.isCollisionShapeFullBlock(arg0_me713d7b2d5381b38, arg2_me713d7b2d5381b38))
            );
            break;
         case SOUTH:
            arg6_me713d7b2d5381b38.set(
               1,
               local8_1_me713d7b2d5381b38 >= 1.0E-4F
                  || local9_2_me713d7b2d5381b38 >= 1.0E-4F
                  || local11_4_me713d7b2d5381b38 <= 0.9999F
                  || local12_5_me713d7b2d5381b38 <= 0.9999F
            );
            arg6_me713d7b2d5381b38.set(
               0,
               local10_3_me713d7b2d5381b38 == local13_6_me713d7b2d5381b38
                  && (local13_6_me713d7b2d5381b38 > 0.9999F || arg1_me713d7b2d5381b38.isCollisionShapeFullBlock(arg0_me713d7b2d5381b38, arg2_me713d7b2d5381b38))
            );
            break;
         case WEST:
            arg6_me713d7b2d5381b38.set(
               1,
               local9_2_me713d7b2d5381b38 >= 1.0E-4F
                  || local10_3_me713d7b2d5381b38 >= 1.0E-4F
                  || local12_5_me713d7b2d5381b38 <= 0.9999F
                  || local13_6_me713d7b2d5381b38 <= 0.9999F
            );
            arg6_me713d7b2d5381b38.set(
               0,
               local8_1_me713d7b2d5381b38 == local11_4_me713d7b2d5381b38
                  && (local8_1_me713d7b2d5381b38 < 1.0E-4F || arg1_me713d7b2d5381b38.isCollisionShapeFullBlock(arg0_me713d7b2d5381b38, arg2_me713d7b2d5381b38))
            );
            break;
         case EAST:
            arg6_me713d7b2d5381b38.set(
               1,
               local9_2_me713d7b2d5381b38 >= 1.0E-4F
                  || local10_3_me713d7b2d5381b38 >= 1.0E-4F
                  || local12_5_me713d7b2d5381b38 <= 0.9999F
                  || local13_6_me713d7b2d5381b38 <= 0.9999F
            );
            arg6_me713d7b2d5381b38.set(
               0,
               local8_1_me713d7b2d5381b38 == local11_4_me713d7b2d5381b38
                  && (local11_4_me713d7b2d5381b38 > 0.9999F || arg1_me713d7b2d5381b38.isCollisionShapeFullBlock(arg0_me713d7b2d5381b38, arg2_me713d7b2d5381b38))
            );
      }
   }

   private static void renderQuadList(
      PoseStack.Pose arg0_mc83a231970b10d8f,
      VertexConsumer arg1_mc83a231970b10d8f,
      float arg2_mc83a231970b10d8f,
      float arg3_mc83a231970b10d8f,
      float arg4_mc83a231970b10d8f,
      List<BakedQuad> arg5_mc83a231970b10d8f,
      int arg6_mc83a231970b10d8f,
      int arg7_mc83a231970b10d8f
   ) {
      for (BakedQuad local9_2_mc83a231970b10d8f : arg5_mc83a231970b10d8f) {
         float local10_3_mc83a231970b10d8f;
         float local11_4_mc83a231970b10d8f;
         float local12_5_mc83a231970b10d8f;
         if (local9_2_mc83a231970b10d8f.isTinted()) {
            local10_3_mc83a231970b10d8f = Mth.clamp(arg2_mc83a231970b10d8f, 0.0F, 1.0F);
            local11_4_mc83a231970b10d8f = Mth.clamp(arg3_mc83a231970b10d8f, 0.0F, 1.0F);
            local12_5_mc83a231970b10d8f = Mth.clamp(arg4_mc83a231970b10d8f, 0.0F, 1.0F);
         } else {
            local10_3_mc83a231970b10d8f = 1.0F;
            local11_4_mc83a231970b10d8f = 1.0F;
            local12_5_mc83a231970b10d8f = 1.0F;
         }

         arg1_mc83a231970b10d8f.putBulkData(
            arg0_mc83a231970b10d8f,
            local9_2_mc83a231970b10d8f,
            local10_3_mc83a231970b10d8f,
            local11_4_mc83a231970b10d8f,
            local12_5_mc83a231970b10d8f,
            1.0F,
            arg6_mc83a231970b10d8f,
            arg7_mc83a231970b10d8f
         );
      }
   }

   public void tesselateWithoutAO(
      BlockAndTintGetter arg0_mcaaa050018af2f20,
      BakedModel arg1_mcaaa050018af2f20,
      BlockState arg2_mcaaa050018af2f20,
      BlockPos arg3_mcaaa050018af2f20,
      PoseStack arg4_mcaaa050018af2f20,
      VertexConsumer arg5_mcaaa050018af2f20,
      boolean arg6_mcaaa050018af2f20,
      RandomSource arg7_mcaaa050018af2f20,
      long arg8_mcaaa050018af2f20,
      int arg9_mcaaa050018af2f20
   ) {
      BitSet local12_1_mcaaa050018af2f20 = new BitSet(3);
      BlockPos.MutableBlockPos local13_2_mcaaa050018af2f20 = arg3_mcaaa050018af2f20.mutable();

      for (Direction local17_4_mcaaa050018af2f20 : DIRECTIONS) {
         arg7_mcaaa050018af2f20.setSeed(arg8_mcaaa050018af2f20);
         List<BakedQuad> local18_5_mcaaa050018af2f20 = arg1_mcaaa050018af2f20.getQuads(
            arg2_mcaaa050018af2f20, local17_4_mcaaa050018af2f20, arg7_mcaaa050018af2f20
         );
         if (!local18_5_mcaaa050018af2f20.isEmpty()) {
            local13_2_mcaaa050018af2f20.setWithOffset(arg3_mcaaa050018af2f20, local17_4_mcaaa050018af2f20);
            if (!arg6_mcaaa050018af2f20
               || Block.shouldRenderFace(arg2_mcaaa050018af2f20, arg0_mcaaa050018af2f20.getBlockState(local13_2_mcaaa050018af2f20), local17_4_mcaaa050018af2f20)
               )
             {
               int local19_7_mcaaa050018af2f20 = LevelRenderer.getLightColor(arg0_mcaaa050018af2f20, arg2_mcaaa050018af2f20, local13_2_mcaaa050018af2f20);
               this.renderModelFaceFlat(
                  arg0_mcaaa050018af2f20,
                  arg2_mcaaa050018af2f20,
                  arg3_mcaaa050018af2f20,
                  local19_7_mcaaa050018af2f20,
                  arg9_mcaaa050018af2f20,
                  false,
                  arg4_mcaaa050018af2f20,
                  arg5_mcaaa050018af2f20,
                  local18_5_mcaaa050018af2f20,
                  local12_1_mcaaa050018af2f20
               );
            }
         }
      }

      arg7_mcaaa050018af2f20.setSeed(arg8_mcaaa050018af2f20);
      List<BakedQuad> local14_10_mcaaa050018af2f20 = arg1_mcaaa050018af2f20.getQuads(arg2_mcaaa050018af2f20, null, arg7_mcaaa050018af2f20);
      if (!local14_10_mcaaa050018af2f20.isEmpty()) {
         this.renderModelFaceFlat(
            arg0_mcaaa050018af2f20,
            arg2_mcaaa050018af2f20,
            arg3_mcaaa050018af2f20,
            -1,
            arg9_mcaaa050018af2f20,
            true,
            arg4_mcaaa050018af2f20,
            arg5_mcaaa050018af2f20,
            local14_10_mcaaa050018af2f20,
            local12_1_mcaaa050018af2f20
         );
      }
   }

   public static void clearCache() {
      CACHE.get().disable();
   }

   public static void enableCaching() {
      CACHE.get().enable();
   }

   @OnlyIn(Dist.CLIENT)
   protected enum AdjacencyInfo {
      DOWN(
         new Direction[]{Direction.WEST, Direction.EAST, Direction.NORTH, Direction.SOUTH},
         0.5F,
         true,
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.FLIP_WEST,
            ModelBlockRenderer.SizeInfo.SOUTH,
            ModelBlockRenderer.SizeInfo.FLIP_WEST,
            ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
            ModelBlockRenderer.SizeInfo.WEST,
            ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
            ModelBlockRenderer.SizeInfo.WEST,
            ModelBlockRenderer.SizeInfo.SOUTH
         },
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.FLIP_WEST,
            ModelBlockRenderer.SizeInfo.NORTH,
            ModelBlockRenderer.SizeInfo.FLIP_WEST,
            ModelBlockRenderer.SizeInfo.FLIP_NORTH,
            ModelBlockRenderer.SizeInfo.WEST,
            ModelBlockRenderer.SizeInfo.FLIP_NORTH,
            ModelBlockRenderer.SizeInfo.WEST,
            ModelBlockRenderer.SizeInfo.NORTH
         },
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.FLIP_EAST,
            ModelBlockRenderer.SizeInfo.NORTH,
            ModelBlockRenderer.SizeInfo.FLIP_EAST,
            ModelBlockRenderer.SizeInfo.FLIP_NORTH,
            ModelBlockRenderer.SizeInfo.EAST,
            ModelBlockRenderer.SizeInfo.FLIP_NORTH,
            ModelBlockRenderer.SizeInfo.EAST,
            ModelBlockRenderer.SizeInfo.NORTH
         },
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.FLIP_EAST,
            ModelBlockRenderer.SizeInfo.SOUTH,
            ModelBlockRenderer.SizeInfo.FLIP_EAST,
            ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
            ModelBlockRenderer.SizeInfo.EAST,
            ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
            ModelBlockRenderer.SizeInfo.EAST,
            ModelBlockRenderer.SizeInfo.SOUTH
         }
      ),
      UP(
         new Direction[]{Direction.EAST, Direction.WEST, Direction.NORTH, Direction.SOUTH},
         1.0F,
         true,
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.EAST,
            ModelBlockRenderer.SizeInfo.SOUTH,
            ModelBlockRenderer.SizeInfo.EAST,
            ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
            ModelBlockRenderer.SizeInfo.FLIP_EAST,
            ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
            ModelBlockRenderer.SizeInfo.FLIP_EAST,
            ModelBlockRenderer.SizeInfo.SOUTH
         },
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.EAST,
            ModelBlockRenderer.SizeInfo.NORTH,
            ModelBlockRenderer.SizeInfo.EAST,
            ModelBlockRenderer.SizeInfo.FLIP_NORTH,
            ModelBlockRenderer.SizeInfo.FLIP_EAST,
            ModelBlockRenderer.SizeInfo.FLIP_NORTH,
            ModelBlockRenderer.SizeInfo.FLIP_EAST,
            ModelBlockRenderer.SizeInfo.NORTH
         },
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.WEST,
            ModelBlockRenderer.SizeInfo.NORTH,
            ModelBlockRenderer.SizeInfo.WEST,
            ModelBlockRenderer.SizeInfo.FLIP_NORTH,
            ModelBlockRenderer.SizeInfo.FLIP_WEST,
            ModelBlockRenderer.SizeInfo.FLIP_NORTH,
            ModelBlockRenderer.SizeInfo.FLIP_WEST,
            ModelBlockRenderer.SizeInfo.NORTH
         },
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.WEST,
            ModelBlockRenderer.SizeInfo.SOUTH,
            ModelBlockRenderer.SizeInfo.WEST,
            ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
            ModelBlockRenderer.SizeInfo.FLIP_WEST,
            ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
            ModelBlockRenderer.SizeInfo.FLIP_WEST,
            ModelBlockRenderer.SizeInfo.SOUTH
         }
      ),
      NORTH(
         new Direction[]{Direction.UP, Direction.DOWN, Direction.EAST, Direction.WEST},
         0.8F,
         true,
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.UP,
            ModelBlockRenderer.SizeInfo.FLIP_WEST,
            ModelBlockRenderer.SizeInfo.UP,
            ModelBlockRenderer.SizeInfo.WEST,
            ModelBlockRenderer.SizeInfo.FLIP_UP,
            ModelBlockRenderer.SizeInfo.WEST,
            ModelBlockRenderer.SizeInfo.FLIP_UP,
            ModelBlockRenderer.SizeInfo.FLIP_WEST
         },
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.UP,
            ModelBlockRenderer.SizeInfo.FLIP_EAST,
            ModelBlockRenderer.SizeInfo.UP,
            ModelBlockRenderer.SizeInfo.EAST,
            ModelBlockRenderer.SizeInfo.FLIP_UP,
            ModelBlockRenderer.SizeInfo.EAST,
            ModelBlockRenderer.SizeInfo.FLIP_UP,
            ModelBlockRenderer.SizeInfo.FLIP_EAST
         },
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.DOWN,
            ModelBlockRenderer.SizeInfo.FLIP_EAST,
            ModelBlockRenderer.SizeInfo.DOWN,
            ModelBlockRenderer.SizeInfo.EAST,
            ModelBlockRenderer.SizeInfo.FLIP_DOWN,
            ModelBlockRenderer.SizeInfo.EAST,
            ModelBlockRenderer.SizeInfo.FLIP_DOWN,
            ModelBlockRenderer.SizeInfo.FLIP_EAST
         },
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.DOWN,
            ModelBlockRenderer.SizeInfo.FLIP_WEST,
            ModelBlockRenderer.SizeInfo.DOWN,
            ModelBlockRenderer.SizeInfo.WEST,
            ModelBlockRenderer.SizeInfo.FLIP_DOWN,
            ModelBlockRenderer.SizeInfo.WEST,
            ModelBlockRenderer.SizeInfo.FLIP_DOWN,
            ModelBlockRenderer.SizeInfo.FLIP_WEST
         }
      ),
      SOUTH(
         new Direction[]{Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP},
         0.8F,
         true,
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.UP,
            ModelBlockRenderer.SizeInfo.FLIP_WEST,
            ModelBlockRenderer.SizeInfo.FLIP_UP,
            ModelBlockRenderer.SizeInfo.FLIP_WEST,
            ModelBlockRenderer.SizeInfo.FLIP_UP,
            ModelBlockRenderer.SizeInfo.WEST,
            ModelBlockRenderer.SizeInfo.UP,
            ModelBlockRenderer.SizeInfo.WEST
         },
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.DOWN,
            ModelBlockRenderer.SizeInfo.FLIP_WEST,
            ModelBlockRenderer.SizeInfo.FLIP_DOWN,
            ModelBlockRenderer.SizeInfo.FLIP_WEST,
            ModelBlockRenderer.SizeInfo.FLIP_DOWN,
            ModelBlockRenderer.SizeInfo.WEST,
            ModelBlockRenderer.SizeInfo.DOWN,
            ModelBlockRenderer.SizeInfo.WEST
         },
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.DOWN,
            ModelBlockRenderer.SizeInfo.FLIP_EAST,
            ModelBlockRenderer.SizeInfo.FLIP_DOWN,
            ModelBlockRenderer.SizeInfo.FLIP_EAST,
            ModelBlockRenderer.SizeInfo.FLIP_DOWN,
            ModelBlockRenderer.SizeInfo.EAST,
            ModelBlockRenderer.SizeInfo.DOWN,
            ModelBlockRenderer.SizeInfo.EAST
         },
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.UP,
            ModelBlockRenderer.SizeInfo.FLIP_EAST,
            ModelBlockRenderer.SizeInfo.FLIP_UP,
            ModelBlockRenderer.SizeInfo.FLIP_EAST,
            ModelBlockRenderer.SizeInfo.FLIP_UP,
            ModelBlockRenderer.SizeInfo.EAST,
            ModelBlockRenderer.SizeInfo.UP,
            ModelBlockRenderer.SizeInfo.EAST
         }
      ),
      WEST(
         new Direction[]{Direction.UP, Direction.DOWN, Direction.NORTH, Direction.SOUTH},
         0.6F,
         true,
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.UP,
            ModelBlockRenderer.SizeInfo.SOUTH,
            ModelBlockRenderer.SizeInfo.UP,
            ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
            ModelBlockRenderer.SizeInfo.FLIP_UP,
            ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
            ModelBlockRenderer.SizeInfo.FLIP_UP,
            ModelBlockRenderer.SizeInfo.SOUTH
         },
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.UP,
            ModelBlockRenderer.SizeInfo.NORTH,
            ModelBlockRenderer.SizeInfo.UP,
            ModelBlockRenderer.SizeInfo.FLIP_NORTH,
            ModelBlockRenderer.SizeInfo.FLIP_UP,
            ModelBlockRenderer.SizeInfo.FLIP_NORTH,
            ModelBlockRenderer.SizeInfo.FLIP_UP,
            ModelBlockRenderer.SizeInfo.NORTH
         },
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.DOWN,
            ModelBlockRenderer.SizeInfo.NORTH,
            ModelBlockRenderer.SizeInfo.DOWN,
            ModelBlockRenderer.SizeInfo.FLIP_NORTH,
            ModelBlockRenderer.SizeInfo.FLIP_DOWN,
            ModelBlockRenderer.SizeInfo.FLIP_NORTH,
            ModelBlockRenderer.SizeInfo.FLIP_DOWN,
            ModelBlockRenderer.SizeInfo.NORTH
         },
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.DOWN,
            ModelBlockRenderer.SizeInfo.SOUTH,
            ModelBlockRenderer.SizeInfo.DOWN,
            ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
            ModelBlockRenderer.SizeInfo.FLIP_DOWN,
            ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
            ModelBlockRenderer.SizeInfo.FLIP_DOWN,
            ModelBlockRenderer.SizeInfo.SOUTH
         }
      ),
      EAST(
         new Direction[]{Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH},
         0.6F,
         true,
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.FLIP_DOWN,
            ModelBlockRenderer.SizeInfo.SOUTH,
            ModelBlockRenderer.SizeInfo.FLIP_DOWN,
            ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
            ModelBlockRenderer.SizeInfo.DOWN,
            ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
            ModelBlockRenderer.SizeInfo.DOWN,
            ModelBlockRenderer.SizeInfo.SOUTH
         },
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.FLIP_DOWN,
            ModelBlockRenderer.SizeInfo.NORTH,
            ModelBlockRenderer.SizeInfo.FLIP_DOWN,
            ModelBlockRenderer.SizeInfo.FLIP_NORTH,
            ModelBlockRenderer.SizeInfo.DOWN,
            ModelBlockRenderer.SizeInfo.FLIP_NORTH,
            ModelBlockRenderer.SizeInfo.DOWN,
            ModelBlockRenderer.SizeInfo.NORTH
         },
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.FLIP_UP,
            ModelBlockRenderer.SizeInfo.NORTH,
            ModelBlockRenderer.SizeInfo.FLIP_UP,
            ModelBlockRenderer.SizeInfo.FLIP_NORTH,
            ModelBlockRenderer.SizeInfo.UP,
            ModelBlockRenderer.SizeInfo.FLIP_NORTH,
            ModelBlockRenderer.SizeInfo.UP,
            ModelBlockRenderer.SizeInfo.NORTH
         },
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.FLIP_UP,
            ModelBlockRenderer.SizeInfo.SOUTH,
            ModelBlockRenderer.SizeInfo.FLIP_UP,
            ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
            ModelBlockRenderer.SizeInfo.UP,
            ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
            ModelBlockRenderer.SizeInfo.UP,
            ModelBlockRenderer.SizeInfo.SOUTH
         }
      );

      final Direction[] corners;
      final boolean doNonCubicWeight;
      final ModelBlockRenderer.SizeInfo[] vert0Weights;
      final ModelBlockRenderer.SizeInfo[] vert1Weights;
      final ModelBlockRenderer.SizeInfo[] vert2Weights;
      final ModelBlockRenderer.SizeInfo[] vert3Weights;
      private static final ModelBlockRenderer.AdjacencyInfo[] BY_FACING = Util.make(new ModelBlockRenderer.AdjacencyInfo[6], arg0_maac89fe592237daa -> {
         arg0_maac89fe592237daa[Direction.DOWN.get3DDataValue()] = DOWN;
         arg0_maac89fe592237daa[Direction.UP.get3DDataValue()] = UP;
         arg0_maac89fe592237daa[Direction.NORTH.get3DDataValue()] = NORTH;
         arg0_maac89fe592237daa[Direction.SOUTH.get3DDataValue()] = SOUTH;
         arg0_maac89fe592237daa[Direction.WEST.get3DDataValue()] = WEST;
         arg0_maac89fe592237daa[Direction.EAST.get3DDataValue()] = EAST;
      });

      AdjacencyInfo(
         Direction[] arg2_m0ea9820920061ed7,
         float arg3_m0ea9820920061ed7,
         boolean arg4_m0ea9820920061ed7,
         ModelBlockRenderer.SizeInfo[] arg5_m0ea9820920061ed7,
         ModelBlockRenderer.SizeInfo[] arg6_m0ea9820920061ed7,
         ModelBlockRenderer.SizeInfo[] arg7_m0ea9820920061ed7,
         ModelBlockRenderer.SizeInfo[] arg8_m0ea9820920061ed7
      ) {
         this.corners = arg2_m0ea9820920061ed7;
         this.doNonCubicWeight = arg4_m0ea9820920061ed7;
         this.vert0Weights = arg5_m0ea9820920061ed7;
         this.vert1Weights = arg6_m0ea9820920061ed7;
         this.vert2Weights = arg7_m0ea9820920061ed7;
         this.vert3Weights = arg8_m0ea9820920061ed7;
      }

      public static ModelBlockRenderer.AdjacencyInfo fromFacing(Direction arg0_me137206152068322) {
         return BY_FACING[arg0_me137206152068322.get3DDataValue()];
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class AmbientOcclusionFace {
      final float[] brightness = new float[4];
      final int[] lightmap = new int[4];

      public void calculate(
         BlockAndTintGetter arg0_m1840b0abf9350d86,
         BlockState arg1_m1840b0abf9350d86,
         BlockPos arg2_m1840b0abf9350d86,
         Direction arg3_m1840b0abf9350d86,
         float[] arg4_m1840b0abf9350d86,
         BitSet arg5_m1840b0abf9350d86,
         boolean arg6_m1840b0abf9350d86
      ) {
         BlockPos local8_3_m1840b0abf9350d86 = arg5_m1840b0abf9350d86.get(0) ? arg2_m1840b0abf9350d86.relative(arg3_m1840b0abf9350d86) : arg2_m1840b0abf9350d86;
         ModelBlockRenderer.AdjacencyInfo local9_4_m1840b0abf9350d86 = ModelBlockRenderer.AdjacencyInfo.fromFacing(arg3_m1840b0abf9350d86);
         BlockPos.MutableBlockPos local10_5_m1840b0abf9350d86 = new BlockPos.MutableBlockPos();
         ModelBlockRenderer.Cache local11_6_m1840b0abf9350d86 = ModelBlockRenderer.CACHE.get();
         local10_5_m1840b0abf9350d86.setWithOffset(local8_3_m1840b0abf9350d86, local9_4_m1840b0abf9350d86.corners[0]);
         BlockState local12_7_m1840b0abf9350d86 = arg0_m1840b0abf9350d86.getBlockState(local10_5_m1840b0abf9350d86);
         int local13_8_m1840b0abf9350d86 = local11_6_m1840b0abf9350d86.getLightColor(
            local12_7_m1840b0abf9350d86, arg0_m1840b0abf9350d86, local10_5_m1840b0abf9350d86
         );
         float local14_9_m1840b0abf9350d86 = local11_6_m1840b0abf9350d86.getShadeBrightness(
            local12_7_m1840b0abf9350d86, arg0_m1840b0abf9350d86, local10_5_m1840b0abf9350d86
         );
         local10_5_m1840b0abf9350d86.setWithOffset(local8_3_m1840b0abf9350d86, local9_4_m1840b0abf9350d86.corners[1]);
         BlockState local15_10_m1840b0abf9350d86 = arg0_m1840b0abf9350d86.getBlockState(local10_5_m1840b0abf9350d86);
         int local16_11_m1840b0abf9350d86 = local11_6_m1840b0abf9350d86.getLightColor(
            local15_10_m1840b0abf9350d86, arg0_m1840b0abf9350d86, local10_5_m1840b0abf9350d86
         );
         float local17_12_m1840b0abf9350d86 = local11_6_m1840b0abf9350d86.getShadeBrightness(
            local15_10_m1840b0abf9350d86, arg0_m1840b0abf9350d86, local10_5_m1840b0abf9350d86
         );
         local10_5_m1840b0abf9350d86.setWithOffset(local8_3_m1840b0abf9350d86, local9_4_m1840b0abf9350d86.corners[2]);
         BlockState local18_13_m1840b0abf9350d86 = arg0_m1840b0abf9350d86.getBlockState(local10_5_m1840b0abf9350d86);
         int local19_14_m1840b0abf9350d86 = local11_6_m1840b0abf9350d86.getLightColor(
            local18_13_m1840b0abf9350d86, arg0_m1840b0abf9350d86, local10_5_m1840b0abf9350d86
         );
         float local20_15_m1840b0abf9350d86 = local11_6_m1840b0abf9350d86.getShadeBrightness(
            local18_13_m1840b0abf9350d86, arg0_m1840b0abf9350d86, local10_5_m1840b0abf9350d86
         );
         local10_5_m1840b0abf9350d86.setWithOffset(local8_3_m1840b0abf9350d86, local9_4_m1840b0abf9350d86.corners[3]);
         BlockState local21_16_m1840b0abf9350d86 = arg0_m1840b0abf9350d86.getBlockState(local10_5_m1840b0abf9350d86);
         int local22_17_m1840b0abf9350d86 = local11_6_m1840b0abf9350d86.getLightColor(
            local21_16_m1840b0abf9350d86, arg0_m1840b0abf9350d86, local10_5_m1840b0abf9350d86
         );
         float local23_18_m1840b0abf9350d86 = local11_6_m1840b0abf9350d86.getShadeBrightness(
            local21_16_m1840b0abf9350d86, arg0_m1840b0abf9350d86, local10_5_m1840b0abf9350d86
         );
         BlockState local24_19_m1840b0abf9350d86 = arg0_m1840b0abf9350d86.getBlockState(
            local10_5_m1840b0abf9350d86.setWithOffset(local8_3_m1840b0abf9350d86, local9_4_m1840b0abf9350d86.corners[0]).move(arg3_m1840b0abf9350d86)
         );
         boolean local25_23_m1840b0abf9350d86 = !local24_19_m1840b0abf9350d86.isViewBlocking(arg0_m1840b0abf9350d86, local10_5_m1840b0abf9350d86)
            || local24_19_m1840b0abf9350d86.getLightBlock() == 0;
         BlockState local26_24_m1840b0abf9350d86 = arg0_m1840b0abf9350d86.getBlockState(
            local10_5_m1840b0abf9350d86.setWithOffset(local8_3_m1840b0abf9350d86, local9_4_m1840b0abf9350d86.corners[1]).move(arg3_m1840b0abf9350d86)
         );
         boolean local27_28_m1840b0abf9350d86 = !local26_24_m1840b0abf9350d86.isViewBlocking(arg0_m1840b0abf9350d86, local10_5_m1840b0abf9350d86)
            || local26_24_m1840b0abf9350d86.getLightBlock() == 0;
         BlockState local28_29_m1840b0abf9350d86 = arg0_m1840b0abf9350d86.getBlockState(
            local10_5_m1840b0abf9350d86.setWithOffset(local8_3_m1840b0abf9350d86, local9_4_m1840b0abf9350d86.corners[2]).move(arg3_m1840b0abf9350d86)
         );
         boolean local29_33_m1840b0abf9350d86 = !local28_29_m1840b0abf9350d86.isViewBlocking(arg0_m1840b0abf9350d86, local10_5_m1840b0abf9350d86)
            || local28_29_m1840b0abf9350d86.getLightBlock() == 0;
         BlockState local30_34_m1840b0abf9350d86 = arg0_m1840b0abf9350d86.getBlockState(
            local10_5_m1840b0abf9350d86.setWithOffset(local8_3_m1840b0abf9350d86, local9_4_m1840b0abf9350d86.corners[3]).move(arg3_m1840b0abf9350d86)
         );
         boolean local31_38_m1840b0abf9350d86 = !local30_34_m1840b0abf9350d86.isViewBlocking(arg0_m1840b0abf9350d86, local10_5_m1840b0abf9350d86)
            || local30_34_m1840b0abf9350d86.getLightBlock() == 0;
         float local32_39_m1840b0abf9350d86;
         int local33_40_m1840b0abf9350d86;
         if (!local29_33_m1840b0abf9350d86 && !local25_23_m1840b0abf9350d86) {
            local32_39_m1840b0abf9350d86 = local14_9_m1840b0abf9350d86;
            local33_40_m1840b0abf9350d86 = local13_8_m1840b0abf9350d86;
         } else {
            local10_5_m1840b0abf9350d86.setWithOffset(local8_3_m1840b0abf9350d86, local9_4_m1840b0abf9350d86.corners[0])
               .move(local9_4_m1840b0abf9350d86.corners[2]);
            BlockState local34_42_m1840b0abf9350d86 = arg0_m1840b0abf9350d86.getBlockState(local10_5_m1840b0abf9350d86);
            local32_39_m1840b0abf9350d86 = local11_6_m1840b0abf9350d86.getShadeBrightness(
               local34_42_m1840b0abf9350d86, arg0_m1840b0abf9350d86, local10_5_m1840b0abf9350d86
            );
            local33_40_m1840b0abf9350d86 = local11_6_m1840b0abf9350d86.getLightColor(
               local34_42_m1840b0abf9350d86, arg0_m1840b0abf9350d86, local10_5_m1840b0abf9350d86
            );
         }

         int local35_46_m1840b0abf9350d86;
         float local34_45_m1840b0abf9350d86;
         if (!local31_38_m1840b0abf9350d86 && !local25_23_m1840b0abf9350d86) {
            local34_45_m1840b0abf9350d86 = local14_9_m1840b0abf9350d86;
            local35_46_m1840b0abf9350d86 = local13_8_m1840b0abf9350d86;
         } else {
            local10_5_m1840b0abf9350d86.setWithOffset(local8_3_m1840b0abf9350d86, local9_4_m1840b0abf9350d86.corners[0])
               .move(local9_4_m1840b0abf9350d86.corners[3]);
            BlockState local36_48_m1840b0abf9350d86 = arg0_m1840b0abf9350d86.getBlockState(local10_5_m1840b0abf9350d86);
            local34_45_m1840b0abf9350d86 = local11_6_m1840b0abf9350d86.getShadeBrightness(
               local36_48_m1840b0abf9350d86, arg0_m1840b0abf9350d86, local10_5_m1840b0abf9350d86
            );
            local35_46_m1840b0abf9350d86 = local11_6_m1840b0abf9350d86.getLightColor(
               local36_48_m1840b0abf9350d86, arg0_m1840b0abf9350d86, local10_5_m1840b0abf9350d86
            );
         }

         int local37_52_m1840b0abf9350d86;
         float local36_51_m1840b0abf9350d86;
         if (!local29_33_m1840b0abf9350d86 && !local27_28_m1840b0abf9350d86) {
            local36_51_m1840b0abf9350d86 = local14_9_m1840b0abf9350d86;
            local37_52_m1840b0abf9350d86 = local13_8_m1840b0abf9350d86;
         } else {
            local10_5_m1840b0abf9350d86.setWithOffset(local8_3_m1840b0abf9350d86, local9_4_m1840b0abf9350d86.corners[1])
               .move(local9_4_m1840b0abf9350d86.corners[2]);
            BlockState local38_54_m1840b0abf9350d86 = arg0_m1840b0abf9350d86.getBlockState(local10_5_m1840b0abf9350d86);
            local36_51_m1840b0abf9350d86 = local11_6_m1840b0abf9350d86.getShadeBrightness(
               local38_54_m1840b0abf9350d86, arg0_m1840b0abf9350d86, local10_5_m1840b0abf9350d86
            );
            local37_52_m1840b0abf9350d86 = local11_6_m1840b0abf9350d86.getLightColor(
               local38_54_m1840b0abf9350d86, arg0_m1840b0abf9350d86, local10_5_m1840b0abf9350d86
            );
         }

         int local39_58_m1840b0abf9350d86;
         float local38_57_m1840b0abf9350d86;
         if (!local31_38_m1840b0abf9350d86 && !local27_28_m1840b0abf9350d86) {
            local38_57_m1840b0abf9350d86 = local14_9_m1840b0abf9350d86;
            local39_58_m1840b0abf9350d86 = local13_8_m1840b0abf9350d86;
         } else {
            local10_5_m1840b0abf9350d86.setWithOffset(local8_3_m1840b0abf9350d86, local9_4_m1840b0abf9350d86.corners[1])
               .move(local9_4_m1840b0abf9350d86.corners[3]);
            BlockState local40_60_m1840b0abf9350d86 = arg0_m1840b0abf9350d86.getBlockState(local10_5_m1840b0abf9350d86);
            local38_57_m1840b0abf9350d86 = local11_6_m1840b0abf9350d86.getShadeBrightness(
               local40_60_m1840b0abf9350d86, arg0_m1840b0abf9350d86, local10_5_m1840b0abf9350d86
            );
            local39_58_m1840b0abf9350d86 = local11_6_m1840b0abf9350d86.getLightColor(
               local40_60_m1840b0abf9350d86, arg0_m1840b0abf9350d86, local10_5_m1840b0abf9350d86
            );
         }

         int local40_63_m1840b0abf9350d86 = local11_6_m1840b0abf9350d86.getLightColor(arg1_m1840b0abf9350d86, arg0_m1840b0abf9350d86, arg2_m1840b0abf9350d86);
         local10_5_m1840b0abf9350d86.setWithOffset(arg2_m1840b0abf9350d86, arg3_m1840b0abf9350d86);
         BlockState local41_64_m1840b0abf9350d86 = arg0_m1840b0abf9350d86.getBlockState(local10_5_m1840b0abf9350d86);
         if (arg5_m1840b0abf9350d86.get(0) || !local41_64_m1840b0abf9350d86.isSolidRender()) {
            local40_63_m1840b0abf9350d86 = local11_6_m1840b0abf9350d86.getLightColor(
               local41_64_m1840b0abf9350d86, arg0_m1840b0abf9350d86, local10_5_m1840b0abf9350d86
            );
         }

         float local42_69_m1840b0abf9350d86 = arg5_m1840b0abf9350d86.get(0)
            ? local11_6_m1840b0abf9350d86.getShadeBrightness(
               arg0_m1840b0abf9350d86.getBlockState(local8_3_m1840b0abf9350d86), arg0_m1840b0abf9350d86, local8_3_m1840b0abf9350d86
            )
            : local11_6_m1840b0abf9350d86.getShadeBrightness(
               arg0_m1840b0abf9350d86.getBlockState(arg2_m1840b0abf9350d86), arg0_m1840b0abf9350d86, arg2_m1840b0abf9350d86
            );
         ModelBlockRenderer.AmbientVertexRemap local43_70_m1840b0abf9350d86 = ModelBlockRenderer.AmbientVertexRemap.fromFacing(arg3_m1840b0abf9350d86);
         if (arg5_m1840b0abf9350d86.get(1) && local9_4_m1840b0abf9350d86.doNonCubicWeight) {
            float local44_71_m1840b0abf9350d86 = (
                  local23_18_m1840b0abf9350d86 + local14_9_m1840b0abf9350d86 + local34_45_m1840b0abf9350d86 + local42_69_m1840b0abf9350d86
               )
               * 0.25F;
            float local45_72_m1840b0abf9350d86 = (
                  local20_15_m1840b0abf9350d86 + local14_9_m1840b0abf9350d86 + local32_39_m1840b0abf9350d86 + local42_69_m1840b0abf9350d86
               )
               * 0.25F;
            float local46_73_m1840b0abf9350d86 = (
                  local20_15_m1840b0abf9350d86 + local17_12_m1840b0abf9350d86 + local36_51_m1840b0abf9350d86 + local42_69_m1840b0abf9350d86
               )
               * 0.25F;
            float local47_74_m1840b0abf9350d86 = (
                  local23_18_m1840b0abf9350d86 + local17_12_m1840b0abf9350d86 + local38_57_m1840b0abf9350d86 + local42_69_m1840b0abf9350d86
               )
               * 0.25F;
            float local48_75_m1840b0abf9350d86 = arg4_m1840b0abf9350d86[local9_4_m1840b0abf9350d86.vert0Weights[0].shape]
               * arg4_m1840b0abf9350d86[local9_4_m1840b0abf9350d86.vert0Weights[1].shape];
            float local49_76_m1840b0abf9350d86 = arg4_m1840b0abf9350d86[local9_4_m1840b0abf9350d86.vert0Weights[2].shape]
               * arg4_m1840b0abf9350d86[local9_4_m1840b0abf9350d86.vert0Weights[3].shape];
            float local50_77_m1840b0abf9350d86 = arg4_m1840b0abf9350d86[local9_4_m1840b0abf9350d86.vert0Weights[4].shape]
               * arg4_m1840b0abf9350d86[local9_4_m1840b0abf9350d86.vert0Weights[5].shape];
            float local51_78_m1840b0abf9350d86 = arg4_m1840b0abf9350d86[local9_4_m1840b0abf9350d86.vert0Weights[6].shape]
               * arg4_m1840b0abf9350d86[local9_4_m1840b0abf9350d86.vert0Weights[7].shape];
            float local52_79_m1840b0abf9350d86 = arg4_m1840b0abf9350d86[local9_4_m1840b0abf9350d86.vert1Weights[0].shape]
               * arg4_m1840b0abf9350d86[local9_4_m1840b0abf9350d86.vert1Weights[1].shape];
            float local53_80_m1840b0abf9350d86 = arg4_m1840b0abf9350d86[local9_4_m1840b0abf9350d86.vert1Weights[2].shape]
               * arg4_m1840b0abf9350d86[local9_4_m1840b0abf9350d86.vert1Weights[3].shape];
            float local54_81_m1840b0abf9350d86 = arg4_m1840b0abf9350d86[local9_4_m1840b0abf9350d86.vert1Weights[4].shape]
               * arg4_m1840b0abf9350d86[local9_4_m1840b0abf9350d86.vert1Weights[5].shape];
            float local55_82_m1840b0abf9350d86 = arg4_m1840b0abf9350d86[local9_4_m1840b0abf9350d86.vert1Weights[6].shape]
               * arg4_m1840b0abf9350d86[local9_4_m1840b0abf9350d86.vert1Weights[7].shape];
            float local56_83_m1840b0abf9350d86 = arg4_m1840b0abf9350d86[local9_4_m1840b0abf9350d86.vert2Weights[0].shape]
               * arg4_m1840b0abf9350d86[local9_4_m1840b0abf9350d86.vert2Weights[1].shape];
            float local57_84_m1840b0abf9350d86 = arg4_m1840b0abf9350d86[local9_4_m1840b0abf9350d86.vert2Weights[2].shape]
               * arg4_m1840b0abf9350d86[local9_4_m1840b0abf9350d86.vert2Weights[3].shape];
            float local58_85_m1840b0abf9350d86 = arg4_m1840b0abf9350d86[local9_4_m1840b0abf9350d86.vert2Weights[4].shape]
               * arg4_m1840b0abf9350d86[local9_4_m1840b0abf9350d86.vert2Weights[5].shape];
            float local59_86_m1840b0abf9350d86 = arg4_m1840b0abf9350d86[local9_4_m1840b0abf9350d86.vert2Weights[6].shape]
               * arg4_m1840b0abf9350d86[local9_4_m1840b0abf9350d86.vert2Weights[7].shape];
            float local60_87_m1840b0abf9350d86 = arg4_m1840b0abf9350d86[local9_4_m1840b0abf9350d86.vert3Weights[0].shape]
               * arg4_m1840b0abf9350d86[local9_4_m1840b0abf9350d86.vert3Weights[1].shape];
            float local61_88_m1840b0abf9350d86 = arg4_m1840b0abf9350d86[local9_4_m1840b0abf9350d86.vert3Weights[2].shape]
               * arg4_m1840b0abf9350d86[local9_4_m1840b0abf9350d86.vert3Weights[3].shape];
            float local62_89_m1840b0abf9350d86 = arg4_m1840b0abf9350d86[local9_4_m1840b0abf9350d86.vert3Weights[4].shape]
               * arg4_m1840b0abf9350d86[local9_4_m1840b0abf9350d86.vert3Weights[5].shape];
            float local63_90_m1840b0abf9350d86 = arg4_m1840b0abf9350d86[local9_4_m1840b0abf9350d86.vert3Weights[6].shape]
               * arg4_m1840b0abf9350d86[local9_4_m1840b0abf9350d86.vert3Weights[7].shape];
            this.brightness[local43_70_m1840b0abf9350d86.vert0] = Math.clamp(
               local44_71_m1840b0abf9350d86 * local48_75_m1840b0abf9350d86
                  + local45_72_m1840b0abf9350d86 * local49_76_m1840b0abf9350d86
                  + local46_73_m1840b0abf9350d86 * local50_77_m1840b0abf9350d86
                  + local47_74_m1840b0abf9350d86 * local51_78_m1840b0abf9350d86,
               0.0F,
               1.0F
            );
            this.brightness[local43_70_m1840b0abf9350d86.vert1] = Math.clamp(
               local44_71_m1840b0abf9350d86 * local52_79_m1840b0abf9350d86
                  + local45_72_m1840b0abf9350d86 * local53_80_m1840b0abf9350d86
                  + local46_73_m1840b0abf9350d86 * local54_81_m1840b0abf9350d86
                  + local47_74_m1840b0abf9350d86 * local55_82_m1840b0abf9350d86,
               0.0F,
               1.0F
            );
            this.brightness[local43_70_m1840b0abf9350d86.vert2] = Math.clamp(
               local44_71_m1840b0abf9350d86 * local56_83_m1840b0abf9350d86
                  + local45_72_m1840b0abf9350d86 * local57_84_m1840b0abf9350d86
                  + local46_73_m1840b0abf9350d86 * local58_85_m1840b0abf9350d86
                  + local47_74_m1840b0abf9350d86 * local59_86_m1840b0abf9350d86,
               0.0F,
               1.0F
            );
            this.brightness[local43_70_m1840b0abf9350d86.vert3] = Math.clamp(
               local44_71_m1840b0abf9350d86 * local60_87_m1840b0abf9350d86
                  + local45_72_m1840b0abf9350d86 * local61_88_m1840b0abf9350d86
                  + local46_73_m1840b0abf9350d86 * local62_89_m1840b0abf9350d86
                  + local47_74_m1840b0abf9350d86 * local63_90_m1840b0abf9350d86,
               0.0F,
               1.0F
            );
            int local64_91_m1840b0abf9350d86 = this.blend(
               local22_17_m1840b0abf9350d86, local13_8_m1840b0abf9350d86, local35_46_m1840b0abf9350d86, local40_63_m1840b0abf9350d86
            );
            int local65_92_m1840b0abf9350d86 = this.blend(
               local19_14_m1840b0abf9350d86, local13_8_m1840b0abf9350d86, local33_40_m1840b0abf9350d86, local40_63_m1840b0abf9350d86
            );
            int local66_93_m1840b0abf9350d86 = this.blend(
               local19_14_m1840b0abf9350d86, local16_11_m1840b0abf9350d86, local37_52_m1840b0abf9350d86, local40_63_m1840b0abf9350d86
            );
            int local67_94_m1840b0abf9350d86 = this.blend(
               local22_17_m1840b0abf9350d86, local16_11_m1840b0abf9350d86, local39_58_m1840b0abf9350d86, local40_63_m1840b0abf9350d86
            );
            this.lightmap[local43_70_m1840b0abf9350d86.vert0] = this.blend(
               local64_91_m1840b0abf9350d86,
               local65_92_m1840b0abf9350d86,
               local66_93_m1840b0abf9350d86,
               local67_94_m1840b0abf9350d86,
               local48_75_m1840b0abf9350d86,
               local49_76_m1840b0abf9350d86,
               local50_77_m1840b0abf9350d86,
               local51_78_m1840b0abf9350d86
            );
            this.lightmap[local43_70_m1840b0abf9350d86.vert1] = this.blend(
               local64_91_m1840b0abf9350d86,
               local65_92_m1840b0abf9350d86,
               local66_93_m1840b0abf9350d86,
               local67_94_m1840b0abf9350d86,
               local52_79_m1840b0abf9350d86,
               local53_80_m1840b0abf9350d86,
               local54_81_m1840b0abf9350d86,
               local55_82_m1840b0abf9350d86
            );
            this.lightmap[local43_70_m1840b0abf9350d86.vert2] = this.blend(
               local64_91_m1840b0abf9350d86,
               local65_92_m1840b0abf9350d86,
               local66_93_m1840b0abf9350d86,
               local67_94_m1840b0abf9350d86,
               local56_83_m1840b0abf9350d86,
               local57_84_m1840b0abf9350d86,
               local58_85_m1840b0abf9350d86,
               local59_86_m1840b0abf9350d86
            );
            this.lightmap[local43_70_m1840b0abf9350d86.vert3] = this.blend(
               local64_91_m1840b0abf9350d86,
               local65_92_m1840b0abf9350d86,
               local66_93_m1840b0abf9350d86,
               local67_94_m1840b0abf9350d86,
               local60_87_m1840b0abf9350d86,
               local61_88_m1840b0abf9350d86,
               local62_89_m1840b0abf9350d86,
               local63_90_m1840b0abf9350d86
            );
         } else {
            float local44_97_m1840b0abf9350d86 = (
                  local23_18_m1840b0abf9350d86 + local14_9_m1840b0abf9350d86 + local34_45_m1840b0abf9350d86 + local42_69_m1840b0abf9350d86
               )
               * 0.25F;
            float local45_98_m1840b0abf9350d86 = (
                  local20_15_m1840b0abf9350d86 + local14_9_m1840b0abf9350d86 + local32_39_m1840b0abf9350d86 + local42_69_m1840b0abf9350d86
               )
               * 0.25F;
            float local46_99_m1840b0abf9350d86 = (
                  local20_15_m1840b0abf9350d86 + local17_12_m1840b0abf9350d86 + local36_51_m1840b0abf9350d86 + local42_69_m1840b0abf9350d86
               )
               * 0.25F;
            float local47_100_m1840b0abf9350d86 = (
                  local23_18_m1840b0abf9350d86 + local17_12_m1840b0abf9350d86 + local38_57_m1840b0abf9350d86 + local42_69_m1840b0abf9350d86
               )
               * 0.25F;
            this.lightmap[local43_70_m1840b0abf9350d86.vert0] = this.blend(
               local22_17_m1840b0abf9350d86, local13_8_m1840b0abf9350d86, local35_46_m1840b0abf9350d86, local40_63_m1840b0abf9350d86
            );
            this.lightmap[local43_70_m1840b0abf9350d86.vert1] = this.blend(
               local19_14_m1840b0abf9350d86, local13_8_m1840b0abf9350d86, local33_40_m1840b0abf9350d86, local40_63_m1840b0abf9350d86
            );
            this.lightmap[local43_70_m1840b0abf9350d86.vert2] = this.blend(
               local19_14_m1840b0abf9350d86, local16_11_m1840b0abf9350d86, local37_52_m1840b0abf9350d86, local40_63_m1840b0abf9350d86
            );
            this.lightmap[local43_70_m1840b0abf9350d86.vert3] = this.blend(
               local22_17_m1840b0abf9350d86, local16_11_m1840b0abf9350d86, local39_58_m1840b0abf9350d86, local40_63_m1840b0abf9350d86
            );
            this.brightness[local43_70_m1840b0abf9350d86.vert0] = local44_97_m1840b0abf9350d86;
            this.brightness[local43_70_m1840b0abf9350d86.vert1] = local45_98_m1840b0abf9350d86;
            this.brightness[local43_70_m1840b0abf9350d86.vert2] = local46_99_m1840b0abf9350d86;
            this.brightness[local43_70_m1840b0abf9350d86.vert3] = local47_100_m1840b0abf9350d86;
         }

         float local44_102_m1840b0abf9350d86 = arg0_m1840b0abf9350d86.getShade(arg3_m1840b0abf9350d86, arg6_m1840b0abf9350d86);

         for (int local45_103_m1840b0abf9350d86 = 0; local45_103_m1840b0abf9350d86 < this.brightness.length; local45_103_m1840b0abf9350d86++) {
            this.brightness[local45_103_m1840b0abf9350d86] = this.brightness[local45_103_m1840b0abf9350d86] * local44_102_m1840b0abf9350d86;
         }
      }

      private int blend(int arg0_m1d890c0b6bd3dc69, int arg1_m1d890c0b6bd3dc69, int arg2_m1d890c0b6bd3dc69, int arg3_m1d890c0b6bd3dc69) {
         if (arg0_m1d890c0b6bd3dc69 == 0) {
            arg0_m1d890c0b6bd3dc69 = arg3_m1d890c0b6bd3dc69;
         }

         if (arg1_m1d890c0b6bd3dc69 == 0) {
            arg1_m1d890c0b6bd3dc69 = arg3_m1d890c0b6bd3dc69;
         }

         if (arg2_m1d890c0b6bd3dc69 == 0) {
            arg2_m1d890c0b6bd3dc69 = arg3_m1d890c0b6bd3dc69;
         }

         return arg0_m1d890c0b6bd3dc69 + arg1_m1d890c0b6bd3dc69 + arg2_m1d890c0b6bd3dc69 + arg3_m1d890c0b6bd3dc69 >> 2 & 16711935;
      }

      private int blend(
         int arg0_me9ab01a2995f980e,
         int arg1_me9ab01a2995f980e,
         int arg2_me9ab01a2995f980e,
         int arg3_me9ab01a2995f980e,
         float arg4_me9ab01a2995f980e,
         float arg5_me9ab01a2995f980e,
         float arg6_me9ab01a2995f980e,
         float arg7_me9ab01a2995f980e
      ) {
         int local9_1_me9ab01a2995f980e = (int)(
               (arg0_me9ab01a2995f980e >> 16 & 0xFF) * arg4_me9ab01a2995f980e
                  + (arg1_me9ab01a2995f980e >> 16 & 0xFF) * arg5_me9ab01a2995f980e
                  + (arg2_me9ab01a2995f980e >> 16 & 0xFF) * arg6_me9ab01a2995f980e
                  + (arg3_me9ab01a2995f980e >> 16 & 0xFF) * arg7_me9ab01a2995f980e
            )
            & 0xFF;
         int local10_2_me9ab01a2995f980e = (int)(
               (arg0_me9ab01a2995f980e & 0xFF) * arg4_me9ab01a2995f980e
                  + (arg1_me9ab01a2995f980e & 0xFF) * arg5_me9ab01a2995f980e
                  + (arg2_me9ab01a2995f980e & 0xFF) * arg6_me9ab01a2995f980e
                  + (arg3_me9ab01a2995f980e & 0xFF) * arg7_me9ab01a2995f980e
            )
            & 0xFF;
         return local9_1_me9ab01a2995f980e << 16 | local10_2_me9ab01a2995f980e;
      }

      public AmbientOcclusionFace() {
      }
   }

   @OnlyIn(Dist.CLIENT)
   enum AmbientVertexRemap {
      DOWN(0, 1, 2, 3),
      UP(2, 3, 0, 1),
      NORTH(3, 0, 1, 2),
      SOUTH(0, 1, 2, 3),
      WEST(3, 0, 1, 2),
      EAST(1, 2, 3, 0);

      final int vert0;
      final int vert1;
      final int vert2;
      final int vert3;
      private static final ModelBlockRenderer.AmbientVertexRemap[] BY_FACING = Util.make(
         new ModelBlockRenderer.AmbientVertexRemap[6], arg0_m38b0b968ebc25c86 -> {
            arg0_m38b0b968ebc25c86[Direction.DOWN.get3DDataValue()] = DOWN;
            arg0_m38b0b968ebc25c86[Direction.UP.get3DDataValue()] = UP;
            arg0_m38b0b968ebc25c86[Direction.NORTH.get3DDataValue()] = NORTH;
            arg0_m38b0b968ebc25c86[Direction.SOUTH.get3DDataValue()] = SOUTH;
            arg0_m38b0b968ebc25c86[Direction.WEST.get3DDataValue()] = WEST;
            arg0_m38b0b968ebc25c86[Direction.EAST.get3DDataValue()] = EAST;
         }
      );

      AmbientVertexRemap(int arg2_m3dac4aa00cb15f1b, int arg3_m3dac4aa00cb15f1b, int arg4_m3dac4aa00cb15f1b, int arg5_m3dac4aa00cb15f1b) {
         this.vert0 = arg2_m3dac4aa00cb15f1b;
         this.vert1 = arg3_m3dac4aa00cb15f1b;
         this.vert2 = arg4_m3dac4aa00cb15f1b;
         this.vert3 = arg5_m3dac4aa00cb15f1b;
      }

      public static ModelBlockRenderer.AmbientVertexRemap fromFacing(Direction arg0_m79f283f417d3d3d0) {
         return BY_FACING[arg0_m79f283f417d3d3d0.get3DDataValue()];
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class Cache {
      private boolean enabled;
      private final Long2IntLinkedOpenHashMap colorCache = Util.make(() -> {
         Long2IntLinkedOpenHashMap local1_1_m976f24d724617141 = new Long2IntLinkedOpenHashMap(100, 0.25F) {
            @Override
            protected void rehash(int arg0_m5869a684132962bb) {
            }
         };
         local1_1_m976f24d724617141.defaultReturnValue(Integer.MAX_VALUE);
         return local1_1_m976f24d724617141;
      });
      private final Long2FloatLinkedOpenHashMap brightnessCache = Util.make(() -> {
         Long2FloatLinkedOpenHashMap local1_1_m31ff44c720092f24 = new Long2FloatLinkedOpenHashMap(100, 0.25F) {
            @Override
            protected void rehash(int arg0_m53b4fdc9d604d3bd) {
            }
         };
         local1_1_m31ff44c720092f24.defaultReturnValue(Float.NaN);
         return local1_1_m31ff44c720092f24;
      });

      public void enable() {
         this.enabled = true;
      }

      public float getShadeBrightness(BlockState arg0_m17e5e2d09f90369f, BlockAndTintGetter arg1_m17e5e2d09f90369f, BlockPos arg2_m17e5e2d09f90369f) {
         long local4_1_m17e5e2d09f90369f = arg2_m17e5e2d09f90369f.asLong();
         if (this.enabled) {
            float local6_2_m17e5e2d09f90369f = this.brightnessCache.get(local4_1_m17e5e2d09f90369f);
            if (!Float.isNaN(local6_2_m17e5e2d09f90369f)) {
               return local6_2_m17e5e2d09f90369f;
            }
         }

         float local6_4_m17e5e2d09f90369f = arg0_m17e5e2d09f90369f.getShadeBrightness(arg1_m17e5e2d09f90369f, arg2_m17e5e2d09f90369f);
         if (this.enabled) {
            if (this.brightnessCache.size() == 100) {
               this.brightnessCache.removeFirstFloat();
            }

            this.brightnessCache.put(local4_1_m17e5e2d09f90369f, local6_4_m17e5e2d09f90369f);
         }

         return local6_4_m17e5e2d09f90369f;
      }

      private Cache() {
      }

      public int getLightColor(BlockState arg0_me9ee8f0a9fd57237, BlockAndTintGetter arg1_me9ee8f0a9fd57237, BlockPos arg2_me9ee8f0a9fd57237) {
         long local4_1_me9ee8f0a9fd57237 = arg2_me9ee8f0a9fd57237.asLong();
         if (this.enabled) {
            int local6_2_me9ee8f0a9fd57237 = this.colorCache.get(local4_1_me9ee8f0a9fd57237);
            if (local6_2_me9ee8f0a9fd57237 != Integer.MAX_VALUE) {
               return local6_2_me9ee8f0a9fd57237;
            }
         }

         int local6_4_me9ee8f0a9fd57237 = LevelRenderer.getLightColor(arg1_me9ee8f0a9fd57237, arg0_me9ee8f0a9fd57237, arg2_me9ee8f0a9fd57237);
         if (this.enabled) {
            if (this.colorCache.size() == 100) {
               this.colorCache.removeFirstInt();
            }

            this.colorCache.put(local4_1_me9ee8f0a9fd57237, local6_4_me9ee8f0a9fd57237);
         }

         return local6_4_me9ee8f0a9fd57237;
      }

      public void disable() {
         this.enabled = false;
         this.colorCache.clear();
         this.brightnessCache.clear();
      }
   }

   @OnlyIn(Dist.CLIENT)
   protected enum SizeInfo {
      DOWN(Direction.DOWN, false),
      UP(Direction.UP, false),
      NORTH(Direction.NORTH, false),
      SOUTH(Direction.SOUTH, false),
      WEST(Direction.WEST, false),
      EAST(Direction.EAST, false),
      FLIP_DOWN(Direction.DOWN, true),
      FLIP_UP(Direction.UP, true),
      FLIP_NORTH(Direction.NORTH, true),
      FLIP_SOUTH(Direction.SOUTH, true),
      FLIP_WEST(Direction.WEST, true),
      FLIP_EAST(Direction.EAST, true);

      final int shape;

      SizeInfo(Direction arg2_m000bb5d3ac13e322, boolean arg3_m000bb5d3ac13e322) {
         this.shape = arg2_m000bb5d3ac13e322.get3DDataValue() + (arg3_m000bb5d3ac13e322 ? ModelBlockRenderer.DIRECTIONS.length : 0);
      }
   }
}
