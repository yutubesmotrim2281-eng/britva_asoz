package net.minecraft.server.dedicated;

import com.google.common.base.Splitter;
import com.google.common.base.Strings;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.JsonOps;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.DataPackConfig;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import org.slf4j.Logger;

public class DedicatedServerProperties extends Settings<DedicatedServerProperties> {
   static final Logger LOGGER = LogUtils.getLogger();
   private static final Pattern SHA1 = Pattern.compile("^[a-fA-F0-9]{40}$");
   private static final Splitter COMMA_SPLITTER = Splitter.on(',').trimResults();
   public final boolean onlineMode = this.get("online-mode", true);
   public final boolean preventProxyConnections = this.get("prevent-proxy-connections", false);
   public final String serverIp = this.get("server-ip", "");
   public final boolean pvp = this.get("pvp", true);
   public final boolean allowFlight = this.get("allow-flight", false);
   public final String motd = this.get("motd", "A Minecraft Server");
   public final String bugReportLink = this.get("bug-report-link", "");
   public final boolean forceGameMode = this.get("force-gamemode", false);
   public final boolean enforceWhitelist = this.get("enforce-whitelist", false);
   public final Difficulty difficulty = this.get(
      "difficulty", dispatchNumberOrString(Difficulty::byId, Difficulty::byName), Difficulty::getKey, Difficulty.EASY
   );
   public final GameType gamemode = this.get("gamemode", dispatchNumberOrString(GameType::byId, GameType::byName), GameType::getName, GameType.SURVIVAL);
   public final String levelName = this.get("level-name", "world");
   public final int serverPort = this.get("server-port", 25565);
   @Nullable
   public final Boolean announcePlayerAchievements = this.getLegacyBoolean("announce-player-achievements");
   public final boolean enableQuery = this.get("enable-query", false);
   public final int queryPort = this.get("query.port", 25565);
   public final boolean enableRcon = this.get("enable-rcon", false);
   public final int rconPort = this.get("rcon.port", 25575);
   public final String rconPassword = this.get("rcon.password", "");
   public final boolean hardcore = this.get("hardcore", false);
   public final boolean allowNether = this.get("allow-nether", true);
   public final boolean spawnMonsters = this.get("spawn-monsters", true);
   public final boolean useNativeTransport = this.get("use-native-transport", true);
   public final boolean enableCommandBlock = this.get("enable-command-block", false);
   public final int spawnProtection = this.get("spawn-protection", 16);
   public final int opPermissionLevel = this.get("op-permission-level", 4);
   public final int functionPermissionLevel = this.get("function-permission-level", 2);
   public final long maxTickTime = this.get("max-tick-time", (long)TimeUnit.MINUTES.toMillis(1L));
   public final int maxChainedNeighborUpdates = this.get("max-chained-neighbor-updates", 1000000);
   public final int rateLimitPacketsPerSecond = this.get("rate-limit", 0);
   public final int viewDistance = this.get("view-distance", 10);
   public final int simulationDistance = this.get("simulation-distance", 10);
   public final int maxPlayers = this.get("max-players", 20);
   public final int networkCompressionThreshold = this.get("network-compression-threshold", 256);
   public final boolean broadcastRconToOps = this.get("broadcast-rcon-to-ops", true);
   public final boolean broadcastConsoleToOps = this.get("broadcast-console-to-ops", true);
   public final int maxWorldSize = this.get("max-world-size", arg0_mc2b4f38b5da86fa4 -> Mth.clamp(arg0_mc2b4f38b5da86fa4, 1, 29999984), 29999984);
   public final boolean syncChunkWrites = this.get("sync-chunk-writes", true);
   public final String regionFileComression = this.get("region-file-compression", "deflate");
   public final boolean enableJmxMonitoring = this.get("enable-jmx-monitoring", false);
   public final boolean enableStatus = this.get("enable-status", true);
   public final boolean hideOnlinePlayers = this.get("hide-online-players", false);
   public final int entityBroadcastRangePercentage = this.get(
      "entity-broadcast-range-percentage", arg0_mf9222c479a4c51f0 -> Mth.clamp(arg0_mf9222c479a4c51f0, 10, 1000), 100
   );
   public final String textFilteringConfig = this.get("text-filtering-config", "");
   public final int textFilteringVersion = this.get("text-filtering-version", 0);
   public final Optional<MinecraftServer.ServerResourcePackInfo> serverResourcePackInfo;
   public final DataPackConfig initialDataPackConfiguration;
   public final Settings<DedicatedServerProperties>.MutableValue<Integer> playerIdleTimeout = this.getMutable("player-idle-timeout", 0);
   public final Settings<DedicatedServerProperties>.MutableValue<Boolean> whiteList = this.getMutable("white-list", false);
   public final boolean enforceSecureProfile = this.get("enforce-secure-profile", true);
   public final boolean logIPs = this.get("log-ips", true);
   public final int pauseWhenEmptySeconds = this.get("pause-when-empty-seconds", 60);
   private final DedicatedServerProperties.WorldDimensionData worldDimensionData;
   public final WorldOptions worldOptions;
   public boolean acceptsTransfers = this.get("accepts-transfers", false);

