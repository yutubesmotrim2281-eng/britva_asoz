package net.minecraft.world.level.storage.loot.providers.number;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.storage.loot.LootContext;

public record ConstantValue(float value) implements NumberProvider {
   public static final MapCodec<ConstantValue> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m6e5060a35d980481 -> arg0_m6e5060a35d980481.group(Codec.FLOAT.fieldOf("value").forGetter(ConstantValue::value))
         .apply(arg0_m6e5060a35d980481, ConstantValue::new)
   );
   public static final Codec<ConstantValue> INLINE_CODEC = Codec.FLOAT.xmap(ConstantValue::new, ConstantValue::value);

   @Override
   public float getFloat(LootContext arg0_m3f89c1504d424ca9) {
      return this.value;
   }

   @Override
   public int hashCode() {
      return this.value != 0.0F ? Float.floatToIntBits(this.value) : 0;
   }

   public static ConstantValue exactly(float arg0_m3d6bebd5180b0941) {
      return new ConstantValue(arg0_m3d6bebd5180b0941);
   }

   @Override
   public LootNumberProviderType getType() {
      return NumberProviders.CONSTANT;
   }

   @Override
   public boolean equals(Object arg0_m7b67c246a3173356) {
      if (this == arg0_m7b67c246a3173356) {
         return true;
      } else {
         return arg0_m7b67c246a3173356 != null && this.getClass() == arg0_m7b67c246a3173356.getClass()
            ? Float.compare(((ConstantValue)arg0_m7b67c246a3173356).value, this.value) == 0
            : false;
      }
   }
}
