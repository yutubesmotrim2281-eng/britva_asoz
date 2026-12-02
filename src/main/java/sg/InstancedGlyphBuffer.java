package sg;

import com.mojang.blaze3d.platform.GlStateManager;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL31;
import org.lwjgl.opengl.GL33;
import org.lwjgl.system.MemoryUtil;

public final class InstancedGlyphBuffer implements AutoCloseable {
   private static final int VERTICES_PER_INSTANCE = 4;
   private static final int INSTANCE_STRIDE_BYTES = 72;
   private static final int RECT_OFFSET = 0;
   private static final int UV_OFFSET = 16;
   private static final int PARAMS_OFFSET = 32;
   private static final int COLOR_OFFSET = 48;
   private static final int WEIGHT_OFFSET = 52;
   private static final int CLIP_OFFSET = 56;
   private static final int RECT_ATTRIBUTE = 0;
   private static final int PARAMS_ATTRIBUTE = 4;
   private static final int COLOR_ATTRIBUTE = 7;
   private static final int UV_ATTRIBUTE = 11;
   private static final int WEIGHT_ATTRIBUTE = 12;
   private static final int CLIP_ATTRIBUTE = 13;
   private static final int INITIAL_CAPACITY = 4096;
   private final int vertexArrayId;
   private final int vertexBufferId;
   private ByteBuffer instanceData;
   private long dataAddress;
   private int capacity = 4096;
   private int instanceCount;
   private sg.MsdfFontAtlas atlas;
   private float blur;
   private float clipLeft;
   private float clipTop;
   private float clipRight;
   private float clipBottom;
   private static final int INIT_VERTEX_ARRAY_BINDING = 34229;
   private static final int INIT_BIND_ARRAY_BUFFER = 34962;
   private static final int INIT_DATA_ARRAY_BUFFER = 34962;
   private static final long INIT_INSTANCE_STRIDE = 72L;
   private static final int INIT_STREAM_DRAW = 35040;
   private static final long UV_ATTRIBUTE_OFFSET = 16L;
   private static final long PARAMS_ATTRIBUTE_OFFSET = 32L;
   private static final long COLOR_ATTRIBUTE_OFFSET = 48L;
   private static final long WEIGHT_ATTRIBUTE_OFFSET = 52L;
   private static final long CLIP_ATTRIBUTE_OFFSET = 56L;
   private static final int INIT_UNBIND_ARRAY_BUFFER = 34962;
   private static final long SIZE_INSTANCE_STRIDE = 72L;
   private static final long APPEND_INSTANCE_STRIDE = 72L;
   private static final long RECT_Y_OFFSET = 4L;
   private static final long RECT_WIDTH_OFFSET = 8L;
   private static final long RECT_HEIGHT_OFFSET = 12L;
   private static final long UV_U0_OFFSET = 16L;
   private static final long UV_V0_BASE_OFFSET = 16L;
   private static final long UV_V0_COMPONENT_OFFSET = 4L;
   private static final long UV_U1_BASE_OFFSET = 16L;
   private static final long UV_U1_COMPONENT_OFFSET = 8L;
   private static final long UV_V1_BASE_OFFSET = 16L;
   private static final long UV_V1_COMPONENT_OFFSET = 12L;
   private static final long ROTATION_OFFSET = 32L;
   private static final long PIVOT_X_BASE_OFFSET = 32L;
   private static final long PIVOT_X_COMPONENT_OFFSET = 4L;
   private static final long PIVOT_Y_BASE_OFFSET = 32L;
   private static final long PIVOT_Y_COMPONENT_OFFSET = 8L;
   private static final long BLUR_BASE_OFFSET = 32L;
   private static final long BLUR_COMPONENT_OFFSET = 12L;
   private static final long PACKED_COLOR_OFFSET = 48L;
   private static final long GLYPH_WEIGHT_OFFSET = 52L;
   private static final long CLIP_LEFT_OFFSET = 56L;
   private static final long CLIP_TOP_BASE_OFFSET = 56L;
   private static final long CLIP_TOP_COMPONENT_OFFSET = 4L;
   private static final long CLIP_RIGHT_BASE_OFFSET = 56L;
   private static final long CLIP_RIGHT_COMPONENT_OFFSET = 8L;
   private static final long CLIP_BOTTOM_BASE_OFFSET = 56L;
   private static final long CLIP_BOTTOM_COMPONENT_OFFSET = 12L;
   private static final long RESIZE_COPY_STRIDE = 72L;
   private static final int RESIZE_BIND_ARRAY_BUFFER = 34962;
   private static final int RESIZE_DATA_ARRAY_BUFFER = 34962;
   private static final long RESIZE_INSTANCE_STRIDE = 72L;
   private static final int RESIZE_STREAM_DRAW = 35040;
   private static final int RESIZE_UNBIND_ARRAY_BUFFER = 34962;
   private static final int UPLOAD_BIND_ARRAY_BUFFER = 34962;
   private static final int UPLOAD_DATA_ARRAY_BUFFER = 34962;
   private static final int UPLOAD_UNBIND_ARRAY_BUFFER = 34962;
   private static final String SCREEN_SIZE_UNIFORM = "uScreenSize";
   private static final String PIXEL_SCALE_UNIFORM = "uPixelScale";
   private static final String TEXTURE_UNIFORM = "uTexture";
   private static final String ATLAS_SIZE_UNIFORM = "uAtlasSize";
   private static final String PIXEL_RANGE_UNIFORM = "uPxRange";
   private static final String OUTLINE_WIDTH_UNIFORM = "uOutlineWidth";
   private static final String OUTLINE_COLOR_UNIFORM = "uOutlineColor";
   private static final float OUTLINE_RED_SCALE = 255.0F;
   private static final float OUTLINE_GREEN_SCALE = 255.0F;
   private static final float OUTLINE_BLUE_SCALE = 255.0F;
   private static final float OUTLINE_ALPHA_SCALE = 255.0F;
   private static final String EFFECT_STRENGTH_UNIFORM = "uEffectStrength";
   private static final String LAYER_ALPHA_UNIFORM = "uLayerAlpha";
   private static final int TEXTURE_UNIT_ZERO = 33984;
   private static final int DRAW_VERTEX_ARRAY_BINDING = 34229;
   private static final long CONSUME_SOURCE_STRIDE = 72L;
   private static final long CONSUME_REMAINING_STRIDE = 72L;

