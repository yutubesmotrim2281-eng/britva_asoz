package net.minecraft.gametest.framework;

import java.util.function.Consumer;
import net.minecraft.world.level.block.Rotation;

public record TestFunction(
   String batchName,
   String testName,
   String structureName,
   Rotation rotation,
   int maxTicks,
   long setupTicks,
   boolean required,
   boolean manualOnly,
   int maxAttempts,
   int requiredSuccesses,
   boolean skyAccess,
   Consumer<GameTestHelper> function
) {
   public TestFunction(
      String arg0_m1ebf0a1779b0845c,
      String arg1_m1ebf0a1779b0845c,
      String arg2_m1ebf0a1779b0845c,
      int arg3_m1ebf0a1779b0845c,
      long arg4_m1ebf0a1779b0845c,
      boolean arg5_m1ebf0a1779b0845c,
      Consumer<GameTestHelper> arg6_m1ebf0a1779b0845c
   ) {
      this(
         arg0_m1ebf0a1779b0845c,
         arg1_m1ebf0a1779b0845c,
         arg2_m1ebf0a1779b0845c,
         Rotation.NONE,
         arg3_m1ebf0a1779b0845c,
         arg4_m1ebf0a1779b0845c,
         arg5_m1ebf0a1779b0845c,
         false,
         1,
         1,
         false,
         arg6_m1ebf0a1779b0845c
      );
   }

   public void run(GameTestHelper arg0_m3b6bf8ae704545ff) {
      this.function.accept(arg0_m3b6bf8ae704545ff);
   }

   @Override
   public String toString() {
      return this.testName;
   }

   public boolean isFlaky() {
      return this.maxAttempts > 1;
   }

   public TestFunction(
      String arg0_me21245e9677e0bcf,
      String arg1_me21245e9677e0bcf,
      String arg2_me21245e9677e0bcf,
      Rotation arg3_me21245e9677e0bcf,
      int arg4_me21245e9677e0bcf,
      long arg5_me21245e9677e0bcf,
      boolean arg6_me21245e9677e0bcf,
      Consumer<GameTestHelper> arg7_me21245e9677e0bcf
   ) {
      this(
         arg0_me21245e9677e0bcf,
         arg1_me21245e9677e0bcf,
         arg2_me21245e9677e0bcf,
         arg3_me21245e9677e0bcf,
         arg4_me21245e9677e0bcf,
         arg5_me21245e9677e0bcf,
         arg6_me21245e9677e0bcf,
         false,
         1,
         1,
         false,
         arg7_me21245e9677e0bcf
      );
   }
}
