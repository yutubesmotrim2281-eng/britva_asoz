package net.minecraft.world.entity.ai.memory;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.util.VisibleForDebug;

public class ExpirableValue<T> {
   private final T value;
   private long timeToLive;

   public void tick() {
      if (this.canExpire()) {
         this.timeToLive--;
      }
   }

   public T getValue() {
      return this.value;
   }

   public long getTimeToLive() {
      return this.timeToLive;
   }

   public boolean hasExpired() {
      return this.timeToLive <= 0L;
   }

   public static <T> ExpirableValue<T> of(T arg0_m6174a965a292a888) {
      return new ExpirableValue<>(arg0_m6174a965a292a888, Long.MAX_VALUE);
   }

   @Override
   public String toString() {
      return this.value + (this.canExpire() ? " (ttl: " + this.timeToLive + ")" : "");
   }

   public static <T> ExpirableValue<T> of(T arg0_m6031e3cfca94e6d6, long arg1_m6031e3cfca94e6d6) {
      return new ExpirableValue<>(arg0_m6031e3cfca94e6d6, arg1_m6031e3cfca94e6d6);
   }

   public ExpirableValue(T arg0_m4a9e13cb8c9bf603, long arg1_m4a9e13cb8c9bf603) {
      this.value = arg0_m4a9e13cb8c9bf603;
      this.timeToLive = arg1_m4a9e13cb8c9bf603;
   }

   @net.minecraft.util.VisibleForDebug
   public boolean canExpire() {
      return this.timeToLive != Long.MAX_VALUE;
   }

   public static <T> Codec<ExpirableValue<T>> codec(Codec<T> arg0_maad5ff13da32fb0a) {
      return RecordCodecBuilder.create(
         arg1_m7ed4b1c141232493 -> arg1_m7ed4b1c141232493.group(
               arg0_maad5ff13da32fb0a.fieldOf("value").forGetter(arg0_mf593714a2ce28e0f -> arg0_mf593714a2ce28e0f.value),
               Codec.LONG
                  .lenientOptionalFieldOf("ttl")
                  .forGetter(arg0_mc6e9773a8562670f -> arg0_mc6e9773a8562670f.canExpire() ? Optional.of(arg0_mc6e9773a8562670f.timeToLive) : Optional.empty())
            )
            .apply(
               arg1_m7ed4b1c141232493,
               (arg0_m135a42a8becdd0c0, arg1_m135a42a8becdd0c0) -> new ExpirableValue<>(arg0_m135a42a8becdd0c0, arg1_m135a42a8becdd0c0.orElse(Long.MAX_VALUE))
            )
      );
   }
}
