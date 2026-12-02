package net.minecraft.client.renderer.texture.atlas.sources;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.atlas.SpriteResourceLoader;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.renderer.texture.atlas.SpriteSourceType;
import net.minecraft.client.renderer.texture.atlas.SpriteSources;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceMetadata;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class Unstitcher implements SpriteSource {
   static final Logger LOGGER = LogUtils.getLogger();
   public static final MapCodec<Unstitcher> CODEC = RecordCodecBuilder.mapCodec(
      arg0_mc9d0ac7510333aa6 -> arg0_mc9d0ac7510333aa6.group(
            ResourceLocation.CODEC.fieldOf("resource").forGetter(arg0_ma4ca9a6e4518e50b -> arg0_ma4ca9a6e4518e50b.resource),
            ExtraCodecs.nonEmptyList(Unstitcher.Region.CODEC.listOf()).fieldOf("regions").forGetter(arg0_mc6b92e8741a31157 -> arg0_mc6b92e8741a31157.regions),
            Codec.DOUBLE.optionalFieldOf("divisor_x", 1.0).forGetter(arg0_m9eafa01557d27a63 -> arg0_m9eafa01557d27a63.xDivisor),
            Codec.DOUBLE.optionalFieldOf("divisor_y", 1.0).forGetter(arg0_mfc454f24510a19e2 -> arg0_mfc454f24510a19e2.yDivisor)
         )
         .apply(arg0_mc9d0ac7510333aa6, Unstitcher::new)
   );
   private final ResourceLocation resource;
   private final List<Unstitcher.Region> regions;
   private final double xDivisor;
   private final double yDivisor;

   @Override
   public SpriteSourceType type() {
      return SpriteSources.UNSTITCHER;
   }

   @Override
   public void run(ResourceManager arg0_m13dad5b200f450a2, SpriteSource.Output arg1_m13dad5b200f450a2) {
      ResourceLocation local3_1_m13dad5b200f450a2 = TEXTURE_ID_CONVERTER.idToFile(this.resource);
      Optional<Resource> local4_2_m13dad5b200f450a2 = arg0_m13dad5b200f450a2.getResource(local3_1_m13dad5b200f450a2);
      if (local4_2_m13dad5b200f450a2.isPresent()) {
         LazyLoadedImage local5_3_m13dad5b200f450a2 = new LazyLoadedImage(local3_1_m13dad5b200f450a2, local4_2_m13dad5b200f450a2.get(), this.regions.size());

         for (Unstitcher.Region local7_5_m13dad5b200f450a2 : this.regions) {
            arg1_m13dad5b200f450a2.add(
               local7_5_m13dad5b200f450a2.sprite,
               new Unstitcher.RegionInstance(local5_3_m13dad5b200f450a2, local7_5_m13dad5b200f450a2, this.xDivisor, this.yDivisor)
            );
         }
      } else {
         LOGGER.warn("Missing sprite: {}", local3_1_m13dad5b200f450a2);
      }
   }

   public Unstitcher(
      ResourceLocation arg0_m6e8bf5552de565cd, List<Unstitcher.Region> arg1_m6e8bf5552de565cd, double arg2_m6e8bf5552de565cd, double arg3_m6e8bf5552de565cd
   ) {
      this.resource = arg0_m6e8bf5552de565cd;
      this.regions = arg1_m6e8bf5552de565cd;
      this.xDivisor = arg2_m6e8bf5552de565cd;
      this.yDivisor = arg3_m6e8bf5552de565cd;
   }

   @OnlyIn(Dist.CLIENT)
   record Region(ResourceLocation sprite, double x, double y, double width, double height) {
      public static final Codec<Unstitcher.Region> CODEC = RecordCodecBuilder.create(
         arg0_m7ff3502c597e0d0d -> arg0_m7ff3502c597e0d0d.group(
               ResourceLocation.CODEC.fieldOf("sprite").forGetter(Unstitcher.Region::sprite),
               Codec.DOUBLE.fieldOf("x").forGetter(Unstitcher.Region::x),
               Codec.DOUBLE.fieldOf("y").forGetter(Unstitcher.Region::y),
               Codec.DOUBLE.fieldOf("width").forGetter(Unstitcher.Region::width),
               Codec.DOUBLE.fieldOf("height").forGetter(Unstitcher.Region::height)
            )
            .apply(arg0_m7ff3502c597e0d0d, Unstitcher.Region::new)
      );
   }

   @OnlyIn(Dist.CLIENT)
   static class RegionInstance implements SpriteSource.SpriteSupplier {
      private final LazyLoadedImage image;
      private final Unstitcher.Region region;
      private final double xDivisor;
      private final double yDivisor;

      @Override
      public void discard() {
         this.image.release();
      }

      RegionInstance(
         LazyLoadedImage arg0_mf35e0056e1586dc1, Unstitcher.Region arg1_mf35e0056e1586dc1, double arg2_mf35e0056e1586dc1, double arg3_mf35e0056e1586dc1
      ) {
         this.image = arg0_mf35e0056e1586dc1;
         this.region = arg1_mf35e0056e1586dc1;
         this.xDivisor = arg2_mf35e0056e1586dc1;
         this.yDivisor = arg3_mf35e0056e1586dc1;
      }

      public SpriteContents apply(SpriteResourceLoader arg0_md4e7591217e612a2) {
         try {
            NativeImage local2_1_md4e7591217e612a2 = this.image.get();
            double local3_2_md4e7591217e612a2 = local2_1_md4e7591217e612a2.getWidth() / this.xDivisor;
            double local5_3_md4e7591217e612a2 = local2_1_md4e7591217e612a2.getHeight() / this.yDivisor;
            int local7_4_md4e7591217e612a2 = Mth.floor(this.region.x * local3_2_md4e7591217e612a2);
            int local8_5_md4e7591217e612a2 = Mth.floor(this.region.y * local5_3_md4e7591217e612a2);
            int local9_6_md4e7591217e612a2 = Mth.floor(this.region.width * local3_2_md4e7591217e612a2);
            int local10_7_md4e7591217e612a2 = Mth.floor(this.region.height * local5_3_md4e7591217e612a2);
            NativeImage local11_8_md4e7591217e612a2 = new NativeImage(NativeImage.Format.RGBA, local9_6_md4e7591217e612a2, local10_7_md4e7591217e612a2, false);
            local2_1_md4e7591217e612a2.copyRect(
               local11_8_md4e7591217e612a2,
               local7_4_md4e7591217e612a2,
               local8_5_md4e7591217e612a2,
               0,
               0,
               local9_6_md4e7591217e612a2,
               local10_7_md4e7591217e612a2,
               false,
               false
            );
            return new SpriteContents(
               this.region.sprite, new FrameSize(local9_6_md4e7591217e612a2, local10_7_md4e7591217e612a2), local11_8_md4e7591217e612a2, ResourceMetadata.EMPTY
            );
         } catch (Exception local2_11_md4e7591217e612a2) {
            Unstitcher.LOGGER.error("Failed to unstitch region {}", this.region.sprite, local2_11_md4e7591217e612a2);
         } finally {
            this.image.release();
         }

         return MissingTextureAtlasSprite.create();
      }
   }
}
