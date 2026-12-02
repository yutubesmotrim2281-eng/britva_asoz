package britva.client.module.impl.hud;

import britva.client.module.api.Category;
import britva.client.module.api.HudElementModule;
import britva.client.render.ColorUtils;
import britva.client.render.font.Fonts;
import britva.client.ui.theme.ThemeRenderer;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import sg.HudUpdate;
import sg.RoundedRectMeshBatch;
import sg.AnimatedHudListWidget;
import sg.ExpandablePanelRenderer;
import sg.HudDragState;
import sg.UiRenderBackend;
import sg.RollingTextRenderer;
import sg.ShaderGuiDrawing;

public class Potions extends HudElementModule {
   private final ThemeRenderer themeRenderer = new ThemeRenderer();
   private final sg.ExpandablePanelRenderer panelRenderer = new sg.ExpandablePanelRenderer(this.themeRenderer);
   private final Map<Holder<MobEffect>, Animation> revealAnimations = new IdentityHashMap<>();
   private final Map<Holder<MobEffect>, MobEffectInstance> previousEffects = new IdentityHashMap<>();
   private final Map<Holder<MobEffect>, sg.RollingTextRenderer> durationTextRenderers = new IdentityHashMap<>();
   private final Map<Holder<MobEffect>, sg.RollingTextRenderer> amplifierTextRenderers = new IdentityHashMap<>();
   private static final sg.ExpandablePanelRenderer.Config config = new sg.ExpandablePanelRenderer.Config(
      Potions.PANEL_RADIUS,
      Potions.INNER_RADIUS,
      Potions.MIN_PANEL_WIDTH,
      Potions.COLLAPSED_HEADER_HEIGHT,
      Potions.EXPANDED_HEADER_HEIGHT,
      Potions.HEADER_PADDING,
      Potions.HEADER_CONTENT_GAP,
      Potions.INNER_GAP,
      Potions.INNER_SIDE_PADDING,
      Potions.INNER_PADDING,
      Potions.ROW_HEIGHT,
      1.0F,
      Potions.CONTENT_GAP,
      Potions.INFO_GAP,
      0.0F
   );
   private final Map<Holder<MobEffect>, String> frameNameCache = new IdentityHashMap<>();
   private static final int 必 = 60000;
   private final sg.AnimatedHudListWidget listWidget = new sg.AnimatedHudListWidget();
   private final float[] renderedSize = new float[2];
   private final Map<Holder<MobEffect>, String> effectNameCache = new IdentityHashMap<>();
   private static final String[] AMPLIFIER_LABELS = new String[]{
      "", Potions.AMPLIFIER_ONE, Potions.AMPLIFIER_TWO, Potions.AMPLIFIER_THREE, Potions.AMPLIFIER_FOUR, Potions.AMPLIFIER_FIVE, Potions.AMPLIFIER_SIX, Potions.AMPLIFIER_SEVEN, Potions.AMPLIFIER_EIGHT, Potions.AMPLIFIER_NINE, Potions.AMPLIFIER_TEN
   };
   private static final String MODULE_NAME = "Potions";
   private static final float INITIAL_X = 243.0F;
   private static final float INITIAL_Y = 164.0F;
   private static final float INITIAL_WIDTH = 78.0F;
   private static final float INITIAL_HEIGHT = 28.0F;
   private static final float FONT_SIZE = 6.0F;
   private static final float EFFECT_ICON_SIZE = 8.0F;
   private static final float SEPARATOR_WIDTH = 1.5F;
   private static final String MEASURE_HEADER_TITLE = "Potions";
   private static final String MEASURE_HEADER_ICON = "F";
   private static final String RENDER_HEADER_TITLE = "Potions";
   private static final String RENDER_HEADER_ICON = "F";
   private static final float ALPHA_SCALE = 255.0F;
   private static final float BASE_FONT_SIZE = 6.0F;
   private static final float SEPARATOR_ALPHA = 20.0F;
   private static final String SECONDS_ZERO_PREFIX = "0";
   private static final long REVEAL_DURATION_MILLIS = 220L;
   private static final int LONG_DURATION_TICKS = 60000;
   private static final int EXPIRING_TEXT_COLOR = -42414;
   private static final String INFINITE_DURATION_TEXT = "∞";
   private static final String BACKEND_HEADER_TITLE = "Potions";
   private static final long TEXT_DURATION_MILLIS = 240L;
   private static final float TEXT_SLIDE_DISTANCE = 4.0F;
   private static final float PANEL_RADIUS = 8.0F;
   private static final float INNER_RADIUS = 4.5F;
   private static final float MIN_PANEL_WIDTH = 100.0F;
   private static final float COLLAPSED_HEADER_HEIGHT = 18.0F;
   private static final float EXPANDED_HEADER_HEIGHT = 14.0F;
   private static final float HEADER_PADDING = 6.0F;
   private static final float HEADER_CONTENT_GAP = 4.0F;
   private static final float INNER_GAP = 4.0F;
   private static final float INNER_SIDE_PADDING = 6.0F;
   private static final float INNER_PADDING = 4.0F;
   private static final float ROW_HEIGHT = 10.0F;
   private static final float CONTENT_GAP = 4.0F;
   private static final float INFO_GAP = 10.0F;
   private static final String AMPLIFIER_ONE = "I";
   private static final String AMPLIFIER_TWO = "II";
   private static final String AMPLIFIER_THREE = "III";
   private static final String AMPLIFIER_FOUR = "IV";
   private static final String AMPLIFIER_FIVE = "V";
   private static final String AMPLIFIER_SIX = "VI";
   private static final String AMPLIFIER_SEVEN = "VII";
   private static final String AMPLIFIER_EIGHT = "VIII";
   private static final String AMPLIFIER_NINE = "IX";
   private static final String AMPLIFIER_TEN = "X";

