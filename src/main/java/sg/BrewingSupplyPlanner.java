package sg;

import britva.client.BritvaClient;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;

public final class BrewingSupplyPlanner {
   public static final int Йм = 4;
   private static final Map<Item, String> INGREDIENT_LABELS = Map.ofEntries(
      Map.entry(Items.GLASS, sg.BrewingSupplyPlanner.GLASS_LABEL),
      Map.entry(Items.BLAZE_ROD, sg.BrewingSupplyPlanner.BLAZE_ROD_LABEL),
      Map.entry(Items.BLAZE_POWDER, sg.BrewingSupplyPlanner.BLAZE_POWDER_LABEL),
      Map.entry(Items.NETHER_WART, sg.BrewingSupplyPlanner.NETHER_WART_LABEL),
      Map.entry(Items.GLOWSTONE_DUST, sg.BrewingSupplyPlanner.GLOWSTONE_LABEL),
      Map.entry(Items.GOLDEN_CARROT, sg.BrewingSupplyPlanner.GOLDEN_CARROT_LABEL),
      Map.entry(Items.FERMENTED_SPIDER_EYE, sg.BrewingSupplyPlanner.FERMENTED_SPIDER_EYE_LABEL),
      Map.entry(Items.GLASS_BOTTLE, sg.BrewingSupplyPlanner.GLASS_BOTTLE_LABEL),
      Map.entry(Items.SUGAR, sg.BrewingSupplyPlanner.SUGAR_LABEL),
      Map.entry(Items.SUGAR_CANE, sg.BrewingSupplyPlanner.SUGAR_CANE_LABEL),
      Map.entry(Items.MAGMA_CREAM, sg.BrewingSupplyPlanner.MAGMA_CREAM_LABEL),
      Map.entry(Items.REDSTONE, sg.BrewingSupplyPlanner.REDSTONE_LABEL),
      Map.entry(Items.GLISTERING_MELON_SLICE, sg.BrewingSupplyPlanner.GLISTERING_MELON_LABEL),
      Map.entry(Items.GHAST_TEAR, sg.BrewingSupplyPlanner.GHAST_TEAR_LABEL)
   );
   private static final int COMMON_MATERIAL_MAX_PRICE = 200000;
   private static final int NETHER_WART_MAX_PRICE = 100000;
   private static final int SUGAR_REDSTONE_MAX_PRICE = 120000;
   private static final int SUGAR_CANE_MAX_PRICE = 150000;
   private static final int MAGMA_CREAM_MAX_PRICE = 250000;
   private static final int GOLDEN_CARROT_MAX_PRICE = 250000;
   private static final int FERMENTED_SPIDER_EYE_MAX_PRICE = 220000;
   private static final int GLOWSTONE_MAX_PRICE = 300000;
   private static final int GLISTERING_MELON_MAX_PRICE = 200000;
   private static final int UNLISTED_MAX_PRICE = Integer.MAX_VALUE;
   private static final String GLASS_LABEL = "Стекло";
   private static final String BLAZE_ROD_LABEL = "Палка ифрита";
   private static final String BLAZE_POWDER_LABEL = "Огненный порошок";
   private static final String NETHER_WART_LABEL = "Незерский нарост";
   private static final String GLOWSTONE_LABEL = "Светокаменная пыль";
   private static final String GOLDEN_CARROT_LABEL = "Золотая морковь";
   private static final String FERMENTED_SPIDER_EYE_LABEL = "Маринованный паучий глаз";
   private static final String GLASS_BOTTLE_LABEL = "Бутылочка";
   private static final String SUGAR_LABEL = "Сахар";
   private static final String SUGAR_CANE_LABEL = "Тростник";
   private static final String MAGMA_CREAM_LABEL = "Сгусток магмы";
   private static final String REDSTONE_LABEL = "Редстоуновая пыль";
   private static final String GLISTERING_MELON_LABEL = "Сверкающий ломтик арбуза";
   private static final String GHAST_TEAR_LABEL = "Слеза гаста";

   public static int availableBottles(sg.BrewingSupplyPlanner.InventoryState inventory) {
      return inventory.emptyBottles + inventory.waterBottles;
   }

   private static int missingStandBottles(sg.BrewingStandLogic.BrewView stand) {
      return sg.BrewingStandLogic.canFillWithWater(stand) ? Math.max(0, 3 - filledStandBottles(stand)) : 0;
   }