   public InstancedGlyphBuffer() {
      this.vertexArrayId = GL30.glGenVertexArrays();
      this.vertexBufferId = GL15.glGenBuffers();
      this.instanceData = MemoryUtil.memAlloc(this.capacity * 72).order(ByteOrder.nativeOrder());
      this.dataAddress = MemoryUtil.memAddress(this.instanceData);
      int previousVertexArrayId = GL11.glGetInteger(INIT_VERTEX_ARRAY_BINDING);
      GL30.glBindVertexArray(this.vertexArrayId);
      GlStateManager._glBindBuffer(INIT_BIND_ARRAY_BUFFER, this.vertexBufferId);
      GL15.glBufferData(INIT_DATA_ARRAY_BUFFER, this.capacity * INIT_INSTANCE_STRIDE, INIT_STREAM_DRAW);
      this.defineAttribute(0, 4, 5126, false, 0L);
      this.defineAttribute(11, 4, 5126, false, UV_ATTRIBUTE_OFFSET);
      this.defineAttribute(4, 4, 5126, false, PARAMS_ATTRIBUTE_OFFSET);
      this.defineAttribute(7, 4, 5121, true, COLOR_ATTRIBUTE_OFFSET);
      this.defineAttribute(12, 1, 5126, false, WEIGHT_ATTRIBUTE_OFFSET);
      this.defineAttribute(13, 4, 5126, false, CLIP_ATTRIBUTE_OFFSET);
      GL30.glBindVertexArray(previousVertexArrayId);
      GlStateManager._glBindBuffer(INIT_UNBIND_ARRAY_BUFFER, 0);
   }

   void consume(int requestedInstances) {
      int consumedInstances = Math.max(0, Math.min(requestedInstances, this.instanceCount));
      if (consumedInstances != 0) {
         if (consumedInstances == this.instanceCount) {
            this.clear();
         } else {
            MemoryUtil.memCopy(this.dataAddress + consumedInstances * CONSUME_SOURCE_STRIDE, this.dataAddress, (this.instanceCount - consumedInstances) * CONSUME_REMAINING_STRIDE);
            this.instanceCount -= consumedInstances;
         }
      }
   }

   public void setClip(float left, float top, float right, float bottom) {
      this.clipLeft = left;
      this.clipTop = top;
      this.clipRight = right;
      this.clipBottom = bottom;
   }

