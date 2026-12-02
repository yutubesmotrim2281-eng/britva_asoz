package net.minecraft.world.item.enchantment.effects;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Function;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.phys.Vec3;

public interface AllOf {
   static AllOf.EntityEffects entityEffects(EnchantmentEntityEffect... var0) {
      return new AllOf.EntityEffects(List.of(var0));
   }

   static AllOf.LocationBasedEffects locationBasedEffects(EnchantmentLocationBasedEffect... var0) {
      return new AllOf.LocationBasedEffects(List.of(var0));
   }

   static <T, A extends T> MapCodec<A> codec(Codec<T> var0, Function<List<T>, A> var1, Function<A, List<T>> var2) {
      return RecordCodecBuilder.mapCodec(var3 -> var3.group(var0.listOf().fieldOf("effects").forGetter(var2)).apply(var3, var1));
   }

   static AllOf.ValueEffects valueEffects(EnchantmentValueEffect... var0) {
      return new AllOf.ValueEffects(List.of(var0));
   }

   record EntityEffects(List<EnchantmentEntityEffect> effects) implements EnchantmentEntityEffect {
      public static final MapCodec<AllOf.EntityEffects> CODEC = AllOf.codec(
         EnchantmentEntityEffect.CODEC, AllOf.EntityEffects::new, AllOf.EntityEffects::effects
      );

      @Override
      public MapCodec<AllOf.EntityEffects> codec() {
         return CODEC;
      }

      @Override
      public void apply(
         ServerLevel arg0_m0a47d294392d3780,
         int arg1_m0a47d294392d3780,
         EnchantedItemInUse arg2_m0a47d294392d3780,
         Entity arg3_m0a47d294392d3780,
         Vec3 arg4_m0a47d294392d3780
      ) {
         for (EnchantmentEntityEffect local7_2_m0a47d294392d3780 : this.effects) {
            local7_2_m0a47d294392d3780.apply(
               arg0_m0a47d294392d3780, arg1_m0a47d294392d3780, arg2_m0a47d294392d3780, arg3_m0a47d294392d3780, arg4_m0a47d294392d3780
            );
         }
      }
   }

   record LocationBasedEffects(List<EnchantmentLocationBasedEffect> effects) implements EnchantmentLocationBasedEffect {
      public static final MapCodec<AllOf.LocationBasedEffects> CODEC = AllOf.codec(
         EnchantmentLocationBasedEffect.CODEC, AllOf.LocationBasedEffects::new, AllOf.LocationBasedEffects::effects
      );

      @Override
      public void onChangedBlock(
         ServerLevel arg0_m5f4c361019ac97b2,
         int arg1_m5f4c361019ac97b2,
         EnchantedItemInUse arg2_m5f4c361019ac97b2,
         Entity arg3_m5f4c361019ac97b2,
         Vec3 arg4_m5f4c361019ac97b2,
         boolean arg5_m5f4c361019ac97b2
      ) {
         for (EnchantmentLocationBasedEffect local8_2_m5f4c361019ac97b2 : this.effects) {
            local8_2_m5f4c361019ac97b2.onChangedBlock(
               arg0_m5f4c361019ac97b2, arg1_m5f4c361019ac97b2, arg2_m5f4c361019ac97b2, arg3_m5f4c361019ac97b2, arg4_m5f4c361019ac97b2, arg5_m5f4c361019ac97b2
            );
         }
      }

      @Override
      public MapCodec<AllOf.LocationBasedEffects> codec() {
         return CODEC;
      }

      @Override
      public void onDeactivated(
         EnchantedItemInUse arg0_m0d01540f1f1b2b60, Entity arg1_m0d01540f1f1b2b60, Vec3 arg2_m0d01540f1f1b2b60, int arg3_m0d01540f1f1b2b60
      ) {
         for (EnchantmentLocationBasedEffect local6_2_m0d01540f1f1b2b60 : this.effects) {
            local6_2_m0d01540f1f1b2b60.onDeactivated(arg0_m0d01540f1f1b2b60, arg1_m0d01540f1f1b2b60, arg2_m0d01540f1f1b2b60, arg3_m0d01540f1f1b2b60);
         }
      }
   }

   record ValueEffects(List<EnchantmentValueEffect> effects) implements EnchantmentValueEffect {
      public static final MapCodec<AllOf.ValueEffects> CODEC = AllOf.codec(EnchantmentValueEffect.CODEC, AllOf.ValueEffects::new, AllOf.ValueEffects::effects);

      @Override
      public MapCodec<AllOf.ValueEffects> codec() {
         return CODEC;
      }

      @Override
      public float process(int arg0_m6108f659c7259e1c, RandomSource arg1_m6108f659c7259e1c, float arg2_m6108f659c7259e1c) {
         for (EnchantmentValueEffect local5_2_m6108f659c7259e1c : this.effects) {
            arg2_m6108f659c7259e1c = local5_2_m6108f659c7259e1c.process(arg0_m6108f659c7259e1c, arg1_m6108f659c7259e1c, arg2_m6108f659c7259e1c);
         }

         return arg2_m6108f659c7259e1c;
      }
   }
}
