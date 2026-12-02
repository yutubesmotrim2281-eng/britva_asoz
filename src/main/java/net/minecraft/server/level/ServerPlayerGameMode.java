package net.minecraft.server.level;

import com.mojang.logging.LogUtils;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.GameMasterBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

public class ServerPlayerGameMode {
   private static final Logger LOGGER = LogUtils.getLogger();
   protected ServerLevel level;
   protected final ServerPlayer player;
   private GameType gameModeForPlayer = GameType.DEFAULT_MODE;
   @Nullable
   private GameType previousGameModeForPlayer;
   private boolean isDestroyingBlock;
   private int destroyProgressStart;
   private BlockPos destroyPos = BlockPos.ZERO;
   private int gameTicks;
   private boolean hasDelayedDestroy;
   private BlockPos delayedDestroyPos = BlockPos.ZERO;
   private int delayedTickStart;
   private int lastSentState = -1;

   public void tick() {
      this.gameTicks++;
      if (this.hasDelayedDestroy) {
         BlockState local1_1_m4de25cbba7f28f2f = this.level.getBlockState(this.delayedDestroyPos);
         if (local1_1_m4de25cbba7f28f2f.isAir()) {
            this.hasDelayedDestroy = false;
         } else {
            float local2_3_m4de25cbba7f28f2f = this.incrementDestroyProgress(local1_1_m4de25cbba7f28f2f, this.delayedDestroyPos, this.delayedTickStart);
            if (local2_3_m4de25cbba7f28f2f >= 1.0F) {
               this.hasDelayedDestroy = false;
               this.destroyBlock(this.delayedDestroyPos);
            }
         }
      } else if (this.isDestroyingBlock) {
         BlockState local1_6_m4de25cbba7f28f2f = this.level.getBlockState(this.destroyPos);
         if (local1_6_m4de25cbba7f28f2f.isAir()) {
            this.level.destroyBlockProgress(this.player.getId(), this.destroyPos, -1);
            this.lastSentState = -1;
            this.isDestroyingBlock = false;
         } else {
            this.incrementDestroyProgress(local1_6_m4de25cbba7f28f2f, this.destroyPos, this.destroyProgressStart);
         }
      }
   }

   public void setLevel(ServerLevel arg0_m8a6cc6ba8b3a8afc) {
      this.level = arg0_m8a6cc6ba8b3a8afc;
   }

   private float incrementDestroyProgress(BlockState arg0_mab3c84a6d4644ae9, BlockPos arg1_mab3c84a6d4644ae9, int arg2_mab3c84a6d4644ae9) {
      int local4_1_mab3c84a6d4644ae9 = this.gameTicks - arg2_mab3c84a6d4644ae9;
      float local5_2_mab3c84a6d4644ae9 = arg0_mab3c84a6d4644ae9.getDestroyProgress(this.player, this.player.level(), arg1_mab3c84a6d4644ae9)
         * (local4_1_mab3c84a6d4644ae9 + 1);
      int local6_3_mab3c84a6d4644ae9 = (int)(local5_2_mab3c84a6d4644ae9 * 10.0F);
      if (local6_3_mab3c84a6d4644ae9 != this.lastSentState) {
         this.level.destroyBlockProgress(this.player.getId(), arg1_mab3c84a6d4644ae9, local6_3_mab3c84a6d4644ae9);
         this.lastSentState = local6_3_mab3c84a6d4644ae9;
      }

      return local5_2_mab3c84a6d4644ae9;
   }

   public boolean changeGameModeForPlayer(GameType arg0_mbd9b951cace3a106) {
      if (arg0_mbd9b951cace3a106 == this.gameModeForPlayer) {
         return false;
      }

      this.setGameModeForPlayer(arg0_mbd9b951cace3a106, this.previousGameModeForPlayer);
      this.player.onUpdateAbilities();
      this.player
         .server
         .getPlayerList()
         .broadcastAll(new ClientboundPlayerInfoUpdatePacket(ClientboundPlayerInfoUpdatePacket.Action.UPDATE_GAME_MODE, this.player));
      this.level.updateSleepingPlayerList();
      if (arg0_mbd9b951cace3a106 == GameType.CREATIVE) {
         this.player.resetCurrentImpulseContext();
      }

      return true;
   }

