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

public final class InstancedQuadBuffer implements AutoCloseable {
   private static final int йШ = 4;
   private static final int йд = 64;
   private static final int вч = 0;
   private static final int вЬ = 16;
   private static final int вБ = 32;
   private static final int в2 = 48;
   private static final int в西 = 0;
   private static final int вЙ = 3;
   private static final int вн = 4;
   private static final int вк = 7;
   private static final int вр = 8;
   private static final int вй = 9;
   private static final int вв = 10;
   private static final int вФ = 4096;
   private final int vao;
   private final int vbo;
   private ByteBuffer data;
   private long address;
   private int capacity = 4096;
   private int instanceCount;
   private sg.UiShapeType.ShaderVariant[] batchVariants = new sg.UiShapeType.ShaderVariant[16];
   private int[] batchEnds = new int[16];
   private int batchCount;
   private float blurRadius;
   private static final int INITIAL_VERTEX_ARRAY_BINDING_QUERY = 34229;
   private static final int INITIAL_ALLOCATION_ARRAY_BUFFER_TARGET = 34962;
   private static final int INITIAL_STORAGE_ARRAY_BUFFER_TARGET = 34962;
   private static final long INITIAL_STORAGE_INSTANCE_BYTES = 64L;
   private static final int INITIAL_STORAGE_STREAM_DRAW_USAGE = 35040;
   private static final long INITIAL_RADIUS_PACK_ATTRIBUTE_OFFSET = 16L;
   private static final long INITIAL_SHAPE_PACK_ATTRIBUTE_OFFSET = 32L;
   private static final long INITIAL_TOP_LEFT_COLOR_ATTRIBUTE_OFFSET = 48L;
   private static final long INITIAL_BOTTOM_LEFT_COLOR_ATTRIBUTE_OFFSET = 52L;
   private static final long INITIAL_TOP_RIGHT_COLOR_ATTRIBUTE_OFFSET = 56L;
   private static final long INITIAL_BOTTOM_RIGHT_COLOR_ATTRIBUTE_OFFSET = 60L;
   private static final int INITIAL_UNBIND_ARRAY_BUFFER_TARGET = 34962;
   private static final int REBASE_ARRAY_BUFFER_TARGET = 34962;
   private static final long REBASE_RADIUS_PACK_ATTRIBUTE_OFFSET = 16L;
   private static final long REBASE_SHAPE_PACK_ATTRIBUTE_OFFSET = 32L;
   private static final long REBASE_TOP_LEFT_COLOR_ATTRIBUTE_OFFSET = 48L;
   private static final long REBASE_BOTTOM_LEFT_COLOR_PACK_OFFSET = 48L;
   private static final long REBASE_BOTTOM_LEFT_COLOR_COMPONENT_OFFSET = 4L;
   private static final long REBASE_TOP_RIGHT_COLOR_PACK_OFFSET = 48L;
   private static final long REBASE_TOP_RIGHT_COLOR_COMPONENT_OFFSET = 8L;
   private static final long REBASE_BOTTOM_RIGHT_COLOR_PACK_OFFSET = 48L;
   private static final long REBASE_BOTTOM_RIGHT_COLOR_COMPONENT_OFFSET = 12L;
   private static final long USED_BYTES_PER_INSTANCE = 64L;
   private static final long APPEND_BYTES_PER_INSTANCE = 64L;
   private static final long TOP_COORDINATE_OFFSET = 4L;
   private static final long RIGHT_COORDINATE_OFFSET = 8L;
   private static final long BOTTOM_COORDINATE_OFFSET = 12L;
   private static final long BOTTOM_LEFT_RADIUS_OFFSET = 16L;
   private static final long TOP_LEFT_RADIUS_PACK_OFFSET = 16L;
   private static final long TOP_LEFT_RADIUS_COMPONENT_OFFSET = 4L;
   private static final long BOTTOM_RIGHT_RADIUS_PACK_OFFSET = 16L;
   private static final long BOTTOM_RIGHT_RADIUS_COMPONENT_OFFSET = 8L;
   private static final long TOP_RIGHT_RADIUS_PACK_OFFSET = 16L;
   private static final long TOP_RIGHT_RADIUS_COMPONENT_OFFSET = 12L;
   private static final long CORNER_EXPONENT_OFFSET = 32L;
   private static final long STROKE_THICKNESS_PACK_OFFSET = 32L;
   private static final long STROKE_THICKNESS_COMPONENT_OFFSET = 4L;
   private static final long SHAPE_TYPE_PACK_OFFSET = 32L;
   private static final long SHAPE_TYPE_COMPONENT_OFFSET = 8L;
   private static final long BLUR_RADIUS_PACK_OFFSET = 32L;
   private static final long BLUR_RADIUS_COMPONENT_OFFSET = 12L;
   private static final long TOP_LEFT_COLOR_OFFSET = 48L;
   private static final long BOTTOM_LEFT_COLOR_PACK_OFFSET = 48L;
   private static final long BOTTOM_LEFT_COLOR_COMPONENT_OFFSET = 4L;
   private static final long TOP_RIGHT_COLOR_PACK_OFFSET = 48L;
   private static final long TOP_RIGHT_COLOR_COMPONENT_OFFSET = 8L;
   private static final long BOTTOM_RIGHT_COLOR_PACK_OFFSET = 48L;
   private static final long BOTTOM_RIGHT_COLOR_COMPONENT_OFFSET = 12L;
   private static final long CAPACITY_COPY_BYTES_PER_INSTANCE = 64L;
   private static final int RESIZE_BIND_ARRAY_BUFFER_TARGET = 34962;
   private static final int RESIZE_STORAGE_ARRAY_BUFFER_TARGET = 34962;
   private static final long RESIZE_STORAGE_BYTES_PER_INSTANCE = 64L;
   private static final int RESIZE_STREAM_DRAW_USAGE = 35040;
   private static final int RESIZE_UNBIND_ARRAY_BUFFER_TARGET = 34962;
   private static final int DRAW_UPLOAD_BIND_ARRAY_BUFFER_TARGET = 34962;
   private static final int DRAW_UPLOAD_ARRAY_BUFFER_TARGET = 34962;
   private static final int DRAW_UPLOAD_UNBIND_ARRAY_BUFFER_TARGET = 34962;
   private static final int DRAW_VERTEX_ARRAY_BINDING_QUERY = 34229;
   private static final String SCREEN_SIZE_UNIFORM_KEY = "uScreenSize";
   private static final String PIXEL_SCALE_UNIFORM_KEY = "uPixelScale";
   private static final String SMOOTHNESS_UNIFORM_KEY = "smoothness";
   private static final float SMOOTHNESS_X_VALUE = -1.35F;
   private static final long DRAW_BATCH_BYTES_PER_INSTANCE = 64L;
   private static final long CONSUME_SOURCE_BYTES_PER_INSTANCE = 64L;
   private static final long CONSUME_COPY_BYTES_PER_INSTANCE = 64L;

