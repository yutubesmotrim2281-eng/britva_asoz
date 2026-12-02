package sg;

import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import lombok.Generated;
import net.minecraft.util.Mth;

public final class AnimatedScrollbar {
   private final Animation scrollAnimation;
   private float targetScroll;
   private float grabOffset;
   private boolean dragging;
   private static final long SCROLL_ANIMATION_DURATION_MS = 180L;
   private static final float WHEEL_SCROLL_STEP = 18.0F;
   private static final float CLICK_MIN_SCROLL = 0.01F;
   private static final float RENDER_MIN_SCROLL = 0.01F;
   private static final float MIN_THUMB_WIDTH_MULTIPLIER = 4.0F;
   private static final float THUMB_POSITION_MIN_SCROLL = 0.01F;

   private void updateScrollFromMouse(
      float viewY, float viewHeight, float barWidth, float mouseThumbY, float maxScroll
   ) {
      float thumbHeight = this.getThumbHeight(viewHeight, barWidth, maxScroll);
      float thumbTravel = Math.max(1.0F, viewHeight - thumbHeight);
      this.targetScroll = Mth.clamp((mouseThumbY - viewY) / thumbTravel * maxScroll, 0.0F, maxScroll);
      this.scrollAnimation.snapTo(this.targetScroll);
   }

   public boolean mouseScrolled(
      sg.ClickGuiLayout layout,
      float mouseX,
      float mouseY,
      double scrollAmount,
      float viewX,
      float viewY,
      float viewWidth,
      float viewHeight,
      float maxScroll
   ) {
      if (!layout.contains(
         mouseX, mouseY, viewX, viewY, viewWidth, viewHeight
      )) {
         return false;
      }

      this.targetScroll = Mth.clamp(this.targetScroll - (float)scrollAmount * WHEEL_SCROLL_STEP, 0.0F, maxScroll);
      return true;
   }

   public void render(
      float viewY,
      float viewHeight,
      float barX,
      float barWidth,
      float maxScroll,
      int trackColor,
      int thumbColor
   ) {
      if (!(maxScroll <= RENDER_MIN_SCROLL)) {
         sg.ShaderGuiDrawing.Rounded.draw(
            barX,
            viewY,
            barWidth,
            viewHeight,
            barWidth / 2.0F,
            trackColor
         );
         sg.ShaderGuiDrawing.Rounded.draw(
            barX,
            this.getThumbY(viewY, viewHeight, barWidth, maxScroll),
            barWidth,
            this.getThumbHeight(viewHeight, barWidth, maxScroll),
            barWidth / 2.0F,
            thumbColor
         );
      }
   }

   public AnimatedScrollbar() {
      this.scrollAnimation = new Animation(Easing.SINE_IN_OUT, SCROLL_ANIMATION_DURATION_MS);
   }

   @Generated
   public float getGrabOffset() {
      return this.grabOffset;
   }

   public void reset() {
      this.targetScroll = 0.0F;
      this.scrollAnimation.snapTo(0.0F);
      this.dragging = false;
   }

   public boolean mouseDragged(
      float viewY, float viewHeight, float barWidth, float mouseY, float maxScroll
   ) {
      if (!this.dragging) {
         return false;
      }

      this.updateScrollFromMouse(viewY, viewHeight, barWidth, mouseY - this.grabOffset, maxScroll);
      return true;
   }

   @Generated
   public Animation getAnimation() {
      return this.scrollAnimation;
   }

   @Generated
   public boolean isDragging() {
      return this.dragging;
   }

   public void update(float maxScroll) {
      this.targetScroll = Mth.clamp(this.targetScroll, 0.0F, maxScroll);
      this.scrollAnimation.animateTo(this.targetScroll);
   }

   public boolean mouseClicked(
      sg.ClickGuiLayout layout,
      float mouseX,
      float mouseY,
      float viewY,
      float viewHeight,
      float barX,
      float barWidth,
      float hitPadding,
      float maxScroll
   ) {
      if (maxScroll <= CLICK_MIN_SCROLL) {
         return false;
      }

      if (!layout.contains(
         mouseX,
         mouseY,
         barX - hitPadding,
         viewY,
         barWidth + hitPadding * 2.0F,
         viewHeight
      )) {
         return false;
      }

      float thumbY = this.getThumbY(viewY, viewHeight, barWidth, maxScroll);
      float thumbHeight = this.getThumbHeight(viewHeight, barWidth, maxScroll);
      this.grabOffset = layout.contains(
            mouseX,
            mouseY,
            barX - hitPadding,
            thumbY,
            barWidth + hitPadding * 2.0F,
            thumbHeight
         )
         ? mouseY - thumbY
         : thumbHeight / 2.0F;
      this.dragging = true;
      this.updateScrollFromMouse(viewY, viewHeight, barWidth, mouseY - this.grabOffset, maxScroll);
      return true;
   }

   public boolean mouseReleased() {
      if (!this.dragging) {
         return false;
      }

      this.dragging = false;
      return true;
   }

   private float getThumbY(float viewY, float viewHeight, float barWidth, float maxScroll) {
      if (maxScroll <= THUMB_POSITION_MIN_SCROLL) {
         return viewY;
      }

      float thumbHeight = this.getThumbHeight(viewHeight, barWidth, maxScroll);
      return viewY + (viewHeight - thumbHeight) * (this.scrollAnimation.getValue() / maxScroll);
   }

   private float getThumbHeight(float viewHeight, float barWidth, float maxScroll) {
      return Math.max(barWidth * MIN_THUMB_WIDTH_MULTIPLIER, viewHeight * viewHeight / (viewHeight + maxScroll));
   }

   @Generated
   public float getTargetScroll() {
      return this.targetScroll;
   }

   public float getScroll() {
      return this.scrollAnimation.getValue();
   }
}
