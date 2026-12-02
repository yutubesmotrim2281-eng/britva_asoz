package net.minecraft.client.gui.components;

import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.mojang.datafixers.DataFixUtils;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.LongSets;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.ClientBrandRetriever;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.debugchart.BandwidthDebugChart;
import net.minecraft.client.gui.components.debugchart.FpsDebugChart;
import net.minecraft.client.gui.components.debugchart.PingDebugChart;
import net.minecraft.client.gui.components.debugchart.ProfilerPieChart;
import net.minecraft.client.gui.components.debugchart.TpsDebugChart;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.Connection;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.ServerTickRateManager;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.debugchart.LocalSampleLogger;
import net.minecraft.util.debugchart.RemoteDebugSampleType;
import net.minecraft.util.debugchart.TpsDebugDimensions;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.profiling.Zone;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.TickRateManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.blaze3d.platform.GlUtil;

@OnlyIn(Dist.CLIENT)
public class DebugScreenOverlay {
   private static final int COLOR_GREY = 14737632;
   private static final int MARGIN_RIGHT = 2;
   private static final int MARGIN_LEFT = 2;
   private static final int MARGIN_TOP = 2;
   private static final Map<Heightmap.Types, String> HEIGHTMAP_NAMES = Util.make(new EnumMap<>(Heightmap.Types.class), arg0_m7c1847d2a92174db -> {
      arg0_m7c1847d2a92174db.put(Heightmap.Types.WORLD_SURFACE_WG, "SW");
      arg0_m7c1847d2a92174db.put(Heightmap.Types.WORLD_SURFACE, "S");
      arg0_m7c1847d2a92174db.put(Heightmap.Types.OCEAN_FLOOR_WG, "OW");
      arg0_m7c1847d2a92174db.put(Heightmap.Types.OCEAN_FLOOR, "O");
      arg0_m7c1847d2a92174db.put(Heightmap.Types.MOTION_BLOCKING, "M");
      arg0_m7c1847d2a92174db.put(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, "ML");
   });
   private final Minecraft minecraft;
   private final DebugScreenOverlay.AllocationRateCalculator allocationRateCalculator;
   private final Font font;
   private HitResult block;
   private HitResult liquid;
   @Nullable
   private ChunkPos lastPos;
   @Nullable
   private LevelChunk clientChunk;
   @Nullable
   private CompletableFuture<LevelChunk> serverChunk;
   private boolean renderDebug;
   private boolean renderProfilerChart;
   private boolean renderFpsCharts;
   private boolean renderNetworkCharts;
   private final LocalSampleLogger frameTimeLogger = new LocalSampleLogger(1);
   private final LocalSampleLogger tickTimeLogger = new LocalSampleLogger(TpsDebugDimensions.values().length);
   private final LocalSampleLogger pingLogger = new LocalSampleLogger(1);
   private final LocalSampleLogger bandwidthLogger = new LocalSampleLogger(1);
   private final Map<RemoteDebugSampleType, LocalSampleLogger> remoteSupportingLoggers = Map.of(RemoteDebugSampleType.TICK_TIME, this.tickTimeLogger);
   private final FpsDebugChart fpsChart;
   private final TpsDebugChart tpsChart;
   private final PingDebugChart pingChart;
   private final BandwidthDebugChart bandwidthChart;
   private final ProfilerPieChart profilerPieChart;

   public void toggleNetworkCharts() {
      this.renderNetworkCharts = !this.renderDebug || !this.renderNetworkCharts;
      if (this.renderNetworkCharts) {
         this.renderDebug = true;
         this.renderFpsCharts = false;
      }
   }