   @Override
   public void close() {
      GL15.glDeleteBuffers(this.vbo);
      GL30.glDeleteVertexArrays(this.vao);
      MemoryUtil.memFree(this.data);
      this.address = 0L;
      this.instanceCount = 0;
      this.batchCount = 0;
   }

   public void draw(sg.UiShaderProgram baseProgram, sg.UiShaderProgram extendedProgram, float screenWidth, float screenHeight) {
      this.draw(baseProgram, extendedProgram, screenWidth, screenHeight, this.instanceCount);
   }

   private void instanceAttribute(
      int attributeIndex, int componentCount, int componentType, boolean normalized, long byteOffset
   ) {
      GL20.glEnableVertexAttribArray(attributeIndex);
      GL20.glVertexAttribPointer(attributeIndex, componentCount, componentType, normalized, 64, byteOffset);
      GL33.glVertexAttribDivisor(attributeIndex, 1);
   }

   public void append(
      float left,
      float top,
      float right,
      float bottom,
      sg.CornerRadii radii,
      float exponent,
      float thickness,
      sg.UiShapeType shapeType,
      int topLeftColor,
      int bottomLeftColor,
      int topRightColor,
      int bottomRightColor
   ) {
      sg.CornerRadii resolvedRadii = radii == null ? sg.CornerRadii.zero() : radii;
      this.append(
         left,
         top,
         right,
         bottom,
         resolvedRadii.bottomLeft,
         resolvedRadii.topLeft,
         resolvedRadii.bottomRight,
         resolvedRadii.topRight,
         exponent,
         thickness,
         shapeType,
         topLeftColor,
         bottomLeftColor,
         topRightColor,
         bottomRightColor
      );
   }

   long usedBytes() {
      return this.instanceCount * USED_BYTES_PER_INSTANCE;
   }

