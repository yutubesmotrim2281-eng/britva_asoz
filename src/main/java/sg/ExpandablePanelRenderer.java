package sg;

import britva.client.render.ColorUtils;
import britva.client.render.GuiTransform;
import britva.client.render.font.Fonts;
import britva.client.ui.theme.ThemeRenderer;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import org.joml.Matrix3x2f;

public class ExpandablePanelRenderer {
   public static final float UNUSED_ONE = 1.0F;
   public static final float UNUSED_HALF = 0.5F;
   private final ThemeRenderer themeRenderer;
   private final Animation widthAnimation;
   private final Animation headerHeightAnimation;
   private float scale = 1.0F;
   private static final float TEXT_BASELINE_SIZE = 6.0F;
   private static final float ICON_BASELINE_SHIFT = 0.5F;
   private static final float ICON_BASELINE_SIZE = 6.0F;
   private static final float FONT_SIZE = 6.0F;
   private static final float MIN_INNER_HEIGHT = 0.5F;
   private static final float BATCH_PANEL_ALPHA = 255.0F;
   private static final float BATCH_PANEL_STYLE_ALPHA_REDUCTION = 66.0F;
   private static final float PANEL_ALPHA = 255.0F;
   private static final float PANEL_STYLE_ALPHA_REDUCTION = 66.0F;
   private static final float MIN_REVEAL_PROGRESS = 0.02F;

   private sg.ExpandablePanelRenderer.Frame layoutFrame(
      float x,
      float y,
      float width,
      float height,
      sg.ExpandablePanelRenderer.Config config,
      float headerHeight
   ) {
      float panelScale = this.scale;
      float headerGap = config.headerGap() * panelScale;
      float innerGap = config.innerGap() * panelScale;
      float innerSide = config.innerSide() * panelScale;
      float innerPad = config.innerPad() * panelScale;
      float headerX = x + headerGap;
      float headerY = y + headerGap;
      float headerWidth = width - headerGap * 2.0F;
      float headerCenterY = headerY + headerHeight / 2.0F;
      float innerX = x + innerGap;
      float innerY = headerY + headerHeight + innerGap;
      float innerWidth = width - innerGap * 2.0F;
      float innerHeight = height - headerHeight - headerGap - innerGap * 2.0F;
      float itemX = x + innerGap + innerSide;
      float itemY = innerY + innerPad;
      float itemWidth = width - (innerGap + innerSide) * 2.0F;
      return new sg.ExpandablePanelRenderer.Frame(
         config,
         x,
         y,
         width,
         height,
         headerHeight,
         headerX,
         headerY,
         headerWidth,
         headerCenterY,
         innerX,
         innerY,
         innerWidth,
         itemX,
         itemY,
         itemWidth,
         innerHeight
      );
   }

   public void accumulateItemHeights(
      float[] summedReveal,
      float[] precedingRevealSum,
      float[] lastReveal,
      int[] itemCount,
      float itemReveal
   ) {
      summedReveal[0] += itemReveal;
      if (itemCount[0] > 0) {
         precedingRevealSum[0] += lastReveal[0];
      }

      lastReveal[0] = itemReveal;
      itemCount[0]++;
   }

   public float widthWithInnerPadding(sg.ExpandablePanelRenderer.Config config, float contentWidth) {
      float panelScale = this.scale;
      return (config.innerGap() * panelScale + config.innerSide() * panelScale) * 2.0F
         + contentWidth;
   }

   public float scale() {
      return this.scale;
   }

   public void drawPanelBoxes(float radius, Consumer<sg.ExpandablePanelRenderer.Boxes> boxes) {
      boxes.accept(
         (x, y, width, height) -> this.themeRenderer
            .drawMaterialPanel(x, y, width, height, radius, 1.0F)
      );
      int fillColor = ColorUtils.argb(12, 12, 12, (int)(BATCH_PANEL_ALPHA - BATCH_PANEL_STYLE_ALPHA_REDUCTION * this.themeRenderer.materialStyleProgress()));
      int outlineColor = ColorUtils.argb(255, 255, 255, 5);
      sg.RoundedRectBatch.drawFill(
         radius,
         fillRects -> boxes.accept(
            (x, y, width, height) -> fillRects.drawRect(
               x, y, width, height, fillColor
            )
         )
      );
      sg.RoundedRectBatch.drawOutline(
         radius,
         1.0F,
         outlineRects -> boxes.accept(
            (x, y, width, height) -> outlineRects.drawRect(
               x, y, width, height, outlineColor
            )
         )
      );
   }

   public static float iconBaseline(float centerY, float fontSize) {
      return centerY + ICON_BASELINE_SHIFT * (fontSize / ICON_BASELINE_SIZE);
   }