   public static boolean matchesFinalPotion(ItemStack stack, sg.BrewingSupplyPlanner.PotionRecipe recipe) {
      return matchesStagePotion(stack, recipe, recipe.finalStage());
   }

   public static String ingredientLabel(Item ingredient) {
      return INGREDIENT_LABELS.getOrDefault(ingredient, ingredient.getDefaultInstance().getDisplayName().getString());
   }

   public static boolean matchesStageOnePotion(ItemStack stack, sg.BrewingSupplyPlanner.PotionRecipe recipe) {
      return matchesStagePotion(stack, recipe, 1);
   }

   public static boolean needsBottleHandling(int minEmptyBottles, int maxWaterBottles, sg.BrewingSupplyPlanner.InventoryState inventory) {
      return inventory != null && (inventory.emptyBottles < minEmptyBottles || inventory.waterBottles > maxWaterBottles);
   }

   private static void countStack(
      sg.BrewingSupplyPlanner.InventoryState inventory, ItemStack stack, sg.BrewingSupplyPlanner.PotionRecipe recipe
   ) {
      if (!stack.isEmpty()) {
         int count = stack.getCount();
         Item item = stack.getItem();
         int stage = recipe.ingredientStage(item);
         if (stage >= 0) {
            inventory.ingredientCounts[stage] = inventory.ingredientCounts[stage] + count;
         }

         if (item == Items.GLASS) {
            inventory.glass += count;
         }

         if (item == Items.BLAZE_POWDER) {
            inventory.blazePowder += count;
         }

         if (item == Items.BLAZE_ROD) {
            inventory.blazeRods += count;
         }

         if (item == Items.SUGAR_CANE) {
            inventory.sugarCane += count;
         }

         if (item == Items.GLASS_BOTTLE) {
            inventory.emptyBottles += count;
         } else if (isWaterBottle(stack)) {
            inventory.waterBottles += count;
         } else if (matchesFinalPotion(stack, recipe)) {
            inventory.finishedPotions += count;
         }
      }
   }

   private static int missingBottleGlass(int bottlesNeeded, int glassAvailable) {
      return bottlesNeeded <= 0 ? 0 : Math.max(0, roundUpToBottleBatch(bottlesNeeded) - glassAvailable);
   }

   public static int defaultMaxBuyPrice(Item ingredient) {
      if (ingredient == Items.GLASS || ingredient == Items.BLAZE_ROD || ingredient == Items.BLAZE_POWDER) {
         return COMMON_MATERIAL_MAX_PRICE;
      } else if (ingredient == Items.NETHER_WART) {
         return NETHER_WART_MAX_PRICE;
      } else if (ingredient == Items.SUGAR || ingredient == Items.REDSTONE) {
         return SUGAR_REDSTONE_MAX_PRICE;
      } else if (ingredient == Items.SUGAR_CANE) {
         return SUGAR_CANE_MAX_PRICE;
      } else if (ingredient == Items.MAGMA_CREAM) {
         return MAGMA_CREAM_MAX_PRICE;
      } else if (ingredient == Items.GOLDEN_CARROT) {
         return GOLDEN_CARROT_MAX_PRICE;
      } else if (ingredient == Items.FERMENTED_SPIDER_EYE) {
         return FERMENTED_SPIDER_EYE_MAX_PRICE;
      } else if (ingredient == Items.GLOWSTONE_DUST) {
         return GLOWSTONE_MAX_PRICE;
      } else if (ingredient == Items.GLISTERING_MELON_SLICE) {
         return GLISTERING_MELON_MAX_PRICE;
      } else {
         return ingredient == Items.GHAST_TEAR ? 20000 : UNLISTED_MAX_PRICE;
      }
   }

   public static int ingredientCount(
      sg.BrewingSupplyPlanner.InventoryState inventory, sg.BrewingSupplyPlanner.PotionRecipe recipe, Item ingredient
   ) {
      if (ingredient == Items.GLASS) {
         return inventory.glass;
      }

      if (ingredient == Items.GLASS_BOTTLE) {
         return inventory.emptyBottles;
      }

      if (ingredient == Items.BLAZE_POWDER) {
         return inventory.blazePowder;
      }

      if (ingredient == Items.BLAZE_ROD) {
         return inventory.blazeRods;
      }

      if (ingredient == Items.SUGAR_CANE) {
         return inventory.sugarCane;
      }

      int stage = recipe.ingredientStage(ingredient);
      return stage >= 0 ? inventory.ingredientCount(stage) : 0;
   }

