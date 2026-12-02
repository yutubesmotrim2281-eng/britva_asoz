package net.minecraft.world.level.chunk.status;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.ImmutableList;
import java.util.Locale;

public final class ChunkDependencies {
   private final ImmutableList<ChunkStatus> dependencyByRadius;
   private final int[] radiusByDependency;

   @VisibleForTesting
   public ImmutableList<ChunkStatus> asList() {
      return this.dependencyByRadius;
   }

   public ChunkDependencies(ImmutableList<ChunkStatus> arg0_m29f99d031fa0e166) {
      this.dependencyByRadius = arg0_m29f99d031fa0e166;
      int local2_3_m29f99d031fa0e166 = arg0_m29f99d031fa0e166.isEmpty() ? 0 : arg0_m29f99d031fa0e166.getFirst().getIndex() + 1;
      this.radiusByDependency = new int[local2_3_m29f99d031fa0e166];

      for (int local3_4_m29f99d031fa0e166 = 0; local3_4_m29f99d031fa0e166 < arg0_m29f99d031fa0e166.size(); local3_4_m29f99d031fa0e166++) {
         ChunkStatus local4_5_m29f99d031fa0e166 = arg0_m29f99d031fa0e166.get(local3_4_m29f99d031fa0e166);
         int local5_6_m29f99d031fa0e166 = local4_5_m29f99d031fa0e166.getIndex();

         for (int local6_7_m29f99d031fa0e166 = 0; local6_7_m29f99d031fa0e166 <= local5_6_m29f99d031fa0e166; local6_7_m29f99d031fa0e166++) {
            this.radiusByDependency[local6_7_m29f99d031fa0e166] = local3_4_m29f99d031fa0e166;
         }
      }
   }

   public ChunkStatus get(int arg0_mda36f0e95439e99d) {
      return this.dependencyByRadius.get(arg0_mda36f0e95439e99d);
   }

   @Override
   public String toString() {
      return this.dependencyByRadius.toString();
   }

   public int getRadius() {
      return Math.max(0, this.dependencyByRadius.size() - 1);
   }

   public int size() {
      return this.dependencyByRadius.size();
   }

   public int getRadiusOf(ChunkStatus arg0_m01490c508811267d) {
      int local2_1_m01490c508811267d = arg0_m01490c508811267d.getIndex();
      if (local2_1_m01490c508811267d >= this.radiusByDependency.length) {
         throw new IllegalArgumentException(
            String.format(Locale.ROOT, "Requesting a ChunkStatus(%s) outside of dependency range(%s)", arg0_m01490c508811267d, this.dependencyByRadius)
         );
      } else {
         return this.radiusByDependency[local2_1_m01490c508811267d];
      }
   }
}
