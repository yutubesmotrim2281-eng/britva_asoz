package com.mojang.blaze3d.platform;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import javax.annotation.Nullable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.lwjgl.PointerBuffer;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWMonitorCallback;
import org.slf4j.Logger;
import com.mojang.blaze3d.platform.Monitor;
import com.mojang.blaze3d.platform.MonitorCreator;

@OnlyIn(Dist.CLIENT)
public class ScreenManager {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final Long2ObjectMap<com.mojang.blaze3d.platform.Monitor> monitors = new Long2ObjectOpenHashMap<>();
   private final com.mojang.blaze3d.platform.MonitorCreator monitorCreator;

   public ScreenManager(com.mojang.blaze3d.platform.MonitorCreator arg0_m0e9308866026fc39) {
      this.monitorCreator = arg0_m0e9308866026fc39;
      GLFW.glfwSetMonitorCallback(this::onMonitorChange);
      PointerBuffer local2_1_m0e9308866026fc39 = GLFW.glfwGetMonitors();
      if (local2_1_m0e9308866026fc39 != null) {
         for (int local3_2_m0e9308866026fc39 = 0; local3_2_m0e9308866026fc39 < local2_1_m0e9308866026fc39.limit(); local3_2_m0e9308866026fc39++) {
            long local4_3_m0e9308866026fc39 = local2_1_m0e9308866026fc39.get(local3_2_m0e9308866026fc39);
            this.monitors.put(local4_3_m0e9308866026fc39, arg0_m0e9308866026fc39.createMonitor(local4_3_m0e9308866026fc39));
         }
      }
   }

   private void onMonitorChange(long arg0_mfc3e2d7cff446f6b, int arg1_mfc3e2d7cff446f6b) {
      RenderSystem.assertOnRenderThread();
      if (arg1_mfc3e2d7cff446f6b == 262145) {
         this.monitors.put(arg0_mfc3e2d7cff446f6b, this.monitorCreator.createMonitor(arg0_mfc3e2d7cff446f6b));
         LOGGER.debug("Monitor {} connected. Current monitors: {}", arg0_mfc3e2d7cff446f6b, this.monitors);
      } else if (arg1_mfc3e2d7cff446f6b == 262146) {
         this.monitors.remove(arg0_mfc3e2d7cff446f6b);
         LOGGER.debug("Monitor {} disconnected. Current monitors: {}", arg0_mfc3e2d7cff446f6b, this.monitors);
      }
   }

   public static int clamp(int arg0_mf8f58373f3c77472, int arg1_mf8f58373f3c77472, int arg2_mf8f58373f3c77472) {
      if (arg0_mf8f58373f3c77472 < arg1_mf8f58373f3c77472) {
         return arg1_mf8f58373f3c77472;
      } else {
         return arg0_mf8f58373f3c77472 > arg2_mf8f58373f3c77472 ? arg2_mf8f58373f3c77472 : arg0_mf8f58373f3c77472;
      }
   }

   public void shutdown() {
      RenderSystem.assertOnRenderThread();
      GLFWMonitorCallback local1_1_m89cc88b609bbcba0 = GLFW.glfwSetMonitorCallback(null);
      if (local1_1_m89cc88b609bbcba0 != null) {
         local1_1_m89cc88b609bbcba0.free();
      }
   }

   @Nullable
   public com.mojang.blaze3d.platform.Monitor getMonitor(long arg0_m2205e11252e4803e) {
      return this.monitors.get(arg0_m2205e11252e4803e);
   }