   public static boolean matchesIngredientLabel(Item ingredient, String label) {
      if (label != null && !label.isBlank()) {
         String normalized = normalizeLabel(label);
         return normalized.equals(normalizeLabel(ingredientLabel(ingredient)))
            || normalized.equals(normalizeLabel(ingredient.getDefaultInstance().getDisplayName().getString()));
      } else {
         return false;
      }
   }

   public static boolean isWaterBottle(ItemStack stack) {
      if (!stack.isEmpty() && stack.getItem() == Items.POTION) {
         PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
         if (contents == null) {
            return false;
         }

         if (contents.hasEffects()) {
            return false;
         }

         Optional<Holder<Potion>> potion = contents.potion();
         return potion.isPresent() && potion.get().is(Potions.WATER);
      } else {
         return false;
      }
   }

   private static int roundUpToBottleBatch(int count) {
      return count <= 0 ? 0 : (count + 2) / 3 * 3;
   }

   public static int availableBlazePowder(sg.BrewingSupplyPlanner.InventoryState inventory) {
      return inventory.blazePowder + inventory.blazeRods * 2;
   }

   public static boolean needsBlazePowderCraft(sg.BrewingSupplyPlanner.InventoryState inventory, sg.BrewingSupplyPlanner.RequireState requirements) {
      return inventory.blazeRods > 0 && inventory.blazePowder < requirements.blazePowderNeeded;
   }

   private static String normalizeLabel(String label) {
      return label == null ? "" : label.toLowerCase(Locale.ROOT).trim().replace('ё', 'е');
   }

   private static void countCraftingGrid(
      sg.BrewingSupplyPlanner.InventoryState inventory,
      sg.BrewingSupplyPlanner.PotionRecipe recipe,
      AbstractContainerMenu menu
   ) {
      if (menu instanceof CraftingMenu) {
         for (int slot = 1; slot <= 9; slot++) {
            countStack(inventory, menu.getSlot(slot).getItem(), recipe);
         }
      }
   }

   public static boolean matchesStageZeroPotion(ItemStack stack, sg.BrewingSupplyPlanner.PotionRecipe recipe) {
      return matchesStagePotion(stack, recipe, 0);
   }

   public static boolean needsCrafting(sg.BrewingSupplyPlanner.InventoryState inventory, sg.BrewingSupplyPlanner.RequireState requirements) {
      return needsBlazePowderCraft(inventory, requirements)
         || needsSugarCraft(inventory, requirements)
         || needsBottleCraft(inventory, requirements);
   }

   public static boolean isPotionItem(ItemStack stack) {
      Item item = stack.getItem();
      return item == Items.POTION
         || item == Items.SPLASH_POTION
         || item == Items.LINGERING_POTION;
   }

   public static boolean needsSugarCraft(sg.BrewingSupplyPlanner.InventoryState inventory, sg.BrewingSupplyPlanner.RequireState requirements) {
      return inventory.sugarCane > 0 && requirements.sugarToCraft > 0;
   }

   public static int maxBuyPrice(Item ingredient) {
      return BritvaClient.getInstance() != null
            && BritvaClient.getInstance().getModules() != null
            && BritvaClient.getInstance().getModules().getAutoBrewing() != null
         ? BritvaClient.getInstance().getModules().getAutoBrewing().maxIngredientPrice(ingredient)
         : defaultMaxBuyPrice(ingredient);
   }

   public static boolean isRecipeIngredient(Item ingredient, sg.BrewingSupplyPlanner.PotionRecipe recipe) {
      return recipe.ingredientStage(ingredient) >= 0;
   }

   public static boolean matchesStagePotion(ItemStack stack, sg.BrewingSupplyPlanner.PotionRecipe recipe, int stage) {
      return stage >= 0
         && stage < recipe.stageCount()
         && !stack.isEmpty()
         && isPotionItem(stack)
         && matchesPotion(stack, recipe.potionAt(stage));
   }

   public static boolean matchesStageTwoPotion(ItemStack stack, sg.BrewingSupplyPlanner.PotionRecipe recipe) {
      return matchesStagePotion(stack, recipe, 2);
   }

   private static boolean matchesPotion(ItemStack stack, Holder<Potion> expectedPotion) {
      if (expectedPotion == null) {
         return false;
      }

      PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
      if (contents == null) {
         return false;
      }

      Optional<Holder<Potion>> potion = contents.potion();
      return potion.isPresent() && potion.get().is(expectedPotion);
   }

