package net.minecraft.client.searchtree;

import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
@FunctionalInterface
public interface SearchTree<T> {
   static <T> SearchTree<T> empty() {
      return var0 -> List.of();
   }

   List<T> search(String var1);

   static <T> SearchTree<T> plainText(List<T> var0, Function<T, Stream<String>> var1) {
      if (var0.isEmpty()) {
         return empty();
      }

      SuffixArray<T> var2 = new SuffixArray<>();

      for (T var4 : var0) {
         var1.apply(var4).forEach(var2x -> var2.add(var4, var2x.toLowerCase(Locale.ROOT)));
      }

      var2.generate();
      return var2::search;
   }
}
