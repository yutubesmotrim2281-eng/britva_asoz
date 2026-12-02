package britva.client.module.impl.combat;

import britva.client.event.Subscribe;
import britva.client.event.impl.KeyboardBindEvent;
import britva.client.event.impl.MouseBindEvent;
import britva.client.event.impl.PlayerUpdateEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.setting.BooleanSetting;
import britva.client.setting.KeybindSetting;
import britva.client.setting.ModeSetting;
import britva.client.util.time.Stopwatch;
import com.ibm.icu.impl.Pair;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import sg.LazyValue;
import sg.RadialSelectionWheel;

public class AutoSwap extends Module {
   private static final Pattern BRACKET_PREFIX_PATTERN = Pattern.compile(AutoSwap.BRACKET_PREFIX_REGEX);
   public static sg.LazyValue<AutoSwap> INSTANCE = sg.LazyValue.of(() -> Module.getModule(AutoSwap.class));
   private static final long вю = 50L;
   public final ModeSetting mode;
   public final ModeSetting firstItem;
   public final ModeSetting secondItem;
   public final BooleanSetting onlyEnchanted;
   public final KeybindSetting swapKey;
   private final Stopwatch swapTimer;
   private int pendingSlot;
   private int pendingTicks;
   public static boolean legacySwapPending = false;
   private static final String MODULE_NAME = "AutoSwap";
   private static final String MODULE_DESCRIPTION = "Автосвап предметов по кнопке";
   private static final String MODE_LABEL = "Режим";
   private static final String DEFAULT_MODE = "Старый";
   private static final String LEGACY_MODE_OPTION = "Старый";
   private static final String RADIAL_MODE_OPTION = "Новый";
   private static final String FIRST_ITEM_LABEL = "Предмет";
   private static final String DEFAULT_FIRST_ITEM = "Сфера";
   private static final String FIRST_SPHERE_OPTION = "Сфера";
   private static final String FIRST_TALISMAN_OPTION = "Талик";
   private static final String SECOND_ITEM_LABEL = "Свапать на";
   private static final String DEFAULT_SECOND_ITEM = "Талик";
   private static final String SECOND_SPHERE_OPTION = "Сфера";
   private static final String SECOND_TALISMAN_OPTION = "Талик";
   private static final String ONLY_ENCHANTED_LABEL = "Только зачарованые";
   private static final String SWAP_KEY_LABEL = "Кнопка свапа";
   private static final String SWAP_SEARCH_ALIAS = "Свап";
   private static final String AUTO_SWAP_SEARCH_ALIAS = "автосвап";
   private static final String ENGLISH_SWAP_SEARCH_ALIAS = "ItemSwap";
   private static final double ACTIVE_SWAP_DELAY_MILLIS = 50.0;
   private static final String RADIAL_MODE_NAME = "Новый";
   private static final String MISSING_ATTRIBUTE_KEY = "?";
   private static final String ATTRIBUTE_SEPARATOR = ";";
   private static final double PENDING_SWAP_TICK_THRESHOLD = 0.1;
   private static final double LEGACY_SWAP_DELAY_MILLIS = 50.0;
   private static final String TALISMAN_ITEM_NAME = "Талик";
   private static final String SPHERE_ITEM_NAME = "Сфера";
   private static final String ENCHANTED_LEGACY_MODE = "Старый";
   private static final String SECOND_ITEM_LEGACY_MODE = "Старый";
   private static final String FIRST_ITEM_LEGACY_MODE = "Старый";
   private static final String BRACKET_PREFIX_REGEX = "^\\s*(?:\\[[^\\]]*\\]\\s*)+";

   private Item itemForLabel(String label) {
      return switch (label) {
         case TALISMAN_ITEM_NAME -> Items.TOTEM_OF_UNDYING;
         case SPHERE_ITEM_NAME -> Items.PLAYER_HEAD;
         default -> Items.AIR;
      };
   }

   public Slot findItemSlot(Item item) {
      if (mc.player == null) {
         return null;
      }

      Item headItem = mc.player.getItemBySlot(EquipmentSlot.HEAD).getItem();
      boolean requireGlint = this.onlyEnchanted.getValue() && item.equals(Items.TOTEM_OF_UNDYING);
      if (headItem.equals(item)) {
         return null;
      }

      for (Slot slot : mc.player.containerMenu.slots) {
         ItemStack stack = slot.getItem();
         if (stack.getItem().equals(item)
            && (!requireGlint || this.hasGlintOverride(stack))) {
            return slot;
         }
      }

      return null;
   }

