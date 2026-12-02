package net.minecraft.client.gui.font;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.font.GlyphProvider;
import com.mojang.blaze3d.font.SheetGlyphInfo;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.IntFunction;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.gui.font.glyphs.SpecialGlyphs;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class FontSet implements AutoCloseable {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final RandomSource RANDOM = RandomSource.create();
   private static final float LARGE_FORWARD_ADVANCE = 32.0F;
   private final TextureManager textureManager;
   private final ResourceLocation name;
   private BakedGlyph missingGlyph;
   private BakedGlyph whiteGlyph;
   private List<GlyphProvider.Conditional> allProviders = List.of();
   private List<GlyphProvider> activeProviders = List.of();
   private final CodepointMap<BakedGlyph> glyphs = new CodepointMap<>(BakedGlyph[]::new, BakedGlyph[][]::new);
   private final CodepointMap<FontSet.GlyphInfoFilter> glyphInfos = new CodepointMap<>(FontSet.GlyphInfoFilter[]::new, FontSet.GlyphInfoFilter[][]::new);
   private final Int2ObjectMap<IntList> glyphsByWidth = new Int2ObjectOpenHashMap<>();
   private final List<FontTexture> textures = Lists.newArrayList();
   private final IntFunction<FontSet.GlyphInfoFilter> glyphInfoGetter = this::computeGlyphInfo;
   private final IntFunction<BakedGlyph> glyphGetter = this::computeBakedGlyph;

   private static boolean hasFishyAdvance(GlyphInfo arg0_m9c1facd9b875b81a) {
      float local1_1_m9c1facd9b875b81a = arg0_m9c1facd9b875b81a.getAdvance(false);
      if (!(local1_1_m9c1facd9b875b81a < 0.0F) && !(local1_1_m9c1facd9b875b81a > 32.0F)) {
         float local2_2_m9c1facd9b875b81a = arg0_m9c1facd9b875b81a.getAdvance(true);
         return local2_2_m9c1facd9b875b81a < 0.0F || local2_2_m9c1facd9b875b81a > 32.0F;
      } else {
         return true;
      }
   }

   public void reload(List<GlyphProvider.Conditional> arg0_m7a631f42c4baf700, Set<FontOption> arg1_m7a631f42c4baf700) {
      this.allProviders = arg0_m7a631f42c4baf700;
      this.reload(arg1_m7a631f42c4baf700);
   }

   private void closeTextures() {
      for (FontTexture local2_2_m97dbbcb5aad23ace : this.textures) {
         local2_2_m97dbbcb5aad23ace.close();
      }

      this.textures.clear();
   }

   public FontSet(TextureManager arg0_mb08f622eabfe2d13, ResourceLocation arg1_mb08f622eabfe2d13) {
      this.textureManager = arg0_mb08f622eabfe2d13;
      this.name = arg1_mb08f622eabfe2d13;
   }

   private FontSet.GlyphInfoFilter computeGlyphInfo(int arg0_m066638a280689bdb) {
      GlyphInfo local2_1_m066638a280689bdb = null;

      for (GlyphProvider local4_3_m066638a280689bdb : this.activeProviders) {
         GlyphInfo local5_4_m066638a280689bdb = local4_3_m066638a280689bdb.getGlyph(arg0_m066638a280689bdb);
         if (local5_4_m066638a280689bdb != null) {
            if (local2_1_m066638a280689bdb == null) {
               local2_1_m066638a280689bdb = local5_4_m066638a280689bdb;
            }

            if (!hasFishyAdvance(local5_4_m066638a280689bdb)) {
               return new FontSet.GlyphInfoFilter(local2_1_m066638a280689bdb, local5_4_m066638a280689bdb);
            }
         }
      }

      return local2_1_m066638a280689bdb != null
         ? new FontSet.GlyphInfoFilter(local2_1_m066638a280689bdb, SpecialGlyphs.MISSING)
         : FontSet.GlyphInfoFilter.MISSING;
   }

   public ResourceLocation name() {
      return this.name;
   }

   public BakedGlyph getGlyph(int arg0_ma20ea2998de469c9) {
      return this.glyphs.computeIfAbsent(arg0_ma20ea2998de469c9, this.glyphGetter);
   }

   private BakedGlyph computeBakedGlyph(int arg0_m81f3f23fcc08e484) {
      for (GlyphProvider local3_2_m81f3f23fcc08e484 : this.activeProviders) {
         GlyphInfo local4_3_m81f3f23fcc08e484 = local3_2_m81f3f23fcc08e484.getGlyph(arg0_m81f3f23fcc08e484);
         if (local4_3_m81f3f23fcc08e484 != null) {
            return local4_3_m81f3f23fcc08e484.bake(this::stitch);
         }
      }

      LOGGER.warn("Couldn't find glyph for character {} (\\u{})", Character.toString(arg0_m81f3f23fcc08e484), String.format("%04x", arg0_m81f3f23fcc08e484));
      return this.missingGlyph;
   }

   public GlyphInfo getGlyphInfo(int arg0_mb655c998c36ed4b4, boolean arg1_mb655c998c36ed4b4) {
      return this.glyphInfos.computeIfAbsent(arg0_mb655c998c36ed4b4, this.glyphInfoGetter).select(arg1_mb655c998c36ed4b4);
   }

   public void reload(Set<FontOption> arg0_m50b15f0af4e40dc1) {
      this.activeProviders = List.of();
      this.resetTextures();
      this.activeProviders = this.selectProviders(this.allProviders, arg0_m50b15f0af4e40dc1);
   }

   @Override
   public void close() {
      this.closeTextures();
   }

   private void resetTextures() {
      this.closeTextures();
      this.glyphs.clear();
      this.glyphInfos.clear();
      this.glyphsByWidth.clear();
      this.missingGlyph = SpecialGlyphs.MISSING.bake(this::stitch);
      this.whiteGlyph = SpecialGlyphs.WHITE.bake(this::stitch);
   }

   public BakedGlyph getRandomGlyph(GlyphInfo arg0_m69911010d269d106) {
      IntList local2_1_m69911010d269d106 = this.glyphsByWidth.get(Mth.ceil(arg0_m69911010d269d106.getAdvance(false)));
      return local2_1_m69911010d269d106 != null && !local2_1_m69911010d269d106.isEmpty()
         ? this.getGlyph(local2_1_m69911010d269d106.getInt(RANDOM.nextInt(local2_1_m69911010d269d106.size())))
         : this.missingGlyph;
   }

   private List<GlyphProvider> selectProviders(List<GlyphProvider.Conditional> arg0_mb7a4ca22fe2f25c8, Set<FontOption> arg1_mb7a4ca22fe2f25c8) {
      IntSet local3_1_mb7a4ca22fe2f25c8 = new IntOpenHashSet();
      List<GlyphProvider> local4_2_mb7a4ca22fe2f25c8 = new ArrayList<>();

      for (GlyphProvider.Conditional local6_4_mb7a4ca22fe2f25c8 : arg0_mb7a4ca22fe2f25c8) {
         if (local6_4_mb7a4ca22fe2f25c8.filter().apply(arg1_mb7a4ca22fe2f25c8)) {
            local4_2_mb7a4ca22fe2f25c8.add(local6_4_mb7a4ca22fe2f25c8.provider());
            local3_1_mb7a4ca22fe2f25c8.addAll(local6_4_mb7a4ca22fe2f25c8.provider().getSupportedGlyphs());
         }
      }

      Set<GlyphProvider> local5_7_mb7a4ca22fe2f25c8 = Sets.newHashSet();
      local3_1_mb7a4ca22fe2f25c8.forEach(
         arg2_m0a1c71617dc70a3f -> {
            for (GlyphProvider local5_2_m0a1c71617dc70a3f : local4_2_mb7a4ca22fe2f25c8) {
               GlyphInfo local6_3_m0a1c71617dc70a3f = local5_2_m0a1c71617dc70a3f.getGlyph(arg2_m0a1c71617dc70a3f);
               if (local6_3_m0a1c71617dc70a3f != null) {
                  local5_7_mb7a4ca22fe2f25c8.add(local5_2_m0a1c71617dc70a3f);
                  if (local6_3_m0a1c71617dc70a3f != SpecialGlyphs.MISSING) {
                     this.glyphsByWidth
                        .computeIfAbsent(Mth.ceil(local6_3_m0a1c71617dc70a3f.getAdvance(false)), arg0_m6397a239beeafce3 -> new IntArrayList())
                        .add(arg2_m0a1c71617dc70a3f);
                  }
                  break;
               }
            }
         }
      );
      return local4_2_mb7a4ca22fe2f25c8.stream().filter(local5_7_mb7a4ca22fe2f25c8::contains).toList();
   }

   private BakedGlyph stitch(SheetGlyphInfo arg0_mfc9a50771700ae31) {
      for (FontTexture local3_2_mfc9a50771700ae31 : this.textures) {
         BakedGlyph local4_3_mfc9a50771700ae31 = local3_2_mfc9a50771700ae31.add(arg0_mfc9a50771700ae31);
         if (local4_3_mfc9a50771700ae31 != null) {
            return local4_3_mfc9a50771700ae31;
         }
      }

      ResourceLocation local2_6_mfc9a50771700ae31 = this.name.withSuffix("/" + this.textures.size());
      boolean local3_7_mfc9a50771700ae31 = arg0_mfc9a50771700ae31.isColored();
      GlyphRenderTypes local4_10_mfc9a50771700ae31 = local3_7_mfc9a50771700ae31
         ? GlyphRenderTypes.createForColorTexture(local2_6_mfc9a50771700ae31)
         : GlyphRenderTypes.createForIntensityTexture(local2_6_mfc9a50771700ae31);
      FontTexture local5_11_mfc9a50771700ae31 = new FontTexture(local4_10_mfc9a50771700ae31, local3_7_mfc9a50771700ae31);
      this.textures.add(local5_11_mfc9a50771700ae31);
      this.textureManager.register(local2_6_mfc9a50771700ae31, local5_11_mfc9a50771700ae31);
      BakedGlyph local6_12_mfc9a50771700ae31 = local5_11_mfc9a50771700ae31.add(arg0_mfc9a50771700ae31);
      return local6_12_mfc9a50771700ae31 == null ? this.missingGlyph : local6_12_mfc9a50771700ae31;
   }

   public BakedGlyph whiteGlyph() {
      return this.whiteGlyph;
   }

   @OnlyIn(Dist.CLIENT)
   record GlyphInfoFilter(GlyphInfo glyphInfo, GlyphInfo glyphInfoNotFishy) {
      static final FontSet.GlyphInfoFilter MISSING = new FontSet.GlyphInfoFilter(SpecialGlyphs.MISSING, SpecialGlyphs.MISSING);

      GlyphInfo select(boolean arg0_mf1c85d30a1868d13) {
         return arg0_mf1c85d30a1868d13 ? this.glyphInfoNotFishy : this.glyphInfo;
      }
   }
}
