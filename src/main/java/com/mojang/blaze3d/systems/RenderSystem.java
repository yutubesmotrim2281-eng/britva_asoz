package com.mojang.blaze3d.systems;

import com.google.common.collect.Queues;
import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.buffers.BufferType;
import com.mojang.blaze3d.buffers.BufferUsage;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.logging.LogUtils;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.Locale;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.CompiledShaderProgram;
import net.minecraft.client.renderer.FogParameters;
import net.minecraft.client.renderer.ShaderProgram;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.TimeSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWErrorCallbackI;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;
import com.mojang.blaze3d.DontObfuscate;
import com.mojang.blaze3d.TracyFrameCapture;
import sg.ShaderPackManager;
import com.mojang.blaze3d.pipeline.RenderCall;

@OnlyIn(Dist.CLIENT)
@com.mojang.blaze3d.DontObfuscate
public class RenderSystem {
   static final Logger LOGGER = LogUtils.getLogger();
   private static final ConcurrentLinkedQueue<com.mojang.blaze3d.pipeline.RenderCall> recordingQueue = Queues.newConcurrentLinkedQueue();
   private static final Tesselator RENDER_THREAD_TESSELATOR = new Tesselator(1536);
   private static final int MINIMUM_ATLAS_TEXTURE_SIZE = 1024;
   @Nullable
   private static Thread renderThread;
   private static int MAX_SUPPORTED_TEXTURE_SIZE = -1;
   private static boolean isInInit;
   private static double lastDrawTime = Double.MIN_VALUE;
   private static final RenderSystem.AutoStorageIndexBuffer sharedSequential = new RenderSystem.AutoStorageIndexBuffer(1, 1, IntConsumer::accept);
   private static final RenderSystem.AutoStorageIndexBuffer sharedSequentialQuad = new RenderSystem.AutoStorageIndexBuffer(
      4, 6, (arg0_m66842096f7cc3fa3, arg1_m66842096f7cc3fa3) -> {
         arg0_m66842096f7cc3fa3.accept(arg1_m66842096f7cc3fa3 + 0);
         arg0_m66842096f7cc3fa3.accept(arg1_m66842096f7cc3fa3 + 1);
         arg0_m66842096f7cc3fa3.accept(arg1_m66842096f7cc3fa3 + 2);
         arg0_m66842096f7cc3fa3.accept(arg1_m66842096f7cc3fa3 + 2);
         arg0_m66842096f7cc3fa3.accept(arg1_m66842096f7cc3fa3 + 3);
         arg0_m66842096f7cc3fa3.accept(arg1_m66842096f7cc3fa3 + 0);
      }
   );
   private static final RenderSystem.AutoStorageIndexBuffer sharedSequentialLines = new RenderSystem.AutoStorageIndexBuffer(
      4, 6, (arg0_m3992c61debe98f6a, arg1_m3992c61debe98f6a) -> {
         arg0_m3992c61debe98f6a.accept(arg1_m3992c61debe98f6a + 0);
         arg0_m3992c61debe98f6a.accept(arg1_m3992c61debe98f6a + 1);
         arg0_m3992c61debe98f6a.accept(arg1_m3992c61debe98f6a + 2);
         arg0_m3992c61debe98f6a.accept(arg1_m3992c61debe98f6a + 3);
         arg0_m3992c61debe98f6a.accept(arg1_m3992c61debe98f6a + 2);
         arg0_m3992c61debe98f6a.accept(arg1_m3992c61debe98f6a + 1);
      }
   );
   private static Matrix4f projectionMatrix = new Matrix4f();
   private static Matrix4f savedProjectionMatrix = new Matrix4f();
   private static ProjectionType projectionType = ProjectionType.PERSPECTIVE;
   private static ProjectionType savedProjectionType = ProjectionType.PERSPECTIVE;
   private static final Matrix4fStack modelViewStack = new Matrix4fStack(16);
   private static Matrix4f textureMatrix = new Matrix4f();
   private static final int[] shaderTextures = new int[12];
   private static final float[] shaderColor = new float[]{1.0F, 1.0F, 1.0F, 1.0F};
   private static float shaderGlintAlpha = 1.0F;
   private static FogParameters shaderFog = FogParameters.NO_FOG;
   private static final Vector3f[] shaderLightDirections = new Vector3f[2];
   private static float shaderGameTime;
   private static float shaderLineWidth = 1.0F;
   private static String apiDescription = "Unknown";
   @Nullable
   private static CompiledShaderProgram shader;
   private static final AtomicLong pollEventsWaitStart = new AtomicLong();
   private static final AtomicBoolean pollingEvents = new AtomicBoolean(false);

   public static String getCapsString() {
      assertOnRenderThread();
      return "Using framebuffer using OpenGL 3.2";
   }

   public static void setupLevelDiffuseLighting(Vector3f arg0_mecf4dedeff714c55, Vector3f arg1_mecf4dedeff714c55) {
      assertOnRenderThread();
      setShaderLights(arg0_mecf4dedeff714c55, arg1_mecf4dedeff714c55);
   }

