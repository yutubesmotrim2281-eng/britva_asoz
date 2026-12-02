package net.minecraft.resources;

@FunctionalInterface
public interface DependantName<T, V> {
   static <T, V> DependantName<T, V> fixed(V var0) {
      return var1 -> (V)var0;
   }

   V get(ResourceKey<T> var1);
}
