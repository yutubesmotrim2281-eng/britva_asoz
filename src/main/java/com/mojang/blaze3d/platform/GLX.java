package com.mojang.blaze3d.platform;

import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.logging.LogUtils;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import net.minecraft.client.renderer.CoreShaders;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.lwjgl.Version;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.glfw.GLFWErrorCallbackI;
import org.lwjgl.glfw.GLFWVidMode;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import com.mojang.blaze3d.DontObfuscate;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.BufferUploader;

@OnlyIn(Dist.CLIENT)
@com.mojang.blaze3d.DontObfuscate
public class GLX {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static String cpuInfo;

   public static String _getLWJGLVersion() {
      return Version.getVersion();
   }

   public static void _renderCrosshair(
      int arg0_m85875f30b72e94bb, boolean arg1_m85875f30b72e94bb, boolean arg2_m85875f30b72e94bb, boolean arg3_m85875f30b72e94bb
   ) {
      if (arg1_m85875f30b72e94bb || arg2_m85875f30b72e94bb || arg3_m85875f30b72e94bb) {
         RenderSystem.assertOnRenderThread();
         GlStateManager._depthMask(false);
         GlStateManager._disableCull();
         RenderSystem.setShader(CoreShaders.RENDERTYPE_LINES);
         Tesselator local4_2_m85875f30b72e94bb = RenderSystem.renderThreadTesselator();
         BufferBuilder local5_3_m85875f30b72e94bb = local4_2_m85875f30b72e94bb.begin(VertexFormat.Mode.LINES, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR_NORMAL);
         RenderSystem.lineWidth(4.0F);
         if (arg1_m85875f30b72e94bb) {
            local5_3_m85875f30b72e94bb.addVertex(0.0F, 0.0F, 0.0F).setColor(-16777216).setNormal(1.0F, 0.0F, 0.0F);
            local5_3_m85875f30b72e94bb.addVertex(arg0_m85875f30b72e94bb, 0.0F, 0.0F).setColor(-16777216).setNormal(1.0F, 0.0F, 0.0F);
         }

         if (arg2_m85875f30b72e94bb) {
            local5_3_m85875f30b72e94bb.addVertex(0.0F, 0.0F, 0.0F).setColor(-16777216).setNormal(0.0F, 1.0F, 0.0F);
            local5_3_m85875f30b72e94bb.addVertex(0.0F, arg0_m85875f30b72e94bb, 0.0F).setColor(-16777216).setNormal(0.0F, 1.0F, 0.0F);
         }

         if (arg3_m85875f30b72e94bb) {
            local5_3_m85875f30b72e94bb.addVertex(0.0F, 0.0F, 0.0F).setColor(-16777216).setNormal(0.0F, 0.0F, 1.0F);
            local5_3_m85875f30b72e94bb.addVertex(0.0F, 0.0F, arg0_m85875f30b72e94bb).setColor(-16777216).setNormal(0.0F, 0.0F, 1.0F);
         }

         com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(local5_3_m85875f30b72e94bb.buildOrThrow());
         RenderSystem.lineWidth(2.0F);
         local5_3_m85875f30b72e94bb = local4_2_m85875f30b72e94bb.begin(VertexFormat.Mode.LINES, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR_NORMAL);
         if (arg1_m85875f30b72e94bb) {
            local5_3_m85875f30b72e94bb.addVertex(0.0F, 0.0F, 0.0F).setColor(-65536).setNormal(1.0F, 0.0F, 0.0F);
            local5_3_m85875f30b72e94bb.addVertex(arg0_m85875f30b72e94bb, 0.0F, 0.0F).setColor(-65536).setNormal(1.0F, 0.0F, 0.0F);
         }

         if (arg2_m85875f30b72e94bb) {
            local5_3_m85875f30b72e94bb.addVertex(0.0F, 0.0F, 0.0F).setColor(-16711936).setNormal(0.0F, 1.0F, 0.0F);
            local5_3_m85875f30b72e94bb.addVertex(0.0F, arg0_m85875f30b72e94bb, 0.0F).setColor(-16711936).setNormal(0.0F, 1.0F, 0.0F);
         }

         if (arg3_m85875f30b72e94bb) {
            local5_3_m85875f30b72e94bb.addVertex(0.0F, 0.0F, 0.0F).setColor(-8421377).setNormal(0.0F, 0.0F, 1.0F);
            local5_3_m85875f30b72e94bb.addVertex(0.0F, 0.0F, arg0_m85875f30b72e94bb).setColor(-8421377).setNormal(0.0F, 0.0F, 1.0F);
         }

         com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(local5_3_m85875f30b72e94bb.buildOrThrow());
         RenderSystem.lineWidth(1.0F);
         GlStateManager._enableCull();
         GlStateManager._depthMask(true);
      }
   }