   public static void activeTexture(int arg0_mcfb60561076c09a6) {
      assertOnRenderThread();
      GlStateManager._activeTexture(arg0_mcfb60561076c09a6);
   }

   public static boolean isFrozenAtPollEvents() {
      return pollingEvents.get() && Util.getMillis() - pollEventsWaitStart.get() > 200L;
   }

   public static void initRenderer(int arg0_m1b821ca923240797, boolean arg1_m1b821ca923240797) {
      GLX._init(arg0_m1b821ca923240797, arg1_m1b821ca923240797);
      apiDescription = GLX.getOpenGLVersionString();
   }

   public static void disableBlend() {
      assertOnRenderThread();
      GlStateManager._disableBlend();
   }

   public static void glBindVertexArray(int arg0_m0340e7917768a5c0) {
      GlStateManager._glBindVertexArray(arg0_m0340e7917768a5c0);
   }

   public static void glUniform4(int arg0_mf1a99dfbace9f3af, FloatBuffer arg1_mf1a99dfbace9f3af) {
      assertOnRenderThread();
      GlStateManager._glUniform4(arg0_mf1a99dfbace9f3af, arg1_mf1a99dfbace9f3af);
   }

   public static void bindTextureForSetup(int arg0_m4d561d6b39ac5784) {
      bindTexture(arg0_m4d561d6b39ac5784);
   }

   public static void glBindBuffer(int arg0_me674ce9215b7320b, int arg1_me674ce9215b7320b) {
      GlStateManager._glBindBuffer(arg0_me674ce9215b7320b, arg1_me674ce9215b7320b);
   }

   public static void glUniform3(int arg0_mda7754c0b2475c68, IntBuffer arg1_mda7754c0b2475c68) {
      assertOnRenderThread();
      GlStateManager._glUniform3(arg0_mda7754c0b2475c68, arg1_mda7754c0b2475c68);
   }

   public static void deleteTexture(int arg0_m05a872655a18521e) {
      GlStateManager._deleteTexture(arg0_m05a872655a18521e);
   }

   public static void assertOnRenderThreadOrInit() {
      if (!isInInit && !isOnRenderThread()) {
         throw constructThreadException();
      }
   }

   public static void clearShader() {
      assertOnRenderThread();
      shader = null;
   }

   public static void glUniform4(int arg0_mc68cfdb4235b1b20, IntBuffer arg1_mc68cfdb4235b1b20) {
      assertOnRenderThread();
      GlStateManager._glUniform4(arg0_mc68cfdb4235b1b20, arg1_mc68cfdb4235b1b20);
   }

   public static void lineWidth(float arg0_m197e8e284c3229fb) {
      assertOnRenderThread();
      shaderLineWidth = arg0_m197e8e284c3229fb;
   }

   public static void viewport(int arg0_m3b95a40b0c4cc055, int arg1_m3b95a40b0c4cc055, int arg2_m3b95a40b0c4cc055, int arg3_m3b95a40b0c4cc055) {
      GlStateManager._viewport(arg0_m3b95a40b0c4cc055, arg1_m3b95a40b0c4cc055, arg2_m3b95a40b0c4cc055, arg3_m3b95a40b0c4cc055);
   }

   public static void glDeleteVertexArrays(int arg0_md8c7076d20a81132) {
      assertOnRenderThread();
      GlStateManager._glDeleteVertexArrays(arg0_md8c7076d20a81132);
   }

   public static Tesselator renderThreadTesselator() {
      assertOnRenderThread();
      return RENDER_THREAD_TESSELATOR;
   }

   public static void stencilFunc(int arg0_mf001966a58ca9a44, int arg1_mf001966a58ca9a44, int arg2_mf001966a58ca9a44) {
      assertOnRenderThread();
      GlStateManager._stencilFunc(arg0_mf001966a58ca9a44, arg1_mf001966a58ca9a44, arg2_mf001966a58ca9a44);
   }

   public static void readPixels(
      int arg0_m1fb65833b388e6ef,
      int arg1_m1fb65833b388e6ef,
      int arg2_m1fb65833b388e6ef,
      int arg3_m1fb65833b388e6ef,
      int arg4_m1fb65833b388e6ef,
      int arg5_m1fb65833b388e6ef,
      ByteBuffer arg6_m1fb65833b388e6ef
   ) {
      assertOnRenderThread();
      GlStateManager._readPixels(
         arg0_m1fb65833b388e6ef,
         arg1_m1fb65833b388e6ef,
         arg2_m1fb65833b388e6ef,
         arg3_m1fb65833b388e6ef,
         arg4_m1fb65833b388e6ef,
         arg5_m1fb65833b388e6ef,
         arg6_m1fb65833b388e6ef
      );
   }

   public static String getApiDescription() {
      return apiDescription;
   }

   public static void disableCull() {
      assertOnRenderThread();
      GlStateManager._disableCull();
   }

