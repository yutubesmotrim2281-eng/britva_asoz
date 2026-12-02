package sg;

import britva.client.api.MinecraftAccess;
import britva.client.render.GuiTransform;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import org.joml.Matrix3x2f;
import org.lwjgl.system.MemoryUtil;

public final class RoundedOutlineMeshBatch implements MinecraftAccess {
   private static final VertexFormatElement BOX_PACK_ELEMENT = VertexFormatElement.register(12, 0, VertexFormatElement.Type.FLOAT, VertexFormatElement.Usage.GENERIC, 4);
   private static final VertexFormatElement RADIUS_PACK_ELEMENT = VertexFormatElement.register(13, 0, VertexFormatElement.Type.FLOAT, VertexFormatElement.Usage.GENERIC, 4);
   private static final VertexFormat VERTEX_FORMAT = VertexFormat.builder()
      .add(sg.RoundedOutlineMeshBatch.POSITION_ATTRIBUTE, VertexFormatElement.POSITION)
      .add(sg.RoundedOutlineMeshBatch.UV_ATTRIBUTE, VertexFormatElement.UV0)
      .add(sg.RoundedOutlineMeshBatch.COLOR_ATTRIBUTE, VertexFormatElement.COLOR)
      .add(sg.RoundedOutlineMeshBatch.BOX_PACK_ATTRIBUTE, BOX_PACK_ELEMENT)
      .add(sg.RoundedOutlineMeshBatch.RADIUS_PACK_ATTRIBUTE, RADIUS_PACK_ELEMENT)
      .build();
   private static final int VERTEX_STRIDE_BYTES = VERTEX_FORMAT.getVertexSize();
   private static final int POSITION_OFFSET_BYTES = VERTEX_FORMAT.getOffset(VertexFormatElement.POSITION);
   private static final int UV_OFFSET_BYTES = VERTEX_FORMAT.getOffset(VertexFormatElement.UV0);
   private static final int COLOR_OFFSET_BYTES = VERTEX_FORMAT.getOffset(VertexFormatElement.COLOR);
   private static final int BOX_PACK_OFFSET_BYTES = VERTEX_FORMAT.getOffset(BOX_PACK_ELEMENT);
   private static final int RADIUS_PACK_OFFSET_BYTES = VERTEX_FORMAT.getOffset(RADIUS_PACK_ELEMENT);
   private static final ByteBufferBuilder BUFFER = new ByteBufferBuilder(16384);
   private static sg.GlShaderProgram shader;
   private int quadCount;
   private static final String VERTEX_SOURCE_ALIAS = "#version 330 core\n\nlayout (location = 0) in vec3 aPos;\nlayout (location = 1) in vec2 aTexCoord;\nlayout (location = 2) in vec4 aColor;\nlayout (location = 3) in vec4 aBoxPack;\nlayout (location = 4) in vec4 aRPack;\n\nout vec2 texCoord;\nout vec4 vColor;\nout vec4 boxPack;\nout vec4 rPack;\n\nvoid main() {\n    gl_Position = vec4(aPos, 1.0);\n    texCoord = aTexCoord;\n    vColor = aColor;\n    boxPack = aBoxPack;\n    rPack = aRPack;\n}\n";
   private static final String FRAGMENT_SOURCE_ALIAS = "#version 330 core\n\nin vec2 texCoord;\nin vec4 vColor;\nin vec4 boxPack;\nin vec4 rPack;\n\nout vec4 fragColor;\n\nfloat sdf(vec2 p, vec4 r) {\n    vec2 s = step(0.0, p);\n    float top = mix(r.z, r.x, s.x);\n    float bot = mix(r.w, r.y, s.x);\n    return mix(bot, top, s.y);\n}\n\nvoid main() {\n    vec2 size = boxPack.xy;\n    vec4 round = vec4(boxPack.zw, rPack.xy);\n    float lineW = rPack.z;\n    float aa = rPack.w;\n    vec2 halfSize = size * 0.5;\n    vec2 p = halfSize - texCoord * size;\n\n    float rOuter = sdf(p, round);\n    vec2 qOuter = abs(p) - halfSize + rOuter;\n    float outerDist = min(max(qOuter.x, qOuter.y), 0.0) + length(max(qOuter, 0.0)) - rOuter;\n\n    vec4 innerRounds = max(round - vec4(lineW), 0.0);\n    vec2 innerHalfSize = max(halfSize - lineW, 0.0);\n    float rInner = sdf(p, innerRounds);\n    vec2 qInner = abs(p) - innerHalfSize + rInner;\n    float innerDist = min(max(qInner.x, qInner.y), 0.0) + length(max(qInner, 0.0)) - rInner;\n\n    float outerEdge = 1.0 - smoothstep(-aa, 0.0, outerDist);\n    float innerEdge = smoothstep(-aa, 0.0, innerDist);\n\n    float finalAlpha = outerEdge * innerEdge;\n    fragColor = vec4(vColor.rgb, vColor.a * finalAlpha);\n}\n";
   private static final String VERTEX_SOURCE = "#version 330 core\n\nlayout (location = 0) in vec3 aPos;\nlayout (location = 1) in vec2 aTexCoord;\nlayout (location = 2) in vec4 aColor;\nlayout (location = 3) in vec4 aBoxPack;\nlayout (location = 4) in vec4 aRPack;\n\nout vec2 texCoord;\nout vec4 vColor;\nout vec4 boxPack;\nout vec4 rPack;\n\nvoid main() {\n    gl_Position = vec4(aPos, 1.0);\n    texCoord = aTexCoord;\n    vColor = aColor;\n    boxPack = aBoxPack;\n    rPack = aRPack;\n}\n";
   private static final String FRAGMENT_SOURCE = "#version 330 core\n\nin vec2 texCoord;\nin vec4 vColor;\nin vec4 boxPack;\nin vec4 rPack;\n\nout vec4 fragColor;\n\nfloat sdf(vec2 p, vec4 r) {\n    vec2 s = step(0.0, p);\n    float top = mix(r.z, r.x, s.x);\n    float bot = mix(r.w, r.y, s.x);\n    return mix(bot, top, s.y);\n}\n\nvoid main() {\n    vec2 size = boxPack.xy;\n    vec4 round = vec4(boxPack.zw, rPack.xy);\n    float lineW = rPack.z;\n    float aa = rPack.w;\n    vec2 halfSize = size * 0.5;\n    vec2 p = halfSize - texCoord * size;\n\n    float rOuter = sdf(p, round);\n    vec2 qOuter = abs(p) - halfSize + rOuter;\n    float outerDist = min(max(qOuter.x, qOuter.y), 0.0) + length(max(qOuter, 0.0)) - rOuter;\n\n    vec4 innerRounds = max(round - vec4(lineW), 0.0);\n    vec2 innerHalfSize = max(halfSize - lineW, 0.0);\n    float rInner = sdf(p, innerRounds);\n    vec2 qInner = abs(p) - innerHalfSize + rInner;\n    float innerDist = min(max(qInner.x, qInner.y), 0.0) + length(max(qInner, 0.0)) - rInner;\n\n    float outerEdge = 1.0 - smoothstep(-aa, 0.0, outerDist);\n    float innerEdge = smoothstep(-aa, 0.0, innerDist);\n\n    float finalAlpha = outerEdge * innerEdge;\n    fragColor = vec4(vColor.rgb, vColor.a * finalAlpha);\n}\n";
   private static final long POSITION_Y_COMPONENT_OFFSET = 4L;
   private static final long POSITION_Z_COMPONENT_OFFSET = 8L;
   private static final float VERTEX_DEPTH = 0.1F;
   private static final long UV_V_COMPONENT_OFFSET = 4L;
   private static final long COLOR_BLUE_COMPONENT_OFFSET = 2L;
   private static final long COLOR_ALPHA_COMPONENT_OFFSET = 3L;
   private static final long BOX_HEIGHT_COMPONENT_OFFSET = 4L;
   private static final long FIRST_RADIUS_COMPONENT_OFFSET = 8L;
   private static final long SECOND_RADIUS_COMPONENT_OFFSET = 12L;
   private static final long FOURTH_RADIUS_COMPONENT_OFFSET = 4L;
   private static final long LINE_WIDTH_COMPONENT_OFFSET = 8L;
   private static final long ANTIALIASING_COMPONENT_OFFSET = 12L;
   private static final float ANTIALIASING_WIDTH = 1.1F;
   private static final String POSITION_ATTRIBUTE = "Position";
   private static final String UV_ATTRIBUTE = "UV0";
   private static final String COLOR_ATTRIBUTE = "Color";
   private static final String BOX_PACK_ATTRIBUTE = "BoxPack";
   private static final String RADIUS_PACK_ATTRIBUTE = "RPack";