   public InstancedQuadBuffer() {
      this.vao = GL30.glGenVertexArrays();
      this.vbo = GL15.glGenBuffers();
      this.data = MemoryUtil.memAlloc(this.capacity * 64).order(ByteOrder.nativeOrder());
      this.address = MemoryUtil.memAddress(this.data);
      int previousVao = GL11.glGetInteger(INITIAL_VERTEX_ARRAY_BINDING_QUERY);
      GL30.glBindVertexArray(this.vao);
      GlStateManager._glBindBuffer(INITIAL_ALLOCATION_ARRAY_BUFFER_TARGET, this.vbo);
      GL15.glBufferData(INITIAL_STORAGE_ARRAY_BUFFER_TARGET, this.capacity * INITIAL_STORAGE_INSTANCE_BYTES, INITIAL_STORAGE_STREAM_DRAW_USAGE);
      this.instanceAttribute(0, 4, 5126, false, 0L);
      this.instanceAttribute(3, 4, 5126, false, INITIAL_RADIUS_PACK_ATTRIBUTE_OFFSET);
      this.instanceAttribute(4, 4, 5126, false, INITIAL_SHAPE_PACK_ATTRIBUTE_OFFSET);
      this.instanceAttribute(7, 4, 5121, true, INITIAL_TOP_LEFT_COLOR_ATTRIBUTE_OFFSET);
      this.instanceAttribute(8, 4, 5121, true, INITIAL_BOTTOM_LEFT_COLOR_ATTRIBUTE_OFFSET);
      this.instanceAttribute(9, 4, 5121, true, INITIAL_TOP_RIGHT_COLOR_ATTRIBUTE_OFFSET);
      this.instanceAttribute(10, 4, 5121, true, INITIAL_BOTTOM_RIGHT_COLOR_ATTRIBUTE_OFFSET);
      GL30.glBindVertexArray(previousVao);
      GlStateManager._glBindBuffer(INITIAL_UNBIND_ARRAY_BUFFER_TARGET, 0);
   }

   private void setInstanceOffset(long byteOffset) {
      GlStateManager._glBindBuffer(REBASE_ARRAY_BUFFER_TARGET, this.vbo);
      this.instanceAttribute(0, 4, 5126, false, byteOffset + 0L);
      this.instanceAttribute(3, 4, 5126, false, byteOffset + REBASE_RADIUS_PACK_ATTRIBUTE_OFFSET);
      this.instanceAttribute(4, 4, 5126, false, byteOffset + REBASE_SHAPE_PACK_ATTRIBUTE_OFFSET);
      this.instanceAttribute(7, 4, 5121, true, byteOffset + REBASE_TOP_LEFT_COLOR_ATTRIBUTE_OFFSET);
      this.instanceAttribute(8, 4, 5121, true, byteOffset + REBASE_BOTTOM_LEFT_COLOR_PACK_OFFSET + REBASE_BOTTOM_LEFT_COLOR_COMPONENT_OFFSET);
      this.instanceAttribute(9, 4, 5121, true, byteOffset + REBASE_TOP_RIGHT_COLOR_PACK_OFFSET + REBASE_TOP_RIGHT_COLOR_COMPONENT_OFFSET);
      this.instanceAttribute(10, 4, 5121, true, byteOffset + REBASE_BOTTOM_RIGHT_COLOR_PACK_OFFSET + REBASE_BOTTOM_RIGHT_COLOR_COMPONENT_OFFSET);
   }

