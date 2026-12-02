package sg;

import britva.client.BritvaClient;
import britva.client.bot.BotSessionManager;
import britva.client.chat.ClientChat;
import britva.client.module.impl.player.AutoBuy;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public class AuctionPurchaseRules {
   private static final ArrayDeque<Object[]> pendingPurchaseMessages = new ArrayDeque<>();
   private static final long 西С = 3000L;
   static Minecraft mc = Minecraft.getInstance();
   public static final List<Integer> ANARCHY_NUMBERS = Arrays.asList(
      101,
      102,
      103,
      104,
      105,
      106,
      107,
      108,
      109,
      110,
      111,
      112,
      202,
      203,
      204,
      205,
      206,
      207,
      208,
      209,
      210,
      211,
      212,
      213,
      214,
      215,
      216,
      217,
      218,
      219,
      220,
      221,
      222,
      223,
      224,
      225,
      226,
      227,
      228,
      229,
      230,
      302,
      303,
      304,
      305,
      306,
      307,
      308,
      309,
      310,
      311,
      312,
      313,
      314,
      315,
      316,
      317,
      318,
      502,
      503,
      504,
      505,
      506,
      507,
      508,
      509,
      510,
      511,
      512,
      902,
      903,
      904
   );
   private static final int рз = 50;
   private static final int рС = 20;
   private static final int рЗ = 30;
   private static final Random purchaseDelayRandom = new Random();
   private static final Map<Object, Integer> purchaseDelayTicksBySession = new WeakHashMap<>();
   public static int purchaseAttemptCount;
   public static int confirmedPurchaseCount;
   public static int permitRequestCount;
   public static int grantedPermitCount;
   private static final Map<Object, sg.AuctionPurchaseRules.AnarchyRotation> anarchyRotationsBySession = new HashMap<>();
   private static final Random anarchyRotationRandom = new Random();
   private static final Set<String> CRUSHER_SWORD_LORE_LINES = Set.of(sg.AuctionPurchaseRules.CRUSHER_SWORD_EXPERIENCE_LORE, sg.AuctionPurchaseRules.CRUSHER_SWORD_VAMPIRISM_LORE, sg.AuctionPurchaseRules.CRUSHER_SWORD_OXIDATION_LORE, sg.AuctionPurchaseRules.CRUSHER_SWORD_POISON_LORE, sg.AuctionPurchaseRules.CRUSHER_SWORD_DETECTION_LORE);
   private static final int рШ = 512;
   private static final Map<ItemStack, String> descriptionCache = new IdentityHashMap<>();
   private static final Map<ItemStack, Long> listingPriceCache = new IdentityHashMap<>();
   private static final String[] EMPTY_LORE_LINES = new String[0];
   private static ItemStack cachedLoreStack;
   private static String[] cachedLoreLines = EMPTY_LORE_LINES;
   private static final String Бу = "тайник удачи";
   private static final long PURCHASE_MESSAGE_ENQUEUE_TTL_MILLIS = 3000L;
   private static final long PURCHASE_MESSAGE_CONFIRM_TTL_MILLIS = 3000L;
   private static final String ARES_ORB_LORE = "Дух Ареса пылает внутри,";
   private static final double ATHENA_ATTACK_SPEED_BONUS = 0.15;
   private static final double ATHENA_ATTACK_SPEED_EPSILON = 1.0E-4;
   private static final double ATHENA_MOVEMENT_SPEED_BONUS = 0.15;
   private static final double ATHENA_MOVEMENT_SPEED_EPSILON = 1.0E-4;
   private static final double ATHENA_ATTACK_DAMAGE_BONUS = 3.0;
   private static final double ATHENA_ATTACK_DAMAGE_EPSILON = 1.0E-4;
   private static final double ATHENA_HEALTH_PENALTY = 2.0;
   private static final double ATHENA_HEALTH_EPSILON = 1.0E-4;
   private static final String BEAST_ORB_LORE = "Звериная дикая мощь";
   private static final String ERIS_ORB_LORE = "Холод Эриды вечен,";
   private static final String HYDRA_ORB_LORE = "Живучесть темных глубин";
   private static final String ICARUS_ORB_LORE = "Хранит волю Икара,";
   private static final String SATYR_ORB_LORE = "Шёпот Сатира звучит,";
   private static final String TITAN_ORB_LORE = "Мощь Титанов крепка,";
   private static final String CHAOS_ORB_LORE = "Хаос искажает реальность,";
   private static final String PUNISHER_TALISMAN_LORE = "Несёт строгий приговор,";
   private static final String CRUSHER_TALISMAN_LORE = "Легендарный символ.";
   private static final String WHIRLWIND_TALISMAN_LORE = "не знает покоя,";
   private static final String TYRANT_TALISMAN_LORE = "Тиран подавляет слабых.";
   private static final String DISCORD_TALISMAN_LORE = "Раздор жаждет хаоса,";
   private static final String DEMON_TALISMAN_LORE = "Печать разжигает ярость,";
   private static final String RAGE_TALISMAN_LORE = "Чистая, дикая агрессия.";
   private static final String DARKNESS_TALISMAN_LORE = "Мрак сгущается рядом,";
   private static final String CRUSHER_BOOTS_LOG_LABEL = "Ботинки Крушителя";
   private static final String PROTECTION_FOUR_BOOTS_LOG_LABEL = "Ботинки защита 4,починка";
   private static final String PROTECTION_FOUR_LEGGINGS_LOG_LABEL = "Поножи защита 4,починка";
   private static final String PROTECTION_FOUR_CHESTPLATE_LOG_LABEL = "Нагрудник защита 4,починка";
   private static final String PROTECTION_FOUR_HELMET_LOG_LABEL = "Шлем защита 4,починка";
   private static final String PROTECTION_FIVE_BOOTS_LOG_LABEL = "Ботинки защита 5,починка";
   private static final String PROTECTION_FIVE_LEGGINGS_LOG_LABEL = "Поножи защита 5,починка";
   private static final String PROTECTION_FIVE_CHESTPLATE_LOG_LABEL = "Поножи защита 5,починка";
   private static final String PROTECTION_FIVE_HELMET_LOG_LABEL = "Шлем защита 5,починка";
   private static final String CRUSHER_LEGGINGS_LOG_LABEL = "Штаны Крушителя";
   private static final String CRUSHER_CHESTPLATE_LOG_LABEL = "Нагрудник Крушителя";
   private static final String CRUSHER_HELMET_LOG_LABEL = "Шлем Крушителя";
   private static final String CRUSHER_TRIDENT_POISON_LORE = "Яд III";
   private static final String CRUSHER_TRIDENT_DETECTION_LORE = "Детекция III";
   private static final String CRUSHER_TRIDENT_SCOUT_LORE = "Скаут III";
   private static final String CRUSHER_TRIDENT_EXPERIENCE_LORE = "Опытный III";
   private static final String CRUSHER_TRIDENT_VAMPIRISM_LORE = "Вампиризм II";
   private static final String CRUSHER_TRIDENT_STUPOR_LORE = "Ступор III";
   private static final String CRUSHER_TRIDENT_ATTRACTION_LORE = "Притяжение II";
   private static final String CRUSHER_TRIDENT_OXIDATION_LORE = "Окисление II";
   private static final String CRUSHER_TRIDENT_RETURN_LORE = "Возвращение";
   private static final String CRUSHER_TRIDENT_DEMOLITION_LORE = "Подрывник";
   private static final String CRUSHER_PICKAXE_BULLDOZER_LORE = "Бульдозер II";
   private static final String CRUSHER_PICKAXE_EXPERIENCE_LORE = "Опытный III";
   private static final String CRUSHER_PICKAXE_MAGNET_LORE = "Магнит";
   private static final String CRUSHER_PICKAXE_AUTO_SMELT_LORE = "Авто-Плавка";
   private static final String CRUSHER_PICKAXE_WEB_LORE = "Паутина";
   private static final String CRUSHER_PICKAXE_PINGER_LORE = "Пингер";
   private static final String ORDINARY_MYSTERY_LORE = "При помощи этого предмета";
   private static final String ORDINARY_MYSTERY_TIER = "Обычный";
   private static final String RICH_MYSTERY_EXCLUDED_DISPLAY_TEXT = "Богатый";
   private static final String RICH_MYSTERY_LORE = "При помощи этого предмета";
   private static final String RICH_MYSTERY_TIER = "Богатый";
   private static final String LEGENDARY_MYSTERY_EXCLUDED_DISPLAY_TEXT = "Легендарный";
   private static final String LEGENDARY_MYSTERY_LORE = "При помощи этого предмета";
   private static final String LEGENDARY_MYSTERY_TIER = "Легендарный";
   private static final String INEVITABLE_SKIN_LORE = "и получаете Неизбежный скин взамен";
   private static final String DRAGON_SKIN_LORE = "и получаете Драконий скин взамен";
   private static final String RESOURCE_LOCKPICK_LORE = "С Ресурсами";
   private static final String ORB_LOCKPICK_LORE = "С Сферами";
   private static final String PRIVILEGE_CASE_KEY_LORE = "Открывает: Кейс с Привилегиями";
   private static final String TOKEN_CASE_KEY_LORE = "Открывает: Кейс с Токенами";
   private static final String DAMAGER_BLOCK_LORE = "Каст: Нанесение урона";
   private static final String CHUNK_LOADER_BLOCK_LORE = "Прогружает чанк, в котором";
   private static final String SPAWNER_PICKAXE_LORE = "Может добыть спавнер,";
   private static final String BEDROCK_PICKAXE_LORE = "Может разрушить бедрок,";
   private static final String FREEZE_SNOWBALL_LORE = "Каст: Ледяная сфера";
   private static final String WHITE_TNT_STRENGTH_LORE = "в 10 раз сильнее обычного";
   private static final String WHITE_TNT_EXCLUDED_LORE = "и способен взорвать обсидиан";
   private static final String BLACK_TNT_STRENGTH_LORE = "в 10 раз сильнее обычного";
   private static final String BLACK_TNT_OBSIDIAN_LORE = "и способен взорвать обсидиан";
   private static final String GOLDEN_APPLE_EXCLUDED_HEAL_LORE = "Доступ к /heal";
   private static final String SILVER_LORE = "Это валюта для покупки";
   private static final String CURSED_SOUL_LORE = "Обменяй души на ценные";
   private static final String TRAP_LORE = "Каст: Нерушимая клетка";
   private static final String DIVINE_AURA_LORE = "Каст: Божественная аура";
   private static final String MENDING_BOOK_ID_TEXT = "minecraft:mending";
   private static final String AIRDROP_LORE = "сигнал в воздух для";
   private static final String UNDEAD_ALTAR_LORE = "портал в преисподнюю,";
   private static final String VALUATION_FLIGHT_MODIFIER_LORE = "Доступ к /fly";
   private static final String FLIGHT_MODIFIER_ENABLED_KEY = "Модификатор полёта";
   private static final String FLIGHT_MODIFIER_PRICE_KEY = "Модификатор полёта";
   private static final String VALUATION_REPAIR_MODIFIER_LORE = "Доступ к /fix";
   private static final String REPAIR_MODIFIER_ENABLED_KEY = "Модификатор починки";
   private static final String REPAIR_MODIFIER_PRICE_KEY = "Модификатор починки";
   private static final String VALUATION_AIRDROP_LORE = "сигнал в воздух для";
   private static final String AIRDROP_ENABLED_KEY = "АирДроп";
   private static final String AIRDROP_PRICE_KEY = "АирДроп";
   private static final String ENCHANTED_GOLDEN_APPLE_ENABLED_KEY = "Зачарованное золотое яб";
   private static final String ENCHANTED_GOLDEN_APPLE_PRICE_KEY = "Зачарованное золотое яб";
   private static final String VALUATION_GOLDEN_APPLE_EXCLUDED_HEAL_LORE = "Доступ к /heal";
   private static final String GOLDEN_APPLE_ENABLED_KEY = "Золотое яблоко";
   private static final String GOLDEN_APPLE_PRICE_KEY = "Золотое яблоко";
   private static final String VALUATION_ARES_ORB_LORE = "Дух Ареса пылает внутри,";
   private static final String ARES_ORB_ENABLED_KEY = "Сфера Ареса";
   private static final String ARES_ORB_PRICE_KEY = "Сфера Ареса";
   private static final String VALUATION_BEAST_ORB_LORE = "Звериная дикая мощь";
   private static final String BEAST_ORB_ENABLED_KEY = "Сфера Бестии";
   private static final String BEAST_ORB_PRICE_KEY = "Сфера Бестии";
   private static final String VALUATION_ERIS_ORB_LORE = "Холод Эриды вечен,";
   private static final String ERIS_ORB_ENABLED_KEY = "Сфера Эрида";
   private static final String ERIS_ORB_PRICE_KEY = "Сфера Эрида";
   private static final String VALUATION_HYDRA_ORB_LORE = "Живучесть темных глубин";
   private static final String HYDRA_ORB_ENABLED_KEY = "Сфера Гидры";
   private static final String HYDRA_ORB_PRICE_KEY = "Сфера Гидры";
   private static final String VALUATION_ICARUS_ORB_LORE = "Хранит волю Икара,";
   private static final String ICARUS_ORB_ENABLED_KEY = "Сфера Икара";
   private static final String ICARUS_ORB_PRICE_KEY = "Сфера Икара";
   private static final String VALUATION_SATYR_ORB_LORE = "Шёпот Сатира звучит,";
   private static final String SATYR_ORB_ENABLED_KEY = "Сфера Сатира";
   private static final String SATYR_ORB_PRICE_KEY = "Сфера Сатира";
   private static final String VALUATION_TITAN_ORB_LORE = "Мощь Титанов крепка,";
   private static final String TITAN_ORB_ENABLED_KEY = "Сфера Титана";
   private static final String TITAN_ORB_PRICE_KEY = "Сфера Титана";
   private static final String VALUATION_CHAOS_ORB_LORE = "Хаос искажает реальность,";
   private static final String CHAOS_ORB_ENABLED_KEY = "Сфера Хаоса";
   private static final String CHAOS_ORB_PRICE_KEY = "Сфера Хаоса";
   private static final double VALUATION_ATHENA_ATTACK_SPEED_BONUS = 0.15;
   private static final double VALUATION_ATHENA_ATTACK_SPEED_EPSILON = 1.0E-4;
   private static final double VALUATION_ATHENA_MOVEMENT_SPEED_BONUS = 0.15;
   private static final double VALUATION_ATHENA_MOVEMENT_SPEED_EPSILON = 1.0E-4;
   private static final double VALUATION_ATHENA_ATTACK_DAMAGE_BONUS = 3.0;
   private static final double VALUATION_ATHENA_ATTACK_DAMAGE_EPSILON = 1.0E-4;
   private static final double VALUATION_ATHENA_HEALTH_PENALTY = 2.0;
   private static final double VALUATION_ATHENA_HEALTH_EPSILON = 1.0E-4;
   private static final String ATHENA_ORB_ENABLED_KEY = "Сфера Афины";
   private static final String ATHENA_ORB_PRICE_KEY = "Сфера Афины";
   private static final String VALUATION_PUNISHER_TALISMAN_LORE = "Несёт строгий приговор,";
   private static final String PUNISHER_TALISMAN_ENABLED_KEY = "Талисман Карателя";
   private static final String PUNISHER_TALISMAN_PRICE_KEY = "Талисман Карателя";
   private static final String VALUATION_CRUSHER_TALISMAN_LORE = "Легендарный символ.";
   private static final String CRUSHER_TALISMAN_ENABLED_KEY = "Талисман Крушителя";
   private static final String CRUSHER_TALISMAN_PRICE_KEY = "Талисман Крушителя";
   private static final String VALUATION_WHIRLWIND_TALISMAN_LORE = "не знает покоя,";
   private static final String WHIRLWIND_TALISMAN_ENABLED_KEY = "Талисман Вихря";
   private static final String WHIRLWIND_TALISMAN_PRICE_KEY = "Талисман Вихря";
   private static final String VALUATION_TYRANT_TALISMAN_LORE = "Тиран подавляет слабых.";
   private static final String TYRANT_TALISMAN_ENABLED_KEY = "Талисман Тирана";
   private static final String TYRANT_TALISMAN_PRICE_KEY = "Талисман Тирана";
   private static final String VALUATION_DISCORD_TALISMAN_LORE = "Раздор жаждет хаоса,";
   private static final String DISCORD_TALISMAN_ENABLED_KEY = "Талисман Раздора";
   private static final String DISCORD_TALISMAN_PRICE_KEY = "Талисман Раздора";
   private static final String VALUATION_DEMON_TALISMAN_LORE = "Печать разжигает ярость,";
   private static final String DEMON_TALISMAN_ENABLED_KEY = "Талисман Демона";
   private static final String DEMON_TALISMAN_PRICE_KEY = "Талисман Демона";
   private static final String VALUATION_RAGE_TALISMAN_LORE = "Чистая, дикая агрессия.";
   private static final String RAGE_TALISMAN_ENABLED_KEY = "Талисман Ярости";
   private static final String RAGE_TALISMAN_PRICE_KEY = "Талисман Ярости";
   private static final String VALUATION_DARKNESS_TALISMAN_LORE = "Мрак сгущается рядом,";
   private static final String DARKNESS_TALISMAN_ENABLED_KEY = "Талисман Мрака";
   private static final String DARKNESS_TALISMAN_PRICE_KEY = "Талисман Мрака";
   private static final String CRUSHER_SWORD_ENABLED_KEY = "Меч Крушителя";
   private static final String CRUSHER_SWORD_PRICE_KEY = "Меч Крушителя";
   private static final String NETHERITE_SWORD_ENABLED_KEY = "Незеритовый меч";
   private static final String NETHERITE_SWORD_PRICE_KEY = "Незеритовый меч";
   private static final String VALUATION_CRUSHER_MACE_POISON_LORE = "Яд III";
   private static final String VALUATION_CRUSHER_MACE_DETECTION_LORE = "Детекция III";
   private static final String VALUATION_CRUSHER_MACE_VAMPIRISM_LORE = "Вампиризм II";
   private static final String CRUSHER_MACE_ENABLED_KEY = "Булава Крушителя";
   private static final String CRUSHER_MACE_PRICE_KEY = "Булава Крушителя";
   private static final String CRUSHER_BOOTS_ENABLED_KEY = "Ботинки Крушителя";
   private static final String CRUSHER_BOOTS_PRICE_KEY = "Ботинки Крушителя";
   private static final String PROTECTION_FIVE_BOOTS_ENABLED_KEY = "Ботинки защита 5,починка";
   private static final String PROTECTION_FIVE_BOOTS_PRICE_KEY = "Ботинки защита 5,починка";
   private static final String PROTECTION_FOUR_BOOTS_ENABLED_KEY = "Ботинки защита 4,починка";
   private static final String PROTECTION_FOUR_BOOTS_PRICE_KEY = "Ботинки защита 4,починка";
   private static final String CRUSHER_LEGGINGS_ENABLED_KEY = "Штаны Крушителя";
   private static final String CRUSHER_LEGGINGS_PRICE_KEY = "Штаны Крушителя";
   private static final String PROTECTION_FIVE_LEGGINGS_ENABLED_KEY = "Поножи защита 5,починка";
   private static final String PROTECTION_FIVE_LEGGINGS_PRICE_KEY = "Поножи защита 5,починка";
   private static final String PROTECTION_FOUR_LEGGINGS_ENABLED_KEY = "Поножи защита 4,починка";
   private static final String PROTECTION_FOUR_LEGGINGS_PRICE_KEY = "Поножи защита 4,починка";
   private static final String CRUSHER_CHESTPLATE_ENABLED_KEY = "Нагрудник Крушителя";
   private static final String CRUSHER_CHESTPLATE_PRICE_KEY = "Нагрудник Крушителя";
   private static final String PROTECTION_FIVE_CHESTPLATE_ENABLED_KEY = "Нагрудник защита 5,починка";
   private static final String PROTECTION_FIVE_CHESTPLATE_PRICE_KEY = "Нагрудник защита 5,починка";
   private static final String PROTECTION_FOUR_CHESTPLATE_ENABLED_KEY = "Нагрудник защита 4,починка";
   private static final String PROTECTION_FOUR_CHESTPLATE_PRICE_KEY = "Нагрудник защита 4,починка";
   private static final String CRUSHER_HELMET_ENABLED_KEY = "Шлем Крушителя";
   private static final String CRUSHER_HELMET_PRICE_KEY = "Шлем Крушителя";
   private static final String PROTECTION_FIVE_HELMET_ENABLED_KEY = "Шлем защита 5,починка";
   private static final String PROTECTION_FIVE_HELMET_PRICE_KEY = "Шлем защита 5,починка";
   private static final String PROTECTION_FOUR_HELMET_ENABLED_KEY = "Шлем защита 4,починка";
   private static final String PROTECTION_FOUR_HELMET_PRICE_KEY = "Шлем защита 4,починка";
   private static final String VALUATION_CRUSHER_TRIDENT_POISON_LORE = "Яд III";
   private static final String VALUATION_CRUSHER_TRIDENT_DETECTION_LORE = "Детекция III";
   private static final String VALUATION_CRUSHER_TRIDENT_SCOUT_LORE = "Скаут III";
   private static final String VALUATION_CRUSHER_TRIDENT_EXPERIENCE_LORE = "Опытный III";
   private static final String VALUATION_CRUSHER_TRIDENT_VAMPIRISM_LORE = "Вампиризм II";
   private static final String VALUATION_CRUSHER_TRIDENT_STUPOR_LORE = "Ступор III";
   private static final String VALUATION_CRUSHER_TRIDENT_ATTRACTION_LORE = "Притяжение II";
   private static final String VALUATION_CRUSHER_TRIDENT_OXIDATION_LORE = "Окисление II";
   private static final String VALUATION_CRUSHER_TRIDENT_RETURN_LORE = "Возвращение";
   private static final String VALUATION_CRUSHER_TRIDENT_DEMOLITION_LORE = "Подрывник";
   private static final String CRUSHER_TRIDENT_ENABLED_KEY = "Трезубец Крушителя";
   private static final String CRUSHER_TRIDENT_PRICE_KEY = "Трезубец Крушителя";
   private static final String CRUSHER_CROSSBOW_ENABLED_KEY = "Арбалет Крушителя";
   private static final String CRUSHER_CROSSBOW_PRICE_KEY = "Арбалет Крушителя";
   private static final String VALUATION_CRUSHER_PICKAXE_BULLDOZER_LORE = "Бульдозер II";
   private static final String VALUATION_CRUSHER_PICKAXE_EXPERIENCE_LORE = "Опытный III";
   private static final String VALUATION_CRUSHER_PICKAXE_MAGNET_LORE = "Магнит";
   private static final String VALUATION_CRUSHER_PICKAXE_AUTO_SMELT_LORE = "Авто-Плавка";
   private static final String VALUATION_CRUSHER_PICKAXE_WEB_LORE = "Паутина";
   private static final String VALUATION_CRUSHER_PICKAXE_PINGER_LORE = "Пингер";
   private static final String CRUSHER_PICKAXE_ENABLED_KEY = "Кирка Крушителя";
   private static final String CRUSHER_PICKAXE_PRICE_KEY = "Кирка Крушителя";
   private static final String ASSASSIN_POTION_ENABLED_KEY = "Зелье Ассасина";
   private static final String ASSASSIN_POTION_PRICE_KEY = "Зелье Ассасина";
   private static final String RAGE_POTION_ENABLED_KEY = "Зелье Гнева";
   private static final String RAGE_POTION_PRICE_KEY = "Зелье Гнева";
   private static final String PALADIN_POTION_ENABLED_KEY = "Зелье Паладина";
   private static final String PALADIN_POTION_PRICE_KEY = "Зелье Паладина";
   private static final String SLEEP_POTION_ENABLED_KEY = "Зелье Снотворное";
   private static final String SLEEP_POTION_PRICE_KEY = "Зелье Снотворное";
   private static final String HOLY_WATER_POTION_ENABLED_KEY = "Зелье Святая вода";
   private static final String HOLY_WATER_POTION_PRICE_KEY = "Зелье Святая вода";
   private static final String ZOMBIE_VILLAGER_EGG_ENABLED_KEY = "Яйцо призыва зомби-крестьянина";
   private static final String ZOMBIE_VILLAGER_EGG_PRICE_KEY = "Яйцо призыва зомби-крестьянина";
   private static final String VALUATION_PRIVILEGE_CASE_KEY_LORE = "Открывает: Кейс с Привилегиями";
   private static final String PRIVILEGE_CASE_KEY_ENABLED_KEY = "Ключ от кейса с Привилег";
   private static final String PRIVILEGE_CASE_KEY_PRICE_KEY = "Ключ от кейса с Привилег";
   private static final String VALUATION_TOKEN_CASE_KEY_LORE = "Открывает: Кейс с Токенами";
   private static final String TOKEN_CASE_KEY_ENABLED_KEY = "Ключ от кейса с Токенами";
   private static final String TOKEN_CASE_KEY_PRICE_KEY = "Ключ от кейса с Токенами";
   private static final String OMINOUS_KEY_ENABLED_KEY = "Зловещий ключ";
   private static final String OMINOUS_KEY_PRICE_KEY = "Зловещий ключ";
   private static final String VALUATION_ORDINARY_AND_RICH_MYSTERY_LORE = "При помощи этого предмета";
   private static final String VALUATION_ORDINARY_MYSTERY_TIER = "Обычный";
   private static final String ORDINARY_MYSTERY_ENABLED_KEY = "Обычный мист";
   private static final String ORDINARY_MYSTERY_PRICE_KEY = "Обычный мист";
   private static final String VALUATION_RICH_MYSTERY_TIER = "Богатый";
   private static final String RICH_MYSTERY_ENABLED_KEY = "Богатый мист";
   private static final String RICH_MYSTERY_PRICE_KEY = "Богатый мист";
   private static final String VALUATION_LEGENDARY_MYSTERY_LORE = "При помощи этого предмета";
   private static final String VALUATION_LEGENDARY_MYSTERY_TIER = "Легендарный";
   private static final String LEGENDARY_MYSTERY_ENABLED_KEY = "Легендарный мист";
   private static final String LEGENDARY_MYSTERY_PRICE_KEY = "Легендарный мист";
   private static final String NETHERITE_INGOT_ENABLED_KEY = "Незеритовый слиток";
   private static final String NETHERITE_INGOT_PRICE_KEY = "Незеритовый слиток";
   private static final String VALUATION_TRAP_LORE = "Каст: Нерушимая клетка";
   private static final String TRAP_ENABLED_KEY = "Трапка";
   private static final String TRAP_PRICE_KEY = "Трапка";
   private static final String NETHERITE_SCRAP_ENABLED_KEY = "Незеритовый лом";
   private static final String NETHERITE_SCRAP_PRICE_KEY = "Незеритовый лом";
   private static final String ANCIENT_DEBRIS_ENABLED_KEY = "Древние обломки";
   private static final String ANCIENT_DEBRIS_PRICE_KEY = "Древние обломки";
   private static final String EMERALD_ORE_ENABLED_KEY = "Изумрудная руда";
   private static final String EMERALD_ORE_PRICE_KEY = "Изумрудная руда";
   private static final String SPAWNER_ENABLED_KEY = "Рассадник монстров";
   private static final String SPAWNER_PRICE_KEY = "Рассадник монстров";
   private static final String BEACON_ENABLED_KEY = "Маяк";
   private static final String BEACON_PRICE_KEY = "Маяк";
   private static final String VALUATION_FREEZE_SNOWBALL_LORE = "Каст: Ледяная сфера";
   private static final String FREEZE_SNOWBALL_ENABLED_KEY = "Снежок заморозка";
   private static final String FREEZE_SNOWBALL_PRICE_KEY = "Снежок заморозка";
   private static final String VALUATION_SILVER_LORE = "Это валюта для покупки";
   private static final String SILVER_ENABLED_KEY = "Серебро";
   private static final String SILVER_PRICE_KEY = "Серебро";
   private static final String VALUATION_CURSED_SOUL_LORE = "Обменяй души на ценные";
   private static final String CURSED_SOUL_ENABLED_KEY = "Проклятая душа";
   private static final String CURSED_SOUL_PRICE_KEY = "Проклятая душа";
   private static final String VALUATION_DIVINE_AURA_LORE = "Каст: Божественная аура";
   private static final String DIVINE_AURA_ENABLED_KEY = "Божья аура";
   private static final String DIVINE_AURA_PRICE_KEY = "Божья аура";
   private static final String DRAGON_HEAD_ENABLED_KEY = "Голова дракона";
   private static final String DRAGON_HEAD_PRICE_KEY = "Голова дракона";
   private static final String PIGLIN_HEAD_ENABLED_KEY = "Голова пиглина";
   private static final String PIGLIN_HEAD_PRICE_KEY = "Голова пиглина";
   private static final String WITHER_SKELETON_SKULL_ENABLED_KEY = "Череп визер-скелета";
   private static final String WITHER_SKELETON_SKULL_PRICE_KEY = "Череп визер-скелета";
   private static final String REGION_BLOCK_ENABLED_KEY = "Регион 25x25";
   private static final String REGION_BLOCK_PRICE_KEY = "Регион 25x25";
   private static final String VALUATION_UNDEAD_ALTAR_LORE = "портал в преисподнюю,";
   private static final String UNDEAD_ALTAR_ENABLED_KEY = "Алтарь Нежити";
   private static final String UNDEAD_ALTAR_PRICE_KEY = "Алтарь Нежити";
   private static final String UNBREAKABLE_ELYTRA_ENABLED_KEY = "Нерушимые элитры";
   private static final String UNBREAKABLE_ELYTRA_PRICE_KEY = "Нерушимые элитры";
   private static final String VALUATION_MENDING_BOOK_ID_TEXT = "minecraft:mending";
   private static final String MENDING_BOOK_ENABLED_KEY = "Книга починка";
   private static final String MENDING_BOOK_PRICE_KEY = "Книга починка";
   private static final String ENDERMAN_EGG_ENABLED_KEY = "Яйцо призыва эндермена";
   private static final String ENDERMAN_EGG_PRICE_KEY = "Яйцо призыва эндермена";
   private static final String WARDEN_EGG_ENABLED_KEY = "Яйцо призыва хранителя";
   private static final String WARDEN_EGG_PRICE_KEY = "Яйцо призыва хранителя";
   private static final String GUARDIAN_EGG_ENABLED_KEY = "Яйцо призыва стража";
   private static final String GUARDIAN_EGG_PRICE_KEY = "Яйцо призыва стража";
   private static final String BREEZE_EGG_ENABLED_KEY = "Яйцо призыва вихря";
   private static final String BREEZE_EGG_PRICE_KEY = "Яйцо призыва вихря";
   private static final String VILLAGER_EGG_ENABLED_KEY = "Яйцо призыва крестьянина";
   private static final String VILLAGER_EGG_PRICE_KEY = "Яйцо призыва крестьянина";
   private static final String VALUATION_INEVITABLE_SKIN_LORE = "и получаете Неизбежный скин взамен";
   private static final String INEVITABLE_SKIN_ENABLED_KEY = "Неизбежный скин";
   private static final String INEVITABLE_SKIN_PRICE_KEY = "Неизбежный скин";
   private static final String VALUATION_DRAGON_SKIN_LORE = "и получаете Драконий скин взамен";
   private static final String DRAGON_SKIN_ENABLED_KEY = "Драконий скин";
   private static final String DRAGON_SKIN_PRICE_KEY = "Драконий скин";
   private static final String VALUATION_RESOURCE_LOCKPICK_LORE = "С Ресурсами";
   private static final String RESOURCE_LOCKPICK_ENABLED_KEY = "Отмычка к ресурсам";
   private static final String RESOURCE_LOCKPICK_PRICE_KEY = "Отмычка к ресурсам";
   private static final String VALUATION_ORB_LOCKPICK_LORE = "С Сферами";
   private static final String ORB_LOCKPICK_ENABLED_KEY = "Отмычка к сферам";
   private static final String ORB_LOCKPICK_PRICE_KEY = "Отмычка к сферам";
   private static final String VALUATION_DAMAGER_BLOCK_LORE = "Каст: Нанесение урона";
   private static final String DAMAGER_BLOCK_ENABLED_KEY = "Блок Дамагер";
   private static final String DAMAGER_BLOCK_PRICE_KEY = "Блок Дамагер";
   private static final String VALUATION_CHUNK_LOADER_BLOCK_LORE = "Прогружает чанк, в котором";
   private static final String CHUNK_LOADER_BLOCK_ENABLED_KEY = "Блок Чанкер";
   private static final String CHUNK_LOADER_BLOCK_PRICE_KEY = "Блок Чанкер";
   private static final String VALUATION_SPAWNER_PICKAXE_LORE = "Может добыть спавнер,";
   private static final String SPAWNER_PICKAXE_ENABLED_KEY = "Божье касание";
   private static final String SPAWNER_PICKAXE_PRICE_KEY = "Божье касание";
   private static final String VALUATION_BEDROCK_PICKAXE_LORE = "Может разрушить бедрок,";
   private static final String BEDROCK_PICKAXE_ENABLED_KEY = "Мощный удар";
   private static final String BEDROCK_PICKAXE_PRICE_KEY = "Мощный удар";
   private static final String VALUATION_WHITE_TNT_STRENGTH_LORE = "в 10 раз сильнее обычного";
   private static final String VALUATION_WHITE_TNT_EXCLUDED_LORE = "и способен взорвать обсидиан";
   private static final String WHITE_TNT_ENABLED_KEY = "Таер вайт";
   private static final String WHITE_TNT_PRICE_KEY = "Таер вайт";
   private static final String VALUATION_BLACK_TNT_STRENGTH_LORE = "в 10 раз сильнее обычного";
   private static final String VALUATION_BLACK_TNT_OBSIDIAN_LORE = "и способен взорвать обсидиан";
   private static final String BLACK_TNT_ENABLED_KEY = "Таер блэк";
   private static final String BLACK_TNT_PRICE_KEY = "Таер блэк";
   private static final String FLIGHT_MODIFIER_LORE = "Доступ к /fly";
   private static final String REPAIR_MODIFIER_LORE = "Доступ к /fix";
   private static final String ORIGINAL_ITEM_LORE = "[★] Оригинальный предмет";
   private static final String CRUSHER_MACE_POISON_LORE = "Яд III";
   private static final String CRUSHER_MACE_DETECTION_LORE = "Детекция III";
   private static final String CRUSHER_MACE_VAMPIRISM_LORE = "Вампиризм II";
   private static final long EMPTY_STACK_PRICE = Long.MAX_VALUE;
   private static final long INITIAL_UNKNOWN_PRICE = Long.MAX_VALUE;
   private static final long UNPARSED_PRICE_SENTINEL = Long.MAX_VALUE;
   private static final String LUCKY_STASH_LORE = "тайник удачи";
   private static final String CRUSHER_SWORD_EXPERIENCE_LORE = "Опытный III";
   private static final String CRUSHER_SWORD_VAMPIRISM_LORE = "Вампиризм II";
   private static final String CRUSHER_SWORD_OXIDATION_LORE = "Окисление II";
   private static final String CRUSHER_SWORD_POISON_LORE = "Яд III";
   private static final String CRUSHER_SWORD_DETECTION_LORE = "Детекция III";

   public static void tryBuyBeastOrb(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.PLAYER_HEAD && hasCachedLoreText(stack, BEAST_ORB_LORE)) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         if (listingPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Сфера Бестии " + listingPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static boolean acquirePurchasePermit() {
      permitRequestCount++;
      if (!AutoBuy.getPurchaseStopwatch().hasElapsed(purchaseDelayMillis(), true)) {
         return false;
      }

      grantedPermitCount++;

      try {
         purchaseDelayTicksBySession.put(sessionCacheKey(), randomPurchaseDelayTicks());
      } catch (Exception sessionCacheFailure) {
      }

      return true;
   }

   public static void tryBuyEmeraldOre(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.EMERALD_ORE) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         int itemCount = stack.getCount();
         if (itemCount == 0) {
            return;
         }

         long unitPrice = listingPrice / itemCount;
         if (unitPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Изумрудная руда " + unitPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyGuardianEgg(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.GUARDIAN_SPAWN_EGG) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         int itemCount = stack.getCount();
         if (itemCount == 0) {
            return;
         }

         long unitPrice = listingPrice / itemCount;
         if (unitPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Яйцо призыва стража " + unitPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyBlackTnt(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.TNT && hasCachedLoreText(stack, BLACK_TNT_STRENGTH_LORE) && hasCachedLoreText(stack, BLACK_TNT_OBSIDIAN_LORE)) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         int itemCount = stack.getCount();
         if (itemCount == 0) {
            return;
         }

         long unitPrice = listingPrice / itemCount;
         if (unitPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Таер блэк " + unitPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   private static boolean isLuckyStashItem(ItemStack stack) {
      for (String loreText : cachedLoreLines(stack)) {
         if (loreText.toLowerCase(Locale.ROOT).contains(LUCKY_STASH_LORE)) {
            return true;
         }
      }

      return false;
   }

   public static void tryBuyProtectionFiveHelmet(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.NETHERITE_HELMET) {
         if (!isLuckyStashItem(stack)) {
            ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
            if (enchantments != null) {
               if (!AutoBuy.isNoThornsEnabled() || enchantmentLevel(stack, Enchantments.THORNS) <= 0) {
                  if (enchantmentLevel(stack, Enchantments.PROTECTION) >= 5) {
                     if (enchantmentLevel(stack, Enchantments.MENDING) >= 1) {
                        tryBuyMatchedArmor(stack, slotId, priceLimit, PROTECTION_FIVE_HELMET_LOG_LABEL);
                     }
                  }
               }
            }
         }
      }
   }

   public static void tryBuyRageTalisman(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.TOTEM_OF_UNDYING && hasCachedLoreText(stack, RAGE_TALISMAN_LORE)) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         if (listingPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Талисман Ярости " + listingPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static int nextAnarchy(int currentAnarchy) {
      try {
         Object sessionKey = sessionCacheKey();
         sg.AuctionPurchaseRules.AnarchyRotation rotation = anarchyRotationsBySession.get(sessionKey);
         if (rotation == null) {
            rotation = new sg.AuctionPurchaseRules.AnarchyRotation(currentAnarchy, anarchyRotationRandom);
            anarchyRotationsBySession.put(sessionKey, rotation);
            return rotation.next(anarchyRotationRandom);
         } else {
            return rotation.next(anarchyRotationRandom);
         }
      } catch (Exception rotationFailure) {
         return -1;
      }
   }

   public static boolean hasOriginalItemLore(ItemStack stack) {
      if (!stack.has(DataComponents.LORE)) {
         return false;
      }

      ItemLore lore = stack.get(DataComponents.LORE);
      if (lore == null) {
         return false;
      }

      for (Component loreLine : lore.lines()) {
         String loreText = loreLine.getString();
         if (loreText.contains(ORIGINAL_ITEM_LORE)) {
            return true;
         }
      }

      return false;
   }

   public static String takePermitDiagnostics() {
      String diagnostics = "кандидатов=" + permitRequestCount + " пропущено троттлом=" + grantedPermitCount + " ki=" + purchaseDelayMillis() + "мс";
      permitRequestCount = 0;
      grantedPermitCount = 0;
      return diagnostics;
   }

   public static void tryBuyChaosOrb(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.PLAYER_HEAD && hasCachedLoreText(stack, CHAOS_ORB_LORE)) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         if (listingPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Сфера Хаоса " + listingPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void clearSessionAnarchyRotation() {
      anarchyRotationsBySession.remove(sessionCacheKey());
   }

   public static void tryBuyUnbreakableElytra(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.ELYTRA) {
         boolean unbreakable = stack.has(DataComponents.UNBREAKABLE);
         if (!unbreakable) {
            return;
         }

         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         int itemCount = stack.getCount();
         if (itemCount == 0) {
            return;
         }

         long unitPrice = listingPrice / itemCount;
         if (unitPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Нерушимые элитры " + unitPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuySpawnerPickaxe(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.GOLDEN_PICKAXE && hasCachedLoreText(stack, SPAWNER_PICKAXE_LORE)) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         if (listingPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Божье касание " + listingPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyCrusherHelmet(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.NETHERITE_HELMET) {
         if (!isLuckyStashItem(stack)) {
            ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
            if (enchantments != null) {
               if (!AutoBuy.isNoThornsEnabled() || enchantmentLevel(stack, Enchantments.THORNS) <= 0) {
                  if (enchantmentLevel(stack, Enchantments.RESPIRATION) >= 3) {
                     if (enchantmentLevel(stack, Enchantments.AQUA_AFFINITY) >= 1) {
                        if (enchantmentLevel(stack, Enchantments.BLAST_PROTECTION) >= 5) {
                           if (enchantmentLevel(stack, Enchantments.PROTECTION) >= 5) {
                              if (enchantmentLevel(stack, Enchantments.FIRE_PROTECTION) >= 5) {
                                 if (enchantmentLevel(stack, Enchantments.PROJECTILE_PROTECTION) >= 5) {
                                    if (enchantmentLevel(stack, Enchantments.UNBREAKING) >= 5) {
                                       if (enchantmentLevel(stack, Enchantments.MENDING) >= 1) {
                                          tryBuyMatchedArmor(stack, slotId, priceLimit, CRUSHER_HELMET_LOG_LABEL);
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static void tryBuyWitherSkeletonSkull(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.WITHER_SKELETON_SKULL) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         int itemCount = stack.getCount();
         if (itemCount == 0) {
            return;
         }

         long unitPrice = listingPrice / itemCount;
         if (unitPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Череп визер-скелета " + unitPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyCrusherSword(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.NETHERITE_SWORD) {
         if (!isLuckyStashItem(stack)) {
            ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
            if (enchantments != null) {
               if (!AutoBuy.excludeKnockbackSwords() || enchantmentLevel(stack, Enchantments.KNOCKBACK) <= 0) {
                  if (enchantmentLevel(stack, Enchantments.SHARPNESS) == 7
                     && enchantmentLevel(stack, Enchantments.SMITE) == 7
                     && enchantmentLevel(stack, Enchantments.SWEEPING_EDGE) == 3
                     && enchantmentLevel(stack, Enchantments.FIRE_ASPECT) == 2
                     && enchantmentLevel(stack, Enchantments.LOOTING) == 5
                     && enchantmentLevel(stack, Enchantments.UNBREAKING) == 5
                     && enchantmentLevel(stack, Enchantments.MENDING) == 1) {
                     ItemLore lore = stack.get(DataComponents.LORE);
                     if (lore != null) {
                        if (hasCrusherSwordLore(stack)) {
                           String description = cachedDescription(stack);
                           long listingPrice = cachedListingPrice(stack);
                           if (listingPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
                              queuePurchaseMessage("Меч Крушителя " + listingPrice);
                              if (acquirePurchasePermit()) {
                                 sendPurchaseQuickMove(slotId);
                              }

                              AutoBuy.getRefreshStopwatch().reset();
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static void tryBuyCrusherTalisman(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.TOTEM_OF_UNDYING) {
         if (isLuckyStashItem(stack)) {
            return;
         }

         if (hasCachedLoreText(stack, CRUSHER_TALISMAN_LORE)) {
            String description = cachedDescription(stack);
            long listingPrice = cachedListingPrice(stack);
            if (listingPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
               queuePurchaseMessage("Талисман Крушителя " + listingPrice);
               if (acquirePurchasePermit()) {
                  sendPurchaseQuickMove(slotId);
               }

               AutoBuy.getRefreshStopwatch().reset();
            }
         }
      }
   }

   public static void tryBuyVillagerEgg(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.VILLAGER_SPAWN_EGG) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         int itemCount = stack.getCount();
         if (itemCount == 0) {
            return;
         }

         long unitPrice = listingPrice / itemCount;
         if (unitPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Яйцо призыва крестьянина " + unitPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyNetheriteIngot(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.NETHERITE_INGOT) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         int itemCount = stack.getCount();
         if (itemCount == 0) {
            return;
         }

         long unitPrice = listingPrice / itemCount;
         if (unitPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Незеритовый слиток " + unitPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyAthenaOrb(ItemStack stack, int slotId, int priceLimit) {
      if (stack != null && !stack.isEmpty()) {
         ItemAttributeModifiers attributeModifiers = stack.get(DataComponents.ATTRIBUTE_MODIFIERS);
         if (attributeModifiers != null) {
            boolean attackSpeedMatches = false;
            boolean movementSpeedMatches = false;
            boolean attackDamageMatches = false;
            boolean healthPenaltyMatches = false;

            for (ItemAttributeModifiers.Entry entry : attributeModifiers.modifiers()) {
               Holder<Attribute> attributeHolder = entry.attribute();
               AttributeModifier modifier = entry.modifier();
               if (attributeHolder != null && modifier != null) {
                  Attribute attribute = attributeHolder.value();
                  double amount = modifier.amount();
                  if (attribute == Attributes.ATTACK_SPEED && Math.abs(amount - ATHENA_ATTACK_SPEED_BONUS) < ATHENA_ATTACK_SPEED_EPSILON) {
                     attackSpeedMatches = true;
                  }

                  if (attribute == Attributes.MOVEMENT_SPEED && Math.abs(amount - ATHENA_MOVEMENT_SPEED_BONUS) < ATHENA_MOVEMENT_SPEED_EPSILON) {
                     movementSpeedMatches = true;
                  }

                  if (attribute == Attributes.ATTACK_DAMAGE && Math.abs(amount - ATHENA_ATTACK_DAMAGE_BONUS) < ATHENA_ATTACK_DAMAGE_EPSILON) {
                     attackDamageMatches = true;
                  }

                  if (attribute == Attributes.MAX_HEALTH && Math.abs(amount + ATHENA_HEALTH_PENALTY) < ATHENA_HEALTH_EPSILON) {
                     healthPenaltyMatches = true;
                  }
               }
            }

            if (attackSpeedMatches && movementSpeedMatches && attackDamageMatches && healthPenaltyMatches) {
               String description = cachedDescription(stack);
               long listingPrice = cachedListingPrice(stack);
               if (listingPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
                  queuePurchaseMessage("Сфера Афины " + listingPrice);
                  if (acquirePurchasePermit()) {
                     sendPurchaseQuickMove(slotId);
                  }

                  AutoBuy.getRefreshStopwatch().reset();
               }
            }
         }
      }
   }

   public static int purchaseDelayMillis() {
      return purchaseDelayTicks() * 50;
   }

   public static void tryBuyProtectionFiveBoots(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.NETHERITE_BOOTS) {
         if (!isLuckyStashItem(stack)) {
            ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
            if (enchantments != null) {
               if (!AutoBuy.isNoThornsEnabled() || enchantmentLevel(stack, Enchantments.THORNS) <= 0) {
                  if (enchantmentLevel(stack, Enchantments.PROTECTION) >= 5) {
                     if (enchantmentLevel(stack, Enchantments.MENDING) >= 1) {
                        tryBuyMatchedArmor(stack, slotId, priceLimit, PROTECTION_FIVE_BOOTS_LOG_LABEL);
                     }
                  }
               }
            }
         }
      }
   }

   public static void tryBuyFreezeSnowball(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.SNOWBALL && hasCachedLoreText(stack, FREEZE_SNOWBALL_LORE)) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         int itemCount = stack.getCount();
         if (itemCount == 0) {
            return;
         }

         long unitPrice = listingPrice / itemCount;
         if (unitPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Снежок заморозка " + unitPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyBreezeEgg(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.BREEZE_SPAWN_EGG) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         int itemCount = stack.getCount();
         if (itemCount == 0) {
            return;
         }

         long unitPrice = listingPrice / itemCount;
         if (unitPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Яйцо призыва вихря " + unitPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyUndeadAltar(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.END_PORTAL_FRAME) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         int itemCount = stack.getCount();
         if (itemCount == 0) {
            return;
         }

         long unitPrice = listingPrice / itemCount;
         if (unitPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance() && hasLoreText(stack, UNDEAD_ALTAR_LORE)) {
            queuePurchaseMessage("Алтарь Нежити " + unitPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyBedrockPickaxe(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.GOLDEN_PICKAXE && hasCachedLoreText(stack, BEDROCK_PICKAXE_LORE)) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         if (listingPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Мощный удар " + listingPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyRagePotion(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.SPLASH_POTION) {
         PotionContents potionContents = stack.get(DataComponents.POTION_CONTENTS);
         if (potionContents != null) {
            boolean strengthFive = false;
            boolean slownessFour = false;

            for (MobEffectInstance effectInstance : potionContents.customEffects()) {
               MobEffect effect = effectInstance.getEffect().value();
               if (effect == MobEffects.DAMAGE_BOOST.value() && effectInstance.getAmplifier() >= 4) {
                  strengthFive = true;
               }

               if (effect == MobEffects.MOVEMENT_SLOWDOWN.value() && effectInstance.getAmplifier() >= 3) {
                  slownessFour = true;
               }
            }

            if (strengthFive && slownessFour) {
               String description = cachedDescription(stack);
               if (description != null) {
                  long listingPrice = cachedListingPrice(stack);
                  if (listingPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
                     queuePurchaseMessage("Зелье гнева " + listingPrice);
                     if (acquirePurchasePermit()) {
                        sendPurchaseQuickMove(slotId);
                     }

                     AutoBuy.getRefreshStopwatch().reset();
                  }
               }
            }
         }
      }
   }

   public static void tryBuyDragonHead(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.DRAGON_HEAD) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         int itemCount = stack.getCount();
         if (itemCount == 0) {
            return;
         }

         long unitPrice = listingPrice / itemCount;
         if (unitPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Голова дракона " + unitPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyAresOrb(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.PLAYER_HEAD && hasCachedLoreText(stack, ARES_ORB_LORE)) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         if (listingPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Сфера Ареса " + listingPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyValuableBundle(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.BUNDLE
         || stack.getItem() == Items.BLACK_BUNDLE
         || stack.getItem() == Items.BLUE_BUNDLE
         || stack.getItem() == Items.BROWN_BUNDLE
         || stack.getItem() == Items.CYAN_BUNDLE
         || stack.getItem() == Items.GRAY_BUNDLE
         || stack.getItem() == Items.GREEN_BUNDLE
         || stack.getItem() == Items.LIGHT_BLUE_BUNDLE
         || stack.getItem() == Items.LIGHT_GRAY_BUNDLE
         || stack.getItem() == Items.LIME_BUNDLE
         || stack.getItem() == Items.MAGENTA_BUNDLE
         || stack.getItem() == Items.ORANGE_BUNDLE
         || stack.getItem() == Items.PINK_BUNDLE
         || stack.getItem() == Items.PURPLE_BUNDLE
         || stack.getItem() == Items.RED_BUNDLE
         || stack.getItem() == Items.WHITE_BUNDLE
         || stack.getItem() == Items.YELLOW_BUNDLE) {
         BundleContents bundleContents = stack.get(DataComponents.BUNDLE_CONTENTS);
         if (bundleContents != null) {
            String description = cachedDescription(stack);
            long listingPrice = cachedListingPrice(stack);
            long containedValueTotal = 0L;

            for (ItemStack containedStack : bundleContents.items()) {
               if (containedStack != null && !containedStack.isEmpty()) {
                  long configuredUnitPrice = configuredUnitValue(containedStack);
                  int containedCount = containedStack.getCount();
                  long containedValue = configuredUnitPrice * containedCount;
                  if (containedCount > 0 && configuredUnitPrice > 0L) {
                     containedValueTotal += containedValue;
                  }
               }
            }

            if (containedValueTotal > listingPrice
               && listingPrice <= priceLimit
               && listingPrice <= AutoBuy.getCurrentBalance()) {
               queuePurchaseMessage("Мешок " + listingPrice);
               if (acquirePurchasePermit()) {
                  sendPurchaseQuickMove(slotId);
               }

               AutoBuy.getRefreshStopwatch().reset();
            }
         }
      }
   }

   private static int purchaseDelayTicks() {
      try {
         return purchaseDelayTicksBySession.computeIfAbsent(sessionCacheKey(), sessionKey -> randomPurchaseDelayTicks());
      } catch (Exception sessionFailure) {
         return 1;
      }
   }

   public static void tryBuyChunkLoaderBlock(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.STRUCTURE_BLOCK && hasCachedLoreText(stack, CHUNK_LOADER_BLOCK_LORE)) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         if (listingPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Блок Чанкер " + listingPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyProtectionFourLeggings(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.NETHERITE_LEGGINGS) {
         if (!isLuckyStashItem(stack)) {
            ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
            if (enchantments != null) {
               if (!AutoBuy.isNoThornsEnabled() || enchantmentLevel(stack, Enchantments.THORNS) <= 0) {
                  if (enchantmentLevel(stack, Enchantments.PROTECTION) == 4) {
                     if (enchantmentLevel(stack, Enchantments.MENDING) >= 1) {
                        tryBuyMatchedArmor(stack, slotId, priceLimit, PROTECTION_FOUR_LEGGINGS_LOG_LABEL);
                     }
                  }
               }
            }
         }
      }
   }

   public static void tryBuyRegionBlock(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.CHAIN_COMMAND_BLOCK) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         int itemCount = stack.getCount();
         if (itemCount == 0) {
            return;
         }

         long unitPrice = listingPrice / itemCount;
         if (unitPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Регион 25x25 " + unitPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyEnchantedGoldenApple(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.ENCHANTED_GOLDEN_APPLE) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         int itemCount = stack.getCount();
         if (itemCount == 0) {
            return;
         }

         long unitPrice = listingPrice / itemCount;
         if (unitPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Зачарованное золотое яб " + unitPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyErisOrb(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.PLAYER_HEAD && hasCachedLoreText(stack, ERIS_ORB_LORE)) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         if (listingPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Сфера Эрида " + listingPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyPaladinPotion(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.SPLASH_POTION) {
         PotionContents potionContents = stack.get(DataComponents.POTION_CONTENTS);
         if (potionContents != null) {
            boolean resistance = false;
            boolean fireResistance = false;
            boolean healthBoostThree = false;
            boolean invisibility = false;

            for (MobEffectInstance effectInstance : potionContents.customEffects()) {
               MobEffect effect = effectInstance.getEffect().value();
               if (effect == MobEffects.DAMAGE_RESISTANCE.value()) {
                  resistance = true;
               }

               if (effect == MobEffects.FIRE_RESISTANCE.value()) {
                  fireResistance = true;
               }

               if (effect == MobEffects.HEALTH_BOOST.value() && effectInstance.getAmplifier() >= 2) {
                  healthBoostThree = true;
               }

               if (effect == MobEffects.INVISIBILITY.value()) {
                  invisibility = true;
               }
            }

            if (resistance && fireResistance && healthBoostThree && invisibility) {
               String description = cachedDescription(stack);
               if (description != null) {
                  long listingPrice = cachedListingPrice(stack);
                  if (listingPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
                     queuePurchaseMessage("Зелье Палладина " + listingPrice);
                     if (acquirePurchasePermit()) {
                        sendPurchaseQuickMove(slotId);
                     }

                     AutoBuy.getRefreshStopwatch().reset();
                  }
               }
            }
         }
      }
   }

   public static void tryBuyPiglinHead(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.PIGLIN_HEAD) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         int itemCount = stack.getCount();
         if (itemCount == 0) {
            return;
         }

         long unitPrice = listingPrice / itemCount;
         if (unitPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Голова пиглина " + unitPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyCrusherLeggings(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.NETHERITE_LEGGINGS) {
         if (!isLuckyStashItem(stack)) {
            ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
            if (enchantments != null) {
               if (!AutoBuy.isNoThornsEnabled() || enchantmentLevel(stack, Enchantments.THORNS) <= 0) {
                  if (enchantmentLevel(stack, Enchantments.BLAST_PROTECTION) >= 5) {
                     if (enchantmentLevel(stack, Enchantments.PROTECTION) >= 5) {
                        if (enchantmentLevel(stack, Enchantments.FIRE_PROTECTION) >= 5) {
                           if (enchantmentLevel(stack, Enchantments.PROJECTILE_PROTECTION) >= 5) {
                              if (enchantmentLevel(stack, Enchantments.UNBREAKING) >= 5) {
                                 if (enchantmentLevel(stack, Enchantments.MENDING) >= 1) {
                                    tryBuyMatchedArmor(stack, slotId, priceLimit, CRUSHER_LEGGINGS_LOG_LABEL);
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static void tryBuyValuableShulkerBox(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.SHULKER_BOX
         || stack.getItem() == Items.BLACK_SHULKER_BOX
         || stack.getItem() == Items.BLUE_SHULKER_BOX
         || stack.getItem() == Items.BROWN_SHULKER_BOX
         || stack.getItem() == Items.CYAN_SHULKER_BOX
         || stack.getItem() == Items.GRAY_SHULKER_BOX
         || stack.getItem() == Items.GREEN_SHULKER_BOX
         || stack.getItem() == Items.LIGHT_BLUE_SHULKER_BOX
         || stack.getItem() == Items.LIGHT_GRAY_SHULKER_BOX
         || stack.getItem() == Items.LIME_SHULKER_BOX
         || stack.getItem() == Items.MAGENTA_SHULKER_BOX
         || stack.getItem() == Items.ORANGE_SHULKER_BOX
         || stack.getItem() == Items.PINK_SHULKER_BOX
         || stack.getItem() == Items.PURPLE_SHULKER_BOX
         || stack.getItem() == Items.RED_SHULKER_BOX
         || stack.getItem() == Items.WHITE_SHULKER_BOX
         || stack.getItem() == Items.YELLOW_SHULKER_BOX) {
         ItemContainerContents containerContents = stack.get(DataComponents.CONTAINER);
         if (containerContents != null) {
            String description = cachedDescription(stack);
            long listingPrice = cachedListingPrice(stack);
            long containedValueTotal = 0L;

            for (ItemStack containedStack : containerContents.stream().toList()) {
               if (containedStack != null && !containedStack.isEmpty()) {
                  long configuredUnitPrice = configuredUnitValue(containedStack);
                  int containedCount = containedStack.getCount();
                  long containedValue = configuredUnitPrice * containedCount;
                  if (configuredUnitPrice > 0L) {
                  }

                  if (containedCount > 0 && configuredUnitPrice > 0L) {
                     containedValueTotal += containedValue;
                  }
               }
            }

            if (containedValueTotal > listingPrice
               && listingPrice <= priceLimit
               && listingPrice <= AutoBuy.getCurrentBalance()) {
               queuePurchaseMessage("Шалкер " + listingPrice);
               if (acquirePurchasePermit()) {
                  sendPurchaseQuickMove(slotId);
               }

               AutoBuy.getRefreshStopwatch().reset();
            }
         }
      }
   }

   public static void tryBuyOrdinaryMystery(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.CAMPFIRE && hasCachedLoreText(stack, ORDINARY_MYSTERY_LORE)) {
         String description = cachedDescription(stack);
         if (description.contains(ORDINARY_MYSTERY_TIER)) {
            long listingPrice = cachedListingPrice(stack);
            if (listingPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
               queuePurchaseMessage("Обычный мист " + listingPrice);
               if (acquirePurchasePermit()) {
                  sendPurchaseQuickMove(slotId);
               }

               AutoBuy.getRefreshStopwatch().reset();
            }
         }
      }
   }

   public static void tryBuyDamagerBlock(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.JIGSAW && hasCachedLoreText(stack, DAMAGER_BLOCK_LORE)) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         if (listingPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Блок Дамагер " + listingPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyPrivilegeCaseKey(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.TRIAL_KEY && hasCachedLoreText(stack, PRIVILEGE_CASE_KEY_LORE)) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         if (listingPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Ключ от кейса с Привилег " + listingPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static boolean hasCrusherSwordLore(ItemStack stack) {
      ItemLore lore = stack.get(DataComponents.LORE);
      if (lore == null) {
         return false;
      }

      int matchedLines = 0;

      for (Component loreLine : lore.lines()) {
         String loreText = loreLine.getString();
         if (CRUSHER_SWORD_LORE_LINES.contains(loreText)) {
            if (++matchedLines == CRUSHER_SWORD_LORE_LINES.size()) {
               return true;
            }
         }
      }

      return false;
   }

   public static void tryBuyTrap(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.NETHERITE_SCRAP && hasCachedLoreText(stack, TRAP_LORE)) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         int itemCount = stack.getCount();
         if (itemCount == 0) {
            return;
         }

         long unitPrice = listingPrice / itemCount;
         if (unitPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Трапка " + unitPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuySpawner(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.SPAWNER) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         int itemCount = stack.getCount();
         if (itemCount == 0) {
            return;
         }

         long unitPrice = listingPrice / itemCount;
         if (unitPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Рассадник монстров " + unitPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyBeacon(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.BEACON) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         int itemCount = stack.getCount();
         if (itemCount == 0) {
            return;
         }

         long unitPrice = listingPrice / itemCount;
         if (unitPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Маяк " + unitPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   private static Object sessionCacheKey() {
      try {
         return BotSessionManager.getInstance().getCurrentOwnerKey();
      } catch (Throwable sessionFailure) {
         return sg.AuctionPurchaseRules.class;
      }
   }

   private static String[] cachedLoreLines(ItemStack stack) {
      if (cachedLoreStack == stack) {
         return cachedLoreLines;
      }

      ItemLore lore = stack.get(DataComponents.LORE);
      String[] loreLines;
      if (lore == null) {
         loreLines = EMPTY_LORE_LINES;
      } else {
         List<Component> components = lore.lines();
         loreLines = new String[components.size()];

         for (int lineIndex = 0; lineIndex < loreLines.length; lineIndex++) {
            loreLines[lineIndex] = components.get(lineIndex).getString();
         }
      }

      cachedLoreStack = stack;
      cachedLoreLines = loreLines;
      return loreLines;
   }

   public static void tryBuyFlightModifier(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.FEATHER && hasCachedLoreText(stack, FLIGHT_MODIFIER_LORE)) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         int itemCount = stack.getCount();
         if (itemCount == 0) {
            return;
         }

         long unitPrice = listingPrice / itemCount;
         if (unitPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Модификатор полёта " + unitPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyZombieVillagerEgg(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.ZOMBIE_VILLAGER_SPAWN_EGG) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         int itemCount = stack.getCount();
         if (itemCount == 0) {
            return;
         }

         long unitPrice = listingPrice / itemCount;
         if (unitPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Яйцо призыва зомби-крестьянина " + unitPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyTokenCaseKey(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.TRIAL_KEY && hasCachedLoreText(stack, TOKEN_CASE_KEY_LORE)) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         if (listingPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Ключ от кейса с Токенами " + listingPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyInevitableSkin(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.PAPER && hasCachedLoreText(stack, INEVITABLE_SKIN_LORE)) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         int itemCount = stack.getCount();
         if (itemCount == 0) {
            return;
         }

         long unitPrice = listingPrice / itemCount;
         if (unitPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Неизбежный скин " + listingPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyCrusherTrident(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.TRIDENT) {
         if (!isLuckyStashItem(stack)) {
            ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
            if (enchantments != null) {
               int impalingLevel = enchantmentLevel(stack, Enchantments.IMPALING);
               int unbreakingLevel = enchantmentLevel(stack, Enchantments.UNBREAKING);
               int loyaltyLevel = enchantmentLevel(stack, Enchantments.LOYALTY);
               int mendingLevel = enchantmentLevel(stack, Enchantments.MENDING);
               int channelingLevel = enchantmentLevel(stack, Enchantments.CHANNELING);
               int fireAspectLevel = enchantmentLevel(stack, Enchantments.FIRE_ASPECT);
               int sharpnessLevel = enchantmentLevel(stack, Enchantments.SHARPNESS);
               boolean matchingEnchantments = impalingLevel >= 5
                  && unbreakingLevel >= 5
                  && loyaltyLevel >= 3
                  && mendingLevel >= 1
                  && channelingLevel >= 1
                  && fireAspectLevel >= 2
                  && sharpnessLevel >= 7;
               if (matchingEnchantments) {
                  String description = cachedDescription(stack);
                  if (description != null) {
                     boolean matchingCustomEnchantments = description.contains(CRUSHER_TRIDENT_POISON_LORE)
                        && description.contains(CRUSHER_TRIDENT_DETECTION_LORE)
                        && description.contains(CRUSHER_TRIDENT_SCOUT_LORE)
                        && description.contains(CRUSHER_TRIDENT_EXPERIENCE_LORE)
                        && description.contains(CRUSHER_TRIDENT_VAMPIRISM_LORE)
                        && description.contains(CRUSHER_TRIDENT_STUPOR_LORE)
                        && description.contains(CRUSHER_TRIDENT_ATTRACTION_LORE)
                        && description.contains(CRUSHER_TRIDENT_OXIDATION_LORE)
                        && description.contains(CRUSHER_TRIDENT_RETURN_LORE)
                        && description.contains(CRUSHER_TRIDENT_DEMOLITION_LORE);
                     if (matchingCustomEnchantments) {
                        long listingPrice = cachedListingPrice(stack);
                        if (listingPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
                           queuePurchaseMessage("Трезубец Крушителя " + listingPrice);
                           if (acquirePurchasePermit()) {
                              sendPurchaseQuickMove(slotId);
                           }

                           AutoBuy.getRefreshStopwatch().reset();
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static void tryBuyCrusherChestplate(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.NETHERITE_CHESTPLATE) {
         if (!isLuckyStashItem(stack)) {
            ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
            if (enchantments != null) {
               if (!AutoBuy.isNoThornsEnabled() || enchantmentLevel(stack, Enchantments.THORNS) <= 0) {
                  if (enchantmentLevel(stack, Enchantments.UNBREAKING) >= 5) {
                     if (enchantmentLevel(stack, Enchantments.PROJECTILE_PROTECTION) >= 5) {
                        if (enchantmentLevel(stack, Enchantments.BLAST_PROTECTION) >= 5) {
                           if (enchantmentLevel(stack, Enchantments.PROTECTION) >= 5) {
                              if (enchantmentLevel(stack, Enchantments.MENDING) >= 1) {
                                 if (enchantmentLevel(stack, Enchantments.FIRE_PROTECTION) >= 5) {
                                    tryBuyMatchedArmor(stack, slotId, priceLimit, CRUSHER_CHESTPLATE_LOG_LABEL);
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   static void recordConfirmedPurchase() {
      confirmedPurchaseCount++;
   }

   public static void tryBuyNetheriteSword(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.NETHERITE_SWORD) {
         ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
         if (enchantments == null) {
            return;
         }

         if (AutoBuy.excludeKnockbackSwords() && enchantmentLevel(stack, Enchantments.KNOCKBACK) > 0) {
            return;
         }

         if (enchantmentLevel(stack, Enchantments.SHARPNESS) != 7) {
            return;
         }

         ItemLore lore = stack.get(DataComponents.LORE);
         if (lore == null) {
            return;
         }

         if (hasCrusherSwordLore(stack)) {
            return;
         }

         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         int itemCount = stack.getCount();
         if (itemCount == 0) {
            return;
         }

         if (listingPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Незеритовый меч " + listingPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyAncientDebris(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.ANCIENT_DEBRIS) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         int itemCount = stack.getCount();
         if (itemCount == 0) {
            return;
         }

         long unitPrice = listingPrice / itemCount;
         if (unitPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Древние обломки " + unitPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyLegendaryMystery(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.SOUL_CAMPFIRE
         && !stack.getDisplayName().getString().contains(LEGENDARY_MYSTERY_EXCLUDED_DISPLAY_TEXT)
         && hasCachedLoreText(stack, LEGENDARY_MYSTERY_LORE)) {
         String description = cachedDescription(stack);
         if (description.contains(LEGENDARY_MYSTERY_TIER)) {
            long listingPrice = cachedListingPrice(stack);
            if (listingPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
               queuePurchaseMessage("Легендарный мист " + listingPrice);
               if (acquirePurchasePermit()) {
                  sendPurchaseQuickMove(slotId);
               }

               AutoBuy.getRefreshStopwatch().reset();
            }
         }
      }
   }

   public static void tryBuyProtectionFourChestplate(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.NETHERITE_CHESTPLATE) {
         if (!isLuckyStashItem(stack)) {
            ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
            if (enchantments != null) {
               if (!AutoBuy.isNoThornsEnabled() || enchantmentLevel(stack, Enchantments.THORNS) <= 0) {
                  if (enchantmentLevel(stack, Enchantments.PROTECTION) == 4) {
                     if (enchantmentLevel(stack, Enchantments.MENDING) >= 1) {
                        tryBuyMatchedArmor(stack, slotId, priceLimit, PROTECTION_FOUR_CHESTPLATE_LOG_LABEL);
                     }
                  }
               }
            }
         }
      }
   }

   public static int enchantmentLevel(ItemStack stack, ResourceKey<Enchantment> enchantmentKey) {
      if (stack != null && mc.level != null) {
         ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
         if (enchantments == null) {
            return 0;
         }

         Registry<Enchantment> enchantmentsRegistry = mc.level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
         return enchantments.getLevel(enchantmentsRegistry.getOrThrow(enchantmentKey));
      } else {
         return 0;
      }
   }

   public static void tryBuyCursedSoul(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.SOUL_LANTERN && hasCachedLoreText(stack, CURSED_SOUL_LORE)) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         int itemCount = stack.getCount();
         if (itemCount == 0) {
            return;
         }

         long unitPrice = listingPrice / itemCount;
         if (unitPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Проклятая душа " + unitPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyCrusherBoots(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.NETHERITE_BOOTS) {
         if (!isLuckyStashItem(stack)) {
            ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
            if (enchantments != null) {
               if (!AutoBuy.isNoThornsEnabled() || enchantmentLevel(stack, Enchantments.THORNS) <= 0) {
                  if (enchantmentLevel(stack, Enchantments.BLAST_PROTECTION) >= 5) {
                     if (enchantmentLevel(stack, Enchantments.PROTECTION) >= 5) {
                        if (enchantmentLevel(stack, Enchantments.FEATHER_FALLING) >= 4) {
                           if (enchantmentLevel(stack, Enchantments.FIRE_PROTECTION) >= 5) {
                              if (enchantmentLevel(stack, Enchantments.UNBREAKING) >= 5) {
                                 if (enchantmentLevel(stack, Enchantments.PROJECTILE_PROTECTION) >= 5) {
                                    if (enchantmentLevel(stack, Enchantments.SOUL_SPEED) >= 3) {
                                       if (enchantmentLevel(stack, Enchantments.MENDING) >= 1) {
                                          if (enchantmentLevel(stack, Enchantments.DEPTH_STRIDER) >= 3) {
                                             tryBuyMatchedArmor(stack, slotId, priceLimit, CRUSHER_BOOTS_LOG_LABEL);
                                          }
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static void tryBuyHolyWaterPotion(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.SPLASH_POTION) {
         PotionContents potionContents = stack.get(DataComponents.POTION_CONTENTS);
         if (potionContents != null) {
            boolean regenerationTwo = false;
            boolean invisibilityTwo = false;
            boolean harmTwo = false;

            for (MobEffectInstance effectInstance : potionContents.customEffects()) {
               MobEffect effect = effectInstance.getEffect().value();
               if (effect == MobEffects.REGENERATION.value() && effectInstance.getAmplifier() >= 1) {
                  regenerationTwo = true;
               }

               if (effect == MobEffects.INVISIBILITY.value() && effectInstance.getAmplifier() >= 1) {
                  invisibilityTwo = true;
               }

               if (effect == MobEffects.HARM.value() && effectInstance.getAmplifier() >= 1) {
                  harmTwo = true;
               }
            }

            if (regenerationTwo && invisibilityTwo && harmTwo) {
               String description = cachedDescription(stack);
               if (description != null) {
                  long listingPrice = cachedListingPrice(stack);
                  if (listingPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
                     queuePurchaseMessage("Святая вода " + listingPrice);
                     if (acquirePurchasePermit()) {
                        sendPurchaseQuickMove(slotId);
                     }

                     AutoBuy.getRefreshStopwatch().reset();
                  }
               }
            }
         }
      }
   }

   public static void tryBuySleepPotion(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.SPLASH_POTION) {
         PotionContents potionContents = stack.get(DataComponents.POTION_CONTENTS);
         if (potionContents != null) {
            boolean weaknessTwo = false;
            boolean miningFatigueTwo = false;
            boolean witherThree = false;
            boolean blindness = false;

            for (MobEffectInstance effectInstance : potionContents.customEffects()) {
               MobEffect effect = effectInstance.getEffect().value();
               if (effect == MobEffects.WEAKNESS.value() && effectInstance.getAmplifier() >= 1) {
                  weaknessTwo = true;
               }

               if (effect == MobEffects.DIG_SLOWDOWN.value() && effectInstance.getAmplifier() >= 1) {
                  miningFatigueTwo = true;
               }

               if (effect == MobEffects.WITHER.value() && effectInstance.getAmplifier() >= 2) {
                  witherThree = true;
               }

               if (effect == MobEffects.BLINDNESS.value()) {
                  blindness = true;
               }
            }

            if (weaknessTwo && miningFatigueTwo && witherThree && blindness) {
               String description = cachedDescription(stack);
               if (description != null) {
                  long listingPrice = cachedListingPrice(stack);
                  if (listingPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
                     queuePurchaseMessage("Снотворное " + listingPrice);
                     if (acquirePurchasePermit()) {
                        sendPurchaseQuickMove(slotId);
                     }

                     AutoBuy.getRefreshStopwatch().reset();
                  }
               }
            }
         }
      }
   }

   public static void tryBuyAirdrop(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.REDSTONE_TORCH && hasCachedLoreText(stack, AIRDROP_LORE)) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         int itemCount = stack.getCount();
         if (itemCount == 0) {
            return;
         }

         long unitPrice = listingPrice / itemCount;
         if (unitPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("АирДроп " + unitPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyProtectionFiveChestplate(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.NETHERITE_CHESTPLATE) {
         if (!isLuckyStashItem(stack)) {
            ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
            if (enchantments != null) {
               if (!AutoBuy.isNoThornsEnabled() || enchantmentLevel(stack, Enchantments.THORNS) <= 0) {
                  if (enchantmentLevel(stack, Enchantments.PROTECTION) >= 5) {
                     if (enchantmentLevel(stack, Enchantments.MENDING) >= 1) {
                        tryBuyMatchedArmor(stack, slotId, priceLimit, PROTECTION_FIVE_CHESTPLATE_LOG_LABEL);
                     }
                  }
               }
            }
         }
      }
   }

   public static void tryBuyCrusherPickaxe(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.NETHERITE_PICKAXE) {
         if (!isLuckyStashItem(stack)) {
            ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
            if (enchantments != null) {
               int efficiencyLevel = enchantmentLevel(stack, Enchantments.EFFICIENCY);
               int fortuneLevel = enchantmentLevel(stack, Enchantments.FORTUNE);
               int unbreakingLevel = enchantmentLevel(stack, Enchantments.UNBREAKING);
               int mendingLevel = enchantmentLevel(stack, Enchantments.MENDING);
               boolean matchingEnchantments = efficiencyLevel >= 10
                  && fortuneLevel >= 5
                  && unbreakingLevel >= 5
                  && mendingLevel >= 1;
               if (matchingEnchantments) {
                  String description = cachedDescription(stack);
                  if (description != null) {
                     boolean matchingCustomEnchantments = description.contains(CRUSHER_PICKAXE_BULLDOZER_LORE)
                        && description.contains(CRUSHER_PICKAXE_EXPERIENCE_LORE)
                        && description.contains(CRUSHER_PICKAXE_MAGNET_LORE)
                        && description.contains(CRUSHER_PICKAXE_AUTO_SMELT_LORE)
                        && description.contains(CRUSHER_PICKAXE_WEB_LORE)
                        && description.contains(CRUSHER_PICKAXE_PINGER_LORE);
                     if (matchingCustomEnchantments) {
                        long listingPrice = cachedListingPrice(stack);
                        if (listingPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
                           queuePurchaseMessage("Кирка Крушителя " + listingPrice);
                           if (acquirePurchasePermit()) {
                              sendPurchaseQuickMove(slotId);
                           }

                           AutoBuy.getRefreshStopwatch().reset();
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static void queuePurchaseMessage(Object message) {
      long nowMillis = System.currentTimeMillis();

      while (!pendingPurchaseMessages.isEmpty() && nowMillis - (Long)pendingPurchaseMessages.peekFirst()[1] > PURCHASE_MESSAGE_ENQUEUE_TTL_MILLIS) {
         pendingPurchaseMessages.removeFirst();
      }

      if (pendingPurchaseMessages.size() >= 8) {
         pendingPurchaseMessages.removeFirst();
      }

      pendingPurchaseMessages.addLast(new Object[]{String.valueOf(message), nowMillis});
   }

   public static String takePurchaseDiagnostics() {
      String diagnostics = "куплено " + confirmedPurchaseCount + " из " + purchaseAttemptCount + " попыток";
      confirmedPurchaseCount = 0;
      purchaseAttemptCount = 0;
      return diagnostics;
   }

   public static void tryBuyWhirlwindTalisman(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.TOTEM_OF_UNDYING && hasCachedLoreText(stack, WHIRLWIND_TALISMAN_LORE)) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         if (listingPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Талисман Вихря " + listingPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   private static void tryBuyMatchedArmor(ItemStack stack, int slotId, int priceLimit, String logLabel) {
      String description = cachedDescription(stack);
      long listingPrice = cachedListingPrice(stack);
      if (listingPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
         queuePurchaseMessage(logLabel + " " + listingPrice);
         if (acquirePurchasePermit()) {
            sendPurchaseQuickMove(slotId);
         }

         AutoBuy.getRefreshStopwatch().reset();
      }
   }

   public static boolean hasLoreText(ItemStack stack, String text) {
      ItemLore lore = stack.get(DataComponents.LORE);
      if (lore == null) {
         return false;
      }

      for (Component loreLine : lore.lines()) {
         if (loreLine.getString().contains(text)) {
            return true;
         }
      }

      return false;
   }

   public static void tryBuyOminousKey(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.OMINOUS_TRIAL_KEY) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         int itemCount = stack.getCount();
         if (itemCount == 0) {
            return;
         }

         long unitPrice = listingPrice / itemCount;
         if (unitPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Зловещий ключ " + unitPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static String cachedDescription(ItemStack stack) {
      if (stack != null && !stack.isEmpty()) {
         String cachedText = descriptionCache.get(stack);
         if (cachedText != null) {
            return cachedText;
         }

         if (descriptionCache.size() > 512) {
            descriptionCache.clear();
         }

         String description = BritvaClient.getStackComponentsText(stack);
         descriptionCache.put(stack, description);
         return description;
      } else {
         return "";
      }
   }

   private static int randomPurchaseDelayTicks() {
      int roll = purchaseDelayRandom.nextInt(100);
      if (roll < 20) {
         return 3;
      } else {
         return roll < 50 ? 2 : 1;
      }
   }

   public static void tryBuyProtectionFiveLeggings(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.NETHERITE_LEGGINGS) {
         if (!isLuckyStashItem(stack)) {
            ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
            if (enchantments != null) {
               if (!AutoBuy.isNoThornsEnabled() || enchantmentLevel(stack, Enchantments.THORNS) <= 0) {
                  if (enchantmentLevel(stack, Enchantments.PROTECTION) >= 5) {
                     if (enchantmentLevel(stack, Enchantments.MENDING) >= 1) {
                        tryBuyMatchedArmor(stack, slotId, priceLimit, PROTECTION_FIVE_LEGGINGS_LOG_LABEL);
                     }
                  }
               }
            }
         }
      }
   }

   public static void tryBuySatyrOrb(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.PLAYER_HEAD && hasCachedLoreText(stack, SATYR_ORB_LORE)) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         if (listingPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Сфера Сатира " + listingPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyProtectionFourBoots(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.NETHERITE_BOOTS) {
         if (!isLuckyStashItem(stack)) {
            ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
            if (enchantments != null) {
               if (!AutoBuy.isNoThornsEnabled() || enchantmentLevel(stack, Enchantments.THORNS) <= 0) {
                  if (enchantmentLevel(stack, Enchantments.PROTECTION) == 4) {
                     if (enchantmentLevel(stack, Enchantments.MENDING) >= 1) {
                        tryBuyMatchedArmor(stack, slotId, priceLimit, PROTECTION_FOUR_BOOTS_LOG_LABEL);
                     }
                  }
               }
            }
         }
      }
   }

   public static void tryBuySilver(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.IRON_NUGGET && hasCachedLoreText(stack, SILVER_LORE)) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         int itemCount = stack.getCount();
         if (itemCount == 0) {
            return;
         }

         long unitPrice = listingPrice / itemCount;
         if (unitPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Серебро " + unitPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyWhiteTnt(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.TNT && hasCachedLoreText(stack, WHITE_TNT_STRENGTH_LORE) && !hasCachedLoreText(stack, WHITE_TNT_EXCLUDED_LORE)) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         int itemCount = stack.getCount();
         if (itemCount == 0) {
            return;
         }

         long unitPrice = listingPrice / itemCount;
         if (unitPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Таер вайт " + unitPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyPunisherTalisman(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.TOTEM_OF_UNDYING && hasCachedLoreText(stack, PUNISHER_TALISMAN_LORE)) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         if (listingPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Талисман Карателя " + listingPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyWardenEgg(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.WARDEN_SPAWN_EGG) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         int itemCount = stack.getCount();
         if (itemCount == 0) {
            return;
         }

         long unitPrice = listingPrice / itemCount;
         if (unitPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Яйцо призыва хранителя " + unitPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyResourceLockpick(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.TRIPWIRE_HOOK && hasCachedLoreText(stack, RESOURCE_LOCKPICK_LORE)) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         int itemCount = stack.getCount();
         if (itemCount == 0) {
            return;
         }

         long unitPrice = listingPrice / itemCount;
         if (unitPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Отмычка к ресурсам " + unitPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyRepairModifier(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.AMETHYST_SHARD && hasCachedLoreText(stack, REPAIR_MODIFIER_LORE)) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         int itemCount = stack.getCount();
         if (itemCount == 0) {
            return;
         }

         long unitPrice = listingPrice / itemCount;
         if (unitPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Модификатор починки " + unitPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   private static long configuredUnitValue(ItemStack stack) {
      long unmatchedValue = 0L;
      if (stack.getItem() == Items.FEATHER && hasCachedLoreText(stack, VALUATION_FLIGHT_MODIFIER_LORE) && sg.AutoBuyItemSettings.get().isEnabled(FLIGHT_MODIFIER_ENABLED_KEY)) {
         return sg.AutoBuyItemSettings.getPrice(FLIGHT_MODIFIER_PRICE_KEY);
      }

      if (stack.getItem() == Items.AMETHYST_SHARD && hasCachedLoreText(stack, VALUATION_REPAIR_MODIFIER_LORE) && sg.AutoBuyItemSettings.get().isEnabled(REPAIR_MODIFIER_ENABLED_KEY)) {
         return sg.AutoBuyItemSettings.getPrice(REPAIR_MODIFIER_PRICE_KEY);
      }

      if (stack.getItem() == Items.REDSTONE_TORCH && hasCachedLoreText(stack, VALUATION_AIRDROP_LORE) && sg.AutoBuyItemSettings.get().isEnabled(AIRDROP_ENABLED_KEY)) {
         return sg.AutoBuyItemSettings.getPrice(AIRDROP_PRICE_KEY);
      }

      if (stack.getItem() == Items.ENCHANTED_GOLDEN_APPLE && sg.AutoBuyItemSettings.get().isEnabled(ENCHANTED_GOLDEN_APPLE_ENABLED_KEY)) {
         return sg.AutoBuyItemSettings.getPrice(ENCHANTED_GOLDEN_APPLE_PRICE_KEY);
      }

      if (stack.getItem() == Items.GOLDEN_APPLE && !hasCachedLoreText(stack, VALUATION_GOLDEN_APPLE_EXCLUDED_HEAL_LORE) && sg.AutoBuyItemSettings.get().isEnabled(GOLDEN_APPLE_ENABLED_KEY)) {
         return sg.AutoBuyItemSettings.getPrice(GOLDEN_APPLE_PRICE_KEY);
      }

      if (stack.getItem() == Items.PLAYER_HEAD) {
         if (hasCachedLoreText(stack, VALUATION_ARES_ORB_LORE) && sg.AutoBuyItemSettings.get().isEnabled(ARES_ORB_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(ARES_ORB_PRICE_KEY);
         }

         if (hasCachedLoreText(stack, VALUATION_BEAST_ORB_LORE) && sg.AutoBuyItemSettings.get().isEnabled(BEAST_ORB_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(BEAST_ORB_PRICE_KEY);
         }

         if (hasCachedLoreText(stack, VALUATION_ERIS_ORB_LORE) && sg.AutoBuyItemSettings.get().isEnabled(ERIS_ORB_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(ERIS_ORB_PRICE_KEY);
         }

         if (hasCachedLoreText(stack, VALUATION_HYDRA_ORB_LORE) && sg.AutoBuyItemSettings.get().isEnabled(HYDRA_ORB_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(HYDRA_ORB_PRICE_KEY);
         }

         if (hasCachedLoreText(stack, VALUATION_ICARUS_ORB_LORE) && sg.AutoBuyItemSettings.get().isEnabled(ICARUS_ORB_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(ICARUS_ORB_PRICE_KEY);
         }

         if (hasCachedLoreText(stack, VALUATION_SATYR_ORB_LORE) && sg.AutoBuyItemSettings.get().isEnabled(SATYR_ORB_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(SATYR_ORB_PRICE_KEY);
         }

         if (hasCachedLoreText(stack, VALUATION_TITAN_ORB_LORE) && sg.AutoBuyItemSettings.get().isEnabled(TITAN_ORB_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(TITAN_ORB_PRICE_KEY);
         }

         if (hasCachedLoreText(stack, VALUATION_CHAOS_ORB_LORE) && sg.AutoBuyItemSettings.get().isEnabled(CHAOS_ORB_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(CHAOS_ORB_PRICE_KEY);
         }

         ItemAttributeModifiers attributeModifiers = stack.get(DataComponents.ATTRIBUTE_MODIFIERS);
         if (attributeModifiers == null) {
            return unmatchedValue;
         }

         boolean attackSpeedMatches = false;
         boolean movementSpeedMatches = false;
         boolean attackDamageMatches = false;
         boolean healthPenaltyMatches = false;

         for (ItemAttributeModifiers.Entry entry : attributeModifiers.modifiers()) {
            Holder<Attribute> attributeHolder = entry.attribute();
            AttributeModifier modifier = entry.modifier();
            if (attributeHolder != null && modifier != null) {
               Attribute attribute = attributeHolder.value();
               double amount = modifier.amount();
               if (attribute == Attributes.ATTACK_SPEED && Math.abs(amount - VALUATION_ATHENA_ATTACK_SPEED_BONUS) < VALUATION_ATHENA_ATTACK_SPEED_EPSILON) {
                  attackSpeedMatches = true;
               }

               if (attribute == Attributes.MOVEMENT_SPEED && Math.abs(amount - VALUATION_ATHENA_MOVEMENT_SPEED_BONUS) < VALUATION_ATHENA_MOVEMENT_SPEED_EPSILON) {
                  movementSpeedMatches = true;
               }

               if (attribute == Attributes.ATTACK_DAMAGE && Math.abs(amount - VALUATION_ATHENA_ATTACK_DAMAGE_BONUS) < VALUATION_ATHENA_ATTACK_DAMAGE_EPSILON) {
                  attackDamageMatches = true;
               }

               if (attribute == Attributes.MAX_HEALTH && Math.abs(amount + VALUATION_ATHENA_HEALTH_PENALTY) < VALUATION_ATHENA_HEALTH_EPSILON) {
                  healthPenaltyMatches = true;
               }
            }
         }

         if (healthPenaltyMatches
            && attackDamageMatches
            && movementSpeedMatches
            && attackSpeedMatches
            && sg.AutoBuyItemSettings.get().isEnabled(ATHENA_ORB_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(ATHENA_ORB_PRICE_KEY);
         }
      }

      if (stack.getItem() == Items.TOTEM_OF_UNDYING) {
         if (hasCachedLoreText(stack, VALUATION_PUNISHER_TALISMAN_LORE) && sg.AutoBuyItemSettings.get().isEnabled(PUNISHER_TALISMAN_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(PUNISHER_TALISMAN_PRICE_KEY);
         }

         if (hasCachedLoreText(stack, VALUATION_CRUSHER_TALISMAN_LORE) && sg.AutoBuyItemSettings.get().isEnabled(CRUSHER_TALISMAN_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(CRUSHER_TALISMAN_PRICE_KEY);
         }

         if (hasCachedLoreText(stack, VALUATION_WHIRLWIND_TALISMAN_LORE) && sg.AutoBuyItemSettings.get().isEnabled(WHIRLWIND_TALISMAN_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(WHIRLWIND_TALISMAN_PRICE_KEY);
         }

         if (hasCachedLoreText(stack, VALUATION_TYRANT_TALISMAN_LORE) && sg.AutoBuyItemSettings.get().isEnabled(TYRANT_TALISMAN_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(TYRANT_TALISMAN_PRICE_KEY);
         }

         if (hasCachedLoreText(stack, VALUATION_DISCORD_TALISMAN_LORE) && sg.AutoBuyItemSettings.get().isEnabled(DISCORD_TALISMAN_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(DISCORD_TALISMAN_PRICE_KEY);
         }

         if (hasCachedLoreText(stack, VALUATION_DEMON_TALISMAN_LORE) && sg.AutoBuyItemSettings.get().isEnabled(DEMON_TALISMAN_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(DEMON_TALISMAN_PRICE_KEY);
         }

         if (hasCachedLoreText(stack, VALUATION_RAGE_TALISMAN_LORE) && sg.AutoBuyItemSettings.get().isEnabled(RAGE_TALISMAN_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(RAGE_TALISMAN_PRICE_KEY);
         }

         if (hasCachedLoreText(stack, VALUATION_DARKNESS_TALISMAN_LORE) && sg.AutoBuyItemSettings.get().isEnabled(DARKNESS_TALISMAN_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(DARKNESS_TALISMAN_PRICE_KEY);
         }
      }

      if (stack.getItem() == Items.NETHERITE_SWORD) {
         if (enchantmentLevel(stack, Enchantments.SHARPNESS) == 7
            && enchantmentLevel(stack, Enchantments.SMITE) == 7
            && enchantmentLevel(stack, Enchantments.SWEEPING_EDGE) == 3
            && enchantmentLevel(stack, Enchantments.FIRE_ASPECT) == 2
            && enchantmentLevel(stack, Enchantments.LOOTING) == 5
            && enchantmentLevel(stack, Enchantments.UNBREAKING) == 5
            && enchantmentLevel(stack, Enchantments.MENDING) == 1
            && hasCrusherSwordLore(stack)
            && sg.AutoBuyItemSettings.get().isEnabled(CRUSHER_SWORD_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(CRUSHER_SWORD_PRICE_KEY);
         }

         if (enchantmentLevel(stack, Enchantments.SHARPNESS) == 7 && sg.AutoBuyItemSettings.get().isEnabled(NETHERITE_SWORD_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(NETHERITE_SWORD_PRICE_KEY);
         }
      }

      if (stack.getItem() == Items.MACE
         && enchantmentLevel(stack, Enchantments.SHARPNESS) == 7
         && enchantmentLevel(stack, Enchantments.SMITE) == 7
         && enchantmentLevel(stack, Enchantments.LOOTING) == 5
         && enchantmentLevel(stack, Enchantments.DENSITY) == 5
         && enchantmentLevel(stack, Enchantments.UNBREAKING) == 5
         && enchantmentLevel(stack, Enchantments.MENDING) == 1
         && hasLoreText(stack, VALUATION_CRUSHER_MACE_POISON_LORE)
         && hasLoreText(stack, VALUATION_CRUSHER_MACE_DETECTION_LORE)
         && hasLoreText(stack, VALUATION_CRUSHER_MACE_VAMPIRISM_LORE)
         && sg.AutoBuyItemSettings.get().isEnabled(CRUSHER_MACE_ENABLED_KEY)) {
         return sg.AutoBuyItemSettings.getPrice(CRUSHER_MACE_PRICE_KEY);
      }

      if (stack.getItem() == Items.NETHERITE_BOOTS) {
         if (enchantmentLevel(stack, Enchantments.BLAST_PROTECTION) >= 5
            && enchantmentLevel(stack, Enchantments.PROTECTION) >= 5
            && enchantmentLevel(stack, Enchantments.FEATHER_FALLING) >= 4
            && enchantmentLevel(stack, Enchantments.FIRE_PROTECTION) >= 5
            && enchantmentLevel(stack, Enchantments.UNBREAKING) >= 5
            && enchantmentLevel(stack, Enchantments.PROJECTILE_PROTECTION) >= 5
            && enchantmentLevel(stack, Enchantments.SOUL_SPEED) >= 3
            && enchantmentLevel(stack, Enchantments.MENDING) >= 1
            && enchantmentLevel(stack, Enchantments.DEPTH_STRIDER) >= 3
            && sg.AutoBuyItemSettings.get().isEnabled(CRUSHER_BOOTS_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(CRUSHER_BOOTS_PRICE_KEY);
         }

         if (enchantmentLevel(stack, Enchantments.PROTECTION) >= 5 && enchantmentLevel(stack, Enchantments.MENDING) >= 1 && sg.AutoBuyItemSettings.get().isEnabled(PROTECTION_FIVE_BOOTS_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(PROTECTION_FIVE_BOOTS_PRICE_KEY);
         }

         if (enchantmentLevel(stack, Enchantments.PROTECTION) == 4 && enchantmentLevel(stack, Enchantments.MENDING) >= 1 && sg.AutoBuyItemSettings.get().isEnabled(PROTECTION_FOUR_BOOTS_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(PROTECTION_FOUR_BOOTS_PRICE_KEY);
         }
      }

      if (stack.getItem() == Items.NETHERITE_LEGGINGS) {
         if (enchantmentLevel(stack, Enchantments.BLAST_PROTECTION) >= 5
            && enchantmentLevel(stack, Enchantments.PROTECTION) >= 5
            && enchantmentLevel(stack, Enchantments.FIRE_PROTECTION) >= 5
            && enchantmentLevel(stack, Enchantments.PROJECTILE_PROTECTION) >= 5
            && enchantmentLevel(stack, Enchantments.UNBREAKING) >= 5
            && enchantmentLevel(stack, Enchantments.MENDING) >= 1
            && sg.AutoBuyItemSettings.get().isEnabled(CRUSHER_LEGGINGS_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(CRUSHER_LEGGINGS_PRICE_KEY);
         }

         if (enchantmentLevel(stack, Enchantments.PROTECTION) >= 5 && enchantmentLevel(stack, Enchantments.MENDING) >= 1 && sg.AutoBuyItemSettings.get().isEnabled(PROTECTION_FIVE_LEGGINGS_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(PROTECTION_FIVE_LEGGINGS_PRICE_KEY);
         }

         if (enchantmentLevel(stack, Enchantments.PROTECTION) == 4 && enchantmentLevel(stack, Enchantments.MENDING) >= 1 && sg.AutoBuyItemSettings.get().isEnabled(PROTECTION_FOUR_LEGGINGS_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(PROTECTION_FOUR_LEGGINGS_PRICE_KEY);
         }
      }

      if (stack.getItem() == Items.NETHERITE_CHESTPLATE) {
         if (enchantmentLevel(stack, Enchantments.BLAST_PROTECTION) >= 5
            && enchantmentLevel(stack, Enchantments.PROTECTION) >= 5
            && enchantmentLevel(stack, Enchantments.FIRE_PROTECTION) >= 5
            && enchantmentLevel(stack, Enchantments.PROJECTILE_PROTECTION) >= 5
            && enchantmentLevel(stack, Enchantments.UNBREAKING) >= 5
            && enchantmentLevel(stack, Enchantments.MENDING) >= 1
            && sg.AutoBuyItemSettings.get().isEnabled(CRUSHER_CHESTPLATE_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(CRUSHER_CHESTPLATE_PRICE_KEY);
         }

         if (enchantmentLevel(stack, Enchantments.PROTECTION) >= 5 && enchantmentLevel(stack, Enchantments.MENDING) >= 1 && sg.AutoBuyItemSettings.get().isEnabled(PROTECTION_FIVE_CHESTPLATE_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(PROTECTION_FIVE_CHESTPLATE_PRICE_KEY);
         }

         if (enchantmentLevel(stack, Enchantments.PROTECTION) == 4 && enchantmentLevel(stack, Enchantments.MENDING) >= 1 && sg.AutoBuyItemSettings.get().isEnabled(PROTECTION_FOUR_CHESTPLATE_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(PROTECTION_FOUR_CHESTPLATE_PRICE_KEY);
         }
      }

      if (stack.getItem() == Items.NETHERITE_HELMET) {
         if (enchantmentLevel(stack, Enchantments.RESPIRATION) >= 3
            && enchantmentLevel(stack, Enchantments.AQUA_AFFINITY) >= 1
            && enchantmentLevel(stack, Enchantments.BLAST_PROTECTION) >= 5
            && enchantmentLevel(stack, Enchantments.PROTECTION) >= 5
            && enchantmentLevel(stack, Enchantments.FIRE_PROTECTION) >= 5
            && enchantmentLevel(stack, Enchantments.PROJECTILE_PROTECTION) >= 5
            && enchantmentLevel(stack, Enchantments.UNBREAKING) >= 5
            && enchantmentLevel(stack, Enchantments.MENDING) >= 1
            && sg.AutoBuyItemSettings.get().isEnabled(CRUSHER_HELMET_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(CRUSHER_HELMET_PRICE_KEY);
         }

         if (enchantmentLevel(stack, Enchantments.PROTECTION) >= 5 && enchantmentLevel(stack, Enchantments.MENDING) >= 1 && sg.AutoBuyItemSettings.get().isEnabled(PROTECTION_FIVE_HELMET_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(PROTECTION_FIVE_HELMET_PRICE_KEY);
         }

         if (enchantmentLevel(stack, Enchantments.PROTECTION) == 4 && enchantmentLevel(stack, Enchantments.MENDING) >= 1 && sg.AutoBuyItemSettings.get().isEnabled(PROTECTION_FOUR_HELMET_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(PROTECTION_FOUR_HELMET_PRICE_KEY);
         }
      }

      if (stack.getItem() == Items.TRIDENT) {
         String description = cachedDescription(stack);
         if (enchantmentLevel(stack, Enchantments.IMPALING) >= 5
            && enchantmentLevel(stack, Enchantments.UNBREAKING) >= 5
            && enchantmentLevel(stack, Enchantments.LOYALTY) >= 3
            && enchantmentLevel(stack, Enchantments.MENDING) >= 1
            && enchantmentLevel(stack, Enchantments.CHANNELING) >= 1
            && enchantmentLevel(stack, Enchantments.FIRE_ASPECT) >= 2
            && enchantmentLevel(stack, Enchantments.SHARPNESS) >= 7
            && description != null
            && description.contains(VALUATION_CRUSHER_TRIDENT_POISON_LORE)
            && description.contains(VALUATION_CRUSHER_TRIDENT_DETECTION_LORE)
            && description.contains(VALUATION_CRUSHER_TRIDENT_SCOUT_LORE)
            && description.contains(VALUATION_CRUSHER_TRIDENT_EXPERIENCE_LORE)
            && description.contains(VALUATION_CRUSHER_TRIDENT_VAMPIRISM_LORE)
            && description.contains(VALUATION_CRUSHER_TRIDENT_STUPOR_LORE)
            && description.contains(VALUATION_CRUSHER_TRIDENT_ATTRACTION_LORE)
            && description.contains(VALUATION_CRUSHER_TRIDENT_OXIDATION_LORE)
            && description.contains(VALUATION_CRUSHER_TRIDENT_RETURN_LORE)
            && description.contains(VALUATION_CRUSHER_TRIDENT_DEMOLITION_LORE)
            && sg.AutoBuyItemSettings.get().isEnabled(CRUSHER_TRIDENT_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(CRUSHER_TRIDENT_PRICE_KEY);
         }
      }

      if (stack.getItem() == Items.CROSSBOW
         && enchantmentLevel(stack, Enchantments.PIERCING) >= 5
         && enchantmentLevel(stack, Enchantments.MULTISHOT) >= 1
         && enchantmentLevel(stack, Enchantments.UNBREAKING) >= 3
         && enchantmentLevel(stack, Enchantments.MENDING) >= 1
         && enchantmentLevel(stack, Enchantments.QUICK_CHARGE) >= 3
         && sg.AutoBuyItemSettings.get().isEnabled(CRUSHER_CROSSBOW_ENABLED_KEY)) {
         return sg.AutoBuyItemSettings.getPrice(CRUSHER_CROSSBOW_PRICE_KEY);
      }

      if (stack.getItem() == Items.NETHERITE_PICKAXE) {
         String description = cachedDescription(stack);
         if (enchantmentLevel(stack, Enchantments.EFFICIENCY) >= 10
            && enchantmentLevel(stack, Enchantments.FORTUNE) >= 5
            && enchantmentLevel(stack, Enchantments.UNBREAKING) >= 5
            && enchantmentLevel(stack, Enchantments.MENDING) >= 1
            && description != null
            && description.contains(VALUATION_CRUSHER_PICKAXE_BULLDOZER_LORE)
            && description.contains(VALUATION_CRUSHER_PICKAXE_EXPERIENCE_LORE)
            && description.contains(VALUATION_CRUSHER_PICKAXE_MAGNET_LORE)
            && description.contains(VALUATION_CRUSHER_PICKAXE_AUTO_SMELT_LORE)
            && description.contains(VALUATION_CRUSHER_PICKAXE_WEB_LORE)
            && description.contains(VALUATION_CRUSHER_PICKAXE_PINGER_LORE)
            && sg.AutoBuyItemSettings.get().isEnabled(CRUSHER_PICKAXE_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(CRUSHER_PICKAXE_PRICE_KEY);
         }
      }

      if (stack.getItem() == Items.SPLASH_POTION) {
         PotionContents potionContents = stack.get(DataComponents.POTION_CONTENTS);
         if (potionContents == null) {
            return 0L;
         }

         boolean strengthFour = false;
         boolean speedThree = false;
         boolean haste = false;
         boolean harmTwo = false;
         boolean strengthFive = false;
         boolean slownessFour = false;
         boolean resistance = false;
         boolean fireResistance = false;
         boolean healthBoostThree = false;
         boolean invisibility = false;
         boolean weaknessTwo = false;
         boolean miningFatigueTwo = false;
         boolean witherThree = false;
         boolean blindness = false;
         boolean regenerationTwo = false;
         boolean invisibilityTwo = false;
         boolean harmAtLeastTwo = false;

         for (MobEffectInstance effectInstance : potionContents.customEffects()) {
            MobEffect effect = effectInstance.getEffect().value();
            int amplifier = effectInstance.getAmplifier();
            if (effect == MobEffects.DAMAGE_BOOST.value() && amplifier == 3) {
               strengthFour = true;
            }

            if (effect == MobEffects.MOVEMENT_SPEED.value() && amplifier == 2) {
               speedThree = true;
            }

            if (effect == MobEffects.DIG_SPEED.value()) {
               haste = true;
            }

            if (effect == MobEffects.HARM.value() && amplifier == 1) {
               harmTwo = true;
            }

            if (effect == MobEffects.DAMAGE_BOOST.value() && amplifier >= 4) {
               strengthFive = true;
            }

            if (effect == MobEffects.MOVEMENT_SLOWDOWN.value() && amplifier >= 3) {
               slownessFour = true;
            }

            if (effect == MobEffects.DAMAGE_RESISTANCE.value()) {
               resistance = true;
            }

            if (effect == MobEffects.FIRE_RESISTANCE.value()) {
               fireResistance = true;
            }

            if (effect == MobEffects.HEALTH_BOOST.value() && amplifier >= 2) {
               healthBoostThree = true;
            }

            if (effect == MobEffects.INVISIBILITY.value()) {
               invisibility = true;
            }

            if (effect == MobEffects.WEAKNESS.value() && amplifier >= 1) {
               weaknessTwo = true;
            }

            if (effect == MobEffects.DIG_SLOWDOWN.value() && amplifier >= 1) {
               miningFatigueTwo = true;
            }

            if (effect == MobEffects.WITHER.value() && amplifier >= 2) {
               witherThree = true;
            }

            if (effect == MobEffects.BLINDNESS.value()) {
               blindness = true;
            }

            if (effect == MobEffects.REGENERATION.value() && amplifier >= 1) {
               regenerationTwo = true;
            }

            if (effect == MobEffects.INVISIBILITY.value() && amplifier >= 1) {
               invisibilityTwo = true;
            }

            if (effect == MobEffects.HARM.value() && amplifier >= 1) {
               harmAtLeastTwo = true;
            }
         }

         if (strengthFour
            && speedThree
            && haste
            && harmTwo
            && sg.AutoBuyItemSettings.get().isEnabled(ASSASSIN_POTION_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(ASSASSIN_POTION_PRICE_KEY);
         }

         if (strengthFive && slownessFour && sg.AutoBuyItemSettings.get().isEnabled(RAGE_POTION_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(RAGE_POTION_PRICE_KEY);
         }

         if (resistance
            && fireResistance
            && healthBoostThree
            && invisibility
            && sg.AutoBuyItemSettings.get().isEnabled(PALADIN_POTION_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(PALADIN_POTION_PRICE_KEY);
         }

         if (weaknessTwo
            && miningFatigueTwo
            && witherThree
            && blindness
            && sg.AutoBuyItemSettings.get().isEnabled(SLEEP_POTION_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(SLEEP_POTION_PRICE_KEY);
         }

         if (regenerationTwo && invisibilityTwo && harmAtLeastTwo && sg.AutoBuyItemSettings.get().isEnabled(HOLY_WATER_POTION_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(HOLY_WATER_POTION_PRICE_KEY);
         }
      }

      if (stack.getItem() == Items.ZOMBIE_VILLAGER_SPAWN_EGG && sg.AutoBuyItemSettings.get().isEnabled(ZOMBIE_VILLAGER_EGG_ENABLED_KEY)) {
         return sg.AutoBuyItemSettings.getPrice(ZOMBIE_VILLAGER_EGG_PRICE_KEY);
      }

      if (stack.getItem() == Items.TRIAL_KEY) {
         if (hasCachedLoreText(stack, VALUATION_PRIVILEGE_CASE_KEY_LORE) && sg.AutoBuyItemSettings.get().isEnabled(PRIVILEGE_CASE_KEY_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(PRIVILEGE_CASE_KEY_PRICE_KEY);
         }

         if (hasCachedLoreText(stack, VALUATION_TOKEN_CASE_KEY_LORE) && sg.AutoBuyItemSettings.get().isEnabled(TOKEN_CASE_KEY_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(TOKEN_CASE_KEY_PRICE_KEY);
         }
      }

      if (stack.getItem() == Items.OMINOUS_TRIAL_KEY && sg.AutoBuyItemSettings.get().isEnabled(OMINOUS_KEY_ENABLED_KEY)) {
         return sg.AutoBuyItemSettings.getPrice(OMINOUS_KEY_PRICE_KEY);
      }

      if (stack.getItem() == Items.CAMPFIRE && hasCachedLoreText(stack, VALUATION_ORDINARY_AND_RICH_MYSTERY_LORE)) {
         String description = cachedDescription(stack);
         if (description.contains(VALUATION_ORDINARY_MYSTERY_TIER) && sg.AutoBuyItemSettings.get().isEnabled(ORDINARY_MYSTERY_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(ORDINARY_MYSTERY_PRICE_KEY);
         }

         if (description.contains(VALUATION_RICH_MYSTERY_TIER) && sg.AutoBuyItemSettings.get().isEnabled(RICH_MYSTERY_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(RICH_MYSTERY_PRICE_KEY);
         }
      }

      if (stack.getItem() == Items.SOUL_CAMPFIRE && hasCachedLoreText(stack, VALUATION_LEGENDARY_MYSTERY_LORE)) {
         String description = cachedDescription(stack);
         if (description.contains(VALUATION_LEGENDARY_MYSTERY_TIER) && sg.AutoBuyItemSettings.get().isEnabled(LEGENDARY_MYSTERY_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(LEGENDARY_MYSTERY_PRICE_KEY);
         }
      }

      if (stack.getItem() == Items.NETHERITE_INGOT && sg.AutoBuyItemSettings.get().isEnabled(NETHERITE_INGOT_ENABLED_KEY)) {
         return sg.AutoBuyItemSettings.getPrice(NETHERITE_INGOT_PRICE_KEY);
      }

      if (stack.getItem() == Items.NETHERITE_SCRAP) {
         if (hasCachedLoreText(stack, VALUATION_TRAP_LORE) && sg.AutoBuyItemSettings.get().isEnabled(TRAP_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(TRAP_PRICE_KEY);
         }

         if (sg.AutoBuyItemSettings.get().isEnabled(NETHERITE_SCRAP_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(NETHERITE_SCRAP_PRICE_KEY);
         }
      }

      if (stack.getItem() == Items.ANCIENT_DEBRIS && sg.AutoBuyItemSettings.get().isEnabled(ANCIENT_DEBRIS_ENABLED_KEY)) {
         return sg.AutoBuyItemSettings.getPrice(ANCIENT_DEBRIS_PRICE_KEY);
      }

      if (stack.getItem() == Items.EMERALD_ORE && sg.AutoBuyItemSettings.get().isEnabled(EMERALD_ORE_ENABLED_KEY)) {
         return sg.AutoBuyItemSettings.getPrice(EMERALD_ORE_PRICE_KEY);
      }

      if (stack.getItem() == Items.SPAWNER && sg.AutoBuyItemSettings.get().isEnabled(SPAWNER_ENABLED_KEY)) {
         return sg.AutoBuyItemSettings.getPrice(SPAWNER_PRICE_KEY);
      }

      if (stack.getItem() == Items.BEACON && sg.AutoBuyItemSettings.get().isEnabled(BEACON_ENABLED_KEY)) {
         return sg.AutoBuyItemSettings.getPrice(BEACON_PRICE_KEY);
      }

      if (stack.getItem() == Items.SNOWBALL && hasCachedLoreText(stack, VALUATION_FREEZE_SNOWBALL_LORE) && sg.AutoBuyItemSettings.get().isEnabled(FREEZE_SNOWBALL_ENABLED_KEY)) {
         return sg.AutoBuyItemSettings.getPrice(FREEZE_SNOWBALL_PRICE_KEY);
      }

      if (stack.getItem() == Items.IRON_NUGGET && hasCachedLoreText(stack, VALUATION_SILVER_LORE) && sg.AutoBuyItemSettings.get().isEnabled(SILVER_ENABLED_KEY)) {
         return sg.AutoBuyItemSettings.getPrice(SILVER_PRICE_KEY);
      }

      if (stack.getItem() == Items.SOUL_LANTERN && hasCachedLoreText(stack, VALUATION_CURSED_SOUL_LORE) && sg.AutoBuyItemSettings.get().isEnabled(CURSED_SOUL_ENABLED_KEY)) {
         return sg.AutoBuyItemSettings.getPrice(CURSED_SOUL_PRICE_KEY);
      }

      if (stack.getItem() == Items.PHANTOM_MEMBRANE && hasCachedLoreText(stack, VALUATION_DIVINE_AURA_LORE) && sg.AutoBuyItemSettings.get().isEnabled(DIVINE_AURA_ENABLED_KEY)) {
         return sg.AutoBuyItemSettings.getPrice(DIVINE_AURA_PRICE_KEY);
      }

      if (stack.getItem() == Items.DRAGON_HEAD && sg.AutoBuyItemSettings.get().isEnabled(DRAGON_HEAD_ENABLED_KEY)) {
         return sg.AutoBuyItemSettings.getPrice(DRAGON_HEAD_PRICE_KEY);
      }

      if (stack.getItem() == Items.PIGLIN_HEAD && sg.AutoBuyItemSettings.get().isEnabled(PIGLIN_HEAD_ENABLED_KEY)) {
         return sg.AutoBuyItemSettings.getPrice(PIGLIN_HEAD_PRICE_KEY);
      }

      if (stack.getItem() == Items.WITHER_SKELETON_SKULL && sg.AutoBuyItemSettings.get().isEnabled(WITHER_SKELETON_SKULL_ENABLED_KEY)) {
         return sg.AutoBuyItemSettings.getPrice(WITHER_SKELETON_SKULL_PRICE_KEY);
      }

      if (stack.getItem() == Items.CHAIN_COMMAND_BLOCK && sg.AutoBuyItemSettings.get().isEnabled(REGION_BLOCK_ENABLED_KEY)) {
         return sg.AutoBuyItemSettings.getPrice(REGION_BLOCK_PRICE_KEY);
      }

      if (stack.getItem() == Items.END_PORTAL_FRAME && hasLoreText(stack, VALUATION_UNDEAD_ALTAR_LORE) && sg.AutoBuyItemSettings.get().isEnabled(UNDEAD_ALTAR_ENABLED_KEY)) {
         return sg.AutoBuyItemSettings.getPrice(UNDEAD_ALTAR_PRICE_KEY);
      }

      if (stack.getItem() == Items.ELYTRA && stack.has(DataComponents.UNBREAKABLE) && sg.AutoBuyItemSettings.get().isEnabled(UNBREAKABLE_ELYTRA_ENABLED_KEY)) {
         return sg.AutoBuyItemSettings.getPrice(UNBREAKABLE_ELYTRA_PRICE_KEY);
      }

      if (stack.getItem() == Items.ENCHANTED_BOOK) {
         String description = cachedDescription(stack);
         if (description.contains(VALUATION_MENDING_BOOK_ID_TEXT) && sg.AutoBuyItemSettings.get().isEnabled(MENDING_BOOK_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(MENDING_BOOK_PRICE_KEY);
         }
      }

      if (stack.getItem() == Items.ENDERMAN_SPAWN_EGG && sg.AutoBuyItemSettings.get().isEnabled(ENDERMAN_EGG_ENABLED_KEY)) {
         return sg.AutoBuyItemSettings.getPrice(ENDERMAN_EGG_PRICE_KEY);
      }

      if (stack.getItem() == Items.WARDEN_SPAWN_EGG && sg.AutoBuyItemSettings.get().isEnabled(WARDEN_EGG_ENABLED_KEY)) {
         return sg.AutoBuyItemSettings.getPrice(WARDEN_EGG_PRICE_KEY);
      }

      if (stack.getItem() == Items.GUARDIAN_SPAWN_EGG && sg.AutoBuyItemSettings.get().isEnabled(GUARDIAN_EGG_ENABLED_KEY)) {
         return sg.AutoBuyItemSettings.getPrice(GUARDIAN_EGG_PRICE_KEY);
      }

      if (stack.getItem() == Items.BREEZE_SPAWN_EGG && sg.AutoBuyItemSettings.get().isEnabled(BREEZE_EGG_ENABLED_KEY)) {
         return sg.AutoBuyItemSettings.getPrice(BREEZE_EGG_PRICE_KEY);
      }

      if (stack.getItem() == Items.VILLAGER_SPAWN_EGG && sg.AutoBuyItemSettings.get().isEnabled(VILLAGER_EGG_ENABLED_KEY)) {
         return sg.AutoBuyItemSettings.getPrice(VILLAGER_EGG_PRICE_KEY);
      }

      if (stack.getItem() == Items.PAPER) {
         if (hasCachedLoreText(stack, VALUATION_INEVITABLE_SKIN_LORE) && sg.AutoBuyItemSettings.get().isEnabled(INEVITABLE_SKIN_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(INEVITABLE_SKIN_PRICE_KEY);
         }

         if (hasCachedLoreText(stack, VALUATION_DRAGON_SKIN_LORE) && sg.AutoBuyItemSettings.get().isEnabled(DRAGON_SKIN_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(DRAGON_SKIN_PRICE_KEY);
         }
      }

      if (stack.getItem() == Items.TRIPWIRE_HOOK) {
         if (hasCachedLoreText(stack, VALUATION_RESOURCE_LOCKPICK_LORE) && sg.AutoBuyItemSettings.get().isEnabled(RESOURCE_LOCKPICK_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(RESOURCE_LOCKPICK_PRICE_KEY);
         }

         if (hasCachedLoreText(stack, VALUATION_ORB_LOCKPICK_LORE) && sg.AutoBuyItemSettings.get().isEnabled(ORB_LOCKPICK_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(ORB_LOCKPICK_PRICE_KEY);
         }
      }

      if (stack.getItem() == Items.JIGSAW && hasCachedLoreText(stack, VALUATION_DAMAGER_BLOCK_LORE) && sg.AutoBuyItemSettings.get().isEnabled(DAMAGER_BLOCK_ENABLED_KEY)) {
         return sg.AutoBuyItemSettings.getPrice(DAMAGER_BLOCK_PRICE_KEY);
      }

      if (stack.getItem() == Items.STRUCTURE_BLOCK && hasCachedLoreText(stack, VALUATION_CHUNK_LOADER_BLOCK_LORE) && sg.AutoBuyItemSettings.get().isEnabled(CHUNK_LOADER_BLOCK_ENABLED_KEY)) {
         return sg.AutoBuyItemSettings.getPrice(CHUNK_LOADER_BLOCK_PRICE_KEY);
      }

      if (stack.getItem() == Items.GOLDEN_PICKAXE) {
         if (hasCachedLoreText(stack, VALUATION_SPAWNER_PICKAXE_LORE) && sg.AutoBuyItemSettings.get().isEnabled(SPAWNER_PICKAXE_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(SPAWNER_PICKAXE_PRICE_KEY);
         }

         if (hasCachedLoreText(stack, VALUATION_BEDROCK_PICKAXE_LORE) && sg.AutoBuyItemSettings.get().isEnabled(BEDROCK_PICKAXE_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(BEDROCK_PICKAXE_PRICE_KEY);
         }
      }

      if (stack.getItem() == Items.TNT) {
         if (hasCachedLoreText(stack, VALUATION_WHITE_TNT_STRENGTH_LORE) && !hasCachedLoreText(stack, VALUATION_WHITE_TNT_EXCLUDED_LORE) && sg.AutoBuyItemSettings.get().isEnabled(WHITE_TNT_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(WHITE_TNT_PRICE_KEY);
         }

         if (hasCachedLoreText(stack, VALUATION_BLACK_TNT_STRENGTH_LORE) && hasCachedLoreText(stack, VALUATION_BLACK_TNT_OBSIDIAN_LORE) && sg.AutoBuyItemSettings.get().isEnabled(BLACK_TNT_ENABLED_KEY)) {
            return sg.AutoBuyItemSettings.getPrice(BLACK_TNT_PRICE_KEY);
         }
      }

      return 0L;
   }

   public static void tryBuyProtectionFourHelmet(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.NETHERITE_HELMET) {
         if (!isLuckyStashItem(stack)) {
            ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
            if (enchantments != null) {
               if (!AutoBuy.isNoThornsEnabled() || enchantmentLevel(stack, Enchantments.THORNS) <= 0) {
                  if (enchantmentLevel(stack, Enchantments.PROTECTION) == 4) {
                     if (enchantmentLevel(stack, Enchantments.MENDING) >= 1) {
                        tryBuyMatchedArmor(stack, slotId, priceLimit, PROTECTION_FOUR_HELMET_LOG_LABEL);
                     }
                  }
               }
            }
         }
      }
   }

   public static void tryBuyDemonTalisman(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.TOTEM_OF_UNDYING && hasCachedLoreText(stack, DEMON_TALISMAN_LORE)) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         if (listingPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Талисман Демона " + listingPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyGoldenApple(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.GOLDEN_APPLE && !hasCachedLoreText(stack, GOLDEN_APPLE_EXCLUDED_HEAL_LORE)) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         int itemCount = stack.getCount();
         if (itemCount == 0) {
            return;
         }

         long unitPrice = listingPrice / itemCount;
         if (unitPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Золотое яблоко " + unitPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyNetheriteScrap(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.NETHERITE_SCRAP) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         int itemCount = stack.getCount();
         if (itemCount == 0) {
            return;
         }

         long unitPrice = listingPrice / itemCount;
         if (unitPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Незеритовый лом " + unitPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyEndermanEgg(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.ENDERMAN_SPAWN_EGG) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         int itemCount = stack.getCount();
         if (itemCount == 0) {
            return;
         }

         long unitPrice = listingPrice / itemCount;
         if (unitPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Яйцо призыва эндермена " + unitPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyDarknessTalisman(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.TOTEM_OF_UNDYING && hasCachedLoreText(stack, DARKNESS_TALISMAN_LORE)) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         if (listingPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Талисман Мрака " + listingPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyCrusherMace(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.MACE) {
         if (!isLuckyStashItem(stack)) {
            ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
            if (enchantments != null) {
               if (enchantmentLevel(stack, Enchantments.SHARPNESS) == 7) {
                  if (enchantmentLevel(stack, Enchantments.SMITE) == 7) {
                     if (enchantmentLevel(stack, Enchantments.LOOTING) == 5) {
                        if (enchantmentLevel(stack, Enchantments.DENSITY) == 5) {
                           if (enchantmentLevel(stack, Enchantments.UNBREAKING) == 5) {
                              if (enchantmentLevel(stack, Enchantments.MENDING) == 1) {
                                 if (hasLoreText(stack, CRUSHER_MACE_POISON_LORE)) {
                                    if (hasLoreText(stack, CRUSHER_MACE_DETECTION_LORE)) {
                                       if (hasLoreText(stack, CRUSHER_MACE_VAMPIRISM_LORE)) {
                                          String description = cachedDescription(stack);
                                          long listingPrice = cachedListingPrice(stack);
                                          if (listingPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
                                             queuePurchaseMessage("Булава Крушителя " + listingPrice);
                                             if (acquirePurchasePermit()) {
                                                sendPurchaseQuickMove(slotId);
                                             }

                                             AutoBuy.getRefreshStopwatch().reset();
                                          }
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static void tryBuyTitanOrb(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.PLAYER_HEAD && hasCachedLoreText(stack, TITAN_ORB_LORE)) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         if (listingPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Сфера Титана " + listingPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyDiscordTalisman(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.TOTEM_OF_UNDYING && hasCachedLoreText(stack, DISCORD_TALISMAN_LORE)) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         if (listingPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Талисман Раздора " + listingPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void confirmLatestPurchaseMessage() {
      long nowMillis = System.currentTimeMillis();

      while (!pendingPurchaseMessages.isEmpty() && nowMillis - (Long)pendingPurchaseMessages.peekFirst()[1] > PURCHASE_MESSAGE_CONFIRM_TTL_MILLIS) {
         pendingPurchaseMessages.removeFirst();
      }

      Object[] latestMessage = pendingPurchaseMessages.pollLast();
      if (latestMessage != null) {
         recordConfirmedPurchase();
         ClientChat.send((String)latestMessage[0]);
         pendingPurchaseMessages.clear();
      }
   }

   public static void tryBuyTyrantTalisman(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.TOTEM_OF_UNDYING && hasCachedLoreText(stack, TYRANT_TALISMAN_LORE)) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         if (listingPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Талисман Тирана " + listingPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static long cachedListingPrice(ItemStack stack) {
      if (stack != null && !stack.isEmpty()) {
         Long cachedPrice = listingPriceCache.get(stack);
         if (cachedPrice != null) {
            return cachedPrice;
         }

         if (listingPriceCache.size() > 512) {
            listingPriceCache.clear();
         }

         long price = INITIAL_UNKNOWN_PRICE;
         ItemLore lore = stack.get(DataComponents.LORE);
         if (lore != null) {
            price = BritvaClient.parseAuctionPrice(lore.toString());
         }

         if (price == UNPARSED_PRICE_SENTINEL) {
            price = BritvaClient.parseAuctionPrice(cachedDescription(stack));
         }

         listingPriceCache.put(stack, price);
         return price;
      } else {
         return EMPTY_STACK_PRICE;
      }
   }

   public static void tryBuyIcarusOrb(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.PLAYER_HEAD && hasCachedLoreText(stack, ICARUS_ORB_LORE)) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         if (listingPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Сфера Икара " + listingPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyCrusherCrossbow(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.CROSSBOW) {
         if (!isLuckyStashItem(stack)) {
            ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
            if (enchantments != null) {
               int piercingLevel = enchantmentLevel(stack, Enchantments.PIERCING);
               int multishotLevel = enchantmentLevel(stack, Enchantments.MULTISHOT);
               int unbreakingLevel = enchantmentLevel(stack, Enchantments.UNBREAKING);
               int mendingLevel = enchantmentLevel(stack, Enchantments.MENDING);
               int quickChargeLevel = enchantmentLevel(stack, Enchantments.QUICK_CHARGE);
               boolean matchingEnchantments = piercingLevel >= 5
                  && multishotLevel >= 1
                  && unbreakingLevel >= 3
                  && mendingLevel >= 1
                  && quickChargeLevel >= 3;
               if (matchingEnchantments) {
                  String description = cachedDescription(stack);
                  if (description != null) {
                     long listingPrice = cachedListingPrice(stack);
                     if (listingPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
                        queuePurchaseMessage("Арбалет Крушителя " + listingPrice);
                        if (acquirePurchasePermit()) {
                           sendPurchaseQuickMove(slotId);
                        }

                        AutoBuy.getRefreshStopwatch().reset();
                     }
                  }
               }
            }
         }
      }
   }

   public static void tryBuyOrbLockpick(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.TRIPWIRE_HOOK && hasCachedLoreText(stack, ORB_LOCKPICK_LORE)) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         int itemCount = stack.getCount();
         if (itemCount == 0) {
            return;
         }

         long unitPrice = listingPrice / itemCount;
         if (unitPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Отмычка к сферам " + unitPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void clearLoreLineCache() {
      cachedLoreStack = null;
      cachedLoreLines = EMPTY_LORE_LINES;
   }

   public static boolean hasCachedLoreText(ItemStack stack, String text) {
      for (String loreText : cachedLoreLines(stack)) {
         if (loreText.contains(text)) {
            return true;
         }
      }

      return false;
   }

   public static void tryBuyGoldBlock(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.GOLD_BLOCK) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         int itemCount = stack.getCount();
         if (itemCount == 0) {
            return;
         }

         long unitPrice = listingPrice / itemCount;
         if (unitPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Золотой блок " + unitPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyDragonSkin(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.PAPER && hasCachedLoreText(stack, DRAGON_SKIN_LORE)) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         int itemCount = stack.getCount();
         if (itemCount == 0) {
            return;
         }

         long unitPrice = listingPrice / itemCount;
         if (unitPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Драконий скин " + unitPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyAssassinPotion(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.SPLASH_POTION) {
         PotionContents potionContents = stack.get(DataComponents.POTION_CONTENTS);
         if (potionContents != null) {
            boolean strengthFour = false;
            boolean speedThree = false;
            boolean haste = false;
            boolean harmTwo = false;

            for (MobEffectInstance effectInstance : potionContents.customEffects()) {
               MobEffect effect = effectInstance.getEffect().value();
               if (effect == MobEffects.DAMAGE_BOOST.value() && effectInstance.getAmplifier() == 3) {
                  strengthFour = true;
               }

               if (effect == MobEffects.MOVEMENT_SPEED.value() && effectInstance.getAmplifier() == 2) {
                  speedThree = true;
               }

               if (effect == MobEffects.DIG_SPEED.value()) {
                  haste = true;
               }

               if (effect == MobEffects.HARM.value() && effectInstance.getAmplifier() == 1) {
                  harmTwo = true;
               }
            }

            if (strengthFour && speedThree && haste && harmTwo) {
               String description = cachedDescription(stack);
               if (description != null) {
                  long listingPrice = cachedListingPrice(stack);
                  if (listingPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
                     queuePurchaseMessage("Зелье Ассасина " + listingPrice);
                     if (acquirePurchasePermit()) {
                        sendPurchaseQuickMove(slotId);
                     }

                     AutoBuy.getRefreshStopwatch().reset();
                  }
               }
            }
         }
      }
   }

   public static void tryBuyMendingBook(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.ENCHANTED_BOOK) {
         String description = cachedDescription(stack);
         if (!description.contains(MENDING_BOOK_ID_TEXT)) {
            return;
         }

         long listingPrice = cachedListingPrice(stack);
         int itemCount = stack.getCount();
         if (itemCount == 0) {
            return;
         }

         long unitPrice = listingPrice / itemCount;
         if (unitPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Книга починка " + unitPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void sendPurchaseQuickMove(int slotId) {
      purchaseAttemptCount++;
      Int2ObjectMap<ItemStack> changedSlots = new Int2ObjectOpenHashMap<>();
      mc.player
         .connection
         .send(
            new ServerboundContainerClickPacket(
               mc.player.containerMenu.containerId,
               mc.player.containerMenu.getStateId(),
               slotId,
               0,
               ClickType.QUICK_MOVE,
               mc.player.containerMenu.getCarried().copy(),
               changedSlots
            )
         );
   }

   public static void tryBuyHydraOrb(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.PLAYER_HEAD && hasCachedLoreText(stack, HYDRA_ORB_LORE)) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         if (listingPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Сфера Гидры " + listingPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyDivineAura(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.PHANTOM_MEMBRANE && hasCachedLoreText(stack, DIVINE_AURA_LORE)) {
         String description = cachedDescription(stack);
         long listingPrice = cachedListingPrice(stack);
         int itemCount = stack.getCount();
         if (itemCount == 0) {
            return;
         }

         long unitPrice = listingPrice / itemCount;
         if (unitPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
            queuePurchaseMessage("Божья аура " + unitPrice);
            if (acquirePurchasePermit()) {
               sendPurchaseQuickMove(slotId);
            }

            AutoBuy.getRefreshStopwatch().reset();
         }
      }
   }

   public static void tryBuyRichMystery(ItemStack stack, int slotId, int priceLimit) {
      if (stack.getItem() == Items.CAMPFIRE
         && !stack.getDisplayName().getString().contains(RICH_MYSTERY_EXCLUDED_DISPLAY_TEXT)
         && hasCachedLoreText(stack, RICH_MYSTERY_LORE)) {
         String description = cachedDescription(stack);
         if (description.contains(RICH_MYSTERY_TIER)) {
            long listingPrice = cachedListingPrice(stack);
            if (listingPrice <= priceLimit && listingPrice <= AutoBuy.getCurrentBalance()) {
               queuePurchaseMessage("Богатый мист " + listingPrice);
               if (acquirePurchasePermit()) {
                  sendPurchaseQuickMove(slotId);
               }

               AutoBuy.getRefreshStopwatch().reset();
            }
         }
      }
   }

   private static final class AnarchyRotation {
      final List<Integer> anarchies = new ArrayList<>(sg.AuctionPurchaseRules.ANARCHY_NUMBERS);
      int index;
      final int preferredAnarchy;

      int next(Random random) {
         this.index++;
         if (this.index >= this.anarchies.size()) {
            Collections.shuffle(this.anarchies, random);
            this.preferFirst(this.preferredAnarchy);
            this.index = 0;
         }

         return this.anarchies.get(this.index);
      }

      void preferFirst(int anarchy) {
         int preferredIndex = this.anarchies.indexOf(anarchy);
         if (preferredIndex > 0) {
            this.anarchies.remove(preferredIndex);
            this.anarchies.add(0, anarchy);
         }
      }

      AnarchyRotation(int currentAnarchy, Random random) {
         Collections.shuffle(this.anarchies, random);
         this.preferredAnarchy = this.anarchies.contains(currentAnarchy) ? currentAnarchy : this.anarchies.get(0);
         this.preferFirst(this.preferredAnarchy);
         this.index = 0;
      }
   }
}
