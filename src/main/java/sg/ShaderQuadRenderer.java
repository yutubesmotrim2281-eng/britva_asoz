package sg;

import britva.client.api.MinecraftAccess;
import britva.client.render.GuiTransform;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.function.Consumer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import org.joml.Matrix3x2f;
import org.joml.Matrix4f;

public class ShaderQuadRenderer<T extends sg.ShaderQuadMaterial> implements MinecraftAccess, AutoCloseable {
   private static final int[] CORNER_COLORS = new int[4];
   private static final Matrix4f VERTEX_MATRIX = new Matrix4f();
   private static final sg.ShaderQuadRenderer.State BINDINGS = new sg.ShaderQuadRenderer.State();
   private final T material;
   private sg.GlShaderProgram shader;
   private static final String FULLSCREEN_TEXTURE_SAMPLER = "Sampler0";
   private static final String RECT_TEXTURE_SAMPLER = "Sampler0";
   private static final String BATCH_TEXTURE_SAMPLER = "Sampler0";
   private static final float FULLSCREEN_TOP_LEFT_X = -1.0F;
   private static final float FULLSCREEN_BOTTOM_LEFT_X = -1.0F;
   private static final float FULLSCREEN_BOTTOM_LEFT_Y = -1.0F;
   private static final float FULLSCREEN_BOTTOM_RIGHT_Y = -1.0F;
   private static final float VERTEX_DEPTH = 0.1F;

   public void drawFullscreen(
      T material,
      int vertexColor,
      int textureId,
      float width,
      float height,
      float minU,
      float minV,
      float maxU,
      float maxV
   ) {
      if (this.shader != null && this.shader.isValid()) {
         sg.GlShaderProgram.beginAlphaDraw();
         BINDINGS.bindProgram(this.shader);

         try {
            if (textureId != 0) {
               BINDINGS.bindTexture(textureId);
               this.shader.setInt(FULLSCREEN_TEXTURE_SAMPLER, 0);
            }

            material.uploadUniforms(this.shader, vertexColor, width, height);
            material.fillCornerColors(vertexColor, CORNER_COLORS);
            drawFullscreenQuad(minU, minV, maxU, maxV);
         } finally {
            BINDINGS.reset();
            sg.GlShaderProgram.endDraw();
         }
      }
   }

   public void draw(
      T material,
      float x,
      float y,
      float width,
      float height,
      int vertexColor,
      DynamicTexture texture
   ) {
      this.draw(
         material,
         x,
         y,
         width,
         height,
         vertexColor,
         texture == null ? 0 : texture.getId()
      );
   }

