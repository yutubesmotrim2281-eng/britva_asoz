package net.minecraft.world.level.levelgen;

import com.google.common.annotations.VisibleForTesting;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;

public interface PositionalRandomFactory {
   RandomSource fromSeed(long var1);

   RandomSource at(int var1, int var2, int var3);

   default RandomSource fromHashOf(ResourceLocation var1) {
      return this.fromHashOf(var1.toString());
   }

   RandomSource fromHashOf(String var1);

   default RandomSource at(BlockPos var1) {
      return this.at(var1.getX(), var1.getY(), var1.getZ());
   }

   @VisibleForTesting
   void parityConfigString(StringBuilder var1);
}
