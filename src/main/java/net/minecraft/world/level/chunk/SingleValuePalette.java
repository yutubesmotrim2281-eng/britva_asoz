package net.minecraft.world.level.chunk;

import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.IdMap;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.VarInt;
import org.apache.commons.lang3.Validate;

public class SingleValuePalette<T> implements Palette<T> {
   private final IdMap<T> registry;
   @Nullable
   private T value;
   private final PaletteResize<T> resizeHandler;

   public static <A> Palette<A> create(
      int arg0_m31cba1dae8fce924, IdMap<A> arg1_m31cba1dae8fce924, PaletteResize<A> arg2_m31cba1dae8fce924, List<A> arg3_m31cba1dae8fce924
   ) {
      return new SingleValuePalette<>(arg1_m31cba1dae8fce924, arg2_m31cba1dae8fce924, arg3_m31cba1dae8fce924);
   }

   @Override
   public void read(FriendlyByteBuf arg0_m5c628a72ac0437e3) {
      this.value = this.registry.byIdOrThrow(arg0_m5c628a72ac0437e3.readVarInt());
   }

   @Override
   public void write(FriendlyByteBuf arg0_m4f980997dc2cf2ac) {
      if (this.value == null) {
         throw new IllegalStateException("Use of an uninitialized palette");
      }

      arg0_m4f980997dc2cf2ac.writeVarInt(this.registry.getId(this.value));
   }

   @Override
   public int idFor(T arg0_mfe1f375107ac7867) {
      if (this.value != null && this.value != arg0_mfe1f375107ac7867) {
         return this.resizeHandler.onResize(1, arg0_mfe1f375107ac7867);
      }

      this.value = arg0_mfe1f375107ac7867;
      return 0;
   }

   @Override
   public T valueFor(int arg0_m29befc6f6df10352) {
      if (this.value != null && arg0_m29befc6f6df10352 == 0) {
         return this.value;
      } else {
         throw new IllegalStateException("Missing Palette entry for id " + arg0_m29befc6f6df10352 + ".");
      }
   }

   @Override
   public int getSize() {
      return 1;
   }

   public SingleValuePalette(IdMap<T> arg0_mafef13ddb7fe1b52, PaletteResize<T> arg1_mafef13ddb7fe1b52, List<T> arg2_mafef13ddb7fe1b52) {
      this.registry = arg0_mafef13ddb7fe1b52;
      this.resizeHandler = arg1_mafef13ddb7fe1b52;
      if (arg2_mafef13ddb7fe1b52.size() > 0) {
         Validate.isTrue(arg2_mafef13ddb7fe1b52.size() <= 1, "Can't initialize SingleValuePalette with %d values.", arg2_mafef13ddb7fe1b52.size());
         this.value = arg2_mafef13ddb7fe1b52.get(0);
      }
   }

   @Override
   public boolean maybeHas(Predicate<T> arg0_m2bdb942c4fc4c76c) {
      if (this.value == null) {
         throw new IllegalStateException("Use of an uninitialized palette");
      } else {
         return arg0_m2bdb942c4fc4c76c.test(this.value);
      }
   }

   @Override
   public Palette<T> copy(PaletteResize<T> arg0_mab25bc6863a1c1c5) {
      if (this.value == null) {
         throw new IllegalStateException("Use of an uninitialized palette");
      } else {
         return this;
      }
   }

   @Override
   public int getSerializedSize() {
      if (this.value == null) {
         throw new IllegalStateException("Use of an uninitialized palette");
      } else {
         return VarInt.getByteSize(this.registry.getId(this.value));
      }
   }
}