   @Override
   public int getIconCode() {
      return 105;
   }

   @sg.HudUpdate
   @Override
   public void renderImmediate() {
      this.frameNameCache.clear();
      float scale = this.getImmediateRenderScale();
      float fontSize = FONT_SIZE * scale;
      this.panelRenderer.setScale(scale);
      sg.HudDragState dragState = this.getDragState();
      sg.ExpandablePanelRenderer.Config panelConfig = config;
      float iconSize = EFFECT_ICON_SIZE * scale;
      float separatorWidth = SEPARATOR_WIDTH * scale;
      float separatorHeight = panelConfig.itemH() * scale / 2.0F;
      float gap = panelConfig.gap() * scale;
      float infoGap = panelConfig.infoGap() * scale;
      float panelWidth = this.panelRenderer.headerWidth(panelConfig, MEASURE_HEADER_TITLE, MEASURE_HEADER_ICON);
      float totalProgress = 0.0F;
      float totalGapProgress = 0.0F;
      float previousProgress = 0.0F;
      int rowCount = 0;
      if (mc.player != null) {
         for (MobEffectInstance effect : mc.player.getActiveEffects()) {
            this.previousEffects.put(effect.getEffect(), new MobEffectInstance(effect));
            this.revealAnimations.computeIfAbsent(effect.getEffect(), revealEffectType -> this.createRevealAnimation());
         }
      }

      for (Entry<Holder<MobEffect>, Animation> animationEntry : this.revealAnimations.entrySet()) {
         Holder<MobEffect> effectHolder = animationEntry.getKey();
         Animation animation = animationEntry.getValue();
         boolean active = mc.player != null && mc.player.hasEffect(effectHolder);
         animation.animateTo(active ? 1.0F : 0.0F);
         float revealProgress = this.panelRenderer.revealProgress(animation, active, panelConfig);
         if (!(revealProgress <= panelConfig.showAt())) {
            MobEffectInstance effect = this.previousEffects.get(effectHolder);
            if (effect != null) {
               panelWidth = Math.max(
                  panelWidth,
                  this.measureRowWidth(
                     panelConfig,
                     effect,
                     iconSize,
                     separatorWidth,
                     gap,
                     infoGap,
                     fontSize
                  )
               );
               totalProgress += revealProgress;
               if (rowCount > 0) {
                  totalGapProgress += previousProgress;
               }

               previousProgress = revealProgress;
               rowCount++;
            }
         }
      }

      sg.ExpandablePanelRenderer.Frame frame = this.panelRenderer
         .animateFrame(
            dragState,
            panelConfig,
            panelWidth,
            rowCount,
            totalProgress,
            totalGapProgress
         );
      this.themeRenderer.updateMaterialStyle(1.0F);
      this.panelRenderer.drawFrame(frame, RENDER_HEADER_TITLE, RENDER_HEADER_ICON);
      if (mc.player != null && rowCount != 0) {
         float rowY = frame.itemY();
         this.panelRenderer.clipInnerFrame(frame);
         sg.RoundedRectMeshBatch separatorBatch = sg.RoundedRectMeshBatch.create();

         for (Entry<Holder<MobEffect>, Animation> animationEntry : this.revealAnimations.entrySet()) {
            Holder<MobEffect> effectHolder = animationEntry.getKey();
            Animation animation = animationEntry.getValue();
            float revealProgress = this.panelRenderer
               .revealProgress(animation, mc.player != null && mc.player.hasEffect(effectHolder), panelConfig);
            if (!(revealProgress <= panelConfig.showAt()) && this.previousEffects.get(effectHolder) != null) {
               this.renderRow(
                  frame.itemX(),
                  rowY,
                  frame.itemW(),
                  panelConfig.itemH() * scale,
                  iconSize,
                  separatorWidth,
                  separatorHeight,
                  gap,
                  infoGap,
                  fontSize,
                  this.previousEffects.get(effectHolder),
                  revealProgress,
                  separatorBatch
               );
               rowY += panelConfig.itemH() * scale * revealProgress
                  + panelConfig.itemGap() * scale * revealProgress;
            }
         }

         separatorBatch.flush();
         this.panelRenderer.clearScissor();
      }
   }

