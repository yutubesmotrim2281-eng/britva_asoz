package britva.client.module.api;

import britva.client.config.ModuleConfigSerializer;
import britva.client.module.impl.render.HUD;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import java.util.List;
import lombok.Generated;
import net.minecraft.client.gui.screens.ChatScreen;
import sg.UiContourGeometry;
import sg.HudWidgetContextMenu;
import sg.FpvDroneController;
import sg.HudPreferencesStore;
import sg.HudEditor;
import sg.HudLayoutStore;
import sg.SpringFloatAnimation;
import sg.UiOpacityLayer;
import sg.HudDraggable;
import sg.HudDragState;
import sg.UiRenderBackend;

public abstract class HudElementModule extends Module implements sg.HudDraggable {
   private final sg.HudDragState dragState;
   private final Animation visibilityAnimation;
   private static final sg.UiOpacityLayer opacityLayer = new sg.UiOpacityLayer();
   private sg.HudLayoutStore.Position savedLayout;
   private boolean layoutLoaded;
   private boolean previousVisibility;
   private float cornerRadius;
   private final sg.SpringFloatAnimation scaleAnimation;
   private String cachedModuleName;
   private String cachedLegacyName;
   private static final long VISIBILITY_ANIMATION_MILLIS = 220L;
   private static final float DEFAULT_CORNER_RADIUS = 8.0F;
   private static final float UNSAVED_WIDTH_SENTINEL = -1.0F;
   private static final float UNSAVED_HEIGHT_SENTINEL = -1.0F;
   private static final float MIN_ENTER_ALPHA = 0.02F;
   private static final float ENTER_ALPHA_THRESHOLD = 0.01F;
   private static final float FADE_ALPHA_THRESHOLD = 0.01F;
   private static final float OPACITY_BOUNDS_PADDING_FACTOR = 0.25F;
   private static final float OPACITY_BOUNDS_EXTRA_PADDING = 64.0F;
   private static final String WATERMARK_KEY = "watermark";
   private static final String ARMOR_LIST_KEY = "armorlist";
   private static final String COOLDOWNS_KEY = "cooldowns";
   private static final String COORDINATES_KEY = "coordinates";
   private static final String EVENTS_KEY = "events";
   private static final String HOTKEYS_KEY = "hotkeys";
   private static final String KEYSTROKES_KEY = "keystrokes";
   private static final String POTIONS_KEY = "potions";
   private static final String STAFF_LIST_KEY = "stafflist";
   private static final String TARGET_HUD_KEY = "targethud";
   private static final String WATERMARK_LEGACY_NAME = "WaterMark";
   private static final String ARMOR_LIST_LEGACY_NAME = "ArmorList";
   private static final String COOLDOWNS_LEGACY_NAME = "CoolDowns";
   private static final String COORDINATES_LEGACY_NAME = "Coordinates";
   private static final String EVENTS_LEGACY_NAME = "Events";
   private static final String HOTKEYS_LEGACY_NAME = "HotKeys";
   private static final String KEYSTROKES_LEGACY_NAME = "KeyStrokes";
   private static final String POTIONS_LEGACY_NAME = "Potions";
   private static final String STAFF_LIST_LEGACY_NAME = "StaffList";
   private static final String TARGET_HUD_LEGACY_NAME = "TargetHUD";

   public void saveLayout() {
      sg.HudDragState dragState = this.dragState;
      sg.HudLayoutStore.getInstance()
         .setPosition(
            this.getName(),
            dragState.getTargetX(),
            dragState.getTargetY(),
            dragState.isSizeChanged() ? dragState.getWidth() : UNSAVED_WIDTH_SENTINEL,
            dragState.isSizeChanged() ? dragState.getHeight() : UNSAVED_HEIGHT_SENTINEL
         );
   }

   public float getConfiguredScale() {
      return sg.HudPreferencesStore.getInstance().getScale(this.getName());
   }

   public float getVisibilityAlpha() {
      float minEnterAlpha = MIN_ENTER_ALPHA;
      float enterThreshold = ENTER_ALPHA_THRESHOLD;
      boolean visible = this.shouldBeVisible();
      this.visibilityAnimation.animateTo(visible ? 1.0F : 0.0F);
      float alpha = this.visibilityAnimation.getValue();
      if (visible && !this.previousVisibility && alpha <= enterThreshold) {
         alpha = minEnterAlpha;
      }

      this.previousVisibility = visible;
      return alpha;
   }

   public void restoreLayoutIfNeeded() {
      this.ensureLayoutLoaded();
   }

   @Override
   protected void onEnabled() {
      super.onEnabled();
      sg.HudEditor.getInstance().registerDraggable(this);
   }

