package net.minecraft.client.renderer.texture;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import javax.annotation.Nullable;
import net.minecraft.client.resources.metadata.texture.TextureMetadataSection;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record TextureContents(NativeImage image, @Nullable TextureMetadataSection metadata) implements Closeable {
   public boolean blur() {
      return this.metadata != null ? this.metadata.blur() : false;
   }

   public static TextureContents load(ResourceManager var0, ResourceLocation var1) throws IOException {
      Resource var2 = var0.getResourceOrThrow(var1);

      NativeImage var3;
      try (InputStream var4 = var2.open()) {
         var3 = NativeImage.read(var4);
      }

      TextureMetadataSection var9 = var2.metadata().getSection(TextureMetadataSection.TYPE).orElse(null);
      return new TextureContents(var3, var9);
   }

   public static TextureContents createMissing() {
      return new TextureContents(MissingTextureAtlasSprite.generateMissingImage(), null);
   }

   @Override
   public void close() {
      this.image.close();
   }

   public boolean clamp() {
      return this.metadata != null ? this.metadata.clamp() : false;
   }
}
