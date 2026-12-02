package sg;

import java.util.Locale;

final class ShaderTextureFormats {
   private static final String INTERNAL_NAME_RGBA = "RGBA";
   private static final String INTERNAL_NAME_RGBA8 = "RGBA8";
   private static final String INTERNAL_NAME_RGB = "RGB";
   private static final String INTERNAL_NAME_RGB8 = "RGB8";
   private static final String INTERNAL_NAME_R8 = "R8";
   private static final String INTERNAL_NAME_RG8 = "RG8";
   private static final String INTERNAL_NAME_R16 = "R16";
   private static final String INTERNAL_NAME_RG16 = "RG16";
   private static final String INTERNAL_NAME_RGB16 = "RGB16";
   private static final String INTERNAL_NAME_RGBA16 = "RGBA16";
   private static final String INTERNAL_NAME_R16F = "R16F";
   private static final String INTERNAL_NAME_RG16F = "RG16F";
   private static final String INTERNAL_NAME_RGB16F = "RGB16F";
   private static final String INTERNAL_NAME_RGBA16F = "RGBA16F";
   private static final String INTERNAL_NAME_R32F = "R32F";
   private static final String INTERNAL_NAME_RG32F = "RG32F";
   private static final String INTERNAL_NAME_RGB32F = "RGB32F";
   private static final String INTERNAL_NAME_RGBA32F = "RGBA32F";
   private static final String INTERNAL_NAME_RGB10_A2 = "RGB10_A2";
   private static final String INTERNAL_NAME_R11F_G11F_B10F = "R11F_G11F_B10F";
   private static final String INTERNAL_NAME_RGB9_E5 = "RGB9_E5";
   private static final String INTERNAL_NAME_RGB5_A1 = "RGB5_A1";
   private static final String INTERNAL_NAME_RGBA4 = "RGBA4";
   private static final String INTERNAL_NAME_R8_SNORM = "R8_SNORM";
   private static final String INTERNAL_NAME_RGBA8_SNORM = "RGBA8_SNORM";
   private static final String INTERNAL_NAME_RGB8_SNORM = "RGB8_SNORM";
   private static final String INTERNAL_NAME_RGBA16_SNORM = "RGBA16_SNORM";
   private static final String INTERNAL_NAME_RG8_SNORM = "RG8_SNORM";
   private static final String INTERNAL_NAME_R16_SNORM = "R16_SNORM";
   private static final String INTERNAL_NAME_RG16_SNORM = "RG16_SNORM";
   private static final String INTERNAL_NAME_RGB16_SNORM = "RGB16_SNORM";
   private static final String INTERNAL_NAME_RGB10_A2UI = "RGB10_A2UI";
   private static final String INTERNAL_NAME_R3_G3_B2 = "R3_G3_B2";
   private static final int GL_RGBA8 = 32856;
   private static final int GL_RGB8 = 32849;
   private static final int GL_R8 = 33321;
   private static final int GL_RG8 = 33323;
   private static final int GL_R16 = 33322;
   private static final int GL_RG16 = 33324;
   private static final int GL_RGB16 = 32852;
   private static final int GL_RGBA16 = 32859;
   private static final int GL_R16F = 33325;
   private static final int GL_RG16F = 33327;
   private static final int GL_RGB16F = 34843;
   private static final int GL_RGBA16F = 34842;
   private static final int GL_R32F = 33326;
   private static final int GL_RG32F = 33328;
   private static final int GL_RGB32F = 34837;
   private static final int GL_RGBA32F = 34836;
   private static final int GL_RGB10_A2 = 32857;
   private static final int GL_R11F_G11F_B10F = 35898;
   private static final int GL_RGB9_E5 = 35901;
   private static final int GL_RGB5_A1 = 32855;
   private static final int GL_RGBA4 = 32854;
   private static final int GL_R8_SNORM = 36756;
   private static final int GL_RGBA8_SNORM = 36759;
   private static final int GL_RGB8_SNORM = 36758;
   private static final int GL_RGBA16_SNORM = 36763;
   private static final int GL_RG8_SNORM = 36757;
   private static final int GL_R16_SNORM = 36760;
   private static final int GL_RG16_SNORM = 36761;
   private static final int GL_RGB16_SNORM = 36762;
   private static final int GL_RGB10_A2UI = 36975;
   private static final int DEFAULT_INTERNAL_RGBA8 = 32856;
   private static final String INTEGER_CHANNEL_PREFIX_R = "R";
   private static final String INTEGER_CHANNEL_PREFIX_RG = "RG";
   private static final String INTEGER_CHANNEL_PREFIX_RGB = "RGB";
   private static final String INTEGER_CHANNEL_PREFIX_RGBA = "RGBA";
   private static final int GL_R8I = 33329;
   private static final int GL_R8UI = 33330;
   private static final int GL_R16I = 33331;
   private static final int GL_R16UI = 33332;
   private static final int GL_R32I = 33333;
   private static final int GL_R32UI = 33334;
   private static final int GL_RG8I = 33335;
   private static final int GL_RG8UI = 33336;
   private static final int GL_RG16I = 33337;
   private static final int GL_RG16UI = 33338;
   private static final int GL_RG32I = 33339;
   private static final int GL_RG32UI = 33340;
   private static final int GL_RGB8I = 36239;
   private static final int GL_RGB8UI = 36221;
   private static final int GL_RGB16I = 36233;
   private static final int GL_RGB16UI = 36215;
   private static final int GL_RGB32I = 36227;
   private static final int GL_RGB32UI = 36209;
   private static final int GL_RGBA8I = 36238;
   private static final int GL_RGBA8UI = 36220;
   private static final int GL_RGBA16I = 36232;
   private static final int GL_RGBA16UI = 36214;
   private static final int GL_RGBA32I = 36226;
   private static final int GL_RGBA32UI = 36208;
   private static final String INTEGER_TYPE_SUFFIX_8I = "8I";
   private static final String INTEGER_TYPE_SUFFIX_8UI = "8UI";
   private static final String INTEGER_TYPE_SUFFIX_16I = "16I";
   private static final String INTEGER_TYPE_SUFFIX_16UI = "16UI";
   private static final String INTEGER_TYPE_SUFFIX_32I = "32I";
   private static final String INTEGER_TYPE_SUFFIX_32UI = "32UI";
   private static final int INTEGER_FORMAT_RANGE_START = 36244;
   private static final int INTEGER_FORMAT_RANGE_END = 36249;
   private static final int INTEGER_RG_FORMAT = 33320;
   private static final int INFERRED_RED_INTEGER = 36244;
   private static final int INFERRED_RG_INTEGER = 33320;
   private static final int INFERRED_RGB_INTEGER = 36248;
   private static final int INFERRED_RGBA_INTEGER = 36249;
   private static final int INFERRED_RG_SNORM = 33319;
   private static final int INFERRED_RG = 33319;
   private static final String PIXEL_FORMAT_NAME_RED = "RED";
   private static final String PIXEL_FORMAT_NAME_GREEN = "GREEN";
   private static final String PIXEL_FORMAT_NAME_BLUE = "BLUE";
   private static final String PIXEL_FORMAT_NAME_RG = "RG";
   private static final String PIXEL_FORMAT_NAME_RGB = "RGB";
   private static final String PIXEL_FORMAT_NAME_BGR = "BGR";
   private static final String PIXEL_FORMAT_NAME_RGBA = "RGBA";
   private static final String PIXEL_FORMAT_NAME_BGRA = "BGRA";
   private static final String PIXEL_FORMAT_NAME_RED_INTEGER = "RED_INTEGER";
   private static final String PIXEL_FORMAT_NAME_RG_INTEGER = "RG_INTEGER";
   private static final String PIXEL_FORMAT_NAME_RGB_INTEGER = "RGB_INTEGER";
   private static final String PIXEL_FORMAT_NAME_RGBA_INTEGER = "RGBA_INTEGER";
   private static final int GL_RG = 33319;
   private static final int GL_BGR = 32992;
   private static final int GL_BGRA = 32993;
   private static final int GL_RED_INTEGER = 36244;
   private static final int GL_RG_INTEGER = 33320;
   private static final int GL_RGB_INTEGER = 36248;
   private static final int GL_RGBA_INTEGER = 36249;
   private static final String PIXEL_TYPE_NAME_BYTE = "BYTE";
   private static final String PIXEL_TYPE_NAME_UNSIGNED_BYTE = "UNSIGNED_BYTE";
   private static final String PIXEL_TYPE_NAME_SHORT = "SHORT";
   private static final String PIXEL_TYPE_NAME_UNSIGNED_SHORT = "UNSIGNED_SHORT";
   private static final String PIXEL_TYPE_NAME_INT = "INT";
   private static final String PIXEL_TYPE_NAME_UNSIGNED_INT = "UNSIGNED_INT";
   private static final String PIXEL_TYPE_NAME_HALF_FLOAT = "HALF_FLOAT";
   private static final String PIXEL_TYPE_NAME_FLOAT = "FLOAT";

