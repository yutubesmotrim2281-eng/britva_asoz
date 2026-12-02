package britva.client.module.impl.hud;

import britva.client.module.api.Category;
import britva.client.module.api.HudElementModule;
import britva.client.render.ColorUtils;
import britva.client.render.font.Fonts;
import britva.client.ui.theme.ThemeRenderer;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import java.util.ArrayDeque;
import java.util.List;
import sg.HudUpdate;
import sg.UiContourGeometry;
import sg.HudWidgetContextMenu;
import sg.HudDragState;
import sg.KeystrokesHudRenderer;
import sg.UiRenderBackend;
import sg.ShaderGuiDrawing;

public class Keystrokes extends HudElementModule {
   private final ThemeRenderer themeRenderer = new ThemeRenderer();
   private final Animation forwardAnimation = this.createKeyAnimation();
   private final Animation leftAnimation = this.createKeyAnimation();
   private final Animation backAnimation = this.createKeyAnimation();
   private final Animation rightAnimation = this.createKeyAnimation();
   private static final float жЦ = 25.0F;
   private static final float жъ = 3.0F;
   private static final float жя = 4.0F;
   private static final float жЭ = 4.0F;
   private static final float жД = 9.0F;
   private static final float ж弟 = 1.0F;
   private static final int IDLE_FILL_COLOR = ColorUtils.argb(255, 255, 255, 3);
   private static final int PRESSED_FILL_COLOR = ColorUtils.argb(255, 255, 255, 255);
   private static final int IDLE_OUTLINE_COLOR = ColorUtils.argb(255, 255, 255, 5);
   private static final int PRESSED_OUTLINE_COLOR = ColorUtils.argb(255, 255, 255, 20);
   private static final int IDLE_TEXT_COLOR = ColorUtils.argb(200, 200, 200, 255);
   private static final int PRESSED_TEXT_COLOR = ColorUtils.argb(12, 12, 12, 255);
   private sg.ShaderGuiDrawing.SmoothShape.Part topShapePart;
   private sg.ShaderGuiDrawing.SmoothShape.Part bottomShapePart;
   private float cachedShapeScale;
   private final sg.KeystrokesHudRenderer backendRenderer;
   private final boolean[] keyStates;
   private final float[] renderedSize;
   private final ArrayDeque<Long> attackClickTimes;
   private final ArrayDeque<Long> useClickTimes;
   private boolean previousAttackDown;
   private boolean previousUseDown;
   private static final String MODULE_NAME = "Keystrokes";
   private static final float INITIAL_X = 864.0F;
   private static final float INITIAL_Y = 383.0F;
   private static final float INITIAL_WIDTH = 82.0F;
   private static final float INITIAL_HEIGHT = 55.0F;
   private static final float INITIAL_SHAPE_SCALE = -1.0F;
   private static final float SHAPE_KEY_SIZE = 25.0F;
   private static final float SHAPE_KEY_GAP = 3.0F;
   private static final float SHAPE_PADDING = 4.0F;
   private static final float SHAPE_RADIUS = 4.0F;
   private static final float SHAPE_SMOOTHNESS = 9.0F;
   private static final float SHAPE_WIDTH = 89.0F;
   private static final float RENDER_KEY_SIZE = 25.0F;
   private static final float RENDER_KEY_GAP = 3.0F;
   private static final float RENDER_PADDING = 4.0F;
   private static final float RENDER_RADIUS = 4.0F;
   private static final float RENDER_SMOOTHNESS = 9.0F;
   private static final float RENDER_WIDTH = 89.0F;
   private static final float RENDER_HEIGHT = 61.0F;
   private static final float MIN_MATERIAL_PROGRESS = 0.01F;
   private static final float BLUR_ALPHA_SCALE = 255.0F;
   private static final float FILL_ALPHA_SCALE = 255.0F;
   private static final float MATERIAL_ALPHA_REDUCTION = 66.0F;
   private static final float OUTLINE_THICKNESS = 0.5F;
   private static final String FORWARD_LABEL = "W";
   private static final String LEFT_LABEL = "A";
   private static final String BACK_LABEL = "S";
   private static final String RIGHT_LABEL = "D";
   private static final float FONT_SIZE = 6.0F;
   private static final long KEY_ANIMATION_DURATION_MILLIS = 220L;
   private static final long ATTACK_CPS_WINDOW_MILLIS = 1000L;
   private static final long USE_CPS_WINDOW_MILLIS = 1000L;
   private static final String MOUSE_OPTION_KEY = "mouse";
   private static final String SPACE_OPTION_KEY = "space";
   private static final String MOUSE_OPTION_LABEL = "Кнопки мыши и CPS";
   private static final String MOUSE_OPTION_ID = "mouse";
   private static final String SPACE_OPTION_LABEL = "Пробел";
   private static final String SPACE_OPTION_ID = "space";