   public boolean isSwapActive() {
      return legacySwapPending && !this.swapTimer.hasElapsedAtLeast(ACTIVE_SWAP_DELAY_MILLIS) || this.pendingSlot >= 0;
   }

   @Subscribe
   public void onPlayerUpdate(PlayerUpdateEvent event) {
      if (mc.screen != null) {
         this.pendingSlot = -1;
         this.pendingTicks = 0;
         legacySwapPending = false;
      } else {
         if (this.pendingSlot >= 0) {
            if (this.pendingTicks++ < PENDING_SWAP_TICK_THRESHOLD) {
               return;
            }

            this.swapSlotIntoHand(this.pendingSlot, InteractionHand.OFF_HAND);
            this.pendingSlot = -1;
         }

         if (legacySwapPending) {
            if (this.swapTimer.hasElapsedAtLeast(LEGACY_SWAP_DELAY_MILLIS)) {
               this.performLegacySwap();
               legacySwapPending = false;
            }
         }
      }
   }

   private boolean hasAttributeModifiers(ItemStack stack) {
      ItemAttributeModifiers modifiers = stack.get(DataComponents.ATTRIBUTE_MODIFIERS);
      return modifiers != null && !modifiers.modifiers().isEmpty();
   }

   public void swapSlotIntoHand(int slot, InteractionHand hand) {
      this.runAndCloseContainer(
         () -> {
            int swapButton = hand == InteractionHand.MAIN_HAND ? mc.player.getInventory().selected : 40;
            mc.gameMode
               .handleInventoryMouseClick(mc.player.containerMenu.containerId, slot, swapButton, ClickType.SWAP, mc.player);
         }
      );
   }

   private String stripBracketPrefixes(String name) {
      return BRACKET_PREFIX_PATTERN.matcher(name).replaceAll("").trim();
   }

   private Pair<Item, Item> selectedItemPair() {
      return Pair.of(this.itemForLabel(this.firstItem.getValue()), this.itemForLabel(this.secondItem.getValue()));
   }

   @Subscribe
   public void onMouseBind(MouseBindEvent event) {
      if (event.getAction() == 1 && this.swapKey.getValue() == event.getKey()) {
         this.handleSwapBind();
      }
   }

   private boolean hasGlintOverride(ItemStack stack) {
      Boolean glintOverride = stack.get(DataComponents.ENCHANTMENT_GLINT_OVERRIDE);
      return glintOverride != null && glintOverride;
   }

   private String itemAttributeSignature(ItemStack stack) {
      ItemAttributeModifiers modifiers = stack.get(DataComponents.ATTRIBUTE_MODIFIERS);
      List<String> attributes = new ArrayList<>();
      if (modifiers != null) {
         for (ItemAttributeModifiers.Entry modifierEntry : modifiers.modifiers()) {
            String attributeName = modifierEntry.attribute()
               .unwrapKey()
               .map(attributeKey -> attributeKey.location().toString())
               .orElse(MISSING_ATTRIBUTE_KEY);
            attributes.add(
               attributeName
                  + "="
                  + modifierEntry.modifier().amount()
                  + "/"
                  + modifierEntry.modifier().operation()
                  + "@"
                  + modifierEntry.slot()
            );
         }
      }

      Collections.sort(attributes);
      return stack.getItem().getDescriptionId() + "|" + String.join(ATTRIBUTE_SEPARATOR, attributes);
   }

