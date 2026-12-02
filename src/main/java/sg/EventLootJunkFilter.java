package sg;

import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public final class EventLootJunkFilter {
   private static final Set<Item> JUNK_ITEMS = Set.of(
      Items.BONE,
      Items.GLASS_BOTTLE,
      Items.LANTERN,
      Items.HONEY_BOTTLE,
      Items.COBWEB,
      Items.RAIL,
      Items.CHAIN,
      Items.COMPARATOR,
      Items.DRAGON_BREATH,
      Items.DAYLIGHT_DETECTOR,
      Items.HOPPER,
      Items.PISTON,
      Items.REDSTONE_BLOCK,
      Items.REDSTONE_LAMP,
      Items.GLOWSTONE,
      Items.WHEAT,
      Items.SKELETON_SKULL,
      Items.PUFFERFISH,
      Items.STRING,
      Items.WHITE_BANNER,
      Items.GHAST_TEAR,
      Items.GOLD_INGOT,
      Items.LEATHER,
      Items.NAUTILUS_SHELL,
      Items.BOW,
      Items.END_CRYSTAL,
      Items.CONDUIT,
      Items.ZOMBIE_HEAD,
      Items.ENCHANTING_TABLE,
      Items.DIAMOND_SHOVEL,
      Items.FEATHER,
      Items.LEAD,
      Items.TRIDENT,
      Items.WITHER_ROSE,
      Items.NAME_TAG,
      Items.IRON_INGOT,
      Items.SLIME_BALL,
      Items.FERMENTED_SPIDER_EYE,
      Items.ENDER_CHEST,
      Items.BOOKSHELF,
      Items.HEART_OF_THE_SEA,
      Items.LEATHER_HORSE_ARMOR,
      Items.IRON_HORSE_ARMOR,
      Items.GOLDEN_HORSE_ARMOR,
      Items.DIAMOND_HORSE_ARMOR,
      Items.COOKED_COD,
      Items.INK_SAC,
      Items.GLOW_BERRIES,
      Items.CLAY_BALL,
      Items.EGG,
      Items.COOKIE,
      Items.AMETHYST_SHARD,
      Items.REPEATER,
      Items.NETHER_WART,
      Items.GUNPOWDER,
      Items.BLAZE_ROD,
      Items.COPPER_INGOT,
      Items.PUMPKIN_PIE,
      Items.BREEZE_ROD,
      Items.ANVIL,
      Items.DIAMOND_AXE,
      Items.NETHERITE_AXE,
      Items.NETHERITE_SHOVEL
   );
   private static final Set<Item> ARROWS = Set.of(Items.ARROW, Items.SPECTRAL_ARROW, Items.TIPPED_ARROW);
   private static final Set<Item> DIAMOND_ARMOR = Set.of(Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS);
   private static final Set<Item> VALUABLE_SPAWN_EGGS = Set.of(Items.VILLAGER_SPAWN_EGG, Items.GUARDIAN_SPAWN_EGG, Items.SHULKER_SPAWN_EGG, Items.ZOMBIE_VILLAGER_SPAWN_EGG);
   private static final String ICE_ARROW_NAME = "обледенения";
   private static final String FIRECRACKER_NAME = "Хлопушка";
   private static final String SPECIAL_ITEM_MARKER = "⚡";

   public static boolean isJunk(ItemStack stack) {
      if (stack.isEmpty()) {
         return false;
      }

      Item item = stack.getItem();
      String displayName = stack.getDisplayName().getString();
      if (ARROWS.contains(item)) {
         return !displayName.contains(ICE_ARROW_NAME);
      }

      if (item == Items.SPLASH_POTION && displayName.contains(FIRECRACKER_NAME)) {
         return true;
      }

      if (displayName.contains(SPECIAL_ITEM_MARKER)) {
         return false;
      }

      if (DIAMOND_ARMOR.contains(item)) {
         return sg.EventLootInventoryRules.enchantmentLevel(stack, Enchantments.PROTECTION) < 4;
      }

      if (JUNK_ITEMS.contains(item)) {
         return true;
      }

      if (item instanceof SpawnEggItem) {
         return !VALUABLE_SPAWN_EGGS.contains(item);
      }

      if (item instanceof SmithingTemplateItem) {
         return item != Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE;
      }

      if (stack.has(DataComponents.JUKEBOX_PLAYABLE)) {
         return true;
      }

      if (item == Items.ENCHANTED_BOOK) {
         ItemEnchantments enchantments = stack.get(DataComponents.STORED_ENCHANTMENTS);
         if (enchantments != null && !enchantments.isEmpty()) {
            for (Entry<Holder<Enchantment>> enchantment : enchantments.entrySet()) {
               if (!enchantment.getKey().is(Enchantments.MENDING)) {
                  return true;
               }
            }

            return false;
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   private EventLootJunkFilter() {
   }
}
