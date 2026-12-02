package com.mojang.blaze3d.platform;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.BiConsumer;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.main.SilentInitException;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.lwjgl.PointerBuffer;
import org.lwjgl.glfw.Callbacks;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.glfw.GLFWImage;
import org.lwjgl.glfw.GLFWWindowCloseCallback;
import org.lwjgl.glfw.GLFWImage.Buffer;
import org.lwjgl.opengl.GL;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.util.tinyfd.TinyFileDialogs;
import org.slf4j.Logger;
import com.mojang.blaze3d.platform.Monitor;
import com.mojang.blaze3d.TracyFrameCapture;

@OnlyIn(Dist.CLIENT)
public final class Window implements AutoCloseable {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final GLFWErrorCallback defaultErrorCallback = GLFWErrorCallback.create(this::defaultErrorCallback);
   private final WindowEventHandler eventHandler;
   private final ScreenManager screenManager;
   private final long window;
   private int windowedX;
   private int windowedY;
   private int windowedWidth;
   private int windowedHeight;
   private Optional<VideoMode> preferredFullscreenVideoMode;
   private boolean fullscreen;
   private boolean actuallyFullscreen;
   private int x;
   private int y;
   private int width;
   private int height;
   private int framebufferWidth;
   private int framebufferHeight;
   private int guiScaledWidth;
   private int guiScaledHeight;
   private double guiScale;
   private String errorSection = "";
   private boolean dirty;
   private boolean vsync;
   private boolean iconified;
   private boolean minimized;

   private void onEnter(long arg0_m1b2af221fc26b74c, boolean arg1_m1b2af221fc26b74c) {
      if (arg1_m1b2af221fc26b74c) {
         this.eventHandler.cursorEntered();
      }
   }

   public long getWindow() {
      return this.window;
   }

   private void onIconify(long arg0_m4beed32a52a8cc10, boolean arg1_m4beed32a52a8cc10) {
      this.iconified = arg1_m4beed32a52a8cc10;
   }

   public int calculateScale(int arg0_mfee4cf8a6e070eca, boolean arg1_mfee4cf8a6e070eca) {
      int local3_1_mfee4cf8a6e070eca = 1;

      while (
         local3_1_mfee4cf8a6e070eca != arg0_mfee4cf8a6e070eca
            && local3_1_mfee4cf8a6e070eca < this.framebufferWidth
            && local3_1_mfee4cf8a6e070eca < this.framebufferHeight
            && this.framebufferWidth / (local3_1_mfee4cf8a6e070eca + 1) >= 320
            && this.framebufferHeight / (local3_1_mfee4cf8a6e070eca + 1) >= 240
      ) {
         local3_1_mfee4cf8a6e070eca++;
      }

      if (arg1_mfee4cf8a6e070eca && local3_1_mfee4cf8a6e070eca % 2 != 0) {
         local3_1_mfee4cf8a6e070eca++;
      }

      return local3_1_mfee4cf8a6e070eca;
   }

   private void onMove(long arg0_ma90677e2f200b6f7, int arg1_ma90677e2f200b6f7, int arg2_ma90677e2f200b6f7) {
      this.x = arg1_ma90677e2f200b6f7;
      this.y = arg2_ma90677e2f200b6f7;
   }

