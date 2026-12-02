package net.minecraft.advancements.critereon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Predicate;

public interface CollectionCountsPredicate<T, P extends Predicate<T>> extends Predicate<Iterable<T>> {
   List<CollectionCountsPredicate.Entry<T, P>> unpack();

   static <T, P extends Predicate<T>> Codec<CollectionCountsPredicate<T, P>> codec(Codec<P> var0) {
      return CollectionCountsPredicate.Entry.<T, P>codec(var0).listOf().xmap(CollectionCountsPredicate::of, CollectionCountsPredicate::unpack);
   }

   @SafeVarargs
   static <T, P extends Predicate<T>> CollectionCountsPredicate<T, P> of(CollectionCountsPredicate.Entry<T, P>... var0) {
      return of(List.of(var0));
   }

   static <T, P extends Predicate<T>> CollectionCountsPredicate<T, P> of(List<CollectionCountsPredicate.Entry<T, P>> var0) {
      return switch (var0.size()) {
         case 0 -> new CollectionCountsPredicate.Zero();
         case 1 -> new CollectionCountsPredicate.Single(var0.getFirst());
         default -> new CollectionCountsPredicate.Multiple((List<CollectionCountsPredicate.Entry<T, P>>)var0);
      };
   }

   record Entry<T, P extends Predicate<T>>(P test, MinMaxBounds.Ints count) {
      public boolean test(Iterable<T> arg0_m814f558d608ab83c) {
         int local2_1_m814f558d608ab83c = 0;

         for (T local4_3_m814f558d608ab83c : arg0_m814f558d608ab83c) {
            if (this.test.test(local4_3_m814f558d608ab83c)) {
               local2_1_m814f558d608ab83c++;
            }
         }

         return this.count.matches(local2_1_m814f558d608ab83c);
      }

      public static <T, P extends Predicate<T>> Codec<CollectionCountsPredicate.Entry<T, P>> codec(Codec<P> arg0_m34fed3f0b133afa8) {
         return RecordCodecBuilder.create(
            arg1_m20fe2cea8d491baf -> arg1_m20fe2cea8d491baf.group(
                  arg0_m34fed3f0b133afa8.fieldOf("test").forGetter(CollectionCountsPredicate.Entry::test),
                  MinMaxBounds.Ints.CODEC.fieldOf("count").forGetter(CollectionCountsPredicate.Entry::count)
               )
               .apply(arg1_m20fe2cea8d491baf, CollectionCountsPredicate.Entry::new)
         );
      }
   }

   record Multiple<T, P extends Predicate<T>>(List<CollectionCountsPredicate.Entry<T, P>> entries) implements CollectionCountsPredicate<T, P> {
      public boolean test(Iterable<T> var1) {
         for (net.minecraft.advancements.critereon.CollectionCountsPredicate.Entry<T,P> var3 : this.entries) {
            if (!var3.test(var1)) {
               return false;
            }
         }

         return true;
      }

      @Override
      public List<CollectionCountsPredicate.Entry<T, P>> unpack() {
         return this.entries;
      }
   }

   record Single<T, P extends Predicate<T>>(CollectionCountsPredicate.Entry<T, P> entry) implements CollectionCountsPredicate<T, P> {
      public boolean test(Iterable<T> var1) {
         return this.entry.test(var1);
      }

      @Override
      public List<CollectionCountsPredicate.Entry<T, P>> unpack() {
         return List.of(this.entry);
      }
   }

   class Zero<T, P extends Predicate<T>> implements CollectionCountsPredicate<T, P> {
      public boolean test(Iterable<T> var1) {
         return true;
      }

      @Override
      public List<CollectionCountsPredicate.Entry<T, P>> unpack() {
         return List.of();
      }
   }
}