   static int parsePixelType(String name) {
      switch (name.toUpperCase(Locale.ROOT)) {
         case PIXEL_TYPE_NAME_BYTE:
            return 5120;
         case PIXEL_TYPE_NAME_UNSIGNED_BYTE:
            return 5121;
         case PIXEL_TYPE_NAME_SHORT:
            return 5122;
         case PIXEL_TYPE_NAME_UNSIGNED_SHORT:
            return 5123;
         case PIXEL_TYPE_NAME_INT:
            return 5124;
         case PIXEL_TYPE_NAME_UNSIGNED_INT:
            return 5125;
         case PIXEL_TYPE_NAME_HALF_FLOAT:
            return 5131;
         case PIXEL_TYPE_NAME_FLOAT:
            return 5126;
         default:
            return -1;
      }
   }

   static int pixelTypeForInternalFormat(int internalFormat) {
      switch (internalFormat) {
         case 32852:
         case 32859:
         case 33322:
         case 33324:
            return 5123;
         case 33325:
         case 33326:
         case 33327:
         case 33328:
         case 34836:
         case 34837:
         case 34842:
         case 34843:
         case 35898:
         case 35901:
            return 5126;
         case 33329:
         case 33335:
         case 36238:
         case 36239:
         case 36756:
         case 36757:
         case 36758:
         case 36759:
            return 5120;
         case 33331:
         case 33337:
         case 36232:
         case 36233:
         case 36760:
         case 36761:
         case 36762:
         case 36763:
            return 5122;
         case 33332:
         case 33338:
         case 36214:
         case 36215:
            return 5123;
         case 33333:
         case 33339:
         case 36226:
         case 36227:
            return 5124;
         case 33334:
         case 33340:
         case 36208:
         case 36209:
         case 36975:
            return 5125;
         default:
            return 5121;
      }
   }

