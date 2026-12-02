package net.minecraft.server.network;

import com.google.common.collect.Lists;
import com.google.common.primitives.Floats;
import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.net.SocketAddress;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.commands.CommandSigningContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ArgumentSignatures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.TickablePacketListener;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.LastSeenMessages;
import net.minecraft.network.chat.LastSeenMessagesValidator;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.MessageSignatureCache;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.network.chat.RemoteChatSession;
import net.minecraft.network.chat.SignableCommand;
import net.minecraft.network.chat.SignedMessageBody;
import net.minecraft.network.chat.SignedMessageChain;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketUtils;
import net.minecraft.network.protocol.common.ServerboundClientInformationPacket;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.game.ClientboundBlockChangedAckPacket;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundCommandSuggestionsPacket;
import net.minecraft.network.protocol.game.ClientboundDisguisedChatPacket;
import net.minecraft.network.protocol.game.ClientboundMoveVehiclePacket;
import net.minecraft.network.protocol.game.ClientboundPlaceGhostRecipePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerChatPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket;
import net.minecraft.network.protocol.game.ClientboundStartConfigurationPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ClientboundTagQueryPacket;
import net.minecraft.network.protocol.game.ServerGamePacketListener;
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import net.minecraft.network.protocol.game.ServerboundBlockEntityTagQueryPacket;
import net.minecraft.network.protocol.game.ServerboundChangeDifficultyPacket;
import net.minecraft.network.protocol.game.ServerboundChatAckPacket;
import net.minecraft.network.protocol.game.ServerboundChatCommandPacket;
import net.minecraft.network.protocol.game.ServerboundChatCommandSignedPacket;
import net.minecraft.network.protocol.game.ServerboundChatPacket;
import net.minecraft.network.protocol.game.ServerboundChatSessionUpdatePacket;
import net.minecraft.network.protocol.game.ServerboundChunkBatchReceivedPacket;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.network.protocol.game.ServerboundClientTickEndPacket;
import net.minecraft.network.protocol.game.ServerboundCommandSuggestionPacket;
import net.minecraft.network.protocol.game.ServerboundConfigurationAcknowledgedPacket;
import net.minecraft.network.protocol.game.ServerboundContainerButtonClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.network.protocol.game.ServerboundContainerSlotStateChangedPacket;
import net.minecraft.network.protocol.game.ServerboundDebugSampleSubscriptionPacket;
import net.minecraft.network.protocol.game.ServerboundEditBookPacket;
import net.minecraft.network.protocol.game.ServerboundEntityTagQueryPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundJigsawGeneratePacket;
import net.minecraft.network.protocol.game.ServerboundLockDifficultyPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundMoveVehiclePacket;
import net.minecraft.network.protocol.game.ServerboundPaddleBoatPacket;
import net.minecraft.network.protocol.game.ServerboundPickItemFromBlockPacket;
import net.minecraft.network.protocol.game.ServerboundPickItemFromEntityPacket;
import net.minecraft.network.protocol.game.ServerboundPlaceRecipePacket;
import net.minecraft.network.protocol.game.ServerboundPlayerAbilitiesPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.network.protocol.game.ServerboundRecipeBookChangeSettingsPacket;
import net.minecraft.network.protocol.game.ServerboundRecipeBookSeenRecipePacket;
import net.minecraft.network.protocol.game.ServerboundRenameItemPacket;
import net.minecraft.network.protocol.game.ServerboundSeenAdvancementsPacket;
import net.minecraft.network.protocol.game.ServerboundSelectBundleItemPacket;
import net.minecraft.network.protocol.game.ServerboundSelectTradePacket;
import net.minecraft.network.protocol.game.ServerboundSetBeaconPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundSetCommandBlockPacket;
import net.minecraft.network.protocol.game.ServerboundSetCommandMinecartPacket;
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.network.protocol.game.ServerboundSetJigsawBlockPacket;
import net.minecraft.network.protocol.game.ServerboundSetStructureBlockPacket;
import net.minecraft.network.protocol.game.ServerboundSignUpdatePacket;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.network.protocol.game.ServerboundTeleportToEntityPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.network.protocol.ping.ClientboundPongResponsePacket;
import net.minecraft.network.protocol.ping.ServerboundPingRequestPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.FutureChain;
import net.minecraft.util.Mth;
import net.minecraft.util.SignatureValidator;
import net.minecraft.util.StringUtil;
import net.minecraft.util.TickThrottler;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.ChatVisiblity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.entity.player.ProfilePublicKey;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.vehicle.AbstractBoat;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.BeaconMenu;
import net.minecraft.world.inventory.CrafterMenu;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WritableBookContent;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.BaseCommandBlock;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CommandBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.CommandBlockEntity;
import net.minecraft.world.level.block.entity.CrafterBlockEntity;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.slf4j.Logger;
import net.minecraft.network.protocol.configuration.ConfigurationProtocols;

