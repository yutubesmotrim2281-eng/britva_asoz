package net.minecraft.server.players;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import java.io.File;
import java.net.SocketAddress;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.FileUtil;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.Connection;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.OutgoingChatMessage;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundUpdateTagsPacket;
import net.minecraft.network.protocol.game.ClientboundChangeDifficultyPacket;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.network.protocol.game.ClientboundInitializeBorderPacket;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerAbilitiesPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import net.minecraft.network.protocol.game.ClientboundSetBorderCenterPacket;
import net.minecraft.network.protocol.game.ClientboundSetBorderLerpSizePacket;
import net.minecraft.network.protocol.game.ClientboundSetBorderSizePacket;
import net.minecraft.network.protocol.game.ClientboundSetBorderWarningDelayPacket;
import net.minecraft.network.protocol.game.ClientboundSetBorderWarningDistancePacket;
import net.minecraft.network.protocol.game.ClientboundSetChunkCacheRadiusPacket;
import net.minecraft.network.protocol.game.ClientboundSetDefaultSpawnPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSetExperiencePacket;
import net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket;
import net.minecraft.network.protocol.game.ClientboundSetPlayerTeamPacket;
import net.minecraft.network.protocol.game.ClientboundSetSimulationDistancePacket;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateRecipesPacket;
import net.minecraft.network.protocol.game.GameProtocols;
import net.minecraft.network.protocol.status.ServerStatus;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.RegistryLayer;
import net.minecraft.server.ServerScoreboard;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.ServerStatsCounter;
import net.minecraft.stats.Stats;
import net.minecraft.tags.TagNetworkSerialization;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.BorderChangeListener;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.PlayerDataStorage;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Team;
import org.slf4j.Logger;

public abstract class PlayerList {
   public static final File USERBANLIST_FILE = new File("banned-players.json");
   public static final File IPBANLIST_FILE = new File("banned-ips.json");
   public static final File OPLIST_FILE = new File("ops.json");
   public static final File WHITELIST_FILE = new File("whitelist.json");
   public static final Component CHAT_FILTERED_FULL = Component.translatable("chat.filtered_full");
   public static final Component DUPLICATE_LOGIN_DISCONNECT_MESSAGE = Component.translatable("multiplayer.disconnect.duplicate_login");
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int SEND_PLAYER_INFO_INTERVAL = 600;
   private static final SimpleDateFormat BAN_DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd 'at' HH:mm:ss z");
   private final MinecraftServer server;
   private final List<ServerPlayer> players = Lists.newArrayList();
   private final Map<UUID, ServerPlayer> playersByUUID = Maps.newHashMap();
   private final UserBanList bans = new UserBanList(USERBANLIST_FILE);
   private final IpBanList ipBans = new IpBanList(IPBANLIST_FILE);
   private final ServerOpList ops = new ServerOpList(OPLIST_FILE);
   private final UserWhiteList whitelist = new UserWhiteList(WHITELIST_FILE);
   private final Map<UUID, ServerStatsCounter> stats = Maps.newHashMap();
   private final Map<UUID, PlayerAdvancements> advancements = Maps.newHashMap();
   private final PlayerDataStorage playerIo;
   private boolean doWhiteList;
   private final LayeredRegistryAccess<RegistryLayer> registries;
   protected final int maxPlayers;
   private int viewDistance;
   private int simulationDistance;
   private boolean allowCommandsForAllPlayers;
   private static final boolean ALLOW_LOGOUTIVATOR = false;
   private int sendAllPlayerInfoIn;

   public void broadcastSystemMessage(
      Component arg0_m269f016b2fc1fbb0, Function<ServerPlayer, Component> arg1_m269f016b2fc1fbb0, boolean arg2_m269f016b2fc1fbb0
   ) {
      this.server.sendSystemMessage(arg0_m269f016b2fc1fbb0);

      for (ServerPlayer local5_2_m269f016b2fc1fbb0 : this.players) {
         Component local6_3_m269f016b2fc1fbb0 = arg1_m269f016b2fc1fbb0.apply(local5_2_m269f016b2fc1fbb0);
         if (local6_3_m269f016b2fc1fbb0 != null) {
            local5_2_m269f016b2fc1fbb0.sendSystemMessage(local6_3_m269f016b2fc1fbb0, arg2_m269f016b2fc1fbb0);
         }
      }
   }

   public void sendPlayerPermissionLevel(ServerPlayer arg0_m29f8d21a3d2ae753) {
      GameProfile local2_1_m29f8d21a3d2ae753 = arg0_m29f8d21a3d2ae753.getGameProfile();
      int local3_2_m29f8d21a3d2ae753 = this.server.getProfilePermissions(local2_1_m29f8d21a3d2ae753);
      this.sendPlayerPermissionLevel(arg0_m29f8d21a3d2ae753, local3_2_m29f8d21a3d2ae753);
   }

   public List<ServerPlayer> getPlayersWithAddress(String arg0_m18bf1ce097747ee4) {
      List<ServerPlayer> local2_1_m18bf1ce097747ee4 = Lists.newArrayList();

      for (ServerPlayer local4_3_m18bf1ce097747ee4 : this.players) {
         if (local4_3_m18bf1ce097747ee4.getIpAddress().equals(arg0_m18bf1ce097747ee4)) {
            local2_1_m18bf1ce097747ee4.add(local4_3_m18bf1ce097747ee4);
         }
      }

      return local2_1_m18bf1ce097747ee4;
   }

   public String[] getPlayerNamesArray() {
      String[] local1_1_ma6ad3c8305184320 = new String[this.players.size()];

      for (int local2_2_ma6ad3c8305184320 = 0; local2_2_ma6ad3c8305184320 < this.players.size(); local2_2_ma6ad3c8305184320++) {
         local1_1_ma6ad3c8305184320[local2_2_ma6ad3c8305184320] = this.players.get(local2_2_ma6ad3c8305184320).getGameProfile().getName();
      }

      return local1_1_ma6ad3c8305184320;
   }

   public MinecraftServer getServer() {
      return this.server;
   }

   public String[] getOpNames() {
      return this.ops.getUserList();
   }