   static int pixelFormatForInternalFormat(int internalFormat) {
      switch (internalFormat) {
         case 10768:
         case 36762:
            return 6407;
         case 32849:
         case 32852:
         case 34837:
         case 34843:
         case 35898:
         case 35901:
         case 36758:
            return 6407;
         case 33321:
         case 33322:
         case 33325:
         case 33326:
         case 36756:
            return 6403;
         case 33323:
         case 33324:
         case 33327:
         case 33328:
         case 36757:
            return INFERRED_RG;
         case 33329:
         case 33330:
         case 33331:
         case 33332:
         case 33333:
         case 33334:
            return INFERRED_RED_INTEGER;
         case 33335:
         case 33336:
         case 33337:
         case 33338:
         case 33339:
         case 33340:
            return INFERRED_RG_INTEGER;
         case 36208:
         case 36214:
         case 36220:
         case 36226:
         case 36232:
         case 36238:
         case 36975:
            return INFERRED_RGBA_INTEGER;
         case 36209:
         case 36215:
         case 36221:
         case 36227:
         case 36233:
         case 36239:
            return INFERRED_RGB_INTEGER;
         case 36760:
            return 6403;
         case 36761:
            return INFERRED_RG_SNORM;
         default:
            return 6408;
      }
   }

   private ShaderTextureFormats() {
   }

   static int parsePixelFormat(String name) {
      switch (name.toUpperCase(Locale.ROOT)) {
         case PIXEL_FORMAT_NAME_RED:
            return 6403;
         case PIXEL_FORMAT_NAME_GREEN:
            return 6404;
         case PIXEL_FORMAT_NAME_BLUE:
            return 6405;
         case PIXEL_FORMAT_NAME_RG:
            return GL_RG;
         case PIXEL_FORMAT_NAME_RGB:
            return 6407;
         case PIXEL_FORMAT_NAME_BGR:
            return GL_BGR;
         case PIXEL_FORMAT_NAME_RGBA:
            return 6408;
         case PIXEL_FORMAT_NAME_BGRA:
            return GL_BGRA;
         case PIXEL_FORMAT_NAME_RED_INTEGER:
            return GL_RED_INTEGER;
         case PIXEL_FORMAT_NAME_RG_INTEGER:
            return GL_RG_INTEGER;
         case PIXEL_FORMAT_NAME_RGB_INTEGER:
            return GL_RGB_INTEGER;
         case PIXEL_FORMAT_NAME_RGBA_INTEGER:
            return GL_RGBA_INTEGER;
         default:
            return -1;
      }
   }

   static boolean isIntegerFormat(int internalFormat) {
      return pixelFormatForInternalFormat(internalFormat) >= INTEGER_FORMAT_RANGE_START && pixelFormatForInternalFormat(internalFormat) <= INTEGER_FORMAT_RANGE_END || pixelFormatForInternalFormat(internalFormat) == INTEGER_RG_FORMAT;
   }

