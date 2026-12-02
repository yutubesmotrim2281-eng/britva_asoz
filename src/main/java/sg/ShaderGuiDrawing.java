package sg;

import britva.client.render.ColorUtils;
import britva.client.render.GuiTransform;
import lombok.Generated;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2f;
import org.joml.Matrix4f;

public class ShaderGuiDrawing {
   public static final class Batch {
      private final float width;
      private final float height;
      private final float topLeftRadius;
      private final float bottomLeftRadius;
      private final float topRightRadius;
      private final float bottomRightRadius;
      private final float lineWidth;
      private final boolean outline;
      private float[] positions = new float[64];
      private int[] colors = new int[32];
      private int count;

      public void flush() {
         if (this.count != 0) {
            if (this.outline) {
               sg.ShaderRenderers.getInstance()
                  .getRoundedOutlineRenderer()
                  .drawBatch(
                     new sg.RoundedOutlineMaterial(this.topLeftRadius, this.bottomLeftRadius, this.topRightRadius, this.bottomRightRadius, this.lineWidth),
                     -1,
                     0,
                     this.width,
                     this.height,
                     quads -> {
                        for (int index = 0; index < this.count; index++) {
                           quads.emitUnsnappedRect(
                              this.positions[index * 2],
                              this.positions[index * 2 + 1],
                              this.width,
                              this.height,
                              0.0F,
                              0.0F,
                              1.0F,
                              1.0F,
                              this.colors[index]
                           );
                        }
                     }
                  );
            } else {
               sg.ShaderRenderers.getInstance()
                  .getRoundedFillRenderer()
                  .drawBatch(
                     new sg.RoundedFillMaterial(this.topLeftRadius, this.bottomLeftRadius, this.topRightRadius, this.bottomRightRadius),
                     -1,
                     0,
                     this.width,
                     this.height,
                     quads -> {
                        for (int index = 0; index < this.count; index++) {
                           quads.emitUnsnappedRect(
                              this.positions[index * 2],
                              this.positions[index * 2 + 1],
                              this.width,
                              this.height,
                              0.0F,
                              0.0F,
                              1.0F,
                              1.0F,
                              this.colors[index]
                           );
                        }
                     }
                  );
            }
         }
      }

      public void add(float x, float y, int color) {
         if (this.count * 2 + 2 > this.positions.length) {
            this.grow();
         }

         this.positions[this.count * 2] = x;
         this.positions[this.count * 2 + 1] = y;
         this.colors[this.count++] = color;
      }

      private void grow() {
         float[] expandedPositions = new float[this.positions.length * 2];
         int[] expandedColors = new int[this.colors.length * 2];
         System.arraycopy(this.positions, 0, expandedPositions, 0, this.positions.length);
         System.arraycopy(this.colors, 0, expandedColors, 0, this.colors.length);
         this.positions = expandedPositions;
         this.colors = expandedColors;
      }

      private Batch(
         float width,
         float height,
         float topLeftRadius,
         float bottomLeftRadius,
         float topRightRadius,
         float bottomRightRadius,
         float lineWidth,
         boolean outline
      ) {
         this.width = width;
         this.height = height;
         this.topLeftRadius = topLeftRadius;
         this.bottomLeftRadius = bottomLeftRadius;
         this.topRightRadius = topRightRadius;
         this.bottomRightRadius = bottomRightRadius;
         this.lineWidth = lineWidth;
         this.outline = outline;
      }
   }

   public static class DashOutline {
      private static final float DASH_COUNT = 10.0F;
      private static final float DASH_DUTY = 0.4F;
      private static final float DASH_SPEED = 0.15F;
      private static final long DASH_CLOCK_WRAP_MILLIS = 100000L;
      private static final float MILLIS_PER_SECOND = 1000.0F;

      public static void draw(
         float x,
         float y,
         float width,
         float height,
         float topLeftRadius,
         float bottomLeftRadius,
         float topRightRadius,
         float bottomRightRadius,
         int color,
         float lineWidth,
         float direction
      ) {
         float dashCount = DASH_COUNT;
         float dashDuty = DASH_DUTY;
         float dashSpeed = DASH_SPEED;
         float dashTravel = (float)(System.currentTimeMillis() % DASH_CLOCK_WRAP_MILLIS) / MILLIS_PER_SECOND * dashSpeed;
         sg.ShaderRenderers.getInstance()
            .getDashedRoundedOutlineRenderer()
            .draw(
               new sg.DashedRoundedOutlineMaterial(
                  topLeftRadius,
                  bottomLeftRadius,
                  topRightRadius,
                  bottomRightRadius,
                  lineWidth,
                  dashCount,
                  dashDuty,
                  dashTravel,
                  direction
               ),
               x,
               y,
               width,
               height,
               color
            );
      }