   public void append(
      float left,
      float top,
      float right,
      float bottom,
      float bottomLeftRadius,
      float topLeftRadius,
      float bottomRightRadius,
      float topRightRadius,
      float exponent,
      float thickness,
      sg.UiShapeType shapeType,
      int topLeftColor,
      int bottomLeftColor,
      int topRightColor,
      int bottomRightColor
   ) {
      this.ensureCapacity(this.instanceCount + 1);
      long instanceAddress = this.address + this.instanceCount * APPEND_BYTES_PER_INSTANCE;
      MemoryUtil.memPutFloat(instanceAddress, left);
      MemoryUtil.memPutFloat(instanceAddress + TOP_COORDINATE_OFFSET, top + sg.UiRenderer.yOffset);
      MemoryUtil.memPutFloat(instanceAddress + RIGHT_COORDINATE_OFFSET, right);
      MemoryUtil.memPutFloat(instanceAddress + BOTTOM_COORDINATE_OFFSET, bottom + sg.UiRenderer.yOffset);
      MemoryUtil.memPutFloat(instanceAddress + BOTTOM_LEFT_RADIUS_OFFSET, bottomLeftRadius);
      MemoryUtil.memPutFloat(instanceAddress + TOP_LEFT_RADIUS_PACK_OFFSET + TOP_LEFT_RADIUS_COMPONENT_OFFSET, topLeftRadius);
      MemoryUtil.memPutFloat(instanceAddress + BOTTOM_RIGHT_RADIUS_PACK_OFFSET + BOTTOM_RIGHT_RADIUS_COMPONENT_OFFSET, bottomRightRadius);
      MemoryUtil.memPutFloat(instanceAddress + TOP_RIGHT_RADIUS_PACK_OFFSET + TOP_RIGHT_RADIUS_COMPONENT_OFFSET, topRightRadius);
      MemoryUtil.memPutFloat(instanceAddress + CORNER_EXPONENT_OFFSET, exponent);
      MemoryUtil.memPutFloat(instanceAddress + STROKE_THICKNESS_PACK_OFFSET + STROKE_THICKNESS_COMPONENT_OFFSET, thickness);
      MemoryUtil.memPutFloat(instanceAddress + SHAPE_TYPE_PACK_OFFSET + SHAPE_TYPE_COMPONENT_OFFSET, shapeType.ordinal());
      MemoryUtil.memPutFloat(instanceAddress + BLUR_RADIUS_PACK_OFFSET + BLUR_RADIUS_COMPONENT_OFFSET, this.blurRadius);
      MemoryUtil.memPutInt(instanceAddress + TOP_LEFT_COLOR_OFFSET, argbToAbgr(topLeftColor));
      MemoryUtil.memPutInt(instanceAddress + BOTTOM_LEFT_COLOR_PACK_OFFSET + BOTTOM_LEFT_COLOR_COMPONENT_OFFSET, argbToAbgr(bottomLeftColor));
      MemoryUtil.memPutInt(instanceAddress + TOP_RIGHT_COLOR_PACK_OFFSET + TOP_RIGHT_COLOR_COMPONENT_OFFSET, argbToAbgr(topRightColor));
      MemoryUtil.memPutInt(instanceAddress + BOTTOM_RIGHT_COLOR_PACK_OFFSET + BOTTOM_RIGHT_COLOR_COMPONENT_OFFSET, argbToAbgr(bottomRightColor));
      this.instanceCount++;
      this.appendBatch(shapeType.shaderVariant());
   }

   static int argbToAbgr(int argb) {
      int alpha = argb >>> 24 & 0xFF;
      int red = argb >>> 16 & 0xFF;
      int green = argb >>> 8 & 0xFF;
      int blue = argb & 0xFF;
      return alpha << 24 | blue << 16 | green << 8 | red;
   }

   public void setBlurRadius(float blurRadius) {
      this.blurRadius = Math.max(0.0F, blurRadius);
   }

   long address() {
      return this.address;
   }

   public void clear() {
      this.instanceCount = 0;
      this.batchCount = 0;
   }

   public int instanceCount() {
      return this.instanceCount;
   }

   public void draw(
      sg.UiShaderProgram baseProgram,
      sg.UiShaderProgram extendedProgram,
      float screenWidth,
      float screenHeight,
      int requestedInstanceCount
   ) {
      int drawCount = Math.max(0, Math.min(requestedInstanceCount, this.instanceCount));
      if (drawCount != 0) {
         this.data.limit(drawCount * 64);
         this.data.position(0);
         GlStateManager._glBindBuffer(DRAW_UPLOAD_BIND_ARRAY_BUFFER_TARGET, this.vbo);
         GL15.glBufferSubData(DRAW_UPLOAD_ARRAY_BUFFER_TARGET, 0L, this.data);
         GlStateManager._glBindBuffer(DRAW_UPLOAD_UNBIND_ARRAY_BUFFER_TARGET, 0);
         this.data.limit(this.data.capacity());
         int previousVao = GL11.glGetInteger(DRAW_VERTEX_ARRAY_BINDING_QUERY);
         GL30.glBindVertexArray(this.vao);
         sg.UiShapeType.ShaderVariant currentVariant = null;
         sg.UiShaderProgram currentProgram = null;

         for (int batchIndex = 0; batchIndex < this.batchCount; batchIndex++) {
            sg.UiShapeType.ShaderVariant variant = this.batchVariants[batchIndex];
            int firstInstance = batchIndex == 0 ? 0 : this.batchEnds[batchIndex - 1];
            if (firstInstance >= drawCount) {
               break;
            }

            int batchInstances = Math.min(this.batchEnds[batchIndex], drawCount) - firstInstance;
            if (batchInstances > 0) {
               if (variant != currentVariant) {
                  currentVariant = variant;
                  currentProgram = variant == sg.UiShapeType.ShaderVariant.EXTENDED
                     ? extendedProgram
                     : baseProgram;
                  currentProgram.bind();
                  currentProgram.setUniform(SCREEN_SIZE_UNIFORM_KEY, screenWidth, screenHeight);
                  currentProgram.setUniform(PIXEL_SCALE_UNIFORM_KEY, sg.UiRenderer.pixelScale());
                  currentProgram.setUniform(SMOOTHNESS_UNIFORM_KEY, SMOOTHNESS_X_VALUE, 0.0F);
                  sg.UiShaderClip.upload(currentProgram);
               }

               this.setInstanceOffset(firstInstance * DRAW_BATCH_BYTES_PER_INSTANCE);
               GL31.glDrawArraysInstanced(5, 0, 4, batchInstances);
            }
         }

         GL30.glBindVertexArray(previousVao);
         if (currentProgram != null) {
            currentProgram.unbind();
         }

         this.consume(drawCount);
      }
   }

