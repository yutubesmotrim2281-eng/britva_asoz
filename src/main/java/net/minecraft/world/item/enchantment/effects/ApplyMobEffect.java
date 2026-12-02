package net.minecraft.world.item.enchantment.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.phys.Vec3;

public record ApplyMobEffect(
   HolderSet<MobEffect> toApply, LevelBasedValue minDuration, LevelBasedValue maxDuration, LevelBasedValue minAmplifier, LevelBasedValue maxAmplifier
) implements EnchantmentEntityEffect {
   public static final MapCodec<ApplyMobEffect> CODEC = RecordCodecBuilder.mapCodec(
      arg0_md28abb88c32f1fc4 -> arg0_md28abb88c32f1fc4.group(
            RegistryCodecs.homogeneousList(Registries.MOB_EFFECT).fieldOf("to_apply").forGetter(ApplyMobEffect::toApply),
            LevelBasedValue.CODEC.fieldOf("min_duration").forGetter(ApplyMobEffect::minDuration),
            LevelBasedValue.CODEC.fieldOf("max_duration").forGetter(ApplyMobEffect::maxDuration),
            LevelBasedValue.CODEC.fieldOf("min_amplifier").forGetter(ApplyMobEffect::minAmplifier),
            LevelBasedValue.CODEC.fieldOf("max_amplifier").forGetter(ApplyMobEffect::maxAmplifier)
         )
         .apply(arg0_md28abb88c32f1fc4, ApplyMobEffect::new)
   );

   @Override
   public void apply(
      ServerLevel arg0_ma8d3eadedf1e5fd3,
      int arg1_ma8d3eadedf1e5fd3,
      EnchantedItemInUse arg2_ma8d3eadedf1e5fd3,
      Entity arg3_ma8d3eadedf1e5fd3,
      Vec3 arg4_ma8d3eadedf1e5fd3
   ) {
      if (arg3_ma8d3eadedf1e5fd3 instanceof LivingEntity local6_1_ma8d3eadedf1e5fd3) {
         RandomSource local7_2_ma8d3eadedf1e5fd3 = local6_1_ma8d3eadedf1e5fd3.getRandom();
         Optional<Holder<MobEffect>> local8_3_ma8d3eadedf1e5fd3 = this.toApply.getRandomElement(local7_2_ma8d3eadedf1e5fd3);
         if (local8_3_ma8d3eadedf1e5fd3.isPresent()) {
            int local9_4_ma8d3eadedf1e5fd3 = Math.round(
               Mth.randomBetween(
                     local7_2_ma8d3eadedf1e5fd3, this.minDuration.calculate(arg1_ma8d3eadedf1e5fd3), this.maxDuration.calculate(arg1_ma8d3eadedf1e5fd3)
                  )
                  * 20.0F
            );
            int local10_5_ma8d3eadedf1e5fd3 = Math.max(
               0,
               Math.round(
                  Mth.randomBetween(
                     local7_2_ma8d3eadedf1e5fd3, this.minAmplifier.calculate(arg1_ma8d3eadedf1e5fd3), this.maxAmplifier.calculate(arg1_ma8d3eadedf1e5fd3)
                  )
               )
            );
            local6_1_ma8d3eadedf1e5fd3.addEffect(
               new MobEffectInstance(local8_3_ma8d3eadedf1e5fd3.get(), local9_4_ma8d3eadedf1e5fd3, local10_5_ma8d3eadedf1e5fd3)
            );
         }
      }
   }

   @Override
   public MapCodec<ApplyMobEffect> codec() {
      return CODEC;
   }
}
