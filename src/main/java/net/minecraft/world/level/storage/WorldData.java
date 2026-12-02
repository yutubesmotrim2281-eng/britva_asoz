package net.minecraft.world.level.storage;

import com.mojang.serialization.Lifecycle;
import java.util.Locale;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.CrashReportCategory;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Difficulty;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.dimension.end.EndDragonFight;
import net.minecraft.world.level.levelgen.WorldOptions;

public interface WorldData {
   int ANVIL_VERSION_ID = 19133;
   int MCREGION_VERSION_ID = 19132;

   boolean isFlatWorld();

   @Nullable
   CompoundTag getLoadedPlayerTag();

   boolean isHardcore();

   boolean isDebugWorld();

   Set<String> getRemovedFeatureFlags();

   boolean isAllowCommands();

   CompoundTag createTag(RegistryAccess var1, @Nullable CompoundTag var2);

   Difficulty getDifficulty();

   void setCustomBossEvents(@Nullable CompoundTag var1);

   void setDifficultyLocked(boolean var1);

   WorldDataConfiguration getDataConfiguration();

   boolean isDifficultyLocked();

   void setGameType(GameType var1);

   default void fillCrashReportCategory(CrashReportCategory arg0_m920c9a3c0821d99f) {
      arg0_m920c9a3c0821d99f.setDetail("Known server brands", () -> String.join(", ", this.getKnownServerBrands()));
      arg0_m920c9a3c0821d99f.setDetail("Removed feature flags", () -> String.join(", ", this.getRemovedFeatureFlags()));
      arg0_m920c9a3c0821d99f.setDetail("Level was modded", () -> Boolean.toString(this.wasModded()));
      arg0_m920c9a3c0821d99f.setDetail("Level storage version", () -> {
         int local1_1_me1fbe7bd60fa1a69 = this.getVersion();
         return String.format(Locale.ROOT, "0x%05X - %s", local1_1_me1fbe7bd60fa1a69, this.getStorageVersionName(local1_1_me1fbe7bd60fa1a69));
      });
   }

   ServerLevelData overworldData();

   void setDataConfiguration(WorldDataConfiguration var1);

   default FeatureFlagSet enabledFeatures() {
      return this.getDataConfiguration().enabledFeatures();
   }

   Lifecycle worldGenSettingsLifecycle();

   Set<String> getKnownServerBrands();

   GameRules getGameRules();

   boolean wasModded();

   String getLevelName();

   default String getStorageVersionName(int arg0_m847c671676f8ab2a) {
      switch (arg0_m847c671676f8ab2a) {
         case 19132:
            return "McRegion";
         case 19133:
            return "Anvil";
         default:
            return "Unknown?";
      }
   }

   void setDifficulty(Difficulty var1);

   @Nullable
   CompoundTag getCustomBossEvents();

   void setEndDragonFightData(EndDragonFight.Data var1);

   void setModdedInfo(String var1, boolean var2);

   int getVersion();

   LevelSettings getLevelSettings();

   WorldOptions worldGenOptions();

   EndDragonFight.Data endDragonFightData();

   GameType getGameType();
}