   public ServerPlayerGameMode(ServerPlayer arg0_m1fb031d87d2e0ce5) {
      this.player = arg0_m1fb031d87d2e0ce5;
      this.level = arg0_m1fb031d87d2e0ce5.serverLevel();
   }

   public void handleBlockBreakAction(
      BlockPos arg0_m1f459ca215ac7889,
      ServerboundPlayerActionPacket.Action arg1_m1f459ca215ac7889,
      Direction arg2_m1f459ca215ac7889,
      int arg3_m1f459ca215ac7889,
      int arg4_m1f459ca215ac7889
   ) {
      if (!this.player.canInteractWithBlock(arg0_m1f459ca215ac7889, 1.0)) {
         this.debugLogging(arg0_m1f459ca215ac7889, false, arg4_m1f459ca215ac7889, "too far");
      } else if (arg0_m1f459ca215ac7889.getY() > arg3_m1f459ca215ac7889) {
         this.player.connection.send(new ClientboundBlockUpdatePacket(arg0_m1f459ca215ac7889, this.level.getBlockState(arg0_m1f459ca215ac7889)));
         this.debugLogging(arg0_m1f459ca215ac7889, false, arg4_m1f459ca215ac7889, "too high");
      } else if (arg1_m1f459ca215ac7889 == ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK) {
         if (!this.level.mayInteract(this.player, arg0_m1f459ca215ac7889)) {
            this.player.connection.send(new ClientboundBlockUpdatePacket(arg0_m1f459ca215ac7889, this.level.getBlockState(arg0_m1f459ca215ac7889)));
            this.debugLogging(arg0_m1f459ca215ac7889, false, arg4_m1f459ca215ac7889, "may not interact");
            return;
         }

         if (this.isCreative()) {
            this.destroyAndAck(arg0_m1f459ca215ac7889, arg4_m1f459ca215ac7889, "creative destroy");
            return;
         }

         if (this.player.blockActionRestricted(this.level, arg0_m1f459ca215ac7889, this.gameModeForPlayer)) {
            this.player.connection.send(new ClientboundBlockUpdatePacket(arg0_m1f459ca215ac7889, this.level.getBlockState(arg0_m1f459ca215ac7889)));
            this.debugLogging(arg0_m1f459ca215ac7889, false, arg4_m1f459ca215ac7889, "block action restricted");
            return;
         }

         this.destroyProgressStart = this.gameTicks;
         float local6_6_m1f459ca215ac7889 = 1.0F;
         BlockState local7_7_m1f459ca215ac7889 = this.level.getBlockState(arg0_m1f459ca215ac7889);
         if (!local7_7_m1f459ca215ac7889.isAir()) {
            EnchantmentHelper.onHitBlock(
               this.level,
               this.player.getMainHandItem(),
               this.player,
               this.player,
               EquipmentSlot.MAINHAND,
               Vec3.atCenterOf(arg0_m1f459ca215ac7889),
               local7_7_m1f459ca215ac7889,
               arg0_mc9eb8f581d8943c8 -> this.player.onEquippedItemBroken(arg0_mc9eb8f581d8943c8, EquipmentSlot.MAINHAND)
            );
            local7_7_m1f459ca215ac7889.attack(this.level, arg0_m1f459ca215ac7889, this.player);
            local6_6_m1f459ca215ac7889 = local7_7_m1f459ca215ac7889.getDestroyProgress(this.player, this.player.level(), arg0_m1f459ca215ac7889);
         }

         if (!local7_7_m1f459ca215ac7889.isAir() && local6_6_m1f459ca215ac7889 >= 1.0F) {
            this.destroyAndAck(arg0_m1f459ca215ac7889, arg4_m1f459ca215ac7889, "insta mine");
         } else {
            if (this.isDestroyingBlock) {
               this.player.connection.send(new ClientboundBlockUpdatePacket(this.destroyPos, this.level.getBlockState(this.destroyPos)));
               this.debugLogging(
                  arg0_m1f459ca215ac7889, false, arg4_m1f459ca215ac7889, "abort destroying since another started (client insta mine, server disagreed)"
               );
            }

            this.isDestroyingBlock = true;
            this.destroyPos = arg0_m1f459ca215ac7889.immutable();
            int local8_11_m1f459ca215ac7889 = (int)(local6_6_m1f459ca215ac7889 * 10.0F);
            this.level.destroyBlockProgress(this.player.getId(), arg0_m1f459ca215ac7889, local8_11_m1f459ca215ac7889);
            this.debugLogging(arg0_m1f459ca215ac7889, true, arg4_m1f459ca215ac7889, "actual start of destroying");
            this.lastSentState = local8_11_m1f459ca215ac7889;
         }
      } else if (arg1_m1f459ca215ac7889 == ServerboundPlayerActionPacket.Action.STOP_DESTROY_BLOCK) {
         if (arg0_m1f459ca215ac7889.equals(this.destroyPos)) {
            int local6_14_m1f459ca215ac7889 = this.gameTicks - this.destroyProgressStart;
            BlockState local7_15_m1f459ca215ac7889 = this.level.getBlockState(arg0_m1f459ca215ac7889);
            if (!local7_15_m1f459ca215ac7889.isAir()) {
               float local8_16_m1f459ca215ac7889 = local7_15_m1f459ca215ac7889.getDestroyProgress(this.player, this.player.level(), arg0_m1f459ca215ac7889)
                  * (local6_14_m1f459ca215ac7889 + 1);
               if (local8_16_m1f459ca215ac7889 >= 0.7F) {
                  this.isDestroyingBlock = false;
                  this.level.destroyBlockProgress(this.player.getId(), arg0_m1f459ca215ac7889, -1);
                  this.destroyAndAck(arg0_m1f459ca215ac7889, arg4_m1f459ca215ac7889, "destroyed");
                  return;
               }

               if (!this.hasDelayedDestroy) {
                  this.isDestroyingBlock = false;
                  this.hasDelayedDestroy = true;
                  this.delayedDestroyPos = arg0_m1f459ca215ac7889;
                  this.delayedTickStart = this.destroyProgressStart;
               }
            }
         }

         this.debugLogging(arg0_m1f459ca215ac7889, true, arg4_m1f459ca215ac7889, "stopped destroying");
      } else if (arg1_m1f459ca215ac7889 == ServerboundPlayerActionPacket.Action.ABORT_DESTROY_BLOCK) {
         this.isDestroyingBlock = false;
         if (!Objects.equals(this.destroyPos, arg0_m1f459ca215ac7889)) {
            LOGGER.warn("Mismatch in destroy block pos: {} {}", this.destroyPos, arg0_m1f459ca215ac7889);
            this.level.destroyBlockProgress(this.player.getId(), this.destroyPos, -1);
            this.debugLogging(arg0_m1f459ca215ac7889, true, arg4_m1f459ca215ac7889, "aborted mismatched destroying");
         }

         this.level.destroyBlockProgress(this.player.getId(), arg0_m1f459ca215ac7889, -1);
         this.debugLogging(arg0_m1f459ca215ac7889, true, arg4_m1f459ca215ac7889, "aborted destroying");
      }
   }

