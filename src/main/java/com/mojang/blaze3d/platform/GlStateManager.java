package com.mojang.blaze3d.platform;

import com.google.common.base.Charsets;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.jtracy.Plot;
import com.mojang.jtracy.TracyClient;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.function.Consumer;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.PointerBuffer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL20C;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL32;
import org.lwjgl.opengl.GL32C;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import com.mojang.blaze3d.DontObfuscate;

@OnlyIn(Dist.CLIENT)
@com.mojang.blaze3d.DontObfuscate
public class GlStateManager {
   private static final boolean ON_LINUX = Util.getPlatform() == Util.OS.LINUX;
   private static final Plot PLOT_TEXTURES = TracyClient.createPlot("GPU Textures");
   private static int numTextures = 0;
   private static final Plot PLOT_BUFFERS = TracyClient.createPlot("GPU Buffers");
   private static int numBuffers = 0;
   public static final int TEXTURE_COUNT = 12;
   private static final GlStateManager.BlendState BLEND = new GlStateManager.BlendState();
   private static final GlStateManager.DepthState DEPTH = new GlStateManager.DepthState();
   private static final GlStateManager.CullState CULL = new GlStateManager.CullState();
   private static final GlStateManager.PolygonOffsetState POLY_OFFSET = new GlStateManager.PolygonOffsetState();
   private static final GlStateManager.ColorLogicState COLOR_LOGIC = new GlStateManager.ColorLogicState();
   private static final GlStateManager.StencilState STENCIL = new GlStateManager.StencilState();
   private static final GlStateManager.ScissorState SCISSOR = new GlStateManager.ScissorState();
   private static final GlStateManager.FramebufferState READ_FRAMEBUFFER = new GlStateManager.FramebufferState();
   private static final GlStateManager.FramebufferState DRAW_FRAMEBUFFER = new GlStateManager.FramebufferState();
   private static int activeTexture;
   private static final GlStateManager.TextureState[] TEXTURES = IntStream.range(0, 12)
      .mapToObj(arg0_ma639090fae101bae -> new GlStateManager.TextureState())
      .toArray(GlStateManager.TextureState[]::new);
   private static final GlStateManager.ColorMask COLOR_MASK = new GlStateManager.ColorMask();
   private static boolean cullDisabledAndLocked;

   public static void _enableCull() {
      RenderSystem.assertOnRenderThread();
      if (!cullDisabledAndLocked) {
         CULL.enable.enable();
      }
   }

   public static int glCreateShader(int arg0_me2ce687cfa2bc272) {
      RenderSystem.assertOnRenderThread();
      return GL20.glCreateShader(arg0_me2ce687cfa2bc272);
   }

   public static void _clearStencil(int arg0_mb17463cd6b390d0a) {
      RenderSystem.assertOnRenderThread();
      GL11.glClearStencil(arg0_mb17463cd6b390d0a);
   }

   public static void upload(
      int arg0_m1d6ba240175eb7e6,
      int arg1_m1d6ba240175eb7e6,
      int arg2_m1d6ba240175eb7e6,
      int arg3_m1d6ba240175eb7e6,
      int arg4_m1d6ba240175eb7e6,
      NativeImage.Format arg5_m1d6ba240175eb7e6,
      IntBuffer arg6_m1d6ba240175eb7e6,
      Consumer<IntBuffer> arg7_m1d6ba240175eb7e6
   ) {
      if (!RenderSystem.isOnRenderThreadOrInit()) {
         RenderSystem.recordRenderCall(
            () -> _upload(
               arg0_m1d6ba240175eb7e6,
               arg1_m1d6ba240175eb7e6,
               arg2_m1d6ba240175eb7e6,
               arg3_m1d6ba240175eb7e6,
               arg4_m1d6ba240175eb7e6,
               arg5_m1d6ba240175eb7e6,
               arg6_m1d6ba240175eb7e6,
               arg7_m1d6ba240175eb7e6
            )
         );
      } else {
         _upload(
            arg0_m1d6ba240175eb7e6,
            arg1_m1d6ba240175eb7e6,
            arg2_m1d6ba240175eb7e6,
            arg3_m1d6ba240175eb7e6,
            arg4_m1d6ba240175eb7e6,
            arg5_m1d6ba240175eb7e6,
            arg6_m1d6ba240175eb7e6,
            arg7_m1d6ba240175eb7e6
         );
      }
   }

   public static int _getError() {
      RenderSystem.assertOnRenderThread();
      return GL11.glGetError();
   }

   public static void _glUniformMatrix2(int arg0_m34d0de78073920e0, boolean arg1_m34d0de78073920e0, FloatBuffer arg2_m34d0de78073920e0) {
      RenderSystem.assertOnRenderThread();
      GL20.glUniformMatrix2fv(arg0_m34d0de78073920e0, arg1_m34d0de78073920e0, arg2_m34d0de78073920e0);
   }

   @Nullable
   public static ByteBuffer _glMapBufferRange(int arg0_mb76926fbc40ed78a, int arg1_mb76926fbc40ed78a, int arg2_mb76926fbc40ed78a, int arg3_mb76926fbc40ed78a) {
      RenderSystem.assertOnRenderThreadOrInit();
      return GL30.glMapBufferRange(arg0_mb76926fbc40ed78a, arg1_mb76926fbc40ed78a, arg2_mb76926fbc40ed78a, arg3_mb76926fbc40ed78a);
   }

   public static void _glDeleteVertexArrays(int arg0_mf020e61c1d16a8f5) {
      RenderSystem.assertOnRenderThread();
      GL30.glDeleteVertexArrays(arg0_mf020e61c1d16a8f5);
   }

   public static void _viewport(int arg0_mbddb1a562c8ec052, int arg1_mbddb1a562c8ec052, int arg2_mbddb1a562c8ec052, int arg3_mbddb1a562c8ec052) {
      RenderSystem.assertOnRenderThreadOrInit();
      GlStateManager.Viewport.INSTANCE.x = arg0_mbddb1a562c8ec052;
      GlStateManager.Viewport.INSTANCE.y = arg1_mbddb1a562c8ec052;
      GlStateManager.Viewport.INSTANCE.width = arg2_mbddb1a562c8ec052;
      GlStateManager.Viewport.INSTANCE.height = arg3_mbddb1a562c8ec052;
      GL11.glViewport(arg0_mbddb1a562c8ec052, arg1_mbddb1a562c8ec052, arg2_mbddb1a562c8ec052, arg3_mbddb1a562c8ec052);
   }

   public static int glGenRenderbuffers() {
      RenderSystem.assertOnRenderThreadOrInit();
      return GL30.glGenRenderbuffers();
   }

   public static String glGetShaderInfoLog(int arg0_mb80c2937890b42cf, int arg1_mb80c2937890b42cf) {
      RenderSystem.assertOnRenderThread();
      return GL20.glGetShaderInfoLog(arg0_mb80c2937890b42cf, arg1_mb80c2937890b42cf);
   }