   private static float transformX(Matrix3x2f matrix, float x, float y) {
      return x * matrix.m00() + y * matrix.m10() + matrix.m20();
   }

   private static float transformY(Matrix3x2f matrix, float x, float y) {
      return x * matrix.m01() + y * matrix.m11() + matrix.m21();
   }

   public void add(
      float x,
      float y,
      float width,
      float height,
      float radius,
      int color,
      float thickness
   ) {
      this.add(
         x,
         y,
         width,
         height,
         radius,
         radius,
         radius,
         radius,
         color,
         thickness
      );
   }

   public static sg.RoundedOutlineMeshBatch create() {
      return new sg.RoundedOutlineMeshBatch();
   }

   public void flush() {
      if (this.quadCount != 0) {
         sg.GlShaderProgram program = getShader();
         if (!program.isValid()) {
            BUFFER.discard();
         } else {
            sg.GlShaderProgram.beginAlphaDraw();
            program.bind();

            try {
               ByteBufferBuilder.Result bufferResult = BUFFER.build();
               if (bufferResult != null) {
                  int vertexCount = this.quadCount * 4;
                  MeshData.DrawState drawState = new MeshData.DrawState(
                     VERTEX_FORMAT,
                     vertexCount,
                     VertexFormat.Mode.QUADS.indexCount(vertexCount),
                     VertexFormat.Mode.QUADS,
                     VertexFormat.IndexType.least(vertexCount)
                  );
                  MeshData mesh = new MeshData(bufferResult, drawState);
                  com.mojang.blaze3d.vertex.BufferUploader.draw(mesh);
                  return;
               }
            } finally {
               GlStateManager._glUseProgram(0);
               sg.GlShaderProgram.endDraw();
            }
         }
      }
   }

