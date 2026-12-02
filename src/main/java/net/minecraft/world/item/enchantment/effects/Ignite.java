package net.minecraft.world.item.enchantment.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.phys.Vec3;

public record Ignite(LevelBasedValue duration) implements EnchantmentEntityEffect {
   public static final MapCodec<Ignite> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m9b8f4174a413f6bd -> arg0_m9b8f4174a413f6bd.group(
            LevelBasedValue.CODEC.fieldOf("duration").forGetter(arg0_mb3b67c5114bd11e1 -> arg0_mb3b67c5114bd11e1.duration)
         )
         .apply(arg0_m9b8f4174a413f6bd, Ignite::new)
   );

   @Override
   public void apply(
      ServerLevel arg0_meb1888a647757a69,
      int arg1_meb1888a647757a69,
      EnchantedItemInUse arg2_meb1888a647757a69,
      Entity arg3_meb1888a647757a69,
      Vec3 arg4_meb1888a647757a69
   ) {
      arg3_meb1888a647757a69.igniteForSeconds(this.duration.calculate(arg1_meb1888a647757a69));
   }

   @Override
   public MapCodec<Ignite> codec() {
      return CODEC;
   }
}
