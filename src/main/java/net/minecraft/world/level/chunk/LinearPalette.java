package net.minecraft.world.level.chunk;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.IdMap;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.VarInt;
import org.apache.commons.lang3.Validate;

public class LinearPalette<T> implements Palette<T> {
   private final IdMap<T> registry;
   private final T[] values;
   private final PaletteResize<T> resizeHandler;
   private final int bits;
   private int size;

   @Override
   public void read(FriendlyByteBuf arg0_m41ec218d63773b36) {
      this.size = arg0_m41ec218d63773b36.readVarInt();

      for (int local2_1_m41ec218d63773b36 = 0; local2_1_m41ec218d63773b36 < this.size; local2_1_m41ec218d63773b36++) {
         this.values[local2_1_m41ec218d63773b36] = this.registry.byIdOrThrow(arg0_m41ec218d63773b36.readVarInt());
      }
   }

   @Override
   public int getSerializedSize() {
      int local1_1_m646a9a2e9bbe3025 = VarInt.getByteSize(this.getSize());

      for (int local2_2_m646a9a2e9bbe3025 = 0; local2_2_m646a9a2e9bbe3025 < this.getSize(); local2_2_m646a9a2e9bbe3025++) {
         local1_1_m646a9a2e9bbe3025 += VarInt.getByteSize(this.registry.getId(this.values[local2_2_m646a9a2e9bbe3025]));
      }

      return local1_1_m646a9a2e9bbe3025;
   }

   @Override
   public int idFor(T arg0_m072edcae672bccd7) {
      for (int local2_1_m072edcae672bccd7 = 0; local2_1_m072edcae672bccd7 < this.size; local2_1_m072edcae672bccd7++) {
         if (this.values[local2_1_m072edcae672bccd7] == arg0_m072edcae672bccd7) {
            return local2_1_m072edcae672bccd7;
         }
      }

      int local2_4_m072edcae672bccd7 = this.size;
      if (local2_4_m072edcae672bccd7 < this.values.length) {
         this.values[local2_4_m072edcae672bccd7] = arg0_m072edcae672bccd7;
         this.size++;
         return local2_4_m072edcae672bccd7;
      } else {
         return this.resizeHandler.onResize(this.bits + 1, arg0_m072edcae672bccd7);
      }
   }

   @Override
   public T valueFor(int arg0_m5a37b61ff5138f93) {
      if (arg0_m5a37b61ff5138f93 >= 0 && arg0_m5a37b61ff5138f93 < this.size) {
         return this.values[arg0_m5a37b61ff5138f93];
      } else {
         throw new MissingPaletteEntryException(arg0_m5a37b61ff5138f93);
      }
   }

   @Override
   public boolean maybeHas(Predicate<T> arg0_mec861d7eab5342b7) {
      for (int local2_1_mec861d7eab5342b7 = 0; local2_1_mec861d7eab5342b7 < this.size; local2_1_mec861d7eab5342b7++) {
         if (arg0_mec861d7eab5342b7.test(this.values[local2_1_mec861d7eab5342b7])) {
            return true;
         }
      }

      return false;
   }

   private LinearPalette(
      IdMap<T> arg0_m2c7095efca2bf4d2,
      T[] arg1_m2c7095efca2bf4d2,
      PaletteResize<T> arg2_m2c7095efca2bf4d2,
      int arg3_m2c7095efca2bf4d2,
      int arg4_m2c7095efca2bf4d2
   ) {
      this.registry = arg0_m2c7095efca2bf4d2;
      this.values = arg1_m2c7095efca2bf4d2;
      this.resizeHandler = arg2_m2c7095efca2bf4d2;
      this.bits = arg3_m2c7095efca2bf4d2;
      this.size = arg4_m2c7095efca2bf4d2;
   }

   private LinearPalette(IdMap<T> arg0_m3cf2dfe30a8b63e4, int arg1_m3cf2dfe30a8b63e4, PaletteResize<T> arg2_m3cf2dfe30a8b63e4, List<T> arg3_m3cf2dfe30a8b63e4) {
      this.registry = arg0_m3cf2dfe30a8b63e4;
      this.values = (T[])(new Object[1 << arg1_m3cf2dfe30a8b63e4]);
      this.bits = arg1_m3cf2dfe30a8b63e4;
      this.resizeHandler = arg2_m3cf2dfe30a8b63e4;
      Validate.isTrue(
         arg3_m3cf2dfe30a8b63e4.size() <= this.values.length,
         "Can't initialize LinearPalette of size %d with %d entries",
         this.values.length,
         arg3_m3cf2dfe30a8b63e4.size()
      );

      for (int local5_3_m3cf2dfe30a8b63e4 = 0; local5_3_m3cf2dfe30a8b63e4 < arg3_m3cf2dfe30a8b63e4.size(); local5_3_m3cf2dfe30a8b63e4++) {
         this.values[local5_3_m3cf2dfe30a8b63e4] = arg3_m3cf2dfe30a8b63e4.get(local5_3_m3cf2dfe30a8b63e4);
      }

      this.size = arg3_m3cf2dfe30a8b63e4.size();
   }

   @Override
   public Palette<T> copy(PaletteResize<T> arg0_m3a8030c8352dcad0) {
      return new LinearPalette<>(this.registry, (T[])((Object[])this.values.clone()), arg0_m3a8030c8352dcad0, this.bits, this.size);
   }

   @Override
   public int getSize() {
      return this.size;
   }

   public static <A> Palette<A> create(
      int arg0_m7b3b21c609ce6f98, IdMap<A> arg1_m7b3b21c609ce6f98, PaletteResize<A> arg2_m7b3b21c609ce6f98, List<A> arg3_m7b3b21c609ce6f98
   ) {
      return new LinearPalette<>(arg1_m7b3b21c609ce6f98, arg0_m7b3b21c609ce6f98, arg2_m7b3b21c609ce6f98, arg3_m7b3b21c609ce6f98);
   }

   @Override
   public void write(FriendlyByteBuf arg0_mc157f0b6b804db7e) {
      arg0_mc157f0b6b804db7e.writeVarInt(this.size);

      for (int local2_1_mc157f0b6b804db7e = 0; local2_1_mc157f0b6b804db7e < this.size; local2_1_mc157f0b6b804db7e++) {
         arg0_mc157f0b6b804db7e.writeVarInt(this.registry.getId(this.values[local2_1_mc157f0b6b804db7e]));
      }
   }
}