      public static void draw(
         float x,
         float y,
         float width,
         float height,
         float radius,
         int color,
         float lineWidth,
         float direction
      ) {
         draw(
            x,
            y,
            width,
            height,
            radius,
            radius,
            radius,
            radius,
            color,
            lineWidth,
            direction
         );
      }
   }

   public static class Gradient {
      public static void draw(
         float x,
         float y,
         float width,
         float height,
         float radius,
         int topColor,
         int bottomColor
      ) {
         draw(
            x,
            y,
            width,
            height,
            radius,
            radius,
            radius,
            radius,
            topColor,
            bottomColor
         );
      }

      public static void draw(
         float x,
         float y,
         float width,
         float height,
         float topLeftRadius,
         float bottomLeftRadius,
         float topRightRadius,
         float bottomRightRadius,
         int topColor,
         int bottomColor
      ) {
         sg.ShaderRenderers.getInstance()
            .getRoundedVerticalGradientRenderer()
            .draw(
               new sg.RoundedVerticalGradientMaterial(
                  topLeftRadius,
                  bottomLeftRadius,
                  topRightRadius,
                  bottomRightRadius,
                  topColor,
                  bottomColor
               ),
               x,
               y,
               width,
               height,
               topColor
            );
      }
   }

   public static class ItemTexture {
      private static final ItemStackRenderState sharedItemState = new ItemStackRenderState();
      private static final Matrix4f transformMatrix = new Matrix4f();
      private static final float ALPHA_CHANNEL_MAX = 255.0F;
      private static final float ITEM_BASE_SIZE = 16.0F;

      public static void draw(
         GuiGraphics graphics,
         ItemStack stack,
         float x,
         float y,
         float size,
         int color
      ) {
         draw(
            graphics,
            stack,
            x,
            y,
            size,
            color,
            GuiTransform.isActive() ? GuiTransform.getMatrix() : null
         );
      }

      public static sg.ShaderGuiDrawing.ItemTexture.Batch beginBatch(GuiGraphics graphics) {
         return new sg.ShaderGuiDrawing.ItemTexture.Batch(graphics);
      }

      private static ItemStackRenderState resolveItemState(ItemStack stack) {
         Minecraft minecraft = Minecraft.getInstance();
         minecraft.getItemModelResolver()
            .updateForTopItem(sharedItemState, stack, ItemDisplayContext.GUI, false, minecraft.level, minecraft.player, 0);
         return sharedItemState;
      }

      public static void updateItemState(ItemStackRenderState state, ItemStack stack) {
         Minecraft minecraft = Minecraft.getInstance();
         minecraft.getItemModelResolver()
            .updateForTopItem(
               state,
               stack,
               ItemDisplayContext.GUI,
               false,
               minecraft.level,
               minecraft.player,
               0
            );
      }

      private static void applyGuiTransform(GuiGraphics graphics, float guiScaleCorrection, Matrix3x2f guiTransform) {
         if (guiTransform == null) {
            graphics.pose().scale(guiScaleCorrection, guiScaleCorrection, 1.0F);
         } else {
            Matrix4f poseTransform = transformMatrix.identity();
            poseTransform.m00(guiTransform.m00());
            poseTransform.m01(guiTransform.m01());
            poseTransform.m10(guiTransform.m10());
            poseTransform.m11(guiTransform.m11());
            poseTransform.m30(guiTransform.m20());
            poseTransform.m31(guiTransform.m21());
            graphics.pose().mulPose(poseTransform);
         }
      }

