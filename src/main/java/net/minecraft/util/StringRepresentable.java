package net.minecraft.util;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Keyable;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.Util;

public interface StringRepresentable {
   int PRE_BUILT_MAP_THRESHOLD = 16;

   static <E extends Enum<E> & StringRepresentable> StringRepresentable.EnumCodec<E> fromEnumWithMapping(Supplier<E[]> var0, Function<String, String> var1) {
      E[] var2 = (E[])var0.get();
      java.util.function.Function<java.lang.String,E> var3 = createNameLookup(var2, var1);
      return new StringRepresentable.EnumCodec<>((E[])var2, var3);
   }

   String getSerializedName();

   static Keyable keys(final StringRepresentable[] var0) {
      return new Keyable() {
         @Override
         public <T> Stream<T> keys(DynamicOps<T> var1) {
            return Arrays.stream(var0).map(StringRepresentable::getSerializedName).map(var1::createString);
         }
      };
   }

   static <E extends Enum<E> & StringRepresentable> StringRepresentable.EnumCodec<E> fromEnum(Supplier<E[]> var0) {
      return fromEnumWithMapping(var0, var0x -> var0x);
   }

   static <T extends StringRepresentable> Codec<T> fromValues(Supplier<T[]> var0) {
      T[] var1 = (T[])var0.get();
      java.util.function.Function<java.lang.String,T> var2 = createNameLookup(var1, var0x -> var0x);
      java.util.function.ToIntFunction<T> var3 = Util.createIndexLookup(Arrays.asList(var1));
      return new StringRepresentable.StringRepresentableCodec<>((T[])var1, var2, var3);
   }

   static <T extends StringRepresentable> Function<String, T> createNameLookup(T[] var0, Function<String, String> var1) {
      if (var0.length > 16) {
         java.util.Map<java.lang.String,net.minecraft.util.StringRepresentable> var2 = Arrays.stream(var0).collect(Collectors.toMap(var1x -> (String)var1.apply(var1x.getSerializedName()), var0x -> (StringRepresentable)var0x));
         return var1x -> (T)(var1x == null ? null : var2.get(var1x));
      } else {
         return var2x -> {
            for (T var6 : var0) {
               if (((String)var1.apply(var6.getSerializedName())).equals(var2x)) {
                  return (T)var6;
               }
            }

            return null;
         };
      }
   }

   @Deprecated
   class EnumCodec<E extends Enum<E> & StringRepresentable> extends StringRepresentable.StringRepresentableCodec<E> {
      private final Function<String, E> resolver;

      public EnumCodec(E[] var1, Function<String, E> var2) {
         super((E[])var1, var2, var0 -> var0.ordinal());
         this.resolver = var2;
      }

      @Nullable
      public E byName(@Nullable String var1) {
         return this.resolver.apply(var1);
      }

      public E byName(@Nullable String var1, Supplier<? extends E> var2) {
         return Objects.requireNonNullElseGet(this.byName(var1), var2);
      }

      public E byName(@Nullable String var1, E var2) {
         return Objects.requireNonNullElse(this.byName(var1), (E)var2);
      }
   }

   class StringRepresentableCodec<S extends StringRepresentable> implements Codec<S> {
      private final Codec<S> codec;

      @Override
      public <T> DataResult<Pair<S, T>> decode(DynamicOps<T> arg0_m525498656ac6f7f3, T arg1_m525498656ac6f7f3) {
         return this.codec.decode(arg0_m525498656ac6f7f3, arg1_m525498656ac6f7f3);
      }

      public <T> DataResult<T> encode(S arg0_m6aaca6c94715e498, DynamicOps<T> arg1_m6aaca6c94715e498, T arg2_m6aaca6c94715e498) {
         return this.codec.encode(arg0_m6aaca6c94715e498, arg1_m6aaca6c94715e498, arg2_m6aaca6c94715e498);
      }

      public StringRepresentableCodec(S[] arg0_m0af99185e85ce643, Function<String, S> arg1_m0af99185e85ce643, ToIntFunction<S> arg2_m0af99185e85ce643) {
         this.codec = ExtraCodecs.orCompressed(
            Codec.stringResolver(StringRepresentable::getSerializedName, arg1_m0af99185e85ce643),
            ExtraCodecs.idResolverCodec(
               arg2_m0af99185e85ce643,
               arg1_mfe6206c99a4cc014 -> arg1_mfe6206c99a4cc014 >= 0 && arg1_mfe6206c99a4cc014 < arg0_m0af99185e85ce643.length
                  ? arg0_m0af99185e85ce643[arg1_mfe6206c99a4cc014]
                  : null,
               -1
            )
         );
      }
   }
}
