package net.minecraft.gametest.framework;

import javax.annotation.Nullable;

class GameTestEvent {
   @Nullable
   public final Long expectedDelay;
   public final Runnable assertion;

   private GameTestEvent(@Nullable Long arg0_m541aef422d1b8c07, Runnable arg1_m541aef422d1b8c07) {
      this.expectedDelay = arg0_m541aef422d1b8c07;
      this.assertion = arg1_m541aef422d1b8c07;
   }

   static GameTestEvent create(long arg0_me1b54ce935ec31d7, Runnable arg1_me1b54ce935ec31d7) {
      return new GameTestEvent(arg0_me1b54ce935ec31d7, arg1_me1b54ce935ec31d7);
   }

   static GameTestEvent create(Runnable arg0_m825acdebf050dd63) {
      return new GameTestEvent(null, arg0_m825acdebf050dd63);
   }
}