   protected List<String> getGameInformation() {
      IntegratedServer local1_1_m385d8bda17176a12 = this.minecraft.getSingleplayerServer();
      ClientPacketListener local2_2_m385d8bda17176a12 = this.minecraft.getConnection();
      Connection local3_3_m385d8bda17176a12 = local2_2_m385d8bda17176a12.getConnection();
      float local4_4_m385d8bda17176a12 = local3_3_m385d8bda17176a12.getAverageSentPackets();
      float local5_5_m385d8bda17176a12 = local3_3_m385d8bda17176a12.getAverageReceivedPackets();
      TickRateManager local6_6_m385d8bda17176a12 = this.getLevel().tickRateManager();
      String local7_7_m385d8bda17176a12;
      if (local6_6_m385d8bda17176a12.isSteppingForward()) {
         local7_7_m385d8bda17176a12 = " (frozen - stepping)";
      } else if (local6_6_m385d8bda17176a12.isFrozen()) {
         local7_7_m385d8bda17176a12 = " (frozen)";
      } else {
         local7_7_m385d8bda17176a12 = "";
      }

      String local8_18_m385d8bda17176a12;
      if (local1_1_m385d8bda17176a12 != null) {
         ServerTickRateManager local9_12_m385d8bda17176a12 = local1_1_m385d8bda17176a12.tickRateManager();
         boolean local10_13_m385d8bda17176a12 = local9_12_m385d8bda17176a12.isSprinting();
         if (local10_13_m385d8bda17176a12) {
            local7_7_m385d8bda17176a12 = " (sprinting)";
         }

         String local11_17_m385d8bda17176a12 = local10_13_m385d8bda17176a12
            ? "-"
            : String.format(Locale.ROOT, "%.1f", local6_6_m385d8bda17176a12.millisecondsPerTick());
         local8_18_m385d8bda17176a12 = String.format(
            Locale.ROOT,
            "Integrated server @ %.1f/%s ms%s, %.0f tx, %.0f rx",
            local1_1_m385d8bda17176a12.getCurrentSmoothedTickTime(),
            local11_17_m385d8bda17176a12,
            local7_7_m385d8bda17176a12,
            local4_4_m385d8bda17176a12,
            local5_5_m385d8bda17176a12
         );
      } else {
         local8_18_m385d8bda17176a12 = String.format(
            Locale.ROOT,
            "\"%s\" server%s, %.0f tx, %.0f rx",
            local2_2_m385d8bda17176a12.serverBrand(),
            local7_7_m385d8bda17176a12,
            local4_4_m385d8bda17176a12,
            local5_5_m385d8bda17176a12
         );
      }

      BlockPos local9_21_m385d8bda17176a12 = this.minecraft.getCameraEntity().blockPosition();
      if (this.minecraft.showOnlyReducedInfo()) {
         return Lists.newArrayList(
            "Minecraft "
               + SharedConstants.getCurrentVersion().getName()
               + " ("
               + this.minecraft.getLaunchedVersion()
               + "/"
               + ClientBrandRetriever.getClientModName()
               + ")",
            this.minecraft.fpsString,
            local8_18_m385d8bda17176a12,
            this.minecraft.levelRenderer.getSectionStatistics(),
            this.minecraft.levelRenderer.getEntityStatistics(),
            "P: " + this.minecraft.particleEngine.countParticles() + ". T: " + this.minecraft.level.getEntityCount(),
            this.minecraft.level.gatherChunkSourceStats(),
            "",
            String.format(
               Locale.ROOT,
               "Chunk-relative: %d %d %d",
               local9_21_m385d8bda17176a12.getX() & 15,
               local9_21_m385d8bda17176a12.getY() & 15,
               local9_21_m385d8bda17176a12.getZ() & 15
            )
         );
      }

      Entity local10_23_m385d8bda17176a12 = this.minecraft.getCameraEntity();
      Direction local11_24_m385d8bda17176a12 = local10_23_m385d8bda17176a12.getDirection();

      String local12_31_m385d8bda17176a12 = switch (local11_24_m385d8bda17176a12) {
         case NORTH -> "Towards negative Z";
         case SOUTH -> "Towards positive Z";
         case WEST -> "Towards negative X";
         case EAST -> "Towards positive X";
         default -> "Invalid";
      };
      ChunkPos local13_32_m385d8bda17176a12 = new ChunkPos(local9_21_m385d8bda17176a12);
      if (!Objects.equals(this.lastPos, local13_32_m385d8bda17176a12)) {
         this.lastPos = local13_32_m385d8bda17176a12;
         this.clearChunkCache();
      }

      Level local14_34_m385d8bda17176a12 = this.getLevel();
      LongSet local15_37_m385d8bda17176a12 = local14_34_m385d8bda17176a12 instanceof ServerLevel
         ? ((ServerLevel)local14_34_m385d8bda17176a12).getForcedChunks()
         : LongSets.EMPTY_SET;
      List<String> local16_40_m385d8bda17176a12 = Lists.newArrayList(
         "Minecraft "
            + SharedConstants.getCurrentVersion().getName()
            + " ("
            + this.minecraft.getLaunchedVersion()
            + "/"
            + ClientBrandRetriever.getClientModName()
            + ("release".equalsIgnoreCase(this.minecraft.getVersionType()) ? "" : "/" + this.minecraft.getVersionType())
            + ")",
         this.minecraft.fpsString,
         local8_18_m385d8bda17176a12,
         this.minecraft.levelRenderer.getSectionStatistics(),
         this.minecraft.levelRenderer.getEntityStatistics(),
         "P: " + this.minecraft.particleEngine.countParticles() + ". T: " + this.minecraft.level.getEntityCount(),
         this.minecraft.level.gatherChunkSourceStats()
      );
      String local17_41_m385d8bda17176a12 = this.getServerChunkStats();
      if (local17_41_m385d8bda17176a12 != null) {
         local16_40_m385d8bda17176a12.add(local17_41_m385d8bda17176a12);
      }

      local16_40_m385d8bda17176a12.add(this.minecraft.level.dimension().location() + " FC: " + local15_37_m385d8bda17176a12.size());
      local16_40_m385d8bda17176a12.add("");
      local16_40_m385d8bda17176a12.add(
         String.format(
            Locale.ROOT,
            "XYZ: %.3f / %.5f / %.3f",
            this.minecraft.getCameraEntity().getX(),
            this.minecraft.getCameraEntity().getY(),
            this.minecraft.getCameraEntity().getZ()
         )
      );
      local16_40_m385d8bda17176a12.add(
         String.format(
            Locale.ROOT,
            "Block: %d %d %d [%d %d %d]",
            local9_21_m385d8bda17176a12.getX(),
            local9_21_m385d8bda17176a12.getY(),
            local9_21_m385d8bda17176a12.getZ(),
            local9_21_m385d8bda17176a12.getX() & 15,
            local9_21_m385d8bda17176a12.getY() & 15,
            local9_21_m385d8bda17176a12.getZ() & 15
         )
      );
      local16_40_m385d8bda17176a12.add(
         String.format(
            Locale.ROOT,
            "Chunk: %d %d %d [%d %d in r.%d.%d.mca]",
            local13_32_m385d8bda17176a12.x,
            SectionPos.blockToSectionCoord(local9_21_m385d8bda17176a12.getY()),
            local13_32_m385d8bda17176a12.z,
            local13_32_m385d8bda17176a12.getRegionLocalX(),
            local13_32_m385d8bda17176a12.getRegionLocalZ(),
            local13_32_m385d8bda17176a12.getRegionX(),
            local13_32_m385d8bda17176a12.getRegionZ()
         )
      );
      local16_40_m385d8bda17176a12.add(
         String.format(
            Locale.ROOT,
            "Facing: %s (%s) (%.1f / %.1f)",
            local11_24_m385d8bda17176a12,
            local12_31_m385d8bda17176a12,
            Mth.wrapDegrees(local10_23_m385d8bda17176a12.getYRot()),
            Mth.wrapDegrees(local10_23_m385d8bda17176a12.getXRot())
         )
      );
      LevelChunk local18_43_m385d8bda17176a12 = this.getClientChunk();
      if (local18_43_m385d8bda17176a12.isEmpty()) {
         local16_40_m385d8bda17176a12.add("Waiting for chunk...");
      } else {
         int local19_45_m385d8bda17176a12 = this.minecraft.level.getChunkSource().getLightEngine().getRawBrightness(local9_21_m385d8bda17176a12, 0);
         int local20_46_m385d8bda17176a12 = this.minecraft.level.getBrightness(LightLayer.SKY, local9_21_m385d8bda17176a12);
         int local21_47_m385d8bda17176a12 = this.minecraft.level.getBrightness(LightLayer.BLOCK, local9_21_m385d8bda17176a12);
         local16_40_m385d8bda17176a12.add(
            "Client Light: " + local19_45_m385d8bda17176a12 + " (" + local20_46_m385d8bda17176a12 + " sky, " + local21_47_m385d8bda17176a12 + " block)"
         );
         LevelChunk local22_48_m385d8bda17176a12 = this.getServerChunk();
         StringBuilder local23_49_m385d8bda17176a12 = new StringBuilder("CH");

         for (Heightmap.Types local27_51_m385d8bda17176a12 : Heightmap.Types.values()) {
            if (local27_51_m385d8bda17176a12.sendToClient()) {
               local23_49_m385d8bda17176a12.append(" ")
                  .append(HEIGHTMAP_NAMES.get(local27_51_m385d8bda17176a12))
                  .append(": ")
                  .append(
                     local18_43_m385d8bda17176a12.getHeight(
                        local27_51_m385d8bda17176a12, local9_21_m385d8bda17176a12.getX(), local9_21_m385d8bda17176a12.getZ()
                     )
                  );
            }
         }

         local16_40_m385d8bda17176a12.add(local23_49_m385d8bda17176a12.toString());
         local23_49_m385d8bda17176a12.setLength(0);
         local23_49_m385d8bda17176a12.append("SH");

         for (Heightmap.Types local27_55_m385d8bda17176a12 : Heightmap.Types.values()) {
            if (local27_55_m385d8bda17176a12.keepAfterWorldgen()) {
               local23_49_m385d8bda17176a12.append(" ").append(HEIGHTMAP_NAMES.get(local27_55_m385d8bda17176a12)).append(": ");
               if (local22_48_m385d8bda17176a12 != null) {
                  local23_49_m385d8bda17176a12.append(
                     local22_48_m385d8bda17176a12.getHeight(
                        local27_55_m385d8bda17176a12, local9_21_m385d8bda17176a12.getX(), local9_21_m385d8bda17176a12.getZ()
                     )
                  );
               } else {
                  local23_49_m385d8bda17176a12.append("??");
               }
            }
         }

         local16_40_m385d8bda17176a12.add(local23_49_m385d8bda17176a12.toString());
         if (this.minecraft.level.isInsideBuildHeight(local9_21_m385d8bda17176a12.getY())) {
            local16_40_m385d8bda17176a12.add("Biome: " + printBiome(this.minecraft.level.getBiome(local9_21_m385d8bda17176a12)));
            if (local22_48_m385d8bda17176a12 != null) {
               float local24_59_m385d8bda17176a12 = local14_34_m385d8bda17176a12.getMoonBrightness();
               long local25_60_m385d8bda17176a12 = local22_48_m385d8bda17176a12.getInhabitedTime();
               DifficultyInstance local27_61_m385d8bda17176a12 = new DifficultyInstance(
                  local14_34_m385d8bda17176a12.getDifficulty(),
                  local14_34_m385d8bda17176a12.getDayTime(),
                  local25_60_m385d8bda17176a12,
                  local24_59_m385d8bda17176a12
               );
               local16_40_m385d8bda17176a12.add(
                  String.format(
                     Locale.ROOT,
                     "Local Difficulty: %.2f // %.2f (Day %d)",
                     local27_61_m385d8bda17176a12.getEffectiveDifficulty(),
                     local27_61_m385d8bda17176a12.getSpecialMultiplier(),
                     this.minecraft.level.getDayTime() / 24000L
                  )
               );
            } else {
               local16_40_m385d8bda17176a12.add("Local Difficulty: ??");
            }
         }

         if (local22_48_m385d8bda17176a12 != null && local22_48_m385d8bda17176a12.isOldNoiseGeneration()) {
            local16_40_m385d8bda17176a12.add("Blending: Old");
         }
      }

      ServerLevel local19_66_m385d8bda17176a12 = this.getServerLevel();
      if (local19_66_m385d8bda17176a12 != null) {
         ServerChunkCache local20_67_m385d8bda17176a12 = local19_66_m385d8bda17176a12.getChunkSource();
         ChunkGenerator local21_68_m385d8bda17176a12 = local20_67_m385d8bda17176a12.getGenerator();
         RandomState local22_69_m385d8bda17176a12 = local20_67_m385d8bda17176a12.randomState();
         local21_68_m385d8bda17176a12.addDebugScreenInfo(local16_40_m385d8bda17176a12, local22_69_m385d8bda17176a12, local9_21_m385d8bda17176a12);
         Climate.Sampler local23_70_m385d8bda17176a12 = local22_69_m385d8bda17176a12.sampler();
         BiomeSource local24_71_m385d8bda17176a12 = local21_68_m385d8bda17176a12.getBiomeSource();
         local24_71_m385d8bda17176a12.addDebugInfo(local16_40_m385d8bda17176a12, local9_21_m385d8bda17176a12, local23_70_m385d8bda17176a12);
         NaturalSpawner.SpawnState local25_72_m385d8bda17176a12 = local20_67_m385d8bda17176a12.getLastSpawnState();
         if (local25_72_m385d8bda17176a12 != null) {
            Object2IntMap<MobCategory> local26_73_m385d8bda17176a12 = local25_72_m385d8bda17176a12.getMobCategoryCounts();
            int local27_74_m385d8bda17176a12 = local25_72_m385d8bda17176a12.getSpawnableChunkCount();
            local16_40_m385d8bda17176a12.add(
               "SC: "
                  + local27_74_m385d8bda17176a12
                  + ", "
                  + Stream.of(MobCategory.values())
                     .map(
                        arg1_mc19a76c43ec8afc0 -> Character.toUpperCase(arg1_mc19a76c43ec8afc0.getName().charAt(0))
                           + ": "
                           + local26_73_m385d8bda17176a12.getInt(arg1_mc19a76c43ec8afc0)
                     )
                     .collect(Collectors.joining(", "))
            );
         } else {
            local16_40_m385d8bda17176a12.add("SC: N/A");
         }
      }

      ResourceLocation local20_78_m385d8bda17176a12 = this.minecraft.gameRenderer.currentPostEffect();
      if (local20_78_m385d8bda17176a12 != null) {
         local16_40_m385d8bda17176a12.add("Post: " + local20_78_m385d8bda17176a12);
      }

      local16_40_m385d8bda17176a12.add(
         this.minecraft.getSoundManager().getDebugString()
            + String.format(Locale.ROOT, " (Mood %d%%)", Math.round(this.minecraft.player.getCurrentMood() * 100.0F))
      );
      return local16_40_m385d8bda17176a12;
   }