   private void debugLogging(BlockPos arg0_m212745ceedbbd8e0, boolean arg1_m212745ceedbbd8e0, int arg2_m212745ceedbbd8e0, String arg3_m212745ceedbbd8e0) {
   }

   public boolean isSurvival() {
      return this.gameModeForPlayer.isSurvival();
   }

   public InteractionResult useItem(
      ServerPlayer arg0_m9c7d779ca76bd7b4, Level arg1_m9c7d779ca76bd7b4, ItemStack arg2_m9c7d779ca76bd7b4, InteractionHand arg3_m9c7d779ca76bd7b4
   ) {
      if (this.gameModeForPlayer == GameType.SPECTATOR) {
         return InteractionResult.PASS;
      }

      if (arg0_m9c7d779ca76bd7b4.getCooldowns().isOnCooldown(arg2_m9c7d779ca76bd7b4)) {
         return InteractionResult.PASS;
      }

      int local5_3_m9c7d779ca76bd7b4 = arg2_m9c7d779ca76bd7b4.getCount();
      int local6_4_m9c7d779ca76bd7b4 = arg2_m9c7d779ca76bd7b4.getDamageValue();
      InteractionResult local7_5_m9c7d779ca76bd7b4 = arg2_m9c7d779ca76bd7b4.use(arg1_m9c7d779ca76bd7b4, arg0_m9c7d779ca76bd7b4, arg3_m9c7d779ca76bd7b4);
      ItemStack local8_7_m9c7d779ca76bd7b4;
      if (local7_5_m9c7d779ca76bd7b4 instanceof InteractionResult.Success local9_6_m9c7d779ca76bd7b4) {
         local8_7_m9c7d779ca76bd7b4 = Objects.requireNonNullElse(
            local9_6_m9c7d779ca76bd7b4.heldItemTransformedTo(), arg0_m9c7d779ca76bd7b4.getItemInHand(arg3_m9c7d779ca76bd7b4)
         );
      } else {
         local8_7_m9c7d779ca76bd7b4 = arg0_m9c7d779ca76bd7b4.getItemInHand(arg3_m9c7d779ca76bd7b4);
      }

      if (local8_7_m9c7d779ca76bd7b4 == arg2_m9c7d779ca76bd7b4
         && local8_7_m9c7d779ca76bd7b4.getCount() == local5_3_m9c7d779ca76bd7b4
         && local8_7_m9c7d779ca76bd7b4.getUseDuration(arg0_m9c7d779ca76bd7b4) <= 0
         && local8_7_m9c7d779ca76bd7b4.getDamageValue() == local6_4_m9c7d779ca76bd7b4) {
         return local7_5_m9c7d779ca76bd7b4;
      }

      if (local7_5_m9c7d779ca76bd7b4 instanceof InteractionResult.Fail
         && local8_7_m9c7d779ca76bd7b4.getUseDuration(arg0_m9c7d779ca76bd7b4) > 0
         && !arg0_m9c7d779ca76bd7b4.isUsingItem()) {
         return local7_5_m9c7d779ca76bd7b4;
      }

      if (arg2_m9c7d779ca76bd7b4 != local8_7_m9c7d779ca76bd7b4) {
         arg0_m9c7d779ca76bd7b4.setItemInHand(arg3_m9c7d779ca76bd7b4, local8_7_m9c7d779ca76bd7b4);
      }

      if (local8_7_m9c7d779ca76bd7b4.isEmpty()) {
         arg0_m9c7d779ca76bd7b4.setItemInHand(arg3_m9c7d779ca76bd7b4, ItemStack.EMPTY);
      }

      if (!arg0_m9c7d779ca76bd7b4.isUsingItem()) {
         arg0_m9c7d779ca76bd7b4.inventoryMenu.sendAllDataToRemote();
      }

      return local7_5_m9c7d779ca76bd7b4;
   }

