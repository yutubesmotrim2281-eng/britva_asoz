package sg;

import com.mojang.blaze3d.vertex.VertexFormatElement;
import net.minecraft.util.Mth;
import org.lwjgl.system.MemoryUtil;

public final class ShaderPackVertexWriter {
   public static final int EXTENDED_ATTRIBUTE_MASK = sg.ShaderPackVertexFormats.ENTITY_ID.mask() | sg.ShaderPackVertexFormats.MID_TEX_COORD.mask() | sg.ShaderPackVertexFormats.TANGENT.mask() | sg.ShaderPackVertexFormats.MID_BLOCK.mask();
   private static final boolean DISABLE_WINDING = Boolean.getBoolean(sg.ShaderPackVertexWriter.DISABLE_WINDING_PROPERTY);
   private static final String ZEROED_ATTRIBUTES = System.getProperty(sg.ShaderPackVertexWriter.ZEROED_ATTRIBUTES_PROPERTY, "");
   private static final String ZERO_ENTITY_TOKEN = "entity";
   private static final long FLUID_FLAG_OFFSET = 2L;
   private static final String ZERO_MID_BLOCK_TOKEN = "midblock";
   private static final long MID_BLOCK_Z_OFFSET = 2L;
   private static final long QUAD_NORMAL_BACKSTEP_VERTICES = 3L;
   private static final long QUAD_NORMAL_VERTEX2_INDEX = 2L;
   private static final long QUAD_NORMAL_VERTEX3_INDEX = 3L;
   private static final long QUAD_NORMAL_VERTEX2_Y_OFFSET = 4L;
   private static final long QUAD_NORMAL_VERTEX0_Y_OFFSET = 4L;
   private static final long QUAD_NORMAL_VERTEX2_Z_OFFSET = 8L;
   private static final long QUAD_NORMAL_VERTEX0_Z_OFFSET = 8L;
   private static final long QUAD_NORMAL_VERTEX3_Y_OFFSET = 4L;
   private static final long QUAD_NORMAL_VERTEX1_Y_OFFSET = 4L;
   private static final long QUAD_NORMAL_VERTEX3_Z_OFFSET = 8L;
   private static final long QUAD_NORMAL_VERTEX1_Z_OFFSET = 8L;
   private static final float QUAD_NORMAL_EPSILON = 1.0E-9F;
   private static final long QUAD_NORMAL_Z_BYTE_OFFSET = 2L;
   private static final long QUAD_ATTRIBUTE_BACKSTEP_VERTICES = 3L;
   private static final long UV_V_OFFSET = 4L;
   private static final float MID_U_SCALE = 0.25F;
   private static final float MID_V_SCALE = 0.25F;
   private static final long QUAD_VERTEX0_Y_OFFSET = 4L;
   private static final long QUAD_VERTEX0_Z_OFFSET = 8L;
   private static final long QUAD_VERTEX0_V_OFFSET = 4L;
   private static final long QUAD_VERTEX2_INDEX = 2L;
   private static final long QUAD_VERTEX1_Y_OFFSET = 4L;
   private static final long QUAD_VERTEX1_Z_OFFSET = 8L;
   private static final long QUAD_VERTEX1_V_OFFSET = 4L;
   private static final long QUAD_VERTEX2_Y_OFFSET = 4L;
   private static final long QUAD_VERTEX2_Z_OFFSET = 8L;
   private static final long QUAD_VERTEX2_V_OFFSET = 4L;
   private static final long QUAD_VERTEX3_INDEX = 3L;
   private static final long QUAD_VERTEX3_Y_OFFSET = 4L;
   private static final long QUAD_DIAGONAL_VERTEX1_Y_OFFSET = 4L;
   private static final long QUAD_VERTEX3_Z_OFFSET = 8L;
   private static final long QUAD_DIAGONAL_VERTEX1_Z_OFFSET = 8L;
   private static final float FACE_NORMAL_EPSILON = 1.0E-9F;
   private static final long FACE_NORMAL_Z_BYTE_OFFSET = 2L;
   private static final float NORMAL_X_DIVISOR = 127.0F;
   private static final float NORMAL_Y_DIVISOR = 127.0F;
   private static final long NORMAL_Z_BYTE_OFFSET = 2L;
   private static final float NORMAL_Z_DIVISOR = 127.0F;
   private static final float UV_DETERMINANT_EPSILON = 1.0E-9F;
   private static final float TANGENT_X_FALLBACK_VERTICAL_THRESHOLD = 0.9F;
   private static final float TANGENT_Z_FALLBACK_VERTICAL_THRESHOLD = 0.9F;
   private static final float TANGENT_LENGTH_EPSILON = 1.0E-9F;
   private static final float NEGATIVE_HANDEDNESS = -1.0F;
   private static final String ZERO_MID_UV_TOKEN = "midtex";
   private static final String ZERO_TANGENT_TOKEN = "tangent";
   private static final long MID_UV_V_OFFSET = 4L;
   private static final long TANGENT_Y_OFFSET = 4L;
   private static final long TANGENT_Z_OFFSET = 8L;
   private static final long TANGENT_HANDEDNESS_OFFSET = 12L;
   private static final float NORMAL_COMPONENT_SCALE = 127.0F;
   private static final float MID_BLOCK_COMPONENT_SCALE = 64.0F;
   private static final String DISABLE_WINDING_PROPERTY = "britva.shaders.nowinding";
   private static final String ZEROED_ATTRIBUTES_PROPERTY = "britva.shaders.zero";