   private void writeVertex(
      float x,
      float y,
      float u,
      float v,
      float width,
      float height,
      float topLeftRadius,
      float bottomLeftRadius,
      float topRightRadius,
      float bottomRightRadius,
      int color,
      float thickness,
      int screenWidth,
      int screenHeight
   ) {
      long vertexAddress = BUFFER.reserve(VERTEX_STRIDE_BYTES);
      MemoryUtil.memPutFloat(vertexAddress + POSITION_OFFSET_BYTES, 2.0F * x / screenWidth - 1.0F);
      MemoryUtil.memPutFloat(vertexAddress + POSITION_OFFSET_BYTES + POSITION_Y_COMPONENT_OFFSET, 1.0F - 2.0F * y / screenHeight);
      MemoryUtil.memPutFloat(vertexAddress + POSITION_OFFSET_BYTES + POSITION_Z_COMPONENT_OFFSET, VERTEX_DEPTH);
      MemoryUtil.memPutFloat(vertexAddress + UV_OFFSET_BYTES, u);
      MemoryUtil.memPutFloat(vertexAddress + UV_OFFSET_BYTES + UV_V_COMPONENT_OFFSET, v);
      int alpha = color >> 24 & 0xFF;
      int red = color >> 16 & 0xFF;
      int green = color >> 8 & 0xFF;
      int blue = color & 0xFF;
      MemoryUtil.memPutByte(vertexAddress + COLOR_OFFSET_BYTES, (byte)red);
      MemoryUtil.memPutByte(vertexAddress + COLOR_OFFSET_BYTES + 1L, (byte)green);
      MemoryUtil.memPutByte(vertexAddress + COLOR_OFFSET_BYTES + COLOR_BLUE_COMPONENT_OFFSET, (byte)blue);
      MemoryUtil.memPutByte(vertexAddress + COLOR_OFFSET_BYTES + COLOR_ALPHA_COMPONENT_OFFSET, (byte)alpha);
      MemoryUtil.memPutFloat(vertexAddress + BOX_PACK_OFFSET_BYTES, width);
      MemoryUtil.memPutFloat(vertexAddress + BOX_PACK_OFFSET_BYTES + BOX_HEIGHT_COMPONENT_OFFSET, height);
      MemoryUtil.memPutFloat(vertexAddress + BOX_PACK_OFFSET_BYTES + FIRST_RADIUS_COMPONENT_OFFSET, topLeftRadius);
      MemoryUtil.memPutFloat(vertexAddress + BOX_PACK_OFFSET_BYTES + SECOND_RADIUS_COMPONENT_OFFSET, bottomLeftRadius);
      MemoryUtil.memPutFloat(vertexAddress + RADIUS_PACK_OFFSET_BYTES, topRightRadius);
      MemoryUtil.memPutFloat(vertexAddress + RADIUS_PACK_OFFSET_BYTES + FOURTH_RADIUS_COMPONENT_OFFSET, bottomRightRadius);
      MemoryUtil.memPutFloat(vertexAddress + RADIUS_PACK_OFFSET_BYTES + LINE_WIDTH_COMPONENT_OFFSET, thickness);
      MemoryUtil.memPutFloat(vertexAddress + RADIUS_PACK_OFFSET_BYTES + ANTIALIASING_COMPONENT_OFFSET, ANTIALIASING_WIDTH);
   }