public class ServerGamePacketListenerImpl
   extends ServerCommonPacketListenerImpl
   implements ServerPlayerConnection,
   ServerGamePacketListener,
   TickablePacketListener {
   static final Logger LOGGER = LogUtils.getLogger();
   private static final int NO_BLOCK_UPDATES_TO_ACK = -1;
   private static final int TRACKED_MESSAGE_DISCONNECT_THRESHOLD = 4096;
   private static final int MAXIMUM_FLYING_TICKS = 80;
   private static final Component CHAT_VALIDATION_FAILED = Component.translatable("multiplayer.disconnect.chat_validation_failed");
   private static final Component INVALID_COMMAND_SIGNATURE = Component.translatable("chat.disabled.invalid_command_signature").withStyle(ChatFormatting.RED);
   private static final int MAX_COMMAND_SUGGESTIONS = 1000;
   public ServerPlayer player;
   public final PlayerChunkSender chunkSender;
   private int tickCount;
   private int ackBlockChangesUpTo = -1;
   private final TickThrottler chatSpamThrottler = new TickThrottler(20, 200);
   private final TickThrottler dropSpamThrottler = new TickThrottler(20, 1480);
   private double firstGoodX;
   private double firstGoodY;
   private double firstGoodZ;
   private double lastGoodX;
   private double lastGoodY;
   private double lastGoodZ;
   @Nullable
   private Entity lastVehicle;
   private double vehicleFirstGoodX;
   private double vehicleFirstGoodY;
   private double vehicleFirstGoodZ;
   private double vehicleLastGoodX;
   private double vehicleLastGoodY;
   private double vehicleLastGoodZ;
   @Nullable
   private Vec3 awaitingPositionFromClient;
   private int awaitingTeleport;
   private int awaitingTeleportTime;
   private boolean clientIsFloating;
   private int aboveGroundTickCount;
   private boolean clientVehicleIsFloating;
   private int aboveGroundVehicleTickCount;
   private int receivedMovePacketCount;
   private int knownMovePacketCount;
   private boolean receivedMovementThisTick;
   @Nullable
   private RemoteChatSession chatSession;
   private SignedMessageChain.Decoder signedMessageDecoder;
   private final LastSeenMessagesValidator lastSeenMessages = new LastSeenMessagesValidator(20);
   private final MessageSignatureCache messageSignatureCache = MessageSignatureCache.createDefault();
   private final FutureChain chatMessageChain;
   private boolean waitingForSwitchToConfig;

   @Override
   public void handleSetCarriedItem(ServerboundSetCarriedItemPacket arg0_m7d60888199e2a9e2) {
      PacketUtils.ensureRunningOnSameThread(arg0_m7d60888199e2a9e2, this, this.player.serverLevel());
      if (arg0_m7d60888199e2a9e2.getSlot() >= 0 && arg0_m7d60888199e2a9e2.getSlot() < Inventory.getSelectionSize()) {
         if (this.player.getInventory().selected != arg0_m7d60888199e2a9e2.getSlot() && this.player.getUsedItemHand() == InteractionHand.MAIN_HAND) {
            this.player.stopUsingItem();
         }

         this.player.getInventory().selected = arg0_m7d60888199e2a9e2.getSlot();
         this.player.resetLastActionTime();
      } else {
         LOGGER.warn("{} tried to set an invalid carried item", this.player.getName().getString());
      }
   }

   private void broadcastChatMessage(PlayerChatMessage arg0_m98c57d46840992d0) {
      this.server.getPlayerList().broadcastChatMessage(arg0_m98c57d46840992d0, this.player, ChatType.bind(ChatType.CHAT, this.player));
      this.detectRateSpam();
   }

   private boolean updateAwaitingTeleport() {
      if (this.awaitingPositionFromClient != null) {
         if (this.tickCount - this.awaitingTeleportTime > 20) {
            this.awaitingTeleportTime = this.tickCount;
            this.teleport(
               this.awaitingPositionFromClient.x,
               this.awaitingPositionFromClient.y,
               this.awaitingPositionFromClient.z,
               this.player.getYRot(),
               this.player.getXRot()
            );
         }

         return true;
      } else {
         this.awaitingTeleportTime = this.tickCount;
         return false;
      }
   }

   @Override
   public void handlePaddleBoat(ServerboundPaddleBoatPacket arg0_m487565d57b7904e3) {
      PacketUtils.ensureRunningOnSameThread(arg0_m487565d57b7904e3, this, this.player.serverLevel());
      if (this.player.getControlledVehicle() instanceof AbstractBoat local2_1_m487565d57b7904e3) {
         local2_1_m487565d57b7904e3.setPaddleState(arg0_m487565d57b7904e3.getLeft(), arg0_m487565d57b7904e3.getRight());
      }
   }

   @Override
   public void handleBlockEntityTagQuery(ServerboundBlockEntityTagQueryPacket arg0_m9485f18956df7673) {
      PacketUtils.ensureRunningOnSameThread(arg0_m9485f18956df7673, this, this.player.serverLevel());
      if (this.player.hasPermissions(2)) {
         BlockEntity local2_1_m9485f18956df7673 = this.player.level().getBlockEntity(arg0_m9485f18956df7673.getPos());
         CompoundTag local3_4_m9485f18956df7673 = local2_1_m9485f18956df7673 != null
            ? local2_1_m9485f18956df7673.saveWithoutMetadata(this.player.registryAccess())
            : null;
         this.player.connection.send(new ClientboundTagQueryPacket(arg0_m9485f18956df7673.getTransactionId(), local3_4_m9485f18956df7673));
      }
   }

   private static <S> SignedMessageChain.DecodeException createSignedArgumentMismatchException(
      String arg0_m734b86d4c0107a68, List<ArgumentSignatures.Entry> arg1_m734b86d4c0107a68, List<SignableCommand.Argument<S>> arg2_m734b86d4c0107a68
   ) {
      String local3_1_m734b86d4c0107a68 = arg1_m734b86d4c0107a68.stream().map(ArgumentSignatures.Entry::name).collect(Collectors.joining(", "));
      String local4_2_m734b86d4c0107a68 = arg2_m734b86d4c0107a68.stream().map(SignableCommand.Argument::name).collect(Collectors.joining(", "));
      LOGGER.error(
         "Signed command mismatch between server and client ('{}'): got [{}] from client, but expected [{}]",
         arg0_m734b86d4c0107a68,
         local3_1_m734b86d4c0107a68,
         local4_2_m734b86d4c0107a68
      );
      return new SignedMessageChain.DecodeException(INVALID_COMMAND_SIGNATURE);
   }

   private Optional<LastSeenMessages> unpackAndApplyLastSeen(LastSeenMessages.Update arg0_me4a3e4593dff4e08) {
      synchronized (this.lastSeenMessages) {
         Optional<LastSeenMessages> local3_2_me4a3e4593dff4e08 = this.lastSeenMessages.applyUpdate(arg0_me4a3e4593dff4e08);
         if (local3_2_me4a3e4593dff4e08.isEmpty()) {
            LOGGER.warn("Failed to validate message acknowledgements from {}", this.player.getName().getString());
            this.disconnect(CHAT_VALIDATION_FAILED);
         }

         return local3_2_me4a3e4593dff4e08;
      }
   }

   @Override
   public void handlePickItemFromEntity(ServerboundPickItemFromEntityPacket arg0_m280eb7973420d511) {
      ServerLevel local2_1_m280eb7973420d511 = this.player.serverLevel();
      PacketUtils.ensureRunningOnSameThread(arg0_m280eb7973420d511, this, local2_1_m280eb7973420d511);
      Entity local3_2_m280eb7973420d511 = local2_1_m280eb7973420d511.getEntity(arg0_m280eb7973420d511.id());
      if (local3_2_m280eb7973420d511 != null && this.player.canInteractWithEntity(local3_2_m280eb7973420d511, 3.0)) {
         ItemStack local4_3_m280eb7973420d511 = local3_2_m280eb7973420d511.getPickResult();
         if (local4_3_m280eb7973420d511 != null && !local4_3_m280eb7973420d511.isEmpty()) {
            this.tryPickItem(local4_3_m280eb7973420d511);
         }
      }
   }

   private <S> Map<String, PlayerChatMessage> collectUnsignedArguments(List<SignableCommand.Argument<S>> arg0_m663e2cc92b553a4f) throws SignedMessageChain.DecodeException {
      Map<String, PlayerChatMessage> local2_1_m663e2cc92b553a4f = new HashMap<>();

      for (SignableCommand.Argument<S> local4_3_m663e2cc92b553a4f : arg0_m663e2cc92b553a4f) {
         SignedMessageBody local5_4_m663e2cc92b553a4f = SignedMessageBody.unsigned(local4_3_m663e2cc92b553a4f.value());
         local2_1_m663e2cc92b553a4f.put(local4_3_m663e2cc92b553a4f.name(), this.signedMessageDecoder.unpack(null, local5_4_m663e2cc92b553a4f));
      }

      return local2_1_m663e2cc92b553a4f;
   }

   @Override
   public void handlePlayerInput(ServerboundPlayerInputPacket arg0_mc92a2732e48b4e96) {
      PacketUtils.ensureRunningOnSameThread(arg0_mc92a2732e48b4e96, this, this.player.serverLevel());
      this.player.setLastClientInput(arg0_mc92a2732e48b4e96.input());
   }

   @Override
   public void handleSetCommandBlock(ServerboundSetCommandBlockPacket arg0_mc4ee22a81581618a) {
      PacketUtils.ensureRunningOnSameThread(arg0_mc4ee22a81581618a, this, this.player.serverLevel());
      if (!this.server.isCommandBlockEnabled()) {
         this.player.sendSystemMessage(Component.translatable("advMode.notEnabled"));
      } else if (!this.player.canUseGameMasterBlocks()) {
         this.player.sendSystemMessage(Component.translatable("advMode.notAllowed"));
      } else {
         BaseCommandBlock local2_3_mc4ee22a81581618a = null;
         CommandBlockEntity local3_4_mc4ee22a81581618a = null;
         BlockPos local4_5_mc4ee22a81581618a = arg0_mc4ee22a81581618a.getPos();
         BlockEntity local5_6_mc4ee22a81581618a = this.player.level().getBlockEntity(local4_5_mc4ee22a81581618a);
         if (local5_6_mc4ee22a81581618a instanceof CommandBlockEntity) {
            local3_4_mc4ee22a81581618a = (CommandBlockEntity)local5_6_mc4ee22a81581618a;
            local2_3_mc4ee22a81581618a = local3_4_mc4ee22a81581618a.getCommandBlock();
         }

         String local6_8_mc4ee22a81581618a = arg0_mc4ee22a81581618a.getCommand();
         boolean local7_9_mc4ee22a81581618a = arg0_mc4ee22a81581618a.isTrackOutput();
         if (local2_3_mc4ee22a81581618a != null) {
            CommandBlockEntity.Mode local8_10_mc4ee22a81581618a = local3_4_mc4ee22a81581618a.getMode();
            BlockState local9_11_mc4ee22a81581618a = this.player.level().getBlockState(local4_5_mc4ee22a81581618a);
            Direction local10_12_mc4ee22a81581618a = local9_11_mc4ee22a81581618a.getValue(CommandBlock.FACING);

            BlockState local11_17_mc4ee22a81581618a = switch (arg0_mc4ee22a81581618a.getMode()) {
               case SEQUENCE -> Blocks.CHAIN_COMMAND_BLOCK.defaultBlockState();
               case AUTO -> Blocks.REPEATING_COMMAND_BLOCK.defaultBlockState();
               default -> Blocks.COMMAND_BLOCK.defaultBlockState();
            };
            BlockState local12_18_mc4ee22a81581618a = local11_17_mc4ee22a81581618a.setValue(CommandBlock.FACING, local10_12_mc4ee22a81581618a)
               .setValue(CommandBlock.CONDITIONAL, arg0_mc4ee22a81581618a.isConditional());
            if (local12_18_mc4ee22a81581618a != local9_11_mc4ee22a81581618a) {
               this.player.level().setBlock(local4_5_mc4ee22a81581618a, local12_18_mc4ee22a81581618a, 2);
               local5_6_mc4ee22a81581618a.setBlockState(local12_18_mc4ee22a81581618a);
               this.player.level().getChunkAt(local4_5_mc4ee22a81581618a).setBlockEntity(local5_6_mc4ee22a81581618a);
            }

            local2_3_mc4ee22a81581618a.setCommand(local6_8_mc4ee22a81581618a);
            local2_3_mc4ee22a81581618a.setTrackOutput(local7_9_mc4ee22a81581618a);
            if (!local7_9_mc4ee22a81581618a) {
               local2_3_mc4ee22a81581618a.setLastOutput(null);
            }

            local3_4_mc4ee22a81581618a.setAutomatic(arg0_mc4ee22a81581618a.isAutomatic());
            if (local8_10_mc4ee22a81581618a != arg0_mc4ee22a81581618a.getMode()) {
               local3_4_mc4ee22a81581618a.onModeSwitch();
            }

            local2_3_mc4ee22a81581618a.onUpdated();
            if (!StringUtil.isNullOrEmpty(local6_8_mc4ee22a81581618a)) {
               this.player.sendSystemMessage(Component.translatable("advMode.setCommand.success", local6_8_mc4ee22a81581618a));
            }
         }
      }
   }

   private void handleMessageDecodeFailure(SignedMessageChain.DecodeException arg0_mf8edca9e3e02e31d) {
      LOGGER.warn("Failed to update secure chat state for {}: '{}'", this.player.getGameProfile().getName(), arg0_mf8edca9e3e02e31d.getComponent().getString());
      this.player.sendSystemMessage(arg0_mf8edca9e3e02e31d.getComponent().copy().withStyle(ChatFormatting.RED));
   }

   @Override
   public void handleSetJigsawBlock(ServerboundSetJigsawBlockPacket arg0_m9d5ac07e8d674355) {
      PacketUtils.ensureRunningOnSameThread(arg0_m9d5ac07e8d674355, this, this.player.serverLevel());
      if (this.player.canUseGameMasterBlocks()) {
         BlockPos local2_1_m9d5ac07e8d674355 = arg0_m9d5ac07e8d674355.getPos();
         BlockState local3_2_m9d5ac07e8d674355 = this.player.level().getBlockState(local2_1_m9d5ac07e8d674355);
         if (this.player.level().getBlockEntity(local2_1_m9d5ac07e8d674355) instanceof JigsawBlockEntity local4_3_m9d5ac07e8d674355) {
            local4_3_m9d5ac07e8d674355.setName(arg0_m9d5ac07e8d674355.getName());
            local4_3_m9d5ac07e8d674355.setTarget(arg0_m9d5ac07e8d674355.getTarget());
            local4_3_m9d5ac07e8d674355.setPool(ResourceKey.create(Registries.TEMPLATE_POOL, arg0_m9d5ac07e8d674355.getPool()));
            local4_3_m9d5ac07e8d674355.setFinalState(arg0_m9d5ac07e8d674355.getFinalState());
            local4_3_m9d5ac07e8d674355.setJoint(arg0_m9d5ac07e8d674355.getJoint());
            local4_3_m9d5ac07e8d674355.setPlacementPriority(arg0_m9d5ac07e8d674355.getPlacementPriority());
            local4_3_m9d5ac07e8d674355.setSelectionPriority(arg0_m9d5ac07e8d674355.getSelectionPriority());
            local4_3_m9d5ac07e8d674355.setChanged();
            this.player.level().sendBlockUpdated(local2_1_m9d5ac07e8d674355, local3_2_m9d5ac07e8d674355, local3_2_m9d5ac07e8d674355, 3);
         }
      }
   }

   @Override
   public void handleMoveVehicle(ServerboundMoveVehiclePacket arg0_m0d2420a35ac4790c) {
      PacketUtils.ensureRunningOnSameThread(arg0_m0d2420a35ac4790c, this, this.player.serverLevel());
      if (containsInvalidValues(
         arg0_m0d2420a35ac4790c.position().x(),
         arg0_m0d2420a35ac4790c.position().y(),
         arg0_m0d2420a35ac4790c.position().z(),
         arg0_m0d2420a35ac4790c.yRot(),
         arg0_m0d2420a35ac4790c.xRot()
      )) {
         this.disconnect(Component.translatable("multiplayer.disconnect.invalid_vehicle_movement"));
      } else if (!this.updateAwaitingTeleport() && this.player.hasClientLoaded()) {
         Entity local2_2_m0d2420a35ac4790c = this.player.getRootVehicle();
         if (local2_2_m0d2420a35ac4790c != this.player
            && local2_2_m0d2420a35ac4790c.getControllingPassenger() == this.player
            && local2_2_m0d2420a35ac4790c == this.lastVehicle) {
            ServerLevel local3_3_m0d2420a35ac4790c = this.player.serverLevel();
            double local4_4_m0d2420a35ac4790c = local2_2_m0d2420a35ac4790c.getX();
            double local6_5_m0d2420a35ac4790c = local2_2_m0d2420a35ac4790c.getY();
            double local8_6_m0d2420a35ac4790c = local2_2_m0d2420a35ac4790c.getZ();
            double local10_7_m0d2420a35ac4790c = clampHorizontal(arg0_m0d2420a35ac4790c.position().x());
            double local12_8_m0d2420a35ac4790c = clampVertical(arg0_m0d2420a35ac4790c.position().y());
            double local14_9_m0d2420a35ac4790c = clampHorizontal(arg0_m0d2420a35ac4790c.position().z());
            float local16_10_m0d2420a35ac4790c = Mth.wrapDegrees(arg0_m0d2420a35ac4790c.yRot());
            float local17_11_m0d2420a35ac4790c = Mth.wrapDegrees(arg0_m0d2420a35ac4790c.xRot());
            double local18_12_m0d2420a35ac4790c = local10_7_m0d2420a35ac4790c - this.vehicleFirstGoodX;
            double local20_13_m0d2420a35ac4790c = local12_8_m0d2420a35ac4790c - this.vehicleFirstGoodY;
            double local22_14_m0d2420a35ac4790c = local14_9_m0d2420a35ac4790c - this.vehicleFirstGoodZ;
            double local24_15_m0d2420a35ac4790c = local2_2_m0d2420a35ac4790c.getDeltaMovement().lengthSqr();
            double local26_16_m0d2420a35ac4790c = local18_12_m0d2420a35ac4790c * local18_12_m0d2420a35ac4790c
               + local20_13_m0d2420a35ac4790c * local20_13_m0d2420a35ac4790c
               + local22_14_m0d2420a35ac4790c * local22_14_m0d2420a35ac4790c;
            if (local26_16_m0d2420a35ac4790c - local24_15_m0d2420a35ac4790c > 100.0 && !this.isSingleplayerOwner()) {
               LOGGER.warn(
                  "{} (vehicle of {}) moved too quickly! {},{},{}",
                  local2_2_m0d2420a35ac4790c.getName().getString(),
                  this.player.getName().getString(),
                  local18_12_m0d2420a35ac4790c,
                  local20_13_m0d2420a35ac4790c,
                  local22_14_m0d2420a35ac4790c
               );
               this.send(ClientboundMoveVehiclePacket.fromEntity(local2_2_m0d2420a35ac4790c));
               return;
            }

            boolean local28_18_m0d2420a35ac4790c = local3_3_m0d2420a35ac4790c.noCollision(
               local2_2_m0d2420a35ac4790c, local2_2_m0d2420a35ac4790c.getBoundingBox().deflate(0.0625)
            );
            local18_12_m0d2420a35ac4790c = local10_7_m0d2420a35ac4790c - this.vehicleLastGoodX;
            local20_13_m0d2420a35ac4790c = local12_8_m0d2420a35ac4790c - this.vehicleLastGoodY;
            local22_14_m0d2420a35ac4790c = local14_9_m0d2420a35ac4790c - this.vehicleLastGoodZ;
            boolean local29_19_m0d2420a35ac4790c = local2_2_m0d2420a35ac4790c.verticalCollisionBelow;
            if (local2_2_m0d2420a35ac4790c instanceof LivingEntity local30_20_m0d2420a35ac4790c && local30_20_m0d2420a35ac4790c.onClimbable()) {
               local30_20_m0d2420a35ac4790c.resetFallDistance();
            }

            local2_2_m0d2420a35ac4790c.move(
               MoverType.PLAYER, new Vec3(local18_12_m0d2420a35ac4790c, local20_13_m0d2420a35ac4790c, local22_14_m0d2420a35ac4790c)
            );
            local18_12_m0d2420a35ac4790c = local10_7_m0d2420a35ac4790c - local2_2_m0d2420a35ac4790c.getX();
            local20_13_m0d2420a35ac4790c = local12_8_m0d2420a35ac4790c - local2_2_m0d2420a35ac4790c.getY();
            if (local20_13_m0d2420a35ac4790c > -0.5 || local20_13_m0d2420a35ac4790c < 0.5) {
               local20_13_m0d2420a35ac4790c = 0.0;
            }

            local22_14_m0d2420a35ac4790c = local14_9_m0d2420a35ac4790c - local2_2_m0d2420a35ac4790c.getZ();
            local26_16_m0d2420a35ac4790c = local18_12_m0d2420a35ac4790c * local18_12_m0d2420a35ac4790c
               + local20_13_m0d2420a35ac4790c * local20_13_m0d2420a35ac4790c
               + local22_14_m0d2420a35ac4790c * local22_14_m0d2420a35ac4790c;
            boolean local30_24_m0d2420a35ac4790c = false;
            if (local26_16_m0d2420a35ac4790c > 0.0625) {
               local30_24_m0d2420a35ac4790c = true;
               LOGGER.warn(
                  "{} (vehicle of {}) moved wrongly! {}",
                  local2_2_m0d2420a35ac4790c.getName().getString(),
                  this.player.getName().getString(),
                  Math.sqrt(local26_16_m0d2420a35ac4790c)
               );
            }

            local2_2_m0d2420a35ac4790c.absMoveTo(
               local10_7_m0d2420a35ac4790c,
               local12_8_m0d2420a35ac4790c,
               local14_9_m0d2420a35ac4790c,
               local16_10_m0d2420a35ac4790c,
               local17_11_m0d2420a35ac4790c
            );
            boolean local31_26_m0d2420a35ac4790c = local3_3_m0d2420a35ac4790c.noCollision(
               local2_2_m0d2420a35ac4790c, local2_2_m0d2420a35ac4790c.getBoundingBox().deflate(0.0625)
            );
            if (local28_18_m0d2420a35ac4790c && (local30_24_m0d2420a35ac4790c || !local31_26_m0d2420a35ac4790c)) {
               local2_2_m0d2420a35ac4790c.absMoveTo(
                  local4_4_m0d2420a35ac4790c,
                  local6_5_m0d2420a35ac4790c,
                  local8_6_m0d2420a35ac4790c,
                  local16_10_m0d2420a35ac4790c,
                  local17_11_m0d2420a35ac4790c
               );
               this.send(ClientboundMoveVehiclePacket.fromEntity(local2_2_m0d2420a35ac4790c));
               return;
            }

            this.player.serverLevel().getChunkSource().move(this.player);
            local2_2_m0d2420a35ac4790c.recordMovementThroughBlocks(
               new Vec3(local4_4_m0d2420a35ac4790c, local6_5_m0d2420a35ac4790c, local8_6_m0d2420a35ac4790c), local2_2_m0d2420a35ac4790c.position()
            );
            Vec3 local32_29_m0d2420a35ac4790c = new Vec3(
               local2_2_m0d2420a35ac4790c.getX() - local4_4_m0d2420a35ac4790c,
               local2_2_m0d2420a35ac4790c.getY() - local6_5_m0d2420a35ac4790c,
               local2_2_m0d2420a35ac4790c.getZ() - local8_6_m0d2420a35ac4790c
            );
            this.handlePlayerKnownMovement(local32_29_m0d2420a35ac4790c);
            local2_2_m0d2420a35ac4790c.setOnGroundWithMovement(arg0_m0d2420a35ac4790c.onGround(), local32_29_m0d2420a35ac4790c);
            local2_2_m0d2420a35ac4790c.doCheckFallDamage(
               local32_29_m0d2420a35ac4790c.x, local32_29_m0d2420a35ac4790c.y, local32_29_m0d2420a35ac4790c.z, arg0_m0d2420a35ac4790c.onGround()
            );
            this.player.checkMovementStatistics(local32_29_m0d2420a35ac4790c.x, local32_29_m0d2420a35ac4790c.y, local32_29_m0d2420a35ac4790c.z);
            this.clientVehicleIsFloating = local20_13_m0d2420a35ac4790c >= -0.03125
               && !local29_19_m0d2420a35ac4790c
               && !this.server.isFlightAllowed()
               && !local2_2_m0d2420a35ac4790c.isNoGravity()
               && this.noBlocksAround(local2_2_m0d2420a35ac4790c);
            this.vehicleLastGoodX = local2_2_m0d2420a35ac4790c.getX();
            this.vehicleLastGoodY = local2_2_m0d2420a35ac4790c.getY();
            this.vehicleLastGoodZ = local2_2_m0d2420a35ac4790c.getZ();
         }
      }
   }

   public void addPendingMessage(PlayerChatMessage arg0_md96c6d128045f04d) {
      MessageSignature local2_1_md96c6d128045f04d = arg0_md96c6d128045f04d.signature();
      if (local2_1_md96c6d128045f04d != null) {
         this.messageSignatureCache.push(arg0_md96c6d128045f04d.signedBody(), arg0_md96c6d128045f04d.signature());
         int local3_3_md96c6d128045f04d;
         synchronized (this.lastSeenMessages) {
            this.lastSeenMessages.addPending(local2_1_md96c6d128045f04d);
            local3_3_md96c6d128045f04d = this.lastSeenMessages.trackedMessagesCount();
         }

         if (local3_3_md96c6d128045f04d > 4096) {
            this.disconnect(Component.translatable("multiplayer.disconnect.too_many_pending_chats"));
         }
      }
   }

   @Override
   public void handleRecipeBookSeenRecipePacket(ServerboundRecipeBookSeenRecipePacket arg0_m9a1975ef9802a13f) {
      PacketUtils.ensureRunningOnSameThread(arg0_m9a1975ef9802a13f, this, this.player.serverLevel());
      RecipeManager.ServerDisplayInfo local2_1_m9a1975ef9802a13f = this.server.getRecipeManager().getRecipeFromDisplay(arg0_m9a1975ef9802a13f.recipe());
      if (local2_1_m9a1975ef9802a13f != null) {
         this.player.getRecipeBook().removeHighlight(local2_1_m9a1975ef9802a13f.parent().id());
      }
   }

   private static boolean containsInvalidValues(
      double arg0_mde10ae00c7d6209b, double arg1_mde10ae00c7d6209b, double arg2_mde10ae00c7d6209b, float arg3_mde10ae00c7d6209b, float arg4_mde10ae00c7d6209b
   ) {
      return Double.isNaN(arg0_mde10ae00c7d6209b)
         || Double.isNaN(arg1_mde10ae00c7d6209b)
         || Double.isNaN(arg2_mde10ae00c7d6209b)
         || !Floats.isFinite(arg4_mde10ae00c7d6209b)
         || !Floats.isFinite(arg3_mde10ae00c7d6209b);
   }

   private int getMaximumFlyingTicks(Entity arg0_m5a45b1ec5627ab44) {
      double local2_1_m5a45b1ec5627ab44 = arg0_m5a45b1ec5627ab44.getGravity();
      if (local2_1_m5a45b1ec5627ab44 < 1.0E-5F) {
         return Integer.MAX_VALUE;
      }

      double local4_3_m5a45b1ec5627ab44 = 0.08 / local2_1_m5a45b1ec5627ab44;
      return Mth.ceil(80.0 * Math.max(local4_3_m5a45b1ec5627ab44, 1.0));
   }

   @Override
   public void handleEditBook(ServerboundEditBookPacket arg0_mda6a880d2129f7b2) {
      int local2_1_mda6a880d2129f7b2 = arg0_mda6a880d2129f7b2.slot();
      if (Inventory.isHotbarSlot(local2_1_mda6a880d2129f7b2) || local2_1_mda6a880d2129f7b2 == 40) {
         List<String> local3_3_mda6a880d2129f7b2 = Lists.newArrayList();
         Optional<String> local4_4_mda6a880d2129f7b2 = arg0_mda6a880d2129f7b2.title();
         local4_4_mda6a880d2129f7b2.ifPresent(local3_3_mda6a880d2129f7b2::add);
         local3_3_mda6a880d2129f7b2.addAll(arg0_mda6a880d2129f7b2.pages());
         Consumer<List<FilteredText>> local5_7_mda6a880d2129f7b2 = local4_4_mda6a880d2129f7b2.isPresent()
            ? arg1_mfcaaf3e1642196f9 -> this.signBook(
               arg1_mfcaaf3e1642196f9.get(0), arg1_mfcaaf3e1642196f9.subList(1, arg1_mfcaaf3e1642196f9.size()), local2_1_mda6a880d2129f7b2
            )
            : arg1_m347387ed527476ae -> this.updateBookContents(arg1_m347387ed527476ae, local2_1_mda6a880d2129f7b2);
         this.filterTextPacket(local3_3_mda6a880d2129f7b2).thenAcceptAsync(local5_7_mda6a880d2129f7b2, this.server);
      }
   }

   @Override
   public boolean shouldHandleMessage(Packet<?> arg0_m5c7a322a83942a38) {
      return super.shouldHandleMessage(arg0_m5c7a322a83942a38)
         ? true
         : this.waitingForSwitchToConfig && this.connection.isConnected() && arg0_m5c7a322a83942a38 instanceof ServerboundConfigurationAcknowledgedPacket;
   }

   @Override
   public void handleContainerSlotStateChanged(ServerboundContainerSlotStateChangedPacket arg0_m56ee493c0dd1967d) {
      PacketUtils.ensureRunningOnSameThread(arg0_m56ee493c0dd1967d, this, this.player.serverLevel());
      if (!this.player.isSpectator()
         && arg0_m56ee493c0dd1967d.containerId() == this.player.containerMenu.containerId
         && this.player.containerMenu instanceof CrafterMenu local2_1_m56ee493c0dd1967d
         && local2_1_m56ee493c0dd1967d.getContainer() instanceof CrafterBlockEntity local3_2_m56ee493c0dd1967d) {
         local3_2_m56ee493c0dd1967d.setSlotState(arg0_m56ee493c0dd1967d.slotId(), arg0_m56ee493c0dd1967d.newState());
      }
   }

   @Override
   public void handleSeenAdvancements(ServerboundSeenAdvancementsPacket arg0_m6753e4ed8c1226bc) {
      PacketUtils.ensureRunningOnSameThread(arg0_m6753e4ed8c1226bc, this, this.player.serverLevel());
      if (arg0_m6753e4ed8c1226bc.getAction() == ServerboundSeenAdvancementsPacket.Action.OPENED_TAB) {
         ResourceLocation local2_1_m6753e4ed8c1226bc = Objects.requireNonNull(arg0_m6753e4ed8c1226bc.getTab());
         AdvancementHolder local3_2_m6753e4ed8c1226bc = this.server.getAdvancements().get(local2_1_m6753e4ed8c1226bc);
         if (local3_2_m6753e4ed8c1226bc != null) {
            this.player.getAdvancements().setSelectedTab(local3_2_m6753e4ed8c1226bc);
         }
      }
   }

   @Override
   public void handlePlayerAbilities(ServerboundPlayerAbilitiesPacket arg0_m541556c8825cba9a) {
      PacketUtils.ensureRunningOnSameThread(arg0_m541556c8825cba9a, this, this.player.serverLevel());
      this.player.getAbilities().flying = arg0_m541556c8825cba9a.isFlying() && this.player.getAbilities().mayfly;
   }

   private boolean shouldCheckPlayerMovement(boolean arg0_m75cd78ca9aea578d) {
      if (this.isSingleplayerOwner()) {
         return false;
      }

      if (this.player.isChangingDimension()) {
         return false;
      }

      GameRules local2_3_m75cd78ca9aea578d = this.player.serverLevel().getGameRules();
      return local2_3_m75cd78ca9aea578d.getBoolean(GameRules.RULE_DISABLE_PLAYER_MOVEMENT_CHECK)
         ? false
         : !arg0_m75cd78ca9aea578d || !local2_3_m75cd78ca9aea578d.getBoolean(GameRules.RULE_DISABLE_ELYTRA_MOVEMENT_CHECK);
   }

   @Override
   public void handleRecipeBookChangeSettingsPacket(ServerboundRecipeBookChangeSettingsPacket arg0_me18e130a39a4f3e1) {
      PacketUtils.ensureRunningOnSameThread(arg0_me18e130a39a4f3e1, this, this.player.serverLevel());
      this.player.getRecipeBook().setBookSetting(arg0_me18e130a39a4f3e1.getBookType(), arg0_me18e130a39a4f3e1.isOpen(), arg0_me18e130a39a4f3e1.isFiltering());
   }

   public SocketAddress getRemoteAddress() {
      return this.connection.getRemoteAddress();
   }

   @Override
   public void handleBundleItemSelectedPacket(ServerboundSelectBundleItemPacket arg0_mf683055101f8df77) {
      this.player.containerMenu.setSelectedBundleItemIndex(arg0_mf683055101f8df77.slotId(), arg0_mf683055101f8df77.selectedItemIndex());
   }

   public void sendPlayerChatMessage(PlayerChatMessage arg0_m239cabc3f0dac22f, ChatType.Bound arg1_m239cabc3f0dac22f) {
      this.send(
         new ClientboundPlayerChatPacket(
            arg0_m239cabc3f0dac22f.link().sender(),
            arg0_m239cabc3f0dac22f.link().index(),
            arg0_m239cabc3f0dac22f.signature(),
            arg0_m239cabc3f0dac22f.signedBody().pack(this.messageSignatureCache),
            arg0_m239cabc3f0dac22f.unsignedContent(),
            arg0_m239cabc3f0dac22f.filterMask(),
            arg1_m239cabc3f0dac22f
         )
      );
      this.addPendingMessage(arg0_m239cabc3f0dac22f);
   }

   private static double clampVertical(double arg0_m6fc6da9891f6cfbc) {
      return Mth.clamp(arg0_m6fc6da9891f6cfbc, -2.0E7, 2.0E7);
   }

   @Override
   public void handleSignUpdate(ServerboundSignUpdatePacket arg0_mfeb5cd254c1d875a) {
      List<String> local2_1_mfeb5cd254c1d875a = Stream.of(arg0_mfeb5cd254c1d875a.getLines()).map(ChatFormatting::stripFormatting).collect(Collectors.toList());
      this.filterTextPacket(local2_1_mfeb5cd254c1d875a)
         .thenAcceptAsync(arg1_m3fc2ff85ce834b26 -> this.updateSignText(arg0_mfeb5cd254c1d875a, (List<FilteredText>)arg1_m3fc2ff85ce834b26), this.server);
   }

   @Override
   public void handleClientCommand(ServerboundClientCommandPacket arg0_mb05f42a5f2a9a32d) {
      PacketUtils.ensureRunningOnSameThread(arg0_mb05f42a5f2a9a32d, this, this.player.serverLevel());
      this.player.resetLastActionTime();
      ServerboundClientCommandPacket.Action local2_1_mb05f42a5f2a9a32d = arg0_mb05f42a5f2a9a32d.getAction();
      switch (local2_1_mb05f42a5f2a9a32d) {
         case PERFORM_RESPAWN:
            if (this.player.wonGame) {
               this.player.wonGame = false;
               this.player = this.server.getPlayerList().respawn(this.player, true, Entity.RemovalReason.CHANGED_DIMENSION);
               this.resetPosition();
               CriteriaTriggers.CHANGED_DIMENSION.trigger(this.player, Level.END, Level.OVERWORLD);
            } else {
               if (this.player.getHealth() > 0.0F) {
                  return;
               }

               this.player = this.server.getPlayerList().respawn(this.player, false, Entity.RemovalReason.KILLED);
               this.resetPosition();
               if (this.server.isHardcore()) {
                  this.player.setGameMode(GameType.SPECTATOR);
                  this.player.serverLevel().getGameRules().getRule(GameRules.RULE_SPECTATORSGENERATECHUNKS).set(false, this.server);
               }
            }
            break;
         case REQUEST_STATS:
            this.player.getStats().sendStats(this.player);
      }
   }

   @Override
   public void handleLockDifficulty(ServerboundLockDifficultyPacket arg0_m5d1ea1bd71f808cb) {
      PacketUtils.ensureRunningOnSameThread(arg0_m5d1ea1bd71f808cb, this, this.player.serverLevel());
      if (this.player.hasPermissions(2) || this.isSingleplayerOwner()) {
         this.server.setDifficultyLocked(arg0_m5d1ea1bd71f808cb.isLocked());
      }
   }

   @Override
   public void handleTeleportToEntityPacket(ServerboundTeleportToEntityPacket arg0_mea76deacfe5b9e8c) {
      PacketUtils.ensureRunningOnSameThread(arg0_mea76deacfe5b9e8c, this, this.player.serverLevel());
      if (this.player.isSpectator()) {
         for (ServerLevel local3_2_mea76deacfe5b9e8c : this.server.getAllLevels()) {
            Entity local4_3_mea76deacfe5b9e8c = arg0_mea76deacfe5b9e8c.getEntity(local3_2_mea76deacfe5b9e8c);
            if (local4_3_mea76deacfe5b9e8c != null) {
               this.player
                  .teleportTo(
                     local3_2_mea76deacfe5b9e8c,
                     local4_3_mea76deacfe5b9e8c.getX(),
                     local4_3_mea76deacfe5b9e8c.getY(),
                     local4_3_mea76deacfe5b9e8c.getZ(),
                     Set.of(),
                     local4_3_mea76deacfe5b9e8c.getYRot(),
                     local4_3_mea76deacfe5b9e8c.getXRot(),
                     true
                  );
               return;
            }
         }
      }
   }

   private CompletableFuture<FilteredText> filterTextPacket(String arg0_md13d5ebeb79c521c) {
      return this.filterTextPacket(arg0_md13d5ebeb79c521c, TextFilter::processStreamMessage);
   }

   @Override
   public void handleAcceptPlayerLoad(ServerboundPlayerLoadedPacket arg0_m5d67fb9b97191d7e) {
      PacketUtils.ensureRunningOnSameThread(arg0_m5d67fb9b97191d7e, this, this.player.serverLevel());
      this.player.setClientLoaded(true);
   }

   @Override
   public void handleAcceptTeleportPacket(ServerboundAcceptTeleportationPacket arg0_mfded0a72fe27c7e2) {
      PacketUtils.ensureRunningOnSameThread(arg0_mfded0a72fe27c7e2, this, this.player.serverLevel());
      if (arg0_mfded0a72fe27c7e2.getId() == this.awaitingTeleport) {
         if (this.awaitingPositionFromClient == null) {
            this.disconnect(Component.translatable("multiplayer.disconnect.invalid_player_movement"));
            return;
         }

         this.player
            .absMoveTo(
               this.awaitingPositionFromClient.x,
               this.awaitingPositionFromClient.y,
               this.awaitingPositionFromClient.z,
               this.player.getYRot(),
               this.player.getXRot()
            );
         this.lastGoodX = this.awaitingPositionFromClient.x;
         this.lastGoodY = this.awaitingPositionFromClient.y;
         this.lastGoodZ = this.awaitingPositionFromClient.z;
         this.player.hasChangedDimension();
         this.awaitingPositionFromClient = null;
      }
   }

   @Override
   public void handleChatSessionUpdate(ServerboundChatSessionUpdatePacket arg0_mb696d18d21719385) {
      PacketUtils.ensureRunningOnSameThread(arg0_mb696d18d21719385, this, this.player.serverLevel());
      RemoteChatSession.Data local2_1_mb696d18d21719385 = arg0_mb696d18d21719385.chatSession();
      ProfilePublicKey.Data local3_4_mb696d18d21719385 = this.chatSession != null ? this.chatSession.profilePublicKey().data() : null;
      ProfilePublicKey.Data local4_5_mb696d18d21719385 = local2_1_mb696d18d21719385.profilePublicKey();
      if (!Objects.equals(local3_4_mb696d18d21719385, local4_5_mb696d18d21719385)) {
         if (local3_4_mb696d18d21719385 != null && local4_5_mb696d18d21719385.expiresAt().isBefore(local3_4_mb696d18d21719385.expiresAt())) {
            this.disconnect(ProfilePublicKey.EXPIRED_PROFILE_PUBLIC_KEY);
         } else {
            try {
               SignatureValidator local5_7_mb696d18d21719385 = this.server.getProfileKeySignatureValidator();
               if (local5_7_mb696d18d21719385 == null) {
                  LOGGER.warn("Ignoring chat session from {} due to missing Services public key", this.player.getGameProfile().getName());
                  return;
               }

               this.resetPlayerChatState(local2_1_mb696d18d21719385.validate(this.player.getGameProfile(), local5_7_mb696d18d21719385));
            } catch (ProfilePublicKey.ValidationException local5_12_mb696d18d21719385) {
               LOGGER.error("Failed to validate profile key: {}", local5_12_mb696d18d21719385.getMessage());
               this.disconnect(local5_12_mb696d18d21719385.getComponent());
            }
         }
      }
   }

   public ServerGamePacketListenerImpl(
      MinecraftServer arg0_m8237dec3cac3e9cc,
      Connection arg1_m8237dec3cac3e9cc,
      ServerPlayer arg2_m8237dec3cac3e9cc,
      CommonListenerCookie arg3_m8237dec3cac3e9cc
   ) {
      super(arg0_m8237dec3cac3e9cc, arg1_m8237dec3cac3e9cc, arg3_m8237dec3cac3e9cc);
      this.chunkSender = new PlayerChunkSender(arg1_m8237dec3cac3e9cc.isMemoryConnection());
      this.player = arg2_m8237dec3cac3e9cc;
      arg2_m8237dec3cac3e9cc.connection = this;
      arg2_m8237dec3cac3e9cc.getTextFilter().join();
      this.signedMessageDecoder = SignedMessageChain.Decoder.unsigned(arg2_m8237dec3cac3e9cc.getUUID(), arg0_m8237dec3cac3e9cc::enforceSecureProfile);
      this.chatMessageChain = new FutureChain(arg0_m8237dec3cac3e9cc);
   }

   private PlayerChatMessage getSignedMessage(ServerboundChatPacket arg0_m3388381570657cc4, LastSeenMessages arg1_m3388381570657cc4) throws SignedMessageChain.DecodeException {
      SignedMessageBody local3_1_m3388381570657cc4 = new SignedMessageBody(
         arg0_m3388381570657cc4.message(), arg0_m3388381570657cc4.timeStamp(), arg0_m3388381570657cc4.salt(), arg1_m3388381570657cc4
      );
      return this.signedMessageDecoder.unpack(arg0_m3388381570657cc4.signature(), local3_1_m3388381570657cc4);
   }

   private void performUnsignedChatCommand(String arg0_mf807cf3a2ed0bac8) {
      ParseResults<CommandSourceStack> local2_1_mf807cf3a2ed0bac8 = this.parseCommand(arg0_mf807cf3a2ed0bac8);
      if (this.server.enforceSecureProfile() && SignableCommand.hasSignableArguments(local2_1_mf807cf3a2ed0bac8)) {
         LOGGER.error(
            "Received unsigned command packet from {}, but the command requires signable arguments: {}",
            this.player.getGameProfile().getName(),
            arg0_mf807cf3a2ed0bac8
         );
         this.player.sendSystemMessage(INVALID_COMMAND_SIGNATURE);
      } else {
         this.server.getCommands().performCommand(local2_1_mf807cf3a2ed0bac8, arg0_mf807cf3a2ed0bac8);
      }
   }

   @Override
   public void handleMovePlayer(ServerboundMovePlayerPacket arg0_mf9e3148323b37042) {
      PacketUtils.ensureRunningOnSameThread(arg0_mf9e3148323b37042, this, this.player.serverLevel());
      if (containsInvalidValues(
         arg0_mf9e3148323b37042.getX(0.0),
         arg0_mf9e3148323b37042.getY(0.0),
         arg0_mf9e3148323b37042.getZ(0.0),
         arg0_mf9e3148323b37042.getYRot(0.0F),
         arg0_mf9e3148323b37042.getXRot(0.0F)
      )) {
         this.disconnect(Component.translatable("multiplayer.disconnect.invalid_player_movement"));
      } else {
         ServerLevel local2_2_mf9e3148323b37042 = this.player.serverLevel();
         if (!this.player.wonGame) {
            if (this.tickCount == 0) {
               this.resetPosition();
            }

            if (!this.updateAwaitingTeleport() && this.player.hasClientLoaded()) {
               double local3_4_mf9e3148323b37042 = clampHorizontal(arg0_mf9e3148323b37042.getX(this.player.getX()));
               double local5_5_mf9e3148323b37042 = clampVertical(arg0_mf9e3148323b37042.getY(this.player.getY()));
               double local7_6_mf9e3148323b37042 = clampHorizontal(arg0_mf9e3148323b37042.getZ(this.player.getZ()));
               float local9_7_mf9e3148323b37042 = Mth.wrapDegrees(arg0_mf9e3148323b37042.getYRot(this.player.getYRot()));
               float local10_8_mf9e3148323b37042 = Mth.wrapDegrees(arg0_mf9e3148323b37042.getXRot(this.player.getXRot()));
               if (this.player.isPassenger()) {
                  this.player.absMoveTo(this.player.getX(), this.player.getY(), this.player.getZ(), local9_7_mf9e3148323b37042, local10_8_mf9e3148323b37042);
                  this.player.serverLevel().getChunkSource().move(this.player);
               } else {
                  double local11_10_mf9e3148323b37042 = this.player.getX();
                  double local13_11_mf9e3148323b37042 = this.player.getY();
                  double local15_12_mf9e3148323b37042 = this.player.getZ();
                  double local17_13_mf9e3148323b37042 = local3_4_mf9e3148323b37042 - this.firstGoodX;
                  double local19_14_mf9e3148323b37042 = local5_5_mf9e3148323b37042 - this.firstGoodY;
                  double local21_15_mf9e3148323b37042 = local7_6_mf9e3148323b37042 - this.firstGoodZ;
                  double local23_16_mf9e3148323b37042 = this.player.getDeltaMovement().lengthSqr();
                  double local25_17_mf9e3148323b37042 = local17_13_mf9e3148323b37042 * local17_13_mf9e3148323b37042
                     + local19_14_mf9e3148323b37042 * local19_14_mf9e3148323b37042
                     + local21_15_mf9e3148323b37042 * local21_15_mf9e3148323b37042;
                  if (this.player.isSleeping()) {
                     if (local25_17_mf9e3148323b37042 > 1.0) {
                        this.teleport(this.player.getX(), this.player.getY(), this.player.getZ(), local9_7_mf9e3148323b37042, local10_8_mf9e3148323b37042);
                     }
                  } else {
                     boolean local27_19_mf9e3148323b37042 = this.player.isFallFlying();
                     if (local2_2_mf9e3148323b37042.tickRateManager().runsNormally()) {
                        this.receivedMovePacketCount++;
                        int local28_20_mf9e3148323b37042 = this.receivedMovePacketCount - this.knownMovePacketCount;
                        if (local28_20_mf9e3148323b37042 > 5) {
                           LOGGER.debug(
                              "{} is sending move packets too frequently ({} packets since last tick)",
                              this.player.getName().getString(),
                              local28_20_mf9e3148323b37042
                           );
                           local28_20_mf9e3148323b37042 = 1;
                        }

                        if (this.shouldCheckPlayerMovement(local27_19_mf9e3148323b37042)) {
                           float local29_24_mf9e3148323b37042 = local27_19_mf9e3148323b37042 ? 300.0F : 100.0F;
                           if (local25_17_mf9e3148323b37042 - local23_16_mf9e3148323b37042 > local29_24_mf9e3148323b37042 * local28_20_mf9e3148323b37042) {
                              LOGGER.warn(
                                 "{} moved too quickly! {},{},{}",
                                 this.player.getName().getString(),
                                 local17_13_mf9e3148323b37042,
                                 local19_14_mf9e3148323b37042,
                                 local21_15_mf9e3148323b37042
                              );
                              this.teleport(this.player.getX(), this.player.getY(), this.player.getZ(), this.player.getYRot(), this.player.getXRot());
                              return;
                           }
                        }
                     }

                     AABB local28_26_mf9e3148323b37042 = this.player.getBoundingBox();
                     local17_13_mf9e3148323b37042 = local3_4_mf9e3148323b37042 - this.lastGoodX;
                     local19_14_mf9e3148323b37042 = local5_5_mf9e3148323b37042 - this.lastGoodY;
                     local21_15_mf9e3148323b37042 = local7_6_mf9e3148323b37042 - this.lastGoodZ;
                     boolean local29_29_mf9e3148323b37042 = local19_14_mf9e3148323b37042 > 0.0;
                     if (this.player.onGround() && !arg0_mf9e3148323b37042.isOnGround() && local29_29_mf9e3148323b37042) {
                        this.player.jumpFromGround();
                     }

                     boolean local30_31_mf9e3148323b37042 = this.player.verticalCollisionBelow;
                     this.player.move(MoverType.PLAYER, new Vec3(local17_13_mf9e3148323b37042, local19_14_mf9e3148323b37042, local21_15_mf9e3148323b37042));
                     local17_13_mf9e3148323b37042 = local3_4_mf9e3148323b37042 - this.player.getX();
                     local19_14_mf9e3148323b37042 = local5_5_mf9e3148323b37042 - this.player.getY();
                     if (local19_14_mf9e3148323b37042 > -0.5 || local19_14_mf9e3148323b37042 < 0.5) {
                        local19_14_mf9e3148323b37042 = 0.0;
                     }

                     local21_15_mf9e3148323b37042 = local7_6_mf9e3148323b37042 - this.player.getZ();
                     local25_17_mf9e3148323b37042 = local17_13_mf9e3148323b37042 * local17_13_mf9e3148323b37042
                        + local19_14_mf9e3148323b37042 * local19_14_mf9e3148323b37042
                        + local21_15_mf9e3148323b37042 * local21_15_mf9e3148323b37042;
                     boolean local31_34_mf9e3148323b37042 = false;
                     if (!this.player.isChangingDimension()
                        && local25_17_mf9e3148323b37042 > 0.0625
                        && !this.player.isSleeping()
                        && !this.player.gameMode.isCreative()
                        && this.player.gameMode.getGameModeForPlayer() != GameType.SPECTATOR) {
                        local31_34_mf9e3148323b37042 = true;
                        LOGGER.warn("{} moved wrongly!", this.player.getName().getString());
                     }

                     if (this.player.noPhysics
                        || this.player.isSleeping()
                        || (!local31_34_mf9e3148323b37042 || !local2_2_mf9e3148323b37042.noCollision(this.player, local28_26_mf9e3148323b37042))
                           && !this.isPlayerCollidingWithAnythingNew(
                              local2_2_mf9e3148323b37042,
                              local28_26_mf9e3148323b37042,
                              local3_4_mf9e3148323b37042,
                              local5_5_mf9e3148323b37042,
                              local7_6_mf9e3148323b37042
                           )) {
                        this.player
                           .absMoveTo(
                              local3_4_mf9e3148323b37042,
                              local5_5_mf9e3148323b37042,
                              local7_6_mf9e3148323b37042,
                              local9_7_mf9e3148323b37042,
                              local10_8_mf9e3148323b37042
                           );
                        boolean local32_38_mf9e3148323b37042 = this.player.isAutoSpinAttack();
                        this.clientIsFloating = local19_14_mf9e3148323b37042 >= -0.03125
                           && !local30_31_mf9e3148323b37042
                           && this.player.gameMode.getGameModeForPlayer() != GameType.SPECTATOR
                           && !this.server.isFlightAllowed()
                           && !this.player.getAbilities().mayfly
                           && !this.player.hasEffect(MobEffects.LEVITATION)
                           && !local27_19_mf9e3148323b37042
                           && !local32_38_mf9e3148323b37042
                           && this.noBlocksAround(this.player);
                        this.player.serverLevel().getChunkSource().move(this.player);
                        Vec3 local33_41_mf9e3148323b37042 = new Vec3(
                           this.player.getX() - local11_10_mf9e3148323b37042,
                           this.player.getY() - local13_11_mf9e3148323b37042,
                           this.player.getZ() - local15_12_mf9e3148323b37042
                        );
                        this.player
                           .setOnGroundWithMovement(
                              arg0_mf9e3148323b37042.isOnGround(), arg0_mf9e3148323b37042.horizontalCollision(), local33_41_mf9e3148323b37042
                           );
                        this.player
                           .doCheckFallDamage(
                              local33_41_mf9e3148323b37042.x,
                              local33_41_mf9e3148323b37042.y,
                              local33_41_mf9e3148323b37042.z,
                              arg0_mf9e3148323b37042.isOnGround()
                           );
                        this.player
                           .recordMovementThroughBlocks(
                              new Vec3(local11_10_mf9e3148323b37042, local13_11_mf9e3148323b37042, local15_12_mf9e3148323b37042), this.player.position()
                           );
                        this.handlePlayerKnownMovement(local33_41_mf9e3148323b37042);
                        if (local29_29_mf9e3148323b37042) {
                           this.player.resetFallDistance();
                        }

                        if (arg0_mf9e3148323b37042.isOnGround()
                           || this.player.hasLandedInLiquid()
                           || this.player.onClimbable()
                           || this.player.isSpectator()
                           || local27_19_mf9e3148323b37042
                           || local32_38_mf9e3148323b37042) {
                           this.player.tryResetCurrentImpulseContext();
                        }

                        this.player
                           .checkMovementStatistics(
                              this.player.getX() - local11_10_mf9e3148323b37042,
                              this.player.getY() - local13_11_mf9e3148323b37042,
                              this.player.getZ() - local15_12_mf9e3148323b37042
                           );
                        this.lastGoodX = this.player.getX();
                        this.lastGoodY = this.player.getY();
                        this.lastGoodZ = this.player.getZ();
                     } else {
                        this.teleport(
                           local11_10_mf9e3148323b37042,
                           local13_11_mf9e3148323b37042,
                           local15_12_mf9e3148323b37042,
                           local9_7_mf9e3148323b37042,
                           local10_8_mf9e3148323b37042
                        );
                        this.player
                           .doCheckFallDamage(
                              this.player.getX() - local11_10_mf9e3148323b37042,
                              this.player.getY() - local13_11_mf9e3148323b37042,
                              this.player.getZ() - local15_12_mf9e3148323b37042,
                              arg0_mf9e3148323b37042.isOnGround()
                           );
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public void handleJigsawGenerate(ServerboundJigsawGeneratePacket arg0_mc07f652b9dba164a) {
      PacketUtils.ensureRunningOnSameThread(arg0_mc07f652b9dba164a, this, this.player.serverLevel());
      if (this.player.canUseGameMasterBlocks()) {
         BlockPos local2_1_mc07f652b9dba164a = arg0_mc07f652b9dba164a.getPos();
         if (this.player.level().getBlockEntity(local2_1_mc07f652b9dba164a) instanceof JigsawBlockEntity local3_2_mc07f652b9dba164a) {
            local3_2_mc07f652b9dba164a.generate(this.player.serverLevel(), arg0_mc07f652b9dba164a.levels(), arg0_mc07f652b9dba164a.keepJigsaws());
         }
      }
   }

   @Override
   public void handleClientTickEnd(ServerboundClientTickEndPacket arg0_m319db964aa886a38) {
      PacketUtils.ensureRunningOnSameThread(arg0_m319db964aa886a38, this, this.player.serverLevel());
      if (!this.receivedMovementThisTick) {
         this.player.setKnownMovement(Vec3.ZERO);
      }

      this.receivedMovementThisTick = false;
   }

   private void tryPickItem(ItemStack arg0_m27294c675cfca1b3) {
      if (arg0_m27294c675cfca1b3.isItemEnabled(this.player.level().enabledFeatures())) {
         Inventory local2_1_m27294c675cfca1b3 = this.player.getInventory();
         int local3_2_m27294c675cfca1b3 = local2_1_m27294c675cfca1b3.findSlotMatchingItem(arg0_m27294c675cfca1b3);
         if (local3_2_m27294c675cfca1b3 != -1) {
            if (Inventory.isHotbarSlot(local3_2_m27294c675cfca1b3)) {
               local2_1_m27294c675cfca1b3.selected = local3_2_m27294c675cfca1b3;
            } else {
               local2_1_m27294c675cfca1b3.pickSlot(local3_2_m27294c675cfca1b3);
            }
         } else if (this.player.hasInfiniteMaterials()) {
            local2_1_m27294c675cfca1b3.addAndPickItem(arg0_m27294c675cfca1b3);
         }

         this.player.connection.send(new ClientboundSetHeldSlotPacket(local2_1_m27294c675cfca1b3.selected));
         this.player.inventoryMenu.broadcastChanges();
      }
   }

   @Override
   public void handlePlayerCommand(ServerboundPlayerCommandPacket arg0_m0a8ab428cede80db) {
      PacketUtils.ensureRunningOnSameThread(arg0_m0a8ab428cede80db, this, this.player.serverLevel());
      if (this.player.hasClientLoaded()) {
         this.player.resetLastActionTime();
         switch (arg0_m0a8ab428cede80db.getAction()) {
            case PRESS_SHIFT_KEY:
               this.player.setShiftKeyDown(true);
               break;
            case RELEASE_SHIFT_KEY:
               this.player.setShiftKeyDown(false);
               break;
            case START_SPRINTING:
               this.player.setSprinting(true);
               break;
            case STOP_SPRINTING:
               this.player.setSprinting(false);
               break;
            case STOP_SLEEPING:
               if (this.player.isSleeping()) {
                  this.player.stopSleepInBed(false, true);
                  this.awaitingPositionFromClient = this.player.position();
               }
               break;
            case START_RIDING_JUMP:
               if (this.player.getControlledVehicle() instanceof PlayerRideableJumping local2_7_m0a8ab428cede80db) {
                  int local3_8_m0a8ab428cede80db = arg0_m0a8ab428cede80db.getData();
                  if (local2_7_m0a8ab428cede80db.canJump() && local3_8_m0a8ab428cede80db > 0) {
                     local2_7_m0a8ab428cede80db.handleStartJump(local3_8_m0a8ab428cede80db);
                  }
               }
               break;
            case STOP_RIDING_JUMP:
               if (this.player.getControlledVehicle() instanceof PlayerRideableJumping local2_11_m0a8ab428cede80db) {
                  local2_11_m0a8ab428cede80db.handleStopJump();
               }
               break;
            case OPEN_INVENTORY:
               if (this.player.getVehicle() instanceof HasCustomInventoryScreen local2_14_m0a8ab428cede80db) {
                  local2_14_m0a8ab428cede80db.openCustomInventoryScreen(this.player);
               }
               break;
            case START_FALL_FLYING:
               if (!this.player.tryToStartFallFlying()) {
                  this.player.stopFallFlying();
               }
               break;
            default:
               throw new IllegalArgumentException("Invalid client command!");
         }
      }
   }

   private void handlePlayerKnownMovement(Vec3 arg0_mf998736c6623c181) {
      if (arg0_mf998736c6623c181.lengthSqr() > 1.0E-5F) {
         this.player.resetLastActionTime();
      }

      this.player.setKnownMovement(arg0_mf998736c6623c181);
      this.receivedMovementThisTick = true;
   }

   @Override
   public void handleConfigurationAcknowledged(ServerboundConfigurationAcknowledgedPacket arg0_m7e7145777badff49) {
      if (!this.waitingForSwitchToConfig) {
         throw new IllegalStateException("Client acknowledged config, but none was requested");
      }

      this.connection
         .setupInboundProtocol(
            net.minecraft.network.protocol.configuration.ConfigurationProtocols.SERVERBOUND,
            new ServerConfigurationPacketListenerImpl(this.server, this.connection, this.createCookie(this.player.clientInformation()))
         );
   }

   @Override
   public void handleContainerClose(ServerboundContainerClosePacket arg0_m3781929203ee9887) {
      PacketUtils.ensureRunningOnSameThread(arg0_m3781929203ee9887, this, this.player.serverLevel());
      this.player.doCloseContainer();
   }

   private void performSignedChatCommand(ServerboundChatCommandSignedPacket arg0_m1d345315a3a101cb, LastSeenMessages arg1_m1d345315a3a101cb) {
      ParseResults<CommandSourceStack> local3_1_m1d345315a3a101cb = this.parseCommand(arg0_m1d345315a3a101cb.command());

      Map<String, PlayerChatMessage> local4_2_m1d345315a3a101cb;
      try {
         local4_2_m1d345315a3a101cb = this.collectSignedArguments(
            arg0_m1d345315a3a101cb, SignableCommand.of(local3_1_m1d345315a3a101cb), arg1_m1d345315a3a101cb
         );
      } catch (SignedMessageChain.DecodeException local5_4_m1d345315a3a101cb) {
         this.handleMessageDecodeFailure(local5_4_m1d345315a3a101cb);
         return;
      }

      CommandSigningContext local5_6_m1d345315a3a101cb = new CommandSigningContext.SignedArguments(local4_2_m1d345315a3a101cb);
      local3_1_m1d345315a3a101cb = Commands.mapSource(
         local3_1_m1d345315a3a101cb, arg1_mce7f40d467181611 -> arg1_mce7f40d467181611.withSigningContext(local5_6_m1d345315a3a101cb, this.chatMessageChain)
      );
      this.server.getCommands().performCommand(local3_1_m1d345315a3a101cb, arg0_m1d345315a3a101cb.command());
   }

   @Override
   public void handlePickItemFromBlock(ServerboundPickItemFromBlockPacket arg0_m855e041af04405a4) {
      ServerLevel local2_1_m855e041af04405a4 = this.player.serverLevel();
      PacketUtils.ensureRunningOnSameThread(arg0_m855e041af04405a4, this, local2_1_m855e041af04405a4);
      BlockPos local3_2_m855e041af04405a4 = arg0_m855e041af04405a4.pos();
      if (this.player.canInteractWithBlock(local3_2_m855e041af04405a4, 1.0) && local2_1_m855e041af04405a4.isLoaded(local3_2_m855e041af04405a4)) {
         BlockState local4_3_m855e041af04405a4 = local2_1_m855e041af04405a4.getBlockState(local3_2_m855e041af04405a4);
         boolean local5_6_m855e041af04405a4 = this.player.hasInfiniteMaterials() && arg0_m855e041af04405a4.includeData();
         ItemStack local6_7_m855e041af04405a4 = local4_3_m855e041af04405a4.getCloneItemStack(
            local2_1_m855e041af04405a4, local3_2_m855e041af04405a4, local5_6_m855e041af04405a4
         );
         if (!local6_7_m855e041af04405a4.isEmpty()) {
            if (local5_6_m855e041af04405a4) {
               addBlockDataToItem(local4_3_m855e041af04405a4, local2_1_m855e041af04405a4, local3_2_m855e041af04405a4, local6_7_m855e041af04405a4);
            }

            this.tryPickItem(local6_7_m855e041af04405a4);
         }
      }
   }

   @Override
   public void handlePingRequest(ServerboundPingRequestPacket arg0_m852e10ce815414fb) {
      this.connection.send(new ClientboundPongResponsePacket(arg0_m852e10ce815414fb.getTime()));
   }

   private ParseResults<CommandSourceStack> parseCommand(String arg0_m3e5488d2075b4bca) {
      CommandDispatcher<CommandSourceStack> local2_1_m3e5488d2075b4bca = this.server.getCommands().getDispatcher();
      return local2_1_m3e5488d2075b4bca.parse(arg0_m3e5488d2075b4bca, this.player.createCommandSourceStack());
   }

   @Override
   public void handleUseItemOn(ServerboundUseItemOnPacket arg0_mcdddd995538f6f7e) {
      PacketUtils.ensureRunningOnSameThread(arg0_mcdddd995538f6f7e, this, this.player.serverLevel());
      if (this.player.hasClientLoaded()) {
         this.player.connection.ackBlockChangesUpTo(arg0_mcdddd995538f6f7e.getSequence());
         ServerLevel local2_1_mcdddd995538f6f7e = this.player.serverLevel();
         InteractionHand local3_2_mcdddd995538f6f7e = arg0_mcdddd995538f6f7e.getHand();
         ItemStack local4_3_mcdddd995538f6f7e = this.player.getItemInHand(local3_2_mcdddd995538f6f7e);
         if (local4_3_mcdddd995538f6f7e.isItemEnabled(local2_1_mcdddd995538f6f7e.enabledFeatures())) {
            BlockHitResult local5_4_mcdddd995538f6f7e = arg0_mcdddd995538f6f7e.getHitResult();
            Vec3 local6_5_mcdddd995538f6f7e = local5_4_mcdddd995538f6f7e.getLocation();
            BlockPos local7_6_mcdddd995538f6f7e = local5_4_mcdddd995538f6f7e.getBlockPos();
            if (this.player.canInteractWithBlock(local7_6_mcdddd995538f6f7e, 1.0)) {
               Vec3 local8_7_mcdddd995538f6f7e = local6_5_mcdddd995538f6f7e.subtract(Vec3.atCenterOf(local7_6_mcdddd995538f6f7e));
               double local9_8_mcdddd995538f6f7e = 1.0000001;
               if (Math.abs(local8_7_mcdddd995538f6f7e.x()) < 1.0000001
                  && Math.abs(local8_7_mcdddd995538f6f7e.y()) < 1.0000001
                  && Math.abs(local8_7_mcdddd995538f6f7e.z()) < 1.0000001) {
                  Direction local11_9_mcdddd995538f6f7e = local5_4_mcdddd995538f6f7e.getDirection();
                  this.player.resetLastActionTime();
                  int local12_10_mcdddd995538f6f7e = this.player.level().getMaxY();
                  if (local7_6_mcdddd995538f6f7e.getY() <= local12_10_mcdddd995538f6f7e) {
                     if (this.awaitingPositionFromClient == null && local2_1_mcdddd995538f6f7e.mayInteract(this.player, local7_6_mcdddd995538f6f7e)) {
                        InteractionResult local13_11_mcdddd995538f6f7e = this.player
                           .gameMode
                           .useItemOn(
                              this.player, local2_1_mcdddd995538f6f7e, local4_3_mcdddd995538f6f7e, local3_2_mcdddd995538f6f7e, local5_4_mcdddd995538f6f7e
                           );
                        if (local13_11_mcdddd995538f6f7e.consumesAction()) {
                           CriteriaTriggers.ANY_BLOCK_USE.trigger(this.player, local5_4_mcdddd995538f6f7e.getBlockPos(), local4_3_mcdddd995538f6f7e.copy());
                        }

                        if (local11_9_mcdddd995538f6f7e == Direction.UP
                           && !local13_11_mcdddd995538f6f7e.consumesAction()
                           && local7_6_mcdddd995538f6f7e.getY() >= local12_10_mcdddd995538f6f7e
                           && wasBlockPlacementAttempt(this.player, local4_3_mcdddd995538f6f7e)) {
                           Component local15_13_mcdddd995538f6f7e = Component.translatable("build.tooHigh", local12_10_mcdddd995538f6f7e)
                              .withStyle(ChatFormatting.RED);
                           this.player.sendSystemMessage(local15_13_mcdddd995538f6f7e, true);
                        } else if (local13_11_mcdddd995538f6f7e instanceof InteractionResult.Success local14_16_mcdddd995538f6f7e
                           && local14_16_mcdddd995538f6f7e.swingSource() == InteractionResult.SwingSource.SERVER) {
                           this.player.swing(local3_2_mcdddd995538f6f7e, true);
                        }
                     }
                  } else {
                     Component local13_19_mcdddd995538f6f7e = Component.translatable("build.tooHigh", local12_10_mcdddd995538f6f7e)
                        .withStyle(ChatFormatting.RED);
                     this.player.sendSystemMessage(local13_19_mcdddd995538f6f7e, true);
                  }

                  this.player.connection.send(new ClientboundBlockUpdatePacket(local2_1_mcdddd995538f6f7e, local7_6_mcdddd995538f6f7e));
                  this.player
                     .connection
                     .send(new ClientboundBlockUpdatePacket(local2_1_mcdddd995538f6f7e, local7_6_mcdddd995538f6f7e.relative(local11_9_mcdddd995538f6f7e)));
               } else {
                  LOGGER.warn(
                     "Rejecting UseItemOnPacket from {}: Location {} too far away from hit block {}.",
                     this.player.getGameProfile().getName(),
                     local6_5_mcdddd995538f6f7e,
                     local7_6_mcdddd995538f6f7e
                  );
               }
            }
         }
      }
   }

   @Override
   public void handleSignedChatCommand(ServerboundChatCommandSignedPacket arg0_m1afb036ed3bb4fc5) {
      Optional<LastSeenMessages> local2_1_m1afb036ed3bb4fc5 = this.unpackAndApplyLastSeen(arg0_m1afb036ed3bb4fc5.lastSeenMessages());
      if (!local2_1_m1afb036ed3bb4fc5.isEmpty()) {
         this.tryHandleChat(arg0_m1afb036ed3bb4fc5.command(), () -> {
            this.performSignedChatCommand(arg0_m1afb036ed3bb4fc5, local2_1_m1afb036ed3bb4fc5.get());
            this.detectRateSpam();
         });
      }
   }

   private static void addBlockDataToItem(
      BlockState arg0_mffdfc00e8aa06e14, ServerLevel arg1_mffdfc00e8aa06e14, BlockPos arg2_mffdfc00e8aa06e14, ItemStack arg3_mffdfc00e8aa06e14
   ) {
      BlockEntity local4_3_mffdfc00e8aa06e14 = arg0_mffdfc00e8aa06e14.hasBlockEntity() ? arg1_mffdfc00e8aa06e14.getBlockEntity(arg2_mffdfc00e8aa06e14) : null;
      if (local4_3_mffdfc00e8aa06e14 != null) {
         CompoundTag local5_4_mffdfc00e8aa06e14 = local4_3_mffdfc00e8aa06e14.saveCustomOnly(arg1_mffdfc00e8aa06e14.registryAccess());
         local4_3_mffdfc00e8aa06e14.removeComponentsFromTag(local5_4_mffdfc00e8aa06e14);
         BlockItem.setBlockEntityData(arg3_mffdfc00e8aa06e14, local4_3_mffdfc00e8aa06e14.getType(), local5_4_mffdfc00e8aa06e14);
         arg3_mffdfc00e8aa06e14.applyComponents(local4_3_mffdfc00e8aa06e14.collectComponents());
      }
   }

   @Override
   public void handleContainerButtonClick(ServerboundContainerButtonClickPacket arg0_m1c1ea0b8e80f67e7) {
      PacketUtils.ensureRunningOnSameThread(arg0_m1c1ea0b8e80f67e7, this, this.player.serverLevel());
      this.player.resetLastActionTime();
      if (this.player.containerMenu.containerId == arg0_m1c1ea0b8e80f67e7.containerId() && !this.player.isSpectator()) {
         if (!this.player.containerMenu.stillValid(this.player)) {
            LOGGER.debug("Player {} interacted with invalid menu {}", this.player, this.player.containerMenu);
         } else {
            boolean local2_2_m1c1ea0b8e80f67e7 = this.player.containerMenu.clickMenuButton(this.player, arg0_m1c1ea0b8e80f67e7.buttonId());
            if (local2_2_m1c1ea0b8e80f67e7) {
               this.player.containerMenu.broadcastChanges();
            }
         }
      }
   }

   @Override
   public void handleSetCommandMinecart(ServerboundSetCommandMinecartPacket arg0_m2ad8240ecfdd8512) {
      PacketUtils.ensureRunningOnSameThread(arg0_m2ad8240ecfdd8512, this, this.player.serverLevel());
      if (!this.server.isCommandBlockEnabled()) {
         this.player.sendSystemMessage(Component.translatable("advMode.notEnabled"));
      } else if (!this.player.canUseGameMasterBlocks()) {
         this.player.sendSystemMessage(Component.translatable("advMode.notAllowed"));
      } else {
         BaseCommandBlock local2_3_m2ad8240ecfdd8512 = arg0_m2ad8240ecfdd8512.getCommandBlock(this.player.level());
         if (local2_3_m2ad8240ecfdd8512 != null) {
            local2_3_m2ad8240ecfdd8512.setCommand(arg0_m2ad8240ecfdd8512.getCommand());
            local2_3_m2ad8240ecfdd8512.setTrackOutput(arg0_m2ad8240ecfdd8512.isTrackOutput());
            if (!arg0_m2ad8240ecfdd8512.isTrackOutput()) {
               local2_3_m2ad8240ecfdd8512.setLastOutput(null);
            }

            local2_3_m2ad8240ecfdd8512.onUpdated();
            this.player.sendSystemMessage(Component.translatable("advMode.setCommand.success", arg0_m2ad8240ecfdd8512.getCommand()));
         }
      }
   }

   private void updateSignText(ServerboundSignUpdatePacket arg0_meaee14c2f90f445f, List<FilteredText> arg1_meaee14c2f90f445f) {
      this.player.resetLastActionTime();
      ServerLevel local3_1_meaee14c2f90f445f = this.player.serverLevel();
      BlockPos local4_2_meaee14c2f90f445f = arg0_meaee14c2f90f445f.getPos();
      if (local3_1_meaee14c2f90f445f.hasChunkAt(local4_2_meaee14c2f90f445f)) {
         if (!(local3_1_meaee14c2f90f445f.getBlockEntity(local4_2_meaee14c2f90f445f) instanceof SignBlockEntity local5_3_meaee14c2f90f445f)) {
            return;
         }

         local5_3_meaee14c2f90f445f.updateSignText(this.player, arg0_meaee14c2f90f445f.isFrontText(), arg1_meaee14c2f90f445f);
      }
   }

   @Override
   public void handlePlaceRecipe(ServerboundPlaceRecipePacket arg0_mdb56137299f458ac) {
      PacketUtils.ensureRunningOnSameThread(arg0_mdb56137299f458ac, this, this.player.serverLevel());
      this.player.resetLastActionTime();
      if (!this.player.isSpectator() && this.player.containerMenu.containerId == arg0_mdb56137299f458ac.containerId()) {
         if (!this.player.containerMenu.stillValid(this.player)) {
            LOGGER.debug("Player {} interacted with invalid menu {}", this.player, this.player.containerMenu);
         } else {
            RecipeManager.ServerDisplayInfo local2_2_mdb56137299f458ac = this.server.getRecipeManager().getRecipeFromDisplay(arg0_mdb56137299f458ac.recipe());
            if (local2_2_mdb56137299f458ac != null) {
               RecipeHolder<?> local3_3_mdb56137299f458ac = local2_2_mdb56137299f458ac.parent();
               if (this.player.getRecipeBook().contains(local3_3_mdb56137299f458ac.id())
                  && this.player.containerMenu instanceof RecipeBookMenu local4_4_mdb56137299f458ac) {
                  if (local3_3_mdb56137299f458ac.value().placementInfo().isImpossibleToPlace()) {
                     LOGGER.debug("Player {} tried to place impossible recipe {}", this.player, local3_3_mdb56137299f458ac.id().location());
                     return;
                  }

                  RecipeBookMenu.PostPlaceAction local5_6_mdb56137299f458ac = local4_4_mdb56137299f458ac.handlePlacement(
                     arg0_mdb56137299f458ac.useMaxItems(),
                     this.player.isCreative(),
                     local3_3_mdb56137299f458ac,
                     this.player.serverLevel(),
                     this.player.getInventory()
                  );
                  if (local5_6_mdb56137299f458ac == RecipeBookMenu.PostPlaceAction.PLACE_GHOST_RECIPE) {
                     this.player
                        .connection
                        .send(new ClientboundPlaceGhostRecipePacket(this.player.containerMenu.containerId, local2_2_mdb56137299f458ac.display().display()));
                  }
               }
            }
         }
      }
   }

   private static double clampHorizontal(double arg0_m4ec77e135578eac7) {
      return Mth.clamp(arg0_m4ec77e135578eac7, -3.0E7, 3.0E7);
   }

   @Override
   public void handleChangeDifficulty(ServerboundChangeDifficultyPacket arg0_m6200eecce60ce598) {
      PacketUtils.ensureRunningOnSameThread(arg0_m6200eecce60ce598, this, this.player.serverLevel());
      if (this.player.hasPermissions(2) || this.isSingleplayerOwner()) {
         this.server.setDifficulty(arg0_m6200eecce60ce598.getDifficulty(), false);
      }
   }

   public void ackBlockChangesUpTo(int arg0_m06620795a7b1d449) {
      if (arg0_m06620795a7b1d449 < 0) {
         throw new IllegalArgumentException("Expected packet sequence nr >= 0");
      }

      this.ackBlockChangesUpTo = Math.max(arg0_m06620795a7b1d449, this.ackBlockChangesUpTo);
   }

   private <S> Map<String, PlayerChatMessage> collectSignedArguments(
      ServerboundChatCommandSignedPacket arg0_m001134577de54519, SignableCommand<S> arg1_m001134577de54519, LastSeenMessages arg2_m001134577de54519
   ) throws SignedMessageChain.DecodeException {
      List<ArgumentSignatures.Entry> local4_1_m001134577de54519 = arg0_m001134577de54519.argumentSignatures().entries();
      List<SignableCommand.Argument<S>> local5_2_m001134577de54519 = arg1_m001134577de54519.arguments();
      if (local4_1_m001134577de54519.isEmpty()) {
         return this.collectUnsignedArguments(local5_2_m001134577de54519);
      }

      Map<String, PlayerChatMessage> local6_4_m001134577de54519 = new Object2ObjectOpenHashMap<>();

      for (ArgumentSignatures.Entry local8_6_m001134577de54519 : local4_1_m001134577de54519) {
         SignableCommand.Argument<S> local9_7_m001134577de54519 = arg1_m001134577de54519.getArgument(local8_6_m001134577de54519.name());
         if (local9_7_m001134577de54519 == null) {
            this.signedMessageDecoder.setChainBroken();
            throw createSignedArgumentMismatchException(arg0_m001134577de54519.command(), local4_1_m001134577de54519, local5_2_m001134577de54519);
         }

         SignedMessageBody local10_9_m001134577de54519 = new SignedMessageBody(
            local9_7_m001134577de54519.value(), arg0_m001134577de54519.timeStamp(), arg0_m001134577de54519.salt(), arg2_m001134577de54519
         );
         local6_4_m001134577de54519.put(
            local9_7_m001134577de54519.name(), this.signedMessageDecoder.unpack(local8_6_m001134577de54519.signature(), local10_9_m001134577de54519)
         );
      }

      for (SignableCommand.Argument<S> local8_13_m001134577de54519 : local5_2_m001134577de54519) {
         if (!local6_4_m001134577de54519.containsKey(local8_13_m001134577de54519.name())) {
            throw createSignedArgumentMismatchException(arg0_m001134577de54519.command(), local4_1_m001134577de54519, local5_2_m001134577de54519);
         }
      }

      return local6_4_m001134577de54519;
   }

   private void updateBookContents(List<FilteredText> arg0_md80f4a569a67c3db, int arg1_md80f4a569a67c3db) {
      ItemStack local3_1_md80f4a569a67c3db = this.player.getInventory().getItem(arg1_md80f4a569a67c3db);
      if (local3_1_md80f4a569a67c3db.has(DataComponents.WRITABLE_BOOK_CONTENT)) {
         List<Filterable<String>> local4_2_md80f4a569a67c3db = arg0_md80f4a569a67c3db.stream().map(this::filterableFromOutgoing).toList();
         local3_1_md80f4a569a67c3db.set(DataComponents.WRITABLE_BOOK_CONTENT, new WritableBookContent(local4_2_md80f4a569a67c3db));
      }
   }

   private CompletableFuture<List<FilteredText>> filterTextPacket(List<String> arg0_mb561e30828964795) {
      return this.filterTextPacket(arg0_mb561e30828964795, TextFilter::processMessageBundle);
   }

   private void removePlayerFromWorld() {
      this.chatMessageChain.close();
      this.server.invalidateStatus();
      this.server
         .getPlayerList()
         .broadcastSystemMessage(Component.translatable("multiplayer.player.left", this.player.getDisplayName()).withStyle(ChatFormatting.YELLOW), false);
      this.player.disconnect();
      this.server.getPlayerList().remove(this.player);
      this.player.getTextFilter().leave();
   }

   @Override
   protected GameProfile playerProfile() {
      return this.player.getGameProfile();
   }

   private Filterable<String> filterableFromOutgoing(FilteredText arg0_ma1868ed1db0d850e) {
      return this.player.isTextFilteringEnabled() ? Filterable.passThrough(arg0_ma1868ed1db0d850e.filteredOrEmpty()) : Filterable.from(arg0_ma1868ed1db0d850e);
   }

   private void tryHandleChat(String arg0_mb4bbfefc8d4e12ee, Runnable arg1_mb4bbfefc8d4e12ee) {
      if (isChatMessageIllegal(arg0_mb4bbfefc8d4e12ee)) {
         this.disconnect(Component.translatable("multiplayer.disconnect.illegal_characters"));
      } else if (this.player.getChatVisibility() == ChatVisiblity.HIDDEN) {
         this.send(new ClientboundSystemChatPacket(Component.translatable("chat.disabled.options").withStyle(ChatFormatting.RED), false));
      } else {
         this.player.resetLastActionTime();
         this.server.execute(arg1_mb4bbfefc8d4e12ee);
      }
   }

   @Override
   public void handleEntityTagQuery(ServerboundEntityTagQueryPacket arg0_m249c98d07d339b8f) {
      PacketUtils.ensureRunningOnSameThread(arg0_m249c98d07d339b8f, this, this.player.serverLevel());
      if (this.player.hasPermissions(2)) {
         Entity local2_1_m249c98d07d339b8f = this.player.level().getEntity(arg0_m249c98d07d339b8f.getEntityId());
         if (local2_1_m249c98d07d339b8f != null) {
            CompoundTag local3_2_m249c98d07d339b8f = local2_1_m249c98d07d339b8f.saveWithoutId(new CompoundTag());
            this.player.connection.send(new ClientboundTagQueryPacket(arg0_m249c98d07d339b8f.getTransactionId(), local3_2_m249c98d07d339b8f));
         }
      }
   }

   @Override
   public void onDisconnect(DisconnectionDetails arg0_m9ac4fad8601f179d) {
      LOGGER.info("{} lost connection: {}", this.player.getName().getString(), arg0_m9ac4fad8601f179d.reason().getString());
      this.removePlayerFromWorld();
      super.onDisconnect(arg0_m9ac4fad8601f179d);
   }

   @Override
   public void handleSelectTrade(ServerboundSelectTradePacket arg0_m5d9e4216d942d76b) {
      PacketUtils.ensureRunningOnSameThread(arg0_m5d9e4216d942d76b, this, this.player.serverLevel());
      int local2_1_m5d9e4216d942d76b = arg0_m5d9e4216d942d76b.getItem();
      if (this.player.containerMenu instanceof MerchantMenu local3_2_m5d9e4216d942d76b) {
         if (!local3_2_m5d9e4216d942d76b.stillValid(this.player)) {
            LOGGER.debug("Player {} interacted with invalid menu {}", this.player, local3_2_m5d9e4216d942d76b);
            return;
         }

         local3_2_m5d9e4216d942d76b.setSelectionHint(local2_1_m5d9e4216d942d76b);
         local3_2_m5d9e4216d942d76b.tryMoveItems(local2_1_m5d9e4216d942d76b);
      }
   }

   @Override
   public ServerPlayer getPlayer() {
      return this.player;
   }

   @Override
   public void handleSetStructureBlock(ServerboundSetStructureBlockPacket arg0_m8800e1f91b2471a8) {
      PacketUtils.ensureRunningOnSameThread(arg0_m8800e1f91b2471a8, this, this.player.serverLevel());
      if (this.player.canUseGameMasterBlocks()) {
         BlockPos local2_1_m8800e1f91b2471a8 = arg0_m8800e1f91b2471a8.getPos();
         BlockState local3_2_m8800e1f91b2471a8 = this.player.level().getBlockState(local2_1_m8800e1f91b2471a8);
         if (this.player.level().getBlockEntity(local2_1_m8800e1f91b2471a8) instanceof StructureBlockEntity local4_3_m8800e1f91b2471a8) {
            local4_3_m8800e1f91b2471a8.setMode(arg0_m8800e1f91b2471a8.getMode());
            local4_3_m8800e1f91b2471a8.setStructureName(arg0_m8800e1f91b2471a8.getName());
            local4_3_m8800e1f91b2471a8.setStructurePos(arg0_m8800e1f91b2471a8.getOffset());
            local4_3_m8800e1f91b2471a8.setStructureSize(arg0_m8800e1f91b2471a8.getSize());
            local4_3_m8800e1f91b2471a8.setMirror(arg0_m8800e1f91b2471a8.getMirror());
            local4_3_m8800e1f91b2471a8.setRotation(arg0_m8800e1f91b2471a8.getRotation());
            local4_3_m8800e1f91b2471a8.setMetaData(arg0_m8800e1f91b2471a8.getData());
            local4_3_m8800e1f91b2471a8.setIgnoreEntities(arg0_m8800e1f91b2471a8.isIgnoreEntities());
            local4_3_m8800e1f91b2471a8.setShowAir(arg0_m8800e1f91b2471a8.isShowAir());
            local4_3_m8800e1f91b2471a8.setShowBoundingBox(arg0_m8800e1f91b2471a8.isShowBoundingBox());
            local4_3_m8800e1f91b2471a8.setIntegrity(arg0_m8800e1f91b2471a8.getIntegrity());
            local4_3_m8800e1f91b2471a8.setSeed(arg0_m8800e1f91b2471a8.getSeed());
            if (local4_3_m8800e1f91b2471a8.hasStructureName()) {
               String local5_4_m8800e1f91b2471a8 = local4_3_m8800e1f91b2471a8.getStructureName();
               if (arg0_m8800e1f91b2471a8.getUpdateType() == StructureBlockEntity.UpdateType.SAVE_AREA) {
                  if (local4_3_m8800e1f91b2471a8.saveStructure()) {
                     this.player.displayClientMessage(Component.translatable("structure_block.save_success", local5_4_m8800e1f91b2471a8), false);
                  } else {
                     this.player.displayClientMessage(Component.translatable("structure_block.save_failure", local5_4_m8800e1f91b2471a8), false);
                  }
               } else if (arg0_m8800e1f91b2471a8.getUpdateType() == StructureBlockEntity.UpdateType.LOAD_AREA) {
                  if (!local4_3_m8800e1f91b2471a8.isStructureLoadable()) {
                     this.player.displayClientMessage(Component.translatable("structure_block.load_not_found", local5_4_m8800e1f91b2471a8), false);
                  } else if (local4_3_m8800e1f91b2471a8.placeStructureIfSameSize(this.player.serverLevel())) {
                     this.player.displayClientMessage(Component.translatable("structure_block.load_success", local5_4_m8800e1f91b2471a8), false);
                  } else {
                     this.player.displayClientMessage(Component.translatable("structure_block.load_prepare", local5_4_m8800e1f91b2471a8), false);
                  }
               } else if (arg0_m8800e1f91b2471a8.getUpdateType() == StructureBlockEntity.UpdateType.SCAN_AREA) {
                  if (local4_3_m8800e1f91b2471a8.detectSize()) {
                     this.player.displayClientMessage(Component.translatable("structure_block.size_success", local5_4_m8800e1f91b2471a8), false);
                  } else {
                     this.player.displayClientMessage(Component.translatable("structure_block.size_failure"), false);
                  }
               }
            } else {
               this.player.displayClientMessage(Component.translatable("structure_block.invalid_structure_name", arg0_m8800e1f91b2471a8.getName()), false);
            }

            local4_3_m8800e1f91b2471a8.setChanged();
            this.player.level().sendBlockUpdated(local2_1_m8800e1f91b2471a8, local3_2_m8800e1f91b2471a8, local3_2_m8800e1f91b2471a8, 3);
         }
      }
   }

   @Override
   public void handleUseItem(ServerboundUseItemPacket arg0_m39d3e42db71df4ef) {
      PacketUtils.ensureRunningOnSameThread(arg0_m39d3e42db71df4ef, this, this.player.serverLevel());
      if (this.player.hasClientLoaded()) {
         this.ackBlockChangesUpTo(arg0_m39d3e42db71df4ef.getSequence());
         ServerLevel local2_1_m39d3e42db71df4ef = this.player.serverLevel();
         InteractionHand local3_2_m39d3e42db71df4ef = arg0_m39d3e42db71df4ef.getHand();
         ItemStack local4_3_m39d3e42db71df4ef = this.player.getItemInHand(local3_2_m39d3e42db71df4ef);
         this.player.resetLastActionTime();
         if (!local4_3_m39d3e42db71df4ef.isEmpty() && local4_3_m39d3e42db71df4ef.isItemEnabled(local2_1_m39d3e42db71df4ef.enabledFeatures())) {
            float local5_4_m39d3e42db71df4ef = Mth.wrapDegrees(arg0_m39d3e42db71df4ef.getYRot());
            float local6_5_m39d3e42db71df4ef = Mth.wrapDegrees(arg0_m39d3e42db71df4ef.getXRot());
            if (local6_5_m39d3e42db71df4ef != this.player.getXRot() || local5_4_m39d3e42db71df4ef != this.player.getYRot()) {
               this.player.absRotateTo(local5_4_m39d3e42db71df4ef, local6_5_m39d3e42db71df4ef);
            }

            if (this.player.gameMode.useItem(this.player, local2_1_m39d3e42db71df4ef, local4_3_m39d3e42db71df4ef, local3_2_m39d3e42db71df4ef) instanceof InteractionResult.Success local7_8_m39d3e42db71df4ef
               && local7_8_m39d3e42db71df4ef.swingSource() == InteractionResult.SwingSource.SERVER) {
               this.player.swing(local3_2_m39d3e42db71df4ef, true);
            }
         }
      }
   }

   @Override
   public void handleCustomCommandSuggestions(ServerboundCommandSuggestionPacket arg0_me749bfd2ef0ea824) {
      PacketUtils.ensureRunningOnSameThread(arg0_me749bfd2ef0ea824, this, this.player.serverLevel());
      StringReader local2_1_me749bfd2ef0ea824 = new StringReader(arg0_me749bfd2ef0ea824.getCommand());
      if (local2_1_me749bfd2ef0ea824.canRead() && local2_1_me749bfd2ef0ea824.peek() == '/') {
         local2_1_me749bfd2ef0ea824.skip();
      }

      ParseResults<CommandSourceStack> local3_3_me749bfd2ef0ea824 = this.server
         .getCommands()
         .getDispatcher()
         .parse(local2_1_me749bfd2ef0ea824, this.player.createCommandSourceStack());
      this.server
         .getCommands()
         .getDispatcher()
         .getCompletionSuggestions(local3_3_me749bfd2ef0ea824)
         .thenAccept(
            arg1_m3f28b6abdcb6dc7f -> {
               Suggestions local3_3_m3f28b6abdcb6dc7f = arg1_m3f28b6abdcb6dc7f.getList().size() <= 1000
                  ? arg1_m3f28b6abdcb6dc7f
                  : new Suggestions(arg1_m3f28b6abdcb6dc7f.getRange(), arg1_m3f28b6abdcb6dc7f.getList().subList(0, 1000));
               this.send(new ClientboundCommandSuggestionsPacket(arg0_me749bfd2ef0ea824.getId(), local3_3_m3f28b6abdcb6dc7f));
            }
         );
   }

   @Override
   public void handleClientInformation(ServerboundClientInformationPacket arg0_mf2d343f520424da9) {
      PacketUtils.ensureRunningOnSameThread(arg0_mf2d343f520424da9, this, this.player.serverLevel());
      boolean local2_1_mf2d343f520424da9 = this.player.isModelPartShown(PlayerModelPart.HAT);
      this.player.updateOptions(arg0_mf2d343f520424da9.information());
      if (this.player.isModelPartShown(PlayerModelPart.HAT) != local2_1_mf2d343f520424da9) {
         this.server.getPlayerList().broadcastAll(new ClientboundPlayerInfoUpdatePacket(ClientboundPlayerInfoUpdatePacket.Action.UPDATE_HAT, this.player));
      }
   }

   @Override
   public void handleRenameItem(ServerboundRenameItemPacket arg0_mb61abe95c7c02581) {
      PacketUtils.ensureRunningOnSameThread(arg0_mb61abe95c7c02581, this, this.player.serverLevel());
      if (this.player.containerMenu instanceof AnvilMenu local2_1_mb61abe95c7c02581) {
         if (!local2_1_mb61abe95c7c02581.stillValid(this.player)) {
            LOGGER.debug("Player {} interacted with invalid menu {}", this.player, local2_1_mb61abe95c7c02581);
            return;
         }

         local2_1_mb61abe95c7c02581.setItemName(arg0_mb61abe95c7c02581.getName());
      }
   }

   @Override
   public void handlePlayerAction(ServerboundPlayerActionPacket arg0_m53ab10e4cf06ea8c) {
      PacketUtils.ensureRunningOnSameThread(arg0_m53ab10e4cf06ea8c, this, this.player.serverLevel());
      if (this.player.hasClientLoaded()) {
         BlockPos local2_1_m53ab10e4cf06ea8c = arg0_m53ab10e4cf06ea8c.getPos();
         this.player.resetLastActionTime();
         ServerboundPlayerActionPacket.Action local3_2_m53ab10e4cf06ea8c = arg0_m53ab10e4cf06ea8c.getAction();
         switch (local3_2_m53ab10e4cf06ea8c) {
            case SWAP_ITEM_WITH_OFFHAND:
               if (!this.player.isSpectator()) {
                  ItemStack local4_4_m53ab10e4cf06ea8c = this.player.getItemInHand(InteractionHand.OFF_HAND);
                  this.player.setItemInHand(InteractionHand.OFF_HAND, this.player.getItemInHand(InteractionHand.MAIN_HAND));
                  this.player.setItemInHand(InteractionHand.MAIN_HAND, local4_4_m53ab10e4cf06ea8c);
                  this.player.stopUsingItem();
               }

               return;
            case DROP_ITEM:
               if (!this.player.isSpectator()) {
                  this.player.drop(false);
               }

               return;
            case DROP_ALL_ITEMS:
               if (!this.player.isSpectator()) {
                  this.player.drop(true);
               }

               return;
            case RELEASE_USE_ITEM:
               this.player.releaseUsingItem();
               return;
            case START_DESTROY_BLOCK:
            case ABORT_DESTROY_BLOCK:
            case STOP_DESTROY_BLOCK:
               this.player
                  .gameMode
                  .handleBlockBreakAction(
                     local2_1_m53ab10e4cf06ea8c,
                     local3_2_m53ab10e4cf06ea8c,
                     arg0_m53ab10e4cf06ea8c.getDirection(),
                     this.player.level().getMaxY(),
                     arg0_m53ab10e4cf06ea8c.getSequence()
                  );
               this.player.connection.ackBlockChangesUpTo(arg0_m53ab10e4cf06ea8c.getSequence());
               return;
            default:
               throw new IllegalArgumentException("Invalid player action");
         }
      }
   }

   @Override
   public void handleCustomPayload(ServerboundCustomPayloadPacket arg0_m78244e52d5f0e6e3) {
   }

   @Override
   public boolean isAcceptingMessages() {
      return this.connection.isConnected() && !this.waitingForSwitchToConfig;
   }

   private <T, R> CompletableFuture<R> filterTextPacket(T arg0_md3a7320a051b98db, BiFunction<TextFilter, T, CompletableFuture<R>> arg1_md3a7320a051b98db) {
      return arg1_md3a7320a051b98db.apply(this.player.getTextFilter(), arg0_md3a7320a051b98db).thenApply(arg0_m0feb270db67aed98 -> {
         if (!this.isAcceptingMessages()) {
            LOGGER.debug("Ignoring packet due to disconnection");
            throw new CancellationException("disconnected");
         } else {
            return (R)arg0_m0feb270db67aed98;
         }
      });
   }

   public void sendDisguisedChatMessage(Component arg0_mcca2240fb0b1aaee, ChatType.Bound arg1_mcca2240fb0b1aaee) {
      this.send(new ClientboundDisguisedChatPacket(arg0_mcca2240fb0b1aaee, arg1_mcca2240fb0b1aaee));
   }

   private boolean isPlayerCollidingWithAnythingNew(
      LevelReader arg0_mcd1d1f4fc9f0b7c4,
      AABB arg1_mcd1d1f4fc9f0b7c4,
      double arg2_mcd1d1f4fc9f0b7c4,
      double arg3_mcd1d1f4fc9f0b7c4,
      double arg4_mcd1d1f4fc9f0b7c4
   ) {
      AABB local9_1_mcd1d1f4fc9f0b7c4 = this.player
         .getBoundingBox()
         .move(arg2_mcd1d1f4fc9f0b7c4 - this.player.getX(), arg3_mcd1d1f4fc9f0b7c4 - this.player.getY(), arg4_mcd1d1f4fc9f0b7c4 - this.player.getZ());
      Iterable<VoxelShape> local10_2_mcd1d1f4fc9f0b7c4 = arg0_mcd1d1f4fc9f0b7c4.getCollisions(this.player, local9_1_mcd1d1f4fc9f0b7c4.deflate(1.0E-5F));
      VoxelShape local11_3_mcd1d1f4fc9f0b7c4 = Shapes.create(arg1_mcd1d1f4fc9f0b7c4.deflate(1.0E-5F));

      for (VoxelShape local13_5_mcd1d1f4fc9f0b7c4 : local10_2_mcd1d1f4fc9f0b7c4) {
         if (!Shapes.joinIsNotEmpty(local13_5_mcd1d1f4fc9f0b7c4, local11_3_mcd1d1f4fc9f0b7c4, BooleanOp.AND)) {
            return true;
         }
      }

      return false;
   }

   private static boolean isChatMessageIllegal(String arg0_mc0a6c639a1278183) {
      for (int local1_1_mc0a6c639a1278183 = 0; local1_1_mc0a6c639a1278183 < arg0_mc0a6c639a1278183.length(); local1_1_mc0a6c639a1278183++) {
         if (!StringUtil.isAllowedChatCharacter(arg0_mc0a6c639a1278183.charAt(local1_1_mc0a6c639a1278183))) {
            return true;
         }
      }

      return false;
   }

   public void resetPosition() {
      this.firstGoodX = this.player.getX();
      this.firstGoodY = this.player.getY();
      this.firstGoodZ = this.player.getZ();
      this.lastGoodX = this.player.getX();
      this.lastGoodY = this.player.getY();
      this.lastGoodZ = this.player.getZ();
   }

   public void teleport(PositionMoveRotation arg0_m52af20cbc070396b, Set<Relative> arg1_m52af20cbc070396b) {
      this.awaitingTeleportTime = this.tickCount;
      if (++this.awaitingTeleport == Integer.MAX_VALUE) {
         this.awaitingTeleport = 0;
      }

      this.player.teleportSetPosition(arg0_m52af20cbc070396b, arg1_m52af20cbc070396b);
      this.awaitingPositionFromClient = this.player.position();
      this.player.connection.send(ClientboundPlayerPositionPacket.of(this.awaitingTeleport, arg0_m52af20cbc070396b, arg1_m52af20cbc070396b));
   }

   @Override
   public void handleAnimate(ServerboundSwingPacket arg0_mf29c279ffc246934) {
      PacketUtils.ensureRunningOnSameThread(arg0_mf29c279ffc246934, this, this.player.serverLevel());
      this.player.resetLastActionTime();
      this.player.swing(arg0_mf29c279ffc246934.getHand());
   }

   private void signBook(FilteredText arg0_m306d1bdcb6253ae0, List<FilteredText> arg1_m306d1bdcb6253ae0, int arg2_m306d1bdcb6253ae0) {
      ItemStack local4_1_m306d1bdcb6253ae0 = this.player.getInventory().getItem(arg2_m306d1bdcb6253ae0);
      if (local4_1_m306d1bdcb6253ae0.has(DataComponents.WRITABLE_BOOK_CONTENT)) {
         ItemStack local5_2_m306d1bdcb6253ae0 = local4_1_m306d1bdcb6253ae0.transmuteCopy(Items.WRITTEN_BOOK);
         local5_2_m306d1bdcb6253ae0.remove(DataComponents.WRITABLE_BOOK_CONTENT);
         List<Filterable<Component>> local6_3_m306d1bdcb6253ae0 = arg1_m306d1bdcb6253ae0.stream()
            .map(arg0_m265453ea6a057b43 -> this.filterableFromOutgoing(arg0_m265453ea6a057b43).<Component>map(Component::literal))
            .toList();
         local5_2_m306d1bdcb6253ae0.set(
            DataComponents.WRITTEN_BOOK_CONTENT,
            new WrittenBookContent(this.filterableFromOutgoing(arg0_m306d1bdcb6253ae0), this.player.getName().getString(), 0, local6_3_m306d1bdcb6253ae0, true)
         );
         this.player.getInventory().setItem(arg2_m306d1bdcb6253ae0, local5_2_m306d1bdcb6253ae0);
      }
   }

   @Override
   public void handleInteract(ServerboundInteractPacket arg0_m18ae0ff91c62a03f) {
      PacketUtils.ensureRunningOnSameThread(arg0_m18ae0ff91c62a03f, this, this.player.serverLevel());
      if (this.player.hasClientLoaded()) {
         final ServerLevel local2_1_m18ae0ff91c62a03f = this.player.serverLevel();
         final Entity local3_2_m18ae0ff91c62a03f = arg0_m18ae0ff91c62a03f.getTarget(local2_1_m18ae0ff91c62a03f);
         this.player.resetLastActionTime();
         this.player.setShiftKeyDown(arg0_m18ae0ff91c62a03f.isUsingSecondaryAction());
         if (local3_2_m18ae0ff91c62a03f != null) {
            if (!local2_1_m18ae0ff91c62a03f.getWorldBorder().isWithinBounds(local3_2_m18ae0ff91c62a03f.blockPosition())) {
               return;
            }

            AABB local4_4_m18ae0ff91c62a03f = local3_2_m18ae0ff91c62a03f.getBoundingBox();
            if (this.player.canInteractWithEntity(local4_4_m18ae0ff91c62a03f, 3.0)) {
               arg0_m18ae0ff91c62a03f.dispatch(
                  new ServerboundInteractPacket.Handler() {
                     @Override
                     public void onInteraction(InteractionHand var1) {
                        this.performInteraction(var1, Player::interactOn);
                     }

                     @Override
                     public void onAttack() {
                        if (!(local3_2_m18ae0ff91c62a03f instanceof ItemEntity)
                           && !(local3_2_m18ae0ff91c62a03f instanceof ExperienceOrb)
                           && local3_2_m18ae0ff91c62a03f != ServerGamePacketListenerImpl.this.player
                           && !(local3_2_m18ae0ff91c62a03f instanceof AbstractArrow var1 && !var1.isAttackable())) {
                           ItemStack var2 = ServerGamePacketListenerImpl.this.player.getItemInHand(InteractionHand.MAIN_HAND);
                           if (var2.isItemEnabled(local2_1_m18ae0ff91c62a03f.enabledFeatures())) {
                              ServerGamePacketListenerImpl.this.player.attack(local3_2_m18ae0ff91c62a03f);
                           }
                        } else {
                           ServerGamePacketListenerImpl.this.disconnect(Component.translatable("multiplayer.disconnect.invalid_entity_attacked"));
                           ServerGamePacketListenerImpl.LOGGER
                              .warn("Player {} tried to attack an invalid entity", ServerGamePacketListenerImpl.this.player.getName().getString());
                        }
                     }

                     @Override
                     public void onInteraction(InteractionHand var1, Vec3 var2) {
                        this.performInteraction(var1, (var1x, var2x, var3) -> var2x.interactAt(var1x, var2, var3));
                     }

                     private void performInteraction(InteractionHand var1, ServerGamePacketListenerImpl.EntityInteraction var2) {
                        ItemStack var3 = ServerGamePacketListenerImpl.this.player.getItemInHand(var1);
                        if (var3.isItemEnabled(local2_1_m18ae0ff91c62a03f.enabledFeatures())) {
                           ItemStack var4 = var3.copy();
                           if (var2.run(ServerGamePacketListenerImpl.this.player, local3_2_m18ae0ff91c62a03f, var1) instanceof InteractionResult.Success var5) {
                              ItemStack var7 = var5.wasItemInteraction() ? var4 : ItemStack.EMPTY;
                              CriteriaTriggers.PLAYER_INTERACTED_WITH_ENTITY
                                 .trigger(ServerGamePacketListenerImpl.this.player, var7, local3_2_m18ae0ff91c62a03f);
                              if (var5.swingSource() == InteractionResult.SwingSource.SERVER) {
                                 ServerGamePacketListenerImpl.this.player.swing(var1, true);
                              }
                           }
                        }
                     }
                  }
               );
            }
         }
      }
   }

   public void teleport(
      double arg0_m673b10bdb866dfbb, double arg1_m673b10bdb866dfbb, double arg2_m673b10bdb866dfbb, float arg3_m673b10bdb866dfbb, float arg4_m673b10bdb866dfbb
   ) {
      this.teleport(
         new PositionMoveRotation(
            new Vec3(arg0_m673b10bdb866dfbb, arg1_m673b10bdb866dfbb, arg2_m673b10bdb866dfbb), Vec3.ZERO, arg3_m673b10bdb866dfbb, arg4_m673b10bdb866dfbb
         ),
         Collections.emptySet()
      );
   }

   @Override
   public void handleChat(ServerboundChatPacket arg0_m55746bb422b0b7c6) {
      Optional<LastSeenMessages> local2_1_m55746bb422b0b7c6 = this.unpackAndApplyLastSeen(arg0_m55746bb422b0b7c6.lastSeenMessages());
      if (!local2_1_m55746bb422b0b7c6.isEmpty()) {
         this.tryHandleChat(
            arg0_m55746bb422b0b7c6.message(),
            () -> {
               PlayerChatMessage local3_1_m1e17193408bd9ae0;
               try {
                  local3_1_m1e17193408bd9ae0 = this.getSignedMessage(arg0_m55746bb422b0b7c6, local2_1_m55746bb422b0b7c6.get());
               } catch (SignedMessageChain.DecodeException local4_3_m1e17193408bd9ae0) {
                  this.handleMessageDecodeFailure(local4_3_m1e17193408bd9ae0);
                  return;
               }

               CompletableFuture<FilteredText> local4_5_m1e17193408bd9ae0 = this.filterTextPacket(local3_1_m1e17193408bd9ae0.signedContent());
               Component local5_6_m1e17193408bd9ae0 = this.server.getChatDecorator().decorate(this.player, local3_1_m1e17193408bd9ae0.decoratedContent());
               this.chatMessageChain
                  .append(
                     local4_5_m1e17193408bd9ae0,
                     arg2_m0ded16fc5a9ed7f4 -> {
                        PlayerChatMessage local4_1_m0ded16fc5a9ed7f4 = local3_1_m1e17193408bd9ae0.withUnsignedContent(local5_6_m1e17193408bd9ae0)
                           .filter(arg2_m0ded16fc5a9ed7f4.mask());
                        this.broadcastChatMessage(local4_1_m0ded16fc5a9ed7f4);
                     }
                  );
            }
         );
      }
   }

   private void detectRateSpam() {
      this.chatSpamThrottler.increment();
      if (!this.chatSpamThrottler.isUnderThreshold()
         && !this.server.getPlayerList().isOp(this.player.getGameProfile())
         && !this.server.isSingleplayerOwner(this.player.getGameProfile())) {
         this.disconnect(Component.translatable("disconnect.spam"));
      }
   }

   @Override
   public void handleContainerClick(ServerboundContainerClickPacket arg0_m803b023cae26437f) {
      PacketUtils.ensureRunningOnSameThread(arg0_m803b023cae26437f, this, this.player.serverLevel());
      this.player.resetLastActionTime();
      if (this.player.containerMenu.containerId == arg0_m803b023cae26437f.getContainerId()) {
         if (this.player.isSpectator()) {
            this.player.containerMenu.sendAllDataToRemote();
         } else if (!this.player.containerMenu.stillValid(this.player)) {
            LOGGER.debug("Player {} interacted with invalid menu {}", this.player, this.player.containerMenu);
         } else {
            int local2_3_m803b023cae26437f = arg0_m803b023cae26437f.getSlotNum();
            if (!this.player.containerMenu.isValidSlotIndex(local2_3_m803b023cae26437f)) {
               LOGGER.debug(
                  "Player {} clicked invalid slot index: {}, available slots: {}",
                  this.player.getName(),
                  local2_3_m803b023cae26437f,
                  this.player.containerMenu.slots.size()
               );
            } else {
               boolean local3_7_m803b023cae26437f = arg0_m803b023cae26437f.getStateId() != this.player.containerMenu.getStateId();
               this.player.containerMenu.suppressRemoteUpdates();
               this.player
                  .containerMenu
                  .clicked(local2_3_m803b023cae26437f, arg0_m803b023cae26437f.getButtonNum(), arg0_m803b023cae26437f.getClickType(), this.player);

               for (Entry<ItemStack> local5_9_m803b023cae26437f : Int2ObjectMaps.fastIterable(arg0_m803b023cae26437f.getChangedSlots())) {
                  this.player.containerMenu.setRemoteSlotNoCopy(local5_9_m803b023cae26437f.getIntKey(), local5_9_m803b023cae26437f.getValue());
               }

               this.player.containerMenu.setRemoteCarried(arg0_m803b023cae26437f.getCarriedItem());
               this.player.containerMenu.resumeRemoteUpdates();
               if (local3_7_m803b023cae26437f) {
                  this.player.containerMenu.broadcastFullState();
               } else {
                  this.player.containerMenu.broadcastChanges();
               }
            }
         }
      }
   }

   @Override
   public void handleDebugSampleSubscription(ServerboundDebugSampleSubscriptionPacket arg0_m3ec705480699bb47) {
      PacketUtils.ensureRunningOnSameThread(arg0_m3ec705480699bb47, this, this.player.serverLevel());
      this.server.subscribeToDebugSample(this.player, arg0_m3ec705480699bb47.sampleType());
   }

   @Override
   public void handleSetCreativeModeSlot(ServerboundSetCreativeModeSlotPacket arg0_mb086f16bcfa82927) {
      PacketUtils.ensureRunningOnSameThread(arg0_mb086f16bcfa82927, this, this.player.serverLevel());
      if (this.player.gameMode.isCreative()) {
         boolean local2_3_mb086f16bcfa82927 = arg0_mb086f16bcfa82927.slotNum() < 0;
         ItemStack local3_4_mb086f16bcfa82927 = arg0_mb086f16bcfa82927.itemStack();
         if (!local3_4_mb086f16bcfa82927.isItemEnabled(this.player.level().enabledFeatures())) {
            return;
         }

         boolean local4_8_mb086f16bcfa82927 = arg0_mb086f16bcfa82927.slotNum() >= 1 && arg0_mb086f16bcfa82927.slotNum() <= 45;
         boolean local5_12_mb086f16bcfa82927 = local3_4_mb086f16bcfa82927.isEmpty()
            || local3_4_mb086f16bcfa82927.getCount() <= local3_4_mb086f16bcfa82927.getMaxStackSize();
         if (local4_8_mb086f16bcfa82927 && local5_12_mb086f16bcfa82927) {
            this.player.inventoryMenu.getSlot(arg0_mb086f16bcfa82927.slotNum()).setByPlayer(local3_4_mb086f16bcfa82927);
            this.player.inventoryMenu.setRemoteSlot(arg0_mb086f16bcfa82927.slotNum(), local3_4_mb086f16bcfa82927);
            this.player.inventoryMenu.broadcastChanges();
         } else if (local2_3_mb086f16bcfa82927 && local5_12_mb086f16bcfa82927) {
            if (this.dropSpamThrottler.isUnderThreshold()) {
               this.dropSpamThrottler.increment();
               this.player.drop(local3_4_mb086f16bcfa82927, true);
            } else {
               LOGGER.warn("Player {} was dropping items too fast in creative mode, ignoring.", this.player.getName().getString());
            }
         }
      }
   }

   private boolean noBlocksAround(Entity arg0_m2ae6dda50f9a93cf) {
      return arg0_m2ae6dda50f9a93cf.level()
         .getBlockStates(arg0_m2ae6dda50f9a93cf.getBoundingBox().inflate(0.0625).expandTowards(0.0, -0.55, 0.0))
         .allMatch(BlockBehaviour.BlockStateBase::isAir);
   }

   private void resetPlayerChatState(RemoteChatSession arg0_mcb62ae5f6b7a94b8) {
      this.chatSession = arg0_mcb62ae5f6b7a94b8;
      this.signedMessageDecoder = arg0_mcb62ae5f6b7a94b8.createMessageDecoder(this.player.getUUID());
      this.chatMessageChain
         .append(
            () -> {
               this.player.setChatSession(arg0_mcb62ae5f6b7a94b8);
               this.server
                  .getPlayerList()
                  .broadcastAll(
                     new ClientboundPlayerInfoUpdatePacket(EnumSet.of(ClientboundPlayerInfoUpdatePacket.Action.INITIALIZE_CHAT), List.of(this.player))
                  );
            }
         );
   }

   @Override
   public void handleSetBeaconPacket(ServerboundSetBeaconPacket arg0_m6e212697972e77b2) {
      PacketUtils.ensureRunningOnSameThread(arg0_m6e212697972e77b2, this, this.player.serverLevel());
      if (this.player.containerMenu instanceof BeaconMenu local2_1_m6e212697972e77b2) {
         if (!this.player.containerMenu.stillValid(this.player)) {
            LOGGER.debug("Player {} interacted with invalid menu {}", this.player, this.player.containerMenu);
            return;
         }

         local2_1_m6e212697972e77b2.updateEffects(arg0_m6e212697972e77b2.primary(), arg0_m6e212697972e77b2.secondary());
      }
   }

   @Override
   public void handleChunkBatchReceived(ServerboundChunkBatchReceivedPacket arg0_m39eccffd4830df8d) {
      PacketUtils.ensureRunningOnSameThread(arg0_m39eccffd4830df8d, this, this.player.serverLevel());
      this.chunkSender.onChunkBatchReceivedByClient(arg0_m39eccffd4830df8d.desiredChunksPerTick());
   }

   @Override
   public void tick() {
      if (this.ackBlockChangesUpTo > -1) {
         this.send(new ClientboundBlockChangedAckPacket(this.ackBlockChangesUpTo));
         this.ackBlockChangesUpTo = -1;
      }

      this.resetPosition();
      this.player.xo = this.player.getX();
      this.player.yo = this.player.getY();
      this.player.zo = this.player.getZ();
      this.player.doTick();
      this.player.absMoveTo(this.firstGoodX, this.firstGoodY, this.firstGoodZ, this.player.getYRot(), this.player.getXRot());
      this.tickCount++;
      this.knownMovePacketCount = this.receivedMovePacketCount;
      if (this.clientIsFloating && !this.player.isSleeping() && !this.player.isPassenger() && !this.player.isDeadOrDying()) {
         if (++this.aboveGroundTickCount > this.getMaximumFlyingTicks(this.player)) {
            LOGGER.warn("{} was kicked for floating too long!", this.player.getName().getString());
            this.disconnect(Component.translatable("multiplayer.disconnect.flying"));
            return;
         }
      } else {
         this.clientIsFloating = false;
         this.aboveGroundTickCount = 0;
      }

      this.lastVehicle = this.player.getRootVehicle();
      if (this.lastVehicle != this.player && this.lastVehicle.getControllingPassenger() == this.player) {
         this.vehicleFirstGoodX = this.lastVehicle.getX();
         this.vehicleFirstGoodY = this.lastVehicle.getY();
         this.vehicleFirstGoodZ = this.lastVehicle.getZ();
         this.vehicleLastGoodX = this.lastVehicle.getX();
         this.vehicleLastGoodY = this.lastVehicle.getY();
         this.vehicleLastGoodZ = this.lastVehicle.getZ();
         if (this.clientVehicleIsFloating && this.lastVehicle.getControllingPassenger() == this.player) {
            if (++this.aboveGroundVehicleTickCount > this.getMaximumFlyingTicks(this.lastVehicle)) {
               LOGGER.warn("{} was kicked for floating a vehicle too long!", this.player.getName().getString());
               this.disconnect(Component.translatable("multiplayer.disconnect.flying"));
               return;
            }
         } else {
            this.clientVehicleIsFloating = false;
            this.aboveGroundVehicleTickCount = 0;
         }
      } else {
         this.lastVehicle = null;
         this.clientVehicleIsFloating = false;
         this.aboveGroundVehicleTickCount = 0;
      }

      this.keepConnectionAlive();
      this.chatSpamThrottler.tick();
      this.dropSpamThrottler.tick();
      if (this.player.getLastActionTime() > 0L
         && this.server.getPlayerIdleTimeout() > 0
         && Util.getMillis() - this.player.getLastActionTime() > this.server.getPlayerIdleTimeout() * 1000L * 60L) {
         this.disconnect(Component.translatable("multiplayer.disconnect.idling"));
      }
   }

   public void switchToConfig() {
      this.waitingForSwitchToConfig = true;
      this.removePlayerFromWorld();
      this.send(ClientboundStartConfigurationPacket.INSTANCE);
      this.connection.setupOutboundProtocol(net.minecraft.network.protocol.configuration.ConfigurationProtocols.CLIENTBOUND);
   }

   @Override
   public void handleChatAck(ServerboundChatAckPacket arg0_mfd9585a65df40acb) {
      synchronized (this.lastSeenMessages) {
         if (!this.lastSeenMessages.applyOffset(arg0_mfd9585a65df40acb.offset())) {
            LOGGER.warn("Failed to validate message acknowledgements from {}", this.player.getName().getString());
            this.disconnect(CHAT_VALIDATION_FAILED);
         }
      }
   }

   private static boolean wasBlockPlacementAttempt(ServerPlayer arg0_m112e33175895be4a, ItemStack arg1_m112e33175895be4a) {
      if (arg1_m112e33175895be4a.isEmpty()) {
         return false;
      }

      Item local2_2_m112e33175895be4a = arg1_m112e33175895be4a.getItem();
      return (local2_2_m112e33175895be4a instanceof BlockItem || local2_2_m112e33175895be4a instanceof BucketItem)
         && !arg0_m112e33175895be4a.getCooldowns().isOnCooldown(arg1_m112e33175895be4a);
   }

   @Override
   public void handleChatCommand(ServerboundChatCommandPacket arg0_mddce8fd29e38ab9d) {
      this.tryHandleChat(arg0_mddce8fd29e38ab9d.command(), () -> {
         this.performUnsignedChatCommand(arg0_mddce8fd29e38ab9d.command());
         this.detectRateSpam();
      });
   }

   @FunctionalInterface
   interface EntityInteraction {
      InteractionResult run(ServerPlayer var1, Entity var2, InteractionHand var3);
   }
}
