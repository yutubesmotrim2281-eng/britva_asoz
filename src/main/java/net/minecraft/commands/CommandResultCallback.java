package net.minecraft.commands;

@FunctionalInterface
public interface CommandResultCallback {
   CommandResultCallback EMPTY = new CommandResultCallback() {
      @Override
      public String toString() {
         return "<empty>";
      }

      @Override
      public void onResult(boolean arg0_m8ffa5f0bdf8211ad, int arg1_m8ffa5f0bdf8211ad) {
      }
   };

   default void onSuccess(int arg0_m63ff83b0aa551412) {
      this.onResult(true, arg0_m63ff83b0aa551412);
   }

   default void onFailure() {
      this.onResult(false, 0);
   }

   static CommandResultCallback chain(CommandResultCallback arg0_m66a92dba2a4c94b1, CommandResultCallback arg1_m66a92dba2a4c94b1) {
      if (arg0_m66a92dba2a4c94b1 == EMPTY) {
         return arg1_m66a92dba2a4c94b1;
      } else {
         return arg1_m66a92dba2a4c94b1 == EMPTY ? arg0_m66a92dba2a4c94b1 : (arg2_mf3dac00552daf806, arg3_mf3dac00552daf806) -> {
            arg0_m66a92dba2a4c94b1.onResult(arg2_mf3dac00552daf806, arg3_mf3dac00552daf806);
            arg1_m66a92dba2a4c94b1.onResult(arg2_mf3dac00552daf806, arg3_mf3dac00552daf806);
         };
      }
   }

   void onResult(boolean var1, int var2);
}
