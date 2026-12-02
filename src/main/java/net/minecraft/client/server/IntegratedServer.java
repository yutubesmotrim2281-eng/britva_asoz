package net.minecraft.client.server;

import com.google.common.base.MoreObjects;
import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Path;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.SharedConstants;
import net.minecraft.SystemReport;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.Services;
import net.minecraft.server.WorldStem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.progress.ChunkProgressListenerFactory;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.stats.Stats;
import net.minecraft.util.ModCheck;
import net.minecraft.util.debugchart.LocalSampleLogger;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class IntegratedServer extends MinecraftServer {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int MIN_SIM_DISTANCE = 2;
   private final Minecraft minecraft;
   private boolean paused = true;
   private int publishedPort = -1;
   @Nullable
   private GameType publishedGameType;
   @Nullable
   private LanServerPinger lanPinger;
   @Nullable
   private UUID uuid;
   private int previousSimulationDistance = 0;

   @Override
   public boolean isSingleplayerOwner(GameProfile arg0_mb5e2de1e5622069d) {
      return this.getSingleplayerProfile() != null && arg0_mb5e2de1e5622069d.getName().equalsIgnoreCase(this.getSingleplayerProfile().getName());
   }

   @Override
   public boolean isPaused() {
      return this.paused;
   }

   @Override
   public void reportChunkLoadFailure(Throwable arg0_m23403a8c9473b76d, RegionStorageInfo arg1_m23403a8c9473b76d, ChunkPos arg2_m23403a8c9473b76d) {
      super.reportChunkLoadFailure(arg0_m23403a8c9473b76d, arg1_m23403a8c9473b76d, arg2_m23403a8c9473b76d);
      this.warnOnLowDiskSpace();
      this.minecraft.execute(() -> SystemToast.onChunkLoadFailure(this.minecraft, arg2_m23403a8c9473b76d));
   }

   @Override
   public boolean isEpollEnabled() {
      return false;
   }

   private void tickPaused() {
      for (ServerPlayer local2_2_m95c53ea6b87caa17 : this.getPlayerList().getPlayers()) {
         local2_2_m95c53ea6b87caa17.awardStat(Stats.TOTAL_WORLD_TIME);
      }
   }

   protected LocalSampleLogger getTickTimeLogger() {
      return this.minecraft.getDebugOverlay().getTickTimeLogger();
   }

   @Override
   public int getPort() {
      return this.publishedPort;
   }

   @Override
   public boolean shouldInformAdmins() {
      return true;
   }

   @Override
   public void halt(boolean arg0_m532182206c93618d) {
      this.executeBlocking(() -> {
         for (ServerPlayer local2_2_md343f4d4108daf43 : Lists.newArrayList(this.getPlayerList().getPlayers())) {
            if (!local2_2_md343f4d4108daf43.getUUID().equals(this.uuid)) {
               this.getPlayerList().remove(local2_2_md343f4d4108daf43);
            }
         }
      });
      super.halt(arg0_m532182206c93618d);
      if (this.lanPinger != null) {
         this.lanPinger.interrupt();
         this.lanPinger = null;
      }
   }

   public void setUUID(UUID arg0_m9814b5d454486701) {
      this.uuid = arg0_m9814b5d454486701;
   }

   @Override
   public void stopServer() {
      super.stopServer();
      if (this.lanPinger != null) {
         this.lanPinger.interrupt();
         this.lanPinger = null;
      }
   }

   @Override
   public void tickServer(BooleanSupplier arg0_mbbf31ecc8a88d9fc) {
      boolean local2_1_mbbf31ecc8a88d9fc = this.paused;
      this.paused = Minecraft.getInstance().isPaused();
      ProfilerFiller local3_2_mbbf31ecc8a88d9fc = Profiler.get();
      if (!local2_1_mbbf31ecc8a88d9fc && this.paused) {
         local3_2_mbbf31ecc8a88d9fc.push("autoSave");
         LOGGER.info("Saving and pausing game...");
         this.saveEverything(false, false, false);
         local3_2_mbbf31ecc8a88d9fc.pop();
      }

      boolean local4_6_mbbf31ecc8a88d9fc = Minecraft.getInstance().getConnection() != null;
      if (local4_6_mbbf31ecc8a88d9fc && this.paused) {
         this.tickPaused();
      } else {
         if (local2_1_mbbf31ecc8a88d9fc && !this.paused) {
            this.forceTimeSynchronization();
         }

         super.tickServer(arg0_mbbf31ecc8a88d9fc);
         int local5_9_mbbf31ecc8a88d9fc = Math.max(2, this.minecraft.options.renderDistance().get());
         if (local5_9_mbbf31ecc8a88d9fc != this.getPlayerList().getViewDistance()) {
            LOGGER.info("Changing view distance to {}, from {}", local5_9_mbbf31ecc8a88d9fc, this.getPlayerList().getViewDistance());
            this.getPlayerList().setViewDistance(local5_9_mbbf31ecc8a88d9fc);
         }

         int local6_11_mbbf31ecc8a88d9fc = Math.max(2, this.minecraft.options.simulationDistance().get());
         if (local6_11_mbbf31ecc8a88d9fc != this.previousSimulationDistance) {
            LOGGER.info("Changing simulation distance to {}, from {}", local6_11_mbbf31ecc8a88d9fc, this.previousSimulationDistance);
            this.getPlayerList().setSimulationDistance(local6_11_mbbf31ecc8a88d9fc);
            this.previousSimulationDistance = local6_11_mbbf31ecc8a88d9fc;
         }
      }
   }

   @Override
   public boolean shouldRconBroadcast() {
      return true;
   }

   @Override
   public boolean forceSynchronousWrites() {
      return this.minecraft.options.syncWrites;
   }

   @Override
   public int getScaledTrackingDistance(int arg0_m4cc05fc48a833513) {
      return (int)(this.minecraft.options.entityDistanceScaling().get() * arg0_m4cc05fc48a833513);
   }

   @Override
   public boolean isTickTimeLoggingEnabled() {
      return true;
   }

   @Override
   public void reportChunkSaveFailure(Throwable arg0_m81c55da28ebc726f, RegionStorageInfo arg1_m81c55da28ebc726f, ChunkPos arg2_m81c55da28ebc726f) {
      super.reportChunkSaveFailure(arg0_m81c55da28ebc726f, arg1_m81c55da28ebc726f, arg2_m81c55da28ebc726f);
      this.warnOnLowDiskSpace();
      this.minecraft.execute(() -> SystemToast.onChunkSaveFailure(this.minecraft, arg2_m81c55da28ebc726f));
   }

   @Override
   public void setDefaultGameType(GameType arg0_meb7c824c01d5aa3f) {
      super.setDefaultGameType(arg0_meb7c824c01d5aa3f);
      this.publishedGameType = null;
   }

   @Override
   public boolean publishServer(@Nullable GameType arg0_m0204905b8bc45887, boolean arg1_m0204905b8bc45887, int arg2_m0204905b8bc45887) {
      try {
         this.minecraft.prepareForMultiplayer();
         this.minecraft.getConnection().prepareKeyPair();
         this.getConnection().startTcpServerListener(null, arg2_m0204905b8bc45887);
         LOGGER.info("Started serving on {}", arg2_m0204905b8bc45887);
         this.publishedPort = arg2_m0204905b8bc45887;
         this.lanPinger = new LanServerPinger(this.getMotd(), arg2_m0204905b8bc45887 + "");
         this.lanPinger.start();
         this.publishedGameType = arg0_m0204905b8bc45887;
         this.getPlayerList().setAllowCommandsForAllPlayers(arg1_m0204905b8bc45887);
         int local4_1_m0204905b8bc45887 = this.getProfilePermissions(this.minecraft.player.getGameProfile());
         this.minecraft.player.setPermissionLevel(local4_1_m0204905b8bc45887);

         for (ServerPlayer local6_3_m0204905b8bc45887 : this.getPlayerList().getPlayers()) {
            this.getCommands().sendCommands(local6_3_m0204905b8bc45887);
         }

         return true;
      } catch (IOException local4_8_m0204905b8bc45887) {
         return false;
      }
   }

   @Override
   public int getOperatorUserPermissionLevel() {
      return 2;
   }

   @Override
   public SystemReport fillServerSystemReport(SystemReport arg0_mdc9440e02199d338) {
      arg0_mdc9440e02199d338.setDetail("Type", "Integrated Server (map_client.txt)");
      arg0_mdc9440e02199d338.setDetail("Is Modded", () -> this.getModdedStatus().fullDescription());
      arg0_mdc9440e02199d338.setDetail("Launched Version", this.minecraft::getLaunchedVersion);
      return arg0_mdc9440e02199d338;
   }

   @Nullable
   @Override
   public GameType getForcedGameType() {
      return this.isPublished() && !this.isHardcore() ? MoreObjects.firstNonNull(this.publishedGameType, this.worldData.getGameType()) : null;
   }

   @Override
   public boolean isCommandBlockEnabled() {
      return true;
   }

   public IntegratedServer(
      Thread arg0_m0382a2411338a905,
      Minecraft arg1_m0382a2411338a905,
      LevelStorageSource.LevelStorageAccess arg2_m0382a2411338a905,
      PackRepository arg3_m0382a2411338a905,
      WorldStem arg4_m0382a2411338a905,
      Services arg5_m0382a2411338a905,
      ChunkProgressListenerFactory arg6_m0382a2411338a905
   ) {
      super(
         arg0_m0382a2411338a905,
         arg2_m0382a2411338a905,
         arg3_m0382a2411338a905,
         arg4_m0382a2411338a905,
         arg1_m0382a2411338a905.getProxy(),
         arg1_m0382a2411338a905.getFixerUpper(),
         arg5_m0382a2411338a905,
         arg6_m0382a2411338a905
      );
      this.setSingleplayerProfile(arg1_m0382a2411338a905.getGameProfile());
      this.setDemo(arg1_m0382a2411338a905.isDemo());
      this.setPlayerList(new IntegratedPlayerList(this, this.registries(), this.playerDataStorage));
      this.minecraft = arg1_m0382a2411338a905;
   }

   @Override
   public int getFunctionCompilationLevel() {
      return 2;
   }

   @Override
   public boolean initServer() {
      LOGGER.info("Starting integrated minecraft server version {}", SharedConstants.getCurrentVersion().getName());
      this.setUsesAuthentication(true);
      this.setPvpAllowed(true);
      this.setFlightAllowed(true);
      this.initializeKeyPair();
      this.loadLevel();
      GameProfile local1_1_m2d90fc91aaebdc68 = this.getSingleplayerProfile();
      String local2_2_m2d90fc91aaebdc68 = this.getWorldData().getLevelName();
      this.setMotd(local1_1_m2d90fc91aaebdc68 != null ? local1_1_m2d90fc91aaebdc68.getName() + " - " + local2_2_m2d90fc91aaebdc68 : local2_2_m2d90fc91aaebdc68);
      return true;
   }

   @Override
   public boolean isPublished() {
      return this.publishedPort > -1;
   }

   @Override
   public ModCheck getModdedStatus() {
      return Minecraft.checkModStatus().merge(super.getModdedStatus());
   }

   @Override
   public boolean isDedicatedServer() {
      return false;
   }

   private void warnOnLowDiskSpace() {
      if (this.storageSource.checkForLowDiskSpace()) {
         this.minecraft.execute(() -> SystemToast.onLowDiskSpace(this.minecraft));
      }
   }

   @Override
   public void onServerCrash(CrashReport arg0_m2a84475fdab068f9) {
      this.minecraft.delayCrashRaw(arg0_m2a84475fdab068f9);
   }

   @Override
   public boolean saveEverything(boolean arg0_m265ecbb6b6ea79da, boolean arg1_m265ecbb6b6ea79da, boolean arg2_m265ecbb6b6ea79da) {
      boolean local4_1_m265ecbb6b6ea79da = super.saveEverything(arg0_m265ecbb6b6ea79da, arg1_m265ecbb6b6ea79da, arg2_m265ecbb6b6ea79da);
      this.warnOnLowDiskSpace();
      return local4_1_m265ecbb6b6ea79da;
   }

   @Override
   public Path getServerDirectory() {
      return this.minecraft.gameDirectory.toPath();
   }

   @Override
   public int getRateLimitPacketsPerSecond() {
      return 0;
   }
}
