package net.minecraft.world.level.storage.loot.functions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Set;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;

public class SetItemCountFunction extends LootItemConditionalFunction {
   public static final MapCodec<SetItemCountFunction> CODEC = RecordCodecBuilder.mapCodec(
      arg0_mcdde833923ef2f24 -> commonFields(arg0_mcdde833923ef2f24)
         .and(
            arg0_mcdde833923ef2f24.group(
               NumberProviders.CODEC.fieldOf("count").forGetter(arg0_mc7021e40370479d7 -> arg0_mc7021e40370479d7.value),
               Codec.BOOL.fieldOf("add").orElse(false).forGetter(arg0_m14d2fff7357785fe -> arg0_m14d2fff7357785fe.add)
            )
         )
         .apply(arg0_mcdde833923ef2f24, SetItemCountFunction::new)
   );
   private final NumberProvider value;
   private final boolean add;

   @Override
   public Set<ContextKey<?>> getReferencedContextParams() {
      return this.value.getReferencedContextParams();
   }

   @Override
   public ItemStack run(ItemStack arg0_m4c6edc9a9a404741, LootContext arg1_m4c6edc9a9a404741) {
      int local3_3_m4c6edc9a9a404741 = this.add ? arg0_m4c6edc9a9a404741.getCount() : 0;
      arg0_m4c6edc9a9a404741.setCount(local3_3_m4c6edc9a9a404741 + this.value.getInt(arg1_m4c6edc9a9a404741));
      return arg0_m4c6edc9a9a404741;
   }

   public static LootItemConditionalFunction.Builder<?> setCount(NumberProvider arg0_mf7bfb0d237635561, boolean arg1_mf7bfb0d237635561) {
      return simpleBuilder(arg2_m161eb27279fc74ad -> new SetItemCountFunction(arg2_m161eb27279fc74ad, arg0_mf7bfb0d237635561, arg1_mf7bfb0d237635561));
   }

   private SetItemCountFunction(List<LootItemCondition> arg0_mb3b650495415e292, NumberProvider arg1_mb3b650495415e292, boolean arg2_mb3b650495415e292) {
      super(arg0_mb3b650495415e292);
      this.value = arg1_mb3b650495415e292;
      this.add = arg2_mb3b650495415e292;
   }

   @Override
   public LootItemFunctionType<SetItemCountFunction> getType() {
      return LootItemFunctions.SET_COUNT;
   }

   public static LootItemConditionalFunction.Builder<?> setCount(NumberProvider arg0_m0f8aebd2e2857a08) {
      return simpleBuilder(arg1_m3df35663e48c260b -> new SetItemCountFunction(arg1_m3df35663e48c260b, arg0_m0f8aebd2e2857a08, false));
   }
}
