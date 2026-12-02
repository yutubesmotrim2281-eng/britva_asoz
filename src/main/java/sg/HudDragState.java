package sg;

import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import lombok.Generated;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

public class HudDragState {
   private float width;
   private float height;
   private boolean enabled = true;
   private boolean dragging = false;
   private boolean groupDragging = false;
   private float targetX;
   private float targetY;
   private float dragOffsetX;
   private float dragOffsetY;
   private float renderX;
   private float renderY;
   private float velocityX;
   private float velocityY;
   private float tilt;
   private long lastUpdateMillis = System.currentTimeMillis();
   private final Animation interactionAnimation;
   private final Animation dragScaleAnimation;
   private final float defaultX;
   private final float defaultY;
   private final sg.SpringFloatAnimation dragSpring;
   private final sg.SpringFloatAnimation hoverSpring;
   private float hoverProgress;
   private boolean sizeChanged;
   private int resizeVersion;
   private static final long INTERACTION_DURATION_MS = 180L;
   private static final long DRAG_SCALE_DURATION_MS = 180L;
   private static final float DRAG_SPRING_RESPONSE = 0.36F;
   private static final float DRAG_SPRING_DAMPING = 0.5F;
   private static final double REFERENCE_GUI_SCALE = 2.0;
   private static final float ANIMATED_DRAG_SCALE = 0.045F;
   private static final float SPRING_DRAG_SCALE = 0.05F;
   private static final float HOVER_SCALE = 0.012F;
   private static final float MILLIS_PER_SECOND = 1000.0F;
   private static final float MIN_DELTA_SECONDS = 0.001F;
   private static final float MAX_DELTA_SECONDS = 0.05F;
   private static final float DRAG_STIFFNESS = 48.0F;
   private static final float IDLE_STIFFNESS = 34.0F;
   private static final float DRAG_DAMPING = 11.0F;
   private static final float IDLE_DAMPING = 9.0F;
   private static final float MAX_VELOCITY = 1800.0F;
   private static final float MAX_TILT = 8.0F;
   private static final float VELOCITY_TO_TILT = 0.018F;
   private static final float TILT_RESPONSE = 14.0F;

   public float getRenderX() {
      return this.renderX;
   }

   public boolean isInteracting() {
      return this.dragging || this.groupDragging;
   }

   @Generated
   public boolean isGroupDragging() {
      return this.groupDragging;
   }

   @Generated
   public void setGroupDragging(boolean groupDragging) {
      this.groupDragging = groupDragging;
   }

   public void resize(float width, float height) {
      this.width = Math.max(1.0F, width);
      this.height = Math.max(1.0F, height);
      this.resizeVersion++;
      this.sizeChanged = true;
   }

   @Generated
   public float getTargetX() {
      return this.targetX;
   }

   @Generated
   public boolean isEnabled() {
      return this.enabled;
   }

   public void setPositionAndResetTilt(float x, float y) {
      this.targetX = x;
      this.targetY = y;
      this.renderX = this.targetX;
      this.renderY = this.targetY;
      this.velocityX = 0.0F;
      this.velocityY = 0.0F;
      this.tilt = 0.0F;
   }

   public boolean isSizeChanged() {
      return this.sizeChanged;
   }

   public void setTargetPosition(float x, float y) {
      this.targetX = x;
      this.targetY = y;
   }

   public float getRenderY() {
      return this.renderY;
   }

   public float getHoverProgress() {
      return this.hoverProgress;
   }

   @Generated
   public float getWidth() {
      return this.width;
   }

   @Generated
   public void setWidth(float width) {
      this.width = width;
   }

   public void setYWhenIdle(float y) {
      if (!this.dragging) {
         this.targetY = y;
         this.renderY = this.targetY;
         this.velocityY = 0.0F;
      }
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (this.enabled && button == 0 && this.contains(mouseX, mouseY)) {
         this.beginDrag(mouseX, mouseY);
         return true;
      } else {
         return false;
      }
   }

   public float getTilt() {
      return this.tilt;
   }

   @Generated
   public float getDefaultX() {
      return this.defaultX;
   }

   public int getResizeVersion() {
      return this.resizeVersion;
   }

   public void snapToPosition(float x, float y) {
      this.targetX = x;
      this.targetY = y;
      this.renderX = this.targetX;
      this.renderY = this.targetY;
      this.velocityX = 0.0F;
      this.velocityY = 0.0F;
      this.tilt = 0.0F;
   }

   public float updateHoverProgress(boolean hovered) {
      this.hoverProgress = Math.max(0.0F, this.hoverSpring.update(hovered ? 1.0F : 0.0F));
      return this.hoverProgress;
   }

   public void mouseDragged(double mouseX, double mouseY) {
      this.updateDragPosition(mouseX, mouseY);
   }

   @Generated
   public float getTargetY() {
      return this.targetY;
   }

   public void translate(float deltaX, float deltaY) {
      this.targetX += deltaX;
      this.targetY += deltaY;
      this.renderX += deltaX;
      this.renderY += deltaY;
   }

   @Generated
   public void setHeight(float height) {
      this.height = height;
   }

   public void beginDrag(double mouseX, double mouseY) {
      if (this.enabled) {
         this.updateMotion();
         this.dragging = true;
         this.targetX = this.renderX;
         this.targetY = this.renderY;
         this.dragOffsetX = (float)(mouseX - this.renderX);
         this.dragOffsetY = (float)(mouseY - this.renderY);
      }
   }

   @Generated
   public void setEnabled(boolean enabled) {
      this.enabled = enabled;
   }

   @Generated
   public void setDragging(boolean dragging) {
      this.dragging = dragging;
   }

