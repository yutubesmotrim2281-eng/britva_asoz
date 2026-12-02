package net.minecraft.client.multiplayer;

import baritone.Baritone;
import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.event.events.BlockChangeEvent;
import baritone.api.event.events.ChatEvent;
import baritone.api.event.events.ChunkEvent;
import baritone.api.event.events.type.EventState;
import baritone.api.utils.Pair;
import baritone.api.utils.Rotation;
import baritone.cache.CachedChunk;
import britva.client.BritvaClient;
import britva.client.bot.BotSessionManager;
import britva.client.event.EventBus;
import britva.client.event.impl.OverlayRenderEvent;
import britva.client.event.impl.SystemChatEvent;
import britva.client.module.impl.player.AutoEventLoot;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.time.Instant;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.DebugQueryHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.toasts.RecipeToast;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.DemoIntroScreen;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.gui.screens.WinScreen;
import net.minecraft.client.gui.screens.achievement.StatsScreen;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.client.gui.screens.inventory.CommandBlockEditScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.HorseInventoryScreen;
import net.minecraft.client.gui.screens.multiplayer.ServerReconfigScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeUpdateListener;
import net.minecraft.client.particle.ItemPickupParticle;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.renderer.debug.BrainDebugRenderer;
import net.minecraft.client.renderer.debug.VillageSectionsDebugRenderer;
import net.minecraft.client.renderer.debug.WorldGenAttemptRenderer;
import net.minecraft.client.resources.sounds.BeeSoundInstance;
import net.minecraft.client.resources.sounds.GuardianAttackSoundInstance;
import net.minecraft.client.resources.sounds.MinecartSoundInstance;
import net.minecraft.client.resources.sounds.SnifferSoundInstance;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ArgumentSignatures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.RegistrySynchronization;
import net.minecraft.core.SectionPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.TickablePacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.LastSeenMessagesTracker;
import net.minecraft.network.chat.LocalChatSession;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.MessageSignatureCache;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.network.chat.RemoteChatSession;
import net.minecraft.network.chat.SignableCommand;
import net.minecraft.network.chat.SignedMessageBody;
import net.minecraft.network.chat.SignedMessageChain;
import net.minecraft.network.chat.SignedMessageLink;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketUtils;
import net.minecraft.network.protocol.common.ClientboundUpdateTagsPacket;
import net.minecraft.network.protocol.common.ServerboundClientInformationPacket;
import net.minecraft.network.protocol.common.custom.BeeDebugPayload;
import net.minecraft.network.protocol.common.custom.BrainDebugPayload;
import net.minecraft.network.protocol.common.custom.BreezeDebugPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.GameEventDebugPayload;
import net.minecraft.network.protocol.common.custom.GameEventListenerDebugPayload;
import net.minecraft.network.protocol.common.custom.GameTestAddMarkerDebugPayload;
import net.minecraft.network.protocol.common.custom.GameTestClearMarkersDebugPayload;
import net.minecraft.network.protocol.common.custom.GoalDebugPayload;
import net.minecraft.network.protocol.common.custom.HiveDebugPayload;
import net.minecraft.network.protocol.common.custom.NeighborUpdatesDebugPayload;
import net.minecraft.network.protocol.common.custom.PathfindingDebugPayload;
import net.minecraft.network.protocol.common.custom.PoiAddedDebugPayload;
import net.minecraft.network.protocol.common.custom.PoiRemovedDebugPayload;
import net.minecraft.network.protocol.common.custom.PoiTicketCountDebugPayload;
import net.minecraft.network.protocol.common.custom.RaidsDebugPayload;
import net.minecraft.network.protocol.common.custom.RedstoneWireOrientationsDebugPayload;
import net.minecraft.network.protocol.common.custom.StructuresDebugPayload;
import net.minecraft.network.protocol.common.custom.VillageSectionsDebugPayload;
import net.minecraft.network.protocol.common.custom.WorldGenAttemptDebugPayload;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundAddExperienceOrbPacket;
import net.minecraft.network.protocol.game.ClientboundAnimatePacket;
import net.minecraft.network.protocol.game.ClientboundAwardStatsPacket;
import net.minecraft.network.protocol.game.ClientboundBlockChangedAckPacket;
import net.minecraft.network.protocol.game.ClientboundBlockDestructionPacket;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundBlockEventPacket;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundBossEventPacket;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.network.protocol.game.ClientboundChangeDifficultyPacket;
import net.minecraft.network.protocol.game.ClientboundChunkBatchFinishedPacket;
import net.minecraft.network.protocol.game.ClientboundChunkBatchStartPacket;
import net.minecraft.network.protocol.game.ClientboundChunksBiomesPacket;
import net.minecraft.network.protocol.game.ClientboundClearTitlesPacket;
import net.minecraft.network.protocol.game.ClientboundCommandSuggestionsPacket;
import net.minecraft.network.protocol.game.ClientboundCommandsPacket;
import net.minecraft.network.protocol.game.ClientboundContainerClosePacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetDataPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.network.protocol.game.ClientboundCooldownPacket;
import net.minecraft.network.protocol.game.ClientboundCustomChatCompletionsPacket;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.network.protocol.game.ClientboundDebugSamplePacket;
import net.minecraft.network.protocol.game.ClientboundDeleteChatPacket;
import net.minecraft.network.protocol.game.ClientboundDisguisedChatPacket;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.network.protocol.game.ClientboundForgetLevelChunkPacket;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.network.protocol.game.ClientboundHorseScreenOpenPacket;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundInitializeBorderPacket;
import net.minecraft.network.protocol.game.ClientboundLevelChunkPacketData;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundLightUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundLightUpdatePacketData;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import net.minecraft.network.protocol.game.ClientboundMapItemDataPacket;
import net.minecraft.network.protocol.game.ClientboundMerchantOffersPacket;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.network.protocol.game.ClientboundMoveMinecartPacket;
import net.minecraft.network.protocol.game.ClientboundMoveVehiclePacket;
import net.minecraft.network.protocol.game.ClientboundOpenBookPacket;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import net.minecraft.network.protocol.game.ClientboundOpenSignEditorPacket;
import net.minecraft.network.protocol.game.ClientboundPlaceGhostRecipePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerAbilitiesPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerChatPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerCombatEndPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerCombatEnterPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerCombatKillPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerLookAtPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerRotationPacket;
import net.minecraft.network.protocol.game.ClientboundProjectilePowerPacket;
import net.minecraft.network.protocol.game.ClientboundRecipeBookAddPacket;
import net.minecraft.network.protocol.game.ClientboundRecipeBookRemovePacket;
import net.minecraft.network.protocol.game.ClientboundRecipeBookSettingsPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveMobEffectPacket;
import net.minecraft.network.protocol.game.ClientboundResetScorePacket;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import net.minecraft.network.protocol.game.ClientboundRotateHeadPacket;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSelectAdvancementsTabPacket;
import net.minecraft.network.protocol.game.ClientboundServerDataPacket;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetBorderCenterPacket;
import net.minecraft.network.protocol.game.ClientboundSetBorderLerpSizePacket;
import net.minecraft.network.protocol.game.ClientboundSetBorderSizePacket;
import net.minecraft.network.protocol.game.ClientboundSetBorderWarningDelayPacket;
import net.minecraft.network.protocol.game.ClientboundSetBorderWarningDistancePacket;
import net.minecraft.network.protocol.game.ClientboundSetCameraPacket;
import net.minecraft.network.protocol.game.ClientboundSetChunkCacheCenterPacket;
import net.minecraft.network.protocol.game.ClientboundSetChunkCacheRadiusPacket;
import net.minecraft.network.protocol.game.ClientboundSetCursorItemPacket;
import net.minecraft.network.protocol.game.ClientboundSetDefaultSpawnPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSetDisplayObjectivePacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityLinkPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.network.protocol.game.ClientboundSetExperiencePacket;
import net.minecraft.network.protocol.game.ClientboundSetHealthPacket;
import net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket;
import net.minecraft.network.protocol.game.ClientboundSetObjectivePacket;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.network.protocol.game.ClientboundSetPlayerInventoryPacket;
import net.minecraft.network.protocol.game.ClientboundSetPlayerTeamPacket;
import net.minecraft.network.protocol.game.ClientboundSetScorePacket;
import net.minecraft.network.protocol.game.ClientboundSetSimulationDistancePacket;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundStartConfigurationPacket;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ClientboundTabListPacket;
import net.minecraft.network.protocol.game.ClientboundTagQueryPacket;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.network.protocol.game.ClientboundTickingStatePacket;
import net.minecraft.network.protocol.game.ClientboundTickingStepPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateAdvancementsPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateRecipesPacket;
import net.minecraft.network.protocol.game.CommonPlayerSpawnInfo;
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import net.minecraft.network.protocol.game.ServerboundChatAckPacket;
import net.minecraft.network.protocol.game.ServerboundChatCommandPacket;
import net.minecraft.network.protocol.game.ServerboundChatCommandSignedPacket;
import net.minecraft.network.protocol.game.ServerboundChatPacket;
import net.minecraft.network.protocol.game.ServerboundChatSessionUpdatePacket;
import net.minecraft.network.protocol.game.ServerboundChunkBatchReceivedPacket;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.network.protocol.game.ServerboundConfigurationAcknowledgedPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundMoveVehiclePacket;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.network.protocol.game.VecDeltaCodec;
import net.minecraft.network.protocol.ping.ClientboundPongResponsePacket;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.ServerLinks;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stat;
import net.minecraft.stats.StatsCounter;
import net.minecraft.tags.TagNetworkSerialization;
import net.minecraft.util.Crypt;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.SignatureValidator;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.TickRateManager;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.ProfileKeyPair;
import net.minecraft.world.entity.player.ProfilePublicKey;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.vehicle.AbstractBoat;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.NewMinecartBehavior;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.HorseInventoryMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.crafting.RecipeAccess;
import net.minecraft.world.item.crafting.SelectableRecipe;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.entity.CommandBlockEntity;
import net.minecraft.world.level.block.entity.FuelValues;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.ScoreAccess;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.Team;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;
import sg.ClientKeyboardInput;
import sg.PlayerCombatStats;
import sg.ClientTraceLog;
import net.minecraft.network.protocol.configuration.ConfigurationProtocols;
import sg.HitParticleBursts;
import net.minecraft.client.resources.sounds.BeeFlyingSoundInstance;
import sg.BlockHitWaveState;
import net.minecraft.client.resources.sounds.BeeAggressiveSoundInstance;
import sg.NeuroBoostCoordinator;
import sg.MovementTraceRecorder;
import sg.BotDebugLog;
import sg.InventorySnapshotRecovery;

@OnlyIn(Dist.CLIENT)
public class ClientPacketListener extends ClientCommonPacketListenerImpl implements ClientGamePacketListener, TickablePacketListener {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Component UNSECURE_SERVER_TOAST_TITLE = Component.translatable("multiplayer.unsecureserver.toast.title");
   private static final Component UNSERURE_SERVER_TOAST = Component.translatable("multiplayer.unsecureserver.toast");
   private static final Component INVALID_PACKET = Component.translatable("multiplayer.disconnect.invalid_packet");
   private static final Component RECONFIGURE_SCREEN_MESSAGE = Component.translatable("connect.reconfiguring");
   private static final int PENDING_OFFSET_THRESHOLD = 64;
   public static final int TELEPORT_INTERPOLATION_THRESHOLD = 64;
   private final GameProfile localGameProfile;
   private ClientLevel level;
   private ClientLevel.ClientLevelData levelData;
   public final Map<UUID, PlayerInfo> playerInfoMap = Maps.newHashMap();
   private final Set<PlayerInfo> listedPlayers = new ReferenceOpenHashSet<>();
   private final ClientAdvancements advancements;
   private final ClientSuggestionProvider suggestionsProvider;
   private final DebugQueryHandler debugQueryHandler = new DebugQueryHandler(this);
   private int serverChunkRadius = 3;
   private int serverSimulationDistance = 3;
   private final RandomSource random = RandomSource.createThreadSafe();
   private CommandDispatcher<SharedSuggestionProvider> commands = new CommandDispatcher<>();
   private ClientRecipeContainer recipes = new ClientRecipeContainer(Map.of(), SelectableRecipe.SingleInputSet.empty());
   private final UUID id = UUID.randomUUID();
   private Set<ResourceKey<Level>> levels;
   private final RegistryAccess.Frozen registryAccess;
   private final FeatureFlagSet enabledFeatures;
   private final PotionBrewing potionBrewing;
   private FuelValues fuelValues;
   private OptionalInt removedPlayerVehicleId = OptionalInt.empty();
   @Nullable
   private LocalChatSession chatSession;
   private SignedMessageChain.Encoder signedMessageEncoder = SignedMessageChain.Encoder.UNSIGNED;
   private LastSeenMessagesTracker lastSeenMessages = new LastSeenMessagesTracker(20);
   private MessageSignatureCache messageSignatureCache = MessageSignatureCache.createDefault();
   @Nullable
   private CompletableFuture<Optional<ProfileKeyPair>> keyPairFuture;
   @Nullable
   private ClientInformation remoteClientInformation;
   private final ChunkBatchSizeCalculator chunkBatchSizeCalculator = new ChunkBatchSizeCalculator();
   private final PingDebugMonitor pingDebugMonitor;
   private final DebugSampleSubscriber debugSampleSubscriber;
   @Nullable
   private LevelLoadStatusManager levelLoadStatusManager;
   private boolean serverEnforcesSecureChat;
   private boolean seenInsecureChatWarning = false;
   private volatile boolean closed;
   private final Scoreboard scoreboard = new Scoreboard();
   private final SessionSearchTrees searchTrees = new SessionSearchTrees();
   static volatile boolean britvaTagsBound;

   @Override
   public void handleSelectAdvancementsTab(ClientboundSelectAdvancementsTabPacket arg0_m11545128c6650d46) {
      PacketUtils.ensureRunningOnSameThread(arg0_m11545128c6650d46, this, this.minecraft);
      ResourceLocation local2_1_m11545128c6650d46 = arg0_m11545128c6650d46.getTab();
      if (local2_1_m11545128c6650d46 == null) {
         this.advancements.setSelectedTab(null, false);
      } else {
         AdvancementHolder local3_3_m11545128c6650d46 = this.advancements.get(local2_1_m11545128c6650d46);
         this.advancements.setSelectedTab(local3_3_m11545128c6650d46, false);
      }
   }

   @Override
   public void handleSetCamera(ClientboundSetCameraPacket arg0_m40c4d03e30e2dfa8) {
      PacketUtils.ensureRunningOnSameThread(arg0_m40c4d03e30e2dfa8, this, this.minecraft);
      Entity local2_1_m40c4d03e30e2dfa8 = arg0_m40c4d03e30e2dfa8.getEntity(this.level);
      if (local2_1_m40c4d03e30e2dfa8 != null) {
         if (BotSessionManager.getInstance().isContextSwapped()) {
            this.minecraft.cameraEntity = local2_1_m40c4d03e30e2dfa8;
         } else {
            this.minecraft.setCameraEntity(local2_1_m40c4d03e30e2dfa8);
         }
      }
   }

   @Override
   public void handleLookAt(ClientboundPlayerLookAtPacket arg0_mb010d9ca1db3ae97) {
      PacketUtils.ensureRunningOnSameThread(arg0_mb010d9ca1db3ae97, this, this.minecraft);
      Vec3 local2_1_mb010d9ca1db3ae97 = arg0_mb010d9ca1db3ae97.getPosition(this.level);
      if (local2_1_mb010d9ca1db3ae97 != null) {
         this.minecraft.player.lookAt(arg0_mb010d9ca1db3ae97.getFromAnchor(), local2_1_mb010d9ca1db3ae97);
      }
   }

   @Override
   public void handleMoveVehicle(ClientboundMoveVehiclePacket arg0_m381eeee5b0e07e94) {
      PacketUtils.ensureRunningOnSameThread(arg0_m381eeee5b0e07e94, this, this.minecraft);
      Entity local2_1_m381eeee5b0e07e94 = this.minecraft.player.getRootVehicle();
      if (local2_1_m381eeee5b0e07e94 != this.minecraft.player && local2_1_m381eeee5b0e07e94.isControlledByLocalInstance()) {
         Vec3 local3_2_m381eeee5b0e07e94 = arg0_m381eeee5b0e07e94.position();
         Vec3 local4_3_m381eeee5b0e07e94 = new Vec3(
            local2_1_m381eeee5b0e07e94.lerpTargetX(), local2_1_m381eeee5b0e07e94.lerpTargetY(), local2_1_m381eeee5b0e07e94.lerpTargetZ()
         );
         if (local3_2_m381eeee5b0e07e94.distanceTo(local4_3_m381eeee5b0e07e94) > 1.0E-5F) {
            local2_1_m381eeee5b0e07e94.cancelLerp();
            local2_1_m381eeee5b0e07e94.absMoveTo(
               local3_2_m381eeee5b0e07e94.x(),
               local3_2_m381eeee5b0e07e94.y(),
               local3_2_m381eeee5b0e07e94.z(),
               arg0_m381eeee5b0e07e94.yRot(),
               arg0_m381eeee5b0e07e94.xRot()
            );
         }

         this.connection.send(ServerboundMoveVehiclePacket.fromEntity(local2_1_m381eeee5b0e07e94));
      }
   }

   private void sendChatAcknowledgement() {
      int local1_1_m0ea8054457e7f320 = this.lastSeenMessages.getAndClearOffset();
      if (local1_1_m0ea8054457e7f320 > 0) {
         this.send(new ServerboundChatAckPacket(local1_1_m0ea8054457e7f320));
      }
   }

   private void britvaRecenterChunks(String arg0_m4d1b72af2a731be2) {
      if (this.level != null && this.minecraft.player != null) {
         int local2_3_m4d1b72af2a731be2 = SectionPos.blockToSectionCoord(this.minecraft.player.getX());
         int local3_4_m4d1b72af2a731be2 = SectionPos.blockToSectionCoord(this.minecraft.player.getZ());
         ClientChunkCache local4_5_m4d1b72af2a731be2 = this.level.getChunkSource();
         if (local4_5_m4d1b72af2a731be2.britvaViewCenterX() != local2_3_m4d1b72af2a731be2
            || local4_5_m4d1b72af2a731be2.britvaViewCenterZ() != local3_4_m4d1b72af2a731be2) {
            sg.BotDebugLog.log(
               "chunks",
               "центр загрузки "
                  + arg0_m4d1b72af2a731be2
                  + ": "
                  + local4_5_m4d1b72af2a731be2.britvaViewCenterX()
                  + ","
                  + local4_5_m4d1b72af2a731be2.britvaViewCenterZ()
                  + " -> "
                  + local2_3_m4d1b72af2a731be2
                  + ","
                  + local3_4_m4d1b72af2a731be2
            );
            local4_5_m4d1b72af2a731be2.updateViewCenter(local2_3_m4d1b72af2a731be2, local3_4_m4d1b72af2a731be2);
         }
      }
   }

   @Override
   public void handleChunkBatchFinished(ClientboundChunkBatchFinishedPacket arg0_m0c198a6ec20640ad) {
      this.chunkBatchSizeCalculator.onBatchFinished(arg0_m0c198a6ec20640ad.batchSize());
      this.send(new ServerboundChunkBatchReceivedPacket(this.chunkBatchSizeCalculator.getDesiredChunksPerTick()));
   }

   private void queueLightRemoval(ClientboundForgetLevelChunkPacket arg0_mcf48afb1b98e7036) {
      ChunkPos local2_1_mcf48afb1b98e7036 = arg0_mcf48afb1b98e7036.pos();
      this.level
         .queueLightUpdate(
            () -> {
               LevelLightEngine local2_1_m6e6b4ef699ac3a54 = this.level.getLightEngine();
               local2_1_m6e6b4ef699ac3a54.setLightEnabled(local2_1_mcf48afb1b98e7036, false);

               for (int local3_2_m6e6b4ef699ac3a54 = local2_1_m6e6b4ef699ac3a54.getMinLightSection();
                  local3_2_m6e6b4ef699ac3a54 < local2_1_m6e6b4ef699ac3a54.getMaxLightSection();
                  local3_2_m6e6b4ef699ac3a54++
               ) {
                  SectionPos local4_3_m6e6b4ef699ac3a54 = SectionPos.of(local2_1_mcf48afb1b98e7036, local3_2_m6e6b4ef699ac3a54);
                  local2_1_m6e6b4ef699ac3a54.queueSectionData(LightLayer.BLOCK, local4_3_m6e6b4ef699ac3a54, null);
                  local2_1_m6e6b4ef699ac3a54.queueSectionData(LightLayer.SKY, local4_3_m6e6b4ef699ac3a54, null);
               }

               for (int local3_6_m6e6b4ef699ac3a54 = this.level.getMinSectionY();
                  local3_6_m6e6b4ef699ac3a54 <= this.level.getMaxSectionY();
                  local3_6_m6e6b4ef699ac3a54++
               ) {
                  local2_1_m6e6b4ef699ac3a54.updateSectionStatus(SectionPos.of(local2_1_mcf48afb1b98e7036, local3_6_m6e6b4ef699ac3a54), true);
               }
            }
         );
   }

   private void refreshRecipeBook(ClientRecipeBook arg0_m5466d518f0e11233) {
      if (!BotSessionManager.getInstance().isContextSwapped()) {
         arg0_m5466d518f0e11233.rebuildCollections();
         this.searchTrees.updateRecipes(arg0_m5466d518f0e11233, this.level);
         if (this.minecraft.screen instanceof RecipeUpdateListener local2_2_m5466d518f0e11233) {
            local2_2_m5466d518f0e11233.recipesUpdated();
         }
      }
   }

   @Override
   public void handleAddObjective(ClientboundSetObjectivePacket arg0_m80fff21dc88aec07) {
      PacketUtils.ensureRunningOnSameThread(arg0_m80fff21dc88aec07, this, this.minecraft);
      String local2_1_m80fff21dc88aec07 = arg0_m80fff21dc88aec07.getObjectiveName();
      if (arg0_m80fff21dc88aec07.getMethod() == 0) {
         this.scoreboard
            .addObjective(
               local2_1_m80fff21dc88aec07,
               ObjectiveCriteria.DUMMY,
               arg0_m80fff21dc88aec07.getDisplayName(),
               arg0_m80fff21dc88aec07.getRenderType(),
               false,
               arg0_m80fff21dc88aec07.getNumberFormat().orElse(null)
            );
      } else {
         Objective local3_3_m80fff21dc88aec07 = this.scoreboard.getObjective(local2_1_m80fff21dc88aec07);
         if (local3_3_m80fff21dc88aec07 != null) {
            if (arg0_m80fff21dc88aec07.getMethod() == 1) {
               this.scoreboard.removeObjective(local3_3_m80fff21dc88aec07);
            } else if (arg0_m80fff21dc88aec07.getMethod() == 2) {
               local3_3_m80fff21dc88aec07.setRenderType(arg0_m80fff21dc88aec07.getRenderType());
               local3_3_m80fff21dc88aec07.setDisplayName(arg0_m80fff21dc88aec07.getDisplayName());
               local3_3_m80fff21dc88aec07.setNumberFormat(arg0_m80fff21dc88aec07.getNumberFormat().orElse(null));
            }
         }
      }
   }

   @Override
   public void handleSetScore(ClientboundSetScorePacket arg0_m1786bbb9dc9187d8) {
      PacketUtils.ensureRunningOnSameThread(arg0_m1786bbb9dc9187d8, this, this.minecraft);
      String local2_1_m1786bbb9dc9187d8 = arg0_m1786bbb9dc9187d8.objectiveName();
      ScoreHolder local3_2_m1786bbb9dc9187d8 = ScoreHolder.forNameOnly(arg0_m1786bbb9dc9187d8.owner());
      Objective local4_3_m1786bbb9dc9187d8 = this.scoreboard.getObjective(local2_1_m1786bbb9dc9187d8);
      if (local4_3_m1786bbb9dc9187d8 != null) {
         ScoreAccess local5_4_m1786bbb9dc9187d8 = this.scoreboard.getOrCreatePlayerScore(local3_2_m1786bbb9dc9187d8, local4_3_m1786bbb9dc9187d8, true);
         local5_4_m1786bbb9dc9187d8.set(arg0_m1786bbb9dc9187d8.score());
         local5_4_m1786bbb9dc9187d8.display(arg0_m1786bbb9dc9187d8.display().orElse(null));
         local5_4_m1786bbb9dc9187d8.numberFormatOverride(arg0_m1786bbb9dc9187d8.numberFormat().orElse(null));
      } else {
         LOGGER.warn("Received packet for unknown scoreboard objective: {}", local2_1_m1786bbb9dc9187d8);
      }
   }