   public void drawBatch(
      T material,
      int vertexColor,
      int textureId,
      float width,
      float height,
      Consumer<sg.ShaderQuadRenderer.Quads> drawQuads
   ) {
      if (this.shader != null && this.shader.isValid()) {
         sg.GlShaderProgram.beginAlphaDraw();
         BINDINGS.bindProgram(this.shader);

         try {
            if (textureId != 0) {
               BINDINGS.bindTexture(textureId);
               this.shader.setInt(BATCH_TEXTURE_SAMPLER, 0);
            }

            material.uploadUniforms(this.shader, vertexColor, width, height);
            BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR);
            sg.ShaderQuadRenderer.Batch batch = new sg.ShaderQuadRenderer.Batch(buffer);
            drawQuads.accept(batch);
            if (batch.quadCount > 0) {
               com.mojang.blaze3d.vertex.BufferUploader.draw(buffer.buildOrThrow());
            } else {
               buffer.build();
            }
         } finally {
            BINDINGS.reset();
            sg.GlShaderProgram.endDraw();
         }
      }
   }

   public void drawBatch(T material, int vertexColor, int textureId, Consumer<sg.ShaderQuadRenderer.Quads> drawQuads) {
      this.drawBatch(material, vertexColor, textureId, 0.0F, 0.0F, drawQuads);
   }

   @Override
   public void close() {
      if (this.shader != null) {
         this.shader.close();
      }
   }

   public void ensureShader() {
      if (this.shader == null || !this.shader.isValid()) {
         this.shader = sg.GlShaderProgram.compile(this.material.vertexSource(), this.material.fragmentSource());
      }
   }

   public void draw(
      T material,
      float x,
      float y,
      float width,
      float height,
      int vertexColor,
      int textureId
   ) {
      this.draw(
         material,
         x,
         y,
         width,
         height,
         vertexColor,
         textureId,
         true
      );
   }

   public void drawPremultiplied(
      T material,
      float x,
      float y,
      float width,
      float height,
      int vertexColor,
      int textureId,
      float minU,
      float minV,
      float maxU,
      float maxV
   ) {
      this.drawConfigured(
         material,
         x,
         y,
         width,
         height,
         vertexColor,
         textureId,
         true,
         true,
         minU,
         minV,
         maxU,
         maxV
      );
   }

   private static void emitGuiRect(
      BufferBuilder buffer,
      float x,
      float y,
      float width,
      float height,
      float minU,
      float minV,
      float maxU,
      float maxV,
      int[] cornerColors
   ) {
      int guiWidth = mc.getWindow().getGuiScaledWidth();
      int guiHeight = mc.getWindow().getGuiScaledHeight();
      emitGuiRect(
         buffer,
         x,
         y,
         width,
         height,
         minU,
         minV,
         maxU,
         maxV,
         cornerColors,
         true,
         guiWidth,
         guiHeight
      );
   }

   public static <T extends sg.ShaderQuadMaterial> sg.ShaderQuadRenderer<T> create(T material) {
      return new sg.ShaderQuadRenderer<>(material);
   }

   private static void emitGuiRect(
      BufferBuilder buffer,
      float x,
      float y,
      float width,
      float height,
      float minU,
      float minV,
      float maxU,
      float maxV,
      int[] cornerColors,
      boolean applyGuiTransform
   ) {
      int guiWidth = mc.getWindow().getGuiScaledWidth();
      int guiHeight = mc.getWindow().getGuiScaledHeight();
      emitGuiRect(
         buffer,
         x,
         y,
         width,
         height,
         minU,
         minV,
         maxU,
         maxV,
         cornerColors,
         applyGuiTransform,
         guiWidth,
         guiHeight
      );
   }

   private static void emitGuiQuad(
      BufferBuilder buffer,
      float topLeftX,
      float topLeftY,
      float topRightX,
      float topRightY,
      float bottomRightX,
      float bottomRightY,
      float bottomLeftX,
      float bottomLeftY,
      float minU,
      float minV,
      float maxU,
      float maxV,
      int[] cornerColors,
      int guiWidth,
      int guiHeight
   ) {
      emitVertex(
         buffer,
         2.0F * topLeftX / guiWidth - 1.0F,
         1.0F - 2.0F * topLeftY / guiHeight,
         minU,
         minV,
         cornerColors[0]
      );
      emitVertex(
         buffer,
         2.0F * bottomLeftX / guiWidth - 1.0F,
         1.0F - 2.0F * bottomLeftY / guiHeight,
         minU,
         maxV,
         cornerColors[1]
      );
      emitVertex(
         buffer,
         2.0F * bottomRightX / guiWidth - 1.0F,
         1.0F - 2.0F * bottomRightY / guiHeight,
         maxU,
         maxV,
         cornerColors[2]
      );
      emitVertex(
         buffer,
         2.0F * topRightX / guiWidth - 1.0F,
         1.0F - 2.0F * topRightY / guiHeight,
         maxU,
         minV,
         cornerColors[3]
      );
   }

   private static void emitGuiRect(
      BufferBuilder buffer,
      float x,
      float y,
      float width,
      float height,
      float minU,
      float minV,
      float maxU,
      float maxV,
      int[] cornerColors,
      boolean applyGuiTransform,
      int guiWidth,
      int guiHeight
   ) {
      if (applyGuiTransform && GuiTransform.isActive()) {
         Matrix3x2f guiMatrix = GuiTransform.getMatrix();
         emitGuiQuad(
            buffer,
            x * guiMatrix.m00()
               + y * guiMatrix.m10()
               + guiMatrix.m20(),
            x * guiMatrix.m01()
               + y * guiMatrix.m11()
               + guiMatrix.m21(),
            (x + width) * guiMatrix.m00()
               + y * guiMatrix.m10()
               + guiMatrix.m20(),
            (x + width) * guiMatrix.m01()
               + y * guiMatrix.m11()
               + guiMatrix.m21(),
            (x + width) * guiMatrix.m00()
               + (y + height) * guiMatrix.m10()
               + guiMatrix.m20(),
            (x + width) * guiMatrix.m01()
               + (y + height) * guiMatrix.m11()
               + guiMatrix.m21(),
            x * guiMatrix.m00()
               + (y + height) * guiMatrix.m10()
               + guiMatrix.m20(),
            x * guiMatrix.m01()
               + (y + height) * guiMatrix.m11()
               + guiMatrix.m21(),
            minU,
            minV,
            maxU,
            maxV,
            cornerColors,
            guiWidth,
            guiHeight
         );
      } else {
         emitGuiQuad(
            buffer,
            x,
            y,
            x + width,
            y,
            x + width,
            y + height,
            x,
            y + height,
            minU,
            minV,
            maxU,
            maxV,
            cornerColors,
            guiWidth,
            guiHeight
         );
      }
   }

   private static void drawFullscreenQuad(float minU, float minV, float maxU, float maxV) {
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR);
      emitVertex(buffer, FULLSCREEN_TOP_LEFT_X, 1.0F, minU, minV, CORNER_COLORS[0]);
      emitVertex(buffer, FULLSCREEN_BOTTOM_LEFT_X, FULLSCREEN_BOTTOM_LEFT_Y, minU, maxV, CORNER_COLORS[1]);
      emitVertex(buffer, 1.0F, FULLSCREEN_BOTTOM_RIGHT_Y, maxU, maxV, CORNER_COLORS[2]);
      emitVertex(buffer, 1.0F, 1.0F, maxU, minV, CORNER_COLORS[3]);
      com.mojang.blaze3d.vertex.BufferUploader.draw(buffer.buildOrThrow());
   }

   private void draw(
      T material,
      float x,
      float y,
      float width,
      float height,
      int vertexColor,
      int textureId,
      boolean applyGuiTransform
   ) {
      this.drawConfigured(
         material,
         x,
         y,
         width,
         height,
         vertexColor,
         textureId,
         applyGuiTransform,
         false,
         0.0F,
         0.0F,
         1.0F,
         1.0F
      );
   }

   private void drawConfigured(
      T material,
      float x,
      float y,
      float width,
      float height,
      int vertexColor,
      int textureId,
      boolean applyGuiTransform,
      boolean premultiplied,
      float minU,
      float minV,
      float maxU,
      float maxV
   ) {
      if (this.shader != null && this.shader.isValid()) {
         float drawX = x;
         float drawY = y;
         float drawWidth = width;
         float drawHeight = height;
         if (premultiplied) {
            sg.GlShaderProgram.beginPremultipliedDraw();
         } else {
            sg.GlShaderProgram.beginAlphaDraw();
         }

         BINDINGS.bindProgram(this.shader);

         try {
            if (textureId != 0) {
               BINDINGS.bindTexture(textureId);
               this.shader.setInt(RECT_TEXTURE_SAMPLER, 0);
            }

            material.uploadUniforms(this.shader, vertexColor, drawWidth, drawHeight);
            material.fillCornerColors(vertexColor, CORNER_COLORS);
            drawQuad(
               drawX,
               drawY,
               drawWidth,
               drawHeight,
               minU,
               minV,
               maxU,
               maxV,
               applyGuiTransform
            );
         } finally {
            BINDINGS.reset();
            sg.GlShaderProgram.endDraw();
         }
      }
   }

   public void draw(
      T material,
      float x,
      float y,
      float width,
      float height,
      int vertexColor
   ) {
      this.draw(material, x, y, width, height, vertexColor, 0);
   }

   private static void drawQuad(
      float x,
      float y,
      float width,
      float height,
      float minU,
      float minV,
      float maxU,
      float maxV,
      boolean applyGuiTransform
   ) {
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR);
      emitGuiRect(
         buffer,
         x,
         y,
         width,
         height,
         minU,
         minV,
         maxU,
         maxV,
         CORNER_COLORS,
         applyGuiTransform
      );
      com.mojang.blaze3d.vertex.BufferUploader.draw(buffer.buildOrThrow());
   }

   private ShaderQuadRenderer(T material) {
      this.material = material;
      this.shader = sg.GlShaderProgram.compile(material.vertexSource(), material.fragmentSource());
   }

   private static void emitVertex(
      BufferBuilder buffer,
      float ndcX,
      float ndcY,
      float u,
      float v,
      int color
   ) {
      int alpha = color >> 24 & 0xFF;
      int red = color >> 16 & 0xFF;
      int green = color >> 8 & 0xFF;
      int blue = color & 0xFF;
      buffer.addVertex(VERTEX_MATRIX, ndcX, ndcY, VERTEX_DEPTH)
         .setUv(u, v)
         .setColor(red, green, blue, alpha);
   }

   public void draw(
      T material,
      float x,
      float y,
      float width,
      float height,
      int vertexColor,
      int textureId,
      float minU,
      float minV,
      float maxU,
      float maxV
   ) {
      this.drawConfigured(
         material,
         x,
         y,
         width,
         height,
         vertexColor,
         textureId,
         true,
         false,
         minU,
         minV,
         maxU,
         maxV
      );
   }

   private static final class Batch implements sg.ShaderQuadRenderer.Quads {
      private final BufferBuilder buffer;
      private final int guiWidth;
      private final int guiHeight;
      private int quadCount;

      private float snapToPixel(float coordinate, float pixelScale) {
         return Math.round(coordinate * pixelScale) / pixelScale;
      }

      private Batch(BufferBuilder buffer) {
         this.buffer = buffer;
         this.guiWidth = MinecraftAccess.mc.getWindow().getGuiScaledWidth();
         this.guiHeight = MinecraftAccess.mc.getWindow().getGuiScaledHeight();
      }

      @Override
      public void emitPixelRect(
         int pixelX,
         int pixelY,
         int pixelWidth,
         int pixelHeight,
         float minU,
         float minV,
         float maxU,
         float maxV,
         int color
      ) {
         sg.ShaderQuadRenderer.CORNER_COLORS[0] = color;
         sg.ShaderQuadRenderer.CORNER_COLORS[1] = color;
         sg.ShaderQuadRenderer.CORNER_COLORS[2] = color;
         sg.ShaderQuadRenderer.CORNER_COLORS[3] = color;
         float pixelScaleX = (float)MinecraftAccess.mc.getWindow().getWidth() / this.guiWidth;
         float pixelScaleY = (float)MinecraftAccess.mc.getWindow().getHeight() / this.guiHeight;
         float guiX = pixelX / pixelScaleX;
         float guiY = pixelY / pixelScaleY;
         float guiRectWidth = pixelWidth / pixelScaleX;
         float guiRectHeight = pixelHeight / pixelScaleY;
         if (GuiTransform.isActive()) {
            this.emitRect(
               guiX,
               guiY,
               guiRectWidth,
               guiRectHeight,
               minU,
               minV,
               maxU,
               maxV,
               color
            );
         } else {
            sg.ShaderQuadRenderer.emitGuiQuad(
               this.buffer,
               guiX,
               guiY,
               guiX + guiRectWidth,
               guiY,
               guiX + guiRectWidth,
               guiY + guiRectHeight,
               guiX,
               guiY + guiRectHeight,
               minU,
               minV,
               maxU,
               maxV,
               sg.ShaderQuadRenderer.CORNER_COLORS,
               this.guiWidth,
               this.guiHeight
            );
            this.quadCount++;
         }
      }

      private void emitSnappedQuad(
         float topLeftX,
         float topLeftY,
         float topRightX,
         float topRightY,
         float bottomRightX,
         float bottomRightY,
         float bottomLeftX,
         float bottomLeftY,
         float minU,
         float minV,
         float maxU,
         float maxV
      ) {
         sg.ShaderQuadRenderer.emitGuiQuad(
            this.buffer,
            this.snapX(topLeftX),
            this.snapY(topLeftY),
            this.snapX(topRightX),
            this.snapY(topRightY),
            this.snapX(bottomRightX),
            this.snapY(bottomRightY),
            this.snapX(bottomLeftX),
            this.snapY(bottomLeftY),
            minU,
            minV,
            maxU,
            maxV,
            sg.ShaderQuadRenderer.CORNER_COLORS,
            this.guiWidth,
            this.guiHeight
         );
      }

      private float transformY(Matrix3x2f matrix, float x, float y) {
         return x * matrix.m01() + y * matrix.m11() + matrix.m21();
      }

      private float transformX(Matrix3x2f matrix, float x, float y) {
         return x * matrix.m00() + y * matrix.m10() + matrix.m20();
      }

      private float snapX(float x) {
         float pixelScaleX = (float)MinecraftAccess.mc.getWindow().getWidth() / MinecraftAccess.mc.getWindow().getGuiScaledWidth();
         return this.snapToPixel(x, pixelScaleX);
      }

      @Override
      public void emitRect(
         float x,
         float y,
         float width,
         float height,
         float minU,
         float minV,
         float maxU,
         float maxV,
         int color
      ) {
         sg.ShaderQuadRenderer.CORNER_COLORS[0] = color;
         sg.ShaderQuadRenderer.CORNER_COLORS[1] = color;
         sg.ShaderQuadRenderer.CORNER_COLORS[2] = color;
         sg.ShaderQuadRenderer.CORNER_COLORS[3] = color;
         if (GuiTransform.isActive()) {
            Matrix3x2f guiMatrix = GuiTransform.getMatrix();
            float right = x + width;
            float bottom = y + height;
            sg.ShaderQuadRenderer.emitGuiQuad(
               this.buffer,
               this.transformX(guiMatrix, x, y),
               this.transformY(guiMatrix, x, y),
               this.transformX(guiMatrix, right, y),
               this.transformY(guiMatrix, right, y),
               this.transformX(guiMatrix, right, bottom),
               this.transformY(guiMatrix, right, bottom),
               this.transformX(guiMatrix, x, bottom),
               this.transformY(guiMatrix, x, bottom),
               minU,
               minV,
               maxU,
               maxV,
               sg.ShaderQuadRenderer.CORNER_COLORS,
               this.guiWidth,
               this.guiHeight
            );
         } else {
            this.emitSnappedRect(
               x,
               y,
               width,
               height,
               minU,
               minV,
               maxU,
               maxV
            );
         }

         this.quadCount++;
      }

      private void emitSnappedRect(
         float x,
         float y,
         float width,
         float height,
         float minU,
         float minV,
         float maxU,
         float maxV
      ) {
         float pixelScaleX = (float)MinecraftAccess.mc.getWindow().getWidth() / MinecraftAccess.mc.getWindow().getGuiScaledWidth();
         float pixelScaleY = (float)MinecraftAccess.mc.getWindow().getHeight() / MinecraftAccess.mc.getWindow().getGuiScaledHeight();
         float snappedX = this.snapToPixel(x, pixelScaleX);
         float snappedY = this.snapToPixel(y, pixelScaleY);
         float snappedWidth = Math.max(1.0F / pixelScaleX, this.snapToPixel(width, pixelScaleX));
         float snappedHeight = Math.max(1.0F / pixelScaleY, this.snapToPixel(height, pixelScaleY));
         float right = snappedX + snappedWidth;
         float bottom = snappedY + snappedHeight;
         sg.ShaderQuadRenderer.emitGuiQuad(
            this.buffer,
            snappedX,
            snappedY,
            right,
            snappedY,
            right,
            bottom,
            snappedX,
            bottom,
            minU,
            minV,
            maxU,
            maxV,
            sg.ShaderQuadRenderer.CORNER_COLORS,
            this.guiWidth,
            this.guiHeight
         );
      }

      private float snapY(float y) {
         float pixelScaleY = (float)MinecraftAccess.mc.getWindow().getHeight() / MinecraftAccess.mc.getWindow().getGuiScaledHeight();
         return this.snapToPixel(y, pixelScaleY);
      }

      @Override
      public void emitUnsnappedRect(
         float x,
         float y,
         float width,
         float height,
         float minU,
         float minV,
         float maxU,
         float maxV,
         int color
      ) {
         sg.ShaderQuadRenderer.CORNER_COLORS[0] = color;
         sg.ShaderQuadRenderer.CORNER_COLORS[1] = color;
         sg.ShaderQuadRenderer.CORNER_COLORS[2] = color;
         sg.ShaderQuadRenderer.CORNER_COLORS[3] = color;
         sg.ShaderQuadRenderer.emitGuiRect(
            this.buffer,
            x,
            y,
            width,
            height,
            minU,
            minV,
            maxU,
            maxV,
            sg.ShaderQuadRenderer.CORNER_COLORS,
            GuiTransform.isActive(),
            this.guiWidth,
            this.guiHeight
         );
         this.quadCount++;
      }
   }

   public interface Quads {
      void emitRect(float x, float y, float width, float height, float minU, float minV, float maxU, float maxV, int color);

      void emitPixelRect(int pixelX, int pixelY, int pixelWidth, int pixelHeight, float minU, float minV, float maxU, float maxV, int color);

      void emitUnsnappedRect(float x, float y, float width, float height, float minU, float minV, float maxU, float maxV, int color);
   }

   private static final class State {
      private int textureId;
      private int programId;
      private static final int DEFAULT_TEXTURE_UNIT = 33984;

      private void bindProgram(sg.GlShaderProgram shader) {
         int requestedProgramId = shader.getProgramId();
         if (this.programId != requestedProgramId) {
            shader.bind();
            this.programId = requestedProgramId;
         }
      }

      private void reset() {
         if (this.programId != 0) {
            GlStateManager._glUseProgram(0);
         }

         this.programId = 0;
         this.textureId = 0;
      }

      private void bindTexture(int textureId) {
         if (this.textureId != textureId) {
            RenderSystem.activeTexture(DEFAULT_TEXTURE_UNIT);
            RenderSystem.bindTexture(textureId);
            this.textureId = textureId;
         }
      }
   }
}
