package com.mojang.blaze3d.platform;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.nio.channels.SeekableByteChannel;
import java.nio.file.Path;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.IntUnaryOperator;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;
import com.mojang.blaze3d.DontObfuscate;

@OnlyIn(Dist.CLIENT)
@com.mojang.blaze3d.DontObfuscate
public class TextureUtil {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final int MIN_MIPMAP_LEVEL = 0;
   private static final int DEFAULT_IMAGE_BUFFER_SIZE = 8192;

   public static int generateTextureId() {
      RenderSystem.assertOnRenderThreadOrInit();
      if (SharedConstants.IS_RUNNING_IN_IDE) {
         int[] local0_0_m4de93d8f37abf563 = new int[ThreadLocalRandom.current().nextInt(15) + 1];
         GlStateManager._genTextures(local0_0_m4de93d8f37abf563);
         int local1_1_m4de93d8f37abf563 = GlStateManager._genTexture();
         GlStateManager._deleteTextures(local0_0_m4de93d8f37abf563);
         return local1_1_m4de93d8f37abf563;
      } else {
         return GlStateManager._genTexture();
      }
   }

   public static void writeAsPNG(
      Path arg0_m65cc98c482a642e0,
      String arg1_m65cc98c482a642e0,
      int arg2_m65cc98c482a642e0,
      int arg3_m65cc98c482a642e0,
      int arg4_m65cc98c482a642e0,
      int arg5_m65cc98c482a642e0
   ) {
      writeAsPNG(
         arg0_m65cc98c482a642e0, arg1_m65cc98c482a642e0, arg2_m65cc98c482a642e0, arg3_m65cc98c482a642e0, arg4_m65cc98c482a642e0, arg5_m65cc98c482a642e0, null
      );
   }

   public static Path getDebugTexturePath(Path arg0_mf9dd2505d7935d1b) {
      return arg0_mf9dd2505d7935d1b.resolve("screenshots").resolve("debug");
   }

   private static void bind(int arg0_m2bf60a6f5685f8b4) {
      RenderSystem.assertOnRenderThreadOrInit();
      GlStateManager._bindTexture(arg0_m2bf60a6f5685f8b4);
   }

   public static void writeAsPNG(
      Path arg0_maa7e9ccb46ca2514,
      String arg1_maa7e9ccb46ca2514,
      int arg2_maa7e9ccb46ca2514,
      int arg3_maa7e9ccb46ca2514,
      int arg4_maa7e9ccb46ca2514,
      int arg5_maa7e9ccb46ca2514,
      @Nullable IntUnaryOperator arg6_maa7e9ccb46ca2514
   ) {
      RenderSystem.assertOnRenderThread();
      bind(arg2_maa7e9ccb46ca2514);

      for (int local7_1_maa7e9ccb46ca2514 = 0; local7_1_maa7e9ccb46ca2514 <= arg3_maa7e9ccb46ca2514; local7_1_maa7e9ccb46ca2514++) {
         int local8_2_maa7e9ccb46ca2514 = arg4_maa7e9ccb46ca2514 >> local7_1_maa7e9ccb46ca2514;
         int local9_3_maa7e9ccb46ca2514 = arg5_maa7e9ccb46ca2514 >> local7_1_maa7e9ccb46ca2514;

         try (NativeImage local10_4_maa7e9ccb46ca2514 = new NativeImage(local8_2_maa7e9ccb46ca2514, local9_3_maa7e9ccb46ca2514, false)) {
            local10_4_maa7e9ccb46ca2514.downloadTexture(local7_1_maa7e9ccb46ca2514, false);
            if (arg6_maa7e9ccb46ca2514 != null) {
               local10_4_maa7e9ccb46ca2514.applyToAllPixels(arg6_maa7e9ccb46ca2514);
            }

            Path local11_6_maa7e9ccb46ca2514 = arg0_maa7e9ccb46ca2514.resolve(arg1_maa7e9ccb46ca2514 + "_" + local7_1_maa7e9ccb46ca2514 + ".png");
            local10_4_maa7e9ccb46ca2514.writeToFile(local11_6_maa7e9ccb46ca2514);
            LOGGER.debug("Exported png to: {}", local11_6_maa7e9ccb46ca2514.toAbsolutePath());
         } catch (IOException local10_15_maa7e9ccb46ca2514) {
            LOGGER.debug("Unable to write: ", local10_15_maa7e9ccb46ca2514);
         }
      }
   }