   @Override
   public void handleTitlesClear(ClientboundClearTitlesPacket arg0_m8e43a224528480cf) {
      PacketUtils.ensureRunningOnSameThread(arg0_m8e43a224528480cf, this, this.minecraft);
      this.minecraft.gui.clearTitles();
      if (arg0_m8e43a224528480cf.shouldResetTimes()) {
         this.minecraft.gui.resetTitleTimes();
      }
   }

   public void sendCommand(String arg0_m733f449b187d10d0) {
      SignableCommand<SharedSuggestionProvider> local2_1_m733f449b187d10d0 = SignableCommand.of(this.parseCommand(arg0_m733f449b187d10d0));
      if (local2_1_m733f449b187d10d0.arguments().isEmpty()) {
         this.send(new ServerboundChatCommandPacket(arg0_m733f449b187d10d0));
      } else {
         Instant local3_3_m733f449b187d10d0 = Instant.now();
         long local4_4_m733f449b187d10d0 = Crypt.SaltSupplier.getLong();
         LastSeenMessagesTracker.Update local6_5_m733f449b187d10d0 = this.lastSeenMessages.generateAndApplyUpdate();
         ArgumentSignatures local7_6_m733f449b187d10d0 = ArgumentSignatures.signCommand(
            local2_1_m733f449b187d10d0,
            arg3_md2e13a7fffba3af7 -> {
               SignedMessageBody local6_1_md2e13a7fffba3af7 = new SignedMessageBody(
                  arg3_md2e13a7fffba3af7, local3_3_m733f449b187d10d0, local4_4_m733f449b187d10d0, local6_5_m733f449b187d10d0.lastSeen()
               );
               return this.signedMessageEncoder.pack(local6_1_md2e13a7fffba3af7);
            }
         );
         this.send(
            new ServerboundChatCommandSignedPacket(
               arg0_m733f449b187d10d0, local3_3_m733f449b187d10d0, local4_4_m733f449b187d10d0, local7_6_m733f449b187d10d0, local6_5_m733f449b187d10d0.update()
            )
         );
      }
   }

   @Override
   public void handleSetEntityPassengersPacket(ClientboundSetPassengersPacket arg0_m83dca08bb5ac771b) {
      PacketUtils.ensureRunningOnSameThread(arg0_m83dca08bb5ac771b, this, this.minecraft);
      Entity local2_1_m83dca08bb5ac771b = this.level.getEntity(arg0_m83dca08bb5ac771b.getVehicle());
      if (local2_1_m83dca08bb5ac771b == null) {
         LOGGER.warn("Received passengers for unknown entity");
      } else {
         boolean local3_3_m83dca08bb5ac771b = local2_1_m83dca08bb5ac771b.hasIndirectPassenger(this.minecraft.player);
         local2_1_m83dca08bb5ac771b.ejectPassengers();

         for (int local7_5_m83dca08bb5ac771b : arg0_m83dca08bb5ac771b.getPassengers()) {
            Entity local8_6_m83dca08bb5ac771b = this.level.getEntity(local7_5_m83dca08bb5ac771b);
            if (local8_6_m83dca08bb5ac771b != null) {
               local8_6_m83dca08bb5ac771b.startRiding(local2_1_m83dca08bb5ac771b, true);
               if (local8_6_m83dca08bb5ac771b == this.minecraft.player) {
                  this.removedPlayerVehicleId = OptionalInt.empty();
                  if (!local3_3_m83dca08bb5ac771b) {
                     if (local2_1_m83dca08bb5ac771b instanceof AbstractBoat) {
                        this.minecraft.player.yRotO = local2_1_m83dca08bb5ac771b.getYRot();
                        this.minecraft.player.setYRot(local2_1_m83dca08bb5ac771b.getYRot());
                        this.minecraft.player.setYHeadRot(local2_1_m83dca08bb5ac771b.getYRot());
                     }

                     Component local9_8_m83dca08bb5ac771b = Component.translatable("mount.onboard", this.minecraft.options.keyShift.getTranslatedKeyMessage());
                     this.minecraft.gui.setOverlayMessage(local9_8_m83dca08bb5ac771b, false);
                     this.minecraft.getNarrator().sayNow(local9_8_m83dca08bb5ac771b);
                  }
               }
            }
         }
      }
   }

   public FeatureFlagSet enabledFeatures() {
      return this.enabledFeatures;
   }

   @Override
   public void handleChunkBatchStart(ClientboundChunkBatchStartPacket arg0_m8ad54f49ded65d10) {
      this.chunkBatchSizeCalculator.onBatchStart();
   }

   @Override
   public void handleTeleportEntity(ClientboundTeleportEntityPacket arg0_m79b7a8da5d4eb777) {
      PacketUtils.ensureRunningOnSameThread(arg0_m79b7a8da5d4eb777, this, this.minecraft);
      Entity local2_1_m79b7a8da5d4eb777 = this.level.getEntity(arg0_m79b7a8da5d4eb777.id());
      if (local2_1_m79b7a8da5d4eb777 == null) {
         if (this.removedPlayerVehicleId.isPresent() && this.removedPlayerVehicleId.getAsInt() == arg0_m79b7a8da5d4eb777.id()) {
            LOGGER.debug(
               "Trying to teleport entity with id {}, that was formerly player vehicle, applying teleport to player instead", arg0_m79b7a8da5d4eb777.id()
            );
            setValuesFromPositionPacket(arg0_m79b7a8da5d4eb777.change(), arg0_m79b7a8da5d4eb777.relatives(), this.minecraft.player, false);
            this.connection
               .send(
                  new ServerboundMovePlayerPacket.PosRot(
                     this.minecraft.player.getX(),
                     this.minecraft.player.getY(),
                     this.minecraft.player.getZ(),
                     this.minecraft.player.getYRot(),
                     this.minecraft.player.getXRot(),
                     false,
                     false
                  )
               );
         }
      } else {
         boolean local3_6_m79b7a8da5d4eb777 = arg0_m79b7a8da5d4eb777.relatives().contains(Relative.X)
            || arg0_m79b7a8da5d4eb777.relatives().contains(Relative.Y)
            || arg0_m79b7a8da5d4eb777.relatives().contains(Relative.Z);
         boolean local4_10_m79b7a8da5d4eb777 = this.level.isTickingEntity(local2_1_m79b7a8da5d4eb777)
            || !local2_1_m79b7a8da5d4eb777.isControlledByLocalInstance()
            || local3_6_m79b7a8da5d4eb777;
         boolean local5_11_m79b7a8da5d4eb777 = setValuesFromPositionPacket(
            arg0_m79b7a8da5d4eb777.change(), arg0_m79b7a8da5d4eb777.relatives(), local2_1_m79b7a8da5d4eb777, local4_10_m79b7a8da5d4eb777
         );
         local2_1_m79b7a8da5d4eb777.setOnGround(arg0_m79b7a8da5d4eb777.onGround());
         if (!local5_11_m79b7a8da5d4eb777 && local2_1_m79b7a8da5d4eb777.hasIndirectPassenger(this.minecraft.player)) {
            local2_1_m79b7a8da5d4eb777.positionRider(this.minecraft.player);
            this.minecraft.player.setOldPosAndRot();
            if (local2_1_m79b7a8da5d4eb777.isControlledByOrIsLocalPlayer()) {
               this.connection.send(ServerboundMoveVehiclePacket.fromEntity(local2_1_m79b7a8da5d4eb777));
            }
         }
      }
   }

   @Nullable
   public PlayerInfo getPlayerInfo(String arg0_m4bf93f26dd08fd45) {
      for (PlayerInfo local3_2_m4bf93f26dd08fd45 : this.playerInfoMap.values()) {
         if (local3_2_m4bf93f26dd08fd45.getProfile().getName().equals(arg0_m4bf93f26dd08fd45)) {
            return local3_2_m4bf93f26dd08fd45;
         }
      }

      return null;
   }

   private static ItemStack findTotem(Player arg0_m286b8ff1187cc4b2) {
      for (InteractionHand local4_2_m286b8ff1187cc4b2 : InteractionHand.values()) {
         ItemStack local5_3_m286b8ff1187cc4b2 = arg0_m286b8ff1187cc4b2.getItemInHand(local4_2_m286b8ff1187cc4b2);
         if (local5_3_m286b8ff1187cc4b2.has(DataComponents.DEATH_PROTECTION)) {
            return local5_3_m286b8ff1187cc4b2;
         }
      }

      return new ItemStack(Items.TOTEM_OF_UNDYING);
   }

   public Set<ResourceKey<Level>> levels() {
      return this.levels;
   }

   public ServerLinks serverLinks() {
      return this.serverLinks;
   }

   @Override
   public void handleBossUpdate(ClientboundBossEventPacket arg0_m67c372d8a79a3f89) {
      PacketUtils.ensureRunningOnSameThread(arg0_m67c372d8a79a3f89, this, this.minecraft);
      this.minecraft.gui.getBossOverlay().update(arg0_m67c372d8a79a3f89);
   }

   @Override
   public void handleSetTime(ClientboundSetTimePacket arg0_m294ab4ba2bd3fd6e) {
      PacketUtils.ensureRunningOnSameThread(arg0_m294ab4ba2bd3fd6e, this, this.minecraft);
      this.level.setTimeFromServer(arg0_m294ab4ba2bd3fd6e.gameTime(), arg0_m294ab4ba2bd3fd6e.dayTime(), arg0_m294ab4ba2bd3fd6e.tickDayTime());
      this.telemetryManager.setTime(arg0_m294ab4ba2bd3fd6e.gameTime());
   }

   public Connection getConnection() {
      return this.connection;
   }

   private void updateLevelChunk(int arg0_m01c5c52adc46885d, int arg1_m01c5c52adc46885d, ClientboundLevelChunkPacketData arg2_m01c5c52adc46885d) {
      this.level
         .getChunkSource()
         .replaceWithPacketData(
            arg0_m01c5c52adc46885d,
            arg1_m01c5c52adc46885d,
            arg2_m01c5c52adc46885d.getReadBuffer(),
            arg2_m01c5c52adc46885d.getHeightmaps(),
            arg2_m01c5c52adc46885d.getBlockEntitiesTagsConsumer(arg0_m01c5c52adc46885d, arg1_m01c5c52adc46885d)
         );
   }

   @Override
   public void handleMerchantOffers(ClientboundMerchantOffersPacket arg0_mc7789fcadf574da7) {
      PacketUtils.ensureRunningOnSameThread(arg0_mc7789fcadf574da7, this, this.minecraft);
      AbstractContainerMenu local2_1_mc7789fcadf574da7 = this.minecraft.player.containerMenu;
      if (arg0_mc7789fcadf574da7.getContainerId() == local2_1_mc7789fcadf574da7.containerId
         && local2_1_mc7789fcadf574da7 instanceof MerchantMenu local3_2_mc7789fcadf574da7) {
         local3_2_mc7789fcadf574da7.setOffers(arg0_mc7789fcadf574da7.getOffers());
         local3_2_mc7789fcadf574da7.setXp(arg0_mc7789fcadf574da7.getVillagerXp());
         local3_2_mc7789fcadf574da7.setMerchantLevel(arg0_mc7789fcadf574da7.getVillagerLevel());
         local3_2_mc7789fcadf574da7.setShowProgressBar(arg0_mc7789fcadf574da7.showProgress());
         local3_2_mc7789fcadf574da7.setCanRestock(arg0_mc7789fcadf574da7.canRestock());
      }
   }

   @Override
   public void handleLightUpdatePacket(ClientboundLightUpdatePacket arg0_ma4fd1f7b6d9cd93d) {
      PacketUtils.ensureRunningOnSameThread(arg0_ma4fd1f7b6d9cd93d, this, this.minecraft);
      int local2_1_ma4fd1f7b6d9cd93d = arg0_ma4fd1f7b6d9cd93d.getX();
      int local3_2_ma4fd1f7b6d9cd93d = arg0_ma4fd1f7b6d9cd93d.getZ();
      ClientboundLightUpdatePacketData local4_3_ma4fd1f7b6d9cd93d = arg0_ma4fd1f7b6d9cd93d.getLightData();
      this.level.queueLightUpdate(() -> this.applyLightData(local2_1_ma4fd1f7b6d9cd93d, local3_2_ma4fd1f7b6d9cd93d, local4_3_ma4fd1f7b6d9cd93d, true));
   }

   @Override
   public void handlePongResponse(ClientboundPongResponsePacket arg0_md3e6d2ce6e0ffb1f) {
      this.pingDebugMonitor.onPongReceived(arg0_md3e6d2ce6e0ffb1f);
   }

   @Override
   public void handleRecipeBookAdd(ClientboundRecipeBookAddPacket arg0_md5cd6f7e4eea215c) {
      PacketUtils.ensureRunningOnSameThread(arg0_md5cd6f7e4eea215c, this, this.minecraft);
      ClientRecipeBook local2_1_md5cd6f7e4eea215c = this.minecraft.player.getRecipeBook();
      if (arg0_md5cd6f7e4eea215c.replace()) {
         local2_1_md5cd6f7e4eea215c.clear();
      }

      for (ClientboundRecipeBookAddPacket.Entry local4_4_md5cd6f7e4eea215c : arg0_md5cd6f7e4eea215c.entries()) {
         local2_1_md5cd6f7e4eea215c.add(local4_4_md5cd6f7e4eea215c.contents());
         if (local4_4_md5cd6f7e4eea215c.highlight()) {
            local2_1_md5cd6f7e4eea215c.addHighlight(local4_4_md5cd6f7e4eea215c.contents().id());
         }

         if (local4_4_md5cd6f7e4eea215c.notification()) {
            RecipeToast.addOrUpdate(this.minecraft.getToastManager(), local4_4_md5cd6f7e4eea215c.contents().display());
         }
      }

      this.refreshRecipeBook(local2_1_md5cd6f7e4eea215c);
   }

   private void startWaitingForNewLevel(
      LocalPlayer arg0_mf5b463db7971cd82, ClientLevel arg1_mf5b463db7971cd82, ReceivingLevelScreen.Reason arg2_mf5b463db7971cd82
   ) {
      this.levelLoadStatusManager = new LevelLoadStatusManager(arg0_mf5b463db7971cd82, arg1_mf5b463db7971cd82, this.minecraft.levelRenderer);
      this.minecraft.setScreen(new ReceivingLevelScreen(this.levelLoadStatusManager::levelReady, arg2_mf5b463db7971cd82));
   }

   @Override
   public void handleCommandSuggestions(ClientboundCommandSuggestionsPacket arg0_m41a5fb060ef92971) {
      PacketUtils.ensureRunningOnSameThread(arg0_m41a5fb060ef92971, this, this.minecraft);
      this.suggestionsProvider.completeCustomSuggestions(arg0_m41a5fb060ef92971.id(), arg0_m41a5fb060ef92971.toSuggestions());
   }

   private void setKeyPair(ProfileKeyPair arg0_mf23902f5675687b8) {
      if (this.minecraft.isLocalPlayer(this.localGameProfile.getId())
         && (this.chatSession == null || !this.chatSession.keyPair().equals(arg0_mf23902f5675687b8))) {
         this.chatSession = LocalChatSession.create(arg0_mf23902f5675687b8);
         this.signedMessageEncoder = this.chatSession.createMessageEncoder(this.localGameProfile.getId());
         this.send(new ServerboundChatSessionUpdatePacket(this.chatSession.asRemote().asData()));
      }
   }

   public ClientPacketListener(Minecraft arg0_ma7ff049370dd95f8, Connection arg1_ma7ff049370dd95f8, CommonListenerCookie arg2_ma7ff049370dd95f8) {
      super(arg0_ma7ff049370dd95f8, arg1_ma7ff049370dd95f8, arg2_ma7ff049370dd95f8);
      this.localGameProfile = arg2_ma7ff049370dd95f8.localGameProfile();
      this.registryAccess = arg2_ma7ff049370dd95f8.receivedRegistries();
      this.enabledFeatures = arg2_ma7ff049370dd95f8.enabledFeatures();
      this.advancements = new ClientAdvancements(arg0_ma7ff049370dd95f8, this.telemetryManager);
      this.suggestionsProvider = new ClientSuggestionProvider(this, arg0_ma7ff049370dd95f8);
      this.pingDebugMonitor = new PingDebugMonitor(this, arg0_ma7ff049370dd95f8.getDebugOverlay().getPingLogger());
      this.debugSampleSubscriber = new DebugSampleSubscriber(this, arg0_ma7ff049370dd95f8.getDebugOverlay());
      if (arg2_ma7ff049370dd95f8.chatState() != null) {
         arg0_ma7ff049370dd95f8.gui.getChat().restoreState(arg2_ma7ff049370dd95f8.chatState());
      }

      this.potionBrewing = PotionBrewing.bootstrap(this.enabledFeatures);
      this.fuelValues = FuelValues.vanillaBurnTimes(arg2_ma7ff049370dd95f8.receivedRegistries(), this.enabledFeatures);
   }

   @Override
   public void tick() {
      if (this.chatSession != null && this.minecraft.getProfileKeyPairManager().shouldRefreshKeyPair()) {
         this.prepareKeyPair();
      }

      if (this.keyPairFuture != null && this.keyPairFuture.isDone()) {
         this.keyPairFuture.join().ifPresent(this::setKeyPair);
         this.keyPairFuture = null;
      }

      this.sendDeferredPackets();
      if (this.minecraft.getDebugOverlay().showNetworkCharts()) {
         this.pingDebugMonitor.tick();
      }

      this.debugSampleSubscriber.tick();
      this.telemetryManager.tick();
      if (this.levelLoadStatusManager != null) {
         this.levelLoadStatusManager.tick();
         if (this.levelLoadStatusManager.levelReady() && !this.minecraft.player.hasClientLoaded()) {
            this.connection.send(new ServerboundPlayerLoadedPacket());
            this.minecraft.player.setClientLoaded(true);
         }
      }
   }

   @Override
   public void handleSetEntityData(ClientboundSetEntityDataPacket arg0_m1b373d0c689ad4f7) {
      PacketUtils.ensureRunningOnSameThread(arg0_m1b373d0c689ad4f7, this, this.minecraft);
      Entity local2_1_m1b373d0c689ad4f7 = this.level.getEntity(arg0_m1b373d0c689ad4f7.id());
      if (local2_1_m1b373d0c689ad4f7 != null) {
         local2_1_m1b373d0c689ad4f7.getEntityData().assignValues(arg0_m1b373d0c689ad4f7.packedItems());
      }
   }

   public ClientAdvancements getAdvancements() {
      return this.advancements;
   }

   @Override
   public void handleUpdateRecipes(ClientboundUpdateRecipesPacket arg0_m6b200244768ae366) {
      PacketUtils.ensureRunningOnSameThread(arg0_m6b200244768ae366, this, this.minecraft);
      this.recipes = new ClientRecipeContainer(arg0_m6b200244768ae366.itemSets(), arg0_m6b200244768ae366.stonecutterRecipes());
   }

   public UUID getId() {
      return this.id;
   }

   @Override
   public void handleOpenBook(ClientboundOpenBookPacket arg0_maf3a99a8ecfa8b8e) {
      PacketUtils.ensureRunningOnSameThread(arg0_maf3a99a8ecfa8b8e, this, this.minecraft);
      ItemStack local2_1_maf3a99a8ecfa8b8e = this.minecraft.player.getItemInHand(arg0_maf3a99a8ecfa8b8e.getHand());
      BookViewScreen.BookAccess local3_2_maf3a99a8ecfa8b8e = BookViewScreen.BookAccess.fromItem(local2_1_maf3a99a8ecfa8b8e);
      if (local3_2_maf3a99a8ecfa8b8e != null) {
         this.minecraft.setScreen(new BookViewScreen(local3_2_maf3a99a8ecfa8b8e));
      }
   }

   @Override
   public void handleSetBorderWarningDistance(ClientboundSetBorderWarningDistancePacket arg0_m70f5da6f7e1746cc) {
      PacketUtils.ensureRunningOnSameThread(arg0_m70f5da6f7e1746cc, this, this.minecraft);
      this.level.getWorldBorder().setWarningBlocks(arg0_m70f5da6f7e1746cc.getWarningBlocks());
   }

   @Override
   public void handleMapItemData(ClientboundMapItemDataPacket arg0_mea9cd92fa37764cb) {
      PacketUtils.ensureRunningOnSameThread(arg0_mea9cd92fa37764cb, this, this.minecraft);
      MapId local2_1_mea9cd92fa37764cb = arg0_mea9cd92fa37764cb.mapId();
      MapItemSavedData local3_2_mea9cd92fa37764cb = this.minecraft.level.getMapData(local2_1_mea9cd92fa37764cb);
      if (local3_2_mea9cd92fa37764cb == null) {
         local3_2_mea9cd92fa37764cb = MapItemSavedData.createForClient(
            arg0_mea9cd92fa37764cb.scale(), arg0_mea9cd92fa37764cb.locked(), this.minecraft.level.dimension()
         );
         this.minecraft.level.overrideMapData(local2_1_mea9cd92fa37764cb, local3_2_mea9cd92fa37764cb);
      }

      arg0_mea9cd92fa37764cb.applyToMap(local3_2_mea9cd92fa37764cb);
      this.minecraft.getMapTextureManager().update(local2_1_mea9cd92fa37764cb, local3_2_mea9cd92fa37764cb);
   }

   public GameProfile getLocalGameProfile() {
      return this.localGameProfile;
   }

