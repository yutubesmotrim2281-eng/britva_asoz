package net.minecraft.advancements.critereon;

import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public interface CollectionContentsPredicate<T, P extends Predicate<T>> extends Predicate<Iterable<T>> {
   static <T, P extends Predicate<T>> Codec<CollectionContentsPredicate<T, P>> codec(Codec<P> var0) {
      return var0.listOf().xmap(CollectionContentsPredicate::of, CollectionContentsPredicate::unpack);
   }

   static <T, P extends Predicate<T>> CollectionContentsPredicate<T, P> of(List<P> var0) {
      return switch (var0.size()) {
         case 0 -> new CollectionContentsPredicate.Zero();
         case 1 -> new CollectionContentsPredicate.Single(var0.getFirst());
         default -> new CollectionContentsPredicate.Multiple((List<P>)var0);
      };
   }

   @SafeVarargs
   static <T, P extends Predicate<T>> CollectionContentsPredicate<T, P> of(P... var0) {
      return of(List.of((P[])var0));
   }

   List<P> unpack();

   record Multiple<T, P extends Predicate<T>>(List<P> tests) implements CollectionContentsPredicate<T, P> {
      public boolean test(Iterable<T> var1) {
         java.util.ArrayList<P> var2 = new ArrayList<>(this.tests);

         for (T var4 : var1) {
            var2.removeIf(var1x -> var1x.test(var4));
            if (var2.isEmpty()) {
               return true;
            }
         }

         return false;
      }

      @Override
      public List<P> unpack() {
         return this.tests;
      }
   }

   record Single<T, P extends Predicate<T>>(P test) implements CollectionContentsPredicate<T, P> {
      public boolean test(Iterable<T> var1) {
         for (T var3 : var1) {
            if (this.test.test((T)var3)) {
               return true;
            }
         }

         return false;
      }

      @Override
      public List<P> unpack() {
         return List.of(this.test);
      }
   }

   class Zero<T, P extends Predicate<T>> implements CollectionContentsPredicate<T, P> {
      @Override
      public List<P> unpack() {
         return List.of();
      }

      public boolean test(Iterable<T> var1) {
         return true;
      }
   }
}
