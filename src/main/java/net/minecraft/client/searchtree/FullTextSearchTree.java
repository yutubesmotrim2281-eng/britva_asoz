package net.minecraft.client.searchtree;

import com.google.common.collect.ImmutableList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class FullTextSearchTree<T> extends IdSearchTree<T> {
   private final SearchTree<T> plainTextSearchTree;

   @Override
   protected List<T> searchResourceLocation(String var1, String var2) {
      java.util.List<T> var3 = this.resourceLocationSearchTree.searchNamespace(var1);
      java.util.List<T> var4 = this.resourceLocationSearchTree.searchPath(var2);
      java.util.List<T> var5 = this.plainTextSearchTree.search(var2);
      MergingUniqueIterator var6 = new MergingUniqueIterator<>(var4.iterator(), var5.iterator(), this.additionOrder);
      return ImmutableList.copyOf(new IntersectionIterator<>(var3.iterator(), var6, this.additionOrder));
   }

   public FullTextSearchTree(Function<T, Stream<String>> var1, Function<T, Stream<ResourceLocation>> var2, List<T> var3) {
      super(var2, var3);
      this.plainTextSearchTree = SearchTree.plainText(var3, var1);
   }

   @Override
   protected List<T> searchPlainText(String var1) {
      return this.plainTextSearchTree.search(var1);
   }
}
