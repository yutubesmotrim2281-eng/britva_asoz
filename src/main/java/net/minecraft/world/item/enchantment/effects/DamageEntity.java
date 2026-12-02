package net.minecraft.world.item.enchantment.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.phys.Vec3;

public record DamageEntity(LevelBasedValue minDamage, LevelBasedValue maxDamage, Holder<DamageType> damageType) implements EnchantmentEntityEffect {
   public static final MapCodec<DamageEntity> CODEC = RecordCodecBuilder.mapCodec(
      arg0_mc71e546f41b22769 -> arg0_mc71e546f41b22769.group(
            LevelBasedValue.CODEC.fieldOf("min_damage").forGetter(DamageEntity::minDamage),
            LevelBasedValue.CODEC.fieldOf("max_damage").forGetter(DamageEntity::maxDamage),
            DamageType.CODEC.fieldOf("damage_type").forGetter(DamageEntity::damageType)
         )
         .apply(arg0_mc71e546f41b22769, DamageEntity::new)
   );

   @Override
   public MapCodec<DamageEntity> codec() {
      return CODEC;
   }

   @Override
   public void apply(
      ServerLevel arg0_m5abb507d572c6ea8,
      int arg1_m5abb507d572c6ea8,
      EnchantedItemInUse arg2_m5abb507d572c6ea8,
      Entity arg3_m5abb507d572c6ea8,
      Vec3 arg4_m5abb507d572c6ea8
   ) {
      float local6_1_m5abb507d572c6ea8 = Mth.randomBetween(
         arg3_m5abb507d572c6ea8.getRandom(), this.minDamage.calculate(arg1_m5abb507d572c6ea8), this.maxDamage.calculate(arg1_m5abb507d572c6ea8)
      );
      arg3_m5abb507d572c6ea8.hurtServer(arg0_m5abb507d572c6ea8, new DamageSource(this.damageType, arg2_m5abb507d572c6ea8.owner()), local6_1_m5abb507d572c6ea8);
   }
}
