package sg;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class ShaderPreviewCache {
   private final Map<String, sg.ShaderPreviewCache.Image> images = new HashMap<>();
   private final Map<String, Set<String>> availableOptions = new HashMap<>();

   public void clear() {
      for (sg.ShaderPreviewCache.Image image : this.images.values()) {
         if (image != null) {
            TextureUtil.releaseTextureId(image.textureId);
         }
      }

      this.images.clear();
      this.availableOptions.clear();
   }

   public void indexPreviews(String packName, Collection<String> optionKeys) {
      if (!this.availableOptions.containsKey(packName)) {
         Map<String, String> pathToOption = new HashMap<>();

         for (String optionKey : optionKeys) {
            pathToOption.put("previews/" + optionKey + ".png", optionKey);
         }

         Set<String> available = new HashSet<>();

         for (String path : sg.ShaderPackManager.existingResources(packName, pathToOption.keySet())) {
            available.add(pathToOption.get(path));
         }

         this.availableOptions.put(packName, available);
      }
   }

   public sg.ShaderPreviewCache.Image getImage(String packName, String optionKey) {
      return this.images
         .computeIfAbsent(
            packName + "\u0000" + optionKey, cacheKey -> loadImage(packName, optionKey)
         );
   }

   public boolean hasPreview(String packName, String optionKey) {
      Set<String> options = this.availableOptions.get(packName);
      return options != null && options.contains(optionKey);
   }

   private static sg.ShaderPreviewCache.Image loadImage(String packName, String optionKey) {
      byte[] pngBytes = sg.ShaderPackManager.readResourceBytes(packName, "previews/" + optionKey + ".png");
      if (pngBytes == null) {
         return null;
      }

      try (
         InputStream stream = new ByteArrayInputStream(pngBytes);
         NativeImage image = NativeImage.read(stream);
      ) {
         int textureId = TextureUtil.generateTextureId();
         TextureUtil.prepareImage(textureId, 0, image.getWidth(), image.getHeight());
         GlStateManager._bindTexture(0);
         GlStateManager._bindTexture(textureId);
         GlStateManager._texParameter(3553, 10241, 9729);
         GlStateManager._texParameter(3553, 10240, 9729);
         image.upload(0, 0, 0, false);
         GlStateManager._bindTexture(0);
         return new sg.ShaderPreviewCache.Image(textureId, image.getWidth(), image.getHeight());
      } catch (IOException | RuntimeException loadFailure) {
         return null;
      }
   }

   public static final class Image {
      public final int textureId;
      public final int width;
      public final int height;

      Image(int textureId, int width, int height) {
         this.textureId = textureId;
         this.width = width;
         this.height = height;
      }
   }
}
