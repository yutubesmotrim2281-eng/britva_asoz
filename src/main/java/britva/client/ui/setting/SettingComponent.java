package britva.client.ui.setting;

import britva.client.module.api.Setting;
import britva.client.ui.theme.ThemeRenderer;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import net.minecraft.client.gui.GuiGraphics;

public abstract class SettingComponent<T extends Setting<?>> {
   protected final T setting;
   protected ThemeRenderer theme;
   protected float height;
   protected float scale = 1.0F;
   protected GuiGraphics graphics;
   private final Animation visibilityAnimation;
   private boolean wasVisible;
   private static final long VISIBILITY_ANIMATION_DURATION = 220L;

   public void updateVisibilityState() {
      boolean visible = this.setting.isVisible();
      if (this.wasVisible && !visible) {
         this.onHidden();
      }

      this.wasVisible = visible;
   }

   public boolean mouseDragged(
      float x,
      float y,
      float width,
      float mouseX,
      float mouseY,
      int button,
      float dragDeltaX,
      float dragDeltaY
   ) {
      return false;
   }

   public abstract void render(float x, float y, float width, float mouseX, float mouseY, float alpha);

   public void renderOverlay(float alpha) {
   }

   protected float scaleValue(float value) {
      return value * this.scale;
   }

   public void setGraphics(GuiGraphics graphics) {
      this.graphics = graphics;
   }

   public void updateLayout(float width) {
   }

   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      return false;
   }

   public boolean mouseReleased(int button) {
      return false;
   }

   public void setScale(float scale) {
      this.scale = scale;
   }

   public boolean mouseClicked(float mouseX, float mouseY, int button) {
      return false;
   }

   public float visibilityAlpha() {
      this.visibilityAnimation.animateTo(this.setting.isVisible() ? 1.0F : 0.0F);
      return this.visibilityAnimation.getValue();
   }

   public void clearInteraction() {
   }

   public void onHidden() {
      this.clearInteraction();
   }

   public boolean mouseClicked(
      float x,
      float y,
      float width,
      float mouseX,
      float mouseY,
      int button
   ) {
      return false;
   }

   protected boolean contains(
      float mouseX,
      float mouseY,
      float x,
      float y,
      float width,
      float height
   ) {
      return mouseX >= x
         && mouseX <= x + width
         && mouseY >= y
         && mouseY <= y + height;
   }

   public boolean charTyped(char character, int modifiers) {
      return false;
   }

   public void setTheme(ThemeRenderer theme) {
      this.theme = theme;
   }

   protected SettingComponent(T setting, float height) {
      this.visibilityAnimation = new Animation(Easing.CUBIC_OUT, VISIBILITY_ANIMATION_DURATION);
      this.setting = setting;
      this.height = height;
      this.wasVisible = setting.isVisible();
      this.visibilityAnimation.snapTo(this.wasVisible ? 1.0F : 0.0F);
   }
}