   protected DedicatedServerProperties reload(RegistryAccess arg0_m39003da534138c63, Properties arg1_m39003da534138c63) {
      return new DedicatedServerProperties(arg1_m39003da534138c63);
   }

   @Nullable
   private static Component parseResourcePackPrompt(String arg0_m9ea6481e8240e664) {
      if (!Strings.isNullOrEmpty(arg0_m9ea6481e8240e664)) {
         try {
            return Component.Serializer.fromJson(arg0_m9ea6481e8240e664, RegistryAccess.EMPTY);
         } catch (Exception local1_4_m9ea6481e8240e664) {
            LOGGER.warn("Failed to parse resource pack prompt '{}'", arg0_m9ea6481e8240e664, local1_4_m9ea6481e8240e664);
         }
      }

      return null;
   }

   private static DataPackConfig getDatapackConfig(String arg0_m11dc4d4b8d548a70, String arg1_m11dc4d4b8d548a70) {
      List<String> local2_1_m11dc4d4b8d548a70 = COMMA_SPLITTER.splitToList(arg0_m11dc4d4b8d548a70);
      List<String> local3_2_m11dc4d4b8d548a70 = COMMA_SPLITTER.splitToList(arg1_m11dc4d4b8d548a70);
      return new DataPackConfig(local2_1_m11dc4d4b8d548a70, local3_2_m11dc4d4b8d548a70);
   }

   public WorldDimensions createDimensions(HolderLookup.Provider arg0_m2dd319a0de9f7ce3) {
      return this.worldDimensionData.create(arg0_m2dd319a0de9f7ce3);
   }

   private static Optional<MinecraftServer.ServerResourcePackInfo> getServerPackInfo(
      String arg0_m0f000eaccda37d6a,
      String arg1_m0f000eaccda37d6a,
      String arg2_m0f000eaccda37d6a,
      @Nullable String arg3_m0f000eaccda37d6a,
      boolean arg4_m0f000eaccda37d6a,
      String arg5_m0f000eaccda37d6a
   ) {
      if (arg1_m0f000eaccda37d6a.isEmpty()) {
         return Optional.empty();
      }

      String local6_2_m0f000eaccda37d6a;
      if (!arg2_m0f000eaccda37d6a.isEmpty()) {
         local6_2_m0f000eaccda37d6a = arg2_m0f000eaccda37d6a;
         if (!Strings.isNullOrEmpty(arg3_m0f000eaccda37d6a)) {
            LOGGER.warn("resource-pack-hash is deprecated and found along side resource-pack-sha1. resource-pack-hash will be ignored.");
         }
      } else if (!Strings.isNullOrEmpty(arg3_m0f000eaccda37d6a)) {
         LOGGER.warn("resource-pack-hash is deprecated. Please use resource-pack-sha1 instead.");
         local6_2_m0f000eaccda37d6a = arg3_m0f000eaccda37d6a;
      } else {
         local6_2_m0f000eaccda37d6a = "";
      }

      if (local6_2_m0f000eaccda37d6a.isEmpty()) {
         LOGGER.warn("You specified a resource pack without providing a sha1 hash. Pack will be updated on the client only if you change the name of the pack.");
      } else if (!SHA1.matcher(local6_2_m0f000eaccda37d6a).matches()) {
         LOGGER.warn("Invalid sha1 for resource-pack-sha1");
      }

      Component local7_9_m0f000eaccda37d6a = parseResourcePackPrompt(arg5_m0f000eaccda37d6a);
      UUID local8_10_m0f000eaccda37d6a;
      if (arg0_m0f000eaccda37d6a.isEmpty()) {
         local8_10_m0f000eaccda37d6a = UUID.nameUUIDFromBytes(arg1_m0f000eaccda37d6a.getBytes(StandardCharsets.UTF_8));
         LOGGER.warn("resource-pack-id missing, using default of {}", local8_10_m0f000eaccda37d6a);
      } else {
         try {
            local8_10_m0f000eaccda37d6a = UUID.fromString(arg0_m0f000eaccda37d6a);
         } catch (IllegalArgumentException local9_14_m0f000eaccda37d6a) {
            LOGGER.warn("Failed to parse '{}' into UUID", arg0_m0f000eaccda37d6a);
            return Optional.empty();
         }
      }

      return Optional.of(
         new MinecraftServer.ServerResourcePackInfo(
            local8_10_m0f000eaccda37d6a, arg1_m0f000eaccda37d6a, local6_2_m0f000eaccda37d6a, arg4_m0f000eaccda37d6a, local7_9_m0f000eaccda37d6a
         )
      );
   }

