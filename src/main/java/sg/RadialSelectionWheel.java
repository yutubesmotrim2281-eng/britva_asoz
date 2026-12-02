package sg;

import britva.client.BritvaClient;
import britva.client.api.MinecraftAccess;
import britva.client.event.Subscribe;
import britva.client.event.impl.MouseButtonEvent;
import britva.client.event.impl.MouseMoveEvent;
import britva.client.event.impl.MouseTurnEvent;
import britva.client.event.impl.RenderEvent;
import britva.client.render.ColorUtils;
import britva.client.render.GuiTransform;
import britva.client.render.font.Fonts;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.function.IntConsumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.CoreShaders;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Matrix3x2f;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;

public final class RadialSelectionWheel implements MinecraftAccess {
   private static sg.RadialSelectionWheel instance;
   private static final float UNUSED_ONE_SIXTY = 160.0F;
   private static final float UNUSED_NINETY_SIX = 96.0F;
   private static final float UNUSED_FOUR = 4.0F;
   private static final float UNUSED_ONE_POINT_SIX = 1.6F;
   private static final float UNUSED_TWO_HUNDRED = 200.0F;
   private static final long UNUSED_THREE_HUNDRED_MILLIS = 300L;
   private static final int UNUSED_SIXTY_FOUR = 64;
   private boolean open;
   private int activationBinding;
   private final List<sg.RadialSelectionWheel.Entry> entries = new ArrayList<>();
   private IntConsumer selectionCallback;
   private final Animation visibilityAnimation;
   private final Animation hoverAnimation;
   private final sg.UiOpacityLayer backgroundLayer;
   private final Deque<sg.RadialSelectionWheel.Trail> cursorTrail;
   private float cursorX;
   private float cursorY;
   private double lastMouseX;
   private double lastMouseY;
   private int selectedIndex;
   private static final long VISIBILITY_DURATION_MILLIS = 200L;
   private static final long HOVER_DURATION_MILLIS = 140L;
   private static final double MOUSE_X_DIVISOR = 2.0;
   private static final double MOUSE_Y_DIVISOR = 2.0;
   private static final float CURSOR_CLAMP_RADIUS = 200.0F;
   private static final float CURSOR_X_CLAMP_RADIUS = 200.0F;
   private static final float CURSOR_Y_CLAMP_RADIUS = 200.0F;
   private static final float DRAW_VISIBILITY_THRESHOLD = 0.001F;
   private static final float LAYER_RESET_THRESHOLD = 0.001F;
   private static final long TRAIL_LIFETIME_MILLIS = 300L;
   private static final float FULL_CIRCLE_DEGREES = 360.0F;
   private static final float INNER_RADIUS = 96.0F;
   private static final float OUTER_RADIUS = 160.0F;
   private static final double SELECT_ANGLE_OFFSET = 90.0;
   private static final double SELECT_ANGLE_NORMALIZATION = 360.0;
   private static final double SELECT_ANGLE_MODULUS = 360.0;
   private static final float REVEAL_SCALE_BASE = 0.9F;
   private static final float REVEAL_SCALE_FACTOR = 0.1F;
   private static final float BACKGROUND_MAX_PROGRESS = 0.998F;
   private static final float OUTER_OUTLINE_WIDTH = 1.6F;
   private static final float INNER_OUTLINE_WIDTH = 1.6F;
   private static final float FIRST_SEPARATOR_RADIAL_INSET = 2.3F;
   private static final float FIRST_SEPARATOR_ANGLE_OFFSET = -90.0F;
   private static final float FIRST_SEPARATOR_WIDTH = 1.6F;
   private static final float SECOND_SEPARATOR_RADIAL_INSET = 2.3F;
   private static final float SECOND_SEPARATOR_ANGLE_OFFSET = -90.0F;
   private static final float SECOND_SEPARATOR_WIDTH = 1.6F;
   private static final float HOVER_HALO_ITEM_SIZE = 26.0F;
   private static final float HOVER_HALO_ITEM_SIZE_FACTOR = 6.0F;
   private static final float HOVER_HALO_HALF_SIZE = 0.5F;
   private static final float HOVER_HALO_PADDING = 8.0F;
   private static final float HOVER_HALO_THRESHOLD = 0.5F;
   private static final float SELECTED_ICON_SIZE = 26.0F;
   private static final float SELECTED_ICON_SIZE_FACTOR = 6.0F;
   private static final float ICON_SIZE = 24.0F;
   private static final float TRAIL_AGE_SCALE_MILLIS = 300.0F;
   private static final float TRAIL_ALPHA_SCALE = 120.0F;
   private static final float TRAIL_RADIUS_BASE = 0.9F;
   private static final float TRAIL_RADIUS_FACTOR = 2.4F;
   private static final float CURSOR_DOT_RADIUS = 3.6F;
   private static final float LABEL_FONT_SIZE = 7.0F;
   private static final float LABEL_Y_PADDING = 14.0F;
   private static final float GAP_ANGLE_OFFSET = -90.0F;
   private static final float ENDER_EYE_X_OFFSET = -0.03F;
   private static final float ENDER_EYE_Y_OFFSET = -0.03F;
   private static final float SUGAR_X_OFFSET = -0.01F;
   private static final float SUGAR_Y_OFFSET = -0.01F;
   private static final float MEMBRANE_X_OFFSET = -0.03F;
   private static final float MEMBRANE_Y_OFFSET = -0.03F;
   private static final float POTION_X_OFFSET = -0.04F;
   private static final float POTION_Y_OFFSET = -0.04F;
   private static final float ITEM_ANGLE_OFFSET = -90.0F;
   private static final float ITEM_SECTOR_CENTER_FACTOR = 0.5F;