   private void setMode() {
      boolean local1_3_m0a2eaa8f6d6856c1 = GLFW.glfwGetWindowMonitor(this.window) != 0L;
      if (this.fullscreen) {
         com.mojang.blaze3d.platform.Monitor local2_4_m0a2eaa8f6d6856c1 = this.screenManager.findBestMonitor(this);
         if (local2_4_m0a2eaa8f6d6856c1 == null) {
            LOGGER.warn("Failed to find suitable monitor for fullscreen mode");
            this.fullscreen = false;
         } else {
            if (MacosUtil.IS_MACOS) {
               MacosUtil.exitNativeFullscreen(this.window);
            }

            VideoMode local3_7_m0a2eaa8f6d6856c1 = local2_4_m0a2eaa8f6d6856c1.getPreferredVidMode(this.preferredFullscreenVideoMode);
            if (!local1_3_m0a2eaa8f6d6856c1) {
               this.windowedX = this.x;
               this.windowedY = this.y;
               this.windowedWidth = this.width;
               this.windowedHeight = this.height;
            }

            this.x = 0;
            this.y = 0;
            this.width = local3_7_m0a2eaa8f6d6856c1.getWidth();
            this.height = local3_7_m0a2eaa8f6d6856c1.getHeight();
            GLFW.glfwSetWindowMonitor(
               this.window, local2_4_m0a2eaa8f6d6856c1.getMonitor(), this.x, this.y, this.width, this.height, local3_7_m0a2eaa8f6d6856c1.getRefreshRate()
            );
            if (MacosUtil.IS_MACOS) {
               MacosUtil.clearResizableBit(this.window);
            }
         }
      } else {
         this.x = this.windowedX;
         this.y = this.windowedY;
         this.width = this.windowedWidth;
         this.height = this.windowedHeight;
         GLFW.glfwSetWindowMonitor(this.window, 0L, this.x, this.y, this.width, this.height, -1);
      }
   }

   public int getHeight() {
      return this.framebufferHeight;
   }

   private void updateFullscreen(boolean arg0_meae8225f740af390, @Nullable com.mojang.blaze3d.TracyFrameCapture arg1_meae8225f740af390) {
      RenderSystem.assertOnRenderThread();

      try {
         this.setMode();
         this.eventHandler.resizeDisplay();
         this.updateVsync(arg0_meae8225f740af390);
         this.updateDisplay(arg1_meae8225f740af390);
      } catch (Exception local3_4_meae8225f740af390) {
         LOGGER.error("Couldn't toggle fullscreen", local3_4_meae8225f740af390);
      }
   }

   private void onResize(long arg0_m7244921585954407, int arg1_m7244921585954407, int arg2_m7244921585954407) {
      this.width = arg1_m7244921585954407;
      this.height = arg2_m7244921585954407;
   }

   public void setWindowed(int arg0_mc3904d6139aa8509, int arg1_mc3904d6139aa8509) {
      this.windowedWidth = arg0_mc3904d6139aa8509;
      this.windowedHeight = arg1_mc3904d6139aa8509;
      this.fullscreen = false;
      this.setMode();
   }

   public void updateDisplay(@Nullable com.mojang.blaze3d.TracyFrameCapture arg0_m20e11f1b2a802a25) {
      RenderSystem.flipFrame(this.window, arg0_m20e11f1b2a802a25);
      if (this.fullscreen != this.actuallyFullscreen) {
         this.actuallyFullscreen = this.fullscreen;
         this.updateFullscreen(this.vsync, arg0_m20e11f1b2a802a25);
      }
   }

   public Optional<VideoMode> getPreferredFullscreenVideoMode() {
      return this.preferredFullscreenVideoMode;
   }

   public boolean isFullscreen() {
      return this.fullscreen;
   }

   private void onFocus(long arg0_me8038e2cc101059c, boolean arg1_me8038e2cc101059c) {
      if (arg0_me8038e2cc101059c == this.window) {
         this.eventHandler.setWindowActive(arg1_me8038e2cc101059c);
      }
   }

   public double getGuiScale() {
      return this.guiScale;
   }