   public InteractionResult useItemOn(
      ServerPlayer arg0_m0eb9674cf47973cd,
      Level arg1_m0eb9674cf47973cd,
      ItemStack arg2_m0eb9674cf47973cd,
      InteractionHand arg3_m0eb9674cf47973cd,
      BlockHitResult arg4_m0eb9674cf47973cd
   ) {
      BlockPos local6_1_m0eb9674cf47973cd = arg4_m0eb9674cf47973cd.getBlockPos();
      BlockState local7_2_m0eb9674cf47973cd = arg1_m0eb9674cf47973cd.getBlockState(local6_1_m0eb9674cf47973cd);
      if (!local7_2_m0eb9674cf47973cd.getBlock().isEnabled(arg1_m0eb9674cf47973cd.enabledFeatures())) {
         return InteractionResult.FAIL;
      }

      if (this.gameModeForPlayer == GameType.SPECTATOR) {
         MenuProvider local8_4_m0eb9674cf47973cd = local7_2_m0eb9674cf47973cd.getMenuProvider(arg1_m0eb9674cf47973cd, local6_1_m0eb9674cf47973cd);
         if (local8_4_m0eb9674cf47973cd != null) {
            arg0_m0eb9674cf47973cd.openMenu(local8_4_m0eb9674cf47973cd);
            return InteractionResult.CONSUME;
         } else {
            return InteractionResult.PASS;
         }
      } else {
         boolean local8_10_m0eb9674cf47973cd = !arg0_m0eb9674cf47973cd.getMainHandItem().isEmpty() || !arg0_m0eb9674cf47973cd.getOffhandItem().isEmpty();
         boolean local9_13_m0eb9674cf47973cd = arg0_m0eb9674cf47973cd.isSecondaryUseActive() && local8_10_m0eb9674cf47973cd;
         ItemStack local10_14_m0eb9674cf47973cd = arg2_m0eb9674cf47973cd.copy();
         if (!local9_13_m0eb9674cf47973cd) {
            InteractionResult local11_15_m0eb9674cf47973cd = local7_2_m0eb9674cf47973cd.useItemOn(
               arg0_m0eb9674cf47973cd.getItemInHand(arg3_m0eb9674cf47973cd),
               arg1_m0eb9674cf47973cd,
               arg0_m0eb9674cf47973cd,
               arg3_m0eb9674cf47973cd,
               arg4_m0eb9674cf47973cd
            );
            if (local11_15_m0eb9674cf47973cd.consumesAction()) {
               CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(arg0_m0eb9674cf47973cd, local6_1_m0eb9674cf47973cd, local10_14_m0eb9674cf47973cd);
               return local11_15_m0eb9674cf47973cd;
            }

            if (local11_15_m0eb9674cf47973cd instanceof InteractionResult.TryEmptyHandInteraction && arg3_m0eb9674cf47973cd == InteractionHand.MAIN_HAND) {
               InteractionResult local12_17_m0eb9674cf47973cd = local7_2_m0eb9674cf47973cd.useWithoutItem(
                  arg1_m0eb9674cf47973cd, arg0_m0eb9674cf47973cd, arg4_m0eb9674cf47973cd
               );
               if (local12_17_m0eb9674cf47973cd.consumesAction()) {
                  CriteriaTriggers.DEFAULT_BLOCK_USE.trigger(arg0_m0eb9674cf47973cd, local6_1_m0eb9674cf47973cd);
                  return local12_17_m0eb9674cf47973cd;
               }
            }
         }

         if (!arg2_m0eb9674cf47973cd.isEmpty() && !arg0_m0eb9674cf47973cd.getCooldowns().isOnCooldown(arg2_m0eb9674cf47973cd)) {
            UseOnContext local11_19_m0eb9674cf47973cd = new UseOnContext(arg0_m0eb9674cf47973cd, arg3_m0eb9674cf47973cd, arg4_m0eb9674cf47973cd);
            InteractionResult local12_21_m0eb9674cf47973cd;
            if (this.isCreative()) {
               int local13_20_m0eb9674cf47973cd = arg2_m0eb9674cf47973cd.getCount();
               local12_21_m0eb9674cf47973cd = arg2_m0eb9674cf47973cd.useOn(local11_19_m0eb9674cf47973cd);
               arg2_m0eb9674cf47973cd.setCount(local13_20_m0eb9674cf47973cd);
            } else {
               local12_21_m0eb9674cf47973cd = arg2_m0eb9674cf47973cd.useOn(local11_19_m0eb9674cf47973cd);
            }

            if (local12_21_m0eb9674cf47973cd.consumesAction()) {
               CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(arg0_m0eb9674cf47973cd, local6_1_m0eb9674cf47973cd, local10_14_m0eb9674cf47973cd);
            }

            return local12_21_m0eb9674cf47973cd;
         } else {
            return InteractionResult.PASS;
         }
      }
   }