   public static void beginInitialization() {
      isInInit = true;
   }

   public static void glBufferData(int arg0_mf7b3f95f7d6220fc, ByteBuffer arg1_mf7b3f95f7d6220fc, int arg2_mf7b3f95f7d6220fc) {
      assertOnRenderThreadOrInit();
      GlStateManager._glBufferData(arg0_mf7b3f95f7d6220fc, arg1_mf7b3f95f7d6220fc, arg2_mf7b3f95f7d6220fc);
   }

   public static void glUniform1i(int arg0_m5b54ea8046f22845, int arg1_m5b54ea8046f22845) {
      assertOnRenderThread();
      GlStateManager._glUniform1i(arg0_m5b54ea8046f22845, arg1_m5b54ea8046f22845);
   }

   public static void setTextureMatrix(Matrix4f arg0_me89e0378684f5a3b) {
      assertOnRenderThread();
      textureMatrix = new Matrix4f(arg0_me89e0378684f5a3b);
   }

   public static void blendFuncSeparate(int arg0_m6589c8b1150a08f6, int arg1_m6589c8b1150a08f6, int arg2_m6589c8b1150a08f6, int arg3_m6589c8b1150a08f6) {
      assertOnRenderThread();
      GlStateManager._blendFuncSeparate(arg0_m6589c8b1150a08f6, arg1_m6589c8b1150a08f6, arg2_m6589c8b1150a08f6, arg3_m6589c8b1150a08f6);
   }

   public static String getBackendDescription() {
      return String.format(Locale.ROOT, "LWJGL version %s", GLX._getLWJGLVersion());
   }

   public static float getShaderGlintAlpha() {
      assertOnRenderThread();
      return shaderGlintAlpha;
   }

   public static void clearStencil(int arg0_m487b260c805deb61) {
      assertOnRenderThread();
      GlStateManager._clearStencil(arg0_m487b260c805deb61);
   }

   public static Matrix4f getModelViewMatrix() {
      assertOnRenderThread();
      return modelViewStack;
   }

   public static void flipFrame(long arg0_mb739651b8a6fc477, @Nullable com.mojang.blaze3d.TracyFrameCapture arg1_mb739651b8a6fc477) {
      pollEvents();
      replayQueue();
      Tesselator.getInstance().clear();
      GLFW.glfwSwapBuffers(arg0_mb739651b8a6fc477);
      if (arg1_mb739651b8a6fc477 != null) {
         arg1_mb739651b8a6fc477.endFrame();
      }

      pollEvents();
   }

   public static void setShaderTexture(int arg0_m48e9a8f2c399cea4, ResourceLocation arg1_m48e9a8f2c399cea4) {
      assertOnRenderThread();
      if (arg0_m48e9a8f2c399cea4 >= 0 && arg0_m48e9a8f2c399cea4 < shaderTextures.length) {
         TextureManager local2_1_m48e9a8f2c399cea4 = Minecraft.getInstance().getTextureManager();
         AbstractTexture local3_2_m48e9a8f2c399cea4 = local2_1_m48e9a8f2c399cea4.getTexture(arg1_m48e9a8f2c399cea4);
         shaderTextures[arg0_m48e9a8f2c399cea4] = local3_2_m48e9a8f2c399cea4.getId();
      }
   }

   public static float getShaderLineWidth() {
      assertOnRenderThread();
      return shaderLineWidth;
   }

   public static void setShaderGameTime(long arg0_m0c58f02414c8e0e9, float arg1_m0c58f02414c8e0e9) {
      assertOnRenderThread();
      shaderGameTime = ((float)(arg0_m0c58f02414c8e0e9 % 24000L) + arg1_m0c58f02414c8e0e9) / 24000.0F;
   }

   public static void recordRenderCall(com.mojang.blaze3d.pipeline.RenderCall arg0_m2858b61adb74d726) {
      recordingQueue.add(arg0_m2858b61adb74d726);
   }

   public static void glUniform2(int arg0_m440b463c592291fb, FloatBuffer arg1_m440b463c592291fb) {
      assertOnRenderThread();
      GlStateManager._glUniform2(arg0_m440b463c592291fb, arg1_m440b463c592291fb);
   }

   public static void depthFunc(int arg0_mf51effec3212dc9e) {
      assertOnRenderThread();
      GlStateManager._depthFunc(arg0_mf51effec3212dc9e);
   }

   public static void enableColorLogicOp() {
      assertOnRenderThread();
      GlStateManager._enableColorLogicOp();
   }

   public static void setShaderTexture(int arg0_mf592272ae0de33a9, int arg1_mf592272ae0de33a9) {
      assertOnRenderThread();
      if (arg0_mf592272ae0de33a9 >= 0 && arg0_mf592272ae0de33a9 < shaderTextures.length) {
         shaderTextures[arg0_mf592272ae0de33a9] = arg1_mf592272ae0de33a9;
      }
   }