   public DebugScreenOverlay(Minecraft arg0_m09188d4e4208753d) {
      this.minecraft = arg0_m09188d4e4208753d;
      this.allocationRateCalculator = new DebugScreenOverlay.AllocationRateCalculator();
      this.font = arg0_m09188d4e4208753d.font;
      this.fpsChart = new FpsDebugChart(this.font, this.frameTimeLogger);
      this.tpsChart = new TpsDebugChart(this.font, this.tickTimeLogger, () -> arg0_m09188d4e4208753d.level.tickRateManager().millisecondsPerTick());
      this.pingChart = new PingDebugChart(this.font, this.pingLogger);
      this.bandwidthChart = new BandwidthDebugChart(this.font, this.bandwidthLogger);
      this.profilerPieChart = new ProfilerPieChart(this.font);
   }

   public void toggleFpsCharts() {
      this.renderFpsCharts = !this.renderDebug || !this.renderFpsCharts;
      if (this.renderFpsCharts) {
         this.renderDebug = true;
         this.renderNetworkCharts = false;
      }
   }

   private LevelChunk getClientChunk() {
      if (this.clientChunk == null) {
         this.clientChunk = this.minecraft.level.getChunk(this.lastPos.x, this.lastPos.z);
      }

      return this.clientChunk;
   }

