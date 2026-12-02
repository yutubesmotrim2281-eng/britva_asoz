package com.mojang.blaze3d.font;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.ints.IntSets;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.gui.font.providers.GlyphProviderDefinition;
import net.minecraft.client.gui.font.providers.GlyphProviderType;
import net.minecraft.util.ExtraCodecs;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SpaceProvider implements GlyphProvider {
   private final Int2ObjectMap<GlyphInfo.SpaceGlyphInfo> glyphs;

   public SpaceProvider(Map<Integer, Float> arg0_m9974bf5eeecc078e) {
      this.glyphs = new Int2ObjectOpenHashMap<>(arg0_m9974bf5eeecc078e.size());
      arg0_m9974bf5eeecc078e.forEach(
         (arg0_md8dfff618e5f0bd5, arg1_md8dfff618e5f0bd5) -> this.glyphs.put(arg0_md8dfff618e5f0bd5.intValue(), () -> arg1_md8dfff618e5f0bd5)
      );
   }

   @Override
   public IntSet getSupportedGlyphs() {
      return IntSets.unmodifiable(this.glyphs.keySet());
   }

   @Nullable
   @Override
   public GlyphInfo getGlyph(int arg0_m7085210a2f864993) {
      return this.glyphs.get(arg0_m7085210a2f864993);
   }

   @OnlyIn(Dist.CLIENT)
   public record Definition(Map<Integer, Float> advances) implements GlyphProviderDefinition {
      public static final MapCodec<SpaceProvider.Definition> CODEC = RecordCodecBuilder.mapCodec(
         arg0_me4249bb9065396d8 -> arg0_me4249bb9065396d8.group(
               Codec.unboundedMap(ExtraCodecs.CODEPOINT, Codec.FLOAT).fieldOf("advances").forGetter(SpaceProvider.Definition::advances)
            )
            .apply(arg0_me4249bb9065396d8, SpaceProvider.Definition::new)
      );

      @Override
      public GlyphProviderType type() {
         return GlyphProviderType.SPACE;
      }

      @Override
      public Either<GlyphProviderDefinition.Loader, GlyphProviderDefinition.Reference> unpack() {
         GlyphProviderDefinition.Loader local1_1_mf6b075b3474757b4 = arg0_m1c4852b94340298d -> new SpaceProvider(this.advances);
         return Either.left(local1_1_mf6b075b3474757b4);
      }
   }
}
