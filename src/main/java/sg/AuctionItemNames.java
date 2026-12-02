package sg;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public class AuctionItemNames {
   public static final Map<String, Boolean> UNIT_PRICED_ITEMS = new HashMap<>();
   private static final Map<String, String> ALIASES = new HashMap<>();
   public static final String VILLAGER_SPAWN_EGG_LABEL = "Яйцо призыва крестьянина";
   public static final String ZOMBIE_VILLAGER_SPAWN_EGG_LABEL = "Яйцо призыва зомби-крестьянина";
   private static final int оЛ = 5;
   private static final String DETECTED_ZOMBIE_VILLAGER_LABEL = "Яйцо призыва зомби-крестьянина";
   private static final String DETECTED_VILLAGER_LABEL = "Яйцо призыва крестьянина";
   private static final String ONLY_VILLAGER_LABEL = "Яйцо призыва крестьянина";
   private static final String ONLY_ZOMBIE_VILLAGER_LABEL = "Яйцо призыва зомби-крестьянина";
   private static final String TITLE_SUFFIX_MARKER = "[";
   private static final String TITLE_NAME_SEPARATOR = ":";
   private static final String STACK_SUFFIX_REGEX = "\\s*x\\d+$";
   private static final String WHITESPACE_REGEX = "\\s+";
   private static final String NORMALIZED_SPACE = " ";
   private static final String ITEM_ARES_SPHERE = "Сфера Ареса";
   private static final String ITEM_ATHENA_SPHERE = "Сфера Афины";
   private static final String ITEM_BEAST_SPHERE = "Сфера Бестии";
   private static final String ITEM_ERIS_SPHERE = "Сфера Эрида";
   private static final String ITEM_HYDRA_SPHERE = "Сфера Гидры";
   private static final String ITEM_ICARUS_SPHERE = "Сфера Икара";
   private static final String ITEM_SATYR_SPHERE = "Сфера Сатира";
   private static final String ITEM_TITAN_SPHERE = "Сфера Титана";
   private static final String ITEM_CHAOS_SPHERE = "Сфера Хаоса";
   private static final String ITEM_PUNISHER_TALISMAN = "Талисман Карателя";
   private static final String ITEM_CRUSHER_TALISMAN = "Талисман Крушителя";
   private static final String ITEM_WHIRLWIND_TALISMAN = "Талисман Вихря";
   private static final String ITEM_TYRANT_TALISMAN = "Талисман Тирана";
   private static final String ITEM_DISCORD_TALISMAN = "Талисман Раздора";
   private static final String ITEM_DEMON_TALISMAN = "Талисман Демона";
   private static final String ITEM_RAGE_TALISMAN = "Талисман Ярости";
   private static final String ITEM_DARKNESS_TALISMAN = "Талисман Мрака";
   private static final String ITEM_CRUSHER_BOOTS = "Ботинки Крушителя";
   private static final String ITEM_CRUSHER_PANTS = "Штаны Крушителя";
   private static final String ITEM_CRUSHER_CHESTPLATE = "Нагрудник Крушителя";
   private static final String ITEM_CRUSHER_HELMET = "Шлем Крушителя";
   private static final String ITEM_CRUSHER_MACE = "Булава Крушителя";
   private static final String ITEM_CRUSHER_SWORD = "Меч Крушителя";
   private static final String ITEM_CRUSHER_TRIDENT = "Трезубец Крушителя";
   private static final String ITEM_CRUSHER_CROSSBOW = "Арбалет Крушителя";
   private static final String ITEM_CRUSHER_PICKAXE = "Кирка Крушителя";
   private static final String ITEM_ASSASSIN_POTION = "Зелье Ассасина";
   private static final String ITEM_RAGE_POTION = "Зелье гнева";
   private static final String ITEM_PALADIN_POTION = "Зелье Палладина";
   private static final String ITEM_SLEEPING_POTION = "Снотворное";
   private static final String ITEM_HOLY_WATER = "Святая вода";
   private static final String ITEM_COMMON_MYSTERY = "Обычный мист";
   private static final String ITEM_RICH_MYSTERY = "Богатый мист";
   private static final String ITEM_LEGENDARY_MYSTERY = "Легендарный мист";
   private static final String ITEM_INEVITABLE_SKIN = "Неизбежный скин";
   private static final String ITEM_DRAGON_SKIN = "Драконий скин";
   private static final String ITEM_RESOURCE_LOCKPICK = "Отмычка к ресурсам";
   private static final String ITEM_SPHERE_LOCKPICK = "Отмычка к сферам";
   private static final String ITEM_PRIVILEGE_CASE_KEY = "Ключ от кейса с Привилег";
   private static final String ITEM_TOKEN_CASE_KEY = "Ключ от кейса с Токенами";
   private static final String ITEM_SINISTER_KEY = "Зловещий ключ";
   private static final String ITEM_DAMAGER_BLOCK = "Блок Дамагер";
   private static final String ITEM_CHUNKER_BLOCK = "Блок Чанкер";
   private static final String ITEM_GOD_TOUCH = "Божье касание";
   private static final String ITEM_POWERFUL_HIT = "Мощный удар";
   private static final String ITEM_DRAGON_HEAD = "Голова дракона";
   private static final String ITEM_PIGLIN_HEAD = "Голова пиглина";
   private static final String ITEM_MONSTER_SPAWNER = "Рассадник монстров";
   private static final String ITEM_WITHER_SKELETON_SKULL = "Череп визер-скелета";
   private static final String ITEM_BEACON = "Маяк";
   private static final String ITEM_TIER_WHITE = "Таер вайт";
   private static final String ITEM_TIER_BLACK = "Таер блэк";
   private static final String ITEM_ENCHANTED_GOLDEN_APPLE = "Зачарованное золотое яб";
   private static final String ITEM_GOLDEN_APPLE = "Золотое яблоко";
   private static final String ITEM_SILVER = "Серебро";
   private static final String ITEM_CURSED_SOUL = "Проклятая душа";
   private static final String ITEM_TRAP = "Трапка";
   private static final String ITEM_GOD_AURA = "Божья аура";
   private static final String ITEM_FREEZING_SNOWBALL = "Снежок заморозка";
   private static final String ITEM_NETHERITE_INGOT = "Незеритовый слиток";
   private static final String ITEM_NETHERITE_SCRAP = "Незеритовый лом";
   private static final String ITEM_ANCIENT_DEBRIS = "Древние обломки";
   private static final String ITEM_EMERALD_ORE = "Изумрудная руда";
   private static final String ITEM_MENDING_BOOK = "Книга починка";
   private static final String ITEM_ENDERMAN_SPAWN_EGG = "Яйцо призыва эндермена";
   private static final String ITEM_WARDEN_SPAWN_EGG = "Яйцо призыва хранителя";
   private static final String ITEM_GUARDIAN_SPAWN_EGG = "Яйцо призыва стража";
   private static final String ITEM_BREEZE_SPAWN_EGG = "Яйцо призыва вихря";
   private static final String ITEM_VILLAGER_SPAWN_EGG = "Яйцо призыва крестьянина";
   private static final String ITEM_ZOMBIE_VILLAGER_SPAWN_EGG = "Яйцо призыва зомби-крестьянина";
   private static final String ITEM_REGION_25X25 = "Регион 25x25";
   private static final String ITEM_AIRDROP = "АирДроп";
   private static final String ITEM_UNDEAD_ALTAR = "Алтарь Нежити";
   private static final String ITEM_FLIGHT_MODIFIER = "Модификатор полёта";
   private static final String ITEM_MENDING_MODIFIER = "Модификатор починки";
   private static final String ITEM_UNBREAKABLE_ELYTRA = "Нерушимые элитры";
   private static final String ITEM_GOLD_BLOCK = "Золотой блок";
   private static final String ITEM_NETHERITE_SWORD = "Незеритовый меч";
   private static final String ITEM_BOOTS_PROTECTION_4_MENDING = "Ботинки защита 4,починка";
   private static final String ITEM_CHESTPLATE_PROTECTION_4_MENDING = "Нагрудник защита 4,починка";
   private static final String ITEM_HELMET_PROTECTION_4_MENDING = "Шлем защита 4,починка";
   private static final String ITEM_LEGGINGS_PROTECTION_4_MENDING = "Поножи защита 4,починка";
   private static final String ITEM_BOOTS_PROTECTION_5_MENDING = "Ботинки защита 5,починка";
   private static final String ITEM_CHESTPLATE_PROTECTION_5_MENDING = "Нагрудник защита 5,починка";
   private static final String ITEM_HELMET_PROTECTION_5_MENDING = "Шлем защита 5,починка";
   private static final String ITEM_LEGGINGS_PROTECTION_5_MENDING = "Поножи защита 5,починка";
   private static final String ALIAS_CRUSHER_LEGGINGS = "Поножи Крушителя";
   private static final String ALIAS_TARGET_CRUSHER_LEGGINGS = "Штаны Крушителя";
   private static final String ALIAS_WITHER_SKELETON_HEAD = "Голова визер-скелета";
   private static final String ALIAS_TARGET_WITHER_SKELETON_HEAD = "Череп визер-скелета";
   private static final String ALIAS_DAMAGER = "Дамагер";
   private static final String ALIAS_TARGET_DAMAGER = "Блок Дамагер";
   private static final String ALIAS_CHUNK_LOADER = "Прогрузчик чанков";
   private static final String ALIAS_TARGET_CHUNK_LOADER = "Блок Чанкер";
   private static final String ALIAS_ENCHANTED_GOLDEN_APPLE = "Зачарованное золотое яблоко";
   private static final String ALIAS_TARGET_ENCHANTED_GOLDEN_APPLE = "Зачарованное золотое яб";
   private static final String ALIAS_PRIVILEGE_CASE_FULL = "Ключ от кейса с привилегиями";
   private static final String ALIAS_TARGET_PRIVILEGE_CASE_FULL = "Ключ от кейса с Привилег";
   private static final String ALIAS_PRIVILEGE_CASE_SHORT = "Ключ от кейса с привилег";
   private static final String ALIAS_TARGET_PRIVILEGE_CASE_SHORT = "Ключ от кейса с Привилег";
   private static final String ALIAS_NETHERITE_SCRAP = "Незеритовый скрап";
   private static final String ALIAS_TARGET_NETHERITE_SCRAP = "Незеритовый лом";
   private static final String ALIAS_VILLAGER = "Яйцо призыва жителя";
   private static final String ALIAS_TARGET_VILLAGER = "Яйцо призыва крестьянина";
   private static final String ALIAS_VILLAGER_SHORT = "Яйцо призыва крестьянин";
   private static final String ALIAS_TARGET_VILLAGER_SHORT = "Яйцо призыва крестьянина";
   private static final String ALIAS_ZOMBIE_VILLAGER = "Яйцо призыва зомби-жителя";
   private static final String ALIAS_TARGET_ZOMBIE_VILLAGER = "Яйцо призыва зомби-крестьянина";
   private static final String ALIAS_ZOMBIE_VILLAGER_SPACED = "Яйцо призыва зомби жителя";
   private static final String ALIAS_TARGET_ZOMBIE_VILLAGER_SPACED = "Яйцо призыва зомби-крестьянина";
   private static final String ALIAS_ZOMBIE_VILLAGER_SHORT = "Яйцо призыва зомби-крес";
   private static final String ALIAS_TARGET_ZOMBIE_VILLAGER_SHORT = "Яйцо призыва зомби-крестьянина";

   private static void registerAlias(String alias, String canonicalName) {
      ALIASES.put(normalizeKey(alias), canonicalName);
   }

   private static String normalizeKey(String name) {
      return name == null ? "" : name.toLowerCase().trim().replaceAll(STACK_SUFFIX_REGEX, "").replaceAll(WHITESPACE_REGEX, NORMALIZED_SPACE);
   }

   private static String resolveCanonicalName(String name) {
      if (name == null) {
         return null;
      }

      String canonicalName = ALIASES.get(normalizeKey(name));
      if (canonicalName != null) {
         return canonicalName;
      }

      String normalizedName = normalizeKey(name);
      return UNIT_PRICED_ITEMS.keySet().stream().filter(candidate -> normalizeKey(candidate).equals(normalizedName)).findFirst().orElse(null);
   }

   public static String parseContainerTitle(String title) {
      if (title == null) {
         return "";
      }

      int suffixIndex = title.indexOf(TITLE_SUFFIX_MARKER);
      if (suffixIndex != -1) {
         title = title.substring(0, suffixIndex).trim();
      }

      int separatorIndex = title.indexOf(TITLE_NAME_SEPARATOR);
      if (separatorIndex != -1) {
         title = title.substring(separatorIndex + 1).trim();
      }

      return canonicalize(title);
   }

   public static String detectSpawnEggItem(Container container) {
      if (container == null) {
         return null;
      }

      int villagerSlots = 0;
      int zombieVillagerSlots = 0;
      int slot = 0;

      for (int size = container.getContainerSize();
         slot < size;
         slot++
      ) {
         Item item = container.getItem(slot).getItem();
         if (item == Items.VILLAGER_SPAWN_EGG) {
            villagerSlots++;
         } else if (item == Items.ZOMBIE_VILLAGER_SPAWN_EGG) {
            zombieVillagerSlots++;
         }
      }

      if (villagerSlots == 0 && zombieVillagerSlots == 0) {
         return null;
      } else {
         boolean mostlyZombieVillagers = zombieVillagerSlots > 5;
         boolean mostlyVillagers = villagerSlots > 5;
         if (mostlyZombieVillagers != mostlyVillagers) {
            return mostlyZombieVillagers ? DETECTED_ZOMBIE_VILLAGER_LABEL : DETECTED_VILLAGER_LABEL;
         } else if (zombieVillagerSlots == 0) {
            return ONLY_VILLAGER_LABEL;
         } else {
            return villagerSlots == 0 ? ONLY_ZOMBIE_VILLAGER_LABEL : null;
         }
      }
   }

   static {
      UNIT_PRICED_ITEMS.put(ITEM_ARES_SPHERE, false);
      UNIT_PRICED_ITEMS.put(ITEM_ATHENA_SPHERE, false);
      UNIT_PRICED_ITEMS.put(ITEM_BEAST_SPHERE, false);
      UNIT_PRICED_ITEMS.put(ITEM_ERIS_SPHERE, false);
      UNIT_PRICED_ITEMS.put(ITEM_HYDRA_SPHERE, false);
      UNIT_PRICED_ITEMS.put(ITEM_ICARUS_SPHERE, false);
      UNIT_PRICED_ITEMS.put(ITEM_SATYR_SPHERE, false);
      UNIT_PRICED_ITEMS.put(ITEM_TITAN_SPHERE, false);
      UNIT_PRICED_ITEMS.put(ITEM_CHAOS_SPHERE, false);
      UNIT_PRICED_ITEMS.put(ITEM_PUNISHER_TALISMAN, false);
      UNIT_PRICED_ITEMS.put(ITEM_CRUSHER_TALISMAN, false);
      UNIT_PRICED_ITEMS.put(ITEM_WHIRLWIND_TALISMAN, false);
      UNIT_PRICED_ITEMS.put(ITEM_TYRANT_TALISMAN, false);
      UNIT_PRICED_ITEMS.put(ITEM_DISCORD_TALISMAN, false);
      UNIT_PRICED_ITEMS.put(ITEM_DEMON_TALISMAN, false);
      UNIT_PRICED_ITEMS.put(ITEM_RAGE_TALISMAN, false);
      UNIT_PRICED_ITEMS.put(ITEM_DARKNESS_TALISMAN, false);
      UNIT_PRICED_ITEMS.put(ITEM_CRUSHER_BOOTS, false);
      UNIT_PRICED_ITEMS.put(ITEM_CRUSHER_PANTS, false);
      UNIT_PRICED_ITEMS.put(ITEM_CRUSHER_CHESTPLATE, false);
      UNIT_PRICED_ITEMS.put(ITEM_CRUSHER_HELMET, false);
      UNIT_PRICED_ITEMS.put(ITEM_CRUSHER_MACE, false);
      UNIT_PRICED_ITEMS.put(ITEM_CRUSHER_SWORD, false);
      UNIT_PRICED_ITEMS.put(ITEM_CRUSHER_TRIDENT, false);
      UNIT_PRICED_ITEMS.put(ITEM_CRUSHER_CROSSBOW, false);
      UNIT_PRICED_ITEMS.put(ITEM_CRUSHER_PICKAXE, false);
      UNIT_PRICED_ITEMS.put(ITEM_ASSASSIN_POTION, false);
      UNIT_PRICED_ITEMS.put(ITEM_RAGE_POTION, false);
      UNIT_PRICED_ITEMS.put(ITEM_PALADIN_POTION, false);
      UNIT_PRICED_ITEMS.put(ITEM_SLEEPING_POTION, false);
      UNIT_PRICED_ITEMS.put(ITEM_HOLY_WATER, false);
      UNIT_PRICED_ITEMS.put(ITEM_COMMON_MYSTERY, false);
      UNIT_PRICED_ITEMS.put(ITEM_RICH_MYSTERY, false);
      UNIT_PRICED_ITEMS.put(ITEM_LEGENDARY_MYSTERY, false);
      UNIT_PRICED_ITEMS.put(ITEM_INEVITABLE_SKIN, true);
      UNIT_PRICED_ITEMS.put(ITEM_DRAGON_SKIN, true);
      UNIT_PRICED_ITEMS.put(ITEM_RESOURCE_LOCKPICK, true);
      UNIT_PRICED_ITEMS.put(ITEM_SPHERE_LOCKPICK, true);
      UNIT_PRICED_ITEMS.put(ITEM_PRIVILEGE_CASE_KEY, false);
      UNIT_PRICED_ITEMS.put(ITEM_TOKEN_CASE_KEY, false);
      UNIT_PRICED_ITEMS.put(ITEM_SINISTER_KEY, true);
      UNIT_PRICED_ITEMS.put(ITEM_DAMAGER_BLOCK, false);
      UNIT_PRICED_ITEMS.put(ITEM_CHUNKER_BLOCK, false);
      UNIT_PRICED_ITEMS.put(ITEM_GOD_TOUCH, false);
      UNIT_PRICED_ITEMS.put(ITEM_POWERFUL_HIT, false);
      UNIT_PRICED_ITEMS.put(ITEM_DRAGON_HEAD, true);
      UNIT_PRICED_ITEMS.put(ITEM_PIGLIN_HEAD, true);
      UNIT_PRICED_ITEMS.put(ITEM_MONSTER_SPAWNER, true);
      UNIT_PRICED_ITEMS.put(ITEM_WITHER_SKELETON_SKULL, true);
      UNIT_PRICED_ITEMS.put(ITEM_BEACON, true);
      UNIT_PRICED_ITEMS.put(ITEM_TIER_WHITE, true);
      UNIT_PRICED_ITEMS.put(ITEM_TIER_BLACK, true);
      UNIT_PRICED_ITEMS.put(ITEM_ENCHANTED_GOLDEN_APPLE, true);
      UNIT_PRICED_ITEMS.put(ITEM_GOLDEN_APPLE, true);
      UNIT_PRICED_ITEMS.put(ITEM_SILVER, true);
      UNIT_PRICED_ITEMS.put(ITEM_CURSED_SOUL, true);
      UNIT_PRICED_ITEMS.put(ITEM_TRAP, true);
      UNIT_PRICED_ITEMS.put(ITEM_GOD_AURA, true);
      UNIT_PRICED_ITEMS.put(ITEM_FREEZING_SNOWBALL, true);
      UNIT_PRICED_ITEMS.put(ITEM_NETHERITE_INGOT, true);
      UNIT_PRICED_ITEMS.put(ITEM_NETHERITE_SCRAP, true);
      UNIT_PRICED_ITEMS.put(ITEM_ANCIENT_DEBRIS, true);
      UNIT_PRICED_ITEMS.put(ITEM_EMERALD_ORE, true);
      UNIT_PRICED_ITEMS.put(ITEM_MENDING_BOOK, false);
      UNIT_PRICED_ITEMS.put(ITEM_ENDERMAN_SPAWN_EGG, true);
      UNIT_PRICED_ITEMS.put(ITEM_WARDEN_SPAWN_EGG, true);
      UNIT_PRICED_ITEMS.put(ITEM_GUARDIAN_SPAWN_EGG, true);
      UNIT_PRICED_ITEMS.put(ITEM_BREEZE_SPAWN_EGG, true);
      UNIT_PRICED_ITEMS.put(ITEM_VILLAGER_SPAWN_EGG, true);
      UNIT_PRICED_ITEMS.put(ITEM_ZOMBIE_VILLAGER_SPAWN_EGG, true);
      UNIT_PRICED_ITEMS.put(ITEM_REGION_25X25, false);
      UNIT_PRICED_ITEMS.put(ITEM_AIRDROP, false);
      UNIT_PRICED_ITEMS.put(ITEM_UNDEAD_ALTAR, false);
      UNIT_PRICED_ITEMS.put(ITEM_FLIGHT_MODIFIER, false);
      UNIT_PRICED_ITEMS.put(ITEM_MENDING_MODIFIER, false);
      UNIT_PRICED_ITEMS.put(ITEM_UNBREAKABLE_ELYTRA, false);
      UNIT_PRICED_ITEMS.put(ITEM_GOLD_BLOCK, true);
      UNIT_PRICED_ITEMS.put(ITEM_NETHERITE_SWORD, false);
      UNIT_PRICED_ITEMS.put(ITEM_BOOTS_PROTECTION_4_MENDING, false);
      UNIT_PRICED_ITEMS.put(ITEM_CHESTPLATE_PROTECTION_4_MENDING, false);
      UNIT_PRICED_ITEMS.put(ITEM_HELMET_PROTECTION_4_MENDING, false);
      UNIT_PRICED_ITEMS.put(ITEM_LEGGINGS_PROTECTION_4_MENDING, false);
      UNIT_PRICED_ITEMS.put(ITEM_BOOTS_PROTECTION_5_MENDING, false);
      UNIT_PRICED_ITEMS.put(ITEM_CHESTPLATE_PROTECTION_5_MENDING, false);
      UNIT_PRICED_ITEMS.put(ITEM_HELMET_PROTECTION_5_MENDING, false);
      UNIT_PRICED_ITEMS.put(ITEM_LEGGINGS_PROTECTION_5_MENDING, false);
      registerAlias(ALIAS_CRUSHER_LEGGINGS, ALIAS_TARGET_CRUSHER_LEGGINGS);
      registerAlias(ALIAS_WITHER_SKELETON_HEAD, ALIAS_TARGET_WITHER_SKELETON_HEAD);
      registerAlias(ALIAS_DAMAGER, ALIAS_TARGET_DAMAGER);
      registerAlias(ALIAS_CHUNK_LOADER, ALIAS_TARGET_CHUNK_LOADER);
      registerAlias(ALIAS_ENCHANTED_GOLDEN_APPLE, ALIAS_TARGET_ENCHANTED_GOLDEN_APPLE);
      registerAlias(ALIAS_PRIVILEGE_CASE_FULL, ALIAS_TARGET_PRIVILEGE_CASE_FULL);
      registerAlias(ALIAS_PRIVILEGE_CASE_SHORT, ALIAS_TARGET_PRIVILEGE_CASE_SHORT);
      registerAlias(ALIAS_NETHERITE_SCRAP, ALIAS_TARGET_NETHERITE_SCRAP);
      registerAlias(ALIAS_VILLAGER, ALIAS_TARGET_VILLAGER);
      registerAlias(ALIAS_VILLAGER_SHORT, ALIAS_TARGET_VILLAGER_SHORT);
      registerAlias(ALIAS_ZOMBIE_VILLAGER, ALIAS_TARGET_ZOMBIE_VILLAGER);
      registerAlias(ALIAS_ZOMBIE_VILLAGER_SPACED, ALIAS_TARGET_ZOMBIE_VILLAGER_SPACED);
      registerAlias(ALIAS_ZOMBIE_VILLAGER_SHORT, ALIAS_TARGET_ZOMBIE_VILLAGER_SHORT);
   }

   public static boolean isUnitPriced(String name) {
      String canonicalName = resolveCanonicalName(name);
      return canonicalName == null ? false : Boolean.TRUE.equals(UNIT_PRICED_ITEMS.get(canonicalName));
   }

   public static String canonicalize(String name) {
      String canonicalName = resolveCanonicalName(name);
      return canonicalName != null ? canonicalName : name;
   }

   public static boolean containsItem(String name) {
      return resolveCanonicalName(name) != null;
   }
}