   @Override
   public List<sg.HudWidgetContextMenu.Option> createSettingsOptions() {
      return List.of(this.createBooleanOption(MOUSE_OPTION_LABEL, MOUSE_OPTION_ID, false), this.createBooleanOption(SPACE_OPTION_LABEL, SPACE_OPTION_ID, false));
   }

   private int interpolateColor(int idleColor, int pressedColor, float progress) {
      return ColorUtils.argb(
         Math.round(
            ColorUtils.red(idleColor) + (ColorUtils.red(pressedColor) - ColorUtils.red(idleColor)) * progress
         ),
         Math.round(
            ColorUtils.green(idleColor)
               + (ColorUtils.green(pressedColor) - ColorUtils.green(idleColor)) * progress
         ),
         Math.round(
            ColorUtils.blue(idleColor)
               + (ColorUtils.blue(pressedColor) - ColorUtils.blue(idleColor)) * progress
         ),
         Math.round(
            ColorUtils.alpha(idleColor)
               + (ColorUtils.alpha(pressedColor) - ColorUtils.alpha(idleColor)) * progress
         )
      );
   }

   private void renderKeyLabel(
      String label,
      float x,
      float y,
      float size,
      float scale,
      float progress
   ) {
      int textColor = this.interpolateColor(IDLE_TEXT_COLOR, PRESSED_TEXT_COLOR, progress);
      Fonts.SUS_MEDIUM
         .get(FONT_SIZE * scale)
         .drawStringCenteredBoth(
            label,
            x + size / 2.0F,
            y + size / 2.0F,
            textColor
         );
   }

   @Override
   public int getIconCode() {
      return 72;
   }

   private Animation createKeyAnimation() {
      return new Animation(Easing.CUBIC_OUT, KEY_ANIMATION_DURATION_MILLIS);
   }

   private float roundPixel(float value) {
      return Math.round(value);
   }

   private float keyProgress(Animation animation, boolean pressed) {
      animation.animateTo(pressed ? 1.0F : 0.0F);
      return animation.getValue();
   }

   @Override
   public void appendOutlineContour(
      sg.UiContourGeometry contour,
      float x,
      float y,
      float width,
      float height,
      float scale
   ) {
      this.backendRenderer.appendContour(contour, x, y, scale);
   }

   public Keystrokes() {
      super(MODULE_NAME, Category.Render, -1, INITIAL_X, INITIAL_Y, INITIAL_WIDTH, INITIAL_HEIGHT);
      this.cachedShapeScale = INITIAL_SHAPE_SCALE;
      this.backendRenderer = new sg.KeystrokesHudRenderer();
      this.keyStates = new boolean[7];
      this.renderedSize = new float[2];
      this.attackClickTimes = new ArrayDeque<>();
      this.useClickTimes = new ArrayDeque<>();
   }