      public static void draw(
         GuiGraphics graphics,
         ItemStack stack,
         float x,
         float y,
         float size,
         int color,
         Matrix3x2f guiTransform
      ) {
         if (stack != null && !stack.isEmpty()) {
            float guiScale = (float)Minecraft.getInstance().getWindow().getGuiScale();
            float guiScaleCorrection = 2.0F / guiScale;
            float alpha = (color >> 24 & 0xFF) / ALPHA_CHANNEL_MAX;
            float itemScale = size / ITEM_BASE_SIZE;
            graphics.pose().pushPose();
            applyGuiTransform(graphics, guiScaleCorrection, guiTransform);
            graphics.pose().translate(x, y, 0.0F);
            graphics.pose().scale(itemScale, itemScale, 1.0F);
            graphics.renderItemStateAlpha(resolveItemState(stack), stack, 0, 0, 0, 0, alpha);
            graphics.pose().popPose();
         }
      }

      public static final class Batch implements AutoCloseable {
         private final GuiGraphics graphics;
         private boolean flatItemsActive;
         private static final float ALPHA_NORMALIZATION_DIVISOR = 255.0F;
         private static final float ALPHA_CHANNEL_MAX = 255.0F;
         private static final float ITEM_BASE_WIDTH = 16.0F;
         private static final float ITEM_BASE_HEIGHT = 16.0F;

         public void draw(
            ItemStack stack,
            float x,
            float y,
            float size,
            int color
         ) {
            this.draw(null, stack, x, y, size, color);
         }

         public void draw(
            ItemStackRenderState state,
            ItemStack stack,
            float x,
            float y,
            float size,
            int color,
            Matrix3x2f guiTransform
         ) {
            if (stack != null && !stack.isEmpty() && this.graphics != null) {
               ItemStackRenderState resolvedState = state != null
                  ? state
                  : sg.ShaderGuiDrawing.ItemTexture.resolveItemState(stack);
               if (!resolvedState.isEmpty()) {
                  if (resolvedState.usesBlockLight()) {
                     this.close();
                     sg.ShaderGuiDrawing.ItemTexture.draw(
                        this.graphics,
                        stack,
                        x,
                        y,
                        size,
                        color,
                        guiTransform
                     );
                  } else {
                     if (!this.flatItemsActive) {
                        this.graphics.beginFlatItems();
                        this.flatItemsActive = true;
                     }

                     float guiScale = (float)Minecraft.getInstance().getWindow().getGuiScale();
                     float alpha = (color >> 24 & 0xFF) / ALPHA_NORMALIZATION_DIVISOR;
                     int alphaChannel = Math.round(alpha * ALPHA_CHANNEL_MAX);
                     this.graphics.pose().pushPose();
                     sg.ShaderGuiDrawing.ItemTexture.applyGuiTransform(this.graphics, 2.0F / guiScale, guiTransform);
                     this.graphics.pose().translate(x, y, 0.0F);
                     this.graphics.pose().scale(size / ITEM_BASE_WIDTH, size / ITEM_BASE_HEIGHT, 1.0F);
                     ItemRenderer.setSkipEdgeOn(true);

                     try {
                        this.graphics
                           .renderItemStateFlat(
                              resolvedState,
                              stack,
                              0,
                              0,
                              0,
                              alphaChannel >= 255 ? -1 : ARGB.color(alphaChannel, 255, 255, 255)
                           );
                     } finally {
                        ItemRenderer.setSkipEdgeOn(false);
                     }

                     this.graphics.pose().popPose();
                  }
               }
            }
         }

         public void draw(
            ItemStackRenderState state,
            ItemStack stack,
            float x,
            float y,
            float size,
            int color
         ) {
            this.draw(
               state,
               stack,
               x,
               y,
               size,
               color,
               GuiTransform.isActive() ? GuiTransform.getMatrix() : null
            );
         }

         private Batch(GuiGraphics graphics) {
            this.graphics = graphics;
         }

         @Override
         public void close() {
            if (this.flatItemsActive) {
               this.flatItemsActive = false;
               this.graphics.endFlatItems();
            }
         }
      }
   }

   public static class Picker {
      public static void draw(
         float x,
         float y,
         float width,
         float height,
         float radius,
         int color,
         int mode,
         float hue,
         int alpha
      ) {
         sg.ShaderRenderers.getInstance()
            .getColorPickerRenderer()
            .draw(
               new sg.ColorPickerMaterial(
                  radius,
                  radius,
                  radius,
                  radius,
                  color,
                  mode,
                  hue
               ),
               x,
               y,
               width,
               height,
               ColorUtils.argb(255, 255, 255, alpha)
            );
      }

