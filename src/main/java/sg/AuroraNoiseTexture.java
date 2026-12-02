package sg;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.InputStream;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

public final class AuroraNoiseTexture {
   public static final ResourceLocation TEXTURE_ID = ResourceLocation.withDefaultNamespace(sg.AuroraNoiseTexture.TEXTURE_RESOURCE_PATH);
   private static final String RESOURCE_PATH = "/assets/britva/image/noise.png";
   private static final int SIZE = 512;
   private static boolean registered;
   private static final String ACTIVE_RESOURCE_PATH = "/assets/britva/image/noise.png";
   private static final String MISSING_IMAGE_MESSAGE = "[Aurora] текстура шума /assets/britva/image/noise.png не найдена, беру сгенерированный шум";
   private static final long NOISE_SEED = 1096110671L;
   private static final int OPAQUE_ALPHA_MASK = -16777216;
   private static final String TEXTURE_RESOURCE_PATH = "britva/aurora_noise";

   private static NativeImage generateNoise() {
      NativeImage image = new NativeImage(NativeImage.Format.RGBA, 512, 512, false);
      Random random = new Random(NOISE_SEED);

      for (int y = 0; y < 512; y++) {
         for (int x = 0; x < 512; x++) {
            image.setPixel(x, y, random.nextInt() | OPAQUE_ALPHA_MASK);
         }
      }

      return image;
   }

   private static NativeImage loadImage() {
      try (InputStream imageStream = sg.AuroraNoiseTexture.class.getResourceAsStream(ACTIVE_RESOURCE_PATH)) {
         if (imageStream != null) {
            return NativeImage.read(imageStream);
         }

         System.err.println(MISSING_IMAGE_MESSAGE);
      } catch (Exception imageFailure) {
         System.err.println("[Aurora] не смог прочитать /assets/britva/image/noise.png (" + imageFailure + "), беру сгенерированный шум");
      }

      return generateNoise();
   }

   public static void registerTexture() {
      if (!registered) {
         registered = true;
         DynamicTexture texture = new DynamicTexture(loadImage());
         texture.setFilter(true, false);
         texture.setClamp(false);
         Minecraft.getInstance().getTextureManager().register(TEXTURE_ID, texture);
      }
   }
}
