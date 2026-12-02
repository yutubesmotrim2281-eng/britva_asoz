package net.minecraft.client.searchtree;

import com.google.common.collect.ImmutableList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.function.ToIntFunction;
import java.util.stream.Stream;
import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class IdSearchTree<T> implements SearchTree<T> {
   protected final Comparator<T> additionOrder;
   protected final ResourceLocationSearchTree<T> resourceLocationSearchTree;

   public IdSearchTree(Function<T, Stream<ResourceLocation>> arg0_mc3a7eb4d38c161f3, List<T> arg1_mc3a7eb4d38c161f3) {
      ToIntFunction<T> local3_1_mc3a7eb4d38c161f3 = Util.createIndexLookup(arg1_mc3a7eb4d38c161f3);
      this.additionOrder = Comparator.comparingInt(local3_1_mc3a7eb4d38c161f3);
      this.resourceLocationSearchTree = ResourceLocationSearchTree.create(arg1_mc3a7eb4d38c161f3, arg0_mc3a7eb4d38c161f3);
   }

   protected List<T> searchResourceLocation(String arg0_m32fb611ff1fe472f, String arg1_m32fb611ff1fe472f) {
      List<T> local3_1_m32fb611ff1fe472f = this.resourceLocationSearchTree.searchNamespace(arg0_m32fb611ff1fe472f);
      List<T> local4_2_m32fb611ff1fe472f = this.resourceLocationSearchTree.searchPath(arg1_m32fb611ff1fe472f);
      return ImmutableList.copyOf(new IntersectionIterator<>(local3_1_m32fb611ff1fe472f.iterator(), local4_2_m32fb611ff1fe472f.iterator(), this.additionOrder));
   }

   protected List<T> searchPlainText(String arg0_mc142429fa4e52c56) {
      return this.resourceLocationSearchTree.searchPath(arg0_mc142429fa4e52c56);
   }

   @Override
   public List<T> search(String arg0_mecebb94c70f15d12) {
      int local2_1_mecebb94c70f15d12 = arg0_mecebb94c70f15d12.indexOf(58);
      return local2_1_mecebb94c70f15d12 == -1
         ? this.searchPlainText(arg0_mecebb94c70f15d12)
         : this.searchResourceLocation(
            arg0_mecebb94c70f15d12.substring(0, local2_1_mecebb94c70f15d12).trim(), arg0_mecebb94c70f15d12.substring(local2_1_mecebb94c70f15d12 + 1).trim()
         );
   }
}
