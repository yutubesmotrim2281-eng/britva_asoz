package britva.client.module.impl.hud;

import britva.client.module.api.Category;
import britva.client.module.api.HudElementModule;
import britva.client.module.impl.render.HUD;
import britva.client.render.ColorUtils;
import britva.client.render.font.Fonts;
import britva.client.ui.theme.ThemeRenderer;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import sg.HudUpdate;
import sg.RoundedRectMeshBatch;
import sg.HudWidgetContextMenu;
import sg.RoundedOutlineMeshBatch;
import sg.HudEditor;
import sg.ArmorWidgetRenderer;
import sg.HudDragState;
import sg.UiRenderBackend;
import sg.ShaderGuiDrawing;

public class ArmorList extends HudElementModule {
   private final ThemeRenderer themeRenderer = new ThemeRenderer();
   private final Map<EquipmentSlot, Animation> slotAnimations = new EnumMap<>(EquipmentSlot.class);
   private final Map<EquipmentSlot, ItemStack> previousStacks = new EnumMap<>(EquipmentSlot.class);
   private final Animation orientationAnimation = this.createAnimation();
   private static final List<EquipmentSlot> ARMOR_SLOTS = List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);
   private final sg.ArmorWidgetRenderer backendRenderer = new sg.ArmorWidgetRenderer();
   private final Object[] itemPayloads = new Object[4];
   private final float[] durabilityFractions = new float[4];
   private final float[] renderedSize = new float[2];
   private static final String MODULE_NAME = "ArmorList";
   private static final float INITIAL_X = 856.0F;
   private static final float INITIAL_Y = 445.0F;
   private static final float INITIAL_WIDTH = 97.0F;
   private static final float INITIAL_HEIGHT = 30.0F;
   private static final float PANEL_RADIUS = 8.0F;
   private static final float SLOT_RADIUS = 4.5F;
   private static final float PADDING = 4.0F;
   private static final float SLOT_GAP = 3.0F;
   private static final float SLOT_WIDTH = 20.0F;
   private static final float SLOT_HEIGHT = 22.0F;
   private static final String IMMEDIATE_VERTICAL_MODE = "Vertical";
   private static final float SLOT_FILL_ALPHA = 3.0F;
   private static final float PANEL_ALPHA_SCALE = 255.0F;
   private static final float ITEM_ALPHA_SCALE = 255.0F;
   private static final float PLACEHOLDER_ALPHA = 155.0F;
   private static final float OUTLINE_ALPHA = 5.0F;
   private static final float PLACEHOLDER_FONT_SIZE = 7.0F;
   private static final String PLACEHOLDER_GLYPH = "L";
   private static final float ITEM_ICON_SIZE = 8.0F;
   private static final float DURABILITY_SIDE_PADDING = 6.0F;
   private static final float DURABILITY_TOTAL_PADDING = 12.0F;
   private static final float DURABILITY_ALPHA_SCALE = 255.0F;
   private static final long ANIMATION_DURATION_MILLIS = 220L;
   private static final float EMPTY_DURABILITY = -1.0F;
   private static final float UNDAMAGEABLE_DURABILITY = -1.0F;
   private static final String BACKEND_VERTICAL_MODE = "Vertical";
   private static final String VERTICAL_OPTION_LABEL = "Столбиком";
   private static final String VERTICAL_OPTION_MODE = "Vertical";
   private static final String HORIZONTAL_OPTION_MODE = "Horizontal";
   private static final String SELECTED_VERTICAL_MODE = "Vertical";

   private Animation createAnimation() {
      return new Animation(Easing.CUBIC_OUT, ANIMATION_DURATION_MILLIS);
   }

   @Override
   public List<sg.HudWidgetContextMenu.Option> createSettingsOptions() {
      HUD hud = HUD.INSTANCE.get();
      return List.of(
         new sg.HudWidgetContextMenu.Option(
            VERTICAL_OPTION_LABEL,
            () -> hud.armorLayout.isSelected(SELECTED_VERTICAL_MODE),
            vertical -> hud.armorLayout.setValue(vertical ? VERTICAL_OPTION_MODE : HORIZONTAL_OPTION_MODE)
         )
      );
   }

   private float slotY(
      float origin,
      float padding,
      float slotSize,
      float gap,
      int index,
      float verticalProgress
   ) {
      return this.interpolate(
         origin + padding,
         origin + padding + (slotSize + gap) * index,
         verticalProgress
      );
   }

   private float slotX(
      float origin,
      float padding,
      float slotSize,
      float gap,
      int index,
      float verticalProgress
   ) {
      return this.interpolate(
         origin + padding + (slotSize + gap) * index,
         origin + padding,
         verticalProgress
      );
   }

   private void renderDurability(
      ItemStack stack,
      float x,
      float y,
      float width,
      float height,
      int alphaByte
   ) {
      float durability = Mth.clamp(
         1.0F - (float)stack.getDamageValue() / Math.max(1, stack.getMaxDamage()), 0.0F, 1.0F
      );
      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y,
         width,
         height,
         height / 2.0F,
         ColorUtils.argb(255, 255, 255, Math.round(18 * alphaByte / DURABILITY_ALPHA_SCALE))
      );
      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y,
         width * durability,
         height,
         height / 2.0F,
         this.themeRenderer.accentColor(alphaByte)
      );
   }

   private float interpolate(float from, float to, float progress) {
      return from + (to - from) * progress;
   }

   @sg.HudUpdate
   @Override
   public void renderImmediate() {
      float scale = this.getImmediateRenderScale();
      sg.HudDragState dragState = this.getDragState();
      float panelRadius = PANEL_RADIUS * scale;
      float slotRadius = SLOT_RADIUS * scale;
      float padding = PADDING * scale;
      float slotGap = SLOT_GAP * scale;
      float slotWidth = SLOT_WIDTH * scale;
      float slotHeight = SLOT_HEIGHT * scale;
      int slotCount = ARMOR_SLOTS.size();
      boolean vertical = HUD.INSTANCE.get().armorLayout.isSelected(IMMEDIATE_VERTICAL_MODE);
      this.orientationAnimation.animateTo(vertical ? 1.0F : 0.0F);
      float verticalProgress = this.orientationAnimation.getValue();
      float horizontalWidth = padding * 2.0F
         + slotWidth * slotCount
         + slotGap * (slotCount - 1);
      float horizontalHeight = padding * 2.0F + slotHeight;
      float verticalWidth = padding * 2.0F + slotWidth;
      float verticalHeight = padding * 2.0F
         + slotHeight * slotCount
         + slotGap * (slotCount - 1);
      float width = this.interpolate(horizontalWidth, verticalWidth, verticalProgress);
      float height = this.interpolate(horizontalHeight, verticalHeight, verticalProgress);
      float alpha = this.getVisibilityAlpha();
      dragState.resize(width, height);
      this.themeRenderer.updateMaterialStyle(alpha);
      this.renderPanel(
         dragState.getRenderX(),
         dragState.getRenderY(),
         width,
         height,
         panelRadius,
         alpha
      );
      sg.RoundedRectMeshBatch fillBatch = sg.RoundedRectMeshBatch.create();
      int fillColor = ColorUtils.argb(255, 255, 255, Math.round(SLOT_FILL_ALPHA * alpha));

      for (int index = 0; index < slotCount; index++) {
         float slotX = this.slotX(
            dragState.getRenderX(),
            padding,
            slotWidth,
            slotGap,
            index,
            verticalProgress
         );
         float slotY = this.slotY(
            dragState.getRenderY(),
            padding,
            slotHeight,
            slotGap,
            index,
            verticalProgress
         );
         fillBatch.add(
            slotX,
            slotY,
            slotWidth,
            slotHeight,
            slotRadius,
            fillColor
         );
      }

      fillBatch.flush();
      sg.RoundedOutlineMeshBatch outlineBatch = sg.RoundedOutlineMeshBatch.create();

      try (sg.ShaderGuiDrawing.ItemTexture.Batch itemBatch = sg.ShaderGuiDrawing.ItemTexture.beginBatch(
            sg.HudEditor.getInstance().getGraphics()
         )) {
         for (int index = 0; index < slotCount; index++) {
            EquipmentSlot slot = ARMOR_SLOTS.get(index);
            this.renderSlot(
               slot,
               this.equippedStack(slot),
               this.slotX(
                  dragState.getRenderX(),
                  padding,
                  slotWidth,
                  slotGap,
                  index,
                  verticalProgress
               ),
               this.slotY(
                  dragState.getRenderY(),
                  padding,
                  slotHeight,
                  slotGap,
                  index,
                  verticalProgress
               ),
               slotWidth,
               slotHeight,
               slotRadius,
               scale,
               alpha,
               outlineBatch,
               itemBatch
            );
         }
      }

      outlineBatch.flush();
   }

   @Override
   public void render(sg.UiRenderBackend backend) {
      sg.HudDragState dragState = this.getDragState();

      for (int index = 0; index < ARMOR_SLOTS.size(); index++) {
         EquipmentSlot slot = ARMOR_SLOTS.get(index);
         ItemStack stack = this.equippedStack(slot);
         if (stack != null && !stack.isEmpty()) {
            ItemStack cachedStack = this.previousStacks.get(slot);
            if (cachedStack == null || !ItemStack.matches(cachedStack, stack)) {
               this.previousStacks.put(slot, cachedStack = stack.copy());
            }

            this.itemPayloads[index] = cachedStack;
            this.durabilityFractions[index] = stack.isDamageableItem()
               ? Mth.clamp(1.0F - (float)stack.getDamageValue() / Math.max(1, stack.getMaxDamage()), 0.0F, 1.0F)
               : UNDAMAGEABLE_DURABILITY;
         } else {
            this.itemPayloads[index] = null;
            this.durabilityFractions[index] = EMPTY_DURABILITY;
         }
      }

      this.backendRenderer
         .render(
            backend,
            dragState.getRenderX(),
            dragState.getRenderY(),
            this.itemPayloads,
            this.durabilityFractions,
            HUD.INSTANCE.get().armorLayout.isSelected(BACKEND_VERTICAL_MODE),
            this.renderedSize
         );
      dragState.resize(this.renderedSize[0], this.renderedSize[1]);
   }

   private List<EquipmentSlot> armorSlots() {
      return ARMOR_SLOTS;
   }

   public ArmorList() {
      super(MODULE_NAME, Category.Render, -1, INITIAL_X, INITIAL_Y, INITIAL_WIDTH, INITIAL_HEIGHT);
   }

   private void renderSlot(
      EquipmentSlot slot,
      ItemStack stack,
      float x,
      float y,
      float width,
      float height,
      float radius,
      float scale,
      float alpha,
      sg.RoundedOutlineMeshBatch outlineBatch,
      sg.ShaderGuiDrawing.ItemTexture.Batch itemBatch
   ) {
      Animation animation = this.slotAnimations.computeIfAbsent(slot, animationSlot -> this.createAnimation());
      boolean equipped = stack != null && !stack.isEmpty();
      if (equipped) {
         ItemStack cachedStack = this.previousStacks.get(slot);
         if (cachedStack == null || !ItemStack.matches(cachedStack, stack)) {
            this.previousStacks.put(slot, stack.copy());
         }
      }

      animation.animateTo(equipped ? 1.0F : 0.0F);
      float revealProgress = animation.getValue();
      int itemAlpha = Math.round(ITEM_ALPHA_SCALE * alpha * revealProgress);
      int placeholderAlpha = Math.round(PLACEHOLDER_ALPHA * alpha * (1.0F - revealProgress));
      outlineBatch.add(
         x,
         y,
         width,
         height,
         radius,
         ColorUtils.argb(255, 255, 255, Math.round(OUTLINE_ALPHA * alpha)),
         1.0F
      );
      if (placeholderAlpha > 2) {
         Fonts.ICONS_NEW
            .get(PLACEHOLDER_FONT_SIZE * scale)
            .drawStringCenteredBoth(
               PLACEHOLDER_GLYPH,
               x + width / 2.0F,
               y + height / 2.0F,
               ColorUtils.argb(104, 105, 105, placeholderAlpha)
            );
      }

      ItemStack renderedStack = equipped ? stack : this.previousStacks.get(slot);
      if (renderedStack != null && !renderedStack.isEmpty() && itemAlpha > 2) {
         this.renderItem(
            renderedStack,
            x,
            y,
            width,
            height,
            scale,
            itemAlpha,
            itemBatch
         );
      }
   }

   private void renderItem(
      ItemStack stack,
      float x,
      float y,
      float width,
      float height,
      float scale,
      int alphaByte,
      sg.ShaderGuiDrawing.ItemTexture.Batch itemBatch
   ) {
      float iconSize = ITEM_ICON_SIZE * scale;
      float barHeight = 2.0F * scale;
      float iconBarGap = 2.0F * scale;
      float contentHeight = iconSize + iconBarGap + barHeight;
      float iconX = x + (width - iconSize) / 2.0F;
      float iconY = y + (height - contentHeight) / 2.0F;
      itemBatch.draw(
         stack,
         iconX,
         iconY,
         iconSize,
         ColorUtils.argb(255, 255, 255, alphaByte)
      );
      if (stack.isDamageableItem()) {
         this.renderDurability(
            stack,
            x + DURABILITY_SIDE_PADDING * scale,
            iconY + iconSize + iconBarGap,
            width - DURABILITY_TOTAL_PADDING * scale,
            barHeight,
            alphaByte
         );
      }
   }

   @Override
   public int getIconCode() {
      return 99;
   }

   private ItemStack equippedStack(EquipmentSlot slot) {
      return mc.player == null ? ItemStack.EMPTY : mc.player.getItemBySlot(slot);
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
}
