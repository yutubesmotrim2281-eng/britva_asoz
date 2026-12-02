package com.mojang.blaze3d.platform;

import java.util.OptionalInt;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class DisplayData {
   public final int width;
   public final int height;
   public final OptionalInt fullscreenWidth;
   public final OptionalInt fullscreenHeight;
   public final boolean isFullscreen;

   public DisplayData(
      int arg0_m3419416410cc8fb5,
      int arg1_m3419416410cc8fb5,
      OptionalInt arg2_m3419416410cc8fb5,
      OptionalInt arg3_m3419416410cc8fb5,
      boolean arg4_m3419416410cc8fb5
   ) {
      this.width = arg0_m3419416410cc8fb5;
      this.height = arg1_m3419416410cc8fb5;
      this.fullscreenWidth = arg2_m3419416410cc8fb5;
      this.fullscreenHeight = arg3_m3419416410cc8fb5;
      this.isFullscreen = arg4_m3419416410cc8fb5;
   }
}
