package net.minecraft.advancements.critereon;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;

public interface MinMaxBounds<T extends Number> {
   SimpleCommandExceptionType ERROR_EMPTY = new SimpleCommandExceptionType(Component.translatable("argument.range.empty"));
   SimpleCommandExceptionType ERROR_SWAPPED = new SimpleCommandExceptionType(Component.translatable("argument.range.swapped"));

   default Optional<T> unwrapPoint() {
      Optional<T> local1_1_m945279134b4a8e1f = this.min();
      Optional<T> local2_2_m945279134b4a8e1f = this.max();
      return local1_1_m945279134b4a8e1f.equals(local2_2_m945279134b4a8e1f) ? local1_1_m945279134b4a8e1f : Optional.empty();
   }

   Optional<T> max();

   private static <T extends Number> Optional<T> readNumber(
      StringReader arg0_md827e14b23877a50, Function<String, T> arg1_md827e14b23877a50, Supplier<DynamicCommandExceptionType> arg2_md827e14b23877a50
   ) throws CommandSyntaxException {
      int local3_1_md827e14b23877a50 = arg0_md827e14b23877a50.getCursor();

      while (arg0_md827e14b23877a50.canRead() && isAllowedInputChat(arg0_md827e14b23877a50)) {
         arg0_md827e14b23877a50.skip();
      }

      String local4_3_md827e14b23877a50 = arg0_md827e14b23877a50.getString().substring(local3_1_md827e14b23877a50, arg0_md827e14b23877a50.getCursor());
      if (local4_3_md827e14b23877a50.isEmpty()) {
         return Optional.empty();
      }

      try {
         return Optional.of(arg1_md827e14b23877a50.apply(local4_3_md827e14b23877a50));
      } catch (NumberFormatException local5_7_md827e14b23877a50) {
         throw arg2_md827e14b23877a50.get().createWithContext(arg0_md827e14b23877a50, local4_3_md827e14b23877a50);
      }
   }

   default boolean isAny() {
      return this.min().isEmpty() && this.max().isEmpty();
   }

   static <T extends Number, R extends MinMaxBounds<T>> Codec<R> createCodec(
      Codec<T> arg0_mb716b5d1551aed51, MinMaxBounds.BoundsFactory<T, R> arg1_mb716b5d1551aed51
   ) {
      Codec<R> local2_1_mb716b5d1551aed51 = RecordCodecBuilder.create(
         arg2_m0e7c4d3159a67c0c -> arg2_m0e7c4d3159a67c0c.group(
               arg0_mb716b5d1551aed51.optionalFieldOf("min").forGetter(MinMaxBounds::min),
               arg0_mb716b5d1551aed51.optionalFieldOf("max").forGetter(MinMaxBounds::max)
            )
            .apply(arg2_m0e7c4d3159a67c0c, arg1_mb716b5d1551aed51::create)
      );
      return Codec.either(local2_1_mb716b5d1551aed51, arg0_mb716b5d1551aed51)
         .xmap(
            arg1_m2cb266268bf43cd7 -> arg1_m2cb266268bf43cd7.map(
               arg0_m12e6f03f528f74ae -> (R)arg0_m12e6f03f528f74ae,
               arg1_m4434b1d785044290 -> arg1_mb716b5d1551aed51.create(Optional.of((T)arg1_m4434b1d785044290), Optional.of((T)arg1_m4434b1d785044290))
            ),
            arg0_m89368ff30d4026bb -> {
               Optional<T> local1_1_m89368ff30d4026bb = arg0_m89368ff30d4026bb.unwrapPoint();
               return local1_1_m89368ff30d4026bb.isPresent() ? Either.right(local1_1_m89368ff30d4026bb.get()) : Either.left((R)arg0_m89368ff30d4026bb);
            }
         );
   }