   public static String _getCpuInfo() {
      return cpuInfo == null ? "<unknown>" : cpuInfo;
   }

   public static int _getRefreshRate(Window arg0_m5c028bfde417819d) {
      RenderSystem.assertOnRenderThread();
      long local1_1_m5c028bfde417819d = GLFW.glfwGetWindowMonitor(arg0_m5c028bfde417819d.getWindow());
      if (local1_1_m5c028bfde417819d == 0L) {
         local1_1_m5c028bfde417819d = GLFW.glfwGetPrimaryMonitor();
      }

      GLFWVidMode local3_5_m5c028bfde417819d = local1_1_m5c028bfde417819d == 0L ? null : GLFW.glfwGetVideoMode(local1_1_m5c028bfde417819d);
      return local3_5_m5c028bfde417819d == null ? 0 : local3_5_m5c028bfde417819d.refreshRate();
   }

   public static boolean _shouldClose(Window arg0_m8581d5135465ec53) {
      return GLFW.glfwWindowShouldClose(arg0_m8581d5135465ec53.getWindow());
   }

   public static void _init(int arg0_mdc227beeadabcf31, boolean arg1_mdc227beeadabcf31) {
      try {
         CentralProcessor local2_1_mdc227beeadabcf31 = new SystemInfo().getHardware().getProcessor();
         cpuInfo = String.format(
               Locale.ROOT, "%dx %s", local2_1_mdc227beeadabcf31.getLogicalProcessorCount(), local2_1_mdc227beeadabcf31.getProcessorIdentifier().getName()
            )
            .replaceAll("\\s+", " ");
      } catch (Throwable var3) {
      }

      GlDebug.enableDebugCallback(arg0_mdc227beeadabcf31, arg1_mdc227beeadabcf31);
   }

   public static String getOpenGLVersionString() {
      RenderSystem.assertOnRenderThread();
      return GLFW.glfwGetCurrentContext() == 0L
         ? "NO CONTEXT"
         : GlStateManager._getString(7937) + " GL version " + GlStateManager._getString(7938) + ", " + GlStateManager._getString(7936);
   }

   public static LongSupplier _initGlfw() {
      Window.checkGlfwError((arg0_m938b5cc7e172ead1, arg1_m938b5cc7e172ead1) -> {
         throw new IllegalStateException(String.format(Locale.ROOT, "GLFW error before init: [0x%X]%s", arg0_m938b5cc7e172ead1, arg1_m938b5cc7e172ead1));
      });
      List<String> local0_0_m87e955f2f71df700 = Lists.newArrayList();
      GLFWErrorCallback local1_1_m87e955f2f71df700 = GLFW.glfwSetErrorCallback((arg1_m364d2d70a711bac8, arg2_m364d2d70a711bac8) -> {
         String local4_3_m364d2d70a711bac8 = arg2_m364d2d70a711bac8 == 0L ? "" : MemoryUtil.memUTF8(arg2_m364d2d70a711bac8);
         local0_0_m87e955f2f71df700.add(String.format(Locale.ROOT, "GLFW error during init: [0x%X]%s", arg1_m364d2d70a711bac8, local4_3_m364d2d70a711bac8));
      });
      if (!GLFW.glfwInit()) {
         throw new IllegalStateException("Failed to initialize GLFW, errors: " + Joiner.on(",").join(local0_0_m87e955f2f71df700));
      }

      LongSupplier local2_3_m87e955f2f71df700 = () -> (long)(GLFW.glfwGetTime() * 1.0E9);

      for (String local4_5_m87e955f2f71df700 : local0_0_m87e955f2f71df700) {
         LOGGER.error("GLFW error collected during initialization: {}", local4_5_m87e955f2f71df700);
      }

      RenderSystem.setErrorCallback(local1_1_m87e955f2f71df700);
      return local2_3_m87e955f2f71df700;
   }

   public static void _setGlfwErrorCallback(GLFWErrorCallbackI arg0_m7983d4cb9dffd6ef) {
      GLFWErrorCallback local1_1_m7983d4cb9dffd6ef = GLFW.glfwSetErrorCallback(arg0_m7983d4cb9dffd6ef);
      if (local1_1_m7983d4cb9dffd6ef != null) {
         local1_1_m7983d4cb9dffd6ef.free();
      }
   }

   public static <T> T make(T arg0_m8fe18dd0cc090556, Consumer<T> arg1_m8fe18dd0cc090556) {
      arg1_m8fe18dd0cc090556.accept(arg0_m8fe18dd0cc090556);
      return arg0_m8fe18dd0cc090556;
   }

   public static <T> T make(Supplier<T> arg0_m5b7cae252cc83368) {
      return arg0_m5b7cae252cc83368.get();
   }
}
