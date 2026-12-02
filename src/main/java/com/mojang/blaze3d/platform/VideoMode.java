package com.mojang.blaze3d.platform;

import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.annotation.Nullable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.lwjgl.glfw.GLFWVidMode;
import org.lwjgl.glfw.GLFWVidMode.Buffer;

@OnlyIn(Dist.CLIENT)
public final class VideoMode {
   private final int width;
   private final int height;
   private final int redBits;
   private final int greenBits;
   private final int blueBits;
   private final int refreshRate;
   private static final Pattern PATTERN = Pattern.compile("(\\d+)x(\\d+)(?:@(\\d+)(?::(\\d+))?)?");

   public VideoMode(Buffer arg0_mef9a796b4b295ea9) {
      this.width = arg0_mef9a796b4b295ea9.width();
      this.height = arg0_mef9a796b4b295ea9.height();
      this.redBits = arg0_mef9a796b4b295ea9.redBits();
      this.greenBits = arg0_mef9a796b4b295ea9.greenBits();
      this.blueBits = arg0_mef9a796b4b295ea9.blueBits();
      this.refreshRate = arg0_mef9a796b4b295ea9.refreshRate();
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.width, this.height, this.redBits, this.greenBits, this.blueBits, this.refreshRate);
   }

   @Override
   public String toString() {
      return String.format(Locale.ROOT, "%sx%s@%s (%sbit)", this.width, this.height, this.refreshRate, this.redBits + this.greenBits + this.blueBits);
   }

   public int getGreenBits() {
      return this.greenBits;
   }

   public VideoMode(GLFWVidMode arg0_m54a16a4bc2314020) {
      this.width = arg0_m54a16a4bc2314020.width();
      this.height = arg0_m54a16a4bc2314020.height();
      this.redBits = arg0_m54a16a4bc2314020.redBits();
      this.greenBits = arg0_m54a16a4bc2314020.greenBits();
      this.blueBits = arg0_m54a16a4bc2314020.blueBits();
      this.refreshRate = arg0_m54a16a4bc2314020.refreshRate();
   }

   public int getRefreshRate() {
      return this.refreshRate;
   }

   public int getBlueBits() {
      return this.blueBits;
   }

   public int getRedBits() {
      return this.redBits;
   }

   public int getWidth() {
      return this.width;
   }

   @Override
   public boolean equals(Object arg0_me4b62a19c327fc05) {
      if (this == arg0_me4b62a19c327fc05) {
         return true;
      } else if (arg0_me4b62a19c327fc05 != null && this.getClass() == arg0_me4b62a19c327fc05.getClass()) {
         VideoMode local2_2_me4b62a19c327fc05 = (VideoMode)arg0_me4b62a19c327fc05;
         return this.width == local2_2_me4b62a19c327fc05.width
            && this.height == local2_2_me4b62a19c327fc05.height
            && this.redBits == local2_2_me4b62a19c327fc05.redBits
            && this.greenBits == local2_2_me4b62a19c327fc05.greenBits
            && this.blueBits == local2_2_me4b62a19c327fc05.blueBits
            && this.refreshRate == local2_2_me4b62a19c327fc05.refreshRate;
      } else {
         return false;
      }
   }

   public static Optional<VideoMode> read(@Nullable String arg0_mda638c2e2ccc9d5f) {
      if (arg0_mda638c2e2ccc9d5f == null) {
         return Optional.empty();
      }

      try {
         Matcher local1_2_mda638c2e2ccc9d5f = PATTERN.matcher(arg0_mda638c2e2ccc9d5f);
         if (local1_2_mda638c2e2ccc9d5f.matches()) {
            int local2_3_mda638c2e2ccc9d5f = Integer.parseInt(local1_2_mda638c2e2ccc9d5f.group(1));
            int local3_4_mda638c2e2ccc9d5f = Integer.parseInt(local1_2_mda638c2e2ccc9d5f.group(2));
            String local4_5_mda638c2e2ccc9d5f = local1_2_mda638c2e2ccc9d5f.group(3);
            int local5_6_mda638c2e2ccc9d5f;
            if (local4_5_mda638c2e2ccc9d5f == null) {
               local5_6_mda638c2e2ccc9d5f = 60;
            } else {
               local5_6_mda638c2e2ccc9d5f = Integer.parseInt(local4_5_mda638c2e2ccc9d5f);
            }

            String local6_9_mda638c2e2ccc9d5f = local1_2_mda638c2e2ccc9d5f.group(4);
            int local7_10_mda638c2e2ccc9d5f;
            if (local6_9_mda638c2e2ccc9d5f == null) {
               local7_10_mda638c2e2ccc9d5f = 24;
            } else {
               local7_10_mda638c2e2ccc9d5f = Integer.parseInt(local6_9_mda638c2e2ccc9d5f);
            }

            int local8_13_mda638c2e2ccc9d5f = local7_10_mda638c2e2ccc9d5f / 3;
            return Optional.of(
               new VideoMode(
                  local2_3_mda638c2e2ccc9d5f,
                  local3_4_mda638c2e2ccc9d5f,
                  local8_13_mda638c2e2ccc9d5f,
                  local8_13_mda638c2e2ccc9d5f,
                  local8_13_mda638c2e2ccc9d5f,
                  local5_6_mda638c2e2ccc9d5f
               )
            );
         }
      } catch (Exception var9) {
      }

      return Optional.empty();
   }

   public int getHeight() {
      return this.height;
   }

   public String write() {
      return String.format(Locale.ROOT, "%sx%s@%s:%s", this.width, this.height, this.refreshRate, this.redBits + this.greenBits + this.blueBits);
   }

   public VideoMode(
      int arg0_mbae4d73be6461bc2,
      int arg1_mbae4d73be6461bc2,
      int arg2_mbae4d73be6461bc2,
      int arg3_mbae4d73be6461bc2,
      int arg4_mbae4d73be6461bc2,
      int arg5_mbae4d73be6461bc2
   ) {
      this.width = arg0_mbae4d73be6461bc2;
      this.height = arg1_mbae4d73be6461bc2;
      this.redBits = arg2_mbae4d73be6461bc2;
      this.greenBits = arg3_mbae4d73be6461bc2;
      this.blueBits = arg4_mbae4d73be6461bc2;
      this.refreshRate = arg5_mbae4d73be6461bc2;
   }
}
