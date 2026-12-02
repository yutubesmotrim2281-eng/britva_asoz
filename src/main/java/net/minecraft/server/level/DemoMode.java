package net.minecraft.server.level;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

public class DemoMode extends ServerPlayerGameMode {
   public static final int DEMO_DAYS = 5;
   public static final int TOTAL_PLAY_TICKS = 120500;
   private boolean displayedIntro;
   private boolean demoHasEnded;
   private int demoEndedReminder;
   private int gameModeTicks;

   @Override
   public InteractionResult useItem(
      ServerPlayer arg0_m1358edbe6eef4505, Level arg1_m1358edbe6eef4505, ItemStack arg2_m1358edbe6eef4505, InteractionHand arg3_m1358edbe6eef4505
   ) {
      if (this.demoHasEnded) {
         this.outputDemoReminder();
         return InteractionResult.PASS;
      } else {
         return super.useItem(arg0_m1358edbe6eef4505, arg1_m1358edbe6eef4505, arg2_m1358edbe6eef4505, arg3_m1358edbe6eef4505);
      }
   }

   @Override
   public InteractionResult useItemOn(
      ServerPlayer arg0_ma3e50f3f70cc4fed,
      Level arg1_ma3e50f3f70cc4fed,
      ItemStack arg2_ma3e50f3f70cc4fed,
      InteractionHand arg3_ma3e50f3f70cc4fed,
      BlockHitResult arg4_ma3e50f3f70cc4fed
   ) {
      if (this.demoHasEnded) {
         this.outputDemoReminder();
         return InteractionResult.PASS;
      } else {
         return super.useItemOn(arg0_ma3e50f3f70cc4fed, arg1_ma3e50f3f70cc4fed, arg2_ma3e50f3f70cc4fed, arg3_ma3e50f3f70cc4fed, arg4_ma3e50f3f70cc4fed);
      }
   }

   private void outputDemoReminder() {
      if (this.demoEndedReminder > 100) {
         this.player.sendSystemMessage(Component.translatable("demo.reminder"));
         this.demoEndedReminder = 0;
      }
   }

   public DemoMode(ServerPlayer arg0_m1af6c6e625e4eac8) {
      super(arg0_m1af6c6e625e4eac8);
   }

   @Override
   public void tick() {
      super.tick();
      this.gameModeTicks++;
      long local1_1_mc4c7ec0cf7646394 = this.level.getGameTime();
      long local3_2_mc4c7ec0cf7646394 = local1_1_mc4c7ec0cf7646394 / 24000L + 1L;
      if (!this.displayedIntro && this.gameModeTicks > 20) {
         this.displayedIntro = true;
         this.player.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.DEMO_EVENT, 0.0F));
      }

      this.demoHasEnded = local1_1_mc4c7ec0cf7646394 > 120500L;
      if (this.demoHasEnded) {
         this.demoEndedReminder++;
      }

      if (local1_1_mc4c7ec0cf7646394 % 24000L == 500L) {
         if (local3_2_mc4c7ec0cf7646394 <= 6L) {
            if (local3_2_mc4c7ec0cf7646394 == 6L) {
               this.player.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.DEMO_EVENT, 104.0F));
            } else {
               this.player.sendSystemMessage(Component.translatable("demo.day." + local3_2_mc4c7ec0cf7646394));
            }
         }
      } else if (local3_2_mc4c7ec0cf7646394 == 1L) {
         if (local1_1_mc4c7ec0cf7646394 == 100L) {
            this.player.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.DEMO_EVENT, 101.0F));
         } else if (local1_1_mc4c7ec0cf7646394 == 175L) {
            this.player.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.DEMO_EVENT, 102.0F));
         } else if (local1_1_mc4c7ec0cf7646394 == 250L) {
            this.player.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.DEMO_EVENT, 103.0F));
         }
      } else if (local3_2_mc4c7ec0cf7646394 == 5L && local1_1_mc4c7ec0cf7646394 % 24000L == 22000L) {
         this.player.sendSystemMessage(Component.translatable("demo.day.warning"));
      }
   }

   @Override
   public void handleBlockBreakAction(
      BlockPos arg0_mb4e716d91f4a67e2,
      ServerboundPlayerActionPacket.Action arg1_mb4e716d91f4a67e2,
      Direction arg2_mb4e716d91f4a67e2,
      int arg3_mb4e716d91f4a67e2,
      int arg4_mb4e716d91f4a67e2
   ) {
      if (this.demoHasEnded) {
         this.outputDemoReminder();
      } else {
         super.handleBlockBreakAction(arg0_mb4e716d91f4a67e2, arg1_mb4e716d91f4a67e2, arg2_mb4e716d91f4a67e2, arg3_mb4e716d91f4a67e2, arg4_mb4e716d91f4a67e2);
      }
   }
}
