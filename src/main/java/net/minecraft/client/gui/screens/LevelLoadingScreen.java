package net.minecraft.client.gui.screens;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.Util;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.progress.StoringChunkProgressListener;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import sg.LoadingScreenRenderer;

@OnlyIn(Dist.CLIENT)
public class LevelLoadingScreen extends Screen {
   private static final long NARRATION_DELAY_MS = 2000L;
   private final StoringChunkProgressListener progressListener;
   private long lastNarration = -1L;
   private boolean done;
   private static final Object2IntMap<ChunkStatus> COLORS = Util.make(new Object2IntOpenHashMap<>(), arg0_m0320233e02aaeb1a -> {
      arg0_m0320233e02aaeb1a.defaultReturnValue(0);
      arg0_m0320233e02aaeb1a.put(ChunkStatus.EMPTY, 5526612);
      arg0_m0320233e02aaeb1a.put(ChunkStatus.STRUCTURE_STARTS, 10066329);
      arg0_m0320233e02aaeb1a.put(ChunkStatus.STRUCTURE_REFERENCES, 6250897);
      arg0_m0320233e02aaeb1a.put(ChunkStatus.BIOMES, 8434258);
      arg0_m0320233e02aaeb1a.put(ChunkStatus.NOISE, 13750737);
      arg0_m0320233e02aaeb1a.put(ChunkStatus.SURFACE, 7497737);
      arg0_m0320233e02aaeb1a.put(ChunkStatus.CARVERS, 3159410);
      arg0_m0320233e02aaeb1a.put(ChunkStatus.FEATURES, 2213376);
      arg0_m0320233e02aaeb1a.put(ChunkStatus.INITIALIZE_LIGHT, 13421772);
      arg0_m0320233e02aaeb1a.put(ChunkStatus.LIGHT, 16769184);
      arg0_m0320233e02aaeb1a.put(ChunkStatus.SPAWN, 15884384);
      arg0_m0320233e02aaeb1a.put(ChunkStatus.FULL, 16777215);
   });

   @Override
   public boolean shouldCloseOnEsc() {
      return false;
   }

   @Override
   protected boolean shouldNarrateNavigation() {
      return false;
   }