   public void addWorldborderListener(ServerLevel arg0_m3600c06cf352137f) {
      arg0_m3600c06cf352137f.getWorldBorder()
         .addListener(
            new BorderChangeListener() {
               @Override
               public void onBorderCenterSet(WorldBorder arg0_ma1586685d95fd02b, double arg1_ma1586685d95fd02b, double arg2_ma1586685d95fd02b) {
                  PlayerList.this.broadcastAll(new ClientboundSetBorderCenterPacket(arg0_ma1586685d95fd02b));
               }

               @Override
               public void onBorderSizeSet(WorldBorder arg0_ma666ec900f3b057b, double arg1_ma666ec900f3b057b) {
                  PlayerList.this.broadcastAll(new ClientboundSetBorderSizePacket(arg0_ma666ec900f3b057b));
               }

               @Override
               public void onBorderSizeLerping(
                  WorldBorder arg0_mafb5bafdd218f32a, double arg1_mafb5bafdd218f32a, double arg2_mafb5bafdd218f32a, long arg3_mafb5bafdd218f32a
               ) {
                  PlayerList.this.broadcastAll(new ClientboundSetBorderLerpSizePacket(arg0_mafb5bafdd218f32a));
               }

               @Override
               public void onBorderSetWarningTime(WorldBorder arg0_me533780ea0e5287b, int arg1_me533780ea0e5287b) {
                  PlayerList.this.broadcastAll(new ClientboundSetBorderWarningDelayPacket(arg0_me533780ea0e5287b));
               }

               @Override
               public void onBorderSetDamagePerBlock(WorldBorder arg0_m0b3ecf5b39922199, double arg1_m0b3ecf5b39922199) {
               }

               @Override
               public void onBorderSetWarningBlocks(WorldBorder arg0_mefe6e32c4a4bfe23, int arg1_mefe6e32c4a4bfe23) {
                  PlayerList.this.broadcastAll(new ClientboundSetBorderWarningDistancePacket(arg0_mefe6e32c4a4bfe23));
               }

               @Override
               public void onBorderSetDamageSafeZOne(WorldBorder arg0_m429a8ee036c05ade, double arg1_m429a8ee036c05ade) {
               }
            }
         );
   }

   @Nullable
   public CompoundTag getSingleplayerData() {
      return null;
   }

   public UserBanList getBans() {
      return this.bans;
   }

   public boolean isAllowCommandsForAllPlayers() {
      return this.allowCommandsForAllPlayers;
   }

   public boolean isWhiteListed(GameProfile arg0_m5d1dce6be6b75339) {
      return !this.doWhiteList || this.ops.contains(arg0_m5d1dce6be6b75339) || this.whitelist.contains(arg0_m5d1dce6be6b75339);
   }

   public boolean canBypassPlayerLimit(GameProfile arg0_m7aa9e5e1a6b9df6a) {
      return false;
   }

   public void tick() {
      if (++this.sendAllPlayerInfoIn > 600) {
         this.broadcastAll(new ClientboundPlayerInfoUpdatePacket(EnumSet.of(ClientboundPlayerInfoUpdatePacket.Action.UPDATE_LATENCY), this.players));
         this.sendAllPlayerInfoIn = 0;
      }
   }

   public void op(GameProfile arg0_mb9f67cdbba99ec90) {
      this.ops
         .add(
            new ServerOpListEntry(arg0_mb9f67cdbba99ec90, this.server.getOperatorUserPermissionLevel(), this.ops.canBypassPlayerLimit(arg0_mb9f67cdbba99ec90))
         );
      ServerPlayer local2_1_mb9f67cdbba99ec90 = this.getPlayer(arg0_mb9f67cdbba99ec90.getId());
      if (local2_1_mb9f67cdbba99ec90 != null) {
         this.sendPlayerPermissionLevel(local2_1_mb9f67cdbba99ec90);
      }
   }

   public void broadcastSystemToAllExceptTeam(Player arg0_m926f7ba586af1125, Component arg1_m926f7ba586af1125) {
      Team local3_1_m926f7ba586af1125 = arg0_m926f7ba586af1125.getTeam();
      if (local3_1_m926f7ba586af1125 == null) {
         this.broadcastSystemMessage(arg1_m926f7ba586af1125, false);
      } else {
         for (int local4_3_m926f7ba586af1125 = 0; local4_3_m926f7ba586af1125 < this.players.size(); local4_3_m926f7ba586af1125++) {
            ServerPlayer local5_4_m926f7ba586af1125 = this.players.get(local4_3_m926f7ba586af1125);
            if (local5_4_m926f7ba586af1125.getTeam() != local3_1_m926f7ba586af1125) {
               local5_4_m926f7ba586af1125.sendSystemMessage(arg1_m926f7ba586af1125);
            }
         }
      }
   }

   public void reloadResources() {
      for (PlayerAdvancements local2_2_m7bd5eeabaae29cdc : this.advancements.values()) {
         local2_2_m7bd5eeabaae29cdc.reload(this.server.getAdvancements());
      }

      this.broadcastAll(new ClientboundUpdateTagsPacket(TagNetworkSerialization.serializeTagsToNetwork(this.registries)));
      RecipeManager local1_5_m7bd5eeabaae29cdc = this.server.getRecipeManager();
      ClientboundUpdateRecipesPacket local2_6_m7bd5eeabaae29cdc = new ClientboundUpdateRecipesPacket(
         local1_5_m7bd5eeabaae29cdc.getSynchronizedItemProperties(), local1_5_m7bd5eeabaae29cdc.getSynchronizedStonecutterRecipes()
      );

      for (ServerPlayer local4_8_m7bd5eeabaae29cdc : this.players) {
         local4_8_m7bd5eeabaae29cdc.connection.send(local2_6_m7bd5eeabaae29cdc);
         local4_8_m7bd5eeabaae29cdc.getRecipeBook().sendInitialRecipeBook(local4_8_m7bd5eeabaae29cdc);
      }
   }

   public ServerPlayer getPlayerForLogin(GameProfile arg0_mc48b5036e9240814, ClientInformation arg1_mc48b5036e9240814) {
      return new ServerPlayer(this.server, this.server.overworld(), arg0_mc48b5036e9240814, arg1_mc48b5036e9240814);
   }

   public boolean disconnectAllPlayersWithProfile(GameProfile arg0_me82709a05a2564e9) {
      UUID local2_1_me82709a05a2564e9 = arg0_me82709a05a2564e9.getId();
      Set<ServerPlayer> local3_2_me82709a05a2564e9 = Sets.newIdentityHashSet();

      for (ServerPlayer local5_4_me82709a05a2564e9 : this.players) {
         if (local5_4_me82709a05a2564e9.getUUID().equals(local2_1_me82709a05a2564e9)) {
            local3_2_me82709a05a2564e9.add(local5_4_me82709a05a2564e9);
         }
      }

      ServerPlayer local4_7_me82709a05a2564e9 = this.playersByUUID.get(arg0_me82709a05a2564e9.getId());
      if (local4_7_me82709a05a2564e9 != null) {
         local3_2_me82709a05a2564e9.add(local4_7_me82709a05a2564e9);
      }

      for (ServerPlayer local6_10_me82709a05a2564e9 : local3_2_me82709a05a2564e9) {
         local6_10_me82709a05a2564e9.connection.disconnect(DUPLICATE_LOGIN_DISCONNECT_MESSAGE);
      }

      return !local3_2_me82709a05a2564e9.isEmpty();
   }

   public String[] getWhiteListNames() {
      return this.whitelist.getUserList();
   }

   public void setSimulationDistance(int arg0_m2cf8a88a08da1ec0) {
      this.simulationDistance = arg0_m2cf8a88a08da1ec0;
      this.broadcastAll(new ClientboundSetSimulationDistancePacket(arg0_m2cf8a88a08da1ec0));

      for (ServerLevel local3_2_m2cf8a88a08da1ec0 : this.server.getAllLevels()) {
         if (local3_2_m2cf8a88a08da1ec0 != null) {
            local3_2_m2cf8a88a08da1ec0.getChunkSource().setSimulationDistance(arg0_m2cf8a88a08da1ec0);
         }
      }
   }