   public static void renderCrosshair(int arg0_mb14df5fb1cec2828) {
      assertOnRenderThread();
      GLX._renderCrosshair(arg0_mb14df5fb1cec2828, true, true, true);
   }

   public static void limitDisplayFPS(int arg0_m91d1ef14db8b06c4) {
      double local1_1_m91d1ef14db8b06c4 = lastDrawTime + 1.0 / arg0_m91d1ef14db8b06c4;

      double local3_2_m91d1ef14db8b06c4;
      for (local3_2_m91d1ef14db8b06c4 = GLFW.glfwGetTime();
         local3_2_m91d1ef14db8b06c4 < local1_1_m91d1ef14db8b06c4;
         local3_2_m91d1ef14db8b06c4 = GLFW.glfwGetTime()
      ) {
         GLFW.glfwWaitEventsTimeout(local1_1_m91d1ef14db8b06c4 - local3_2_m91d1ef14db8b06c4);
      }

      lastDrawTime = local3_2_m91d1ef14db8b06c4;
   }

   public static void blendFunc(GlStateManager.SourceFactor arg0_mfc5356f876a46712, GlStateManager.DestFactor arg1_mfc5356f876a46712) {
      assertOnRenderThread();
      GlStateManager._blendFunc(arg0_mfc5356f876a46712.value, arg1_mfc5356f876a46712.value);
   }

   public static void glDeleteBuffers(int arg0_mba38473f0ff2ab8a) {
      assertOnRenderThread();
      GlStateManager._glDeleteBuffers(arg0_mba38473f0ff2ab8a);
   }

   public static void stencilOp(int arg0_m646df59b71e98d62, int arg1_m646df59b71e98d62, int arg2_m646df59b71e98d62) {
      assertOnRenderThread();
      GlStateManager._stencilOp(arg0_m646df59b71e98d62, arg1_m646df59b71e98d62, arg2_m646df59b71e98d62);
   }

   private static IllegalStateException constructThreadException() {
      return new IllegalStateException("Rendersystem called from wrong thread");
   }

   public static TimeSource.NanoTimeSource initBackendSystem() {
      return GLX._initGlfw()::getAsLong;
   }

   public static void bindTexture(int arg0_mcc541ee5d61ed8d6) {
      GlStateManager._bindTexture(arg0_mcc541ee5d61ed8d6);
   }

   public static void blendEquation(int arg0_m8b6238fffa43499b) {
      assertOnRenderThread();
      GlStateManager._blendEquation(arg0_m8b6238fffa43499b);
   }

   public static void glUniform3(int arg0_m4e0f2530cac9050f, FloatBuffer arg1_m4e0f2530cac9050f) {
      assertOnRenderThread();
      GlStateManager._glUniform3(arg0_m4e0f2530cac9050f, arg1_m4e0f2530cac9050f);
   }

   public static void glUniformMatrix2(int arg0_m897380d8b4af8083, boolean arg1_m897380d8b4af8083, FloatBuffer arg2_m897380d8b4af8083) {
      assertOnRenderThread();
      GlStateManager._glUniformMatrix2(arg0_m897380d8b4af8083, arg1_m897380d8b4af8083, arg2_m897380d8b4af8083);
   }

   public static void setupGuiFlatDiffuseLighting(Vector3f arg0_m852cfc2892262bcd, Vector3f arg1_m852cfc2892262bcd) {
      assertOnRenderThread();
      GlStateManager.setupGuiFlatDiffuseLighting(arg0_m852cfc2892262bcd, arg1_m852cfc2892262bcd);
   }

   public static Matrix4fStack getModelViewStack() {
      assertOnRenderThread();
      return modelViewStack;
   }

   public static void setShaderGlintAlpha(double arg0_mcdfe362565503167) {
      setShaderGlintAlpha((float)arg0_mcdfe362565503167);
   }

   public static void defaultBlendFunc() {
      blendFuncSeparate(
         GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO
      );
   }

   public static ProjectionType getProjectionType() {
      assertOnRenderThread();
      return projectionType;
   }

   public static void enableScissor(int arg0_m4dc33e8082042ceb, int arg1_m4dc33e8082042ceb, int arg2_m4dc33e8082042ceb, int arg3_m4dc33e8082042ceb) {
      GlStateManager._enableScissorTest();
      GlStateManager._scissorBox(arg0_m4dc33e8082042ceb, arg1_m4dc33e8082042ceb, arg2_m4dc33e8082042ceb, arg3_m4dc33e8082042ceb);
   }

   @Nullable
   public static CompiledShaderProgram getShader() {
      assertOnRenderThread();
      return shader;
   }

   private static void pollEvents() {
      pollEventsWaitStart.set(Util.getMillis());
      pollingEvents.set(true);
      GLFW.glfwPollEvents();
      pollingEvents.set(false);
   }