   @Override
   public void handleLogin(ClientboundLoginPacket arg0_mebf6f3450093d35c) {
      PacketUtils.ensureRunningOnSameThread(arg0_mebf6f3450093d35c, this, this.minecraft);
      sg.ClientTraceLog.log("handleLogin", "пришёл вход в мир, строим ClientLevel");
      this.minecraft.gameMode = new MultiPlayerGameMode(this.minecraft, this);
      CommonPlayerSpawnInfo local2_1_mebf6f3450093d35c = arg0_mebf6f3450093d35c.commonPlayerSpawnInfo();
      List<ResourceKey<Level>> local3_2_mebf6f3450093d35c = Lists.newArrayList(arg0_mebf6f3450093d35c.levels());
      Collections.shuffle(local3_2_mebf6f3450093d35c);
      this.levels = Sets.newLinkedHashSet(local3_2_mebf6f3450093d35c);
      ResourceKey<Level> local4_3_mebf6f3450093d35c = local2_1_mebf6f3450093d35c.dimension();
      Holder<DimensionType> local5_4_mebf6f3450093d35c = local2_1_mebf6f3450093d35c.dimensionType();
      this.serverChunkRadius = arg0_mebf6f3450093d35c.chunkRadius();
      this.serverSimulationDistance = arg0_mebf6f3450093d35c.simulationDistance();
      boolean local6_5_mebf6f3450093d35c = local2_1_mebf6f3450093d35c.isDebug();
      boolean local7_6_mebf6f3450093d35c = local2_1_mebf6f3450093d35c.isFlat();
      int local8_7_mebf6f3450093d35c = local2_1_mebf6f3450093d35c.seaLevel();
      ClientLevel.ClientLevelData local9_8_mebf6f3450093d35c = new ClientLevel.ClientLevelData(
         Difficulty.NORMAL, arg0_mebf6f3450093d35c.hardcore(), local7_6_mebf6f3450093d35c
      );
      this.levelData = local9_8_mebf6f3450093d35c;
      this.level = new ClientLevel(
         this,
         local9_8_mebf6f3450093d35c,
         local4_3_mebf6f3450093d35c,
         local5_4_mebf6f3450093d35c,
         this.serverChunkRadius,
         this.serverSimulationDistance,
         this.minecraft.levelRenderer,
         local6_5_mebf6f3450093d35c,
         local2_1_mebf6f3450093d35c.seed(),
         local8_7_mebf6f3450093d35c
      );
      this.minecraft.setLevel(this.level, ReceivingLevelScreen.Reason.OTHER);
      if (this.minecraft.player == null) {
         this.minecraft.player = this.minecraft.gameMode.createPlayer(this.level, new StatsCounter(), new ClientRecipeBook());
         this.minecraft.player.setYRot(-180.0F);
         if (this.minecraft.getSingleplayerServer() != null) {
            this.minecraft.getSingleplayerServer().setUUID(this.minecraft.player.getUUID());
         }
      }

      if (!BotSessionManager.getInstance().isContextSwapped()) {
         this.minecraft.debugRenderer.clear();
      }

      this.minecraft.player.resetPos();
      this.minecraft.player.setId(arg0_mebf6f3450093d35c.playerId());
      this.level.addEntity(this.minecraft.player);
      this.minecraft.player.input = new sg.ClientKeyboardInput(Minecraft.getInstance().options);
      this.minecraft.gameMode.adjustPlayer(this.minecraft.player);
      this.minecraft.cameraEntity = this.minecraft.player;
      this.startWaitingForNewLevel(this.minecraft.player, this.level, ReceivingLevelScreen.Reason.OTHER);
      this.minecraft.player.setReducedDebugInfo(arg0_mebf6f3450093d35c.reducedDebugInfo());
      this.minecraft.player.setShowDeathScreen(arg0_mebf6f3450093d35c.showDeathScreen());
      this.minecraft.player.setDoLimitedCrafting(arg0_mebf6f3450093d35c.doLimitedCrafting());
      this.minecraft.player.setLastDeathLocation(local2_1_mebf6f3450093d35c.lastDeathLocation());
      this.minecraft.player.setPortalCooldown(local2_1_mebf6f3450093d35c.portalCooldown());
      this.minecraft.gameMode.setLocalMode(local2_1_mebf6f3450093d35c.gameType(), local2_1_mebf6f3450093d35c.previousGameType());
      if (!BotSessionManager.getInstance().isContextSwapped()) {
         this.minecraft.options.setServerRenderDistance(arg0_mebf6f3450093d35c.chunkRadius());
      }

      this.chatSession = null;
      this.lastSeenMessages = new LastSeenMessagesTracker(20);
      this.messageSignatureCache = MessageSignatureCache.createDefault();
      if (this.connection.isEncrypted()) {
         this.prepareKeyPair();
      }

      this.telemetryManager.onPlayerInfoReceived(local2_1_mebf6f3450093d35c.gameType(), arg0_mebf6f3450093d35c.hardcore());
      this.minecraft.quickPlayLog().log(this.minecraft);
      this.serverEnforcesSecureChat = arg0_mebf6f3450093d35c.enforcesSecureChat();
      if (this.serverData != null && !this.seenInsecureChatWarning && !this.enforcesSecureChat()) {
         this.seenInsecureChatWarning = true;
      }
   }

   @Override
   public void handlePlayerCombatEnd(ClientboundPlayerCombatEndPacket arg0_m16297f397bc13cb1) {
   }

   private void applyLightData(
      int arg0_m6b6971894406df4d, int arg1_m6b6971894406df4d, ClientboundLightUpdatePacketData arg2_m6b6971894406df4d, boolean arg3_m6b6971894406df4d
   ) {
      LevelLightEngine local5_1_m6b6971894406df4d = this.level.getChunkSource().getLightEngine();
      BitSet local6_2_m6b6971894406df4d = arg2_m6b6971894406df4d.getSkyYMask();
      BitSet local7_3_m6b6971894406df4d = arg2_m6b6971894406df4d.getEmptySkyYMask();
      Iterator<byte[]> local8_4_m6b6971894406df4d = arg2_m6b6971894406df4d.getSkyUpdates().iterator();
      this.readSectionList(
         arg0_m6b6971894406df4d,
         arg1_m6b6971894406df4d,
         local5_1_m6b6971894406df4d,
         LightLayer.SKY,
         local6_2_m6b6971894406df4d,
         local7_3_m6b6971894406df4d,
         local8_4_m6b6971894406df4d,
         arg3_m6b6971894406df4d
      );
      BitSet local9_5_m6b6971894406df4d = arg2_m6b6971894406df4d.getBlockYMask();
      BitSet local10_6_m6b6971894406df4d = arg2_m6b6971894406df4d.getEmptyBlockYMask();
      Iterator<byte[]> local11_7_m6b6971894406df4d = arg2_m6b6971894406df4d.getBlockUpdates().iterator();
      this.readSectionList(
         arg0_m6b6971894406df4d,
         arg1_m6b6971894406df4d,
         local5_1_m6b6971894406df4d,
         LightLayer.BLOCK,
         local9_5_m6b6971894406df4d,
         local10_6_m6b6971894406df4d,
         local11_7_m6b6971894406df4d,
         arg3_m6b6971894406df4d
      );
      local5_1_m6b6971894406df4d.setLightEnabled(new ChunkPos(arg0_m6b6971894406df4d, arg1_m6b6971894406df4d), true);
   }

   private static boolean setValuesFromPositionPacket(
      PositionMoveRotation arg0_m0e2ba7de89fbd255, Set<Relative> arg1_m0e2ba7de89fbd255, Entity arg2_m0e2ba7de89fbd255, boolean arg3_m0e2ba7de89fbd255
   ) {
      PositionMoveRotation local4_1_m0e2ba7de89fbd255 = PositionMoveRotation.ofEntityUsingLerpTarget(arg2_m0e2ba7de89fbd255);
      PositionMoveRotation local5_2_m0e2ba7de89fbd255 = PositionMoveRotation.calculateAbsolute(
         local4_1_m0e2ba7de89fbd255, arg0_m0e2ba7de89fbd255, arg1_m0e2ba7de89fbd255
      );
      boolean local6_5_m0e2ba7de89fbd255 = local4_1_m0e2ba7de89fbd255.position().distanceToSqr(local5_2_m0e2ba7de89fbd255.position()) > 4096.0;
      if (arg3_m0e2ba7de89fbd255 && !local6_5_m0e2ba7de89fbd255) {
         arg2_m0e2ba7de89fbd255.lerpTo(
            local5_2_m0e2ba7de89fbd255.position().x(),
            local5_2_m0e2ba7de89fbd255.position().y(),
            local5_2_m0e2ba7de89fbd255.position().z(),
            local5_2_m0e2ba7de89fbd255.yRot(),
            local5_2_m0e2ba7de89fbd255.xRot(),
            3
         );
         arg2_m0e2ba7de89fbd255.setDeltaMovement(local5_2_m0e2ba7de89fbd255.deltaMovement());
         return true;
      } else {
         arg2_m0e2ba7de89fbd255.setPos(local5_2_m0e2ba7de89fbd255.position());
         arg2_m0e2ba7de89fbd255.setDeltaMovement(local5_2_m0e2ba7de89fbd255.deltaMovement());
         arg2_m0e2ba7de89fbd255.setYRot(local5_2_m0e2ba7de89fbd255.yRot());
         arg2_m0e2ba7de89fbd255.setXRot(local5_2_m0e2ba7de89fbd255.xRot());
         PositionMoveRotation local7_7_m0e2ba7de89fbd255 = new PositionMoveRotation(
            arg2_m0e2ba7de89fbd255.oldPosition(), Vec3.ZERO, arg2_m0e2ba7de89fbd255.yRotO, arg2_m0e2ba7de89fbd255.xRotO
         );
         PositionMoveRotation local8_8_m0e2ba7de89fbd255 = PositionMoveRotation.calculateAbsolute(
            local7_7_m0e2ba7de89fbd255, arg0_m0e2ba7de89fbd255, arg1_m0e2ba7de89fbd255
         );
         arg2_m0e2ba7de89fbd255.setOldPosAndRot(local8_8_m0e2ba7de89fbd255.position(), local8_8_m0e2ba7de89fbd255.yRot(), local8_8_m0e2ba7de89fbd255.xRot());
         return false;
      }
   }

   @Override
   public void handleSystemChat(ClientboundSystemChatPacket arg0_mca4ee1a56007c0f2) {
      PacketUtils.ensureRunningOnSameThread(arg0_mca4ee1a56007c0f2, this, this.minecraft);
      String local2_1_mca4ee1a56007c0f2 = arg0_mca4ee1a56007c0f2.content().getString();
      if (local2_1_mca4ee1a56007c0f2.contains("Помянем") || local2_1_mca4ee1a56007c0f2.contains("Вы погибли")) {
         sg.InventorySnapshotRecovery.onDeath(this.minecraft.player);
      }

      EventBus.getInstance().post(new SystemChatEvent(arg0_mca4ee1a56007c0f2.content()));
      this.minecraft.getChatListener().handleSystemMessage(arg0_mca4ee1a56007c0f2.content(), arg0_mca4ee1a56007c0f2.overlay());
   }

   @Override
   public void handleSetHeldSlot(ClientboundSetHeldSlotPacket arg0_m1a50b58af51a2152) {
      PacketUtils.ensureRunningOnSameThread(arg0_m1a50b58af51a2152, this, this.minecraft);
      if (Inventory.isHotbarSlot(arg0_m1a50b58af51a2152.slot())) {
         this.minecraft.player.getInventory().selected = arg0_m1a50b58af51a2152.slot();
      }
   }

   @Override
   public void handlePlayerInfoUpdate(ClientboundPlayerInfoUpdatePacket arg0_m98c1a5a06cdb9abe) {
      PacketUtils.ensureRunningOnSameThread(arg0_m98c1a5a06cdb9abe, this, this.minecraft);

      for (ClientboundPlayerInfoUpdatePacket.Entry local3_2_m98c1a5a06cdb9abe : arg0_m98c1a5a06cdb9abe.newEntries()) {
         PlayerInfo local4_3_m98c1a5a06cdb9abe = new PlayerInfo(Objects.requireNonNull(local3_2_m98c1a5a06cdb9abe.profile()), this.enforcesSecureChat());
         if (this.playerInfoMap.putIfAbsent(local3_2_m98c1a5a06cdb9abe.profileId(), local4_3_m98c1a5a06cdb9abe) == null) {
            this.minecraft.getPlayerSocialManager().addPlayer(local4_3_m98c1a5a06cdb9abe);
         }
      }

      for (ClientboundPlayerInfoUpdatePacket.Entry local3_7_m98c1a5a06cdb9abe : arg0_m98c1a5a06cdb9abe.entries()) {
         PlayerInfo local4_8_m98c1a5a06cdb9abe = this.playerInfoMap.get(local3_7_m98c1a5a06cdb9abe.profileId());
         if (local4_8_m98c1a5a06cdb9abe != null) {
            for (ClientboundPlayerInfoUpdatePacket.Action local6_11_m98c1a5a06cdb9abe : arg0_m98c1a5a06cdb9abe.actions()) {
               this.applyPlayerInfoUpdate(local6_11_m98c1a5a06cdb9abe, local3_7_m98c1a5a06cdb9abe, local4_8_m98c1a5a06cdb9abe);
            }
         }
      }
   }

   @Override
   public void handleChunkBlocksUpdate(ClientboundSectionBlocksUpdatePacket arg0_m03919aa456fedaa1) {
      PacketUtils.ensureRunningOnSameThread(arg0_m03919aa456fedaa1, this, this.minecraft);
      arg0_m03919aa456fedaa1.runUpdates(
         (arg0_m0d9f96e70ccd4037, arg1_m0d9f96e70ccd4037) -> this.level.setServerVerifiedBlockState(arg0_m0d9f96e70ccd4037, arg1_m0d9f96e70ccd4037, 19)
      );
      IBaritone local2_1_m03919aa456fedaa1 = BaritoneAPI.getProvider().getBaritoneForConnection(this);
      if (local2_1_m03919aa456fedaa1 != null) {
         List<Pair<BlockPos, BlockState>> local3_3_m03919aa456fedaa1 = new ArrayList<>();
         arg0_m03919aa456fedaa1.runUpdates(
            (arg1_ma24f3cf54cc34961, arg2_ma24f3cf54cc34961) -> local3_3_m03919aa456fedaa1.add(
               new Pair<>(arg1_ma24f3cf54cc34961.immutable(), arg2_ma24f3cf54cc34961)
            )
         );
         if (!local3_3_m03919aa456fedaa1.isEmpty()) {
            local2_1_m03919aa456fedaa1.getGameEventHandler()
               .onBlockChange(new BlockChangeEvent(new ChunkPos(local3_3_m03919aa456fedaa1.get(0).first()), local3_3_m03919aa456fedaa1));
         }
      }
   }

   @Override
   public void handleContainerContent(ClientboundContainerSetContentPacket arg0_m07c448ef63cd626f) {
      PacketUtils.ensureRunningOnSameThread(arg0_m07c448ef63cd626f, this, this.minecraft);
      Player local2_1_m07c448ef63cd626f = this.minecraft.player;
      int local3_2_m07c448ef63cd626f = 0;

      for (ItemStack local5_4_m07c448ef63cd626f : arg0_m07c448ef63cd626f.getItems()) {
         if (!local5_4_m07c448ef63cd626f.isEmpty()) {
            local3_2_m07c448ef63cd626f++;
         }
      }

      sg.BotDebugLog.log(
         "container",
         "содержимое окна "
            + arg0_m07c448ef63cd626f.getContainerId()
            + " -> "
            + (local2_1_m07c448ef63cd626f == null ? "?" : local2_1_m07c448ef63cd626f.getGameProfile().getName())
            + ", слотов "
            + arg0_m07c448ef63cd626f.getItems().size()
            + ", непустых "
            + local3_2_m07c448ef63cd626f
      );
      if (arg0_m07c448ef63cd626f.getContainerId() == 0) {
         local3_2_m07c448ef63cd626f = 0;

         for (int local4_11_m07c448ef63cd626f = 0;
            local4_11_m07c448ef63cd626f < local2_1_m07c448ef63cd626f.getInventory().getContainerSize();
            local4_11_m07c448ef63cd626f++
         ) {
            if (!local2_1_m07c448ef63cd626f.getInventory().getItem(local4_11_m07c448ef63cd626f).isEmpty()) {
               local3_2_m07c448ef63cd626f++;
            }
         }

         boolean local4_14_m07c448ef63cd626f = true;

         for (ItemStack local6_16_m07c448ef63cd626f : arg0_m07c448ef63cd626f.getItems()) {
            if (!local6_16_m07c448ef63cd626f.isEmpty()) {
               local4_14_m07c448ef63cd626f = false;
               break;
            }
         }

         local2_1_m07c448ef63cd626f.inventoryMenu
            .initializeContents(arg0_m07c448ef63cd626f.getStateId(), arg0_m07c448ef63cd626f.getItems(), arg0_m07c448ef63cd626f.getCarriedItem());
         if (local3_2_m07c448ef63cd626f > 0 && local4_14_m07c448ef63cd626f && !local2_1_m07c448ef63cd626f.isDeadOrDying()) {
            sg.InventorySnapshotRecovery.logEmptyWindow(local2_1_m07c448ef63cd626f, local3_2_m07c448ef63cd626f);
         }
      } else if (arg0_m07c448ef63cd626f.getContainerId() == local2_1_m07c448ef63cd626f.containerMenu.containerId) {
         local2_1_m07c448ef63cd626f.containerMenu
            .initializeContents(arg0_m07c448ef63cd626f.getStateId(), arg0_m07c448ef63cd626f.getItems(), arg0_m07c448ef63cd626f.getCarriedItem());
      } else {
         sg.BotDebugLog.log(
            "container",
            "содержимое окна "
               + arg0_m07c448ef63cd626f.getContainerId()
               + " выброшено: у клиента открыт "
               + local2_1_m07c448ef63cd626f.containerMenu.containerId
               + ", предметов в пакете "
               + arg0_m07c448ef63cd626f.getItems().size()
         );
      }
   }

   @Override
   public void handleCustomPayload(CustomPacketPayload arg0_md94f44e42653c40e) {
      if (arg0_md94f44e42653c40e instanceof PathfindingDebugPayload local2_1_md94f44e42653c40e) {
         this.minecraft
            .debugRenderer
            .pathfindingRenderer
            .addPath(local2_1_md94f44e42653c40e.entityId(), local2_1_md94f44e42653c40e.path(), local2_1_md94f44e42653c40e.maxNodeDistance());
      } else if (arg0_md94f44e42653c40e instanceof NeighborUpdatesDebugPayload local3_3_md94f44e42653c40e) {
         this.minecraft.debugRenderer.neighborsUpdateRenderer.addUpdate(local3_3_md94f44e42653c40e.time(), local3_3_md94f44e42653c40e.pos());
      } else if (arg0_md94f44e42653c40e instanceof RedstoneWireOrientationsDebugPayload local4_5_md94f44e42653c40e) {
         this.minecraft.debugRenderer.redstoneWireOrientationsRenderer.addWireOrientations(local4_5_md94f44e42653c40e);
      } else if (arg0_md94f44e42653c40e instanceof StructuresDebugPayload local5_7_md94f44e42653c40e) {
         this.minecraft
            .debugRenderer
            .structureRenderer
            .addBoundingBox(local5_7_md94f44e42653c40e.mainBB(), local5_7_md94f44e42653c40e.pieces(), local5_7_md94f44e42653c40e.dimension());
      } else if (arg0_md94f44e42653c40e instanceof WorldGenAttemptDebugPayload local6_9_md94f44e42653c40e) {
         ((WorldGenAttemptRenderer)this.minecraft.debugRenderer.worldGenAttemptRenderer)
            .addPos(
               local6_9_md94f44e42653c40e.pos(),
               local6_9_md94f44e42653c40e.scale(),
               local6_9_md94f44e42653c40e.red(),
               local6_9_md94f44e42653c40e.green(),
               local6_9_md94f44e42653c40e.blue(),
               local6_9_md94f44e42653c40e.alpha()
            );
      } else if (arg0_md94f44e42653c40e instanceof PoiTicketCountDebugPayload local7_11_md94f44e42653c40e) {
         this.minecraft.debugRenderer.brainDebugRenderer.setFreeTicketCount(local7_11_md94f44e42653c40e.pos(), local7_11_md94f44e42653c40e.freeTicketCount());
      } else if (arg0_md94f44e42653c40e instanceof PoiAddedDebugPayload local8_13_md94f44e42653c40e) {
         BrainDebugRenderer.PoiInfo local20_14_md94f44e42653c40e = new BrainDebugRenderer.PoiInfo(
            local8_13_md94f44e42653c40e.pos(), local8_13_md94f44e42653c40e.poiType(), local8_13_md94f44e42653c40e.freeTicketCount()
         );
         this.minecraft.debugRenderer.brainDebugRenderer.addPoi(local20_14_md94f44e42653c40e);
      } else if (arg0_md94f44e42653c40e instanceof PoiRemovedDebugPayload local9_17_md94f44e42653c40e) {
         this.minecraft.debugRenderer.brainDebugRenderer.removePoi(local9_17_md94f44e42653c40e.pos());
      } else if (arg0_md94f44e42653c40e instanceof VillageSectionsDebugPayload local10_19_md94f44e42653c40e) {
         VillageSectionsDebugRenderer local20_20_md94f44e42653c40e = this.minecraft.debugRenderer.villageSectionsDebugRenderer;
         local10_19_md94f44e42653c40e.villageChunks().forEach(local20_20_md94f44e42653c40e::setVillageSection);
         local10_19_md94f44e42653c40e.notVillageChunks().forEach(local20_20_md94f44e42653c40e::setNotVillageSection);
      } else if (arg0_md94f44e42653c40e instanceof GoalDebugPayload local11_23_md94f44e42653c40e) {
         this.minecraft
            .debugRenderer
            .goalSelectorRenderer
            .addGoalSelector(local11_23_md94f44e42653c40e.entityId(), local11_23_md94f44e42653c40e.pos(), local11_23_md94f44e42653c40e.goals());
      } else if (arg0_md94f44e42653c40e instanceof BrainDebugPayload local12_25_md94f44e42653c40e) {
         this.minecraft.debugRenderer.brainDebugRenderer.addOrUpdateBrainDump(local12_25_md94f44e42653c40e.brainDump());
      } else if (arg0_md94f44e42653c40e instanceof BeeDebugPayload local13_27_md94f44e42653c40e) {
         this.minecraft.debugRenderer.beeDebugRenderer.addOrUpdateBeeInfo(local13_27_md94f44e42653c40e.beeInfo());
      } else if (arg0_md94f44e42653c40e instanceof HiveDebugPayload local14_29_md94f44e42653c40e) {
         this.minecraft.debugRenderer.beeDebugRenderer.addOrUpdateHiveInfo(local14_29_md94f44e42653c40e.hiveInfo(), this.level.getGameTime());
      } else if (arg0_md94f44e42653c40e instanceof GameTestAddMarkerDebugPayload local15_31_md94f44e42653c40e) {
         this.minecraft
            .debugRenderer
            .gameTestDebugRenderer
            .addMarker(
               local15_31_md94f44e42653c40e.pos(),
               local15_31_md94f44e42653c40e.color(),
               local15_31_md94f44e42653c40e.text(),
               local15_31_md94f44e42653c40e.durationMs()
            );
      } else if (arg0_md94f44e42653c40e instanceof GameTestClearMarkersDebugPayload) {
         this.minecraft.debugRenderer.gameTestDebugRenderer.clear();
      } else if (arg0_md94f44e42653c40e instanceof RaidsDebugPayload local16_34_md94f44e42653c40e) {
         this.minecraft.debugRenderer.raidDebugRenderer.setRaidCenters(local16_34_md94f44e42653c40e.raidCenters());
      } else if (arg0_md94f44e42653c40e instanceof GameEventDebugPayload local17_36_md94f44e42653c40e) {
         this.minecraft
            .debugRenderer
            .gameEventListenerRenderer
            .trackGameEvent(local17_36_md94f44e42653c40e.gameEventType(), local17_36_md94f44e42653c40e.pos());
      } else if (arg0_md94f44e42653c40e instanceof GameEventListenerDebugPayload local18_38_md94f44e42653c40e) {
         this.minecraft
            .debugRenderer
            .gameEventListenerRenderer
            .trackListener(local18_38_md94f44e42653c40e.listenerPos(), local18_38_md94f44e42653c40e.listenerRange());
      } else if (arg0_md94f44e42653c40e instanceof BreezeDebugPayload local19_40_md94f44e42653c40e) {
         this.minecraft.debugRenderer.breezeDebugRenderer.add(local19_40_md94f44e42653c40e.breezeInfo());
      } else {
         this.handleUnknownCustomPayload(arg0_md94f44e42653c40e);
      }
   }

   public CommandDispatcher<SharedSuggestionProvider> getCommands() {
      return this.commands;
   }