   public static void _stencilMask(int arg0_m362877eb8c291337) {
      RenderSystem.assertOnRenderThread();
      if (arg0_m362877eb8c291337 != STENCIL.mask) {
         STENCIL.mask = arg0_m362877eb8c291337;
         GL11.glStencilMask(arg0_m362877eb8c291337);
      }
   }

   public static void _disablePolygonOffset() {
      RenderSystem.assertOnRenderThread();
      POLY_OFFSET.fill.disable();
   }

   public static void setCullDisabledAndLocked(boolean arg0_m4c368841b586aa08) {
      cullDisabledAndLocked = false;
      if (arg0_m4c368841b586aa08) {
         _disableCull();
         cullDisabledAndLocked = true;
      } else {
         _enableCull();
      }
   }

   public static void _blendFunc(int arg0_m71ad4512721b9433, int arg1_m71ad4512721b9433) {
      RenderSystem.assertOnRenderThread();
      if (arg0_m71ad4512721b9433 != BLEND.srcRgb || arg1_m71ad4512721b9433 != BLEND.dstRgb) {
         BLEND.srcRgb = arg0_m71ad4512721b9433;
         BLEND.dstRgb = arg1_m71ad4512721b9433;
         GL11.glBlendFunc(arg0_m71ad4512721b9433, arg1_m71ad4512721b9433);
      }
   }

   public static void _drawElements(int arg0_m49738932e355f5ed, int arg1_m49738932e355f5ed, int arg2_m49738932e355f5ed, long arg3_m49738932e355f5ed) {
      RenderSystem.assertOnRenderThread();
      GL11.glDrawElements(arg0_m49738932e355f5ed, arg1_m49738932e355f5ed, arg2_m49738932e355f5ed, arg3_m49738932e355f5ed);
   }

   public static void _polygonOffset(float arg0_mf3781678f0da6480, float arg1_mf3781678f0da6480) {
      RenderSystem.assertOnRenderThread();
      if (arg0_mf3781678f0da6480 != POLY_OFFSET.factor || arg1_mf3781678f0da6480 != POLY_OFFSET.units) {
         POLY_OFFSET.factor = arg0_mf3781678f0da6480;
         POLY_OFFSET.units = arg1_mf3781678f0da6480;
         GL11.glPolygonOffset(arg0_mf3781678f0da6480, arg1_mf3781678f0da6480);
      }
   }

   public static void _depthMask(boolean arg0_m5ea5c61a40d27bd3) {
      RenderSystem.assertOnRenderThread();
      if (arg0_m5ea5c61a40d27bd3 != DEPTH.mask) {
         DEPTH.mask = arg0_m5ea5c61a40d27bd3;
         GL11.glDepthMask(arg0_m5ea5c61a40d27bd3);
      }
   }

   public static void glLinkProgram(int arg0_madd89a4d030e94f9) {
      RenderSystem.assertOnRenderThread();
      GL20.glLinkProgram(arg0_madd89a4d030e94f9);
   }

   public static int _glGetAttribLocation(int arg0_mcc325eedf978eefa, CharSequence arg1_mcc325eedf978eefa) {
      RenderSystem.assertOnRenderThread();
      return GL20.glGetAttribLocation(arg0_mcc325eedf978eefa, arg1_mcc325eedf978eefa);
   }

   public static void _enableBlend() {
      RenderSystem.assertOnRenderThread();
      BLEND.mode.enable();
   }

   public static void glDeleteProgram(int arg0_ma147d319ea7db4a8) {
      RenderSystem.assertOnRenderThread();
      GL20.glDeleteProgram(arg0_ma147d319ea7db4a8);
   }

   public static void _glUnmapBuffer(int arg0_m8345865015ccce72) {
      RenderSystem.assertOnRenderThreadOrInit();
      GL15.glUnmapBuffer(arg0_m8345865015ccce72);
   }

   public static void _enableScissorTest() {
      RenderSystem.assertOnRenderThreadOrInit();
      SCISSOR.mode.enable();
   }

   public static void _depthFunc(int arg0_m756c19d8dbeff7fd) {
      RenderSystem.assertOnRenderThreadOrInit();
      if (arg0_m756c19d8dbeff7fd != DEPTH.func) {
         DEPTH.func = arg0_m756c19d8dbeff7fd;
         GL11.glDepthFunc(arg0_m756c19d8dbeff7fd);
      }
   }

   public static void _stencilFunc(int arg0_m23594c927219af65, int arg1_m23594c927219af65, int arg2_m23594c927219af65) {
      RenderSystem.assertOnRenderThread();
      if (arg0_m23594c927219af65 != STENCIL.func.func || arg0_m23594c927219af65 != STENCIL.func.ref || arg0_m23594c927219af65 != STENCIL.func.mask) {
         STENCIL.func.func = arg0_m23594c927219af65;
         STENCIL.func.ref = arg1_m23594c927219af65;
         STENCIL.func.mask = arg2_m23594c927219af65;
         GL11.glStencilFunc(arg0_m23594c927219af65, arg1_m23594c927219af65, arg2_m23594c927219af65);
      }
   }

   public static void _glDeleteFramebuffers(int arg0_mca4f3fc4eb03e414) {
      RenderSystem.assertOnRenderThreadOrInit();
      GL30.glDeleteFramebuffers(arg0_mca4f3fc4eb03e414);
   }

   public static void _vertexAttribPointer(
      int arg0_m7f984f8a1825243e,
      int arg1_m7f984f8a1825243e,
      int arg2_m7f984f8a1825243e,
      boolean arg3_m7f984f8a1825243e,
      int arg4_m7f984f8a1825243e,
      long arg5_m7f984f8a1825243e
   ) {
      RenderSystem.assertOnRenderThread();
      GL20.glVertexAttribPointer(
         arg0_m7f984f8a1825243e, arg1_m7f984f8a1825243e, arg2_m7f984f8a1825243e, arg3_m7f984f8a1825243e, arg4_m7f984f8a1825243e, arg5_m7f984f8a1825243e
      );
   }

   public static void _glDeleteSync(long arg0_mcaf169b49f26e660) {
      RenderSystem.assertOnRenderThreadOrInit();
      GL32.glDeleteSync(arg0_mcaf169b49f26e660);
   }

   public static void _logicOp(int arg0_m5fdca3f0451d84d0) {
      RenderSystem.assertOnRenderThread();
      if (arg0_m5fdca3f0451d84d0 != COLOR_LOGIC.op) {
         COLOR_LOGIC.op = arg0_m5fdca3f0451d84d0;
         GL11.glLogicOp(arg0_m5fdca3f0451d84d0);
      }
   }

   public static void _disableVertexAttribArray(int arg0_m35048fb3de4554f2) {
      RenderSystem.assertOnRenderThread();
      GL20.glDisableVertexAttribArray(arg0_m35048fb3de4554f2);
   }

