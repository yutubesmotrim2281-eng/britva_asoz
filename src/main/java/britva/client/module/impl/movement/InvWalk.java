package britva.client.module.impl.movement;

import britva.client.BritvaClient;
import britva.client.event.Subscribe;
import britva.client.event.impl.EventPacket;
import britva.client.event.impl.MoveControlEvent;
import britva.client.event.impl.PlayerUpdateEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.module.impl.player.ElytraHelper;
import britva.client.module.impl.utils.Bots;
import britva.client.screen.basefinder.BaseFinderGui;
import britva.client.screen.gui.ClickGui;
import britva.client.setting.ModeSetting;
import britva.client.util.movement.MovementDirectionUtils;
import britva.client.util.time.Stopwatch;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen;
import net.minecraft.client.gui.screens.inventory.SignEditScreen;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import sg.DiscordPresenceSettingsScreen;
import sg.LazyValue;
import sg.ContainerItemSearch;

public class InvWalk extends Module {
   public static sg.LazyValue<InvWalk> INSTANCE = sg.LazyValue.of(() -> Module.getModule(InvWalk.class));
   public ModeSetting mode;
   private final Queue<ServerboundContainerClickPacket> legacyClickQueue;
   private long legacyStopStartMillis;
   private boolean legacyMovementPaused;
   private boolean legacyFlushPending;
   private final List<Packet<?>> movementClickQueue;
   Stopwatch stationaryTimer;
   public static final KeyMapping[] MOVEMENT_KEYS = new KeyMapping[]{
      mc.options.keyUp, mc.options.keyDown, mc.options.keyLeft, mc.options.keyRight, mc.options.keyJump, mc.options.keySprint
   };
   private static final String MODULE_NAME = "InvWalk";
   private static final String DESCRIPTION = "Снимает ограничение на ходьбу с открытым инвентарём";
   private static final String MODE_LABEL = "Режим";
   private static final String DEFAULT_MODE = "Старый";
   private static final String LEGACY_MODE_OPTION = "Старый";
   private static final String NEW_MODE_OPTION = "Новый";
   private static final String UPDATE_NEW_MODE_KEY = "Новый";
   private static final String INPUT_LEGACY_MODE_KEY = "Старый";
   private static final String PACKET_NEW_MODE_KEY = "Новый";
   private static final long LEGACY_CLICK_FLUSH_DELAY_MILLIS = 70L;
   private static final long LEGACY_MOVEMENT_RESUME_DELAY_MILLIS = 100L;
   private static final double STATIONARY_FLUSH_DELAY_MILLIS = 70.0;
   private static final double ELYTRA_INPUT_BLOCK_MILLIS = 150.0;

   @Subscribe
   public void onMoveControl(MoveControlEvent event) {
      if (this.isMovementInputBlocked()) {
         releaseMovementKeys();
      } else {
         if (this.mode.isSelected(INPUT_LEGACY_MODE_KEY)) {
            if (event.isInputControl()) {
               if (this.legacyMovementPaused) {
                  event.clearDirectionalMovement();
               } else if (!(mc.screen instanceof ChatScreen)) {
                  event.readPhysicalMovementKeys();
               }
            } else if (event.isSprintControl() && this.legacyMovementPaused) {
               event.setSprinting(false);
            }
         }
      }
   }

   public static void releaseMovementKeys() {
      for (KeyMapping key : MOVEMENT_KEYS) {
         key.setDown(false);
      }
   }

   private void updateNewMode() {
      if (this.isMovementInputBlocked()) {
         releaseMovementKeys();
      } else {
         this.syncPhysicalKeyStates(MOVEMENT_KEYS);
         if (MovementDirectionUtils.isMoving()) {
            this.stationaryTimer.reset();
         }

         if (!MovementDirectionUtils.isMoving() && this.stationaryTimer.hasElapsed(STATIONARY_FLUSH_DELAY_MILLIS, true) && !this.movementClickQueue.isEmpty()) {
            for (Packet<?> packet : this.movementClickQueue) {
               if (mc.player != null) {
                  mc.player.connection.send(packet);
               }
            }

            this.movementClickQueue.clear();
         }

         if (mc.screen != null) {
            try {
               if (mc.player != null
                  && !mc.player.isCrouching()
                  && !mc.player.horizontalCollision
                  && mc.player.input.forwardImpulse > 0.0F
                  && !mc.player.isSprinting()
                  && mc.options.keySprint.isDown()) {
                  mc.player.setSprinting(true);
               }
            } catch (Exception sprintFailure) {
            }
         }
      }
   }

   @Override
   protected void onEnabled() {
      super.onEnabled();
      this.legacyClickQueue.clear();
      this.legacyMovementPaused = false;
      this.legacyFlushPending = false;
   }

