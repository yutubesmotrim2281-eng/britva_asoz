package britva.client.module.impl.player;

import britva.client.chat.ClientChat;
import britva.client.event.Subscribe;
import britva.client.event.impl.EventPacket;
import britva.client.event.impl.KeyboardBindEvent;
import britva.client.event.impl.MouseBindEvent;
import britva.client.event.impl.MovementInputEvent;
import britva.client.event.impl.PlayerUpdateEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.setting.KeybindSetting;
import britva.client.util.time.Stopwatch;
import britva.client.util.world.ClientWorldUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import sg.LazyValue;
import sg.InventoryActions;

public class ElytraHelper extends Module {
   public static sg.LazyValue<ElytraHelper> INSTANCE = sg.LazyValue.of(() -> Module.getModule(ElytraHelper.class));
   public final KeybindSetting swapKey;
   public final KeybindSetting fireworkKey;
   public ItemStack chestItem;
   public final sg.InventoryActions.HeldSlotRestoreState heldSlotRestoreState;
   public static Stopwatch inputCooldown = new Stopwatch();
   public long heldSlotRestoreReferenceMillis;
   public boolean swapPending;
   Stopwatch swapTimer;
   private static final String MODULE_NAME = "ElytraHelper";
   private static final String DESCRIPTION = "Менеджер элитры";
   private static final String SWAP_KEY_LABEL = "Кнопка свапа";
   private static final String FIREWORK_KEY_LABEL = "Кнопка фейерверков";
   private static final String ALIAS_ELYTRA_HELPER = "элитрахелпер";
   private static final String ALIAS_ELYTRA_MANAGER_RUSSIAN = "элитраменеджер";
   private static final String ALIAS_ELYTRA_MANAGER = "Elytra Manager";
   private static final double SWAP_INPUT_BLOCK_MILLIS = 150.0;
   private static final double KEYBOARD_SWAP_COOLDOWN_MILLIS = 100.0;
   private static final double KEYBOARD_FIREWORK_COOLDOWN_MILLIS = 200.0;
   private static final double MOUSE_SWAP_COOLDOWN_MILLIS = 100.0;
   private static final double MOUSE_FIREWORK_COOLDOWN_MILLIS = 200.0;
   private static final double MOVEMENT_LOCK_MILLIS = 150.0;
   private static final double CHEST_SWAP_DELAY_MILLIS = 130.0;
   private static final long HELD_SLOT_RESTORE_DELAY_MILLIS = 200L;

   @Subscribe
   private void onPlayerUpdate(PlayerUpdateEvent event) {
      if (mc.player != null) {
         this.chestItem = mc.player.getItemBySlot(EquipmentSlot.CHEST);
         if (inputCooldown.hasElapsedAtLeast(MOVEMENT_LOCK_MILLIS)) {
            if (this.swapPending && this.swapTimer.hasElapsed(CHEST_SWAP_DELAY_MILLIS, true)) {
               this.swapChestEquipment(this.chestItem);
               this.swapPending = false;
            }

            this.heldSlotRestoreState.restoreSlot(System.currentTimeMillis() - this.heldSlotRestoreReferenceMillis > HELD_SLOT_RESTORE_DELAY_MILLIS);
         } else {
            KeyMapping[] movementKeys = new KeyMapping[]{
               mc.options.keyUp, mc.options.keyDown, mc.options.keyLeft, mc.options.keyRight, mc.options.keyJump, mc.options.keySprint
            };

            for (KeyMapping movementKey : movementKeys) {
               movementKey.setDown(false);
            }
         }
      }
   }

   @Subscribe
   private void onPacket(EventPacket event) {
      this.heldSlotRestoreState.onPacket(event);
   }