   public AutoSwap() {
      super(MODULE_NAME, Category.Combat, -1, MODULE_DESCRIPTION);
      this.mode = new ModeSetting(MODE_LABEL, DEFAULT_MODE, LEGACY_MODE_OPTION, RADIAL_MODE_OPTION);
      this.firstItem = new ModeSetting(FIRST_ITEM_LABEL, DEFAULT_FIRST_ITEM, FIRST_SPHERE_OPTION, FIRST_TALISMAN_OPTION).visibleWhen(() -> this.mode.isSelected(FIRST_ITEM_LEGACY_MODE));
      this.secondItem = new ModeSetting(SECOND_ITEM_LABEL, DEFAULT_SECOND_ITEM, SECOND_SPHERE_OPTION, SECOND_TALISMAN_OPTION).visibleWhen(() -> this.mode.isSelected(SECOND_ITEM_LEGACY_MODE));
      this.onlyEnchanted = new BooleanSetting(ONLY_ENCHANTED_LABEL, true).visibleWhen(() -> this.mode.isSelected(ENCHANTED_LEGACY_MODE));
      this.swapKey = new KeybindSetting(SWAP_KEY_LABEL, "", -1);
      this.swapTimer = new Stopwatch();
      this.pendingSlot = -1;
      this.pendingTicks = 0;
      this.addSettings(this.mode, this.firstItem, this.secondItem, this.onlyEnchanted, this.swapKey);
      this.addSearchAliases(SWAP_SEARCH_ALIAS, AUTO_SWAP_SEARCH_ALIAS, ENGLISH_SWAP_SEARCH_ALIAS);
   }

   private void queueLegacySwap() {
      legacySwapPending = true;
      this.swapTimer.reset();
   }

   public void runInventoryAction(Runnable action, boolean closeContainer) {
      action.run();
      if (closeContainer && mc.player != null) {
         mc.player.connection.send(new ServerboundContainerClosePacket(mc.player.containerMenu.containerId));
      }
   }

   private void queueSlotSwap(int slot) {
      this.pendingSlot = slot;
      this.pendingTicks = 0;
   }

   @Subscribe
   public void onKeyboardBind(KeyboardBindEvent event) {
      if (event.getAction() == 1 && this.swapKey.getValue() == event.getKey()) {
         this.handleSwapBind();
      }
   }

   private void openRadialSelection() {
      if (mc.player != null && !sg.RadialSelectionWheel.getInstance().isOpen()) {
         List<sg.RadialSelectionWheel.Entry> wheelEntries = new ArrayList<>();
         List<Slot> slots = new ArrayList<>();
         Set<String> seenSignatures = new HashSet<>();
         ItemStack offhandStack = mc.player.getOffhandItem();
         if (!offhandStack.isEmpty()) {
            seenSignatures.add(this.itemAttributeSignature(offhandStack));
         }

         for (Slot slot : mc.player.containerMenu.slots) {
            ItemStack stack = slot.getItem();
            if (!stack.isEmpty()) {
               Item item = stack.getItem();
               if ((item == Items.PLAYER_HEAD || item == Items.TOTEM_OF_UNDYING)
                  && this.hasAttributeModifiers(stack)
                  && seenSignatures.add(this.itemAttributeSignature(stack))) {
                  wheelEntries.add(
                     new sg.RadialSelectionWheel.Entry(stack, this.stripBracketPrefixes(stack.getHoverName().getString()))
                  );
                  slots.add(slot);
               }
            }
         }

         if (!wheelEntries.isEmpty()) {
            if (wheelEntries.size() == 1) {
               this.queueSlotSwap(slots.get(0).index);
            } else {
               sg.RadialSelectionWheel.getInstance().open(this.swapKey.getValue(), wheelEntries, selectionIndex -> {
                  if (selectionIndex >= 0 && selectionIndex < slots.size()) {
                     this.queueSlotSwap(slots.get(selectionIndex).index);
                  }
               });
            }
         }
      }
   }

   private void performLegacySwap() {
      if (mc.player != null) {
         Item offhandItem = mc.player.getOffhandItem().getItem();
         Pair<Item, Item> itemPair = this.selectedItemPair();
         Slot firstSlot = this.findItemSlot(itemPair.first);
         Slot secondSlot = this.findItemSlot(itemPair.second);
         if (firstSlot != null && secondSlot != null) {
            Slot swapSlot = offhandItem != firstSlot.getItem().getItem()
               ? firstSlot
               : secondSlot;
            this.swapSlotIntoHand(swapSlot.index, InteractionHand.OFF_HAND);
         }
      }
   }

   private void handleSwapBind() {
      if (mc.screen == null) {
         if (RADIAL_MODE_NAME.equals(this.mode.getValue())) {
            this.openRadialSelection();
         } else {
            this.queueLegacySwap();
         }
      }
   }

   public void runAndCloseContainer(Runnable action) {
      this.runInventoryAction(action, true);
   }
}