   public static sg.BrewingSupplyPlanner.InventoryState scanInventory(
      Inventory inventory, sg.BrewingSupplyPlanner.PotionRecipe recipe, AbstractContainerMenu menu
   ) {
      sg.BrewingSupplyPlanner.InventoryState result = new sg.BrewingSupplyPlanner.InventoryState();

      for (int slot = 0; slot < 36; slot++) {
         countStack(result, inventory.getItem(slot), recipe);
      }

      countCraftingGrid(result, recipe, menu);
      return result;
   }

   public static sg.BrewingSupplyPlanner.RequireState calculateRequirements(
      sg.BrewingSupplyPlanner.InventoryState inventory,
      List<sg.BrewingStandLogic.BrewView> stands,
      sg.BrewingSupplyPlanner.PotionRecipe recipe
   ) {
      sg.BrewingSupplyPlanner.RequireState requirements = new sg.BrewingSupplyPlanner.RequireState();
      int totalMissingBottles = 0;
      int[] stageNeeds = new int[4];
      int blazePowderNeeded = 0;

      for (sg.BrewingStandLogic.BrewView stand : stands) {
         if (stand.phase != sg.BrewingStandLogic.StandPhase.Ready && stand.phase != sg.BrewingStandLogic.StandPhase.Blocked) {
            if (sg.BrewingStandLogic.needsFuel(stand)) {
               blazePowderNeeded++;
            }

            totalMissingBottles += missingStandBottles(stand);
            int firstStage = sg.BrewingStandLogic.nextRequiredStage(stand.phase);

            for (int stage = Math.max(0, firstStage);
               stage < recipe.stageCount();
               stage++
            ) {
               stageNeeds[stage]++;
            }
         }
      }

      int availableBottles = availableBottles(inventory);
      int availablePowder = availableBlazePowder(inventory);
      requirements.bottlesNeeded = Math.max(0, totalMissingBottles - availableBottles);
      requirements.glassDeficit = missingBottleGlass(requirements.bottlesNeeded, inventory.glass);

      for (int stageIndex = 0; stageIndex < recipe.stageCount(); stageIndex++) {
         Item ingredient = recipe.ingredientAt(stageIndex);
         if (ingredient == Items.BLAZE_POWDER) {
            blazePowderNeeded += stageNeeds[stageIndex];
         } else {
            int available = inventory.ingredientCount(stageIndex);
            int deficit = Math.max(0, stageNeeds[stageIndex] - available);
            if (ingredient == Items.SUGAR) {
               int sugarFromCane = Math.min(deficit, inventory.sugarCane);
               requirements.sugarToCraft += sugarFromCane;
               deficit -= sugarFromCane;
            }

            requirements.ingredientDeficits[stageIndex] = deficit;
         }
      }

      requirements.blazePowderNeeded = blazePowderNeeded;
      requirements.blazePowderDeficit = Math.max(0, blazePowderNeeded - availablePowder);
      return requirements;
   }

   private static int filledStandBottles(sg.BrewingStandLogic.BrewView stand) {
      return stand.waterBottleSlots + stand.stageZeroPotionSlots + stand.stageOnePotionSlots + stand.stageTwoPotionSlots;
   }

   public static boolean needsBottleCraft(sg.BrewingSupplyPlanner.InventoryState inventory, sg.BrewingSupplyPlanner.RequireState requirements) {
      return inventory.glass >= 3 && requirements.bottlesNeeded > 0;
   }

   public static class InventoryState {
      public final int[] ingredientCounts = new int[4];
      public int glass;
      public int emptyBottles;
      public int waterBottles;
      public int finishedPotions;
      public int blazePowder;
      public int blazeRods;
      public int sugarCane;

      public int ingredientCount(int stage) {
         return this.ingredientCounts[stage];
      }
   }

