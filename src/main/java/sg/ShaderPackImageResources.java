package sg;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.TextureUtil;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL42;
import org.lwjgl.opengl.GL43;
import org.lwjgl.opengl.GL44;

final class ShaderPackImageResources implements AutoCloseable {
   private final List<sg.ShaderPackProperties.ImageSpec> specs;
   private final Map<String, Integer> textureIds = new LinkedHashMap<>();
   private final List<sg.ShaderPackProperties.ImageSpec> clearEachFrame = new ArrayList<>();
   private int width = -1;
   private int height = -1;
   private static final int WRAP_S_CLAMP = 33071;
   private static final int TEXTURE_MAX_LEVEL = 33085;
   private static final int TEXTURE_3D = 32879;
   private static final int WRAP_T_3D_CLAMP = 33071;
   private static final int TEXTURE_WRAP_R = 32882;
   private static final int WRAP_R_CLAMP = 33071;
   private static final int WRAP_T_2D_CLAMP = 33071;

   void clearFrameImages() {
      for (sg.ShaderPackProperties.ImageSpec spec : this.clearEachFrame) {
         this.clearImage(spec, this.textureIds.getOrDefault(spec.name(), 0), false);
      }
   }

   int getTextureId(String name) {
      return this.textureIds.getOrDefault(name, 0);
   }

   List<sg.ShaderPackProperties.ImageSpec> getSpecs() {
      return this.specs;
   }

   @Override
   public void close() {
      this.deleteImages();
   }

   void resize(int width, int height) {
      if (!this.specs.isEmpty() && (width != this.width || height != this.height)) {
         this.width = width;
         this.height = height;
         this.deleteImages();

         for (sg.ShaderPackProperties.ImageSpec spec : this.specs) {
            int imageWidth = spec.relative()
               ? Math.max(1, (int)(width * spec.width()))
               : (int)spec.width();
            int imageHeight = spec.relative()
               ? Math.max(1, (int)(height * spec.height()))
               : (int)spec.height();
            int textureId = TextureUtil.generateTextureId();
            int target = spec.target();
            boolean integerFormat = sg.ShaderTextureFormats.isIntegerFormat(spec.internalFormat());
            GlStateManager._pixelStore(3317, 1);
            GL11.glBindTexture(target, textureId);
            GL11.glTexParameteri(target, 10241, integerFormat ? 9728 : 9729);
            GL11.glTexParameteri(target, 10240, integerFormat ? 9728 : 9729);
            GL11.glTexParameteri(target, 10242, WRAP_S_CLAMP);
            GL11.glTexParameteri(target, TEXTURE_MAX_LEVEL, 0);
            if (target == TEXTURE_3D) {
               GL11.glTexParameteri(target, 10243, WRAP_T_3D_CLAMP);
               GL11.glTexParameteri(target, TEXTURE_WRAP_R, WRAP_R_CLAMP);
               GL42.glTexStorage3D(
                  target,
                  1,
                  spec.internalFormat(),
                  imageWidth,
                  imageHeight,
                  spec.depth()
               );
            } else if (target == 3552) {
               GL42.glTexStorage1D(target, 1, spec.internalFormat(), imageWidth);
            } else {
               GL11.glTexParameteri(target, 10243, WRAP_T_2D_CLAMP);
               GL42.glTexStorage2D(
                  target, 1, spec.internalFormat(), imageWidth, imageHeight
               );
            }

            GL11.glBindTexture(target, 0);
            GlStateManager._pixelStore(3317, 4);
            if (target == 3553) {
               GlStateManager._bindTexture(0);
            }

            this.textureIds.put(spec.name(), textureId);
            this.clearImage(spec, textureId, true);
            if (spec.clear()) {
               this.clearEachFrame.add(spec);
            }
         }
      }
   }

   ShaderPackImageResources(List<sg.ShaderPackProperties.ImageSpec> specs, int width, int height) {
      this.specs = specs;
      this.resize(width, height);
   }

   private void clearImage(sg.ShaderPackProperties.ImageSpec spec, int textureId, boolean force) {
      if (textureId != 0 && (force || spec.clear()) && GL.getCapabilities().GL_ARB_clear_texture) {
         GL44.glClearTexImage(textureId, 0, spec.pixelFormat(), spec.pixelType(), (ByteBuffer)null);
      }
   }

   private void deleteImages() {
      this.textureIds.values().forEach(TextureUtil::releaseTextureId);
      this.textureIds.clear();
      this.clearEachFrame.clear();
   }

   static final class ShaderStorageBuffers implements AutoCloseable {
      private final Map<Integer, Integer> bufferIds = new LinkedHashMap<>();
      private static final int BIND_BASE_TARGET = 37074;
      private static final int ALLOCATION_BIND_TARGET = 37074;
      private static final int ALLOCATION_DATA_TARGET = 37074;
      private static final int BUFFER_USAGE = 35044;
      private static final int UNBIND_TARGET = 37074;

      @Override
      public void close() {
         this.bufferIds.values().forEach(GL15::glDeleteBuffers);
         this.bufferIds.clear();
      }

      ShaderStorageBuffers(Map<Integer, Integer> bufferSizes) {
         bufferSizes.forEach((binding, sizeBytes) -> {
            int bufferId = GL15.glGenBuffers();
            GL15.glBindBuffer(ALLOCATION_BIND_TARGET, bufferId);
            GL15.glBufferData(ALLOCATION_DATA_TARGET, sizeBytes.intValue(), BUFFER_USAGE);
            GL15.glBindBuffer(UNBIND_TARGET, 0);
            this.bufferIds.put(binding, bufferId);
         });
      }

      void bind() {
         this.bufferIds.forEach((binding, bufferId) -> GL43.glBindBufferBase(BIND_BASE_TARGET, binding, bufferId));
      }
   }
}
