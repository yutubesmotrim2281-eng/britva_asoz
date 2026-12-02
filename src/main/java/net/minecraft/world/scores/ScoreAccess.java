package net.minecraft.world.scores;

import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.numbers.NumberFormat;

public interface ScoreAccess {
   default int add(int arg0_m1c86aa7ea40764c4) {
      int local2_1_m1c86aa7ea40764c4 = this.get() + arg0_m1c86aa7ea40764c4;
      this.set(local2_1_m1c86aa7ea40764c4);
      return local2_1_m1c86aa7ea40764c4;
   }

   int get();

   void display(@Nullable Component var1);

   @Nullable
   Component display();

   void set(int var1);

   default int increment() {
      return this.add(1);
   }

   void numberFormatOverride(@Nullable NumberFormat var1);

   boolean locked();

   default void reset() {
      this.set(0);
   }

   void unlock();

   void lock();
}
