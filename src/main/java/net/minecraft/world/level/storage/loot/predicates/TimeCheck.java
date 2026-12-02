package net.minecraft.world.level.storage.loot.predicates;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.level.storage.loot.IntRange;
import net.minecraft.world.level.storage.loot.LootContext;

public record TimeCheck(Optional<Long> period, IntRange value) implements LootItemCondition {
   public static final MapCodec<TimeCheck> CODEC = RecordCodecBuilder.mapCodec(
      arg0_mbf62e68f966c80a6 -> arg0_mbf62e68f966c80a6.group(
            Codec.LONG.optionalFieldOf("period").forGetter(TimeCheck::period), IntRange.CODEC.fieldOf("value").forGetter(TimeCheck::value)
         )
         .apply(arg0_mbf62e68f966c80a6, TimeCheck::new)
   );

   @Override
   public LootItemConditionType getType() {
      return LootItemConditions.TIME_CHECK;
   }

   public static TimeCheck.Builder time(IntRange arg0_m1fbafadf54a9000f) {
      return new TimeCheck.Builder(arg0_m1fbafadf54a9000f);
   }

   @Override
   public Set<ContextKey<?>> getReferencedContextParams() {
      return this.value.getReferencedContextParams();
   }

   public boolean test(LootContext arg0_mbe17ad45837806e8) {
      ServerLevel local2_1_mbe17ad45837806e8 = arg0_mbe17ad45837806e8.getLevel();
      long local3_2_mbe17ad45837806e8 = local2_1_mbe17ad45837806e8.getDayTime();
      if (this.period.isPresent()) {
         local3_2_mbe17ad45837806e8 %= this.period.get();
      }

      return this.value.test(arg0_mbe17ad45837806e8, (int)local3_2_mbe17ad45837806e8);
   }

   public static class Builder implements LootItemCondition.Builder {
      private Optional<Long> period = Optional.empty();
      private final IntRange value;

      public TimeCheck.Builder setPeriod(long arg0_m4112b494f05da889) {
         this.period = Optional.of(arg0_m4112b494f05da889);
         return this;
      }

      public Builder(IntRange arg0_m6534bf5899fa4ddd) {
         this.value = arg0_m6534bf5899fa4ddd;
      }

      public TimeCheck build() {
         return new TimeCheck(this.period, this.value);
      }
   }
}