   public boolean destroyBlock(BlockPos arg0_mf156e999259a40a4) {
      BlockState local2_1_mf156e999259a40a4 = this.level.getBlockState(arg0_mf156e999259a40a4);
      if (!this.player.getMainHandItem().getItem().canAttackBlock(local2_1_mf156e999259a40a4, this.level, arg0_mf156e999259a40a4, this.player)) {
         return false;
      }

      BlockEntity local3_3_mf156e999259a40a4 = this.level.getBlockEntity(arg0_mf156e999259a40a4);
      Block local4_4_mf156e999259a40a4 = local2_1_mf156e999259a40a4.getBlock();
      if (local4_4_mf156e999259a40a4 instanceof GameMasterBlock && !this.player.canUseGameMasterBlocks()) {
         this.level.sendBlockUpdated(arg0_mf156e999259a40a4, local2_1_mf156e999259a40a4, local2_1_mf156e999259a40a4, 3);
         return false;
      }

      if (this.player.blockActionRestricted(this.level, arg0_mf156e999259a40a4, this.gameModeForPlayer)) {
         return false;
      }

      BlockState local5_7_mf156e999259a40a4 = local4_4_mf156e999259a40a4.playerWillDestroy(
         this.level, arg0_mf156e999259a40a4, local2_1_mf156e999259a40a4, this.player
      );
      boolean local6_8_mf156e999259a40a4 = this.level.removeBlock(arg0_mf156e999259a40a4, false);
      if (local6_8_mf156e999259a40a4) {
         local4_4_mf156e999259a40a4.destroy(this.level, arg0_mf156e999259a40a4, local5_7_mf156e999259a40a4);
      }

      if (this.isCreative()) {
         return true;
      }

      ItemStack local7_11_mf156e999259a40a4 = this.player.getMainHandItem();
      ItemStack local8_12_mf156e999259a40a4 = local7_11_mf156e999259a40a4.copy();
      boolean local9_13_mf156e999259a40a4 = this.player.hasCorrectToolForDrops(local5_7_mf156e999259a40a4);
      local7_11_mf156e999259a40a4.mineBlock(this.level, local5_7_mf156e999259a40a4, arg0_mf156e999259a40a4, this.player);
      if (local6_8_mf156e999259a40a4 && local9_13_mf156e999259a40a4) {
         local4_4_mf156e999259a40a4.playerDestroy(
            this.level, this.player, arg0_mf156e999259a40a4, local5_7_mf156e999259a40a4, local3_3_mf156e999259a40a4, local8_12_mf156e999259a40a4
         );
      }

      return true;
   }

