package net.minecraft.client.renderer.texture.atlas.sources;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.renderer.texture.atlas.SpriteSourceType;
import net.minecraft.client.renderer.texture.atlas.SpriteSources;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.ResourceLocationPattern;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SourceFilter implements SpriteSource {
   public static final MapCodec<SourceFilter> CODEC = RecordCodecBuilder.mapCodec(
      var0 -> var0.group(ResourceLocationPattern.CODEC.fieldOf("pattern").forGetter(var0x -> var0x.filter)).apply(var0, SourceFilter::new)
   );
   private final ResourceLocationPattern filter;

   @Override
   public SpriteSourceType type() {
      return SpriteSources.FILTER;
   }

   @Override
   public void run(ResourceManager var1, SpriteSource.Output var2) {
      var2.removeAll(this.filter.locationPredicate());
   }

   public SourceFilter(ResourceLocationPattern var1) {
      this.filter = var1;
   }
}