   public static void _glRenderbufferStorage(int arg0_m8eb73c6f0b72efbb, int arg1_m8eb73c6f0b72efbb, int arg2_m8eb73c6f0b72efbb, int arg3_m8eb73c6f0b72efbb) {
      RenderSystem.assertOnRenderThreadOrInit();
      GL30.glRenderbufferStorage(arg0_m8eb73c6f0b72efbb, arg1_m8eb73c6f0b72efbb, arg2_m8eb73c6f0b72efbb, arg3_m8eb73c6f0b72efbb);
   }

   public static void _enableDepthTest() {
      RenderSystem.assertOnRenderThreadOrInit();
      DEPTH.mode.enable();
   }

   public static void _glBufferData(int arg0_m4dbe38a08788de5f, ByteBuffer arg1_m4dbe38a08788de5f, int arg2_m4dbe38a08788de5f) {
      RenderSystem.assertOnRenderThreadOrInit();
      GL15.glBufferData(arg0_m4dbe38a08788de5f, arg1_m4dbe38a08788de5f, arg2_m4dbe38a08788de5f);
   }

   public static void _disableScissorTest() {
      RenderSystem.assertOnRenderThreadOrInit();
      SCISSOR.mode.disable();
   }

   public static void _enableColorLogicOp() {
      RenderSystem.assertOnRenderThread();
      COLOR_LOGIC.enable.enable();
   }

   public static void _enableVertexAttribArray(int arg0_m2b67bb5fff052900) {
      RenderSystem.assertOnRenderThread();
      GL20.glEnableVertexAttribArray(arg0_m2b67bb5fff052900);
   }

   public static void _glDeleteRenderbuffers(int arg0_m1a33de850785fa3f) {
      RenderSystem.assertOnRenderThreadOrInit();
      GL30.glDeleteRenderbuffers(arg0_m1a33de850785fa3f);
   }

   public static void _glBindFramebuffer(int arg0_m8d07c654517b75f1, int arg1_m8d07c654517b75f1) {
      RenderSystem.assertOnRenderThreadOrInit();

      boolean local2_6_m8d07c654517b75f1 = switch (arg0_m8d07c654517b75f1) {
         case 36008 -> READ_FRAMEBUFFER.update(arg1_m8d07c654517b75f1);
         case 36009 -> DRAW_FRAMEBUFFER.update(arg1_m8d07c654517b75f1);
         case 36160 -> READ_FRAMEBUFFER.update(arg1_m8d07c654517b75f1) | DRAW_FRAMEBUFFER.update(arg1_m8d07c654517b75f1);
         default -> true;
      };
      if (local2_6_m8d07c654517b75f1) {
         GL30.glBindFramebuffer(arg0_m8d07c654517b75f1, arg1_m8d07c654517b75f1);
      }
   }

   public static void glBlendFuncSeparate(int arg0_mee212abb1eae9c1f, int arg1_mee212abb1eae9c1f, int arg2_mee212abb1eae9c1f, int arg3_mee212abb1eae9c1f) {
      RenderSystem.assertOnRenderThread();
      GL14.glBlendFuncSeparate(arg0_mee212abb1eae9c1f, arg1_mee212abb1eae9c1f, arg2_mee212abb1eae9c1f, arg3_mee212abb1eae9c1f);
   }

   public static void glCompileShader(int arg0_m60ba3e9c66b83965) {
      RenderSystem.assertOnRenderThread();
      GL20.glCompileShader(arg0_m60ba3e9c66b83965);
   }

   public static int glCreateProgram() {
      RenderSystem.assertOnRenderThread();
      return GL20.glCreateProgram();
   }

   public static void _stencilOp(int arg0_mee066500cf1f57eb, int arg1_mee066500cf1f57eb, int arg2_mee066500cf1f57eb) {
      RenderSystem.assertOnRenderThread();
      if (arg0_mee066500cf1f57eb != STENCIL.fail || arg1_mee066500cf1f57eb != STENCIL.zfail || arg2_mee066500cf1f57eb != STENCIL.zpass) {
         STENCIL.fail = arg0_mee066500cf1f57eb;
         STENCIL.zfail = arg1_mee066500cf1f57eb;
         STENCIL.zpass = arg2_mee066500cf1f57eb;
         GL11.glStencilOp(arg0_mee066500cf1f57eb, arg1_mee066500cf1f57eb, arg2_mee066500cf1f57eb);
      }
   }

   public static void glActiveTexture(int arg0_m506bd4db15ebcdcd) {
      RenderSystem.assertOnRenderThread();
      GL13.glActiveTexture(arg0_m506bd4db15ebcdcd);
   }

   public static void _scissorBox(int arg0_m849880d212f6f41a, int arg1_m849880d212f6f41a, int arg2_m849880d212f6f41a, int arg3_m849880d212f6f41a) {
      RenderSystem.assertOnRenderThreadOrInit();
      GL20.glScissor(arg0_m849880d212f6f41a, arg1_m849880d212f6f41a, arg2_m849880d212f6f41a, arg3_m849880d212f6f41a);
   }

   public static void _genTextures(int[] arg0_m80d2e43fe0650a27) {
      RenderSystem.assertOnRenderThreadOrInit();
      numTextures += arg0_m80d2e43fe0650a27.length;
      PLOT_TEXTURES.setValue(numTextures);
      GL11.glGenTextures(arg0_m80d2e43fe0650a27);
   }

   public static void _pixelStore(int arg0_mef7ce11f954af120, int arg1_mef7ce11f954af120) {
      RenderSystem.assertOnRenderThreadOrInit();
      GL11.glPixelStorei(arg0_mef7ce11f954af120, arg1_mef7ce11f954af120);
   }

   public static void _glBlitFrameBuffer(
      int arg0_mddbff50833a1537f,
      int arg1_mddbff50833a1537f,
      int arg2_mddbff50833a1537f,
      int arg3_mddbff50833a1537f,
      int arg4_mddbff50833a1537f,
      int arg5_mddbff50833a1537f,
      int arg6_mddbff50833a1537f,
      int arg7_mddbff50833a1537f,
      int arg8_mddbff50833a1537f,
      int arg9_mddbff50833a1537f
   ) {
      RenderSystem.assertOnRenderThreadOrInit();
      GL30.glBlitFramebuffer(
         arg0_mddbff50833a1537f,
         arg1_mddbff50833a1537f,
         arg2_mddbff50833a1537f,
         arg3_mddbff50833a1537f,
         arg4_mddbff50833a1537f,
         arg5_mddbff50833a1537f,
         arg6_mddbff50833a1537f,
         arg7_mddbff50833a1537f,
         arg8_mddbff50833a1537f,
         arg9_mddbff50833a1537f
      );
   }

   public static void _glUniform2(int arg0_me7893c65da58f80b, IntBuffer arg1_me7893c65da58f80b) {
      RenderSystem.assertOnRenderThread();
      GL20.glUniform2iv(arg0_me7893c65da58f80b, arg1_me7893c65da58f80b);
   }

   public static int getBoundFramebuffer() {
      RenderSystem.assertOnRenderThread();
      return _getInteger(36006);
   }

   public static void _disableBlend() {
      RenderSystem.assertOnRenderThread();
      BLEND.mode.disable();
   }