   protected void drawSystemInformation(GuiGraphics arg0_m26f7b8d754fd1b1d) {
      List<String> local2_1_m26f7b8d754fd1b1d = this.getSystemInformation();
      this.renderLines(arg0_m26f7b8d754fd1b1d, local2_1_m26f7b8d754fd1b1d, false);
   }

   public boolean showProfilerChart() {
      return this.showDebugScreen() && this.renderProfilerChart;
   }

   public boolean showFpsCharts() {
      return this.showDebugScreen() && this.renderFpsCharts;
   }

   @Nullable
   private String getServerChunkStats() {
      ServerLevel local1_1_m2de3820597e1f0d0 = this.getServerLevel();
      return local1_1_m2de3820597e1f0d0 != null ? local1_1_m2de3820597e1f0d0.gatherChunkSourceStats() : null;
   }

   public void logFrameDuration(long arg0_mdd238f5afae40395) {
      this.frameTimeLogger.logSample(arg0_mdd238f5afae40395);
   }

   private static String printBiome(Holder<Biome> arg0_mfc4c5da5be28a8ec) {
      return arg0_mfc4c5da5be28a8ec.unwrap()
         .map(arg0_mdcdc1a992aeb3a12 -> arg0_mdcdc1a992aeb3a12.location().toString(), arg0_m192690c84aa8dd4d -> "[unregistered " + arg0_m192690c84aa8dd4d + "]");
   }

