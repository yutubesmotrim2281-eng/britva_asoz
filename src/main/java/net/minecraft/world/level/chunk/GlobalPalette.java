package net.minecraft.world.level.chunk;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.IdMap;
import net.minecraft.network.FriendlyByteBuf;

public class GlobalPalette<T> implements Palette<T> {
   private final IdMap<T> registry;

   public static <A> Palette<A> create(
      int arg0_m4047182ea79e4bc2, IdMap<A> arg1_m4047182ea79e4bc2, PaletteResize<A> arg2_m4047182ea79e4bc2, List<A> arg3_m4047182ea79e4bc2
   ) {
      return new GlobalPalette<>(arg1_m4047182ea79e4bc2);
   }

   @Override
   public int getSerializedSize() {
      return 0;
   }

   @Override
   public void read(FriendlyByteBuf arg0_m4717ecdeedbb2da8) {
   }

   @Override
   public boolean maybeHas(Predicate<T> arg0_m303564ff55a1f0c3) {
      return true;
   }

   @Override
   public Palette<T> copy(PaletteResize<T> arg0_m62d9676383c00bb3) {
      return this;
   }

   @Override
   public void write(FriendlyByteBuf arg0_mfd3bc1b7b429d20e) {
   }

   @Override
   public int idFor(T arg0_m0e385a36ef2c5f93) {
      int local2_1_m0e385a36ef2c5f93 = this.registry.getId(arg0_m0e385a36ef2c5f93);
      return local2_1_m0e385a36ef2c5f93 == -1 ? 0 : local2_1_m0e385a36ef2c5f93;
   }

   @Override
   public T valueFor(int arg0_m1b3f968471adfba3) {
      T local2_1_m1b3f968471adfba3 = this.registry.byId(arg0_m1b3f968471adfba3);
      if (local2_1_m1b3f968471adfba3 == null) {
         throw new MissingPaletteEntryException(arg0_m1b3f968471adfba3);
      } else {
         return local2_1_m1b3f968471adfba3;
      }
   }

   public GlobalPalette(IdMap<T> arg0_mf934d40e1088db6f) {
      this.registry = arg0_mf934d40e1088db6f;
   }

   @Override
   public int getSize() {
      return this.registry.size();
   }
}
