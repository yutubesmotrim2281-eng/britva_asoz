package com.mojang.blaze3d.platform;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.lwjgl.system.MemoryUtil;

@OnlyIn(Dist.CLIENT)
public class GlUtil {
   public static void freeMemory(Buffer arg0_m3bb61341e2d84ab8) {
      MemoryUtil.memFree(arg0_m3bb61341e2d84ab8);
   }

   public static ByteBuffer allocateMemory(int arg0_m828b055f7e02a837) {
      return MemoryUtil.memAlloc(arg0_m828b055f7e02a837);
   }

   public static String getOpenGLVersion() {
      return GlStateManager._getString(7938);
   }

   public static String getRenderer() {
      return GlStateManager._getString(7937);
   }

   public static String getVendor() {
      return GlStateManager._getString(7936);
   }

   public static String getCpuInfo() {
      return GLX._getCpuInfo();
   }
}
