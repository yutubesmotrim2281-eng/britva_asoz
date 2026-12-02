package net.minecraft.client.gui.screens.recipebook;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RecipeCollection {
   public static final RecipeCollection EMPTY = new RecipeCollection(List.of());
   private final List<RecipeDisplayEntry> entries;
   private final Set<RecipeDisplayId> craftable = new HashSet<>();
   private final Set<RecipeDisplayId> selected = new HashSet<>();

   public void selectRecipes(StackedItemContents arg0_m785e8a8e55b64120, Predicate<RecipeDisplay> arg1_m785e8a8e55b64120) {
      for (RecipeDisplayEntry local4_2_m785e8a8e55b64120 : this.entries) {
         boolean local5_3_m785e8a8e55b64120 = arg1_m785e8a8e55b64120.test(local4_2_m785e8a8e55b64120.display());
         if (local5_3_m785e8a8e55b64120) {
            this.selected.add(local4_2_m785e8a8e55b64120.id());
         } else {
            this.selected.remove(local4_2_m785e8a8e55b64120.id());
         }

         if (local5_3_m785e8a8e55b64120 && local4_2_m785e8a8e55b64120.canCraft(arg0_m785e8a8e55b64120)) {
            this.craftable.add(local4_2_m785e8a8e55b64120.id());
         } else {
            this.craftable.remove(local4_2_m785e8a8e55b64120.id());
         }
      }
   }

   public List<RecipeDisplayEntry> getRecipes() {
      return this.entries;
   }

   public List<RecipeDisplayEntry> getSelectedRecipes(RecipeCollection.CraftableStatus arg0_mdc464c3db971df1c) {
      Predicate<RecipeDisplayId> local2_6_mdc464c3db971df1c = switch (arg0_mdc464c3db971df1c) {
         case ANY -> this.selected::contains;
         case CRAFTABLE -> this.craftable::contains;
         case NOT_CRAFTABLE -> arg0_me32abe7758693c22 -> this.selected.contains(arg0_me32abe7758693c22) && !this.craftable.contains(arg0_me32abe7758693c22);
      };
      List<RecipeDisplayEntry> local3_7_mdc464c3db971df1c = new ArrayList<>();

      for (RecipeDisplayEntry local5_9_mdc464c3db971df1c : this.entries) {
         if (local2_6_mdc464c3db971df1c.test(local5_9_mdc464c3db971df1c.id())) {
            local3_7_mdc464c3db971df1c.add(local5_9_mdc464c3db971df1c);
         }
      }

      return local3_7_mdc464c3db971df1c;
   }

   public boolean isCraftable(RecipeDisplayId arg0_m7c0455f07a9b5edc) {
      return this.craftable.contains(arg0_m7c0455f07a9b5edc);
   }

   public RecipeCollection(List<RecipeDisplayEntry> arg0_m8da1e261fea74035) {
      this.entries = arg0_m8da1e261fea74035;
   }

   public boolean hasCraftable() {
      return !this.craftable.isEmpty();
   }

   public boolean hasAnySelected() {
      return !this.selected.isEmpty();
   }

   @OnlyIn(Dist.CLIENT)
   public enum CraftableStatus {
      ANY,
      CRAFTABLE,
      NOT_CRAFTABLE;
   }
}
