package sg;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.InputStream;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

final class TexturePixelCache {
   static final sg.SkinTrailParticleSystem.Skin FALLBACK_PIXELS = new sg.SkinTrailParticleSystem.Skin(new int[]{sg.TexturePixelCache.FALLBACK_COLOR}, 1, 1);
   private static ResourceLocation cachedTexture;
   private static sg.SkinTrailParticleSystem.Skin cachedPixels;
   private static final int FALLBACK_COLOR = -7697782;

   private static sg.SkinTrailParticleSystem.Skin copyPixels(NativeImage image) {
      int width = image.getWidth();
      int height = image.getHeight();
      int[] pixels = new int[width * height];

      for (int y = 0; y < height; y++) {
         for (int x = 0; x < width; x++) {
            pixels[y * width + x] = image.getPixel(
               x, y
            );
         }
      }

      return new sg.SkinTrailParticleSystem.Skin(pixels, width, height);
   }

   private static sg.SkinTrailParticleSystem.Skin loadPixels(ResourceLocation texture) {
      Minecraft client = Minecraft.getInstance();

      try {
         if (client.getTextureManager().getTexture(texture) instanceof DynamicTexture dynamicTexture
            && dynamicTexture.getPixels() != null) {
            return copyPixels(dynamicTexture.getPixels());
         }

         Optional<Resource> resource = client.getResourceManager().getResource(texture);
         if (resource.isPresent()) {
            try (
               InputStream input = resource.get().open();
               NativeImage image = NativeImage.read(input);
            ) {
               return copyPixels(image);
            }
         }
      } catch (Exception loadFailure) {
         return FALLBACK_PIXELS;
      }

      return FALLBACK_PIXELS;
   }

   static sg.SkinTrailParticleSystem.Skin getPixels(ResourceLocation texture) {
      if (!texture.equals(cachedTexture)) {
         cachedTexture = texture;
         cachedPixels = loadPixels(texture);
      }

      return cachedPixels;
   }

   private TexturePixelCache() {
   }
}