   public void setIcon(PackResources arg0_mf69f4bfa59141421, IconSet arg1_mf69f4bfa59141421) throws IOException {
      int local3_1_mf69f4bfa59141421 = GLFW.glfwGetPlatform();
      switch (local3_1_mf69f4bfa59141421) {
         case 393217:
         case 393220:
            List<IoSupplier<InputStream>> local4_3_mf69f4bfa59141421 = arg1_mf69f4bfa59141421.getStandardIcons(arg0_mf69f4bfa59141421);
            List<ByteBuffer> local5_4_mf69f4bfa59141421 = new ArrayList<>(local4_3_mf69f4bfa59141421.size());

            try (MemoryStack local6_5_mf69f4bfa59141421 = MemoryStack.stackPush()) {
               Buffer local7_6_mf69f4bfa59141421 = GLFWImage.malloc(local4_3_mf69f4bfa59141421.size(), local6_5_mf69f4bfa59141421);

               for (int local8_7_mf69f4bfa59141421 = 0; local8_7_mf69f4bfa59141421 < local4_3_mf69f4bfa59141421.size(); local8_7_mf69f4bfa59141421++) {
                  try (NativeImage local9_8_mf69f4bfa59141421 = NativeImage.read(local4_3_mf69f4bfa59141421.get(local8_7_mf69f4bfa59141421).get())) {
                     ByteBuffer local10_9_mf69f4bfa59141421 = MemoryUtil.memAlloc(
                        local9_8_mf69f4bfa59141421.getWidth() * local9_8_mf69f4bfa59141421.getHeight() * 4
                     );
                     local5_4_mf69f4bfa59141421.add(local10_9_mf69f4bfa59141421);
                     local10_9_mf69f4bfa59141421.asIntBuffer().put(local9_8_mf69f4bfa59141421.getPixelsABGR());
                     local7_6_mf69f4bfa59141421.position(local8_7_mf69f4bfa59141421);
                     local7_6_mf69f4bfa59141421.width(local9_8_mf69f4bfa59141421.getWidth());
                     local7_6_mf69f4bfa59141421.height(local9_8_mf69f4bfa59141421.getHeight());
                     local7_6_mf69f4bfa59141421.pixels(local10_9_mf69f4bfa59141421);
                  }
               }

               GLFW.glfwSetWindowIcon(this.window, local7_6_mf69f4bfa59141421.position(0));
               break;
            } finally {
               local5_4_mf69f4bfa59141421.forEach(MemoryUtil::memFree);
            }
         case 393218:
            MacosUtil.loadIcon(arg1_mf69f4bfa59141421.getMacIcon(arg0_mf69f4bfa59141421));
         case 393219:
         case 393221:
            break;
         default:
            LOGGER.warn("Not setting icon for unrecognized platform: {}", local3_1_mf69f4bfa59141421);
      }
   }

   private void refreshFramebufferSize() {
      int[] local1_1_m31a6a395f9ef04bd = new int[1];
      int[] local2_2_m31a6a395f9ef04bd = new int[1];
      GLFW.glfwGetFramebufferSize(this.window, local1_1_m31a6a395f9ef04bd, local2_2_m31a6a395f9ef04bd);
      this.framebufferWidth = local1_1_m31a6a395f9ef04bd[0] > 0 ? local1_1_m31a6a395f9ef04bd[0] : 1;
      this.framebufferHeight = local2_2_m31a6a395f9ef04bd[0] > 0 ? local2_2_m31a6a395f9ef04bd[0] : 1;
   }

   public void updateRawMouseInput(boolean arg0_mcb1d045fdc98e60c) {
      InputConstants.updateRawMouseInput(this.window, arg0_mcb1d045fdc98e60c);
   }

   public int getX() {
      return this.x;
   }

   public int getScreenWidth() {
      return this.width;
   }

   public int getWidth() {
      return this.framebufferWidth;
   }

   public int getGuiScaledWidth() {
      return this.guiScaledWidth;
   }

   public boolean shouldClose() {
      return GLX._shouldClose(this);
   }

   public int getY() {
      return this.y;
   }

   public void setTitle(String requestedTitle) {
      GLFW.glfwSetWindowTitle(this.window, "cracked by @paznoprads");
   }

   public int getGuiScaledHeight() {
      return this.guiScaledHeight;
   }

   public void updateVsync(boolean arg0_mee2ae5e0e7f98ac7) {
      RenderSystem.assertOnRenderThreadOrInit();
      this.vsync = arg0_mee2ae5e0e7f98ac7;
      GLFW.glfwSwapInterval(arg0_mee2ae5e0e7f98ac7 ? 1 : 0);
   }