   public static void releaseTextureId(int arg0_mbb3c5ca30bbdca0b) {
      RenderSystem.assertOnRenderThreadOrInit();
      GlStateManager._deleteTexture(arg0_mbb3c5ca30bbdca0b);
   }

   public static void prepareImage(int arg0_m3e8b0137a6557c0c, int arg1_m3e8b0137a6557c0c, int arg2_m3e8b0137a6557c0c, int arg3_m3e8b0137a6557c0c) {
      prepareImage(NativeImage.InternalGlFormat.RGBA, arg0_m3e8b0137a6557c0c, arg1_m3e8b0137a6557c0c, arg2_m3e8b0137a6557c0c, arg3_m3e8b0137a6557c0c);
   }

   public static ByteBuffer readResource(InputStream arg0_m9eaf63c0d2dfda9b) throws IOException {
      ReadableByteChannel local1_1_m9eaf63c0d2dfda9b = Channels.newChannel(arg0_m9eaf63c0d2dfda9b);
      return local1_1_m9eaf63c0d2dfda9b instanceof SeekableByteChannel local2_2_m9eaf63c0d2dfda9b
         ? readResource(local1_1_m9eaf63c0d2dfda9b, (int)local2_2_m9eaf63c0d2dfda9b.size() + 1)
         : readResource(local1_1_m9eaf63c0d2dfda9b, 8192);
   }

   public static Path getDebugTexturePath() {
      return getDebugTexturePath(Path.of("."));
   }

   public static void prepareImage(
      NativeImage.InternalGlFormat arg0_m38b3315da2d62191, int arg1_m38b3315da2d62191, int arg2_m38b3315da2d62191, int arg3_m38b3315da2d62191
   ) {
      prepareImage(arg0_m38b3315da2d62191, arg1_m38b3315da2d62191, 0, arg2_m38b3315da2d62191, arg3_m38b3315da2d62191);
   }

   public static void prepareImage(int arg0_me2d5ca2101548ade, int arg1_me2d5ca2101548ade, int arg2_me2d5ca2101548ade) {
      prepareImage(NativeImage.InternalGlFormat.RGBA, arg0_me2d5ca2101548ade, 0, arg1_me2d5ca2101548ade, arg2_me2d5ca2101548ade);
   }

   public static void prepareImage(
      NativeImage.InternalGlFormat arg0_m411c7051bc58f47b,
      int arg1_m411c7051bc58f47b,
      int arg2_m411c7051bc58f47b,
      int arg3_m411c7051bc58f47b,
      int arg4_m411c7051bc58f47b
   ) {
      RenderSystem.assertOnRenderThreadOrInit();
      bind(arg1_m411c7051bc58f47b);
      if (arg2_m411c7051bc58f47b >= 0) {
         GlStateManager._texParameter(3553, 33085, arg2_m411c7051bc58f47b);
         GlStateManager._texParameter(3553, 33082, 0);
         GlStateManager._texParameter(3553, 33083, arg2_m411c7051bc58f47b);
         GlStateManager._texParameter(3553, 34049, 0.0F);
      }

      for (int local5_2_m411c7051bc58f47b = 0; local5_2_m411c7051bc58f47b <= arg2_m411c7051bc58f47b; local5_2_m411c7051bc58f47b++) {
         GlStateManager._texImage2D(
            3553,
            local5_2_m411c7051bc58f47b,
            arg0_m411c7051bc58f47b.glFormat(),
            arg3_m411c7051bc58f47b >> local5_2_m411c7051bc58f47b,
            arg4_m411c7051bc58f47b >> local5_2_m411c7051bc58f47b,
            0,
            6408,
            5121,
            null
         );
      }
   }

   private static ByteBuffer readResource(ReadableByteChannel arg0_mb34d9cc6b112898a, int arg1_mb34d9cc6b112898a) throws IOException {
      ByteBuffer local2_1_mb34d9cc6b112898a = MemoryUtil.memAlloc(arg1_mb34d9cc6b112898a);

      try {
         while (arg0_mb34d9cc6b112898a.read(local2_1_mb34d9cc6b112898a) != -1) {
            if (!local2_1_mb34d9cc6b112898a.hasRemaining()) {
               local2_1_mb34d9cc6b112898a = MemoryUtil.memRealloc(local2_1_mb34d9cc6b112898a, local2_1_mb34d9cc6b112898a.capacity() * 2);
            }
         }

         return local2_1_mb34d9cc6b112898a;
      } catch (IOException local3_5_mb34d9cc6b112898a) {
         MemoryUtil.memFree(local2_1_mb34d9cc6b112898a);
         throw local3_5_mb34d9cc6b112898a;
      }
   }
}
