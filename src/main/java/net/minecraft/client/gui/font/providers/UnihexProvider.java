package net.minecraft.client.gui.font.providers;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.font.GlyphProvider;
import com.mojang.blaze3d.font.SheetGlyphInfo;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.datafixers.util.Either;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.bytes.ByteArrayList;
import it.unimi.dsi.fastutil.bytes.ByteList;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.io.IOException;
import java.io.InputStream;
import java.nio.IntBuffer;
import java.util.List;
import java.util.function.Function;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import javax.annotation.Nullable;
import net.minecraft.client.gui.font.CodepointMap;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.FastBufferedInputStream;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class UnihexProvider implements GlyphProvider {
   static final Logger LOGGER = LogUtils.getLogger();
   private static final int GLYPH_HEIGHT = 16;
   private static final int DIGITS_PER_BYTE = 2;
   private static final int DIGITS_FOR_WIDTH_8 = 32;
   private static final int DIGITS_FOR_WIDTH_16 = 64;
   private static final int DIGITS_FOR_WIDTH_24 = 96;
   private static final int DIGITS_FOR_WIDTH_32 = 128;
   private final CodepointMap<UnihexProvider.Glyph> glyphs;

   static void unpackBitsToBytes(
      IntBuffer arg0_m0eafe24554ab820e, UnihexProvider.LineData arg1_m0eafe24554ab820e, int arg2_m0eafe24554ab820e, int arg3_m0eafe24554ab820e
   ) {
      for (int local4_1_m0eafe24554ab820e = 0; local4_1_m0eafe24554ab820e < 16; local4_1_m0eafe24554ab820e++) {
         int local5_2_m0eafe24554ab820e = arg1_m0eafe24554ab820e.line(local4_1_m0eafe24554ab820e);
         unpackBitsToBytes(arg0_m0eafe24554ab820e, local5_2_m0eafe24554ab820e, arg2_m0eafe24554ab820e, arg3_m0eafe24554ab820e);
      }
   }

   UnihexProvider(CodepointMap<UnihexProvider.Glyph> arg0_me78a7df4126bc0f3) {
      this.glyphs = arg0_me78a7df4126bc0f3;
   }

   @Override
   public IntSet getSupportedGlyphs() {
      return this.glyphs.keySet();
   }

   private static int decodeHex(int arg0_m458163ccfa3734d3, byte arg1_m458163ccfa3734d3) {
      return switch (arg1_m458163ccfa3734d3) {
         case 48 -> 0;
         case 49 -> 1;
         case 50 -> 2;
         case 51 -> 3;
         case 52 -> 4;
         case 53 -> 5;
         case 54 -> 6;
         case 55 -> 7;
         case 56 -> 8;
         case 57 -> 9;
         default -> throw new IllegalArgumentException(
            "Invalid entry at line " + arg0_m458163ccfa3734d3 + ": expected hex digit, got " + (char)arg1_m458163ccfa3734d3
         );
         case 65 -> 10;
         case 66 -> 11;
         case 67 -> 12;
         case 68 -> 13;
         case 69 -> 14;
         case 70 -> 15;
      };
   }

   @VisibleForTesting
   static void unpackBitsToBytes(IntBuffer arg0_m539a9b3e8a3453bd, int arg1_m539a9b3e8a3453bd, int arg2_m539a9b3e8a3453bd, int arg3_m539a9b3e8a3453bd) {
      int local4_1_m539a9b3e8a3453bd = 32 - arg2_m539a9b3e8a3453bd - 1;
      int local5_2_m539a9b3e8a3453bd = 32 - arg3_m539a9b3e8a3453bd - 1;

      for (int local6_3_m539a9b3e8a3453bd = local4_1_m539a9b3e8a3453bd; local6_3_m539a9b3e8a3453bd >= local5_2_m539a9b3e8a3453bd; local6_3_m539a9b3e8a3453bd--) {
         if (local6_3_m539a9b3e8a3453bd < 32 && local6_3_m539a9b3e8a3453bd >= 0) {
            boolean local7_6_m539a9b3e8a3453bd = (arg1_m539a9b3e8a3453bd >> local6_3_m539a9b3e8a3453bd & 1) != 0;
            arg0_m539a9b3e8a3453bd.put(local7_6_m539a9b3e8a3453bd ? -1 : 0);
         } else {
            arg0_m539a9b3e8a3453bd.put(0);
         }
      }
   }

   @Nullable
   @Override
   public GlyphInfo getGlyph(int arg0_m22947f1f3bcba313) {
      return this.glyphs.get(arg0_m22947f1f3bcba313);
   }

   static int decodeHex(int arg0_m13edc03cfc83d21f, ByteList arg1_m13edc03cfc83d21f, int arg2_m13edc03cfc83d21f) {
      return decodeHex(arg0_m13edc03cfc83d21f, arg1_m13edc03cfc83d21f.getByte(arg2_m13edc03cfc83d21f));
   }

   @VisibleForTesting
   static void readFromStream(InputStream arg0_mebdca891c061a459, UnihexProvider.ReaderOutput arg1_mebdca891c061a459) throws IOException {
      int local2_1_mebdca891c061a459 = 0;
      ByteList local3_2_mebdca891c061a459 = new ByteArrayList(128);

      while (true) {
         boolean local4_3_mebdca891c061a459 = copyUntil(arg0_mebdca891c061a459, local3_2_mebdca891c061a459, 58);
         int local5_4_mebdca891c061a459 = local3_2_mebdca891c061a459.size();
         if (local5_4_mebdca891c061a459 == 0 && !local4_3_mebdca891c061a459) {
            return;
         }

         if (!local4_3_mebdca891c061a459 || local5_4_mebdca891c061a459 != 4 && local5_4_mebdca891c061a459 != 5 && local5_4_mebdca891c061a459 != 6) {
            throw new IllegalArgumentException("Invalid entry at line " + local2_1_mebdca891c061a459 + ": expected 4, 5 or 6 hex digits followed by a colon");
         }

         int local6_8_mebdca891c061a459 = 0;

         for (int local7_9_mebdca891c061a459 = 0; local7_9_mebdca891c061a459 < local5_4_mebdca891c061a459; local7_9_mebdca891c061a459++) {
            local6_8_mebdca891c061a459 = local6_8_mebdca891c061a459 << 4
               | decodeHex(local2_1_mebdca891c061a459, local3_2_mebdca891c061a459.getByte(local7_9_mebdca891c061a459));
         }

         local3_2_mebdca891c061a459.clear();
         copyUntil(arg0_mebdca891c061a459, local3_2_mebdca891c061a459, 10);
         int local7_11_mebdca891c061a459 = local3_2_mebdca891c061a459.size();

         UnihexProvider.LineData local8_18_mebdca891c061a459 = switch (local7_11_mebdca891c061a459) {
            case 32 -> UnihexProvider.ByteContents.read(local2_1_mebdca891c061a459, local3_2_mebdca891c061a459);
            case 64 -> UnihexProvider.ShortContents.read(local2_1_mebdca891c061a459, local3_2_mebdca891c061a459);
            case 96 -> UnihexProvider.IntContents.read24(local2_1_mebdca891c061a459, local3_2_mebdca891c061a459);
            case 128 -> UnihexProvider.IntContents.read32(local2_1_mebdca891c061a459, local3_2_mebdca891c061a459);
            default -> throw new IllegalArgumentException(
               "Invalid entry at line " + local2_1_mebdca891c061a459 + ": expected hex number describing (8,16,24,32) x 16 bitmap, followed by a new line"
            );
         };
         arg1_mebdca891c061a459.accept(local6_8_mebdca891c061a459, local8_18_mebdca891c061a459);
         local2_1_mebdca891c061a459++;
         local3_2_mebdca891c061a459.clear();
      }
   }

   private static boolean copyUntil(InputStream arg0_m086e999b1bb3575e, ByteList arg1_m086e999b1bb3575e, int arg2_m086e999b1bb3575e) throws IOException {
      while (true) {
         int local3_1_m086e999b1bb3575e = arg0_m086e999b1bb3575e.read();
         if (local3_1_m086e999b1bb3575e == -1) {
            return false;
         }

         if (local3_1_m086e999b1bb3575e == arg2_m086e999b1bb3575e) {
            return true;
         }

         arg1_m086e999b1bb3575e.add((byte)local3_1_m086e999b1bb3575e);
      }
   }

   @OnlyIn(Dist.CLIENT)
   record ByteContents(byte[] contents) implements UnihexProvider.LineData {
      static UnihexProvider.LineData read(int arg0_m147694db437a73b6, ByteList arg1_m147694db437a73b6) {
         byte[] local2_1_m147694db437a73b6 = new byte[16];
         int local3_2_m147694db437a73b6 = 0;

         for (int local4_3_m147694db437a73b6 = 0; local4_3_m147694db437a73b6 < 16; local4_3_m147694db437a73b6++) {
            int local5_4_m147694db437a73b6 = UnihexProvider.decodeHex(arg0_m147694db437a73b6, arg1_m147694db437a73b6, local3_2_m147694db437a73b6++);
            int local6_5_m147694db437a73b6 = UnihexProvider.decodeHex(arg0_m147694db437a73b6, arg1_m147694db437a73b6, local3_2_m147694db437a73b6++);
            byte local7_6_m147694db437a73b6 = (byte)(local5_4_m147694db437a73b6 << 4 | local6_5_m147694db437a73b6);
            local2_1_m147694db437a73b6[local4_3_m147694db437a73b6] = local7_6_m147694db437a73b6;
         }

         return new UnihexProvider.ByteContents(local2_1_m147694db437a73b6);
      }

      @Override
      public int line(int arg0_m7f30d666e590f617) {
         return this.contents[arg0_m7f30d666e590f617] << 24;
      }

      @Override
      public int bitWidth() {
         return 8;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class Definition implements GlyphProviderDefinition {
      public static final MapCodec<UnihexProvider.Definition> CODEC = RecordCodecBuilder.mapCodec(
         arg0_mf7fe015bb9559015 -> arg0_mf7fe015bb9559015.group(
               ResourceLocation.CODEC.fieldOf("hex_file").forGetter(arg0_m88166fa97d28b6bc -> arg0_m88166fa97d28b6bc.hexFile),
               UnihexProvider.OverrideRange.CODEC.listOf().fieldOf("size_overrides").forGetter(arg0_med16790e9c963d32 -> arg0_med16790e9c963d32.sizeOverrides)
            )
            .apply(arg0_mf7fe015bb9559015, UnihexProvider.Definition::new)
      );
      private final ResourceLocation hexFile;
      private final List<UnihexProvider.OverrideRange> sizeOverrides;

      @Override
      public Either<GlyphProviderDefinition.Loader, GlyphProviderDefinition.Reference> unpack() {
         return Either.left(this::load);
      }

      private GlyphProvider load(ResourceManager arg0_m9dbcda3bde06ecb3) throws IOException {
         try (InputStream local3_1_m9dbcda3bde06ecb3 = arg0_m9dbcda3bde06ecb3.open(this.hexFile)) {
            return this.loadData(local3_1_m9dbcda3bde06ecb3);
         }
      }

      private UnihexProvider loadData(InputStream arg0_m7a2017ce2edd726c) throws IOException {
         CodepointMap<UnihexProvider.LineData> local2_1_m7a2017ce2edd726c = new CodepointMap<>(UnihexProvider.LineData[]::new, UnihexProvider.LineData[][]::new);
         UnihexProvider.ReaderOutput local3_2_m7a2017ce2edd726c = local2_1_m7a2017ce2edd726c::put;

         try (ZipInputStream local5_3_m7a2017ce2edd726c = new ZipInputStream(arg0_m7a2017ce2edd726c)) {
            ZipEntry local6_4_m7a2017ce2edd726c;
            while ((local6_4_m7a2017ce2edd726c = local5_3_m7a2017ce2edd726c.getNextEntry()) != null) {
               String local7_5_m7a2017ce2edd726c = local6_4_m7a2017ce2edd726c.getName();
               if (local7_5_m7a2017ce2edd726c.endsWith(".hex")) {
                  UnihexProvider.LOGGER.info("Found {}, loading", local7_5_m7a2017ce2edd726c);
                  UnihexProvider.readFromStream(new FastBufferedInputStream(local5_3_m7a2017ce2edd726c), local3_2_m7a2017ce2edd726c);
               }
            }

            CodepointMap<UnihexProvider.Glyph> local7_8_m7a2017ce2edd726c = new CodepointMap<>(UnihexProvider.Glyph[]::new, UnihexProvider.Glyph[][]::new);

            for (UnihexProvider.OverrideRange local9_10_m7a2017ce2edd726c : this.sizeOverrides) {
               int local10_11_m7a2017ce2edd726c = local9_10_m7a2017ce2edd726c.from;
               int local11_12_m7a2017ce2edd726c = local9_10_m7a2017ce2edd726c.to;
               UnihexProvider.Dimensions local12_13_m7a2017ce2edd726c = local9_10_m7a2017ce2edd726c.dimensions;

               for (int local13_14_m7a2017ce2edd726c = local10_11_m7a2017ce2edd726c;
                  local13_14_m7a2017ce2edd726c <= local11_12_m7a2017ce2edd726c;
                  local13_14_m7a2017ce2edd726c++
               ) {
                  UnihexProvider.LineData local14_15_m7a2017ce2edd726c = local2_1_m7a2017ce2edd726c.remove(local13_14_m7a2017ce2edd726c);
                  if (local14_15_m7a2017ce2edd726c != null) {
                     local7_8_m7a2017ce2edd726c.put(
                        local13_14_m7a2017ce2edd726c,
                        new UnihexProvider.Glyph(local14_15_m7a2017ce2edd726c, local12_13_m7a2017ce2edd726c.left, local12_13_m7a2017ce2edd726c.right)
                     );
                  }
               }
            }

            local2_1_m7a2017ce2edd726c.forEach(
               (arg1_ma7bde182ec62979e, arg2_ma7bde182ec62979e) -> {
                  int local3_1_ma7bde182ec62979e = arg2_ma7bde182ec62979e.calculateWidth();
                  int local4_2_ma7bde182ec62979e = UnihexProvider.Dimensions.left(local3_1_ma7bde182ec62979e);
                  int local5_3_ma7bde182ec62979e = UnihexProvider.Dimensions.right(local3_1_ma7bde182ec62979e);
                  local7_8_m7a2017ce2edd726c.put(
                     arg1_ma7bde182ec62979e, new UnihexProvider.Glyph(arg2_ma7bde182ec62979e, local4_2_ma7bde182ec62979e, local5_3_ma7bde182ec62979e)
                  );
               }
            );
            return new UnihexProvider(local7_8_m7a2017ce2edd726c);
         }
      }

      @Override
      public GlyphProviderType type() {
         return GlyphProviderType.UNIHEX;
      }

      private Definition(ResourceLocation arg0_m6c5a2291c0e069f3, List<UnihexProvider.OverrideRange> arg1_m6c5a2291c0e069f3) {
         this.hexFile = arg0_m6c5a2291c0e069f3;
         this.sizeOverrides = arg1_m6c5a2291c0e069f3;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public record Dimensions(int left, int right) {
      public static final MapCodec<UnihexProvider.Dimensions> MAP_CODEC = RecordCodecBuilder.mapCodec(
         arg0_m5f18ce68a0ac40c6 -> arg0_m5f18ce68a0ac40c6.group(
               Codec.INT.fieldOf("left").forGetter(UnihexProvider.Dimensions::left), Codec.INT.fieldOf("right").forGetter(UnihexProvider.Dimensions::right)
            )
            .apply(arg0_m5f18ce68a0ac40c6, UnihexProvider.Dimensions::new)
      );
      public static final Codec<UnihexProvider.Dimensions> CODEC = MAP_CODEC.codec();

      public static int right(int arg0_m4ad939d32323ab2f) {
         return (byte)arg0_m4ad939d32323ab2f;
      }

      public static int left(int arg0_m0950ae561fab779f) {
         return (byte)(arg0_m0950ae561fab779f >> 8);
      }

      public static int pack(int arg0_m683a19a2d39539d2, int arg1_m683a19a2d39539d2) {
         return (arg0_m683a19a2d39539d2 & 0xFF) << 8 | arg1_m683a19a2d39539d2 & 0xFF;
      }

      public int pack() {
         return pack(this.left, this.right);
      }
   }

   @OnlyIn(Dist.CLIENT)
   record Glyph(UnihexProvider.LineData contents, int left, int right) implements GlyphInfo {
      public int width() {
         return this.right - this.left + 1;
      }

      @Override
      public float getShadowOffset() {
         return 0.5F;
      }

      @Override
      public float getAdvance() {
         return this.width() / 2 + 1;
      }

      @Override
      public float getBoldOffset() {
         return 0.5F;
      }

      @Override
      public BakedGlyph bake(Function<SheetGlyphInfo, BakedGlyph> arg0_mf7f444dc700cb473) {
         return arg0_mf7f444dc700cb473.apply(
            new SheetGlyphInfo() {
               @Override
               public int getPixelHeight() {
                  return 16;
               }

               @Override
               public void upload(int arg0_m5c36a0a6e63bb786, int arg1_m5c36a0a6e63bb786) {
                  IntBuffer local3_1_m5c36a0a6e63bb786 = MemoryUtil.memAllocInt(Glyph.this.width() * 16);
                  UnihexProvider.unpackBitsToBytes(local3_1_m5c36a0a6e63bb786, Glyph.this.contents, Glyph.this.left, Glyph.this.right);
                  local3_1_m5c36a0a6e63bb786.rewind();
                  GlStateManager.upload(
                     0,
                     arg0_m5c36a0a6e63bb786,
                     arg1_m5c36a0a6e63bb786,
                     Glyph.this.width(),
                     16,
                     NativeImage.Format.RGBA,
                     local3_1_m5c36a0a6e63bb786,
                     MemoryUtil::memFree
                  );
               }

               @Override
               public float getOversample() {
                  return 2.0F;
               }

               @Override
               public boolean isColored() {
                  return true;
               }

               @Override
               public int getPixelWidth() {
                  return Glyph.this.width();
               }
            }
         );
      }
   }

   @OnlyIn(Dist.CLIENT)
   record IntContents(int[] contents, int bitWidth) implements UnihexProvider.LineData {
      private static final int SIZE_24 = 24;

      public static UnihexProvider.LineData read32(int arg0_m28c83016f1508712, ByteList arg1_m28c83016f1508712) {
         int[] local2_1_m28c83016f1508712 = new int[16];
         int local3_2_m28c83016f1508712 = 0;
         int local4_3_m28c83016f1508712 = 0;

         for (int local5_4_m28c83016f1508712 = 0; local5_4_m28c83016f1508712 < 16; local5_4_m28c83016f1508712++) {
            int local6_5_m28c83016f1508712 = UnihexProvider.decodeHex(arg0_m28c83016f1508712, arg1_m28c83016f1508712, local4_3_m28c83016f1508712++);
            int local7_6_m28c83016f1508712 = UnihexProvider.decodeHex(arg0_m28c83016f1508712, arg1_m28c83016f1508712, local4_3_m28c83016f1508712++);
            int local8_7_m28c83016f1508712 = UnihexProvider.decodeHex(arg0_m28c83016f1508712, arg1_m28c83016f1508712, local4_3_m28c83016f1508712++);
            int local9_8_m28c83016f1508712 = UnihexProvider.decodeHex(arg0_m28c83016f1508712, arg1_m28c83016f1508712, local4_3_m28c83016f1508712++);
            int local10_9_m28c83016f1508712 = UnihexProvider.decodeHex(arg0_m28c83016f1508712, arg1_m28c83016f1508712, local4_3_m28c83016f1508712++);
            int local11_10_m28c83016f1508712 = UnihexProvider.decodeHex(arg0_m28c83016f1508712, arg1_m28c83016f1508712, local4_3_m28c83016f1508712++);
            int local12_11_m28c83016f1508712 = UnihexProvider.decodeHex(arg0_m28c83016f1508712, arg1_m28c83016f1508712, local4_3_m28c83016f1508712++);
            int local13_12_m28c83016f1508712 = UnihexProvider.decodeHex(arg0_m28c83016f1508712, arg1_m28c83016f1508712, local4_3_m28c83016f1508712++);
            int local14_13_m28c83016f1508712 = local6_5_m28c83016f1508712 << 28
               | local7_6_m28c83016f1508712 << 24
               | local8_7_m28c83016f1508712 << 20
               | local9_8_m28c83016f1508712 << 16
               | local10_9_m28c83016f1508712 << 12
               | local11_10_m28c83016f1508712 << 8
               | local12_11_m28c83016f1508712 << 4
               | local13_12_m28c83016f1508712;
            local2_1_m28c83016f1508712[local5_4_m28c83016f1508712] = local14_13_m28c83016f1508712;
            local3_2_m28c83016f1508712 |= local14_13_m28c83016f1508712;
         }

         return new UnihexProvider.IntContents(local2_1_m28c83016f1508712, 32);
      }

      static UnihexProvider.LineData read24(int arg0_m0a24d3a1ec1b00af, ByteList arg1_m0a24d3a1ec1b00af) {
         int[] local2_1_m0a24d3a1ec1b00af = new int[16];
         int local3_2_m0a24d3a1ec1b00af = 0;
         int local4_3_m0a24d3a1ec1b00af = 0;

         for (int local5_4_m0a24d3a1ec1b00af = 0; local5_4_m0a24d3a1ec1b00af < 16; local5_4_m0a24d3a1ec1b00af++) {
            int local6_5_m0a24d3a1ec1b00af = UnihexProvider.decodeHex(arg0_m0a24d3a1ec1b00af, arg1_m0a24d3a1ec1b00af, local4_3_m0a24d3a1ec1b00af++);
            int local7_6_m0a24d3a1ec1b00af = UnihexProvider.decodeHex(arg0_m0a24d3a1ec1b00af, arg1_m0a24d3a1ec1b00af, local4_3_m0a24d3a1ec1b00af++);
            int local8_7_m0a24d3a1ec1b00af = UnihexProvider.decodeHex(arg0_m0a24d3a1ec1b00af, arg1_m0a24d3a1ec1b00af, local4_3_m0a24d3a1ec1b00af++);
            int local9_8_m0a24d3a1ec1b00af = UnihexProvider.decodeHex(arg0_m0a24d3a1ec1b00af, arg1_m0a24d3a1ec1b00af, local4_3_m0a24d3a1ec1b00af++);
            int local10_9_m0a24d3a1ec1b00af = UnihexProvider.decodeHex(arg0_m0a24d3a1ec1b00af, arg1_m0a24d3a1ec1b00af, local4_3_m0a24d3a1ec1b00af++);
            int local11_10_m0a24d3a1ec1b00af = UnihexProvider.decodeHex(arg0_m0a24d3a1ec1b00af, arg1_m0a24d3a1ec1b00af, local4_3_m0a24d3a1ec1b00af++);
            int local12_11_m0a24d3a1ec1b00af = local6_5_m0a24d3a1ec1b00af << 20
               | local7_6_m0a24d3a1ec1b00af << 16
               | local8_7_m0a24d3a1ec1b00af << 12
               | local9_8_m0a24d3a1ec1b00af << 8
               | local10_9_m0a24d3a1ec1b00af << 4
               | local11_10_m0a24d3a1ec1b00af;
            local2_1_m0a24d3a1ec1b00af[local5_4_m0a24d3a1ec1b00af] = local12_11_m0a24d3a1ec1b00af << 8;
            local3_2_m0a24d3a1ec1b00af |= local12_11_m0a24d3a1ec1b00af;
         }

         return new UnihexProvider.IntContents(local2_1_m0a24d3a1ec1b00af, 24);
      }

      @Override
      public int line(int arg0_mc61a8b20d943df78) {
         return this.contents[arg0_mc61a8b20d943df78];
      }
   }

   @OnlyIn(Dist.CLIENT)
   public interface LineData {
      default int mask() {
         int local1_1_m1a376f5d4feb3286 = 0;

         for (int local2_2_m1a376f5d4feb3286 = 0; local2_2_m1a376f5d4feb3286 < 16; local2_2_m1a376f5d4feb3286++) {
            local1_1_m1a376f5d4feb3286 |= this.line(local2_2_m1a376f5d4feb3286);
         }

         return local1_1_m1a376f5d4feb3286;
      }

      default int calculateWidth() {
         int local1_1_m239ca3fd4d4b79b7 = this.mask();
         int local2_2_m239ca3fd4d4b79b7 = this.bitWidth();
         int local3_3_m239ca3fd4d4b79b7;
         int local4_4_m239ca3fd4d4b79b7;
         if (local1_1_m239ca3fd4d4b79b7 == 0) {
            local3_3_m239ca3fd4d4b79b7 = 0;
            local4_4_m239ca3fd4d4b79b7 = local2_2_m239ca3fd4d4b79b7;
         } else {
            local3_3_m239ca3fd4d4b79b7 = Integer.numberOfLeadingZeros(local1_1_m239ca3fd4d4b79b7);
            local4_4_m239ca3fd4d4b79b7 = 32 - Integer.numberOfTrailingZeros(local1_1_m239ca3fd4d4b79b7) - 1;
         }

         return UnihexProvider.Dimensions.pack(local3_3_m239ca3fd4d4b79b7, local4_4_m239ca3fd4d4b79b7);
      }

      int bitWidth();

      int line(int var1);
   }

   @OnlyIn(Dist.CLIENT)
   record OverrideRange(int from, int to, UnihexProvider.Dimensions dimensions) {
      private static final Codec<UnihexProvider.OverrideRange> RAW_CODEC = RecordCodecBuilder.create(
         arg0_m6e44ebd46251fbfd -> arg0_m6e44ebd46251fbfd.group(
               ExtraCodecs.CODEPOINT.fieldOf("from").forGetter(UnihexProvider.OverrideRange::from),
               ExtraCodecs.CODEPOINT.fieldOf("to").forGetter(UnihexProvider.OverrideRange::to),
               UnihexProvider.Dimensions.MAP_CODEC.forGetter(UnihexProvider.OverrideRange::dimensions)
            )
            .apply(arg0_m6e44ebd46251fbfd, UnihexProvider.OverrideRange::new)
      );
      public static final Codec<UnihexProvider.OverrideRange> CODEC = RAW_CODEC.validate(
         arg0_m8edd8b332453c73a -> arg0_m8edd8b332453c73a.from >= arg0_m8edd8b332453c73a.to
            ? DataResult.error(() -> "Invalid range: [" + arg0_m8edd8b332453c73a.from + ";" + arg0_m8edd8b332453c73a.to + "]")
            : DataResult.success(arg0_m8edd8b332453c73a)
      );
   }

   @OnlyIn(Dist.CLIENT)
   @FunctionalInterface
   public interface ReaderOutput {
      void accept(int var1, UnihexProvider.LineData var2);
   }

   @OnlyIn(Dist.CLIENT)
   record ShortContents(short[] contents) implements UnihexProvider.LineData {
      @Override
      public int line(int arg0_m7758076d8b5b35b2) {
         return this.contents[arg0_m7758076d8b5b35b2] << 16;
      }

      @Override
      public int bitWidth() {
         return 16;
      }

      static UnihexProvider.LineData read(int arg0_mac1298de26f50c50, ByteList arg1_mac1298de26f50c50) {
         short[] local2_1_mac1298de26f50c50 = new short[16];
         int local3_2_mac1298de26f50c50 = 0;

         for (int local4_3_mac1298de26f50c50 = 0; local4_3_mac1298de26f50c50 < 16; local4_3_mac1298de26f50c50++) {
            int local5_4_mac1298de26f50c50 = UnihexProvider.decodeHex(arg0_mac1298de26f50c50, arg1_mac1298de26f50c50, local3_2_mac1298de26f50c50++);
            int local6_5_mac1298de26f50c50 = UnihexProvider.decodeHex(arg0_mac1298de26f50c50, arg1_mac1298de26f50c50, local3_2_mac1298de26f50c50++);
            int local7_6_mac1298de26f50c50 = UnihexProvider.decodeHex(arg0_mac1298de26f50c50, arg1_mac1298de26f50c50, local3_2_mac1298de26f50c50++);
            int local8_7_mac1298de26f50c50 = UnihexProvider.decodeHex(arg0_mac1298de26f50c50, arg1_mac1298de26f50c50, local3_2_mac1298de26f50c50++);
            short local9_8_mac1298de26f50c50 = (short)(
               local5_4_mac1298de26f50c50 << 12 | local6_5_mac1298de26f50c50 << 8 | local7_6_mac1298de26f50c50 << 4 | local8_7_mac1298de26f50c50
            );
            local2_1_mac1298de26f50c50[local4_3_mac1298de26f50c50] = local9_8_mac1298de26f50c50;
         }

         return new UnihexProvider.ShortContents(local2_1_mac1298de26f50c50);
      }
   }
}
