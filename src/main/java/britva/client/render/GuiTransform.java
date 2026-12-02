package britva.client.render;

import britva.client.api.MinecraftAccess;
import java.util.ArrayList;
import lombok.Generated;
import net.minecraft.client.Minecraft;
import org.joml.Matrix3x2f;
import org.joml.Vector2f;

public class GuiTransform implements MinecraftAccess {
   private static boolean active = false;
   private static float guiScale = 1.0F;
   private static float scaleRatio = 1.0F;
   private static final Matrix3x2f matrix = new Matrix3x2f();
   private static final ArrayList<GuiTransform.State> frames = new ArrayList<>();
   private static int depth;

   @Generated
   public static boolean isActive() {
      return active;
   }

   public static float getScreenHeight() {
      return window.getGuiScaledHeight() * getScreenScale();
   }

   public static void pushTransform(float pivotX, float pivotY, float scale, float angleDegrees) {
      GuiTransform.State frame;
      if (depth < frames.size()) {
         frame = frames.get(depth);
      } else {
         frame = new GuiTransform.State();
         frames.add(frame);
      }

      frame.active = active;
      frame.guiScale = guiScale;
      frame.scaleRatio = scaleRatio;
      frame.matrix.set(matrix);
      depth++;
      guiScale = (float)Minecraft.getInstance().getWindow().getGuiScale();
      scaleRatio = 2.0F / guiScale;
      float angleRadians = (float)Math.toRadians(angleDegrees);
      float scaledCos = (float)Math.cos(angleRadians) * scale;
      float scaledSin = (float)Math.sin(angleRadians) * scale;
      float transformM00 = scaledCos;
      float transformM01 = scaledSin;
      float transformM10 = -scaledSin;
      float transformM11 = scaledCos;
      float transformM20 = pivotX
         - pivotX * transformM00
         - pivotY * transformM10;
      float transformM21 = pivotY
         - pivotX * transformM01
         - pivotY * transformM11;
      if (active) {
         float previousM00 = matrix.m00;
         float previousM01 = matrix.m01;
         float previousM10 = matrix.m10;
         float previousM11 = matrix.m11;
         float previousM20 = matrix.m20;
         float previousM21 = matrix.m21;
         setMatrix(
            previousM00 * transformM00 + previousM10 * transformM01,
            previousM01 * transformM00 + previousM11 * transformM01,
            previousM00 * transformM10 + previousM10 * transformM11,
            previousM01 * transformM10 + previousM11 * transformM11,
            previousM00 * transformM20
               + previousM10 * transformM21
               + previousM20,
            previousM01 * transformM20
               + previousM11 * transformM21
               + previousM21
         );
      } else {
         active = true;
         setMatrix(
            transformM00 * scaleRatio,
            transformM01 * scaleRatio,
            transformM10 * scaleRatio,
            transformM11 * scaleRatio,
            transformM20 * scaleRatio,
            transformM21 * scaleRatio
         );
      }
   }

   public static void push() {
      pushScale(0.0F, 0.0F, 1.0F);
   }

   public static void pushScale(float pivotX, float pivotY, float scale) {
      pushTransform(pivotX, pivotY, scale, 0.0F);
   }

   private static void setMatrix(
      float m00,
      float m01,
      float m10,
      float m11,
      float m20,
      float m21
   ) {
      matrix.identity();
      matrix.m00 = m00;
      matrix.m01 = m01;
      matrix.m10 = m10;
      matrix.m11 = m11;
      matrix.m20 = m20;
      matrix.m21 = m21;
   }

   public static float getScreenWidth() {
      return window.getGuiScaledWidth() * getScreenScale();
   }

   public static Vector2f scaleMouseAround(
      double mouseX, double mouseY, float pivotX, float pivotY, float scale
   ) {
      Vector2f mouse = scaleMouse(mouseX, mouseY);
      return scale == 0.0F
         ? mouse
         : new Vector2f(
            (mouse.x - pivotX) / scale + pivotX,
            (mouse.y - pivotY) / scale + pivotY
         );
   }

   private static float getScreenScale() {
      float baseGuiScale = 2.0F;
      return (float)window.getGuiScale() / baseGuiScale;
   }

   public static Matrix3x2f getMatrix() {
      return matrix;
   }

   public static void withoutTransform(Runnable action) {
      boolean savedActive = active;
      float savedGuiScale = guiScale;
      float savedScaleRatio = scaleRatio;
      Matrix3x2f savedMatrix = new Matrix3x2f(matrix);
      active = false;

      try {
         action.run();
      } finally {
         active = savedActive;
         guiScale = savedGuiScale;
         scaleRatio = savedScaleRatio;
         matrix.set(savedMatrix);
      }
   }

   public static void pop() {
      if (depth == 0) {
         active = false;
         guiScale = 2.0F;
         scaleRatio = 1.0F;
         matrix.identity();
      } else {
         GuiTransform.State frame = frames.get(--depth);
         active = frame.active;
         guiScale = frame.guiScale;
         scaleRatio = frame.scaleRatio;
         matrix.set(frame.matrix);
      }
   }

   public static Vector2f scaleMouse(double mouseX, double mouseY) {
      float screenScale = getScreenScale();
      return new Vector2f((float)mouseX * screenScale, (float)mouseY * screenScale);
   }

   private static final class State {
      boolean active;
      float guiScale;
      float scaleRatio;
      final Matrix3x2f matrix = new Matrix3x2f();
   }
}
