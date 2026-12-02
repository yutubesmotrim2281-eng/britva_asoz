package net.minecraft.client.main;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SilentInitException extends RuntimeException {
   public SilentInitException(String var1) {
      super(var1);
   }

   public SilentInitException(String var1, Throwable var2) {
      super(var1, var2);
   }
}
