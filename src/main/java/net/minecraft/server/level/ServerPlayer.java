package net.minecraft.server.level;

import com.google.common.net.InetAddresses;
import com.mojang.authlib.GameProfile;
import com.mojang.datafixers.util.Either;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import java.net.InetSocketAddress;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.Util;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.SectionPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.OutgoingChatMessage;
import net.minecraft.network.chat.RemoteChatSession;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAnimatePacket;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundChangeDifficultyPacket;
import net.minecraft.network.protocol.game.ClientboundContainerClosePacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetDataPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.network.protocol.game.ClientboundHorseScreenOpenPacket;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundMerchantOffersPacket;
import net.minecraft.network.protocol.game.ClientboundOpenBookPacket;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import net.minecraft.network.protocol.game.ClientboundOpenSignEditorPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerAbilitiesPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerCombatEndPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerCombatEnterPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerCombatKillPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerLookAtPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerRotationPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveMobEffectPacket;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import net.minecraft.network.protocol.game.ClientboundServerDataPacket;
import net.minecraft.network.protocol.game.ClientboundSetCameraPacket;
import net.minecraft.network.protocol.game.ClientboundSetCursorItemPacket;
import net.minecraft.network.protocol.game.ClientboundSetExperiencePacket;
import net.minecraft.network.protocol.game.ClientboundSetHealthPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket;
import net.minecraft.network.protocol.game.CommonPlayerSpawnInfo;
import net.minecraft.network.protocol.status.ServerStatus;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.network.TextFilter;
import net.minecraft.server.players.PlayerList;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.ServerRecipeBook;
import net.minecraft.stats.ServerStatsCounter;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Unit;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.Container;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Strider;
import net.minecraft.world.entity.monster.warden.WardenSpawnTracker;
import net.minecraft.world.entity.player.ChatVisiblity;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.entity.vehicle.AbstractBoat;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.inventory.ContainerSynchronizer;
import net.minecraft.world.inventory.HorseInventoryMenu;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.ServerItemCooldowns;
import net.minecraft.world.item.WrittenBookItem;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.CommandBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.ScoreAccess;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Team;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import org.slf4j.Logger;

public class ServerPlayer extends Player {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int NEUTRAL_MOB_DEATH_NOTIFICATION_RADII_XZ = 32;
   private static final int NEUTRAL_MOB_DEATH_NOTIFICATION_RADII_Y = 10;
   private static final int FLY_STAT_RECORDING_SPEED = 25;
   public static final double BLOCK_INTERACTION_DISTANCE_VERIFICATION_BUFFER = 1.0;
   public static final double ENTITY_INTERACTION_DISTANCE_VERIFICATION_BUFFER = 3.0;
   public static final int ENDER_PEARL_TICKET_RADIUS = 2;
   public static final String ENDER_PEARLS_TAG = "ender_pearls";
   public static final String ENDER_PEARL_DIMENSION_TAG = "ender_pearl_dimension";
   private static final AttributeModifier CREATIVE_BLOCK_INTERACTION_RANGE_MODIFIER = new AttributeModifier(
      ResourceLocation.withDefaultNamespace("creative_mode_block_range"), 0.5, AttributeModifier.Operation.ADD_VALUE
   );
   private static final AttributeModifier CREATIVE_ENTITY_INTERACTION_RANGE_MODIFIER = new AttributeModifier(
      ResourceLocation.withDefaultNamespace("creative_mode_entity_range"), 2.0, AttributeModifier.Operation.ADD_VALUE
   );
   public ServerGamePacketListenerImpl connection;
   public final MinecraftServer server;
   public final ServerPlayerGameMode gameMode;
   private final PlayerAdvancements advancements;
   private final ServerStatsCounter stats;
   private float lastRecordedHealthAndAbsorption = Float.MIN_VALUE;
   private int lastRecordedFoodLevel = Integer.MIN_VALUE;
   private int lastRecordedAirLevel = Integer.MIN_VALUE;
   private int lastRecordedArmor = Integer.MIN_VALUE;
   private int lastRecordedLevel = Integer.MIN_VALUE;
   private int lastRecordedExperience = Integer.MIN_VALUE;
   private float lastSentHealth = -1.0E8F;
   private int lastSentFood = -99999999;
   private boolean lastFoodSaturationZero = true;
   private int lastSentExp = -99999999;
   private ChatVisiblity chatVisibility = ChatVisiblity.FULL;
   private ParticleStatus particleStatus = ParticleStatus.ALL;
   private boolean canChatColor = true;
   private long lastActionTime = Util.getMillis();
   @Nullable
   private Entity camera;
   private boolean isChangingDimension;
   public boolean seenCredits;
   private final ServerRecipeBook recipeBook;
   @Nullable
   private Vec3 levitationStartPos;
   private int levitationStartTime;
   private boolean disconnected;
   private int requestedViewDistance = 2;
   private String language = "en_us";
   @Nullable
   private Vec3 startingToFallPosition;
   @Nullable
   private Vec3 enteredNetherPosition;
   @Nullable
   private Vec3 enteredLavaOnVehiclePosition;
   private SectionPos lastSectionPos = SectionPos.of(0, 0, 0);
   private ChunkTrackingView chunkTrackingView = ChunkTrackingView.EMPTY;
   private ResourceKey<Level> respawnDimension = Level.OVERWORLD;
   @Nullable
   private BlockPos respawnPosition;
   private boolean respawnForced;
   private float respawnAngle;
   private final TextFilter textFilter;
   private boolean textFilteringEnabled;
   private boolean allowsListing;
   private boolean spawnExtraParticlesOnFall;
   private WardenSpawnTracker wardenSpawnTracker = new WardenSpawnTracker(0, 0, 0);
   @Nullable
   private BlockPos raidOmenPosition;
   private Vec3 lastKnownClientMovement = Vec3.ZERO;
   private Input lastClientInput = Input.EMPTY;
   private final Set<ThrownEnderpearl> enderPearls = new HashSet<>();
   private final ContainerSynchronizer containerSynchronizer = new ContainerSynchronizer() {
      @Override
      public void sendCarriedChange(AbstractContainerMenu arg0_mf79f921aa507f074, ItemStack arg1_mf79f921aa507f074) {
         ServerPlayer.this.connection.send(new ClientboundSetCursorItemPacket(arg1_mf79f921aa507f074.copy()));
      }

      @Override
      public void sendInitialData(
         AbstractContainerMenu arg0_m2eff249816822d72,
         NonNullList<ItemStack> arg1_m2eff249816822d72,
         ItemStack arg2_m2eff249816822d72,
         int[] arg3_m2eff249816822d72
      ) {
         ServerPlayer.this.connection
            .send(
               new ClientboundContainerSetContentPacket(
                  arg0_m2eff249816822d72.containerId, arg0_m2eff249816822d72.incrementStateId(), arg1_m2eff249816822d72, arg2_m2eff249816822d72
               )
            );

         for (int local5_1_m2eff249816822d72 = 0; local5_1_m2eff249816822d72 < arg3_m2eff249816822d72.length; local5_1_m2eff249816822d72++) {
            this.broadcastDataValue(arg0_m2eff249816822d72, local5_1_m2eff249816822d72, arg3_m2eff249816822d72[local5_1_m2eff249816822d72]);
         }
      }

      @Override
      public void sendSlotChange(AbstractContainerMenu arg0_maf5735168bb5292b, int arg1_maf5735168bb5292b, ItemStack arg2_maf5735168bb5292b) {
         ServerPlayer.this.connection
            .send(
               new ClientboundContainerSetSlotPacket(
                  arg0_maf5735168bb5292b.containerId, arg0_maf5735168bb5292b.incrementStateId(), arg1_maf5735168bb5292b, arg2_maf5735168bb5292b
               )
            );
      }

      @Override
      public void sendDataChange(AbstractContainerMenu arg0_mc220d158caa3d895, int arg1_mc220d158caa3d895, int arg2_mc220d158caa3d895) {
         this.broadcastDataValue(arg0_mc220d158caa3d895, arg1_mc220d158caa3d895, arg2_mc220d158caa3d895);
      }

      private void broadcastDataValue(AbstractContainerMenu arg0_mc5fbdb6cb854c1b0, int arg1_mc5fbdb6cb854c1b0, int arg2_mc5fbdb6cb854c1b0) {
         ServerPlayer.this.connection
            .send(new ClientboundContainerSetDataPacket(arg0_mc5fbdb6cb854c1b0.containerId, arg1_mc5fbdb6cb854c1b0, arg2_mc5fbdb6cb854c1b0));
      }
   };
   private final ContainerListener containerListener = new ContainerListener() {
      @Override
      public void dataChanged(AbstractContainerMenu arg0_m8471d7f3dc7e33c1, int arg1_m8471d7f3dc7e33c1, int arg2_m8471d7f3dc7e33c1) {
      }

      @Override
      public void slotChanged(AbstractContainerMenu arg0_medf3adc4d3b15c7e, int arg1_medf3adc4d3b15c7e, ItemStack arg2_medf3adc4d3b15c7e) {
         Slot local4_1_medf3adc4d3b15c7e = arg0_medf3adc4d3b15c7e.getSlot(arg1_medf3adc4d3b15c7e);
         if (!(local4_1_medf3adc4d3b15c7e instanceof ResultSlot) && local4_1_medf3adc4d3b15c7e.container == ServerPlayer.this.getInventory()) {
            CriteriaTriggers.INVENTORY_CHANGED.trigger(ServerPlayer.this, ServerPlayer.this.getInventory(), arg2_medf3adc4d3b15c7e);
         }
      }
   };
   @Nullable
   private RemoteChatSession chatSession;
   @Nullable
   public final Object object;
   private final CommandSource commandSource = new CommandSource() {
      @Override
      public boolean acceptsFailure() {
         return true;
      }

      @Override
      public boolean acceptsSuccess() {
         return ServerPlayer.this.serverLevel().getGameRules().getBoolean(GameRules.RULE_SENDCOMMANDFEEDBACK);
      }

      @Override
      public boolean shouldInformAdmins() {
         return true;
      }

      @Override
      public void sendSystemMessage(Component var1) {
         ServerPlayer.this.sendSystemMessage(var1);
      }
   };
   private int containerCounter;
   public boolean wonGame;

   @Override
   public void displayClientMessage(Component arg0_mdbc32ae6e8945284, boolean arg1_mdbc32ae6e8945284) {
      this.sendSystemMessage(arg0_mdbc32ae6e8945284, arg1_mdbc32ae6e8945284);
   }

   @Override
   public void openItemGui(ItemStack arg0_ma2923ee10968a5bb, InteractionHand arg1_ma2923ee10968a5bb) {
      if (arg0_ma2923ee10968a5bb.has(DataComponents.WRITTEN_BOOK_CONTENT)) {
         if (WrittenBookItem.resolveBookComponents(arg0_ma2923ee10968a5bb, this.createCommandSourceStack(), this)) {
            this.containerMenu.broadcastChanges();
         }

         this.connection.send(new ClientboundOpenBookPacket(arg1_ma2923ee10968a5bb));
      }
   }

   @Override
   public boolean isCreative() {
      return this.gameMode.getGameModeForPlayer() == GameType.CREATIVE;
   }

   @Override
   public void startSleeping(BlockPos arg0_m12d246d831d02874) {
      this.resetStat(Stats.CUSTOM.get(Stats.TIME_SINCE_REST));
      super.startSleeping(arg0_m12d246d831d02874);
   }

   @Override
   public void awardStat(Stat<?> arg0_md0755f5b98c3a9a4, int arg1_md0755f5b98c3a9a4) {
      this.stats.increment(this, arg0_md0755f5b98c3a9a4, arg1_md0755f5b98c3a9a4);
      this.getScoreboard().forAllObjectives(arg0_md0755f5b98c3a9a4, this, arg1_m8a46a84316660628 -> arg1_m8a46a84316660628.add(arg1_md0755f5b98c3a9a4));
   }

   public void deregisterEnderPearl(ThrownEnderpearl arg0_m50f06f96aed61f36) {
      this.enderPearls.remove(arg0_m50f06f96aed61f36);
   }

   @Override
   public Vec3 getKnownMovement() {
      Entity local1_1_mc7417e2fe630e59a = this.getVehicle();
      return local1_1_mc7417e2fe630e59a != null && local1_1_mc7417e2fe630e59a.getControllingPassenger() != this
         ? local1_1_mc7417e2fe630e59a.getKnownMovement()
         : this.lastKnownClientMovement;
   }

   @Override
   public void resetStat(Stat<?> arg0_m97fb5a6790e5026b) {
      this.stats.setValue(this, arg0_m97fb5a6790e5026b, 0);
      this.getScoreboard().forAllObjectives(arg0_m97fb5a6790e5026b, this, ScoreAccess::reset);
   }

   @Override
   public void stopRiding() {
      Entity local1_1_m6441fae8f9df30c1 = this.getVehicle();
      super.stopRiding();
      if (local1_1_m6441fae8f9df30c1 instanceof LivingEntity local2_2_m6441fae8f9df30c1) {
         for (MobEffectInstance local4_4_m6441fae8f9df30c1 : local2_2_m6441fae8f9df30c1.getActiveEffects()) {
            this.connection.send(new ClientboundRemoveMobEffectPacket(local1_1_m6441fae8f9df30c1.getId(), local4_4_m6441fae8f9df30c1.getEffect()));
         }
      }
   }

   @Override
   public void giveExperiencePoints(int arg0_mab1868c63b6cf559) {
      super.giveExperiencePoints(arg0_mab1868c63b6cf559);
      this.lastSentExp = -1;
   }

   public static long placeEnderPearlTicket(ServerLevel arg0_mfddc9d1ac5f3e3a5, ChunkPos arg1_mfddc9d1ac5f3e3a5) {
      arg0_mfddc9d1ac5f3e3a5.getChunkSource().addRegionTicket(TicketType.ENDER_PEARL, arg1_mfddc9d1ac5f3e3a5, 2, arg1_mfddc9d1ac5f3e3a5);
      return TicketType.ENDER_PEARL.timeout();
   }

   public void setLastSectionPos(SectionPos arg0_mf49f849a4814575d) {
      this.lastSectionPos = arg0_mf49f849a4814575d;
   }

