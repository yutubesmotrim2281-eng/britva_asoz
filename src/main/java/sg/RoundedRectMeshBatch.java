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

public final class RoundedRectMeshBatch implements MinecraftAccess {
   private static final VertexFormatElement BOX_PACK_ELEMENT = VertexFormatElement.register(
      10, 0, VertexFormatElement.Type.FLOAT, VertexFormatElement.Usage.GENERIC, 4
   );
   private static final VertexFormatElement RADIUS_PACK_ELEMENT = VertexFormatElement.register(11, 0, VertexFormatElement.Type.FLOAT, VertexFormatElement.Usage.GENERIC, 4);
   private static final VertexFormat VERTEX_FORMAT = VertexFormat.builder()
      .add(sg.RoundedRectMeshBatch.POSITION_ATTRIBUTE, VertexFormatElement.POSITION)
      .add(sg.RoundedRectMeshBatch.UV_ATTRIBUTE, VertexFormatElement.UV0)
      .add(sg.RoundedRectMeshBatch.COLOR_ATTRIBUTE, VertexFormatElement.COLOR)
      .add(sg.RoundedRectMeshBatch.BOX_PACK_ATTRIBUTE, BOX_PACK_ELEMENT)
      .add(sg.RoundedRectMeshBatch.RADIUS_PACK_ATTRIBUTE, RADIUS_PACK_ELEMENT)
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
   private static final String FRAGMENT_SOURCE_ALIAS = "#version 330 core\n\nin vec2 texCoord;\nin vec4 vColor;\nin vec4 boxPack;\nin vec4 rPack;\n\nout vec4 fragColor;\n\nfloat sdf(vec2 p, vec4 r) {\n    vec2 s = step(0.0, p);\n    float top = mix(r.z, r.x, s.x);\n    float bot = mix(r.w, r.y, s.x);\n    return mix(bot, top, s.y);\n}\n\nvoid main() {\n    vec2 size = boxPack.xy;\n    vec4 round = vec4(boxPack.zw, rPack.xy);\n    float aa = rPack.z;\n\n    vec2 halfSize = size * 0.5;\n    vec2 p = halfSize - texCoord * size;\n    float r = sdf(p, round);\n    vec2 q = abs(p) - halfSize + r;\n    float dist = min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r;\n    float edge = 1.0 - smoothstep(-aa, 0.0, dist);\n    fragColor = vec4(vColor.rgb, vColor.a * edge);\n}\n";
   private static final String VERTEX_SOURCE = "#version 330 core\n\nlayout (location = 0) in vec3 aPos;\nlayout (location = 1) in vec2 aTexCoord;\nlayout (location = 2) in vec4 aColor;\nlayout (location = 3) in vec4 aBoxPack;\nlayout (location = 4) in vec4 aRPack;\n\nout vec2 texCoord;\nout vec4 vColor;\nout vec4 boxPack;\nout vec4 rPack;\n\nvoid main() {\n    gl_Position = vec4(aPos, 1.0);\n    texCoord = aTexCoord;\n    vColor = aColor;\n    boxPack = aBoxPack;\n    rPack = aRPack;\n}\n";
   private static final String FRAGMENT_SOURCE = "#version 330 core\n\nin vec2 texCoord;\nin vec4 vColor;\nin vec4 boxPack;\nin vec4 rPack;\n\nout vec4 fragColor;\n\nfloat sdf(vec2 p, vec4 r) {\n    vec2 s = step(0.0, p);\n    float top = mix(r.z, r.x, s.x);\n    float bot = mix(r.w, r.y, s.x);\n    return mix(bot, top, s.y);\n}\n\nvoid main() {\n    vec2 size = boxPack.xy;\n    vec4 round = vec4(boxPack.zw, rPack.xy);\n    float aa = rPack.z;\n\n    vec2 halfSize = size * 0.5;\n    vec2 p = halfSize - texCoord * size;\n    float r = sdf(p, round);\n    vec2 q = abs(p) - halfSize + r;\n    float dist = min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r;\n    float edge = 1.0 - smoothstep(-aa, 0.0, dist);\n    fragColor = vec4(vColor.rgb, vColor.a * edge);\n}\n";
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
   private static final long ANTIALIASING_COMPONENT_OFFSET = 8L;
   private static final float ANTIALIASING_WIDTH = 1.1F;
   private static final long RADIUS_PACK_PADDING_OFFSET = 12L;
   private static final String POSITION_ATTRIBUTE = "Position";
   private static final String UV_ATTRIBUTE = "UV0";
   private static final String COLOR_ATTRIBUTE = "Color";
   private static final String BOX_PACK_ATTRIBUTE = "BoxPack";
   private static final String RADIUS_PACK_ATTRIBUTE = "RPack";

   private RoundedRectMeshBatch() {
   }

   public static sg.RoundedRectMeshBatch create() {
      return new sg.RoundedRectMeshBatch();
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
      int color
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
            guiWidth,
            guiHeight
         );
         this.quadCount++;
      }
   }

   private static float transformX(Matrix3x2f matrix, float x, float y) {
      return x * matrix.m00() + y * matrix.m10() + matrix.m20();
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
      MemoryUtil.memPutFloat(vertexAddress + RADIUS_PACK_OFFSET_BYTES + ANTIALIASING_COMPONENT_OFFSET, ANTIALIASING_WIDTH);
      MemoryUtil.memPutFloat(vertexAddress + RADIUS_PACK_OFFSET_BYTES + RADIUS_PACK_PADDING_OFFSET, 0.0F);
   }

   private static float transformY(Matrix3x2f matrix, float x, float y) {
      return x * matrix.m01() + y * matrix.m11() + matrix.m21();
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

   private static sg.GlShaderProgram getShader() {
      if (shader == null || !shader.isValid()) {
         shader = sg.GlShaderProgram.compile(VERTEX_SOURCE, FRAGMENT_SOURCE);
      }

      return shader;
   }

   public void add(
      float x,
      float y,
      float width,
      float height,
      float radius,
      int color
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
         color
      );
   }
}