      public static void draw(
         float x,
         float y,
         float width,
         float height,
         float radius,
         int color,
         int mode,
         float hue
      ) {
         draw(
            x,
            y,
            width,
            height,
            radius,
            color,
            mode,
            hue,
            255
         );
      }
   }

   public static class Rounded {
      public static sg.ShaderGuiDrawing.Batch beginBatch(
         float width,
         float height,
         float topLeftRadius,
         float bottomLeftRadius,
         float topRightRadius,
         float bottomRightRadius
      ) {
         return new sg.ShaderGuiDrawing.Batch(
            width,
            height,
            topLeftRadius,
            bottomLeftRadius,
            topRightRadius,
            bottomRightRadius,
            0.0F,
            false
         );
      }

      public static void draw(
         float x,
         float y,
         float width,
         float height,
         float radius,
         int color
      ) {
         draw(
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

      public static void draw(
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
         sg.ShaderRenderers.getInstance()
            .getRoundedFillRenderer()
            .draw(
               new sg.RoundedFillMaterial(topLeftRadius, bottomLeftRadius, topRightRadius, bottomRightRadius),
               x,
               y,
               width,
               height,
               color
            );
      }

      public static sg.ShaderGuiDrawing.Batch beginBatch(float width, float height, float radius) {
         return beginBatch(
            width, height, radius, radius, radius, radius
         );
      }
   }

   public static class RoundedOutline {
      public static void draw(
         float x,
         float y,
         float width,
         float height,
         float topLeftRadius,
         float bottomLeftRadius,
         float topRightRadius,
         float bottomRightRadius,
         int color,
         float lineWidth
      ) {
         sg.ShaderRenderers.getInstance()
            .getRoundedOutlineRenderer()
            .draw(
               new sg.RoundedOutlineMaterial(topLeftRadius, bottomLeftRadius, topRightRadius, bottomRightRadius, lineWidth),
               x,
               y,
               width,
               height,
               color
            );
      }

      public static sg.ShaderGuiDrawing.Batch beginBatch(
         float width,
         float height,
         float topLeftRadius,
         float bottomLeftRadius,
         float topRightRadius,
         float bottomRightRadius,
         float lineWidth
      ) {
         return new sg.ShaderGuiDrawing.Batch(
            width,
            height,
            topLeftRadius,
            bottomLeftRadius,
            topRightRadius,
            bottomRightRadius,
            lineWidth,
            true
         );
      }

      public static void draw(
         float x,
         float y,
         float width,
         float height,
         float radius,
         int color,
         float lineWidth
      ) {
         draw(
            x,
            y,
            width,
            height,
            radius,
            radius,
            radius,
            radius,
            color,
            lineWidth
         );
      }

      public static sg.ShaderGuiDrawing.Batch beginBatch(
         float width, float height, float radius, float lineWidth
      ) {
         return beginBatch(
            width,
            height,
            radius,
            radius,
            radius,
            radius,
            lineWidth
         );
      }
   }

   public static class RoundedPanel {
      public static void draw(
         float x,
         float y,
         float width,
         float height,
         float radius,
         int fillColor,
         int outlineColor,
         float lineWidth
      ) {
         sg.ShaderRenderers.getInstance()
            .getRoundedFillOutlineRenderer()
            .draw(
               new sg.RoundedFillOutlineMaterial(
                  radius,
                  radius,
                  radius,
                  radius,
                  lineWidth,
                  fillColor,
                  outlineColor
               ),
               x,
               y,
               width,
               height,
               fillColor
            );
      }
   }

   public static class RoundedTexture {
      public static void draw(
         int textureId,
         float x,
         float y,
         float width,
         float height,
         float radius,
         int color,
         float u0,
         float v0,
         float u1,
         float v1
      ) {
         if (textureId != 0) {
            sg.ShaderRenderers.getInstance()
               .getRoundedTextureRegionRenderer()
               .draw(
                  new sg.RoundedTextureRegionMaterial(u0, v0, u1, v1, radius),
                  x,
                  y,
                  width,
                  height,
                  color,
                  textureId
               );
         }
      }

      public static void draw(
         int textureId,
         float x,
         float y,
         float width,
         float height,
         float topLeftRadius,
         float bottomLeftRadius,
         float topRightRadius,
         float bottomRightRadius,
         int color,
         float u0,
         float v0,
         float u1,
         float v1
      ) {
         if (textureId != 0) {
            sg.ShaderRenderers.getInstance()
               .getRoundedTextureRegionRenderer()
               .draw(
                  new sg.RoundedTextureRegionMaterial(
                     u0,
                     v0,
                     u1,
                     v1,
                     topLeftRadius,
                     bottomLeftRadius,
                     topRightRadius,
                     bottomRightRadius
                  ),
                  x,
                  y,
                  width,
                  height,
                  color,
                  textureId
               );
         }
      }
   }

   public static class Shadow {
      private static final long PULSE_PERIOD_MILLIS = 2400L;
      private static final float PULSE_TIME_DIVISOR = 2400.0F;

      public static void draw(
         float x,
         float y,
         float width,
         float height,
         float topLeftRadius,
         float bottomLeftRadius,
         float topRightRadius,
         float bottomRightRadius,
         int color,
         float spread,
         float blur,
         float cut,
         float power,
         float pulse
      ) {
         if (!(width <= 0.0F)
            && !(height <= 0.0F)
            && !(spread <= 0.0F)
            && !(blur <= 0.0F)
            && ColorUtils.alpha(color) > 0) {
            float pulseTime = (float)(System.currentTimeMillis() % PULSE_PERIOD_MILLIS) / PULSE_TIME_DIVISOR;
            sg.ShaderRenderers.getInstance()
               .getRoundedGlowRenderer()
               .draw(
                  new sg.RoundedGlowMaterial(
                     topLeftRadius,
                     bottomLeftRadius,
                     topRightRadius,
                     bottomRightRadius,
                     spread,
                     blur,
                     cut,
                     power,
                     pulse,
                     pulseTime
                  ),
                  x - spread,
                  y - spread,
                  width + spread * 2.0F,
                  height + spread * 2.0F,
                  color
               );
         }
      }

      public static void draw(
         float x,
         float y,
         float width,
         float height,
         float radius,
         int color,
         float spread,
         float blur,
         float cut,
         float power,
         float pulse
      ) {
         draw(
            x,
            y,
            width,
            height,
            radius,
            radius,
            radius,
            radius,
            color,
            spread,
            blur,
            cut,
            power,
            pulse
         );
      }
   }

   public static class Silk {
      private static final float PHASE_PERIOD_BASE = 48.0F;
      private static final float MIN_ANIMATION_SPEED = 0.01F;
      private static final float PI = (float) Math.PI;
      private static final float MILLIS_PER_PERIOD_SECOND = 1000.0F;
      private static final float PHASE_TIME_DIVISOR = 1000.0F;

      public static void draw(
         float x,
         float y,
         float width,
         float height,
         int backgroundColor,
         int lineColor,
         float speed,
         float scale,
         float noise,
         float rotation
      ) {
         float periodBase = PHASE_PERIOD_BASE;
         float minimumSpeed = MIN_ANIMATION_SPEED;
         float periodSeconds = periodBase / Math.max(speed, minimumSpeed);
         float pi = PI;
         float phase = (float)(System.currentTimeMillis() % (long)(periodSeconds * MILLIS_PER_PERIOD_SECOND))
            / (periodSeconds * PHASE_TIME_DIVISOR)
            * pi
            * 2.0F;
         sg.ShaderRenderers.getInstance()
            .getSilkRenderer()
            .draw(
               new sg.SilkMaterial(
                  lineColor,
                  speed,
                  scale,
                  noise,
                  rotation,
                  phase
               ),
               x,
               y,
               width,
               height,
               backgroundColor
            );
      }
   }

   public static class SmoothShape {
      private static final float DEFAULT_JOIN_STRENGTH_SENTINEL = -1.0F;

      public static sg.ShaderGuiDrawing.SmoothShape.Part part(
         float x,
         float y,
         float width,
         float height,
         float topRightRadius,
         float bottomRightRadius,
         float topLeftRadius,
         float bottomLeftRadius,
         float joinRadius,
         float joinStrength
      ) {
         return new sg.ShaderGuiDrawing.SmoothShape.Part(
            x,
            y,
            width,
            height,
            topRightRadius,
            bottomRightRadius,
            topLeftRadius,
            bottomLeftRadius,
            joinRadius,
            joinStrength
         );
      }

      public static sg.ShaderGuiDrawing.SmoothShape.Part part(
         float x,
         float y,
         float width,
         float height,
         float radius,
         float joinRadius,
         float joinStrength
      ) {
         return part(
            x,
            y,
            width,
            height,
            radius,
            radius,
            radius,
            radius,
            joinRadius,
            joinStrength
         );
      }

      public static void drawTextured(
         int textureId,
         float x,
         float y,
         float width,
         float height,
         float joinRadius,
         int color,
         float textureColorPower,
         float u0,
         float v0,
         float u1,
         float v1,
         sg.ShaderGuiDrawing.SmoothShape.Part... parts
      ) {
         if (textureId != 0 && parts != null && parts.length != 0) {
            sg.ShaderRenderers.getInstance()
               .getSmoothUnionRenderer()
               .draw(
                  new sg.SmoothUnionMaterial().configure(joinRadius, textureColorPower, parts),
                  x,
                  y,
                  width,
                  height,
                  color,
                  textureId,
                  u0,
                  v0,
                  u1,
                  v1
               );
         }
      }

      public static void draw(
         float x,
         float y,
         float width,
         float height,
         float joinRadius,
         int color,
         sg.ShaderGuiDrawing.SmoothShape.Part... parts
      ) {
         if (parts != null && parts.length != 0) {
            sg.ShaderRenderers.getInstance()
               .getSmoothUnionRenderer()
               .draw(
                  new sg.SmoothUnionMaterial().configure(joinRadius, parts),
                  x,
                  y,
                  width,
                  height,
                  color
               );
         }
      }

      public static sg.ShaderGuiDrawing.SmoothShape.Part part(
         float x, float y, float width, float height, float radius
      ) {
         return part(
            x,
            y,
            width,
            height,
            radius,
            radius,
            radius,
            radius,
            0.0F,
            DEFAULT_JOIN_STRENGTH_SENTINEL
         );
      }

      public static final class Part {
         private final float x;
         private final float y;
         private final float width;
         private final float height;
         private final float topRightRadius;
         private final float bottomRightRadius;
         private final float topLeftRadius;
         private final float bottomLeftRadius;
         private final float joinRadius;
         private final float joinStrength;

         @Generated
         public float topRightRadius() {
            return this.topRightRadius;
         }

         @Generated
         public float bottomLeftRadius() {
            return this.bottomLeftRadius;
         }

         @Generated
         public float joinRadius() {
            return this.joinRadius;
         }

         @Generated
         public float x() {
            return this.x;
         }

         @Generated
         public float topLeftRadius() {
            return this.topLeftRadius;
         }

         @Generated
         public float bottomRightRadius() {
            return this.bottomRightRadius;
         }

         @Generated
         public float y() {
            return this.y;
         }

         @Generated
         public float width() {
            return this.width;
         }

         @Generated
         public float joinStrength() {
            return this.joinStrength;
         }

         @Generated
         public float height() {
            return this.height;
         }

         private Part(
            float x,
            float y,
            float width,
            float height,
            float topRightRadius,
            float bottomRightRadius,
            float topLeftRadius,
            float bottomLeftRadius,
            float joinRadius,
            float joinStrength
         ) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.topRightRadius = topRightRadius;
            this.bottomRightRadius = bottomRightRadius;
            this.topLeftRadius = topLeftRadius;
            this.bottomLeftRadius = bottomLeftRadius;
            this.joinRadius = joinRadius;
            this.joinStrength = joinStrength;
         }
      }
   }