   @Nullable
   public Component canPlayerLogin(SocketAddress arg0_m4ed17c1d4f546bb8, GameProfile arg1_m4ed17c1d4f546bb8) {
      if (this.bans.isBanned(arg1_m4ed17c1d4f546bb8)) {
         UserBanListEntry local3_1_m4ed17c1d4f546bb8 = this.bans.get(arg1_m4ed17c1d4f546bb8);
         MutableComponent local4_2_m4ed17c1d4f546bb8 = Component.translatable("multiplayer.disconnect.banned.reason", local3_1_m4ed17c1d4f546bb8.getReason());
         if (local3_1_m4ed17c1d4f546bb8.getExpires() != null) {
            local4_2_m4ed17c1d4f546bb8.append(
               Component.translatable("multiplayer.disconnect.banned.expiration", BAN_DATE_FORMAT.format(local3_1_m4ed17c1d4f546bb8.getExpires()))
            );
         }

         return local4_2_m4ed17c1d4f546bb8;
      } else {
         if (!this.isWhiteListed(arg1_m4ed17c1d4f546bb8)) {
            return Component.translatable("multiplayer.disconnect.not_whitelisted");
         }

         if (this.ipBans.isBanned(arg0_m4ed17c1d4f546bb8)) {
            IpBanListEntry local3_6_m4ed17c1d4f546bb8 = this.ipBans.get(arg0_m4ed17c1d4f546bb8);
            MutableComponent local4_7_m4ed17c1d4f546bb8 = Component.translatable(
               "multiplayer.disconnect.banned_ip.reason", local3_6_m4ed17c1d4f546bb8.getReason()
            );
            if (local3_6_m4ed17c1d4f546bb8.getExpires() != null) {
               local4_7_m4ed17c1d4f546bb8.append(
                  Component.translatable("multiplayer.disconnect.banned_ip.expiration", BAN_DATE_FORMAT.format(local3_6_m4ed17c1d4f546bb8.getExpires()))
               );
            }

            return local4_7_m4ed17c1d4f546bb8;
         } else {
            return this.players.size() >= this.maxPlayers && !this.canBypassPlayerLimit(arg1_m4ed17c1d4f546bb8)
               ? Component.translatable("multiplayer.disconnect.server_full")
               : null;
         }
      }
   }

   public void saveAll() {
      for (int local1_1_mca6138c08ca0fffd = 0; local1_1_mca6138c08ca0fffd < this.players.size(); local1_1_mca6138c08ca0fffd++) {
         this.save(this.players.get(local1_1_mca6138c08ca0fffd));
      }
   }

   public void setViewDistance(int arg0_m77ecfaba7729be72) {
      this.viewDistance = arg0_m77ecfaba7729be72;
      this.broadcastAll(new ClientboundSetChunkCacheRadiusPacket(arg0_m77ecfaba7729be72));

      for (ServerLevel local3_2_m77ecfaba7729be72 : this.server.getAllLevels()) {
         if (local3_2_m77ecfaba7729be72 != null) {
            local3_2_m77ecfaba7729be72.getChunkSource().setViewDistance(arg0_m77ecfaba7729be72);
         }
      }
   }

   public int getMaxPlayers() {
      return this.maxPlayers;
   }

   public void broadcast(
      @Nullable Player arg0_m2fb347aeed25720a,
      double arg1_m2fb347aeed25720a,
      double arg2_m2fb347aeed25720a,
      double arg3_m2fb347aeed25720a,
      double arg4_m2fb347aeed25720a,
      ResourceKey<Level> arg5_m2fb347aeed25720a,
      Packet<?> arg6_m2fb347aeed25720a
   ) {
      for (int local12_1_m2fb347aeed25720a = 0; local12_1_m2fb347aeed25720a < this.players.size(); local12_1_m2fb347aeed25720a++) {
         ServerPlayer local13_2_m2fb347aeed25720a = this.players.get(local12_1_m2fb347aeed25720a);
         if (local13_2_m2fb347aeed25720a != arg0_m2fb347aeed25720a && local13_2_m2fb347aeed25720a.level().dimension() == arg5_m2fb347aeed25720a) {
            double local14_3_m2fb347aeed25720a = arg1_m2fb347aeed25720a - local13_2_m2fb347aeed25720a.getX();
            double local16_4_m2fb347aeed25720a = arg2_m2fb347aeed25720a - local13_2_m2fb347aeed25720a.getY();
            double local18_5_m2fb347aeed25720a = arg3_m2fb347aeed25720a - local13_2_m2fb347aeed25720a.getZ();
            if (local14_3_m2fb347aeed25720a * local14_3_m2fb347aeed25720a
                  + local16_4_m2fb347aeed25720a * local16_4_m2fb347aeed25720a
                  + local18_5_m2fb347aeed25720a * local18_5_m2fb347aeed25720a
               < arg4_m2fb347aeed25720a * arg4_m2fb347aeed25720a) {
               local13_2_m2fb347aeed25720a.connection.send(arg6_m2fb347aeed25720a);
            }
         }
      }
   }

   public IpBanList getIpBans() {
      return this.ipBans;
   }

   public void sendActiveEffects(LivingEntity arg0_m3bbf59ff9d029328, ServerGamePacketListenerImpl arg1_m3bbf59ff9d029328) {
      for (MobEffectInstance local4_2_m3bbf59ff9d029328 : arg0_m3bbf59ff9d029328.getActiveEffects()) {
         arg1_m3bbf59ff9d029328.send(new ClientboundUpdateMobEffectPacket(arg0_m3bbf59ff9d029328.getId(), local4_2_m3bbf59ff9d029328, false));
      }
   }

   public ServerStatsCounter getPlayerStats(Player arg0_md404e38c1b2ca033) {
      UUID local2_1_md404e38c1b2ca033 = arg0_md404e38c1b2ca033.getUUID();
      ServerStatsCounter local3_2_md404e38c1b2ca033 = this.stats.get(local2_1_md404e38c1b2ca033);
      if (local3_2_md404e38c1b2ca033 == null) {
         File local4_3_md404e38c1b2ca033 = this.server.getWorldPath(LevelResource.PLAYER_STATS_DIR).toFile();
         File local5_4_md404e38c1b2ca033 = new File(local4_3_md404e38c1b2ca033, local2_1_md404e38c1b2ca033 + ".json");
         if (!local5_4_md404e38c1b2ca033.exists()) {
            File local6_5_md404e38c1b2ca033 = new File(local4_3_md404e38c1b2ca033, arg0_md404e38c1b2ca033.getName().getString() + ".json");
            Path local7_6_md404e38c1b2ca033 = local6_5_md404e38c1b2ca033.toPath();
            if (FileUtil.isPathNormalized(local7_6_md404e38c1b2ca033)
               && FileUtil.isPathPortable(local7_6_md404e38c1b2ca033)
               && local7_6_md404e38c1b2ca033.startsWith(local4_3_md404e38c1b2ca033.getPath())
               && local6_5_md404e38c1b2ca033.isFile()) {
               local6_5_md404e38c1b2ca033.renameTo(local5_4_md404e38c1b2ca033);
            }
         }

         local3_2_md404e38c1b2ca033 = new ServerStatsCounter(this.server, local5_4_md404e38c1b2ca033);
         this.stats.put(local2_1_md404e38c1b2ca033, local3_2_md404e38c1b2ca033);
      }

      return local3_2_md404e38c1b2ca033;
   }

