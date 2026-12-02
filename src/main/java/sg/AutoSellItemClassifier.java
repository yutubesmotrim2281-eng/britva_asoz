package sg;

import britva.client.BritvaClient;
import britva.client.module.impl.player.AutoSell;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public class AutoSellItemClassifier {
   private static final String OMINOUS_KEY_LABEL = "Зловещий ключ";
   private static final String DAMAGE_CAST_LORE = "Каст: Нанесение урона";
   private static final String DAMAGER_BLOCK_LABEL = "Блок Дамагер";
   private static final String CHUNK_LOAD_LORE = "Прогружает чанк, в котором";
   private static final String CHUNKER_BLOCK_LABEL = "Блок Чанкер";
   private static final String DRAGON_HEAD_LABEL = "Голова дракона";
   private static final String PIGLIN_HEAD_LABEL = "Голова пиглина";
   private static final String MONSTER_SPAWNER_LABEL = "Рассадник монстров";
   private static final String WITHER_SKELETON_SKULL_LABEL = "Череп визер-скелета";
   private static final String BEACON_LABEL = "Маяк";
   private static final String ENCHANTED_GOLDEN_APPLE_LABEL = "Зачарованное золотое яб";
   private static final String HEAL_ACCESS_LORE = "Доступ к /heal";
   private static final String GOLDEN_APPLE_LABEL = "Золотое яблоко";
   private static final String SOUL_EXCHANGE_LORE = "Обменяй души на ценные";
   private static final String CURSED_SOUL_LABEL = "Проклятая душа";
   private static final String DIVINE_AURA_CAST_LORE = "Каст: Божественная аура";
   private static final String DIVINE_AURA_LABEL = "Божья аура";
   private static final String ICE_SPHERE_CAST_LORE = "Каст: Ледяная сфера";
   private static final String FREEZING_SNOWBALL_LABEL = "Снежок заморозка";
   private static final String NETHERITE_INGOT_LABEL = "Незеритовый слиток";
   private static final String ANCIENT_DEBRIS_LABEL = "Древние обломки";
   private static final String EMERALD_ORE_LABEL = "Изумрудная руда";
   private static final String GOLD_BLOCK_LABEL = "Золотой блок";
   private static final String UNBREAKABLE_ELYTRA_LABEL = "Нерушимые элитры";
   private static final String MENDING_COMPONENT_MARKER = "minecraft:mending";
   private static final String MENDING_BOOK_LABEL = "Книга починка";
   private static final String SILVER_CURRENCY_LORE = "Это валюта для покупки";
   private static final String SILVER_LABEL = "Серебро";
   private static final String ENDERMAN_EGG_LABEL = "Яйцо призыва эндермена";
   private static final String WARDEN_EGG_LABEL = "Яйцо призыва хранителя";
   private static final String UNDERWORLD_PORTAL_LORE = "портал в преисподнюю,";
   private static final String UNDEAD_ALTAR_LABEL = "Алтарь Нежити";
   private static final String REGION_25X25_LABEL = "Регион 25x25";
   private static final String AIRDROP_SIGNAL_LORE = "сигнал в воздух для";
   private static final String AIRDROP_LABEL = "АирДроп";
   private static final String FLY_ACCESS_LORE = "Доступ к /fly";
   private static final String FLIGHT_MODIFIER_LABEL = "Модификатор полёта";
   private static final String FIX_ACCESS_LORE = "Доступ к /fix";
   private static final String REPAIR_MODIFIER_LABEL = "Модификатор починки";
   private static final String GUARDIAN_EGG_LABEL = "Яйцо призыва стража";
   private static final String BREEZE_EGG_LABEL = "Яйцо призыва вихря";
   private static final String VILLAGER_EGG_LABEL = "Яйцо призыва крестьянина";
   private static final String ZOMBIE_VILLAGER_EGG_LABEL = "Яйцо призыва зомби-крестьянина";
   private static final String ARES_SPIRIT_LORE = "Дух Ареса пылает внутри,";
   private static final String ARES_SPHERE_LABEL = "Сфера Ареса";
   private static final String BEAST_POWER_LORE = "Звериная дикая мощь";
   private static final String BEAST_SPHERE_LABEL = "Сфера Бестии";
   private static final String ERIS_COLD_LORE = "Холод Эриды вечен,";
   private static final String ERIS_SPHERE_LABEL = "Сфера Эрида";
   private static final String HYDRA_VITALITY_LORE = "Живучесть темных глубин";
   private static final String HYDRA_SPHERE_LABEL = "Сфера Гидры";
   private static final String ICARUS_WILL_LORE = "Хранит волю Икара,";
   private static final String ICARUS_SPHERE_LABEL = "Сфера Икара";
   private static final String SATYR_WHISPER_LORE = "Шёпот Сатира звучит,";
   private static final String SATYR_SPHERE_LABEL = "Сфера Сатира";
   private static final String CHAOS_REALITY_LORE = "Хаос искажает реальность,";
   private static final String CHAOS_SPHERE_LABEL = "Сфера Хаоса";
   private static final String TITAN_POWER_LORE = "Мощь Титанов крепка,";
   private static final String TITAN_SPHERE_LABEL = "Сфера Титана";
   private static final String ATHENA_SPHERE_LABEL = "Сфера Афины";
   private static final String LEGENDARY_SYMBOL_LORE = "Легендарный символ.";
   private static final String CRUSHER_TALISMAN_LABEL = "Талисман Крушителя";
   private static final String PUNISHER_VERDICT_LORE = "Несёт строгий приговор,";
   private static final String PUNISHER_TALISMAN_LABEL = "Талисман Карателя";
   private static final String WHIRLWIND_UNREST_LORE = "не знает покоя,";
   private static final String WHIRLWIND_TALISMAN_LABEL = "Талисман Вихря";
   private static final String TYRANT_SUPPRESSION_LORE = "Тиран подавляет слабых.";
   private static final String TYRANT_TALISMAN_LABEL = "Талисман Тирана";
   private static final String DISCORD_CHAOS_LORE = "Раздор жаждет хаоса,";
   private static final String DISCORD_TALISMAN_LABEL = "Талисман Раздора";
   private static final String DEMON_RAGE_LORE = "Печать разжигает ярость,";
   private static final String DEMON_TALISMAN_LABEL = "Талисман Демона";
   private static final String FURY_AGGRESSION_LORE = "Чистая, дикая агрессия.";
   private static final String FURY_TALISMAN_LABEL = "Талисман Ярости";
   private static final String DARKNESS_LORE = "Мрак сгущается рядом,";
   private static final String DARKNESS_TALISMAN_LABEL = "Талисман Мрака";
   private static final String CRUSHER_BOOTS_LABEL = "Ботинки Крушителя";
   private static final String PROTECTION_FIVE_MENDING_BOOTS_LABEL = "Ботинки защита 5,починка";
   private static final String PROTECTION_FOUR_MENDING_BOOTS_LABEL = "Ботинки защита 4,починка";
   private static final String CRUSHER_LEGGINGS_LABEL = "Штаны Крушителя";
   private static final String PROTECTION_FIVE_MENDING_LEGGINGS_LABEL = "Поножи защита 5,починка";
   private static final String PROTECTION_FOUR_MENDING_LEGGINGS_LABEL = "Поножи защита 4,починка";
   private static final String CRUSHER_CHESTPLATE_LABEL = "Нагрудник Крушителя";
   private static final String PROTECTION_FIVE_MENDING_CHESTPLATE_LABEL = "Нагрудник защита 5,починка";
   private static final String PROTECTION_FOUR_MENDING_CHESTPLATE_LABEL = "Нагрудник защита 4,починка";
   private static final String CRUSHER_HELMET_LABEL = "Шлем Крушителя";
   private static final String PROTECTION_FIVE_MENDING_HELMET_LABEL = "Шлем защита 5,починка";
   private static final String PROTECTION_FOUR_MENDING_HELMET_LABEL = "Шлем защита 4,починка";
   private static final String POISON_THREE_ENCHANTMENT_MARKER = "Яд III";
   private static final String DETECTION_THREE_ENCHANTMENT_MARKER = "Детекция III";
   private static final String VAMPIRISM_TWO_ENCHANTMENT_MARKER = "Вампиризм II";
   private static final String CRUSHER_MACE_LABEL = "Булава Крушителя";
   private static final String NETHERITE_SWORD_LABEL = "Незеритовый меч";
   private static final String CRUSHER_SWORD_LABEL = "Меч Крушителя";
   private static final String CRUSHER_TRIDENT_LABEL = "Трезубец Крушителя";
   private static final String CRUSHER_CROSSBOW_LABEL = "Арбалет Крушителя";
   private static final String BULLDOZER_TWO_COMPONENT_MARKER = "Бульдозер II";
   private static final String EXPERIENCED_THREE_COMPONENT_MARKER = "Опытный III";
   private static final String MAGNET_COMPONENT_MARKER = "Магнит";
   private static final String AUTO_SMELT_COMPONENT_MARKER = "Авто-Плавка";
   private static final String WEB_COMPONENT_MARKER = "Паутина";
   private static final String PINGER_COMPONENT_MARKER = "Пингер";
   private static final String CRUSHER_PICKAXE_LABEL = "Кирка Крушителя";
   private static final String ASSASSIN_POTION_LABEL = "Зелье Ассасина";
   private static final String PALADIN_POTION_LABEL = "Зелье Палладина";
   private static final String SLEEPING_POTION_LABEL = "Снотворное";
   private static final String HOLY_WATER_LABEL = "Святая вода";
   private static final String MYSTERY_ITEM_LORE = "При помощи этого предмета";
   private static final String ORDINARY_MYSTERY_COMPONENT_MARKER = "Обычный";
   private static final String ORDINARY_MYSTERY_LABEL = "Обычный мист";
   private static final String RICH_NAME_MARKER = "Богатый";
   private static final String RICH_MYSTERY_COMPONENT_MARKER = "Богатый";
   private static final String RICH_MYSTERY_LABEL = "Богатый мист";
   private static final String LEGENDARY_NAME_MARKER = "Легендарный";
   private static final String LEGENDARY_MYSTERY_COMPONENT_MARKER = "Легендарный";
   private static final String LEGENDARY_MYSTERY_LABEL = "Легендарный мист";
   private static final String INEVITABLE_SKIN_EXCHANGE_LORE = "и получаете Неизбежный скин взамен";
   private static final String INEVITABLE_SKIN_LABEL = "Неизбежный скин";
   private static final String DRAGON_SKIN_EXCHANGE_LORE = "и получаете Драконий скин взамен";
   private static final String DRAGON_SKIN_LABEL = "Драконий скин";
   private static final String RESOURCE_LOCKPICK_LORE = "С Ресурсами";
   private static final String RESOURCE_LOCKPICK_LABEL = "Отмычка к ресурсам";
   private static final String SPHERE_LOCKPICK_LORE = "С Сферами";
   private static final String SPHERE_LOCKPICK_LABEL = "Отмычка к сферам";
   private static final String PRIVILEGE_CASE_LORE = "Открывает: Кейс с Привилегиями";
   private static final String PRIVILEGE_CASE_KEY_LABEL = "Ключ от кейса с Привилег";
   private static final String TOKEN_CASE_LORE = "Открывает: Кейс с Токенами";
   private static final String TOKEN_CASE_KEY_LABEL = "Ключ от кейса с Токенами";
   private static final String SPAWNER_MINING_LORE = "Может добыть спавнер,";
   private static final String DIVINE_TOUCH_LABEL = "Божье касание";
   private static final String BEDROCK_BREAK_LORE = "Может разрушить бедрок,";
   private static final String POWERFUL_HIT_LABEL = "Мощный удар";
   private static final String WHITE_TNT_POWER_LORE = "в 10 раз сильнее обычного";
   private static final String WHITE_TNT_OBSIDIAN_EXCLUSION_LORE = "и способен взорвать обсидиан";
   private static final String WHITE_TNT_LABEL = "Таер вайт";
   private static final String BLACK_TNT_POWER_LORE = "в 10 раз сильнее обычного";
   private static final String BLACK_TNT_OBSIDIAN_LORE = "и способен взорвать обсидиан";
   private static final String BLACK_TNT_LABEL = "Таер блэк";
   private static final String UNBREAKABLE_CAGE_CAST_LORE = "Каст: Нерушимая клетка";
   private static final String TRAP_LABEL = "Трапка";

   private static AutoSell.TargetResult classifySpecialPickaxe(ItemStack stack) {
      if (loreContains(stack, SPAWNER_MINING_LORE)) {
         return result(stack, DIVINE_TOUCH_LABEL);
      } else {
         return loreContains(stack, BEDROCK_BREAK_LORE) ? result(stack, POWERFUL_HIT_LABEL) : null;
      }
   }

   private static AutoSell.TargetResult classifyMysteryCampfire(ItemStack stack) {
      if (!loreContains(stack, MYSTERY_ITEM_LORE)) {
         return null;
      } else {
         String componentsText = componentsDescription(stack);
         if (componentsText == null) {
            return null;
         } else {
            String displayName = stack.getDisplayName().getString();
            if (componentsText.contains(ORDINARY_MYSTERY_COMPONENT_MARKER)) {
               return result(stack, ORDINARY_MYSTERY_LABEL);
            } else if (!displayName.contains(RICH_NAME_MARKER) && componentsText.contains(RICH_MYSTERY_COMPONENT_MARKER)) {
               return result(stack, RICH_MYSTERY_LABEL);
            } else {
               return !displayName.contains(LEGENDARY_NAME_MARKER) && componentsText.contains(LEGENDARY_MYSTERY_COMPONENT_MARKER)
                  ? result(stack, LEGENDARY_MYSTERY_LABEL)
                  : null;
            }
         }
      }
   }

   private static AutoSell.TargetResult classifySkinVoucher(ItemStack stack) {
      if (loreContains(stack, INEVITABLE_SKIN_EXCHANGE_LORE)) {
         return result(stack, INEVITABLE_SKIN_LABEL);
      } else {
         return loreContains(stack, DRAGON_SKIN_EXCHANGE_LORE) ? result(stack, DRAGON_SKIN_LABEL) : null;
      }
   }

   private static boolean matchesAssassinPotion(PotionContents contents) {
      boolean strengthFour = false;
      boolean speedThree = false;
      boolean haste = false;
      boolean harmTwo = false;

      for (MobEffectInstance effect : contents.customEffects()) {
         MobEffect effectType = effect.getEffect().value();
         if (effectType == MobEffects.DAMAGE_BOOST.value() && effect.getAmplifier() == 3) {
            strengthFour = true;
         }

         if (effectType == MobEffects.MOVEMENT_SPEED.value() && effect.getAmplifier() == 2) {
            speedThree = true;
         }

         if (effectType == MobEffects.DIG_SPEED.value()) {
            haste = true;
         }

         if (effectType == MobEffects.HARM.value() && effect.getAmplifier() == 1) {
            harmTwo = true;
         }
      }

      return strengthFour && speedThree && haste && harmTwo;
   }

   private static AutoSell.TargetResult classifyChestplate(ItemStack stack) {
      ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
      if (enchantments == null) {
         return null;
      } else {
         int thorns = sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.THORNS);
         boolean crusher = sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.UNBREAKING) >= 5
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.PROJECTILE_PROTECTION) >= 5
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.BLAST_PROTECTION) >= 5
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.PROTECTION) >= 5
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.MENDING) >= 1
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.FIRE_PROTECTION) >= 5
            && (thorns == 0 || thorns >= 3);
         if (crusher) {
            return result(stack, CRUSHER_CHESTPLATE_LABEL);
         } else if (sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.MENDING) >= 1
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.PROTECTION) == 5) {
            return result(stack, PROTECTION_FIVE_MENDING_CHESTPLATE_LABEL);
         } else {
            return sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.MENDING) >= 1
                  && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.PROTECTION) == 4
               ? result(stack, PROTECTION_FOUR_MENDING_CHESTPLATE_LABEL)
               : null;
         }
      }
   }

   private static AutoSell.TargetResult classifyMace(ItemStack stack) {
      ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
      if (enchantments == null) {
         return null;
      }

      boolean crusher = sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.SHARPNESS) >= 7
         && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.SMITE) >= 7
         && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.LOOTING) >= 5
         && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.DENSITY) >= 5
         && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.UNBREAKING) >= 5
         && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.MENDING) >= 1
         && sg.AuctionPurchaseRules.hasLoreText(stack, POISON_THREE_ENCHANTMENT_MARKER)
         && sg.AuctionPurchaseRules.hasLoreText(stack, DETECTION_THREE_ENCHANTMENT_MARKER)
         && sg.AuctionPurchaseRules.hasLoreText(stack, VAMPIRISM_TWO_ENCHANTMENT_MARKER);
      return !crusher ? null : result(stack, CRUSHER_MACE_LABEL);
   }

   private static AutoSell.TargetResult classifySplashPotion(ItemStack stack) {
      PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
      if (contents == null) {
         return null;
      } else if (matchesAssassinPotion(contents)) {
         return result(stack, ASSASSIN_POTION_LABEL);
      } else if (matchesPaladinPotion(contents)) {
         return result(stack, PALADIN_POTION_LABEL);
      } else if (matchesSleepingPotion(contents)) {
         return result(stack, SLEEPING_POTION_LABEL);
      } else {
         return matchesHolyWater(contents) ? result(stack, HOLY_WATER_LABEL) : null;
      }
   }

   public static AutoSell.TargetResult classify(ItemStack stack) {
      if (stack != null && !stack.isEmpty()) {
         if (stack.getItem() == Items.PLAYER_HEAD) {
            return classifySphere(stack);
         }

         if (stack.getItem() == Items.TOTEM_OF_UNDYING) {
            return classifyTalisman(stack);
         }

         if (stack.getItem() == Items.NETHERITE_BOOTS) {
            return classifyBoots(stack);
         }

         if (stack.getItem() == Items.NETHERITE_LEGGINGS) {
            return classifyLeggings(stack);
         }

         if (stack.getItem() == Items.NETHERITE_CHESTPLATE) {
            return classifyChestplate(stack);
         }

         if (stack.getItem() == Items.NETHERITE_HELMET) {
            return classifyHelmet(stack);
         }

         if (stack.getItem() == Items.MACE) {
            return classifyMace(stack);
         }

         if (stack.getItem() == Items.NETHERITE_SWORD) {
            return classifySword(stack);
         }

         if (stack.getItem() == Items.TRIDENT) {
            return classifyTrident(stack);
         }

         if (stack.getItem() == Items.CROSSBOW) {
            return classifyCrossbow(stack);
         }

         if (stack.getItem() == Items.NETHERITE_PICKAXE) {
            return classifyPickaxe(stack);
         }

         if (stack.getItem() == Items.SPLASH_POTION) {
            return classifySplashPotion(stack);
         }

         if (stack.getItem() == Items.CAMPFIRE) {
            return classifyMysteryCampfire(stack);
         }

         if (stack.getItem() == Items.PAPER) {
            return classifySkinVoucher(stack);
         }

         if (stack.getItem() == Items.TRIPWIRE_HOOK) {
            return classifyLockpick(stack);
         }

         if (stack.getItem() == Items.TRIAL_KEY) {
            return classifyCaseKey(stack);
         }

         if (stack.getItem() == Items.OMINOUS_TRIAL_KEY) {
            return result(stack, OMINOUS_KEY_LABEL);
         }

         if (stack.getItem() == Items.JIGSAW && loreContains(stack, DAMAGE_CAST_LORE)) {
            return result(stack, DAMAGER_BLOCK_LABEL);
         }

         if (stack.getItem() == Items.STRUCTURE_BLOCK && loreContains(stack, CHUNK_LOAD_LORE)) {
            return result(stack, CHUNKER_BLOCK_LABEL);
         }

         if (stack.getItem() == Items.GOLDEN_PICKAXE) {
            return classifySpecialPickaxe(stack);
         }

         if (stack.getItem() == Items.DRAGON_HEAD) {
            return result(stack, DRAGON_HEAD_LABEL);
         }

         if (stack.getItem() == Items.PIGLIN_HEAD) {
            return result(stack, PIGLIN_HEAD_LABEL);
         }

         if (stack.getItem() == Items.SPAWNER) {
            return result(stack, MONSTER_SPAWNER_LABEL);
         }

         if (stack.getItem() == Items.WITHER_SKELETON_SKULL) {
            return result(stack, WITHER_SKELETON_SKULL_LABEL);
         }

         if (stack.getItem() == Items.BEACON) {
            return result(stack, BEACON_LABEL);
         }

         if (stack.getItem() == Items.TNT) {
            return classifyTnt(stack);
         }

         if (stack.getItem() == Items.ENCHANTED_GOLDEN_APPLE) {
            return result(stack, ENCHANTED_GOLDEN_APPLE_LABEL);
         }

         if (stack.getItem() == Items.GOLDEN_APPLE && !loreContains(stack, HEAL_ACCESS_LORE)) {
            return result(stack, GOLDEN_APPLE_LABEL);
         }

         if (stack.getItem() == Items.SOUL_LANTERN && loreContains(stack, SOUL_EXCHANGE_LORE)) {
            return result(stack, CURSED_SOUL_LABEL);
         }

         if (stack.getItem() == Items.PHANTOM_MEMBRANE && loreContains(stack, DIVINE_AURA_CAST_LORE)) {
            return result(stack, DIVINE_AURA_LABEL);
         }

         if (stack.getItem() == Items.SNOWBALL && loreContains(stack, ICE_SPHERE_CAST_LORE)) {
            return result(stack, FREEZING_SNOWBALL_LABEL);
         }

         if (stack.getItem() == Items.NETHERITE_INGOT) {
            return result(stack, NETHERITE_INGOT_LABEL);
         }

         if (stack.getItem() == Items.NETHERITE_SCRAP) {
            return classifyTrapScrap(stack);
         }

         if (stack.getItem() == Items.ANCIENT_DEBRIS) {
            return result(stack, ANCIENT_DEBRIS_LABEL);
         }

         if (stack.getItem() == Items.EMERALD_ORE) {
            return result(stack, EMERALD_ORE_LABEL);
         }

         if (stack.getItem() == Items.GOLD_BLOCK) {
            return result(stack, GOLD_BLOCK_LABEL);
         }

         if (stack.getItem() == Items.ELYTRA && stack.has(DataComponents.UNBREAKABLE)) {
            return result(stack, UNBREAKABLE_ELYTRA_LABEL);
         }

         if (stack.getItem() == Items.ENCHANTED_BOOK) {
            String componentsText = componentsDescription(stack);
            if (componentsText != null && componentsText.contains(MENDING_COMPONENT_MARKER)) {
               return result(stack, MENDING_BOOK_LABEL);
            }
         }

         if (stack.getItem() == Items.IRON_NUGGET && loreContains(stack, SILVER_CURRENCY_LORE)) {
            return result(stack, SILVER_LABEL);
         } else if (stack.getItem() == Items.ENDERMAN_SPAWN_EGG) {
            return result(stack, ENDERMAN_EGG_LABEL);
         } else if (stack.getItem() == Items.WARDEN_SPAWN_EGG) {
            return result(stack, WARDEN_EGG_LABEL);
         } else if (stack.getItem() == Items.END_PORTAL_FRAME && loreContains(stack, UNDERWORLD_PORTAL_LORE)) {
            return result(stack, UNDEAD_ALTAR_LABEL);
         } else if (stack.getItem() == Items.CHAIN_COMMAND_BLOCK) {
            return result(stack, REGION_25X25_LABEL);
         } else if (stack.getItem() == Items.REDSTONE_TORCH && loreContains(stack, AIRDROP_SIGNAL_LORE)) {
            return result(stack, AIRDROP_LABEL);
         } else if (stack.getItem() == Items.FEATHER && loreContains(stack, FLY_ACCESS_LORE)) {
            return result(stack, FLIGHT_MODIFIER_LABEL);
         } else if (stack.getItem() == Items.AMETHYST_SHARD && loreContains(stack, FIX_ACCESS_LORE)) {
            return result(stack, REPAIR_MODIFIER_LABEL);
         } else if (stack.getItem() == Items.GUARDIAN_SPAWN_EGG) {
            return result(stack, GUARDIAN_EGG_LABEL);
         } else if (stack.getItem() == Items.BREEZE_SPAWN_EGG) {
            return result(stack, BREEZE_EGG_LABEL);
         } else if (stack.getItem() == Items.VILLAGER_SPAWN_EGG) {
            return result(stack, VILLAGER_EGG_LABEL);
         } else {
            return stack.getItem() == Items.ZOMBIE_VILLAGER_SPAWN_EGG ? result(stack, ZOMBIE_VILLAGER_EGG_LABEL) : null;
         }
      } else {
         return null;
      }
   }

   private static AutoSell.TargetResult classifyHelmet(ItemStack stack) {
      ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
      if (enchantments == null) {
         return null;
      } else {
         int thorns = sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.THORNS);
         boolean crusher = sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.UNBREAKING) >= 5
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.PROJECTILE_PROTECTION) >= 5
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.BLAST_PROTECTION) >= 5
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.PROTECTION) >= 5
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.MENDING) >= 1
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.FIRE_PROTECTION) >= 5
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.RESPIRATION) >= 3
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.AQUA_AFFINITY) >= 1
            && (thorns == 0 || thorns >= 3);
         if (crusher) {
            return result(stack, CRUSHER_HELMET_LABEL);
         } else if (sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.MENDING) >= 1
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.PROTECTION) == 5) {
            return result(stack, PROTECTION_FIVE_MENDING_HELMET_LABEL);
         } else {
            return sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.MENDING) >= 1
                  && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.PROTECTION) == 4
               ? result(stack, PROTECTION_FOUR_MENDING_HELMET_LABEL)
               : null;
         }
      }
   }

   private static AutoSell.TargetResult classifySword(ItemStack stack) {
      AutoSell.TargetResult crusherResult = classifyCrusherSword(stack);
      if (crusherResult != null) {
         return crusherResult;
      } else {
         ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
         if (enchantments == null) {
            return null;
         } else if (sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.SHARPNESS) != 7) {
            return null;
         } else {
            ItemLore lore = stack.get(DataComponents.LORE);
            if (lore == null) {
               return null;
            } else {
               return sg.AuctionPurchaseRules.hasCrusherSwordLore(stack) ? null : result(stack, NETHERITE_SWORD_LABEL);
            }
         }
      }
   }

   private static AutoSell.TargetResult classifyTrapScrap(ItemStack stack) {
      return loreContains(stack, UNBREAKABLE_CAGE_CAST_LORE) ? result(stack, TRAP_LABEL) : null;
   }

   private static AutoSell.TargetResult classifyCrossbow(ItemStack stack) {
      ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
      ItemLore lore = stack.get(DataComponents.LORE);
      if (enchantments != null && lore != null) {
         boolean crusher = sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.PIERCING) >= 5
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.MULTISHOT) >= 1
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.UNBREAKING) >= 3
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.MENDING) >= 1
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.QUICK_CHARGE) >= 3;
         return !crusher ? null : result(stack, CRUSHER_CROSSBOW_LABEL);
      } else {
         return null;
      }
   }

   private static AutoSell.TargetResult classifyLeggings(ItemStack stack) {
      ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
      if (enchantments == null) {
         return null;
      } else {
         int thorns = sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.THORNS);
         boolean crusher = sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.BLAST_PROTECTION) >= 5
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.PROTECTION) >= 5
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.FIRE_PROTECTION) >= 5
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.PROJECTILE_PROTECTION) >= 5
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.UNBREAKING) >= 5
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.MENDING) >= 1
            && (thorns == 0 || thorns >= 3);
         if (crusher) {
            return result(stack, CRUSHER_LEGGINGS_LABEL);
         } else if (sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.MENDING) >= 1
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.PROTECTION) == 5) {
            return result(stack, PROTECTION_FIVE_MENDING_LEGGINGS_LABEL);
         } else {
            return sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.MENDING) >= 1
                  && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.PROTECTION) == 4
               ? result(stack, PROTECTION_FOUR_MENDING_LEGGINGS_LABEL)
               : null;
         }
      }
   }

   private static AutoSell.TargetResult classifyTrident(ItemStack stack) {
      ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
      ItemLore lore = stack.get(DataComponents.LORE);
      if (enchantments != null && lore != null) {
         boolean crusher = sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.IMPALING) >= 5
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.UNBREAKING) >= 5
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.LOYALTY) >= 3
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.MENDING) >= 1
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.CHANNELING) >= 1
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.FIRE_ASPECT) >= 2
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.SHARPNESS) >= 7;
         return !crusher ? null : result(stack, CRUSHER_TRIDENT_LABEL);
      } else {
         return null;
      }
   }

   private static boolean matchesPaladinPotion(PotionContents contents) {
      boolean resistance = false;
      boolean fireResistance = false;
      boolean healthBoostThree = false;
      boolean invisibility = false;

      for (MobEffectInstance effect : contents.customEffects()) {
         MobEffect effectType = effect.getEffect().value();
         if (effectType == MobEffects.DAMAGE_RESISTANCE.value()) {
            resistance = true;
         }

         if (effectType == MobEffects.FIRE_RESISTANCE.value()) {
            fireResistance = true;
         }

         if (effectType == MobEffects.HEALTH_BOOST.value() && effect.getAmplifier() >= 2) {
            healthBoostThree = true;
         }

         if (effectType == MobEffects.INVISIBILITY.value()) {
            invisibility = true;
         }
      }

      return resistance && fireResistance && healthBoostThree && invisibility;
   }

   private static AutoSell.TargetResult classifyTalisman(ItemStack stack) {
      if (loreContains(stack, LEGENDARY_SYMBOL_LORE)) {
         return result(stack, CRUSHER_TALISMAN_LABEL);
      } else if (loreContains(stack, PUNISHER_VERDICT_LORE)) {
         return result(stack, PUNISHER_TALISMAN_LABEL);
      } else if (loreContains(stack, WHIRLWIND_UNREST_LORE)) {
         return result(stack, WHIRLWIND_TALISMAN_LABEL);
      } else if (loreContains(stack, TYRANT_SUPPRESSION_LORE)) {
         return result(stack, TYRANT_TALISMAN_LABEL);
      } else if (loreContains(stack, DISCORD_CHAOS_LORE)) {
         return result(stack, DISCORD_TALISMAN_LABEL);
      } else if (loreContains(stack, DEMON_RAGE_LORE)) {
         return result(stack, DEMON_TALISMAN_LABEL);
      } else if (loreContains(stack, FURY_AGGRESSION_LORE)) {
         return result(stack, FURY_TALISMAN_LABEL);
      } else {
         return loreContains(stack, DARKNESS_LORE) ? result(stack, DARKNESS_TALISMAN_LABEL) : null;
      }
   }

   private static boolean loreContains(ItemStack stack, String text) {
      return sg.AuctionPurchaseRules.hasCachedLoreText(stack, text);
   }

   private static boolean matchesHolyWater(PotionContents contents) {
      boolean regenerationTwo = false;
      boolean invisibilityTwo = false;
      boolean healingTwo = false;

      for (MobEffectInstance effect : contents.customEffects()) {
         MobEffect effectType = effect.getEffect().value();
         if (effectType == MobEffects.REGENERATION.value() && effect.getAmplifier() >= 1) {
            regenerationTwo = true;
         }

         if (effectType == MobEffects.INVISIBILITY.value() && effect.getAmplifier() >= 1) {
            invisibilityTwo = true;
         }

         if (effectType == MobEffects.HEAL.value() && effect.getAmplifier() >= 1) {
            healingTwo = true;
         }
      }

      return regenerationTwo && invisibilityTwo && healingTwo;
   }

   private static AutoSell.TargetResult classifyPickaxe(ItemStack stack) {
      ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
      ItemLore lore = stack.get(DataComponents.LORE);
      if (enchantments != null && lore != null) {
         boolean crusherEnchantments = sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.EFFICIENCY) >= 10
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.FORTUNE) >= 5
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.UNBREAKING) >= 5
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.MENDING) >= 1;
         if (!crusherEnchantments) {
            return null;
         }

         String componentsText = componentsDescription(stack);
         if (componentsText == null) {
            return null;
         }

         boolean customEnchantments = componentsText.contains(BULLDOZER_TWO_COMPONENT_MARKER)
            && componentsText.contains(EXPERIENCED_THREE_COMPONENT_MARKER)
            && componentsText.contains(MAGNET_COMPONENT_MARKER)
            && componentsText.contains(AUTO_SMELT_COMPONENT_MARKER)
            && componentsText.contains(WEB_COMPONENT_MARKER)
            && componentsText.contains(PINGER_COMPONENT_MARKER);
         return !customEnchantments ? null : result(stack, CRUSHER_PICKAXE_LABEL);
      } else {
         return null;
      }
   }

   private static AutoSell.TargetResult classifySphere(ItemStack stack) {
      if (loreContains(stack, ARES_SPIRIT_LORE)) {
         return result(stack, ARES_SPHERE_LABEL);
      } else if (loreContains(stack, BEAST_POWER_LORE)) {
         return result(stack, BEAST_SPHERE_LABEL);
      } else if (loreContains(stack, ERIS_COLD_LORE)) {
         return result(stack, ERIS_SPHERE_LABEL);
      } else if (loreContains(stack, HYDRA_VITALITY_LORE)) {
         return result(stack, HYDRA_SPHERE_LABEL);
      } else if (loreContains(stack, ICARUS_WILL_LORE)) {
         return result(stack, ICARUS_SPHERE_LABEL);
      } else if (loreContains(stack, SATYR_WHISPER_LORE)) {
         return result(stack, SATYR_SPHERE_LABEL);
      } else if (loreContains(stack, CHAOS_REALITY_LORE)) {
         return result(stack, CHAOS_SPHERE_LABEL);
      } else if (loreContains(stack, TITAN_POWER_LORE)) {
         return result(stack, TITAN_SPHERE_LABEL);
      } else {
         return stack.get(DataComponents.ATTRIBUTE_MODIFIERS) != null ? result(stack, ATHENA_SPHERE_LABEL) : null;
      }
   }

   private static AutoSell.TargetResult classifyLockpick(ItemStack stack) {
      if (loreContains(stack, RESOURCE_LOCKPICK_LORE)) {
         return result(stack, RESOURCE_LOCKPICK_LABEL);
      } else {
         return loreContains(stack, SPHERE_LOCKPICK_LORE) ? result(stack, SPHERE_LOCKPICK_LABEL) : null;
      }
   }

   private static AutoSell.TargetResult classifyBoots(ItemStack stack) {
      ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
      if (enchantments == null) {
         return null;
      } else {
         int thorns = sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.THORNS);
         boolean crusher = sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.BLAST_PROTECTION) >= 5
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.PROTECTION) >= 5
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.FEATHER_FALLING) >= 4
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.FIRE_PROTECTION) >= 5
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.UNBREAKING) >= 5
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.PROJECTILE_PROTECTION) >= 5
            && (thorns == 0 || thorns >= 3)
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.SOUL_SPEED) >= 3
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.MENDING) >= 1
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.DEPTH_STRIDER) >= 3;
         if (crusher) {
            return result(stack, CRUSHER_BOOTS_LABEL);
         } else if (sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.MENDING) >= 1
            && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.PROTECTION) == 5) {
            return result(stack, PROTECTION_FIVE_MENDING_BOOTS_LABEL);
         } else {
            return sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.MENDING) >= 1
                  && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.PROTECTION) == 4
               ? result(stack, PROTECTION_FOUR_MENDING_BOOTS_LABEL)
               : null;
         }
      }
   }

   private static String componentsDescription(ItemStack stack) {
      return BritvaClient.getStackComponentsText(stack);
   }

   private static AutoSell.TargetResult result(ItemStack stack, String label) {
      return new AutoSell.TargetResult(stack, sg.AuctionItemNames.canonicalize(label), false);
   }

   private static AutoSell.TargetResult classifyCaseKey(ItemStack stack) {
      if (loreContains(stack, PRIVILEGE_CASE_LORE)) {
         return result(stack, PRIVILEGE_CASE_KEY_LABEL);
      } else {
         return loreContains(stack, TOKEN_CASE_LORE) ? result(stack, TOKEN_CASE_KEY_LABEL) : null;
      }
   }

   private static AutoSell.TargetResult classifyCrusherSword(ItemStack stack) {
      ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
      ItemLore lore = stack.get(DataComponents.LORE);
      boolean crusher = enchantments != null
         && lore != null
         && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.SHARPNESS) == 7
         && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.SMITE) == 7
         && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.SWEEPING_EDGE) == 3
         && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.FIRE_ASPECT) == 2
         && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.LOOTING) == 5
         && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.UNBREAKING) == 5
         && sg.AuctionPurchaseRules.enchantmentLevel(stack, Enchantments.MENDING) == 1
         && sg.AuctionPurchaseRules.hasCrusherSwordLore(stack);
      return !crusher ? null : result(stack, CRUSHER_SWORD_LABEL);
   }

   private static AutoSell.TargetResult classifyTnt(ItemStack stack) {
      if (loreContains(stack, WHITE_TNT_POWER_LORE) && !loreContains(stack, WHITE_TNT_OBSIDIAN_EXCLUSION_LORE)) {
         return result(stack, WHITE_TNT_LABEL);
      } else {
         return loreContains(stack, BLACK_TNT_POWER_LORE) && loreContains(stack, BLACK_TNT_OBSIDIAN_LORE) ? result(stack, BLACK_TNT_LABEL) : null;
      }
   }

   private static boolean matchesSleepingPotion(PotionContents contents) {
      boolean weaknessTwo = false;
      boolean miningFatigueTwo = false;
      boolean witherThree = false;
      boolean blindness = false;

      for (MobEffectInstance effect : contents.customEffects()) {
         MobEffect effectType = effect.getEffect().value();
         if (effectType == MobEffects.WEAKNESS.value() && effect.getAmplifier() >= 1) {
            weaknessTwo = true;
         }

         if (effectType == MobEffects.DIG_SLOWDOWN.value() && effect.getAmplifier() >= 1) {
            miningFatigueTwo = true;
         }

         if (effectType == MobEffects.WITHER.value() && effect.getAmplifier() >= 2) {
            witherThree = true;
         }

         if (effectType == MobEffects.BLINDNESS.value()) {
            blindness = true;
         }
      }

      return weaknessTwo && miningFatigueTwo && witherThree && blindness;
   }
}