   private void ensureShapeParts(float scale) {
      if (this.topShapePart == null || this.cachedShapeScale != scale) {
         this.cachedShapeScale = scale;
         float keySize = SHAPE_KEY_SIZE * scale;
         float keyGap = SHAPE_KEY_GAP * scale;
         float padding = SHAPE_PADDING * scale;
         float radius = SHAPE_RADIUS * scale;
         float smoothness = SHAPE_SMOOTHNESS * scale;
         float width = Math.round(SHAPE_WIDTH * scale);
         float forwardX = padding + keySize + keyGap;
         float lowerY = padding + keySize + keyGap;
         this.topShapePart = sg.ShaderGuiDrawing.SmoothShape.part(
            forwardX - padding,
            0.0F,
            keySize + padding * 2.0F,
            keySize + keyGap + padding,
            radius + padding,
            smoothness,
            1.0F
         );
         this.bottomShapePart = sg.ShaderGuiDrawing.SmoothShape.part(
            0.0F,
            lowerY - padding,
            width,
            keySize + padding * 2.0F,
            radius + padding,
            smoothness,
            1.0F
         );
      }
   }

   @Override
   public void render(sg.UiRenderBackend backend) {
      sg.HudDragState dragState = this.getDragState();
      this.keyStates[0] = mc.options.keyUp.isDown();
      this.keyStates[1] = mc.options.keyLeft.isDown();
      this.keyStates[2] = mc.options.keyDown.isDown();
      this.keyStates[3] = mc.options.keyRight.isDown();
      this.keyStates[4] = mc.options.keyAttack.isDown();
      this.keyStates[5] = mc.options.keyUse.isDown();
      this.keyStates[6] = mc.options.keyJump.isDown();
      long nowMillis = System.currentTimeMillis();
      if (this.keyStates[4] && !this.previousAttackDown) {
         this.attackClickTimes.addLast(nowMillis);
      }

      if (this.keyStates[5] && !this.previousUseDown) {
         this.useClickTimes.addLast(nowMillis);
      }

      this.previousAttackDown = this.keyStates[4];
      this.previousUseDown = this.keyStates[5];

      while (!this.attackClickTimes.isEmpty() && nowMillis - this.attackClickTimes.peekFirst() > ATTACK_CPS_WINDOW_MILLIS) {
         this.attackClickTimes.pollFirst();
      }

      while (!this.useClickTimes.isEmpty() && nowMillis - this.useClickTimes.peekFirst() > USE_CPS_WINDOW_MILLIS) {
         this.useClickTimes.pollFirst();
      }

      this.backendRenderer
         .render(
            backend,
            dragState.getRenderX(),
            dragState.getRenderY(),
            new sg.KeystrokesHudRenderer.Data(this.keyStates, this.getBooleanPreference(MOUSE_OPTION_KEY, false), this.getBooleanPreference(SPACE_OPTION_KEY, false), this.attackClickTimes.size(), this.useClickTimes.size()),
            this.renderedSize
         );
      dragState.resize(this.renderedSize[0], this.renderedSize[1]);
   }