   public void drawInnerPanel(
      float x, float y, float width, float height, float radius
   ) {
      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y,
         width,
         height,
         radius,
         ColorUtils.argb(255, 255, 255, 3)
      );
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         x,
         y,
         width,
         height,
         radius,
         ColorUtils.argb(255, 255, 255, 5),
         1.0F
      );
   }

   private void setScreenScissor(float left, float top, float right, float bottom) {
      Window window = Minecraft.getInstance().getWindow();
      float guiScale = (float)window.getGuiScale();
      int scissorX = (int)Math.floor(left * guiScale);
      int scissorY = (int)Math.floor(window.getHeight() - bottom * guiScale);
      int scissorWidth = (int)Math.ceil(right * guiScale) - scissorX;
      int scissorHeight = (int)Math.ceil(bottom * guiScale)
         - (int)Math.floor(top * guiScale);
      RenderSystem.enableScissor(
         scissorX, scissorY, Math.max(0, scissorWidth), Math.max(0, scissorHeight)
      );
   }

   public static float textBaseline(float centerY, float fontSize) {
      return centerY + 1.0F * (fontSize / TEXT_BASELINE_SIZE);
   }

   public float headerWidth(sg.ExpandablePanelRenderer.Config config, String title, String icon) {
      float panelScale = this.scale;
      return Math.max(
         config.minW() * panelScale,
         config.headerPad() * panelScale * 2.0F
            + Fonts.SUS_MEDIUM.get(this.fontSize()).stringWidth(title)
            + config.gap() * panelScale
            + Fonts.ICONS_NEW.get(this.fontSize()).stringWidth(icon)
            + config.headerGap() * panelScale * 2.0F
      );
   }

   public void clipInnerFrame(sg.ExpandablePanelRenderer.Frame frame) {
      this.clipTransformedRect(frame.innerX(), frame.innerY(), frame.innerW(), frame.innerH());
   }

   private float transformX(Matrix3x2f matrix, float x, float y) {
      return x * matrix.m00() + y * matrix.m10() + matrix.m20();
   }

   public ExpandablePanelRenderer(ThemeRenderer themeRenderer) {
      int animationDurationMillis = 220;
      this.themeRenderer = themeRenderer;
      this.widthAnimation = new Animation(Easing.CUBIC_OUT, animationDurationMillis);
      this.headerHeightAnimation = new Animation(Easing.CUBIC_OUT, animationDurationMillis);
   }

   public void clearScissor() {
      RenderSystem.disableScissor();
   }

   public void drawInnerPanelBoxes(float radius, Consumer<sg.ExpandablePanelRenderer.Boxes> boxes) {
      int fillColor = ColorUtils.argb(255, 255, 255, 3);
      int outlineColor = ColorUtils.argb(255, 255, 255, 5);
      sg.RoundedRectBatch.drawFill(
         radius,
         fillRects -> boxes.accept(
            (x, y, width, height) -> fillRects.drawRect(
               x, y, width, height, fillColor
            )
         )
      );
      sg.RoundedRectBatch.drawOutline(
         radius,
         1.0F,
         outlineRects -> boxes.accept(
            (x, y, width, height) -> outlineRects.drawRect(
               x, y, width, height, outlineColor
            )
         )
      );
   }

   private float transformY(Matrix3x2f matrix, float x, float y) {
      return x * matrix.m01() + y * matrix.m11() + matrix.m21();
   }

   public void clipTransformedRect(float x, float y, float width, float height) {
      Matrix3x2f transform = GuiTransform.getMatrix();
      float topLeftX = this.transformX(transform, x, y);
      float topLeftY = this.transformY(transform, x, y);
      float topRightX = this.transformX(transform, x + width, y);
      float topRightY = this.transformY(transform, x + width, y);
      float bottomRightX = this.transformX(
         transform, x + width, y + height
      );
      float bottomRightY = this.transformY(
         transform, x + width, y + height
      );
      float bottomLeftX = this.transformX(transform, x, y + height);
      float bottomLeftY = this.transformY(transform, x, y + height);
      if (!GuiTransform.isActive()) {
         topLeftX = x;
         topLeftY = y;
         topRightX = x + width;
         topRightY = y;
         bottomRightX = x + width;
         bottomRightY = y + height;
         bottomLeftX = x;
         bottomLeftY = y + height;
      }

      this.setScreenScissor(
         Math.min(Math.min(topLeftX, topRightX), Math.min(bottomRightX, bottomLeftX)),
         Math.min(Math.min(topLeftY, topRightY), Math.min(bottomRightY, bottomLeftY)),
         Math.max(Math.max(topLeftX, topRightX), Math.max(bottomRightX, bottomLeftX)),
         Math.max(Math.max(topLeftY, topRightY), Math.max(bottomRightY, bottomLeftY))
      );
   }

   public void drawPanel(
      float x, float y, float width, float height, float radius
   ) {
      this.themeRenderer.drawMaterialPanel(x, y, width, height, radius, 1.0F);
      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y,
         width,
         height,
         radius,
         ColorUtils.argb(12, 12, 12, (int)(PANEL_ALPHA - PANEL_STYLE_ALPHA_REDUCTION * this.themeRenderer.materialStyleProgress()))
      );
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         x,
         y,
         width,
         height,
         radius,
         ColorUtils.argb(255, 255, 255, 5),
         1.0F
      );
   }

   public float revealProgress(Animation animation, boolean visible, sg.ExpandablePanelRenderer.Config config) {
      float minimumRevealProgress = MIN_REVEAL_PROGRESS;
      float revealProgress = animation.getValue();
      return visible && revealProgress <= config.showAt() ? minimumRevealProgress : revealProgress;
   }

   public sg.ExpandablePanelRenderer setScale(float scale) {
      this.scale = scale;
      return this;
   }

   public void drawFrame(sg.ExpandablePanelRenderer.Frame frame, String title, String icon) {
      this.drawPanel(
         frame.x(),
         frame.y(),
         frame.w(),
         frame.h(),
         frame.cfg().rad() * this.scale
      );
      Fonts.SUS_MEDIUM
         .get(this.fontSize())
         .drawStringVerticallyCentered(
            title,
            frame.headerX() + frame.cfg().headerPad() * this.scale,
            textBaseline(frame.headerCy(), this.fontSize()),
            this.themeRenderer.white(255)
         );
      Fonts.ICONS_NEW
         .get(this.fontSize())
         .drawStringVerticallyCentered(
            icon,
            frame.headerX()
               + frame.headerW()
               - frame.cfg().headerPad() * this.scale
               - Fonts.ICONS_NEW.get(this.fontSize()).stringWidth(icon),
            iconBaseline(frame.headerCy(), this.fontSize()),
            this.themeRenderer.accentColor(255)
         );
      if (!(frame.innerH() <= MIN_INNER_HEIGHT)) {
         this.drawInnerPanel(
            frame.innerX(),
            frame.innerY(),
            frame.innerW(),
            frame.innerH(),
            frame.cfg().innerRad() * this.scale
         );
      }
   }

   private float fontSize() {
      return FONT_SIZE * this.scale;
   }

   public sg.ExpandablePanelRenderer.Frame animateFrame(
      sg.HudDragState dragState,
      sg.ExpandablePanelRenderer.Config config,
      float targetWidth,
      int itemCount,
      float summedReveal,
      float extraHeight
   ) {
      float panelScale = this.scale;
      float innerRevealProgress = Math.min(1.0F, summedReveal);
      float targetHeaderHeight = itemCount == 0
         ? config.headerOffH() * panelScale
         : config.headerOnH() * panelScale;
      if (this.headerHeightAnimation.getValue() == 0.0F) {
         this.headerHeightAnimation.snapTo(targetHeaderHeight);
      }

      this.headerHeightAnimation.animateTo(targetHeaderHeight);
      float headerHeight = this.headerHeightAnimation.getValue();
      float headerTotalHeight = config.headerGap() * panelScale * 2.0F + headerHeight;
      float contentHeight = config.innerPad() * panelScale * 2.0F
         + summedReveal * (config.itemH() * panelScale)
         + extraHeight;
      float panelHeight = headerTotalHeight
         + (
               config.innerGap() * panelScale * 2.0F
                  + contentHeight
                  - config.headerGap() * panelScale
            )
            * innerRevealProgress;
      if (this.widthAnimation.getValue() == 0.0F) {
         this.widthAnimation.snapTo(targetWidth);
      }

      this.widthAnimation.animateTo(targetWidth);
      float panelWidth = this.widthAnimation.getValue();
      dragState.resize(panelWidth, panelHeight);
      return this.layoutFrame(
         dragState.getRenderX(),
         dragState.getRenderY(),
         panelWidth,
         panelHeight,
         config,
         headerHeight
      );
   }

   public interface Boxes {
      void addRectangle(float x, float y, float width, float height);
   }

   public record Config(
      float rad,
      float innerRad,
      float minW,
      float headerOffH,
      float headerOnH,
      float headerPad,
      float headerGap,
      float innerGap,
      float innerSide,
      float innerPad,
      float itemH,
      float itemGap,
      float gap,
      float infoGap,
      float showAt
   ) {
   }

   public record Frame(
      sg.ExpandablePanelRenderer.Config cfg,
      float x,
      float y,
      float w,
      float h,
      float headerH,
      float headerX,
      float headerY,
      float headerW,
      float headerCy,
      float innerX,
      float innerY,
      float innerW,
      float itemX,
      float itemY,
      float itemW,
      float innerH
   ) {
   }
}
