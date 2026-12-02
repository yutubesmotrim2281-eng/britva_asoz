package britva.client.module.impl.movement;

import britva.client.BritvaClient;
import britva.client.chat.ClientChat;
import britva.client.event.Subscribe;
import britva.client.event.impl.MovementInputEvent;
import britva.client.event.impl.PlayerUpdateEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.setting.ModeSetting;
import britva.client.setting.SliderSetting;
import britva.client.util.time.Stopwatch;
import britva.client.util.world.ClientWorldUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import sg.LazyValue;

public class AutoLeave extends Module {
   public static sg.LazyValue<AutoLeave> INSTANCE = sg.LazyValue.of(() -> Module.getModule(AutoLeave.class));
   ModeSetting leaveMode;
   SliderSetting distanceThreshold;
   SliderSetting healthThreshold;
   private boolean leaveSent;
   public static Stopwatch deathArenaTimer = new Stopwatch();
   public static boolean deathArenaPending;
   public static boolean deathArenaCommandPending = false;
   private static final String MODULE_NAME = "AutoLeave";
   private static final String DESCRIPTION = "Автоматически ливает от игроков";
   private static final String MODE_LABEL = "Режим лива";
   private static final String DEFAULT_MODE = "Distance";
   private static final String DISTANCE_OPTION = "Distance";
   private static final String HEALTH_OPTION = "HP";
   private static final String DEATH_ARENA_OPTION = "/darena";
   private static final String DISTANCE_LABEL = "Distance";
   private static final float DEFAULT_DISTANCE = 20.0F;
   private static final float MIN_DISTANCE = 20.0F;
   private static final float MAX_DISTANCE = 100.0F;
   private static final String DISTANCE_DESCRIPTION = "Настройки";
   private static final String HEALTH_LABEL = "HP";
   private static final float DEFAULT_HEALTH = 10.0F;
   private static final float MAX_HEALTH = 18.0F;
   private static final String HEALTH_DESCRIPTION = "Настройки";
   private static final String DISTANCE_TRIGGER_MODE = "Distance";
   private static final String HEALTH_TRIGGER_MODE = "HP";
   private static final String DEATH_ARENA_COMMAND = "darena";
   private static final String DEATH_ARENA_TITLE_MARKER = "смерти";
   private static final String MOVEMENT_BLOCK_MODE = "/darena";
   private static final String MOVEMENT_BLOCK_TITLE_MARKER = "смерти";
   private static final double INITIAL_PLAYER_DISTANCE = Double.MAX_VALUE;
   private static final String LEAVE_COMMAND = "hub";
   private static final String LEAVE_MESSAGE = "Ливнул";
   private static final String HEALTH_VISIBILITY_MODE = "HP";
   private static final String DISTANCE_VISIBILITY_MODE = "Distance";

   private Player findNearestNonFriendPlayer() {
      Player nearestPlayer = null;
      double nearestDistance = INITIAL_PLAYER_DISTANCE;

      for (Player player : mc.level.players()) {
         if (player != mc.player
            && !player.isDeadOrDying()
            && !BritvaClient.getInstance().getFriendManager().isFriend(player)) {
            double distance = mc.player.distanceToXZ(player);
            if (distance < nearestDistance) {
               nearestDistance = distance;
               nearestPlayer = player;
            }
         }
      }

      return nearestPlayer;
   }

   private void leaveToHub() {
      if (!this.leaveSent) {
         this.leaveSent = true;
         mc.player.connection.sendCommand(LEAVE_COMMAND);
         ClientChat.send(LEAVE_MESSAGE);
         this.setEnabled(false);
      }
   }

   @Override
   public void onEnabled() {
      super.onEnabled();
      this.leaveSent = false;
      deathArenaPending = false;
      deathArenaCommandPending = false;
   }

   @Subscribe
   public void onPlayerUpdate(PlayerUpdateEvent event) {
      if (!this.leaveSent) {
         if (this.leaveMode.isSelected(DISTANCE_TRIGGER_MODE)) {
            if (!ClientWorldUtils.isInCombat()) {
               Player nearestPlayer = this.findNearestNonFriendPlayer();
               if (nearestPlayer != null && nearestPlayer.distanceToXZ(mc.player) <= this.distanceThreshold.getValue()) {
                  this.leaveToHub();
               }
            }
         } else if (this.leaveMode.isSelected(HEALTH_TRIGGER_MODE)) {
            if (!ClientWorldUtils.isInCombat() && mc.player.getHealth() <= this.healthThreshold.getValue()) {
               this.leaveToHub();
            }
         } else if (deathArenaPending && !ClientWorldUtils.isInCombat()) {
            if (deathArenaCommandPending) {
               mc.player.connection.sendCommand(DEATH_ARENA_COMMAND);
               deathArenaCommandPending = false;
               deathArenaTimer.reset();
            }

            if (mc.screen instanceof AbstractContainerScreen && mc.screen.getTitle().getString().toLowerCase().contains(DEATH_ARENA_TITLE_MARKER)) {
               if (!(mc.player.containerMenu instanceof ChestMenu menu)) {
                  return;
               }

               Container container = menu.getContainer();

               for (int slot = 0; slot < container.getContainerSize(); slot++) {
                  ItemStack stack = container.getItem(24);
                  if (stack.getItem().asItem() == Items.PUFFERFISH) {
                     mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId, 24, 0, ClickType.QUICK_MOVE, mc.player);
                     deathArenaPending = false;
                  }
               }
            }
         }
      }
   }

   public AutoLeave() {
      super(MODULE_NAME, Category.Movement, -1, DESCRIPTION);
      this.leaveMode = new ModeSetting(MODE_LABEL, DEFAULT_MODE, DISTANCE_OPTION, HEALTH_OPTION, DEATH_ARENA_OPTION);
      this.distanceThreshold = new SliderSetting(DISTANCE_LABEL, DEFAULT_DISTANCE, MIN_DISTANCE, MAX_DISTANCE, 1.0F, true)
         .visibleWhen(() -> this.leaveMode.isSelected(DISTANCE_VISIBILITY_MODE))
         .withDescription(DISTANCE_DESCRIPTION);
      this.healthThreshold = new SliderSetting(HEALTH_LABEL, DEFAULT_HEALTH, 2.0F, MAX_HEALTH, 1.0F, true).visibleWhen(() -> this.leaveMode.isSelected(HEALTH_VISIBILITY_MODE)).withDescription(HEALTH_DESCRIPTION);
      this.leaveSent = false;
      this.addSettings(this.leaveMode, this.distanceThreshold, this.healthThreshold);
   }

   @Subscribe
   public void onMovementInput(MovementInputEvent event) {
      if (this.leaveMode.isSelected(MOVEMENT_BLOCK_MODE) && deathArenaPending && mc.screen != null && Minecraft.getInstance().screen.getTitle().getString().toLowerCase().contains(MOVEMENT_BLOCK_TITLE_MARKER)) {
         event.setForwardImpulse(0.0F);
         event.setLeftImpulse(0.0F);
      }
   }
}
