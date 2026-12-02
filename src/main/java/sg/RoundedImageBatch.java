package sg;

import com.mojang.blaze3d.platform.GlStateManager;
import java.util.Arrays;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

public final class RoundedImageBatch {
   private static final int еу = 17;
   private static float[] queue = new float[544];
   private static int count;
   private static float[] alternateQueue = new float[544];
   private static int alternateCount;
   private static sg.UiShaderProgram program;
   private static int vertexArray;
   private static boolean initializationFailed;
   private static final int VAO_BINDING_QUERY_FOR_CREATION = 34229;
   private static final int VAO_BINDING_QUERY_FOR_RENDER = 34229;
   private static final int IMAGE_TEXTURE_UNIT = 33984;
   private static final String IMAGE_UNIFORM = "uImage";
   private static final String SCREEN_SIZE_UNIFORM = "uScreenSize";
   private static final float NEAREST_FILTER_THRESHOLD = 0.5F;
   private static final String REGION_UNIFORM = "uRegion";
   private static final String RECTANGLE_UNIFORM = "uRect";
   private static final String RADII_UNIFORM = "uRadii";
   private static final String ALPHA_UNIFORM = "uAlpha";
   private static final String IMAGE_ASPECT_UNIFORM = "uImageAspect";
   private static final String BLUR_UNIFORM = "uBlur";
   private static final String PADDING_UNIFORM = "uPad";
   private static final float BLUR_PADDING_FACTOR = 1.5F;

   private static void append(
      float textureId,
      float minX,
      float minY,
      float maxX,
      float maxY,
      float bottomLeftRadius,
      float topLeftRadius,
      float bottomRightRadius,
      float topRightRadius,
      float alpha,
      float imageAspect,
      float minU,
      float minV,
      float maxU,
      float maxV,
      float nearestFilterFlag,
      float blur
   ) {
      if ((count + 1) * 17 > queue.length) {
         queue = Arrays.copyOf(queue, queue.length * 2);
      }

      int offset = count * 17;
      queue[offset] = textureId;
      queue[offset + 1] = minX;
      queue[offset + 2] = minY;
      queue[offset + 3] = maxX;
      queue[offset + 4] = maxY;
      queue[offset + 5] = bottomLeftRadius;
      queue[offset + 6] = topLeftRadius;
      queue[offset + 7] = bottomRightRadius;
      queue[offset + 8] = topRightRadius;
      queue[offset + 9] = alpha;
      queue[offset + 10] = imageAspect;
      queue[offset + 11] = minU;
      queue[offset + 12] = minV;
      queue[offset + 13] = maxU;
      queue[offset + 14] = maxV;
      queue[offset + 15] = nearestFilterFlag;
      queue[offset + 16] = blur;
      count++;
   }

   public static void enqueue(
      int textureId,
      float minX,
      float minY,
      float maxX,
      float maxY,
      sg.CornerRadii radii,
      float alpha,
      float imageAspect
   ) {
      enqueue(
         textureId,
         minX,
         minY,
         maxX,
         maxY,
         radii,
         alpha,
         imageAspect,
         0.0F,
         0.0F,
         1.0F,
         1.0F,
         false
      );
   }

   static void swapQueues() {
      float[] previousQueue = queue;
      queue = alternateQueue;
      alternateQueue = previousQueue;
      int previousCount = count;
      count = alternateCount;
      alternateCount = previousCount;
   }

   public static void clear() {
      count = 0;
   }

   private RoundedImageBatch() {
   }

   public static void render(float screenWidth, float screenHeight) {
      renderPrefix(screenWidth, screenHeight, count);
   }

   public static void enqueue(
      int textureId,
      float minX,
      float minY,
      float maxX,
      float maxY,
      float radius,
      float alpha,
      float imageAspect,
      float minU,
      float minV,
      float maxU,
      float maxV,
      boolean nearestFilter
   ) {
      if (!initializationFailed
         && textureId > 0
         && !(maxX <= minX)
         && !(maxY <= minY)
         && !(alpha <= 0.0F)) {
         append(
            textureId,
            minX,
            minY + sg.UiRenderer.yOffset,
            maxX,
            maxY + sg.UiRenderer.yOffset,
            radius,
            radius,
            radius,
            radius,
            alpha,
            imageAspect,
            minU,
            minV,
            maxU,
            maxV,
            nearestFilter ? 1.0F : 0.0F,
            Math.max(sg.UiRenderer.imageBlur(), sg.UiRenderer.defaultBlur())
         );
      }
   }

