package net.minecraft.commands.execution;

import net.minecraft.commands.CommandResultCallback;

public record Frame(int depth, CommandResultCallback returnValueConsumer, Frame.FrameControl frameControl) {
   public void returnFailure() {
      this.returnValueConsumer.onFailure();
   }

   public void discard() {
      this.frameControl.discard();
   }

   public void returnSuccess(int arg0_meb9411d323efa99f) {
      this.returnValueConsumer.onSuccess(arg0_meb9411d323efa99f);
   }

   @FunctionalInterface
   public interface FrameControl {
      void discard();
   }
}