   private void updateLegacyMode() {
      if (this.legacyMovementPaused) {
         long elapsedMillis = System.currentTimeMillis() - this.legacyStopStartMillis;
         if (elapsedMillis >= LEGACY_CLICK_FLUSH_DELAY_MILLIS && this.legacyFlushPending) {
            this.legacyFlushPending = false;

            while (!this.legacyClickQueue.isEmpty()) {
               ServerboundContainerClickPacket clickPacket = this.legacyClickQueue.poll();
               if (clickPacket != null && mc.player != null) {
                  mc.player.connection.send(clickPacket);
               }
            }
         }

         if (elapsedMillis >= LEGACY_MOVEMENT_RESUME_DELAY_MILLIS) {
            this.legacyMovementPaused = false;
         }
      }
   }

   @Subscribe
   public void onPacket(EventPacket event) {
      if (this.isMovementInputBlocked()) {
         releaseMovementKeys();
      } else if (event.isSend()) {
         if (this.mode.isSelected(PACKET_NEW_MODE_KEY)) {
            this.handleNewModePacket(event);
         } else {
            this.handleLegacyModePacket(event);
         }
      }
   }

   public InvWalk() {
      super(MODULE_NAME, Category.Movement, -1, DESCRIPTION);
      this.mode = new ModeSetting(MODE_LABEL, DEFAULT_MODE, LEGACY_MODE_OPTION, NEW_MODE_OPTION);
      this.legacyClickQueue = new ArrayDeque<>();
      this.movementClickQueue = new ArrayList<>();
      this.stationaryTimer = new Stopwatch();
      this.addSettings(this.mode);
   }

   private void handleNewModePacket(EventPacket event) {
      if (event.getPacket() instanceof ServerboundContainerClickPacket clickPacket) {
         if (MovementDirectionUtils.isMoving() && mc.screen instanceof InventoryScreen) {
            this.movementClickQueue.add(clickPacket);
            event.setCancelled(true);
         }
      }
   }

   @Subscribe
   public void onPlayerUpdate(PlayerUpdateEvent event) {
      if (mc.player != null && mc.level != null) {
         if (this.isMovementInputBlocked()) {
            releaseMovementKeys();
         } else {
            if (this.mode.isSelected(UPDATE_NEW_MODE_KEY)) {
               this.updateNewMode();
            } else {
               this.updateLegacyMode();
               this.syncPhysicalKeyStates(MOVEMENT_KEYS);
            }
         }
      }
   }

   private void syncPhysicalKeyStates(KeyMapping[] keys) {
      for (KeyMapping key : keys) {
         try {
            boolean down = InputConstants.isKeyDown(mc.getWindow().getWindow(), key.getDefaultKey().getValue());
            key.setDown(down);
         } catch (Exception inputFailure) {
            key.setDown(false);
         }
      }
   }

   private void handleLegacyModePacket(EventPacket event) {
      if (event.getPacket() instanceof ServerboundContainerClickPacket clickPacket
         && mc.screen instanceof InventoryScreen
         && clickPacket.getSlotNum() != -1
         && MovementDirectionUtils.isMoving()) {
         this.legacyClickQueue.offer(clickPacket);
         event.setCancelled(true);
      }

      if (event.getPacket() instanceof ServerboundContainerClosePacket && !this.legacyClickQueue.isEmpty()) {
         this.legacyMovementPaused = true;
         this.legacyFlushPending = true;
         this.legacyStopStartMillis = System.currentTimeMillis();
      }
   }

   @Override
   protected void onDisabled() {
      super.onDisabled();

      while (!this.legacyClickQueue.isEmpty()) {
         ServerboundContainerClickPacket clickPacket = this.legacyClickQueue.poll();
         if (clickPacket != null && mc.player != null) {
            mc.player.connection.send(clickPacket);
         }
      }

      this.legacyMovementPaused = false;
      this.legacyFlushPending = false;
      this.movementClickQueue.clear();
   }

   private boolean isMovementInputBlocked() {
      ElytraHelper elytraHelper = ElytraHelper.INSTANCE.get();
      if (elytraHelper != null && elytraHelper.isEnabled() && elytraHelper.swapPending && !ElytraHelper.inputCooldown.hasElapsedAtLeast(ELYTRA_INPUT_BLOCK_MILLIS)) {
         return true;
      } else if (mc.screen instanceof ChatScreen || mc.screen instanceof SignEditScreen || mc.screen instanceof ShulkerBoxScreen) {
         return true;
      } else if (Bots.isAnyFieldFocused()) {
         return true;
      } else if (sg.DiscordPresenceSettingsScreen.isEditingText()) {
         return true;
      } else if (BaseFinderGui.isCurrentInputFocused()) {
         return true;
      } else if (sg.ContainerItemSearch.isCurrentSearchFocused()) {
         return true;
      } else if (mc.screen instanceof AbstractContainerScreen<?> containerScreen
         && containerScreen.inlinePriceEditor != null
         && containerScreen.inlinePriceEditor.hasFocusedInput()) {
         return true;
      } else if (mc.screen == BritvaClient.getInstance().getClickGui()) {
         BritvaClient.getInstance().getClickGui();
         return ClickGui.getSearchPanel().isFocused();
      } else {
         return false;
      }
   }
}
