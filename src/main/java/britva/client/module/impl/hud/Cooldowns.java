package britva.client.module.impl.hud;

import britva.client.module.api.Category;
import britva.client.module.api.HudElementModule;
import britva.client.render.ColorUtils;
import britva.client.render.font.Fonts;
import britva.client.ui.theme.ThemeRenderer;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.regex.Pattern;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import sg.HudUpdate;
import sg.RoundedRectMeshBatch;
import sg.HudEditor;
import sg.AnimatedHudListWidget;
import sg.ExpandablePanelRenderer;
import sg.HudDragState;
import sg.UiRenderBackend;
import sg.RollingTextRenderer;
import sg.ShaderGuiDrawing;

public class Cooldowns extends HudElementModule {
   private final ThemeRenderer themeRenderer = new ThemeRenderer();
   private final sg.ExpandablePanelRenderer panelRenderer = new sg.ExpandablePanelRenderer(this.themeRenderer);
   private final Map<ResourceLocation, Animation> revealAnimations = new LinkedHashMap<>();
   private final Map<ResourceLocation, ItemStack> previousStacks = new LinkedHashMap<>();
   private final Map<ResourceLocation, String> previousDurations = new LinkedHashMap<>();
   private final Map<ResourceLocation, sg.RollingTextRenderer> durationTextRenderers = new LinkedHashMap<>();
   private static final sg.ExpandablePanelRenderer.Config config = new sg.ExpandablePanelRenderer.Config(
      Cooldowns.PANEL_RADIUS,
      Cooldowns.INNER_RADIUS,
      Cooldowns.MIN_PANEL_WIDTH,
      Cooldowns.COLLAPSED_HEADER_HEIGHT,
      Cooldowns.EXPANDED_HEADER_HEIGHT,
      Cooldowns.HEADER_PADDING,
      Cooldowns.HEADER_CONTENT_GAP,
      Cooldowns.INNER_GAP,
      Cooldowns.INNER_SIDE_PADDING,
      Cooldowns.INNER_PADDING,
      Cooldowns.ROW_HEIGHT,
      1.0F,
      Cooldowns.CONTENT_GAP,
      Cooldowns.INFO_GAP,
      0.0F
   );
   private final Map<ItemStack, String> itemNameCache = new IdentityHashMap<>();
   private Map<ResourceLocation, ItemStack> cachedCooldowns = new LinkedHashMap<>();
   private long lastRefreshNanos;
   private static final Pattern LEADING_TAG_PATTERN = Pattern.compile(Cooldowns.LEADING_TAG_REGEX);
   private final sg.AnimatedHudListWidget listWidget;
   private final float[] renderedSize;
   private static final String MODULE_NAME = "Cooldowns";
   private static final float INITIAL_X = 717.0F;
   private static final float INITIAL_Y = 164.0F;
   private static final float INITIAL_WIDTH = 78.0F;
   private static final float INITIAL_HEIGHT = 28.0F;
   private static final long INITIAL_REFRESH_NANOS = -1L;
   private static final float FONT_SIZE = 6.0F;
   private static final float ITEM_ICON_SIZE = 8.0F;
   private static final float SEPARATOR_WIDTH = 1.5F;
   private static final String MEASURE_HEADER_TITLE = "Cooldowns";
   private static final String MEASURE_HEADER_ICON = "5";
   private static final String RENDER_HEADER_TITLE = "Cooldowns";
   private static final String RENDER_HEADER_ICON = "5";
   private static final long REFRESH_INTERVAL_NANOS = 4000000L;
   private static final float ALPHA_SCALE = 255.0F;
   private static final float BASE_FONT_SIZE = 6.0F;
   private static final float SEPARATOR_ALPHA = 20.0F;
   private static final long REVEAL_DURATION_MILLIS = 220L;
   private static final String BACKEND_HEADER_TITLE = "Cooldowns";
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
   private static final String LEADING_TAG_REGEX = "^\\s*(?:\\[[^\\]]*\\]\\s*)+";

   @Override
   protected boolean canHideWhenInactive() {
      return true;
   }

   private float measureRowWidth(
      sg.ExpandablePanelRenderer.Config panelConfig,
      ResourceLocation group,
      ItemStack stack,
      String durationText,
      float iconSize,
      float separatorWidth,
      float gap,
      float infoGap,
      float fontSize
   ) {
      return this.panelRenderer
         .widthWithInnerPadding(
            panelConfig,
            iconSize
               + gap
               + separatorWidth
               + gap
               + Fonts.SUS_MEDIUM.get(fontSize).stringWidth(this.itemName(stack))
               + infoGap
               + this.durationTextRenderer(group).measureAnimatedWidth(Fonts.SUS_MEDIUM, fontSize, durationText)
         );
   }