   @Nullable
   public ServerPlayer teleport(TeleportTransition arg0_m8184eb1ed88e9cce) {
      if (this.isRemoved()) {
         return null;
      }

      if (arg0_m8184eb1ed88e9cce.missingRespawnBlock()) {
         this.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.NO_RESPAWN_BLOCK_AVAILABLE, 0.0F));
      }

      ServerLevel local2_3_m8184eb1ed88e9cce = arg0_m8184eb1ed88e9cce.newLevel();
      ServerLevel local3_4_m8184eb1ed88e9cce = this.serverLevel();
      ResourceKey<Level> local4_5_m8184eb1ed88e9cce = local3_4_m8184eb1ed88e9cce.dimension();
      if (!arg0_m8184eb1ed88e9cce.asPassenger()) {
         this.stopRiding();
      }

      if (local2_3_m8184eb1ed88e9cce.dimension() == local4_5_m8184eb1ed88e9cce) {
         this.connection.teleport(PositionMoveRotation.of(arg0_m8184eb1ed88e9cce), arg0_m8184eb1ed88e9cce.relatives());
         this.connection.resetPosition();
         arg0_m8184eb1ed88e9cce.postTeleportTransition().onTransition(this);
         return this;
      }

      this.isChangingDimension = true;
      LevelData local5_8_m8184eb1ed88e9cce = local2_3_m8184eb1ed88e9cce.getLevelData();
      this.connection.send(new ClientboundRespawnPacket(this.createCommonSpawnInfo(local2_3_m8184eb1ed88e9cce), (byte)3));
      this.connection.send(new ClientboundChangeDifficultyPacket(local5_8_m8184eb1ed88e9cce.getDifficulty(), local5_8_m8184eb1ed88e9cce.isDifficultyLocked()));
      PlayerList local6_9_m8184eb1ed88e9cce = this.server.getPlayerList();
      local6_9_m8184eb1ed88e9cce.sendPlayerPermissionLevel(this);
      local3_4_m8184eb1ed88e9cce.removePlayerImmediately(this, Entity.RemovalReason.CHANGED_DIMENSION);
      this.unsetRemoved();
      ProfilerFiller local7_10_m8184eb1ed88e9cce = Profiler.get();
      local7_10_m8184eb1ed88e9cce.push("moving");
      if (local4_5_m8184eb1ed88e9cce == Level.OVERWORLD && local2_3_m8184eb1ed88e9cce.dimension() == Level.NETHER) {
         this.enteredNetherPosition = this.position();
      }

      local7_10_m8184eb1ed88e9cce.pop();
      local7_10_m8184eb1ed88e9cce.push("placing");
      this.setServerLevel(local2_3_m8184eb1ed88e9cce);
      this.connection.teleport(PositionMoveRotation.of(arg0_m8184eb1ed88e9cce), arg0_m8184eb1ed88e9cce.relatives());
      this.connection.resetPosition();
      local2_3_m8184eb1ed88e9cce.addDuringTeleport(this);
      local7_10_m8184eb1ed88e9cce.pop();
      this.triggerDimensionChangeTriggers(local3_4_m8184eb1ed88e9cce);
      this.stopUsingItem();
      this.connection.send(new ClientboundPlayerAbilitiesPacket(this.getAbilities()));
      local6_9_m8184eb1ed88e9cce.sendLevelInfo(this, local2_3_m8184eb1ed88e9cce);
      local6_9_m8184eb1ed88e9cce.sendAllPlayerInfo(this);
      local6_9_m8184eb1ed88e9cce.sendActivePlayerEffects(this);
      arg0_m8184eb1ed88e9cce.postTeleportTransition().onTransition(this);
      this.lastSentExp = -1;
      this.lastSentHealth = -1.0F;
      this.lastSentFood = -1;
      return this;
   }

   @Override
   public void magicCrit(Entity arg0_m075b436044165e31) {
      this.serverLevel().getChunkSource().broadcastAndSend(this, new ClientboundAnimatePacket(arg0_m075b436044165e31, 5));
   }

   @Override
   protected void completeUsingItem() {
      if (!this.useItem.isEmpty() && this.isUsingItem()) {
         this.connection.send(new ClientboundEntityEventPacket(this, (byte)9));
         super.completeUsingItem();
      }
   }

   @Override
   public int getPermissionLevel() {
      return this.server.getProfilePermissions(this.getGameProfile());
   }

   @Override
   public void triggerRecipeCrafted(RecipeHolder<?> arg0_m6932f32d6f9a2478, List<ItemStack> arg1_m6932f32d6f9a2478) {
      CriteriaTriggers.RECIPE_CRAFTED.trigger(this, arg0_m6932f32d6f9a2478.id(), arg1_m6932f32d6f9a2478);
   }

   public void loadAndSpawnEnderpearls(Optional<CompoundTag> arg0_m6a152db097e98f6a) {
      if (arg0_m6a152db097e98f6a.isPresent()
         && arg0_m6a152db097e98f6a.get().contains("ender_pearls", 9)
         && arg0_m6a152db097e98f6a.get().get("ender_pearls") instanceof ListTag local2_1_m6a152db097e98f6a) {
         local2_1_m6a152db097e98f6a.forEach(
            arg0_mb763d12890c2cfe7 -> {
               if (arg0_mb763d12890c2cfe7 instanceof CompoundTag local2_1_mb763d12890c2cfe7 && local2_1_mb763d12890c2cfe7.contains("ender_pearl_dimension")) {
                  Optional<ResourceKey<Level>> local3_2_mb763d12890c2cfe7 = Level.RESOURCE_KEY_CODEC
                     .parse(NbtOps.INSTANCE, local2_1_mb763d12890c2cfe7.get("ender_pearl_dimension"))
                     .resultOrPartial(LOGGER::error);
                  if (local3_2_mb763d12890c2cfe7.isEmpty()) {
                     LOGGER.warn("No dimension defined for ender pearl, skipping");
                     return;
                  }

                  ServerLevel local4_4_mb763d12890c2cfe7 = this.level().getServer().getLevel(local3_2_mb763d12890c2cfe7.get());
                  if (local4_4_mb763d12890c2cfe7 != null) {
                     Entity local5_5_mb763d12890c2cfe7 = EntityType.loadEntityRecursive(
                        local2_1_mb763d12890c2cfe7,
                        local4_4_mb763d12890c2cfe7,
                        EntitySpawnReason.LOAD,
                        arg1_m5901873d4082d5fb -> !local4_4_mb763d12890c2cfe7.addWithUUID(arg1_m5901873d4082d5fb) ? null : arg1_m5901873d4082d5fb
                     );
                     if (local5_5_mb763d12890c2cfe7 != null) {
                        placeEnderPearlTicket(local4_4_mb763d12890c2cfe7, local5_5_mb763d12890c2cfe7.chunkPosition());
                     } else {
                        LOGGER.warn("Failed to spawn player ender pearl in level ({}), skipping", local3_2_mb763d12890c2cfe7.get());
                     }
                  } else {
                     LOGGER.warn("Trying to load ender pearl without level ({}) being loaded, skipping", local3_2_mb763d12890c2cfe7.get());
                  }
               }
            }
         );
      }
   }

   @Override
   public void dismountTo(double arg0_m5bb3aafb84d2a795, double arg1_m5bb3aafb84d2a795, double arg2_m5bb3aafb84d2a795) {
      this.removeVehicle();
      this.setPos(arg0_m5bb3aafb84d2a795, arg1_m5bb3aafb84d2a795, arg2_m5bb3aafb84d2a795);
   }

   @Override
   protected float getEnchantedDamage(Entity arg0_m25ed24e4f2912f84, float arg1_m25ed24e4f2912f84, DamageSource arg2_m25ed24e4f2912f84) {
      return EnchantmentHelper.modifyDamage(this.serverLevel(), this.getWeaponItem(), arg0_m25ed24e4f2912f84, arg2_m25ed24e4f2912f84, arg1_m25ed24e4f2912f84);
   }

   public void registerEnderPearl(ThrownEnderpearl arg0_m81ea0d2eabf89f1a) {
      this.enderPearls.add(arg0_m81ea0d2eabf89f1a);
   }

   public CommandSource commandSource() {
      return this.commandSource;
   }

   public void sendChatMessage(OutgoingChatMessage arg0_medcc953e29f9a1f5, boolean arg1_medcc953e29f9a1f5, ChatType.Bound arg2_medcc953e29f9a1f5) {
      if (this.acceptsChatMessages()) {
         arg0_medcc953e29f9a1f5.sendToPlayer(this, arg1_medcc953e29f9a1f5, arg2_medcc953e29f9a1f5);
      }
   }

   public ServerStatsCounter getStats() {
      return this.stats;
   }

   public void restoreFrom(ServerPlayer arg0_m39faad7c5344e9bb, boolean arg1_m39faad7c5344e9bb) {
      this.wardenSpawnTracker = arg0_m39faad7c5344e9bb.wardenSpawnTracker;
      this.chatSession = arg0_m39faad7c5344e9bb.chatSession;
      this.gameMode
         .setGameModeForPlayer(arg0_m39faad7c5344e9bb.gameMode.getGameModeForPlayer(), arg0_m39faad7c5344e9bb.gameMode.getPreviousGameModeForPlayer());
      this.onUpdateAbilities();
      if (arg1_m39faad7c5344e9bb) {
         this.getAttributes().assignBaseValues(arg0_m39faad7c5344e9bb.getAttributes());
         this.getAttributes().assignPermanentModifiers(arg0_m39faad7c5344e9bb.getAttributes());
         this.setHealth(arg0_m39faad7c5344e9bb.getHealth());
         this.foodData = arg0_m39faad7c5344e9bb.foodData;

         for (MobEffectInstance local4_2_m39faad7c5344e9bb : arg0_m39faad7c5344e9bb.getActiveEffects()) {
            this.addEffect(new MobEffectInstance(local4_2_m39faad7c5344e9bb));
         }

         this.getInventory().replaceWith(arg0_m39faad7c5344e9bb.getInventory());
         this.experienceLevel = arg0_m39faad7c5344e9bb.experienceLevel;
         this.totalExperience = arg0_m39faad7c5344e9bb.totalExperience;
         this.experienceProgress = arg0_m39faad7c5344e9bb.experienceProgress;
         this.setScore(arg0_m39faad7c5344e9bb.getScore());
         this.portalProcess = arg0_m39faad7c5344e9bb.portalProcess;
      } else {
         this.getAttributes().assignBaseValues(arg0_m39faad7c5344e9bb.getAttributes());
         this.setHealth(this.getMaxHealth());
         if (this.serverLevel().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY) || arg0_m39faad7c5344e9bb.isSpectator()) {
            this.getInventory().replaceWith(arg0_m39faad7c5344e9bb.getInventory());
            this.experienceLevel = arg0_m39faad7c5344e9bb.experienceLevel;
            this.totalExperience = arg0_m39faad7c5344e9bb.totalExperience;
            this.experienceProgress = arg0_m39faad7c5344e9bb.experienceProgress;
            this.setScore(arg0_m39faad7c5344e9bb.getScore());
         }
      }

      this.enchantmentSeed = arg0_m39faad7c5344e9bb.enchantmentSeed;
      this.enderChestInventory = arg0_m39faad7c5344e9bb.enderChestInventory;
      this.getEntityData().set(DATA_PLAYER_MODE_CUSTOMISATION, arg0_m39faad7c5344e9bb.getEntityData().get(DATA_PLAYER_MODE_CUSTOMISATION));
      this.lastSentExp = -1;
      this.lastSentHealth = -1.0F;
      this.lastSentFood = -1;
      this.recipeBook.copyOverData(arg0_m39faad7c5344e9bb.recipeBook);
      this.seenCredits = arg0_m39faad7c5344e9bb.seenCredits;
      this.enteredNetherPosition = arg0_m39faad7c5344e9bb.enteredNetherPosition;
      this.chunkTrackingView = arg0_m39faad7c5344e9bb.chunkTrackingView;
      this.setShoulderEntityLeft(arg0_m39faad7c5344e9bb.getShoulderEntityLeft());
      this.setShoulderEntityRight(arg0_m39faad7c5344e9bb.getShoulderEntityRight());
      this.setLastDeathLocation(arg0_m39faad7c5344e9bb.getLastDeathLocation());
   }

   @Override
   public void awardRecipesByKey(List<ResourceKey<Recipe<?>>> arg0_m9555ba2557cc1bd6) {
      List<RecipeHolder<?>> local2_1_m9555ba2557cc1bd6 = arg0_m9555ba2557cc1bd6.stream()
         .flatMap(arg0_m8818edb0214f3a24 -> this.server.getRecipeManager().byKey((ResourceKey<Recipe<?>>)arg0_m8818edb0214f3a24).stream())
         .collect(Collectors.toList());
      this.awardRecipes(local2_1_m9555ba2557cc1bd6);
   }

   public PlayerAdvancements getAdvancements() {
      return this.advancements;
   }

   public void setServerLevel(ServerLevel arg0_m660caaf634a04f80) {
      this.setLevel(arg0_m660caaf634a04f80);
      this.gameMode.setLevel(arg0_m660caaf634a04f80);
   }

   @Override
   public boolean teleportTo(
      ServerLevel arg0_m1fc26e525eb62caf,
      double arg1_m1fc26e525eb62caf,
      double arg2_m1fc26e525eb62caf,
      double arg3_m1fc26e525eb62caf,
      Set<Relative> arg4_m1fc26e525eb62caf,
      float arg5_m1fc26e525eb62caf,
      float arg6_m1fc26e525eb62caf,
      boolean arg7_m1fc26e525eb62caf
   ) {
      if (this.isSleeping()) {
         this.stopSleepInBed(true, true);
      }

      if (arg7_m1fc26e525eb62caf) {
         this.setCamera(this);
      }

      boolean local12_3_m1fc26e525eb62caf = super.teleportTo(
         arg0_m1fc26e525eb62caf,
         arg1_m1fc26e525eb62caf,
         arg2_m1fc26e525eb62caf,
         arg3_m1fc26e525eb62caf,
         arg4_m1fc26e525eb62caf,
         arg5_m1fc26e525eb62caf,
         arg6_m1fc26e525eb62caf,
         arg7_m1fc26e525eb62caf
      );
      if (local12_3_m1fc26e525eb62caf) {
         this.setYHeadRot(arg4_m1fc26e525eb62caf.contains(Relative.Y_ROT) ? this.getYHeadRot() + arg5_m1fc26e525eb62caf : arg5_m1fc26e525eb62caf);
      }

      return local12_3_m1fc26e525eb62caf;
   }

   public void setRaidOmenPosition(BlockPos arg0_m503bde434995b5c2) {
      this.raidOmenPosition = arg0_m503bde434995b5c2;
   }

   @Override
   public OptionalInt openMenu(@Nullable MenuProvider arg0_m1d723b09402aad4e) {
      if (arg0_m1d723b09402aad4e == null) {
         return OptionalInt.empty();
      }

      if (this.containerMenu != this.inventoryMenu) {
         this.closeContainer();
      }

      this.nextContainerCounter();
      AbstractContainerMenu local2_3_m1d723b09402aad4e = arg0_m1d723b09402aad4e.createMenu(this.containerCounter, this.getInventory(), this);
      if (local2_3_m1d723b09402aad4e == null) {
         if (this.isSpectator()) {
            this.displayClientMessage(Component.translatable("container.spectatorCantOpen").withStyle(ChatFormatting.RED), true);
         }

         return OptionalInt.empty();
      } else {
         this.connection
            .send(
               new ClientboundOpenScreenPacket(
                  local2_3_m1d723b09402aad4e.containerId, local2_3_m1d723b09402aad4e.getType(), arg0_m1d723b09402aad4e.getDisplayName()
               )
            );
         this.initMenu(local2_3_m1d723b09402aad4e);
         this.containerMenu = local2_3_m1d723b09402aad4e;
         return OptionalInt.of(this.containerCounter);
      }
   }

   @Override
   public void awardKillScore(Entity arg0_m0f193536cb956eca, DamageSource arg1_m0f193536cb956eca) {
      if (arg0_m0f193536cb956eca != this) {
         super.awardKillScore(arg0_m0f193536cb956eca, arg1_m0f193536cb956eca);
         this.getScoreboard().forAllObjectives(ObjectiveCriteria.KILL_COUNT_ALL, this, ScoreAccess::increment);
         if (arg0_m0f193536cb956eca instanceof Player) {
            this.awardStat(Stats.PLAYER_KILLS);
            this.getScoreboard().forAllObjectives(ObjectiveCriteria.KILL_COUNT_PLAYERS, this, ScoreAccess::increment);
         } else {
            this.awardStat(Stats.MOB_KILLS);
         }

         this.handleTeamKill(this, arg0_m0f193536cb956eca, ObjectiveCriteria.TEAM_KILL);
         this.handleTeamKill(arg0_m0f193536cb956eca, this, ObjectiveCriteria.KILLED_BY_TEAM);
         CriteriaTriggers.PLAYER_KILLED_ENTITY.trigger(this, arg0_m0f193536cb956eca, arg1_m0f193536cb956eca);
      }
   }

   public void disconnect() {
      this.disconnected = true;
      this.ejectPassengers();
      if (this.isSleeping()) {
         this.stopSleepInBed(true, false);
      }
   }

   @Override
   public int awardRecipes(Collection<RecipeHolder<?>> arg0_mf6a758b87939d8a9) {
      return this.recipeBook.addRecipes(arg0_mf6a758b87939d8a9, this);
   }

   @Override
   protected void pushEntities() {
      if (this.level().tickRateManager().runsNormally()) {
         super.pushEntities();
      }
   }

   @Override
   public void crit(Entity arg0_m72bfd9367cdb3bb8) {
      this.serverLevel().getChunkSource().broadcastAndSend(this, new ClientboundAnimatePacket(arg0_m72bfd9367cdb3bb8, 4));
   }

   public void hasChangedDimension() {
      this.isChangingDimension = false;
   }

   private void nextContainerCounter() {
      this.containerCounter = this.containerCounter % 100 + 1;
   }

   @Override
   public void onInsideBlock(BlockState arg0_m76c63b320b90c7cc) {
      CriteriaTriggers.ENTER_BLOCK.trigger(this, arg0_m76c63b320b90c7cc);
   }

   @Override
   public void swing(InteractionHand arg0_mfb9fe87798c3868f) {
      super.swing(arg0_mfb9fe87798c3868f);
      this.resetAttackStrengthTicker();
   }

   @Override
   public int resetRecipes(Collection<RecipeHolder<?>> arg0_m07fd44150a9370a2) {
      return this.recipeBook.removeRecipes(arg0_m07fd44150a9370a2, this);
   }

   public Set<ThrownEnderpearl> getEnderPearls() {
      return this.enderPearls;
   }

   @Override
   public void handleExtraItemsCreatedOnUse(ItemStack arg0_m1b025e7bf7d24a47) {
      if (!this.getInventory().add(arg0_m1b025e7bf7d24a47)) {
         this.drop(arg0_m1b025e7bf7d24a47, false);
      }
   }

   @Override
   public Optional<WardenSpawnTracker> getWardenSpawnTracker() {
      return Optional.of(this.wardenSpawnTracker);
   }

   public void setKnownMovement(Vec3 arg0_mc6a244b245f6729f) {
      this.lastKnownClientMovement = arg0_mc6a244b245f6729f;
   }

   @Override
   public void teleportRelative(double arg0_m39c5a23ab4a3c8cc, double arg1_m39c5a23ab4a3c8cc, double arg2_m39c5a23ab4a3c8cc) {
      this.connection
         .teleport(
            new PositionMoveRotation(new Vec3(arg0_m39c5a23ab4a3c8cc, arg1_m39c5a23ab4a3c8cc, arg2_m39c5a23ab4a3c8cc), Vec3.ZERO, 0.0F, 0.0F), Relative.ALL
         );
   }

   public void setExperienceLevels(int arg0_me8670b971e3d469f) {
      this.experienceLevel = arg0_me8670b971e3d469f;
      this.lastSentExp = -1;
   }

   @Nullable
   public BlockPos getRaidOmenPosition() {
      return this.raidOmenPosition;
   }

   @Override
   public boolean broadcastToPlayer(ServerPlayer arg0_m59c4f537160f74f7) {
      if (arg0_m59c4f537160f74f7.isSpectator()) {
         return this.getCamera() == this;
      } else {
         return this.isSpectator() ? false : super.broadcastToPlayer(arg0_m59c4f537160f74f7);
      }
   }

   private void tellNeutralMobsThatIDied() {
      AABB local1_1_mdbbb4ae1a892baae = new AABB(this.blockPosition()).inflate(32.0, 10.0, 32.0);
      this.level()
         .getEntitiesOfClass(Mob.class, local1_1_mdbbb4ae1a892baae, EntitySelector.NO_SPECTATORS)
         .stream()
         .filter(arg0_m2f0dd664d44653b6 -> arg0_m2f0dd664d44653b6 instanceof NeutralMob)
         .forEach(arg0_mdc6d43b863e6d735 -> ((NeutralMob)arg0_mdc6d43b863e6d735).playerDied(this.serverLevel(), this));
   }

   @Override
   public boolean hurtServer(ServerLevel arg0_mdd3b90c3dd07ba8e, DamageSource arg1_mdd3b90c3dd07ba8e, float arg2_mdd3b90c3dd07ba8e) {
      if (this.isInvulnerableTo(arg0_mdd3b90c3dd07ba8e, arg1_mdd3b90c3dd07ba8e)) {
         return false;
      } else {
         Entity local4_2_mdd3b90c3dd07ba8e = arg1_mdd3b90c3dd07ba8e.getEntity();
         if (local4_2_mdd3b90c3dd07ba8e instanceof Player local5_3_mdd3b90c3dd07ba8e && !this.canHarmPlayer(local5_3_mdd3b90c3dd07ba8e)) {
            return false;
         } else {
            return local4_2_mdd3b90c3dd07ba8e instanceof AbstractArrow local5_5_mdd3b90c3dd07ba8e
                  && local5_5_mdd3b90c3dd07ba8e.getOwner() instanceof Player local6_6_mdd3b90c3dd07ba8e
                  && !this.canHarmPlayer(local6_6_mdd3b90c3dd07ba8e)
               ? false
               : super.hurtServer(arg0_mdd3b90c3dd07ba8e, arg1_mdd3b90c3dd07ba8e, arg2_mdd3b90c3dd07ba8e);
         }
      }
   }

   @Override
   public void onItemPickup(ItemEntity arg0_ma9b1341a99fc48f0) {
      super.onItemPickup(arg0_ma9b1341a99fc48f0);
      Entity local2_1_ma9b1341a99fc48f0 = arg0_ma9b1341a99fc48f0.getOwner();
      if (local2_1_ma9b1341a99fc48f0 != null) {
         CriteriaTriggers.THROWN_ITEM_PICKED_UP_BY_PLAYER.trigger(this, arg0_ma9b1341a99fc48f0.getItem(), local2_1_ma9b1341a99fc48f0);
      }
   }

   @Override
   protected void onChangedBlock(ServerLevel arg0_mf3a43e29b0afd736, BlockPos arg1_mf3a43e29b0afd736) {
      if (!this.isSpectator()) {
         super.onChangedBlock(arg0_mf3a43e29b0afd736, arg1_mf3a43e29b0afd736);
      }
   }

   @Override
   public void lookAt(EntityAnchorArgument.Anchor arg0_m8977fbfc251cfb5f, Vec3 arg1_m8977fbfc251cfb5f) {
      super.lookAt(arg0_m8977fbfc251cfb5f, arg1_m8977fbfc251cfb5f);
      this.connection
         .send(new ClientboundPlayerLookAtPacket(arg0_m8977fbfc251cfb5f, arg1_m8977fbfc251cfb5f.x, arg1_m8977fbfc251cfb5f.y, arg1_m8977fbfc251cfb5f.z));
   }

   public boolean canChatInColor() {
      return this.canChatColor;
   }

   @Override
   public void tick() {
      this.tickClientLoadTimeout();
      this.gameMode.tick();
      this.wardenSpawnTracker.tick();
      if (this.invulnerableTime > 0) {
         this.invulnerableTime--;
      }

      this.containerMenu.broadcastChanges();
      if (!this.containerMenu.stillValid(this)) {
         this.closeContainer();
         this.containerMenu = this.inventoryMenu;
      }

      Entity local1_3_mf1998e434f96f605 = this.getCamera();
      if (local1_3_mf1998e434f96f605 != this) {
         if (local1_3_mf1998e434f96f605.isAlive()) {
            this.absMoveTo(
               local1_3_mf1998e434f96f605.getX(),
               local1_3_mf1998e434f96f605.getY(),
               local1_3_mf1998e434f96f605.getZ(),
               local1_3_mf1998e434f96f605.getYRot(),
               local1_3_mf1998e434f96f605.getXRot()
            );
            this.serverLevel().getChunkSource().move(this);
            if (this.wantsToStopRiding()) {
               this.setCamera(this);
            }
         } else {
            this.setCamera(this);
         }
      }

      CriteriaTriggers.TICK.trigger(this);
      if (this.levitationStartPos != null) {
         CriteriaTriggers.LEVITATION.trigger(this, this.levitationStartPos, this.tickCount - this.levitationStartTime);
      }

      this.trackStartFallingPosition();
      this.trackEnteredOrExitedLavaOnVehicle();
      this.updatePlayerAttributes();
      this.advancements.flushDirty(this);
   }

   @Override
   public void doCloseContainer() {
      this.containerMenu.removed(this);
      this.inventoryMenu.transferState(this.containerMenu);
      this.containerMenu = this.inventoryMenu;
   }

   @Override
   public void take(Entity arg0_m9f983abf61aa299f, int arg1_m9f983abf61aa299f) {
      super.take(arg0_m9f983abf61aa299f, arg1_m9f983abf61aa299f);
      this.containerMenu.broadcastChanges();
   }

   private void triggerDimensionChangeTriggers(ServerLevel arg0_maee7dd16ab8aeae7) {
      ResourceKey<Level> local2_1_maee7dd16ab8aeae7 = arg0_maee7dd16ab8aeae7.dimension();
      ResourceKey<Level> local3_2_maee7dd16ab8aeae7 = this.level().dimension();
      CriteriaTriggers.CHANGED_DIMENSION.trigger(this, local2_1_maee7dd16ab8aeae7, local3_2_maee7dd16ab8aeae7);
      if (local2_1_maee7dd16ab8aeae7 == Level.NETHER && local3_2_maee7dd16ab8aeae7 == Level.OVERWORLD && this.enteredNetherPosition != null) {
         CriteriaTriggers.NETHER_TRAVEL.trigger(this, this.enteredNetherPosition);
      }

      if (local3_2_maee7dd16ab8aeae7 != Level.NETHER) {
         this.enteredNetherPosition = null;
      }
   }

   @Override
   public ItemEntity drop(ItemStack arg0_m5f3773f063207314, boolean arg1_m5f3773f063207314, boolean arg2_m5f3773f063207314) {
      ItemEntity local4_1_m5f3773f063207314 = this.createItemStackToDrop(arg0_m5f3773f063207314, arg1_m5f3773f063207314, arg2_m5f3773f063207314);
      if (local4_1_m5f3773f063207314 == null) {
         return null;
      }

      this.level().addFreshEntity(local4_1_m5f3773f063207314);
      ItemStack local5_3_m5f3773f063207314 = local4_1_m5f3773f063207314.getItem();
      if (arg2_m5f3773f063207314) {
         if (!local5_3_m5f3773f063207314.isEmpty()) {
            this.awardStat(Stats.ITEM_DROPPED.get(local5_3_m5f3773f063207314.getItem()), arg0_m5f3773f063207314.getCount());
         }

         this.awardStat(Stats.DROP);
      }

      return local4_1_m5f3773f063207314;
   }

   public SectionPos getLastSectionPos() {
      return this.lastSectionPos;
   }

   @Override
   public void stopSleepInBed(boolean arg0_m1c9c55f684acbdf2, boolean arg1_m1c9c55f684acbdf2) {
      if (this.isSleeping()) {
         this.serverLevel().getChunkSource().broadcastAndSend(this, new ClientboundAnimatePacket(this, 2));
      }

      super.stopSleepInBed(arg0_m1c9c55f684acbdf2, arg1_m1c9c55f684acbdf2);
      if (this.connection != null) {
         this.connection.teleport(this.getX(), this.getY(), this.getZ(), this.getYRot(), this.getXRot());
      }
   }

   public void clearRaidOmenPosition() {
      this.raidOmenPosition = null;
   }

   private boolean bedInRange(BlockPos arg0_m907891c79b26eb8e, Direction arg1_m907891c79b26eb8e) {
      return this.isReachableBedBlock(arg0_m907891c79b26eb8e)
         || this.isReachableBedBlock(arg0_m907891c79b26eb8e.relative(arg1_m907891c79b26eb8e.getOpposite()));
   }

   @Override
   public boolean mayInteract(ServerLevel arg0_m20a440a35494c7c1, BlockPos arg1_m20a440a35494c7c1) {
      return super.mayInteract(arg0_m20a440a35494c7c1, arg1_m20a440a35494c7c1) && arg0_m20a440a35494c7c1.mayInteract(this, arg1_m20a440a35494c7c1);
   }

   public ClientInformation clientInformation() {
      int local1_1_mf40385ce274f97a5 = this.getEntityData().get(DATA_PLAYER_MODE_CUSTOMISATION);
      HumanoidArm local2_2_mf40385ce274f97a5 = HumanoidArm.BY_ID.apply(this.getEntityData().get(DATA_PLAYER_MAIN_HAND));
      return new ClientInformation(
         this.language,
         this.requestedViewDistance,
         this.chatVisibility,
         this.canChatColor,
         local1_1_mf40385ce274f97a5,
         local2_2_mf40385ce274f97a5,
         this.textFilteringEnabled,
         this.allowsListing,
         this.particleStatus
      );
   }

   public void setSpawnExtraParticlesOnFall(boolean arg0_m23219add3c8215fd) {
      this.spawnExtraParticlesOnFall = arg0_m23219add3c8215fd;
   }

   public TextFilter getTextFilter() {
      return this.textFilter;
   }

   public void setLastClientInput(Input arg0_m7728f36a5d773569) {
      this.lastClientInput = arg0_m7728f36a5d773569;
   }

   @Override
   protected ItemCooldowns createItemCooldowns() {
      return new ServerItemCooldowns(this);
   }

   @Override
   public void jumpFromGround() {
      super.jumpFromGround();
      this.awardStat(Stats.JUMP);
      if (this.isSprinting()) {
         this.causeFoodExhaustion(0.2F);
      } else {
         this.causeFoodExhaustion(0.05F);
      }
   }

   @Override
   protected void updateInvisibilityStatus() {
      if (this.isSpectator()) {
         this.removeEffectParticles();
         this.setInvisible(true);
      } else {
         super.updateInvisibilityStatus();
      }
   }

   @Override
   protected void checkFallDamage(
      double arg0_mbd5ed6057d4ec03a, boolean arg1_mbd5ed6057d4ec03a, BlockState arg2_mbd5ed6057d4ec03a, BlockPos arg3_mbd5ed6057d4ec03a
   ) {
      if (this.spawnExtraParticlesOnFall && arg1_mbd5ed6057d4ec03a && this.fallDistance > 0.0F) {
         Vec3 local6_1_mbd5ed6057d4ec03a = arg3_mbd5ed6057d4ec03a.getCenter().add(0.0, 0.5, 0.0);
         int local7_2_mbd5ed6057d4ec03a = (int)Mth.clamp(50.0F * this.fallDistance, 0.0F, 200.0F);
         this.serverLevel()
            .sendParticles(
               new BlockParticleOption(ParticleTypes.BLOCK, arg2_mbd5ed6057d4ec03a),
               local6_1_mbd5ed6057d4ec03a.x,
               local6_1_mbd5ed6057d4ec03a.y,
               local6_1_mbd5ed6057d4ec03a.z,
               local7_2_mbd5ed6057d4ec03a,
               0.3F,
               0.3F,
               0.3F,
               0.15F
            );
         this.spawnExtraParticlesOnFall = false;
      }

      super.checkFallDamage(arg0_mbd5ed6057d4ec03a, arg1_mbd5ed6057d4ec03a, arg2_mbd5ed6057d4ec03a, arg3_mbd5ed6057d4ec03a);
   }

   @Override
   protected void updateUsingItem(ItemStack arg0_m6199a1c13f4ea500) {
      CriteriaTriggers.USING_ITEM.trigger(this, arg0_m6199a1c13f4ea500);
      super.updateUsingItem(arg0_m6199a1c13f4ea500);
   }

   public void sendServerStatus(ServerStatus arg0_mabf2b3ad8e1ff35d) {
      this.connection
         .send(new ClientboundServerDataPacket(arg0_mabf2b3ad8e1ff35d.description(), arg0_mabf2b3ad8e1ff35d.favicon().map(ServerStatus.Favicon::iconBytes)));
   }

   public ServerLevel serverLevel() {
      return (ServerLevel)this.level();
   }

   private boolean bedBlocked(BlockPos arg0_m75452af9fc7fa50a, Direction arg1_m75452af9fc7fa50a) {
      BlockPos local3_1_m75452af9fc7fa50a = arg0_m75452af9fc7fa50a.above();
      return !this.freeAt(local3_1_m75452af9fc7fa50a) || !this.freeAt(local3_1_m75452af9fc7fa50a.relative(arg1_m75452af9fc7fa50a.getOpposite()));
   }

   @Override
   public void moveTo(double arg0_m869518c50be1376c, double arg1_m869518c50be1376c, double arg2_m869518c50be1376c) {
      super.moveTo(arg0_m869518c50be1376c, arg1_m869518c50be1376c, arg2_m869518c50be1376c);
      this.connection.resetPosition();
   }

   public Vec3 getLastClientMoveIntent() {
      float local1_4_m9134ce593538266d = this.lastClientInput.left() == this.lastClientInput.right() ? 0.0F : (this.lastClientInput.left() ? 1.0F : -1.0F);
      float local2_8_m9134ce593538266d = this.lastClientInput.forward() == this.lastClientInput.backward()
         ? 0.0F
         : (this.lastClientInput.forward() ? 1.0F : -1.0F);
      return getInputVector(new Vec3(local1_4_m9134ce593538266d, 0.0, local2_8_m9134ce593538266d), 1.0F, this.getYRot());
   }

   public void showEndCredits() {
      this.unRide();
      this.serverLevel().removePlayerImmediately(this, Entity.RemovalReason.CHANGED_DIMENSION);
      if (!this.wonGame) {
         this.wonGame = true;
         this.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.WIN_GAME, 0.0F));
         this.seenCredits = true;
      }
   }

   @Override
   public void giveExperienceLevels(int arg0_m1cf922f4266af4bf) {
      super.giveExperienceLevels(arg0_m1cf922f4266af4bf);
      this.lastSentExp = -1;
   }

   public void initInventoryMenu() {
      this.initMenu(this.inventoryMenu);
   }

   public TeleportTransition findRespawnPositionAndUseSpawnBlock(
      boolean arg0_m26dac7d2d292e9d7, TeleportTransition.PostTeleportTransition arg1_m26dac7d2d292e9d7
   ) {
      BlockPos local3_1_m26dac7d2d292e9d7 = this.getRespawnPosition();
      float local4_2_m26dac7d2d292e9d7 = this.getRespawnAngle();
      boolean local5_3_m26dac7d2d292e9d7 = this.isRespawnForced();
      ServerLevel local6_4_m26dac7d2d292e9d7 = this.server.getLevel(this.getRespawnDimension());
      if (local6_4_m26dac7d2d292e9d7 != null && local3_1_m26dac7d2d292e9d7 != null) {
         Optional<ServerPlayer.RespawnPosAngle> local7_5_m26dac7d2d292e9d7 = findRespawnAndUseSpawnBlock(
            local6_4_m26dac7d2d292e9d7, local3_1_m26dac7d2d292e9d7, local4_2_m26dac7d2d292e9d7, local5_3_m26dac7d2d292e9d7, arg0_m26dac7d2d292e9d7
         );
         if (local7_5_m26dac7d2d292e9d7.isPresent()) {
            ServerPlayer.RespawnPosAngle local8_6_m26dac7d2d292e9d7 = local7_5_m26dac7d2d292e9d7.get();
            return new TeleportTransition(
               local6_4_m26dac7d2d292e9d7, local8_6_m26dac7d2d292e9d7.position(), Vec3.ZERO, local8_6_m26dac7d2d292e9d7.yaw(), 0.0F, arg1_m26dac7d2d292e9d7
            );
         } else {
            return TeleportTransition.missingRespawnBlock(this.server.overworld(), this, arg1_m26dac7d2d292e9d7);
         }
      } else {
         return new TeleportTransition(this.server.overworld(), this, arg1_m26dac7d2d292e9d7);
      }
   }

   public int getTabListOrder() {
      return 0;
   }

   @Override
   public void indicateDamage(double arg0_mf8549c12825ee9c3, double arg1_mf8549c12825ee9c3) {
      this.hurtDir = (float)(Mth.atan2(arg1_mf8549c12825ee9c3, arg0_mf8549c12825ee9c3) * 180.0 / (float) Math.PI - this.getYRot());
      this.connection.send(new ClientboundHurtAnimationPacket(this));
   }

   @Override
   public boolean canHarmPlayer(Player arg0_mca819467f7f5ab28) {
      return !this.isPvpAllowed() ? false : super.canHarmPlayer(arg0_mca819467f7f5ab28);
   }

   public ResourceKey<Level> getRespawnDimension() {
      return this.respawnDimension;
   }

   private boolean noCollisionNoLiquid(ServerLevel arg0_mb6e4e2b011dcfda3, AABB arg1_mb6e4e2b011dcfda3) {
      return arg0_mb6e4e2b011dcfda3.noCollision(this, arg1_mb6e4e2b011dcfda3, true);
   }

   private void storeGameTypes(CompoundTag arg0_m077a4c7ff08562ca) {
      arg0_m077a4c7ff08562ca.putInt("playerGameType", this.gameMode.getGameModeForPlayer().getId());
      GameType local2_1_m077a4c7ff08562ca = this.gameMode.getPreviousGameModeForPlayer();
      if (local2_1_m077a4c7ff08562ca != null) {
         arg0_m077a4c7ff08562ca.putInt("previousPlayerGameType", local2_1_m077a4c7ff08562ca.getId());
      }
   }

   public boolean isChangingDimension() {
      return this.isChangingDimension;
   }

   public void loadAndSpawnParentVehicle(Optional<CompoundTag> arg0_mf393f8c594fef7ee) {
      if (arg0_mf393f8c594fef7ee.isPresent()
         && arg0_mf393f8c594fef7ee.get().contains("RootVehicle", 10)
         && this.level() instanceof ServerLevel local2_1_mf393f8c594fef7ee) {
         CompoundTag local3_2_mf393f8c594fef7ee = arg0_mf393f8c594fef7ee.get().getCompound("RootVehicle");
         Entity local4_3_mf393f8c594fef7ee = EntityType.loadEntityRecursive(
            local3_2_mf393f8c594fef7ee.getCompound("Entity"),
            local2_1_mf393f8c594fef7ee,
            EntitySpawnReason.LOAD,
            arg1_mc7e947eac3a1cd10 -> !local2_1_mf393f8c594fef7ee.addWithUUID(arg1_mc7e947eac3a1cd10) ? null : arg1_mc7e947eac3a1cd10
         );
         if (local4_3_mf393f8c594fef7ee == null) {
            return;
         }

         UUID local5_5_mf393f8c594fef7ee;
         if (local3_2_mf393f8c594fef7ee.hasUUID("Attach")) {
            local5_5_mf393f8c594fef7ee = local3_2_mf393f8c594fef7ee.getUUID("Attach");
         } else {
            local5_5_mf393f8c594fef7ee = null;
         }

         if (local4_3_mf393f8c594fef7ee.getUUID().equals(local5_5_mf393f8c594fef7ee)) {
            this.startRiding(local4_3_mf393f8c594fef7ee, true);
         } else {
            for (Entity local7_10_mf393f8c594fef7ee : local4_3_mf393f8c594fef7ee.getIndirectPassengers()) {
               if (local7_10_mf393f8c594fef7ee.getUUID().equals(local5_5_mf393f8c594fef7ee)) {
                  this.startRiding(local7_10_mf393f8c594fef7ee, true);
                  break;
               }
            }
         }

         if (!this.isPassenger()) {
            LOGGER.warn("Couldn't reattach entity to player");
            local4_3_mf393f8c594fef7ee.discard();

            for (Entity local7_14_mf393f8c594fef7ee : local4_3_mf393f8c594fef7ee.getIndirectPassengers()) {
               local7_14_mf393f8c594fef7ee.discard();
            }
         }
      }
   }

   private boolean acceptsSystemMessages(boolean arg0_md3315671bfd37ed2) {
      return this.chatVisibility == ChatVisiblity.HIDDEN ? arg0_md3315671bfd37ed2 : true;
   }

   @Override
   public void openHorseInventory(AbstractHorse arg0_m5cb1fc803dc08a0b, Container arg1_m5cb1fc803dc08a0b) {
      if (this.containerMenu != this.inventoryMenu) {
         this.closeContainer();
      }

      this.nextContainerCounter();
      int local3_2_m5cb1fc803dc08a0b = arg0_m5cb1fc803dc08a0b.getInventoryColumns();
      this.connection.send(new ClientboundHorseScreenOpenPacket(this.containerCounter, local3_2_m5cb1fc803dc08a0b, arg0_m5cb1fc803dc08a0b.getId()));
      this.containerMenu = new HorseInventoryMenu(
         this.containerCounter, this.getInventory(), arg1_m5cb1fc803dc08a0b, arg0_m5cb1fc803dc08a0b, local3_2_m5cb1fc803dc08a0b
      );
      this.initMenu(this.containerMenu);
   }

   private GameType calculateGameModeForNewPlayer(@Nullable GameType arg0_ma015a2c1b0b066e7) {
      GameType local2_1_ma015a2c1b0b066e7 = this.server.getForcedGameType();
      if (local2_1_ma015a2c1b0b066e7 != null) {
         return local2_1_ma015a2c1b0b066e7;
      } else {
         return arg0_ma015a2c1b0b066e7 != null ? arg0_ma015a2c1b0b066e7 : this.server.getDefaultGameType();
      }
   }

   private void initMenu(AbstractContainerMenu arg0_mf2c3eff36beb5a0a) {
      arg0_mf2c3eff36beb5a0a.addSlotListener(this.containerListener);
      arg0_mf2c3eff36beb5a0a.setSynchronizer(this.containerSynchronizer);
   }

   public void updateOptions(ClientInformation arg0_m5598ce8f8080a10c) {
      this.language = arg0_m5598ce8f8080a10c.language();
      this.requestedViewDistance = arg0_m5598ce8f8080a10c.viewDistance();
      this.chatVisibility = arg0_m5598ce8f8080a10c.chatVisibility();
      this.canChatColor = arg0_m5598ce8f8080a10c.chatColors();
      this.textFilteringEnabled = arg0_m5598ce8f8080a10c.textFilteringEnabled();
      this.allowsListing = arg0_m5598ce8f8080a10c.allowsListing();
      this.particleStatus = arg0_m5598ce8f8080a10c.particleStatus();
      this.getEntityData().set(DATA_PLAYER_MODE_CUSTOMISATION, (byte)arg0_m5598ce8f8080a10c.modelCustomisation());
      this.getEntityData().set(DATA_PLAYER_MAIN_HAND, (byte)arg0_m5598ce8f8080a10c.mainHand().getId());
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m72771c3d261e1aa2) {
      super.addAdditionalSaveData(arg0_m72771c3d261e1aa2);
      WardenSpawnTracker.CODEC
         .encodeStart(NbtOps.INSTANCE, this.wardenSpawnTracker)
         .resultOrPartial(LOGGER::error)
         .ifPresent(arg1_m1a740f379e60bb13 -> arg0_m72771c3d261e1aa2.put("warden_spawn_tracker", arg1_m1a740f379e60bb13));
      this.storeGameTypes(arg0_m72771c3d261e1aa2);
      arg0_m72771c3d261e1aa2.putBoolean("seenCredits", this.seenCredits);
      if (this.enteredNetherPosition != null) {
         CompoundTag local2_1_m72771c3d261e1aa2 = new CompoundTag();
         local2_1_m72771c3d261e1aa2.putDouble("x", this.enteredNetherPosition.x);
         local2_1_m72771c3d261e1aa2.putDouble("y", this.enteredNetherPosition.y);
         local2_1_m72771c3d261e1aa2.putDouble("z", this.enteredNetherPosition.z);
         arg0_m72771c3d261e1aa2.put("enteredNetherPosition", local2_1_m72771c3d261e1aa2);
      }

      this.saveParentVehicle(arg0_m72771c3d261e1aa2);
      arg0_m72771c3d261e1aa2.put("recipeBook", this.recipeBook.toNbt());
      arg0_m72771c3d261e1aa2.putString("Dimension", this.level().dimension().location().toString());
      if (this.respawnPosition != null) {
         arg0_m72771c3d261e1aa2.putInt("SpawnX", this.respawnPosition.getX());
         arg0_m72771c3d261e1aa2.putInt("SpawnY", this.respawnPosition.getY());
         arg0_m72771c3d261e1aa2.putInt("SpawnZ", this.respawnPosition.getZ());
         arg0_m72771c3d261e1aa2.putBoolean("SpawnForced", this.respawnForced);
         arg0_m72771c3d261e1aa2.putFloat("SpawnAngle", this.respawnAngle);
         ResourceLocation.CODEC
            .encodeStart(NbtOps.INSTANCE, this.respawnDimension.location())
            .resultOrPartial(LOGGER::error)
            .ifPresent(arg1_m62d5e1fb9e36907a -> arg0_m72771c3d261e1aa2.put("SpawnDimension", arg1_m62d5e1fb9e36907a));
      }

      arg0_m72771c3d261e1aa2.putBoolean("spawn_extra_particles_on_fall", this.spawnExtraParticlesOnFall);
      if (this.raidOmenPosition != null) {
         BlockPos.CODEC
            .encodeStart(NbtOps.INSTANCE, this.raidOmenPosition)
            .resultOrPartial(LOGGER::error)
            .ifPresent(arg1_mac41ca5ce9cbcd07 -> arg0_m72771c3d261e1aa2.put("raid_omen_position", arg1_mac41ca5ce9cbcd07));
      }

      this.saveEnderPearls(arg0_m72771c3d261e1aa2);
   }

   public String getIpAddress() {
      return this.connection.getRemoteAddress() instanceof InetSocketAddress local1_1_mb162ed3513af95b6
         ? InetAddresses.toAddrString(local1_1_mb162ed3513af95b6.getAddress())
         : "<unknown>";
   }

   @Override
   public void onEnterCombat() {
      super.onEnterCombat();
      this.connection.send(ClientboundPlayerCombatEnterPacket.INSTANCE);
   }

   @Nullable
   public BlockPos getRespawnPosition() {
      return this.respawnPosition;
   }

   public boolean hasDisconnected() {
      return this.disconnected;
   }

   @Override
   public boolean isTextFilteringEnabled() {
      return this.textFilteringEnabled;
   }

   private boolean isReachableBedBlock(BlockPos arg0_m9ebe6be2cd328da2) {
      Vec3 local2_1_m9ebe6be2cd328da2 = Vec3.atBottomCenterOf(arg0_m9ebe6be2cd328da2);
      return Math.abs(this.getX() - local2_1_m9ebe6be2cd328da2.x()) <= 3.0
         && Math.abs(this.getY() - local2_1_m9ebe6be2cd328da2.y()) <= 2.0
         && Math.abs(this.getZ() - local2_1_m9ebe6be2cd328da2.z()) <= 3.0;
   }

   @Override
   public boolean isSpectator() {
      return this.gameMode.getGameModeForPlayer() == GameType.SPECTATOR;
   }

   @Override
   public void sendMerchantOffers(
      int arg0_m7b698eefedd855b2,
      MerchantOffers arg1_m7b698eefedd855b2,
      int arg2_m7b698eefedd855b2,
      int arg3_m7b698eefedd855b2,
      boolean arg4_m7b698eefedd855b2,
      boolean arg5_m7b698eefedd855b2
   ) {
      this.connection
         .send(
            new ClientboundMerchantOffersPacket(
               arg0_m7b698eefedd855b2, arg1_m7b698eefedd855b2, arg2_m7b698eefedd855b2, arg3_m7b698eefedd855b2, arg4_m7b698eefedd855b2, arg5_m7b698eefedd855b2
            )
         );
   }

   @Override
   public void playNotifySound(
      SoundEvent arg0_m669994347ff611b7, SoundSource arg1_m669994347ff611b7, float arg2_m669994347ff611b7, float arg3_m669994347ff611b7
   ) {
      this.connection
         .send(
            new ClientboundSoundPacket(
               BuiltInRegistries.SOUND_EVENT.wrapAsHolder(arg0_m669994347ff611b7),
               arg1_m669994347ff611b7,
               this.getX(),
               this.getY(),
               this.getZ(),
               arg2_m669994347ff611b7,
               arg3_m669994347ff611b7,
               this.random.nextLong()
            )
         );
   }

   public void setExperiencePoints(int arg0_m453dac54830b929a) {
      float local2_1_m453dac54830b929a = this.getXpNeededForNextLevel();
      float local3_2_m453dac54830b929a = (local2_1_m453dac54830b929a - 1.0F) / local2_1_m453dac54830b929a;
      this.experienceProgress = Mth.clamp(arg0_m453dac54830b929a / local2_1_m453dac54830b929a, 0.0F, local3_2_m453dac54830b929a);
      this.lastSentExp = -1;
   }

   public ServerRecipeBook getRecipeBook() {
      return this.recipeBook;
   }

   public boolean isRespawnForced() {
      return this.respawnForced;
   }

   @Nullable
   public RemoteChatSession getChatSession() {
      return this.chatSession != null && this.chatSession.hasExpired() ? null : this.chatSession;
   }

   private static boolean didNotMove(double arg0_m03d17447bab5e863, double arg1_m03d17447bab5e863, double arg2_m03d17447bab5e863) {
      return arg0_m03d17447bab5e863 == 0.0 && arg1_m03d17447bab5e863 == 0.0 && arg2_m03d17447bab5e863 == 0.0;
   }

   @Override
   public void onEquippedItemBroken(Item arg0_m44f3d0fe2c8c58d3, EquipmentSlot arg1_m44f3d0fe2c8c58d3) {
      super.onEquippedItemBroken(arg0_m44f3d0fe2c8c58d3, arg1_m44f3d0fe2c8c58d3);
      this.awardStat(Stats.ITEM_BROKEN.get(arg0_m44f3d0fe2c8c58d3));
   }

   public CommandSourceStack createCommandSourceStack() {
      return new CommandSourceStack(
         this.commandSource(),
         this.position(),
         this.getRotationVector(),
         this.serverLevel(),
         this.getPermissionLevel(),
         this.getName().getString(),
         this.getDisplayName(),
         this.server,
         this
      );
   }

   public boolean allowsListing() {
      return this.allowsListing;
   }

   @Override
   protected void onEffectsRemoved(Collection<MobEffectInstance> arg0_m47c17aa96455b857) {
      super.onEffectsRemoved(arg0_m47c17aa96455b857);

      for (MobEffectInstance local3_2_m47c17aa96455b857 : arg0_m47c17aa96455b857) {
         this.connection.send(new ClientboundRemoveMobEffectPacket(this.getId(), local3_2_m47c17aa96455b857.getEffect()));
         if (local3_2_m47c17aa96455b857.is(MobEffects.LEVITATION)) {
            this.levitationStartPos = null;
         }
      }

      CriteriaTriggers.EFFECTS_CHANGED.trigger(this, null);
   }

   @Override
   public boolean isInvulnerableTo(ServerLevel arg0_mbc689e6ab6a9779b, DamageSource arg1_mbc689e6ab6a9779b) {
      return super.isInvulnerableTo(arg0_mbc689e6ab6a9779b, arg1_mbc689e6ab6a9779b)
         || this.isChangingDimension() && !arg1_mbc689e6ab6a9779b.is(DamageTypes.ENDER_PEARL)
         || !this.hasClientLoaded();
   }

   private void updateScoreForCriteria(ObjectiveCriteria arg0_mce6a12de4abf4b90, int arg1_mce6a12de4abf4b90) {
      this.getScoreboard().forAllObjectives(arg0_mce6a12de4abf4b90, this, arg1_mb2a8a3c04cf33c1e -> arg1_mb2a8a3c04cf33c1e.set(arg1_mce6a12de4abf4b90));
   }

   @Override
   public void closeContainer() {
      this.connection.send(new ClientboundContainerClosePacket(this.containerMenu.containerId));
      this.doCloseContainer();
   }

   private void synchronizeSpecialItemUpdates(ItemStack arg0_mae6fb76c6ff39a0b) {
      MapId local2_1_mae6fb76c6ff39a0b = arg0_mae6fb76c6ff39a0b.get(DataComponents.MAP_ID);
      MapItemSavedData local3_2_mae6fb76c6ff39a0b = MapItem.getSavedData(local2_1_mae6fb76c6ff39a0b, this.level());
      if (local3_2_mae6fb76c6ff39a0b != null) {
         Packet<?> local4_3_mae6fb76c6ff39a0b = local3_2_mae6fb76c6ff39a0b.getUpdatePacket(local2_1_mae6fb76c6ff39a0b, this);
         if (local4_3_mae6fb76c6ff39a0b != null) {
            this.connection.send(local4_3_mae6fb76c6ff39a0b);
         }
      }
   }

   public ServerPlayer(
      MinecraftServer arg0_m31f1f802c4490cf7, ServerLevel arg1_m31f1f802c4490cf7, GameProfile arg2_m31f1f802c4490cf7, ClientInformation arg3_m31f1f802c4490cf7
   ) {
      super(arg1_m31f1f802c4490cf7, arg1_m31f1f802c4490cf7.getSharedSpawnPos(), arg1_m31f1f802c4490cf7.getSharedSpawnAngle(), arg2_m31f1f802c4490cf7);
      this.textFilter = arg0_m31f1f802c4490cf7.createTextFilterForPlayer(this);
      this.gameMode = arg0_m31f1f802c4490cf7.createGameModeForPlayer(this);
      this.recipeBook = new ServerRecipeBook(
         (arg1_me98439bbd6c28022, arg2_me98439bbd6c28022) -> arg0_m31f1f802c4490cf7.getRecipeManager()
            .listDisplaysForRecipe(arg1_me98439bbd6c28022, arg2_me98439bbd6c28022)
      );
      this.server = arg0_m31f1f802c4490cf7;
      this.stats = arg0_m31f1f802c4490cf7.getPlayerList().getPlayerStats(this);
      this.advancements = arg0_m31f1f802c4490cf7.getPlayerList().getPlayerAdvancements(this);
      this.moveTo(this.adjustSpawnLocation(arg1_m31f1f802c4490cf7, arg1_m31f1f802c4490cf7.getSharedSpawnPos()).getBottomCenter(), 0.0F, 0.0F);
      this.updateOptions(arg3_m31f1f802c4490cf7);
      this.object = null;
   }

   @Override
   public void onExplosionHit(@Nullable Entity arg0_m1878fe1d9ededadc) {
      super.onExplosionHit(arg0_m1878fe1d9ededadc);
      this.currentImpulseImpactPos = this.position();
      this.currentExplosionCause = arg0_m1878fe1d9ededadc;
      this.setIgnoreFallDamageFromCurrentImpulse(arg0_m1878fe1d9ededadc != null && arg0_m1878fe1d9ededadc.getType() == EntityType.WIND_CHARGE);
   }

   public void loadGameTypes(@Nullable CompoundTag arg0_m3fbfbf5b43255c67) {
      this.gameMode
         .setGameModeForPlayer(
            this.calculateGameModeForNewPlayer(readPlayerMode(arg0_m3fbfbf5b43255c67, "playerGameType")),
            readPlayerMode(arg0_m3fbfbf5b43255c67, "previousPlayerGameType")
         );
   }

   public int requestedViewDistance() {
      return this.requestedViewDistance;
   }

   public void setCamera(@Nullable Entity arg0_m4f99495953e89d37) {
      Entity local2_1_m4f99495953e89d37 = this.getCamera();
      this.camera = arg0_m4f99495953e89d37 == null ? this : arg0_m4f99495953e89d37;
      if (local2_1_m4f99495953e89d37 != this.camera) {
         if (this.camera.level() instanceof ServerLevel local3_4_m4f99495953e89d37) {
            this.teleportTo(
               local3_4_m4f99495953e89d37, this.camera.getX(), this.camera.getY(), this.camera.getZ(), Set.of(), this.getYRot(), this.getXRot(), false
            );
         }

         if (arg0_m4f99495953e89d37 != null) {
            this.serverLevel().getChunkSource().move(this);
         }

         this.connection.send(new ClientboundSetCameraPacket(this.camera));
         this.connection.resetPosition();
      }
   }

   @Nullable
   public Component getTabListDisplayName() {
      return null;
   }

   private void updatePlayerAttributes() {
      AttributeInstance local1_1_m1d045391dbc34a88 = this.getAttribute(Attributes.BLOCK_INTERACTION_RANGE);
      if (local1_1_m1d045391dbc34a88 != null) {
         if (this.isCreative()) {
            local1_1_m1d045391dbc34a88.addOrUpdateTransientModifier(CREATIVE_BLOCK_INTERACTION_RANGE_MODIFIER);
         } else {
            local1_1_m1d045391dbc34a88.removeModifier(CREATIVE_BLOCK_INTERACTION_RANGE_MODIFIER);
         }
      }

      AttributeInstance local2_4_m1d045391dbc34a88 = this.getAttribute(Attributes.ENTITY_INTERACTION_RANGE);
      if (local2_4_m1d045391dbc34a88 != null) {
         if (this.isCreative()) {
            local2_4_m1d045391dbc34a88.addOrUpdateTransientModifier(CREATIVE_ENTITY_INTERACTION_RANGE_MODIFIER);
         } else {
            local2_4_m1d045391dbc34a88.removeModifier(CREATIVE_ENTITY_INTERACTION_RANGE_MODIFIER);
         }
      }
   }

   private void saveParentVehicle(CompoundTag arg0_m6394c8cf0e4652cc) {
      Entity local2_1_m6394c8cf0e4652cc = this.getRootVehicle();
      Entity local3_2_m6394c8cf0e4652cc = this.getVehicle();
      if (local3_2_m6394c8cf0e4652cc != null && local2_1_m6394c8cf0e4652cc != this && local2_1_m6394c8cf0e4652cc.hasExactlyOnePlayerPassenger()) {
         CompoundTag local4_3_m6394c8cf0e4652cc = new CompoundTag();
         CompoundTag local5_4_m6394c8cf0e4652cc = new CompoundTag();
         local2_1_m6394c8cf0e4652cc.save(local5_4_m6394c8cf0e4652cc);
         local4_3_m6394c8cf0e4652cc.putUUID("Attach", local3_2_m6394c8cf0e4652cc.getUUID());
         local4_3_m6394c8cf0e4652cc.put("Entity", local5_4_m6394c8cf0e4652cc);
         arg0_m6394c8cf0e4652cc.put("RootVehicle", local4_3_m6394c8cf0e4652cc);
      }
   }

   @Override
   protected void onEffectUpdated(MobEffectInstance arg0_m31da4ac6e3c6223a, boolean arg1_m31da4ac6e3c6223a, @Nullable Entity arg2_m31da4ac6e3c6223a) {
      super.onEffectUpdated(arg0_m31da4ac6e3c6223a, arg1_m31da4ac6e3c6223a, arg2_m31da4ac6e3c6223a);
      this.connection.send(new ClientboundUpdateMobEffectPacket(this.getId(), arg0_m31da4ac6e3c6223a, false));
      CriteriaTriggers.EFFECTS_CHANGED.trigger(this, arg2_m31da4ac6e3c6223a);
   }

   public void trackStartFallingPosition() {
      if (this.fallDistance > 0.0F && this.startingToFallPosition == null) {
         this.startingToFallPosition = this.position();
         if (this.currentImpulseImpactPos != null && this.currentImpulseImpactPos.y <= this.startingToFallPosition.y) {
            CriteriaTriggers.FALL_AFTER_EXPLOSION.trigger(this, this.currentImpulseImpactPos, this.currentExplosionCause);
         }
      }
   }

   private void saveEnderPearls(CompoundTag arg0_m562dc6c2f1d62526) {
      if (!this.enderPearls.isEmpty()) {
         ListTag local2_1_m562dc6c2f1d62526 = new ListTag();

         for (ThrownEnderpearl local4_3_m562dc6c2f1d62526 : this.enderPearls) {
            if (local4_3_m562dc6c2f1d62526.isRemoved()) {
               LOGGER.warn("Trying to save removed ender pearl, skipping");
            } else {
               CompoundTag local5_5_m562dc6c2f1d62526 = new CompoundTag();
               local4_3_m562dc6c2f1d62526.save(local5_5_m562dc6c2f1d62526);
               ResourceLocation.CODEC
                  .encodeStart(NbtOps.INSTANCE, local4_3_m562dc6c2f1d62526.level().dimension().location())
                  .resultOrPartial(LOGGER::error)
                  .ifPresent(arg1_ma9d9bfef0fb0618e -> local5_5_m562dc6c2f1d62526.put("ender_pearl_dimension", arg1_ma9d9bfef0fb0618e));
               local2_1_m562dc6c2f1d62526.add(local5_5_m562dc6c2f1d62526);
            }
         }

         arg0_m562dc6c2f1d62526.put("ender_pearls", local2_1_m562dc6c2f1d62526);
      }
   }

   @Override
   protected void processPortalCooldown() {
      if (!this.isChangingDimension) {
         super.processPortalCooldown();
      }
   }

   public void sendSystemMessage(Component arg0_m53d733243f0b8510) {
      this.sendSystemMessage(arg0_m53d733243f0b8510, false);
   }

   @Override
   protected void onEffectAdded(MobEffectInstance arg0_m73e46339c3865c40, @Nullable Entity arg1_m73e46339c3865c40) {
      super.onEffectAdded(arg0_m73e46339c3865c40, arg1_m73e46339c3865c40);
      this.connection.send(new ClientboundUpdateMobEffectPacket(this.getId(), arg0_m73e46339c3865c40, true));
      if (arg0_m73e46339c3865c40.is(MobEffects.LEVITATION)) {
         this.levitationStartTime = this.tickCount;
         this.levitationStartPos = this.position();
      }

      CriteriaTriggers.EFFECTS_CHANGED.trigger(this, arg1_m73e46339c3865c40);
   }

   @Override
   public void onUpdateAbilities() {
      if (this.connection != null) {
         this.connection.send(new ClientboundPlayerAbilitiesPacket(this.getAbilities()));
         this.updateInvisibilityStatus();
      }
   }

   public void setChunkTrackingView(ChunkTrackingView arg0_mbbaf56a07bdd093e) {
      this.chunkTrackingView = arg0_mbbaf56a07bdd093e;
   }

   public boolean setGameMode(GameType arg0_m18ed0db8c78de328) {
      boolean local2_1_m18ed0db8c78de328 = this.isSpectator();
      if (!this.gameMode.changeGameModeForPlayer(arg0_m18ed0db8c78de328)) {
         return false;
      }

      this.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.CHANGE_GAME_MODE, arg0_m18ed0db8c78de328.getId()));
      if (arg0_m18ed0db8c78de328 == GameType.SPECTATOR) {
         this.removeEntitiesOnShoulder();
         this.stopRiding();
         EnchantmentHelper.stopLocationBasedEffects(this);
      } else {
         this.setCamera(this);
         if (local2_1_m18ed0db8c78de328) {
            EnchantmentHelper.runLocationChangedEffects(this.serverLevel(), this);
         }
      }

      this.onUpdateAbilities();
      this.updateEffectVisibility();
      return true;
   }

   private boolean acceptsChatMessages() {
      return this.chatVisibility == ChatVisiblity.FULL;
   }

   @Override
   public void openTextEdit(SignBlockEntity arg0_m266f52caefaa220a, boolean arg1_m266f52caefaa220a) {
      this.connection.send(new ClientboundBlockUpdatePacket(this.level(), arg0_m266f52caefaa220a.getBlockPos()));
      this.connection.send(new ClientboundOpenSignEditorPacket(arg0_m266f52caefaa220a.getBlockPos(), arg1_m266f52caefaa220a));
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_mcd56782b6d757692) {
      super.readAdditionalSaveData(arg0_mcd56782b6d757692);
      if (arg0_mcd56782b6d757692.contains("warden_spawn_tracker", 10)) {
         WardenSpawnTracker.CODEC
            .parse(new Dynamic<>(NbtOps.INSTANCE, arg0_mcd56782b6d757692.get("warden_spawn_tracker")))
            .resultOrPartial(LOGGER::error)
            .ifPresent(arg0_mcd202f8ae0e5fea9 -> this.wardenSpawnTracker = arg0_mcd202f8ae0e5fea9);
      }

      if (arg0_mcd56782b6d757692.contains("enteredNetherPosition", 10)) {
         CompoundTag local2_2_mcd56782b6d757692 = arg0_mcd56782b6d757692.getCompound("enteredNetherPosition");
         this.enteredNetherPosition = new Vec3(
            local2_2_mcd56782b6d757692.getDouble("x"), local2_2_mcd56782b6d757692.getDouble("y"), local2_2_mcd56782b6d757692.getDouble("z")
         );
      }

      this.seenCredits = arg0_mcd56782b6d757692.getBoolean("seenCredits");
      if (arg0_mcd56782b6d757692.contains("recipeBook", 10)) {
         this.recipeBook
            .fromNbt(
               arg0_mcd56782b6d757692.getCompound("recipeBook"),
               arg0_mfd82011d70f388fc -> this.server.getRecipeManager().byKey(arg0_mfd82011d70f388fc).isPresent()
            );
      }

      if (this.isSleeping()) {
         this.stopSleeping();
      }

      if (arg0_mcd56782b6d757692.contains("SpawnX", 99) && arg0_mcd56782b6d757692.contains("SpawnY", 99) && arg0_mcd56782b6d757692.contains("SpawnZ", 99)) {
         this.respawnPosition = new BlockPos(
            arg0_mcd56782b6d757692.getInt("SpawnX"), arg0_mcd56782b6d757692.getInt("SpawnY"), arg0_mcd56782b6d757692.getInt("SpawnZ")
         );
         this.respawnForced = arg0_mcd56782b6d757692.getBoolean("SpawnForced");
         this.respawnAngle = arg0_mcd56782b6d757692.getFloat("SpawnAngle");
         if (arg0_mcd56782b6d757692.contains("SpawnDimension")) {
            this.respawnDimension = Level.RESOURCE_KEY_CODEC
               .parse(NbtOps.INSTANCE, arg0_mcd56782b6d757692.get("SpawnDimension"))
               .resultOrPartial(LOGGER::error)
               .orElse(Level.OVERWORLD);
         }
      }

      this.spawnExtraParticlesOnFall = arg0_mcd56782b6d757692.getBoolean("spawn_extra_particles_on_fall");
      Tag local2_7_mcd56782b6d757692 = arg0_mcd56782b6d757692.get("raid_omen_position");
      if (local2_7_mcd56782b6d757692 != null) {
         BlockPos.CODEC
            .parse(NbtOps.INSTANCE, local2_7_mcd56782b6d757692)
            .resultOrPartial(LOGGER::error)
            .ifPresent(arg0_me863855d9c162108 -> this.raidOmenPosition = arg0_me863855d9c162108);
      }
   }

   public void resetLastActionTime() {
      this.lastActionTime = Util.getMillis();
   }

   @Override
   protected void tickRegeneration() {
      if (this.level().getDifficulty() == Difficulty.PEACEFUL && this.serverLevel().getGameRules().getBoolean(GameRules.RULE_NATURAL_REGENERATION)) {
         if (this.tickCount % 20 == 0) {
            if (this.getHealth() < this.getMaxHealth()) {
               this.heal(1.0F);
            }

            float local1_2_m61c52e0f462fcdee = this.foodData.getSaturationLevel();
            if (local1_2_m61c52e0f462fcdee < 20.0F) {
               this.foodData.setSaturation(local1_2_m61c52e0f462fcdee + 1.0F);
            }
         }

         if (this.tickCount % 10 == 0 && this.foodData.needsFood()) {
            this.foodData.setFoodLevel(this.foodData.getFoodLevel() + 1);
         }
      }
   }

   public CommonPlayerSpawnInfo createCommonSpawnInfo(ServerLevel arg0_m0f3eb1a9820eca24) {
      return new CommonPlayerSpawnInfo(
         arg0_m0f3eb1a9820eca24.dimensionTypeRegistration(),
         arg0_m0f3eb1a9820eca24.dimension(),
         BiomeManager.obfuscateSeed(arg0_m0f3eb1a9820eca24.getSeed()),
         this.gameMode.getGameModeForPlayer(),
         this.gameMode.getPreviousGameModeForPlayer(),
         arg0_m0f3eb1a9820eca24.isDebug(),
         arg0_m0f3eb1a9820eca24.isFlat(),
         this.getLastDeathLocation(),
         this.getPortalCooldown(),
         arg0_m0f3eb1a9820eca24.getSeaLevel()
      );
   }

   private int getCoprime(int arg0_mba03328be737c11c) {
      return arg0_mba03328be737c11c <= 16 ? arg0_mba03328be737c11c - 1 : 17;
   }

   public boolean shouldFilterMessageTo(ServerPlayer arg0_m8fc930e672246acf) {
      return arg0_m8fc930e672246acf == this ? false : this.textFilteringEnabled || arg0_m8fc930e672246acf.textFilteringEnabled;
   }

   @Nullable
   private ItemEntity createItemStackToDrop(ItemStack arg0_m5501d9e2134d4d41, boolean arg1_m5501d9e2134d4d41, boolean arg2_m5501d9e2134d4d41) {
      if (arg0_m5501d9e2134d4d41.isEmpty()) {
         return null;
      }

      double local4_2_m5501d9e2134d4d41 = this.getEyeY() - 0.3F;
      ItemEntity local6_3_m5501d9e2134d4d41 = new ItemEntity(this.level(), this.getX(), local4_2_m5501d9e2134d4d41, this.getZ(), arg0_m5501d9e2134d4d41);
      local6_3_m5501d9e2134d4d41.setPickUpDelay(40);
      if (arg2_m5501d9e2134d4d41) {
         local6_3_m5501d9e2134d4d41.setThrower(this);
      }

      if (arg1_m5501d9e2134d4d41) {
         float local7_5_m5501d9e2134d4d41 = this.random.nextFloat() * 0.5F;
         float local8_6_m5501d9e2134d4d41 = this.random.nextFloat() * (float) (Math.PI * 2);
         local6_3_m5501d9e2134d4d41.setDeltaMovement(
            -Mth.sin(local8_6_m5501d9e2134d4d41) * local7_5_m5501d9e2134d4d41, 0.2F, Mth.cos(local8_6_m5501d9e2134d4d41) * local7_5_m5501d9e2134d4d41
         );
      } else {
         float local7_9_m5501d9e2134d4d41 = 0.3F;
         float local8_10_m5501d9e2134d4d41 = Mth.sin(this.getXRot() * (float) (Math.PI / 180.0));
         float local9_11_m5501d9e2134d4d41 = Mth.cos(this.getXRot() * (float) (Math.PI / 180.0));
         float local10_12_m5501d9e2134d4d41 = Mth.sin(this.getYRot() * (float) (Math.PI / 180.0));
         float local11_13_m5501d9e2134d4d41 = Mth.cos(this.getYRot() * (float) (Math.PI / 180.0));
         float local12_14_m5501d9e2134d4d41 = this.random.nextFloat() * (float) (Math.PI * 2);
         float local13_15_m5501d9e2134d4d41 = 0.02F * this.random.nextFloat();
         local6_3_m5501d9e2134d4d41.setDeltaMovement(
            -local10_12_m5501d9e2134d4d41 * local9_11_m5501d9e2134d4d41 * 0.3F + Math.cos(local12_14_m5501d9e2134d4d41) * local13_15_m5501d9e2134d4d41,
            -local8_10_m5501d9e2134d4d41 * 0.3F + 0.1F + (this.random.nextFloat() - this.random.nextFloat()) * 0.1F,
            local11_13_m5501d9e2134d4d41 * local9_11_m5501d9e2134d4d41 * 0.3F + Math.sin(local12_14_m5501d9e2134d4d41) * local13_15_m5501d9e2134d4d41
         );
      }

      return local6_3_m5501d9e2134d4d41;
   }

   @Override
   public boolean startRiding(Entity arg0_m5ed91d4682ec5b80, boolean arg1_m5ed91d4682ec5b80) {
      if (super.startRiding(arg0_m5ed91d4682ec5b80, arg1_m5ed91d4682ec5b80)) {
         arg0_m5ed91d4682ec5b80.positionRider(this);
         this.connection.teleport(new PositionMoveRotation(this.position(), Vec3.ZERO, 0.0F, 0.0F), Relative.ROTATION);
         if (arg0_m5ed91d4682ec5b80 instanceof LivingEntity local3_1_m5ed91d4682ec5b80) {
            this.server.getPlayerList().sendActiveEffects(local3_1_m5ed91d4682ec5b80, this.connection);
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public void teleportTo(double arg0_mb5ba047dfd4c8813, double arg1_mb5ba047dfd4c8813, double arg2_mb5ba047dfd4c8813) {
      this.connection
         .teleport(
            new PositionMoveRotation(new Vec3(arg0_mb5ba047dfd4c8813, arg1_mb5ba047dfd4c8813, arg2_mb5ba047dfd4c8813), Vec3.ZERO, 0.0F, 0.0F),
            Relative.union(Relative.DELTA, Relative.ROTATION)
         );
   }

   @Override
   public void die(DamageSource arg0_mbb791b73d83f07e0) {
      this.gameEvent(GameEvent.ENTITY_DIE);
      boolean local2_1_mbb791b73d83f07e0 = this.serverLevel().getGameRules().getBoolean(GameRules.RULE_SHOWDEATHMESSAGES);
      if (local2_1_mbb791b73d83f07e0) {
         Component local3_2_mbb791b73d83f07e0 = this.getCombatTracker().getDeathMessage();
         this.connection
            .send(
               new ClientboundPlayerCombatKillPacket(this.getId(), local3_2_mbb791b73d83f07e0),
               PacketSendListener.exceptionallySend(
                  () -> {
                     int local2_1_m1271be1564f33293 = 256;
                     String local3_2_m1271be1564f33293 = local3_2_mbb791b73d83f07e0.getString(256);
                     Component local4_3_m1271be1564f33293 = Component.translatable(
                        "death.attack.message_too_long", Component.literal(local3_2_m1271be1564f33293).withStyle(ChatFormatting.YELLOW)
                     );
                     Component local5_4_m1271be1564f33293 = Component.translatable("death.attack.even_more_magic", this.getDisplayName())
                        .withStyle(
                           arg1_m0e54792da8474b2d -> arg1_m0e54792da8474b2d.withHoverEvent(
                              new HoverEvent(HoverEvent.Action.SHOW_TEXT, local4_3_m1271be1564f33293)
                           )
                        );
                     return new ClientboundPlayerCombatKillPacket(this.getId(), local5_4_m1271be1564f33293);
                  }
               )
            );
         Team local4_3_mbb791b73d83f07e0 = this.getTeam();
         if (local4_3_mbb791b73d83f07e0 == null || local4_3_mbb791b73d83f07e0.getDeathMessageVisibility() == Team.Visibility.ALWAYS) {
            this.server.getPlayerList().broadcastSystemMessage(local3_2_mbb791b73d83f07e0, false);
         } else if (local4_3_mbb791b73d83f07e0.getDeathMessageVisibility() == Team.Visibility.HIDE_FOR_OTHER_TEAMS) {
            this.server.getPlayerList().broadcastSystemToTeam(this, local3_2_mbb791b73d83f07e0);
         } else if (local4_3_mbb791b73d83f07e0.getDeathMessageVisibility() == Team.Visibility.HIDE_FOR_OWN_TEAM) {
            this.server.getPlayerList().broadcastSystemToAllExceptTeam(this, local3_2_mbb791b73d83f07e0);
         }
      } else {
         this.connection.send(new ClientboundPlayerCombatKillPacket(this.getId(), CommonComponents.EMPTY));
      }

      this.removeEntitiesOnShoulder();
      if (this.serverLevel().getGameRules().getBoolean(GameRules.RULE_FORGIVE_DEAD_PLAYERS)) {
         this.tellNeutralMobsThatIDied();
      }

      if (!this.isSpectator()) {
         this.dropAllDeathLoot(this.serverLevel(), arg0_mbb791b73d83f07e0);
      }

      this.getScoreboard().forAllObjectives(ObjectiveCriteria.DEATH_COUNT, this, ScoreAccess::increment);
      LivingEntity local3_12_mbb791b73d83f07e0 = this.getKillCredit();
      if (local3_12_mbb791b73d83f07e0 != null) {
         this.awardStat(Stats.ENTITY_KILLED_BY.get(local3_12_mbb791b73d83f07e0.getType()));
         local3_12_mbb791b73d83f07e0.awardKillScore(this, arg0_mbb791b73d83f07e0);
         this.createWitherRose(local3_12_mbb791b73d83f07e0);
      }

      this.level().broadcastEntityEvent(this, (byte)3);
      this.awardStat(Stats.DEATHS);
      this.resetStat(Stats.CUSTOM.get(Stats.TIME_SINCE_DEATH));
      this.resetStat(Stats.CUSTOM.get(Stats.TIME_SINCE_REST));
      this.clearFire();
      this.setTicksFrozen(0);
      this.setSharedFlagOnFire(false);
      this.getCombatTracker().recheckStatus();
      this.setLastDeathLocation(Optional.of(GlobalPos.of(this.level().dimension(), this.blockPosition())));
      this.setClientLoaded(false);
   }

   public ChunkTrackingView getChunkTrackingView() {
      return this.chunkTrackingView;
   }

   @Override
   public void openCommandBlock(CommandBlockEntity arg0_m9c03c6624c193fec) {
      this.connection.send(ClientboundBlockEntityDataPacket.create(arg0_m9c03c6624c193fec, BlockEntity::saveCustomOnly));
   }

   @Override
   public void rideTick() {
      double local1_1_m04b8da634c495dab = this.getX();
      double local3_2_m04b8da634c495dab = this.getY();
      double local5_3_m04b8da634c495dab = this.getZ();
      super.rideTick();
      this.checkRidingStatistics(this.getX() - local1_1_m04b8da634c495dab, this.getY() - local3_2_m04b8da634c495dab, this.getZ() - local5_3_m04b8da634c495dab);
   }

   public void trackEnteredOrExitedLavaOnVehicle() {
      if (this.getVehicle() != null && this.getVehicle().isInLava()) {
         if (this.enteredLavaOnVehiclePosition == null) {
            this.enteredLavaOnVehiclePosition = this.position();
         } else {
            CriteriaTriggers.RIDE_ENTITY_IN_LAVA_TRIGGER.trigger(this, this.enteredLavaOnVehiclePosition);
         }
      }

      if (this.enteredLavaOnVehiclePosition != null && (this.getVehicle() == null || !this.getVehicle().isInLava())) {
         this.enteredLavaOnVehiclePosition = null;
      }
   }

   @Override
   public void onLeaveCombat() {
      super.onLeaveCombat();
      this.connection.send(new ClientboundPlayerCombatEndPacket(this.getCombatTracker()));
   }

   public void resetSentInfo() {
      this.lastSentHealth = -1.0E8F;
   }

   @Override
   public void forceSetRotation(float arg0_m3de7abe1bcf55b40, float arg1_m3de7abe1bcf55b40) {
      this.connection.send(new ClientboundPlayerRotationPacket(arg0_m3de7abe1bcf55b40, arg1_m3de7abe1bcf55b40));
   }

   @Override
   public BlockPos adjustSpawnLocation(ServerLevel arg0_m02db4b3d2a638ddd, BlockPos arg1_m02db4b3d2a638ddd) {
      AABB local3_1_m02db4b3d2a638ddd = this.getDimensions(Pose.STANDING).makeBoundingBox(Vec3.ZERO);
      BlockPos local4_2_m02db4b3d2a638ddd = arg1_m02db4b3d2a638ddd;
      if (arg0_m02db4b3d2a638ddd.dimensionType().hasSkyLight() && arg0_m02db4b3d2a638ddd.getServer().getWorldData().getGameType() != GameType.ADVENTURE) {
         int local5_3_m02db4b3d2a638ddd = Math.max(0, this.server.getSpawnRadius(arg0_m02db4b3d2a638ddd));
         int local6_4_m02db4b3d2a638ddd = Mth.floor(
            arg0_m02db4b3d2a638ddd.getWorldBorder().getDistanceToBorder(arg1_m02db4b3d2a638ddd.getX(), arg1_m02db4b3d2a638ddd.getZ())
         );
         if (local6_4_m02db4b3d2a638ddd < local5_3_m02db4b3d2a638ddd) {
            local5_3_m02db4b3d2a638ddd = local6_4_m02db4b3d2a638ddd;
         }

         if (local6_4_m02db4b3d2a638ddd <= 1) {
            local5_3_m02db4b3d2a638ddd = 1;
         }

         long local7_7_m02db4b3d2a638ddd = local5_3_m02db4b3d2a638ddd * 2 + 1;
         long local9_8_m02db4b3d2a638ddd = local7_7_m02db4b3d2a638ddd * local7_7_m02db4b3d2a638ddd;
         int local11_11_m02db4b3d2a638ddd = local9_8_m02db4b3d2a638ddd > 2147483647L ? Integer.MAX_VALUE : (int)local9_8_m02db4b3d2a638ddd;
         int local12_12_m02db4b3d2a638ddd = this.getCoprime(local11_11_m02db4b3d2a638ddd);
         int local13_13_m02db4b3d2a638ddd = RandomSource.create().nextInt(local11_11_m02db4b3d2a638ddd);

         for (int local14_14_m02db4b3d2a638ddd = 0; local14_14_m02db4b3d2a638ddd < local11_11_m02db4b3d2a638ddd; local14_14_m02db4b3d2a638ddd++) {
            int local15_15_m02db4b3d2a638ddd = (local13_13_m02db4b3d2a638ddd + local12_12_m02db4b3d2a638ddd * local14_14_m02db4b3d2a638ddd)
               % local11_11_m02db4b3d2a638ddd;
            int local16_16_m02db4b3d2a638ddd = local15_15_m02db4b3d2a638ddd % (local5_3_m02db4b3d2a638ddd * 2 + 1);
            int local17_17_m02db4b3d2a638ddd = local15_15_m02db4b3d2a638ddd / (local5_3_m02db4b3d2a638ddd * 2 + 1);
            int local18_18_m02db4b3d2a638ddd = arg1_m02db4b3d2a638ddd.getX() + local16_16_m02db4b3d2a638ddd - local5_3_m02db4b3d2a638ddd;
            int local19_19_m02db4b3d2a638ddd = arg1_m02db4b3d2a638ddd.getZ() + local17_17_m02db4b3d2a638ddd - local5_3_m02db4b3d2a638ddd;

            try {
               local4_2_m02db4b3d2a638ddd = PlayerRespawnLogic.getOverworldRespawnPos(
                  arg0_m02db4b3d2a638ddd, local18_18_m02db4b3d2a638ddd, local19_19_m02db4b3d2a638ddd
               );
               if (local4_2_m02db4b3d2a638ddd != null
                  && this.noCollisionNoLiquid(arg0_m02db4b3d2a638ddd, local3_1_m02db4b3d2a638ddd.move(local4_2_m02db4b3d2a638ddd.getBottomCenter()))) {
                  return local4_2_m02db4b3d2a638ddd;
               }
            } catch (Exception local20_23_m02db4b3d2a638ddd) {
               int local21_24_m02db4b3d2a638ddd = local14_14_m02db4b3d2a638ddd;
               int local22_25_m02db4b3d2a638ddd = local5_3_m02db4b3d2a638ddd;
               CrashReport local23_26_m02db4b3d2a638ddd = CrashReport.forThrowable(local20_23_m02db4b3d2a638ddd, "Searching for spawn");
               CrashReportCategory local24_27_m02db4b3d2a638ddd = local23_26_m02db4b3d2a638ddd.addCategory("Spawn Lookup");
               local24_27_m02db4b3d2a638ddd.setDetail("Origin", arg1_m02db4b3d2a638ddd::toString);
               local24_27_m02db4b3d2a638ddd.setDetail("Radius", () -> Integer.toString(local22_25_m02db4b3d2a638ddd));
               local24_27_m02db4b3d2a638ddd.setDetail("Candidate", () -> "[" + local18_18_m02db4b3d2a638ddd + "," + local19_19_m02db4b3d2a638ddd + "]");
               local24_27_m02db4b3d2a638ddd.setDetail("Progress", () -> local21_24_m02db4b3d2a638ddd + " out of " + local11_11_m02db4b3d2a638ddd);
               throw new ReportedException(local23_26_m02db4b3d2a638ddd);
            }
         }

         local4_2_m02db4b3d2a638ddd = arg1_m02db4b3d2a638ddd;
      }

      while (
         !this.noCollisionNoLiquid(arg0_m02db4b3d2a638ddd, local3_1_m02db4b3d2a638ddd.move(local4_2_m02db4b3d2a638ddd.getBottomCenter()))
            && local4_2_m02db4b3d2a638ddd.getY() < arg0_m02db4b3d2a638ddd.getMaxY()
      ) {
         local4_2_m02db4b3d2a638ddd = local4_2_m02db4b3d2a638ddd.above();
      }

      while (
         this.noCollisionNoLiquid(arg0_m02db4b3d2a638ddd, local3_1_m02db4b3d2a638ddd.move(local4_2_m02db4b3d2a638ddd.below().getBottomCenter()))
            && local4_2_m02db4b3d2a638ddd.getY() > arg0_m02db4b3d2a638ddd.getMinY() + 1
      ) {
         local4_2_m02db4b3d2a638ddd = local4_2_m02db4b3d2a638ddd.below();
      }

      return local4_2_m02db4b3d2a638ddd;
   }

   @Override
   public void attack(Entity arg0_m5e55811970ff9a9c) {
      if (this.gameMode.getGameModeForPlayer() == GameType.SPECTATOR) {
         this.setCamera(arg0_m5e55811970ff9a9c);
      } else {
         super.attack(arg0_m5e55811970ff9a9c);
      }
   }

   public void doTick() {
      try {
         if (!this.isSpectator() || !this.touchingUnloadedChunk()) {
            super.tick();
         }

         for (int local1_3_mf1899bb7afe84fe7 = 0; local1_3_mf1899bb7afe84fe7 < this.getInventory().getContainerSize(); local1_3_mf1899bb7afe84fe7++) {
            ItemStack local2_4_mf1899bb7afe84fe7 = this.getInventory().getItem(local1_3_mf1899bb7afe84fe7);
            if (!local2_4_mf1899bb7afe84fe7.isEmpty()) {
               this.synchronizeSpecialItemUpdates(local2_4_mf1899bb7afe84fe7);
            }
         }

         if (this.getHealth() != this.lastSentHealth
            || this.lastSentFood != this.foodData.getFoodLevel()
            || this.foodData.getSaturationLevel() == 0.0F != this.lastFoodSaturationZero) {
            this.connection.send(new ClientboundSetHealthPacket(this.getHealth(), this.foodData.getFoodLevel(), this.foodData.getSaturationLevel()));
            this.lastSentHealth = this.getHealth();
            this.lastSentFood = this.foodData.getFoodLevel();
            this.lastFoodSaturationZero = this.foodData.getSaturationLevel() == 0.0F;
         }

         if (this.getHealth() + this.getAbsorptionAmount() != this.lastRecordedHealthAndAbsorption) {
            this.lastRecordedHealthAndAbsorption = this.getHealth() + this.getAbsorptionAmount();
            this.updateScoreForCriteria(ObjectiveCriteria.HEALTH, Mth.ceil(this.lastRecordedHealthAndAbsorption));
         }

         if (this.foodData.getFoodLevel() != this.lastRecordedFoodLevel) {
            this.lastRecordedFoodLevel = this.foodData.getFoodLevel();
            this.updateScoreForCriteria(ObjectiveCriteria.FOOD, Mth.ceil(this.lastRecordedFoodLevel));
         }

         if (this.getAirSupply() != this.lastRecordedAirLevel) {
            this.lastRecordedAirLevel = this.getAirSupply();
            this.updateScoreForCriteria(ObjectiveCriteria.AIR, Mth.ceil(this.lastRecordedAirLevel));
         }

         if (this.getArmorValue() != this.lastRecordedArmor) {
            this.lastRecordedArmor = this.getArmorValue();
            this.updateScoreForCriteria(ObjectiveCriteria.ARMOR, Mth.ceil(this.lastRecordedArmor));
         }

         if (this.totalExperience != this.lastRecordedExperience) {
            this.lastRecordedExperience = this.totalExperience;
            this.updateScoreForCriteria(ObjectiveCriteria.EXPERIENCE, Mth.ceil(this.lastRecordedExperience));
         }

         if (this.experienceLevel != this.lastRecordedLevel) {
            this.lastRecordedLevel = this.experienceLevel;
            this.updateScoreForCriteria(ObjectiveCriteria.LEVEL, Mth.ceil(this.lastRecordedLevel));
         }

         if (this.totalExperience != this.lastSentExp) {
            this.lastSentExp = this.totalExperience;
            this.connection.send(new ClientboundSetExperiencePacket(this.experienceProgress, this.totalExperience, this.experienceLevel));
         }

         if (this.tickCount % 20 == 0) {
            CriteriaTriggers.LOCATION.trigger(this);
         }
      } catch (Throwable local1_22_mf1899bb7afe84fe7) {
         CrashReport local2_23_mf1899bb7afe84fe7 = CrashReport.forThrowable(local1_22_mf1899bb7afe84fe7, "Ticking player");
         CrashReportCategory local3_24_mf1899bb7afe84fe7 = local2_23_mf1899bb7afe84fe7.addCategory("Player being ticked");
         this.fillCrashReportCategory(local3_24_mf1899bb7afe84fe7);
         throw new ReportedException(local2_23_mf1899bb7afe84fe7);
      }
   }

   public void checkMovementStatistics(double arg0_m9129129ab9d802c4, double arg1_m9129129ab9d802c4, double arg2_m9129129ab9d802c4) {
      if (!this.isPassenger() && !didNotMove(arg0_m9129129ab9d802c4, arg1_m9129129ab9d802c4, arg2_m9129129ab9d802c4)) {
         if (this.isSwimming()) {
            int local7_1_m9129129ab9d802c4 = Math.round(
               (float)Math.sqrt(
                     arg0_m9129129ab9d802c4 * arg0_m9129129ab9d802c4
                        + arg1_m9129129ab9d802c4 * arg1_m9129129ab9d802c4
                        + arg2_m9129129ab9d802c4 * arg2_m9129129ab9d802c4
                  )
                  * 100.0F
            );
            if (local7_1_m9129129ab9d802c4 > 0) {
               this.awardStat(Stats.SWIM_ONE_CM, local7_1_m9129129ab9d802c4);
               this.causeFoodExhaustion(0.01F * local7_1_m9129129ab9d802c4 * 0.01F);
            }
         } else if (this.isEyeInFluid(FluidTags.WATER)) {
            int local7_4_m9129129ab9d802c4 = Math.round(
               (float)Math.sqrt(
                     arg0_m9129129ab9d802c4 * arg0_m9129129ab9d802c4
                        + arg1_m9129129ab9d802c4 * arg1_m9129129ab9d802c4
                        + arg2_m9129129ab9d802c4 * arg2_m9129129ab9d802c4
                  )
                  * 100.0F
            );
            if (local7_4_m9129129ab9d802c4 > 0) {
               this.awardStat(Stats.WALK_UNDER_WATER_ONE_CM, local7_4_m9129129ab9d802c4);
               this.causeFoodExhaustion(0.01F * local7_4_m9129129ab9d802c4 * 0.01F);
            }
         } else if (this.isInWater()) {
            int local7_7_m9129129ab9d802c4 = Math.round(
               (float)Math.sqrt(arg0_m9129129ab9d802c4 * arg0_m9129129ab9d802c4 + arg2_m9129129ab9d802c4 * arg2_m9129129ab9d802c4) * 100.0F
            );
            if (local7_7_m9129129ab9d802c4 > 0) {
               this.awardStat(Stats.WALK_ON_WATER_ONE_CM, local7_7_m9129129ab9d802c4);
               this.causeFoodExhaustion(0.01F * local7_7_m9129129ab9d802c4 * 0.01F);
            }
         } else if (this.onClimbable()) {
            if (arg1_m9129129ab9d802c4 > 0.0) {
               this.awardStat(Stats.CLIMB_ONE_CM, (int)Math.round(arg1_m9129129ab9d802c4 * 100.0));
            }
         } else if (this.onGround()) {
            int local7_11_m9129129ab9d802c4 = Math.round(
               (float)Math.sqrt(arg0_m9129129ab9d802c4 * arg0_m9129129ab9d802c4 + arg2_m9129129ab9d802c4 * arg2_m9129129ab9d802c4) * 100.0F
            );
            if (local7_11_m9129129ab9d802c4 > 0) {
               if (this.isSprinting()) {
                  this.awardStat(Stats.SPRINT_ONE_CM, local7_11_m9129129ab9d802c4);
                  this.causeFoodExhaustion(0.1F * local7_11_m9129129ab9d802c4 * 0.01F);
               } else if (this.isCrouching()) {
                  this.awardStat(Stats.CROUCH_ONE_CM, local7_11_m9129129ab9d802c4);
                  this.causeFoodExhaustion(0.0F * local7_11_m9129129ab9d802c4 * 0.01F);
               } else {
                  this.awardStat(Stats.WALK_ONE_CM, local7_11_m9129129ab9d802c4);
                  this.causeFoodExhaustion(0.0F * local7_11_m9129129ab9d802c4 * 0.01F);
               }
            }
         } else if (this.isFallFlying()) {
            int local7_16_m9129129ab9d802c4 = Math.round(
               (float)Math.sqrt(
                     arg0_m9129129ab9d802c4 * arg0_m9129129ab9d802c4
                        + arg1_m9129129ab9d802c4 * arg1_m9129129ab9d802c4
                        + arg2_m9129129ab9d802c4 * arg2_m9129129ab9d802c4
                  )
                  * 100.0F
            );
            this.awardStat(Stats.AVIATE_ONE_CM, local7_16_m9129129ab9d802c4);
         } else {
            int local7_19_m9129129ab9d802c4 = Math.round(
               (float)Math.sqrt(arg0_m9129129ab9d802c4 * arg0_m9129129ab9d802c4 + arg2_m9129129ab9d802c4 * arg2_m9129129ab9d802c4) * 100.0F
            );
            if (local7_19_m9129129ab9d802c4 > 25) {
               this.awardStat(Stats.FLY_ONE_CM, local7_19_m9129129ab9d802c4);
            }
         }
      }
   }

   @Nullable
   private static GameType readPlayerMode(@Nullable CompoundTag arg0_m59ddeb9fca4e0047, String arg1_m59ddeb9fca4e0047) {
      return arg0_m59ddeb9fca4e0047 != null && arg0_m59ddeb9fca4e0047.contains(arg1_m59ddeb9fca4e0047, 99)
         ? GameType.byId(arg0_m59ddeb9fca4e0047.getInt(arg1_m59ddeb9fca4e0047))
         : null;
   }

   public void setRespawnPosition(
      ResourceKey<Level> arg0_mbab733abc500dc7c,
      @Nullable BlockPos arg1_mbab733abc500dc7c,
      float arg2_mbab733abc500dc7c,
      boolean arg3_mbab733abc500dc7c,
      boolean arg4_mbab733abc500dc7c
   ) {
      if (arg1_mbab733abc500dc7c != null) {
         boolean local6_3_mbab733abc500dc7c = arg1_mbab733abc500dc7c.equals(this.respawnPosition) && arg0_mbab733abc500dc7c.equals(this.respawnDimension);
         if (arg4_mbab733abc500dc7c && !local6_3_mbab733abc500dc7c) {
            this.sendSystemMessage(Component.translatable("block.minecraft.set_spawn"));
         }

         this.respawnPosition = arg1_mbab733abc500dc7c;
         this.respawnDimension = arg0_mbab733abc500dc7c;
         this.respawnAngle = arg2_mbab733abc500dc7c;
         this.respawnForced = arg3_mbab733abc500dc7c;
      } else {
         this.respawnPosition = null;
         this.respawnDimension = Level.OVERWORLD;
         this.respawnAngle = 0.0F;
         this.respawnForced = false;
      }
   }

   public boolean drop(boolean arg0_m163a2a01831c6ca5) {
      Inventory local2_1_m163a2a01831c6ca5 = this.getInventory();
      ItemStack local3_2_m163a2a01831c6ca5 = local2_1_m163a2a01831c6ca5.removeFromSelected(arg0_m163a2a01831c6ca5);
      this.containerMenu
         .findSlot(local2_1_m163a2a01831c6ca5, local2_1_m163a2a01831c6ca5.selected)
         .ifPresent(arg1_m8d813a3f057750ca -> this.containerMenu.setRemoteSlot(arg1_m8d813a3f057750ca, local2_1_m163a2a01831c6ca5.getSelected()));
      return this.drop(local3_2_m163a2a01831c6ca5, false, true) != null;
   }

   public void copyRespawnPosition(ServerPlayer arg0_mf0f1f13b0d77be82) {
      this.setRespawnPosition(
         arg0_mf0f1f13b0d77be82.getRespawnDimension(),
         arg0_mf0f1f13b0d77be82.getRespawnPosition(),
         arg0_mf0f1f13b0d77be82.getRespawnAngle(),
         arg0_mf0f1f13b0d77be82.isRespawnForced(),
         false
      );
   }

   public ChatVisiblity getChatVisibility() {
      return this.chatVisibility;
   }

   private boolean isPvpAllowed() {
      return this.server.isPvpAllowed();
   }

   public float getRespawnAngle() {
      return this.respawnAngle;
   }

   public void sendSystemMessage(Component arg0_m0419b50b6483a60d, boolean arg1_m0419b50b6483a60d) {
      if (this.acceptsSystemMessages(arg1_m0419b50b6483a60d)) {
         this.connection
            .send(
               new ClientboundSystemChatPacket(arg0_m0419b50b6483a60d, arg1_m0419b50b6483a60d),
               PacketSendListener.exceptionallySend(
                  () -> {
                     if (this.acceptsSystemMessages(false)) {
                        int local2_1_mc46017d6ce299283 = 256;
                        String local3_2_mc46017d6ce299283 = arg0_m0419b50b6483a60d.getString(256);
                        Component local4_3_mc46017d6ce299283 = Component.literal(local3_2_mc46017d6ce299283).withStyle(ChatFormatting.YELLOW);
                        return new ClientboundSystemChatPacket(
                           Component.translatable("multiplayer.message_not_delivered", local4_3_mc46017d6ce299283).withStyle(ChatFormatting.RED), false
                        );
                     } else {
                        return null;
                     }
                  }
               )
            );
      }
   }

   private void handleTeamKill(ScoreHolder arg0_m4625af87ca218a5f, ScoreHolder arg1_m4625af87ca218a5f, ObjectiveCriteria[] arg2_m4625af87ca218a5f) {
      PlayerTeam local4_1_m4625af87ca218a5f = this.getScoreboard().getPlayersTeam(arg1_m4625af87ca218a5f.getScoreboardName());
      if (local4_1_m4625af87ca218a5f != null) {
         int local5_2_m4625af87ca218a5f = local4_1_m4625af87ca218a5f.getColor().getId();
         if (local5_2_m4625af87ca218a5f >= 0 && local5_2_m4625af87ca218a5f < arg2_m4625af87ca218a5f.length) {
            this.getScoreboard().forAllObjectives(arg2_m4625af87ca218a5f[local5_2_m4625af87ca218a5f], arg0_m4625af87ca218a5f, ScoreAccess::increment);
         }
      }
   }

   @Override
   public Either<Player.BedSleepingProblem, Unit> startSleepInBed(BlockPos arg0_m4d4b4f16b95d5a07) {
      Direction local2_1_m4d4b4f16b95d5a07 = this.level().getBlockState(arg0_m4d4b4f16b95d5a07).getValue(HorizontalDirectionalBlock.FACING);
      if (this.isSleeping() || !this.isAlive()) {
         return Either.left(Player.BedSleepingProblem.OTHER_PROBLEM);
      }

      if (!this.level().dimensionType().natural()) {
         return Either.left(Player.BedSleepingProblem.NOT_POSSIBLE_HERE);
      }

      if (!this.bedInRange(arg0_m4d4b4f16b95d5a07, local2_1_m4d4b4f16b95d5a07)) {
         return Either.left(Player.BedSleepingProblem.TOO_FAR_AWAY);
      }

      if (this.bedBlocked(arg0_m4d4b4f16b95d5a07, local2_1_m4d4b4f16b95d5a07)) {
         return Either.left(Player.BedSleepingProblem.OBSTRUCTED);
      }

      this.setRespawnPosition(this.level().dimension(), arg0_m4d4b4f16b95d5a07, this.getYRot(), false, true);
      if (this.level().isDay()) {
         return Either.left(Player.BedSleepingProblem.NOT_POSSIBLE_NOW);
      }

      if (!this.isCreative()) {
         double local3_8_m4d4b4f16b95d5a07 = 8.0;
         double local5_9_m4d4b4f16b95d5a07 = 5.0;
         Vec3 local7_10_m4d4b4f16b95d5a07 = Vec3.atBottomCenterOf(arg0_m4d4b4f16b95d5a07);
         List<Monster> local8_11_m4d4b4f16b95d5a07 = this.level()
            .getEntitiesOfClass(
               Monster.class,
               new AABB(
                  local7_10_m4d4b4f16b95d5a07.x() - 8.0,
                  local7_10_m4d4b4f16b95d5a07.y() - 5.0,
                  local7_10_m4d4b4f16b95d5a07.z() - 8.0,
                  local7_10_m4d4b4f16b95d5a07.x() + 8.0,
                  local7_10_m4d4b4f16b95d5a07.y() + 5.0,
                  local7_10_m4d4b4f16b95d5a07.z() + 8.0
               ),
               arg0_md1642f3e544da98c -> arg0_md1642f3e544da98c.isPreventingPlayerRest(this.serverLevel(), this)
            );
         if (!local8_11_m4d4b4f16b95d5a07.isEmpty()) {
            return Either.left(Player.BedSleepingProblem.NOT_SAFE);
         }
      }

      Either<Player.BedSleepingProblem, Unit> local3_13_m4d4b4f16b95d5a07 = super.startSleepInBed(arg0_m4d4b4f16b95d5a07).ifRight(arg0_md0cfb88e4bf3d7d3 -> {
         this.awardStat(Stats.SLEEP_IN_BED);
         CriteriaTriggers.SLEPT_IN_BED.trigger(this);
      });
      if (!this.serverLevel().canSleepThroughNights()) {
         this.displayClientMessage(Component.translatable("sleep.not_possible"), true);
      }

      ((ServerLevel)this.level()).updateSleepingPlayerList();
      return local3_13_m4d4b4f16b95d5a07;
   }

   public long registerAndUpdateEnderPearlTicket(ThrownEnderpearl arg0_m1c79a36ff314f71d) {
      if (arg0_m1c79a36ff314f71d.level() instanceof ServerLevel local2_1_m1c79a36ff314f71d) {
         ChunkPos local3_2_m1c79a36ff314f71d = arg0_m1c79a36ff314f71d.chunkPosition();
         this.registerEnderPearl(arg0_m1c79a36ff314f71d);
         local2_1_m1c79a36ff314f71d.resetEmptyTime();
         return placeEnderPearlTicket(local2_1_m1c79a36ff314f71d, local3_2_m1c79a36ff314f71d) - 1L;
      } else {
         return 0L;
      }
   }

   @Override
   public void resetFallDistance() {
      if (this.getHealth() > 0.0F && this.startingToFallPosition != null) {
         CriteriaTriggers.FALL_FROM_HEIGHT.trigger(this, this.startingToFallPosition);
      }

      this.startingToFallPosition = null;
      super.resetFallDistance();
   }

   public void lookAt(EntityAnchorArgument.Anchor arg0_m285b0c377d5a00cf, Entity arg1_m285b0c377d5a00cf, EntityAnchorArgument.Anchor arg2_m285b0c377d5a00cf) {
      Vec3 local4_1_m285b0c377d5a00cf = arg2_m285b0c377d5a00cf.apply(arg1_m285b0c377d5a00cf);
      super.lookAt(arg0_m285b0c377d5a00cf, local4_1_m285b0c377d5a00cf);
      this.connection.send(new ClientboundPlayerLookAtPacket(arg0_m285b0c377d5a00cf, arg1_m285b0c377d5a00cf, arg2_m285b0c377d5a00cf));
   }

   private void checkRidingStatistics(double arg0_m2f8dfb2c8c40262e, double arg1_m2f8dfb2c8c40262e, double arg2_m2f8dfb2c8c40262e) {
      if (this.isPassenger() && !didNotMove(arg0_m2f8dfb2c8c40262e, arg1_m2f8dfb2c8c40262e, arg2_m2f8dfb2c8c40262e)) {
         int local7_1_m2f8dfb2c8c40262e = Math.round(
            (float)Math.sqrt(
                  arg0_m2f8dfb2c8c40262e * arg0_m2f8dfb2c8c40262e
                     + arg1_m2f8dfb2c8c40262e * arg1_m2f8dfb2c8c40262e
                     + arg2_m2f8dfb2c8c40262e * arg2_m2f8dfb2c8c40262e
               )
               * 100.0F
         );
         Entity local8_2_m2f8dfb2c8c40262e = this.getVehicle();
         if (local8_2_m2f8dfb2c8c40262e instanceof AbstractMinecart) {
            this.awardStat(Stats.MINECART_ONE_CM, local7_1_m2f8dfb2c8c40262e);
         } else if (local8_2_m2f8dfb2c8c40262e instanceof AbstractBoat) {
            this.awardStat(Stats.BOAT_ONE_CM, local7_1_m2f8dfb2c8c40262e);
         } else if (local8_2_m2f8dfb2c8c40262e instanceof Pig) {
            this.awardStat(Stats.PIG_ONE_CM, local7_1_m2f8dfb2c8c40262e);
         } else if (local8_2_m2f8dfb2c8c40262e instanceof AbstractHorse) {
            this.awardStat(Stats.HORSE_ONE_CM, local7_1_m2f8dfb2c8c40262e);
         } else if (local8_2_m2f8dfb2c8c40262e instanceof Strider) {
            this.awardStat(Stats.STRIDER_ONE_CM, local7_1_m2f8dfb2c8c40262e);
         }
      }
   }

   public Entity getCamera() {
      return this.camera == null ? this : this.camera;
   }

   public void setChatSession(RemoteChatSession arg0_m0e5700279114f9f4) {
      this.chatSession = arg0_m0e5700279114f9f4;
   }

   @Override
   public void onEnchantmentPerformed(ItemStack arg0_m60429cb477b318ce, int arg1_m60429cb477b318ce) {
      super.onEnchantmentPerformed(arg0_m60429cb477b318ce, arg1_m60429cb477b318ce);
      this.lastSentExp = -1;
   }

   public long getLastActionTime() {
      return this.lastActionTime;
   }

   private static Optional<ServerPlayer.RespawnPosAngle> findRespawnAndUseSpawnBlock(
      ServerLevel arg0_m10db9c270c80ae46,
      BlockPos arg1_m10db9c270c80ae46,
      float arg2_m10db9c270c80ae46,
      boolean arg3_m10db9c270c80ae46,
      boolean arg4_m10db9c270c80ae46
   ) {
      BlockState local5_1_m10db9c270c80ae46 = arg0_m10db9c270c80ae46.getBlockState(arg1_m10db9c270c80ae46);
      Block local6_2_m10db9c270c80ae46 = local5_1_m10db9c270c80ae46.getBlock();
      if (local6_2_m10db9c270c80ae46 instanceof RespawnAnchorBlock
         && (arg3_m10db9c270c80ae46 || local5_1_m10db9c270c80ae46.getValue(RespawnAnchorBlock.CHARGE) > 0)
         && RespawnAnchorBlock.canSetSpawn(arg0_m10db9c270c80ae46)) {
         Optional<Vec3> local7_4_m10db9c270c80ae46 = RespawnAnchorBlock.findStandUpPosition(EntityType.PLAYER, arg0_m10db9c270c80ae46, arg1_m10db9c270c80ae46);
         if (!arg3_m10db9c270c80ae46 && arg4_m10db9c270c80ae46 && local7_4_m10db9c270c80ae46.isPresent()) {
            arg0_m10db9c270c80ae46.setBlock(
               arg1_m10db9c270c80ae46,
               local5_1_m10db9c270c80ae46.setValue(RespawnAnchorBlock.CHARGE, local5_1_m10db9c270c80ae46.getValue(RespawnAnchorBlock.CHARGE) - 1),
               3
            );
         }

         return local7_4_m10db9c270c80ae46.map(arg1_m467b74eae5735683 -> ServerPlayer.RespawnPosAngle.of(arg1_m467b74eae5735683, arg1_m10db9c270c80ae46));
      } else {
         if (local6_2_m10db9c270c80ae46 instanceof BedBlock && BedBlock.canSetSpawn(arg0_m10db9c270c80ae46)) {
            return BedBlock.findStandUpPosition(
                  EntityType.PLAYER,
                  arg0_m10db9c270c80ae46,
                  arg1_m10db9c270c80ae46,
                  local5_1_m10db9c270c80ae46.getValue(BedBlock.FACING),
                  arg2_m10db9c270c80ae46
               )
               .map(arg1_m5b2aad0cffb7f753 -> ServerPlayer.RespawnPosAngle.of(arg1_m5b2aad0cffb7f753, arg1_m10db9c270c80ae46));
         }

         if (!arg3_m10db9c270c80ae46) {
            return Optional.empty();
         }

         boolean local7_9_m10db9c270c80ae46 = local6_2_m10db9c270c80ae46.isPossibleToRespawnInThis(local5_1_m10db9c270c80ae46);
         BlockState local8_10_m10db9c270c80ae46 = arg0_m10db9c270c80ae46.getBlockState(arg1_m10db9c270c80ae46.above());
         boolean local9_11_m10db9c270c80ae46 = local8_10_m10db9c270c80ae46.getBlock().isPossibleToRespawnInThis(local8_10_m10db9c270c80ae46);
         return local7_9_m10db9c270c80ae46 && local9_11_m10db9c270c80ae46
            ? Optional.of(
               new ServerPlayer.RespawnPosAngle(
                  new Vec3(arg1_m10db9c270c80ae46.getX() + 0.5, arg1_m10db9c270c80ae46.getY() + 0.1, arg1_m10db9c270c80ae46.getZ() + 0.5),
                  arg2_m10db9c270c80ae46
               )
            )
            : Optional.empty();
      }
   }

   public Input getLastClientInput() {
      return this.lastClientInput;
   }

   record RespawnPosAngle(Vec3 position, float yaw) {
      private static float calculateLookAtYaw(Vec3 arg0_m98280fd8501a01c4, BlockPos arg1_m98280fd8501a01c4) {
         Vec3 local2_1_m98280fd8501a01c4 = Vec3.atBottomCenterOf(arg1_m98280fd8501a01c4).subtract(arg0_m98280fd8501a01c4).normalize();
         return (float)Mth.wrapDegrees(Mth.atan2(local2_1_m98280fd8501a01c4.z, local2_1_m98280fd8501a01c4.x) * 180.0 / (float) Math.PI - 90.0);
      }

      public static ServerPlayer.RespawnPosAngle of(Vec3 arg0_me3ed67b0b9f418ce, BlockPos arg1_me3ed67b0b9f418ce) {
         return new ServerPlayer.RespawnPosAngle(arg0_me3ed67b0b9f418ce, calculateLookAtYaw(arg0_me3ed67b0b9f418ce, arg1_me3ed67b0b9f418ce));
      }
   }
}