   public static void _polygonMode(int arg0_ma7cc3be103613d7a, int arg1_ma7cc3be103613d7a) {
      RenderSystem.assertOnRenderThread();
      GL11.glPolygonMode(arg0_ma7cc3be103613d7a, arg1_ma7cc3be103613d7a);
   }

   private static void _upload(
      int arg0_m688f19cd1a86896b,
      int arg1_m688f19cd1a86896b,
      int arg2_m688f19cd1a86896b,
      int arg3_m688f19cd1a86896b,
      int arg4_m688f19cd1a86896b,
      NativeImage.Format arg5_m688f19cd1a86896b,
      IntBuffer arg6_m688f19cd1a86896b,
      Consumer<IntBuffer> arg7_m688f19cd1a86896b
   ) {
      try {
         RenderSystem.assertOnRenderThreadOrInit();
         _pixelStore(3314, arg3_m688f19cd1a86896b);
         _pixelStore(3316, 0);
         _pixelStore(3315, 0);
         arg5_m688f19cd1a86896b.setUnpackPixelStoreState();
         GL11.glTexSubImage2D(
            3553,
            arg0_m688f19cd1a86896b,
            arg1_m688f19cd1a86896b,
            arg2_m688f19cd1a86896b,
            arg3_m688f19cd1a86896b,
            arg4_m688f19cd1a86896b,
            arg5_m688f19cd1a86896b.glFormat(),
            5121,
            arg6_m688f19cd1a86896b
         );
      } finally {
         arg7_m688f19cd1a86896b.accept(arg6_m688f19cd1a86896b);
      }
   }

   public static void _glUniform4(int arg0_m6fa74d3491f2d3b8, IntBuffer arg1_m6fa74d3491f2d3b8) {
      RenderSystem.assertOnRenderThread();
      GL20.glUniform4iv(arg0_m6fa74d3491f2d3b8, arg1_m6fa74d3491f2d3b8);
   }

   public static int glGenFramebuffers() {
      RenderSystem.assertOnRenderThreadOrInit();
      return GL30.glGenFramebuffers();
   }

   public static int _genTexture() {
      RenderSystem.assertOnRenderThreadOrInit();
      numTextures++;
      PLOT_TEXTURES.setValue(numTextures);
      return GL11.glGenTextures();
   }

   public static int _glGenVertexArrays() {
      RenderSystem.assertOnRenderThreadOrInit();
      return GL30.glGenVertexArrays();
   }

   public static void _colorMask(boolean arg0_m35327df3016166a3, boolean arg1_m35327df3016166a3, boolean arg2_m35327df3016166a3, boolean arg3_m35327df3016166a3) {
      RenderSystem.assertOnRenderThread();
      if (arg0_m35327df3016166a3 != COLOR_MASK.red
         || arg1_m35327df3016166a3 != COLOR_MASK.green
         || arg2_m35327df3016166a3 != COLOR_MASK.blue
         || arg3_m35327df3016166a3 != COLOR_MASK.alpha) {
         COLOR_MASK.red = arg0_m35327df3016166a3;
         COLOR_MASK.green = arg1_m35327df3016166a3;
         COLOR_MASK.blue = arg2_m35327df3016166a3;
         COLOR_MASK.alpha = arg3_m35327df3016166a3;
         GL11.glColorMask(arg0_m35327df3016166a3, arg1_m35327df3016166a3, arg2_m35327df3016166a3, arg3_m35327df3016166a3);
      }
   }

   public static void setupGui3DDiffuseLighting(Vector3f arg0_m4d9f4a393c4602ce, Vector3f arg1_m4d9f4a393c4602ce) {
      RenderSystem.assertOnRenderThread();
      Matrix4f local2_1_m4d9f4a393c4602ce = new Matrix4f()
         .scaling(1.0F, -1.0F, 1.0F)
         .rotateYXZ(1.0821041F, 3.2375858F, 0.0F)
         .rotateYXZ((float) (-Math.PI / 8), (float) (Math.PI * 3.0 / 4.0), 0.0F);
      setupLevelDiffuseLighting(arg0_m4d9f4a393c4602ce, arg1_m4d9f4a393c4602ce, local2_1_m4d9f4a393c4602ce);
   }

   public static void _texSubImage2D(
      int arg0_m84c12cdfaeae97dd,
      int arg1_m84c12cdfaeae97dd,
      int arg2_m84c12cdfaeae97dd,
      int arg3_m84c12cdfaeae97dd,
      int arg4_m84c12cdfaeae97dd,
      int arg5_m84c12cdfaeae97dd,
      int arg6_m84c12cdfaeae97dd,
      int arg7_m84c12cdfaeae97dd,
      long arg8_m84c12cdfaeae97dd
   ) {
      RenderSystem.assertOnRenderThreadOrInit();
      GL11.glTexSubImage2D(
         arg0_m84c12cdfaeae97dd,
         arg1_m84c12cdfaeae97dd,
         arg2_m84c12cdfaeae97dd,
         arg3_m84c12cdfaeae97dd,
         arg4_m84c12cdfaeae97dd,
         arg5_m84c12cdfaeae97dd,
         arg6_m84c12cdfaeae97dd,
         arg7_m84c12cdfaeae97dd,
         arg8_m84c12cdfaeae97dd
      );
   }

   public static void _enablePolygonOffset() {
      RenderSystem.assertOnRenderThread();
      POLY_OFFSET.fill.enable();
   }

   @Nullable
   public static ByteBuffer _glMapBuffer(int arg0_md63ac10c2dfce631, int arg1_md63ac10c2dfce631) {
      RenderSystem.assertOnRenderThreadOrInit();
      return GL15.glMapBuffer(arg0_md63ac10c2dfce631, arg1_md63ac10c2dfce631);
   }

   public static void _glUniform3(int arg0_mea344bee9689ec03, FloatBuffer arg1_mea344bee9689ec03) {
      RenderSystem.assertOnRenderThread();
      GL20.glUniform3fv(arg0_mea344bee9689ec03, arg1_mea344bee9689ec03);
   }

   public static void glShaderSource(int arg0_m402a7c3ff99537ca, String arg1_m402a7c3ff99537ca) {
      RenderSystem.assertOnRenderThread();
      byte[] local2_1_m402a7c3ff99537ca = arg1_m402a7c3ff99537ca.getBytes(Charsets.UTF_8);
      ByteBuffer local3_2_m402a7c3ff99537ca = MemoryUtil.memAlloc(local2_1_m402a7c3ff99537ca.length + 1);
      local3_2_m402a7c3ff99537ca.put(local2_1_m402a7c3ff99537ca);
      local3_2_m402a7c3ff99537ca.put((byte)0);
      local3_2_m402a7c3ff99537ca.flip();

      try (MemoryStack local4_4_m402a7c3ff99537ca = MemoryStack.stackPush()) {
         PointerBuffer local5_5_m402a7c3ff99537ca = local4_4_m402a7c3ff99537ca.mallocPointer(1);
         local5_5_m402a7c3ff99537ca.put(local3_2_m402a7c3ff99537ca);
         GL20C.nglShaderSource(arg0_m402a7c3ff99537ca, 1, local5_5_m402a7c3ff99537ca.address0(), 0L);
      } finally {
         MemoryUtil.memFree(local3_2_m402a7c3ff99537ca);
      }
   }

