package net.minecraft.advancements.critereon;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;

public record StatePropertiesPredicate(List<StatePropertiesPredicate.PropertyMatcher> properties) {
   private static final Codec<List<StatePropertiesPredicate.PropertyMatcher>> PROPERTIES_CODEC = Codec.unboundedMap(
         Codec.STRING, StatePropertiesPredicate.ValueMatcher.CODEC
      )
      .xmap(
         var0 -> var0.entrySet().stream().map(var0x -> new StatePropertiesPredicate.PropertyMatcher(var0x.getKey(), var0x.getValue())).toList(),
         var0 -> var0.stream()
            .collect(Collectors.toMap(StatePropertiesPredicate.PropertyMatcher::name, StatePropertiesPredicate.PropertyMatcher::valueMatcher))
      );
   public static final Codec<StatePropertiesPredicate> CODEC = PROPERTIES_CODEC.xmap(StatePropertiesPredicate::new, StatePropertiesPredicate::properties);
   public static final StreamCodec<ByteBuf, StatePropertiesPredicate> STREAM_CODEC = StatePropertiesPredicate.PropertyMatcher.STREAM_CODEC
      .apply(ByteBufCodecs.list())
      .map(StatePropertiesPredicate::new, StatePropertiesPredicate::properties);

   public boolean matches(FluidState var1) {
      return this.matches(var1.getType().getStateDefinition(), var1);
   }

   public boolean matches(BlockState var1) {
      return this.matches(var1.getBlock().getStateDefinition(), var1);
   }

   public <S extends StateHolder<?, S>> boolean matches(StateDefinition<?, S> var1, S var2) {
      for (StatePropertiesPredicate.PropertyMatcher var4 : this.properties) {
         if (!var4.match(var1, (S)var2)) {
            return false;
         }
      }

      return true;
   }

   public Optional<String> checkState(StateDefinition<?, ?> var1) {
      for (StatePropertiesPredicate.PropertyMatcher var3 : this.properties) {
         java.util.Optional<java.lang.String> var4 = var3.checkState(var1);
         if (var4.isPresent()) {
            return var4;
         }
      }

      return Optional.empty();
   }

   public static class Builder {
      private final ImmutableList.Builder<StatePropertiesPredicate.PropertyMatcher> matchers = ImmutableList.builder();

      public <T extends Comparable<T> & StringRepresentable> StatePropertiesPredicate.Builder hasProperty(
         Property<T> arg0_m481a05d12dd0e40b, T arg1_m481a05d12dd0e40b
      ) {
         return this.hasProperty(arg0_m481a05d12dd0e40b, arg1_m481a05d12dd0e40b.getSerializedName());
      }

      public static StatePropertiesPredicate.Builder properties() {
         return new StatePropertiesPredicate.Builder();
      }

      private Builder() {
      }

      public Optional<StatePropertiesPredicate> build() {
         return Optional.of(new StatePropertiesPredicate(this.matchers.build()));
      }

      public StatePropertiesPredicate.Builder hasProperty(Property<Boolean> arg0_m5e77a552bd88c78f, boolean arg1_m5e77a552bd88c78f) {
         return this.hasProperty(arg0_m5e77a552bd88c78f, Boolean.toString(arg1_m5e77a552bd88c78f));
      }

      public StatePropertiesPredicate.Builder hasProperty(Property<?> arg0_mc2f70dd2e58e9632, String arg1_mc2f70dd2e58e9632) {
         this.matchers
            .add(
               new StatePropertiesPredicate.PropertyMatcher(arg0_mc2f70dd2e58e9632.getName(), new StatePropertiesPredicate.ExactMatcher(arg1_mc2f70dd2e58e9632))
            );
         return this;
      }

      public StatePropertiesPredicate.Builder hasProperty(Property<Integer> arg0_mcf2ffc0f913214ea, int arg1_mcf2ffc0f913214ea) {
         return this.hasProperty(arg0_mcf2ffc0f913214ea, Integer.toString(arg1_mcf2ffc0f913214ea));
      }
   }

   record ExactMatcher(String value) implements StatePropertiesPredicate.ValueMatcher {
      public static final Codec<StatePropertiesPredicate.ExactMatcher> CODEC = Codec.STRING
         .xmap(StatePropertiesPredicate.ExactMatcher::new, StatePropertiesPredicate.ExactMatcher::value);
      public static final StreamCodec<ByteBuf, StatePropertiesPredicate.ExactMatcher> STREAM_CODEC = ByteBufCodecs.STRING_UTF8
         .map(StatePropertiesPredicate.ExactMatcher::new, StatePropertiesPredicate.ExactMatcher::value);