   public static class Texture {
      public static void draw(
         int textureId,
         float x,
         float y,
         float width,
         float height,
         int color,
         float u0,
         float v0,
         float u1,
         float v1
      ) {
         if (textureId != 0) {
            sg.ShaderRenderers.getInstance()
               .getTextureRegionRenderer()
               .draw(
                  new sg.TextureRegionMaterial(u0, v0, u1, v1),
                  x,
                  y,
                  width,
                  height,
                  color,
                  textureId
               );
         }
      }

      public static void draw(
         String textureKey,
         float x,
         float y,
         float width,
         float height,
         int color
      ) {
         draw(
            textureKey,
            x,
            y,
            width,
            height,
            color,
            0.0F,
            0.0F,
            1.0F,
            1.0F
         );
      }

      public static void drawPremultiplied(
         int textureId,
         float x,
         float y,
         float width,
         float height,
         int color,
         float u0,
         float v0,
         float u1,
         float v1
      ) {
         if (textureId != 0) {
            sg.ShaderRenderers.getInstance()
               .getTextureRegionRenderer()
               .drawPremultiplied(
                  new sg.TextureRegionMaterial(u0, v0, u1, v1),
                  x,
                  y,
                  width,
                  height,
                  color,
                  textureId,
                  0.0F,
                  0.0F,
                  1.0F,
                  1.0F
               );
         }
      }

