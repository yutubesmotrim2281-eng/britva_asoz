package britva.client.module.impl.utils;

import britva.client.BritvaClient;
import britva.client.chat.ClientChat;
import britva.client.event.Subscribe;
import britva.client.event.impl.MotionEvent;
import britva.client.event.impl.PlayerUpdateEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.setting.KeybindSetting;
import com.mojang.blaze3d.platform.InputConstants;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import java.util.Random;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;
import org.lwjgl.glfw.GLFW;
import sg.NeuroBoostCoordinator;

public class ClickHelper extends Module {
   public static ClickHelper INSTANCE;
   KeybindSetting pearlKey;
   KeybindSetting friendKey;
   private boolean pearlKeyHeld;
   private boolean friendKeyHeld;
   private int pearlPhase;
   private int pearlSlot;
   private int phaseDelayTicks;
   private boolean pearlUseActive;
   private final Random random;
   private static final String MODULE_NAME = "ClickHelper";
   private static final String PEARL_KEY_LABEL = "Пёрка";
   private static final String FRIEND_KEY_LABEL = "Друзья";

   private void sendPacket(Packet<?> packet) {
      if (mc.player != null && mc.player.connection != null) {
         mc.player.connection.send(packet);
      }
   }

   public ClickHelper() {
      super(MODULE_NAME, Category.Utils, -1, "");
      this.pearlKey = new KeybindSetting(PEARL_KEY_LABEL, "", -1);
      this.friendKey = new KeybindSetting(FRIEND_KEY_LABEL, "", -1);
      this.pearlKeyHeld = false;
      this.friendKeyHeld = false;
      this.pearlPhase = 0;
      this.pearlSlot = -1;
      this.phaseDelayTicks = 0;
      this.pearlUseActive = false;
      this.random = new Random();
      this.addSettings(this.pearlKey, this.friendKey);
      INSTANCE = this;
   }

   private void sendRandomizedPickupAll() {
      AbstractContainerMenu menu = mc.player.containerMenu;
      ItemStack randomStack = BuiltInRegistries.ITEM.byId(this.random.nextInt(100)).getDefaultInstance();
      this.sendPacket(
         new ServerboundContainerClickPacket(
            menu.containerId,
            menu.getStateId(),
            0,
            0,
            ClickType.PICKUP_ALL,
            randomStack,
            Int2ObjectMaps.singleton(0, randomStack)
         )
      );
   }

   private void resetPearlUse() {
      this.pearlPhase = 0;
      this.pearlSlot = -1;
      this.phaseDelayTicks = 0;
      this.pearlUseActive = false;
   }

   private void announceFriendToggle(String playerName, boolean removed) {
      ClientChat.send(
         playerName + (removed ? ChatFormatting.RED + " удалён из друзей" : ChatFormatting.GREEN + " добавлен в друзья")
      );
   }

   private void swapWithSelectedSlot(int slot) {
      mc.gameMode
         .handleInventoryMouseClick(mc.player.containerMenu.containerId, slot, mc.player.getInventory().selected, ClickType.SWAP, mc.player);
   }

   private void useMainHand() {
      mc.gameMode
         .startPrediction(
            mc.level,
            sequence -> new ServerboundUseItemPacket(InteractionHand.MAIN_HAND, sequence, mc.player.getYRot(), mc.player.getXRot())
         );
      mc.player.swing(InteractionHand.MAIN_HAND);
   }

