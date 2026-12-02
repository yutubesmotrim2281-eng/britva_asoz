package net.minecraft.world.item.crafting;

import com.google.common.annotations.VisibleForTesting;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.JsonOps;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;

public class RecipeManager extends SimplePreparableReloadListener<RecipeMap> implements RecipeAccess {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Map<ResourceKey<RecipePropertySet>, RecipeManager.IngredientExtractor> RECIPE_PROPERTY_SETS = Map.of(
      RecipePropertySet.SMITHING_ADDITION,
      arg0_me145eaa8063f946a -> arg0_me145eaa8063f946a instanceof SmithingRecipe local1_1_me145eaa8063f946a
         ? local1_1_me145eaa8063f946a.additionIngredient()
         : Optional.empty(),
      RecipePropertySet.SMITHING_BASE,
      arg0_m708029db91280000 -> arg0_m708029db91280000 instanceof SmithingRecipe local1_1_m708029db91280000
         ? local1_1_m708029db91280000.baseIngredient()
         : Optional.empty(),
      RecipePropertySet.SMITHING_TEMPLATE,
      arg0_md1189977e8049a36 -> arg0_md1189977e8049a36 instanceof SmithingRecipe local1_1_md1189977e8049a36
         ? local1_1_md1189977e8049a36.templateIngredient()
         : Optional.empty(),
      RecipePropertySet.FURNACE_INPUT,
      forSingleInput(RecipeType.SMELTING),
      RecipePropertySet.BLAST_FURNACE_INPUT,
      forSingleInput(RecipeType.BLASTING),
      RecipePropertySet.SMOKER_INPUT,
      forSingleInput(RecipeType.SMOKING),
      RecipePropertySet.CAMPFIRE_INPUT,
      forSingleInput(RecipeType.CAMPFIRE_COOKING)
   );
   private static final FileToIdConverter RECIPE_LISTER = FileToIdConverter.registry(Registries.RECIPE);
   private final HolderLookup.Provider registries;
   private RecipeMap recipes = RecipeMap.EMPTY;
   private Map<ResourceKey<RecipePropertySet>, RecipePropertySet> propertySets = Map.of();
   private SelectableRecipe.SingleInputSet<StonecutterRecipe> stonecutterRecipes = SelectableRecipe.SingleInputSet.empty();
   private List<RecipeManager.ServerDisplayInfo> allDisplays = List.of();
   private Map<ResourceKey<Recipe<?>>, List<RecipeManager.ServerDisplayInfo>> recipeToDisplay = Map.of();

   public RecipeManager(HolderLookup.Provider arg0_m906ffd7623f3ca4a) {
      this.registries = arg0_m906ffd7623f3ca4a;
   }

   public Map<ResourceKey<RecipePropertySet>, RecipePropertySet> getSynchronizedItemProperties() {
      return this.propertySets;
   }

   public SelectableRecipe.SingleInputSet<StonecutterRecipe> getSynchronizedStonecutterRecipes() {
      return this.stonecutterRecipes;
   }

   public <I extends RecipeInput, T extends Recipe<I>> Optional<RecipeHolder<T>> getRecipeFor(
      RecipeType<T> arg0_me3554a1a92834031, I arg1_me3554a1a92834031, Level arg2_me3554a1a92834031, @Nullable ResourceKey<Recipe<?>> arg3_me3554a1a92834031
   ) {
      RecipeHolder<T> local5_3_me3554a1a92834031 = arg3_me3554a1a92834031 != null ? this.byKeyTyped(arg0_me3554a1a92834031, arg3_me3554a1a92834031) : null;
      return this.getRecipeFor(arg0_me3554a1a92834031, arg1_me3554a1a92834031, arg2_me3554a1a92834031, local5_3_me3554a1a92834031);
   }

   public <I extends RecipeInput, T extends Recipe<I>> Optional<RecipeHolder<T>> getRecipeFor(
      RecipeType<T> arg0_mc4010f842d3d8bd5, I arg1_mc4010f842d3d8bd5, Level arg2_mc4010f842d3d8bd5, @Nullable RecipeHolder<T> arg3_mc4010f842d3d8bd5
   ) {
      return arg3_mc4010f842d3d8bd5 != null && arg3_mc4010f842d3d8bd5.value().matches(arg1_mc4010f842d3d8bd5, arg2_mc4010f842d3d8bd5)
         ? Optional.of(arg3_mc4010f842d3d8bd5)
         : this.getRecipeFor(arg0_mc4010f842d3d8bd5, arg1_mc4010f842d3d8bd5, arg2_mc4010f842d3d8bd5);
   }

