package britva.client.module.impl.hud;

import britva.client.module.api.Category;
import britva.client.module.api.HudElementModule;
import britva.client.module.impl.combat.KillAura;
import britva.client.render.ColorUtils;
import britva.client.render.GuiTransform;
import britva.client.render.font.Fonts;
import britva.client.ui.theme.ThemeRenderer;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import britva.client.util.world.ClientWorldUtils;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;
import sg.HudUpdate;
import sg.PlayerCombatStats;
import sg.HudWidgetContextMenu;
import sg.TargetHudRenderer;
import sg.SlidingTextRenderer;
import sg.HudEditor;
import sg.SpringFloatAnimation;
import sg.ExpandablePanelRenderer;
import sg.HudDragState;
import sg.UiRenderBackend;
import sg.RollingTextRenderer;
import sg.ShaderGuiDrawing;

public class TargetHud extends HudElementModule {
   private final ThemeRenderer themeRenderer = new ThemeRenderer();
   private final sg.ExpandablePanelRenderer panelRenderer = new sg.ExpandablePanelRenderer(this.themeRenderer);
   private final Animation immediateVisibility = this.createAnimation();
   private final Animation widthAnimation = this.createWidthAnimation();
   private final Animation healthAnimation = this.createAnimation();
   private final Animation absorptionAnimation = this.createAnimation();
   private final sg.RollingTextRenderer healthText = this.createHealthText();
   private final sg.SlidingTextRenderer nameText;
   private final Animation skinAnimation;
   private final Map<EquipmentSlot, Animation> equipmentAnimations;
   private final Map<EquipmentSlot, ItemStack> previousEquipment;
   private Player target;
   private ResourceLocation previousSkin;
   private ResourceLocation currentSkin;
   private static final List<EquipmentSlot> EQUIPMENT_SLOTS = List.of(
      EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND, EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
   );
   private static final float Ф3 = 64.0F;
   private static final float ФП = 0.125F;
   private static final float Фэ = 0.25F;
   private static final float Ф1 = 0.625F;
   private static final float ФО = 0.75F;
   private float cachedHealthFontSize;
   private float healthSuffixWidth;
   private final sg.TargetHudRenderer backendRenderer;
   private final sg.SpringFloatAnimation showSpring;
   private final sg.SpringFloatAnimation hideSpring;
   private static final long нл = 400L;
   private long lastTargetMillis;
   private final Object[] equipmentPayloads;
   private float backendWidth;
   private static final long нЦ = 1600L;
   private static final ItemStack TOTEM_STACK = new ItemStack(Items.TOTEM_OF_UNDYING);
   private static final String MODULE_NAME = "TargetHud";
   private static final float INITIAL_X = 426.0F;
   private static final float INITIAL_Y = 338.0F;
   private static final float INITIAL_WIDTH = 153.0F;
   private static final float INITIAL_HEIGHT = 40.0F;
   private static final long NAME_TEXT_DURATION_MILLIS = 240L;
   private static final float NAME_SLIDE_DISTANCE = 5.0F;
   private static final long SKIN_DURATION_MILLIS = 240L;
   private static final float INITIAL_HEALTH_FONT_SIZE = -1.0F;
   private static final long INITIAL_TARGET_MILLIS = -4611686018427387904L;
   private static final float INITIAL_BACKEND_WIDTH = 150.0F;
   private static final float MIN_IMMEDIATE_VISIBILITY = 0.01F;
   private static final String MEASURE_HEALTH_SUFFIX = "hp";
   private static final float FONT_SIZE = 6.0F;
   private static final float PANEL_RADIUS = 8.0F;
   private static final float INNER_RADIUS = 4.5F;
   private static final float PANEL_HEIGHT = 40.0F;
   private static final float OUTER_PADDING = 4.0F;
   private static final float HEAD_SIZE = 25.0F;
   private static final float HEAD_CONTENT_GAP = 4.0F;
   private static final float CONTENT_PADDING = 6.0F;
   private static final float EQUIPMENT_ICON_SIZE = 6.0F;
   private static final float EQUIPMENT_GAP = 3.0F;
   private static final float MIN_CONTENT_WIDTH = 70.0F;
   private static final float MIN_PANEL_WIDTH = 100.0F;
   private static final float NAME_HEALTH_GAP = 10.0F;
   private static final float EQUIPMENT_COUNT = 6.0F;
   private static final float EQUIPMENT_GAP_COUNT = 5.0F;
   private static final float HEAD_ALPHA_SCALE = 255.0F;
   private static final float LABEL_Y_OFFSET = 3.0F;
   private static final float PANEL_ALPHA_SCALE = 255.0F;
   private static final float INNER_FILL_ALPHA = 3.0F;
   private static final float INNER_OUTLINE_ALPHA = 5.0F;
   private static final float LABEL_ALPHA_SCALE = 255.0F;
   private static final String HEALTH_SUFFIX = "hp";
   private static final float EQUIPMENT_ALPHA_SCALE = 255.0F;
   private static final float PLACEHOLDER_ALPHA_SCALE = 255.0F;
   private static final float PLACEHOLDER_FONT_SIZE = 5.0F;
   private static final String PLACEHOLDER_GLYPH = "L";
   private static final float HEALTH_BAR_ALPHA_SCALE = 255.0F;
   private static final float HEALTH_TRACK_ALPHA = 18.0F;
   private static final float MIN_ABSORPTION_PROGRESS = 0.01F;
   private static final float SKIN_TRANSITION_COMPLETE = 0.999F;
   private static final float PREVIOUS_SKIN_SLIDE_DISTANCE = 5.0F;
   private static final float CURRENT_SKIN_SLIDE_DISTANCE = 5.0F;
   private static final float FACE_U0 = 0.125F;
   private static final float FACE_V0 = 0.125F;
   private static final float FACE_U1 = 0.25F;
   private static final float FACE_V1 = 0.25F;
   private static final float HAT_U0 = 0.625F;
   private static final float HAT_V0 = 0.125F;
   private static final float HAT_U1 = 0.75F;
   private static final float HAT_V1 = 0.25F;
   private static final float HIDE_SCALE_EXTRA = 0.11F;
   private static final long ANIMATION_DURATION_MILLIS = 220L;
   private static final long WIDTH_DURATION_MILLIS = 120L;
   private static final long HEALTH_TEXT_DURATION_MILLIS = 240L;
   private static final float HEALTH_SLIDE_DISTANCE = 4.0F;
   private static final long UNKNOWN_DEATH_AGE_MILLIS = -1L;
   private static final long DEATH_VISIBLE_MILLIS = 1600L;
   private static final long DEATH_TARGET_GRACE_MILLIS = 400L;
   private static final long TARGET_KEEP_MILLIS = 400L;
   private static final float MIN_BACKEND_VISIBILITY = 0.01F;
   private static final float BACKEND_HEIGHT = 41.0F;
   private static final String SPARKS_OPTION_KEY = "sparks";
   private static final String POPS_OPTION_KEY = "pops";
   private static final String POPS_OPTION_LABEL = "Счётчик сбитых тотемов";
   private static final String POPS_OPTION_ID = "pops";
   private static final String SPARKS_OPTION_LABEL = "Искры при ударе";
   private static final String SPARKS_OPTION_ID = "sparks";

