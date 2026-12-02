package sg;

import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public final class EventLootInventoryRules {
   private static final int ъП = 20;
   private static final int ъэ = 3;
   public static final int ъ1 = 12;
   private static final String MISSING_PLAYER_REQUIREMENT = "игрока нет";
   private static final String MISSING_CARROT_MESSAGE = "нет золотой моркови";
   private static final String MISSING_PEARL_MESSAGE = "нет эндер-жемчуга";
   private static final String MISSING_ELYTRA_MESSAGE = "вам нужны элитры от прочности 3 (Желательно прочность 5)";
   private static final String MISSING_ROCKETS_MESSAGE = "нужно минимум 20 фейерверков";
   private static final String MISSING_PLAYER_ARMOR_MESSAGE = "игрока нет";
   private static final String EMPTY_ITEM_DESCRIPTION = "пусто";

   public static boolean isCombatChestplate(ItemStack stack) {
      return !stack.isEmpty()
         && (stack.getItem() == Items.DIAMOND_CHESTPLATE || stack.getItem() == Items.NETHERITE_CHESTPLATE);
   }

   public static boolean isUsableElytra(ItemStack stack) {
      if (stack.isEmpty() || stack.getItem() != Items.ELYTRA) {
         return false;
      }

      if (enchantmentLevel(stack, Enchantments.UNBREAKING) < 3) {
         return false;
      }

      if (stack.isDamageableItem() && stack.getMaxDamage() > 0) {
         int durabilityPercent = 100
            * (stack.getMaxDamage() - stack.getDamageValue())
            / stack.getMaxDamage();
         if (durabilityPercent < 12) {
            return false;
         }
      }

      return true;
   }

   public static int rocketFlightDuration(ItemStack stack) {
      Fireworks fireworks = stack.get(DataComponents.FIREWORKS);
      return fireworks == null ? 0 : fireworks.flightDuration();
   }

   public static boolean shouldKeepStack(Player player, ItemStack stack, int unusedSlot) {
      return shouldKeepStack(player, stack, unusedSlot, 0);
   }

   private static String itemDescription(ItemStack stack) {
      return stack.isEmpty() ? EMPTY_ITEM_DESCRIPTION : stack.getItem().toString();
   }

   public static boolean isWearingCombatChestplate(Player player) {
      return isCombatChestplate(player.getItemBySlot(EquipmentSlot.CHEST));
   }

   public static boolean shouldKeepStack(Player player, ItemStack stack, int unusedSlot, int unusedMode) {
      if (stack.isEmpty()) {
         return true;
      } else {
         Item item = stack.getItem();
         if (item == Items.ENDER_PEARL) {
            return true;
         } else if (item == Items.GOLDEN_CARROT) {
            return true;
         } else if (isTotem(stack)) {
            return true;
         } else if (item == Items.ENCHANTED_GOLDEN_APPLE) {
            return isHotbarStack(player, stack);
         } else if (item == Items.FIREWORK_ROCKET) {
            return rocketFlightDuration(stack) > 0;
         } else if (isUsableElytra(stack)) {
            return true;
         } else if (isWornStack(player, stack)) {
            return true;
         } else if (isCombatChestplate(stack)) {
            return !isWearingCombatChestplate(player);
         } else {
            return item == Items.TOTEM_OF_UNDYING ? isOffhandStack(player, stack) : false;
         }
      }
   }

   public static String missingRequirement(Player player) {
      return missingRequirement(player, true);
   }

   public static String missingArmorRequirement(Player player) {
      if (player == null) {
         return MISSING_PLAYER_ARMOR_MESSAGE;
      }

      ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
      ItemStack leggings = player.getItemBySlot(EquipmentSlot.LEGS);
      ItemStack boots = player.getItemBySlot(EquipmentSlot.FEET);
      ItemStack chestplate = player.getItemBySlot(EquipmentSlot.CHEST);
      if (!isCombatArmor(helmet)) {
         return "шлем не алмазный и не незеритовый: " + itemDescription(helmet);
      }

      if (!isCombatArmor(leggings)) {
         return "штаны не алмазные и не незеритовые: " + itemDescription(leggings);
      }

      if (!isCombatArmor(boots)) {
         return "ботинки не алмазные и не незеритовые: " + itemDescription(boots);
      }

      if (!isCombatArmor(chestplate) && !hasCombatChestplate(player)) {
         return "нет алмазного или незеритового нагрудника (на груди " + itemDescription(chestplate) + ")";
      }

      int featherFalling = enchantmentLevel(boots, Enchantments.FEATHER_FALLING);
      return featherFalling < 4 ? "на ботинках Невесомость " + featherFalling + ", нужна 4 и выше" : null;
   }

   public static boolean hasUsableElytra(Player player) {
      for (ItemStack stack : player.getInventory().items) {
         if (isUsableElytra(stack)) {
            return true;
         }
      }

      return isUsableElytra(player.getItemBySlot(EquipmentSlot.CHEST));
   }

   public static int countItem(Player player, Item item) {
      int count = 0;

      for (ItemStack stack : player.getInventory().items) {
         if (!stack.isEmpty() && stack.getItem() == item) {
            count += stack.getCount();
         }
      }

      return count;
   }

   public static String missingRequirement(Player player, boolean requireRockets) {
      if (player == null) {
         return MISSING_PLAYER_REQUIREMENT;
      }

      if (!hasItem(player, Items.GOLDEN_CARROT)) {
         return MISSING_CARROT_MESSAGE;
      }

      if (!hasItem(player, Items.ENDER_PEARL)) {
         return MISSING_PEARL_MESSAGE;
      }

      if (!hasUsableElytra(player)) {
         return MISSING_ELYTRA_MESSAGE;
      }

      if (requireRockets && countItem(player, Items.FIREWORK_ROCKET) < 20) {
         return MISSING_ROCKETS_MESSAGE;
      }

      String missingArmor = missingArmorRequirement(player);
      return missingArmor != null ? missingArmor : null;
   }

   static int enchantmentLevel(ItemStack stack, ResourceKey<Enchantment> enchantment) {
      if (stack.isEmpty()) {
         return 0;
      }

      ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
      if (enchantments == null) {
         return 0;
      }

      for (Entry<Holder<Enchantment>> entry : enchantments.entrySet()) {
         if (entry.getKey().is(enchantment)) {
            return entry.getIntValue();
         }
      }

      return 0;
   }

   private static boolean isCombatArmor(ItemStack stack) {
      if (stack.isEmpty()) {
         return false;
      }

      Item item = stack.getItem();
      return item == Items.DIAMOND_HELMET
         || item == Items.NETHERITE_HELMET
         || item == Items.DIAMOND_CHESTPLATE
         || item == Items.NETHERITE_CHESTPLATE
         || item == Items.DIAMOND_LEGGINGS
         || item == Items.NETHERITE_LEGGINGS
         || item == Items.DIAMOND_BOOTS
         || item == Items.NETHERITE_BOOTS;
   }

   private static boolean isWornStack(Player player, ItemStack stack) {
      for (EquipmentSlot slot : EquipmentSlot.values()) {
         if (slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR
            && player.getItemBySlot(slot) == stack) {
            return true;
         }
      }

      return false;
   }

   private static boolean isOffhandStack(Player player, ItemStack stack) {
      return player.getItemBySlot(EquipmentSlot.OFFHAND) == stack;
   }

   private EventLootInventoryRules() {
   }

   private static boolean isHotbarStack(Player player, ItemStack stack) {
      for (int slot = 0; slot < 9; slot++) {
         if (player.getInventory().getItem(slot) == stack) {
            return true;
         }
      }

      return false;
   }

   public static boolean hasCombatChestplate(Player player) {
      for (ItemStack stack : player.getInventory().items) {
         if (isCombatChestplate(stack)) {
            return true;
         }
      }

      return false;
   }

   public static boolean isTotem(ItemStack stack) {
      return !stack.isEmpty() && stack.getItem() == Items.TOTEM_OF_UNDYING;
   }

   public static boolean hasItem(Player player, Item item) {
      return countItem(player, item) > 0;
   }

   public static boolean isPlainTotem(ItemStack stack) {
      if (!isTotem(stack)) {
         return false;
      }

      ItemAttributeModifiers attributes = stack.get(DataComponents.ATTRIBUTE_MODIFIERS);
      return attributes == null || attributes.modifiers().isEmpty();
   }

   public static boolean hasRequiredArmor(Player player) {
      ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
      ItemStack leggings = player.getItemBySlot(EquipmentSlot.LEGS);
      ItemStack boots = player.getItemBySlot(EquipmentSlot.FEET);
      if (!isCombatArmor(helmet) || !isCombatArmor(leggings) || !isCombatArmor(boots)) {
         return false;
      } else {
         return !isCombatArmor(player.getItemBySlot(EquipmentSlot.CHEST)) && !hasCombatChestplate(player)
            ? false
            : enchantmentLevel(boots, Enchantments.FEATHER_FALLING) >= 4;
      }
   }
}