   public static boolean isKeyDown(KeybindSetting keybind) {
      int key = keybind.getKey();
      long windowHandle = Minecraft.getInstance().getWindow().getWindow();
      if (BritvaClient.isTextInputActive()) {
         return false;
      }

      if (key >= 0) {
         return InputConstants.isKeyDown(windowHandle, key);
      }

      return switch (key) {
         case -100 -> GLFW.glfwGetMouseButton(windowHandle, 0) == 1;
         case -99 -> GLFW.glfwGetMouseButton(windowHandle, 1) == 1;
         case -98 -> GLFW.glfwGetMouseButton(windowHandle, 2) == 1;
         case -97 -> GLFW.glfwGetMouseButton(windowHandle, 3) == 1;
         case -96 -> GLFW.glfwGetMouseButton(windowHandle, 4) == 1;
         case -95 -> GLFW.glfwGetMouseButton(windowHandle, 5) == 1;
         case -94 -> GLFW.glfwGetMouseButton(windowHandle, 6) == 1;
         case -93 -> GLFW.glfwGetMouseButton(windowHandle, 7) == 1;
         default -> false;
      };
   }

   private void toggleTargetFriend() {
      if (mc.player != null && mc.crosshairPickEntity instanceof Player) {
         Entity target = mc.crosshairPickEntity;
         String playerName = target.getName().getString();
         this.announceFriendToggle(playerName, !BritvaClient.getInstance().getFriendManager().toggleFriend(playerName));
      }
   }

   private void pollKeyEdges() {
      if (mc.screen == null) {
         boolean pearlPressed = this.pearlKey.getKey() != 0 && isKeyDown(this.pearlKey);
         boolean friendPressed = this.friendKey.getKey() != 0 && isKeyDown(this.friendKey);
         boolean targetIsNotPlayer = !(
            mc.hitResult instanceof EntityHitResult entityHit && entityHit.getEntity() instanceof Player
         );
         if (pearlPressed && !this.pearlKeyHeld && targetIsNotPlayer) {
            this.beginPearlUse();
         }

         this.pearlKeyHeld = pearlPressed;
         if (friendPressed && !this.friendKeyHeld) {
            this.toggleTargetFriend();
         }

         this.friendKeyHeld = friendPressed;
      }
   }

   @Subscribe
   public void onMotion(MotionEvent event) {
      if (mc.player != null) {
         if (this.pearlPhase != 0) {
            this.advancePearlUse();
         } else {
            this.pollKeyEdges();
         }
      }
   }

   private void advancePearlUse() {
      if (mc.level != null) {
         switch (this.pearlPhase) {
            case 1:
               this.beforePearlPhase();
               if (this.phaseDelayTicks++ < 0) {
                  return;
               }

               this.pearlPhase = 2;
               break;
            case 2:
               this.beforePearlPhase();
               this.swapWithSelectedSlot(this.pearlSlot);
               this.useMainHand();
               this.pearlPhase = 3;
               break;
            case 3:
               this.swapWithSelectedSlot(this.pearlSlot);
               this.sendRandomizedPickupAll();
               this.resetPearlUse();
         }
      }
   }

   @Override
   public void onDisabled() {
      super.onDisabled();
      this.resetPearlUse();
      this.pearlKeyHeld = false;
      this.friendKeyHeld = false;
   }

   private int findPearlSlot() {
      AbstractContainerMenu menu = mc.player.containerMenu;

      for (int slot = 0; slot < menu.slots.size(); slot++) {
         if (menu.slots.get(slot).getItem().is(Items.ENDER_PEARL)) {
            return slot;
         }
      }

      return -1;
   }

   @Subscribe
   public void onPlayerUpdate(PlayerUpdateEvent event) {
      if (mc.player != null && this.pearlPhase == 0) {
         if (sg.NeuroBoostCoordinator.isActive()) {
            this.pollKeyEdges();
         }
      }
   }

   public boolean isPearlUseActive() {
      return this.pearlUseActive;
   }

   private void beginPearlUse() {
      if (sg.NeuroBoostCoordinator.isActive()) {
         sg.NeuroBoostCoordinator.game().usePearl();
      } else {
         this.pearlSlot = this.findPearlSlot();
         if (this.pearlSlot == -1) {
            this.resetPearlUse();
         } else {
            this.pearlUseActive = true;
            this.phaseDelayTicks = 0;
            this.pearlPhase = 1;
         }
      }
   }

   private void beforePearlPhase() {
   }
}
