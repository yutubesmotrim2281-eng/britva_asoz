package net.minecraft.client.gui.narration;

import com.google.common.collect.ImmutableList;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public interface NarrationElementOutput {
   default void add(NarratedElementType var1, Component... var2) {
      this.add(var1, NarrationThunk.from(ImmutableList.copyOf(var2)));
   }

   default void add(NarratedElementType var1, Component var2) {
      this.add(var1, NarrationThunk.from(var2.getString()));
   }

   default void add(NarratedElementType var1, String var2) {
      this.add(var1, NarrationThunk.from(var2));
   }

   NarrationElementOutput nest();

   void add(NarratedElementType var1, NarrationThunk<?> var2);
}
