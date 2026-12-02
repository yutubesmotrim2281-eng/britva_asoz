package com.mojang.blaze3d.shaders;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.ShaderManager;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.apache.commons.lang3.StringUtils;

@OnlyIn(Dist.CLIENT)
public class CompiledShader implements AutoCloseable {
   private static final int NOT_ALLOCATED = -1;
   private final ResourceLocation id;
   private int shaderId;

   public int getShaderId() {
      return this.shaderId;
   }

   private CompiledShader(int arg0_m5cde2c801c2fb3b6, ResourceLocation arg1_m5cde2c801c2fb3b6) {
      this.id = arg1_m5cde2c801c2fb3b6;
      this.shaderId = arg0_m5cde2c801c2fb3b6;
   }

   @Override
   public void close() {
      if (this.shaderId == -1) {
         throw new IllegalStateException("Already closed");
      }

      RenderSystem.assertOnRenderThread();
      GlStateManager.glDeleteShader(this.shaderId);
      this.shaderId = -1;
   }

   public static CompiledShader compile(ResourceLocation arg0_m9a35fdb30d29d1ad, CompiledShader.Type arg1_m9a35fdb30d29d1ad, String arg2_m9a35fdb30d29d1ad) throws ShaderManager.CompilationException {
      RenderSystem.assertOnRenderThread();
      int local3_1_m9a35fdb30d29d1ad = GlStateManager.glCreateShader(arg1_m9a35fdb30d29d1ad.glType());
      GlStateManager.glShaderSource(local3_1_m9a35fdb30d29d1ad, arg2_m9a35fdb30d29d1ad);
      GlStateManager.glCompileShader(local3_1_m9a35fdb30d29d1ad);
      if (GlStateManager.glGetShaderi(local3_1_m9a35fdb30d29d1ad, 35713) == 0) {
         String local4_2_m9a35fdb30d29d1ad = StringUtils.trim(GlStateManager.glGetShaderInfoLog(local3_1_m9a35fdb30d29d1ad, 32768));
         throw new ShaderManager.CompilationException(
            "Couldn't compile " + arg1_m9a35fdb30d29d1ad.getName() + " shader (" + arg0_m9a35fdb30d29d1ad + ") : " + local4_2_m9a35fdb30d29d1ad
         );
      } else {
         return new CompiledShader(local3_1_m9a35fdb30d29d1ad, arg0_m9a35fdb30d29d1ad);
      }
   }

   public ResourceLocation getId() {
      return this.id;
   }

   @OnlyIn(Dist.CLIENT)
   public enum Type {
      VERTEX("vertex", ".vsh", 35633),
      FRAGMENT("fragment", ".fsh", 35632);

      private static final CompiledShader.Type[] TYPES = values();
      private final String name;
      private final String extension;
      private final int glType;

      Type(String arg2_m60ae89a43b11c49d, String arg3_m60ae89a43b11c49d, int arg4_m60ae89a43b11c49d) {
         this.name = arg2_m60ae89a43b11c49d;
         this.extension = arg3_m60ae89a43b11c49d;
         this.glType = arg4_m60ae89a43b11c49d;
      }

      @Nullable
      public static CompiledShader.Type byLocation(ResourceLocation arg0_me8e97817cf3f8f5a) {
         for (CompiledShader.Type local4_2_me8e97817cf3f8f5a : TYPES) {
            if (arg0_me8e97817cf3f8f5a.getPath().endsWith(local4_2_me8e97817cf3f8f5a.extension)) {
               return local4_2_me8e97817cf3f8f5a;
            }
         }

         return null;
      }

      public String getName() {
         return this.name;
      }

      public int glType() {
         return this.glType;
      }

      public FileToIdConverter idConverter() {
         return new FileToIdConverter("shaders", this.extension);
      }
   }
}
