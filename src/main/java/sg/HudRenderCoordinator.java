package sg;

import britva.client.module.impl.render.ClientStyle;
import britva.client.module.impl.render.HUD;
import britva.client.render.ColorUtils;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;

public final class HudRenderCoordinator {
   private static final long шП = 170L;
   private static final long шэ = 420L;
   private static final long ш1 = 40L;
   private static final float оп = 1920.0F;
   private static final float оР = 1080.0F;
   private static final float оМ = 0.62F;
   private static final float об = 2.4F;
   public static final sg.GuiGraphicsUiRenderBackend BACKEND = new sg.GuiGraphicsUiRenderBackend();
   private static boolean hudStateInitialized;
   private static boolean hudPresent;
   private static boolean previousHudPresent;
   private static long hudTransitionMillis = sg.HudRenderCoordinator.INITIAL_HUD_TRANSITION_TIME_SENTINEL;
   private static boolean passActive;
   private static final sg.SpringFloatAnimation hudScaleSpring = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_260MS);
   private static Object currentWorld;
   private static boolean waitingForWorldLoad;
   private static long worldRevealStartedMillis = sg.HudRenderCoordinator.INITIAL_WORLD_REVEAL_TIME_SENTINEL;
   public static final float DEFAULT_GLOW_STRENGTH = 0.65F;
   private static final long INITIAL_HUD_TRANSITION_BACKDATE_MILLIS = 60000L;
   private static final long PREVIOUS_HUD_STATE_CAPTURE_DELAY_MILLIS = 170L;
   private static final long HUD_SWITCH_TRANSITION_WINDOW_MILLIS = 170L;
   private static final long HUD_FADE_DURATION_MILLIS = 170L;
   private static final float HUD_FADE_DURATION_FLOAT_MILLIS = 170.0F;
   private static final float HUD_FADE_SMOOTHSTEP_CUBIC_COEFFICIENT = 3.0F;
   private static final long HUD_REVEAL_START_DELAY_MILLIS = 170L;
   private static final long HUD_REVEAL_DURATION_MILLIS = 420L;
   private static final long HUD_REVEAL_STAGGER_MILLIS = 40L;
   private static final long WORLD_REVEAL_DURATION_MILLIS = 420L;
   private static final long WORLD_REVEAL_STAGGER_MILLIS = 40L;
   private static final long HUD_RECENT_TRANSITION_WINDOW_MILLIS = 1670L;
   private static final float INVALID_WINDOW_FALLBACK_SCALE = 0.8F;
   private static final float SCREEN_REFERENCE_WIDTH = 1920.0F;
   private static final float SCREEN_REFERENCE_HEIGHT = 1080.0F;
   private static final float MIN_SCREEN_RESOLUTION_SCALE = 0.62F;
   private static final float MAX_SCREEN_RESOLUTION_SCALE = 2.4F;
   private static final float SCREEN_SCALE_MULTIPLIER = 0.8F;
   private static final float HUD_ABSENT_DEFAULT_SCALE = 0.9F;
   private static final float MIN_CONFIGURED_HUD_SCALE = 0.5F;
   private static final float HUD_SCALE_PERCENT_DENOMINATOR = 100.0F;
   private static final float DEFAULT_GLOW_MULTIPLIER = 0.65F;
   private static final float MAX_PANEL_BLUR_STRENGTH = 5.0F;
   private static final float PANEL_BLUR_MULTIPLIER = 1.5F;
   private static final double PANEL_BLUR_STRENGTH_EXPONENT = 1.3;
   private static final float PANEL_BLUR_BASE_PASS_FACTOR = 0.55F;
   private static final float PANEL_BLUR_PASS_INCREMENT = 0.15F;
   private static final float MATERIAL_LIGHT_DIRECTION_X = -0.5145F;
   private static final float MATERIAL_LIGHT_DIRECTION_Y = -0.8575F;
   private static final float FULL_RESOLUTION_CAPTURE_SCALE_THRESHOLD = 0.5F;
   private static final long INITIAL_HUD_TRANSITION_TIME_SENTINEL = -4611686018427387904L;
   private static final long INITIAL_WORLD_REVEAL_TIME_SENTINEL = -4611686018427387904L;

   public static float hudScale() {
      HUD hudModule = HUD.INSTANCE.get();
      float targetScale = hudModule == null
         ? HUD_ABSENT_DEFAULT_SCALE
         : Math.max(MIN_CONFIGURED_HUD_SCALE, Math.min(2.0F, hudModule.hudScale.getValue() / HUD_SCALE_PERCENT_DENOMINATOR));
      return hudScaleSpring.update(targetScale);
   }

   public static sg.UiRenderBackend backend() {
      return BACKEND;
   }

   public static float worldEntryReveal(int revealIndex) {
      Minecraft client = Minecraft.getInstance();
      Object world = client.level;
      if (world != currentWorld) {
         currentWorld = world;
         waitingForWorldLoad = world != null;
      }

      if (waitingForWorldLoad && !(client.screen instanceof ReceivingLevelScreen) && !(client.screen instanceof LevelLoadingScreen)) {
         waitingForWorldLoad = false;
         worldRevealStartedMillis = sg.UiAnimationClock.millis();
      }

      return waitingForWorldLoad ? 0.0F : sg.SpringFloatAnimation.staggeredReveal(sg.UiAnimationClock.millis() - worldRevealStartedMillis, revealIndex, WORLD_REVEAL_DURATION_MILLIS, WORLD_REVEAL_STAGGER_MILLIS);
   }

   public static boolean beginHudPass(GuiGraphics graphics) {
      return !canRenderHud() ? false : beginPass(graphics, 0);
   }

   private static boolean beginPass(GuiGraphics graphics, int glowPassId) {
      if (passActive) {
         endPass();
      }

      boolean blurEnabled = ClientStyle.isGuiBlurEnabled();
      sg.UiRenderer.resetGuiBatches(graphics);
      sg.UiRenderer.clearClip(graphics);
      sg.UiRenderer.setImageBlur(0.0F);
      sg.UiRenderer.setYOffset(0.0F);
      RenderTarget mainTarget = Minecraft.getInstance().getMainRenderTarget();
      if (sg.AbstractUiRenderBackend.usesMaterialRenderer(blurEnabled)) {
         sg.LiquidGlassRenderer.captureScene(mainTarget.frameBufferId, mainTarget.width, mainTarget.height);
      }

      sg.UiRenderer.configureGlow(mainTarget.frameBufferId, mainTarget.width, mainTarget.height);
      sg.LiquidGlassRenderer.setLightDirection(MATERIAL_LIGHT_DIRECTION_X, MATERIAL_LIGHT_DIRECTION_Y);
      sg.LiquidGlassRenderer.setFullResolutionCapture(ClientStyle.getBlurResolutionScale() >= FULL_RESOLUTION_CAPTURE_SCALE_THRESHOLD);
      sg.UiTheme.setMaterial(blurEnabled ? sg.UiTheme.materialWithBlur(panelBlur()) : null);
      sg.UiTheme.setGlowMultiplier(defaultGlowStrength());
      sg.UiTheme.accentColor = ColorUtils.withAlpha(ColorUtils.getThemeColor(), 255);
      BACKEND.beginPass(graphics, blurEnabled, glowPassId);
      passActive = true;
      return true;
   }

   private HudRenderCoordinator() {
   }

   private static boolean isHudSwitchTransition() {
      return sg.UiAnimationClock.millis() - hudTransitionMillis < HUD_SWITCH_TRANSITION_WINDOW_MILLIS;
   }

   public static boolean isHudTransitionRecent() {
      updateHudPresence();
      return sg.UiAnimationClock.millis() - hudTransitionMillis < HUD_RECENT_TRANSITION_WINDOW_MILLIS;
   }

   public static float hudTransitionReveal(int revealIndex) {
      updateHudPresence();
      long elapsedMillis = sg.UiAnimationClock.millis() - hudTransitionMillis;
      if (elapsedMillis < HUD_FADE_DURATION_MILLIS) {
         float concealProgress = (float)elapsedMillis / HUD_FADE_DURATION_FLOAT_MILLIS;
         return 1.0F - concealProgress * concealProgress * (HUD_FADE_SMOOTHSTEP_CUBIC_COEFFICIENT - 2.0F * concealProgress);
      } else {
         return sg.SpringFloatAnimation.staggeredReveal(elapsedMillis - HUD_REVEAL_START_DELAY_MILLIS, revealIndex, HUD_REVEAL_DURATION_MILLIS, HUD_REVEAL_STAGGER_MILLIS);
      }
   }

   public static boolean canRenderHud() {
      updateHudPresence();
      boolean hudVisible = isHudSwitchTransition() ? previousHudPresent : hudPresent;
      return hudVisible && sg.UiRenderer.ensureInitialized();
   }

   public static void endPass() {
      if (passActive) {
         passActive = false;
         BACKEND.endPass();
      }
   }

   private static float defaultGlowStrength() {
      return DEFAULT_GLOW_MULTIPLIER;
   }

   public static boolean hasHud() {
      return HUD.INSTANCE.get() != null;
   }

   static float panelBlur() {
      float blurStrength = Math.max(1.0F, Math.min(MAX_PANEL_BLUR_STRENGTH, ClientStyle.getBlurStrength()));
      float blurPasses = Math.max(2, Math.min(5, ClientStyle.getBlurPasses()));
      return PANEL_BLUR_MULTIPLIER * (float)Math.pow(blurStrength, PANEL_BLUR_STRENGTH_EXPONENT) * (PANEL_BLUR_BASE_PASS_FACTOR + PANEL_BLUR_PASS_INCREMENT * blurPasses);
   }

   private static void updateHudPresence() {
      boolean present = hasHud();
      long nowMillis = sg.UiAnimationClock.millis();
      if (!hudStateInitialized) {
         hudStateInitialized = true;
         previousHudPresent = present;
         hudPresent = present;
         hudTransitionMillis = nowMillis - INITIAL_HUD_TRANSITION_BACKDATE_MILLIS;
      } else if (present != hudPresent) {
         if (nowMillis - hudTransitionMillis >= PREVIOUS_HUD_STATE_CAPTURE_DELAY_MILLIS) {
            previousHudPresent = hudPresent;
         }

         hudPresent = present;
         hudTransitionMillis = nowMillis;
      }
   }

   public static boolean beginOverlayPass(GuiGraphics graphics) {
      return !sg.UiRenderer.ensureInitialized() ? false : beginPass(graphics, 1);
   }

   public static float screenScale() {
      Window window = Minecraft.getInstance().getWindow();
      if (window.getWidth() > 0 && window.getHeight() > 0) {
         float resolutionScale = Math.min(window.getWidth() / SCREEN_REFERENCE_WIDTH, window.getHeight() / SCREEN_REFERENCE_HEIGHT);
         return Math.max(MIN_SCREEN_RESOLUTION_SCALE, Math.min(MAX_SCREEN_RESOLUTION_SCALE, resolutionScale)) * SCREEN_SCALE_MULTIPLIER * hudScale();
      } else {
         return INVALID_WINDOW_FALLBACK_SCALE;
      }
   }
}
