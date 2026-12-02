package britva.client.ui.setting;

import sg.SettingComponentFactory;
import sg.UiOpacityLayer;
import sg.ShaderGuiDrawing;
import sg.ClickGuiLayout;

import britva.client.module.api.Module;
import britva.client.module.api.Setting;
import britva.client.render.ColorUtils;
import britva.client.render.GuiTransform;
import britva.client.render.font.Fonts;
import britva.client.ui.setting.SettingComponent;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;

public final class ModuleSettingsPanel {
   private final Animation openAnimation;
   private final List<SettingComponent<?>> components;
   private final sg.UiOpacityLayer opacityLayer;
   private final sg.ClickGuiLayout layout;
   private Module currentModule;
   private Module pendingModule;
   private float x;
   private float y;
   private float pendingX;
   private float pendingY;
   private float height;
   private boolean closing;
   private GuiGraphics graphics;
   private static final long OPEN_DURATION_MILLIS = 360L;
   private static final float MIN_RENDER_ALPHA = 0.01F;
   private static final float PANEL_WIDTH = 148.0F;
   private static final float SEPARATOR_CORNER_RADIUS = 0.5F;
   private static final float MATERIAL_CORNER_RADIUS = 8.0F;
   private static final float FILL_CORNER_RADIUS = 8.0F;
   private static final float OUTLINE_CORNER_RADIUS = 8.0F;
   private static final float OUTLINE_THICKNESS = 0.5F;
   private static final float CLOSED_THRESHOLD = 0.01F;
   private static final float MIN_SEPARATOR_GAP = 0.01F;
   private static final float GROUP_FONT_SIZE = 5.0F;
   private static final float GROUP_TEXT_PADDING = 5.0F;
   private static final float GROUP_ALPHA_SCALE = 255.0F;
   private static final float LEFT_GROUP_LINE_Y_OFFSET = 0.5F;
   private static final float LEFT_GROUP_LINE_RADIUS = 0.5F;
   private static final float RIGHT_GROUP_LINE_Y_OFFSET = 0.5F;
   private static final float RIGHT_GROUP_LINE_RADIUS = 0.5F;
   private static final float OPEN_SCALE_EXTRA = 0.11F;
   private static final float HORIZONTAL_PADDING = 8.0F;
   private static final float VERTICAL_PADDING = 8.0F;
   private static final float ITEM_GAP = 14.0F;
   private static final float ITEM_SEPARATOR_Y_OFFSET = 0.5F;
   private static final float ITEM_SEPARATOR_ALPHA_SCALE = 255.0F;