   private float measureRowWidth(
      sg.ExpandablePanelRenderer.Config panelConfig,
      MobEffectInstance effect,
      float iconSize,
      float separatorWidth,
      float gap,
      float infoGap,
      float fontSize
   ) {
      int amplifier = effect.getAmplifier() + 1;
      String effectName = this.frameEffectName(effect);
      String durationText = this.formatDuration(effect);
      float nameWidth = Fonts.SUS_MEDIUM.get(fontSize).stringWidth(effectName);
      float amplifierWidth = amplifier > 1
         ? gap
            + this.textRenderer(this.amplifierTextRenderers, effect.getEffect()).measureAnimatedWidth(Fonts.SUS_MEDIUM, fontSize, String.valueOf(amplifier))
         : 0.0F;
      return this.panelRenderer
         .widthWithInnerPadding(
            panelConfig,
            iconSize
               + gap
               + separatorWidth
               + gap
               + nameWidth
               + amplifierWidth
               + infoGap
               + this.textRenderer(this.durationTextRenderers, effect.getEffect()).measureAnimatedWidth(Fonts.SUS_MEDIUM, fontSize, durationText)
         );
   }

   private String effectName(Holder<MobEffect> effect) {
      return this.effectNameCache.computeIfAbsent(effect, namedEffect -> namedEffect.value().getDisplayName().getString());
   }

   @Override
   protected boolean hasVisibleContent() {
      return mc.player != null && !mc.player.getActiveEffects().isEmpty();
   }

   private Animation createRevealAnimation() {
      return new Animation(Easing.CUBIC_OUT, REVEAL_DURATION_MILLIS);
   }

   private sg.RollingTextRenderer textRenderer(Map<Holder<MobEffect>, sg.RollingTextRenderer> renderers, Holder<MobEffect> effect) {
      return renderers.computeIfAbsent(effect, textEffect -> new sg.RollingTextRenderer(Easing.CUBIC_OUT, TEXT_DURATION_MILLIS, TEXT_SLIDE_DISTANCE));
   }

   public Potions() {
      super(MODULE_NAME, Category.Render, -1, INITIAL_X, INITIAL_Y, INITIAL_WIDTH, INITIAL_HEIGHT);
   }

   private String formatDuration(MobEffectInstance effect) {
      int seconds = Math.max(0, effect.getDuration() / 20);
      return seconds / 60 + ":" + (seconds % 60 < 10 ? SECONDS_ZERO_PREFIX : "") + seconds % 60;
   }