   static List<Ingredient> filterDisabled(FeatureFlagSet arg0_maf35efae443acb71, List<Ingredient> arg1_maf35efae443acb71) {
      arg1_maf35efae443acb71.removeIf(arg1_ma51d8f3fbe0203db -> !isIngredientEnabled(arg0_maf35efae443acb71, arg1_ma51d8f3fbe0203db));
      return arg1_maf35efae443acb71;
   }

   public Collection<RecipeHolder<?>> getRecipes() {
      return this.recipes.values();
   }

   @Override
   public SelectableRecipe.SingleInputSet<StonecutterRecipe> stonecutterRecipes() {
      return this.stonecutterRecipes;
   }

   public static <I extends RecipeInput, T extends Recipe<I>> RecipeManager.CachedCheck<I, T> createCheck(final RecipeType<T> arg0_m2bd985181fa3cd71) {
      return new RecipeManager.CachedCheck<I, T>() {
         @Nullable
         private ResourceKey<Recipe<?>> lastRecipe;

         @Override
         public Optional<RecipeHolder<T>> getRecipeFor(I var1, ServerLevel var2) {
            RecipeManager var3 = var2.recipeAccess();
            java.util.Optional<net.minecraft.world.item.crafting.RecipeHolder<T>> var4 = var3.getRecipeFor(arg0_m2bd985181fa3cd71, var1, var2, this.lastRecipe);
            if (var4.isPresent()) {
               RecipeHolder var5 = (RecipeHolder)var4.get();
               this.lastRecipe = var5.id();
               return Optional.of(var5);
            } else {
               return Optional.empty();
            }
         }
      };
   }

   public Optional<RecipeHolder<?>> byKey(ResourceKey<Recipe<?>> arg0_m0e58b80785272d21) {
      return Optional.ofNullable(this.recipes.byKey(arg0_m0e58b80785272d21));
   }

   @Nullable
   private <T extends Recipe<?>> RecipeHolder<T> byKeyTyped(RecipeType<T> arg0_m340f6fa32c406bf5, ResourceKey<Recipe<?>> arg1_m340f6fa32c406bf5) {
      RecipeHolder<?> local3_1_m340f6fa32c406bf5 = this.recipes.byKey(arg1_m340f6fa32c406bf5);
      return (RecipeHolder<T>)(local3_1_m340f6fa32c406bf5 != null && local3_1_m340f6fa32c406bf5.value().getType().equals(arg0_m340f6fa32c406bf5)
         ? local3_1_m340f6fa32c406bf5
         : null);
   }

   @Nullable
   public RecipeManager.ServerDisplayInfo getRecipeFromDisplay(RecipeDisplayId arg0_m46ffdff88f7c2b5d) {
      return this.allDisplays.get(arg0_m46ffdff88f7c2b5d.index());
   }

   public <I extends RecipeInput, T extends Recipe<I>> Optional<RecipeHolder<T>> getRecipeFor(
      RecipeType<T> arg0_mcd9606628d399529, I arg1_mcd9606628d399529, Level arg2_mcd9606628d399529
   ) {
      return this.recipes.getRecipesFor(arg0_mcd9606628d399529, arg1_mcd9606628d399529, arg2_mcd9606628d399529).findFirst();
   }

   @Override
   public RecipePropertySet propertySet(ResourceKey<RecipePropertySet> arg0_m5eaef0de15a1b7ac) {
      return this.propertySets.getOrDefault(arg0_m5eaef0de15a1b7ac, RecipePropertySet.EMPTY);
   }

   private static List<RecipeManager.ServerDisplayInfo> unpackRecipeInfo(
      Iterable<RecipeHolder<?>> arg0_ma954cea7211a25db, FeatureFlagSet arg1_ma954cea7211a25db
   ) {
      List<RecipeManager.ServerDisplayInfo> local2_1_ma954cea7211a25db = new ArrayList<>();
      Object2IntMap<String> local3_2_ma954cea7211a25db = new Object2IntOpenHashMap<>();

      for (RecipeHolder<?> local5_4_ma954cea7211a25db : arg0_ma954cea7211a25db) {
         Recipe<?> local6_5_ma954cea7211a25db = local5_4_ma954cea7211a25db.value();
         OptionalInt local7_6_ma954cea7211a25db;
         if (local6_5_ma954cea7211a25db.group().isEmpty()) {
            local7_6_ma954cea7211a25db = OptionalInt.empty();
         } else {
            local7_6_ma954cea7211a25db = OptionalInt.of(
               local3_2_ma954cea7211a25db.computeIfAbsent(local6_5_ma954cea7211a25db.group(), arg1_m36e9c13876b5f838 -> local3_2_ma954cea7211a25db.size())
            );
         }

         Optional<List<Ingredient>> local8_9_ma954cea7211a25db;
         if (local6_5_ma954cea7211a25db.isSpecial()) {
            local8_9_ma954cea7211a25db = Optional.empty();
         } else {
            local8_9_ma954cea7211a25db = Optional.of(local6_5_ma954cea7211a25db.placementInfo().ingredients());
         }

         for (RecipeDisplay local10_13_ma954cea7211a25db : local6_5_ma954cea7211a25db.display()) {
            if (local10_13_ma954cea7211a25db.isEnabled(arg1_ma954cea7211a25db)) {
               int local11_14_ma954cea7211a25db = local2_1_ma954cea7211a25db.size();
               RecipeDisplayId local12_15_ma954cea7211a25db = new RecipeDisplayId(local11_14_ma954cea7211a25db);
               RecipeDisplayEntry local13_16_ma954cea7211a25db = new RecipeDisplayEntry(
                  local12_15_ma954cea7211a25db,
                  local10_13_ma954cea7211a25db,
                  local7_6_ma954cea7211a25db,
                  local6_5_ma954cea7211a25db.recipeBookCategory(),
                  local8_9_ma954cea7211a25db
               );
               local2_1_ma954cea7211a25db.add(new RecipeManager.ServerDisplayInfo(local13_16_ma954cea7211a25db, local5_4_ma954cea7211a25db));
            }
         }
      }

      return local2_1_ma954cea7211a25db;
   }

