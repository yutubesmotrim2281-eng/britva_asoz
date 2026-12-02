package net.minecraft.client.multiplayer;

import baritone.utils.accessor.IPlayerControllerMP;
import britva.client.BritvaClient;
import britva.client.event.impl.ItemUseEvent;
import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.multiplayer.prediction.BlockStatePredictionHandler;
import net.minecraft.client.multiplayer.prediction.PredictiveAction;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerGamePacketListener;
import net.minecraft.network.protocol.game.ServerboundContainerButtonClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerSlotStateChangedPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundPickItemFromBlockPacket;
import net.minecraft.network.protocol.game.ServerboundPickItemFromEntityPacket;
import net.minecraft.network.protocol.game.ServerboundPlaceRecipePacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.StatsCounter;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.GameMasterBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.apache.commons.lang3.mutable.MutableObject;
import org.slf4j.Logger;
import sg.ClientTraceLog;
import sg.HitParticleBursts;
import sg.BlockHitWaveState;
import sg.NeuroBoostCoordinator;
import sg.BotDebugLog;

@OnlyIn(Dist.CLIENT)
public class MultiPlayerGameMode implements IPlayerControllerMP {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final Minecraft minecraft;
   private final ClientPacketListener connection;
   private BlockPos destroyBlockPos = new BlockPos(-1, -1, -1);
   private ItemStack destroyingItem = ItemStack.EMPTY;
   private float destroyProgress;
   private float destroyTicks;
   private int destroyDelay;
   private boolean isDestroying;
   private GameType localPlayerMode = GameType.DEFAULT_MODE;
   @Nullable
   private GameType previousLocalPlayerMode;
   private int carriedIndex;
   private long britvaSpeedAt;

   public void tick() {
      this.ensureHasSentCarriedItem();
      if (this.connection.getConnection().isConnected()) {
         this.connection.getConnection().tick();
      } else {
         this.connection.getConnection().handleDisconnection();
      }
   }

   public void setLocalMode(GameType arg0_ma9d790baeae704d4, @Nullable GameType arg1_ma9d790baeae704d4) {
      this.localPlayerMode = arg0_ma9d790baeae704d4;
      this.previousLocalPlayerMode = arg1_ma9d790baeae704d4;
      this.localPlayerMode.updatePlayerAbilities(this.minecraft.player.getAbilities());
   }

   public void handlePickItemFromBlock(BlockPos arg0_m7e53266573e740b6, boolean arg1_m7e53266573e740b6) {
      if (!sg.NeuroBoostCoordinator.isControlledPlayer(this.minecraft.player)) {
         this.connection.send(new ServerboundPickItemFromBlockPacket(arg0_m7e53266573e740b6, arg1_m7e53266573e740b6));
      }
   }

   public void startPrediction(ClientLevel arg0_m4f048a9d54c76075, PredictiveAction arg1_m4f048a9d54c76075) {
      try (BlockStatePredictionHandler local3_1_m4f048a9d54c76075 = arg0_m4f048a9d54c76075.getBlockStatePredictionHandler().startPredicting()) {
         int local4_2_m4f048a9d54c76075 = local3_1_m4f048a9d54c76075.currentSequence();
         Packet<ServerGamePacketListener> local5_3_m4f048a9d54c76075 = arg1_m4f048a9d54c76075.predict(local4_2_m4f048a9d54c76075);
         this.connection.send(local5_3_m4f048a9d54c76075);
      }
   }

   @Override
   public float getDestroyProgress() {
      return this.destroyProgress;
   }

