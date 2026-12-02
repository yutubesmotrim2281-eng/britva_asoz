package britva.client.module.impl.utils;

import britva.client.BritvaClient;
import britva.client.event.Subscribe;
import britva.client.event.impl.MotionEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.setting.KeybindSetting;
import com.mojang.blaze3d.platform.InputConstants;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ChargedProjectiles;
import org.lwjgl.glfw.GLFW;
import sg.RadialSelectionWheel;

public class FTHelper extends Module {
   public static FTHelper INSTANCE;
   private final KeybindSetting crossbowKeybind;
   private final KeybindSetting shulkerKeybind;
   private final KeybindSetting disorientationKeybind;
   private final KeybindSetting trapKeybind;
   private final KeybindSetting revealDustKeybind;
   private final KeybindSetting layerKeybind;
   private final KeybindSetting fireWhirlwindKeybind;
   private final KeybindSetting divineAuraKeybind;
   private final KeybindSetting freezeSnowballKeybind;
   private final FTHelper.Bind[] itemBinds;
   private int stage;
   private int itemContainerSlot;
   private int waitTicks;
   private boolean busy;
   private boolean shulkerPickup;
   private final Random random;
   private static final String MODULE_NAME = "FTHelper";
   private static final String CROSSBOW_LABEL = "Арбалет";
   private static final String SHULKER_LABEL = "Шалкер";
   private static final String DISORIENTATION_LABEL = "Дезориентация";
   private static final String TRAP_LABEL = "Трапка";
   private static final String REVEAL_DUST_LABEL = "Явная пыль";
   private static final String LAYER_LABEL = "Пласт";
   private static final String FIRE_WHIRLWIND_LABEL = "Огненный смерч";
   private static final String DIVINE_AURA_LABEL = "Божья аура";
   private static final String FREEZE_SNOWBALL_LABEL = "Снежок заморозка";
   private static final String CROSSBOW_NAME_FRAGMENT = "арбалет";
   private static final String SHULKER_NAME_FRAGMENT = "шалкер";
   private static final String DISORIENTATION_NAME_FRAGMENT = "дезориентация";
   private static final String TRAP_NAME_FRAGMENT = "трапка";
   private static final String REVEAL_DUST_NAME_FRAGMENT = "явная пыль";
   private static final String LAYER_NAME_FRAGMENT = "пласт";
   private static final String FIRE_WHIRLWIND_NAME_FRAGMENT = "огненный смерч";
   private static final String DIVINE_AURA_NAME_FRAGMENT = "божья аура";
   private static final String FREEZE_SNOWBALL_NAME_FRAGMENT = "снежок заморозка";
   private static final String FORMATTING_CODE_PATTERN = "§[0-9a-fk-or]";
   private static final double USE_DELAY_TICKS = 0.1;

   private int findItemContainerSlot(Item item, String nameSubstring) {
      AbstractContainerMenu containerMenu = mc.player.containerMenu;

      for (int slot = 0; slot < containerMenu.slots.size(); slot++) {
         ItemStack stack = containerMenu.slots.get(slot).getItem();
         if (stack.is(item)
            && (nameSubstring == null || normalizedItemName(stack.getHoverName()).contains(nameSubstring.toLowerCase()))
            && (item != Items.CROSSBOW || this.isCrossbowCharged(stack))) {
            return slot;
         }
      }

      return -1;
   }