   @Generated
   public String getCachedModuleName() {
      return this.cachedModuleName;
   }

   protected boolean hasVisibleContent() {
      return true;
   }

   @Generated
   public float getConfiguredCornerRadius() {
      return this.cornerRadius;
   }

   private String getLegacyNameCached(String moduleName) {
      if (moduleName != this.cachedModuleName) {
         this.cachedModuleName = moduleName;
         this.cachedLegacyName = toLegacyHudName(moduleName);
      }

      return this.cachedLegacyName;
   }

   @Generated
   public boolean isLayoutLoaded() {
      return this.layoutLoaded;
   }

   private boolean shouldBeVisible() {
      if (sg.FpvDroneController.isCameraOwner()) {
         return false;
      } else if (!this.isEnabledInHud()) {
         return false;
      } else if (this.bypassesElementSelection()) {
         return this.hasVisibleContent();
      } else {
         return HUD.INSTANCE.get().hideInactiveHud.getValue() && this.canHideWhenInactive() ? this.hasVisibleContent() || mc.screen instanceof ChatScreen : true;
      }
   }

   public boolean canRemoveFromHud() {
      return !this.bypassesElementSelection();
   }

   public void removeFromHud() {
      if (!this.bypassesElementSelection()) {
         HUD hud = HUD.INSTANCE.get();
         if (hud != null) {
            String moduleName = this.getName();
            if (hud.visibleElements.isSelected(moduleName)) {
               hud.visibleElements.toggle(moduleName);
            } else if (hud.visibleElements.isSelected(toLegacyHudName(moduleName))) {
               hud.visibleElements.toggle(toLegacyHudName(moduleName));
            }

            hud.windowListV2Migrated.setValue(true);
            ModuleConfigSerializer.getInstance().saveCurrent();
         }
      }
   }

   private static String toLegacyHudName(String moduleName) {
      switch (moduleName.toLowerCase()) {
         case WATERMARK_KEY:
            return WATERMARK_LEGACY_NAME;
         case ARMOR_LIST_KEY:
            return ARMOR_LIST_LEGACY_NAME;
         case COOLDOWNS_KEY:
            return COOLDOWNS_LEGACY_NAME;
         case COORDINATES_KEY:
            return COORDINATES_LEGACY_NAME;
         case EVENTS_KEY:
            return EVENTS_LEGACY_NAME;
         case HOTKEYS_KEY:
            return HOTKEYS_LEGACY_NAME;
         case KEYSTROKES_KEY:
            return KEYSTROKES_LEGACY_NAME;
         case POTIONS_KEY:
            return POTIONS_LEGACY_NAME;
         case STAFF_LIST_KEY:
            return STAFF_LIST_LEGACY_NAME;
         case TARGET_HUD_KEY:
            return TARGET_HUD_LEGACY_NAME;
         default:
            return moduleName;
      }
   }

   public void endOpacityLayer() {
      opacityLayer.end();
      this.ensureLayoutLoaded();
   }

   public boolean wasVisible() {
      return this.previousVisibility;
   }

   public boolean containsPoint(float mouseX, float mouseY, float scale) {
      return this.getDragState().contains(mouseX, mouseY);
   }

   private void ensureLayoutLoaded() {
      if (!this.layoutLoaded) {
         this.layoutLoaded = true;
         this.savedLayout = sg.HudLayoutStore.getInstance().getPosition(this.getName());
         if (this.savedLayout != null) {
            this.applyLayout(this.savedLayout);
         }
      }
   }

   public float getCornerRadius() {
      return this.cornerRadius;
   }

   public boolean beginOpacityLayer(float alpha) {
      sg.HudDragState dragState = this.getDragState();
      float padding = Math.max(dragState.getWidth(), dragState.getHeight()) * OPACITY_BOUNDS_PADDING_FACTOR + OPACITY_BOUNDS_EXTRA_PADDING;
      return opacityLayer.begin(
         alpha,
         dragState.getRenderX() - padding,
         dragState.getRenderY() - padding,
         dragState.getWidth() + padding * 2.0F,
         dragState.getHeight() + padding * 2.0F
      );
   }

   public int getIconCode() {
      return 114;
   }

   protected boolean canHideWhenInactive() {
      return false;
   }

   public void appendOutlineContour(
      sg.UiContourGeometry contour,
      float x,
      float y,
      float width,
      float height,
      float scale
   ) {
      contour.addRoundedRectangle(
         x,
         y,
         x + width,
         y + height,
         this.getCornerRadius() * scale
      );
   }

   public void applyLayout(sg.HudLayoutStore.Position layout) {
      this.dragState.setPositionAndResetTilt(layout.x, layout.y);
      if (layout.hasSize()) {
         this.dragState.resize(layout.width, layout.height);
      }
   }