   public static void setShaderColor(float arg0_m1c2ca30012a36399, float arg1_m1c2ca30012a36399, float arg2_m1c2ca30012a36399, float arg3_m1c2ca30012a36399) {
      assertOnRenderThread();
      shaderColor[0] = arg0_m1c2ca30012a36399;
      shaderColor[1] = arg1_m1c2ca30012a36399;
      shaderColor[2] = arg2_m1c2ca30012a36399;
      shaderColor[3] = arg3_m1c2ca30012a36399;
   }

   public static void resetTextureMatrix() {
      assertOnRenderThread();
      textureMatrix.identity();
   }

   public static void setupShaderLights(CompiledShaderProgram arg0_mc9ec1c69a0df200a) {
      assertOnRenderThread();
      if (arg0_mc9ec1c69a0df200a.LIGHT0_DIRECTION != null) {
         arg0_mc9ec1c69a0df200a.LIGHT0_DIRECTION.set(shaderLightDirections[0]);
      }

      if (arg0_mc9ec1c69a0df200a.LIGHT1_DIRECTION != null) {
         arg0_mc9ec1c69a0df200a.LIGHT1_DIRECTION.set(shaderLightDirections[1]);
      }
   }

   public static void teardownOverlayColor() {
      assertOnRenderThread();
      setShaderTexture(1, 0);
   }

   public static Matrix4f getTextureMatrix() {
      assertOnRenderThread();
      return textureMatrix;
   }

   public static void clear(int arg0_m1430561b13855dd5) {
      GlStateManager._clear(arg0_m1430561b13855dd5);
   }

   public static boolean isOnRenderThreadOrInit() {
      return isInInit || isOnRenderThread();
   }

   public static void disablePolygonOffset() {
      assertOnRenderThread();
      GlStateManager._disablePolygonOffset();
   }

   public static void assertOnRenderThread() {
      if (!isOnRenderThread()) {
         throw constructThreadException();
      }
   }

   public static void drawElements(int arg0_mf84771a2bf4e530b, int arg1_mf84771a2bf4e530b, int arg2_mf84771a2bf4e530b) {
      assertOnRenderThread();
      GlStateManager._drawElements(arg0_mf84771a2bf4e530b, arg1_mf84771a2bf4e530b, arg2_mf84771a2bf4e530b, 0L);
   }

   public static void setupGui3DDiffuseLighting(Vector3f arg0_mcf91dd73149debce, Vector3f arg1_mcf91dd73149debce) {
      assertOnRenderThread();
      GlStateManager.setupGui3DDiffuseLighting(arg0_mcf91dd73149debce, arg1_mcf91dd73149debce);
   }

   public static void setShader(CompiledShaderProgram arg0_me6b862af56f9fc8a) {
      assertOnRenderThread();
      shader = arg0_me6b862af56f9fc8a;
   }

   public static void replayQueue() {
      while (!recordingQueue.isEmpty()) {
         com.mojang.blaze3d.pipeline.RenderCall local0_1_m0d5b572dfa117be5 = recordingQueue.poll();
         local0_1_m0d5b572dfa117be5.execute();
      }
   }

   public static Matrix4f getProjectionMatrix() {
      assertOnRenderThread();
      return projectionMatrix;
   }

   public static void clearDepth(double arg0_m0b056d3c018a6e1c) {
      GlStateManager._clearDepth(arg0_m0b056d3c018a6e1c);
   }

   public static void setupDefaultState(int arg0_m9306e98811f859ee, int arg1_m9306e98811f859ee, int arg2_m9306e98811f859ee, int arg3_m9306e98811f859ee) {
      GlStateManager._clearDepth(1.0);
      GlStateManager._enableDepthTest();
      GlStateManager._depthFunc(515);
      projectionMatrix.identity();
      savedProjectionMatrix.identity();
      modelViewStack.clear();
      textureMatrix.identity();
      GlStateManager._viewport(arg0_m9306e98811f859ee, arg1_m9306e98811f859ee, arg2_m9306e98811f859ee, arg3_m9306e98811f859ee);
   }

   public static void glUniformMatrix3(int arg0_mec643e9de1443dfd, boolean arg1_mec643e9de1443dfd, FloatBuffer arg2_mec643e9de1443dfd) {
      assertOnRenderThread();
      GlStateManager._glUniformMatrix3(arg0_mec643e9de1443dfd, arg1_mec643e9de1443dfd, arg2_mec643e9de1443dfd);
   }

   public static void logicOp(GlStateManager.LogicOp arg0_ma45bd32d017f3fc0) {
      assertOnRenderThread();
      GlStateManager._logicOp(arg0_ma45bd32d017f3fc0.value);
   }

   public static void glUniformMatrix4(int arg0_m068f7bb41b16a5af, boolean arg1_m068f7bb41b16a5af, FloatBuffer arg2_m068f7bb41b16a5af) {
      assertOnRenderThread();
      GlStateManager._glUniformMatrix4(arg0_m068f7bb41b16a5af, arg1_m068f7bb41b16a5af, arg2_m068f7bb41b16a5af);
   }

