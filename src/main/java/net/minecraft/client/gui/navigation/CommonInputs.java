package net.minecraft.client.gui.navigation;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CommonInputs {
   public static boolean selected(int arg0_m1d86b78c2570298c) {
      return arg0_m1d86b78c2570298c == 257 || arg0_m1d86b78c2570298c == 32 || arg0_m1d86b78c2570298c == 335;
   }
}
