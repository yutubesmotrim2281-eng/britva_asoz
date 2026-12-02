package net.minecraft.world.level.storage.loot.predicates;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.loot.LootContext;

public record WeatherCheck(Optional<Boolean> isRaining, Optional<Boolean> isThundering) implements LootItemCondition {
   public static final MapCodec<WeatherCheck> CODEC = RecordCodecBuilder.mapCodec(
      var0 -> var0.group(
            Codec.BOOL.optionalFieldOf("raining").forGetter(WeatherCheck::isRaining),
            Codec.BOOL.optionalFieldOf("thundering").forGetter(WeatherCheck::isThundering)
         )
         .apply(var0, WeatherCheck::new)
   );

   public static WeatherCheck.Builder weather() {
      return new WeatherCheck.Builder();
   }

   @Override
   public LootItemConditionType getType() {
      return LootItemConditions.WEATHER_CHECK;
   }

   public boolean test(LootContext var1) {
      ServerLevel var2 = var1.getLevel();
      return this.isRaining.isPresent() && this.isRaining.get() != var2.isRaining()
         ? false
         : !this.isThundering.isPresent() || this.isThundering.get() == var2.isThundering();
   }

   public static class Builder implements LootItemCondition.Builder {
      private Optional<Boolean> isRaining = Optional.empty();
      private Optional<Boolean> isThundering = Optional.empty();

      public WeatherCheck.Builder setThundering(boolean arg0_mc915ef3b8162b7ad) {
         this.isThundering = Optional.of(arg0_mc915ef3b8162b7ad);
         return this;
      }

      public WeatherCheck.Builder setRaining(boolean arg0_m482a32782616e298) {
         this.isRaining = Optional.of(arg0_m482a32782616e298);
         return this;
      }

      public WeatherCheck build() {
         return new WeatherCheck(this.isRaining, this.isThundering);
      }
   }
}