   public static void renderChunks(
      GuiGraphics arg0_maac3359962c748fd,
      StoringChunkProgressListener arg1_maac3359962c748fd,
      int arg2_maac3359962c748fd,
      int arg3_maac3359962c748fd,
      int arg4_maac3359962c748fd,
      int arg5_maac3359962c748fd
   ) {
      int local6_1_maac3359962c748fd = arg4_maac3359962c748fd + arg5_maac3359962c748fd;
      int local7_2_maac3359962c748fd = arg1_maac3359962c748fd.getFullDiameter();
      int local8_3_maac3359962c748fd = local7_2_maac3359962c748fd * local6_1_maac3359962c748fd - arg5_maac3359962c748fd;
      int local9_4_maac3359962c748fd = arg1_maac3359962c748fd.getDiameter();
      int local10_5_maac3359962c748fd = local9_4_maac3359962c748fd * local6_1_maac3359962c748fd - arg5_maac3359962c748fd;
      int local11_6_maac3359962c748fd = arg2_maac3359962c748fd - local10_5_maac3359962c748fd / 2;
      int local12_7_maac3359962c748fd = arg3_maac3359962c748fd - local10_5_maac3359962c748fd / 2;
      int local13_8_maac3359962c748fd = local8_3_maac3359962c748fd / 2 + 1;
      int local14_9_maac3359962c748fd = -16772609;
      if (arg5_maac3359962c748fd != 0) {
         arg0_maac3359962c748fd.fill(
            arg2_maac3359962c748fd - local13_8_maac3359962c748fd,
            arg3_maac3359962c748fd - local13_8_maac3359962c748fd,
            arg2_maac3359962c748fd - local13_8_maac3359962c748fd + 1,
            arg3_maac3359962c748fd + local13_8_maac3359962c748fd,
            -16772609
         );
         arg0_maac3359962c748fd.fill(
            arg2_maac3359962c748fd + local13_8_maac3359962c748fd - 1,
            arg3_maac3359962c748fd - local13_8_maac3359962c748fd,
            arg2_maac3359962c748fd + local13_8_maac3359962c748fd,
            arg3_maac3359962c748fd + local13_8_maac3359962c748fd,
            -16772609
         );
         arg0_maac3359962c748fd.fill(
            arg2_maac3359962c748fd - local13_8_maac3359962c748fd,
            arg3_maac3359962c748fd - local13_8_maac3359962c748fd,
            arg2_maac3359962c748fd + local13_8_maac3359962c748fd,
            arg3_maac3359962c748fd - local13_8_maac3359962c748fd + 1,
            -16772609
         );
         arg0_maac3359962c748fd.fill(
            arg2_maac3359962c748fd - local13_8_maac3359962c748fd,
            arg3_maac3359962c748fd + local13_8_maac3359962c748fd - 1,
            arg2_maac3359962c748fd + local13_8_maac3359962c748fd,
            arg3_maac3359962c748fd + local13_8_maac3359962c748fd,
            -16772609
         );
      }

      for (int local15_11_maac3359962c748fd = 0; local15_11_maac3359962c748fd < local9_4_maac3359962c748fd; local15_11_maac3359962c748fd++) {
         for (int local16_12_maac3359962c748fd = 0; local16_12_maac3359962c748fd < local9_4_maac3359962c748fd; local16_12_maac3359962c748fd++) {
            ChunkStatus local17_13_maac3359962c748fd = arg1_maac3359962c748fd.getStatus(local15_11_maac3359962c748fd, local16_12_maac3359962c748fd);
            int local18_14_maac3359962c748fd = local11_6_maac3359962c748fd + local15_11_maac3359962c748fd * local6_1_maac3359962c748fd;
            int local19_15_maac3359962c748fd = local12_7_maac3359962c748fd + local16_12_maac3359962c748fd * local6_1_maac3359962c748fd;
            arg0_maac3359962c748fd.fill(
               local18_14_maac3359962c748fd,
               local19_15_maac3359962c748fd,
               local18_14_maac3359962c748fd + arg4_maac3359962c748fd,
               local19_15_maac3359962c748fd + arg4_maac3359962c748fd,
               ARGB.opaque(COLORS.getInt(local17_13_maac3359962c748fd))
            );
         }
      }
   }

   @Override
   protected void updateNarratedWidget(NarrationElementOutput arg0_m1120dcf26fbedef6) {
      if (this.done) {
         arg0_m1120dcf26fbedef6.add(NarratedElementType.TITLE, Component.translatable("narrator.loading.done"));
      } else {
         arg0_m1120dcf26fbedef6.add(NarratedElementType.TITLE, this.getFormattedProgress());
      }
   }

   @Override
   public void removed() {
      this.done = true;
      this.triggerImmediateNarration(true);
   }

   public LevelLoadingScreen(StoringChunkProgressListener arg0_m4b1e074d3c72c507) {
      super(GameNarrator.NO_TITLE);
      this.progressListener = arg0_m4b1e074d3c72c507;
   }

   @Override
   public void render(GuiGraphics arg0_m2820accaae2a13ce, int arg1_m2820accaae2a13ce, int arg2_m2820accaae2a13ce, float arg3_m2820accaae2a13ce) {
      super.render(arg0_m2820accaae2a13ce, arg1_m2820accaae2a13ce, arg2_m2820accaae2a13ce, arg3_m2820accaae2a13ce);
      long local5_1_m2820accaae2a13ce = Util.getMillis();
      if (local5_1_m2820accaae2a13ce - this.lastNarration > 2000L) {
         this.lastNarration = local5_1_m2820accaae2a13ce;
         this.triggerImmediateNarration(true);
      }

      int local7_3_m2820accaae2a13ce = Mth.clamp(this.progressListener.getProgress(), 0, 100);
      sg.LoadingScreenRenderer.renderProgress(
         arg0_m2820accaae2a13ce, this.width, this.height, "Генерация мира", local7_3_m2820accaae2a13ce + "%", local7_3_m2820accaae2a13ce / 100.0F
      );
   }

   private Component getFormattedProgress() {
      return Component.translatable("loading.progress", Mth.clamp(this.progressListener.getProgress(), 0, 100));
   }
}