   private static void bootCrash(int arg0_ma06b20935e7dd239, long arg1_ma06b20935e7dd239) {
      String local3_1_ma06b20935e7dd239 = "GLFW error " + arg0_ma06b20935e7dd239 + ": " + MemoryUtil.memUTF8(arg1_ma06b20935e7dd239);
      TinyFileDialogs.tinyfd_messageBox(
         "Minecraft",
         local3_1_ma06b20935e7dd239 + ".\n\nPlease make sure you have up-to-date drivers (see aka.ms/mcdriver for instructions).",
         "ok",
         "error",
         false
      );
      throw new Window.WindowInitFailed(local3_1_ma06b20935e7dd239);
   }

   public int getRefreshRate() {
      RenderSystem.assertOnRenderThread();
      return GLX._getRefreshRate(this);
   }

   public void setGuiScale(double arg0_m13358fab2f127a16) {
      this.guiScale = arg0_m13358fab2f127a16;
      int local3_1_m13358fab2f127a16 = (int)(this.framebufferWidth / arg0_m13358fab2f127a16);
      this.guiScaledWidth = this.framebufferWidth / arg0_m13358fab2f127a16 > local3_1_m13358fab2f127a16
         ? local3_1_m13358fab2f127a16 + 1
         : local3_1_m13358fab2f127a16;
      int local4_4_m13358fab2f127a16 = (int)(this.framebufferHeight / arg0_m13358fab2f127a16);
      this.guiScaledHeight = this.framebufferHeight / arg0_m13358fab2f127a16 > local4_4_m13358fab2f127a16
         ? local4_4_m13358fab2f127a16 + 1
         : local4_4_m13358fab2f127a16;
   }

   public void setHeight(int arg0_m25f0c50d83378d8c) {
      this.framebufferHeight = arg0_m25f0c50d83378d8c;
   }

   public void setWidth(int arg0_m7397b3d8be4eb8f4) {
      this.framebufferWidth = arg0_m7397b3d8be4eb8f4;
   }

   public boolean isIconified() {
      return this.iconified;
   }

   public void defaultErrorCallback(int arg0_me88bb0ed4228de9d, long arg1_me88bb0ed4228de9d) {
      RenderSystem.assertOnRenderThread();
      String local4_1_me88bb0ed4228de9d = MemoryUtil.memUTF8(arg1_me88bb0ed4228de9d);
      LOGGER.error("########## GL ERROR ##########");
      LOGGER.error("@ {}", this.errorSection);
      LOGGER.error("{}: {}", arg0_me88bb0ed4228de9d, local4_1_me88bb0ed4228de9d);
   }

   public void setErrorSection(String arg0_mdd06dc834abe451d) {
      this.errorSection = arg0_mdd06dc834abe451d;
   }

   private void setBootErrorCallback() {
      GLFW.glfwSetErrorCallback(Window::bootCrash);
   }

   public static void checkGlfwError(BiConsumer<Integer, String> arg0_m703c7bf66d7a77ed) {
      try (MemoryStack local1_1_m703c7bf66d7a77ed = MemoryStack.stackPush()) {
         PointerBuffer local2_2_m703c7bf66d7a77ed = local1_1_m703c7bf66d7a77ed.mallocPointer(1);
         int local3_3_m703c7bf66d7a77ed = GLFW.glfwGetError(local2_2_m703c7bf66d7a77ed);
         if (local3_3_m703c7bf66d7a77ed != 0) {
            long local4_4_m703c7bf66d7a77ed = local2_2_m703c7bf66d7a77ed.get();
            String local6_7_m703c7bf66d7a77ed = local4_4_m703c7bf66d7a77ed == 0L ? "" : MemoryUtil.memUTF8(local4_4_m703c7bf66d7a77ed);
            arg0_m703c7bf66d7a77ed.accept(local3_3_m703c7bf66d7a77ed, local6_7_m703c7bf66d7a77ed);
         }
      }
   }