   public void broadcastAll(Packet<?> arg0_m4288215be1131311) {
      for (ServerPlayer local3_2_m4288215be1131311 : this.players) {
         local3_2_m4288215be1131311.connection.send(arg0_m4288215be1131311);
      }
   }

   public void sendActivePlayerEffects(ServerPlayer arg0_m6318b4d5651bf05f) {
      this.sendActiveEffects(arg0_m6318b4d5651bf05f, arg0_m6318b4d5651bf05f.connection);
   }

   public boolean isUsingWhitelist() {
      return this.doWhiteList;
   }

   public void remove(ServerPlayer arg0_m82f534289ee111b4) {
      ServerLevel local2_1_m82f534289ee111b4 = arg0_m82f534289ee111b4.serverLevel();
      arg0_m82f534289ee111b4.awardStat(Stats.LEAVE_GAME);
      this.save(arg0_m82f534289ee111b4);
      if (arg0_m82f534289ee111b4.isPassenger()) {
         Entity local3_2_m82f534289ee111b4 = arg0_m82f534289ee111b4.getRootVehicle();
         if (local3_2_m82f534289ee111b4.hasExactlyOnePlayerPassenger()) {
            LOGGER.debug("Removing player mount");
            arg0_m82f534289ee111b4.stopRiding();
            local3_2_m82f534289ee111b4.getPassengersAndSelf()
               .forEach(arg0_m2eb5348a89ee72be -> arg0_m2eb5348a89ee72be.setRemoved(Entity.RemovalReason.UNLOADED_WITH_PLAYER));
         }
      }

      arg0_m82f534289ee111b4.unRide();

      for (ThrownEnderpearl local4_5_m82f534289ee111b4 : arg0_m82f534289ee111b4.getEnderPearls()) {
         local4_5_m82f534289ee111b4.setRemoved(Entity.RemovalReason.UNLOADED_WITH_PLAYER);
      }

      local2_1_m82f534289ee111b4.removePlayerImmediately(arg0_m82f534289ee111b4, Entity.RemovalReason.UNLOADED_WITH_PLAYER);
      arg0_m82f534289ee111b4.getAdvancements().stopListening();
      this.players.remove(arg0_m82f534289ee111b4);
      this.server.getCustomBossEvents().onPlayerDisconnect(arg0_m82f534289ee111b4);
      UUID local3_8_m82f534289ee111b4 = arg0_m82f534289ee111b4.getUUID();
      ServerPlayer local4_9_m82f534289ee111b4 = this.playersByUUID.get(local3_8_m82f534289ee111b4);
      if (local4_9_m82f534289ee111b4 == arg0_m82f534289ee111b4) {
         this.playersByUUID.remove(local3_8_m82f534289ee111b4);
         this.stats.remove(local3_8_m82f534289ee111b4);
         this.advancements.remove(local3_8_m82f534289ee111b4);
      }

      this.broadcastAll(new ClientboundPlayerInfoRemovePacket(List.of(arg0_m82f534289ee111b4.getUUID())));
   }

   protected void updateEntireScoreboard(ServerScoreboard arg0_m84f7a26a2843ffc3, ServerPlayer arg1_m84f7a26a2843ffc3) {
      Set<Objective> local3_1_m84f7a26a2843ffc3 = Sets.newHashSet();

      for (PlayerTeam local5_3_m84f7a26a2843ffc3 : arg0_m84f7a26a2843ffc3.getPlayerTeams()) {
         arg1_m84f7a26a2843ffc3.connection.send(ClientboundSetPlayerTeamPacket.createAddOrModifyPacket(local5_3_m84f7a26a2843ffc3, true));
      }

      for (DisplaySlot local7_7_m84f7a26a2843ffc3 : DisplaySlot.values()) {
         Objective local8_8_m84f7a26a2843ffc3 = arg0_m84f7a26a2843ffc3.getDisplayObjective(local7_7_m84f7a26a2843ffc3);
         if (local8_8_m84f7a26a2843ffc3 != null && !local3_1_m84f7a26a2843ffc3.contains(local8_8_m84f7a26a2843ffc3)) {
            for (Packet<?> local10_10_m84f7a26a2843ffc3 : arg0_m84f7a26a2843ffc3.getStartTrackingPackets(local8_8_m84f7a26a2843ffc3)) {
               arg1_m84f7a26a2843ffc3.connection.send(local10_10_m84f7a26a2843ffc3);
            }

            local3_1_m84f7a26a2843ffc3.add(local8_8_m84f7a26a2843ffc3);
         }
      }
   }

   public List<ServerPlayer> getPlayers() {
      return this.players;
   }

   private boolean verifyChatTrusted(PlayerChatMessage arg0_m7f21b4627fde68c0) {
      return arg0_m7f21b4627fde68c0.hasSignature() && !arg0_m7f21b4627fde68c0.hasExpiredServer(Instant.now());
   }

   public ServerOpList getOps() {
      return this.ops;
   }

   public void setUsingWhiteList(boolean arg0_mdc7c794f07836100) {
      this.doWhiteList = arg0_mdc7c794f07836100;
   }

   public void deop(GameProfile arg0_m8ea8cdc6f7332f90) {
      this.ops.remove(arg0_m8ea8cdc6f7332f90);
      ServerPlayer local2_1_m8ea8cdc6f7332f90 = this.getPlayer(arg0_m8ea8cdc6f7332f90.getId());
      if (local2_1_m8ea8cdc6f7332f90 != null) {
         this.sendPlayerPermissionLevel(local2_1_m8ea8cdc6f7332f90);
      }
   }

   public boolean isOp(GameProfile arg0_me3ca607e304c857e) {
      return this.ops.contains(arg0_me3ca607e304c857e)
         || this.server.isSingleplayerOwner(arg0_me3ca607e304c857e) && this.server.getWorldData().isAllowCommands()
         || this.allowCommandsForAllPlayers;
   }

   private void sendPlayerPermissionLevel(ServerPlayer arg0_m57fdae71e68017d8, int arg1_m57fdae71e68017d8) {
      if (arg0_m57fdae71e68017d8.connection != null) {
         byte local3_1_m57fdae71e68017d8;
         if (arg1_m57fdae71e68017d8 <= 0) {
            local3_1_m57fdae71e68017d8 = 24;
         } else if (arg1_m57fdae71e68017d8 >= 4) {
            local3_1_m57fdae71e68017d8 = 28;
         } else {
            local3_1_m57fdae71e68017d8 = (byte)(24 + arg1_m57fdae71e68017d8);
         }

         arg0_m57fdae71e68017d8.connection.send(new ClientboundEntityEventPacket(arg0_m57fdae71e68017d8, local3_1_m57fdae71e68017d8));
      }

      this.server.getCommands().sendCommands(arg0_m57fdae71e68017d8);
   }