   private RoundedOutlineMeshBatch() {
   }

   public void add(
      float x,
      float y,
      float width,
      float height,
      float topLeftRadius,
      float bottomLeftRadius,
      float topRightRadius,
      float bottomRightRadius,
      int color,
      float thickness
   ) {
      if (!(width <= 0.0F) && !(height <= 0.0F)) {
         float topLeftX = x;
         float topLeftY = y;
         float topRightX = x + width;
         float topRightY = y;
         float bottomRightX = x + width;
         float bottomRightY = y + height;
         float bottomLeftX = x;
         float bottomLeftY = y + height;
         if (GuiTransform.isActive()) {
            Matrix3x2f transform = GuiTransform.getMatrix();
            float transformedTopLeftX = transformX(transform, topLeftX, topLeftY);
            float transformedTopLeftY = transformY(transform, topLeftX, topLeftY);
            float transformedTopRightX = transformX(transform, topRightX, topRightY);
            float transformedTopRightY = transformY(transform, topRightX, topRightY);
            float transformedBottomRightX = transformX(transform, bottomRightX, bottomRightY);
            float transformedBottomRightY = transformY(transform, bottomRightX, bottomRightY);
            float transformedBottomLeftX = transformX(transform, bottomLeftX, bottomLeftY);
            float transformedBottomLeftY = transformY(transform, bottomLeftX, bottomLeftY);
            topLeftX = transformedTopLeftX;
            topLeftY = transformedTopLeftY;
            topRightX = transformedTopRightX;
            topRightY = transformedTopRightY;
            bottomRightX = transformedBottomRightX;
            bottomRightY = transformedBottomRightY;
            bottomLeftX = transformedBottomLeftX;
            bottomLeftY = transformedBottomLeftY;
         }

         int guiWidth = mc.getWindow().getGuiScaledWidth();
         int guiHeight = mc.getWindow().getGuiScaledHeight();
         this.writeVertex(
            topLeftX,
            topLeftY,
            0.0F,
            0.0F,
            width,
            height,
            topLeftRadius,
            bottomLeftRadius,
            topRightRadius,
            bottomRightRadius,
            color,
            thickness,
            guiWidth,
            guiHeight
         );
         this.writeVertex(
            bottomLeftX,
            bottomLeftY,
            0.0F,
            1.0F,
            width,
            height,
            topLeftRadius,
            bottomLeftRadius,
            topRightRadius,
            bottomRightRadius,
            color,
            thickness,
            guiWidth,
            guiHeight
         );
         this.writeVertex(
            bottomRightX,
            bottomRightY,
            1.0F,
            1.0F,
            width,
            height,
            topLeftRadius,
            bottomLeftRadius,
            topRightRadius,
            bottomRightRadius,
            color,
            thickness,
            guiWidth,
            guiHeight
         );
         this.writeVertex(
            topRightX,
            topRightY,
            1.0F,
            0.0F,
            width,
            height,
            topLeftRadius,
            bottomLeftRadius,
            topRightRadius,
            bottomRightRadius,
            color,
            thickness,
            guiWidth,
            guiHeight
         );
         this.quadCount++;
      }
   }

   private static sg.GlShaderProgram getShader() {
      if (shader == null || !shader.isValid()) {
         shader = sg.GlShaderProgram.compile(VERTEX_SOURCE, FRAGMENT_SOURCE);
      }

      return shader;
   }
}
