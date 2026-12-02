package net.minecraft.gametest.framework;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.gametest.framework.GameTestAssertException;

public class GameTestSequence {
   final GameTestInfo parent;
   private final List<GameTestEvent> events = Lists.newArrayList();
   private long lastTick;

   public GameTestSequence thenWaitUntil(long arg0_m660a29b3f7ba917a, Runnable arg1_m660a29b3f7ba917a) {
      this.events.add(GameTestEvent.create(arg0_m660a29b3f7ba917a, arg1_m660a29b3f7ba917a));
      return this;
   }

   public GameTestSequence thenExecute(Runnable arg0_m54d676c121c9d0ee) {
      this.events.add(GameTestEvent.create(() -> this.executeWithoutFail(arg0_m54d676c121c9d0ee)));
      return this;
   }

   public GameTestSequence thenIdle(int arg0_mb77ad6c1b3139a87) {
      return this.thenExecuteAfter(arg0_mb77ad6c1b3139a87, () -> {});
   }

   GameTestSequence(GameTestInfo arg0_m4705a4c1517307dc) {
      this.parent = arg0_m4705a4c1517307dc;
      this.lastTick = arg0_m4705a4c1517307dc.getTick();
   }

   public GameTestSequence thenExecuteAfter(int arg0_mb22bf477e6577489, Runnable arg1_mb22bf477e6577489) {
      this.events.add(GameTestEvent.create(() -> {
         if (this.parent.getTick() < this.lastTick + arg0_mb22bf477e6577489) {
            throw new net.minecraft.gametest.framework.GameTestAssertException("Test timed out before sequence completed");
         }

         this.executeWithoutFail(arg1_mb22bf477e6577489);
      }));
      return this;
   }

   public GameTestSequence thenExecuteFor(int arg0_m6acb1f8efe863a6e, Runnable arg1_m6acb1f8efe863a6e) {
      this.events.add(GameTestEvent.create(() -> {
         if (this.parent.getTick() < this.lastTick + arg0_m6acb1f8efe863a6e) {
            this.executeWithoutFail(arg1_m6acb1f8efe863a6e);
            throw new net.minecraft.gametest.framework.GameTestAssertException("Test timed out before sequence completed");
         }
      }));
      return this;
   }

   private void tick(long arg0_m6944c12086807559) {
      Iterator<GameTestEvent> local3_1_m6944c12086807559 = this.events.iterator();

      while (local3_1_m6944c12086807559.hasNext()) {
         GameTestEvent local4_2_m6944c12086807559 = local3_1_m6944c12086807559.next();
         local4_2_m6944c12086807559.assertion.run();
         local3_1_m6944c12086807559.remove();
         long local5_3_m6944c12086807559 = arg0_m6944c12086807559 - this.lastTick;
         long local7_4_m6944c12086807559 = this.lastTick;
         this.lastTick = arg0_m6944c12086807559;
         if (local4_2_m6944c12086807559.expectedDelay != null && local4_2_m6944c12086807559.expectedDelay != local5_3_m6944c12086807559) {
            this.parent
               .fail(
                  new net.minecraft.gametest.framework.GameTestAssertException(
                     "Succeeded in invalid tick: expected "
                        + (local7_4_m6944c12086807559 + local4_2_m6944c12086807559.expectedDelay)
                        + ", but current tick is "
                        + arg0_m6944c12086807559
                  )
               );
            break;
         }
      }
   }

   public void thenSucceed() {
      this.events.add(GameTestEvent.create(this.parent::succeed));
   }

   public void thenFail(Supplier<Exception> arg0_m195083ce49f92cd5) {
      this.events.add(GameTestEvent.create(() -> this.parent.fail(arg0_m195083ce49f92cd5.get())));
   }

   public GameTestSequence thenWaitUntil(Runnable arg0_m835d132ea0f3c2eb) {
      this.events.add(GameTestEvent.create(arg0_m835d132ea0f3c2eb));
      return this;
   }

   public GameTestSequence.Condition thenTrigger() {
      GameTestSequence.Condition local1_1_m2068bcb94f26b73e = new GameTestSequence.Condition();
      this.events.add(GameTestEvent.create(() -> local1_1_m2068bcb94f26b73e.trigger(this.parent.getTick())));
      return local1_1_m2068bcb94f26b73e;
   }

   public void tickAndContinue(long arg0_m30d81ef384837c13) {
      try {
         this.tick(arg0_m30d81ef384837c13);
      } catch (net.minecraft.gametest.framework.GameTestAssertException var4) {
      }
   }

   private void executeWithoutFail(Runnable arg0_mc01aefed652de320) {
      try {
         arg0_mc01aefed652de320.run();
      } catch (net.minecraft.gametest.framework.GameTestAssertException local2_3_mc01aefed652de320) {
         this.parent.fail(local2_3_mc01aefed652de320);
      }
   }

   public void tickAndFailIfNotComplete(long arg0_m054ce5221d79fa41) {
      try {
         this.tick(arg0_m054ce5221d79fa41);
      } catch (net.minecraft.gametest.framework.GameTestAssertException local3_3_m054ce5221d79fa41) {
         this.parent.fail(local3_3_m054ce5221d79fa41);
      }
   }

   public class Condition {
      private static final long NOT_TRIGGERED = -1L;
      private long triggerTime = -1L;

      void trigger(long arg0_ma0d5f8cf062ad8c4) {
         if (this.triggerTime != -1L) {
            throw new IllegalStateException("Condition already triggered at " + this.triggerTime);
         }

         this.triggerTime = arg0_ma0d5f8cf062ad8c4;
      }

      public void assertTriggeredThisTick() {
         long local1_1_mfca5394ceaec5752 = GameTestSequence.this.parent.getTick();
         if (this.triggerTime != local1_1_mfca5394ceaec5752) {
            if (this.triggerTime == -1L) {
               throw new net.minecraft.gametest.framework.GameTestAssertException("Condition not triggered (t=" + local1_1_mfca5394ceaec5752 + ")");
            } else {
               throw new net.minecraft.gametest.framework.GameTestAssertException("Condition triggered at " + this.triggerTime + ", (t=" + local1_1_mfca5394ceaec5752 + ")");
            }
         }
      }
   }
}