   @Nullable
   private ServerLevel getServerLevel() {
      IntegratedServer local1_1_m56f1d130b16e4e96 = this.minecraft.getSingleplayerServer();
      return local1_1_m56f1d130b16e4e96 != null ? local1_1_m56f1d130b16e4e96.getLevel(this.minecraft.level.dimension()) : null;
   }

   public ProfilerPieChart getProfilerPieChart() {
      return this.profilerPieChart;
   }

   public LocalSampleLogger getBandwidthLogger() {
      return this.bandwidthLogger;
   }

   protected void drawGameInformation(GuiGraphics arg0_md1e36708a54cb128) {
      List<String> local2_1_md1e36708a54cb128 = this.getGameInformation();
      local2_1_md1e36708a54cb128.add("");
      boolean local3_4_md1e36708a54cb128 = this.minecraft.getSingleplayerServer() != null;
      local2_1_md1e36708a54cb128.add(
         "Debug charts: [F3+1] Profiler "
            + (this.renderProfilerChart ? "visible" : "hidden")
            + "; [F3+2] "
            + (local3_4_md1e36708a54cb128 ? "FPS + TPS " : "FPS ")
            + (this.renderFpsCharts ? "visible" : "hidden")
            + "; [F3+3] "
            + (!this.minecraft.isLocalServer() ? "Bandwidth + Ping" : "Ping")
            + (this.renderNetworkCharts ? " visible" : " hidden")
      );
      local2_1_md1e36708a54cb128.add("For help: press F3 + Q");
      this.renderLines(arg0_md1e36708a54cb128, local2_1_md1e36708a54cb128, true);
   }

   public void toggleOverlay() {
      this.renderDebug = !this.renderDebug;
   }