   @Override
   public void handleParticleEvent(ClientboundLevelParticlesPacket arg0_m2b3e48397a3e1f42) {
      PacketUtils.ensureRunningOnSameThread(arg0_m2b3e48397a3e1f42, this, this.minecraft);
      if (arg0_m2b3e48397a3e1f42.getCount() == 0) {
         double local2_1_m2b3e48397a3e1f42 = arg0_m2b3e48397a3e1f42.getMaxSpeed() * arg0_m2b3e48397a3e1f42.getXDist();
         double local4_2_m2b3e48397a3e1f42 = arg0_m2b3e48397a3e1f42.getMaxSpeed() * arg0_m2b3e48397a3e1f42.getYDist();
         double local6_3_m2b3e48397a3e1f42 = arg0_m2b3e48397a3e1f42.getMaxSpeed() * arg0_m2b3e48397a3e1f42.getZDist();

         try {
            this.level
               .addParticle(
                  arg0_m2b3e48397a3e1f42.getParticle(),
                  arg0_m2b3e48397a3e1f42.isOverrideLimiter(),
                  arg0_m2b3e48397a3e1f42.alwaysShow(),
                  arg0_m2b3e48397a3e1f42.getX(),
                  arg0_m2b3e48397a3e1f42.getY(),
                  arg0_m2b3e48397a3e1f42.getZ(),
                  local2_1_m2b3e48397a3e1f42,
                  local4_2_m2b3e48397a3e1f42,
                  local6_3_m2b3e48397a3e1f42
               );
         } catch (Throwable local8_6_m2b3e48397a3e1f42) {
            LOGGER.warn("Could not spawn particle effect {}", arg0_m2b3e48397a3e1f42.getParticle());
         }
      } else {
         for (int local2_9_m2b3e48397a3e1f42 = 0; local2_9_m2b3e48397a3e1f42 < arg0_m2b3e48397a3e1f42.getCount(); local2_9_m2b3e48397a3e1f42++) {
            double local3_10_m2b3e48397a3e1f42 = this.random.nextGaussian() * arg0_m2b3e48397a3e1f42.getXDist();
            double local5_11_m2b3e48397a3e1f42 = this.random.nextGaussian() * arg0_m2b3e48397a3e1f42.getYDist();
            double local7_12_m2b3e48397a3e1f42 = this.random.nextGaussian() * arg0_m2b3e48397a3e1f42.getZDist();
            double local9_13_m2b3e48397a3e1f42 = this.random.nextGaussian() * arg0_m2b3e48397a3e1f42.getMaxSpeed();
            double local11_14_m2b3e48397a3e1f42 = this.random.nextGaussian() * arg0_m2b3e48397a3e1f42.getMaxSpeed();
            double local13_15_m2b3e48397a3e1f42 = this.random.nextGaussian() * arg0_m2b3e48397a3e1f42.getMaxSpeed();

            try {
               this.level
                  .addParticle(
                     arg0_m2b3e48397a3e1f42.getParticle(),
                     arg0_m2b3e48397a3e1f42.isOverrideLimiter(),
                     arg0_m2b3e48397a3e1f42.alwaysShow(),
                     arg0_m2b3e48397a3e1f42.getX() + local3_10_m2b3e48397a3e1f42,
                     arg0_m2b3e48397a3e1f42.getY() + local5_11_m2b3e48397a3e1f42,
                     arg0_m2b3e48397a3e1f42.getZ() + local7_12_m2b3e48397a3e1f42,
                     local9_13_m2b3e48397a3e1f42,
                     local11_14_m2b3e48397a3e1f42,
                     local13_15_m2b3e48397a3e1f42
                  );
            } catch (Throwable local15_18_m2b3e48397a3e1f42) {
               LOGGER.warn("Could not spawn particle effect {}", arg0_m2b3e48397a3e1f42.getParticle());
               return;
            }
         }
      }
   }

   @Override
   public void handleSetHealth(ClientboundSetHealthPacket arg0_m6857c4373b8f6a00) {
      PacketUtils.ensureRunningOnSameThread(arg0_m6857c4373b8f6a00, this, this.minecraft);
      if (sg.NeuroBoostCoordinator.isControlledPlayer(this.minecraft.player)) {
         sg.NeuroBoostCoordinator.updateServerHealth(arg0_m6857c4373b8f6a00.getHealth(), arg0_m6857c4373b8f6a00.getFood(), arg0_m6857c4373b8f6a00.getSaturation());
      } else {
         this.minecraft.player.hurtTo(arg0_m6857c4373b8f6a00.getHealth());
         this.minecraft.player.getFoodData().setFoodLevel(arg0_m6857c4373b8f6a00.getFood());
         this.minecraft.player.getFoodData().setSaturation(arg0_m6857c4373b8f6a00.getSaturation());
      }
   }

   @Override
   public void handleBlockEntityData(ClientboundBlockEntityDataPacket arg0_m34ebc172cc1936ed) {
      PacketUtils.ensureRunningOnSameThread(arg0_m34ebc172cc1936ed, this, this.minecraft);
      BlockPos local2_1_m34ebc172cc1936ed = arg0_m34ebc172cc1936ed.getPos();
      this.minecraft.level.getBlockEntity(local2_1_m34ebc172cc1936ed, arg0_m34ebc172cc1936ed.getType()).ifPresent(arg1_m910d5c66a9f31c06 -> {
         CompoundTag local3_1_m910d5c66a9f31c06 = arg0_m34ebc172cc1936ed.getTag();
         if (!local3_1_m910d5c66a9f31c06.isEmpty()) {
            arg1_m910d5c66a9f31c06.loadWithComponents(local3_1_m910d5c66a9f31c06, this.registryAccess);
         }

         if (arg1_m910d5c66a9f31c06 instanceof CommandBlockEntity && this.minecraft.screen instanceof CommandBlockEditScreen) {
            ((CommandBlockEditScreen)this.minecraft.screen).updateGui();
         }
      });
   }

   private void applyPlayerInfoUpdate(
      ClientboundPlayerInfoUpdatePacket.Action arg0_meee9b815b54afdea,
      ClientboundPlayerInfoUpdatePacket.Entry arg1_meee9b815b54afdea,
      PlayerInfo arg2_meee9b815b54afdea
   ) {
      switch (arg0_meee9b815b54afdea) {
         case INITIALIZE_CHAT:
            this.initializeChatSession(arg1_meee9b815b54afdea, arg2_meee9b815b54afdea);
            break;
         case UPDATE_GAME_MODE:
            if (arg2_meee9b815b54afdea.getGameMode() != arg1_meee9b815b54afdea.gameMode()
               && this.minecraft.player != null
               && this.minecraft.player.getUUID().equals(arg1_meee9b815b54afdea.profileId())) {
               this.minecraft.player.onGameModeChanged(arg1_meee9b815b54afdea.gameMode());
            }

            arg2_meee9b815b54afdea.setGameMode(arg1_meee9b815b54afdea.gameMode());
            break;
         case UPDATE_LISTED:
            if (arg1_meee9b815b54afdea.listed()) {
               this.listedPlayers.add(arg2_meee9b815b54afdea);
            } else {
               this.listedPlayers.remove(arg2_meee9b815b54afdea);
            }
            break;
         case UPDATE_LATENCY:
            arg2_meee9b815b54afdea.setLatency(arg1_meee9b815b54afdea.latency());
            break;
         case UPDATE_DISPLAY_NAME:
            arg2_meee9b815b54afdea.setTabListDisplayName(arg1_meee9b815b54afdea.displayName());
            break;
         case UPDATE_HAT:
            arg2_meee9b815b54afdea.setShowHat(arg1_meee9b815b54afdea.showHat());
            break;
         case UPDATE_LIST_ORDER:
            arg2_meee9b815b54afdea.setTabListOrder(arg1_meee9b815b54afdea.listOrder());
      }
   }

   private void postAddEntitySoundInstance(Entity arg0_mf12301ca832883e0) {
      if (arg0_mf12301ca832883e0 instanceof AbstractMinecart local2_1_mf12301ca832883e0) {
         if (!BotSessionManager.getInstance().isContextSwapped()) {
            this.minecraft.getSoundManager().play(new MinecartSoundInstance(local2_1_mf12301ca832883e0));
         }
      } else if (arg0_mf12301ca832883e0 instanceof Bee local3_3_mf12301ca832883e0) {
         boolean local4_4_mf12301ca832883e0 = local3_3_mf12301ca832883e0.isAngry();
         BeeSoundInstance local5_5_mf12301ca832883e0;
         if (local4_4_mf12301ca832883e0) {
            local5_5_mf12301ca832883e0 = new net.minecraft.client.resources.sounds.BeeAggressiveSoundInstance(local3_3_mf12301ca832883e0);
         } else {
            local5_5_mf12301ca832883e0 = new net.minecraft.client.resources.sounds.BeeFlyingSoundInstance(local3_3_mf12301ca832883e0);
         }

         if (!BotSessionManager.getInstance().isContextSwapped()) {
            this.minecraft.getSoundManager().queueTickingSound(local5_5_mf12301ca832883e0);
         }
      }
   }

   public void setLevel(ClientLevel arg0_m407e8cb1511fa025) {
      this.level = arg0_m407e8cb1511fa025;
   }

   @Override
   public void handleServerData(ClientboundServerDataPacket arg0_md080c93efd2d323c) {
      PacketUtils.ensureRunningOnSameThread(arg0_md080c93efd2d323c, this, this.minecraft);
      if (this.serverData != null) {
         this.serverData.motd = arg0_md080c93efd2d323c.motd();
         arg0_md080c93efd2d323c.iconBytes().map(ServerData::validateIcon).ifPresent(this.serverData::setIconBytes);
         ServerList.saveSingleServer(this.serverData);
      }
   }

   @Override
   public void handleSetDisplayObjective(ClientboundSetDisplayObjectivePacket arg0_m1cee2e40cae3c60b) {
      PacketUtils.ensureRunningOnSameThread(arg0_m1cee2e40cae3c60b, this, this.minecraft);
      String local2_1_m1cee2e40cae3c60b = arg0_m1cee2e40cae3c60b.getObjectiveName();
      Objective local3_4_m1cee2e40cae3c60b = local2_1_m1cee2e40cae3c60b == null ? null : this.scoreboard.getObjective(local2_1_m1cee2e40cae3c60b);
      this.scoreboard.setDisplayObjective(arg0_m1cee2e40cae3c60b.getSlot(), local3_4_m1cee2e40cae3c60b);
   }

   @Override
   public void handleRespawn(ClientboundRespawnPacket arg0_ma3f606cd4394fdeb) {
      PacketUtils.ensureRunningOnSameThread(arg0_ma3f606cd4394fdeb, this, this.minecraft);
      sg.MovementTraceRecorder.markForPlayer(this.minecraft.player, "respawn");
      CommonPlayerSpawnInfo local2_1_ma3f606cd4394fdeb = arg0_ma3f606cd4394fdeb.commonPlayerSpawnInfo();
      ResourceKey<Level> local3_2_ma3f606cd4394fdeb = local2_1_ma3f606cd4394fdeb.dimension();
      Holder<DimensionType> local4_3_ma3f606cd4394fdeb = local2_1_ma3f606cd4394fdeb.dimensionType();
      LocalPlayer local5_4_ma3f606cd4394fdeb = this.minecraft.player;
      ResourceKey<Level> local6_5_ma3f606cd4394fdeb = local5_4_ma3f606cd4394fdeb.level().dimension();
      boolean local7_8_ma3f606cd4394fdeb = local3_2_ma3f606cd4394fdeb != local6_5_ma3f606cd4394fdeb;
      ReceivingLevelScreen.Reason local8_9_ma3f606cd4394fdeb = this.determineLevelLoadingReason(
         local5_4_ma3f606cd4394fdeb.isDeadOrDying(), local3_2_ma3f606cd4394fdeb, local6_5_ma3f606cd4394fdeb
      );
      if (local7_8_ma3f606cd4394fdeb) {
         Map<MapId, MapItemSavedData> local9_10_ma3f606cd4394fdeb = this.level.getAllMapData();
         boolean local10_11_ma3f606cd4394fdeb = local2_1_ma3f606cd4394fdeb.isDebug();
         boolean local11_12_ma3f606cd4394fdeb = local2_1_ma3f606cd4394fdeb.isFlat();
         int local12_13_ma3f606cd4394fdeb = local2_1_ma3f606cd4394fdeb.seaLevel();
         ClientLevel.ClientLevelData local13_14_ma3f606cd4394fdeb = new ClientLevel.ClientLevelData(
            this.levelData.getDifficulty(), this.levelData.isHardcore(), local11_12_ma3f606cd4394fdeb
         );
         this.levelData = local13_14_ma3f606cd4394fdeb;
         this.level = new ClientLevel(
            this,
            local13_14_ma3f606cd4394fdeb,
            local3_2_ma3f606cd4394fdeb,
            local4_3_ma3f606cd4394fdeb,
            this.serverChunkRadius,
            this.serverSimulationDistance,
            this.minecraft.levelRenderer,
            local10_11_ma3f606cd4394fdeb,
            local2_1_ma3f606cd4394fdeb.seed(),
            local12_13_ma3f606cd4394fdeb
         );
         this.level.addMapData(local9_10_ma3f606cd4394fdeb);
         this.minecraft.setLevel(this.level, local8_9_ma3f606cd4394fdeb);
      }

      this.minecraft.cameraEntity = null;
      if (local5_4_ma3f606cd4394fdeb.hasContainerOpen()) {
         local5_4_ma3f606cd4394fdeb.closeContainer();
      }

      LocalPlayer local9_17_ma3f606cd4394fdeb;
      if (arg0_ma3f606cd4394fdeb.shouldKeep((byte)2)) {
         local9_17_ma3f606cd4394fdeb = this.minecraft
            .gameMode
            .createPlayer(
               this.level,
               local5_4_ma3f606cd4394fdeb.getStats(),
               local5_4_ma3f606cd4394fdeb.getRecipeBook(),
               local5_4_ma3f606cd4394fdeb.isShiftKeyDown(),
               local5_4_ma3f606cd4394fdeb.isSprinting()
            );
      } else {
         local9_17_ma3f606cd4394fdeb = this.minecraft
            .gameMode
            .createPlayer(this.level, local5_4_ma3f606cd4394fdeb.getStats(), local5_4_ma3f606cd4394fdeb.getRecipeBook());
      }

      this.startWaitingForNewLevel(local9_17_ma3f606cd4394fdeb, this.level, local8_9_ma3f606cd4394fdeb);
      local9_17_ma3f606cd4394fdeb.setId(local5_4_ma3f606cd4394fdeb.getId());
      this.minecraft.player = local9_17_ma3f606cd4394fdeb;
      if (local7_8_ma3f606cd4394fdeb && !BotSessionManager.getInstance().isContextSwapped()) {
         this.minecraft.getMusicManager().stopPlaying();
      }

      this.minecraft.cameraEntity = local9_17_ma3f606cd4394fdeb;
      if (arg0_ma3f606cd4394fdeb.shouldKeep((byte)2)) {
         List<SynchedEntityData.DataValue<?>> local10_21_ma3f606cd4394fdeb = local5_4_ma3f606cd4394fdeb.getEntityData().getNonDefaultValues();
         if (local10_21_ma3f606cd4394fdeb != null) {
            local9_17_ma3f606cd4394fdeb.getEntityData().assignValues(local10_21_ma3f606cd4394fdeb);
         }

         local9_17_ma3f606cd4394fdeb.setDeltaMovement(local5_4_ma3f606cd4394fdeb.getDeltaMovement());
         local9_17_ma3f606cd4394fdeb.setYRot(local5_4_ma3f606cd4394fdeb.getYRot());
         local9_17_ma3f606cd4394fdeb.setXRot(local5_4_ma3f606cd4394fdeb.getXRot());
      } else {
         local9_17_ma3f606cd4394fdeb.resetPos();
         local9_17_ma3f606cd4394fdeb.setYRot(-180.0F);
      }

      if (arg0_ma3f606cd4394fdeb.shouldKeep((byte)1)) {
         local9_17_ma3f606cd4394fdeb.getAttributes().assignAllValues(local5_4_ma3f606cd4394fdeb.getAttributes());
      } else {
         local9_17_ma3f606cd4394fdeb.getAttributes().assignBaseValues(local5_4_ma3f606cd4394fdeb.getAttributes());
      }

      this.level.addEntity(local9_17_ma3f606cd4394fdeb);
      local9_17_ma3f606cd4394fdeb.input = new sg.ClientKeyboardInput(Minecraft.getInstance().options);
      this.minecraft.gameMode.adjustPlayer(local9_17_ma3f606cd4394fdeb);
      local9_17_ma3f606cd4394fdeb.setReducedDebugInfo(local5_4_ma3f606cd4394fdeb.isReducedDebugInfo());
      local9_17_ma3f606cd4394fdeb.setShowDeathScreen(local5_4_ma3f606cd4394fdeb.shouldShowDeathScreen());
      local9_17_ma3f606cd4394fdeb.setLastDeathLocation(local2_1_ma3f606cd4394fdeb.lastDeathLocation());
      local9_17_ma3f606cd4394fdeb.setPortalCooldown(local2_1_ma3f606cd4394fdeb.portalCooldown());
      local9_17_ma3f606cd4394fdeb.spinningEffectIntensity = local5_4_ma3f606cd4394fdeb.spinningEffectIntensity;
      local9_17_ma3f606cd4394fdeb.oSpinningEffectIntensity = local5_4_ma3f606cd4394fdeb.oSpinningEffectIntensity;
      if (this.minecraft.screen instanceof DeathScreen || this.minecraft.screen instanceof DeathScreen.TitleConfirmScreen) {
         this.minecraft.setScreen(null);
      }

      this.minecraft.gameMode.setLocalMode(local2_1_ma3f606cd4394fdeb.gameType(), local2_1_ma3f606cd4394fdeb.previousGameType());
   }

   @Override
   public void handleAddExperienceOrb(ClientboundAddExperienceOrbPacket arg0_m4108d8941070145f) {
      PacketUtils.ensureRunningOnSameThread(arg0_m4108d8941070145f, this, this.minecraft);
      double local2_1_m4108d8941070145f = arg0_m4108d8941070145f.getX();
      double local4_2_m4108d8941070145f = arg0_m4108d8941070145f.getY();
      double local6_3_m4108d8941070145f = arg0_m4108d8941070145f.getZ();
      Entity local8_4_m4108d8941070145f = new ExperienceOrb(
         this.level, local2_1_m4108d8941070145f, local4_2_m4108d8941070145f, local6_3_m4108d8941070145f, arg0_m4108d8941070145f.getValue()
      );
      local8_4_m4108d8941070145f.syncPacketPositionCodec(local2_1_m4108d8941070145f, local4_2_m4108d8941070145f, local6_3_m4108d8941070145f);
      local8_4_m4108d8941070145f.setYRot(0.0F);
      local8_4_m4108d8941070145f.setXRot(0.0F);
      local8_4_m4108d8941070145f.setId(arg0_m4108d8941070145f.getId());
      this.level.addEntity(local8_4_m4108d8941070145f);
   }

   @Override
   public void handleMovePlayer(ClientboundPlayerPositionPacket arg0_m08ea0244f3c190a1) {
      PacketUtils.ensureRunningOnSameThread(arg0_m08ea0244f3c190a1, this, this.minecraft);
      BotSessionManager.getInstance().recordCurrentSessionTeleport();
      AutoEventLoot.recordPositionCorrection();
      Player local2_1_m08ea0244f3c190a1 = this.minecraft.player;
      double local3_2_m08ea0244f3c190a1 = local2_1_m08ea0244f3c190a1.getX();
      double local5_3_m08ea0244f3c190a1 = local2_1_m08ea0244f3c190a1.getY();
      double local7_4_m08ea0244f3c190a1 = local2_1_m08ea0244f3c190a1.getZ();
      float local9_5_m08ea0244f3c190a1 = local2_1_m08ea0244f3c190a1.getYRot();
      float local10_6_m08ea0244f3c190a1 = local2_1_m08ea0244f3c190a1.getXRot();
      Vec3 local11_7_m08ea0244f3c190a1 = local2_1_m08ea0244f3c190a1.getDeltaMovement();
      boolean local12_8_m08ea0244f3c190a1 = local2_1_m08ea0244f3c190a1.isFallFlying();
      if (!local2_1_m08ea0244f3c190a1.isPassenger()) {
         setValuesFromPositionPacket(arg0_m08ea0244f3c190a1.change(), arg0_m08ea0244f3c190a1.relatives(), local2_1_m08ea0244f3c190a1, false);
      }

      BotSessionManager.getInstance()
         .recordCurrentSessionMovement(
            local3_2_m08ea0244f3c190a1,
            local5_3_m08ea0244f3c190a1,
            local7_4_m08ea0244f3c190a1,
            Math.sqrt(local2_1_m08ea0244f3c190a1.distanceToSqr(local3_2_m08ea0244f3c190a1, local5_3_m08ea0244f3c190a1, local7_4_m08ea0244f3c190a1))
         );
      if (local2_1_m08ea0244f3c190a1 instanceof LocalPlayer local13_10_m08ea0244f3c190a1) {
         sg.MovementTraceRecorder.markForPlayer(
            local13_10_m08ea0244f3c190a1,
            String.format(
               Locale.ROOT,
               "teleport %.2f",
               Math.sqrt(local2_1_m08ea0244f3c190a1.distanceToSqr(local3_2_m08ea0244f3c190a1, local5_3_m08ea0244f3c190a1, local7_4_m08ea0244f3c190a1))
            )
         );
      }

      try {
         double local13_12_m08ea0244f3c190a1 = Math.sqrt(
            local2_1_m08ea0244f3c190a1.distanceToSqr(local3_2_m08ea0244f3c190a1, local5_3_m08ea0244f3c190a1, local7_4_m08ea0244f3c190a1)
         );
         BlockPos local15_13_m08ea0244f3c190a1 = BlockPos.containing(local3_2_m08ea0244f3c190a1, local5_3_m08ea0244f3c190a1, local7_4_m08ea0244f3c190a1);
         Vec3 local16_14_m08ea0244f3c190a1 = local2_1_m08ea0244f3c190a1.getDeltaMovement();
         sg.ClientTraceLog.log(
            "tp",
            String.format(
               Locale.ROOT,
               "сервер вернул на %.2f блока: %.1f %.1f %.1f -> %.1f %.1f %.1f; клиент в точке отката видит %s, под ногами %s; земля=%s элитра=%s; угол был %.1f/%.1f, стал %.1f/%.1f; движение было %.3f/%.3f/%.3f (|%.3f|), стало %.3f/%.3f/%.3f (|%.3f|)",
               local13_12_m08ea0244f3c190a1,
               local3_2_m08ea0244f3c190a1,
               local5_3_m08ea0244f3c190a1,
               local7_4_m08ea0244f3c190a1,
               local2_1_m08ea0244f3c190a1.getX(),
               local2_1_m08ea0244f3c190a1.getY(),
               local2_1_m08ea0244f3c190a1.getZ(),
               this.level.getBlockState(local15_13_m08ea0244f3c190a1).getBlock(),
               this.level.getBlockState(local15_13_m08ea0244f3c190a1.below()).getBlock(),
               local2_1_m08ea0244f3c190a1.onGround(),
               local12_8_m08ea0244f3c190a1,
               local9_5_m08ea0244f3c190a1,
               local10_6_m08ea0244f3c190a1,
               local2_1_m08ea0244f3c190a1.getYRot(),
               local2_1_m08ea0244f3c190a1.getXRot(),
               local11_7_m08ea0244f3c190a1.x,
               local11_7_m08ea0244f3c190a1.y,
               local11_7_m08ea0244f3c190a1.z,
               local11_7_m08ea0244f3c190a1.length(),
               local16_14_m08ea0244f3c190a1.x,
               local16_14_m08ea0244f3c190a1.y,
               local16_14_m08ea0244f3c190a1.z,
               local16_14_m08ea0244f3c190a1.length()
            )
         );
      } catch (Throwable var17) {
      }

      this.connection.send(new ServerboundAcceptTeleportationPacket(arg0_m08ea0244f3c190a1.id()));
      float local13_18_m08ea0244f3c190a1 = local2_1_m08ea0244f3c190a1.getYRot();
      float local14_19_m08ea0244f3c190a1 = local2_1_m08ea0244f3c190a1.getXRot();
      if (arg0_m08ea0244f3c190a1.relatives().containsAll(Relative.ROTATION)) {
         Rotation local15_20_m08ea0244f3c190a1 = BotSessionManager.getEffectivePlayerRotation(local2_1_m08ea0244f3c190a1);
         if (local15_20_m08ea0244f3c190a1 != null) {
            local13_18_m08ea0244f3c190a1 = local15_20_m08ea0244f3c190a1.getYaw();
            local14_19_m08ea0244f3c190a1 = local15_20_m08ea0244f3c190a1.getPitch();
         }
      }

      this.connection
         .send(
            new ServerboundMovePlayerPacket.PosRot(
               local2_1_m08ea0244f3c190a1.getX(),
               local2_1_m08ea0244f3c190a1.getY(),
               local2_1_m08ea0244f3c190a1.getZ(),
               local13_18_m08ea0244f3c190a1,
               local14_19_m08ea0244f3c190a1,
               false,
               false
            )
         );
      this.britvaRecenterChunks("телепорт");
   }

   @Override
   public void handleOpenSignEditor(ClientboundOpenSignEditorPacket arg0_m432d70b5cc8d05f1) {
      PacketUtils.ensureRunningOnSameThread(arg0_m432d70b5cc8d05f1, this, this.minecraft);
      BlockPos local2_1_m432d70b5cc8d05f1 = arg0_m432d70b5cc8d05f1.getPos();
      if (this.level.getBlockEntity(local2_1_m432d70b5cc8d05f1) instanceof SignBlockEntity local3_2_m432d70b5cc8d05f1) {
         this.minecraft.player.openTextEdit(local3_2_m432d70b5cc8d05f1, arg0_m432d70b5cc8d05f1.isFrontText());
      } else {
         LOGGER.warn(
            "Ignoring openTextEdit on an invalid entity: {} at pos {}", this.level.getBlockEntity(local2_1_m432d70b5cc8d05f1), local2_1_m432d70b5cc8d05f1
         );
      }
   }