   public static void _clearColor(float arg0_m7fb098307120f970, float arg1_m7fb098307120f970, float arg2_m7fb098307120f970, float arg3_m7fb098307120f970) {
      RenderSystem.assertOnRenderThreadOrInit();
      GL11.glClearColor(arg0_m7fb098307120f970, arg1_m7fb098307120f970, arg2_m7fb098307120f970, arg3_m7fb098307120f970);
   }

   public static void _glFramebufferRenderbuffer(int arg0_md5e19d16dbeb63ce, int arg1_md5e19d16dbeb63ce, int arg2_md5e19d16dbeb63ce, int arg3_md5e19d16dbeb63ce) {
      RenderSystem.assertOnRenderThreadOrInit();
      GL30.glFramebufferRenderbuffer(arg0_md5e19d16dbeb63ce, arg1_md5e19d16dbeb63ce, arg2_md5e19d16dbeb63ce, arg3_md5e19d16dbeb63ce);
   }

   public static void _deleteTextures(int[] arg0_m71f78c412b14ef3f) {
      RenderSystem.assertOnRenderThreadOrInit();

      for (GlStateManager.TextureState local4_2_m71f78c412b14ef3f : TEXTURES) {
         for (int local8_4_m71f78c412b14ef3f : arg0_m71f78c412b14ef3f) {
            if (local4_2_m71f78c412b14ef3f.binding == local8_4_m71f78c412b14ef3f) {
               local4_2_m71f78c412b14ef3f.binding = -1;
            }
         }
      }

      GL11.glDeleteTextures(arg0_m71f78c412b14ef3f);
      numTextures -= arg0_m71f78c412b14ef3f.length;
      PLOT_TEXTURES.setValue(numTextures);
   }

   public static void _glBindBuffer(int arg0_m4c183adaf897c758, int arg1_m4c183adaf897c758) {
      RenderSystem.assertOnRenderThreadOrInit();
      GL15.glBindBuffer(arg0_m4c183adaf897c758, arg1_m4c183adaf897c758);
   }

   public static void _glUniform1(int arg0_mad9f42af60a4ea0a, FloatBuffer arg1_mad9f42af60a4ea0a) {
      RenderSystem.assertOnRenderThread();
      GL20.glUniform1fv(arg0_mad9f42af60a4ea0a, arg1_mad9f42af60a4ea0a);
   }

   public static void glAttachShader(int arg0_mc949c836c0666ce8, int arg1_mc949c836c0666ce8) {
      RenderSystem.assertOnRenderThread();
      GL20.glAttachShader(arg0_mc949c836c0666ce8, arg1_mc949c836c0666ce8);
   }

   public static int _getInteger(int arg0_me8a85d9feae03f41) {
      RenderSystem.assertOnRenderThreadOrInit();
      return GL11.glGetInteger(arg0_me8a85d9feae03f41);
   }

   public static int glGetShaderi(int arg0_mbd628238b02f2eb4, int arg1_mbd628238b02f2eb4) {
      RenderSystem.assertOnRenderThread();
      return GL20.glGetShaderi(arg0_mbd628238b02f2eb4, arg1_mbd628238b02f2eb4);
   }

   public static void _vertexAttribIPointer(
      int arg0_mcca3ec82c43fe9a8, int arg1_mcca3ec82c43fe9a8, int arg2_mcca3ec82c43fe9a8, int arg3_mcca3ec82c43fe9a8, long arg4_mcca3ec82c43fe9a8
   ) {
      RenderSystem.assertOnRenderThread();
      GL30.glVertexAttribIPointer(arg0_mcca3ec82c43fe9a8, arg1_mcca3ec82c43fe9a8, arg2_mcca3ec82c43fe9a8, arg3_mcca3ec82c43fe9a8, arg4_mcca3ec82c43fe9a8);
   }

   public static void _glUniform1i(int arg0_m7890dfb403d200ed, int arg1_m7890dfb403d200ed) {
      RenderSystem.assertOnRenderThread();
      GL20.glUniform1i(arg0_m7890dfb403d200ed, arg1_m7890dfb403d200ed);
   }

   public static int _glGenBuffers() {
      RenderSystem.assertOnRenderThreadOrInit();
      numBuffers++;
      PLOT_BUFFERS.setValue(numBuffers);
      return GL15.glGenBuffers();
   }

   public static void _disableDepthTest() {
      RenderSystem.assertOnRenderThreadOrInit();
      DEPTH.mode.disable();
   }

   public static void _glUseProgram(int arg0_mfeb0e05669272870) {
      RenderSystem.assertOnRenderThread();
      GL20.glUseProgram(arg0_mfeb0e05669272870);
   }

   public static boolean isBlendEnabled() {
      return BLEND.mode.enabled;
   }

   public static void _activeTexture(int arg0_mbb88a772925aa950) {
      RenderSystem.assertOnRenderThread();
      if (activeTexture != arg0_mbb88a772925aa950 - 33984) {
         activeTexture = arg0_mbb88a772925aa950 - 33984;
         glActiveTexture(arg0_mbb88a772925aa950);
      }
   }

   public static void glDeleteShader(int arg0_mc91444e7bbefed15) {
      RenderSystem.assertOnRenderThread();
      GL20.glDeleteShader(arg0_mc91444e7bbefed15);
   }

   public static void _blendEquation(int arg0_m46d6684bd2fd9888) {
      RenderSystem.assertOnRenderThread();
      GL14.glBlendEquation(arg0_m46d6684bd2fd9888);
   }

   public static void _glFramebufferTexture2D(
      int arg0_m5263409495c965b7, int arg1_m5263409495c965b7, int arg2_m5263409495c965b7, int arg3_m5263409495c965b7, int arg4_m5263409495c965b7
   ) {
      RenderSystem.assertOnRenderThreadOrInit();
      GL30.glFramebufferTexture2D(arg0_m5263409495c965b7, arg1_m5263409495c965b7, arg2_m5263409495c965b7, arg3_m5263409495c965b7, arg4_m5263409495c965b7);
   }

   public static void _deleteTexture(int arg0_m9209928ace3f4bca) {
      RenderSystem.assertOnRenderThreadOrInit();
      GL11.glDeleteTextures(arg0_m9209928ace3f4bca);

      for (GlStateManager.TextureState local4_2_m9209928ace3f4bca : TEXTURES) {
         if (local4_2_m9209928ace3f4bca.binding == arg0_m9209928ace3f4bca) {
            local4_2_m9209928ace3f4bca.binding = -1;
         }
      }

      numTextures--;
      PLOT_TEXTURES.setValue(numTextures);
   }

   public static void _glBindRenderbuffer(int arg0_mb637b0b53064bebd, int arg1_mb637b0b53064bebd) {
      RenderSystem.assertOnRenderThreadOrInit();
      GL30.glBindRenderbuffer(arg0_mb637b0b53064bebd, arg1_mb637b0b53064bebd);
   }

