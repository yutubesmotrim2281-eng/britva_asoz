package net.minecraft.world.level.storage.loot.predicates;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;

public abstract class CompositeLootItemCondition implements LootItemCondition {
   protected final List<LootItemCondition> terms;
   private final Predicate<LootContext> composedPredicate;

   public final boolean test(LootContext arg0_made0717ec27b6688) {
      return this.composedPredicate.test(arg0_made0717ec27b6688);
   }

   protected CompositeLootItemCondition(List<LootItemCondition> arg0_m3982fa7383937bf1, Predicate<LootContext> arg1_m3982fa7383937bf1) {
      this.terms = arg0_m3982fa7383937bf1;
      this.composedPredicate = arg1_m3982fa7383937bf1;
   }

   protected static <T extends CompositeLootItemCondition> Codec<T> createInlineCodec(Function<List<LootItemCondition>, T> arg0_mcbb190ea9dc1f5bd) {
      return LootItemCondition.DIRECT_CODEC.listOf().xmap(arg0_mcbb190ea9dc1f5bd, arg0_m8a92ec11efc92940 -> arg0_m8a92ec11efc92940.terms);
   }

   @Override
   public void validate(ValidationContext arg0_m7f9acc071049ab09) {
      LootItemCondition.super.validate(arg0_m7f9acc071049ab09);

      for (int local2_1_m7f9acc071049ab09 = 0; local2_1_m7f9acc071049ab09 < this.terms.size(); local2_1_m7f9acc071049ab09++) {
         this.terms.get(local2_1_m7f9acc071049ab09).validate(arg0_m7f9acc071049ab09.forChild(".term[" + local2_1_m7f9acc071049ab09 + "]"));
      }
   }

   protected static <T extends CompositeLootItemCondition> MapCodec<T> createCodec(Function<List<LootItemCondition>, T> arg0_mc3be39d4616794c5) {
      return RecordCodecBuilder.mapCodec(
         arg1_m4bcfe49ea43ab0ef -> arg1_m4bcfe49ea43ab0ef.group(
               LootItemCondition.DIRECT_CODEC.listOf().fieldOf("terms").forGetter(arg0_m09b198769f74d8db -> arg0_m09b198769f74d8db.terms)
            )
            .apply(arg1_m4bcfe49ea43ab0ef, arg0_mc3be39d4616794c5)
      );
   }

   public abstract static class Builder implements LootItemCondition.Builder {
      private final ImmutableList.Builder<LootItemCondition> terms = ImmutableList.builder();

      @Override
      public LootItemCondition build() {
         return this.create(this.terms.build());
      }

      public void addTerm(LootItemCondition.Builder var1) {
         this.terms.add(var1.build());
      }

      protected abstract LootItemCondition create(List<LootItemCondition> var1);

      protected Builder(LootItemCondition.Builder... var1) {
         for (LootItemCondition.Builder var5 : var1) {
            this.terms.add(var5.build());
         }
      }
   }
}
