package net.minecraft.world.level.storage.loot.functions;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class ApplyExplosionDecay extends LootItemConditionalFunction {
   public static final MapCodec<ApplyExplosionDecay> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m0493bf5a1576cb41 -> commonFields(arg0_m0493bf5a1576cb41).apply(arg0_m0493bf5a1576cb41, ApplyExplosionDecay::new)
   );

   @Override
   public LootItemFunctionType<ApplyExplosionDecay> getType() {
      return LootItemFunctions.EXPLOSION_DECAY;
   }

   @Override
   public ItemStack run(ItemStack arg0_m4b157779be58b706, LootContext arg1_m4b157779be58b706) {
      Float local3_1_m4b157779be58b706 = arg1_m4b157779be58b706.getOptionalParameter(LootContextParams.EXPLOSION_RADIUS);
      if (local3_1_m4b157779be58b706 != null) {
         RandomSource local4_2_m4b157779be58b706 = arg1_m4b157779be58b706.getRandom();
         float local5_3_m4b157779be58b706 = 1.0F / local3_1_m4b157779be58b706;
         int local6_4_m4b157779be58b706 = arg0_m4b157779be58b706.getCount();
         int local7_5_m4b157779be58b706 = 0;

         for (int local8_6_m4b157779be58b706 = 0; local8_6_m4b157779be58b706 < local6_4_m4b157779be58b706; local8_6_m4b157779be58b706++) {
            if (local4_2_m4b157779be58b706.nextFloat() <= local5_3_m4b157779be58b706) {
               local7_5_m4b157779be58b706++;
            }
         }

         arg0_m4b157779be58b706.setCount(local7_5_m4b157779be58b706);
      }

      return arg0_m4b157779be58b706;
   }

   private ApplyExplosionDecay(List<LootItemCondition> arg0_m747ab3d726f204f7) {
      super(arg0_m747ab3d726f204f7);
   }

   public static LootItemConditionalFunction.Builder<?> explosionDecay() {
      return simpleBuilder(ApplyExplosionDecay::new);
   }
}