   private static int parseIntegerInternalFormat(String name) {
      String[] channelPrefixes = new String[]{INTEGER_CHANNEL_PREFIX_R, INTEGER_CHANNEL_PREFIX_RG, INTEGER_CHANNEL_PREFIX_RGB, INTEGER_CHANNEL_PREFIX_RGBA};
      int[][] formats = new int[][]{
         {GL_R8I, GL_R8UI, GL_R16I, GL_R16UI, GL_R32I, GL_R32UI},
         {GL_RG8I, GL_RG8UI, GL_RG16I, GL_RG16UI, GL_RG32I, GL_RG32UI},
         {GL_RGB8I, GL_RGB8UI, GL_RGB16I, GL_RGB16UI, GL_RGB32I, GL_RGB32UI},
         {GL_RGBA8I, GL_RGBA8UI, GL_RGBA16I, GL_RGBA16UI, GL_RGBA32I, GL_RGBA32UI}
      };
      String[] typeSuffixes = new String[]{INTEGER_TYPE_SUFFIX_8I, INTEGER_TYPE_SUFFIX_8UI, INTEGER_TYPE_SUFFIX_16I, INTEGER_TYPE_SUFFIX_16UI, INTEGER_TYPE_SUFFIX_32I, INTEGER_TYPE_SUFFIX_32UI};

      for (int channel = 0; channel < channelPrefixes.length; channel++) {
         for (int type = 0; type < typeSuffixes.length; type++) {
            if (name.equals(channelPrefixes[channel] + typeSuffixes[type])) {
               return formats[channel][type];
            }
         }
      }

      return 0;
   }

   static int parseInternalFormat(String name) {
      switch (name.toUpperCase(Locale.ROOT)) {
         case INTERNAL_NAME_RGBA:
         case INTERNAL_NAME_RGBA8:
            return GL_RGBA8;
         case INTERNAL_NAME_RGB:
         case INTERNAL_NAME_RGB8:
            return GL_RGB8;
         case INTERNAL_NAME_R8:
            return GL_R8;
         case INTERNAL_NAME_RG8:
            return GL_RG8;
         case INTERNAL_NAME_R16:
            return GL_R16;
         case INTERNAL_NAME_RG16:
            return GL_RG16;
         case INTERNAL_NAME_RGB16:
            return GL_RGB16;
         case INTERNAL_NAME_RGBA16:
            return GL_RGBA16;
         case INTERNAL_NAME_R16F:
            return GL_R16F;
         case INTERNAL_NAME_RG16F:
            return GL_RG16F;
         case INTERNAL_NAME_RGB16F:
            return GL_RGB16F;
         case INTERNAL_NAME_RGBA16F:
            return GL_RGBA16F;
         case INTERNAL_NAME_R32F:
            return GL_R32F;
         case INTERNAL_NAME_RG32F:
            return GL_RG32F;
         case INTERNAL_NAME_RGB32F:
            return GL_RGB32F;
         case INTERNAL_NAME_RGBA32F:
            return GL_RGBA32F;
         case INTERNAL_NAME_RGB10_A2:
            return GL_RGB10_A2;
         case INTERNAL_NAME_R11F_G11F_B10F:
            return GL_R11F_G11F_B10F;
         case INTERNAL_NAME_RGB9_E5:
            return GL_RGB9_E5;
         case INTERNAL_NAME_RGB5_A1:
            return GL_RGB5_A1;
         case INTERNAL_NAME_RGBA4:
            return GL_RGBA4;
         case INTERNAL_NAME_R8_SNORM:
            return GL_R8_SNORM;
         case INTERNAL_NAME_RGBA8_SNORM:
            return GL_RGBA8_SNORM;
         case INTERNAL_NAME_RGB8_SNORM:
            return GL_RGB8_SNORM;
         case INTERNAL_NAME_RGBA16_SNORM:
            return GL_RGBA16_SNORM;
         case INTERNAL_NAME_RG8_SNORM:
            return GL_RG8_SNORM;
         case INTERNAL_NAME_R16_SNORM:
            return GL_R16_SNORM;
         case INTERNAL_NAME_RG16_SNORM:
            return GL_RG16_SNORM;
         case INTERNAL_NAME_RGB16_SNORM:
            return GL_RGB16_SNORM;
         case INTERNAL_NAME_RGB10_A2UI:
            return GL_RGB10_A2UI;
         case INTERNAL_NAME_R3_G3_B2:
            return 10768;
         default:
            int integerFormat = parseIntegerInternalFormat(name.toUpperCase(Locale.ROOT));
            return integerFormat != 0 ? integerFormat : DEFAULT_INTERNAL_RGBA8;
      }
   }
}
