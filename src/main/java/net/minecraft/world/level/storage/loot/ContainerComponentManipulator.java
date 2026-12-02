package net.minecraft.world.level.storage.loot;

import java.util.function.UnaryOperator;
import java.util.stream.Stream;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.ItemStack;

public interface ContainerComponentManipulator<T> {
   T setContents(T var1, Stream<ItemStack> var2);

   default void modifyItems(ItemStack var1, UnaryOperator<ItemStack> var2) {
      T var3 = var1.get(this.type());
      if (var3 != null) {
         UnaryOperator<ItemStack> var4 = var1x -> {
            if (var1x.isEmpty()) {
               return var1x;
            }

            ItemStack var2x = var2.apply(var1x);
            var2x.limitSize(var2x.getMaxStackSize());
            return var2x;
         };
         this.setContents(var1, this.getContents((T)var3).map(var4));
      }
   }

   default void setContents(ItemStack var1, Stream<ItemStack> var2) {
      this.setContents(var1, this.empty(), var2);
   }

   default void setContents(ItemStack var1, T var2, Stream<ItemStack> var3) {
      T var4 = var1.getOrDefault(this.type(), (T)var2);
      T var5 = this.setContents((T)var4, var3);
      var1.set(this.type(), (T)var5);
   }

   DataComponentType<T> type();

   Stream<ItemStack> getContents(T var1);

   T empty();
}