      @Override
      public <T extends Comparable<T>> boolean match(StateHolder<?, ?> var1, Property<T> var2) {
         T var3 = var1.getValue(var2);
         java.util.Optional<T> var4 = var2.getValue(this.value);
         return var4.isPresent() && var3.compareTo(var4.get()) == 0;
      }
   }

   record PropertyMatcher(String name, StatePropertiesPredicate.ValueMatcher valueMatcher) {
      public static final StreamCodec<ByteBuf, StatePropertiesPredicate.PropertyMatcher> STREAM_CODEC = StreamCodec.composite(
         ByteBufCodecs.STRING_UTF8,
         StatePropertiesPredicate.PropertyMatcher::name,
         StatePropertiesPredicate.ValueMatcher.STREAM_CODEC,
         StatePropertiesPredicate.PropertyMatcher::valueMatcher,
         StatePropertiesPredicate.PropertyMatcher::new
      );

      public <S extends StateHolder<?, S>> boolean match(StateDefinition<?, S> var1, S var2) {
         Property var3 = var1.getProperty(this.name);
         return var3 != null && this.valueMatcher.match(var2, var3);
      }

      public Optional<String> checkState(StateDefinition<?, ?> var1) {
         Property var2 = var1.getProperty(this.name);
         return var2 != null ? Optional.empty() : Optional.of(this.name);
      }
   }

   record RangedMatcher(Optional<String> minValue, Optional<String> maxValue) implements StatePropertiesPredicate.ValueMatcher {
      public static final Codec<StatePropertiesPredicate.RangedMatcher> CODEC = RecordCodecBuilder.create(
         var0 -> var0.group(
               Codec.STRING.optionalFieldOf("min").forGetter(StatePropertiesPredicate.RangedMatcher::minValue),
               Codec.STRING.optionalFieldOf("max").forGetter(StatePropertiesPredicate.RangedMatcher::maxValue)
            )
            .apply(var0, StatePropertiesPredicate.RangedMatcher::new)
      );
      public static final StreamCodec<ByteBuf, StatePropertiesPredicate.RangedMatcher> STREAM_CODEC = StreamCodec.composite(
         ByteBufCodecs.optional(ByteBufCodecs.STRING_UTF8),
         StatePropertiesPredicate.RangedMatcher::minValue,
         ByteBufCodecs.optional(ByteBufCodecs.STRING_UTF8),
         StatePropertiesPredicate.RangedMatcher::maxValue,
         StatePropertiesPredicate.RangedMatcher::new
      );

      @Override
      public <T extends Comparable<T>> boolean match(StateHolder<?, ?> var1, Property<T> var2) {
         T var3 = var1.getValue(var2);
         if (this.minValue.isPresent()) {
            java.util.Optional<T> var4 = var2.getValue(this.minValue.get());
            if (var4.isEmpty() || var3.compareTo(var4.get()) < 0) {
               return false;
            }
         }

         if (this.maxValue.isPresent()) {
            java.util.Optional<T> var5 = var2.getValue(this.maxValue.get());
            if (var5.isEmpty() || var3.compareTo(var5.get()) > 0) {
               return false;
            }
         }

         return true;
      }
   }

   interface ValueMatcher {
      Codec<StatePropertiesPredicate.ValueMatcher> CODEC = Codec.either(
            StatePropertiesPredicate.ExactMatcher.CODEC, StatePropertiesPredicate.RangedMatcher.CODEC
         )
         .xmap(Either::unwrap, var0 -> {
            if (var0 instanceof StatePropertiesPredicate.ExactMatcher var1) {
               return Either.left(var1);
            } else if (var0 instanceof StatePropertiesPredicate.RangedMatcher var2) {
               return Either.right(var2);
            } else {
               throw new UnsupportedOperationException();
            }
         });
      StreamCodec<ByteBuf, StatePropertiesPredicate.ValueMatcher> STREAM_CODEC = ByteBufCodecs.either(
            StatePropertiesPredicate.ExactMatcher.STREAM_CODEC, StatePropertiesPredicate.RangedMatcher.STREAM_CODEC
         )
         .map(Either::unwrap, var0 -> {
            if (var0 instanceof StatePropertiesPredicate.ExactMatcher var1) {
               return Either.left(var1);
            } else if (var0 instanceof StatePropertiesPredicate.RangedMatcher var2) {
               return Either.right(var2);
            } else {
               throw new UnsupportedOperationException();
            }
         });

      <T extends Comparable<T>> boolean match(StateHolder<?, ?> var1, Property<T> var2);
   }
}