   @Override
   public void render(sg.UiRenderBackend backend) {
      Player currentTarget = this.currentTarget();
      long nowMillis = System.currentTimeMillis();
      if (currentTarget != null) {
         this.target = currentTarget;
         this.lastTargetMillis = nowMillis;
      }

      long deathAgeMillis = this.target == null ? UNKNOWN_DEATH_AGE_MILLIS : sg.PlayerCombatStats.millisSinceDeath(this.target);
      boolean dead = deathAgeMillis >= 0L;
      boolean recentDeath = dead
         && deathAgeMillis < DEATH_VISIBLE_MILLIS
         && this.lastTargetMillis >= nowMillis - deathAgeMillis - DEATH_TARGET_GRACE_MILLIS;
      boolean recentTarget = recentDeath
         || this.target != null && this.target.isAlive() && !this.target.isRemoved() && nowMillis - this.lastTargetMillis < TARGET_KEEP_MILLIS;
      boolean visible = currentTarget != null && (!dead || recentDeath)
         || recentTarget;
      float springValue = visible ? this.showSpring.update(1.0F) : this.hideSpring.update(0.0F);
      if (visible) {
         this.hideSpring.snapTo(springValue);
      } else {
         this.showSpring.snapTo(springValue);
      }

      float visibility = Math.max(0.0F, Math.min(1.0F, springValue));
      if (this.target != null && !(visibility <= MIN_BACKEND_VISIBILITY)) {
         sg.HudDragState dragState = this.getDragState();

         for (int index = 0; index < EQUIPMENT_SLOTS.size(); index++) {
            ItemStack stack = this.target.getItemBySlot(EQUIPMENT_SLOTS.get(index));
            this.equipmentPayloads[index] = stack != null && !stack.isEmpty()
               ? stack
               : null;
         }

         float[] health = ClientWorldUtils.getHealth(this.target);
         float x = dragState.getRenderX();
         float y = dragState.getRenderY();
         float height = BACKEND_HEIGHT;
         float previousWidth = this.backendWidth;
         this.backendRenderer
            .beginReveal(
               backend,
               x,
               y,
               previousWidth,
               springValue,
               visible
            );

         try {
            this.backendRenderer.setParticlesEnabled(this.getBooleanPreference(SPARKS_OPTION_KEY, true));
            int totemPops = this.getBooleanPreference(POPS_OPTION_KEY, true) ? sg.PlayerCombatStats.getTotemPops(this.target) : 0;
            this.backendWidth = this.backendRenderer
               .render(
                  backend,
                  x,
                  y,
                  new sg.TargetHudRenderer.Data(
                     this.target.getName().getString(),
                     dead ? 0.0F : health[0],
                     health[1],
                     0.0F,
                     this.playerSkin(this.target),
                     this.equipmentPayloads,
                     totemPops,
                     TOTEM_STACK,
                     dead
                  )
               );
            dragState.resize(this.backendWidth, height);
         } finally {
            this.backendRenderer.endReveal(backend, x, y, previousWidth);
         }
      }
   }

