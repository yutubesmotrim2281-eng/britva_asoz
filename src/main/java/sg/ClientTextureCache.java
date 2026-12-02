package sg;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.texture.DynamicTexture;

public class ClientTextureCache {
   private static final Map<String, DynamicTexture> textures = new HashMap<>();

   public static DynamicTexture get(String resource) {
      DynamicTexture cached = textures.get(resource);
      if (cached != null) {
         return cached;
      }

      String path = "/assets/britva/" + resource;

      try (InputStream input = sg.ClientTextureCache.class.getResourceAsStream(path)) {
         if (input == null) {
            System.err.println("Texture not found: " + path);
            return null;
         }

         NativeImage image = NativeImage.read(input);
         DynamicTexture texture = new DynamicTexture(image);
         if (RenderSystem.isOnRenderThreadOrInit()) {
            texture.setFilter(true, false);
         } else {
            RenderSystem.recordRenderCall(() -> texture.setFilter(true, false));
         }

         textures.put(resource, texture);
         return texture;
      } catch (IOException loadFailure) {
         System.err.println("Failed to load texture: " + path + " | " + loadFailure);
         return null;
      }
   }

   public static void closeAll() {
      textures.values().forEach(DynamicTexture::close);
      textures.clear();
   }
}