   private static RecipeManager.IngredientExtractor forSingleInput(RecipeType<? extends SingleItemRecipe> arg0_m79137144899756fb) {
      return arg1_m3aa90b9354765e9f -> arg1_m3aa90b9354765e9f.getType() == arg0_m79137144899756fb
            && arg1_m3aa90b9354765e9f instanceof SingleItemRecipe local2_1_m3aa90b9354765e9f
         ? Optional.of(local2_1_m3aa90b9354765e9f.input())
         : Optional.empty();
   }

   public void finalizeRecipeLoading(FeatureFlagSet arg0_m2a4111bed89eeb90) {
      List<SelectableRecipe.SingleInputEntry<StonecutterRecipe>> local2_1_m2a4111bed89eeb90 = new ArrayList<>();
      List<RecipeManager.IngredientCollector> local3_2_m2a4111bed89eeb90 = RECIPE_PROPERTY_SETS.entrySet()
         .stream()
         .map(arg0_md96a960d661f885d -> new RecipeManager.IngredientCollector(arg0_md96a960d661f885d.getKey(), arg0_md96a960d661f885d.getValue()))
         .toList();
      this.recipes
         .values()
         .forEach(
            arg3_ma56ba24850d46e89 -> {
               Recipe<?> local4_1_ma56ba24850d46e89 = arg3_ma56ba24850d46e89.value();
               if (!local4_1_ma56ba24850d46e89.isSpecial() && local4_1_ma56ba24850d46e89.placementInfo().isImpossibleToPlace()) {
                  LOGGER.warn("Recipe {} can't be placed due to empty ingredients and will be ignored", arg3_ma56ba24850d46e89.id().location());
               } else {
                  local3_2_m2a4111bed89eeb90.forEach(arg1_m54cda021967795ff -> arg1_m54cda021967795ff.accept(local4_1_ma56ba24850d46e89));
                  if (local4_1_ma56ba24850d46e89 instanceof StonecutterRecipe local5_3_ma56ba24850d46e89
                     && isIngredientEnabled(arg0_m2a4111bed89eeb90, local5_3_ma56ba24850d46e89.input())
                     && local5_3_ma56ba24850d46e89.resultDisplay().isEnabled(arg0_m2a4111bed89eeb90)) {
                     local2_1_m2a4111bed89eeb90.add(
                        new SelectableRecipe.SingleInputEntry<>(
                           local5_3_ma56ba24850d46e89.input(),
                           new SelectableRecipe<>(
                              local5_3_ma56ba24850d46e89.resultDisplay(), Optional.of((RecipeHolder<StonecutterRecipe>)arg3_ma56ba24850d46e89)
                           )
                        )
                     );
                  }
               }
            }
         );
      this.propertySets = local3_2_m2a4111bed89eeb90.stream()
         .collect(
            Collectors.toUnmodifiableMap(
               arg0_m4ab7a0fe81a040ff -> arg0_m4ab7a0fe81a040ff.key, arg1_m9905404f92cc5221 -> arg1_m9905404f92cc5221.asPropertySet(arg0_m2a4111bed89eeb90)
            )
         );
      this.stonecutterRecipes = new SelectableRecipe.SingleInputSet<>(local2_1_m2a4111bed89eeb90);
      this.allDisplays = unpackRecipeInfo(this.recipes.values(), arg0_m2a4111bed89eeb90);
      this.recipeToDisplay = this.allDisplays
         .stream()
         .collect(Collectors.groupingBy(arg0_m5946d1686e1fe896 -> arg0_m5946d1686e1fe896.parent.id(), IdentityHashMap::new, Collectors.toList()));
   }