   private static byte packNormal(float component) {
      return (byte)Mth.clamp(Math.round(component * NORMAL_COMPONENT_SCALE), -127, 127);
   }

   public static void writeContextAttributes(
      long vertexAddress, int[] offsets, float x, float y, float z
   ) {
      sg.ShaderPackVertexFormats.BlockContext blockContext = sg.ShaderPackVertexFormats.getBlockContext();
      long entityAddress = vertexAddress + offsets[sg.ShaderPackVertexFormats.ENTITY_ID.id()];
      boolean zeroEntity = ZEROED_ATTRIBUTES.contains(ZERO_ENTITY_TOKEN);
      MemoryUtil.memPutShort(entityAddress, zeroEntity ? 0 : blockContext.getBlockId());
      MemoryUtil.memPutShort(entityAddress + FLUID_FLAG_OFFSET, zeroEntity ? 0 : blockContext.getFluidFlag());
      long midBlockAddress = vertexAddress + offsets[sg.ShaderPackVertexFormats.MID_BLOCK.id()];
      boolean zeroMidBlock = ZEROED_ATTRIBUTES.contains(ZERO_MID_BLOCK_TOKEN);
      MemoryUtil.memPutByte(midBlockAddress, zeroMidBlock ? 0 : packMidBlock(blockContext.getCenterX() - x));
      MemoryUtil.memPutByte(midBlockAddress + 1L, zeroMidBlock ? 0 : packMidBlock(blockContext.getCenterY() - y));
      MemoryUtil.memPutByte(midBlockAddress + MID_BLOCK_Z_OFFSET, zeroMidBlock ? 0 : packMidBlock(blockContext.getCenterZ() - z));
   }

   private ShaderPackVertexWriter() {
   }

