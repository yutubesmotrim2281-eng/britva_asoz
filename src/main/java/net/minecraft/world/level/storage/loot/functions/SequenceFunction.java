package net.minecraft.world.level.storage.loot.functions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;

public class SequenceFunction implements LootItemFunction {
   public static final MapCodec<SequenceFunction> CODEC = RecordCodecBuilder.mapCodec(
      arg0_mf468d513f107eec5 -> arg0_mf468d513f107eec5.group(
            LootItemFunctions.TYPED_CODEC.listOf().fieldOf("functions").forGetter(arg0_mbc4784319ab7f8b6 -> arg0_mbc4784319ab7f8b6.functions)
         )
         .apply(arg0_mf468d513f107eec5, SequenceFunction::new)
   );
   public static final Codec<SequenceFunction> INLINE_CODEC = LootItemFunctions.TYPED_CODEC
      .listOf()
      .xmap(SequenceFunction::new, arg0_mab3dd7babdcb8f2a -> arg0_mab3dd7babdcb8f2a.functions);
   private final List<LootItemFunction> functions;
   private final BiFunction<ItemStack, LootContext, ItemStack> compositeFunction;

   private SequenceFunction(List<LootItemFunction> arg0_m910bd921a38cce2b) {
      this.functions = arg0_m910bd921a38cce2b;
      this.compositeFunction = LootItemFunctions.compose(arg0_m910bd921a38cce2b);
   }

   public ItemStack apply(ItemStack arg0_m4cf7f24c03355f50, LootContext arg1_m4cf7f24c03355f50) {
      return this.compositeFunction.apply(arg0_m4cf7f24c03355f50, arg1_m4cf7f24c03355f50);
   }

   public static SequenceFunction of(List<LootItemFunction> arg0_mff015997c29b1f84) {
      return new SequenceFunction(List.copyOf(arg0_mff015997c29b1f84));
   }

   @Override
   public void validate(ValidationContext arg0_m4778cb5421834ac8) {
      LootItemFunction.super.validate(arg0_m4778cb5421834ac8);

      for (int local2_1_m4778cb5421834ac8 = 0; local2_1_m4778cb5421834ac8 < this.functions.size(); local2_1_m4778cb5421834ac8++) {
         this.functions.get(local2_1_m4778cb5421834ac8).validate(arg0_m4778cb5421834ac8.forChild(".function[" + local2_1_m4778cb5421834ac8 + "]"));
      }
   }

   @Override
   public LootItemFunctionType<SequenceFunction> getType() {
      return LootItemFunctions.SEQUENCE;
   }
}