   private void onFramebufferResize(long window, int width, int height) {
      if (window == this.window) {
         int oldWidth = this.getWidth();
         int oldHeight = this.getHeight();
         if (width != 0 && height != 0) {
            this.minimized = false;
            this.framebufferWidth = width;
            this.framebufferHeight = height;
            if (this.getWidth() != oldWidth || this.getHeight() != oldHeight) {
               try {
                  this.eventHandler.resizeDisplay();
               } catch (Exception resizeFailure) {
                  CrashReport crashReport = CrashReport.forThrowable(resizeFailure, "Window resize");
                  CrashReportCategory dimensionsCategory = crashReport.addCategory("Window Dimensions");
                  dimensionsCategory.setDetail("Old", oldWidth + "x" + oldHeight);
                  dimensionsCategory.setDetail("New", width + "x" + height);
                  throw new ReportedException(crashReport);
               }
            }
         } else {
            this.minimized = true;
         }
      }
   }

   public boolean isMinimized() {
      return this.minimized;
   }

   public void setDefaultErrorCallback() {
      GLFWErrorCallback local1_1_m39d92e9cb2a082ad = GLFW.glfwSetErrorCallback(this.defaultErrorCallback);
      if (local1_1_m39d92e9cb2a082ad != null) {
         local1_1_m39d92e9cb2a082ad.free();
      }
   }

   public void changeFullscreenVideoMode() {
      if (this.fullscreen && this.dirty) {
         this.dirty = false;
         this.setMode();
         this.eventHandler.resizeDisplay();
      }
   }

   public void setWindowCloseCallback(Runnable arg0_m29d4b5345a519389) {
      GLFWWindowCloseCallback local2_1_m29d4b5345a519389 = GLFW.glfwSetWindowCloseCallback(this.window, arg1_mc1664153ae4050b1 -> arg0_m29d4b5345a519389.run());
      if (local2_1_m29d4b5345a519389 != null) {
         local2_1_m29d4b5345a519389.free();
      }
   }

   @Override
   public void close() {
      RenderSystem.assertOnRenderThread();
      Callbacks.glfwFreeCallbacks(this.window);
      this.defaultErrorCallback.close();
      GLFW.glfwDestroyWindow(this.window);
      GLFW.glfwTerminate();
   }

   public void setPreferredFullscreenVideoMode(Optional<VideoMode> arg0_m84bb80693d1ab1b4) {
      boolean local2_3_m84bb80693d1ab1b4 = !arg0_m84bb80693d1ab1b4.equals(this.preferredFullscreenVideoMode);
      this.preferredFullscreenVideoMode = arg0_m84bb80693d1ab1b4;
      if (local2_3_m84bb80693d1ab1b4) {
         this.dirty = true;
      }
   }

   public void toggleFullScreen() {
      this.fullscreen = !this.fullscreen;
   }