   public static void writeQuadNormal(long lastVertexAddress, int stride, int[] offsets) {
      long firstVertexAddress = lastVertexAddress - QUAD_NORMAL_BACKSTEP_VERTICES * stride;
      int positionOffset = offsets[VertexFormatElement.POSITION.id()];
      int normalOffset = offsets[VertexFormatElement.NORMAL.id()];
      long secondVertexAddress = firstVertexAddress + stride;
      long thirdVertexAddress = firstVertexAddress + QUAD_NORMAL_VERTEX2_INDEX * stride;
      long fourthVertexAddress = firstVertexAddress + QUAD_NORMAL_VERTEX3_INDEX * stride;
      float diagonal02X = MemoryUtil.memGetFloat(thirdVertexAddress + positionOffset)
         - MemoryUtil.memGetFloat(firstVertexAddress + positionOffset);
      float diagonal02Y = MemoryUtil.memGetFloat(thirdVertexAddress + positionOffset + QUAD_NORMAL_VERTEX2_Y_OFFSET)
         - MemoryUtil.memGetFloat(firstVertexAddress + positionOffset + QUAD_NORMAL_VERTEX0_Y_OFFSET);
      float diagonal02Z = MemoryUtil.memGetFloat(thirdVertexAddress + positionOffset + QUAD_NORMAL_VERTEX2_Z_OFFSET)
         - MemoryUtil.memGetFloat(firstVertexAddress + positionOffset + QUAD_NORMAL_VERTEX0_Z_OFFSET);
      float diagonal13X = MemoryUtil.memGetFloat(fourthVertexAddress + positionOffset)
         - MemoryUtil.memGetFloat(secondVertexAddress + positionOffset);
      float diagonal13Y = MemoryUtil.memGetFloat(fourthVertexAddress + positionOffset + QUAD_NORMAL_VERTEX3_Y_OFFSET)
         - MemoryUtil.memGetFloat(secondVertexAddress + positionOffset + QUAD_NORMAL_VERTEX1_Y_OFFSET);
      float diagonal13Z = MemoryUtil.memGetFloat(fourthVertexAddress + positionOffset + QUAD_NORMAL_VERTEX3_Z_OFFSET)
         - MemoryUtil.memGetFloat(secondVertexAddress + positionOffset + QUAD_NORMAL_VERTEX1_Z_OFFSET);
      float normalX = diagonal02Y * diagonal13Z
         - diagonal13Y * diagonal02Z;
      float normalY = diagonal02Z * diagonal13X
         - diagonal13Z * diagonal02X;
      float normalZ = diagonal02X * diagonal13Y
         - diagonal13X * diagonal02Y;
      float normalLength = Mth.sqrt(
         normalX * normalX
            + normalY * normalY
            + normalZ * normalZ
      );
      if (!(normalLength <= QUAD_NORMAL_EPSILON) && !DISABLE_WINDING) {
         byte packedNormalX = packNormal(normalX / normalLength);
         byte packedNormalY = packNormal(normalY / normalLength);
         byte packedNormalZ = packNormal(normalZ / normalLength);

         for (int vertexIndex = 0; vertexIndex < 4; vertexIndex++) {
            long vertexAddress = firstVertexAddress + (long)vertexIndex * stride;
            MemoryUtil.memPutByte(vertexAddress + normalOffset, packedNormalX);
            MemoryUtil.memPutByte(vertexAddress + normalOffset + 1L, packedNormalY);
            MemoryUtil.memPutByte(vertexAddress + normalOffset + QUAD_NORMAL_Z_BYTE_OFFSET, packedNormalZ);
         }
      }
   }