   private void renderEquipmentSlot(
      EquipmentSlot slot,
      ItemStack stack,
      float x,
      float y,
      float size,
      float scale,
      float alpha
   ) {
      Animation animation = this.equipmentAnimations.computeIfAbsent(slot, equipmentAnimationSlot -> this.createAnimation());
      boolean equipped = stack != null && !stack.isEmpty();
      if (equipped) {
         this.previousEquipment.put(slot, stack.copy());
      }

      animation.animateTo(equipped ? 1.0F : 0.0F);
      float revealProgress = animation.getValue();
      int itemAlpha = Math.round(EQUIPMENT_ALPHA_SCALE * alpha * revealProgress);
      int placeholderAlpha = Math.round(PLACEHOLDER_ALPHA_SCALE * alpha * (1.0F - revealProgress));
      if (placeholderAlpha > 2) {
         Fonts.ICONS_NEW
            .get(PLACEHOLDER_FONT_SIZE * scale)
            .drawStringCenteredBoth(
               PLACEHOLDER_GLYPH,
               x + size / 2.0F,
               y + size / 2.0F,
               ColorUtils.argb(104, 105, 105, placeholderAlpha)
            );
      }

      ItemStack renderedStack = equipped ? stack : this.previousEquipment.get(slot);
      if (renderedStack != null && !renderedStack.isEmpty() && itemAlpha > 2) {
         sg.ShaderGuiDrawing.ItemTexture.draw(
            sg.HudEditor.getInstance().getGraphics(),
            renderedStack,
            x,
            y,
            size,
            ColorUtils.argb(255, 255, 255, itemAlpha)
         );
      }
   }