   public void addToHud() {
      HUD hud = HUD.INSTANCE.get();
      if (hud != null && this.canAddToHud()) {
         String moduleName = this.getName();
         String selectionName = hud.visibleElements.getOptions().contains(moduleName)
            ? moduleName
            : toLegacyHudName(moduleName);
         hud.visibleElements.toggle(selectionName);
         hud.windowListV2Migrated.setValue(true);
         hud.syncElementStates();
         ModuleConfigSerializer.getInstance().saveCurrent();
      }
   }

   protected boolean getBooleanPreference(String key, boolean defaultValue) {
      return sg.HudPreferencesStore.getInstance().getOption(this.getName(), key, defaultValue);
   }

   @Generated
   public String getCachedLegacyName() {
      return this.cachedLegacyName;
   }

   public boolean canAddToHud() {
      HUD hud = HUD.INSTANCE.get();
      if (hud != null && !this.bypassesElementSelection()) {
         String moduleName = this.getName();
         return !hud.visibleElements.isSelected(moduleName)
            && !hud.visibleElements.isSelected(toLegacyHudName(moduleName))
            && (
               hud.visibleElements.getOptions().contains(moduleName)
                  || hud.visibleElements.getOptions().contains(toLegacyHudName(moduleName))
            );
      } else {
         return false;
      }
   }

   @Generated
   public Animation getVisibilityAnimation() {
      return this.visibilityAnimation;
   }

   public float getGlowMultiplier() {
      return 1.0F;
   }

   protected boolean bypassesElementSelection() {
      return false;
   }

   @Generated
   public sg.HudLayoutStore.Position getSavedLayout() {
      return this.savedLayout;
   }

   protected sg.HudWidgetContextMenu.Option createBooleanOption(String label, String key, boolean defaultValue) {
      return new sg.HudWidgetContextMenu.Option(
         label,
         () -> this.getBooleanPreference(key, defaultValue),
         value -> sg.HudPreferencesStore.getInstance().setOption(this.getName(), key, value)
      );
   }

   @Generated
   public boolean getPreviousVisibility() {
      return this.previousVisibility;
   }

   public List<sg.HudWidgetContextMenu.Option> getSettingsOptions() {
      return this.createSettingsOptions();
   }

   public String getSettingsTitle() {
      return this.getName();
   }

   protected HudElementModule(
      String name,
      Category category,
      int keybind,
      float x,
      float y,
      float width,
      float height
   ) {
      super(name, category, keybind);
      this.visibilityAnimation = new Animation(Easing.SINE_IN_OUT, VISIBILITY_ANIMATION_MILLIS);
      this.cornerRadius = DEFAULT_CORNER_RADIUS;
      this.scaleAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_260MS);
      this.dragState = new sg.HudDragState(x, y, width, height);
      this.savedLayout = sg.HudLayoutStore.getInstance().getPosition(name);
      if (this.savedLayout != null) {
         this.applyLayout(this.savedLayout);
         this.layoutLoaded = true;
      }
   }

   public void render(sg.UiRenderBackend backend) {
      backend.flush();
      this.renderImmediate();
   }

   @Generated
   public sg.SpringFloatAnimation getScaleAnimation() {
      return this.scaleAnimation;
   }

   protected void setCornerRadius(float cornerRadius) {
      this.cornerRadius = cornerRadius;
   }

   public List<sg.HudWidgetContextMenu.Option> createSettingsOptions() {
      return List.of();
   }

   public float getAnimatedScale() {
      return this.scaleAnimation.update(this.getConfiguredScale());
   }

   public boolean isVisibleOrFading() {
      float fadeThreshold = FADE_ALPHA_THRESHOLD;
      return this.shouldBeVisible() || this.visibilityAnimation.getValue() > fadeThreshold;
   }

   private boolean isEnabledInHud() {
      HUD hud = HUD.INSTANCE.get();
      if (hud == null) {
         return true;
      }

      if (!hud.isActiveForPrimarySession()) {
         return false;
      }

      if (this.bypassesElementSelection()) {
         return true;
      }

      String moduleName = this.getName();
      return hud.visibleElements.isSelected(moduleName) || hud.visibleElements.isSelected(this.getLegacyNameCached(moduleName));
   }

   public boolean anchorsSettingsToBounds() {
      return false;
   }

   protected float getImmediateRenderScale() {
      return sg.HudEditor.getInstance().getLocalHudScale() * this.getConfiguredScale();
   }

   @Override
   public sg.HudDragState getDragState() {
      return this.dragState;
   }

   public abstract void renderImmediate();

   @Override
   protected void onDisabled() {
      super.onDisabled();
      this.saveLayout();
   }
}