   public void removeAll() {
      for (int local1_1_med59a9f9aeedaa30 = 0; local1_1_med59a9f9aeedaa30 < this.players.size(); local1_1_med59a9f9aeedaa30++) {
         this.players.get(local1_1_med59a9f9aeedaa30).connection.disconnect(Component.translatable("multiplayer.disconnect.server_shutdown"));
      }
   }

   public Optional<CompoundTag> load(ServerPlayer arg0_m7e72489477e08109) {
      CompoundTag local2_1_m7e72489477e08109 = this.server.getWorldData().getLoadedPlayerTag();
      Optional<CompoundTag> local3_2_m7e72489477e08109;
      if (this.server.isSingleplayerOwner(arg0_m7e72489477e08109.getGameProfile()) && local2_1_m7e72489477e08109 != null) {
         local3_2_m7e72489477e08109 = Optional.of(local2_1_m7e72489477e08109);
         arg0_m7e72489477e08109.load(local2_1_m7e72489477e08109);
         LOGGER.debug("loading single player");
      } else {
         local3_2_m7e72489477e08109 = this.playerIo.load(arg0_m7e72489477e08109);
      }

      return local3_2_m7e72489477e08109;
   }

   public void broadcastSystemMessage(Component arg0_m22fbe9798bdd1c4d, boolean arg1_m22fbe9798bdd1c4d) {
      this.broadcastSystemMessage(arg0_m22fbe9798bdd1c4d, arg1_mc22e9e34cfd06636 -> arg0_m22fbe9798bdd1c4d, arg1_m22fbe9798bdd1c4d);
   }

   public void broadcastSystemToTeam(Player arg0_med05b858240ac719, Component arg1_med05b858240ac719) {
      Team local3_1_med05b858240ac719 = arg0_med05b858240ac719.getTeam();
      if (local3_1_med05b858240ac719 != null) {
         for (String local5_3_med05b858240ac719 : local3_1_med05b858240ac719.getPlayers()) {
            ServerPlayer local6_4_med05b858240ac719 = this.getPlayerByName(local5_3_med05b858240ac719);
            if (local6_4_med05b858240ac719 != null && local6_4_med05b858240ac719 != arg0_med05b858240ac719) {
               local6_4_med05b858240ac719.sendSystemMessage(arg1_med05b858240ac719);
            }
         }
      }
   }

   public void broadcastChatMessage(PlayerChatMessage arg0_mdade7fca78accc64, ServerPlayer arg1_mdade7fca78accc64, ChatType.Bound arg2_mdade7fca78accc64) {
      this.broadcastChatMessage(arg0_mdade7fca78accc64, arg1_mdade7fca78accc64::shouldFilterMessageTo, arg1_mdade7fca78accc64, arg2_mdade7fca78accc64);
   }