   public void render(
      sg.UiShaderProgram shader,
      float guiWidth,
      float guiHeight,
      float outlineWidth,
      int outlineColor,
      int maxInstances
   ) {
      int drawCount = Math.max(0, Math.min(maxInstances, this.instanceCount));
      if (drawCount != 0) {
         if (this.atlas != null && this.atlas.textureId() != 0) {
            this.instanceData.limit(drawCount * 72);
            this.instanceData.position(0);
            GlStateManager._glBindBuffer(UPLOAD_BIND_ARRAY_BUFFER, this.vertexBufferId);
            GL15.glBufferSubData(UPLOAD_DATA_ARRAY_BUFFER, 0L, this.instanceData);
            GlStateManager._glBindBuffer(UPLOAD_UNBIND_ARRAY_BUFFER, 0);
            this.instanceData.limit(this.instanceData.capacity());
            shader.bind();
            shader.setUniform(SCREEN_SIZE_UNIFORM, guiWidth, guiHeight);
            shader.setUniform(PIXEL_SCALE_UNIFORM, sg.UiRenderer.pixelScale());
            sg.UiShaderClip.upload(shader);
            shader.setUniformInt(TEXTURE_UNIFORM, 0);
            shader.setUniform(ATLAS_SIZE_UNIFORM, this.atlas.atlasWidth(), this.atlas.atlasHeight());
            shader.setUniform(PIXEL_RANGE_UNIFORM, this.atlas.distanceRange());
            shader.setUniform(OUTLINE_WIDTH_UNIFORM, outlineWidth);
            shader.setUniform(
               OUTLINE_COLOR_UNIFORM,
               (outlineColor >> 16 & 0xFF) / OUTLINE_RED_SCALE,
               (outlineColor >> 8 & 0xFF) / OUTLINE_GREEN_SCALE,
               (outlineColor & 0xFF) / OUTLINE_BLUE_SCALE,
               (outlineColor >>> 24 & 0xFF) / OUTLINE_ALPHA_SCALE
            );
            shader.setUniform(EFFECT_STRENGTH_UNIFORM, 1.0F);
            shader.setUniform(LAYER_ALPHA_UNIFORM, 1.0F);
            int previousActiveTexture = GlStateManager._getActiveTexture();
            GlStateManager._activeTexture(TEXTURE_UNIT_ZERO);
            GlStateManager._bindTexture(0);
            GlStateManager._bindTexture(this.atlas.textureId());
            int previousVertexArrayId = GL11.glGetInteger(DRAW_VERTEX_ARRAY_BINDING);
            GL30.glBindVertexArray(this.vertexArrayId);
            GL31.glDrawArraysInstanced(5, 0, 4, drawCount);
            GL30.glBindVertexArray(previousVertexArrayId);
            GlStateManager._activeTexture(previousActiveTexture);
            shader.unbind();
            this.consume(drawCount);
         } else {
            this.consume(drawCount);
         }
      }
   }

   public void appendGlyph(
      sg.MsdfFontAtlas fontAtlas,
      float x,
      float y,
      float width,
      float height,
      float u0,
      float v0,
      float u1,
      float v1,
      float rotationRadians,
      float pivotX,
      float pivotY,
      int color
   ) {
      this.appendGlyph(
         fontAtlas,
         x,
         y,
         width,
         height,
         u0,
         v0,
         u1,
         v1,
         rotationRadians,
         pivotX,
         pivotY,
         color,
         0.0F
      );
   }

   public sg.MsdfFontAtlas atlas() {
      return this.atlas;
   }

   public boolean acceptsAtlas(sg.MsdfFontAtlas fontAtlas) {
      return this.atlas == null || this.atlas == fontAtlas;
   }

   public int instanceCount() {
      return this.instanceCount;
   }

