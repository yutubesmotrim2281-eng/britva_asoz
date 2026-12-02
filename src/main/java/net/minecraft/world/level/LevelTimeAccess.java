package net.minecraft.world.level;

import net.minecraft.world.level.dimension.DimensionType;

public interface LevelTimeAccess extends LevelReader {
   long dayTime();

   default float getTimeOfDay(float arg0_m5ebcfb2f960c8de6) {
      return this.dimensionType().timeOfDay(this.dayTime());
   }

   default int getMoonPhase() {
      return this.dimensionType().moonPhase(this.dayTime());
   }

   default float getMoonBrightness() {
      return DimensionType.MOON_BRIGHTNESS_PER_PHASE[this.dimensionType().moonPhase(this.dayTime())];
   }
}
