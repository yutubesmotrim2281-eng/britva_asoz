package sg;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.MipmapGenerator;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

public final class MaterialTextureMaps {
   private static final int DEFAULT_NORMAL_COLOR = -8421377;
   private static final int DEFAULT_SPECULAR_COLOR = 0;
   private static final FileToIdConverter TEXTURE_FILES = new FileToIdConverter(sg.MaterialTextureMaps.TEXTURE_FILE_PREFIX, sg.MaterialTextureMaps.TEXTURE_FILE_EXTENSION);
   private static final Map<Integer, sg.MaterialTextureMaps.Maps> mapsByBaseTexture = new HashMap<>();
   private static ResourceManager lastResourceManager;
   private static boolean materialMapsAvailable;
   private static final String TEXTURE_SEARCH_PREFIX = "textures";
   private static final String NORMAL_FILE_SUFFIX = "_n.png";
   private static final String SPECULAR_FILE_SUFFIX = "_s.png";
   private static final int ATLAS_NORMAL_COLOR = -8421377;
   private static final String NORMAL_SPRITE_SUFFIX = "_n";
   private static final String SPECULAR_SPRITE_SUFFIX = "_s";
   private static final String NORMAL_TEXTURE_SUFFIX = "_n";
   private static final String SPECULAR_TEXTURE_SUFFIX = "_s";
   private static final int TEXTURE_NORMAL_COLOR = -8421377;
   private static final String TEXTURE_FILE_PREFIX = "textures";
   private static final String TEXTURE_FILE_EXTENSION = ".png";

   public static void release(int baseTextureId) {
      sg.MaterialTextureMaps.Maps maps = mapsByBaseTexture.remove(baseTextureId);
      if (maps != null) {
         TextureUtil.releaseTextureId(maps.normals);
         TextureUtil.releaseTextureId(maps.specular);
      }
   }

   public static void allocateAtlasMaps(int baseTextureId, int mipLevels, int width, int height) {
      if (hasMaterialMaps()) {
         sg.MaterialTextureMaps.Maps maps = mapsByBaseTexture.get(baseTextureId);
         if (maps == null) {
            maps = new sg.MaterialTextureMaps.Maps(TextureUtil.generateTextureId(), TextureUtil.generateTextureId());
            mapsByBaseTexture.put(baseTextureId, maps);
         }

         allocateTexture(maps.normals, mipLevels, width, height, ATLAS_NORMAL_COLOR);
         allocateTexture(maps.specular, mipLevels, width, height, 0);
         GlStateManager._bindTexture(baseTextureId);
      }
   }

   private static void allocateTexture(
      int textureId, int mipLevels, int width, int height, int fillColor
   ) {
      TextureUtil.prepareImage(textureId, mipLevels, width, height);
      GlStateManager._bindTexture(textureId);
      GlStateManager._texParameter(3553, 10241, mipLevels > 0 ? 9986 : 9728);
      GlStateManager._texParameter(3553, 10240, 9728);

      try (NativeImage image = new NativeImage(width, height, false)) {
         image.fillRect(0, 0, width, height, fillColor);

         for (int mipLevel = 0; mipLevel <= mipLevels; mipLevel++) {
            image.upload(
               mipLevel,
               0,
               0,
               0,
               0,
               Math.max(1, width >> mipLevel),
               Math.max(1, height >> mipLevel),
               false
            );
         }
      }
   }

   public static boolean hasMaterialMaps() {
      ResourceManager resourceManager = Minecraft.getInstance().getResourceManager();
      if (lastResourceManager != resourceManager) {
         lastResourceManager = resourceManager;

         try {
            materialMapsAvailable = !resourceManager.listResources(TEXTURE_SEARCH_PREFIX, sg.MaterialTextureMaps::isMaterialMap).isEmpty();
         } catch (RuntimeException scanFailure) {
            materialMapsAvailable = false;
         }
      }

      return materialMapsAvailable;
   }

   public static int specularTextureOrDefault(int defaultTextureId) {
      sg.MaterialTextureMaps.Maps maps = mapsByBaseTexture.get(RenderSystem.getShaderTexture(0));
      return maps == null ? defaultTextureId : maps.specular;
   }

