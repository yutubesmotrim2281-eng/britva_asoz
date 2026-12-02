package net.minecraft.world.level.storage;

import java.nio.file.Path;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.WorldVersion;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.StringUtil;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import org.apache.commons.lang3.StringUtils;

public class LevelSummary implements Comparable<LevelSummary> {
   public static final Component PLAY_WORLD = Component.translatable("selectWorld.select");
   private final LevelSettings settings;
   private final LevelVersion levelVersion;
   private final String levelId;
   private final boolean requiresManualConversion;
   private final boolean locked;
   private final boolean experimental;
   private final Path icon;
   @Nullable
   private Component info;

   public Component getInfo() {
      if (this.info == null) {
         this.info = this.createInfo();
      }

      return this.info;
   }

   public Path getIcon() {
      return this.icon;
   }

   public LevelSummary.BackupStatus backupStatus() {
      WorldVersion local1_1_mc46695b31512171a = SharedConstants.getCurrentVersion();
      int local2_2_mc46695b31512171a = local1_1_mc46695b31512171a.getDataVersion().getVersion();
      int local3_3_mc46695b31512171a = this.levelVersion.minecraftVersion().getVersion();
      if (!local1_1_mc46695b31512171a.isStable() && local3_3_mc46695b31512171a < local2_2_mc46695b31512171a) {
         return LevelSummary.BackupStatus.UPGRADE_TO_SNAPSHOT;
      } else {
         return local3_3_mc46695b31512171a > local2_2_mc46695b31512171a ? LevelSummary.BackupStatus.DOWNGRADE : LevelSummary.BackupStatus.NONE;
      }
   }

   public boolean isHardcore() {
      return this.settings.hardcore();
   }

   public Component primaryActionMessage() {
      return PLAY_WORLD;
   }

   public int compareTo(LevelSummary arg0_m6415caab35c1234f) {
      if (this.getLastPlayed() < arg0_m6415caab35c1234f.getLastPlayed()) {
         return 1;
      } else {
         return this.getLastPlayed() > arg0_m6415caab35c1234f.getLastPlayed() ? -1 : this.levelId.compareTo(arg0_m6415caab35c1234f.levelId);
      }
   }

   public boolean isDowngrade() {
      return this.backupStatus() == LevelSummary.BackupStatus.DOWNGRADE;
   }

   public LevelVersion levelVersion() {
      return this.levelVersion;
   }

   public boolean requiresManualConversion() {
      return this.requiresManualConversion;
   }

   public boolean canUpload() {
      return !this.requiresManualConversion() && !this.isLocked();
   }

   public boolean hasCommands() {
      return this.settings.allowCommands();
   }

   public boolean shouldBackup() {
      return this.backupStatus().shouldBackup();
   }

   public boolean canRecreate() {
      return !this.isDisabled();
   }

   public String getLevelName() {
      return StringUtils.isEmpty(this.settings.levelName()) ? this.levelId : this.settings.levelName();
   }

   public long getLastPlayed() {
      return this.levelVersion.lastPlayed();
   }

   public boolean isCompatible() {
      return SharedConstants.getCurrentVersion().getDataVersion().isCompatible(this.levelVersion.minecraftVersion());
   }

   public LevelSummary(
      LevelSettings arg0_m6834c9afe07cf438,
      LevelVersion arg1_m6834c9afe07cf438,
      String arg2_m6834c9afe07cf438,
      boolean arg3_m6834c9afe07cf438,
      boolean arg4_m6834c9afe07cf438,
      boolean arg5_m6834c9afe07cf438,
      Path arg6_m6834c9afe07cf438
   ) {
      this.settings = arg0_m6834c9afe07cf438;
      this.levelVersion = arg1_m6834c9afe07cf438;
      this.levelId = arg2_m6834c9afe07cf438;
      this.locked = arg4_m6834c9afe07cf438;
      this.experimental = arg5_m6834c9afe07cf438;
      this.icon = arg6_m6834c9afe07cf438;
      this.requiresManualConversion = arg3_m6834c9afe07cf438;
   }

   public boolean canDelete() {
      return true;
   }

   public MutableComponent getWorldVersionName() {
      return StringUtil.isNullOrEmpty(this.levelVersion.minecraftVersionName())
         ? Component.translatable("selectWorld.versionUnknown")
         : Component.literal(this.levelVersion.minecraftVersionName());
   }

   public boolean isExperimental() {
      return this.experimental;
   }

   public boolean canEdit() {
      return !this.isDisabled();
   }

