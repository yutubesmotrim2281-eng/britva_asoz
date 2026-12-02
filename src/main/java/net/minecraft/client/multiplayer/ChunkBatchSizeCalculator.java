package net.minecraft.client.multiplayer;

import net.minecraft.Util;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ChunkBatchSizeCalculator {
   private static final int MAX_OLD_SAMPLES_WEIGHT = 49;
   private static final int CLAMP_COEFFICIENT = 3;
   private double aggregatedNanosPerChunk = 2000000.0;
   private int oldSamplesWeight = 1;
   private volatile long chunkBatchStartTime = Util.getNanos();

   public void onBatchStart() {
      this.chunkBatchStartTime = Util.getNanos();
   }

   public void onBatchFinished(int arg0_m544be880143fac5a) {
      if (arg0_m544be880143fac5a > 0) {
         double local2_1_m544be880143fac5a = Util.getNanos() - this.chunkBatchStartTime;
         double local4_2_m544be880143fac5a = local2_1_m544be880143fac5a / arg0_m544be880143fac5a;
         double local6_3_m544be880143fac5a = Mth.clamp(local4_2_m544be880143fac5a, this.aggregatedNanosPerChunk / 3.0, this.aggregatedNanosPerChunk * 3.0);
         this.aggregatedNanosPerChunk = (this.aggregatedNanosPerChunk * this.oldSamplesWeight + local6_3_m544be880143fac5a) / (this.oldSamplesWeight + 1);
         this.oldSamplesWeight = Math.min(49, this.oldSamplesWeight + 1);
      }
   }

   public float getDesiredChunksPerTick() {
      return (float)(7000000.0 / this.aggregatedNanosPerChunk);
   }
}