   public static void _glBindAttribLocation(int arg0_md23c346527f254ec, int arg1_md23c346527f254ec, CharSequence arg2_md23c346527f254ec) {
      RenderSystem.assertOnRenderThread();
      GL20.glBindAttribLocation(arg0_md23c346527f254ec, arg1_md23c346527f254ec, arg2_md23c346527f254ec);
   }

   public static void _glUniformMatrix3(int arg0_mbd7753084de80c80, boolean arg1_mbd7753084de80c80, FloatBuffer arg2_mbd7753084de80c80) {
      RenderSystem.assertOnRenderThread();
      GL20.glUniformMatrix3fv(arg0_mbd7753084de80c80, arg1_mbd7753084de80c80, arg2_mbd7753084de80c80);
   }

   public static void _disableColorLogicOp() {
      RenderSystem.assertOnRenderThread();
      COLOR_LOGIC.enable.disable();
   }

   public static void _disableCull() {
      RenderSystem.assertOnRenderThread();
      CULL.enable.disable();
   }

   public static void _texImage2D(
      int arg0_m5031bf8e7297998e,
      int arg1_m5031bf8e7297998e,
      int arg2_m5031bf8e7297998e,
      int arg3_m5031bf8e7297998e,
      int arg4_m5031bf8e7297998e,
      int arg5_m5031bf8e7297998e,
      int arg6_m5031bf8e7297998e,
      int arg7_m5031bf8e7297998e,
      @Nullable IntBuffer arg8_m5031bf8e7297998e
   ) {
      RenderSystem.assertOnRenderThreadOrInit();
      GL11.glTexImage2D(
         arg0_m5031bf8e7297998e,
         arg1_m5031bf8e7297998e,
         arg2_m5031bf8e7297998e,
         arg3_m5031bf8e7297998e,
         arg4_m5031bf8e7297998e,
         arg5_m5031bf8e7297998e,
         arg6_m5031bf8e7297998e,
         arg7_m5031bf8e7297998e,
         arg8_m5031bf8e7297998e
      );
   }

   public static void _blendFuncSeparate(int arg0_m475a6ed49596f58b, int arg1_m475a6ed49596f58b, int arg2_m475a6ed49596f58b, int arg3_m475a6ed49596f58b) {
      RenderSystem.assertOnRenderThread();
      if (arg0_m475a6ed49596f58b != BLEND.srcRgb
         || arg1_m475a6ed49596f58b != BLEND.dstRgb
         || arg2_m475a6ed49596f58b != BLEND.srcAlpha
         || arg3_m475a6ed49596f58b != BLEND.dstAlpha) {
         BLEND.srcRgb = arg0_m475a6ed49596f58b;
         BLEND.dstRgb = arg1_m475a6ed49596f58b;
         BLEND.srcAlpha = arg2_m475a6ed49596f58b;
         BLEND.dstAlpha = arg3_m475a6ed49596f58b;
         glBlendFuncSeparate(arg0_m475a6ed49596f58b, arg1_m475a6ed49596f58b, arg2_m475a6ed49596f58b, arg3_m475a6ed49596f58b);
      }
   }

   public static void _glUniform3(int arg0_mc0111b66bfc75640, IntBuffer arg1_mc0111b66bfc75640) {
      RenderSystem.assertOnRenderThread();
      GL20.glUniform3iv(arg0_mc0111b66bfc75640, arg1_mc0111b66bfc75640);
   }

   public static String _getString(int arg0_m3dface10d345a554) {
      RenderSystem.assertOnRenderThread();
      return GL11.glGetString(arg0_m3dface10d345a554);
   }

   public static void _glDeleteBuffers(int arg0_m7f65919e2e7f806c) {
      RenderSystem.assertOnRenderThread();
      if (ON_LINUX) {
         GL32C.glBindBuffer(34962, arg0_m7f65919e2e7f806c);
         GL32C.glBufferData(34962, 0L, 35048);
         GL32C.glBindBuffer(34962, 0);
      }

      numBuffers--;
      PLOT_BUFFERS.setValue(numBuffers);
      GL15.glDeleteBuffers(arg0_m7f65919e2e7f806c);
   }

   public static void _glBindVertexArray(int arg0_md6fe355a1d247c80) {
      RenderSystem.assertOnRenderThreadOrInit();
      GL30.glBindVertexArray(arg0_md6fe355a1d247c80);
   }

   public static void _glUniform2(int arg0_m68c0c1c765775173, FloatBuffer arg1_m68c0c1c765775173) {
      RenderSystem.assertOnRenderThread();
      GL20.glUniform2fv(arg0_m68c0c1c765775173, arg1_m68c0c1c765775173);
   }

   public static String glGetProgramInfoLog(int arg0_m020bc16030f776b4, int arg1_m020bc16030f776b4) {
      RenderSystem.assertOnRenderThread();
      return GL20.glGetProgramInfoLog(arg0_m020bc16030f776b4, arg1_m020bc16030f776b4);
   }

   public static long _glFenceSync(int arg0_m6ead446a1217720e, int arg1_m6ead446a1217720e) {
      RenderSystem.assertOnRenderThreadOrInit();
      return GL32.glFenceSync(arg0_m6ead446a1217720e, arg1_m6ead446a1217720e);
   }

   public static void _texParameter(int arg0_m7db3deeb8d75d2a9, int arg1_m7db3deeb8d75d2a9, float arg2_m7db3deeb8d75d2a9) {
      RenderSystem.assertOnRenderThreadOrInit();
      GL11.glTexParameterf(arg0_m7db3deeb8d75d2a9, arg1_m7db3deeb8d75d2a9, arg2_m7db3deeb8d75d2a9);
   }

   public static void _glBufferSubData(int arg0_mc033abe53de35bbb, int arg1_mc033abe53de35bbb, ByteBuffer arg2_mc033abe53de35bbb) {
      RenderSystem.assertOnRenderThreadOrInit();
      GL15.glBufferSubData(arg0_mc033abe53de35bbb, arg1_mc033abe53de35bbb, arg2_mc033abe53de35bbb);
   }

   public static int _glClientWaitSync(long arg0_m241b12291e4d7258, int arg1_m241b12291e4d7258, long arg2_m241b12291e4d7258) {
      RenderSystem.assertOnRenderThreadOrInit();
      return GL32.glClientWaitSync(arg0_m241b12291e4d7258, arg1_m241b12291e4d7258, arg2_m241b12291e4d7258);
   }

   public static void _bindTexture(int arg0_me2f1229c1f0fb768) {
      RenderSystem.assertOnRenderThreadOrInit();
      if (arg0_me2f1229c1f0fb768 != TEXTURES[activeTexture].binding) {
         TEXTURES[activeTexture].binding = arg0_me2f1229c1f0fb768;
         GL11.glBindTexture(3553, arg0_me2f1229c1f0fb768);
      }
   }