   static <T extends Number, R extends MinMaxBounds<T>> R fromReader(
      StringReader arg0_meb008e04a129fad6,
      MinMaxBounds.BoundsFromReaderFactory<T, R> arg1_meb008e04a129fad6,
      Function<String, T> arg2_meb008e04a129fad6,
      Supplier<DynamicCommandExceptionType> arg3_meb008e04a129fad6,
      Function<T, T> arg4_meb008e04a129fad6
   ) throws CommandSyntaxException {
      if (!arg0_meb008e04a129fad6.canRead()) {
         throw ERROR_EMPTY.createWithContext(arg0_meb008e04a129fad6);
      }

      int local5_2_meb008e04a129fad6 = arg0_meb008e04a129fad6.getCursor();

      try {
         Optional<T> local6_3_meb008e04a129fad6 = readNumber(arg0_meb008e04a129fad6, arg2_meb008e04a129fad6, arg3_meb008e04a129fad6)
            .map(arg4_meb008e04a129fad6);
         Optional<T> local7_4_meb008e04a129fad6;
         if (arg0_meb008e04a129fad6.canRead(2) && arg0_meb008e04a129fad6.peek() == '.' && arg0_meb008e04a129fad6.peek(1) == '.') {
            arg0_meb008e04a129fad6.skip();
            arg0_meb008e04a129fad6.skip();
            local7_4_meb008e04a129fad6 = readNumber(arg0_meb008e04a129fad6, arg2_meb008e04a129fad6, arg3_meb008e04a129fad6).map(arg4_meb008e04a129fad6);
            if (local6_3_meb008e04a129fad6.isEmpty() && local7_4_meb008e04a129fad6.isEmpty()) {
               throw ERROR_EMPTY.createWithContext(arg0_meb008e04a129fad6);
            }
         } else {
            local7_4_meb008e04a129fad6 = local6_3_meb008e04a129fad6;
         }

         if (local6_3_meb008e04a129fad6.isEmpty() && local7_4_meb008e04a129fad6.isEmpty()) {
            throw ERROR_EMPTY.createWithContext(arg0_meb008e04a129fad6);
         } else {
            return arg1_meb008e04a129fad6.create(arg0_meb008e04a129fad6, local6_3_meb008e04a129fad6, local7_4_meb008e04a129fad6);
         }
      } catch (CommandSyntaxException local6_10_meb008e04a129fad6) {
         arg0_meb008e04a129fad6.setCursor(local5_2_meb008e04a129fad6);
         throw new CommandSyntaxException(
            local6_10_meb008e04a129fad6.getType(),
            local6_10_meb008e04a129fad6.getRawMessage(),
            local6_10_meb008e04a129fad6.getInput(),
            local5_2_meb008e04a129fad6
         );
      }
   }

   Optional<T> min();

   private static boolean isAllowedInputChat(StringReader arg0_mc5125870627f69ee) {
      char local1_1_mc5125870627f69ee = arg0_mc5125870627f69ee.peek();
      if ((local1_1_mc5125870627f69ee < '0' || local1_1_mc5125870627f69ee > '9') && local1_1_mc5125870627f69ee != '-') {
         return local1_1_mc5125870627f69ee != '.' ? false : !arg0_mc5125870627f69ee.canRead(2) || arg0_mc5125870627f69ee.peek(1) != '.';
      } else {
         return true;
      }
   }

   @FunctionalInterface
   interface BoundsFactory<T extends Number, R extends MinMaxBounds<T>> {
      R create(Optional<T> var1, Optional<T> var2);
   }

   @FunctionalInterface
   interface BoundsFromReaderFactory<T extends Number, R extends MinMaxBounds<T>> {
      R create(StringReader var1, Optional<T> var2, Optional<T> var3) throws CommandSyntaxException;
   }

   record Doubles(Optional<Double> min, Optional<Double> max, Optional<Double> minSq, Optional<Double> maxSq) implements MinMaxBounds<Double> {
      public static final MinMaxBounds.Doubles ANY = new MinMaxBounds.Doubles(Optional.empty(), Optional.empty());
      public static final Codec<MinMaxBounds.Doubles> CODEC = MinMaxBounds.<Double, MinMaxBounds.Doubles>createCodec(Codec.DOUBLE, MinMaxBounds.Doubles::new);

