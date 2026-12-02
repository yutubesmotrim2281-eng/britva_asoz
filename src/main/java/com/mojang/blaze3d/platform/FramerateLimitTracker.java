package com.mojang.blaze3d.platform;

import net.minecraft.Util;
import net.minecraft.client.InactivityFpsLimit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class FramerateLimitTracker {
   private static final int OUT_OF_LEVEL_MENU_LIMIT = 60;
   private static final int intValue = 10;
   private static final int AFK_LIMIT = 30;
   private static final int Й = 10;
   private static final long AFK_THRESHOLD_MS = 60000L;
   private static final long LONG_AFK_THRESHOLD_MS = 600000L;
   private final Options options;
   private final Minecraft minecraft;
   private int framerateLimit;
   private long latestInputTime;

   public FramerateLimitTracker(Options arg0_mf6c4693d4518be21, Minecraft arg1_mf6c4693d4518be21) {
      this.options = arg0_mf6c4693d4518be21;
      this.minecraft = arg1_mf6c4693d4518be21;
      this.framerateLimit = arg0_mf6c4693d4518be21.framerateLimit().get();
   }

   public void setFramerateLimit(int arg0_ma3273e737be7a17d) {
      this.framerateLimit = arg0_ma3273e737be7a17d;
   }

   public int getFramerateLimit() {
      InactivityFpsLimit local1_1_mb3900a836cbc19d2 = this.options.inactivityFpsLimit().get();
      if (this.minecraft.getWindow().isIconified()) {
         return 10;
      }

      if (local1_1_mb3900a836cbc19d2 == InactivityFpsLimit.AFK) {
         long local2_3_mb3900a836cbc19d2 = Util.getMillis() - this.latestInputTime;
         if (local2_3_mb3900a836cbc19d2 > 600000L) {
            return 10;
         }

         if (local2_3_mb3900a836cbc19d2 > 60000L) {
            return Math.min(this.framerateLimit, 30);
         }
      }

      return this.minecraft.level == null && (this.minecraft.screen != null || this.minecraft.getOverlay() != null) ? 60 : this.framerateLimit;
   }

   public void onInputReceived() {
      this.latestInputTime = Util.getMillis();
   }
}