   public static void setShaderFog(FogParameters arg0_mf840d08370f4db85) {
      assertOnRenderThread();
      shaderFog = arg0_mf840d08370f4db85;
   }

   public static FogParameters getShaderFog() {
      assertOnRenderThread();
      return shaderFog;
   }

   public static void clearColor(float arg0_m4077f019a6a9f54b, float arg1_m4077f019a6a9f54b, float arg2_m4077f019a6a9f54b, float arg3_m4077f019a6a9f54b) {
      GlStateManager._clearColor(arg0_m4077f019a6a9f54b, arg1_m4077f019a6a9f54b, arg2_m4077f019a6a9f54b, arg3_m4077f019a6a9f54b);
   }

   public static void finishInitialization() {
      isInInit = false;
      if (!recordingQueue.isEmpty()) {
         replayQueue();
      }

      if (!recordingQueue.isEmpty()) {
         throw new IllegalStateException("Recorded to render queue during initialization");
      }
   }

   public static void disableScissor() {
      GlStateManager._disableScissorTest();
   }

   public static void polygonOffset(float arg0_mbac2ad55930ccf0c, float arg1_mbac2ad55930ccf0c) {
      assertOnRenderThread();
      GlStateManager._polygonOffset(arg0_mbac2ad55930ccf0c, arg1_mbac2ad55930ccf0c);
   }

   public static void stencilMask(int arg0_me2d70d69d707c4af) {
      assertOnRenderThread();
      GlStateManager._stencilMask(arg0_me2d70d69d707c4af);
   }

   public static void enableDepthTest() {
      GlStateManager._enableDepthTest();
   }

   public static void setErrorCallback(GLFWErrorCallbackI arg0_mb432f357582d38c8) {
      GLX._setGlfwErrorCallback(arg0_mb432f357582d38c8);
   }

   public static void disableDepthTest() {
      assertOnRenderThread();
      GlStateManager._disableDepthTest();
   }

   public static void enableBlend() {
      assertOnRenderThread();
      GlStateManager._enableBlend();
   }

   @Nullable
   public static CompiledShaderProgram setShader(ShaderProgram arg0_m849a336411e4a0e5) {
      assertOnRenderThread();
      CompiledShaderProgram local1_1_m849a336411e4a0e5 = sg.ShaderPackManager.selectProgram(arg0_m849a336411e4a0e5);
      if (local1_1_m849a336411e4a0e5 == null) {
         local1_1_m849a336411e4a0e5 = Minecraft.getInstance().getShaderManager().getProgram(arg0_m849a336411e4a0e5);
      }

      shader = local1_1_m849a336411e4a0e5;
      return local1_1_m849a336411e4a0e5;
   }

   public static void backupProjectionMatrix() {
      assertOnRenderThread();
      savedProjectionMatrix = projectionMatrix;
      savedProjectionType = projectionType;
   }

   public static int maxSupportedTextureSize() {
      if (MAX_SUPPORTED_TEXTURE_SIZE == -1) {
         assertOnRenderThreadOrInit();
         int local0_0_m9c301557ad1a82aa = GlStateManager._getInteger(3379);

         for (int local1_1_m9c301557ad1a82aa = Math.max(32768, local0_0_m9c301557ad1a82aa);
            local1_1_m9c301557ad1a82aa >= 1024;
            local1_1_m9c301557ad1a82aa >>= 1
         ) {
            GlStateManager._texImage2D(32868, 0, 6408, local1_1_m9c301557ad1a82aa, local1_1_m9c301557ad1a82aa, 0, 6408, 5121, null);
            int local2_2_m9c301557ad1a82aa = GlStateManager._getTexLevelParameter(32868, 0, 4096);
            if (local2_2_m9c301557ad1a82aa != 0) {
               MAX_SUPPORTED_TEXTURE_SIZE = local1_1_m9c301557ad1a82aa;
               return local1_1_m9c301557ad1a82aa;
            }
         }

         MAX_SUPPORTED_TEXTURE_SIZE = Math.max(local0_0_m9c301557ad1a82aa, 1024);
         LOGGER.info("Failed to determine maximum texture size by probing, trying GL_MAX_TEXTURE_SIZE = {}", MAX_SUPPORTED_TEXTURE_SIZE);
      }

      return MAX_SUPPORTED_TEXTURE_SIZE;
   }

   public static void disableColorLogicOp() {
      assertOnRenderThread();
      GlStateManager._disableColorLogicOp();
   }

   public static RenderSystem.AutoStorageIndexBuffer getSequentialBuffer(VertexFormat.Mode arg0_mbf48b20212742f64) {
      assertOnRenderThread();

      return switch (arg0_mbf48b20212742f64) {
         case QUADS -> sharedSequentialQuad;
         case LINES -> sharedSequentialLines;
         default -> sharedSequential;
      };
   }

   public static void enableCull() {
      assertOnRenderThread();
      GlStateManager._enableCull();
   }