   private Component createInfo() {
      if (this.isLocked()) {
         return Component.translatable("selectWorld.locked").withStyle(ChatFormatting.RED);
      }

      if (this.requiresManualConversion()) {
         return Component.translatable("selectWorld.conversion").withStyle(ChatFormatting.RED);
      }

      if (!this.isCompatible()) {
         return Component.translatable("selectWorld.incompatible.info", this.getWorldVersionName()).withStyle(ChatFormatting.RED);
      }

      MutableComponent local1_6_m42ca36ddeb9dcb8e = this.isHardcore()
         ? Component.empty().append(Component.translatable("gameMode.hardcore").withColor(-65536))
         : Component.translatable("gameMode." + this.getGameMode().getName());
      if (this.hasCommands()) {
         local1_6_m42ca36ddeb9dcb8e.append(", ").append(Component.translatable("selectWorld.commands"));
      }

      if (this.isExperimental()) {
         local1_6_m42ca36ddeb9dcb8e.append(", ").append(Component.translatable("selectWorld.experimental").withStyle(ChatFormatting.YELLOW));
      }

      MutableComponent local2_9_m42ca36ddeb9dcb8e = this.getWorldVersionName();
      MutableComponent local3_10_m42ca36ddeb9dcb8e = Component.literal(", ")
         .append(Component.translatable("selectWorld.version"))
         .append(CommonComponents.SPACE);
      if (this.shouldBackup()) {
         local3_10_m42ca36ddeb9dcb8e.append(local2_9_m42ca36ddeb9dcb8e.withStyle(this.isDowngrade() ? ChatFormatting.RED : ChatFormatting.ITALIC));
      } else {
         local3_10_m42ca36ddeb9dcb8e.append(local2_9_m42ca36ddeb9dcb8e);
      }

      local1_6_m42ca36ddeb9dcb8e.append(local3_10_m42ca36ddeb9dcb8e);
      return local1_6_m42ca36ddeb9dcb8e;
   }

   public boolean isLocked() {
      return this.locked;
   }

   public boolean isDisabled() {
      return !this.isLocked() && !this.requiresManualConversion() ? !this.isCompatible() : true;
   }

   public LevelSettings getSettings() {
      return this.settings;
   }

   public boolean primaryActionActive() {
      return !this.isDisabled();
   }

   public GameType getGameMode() {
      return this.settings.gameType();
   }

   public String getLevelId() {
      return this.levelId;
   }

   public enum BackupStatus {
      NONE(false, false, ""),
      DOWNGRADE(true, true, "downgrade"),
      UPGRADE_TO_SNAPSHOT(true, false, "snapshot");

      private final boolean shouldBackup;
      private final boolean severe;
      private final String translationKey;

      BackupStatus(boolean arg2_m92b15f5870541bad, boolean arg3_m92b15f5870541bad, String arg4_m92b15f5870541bad) {
         this.shouldBackup = arg2_m92b15f5870541bad;
         this.severe = arg3_m92b15f5870541bad;
         this.translationKey = arg4_m92b15f5870541bad;
      }

      public boolean shouldBackup() {
         return this.shouldBackup;
      }

      public boolean isSevere() {
         return this.severe;
      }

      public String getTranslationKey() {
         return this.translationKey;
      }
   }

   public static class CorruptedLevelSummary extends LevelSummary {
      private static final Component INFO = Component.translatable("recover_world.warning")
         .withStyle(arg0_me7acd34dfb69b9c8 -> arg0_me7acd34dfb69b9c8.withColor(-65536));
      private static final Component RECOVER = Component.translatable("recover_world.button");
      private final long lastPlayed;

      @Override
      public boolean canEdit() {
         return false;
      }

      @Override
      public boolean canUpload() {
         return false;
      }

      @Override
      public Component getInfo() {
         return INFO;
      }

      @Override
      public boolean canRecreate() {
         return false;
      }

      @Override
      public boolean isDisabled() {
         return false;
      }

      @Override
      public String getLevelName() {
         return this.getLevelId();
      }

      @Override
      public long getLastPlayed() {
         return this.lastPlayed;
      }

      @Override
      public Component primaryActionMessage() {
         return RECOVER;
      }

      public CorruptedLevelSummary(String arg0_m44e1edb90ec5950a, Path arg1_m44e1edb90ec5950a, long arg2_m44e1edb90ec5950a) {
         super(null, null, arg0_m44e1edb90ec5950a, false, false, false, arg1_m44e1edb90ec5950a);
         this.lastPlayed = arg2_m44e1edb90ec5950a;
      }

      @Override
      public boolean primaryActionActive() {
         return true;
      }
   }

   public static class SymlinkLevelSummary extends LevelSummary {
      private static final Component MORE_INFO_BUTTON = Component.translatable("symlink_warning.more_info");
      private static final Component INFO = Component.translatable("symlink_warning.title").withColor(-65536);

      @Override
      public boolean canRecreate() {
         return false;
      }

      @Override
      public boolean primaryActionActive() {
         return true;
      }

      @Override
      public String getLevelName() {
         return this.getLevelId();
      }

      @Override
      public boolean canUpload() {
         return false;
      }

      public SymlinkLevelSummary(String var1, Path var2) {
         super(null, null, var1, false, false, false, var2);
      }

      @Override
      public long getLastPlayed() {
         return -1L;
      }

      @Override
      public boolean canEdit() {
         return false;
      }

      @Override
      public boolean isDisabled() {
         return false;
      }

      @Override
      public Component getInfo() {
         return INFO;
      }

      @Override
      public Component primaryActionMessage() {
         return MORE_INFO_BUTTON;
      }
   }
}
