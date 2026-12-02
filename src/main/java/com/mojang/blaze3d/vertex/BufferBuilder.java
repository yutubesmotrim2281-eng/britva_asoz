package com.mojang.blaze3d.vertex;

import java.nio.ByteOrder;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.lwjgl.system.MemoryUtil;
import sg.ShaderPackVertexWriter;
import sg.ShaderPackManager;
import sg.ShaderPackVertexFormats;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;

@OnlyIn(Dist.CLIENT)
public class BufferBuilder implements VertexConsumer {
   private static final long Iъ = -1L;
   private static final long Iя = -1L;
   private static final boolean IS_LITTLE_ENDIAN = ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN;
   private final ByteBufferBuilder buffer;
   private long vertexPointer = -1L;
   private int vertices;
   private final VertexFormat format;
   private final VertexFormat.Mode mode;
   private final boolean fastFormat;
   private final boolean fullFormat;
   private final int vertexSize;
   private final int initialElementsToFill;
   private final int[] offsetsByElement;
   private final boolean shaderTerrainFormat;
   private final boolean shaderExtendedFormat;
   private final boolean shaderQuadNormals;
   private int elementsToFill;
   private boolean building = true;

   @Override
   public VertexConsumer setColor(int arg0_m5b152471b31a9918, int arg1_m5b152471b31a9918, int arg2_m5b152471b31a9918, int arg3_m5b152471b31a9918) {
      long local5_1_m5b152471b31a9918 = this.beginElement(VertexFormatElement.COLOR);
      if (local5_1_m5b152471b31a9918 != -1L) {
         MemoryUtil.memPutByte(local5_1_m5b152471b31a9918, (byte)arg0_m5b152471b31a9918);
         MemoryUtil.memPutByte(local5_1_m5b152471b31a9918 + 1L, (byte)arg1_m5b152471b31a9918);
         MemoryUtil.memPutByte(local5_1_m5b152471b31a9918 + 2L, (byte)arg2_m5b152471b31a9918);
         MemoryUtil.memPutByte(local5_1_m5b152471b31a9918 + 3L, (byte)arg3_m5b152471b31a9918);
      }

      return this;
   }

   public MeshData buildOrThrow() {
      MeshData local1_1_m3e61f2fdb1d919a3 = this.build();
      if (local1_1_m3e61f2fdb1d919a3 == null) {
         throw new IllegalStateException("BufferBuilder was empty");
      } else {
         return local1_1_m3e61f2fdb1d919a3;
      }
   }

   @Nullable
   public MeshData build() {
      this.ensureBuilding();
      this.endLastVertex();
      MeshData local1_1_m3d2107d8b1f03f98 = this.storeMesh();
      this.building = false;
      this.vertexPointer = -1L;
      return local1_1_m3d2107d8b1f03f98;
   }

   @Override
   public void addVertex(
      float arg0_mc1e02b93536e6ea4,
      float arg1_mc1e02b93536e6ea4,
      float arg2_mc1e02b93536e6ea4,
      int arg3_mc1e02b93536e6ea4,
      float arg4_mc1e02b93536e6ea4,
      float arg5_mc1e02b93536e6ea4,
      int arg6_mc1e02b93536e6ea4,
      int arg7_mc1e02b93536e6ea4,
      float arg8_mc1e02b93536e6ea4,
      float arg9_mc1e02b93536e6ea4,
      float arg10_mc1e02b93536e6ea4
   ) {
      if (this.fastFormat) {
         long local12_1_mc1e02b93536e6ea4 = this.beginVertex();
         MemoryUtil.memPutFloat(local12_1_mc1e02b93536e6ea4 + 0L, arg0_mc1e02b93536e6ea4);
         MemoryUtil.memPutFloat(local12_1_mc1e02b93536e6ea4 + 4L, arg1_mc1e02b93536e6ea4);
         MemoryUtil.memPutFloat(local12_1_mc1e02b93536e6ea4 + 8L, arg2_mc1e02b93536e6ea4);
         putRgba(local12_1_mc1e02b93536e6ea4 + 12L, arg3_mc1e02b93536e6ea4);
         MemoryUtil.memPutFloat(local12_1_mc1e02b93536e6ea4 + 16L, arg4_mc1e02b93536e6ea4);
         MemoryUtil.memPutFloat(local12_1_mc1e02b93536e6ea4 + 20L, arg5_mc1e02b93536e6ea4);
         long local14_2_mc1e02b93536e6ea4;
         if (this.fullFormat) {
            putPackedUv(local12_1_mc1e02b93536e6ea4 + 24L, arg6_mc1e02b93536e6ea4);
            local14_2_mc1e02b93536e6ea4 = local12_1_mc1e02b93536e6ea4 + 28L;
         } else {
            local14_2_mc1e02b93536e6ea4 = local12_1_mc1e02b93536e6ea4 + 24L;
         }

         putPackedUv(local14_2_mc1e02b93536e6ea4 + 0L, arg7_mc1e02b93536e6ea4);
         MemoryUtil.memPutByte(local14_2_mc1e02b93536e6ea4 + 4L, normalIntValue(arg8_mc1e02b93536e6ea4));
         MemoryUtil.memPutByte(local14_2_mc1e02b93536e6ea4 + 5L, normalIntValue(arg9_mc1e02b93536e6ea4));
         MemoryUtil.memPutByte(local14_2_mc1e02b93536e6ea4 + 6L, normalIntValue(arg10_mc1e02b93536e6ea4));
      } else {
         VertexConsumer.super.addVertex(
            arg0_mc1e02b93536e6ea4,
            arg1_mc1e02b93536e6ea4,
            arg2_mc1e02b93536e6ea4,
            arg3_mc1e02b93536e6ea4,
            arg4_mc1e02b93536e6ea4,
            arg5_mc1e02b93536e6ea4,
            arg6_mc1e02b93536e6ea4,
            arg7_mc1e02b93536e6ea4,
            arg8_mc1e02b93536e6ea4,
            arg9_mc1e02b93536e6ea4,
            arg10_mc1e02b93536e6ea4
         );
      }
   }