   public static void _glUniformMatrix4(int arg0_m5feb9fa0ff7302d1, boolean arg1_m5feb9fa0ff7302d1, FloatBuffer arg2_m5feb9fa0ff7302d1) {
      RenderSystem.assertOnRenderThread();
      GL20.glUniformMatrix4fv(arg0_m5feb9fa0ff7302d1, arg1_m5feb9fa0ff7302d1, arg2_m5feb9fa0ff7302d1);
   }

   public static void _texParameter(int arg0_ma5f2eb5729d71d58, int arg1_ma5f2eb5729d71d58, int arg2_ma5f2eb5729d71d58) {
      RenderSystem.assertOnRenderThreadOrInit();
      GL11.glTexParameteri(arg0_ma5f2eb5729d71d58, arg1_ma5f2eb5729d71d58, arg2_ma5f2eb5729d71d58);
   }

   public static void _glUniform4(int arg0_maa31bb5f0381d637, FloatBuffer arg1_maa31bb5f0381d637) {
      RenderSystem.assertOnRenderThread();
      GL20.glUniform4fv(arg0_maa31bb5f0381d637, arg1_maa31bb5f0381d637);
   }

   public static int _getActiveTexture() {
      return activeTexture + 33984;
   }

   public static int _getTexLevelParameter(int arg0_mb34ce3583aa59bf6, int arg1_mb34ce3583aa59bf6, int arg2_mb34ce3583aa59bf6) {
      return GL11.glGetTexLevelParameteri(arg0_mb34ce3583aa59bf6, arg1_mb34ce3583aa59bf6, arg2_mb34ce3583aa59bf6);
   }

   public static void _glUniform1(int arg0_m686ebf6470113ead, IntBuffer arg1_m686ebf6470113ead) {
      RenderSystem.assertOnRenderThread();
      GL20.glUniform1iv(arg0_m686ebf6470113ead, arg1_m686ebf6470113ead);
   }

   public static int glCheckFramebufferStatus(int arg0_md5218e24aad8355d) {
      RenderSystem.assertOnRenderThreadOrInit();
      return GL30.glCheckFramebufferStatus(arg0_md5218e24aad8355d);
   }

   public static void _getTexImage(
      int arg0_mdee5dc0091b90378, int arg1_mdee5dc0091b90378, int arg2_mdee5dc0091b90378, int arg3_mdee5dc0091b90378, long arg4_mdee5dc0091b90378
   ) {
      RenderSystem.assertOnRenderThread();
      GL11.glGetTexImage(arg0_mdee5dc0091b90378, arg1_mdee5dc0091b90378, arg2_mdee5dc0091b90378, arg3_mdee5dc0091b90378, arg4_mdee5dc0091b90378);
   }

   public static void _glDrawPixels(
      int arg0_m36306f21a7d404fe, int arg1_m36306f21a7d404fe, int arg2_m36306f21a7d404fe, int arg3_m36306f21a7d404fe, long arg4_m36306f21a7d404fe
   ) {
      RenderSystem.assertOnRenderThread();
      GL11.glDrawPixels(arg0_m36306f21a7d404fe, arg1_m36306f21a7d404fe, arg2_m36306f21a7d404fe, arg3_m36306f21a7d404fe, arg4_m36306f21a7d404fe);
   }

   public static int _glGetUniformLocation(int arg0_mc874c80d92ed8bef, CharSequence arg1_mc874c80d92ed8bef) {
      RenderSystem.assertOnRenderThread();
      return GL20.glGetUniformLocation(arg0_mc874c80d92ed8bef, arg1_mc874c80d92ed8bef);
   }

   public static void setupGuiFlatDiffuseLighting(Vector3f arg0_m7e9a2a0000f2c7b9, Vector3f arg1_m7e9a2a0000f2c7b9) {
      RenderSystem.assertOnRenderThread();
      Matrix4f local2_1_m7e9a2a0000f2c7b9 = new Matrix4f().rotationY((float) (-Math.PI / 8)).rotateX((float) (Math.PI * 3.0 / 4.0));
      setupLevelDiffuseLighting(arg0_m7e9a2a0000f2c7b9, arg1_m7e9a2a0000f2c7b9, local2_1_m7e9a2a0000f2c7b9);
   }

   public static void _glBufferData(int arg0_mbfe106f47b16110c, long arg1_mbfe106f47b16110c, int arg2_mbfe106f47b16110c) {
      RenderSystem.assertOnRenderThreadOrInit();
      GL15.glBufferData(arg0_mbfe106f47b16110c, arg1_mbfe106f47b16110c, arg2_mbfe106f47b16110c);
   }

   public static int glGetProgrami(int arg0_m33ad99572bfe6236, int arg1_m33ad99572bfe6236) {
      RenderSystem.assertOnRenderThread();
      return GL20.glGetProgrami(arg0_m33ad99572bfe6236, arg1_m33ad99572bfe6236);
   }

   public static void setupLevelDiffuseLighting(Vector3f arg0_md929ffcca7b4dd8f, Vector3f arg1_md929ffcca7b4dd8f, Matrix4f arg2_md929ffcca7b4dd8f) {
      RenderSystem.assertOnRenderThread();
      RenderSystem.setShaderLights(
         arg2_md929ffcca7b4dd8f.transformDirection(arg0_md929ffcca7b4dd8f, new Vector3f()),
         arg2_md929ffcca7b4dd8f.transformDirection(arg1_md929ffcca7b4dd8f, new Vector3f())
      );
   }

   public static void _readPixels(
      int arg0_m858e1b381235a50a,
      int arg1_m858e1b381235a50a,
      int arg2_m858e1b381235a50a,
      int arg3_m858e1b381235a50a,
      int arg4_m858e1b381235a50a,
      int arg5_m858e1b381235a50a,
      long arg6_m858e1b381235a50a
   ) {
      RenderSystem.assertOnRenderThread();
      GL11.glReadPixels(
         arg0_m858e1b381235a50a,
         arg1_m858e1b381235a50a,
         arg2_m858e1b381235a50a,
         arg3_m858e1b381235a50a,
         arg4_m858e1b381235a50a,
         arg5_m858e1b381235a50a,
         arg6_m858e1b381235a50a
      );
   }

   public static void _readPixels(
      int arg0_mf457f92d316740cc,
      int arg1_mf457f92d316740cc,
      int arg2_mf457f92d316740cc,
      int arg3_mf457f92d316740cc,
      int arg4_mf457f92d316740cc,
      int arg5_mf457f92d316740cc,
      ByteBuffer arg6_mf457f92d316740cc
   ) {
      RenderSystem.assertOnRenderThread();
      GL11.glReadPixels(
         arg0_mf457f92d316740cc,
         arg1_mf457f92d316740cc,
         arg2_mf457f92d316740cc,
         arg3_mf457f92d316740cc,
         arg4_mf457f92d316740cc,
         arg5_mf457f92d316740cc,
         arg6_mf457f92d316740cc
      );
   }

   public static void _clearDepth(double arg0_m2e4dbc82a0dae17e) {
      RenderSystem.assertOnRenderThreadOrInit();
      GL11.glClearDepth(arg0_m2e4dbc82a0dae17e);
   }

