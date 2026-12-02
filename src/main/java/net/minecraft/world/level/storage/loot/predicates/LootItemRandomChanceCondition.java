package net.minecraft.world.level.storage.loot.predicates;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;

public record LootItemRandomChanceCondition(NumberProvider chance) implements LootItemCondition {
   public static final MapCodec<LootItemRandomChanceCondition> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m49083518c25815bf -> arg0_m49083518c25815bf.group(NumberProviders.CODEC.fieldOf("chance").forGetter(LootItemRandomChanceCondition::chance))
         .apply(arg0_m49083518c25815bf, LootItemRandomChanceCondition::new)
   );

   public boolean test(LootContext arg0_m5c8feb91d0e71424) {
      float local2_1_m5c8feb91d0e71424 = this.chance.getFloat(arg0_m5c8feb91d0e71424);
      return arg0_m5c8feb91d0e71424.getRandom().nextFloat() < local2_1_m5c8feb91d0e71424;
   }

   public static LootItemCondition.Builder randomChance(float arg0_m88695267dcc50fc2) {
      return () -> new LootItemRandomChanceCondition(ConstantValue.exactly(arg0_m88695267dcc50fc2));
   }

   @Override
   public LootItemConditionType getType() {
      return LootItemConditions.RANDOM_CHANCE;
   }

   public static LootItemCondition.Builder randomChance(NumberProvider arg0_m06539cb441927d2e) {
      return () -> new LootItemRandomChanceCondition(arg0_m06539cb441927d2e);
   }
}