   private boolean isBindingDown(int binding) {
      long windowHandle = mc.getWindow().getWindow();
      if (binding >= 0) {
         return InputConstants.isKeyDown(windowHandle, binding);
      }

      int mouseButton = binding + 100;
      return mouseButton >= 0 && mouseButton <= 7
         ? GLFW.glfwGetMouseButton(windowHandle, mouseButton) == 1
         : false;
   }

   public void open(int binding, List<sg.RadialSelectionWheel.Entry> entries, IntConsumer selectionCallback) {
      if (entries != null && entries.size() >= 2) {
         this.activationBinding = binding;
         this.entries.clear();
         this.entries.addAll(entries);
         this.selectionCallback = selectionCallback;
         this.open = true;
         this.cursorX = 0.0F;
         this.cursorY = 0.0F;
         this.selectedIndex = -1;
         this.cursorTrail.clear();
         this.lastMouseX = mc.mouseHandler.xpos();
         this.lastMouseY = mc.mouseHandler.ypos();
         this.visibilityAnimation.snapTo(0.0F);
         this.hoverAnimation.snapTo(0.0F);
      }
   }

   private static int scaledAlpha(int alpha, float opacity) {
      return Math.max(0, Math.min(255, Math.round(alpha * opacity)));
   }

   private void emitTransformedVertex(
      BufferBuilder vertices,
      Matrix4f poseMatrix,
      Matrix3x2f guiMatrix,
      float x,
      float y,
      float[] color
   ) {
      float transformedX = x * guiMatrix.m00()
         + y * guiMatrix.m10()
         + guiMatrix.m20();
      float transformedY = x * guiMatrix.m01()
         + y * guiMatrix.m11()
         + guiMatrix.m21();
      vertices.addVertex(poseMatrix, transformedX, transformedY, 0.0F)
         .setColor(color[0], color[1], color[2], color[3]);
   }

   public static sg.RadialSelectionWheel getInstance() {
      if (instance == null) {
         instance = new sg.RadialSelectionWheel();
      }

      return instance;
   }

   private void drawSectorGaps(
      Matrix4f poseMatrix,
      Matrix3x2f guiMatrix,
      float centerX,
      float centerY,
      float innerRadius,
      float outerRadius,
      float midRadius,
      int sectorCount,
      float sectorAngle,
      float halfGapAngle
   ) {
      float featherAngle = (float)Math.toDegrees(1.0F / midRadius);
      float gapInnerRadius = innerRadius - 2.0F;
      float gapOuterRadius = outerRadius + 2.0F;
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(
         GlStateManager.SourceFactor.ZERO,
         GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
         GlStateManager.SourceFactor.ZERO,
         GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA
      );
      RenderSystem.disableCull();
      RenderSystem.setShader(CoreShaders.POSITION_COLOR);

      for (int sectorIndex = 0; sectorIndex < sectorCount; sectorIndex++) {
         float boundaryAngle = GAP_ANGLE_OFFSET + sectorIndex * sectorAngle;
         this.drawFeatheredWedge(
            poseMatrix,
            guiMatrix,
            centerX,
            centerY,
            gapInnerRadius,
            gapOuterRadius,
            boundaryAngle - halfGapAngle,
            boundaryAngle + halfGapAngle,
            featherAngle
         );
      }

      RenderSystem.defaultBlendFunc();
      RenderSystem.disableBlend();
      RenderSystem.enableCull();
   }

