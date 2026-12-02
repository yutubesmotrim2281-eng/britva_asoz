package sg;

import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public enum SpecialCombatItem {
   TRAP(Set.of(Items.NETHERITE_SCRAP)),
   DISORIENT(Set.of(Items.ENDER_EYE)),
   PLATE(Set.of(Items.DRIED_KELP));

   private static final sg.SpecialCombatItem[] VALUES_CACHE = values();
   private final Set<Item> items;

   SpecialCombatItem(Set<Item> items) {
      this.items = items;
   }

   @Nullable
   public static sg.SpecialCombatItem fromStack(ItemStack stack) {
      if (!stack.isEmpty()) {
         for (sg.SpecialCombatItem category : VALUES_CACHE) {
            if (category.items.contains(stack.getItem())) {
               return category;
            }
         }
      }

      return null;
   }
}