   private static void putRgba(long arg0_ma709f7b831305162, int arg1_ma709f7b831305162) {
      int local3_1_ma709f7b831305162 = ARGB.toABGR(arg1_ma709f7b831305162);
      MemoryUtil.memPutInt(arg0_ma709f7b831305162, IS_LITTLE_ENDIAN ? local3_1_ma709f7b831305162 : Integer.reverseBytes(local3_1_ma709f7b831305162));
   }

   @Override
   public VertexConsumer setNormal(float arg0_m7d656aefb9b40c41, float arg1_m7d656aefb9b40c41, float arg2_m7d656aefb9b40c41) {
      long local4_1_m7d656aefb9b40c41 = this.beginElement(VertexFormatElement.NORMAL);
      if (local4_1_m7d656aefb9b40c41 != -1L) {
         MemoryUtil.memPutByte(local4_1_m7d656aefb9b40c41, normalIntValue(arg0_m7d656aefb9b40c41));
         MemoryUtil.memPutByte(local4_1_m7d656aefb9b40c41 + 1L, normalIntValue(arg1_m7d656aefb9b40c41));
         MemoryUtil.memPutByte(local4_1_m7d656aefb9b40c41 + 2L, normalIntValue(arg2_m7d656aefb9b40c41));
      }

      return this;
   }

   @Nullable
   private MeshData storeMesh() {
      if (this.vertices == 0) {
         return null;
      }

      ByteBufferBuilder.Result local1_2_m31029162b50c7b3d = this.buffer.build();
      if (local1_2_m31029162b50c7b3d == null) {
         return null;
      }

      int local2_4_m31029162b50c7b3d = this.mode.indexCount(this.vertices);
      VertexFormat.IndexType local3_5_m31029162b50c7b3d = VertexFormat.IndexType.least(this.vertices);
      return new MeshData(
         local1_2_m31029162b50c7b3d, new MeshData.DrawState(this.format, this.vertices, local2_4_m31029162b50c7b3d, this.mode, local3_5_m31029162b50c7b3d)
      );
   }

   private VertexConsumer uvShort(short arg0_mcf6a5466e09235d7, short arg1_mcf6a5466e09235d7, VertexFormatElement arg2_mcf6a5466e09235d7) {
      long local4_1_mcf6a5466e09235d7 = this.beginElement(arg2_mcf6a5466e09235d7);
      if (local4_1_mcf6a5466e09235d7 != -1L) {
         MemoryUtil.memPutShort(local4_1_mcf6a5466e09235d7, arg0_mcf6a5466e09235d7);
         MemoryUtil.memPutShort(local4_1_mcf6a5466e09235d7 + 2L, arg1_mcf6a5466e09235d7);
      }

      return this;
   }

