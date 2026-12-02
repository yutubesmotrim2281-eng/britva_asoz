package net.minecraft.client.renderer.texture.atlas;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collection;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceMetadata;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@FunctionalInterface
@OnlyIn(Dist.CLIENT)
public interface SpriteResourceLoader {
   Logger LOGGER = LogUtils.getLogger();

   @Nullable
   SpriteContents loadSprite(ResourceLocation var1, Resource var2);

   static SpriteResourceLoader create(Collection<MetadataSectionType<?>> var0) {
      return (var1, var2) -> {
         ResourceMetadata var3;
         try {
            var3 = var2.metadata().copySections(var0);
         } catch (Exception var9) {
            LOGGER.error("Unable to parse metadata from {}", var1, var9);
            return null;
         }

         NativeImage var4;
         try (InputStream var5 = var2.open()) {
            var4 = NativeImage.read(var5);
         } catch (IOException var11) {
            LOGGER.error("Using missing texture, unable to load {}", var1, var11);
            return null;
         }

         java.util.Optional<net.minecraft.client.resources.metadata.animation.AnimationMetadataSection> var12 = var3.getSection(AnimationMetadataSection.TYPE);
         FrameSize var6;
         if (var12.isPresent()) {
            var6 = ((AnimationMetadataSection)var12.get()).calculateFrameSize(var4.getWidth(), var4.getHeight());
            if (!Mth.isMultipleOf(var4.getWidth(), var6.width()) || !Mth.isMultipleOf(var4.getHeight(), var6.height())) {
               LOGGER.error("Image {} size {},{} is not multiple of frame size {},{}", var1, var4.getWidth(), var4.getHeight(), var6.width(), var6.height());
               var4.close();
               return null;
            }
         } else {
            var6 = new FrameSize(var4.getWidth(), var4.getHeight());
         }

         return new SpriteContents(var1, var6, var4, var3);
      };
   }
}