   protected List<String> getSystemInformation() {
      long local1_1_mee9887bcc680dde2 = Runtime.getRuntime().maxMemory();
      long local3_2_mee9887bcc680dde2 = Runtime.getRuntime().totalMemory();
      long local5_3_mee9887bcc680dde2 = Runtime.getRuntime().freeMemory();
      long local7_4_mee9887bcc680dde2 = local3_2_mee9887bcc680dde2 - local5_3_mee9887bcc680dde2;
      List<String> local9_5_mee9887bcc680dde2 = Lists.newArrayList(
         String.format(Locale.ROOT, "Java: %s", System.getProperty("java.version")),
         String.format(
            Locale.ROOT,
            "Mem: %2d%% %03d/%03dMB",
            local7_4_mee9887bcc680dde2 * 100L / local1_1_mee9887bcc680dde2,
            bytesToMegabytes(local7_4_mee9887bcc680dde2),
            bytesToMegabytes(local1_1_mee9887bcc680dde2)
         ),
         String.format(
            Locale.ROOT, "Allocation rate: %03dMB/s", bytesToMegabytes(this.allocationRateCalculator.bytesAllocatedPerSecond(local7_4_mee9887bcc680dde2))
         ),
         String.format(
            Locale.ROOT,
            "Allocated: %2d%% %03dMB",
            local3_2_mee9887bcc680dde2 * 100L / local1_1_mee9887bcc680dde2,
            bytesToMegabytes(local3_2_mee9887bcc680dde2)
         ),
         "",
         String.format(Locale.ROOT, "CPU: %s", com.mojang.blaze3d.platform.GlUtil.getCpuInfo()),
         "",
         String.format(
            Locale.ROOT,
            "Display: %dx%d (%s)",
            Minecraft.getInstance().getWindow().getWidth(),
            Minecraft.getInstance().getWindow().getHeight(),
            com.mojang.blaze3d.platform.GlUtil.getVendor()
         ),
         com.mojang.blaze3d.platform.GlUtil.getRenderer(),
         com.mojang.blaze3d.platform.GlUtil.getOpenGLVersion()
      );
      if (this.minecraft.showOnlyReducedInfo()) {
         return local9_5_mee9887bcc680dde2;
      }

      if (this.block.getType() == HitResult.Type.BLOCK) {
         BlockPos local10_7_mee9887bcc680dde2 = ((BlockHitResult)this.block).getBlockPos();
         BlockState local11_8_mee9887bcc680dde2 = this.minecraft.level.getBlockState(local10_7_mee9887bcc680dde2);
         local9_5_mee9887bcc680dde2.add("");
         local9_5_mee9887bcc680dde2.add(
            ChatFormatting.UNDERLINE
               + "Targeted Block: "
               + local10_7_mee9887bcc680dde2.getX()
               + ", "
               + local10_7_mee9887bcc680dde2.getY()
               + ", "
               + local10_7_mee9887bcc680dde2.getZ()
         );
         local9_5_mee9887bcc680dde2.add(String.valueOf(BuiltInRegistries.BLOCK.getKey(local11_8_mee9887bcc680dde2.getBlock())));

         for (Entry<Property<?>, Comparable<?>> local13_10_mee9887bcc680dde2 : local11_8_mee9887bcc680dde2.getValues().entrySet()) {
            local9_5_mee9887bcc680dde2.add(this.getPropertyValueString(local13_10_mee9887bcc680dde2));
         }

         local11_8_mee9887bcc680dde2.getTags().map(arg0_m918a3e8d4ecde9df -> "#" + arg0_m918a3e8d4ecde9df.location()).forEach(local9_5_mee9887bcc680dde2::add);
      }

      if (this.liquid.getType() == HitResult.Type.BLOCK) {
         BlockPos local10_14_mee9887bcc680dde2 = ((BlockHitResult)this.liquid).getBlockPos();
         FluidState local11_15_mee9887bcc680dde2 = this.minecraft.level.getFluidState(local10_14_mee9887bcc680dde2);
         local9_5_mee9887bcc680dde2.add("");
         local9_5_mee9887bcc680dde2.add(
            ChatFormatting.UNDERLINE
               + "Targeted Fluid: "
               + local10_14_mee9887bcc680dde2.getX()
               + ", "
               + local10_14_mee9887bcc680dde2.getY()
               + ", "
               + local10_14_mee9887bcc680dde2.getZ()
         );
         local9_5_mee9887bcc680dde2.add(String.valueOf(BuiltInRegistries.FLUID.getKey(local11_15_mee9887bcc680dde2.getType())));

         for (Entry<Property<?>, Comparable<?>> local13_17_mee9887bcc680dde2 : local11_15_mee9887bcc680dde2.getValues().entrySet()) {
            local9_5_mee9887bcc680dde2.add(this.getPropertyValueString(local13_17_mee9887bcc680dde2));
         }

         local11_15_mee9887bcc680dde2.getTags().map(arg0_m6dc9e2b7d5578d2d -> "#" + arg0_m6dc9e2b7d5578d2d.location()).forEach(local9_5_mee9887bcc680dde2::add);
      }

      Entity local10_21_mee9887bcc680dde2 = this.minecraft.crosshairPickEntity;
      if (local10_21_mee9887bcc680dde2 != null) {
         local9_5_mee9887bcc680dde2.add("");
         local9_5_mee9887bcc680dde2.add(ChatFormatting.UNDERLINE + "Targeted Entity");
         local9_5_mee9887bcc680dde2.add(String.valueOf(BuiltInRegistries.ENTITY_TYPE.getKey(local10_21_mee9887bcc680dde2.getType())));
      }

      return local9_5_mee9887bcc680dde2;
   }

   public void toggleProfilerChart() {
      this.renderProfilerChart = !this.renderDebug || !this.renderProfilerChart;
      if (this.renderProfilerChart) {
         this.renderDebug = true;
      }
   }