   private static void putPackedUv(long arg0_m643151dfc390185c, int arg1_m643151dfc390185c) {
      if (IS_LITTLE_ENDIAN) {
         MemoryUtil.memPutInt(arg0_m643151dfc390185c, arg1_m643151dfc390185c);
      } else {
         MemoryUtil.memPutShort(arg0_m643151dfc390185c, (short)(arg1_m643151dfc390185c & 65535));
         MemoryUtil.memPutShort(arg0_m643151dfc390185c + 2L, (short)(arg1_m643151dfc390185c >> 16 & 65535));
      }
   }

   private void endLastVertex() {
      if (this.vertices != 0) {
         boolean local1_1_m8006624210454e0e = ItemRenderer.isRenderItemGui();
         if (this.shaderExtendedFormat && !local1_1_m8006624210454e0e && this.vertices % 4 == 0) {
            sg.ShaderPackVertexWriter.writeQuadAttributes(this.vertexPointer, this.vertexSize, this.offsetsByElement);
         } else if (this.shaderQuadNormals && !local1_1_m8006624210454e0e && this.vertices % 4 == 0) {
            sg.ShaderPackVertexWriter.writeQuadNormal(this.vertexPointer, this.vertexSize, this.offsetsByElement);
         }

         if (this.elementsToFill != 0) {
            String local2_4_m8006624210454e0e = VertexFormatElement.elementsFromMask(this.elementsToFill)
               .map(this.format::getElementName)
               .collect(Collectors.joining(", "));
            throw new IllegalStateException("Missing elements in vertex: " + local2_4_m8006624210454e0e);
         }

         if (this.mode == VertexFormat.Mode.LINES || this.mode == VertexFormat.Mode.LINE_STRIP) {
            long local2_7_m8006624210454e0e = this.buffer.reserve(this.vertexSize);
            MemoryUtil.memCopy(local2_7_m8006624210454e0e - this.vertexSize, local2_7_m8006624210454e0e, this.vertexSize);
            this.vertices++;
         }
      }
   }

   public BufferBuilder(ByteBufferBuilder arg0_mbaafec699d037fa4, VertexFormat.Mode arg1_mbaafec699d037fa4, VertexFormat arg2_mbaafec699d037fa4) {
      if (!arg2_mbaafec699d037fa4.contains(VertexFormatElement.POSITION)) {
         throw new IllegalArgumentException("Cannot build mesh with no position element");
      }

      this.buffer = arg0_mbaafec699d037fa4;
      this.mode = arg1_mbaafec699d037fa4;
      this.format = arg2_mbaafec699d037fa4;
      this.vertexSize = arg2_mbaafec699d037fa4.getVertexSize();
      this.shaderTerrainFormat = arg2_mbaafec699d037fa4 == sg.ShaderPackVertexFormats.TERRAIN;
      this.shaderExtendedFormat = this.shaderTerrainFormat || arg2_mbaafec699d037fa4 == sg.ShaderPackVertexFormats.ENTITY;
      this.shaderQuadNormals = !this.shaderExtendedFormat
         && arg1_mbaafec699d037fa4 == VertexFormat.Mode.QUADS
         && arg2_mbaafec699d037fa4.contains(VertexFormatElement.NORMAL)
         && sg.ShaderPackManager.isEnabled();
      this.initialElementsToFill = arg2_mbaafec699d037fa4.getElementsMask() & ~VertexFormatElement.POSITION.mask() & ~sg.ShaderPackVertexWriter.EXTENDED_ATTRIBUTE_MASK;
      this.offsetsByElement = arg2_mbaafec699d037fa4.getOffsetsByElement();
      boolean local4_12_mbaafec699d037fa4 = arg2_mbaafec699d037fa4 == com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY || arg2_mbaafec699d037fa4 == sg.ShaderPackVertexFormats.ENTITY;
      boolean local5_15_mbaafec699d037fa4 = arg2_mbaafec699d037fa4 == com.mojang.blaze3d.vertex.DefaultVertexFormat.BLOCK;
      this.fastFormat = local4_12_mbaafec699d037fa4 || local5_15_mbaafec699d037fa4;
      this.fullFormat = local4_12_mbaafec699d037fa4;
   }

   private static byte normalIntValue(float arg0_mc04ce5405b18f2c1) {
      return (byte)((int)(Mth.clamp(arg0_mc04ce5405b18f2c1, -1.0F, 1.0F) * 127.0F) & 0xFF);
   }

   @Override
   public VertexConsumer setColor(int arg0_m9dd9682bce31f804) {
      long local2_1_m9dd9682bce31f804 = this.beginElement(VertexFormatElement.COLOR);
      if (local2_1_m9dd9682bce31f804 != -1L) {
         putRgba(local2_1_m9dd9682bce31f804, arg0_m9dd9682bce31f804);
      }

      return this;
   }