   public static void blendFuncSeparate(
      GlStateManager.SourceFactor arg0_mc8025c4647dbb0d3,
      GlStateManager.DestFactor arg1_mc8025c4647dbb0d3,
      GlStateManager.SourceFactor arg2_mc8025c4647dbb0d3,
      GlStateManager.DestFactor arg3_mc8025c4647dbb0d3
   ) {
      assertOnRenderThread();
      GlStateManager._blendFuncSeparate(arg0_mc8025c4647dbb0d3.value, arg1_mc8025c4647dbb0d3.value, arg2_mc8025c4647dbb0d3.value, arg3_mc8025c4647dbb0d3.value);
   }

   public static void blendFunc(int arg0_m429ec5c1c195a00d, int arg1_m429ec5c1c195a00d) {
      assertOnRenderThread();
      GlStateManager._blendFunc(arg0_m429ec5c1c195a00d, arg1_m429ec5c1c195a00d);
   }

   public static void setupOverlayColor(int arg0_m3b3c201a9485eee4, int arg1_m3b3c201a9485eee4) {
      assertOnRenderThread();
      setShaderTexture(1, arg0_m3b3c201a9485eee4);
   }

   public static void pixelStore(int arg0_m7aaedd9a5f300c64, int arg1_m7aaedd9a5f300c64) {
      GlStateManager._pixelStore(arg0_m7aaedd9a5f300c64, arg1_m7aaedd9a5f300c64);
   }

   public static float getShaderGameTime() {
      assertOnRenderThread();
      return shaderGameTime;
   }

   public static float[] getShaderColor() {
      assertOnRenderThread();
      return shaderColor;
   }

   public static void setShaderGlintAlpha(float arg0_m46a598ef49a59004) {
      assertOnRenderThread();
      shaderGlintAlpha = arg0_m46a598ef49a59004;
   }

   public static void restoreProjectionMatrix() {
      assertOnRenderThread();
      projectionMatrix = savedProjectionMatrix;
      projectionType = savedProjectionType;
   }

   public static void initRenderThread() {
      if (renderThread != null) {
         throw new IllegalStateException("Could not initialize render thread");
      }

      renderThread = Thread.currentThread();
   }

   public static void glUniform1(int arg0_m99857e14200b574d, FloatBuffer arg1_m99857e14200b574d) {
      assertOnRenderThread();
      GlStateManager._glUniform1(arg0_m99857e14200b574d, arg1_m99857e14200b574d);
   }

   public static int getShaderTexture(int arg0_m60feebb76b5167ee) {
      assertOnRenderThread();
      return arg0_m60feebb76b5167ee >= 0 && arg0_m60feebb76b5167ee < shaderTextures.length ? shaderTextures[arg0_m60feebb76b5167ee] : 0;
   }

   public static void enablePolygonOffset() {
      assertOnRenderThread();
      GlStateManager._enablePolygonOffset();
   }

   public static void glUniform2(int arg0_m15d1bf3e4446d7fc, IntBuffer arg1_m15d1bf3e4446d7fc) {
      assertOnRenderThread();
      GlStateManager._glUniform2(arg0_m15d1bf3e4446d7fc, arg1_m15d1bf3e4446d7fc);
   }

   public static void setShaderLights(Vector3f arg0_mb95117c78f7d797a, Vector3f arg1_mb95117c78f7d797a) {
      assertOnRenderThread();
      shaderLightDirections[0] = arg0_mb95117c78f7d797a;
      shaderLightDirections[1] = arg1_mb95117c78f7d797a;
   }

   public static boolean isOnRenderThread() {
      return Thread.currentThread() == renderThread;
   }

   public static void getString(int arg0_m6bf2d14cb01cf954, Consumer<String> arg1_m6bf2d14cb01cf954) {
      assertOnRenderThread();
      arg1_m6bf2d14cb01cf954.accept(GlStateManager._getString(arg0_m6bf2d14cb01cf954));
   }

   public static void setProjectionMatrix(Matrix4f arg0_m3922c507cc7c0927, ProjectionType arg1_m3922c507cc7c0927) {
      assertOnRenderThread();
      projectionMatrix = new Matrix4f(arg0_m3922c507cc7c0927);
      projectionType = arg1_m3922c507cc7c0927;
   }

   public static void glUniform1(int arg0_mf669437d921c1e25, IntBuffer arg1_mf669437d921c1e25) {
      assertOnRenderThread();
      GlStateManager._glUniform1(arg0_mf669437d921c1e25, arg1_mf669437d921c1e25);
   }

   public static void depthMask(boolean arg0_maac7457ce31a8329) {
      assertOnRenderThread();
      GlStateManager._depthMask(arg0_maac7457ce31a8329);
   }

   public static void texParameter(int arg0_m9aca00f3e3b6122a, int arg1_m9aca00f3e3b6122a, int arg2_m9aca00f3e3b6122a) {
      GlStateManager._texParameter(arg0_m9aca00f3e3b6122a, arg1_m9aca00f3e3b6122a, arg2_m9aca00f3e3b6122a);
   }

