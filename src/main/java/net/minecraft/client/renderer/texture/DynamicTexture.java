package net.minecraft.client.renderer.texture;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Path;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class DynamicTexture extends AbstractTexture implements Dumpable {
   private static final Logger LOGGER = LogUtils.getLogger();
   @Nullable
   private NativeImage pixels;

   @Nullable
   public NativeImage getPixels() {
      return this.pixels;
   }

   @Override
   public void dumpContents(ResourceLocation arg0_m723cfb05a84a104e, Path arg1_m723cfb05a84a104e) throws IOException {
      if (this.pixels != null) {
         String local3_1_m723cfb05a84a104e = arg0_m723cfb05a84a104e.toDebugFileName() + ".png";
         Path local4_2_m723cfb05a84a104e = arg1_m723cfb05a84a104e.resolve(local3_1_m723cfb05a84a104e);
         this.pixels.writeToFile(local4_2_m723cfb05a84a104e);
      }
   }

   public DynamicTexture(int arg0_mf6714e0c5e39ec8b, int arg1_mf6714e0c5e39ec8b, boolean arg2_mf6714e0c5e39ec8b) {
      this.pixels = new NativeImage(arg0_mf6714e0c5e39ec8b, arg1_mf6714e0c5e39ec8b, arg2_mf6714e0c5e39ec8b);
      TextureUtil.prepareImage(this.getId(), this.pixels.getWidth(), this.pixels.getHeight());
   }

   public void upload() {
      if (this.pixels != null) {
         this.bind();
         this.pixels.upload(0, 0, 0, false);
      } else {
         LOGGER.warn("Trying to upload disposed texture {}", this.getId());
      }
   }

   public void setPixels(NativeImage arg0_m2accef968d6102ee) {
      if (this.pixels != null) {
         this.pixels.close();
      }

      this.pixels = arg0_m2accef968d6102ee;
   }

   @Override
   public void close() {
      if (this.pixels != null) {
         this.pixels.close();
         this.releaseId();
         this.pixels = null;
      }
   }

   public DynamicTexture(NativeImage arg0_mcf1e2f7dc3c68112) {
      this.pixels = arg0_mcf1e2f7dc3c68112;
      if (!RenderSystem.isOnRenderThread()) {
         RenderSystem.recordRenderCall(() -> {
            TextureUtil.prepareImage(this.getId(), this.pixels.getWidth(), this.pixels.getHeight());
            this.upload();
         });
      } else {
         TextureUtil.prepareImage(this.getId(), this.pixels.getWidth(), this.pixels.getHeight());
         this.upload();
      }
   }
}