   private static float[] itemPosition(
      float centerX, float centerY, float radius, float sectorAngle, int index
   ) {
      float angleRadians = (float)Math.toRadians(ITEM_ANGLE_OFFSET + (index + ITEM_SECTOR_CENTER_FACTOR) * sectorAngle);
      return new float[]{
         centerX + (float)Math.cos(angleRadians) * radius,
         centerY + (float)Math.sin(angleRadians) * radius
      };
   }

   @Subscribe
   public void onMouseMove(MouseMoveEvent event) {
      if (this.open) {
         this.cursorX = this.cursorX + (float)((event.getMouseX() - this.lastMouseX) / MOUSE_X_DIVISOR);
         this.cursorY = this.cursorY + (float)((event.getMouseY() - this.lastMouseY) / MOUSE_Y_DIVISOR);
         this.lastMouseX = event.getMouseX();
         this.lastMouseY = event.getMouseY();
         float cursorRadius = (float)Math.hypot(this.cursorX, this.cursorY);
         if (cursorRadius > CURSOR_CLAMP_RADIUS) {
            this.cursorX = this.cursorX / cursorRadius * CURSOR_X_CLAMP_RADIUS;
            this.cursorY = this.cursorY / cursorRadius * CURSOR_Y_CLAMP_RADIUS;
         }

         this.cursorTrail.addLast(new sg.RadialSelectionWheel.Trail(this.cursorX, this.cursorY, System.currentTimeMillis()));

         while (this.cursorTrail.size() > 64) {
            this.cursorTrail.removeFirst();
         }
      }
   }

   private static float[] itemIconOffset(ItemStack stack) {
      if (stack.is(Items.ENDER_EYE)) {
         return new float[]{ENDER_EYE_X_OFFSET, ENDER_EYE_Y_OFFSET};
      } else if (stack.is(Items.SUGAR)) {
         return new float[]{SUGAR_X_OFFSET, SUGAR_Y_OFFSET};
      } else if (stack.is(Items.PHANTOM_MEMBRANE)) {
         return new float[]{MEMBRANE_X_OFFSET, MEMBRANE_Y_OFFSET};
      } else {
         return stack.is(Items.SPLASH_POTION) ? new float[]{POTION_X_OFFSET, POTION_Y_OFFSET} : new float[]{0.0F, 0.0F};
      }
   }

   private void drawSeparator(
      sg.RoundedRectMeshBatch fillRenderer,
      float centerX,
      float centerY,
      float innerRadius,
      float outerRadius,
      float angle,
      float thickness,
      int color
   ) {
      GuiTransform.pushTransform(centerX, centerY, 1.0F, angle);
      fillRenderer.add(
         centerX + innerRadius,
         centerY - thickness / 2.0F,
         outerRadius - innerRadius,
         thickness,
         thickness / 2.0F,
         color
      );
      GuiTransform.pop();
   }

   @Subscribe
   public void onMouseTurn(MouseTurnEvent event) {
      if (this.open) {
         if (!this.isBindingDown(this.activationBinding)) {
            this.closeAndSelect();
         } else {
            event.cancel();
         }
      }
   }

   private RadialSelectionWheel() {
      this.visibilityAnimation = new Animation(Easing.CUBIC_OUT, VISIBILITY_DURATION_MILLIS);
      this.hoverAnimation = new Animation(Easing.SINE_IN_OUT, HOVER_DURATION_MILLIS);
      this.backgroundLayer = new sg.UiOpacityLayer();
      this.cursorTrail = new ArrayDeque<>();
      this.selectedIndex = -1;
      BritvaClient.getInstance().getEventBus().register(this);
   }

