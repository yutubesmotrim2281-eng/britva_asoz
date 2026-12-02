package net.minecraft.client.gui.screens;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class LoadingDotsText {
   private static final String[] FRAMES = new String[]{"O o o", "o O o", "o o O", "o O o"};
   private static final long INTERVAL_MS = 300L;

   public static String get(long arg0_m35b4e0c82160dd53) {
      int local2_1_m35b4e0c82160dd53 = (int)(arg0_m35b4e0c82160dd53 / 300L % FRAMES.length);
      return FRAMES[local2_1_m35b4e0c82160dd53];
   }
}