   public Cooldowns() {
      super(MODULE_NAME, Category.Render, -1, INITIAL_X, INITIAL_Y, INITIAL_WIDTH, INITIAL_HEIGHT);
      this.lastRefreshNanos = INITIAL_REFRESH_NANOS;
      this.listWidget = new sg.AnimatedHudListWidget();
      this.renderedSize = new float[2];
   }

   @Override
   public int getIconCode() {
      return 85;
   }

   private String itemName(ItemStack stack) {
      String cachedName = this.itemNameCache.get(stack);
      if (cachedName != null) {
         return cachedName;
      }

      String displayName = stack.getHoverName().getString();
      displayName = LEADING_TAG_PATTERN.matcher(displayName).replaceFirst("").strip();
      this.itemNameCache.put(stack, displayName);
      return displayName;
   }

   @sg.HudUpdate
   @Override
   public void renderImmediate() {
      this.itemNameCache.clear();
      float scale = this.getImmediateRenderScale();
      float fontSize = FONT_SIZE * scale;
      this.panelRenderer.setScale(scale);
      sg.HudDragState dragState = this.getDragState();
      sg.ExpandablePanelRenderer.Config panelConfig = config;
      float iconSize = ITEM_ICON_SIZE * scale;
      float separatorWidth = SEPARATOR_WIDTH * scale;
      float separatorHeight = panelConfig.itemH() * scale / 2.0F;
      float gap = panelConfig.gap() * scale;
      float infoGap = panelConfig.infoGap() * scale;
      Map<ResourceLocation, ItemStack> currentCooldowns = this.activeCooldowns();
      float panelWidth = this.panelRenderer.headerWidth(panelConfig, MEASURE_HEADER_TITLE, MEASURE_HEADER_ICON);
      float totalProgress = 0.0F;
      float totalGapProgress = 0.0F;
      float previousProgress = 0.0F;
      int rowCount = 0;

      for (ResourceLocation group : currentCooldowns.keySet()) {
         this.revealAnimations.computeIfAbsent(group, revealGroup -> this.createRevealAnimation());
      }

      for (Entry<ResourceLocation, Animation> animationEntry : this.revealAnimations.entrySet()) {
         ResourceLocation group = animationEntry.getKey();
         Animation animation = animationEntry.getValue();
         boolean active = currentCooldowns.containsKey(group);
         animation.animateTo(active ? 1.0F : 0.0F);
         float revealProgress = this.panelRenderer.revealProgress(animation, active, panelConfig);
         if (!(revealProgress <= panelConfig.showAt())) {
            ItemStack stack = active
               ? currentCooldowns.get(group)
               : this.previousStacks.get(group);
            if (stack != null) {
               panelWidth = Math.max(
                  panelWidth,
                  this.measureRowWidth(
                     panelConfig,
                     group,
                     stack,
                     active
                        ? this.formatDuration(stack)
                        : this.previousDurations.getOrDefault(group, this.formatDuration(stack)),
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

         for (Entry<ResourceLocation, Animation> animationEntry : this.revealAnimations.entrySet()) {
            ResourceLocation group = animationEntry.getKey();
            Animation animation = animationEntry.getValue();
            boolean active = currentCooldowns.containsKey(group);
            float revealProgress = this.panelRenderer.revealProgress(animation, active, panelConfig);
            if (!(revealProgress <= panelConfig.showAt()) && this.previousStacks.get(group) != null) {
               ItemStack stack = currentCooldowns.getOrDefault(
                  group, this.previousStacks.get(group)
               );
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
                  group,
                  stack,
                  active
                     ? this.formatDuration(stack)
                     : this.previousDurations.getOrDefault(group, this.formatDuration(stack)),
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

   private Map<ResourceLocation, ItemStack> activeCooldowns() {
      long nowNanos = System.nanoTime();
      if (nowNanos - this.lastRefreshNanos < REFRESH_INTERVAL_NANOS) {
         return this.cachedCooldowns;
      } else {
         this.lastRefreshNanos = nowNanos;
         Map<ResourceLocation, ItemStack> cooldowns = new LinkedHashMap<>();
         if (mc.player == null) {
            this.cachedCooldowns = cooldowns;
            return cooldowns;
         } else {
            Inventory inventory = mc.player.getInventory();
            inventory.items.forEach(stack -> this.appendCooldown(cooldowns, stack));
            inventory.armor.forEach(stack -> this.appendCooldown(cooldowns, stack));
            inventory.offhand.forEach(stack -> this.appendCooldown(cooldowns, stack));
            this.cachedCooldowns = cooldowns;
            return cooldowns;
         }
      }
   }

   private String formatDuration(ItemStack stack) {
      int ticks = this.cooldownTicks(stack);
      int seconds = Math.max(1, (ticks + 19) / 20);
      int minutes = seconds / 60;
      int remainderSeconds = seconds % 60;
      if (minutes == 0) {
         return seconds + "s";
      } else {
         return remainderSeconds == 0 ? minutes + "m" : minutes + "m " + remainderSeconds + "s";
      }
   }

   private int cooldownTicks(ItemStack stack) {
      return mc.player == null ? 0 : mc.player.getCooldowns().getCooldownTicks(stack, 0.0F);
   }

   private boolean hasCooldown(ItemStack stack) {
      return mc.player != null && stack != null && !stack.isEmpty()
         ? mc.player.getCooldowns().isOnCooldown(stack) || this.cooldownTicks(stack) > 0
         : false;
   }

   private void appendCooldown(Map<ResourceLocation, ItemStack> cooldowns, ItemStack stack) {
      if (this.hasCooldown(stack)) {
         ResourceLocation group = null;
         if (mc.player != null) {
            group = mc.player.getCooldowns().getCooldownGroup(stack);
         }

         cooldowns.putIfAbsent(group, stack);
         this.previousStacks.put(group, stack.copy());
         this.previousDurations.put(group, this.formatDuration(stack));
      }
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
      ResourceLocation group,
      ItemStack stack,
      String durationText,
      float revealProgress,
      sg.RoundedRectMeshBatch separatorBatch
   ) {
      float centerY = y + height * revealProgress / 2.0F;
      float textY = sg.ExpandablePanelRenderer.textBaseline(centerY, fontSize);
      float cursorX = x;
      int alphaByte = Math.round(ALPHA_SCALE * revealProgress);
      String itemName = this.itemName(stack);
      sg.RollingTextRenderer durationRenderer = this.durationTextRenderer(group);
      float nameWidth = Fonts.SUS_MEDIUM.get(fontSize).stringWidth(itemName);
      float durationWidth = durationRenderer.measureAnimatedWidth(Fonts.SUS_MEDIUM, fontSize, durationText);
      sg.ShaderGuiDrawing.ItemTexture.draw(
         sg.HudEditor.getInstance().getGraphics(),
         stack,
         cursorX,
         centerY - iconSize / 2.0F,
         iconSize,
         ColorUtils.argb(255, 255, 255, alphaByte)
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
         .drawStringVerticallyCentered(itemName, cursorX, textY, this.themeRenderer.white(alphaByte));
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

   @Override
   protected boolean hasVisibleContent() {
      return !this.activeCooldowns().isEmpty();
   }

   private Animation createRevealAnimation() {
      return new Animation(Easing.CUBIC_OUT, REVEAL_DURATION_MILLIS);
   }

   private sg.RollingTextRenderer durationTextRenderer(ResourceLocation group) {
      return this.durationTextRenderers.computeIfAbsent(group, durationGroup -> new sg.RollingTextRenderer(Easing.CUBIC_OUT, TEXT_DURATION_MILLIS, TEXT_SLIDE_DISTANCE));
   }

   @Override
   public void render(sg.UiRenderBackend backend) {
      this.itemNameCache.clear();
      sg.HudDragState dragState = this.getDragState();
      this.listWidget.beginFrame();
      if (mc.player != null) {
         for (Entry<ResourceLocation, ItemStack> entry : this.activeCooldowns().entrySet()) {
            ItemStack stack = entry.getValue();
            this.listWidget
               .row(String.valueOf(entry.getKey()))
               .item(stack)
               .label(this.itemName(stack))
               .value(this.formatDuration(stack));
         }
      }

      this.listWidget
         .render(
            backend, dragState.getRenderX(), dragState.getRenderY(), BACKEND_HEADER_TITLE, 85, this.renderedSize
         );
      dragState.resize(this.renderedSize[0], this.renderedSize[1]);
   }
}