   public enum PotionRecipe {
      STRENGTH(
         "Сила",
         new Item[]{Items.NETHER_WART, Items.BLAZE_POWDER, Items.GLOWSTONE_DUST},
         new Holder[]{Potions.AWKWARD, Potions.STRENGTH, Potions.STRONG_STRENGTH}
      ),
      SPEED(
         "Скорость",
         new Item[]{Items.NETHER_WART, Items.SUGAR, Items.GLOWSTONE_DUST},
         new Holder[]{Potions.AWKWARD, Potions.SWIFTNESS, Potions.STRONG_SWIFTNESS}
      ),
      FIRE_RESISTANCE(
         "Огнестойкость",
         new Item[]{Items.NETHER_WART, Items.MAGMA_CREAM, Items.REDSTONE},
         new Holder[]{Potions.AWKWARD, Potions.FIRE_RESISTANCE, Potions.LONG_FIRE_RESISTANCE}
      ),
      INVISIBILITY(
         "Невидимость",
         new Item[]{Items.NETHER_WART, Items.GOLDEN_CARROT, Items.FERMENTED_SPIDER_EYE, Items.REDSTONE},
         new Holder[]{Potions.AWKWARD, Potions.NIGHT_VISION, Potions.INVISIBILITY, Potions.LONG_INVISIBILITY}
      ),
      HEALING(
         "Исцеление",
         new Item[]{Items.NETHER_WART, Items.GLISTERING_MELON_SLICE, Items.GLOWSTONE_DUST},
         new Holder[]{Potions.AWKWARD, Potions.HEALING, Potions.STRONG_HEALING}
      ),
      REGENERATION("Регенерация", new Item[]{Items.NETHER_WART, Items.GHAST_TEAR}, new Holder[]{Potions.AWKWARD, Potions.REGENERATION});

      public final String label;
      private final Item[] ingredients;
      private final Holder<Potion>[] stagePotions;

      PotionRecipe(String label, Item[] ingredients, Holder<Potion>[] stagePotions) {
         if (ingredients.length == stagePotions.length && ingredients.length > 0 && ingredients.length <= 4) {
            this.label = label;
            this.ingredients = ingredients;
            this.stagePotions = stagePotions;
         } else {
            throw new IllegalArgumentException("Invalid recipe stage count for " + label);
         }
      }

      public Item ingredientAt(int stage) {
         return stage >= 0 && stage < this.ingredients.length ? this.ingredients[stage] : Items.AIR;
      }

      public Holder<Potion> potionAt(int stage) {
         return this.stagePotions[Math.max(0, Math.min(stage, this.stagePotions.length - 1))];
      }

      public int stageCount() {
         return this.ingredients.length;
      }

      public int finalStage() {
         return this.ingredients.length - 1;
      }

      public int ingredientStage(Item ingredient) {
         for (int stage = 0; stage < this.ingredients.length; stage++) {
            if (this.ingredients[stage] == ingredient) {
               return stage;
            }
         }

         return -1;
      }

      public static String[] labels() {
         sg.BrewingSupplyPlanner.PotionRecipe[] recipes = values();
         String[] labels = new String[recipes.length];

         for (int index = 0; index < recipes.length; index++) {
            labels[index] = recipes[index].label;
         }

         return labels;
      }

      public static sg.BrewingSupplyPlanner.PotionRecipe fromLabel(String label) {
         for (sg.BrewingSupplyPlanner.PotionRecipe recipe : values()) {
            if (recipe.label.equalsIgnoreCase(label)) {
               return recipe;
            }
         }

         return STRENGTH;
      }
   }

   public static class RequireState {
      public final int[] ingredientDeficits = new int[4];
      public int bottlesNeeded;
      public int glassDeficit;
      public int blazePowderNeeded;
      public int blazePowderDeficit;
      public int sugarToCraft;
      private static final String SUMMARY_SEPARATOR = ", ";

      public int ingredientDeficit(int stage) {
         return this.ingredientDeficits[stage];
      }

      public boolean hasDeficit() {
         if (this.glassDeficit <= 0 && this.blazePowderDeficit <= 0) {
            for (int deficit : this.ingredientDeficits) {
               if (deficit > 0) {
                  return true;
               }
            }

            return false;
         } else {
            return true;
         }
      }

      public String deficitSummary(sg.BrewingSupplyPlanner.PotionRecipe recipe) {
         List<String> parts = new ArrayList<>();
         if (this.glassDeficit > 0) {
            parts.add(sg.BrewingSupplyPlanner.ingredientLabel(Items.GLASS) + " x" + this.glassDeficit);
         }

         if (this.blazePowderDeficit > 0) {
            parts.add(sg.BrewingSupplyPlanner.ingredientLabel(Items.BLAZE_POWDER) + " x" + this.blazePowderDeficit);
         }

         for (int stage = 0; stage < recipe.stageCount(); stage++) {
            if (this.ingredientDeficit(stage) > 0) {
               parts.add(
                  sg.BrewingSupplyPlanner.ingredientLabel(recipe.ingredientAt(stage)) + " x" + this.ingredientDeficit(stage)
               );
            }
         }

         return String.join(SUMMARY_SEPARATOR, parts);
      }
   }
}
