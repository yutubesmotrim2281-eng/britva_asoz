package sg;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.logging.LogUtils;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.opengl.GL11;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;

final class ShaderBufferDumper {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int PREVIEW_DOWNSAMPLE_TARGET = 960;
   private static boolean dumpRequested;
   private static Path dumpDirectory;
   private static final String CLIENT_DIRECTORY = "britva";
   private static final String DEBUG_DIRECTORY = "debug";
   private static final String DUMP_TIMESTAMP_PATTERN = "yyyy-MM-dd_HH-mm-ss";
   private static final String DUMP_COMPLETE_LOG = "Буферы шейдера сохранены в {}";
   private static final String SOURCE_WRITE_FAILURE_LOG = "Не удалось записать {}";
   private static final double DEPTH_PREVIEW_EXPONENT = 256.0;
   private static final int INTEGER_RGBA_FORMAT = 36249;
   private static final int INTEGER_CHANNEL_MASK = 65535;
   private static final float INTEGER_CHANNEL_NORMALIZATION = 65535.0F;
   private static final float BYTE_CHANNEL_SCALE = 255.0F;
   private static final String IMAGE_FORMAT = "png";
   private static final String IMAGE_WRITE_FAILURE_LOG = "Не удалось сохранить {}";

   private static boolean isIntegerTextureFormat(int internalFormat) {
      return switch (internalFormat) {
         case 33329, 33330, 33331, 33332, 33333, 33334, 33335, 33336, 33337, 33338, 33339, 33340, 36208, 36214, 36220, 36226, 36232, 36238 -> true;
         default -> false;
      };
   }

   static void finishDump() {
      dumpRequested = false;
      Minecraft.getInstance().gui.getChat().addMessage(Component.literal("Буферы шейдера сохранены: " + dumpDirectory));
      LOGGER.info(DUMP_COMPLETE_LOG, dumpDirectory);
   }

   static boolean isDumpRequested() {
      return dumpRequested;
   }

   static void writeText(String relativePath, String contents) {
      try {
         Path outputPath = dumpDirectory.resolve(relativePath);
         Files.createDirectories(outputPath.getParent());
         Files.writeString(outputPath, contents);
      } catch (IOException writeFailure) {
         LOGGER.warn(SOURCE_WRITE_FAILURE_LOG, relativePath, writeFailure);
      }
   }

   static boolean hasDumpDirectory() {
      return dumpDirectory != null;
   }

   private static int toByteChannel(float value) {
      return Math.max(0, Math.min(255, Math.round(value * BYTE_CHANNEL_SCALE)));
   }

   static void beginDump() {
      dumpDirectory = Minecraft.getInstance().gameDirectory.toPath().resolve(CLIENT_DIRECTORY).resolve(DEBUG_DIRECTORY).resolve(LocalDateTime.now().format(DateTimeFormatter.ofPattern(DUMP_TIMESTAMP_PATTERN)));
   }

   private ShaderBufferDumper() {
   }

   private static FloatBuffer readTexture(
      int textureId, int width, int height, int pixelFormat, int componentCount
   ) {
      if (width > 0 && height > 0) {
         GlStateManager._bindTexture(0);
         GlStateManager._bindTexture(textureId);
         int internalFormat = GL11.glGetTexLevelParameteri(3553, 0, 4099);
         FloatBuffer floatPixels = MemoryUtil.memAllocFloat(width * height * componentCount);
         if (isIntegerTextureFormat(internalFormat) && pixelFormat != 6402) {
            IntBuffer integerPixels = MemoryUtil.memAllocInt(width * height * componentCount);
            GL11.glGetTexImage(3553, 0, INTEGER_RGBA_FORMAT, 5125, integerPixels);

            for (int componentIndex = 0; componentIndex < floatPixels.capacity(); componentIndex++) {
               floatPixels.put(componentIndex, (integerPixels.get(componentIndex) & INTEGER_CHANNEL_MASK) / INTEGER_CHANNEL_NORMALIZATION);
            }

            MemoryUtil.memFree(integerPixels);
         } else {
            GL11.glGetTexImage(3553, 0, pixelFormat, 5126, floatPixels);
         }

         GlStateManager._bindTexture(0);
         return floatPixels;
      } else {
         return null;
      }
   }

   static void dumpColorTexture(String name, int textureId, int width, int height) {
      if (textureId > 0) {
         FloatBuffer pixels = readTexture(textureId, width, height, 6408, 4);
         if (pixels != null) {
            int downsampleFactor = Math.max(1, Math.max(width, height) / 960);
            int previewWidth = width / downsampleFactor;
            int previewHeight = height / downsampleFactor;
            BufferedImage colorPreview = new BufferedImage(previewWidth, previewHeight, 1);
            BufferedImage alphaPreview = new BufferedImage(previewWidth, previewHeight, 1);

            for (int y = 0; y < previewHeight; y++) {
               for (int x = 0; x < previewWidth; x++) {
                  int pixelOffset = (
                        y * downsampleFactor * width
                           + x * downsampleFactor
                     )
                     * 4;
                  int red = toByteChannel(pixels.get(pixelOffset));
                  int green = toByteChannel(pixels.get(pixelOffset + 1));
                  int blue = toByteChannel(pixels.get(pixelOffset + 2));
                  int alpha = toByteChannel(pixels.get(pixelOffset + 3));
                  colorPreview.setRGB(
                     x,
                     previewHeight - 1 - y,
                     red << 16 | green << 8 | blue
                  );
                  alphaPreview.setRGB(
                     x,
                     previewHeight - 1 - y,
                     alpha << 16 | alpha << 8 | alpha
                  );
               }
            }

            MemoryUtil.memFree(pixels);
            writeImage(colorPreview, name + ".png");
            writeImage(alphaPreview, name + "_alpha.png");
         }
      }
   }

   static void dumpDepthTexture(String name, int textureId, int width, int height) {
      if (textureId > 0) {
         FloatBuffer pixels = readTexture(textureId, width, height, 6402, 1);
         if (pixels != null) {
            int downsampleFactor = Math.max(1, Math.max(width, height) / 960);
            int previewWidth = width / downsampleFactor;
            int previewHeight = height / downsampleFactor;
            BufferedImage preview = new BufferedImage(previewWidth, previewHeight, 1);

            for (int y = 0; y < previewHeight; y++) {
               for (int x = 0; x < previewWidth; x++) {
                  float depth = pixels.get(
                     y * downsampleFactor * width
                        + x * downsampleFactor
                  );
                  int intensity = toByteChannel((float)Math.pow(Math.max(0.0F, Math.min(1.0F, depth)), DEPTH_PREVIEW_EXPONENT));
                  preview.setRGB(
                     x,
                     previewHeight - 1 - y,
                     intensity << 16 | intensity << 8 | intensity
                  );
               }
            }

            MemoryUtil.memFree(pixels);
            writeImage(preview, name + ".png");
         }
      }
   }

   private static void writeImage(BufferedImage image, String filename) {
      try {
         Files.createDirectories(dumpDirectory);
         ImageIO.write(image, IMAGE_FORMAT, dumpDirectory.resolve(filename).toFile());
      } catch (Exception writeFailure) {
         LOGGER.warn(IMAGE_WRITE_FAILURE_LOG, filename, writeFailure);
      }
   }

   static void requestDump() {
      dumpRequested = true;
   }
}
