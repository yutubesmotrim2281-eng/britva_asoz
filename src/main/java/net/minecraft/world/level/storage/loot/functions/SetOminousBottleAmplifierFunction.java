package net.minecraft.world.level.storage.loot.functions;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Set;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.OminousBottleAmplifier;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;

public class SetOminousBottleAmplifierFunction extends LootItemConditionalFunction {
   static final MapCodec<SetOminousBottleAmplifierFunction> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m245885991e246789 -> commonFields(arg0_m245885991e246789)
         .and(NumberProviders.CODEC.fieldOf("amplifier").forGetter(arg0_m7d53a7d01329b0fa -> arg0_m7d53a7d01329b0fa.amplifierGenerator))
         .apply(arg0_m245885991e246789, SetOminousBottleAmplifierFunction::new)
   );
   private final NumberProvider amplifierGenerator;

   public NumberProvider amplifier() {
      return this.amplifierGenerator;
   }

   @Override
   public ItemStack run(ItemStack arg0_m934735dc2ffcbece, LootContext arg1_m934735dc2ffcbece) {
      int local3_1_m934735dc2ffcbece = Mth.clamp(this.amplifierGenerator.getInt(arg1_m934735dc2ffcbece), 0, 4);
      arg0_m934735dc2ffcbece.set(DataComponents.OMINOUS_BOTTLE_AMPLIFIER, new OminousBottleAmplifier(local3_1_m934735dc2ffcbece));
      return arg0_m934735dc2ffcbece;
   }

   @Override
   public LootItemFunctionType<SetOminousBottleAmplifierFunction> getType() {
      return LootItemFunctions.SET_OMINOUS_BOTTLE_AMPLIFIER;
   }

   @Override
   public Set<ContextKey<?>> getReferencedContextParams() {
      return this.amplifierGenerator.getReferencedContextParams();
   }

   private SetOminousBottleAmplifierFunction(List<LootItemCondition> arg0_m319a02024b0befa2, NumberProvider arg1_m319a02024b0befa2) {
      super(arg0_m319a02024b0befa2);
      this.amplifierGenerator = arg1_m319a02024b0befa2;
   }

   public static LootItemConditionalFunction.Builder<?> setAmplifier(NumberProvider arg0_m1607aff317f89608) {
      return simpleBuilder(arg1_mafba03cd0001a1b5 -> new SetOminousBottleAmplifierFunction(arg1_mafba03cd0001a1b5, arg0_m1607aff317f89608));
   }
}