   private void renderLines(GuiGraphics arg0_m882baec54a07aae5, List<String> arg1_m882baec54a07aae5, boolean arg2_m882baec54a07aae5) {
      int local4_1_m882baec54a07aae5 = 9;

      for (int local5_2_m882baec54a07aae5 = 0; local5_2_m882baec54a07aae5 < arg1_m882baec54a07aae5.size(); local5_2_m882baec54a07aae5++) {
         String local6_3_m882baec54a07aae5 = arg1_m882baec54a07aae5.get(local5_2_m882baec54a07aae5);
         if (!Strings.isNullOrEmpty(local6_3_m882baec54a07aae5)) {
            int local7_4_m882baec54a07aae5 = this.font.width(local6_3_m882baec54a07aae5);
            int local8_7_m882baec54a07aae5 = arg2_m882baec54a07aae5 ? 2 : arg0_m882baec54a07aae5.guiWidth() - 2 - local7_4_m882baec54a07aae5;
            int local9_8_m882baec54a07aae5 = 2 + local4_1_m882baec54a07aae5 * local5_2_m882baec54a07aae5;
            arg0_m882baec54a07aae5.fill(
               local8_7_m882baec54a07aae5 - 1,
               local9_8_m882baec54a07aae5 - 1,
               local8_7_m882baec54a07aae5 + local7_4_m882baec54a07aae5 + 1,
               local9_8_m882baec54a07aae5 + local4_1_m882baec54a07aae5 - 1,
               -1873784752
            );
         }
      }

      for (int local5_11_m882baec54a07aae5 = 0; local5_11_m882baec54a07aae5 < arg1_m882baec54a07aae5.size(); local5_11_m882baec54a07aae5++) {
         String local6_12_m882baec54a07aae5 = arg1_m882baec54a07aae5.get(local5_11_m882baec54a07aae5);
         if (!Strings.isNullOrEmpty(local6_12_m882baec54a07aae5)) {
            int local7_13_m882baec54a07aae5 = this.font.width(local6_12_m882baec54a07aae5);
            int local8_16_m882baec54a07aae5 = arg2_m882baec54a07aae5 ? 2 : arg0_m882baec54a07aae5.guiWidth() - 2 - local7_13_m882baec54a07aae5;
            int local9_17_m882baec54a07aae5 = 2 + local4_1_m882baec54a07aae5 * local5_11_m882baec54a07aae5;
            arg0_m882baec54a07aae5.drawString(this.font, local6_12_m882baec54a07aae5, local8_16_m882baec54a07aae5, local9_17_m882baec54a07aae5, 14737632, false);
         }
      }
   }

   private String getPropertyValueString(Entry<Property<?>, Comparable<?>> arg0_mf5a0b941733a77af) {
      Property<?> local2_1_mf5a0b941733a77af = arg0_mf5a0b941733a77af.getKey();
      Comparable<?> local3_2_mf5a0b941733a77af = arg0_mf5a0b941733a77af.getValue();
      String local4_3_mf5a0b941733a77af = Util.getPropertyName(local2_1_mf5a0b941733a77af, local3_2_mf5a0b941733a77af);
      if (Boolean.TRUE.equals(local3_2_mf5a0b941733a77af)) {
         local4_3_mf5a0b941733a77af = ChatFormatting.GREEN + local4_3_mf5a0b941733a77af;
      } else if (Boolean.FALSE.equals(local3_2_mf5a0b941733a77af)) {
         local4_3_mf5a0b941733a77af = ChatFormatting.RED + local4_3_mf5a0b941733a77af;
      }

      return local2_1_mf5a0b941733a77af.getName() + ": " + local4_3_mf5a0b941733a77af;
   }

   public void reset() {
      this.renderDebug = false;
      this.tickTimeLogger.reset();
      this.pingLogger.reset();
      this.bandwidthLogger.reset();
   }

   public LocalSampleLogger getPingLogger() {
      return this.pingLogger;
   }

   public void logRemoteSample(long[] arg0_mb3eb62c5c728d87c, RemoteDebugSampleType arg1_mb3eb62c5c728d87c) {
      LocalSampleLogger local3_1_mb3eb62c5c728d87c = this.remoteSupportingLoggers.get(arg1_mb3eb62c5c728d87c);
      if (local3_1_mb3eb62c5c728d87c != null) {
         local3_1_mb3eb62c5c728d87c.logFullSample(arg0_mb3eb62c5c728d87c);
      }
   }

   private Level getLevel() {
      return DataFixUtils.orElse(
         Optional.ofNullable(this.minecraft.getSingleplayerServer())
            .flatMap(arg0_m0f9918a1c228bb6c -> Optional.ofNullable(arg0_m0f9918a1c228bb6c.getLevel(this.minecraft.level.dimension()))),
         this.minecraft.level
      );
   }

   private static long bytesToMegabytes(long arg0_m21e2663c731c0c20) {
      return arg0_m21e2663c731c0c20 / 1024L / 1024L;
   }

   public LocalSampleLogger getTickTimeLogger() {
      return this.tickTimeLogger;
   }

   public boolean showDebugScreen() {
      return this.renderDebug && !this.minecraft.options.hideGui;
   }

   @Nullable
   private LevelChunk getServerChunk() {
      if (this.serverChunk == null) {
         ServerLevel local1_1_m8e8022b6be6f9f05 = this.getServerLevel();
         if (local1_1_m8e8022b6be6f9f05 == null) {
            return null;
         }

         this.serverChunk = local1_1_m8e8022b6be6f9f05.getChunkSource()
            .getChunkFuture(this.lastPos.x, this.lastPos.z, ChunkStatus.FULL, false)
            .thenApply(arg0_m6ce159aadf8257c7 -> (LevelChunk)arg0_m6ce159aadf8257c7.orElse(null));
      }

      return this.serverChunk.getNow(null);
   }