   public boolean contains(double mouseX, double mouseY) {
      float left = this.getRenderX();
      float top = this.getRenderY();
      return mouseX >= left
         && mouseX <= left + this.width
         && mouseY >= top
         && mouseY <= top + this.height;
   }

   @Generated
   public boolean isDragging() {
      return this.dragging;
   }

   public void setClampedDragPosition(float x, float y) {
      if (this.enabled && this.dragging) {
         this.targetX = this.clampToScreen(x, true);
         this.targetY = this.clampToScreen(y, false);
      }
   }

   public float getDragSpringProgress() {
      return this.dragSpring.update(this.dragging ? 1.0F : 0.0F);
   }

   public void updateDragPosition(double mouseX, double mouseY) {
      if (this.enabled && this.dragging) {
         this.targetX = this.clampToScreen((float)(mouseX - this.dragOffsetX), true);
         this.targetY = this.clampToScreen((float)(mouseY - this.dragOffsetY), false);
      }
   }

   public void resetPosition() {
      this.targetX = this.defaultX;
      this.targetY = this.defaultY;
      this.renderX = this.targetX;
      this.renderY = this.targetY;
      this.velocityX = 0.0F;
      this.velocityY = 0.0F;
      this.tilt = 0.0F;
   }

   private float clampToScreen(float position, boolean horizontal) {
      double guiScaleFactor = Minecraft.getInstance().getWindow().getGuiScale() / REFERENCE_GUI_SCALE;
      float maximumPosition = (float)(
         horizontal
            ? Minecraft.getInstance().getWindow().getGuiScaledWidth() * guiScaleFactor - this.width
            : Minecraft.getInstance().getWindow().getGuiScaledHeight() * guiScaleFactor - this.height
      );
      return Mth.clamp(position, 0.0F, Math.max(0.0F, maximumPosition));
   }

   public void updateMotion() {
      long nowMillis = System.currentTimeMillis();
      float deltaSeconds = Math.clamp((float)(nowMillis - this.lastUpdateMillis) / MILLIS_PER_SECOND, MIN_DELTA_SECONDS, MAX_DELTA_SECONDS);
      this.lastUpdateMillis = nowMillis;
      float stiffness = this.dragging ? DRAG_STIFFNESS : IDLE_STIFFNESS;
      float damping = this.dragging ? DRAG_DAMPING : IDLE_DAMPING;
      float maxVelocity = MAX_VELOCITY;
      float maxTilt = MAX_TILT;
      float velocityToTilt = VELOCITY_TO_TILT;
      float tiltResponse = Math.min(1.0F, deltaSeconds * TILT_RESPONSE);
      this.velocityX = this.velocityX + ((this.targetX - this.renderX) * stiffness - this.velocityX * damping) * deltaSeconds;
      this.velocityY = this.velocityY + ((this.targetY - this.renderY) * stiffness - this.velocityY * damping) * deltaSeconds;
      this.velocityX = Mth.clamp(this.velocityX, -maxVelocity, maxVelocity);
      this.velocityY = Mth.clamp(this.velocityY, -maxVelocity, maxVelocity);
      this.renderX = this.renderX + this.velocityX * deltaSeconds;
      this.renderY = this.renderY + this.velocityY * deltaSeconds;
      this.tilt = this.tilt
         + (Mth.clamp(this.velocityX * velocityToTilt, -maxTilt, maxTilt) - this.tilt)
            * tiltResponse;
   }

   public HudDragState(float defaultX, float defaultY, float width, float height) {
      this.interactionAnimation = new Animation(Easing.SINE_IN_OUT, INTERACTION_DURATION_MS);
      this.dragScaleAnimation = new Animation(Easing.CUBIC_OUT, DRAG_SCALE_DURATION_MS);
      this.dragSpring = new sg.SpringFloatAnimation(new sg.SpringFloatAnimation.Curve(DRAG_SPRING_RESPONSE, DRAG_SPRING_DAMPING), 0.0F);
      this.hoverSpring = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.UNDERDAMPED_300MS, 0.0F);
      this.defaultX = defaultX;
      this.defaultY = defaultY;
      this.width = width;
      this.height = height;
      this.targetX = defaultX;
      this.targetY = defaultY;
      this.renderX = this.targetX;
      this.renderY = this.targetY;
   }

   @Generated
   public float getDefaultY() {
      return this.defaultY;
   }

   public void setXWhenIdle(float x) {
      if (!this.dragging) {
         this.targetX = x;
         this.renderX = this.targetX;
         this.velocityX = 0.0F;
      }
   }

   public void endDrag() {
      if (this.dragging) {
         this.dragging = false;
      }
   }

   @Generated
   public float getHeight() {
      return this.height;
   }

   public void endGroupDrag() {
      this.groupDragging = false;
      this.dragging = false;
   }

   public float getSpringScale() {
      return 1.0F + SPRING_DRAG_SCALE * this.getDragSpringProgress() + HOVER_SCALE * this.hoverProgress;
   }

   public void setTargetWhenIdle(float x, float y) {
      if (!this.dragging) {
         this.targetX = x;
         this.targetY = y;
      }
   }

   public float getAnimatedDragScale() {
      this.dragScaleAnimation.animateTo(this.dragging ? 1.0F : 0.0F);
      return 1.0F + this.dragScaleAnimation.getValue() * ANIMATED_DRAG_SCALE;
   }

   public float getInteractionProgress() {
      this.interactionAnimation.animateTo(this.isInteracting() ? 1.0F : 0.0F);
      return this.interactionAnimation.getValue();
   }

   public void setPositionAndResetVelocity(float x, float y) {
      this.targetX = x;
      this.targetY = y;
      this.renderX = this.targetX;
      this.renderY = this.targetY;
      this.velocityX = 0.0F;
      this.velocityY = 0.0F;
   }
}