      public static MinMaxBounds.Doubles fromReader(StringReader arg0_mbe4a37b6e570e425) throws CommandSyntaxException {
         return fromReader(arg0_mbe4a37b6e570e425, arg0_mf20a7b3e61167148 -> arg0_mf20a7b3e61167148);
      }

      public static MinMaxBounds.Doubles exactly(double arg0_m786975ae07585b00) {
         return new MinMaxBounds.Doubles(Optional.of(arg0_m786975ae07585b00), Optional.of(arg0_m786975ae07585b00));
      }

      public static MinMaxBounds.Doubles atMost(double arg0_mb860f8749bcf69cb) {
         return new MinMaxBounds.Doubles(Optional.empty(), Optional.of(arg0_mb860f8749bcf69cb));
      }

      private Doubles(Optional<Double> arg0_mcc03dff5f3fe5ff3, Optional<Double> arg1_mcc03dff5f3fe5ff3) {
         this(arg0_mcc03dff5f3fe5ff3, arg1_mcc03dff5f3fe5ff3, squareOpt(arg0_mcc03dff5f3fe5ff3), squareOpt(arg1_mcc03dff5f3fe5ff3));
      }

      public static MinMaxBounds.Doubles atLeast(double arg0_mc3728ff477ee6dfd) {
         return new MinMaxBounds.Doubles(Optional.of(arg0_mc3728ff477ee6dfd), Optional.empty());
      }

      public static MinMaxBounds.Doubles fromReader(StringReader arg0_m11df9bf33b01e5cc, Function<Double, Double> arg1_m11df9bf33b01e5cc) throws CommandSyntaxException {
         return MinMaxBounds.fromReader(
            arg0_m11df9bf33b01e5cc,
            MinMaxBounds.Doubles::create,
            Double::parseDouble,
            CommandSyntaxException.BUILT_IN_EXCEPTIONS::readerInvalidDouble,
            arg1_m11df9bf33b01e5cc
         );
      }

      public boolean matchesSqr(double arg0_m9b4391c2915174da) {
         return this.minSq.isPresent() && this.minSq.get() > arg0_m9b4391c2915174da
            ? false
            : this.maxSq.isEmpty() || !(this.maxSq.get() < arg0_m9b4391c2915174da);
      }

      private static Optional<Double> squareOpt(Optional<Double> arg0_mf05ef16e17279878) {
         return arg0_mf05ef16e17279878.map(arg0_m35a219e207ac91c4 -> arg0_m35a219e207ac91c4 * arg0_m35a219e207ac91c4);
      }

      public boolean matches(double arg0_mc980ed0b1e078c2f) {
         return this.min.isPresent() && this.min.get() > arg0_mc980ed0b1e078c2f ? false : this.max.isEmpty() || !(this.max.get() < arg0_mc980ed0b1e078c2f);
      }

      private static MinMaxBounds.Doubles create(
         StringReader arg0_m09fbd6611d19643b, Optional<Double> arg1_m09fbd6611d19643b, Optional<Double> arg2_m09fbd6611d19643b
      ) throws CommandSyntaxException {
         if (arg1_m09fbd6611d19643b.isPresent() && arg2_m09fbd6611d19643b.isPresent() && arg1_m09fbd6611d19643b.get() > arg2_m09fbd6611d19643b.get()) {
            throw ERROR_SWAPPED.createWithContext(arg0_m09fbd6611d19643b);
         } else {
            return new MinMaxBounds.Doubles(arg1_m09fbd6611d19643b, arg2_m09fbd6611d19643b);
         }
      }

      public static MinMaxBounds.Doubles between(double arg0_m0cb3c9e43169d887, double arg1_m0cb3c9e43169d887) {
         return new MinMaxBounds.Doubles(Optional.of(arg0_m0cb3c9e43169d887), Optional.of(arg1_m0cb3c9e43169d887));
      }
   }

   record Ints(Optional<Integer> min, Optional<Integer> max, Optional<Long> minSq, Optional<Long> maxSq) implements MinMaxBounds<Integer> {
      public static final MinMaxBounds.Ints ANY = new MinMaxBounds.Ints(Optional.empty(), Optional.empty());
      public static final Codec<MinMaxBounds.Ints> CODEC = MinMaxBounds.<Integer, MinMaxBounds.Ints>createCodec(Codec.INT, MinMaxBounds.Ints::new);

