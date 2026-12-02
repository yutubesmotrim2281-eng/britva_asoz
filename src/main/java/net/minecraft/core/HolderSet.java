package net.minecraft.core;

import com.mojang.datafixers.util.Either;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.Spliterator;
import java.util.function.Function;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import org.jetbrains.annotations.VisibleForTesting;

public interface HolderSet<T> extends Iterable<Holder<T>> {
   Stream<Holder<T>> stream();

   Holder<T> get(int var1);

   Either<TagKey<T>, List<Holder<T>>> unwrap();

   @Deprecated
   @VisibleForTesting
   static <T> HolderSet.Named<T> emptyNamed(HolderOwner<T> var0, TagKey<T> var1) {
      return new HolderSet.Named<T>(var0, var1) {
         @Override
         protected List<Holder<T>> contents() {
            throw new UnsupportedOperationException("Tag " + this.key() + " can't be dereferenced during construction");
         }
      };
   }

   static <T> HolderSet<T> empty() {
      return (HolderSet<T>)HolderSet.Direct.EMPTY;
   }

   @SafeVarargs
   static <T> HolderSet.Direct<T> direct(Holder<T>... var0) {
      return new HolderSet.Direct<>(List.of(var0));
   }

   static <E, T> HolderSet.Direct<T> direct(Function<E, Holder<T>> var0, Collection<E> var1) {
      return direct(var1.stream().map(var0).toList());
   }

   Optional<TagKey<T>> unwrapKey();

   static <T> HolderSet.Direct<T> direct(List<? extends Holder<T>> var0) {
      return new HolderSet.Direct<>(List.copyOf(var0));
   }

   @SafeVarargs
   static <E, T> HolderSet.Direct<T> direct(Function<E, Holder<T>> var0, E... var1) {
      return direct(Stream.of(var1).map(var0).toList());
   }

   boolean contains(Holder<T> var1);

   boolean isBound();

   boolean canSerializeIn(HolderOwner<T> var1);

   int size();

   Optional<Holder<T>> getRandomElement(RandomSource var1);

   final class Direct<T> extends HolderSet.ListBacked<T> {
      static final HolderSet.Direct<?> EMPTY = new HolderSet.Direct(List.of());
      private final List<Holder<T>> contents;
      @Nullable
      private Set<Holder<T>> contentsSet;

      Direct(List<Holder<T>> var1) {
         this.contents = var1;
      }

      @Override
      public String toString() {
         return "DirectSet[" + this.contents + "]";
      }

      @Override
      public boolean isBound() {
         return true;
      }

      @Override
      public Optional<TagKey<T>> unwrapKey() {
         return Optional.empty();
      }

      @Override
      public int hashCode() {
         return this.contents.hashCode();
      }

      @Override
      public boolean contains(Holder<T> var1) {
         if (this.contentsSet == null) {
            this.contentsSet = Set.copyOf(this.contents);
         }

         return this.contentsSet.contains(var1);
      }

      @Override
      protected List<Holder<T>> contents() {
         return this.contents;
      }

      @Override
      public boolean equals(Object var1) {
         return this == var1 ? true : var1 instanceof HolderSet.Direct var2 && this.contents.equals(var2.contents);
      }

      @Override
      public Either<TagKey<T>, List<Holder<T>>> unwrap() {
         return Either.right(this.contents);
      }
   }

   abstract class ListBacked<T> implements HolderSet<T> {
      @Override
      public Iterator<Holder<T>> iterator() {
         return this.contents().iterator();
      }

      @Override
      public boolean canSerializeIn(HolderOwner<T> arg0_m09915118d2ef57b5) {
         return true;
      }

      @Override
      public Holder<T> get(int arg0_m916768961d9b1ef3) {
         return this.contents().get(arg0_m916768961d9b1ef3);
      }

      @Override
      public int size() {
         return this.contents().size();
      }

      @Override
      public Stream<Holder<T>> stream() {
         return this.contents().stream();
      }

      protected abstract List<Holder<T>> contents();

      @Override
      public Spliterator<Holder<T>> spliterator() {
         return this.contents().spliterator();
      }

      @Override
      public Optional<Holder<T>> getRandomElement(RandomSource arg0_m278fc7cb9c392efe) {
         return Util.getRandomSafe(this.contents(), arg0_m278fc7cb9c392efe);
      }
   }

   class Named<T> extends HolderSet.ListBacked<T> {
      private final HolderOwner<T> owner;
      private final TagKey<T> key;
      @Nullable
      private List<Holder<T>> contents;

      @Override
      protected List<Holder<T>> contents() {
         if (this.contents == null) {
            throw new IllegalStateException("Trying to access unbound tag '" + this.key + "' from registry " + this.owner);
         } else {
            return this.contents;
         }
      }

      @Override
      public String toString() {
         return "NamedSet(" + this.key + ")[" + this.contents + "]";
      }

      @Override
      public boolean isBound() {
         return this.contents != null;
      }

      @Override
      public Either<TagKey<T>, List<Holder<T>>> unwrap() {
         return Either.left(this.key);
      }

      void bind(List<Holder<T>> var1) {
         this.contents = List.copyOf(var1);
      }

      public TagKey<T> key() {
         return this.key;
      }

      Named(HolderOwner<T> var1, TagKey<T> var2) {
         this.owner = var1;
         this.key = var2;
      }

      @Override
      public boolean contains(Holder<T> var1) {
         return var1.is(this.key);
      }

      @Override
      public Optional<TagKey<T>> unwrapKey() {
         return Optional.of(this.key);
      }

      @Override
      public boolean canSerializeIn(HolderOwner<T> var1) {
         return this.owner.canSerializeIn(var1);
      }
   }
}
