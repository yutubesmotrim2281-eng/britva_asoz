package sg;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import org.joml.Vector3f;

public final class WorldLineQuads {
   private static final double MIN_VIEW_DISTANCE = 0.05;
   private static final float MIN_PROJECTION_SCALE = 1.0E-4F;
   private static final double FALLBACK_WIDTH_SCALE = 0.001;
   private static final double DEGENERATE_NORMAL_EPSILON = 1.0E-12;
   private static final double MIN_START_VIEW_DISTANCE = 0.05;
   private static final double MIN_END_VIEW_DISTANCE = 0.05;

   private WorldLineQuads() {
   }

   public static void appendBoxOutline(
      BufferBuilder buffer,
      double x0,
      double y0,
      double z0,
      double x1,
      double y1,
      double z1,
      double widthScale,
      float[] rgba
   ) {
      appendLine(
         buffer,
         x0,
         y0,
         z0,
         x1,
         y0,
         z0,
         widthScale,
         rgba
      );
      appendLine(
         buffer,
         x1,
         y0,
         z0,
         x1,
         y0,
         z1,
         widthScale,
         rgba
      );
      appendLine(
         buffer,
         x1,
         y0,
         z1,
         x0,
         y0,
         z1,
         widthScale,
         rgba
      );
      appendLine(
         buffer,
         x0,
         y0,
         z1,
         x0,
         y0,
         z0,
         widthScale,
         rgba
      );
      appendLine(
         buffer,
         x0,
         y1,
         z0,
         x1,
         y1,
         z0,
         widthScale,
         rgba
      );
      appendLine(
         buffer,
         x1,
         y1,
         z0,
         x1,
         y1,
         z1,
         widthScale,
         rgba
      );
      appendLine(
         buffer,
         x1,
         y1,
         z1,
         x0,
         y1,
         z1,
         widthScale,
         rgba
      );
      appendLine(
         buffer,
         x0,
         y1,
         z1,
         x0,
         y1,
         z0,
         widthScale,
         rgba
      );
      appendLine(
         buffer,
         x0,
         y0,
         z0,
         x0,
         y1,
         z0,
         widthScale,
         rgba
      );
      appendLine(
         buffer,
         x1,
         y0,
         z0,
         x1,
         y1,
         z0,
         widthScale,
         rgba
      );
      appendLine(
         buffer,
         x1,
         y0,
         z1,
         x1,
         y1,
         z1,
         widthScale,
         rgba
      );
      appendLine(
         buffer,
         x0,
         y0,
         z1,
         x0,
         y1,
         z1,
         widthScale,
         rgba
      );
   }

   public static double screenWidthScale(double pixels) {
      float projectionScale = RenderSystem.getProjectionMatrix().m11();
      int framebufferHeight = Minecraft.getInstance().getWindow().getHeight();
      return !(projectionScale < MIN_PROJECTION_SCALE) && framebufferHeight > 0
         ? pixels / (framebufferHeight * projectionScale)
         : pixels * FALLBACK_WIDTH_SCALE;
   }

   public static BufferBuilder begin() {
      return Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR);
   }

   public static void appendLine(
      BufferBuilder buffer,
      double x0,
      double y0,
      double z0,
      double x1,
      double y1,
      double z1,
      double widthScale,
      float[] rgba
   ) {
      double normalX = y0 * z1 - z0 * y1;
      double normalY = z0 * x1 - x0 * z1;
      double normalZ = x0 * y1 - y0 * x1;
      double normalLengthSquared = normalX * normalX
         + normalY * normalY
         + normalZ * normalZ;
      Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
      double startLengthSquared = x0 * x0
         + y0 * y0
         + z0 * z0;
      double endLengthSquared = x1 * x1
         + y1 * y1
         + z1 * z1;
      double normalLength = Math.sqrt(normalLengthSquared);
      if (normalLengthSquared <= startLengthSquared * endLengthSquared * DEGENERATE_NORMAL_EPSILON) {
         Vector3f cameraLeft = camera.getLeftVector();
         normalX = cameraLeft.x;
         normalY = cameraLeft.y;
         normalZ = cameraLeft.z;
         normalLength = 1.0;
      }

      normalX /= normalLength;
      normalY /= normalLength;
      normalZ /= normalLength;
      Vector3f cameraLook = camera.getLookVector();
      double normalViewDot = normalX * cameraLook.x
         + normalY * cameraLook.y
         + normalZ * cameraLook.z;
      double normalViewSine = Math.sqrt(Math.max(0.0, 1.0 - normalViewDot * normalViewDot));
      double startHalfWidth = widthScale
         * Math.max(
            x0 * cameraLook.x
               + y0 * cameraLook.y
               + z0 * cameraLook.z,
            MIN_START_VIEW_DISTANCE
         )
         * normalViewSine;
      double endHalfWidth = widthScale
         * Math.max(
            x1 * cameraLook.x
               + y1 * cameraLook.y
               + z1 * cameraLook.z,
            MIN_END_VIEW_DISTANCE
         )
         * normalViewSine;
      float red = rgba[0];
      float green = rgba[1];
      float blue = rgba[2];
      float alpha = rgba[3];
      buffer.addVertex(
            (float)(x0 - normalX * startHalfWidth),
            (float)(y0 - normalY * startHalfWidth),
            (float)(z0 - normalZ * startHalfWidth)
         )
         .setColor(red, green, blue, alpha);
      buffer.addVertex(
            (float)(x1 - normalX * endHalfWidth),
            (float)(y1 - normalY * endHalfWidth),
            (float)(z1 - normalZ * endHalfWidth)
         )
         .setColor(red, green, blue, alpha);
      buffer.addVertex(
            (float)(x1 + normalX * endHalfWidth),
            (float)(y1 + normalY * endHalfWidth),
            (float)(z1 + normalZ * endHalfWidth)
         )
         .setColor(red, green, blue, alpha);
      buffer.addVertex(
            (float)(x0 + normalX * startHalfWidth),
            (float)(y0 + normalY * startHalfWidth),
            (float)(z0 + normalZ * startHalfWidth)
         )
         .setColor(red, green, blue, alpha);
   }
}
