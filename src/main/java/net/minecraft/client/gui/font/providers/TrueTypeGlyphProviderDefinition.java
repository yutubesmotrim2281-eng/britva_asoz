package net.minecraft.client.gui.font.providers;

import com.mojang.blaze3d.font.GlyphProvider;
import com.mojang.blaze3d.font.TrueTypeGlyphProvider;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.util.freetype.FT_Face;
import org.lwjgl.util.freetype.FreeType;

@OnlyIn(Dist.CLIENT)
public record TrueTypeGlyphProviderDefinition(ResourceLocation location, float size, float oversample, TrueTypeGlyphProviderDefinition.Shift shift, String skip)
   implements GlyphProviderDefinition {
   private static final Codec<String> SKIP_LIST_CODEC = Codec.withAlternative(
      Codec.STRING, Codec.STRING.listOf(), arg0_mae8d4f1df1cad1f7 -> String.join("", arg0_mae8d4f1df1cad1f7)
   );
   public static final MapCodec<TrueTypeGlyphProviderDefinition> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m1b7d1850d8a491e9 -> arg0_m1b7d1850d8a491e9.group(
            ResourceLocation.CODEC.fieldOf("file").forGetter(TrueTypeGlyphProviderDefinition::location),
            Codec.FLOAT.optionalFieldOf("size", 11.0F).forGetter(TrueTypeGlyphProviderDefinition::size),
            Codec.FLOAT.optionalFieldOf("oversample", 1.0F).forGetter(TrueTypeGlyphProviderDefinition::oversample),
            TrueTypeGlyphProviderDefinition.Shift.CODEC
               .optionalFieldOf("shift", TrueTypeGlyphProviderDefinition.Shift.NONE)
               .forGetter(TrueTypeGlyphProviderDefinition::shift),
            SKIP_LIST_CODEC.optionalFieldOf("skip", "").forGetter(TrueTypeGlyphProviderDefinition::skip)
         )
         .apply(arg0_m1b7d1850d8a491e9, TrueTypeGlyphProviderDefinition::new)
   );

   private GlyphProvider load(ResourceManager arg0_m59c74bc59606194a) throws IOException {
      FT_Face local2_1_m59c74bc59606194a = null;
      ByteBuffer local3_2_m59c74bc59606194a = null;

      try (InputStream local5_3_m59c74bc59606194a = arg0_m59c74bc59606194a.open(this.location.withPrefix("font/"))) {
         local3_2_m59c74bc59606194a = TextureUtil.readResource(local5_3_m59c74bc59606194a);
         local3_2_m59c74bc59606194a.flip();
         synchronized (FreeTypeUtil.LIBRARY_LOCK) {
            try (MemoryStack local7_5_m59c74bc59606194a = MemoryStack.stackPush()) {
               PointerBuffer local8_6_m59c74bc59606194a = local7_5_m59c74bc59606194a.mallocPointer(1);
               FreeTypeUtil.assertError(
                  FreeType.FT_New_Memory_Face(FreeTypeUtil.getLibrary(), local3_2_m59c74bc59606194a, 0L, local8_6_m59c74bc59606194a), "Initializing font face"
               );
               local2_1_m59c74bc59606194a = FT_Face.create(local8_6_m59c74bc59606194a.get());
            }

            String local7_14_m59c74bc59606194a = FreeType.FT_Get_Font_Format(local2_1_m59c74bc59606194a);
            if (!"TrueType".equals(local7_14_m59c74bc59606194a)) {
               throw new IOException("Font is not in TTF format, was " + local7_14_m59c74bc59606194a);
            }

            FreeTypeUtil.assertError(FreeType.FT_Select_Charmap(local2_1_m59c74bc59606194a, FreeType.FT_ENCODING_UNICODE), "Find unicode charmap");
            return new TrueTypeGlyphProvider(
               local3_2_m59c74bc59606194a, local2_1_m59c74bc59606194a, this.size, this.oversample, this.shift.x, this.shift.y, this.skip
            );
         }
      } catch (Exception local4_29_m59c74bc59606194a) {
         synchronized (FreeTypeUtil.LIBRARY_LOCK) {
            if (local2_1_m59c74bc59606194a != null) {
               FreeType.FT_Done_Face(local2_1_m59c74bc59606194a);
            }
         }

         MemoryUtil.memFree(local3_2_m59c74bc59606194a);
         throw local4_29_m59c74bc59606194a;
      }
   }

   @Override
   public GlyphProviderType type() {
      return GlyphProviderType.TTF;
   }

   @Override
   public Either<GlyphProviderDefinition.Loader, GlyphProviderDefinition.Reference> unpack() {
      return Either.left(this::load);
   }

   @OnlyIn(Dist.CLIENT)
   public record Shift(float x, float y) {
      public static final TrueTypeGlyphProviderDefinition.Shift NONE = new TrueTypeGlyphProviderDefinition.Shift(0.0F, 0.0F);
      public static final Codec<TrueTypeGlyphProviderDefinition.Shift> CODEC = Codec.floatRange(-512.0F, 512.0F)
         .listOf()
         .comapFlatMap(
            arg0_m9480cb0d29c60384 -> Util.fixedSize((List<Float>)arg0_m9480cb0d29c60384, 2)
               .map(arg0_mbdfdf937dca4a198 -> new TrueTypeGlyphProviderDefinition.Shift(arg0_mbdfdf937dca4a198.get(0), arg0_mbdfdf937dca4a198.get(1))),
            arg0_m90fb953b7928ed36 -> List.of(arg0_m90fb953b7928ed36.x, arg0_m90fb953b7928ed36.y)
         );
   }
}