   public static void writeQuadAttributes(long lastVertexAddress, int stride, int[] offsets) {
      long firstVertexAddress = lastVertexAddress - QUAD_ATTRIBUTE_BACKSTEP_VERTICES * stride;
      int positionOffset = offsets[VertexFormatElement.POSITION.id()];
      int uvOffset = offsets[VertexFormatElement.UV0.id()];
      int normalOffset = offsets[VertexFormatElement.NORMAL.id()];
      int midUvOffset = offsets[sg.ShaderPackVertexFormats.MID_TEX_COORD.id()];
      int tangentOffset = offsets[sg.ShaderPackVertexFormats.TANGENT.id()];
      float midU = 0.0F;
      float midV = 0.0F;

      for (int uvVertexIndex = 0; uvVertexIndex < 4; uvVertexIndex++) {
         long uvVertexAddress = firstVertexAddress + (long)uvVertexIndex * stride;
         midU += MemoryUtil.memGetFloat(uvVertexAddress + uvOffset);
         midV += MemoryUtil.memGetFloat(uvVertexAddress + uvOffset + UV_V_OFFSET);
      }

      midU *= MID_U_SCALE;
      midV *= MID_V_SCALE;
      float x0 = MemoryUtil.memGetFloat(firstVertexAddress + positionOffset);
      float y0 = MemoryUtil.memGetFloat(firstVertexAddress + positionOffset + QUAD_VERTEX0_Y_OFFSET);
      float z0 = MemoryUtil.memGetFloat(firstVertexAddress + positionOffset + QUAD_VERTEX0_Z_OFFSET);
      float u0 = MemoryUtil.memGetFloat(firstVertexAddress + uvOffset);
      float v0 = MemoryUtil.memGetFloat(firstVertexAddress + uvOffset + QUAD_VERTEX0_V_OFFSET);
      long secondVertexAddress = firstVertexAddress + stride;
      long thirdVertexAddress = firstVertexAddress + QUAD_VERTEX2_INDEX * stride;
      float edge01X = MemoryUtil.memGetFloat(secondVertexAddress + positionOffset) - x0;
      float edge01Y = MemoryUtil.memGetFloat(secondVertexAddress + positionOffset + QUAD_VERTEX1_Y_OFFSET)
         - y0;
      float edge01Z = MemoryUtil.memGetFloat(secondVertexAddress + positionOffset + QUAD_VERTEX1_Z_OFFSET)
         - z0;
      float deltaU01 = MemoryUtil.memGetFloat(secondVertexAddress + uvOffset) - u0;
      float deltaV01 = MemoryUtil.memGetFloat(secondVertexAddress + uvOffset + QUAD_VERTEX1_V_OFFSET)
         - v0;
      float edge02X = MemoryUtil.memGetFloat(thirdVertexAddress + positionOffset) - x0;
      float edge02Y = MemoryUtil.memGetFloat(thirdVertexAddress + positionOffset + QUAD_VERTEX2_Y_OFFSET)
         - y0;
      float edge02Z = MemoryUtil.memGetFloat(thirdVertexAddress + positionOffset + QUAD_VERTEX2_Z_OFFSET)
         - z0;
      float deltaU02 = MemoryUtil.memGetFloat(thirdVertexAddress + uvOffset) - u0;
      float deltaV02 = MemoryUtil.memGetFloat(thirdVertexAddress + uvOffset + QUAD_VERTEX2_V_OFFSET)
         - v0;
      long fourthVertexAddress = firstVertexAddress + QUAD_VERTEX3_INDEX * stride;
      float diagonal13X = MemoryUtil.memGetFloat(fourthVertexAddress + positionOffset)
         - MemoryUtil.memGetFloat(secondVertexAddress + positionOffset);
      float diagonal13Y = MemoryUtil.memGetFloat(fourthVertexAddress + positionOffset + QUAD_VERTEX3_Y_OFFSET)
         - MemoryUtil.memGetFloat(secondVertexAddress + positionOffset + QUAD_DIAGONAL_VERTEX1_Y_OFFSET);
      float diagonal13Z = MemoryUtil.memGetFloat(fourthVertexAddress + positionOffset + QUAD_VERTEX3_Z_OFFSET)
         - MemoryUtil.memGetFloat(secondVertexAddress + positionOffset + QUAD_DIAGONAL_VERTEX1_Z_OFFSET);
      float faceNormalX = edge02Y * diagonal13Z
         - diagonal13Y * edge02Z;
      float faceNormalY = edge02Z * diagonal13X
         - diagonal13Z * edge02X;
      float faceNormalZ = edge02X * diagonal13Y
         - diagonal13X * edge02Y;
      float faceNormalLength = Mth.sqrt(
         faceNormalX * faceNormalX
            + faceNormalY * faceNormalY
            + faceNormalZ * faceNormalZ
      );
      float normalX;
      float normalY;
      float normalZ;
      if (faceNormalLength > FACE_NORMAL_EPSILON && !DISABLE_WINDING) {
         normalX = faceNormalX / faceNormalLength;
         normalY = faceNormalY / faceNormalLength;
         normalZ = faceNormalZ / faceNormalLength;

         for (int normalVertexIndex = 0; normalVertexIndex < 4; normalVertexIndex++) {
            long normalVertexAddress = firstVertexAddress + (long)normalVertexIndex * stride;
            MemoryUtil.memPutByte(normalVertexAddress + normalOffset, packNormal(normalX));
            MemoryUtil.memPutByte(normalVertexAddress + normalOffset + 1L, packNormal(normalY));
            MemoryUtil.memPutByte(normalVertexAddress + normalOffset + FACE_NORMAL_Z_BYTE_OFFSET, packNormal(normalZ));
         }
      } else {
         normalX = MemoryUtil.memGetByte(firstVertexAddress + normalOffset) / NORMAL_X_DIVISOR;
         normalY = MemoryUtil.memGetByte(firstVertexAddress + normalOffset + 1L) / NORMAL_Y_DIVISOR;
         normalZ = MemoryUtil.memGetByte(firstVertexAddress + normalOffset + NORMAL_Z_BYTE_OFFSET) / NORMAL_Z_DIVISOR;
      }

      float uvDeterminant = deltaU01 * deltaV02
         - deltaU02 * deltaV01;
      float tangentY;
      float tangentZ;
      float bitangentX;
      float bitangentY;
      float bitangentZ;
      float tangentX;
      if (Math.abs(uvDeterminant) < UV_DETERMINANT_EPSILON) {
         tangentX = Math.abs(normalY) > TANGENT_X_FALLBACK_VERTICAL_THRESHOLD ? 1.0F : -normalZ;
         tangentY = 0.0F;
         tangentZ = Math.abs(normalY) > TANGENT_Z_FALLBACK_VERTICAL_THRESHOLD ? 0.0F : normalX;
         bitangentX = normalY * tangentZ
            - normalZ * tangentY;
         bitangentY = normalZ * tangentX
            - normalX * tangentZ;
         bitangentZ = normalX * tangentY
            - normalY * tangentX;
      } else {
         float inverseDeterminant = 1.0F / uvDeterminant;
         tangentX = (
               edge01X * deltaV02 - edge02X * deltaV01
            )
            * inverseDeterminant;
         tangentY = (
               edge01Y * deltaV02 - edge02Y * deltaV01
            )
            * inverseDeterminant;
         tangentZ = (
               edge01Z * deltaV02 - edge02Z * deltaV01
            )
            * inverseDeterminant;
         bitangentX = (
               edge02X * deltaU01 - edge01X * deltaU02
            )
            * inverseDeterminant;
         bitangentY = (
               edge02Y * deltaU01 - edge01Y * deltaU02
            )
            * inverseDeterminant;
         bitangentZ = (
               edge02Z * deltaU01 - edge01Z * deltaU02
            )
            * inverseDeterminant;
      }

      float tangentNormalDot = tangentX * normalX
         + tangentY * normalY
         + tangentZ * normalZ;
      tangentX -= normalX * tangentNormalDot;
      tangentY -= normalY * tangentNormalDot;
      tangentZ -= normalZ * tangentNormalDot;
      float tangentLength = Mth.sqrt(
         tangentX * tangentX
            + tangentY * tangentY
            + tangentZ * tangentZ
      );
      if (tangentLength > TANGENT_LENGTH_EPSILON) {
         tangentX /= tangentLength;
         tangentY /= tangentLength;
         tangentZ /= tangentLength;
      } else {
         tangentX = 1.0F;
         tangentY = 0.0F;
         tangentZ = 0.0F;
      }

      float tangentCrossNormalX = tangentY * normalZ
         - tangentZ * normalY;
      float tangentCrossNormalY = tangentZ * normalX
         - tangentX * normalZ;
      float tangentCrossNormalZ = tangentX * normalY
         - tangentY * normalX;
      float handedness = tangentCrossNormalX * bitangentX
               + tangentCrossNormalY * bitangentY
               + tangentCrossNormalZ * bitangentZ
            < 0.0F
         ? NEGATIVE_HANDEDNESS
         : 1.0F;

      for (int attributeVertexIndex = 0; attributeVertexIndex < 4; attributeVertexIndex++) {
         long attributeVertexAddress = firstVertexAddress + (long)attributeVertexIndex * stride;
         boolean zeroMidUv = ZEROED_ATTRIBUTES.contains(ZERO_MID_UV_TOKEN);
         boolean zeroTangent = ZEROED_ATTRIBUTES.contains(ZERO_TANGENT_TOKEN);
         MemoryUtil.memPutFloat(attributeVertexAddress + midUvOffset, zeroMidUv ? 0.0F : midU);
         MemoryUtil.memPutFloat(
            attributeVertexAddress + midUvOffset + MID_UV_V_OFFSET, zeroMidUv ? 0.0F : midV
         );
         MemoryUtil.memPutFloat(attributeVertexAddress + tangentOffset, zeroTangent ? 0.0F : tangentX);
         MemoryUtil.memPutFloat(
            attributeVertexAddress + tangentOffset + TANGENT_Y_OFFSET, zeroTangent ? 0.0F : tangentY
         );
         MemoryUtil.memPutFloat(
            attributeVertexAddress + tangentOffset + TANGENT_Z_OFFSET, zeroTangent ? 1.0F : tangentZ
         );
         MemoryUtil.memPutFloat(
            attributeVertexAddress + tangentOffset + TANGENT_HANDEDNESS_OFFSET, zeroTangent ? 1.0F : handedness
         );
      }
   }

   public static boolean useSeparateAmbientOcclusion() {
      return sg.ShaderPackVertexFormats.getBlockContext().isActive() && sg.ShaderPackManager.usesSeparateAmbientOcclusion();
   }

   private static byte packMidBlock(float offset) {
      return (byte)Mth.clamp((int)(offset * MID_BLOCK_COMPONENT_SCALE), -128, 127);
   }
}