      public static MinMaxBounds.Ints fromReader(StringReader arg0_m558ed3d7f55dfbee) throws CommandSyntaxException {
         return fromReader(arg0_m558ed3d7f55dfbee, arg0_m85196f70bc888e24 -> arg0_m85196f70bc888e24);
      }

      public static MinMaxBounds.Ints atMost(int arg0_m9617b45328b31042) {
         return new MinMaxBounds.Ints(Optional.empty(), Optional.of(arg0_m9617b45328b31042));
      }

      private static MinMaxBounds.Ints create(
         StringReader arg0_m1ded83682e5da6da, Optional<Integer> arg1_m1ded83682e5da6da, Optional<Integer> arg2_m1ded83682e5da6da
      ) throws CommandSyntaxException {
         if (arg1_m1ded83682e5da6da.isPresent() && arg2_m1ded83682e5da6da.isPresent() && arg1_m1ded83682e5da6da.get() > arg2_m1ded83682e5da6da.get()) {
            throw ERROR_SWAPPED.createWithContext(arg0_m1ded83682e5da6da);
         } else {
            return new MinMaxBounds.Ints(arg1_m1ded83682e5da6da, arg2_m1ded83682e5da6da);
         }
      }

      public static MinMaxBounds.Ints fromReader(StringReader arg0_me24347397b32d705, Function<Integer, Integer> arg1_me24347397b32d705) throws CommandSyntaxException {
         return MinMaxBounds.fromReader(
            arg0_me24347397b32d705,
            MinMaxBounds.Ints::create,
            Integer::parseInt,
            CommandSyntaxException.BUILT_IN_EXCEPTIONS::readerInvalidInt,
            arg1_me24347397b32d705
         );
      }

      public static MinMaxBounds.Ints exactly(int arg0_m9444b4db65a9a134) {
         return new MinMaxBounds.Ints(Optional.of(arg0_m9444b4db65a9a134), Optional.of(arg0_m9444b4db65a9a134));
      }

      private Ints(Optional<Integer> arg0_m59969ac2081f63c2, Optional<Integer> arg1_m59969ac2081f63c2) {
         this(
            arg0_m59969ac2081f63c2,
            arg1_m59969ac2081f63c2,
            arg0_m59969ac2081f63c2.map(arg0_mfefab7a865ba542a -> arg0_mfefab7a865ba542a.longValue() * arg0_mfefab7a865ba542a.longValue()),
            squareOpt(arg1_m59969ac2081f63c2)
         );
      }

      public static MinMaxBounds.Ints atLeast(int arg0_m109f961805e94ac3) {
         return new MinMaxBounds.Ints(Optional.of(arg0_m109f961805e94ac3), Optional.empty());
      }

      public static MinMaxBounds.Ints between(int arg0_m06666fe9369cf309, int arg1_m06666fe9369cf309) {
         return new MinMaxBounds.Ints(Optional.of(arg0_m06666fe9369cf309), Optional.of(arg1_m06666fe9369cf309));
      }

      private static Optional<Long> squareOpt(Optional<Integer> arg0_m3c730f0185f1c640) {
         return arg0_m3c730f0185f1c640.map(arg0_m211887b545370ce4 -> arg0_m211887b545370ce4.longValue() * arg0_m211887b545370ce4.longValue());
      }

      public boolean matches(int arg0_m8001fad00c408729) {
         return this.min.isPresent() && this.min.get() > arg0_m8001fad00c408729 ? false : this.max.isEmpty() || this.max.get() >= arg0_m8001fad00c408729;
      }

      public boolean matchesSqr(long arg0_md5bad383546c7aea) {
         return this.minSq.isPresent() && this.minSq.get() > arg0_md5bad383546c7aea
            ? false
            : this.maxSq.isEmpty() || this.maxSq.get() >= arg0_md5bad383546c7aea;
      }
   }
}