   public static void _glCopyTexSubImage2D(
      int arg0_mec4694d7794a03fb,
      int arg1_mec4694d7794a03fb,
      int arg2_mec4694d7794a03fb,
      int arg3_mec4694d7794a03fb,
      int arg4_mec4694d7794a03fb,
      int arg5_mec4694d7794a03fb,
      int arg6_mec4694d7794a03fb,
      int arg7_mec4694d7794a03fb
   ) {
      RenderSystem.assertOnRenderThreadOrInit();
      GL20.glCopyTexSubImage2D(
         arg0_mec4694d7794a03fb,
         arg1_mec4694d7794a03fb,
         arg2_mec4694d7794a03fb,
         arg3_mec4694d7794a03fb,
         arg4_mec4694d7794a03fb,
         arg5_mec4694d7794a03fb,
         arg6_mec4694d7794a03fb,
         arg7_mec4694d7794a03fb
      );
   }

   public static void _clear(int arg0_m96ef5da9b0d42124) {
      RenderSystem.assertOnRenderThreadOrInit();
      GL11.glClear(arg0_m96ef5da9b0d42124);
      if (MacosUtil.IS_MACOS) {
         _getError();
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class BlendState {
      public final GlStateManager.BooleanState mode = new GlStateManager.BooleanState(3042);
      public int srcRgb = 1;
      public int dstRgb = 0;
      public int srcAlpha = 1;
      public int dstAlpha = 0;
   }

   @OnlyIn(Dist.CLIENT)
   static class BooleanState {
      private final int state;
      private boolean enabled;

      public void enable() {
         this.setEnabled(true);
      }

      public void disable() {
         this.setEnabled(false);
      }

      public BooleanState(int arg0_m9312502eb5cf2eae) {
         this.state = arg0_m9312502eb5cf2eae;
      }

      public void setEnabled(boolean arg0_ma6edfd2b986bb695) {
         RenderSystem.assertOnRenderThreadOrInit();
         if (arg0_ma6edfd2b986bb695 != this.enabled) {
            this.enabled = arg0_ma6edfd2b986bb695;
            if (arg0_ma6edfd2b986bb695) {
               GL11.glEnable(this.state);
            } else {
               GL11.glDisable(this.state);
            }
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class ColorLogicState {
      public final GlStateManager.BooleanState enable = new GlStateManager.BooleanState(3058);
      public int op = 5379;
   }

   @OnlyIn(Dist.CLIENT)
   static class ColorMask {
      public boolean red = true;
      public boolean green = true;
      public boolean blue = true;
      public boolean alpha = true;
   }

   @OnlyIn(Dist.CLIENT)
   static class CullState {
      public final GlStateManager.BooleanState enable = new GlStateManager.BooleanState(2884);
      public int mode = 1029;
   }

   @OnlyIn(Dist.CLIENT)
   static class DepthState {
      public final GlStateManager.BooleanState mode = new GlStateManager.BooleanState(2929);
      public boolean mask = true;
      public int func = 513;
   }

   @OnlyIn(Dist.CLIENT)
   @com.mojang.blaze3d.DontObfuscate
   public enum DestFactor {
      CONSTANT_ALPHA(32771),
      CONSTANT_COLOR(32769),
      DST_ALPHA(772),
      DST_COLOR(774),
      ONE(1),
      ONE_MINUS_CONSTANT_ALPHA(32772),
      ONE_MINUS_CONSTANT_COLOR(32770),
      ONE_MINUS_DST_ALPHA(773),
      ONE_MINUS_DST_COLOR(775),
      ONE_MINUS_SRC_ALPHA(771),
      ONE_MINUS_SRC_COLOR(769),
      SRC_ALPHA(770),
      SRC_COLOR(768),
      ZERO(0);

      public final int value;

      DestFactor(int arg2_m06bee93b7526bea4) {
         this.value = arg2_m06bee93b7526bea4;
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class FramebufferState {
      public int binding;

      public boolean update(int arg0_m3b04fa8931b0ef77) {
         if (arg0_m3b04fa8931b0ef77 != this.binding) {
            this.binding = arg0_m3b04fa8931b0ef77;
            return true;
         } else {
            return false;
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   public enum LogicOp {
      AND(5377),
      AND_INVERTED(5380),
      AND_REVERSE(5378),
      CLEAR(5376),
      COPY(5379),
      COPY_INVERTED(5388),
      EQUIV(5385),
      INVERT(5386),
      NAND(5390),
      NOOP(5381),
      NOR(5384),
      OR(5383),
      OR_INVERTED(5389),
      OR_REVERSE(5387),
      SET(5391),
      XOR(5382);

      public final int value;

      LogicOp(int arg2_m55af8be3620e7977) {
         this.value = arg2_m55af8be3620e7977;
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class PolygonOffsetState {
      public final GlStateManager.BooleanState fill = new GlStateManager.BooleanState(32823);
      public final GlStateManager.BooleanState line = new GlStateManager.BooleanState(10754);
      public float factor;
      public float units;
   }

   @OnlyIn(Dist.CLIENT)
   static class ScissorState {
      public final GlStateManager.BooleanState mode = new GlStateManager.BooleanState(3089);
   }

   @OnlyIn(Dist.CLIENT)
   @com.mojang.blaze3d.DontObfuscate
   public enum SourceFactor {
      CONSTANT_ALPHA(32771),
      CONSTANT_COLOR(32769),
      DST_ALPHA(772),
      DST_COLOR(774),
      ONE(1),
      ONE_MINUS_CONSTANT_ALPHA(32772),
      ONE_MINUS_CONSTANT_COLOR(32770),
      ONE_MINUS_DST_ALPHA(773),
      ONE_MINUS_DST_COLOR(775),
      ONE_MINUS_SRC_ALPHA(771),
      ONE_MINUS_SRC_COLOR(769),
      SRC_ALPHA(770),
      SRC_ALPHA_SATURATE(776),
      SRC_COLOR(768),
      ZERO(0);

      public final int value;

      SourceFactor(int arg2_mb02915affe96f815) {
         this.value = arg2_mb02915affe96f815;
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class StencilFunc {
      public int func = 519;
      public int ref;
      public int mask = -1;
   }

   @OnlyIn(Dist.CLIENT)
   static class StencilState {
      public final GlStateManager.StencilFunc func = new GlStateManager.StencilFunc();
      public int mask = -1;
      public int fail = 7680;
      public int zfail = 7680;
      public int zpass = 7680;
   }

   @OnlyIn(Dist.CLIENT)
   static class TextureState {
      public int binding;
   }

   @OnlyIn(Dist.CLIENT)
   public enum Viewport {
      INSTANCE;

      protected int x;
      protected int y;
      protected int width;
      protected int height;

      public static int x() {
         return INSTANCE.x;
      }

      public static int y() {
         return INSTANCE.y;
      }

      public static int width() {
         return INSTANCE.width;
      }

      public static int height() {
         return INSTANCE.height;
      }
   }
}