   @sg.HudUpdate
   @Override
   public void renderImmediate() {
      float scale = this.getImmediateRenderScale();
      float keySize = RENDER_KEY_SIZE * scale;
      float keyGap = RENDER_KEY_GAP * scale;
      float padding = RENDER_PADDING * scale;
      float radius = RENDER_RADIUS * scale;
      float smoothness = RENDER_SMOOTHNESS * scale;
      float width = Math.round(RENDER_WIDTH * scale);
      float height = Math.round(RENDER_HEIGHT * scale);
      float forwardX = padding + keySize + keyGap;
      float topY = padding;
      float lowerY = padding + keySize + keyGap;
      sg.HudDragState dragState = this.getDragState();
      float x = dragState.getRenderX();
      float y = dragState.getRenderY();
      this.ensureShapeParts(scale);
      dragState.resize(width, height);
      this.themeRenderer.updateMaterialStyle(1.0F);
      float materialProgress = this.themeRenderer.materialStyleProgress();
      if (materialProgress > MIN_MATERIAL_PROGRESS) {
         this.themeRenderer
            .materialRenderer()
            .drawSmoothShapeBlur(
               x,
               y,
               width,
               height,
               smoothness,
               ColorUtils.argb(25, 25, 25, Math.round(BLUR_ALPHA_SCALE * materialProgress)),
               1.0F,
               this.topShapePart,
               this.bottomShapePart
            );
      }

      sg.ShaderGuiDrawing.SmoothShape.draw(
         x,
         y,
         width,
         height,
         smoothness,
         ColorUtils.argb(12, 12, 12, (int)(FILL_ALPHA_SCALE - MATERIAL_ALPHA_REDUCTION * materialProgress)),
         this.topShapePart,
         this.bottomShapePart
      );
      float forwardProgress = this.keyProgress(this.forwardAnimation, mc.options.keyUp.isDown());
      float leftProgress = this.keyProgress(this.leftAnimation, mc.options.keyLeft.isDown());
      float backProgress = this.keyProgress(this.backAnimation, mc.options.keyDown.isDown());
      float rightProgress = this.keyProgress(this.rightAnimation, mc.options.keyRight.isDown());
      float forwardRenderX = x + forwardX;
      float forwardRenderY = y + topY;
      float leftRenderX = x + padding;
      float leftRenderY = y + lowerY;
      float backRenderX = x + padding + keySize + keyGap;
      float backRenderY = y + lowerY;
      float rightRenderX = x
         + padding
         + (keySize + keyGap) * 2.0F;
      float rightRenderY = y + lowerY;
      sg.ShaderGuiDrawing.Batch fillBatch = sg.ShaderGuiDrawing.Rounded.beginBatch(
         keySize, keySize, radius
      );
      sg.ShaderGuiDrawing.Batch outlineBatch = sg.ShaderGuiDrawing.RoundedOutline.beginBatch(
         keySize, keySize, radius, OUTLINE_THICKNESS * scale
      );
      fillBatch.add(forwardRenderX, forwardRenderY, this.interpolateColor(IDLE_FILL_COLOR, PRESSED_FILL_COLOR, forwardProgress));
      fillBatch.add(leftRenderX, leftRenderY, this.interpolateColor(IDLE_FILL_COLOR, PRESSED_FILL_COLOR, leftProgress));
      fillBatch.add(backRenderX, backRenderY, this.interpolateColor(IDLE_FILL_COLOR, PRESSED_FILL_COLOR, backProgress));
      fillBatch.add(rightRenderX, rightRenderY, this.interpolateColor(IDLE_FILL_COLOR, PRESSED_FILL_COLOR, rightProgress));
      outlineBatch.add(forwardRenderX, forwardRenderY, this.interpolateColor(IDLE_OUTLINE_COLOR, PRESSED_OUTLINE_COLOR, forwardProgress));
      outlineBatch.add(leftRenderX, leftRenderY, this.interpolateColor(IDLE_OUTLINE_COLOR, PRESSED_OUTLINE_COLOR, leftProgress));
      outlineBatch.add(backRenderX, backRenderY, this.interpolateColor(IDLE_OUTLINE_COLOR, PRESSED_OUTLINE_COLOR, backProgress));
      outlineBatch.add(rightRenderX, rightRenderY, this.interpolateColor(IDLE_OUTLINE_COLOR, PRESSED_OUTLINE_COLOR, rightProgress));
      fillBatch.flush();
      outlineBatch.flush();
      this.renderKeyLabel(
         FORWARD_LABEL, forwardRenderX, forwardRenderY, keySize, scale, forwardProgress
      );
      this.renderKeyLabel(
         LEFT_LABEL, leftRenderX, leftRenderY, keySize, scale, leftProgress
      );
      this.renderKeyLabel(
         BACK_LABEL, backRenderX, backRenderY, keySize, scale, backProgress
      );
      this.renderKeyLabel(
         RIGHT_LABEL, rightRenderX, rightRenderY, keySize, scale, rightProgress
      );
   }

   @Override
   public boolean containsPoint(float x, float y, float scale) {
      sg.HudDragState dragState = this.getDragState();
      return this.backendRenderer
         .containsPoint(
            dragState.getRenderX(),
            dragState.getRenderY(),
            scale,
            x,
            y
         );
   }
}