   public DedicatedServerProperties(Properties arg0_mf32d1afd5c7183f6) {
      super(arg0_mf32d1afd5c7183f6);
      String local2_1_mf32d1afd5c7183f6 = this.get("level-seed", "");
      boolean local3_2_mf32d1afd5c7183f6 = this.get("generate-structures", true);
      long local4_3_mf32d1afd5c7183f6 = WorldOptions.parseSeed(local2_1_mf32d1afd5c7183f6).orElse(WorldOptions.randomSeed());
      this.worldOptions = new WorldOptions(local4_3_mf32d1afd5c7183f6, local3_2_mf32d1afd5c7183f6, false);
      this.worldDimensionData = new DedicatedServerProperties.WorldDimensionData(
         this.get(
            "generator-settings",
            arg0_ma8084fd6f6e4f880 -> GsonHelper.parse(!arg0_ma8084fd6f6e4f880.isEmpty() ? arg0_ma8084fd6f6e4f880 : "{}"),
            new JsonObject()
         ),
         this.get("level-type", arg0_mc45dbdb9f8424671 -> arg0_mc45dbdb9f8424671.toLowerCase(Locale.ROOT), WorldPresets.NORMAL.location().toString())
      );
      this.serverResourcePackInfo = getServerPackInfo(
         this.get("resource-pack-id", ""),
         this.get("resource-pack", ""),
         this.get("resource-pack-sha1", ""),
         this.getLegacyString("resource-pack-hash"),
         this.get("require-resource-pack", false),
         this.get("resource-pack-prompt", "")
      );
      this.initialDataPackConfiguration = getDatapackConfig(
         this.get("initial-enabled-packs", String.join(",", WorldDataConfiguration.DEFAULT.dataPacks().getEnabled())),
         this.get("initial-disabled-packs", String.join(",", WorldDataConfiguration.DEFAULT.dataPacks().getDisabled()))
      );
   }

   public static DedicatedServerProperties fromFile(Path arg0_mb512ec2d1b3d1a6c) {
      return new DedicatedServerProperties(loadFromFile(arg0_mb512ec2d1b3d1a6c));
   }

   record WorldDimensionData(JsonObject generatorSettings, String levelType) {
      private static final Map<String, ResourceKey<WorldPreset>> LEGACY_PRESET_NAMES = Map.of(
         "default", WorldPresets.NORMAL, "largebiomes", WorldPresets.LARGE_BIOMES
      );

      public WorldDimensions create(HolderLookup.Provider var1) {
         net.minecraft.core.HolderLookup.RegistryLookup<net.minecraft.world.level.levelgen.presets.WorldPreset> var2 = var1.lookupOrThrow(Registries.WORLD_PRESET);
         Holder.Reference var3 = var2.get(WorldPresets.NORMAL)
            .or(() -> var2.listElements().findAny())
            .orElseThrow(() -> new IllegalStateException("Invalid datapack contents: can't find default preset"));
         Holder var4 = Optional.ofNullable(ResourceLocation.tryParse(this.levelType))
            .map(var0 -> ResourceKey.create(Registries.WORLD_PRESET, var0))
            .or(() -> Optional.ofNullable(LEGACY_PRESET_NAMES.get(this.levelType)))
            .flatMap(var2::get)
            .orElseGet(() -> {
               DedicatedServerProperties.LOGGER.warn("Failed to parse level-type {}, defaulting to {}", this.levelType, var3.key().location());
               return var3;
            });
         WorldDimensions var5 = ((WorldPreset)var4.value()).createWorldDimensions();
         if (var4.is(WorldPresets.FLAT)) {
            net.minecraft.resources.RegistryOps<com.google.gson.JsonElement> var6 = var1.createSerializationContext(JsonOps.INSTANCE);
            Optional var7 = FlatLevelGeneratorSettings.CODEC
               .parse(new Dynamic<>(var6, this.generatorSettings()))
               .resultOrPartial(DedicatedServerProperties.LOGGER::error);
            if (var7.isPresent()) {
               return var5.replaceOverworldGenerator(var1, new FlatLevelSource((FlatLevelGeneratorSettings)var7.get()));
            }
         }

         return var5;
      }
   }
}