   @Nullable
   public com.mojang.blaze3d.platform.Monitor findBestMonitor(Window arg0_m6f319fb44b60cad8) {
      long local2_1_m6f319fb44b60cad8 = GLFW.glfwGetWindowMonitor(arg0_m6f319fb44b60cad8.getWindow());
      if (local2_1_m6f319fb44b60cad8 != 0L) {
         return this.getMonitor(local2_1_m6f319fb44b60cad8);
      }

      int local4_3_m6f319fb44b60cad8 = arg0_m6f319fb44b60cad8.getX();
      int local5_4_m6f319fb44b60cad8 = local4_3_m6f319fb44b60cad8 + arg0_m6f319fb44b60cad8.getScreenWidth();
      int local6_5_m6f319fb44b60cad8 = arg0_m6f319fb44b60cad8.getY();
      int local7_6_m6f319fb44b60cad8 = local6_5_m6f319fb44b60cad8 + arg0_m6f319fb44b60cad8.getScreenHeight();
      int local8_7_m6f319fb44b60cad8 = -1;
      com.mojang.blaze3d.platform.Monitor local9_8_m6f319fb44b60cad8 = null;
      long local10_9_m6f319fb44b60cad8 = GLFW.glfwGetPrimaryMonitor();
      LOGGER.debug("Selecting monitor - primary: {}, current monitors: {}", local10_9_m6f319fb44b60cad8, this.monitors);

      for (com.mojang.blaze3d.platform.Monitor local13_11_m6f319fb44b60cad8 : this.monitors.values()) {
         int local14_12_m6f319fb44b60cad8 = local13_11_m6f319fb44b60cad8.getX();
         int local15_13_m6f319fb44b60cad8 = local14_12_m6f319fb44b60cad8 + local13_11_m6f319fb44b60cad8.getCurrentMode().getWidth();
         int local16_14_m6f319fb44b60cad8 = local13_11_m6f319fb44b60cad8.getY();
         int local17_15_m6f319fb44b60cad8 = local16_14_m6f319fb44b60cad8 + local13_11_m6f319fb44b60cad8.getCurrentMode().getHeight();
         int local18_16_m6f319fb44b60cad8 = clamp(local4_3_m6f319fb44b60cad8, local14_12_m6f319fb44b60cad8, local15_13_m6f319fb44b60cad8);
         int local19_17_m6f319fb44b60cad8 = clamp(local5_4_m6f319fb44b60cad8, local14_12_m6f319fb44b60cad8, local15_13_m6f319fb44b60cad8);
         int local20_18_m6f319fb44b60cad8 = clamp(local6_5_m6f319fb44b60cad8, local16_14_m6f319fb44b60cad8, local17_15_m6f319fb44b60cad8);
         int local21_19_m6f319fb44b60cad8 = clamp(local7_6_m6f319fb44b60cad8, local16_14_m6f319fb44b60cad8, local17_15_m6f319fb44b60cad8);
         int local22_20_m6f319fb44b60cad8 = Math.max(0, local19_17_m6f319fb44b60cad8 - local18_16_m6f319fb44b60cad8);
         int local23_21_m6f319fb44b60cad8 = Math.max(0, local21_19_m6f319fb44b60cad8 - local20_18_m6f319fb44b60cad8);
         int local24_22_m6f319fb44b60cad8 = local22_20_m6f319fb44b60cad8 * local23_21_m6f319fb44b60cad8;
         if (local24_22_m6f319fb44b60cad8 > local8_7_m6f319fb44b60cad8) {
            local9_8_m6f319fb44b60cad8 = local13_11_m6f319fb44b60cad8;
            local8_7_m6f319fb44b60cad8 = local24_22_m6f319fb44b60cad8;
         } else if (local24_22_m6f319fb44b60cad8 == local8_7_m6f319fb44b60cad8 && local10_9_m6f319fb44b60cad8 == local13_11_m6f319fb44b60cad8.getMonitor()) {
            LOGGER.debug("Primary monitor {} is preferred to monitor {}", local13_11_m6f319fb44b60cad8, local9_8_m6f319fb44b60cad8);
            local9_8_m6f319fb44b60cad8 = local13_11_m6f319fb44b60cad8;
         }
      }

      LOGGER.debug("Selected monitor: {}", local9_8_m6f319fb44b60cad8);
      return local9_8_m6f319fb44b60cad8;
   }
}
