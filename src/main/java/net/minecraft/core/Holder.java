package net.minecraft.core;

import com.mojang.datafixers.util.Either;
import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;

public interface Holder<T> {
   default String getRegisteredName() {
      return this.unwrapKey().map(var0 -> var0.location().toString()).orElse("[unregistered]");
   }

   boolean isBound();

   static <T> Holder<T> direct(T var0) {
      return new Holder.Direct<>((T)var0);
   }

   T value();

   @Deprecated
   boolean is(Holder<T> var1);

   boolean is(TagKey<T> var1);

   Stream<TagKey<T>> tags();

   boolean canSerializeIn(HolderOwner<T> var1);

   Optional<ResourceKey<T>> unwrapKey();

   boolean is(ResourceKey<T> var1);

   boolean is(ResourceLocation var1);

   Holder.Kind kind();

   boolean is(Predicate<ResourceKey<T>> var1);

   Either<ResourceKey<T>, T> unwrap();

   record Direct<T>(T value) implements Holder<T> {
      @Override
      public String toString() {
         return "Direct{" + this.value + "}";
      }

      @Override
      public boolean is(TagKey<T> var1) {
         return false;
      }

      @Override
      public Either<ResourceKey<T>, T> unwrap() {
         return Either.right(this.value);
      }

      @Override
      public boolean canSerializeIn(HolderOwner<T> var1) {
         return true;
      }

      @Override
      public boolean isBound() {
         return true;
      }

      @Override
      public boolean is(ResourceKey<T> var1) {
         return false;
      }

      @Override
      public boolean is(ResourceLocation var1) {
         return false;
      }

      @Override
      public boolean is(Predicate<ResourceKey<T>> var1) {
         return false;
      }

      @Override
      public boolean is(Holder<T> var1) {
         return this.value.equals(var1.value());
      }

      @Override
      public Holder.Kind kind() {
         return Holder.Kind.DIRECT;
      }

      @Override
      public Stream<TagKey<T>> tags() {
         return Stream.of();
      }

      @Override
      public Optional<ResourceKey<T>> unwrapKey() {
         return Optional.empty();
      }
   }

   enum Kind {
      REFERENCE,
      DIRECT;
   }

   class Reference<T> implements Holder<T> {
      private final HolderOwner<T> owner;
      @Nullable
      private Set<TagKey<T>> tags;
      private final Holder.Reference.Type type;
      @Nullable
      private ResourceKey<T> key;
      @Nullable
      private T value;

      @Override
      public Either<ResourceKey<T>, T> unwrap() {
         return Either.left(this.key());
      }

      void bindKey(ResourceKey<T> var1) {
         if (this.key != null && var1 != this.key) {
            throw new IllegalStateException("Can't change holder key: existing=" + this.key + ", new=" + var1);
         }

         this.key = var1;
      }

      @Override
      public boolean is(TagKey<T> var1) {
         return this.boundTags().contains(var1);
      }

      protected void bindValue(T var1) {
         if (this.type == Holder.Reference.Type.INTRUSIVE && this.value != var1) {
            throw new IllegalStateException("Can't change holder " + this.key + " value: existing=" + this.value + ", new=" + var1);
         }

         this.value = (T)var1;
      }

      protected Reference(Holder.Reference.Type var1, HolderOwner<T> var2, @Nullable ResourceKey<T> var3, @Nullable T var4) {
         this.owner = var2;
         this.type = var1;
         this.key = var3;
         this.value = (T)var4;
      }

      @Override
      public boolean is(ResourceLocation var1) {
         return this.key().location().equals(var1);
      }

      @Override
      public boolean is(Predicate<ResourceKey<T>> var1) {
         return var1.test(this.key());
      }

      @Override
      public boolean is(ResourceKey<T> var1) {
         return this.key() == var1;
      }

      void bindTags(Collection<TagKey<T>> var1) {
         this.tags = Set.copyOf(var1);
      }

      @Override
      public Holder.Kind kind() {
         return Holder.Kind.REFERENCE;
      }

      public ResourceKey<T> key() {
         if (this.key == null) {
            throw new IllegalStateException("Trying to access unbound value '" + this.value + "' from registry " + this.owner);
         } else {
            return this.key;
         }
      }

      @Override
      public String toString() {
         return "Reference{" + this.key + "=" + this.value + "}";
      }

      private Set<TagKey<T>> boundTags() {
         if (this.tags == null) {
            throw new IllegalStateException("Tags not bound");
         } else {
            return this.tags;
         }
      }

      @Override
      public boolean isBound() {
         return this.key != null && this.value != null;
      }

      @Override
      public Optional<ResourceKey<T>> unwrapKey() {
         return Optional.of(this.key());
      }

      public static <T> Holder.Reference<T> createStandAlone(HolderOwner<T> var0, ResourceKey<T> var1) {
         return new Holder.Reference<>(Holder.Reference.Type.STAND_ALONE, var0, var1, null);
      }

      @Deprecated
      public static <T> Holder.Reference<T> createIntrusive(HolderOwner<T> var0, @Nullable T var1) {
         return new Holder.Reference<>(Holder.Reference.Type.INTRUSIVE, var0, null, (T)var1);
      }

      @Override
      public boolean canSerializeIn(HolderOwner<T> var1) {
         return this.owner.canSerializeIn(var1);
      }

      @Override
      public Stream<TagKey<T>> tags() {
         return this.boundTags().stream();
      }

      @Override
      public T value() {
         if (this.value == null) {
            throw new IllegalStateException("Trying to access unbound value '" + this.key + "' from registry " + this.owner);
         } else {
            return this.value;
         }
      }

      @Override
      public boolean is(Holder<T> var1) {
         return var1.is(this.key());
      }

      protected enum Type {
         STAND_ALONE,
         INTRUSIVE;
      }
   }
}