   private Animation createAnimation() {
      return new Animation(Easing.CUBIC_OUT, ANIMATION_DURATION_MILLIS);
   }

   private float healthSuffixWidth(float fontSize) {
      if (this.cachedHealthFontSize != fontSize) {
         this.healthSuffixWidth = Fonts.SUS_MEDIUM.get(fontSize).stringWidth(MEASURE_HEALTH_SUFFIX);
         this.cachedHealthFontSize = fontSize;
      }

      return this.healthSuffixWidth;
   }

   private List<EquipmentSlot> equipmentSlots() {
      return EQUIPMENT_SLOTS;
   }

   @sg.HudUpdate
   @Override
   public void renderImmediate() {
      Player currentTarget = this.currentTarget();
      if (currentTarget != null) {
         this.target = currentTarget;
      }

      this.immediateVisibility.animateTo(currentTarget == null ? 0.0F : 1.0F);
      float visibility = this.immediateVisibility.getValue();
      if (this.target != null && !(visibility <= MIN_IMMEDIATE_VISIBILITY)) {
         this.renderTarget(this.target, visibility);
      }
   }

   @Override
   public List<sg.HudWidgetContextMenu.Option> createSettingsOptions() {
      return List.of(this.createBooleanOption(POPS_OPTION_LABEL, POPS_OPTION_ID, true), this.createBooleanOption(SPARKS_OPTION_LABEL, SPARKS_OPTION_ID, true));
   }

   private float healthLabelWidth(String health, float fontSize) {
      return this.healthText.measureAnimatedWidth(Fonts.SUS_MEDIUM, fontSize, health) + this.healthSuffixWidth(fontSize);
   }

   private float visibilityScale(float visibility) {
      return 1.0F + (1.0F - visibility) * HIDE_SCALE_EXTRA;
   }

   private void renderSkinTexture(
      ResourceLocation skin,
      float x,
      float y,
      float size,
      float radius,
      int alphaByte
   ) {
      if (skin != null && alphaByte > 2) {
         int textureId = mc.getTextureManager().getTexture(skin).getId();
         int tint = ColorUtils.argb(255, 255, 255, alphaByte);
         sg.ShaderGuiDrawing.RoundedTexture.draw(
            textureId,
            x,
            y,
            size,
            size,
            radius,
            tint,
            FACE_U0,
            FACE_V0,
            FACE_U1,
            FACE_V1
         );
         sg.ShaderGuiDrawing.RoundedTexture.draw(
            textureId,
            x,
            y,
            size,
            size,
            radius,
            tint,
            HAT_U0,
            HAT_V0,
            HAT_U1,
            HAT_V1
         );
      }
   }