   @Override
   public VertexConsumer addVertex(float arg0_m4e48583d5e5972ea, float arg1_m4e48583d5e5972ea, float arg2_m4e48583d5e5972ea) {
      long local4_1_m4e48583d5e5972ea = this.beginVertex() + this.offsetsByElement[VertexFormatElement.POSITION.id()];
      this.elementsToFill = this.initialElementsToFill;
      MemoryUtil.memPutFloat(local4_1_m4e48583d5e5972ea, arg0_m4e48583d5e5972ea);
      MemoryUtil.memPutFloat(local4_1_m4e48583d5e5972ea + 4L, arg1_m4e48583d5e5972ea);
      MemoryUtil.memPutFloat(local4_1_m4e48583d5e5972ea + 8L, arg2_m4e48583d5e5972ea);
      if (this.shaderTerrainFormat) {
         sg.ShaderPackVertexWriter.writeContextAttributes(this.vertexPointer, this.offsetsByElement, arg0_m4e48583d5e5972ea, arg1_m4e48583d5e5972ea, arg2_m4e48583d5e5972ea);
      }

      return this;
   }

   private long beginVertex() {
      this.ensureBuilding();
      this.endLastVertex();
      this.vertices++;
      long local1_1_m1014bf2e6c8db093 = this.buffer.reserve(this.vertexSize);
      this.vertexPointer = local1_1_m1014bf2e6c8db093;
      return local1_1_m1014bf2e6c8db093;
   }

   @Override
   public VertexConsumer setUv2(int arg0_me00e7cd9a1d0f6a0, int arg1_me00e7cd9a1d0f6a0) {
      return this.uvShort((short)arg0_me00e7cd9a1d0f6a0, (short)arg1_me00e7cd9a1d0f6a0, VertexFormatElement.UV2);
   }

   @Override
   public VertexConsumer setOverlay(int arg0_me8f2dc726cc91d3e) {
      long local2_1_me8f2dc726cc91d3e = this.beginElement(VertexFormatElement.UV1);
      if (local2_1_me8f2dc726cc91d3e != -1L) {
         putPackedUv(local2_1_me8f2dc726cc91d3e, arg0_me8f2dc726cc91d3e);
      }

      return this;
   }

   private void ensureBuilding() {
      if (!this.building) {
         throw new IllegalStateException("Not building!");
      }
   }

   private long beginElement(VertexFormatElement arg0_m6399d89f9f6568f8) {
      int local2_1_m6399d89f9f6568f8 = this.elementsToFill;
      int local3_2_m6399d89f9f6568f8 = local2_1_m6399d89f9f6568f8 & ~arg0_m6399d89f9f6568f8.mask();
      if (local3_2_m6399d89f9f6568f8 == local2_1_m6399d89f9f6568f8) {
         return -1L;
      } else {
         this.elementsToFill = local3_2_m6399d89f9f6568f8;
         long local4_4_m6399d89f9f6568f8 = this.vertexPointer;
         if (local4_4_m6399d89f9f6568f8 == -1L) {
            throw new IllegalArgumentException("Not currently building vertex");
         } else {
            return local4_4_m6399d89f9f6568f8 + this.offsetsByElement[arg0_m6399d89f9f6568f8.id()];
         }
      }
   }

   @Override
   public VertexConsumer setLight(int arg0_mdee157b990aa64f7) {
      long local2_1_mdee157b990aa64f7 = this.beginElement(VertexFormatElement.UV2);
      if (local2_1_mdee157b990aa64f7 != -1L) {
         putPackedUv(local2_1_mdee157b990aa64f7, arg0_mdee157b990aa64f7);
      }

      return this;
   }

   @Override
   public VertexConsumer setUv1(int arg0_m488577e8d497cc78, int arg1_m488577e8d497cc78) {
      return this.uvShort((short)arg0_m488577e8d497cc78, (short)arg1_m488577e8d497cc78, VertexFormatElement.UV1);
   }

   @Override
   public VertexConsumer setUv(float arg0_m420dd3ae429f537d, float arg1_m420dd3ae429f537d) {
      long local3_1_m420dd3ae429f537d = this.beginElement(VertexFormatElement.UV0);
      if (local3_1_m420dd3ae429f537d != -1L) {
         MemoryUtil.memPutFloat(local3_1_m420dd3ae429f537d, arg0_m420dd3ae429f537d);
         MemoryUtil.memPutFloat(local3_1_m420dd3ae429f537d + 4L, arg1_m420dd3ae429f537d);
      }

      return this;
   }
}