   public static boolean isKeybindDown(KeybindSetting keybind) {
      int keyCode = keybind.getKey();
      long windowHandle = Minecraft.getInstance().getWindow().getWindow();
      if (BritvaClient.isTextInputActive()) {
         return false;
      }

      if (keyCode >= 0) {
         return InputConstants.isKeyDown(windowHandle, keyCode);
      }

      return switch (keyCode) {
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

   private static String normalizedItemName(Component component) {
      return component == null ? "" : component.getString().replaceAll(FORMATTING_CODE_PATTERN, "").toLowerCase();
   }

   @Subscribe
   public void onMotion(MotionEvent event) {
      if (mc.player != null) {
         if (!sg.RadialSelectionWheel.getInstance().isOpen()) {
            if (mc.screen != null) {
               if (this.stage != 0 && this.stage != 3) {
                  this.resetItemUse();
               }
            } else if (this.stage != 0) {
               this.advanceItemUse();
            } else {
               for (FTHelper.Bind bind : this.itemBinds) {
                  boolean down = bind.keybindSetting.isBound()
                     && bind.keybindSetting.getKey() != 0
                     && isKeybindDown(bind.keybindSetting);
                  if (down && !bind.wasDown) {
                     List<FTHelper.Bind> sharedBinds = this.findBindsForKey(bind.keybindSetting.getKey());
                     List<FTHelper.Bind> availableBinds = this.filterAvailableBinds(sharedBinds);
                     if (availableBinds.size() >= 2) {
                        this.openSelectionWheel(bind.keybindSetting.getKey(), availableBinds);
                     } else if (availableBinds.size() == 1) {
                        this.beginItemUse(availableBinds.get(0));
                     }

                     for (FTHelper.Bind sharedBind : sharedBinds) {
                        sharedBind.wasDown = true;
                     }

                     return;
                  }

                  bind.wasDown = down;
               }
            }
         }
      }
   }

   public FTHelper() {
      super(MODULE_NAME, Category.Utils, -1, "");
      this.crossbowKeybind = new KeybindSetting(CROSSBOW_LABEL, "", -1, Items.CROSSBOW);
      this.shulkerKeybind = new KeybindSetting(SHULKER_LABEL, "", -1, Items.SHULKER_BOX);
      this.disorientationKeybind = new KeybindSetting(DISORIENTATION_LABEL, "", -1, Items.ENDER_EYE);
      this.trapKeybind = new KeybindSetting(TRAP_LABEL, "", -1, Items.NETHERITE_SCRAP);
      this.revealDustKeybind = new KeybindSetting(REVEAL_DUST_LABEL, "", -1, Items.SUGAR);
      this.layerKeybind = new KeybindSetting(LAYER_LABEL, "", -1, Items.DRIED_KELP);
      this.fireWhirlwindKeybind = new KeybindSetting(FIRE_WHIRLWIND_LABEL, "", -1, Items.FIRE_CHARGE);
      this.divineAuraKeybind = new KeybindSetting(DIVINE_AURA_LABEL, "", -1, Items.PHANTOM_MEMBRANE);
      this.freezeSnowballKeybind = new KeybindSetting(FREEZE_SNOWBALL_LABEL, "", -1, Items.SNOWBALL);
      this.itemBinds = new FTHelper.Bind[]{
         new FTHelper.Bind(this.crossbowKeybind, Items.CROSSBOW, CROSSBOW_NAME_FRAGMENT),
         new FTHelper.Bind(this.shulkerKeybind, Items.SHULKER_BOX, SHULKER_NAME_FRAGMENT),
         new FTHelper.Bind(this.disorientationKeybind, Items.ENDER_EYE, DISORIENTATION_NAME_FRAGMENT),
         new FTHelper.Bind(this.trapKeybind, Items.NETHERITE_SCRAP, TRAP_NAME_FRAGMENT),
         new FTHelper.Bind(this.revealDustKeybind, Items.SUGAR, REVEAL_DUST_NAME_FRAGMENT),
         new FTHelper.Bind(this.layerKeybind, Items.DRIED_KELP, LAYER_NAME_FRAGMENT),
         new FTHelper.Bind(this.fireWhirlwindKeybind, Items.FIRE_CHARGE, FIRE_WHIRLWIND_NAME_FRAGMENT),
         new FTHelper.Bind(this.divineAuraKeybind, Items.PHANTOM_MEMBRANE, DIVINE_AURA_NAME_FRAGMENT),
         new FTHelper.Bind(this.freezeSnowballKeybind, Items.SNOWBALL, FREEZE_SNOWBALL_NAME_FRAGMENT)
      };
      this.stage = 0;
      this.itemContainerSlot = -1;
      this.waitTicks = 0;
      this.busy = false;
      this.shulkerPickup = false;
      this.random = new Random();
      this.addSettings(this.crossbowKeybind, this.shulkerKeybind, this.disorientationKeybind, this.trapKeybind, this.revealDustKeybind, this.layerKeybind, this.fireWhirlwindKeybind, this.divineAuraKeybind, this.freezeSnowballKeybind);
      INSTANCE = this;
   }

   private List<FTHelper.Bind> filterAvailableBinds(List<FTHelper.Bind> binds) {
      List<FTHelper.Bind> availableBinds = new ArrayList<>();

      for (FTHelper.Bind bind : binds) {
         if (this.findItemContainerSlot(bind.item, bind.nameSubstring) != -1) {
            availableBinds.add(bind);
         }
      }

      return availableBinds;
   }

   private void openSelectionWheel(int keyCode, List<FTHelper.Bind> binds) {
      List<sg.RadialSelectionWheel.Entry> entries = new ArrayList<>();

      for (FTHelper.Bind bind : binds) {
         entries.add(
            new sg.RadialSelectionWheel.Entry(bind.keybindSetting.getIcon(), bind.keybindSetting.getName())
         );
      }

      sg.RadialSelectionWheel.getInstance().open(keyCode, entries, selectedIndex -> {
         if (this.stage == 0 && selectedIndex >= 0 && selectedIndex < binds.size()) {
            this.beginItemUse(binds.get(selectedIndex));
         }
      });
   }

   private void useMainHandItem() {
      mc.gameMode
         .startPrediction(
            mc.level,
            sequence -> new ServerboundUseItemPacket(InteractionHand.MAIN_HAND, sequence, mc.player.getYRot(), mc.player.getXRot())
         );
      mc.player.swing(InteractionHand.MAIN_HAND);
   }

   private void pickupShulkerItem(int containerSlot) {
      mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId, containerSlot, 1, ClickType.PICKUP, mc.player);
   }

   private void sendPacket(Packet<?> packet) {
      if (mc.player != null && mc.player.connection != null) {
         mc.player.connection.send(packet);
      }
   }

   private void resetItemUse() {
      this.stage = 0;
      this.itemContainerSlot = -1;
      this.waitTicks = 0;
      this.busy = false;
      this.shulkerPickup = false;
   }

   private boolean isCrossbowCharged(ItemStack stack) {
      ChargedProjectiles chargedProjectiles = stack.get(DataComponents.CHARGED_PROJECTILES);
      return chargedProjectiles != null && !chargedProjectiles.isEmpty();
   }

   private void beginItemUse(FTHelper.Bind bind) {
      this.itemContainerSlot = this.findItemContainerSlot(bind.item, bind.nameSubstring);
      if (this.itemContainerSlot == -1) {
         this.resetItemUse();
      } else {
         this.shulkerPickup = bind.keybindSetting == this.shulkerKeybind;
         this.busy = true;
         this.waitTicks = 0;
         this.stage = 1;
      }
   }

   @Override
   public void onDisabled() {
      super.onDisabled();
      this.resetItemUse();

      for (FTHelper.Bind bind : this.itemBinds) {
         bind.wasDown = false;
      }
   }

   private List<FTHelper.Bind> findBindsForKey(int keyCode) {
      List<FTHelper.Bind> matchingBinds = new ArrayList<>();

      for (FTHelper.Bind bind : this.itemBinds) {
         if (bind.keybindSetting.isBound() && bind.keybindSetting.getKey() == keyCode) {
            matchingBinds.add(bind);
         }
      }

      return matchingBinds;
   }

   private void swapWithSelectedHotbarSlot(int containerSlot) {
      mc.gameMode
         .handleInventoryMouseClick(mc.player.containerMenu.containerId, containerSlot, mc.player.getInventory().selected, ClickType.SWAP, mc.player);
   }

   public boolean isBusy() {
      return this.busy;
   }

   private void advanceItemUse() {
      if (mc.level != null) {
         switch (this.stage) {
            case 1:
               if (this.waitTicks++ < USE_DELAY_TICKS) {
                  return;
               }

               this.stage = 2;
               break;
            case 2:
               if (this.shulkerPickup) {
                  this.pickupShulkerItem(this.itemContainerSlot);
                  this.resetItemUse();
               } else {
                  this.swapWithSelectedHotbarSlot(this.itemContainerSlot);
                  this.useMainHandItem();
                  this.stage = 3;
               }
               break;
            case 3:
               this.swapWithSelectedHotbarSlot(this.itemContainerSlot);
               this.sendRandomPickupAllPacket();
               this.resetItemUse();
         }
      }
   }

   private void sendRandomPickupAllPacket() {
      AbstractContainerMenu containerMenu = mc.player.containerMenu;
      ItemStack randomStack = BuiltInRegistries.ITEM.byId(this.random.nextInt(100)).getDefaultInstance();
      this.sendPacket(
         new ServerboundContainerClickPacket(
            containerMenu.containerId,
            containerMenu.getStateId(),
            0,
            0,
            ClickType.PICKUP_ALL,
            randomStack,
            Int2ObjectMaps.singleton(0, randomStack)
         )
      );
   }

   private static class Bind {
      final KeybindSetting keybindSetting;
      final Item item;
      final String nameSubstring;
      boolean wasDown = false;

      Bind(KeybindSetting keybind, Item item, String nameSubstring) {
         this.keybindSetting = keybind;
         this.item = item;
         this.nameSubstring = nameSubstring;
      }
   }
}