   private static boolean isIngredientEnabled(FeatureFlagSet arg0_m78d69fc35b0fe828, Ingredient arg1_m78d69fc35b0fe828) {
      return arg1_m78d69fc35b0fe828.items().allMatch(arg1_mcb3f1d4296d06982 -> arg1_mcb3f1d4296d06982.value().isEnabled(arg0_m78d69fc35b0fe828));
   }

   @VisibleForTesting
   protected static RecipeHolder<?> fromJson(
      ResourceKey<Recipe<?>> arg0_m9c86255d3ec9d10d, JsonObject arg1_m9c86255d3ec9d10d, HolderLookup.Provider arg2_m9c86255d3ec9d10d
   ) {
      Recipe<?> local3_1_m9c86255d3ec9d10d = Recipe.CODEC
         .parse(arg2_m9c86255d3ec9d10d.createSerializationContext(JsonOps.INSTANCE), arg1_m9c86255d3ec9d10d)
         .getOrThrow(JsonParseException::new);
      return new RecipeHolder<>(arg0_m9c86255d3ec9d10d, local3_1_m9c86255d3ec9d10d);
   }

   protected void apply(RecipeMap arg0_m1788aa68377554c7, ResourceManager arg1_m1788aa68377554c7, ProfilerFiller arg2_m1788aa68377554c7) {
      this.recipes = arg0_m1788aa68377554c7;
      LOGGER.info("Loaded {} recipes", arg0_m1788aa68377554c7.values().size());
   }

   protected RecipeMap prepare(ResourceManager arg0_m8840ec38f5aea384, ProfilerFiller arg1_m8840ec38f5aea384) {
      SortedMap<ResourceLocation, Recipe<?>> local3_1_m8840ec38f5aea384 = new TreeMap<>();
      SimpleJsonResourceReloadListener.scanDirectory(
         arg0_m8840ec38f5aea384, RECIPE_LISTER, this.registries.createSerializationContext(JsonOps.INSTANCE), Recipe.CODEC, local3_1_m8840ec38f5aea384
      );
      List<RecipeHolder<?>> local4_2_m8840ec38f5aea384 = new ArrayList<>(local3_1_m8840ec38f5aea384.size());
      local3_1_m8840ec38f5aea384.forEach((arg1_m095fdd7369e595e8, arg2_m095fdd7369e595e8) -> {
         ResourceKey<Recipe<?>> local3_1_m095fdd7369e595e8 = ResourceKey.create(Registries.RECIPE, arg1_m095fdd7369e595e8);
         RecipeHolder<?> local4_2_m095fdd7369e595e8 = new RecipeHolder<>(local3_1_m095fdd7369e595e8, arg2_m095fdd7369e595e8);
         local4_2_m8840ec38f5aea384.add(local4_2_m095fdd7369e595e8);
      });
      return RecipeMap.create(local4_2_m8840ec38f5aea384);
   }

   public void listDisplaysForRecipe(ResourceKey<Recipe<?>> arg0_mc609446712eb4cd0, Consumer<RecipeDisplayEntry> arg1_mc609446712eb4cd0) {
      List<RecipeManager.ServerDisplayInfo> local3_1_mc609446712eb4cd0 = this.recipeToDisplay.get(arg0_mc609446712eb4cd0);
      if (local3_1_mc609446712eb4cd0 != null) {
         local3_1_mc609446712eb4cd0.forEach(arg1_m19d9d5d40c72deae -> arg1_mc609446712eb4cd0.accept(arg1_m19d9d5d40c72deae.display));
      }
   }

   public interface CachedCheck<I extends RecipeInput, T extends Recipe<I>> {
      Optional<RecipeHolder<T>> getRecipeFor(I var1, ServerLevel var2);
   }

   public static class IngredientCollector implements Consumer<Recipe<?>> {
      final ResourceKey<RecipePropertySet> key;
      private final RecipeManager.IngredientExtractor extractor;
      private final List<Ingredient> ingredients = new ArrayList<>();

      public RecipePropertySet asPropertySet(FeatureFlagSet var1) {
         return RecipePropertySet.create(RecipeManager.filterDisabled(var1, this.ingredients));
      }

      protected IngredientCollector(ResourceKey<RecipePropertySet> var1, RecipeManager.IngredientExtractor var2) {
         this.key = var1;
         this.extractor = var2;
      }

      public void accept(Recipe<?> var1) {
         this.extractor.apply(var1).ifPresent(this.ingredients::add);
      }
   }

   @FunctionalInterface
   public interface IngredientExtractor {
      Optional<Ingredient> apply(Recipe<?> var1);
   }

   public record ServerDisplayInfo(RecipeDisplayEntry display, RecipeHolder<?> parent) {
   }
}