   public PotionBrewing potionBrewing() {
      return this.potionBrewing;
   }

   @Override
   public void handleSoundEntityEvent(ClientboundSoundEntityPacket arg0_m69e0ee2e81fe13fc) {
      PacketUtils.ensureRunningOnSameThread(arg0_m69e0ee2e81fe13fc, this, this.minecraft);
      Entity local2_1_m69e0ee2e81fe13fc = this.level.getEntity(arg0_m69e0ee2e81fe13fc.getId());
      if (local2_1_m69e0ee2e81fe13fc != null) {
         this.minecraft
            .level
            .playSeededSound(
               this.minecraft.player,
               local2_1_m69e0ee2e81fe13fc,
               arg0_m69e0ee2e81fe13fc.getSound(),
               arg0_m69e0ee2e81fe13fc.getSource(),
               arg0_m69e0ee2e81fe13fc.getVolume(),
               arg0_m69e0ee2e81fe13fc.getPitch(),
               arg0_m69e0ee2e81fe13fc.getSeed()
            );
      }
   }

   @Override
   public void handleDamageEvent(ClientboundDamageEventPacket arg0_mafcb9be7fff80d2c) {
      PacketUtils.ensureRunningOnSameThread(arg0_mafcb9be7fff80d2c, this, this.minecraft);
      Entity local2_1_mafcb9be7fff80d2c = this.level.getEntity(arg0_mafcb9be7fff80d2c.entityId());
      if (local2_1_mafcb9be7fff80d2c != null) {
         if (local2_1_mafcb9be7fff80d2c instanceof Player && !BotSessionManager.getInstance().isContextSwapped()) {
            sg.PlayerCombatStats.recordDamage(local2_1_mafcb9be7fff80d2c, arg0_mafcb9be7fff80d2c.sourceCauseId());
         }

         local2_1_mafcb9be7fff80d2c.handleDamageEvent(arg0_mafcb9be7fff80d2c.getSource(this.level));
      }
   }

   private void handleUnknownCustomPayload(CustomPacketPayload arg0_mc53843e660e2d233) {
      LOGGER.warn("Unknown custom packet payload: {}", arg0_mc53843e660e2d233.type().id());
   }

   @Override
   public void handleItemCooldown(ClientboundCooldownPacket arg0_m68f200d960cfb0ef) {
      PacketUtils.ensureRunningOnSameThread(arg0_m68f200d960cfb0ef, this, this.minecraft);
      if (arg0_m68f200d960cfb0ef.duration() == 0) {
         this.minecraft.player.getCooldowns().removeCooldown(arg0_m68f200d960cfb0ef.cooldownGroup());
      } else {
         this.minecraft.player.getCooldowns().addCooldown(arg0_m68f200d960cfb0ef.cooldownGroup(), arg0_m68f200d960cfb0ef.duration());
      }
   }

   @Override
   public void handleDebugSample(ClientboundDebugSamplePacket arg0_m79581b2e65c36596) {
      this.minecraft.getDebugOverlay().logRemoteSample(arg0_m79581b2e65c36596.sample(), arg0_m79581b2e65c36596.debugSampleType());
   }

   @Override
   public void handleCustomChatCompletions(ClientboundCustomChatCompletionsPacket arg0_m4b3e3594ebd002da) {
      PacketUtils.ensureRunningOnSameThread(arg0_m4b3e3594ebd002da, this, this.minecraft);
      this.suggestionsProvider.modifyCustomCompletions(arg0_m4b3e3594ebd002da.action(), arg0_m4b3e3594ebd002da.entries());
   }

   @Override
   public void handleLevelEvent(ClientboundLevelEventPacket arg0_mf77645067a560678) {
      PacketUtils.ensureRunningOnSameThread(arg0_mf77645067a560678, this, this.minecraft);
      if (arg0_mf77645067a560678.isGlobalEvent()) {
         this.minecraft.level.globalLevelEvent(arg0_mf77645067a560678.getType(), arg0_mf77645067a560678.getPos(), arg0_mf77645067a560678.getData());
      } else {
         this.minecraft.level.levelEvent(arg0_mf77645067a560678.getType(), arg0_mf77645067a560678.getPos(), arg0_mf77645067a560678.getData());
      }
   }

   @Nullable
   public ServerData getServerData() {
      return this.serverData;
   }

   @Override
   public void handleAwardStats(ClientboundAwardStatsPacket arg0_ma49f8a863d54724c) {
      PacketUtils.ensureRunningOnSameThread(arg0_ma49f8a863d54724c, this, this.minecraft);

      for (Entry<Stat<?>> local3_2_ma49f8a863d54724c : arg0_ma49f8a863d54724c.stats().object2IntEntrySet()) {
         Stat<?> local4_3_ma49f8a863d54724c = local3_2_ma49f8a863d54724c.getKey();
         int local5_4_ma49f8a863d54724c = local3_2_ma49f8a863d54724c.getIntValue();
         this.minecraft.player.getStats().setValue(this.minecraft.player, local4_3_ma49f8a863d54724c, local5_4_ma49f8a863d54724c);
      }

      if (this.minecraft.screen instanceof StatsScreen local2_7_ma49f8a863d54724c) {
         local2_7_ma49f8a863d54724c.onStatsUpdated();
      }
   }

   @Override
   public void handleForgetLevelChunk(ClientboundForgetLevelChunkPacket arg0_m353a0a9bc8f7dee5) {
      this.baritoneChunkEvent(new ChunkEvent(EventState.PRE, ChunkEvent.Type.UNLOAD, arg0_m353a0a9bc8f7dee5.pos().x, arg0_m353a0a9bc8f7dee5.pos().z));
      PacketUtils.ensureRunningOnSameThread(arg0_m353a0a9bc8f7dee5, this, this.minecraft);
      this.level.getChunkSource().drop(arg0_m353a0a9bc8f7dee5.pos());
      this.queueLightRemoval(arg0_m353a0a9bc8f7dee5);
      this.baritoneChunkEvent(new ChunkEvent(EventState.POST, ChunkEvent.Type.UNLOAD, arg0_m353a0a9bc8f7dee5.pos().x, arg0_m353a0a9bc8f7dee5.pos().z));
   }

   @Override
   public void handleContainerSetSlot(ClientboundContainerSetSlotPacket arg0_m4ffee3effc140f68) {
      PacketUtils.ensureRunningOnSameThread(arg0_m4ffee3effc140f68, this, this.minecraft);
      Player local2_1_m4ffee3effc140f68 = this.minecraft.player;
      ItemStack local3_2_m4ffee3effc140f68 = arg0_m4ffee3effc140f68.getItem();
      int local4_3_m4ffee3effc140f68 = arg0_m4ffee3effc140f68.getSlot();
      this.minecraft.getTutorial().onGetItem(local3_2_m4ffee3effc140f68);
      boolean local5_7_m4ffee3effc140f68;
      if (this.minecraft.screen instanceof CreativeModeInventoryScreen local6_4_m4ffee3effc140f68) {
         local5_7_m4ffee3effc140f68 = !local6_4_m4ffee3effc140f68.isInventoryOpen();
      } else {
         local5_7_m4ffee3effc140f68 = false;
      }

      if (arg0_m4ffee3effc140f68.getContainerId() == 0) {
         if (InventoryMenu.isHotbarSlot(local4_3_m4ffee3effc140f68) && !local3_2_m4ffee3effc140f68.isEmpty()) {
            ItemStack local6_10_m4ffee3effc140f68 = local2_1_m4ffee3effc140f68.inventoryMenu.getSlot(local4_3_m4ffee3effc140f68).getItem();
            if (local6_10_m4ffee3effc140f68.isEmpty() || local6_10_m4ffee3effc140f68.getCount() < local3_2_m4ffee3effc140f68.getCount()) {
               local3_2_m4ffee3effc140f68.setPopTime(5);
            }
         }

         local2_1_m4ffee3effc140f68.inventoryMenu.setItem(local4_3_m4ffee3effc140f68, arg0_m4ffee3effc140f68.getStateId(), local3_2_m4ffee3effc140f68);
      } else if (arg0_m4ffee3effc140f68.getContainerId() == local2_1_m4ffee3effc140f68.containerMenu.containerId
         && (arg0_m4ffee3effc140f68.getContainerId() != 0 || !local5_7_m4ffee3effc140f68)) {
         local2_1_m4ffee3effc140f68.containerMenu.setItem(local4_3_m4ffee3effc140f68, arg0_m4ffee3effc140f68.getStateId(), local3_2_m4ffee3effc140f68);
      }

      if (this.minecraft.screen instanceof CreativeModeInventoryScreen) {
         local2_1_m4ffee3effc140f68.inventoryMenu.setRemoteSlot(local4_3_m4ffee3effc140f68, local3_2_m4ffee3effc140f68);
         local2_1_m4ffee3effc140f68.inventoryMenu.broadcastChanges();
      }
   }

   @Override
   public void handleSetSpawn(ClientboundSetDefaultSpawnPositionPacket arg0_ma32fb032cd891947) {
      PacketUtils.ensureRunningOnSameThread(arg0_ma32fb032cd891947, this, this.minecraft);
      this.minecraft.level.setDefaultSpawnPos(arg0_ma32fb032cd891947.getPos(), arg0_ma32fb032cd891947.getAngle());
   }

   public ClientSuggestionProvider getSuggestionsProvider() {
      return this.suggestionsProvider;
   }

   @Nullable
   private Entity createEntityFromPacket(ClientboundAddEntityPacket arg0_m34606a71d658f4e1) {
      EntityType<?> local2_1_m34606a71d658f4e1 = arg0_m34606a71d658f4e1.getType();
      if (local2_1_m34606a71d658f4e1 == EntityType.PLAYER) {
         PlayerInfo local3_2_m34606a71d658f4e1 = this.getPlayerInfo(arg0_m34606a71d658f4e1.getUUID());
         if (local3_2_m34606a71d658f4e1 == null) {
            LOGGER.warn("Server attempted to add player prior to sending player info (Player id {})", arg0_m34606a71d658f4e1.getUUID());
            return null;
         } else {
            return new RemotePlayer(this.level, local3_2_m34606a71d658f4e1.getProfile());
         }
      } else {
         return local2_1_m34606a71d658f4e1.create(this.level, EntitySpawnReason.LOAD);
      }
   }

   @Override
   public void handleTakeItemEntity(ClientboundTakeItemEntityPacket arg0_mdc4db22aa545606e) {
      PacketUtils.ensureRunningOnSameThread(arg0_mdc4db22aa545606e, this, this.minecraft);
      Entity local2_1_mdc4db22aa545606e = this.level.getEntity(arg0_mdc4db22aa545606e.getItemId());
      LivingEntity local3_2_mdc4db22aa545606e = (LivingEntity)this.level.getEntity(arg0_mdc4db22aa545606e.getPlayerId());
      if (local3_2_mdc4db22aa545606e == null) {
         local3_2_mdc4db22aa545606e = this.minecraft.player;
      }

      if (local2_1_mdc4db22aa545606e != null) {
         if (local2_1_mdc4db22aa545606e instanceof ExperienceOrb) {
            this.level
               .playLocalSound(
                  local2_1_mdc4db22aa545606e.getX(),
                  local2_1_mdc4db22aa545606e.getY(),
                  local2_1_mdc4db22aa545606e.getZ(),
                  SoundEvents.EXPERIENCE_ORB_PICKUP,
                  SoundSource.PLAYERS,
                  0.1F,
                  (this.random.nextFloat() - this.random.nextFloat()) * 0.35F + 0.9F,
                  false
               );
         } else {
            this.level
               .playLocalSound(
                  local2_1_mdc4db22aa545606e.getX(),
                  local2_1_mdc4db22aa545606e.getY(),
                  local2_1_mdc4db22aa545606e.getZ(),
                  SoundEvents.ITEM_PICKUP,
                  SoundSource.PLAYERS,
                  0.2F,
                  (this.random.nextFloat() - this.random.nextFloat()) * 1.4F + 2.0F,
                  false
               );
         }

         if (!BotSessionManager.getInstance().isContextSwapped()) {
            this.minecraft
               .particleEngine
               .add(new ItemPickupParticle(this.minecraft.getEntityRenderDispatcher(), this.level, local2_1_mdc4db22aa545606e, local3_2_mdc4db22aa545606e));
         }

         if (local2_1_mdc4db22aa545606e instanceof ItemEntity local4_7_mdc4db22aa545606e) {
            ItemStack local5_8_mdc4db22aa545606e = local4_7_mdc4db22aa545606e.getItem();
            if (!local5_8_mdc4db22aa545606e.isEmpty()) {
               local5_8_mdc4db22aa545606e.shrink(arg0_mdc4db22aa545606e.getAmount());
            }

            if (local5_8_mdc4db22aa545606e.isEmpty()) {
               this.level.removeEntity(arg0_mdc4db22aa545606e.getItemId(), Entity.RemovalReason.DISCARDED);
            }
         } else if (!(local2_1_mdc4db22aa545606e instanceof ExperienceOrb)) {
            this.level.removeEntity(arg0_mdc4db22aa545606e.getItemId(), Entity.RemovalReason.DISCARDED);
         }
      }
   }

   public void broadcastClientInformation(ClientInformation arg0_m64c2490e1239f5a0) {
      if (!arg0_m64c2490e1239f5a0.equals(this.remoteClientInformation)) {
         this.send(new ServerboundClientInformationPacket(arg0_m64c2490e1239f5a0));
         this.remoteClientInformation = arg0_m64c2490e1239f5a0;
      }
   }

   @Override
   public void handlePlayerCombatEnter(ClientboundPlayerCombatEnterPacket arg0_m1149493139e764aa) {
   }

   @Override
   public void handleRotatePlayer(ClientboundPlayerRotationPacket arg0_m134adfd9b3a2be28) {
      PacketUtils.ensureRunningOnSameThread(arg0_m134adfd9b3a2be28, this, this.minecraft);
      Player local2_1_m134adfd9b3a2be28 = this.minecraft.player;
      local2_1_m134adfd9b3a2be28.setYRot(arg0_m134adfd9b3a2be28.yRot());
      local2_1_m134adfd9b3a2be28.setXRot(arg0_m134adfd9b3a2be28.xRot());
      local2_1_m134adfd9b3a2be28.setOldRot();
      this.connection.send(new ServerboundMovePlayerPacket.Rot(local2_1_m134adfd9b3a2be28.getYRot(), local2_1_m134adfd9b3a2be28.getXRot(), false, false));
   }

   @Override
   public void handleHorseScreenOpen(ClientboundHorseScreenOpenPacket arg0_m03d300adbd6d9e54) {
      PacketUtils.ensureRunningOnSameThread(arg0_m03d300adbd6d9e54, this, this.minecraft);
      if (this.level.getEntity(arg0_m03d300adbd6d9e54.getEntityId()) instanceof AbstractHorse local2_1_m03d300adbd6d9e54) {
         LocalPlayer local3_2_m03d300adbd6d9e54 = this.minecraft.player;
         int local4_3_m03d300adbd6d9e54 = arg0_m03d300adbd6d9e54.getInventoryColumns();
         SimpleContainer local5_4_m03d300adbd6d9e54 = new SimpleContainer(AbstractHorse.getInventorySize(local4_3_m03d300adbd6d9e54));
         HorseInventoryMenu local6_5_m03d300adbd6d9e54 = new HorseInventoryMenu(
            arg0_m03d300adbd6d9e54.getContainerId(),
            local3_2_m03d300adbd6d9e54.getInventory(),
            local5_4_m03d300adbd6d9e54,
            local2_1_m03d300adbd6d9e54,
            local4_3_m03d300adbd6d9e54
         );
         local3_2_m03d300adbd6d9e54.containerMenu = local6_5_m03d300adbd6d9e54;
         this.minecraft
            .setScreen(
               new HorseInventoryScreen(
                  local6_5_m03d300adbd6d9e54, local3_2_m03d300adbd6d9e54.getInventory(), local2_1_m03d300adbd6d9e54, local4_3_m03d300adbd6d9e54
               )
            );
      }
   }

   @Override
   public void handleBlockDestruction(ClientboundBlockDestructionPacket arg0_mea277600d4da34ed) {
      PacketUtils.ensureRunningOnSameThread(arg0_mea277600d4da34ed, this, this.minecraft);
      this.minecraft.level.destroyBlockProgress(arg0_mea277600d4da34ed.getId(), arg0_mea277600d4da34ed.getPos(), arg0_mea277600d4da34ed.getProgress());
   }

   @Override
   public void handleResetScore(ClientboundResetScorePacket arg0_m17ee35e2b1dc8156) {
      PacketUtils.ensureRunningOnSameThread(arg0_m17ee35e2b1dc8156, this, this.minecraft);
      String local2_1_m17ee35e2b1dc8156 = arg0_m17ee35e2b1dc8156.objectiveName();
      ScoreHolder local3_2_m17ee35e2b1dc8156 = ScoreHolder.forNameOnly(arg0_m17ee35e2b1dc8156.owner());
      if (local2_1_m17ee35e2b1dc8156 == null) {
         this.scoreboard.resetAllPlayerScores(local3_2_m17ee35e2b1dc8156);
      } else {
         Objective local4_4_m17ee35e2b1dc8156 = this.scoreboard.getObjective(local2_1_m17ee35e2b1dc8156);
         if (local4_4_m17ee35e2b1dc8156 != null) {
            this.scoreboard.resetSinglePlayerScore(local3_2_m17ee35e2b1dc8156, local4_4_m17ee35e2b1dc8156);
         } else {
            LOGGER.warn("Received packet for unknown scoreboard objective: {}", local2_1_m17ee35e2b1dc8156);
         }
      }
   }

   @Override
   public void handleEntityPositionSync(ClientboundEntityPositionSyncPacket arg0_m5256cd3c62ce8a63) {
      PacketUtils.ensureRunningOnSameThread(arg0_m5256cd3c62ce8a63, this, this.minecraft);
      Entity local2_1_m5256cd3c62ce8a63 = this.level.getEntity(arg0_m5256cd3c62ce8a63.id());
      if (local2_1_m5256cd3c62ce8a63 != null) {
         Vec3 local3_2_m5256cd3c62ce8a63 = arg0_m5256cd3c62ce8a63.values().position();
         local2_1_m5256cd3c62ce8a63.getPositionCodec().setBase(local3_2_m5256cd3c62ce8a63);
         if (!local2_1_m5256cd3c62ce8a63.isControlledByLocalInstance()) {
            float local4_3_m5256cd3c62ce8a63 = arg0_m5256cd3c62ce8a63.values().yRot();
            float local5_4_m5256cd3c62ce8a63 = arg0_m5256cd3c62ce8a63.values().xRot();
            boolean local6_7_m5256cd3c62ce8a63 = local2_1_m5256cd3c62ce8a63.position().distanceToSqr(local3_2_m5256cd3c62ce8a63) > 4096.0;
            if (this.level.isTickingEntity(local2_1_m5256cd3c62ce8a63) && !local6_7_m5256cd3c62ce8a63) {
               local2_1_m5256cd3c62ce8a63.lerpTo(
                  local3_2_m5256cd3c62ce8a63.x,
                  local3_2_m5256cd3c62ce8a63.y,
                  local3_2_m5256cd3c62ce8a63.z,
                  local4_3_m5256cd3c62ce8a63,
                  local5_4_m5256cd3c62ce8a63,
                  3
               );
            } else {
               local2_1_m5256cd3c62ce8a63.moveTo(
                  local3_2_m5256cd3c62ce8a63.x,
                  local3_2_m5256cd3c62ce8a63.y,
                  local3_2_m5256cd3c62ce8a63.z,
                  local4_3_m5256cd3c62ce8a63,
                  local5_4_m5256cd3c62ce8a63
               );
               if (local2_1_m5256cd3c62ce8a63.hasIndirectPassenger(this.minecraft.player)) {
                  local2_1_m5256cd3c62ce8a63.positionRider(this.minecraft.player);
                  this.minecraft.player.setOldPosAndRot();
               }
            }

            local2_1_m5256cd3c62ce8a63.setOnGround(arg0_m5256cd3c62ce8a63.onGround());
         }
      }
   }

   @Override
   public void handleExplosion(ClientboundExplodePacket arg0_m290efe215cd9abc4) {
      PacketUtils.ensureRunningOnSameThread(arg0_m290efe215cd9abc4, this, this.minecraft);
      Vec3 local2_1_m290efe215cd9abc4 = arg0_m290efe215cd9abc4.center();
      this.minecraft
         .level
         .playLocalSound(
            local2_1_m290efe215cd9abc4.x(),
            local2_1_m290efe215cd9abc4.y(),
            local2_1_m290efe215cd9abc4.z(),
            arg0_m290efe215cd9abc4.explosionSound().value(),
            SoundSource.BLOCKS,
            4.0F,
            (1.0F + (this.minecraft.level.random.nextFloat() - this.minecraft.level.random.nextFloat()) * 0.2F) * 0.7F,
            false
         );
      this.minecraft
         .level
         .addParticle(
            arg0_m290efe215cd9abc4.explosionParticle(),
            local2_1_m290efe215cd9abc4.x(),
            local2_1_m290efe215cd9abc4.y(),
            local2_1_m290efe215cd9abc4.z(),
            1.0,
            0.0,
            0.0
         );
      arg0_m290efe215cd9abc4.playerKnockback().ifPresent(this.minecraft.player::addDeltaMovement);
   }

   public Scoreboard scoreboard() {
      return this.scoreboard;
   }

   @Override
   public void handleSoundEvent(ClientboundSoundPacket arg0_m19822320cf5b63eb) {
      PacketUtils.ensureRunningOnSameThread(arg0_m19822320cf5b63eb, this, this.minecraft);
      this.minecraft
         .level
         .playSeededSound(
            this.minecraft.player,
            arg0_m19822320cf5b63eb.getX(),
            arg0_m19822320cf5b63eb.getY(),
            arg0_m19822320cf5b63eb.getZ(),
            arg0_m19822320cf5b63eb.getSound(),
            arg0_m19822320cf5b63eb.getSource(),
            arg0_m19822320cf5b63eb.getVolume(),
            arg0_m19822320cf5b63eb.getPitch(),
            arg0_m19822320cf5b63eb.getSeed()
         );
   }

   @Override
   public void handleDisguisedChat(ClientboundDisguisedChatPacket arg0_mcea1f03f187bc470) {
      PacketUtils.ensureRunningOnSameThread(arg0_mcea1f03f187bc470, this, this.minecraft);
      this.minecraft.getChatListener().handleDisguisedChatMessage(arg0_mcea1f03f187bc470.message(), arg0_mcea1f03f187bc470.chatType());
   }

   private void baritoneChunkEvent(ChunkEvent arg0_m7af711996bec4019) {
      for (IBaritone local3_2_m7af711996bec4019 : BaritoneAPI.getProvider().getAllBaritones()) {
         LocalPlayer local4_3_m7af711996bec4019 = local3_2_m7af711996bec4019.getPlayerContext().player();
         if (local4_3_m7af711996bec4019 != null && local4_3_m7af711996bec4019.connection == this) {
            try {
               local3_2_m7af711996bec4019.getGameEventHandler().onChunkEvent(arg0_m7af711996bec4019);
            } catch (Throwable local5_7_m7af711996bec4019) {
               sg.ClientTraceLog.log("baritone", "onChunkEvent упал: " + local5_7_m7af711996bec4019);
            }
         }
      }
   }

   @Override
   public void setTitleText(ClientboundSetTitleTextPacket arg0_mfb39249dedba1764) {
      PacketUtils.ensureRunningOnSameThread(arg0_mfb39249dedba1764, this, this.minecraft);
      this.minecraft.gui.setTitle(arg0_mfb39249dedba1764.text());
   }

