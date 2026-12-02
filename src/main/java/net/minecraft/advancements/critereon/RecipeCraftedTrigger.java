package net.minecraft.advancements.critereon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;

public class RecipeCraftedTrigger extends SimpleCriterionTrigger<RecipeCraftedTrigger.TriggerInstance> {
   public void trigger(ServerPlayer var1, ResourceKey<Recipe<?>> var2, List<ItemStack> var3) {
      this.trigger(var1, var2x -> var2x.matches(var2, var3));
   }

   @Override
   public Codec<RecipeCraftedTrigger.TriggerInstance> codec() {
      return RecipeCraftedTrigger.TriggerInstance.CODEC;
   }

   public record TriggerInstance(Optional<ContextAwarePredicate> player, ResourceKey<Recipe<?>> recipeId, List<ItemPredicate> ingredients)
      implements SimpleCriterionTrigger.SimpleInstance {
      public static final Codec<RecipeCraftedTrigger.TriggerInstance> CODEC = RecordCodecBuilder.create(
         arg0_m784bbbc33d3866d2 -> arg0_m784bbbc33d3866d2.group(
               EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(RecipeCraftedTrigger.TriggerInstance::player),
               ResourceKey.codec(Registries.RECIPE).fieldOf("recipe_id").forGetter(RecipeCraftedTrigger.TriggerInstance::recipeId),
               ItemPredicate.CODEC.listOf().optionalFieldOf("ingredients", List.of()).forGetter(RecipeCraftedTrigger.TriggerInstance::ingredients)
            )
            .apply(arg0_m784bbbc33d3866d2, RecipeCraftedTrigger.TriggerInstance::new)
      );

      public static Criterion<RecipeCraftedTrigger.TriggerInstance> craftedItem(
         ResourceKey<Recipe<?>> arg0_maff147b637c5a0f0, List<ItemPredicate.Builder> arg1_maff147b637c5a0f0
      ) {
         return CriteriaTriggers.RECIPE_CRAFTED
            .createCriterion(
               new RecipeCraftedTrigger.TriggerInstance(
                  Optional.empty(), arg0_maff147b637c5a0f0, arg1_maff147b637c5a0f0.stream().map(ItemPredicate.Builder::build).toList()
               )
            );
      }

      boolean matches(ResourceKey<Recipe<?>> arg0_m9f56f9a85a5c0f78, List<ItemStack> arg1_m9f56f9a85a5c0f78) {
         if (arg0_m9f56f9a85a5c0f78 != this.recipeId) {
            return false;
         }

         List<ItemStack> local3_2_m9f56f9a85a5c0f78 = new ArrayList<>(arg1_m9f56f9a85a5c0f78);

         for (ItemPredicate local5_4_m9f56f9a85a5c0f78 : this.ingredients) {
            boolean local6_5_m9f56f9a85a5c0f78 = false;
            Iterator<ItemStack> local7_6_m9f56f9a85a5c0f78 = local3_2_m9f56f9a85a5c0f78.iterator();

            while (local7_6_m9f56f9a85a5c0f78.hasNext()) {
               if (local5_4_m9f56f9a85a5c0f78.test(local7_6_m9f56f9a85a5c0f78.next())) {
                  local7_6_m9f56f9a85a5c0f78.remove();
                  local6_5_m9f56f9a85a5c0f78 = true;
                  break;
               }
            }

            if (!local6_5_m9f56f9a85a5c0f78) {
               return false;
            }
         }

         return true;
      }

      public static Criterion<RecipeCraftedTrigger.TriggerInstance> craftedItem(ResourceKey<Recipe<?>> arg0_m78aabcda90e00db6) {
         return CriteriaTriggers.RECIPE_CRAFTED.createCriterion(new RecipeCraftedTrigger.TriggerInstance(Optional.empty(), arg0_m78aabcda90e00db6, List.of()));
      }

      public static Criterion<RecipeCraftedTrigger.TriggerInstance> crafterCraftedItem(ResourceKey<Recipe<?>> arg0_mb30d54016e1f1952) {
         return CriteriaTriggers.CRAFTER_RECIPE_CRAFTED
            .createCriterion(new RecipeCraftedTrigger.TriggerInstance(Optional.empty(), arg0_mb30d54016e1f1952, List.of()));
      }
   }
}
