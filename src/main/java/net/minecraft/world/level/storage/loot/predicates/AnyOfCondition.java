package net.minecraft.world.level.storage.loot.predicates;

import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.Util;

public class AnyOfCondition extends CompositeLootItemCondition {
   public static final MapCodec<AnyOfCondition> CODEC = createCodec(AnyOfCondition::new);

   public static AnyOfCondition.Builder anyOf(LootItemCondition.Builder... var0) {
      return new AnyOfCondition.Builder(var0);
   }

   @Override
   public LootItemConditionType getType() {
      return LootItemConditions.ANY_OF;
   }

   AnyOfCondition(List<LootItemCondition> var1) {
      super(var1, Util.anyOf(var1));
   }

   public static class Builder extends CompositeLootItemCondition.Builder {
      @Override
      public AnyOfCondition.Builder or(LootItemCondition.Builder var1) {
         this.addTerm(var1);
         return this;
      }

      public Builder(LootItemCondition.Builder... var1) {
         super(var1);
      }

      @Override
      protected LootItemCondition create(List<LootItemCondition> var1) {
         return new AnyOfCondition(var1);
      }
   }
}
