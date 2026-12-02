package net.minecraft.world.level.storage.loot.functions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class ApplyBonusCount extends LootItemConditionalFunction {
   private static final Map<ResourceLocation, ApplyBonusCount.FormulaType> FORMULAS = Stream.of(
         ApplyBonusCount.BinomialWithBonusCount.TYPE, ApplyBonusCount.OreDrops.TYPE, ApplyBonusCount.UniformBonusCount.TYPE
      )
      .collect(Collectors.toMap(ApplyBonusCount.FormulaType::id, Function.identity()));
   private static final Codec<ApplyBonusCount.FormulaType> FORMULA_TYPE_CODEC = ResourceLocation.CODEC
      .comapFlatMap(
         arg0_mc60be644b66c3d81 -> {
            ApplyBonusCount.FormulaType local1_1_mc60be644b66c3d81 = FORMULAS.get(arg0_mc60be644b66c3d81);
            return local1_1_mc60be644b66c3d81 != null
               ? DataResult.success(local1_1_mc60be644b66c3d81)
               : DataResult.error(() -> "No formula type with id: '" + arg0_mc60be644b66c3d81 + "'");
         },
         ApplyBonusCount.FormulaType::id
      );
   private static final MapCodec<ApplyBonusCount.Formula> FORMULA_CODEC = ExtraCodecs.dispatchOptionalValue(
      "formula", "parameters", FORMULA_TYPE_CODEC, ApplyBonusCount.Formula::getType, ApplyBonusCount.FormulaType::codec
   );
   public static final MapCodec<ApplyBonusCount> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m4b02338f6e6f9cec -> commonFields(arg0_m4b02338f6e6f9cec)
         .and(
            arg0_m4b02338f6e6f9cec.group(
               Enchantment.CODEC.fieldOf("enchantment").forGetter(arg0_md7b4b25d6ff57ae9 -> arg0_md7b4b25d6ff57ae9.enchantment),
               FORMULA_CODEC.forGetter(arg0_m6509e474359a7b75 -> arg0_m6509e474359a7b75.formula)
            )
         )
         .apply(arg0_m4b02338f6e6f9cec, ApplyBonusCount::new)
   );
   private final Holder<Enchantment> enchantment;
   private final ApplyBonusCount.Formula formula;

   public static LootItemConditionalFunction.Builder<?> addBonusBinomialDistributionCount(
      Holder<Enchantment> arg0_meec2e617193c1048, float arg1_meec2e617193c1048, int arg2_meec2e617193c1048
   ) {
      return simpleBuilder(
         arg3_m6bff1d26ebb2d2dc -> new ApplyBonusCount(
            arg3_m6bff1d26ebb2d2dc, arg0_meec2e617193c1048, new ApplyBonusCount.BinomialWithBonusCount(arg2_meec2e617193c1048, arg1_meec2e617193c1048)
         )
      );
   }

   @Override
   public ItemStack run(ItemStack arg0_mb3dddec36c40b63b, LootContext arg1_mb3dddec36c40b63b) {
      ItemStack local3_1_mb3dddec36c40b63b = arg1_mb3dddec36c40b63b.getOptionalParameter(LootContextParams.TOOL);
      if (local3_1_mb3dddec36c40b63b != null) {
         int local4_2_mb3dddec36c40b63b = EnchantmentHelper.getItemEnchantmentLevel(this.enchantment, local3_1_mb3dddec36c40b63b);
         int local5_3_mb3dddec36c40b63b = this.formula
            .calculateNewCount(arg1_mb3dddec36c40b63b.getRandom(), arg0_mb3dddec36c40b63b.getCount(), local4_2_mb3dddec36c40b63b);
         arg0_mb3dddec36c40b63b.setCount(local5_3_mb3dddec36c40b63b);
      }

      return arg0_mb3dddec36c40b63b;
   }

   private ApplyBonusCount(
      List<LootItemCondition> arg0_mcc8b74165b8d4488, Holder<Enchantment> arg1_mcc8b74165b8d4488, ApplyBonusCount.Formula arg2_mcc8b74165b8d4488
   ) {
      super(arg0_mcc8b74165b8d4488);
      this.enchantment = arg1_mcc8b74165b8d4488;
      this.formula = arg2_mcc8b74165b8d4488;
   }

   public static LootItemConditionalFunction.Builder<?> addOreBonusCount(Holder<Enchantment> arg0_mdc432403de505c0a) {
      return simpleBuilder(arg1_mbc046b7002ce3dc3 -> new ApplyBonusCount(arg1_mbc046b7002ce3dc3, arg0_mdc432403de505c0a, new ApplyBonusCount.OreDrops()));
   }

   public static LootItemConditionalFunction.Builder<?> addUniformBonusCount(Holder<Enchantment> arg0_me84a7c129f447a7d) {
      return simpleBuilder(
         arg1_m63e8f5208b40ac61 -> new ApplyBonusCount(arg1_m63e8f5208b40ac61, arg0_me84a7c129f447a7d, new ApplyBonusCount.UniformBonusCount(1))
      );
   }

   public static LootItemConditionalFunction.Builder<?> addUniformBonusCount(Holder<Enchantment> arg0_m9f980f1c2a59d821, int arg1_m9f980f1c2a59d821) {
      return simpleBuilder(
         arg2_m77fa9cf5e3dbff61 -> new ApplyBonusCount(
            arg2_m77fa9cf5e3dbff61, arg0_m9f980f1c2a59d821, new ApplyBonusCount.UniformBonusCount(arg1_m9f980f1c2a59d821)
         )
      );
   }

   @Override
   public LootItemFunctionType<ApplyBonusCount> getType() {
      return LootItemFunctions.APPLY_BONUS;
   }

   @Override
   public Set<ContextKey<?>> getReferencedContextParams() {
      return Set.of(LootContextParams.TOOL);
   }

   record BinomialWithBonusCount(int extraRounds, float probability) implements ApplyBonusCount.Formula {
      private static final Codec<ApplyBonusCount.BinomialWithBonusCount> CODEC = RecordCodecBuilder.create(
         arg0_m80f13ab92c0fd7ba -> arg0_m80f13ab92c0fd7ba.group(
               Codec.INT.fieldOf("extra").forGetter(ApplyBonusCount.BinomialWithBonusCount::extraRounds),
               Codec.FLOAT.fieldOf("probability").forGetter(ApplyBonusCount.BinomialWithBonusCount::probability)
            )
            .apply(arg0_m80f13ab92c0fd7ba, ApplyBonusCount.BinomialWithBonusCount::new)
      );
      public static final ApplyBonusCount.FormulaType TYPE = new ApplyBonusCount.FormulaType(
         ResourceLocation.withDefaultNamespace("binomial_with_bonus_count"), CODEC
      );

      @Override
      public ApplyBonusCount.FormulaType getType() {
         return TYPE;
      }

      @Override
      public int calculateNewCount(RandomSource arg0_m617de9910ab8f9dd, int arg1_m617de9910ab8f9dd, int arg2_m617de9910ab8f9dd) {
         for (int local4_1_m617de9910ab8f9dd = 0; local4_1_m617de9910ab8f9dd < arg2_m617de9910ab8f9dd + this.extraRounds; local4_1_m617de9910ab8f9dd++) {
            if (arg0_m617de9910ab8f9dd.nextFloat() < this.probability) {
               arg1_m617de9910ab8f9dd++;
            }
         }

         return arg1_m617de9910ab8f9dd;
      }
   }

   interface Formula {
      int calculateNewCount(RandomSource var1, int var2, int var3);

      ApplyBonusCount.FormulaType getType();
   }

   record FormulaType(ResourceLocation id, Codec<? extends ApplyBonusCount.Formula> codec) {
   }

   record OreDrops() implements ApplyBonusCount.Formula {
      public static final Codec<ApplyBonusCount.OreDrops> CODEC = Codec.unit(ApplyBonusCount.OreDrops::new);
      public static final ApplyBonusCount.FormulaType TYPE = new ApplyBonusCount.FormulaType(ResourceLocation.withDefaultNamespace("ore_drops"), CODEC);

      @Override
      public int calculateNewCount(RandomSource arg0_m20014f5806d6510a, int arg1_m20014f5806d6510a, int arg2_m20014f5806d6510a) {
         if (arg2_m20014f5806d6510a > 0) {
            int local4_1_m20014f5806d6510a = arg0_m20014f5806d6510a.nextInt(arg2_m20014f5806d6510a + 2) - 1;
            if (local4_1_m20014f5806d6510a < 0) {
               local4_1_m20014f5806d6510a = 0;
            }

            return arg1_m20014f5806d6510a * (local4_1_m20014f5806d6510a + 1);
         } else {
            return arg1_m20014f5806d6510a;
         }
      }

      @Override
      public ApplyBonusCount.FormulaType getType() {
         return TYPE;
      }
   }

   record UniformBonusCount(int bonusMultiplier) implements ApplyBonusCount.Formula {
      public static final Codec<ApplyBonusCount.UniformBonusCount> CODEC = RecordCodecBuilder.create(
         arg0_m24afbbb6870c11b7 -> arg0_m24afbbb6870c11b7.group(
               Codec.INT.fieldOf("bonusMultiplier").forGetter(ApplyBonusCount.UniformBonusCount::bonusMultiplier)
            )
            .apply(arg0_m24afbbb6870c11b7, ApplyBonusCount.UniformBonusCount::new)
      );
      public static final ApplyBonusCount.FormulaType TYPE = new ApplyBonusCount.FormulaType(
         ResourceLocation.withDefaultNamespace("uniform_bonus_count"), CODEC
      );

      @Override
      public ApplyBonusCount.FormulaType getType() {
         return TYPE;
      }

      @Override
      public int calculateNewCount(RandomSource arg0_m8e1e7f60051517d6, int arg1_m8e1e7f60051517d6, int arg2_m8e1e7f60051517d6) {
         return arg1_m8e1e7f60051517d6 + arg0_m8e1e7f60051517d6.nextInt(this.bonusMultiplier * arg2_m8e1e7f60051517d6 + 1);
      }
   }
}