   public void placeNewPlayer(Connection arg0_mde29dc0f5972b7bc, ServerPlayer arg1_mde29dc0f5972b7bc, CommonListenerCookie arg2_mde29dc0f5972b7bc) {
      GameProfile local4_1_mde29dc0f5972b7bc = arg1_mde29dc0f5972b7bc.getGameProfile();
      GameProfileCache local5_2_mde29dc0f5972b7bc = this.server.getProfileCache();
      String local6_4_mde29dc0f5972b7bc;
      if (local5_2_mde29dc0f5972b7bc != null) {
         Optional<GameProfile> local7_3_mde29dc0f5972b7bc = local5_2_mde29dc0f5972b7bc.get(local4_1_mde29dc0f5972b7bc.getId());
         local6_4_mde29dc0f5972b7bc = local7_3_mde29dc0f5972b7bc.map(GameProfile::getName).orElse(local4_1_mde29dc0f5972b7bc.getName());
         local5_2_mde29dc0f5972b7bc.add(local4_1_mde29dc0f5972b7bc);
      } else {
         local6_4_mde29dc0f5972b7bc = local4_1_mde29dc0f5972b7bc.getName();
      }

      Optional<CompoundTag> local7_8_mde29dc0f5972b7bc = this.load(arg1_mde29dc0f5972b7bc);
      ResourceKey<Level> local8_9_mde29dc0f5972b7bc = local7_8_mde29dc0f5972b7bc.<ResourceKey<Level>>flatMap(
            arg0_mcc6ba4fb9a60962c -> DimensionType.parseLegacy(new Dynamic<>(NbtOps.INSTANCE, arg0_mcc6ba4fb9a60962c.get("Dimension")))
               .resultOrPartial(LOGGER::error)
         )
         .orElse(Level.OVERWORLD);
      ServerLevel local9_10_mde29dc0f5972b7bc = this.server.getLevel(local8_9_mde29dc0f5972b7bc);
      ServerLevel local10_11_mde29dc0f5972b7bc;
      if (local9_10_mde29dc0f5972b7bc == null) {
         LOGGER.warn("Unknown respawn dimension {}, defaulting to overworld", local8_9_mde29dc0f5972b7bc);
         local10_11_mde29dc0f5972b7bc = this.server.overworld();
      } else {
         local10_11_mde29dc0f5972b7bc = local9_10_mde29dc0f5972b7bc;
      }

      arg1_mde29dc0f5972b7bc.setServerLevel(local10_11_mde29dc0f5972b7bc);
      String local11_14_mde29dc0f5972b7bc = arg0_mde29dc0f5972b7bc.getLoggableAddress(this.server.logIPs());
      LOGGER.info(
         "{}[{}] logged in with entity id {} at ({}, {}, {})",
         arg1_mde29dc0f5972b7bc.getName().getString(),
         local11_14_mde29dc0f5972b7bc,
         arg1_mde29dc0f5972b7bc.getId(),
         arg1_mde29dc0f5972b7bc.getX(),
         arg1_mde29dc0f5972b7bc.getY(),
         arg1_mde29dc0f5972b7bc.getZ()
      );
      LevelData local12_15_mde29dc0f5972b7bc = local10_11_mde29dc0f5972b7bc.getLevelData();
      arg1_mde29dc0f5972b7bc.loadGameTypes(local7_8_mde29dc0f5972b7bc.orElse(null));
      ServerGamePacketListenerImpl local13_16_mde29dc0f5972b7bc = new ServerGamePacketListenerImpl(
         this.server, arg0_mde29dc0f5972b7bc, arg1_mde29dc0f5972b7bc, arg2_mde29dc0f5972b7bc
      );
      arg0_mde29dc0f5972b7bc.setupInboundProtocol(
         GameProtocols.SERVERBOUND_TEMPLATE.bind(RegistryFriendlyByteBuf.decorator(this.server.registryAccess())), local13_16_mde29dc0f5972b7bc
      );
      GameRules local14_17_mde29dc0f5972b7bc = local10_11_mde29dc0f5972b7bc.getGameRules();
      boolean local15_18_mde29dc0f5972b7bc = local14_17_mde29dc0f5972b7bc.getBoolean(GameRules.RULE_DO_IMMEDIATE_RESPAWN);
      boolean local16_19_mde29dc0f5972b7bc = local14_17_mde29dc0f5972b7bc.getBoolean(GameRules.RULE_REDUCEDDEBUGINFO);
      boolean local17_20_mde29dc0f5972b7bc = local14_17_mde29dc0f5972b7bc.getBoolean(GameRules.RULE_LIMITED_CRAFTING);
      local13_16_mde29dc0f5972b7bc.send(
         new ClientboundLoginPacket(
            arg1_mde29dc0f5972b7bc.getId(),
            local12_15_mde29dc0f5972b7bc.isHardcore(),
            this.server.levelKeys(),
            this.getMaxPlayers(),
            this.viewDistance,
            this.simulationDistance,
            local16_19_mde29dc0f5972b7bc,
            !local15_18_mde29dc0f5972b7bc,
            local17_20_mde29dc0f5972b7bc,
            arg1_mde29dc0f5972b7bc.createCommonSpawnInfo(local10_11_mde29dc0f5972b7bc),
            this.server.enforceSecureProfile()
         )
      );
      local13_16_mde29dc0f5972b7bc.send(
         new ClientboundChangeDifficultyPacket(local12_15_mde29dc0f5972b7bc.getDifficulty(), local12_15_mde29dc0f5972b7bc.isDifficultyLocked())
      );
      local13_16_mde29dc0f5972b7bc.send(new ClientboundPlayerAbilitiesPacket(arg1_mde29dc0f5972b7bc.getAbilities()));
      local13_16_mde29dc0f5972b7bc.send(new ClientboundSetHeldSlotPacket(arg1_mde29dc0f5972b7bc.getInventory().selected));
      RecipeManager local18_24_mde29dc0f5972b7bc = this.server.getRecipeManager();
      local13_16_mde29dc0f5972b7bc.send(
         new ClientboundUpdateRecipesPacket(
            local18_24_mde29dc0f5972b7bc.getSynchronizedItemProperties(), local18_24_mde29dc0f5972b7bc.getSynchronizedStonecutterRecipes()
         )
      );
      this.sendPlayerPermissionLevel(arg1_mde29dc0f5972b7bc);
      arg1_mde29dc0f5972b7bc.getStats().markAllDirty();
      arg1_mde29dc0f5972b7bc.getRecipeBook().sendInitialRecipeBook(arg1_mde29dc0f5972b7bc);
      this.updateEntireScoreboard(local10_11_mde29dc0f5972b7bc.getScoreboard(), arg1_mde29dc0f5972b7bc);
      this.server.invalidateStatus();
      MutableComponent local19_25_mde29dc0f5972b7bc;
      if (arg1_mde29dc0f5972b7bc.getGameProfile().getName().equalsIgnoreCase(local6_4_mde29dc0f5972b7bc)) {
         local19_25_mde29dc0f5972b7bc = Component.translatable("multiplayer.player.joined", arg1_mde29dc0f5972b7bc.getDisplayName());
      } else {
         local19_25_mde29dc0f5972b7bc = Component.translatable(
            "multiplayer.player.joined.renamed", arg1_mde29dc0f5972b7bc.getDisplayName(), local6_4_mde29dc0f5972b7bc
         );
      }

      this.broadcastSystemMessage(local19_25_mde29dc0f5972b7bc.withStyle(ChatFormatting.YELLOW), false);
      local13_16_mde29dc0f5972b7bc.teleport(
         arg1_mde29dc0f5972b7bc.getX(),
         arg1_mde29dc0f5972b7bc.getY(),
         arg1_mde29dc0f5972b7bc.getZ(),
         arg1_mde29dc0f5972b7bc.getYRot(),
         arg1_mde29dc0f5972b7bc.getXRot()
      );
      ServerStatus local20_28_mde29dc0f5972b7bc = this.server.getStatus();
      if (local20_28_mde29dc0f5972b7bc != null && !arg2_mde29dc0f5972b7bc.transferred()) {
         arg1_mde29dc0f5972b7bc.sendServerStatus(local20_28_mde29dc0f5972b7bc);
      }

      arg1_mde29dc0f5972b7bc.connection.send(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(this.players));
      this.players.add(arg1_mde29dc0f5972b7bc);
      this.playersByUUID.put(arg1_mde29dc0f5972b7bc.getUUID(), arg1_mde29dc0f5972b7bc);
      this.broadcastAll(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(List.of(arg1_mde29dc0f5972b7bc)));
      this.sendLevelInfo(arg1_mde29dc0f5972b7bc, local10_11_mde29dc0f5972b7bc);
      local10_11_mde29dc0f5972b7bc.addNewPlayer(arg1_mde29dc0f5972b7bc);
      this.server.getCustomBossEvents().onPlayerConnect(arg1_mde29dc0f5972b7bc);
      this.sendActivePlayerEffects(arg1_mde29dc0f5972b7bc);
      arg1_mde29dc0f5972b7bc.loadAndSpawnEnderpearls(local7_8_mde29dc0f5972b7bc);
      arg1_mde29dc0f5972b7bc.loadAndSpawnParentVehicle(local7_8_mde29dc0f5972b7bc);
      arg1_mde29dc0f5972b7bc.initInventoryMenu();
   }

   public int getPlayerCount() {
      return this.players.size();
   }

   private void broadcastChatMessage(
      PlayerChatMessage arg0_mdb31394f6c33f747,
      Predicate<ServerPlayer> arg1_mdb31394f6c33f747,
      @Nullable ServerPlayer arg2_mdb31394f6c33f747,
      ChatType.Bound arg3_mdb31394f6c33f747
   ) {
      boolean local5_1_mdb31394f6c33f747 = this.verifyChatTrusted(arg0_mdb31394f6c33f747);
      this.server.logChatMessage(arg0_mdb31394f6c33f747.decoratedContent(), arg3_mdb31394f6c33f747, local5_1_mdb31394f6c33f747 ? null : "Not Secure");
      OutgoingChatMessage local6_4_mdb31394f6c33f747 = OutgoingChatMessage.create(arg0_mdb31394f6c33f747);
      boolean local7_5_mdb31394f6c33f747 = false;

      for (ServerPlayer local9_7_mdb31394f6c33f747 : this.players) {
         boolean local10_8_mdb31394f6c33f747 = arg1_mdb31394f6c33f747.test(local9_7_mdb31394f6c33f747);
         local9_7_mdb31394f6c33f747.sendChatMessage(local6_4_mdb31394f6c33f747, local10_8_mdb31394f6c33f747, arg3_mdb31394f6c33f747);
         local7_5_mdb31394f6c33f747 |= local10_8_mdb31394f6c33f747 && arg0_mdb31394f6c33f747.isFullyFiltered();
      }

      if (local7_5_mdb31394f6c33f747 && arg2_mdb31394f6c33f747 != null) {
         arg2_mdb31394f6c33f747.sendSystemMessage(CHAT_FILTERED_FULL);
      }
   }