   @Override
   public void render(sg.UiRenderBackend backend) {
      sg.HudDragState dragState = this.getDragState();
      this.listWidget.beginFrame();
      if (mc.player != null) {
         for (MobEffectInstance effect : mc.player.getActiveEffects()) {
            Holder<MobEffect> effectHolder = effect.getEffect();
            boolean infiniteDuration = effect.isInfiniteDuration();
            int durationTicks = Math.max(0, effect.getDuration());
            boolean longDuration = infiniteDuration || durationTicks > LONG_DURATION_TICKS;
            int amplifier = effect.getAmplifier() + 1;
            int textColor = !infiniteDuration && durationTicks <= 100 ? EXPIRING_TEXT_COLOR : -1;
            this.listWidget
               .row(effectHolder.getRegisteredName())
               .effect(effectHolder)
               .label(this.effectName(effectHolder))
               .suffix(
                  amplifier > 1
                     ? (
                        amplifier < AMPLIFIER_LABELS.length
                           ? AMPLIFIER_LABELS[amplifier]
                           : String.valueOf(amplifier)
                     )
                     : ""
               )
               .value(longDuration ? INFINITE_DURATION_TEXT : this.formatDuration(effect), textColor)
               .pulseOnChange(!infiniteDuration && durationTicks <= 100);
         }
      }

      this.listWidget
         .render(
            backend, dragState.getRenderX(), dragState.getRenderY(), BACKEND_HEADER_TITLE, 105, this.renderedSize
         );
      dragState.resize(this.renderedSize[0], this.renderedSize[1]);
   }

   @Override
   protected boolean canHideWhenInactive() {
      return true;
   }

   private void renderRow(
      float x,
      float y,
      float width,
      float height,
      float iconSize,
      float separatorWidth,
      float separatorHeight,
      float gap,
      float infoGap,
      float fontSize,
      MobEffectInstance effect,
      float revealProgress,
      sg.RoundedRectMeshBatch separatorBatch
   ) {
      float centerY = y + height * revealProgress / 2.0F;
      float textY = sg.ExpandablePanelRenderer.textBaseline(centerY, fontSize);
      float cursorX = x;
      int alphaByte = Math.round(ALPHA_SCALE * revealProgress);
      int amplifier = effect.getAmplifier() + 1;
      String effectName = this.frameEffectName(effect);
      String durationText = this.formatDuration(effect);
      sg.RollingTextRenderer durationRenderer = this.textRenderer(this.durationTextRenderers, effect.getEffect());
      sg.RollingTextRenderer amplifierRenderer = this.textRenderer(this.amplifierTextRenderers, effect.getEffect());
      float nameWidth = Fonts.SUS_MEDIUM.get(fontSize).stringWidth(effectName);
      float durationWidth = durationRenderer.measureAnimatedWidth(Fonts.SUS_MEDIUM, fontSize, durationText);
      TextureAtlasSprite sprite = mc.getMobEffectTextures().get(effect.getEffect());
      sg.ShaderGuiDrawing.Texture.draw(
         mc.getTextureManager().getTexture(sprite.atlasLocation()).getId(),
         cursorX,
         centerY - iconSize / 2.0F,
         iconSize,
         iconSize,
         ColorUtils.argb(255, 255, 255, alphaByte),
         sprite.getU0(),
         sprite.getV0(),
         sprite.getU1(),
         sprite.getV1()
      );
      cursorX += iconSize + gap;
      separatorBatch.add(
         cursorX,
         centerY - separatorHeight * revealProgress / 2.0F + 1.0F * (fontSize / BASE_FONT_SIZE),
         separatorWidth,
         separatorHeight * revealProgress,
         0.0F,
         ColorUtils.argb(255, 255, 255, Math.round(SEPARATOR_ALPHA * revealProgress))
      );
      cursorX += separatorWidth + gap;
      Fonts.SUS_MEDIUM
         .get(fontSize)
         .drawStringVerticallyCentered(effectName, cursorX, textY, this.themeRenderer.white(alphaByte));
      if (amplifier > 1) {
         amplifierRenderer.render(
            Fonts.SUS_MEDIUM,
            fontSize,
            String.valueOf(amplifier),
            cursorX + nameWidth + gap,
            textY,
            ColorUtils.argb(198, 201, 206, alphaByte)
         );
      }

      durationRenderer.render(
         Fonts.SUS_MEDIUM,
         fontSize,
         durationText,
         Math.max(
            cursorX + nameWidth + infoGap,
            x + width - durationWidth
         ),
         textY,
         ColorUtils.argb(255, 255, 255, alphaByte)
      );
   }

   private String frameEffectName(MobEffectInstance effect) {
      Holder<MobEffect> effectHolder = effect.getEffect();
      String cachedName = this.frameNameCache.get(effectHolder);
      if (cachedName != null) {
         return cachedName;
      }

      String displayName = effectHolder.value().getDisplayName().getString();
      this.frameNameCache.put(effectHolder, displayName);
      return displayName;
   }
}
