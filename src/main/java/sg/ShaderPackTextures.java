package sg;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.system.MemoryUtil;

final class ShaderPackTextures implements AutoCloseable {
   private final List<Integer> ownedTextureIds = new ArrayList<>();
   private final int noiseResolution;
   final int flatNormalTexture;
   final int transparentTexture;
   final int whiteTexture;
   private int noiseTexture = -1;
   private static final float FLAT_NORMAL_RED = 0.5F;
   private static final float FLAT_NORMAL_GREEN = 0.5F;
   private static final int NOISE_INTERNAL_FORMAT = 32849;
   private static final String RAW_TEXTURE_PREFIX = "TEXTURE_";
   private static final String RESOURCE_NAMESPACE_SEPARATOR = ":";
   private static final String ABSOLUTE_PATH_PREFIX = "/";
   private static final int IMAGE_WRAP_S_CLAMP = 33071;
   private static final int IMAGE_WRAP_T_CLAMP = 33071;
   private static final String TEXTURE_METADATA_CHECK_KEY = "texture";
   private static final String TEXTURE_METADATA_KEY = "texture";
   private static final String BLUR_CHECK_KEY = "blur";
   private static final String BLUR_KEY = "blur";
   private static final String CLAMP_CHECK_KEY = "clamp";
   private static final String CLAMP_KEY = "clamp";
   private static final String TEXTURE_1D_NAME = "TEXTURE_1D";
   private static final String TEXTURE_2D_NAME = "TEXTURE_2D";
   private static final String TEXTURE_3D_NAME = "TEXTURE_3D";
   private static final String TEXTURE_RECTANGLE_NAME = "TEXTURE_RECTANGLE";
   private static final int TEXTURE_3D_TARGET = 32879;
   private static final int TEXTURE_RECTANGLE_TARGET = 34037;
   private static final int RAW_WRAP_CLAMP = 33071;
   private static final int RECTANGLE_WRAP_EXCEPTION_TARGET = 34037;
   private static final int TEXTURE_WRAP_R_PARAMETER = 32882;
   private static final float SOLID_ALPHA_SCALE = 255.0F;
   private static final float SOLID_RED_SCALE = 255.0F;
   private static final float SOLID_GREEN_SCALE = 255.0F;
   private static final float SOLID_BLUE_SCALE = 255.0F;

   sg.ShaderPackTextures.Loaded load(sg.ShaderPackResources resources, String definition) {
      List<String> tokens = sg.OrderedPropertiesParser.splitWords(definition);
      if (tokens.isEmpty()) {
         return null;
      }

      String path = tokens.get(0);

      try {
         if (tokens.size() > 1 && tokens.get(1).toUpperCase(Locale.ROOT).startsWith(RAW_TEXTURE_PREFIX)) {
            return this.loadRawTexture(resources, path, tokens);
         }

         byte[] bytes = path.contains(RESOURCE_NAMESPACE_SEPARATOR) && !path.startsWith(ABSOLUTE_PATH_PREFIX)
            ? readMinecraftResource(path)
            : resources.readBytes(path);
         if (bytes == null) {
            return null;
         }

         try (NativeImage image = NativeImage.read(new ByteArrayInputStream(bytes))) {
            int textureId = TextureUtil.generateTextureId();
            this.ownedTextureIds.add(textureId);
            sg.ShaderPackTextures.Filter filter = readFilter(resources, path);
            GlStateManager._bindTexture(0);
            GlStateManager._bindTexture(textureId);
            TextureUtil.prepareImage(textureId, 0, image.getWidth(), image.getHeight());
            image.upload(0, 0, 0, false);
            GlStateManager._bindTexture(textureId);
            GlStateManager._texParameter(3553, 10241, filter.blur ? 9729 : 9728);
            GlStateManager._texParameter(3553, 10240, filter.blur ? 9729 : 9728);
            GlStateManager._texParameter(3553, 10242, filter.clamp ? IMAGE_WRAP_S_CLAMP : 10497);
            GlStateManager._texParameter(3553, 10243, filter.clamp ? IMAGE_WRAP_T_CLAMP : 10497);
            GlStateManager._bindTexture(0);
            return new sg.ShaderPackTextures.Loaded(textureId, 3553);
         }
      } catch (IOException | RuntimeException ignored) {
         return null;
      }
   }

