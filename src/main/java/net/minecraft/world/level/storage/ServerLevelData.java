package net.minecraft.world.level.storage;

import java.util.Locale;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.CrashReportCategory;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.timers.TimerQueue;

public interface ServerLevelData extends WritableLevelData {
   @Nullable
   UUID getWanderingTraderId();

   void setGameTime(long var1);

   int getRainTime();

   boolean isAllowCommands();

   void setThunderTime(int var1);

   int getClearWeatherTime();

   @Override
   default void fillCrashReportCategory(CrashReportCategory var1, LevelHeightAccessor var2) {
      WritableLevelData.super.fillCrashReportCategory(var1, var2);
      var1.setDetail("Level name", this::getLevelName);
      var1.setDetail(
         "Level game mode",
         () -> String.format(
            Locale.ROOT,
            "Game mode: %s (ID %d). Hardcore: %b. Commands: %b",
            this.getGameType().getName(),
            this.getGameType().getId(),
            this.isHardcore(),
            this.isAllowCommands()
         )
      );
      var1.setDetail(
         "Level weather",
         () -> String.format(
            Locale.ROOT,
            "Rain time: %d (now: %b), thunder time: %d (now: %b)",
            this.getRainTime(),
            this.isRaining(),
            this.getThunderTime(),
            this.isThundering()
         )
      );
   }

   void setWorldBorder(WorldBorder.Settings var1);

   void setGameType(GameType var1);

   GameRules getGameRules();

   GameType getGameType();

   void setWanderingTraderSpawnChance(int var1);

   String getLevelName();

   int getThunderTime();

   void setWanderingTraderId(UUID var1);

   void setWanderingTraderSpawnDelay(int var1);

   void setRainTime(int var1);

   int getWanderingTraderSpawnChance();

   int getWanderingTraderSpawnDelay();

   TimerQueue<MinecraftServer> getScheduledEvents();

   void setInitialized(boolean var1);

   void setThundering(boolean var1);

   boolean isInitialized();

   void setDayTime(long var1);

   void setClearWeatherTime(int var1);

   WorldBorder.Settings getWorldBorder();
}
