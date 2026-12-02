package net.minecraft.world.level.storage.loot;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.ImmutableSet.Builder;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;

public class IntRange {
   private static final Codec<IntRange> RECORD_CODEC = RecordCodecBuilder.create(
      arg0_mf0e42f6ebeedd7f4 -> arg0_mf0e42f6ebeedd7f4.group(
            NumberProviders.CODEC.optionalFieldOf("min").forGetter(arg0_mc6b6b8a4a6aac085 -> Optional.ofNullable(arg0_mc6b6b8a4a6aac085.min)),
            NumberProviders.CODEC.optionalFieldOf("max").forGetter(arg0_mce2cc9d037f5ce0a -> Optional.ofNullable(arg0_mce2cc9d037f5ce0a.max))
         )
         .apply(arg0_mf0e42f6ebeedd7f4, IntRange::new)
   );
   public static final Codec<IntRange> CODEC = Codec.either(Codec.INT, RECORD_CODEC)
      .xmap(arg0_m6d45701db06b4ef9 -> arg0_m6d45701db06b4ef9.map(IntRange::exact, Function.identity()), arg0_m6a547d9f5ff6ff77 -> {
         OptionalInt local1_1_m6a547d9f5ff6ff77 = arg0_m6a547d9f5ff6ff77.unpackExact();
         return local1_1_m6a547d9f5ff6ff77.isPresent() ? Either.left(local1_1_m6a547d9f5ff6ff77.getAsInt()) : Either.right(arg0_m6a547d9f5ff6ff77);
      });
   @Nullable
   private final NumberProvider min;
   @Nullable
   private final NumberProvider max;
   private final IntRange.IntLimiter limiter;
   private final IntRange.IntChecker predicate;

   public static IntRange range(int arg0_m83afb3cfb793aa5e, int arg1_m83afb3cfb793aa5e) {
      return new IntRange(Optional.of(ConstantValue.exactly(arg0_m83afb3cfb793aa5e)), Optional.of(ConstantValue.exactly(arg1_m83afb3cfb793aa5e)));
   }

   private IntRange(@Nullable NumberProvider arg0_m280d0d95f03169c3, @Nullable NumberProvider arg1_m280d0d95f03169c3) {
      this.min = arg0_m280d0d95f03169c3;
      this.max = arg1_m280d0d95f03169c3;
      if (arg0_m280d0d95f03169c3 == null) {
         if (arg1_m280d0d95f03169c3 == null) {
            this.limiter = (arg0_m4cc3dce913e034eb, arg1_m4cc3dce913e034eb) -> arg1_m4cc3dce913e034eb;
            this.predicate = (arg0_m9ae72350957cae7a, arg1_m9ae72350957cae7a) -> true;
         } else {
            this.limiter = (arg1_md19a7fac042fe45d, arg2_md19a7fac042fe45d) -> Math.min(
               arg1_m280d0d95f03169c3.getInt(arg1_md19a7fac042fe45d), arg2_md19a7fac042fe45d
            );
            this.predicate = (arg1_md28b25d43826509a, arg2_md28b25d43826509a) -> arg2_md28b25d43826509a
               <= arg1_m280d0d95f03169c3.getInt(arg1_md28b25d43826509a);
         }
      } else if (arg1_m280d0d95f03169c3 == null) {
         this.limiter = (arg1_m14778c6503785e14, arg2_m14778c6503785e14) -> Math.max(
            arg0_m280d0d95f03169c3.getInt(arg1_m14778c6503785e14), arg2_m14778c6503785e14
         );
         this.predicate = (arg1_m012e4984706ed93f, arg2_m012e4984706ed93f) -> arg2_m012e4984706ed93f >= arg0_m280d0d95f03169c3.getInt(arg1_m012e4984706ed93f);
      } else {
         this.limiter = (arg2_m82a2b0ee63ad4c9f, arg3_m82a2b0ee63ad4c9f) -> Mth.clamp(
            arg3_m82a2b0ee63ad4c9f, arg0_m280d0d95f03169c3.getInt(arg2_m82a2b0ee63ad4c9f), arg1_m280d0d95f03169c3.getInt(arg2_m82a2b0ee63ad4c9f)
         );
         this.predicate = (arg2_m228bc8982bbed890, arg3_m228bc8982bbed890) -> arg3_m228bc8982bbed890 >= arg0_m280d0d95f03169c3.getInt(arg2_m228bc8982bbed890)
            && arg3_m228bc8982bbed890 <= arg1_m280d0d95f03169c3.getInt(arg2_m228bc8982bbed890);
      }
   }

   public static IntRange exact(int arg0_m8dd7e5805a16e0af) {
      ConstantValue local1_1_m8dd7e5805a16e0af = ConstantValue.exactly(arg0_m8dd7e5805a16e0af);
      return new IntRange(Optional.of(local1_1_m8dd7e5805a16e0af), Optional.of(local1_1_m8dd7e5805a16e0af));
   }

   public static IntRange lowerBound(int arg0_m5e7e627a058db703) {
      return new IntRange(Optional.of(ConstantValue.exactly(arg0_m5e7e627a058db703)), Optional.empty());
   }

   public int clamp(LootContext arg0_m6097008de1f2a804, int arg1_m6097008de1f2a804) {
      return this.limiter.apply(arg0_m6097008de1f2a804, arg1_m6097008de1f2a804);
   }

   public static IntRange upperBound(int arg0_m7fd68f325eed87ea) {
      return new IntRange(Optional.empty(), Optional.of(ConstantValue.exactly(arg0_m7fd68f325eed87ea)));
   }

   public Set<ContextKey<?>> getReferencedContextParams() {
      Builder<ContextKey<?>> local1_1_md6068d85ac5ff6e6 = ImmutableSet.builder();
      if (this.min != null) {
         local1_1_md6068d85ac5ff6e6.addAll(this.min.getReferencedContextParams());
      }

      if (this.max != null) {
         local1_1_md6068d85ac5ff6e6.addAll(this.max.getReferencedContextParams());
      }

      return local1_1_md6068d85ac5ff6e6.build();
   }

   private IntRange(Optional<NumberProvider> arg0_me9e6ca741e69a68c, Optional<NumberProvider> arg1_me9e6ca741e69a68c) {
      this(arg0_me9e6ca741e69a68c.orElse(null), arg1_me9e6ca741e69a68c.orElse(null));
   }

   private OptionalInt unpackExact() {
      return Objects.equals(this.min, this.max)
            && this.min instanceof ConstantValue local1_1_m65e8771a37419b2f
            && Math.floor(local1_1_m65e8771a37419b2f.value()) == local1_1_m65e8771a37419b2f.value()
         ? OptionalInt.of((int)local1_1_m65e8771a37419b2f.value())
         : OptionalInt.empty();
   }

   public boolean test(LootContext arg0_mad9c2dbbb49ee3d5, int arg1_mad9c2dbbb49ee3d5) {
      return this.predicate.test(arg0_mad9c2dbbb49ee3d5, arg1_mad9c2dbbb49ee3d5);
   }

   @FunctionalInterface
   interface IntChecker {
      boolean test(LootContext var1, int var2);
   }

   @FunctionalInterface
   interface IntLimiter {
      int apply(LootContext var1, int var2);
   }
}