      public static void draw(
         int textureId,
         float x,
         float y,
         float width,
         float height,
         int color
      ) {
         draw(
            textureId,
            x,
            y,
            width,
            height,
            color,
            0.0F,
            0.0F,
            1.0F,
            1.0F
         );
      }

      public static void draw(
         DynamicTexture texture,
         float x,
         float y,
         float width,
         float height,
         int color,
         float u0,
         float v0,
         float u1,
         float v1
      ) {
         if (texture != null) {
            sg.ShaderRenderers.getInstance()
               .getTextureRegionRenderer()
               .draw(
                  new sg.TextureRegionMaterial(u0, v0, u1, v1),
                  x,
                  y,
                  width,
                  height,
                  color,
                  texture
               );
         }
      }

      public static void draw(
         DynamicTexture texture,
         float x,
         float y,
         float width,
         float height,
         int color
      ) {
         draw(
            texture,
            x,
            y,
            width,
            height,
            color,
            0.0F,
            0.0F,
            1.0F,
            1.0F
         );
      }

      public static void draw(
         String textureKey,
         float x,
         float y,
         float width,
         float height,
         int color,
         float u0,
         float v0,
         float u1,
         float v1
      ) {
         DynamicTexture texture = sg.ClientTextureCache.get(textureKey);
         if (texture != null) {
            draw(
               texture,
               x,
               y,
               width,
               height,
               color,
               u0,
               v0,
               u1,
               v1
            );
         }
      }
   }

