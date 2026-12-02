package net.minecraft.util.parsing.packrat;

import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import java.util.Objects;
import javax.annotation.Nullable;

public final class Scope {
   private final Object2ObjectMap<Atom<?>, Object> values = new Object2ObjectArrayMap<>();

   @Override
   public boolean equals(Object var1) {
      if (this == var1) {
         return true;
      } else {
         return var1 instanceof Scope var2 ? this.values.equals(var2.values) : false;
      }
   }

   public void putAll(Scope var1) {
      this.values.putAll(var1.values);
   }

   @SafeVarargs
   public final <T> T getAnyOrThrow(Atom<T>... var1) {
      return Objects.requireNonNull(this.getAny(var1));
   }

   public <T> T getOrDefault(Atom<T> var1, T var2) {
      return Objects.requireNonNullElse(this.get(var1), (T)var2);
   }

   public <T> T getOrThrow(Atom<T> var1) {
      return Objects.requireNonNull(this.get(var1));
   }

   @Override
   public String toString() {
      return this.values.toString();
   }

   public <T> void put(Atom<T> var1, @Nullable T var2) {
      this.values.put(var1, var2);
   }

   @Override
   public int hashCode() {
      return this.values.hashCode();
   }

   @Nullable
   @SafeVarargs
   public final <T> T getAny(Atom<T>... var1) {
      for (net.minecraft.util.parsing.packrat.Atom<T> var5 : var1) {
         Object var6 = this.get(var5);
         if (var6 != null) {
            return (T)var6;
         }
      }

      return null;
   }

   @Nullable
   public <T> T get(Atom<T> var1) {
      return (T)this.values.get(var1);
   }
}
