package net.minecraft.client.renderer.texture.atlas.sources;

import com.google.common.base.Suppliers;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.function.IntUnaryOperator;
import java.util.function.Supplier;
import javax.annotation.Nullable;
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
import net.minecraft.util.ARGB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class PalettedPermutations implements SpriteSource {
   static final Logger LOGGER = LogUtils.getLogger();
   public static final MapCodec<PalettedPermutations> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m8ad20bc454d4a171 -> arg0_m8ad20bc454d4a171.group(
            Codec.list(ResourceLocation.CODEC).fieldOf("textures").forGetter(arg0_m468e55420d3440c5 -> arg0_m468e55420d3440c5.textures),
            ResourceLocation.CODEC.fieldOf("palette_key").forGetter(arg0_mf21cfb1e674820fd -> arg0_mf21cfb1e674820fd.paletteKey),
            Codec.unboundedMap(Codec.STRING, ResourceLocation.CODEC)
               .fieldOf("permutations")
               .forGetter(arg0_ma897b90ff9527417 -> arg0_ma897b90ff9527417.permutations)
         )
         .apply(arg0_m8ad20bc454d4a171, PalettedPermutations::new)
   );
   private final List<ResourceLocation> textures;
   private final Map<String, ResourceLocation> permutations;
   private final ResourceLocation paletteKey;

   private static int[] loadPaletteEntryFromImage(ResourceManager arg0_mb8aa8487ee53c3d2, ResourceLocation arg1_mb8aa8487ee53c3d2) {
      Optional<Resource> local2_1_mb8aa8487ee53c3d2 = arg0_mb8aa8487ee53c3d2.getResource(TEXTURE_ID_CONVERTER.idToFile(arg1_mb8aa8487ee53c3d2));
      if (local2_1_mb8aa8487ee53c3d2.isEmpty()) {
         LOGGER.error("Failed to load palette image {}", arg1_mb8aa8487ee53c3d2);
         throw new IllegalArgumentException();
      }

      try (
         InputStream local4_3_mb8aa8487ee53c3d2 = local2_1_mb8aa8487ee53c3d2.get().open();
         NativeImage local5_4_mb8aa8487ee53c3d2 = NativeImage.read(local4_3_mb8aa8487ee53c3d2);
      ) {
         return local5_4_mb8aa8487ee53c3d2.getPixels();
      } catch (Exception local3_20_mb8aa8487ee53c3d2) {
         LOGGER.error("Couldn't load texture {}", arg1_mb8aa8487ee53c3d2, local3_20_mb8aa8487ee53c3d2);
         throw new IllegalArgumentException();
      }
   }

   @Override
   public SpriteSourceType type() {
      return SpriteSources.PALETTED_PERMUTATIONS;
   }

   private PalettedPermutations(
      List<ResourceLocation> arg0_ma9d6e94bdad58151, ResourceLocation arg1_ma9d6e94bdad58151, Map<String, ResourceLocation> arg2_ma9d6e94bdad58151
   ) {
      this.textures = arg0_ma9d6e94bdad58151;
      this.permutations = arg2_ma9d6e94bdad58151;
      this.paletteKey = arg1_ma9d6e94bdad58151;
   }

   private static IntUnaryOperator createPaletteMapping(int[] arg0_m4d505bc5b37f71aa, int[] arg1_m4d505bc5b37f71aa) {
      if (arg1_m4d505bc5b37f71aa.length != arg0_m4d505bc5b37f71aa.length) {
         LOGGER.warn("Palette mapping has different sizes: {} and {}", arg0_m4d505bc5b37f71aa.length, arg1_m4d505bc5b37f71aa.length);
         throw new IllegalArgumentException();
      }

      Int2IntMap local2_2_m4d505bc5b37f71aa = new Int2IntOpenHashMap(arg1_m4d505bc5b37f71aa.length);

      for (int local3_3_m4d505bc5b37f71aa = 0; local3_3_m4d505bc5b37f71aa < arg0_m4d505bc5b37f71aa.length; local3_3_m4d505bc5b37f71aa++) {
         int local4_4_m4d505bc5b37f71aa = arg0_m4d505bc5b37f71aa[local3_3_m4d505bc5b37f71aa];
         if (ARGB.alpha(local4_4_m4d505bc5b37f71aa) != 0) {
            local2_2_m4d505bc5b37f71aa.put(ARGB.transparent(local4_4_m4d505bc5b37f71aa), arg1_m4d505bc5b37f71aa[local3_3_m4d505bc5b37f71aa]);
         }
      }

      return arg1_me2e0b334af010e82 -> {
         int local2_1_me2e0b334af010e82 = ARGB.alpha(arg1_me2e0b334af010e82);
         if (local2_1_me2e0b334af010e82 == 0) {
            return arg1_me2e0b334af010e82;
         }

         int local3_3_me2e0b334af010e82 = ARGB.transparent(arg1_me2e0b334af010e82);
         int local4_4_me2e0b334af010e82 = local2_2_m4d505bc5b37f71aa.getOrDefault(local3_3_me2e0b334af010e82, ARGB.opaque(local3_3_me2e0b334af010e82));
         int local5_5_me2e0b334af010e82 = ARGB.alpha(local4_4_me2e0b334af010e82);
         return ARGB.color(local2_1_me2e0b334af010e82 * local5_5_me2e0b334af010e82 / 255, local4_4_me2e0b334af010e82);
      };
   }

   @Override
   public void run(ResourceManager arg0_m1d443775cd1e9de8, SpriteSource.Output arg1_m1d443775cd1e9de8) {
      Supplier<int[]> local3_1_m1d443775cd1e9de8 = Suppliers.memoize(() -> loadPaletteEntryFromImage(arg0_m1d443775cd1e9de8, this.paletteKey));
      Map<String, Supplier<IntUnaryOperator>> local4_2_m1d443775cd1e9de8 = new HashMap<>();
      this.permutations
         .forEach(
            (arg3_m91315225e5ef3d96, arg4_m91315225e5ef3d96) -> local4_2_m1d443775cd1e9de8.put(
               arg3_m91315225e5ef3d96,
               Suppliers.memoize(
                  () -> createPaletteMapping(local3_1_m1d443775cd1e9de8.get(), loadPaletteEntryFromImage(arg0_m1d443775cd1e9de8, arg4_m91315225e5ef3d96))
               )
            )
         );

      for (ResourceLocation local6_4_m1d443775cd1e9de8 : this.textures) {
         ResourceLocation local7_5_m1d443775cd1e9de8 = TEXTURE_ID_CONVERTER.idToFile(local6_4_m1d443775cd1e9de8);
         Optional<Resource> local8_6_m1d443775cd1e9de8 = arg0_m1d443775cd1e9de8.getResource(local7_5_m1d443775cd1e9de8);
         if (local8_6_m1d443775cd1e9de8.isEmpty()) {
            LOGGER.warn("Unable to find texture {}", local7_5_m1d443775cd1e9de8);
         } else {
            LazyLoadedImage local9_8_m1d443775cd1e9de8 = new LazyLoadedImage(
               local7_5_m1d443775cd1e9de8, local8_6_m1d443775cd1e9de8.get(), local4_2_m1d443775cd1e9de8.size()
            );

            for (Entry<String, Supplier<IntUnaryOperator>> local11_10_m1d443775cd1e9de8 : local4_2_m1d443775cd1e9de8.entrySet()) {
               ResourceLocation local12_11_m1d443775cd1e9de8 = local6_4_m1d443775cd1e9de8.withSuffix("_" + local11_10_m1d443775cd1e9de8.getKey());
               arg1_m1d443775cd1e9de8.add(
                  local12_11_m1d443775cd1e9de8,
                  new PalettedPermutations.PalettedSpriteSupplier(
                     local9_8_m1d443775cd1e9de8, local11_10_m1d443775cd1e9de8.getValue(), local12_11_m1d443775cd1e9de8
                  )
               );
            }
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   record PalettedSpriteSupplier(LazyLoadedImage baseImage, Supplier<IntUnaryOperator> palette, ResourceLocation permutationLocation)
      implements SpriteSource.SpriteSupplier {
      @Nullable
      public SpriteContents apply(SpriteResourceLoader var1) {
         Object var2;
         try {
            NativeImage var3 = this.baseImage.get().mappedCopy(this.palette.get());
            return new SpriteContents(this.permutationLocation, new FrameSize(var3.getWidth(), var3.getHeight()), var3, ResourceMetadata.EMPTY);
         } catch (IllegalArgumentException | IOException var8) {
            PalettedPermutations.LOGGER.error("unable to apply palette to {}", this.permutationLocation, var8);
            var2 = null;
         } finally {
            this.baseImage.release();
         }

         return (SpriteContents)var2;
      }

      @Override
      public void discard() {
         this.baseImage.release();
      }
   }
}
