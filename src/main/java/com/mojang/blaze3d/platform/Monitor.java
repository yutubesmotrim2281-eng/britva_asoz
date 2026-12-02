package com.mojang.blaze3d.platform;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.VideoMode;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWVidMode;
import org.lwjgl.glfw.GLFWVidMode.Buffer;

@OnlyIn(Dist.CLIENT)
public final class Monitor {
   private final long monitor;
   private final List<VideoMode> videoModes;
   private VideoMode currentMode;
   private int x;
   private int y;

   public VideoMode getMode(int arg0_m9e6edf1e71e0d483) {
      return this.videoModes.get(arg0_m9e6edf1e71e0d483);
   }

   public Monitor(long arg0_m2fdbb5ca9ceb38d5) {
      this.monitor = arg0_m2fdbb5ca9ceb38d5;
      this.videoModes = Lists.newArrayList();
      this.refreshVideoModes();
   }

   public VideoMode getPreferredVidMode(Optional<VideoMode> arg0_m42d16cd173b6246f) {
      if (arg0_m42d16cd173b6246f.isPresent()) {
         VideoMode local2_1_m42d16cd173b6246f = arg0_m42d16cd173b6246f.get();

         for (VideoMode local4_3_m42d16cd173b6246f : this.videoModes) {
            if (local4_3_m42d16cd173b6246f.equals(local2_1_m42d16cd173b6246f)) {
               return local4_3_m42d16cd173b6246f;
            }
         }
      }

      return this.getCurrentMode();
   }

   public int getX() {
      return this.x;
   }

   public VideoMode getCurrentMode() {
      return this.currentMode;
   }

   @Override
   public String toString() {
      return String.format(Locale.ROOT, "Monitor[%s %sx%s %s]", this.monitor, this.x, this.y, this.currentMode);
   }

   public long getMonitor() {
      return this.monitor;
   }

   public int getModeCount() {
      return this.videoModes.size();
   }

   public int getVideoModeIndex(VideoMode arg0_m82ecc118b5929c0b) {
      return this.videoModes.indexOf(arg0_m82ecc118b5929c0b);
   }

   public int getY() {
      return this.y;
   }

   public void refreshVideoModes() {
      this.videoModes.clear();
      Buffer local1_1_ma4b54bebe5ff3a20 = GLFW.glfwGetVideoModes(this.monitor);

      for (int local2_2_ma4b54bebe5ff3a20 = local1_1_ma4b54bebe5ff3a20.limit() - 1; local2_2_ma4b54bebe5ff3a20 >= 0; local2_2_ma4b54bebe5ff3a20--) {
         local1_1_ma4b54bebe5ff3a20.position(local2_2_ma4b54bebe5ff3a20);
         VideoMode local3_3_ma4b54bebe5ff3a20 = new VideoMode(local1_1_ma4b54bebe5ff3a20);
         if (local3_3_ma4b54bebe5ff3a20.getRedBits() >= 8 && local3_3_ma4b54bebe5ff3a20.getGreenBits() >= 8 && local3_3_ma4b54bebe5ff3a20.getBlueBits() >= 8) {
            this.videoModes.add(local3_3_ma4b54bebe5ff3a20);
         }
      }

      int[] local2_6_ma4b54bebe5ff3a20 = new int[1];
      int[] local3_7_ma4b54bebe5ff3a20 = new int[1];
      GLFW.glfwGetMonitorPos(this.monitor, local2_6_ma4b54bebe5ff3a20, local3_7_ma4b54bebe5ff3a20);
      this.x = local2_6_ma4b54bebe5ff3a20[0];
      this.y = local3_7_ma4b54bebe5ff3a20[0];
      GLFWVidMode local4_8_ma4b54bebe5ff3a20 = GLFW.glfwGetVideoMode(this.monitor);
      this.currentMode = new VideoMode(local4_8_ma4b54bebe5ff3a20);
   }
}
