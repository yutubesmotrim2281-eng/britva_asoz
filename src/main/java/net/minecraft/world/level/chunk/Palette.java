package net.minecraft.world.level.chunk;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.IdMap;
import net.minecraft.network.FriendlyByteBuf;

public interface Palette<T> {
   void read(FriendlyByteBuf var1);

   void write(FriendlyByteBuf var1);

   int idFor(T var1);

   boolean maybeHas(Predicate<T> var1);

   int getSize();

   T valueFor(int var1);

   int getSerializedSize();

   Palette<T> copy(PaletteResize<T> var1);

   interface Factory {
      <A> Palette<A> create(int var1, IdMap<A> var2, PaletteResize<A> var3, List<A> var4);
   }
}