   @Override
   public void handleConfigurationStart(ClientboundStartConfigurationPacket arg0_mf626ea92c40b2c97) {
      PacketUtils.ensureRunningOnSameThread(arg0_mf626ea92c40b2c97, this, this.minecraft);
      sg.ClientTraceLog.log("configStart", "сервер вернул нас в фазу конфигурации");
      this.minecraft.getChatListener().clearQueue();
      this.sendChatAcknowledgement();
      ChatComponent.State local2_1_mf626ea92c40b2c97 = this.minecraft.gui.getChat().storeState();
      this.minecraft.clearClientLevel(new ServerReconfigScreen(RECONFIGURE_SCREEN_MESSAGE, this.connection));
      this.connection
         .setupInboundProtocol(
            net.minecraft.network.protocol.configuration.ConfigurationProtocols.CLIENTBOUND,
            new ClientConfigurationPacketListenerImpl(
               this.minecraft,
               this.connection,
               new CommonListenerCookie(
                  this.localGameProfile,
                  this.telemetryManager,
                  this.registryAccess,
                  this.enabledFeatures,
                  this.serverBrand,
                  this.serverData,
                  this.postDisconnectScreen,
                  this.serverCookies,
                  local2_1_mf626ea92c40b2c97,
                  this.customReportDetails,
                  this.serverLinks
               )
            )
         );
      this.send(ServerboundConfigurationAcknowledgedPacket.INSTANCE);
      sg.ClientTraceLog.log("configAck", "ACK перенастройки отправлен серверу");
      this.connection.setupOutboundProtocol(net.minecraft.network.protocol.configuration.ConfigurationProtocols.SERVERBOUND);
      sg.ClientTraceLog.log("configAck", "исходящий протокол переключён на CONFIGURATION");
   }

   public void prepareKeyPair() {
      this.keyPairFuture = this.minecraft.getProfileKeyPairManager().prepareKeyPair();
   }

   @Override
   public void handleSetBorderSize(ClientboundSetBorderSizePacket arg0_mb36d24f5761ba9a4) {
      PacketUtils.ensureRunningOnSameThread(arg0_mb36d24f5761ba9a4, this, this.minecraft);
      this.level.getWorldBorder().setSize(arg0_mb36d24f5761ba9a4.getSize());
   }

   @Override
   public void handlePlayerInfoRemove(ClientboundPlayerInfoRemovePacket arg0_md9873247f6f3d2d6) {
      PacketUtils.ensureRunningOnSameThread(arg0_md9873247f6f3d2d6, this, this.minecraft);

      for (UUID local3_2_md9873247f6f3d2d6 : arg0_md9873247f6f3d2d6.profileIds()) {
         this.minecraft.getPlayerSocialManager().removePlayer(local3_2_md9873247f6f3d2d6);
         PlayerInfo local4_3_md9873247f6f3d2d6 = this.playerInfoMap.remove(local3_2_md9873247f6f3d2d6);
         if (local4_3_md9873247f6f3d2d6 != null) {
            this.listedPlayers.remove(local4_3_md9873247f6f3d2d6);
         }
      }
   }

   @Override
   public void handleHurtAnimation(ClientboundHurtAnimationPacket arg0_m8950580808e816c8) {
      PacketUtils.ensureRunningOnSameThread(arg0_m8950580808e816c8, this, this.minecraft);
      Entity local2_1_m8950580808e816c8 = this.level.getEntity(arg0_m8950580808e816c8.id());
      if (local2_1_m8950580808e816c8 != null) {
         local2_1_m8950580808e816c8.animateHurt(arg0_m8950580808e816c8.yaw());
      }
   }

   @Override
   public void handleOpenScreen(ClientboundOpenScreenPacket arg0_ma6ce8330aa04288a) {
      PacketUtils.ensureRunningOnSameThread(arg0_ma6ce8330aa04288a, this, this.minecraft);
      MenuScreens.create(arg0_ma6ce8330aa04288a.getType(), this.minecraft, arg0_ma6ce8330aa04288a.getContainerId(), arg0_ma6ce8330aa04288a.getTitle());
   }

   @Override
   public void handleInitializeBorder(ClientboundInitializeBorderPacket arg0_m25fe34a455b964eb) {
      PacketUtils.ensureRunningOnSameThread(arg0_m25fe34a455b964eb, this, this.minecraft);
      WorldBorder local2_1_m25fe34a455b964eb = this.level.getWorldBorder();
      local2_1_m25fe34a455b964eb.setCenter(arg0_m25fe34a455b964eb.getNewCenterX(), arg0_m25fe34a455b964eb.getNewCenterZ());
      long local3_2_m25fe34a455b964eb = arg0_m25fe34a455b964eb.getLerpTime();
      if (local3_2_m25fe34a455b964eb > 0L) {
         local2_1_m25fe34a455b964eb.lerpSizeBetween(arg0_m25fe34a455b964eb.getOldSize(), arg0_m25fe34a455b964eb.getNewSize(), local3_2_m25fe34a455b964eb);
      } else {
         local2_1_m25fe34a455b964eb.setSize(arg0_m25fe34a455b964eb.getNewSize());
      }

      local2_1_m25fe34a455b964eb.setAbsoluteMaxSize(arg0_m25fe34a455b964eb.getNewAbsoluteMaxSize());
      local2_1_m25fe34a455b964eb.setWarningBlocks(arg0_m25fe34a455b964eb.getWarningBlocks());
      local2_1_m25fe34a455b964eb.setWarningTime(arg0_m25fe34a455b964eb.getWarningTime());
   }

   @Override
   public void handleBlockUpdate(ClientboundBlockUpdatePacket arg0_m48a8f73559d64b4a) {
      PacketUtils.ensureRunningOnSameThread(arg0_m48a8f73559d64b4a, this, this.minecraft);
      this.level.setServerVerifiedBlockState(arg0_m48a8f73559d64b4a.getPos(), arg0_m48a8f73559d64b4a.getBlockState(), 19);
      if (Baritone.settings().repackOnAnyBlockChange.value) {
         if (CachedChunk.BLOCKS_TO_KEEP_TRACK_OF.contains(arg0_m48a8f73559d64b4a.getBlockState().getBlock())) {
            this.baritoneChunkEvent(
               new ChunkEvent(
                  EventState.POST, ChunkEvent.Type.POPULATE_FULL, arg0_m48a8f73559d64b4a.getPos().getX() >> 4, arg0_m48a8f73559d64b4a.getPos().getZ() >> 4
               )
            );
         }
      }
   }

   @Override
   public void handleSetChunkCacheCenter(ClientboundSetChunkCacheCenterPacket arg0_m71221203bbbbbb51) {
      PacketUtils.ensureRunningOnSameThread(arg0_m71221203bbbbbb51, this, this.minecraft);
      sg.BotDebugLog.log(
         "chunks",
         "сервер сдвинул окно: "
            + this.level.getChunkSource().britvaViewCenterX()
            + ","
            + this.level.getChunkSource().britvaViewCenterZ()
            + " -> "
            + arg0_m71221203bbbbbb51.getX()
            + ","
            + arg0_m71221203bbbbbb51.getZ()
      );
      this.level.getChunkSource().updateViewCenter(arg0_m71221203bbbbbb51.getX(), arg0_m71221203bbbbbb51.getZ());
   }

   @Override
   public void handleSetEquipment(ClientboundSetEquipmentPacket arg0_m54706b5626888193) {
      PacketUtils.ensureRunningOnSameThread(arg0_m54706b5626888193, this, this.minecraft);
      if (this.level.getEntity(arg0_m54706b5626888193.getEntity()) instanceof LivingEntity local2_1_m54706b5626888193) {
         arg0_m54706b5626888193.getSlots()
            .forEach(arg1_m75128cb0bdd3d164 -> local2_1_m54706b5626888193.setItemSlot(arg1_m75128cb0bdd3d164.getFirst(), arg1_m75128cb0bdd3d164.getSecond()));
      }
   }

   public FuelValues fuelValues() {
      return this.fuelValues;
   }

   private ReceivingLevelScreen.Reason determineLevelLoadingReason(
      boolean arg0_m28e6e18cf929ea2e, ResourceKey<Level> arg1_m28e6e18cf929ea2e, ResourceKey<Level> arg2_m28e6e18cf929ea2e
   ) {
      ReceivingLevelScreen.Reason local4_1_m28e6e18cf929ea2e = ReceivingLevelScreen.Reason.OTHER;
      if (!arg0_m28e6e18cf929ea2e) {
         if (arg1_m28e6e18cf929ea2e == Level.NETHER || arg2_m28e6e18cf929ea2e == Level.NETHER) {
            local4_1_m28e6e18cf929ea2e = ReceivingLevelScreen.Reason.NETHER_PORTAL;
         } else if (arg1_m28e6e18cf929ea2e == Level.END || arg2_m28e6e18cf929ea2e == Level.END) {
            local4_1_m28e6e18cf929ea2e = ReceivingLevelScreen.Reason.END_PORTAL;
         }
      }

      return local4_1_m28e6e18cf929ea2e;
   }

   @Override
   public void handleTabListCustomisation(ClientboundTabListPacket arg0_m848383a68d7599e9) {
      PacketUtils.ensureRunningOnSameThread(arg0_m848383a68d7599e9, this, this.minecraft);
      this.minecraft.gui.getTabList().setHeader(arg0_m848383a68d7599e9.header().getString().isEmpty() ? null : arg0_m848383a68d7599e9.header());
      this.minecraft.gui.getTabList().setFooter(arg0_m848383a68d7599e9.footer().getString().isEmpty() ? null : arg0_m848383a68d7599e9.footer());
   }

   @Override
   public void handlePlayerAbilities(ClientboundPlayerAbilitiesPacket arg0_mb261e8501e9609f3) {
      PacketUtils.ensureRunningOnSameThread(arg0_mb261e8501e9609f3, this, this.minecraft);
      Player local2_1_mb261e8501e9609f3 = this.minecraft.player;
      local2_1_mb261e8501e9609f3.getAbilities().flying = arg0_mb261e8501e9609f3.isFlying();
      local2_1_mb261e8501e9609f3.getAbilities().instabuild = arg0_mb261e8501e9609f3.canInstabuild();
      local2_1_mb261e8501e9609f3.getAbilities().invulnerable = arg0_mb261e8501e9609f3.isInvulnerable();
      local2_1_mb261e8501e9609f3.getAbilities().mayfly = arg0_mb261e8501e9609f3.canFly();
      local2_1_mb261e8501e9609f3.getAbilities().setFlyingSpeed(arg0_mb261e8501e9609f3.getFlyingSpeed());
      local2_1_mb261e8501e9609f3.getAbilities().setWalkingSpeed(arg0_mb261e8501e9609f3.getWalkingSpeed());
   }

   public ClientLevel getLevel() {
      return this.level;
   }

   @Override
   public void handleRecipeBookRemove(ClientboundRecipeBookRemovePacket arg0_m29c26a7b6f8a2115) {
      PacketUtils.ensureRunningOnSameThread(arg0_m29c26a7b6f8a2115, this, this.minecraft);
      ClientRecipeBook local2_1_m29c26a7b6f8a2115 = this.minecraft.player.getRecipeBook();

      for (RecipeDisplayId local4_3_m29c26a7b6f8a2115 : arg0_m29c26a7b6f8a2115.recipes()) {
         local2_1_m29c26a7b6f8a2115.remove(local4_3_m29c26a7b6f8a2115);
      }

      this.refreshRecipeBook(local2_1_m29c26a7b6f8a2115);
   }

   @Override
   public void handleSetBorderLerpSize(ClientboundSetBorderLerpSizePacket arg0_me67436ea789bab18) {
      PacketUtils.ensureRunningOnSameThread(arg0_me67436ea789bab18, this, this.minecraft);
      this.level
         .getWorldBorder()
         .lerpSizeBetween(arg0_me67436ea789bab18.getOldSize(), arg0_me67436ea789bab18.getNewSize(), arg0_me67436ea789bab18.getLerpTime());
   }

   @Override
   public void handleSetPlayerInventory(ClientboundSetPlayerInventoryPacket arg0_m308ee72b45e0b421) {
      PacketUtils.ensureRunningOnSameThread(arg0_m308ee72b45e0b421, this, this.minecraft);
      this.minecraft.getTutorial().onGetItem(arg0_m308ee72b45e0b421.contents());
      this.minecraft.player.getInventory().setItem(arg0_m308ee72b45e0b421.slot(), arg0_m308ee72b45e0b421.contents());
   }

   @Override
   public void handleTickingStep(ClientboundTickingStepPacket arg0_m5c5d1d46405f2a6e) {
      PacketUtils.ensureRunningOnSameThread(arg0_m5c5d1d46405f2a6e, this, this.minecraft);
      if (this.minecraft.level != null) {
         TickRateManager local2_1_m5c5d1d46405f2a6e = this.minecraft.level.tickRateManager();
         local2_1_m5c5d1d46405f2a6e.setFrozenTicksToRun(arg0_m5c5d1d46405f2a6e.tickSteps());
      }
   }

   @Override
   public void handleSetChunkCacheRadius(ClientboundSetChunkCacheRadiusPacket arg0_m61a52af27339c1a8) {
      PacketUtils.ensureRunningOnSameThread(arg0_m61a52af27339c1a8, this, this.minecraft);
      this.serverChunkRadius = arg0_m61a52af27339c1a8.getRadius();
      if (!BotSessionManager.getInstance().isContextSwapped()) {
         this.minecraft.options.setServerRenderDistance(this.serverChunkRadius);
      }

      this.level.getChunkSource().updateViewRadius(arg0_m61a52af27339c1a8.getRadius());
   }

   @Override
   public void handlePlaceRecipe(ClientboundPlaceGhostRecipePacket arg0_me3541bfdd708ac59) {
      PacketUtils.ensureRunningOnSameThread(arg0_me3541bfdd708ac59, this, this.minecraft);
      AbstractContainerMenu local2_1_me3541bfdd708ac59 = this.minecraft.player.containerMenu;
      if (local2_1_me3541bfdd708ac59.containerId == arg0_me3541bfdd708ac59.containerId()
         && this.minecraft.screen instanceof RecipeUpdateListener local3_2_me3541bfdd708ac59) {
         local3_2_me3541bfdd708ac59.fillGhostRecipe(arg0_me3541bfdd708ac59.recipeDisplay());
      }
   }

   @Override
   public void handleUpdateTags(ClientboundUpdateTagsPacket arg0_meaf790cf86ebb95d) {
      PacketUtils.ensureRunningOnSameThread(arg0_meaf790cf86ebb95d, this, this.minecraft);
      if (britvaTagsBound && BotSessionManager.getInstance().isContextSwapped()) {
         sg.BotDebugLog.log("tags", "теги от фонового аккаунта пропущены");
      } else {
         List<Registry.PendingTags<?>> local2_2_meaf790cf86ebb95d = new ArrayList<>(arg0_meaf790cf86ebb95d.getTags().size());
         boolean local3_3_meaf790cf86ebb95d = this.connection.isMemoryConnection();
         arg0_meaf790cf86ebb95d.getTags().forEach((arg2_m773e74602570ee6b, arg3_m773e74602570ee6b) -> {
            if (!local3_3_meaf790cf86ebb95d || RegistrySynchronization.isNetworkable((ResourceKey<? extends Registry<?>>)arg2_m773e74602570ee6b)) {
               local2_2_meaf790cf86ebb95d.add(this.updateTags((ResourceKey<? extends Registry<?>>)arg2_m773e74602570ee6b, arg3_m773e74602570ee6b));
            }
         });
         local2_2_meaf790cf86ebb95d.forEach(Registry.PendingTags::apply);
         britvaTagsBound = true;
         this.fuelValues = FuelValues.vanillaBurnTimes(this.registryAccess, this.enabledFeatures);
         List<ItemStack> local4_4_meaf790cf86ebb95d = List.copyOf(CreativeModeTabs.searchTab().getDisplayItems());
         this.searchTrees.updateCreativeTags(local4_4_meaf790cf86ebb95d);
      }
   }

   public Collection<PlayerInfo> getOnlinePlayers() {
      return this.playerInfoMap.values();
   }

   @Override
   public void handleSetBorderWarningDelay(ClientboundSetBorderWarningDelayPacket arg0_ma0c45e3ec732e4f2) {
      PacketUtils.ensureRunningOnSameThread(arg0_ma0c45e3ec732e4f2, this, this.minecraft);
      this.level.getWorldBorder().setWarningTime(arg0_ma0c45e3ec732e4f2.getWarningDelay());
   }

   @Nullable
   public PlayerInfo getPlayerInfo(UUID arg0_m2f8492301b8f9d28) {
      return this.playerInfoMap.get(arg0_m2f8492301b8f9d28);
   }

   @Override
   public void handlePlayerCombatKill(ClientboundPlayerCombatKillPacket arg0_mf8ee32b256ae3534) {
      PacketUtils.ensureRunningOnSameThread(arg0_mf8ee32b256ae3534, this, this.minecraft);
      Entity local2_1_mf8ee32b256ae3534 = this.level.getEntity(arg0_mf8ee32b256ae3534.playerId());
      if (local2_1_mf8ee32b256ae3534 == this.minecraft.player) {
         this.baritonePlayerDeath();
         if (this.minecraft.player.shouldShowDeathScreen()) {
            this.minecraft.setScreen(new DeathScreen(arg0_mf8ee32b256ae3534.message(), this.level.getLevelData().isHardcore()));
         } else {
            this.minecraft.player.respawn();
         }
      }
   }

   @Override
   public void handleSetPlayerTeamPacket(ClientboundSetPlayerTeamPacket arg0_mc57007319470c6a1) {
      PacketUtils.ensureRunningOnSameThread(arg0_mc57007319470c6a1, this, this.minecraft);
      ClientboundSetPlayerTeamPacket.Action local2_1_mc57007319470c6a1 = arg0_mc57007319470c6a1.getTeamAction();
      PlayerTeam local3_2_mc57007319470c6a1;
      if (local2_1_mc57007319470c6a1 == ClientboundSetPlayerTeamPacket.Action.ADD) {
         local3_2_mc57007319470c6a1 = this.scoreboard.addPlayerTeam(arg0_mc57007319470c6a1.getName());
      } else {
         local3_2_mc57007319470c6a1 = this.scoreboard.getPlayerTeam(arg0_mc57007319470c6a1.getName());
         if (local3_2_mc57007319470c6a1 == null) {
            LOGGER.warn(
               "Received packet for unknown team {}: team action: {}, player action: {}",
               arg0_mc57007319470c6a1.getName(),
               arg0_mc57007319470c6a1.getTeamAction(),
               arg0_mc57007319470c6a1.getPlayerAction()
            );
            AutoEventLoot.requestWorldStateReconnect();
            return;
         }
      }

      Optional<ClientboundSetPlayerTeamPacket.Parameters> local4_6_mc57007319470c6a1 = arg0_mc57007319470c6a1.getParameters();
      local4_6_mc57007319470c6a1.ifPresent(arg1_m248d572dc920d5a6 -> {
         local3_2_mc57007319470c6a1.setDisplayName(arg1_m248d572dc920d5a6.getDisplayName());
         local3_2_mc57007319470c6a1.setColor(arg1_m248d572dc920d5a6.getColor());
         local3_2_mc57007319470c6a1.unpackOptions(arg1_m248d572dc920d5a6.getOptions());
         Team.Visibility local2_1_m248d572dc920d5a6 = Team.Visibility.byName(arg1_m248d572dc920d5a6.getNametagVisibility());
         if (local2_1_m248d572dc920d5a6 != null) {
            local3_2_mc57007319470c6a1.setNameTagVisibility(local2_1_m248d572dc920d5a6);
         }

         Team.CollisionRule local3_3_m248d572dc920d5a6 = Team.CollisionRule.byName(arg1_m248d572dc920d5a6.getCollisionRule());
         if (local3_3_m248d572dc920d5a6 != null) {
            local3_2_mc57007319470c6a1.setCollisionRule(local3_3_m248d572dc920d5a6);
         }

         local3_2_mc57007319470c6a1.setPlayerPrefix(arg1_m248d572dc920d5a6.getPlayerPrefix());
         local3_2_mc57007319470c6a1.setPlayerSuffix(arg1_m248d572dc920d5a6.getPlayerSuffix());
      });
      ClientboundSetPlayerTeamPacket.Action local5_7_mc57007319470c6a1 = arg0_mc57007319470c6a1.getPlayerAction();
      if (local5_7_mc57007319470c6a1 == ClientboundSetPlayerTeamPacket.Action.ADD) {
         for (String local7_9_mc57007319470c6a1 : arg0_mc57007319470c6a1.getPlayers()) {
            this.scoreboard.addPlayerToTeam(local7_9_mc57007319470c6a1, local3_2_mc57007319470c6a1);
         }
      } else if (local5_7_mc57007319470c6a1 == ClientboundSetPlayerTeamPacket.Action.REMOVE) {
         for (String local7_14_mc57007319470c6a1 : arg0_mc57007319470c6a1.getPlayers()) {
            this.scoreboard.removePlayerFromTeam(local7_14_mc57007319470c6a1, local3_2_mc57007319470c6a1);
         }
      }

      if (local2_1_mc57007319470c6a1 == ClientboundSetPlayerTeamPacket.Action.REMOVE) {
         this.scoreboard.removePlayerTeam(local3_2_mc57007319470c6a1);
      }
   }

   @Override
   public void handleUpdateMobEffect(ClientboundUpdateMobEffectPacket arg0_mf5f499e552ba117a) {
      PacketUtils.ensureRunningOnSameThread(arg0_mf5f499e552ba117a, this, this.minecraft);
      Entity local2_1_mf5f499e552ba117a = this.level.getEntity(arg0_mf5f499e552ba117a.getEntityId());
      if (local2_1_mf5f499e552ba117a instanceof LivingEntity) {
         Holder<MobEffect> local3_2_mf5f499e552ba117a = arg0_mf5f499e552ba117a.getEffect();
         MobEffectInstance local4_3_mf5f499e552ba117a = new MobEffectInstance(
            local3_2_mf5f499e552ba117a,
            arg0_mf5f499e552ba117a.getEffectDurationTicks(),
            arg0_mf5f499e552ba117a.getEffectAmplifier(),
            arg0_mf5f499e552ba117a.isEffectAmbient(),
            arg0_mf5f499e552ba117a.isEffectVisible(),
            arg0_mf5f499e552ba117a.effectShowsIcon(),
            null
         );
         if (!arg0_mf5f499e552ba117a.shouldBlend()) {
            local4_3_mf5f499e552ba117a.skipBlending();
         }

         ((LivingEntity)local2_1_mf5f499e552ba117a).forceAddEffect(local4_3_mf5f499e552ba117a, null);
      }
   }

   @Override
   public void handleSetEntityMotion(ClientboundSetEntityMotionPacket arg0_mdc14954841654802) {
      PacketUtils.ensureRunningOnSameThread(arg0_mdc14954841654802, this, this.minecraft);
      Entity local2_1_mdc14954841654802 = this.level.getEntity(arg0_mdc14954841654802.getId());
      if (local2_1_mdc14954841654802 != null) {
         local2_1_mdc14954841654802.lerpMotion(arg0_mdc14954841654802.getXa(), arg0_mdc14954841654802.getYa(), arg0_mdc14954841654802.getZa());
      }
   }

   @Override
   public void handleRotateMob(ClientboundRotateHeadPacket arg0_m0349819f55ee29a0) {
      PacketUtils.ensureRunningOnSameThread(arg0_m0349819f55ee29a0, this, this.minecraft);
      Entity local2_1_m0349819f55ee29a0 = arg0_m0349819f55ee29a0.getEntity(this.level);
      if (local2_1_m0349819f55ee29a0 != null) {
         local2_1_m0349819f55ee29a0.lerpHeadTo(arg0_m0349819f55ee29a0.getYHeadRot(), 3);
      }
   }

   private void baritonePlayerDeath() {
      for (IBaritone local2_2_mb5c9a8ddce0523d7 : BaritoneAPI.getProvider().getAllBaritones()) {
         LocalPlayer local3_3_mb5c9a8ddce0523d7 = local2_2_mb5c9a8ddce0523d7.getPlayerContext().player();
         if (local3_3_mb5c9a8ddce0523d7 != null && local3_3_mb5c9a8ddce0523d7.connection == this) {
            try {
               local2_2_mb5c9a8ddce0523d7.getGameEventHandler().onPlayerDeath();
            } catch (Throwable local4_7_mb5c9a8ddce0523d7) {
               sg.ClientTraceLog.log("baritone", "onPlayerDeath упал: " + local4_7_mb5c9a8ddce0523d7);
            }
         }
      }
   }