   static void renderPrefix(float screenWidth, float screenHeight, int requestedCount) {
      int renderCount = Math.max(0, Math.min(requestedCount, count));
      if (renderCount != 0) {
         if (initializationFailed) {
            discardPrefix(renderCount);
         } else {
            if (program == null) {
               try {
                  program = sg.UiShaderProgram.create(new sg.RoundedImageFragmentSource());
               } catch (RuntimeException shaderFailure) {
                  initializationFailed = true;
                  discardPrefix(renderCount);
                  return;
               }
            }

            if (vertexArray == 0) {
               int previousVertexArray = GL11.glGetInteger(VAO_BINDING_QUERY_FOR_CREATION);
               vertexArray = GL30.glGenVertexArrays();
               GL30.glBindVertexArray(vertexArray);
               GL30.glBindVertexArray(previousVertexArray);
            }

            int previousVertexArray = GL11.glGetInteger(VAO_BINDING_QUERY_FOR_RENDER);
            GlStateManager._activeTexture(IMAGE_TEXTURE_UNIT);
            program.bind();
            program.setUniformInt(IMAGE_UNIFORM, 0);
            sg.UiShaderClip.upload(program);
            program.setUniform(SCREEN_SIZE_UNIFORM, screenWidth, screenHeight);
            GL30.glBindVertexArray(vertexArray);
            float[] entries = queue;

            for (int entryIndex = 0; entryIndex < renderCount; entryIndex++) {
               int offset = entryIndex * 17;
               GlStateManager._bindTexture(0);
               GlStateManager._bindTexture((int)entries[offset]);
               int filter = entries[offset + 15] > NEAREST_FILTER_THRESHOLD ? 9728 : 9729;
               GlStateManager._texParameter(3553, 10241, filter);
               GlStateManager._texParameter(3553, 10240, filter);
               program.setUniform(
                  REGION_UNIFORM,
                  entries[offset + 11],
                  entries[offset + 12],
                  entries[offset + 13],
                  entries[offset + 14]
               );
               program.setUniform(
                  RECTANGLE_UNIFORM,
                  entries[offset + 1],
                  entries[offset + 2],
                  entries[offset + 3],
                  entries[offset + 4]
               );
               program.setUniform(
                  RADII_UNIFORM,
                  entries[offset + 5],
                  entries[offset + 6],
                  entries[offset + 7],
                  entries[offset + 8]
               );
               program.setUniform(ALPHA_UNIFORM, entries[offset + 9]);
               program.setUniform(IMAGE_ASPECT_UNIFORM, entries[offset + 10]);
               program.setUniform(BLUR_UNIFORM, entries[offset + 16]);
               program.setUniform(PADDING_UNIFORM, entries[offset + 16] * BLUR_PADDING_FACTOR);
               GL11.glDrawArrays(5, 0, 4);
            }

            GL30.glBindVertexArray(previousVertexArray);
            program.unbind();
            GlStateManager._bindTexture(0);
            discardPrefix(renderCount);
         }
      }
   }

   public static void enqueue(
      int textureId,
      float minX,
      float minY,
      float maxX,
      float maxY,
      sg.CornerRadii radii,
      float alpha,
      float imageAspect,
      float minU,
      float minV,
      float maxU,
      float maxV,
      boolean nearestFilter
   ) {
      if (!initializationFailed
         && textureId > 0
         && !(maxX <= minX)
         && !(maxY <= minY)
         && !(alpha <= 0.0F)) {
         sg.CornerRadii resolvedRadii = radii == null ? sg.CornerRadii.zero() : radii;
         append(
            textureId,
            minX,
            minY + sg.UiRenderer.yOffset,
            maxX,
            maxY + sg.UiRenderer.yOffset,
            resolvedRadii.bottomLeft,
            resolvedRadii.topLeft,
            resolvedRadii.bottomRight,
            resolvedRadii.topRight,
            alpha,
            imageAspect,
            minU,
            minV,
            maxU,
            maxV,
            nearestFilter ? 1.0F : 0.0F,
            sg.UiRenderer.imageBlur()
         );
      }
   }

   public static boolean hasPending() {
      return count > 0;
   }

   static int pendingCount() {
      return count;
   }

   static void discardPrefix(int requestedCount) {
      int discardCount = Math.max(0, Math.min(requestedCount, count));
      if (discardCount != 0) {
         int remainingCount = count - discardCount;
         if (remainingCount > 0) {
            System.arraycopy(queue, discardCount * 17, queue, 0, remainingCount * 17);
         }

         count = remainingCount;
      }
   }
}
