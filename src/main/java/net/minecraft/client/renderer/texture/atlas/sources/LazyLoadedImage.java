package net.minecraft.client.renderer.texture.atlas.sources;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class LazyLoadedImage {
   private final ResourceLocation id;
   private final Resource resource;
   private final AtomicReference<NativeImage> image = new AtomicReference<>();
   private final AtomicInteger referenceCount;

   public LazyLoadedImage(ResourceLocation arg0_ma64211ca6a102151, Resource arg1_ma64211ca6a102151, int arg2_ma64211ca6a102151) {
      this.id = arg0_ma64211ca6a102151;
      this.resource = arg1_ma64211ca6a102151;
      this.referenceCount = new AtomicInteger(arg2_ma64211ca6a102151);
   }

   public NativeImage get() throws IOException {
      NativeImage local1_1_m286f0a9b9639d30a = this.image.get();
      if (local1_1_m286f0a9b9639d30a == null) {
         synchronized (this) {
            local1_1_m286f0a9b9639d30a = this.image.get();
            if (local1_1_m286f0a9b9639d30a == null) {
               try (InputStream local3_4_m286f0a9b9639d30a = this.resource.open()) {
                  local1_1_m286f0a9b9639d30a = NativeImage.read(local3_4_m286f0a9b9639d30a);
                  this.image.set(local1_1_m286f0a9b9639d30a);
               } catch (IOException local3_13_m286f0a9b9639d30a) {
                  throw new IOException("Failed to load image " + this.id, local3_13_m286f0a9b9639d30a);
               }
            }
         }
      }

      return local1_1_m286f0a9b9639d30a;
   }

   public void release() {
      int local1_1_maae770cc676e1e5d = this.referenceCount.decrementAndGet();
      if (local1_1_maae770cc676e1e5d <= 0) {
         NativeImage local2_2_maae770cc676e1e5d = this.image.getAndSet(null);
         if (local2_2_maae770cc676e1e5d != null) {
            local2_2_maae770cc676e1e5d.close();
         }
      }
   }
}
