package com.mojang.blaze3d.vertex;

import com.mojang.blaze3d.platform.GlStateManager;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record VertexFormatElement(int id, int index, VertexFormatElement.Type type, VertexFormatElement.Usage usage, int count) {
   public static final int MAX_COUNT = 32;
   private static final VertexFormatElement[] BY_ID = new VertexFormatElement[32];
   private static final List<VertexFormatElement> ELEMENTS = new ArrayList<>(32);
   public static final VertexFormatElement POSITION = register(0, 0, VertexFormatElement.Type.FLOAT, VertexFormatElement.Usage.POSITION, 3);
   public static final VertexFormatElement COLOR = register(1, 0, VertexFormatElement.Type.UBYTE, VertexFormatElement.Usage.COLOR, 4);
   public static final VertexFormatElement UV0 = register(2, 0, VertexFormatElement.Type.FLOAT, VertexFormatElement.Usage.UV, 2);
   public static final VertexFormatElement UV = UV0;
   public static final VertexFormatElement UV1 = register(3, 1, VertexFormatElement.Type.SHORT, VertexFormatElement.Usage.UV, 2);
   public static final VertexFormatElement UV2 = register(4, 2, VertexFormatElement.Type.SHORT, VertexFormatElement.Usage.UV, 2);
   public static final VertexFormatElement NORMAL = register(5, 0, VertexFormatElement.Type.BYTE, VertexFormatElement.Usage.NORMAL, 3);

   @Nullable
   public static VertexFormatElement byId(int arg0_m56c9c0f49c9f794b) {
      return BY_ID[arg0_m56c9c0f49c9f794b];
   }

   public void setupBufferState(int arg0_m9397b11f677d59dd, long arg1_m9397b11f677d59dd, int arg2_m9397b11f677d59dd) {
      this.usage.setupState.setupBufferState(this.count, this.type.glType(), arg2_m9397b11f677d59dd, arg1_m9397b11f677d59dd, arg0_m9397b11f677d59dd);
   }

   public int mask() {
      return 1 << this.id;
   }

   public static Stream<VertexFormatElement> elementsFromMask(int arg0_m81ec71b557adbae1) {
      return ELEMENTS.stream()
         .filter(arg1_ma8c550ebd84c5563 -> arg1_ma8c550ebd84c5563 != null && (arg0_m81ec71b557adbae1 & arg1_ma8c550ebd84c5563.mask()) != 0);
   }

   @Override
   public String toString() {
      return this.count + "," + this.usage + "," + this.type + " (" + this.id + ")";
   }

   public static VertexFormatElement register(
      int arg0_me241ed1a41496d77,
      int arg1_me241ed1a41496d77,
      VertexFormatElement.Type arg2_me241ed1a41496d77,
      VertexFormatElement.Usage arg3_me241ed1a41496d77,
      int arg4_me241ed1a41496d77
   ) {
      VertexFormatElement local5_1_me241ed1a41496d77 = new VertexFormatElement(
         arg0_me241ed1a41496d77, arg1_me241ed1a41496d77, arg2_me241ed1a41496d77, arg3_me241ed1a41496d77, arg4_me241ed1a41496d77
      );
      if (BY_ID[arg0_me241ed1a41496d77] != null) {
         throw new IllegalArgumentException("Duplicate element registration for: " + arg0_me241ed1a41496d77);
      }

      BY_ID[arg0_me241ed1a41496d77] = local5_1_me241ed1a41496d77;
      ELEMENTS.add(local5_1_me241ed1a41496d77);
      return local5_1_me241ed1a41496d77;
   }

   public VertexFormatElement {
      if (id < 0 || id >= BY_ID.length) {
         throw new IllegalArgumentException("Element ID must be in range [0; " + BY_ID.length + ")");
      }

      if (!this.supportsUsage(index, usage)) {
         throw new IllegalStateException("Multiple vertex elements of the same type other than UVs are not supported");
      }
   }

   public int byteSize() {
      return this.type.size() * this.count;
   }

   private boolean supportsUsage(int arg0_md24f2c1babecab1c, VertexFormatElement.Usage arg1_md24f2c1babecab1c) {
      return arg0_md24f2c1babecab1c == 0 || arg1_md24f2c1babecab1c == VertexFormatElement.Usage.UV;
   }

   @OnlyIn(Dist.CLIENT)
   public enum Type {
      FLOAT(4, "Float", 5126),
      UBYTE(1, "Unsigned Byte", 5121),
      BYTE(1, "Byte", 5120),
      USHORT(2, "Unsigned Short", 5123),
      SHORT(2, "Short", 5122),
      UINT(4, "Unsigned Int", 5125),
      INT(4, "Int", 5124);

      private final int size;
      private final String name;
      private final int glType;

      Type(int arg2_m40dbfe3221171203, String arg3_m40dbfe3221171203, int arg4_m40dbfe3221171203) {
         this.size = arg2_m40dbfe3221171203;
         this.name = arg3_m40dbfe3221171203;
         this.glType = arg4_m40dbfe3221171203;
      }

      public int size() {
         return this.size;
      }

      public int glType() {
         return this.glType;
      }

      @Override
      public String toString() {
         return this.name;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public enum Usage {
      POSITION(
         "Position",
         (arg0_madfd47d190390969, arg1_madfd47d190390969, arg2_madfd47d190390969, arg3_madfd47d190390969, arg4_madfd47d190390969) -> GlStateManager._vertexAttribPointer(
            arg4_madfd47d190390969, arg0_madfd47d190390969, arg1_madfd47d190390969, false, arg2_madfd47d190390969, arg3_madfd47d190390969
         )
      ),
      NORMAL(
         "Normal",
         (arg0_mc783e485422237ac, arg1_mc783e485422237ac, arg2_mc783e485422237ac, arg3_mc783e485422237ac, arg4_mc783e485422237ac) -> GlStateManager._vertexAttribPointer(
            arg4_mc783e485422237ac, arg0_mc783e485422237ac, arg1_mc783e485422237ac, true, arg2_mc783e485422237ac, arg3_mc783e485422237ac
         )
      ),
      COLOR(
         "Vertex Color",
         (arg0_m880cefeef1a0bd8a, arg1_m880cefeef1a0bd8a, arg2_m880cefeef1a0bd8a, arg3_m880cefeef1a0bd8a, arg4_m880cefeef1a0bd8a) -> GlStateManager._vertexAttribPointer(
            arg4_m880cefeef1a0bd8a, arg0_m880cefeef1a0bd8a, arg1_m880cefeef1a0bd8a, true, arg2_m880cefeef1a0bd8a, arg3_m880cefeef1a0bd8a
         )
      ),
      UV(
         "UV",
         (arg0_mc65ccf993fb662e0, arg1_mc65ccf993fb662e0, arg2_mc65ccf993fb662e0, arg3_mc65ccf993fb662e0, arg4_mc65ccf993fb662e0) -> {
            if (arg1_mc65ccf993fb662e0 == 5126) {
               GlStateManager._vertexAttribPointer(
                  arg4_mc65ccf993fb662e0, arg0_mc65ccf993fb662e0, arg1_mc65ccf993fb662e0, false, arg2_mc65ccf993fb662e0, arg3_mc65ccf993fb662e0
               );
            } else {
               GlStateManager._vertexAttribIPointer(
                  arg4_mc65ccf993fb662e0, arg0_mc65ccf993fb662e0, arg1_mc65ccf993fb662e0, arg2_mc65ccf993fb662e0, arg3_mc65ccf993fb662e0
               );
            }
         }
      ),
      GENERIC(
         "Generic",
         (arg0_m6b0adc69fb6004d4, arg1_m6b0adc69fb6004d4, arg2_m6b0adc69fb6004d4, arg3_m6b0adc69fb6004d4, arg4_m6b0adc69fb6004d4) -> GlStateManager._vertexAttribPointer(
            arg4_m6b0adc69fb6004d4, arg0_m6b0adc69fb6004d4, arg1_m6b0adc69fb6004d4, false, arg2_m6b0adc69fb6004d4, arg3_m6b0adc69fb6004d4
         )
      );

      private final String name;
      final VertexFormatElement.Usage.SetupState setupState;

      Usage(String arg2_m71efe51bdc5b1691, VertexFormatElement.Usage.SetupState arg3_m71efe51bdc5b1691) {
         this.name = arg2_m71efe51bdc5b1691;
         this.setupState = arg3_m71efe51bdc5b1691;
      }

      @Override
      public String toString() {
         return this.name;
      }

      @FunctionalInterface
      @OnlyIn(Dist.CLIENT)
      interface SetupState {
         void setupBufferState(int var1, int var2, int var3, long var4, int var6);
      }
   }
}
