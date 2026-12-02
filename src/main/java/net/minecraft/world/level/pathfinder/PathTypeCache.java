package net.minecraft.world.level.pathfinder;

import it.unimi.dsi.fastutil.HashCommon;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;

public class PathTypeCache {
   private static final int SIZE = 4096;
   private static final int MASK = 4095;
   private final long[] positions = new long[4096];
   private final PathType[] pathTypes = new PathType[4096];

   private PathType compute(BlockGetter arg0_m650fe8434b907418, BlockPos arg1_m650fe8434b907418, int arg2_m650fe8434b907418, long arg3_m650fe8434b907418) {
      PathType local6_1_m650fe8434b907418 = WalkNodeEvaluator.getPathTypeFromState(arg0_m650fe8434b907418, arg1_m650fe8434b907418);
      this.positions[arg2_m650fe8434b907418] = arg3_m650fe8434b907418;
      this.pathTypes[arg2_m650fe8434b907418] = local6_1_m650fe8434b907418;
      return local6_1_m650fe8434b907418;
   }

   public PathType getOrCompute(BlockGetter arg0_m94df34e98e32ce38, BlockPos arg1_m94df34e98e32ce38) {
      long local3_1_m94df34e98e32ce38 = arg1_m94df34e98e32ce38.asLong();
      int local5_2_m94df34e98e32ce38 = index(local3_1_m94df34e98e32ce38);
      PathType local6_3_m94df34e98e32ce38 = this.get(local5_2_m94df34e98e32ce38, local3_1_m94df34e98e32ce38);
      return local6_3_m94df34e98e32ce38 != null
         ? local6_3_m94df34e98e32ce38
         : this.compute(arg0_m94df34e98e32ce38, arg1_m94df34e98e32ce38, local5_2_m94df34e98e32ce38, local3_1_m94df34e98e32ce38);
   }

   private static int index(long arg0_m8134e02bea943aed) {
      return (int)HashCommon.mix(arg0_m8134e02bea943aed) & 4095;
   }

   @Nullable
   private PathType get(int arg0_m2848a1497b92571c, long arg1_m2848a1497b92571c) {
      return this.positions[arg0_m2848a1497b92571c] == arg1_m2848a1497b92571c ? this.pathTypes[arg0_m2848a1497b92571c] : null;
   }

   public void invalidate(BlockPos arg0_m6c27bc0e19498307) {
      long local2_1_m6c27bc0e19498307 = arg0_m6c27bc0e19498307.asLong();
      int local4_2_m6c27bc0e19498307 = index(local2_1_m6c27bc0e19498307);
      if (this.positions[local4_2_m6c27bc0e19498307] == local2_1_m6c27bc0e19498307) {
         this.pathTypes[local4_2_m6c27bc0e19498307] = null;
      }
   }
}
