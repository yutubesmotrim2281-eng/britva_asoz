package net.minecraft.server.network;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record Filterable<T>(T raw, Optional<T> filtered) {
   public <U> Optional<Filterable<U>> resolve(Function<T, Optional<U>> arg0_m167da37d0d744dc1) {
      Optional<U> local2_1_m167da37d0d744dc1 = arg0_m167da37d0d744dc1.apply(this.raw);
      if (local2_1_m167da37d0d744dc1.isEmpty()) {
         return Optional.empty();
      } else if (this.filtered.isPresent()) {
         Optional<U> local3_3_m167da37d0d744dc1 = arg0_m167da37d0d744dc1.apply(this.filtered.get());
         return local3_3_m167da37d0d744dc1.isEmpty()
            ? Optional.empty()
            : Optional.of(new Filterable<>(local2_1_m167da37d0d744dc1.get(), local3_3_m167da37d0d744dc1));
      } else {
         return Optional.of(new Filterable<>(local2_1_m167da37d0d744dc1.get(), Optional.empty()));
      }
   }

   public static <T> Codec<Filterable<T>> codec(Codec<T> arg0_m945a02f5e5063446) {
      Codec<Filterable<T>> local1_1_m945a02f5e5063446 = RecordCodecBuilder.create(
         arg1_m9968fb88fae664d1 -> arg1_m9968fb88fae664d1.group(
               arg0_m945a02f5e5063446.fieldOf("raw").forGetter(Filterable::raw),
               arg0_m945a02f5e5063446.optionalFieldOf("filtered").forGetter(Filterable::filtered)
            )
            .apply(arg1_m9968fb88fae664d1, Filterable::new)
      );
      Codec<Filterable<T>> local2_2_m945a02f5e5063446 = arg0_m945a02f5e5063446.xmap(Filterable::passThrough, Filterable::raw);
      return Codec.withAlternative(local1_1_m945a02f5e5063446, local2_2_m945a02f5e5063446);
   }

   public static <T> Filterable<T> passThrough(T arg0_m144215e15107bab2) {
      return new Filterable<>(arg0_m144215e15107bab2, Optional.empty());
   }

   public static <B extends ByteBuf, T> StreamCodec<B, Filterable<T>> streamCodec(StreamCodec<B, T> arg0_m2337b61af507cf4e) {
      return StreamCodec.composite(
         arg0_m2337b61af507cf4e, Filterable::raw, arg0_m2337b61af507cf4e.apply(ByteBufCodecs::optional), Filterable::filtered, Filterable::new
      );
   }

   public <U> Filterable<U> map(Function<T, U> arg0_m6f1c6d67a81b5d8f) {
      return new Filterable<>(arg0_m6f1c6d67a81b5d8f.apply(this.raw), this.filtered.map(arg0_m6f1c6d67a81b5d8f));
   }

   public T get(boolean arg0_m4dd9b98079cb2ec9) {
      return arg0_m4dd9b98079cb2ec9 ? this.filtered.orElse(this.raw) : this.raw;
   }

   public static Filterable<String> from(FilteredText arg0_m30dd347817b2c8af) {
      return new Filterable<>(
         arg0_m30dd347817b2c8af.raw(), arg0_m30dd347817b2c8af.isFiltered() ? Optional.of(arg0_m30dd347817b2c8af.filteredOrEmpty()) : Optional.empty()
      );
   }
}