   void consume(int requestedCount) {
      int consumedCount = Math.max(0, Math.min(requestedCount, this.instanceCount));
      if (consumedCount != 0) {
         if (consumedCount == this.instanceCount) {
            this.clear();
         } else {
            MemoryUtil.memCopy(this.address + consumedCount * CONSUME_SOURCE_BYTES_PER_INSTANCE, this.address, (this.instanceCount - consumedCount) * CONSUME_COPY_BYTES_PER_INSTANCE);
            this.instanceCount -= consumedCount;
            int remainingBatchCount = 0;

            for (int batchIndex = 0; batchIndex < this.batchCount; batchIndex++) {
               int adjustedBatchEnd = this.batchEnds[batchIndex] - consumedCount;
               if (adjustedBatchEnd > 0) {
                  this.batchVariants[remainingBatchCount] = this.batchVariants[batchIndex];
                  this.batchEnds[remainingBatchCount] = adjustedBatchEnd;
                  remainingBatchCount++;
               }
            }

            this.batchCount = remainingBatchCount;
         }
      }
   }

   private void appendBatch(sg.UiShapeType.ShaderVariant variant) {
      if (this.batchCount > 0 && this.batchVariants[this.batchCount - 1] == variant) {
         this.batchEnds[this.batchCount - 1] = this.instanceCount;
      } else {
         if (this.batchCount == this.batchVariants.length) {
            int newCapacity = this.batchVariants.length << 1;
            sg.UiShapeType.ShaderVariant[] newVariants = new sg.UiShapeType.ShaderVariant[newCapacity];
            int[] newEnds = new int[newCapacity];
            System.arraycopy(this.batchVariants, 0, newVariants, 0, this.batchCount);
            System.arraycopy(this.batchEnds, 0, newEnds, 0, this.batchCount);
            this.batchVariants = newVariants;
            this.batchEnds = newEnds;
         }

         this.batchVariants[this.batchCount] = variant;
         this.batchEnds[this.batchCount] = this.instanceCount;
         this.batchCount++;
      }
   }

   private void ensureCapacity(int requiredCapacity) {
      if (requiredCapacity > this.capacity) {
         int newCapacity = this.capacity;

         while (newCapacity < requiredCapacity) {
            newCapacity <<= 1;
         }

         ByteBuffer newData = MemoryUtil.memAlloc(newCapacity * 64).order(ByteOrder.nativeOrder());
         MemoryUtil.memCopy(this.address, MemoryUtil.memAddress(newData), this.instanceCount * CAPACITY_COPY_BYTES_PER_INSTANCE);
         MemoryUtil.memFree(this.data);
         this.data = newData;
         this.address = MemoryUtil.memAddress(newData);
         this.capacity = newCapacity;
         GlStateManager._glBindBuffer(RESIZE_BIND_ARRAY_BUFFER_TARGET, this.vbo);
         GL15.glBufferData(RESIZE_STORAGE_ARRAY_BUFFER_TARGET, this.capacity * RESIZE_STORAGE_BYTES_PER_INSTANCE, RESIZE_STREAM_DRAW_USAGE);
         GlStateManager._glBindBuffer(RESIZE_UNBIND_ARRAY_BUFFER_TARGET, 0);
      }
   }

   public float blurRadius() {
      return this.blurRadius;
   }
}
