package sg;

import britva.client.autobuy.AutoBuyItemRegistry;

import britva.client.autobuy.AutoBuyItem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;

public final class VolcanoLootCatalog {
   public static final String GUNPOWDER_ID = "vb_gunpowder";
   public static final String MEMBRANE_ID = "vb_membrane";
   public static final String SHELL_ID = "vb_shell";
   public static final String DYE_ID = "vb_dye";
   private static final Set<String> PRIORITIZED_BUILTIN_IDS = Set.of(sg.VolcanoLootCatalog.PRIORITIZED_CLAP_POTION_ID, sg.VolcanoLootCatalog.PRIORITIZED_RAD_POTION_ID);
   private static List<sg.LootItemCatalog.Entry> autoBuyEntries;
   private static List<sg.LootItemCatalog.Entry> cachedEntries;
   private static final Map<String, sg.LootItemCatalog.Entry> autoBuyEntriesById = new HashMap<>();
   private static List<sg.LootItemCatalog.Entry> fallbackEntries = List.of();
   private static final String SPECIAL_ITEM_NAME_FRAGMENT = "упс";
   private static final String GUNPOWDER_KEY = "vb_gunpowder";
   private static final String MEMBRANE_KEY = "vb_membrane";
   private static final String SHELL_KEY = "vb_shell";
   private static final String DYE_KEY = "vb_dye";
   private static final String SPHERE_NAME_PREFIX = "Сфера ";
   private static final String EXCLUDED_SPHERE_NAME_FRAGMENT = "Афин";
   private static final String SPHERE_ID_PREFIX = "vb_sphere_";
   private static final String SPHERE_MATCH_FRAGMENT = "сфера";
   private static final String TALISMAN_NAME_PREFIX = "Талисман ";
   private static final String EXCLUDED_PUNISHER_NAME_FRAGMENT = "Карател";
   private static final String EXCLUDED_CRUSHER_NAME_FRAGMENT = "Крушител";
   private static final String TALISMAN_ID_PREFIX = "vb_talisman_";
   private static final String TALISMAN_MATCH_FRAGMENT = "талисман";
   private static final String POTION_NAME_FRAGMENT = "зелье";
   private static final int TEMPLATE_RGB_MASK = 16777215;
   private static final String WHITESPACE_PATTERN = "\\s+";
   private static final int STACK_RGB_MASK = 16777215;
   private static final String PRIORITIZED_CLAP_POTION_ID = "potion_clap";
   private static final String PRIORITIZED_RAD_POTION_ID = "potion_rad";

   static String normalizedStackName(ItemStack stack) {
      String lowercaseName = stack.getHoverName().getString().toLowerCase(Locale.ROOT);
      StringBuilder normalizedName = new StringBuilder(lowercaseName.length());

      for (int index = 0; index < lowercaseName.length(); index++) {
         char character = lowercaseName.charAt(index);
         if (character == 167) {
            index++;
         } else if (Character.isLetterOrDigit(character)) {
            normalizedName.append(character);
         }
      }

      return normalizedName.toString();
   }

   public static String specialItemId(Item item) {
      if (item == Items.GUNPOWDER) {
         return GUNPOWDER_KEY;
      } else if (item == Items.PHANTOM_MEMBRANE) {
         return MEMBRANE_KEY;
      } else if (item == Items.NAUTILUS_SHELL) {
         return SHELL_KEY;
      } else {
         return item == Items.GRAY_DYE ? DYE_KEY : null;
      }
   }

   public static synchronized List<sg.LootItemCatalog.Entry> autoBuyEntries() {
      if (autoBuyEntries != null) {
         return autoBuyEntries;
      }

      List<sg.LootItemCatalog.Entry> entries = new ArrayList<>();
      List<AutoBuyItem> registryItems = new ArrayList<>(AutoBuyItemRegistry.getItems());

      for (AutoBuyItem sphere : registryItems) {
         if (sphere.getItem() == Items.PLAYER_HEAD
            && sphere.getName().startsWith(SPHERE_NAME_PREFIX)
            && !sphere.getName().contains(EXCLUDED_SPHERE_NAME_FRAGMENT)) {
            entries.add(createNamedEntry(SPHERE_ID_PREFIX, sphere, SPHERE_MATCH_FRAGMENT));
         }
      }

      for (AutoBuyItem talisman : registryItems) {
         String talismanName = talisman.getName();
         if (talisman.getItem() == Items.TOTEM_OF_UNDYING
            && talismanName.startsWith(TALISMAN_NAME_PREFIX)
            && !talismanName.contains(EXCLUDED_PUNISHER_NAME_FRAGMENT)
            && !talismanName.contains(EXCLUDED_CRUSHER_NAME_FRAGMENT)) {
            entries.add(createNamedEntry(TALISMAN_ID_PREFIX, talisman, TALISMAN_MATCH_FRAGMENT));
         }
      }

      for (AutoBuyItem potion : registryItems) {
         if (potion.getItem() == Items.SPLASH_POTION && potion.hasPotionColor()) {
            entries.add(createPotionEntry(potion));
         }
      }

      if (registryItems.isEmpty()) {
         return List.of();
      }

      autoBuyEntriesById.clear();

      for (sg.LootItemCatalog.Entry entry : entries) {
         autoBuyEntriesById.put(entry.id(), entry);
      }

      autoBuyEntries = List.copyOf(entries);
      return autoBuyEntries;
   }