   public boolean mouseClicked(float mouseX, float mouseY, int button) {
      if (this.currentModule != null && this.contains(mouseX, mouseY)) {
         ModuleSettingsPanel.Metrics metrics = this.metrics();
         float contentX = this.x + metrics.left;
         float contentWidth = this.panelWidth() - metrics.left - metrics.right;

         for (ModuleSettingsPanel.Item item : this.buildFrame(contentWidth).items) {
            if (item.render.setting.isVisible()
               && item.render
                  .mouseClicked(
                     contentX,
                     item.y,
                     contentWidth,
                     mouseX,
                     mouseY,
                     button
                  )) {
               return true;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public void render(
      GuiGraphics graphics,
      float mouseX,
      float mouseY,
      float alpha,
      float transformCenterX,
      float transformCenterY,
      float transformScale
   ) {
      this.graphics = graphics;
      this.updateOpenState();
      if (this.currentModule != null) {
         float openProgress = this.openAnimation.getValue();
         float effectiveAlpha = openProgress * alpha;
         if (!(effectiveAlpha <= MIN_RENDER_ALPHA)) {
            ModuleSettingsPanel.Frame frame = this.buildFrame(this.contentWidth());
            this.height = frame.height;
            float panelScale = this.openScale(openProgress);
            float panelCenterX = this.x + this.panelWidth() / 2.0F;
            float panelCenterY = this.y + this.height / 2.0F;
            if (this.opacityLayer.begin(effectiveAlpha)) {
               try {
                  this.renderContent(
                     mouseX,
                     mouseY,
                     transformCenterX,
                     transformCenterY,
                     transformScale,
                     panelCenterX,
                     panelCenterY,
                     panelScale,
                     frame
                  );
               } finally {
                  this.opacityLayer.end();
               }

               GuiTransform.pushScale(transformCenterX, transformCenterY, transformScale);
               GuiTransform.pushScale(panelCenterX, panelCenterY, panelScale);

               try {
                  for (ModuleSettingsPanel.Item item : frame.items) {
                     item.render.renderOverlay(effectiveAlpha);
                  }
               } finally {
                  GuiTransform.pop();
                  GuiTransform.pop();
               }
            }
         }
      }
   }

   private float contentWidth() {
      ModuleSettingsPanel.Metrics metrics = this.metrics();
      return this.panelWidth() - metrics.left - metrics.right;
   }

   private void renderGroupHeading(
      String label, float x, float y, float width, float alpha
   ) {
      float scale = this.layout.getScale();
      float fontSize = GROUP_FONT_SIZE * scale;
      float textPadding = GROUP_TEXT_PADDING * scale;
      float textWidth = Fonts.SIM.get(fontSize).visualRightEdge(label)
         - Fonts.SIM.get(fontSize).firstGlyphOffsetX(label);
      float lineWidth = (width - textWidth - textPadding * 2.0F) / 2.0F;
      int alphaByte = Math.round(GROUP_ALPHA_SCALE * alpha);
      int lineColor = ColorUtils.argb(60, 60, 60, alphaByte);
      int textColor = ColorUtils.argb(190, 190, 190, alphaByte);
      if (lineWidth > 1.0F) {
         sg.ShaderGuiDrawing.Rounded.draw(
            x,
            y - LEFT_GROUP_LINE_Y_OFFSET * scale,
            lineWidth,
            1.0F * scale,
            LEFT_GROUP_LINE_RADIUS * scale,
            lineColor
         );
      }

      if (lineWidth > 1.0F) {
         sg.ShaderGuiDrawing.Rounded.draw(
            x + lineWidth + textWidth + textPadding * 2.0F,
            y - RIGHT_GROUP_LINE_Y_OFFSET * scale,
            lineWidth,
            1.0F * scale,
            RIGHT_GROUP_LINE_RADIUS * scale,
            lineColor
         );
      }

      Fonts.SIM
         .get(fontSize)
         .drawString(
            label,
            x
               + lineWidth
               + textPadding
               - Fonts.SIM.get(fontSize).firstGlyphOffsetX(label),
            y - Fonts.SIM.get(fontSize).fontSize() / 2.0F,
            textColor
         );
   }

   private List<SettingComponent<?>> updateComponents(float width) {
      return this.components
         .stream()
         .peek(component -> component.setScale(this.layout.getScale()))
         .peek(SettingComponent::updateVisibilityState)
         .peek(component -> component.updateLayout(width))
         .toList();
   }

   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      for (SettingComponent<?> component : this.updateComponents(this.contentWidth())) {
         if (component.setting.isVisible()
            && component.keyPressed(keyCode, scanCode, modifiers)) {
            return true;
         }
      }

      return false;
   }

   private float openScale(float openProgress) {
      float scaleExtra = OPEN_SCALE_EXTRA;
      return 1.0F + (1.0F - openProgress) * scaleExtra;
   }

   public void release() {
      this.notifyHidden();
      this.currentModule = null;
      this.pendingModule = null;
      this.components.clear();
      this.closing = false;
      this.openAnimation.snapTo(0.0F);
      this.opacityLayer.release();
   }

   private boolean startsNewGroup(String previousDescription, String description) {
      return description != null && !description.isEmpty() && !description.equals(previousDescription);
   }

   public boolean isOpen() {
      return this.currentModule != null && !this.closing;
   }

   private void renderContent(
      float mouseX,
      float mouseY,
      float transformCenterX,
      float transformCenterY,
      float transformScale,
      float panelCenterX,
      float panelCenterY,
      float panelScale,
      ModuleSettingsPanel.Frame frame
   ) {
      float scale = this.layout.getScale();
      float panelWidth = this.panelWidth();
      GuiTransform.pushScale(transformCenterX, transformCenterY, transformScale);
      GuiTransform.pushScale(panelCenterX, panelCenterY, panelScale);

      try {
         ModuleSettingsPanel.Metrics metrics = this.metrics();
         float contentX = this.x + metrics.left;
         float contentWidth = panelWidth - metrics.left - metrics.right;
         float linePadding = metrics.left;
         sg.ShaderGuiDrawing.Batch separatorBatch = sg.ShaderGuiDrawing.Rounded.beginBatch(
            panelWidth - linePadding * 2.0F, 1.0F * scale, SEPARATOR_CORNER_RADIUS * scale
         );
         this.layout.getTheme().drawMaterialPanel(this.x, this.y, panelWidth, this.height, MATERIAL_CORNER_RADIUS * scale, 1.0F);
         sg.ShaderGuiDrawing.Rounded.draw(this.x, this.y, panelWidth, this.height, FILL_CORNER_RADIUS * scale, this.layout.panelFill(255));
         sg.ShaderGuiDrawing.RoundedOutline.draw(
            this.x,
            this.y,
            panelWidth,
            this.height,
            OUTLINE_CORNER_RADIUS * scale,
            this.layout.panelOutline(255),
            OUTLINE_THICKNESS * scale
         );
         frame.items
            .forEach(
               item -> {
                  if (item.group > 0.0F) {
                     this.renderGroupHeading(
                        item.render.setting.getDescription(),
                        this.x + linePadding,
                        item.y - item.group / 2.0F,
                        panelWidth - linePadding * 2.0F,
                        item.group / metrics.gap
                     );
                  }

                  if (item.line) {
                     separatorBatch.add(
                        this.x + linePadding,
                        item.y
                           + item.render.height * item.alpha
                           + item.gap / 2.0F
                           - ITEM_SEPARATOR_Y_OFFSET * scale,
                        ColorUtils.argb(60, 60, 60, Math.round(ITEM_SEPARATOR_ALPHA_SCALE * item.alpha))
                     );
                  }

                  item.render.setGraphics(this.graphics);
                  item.render
                     .render(
                        contentX,
                        item.y,
                        contentWidth,
                        mouseX,
                        mouseY,
                        item.alpha
                     );
               }
            );
         separatorBatch.flush();
      } finally {
         GuiTransform.pop();
         GuiTransform.pop();
      }
   }

   public void close() {
      if (this.currentModule != null) {
         this.notifyHidden();
         this.pendingModule = null;
         this.closing = true;
      }
   }

   public boolean isOpenFor(Module module) {
      return this.currentModule == module && !this.closing;
   }

   public void open(Module module, float x, float y) {
      if (module != null && !module.getSettings().isEmpty()) {
         if (this.currentModule == null) {
            this.switchModule(module, x, y);
            this.closing = false;
            this.openAnimation.snapTo(0.0F);
         } else if (this.currentModule != module || this.closing) {
            this.pendingModule = module;
            this.pendingX = x;
            this.pendingY = y;
            this.closing = true;
         }
      }
   }

   private void switchModule(Module module, float x, float y) {
      this.notifyHidden();
      this.currentModule = module;
      this.x = x;
      this.y = y;
      this.components.clear();

      for (Setting<?> setting : module.getSettings()) {
         SettingComponent<?> component = sg.SettingComponentFactory.create(setting);
         if (component != null) {
            component.setTheme(this.layout.getTheme());
            this.components.add(component);
         }
      }

      this.height = this.buildFrame(this.contentWidth()).height;
   }

   private float panelWidth() {
      return PANEL_WIDTH * this.layout.getScale();
   }

   public boolean hasActiveOrPendingPanel() {
      return this.currentModule != null || this.pendingModule != null;
   }

   private boolean hasVisibleFollowingInGroup(List<ModuleSettingsPanel.Item> items, int startIndex, String description) {
      for (int index = startIndex; index < items.size(); index++) {
         ModuleSettingsPanel.Item item = items.get(index);
         if (this.startsNewGroup(description, item.render.setting.getDescription())) {
            return false;
         }

         if (item.render.setting.isVisible()) {
            return true;
         }
      }

      return false;
   }

   private void updateOpenState() {
      if (this.currentModule == null && this.pendingModule == null) {
         this.openAnimation.snapTo(0.0F);
         this.closing = false;
      } else {
         this.openAnimation.animateTo(this.closing ? 0.0F : 1.0F);
         if (this.closing && !(this.openAnimation.getValue() > CLOSED_THRESHOLD)) {
            if (this.pendingModule != null) {
               this.switchModule(this.pendingModule, this.pendingX, this.pendingY);
               this.pendingModule = null;
               this.closing = false;
               this.openAnimation.snapTo(0.0F);
            } else {
               this.currentModule = null;
               this.components.clear();
               this.closing = false;
            }
         }
      }
   }

   private ModuleSettingsPanel.Metrics metrics() {
      float scale = this.layout.getScale();
      float horizontalPadding = HORIZONTAL_PADDING * scale;
      float verticalPadding = VERTICAL_PADDING * scale;
      return new ModuleSettingsPanel.Metrics(
         horizontalPadding, horizontalPadding, verticalPadding, verticalPadding, ITEM_GAP * scale
      );
   }

   public boolean contains(float mouseX, float mouseY) {
      if (this.currentModule != null) {
         this.height = this.buildFrame(this.contentWidth()).height;
      }

      return this.currentModule != null
         && mouseX >= this.x
         && mouseX <= this.x + this.panelWidth()
         && mouseY >= this.y
         && mouseY <= this.y + this.height;
   }

   public boolean mouseReleased(int button) {
      return this.currentModule == null
         ? false
         : new ArrayList<>(this.components).stream().map(component -> component.mouseReleased(button)).reduce(false, Boolean::logicalOr);
   }

   private void notifyHidden() {
      this.components.forEach(SettingComponent::onHidden);
   }

   public boolean captureMouseClick(float mouseX, float mouseY, int button) {
      if (this.currentModule == null) {
         return false;
      }

      for (SettingComponent<?> component : this.updateComponents(this.contentWidth())) {
         if (component.setting.isVisible()
            && component.mouseClicked(mouseX, mouseY, button)) {
            return true;
         }
      }

      return false;
   }

   private float groupAlpha(List<ModuleSettingsPanel.Item> items, int startIndex, String description) {
      float alpha = 0.0F;

      for (int index = startIndex;
         index < items.size()
            && description.equals(items.get(index).render.setting.getDescription());
         index++
      ) {
         alpha = Math.max(alpha, items.get(index).alpha);
      }

      return alpha;
   }

   public boolean mouseDragged(
      float mouseX, float mouseY, int button, float dragDeltaX, float dragDeltaY
   ) {
      if (this.currentModule == null) {
         return false;
      }

      ModuleSettingsPanel.Metrics metrics = this.metrics();
      float contentX = this.x + metrics.left;
      float contentWidth = this.panelWidth() - metrics.left - metrics.right;

      for (ModuleSettingsPanel.Item item : this.buildFrame(contentWidth).items) {
         if (item.render.setting.isVisible()
            && item.render
               .mouseDragged(
                  contentX,
                  item.y,
                  contentWidth,
                  mouseX,
                  mouseY,
                  button,
                  dragDeltaX,
                  dragDeltaY
               )) {
            return true;
         }
      }

      return false;
   }

   private ModuleSettingsPanel.Frame buildFrame(float width) {
      ModuleSettingsPanel.Metrics metrics = this.metrics();
      List<ModuleSettingsPanel.Item> items = new ArrayList<>();

      for (SettingComponent<?> component : this.components) {
         component.setScale(this.layout.getScale());
         component.updateVisibilityState();
         component.updateLayout(width);
         float alpha = component.visibilityAlpha();
         if (!(alpha <= 0.0F)) {
            items.add(new ModuleSettingsPanel.Item(component, alpha, 0.0F, 0.0F, 0.0F, false));
         }
      }

      float itemY = this.y + metrics.top;

      for (int index = 0; index < items.size(); index++) {
         ModuleSettingsPanel.Item item = items.get(index);
         String description = item.render.setting.getDescription();
         String previousDescription = index > 0
            ? items.get(index - 1).render.setting.getDescription()
            : "";
         String nextDescription = index + 1 < items.size()
            ? items.get(index + 1).render.setting.getDescription()
            : "";
         float groupHeadingGap = this.startsNewGroup(previousDescription, description)
            ? metrics.gap * this.groupAlpha(items, index, description)
            : 0.0F;
         itemY += groupHeadingGap;
         float followingGap = metrics.gap * this.followingGapAlpha(items, index);
         boolean drawSeparator = followingGap > MIN_SEPARATOR_GAP
            && description.isEmpty()
            && nextDescription.isEmpty();
         items.set(
            index,
            new ModuleSettingsPanel.Item(
               item.render,
               item.alpha,
               itemY,
               followingGap,
               groupHeadingGap,
               drawSeparator
            )
         );
         itemY += item.render.height * item.alpha + followingGap;
      }

      return new ModuleSettingsPanel.Frame(items, itemY - this.y + metrics.bottom);
   }

   private float followingGapAlpha(List<ModuleSettingsPanel.Item> items, int index) {
      if (index + 1 >= items.size()) {
         return 0.0F;
      } else {
         ModuleSettingsPanel.Item item = items.get(index);
         ModuleSettingsPanel.Item nextItem = items.get(index + 1);
         String description = item.render.setting.getDescription();
         if (this.startsNewGroup(description, nextItem.render.setting.getDescription())) {
            return 0.0F;
         } else {
            return this.hasVisibleFollowingInGroup(items, index + 2, description)
               ? item.alpha
               : Math.min(item.alpha, nextItem.alpha);
         }
      }
   }

   public boolean charTyped(char character, int modifiers) {
      for (SettingComponent<?> component : this.updateComponents(this.contentWidth())) {
         if (component.setting.isVisible() && component.charTyped(character, modifiers)) {
            return true;
         }
      }

      return false;
   }

   public ModuleSettingsPanel(sg.ClickGuiLayout layout) {
      this.openAnimation = new Animation(Easing.SINE_IN_OUT, OPEN_DURATION_MILLIS);
      this.components = new ArrayList<>();
      this.opacityLayer = new sg.UiOpacityLayer();
      this.layout = layout;
   }

   private record Frame(List<ModuleSettingsPanel.Item> items, float height) {
   }

   private record Item(SettingComponent<?> render, float alpha, float y, float gap, float group, boolean line) {
   }

   private record Metrics(float left, float right, float top, float bottom, float gap) {
   }
}