   public void render(GuiGraphics arg0_m3876b4feade388e5) {
      ProfilerFiller local2_1_m3876b4feade388e5 = Profiler.get();
      local2_1_m3876b4feade388e5.push("debug");
      Entity local3_2_m3876b4feade388e5 = this.minecraft.getCameraEntity();
      this.block = local3_2_m3876b4feade388e5.pick(20.0, 0.0F, false);
      this.liquid = local3_2_m3876b4feade388e5.pick(20.0, 0.0F, true);
      this.drawGameInformation(arg0_m3876b4feade388e5);
      this.drawSystemInformation(arg0_m3876b4feade388e5);
      this.profilerPieChart.setBottomOffset(10);
      if (this.renderFpsCharts) {
         int local4_3_m3876b4feade388e5 = arg0_m3876b4feade388e5.guiWidth();
         int local5_4_m3876b4feade388e5 = local4_3_m3876b4feade388e5 / 2;
         this.fpsChart.drawChart(arg0_m3876b4feade388e5, 0, this.fpsChart.getWidth(local5_4_m3876b4feade388e5));
         if (this.tickTimeLogger.size() > 0) {
            int local6_5_m3876b4feade388e5 = this.tpsChart.getWidth(local5_4_m3876b4feade388e5);
            this.tpsChart.drawChart(arg0_m3876b4feade388e5, local4_3_m3876b4feade388e5 - local6_5_m3876b4feade388e5, local6_5_m3876b4feade388e5);
         }

         this.profilerPieChart.setBottomOffset(this.tpsChart.getFullHeight());
      }

      if (this.renderNetworkCharts) {
         int local4_8_m3876b4feade388e5 = arg0_m3876b4feade388e5.guiWidth();
         int local5_9_m3876b4feade388e5 = local4_8_m3876b4feade388e5 / 2;
         if (!this.minecraft.isLocalServer()) {
            this.bandwidthChart.drawChart(arg0_m3876b4feade388e5, 0, this.bandwidthChart.getWidth(local5_9_m3876b4feade388e5));
         }

         int local6_11_m3876b4feade388e5 = this.pingChart.getWidth(local5_9_m3876b4feade388e5);
         this.pingChart.drawChart(arg0_m3876b4feade388e5, local4_8_m3876b4feade388e5 - local6_11_m3876b4feade388e5, local6_11_m3876b4feade388e5);
         this.profilerPieChart.setBottomOffset(this.pingChart.getFullHeight());
      }

      try (Zone local4_13_m3876b4feade388e5 = local2_1_m3876b4feade388e5.zone("profilerPie")) {
         this.profilerPieChart.render(arg0_m3876b4feade388e5);
      }

      local2_1_m3876b4feade388e5.pop();
   }

   public void clearChunkCache() {
      this.serverChunk = null;
      this.clientChunk = null;
   }

   public boolean showNetworkCharts() {
      return this.showDebugScreen() && this.renderNetworkCharts;
   }

   @OnlyIn(Dist.CLIENT)
   static class AllocationRateCalculator {
      private static final int UPDATE_INTERVAL_MS = 500;
      private static final List<GarbageCollectorMXBean> GC_MBEANS = ManagementFactory.getGarbageCollectorMXBeans();
      private long lastTime = 0L;
      private long lastHeapUsage = -1L;
      private long lastGcCounts = -1L;
      private long lastRate = 0L;

      long bytesAllocatedPerSecond(long arg0_md2e9bf9e16efab11) {
         long local3_1_md2e9bf9e16efab11 = System.currentTimeMillis();
         if (local3_1_md2e9bf9e16efab11 - this.lastTime < 500L) {
            return this.lastRate;
         }

         long local5_3_md2e9bf9e16efab11 = gcCounts();
         if (this.lastTime != 0L && local5_3_md2e9bf9e16efab11 == this.lastGcCounts) {
            double local7_4_md2e9bf9e16efab11 = (double)TimeUnit.SECONDS.toMillis(1L) / (local3_1_md2e9bf9e16efab11 - this.lastTime);
            long local9_5_md2e9bf9e16efab11 = arg0_md2e9bf9e16efab11 - this.lastHeapUsage;
            this.lastRate = Math.round(local9_5_md2e9bf9e16efab11 * local7_4_md2e9bf9e16efab11);
         }

         this.lastTime = local3_1_md2e9bf9e16efab11;
         this.lastHeapUsage = arg0_md2e9bf9e16efab11;
         this.lastGcCounts = local5_3_md2e9bf9e16efab11;
         return this.lastRate;
      }

      private static long gcCounts() {
         long local0_0_mddf60f4fcec3feeb = 0L;

         for (GarbageCollectorMXBean local3_2_mddf60f4fcec3feeb : GC_MBEANS) {
            local0_0_mddf60f4fcec3feeb += local3_2_mddf60f4fcec3feeb.getCollectionCount();
         }

         return local0_0_mddf60f4fcec3feeb;
      }
   }
}
