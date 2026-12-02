package net.minecraft.client.renderer.texture;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import net.minecraft.FileUtil;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class SkinTextureDownloader {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int SKIN_WIDTH = 64;
   private static final int SKIN_HEIGHT = 64;
   private static final int LEGACY_SKIN_HEIGHT = 32;

   public static CompletableFuture<ResourceLocation> downloadAndRegisterSkin(
      ResourceLocation arg0_m05d99db20345f0b5, Path arg1_m05d99db20345f0b5, String arg2_m05d99db20345f0b5, boolean arg3_m05d99db20345f0b5
   ) {
      return CompletableFuture.<NativeImage>supplyAsync(() -> {
            NativeImage local3_1_m9c72f17840b1aaf9;
            try {
               local3_1_m9c72f17840b1aaf9 = downloadSkin(arg1_m05d99db20345f0b5, arg2_m05d99db20345f0b5);
            } catch (IOException local4_3_m9c72f17840b1aaf9) {
               throw new UncheckedIOException(local4_3_m9c72f17840b1aaf9);
            }

            return arg3_m05d99db20345f0b5 ? processLegacySkin(local3_1_m9c72f17840b1aaf9, arg2_m05d99db20345f0b5) : local3_1_m9c72f17840b1aaf9;
         }, Util.nonCriticalIoPool().forName("downloadTexture"))
         .thenCompose(arg1_m0292e3bc9d7b94a9 -> registerTextureInManager(arg0_m05d99db20345f0b5, arg1_m0292e3bc9d7b94a9));
   }

   private static NativeImage downloadSkin(Path arg0_mbae99e3ba221ba5b, String arg1_mbae99e3ba221ba5b) throws IOException {
      if (Files.isRegularFile(arg0_mbae99e3ba221ba5b)) {
         LOGGER.debug("Loading HTTP texture from local cache ({})", arg0_mbae99e3ba221ba5b);

         try (InputStream local3_1_mbae99e3ba221ba5b = Files.newInputStream(arg0_mbae99e3ba221ba5b)) {
            return NativeImage.read(local3_1_mbae99e3ba221ba5b);
         }
      } else {
         HttpURLConnection local2_10_mbae99e3ba221ba5b = null;
         LOGGER.debug("Downloading HTTP texture from {} to {}", arg1_mbae99e3ba221ba5b, arg0_mbae99e3ba221ba5b);
         URI local3_11_mbae99e3ba221ba5b = URI.create(arg1_mbae99e3ba221ba5b);

         NativeImage local4_19_mbae99e3ba221ba5b;
         try {
            local2_10_mbae99e3ba221ba5b = (HttpURLConnection)local3_11_mbae99e3ba221ba5b.toURL().openConnection(Minecraft.getInstance().getProxy());
            local2_10_mbae99e3ba221ba5b.setDoInput(true);
            local2_10_mbae99e3ba221ba5b.setDoOutput(false);
            local2_10_mbae99e3ba221ba5b.connect();
            int local5_12_mbae99e3ba221ba5b = local2_10_mbae99e3ba221ba5b.getResponseCode();
            if (local5_12_mbae99e3ba221ba5b / 100 != 2) {
               throw new IOException("Failed to open " + local3_11_mbae99e3ba221ba5b + ", HTTP error code: " + local5_12_mbae99e3ba221ba5b);
            }

            byte[] local6_14_mbae99e3ba221ba5b = local2_10_mbae99e3ba221ba5b.getInputStream().readAllBytes();

            try {
               FileUtil.createDirectoriesSafe(arg0_mbae99e3ba221ba5b.getParent());
               Files.write(arg0_mbae99e3ba221ba5b, local6_14_mbae99e3ba221ba5b);
            } catch (IOException local7_17_mbae99e3ba221ba5b) {
               LOGGER.warn("Failed to cache texture {} in {}", arg1_mbae99e3ba221ba5b, arg0_mbae99e3ba221ba5b);
            }

            local4_19_mbae99e3ba221ba5b = NativeImage.read(local6_14_mbae99e3ba221ba5b);
         } finally {
            if (local2_10_mbae99e3ba221ba5b != null) {
               local2_10_mbae99e3ba221ba5b.disconnect();
            }
         }

         return local4_19_mbae99e3ba221ba5b;
      }
   }

   private static NativeImage processLegacySkin(NativeImage arg0_mfa08fc99dc8fb216, String arg1_mfa08fc99dc8fb216) {
      int local2_1_mfa08fc99dc8fb216 = arg0_mfa08fc99dc8fb216.getHeight();
      int local3_2_mfa08fc99dc8fb216 = arg0_mfa08fc99dc8fb216.getWidth();
      if (local3_2_mfa08fc99dc8fb216 == 64 && (local2_1_mfa08fc99dc8fb216 == 32 || local2_1_mfa08fc99dc8fb216 == 64)) {
         boolean local4_6_mfa08fc99dc8fb216 = local2_1_mfa08fc99dc8fb216 == 32;
         if (local4_6_mfa08fc99dc8fb216) {
            NativeImage local5_7_mfa08fc99dc8fb216 = new NativeImage(64, 64, true);
            local5_7_mfa08fc99dc8fb216.copyFrom(arg0_mfa08fc99dc8fb216);
            arg0_mfa08fc99dc8fb216.close();
            arg0_mfa08fc99dc8fb216 = local5_7_mfa08fc99dc8fb216;
            local5_7_mfa08fc99dc8fb216.fillRect(0, 32, 64, 32, 0);
            local5_7_mfa08fc99dc8fb216.copyRect(4, 16, 16, 32, 4, 4, true, false);
            local5_7_mfa08fc99dc8fb216.copyRect(8, 16, 16, 32, 4, 4, true, false);
            local5_7_mfa08fc99dc8fb216.copyRect(0, 20, 24, 32, 4, 12, true, false);
            local5_7_mfa08fc99dc8fb216.copyRect(4, 20, 16, 32, 4, 12, true, false);
            local5_7_mfa08fc99dc8fb216.copyRect(8, 20, 8, 32, 4, 12, true, false);
            local5_7_mfa08fc99dc8fb216.copyRect(12, 20, 16, 32, 4, 12, true, false);
            local5_7_mfa08fc99dc8fb216.copyRect(44, 16, -8, 32, 4, 4, true, false);
            local5_7_mfa08fc99dc8fb216.copyRect(48, 16, -8, 32, 4, 4, true, false);
            local5_7_mfa08fc99dc8fb216.copyRect(40, 20, 0, 32, 4, 12, true, false);
            local5_7_mfa08fc99dc8fb216.copyRect(44, 20, -8, 32, 4, 12, true, false);
            local5_7_mfa08fc99dc8fb216.copyRect(48, 20, -16, 32, 4, 12, true, false);
            local5_7_mfa08fc99dc8fb216.copyRect(52, 20, -8, 32, 4, 12, true, false);
         }

         setNoAlpha(arg0_mfa08fc99dc8fb216, 0, 0, 32, 16);
         if (local4_6_mfa08fc99dc8fb216) {
            doNotchTransparencyHack(arg0_mfa08fc99dc8fb216, 32, 0, 64, 32);
         }

         setNoAlpha(arg0_mfa08fc99dc8fb216, 0, 16, 64, 32);
         setNoAlpha(arg0_mfa08fc99dc8fb216, 16, 48, 48, 64);
         return arg0_mfa08fc99dc8fb216;
      } else {
         arg0_mfa08fc99dc8fb216.close();
         throw new IllegalStateException(
            "Discarding incorrectly sized (" + local3_2_mfa08fc99dc8fb216 + "x" + local2_1_mfa08fc99dc8fb216 + ") skin texture from " + arg1_mfa08fc99dc8fb216
         );
      }
   }

   private static void setNoAlpha(
      NativeImage arg0_mb2d52a1b3eb1a60c, int arg1_mb2d52a1b3eb1a60c, int arg2_mb2d52a1b3eb1a60c, int arg3_mb2d52a1b3eb1a60c, int arg4_mb2d52a1b3eb1a60c
   ) {
      for (int local5_1_mb2d52a1b3eb1a60c = arg1_mb2d52a1b3eb1a60c; local5_1_mb2d52a1b3eb1a60c < arg3_mb2d52a1b3eb1a60c; local5_1_mb2d52a1b3eb1a60c++) {
         for (int local6_2_mb2d52a1b3eb1a60c = arg2_mb2d52a1b3eb1a60c; local6_2_mb2d52a1b3eb1a60c < arg4_mb2d52a1b3eb1a60c; local6_2_mb2d52a1b3eb1a60c++) {
            arg0_mb2d52a1b3eb1a60c.setPixel(
               local5_1_mb2d52a1b3eb1a60c,
               local6_2_mb2d52a1b3eb1a60c,
               ARGB.opaque(arg0_mb2d52a1b3eb1a60c.getPixel(local5_1_mb2d52a1b3eb1a60c, local6_2_mb2d52a1b3eb1a60c))
            );
         }
      }
   }

   private static void doNotchTransparencyHack(
      NativeImage arg0_mfe70ced580e52cef, int arg1_mfe70ced580e52cef, int arg2_mfe70ced580e52cef, int arg3_mfe70ced580e52cef, int arg4_mfe70ced580e52cef
   ) {
      for (int local5_1_mfe70ced580e52cef = arg1_mfe70ced580e52cef; local5_1_mfe70ced580e52cef < arg3_mfe70ced580e52cef; local5_1_mfe70ced580e52cef++) {
         for (int local6_2_mfe70ced580e52cef = arg2_mfe70ced580e52cef; local6_2_mfe70ced580e52cef < arg4_mfe70ced580e52cef; local6_2_mfe70ced580e52cef++) {
            int local7_3_mfe70ced580e52cef = arg0_mfe70ced580e52cef.getPixel(local5_1_mfe70ced580e52cef, local6_2_mfe70ced580e52cef);
            if (ARGB.alpha(local7_3_mfe70ced580e52cef) < 128) {
               return;
            }
         }
      }

      for (int local5_7_mfe70ced580e52cef = arg1_mfe70ced580e52cef; local5_7_mfe70ced580e52cef < arg3_mfe70ced580e52cef; local5_7_mfe70ced580e52cef++) {
         for (int local6_8_mfe70ced580e52cef = arg2_mfe70ced580e52cef; local6_8_mfe70ced580e52cef < arg4_mfe70ced580e52cef; local6_8_mfe70ced580e52cef++) {
            arg0_mfe70ced580e52cef.setPixel(
               local5_7_mfe70ced580e52cef,
               local6_8_mfe70ced580e52cef,
               arg0_mfe70ced580e52cef.getPixel(local5_7_mfe70ced580e52cef, local6_8_mfe70ced580e52cef) & 16777215
            );
         }
      }
   }

   private static CompletableFuture<ResourceLocation> registerTextureInManager(ResourceLocation arg0_m4027a5c7fd7bd3b5, NativeImage arg1_m4027a5c7fd7bd3b5) {
      Minecraft local2_1_m4027a5c7fd7bd3b5 = Minecraft.getInstance();
      return CompletableFuture.supplyAsync(() -> {
         local2_1_m4027a5c7fd7bd3b5.getTextureManager().register(arg0_m4027a5c7fd7bd3b5, new DynamicTexture(arg1_m4027a5c7fd7bd3b5));
         return arg0_m4027a5c7fd7bd3b5;
      }, local2_1_m4027a5c7fd7bd3b5);
   }
}
