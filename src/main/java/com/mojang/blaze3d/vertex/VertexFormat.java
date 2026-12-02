package com.mojang.blaze3d.vertex;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.buffers.BufferUsage;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.Arrays;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class VertexFormat {
   public static final int UNKNOWN_ELEMENT = -1;
   private final List<VertexFormatElement> elements;
   private final List<String> names;
   private final int vertexSize;
   private final int elementsMask;
   private final int[] offsetsByElement = new int[32];
   @Nullable
   private VertexBuffer immediateDrawVertexBuffer;

   public String getElementName(VertexFormatElement arg0_m85a1009d900510da) {
      int local2_1_m85a1009d900510da = this.elements.indexOf(arg0_m85a1009d900510da);
      if (local2_1_m85a1009d900510da == -1) {
         throw new IllegalArgumentException(arg0_m85a1009d900510da + " is not contained in format");
      } else {
         return this.names.get(local2_1_m85a1009d900510da);
      }
   }

   public static VertexFormat.Builder builder() {
      return new VertexFormat.Builder();
   }

   @Override
   public String toString() {
      return "VertexFormat" + this.names;
   }

   VertexFormat(
      List<VertexFormatElement> arg0_m04936c9e91cd0313, List<String> arg1_m04936c9e91cd0313, IntList arg2_m04936c9e91cd0313, int arg3_m04936c9e91cd0313
   ) {
      this.elements = arg0_m04936c9e91cd0313;
      this.names = arg1_m04936c9e91cd0313;
      this.vertexSize = arg3_m04936c9e91cd0313;
      this.elementsMask = arg0_m04936c9e91cd0313.stream()
         .mapToInt(VertexFormatElement::mask)
         .reduce(0, (arg0_md896c8e8a1d62fde, arg1_md896c8e8a1d62fde) -> arg0_md896c8e8a1d62fde | arg1_md896c8e8a1d62fde);

      for (int local5_1_m04936c9e91cd0313 = 0; local5_1_m04936c9e91cd0313 < this.offsetsByElement.length; local5_1_m04936c9e91cd0313++) {
         VertexFormatElement local6_2_m04936c9e91cd0313 = VertexFormatElement.byId(local5_1_m04936c9e91cd0313);
         int local7_5_m04936c9e91cd0313 = local6_2_m04936c9e91cd0313 != null ? arg0_m04936c9e91cd0313.indexOf(local6_2_m04936c9e91cd0313) : -1;
         this.offsetsByElement[local5_1_m04936c9e91cd0313] = local7_5_m04936c9e91cd0313 != -1 ? arg2_m04936c9e91cd0313.getInt(local7_5_m04936c9e91cd0313) : -1;
      }
   }

   public int[] getOffsetsByElement() {
      return this.offsetsByElement;
   }

   public List<VertexFormatElement> getElements() {
      return this.elements;
   }

   public void clearBufferState() {
      RenderSystem.assertOnRenderThread();

      for (int local1_1_m1cce63cae81bac6b = 0; local1_1_m1cce63cae81bac6b < this.elements.size(); local1_1_m1cce63cae81bac6b++) {
         GlStateManager._disableVertexAttribArray(local1_1_m1cce63cae81bac6b);
      }
   }

   public void setupBufferState() {
      RenderSystem.assertOnRenderThread();
      int local1_1_m88beed5201f573b4 = this.getVertexSize();

      for (int local2_2_m88beed5201f573b4 = 0; local2_2_m88beed5201f573b4 < this.elements.size(); local2_2_m88beed5201f573b4++) {
         GlStateManager._enableVertexAttribArray(local2_2_m88beed5201f573b4);
         VertexFormatElement local3_3_m88beed5201f573b4 = this.elements.get(local2_2_m88beed5201f573b4);
         local3_3_m88beed5201f573b4.setupBufferState(local2_2_m88beed5201f573b4, this.getOffset(local3_3_m88beed5201f573b4), local1_1_m88beed5201f573b4);
      }
   }

   public int getElementsMask() {
      return this.elementsMask;
   }

   public int getVertexSize() {
      return this.vertexSize;
   }

   public VertexBuffer getImmediateDrawVertexBuffer() {
      VertexBuffer local1_1_m3dfdcce4b8caa825 = this.immediateDrawVertexBuffer;
      if (local1_1_m3dfdcce4b8caa825 == null) {
         this.immediateDrawVertexBuffer = local1_1_m3dfdcce4b8caa825 = new VertexBuffer(BufferUsage.DYNAMIC_WRITE);
      }

      return local1_1_m3dfdcce4b8caa825;
   }

   public int getOffset(VertexFormatElement arg0_m2d92d5e4d4e5fc19) {
      return this.offsetsByElement[arg0_m2d92d5e4d4e5fc19.id()];
   }

   public void bindAttributes(int arg0_m5f402dc6ca71de05) {
      int local2_1_m5f402dc6ca71de05 = 0;

      for (String local4_3_m5f402dc6ca71de05 : this.getElementAttributeNames()) {
         GlStateManager._glBindAttribLocation(arg0_m5f402dc6ca71de05, local2_1_m5f402dc6ca71de05, local4_3_m5f402dc6ca71de05);
         local2_1_m5f402dc6ca71de05++;
      }
   }

   @Override
   public boolean equals(Object arg0_mde2a457cc0ddb2ba) {
      return this == arg0_mde2a457cc0ddb2ba
         ? true
         : arg0_mde2a457cc0ddb2ba instanceof VertexFormat local2_2_mde2a457cc0ddb2ba
            && this.elementsMask == local2_2_mde2a457cc0ddb2ba.elementsMask
            && this.vertexSize == local2_2_mde2a457cc0ddb2ba.vertexSize
            && this.names.equals(local2_2_mde2a457cc0ddb2ba.names)
            && Arrays.equals(this.offsetsByElement, local2_2_mde2a457cc0ddb2ba.offsetsByElement);
   }

   public boolean contains(VertexFormatElement arg0_m29d2a662920e1a0d) {
      return (this.elementsMask & arg0_m29d2a662920e1a0d.mask()) != 0;
   }

   @Override
   public int hashCode() {
      return this.elementsMask * 31 + Arrays.hashCode(this.offsetsByElement);
   }

   public List<String> getElementAttributeNames() {
      return this.names;
   }

   @OnlyIn(Dist.CLIENT)
   public static class Builder {
      private final ImmutableMap.Builder<String, VertexFormatElement> elements = ImmutableMap.builder();
      private final IntList offsets = new IntArrayList();
      private int offset;

      public VertexFormat.Builder padding(int arg0_me71f64bc7a7fc3bd) {
         this.offset += arg0_me71f64bc7a7fc3bd;
         return this;
      }

      public VertexFormat.Builder add(String arg0_mdae7546ad5f575ed, VertexFormatElement arg1_mdae7546ad5f575ed) {
         this.elements.put(arg0_mdae7546ad5f575ed, arg1_mdae7546ad5f575ed);
         this.offsets.add(this.offset);
         this.offset = this.offset + arg1_mdae7546ad5f575ed.byteSize();
         return this;
      }

      public VertexFormat build() {
         ImmutableMap<String, VertexFormatElement> local1_1_m823aa0cfc32d6c7a = this.elements.buildOrThrow();
         ImmutableList<VertexFormatElement> local2_2_m823aa0cfc32d6c7a = local1_1_m823aa0cfc32d6c7a.values().asList();
         ImmutableList<String> local3_3_m823aa0cfc32d6c7a = local1_1_m823aa0cfc32d6c7a.keySet().asList();
         return new VertexFormat(local2_2_m823aa0cfc32d6c7a, local3_3_m823aa0cfc32d6c7a, this.offsets, this.offset);
      }

      Builder() {
      }
   }

   @OnlyIn(Dist.CLIENT)
   public enum IndexType {
      SHORT(5123, 2),
      INT(5125, 4);

      public final int asGLType;
      public final int bytes;

      IndexType(int arg2_mf1ac1f291a9b1362, int arg3_mf1ac1f291a9b1362) {
         this.asGLType = arg2_mf1ac1f291a9b1362;
         this.bytes = arg3_mf1ac1f291a9b1362;
      }

      public static VertexFormat.IndexType least(int arg0_mb2677770f6e32e01) {
         return (arg0_mb2677770f6e32e01 & -65536) != 0 ? INT : SHORT;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public enum Mode {
      LINES(4, 2, 2, false),
      LINE_STRIP(5, 2, 1, true),
      DEBUG_LINES(1, 2, 2, false),
      DEBUG_LINE_STRIP(3, 2, 1, true),
      TRIANGLES(4, 3, 3, false),
      TRIANGLE_STRIP(5, 3, 1, true),
      TRIANGLE_FAN(6, 3, 1, true),
      QUADS(4, 4, 4, false);

      public final int asGLMode;
      public final int primitiveLength;
      public final int primitiveStride;
      public final boolean connectedPrimitives;

      Mode(int arg2_m4cc9de31809870a0, int arg3_m4cc9de31809870a0, int arg4_m4cc9de31809870a0, boolean arg5_m4cc9de31809870a0) {
         this.asGLMode = arg2_m4cc9de31809870a0;
         this.primitiveLength = arg3_m4cc9de31809870a0;
         this.primitiveStride = arg4_m4cc9de31809870a0;
         this.connectedPrimitives = arg5_m4cc9de31809870a0;
      }

      public int indexCount(int arg0_m448617a50a2baaa1) {
         return switch (this) {
            case LINES, QUADS -> arg0_m448617a50a2baaa1 / 4 * 6;
            case LINE_STRIP, DEBUG_LINES, DEBUG_LINE_STRIP, TRIANGLES, TRIANGLE_STRIP, TRIANGLE_FAN -> arg0_m448617a50a2baaa1;
            default -> 0;
         };
      }
   }
}