   public boolean startDestroyBlock(BlockPos arg0_mc09bb1bf9aba243f, Direction arg1_mc09bb1bf9aba243f) {
      if (sg.NeuroBoostCoordinator.isControlledPlayer(this.minecraft.player)) {
         return false;
      }

      if (this.minecraft.player.blockActionRestricted(this.minecraft.level, arg0_mc09bb1bf9aba243f, this.localPlayerMode)) {
         return false;
      }

      if (!this.minecraft.level.getWorldBorder().isWithinBounds(arg0_mc09bb1bf9aba243f)) {
         return false;
      }

      if (this.localPlayerMode.isCreative()) {
         BlockState local3_4_mc09bb1bf9aba243f = this.minecraft.level.getBlockState(arg0_mc09bb1bf9aba243f);
         this.minecraft.getTutorial().onDestroyBlock(this.minecraft.level, arg0_mc09bb1bf9aba243f, local3_4_mc09bb1bf9aba243f, 1.0F);
         this.startPrediction(
            this.minecraft.level,
            arg2_me1f3a5f50f86e7a2 -> {
               this.destroyBlock(arg0_mc09bb1bf9aba243f);
               return new ServerboundPlayerActionPacket(
                  ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK, arg0_mc09bb1bf9aba243f, arg1_mc09bb1bf9aba243f, arg2_me1f3a5f50f86e7a2
               );
            }
         );
         this.destroyDelay = 5;
      } else if (!this.isDestroying || !this.sameDestroyTarget(arg0_mc09bb1bf9aba243f)) {
         if (this.isDestroying) {
            this.connection
               .send(new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.ABORT_DESTROY_BLOCK, this.destroyBlockPos, arg1_mc09bb1bf9aba243f));
         }

         BlockState local3_9_mc09bb1bf9aba243f = this.minecraft.level.getBlockState(arg0_mc09bb1bf9aba243f);
         this.minecraft.getTutorial().onDestroyBlock(this.minecraft.level, arg0_mc09bb1bf9aba243f, local3_9_mc09bb1bf9aba243f, 0.0F);
         this.startPrediction(
            this.minecraft.level,
            arg3_m7e552541decc497d -> {
               boolean local5_3_m7e552541decc497d = !local3_9_mc09bb1bf9aba243f.isAir();
               if (local5_3_m7e552541decc497d && this.destroyProgress == 0.0F) {
                  local3_9_mc09bb1bf9aba243f.attack(this.minecraft.level, arg0_mc09bb1bf9aba243f, this.minecraft.player);
               }

               if (local5_3_m7e552541decc497d
                  && local3_9_mc09bb1bf9aba243f.getDestroyProgress(this.minecraft.player, this.minecraft.player.level(), arg0_mc09bb1bf9aba243f) >= 1.0F) {
                  this.destroyBlock(arg0_mc09bb1bf9aba243f);
               } else {
                  this.isDestroying = true;
                  this.destroyBlockPos = arg0_mc09bb1bf9aba243f;
                  this.destroyingItem = this.minecraft.player.getMainHandItem();
                  this.destroyProgress = 0.0F;
                  this.destroyTicks = 0.0F;
                  this.minecraft.level.destroyBlockProgress(this.minecraft.player.getId(), this.destroyBlockPos, this.getDestroyStage());
               }

               return new ServerboundPlayerActionPacket(
                  ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK, arg0_mc09bb1bf9aba243f, arg1_mc09bb1bf9aba243f, arg3_m7e552541decc497d
               );
            }
         );
      }