   private void draw(GuiGraphics graphics, float opacity) {
      graphics.flush();
      long nowMillis = System.currentTimeMillis();

      while (!this.cursorTrail.isEmpty() && nowMillis - this.cursorTrail.peekFirst().time() > TRAIL_LIFETIME_MILLIS) {
         this.cursorTrail.removeFirst();
      }

      float centerX = GuiTransform.getScreenWidth() / 2.0F;
      float centerY = GuiTransform.getScreenHeight() / 2.0F;
      int sectorCount = this.entries.size();
      float sectorAngle = FULL_CIRCLE_DEGREES / sectorCount;
      float innerRadius = INNER_RADIUS;
      float outerRadius = OUTER_RADIUS;
      float midRadius = (innerRadius + outerRadius) / 2.0F;
      float halfGapAngle = (float)Math.toDegrees(2.0F / midRadius);
      float cursorRadius = (float)Math.hypot(this.cursorX, this.cursorY);
      this.selectedIndex = -1;
      if (cursorRadius >= innerRadius) {
         double cursorAngleDegrees = Math.toDegrees(Math.atan2(this.cursorY, this.cursorX));
         double normalizedAngleDegrees = (cursorAngleDegrees + SELECT_ANGLE_OFFSET + SELECT_ANGLE_NORMALIZATION) % SELECT_ANGLE_MODULUS;
         int candidateIndex = (int)Math.floor(normalizedAngleDegrees / sectorAngle) % sectorCount;
         double angleWithinSector = normalizedAngleDegrees - candidateIndex * sectorAngle;
         if (angleWithinSector >= halfGapAngle
            && angleWithinSector <= sectorAngle - halfGapAngle) {
            this.selectedIndex = candidateIndex;
         }
      }

      this.hoverAnimation.animateTo(this.selectedIndex >= 0 ? 1.0F : 0.0F);
      float revealScale = REVEAL_SCALE_BASE + REVEAL_SCALE_FACTOR * opacity;
      graphics.pose().pushPose();
      graphics.pose().last().pose().identity();

      try {
         float backgroundOpacity = Math.min(opacity, BACKGROUND_MAX_PROGRESS);
         if (this.backgroundLayer.begin(backgroundOpacity)) {
            GuiTransform.push();
            GuiTransform.pushScale(centerX, centerY, revealScale);

            try {
               Matrix4f poseMatrix = graphics.pose().last().pose();
               Matrix3x2f guiMatrix = GuiTransform.getMatrix();
               sg.RoundedOutlineMeshBatch backgroundBatch = sg.RoundedOutlineMeshBatch.create();
               backgroundBatch.add(
                  centerX - outerRadius,
                  centerY - outerRadius,
                  outerRadius * 2.0F,
                  outerRadius * 2.0F,
                  outerRadius,
                  ColorUtils.argb(17, 17, 17, 175),
                  outerRadius - innerRadius
               );
               backgroundBatch.flush();
               this.drawSectorGaps(
                  poseMatrix,
                  guiMatrix,
                  centerX,
                  centerY,
                  innerRadius,
                  outerRadius,
                  midRadius,
                  sectorCount,
                  sectorAngle,
                  halfGapAngle
               );
               sg.RoundedOutlineMeshBatch outlineBatch = sg.RoundedOutlineMeshBatch.create();
               outlineBatch.add(
                  centerX - outerRadius,
                  centerY - outerRadius,
                  outerRadius * 2.0F,
                  outerRadius * 2.0F,
                  outerRadius,
                  ColorUtils.argb(BritvaClient.getTheme().accentRed(), BritvaClient.getTheme().accentGreen(), BritvaClient.getTheme().accentBlue(), 170),
                  OUTER_OUTLINE_WIDTH
               );
               outlineBatch.add(
                  centerX - innerRadius,
                  centerY - innerRadius,
                  innerRadius * 2.0F,
                  innerRadius * 2.0F,
                  innerRadius,
                  ColorUtils.argb(BritvaClient.getTheme().accentRed(), BritvaClient.getTheme().accentGreen(), BritvaClient.getTheme().accentBlue(), 120),
                  INNER_OUTLINE_WIDTH
               );
               outlineBatch.flush();
               sg.RoundedRectMeshBatch separatorBatch = sg.RoundedRectMeshBatch.create();
               int separatorColor = ColorUtils.argb(BritvaClient.getTheme().accentRed(), BritvaClient.getTheme().accentGreen(), BritvaClient.getTheme().accentBlue(), 150);

               for (int separatorIndex = 0; separatorIndex < sectorCount; separatorIndex++) {
                  this.drawSeparator(
                     separatorBatch,
                     centerX,
                     centerY,
                     innerRadius,
                     outerRadius - FIRST_SEPARATOR_RADIAL_INSET,
                     FIRST_SEPARATOR_ANGLE_OFFSET + separatorIndex * sectorAngle + halfGapAngle,
                     FIRST_SEPARATOR_WIDTH,
                     separatorColor
                  );
                  this.drawSeparator(
                     separatorBatch,
                     centerX,
                     centerY,
                     innerRadius,
                     outerRadius - SECOND_SEPARATOR_RADIAL_INSET,
                     SECOND_SEPARATOR_ANGLE_OFFSET + (separatorIndex + 1) * sectorAngle - halfGapAngle,
                     SECOND_SEPARATOR_WIDTH,
                     separatorColor
                  );
               }

               separatorBatch.flush();
            } finally {
               GuiTransform.pop();
               GuiTransform.pop();
            }

            this.backgroundLayer.end();
         }

         GuiTransform.push();
         GuiTransform.pushScale(centerX, centerY, revealScale);

         try {
            int foregroundAlpha = scaledAlpha(255, opacity);
            if (this.selectedIndex >= 0) {
               float[] selectedItemPosition = itemPosition(
                  centerX, centerY, midRadius, sectorAngle, this.selectedIndex
               );
               float selectedItemSize = HOVER_HALO_ITEM_SIZE + HOVER_HALO_ITEM_SIZE_FACTOR * this.hoverAnimation.getValue();
               float haloRadius = (selectedItemSize * HOVER_HALO_HALF_SIZE + HOVER_HALO_PADDING) * this.hoverAnimation.getValue();
               if (haloRadius > HOVER_HALO_THRESHOLD) {
                  sg.RoundedRectMeshBatch haloBatch = sg.RoundedRectMeshBatch.create();
                  haloBatch.add(
                     selectedItemPosition[0] - haloRadius,
                     selectedItemPosition[1] - haloRadius,
                     haloRadius * 2.0F,
                     haloRadius * 2.0F,
                     haloRadius,
                     ColorUtils.argb(255, 255, 255, scaledAlpha(40, opacity * this.hoverAnimation.getValue()))
                  );
                  haloBatch.flush();
               }
            }

            for (int entryIndex = 0; entryIndex < sectorCount; entryIndex++) {
               float[] entryPosition = itemPosition(
                  centerX, centerY, midRadius, sectorAngle, entryIndex
               );
               float iconSize = entryIndex == this.selectedIndex ? SELECTED_ICON_SIZE + SELECTED_ICON_SIZE_FACTOR * this.hoverAnimation.getValue() : ICON_SIZE;
               ItemStack iconStack = this.entries.get(entryIndex).icon();
               if (iconStack != null && !iconStack.isEmpty()) {
                  float[] iconOffset = itemIconOffset(iconStack);
                  float iconX = entryPosition[0]
                     - iconSize / 2.0F
                     + iconOffset[0] * iconSize;
                  float iconY = entryPosition[1]
                     - iconSize / 2.0F
                     + iconOffset[1] * iconSize;
                  sg.ShaderGuiDrawing.ItemTexture.draw(
                     graphics,
                     iconStack,
                     iconX,
                     iconY,
                     iconSize,
                     ColorUtils.argb(255, 255, 255, foregroundAlpha)
                  );
               }
            }

            sg.RoundedRectMeshBatch cursorBatch = sg.RoundedRectMeshBatch.create();

            for (sg.RadialSelectionWheel.Trail trailPoint : this.cursorTrail) {
               float trailAge = (float)(nowMillis - trailPoint.time()) / TRAIL_AGE_SCALE_MILLIS;
               if (!(trailAge >= 1.0F)) {
                  float trailProgress = 1.0F - trailAge;
                  int trailAlpha = scaledAlpha(Math.round(TRAIL_ALPHA_SCALE * trailProgress * trailProgress), opacity);
                  float trailRadius = TRAIL_RADIUS_BASE + TRAIL_RADIUS_FACTOR * trailProgress;
                  cursorBatch.add(
                     centerX + trailPoint.x() - trailRadius,
                     centerY + trailPoint.y() - trailRadius,
                     trailRadius * 2.0F,
                     trailRadius * 2.0F,
                     trailRadius,
                     ColorUtils.argb(255, 255, 255, trailAlpha)
                  );
               }
            }

            float cursorDotRadius = CURSOR_DOT_RADIUS;
            cursorBatch.add(
               centerX + this.cursorX - cursorDotRadius,
               centerY + this.cursorY - cursorDotRadius,
               cursorDotRadius * 2.0F,
               cursorDotRadius * 2.0F,
               cursorDotRadius,
               ColorUtils.argb(255, 255, 255, foregroundAlpha)
            );
            cursorBatch.flush();
            if (this.selectedIndex >= 0) {
               Fonts.SUS_MEDIUM
                  .get(LABEL_FONT_SIZE)
                  .drawStringCenteredBoth(
                     this.entries.get(this.selectedIndex).name(),
                     centerX,
                     centerY - outerRadius - LABEL_Y_PADDING,
                     ColorUtils.argb(255, 255, 255, foregroundAlpha)
                  );
            }
         } finally {
            GuiTransform.pop();
            GuiTransform.pop();
         }
      } finally {
         graphics.pose().popPose();
      }
   }

