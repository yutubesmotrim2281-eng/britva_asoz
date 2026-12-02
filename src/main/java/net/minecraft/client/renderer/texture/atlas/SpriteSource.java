package net.minecraft.client.renderer.texture.atlas;

import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public interface SpriteSource {
   FileToIdConverter TEXTURE_ID_CONVERTER = new FileToIdConverter("textures", ".png");

   SpriteSourceType type();

   void run(ResourceManager var1, SpriteSource.Output var2);

   @OnlyIn(Dist.CLIENT)
   interface Output {
      default void add(ResourceLocation var1, Resource var2) {
         this.add(var1, var2x -> var2x.loadSprite(var1, var2));
      }

      void removeAll(Predicate<ResourceLocation> var1);

      void add(ResourceLocation var1, SpriteSource.SpriteSupplier var2);
   }

   @OnlyIn(Dist.CLIENT)
   interface SpriteSupplier extends Function<SpriteResourceLoader, SpriteContents> {
      default void discard() {
      }
   }
}
