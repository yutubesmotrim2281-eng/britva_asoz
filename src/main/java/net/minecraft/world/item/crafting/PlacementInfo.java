package net.minecraft.world.item.crafting;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PlacementInfo {
   public static final int EMPTY_SLOT = -1;
   public static final PlacementInfo NOT_PLACEABLE = new PlacementInfo(List.of(), IntList.of());
   private final List<Ingredient> ingredients;
   private final IntList slotsToIngredientIndex;

   public static PlacementInfo create(List<Ingredient> arg0_meaebb99602293938) {
      int local1_1_meaebb99602293938 = arg0_meaebb99602293938.size();
      IntList local2_2_meaebb99602293938 = new IntArrayList(local1_1_meaebb99602293938);

      for (int local3_3_meaebb99602293938 = 0; local3_3_meaebb99602293938 < local1_1_meaebb99602293938; local3_3_meaebb99602293938++) {
         Ingredient local4_4_meaebb99602293938 = arg0_meaebb99602293938.get(local3_3_meaebb99602293938);
         if (local4_4_meaebb99602293938.isEmpty()) {
            return NOT_PLACEABLE;
         }

         local2_2_meaebb99602293938.add(local3_3_meaebb99602293938);
      }

      return new PlacementInfo(arg0_meaebb99602293938, local2_2_meaebb99602293938);
   }

   private PlacementInfo(List<Ingredient> arg0_m6070b0677424200d, IntList arg1_m6070b0677424200d) {
      this.ingredients = arg0_m6070b0677424200d;
      this.slotsToIngredientIndex = arg1_m6070b0677424200d;
   }

   public List<Ingredient> ingredients() {
      return this.ingredients;
   }

   public static PlacementInfo create(Ingredient arg0_mc86b79a2e103cce1) {
      return arg0_mc86b79a2e103cce1.isEmpty() ? NOT_PLACEABLE : new PlacementInfo(List.of(arg0_mc86b79a2e103cce1), IntList.of(0));
   }

   public static PlacementInfo createFromOptionals(List<Optional<Ingredient>> arg0_m42d4b6dac5eb6621) {
      int local1_1_m42d4b6dac5eb6621 = arg0_m42d4b6dac5eb6621.size();
      List<Ingredient> local2_2_m42d4b6dac5eb6621 = new ArrayList<>(local1_1_m42d4b6dac5eb6621);
      IntList local3_3_m42d4b6dac5eb6621 = new IntArrayList(local1_1_m42d4b6dac5eb6621);
      int local4_4_m42d4b6dac5eb6621 = 0;

      for (Optional<Ingredient> local6_6_m42d4b6dac5eb6621 : arg0_m42d4b6dac5eb6621) {
         if (local6_6_m42d4b6dac5eb6621.isPresent()) {
            Ingredient local7_7_m42d4b6dac5eb6621 = local6_6_m42d4b6dac5eb6621.get();
            if (local7_7_m42d4b6dac5eb6621.isEmpty()) {
               return NOT_PLACEABLE;
            }

            local2_2_m42d4b6dac5eb6621.add(local7_7_m42d4b6dac5eb6621);
            local3_3_m42d4b6dac5eb6621.add(local4_4_m42d4b6dac5eb6621++);
         } else {
            local3_3_m42d4b6dac5eb6621.add(-1);
         }
      }

      return new PlacementInfo(local2_2_m42d4b6dac5eb6621, local3_3_m42d4b6dac5eb6621);
   }

   public IntList slotsToIngredientIndex() {
      return this.slotsToIngredientIndex;
   }

   public boolean isImpossibleToPlace() {
      return this.slotsToIngredientIndex.isEmpty();
   }
}