   public boolean isOpen() {
      return this.open;
   }

   private void drawFeatheredWedge(
      Matrix4f poseMatrix,
      Matrix3x2f guiMatrix,
      float centerX,
      float centerY,
      float innerRadius,
      float outerRadius,
      float startAngle,
      float endAngle,
      float featherAngle
   ) {
      float[] wedgeAngles = new float[]{
         startAngle - featherAngle, startAngle, endAngle, endAngle + featherAngle
      };
      float[] wedgeAlphas = new float[]{0.0F, 1.0F, 1.0F, 0.0F};
      Tesselator tesselator = Tesselator.getInstance();
      BufferBuilder vertices = tesselator.begin(VertexFormat.Mode.TRIANGLE_STRIP, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR);

      for (int angleIndex = 0; angleIndex < wedgeAngles.length; angleIndex++) {
         float angleRadians = (float)Math.toRadians(wedgeAngles[angleIndex]);
         float cosine = (float)Math.cos(angleRadians);
         float sine = (float)Math.sin(angleRadians);
         float[] vertexColor = new float[]{1.0F, 1.0F, 1.0F, wedgeAlphas[angleIndex]};
         this.emitTransformedVertex(
            vertices,
            poseMatrix,
            guiMatrix,
            centerX + cosine * innerRadius,
            centerY + sine * innerRadius,
            vertexColor
         );
         this.emitTransformedVertex(
            vertices,
            poseMatrix,
            guiMatrix,
            centerX + cosine * outerRadius,
            centerY + sine * outerRadius,
            vertexColor
         );
      }

      com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(vertices.buildOrThrow());
   }

   @Subscribe
   public void onMouseButton(MouseButtonEvent event) {
      if (this.open) {
         event.cancel();
      }
   }

   @Subscribe
   public void onTopGuiRender(RenderEvent.HudRenderEvent.TopGuiRenderEvent event) {
      if (this.open && !this.isBindingDown(this.activationBinding)) {
         this.closeAndSelect();
      }

      this.visibilityAnimation.animateTo(this.open ? 1.0F : 0.0F);
      float visibilityProgress = this.visibilityAnimation.getValue();
      if (!(visibilityProgress <= DRAW_VISIBILITY_THRESHOLD) && !this.entries.isEmpty()) {
         this.draw(event.getGraphics(), visibilityProgress);
      } else {
         if (visibilityProgress <= LAYER_RESET_THRESHOLD) {
            this.backgroundLayer.release();
         }
      }
   }

   private void closeAndSelect() {
      this.open = false;
      if (this.selectedIndex >= 0 && this.selectedIndex < this.entries.size() && this.selectionCallback != null) {
         this.selectionCallback.accept(this.selectedIndex);
      }
   }

   public record Entry(ItemStack icon, String name) {
   }

   private record Trail(float x, float y, long time) {
   }
}
