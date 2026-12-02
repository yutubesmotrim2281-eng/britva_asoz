package net.minecraft.world.item.crafting;

import com.mojang.datafixers.util.Pair;
import javax.annotation.Nullable;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;

public class RepairItemRecipe extends CustomRecipe {
   public RepairItemRecipe(CraftingBookCategory arg0_mff9cb03eda8bed75) {
      super(arg0_mff9cb03eda8bed75);
   }

   private static boolean canCombine(ItemStack arg0_m6b5a9af332563b0b, ItemStack arg1_m6b5a9af332563b0b) {
      return arg1_m6b5a9af332563b0b.is(arg0_m6b5a9af332563b0b.getItem())
         && arg0_m6b5a9af332563b0b.getCount() == 1
         && arg1_m6b5a9af332563b0b.getCount() == 1
         && arg0_m6b5a9af332563b0b.has(DataComponents.MAX_DAMAGE)
         && arg1_m6b5a9af332563b0b.has(DataComponents.MAX_DAMAGE)
         && arg0_m6b5a9af332563b0b.has(DataComponents.DAMAGE)
         && arg1_m6b5a9af332563b0b.has(DataComponents.DAMAGE);
   }

   public ItemStack assemble(CraftingInput arg0_mb4a271218e00c5ed, HolderLookup.Provider arg1_mb4a271218e00c5ed) {
      Pair<ItemStack, ItemStack> local3_1_mb4a271218e00c5ed = getItemsToCombine(arg0_mb4a271218e00c5ed);
      if (local3_1_mb4a271218e00c5ed == null) {
         return ItemStack.EMPTY;
      }

      ItemStack local4_3_mb4a271218e00c5ed = local3_1_mb4a271218e00c5ed.getFirst();
      ItemStack local5_4_mb4a271218e00c5ed = local3_1_mb4a271218e00c5ed.getSecond();
      int local6_5_mb4a271218e00c5ed = Math.max(local4_3_mb4a271218e00c5ed.getMaxDamage(), local5_4_mb4a271218e00c5ed.getMaxDamage());
      int local7_6_mb4a271218e00c5ed = local4_3_mb4a271218e00c5ed.getMaxDamage() - local4_3_mb4a271218e00c5ed.getDamageValue();
      int local8_7_mb4a271218e00c5ed = local5_4_mb4a271218e00c5ed.getMaxDamage() - local5_4_mb4a271218e00c5ed.getDamageValue();
      int local9_8_mb4a271218e00c5ed = local7_6_mb4a271218e00c5ed + local8_7_mb4a271218e00c5ed + local6_5_mb4a271218e00c5ed * 5 / 100;
      ItemStack local10_9_mb4a271218e00c5ed = new ItemStack(local4_3_mb4a271218e00c5ed.getItem());
      local10_9_mb4a271218e00c5ed.set(DataComponents.MAX_DAMAGE, local6_5_mb4a271218e00c5ed);
      local10_9_mb4a271218e00c5ed.setDamageValue(Math.max(local6_5_mb4a271218e00c5ed - local9_8_mb4a271218e00c5ed, 0));
      ItemEnchantments local11_10_mb4a271218e00c5ed = EnchantmentHelper.getEnchantmentsForCrafting(local4_3_mb4a271218e00c5ed);
      ItemEnchantments local12_11_mb4a271218e00c5ed = EnchantmentHelper.getEnchantmentsForCrafting(local5_4_mb4a271218e00c5ed);
      EnchantmentHelper.updateEnchantments(
         local10_9_mb4a271218e00c5ed,
         arg3_m7fe1b7895d682bed -> arg1_mb4a271218e00c5ed.lookupOrThrow(Registries.ENCHANTMENT)
            .listElements()
            .filter(arg0_md5c50a9553c8e665 -> arg0_md5c50a9553c8e665.is(EnchantmentTags.CURSE))
            .forEach(
               arg3_ma68b814372b72a83 -> {
                  int local4_1_ma68b814372b72a83 = Math.max(
                     local11_10_mb4a271218e00c5ed.getLevel(arg3_ma68b814372b72a83), local12_11_mb4a271218e00c5ed.getLevel(arg3_ma68b814372b72a83)
                  );
                  if (local4_1_ma68b814372b72a83 > 0) {
                     arg3_m7fe1b7895d682bed.upgrade(arg3_ma68b814372b72a83, local4_1_ma68b814372b72a83);
                  }
               }
            )
      );
      return local10_9_mb4a271218e00c5ed;
   }

   @Override
   public RecipeSerializer<RepairItemRecipe> getSerializer() {
      return RecipeSerializer.REPAIR_ITEM;
   }

   public boolean matches(CraftingInput arg0_m9ae23f2a82357f2c, Level arg1_m9ae23f2a82357f2c) {
      return getItemsToCombine(arg0_m9ae23f2a82357f2c) != null;
   }

   @Nullable
   private static Pair<ItemStack, ItemStack> getItemsToCombine(CraftingInput arg0_m017e01d46843575a) {
      if (arg0_m017e01d46843575a.ingredientCount() != 2) {
         return null;
      }

      ItemStack local1_2_m017e01d46843575a = null;

      for (int local2_3_m017e01d46843575a = 0; local2_3_m017e01d46843575a < arg0_m017e01d46843575a.size(); local2_3_m017e01d46843575a++) {
         ItemStack local3_4_m017e01d46843575a = arg0_m017e01d46843575a.getItem(local2_3_m017e01d46843575a);
         if (!local3_4_m017e01d46843575a.isEmpty()) {
            if (local1_2_m017e01d46843575a != null) {
               return canCombine(local1_2_m017e01d46843575a, local3_4_m017e01d46843575a)
                  ? Pair.of(local1_2_m017e01d46843575a, local3_4_m017e01d46843575a)
                  : null;
            }

            local1_2_m017e01d46843575a = local3_4_m017e01d46843575a;
         }
      }

      return null;
   }
}
