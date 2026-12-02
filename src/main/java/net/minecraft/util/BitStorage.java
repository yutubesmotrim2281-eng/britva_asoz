package net.minecraft.util;

import java.util.function.IntConsumer;

public interface BitStorage {
   void unpack(int[] var1);

   long[] getRaw();

   BitStorage copy();

   void getAll(IntConsumer var1);

   int getSize();

   int getAndSet(int var1, int var2);

   void set(int var1, int var2);

   int getBits();

   int get(int var1);
}