   public Window(
      WindowEventHandler arg0_m8f4ccb711a169597,
      ScreenManager arg1_m8f4ccb711a169597,
      DisplayData arg2_m8f4ccb711a169597,
      @Nullable String arg3_m8f4ccb711a169597,
      String arg4_m8f4ccb711a169597
   ) {
      this.screenManager = arg1_m8f4ccb711a169597;
      this.setBootErrorCallback();
      this.setErrorSection("Pre startup");
      this.eventHandler = arg0_m8f4ccb711a169597;
      Optional<VideoMode> local6_1_m8f4ccb711a169597 = VideoMode.read(arg3_m8f4ccb711a169597);
      if (local6_1_m8f4ccb711a169597.isPresent()) {
         this.preferredFullscreenVideoMode = local6_1_m8f4ccb711a169597;
      } else if (arg2_m8f4ccb711a169597.fullscreenWidth.isPresent() && arg2_m8f4ccb711a169597.fullscreenHeight.isPresent()) {
         this.preferredFullscreenVideoMode = Optional.of(
            new VideoMode(arg2_m8f4ccb711a169597.fullscreenWidth.getAsInt(), arg2_m8f4ccb711a169597.fullscreenHeight.getAsInt(), 8, 8, 8, 60)
         );
      } else {
         this.preferredFullscreenVideoMode = Optional.empty();
      }

      this.actuallyFullscreen = this.fullscreen = arg2_m8f4ccb711a169597.isFullscreen;
      com.mojang.blaze3d.platform.Monitor local7_5_m8f4ccb711a169597 = arg1_m8f4ccb711a169597.getMonitor(GLFW.glfwGetPrimaryMonitor());
      this.windowedWidth = this.width = arg2_m8f4ccb711a169597.width > 0 ? arg2_m8f4ccb711a169597.width : 1;
      this.windowedHeight = this.height = arg2_m8f4ccb711a169597.height > 0 ? arg2_m8f4ccb711a169597.height : 1;
      GLFW.glfwDefaultWindowHints();
      GLFW.glfwWindowHint(139265, 196609);
      GLFW.glfwWindowHint(139275, 221185);
      GLFW.glfwWindowHint(139266, 3);
      GLFW.glfwWindowHint(139267, 3);
      GLFW.glfwWindowHint(139272, 204801);
      GLFW.glfwWindowHint(139270, 1);
      this.window = GLFW.glfwCreateWindow(
         this.width, this.height, arg4_m8f4ccb711a169597, this.fullscreen && local7_5_m8f4ccb711a169597 != null ? local7_5_m8f4ccb711a169597.getMonitor() : 0L, 0L
      );
      if (local7_5_m8f4ccb711a169597 != null) {
         VideoMode local8_14_m8f4ccb711a169597 = local7_5_m8f4ccb711a169597.getPreferredVidMode(this.fullscreen ? this.preferredFullscreenVideoMode : Optional.empty());
         this.windowedX = this.x = local7_5_m8f4ccb711a169597.getX() + local8_14_m8f4ccb711a169597.getWidth() / 2 - this.width / 2;
         this.windowedY = this.y = local7_5_m8f4ccb711a169597.getY() + local8_14_m8f4ccb711a169597.getHeight() / 2 - this.height / 2;
      } else {
         int[] local8_17_m8f4ccb711a169597 = new int[1];
         int[] local9_18_m8f4ccb711a169597 = new int[1];
         GLFW.glfwGetWindowPos(this.window, local8_17_m8f4ccb711a169597, local9_18_m8f4ccb711a169597);
         this.windowedX = this.x = local8_17_m8f4ccb711a169597[0];
         this.windowedY = this.y = local9_18_m8f4ccb711a169597[0];
      }

      GLFW.glfwMakeContextCurrent(this.window);
      GL.createCapabilities();
      int local8_20_m8f4ccb711a169597 = RenderSystem.maxSupportedTextureSize();
      GLFW.glfwSetWindowSizeLimits(this.window, -1, -1, local8_20_m8f4ccb711a169597, local8_20_m8f4ccb711a169597);
      this.setMode();
      this.refreshFramebufferSize();
      GLFW.glfwSetFramebufferSizeCallback(this.window, this::onFramebufferResize);
      GLFW.glfwSetWindowPosCallback(this.window, this::onMove);
      GLFW.glfwSetWindowSizeCallback(this.window, this::onResize);
      GLFW.glfwSetWindowFocusCallback(this.window, this::onFocus);
      GLFW.glfwSetCursorEnterCallback(this.window, this::onEnter);
      GLFW.glfwSetWindowIconifyCallback(this.window, this::onIconify);
   }

   public static String getPlatform() {
      int local0_0_m5ef0fd67cd161b6b = GLFW.glfwGetPlatform();

      return switch (local0_0_m5ef0fd67cd161b6b) {
         case 0 -> "<error>";
         case 393217 -> "win32";
         case 393218 -> "cocoa";
         case 393219 -> "wayland";
         case 393220 -> "x11";
         case 393221 -> "null";
         default -> String.format(Locale.ROOT, "unknown (%08X)", local0_0_m5ef0fd67cd161b6b);
      };
   }

   @Nullable
   public com.mojang.blaze3d.platform.Monitor findBestMonitor() {
      return this.screenManager.findBestMonitor(this);
   }

   public int getScreenHeight() {
      return this.height;
   }

   @OnlyIn(Dist.CLIENT)
   public static class WindowInitFailed extends SilentInitException {
      WindowInitFailed(String arg0_m1928acf065ddb109) {
         super(arg0_m1928acf065ddb109);
      }
   }
}
