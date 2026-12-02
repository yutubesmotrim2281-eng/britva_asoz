package net.minecraft.world.level;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.lighting.LevelLightEngine;

public interface BlockAndTintGetter extends BlockGetter {
   default int getRawBrightness(BlockPos arg0_m7b8c6bc6dd6425a3, int arg1_m7b8c6bc6dd6425a3) {
      return this.getLightEngine().getRawBrightness(arg0_m7b8c6bc6dd6425a3, arg1_m7b8c6bc6dd6425a3);
   }

   int getBlockTint(BlockPos var1, ColorResolver var2);

   default int getBrightness(LightLayer arg0_m4c121c7fb364b0c7, BlockPos arg1_m4c121c7fb364b0c7) {
      return this.getLightEngine().getLayerListener(arg0_m4c121c7fb364b0c7).getLightValue(arg1_m4c121c7fb364b0c7);
   }

   float getShade(Direction var1, boolean var2);

   LevelLightEngine getLightEngine();

   default boolean canSeeSky(BlockPos arg0_me7d6673048c89044) {
      return this.getBrightness(LightLayer.SKY, arg0_me7d6673048c89044) >= 15;
   }
}