   public void appendGlyph(
      sg.MsdfFontAtlas fontAtlas,
      float x,
      float y,
      float width,
      float height,
      float u0,
      float v0,
      float u1,
      float v1,
      float rotationRadians,
      float pivotX,
      float pivotY,
      int color,
      float glyphWeight
   ) {
      this.atlas = fontAtlas;
      this.ensureCapacity(this.instanceCount + 1);
      long instanceAddress = this.dataAddress + this.instanceCount * APPEND_INSTANCE_STRIDE;
      MemoryUtil.memPutFloat(instanceAddress, x);
      MemoryUtil.memPutFloat(instanceAddress + RECT_Y_OFFSET, y + sg.UiRenderer.yOffset);
      MemoryUtil.memPutFloat(instanceAddress + RECT_WIDTH_OFFSET, width);
      MemoryUtil.memPutFloat(instanceAddress + RECT_HEIGHT_OFFSET, height);
      MemoryUtil.memPutFloat(instanceAddress + UV_U0_OFFSET, u0);
      MemoryUtil.memPutFloat(instanceAddress + UV_V0_BASE_OFFSET + UV_V0_COMPONENT_OFFSET, v0);
      MemoryUtil.memPutFloat(instanceAddress + UV_U1_BASE_OFFSET + UV_U1_COMPONENT_OFFSET, u1);
      MemoryUtil.memPutFloat(instanceAddress + UV_V1_BASE_OFFSET + UV_V1_COMPONENT_OFFSET, v1);
      MemoryUtil.memPutFloat(instanceAddress + ROTATION_OFFSET, rotationRadians);
      MemoryUtil.memPutFloat(instanceAddress + PIVOT_X_BASE_OFFSET + PIVOT_X_COMPONENT_OFFSET, pivotX);
      MemoryUtil.memPutFloat(instanceAddress + PIVOT_Y_BASE_OFFSET + PIVOT_Y_COMPONENT_OFFSET, pivotY + sg.UiRenderer.yOffset);
      MemoryUtil.memPutFloat(instanceAddress + BLUR_BASE_OFFSET + BLUR_COMPONENT_OFFSET, this.blur);
      MemoryUtil.memPutInt(instanceAddress + PACKED_COLOR_OFFSET, sg.InstancedQuadBuffer.argbToAbgr(color));
      MemoryUtil.memPutFloat(instanceAddress + GLYPH_WEIGHT_OFFSET, glyphWeight);
      MemoryUtil.memPutFloat(instanceAddress + CLIP_LEFT_OFFSET, this.clipLeft);
      MemoryUtil.memPutFloat(instanceAddress + CLIP_TOP_BASE_OFFSET + CLIP_TOP_COMPONENT_OFFSET, this.clipTop);
      MemoryUtil.memPutFloat(instanceAddress + CLIP_RIGHT_BASE_OFFSET + CLIP_RIGHT_COMPONENT_OFFSET, this.clipRight);
      MemoryUtil.memPutFloat(instanceAddress + CLIP_BOTTOM_BASE_OFFSET + CLIP_BOTTOM_COMPONENT_OFFSET, this.clipBottom);
      this.instanceCount++;
   }

   long dataAddress() {
      return this.dataAddress;
   }

   @Override
   public void close() {
      GL15.glDeleteBuffers(this.vertexBufferId);
      GL30.glDeleteVertexArrays(this.vertexArrayId);
      MemoryUtil.memFree(this.instanceData);
      this.dataAddress = 0L;
      this.instanceCount = 0;
   }

   public void setBlur(float blur) {
      this.blur = Math.max(0.0F, blur);
   }

   private void defineAttribute(
      int attributeIndex, int componentCount, int componentType, boolean normalized, long byteOffset
   ) {
      GL20.glEnableVertexAttribArray(attributeIndex);
      GL20.glVertexAttribPointer(attributeIndex, componentCount, componentType, normalized, 72, byteOffset);
      GL33.glVertexAttribDivisor(attributeIndex, 1);
   }

   long dataSizeBytes() {
      return this.instanceCount * SIZE_INSTANCE_STRIDE;
   }

   public void clear() {
      this.instanceCount = 0;
      this.atlas = null;
   }

   private void ensureCapacity(int requiredCapacity) {
      if (requiredCapacity > this.capacity) {
         int newCapacity = this.capacity;

         while (newCapacity < requiredCapacity) {
            newCapacity <<= 1;
         }

         ByteBuffer grownData = MemoryUtil.memAlloc(newCapacity * 72).order(ByteOrder.nativeOrder());
         MemoryUtil.memCopy(this.dataAddress, MemoryUtil.memAddress(grownData), this.instanceCount * RESIZE_COPY_STRIDE);
         MemoryUtil.memFree(this.instanceData);
         this.instanceData = grownData;
         this.dataAddress = MemoryUtil.memAddress(grownData);
         this.capacity = newCapacity;
         GlStateManager._glBindBuffer(RESIZE_BIND_ARRAY_BUFFER, this.vertexBufferId);
         GL15.glBufferData(RESIZE_DATA_ARRAY_BUFFER, this.capacity * RESIZE_INSTANCE_STRIDE, RESIZE_STREAM_DRAW);
         GlStateManager._glBindBuffer(RESIZE_UNBIND_ARRAY_BUFFER, 0);
      }
   }

   public void render(
      sg.UiShaderProgram shader,
      float guiWidth,
      float guiHeight,
      float outlineWidth,
      int outlineColor
   ) {
      this.render(shader, guiWidth, guiHeight, outlineWidth, outlineColor, this.instanceCount);
   }
}