   private static sg.ShaderPackTextures.Filter readFilter(sg.ShaderPackResources resources, String path) {
      String metadata = resources.readUtf8(path + ".mcmeta");
      if (metadata == null) {
         return new sg.ShaderPackTextures.Filter(true, false);
      }

      try {
         JsonObject root = JsonParser.parseString(metadata).getAsJsonObject();
         JsonObject textureMetadata = root.has(TEXTURE_METADATA_CHECK_KEY) ? root.getAsJsonObject(TEXTURE_METADATA_KEY) : new JsonObject();
         boolean blur = !textureMetadata.has(BLUR_CHECK_KEY) || textureMetadata.get(BLUR_KEY).getAsBoolean();
         boolean clamp = textureMetadata.has(CLAMP_CHECK_KEY) && textureMetadata.get(CLAMP_KEY).getAsBoolean();
         return new sg.ShaderPackTextures.Filter(blur, clamp);
      } catch (RuntimeException ignored) {
         return new sg.ShaderPackTextures.Filter(false, false);
      }
   }

   private static byte[] readMinecraftResource(String path) {
      ResourceLocation location = ResourceLocation.tryParse(path);
      if (location == null) {
         return null;
      }

      try (InputStream input = Minecraft.getInstance().getResourceManager().open(location)) {
         return input.readAllBytes();
      } catch (IOException ignored) {
         return null;
      }
   }

   @Override
   public void close() {
      for (int textureId : this.ownedTextureIds) {
         TextureUtil.releaseTextureId(textureId);
      }

      this.ownedTextureIds.clear();
   }

   private int createNoiseTexture() {
      int resolution = this.noiseResolution;
      ByteBuffer pixels = MemoryUtil.memAlloc(resolution * resolution * 3);
      Random random = new Random(0L);

      for (int index = 0;
         index < resolution * resolution * 3;
         index++
      ) {
         pixels.put((byte)random.nextInt(256));
      }

      pixels.flip();
      int textureId = TextureUtil.generateTextureId();
      this.ownedTextureIds.add(textureId);
      GlStateManager._bindTexture(0);
      GlStateManager._bindTexture(textureId);
      GlStateManager._texParameter(3553, 10241, 9729);
      GlStateManager._texParameter(3553, 10240, 9729);
      GlStateManager._texParameter(3553, 10242, 10497);
      GlStateManager._texParameter(3553, 10243, 10497);
      GlStateManager._pixelStore(3317, 1);
      GL11.glTexImage2D(3553, 0, NOISE_INTERNAL_FORMAT, resolution, resolution, 0, 6407, 5121, pixels);
      GlStateManager._pixelStore(3317, 4);
      GlStateManager._bindTexture(0);
      MemoryUtil.memFree(pixels);
      return textureId;
   }

   private int createSolidTexture(float red, float green, float blue, float alpha) {
      int textureId = TextureUtil.generateTextureId();
      this.ownedTextureIds.add(textureId);

      try (NativeImage image = new NativeImage(1, 1, false)) {
         image.setPixel(
            0,
            0,
            (int)(alpha * SOLID_ALPHA_SCALE) << 24
               | (int)(red * SOLID_RED_SCALE) << 16
               | (int)(green * SOLID_GREEN_SCALE) << 8
               | (int)(blue * SOLID_BLUE_SCALE)
         );
         GlStateManager._bindTexture(0);
         GlStateManager._bindTexture(textureId);
         GlStateManager._texParameter(3553, 10241, 9728);
         GlStateManager._texParameter(3553, 10240, 9728);
         TextureUtil.prepareImage(textureId, 0, 1, 1);
         image.upload(0, 0, 0, false);
         GlStateManager._bindTexture(0);
      }

      return textureId;
   }

   ShaderPackTextures(int noiseResolution) {
      this.noiseResolution = Math.max(1, noiseResolution);
      this.flatNormalTexture = this.createSolidTexture(FLAT_NORMAL_RED, FLAT_NORMAL_GREEN, 1.0F, 1.0F);
      this.transparentTexture = this.createSolidTexture(0.0F, 0.0F, 0.0F, 0.0F);
      this.whiteTexture = this.createSolidTexture(1.0F, 1.0F, 1.0F, 1.0F);
   }