   public void reloadWhiteList() {
   }

   public int getViewDistance() {
      return this.viewDistance;
   }

   public UserWhiteList getWhiteList() {
      return this.whitelist;
   }

   public void sendLevelInfo(ServerPlayer arg0_m875945c7516f24eb, ServerLevel arg1_m875945c7516f24eb) {
      WorldBorder local3_1_m875945c7516f24eb = this.server.overworld().getWorldBorder();
      arg0_m875945c7516f24eb.connection.send(new ClientboundInitializeBorderPacket(local3_1_m875945c7516f24eb));
      arg0_m875945c7516f24eb.connection
         .send(
            new ClientboundSetTimePacket(
               arg1_m875945c7516f24eb.getGameTime(),
               arg1_m875945c7516f24eb.getDayTime(),
               arg1_m875945c7516f24eb.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT)
            )
         );
      arg0_m875945c7516f24eb.connection
         .send(new ClientboundSetDefaultSpawnPositionPacket(arg1_m875945c7516f24eb.getSharedSpawnPos(), arg1_m875945c7516f24eb.getSharedSpawnAngle()));
      if (arg1_m875945c7516f24eb.isRaining()) {
         arg0_m875945c7516f24eb.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.START_RAINING, 0.0F));
         arg0_m875945c7516f24eb.connection
            .send(new ClientboundGameEventPacket(ClientboundGameEventPacket.RAIN_LEVEL_CHANGE, arg1_m875945c7516f24eb.getRainLevel(1.0F)));
         arg0_m875945c7516f24eb.connection
            .send(new ClientboundGameEventPacket(ClientboundGameEventPacket.THUNDER_LEVEL_CHANGE, arg1_m875945c7516f24eb.getThunderLevel(1.0F)));
      }

      arg0_m875945c7516f24eb.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.LEVEL_CHUNKS_LOAD_START, 0.0F));
      this.server.tickRateManager().updateJoiningPlayer(arg0_m875945c7516f24eb);
   }

   public void broadcastAll(Packet<?> arg0_ma1ee890d86912943, ResourceKey<Level> arg1_ma1ee890d86912943) {
      for (ServerPlayer local4_2_ma1ee890d86912943 : this.players) {
         if (local4_2_ma1ee890d86912943.level().dimension() == arg1_ma1ee890d86912943) {
            local4_2_ma1ee890d86912943.connection.send(arg0_ma1ee890d86912943);
         }
      }
   }

   public PlayerList(
      MinecraftServer arg0_m384416971bf4547b,
      LayeredRegistryAccess<RegistryLayer> arg1_m384416971bf4547b,
      PlayerDataStorage arg2_m384416971bf4547b,
      int arg3_m384416971bf4547b
   ) {
      this.server = arg0_m384416971bf4547b;
      this.registries = arg1_m384416971bf4547b;
      this.maxPlayers = arg3_m384416971bf4547b;
      this.playerIo = arg2_m384416971bf4547b;
   }

   @Nullable
   public ServerPlayer getPlayer(UUID arg0_ma2e6757ee9187832) {
      return this.playersByUUID.get(arg0_ma2e6757ee9187832);
   }

   public int getSimulationDistance() {
      return this.simulationDistance;
   }

   public PlayerAdvancements getPlayerAdvancements(ServerPlayer arg0_m067bc3d10283857c) {
      UUID local2_1_m067bc3d10283857c = arg0_m067bc3d10283857c.getUUID();
      PlayerAdvancements local3_2_m067bc3d10283857c = this.advancements.get(local2_1_m067bc3d10283857c);
      if (local3_2_m067bc3d10283857c == null) {
         Path local4_3_m067bc3d10283857c = this.server.getWorldPath(LevelResource.PLAYER_ADVANCEMENTS_DIR).resolve(local2_1_m067bc3d10283857c + ".json");
         local3_2_m067bc3d10283857c = new PlayerAdvancements(
            this.server.getFixerUpper(), this, this.server.getAdvancements(), local4_3_m067bc3d10283857c, arg0_m067bc3d10283857c
         );
         this.advancements.put(local2_1_m067bc3d10283857c, local3_2_m067bc3d10283857c);
      }

      local3_2_m067bc3d10283857c.setPlayer(arg0_m067bc3d10283857c);
      return local3_2_m067bc3d10283857c;
   }

   public void sendAllPlayerInfo(ServerPlayer arg0_mdb4e4610904fa0fd) {
      arg0_mdb4e4610904fa0fd.inventoryMenu.sendAllDataToRemote();
      arg0_mdb4e4610904fa0fd.resetSentInfo();
      arg0_mdb4e4610904fa0fd.connection.send(new ClientboundSetHeldSlotPacket(arg0_mdb4e4610904fa0fd.getInventory().selected));
   }

   protected void save(ServerPlayer arg0_mb9bcce5269df7f6e) {
      this.playerIo.save(arg0_mb9bcce5269df7f6e);
      ServerStatsCounter local2_1_mb9bcce5269df7f6e = this.stats.get(arg0_mb9bcce5269df7f6e.getUUID());
      if (local2_1_mb9bcce5269df7f6e != null) {
         local2_1_mb9bcce5269df7f6e.save();
      }

      PlayerAdvancements local3_3_mb9bcce5269df7f6e = this.advancements.get(arg0_mb9bcce5269df7f6e.getUUID());
      if (local3_3_mb9bcce5269df7f6e != null) {
         local3_3_mb9bcce5269df7f6e.save();
      }
   }

   public void setAllowCommandsForAllPlayers(boolean arg0_m61285c7375ab5fc7) {
      this.allowCommandsForAllPlayers = arg0_m61285c7375ab5fc7;
   }

   @Nullable
   public ServerPlayer getPlayerByName(String arg0_mc930fca354e0b51a) {
      int local2_1_mc930fca354e0b51a = this.players.size();

      for (int local3_2_mc930fca354e0b51a = 0; local3_2_mc930fca354e0b51a < local2_1_mc930fca354e0b51a; local3_2_mc930fca354e0b51a++) {
         ServerPlayer local4_3_mc930fca354e0b51a = this.players.get(local3_2_mc930fca354e0b51a);
         if (local4_3_mc930fca354e0b51a.getGameProfile().getName().equalsIgnoreCase(arg0_mc930fca354e0b51a)) {
            return local4_3_mc930fca354e0b51a;
         }
      }

      return null;
   }

   public void broadcastChatMessage(PlayerChatMessage arg0_me586bfc8deafa36d, CommandSourceStack arg1_me586bfc8deafa36d, ChatType.Bound arg2_me586bfc8deafa36d) {
      this.broadcastChatMessage(
         arg0_me586bfc8deafa36d, arg1_me586bfc8deafa36d::shouldFilterMessageTo, arg1_me586bfc8deafa36d.getPlayer(), arg2_me586bfc8deafa36d
      );
   }

   public ServerPlayer respawn(ServerPlayer arg0_mb71d3a0b38c40ae7, boolean arg1_mb71d3a0b38c40ae7, Entity.RemovalReason arg2_mb71d3a0b38c40ae7) {
      this.players.remove(arg0_mb71d3a0b38c40ae7);
      arg0_mb71d3a0b38c40ae7.serverLevel().removePlayerImmediately(arg0_mb71d3a0b38c40ae7, arg2_mb71d3a0b38c40ae7);
      TeleportTransition local4_3_mb71d3a0b38c40ae7 = arg0_mb71d3a0b38c40ae7.findRespawnPositionAndUseSpawnBlock(
         !arg1_mb71d3a0b38c40ae7, TeleportTransition.DO_NOTHING
      );
      ServerLevel local5_4_mb71d3a0b38c40ae7 = local4_3_mb71d3a0b38c40ae7.newLevel();
      ServerPlayer local6_5_mb71d3a0b38c40ae7 = new ServerPlayer(
         this.server, local5_4_mb71d3a0b38c40ae7, arg0_mb71d3a0b38c40ae7.getGameProfile(), arg0_mb71d3a0b38c40ae7.clientInformation()
      );
      local6_5_mb71d3a0b38c40ae7.connection = arg0_mb71d3a0b38c40ae7.connection;
      local6_5_mb71d3a0b38c40ae7.restoreFrom(arg0_mb71d3a0b38c40ae7, arg1_mb71d3a0b38c40ae7);
      local6_5_mb71d3a0b38c40ae7.setId(arg0_mb71d3a0b38c40ae7.getId());
      local6_5_mb71d3a0b38c40ae7.setMainArm(arg0_mb71d3a0b38c40ae7.getMainArm());
      if (!local4_3_mb71d3a0b38c40ae7.missingRespawnBlock()) {
         local6_5_mb71d3a0b38c40ae7.copyRespawnPosition(arg0_mb71d3a0b38c40ae7);
      }

      for (String local8_8_mb71d3a0b38c40ae7 : arg0_mb71d3a0b38c40ae7.getTags()) {
         local6_5_mb71d3a0b38c40ae7.addTag(local8_8_mb71d3a0b38c40ae7);
      }

      Vec3 local7_11_mb71d3a0b38c40ae7 = local4_3_mb71d3a0b38c40ae7.position();
      local6_5_mb71d3a0b38c40ae7.moveTo(
         local7_11_mb71d3a0b38c40ae7.x,
         local7_11_mb71d3a0b38c40ae7.y,
         local7_11_mb71d3a0b38c40ae7.z,
         local4_3_mb71d3a0b38c40ae7.yRot(),
         local4_3_mb71d3a0b38c40ae7.xRot()
      );
      if (local4_3_mb71d3a0b38c40ae7.missingRespawnBlock()) {
         local6_5_mb71d3a0b38c40ae7.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.NO_RESPAWN_BLOCK_AVAILABLE, 0.0F));
      }

      byte local8_15_mb71d3a0b38c40ae7 = (byte)(arg1_mb71d3a0b38c40ae7 ? 1 : 0);
      ServerLevel local9_16_mb71d3a0b38c40ae7 = local6_5_mb71d3a0b38c40ae7.serverLevel();
      LevelData local10_17_mb71d3a0b38c40ae7 = local9_16_mb71d3a0b38c40ae7.getLevelData();
      local6_5_mb71d3a0b38c40ae7.connection
         .send(new ClientboundRespawnPacket(local6_5_mb71d3a0b38c40ae7.createCommonSpawnInfo(local9_16_mb71d3a0b38c40ae7), local8_15_mb71d3a0b38c40ae7));
      local6_5_mb71d3a0b38c40ae7.connection
         .teleport(
            local6_5_mb71d3a0b38c40ae7.getX(),
            local6_5_mb71d3a0b38c40ae7.getY(),
            local6_5_mb71d3a0b38c40ae7.getZ(),
            local6_5_mb71d3a0b38c40ae7.getYRot(),
            local6_5_mb71d3a0b38c40ae7.getXRot()
         );
      local6_5_mb71d3a0b38c40ae7.connection
         .send(new ClientboundSetDefaultSpawnPositionPacket(local5_4_mb71d3a0b38c40ae7.getSharedSpawnPos(), local5_4_mb71d3a0b38c40ae7.getSharedSpawnAngle()));
      local6_5_mb71d3a0b38c40ae7.connection
         .send(new ClientboundChangeDifficultyPacket(local10_17_mb71d3a0b38c40ae7.getDifficulty(), local10_17_mb71d3a0b38c40ae7.isDifficultyLocked()));
      local6_5_mb71d3a0b38c40ae7.connection
         .send(
            new ClientboundSetExperiencePacket(
               local6_5_mb71d3a0b38c40ae7.experienceProgress, local6_5_mb71d3a0b38c40ae7.totalExperience, local6_5_mb71d3a0b38c40ae7.experienceLevel
            )
         );
      this.sendActivePlayerEffects(local6_5_mb71d3a0b38c40ae7);
      this.sendLevelInfo(local6_5_mb71d3a0b38c40ae7, local5_4_mb71d3a0b38c40ae7);
      this.sendPlayerPermissionLevel(local6_5_mb71d3a0b38c40ae7);
      local5_4_mb71d3a0b38c40ae7.addRespawnedPlayer(local6_5_mb71d3a0b38c40ae7);
      this.players.add(local6_5_mb71d3a0b38c40ae7);
      this.playersByUUID.put(local6_5_mb71d3a0b38c40ae7.getUUID(), local6_5_mb71d3a0b38c40ae7);
      local6_5_mb71d3a0b38c40ae7.initInventoryMenu();
      local6_5_mb71d3a0b38c40ae7.setHealth(local6_5_mb71d3a0b38c40ae7.getHealth());
      BlockPos local11_18_mb71d3a0b38c40ae7 = local6_5_mb71d3a0b38c40ae7.getRespawnPosition();
      ServerLevel local12_19_mb71d3a0b38c40ae7 = this.server.getLevel(local6_5_mb71d3a0b38c40ae7.getRespawnDimension());
      if (!arg1_mb71d3a0b38c40ae7 && local11_18_mb71d3a0b38c40ae7 != null && local12_19_mb71d3a0b38c40ae7 != null) {
         BlockState local13_20_mb71d3a0b38c40ae7 = local12_19_mb71d3a0b38c40ae7.getBlockState(local11_18_mb71d3a0b38c40ae7);
         if (local13_20_mb71d3a0b38c40ae7.is(Blocks.RESPAWN_ANCHOR)) {
            local6_5_mb71d3a0b38c40ae7.connection
               .send(
                  new ClientboundSoundPacket(
                     SoundEvents.RESPAWN_ANCHOR_DEPLETE,
                     SoundSource.BLOCKS,
                     local11_18_mb71d3a0b38c40ae7.getX(),
                     local11_18_mb71d3a0b38c40ae7.getY(),
                     local11_18_mb71d3a0b38c40ae7.getZ(),
                     1.0F,
                     1.0F,
                     local5_4_mb71d3a0b38c40ae7.getRandom().nextLong()
                  )
               );
         }
      }

      return local6_5_mb71d3a0b38c40ae7;
   }
}
