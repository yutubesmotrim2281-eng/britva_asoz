package net.minecraft.client.renderer.texture;

import java.io.IOException;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SimpleTexture extends ReloadableTexture {
   @Override
   public TextureContents loadContents(ResourceManager var1) throws IOException {
      return TextureContents.load(var1, this.resourceId());
   }

   public SimpleTexture(ResourceLocation var1) {
      super(var1);
   }
}
