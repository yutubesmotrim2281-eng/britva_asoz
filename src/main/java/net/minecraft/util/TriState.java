package net.minecraft.util;

public enum TriState {
   TRUE,
   FALSE,
   DEFAULT;

   public boolean toBoolean(boolean arg0_m76da3f96d925c25e) {
      return switch (this) {
         case TRUE -> true;
         case FALSE -> false;
         default -> arg0_m76da3f96d925c25e;
      };
   }
}