   public static class Theme {
      private static final float DEFAULT_UNIFORM_RADIUS_BLEND = 0.5F;
      private static final float DEFAULT_CORNER_RADII_BLEND = 0.56F;

      public static void draw(
         float x,
         float y,
         float width,
         float height,
         float topLeftRadius,
         float bottomLeftRadius,
         float topRightRadius,
         float bottomRightRadius,
         float blend,
         int[] colors
      ) {
         if (colors != null && colors.length >= 2) {
            sg.ShaderRenderers.getInstance()
               .getRoundedPaletteGradientRenderer()
               .draw(
                  new sg.RoundedPaletteGradientMaterial(
                     topLeftRadius,
                     bottomLeftRadius,
                     topRightRadius,
                     bottomRightRadius,
                     blend,
                     colors
                  ),
                  x,
                  y,
                  width,
                  height,
                  ColorUtils.argb(255, 255, 255, 255)
               );
         }
      }

      public static void draw(
         float x,
         float y,
         float width,
         float height,
         float topLeftRadius,
         float bottomLeftRadius,
         float topRightRadius,
         float bottomRightRadius,
         int[] colors
      ) {
         float blend = DEFAULT_CORNER_RADII_BLEND;
         draw(
            x,
            y,
            width,
            height,
            topLeftRadius,
            bottomLeftRadius,
            topRightRadius,
            bottomRightRadius,
            blend,
            colors
         );
      }

      public static void draw(
         float x,
         float y,
         float width,
         float height,
         float radius,
         float blend,
         int[] colors
      ) {
         draw(
            x,
            y,
            width,
            height,
            radius,
            radius,
            radius,
            radius,
            blend,
            colors
         );
      }

      public static void draw(
         float x,
         float y,
         float width,
         float height,
         float radius,
         int[] colors
      ) {
         float blend = DEFAULT_UNIFORM_RADIUS_BLEND;
         draw(
            x,
            y,
            width,
            height,
            radius,
            radius,
            radius,
            radius,
            blend,
            colors
         );
      }
   }
}
