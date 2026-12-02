package net.minecraft.world.level.storage;

import java.util.Locale;
import net.minecraft.CrashReportCategory;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.LevelHeightAccessor;

public interface LevelData {
   boolean isHardcore();

   long getDayTime();

   default void fillCrashReportCategory(CrashReportCategory var1, LevelHeightAccessor var2) {
      var1.setDetail("Level spawn location", () -> CrashReportCategory.formatLocation(var2, this.getSpawnPos()));
      var1.setDetail("Level time", () -> String.format(Locale.ROOT, "%d game time, %d day time", this.getGameTime(), this.getDayTime()));
   }

   Difficulty getDifficulty();

   boolean isThundering();

   float getSpawnAngle();

   long getGameTime();

   boolean isRaining();

   void setRaining(boolean var1);

   BlockPos getSpawnPos();

   boolean isDifficultyLocked();
}
