package net.minecraft.world.level.block.entity.vault;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public enum VaultState implements StringRepresentable {
   INACTIVE("inactive", VaultState.LightLevel.HALF_LIT) {
      @Override
      protected void onEnter(
         ServerLevel arg0_mc59f4b4ed32955e7,
         BlockPos arg1_mc59f4b4ed32955e7,
         VaultConfig arg2_mc59f4b4ed32955e7,
         VaultSharedData arg3_mc59f4b4ed32955e7,
         boolean arg4_mc59f4b4ed32955e7
      ) {
         arg3_mc59f4b4ed32955e7.setDisplayItem(ItemStack.EMPTY);
         arg0_mc59f4b4ed32955e7.levelEvent(3016, arg1_mc59f4b4ed32955e7, arg4_mc59f4b4ed32955e7 ? 1 : 0);
      }
   },
   ACTIVE("active", VaultState.LightLevel.LIT) {
      @Override
      protected void onEnter(
         ServerLevel arg0_m29965a0081dd8f7f,
         BlockPos arg1_m29965a0081dd8f7f,
         VaultConfig arg2_m29965a0081dd8f7f,
         VaultSharedData arg3_m29965a0081dd8f7f,
         boolean arg4_m29965a0081dd8f7f
      ) {
         if (!arg3_m29965a0081dd8f7f.hasDisplayItem()) {
            VaultBlockEntity.Server.cycleDisplayItemFromLootTable(
               arg0_m29965a0081dd8f7f, this, arg2_m29965a0081dd8f7f, arg3_m29965a0081dd8f7f, arg1_m29965a0081dd8f7f
            );
         }

         arg0_m29965a0081dd8f7f.levelEvent(3015, arg1_m29965a0081dd8f7f, arg4_m29965a0081dd8f7f ? 1 : 0);
      }
   },
   UNLOCKING("unlocking", VaultState.LightLevel.LIT) {
      @Override
      protected void onEnter(
         ServerLevel arg0_m3a06ec11bc48cfe5,
         BlockPos arg1_m3a06ec11bc48cfe5,
         VaultConfig arg2_m3a06ec11bc48cfe5,
         VaultSharedData arg3_m3a06ec11bc48cfe5,
         boolean arg4_m3a06ec11bc48cfe5
      ) {
         arg0_m3a06ec11bc48cfe5.playSound(null, arg1_m3a06ec11bc48cfe5, SoundEvents.VAULT_INSERT_ITEM, SoundSource.BLOCKS);
      }
   },
   EJECTING("ejecting", VaultState.LightLevel.LIT) {
      @Override
      protected void onEnter(
         ServerLevel arg0_m102aa3e6c5fafea3,
         BlockPos arg1_m102aa3e6c5fafea3,
         VaultConfig arg2_m102aa3e6c5fafea3,
         VaultSharedData arg3_m102aa3e6c5fafea3,
         boolean arg4_m102aa3e6c5fafea3
      ) {
         arg0_m102aa3e6c5fafea3.playSound(null, arg1_m102aa3e6c5fafea3, SoundEvents.VAULT_OPEN_SHUTTER, SoundSource.BLOCKS);
      }

      @Override
      protected void onExit(
         ServerLevel arg0_mff5edb853aae957b, BlockPos arg1_mff5edb853aae957b, VaultConfig arg2_mff5edb853aae957b, VaultSharedData arg3_mff5edb853aae957b
      ) {
         arg0_mff5edb853aae957b.playSound(null, arg1_mff5edb853aae957b, SoundEvents.VAULT_CLOSE_SHUTTER, SoundSource.BLOCKS);
      }
   };

   private static final int UPDATE_CONNECTED_PLAYERS_TICK_RATE = 20;
   private static final int DELAY_BETWEEN_EJECTIONS_TICKS = 20;
   private static final int DELAY_AFTER_LAST_EJECTION_TICKS = 20;
   private static final int DELAY_BEFORE_FIRST_EJECTION_TICKS = 20;
   private final String stateName;
   private final VaultState.LightLevel lightLevel;

   VaultState(String arg2_mfe17c14577718685, VaultState.LightLevel arg3_mfe17c14577718685) {
      this.stateName = arg2_mfe17c14577718685;
      this.lightLevel = arg3_mfe17c14577718685;
   }

   @Override
   public String getSerializedName() {
      return this.stateName;
   }

   public int lightLevel() {
      return this.lightLevel.value;
   }

   public VaultState tickAndGetNext(
      ServerLevel arg0_m56b3e48881c4ddf7,
      BlockPos arg1_m56b3e48881c4ddf7,
      VaultConfig arg2_m56b3e48881c4ddf7,
      VaultServerData arg3_m56b3e48881c4ddf7,
      VaultSharedData arg4_m56b3e48881c4ddf7
   ) {
      return switch (this) {
         case INACTIVE -> updateStateForConnectedPlayers(
            arg0_m56b3e48881c4ddf7,
            arg1_m56b3e48881c4ddf7,
            arg2_m56b3e48881c4ddf7,
            arg3_m56b3e48881c4ddf7,
            arg4_m56b3e48881c4ddf7,
            arg2_m56b3e48881c4ddf7.activationRange()
         );
         case ACTIVE -> updateStateForConnectedPlayers(
            arg0_m56b3e48881c4ddf7,
            arg1_m56b3e48881c4ddf7,
            arg2_m56b3e48881c4ddf7,
            arg3_m56b3e48881c4ddf7,
            arg4_m56b3e48881c4ddf7,
            arg2_m56b3e48881c4ddf7.deactivationRange()
         );
         case UNLOCKING -> {
            arg3_m56b3e48881c4ddf7.pauseStateUpdatingUntil(arg0_m56b3e48881c4ddf7.getGameTime() + 20L);
            yield EJECTING;
         }
         case EJECTING -> {
            if (arg3_m56b3e48881c4ddf7.getItemsToEject().isEmpty()) {
               arg3_m56b3e48881c4ddf7.markEjectionFinished();
               yield updateStateForConnectedPlayers(
                  arg0_m56b3e48881c4ddf7,
                  arg1_m56b3e48881c4ddf7,
                  arg2_m56b3e48881c4ddf7,
                  arg3_m56b3e48881c4ddf7,
                  arg4_m56b3e48881c4ddf7,
                  arg2_m56b3e48881c4ddf7.deactivationRange()
               );
            } else {
               float local6_7_m56b3e48881c4ddf7 = arg3_m56b3e48881c4ddf7.ejectionProgress();
               this.ejectResultItem(arg0_m56b3e48881c4ddf7, arg1_m56b3e48881c4ddf7, arg3_m56b3e48881c4ddf7.popNextItemToEject(), local6_7_m56b3e48881c4ddf7);
               arg4_m56b3e48881c4ddf7.setDisplayItem(arg3_m56b3e48881c4ddf7.getNextItemToEject());
               boolean local7_8_m56b3e48881c4ddf7 = arg3_m56b3e48881c4ddf7.getItemsToEject().isEmpty();
               int local8_11_m56b3e48881c4ddf7 = local7_8_m56b3e48881c4ddf7 ? 20 : 20;
               arg3_m56b3e48881c4ddf7.pauseStateUpdatingUntil(arg0_m56b3e48881c4ddf7.getGameTime() + local8_11_m56b3e48881c4ddf7);
               yield EJECTING;
            }
         }
      };
   }

   private static VaultState updateStateForConnectedPlayers(
      ServerLevel arg0_med62213b57d8e691,
      BlockPos arg1_med62213b57d8e691,
      VaultConfig arg2_med62213b57d8e691,
      VaultServerData arg3_med62213b57d8e691,
      VaultSharedData arg4_med62213b57d8e691,
      double arg5_med62213b57d8e691
   ) {
      arg4_med62213b57d8e691.updateConnectedPlayersWithinRange(
         arg0_med62213b57d8e691, arg1_med62213b57d8e691, arg3_med62213b57d8e691, arg2_med62213b57d8e691, arg5_med62213b57d8e691
      );
      arg3_med62213b57d8e691.pauseStateUpdatingUntil(arg0_med62213b57d8e691.getGameTime() + 20L);
      return arg4_med62213b57d8e691.hasConnectedPlayers() ? ACTIVE : INACTIVE;
   }

   public void onTransition(
      ServerLevel arg0_m047b3b8ccbffa615,
      BlockPos arg1_m047b3b8ccbffa615,
      VaultState arg2_m047b3b8ccbffa615,
      VaultConfig arg3_m047b3b8ccbffa615,
      VaultSharedData arg4_m047b3b8ccbffa615,
      boolean arg5_m047b3b8ccbffa615
   ) {
      this.onExit(arg0_m047b3b8ccbffa615, arg1_m047b3b8ccbffa615, arg3_m047b3b8ccbffa615, arg4_m047b3b8ccbffa615);
      arg2_m047b3b8ccbffa615.onEnter(arg0_m047b3b8ccbffa615, arg1_m047b3b8ccbffa615, arg3_m047b3b8ccbffa615, arg4_m047b3b8ccbffa615, arg5_m047b3b8ccbffa615);
   }

   protected void onEnter(
      ServerLevel arg0_m6e8163ad8e2c8dac,
      BlockPos arg1_m6e8163ad8e2c8dac,
      VaultConfig arg2_m6e8163ad8e2c8dac,
      VaultSharedData arg3_m6e8163ad8e2c8dac,
      boolean arg4_m6e8163ad8e2c8dac
   ) {
   }

   protected void onExit(
      ServerLevel arg0_m5874759da03a43ee, BlockPos arg1_m5874759da03a43ee, VaultConfig arg2_m5874759da03a43ee, VaultSharedData arg3_m5874759da03a43ee
   ) {
   }

   private void ejectResultItem(
      ServerLevel arg0_m1d29cff11dd91452, BlockPos arg1_m1d29cff11dd91452, ItemStack arg2_m1d29cff11dd91452, float arg3_m1d29cff11dd91452
   ) {
      DefaultDispenseItemBehavior.spawnItem(
         arg0_m1d29cff11dd91452, arg2_m1d29cff11dd91452, 2, Direction.UP, Vec3.atBottomCenterOf(arg1_m1d29cff11dd91452).relative(Direction.UP, 1.2)
      );
      arg0_m1d29cff11dd91452.levelEvent(3017, arg1_m1d29cff11dd91452, 0);
      arg0_m1d29cff11dd91452.playSound(
         (Player)null, arg1_m1d29cff11dd91452, SoundEvents.VAULT_EJECT_ITEM, SoundSource.BLOCKS, 1.0F, 0.8F + 0.4F * arg3_m1d29cff11dd91452
      );
   }

   enum LightLevel {
      HALF_LIT(6),
      LIT(12);

      final int value;

      LightLevel(int arg2_m40cb2ca8e0b13eb5) {
         this.value = arg2_m40cb2ca8e0b13eb5;
      }
   }
}