   private static void uploadTextureRegion(
      int textureId,
      ResourceLocation resourceId,
      int x,
      int y,
      int width,
      int height,
      int mipLevels
   ) {
      ResourceManager resourceManager = Minecraft.getInstance().getResourceManager();
      Optional<Resource> resource = resourceManager.getResource(resourceId);
      if (!resource.isEmpty()) {
         NativeImage image = null;

         label142: {
            try (InputStream imageStream = resource.get().open()) {
               image = NativeImage.read(imageStream);
               if (image.getWidth() == width && image.getHeight() >= height) {
                  GlStateManager._bindTexture(textureId);
                  NativeImage[] mipImages = MipmapGenerator.generateMipLevels(
                     new NativeImage[]{image}, mipLevels
                  );

                  for (int uploadMipLevel = 0; uploadMipLevel < mipImages.length; uploadMipLevel++) {
                     mipImages[uploadMipLevel]
                        .upload(
                           uploadMipLevel,
                           x >> uploadMipLevel,
                           y >> uploadMipLevel,
                           0,
                           0,
                           Math.max(1, width >> uploadMipLevel),
                           Math.max(1, height >> uploadMipLevel),
                           false
                        );
                  }

                  for (int closeMipLevel = 1; closeMipLevel < mipImages.length; closeMipLevel++) {
                     mipImages[closeMipLevel].close();
                  }
                  break label142;
               }
            } catch (IOException | RuntimeException uploadFailure) {
               return;
            } finally {
               if (image != null) {
                  image.close();
               }
            }

            return;
         }
      }
   }

   public static void uploadSpriteMaps(int baseTextureId, TextureAtlasSprite sprite, int mipLevels) {
      sg.MaterialTextureMaps.Maps maps = mapsByBaseTexture.get(baseTextureId);
      if (maps != null && hasMaterialMaps()) {
         ResourceLocation spriteId = sprite.contents().name();
         int width = sprite.contents().width();
         int height = sprite.contents().height();
         uploadTextureRegion(
            maps.normals,
            TEXTURE_FILES.idToFile(withSpriteSuffix(spriteId, NORMAL_SPRITE_SUFFIX)),
            sprite.getX(),
            sprite.getY(),
            width,
            height,
            mipLevels
         );
         uploadTextureRegion(
            maps.specular,
            TEXTURE_FILES.idToFile(withSpriteSuffix(spriteId, SPECULAR_SPRITE_SUFFIX)),
            sprite.getX(),
            sprite.getY(),
            width,
            height,
            mipLevels
         );
         GlStateManager._bindTexture(baseTextureId);
      }
   }

   private static boolean isMaterialMap(ResourceLocation resourceId) {
      return resourceId.getPath().endsWith(NORMAL_FILE_SUFFIX) || resourceId.getPath().endsWith(SPECULAR_FILE_SUFFIX);
   }

   public static void loadTextureMaps(int baseTextureId, ResourceLocation resourceId, int width, int height) {
      if (resourceId != null && hasMaterialMaps()) {
         ResourceManager resourceManager = Minecraft.getInstance().getResourceManager();
         ResourceLocation normalResource = withTextureSuffix(resourceId, NORMAL_TEXTURE_SUFFIX);
         ResourceLocation specularResource = withTextureSuffix(resourceId, SPECULAR_TEXTURE_SUFFIX);
         boolean hasMaps = normalResource != null
               && resourceManager.getResource(normalResource).isPresent()
            || specularResource != null && resourceManager.getResource(specularResource).isPresent();
         if (!hasMaps) {
            release(baseTextureId);
         } else {
            sg.MaterialTextureMaps.Maps maps = mapsByBaseTexture.get(baseTextureId);
            if (maps == null) {
               maps = new sg.MaterialTextureMaps.Maps(TextureUtil.generateTextureId(), TextureUtil.generateTextureId());
               mapsByBaseTexture.put(baseTextureId, maps);
            }

            allocateTexture(maps.normals, 0, width, height, TEXTURE_NORMAL_COLOR);
            allocateTexture(maps.specular, 0, width, height, 0);
            uploadTextureRegion(maps.normals, normalResource, 0, 0, width, height, 0);
            uploadTextureRegion(maps.specular, specularResource, 0, 0, width, height, 0);
            GlStateManager._bindTexture(baseTextureId);
         }
      }
   }

   public static int normalTextureOrDefault(int defaultTextureId) {
      sg.MaterialTextureMaps.Maps maps = mapsByBaseTexture.get(RenderSystem.getShaderTexture(0));
      return maps == null ? defaultTextureId : maps.normals;
   }

   private static ResourceLocation withSpriteSuffix(ResourceLocation resourceId, String suffix) {
      return ResourceLocation.fromNamespaceAndPath(resourceId.getNamespace(), resourceId.getPath() + suffix);
   }

   private static ResourceLocation withTextureSuffix(ResourceLocation resourceId, String suffix) {
      String path = resourceId.getPath();
      int extensionIndex = path.lastIndexOf(46);
      return extensionIndex < 0
         ? null
         : ResourceLocation.fromNamespaceAndPath(
            resourceId.getNamespace(),
            path.substring(0, extensionIndex)
               + suffix
               + path.substring(extensionIndex)
         );
   }

   private MaterialTextureMaps() {
   }

   private record Maps(int normals, int specular) {
   }
}
