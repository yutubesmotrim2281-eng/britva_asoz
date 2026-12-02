package net.minecraft.world.item.enchantment;

import net.minecraft.core.Holder;
import net.minecraft.util.random.WeightedEntry;

public class EnchantmentInstance extends WeightedEntry.IntrusiveBase {
   public final Holder<Enchantment> enchantment;
   public final int level;

   public EnchantmentInstance(Holder<Enchantment> arg0_m4b26754f88183338, int arg1_m4b26754f88183338) {
      super(arg0_m4b26754f88183338.value().getWeight());
      this.enchantment = arg0_m4b26754f88183338;
      this.level = arg1_m4b26754f88183338;
   }
}