   @Override
   public void handleTagQueryPacket(ClientboundTagQueryPacket arg0_ma0392756a5c98c53) {
      PacketUtils.ensureRunningOnSameThread(arg0_ma0392756a5c98c53, this, this.minecraft);
      if (!this.debugQueryHandler.handleResponse(arg0_ma0392756a5c98c53.getTransactionId(), arg0_ma0392756a5c98c53.getTag())) {
         LOGGER.debug("Got unhandled response to tag query {}", arg0_ma0392756a5c98c53.getTransactionId());
      }
   }

   @Override
   public void handleLevelChunkWithLight(ClientboundLevelChunkWithLightPacket arg0_ma6aa2d882b7b6c44) {
      PacketUtils.ensureRunningOnSameThread(arg0_ma6aa2d882b7b6c44, this, this.minecraft);
      int local2_1_ma6aa2d882b7b6c44 = arg0_ma6aa2d882b7b6c44.getX();
      int local3_2_ma6aa2d882b7b6c44 = arg0_ma6aa2d882b7b6c44.getZ();
      this.updateLevelChunk(local2_1_ma6aa2d882b7b6c44, local3_2_ma6aa2d882b7b6c44, arg0_ma6aa2d882b7b6c44.getChunkData());
      ClientboundLightUpdatePacketData local4_3_ma6aa2d882b7b6c44 = arg0_ma6aa2d882b7b6c44.getLightData();
      this.level.queueLightUpdate(() -> {
         this.applyLightData(local2_1_ma6aa2d882b7b6c44, local3_2_ma6aa2d882b7b6c44, local4_3_ma6aa2d882b7b6c44, false);
         LevelChunk local4_1_m81a0f3e049b36df7 = this.level.getChunkSource().getChunk(local2_1_ma6aa2d882b7b6c44, local3_2_ma6aa2d882b7b6c44, false);
         if (local4_1_m81a0f3e049b36df7 != null) {
            this.enableChunkLight(local4_1_m81a0f3e049b36df7, local2_1_ma6aa2d882b7b6c44, local3_2_ma6aa2d882b7b6c44);
            if (!BotSessionManager.getInstance().isContextSwapped()) {
               this.minecraft.levelRenderer.onChunkReadyToRender(local4_1_m81a0f3e049b36df7.getPos());
            }
         }
      });
      this.baritoneChunkEvent(
         new ChunkEvent(
            EventState.POST,
            !arg0_ma6aa2d882b7b6c44.isSkippable() ? ChunkEvent.Type.POPULATE_FULL : ChunkEvent.Type.POPULATE_PARTIAL,
            arg0_ma6aa2d882b7b6c44.getX(),
            arg0_ma6aa2d882b7b6c44.getZ()
         )
      );
   }

   @Override
   public boolean isAcceptingMessages() {
      return this.connection.isConnected() && !this.closed;
   }

   @Override
   public void setActionBarText(ClientboundSetActionBarTextPacket arg0_m7c52c9d8c52a91a7) {
      PacketUtils.ensureRunningOnSameThread(arg0_m7c52c9d8c52a91a7, this, this.minecraft);
      this.minecraft.gui.setOverlayMessage(arg0_m7c52c9d8c52a91a7.text(), false);
   }

   @Override
   public void setTitlesAnimation(ClientboundSetTitlesAnimationPacket arg0_m5ab8a8fdfdfe4999) {
      PacketUtils.ensureRunningOnSameThread(arg0_m5ab8a8fdfdfe4999, this, this.minecraft);
      this.minecraft.gui.setTimes(arg0_m5ab8a8fdfdfe4999.getFadeIn(), arg0_m5ab8a8fdfdfe4999.getStay(), arg0_m5ab8a8fdfdfe4999.getFadeOut());
   }

   @Override
   public void handleRemoveEntities(ClientboundRemoveEntitiesPacket arg0_m2769150d2084b175) {
      PacketUtils.ensureRunningOnSameThread(arg0_m2769150d2084b175, this, this.minecraft);
      if (this.level != null) {
         arg0_m2769150d2084b175.getEntityIds().forEach(arg0_mcd674995cb995be1 -> {
            Entity local2_1_mcd674995cb995be1 = this.level.getEntity(arg0_mcd674995cb995be1);
            if (local2_1_mcd674995cb995be1 != null) {
               if (local2_1_mcd674995cb995be1.hasIndirectPassenger(this.minecraft.player)) {
                  LOGGER.debug("Remove entity {}:{} that has player as passenger", local2_1_mcd674995cb995be1.getType(), arg0_mcd674995cb995be1);
                  this.removedPlayerVehicleId = OptionalInt.of(arg0_mcd674995cb995be1);
               }

               this.level.removeEntity(arg0_mcd674995cb995be1, Entity.RemovalReason.DISCARDED);
            }
         });
      }
   }

   @Override
   public void handleCommands(ClientboundCommandsPacket arg0_m6afbd0c2d4b106c0) {
      PacketUtils.ensureRunningOnSameThread(arg0_m6afbd0c2d4b106c0, this, this.minecraft);
      this.commands = new CommandDispatcher<>(arg0_m6afbd0c2d4b106c0.getRoot(CommandBuildContext.simple(this.registryAccess, this.enabledFeatures)));
   }

   @Override
   public void handleStopSoundEvent(ClientboundStopSoundPacket arg0_ma097d51efec69d03) {
      PacketUtils.ensureRunningOnSameThread(arg0_ma097d51efec69d03, this, this.minecraft);
      if (!BotSessionManager.getInstance().isContextSwapped()) {
         this.minecraft.getSoundManager().stop(arg0_ma097d51efec69d03.getName(), arg0_ma097d51efec69d03.getSource());
      }
   }

   public SessionSearchTrees searchTrees() {
      return this.searchTrees;
   }

   public Collection<UUID> getOnlinePlayerIds() {
      return this.playerInfoMap.keySet();
   }

   @Override
   public void handleGameEvent(ClientboundGameEventPacket arg0_m635a4053e26eb53c) {
      PacketUtils.ensureRunningOnSameThread(arg0_m635a4053e26eb53c, this, this.minecraft);
      Player local2_1_m635a4053e26eb53c = this.minecraft.player;
      ClientboundGameEventPacket.Type local3_2_m635a4053e26eb53c = arg0_m635a4053e26eb53c.getEvent();
      float local4_3_m635a4053e26eb53c = arg0_m635a4053e26eb53c.getParam();
      int local5_4_m635a4053e26eb53c = Mth.floor(local4_3_m635a4053e26eb53c + 0.5F);
      if (local3_2_m635a4053e26eb53c == ClientboundGameEventPacket.NO_RESPAWN_BLOCK_AVAILABLE) {
         local2_1_m635a4053e26eb53c.displayClientMessage(Component.translatable("block.minecraft.spawn.not_valid"), false);
      } else if (local3_2_m635a4053e26eb53c == ClientboundGameEventPacket.START_RAINING) {
         this.level.getLevelData().setRaining(true);
         this.level.setRainLevel(0.0F);
      } else if (local3_2_m635a4053e26eb53c == ClientboundGameEventPacket.STOP_RAINING) {
         this.level.getLevelData().setRaining(false);
         this.level.setRainLevel(1.0F);
      } else if (local3_2_m635a4053e26eb53c == ClientboundGameEventPacket.CHANGE_GAME_MODE) {
         this.minecraft.gameMode.setLocalMode(GameType.byId(local5_4_m635a4053e26eb53c));
      } else if (local3_2_m635a4053e26eb53c == ClientboundGameEventPacket.WIN_GAME) {
         this.minecraft.setScreen(new WinScreen(true, () -> {
            this.minecraft.player.connection.send(new ServerboundClientCommandPacket(ServerboundClientCommandPacket.Action.PERFORM_RESPAWN));
            this.minecraft.setScreen(null);
         }));
      } else if (local3_2_m635a4053e26eb53c == ClientboundGameEventPacket.DEMO_EVENT) {
         Options local6_10_m635a4053e26eb53c = this.minecraft.options;
         if (local4_3_m635a4053e26eb53c == 0.0F) {
            this.minecraft.setScreen(new DemoIntroScreen());
         } else if (local4_3_m635a4053e26eb53c == 101.0F) {
            this.minecraft
               .gui
               .getChat()
               .addMessage(
                  Component.translatable(
                     "demo.help.movement",
                     local6_10_m635a4053e26eb53c.keyUp.getTranslatedKeyMessage(),
                     local6_10_m635a4053e26eb53c.keyLeft.getTranslatedKeyMessage(),
                     local6_10_m635a4053e26eb53c.keyDown.getTranslatedKeyMessage(),
                     local6_10_m635a4053e26eb53c.keyRight.getTranslatedKeyMessage()
                  )
               );
         } else if (local4_3_m635a4053e26eb53c == 102.0F) {
            this.minecraft.gui.getChat().addMessage(Component.translatable("demo.help.jump", local6_10_m635a4053e26eb53c.keyJump.getTranslatedKeyMessage()));
         } else if (local4_3_m635a4053e26eb53c == 103.0F) {
            this.minecraft
               .gui
               .getChat()
               .addMessage(Component.translatable("demo.help.inventory", local6_10_m635a4053e26eb53c.keyInventory.getTranslatedKeyMessage()));
         } else if (local4_3_m635a4053e26eb53c == 104.0F) {
            this.minecraft.gui.getChat().addMessage(Component.translatable("demo.day.6", local6_10_m635a4053e26eb53c.keyScreenshot.getTranslatedKeyMessage()));
         }
      } else if (local3_2_m635a4053e26eb53c == ClientboundGameEventPacket.ARROW_HIT_PLAYER) {
         this.level
            .playSound(
               local2_1_m635a4053e26eb53c,
               local2_1_m635a4053e26eb53c.getX(),
               local2_1_m635a4053e26eb53c.getEyeY(),
               local2_1_m635a4053e26eb53c.getZ(),
               SoundEvents.ARROW_HIT_PLAYER,
               SoundSource.PLAYERS,
               0.18F,
               0.45F
            );
      } else if (local3_2_m635a4053e26eb53c == ClientboundGameEventPacket.RAIN_LEVEL_CHANGE) {
         this.level.setRainLevel(local4_3_m635a4053e26eb53c);
      } else if (local3_2_m635a4053e26eb53c == ClientboundGameEventPacket.THUNDER_LEVEL_CHANGE) {
         this.level.setThunderLevel(local4_3_m635a4053e26eb53c);
      } else if (local3_2_m635a4053e26eb53c == ClientboundGameEventPacket.PUFFER_FISH_STING) {
         this.level
            .playSound(
               local2_1_m635a4053e26eb53c,
               local2_1_m635a4053e26eb53c.getX(),
               local2_1_m635a4053e26eb53c.getY(),
               local2_1_m635a4053e26eb53c.getZ(),
               SoundEvents.PUFFER_FISH_STING,
               SoundSource.NEUTRAL,
               1.0F,
               1.0F
            );
      } else if (local3_2_m635a4053e26eb53c == ClientboundGameEventPacket.GUARDIAN_ELDER_EFFECT) {
         this.level
            .addParticle(
               ParticleTypes.ELDER_GUARDIAN,
               local2_1_m635a4053e26eb53c.getX(),
               local2_1_m635a4053e26eb53c.getY(),
               local2_1_m635a4053e26eb53c.getZ(),
               0.0,
               0.0,
               0.0
            );
         if (local5_4_m635a4053e26eb53c == 1) {
            this.level
               .playSound(
                  local2_1_m635a4053e26eb53c,
                  local2_1_m635a4053e26eb53c.getX(),
                  local2_1_m635a4053e26eb53c.getY(),
                  local2_1_m635a4053e26eb53c.getZ(),
                  SoundEvents.ELDER_GUARDIAN_CURSE,
                  SoundSource.HOSTILE,
                  1.0F,
                  1.0F
               );
         }
      } else if (local3_2_m635a4053e26eb53c == ClientboundGameEventPacket.IMMEDIATE_RESPAWN) {
         this.minecraft.player.setShowDeathScreen(local4_3_m635a4053e26eb53c == 0.0F);
      } else if (local3_2_m635a4053e26eb53c == ClientboundGameEventPacket.LIMITED_CRAFTING) {
         this.minecraft.player.setDoLimitedCrafting(local4_3_m635a4053e26eb53c == 1.0F);
      } else if (local3_2_m635a4053e26eb53c == ClientboundGameEventPacket.LEVEL_CHUNKS_LOAD_START && this.levelLoadStatusManager != null) {
         this.levelLoadStatusManager.loadingPacketsReceived();
      }
   }

   private void enableChunkLight(LevelChunk arg0_mf89bf90d39a3d60a, int arg1_mf89bf90d39a3d60a, int arg2_mf89bf90d39a3d60a) {
      LevelLightEngine local4_1_mf89bf90d39a3d60a = this.level.getChunkSource().getLightEngine();
      LevelChunkSection[] local5_2_mf89bf90d39a3d60a = arg0_mf89bf90d39a3d60a.getSections();
      ChunkPos local6_3_mf89bf90d39a3d60a = arg0_mf89bf90d39a3d60a.getPos();

      for (int local7_4_mf89bf90d39a3d60a = 0; local7_4_mf89bf90d39a3d60a < local5_2_mf89bf90d39a3d60a.length; local7_4_mf89bf90d39a3d60a++) {
         LevelChunkSection local8_5_mf89bf90d39a3d60a = local5_2_mf89bf90d39a3d60a[local7_4_mf89bf90d39a3d60a];
         int local9_6_mf89bf90d39a3d60a = this.level.getSectionYFromSectionIndex(local7_4_mf89bf90d39a3d60a);
         local4_1_mf89bf90d39a3d60a.updateSectionStatus(
            SectionPos.of(local6_3_mf89bf90d39a3d60a, local9_6_mf89bf90d39a3d60a), local8_5_mf89bf90d39a3d60a.hasOnlyAir()
         );
      }

      this.level
         .setSectionRangeDirty(
            arg1_mf89bf90d39a3d60a - 1,
            this.level.getMinSectionY(),
            arg2_mf89bf90d39a3d60a - 1,
            arg1_mf89bf90d39a3d60a + 1,
            this.level.getMaxSectionY(),
            arg2_mf89bf90d39a3d60a + 1
         );
   }

   @Override
   public void handleContainerClose(ClientboundContainerClosePacket arg0_madbbc15207ae31c8) {
      PacketUtils.ensureRunningOnSameThread(arg0_madbbc15207ae31c8, this, this.minecraft);
      this.minecraft.player.clientSideCloseContainer();
   }

   @Override
   public void handleContainerSetData(ClientboundContainerSetDataPacket arg0_mf82819141eff2d62) {
      PacketUtils.ensureRunningOnSameThread(arg0_mf82819141eff2d62, this, this.minecraft);
      Player local2_1_mf82819141eff2d62 = this.minecraft.player;
      if (local2_1_mf82819141eff2d62.containerMenu != null && local2_1_mf82819141eff2d62.containerMenu.containerId == arg0_mf82819141eff2d62.getContainerId()) {
         local2_1_mf82819141eff2d62.containerMenu.setData(arg0_mf82819141eff2d62.getId(), arg0_mf82819141eff2d62.getValue());
      }
   }

   private <T> Registry.PendingTags<T> updateTags(
      ResourceKey<? extends Registry<? extends T>> arg0_m296200315659a822, TagNetworkSerialization.NetworkPayload arg1_m296200315659a822
   ) {
      Registry<T> local3_1_m296200315659a822 = this.registryAccess.lookupOrThrow(arg0_m296200315659a822);
      return local3_1_m296200315659a822.prepareTagReload(arg1_m296200315659a822.resolve(local3_1_m296200315659a822));
   }

   public DebugQueryHandler getDebugQueryHandler() {
      return this.debugQueryHandler;
   }

   @Override
   public void handlePlayerChat(ClientboundPlayerChatPacket arg0_mfd78abbe0996c918) {
      PacketUtils.ensureRunningOnSameThread(arg0_mfd78abbe0996c918, this, this.minecraft);
      Optional<SignedMessageBody> local2_1_mfd78abbe0996c918 = arg0_mfd78abbe0996c918.body().unpack(this.messageSignatureCache);
      if (local2_1_mfd78abbe0996c918.isEmpty()) {
         this.connection.disconnect(INVALID_PACKET);
      } else {
         this.messageSignatureCache.push(local2_1_mfd78abbe0996c918.get(), arg0_mfd78abbe0996c918.signature());
         UUID local3_3_mfd78abbe0996c918 = arg0_mfd78abbe0996c918.sender();
         PlayerInfo local4_4_mfd78abbe0996c918 = this.getPlayerInfo(local3_3_mfd78abbe0996c918);
         if (local4_4_mfd78abbe0996c918 == null) {
            LOGGER.error("Received player chat packet for unknown player with ID: {}", local3_3_mfd78abbe0996c918);
            this.minecraft.getChatListener().handleChatMessageError(local3_3_mfd78abbe0996c918, arg0_mfd78abbe0996c918.chatType());
         } else {
            RemoteChatSession local5_6_mfd78abbe0996c918 = local4_4_mfd78abbe0996c918.getChatSession();
            SignedMessageLink local6_7_mfd78abbe0996c918;
            if (local5_6_mfd78abbe0996c918 != null) {
               local6_7_mfd78abbe0996c918 = new SignedMessageLink(
                  arg0_mfd78abbe0996c918.index(), local3_3_mfd78abbe0996c918, local5_6_mfd78abbe0996c918.sessionId()
               );
            } else {
               local6_7_mfd78abbe0996c918 = SignedMessageLink.unsigned(local3_3_mfd78abbe0996c918);
            }

            PlayerChatMessage local7_10_mfd78abbe0996c918 = new PlayerChatMessage(
               local6_7_mfd78abbe0996c918,
               arg0_mfd78abbe0996c918.signature(),
               local2_1_mfd78abbe0996c918.get(),
               arg0_mfd78abbe0996c918.unsignedContent(),
               arg0_mfd78abbe0996c918.filterMask()
            );
            local7_10_mfd78abbe0996c918 = local4_4_mfd78abbe0996c918.getMessageValidator().updateAndValidate(local7_10_mfd78abbe0996c918);
            if (local7_10_mfd78abbe0996c918 != null) {
               this.minecraft
                  .getChatListener()
                  .handlePlayerChatMessage(local7_10_mfd78abbe0996c918, local4_4_mfd78abbe0996c918.getProfile(), arg0_mfd78abbe0996c918.chatType());
            } else {
               this.minecraft.getChatListener().handleChatMessageError(local3_3_mfd78abbe0996c918, arg0_mfd78abbe0996c918.chatType());
            }
         }
      }
   }

   @Override
   public void handleRemoveMobEffect(ClientboundRemoveMobEffectPacket arg0_mab9bca286252c18d) {
      PacketUtils.ensureRunningOnSameThread(arg0_mab9bca286252c18d, this, this.minecraft);
      if (arg0_mab9bca286252c18d.getEntity(this.level) instanceof LivingEntity local2_1_mab9bca286252c18d) {
         local2_1_mab9bca286252c18d.removeEffectNoUpdate(arg0_mab9bca286252c18d.effect());
      }
   }

   @Override
   public void handleRecipeBookSettings(ClientboundRecipeBookSettingsPacket arg0_mf1083c4b6e25e76a) {
      PacketUtils.ensureRunningOnSameThread(arg0_mf1083c4b6e25e76a, this, this.minecraft);
      ClientRecipeBook local2_1_mf1083c4b6e25e76a = this.minecraft.player.getRecipeBook();
      local2_1_mf1083c4b6e25e76a.setBookSettings(arg0_mf1083c4b6e25e76a.bookSettings());
      this.refreshRecipeBook(local2_1_mf1083c4b6e25e76a);
   }

   @Override
   public void handleChangeDifficulty(ClientboundChangeDifficultyPacket arg0_m3c8a7a41586c6877) {
      PacketUtils.ensureRunningOnSameThread(arg0_m3c8a7a41586c6877, this, this.minecraft);
      this.levelData.setDifficulty(arg0_m3c8a7a41586c6877.getDifficulty());
      this.levelData.setDifficultyLocked(arg0_m3c8a7a41586c6877.isLocked());
   }

   @Override
   public void handleMinecartAlongTrack(ClientboundMoveMinecartPacket arg0_m205b84130c851dfc) {
      PacketUtils.ensureRunningOnSameThread(arg0_m205b84130c851dfc, this, this.minecraft);
      Entity local2_1_m205b84130c851dfc = arg0_m205b84130c851dfc.getEntity(this.level);
      if (local2_1_m205b84130c851dfc instanceof AbstractMinecart local3_2_m205b84130c851dfc
         && !local2_1_m205b84130c851dfc.isControlledByLocalInstance()
         && local3_2_m205b84130c851dfc.getBehavior() instanceof NewMinecartBehavior local4_3_m205b84130c851dfc) {
         local4_3_m205b84130c851dfc.lerpSteps.addAll(arg0_m205b84130c851dfc.lerpSteps());
      }
   }

   @Override
   public void handleDeleteChat(ClientboundDeleteChatPacket arg0_m6ba8cf6d0d82628c) {
      PacketUtils.ensureRunningOnSameThread(arg0_m6ba8cf6d0d82628c, this, this.minecraft);
      Optional<MessageSignature> local2_1_m6ba8cf6d0d82628c = arg0_m6ba8cf6d0d82628c.messageSignature().unpack(this.messageSignatureCache);
      if (local2_1_m6ba8cf6d0d82628c.isEmpty()) {
         this.connection.disconnect(INVALID_PACKET);
      } else {
         this.lastSeenMessages.ignorePending(local2_1_m6ba8cf6d0d82628c.get());
         if (!this.minecraft.getChatListener().removeFromDelayedMessageQueue(local2_1_m6ba8cf6d0d82628c.get())) {
            this.minecraft.gui.getChat().deleteMessage(local2_1_m6ba8cf6d0d82628c.get());
         }
      }
   }

   @Override
   public void setSubtitleText(ClientboundSetSubtitleTextPacket arg0_m82829aed55ff5990) {
      PacketUtils.ensureRunningOnSameThread(arg0_m82829aed55ff5990, this, this.minecraft);
      this.minecraft.gui.setSubtitle(arg0_m82829aed55ff5990.text());
   }

   @Override
   public void handleEntityLinkPacket(ClientboundSetEntityLinkPacket arg0_m86a6a397f290bd78) {
      PacketUtils.ensureRunningOnSameThread(arg0_m86a6a397f290bd78, this, this.minecraft);
      if (this.level.getEntity(arg0_m86a6a397f290bd78.getSourceId()) instanceof Leashable local2_1_m86a6a397f290bd78) {
         local2_1_m86a6a397f290bd78.setDelayedLeashHolderId(arg0_m86a6a397f290bd78.getDestId());
      }
   }

   public void sendChat(String arg0_ma3b1e4ac7a2ce95f) {
      ChatEvent local2_1_ma3b1e4ac7a2ce95f = new ChatEvent(arg0_ma3b1e4ac7a2ce95f);
      IBaritone local3_2_ma3b1e4ac7a2ce95f = BaritoneAPI.getProvider().getBaritoneForPlayer(this.minecraft.player);
      if (local3_2_ma3b1e4ac7a2ce95f != null) {
         local3_2_ma3b1e4ac7a2ce95f.getGameEventHandler().onSendChatMessage(local2_1_ma3b1e4ac7a2ce95f);
         if (local2_1_ma3b1e4ac7a2ce95f.isCancelled()) {
            return;
         }
      }

      Instant local4_4_ma3b1e4ac7a2ce95f = Instant.now();
      long local5_5_ma3b1e4ac7a2ce95f = Crypt.SaltSupplier.getLong();
      LastSeenMessagesTracker.Update local7_6_ma3b1e4ac7a2ce95f = this.lastSeenMessages.generateAndApplyUpdate();
      MessageSignature local8_7_ma3b1e4ac7a2ce95f = this.signedMessageEncoder
         .pack(new SignedMessageBody(arg0_ma3b1e4ac7a2ce95f, local4_4_ma3b1e4ac7a2ce95f, local5_5_ma3b1e4ac7a2ce95f, local7_6_ma3b1e4ac7a2ce95f.lastSeen()));
      this.send(
         new ServerboundChatPacket(
            arg0_ma3b1e4ac7a2ce95f, local4_4_ma3b1e4ac7a2ce95f, local5_5_ma3b1e4ac7a2ce95f, local8_7_ma3b1e4ac7a2ce95f, local7_6_ma3b1e4ac7a2ce95f.update()
         )
      );
   }