   private sg.ShaderPackTextures.Loaded loadRawTexture(sg.ShaderPackResources resources, String path, List<String> tokens) throws IOException {
      String targetName = tokens.get(1).toUpperCase(Locale.ROOT);
      int target;
      int dimensions;
      switch (targetName) {
         case TEXTURE_1D_NAME:
            target = 3552;
            dimensions = 1;
            break;
         case TEXTURE_2D_NAME:
            target = 3553;
            dimensions = 2;
            break;
         case TEXTURE_3D_NAME:
            target = TEXTURE_3D_TARGET;
            dimensions = 3;
            break;
         case TEXTURE_RECTANGLE_NAME:
            target = TEXTURE_RECTANGLE_TARGET;
            dimensions = 2;
            break;
         default:
            return null;
      }

      if (tokens.size() < 3 + dimensions + 2) {
         return null;
      }

      int internalFormat = sg.ShaderTextureFormats.parseInternalFormat(tokens.get(2));
      int width = Integer.parseInt(tokens.get(3));
      int height = dimensions > 1 ? Integer.parseInt(tokens.get(4)) : 1;
      int depth = dimensions > 2 ? Integer.parseInt(tokens.get(5)) : 1;
      int pixelFormat = sg.ShaderTextureFormats.parsePixelFormat(tokens.get(3 + dimensions));
      int pixelType = sg.ShaderTextureFormats.parsePixelType(tokens.get(4 + dimensions));
      byte[] bytes = resources.readBytes(path);
      if (bytes != null && pixelFormat >= 0 && pixelType >= 0) {
         ByteBuffer pixels = MemoryUtil.memAlloc(bytes.length);
         pixels.put(bytes).flip();
         int textureId = TextureUtil.generateTextureId();
         this.ownedTextureIds.add(textureId);
         sg.ShaderPackTextures.Filter filter = readFilter(resources, path);
         int wrap = filter.clamp ? RAW_WRAP_CLAMP : 10497;
         int samplingFilter = filter.blur ? 9729 : 9728;
         GlStateManager._pixelStore(3317, 1);

         try {
            GL11.glBindTexture(target, textureId);
            GL11.glTexParameteri(target, 10241, samplingFilter);
            GL11.glTexParameteri(target, 10240, samplingFilter);
            GL11.glTexParameteri(target, 10242, wrap);
            if (dimensions > 1 && target != RECTANGLE_WRAP_EXCEPTION_TARGET) {
               GL11.glTexParameteri(target, 10243, wrap);
            }

            if (dimensions > 2) {
               GL11.glTexParameteri(target, TEXTURE_WRAP_R_PARAMETER, wrap);
               GL12.glTexImage3D(
                  target,
                  0,
                  internalFormat,
                  width,
                  height,
                  depth,
                  0,
                  pixelFormat,
                  pixelType,
                  pixels
               );
            } else if (dimensions > 1) {
               GL11.glTexImage2D(
                  target,
                  0,
                  internalFormat,
                  width,
                  height,
                  0,
                  pixelFormat,
                  pixelType,
                  pixels
               );
            } else {
               GL11.glTexImage1D(
                  target,
                  0,
                  internalFormat,
                  width,
                  0,
                  pixelFormat,
                  pixelType,
                  pixels
               );
            }

            GL11.glBindTexture(target, 0);
            if (target == 3553) {
               GlStateManager._bindTexture(0);
            }
         } finally {
            GlStateManager._pixelStore(3317, 4);
            MemoryUtil.memFree(pixels);
         }

         return new sg.ShaderPackTextures.Loaded(textureId, target);
      } else {
         return null;
      }
   }

   int noiseTexture(sg.ShaderPackDefinition pack) {
      if (this.noiseTexture < 0) {
         sg.ShaderPackTextures.Loaded loadedNoise = pack.properties.noiseTexture == null
            ? null
            : this.load(pack.resources, pack.properties.noiseTexture);
         this.noiseTexture = loadedNoise != null ? loadedNoise.id() : this.createNoiseTexture();
      }

      return this.noiseTexture;
   }

   private record Filter(boolean blur, boolean clamp) {
   }

   record Loaded(int id, int target) {
   }
}