   public static synchronized List<sg.LootItemCatalog.Entry> entries() {
      ensureEntries();
      return cachedEntries != null ? cachedEntries : fallbackEntries;
   }

   private static sg.LootItemCatalog.Entry createNamedEntry(String idPrefix, AutoBuyItem autoBuyItem, String nameFragment) {
      String nameStem = normalizedLastWordStem(autoBuyItem.getName());
      Item item = autoBuyItem.getItem();
      return new sg.LootItemCatalog.Entry(
         idPrefix + nameStem,
         sg.AutoBuyItemTemplates.getDisplayStack(autoBuyItem),
         autoBuyItem.getName(),
         true,
         candidateStack -> {
            if (!candidateStack.is(item)) {
               return false;
            }

            String candidateName = normalizedStackName(candidateStack);
            return candidateName.contains(nameFragment) && candidateName.contains(nameStem);
         }
      );
   }

   private VolcanoLootCatalog() {
   }

   public static boolean matchesSelection(ItemStack stack, Predicate<String> selectedId) {
      if (stack != null && !stack.isEmpty()) {
         if (specialItemId(stack.getItem()) != null && normalizedStackName(stack).contains(SPECIAL_ITEM_NAME_FRAGMENT)) {
            return true;
         }

         List<sg.LootItemCatalog.Entry> entries;
         synchronized (sg.VolcanoLootCatalog.class) {
            ensureEntries();
            entries = autoBuyEntries;
         }

         for (sg.LootItemCatalog.Entry entry : entries) {
            if (entry.match().test(stack)) {
               return selectedId.test(entry.id());
            }
         }

         Boolean builtinMatch = sg.LootItemCatalog.isSelectedForLoot(stack, selectedId);
         return builtinMatch != null && builtinMatch;
      } else {
         return false;
      }
   }

   private static sg.LootItemCatalog.Entry createPotionEntry(AutoBuyItem autoBuyItem) {
      String potionName = lettersAndDigits(autoBuyItem.getName().toLowerCase(Locale.ROOT)).replace(POTION_NAME_FRAGMENT, "");
      String nameStem = potionName.length() > 5
         ? potionName.substring(0, potionName.length() - 1)
         : potionName;
      int templateRgb = autoBuyItem.getPotionColor() & TEMPLATE_RGB_MASK;
      return new sg.LootItemCatalog.Entry(
         "vb_potion_" + nameStem,
         sg.AutoBuyItemTemplates.getDisplayStack(autoBuyItem),
         autoBuyItem.getName(),
         true,
         candidateStack -> {
            if (!candidateStack.is(Items.SPLASH_POTION)) {
               return false;
            }

            PotionContents contents = candidateStack.get(DataComponents.POTION_CONTENTS);
            return contents != null
                  && contents.customColor().isPresent()
                  && (contents.customColor().get() & STACK_RGB_MASK) == templateRgb
               ? true
               : !nameStem.isEmpty() && normalizedStackName(candidateStack).contains(nameStem);
         }
      );
   }

   private static void ensureEntries() {
      if (cachedEntries == null) {
         List<sg.LootItemCatalog.Entry> generatedEntries = new ArrayList<>(autoBuyEntries());
         List<AutoBuyItem> registryItems = new ArrayList<>(AutoBuyItemRegistry.getItems());
         List<sg.LootItemCatalog.Entry> combinedEntries = new ArrayList<>(generatedEntries);
         List<sg.LootItemCatalog.Entry> remainingBuiltinEntries = new ArrayList<>();
         Set<String> generatedIds = new HashSet<>();

         for (sg.LootItemCatalog.Entry generatedEntry : generatedEntries) {
            generatedIds.add(generatedEntry.id());
         }

         for (sg.LootItemCatalog.Entry builtinEntry : sg.LootItemCatalog.entries()) {
            if (!generatedIds.contains(builtinEntry.id())) {
               if (PRIORITIZED_BUILTIN_IDS.contains(builtinEntry.id())) {
                  combinedEntries.add(builtinEntry);
               } else {
                  remainingBuiltinEntries.add(builtinEntry);
               }
            }
         }

         combinedEntries.addAll(remainingBuiltinEntries);
         if (registryItems.isEmpty()) {
            fallbackEntries = List.copyOf(combinedEntries);
         } else {
            cachedEntries = List.copyOf(combinedEntries);
         }
      }
   }

   private static String normalizedLastWordStem(String name) {
      String[] words = name.trim().split(WHITESPACE_PATTERN);
      String lastWord = lettersAndDigits(words[words.length - 1].toLowerCase(Locale.ROOT));
      return lastWord.length() > 4
         ? lastWord.substring(0, lastWord.length() - 1)
         : lastWord;
   }

   public static synchronized boolean defaultEnabled(String id) {
      ensureEntries();
      sg.LootItemCatalog.Entry entry = autoBuyEntriesById.get(id);
      return entry != null ? entry.on() : sg.LootItemCatalog.isDefaultEnabled(id);
   }

   private static String lettersAndDigits(String text) {
      StringBuilder result = new StringBuilder(text.length());

      for (int index = 0; index < text.length(); index++) {
         char character = text.charAt(index);
         if (Character.isLetterOrDigit(character)) {
            result.append(character);
         }
      }

      return result.toString();
   }
}