   @Override
   public void handleBlockChangedAck(ClientboundBlockChangedAckPacket arg0_m671eb390fd33a7b7) {
      PacketUtils.ensureRunningOnSameThread(arg0_m671eb390fd33a7b7, this, this.minecraft);
      this.level.handleBlockChangedAck(arg0_m671eb390fd33a7b7.sequence());
   }

   @Override
   public void handleEntityEvent(ClientboundEntityEventPacket arg0_m22cf82e1e20144fc) {
      PacketUtils.ensureRunningOnSameThread(arg0_m22cf82e1e20144fc, this, this.minecraft);
      Entity local2_1_m22cf82e1e20144fc = arg0_m22cf82e1e20144fc.getEntity(this.level);
      if (local2_1_m22cf82e1e20144fc != null) {
         switch (arg0_m22cf82e1e20144fc.getEventId()) {
            case 21:
               if (!BotSessionManager.getInstance().isContextSwapped()) {
                  this.minecraft.getSoundManager().play(new GuardianAttackSoundInstance((Guardian)local2_1_m22cf82e1e20144fc));
               }
               break;
            case 35:
               int local3_4_m22cf82e1e20144fc = 40;
               if (!BotSessionManager.getInstance().isContextSwapped()) {
                  this.minecraft.particleEngine.createTrackingEmitter(local2_1_m22cf82e1e20144fc, ParticleTypes.TOTEM_OF_UNDYING, 30);
               }

               this.level
                  .playLocalSound(
                     local2_1_m22cf82e1e20144fc.getX(),
                     local2_1_m22cf82e1e20144fc.getY(),
                     local2_1_m22cf82e1e20144fc.getZ(),
                     SoundEvents.TOTEM_USE,
                     local2_1_m22cf82e1e20144fc.getSoundSource(),
                     1.0F,
                     1.0F,
                     false
                  );
               if (!BotSessionManager.getInstance().isContextSwapped() && local2_1_m22cf82e1e20144fc instanceof Player) {
                  sg.PlayerCombatStats.recordTotemPop(local2_1_m22cf82e1e20144fc);
               }

               OverlayRenderEvent local4_7_m22cf82e1e20144fc = new OverlayRenderEvent(OverlayRenderEvent.OverlayType.TOTEM);
               BritvaClient.getInstance().getEventBus().post(local4_7_m22cf82e1e20144fc);
               if (local2_1_m22cf82e1e20144fc == this.minecraft.player && !BotSessionManager.getInstance().isContextSwapped() && !local4_7_m22cf82e1e20144fc.isCancelled()) {
                  this.minecraft.gameRenderer.displayItemActivation(findTotem(this.minecraft.player));
               }
               break;
            case 63:
               if (!BotSessionManager.getInstance().isContextSwapped()) {
                  this.minecraft.getSoundManager().play(new SnifferSoundInstance((Sniffer)local2_1_m22cf82e1e20144fc));
               }
               break;
            default:
               if (arg0_m22cf82e1e20144fc.getEventId() == 3 && local2_1_m22cf82e1e20144fc instanceof Player && !BotSessionManager.getInstance().isContextSwapped()) {
                  sg.PlayerCombatStats.recordDeath(local2_1_m22cf82e1e20144fc);
               }

               local2_1_m22cf82e1e20144fc.handleEntityEvent(arg0_m22cf82e1e20144fc.getEventId());
         }
      }
   }

   private void initializeChatSession(ClientboundPlayerInfoUpdatePacket.Entry arg0_m3e06031ef539447f, PlayerInfo arg1_m3e06031ef539447f) {
      GameProfile local3_1_m3e06031ef539447f = arg1_m3e06031ef539447f.getProfile();
      SignatureValidator local4_2_m3e06031ef539447f = this.minecraft.getProfileKeySignatureValidator();
      if (local4_2_m3e06031ef539447f == null) {
         LOGGER.warn("Ignoring chat session from {} due to missing Services public key", local3_1_m3e06031ef539447f.getName());
         arg1_m3e06031ef539447f.clearChatSession(this.enforcesSecureChat());
      } else {
         RemoteChatSession.Data local5_4_m3e06031ef539447f = arg0_m3e06031ef539447f.chatSession();
         if (local5_4_m3e06031ef539447f != null) {
            try {
               RemoteChatSession local6_6_m3e06031ef539447f = local5_4_m3e06031ef539447f.validate(local3_1_m3e06031ef539447f, local4_2_m3e06031ef539447f);
               arg1_m3e06031ef539447f.setChatSession(local6_6_m3e06031ef539447f);
            } catch (ProfilePublicKey.ValidationException local6_9_m3e06031ef539447f) {
               LOGGER.error("Failed to validate profile key for player: '{}'", local3_1_m3e06031ef539447f.getName(), local6_9_m3e06031ef539447f);
               arg1_m3e06031ef539447f.clearChatSession(this.enforcesSecureChat());
            }
         } else {
            arg1_m3e06031ef539447f.clearChatSession(this.enforcesSecureChat());
         }
      }
   }

   public RegistryAccess.Frozen registryAccess() {
      return this.registryAccess;
   }

   public void updateSearchTrees() {
      this.searchTrees.rebuildAfterLanguageChange();
   }

   @Override
   public void handleAddEntity(ClientboundAddEntityPacket arg0_mc441bfbd7b68be49) {
      PacketUtils.ensureRunningOnSameThread(arg0_mc441bfbd7b68be49, this, this.minecraft);
      if (this.removedPlayerVehicleId.isPresent() && this.removedPlayerVehicleId.getAsInt() == arg0_mc441bfbd7b68be49.getId()) {
         this.removedPlayerVehicleId = OptionalInt.empty();
      }

      Entity local2_2_mc441bfbd7b68be49 = this.createEntityFromPacket(arg0_mc441bfbd7b68be49);
      if (local2_2_mc441bfbd7b68be49 != null) {
         local2_2_mc441bfbd7b68be49.recreateFromPacket(arg0_mc441bfbd7b68be49);
         this.level.addEntity(local2_2_mc441bfbd7b68be49);
         this.postAddEntitySoundInstance(local2_2_mc441bfbd7b68be49);
      } else {
         LOGGER.warn("Skipping Entity with id {}", arg0_mc441bfbd7b68be49.getType());
      }
   }

   @Override
   public void handleMoveEntity(ClientboundMoveEntityPacket arg0_m0f277b9a0de1d3d3) {
      PacketUtils.ensureRunningOnSameThread(arg0_m0f277b9a0de1d3d3, this, this.minecraft);
      Entity local2_1_m0f277b9a0de1d3d3 = arg0_m0f277b9a0de1d3d3.getEntity(this.level);
      if (local2_1_m0f277b9a0de1d3d3 != null) {
         if (local2_1_m0f277b9a0de1d3d3.isControlledByLocalInstance()) {
            VecDeltaCodec local3_2_m0f277b9a0de1d3d3 = local2_1_m0f277b9a0de1d3d3.getPositionCodec();
            Vec3 local4_3_m0f277b9a0de1d3d3 = local3_2_m0f277b9a0de1d3d3.decode(
               arg0_m0f277b9a0de1d3d3.getXa(), arg0_m0f277b9a0de1d3d3.getYa(), arg0_m0f277b9a0de1d3d3.getZa()
            );
            local3_2_m0f277b9a0de1d3d3.setBase(local4_3_m0f277b9a0de1d3d3);
         } else {
            if (arg0_m0f277b9a0de1d3d3.hasPosition()) {
               VecDeltaCodec local3_6_m0f277b9a0de1d3d3 = local2_1_m0f277b9a0de1d3d3.getPositionCodec();
               Vec3 local4_7_m0f277b9a0de1d3d3 = local3_6_m0f277b9a0de1d3d3.decode(
                  arg0_m0f277b9a0de1d3d3.getXa(), arg0_m0f277b9a0de1d3d3.getYa(), arg0_m0f277b9a0de1d3d3.getZa()
               );
               local3_6_m0f277b9a0de1d3d3.setBase(local4_7_m0f277b9a0de1d3d3);
               float local5_10_m0f277b9a0de1d3d3 = arg0_m0f277b9a0de1d3d3.hasRotation()
                  ? arg0_m0f277b9a0de1d3d3.getyRot()
                  : local2_1_m0f277b9a0de1d3d3.lerpTargetYRot();
               float local6_13_m0f277b9a0de1d3d3 = arg0_m0f277b9a0de1d3d3.hasRotation()
                  ? arg0_m0f277b9a0de1d3d3.getxRot()
                  : local2_1_m0f277b9a0de1d3d3.lerpTargetXRot();
               local2_1_m0f277b9a0de1d3d3.lerpTo(
                  local4_7_m0f277b9a0de1d3d3.x(),
                  local4_7_m0f277b9a0de1d3d3.y(),
                  local4_7_m0f277b9a0de1d3d3.z(),
                  local5_10_m0f277b9a0de1d3d3,
                  local6_13_m0f277b9a0de1d3d3,
                  3
               );
            } else if (arg0_m0f277b9a0de1d3d3.hasRotation()) {
               local2_1_m0f277b9a0de1d3d3.lerpTo(
                  local2_1_m0f277b9a0de1d3d3.lerpTargetX(),
                  local2_1_m0f277b9a0de1d3d3.lerpTargetY(),
                  local2_1_m0f277b9a0de1d3d3.lerpTargetZ(),
                  arg0_m0f277b9a0de1d3d3.getyRot(),
                  arg0_m0f277b9a0de1d3d3.getxRot(),
                  3
               );
            }

            local2_1_m0f277b9a0de1d3d3.setOnGround(arg0_m0f277b9a0de1d3d3.isOnGround());
         }
      }
   }

   public void close() {
      this.closed = true;
      this.clearLevel();
      this.telemetryManager.onDisconnect();
   }

   private void readSectionList(
      int arg0_m3cc370a52db51a67,
      int arg1_m3cc370a52db51a67,
      LevelLightEngine arg2_m3cc370a52db51a67,
      LightLayer arg3_m3cc370a52db51a67,
      BitSet arg4_m3cc370a52db51a67,
      BitSet arg5_m3cc370a52db51a67,
      Iterator<byte[]> arg6_m3cc370a52db51a67,
      boolean arg7_m3cc370a52db51a67
   ) {
      for (int local9_1_m3cc370a52db51a67 = 0; local9_1_m3cc370a52db51a67 < arg2_m3cc370a52db51a67.getLightSectionCount(); local9_1_m3cc370a52db51a67++) {
         int local10_2_m3cc370a52db51a67 = arg2_m3cc370a52db51a67.getMinLightSection() + local9_1_m3cc370a52db51a67;
         boolean local11_3_m3cc370a52db51a67 = arg4_m3cc370a52db51a67.get(local9_1_m3cc370a52db51a67);
         boolean local12_4_m3cc370a52db51a67 = arg5_m3cc370a52db51a67.get(local9_1_m3cc370a52db51a67);
         if (local11_3_m3cc370a52db51a67 || local12_4_m3cc370a52db51a67) {
            arg2_m3cc370a52db51a67.queueSectionData(
               arg3_m3cc370a52db51a67,
               SectionPos.of(arg0_m3cc370a52db51a67, local10_2_m3cc370a52db51a67, arg1_m3cc370a52db51a67),
               local11_3_m3cc370a52db51a67 ? new DataLayer((byte[])arg6_m3cc370a52db51a67.next().clone()) : new DataLayer()
            );
            if (arg7_m3cc370a52db51a67) {
               this.level.setSectionDirtyWithNeighbors(arg0_m3cc370a52db51a67, local10_2_m3cc370a52db51a67, arg1_m3cc370a52db51a67);
            }
         }
      }
   }

   @Override
   public void handleBundlePacket(ClientboundBundlePacket arg0_m1ec0e1f439a78059) {
      PacketUtils.ensureRunningOnSameThread(arg0_m1ec0e1f439a78059, this, this.minecraft);

      for (Packet<? super ClientGamePacketListener> local3_2_m1ec0e1f439a78059 : arg0_m1ec0e1f439a78059.subPackets()) {
         local3_2_m1ec0e1f439a78059.handle(this);
      }
   }

   @Override
   public void handleUpdateAdvancementsPacket(ClientboundUpdateAdvancementsPacket arg0_m582b5fd829e7caf9) {
      PacketUtils.ensureRunningOnSameThread(arg0_m582b5fd829e7caf9, this, this.minecraft);
      this.advancements.update(arg0_m582b5fd829e7caf9);
   }

   public RecipeAccess recipes() {
      return this.recipes;
   }

   @Override
   public void handleBlockEvent(ClientboundBlockEventPacket arg0_m0737c55a8fa0abcf) {
      PacketUtils.ensureRunningOnSameThread(arg0_m0737c55a8fa0abcf, this, this.minecraft);
      this.minecraft
         .level
         .blockEvent(arg0_m0737c55a8fa0abcf.getPos(), arg0_m0737c55a8fa0abcf.getBlock(), arg0_m0737c55a8fa0abcf.getB0(), arg0_m0737c55a8fa0abcf.getB1());
   }

   @Override
   public void handleTickingState(ClientboundTickingStatePacket arg0_m76119beb197fb081) {
      PacketUtils.ensureRunningOnSameThread(arg0_m76119beb197fb081, this, this.minecraft);
      if (this.minecraft.level != null) {
         TickRateManager local2_1_m76119beb197fb081 = this.minecraft.level.tickRateManager();
         local2_1_m76119beb197fb081.setTickRate(arg0_m76119beb197fb081.tickRate());
         local2_1_m76119beb197fb081.setFrozen(arg0_m76119beb197fb081.isFrozen());
      }
   }

   @Override
   public void handleSetBorderCenter(ClientboundSetBorderCenterPacket arg0_mcca774d78cfbee79) {
      PacketUtils.ensureRunningOnSameThread(arg0_mcca774d78cfbee79, this, this.minecraft);
      this.level.getWorldBorder().setCenter(arg0_mcca774d78cfbee79.getNewCenterX(), arg0_mcca774d78cfbee79.getNewCenterZ());
   }

   @Override
   public void handleSetExperience(ClientboundSetExperiencePacket arg0_m4729af13c791ecee) {
      PacketUtils.ensureRunningOnSameThread(arg0_m4729af13c791ecee, this, this.minecraft);
      this.minecraft
         .player
         .setExperienceValues(
            arg0_m4729af13c791ecee.getExperienceProgress(), arg0_m4729af13c791ecee.getTotalExperience(), arg0_m4729af13c791ecee.getExperienceLevel()
         );
   }

   @Override
   public void handleSetCursorItem(ClientboundSetCursorItemPacket arg0_m9ca1d4cd65b86272) {
      PacketUtils.ensureRunningOnSameThread(arg0_m9ca1d4cd65b86272, this, this.minecraft);
      this.minecraft.getTutorial().onGetItem(arg0_m9ca1d4cd65b86272.contents());
      if (!(this.minecraft.screen instanceof CreativeModeInventoryScreen)) {
         this.minecraft.player.containerMenu.setCarried(arg0_m9ca1d4cd65b86272.contents());
      }
   }

   public void putPlayerInfo(PlayerInfo arg0_mf6113781d1c50f17) {
      this.playerInfoMap.put(arg0_mf6113781d1c50f17.getProfile().getId(), arg0_mf6113781d1c50f17);
   }

   public void clearLevel() {
      this.level = null;
      this.levelLoadStatusManager = null;
   }

   public boolean isFeatureEnabled(FeatureFlagSet arg0_me90208e29229472d) {
      return arg0_me90208e29229472d.isSubsetOf(this.enabledFeatures());
   }

   private ParseResults<SharedSuggestionProvider> parseCommand(String arg0_m9ad5b096b6022996) {
      return this.commands.parse(arg0_m9ad5b096b6022996, this.suggestionsProvider);
   }

   public boolean sendUnsignedCommand(String arg0_mb87e608d77c0cb7b) {
      if (!SignableCommand.hasSignableArguments(this.parseCommand(arg0_mb87e608d77c0cb7b))) {
         this.send(new ServerboundChatCommandPacket(arg0_mb87e608d77c0cb7b));
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void handleUpdateAttributes(ClientboundUpdateAttributesPacket arg0_m8cde6bfac0db8427) {
      PacketUtils.ensureRunningOnSameThread(arg0_m8cde6bfac0db8427, this, this.minecraft);
      Entity local2_1_m8cde6bfac0db8427 = this.level.getEntity(arg0_m8cde6bfac0db8427.getEntityId());
      if (local2_1_m8cde6bfac0db8427 != null) {
         if (!(local2_1_m8cde6bfac0db8427 instanceof LivingEntity)) {
            throw new IllegalStateException("Server tried to update attributes of a non-living entity (actually: " + local2_1_m8cde6bfac0db8427 + ")");
         }

         AttributeMap local3_3_m8cde6bfac0db8427 = ((LivingEntity)local2_1_m8cde6bfac0db8427).getAttributes();

         for (ClientboundUpdateAttributesPacket.AttributeSnapshot local5_5_m8cde6bfac0db8427 : arg0_m8cde6bfac0db8427.getValues()) {
            AttributeInstance local6_6_m8cde6bfac0db8427 = local3_3_m8cde6bfac0db8427.getInstance(local5_5_m8cde6bfac0db8427.attribute());
            if (local6_6_m8cde6bfac0db8427 == null) {
               LOGGER.warn("Entity {} does not have attribute {}", local2_1_m8cde6bfac0db8427, local5_5_m8cde6bfac0db8427.attribute().getRegisteredName());
            } else {
               local6_6_m8cde6bfac0db8427.setBaseValue(local5_5_m8cde6bfac0db8427.base());
               local6_6_m8cde6bfac0db8427.removeModifiers();

               for (AttributeModifier local8_9_m8cde6bfac0db8427 : local5_5_m8cde6bfac0db8427.modifiers()) {
                  local6_6_m8cde6bfac0db8427.addTransientModifier(local8_9_m8cde6bfac0db8427);
               }
            }
         }
      }
   }

   public void markMessageAsProcessed(PlayerChatMessage arg0_m01f3014345f132cb, boolean arg1_m01f3014345f132cb) {
      MessageSignature local3_1_m01f3014345f132cb = arg0_m01f3014345f132cb.signature();
      if (local3_1_m01f3014345f132cb != null
         && this.lastSeenMessages.addPending(local3_1_m01f3014345f132cb, arg1_m01f3014345f132cb)
         && this.lastSeenMessages.offset() > 64) {
         this.sendChatAcknowledgement();
      }
   }

   @Override
   public void handleProjectilePowerPacket(ClientboundProjectilePowerPacket arg0_m8468bcbcefa47149) {
      PacketUtils.ensureRunningOnSameThread(arg0_m8468bcbcefa47149, this, this.minecraft);
      if (this.level.getEntity(arg0_m8468bcbcefa47149.getId()) instanceof AbstractHurtingProjectile local2_1_m8468bcbcefa47149) {
         local2_1_m8468bcbcefa47149.accelerationPower = arg0_m8468bcbcefa47149.getAccelerationPower();
      }
   }

   @Override
   public void handleAnimate(ClientboundAnimatePacket arg0_m2821c51be1913fd7) {
      PacketUtils.ensureRunningOnSameThread(arg0_m2821c51be1913fd7, this, this.minecraft);
      Entity local2_1_m2821c51be1913fd7 = this.level.getEntity(arg0_m2821c51be1913fd7.getId());
      if (local2_1_m2821c51be1913fd7 != null) {
         if (arg0_m2821c51be1913fd7.getAction() == 0) {
            LivingEntity local3_2_m2821c51be1913fd7 = (LivingEntity)local2_1_m2821c51be1913fd7;
            local3_2_m2821c51be1913fd7.swing(InteractionHand.MAIN_HAND);
         } else if (arg0_m2821c51be1913fd7.getAction() == 3) {
            LivingEntity local3_5_m2821c51be1913fd7 = (LivingEntity)local2_1_m2821c51be1913fd7;
            local3_5_m2821c51be1913fd7.swing(InteractionHand.OFF_HAND);
         } else if (arg0_m2821c51be1913fd7.getAction() == 2) {
            Player local3_8_m2821c51be1913fd7 = (Player)local2_1_m2821c51be1913fd7;
            local3_8_m2821c51be1913fd7.stopSleepInBed(false, false);
         } else if (arg0_m2821c51be1913fd7.getAction() == 4) {
            if (!BotSessionManager.getInstance().isContextSwapped()) {
               this.minecraft.particleEngine.createTrackingEmitter(local2_1_m2821c51be1913fd7, ParticleTypes.CRIT);
            }

            sg.HitParticleBursts.spawnForEntity(local2_1_m2821c51be1913fd7, this.level.getGameTime());
            if (sg.BlockHitWaveState.isRecentAttack(local2_1_m2821c51be1913fd7, this.level.getGameTime())) {
               sg.BlockHitWaveState.spawnAtEntity(local2_1_m2821c51be1913fd7, this.level.getGameTime());
            }
         } else if (arg0_m2821c51be1913fd7.getAction() == 5 && !BotSessionManager.getInstance().isContextSwapped()) {
            this.minecraft.particleEngine.createTrackingEmitter(local2_1_m2821c51be1913fd7, ParticleTypes.ENCHANTED_HIT);
         }
      }
   }

   public Collection<PlayerInfo> getListedOnlinePlayers() {
      return this.listedPlayers;
   }

   private boolean enforcesSecureChat() {
      return this.minecraft.canValidateProfileKeys() && this.serverEnforcesSecureChat;
   }

   @Override
   public void handleSetSimulationDistance(ClientboundSetSimulationDistancePacket arg0_m2dccbba6c7475f91) {
      PacketUtils.ensureRunningOnSameThread(arg0_m2dccbba6c7475f91, this, this.minecraft);
      this.serverSimulationDistance = arg0_m2dccbba6c7475f91.simulationDistance();
      this.level.setServerSimulationDistance(this.serverSimulationDistance);
   }

   @Override
   public void handleChunksBiomes(ClientboundChunksBiomesPacket arg0_mee98abe8c8a7a790) {
      PacketUtils.ensureRunningOnSameThread(arg0_mee98abe8c8a7a790, this, this.minecraft);

      for (ClientboundChunksBiomesPacket.ChunkBiomeData local3_2_mee98abe8c8a7a790 : arg0_mee98abe8c8a7a790.chunkBiomeData()) {
         this.level
            .getChunkSource()
            .replaceBiomes(local3_2_mee98abe8c8a7a790.pos().x, local3_2_mee98abe8c8a7a790.pos().z, local3_2_mee98abe8c8a7a790.getReadBuffer());
      }

      for (ClientboundChunksBiomesPacket.ChunkBiomeData local3_6_mee98abe8c8a7a790 : arg0_mee98abe8c8a7a790.chunkBiomeData()) {
         this.level.onChunkLoaded(new ChunkPos(local3_6_mee98abe8c8a7a790.pos().x, local3_6_mee98abe8c8a7a790.pos().z));
      }

      for (ClientboundChunksBiomesPacket.ChunkBiomeData local3_10_mee98abe8c8a7a790 : arg0_mee98abe8c8a7a790.chunkBiomeData()) {
         for (int local4_11_mee98abe8c8a7a790 = -1; local4_11_mee98abe8c8a7a790 <= 1; local4_11_mee98abe8c8a7a790++) {
            for (int local5_12_mee98abe8c8a7a790 = -1; local5_12_mee98abe8c8a7a790 <= 1; local5_12_mee98abe8c8a7a790++) {
               for (int local6_13_mee98abe8c8a7a790 = this.level.getMinSectionY();
                  local6_13_mee98abe8c8a7a790 <= this.level.getMaxSectionY();
                  local6_13_mee98abe8c8a7a790++
               ) {
                  this.minecraft
                     .levelRenderer
                     .setSectionDirty(
                        local3_10_mee98abe8c8a7a790.pos().x + local4_11_mee98abe8c8a7a790,
                        local6_13_mee98abe8c8a7a790,
                        local3_10_mee98abe8c8a7a790.pos().z + local5_12_mee98abe8c8a7a790
                     );
               }
            }
         }
      }
   }
}
