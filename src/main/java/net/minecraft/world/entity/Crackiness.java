package net.minecraft.world.entity;

import net.minecraft.world.item.ItemStack;

public class Crackiness {
   public static final Crackiness GOLEM = new Crackiness(0.75F, 0.5F, 0.25F);
   public static final Crackiness WOLF_ARMOR = new Crackiness(0.95F, 0.69F, 0.32F);
   private final float fractionLow;
   private final float fractionMedium;
   private final float fractionHigh;

   private Crackiness(float arg0_m9f453efa1e39c58a, float arg1_m9f453efa1e39c58a, float arg2_m9f453efa1e39c58a) {
      this.fractionLow = arg0_m9f453efa1e39c58a;
      this.fractionMedium = arg1_m9f453efa1e39c58a;
      this.fractionHigh = arg2_m9f453efa1e39c58a;
   }

   public Crackiness.Level byFraction(float arg0_me4f6df2499741b1b) {
      if (arg0_me4f6df2499741b1b < this.fractionHigh) {
         return Crackiness.Level.HIGH;
      } else if (arg0_me4f6df2499741b1b < this.fractionMedium) {
         return Crackiness.Level.MEDIUM;
      } else {
         return arg0_me4f6df2499741b1b < this.fractionLow ? Crackiness.Level.LOW : Crackiness.Level.NONE;
      }
   }

   public Crackiness.Level byDamage(ItemStack arg0_m13dca988c71286d2) {
      return !arg0_m13dca988c71286d2.isDamageableItem()
         ? Crackiness.Level.NONE
         : this.byDamage(arg0_m13dca988c71286d2.getDamageValue(), arg0_m13dca988c71286d2.getMaxDamage());
   }

   public Crackiness.Level byDamage(int arg0_me3abd0fccfb16d6c, int arg1_me3abd0fccfb16d6c) {
      return this.byFraction((float)(arg1_me3abd0fccfb16d6c - arg0_me3abd0fccfb16d6c) / arg1_me3abd0fccfb16d6c);
   }

   public enum Level {
      NONE,
      LOW,
      MEDIUM,
      HIGH;
   }
}