   private void swapChestEquipment(ItemStack chestStack) {
      if (mc.screen == null) {
         if (chestStack.getItem() == Items.ELYTRA) {
            int chestplateSlot = this.findPreferredChestplate();
            if (chestplateSlot >= 0) {
               int elytraStagingSlot = sg.InventoryActions.findEmptyContainerSlot();
               if (elytraStagingSlot >= 0) {
                  sg.InventoryActions.swapStacks(6, elytraStagingSlot);
                  sg.InventoryActions.swapStacks(chestplateSlot, 6);
                  ClientChat.send(ChatFormatting.GREEN + "Надел нагрудник");
               } else {
                  ClientChat.send(ChatFormatting.RED + "Нет свободного слота, не могу снять элитру!");
               }
            } else {
               ClientChat.send(ChatFormatting.YELLOW + "В инвентаре нет нагрудника");
            }
         } else {
            int elytraSlot = this.findInventoryItem(Items.ELYTRA);
            if (elytraSlot >= 0) {
               int chestplateStagingSlot = sg.InventoryActions.findEmptyContainerSlot();
               if (chestplateStagingSlot >= 0) {
                  sg.InventoryActions.swapStacks(6, chestplateStagingSlot);
                  sg.InventoryActions.swapStacks(elytraSlot, 6);
                  ClientChat.send(ChatFormatting.GREEN + "Надел элитру");
               } else {
                  ClientChat.send(ChatFormatting.RED + "Нет свободного слота, не могу снять нагрудник!");
               }
            } else {
               ClientChat.send(ChatFormatting.YELLOW + "В инвентаре нет элитры");
            }
         }
      }
   }

   @Subscribe
   private void onMouseBind(MouseBindEvent event) {
      if (event.getAction() == 1) {
         if (event.getKey() == this.swapKey.getKey() && inputCooldown.hasElapsedAtLeast(MOUSE_SWAP_COOLDOWN_MILLIS)) {
            inputCooldown.reset();
            this.swapTimer.reset();
            this.swapPending = true;
         }

         if (event.getKey() == this.fireworkKey.getKey() && inputCooldown.hasElapsedAtLeast(MOUSE_FIREWORK_COOLDOWN_MILLIS) && mc.player.isFallFlying()) {
            sg.InventoryActions.useItem(Items.FIREWORK_ROCKET);
         }
      }
   }

   @Override
   public void onDisabled() {
      inputCooldown.reset();
      super.onDisabled();
   }

   public ElytraHelper() {
      super(MODULE_NAME, Category.Player, -1, DESCRIPTION);
      this.swapKey = new KeybindSetting(SWAP_KEY_LABEL, "", -1);
      this.fireworkKey = new KeybindSetting(FIREWORK_KEY_LABEL, "", -1);
      this.chestItem = ItemStack.EMPTY;
      this.heldSlotRestoreState = new sg.InventoryActions.HeldSlotRestoreState();
      this.swapTimer = new Stopwatch();
      this.addSettings(this.swapKey, this.fireworkKey);
      this.addSearchAliases(ALIAS_ELYTRA_HELPER, ALIAS_ELYTRA_MANAGER_RUSSIAN, ALIAS_ELYTRA_MANAGER);
   }

   public boolean isSwapInputBlocked() {
      return this.swapPending && !inputCooldown.hasElapsedAtLeast(SWAP_INPUT_BLOCK_MILLIS);
   }

   @Subscribe
   public void onMovementInput(MovementInputEvent event) {
   }

   private int findInventoryItem(Item item) {
      return sg.InventoryActions.findItemContainerSlot(item);
   }

   private int findPreferredChestplate() {
      Item[] preferredChestplates = new Item[]{Items.NETHERITE_CHESTPLATE, Items.DIAMOND_CHESTPLATE};

      for (Item preferredItem : preferredChestplates) {
         for (int slot = 0; slot < 36; slot++) {
            Item inventoryItem = mc.player.getInventory().getItem(slot).getItem();
            if (inventoryItem == preferredItem) {
               if (slot < 9) {
                  slot += 36;
               }

               return slot;
            }
         }
      }

      return -1;
   }

   @Subscribe
   private void onKeyboardBind(KeyboardBindEvent event) {
      if (event.getAction() == 1 && !ClientWorldUtils.isInCombat()) {
         if (event.getKey() == this.swapKey.getKey() && inputCooldown.hasElapsedAtLeast(KEYBOARD_SWAP_COOLDOWN_MILLIS)) {
            inputCooldown.reset();
            this.swapTimer.reset();
            this.swapPending = true;
         }

         if (event.getKey() == this.fireworkKey.getKey() && inputCooldown.hasElapsedAtLeast(KEYBOARD_FIREWORK_COOLDOWN_MILLIS) && mc.player.isFallFlying()) {
            sg.InventoryActions.useItem(Items.FIREWORK_ROCKET);
         }
      }
   }
}