   public TargetHud() {
      super(MODULE_NAME, Category.Render, -1, INITIAL_X, INITIAL_Y, INITIAL_WIDTH, INITIAL_HEIGHT);
      this.nameText = new sg.SlidingTextRenderer(Easing.CUBIC_OUT, NAME_TEXT_DURATION_MILLIS, NAME_SLIDE_DISTANCE);
      this.skinAnimation = new Animation(Easing.CUBIC_OUT, SKIN_DURATION_MILLIS);
      this.equipmentAnimations = new EnumMap<>(EquipmentSlot.class);
      this.previousEquipment = new EnumMap<>(EquipmentSlot.class);
      this.cachedHealthFontSize = INITIAL_HEALTH_FONT_SIZE;
      this.backendRenderer = new sg.TargetHudRenderer();
      this.showSpring = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.UNDERDAMPED_380MS, 0.0F);
      this.hideSpring = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_400MS, 0.0F);
      this.lastTargetMillis = INITIAL_TARGET_MILLIS;
      this.equipmentPayloads = new Object[6];
      this.backendWidth = INITIAL_BACKEND_WIDTH;
   }

   @Override
   public int getIconCode() {
      return 110;
   }

   private void renderHealthBar(
      Player player,
      float x,
      float y,
      float width,
      float height,
      float alpha
   ) {
      float maxHealth = Math.max(1.0F, player.getMaxHealth());
      float health = Math.min(ClientWorldUtils.getHealth(player)[0], maxHealth);
      float absorption = Math.max(0, 0);
      this.healthAnimation.animateTo(health / maxHealth);
      this.absorptionAnimation.animateTo(Math.min(absorption / maxHealth, 1.0F));
      int alphaByte = Math.round(HEALTH_BAR_ALPHA_SCALE * alpha);
      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y,
         width,
         height,
         height / 2.0F,
         ColorUtils.argb(255, 255, 255, Math.round(HEALTH_TRACK_ALPHA * alpha))
      );
      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y,
         width * this.healthAnimation.getValue(),
         height,
         height / 2.0F,
         this.themeRenderer.accentColor(alphaByte)
      );
      if (this.absorptionAnimation.getValue() > MIN_ABSORPTION_PROGRESS) {
         sg.ShaderGuiDrawing.Rounded.draw(
            x,
            y,
            width * this.absorptionAnimation.getValue(),
            height,
            height / 2.0F,
            ColorUtils.argb(255, 255, 0, alphaByte)
         );
      }
   }

   private Animation createWidthAnimation() {
      long durationMillis = WIDTH_DURATION_MILLIS;
      return new Animation(Easing.CUBIC_OUT, durationMillis);
   }

   private void resetRenderState() {
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableDepthTest();
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
   }

   private void renderContent(
      Player player,
      float alpha,
      float scale,
      float fontSize,
      float panelRadius,
      float innerRadius,
      float height,
      float padding,
      float headSize,
      float contentPadding,
      float itemSize,
      float itemGap,
      float healthBarHeight,
      float x,
      float y,
      float width,
      float contentX,
      float contentY,
      float contentWidth,
      float contentHeight,
      String name,
      String health
   ) {
      this.themeRenderer.updateMaterialStyle(alpha);
      this.renderPanel(x, y, width, height, panelRadius, alpha);
      this.renderPlayerHead(
         player,
         x + padding,
         y + padding,
         contentHeight,
         innerRadius,
         Math.round(HEAD_ALPHA_SCALE * alpha)
      );
      this.renderInnerPanel(contentX, contentY, contentWidth, contentHeight, innerRadius, alpha);
      this.panelRenderer.clipTransformedRect(contentX, contentY, contentWidth, contentHeight);
      this.renderNameAndHealth(
         name,
         health,
         contentX + contentPadding,
         contentY + contentPadding + LABEL_Y_OFFSET * scale,
         contentWidth - contentPadding * 2.0F,
         scale,
         fontSize,
         alpha
      );
      this.panelRenderer.clearScissor();
      this.renderEquipment(
         player,
         contentX + contentPadding,
         contentY + contentHeight - contentPadding - itemSize,
         itemSize,
         itemGap,
         scale,
         alpha
      );
      this.renderHealthBar(
         player,
         x + padding + 1.0F * scale,
         y + height - padding - healthBarHeight - 1.0F * scale,
         width - padding * 2.0F - 2.0F * scale,
         healthBarHeight,
         alpha
      );
   }

   private void renderEquipment(
      Player player,
      float x,
      float y,
      float itemSize,
      float itemGap,
      float scale,
      float alpha
   ) {
      float[] cursorX = new float[]{x};
      EQUIPMENT_SLOTS.forEach(
         slot -> {
            this.renderEquipmentSlot(
               slot,
               player.getItemBySlot(slot),
               cursorX[0],
               y,
               itemSize,
               scale,
               alpha
            );
            cursorX[0] += itemSize + itemGap;
         }
      );
   }

   private void renderPanel(
      float x,
      float y,
      float width,
      float height,
      float radius,
      float alpha
   ) {
      int alphaByte = Math.round(PANEL_ALPHA_SCALE * alpha);
      this.themeRenderer.drawMaterialPanel(x, y, width, height, radius, alpha);
      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y,
         width,
         height,
         radius,
         this.themeRenderer.panelFill(alphaByte)
      );
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         x,
         y,
         width,
         height,
         radius,
         this.themeRenderer.panelOutline(alphaByte),
         1.0F
      );
   }

   private void renderSkinTransition(
      ResourceLocation previousSkin,
      ResourceLocation currentSkin,
      float x,
      float y,
      float size,
      float radius,
      int alphaByte,
      float progress
   ) {
      float scale = this.getImmediateRenderScale();
      this.panelRenderer.clipTransformedRect(x, y, size, size);
      if (previousSkin != null && !previousSkin.equals(currentSkin) && progress < SKIN_TRANSITION_COMPLETE) {
         this.renderSkinTexture(
            previousSkin,
            x,
            y + PREVIOUS_SKIN_SLIDE_DISTANCE * scale * progress,
            size,
            radius,
            Math.round(alphaByte * (1.0F - progress))
         );
      }

      this.renderSkinTexture(
         currentSkin,
         x,
         y - CURRENT_SKIN_SLIDE_DISTANCE * scale * (1.0F - progress),
         size,
         radius,
         Math.round(alphaByte * progress)
      );
      this.panelRenderer.clearScissor();
   }

   private void renderPlayerHead(
      Player player,
      float x,
      float y,
      float size,
      float radius,
      int alphaByte
   ) {
      ResourceLocation skin = this.playerSkin(player);
      if (this.currentSkin == null) {
         this.currentSkin = skin;
         this.previousSkin = skin;
         this.skinAnimation.snapTo(1.0F);
      }

      if (!skin.equals(this.currentSkin)) {
         this.previousSkin = this.currentSkin;
         this.currentSkin = skin;
         this.skinAnimation.snapTo(0.0F);
      }

      this.skinAnimation.animateTo(1.0F);
      this.renderSkinTransition(
         this.previousSkin,
         this.currentSkin,
         x,
         y,
         size,
         radius,
         alphaByte,
         this.skinAnimation.getValue()
      );
   }

   private String healthLabel(Player player) {
      return String.valueOf(Math.round(ClientWorldUtils.getHealth(player)[0]));
   }

   private ResourceLocation playerSkin(Player player) {
      return player instanceof AbstractClientPlayer clientPlayer
         ? clientPlayer.getSkin().texture()
         : mc.player.getSkin().texture();
   }

   private Player currentTarget() {
      if (mc.player == null) {
         return null;
      } else {
         KillAura killAura = KillAura.INSTANCE.get();
         if (killAura != null
            && killAura.isActiveForPrimarySession()
            && killAura.getTarget() instanceof Player auraTarget
            && auraTarget.isAlive()
            && auraTarget != mc.player) {
            return auraTarget;
         } else if (mc.hitResult instanceof EntityHitResult entityHit
            && entityHit.getEntity() instanceof Player hitPlayer) {
            return hitPlayer;
         } else {
            return mc.screen instanceof ChatScreen ? mc.player : null;
         }
      }
   }

   private void renderTarget(Player player, float alpha) {
      float scale = this.getImmediateRenderScale();
      float fontSize = FONT_SIZE * scale;
      this.panelRenderer.setScale(scale);
      sg.HudDragState dragState = this.getDragState();
      float panelRadius = PANEL_RADIUS * scale;
      float innerRadius = INNER_RADIUS * scale;
      float height = PANEL_HEIGHT * scale;
      float padding = OUTER_PADDING * scale;
      float headSize = HEAD_SIZE * scale;
      float headContentGap = HEAD_CONTENT_GAP * scale;
      float contentPadding = CONTENT_PADDING * scale;
      float itemSize = EQUIPMENT_ICON_SIZE * scale;
      float itemGap = EQUIPMENT_GAP * scale;
      float healthBarHeight = 2.0F * scale;
      float minContentWidth = MIN_CONTENT_WIDTH * scale;
      float minPanelWidth = MIN_PANEL_WIDTH * scale;
      float nameHealthGap = NAME_HEALTH_GAP * scale;
      String name = player.getName().getString();
      String health = this.healthLabel(player);
      float labelWidth = Fonts.SUS_MEDIUM.get(fontSize).stringWidth(name)
         + nameHealthGap
         + this.healthLabelWidth(health, fontSize);
      float equipmentWidth = itemSize * EQUIPMENT_COUNT + itemGap * EQUIPMENT_GAP_COUNT;
      float contentWidth = Math.max(labelWidth, equipmentWidth);
      float innerWidth = Math.max(minContentWidth, contentWidth + contentPadding * 2.0F);
      float desiredWidth = Math.max(
         minPanelWidth,
         padding * 2.0F + headSize + headContentGap + innerWidth
      );
      if (this.widthAnimation.getValue() == 0.0F) {
         this.widthAnimation.snapTo(desiredWidth);
      }

      this.widthAnimation.animateTo(desiredWidth);
      float x = dragState.getRenderX();
      float y = dragState.getRenderY();
      float width = this.widthAnimation.getValue();
      float contentX = x
         + padding
         + headSize
         + headContentGap;
      float contentY = y + padding;
      float renderContentWidth = width
         - padding * 2.0F
         - headSize
         - headContentGap;
      float contentHeight = height
         - padding * 2.0F
         - headContentGap
         - healthBarHeight;
      dragState.resize(width, height);
      GuiTransform.pushScale(
         x + width / 2.0F,
         y + height / 2.0F,
         this.visibilityScale(alpha)
      );

      try {
         this.renderContent(
            player,
            alpha,
            scale,
            fontSize,
            panelRadius,
            innerRadius,
            height,
            padding,
            headSize,
            contentPadding,
            itemSize,
            itemGap,
            healthBarHeight,
            x,
            y,
            width,
            contentX,
            contentY,
            renderContentWidth,
            contentHeight,
            name,
            health
         );
      } finally {
         GuiTransform.pop();
      }
   }

   private void renderInnerPanel(
      float x,
      float y,
      float width,
      float height,
      float radius,
      float alpha
   ) {
      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y,
         width,
         height,
         radius,
         ColorUtils.argb(255, 255, 255, Math.round(INNER_FILL_ALPHA * alpha))
      );
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         x,
         y,
         width,
         height,
         radius,
         ColorUtils.argb(255, 255, 255, Math.round(INNER_OUTLINE_ALPHA * alpha)),
         1.0F
      );
   }

   private sg.RollingTextRenderer createHealthText() {
      return new sg.RollingTextRenderer(Easing.CUBIC_OUT, HEALTH_TEXT_DURATION_MILLIS, HEALTH_SLIDE_DISTANCE);
   }

   private void renderNameAndHealth(
      String name,
      String health,
      float x,
      float y,
      float width,
      float scale,
      float fontSize,
      float alpha
   ) {
      int alphaByte = Math.round(LABEL_ALPHA_SCALE * alpha);
      float healthX = x + width - this.healthLabelWidth(health, fontSize);
      float textY = sg.ExpandablePanelRenderer.textBaseline(y, fontSize);
      this.nameText
         .renderLeft(
            Fonts.SUS_MEDIUM,
            fontSize,
            name,
            x,
            textY,
            this.themeRenderer.white(alphaByte)
         );
      this.healthText
         .render(
            Fonts.SUS_MEDIUM,
            fontSize,
            health,
            healthX,
            textY,
            ColorUtils.argb(255, 255, 255, alphaByte)
         );
      Fonts.SUS_MEDIUM
         .get(fontSize)
         .drawStringVerticallyCentered(
            HEALTH_SUFFIX,
            healthX + this.healthText.measureAnimatedWidth(Fonts.SUS_MEDIUM, fontSize, health),
            textY,
            ColorUtils.argb(200, 200, 200, alphaByte)
         );
   }
}