   protected void setGameModeForPlayer(GameType arg0_m8c9cf06d797c6abf, @Nullable GameType arg1_m8c9cf06d797c6abf) {
      this.previousGameModeForPlayer = arg1_m8c9cf06d797c6abf;
      this.gameModeForPlayer = arg0_m8c9cf06d797c6abf;
      arg0_m8c9cf06d797c6abf.updatePlayerAbilities(this.player.getAbilities());
   }

   public void destroyAndAck(BlockPos arg0_m5cbf2507994ed259, int arg1_m5cbf2507994ed259, String arg2_m5cbf2507994ed259) {
      if (this.destroyBlock(arg0_m5cbf2507994ed259)) {
         this.debugLogging(arg0_m5cbf2507994ed259, true, arg1_m5cbf2507994ed259, arg2_m5cbf2507994ed259);
      } else {
         this.player.connection.send(new ClientboundBlockUpdatePacket(arg0_m5cbf2507994ed259, this.level.getBlockState(arg0_m5cbf2507994ed259)));
         this.debugLogging(arg0_m5cbf2507994ed259, false, arg1_m5cbf2507994ed259, arg2_m5cbf2507994ed259);
      }
   }

   @Nullable
   public GameType getPreviousGameModeForPlayer() {
      return this.previousGameModeForPlayer;
   }

   public GameType getGameModeForPlayer() {
      return this.gameModeForPlayer;
   }

   public boolean isCreative() {
      return this.gameModeForPlayer.isCreative();
   }
}
