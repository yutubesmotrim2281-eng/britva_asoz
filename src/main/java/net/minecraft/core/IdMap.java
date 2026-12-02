package net.minecraft.core;

import javax.annotation.Nullable;

public interface IdMap<T> extends Iterable<T> {
   int DEFAULT = -1;

   int size();

   int getId(T var1);

   default int getIdOrThrow(T arg0_maade23158d965352) {
      int local2_1_maade23158d965352 = this.getId(arg0_maade23158d965352);
      if (local2_1_maade23158d965352 == -1) {
         throw new IllegalArgumentException("Can't find id for '" + arg0_maade23158d965352 + "' in map " + this);
      } else {
         return local2_1_maade23158d965352;
      }
   }

   default T byIdOrThrow(int arg0_ma1f21769a1403f87) {
      T local2_1_ma1f21769a1403f87 = this.byId(arg0_ma1f21769a1403f87);
      if (local2_1_ma1f21769a1403f87 == null) {
         throw new IllegalArgumentException("No value with id " + arg0_ma1f21769a1403f87);
      } else {
         return local2_1_ma1f21769a1403f87;
      }
   }

   @Nullable
   T byId(int var1);
}