   public static void colorMask(boolean arg0_m11fedc562edbfdc4, boolean arg1_m11fedc562edbfdc4, boolean arg2_m11fedc562edbfdc4, boolean arg3_m11fedc562edbfdc4) {
      assertOnRenderThread();
      GlStateManager._colorMask(arg0_m11fedc562edbfdc4, arg1_m11fedc562edbfdc4, arg2_m11fedc562edbfdc4, arg3_m11fedc562edbfdc4);
   }

   public static void polygonMode(int arg0_m622c22e93b585371, int arg1_m622c22e93b585371) {
      assertOnRenderThread();
      GlStateManager._polygonMode(arg0_m622c22e93b585371, arg1_m622c22e93b585371);
   }

   @OnlyIn(Dist.CLIENT)
   public static final class AutoStorageIndexBuffer {
      private final int vertexStride;
      private final int indexStride;
      private final RenderSystem.AutoStorageIndexBuffer.IndexGenerator generator;
      @Nullable
      private GpuBuffer buffer;
      private VertexFormat.IndexType type = VertexFormat.IndexType.SHORT;
      private int indexCount;

      public boolean hasStorage(int arg0_m5ae36e72a84fb22f) {
         return arg0_m5ae36e72a84fb22f <= this.indexCount;
      }

      public VertexFormat.IndexType type() {
         return this.type;
      }

      private it.unimi.dsi.fastutil.ints.IntConsumer intConsumer(ByteBuffer arg0_m0777f597002380f4) {
         switch (this.type) {
            case SHORT:
               return arg1_m4901eac5bb5beb84 -> arg0_m0777f597002380f4.putShort((short)arg1_m4901eac5bb5beb84);
            case INT:
            default:
               return arg0_m0777f597002380f4::putInt;
         }
      }

      AutoStorageIndexBuffer(int arg0_m94ea34475f1cc22c, int arg1_m94ea34475f1cc22c, RenderSystem.AutoStorageIndexBuffer.IndexGenerator arg2_m94ea34475f1cc22c) {
         this.vertexStride = arg0_m94ea34475f1cc22c;
         this.indexStride = arg1_m94ea34475f1cc22c;
         this.generator = arg2_m94ea34475f1cc22c;
      }

      public void bind(int arg0_me96219a9c52fcd4d) {
         if (this.buffer == null) {
            this.buffer = new GpuBuffer(BufferType.INDICES, BufferUsage.DYNAMIC_WRITE, 0);
         }

         this.buffer.bind();
         this.ensureStorage(arg0_me96219a9c52fcd4d);
      }

      private void ensureStorage(int arg0_m77b24590db2772d0) {
         if (!this.hasStorage(arg0_m77b24590db2772d0)) {
            arg0_m77b24590db2772d0 = Mth.roundToward(arg0_m77b24590db2772d0 * 2, this.indexStride);
            RenderSystem.LOGGER.debug("Growing IndexBuffer: Old limit {}, new limit {}.", this.indexCount, arg0_m77b24590db2772d0);
            int local2_1_m77b24590db2772d0 = arg0_m77b24590db2772d0 / this.indexStride;
            int local3_2_m77b24590db2772d0 = local2_1_m77b24590db2772d0 * this.vertexStride;
            VertexFormat.IndexType local4_3_m77b24590db2772d0 = VertexFormat.IndexType.least(local3_2_m77b24590db2772d0);
            int local5_4_m77b24590db2772d0 = Mth.roundToward(arg0_m77b24590db2772d0 * local4_3_m77b24590db2772d0.bytes, 4);
            ByteBuffer local6_5_m77b24590db2772d0 = MemoryUtil.memAlloc(local5_4_m77b24590db2772d0);

            try {
               this.type = local4_3_m77b24590db2772d0;
               it.unimi.dsi.fastutil.ints.IntConsumer local7_6_m77b24590db2772d0 = this.intConsumer(local6_5_m77b24590db2772d0);

               for (int local8_7_m77b24590db2772d0 = 0; local8_7_m77b24590db2772d0 < arg0_m77b24590db2772d0; local8_7_m77b24590db2772d0 += this.indexStride) {
                  this.generator.accept(local7_6_m77b24590db2772d0, local8_7_m77b24590db2772d0 * this.vertexStride / this.indexStride);
               }

               local6_5_m77b24590db2772d0.flip();
               this.buffer.resize(local5_4_m77b24590db2772d0);
               this.buffer.write(local6_5_m77b24590db2772d0, 0);
            } finally {
               MemoryUtil.memFree(local6_5_m77b24590db2772d0);
            }

            this.indexCount = arg0_m77b24590db2772d0;
         }
      }

      @OnlyIn(Dist.CLIENT)
      interface IndexGenerator {
         void accept(it.unimi.dsi.fastutil.ints.IntConsumer var1, int var2);
      }
   }
}
