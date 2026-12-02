package sg;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public final class LootItemCatalog {
   private static final List<sg.LootItemCatalog.Entry> builtInEntries = new ArrayList<>();
   private static final List<sg.LootItemCatalog.Entry> customEntries = new ArrayList<>();
   private static final Map<Item, sg.LootItemCatalog.Entry> entriesByItem = new LinkedHashMap<>();
   private static final Map<String, sg.LootItemCatalog.Entry> entriesById = new LinkedHashMap<>();
   private static final int NO_CUSTOM_COLOR = -1;
   private static final String AXE_PATH_SUFFIX = "_axe";
   private static final String DIAMOND_PATH_FRAGMENT = "diamond";
   private static final String NETHERITE_PATH_FRAGMENT = "netherite";
   private static final String EMERALD_ORE_PATH_FRAGMENT = "emerald_ore";
   private static final String STAR_NAME_MARKER = "★";
   private static final String LIGHTNING_NAME_MARKER = "⚡";
   private static final String BUKKIT_VALUES_TAG = "PublicBukkitValues";
   private static final String FTID_TAG = "minecraft:ftid";
   private static final String DONATION_ITEM_TAG = "minecraft:don-item";
   private static final String NETHERITE_PICKAXE_LABEL = "Незеритовая кирка";
   private static final String DIAMOND_PICKAXE_LABEL = "Алмазная кирка";
   private static final String DIAMOND_SWORD_LABEL = "Алмазный меч";
   private static final String DIAMOND_HELMET_LABEL = "Алмазный шлем";
   private static final String DIAMOND_CHESTPLATE_LABEL = "Алмазный нагрудник";
   private static final String DIAMOND_LEGGINGS_LABEL = "Алмазные поножи";
   private static final String DIAMOND_BOOTS_LABEL = "Алмазные ботинки";
   private static final String NETHERITE_SWORD_LABEL = "Незеритовый меч";
   private static final String NETHERITE_HELMET_LABEL = "Незеритовый шлем";
   private static final String NETHERITE_CHESTPLATE_LABEL = "Незеритовый нагрудник";
   private static final String NETHERITE_LEGGINGS_LABEL = "Незеритовые поножи";
   private static final String NETHERITE_BOOTS_LABEL = "Незеритовые ботинки";
   private static final String LIGHT_ARROW_ID = "arrow_light";
   private static final String LIGHT_ARROW_LABEL = "Световая стрела";
   private static final int LIGHT_ARROW_ICON_COLOR = 16777215;
   private static final String LIGHT_ARROW_NBT_ID = "arrow-light";
   private static final int LIGHT_ARROW_MATCH_COLOR = 16777215;
   private static final String LIGHT_ARROW_NAME_FRAGMENT = "стрел";
   private static final String LIGHT_ARROW_KIND_FRAGMENT = "светов";
   private static final String TORMENT_ARROW_ID = "arrow_torment";
   private static final String TORMENT_ARROW_LABEL = "Мучительная стрела";
   private static final String TORMENT_ARROW_NBT_ID = "arrow-agony";
   private static final String TORMENT_ARROW_NAME_FRAGMENT = "стрел";
   private static final String TORMENT_ARROW_KIND_FRAGMENT = "мучительн";
   private static final String BLOOD_ARROW_ID = "arrow_blood";
   private static final String BLOOD_ARROW_LABEL = "Кровавая стрела";
   private static final int BLOOD_ARROW_ICON_COLOR = 16711680;
   private static final String BLOOD_ARROW_NBT_ID = "arrow-blood";
   private static final int BLOOD_ARROW_MATCH_COLOR = 16711680;
   private static final String BLOOD_ARROW_NAME_FRAGMENT = "стрел";
   private static final String BLOOD_ARROW_KIND_FRAGMENT = "кровав";
   private static final String THERAPY_ARROW_ID = "arrow_therapy";
   private static final String THERAPY_ARROW_LABEL = "Стрела терапии";
   private static final int THERAPY_ARROW_ICON_COLOR = 65280;
   private static final String THERAPY_ARROW_NBT_ID = "arrow-rejuvenation";
   private static final int THERAPY_ARROW_MATCH_COLOR = 65280;
   private static final String THERAPY_ARROW_NAME_FRAGMENT = "стрел";
   private static final String THERAPY_ARROW_KIND_FRAGMENT = "терапи";
   private static final String ICE_ARROW_ID = "arrow_ice";
   private static final String ICE_ARROW_LABEL = "Стрела обледенения";
   private static final int ICE_ARROW_ICON_COLOR = 65535;
   private static final String ICE_ARROW_NBT_ID = "arrow-frost";
   private static final int ICE_ARROW_MATCH_COLOR = 65535;
   private static final String ICE_ARROW_NAME_FRAGMENT = "стрел";
   private static final String ICE_ARROW_KIND_FRAGMENT = "обледенен";
   private static final String ZEUS_ARROW_ID = "arrow_zeus";
   private static final String ZEUS_ARROW_LABEL = "Стрела Зевса";
   private static final int ZEUS_ARROW_ICON_COLOR = 16776960;
   private static final String ZEUS_ARROW_NBT_ID = "arrow-zeus";
   private static final int ZEUS_ARROW_MATCH_COLOR = 16776960;
   private static final String ZEUS_ARROW_NAME_FRAGMENT = "стрел";
   private static final String ZEUS_ARROW_KIND_FRAGMENT = "зевс";
   private static final String CURSED_SKIN_ID = "skin_cursed";
   private static final String CURSED_SKIN_LABEL = "Проклятый скин";
   private static final String CURSED_SKIN_NAME_FRAGMENT = "скин";
   private static final String CURSED_SKIN_KIND_FRAGMENT = "проклят";
   private static final String TORMENT_SKIN_ID = "skin_torment";
   private static final String TORMENT_SKIN_LABEL = "Мучительный скин";
   private static final String TORMENT_SKIN_NAME_FRAGMENT = "скин";
   private static final String TORMENT_SKIN_KIND_FRAGMENT = "мучительн";
   private static final String DRAGON_SKIN_ID = "skin_dragon";
   private static final String DRAGON_SKIN_LABEL = "Драконий скин";
   private static final String DRAGON_SKIN_NAME_FRAGMENT = "скин";
   private static final String DRAGON_SKIN_KIND_FRAGMENT = "дракон";
   private static final String INEVITABLE_SKIN_ID = "skin_inevitable";
   private static final String INEVITABLE_SKIN_LABEL = "Неизбежный скин";
   private static final String INEVITABLE_SKIN_NAME_FRAGMENT = "скин";
   private static final String INEVITABLE_SKIN_KIND_FRAGMENT = "неизбежн";
   private static final String SINGULAR_SKIN_ID = "skin_singular";
   private static final String SINGULAR_SKIN_LABEL = "Сингулярный скин";
   private static final String SINGULAR_SKIN_NAME_FRAGMENT = "скин";
   private static final String SINGULAR_SKIN_KIND_FRAGMENT = "сингуляр";
   private static final String ICE_SKIN_ID = "skin_ice";
   private static final String ICE_SKIN_LABEL = "Ледяной скин";
   private static final String ICE_SKIN_NAME_FRAGMENT = "скин";
   private static final String ICE_SKIN_KIND_FRAGMENT = "ледян";
   private static final String FLAME_SKIN_ID = "skin_flame";
   private static final String FLAME_SKIN_LABEL = "Пламенный скин";
   private static final String FLAME_SKIN_NAME_FRAGMENT = "скин";
   private static final String FLAME_SKIN_KIND_FRAGMENT = "пламен";
   private static final String SLY_SKIN_ID = "skin_sly";
   private static final String SLY_SKIN_LABEL = "Коварный скин";
   private static final String SLY_SKIN_NAME_FRAGMENT = "скин";
   private static final String SLY_SKIN_KIND_FRAGMENT = "коварн";
   private static final String CLAP_POTION_ID = "potion_clap";
   private static final String CLAP_POTION_LABEL = "Хлопушка";
   private static final int CLAP_POTION_ICON_COLOR = 16738740;
   private static final int CLAP_POTION_MATCH_COLOR = 16738740;
   private static final String CLAP_POTION_NAME_FRAGMENT = "хлопушк";
   private static final String RADIATION_POTION_ID = "potion_rad";
   private static final String RADIATION_POTION_LABEL = "Зелье радиации";
   private static final int RADIATION_POTION_ICON_COLOR = 3329330;
   private static final int RADIATION_POTION_MATCH_COLOR = 3329330;
   private static final String RADIATION_POTION_NAME_FRAGMENT = "радиац";
   private static final String DIAMOND_LABEL = "Алмазы";
   private static final String DIAMOND_BLOCK_LABEL = "Алмазный блок";
   private static final String ENDER_PEARL_LABEL = "Эндер-жемчуг";
   private static final String EXPERIENCE_BOTTLE_LABEL = "Пузырёк опыта";
   private static final String COPPER_INGOT_LABEL = "Медный слиток";
   private static final String ANVIL_LABEL = "Наковальня";
   private static final String DRIED_KELP_LABEL = "Пласт";
   private static final String COOKIE_LABEL = "Печенька";
   private static final String FERMENTED_SPIDER_EYE_LABEL = "Маринованный паучий глаз";
   private static final String FIRE_CHARGE_LABEL = "Огненный смерч";
   private static final String BREEZE_ROD_LABEL = "Вихревой стержень";
   private static final String SHULKER_SPAWN_EGG_LABEL = "Яйцо призыва шалкера";
   private static final String SHULKER_SHELL_LABEL = "Панцирь шалкера";
   private static final String CONDUIT_LABEL = "Морской источник";
   private static final String LEATHER_LABEL = "Кожа";
   private static final String DIAMOND_AXE_LABEL = "Алмазный топор";
   private static final String NETHERITE_AXE_LABEL = "Незеритовый топор";
   private static final String DIAMOND_SHOVEL_LABEL = "Алмазная лопата";
   private static final String NETHERITE_SHOVEL_LABEL = "Незеритовая лопата";
   private static final String DIAMOND_HOE_LABEL = "Алмазная мотыга";
   private static final String DIAMOND_HORSE_ARMOR_LABEL = "Алмазная конская броня";
   private static final String NAME_TAG_LABEL = "Бирка";
   private static final String ARROW_LABEL = "Стрелы";
   private static final String SPECTRAL_ARROW_LABEL = "Спектральные стрелы";
   private static final String TIPPED_ARROW_LABEL = "Зельевые стрелы";
   private static final String BOW_LABEL = "Лук";
   private static final String CROSSBOW_LABEL = "Арбалет";
   private static final String IRON_INGOT_LABEL = "Железный слиток";
   private static final String GOLD_INGOT_LABEL = "Золотой слиток";
   private static final String COAL_LABEL = "Уголь";
   private static final String REDSTONE_LABEL = "Редстоун";
   private static final String LAPIS_LAZULI_LABEL = "Лазурит";
   private static final String IRON_HELMET_LABEL = "Железный шлем";
   private static final String IRON_CHESTPLATE_LABEL = "Железный нагрудник";
   private static final String GOLDEN_HELMET_LABEL = "Золотой шлем";
   private static final String LEATHER_BOOTS_LABEL = "Кожаные ботинки";
   private static final String BREAD_LABEL = "Хлеб";
   private static final String STEAK_LABEL = "Стейк";
   private static final String OBSIDIAN_LABEL = "Обсидиан";
   private static final String BOOK_LABEL = "Книга";

   private static Predicate<ItemStack> nameContainsAll(String... fragments) {
      return stack -> {
         String normalizedName = normalizedItemName(stack);

         for (String fragment : fragments) {
            if (!normalizedName.contains(fragment)) {
               return false;
            }
         }

         return true;
      };
   }

   private static sg.LootItemCatalog.Entry createVanillaEntry(Item item, String label, boolean defaultEnabled) {
      String id = BuiltInRegistries.ITEM.getKey(item).getPath();
      sg.LootItemCatalog.Entry entry = new sg.LootItemCatalog.Entry(
         id, new ItemStack(item), label, defaultEnabled, null
      );
      entriesById.put(id, entry);
      entriesByItem.put(item, entry);
      return entry;
   }

   private static boolean isDefaultLoot(ItemStack stack) {
      Item item = stack.getItem();
      if (hasPriorityMarker(stack)) {
         return true;
      } else if (hasProtectionThree(stack)) {
         return false;
      } else if (item == Items.DIAMOND) {
         return stack.getCount() >= 34;
      } else if (item == Items.POTION
         || item == Items.SPLASH_POTION
         || item == Items.LINGERING_POTION) {
         return true;
      } else if (item == Items.GOLDEN_CARROT) {
         return true;
      } else if (item == Items.ENCHANTED_GOLDEN_APPLE) {
         return true;
      } else if (item == Items.GOLDEN_APPLE) {
         return true;
      } else if (item == Items.NETHER_STAR) {
         return true;
      } else if (item == Items.BEACON) {
         return true;
      } else if (item == Items.ELYTRA) {
         return true;
      } else if (item == Items.TOTEM_OF_UNDYING) {
         return true;
      } else if (item == Items.EXPERIENCE_BOTTLE) {
         return true;
      } else if (item == Items.DRAGON_HEAD
         || item == Items.WITHER_SKELETON_SKULL
         || item == Items.SHULKER_SPAWN_EGG
         || item == Items.VILLAGER_SPAWN_EGG
         || item == Items.ZOMBIE_VILLAGER_SPAWN_EGG) {
         return true;
      } else if (item == Items.ENCHANTED_BOOK) {
         return hasMending(stack);
      } else {
         String itemPath = BuiltInRegistries.ITEM.getKey(item).getPath();
         if (itemPath.endsWith(AXE_PATH_SUFFIX)) {
            return false;
         } else {
            return itemPath.contains(DIAMOND_PATH_FRAGMENT) || itemPath.contains(NETHERITE_PATH_FRAGMENT) ? true : itemPath.contains(EMERALD_ORE_PATH_FRAGMENT);
         }
      }
   }

   @SafeVarargs
   private static Predicate<ItemStack> matchesAny(Predicate<ItemStack>... predicates) {
      return stack -> {
         for (Predicate<ItemStack> predicate : predicates) {
            if (predicate.test(stack)) {
               return true;
            }
         }

         return false;
      };
   }

   public static Boolean isSelectedForLoot(ItemStack stack, Predicate<String> selection) {
      for (sg.LootItemCatalog.Entry customEntry : customEntries) {
         if (customEntry.match().test(stack)) {
            return selection.test(customEntry.id());
         }
      }

      sg.LootItemCatalog.Entry vanillaEntry = entriesByItem.get(stack.getItem());
      return vanillaEntry != null ? selection.test(vanillaEntry.id()) : isDefaultLoot(stack);
   }

   private static Predicate<ItemStack> hasPotionColor(int color) {
      return stack -> {
         PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
         return contents != null
            && contents.customColor().isPresent()
            && contents.customColor().get() == color;
      };
   }

   public static List<sg.LootItemCatalog.Entry> entries() {
      List<sg.LootItemCatalog.Entry> volcanoEntries = sg.VolcanoLootCatalog.autoBuyEntries();
      if (volcanoEntries.isEmpty()) {
         return builtInEntries;
      }

      List<sg.LootItemCatalog.Entry> mergedEntries = new ArrayList<>(builtInEntries);
      mergedEntries.addAll(volcanoEntries);
      return mergedEntries;
   }

   private LootItemCatalog() {
   }

   private static void registerGlintEntry(
      String id,
      Item item,
      String label,
      boolean defaultEnabled,
      Predicate<ItemStack> matcher
   ) {
      registerCustomEntry(id, item, label, defaultEnabled, -1, true, matcher);
   }

   private static Predicate<ItemStack> matchesItem(Item item, Predicate<ItemStack> predicate) {
      return stack -> stack.getItem() == item && predicate.test(stack);
   }

   private static void registerCustomEntry(
      String id,
      Item item,
      String label,
      boolean defaultEnabled,
      int color,
      boolean glint,
      Predicate<ItemStack> matcher
   ) {
      ItemStack icon = new ItemStack(item);
      if (color != -1) {
         icon.set(
            DataComponents.POTION_CONTENTS, new PotionContents(Optional.empty(), Optional.of(color), List.of(), Optional.empty())
         );
      }

      if (glint) {
         icon.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
      }

      sg.LootItemCatalog.Entry entry = new sg.LootItemCatalog.Entry(
         id, icon, label, defaultEnabled, matcher
      );
      entriesById.put(id, entry);
      customEntries.add(entry);
      builtInEntries.add(entry);
   }

   private static boolean hasMending(ItemStack stack) {
      if (stack.getItem() != Items.ENCHANTED_BOOK) {
         return false;
      }

      ItemEnchantments enchantments = stack.get(DataComponents.STORED_ENCHANTMENTS);
      if (enchantments == null) {
         return false;
      }

      for (Object2IntMap.Entry<Holder<Enchantment>> enchantment : enchantments.entrySet()) {
         if (enchantment.getKey().is(Enchantments.MENDING)) {
            return true;
         }
      }

      return false;
   }

   private static void registerDisabledItem(Item item, String label) {
      createVanillaEntry(item, label, false);
   }

   private static String normalizedItemName(ItemStack stack) {
      String name = stack.getHoverName().getString().toLowerCase(Locale.ROOT);
      StringBuilder normalized = new StringBuilder(name.length());

      for (int index = 0; index < name.length(); index++) {
         char character = name.charAt(index);
         if (character == 167) {
            index++;
         } else if (Character.isLetterOrDigit(character)) {
            normalized.append(character);
         }
      }

      return normalized.toString();
   }

   private static void registerVanillaItem(Item item, String label, boolean defaultEnabled) {
      builtInEntries.add(createVanillaEntry(item, label, defaultEnabled));
   }

   private static void registerCustomEntry(
      String id,
      Item item,
      String label,
      boolean defaultEnabled,
      Predicate<ItemStack> matcher
   ) {
      registerCustomEntry(id, item, label, defaultEnabled, -1, false, matcher);
   }

   private static boolean hasPriorityMarker(ItemStack stack) {
      String name = stack.getHoverName().getString();
      return name.contains(STAR_NAME_MARKER) || name.contains(LIGHTNING_NAME_MARKER);
   }

   private static boolean hasProtectionThree(ItemStack stack) {
      if (!(stack.getItem() instanceof ArmorItem)) {
         return false;
      }

      ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
      if (enchantments == null) {
         return false;
      }

      for (Object2IntMap.Entry<Holder<Enchantment>> enchantment : enchantments.entrySet()) {
         if (enchantment.getKey().is(Enchantments.PROTECTION) && enchantment.getIntValue() == 3) {
            return true;
         }
      }

      return false;
   }

   public static int builtInEntryCount() {
      return builtInEntries.size();
   }

   public static boolean isDefaultEnabled(String id) {
      sg.LootItemCatalog.Entry entry = entriesById.get(id);
      return entry != null && entry.on();
   }

   private static void registerCustomEntry(
      String id,
      Item item,
      String label,
      boolean defaultEnabled,
      int color,
      Predicate<ItemStack> matcher
   ) {
      registerCustomEntry(id, item, label, defaultEnabled, color, false, matcher);
   }

   static {
      registerVanillaItem(Items.NETHERITE_PICKAXE, NETHERITE_PICKAXE_LABEL, true);
      registerVanillaItem(Items.DIAMOND_PICKAXE, DIAMOND_PICKAXE_LABEL, true);
      registerVanillaItem(Items.DIAMOND_SWORD, DIAMOND_SWORD_LABEL, true);
      registerVanillaItem(Items.DIAMOND_HELMET, DIAMOND_HELMET_LABEL, true);
      registerVanillaItem(Items.DIAMOND_CHESTPLATE, DIAMOND_CHESTPLATE_LABEL, true);
      registerVanillaItem(Items.DIAMOND_LEGGINGS, DIAMOND_LEGGINGS_LABEL, true);
      registerVanillaItem(Items.DIAMOND_BOOTS, DIAMOND_BOOTS_LABEL, true);
      registerVanillaItem(Items.NETHERITE_SWORD, NETHERITE_SWORD_LABEL, true);
      registerVanillaItem(Items.NETHERITE_HELMET, NETHERITE_HELMET_LABEL, true);
      registerVanillaItem(Items.NETHERITE_CHESTPLATE, NETHERITE_CHESTPLATE_LABEL, true);
      registerVanillaItem(Items.NETHERITE_LEGGINGS, NETHERITE_LEGGINGS_LABEL, true);
      registerVanillaItem(Items.NETHERITE_BOOTS, NETHERITE_BOOTS_LABEL, true);
      registerCustomEntry(LIGHT_ARROW_ID, Items.TIPPED_ARROW, LIGHT_ARROW_LABEL, true, LIGHT_ARROW_ICON_COLOR, matchesItem(Items.TIPPED_ARROW, matchesAny(hasServerItemId(LIGHT_ARROW_NBT_ID), hasPotionColor(LIGHT_ARROW_MATCH_COLOR), nameContainsAll(LIGHT_ARROW_NAME_FRAGMENT, LIGHT_ARROW_KIND_FRAGMENT))));
      registerCustomEntry(TORMENT_ARROW_ID, Items.TIPPED_ARROW, TORMENT_ARROW_LABEL, true, 0, matchesItem(Items.TIPPED_ARROW, matchesAny(hasServerItemId(TORMENT_ARROW_NBT_ID), hasPotionColor(0), nameContainsAll(TORMENT_ARROW_NAME_FRAGMENT, TORMENT_ARROW_KIND_FRAGMENT))));
      registerCustomEntry(BLOOD_ARROW_ID, Items.TIPPED_ARROW, BLOOD_ARROW_LABEL, true, BLOOD_ARROW_ICON_COLOR, matchesItem(Items.TIPPED_ARROW, matchesAny(hasServerItemId(BLOOD_ARROW_NBT_ID), hasPotionColor(BLOOD_ARROW_MATCH_COLOR), nameContainsAll(BLOOD_ARROW_NAME_FRAGMENT, BLOOD_ARROW_KIND_FRAGMENT))));
      registerCustomEntry(THERAPY_ARROW_ID, Items.TIPPED_ARROW, THERAPY_ARROW_LABEL, true, THERAPY_ARROW_ICON_COLOR, matchesItem(Items.TIPPED_ARROW, matchesAny(hasServerItemId(THERAPY_ARROW_NBT_ID), hasPotionColor(THERAPY_ARROW_MATCH_COLOR), nameContainsAll(THERAPY_ARROW_NAME_FRAGMENT, THERAPY_ARROW_KIND_FRAGMENT))));
      registerCustomEntry(ICE_ARROW_ID, Items.TIPPED_ARROW, ICE_ARROW_LABEL, true, ICE_ARROW_ICON_COLOR, matchesItem(Items.TIPPED_ARROW, matchesAny(hasServerItemId(ICE_ARROW_NBT_ID), hasPotionColor(ICE_ARROW_MATCH_COLOR), nameContainsAll(ICE_ARROW_NAME_FRAGMENT, ICE_ARROW_KIND_FRAGMENT))));
      registerCustomEntry(ZEUS_ARROW_ID, Items.TIPPED_ARROW, ZEUS_ARROW_LABEL, true, ZEUS_ARROW_ICON_COLOR, matchesItem(Items.TIPPED_ARROW, matchesAny(hasServerItemId(ZEUS_ARROW_NBT_ID), hasPotionColor(ZEUS_ARROW_MATCH_COLOR), nameContainsAll(ZEUS_ARROW_NAME_FRAGMENT, ZEUS_ARROW_KIND_FRAGMENT))));
      registerGlintEntry(CURSED_SKIN_ID, Items.PAPER, CURSED_SKIN_LABEL, true, matchesItem(Items.PAPER, nameContainsAll(CURSED_SKIN_NAME_FRAGMENT, CURSED_SKIN_KIND_FRAGMENT)));
      registerGlintEntry(TORMENT_SKIN_ID, Items.PAPER, TORMENT_SKIN_LABEL, true, matchesItem(Items.PAPER, nameContainsAll(TORMENT_SKIN_NAME_FRAGMENT, TORMENT_SKIN_KIND_FRAGMENT)));
      registerGlintEntry(DRAGON_SKIN_ID, Items.PAPER, DRAGON_SKIN_LABEL, true, matchesItem(Items.PAPER, nameContainsAll(DRAGON_SKIN_NAME_FRAGMENT, DRAGON_SKIN_KIND_FRAGMENT)));
      registerGlintEntry(INEVITABLE_SKIN_ID, Items.PAPER, INEVITABLE_SKIN_LABEL, true, matchesItem(Items.PAPER, nameContainsAll(INEVITABLE_SKIN_NAME_FRAGMENT, INEVITABLE_SKIN_KIND_FRAGMENT)));
      registerGlintEntry(SINGULAR_SKIN_ID, Items.PAPER, SINGULAR_SKIN_LABEL, true, matchesItem(Items.PAPER, nameContainsAll(SINGULAR_SKIN_NAME_FRAGMENT, SINGULAR_SKIN_KIND_FRAGMENT)));
      registerGlintEntry(ICE_SKIN_ID, Items.PAPER, ICE_SKIN_LABEL, true, matchesItem(Items.PAPER, nameContainsAll(ICE_SKIN_NAME_FRAGMENT, ICE_SKIN_KIND_FRAGMENT)));
      registerGlintEntry(FLAME_SKIN_ID, Items.PAPER, FLAME_SKIN_LABEL, true, matchesItem(Items.PAPER, nameContainsAll(FLAME_SKIN_NAME_FRAGMENT, FLAME_SKIN_KIND_FRAGMENT)));
      registerGlintEntry(SLY_SKIN_ID, Items.PAPER, SLY_SKIN_LABEL, true, matchesItem(Items.PAPER, nameContainsAll(SLY_SKIN_NAME_FRAGMENT, SLY_SKIN_KIND_FRAGMENT)));
      registerCustomEntry(CLAP_POTION_ID, Items.SPLASH_POTION, CLAP_POTION_LABEL, true, CLAP_POTION_ICON_COLOR, matchesItem(Items.SPLASH_POTION, matchesAny(hasPotionColor(CLAP_POTION_MATCH_COLOR), nameContainsAll(new String[]{CLAP_POTION_NAME_FRAGMENT}))));
      registerCustomEntry(RADIATION_POTION_ID, Items.SPLASH_POTION, RADIATION_POTION_LABEL, true, RADIATION_POTION_ICON_COLOR, matchesItem(Items.SPLASH_POTION, matchesAny(hasPotionColor(RADIATION_POTION_MATCH_COLOR), nameContainsAll(new String[]{RADIATION_POTION_NAME_FRAGMENT}))));
      registerVanillaItem(Items.DIAMOND, DIAMOND_LABEL, true);
      registerVanillaItem(Items.DIAMOND_BLOCK, DIAMOND_BLOCK_LABEL, true);
      registerVanillaItem(Items.ENDER_PEARL, ENDER_PEARL_LABEL, true);
      registerVanillaItem(Items.EXPERIENCE_BOTTLE, EXPERIENCE_BOTTLE_LABEL, true);
      registerVanillaItem(Items.COPPER_INGOT, COPPER_INGOT_LABEL, true);
      registerVanillaItem(Items.ANVIL, ANVIL_LABEL, true);
      registerVanillaItem(Items.DRIED_KELP, DRIED_KELP_LABEL, true);
      registerVanillaItem(Items.COOKIE, COOKIE_LABEL, true);
      registerVanillaItem(Items.FERMENTED_SPIDER_EYE, FERMENTED_SPIDER_EYE_LABEL, true);
      registerVanillaItem(Items.FIRE_CHARGE, FIRE_CHARGE_LABEL, true);
      registerVanillaItem(Items.BREEZE_ROD, BREEZE_ROD_LABEL, true);
      registerVanillaItem(Items.SHULKER_SPAWN_EGG, SHULKER_SPAWN_EGG_LABEL, true);
      registerVanillaItem(Items.SHULKER_SHELL, SHULKER_SHELL_LABEL, true);
      registerVanillaItem(Items.CONDUIT, CONDUIT_LABEL, true);
      registerVanillaItem(Items.LEATHER, LEATHER_LABEL, true);
      registerDisabledItem(Items.DIAMOND_AXE, DIAMOND_AXE_LABEL);
      registerDisabledItem(Items.NETHERITE_AXE, NETHERITE_AXE_LABEL);
      registerDisabledItem(Items.DIAMOND_SHOVEL, DIAMOND_SHOVEL_LABEL);
      registerDisabledItem(Items.NETHERITE_SHOVEL, NETHERITE_SHOVEL_LABEL);
      registerDisabledItem(Items.DIAMOND_HOE, DIAMOND_HOE_LABEL);
      registerDisabledItem(Items.DIAMOND_HORSE_ARMOR, DIAMOND_HORSE_ARMOR_LABEL);
      registerDisabledItem(Items.NAME_TAG, NAME_TAG_LABEL);
      registerDisabledItem(Items.ARROW, ARROW_LABEL);
      registerDisabledItem(Items.SPECTRAL_ARROW, SPECTRAL_ARROW_LABEL);
      registerDisabledItem(Items.TIPPED_ARROW, TIPPED_ARROW_LABEL);
      registerDisabledItem(Items.BOW, BOW_LABEL);
      registerDisabledItem(Items.CROSSBOW, CROSSBOW_LABEL);
      registerDisabledItem(Items.IRON_INGOT, IRON_INGOT_LABEL);
      registerDisabledItem(Items.GOLD_INGOT, GOLD_INGOT_LABEL);
      registerDisabledItem(Items.COAL, COAL_LABEL);
      registerDisabledItem(Items.REDSTONE, REDSTONE_LABEL);
      registerDisabledItem(Items.LAPIS_LAZULI, LAPIS_LAZULI_LABEL);
      registerDisabledItem(Items.IRON_HELMET, IRON_HELMET_LABEL);
      registerDisabledItem(Items.IRON_CHESTPLATE, IRON_CHESTPLATE_LABEL);
      registerDisabledItem(Items.GOLDEN_HELMET, GOLDEN_HELMET_LABEL);
      registerDisabledItem(Items.LEATHER_BOOTS, LEATHER_BOOTS_LABEL);
      registerDisabledItem(Items.BREAD, BREAD_LABEL);
      registerDisabledItem(Items.COOKED_BEEF, STEAK_LABEL);
      registerDisabledItem(Items.OBSIDIAN, OBSIDIAN_LABEL);
      registerDisabledItem(Items.BOOK, BOOK_LABEL);
   }

   private static Predicate<ItemStack> hasServerItemId(String serverItemId) {
      return stack -> {
         CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
         if (customData == null) {
            return false;
         }

         CompoundTag bukkitValues = customData.getUnsafe().getCompound(BUKKIT_VALUES_TAG);
         return serverItemId.equals(bukkitValues.getString(FTID_TAG))
            || serverItemId.equals(bukkitValues.getString(DONATION_ITEM_TAG));
      };
   }

   public record Entry(String id, ItemStack icon, String name, boolean on, Predicate<ItemStack> match) {
   }
}