      return true;
   }

   @Override
   public BlockPos getCurrentBlock() {
      return this.destroyBlockPos;
   }

   public boolean hasMissTime() {
      return !this.localPlayerMode.isCreative();
   }

   public boolean hasInfiniteItems() {
      return this.localPlayerMode.isCreative();
   }

   public boolean canHurtPlayer() {
      return this.localPlayerMode.isSurvival();
   }

   public void handleInventoryButtonClick(int arg0_m095171328c1f1cb0, int arg1_m095171328c1f1cb0) {
      this.connection.send(new ServerboundContainerButtonClickPacket(arg0_m095171328c1f1cb0, arg1_m095171328c1f1cb0));
   }

   private InteractionResult performUseItemOn(LocalPlayer arg0_mb1bf013504a6bf3f, InteractionHand arg1_mb1bf013504a6bf3f, BlockHitResult arg2_mb1bf013504a6bf3f) {
      BlockPos local4_1_mb1bf013504a6bf3f = arg2_mb1bf013504a6bf3f.getBlockPos();
      ItemStack local5_2_mb1bf013504a6bf3f = arg0_mb1bf013504a6bf3f.getItemInHand(arg1_mb1bf013504a6bf3f);
      if (this.localPlayerMode == GameType.SPECTATOR) {
         return InteractionResult.CONSUME;
      }

      boolean local6_7_mb1bf013504a6bf3f = !arg0_mb1bf013504a6bf3f.getMainHandItem().isEmpty() || !arg0_mb1bf013504a6bf3f.getOffhandItem().isEmpty();
      boolean local7_10_mb1bf013504a6bf3f = arg0_mb1bf013504a6bf3f.isSecondaryUseActive() && local6_7_mb1bf013504a6bf3f;
      if (!local7_10_mb1bf013504a6bf3f) {
         BlockState local8_11_mb1bf013504a6bf3f = this.minecraft.level.getBlockState(local4_1_mb1bf013504a6bf3f);
         if (!this.connection.isFeatureEnabled(local8_11_mb1bf013504a6bf3f.getBlock().requiredFeatures())) {
            return InteractionResult.FAIL;
         }

         InteractionResult local9_13_mb1bf013504a6bf3f = local8_11_mb1bf013504a6bf3f.useItemOn(
            arg0_mb1bf013504a6bf3f.getItemInHand(arg1_mb1bf013504a6bf3f),
            this.minecraft.level,
            arg0_mb1bf013504a6bf3f,
            arg1_mb1bf013504a6bf3f,
            arg2_mb1bf013504a6bf3f
         );
         if (local9_13_mb1bf013504a6bf3f.consumesAction()) {
            return local9_13_mb1bf013504a6bf3f;
         }

         if (local9_13_mb1bf013504a6bf3f instanceof InteractionResult.TryEmptyHandInteraction && arg1_mb1bf013504a6bf3f == InteractionHand.MAIN_HAND) {
            InteractionResult local10_15_mb1bf013504a6bf3f = local8_11_mb1bf013504a6bf3f.useWithoutItem(
               this.minecraft.level, arg0_mb1bf013504a6bf3f, arg2_mb1bf013504a6bf3f
            );
            if (local10_15_mb1bf013504a6bf3f.consumesAction()) {
               return local10_15_mb1bf013504a6bf3f;
            }
         }
      }

      if (!local5_2_mb1bf013504a6bf3f.isEmpty() && !arg0_mb1bf013504a6bf3f.getCooldowns().isOnCooldown(local5_2_mb1bf013504a6bf3f)) {
         UseOnContext local8_17_mb1bf013504a6bf3f = new UseOnContext(arg0_mb1bf013504a6bf3f, arg1_mb1bf013504a6bf3f, arg2_mb1bf013504a6bf3f);
         InteractionResult local9_19_mb1bf013504a6bf3f;
         if (this.localPlayerMode.isCreative()) {
            int local10_18_mb1bf013504a6bf3f = local5_2_mb1bf013504a6bf3f.getCount();
            local9_19_mb1bf013504a6bf3f = local5_2_mb1bf013504a6bf3f.useOn(local8_17_mb1bf013504a6bf3f);
            local5_2_mb1bf013504a6bf3f.setCount(local10_18_mb1bf013504a6bf3f);
         } else {
            local9_19_mb1bf013504a6bf3f = local5_2_mb1bf013504a6bf3f.useOn(local8_17_mb1bf013504a6bf3f);
         }

         return local9_19_mb1bf013504a6bf3f;
      } else {
         return InteractionResult.PASS;
      }
   }

   public boolean isAlwaysFlying() {
      return this.localPlayerMode == GameType.SPECTATOR;
   }

   @Override
   public int getCarriedIndex() {
      return this.carriedIndex;
   }

   public void handleInventoryMouseClick(
      int arg0_mba8202e8349daf1e, int arg1_mba8202e8349daf1e, int arg2_mba8202e8349daf1e, ClickType arg3_mba8202e8349daf1e, Player arg4_mba8202e8349daf1e
   ) {
      if (!sg.NeuroBoostCoordinator.isControlledPlayer(arg4_mba8202e8349daf1e)) {
         AbstractContainerMenu local6_2_mba8202e8349daf1e = arg4_mba8202e8349daf1e.containerMenu;
         if (arg0_mba8202e8349daf1e != local6_2_mba8202e8349daf1e.containerId) {
            LOGGER.warn("Ignoring click in mismatching container. Click in {}, player has {}.", arg0_mba8202e8349daf1e, local6_2_mba8202e8349daf1e.containerId);
         } else {
            NonNullList<Slot> local7_4_mba8202e8349daf1e = local6_2_mba8202e8349daf1e.slots;
            int local8_5_mba8202e8349daf1e = local7_4_mba8202e8349daf1e.size();
            List<ItemStack> local9_6_mba8202e8349daf1e = Lists.newArrayListWithCapacity(local8_5_mba8202e8349daf1e);

            for (Slot local11_8_mba8202e8349daf1e : local7_4_mba8202e8349daf1e) {
               local9_6_mba8202e8349daf1e.add(local11_8_mba8202e8349daf1e.getItem().copy());
            }

            local6_2_mba8202e8349daf1e.clicked(arg1_mba8202e8349daf1e, arg2_mba8202e8349daf1e, arg3_mba8202e8349daf1e, arg4_mba8202e8349daf1e);
            Int2ObjectMap<ItemStack> local10_11_mba8202e8349daf1e = new Int2ObjectOpenHashMap<>();

            for (int local11_12_mba8202e8349daf1e = 0; local11_12_mba8202e8349daf1e < local8_5_mba8202e8349daf1e; local11_12_mba8202e8349daf1e++) {
               ItemStack local12_13_mba8202e8349daf1e = local9_6_mba8202e8349daf1e.get(local11_12_mba8202e8349daf1e);
               ItemStack local13_14_mba8202e8349daf1e = local7_4_mba8202e8349daf1e.get(local11_12_mba8202e8349daf1e).getItem();
               if (!ItemStack.matches(local12_13_mba8202e8349daf1e, local13_14_mba8202e8349daf1e)) {
                  local10_11_mba8202e8349daf1e.put(local11_12_mba8202e8349daf1e, local13_14_mba8202e8349daf1e.copy());
               }
            }

            this.connection
               .send(
                  new ServerboundContainerClickPacket(
                     arg0_mba8202e8349daf1e,
                     local6_2_mba8202e8349daf1e.getStateId(),
                     arg1_mba8202e8349daf1e,
                     arg2_mba8202e8349daf1e,
                     arg3_mba8202e8349daf1e,
                     local6_2_mba8202e8349daf1e.getCarried().copy(),
                     local10_11_mba8202e8349daf1e
                  )
               );
         }
      }
   }

   public void handleCreativeModeItemAdd(ItemStack arg0_mb2b91e61ae33c778, int arg1_mb2b91e61ae33c778) {
      if (this.localPlayerMode.isCreative() && this.connection.isFeatureEnabled(arg0_mb2b91e61ae33c778.getItem().requiredFeatures())) {
         this.connection.send(new ServerboundSetCreativeModeSlotPacket(arg1_mb2b91e61ae33c778, arg0_mb2b91e61ae33c778));
      }
   }

   @Override
   public int getDestroyDelay() {
      return this.destroyDelay;
   }

   public InteractionResult useItemOn(LocalPlayer arg0_m3c54ea32bb96f77b, InteractionHand arg1_m3c54ea32bb96f77b, BlockHitResult arg2_m3c54ea32bb96f77b) {
      if (sg.NeuroBoostCoordinator.isControlledPlayer(arg0_m3c54ea32bb96f77b)) {
         return InteractionResult.PASS;
      }

      this.ensureHasSentCarriedItem();
      if (!this.minecraft.level.getWorldBorder().isWithinBounds(arg2_m3c54ea32bb96f77b.getBlockPos())) {
         return InteractionResult.FAIL;
      }

      MutableObject<InteractionResult> local4_3_m3c54ea32bb96f77b = new MutableObject<>();
      this.startPrediction(this.minecraft.level, arg4_m6248c67c88bae873 -> {
         local4_3_m3c54ea32bb96f77b.setValue(this.performUseItemOn(arg0_m3c54ea32bb96f77b, arg1_m3c54ea32bb96f77b, arg2_m3c54ea32bb96f77b));
         return new ServerboundUseItemOnPacket(arg1_m3c54ea32bb96f77b, arg2_m3c54ea32bb96f77b, arg4_m6248c67c88bae873);
      });
      return local4_3_m3c54ea32bb96f77b.getValue();
   }

   public void attack(Player arg0_m9aa8656f70fc4d37, Entity arg1_m9aa8656f70fc4d37) {
      if (!sg.NeuroBoostCoordinator.isControlledPlayer(arg0_m9aa8656f70fc4d37)) {
         this.ensureHasSentCarriedItem();
         this.connection.send(ServerboundInteractPacket.createAttackPacket(arg1_m9aa8656f70fc4d37, arg0_m9aa8656f70fc4d37.isShiftKeyDown()));
         if (this.localPlayerMode != GameType.SPECTATOR) {
            sg.HitParticleBursts.spawnForEntity(arg1_m9aa8656f70fc4d37, arg0_m9aa8656f70fc4d37.level().getGameTime());
            sg.BlockHitWaveState.recordAttack(arg1_m9aa8656f70fc4d37.getId(), arg0_m9aa8656f70fc4d37.level().getGameTime());
            arg0_m9aa8656f70fc4d37.attack(arg1_m9aa8656f70fc4d37);
            arg0_m9aa8656f70fc4d37.resetAttackStrengthTicker();
         }
      }
   }

   public GameType getPlayerMode() {
      return this.localPlayerMode;
   }

   public InteractionResult interactAt(
      Player arg0_mc86c60370e4643a4, Entity arg1_mc86c60370e4643a4, EntityHitResult arg2_mc86c60370e4643a4, InteractionHand arg3_mc86c60370e4643a4
   ) {
      if (sg.NeuroBoostCoordinator.isControlledPlayer(arg0_mc86c60370e4643a4)) {
         return InteractionResult.PASS;
      }

      this.ensureHasSentCarriedItem();
      Vec3 local5_2_mc86c60370e4643a4 = arg2_mc86c60370e4643a4.getLocation()
         .subtract(arg1_mc86c60370e4643a4.getX(), arg1_mc86c60370e4643a4.getY(), arg1_mc86c60370e4643a4.getZ());
      this.connection
         .send(
            ServerboundInteractPacket.createInteractionPacket(
               arg1_mc86c60370e4643a4, arg0_mc86c60370e4643a4.isShiftKeyDown(), arg3_mc86c60370e4643a4, local5_2_mc86c60370e4643a4
            )
         );
      return this.localPlayerMode == GameType.SPECTATOR
         ? InteractionResult.PASS
         : arg1_mc86c60370e4643a4.interactAt(arg0_mc86c60370e4643a4, local5_2_mc86c60370e4643a4, arg3_mc86c60370e4643a4);
   }

   @Nullable
   public GameType getPreviousPlayerMode() {
      return this.previousLocalPlayerMode;
   }

   public boolean destroyBlock(BlockPos arg0_m802e45771b0a1cd6) {
      if (this.minecraft.player.blockActionRestricted(this.minecraft.level, arg0_m802e45771b0a1cd6, this.localPlayerMode)) {
         return false;
      }

      Level local2_2_m802e45771b0a1cd6 = this.minecraft.level;
      BlockState local3_3_m802e45771b0a1cd6 = local2_2_m802e45771b0a1cd6.getBlockState(arg0_m802e45771b0a1cd6);
      if (!this.minecraft
         .player
         .getMainHandItem()
         .getItem()
         .canAttackBlock(local3_3_m802e45771b0a1cd6, local2_2_m802e45771b0a1cd6, arg0_m802e45771b0a1cd6, this.minecraft.player)) {
         return false;
      }

      Block local4_5_m802e45771b0a1cd6 = local3_3_m802e45771b0a1cd6.getBlock();
      if (local4_5_m802e45771b0a1cd6 instanceof GameMasterBlock && !this.minecraft.player.canUseGameMasterBlocks()) {
         return false;
      }

      if (local3_3_m802e45771b0a1cd6.isAir()) {
         return false;
      }

      local4_5_m802e45771b0a1cd6.playerWillDestroy(local2_2_m802e45771b0a1cd6, arg0_m802e45771b0a1cd6, local3_3_m802e45771b0a1cd6, this.minecraft.player);
      FluidState local5_8_m802e45771b0a1cd6 = local2_2_m802e45771b0a1cd6.getFluidState(arg0_m802e45771b0a1cd6);
      boolean local6_9_m802e45771b0a1cd6 = local2_2_m802e45771b0a1cd6.setBlock(arg0_m802e45771b0a1cd6, local5_8_m802e45771b0a1cd6.createLegacyBlock(), 11);
      if (local6_9_m802e45771b0a1cd6) {
         local4_5_m802e45771b0a1cd6.destroy(local2_2_m802e45771b0a1cd6, arg0_m802e45771b0a1cd6, local3_3_m802e45771b0a1cd6);
      }

      return local6_9_m802e45771b0a1cd6;
   }

   public void setLocalMode(GameType arg0_ma97a52dd14bbd1a0) {
      if (arg0_ma97a52dd14bbd1a0 != this.localPlayerMode) {
         this.previousLocalPlayerMode = this.localPlayerMode;
      }

      this.localPlayerMode = arg0_ma97a52dd14bbd1a0;
      this.localPlayerMode.updatePlayerAbilities(this.minecraft.player.getAbilities());
   }

   @Override
   public void setIsHittingBlock(boolean arg0_ma5e996c5f0584e38) {
      this.isDestroying = arg0_ma5e996c5f0584e38;
   }

   public void handlePlaceRecipe(int arg0_mc6a3888360daa1a6, RecipeDisplayId arg1_mc6a3888360daa1a6, boolean arg2_mc6a3888360daa1a6) {
      this.connection.send(new ServerboundPlaceRecipePacket(arg0_mc6a3888360daa1a6, arg1_mc6a3888360daa1a6, arg2_mc6a3888360daa1a6));
   }

   private boolean sameDestroyTarget(BlockPos arg0_m4737a0f65e0b65e4) {
      ItemStack local2_1_m4737a0f65e0b65e4 = this.minecraft.player.getMainHandItem();
      return arg0_m4737a0f65e0b65e4.equals(this.destroyBlockPos) && ItemStack.isSameItemSameComponents(local2_1_m4737a0f65e0b65e4, this.destroyingItem);
   }

   public boolean continueDestroyBlock(BlockPos arg0_mae8ad87f86f20c0e, Direction arg1_mae8ad87f86f20c0e) {
      if (sg.NeuroBoostCoordinator.isControlledPlayer(this.minecraft.player)) {
         return false;
      }

      this.ensureHasSentCarriedItem();
      if (this.destroyDelay > 0) {
         this.destroyDelay--;
         return true;
      }

      if (this.localPlayerMode.isCreative() && this.minecraft.level.getWorldBorder().isWithinBounds(arg0_mae8ad87f86f20c0e)) {
         this.destroyDelay = 5;
         BlockState local3_3_mae8ad87f86f20c0e = this.minecraft.level.getBlockState(arg0_mae8ad87f86f20c0e);
         this.minecraft.getTutorial().onDestroyBlock(this.minecraft.level, arg0_mae8ad87f86f20c0e, local3_3_mae8ad87f86f20c0e, 1.0F);
         this.startPrediction(
            this.minecraft.level,
            arg2_md2d8c7b3ad45ef8f -> {
               this.destroyBlock(arg0_mae8ad87f86f20c0e);
               return new ServerboundPlayerActionPacket(
                  ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK, arg0_mae8ad87f86f20c0e, arg1_mae8ad87f86f20c0e, arg2_md2d8c7b3ad45ef8f
               );
            }
         );
         return true;
      }

      if (this.sameDestroyTarget(arg0_mae8ad87f86f20c0e)) {
         BlockState local3_5_mae8ad87f86f20c0e = this.minecraft.level.getBlockState(arg0_mae8ad87f86f20c0e);
         if (local3_5_mae8ad87f86f20c0e.isAir()) {
            this.isDestroying = false;
            return false;
         }

         float local4_7_mae8ad87f86f20c0e = local3_5_mae8ad87f86f20c0e.getDestroyProgress(
            this.minecraft.player, this.minecraft.player.level(), arg0_mae8ad87f86f20c0e
         );
         this.britvaTraceSpeed(local3_5_mae8ad87f86f20c0e, local4_7_mae8ad87f86f20c0e);
         this.destroyProgress += local4_7_mae8ad87f86f20c0e;
         if (this.destroyTicks % 4.0F == 0.0F) {
            SoundType local5_8_mae8ad87f86f20c0e = local3_5_mae8ad87f86f20c0e.getSoundType();
            this.minecraft
               .getSoundManager()
               .play(
                  new SimpleSoundInstance(
                     local5_8_mae8ad87f86f20c0e.getHitSound(),
                     SoundSource.BLOCKS,
                     (local5_8_mae8ad87f86f20c0e.getVolume() + 1.0F) / 8.0F,
                     local5_8_mae8ad87f86f20c0e.getPitch() * 0.5F,
                     SoundInstance.createUnseededRandom(),
                     arg0_mae8ad87f86f20c0e
                  )
               );
         }

         this.destroyTicks++;
         this.minecraft
            .getTutorial()
            .onDestroyBlock(this.minecraft.level, arg0_mae8ad87f86f20c0e, local3_5_mae8ad87f86f20c0e, Mth.clamp(this.destroyProgress, 0.0F, 1.0F));
         if (this.destroyProgress >= 1.0F) {
            this.isDestroying = false;
            this.startPrediction(
               this.minecraft.level,
               arg2_mdcb0f3eb41f859da -> {
                  this.destroyBlock(arg0_mae8ad87f86f20c0e);
                  return new ServerboundPlayerActionPacket(
                     ServerboundPlayerActionPacket.Action.STOP_DESTROY_BLOCK, arg0_mae8ad87f86f20c0e, arg1_mae8ad87f86f20c0e, arg2_mdcb0f3eb41f859da
                  );
               }
            );
            this.destroyProgress = 0.0F;
            this.destroyTicks = 0.0F;
            this.destroyDelay = 5;
         }

         this.minecraft.level.destroyBlockProgress(this.minecraft.player.getId(), this.destroyBlockPos, this.getDestroyStage());
         return true;
      } else {
         return this.startDestroyBlock(arg0_mae8ad87f86f20c0e, arg1_mae8ad87f86f20c0e);
      }
   }

   public void handleSlotStateChanged(int arg0_m499e8675cb196ae1, int arg1_m499e8675cb196ae1, boolean arg2_m499e8675cb196ae1) {
      this.connection.send(new ServerboundContainerSlotStateChangedPacket(arg0_m499e8675cb196ae1, arg1_m499e8675cb196ae1, arg2_m499e8675cb196ae1));
   }

   public LocalPlayer createPlayer(ClientLevel arg0_m8b7ed28d4433ae7f, StatsCounter arg1_m8b7ed28d4433ae7f, ClientRecipeBook arg2_m8b7ed28d4433ae7f) {
      return this.createPlayer(arg0_m8b7ed28d4433ae7f, arg1_m8b7ed28d4433ae7f, arg2_m8b7ed28d4433ae7f, false, false);
   }

   public void handlePickItemFromEntity(Entity arg0_ma5518eacdb8cfe58, boolean arg1_ma5518eacdb8cfe58) {
      if (!sg.NeuroBoostCoordinator.isControlledPlayer(this.minecraft.player)) {
         this.connection.send(new ServerboundPickItemFromEntityPacket(arg0_ma5518eacdb8cfe58.getId(), arg1_ma5518eacdb8cfe58));
      }
   }

   public boolean extendedReach() {
      return this.localPlayerMode.isCreative();
   }

   public void adjustPlayer(Player arg0_m47db7bbb37fce708) {
      this.localPlayerMode.updatePlayerAbilities(arg0_m47db7bbb37fce708.getAbilities());
   }

   public MultiPlayerGameMode(Minecraft arg0_m5944f3a7f5ddac97, ClientPacketListener arg1_m5944f3a7f5ddac97) {
      this.minecraft = arg0_m5944f3a7f5ddac97;
      this.connection = arg1_m5944f3a7f5ddac97;
   }

   public boolean isDestroying() {
      return this.isDestroying;
   }

   @Override
   public boolean isHittingBlock() {
      return this.isDestroying;
   }

   public void stopDestroyBlock() {
      if (sg.NeuroBoostCoordinator.isControlledPlayer(this.minecraft.player)) {
         this.isDestroying = false;
         this.destroyProgress = 0.0F;
      } else {
         if (this.isDestroying) {
            BlockState local1_2_m02c3703543fd7d90 = this.minecraft.level.getBlockState(this.destroyBlockPos);
            this.minecraft.getTutorial().onDestroyBlock(this.minecraft.level, this.destroyBlockPos, local1_2_m02c3703543fd7d90, -1.0F);
            this.connection
               .send(new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.ABORT_DESTROY_BLOCK, this.destroyBlockPos, Direction.DOWN));
            this.isDestroying = false;
            this.destroyProgress = 0.0F;
            this.minecraft.level.destroyBlockProgress(this.minecraft.player.getId(), this.destroyBlockPos, -1);
            this.minecraft.player.resetAttackStrengthTicker();
         }
      }
   }

   public InteractionResult useItem(Player arg0_m78ffe5057dd22fe3, InteractionHand arg1_m78ffe5057dd22fe3) {
      if (sg.NeuroBoostCoordinator.isControlledPlayer(arg0_m78ffe5057dd22fe3)) {
         return InteractionResult.PASS;
      }

      ItemUseEvent local3_2_m78ffe5057dd22fe3 = new ItemUseEvent(arg1_m78ffe5057dd22fe3);
      BritvaClient.getInstance().getEventBus().post(local3_2_m78ffe5057dd22fe3);
      if (local3_2_m78ffe5057dd22fe3.isCancelled()) {
         return InteractionResult.PASS;
      }

      if (this.localPlayerMode == GameType.SPECTATOR) {
         return InteractionResult.PASS;
      }

      this.ensureHasSentCarriedItem();
      MutableObject<InteractionResult> local4_5_m78ffe5057dd22fe3 = new MutableObject<>();
      this.startPrediction(
         this.minecraft.level,
         arg3_m44cb86db23a196d2 -> {
            ServerboundUseItemPacket local5_1_m44cb86db23a196d2 = new ServerboundUseItemPacket(
               arg1_m78ffe5057dd22fe3, arg3_m44cb86db23a196d2, arg0_m78ffe5057dd22fe3.getYRot(), arg0_m78ffe5057dd22fe3.getXRot()
            );
            ItemStack local6_2_m44cb86db23a196d2 = arg0_m78ffe5057dd22fe3.getItemInHand(arg1_m78ffe5057dd22fe3);
            if (arg0_m78ffe5057dd22fe3.getCooldowns().isOnCooldown(local6_2_m44cb86db23a196d2)) {
               local4_5_m78ffe5057dd22fe3.setValue(InteractionResult.PASS);
               return local5_1_m44cb86db23a196d2;
            }

            InteractionResult local7_4_m44cb86db23a196d2 = local6_2_m44cb86db23a196d2.use(this.minecraft.level, arg0_m78ffe5057dd22fe3, arg1_m78ffe5057dd22fe3);
            ItemStack local8_6_m44cb86db23a196d2;
            if (local7_4_m44cb86db23a196d2 instanceof InteractionResult.Success local9_5_m44cb86db23a196d2) {
               local8_6_m44cb86db23a196d2 = Objects.requireNonNullElseGet(
                  local9_5_m44cb86db23a196d2.heldItemTransformedTo(), () -> arg0_m78ffe5057dd22fe3.getItemInHand(arg1_m78ffe5057dd22fe3)
               );
            } else {
               local8_6_m44cb86db23a196d2 = arg0_m78ffe5057dd22fe3.getItemInHand(arg1_m78ffe5057dd22fe3);
            }

            if (local8_6_m44cb86db23a196d2 != local6_2_m44cb86db23a196d2) {
               arg0_m78ffe5057dd22fe3.setItemInHand(arg1_m78ffe5057dd22fe3, local8_6_m44cb86db23a196d2);
            }

            local4_5_m78ffe5057dd22fe3.setValue(local7_4_m44cb86db23a196d2);
            return local5_1_m44cb86db23a196d2;
         }
      );
      return local4_5_m78ffe5057dd22fe3.getValue();
   }

   private void ensureHasSentCarriedItem() {
      if (sg.NeuroBoostCoordinator.isControlledPlayer(this.minecraft.player)) {
         this.carriedIndex = this.minecraft.player.getInventory().selected;
      } else {
         int local1_2_m22c34556860533c9 = this.minecraft.player.getInventory().selected;
         if (local1_2_m22c34556860533c9 != this.carriedIndex) {
            this.carriedIndex = local1_2_m22c34556860533c9;
            this.connection.send(new ServerboundSetCarriedItemPacket(this.carriedIndex));
         }
      }
   }

   public boolean hasExperience() {
      return this.localPlayerMode.isSurvival();
   }

   public boolean isServerControlledInventory() {
      return this.minecraft.player.isPassenger() && this.minecraft.player.getVehicle() instanceof HasCustomInventoryScreen;
   }

   public LocalPlayer createPlayer(
      ClientLevel arg0_m58b6ac414a8b40c6,
      StatsCounter arg1_m58b6ac414a8b40c6,
      ClientRecipeBook arg2_m58b6ac414a8b40c6,
      boolean arg3_m58b6ac414a8b40c6,
      boolean arg4_m58b6ac414a8b40c6
   ) {
      return new LocalPlayer(
         this.minecraft,
         arg0_m58b6ac414a8b40c6,
         this.connection,
         arg1_m58b6ac414a8b40c6,
         arg2_m58b6ac414a8b40c6,
         arg3_m58b6ac414a8b40c6,
         arg4_m58b6ac414a8b40c6
      );
   }

   public InteractionResult interact(Player arg0_m39691c6e1c134f80, Entity arg1_m39691c6e1c134f80, InteractionHand arg2_m39691c6e1c134f80) {
      if (sg.NeuroBoostCoordinator.isControlledPlayer(arg0_m39691c6e1c134f80)) {
         return InteractionResult.PASS;
      }

      this.ensureHasSentCarriedItem();
      this.connection
         .send(ServerboundInteractPacket.createInteractionPacket(arg1_m39691c6e1c134f80, arg0_m39691c6e1c134f80.isShiftKeyDown(), arg2_m39691c6e1c134f80));
      return this.localPlayerMode == GameType.SPECTATOR
         ? InteractionResult.PASS
         : arg0_m39691c6e1c134f80.interactOn(arg1_m39691c6e1c134f80, arg2_m39691c6e1c134f80);
   }

   @Override
   public void callSyncCurrentPlayItem() {
      this.ensureHasSentCarriedItem();
   }

   public int getDestroyStage() {
      return this.destroyProgress > 0.0F ? (int)(this.destroyProgress * 10.0F) : -1;
   }

   @Override
   public void setDestroyDelay(int arg0_mc3e98df600a1fef6) {
      this.destroyDelay = arg0_mc3e98df600a1fef6;
   }

   public void handleCreativeModeItemDrop(ItemStack arg0_m1eef87c5ed442de1) {
      boolean local2_3_m1eef87c5ed442de1 = this.minecraft.screen instanceof AbstractContainerScreen
         && !(this.minecraft.screen instanceof CreativeModeInventoryScreen);
      if (this.localPlayerMode.isCreative()
         && !local2_3_m1eef87c5ed442de1
         && !arg0_m1eef87c5ed442de1.isEmpty()
         && this.connection.isFeatureEnabled(arg0_m1eef87c5ed442de1.getItem().requiredFeatures())) {
         this.connection.send(new ServerboundSetCreativeModeSlotPacket(-1, arg0_m1eef87c5ed442de1));
         this.minecraft.player.getDropSpamThrottler().increment();
      }
   }

   public void releaseUsingItem(Player arg0_m3a6206ad03923177) {
      if (sg.NeuroBoostCoordinator.isControlledPlayer(arg0_m3a6206ad03923177)) {
         arg0_m3a6206ad03923177.releaseUsingItem();
      } else {
         this.ensureHasSentCarriedItem();
         this.connection.send(new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.RELEASE_USE_ITEM, BlockPos.ZERO, Direction.DOWN));
         arg0_m3a6206ad03923177.releaseUsingItem();
      }
   }

   private void britvaTraceSpeed(BlockState arg0_mcd51cb9c10f4d09d, float arg1_mcd51cb9c10f4d09d) {
      long local3_1_mcd51cb9c10f4d09d = System.currentTimeMillis();
      if (local3_1_mcd51cb9c10f4d09d - this.britvaSpeedAt >= 1000L) {
         this.britvaSpeedAt = local3_1_mcd51cb9c10f4d09d;
         LocalPlayer local5_3_mcd51cb9c10f4d09d = this.minecraft.player;
         if (local5_3_mcd51cb9c10f4d09d != null) {
            if (sg.BotDebugLog.isEnabled()) {
               try {
                  float local6_8_mcd51cb9c10f4d09d = arg1_mcd51cb9c10f4d09d <= 0.0F ? -1.0F : 1.0F / arg1_mcd51cb9c10f4d09d / 20.0F;
                  sg.ClientTraceLog.log(
                     "dig",
                     "скорость по "
                        + arg0_mcd51cb9c10f4d09d.getBlock()
                        + ": инвентарь="
                        + local5_3_mcd51cb9c10f4d09d.getInventory().getDestroySpeed(arg0_mcd51cb9c10f4d09d)
                        + ", эффективность="
                        + local5_3_mcd51cb9c10f4d09d.getAttributeValue(Attributes.MINING_EFFICIENCY)
                        + ", множитель="
                        + local5_3_mcd51cb9c10f4d09d.getAttributeValue(Attributes.BLOCK_BREAK_SPEED)
                        + ", итого="
                        + local5_3_mcd51cb9c10f4d09d.getDestroySpeed(arg0_mcd51cb9c10f4d09d)
                        + ", прочность="
                        + arg0_mcd51cb9c10f4d09d.getDestroySpeed(local5_3_mcd51cb9c10f4d09d.level(), BlockPos.ZERO)
                        + ", инструмент подходит="
                        + local5_3_mcd51cb9c10f4d09d.hasCorrectToolForDrops(arg0_mcd51cb9c10f4d09d)
                        + ", на земле="
                        + local5_3_mcd51cb9c10f4d09d.onGround()
                        + ", голова в воде="
                        + local5_3_mcd51cb9c10f4d09d.isEyeInFluid(FluidTags.WATER)
                        + ", в руке="
                        + local5_3_mcd51cb9c10f4d09d.getMainHandItem().getItem()
                        + ", ник="
                        + local5_3_mcd51cb9c10f4d09d.getGameProfile().getName()
                        + ", слот="
                        + local5_3_mcd51cb9c10f4d09d.getInventory().selected
                        + ", инструмент цел="
                        + (local5_3_mcd51cb9c10f4d09d.getMainHandItem().get(DataComponents.TOOL) != null)
                        + " -> "
                        + String.format(Locale.ROOT, "%.2f", local6_8_mcd51cb9c10f4d09d)
                        + " с"
                  );
               } catch (Throwable var7) {
               }
            }
         }
      }
   }
}
