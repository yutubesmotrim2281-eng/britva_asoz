package net.minecraft.world.item.enchantment.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.enchantment.LevelBasedValue;

public record RemoveBinomial(LevelBasedValue chance) implements EnchantmentValueEffect {
   public static final MapCodec<RemoveBinomial> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m1bf9a9edf0817152 -> arg0_m1bf9a9edf0817152.group(LevelBasedValue.CODEC.fieldOf("chance").forGetter(RemoveBinomial::chance))
         .apply(arg0_m1bf9a9edf0817152, RemoveBinomial::new)
   );

   @Override
   public float process(int arg0_m3f45c3d83f38dc48, RandomSource arg1_m3f45c3d83f38dc48, float arg2_m3f45c3d83f38dc48) {
      float local4_1_m3f45c3d83f38dc48 = this.chance.calculate(arg0_m3f45c3d83f38dc48);
      int local5_2_m3f45c3d83f38dc48 = 0;

      for (int local6_3_m3f45c3d83f38dc48 = 0; local6_3_m3f45c3d83f38dc48 < arg2_m3f45c3d83f38dc48; local6_3_m3f45c3d83f38dc48++) {
         if (arg1_m3f45c3d83f38dc48.nextFloat() < local4_1_m3f45c3d83f38dc48) {
            local5_2_m3f45c3d83f38dc48++;
         }
      }

      return arg2_m3f45c3d83f38dc48 - local5_2_m3f45c3d83f38dc48;
   }

   @Override
   public MapCodec<RemoveBinomial> codec() {
      return CODEC;
   }
}
