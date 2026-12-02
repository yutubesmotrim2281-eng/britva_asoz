package sg;

import britva.client.BritvaClient;
import britva.client.chat.ClientChat;
import britva.client.discord.DiscordRichPresence;
import britva.client.render.ColorUtils;
import britva.client.render.GuiTransform;
import britva.client.render.font.Fonts;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.joml.Vector2f;
import ru.dreamix.protection.api.impl.profile.ProfileAPI;
import ru.dreamix.protection.api.impl.profile.models.ProfileInformationModel;
import ru.dreamix.protection.api.impl.profile.objects.RoleObject;

public final class DiscordPresenceSettingsScreen extends Screen {
   private static final String string21 = "image/icon.png";
   private static final float рх = 256.0F;
   private static final float рЫ = 4.0F;
   private static final float рУ = 43.0F;
   private static final float р8 = 23.0F;
   private static final float р5 = 58.0F;
   private static final float р衣 = 122.0F;
   private static final float рЪ = 6.0F;
   private static final float рЧ = 8.5F;
   private static final float рп = 8.0F;
   private static final float рР = 7.0F;
   private static final float рМ = 5.0F;
   private static final float рб = 0.11F;
   private static final float рГ = 0.82F;
   private static final int йо = 29;
   private static final long 西Ш = 460L;
   private final DiscordRichPresence presence = BritvaClient.getInstance().getDiscordPresence();
   private final sg.ClickGuiLayout layout = new sg.ClickGuiLayout();
   private final sg.UiOpacityLayer opacityLayer = new sg.UiOpacityLayer();
   private final Animation visibilityAnimation;
   private final Animation usernameHoverAnimation;
   private final Animation roleBadgeAnimation;
   private final sg.DiscordPresenceSettingsScreen.Field labelField;
   private final sg.DiscordPresenceSettingsScreen.Field urlField;
   private final List<DiscordRichPresence.Button> buttons;
   private final List<DiscordRichPresence.Button> originalButtons;
   private final List<sg.DiscordPresenceSettingsScreen.Row> buttonRows;
   private boolean closing;
   private boolean saved;
   private float alpha;
   private float scale;
   private long usernameWarningStartedMillis;
   private float previewX;
   private float previewY;
   private float previewHeight;
   private float usernameX;
   private float usernameY;
   private float usernameWidth;
   private float usernameHeight;
   private GuiGraphics graphics;
   private static final String SCREEN_TITLE = "Discord RPC";
   private static final long VISIBILITY_DURATION_MILLIS = 260L;
   private static final long USERNAME_HOVER_DURATION_MILLIS = 130L;
   private static final long ROLE_BADGE_DURATION_MILLIS = 210L;
   private static final String LABEL_PLACEHOLDER = "Название кнопки...";
   private static final String URL_PLACEHOLDER = "Ссылка...";
   private static final float CLOSE_VISIBILITY_THRESHOLD = 0.01F;
   private static final float CLOSE_SCALE_GAIN = 0.11F;
   private static final float PREVIEW_WIDTH = 256.0F;
   private static final float EDITOR_LAYOUT_GAP = 4.0F;
   private static final float EDITOR_LAYOUT_HEIGHT = 58.0F;
   private static final float EDITOR_RENDER_GAP = 4.0F;
   private static final float EDITOR_RENDER_HEIGHT = 58.0F;
   private static final float PREVIEW_PADDING = 4.0F;
   private static final float PREVIEW_ICON_SIZE = 43.0F;
   private static final float PREVIEW_PANEL_RADIUS = 8.0F;
   private static final String PREVIEW_ICON_RESOURCE = "image/icon.png";
   private static final float PREVIEW_INFO_GAP = 4.0F;
   private static final float PREVIEW_INFO_TRAILING_GAP = 4.0F;
   private static final float PREVIEW_ROWS_GAP = 4.0F;
   private static final float ROLE_BADGE_VISIBILITY_THRESHOLD = 0.01F;
   private static final float ROLE_BADGE_ALPHA_SCALE = 255.0F;
   private static final float ROLE_BADGE_TEXT_SIZE = 5.0F;
   private static final float ROLE_BADGE_DOT_SIZE = 2.6F;
   private static final float ROLE_BADGE_PADDING = 4.0F;
   private static final float ROLE_BADGE_DOT_GAP = 3.5F;
   private static final float ROLE_BADGE_HEIGHT_PADDING = 5.0F;
   private static final float ROLE_BADGE_TRAVEL_DISTANCE = 5.0F;
   private static final float ROLE_BADGE_FILL_ALPHA = 70.0F;
   private static final float ROLE_BADGE_OUTLINE_ALPHA = 150.0F;
   private static final float ROLE_BADGE_OUTLINE_THICKNESS = 0.5F;
   private static final float INFO_PADDING = 8.0F;
   private static final float INFO_LINE_GAP = 3.0F;
   private static final float VERSION_TEXT_SIZE = 7.0F;
   private static final float INFO_TEXT_SIZE = 6.0F;
   private static final float INFO_ICON_SIZE = 8.5F;
   private static final float INFO_PANEL_RADIUS = 6.0F;
   private static final float USERNAME_ICON_SIZE = 8.0F;
   private static final String ELAPSED_TIME_ICON = "T";
   private static final String USERNAME_MEASURE_ICON = "P";
   private static final String USERNAME_MEASURE_PREFIX = "User:";
   private static final float USERNAME_MEASURE_ICON_GAP = 4.0F;
   private static final float USERNAME_MEASURE_LABEL_GAP = 3.0F;
   private static final double USERNAME_SHAKE_PI = Math.PI;
   private static final double USERNAME_SHAKE_OSCILLATIONS = 3.0;
   private static final float USERNAME_SHAKE_AMPLITUDE = 2.4F;
   private static final float USERNAME_WARNING_PADDING = 3.0F;
   private static final float USERNAME_WARNING_Y_INSET = 1.5F;
   private static final float USERNAME_WARNING_HEIGHT_PADDING = 3.0F;
   private static final float USERNAME_WARNING_RADIUS = 3.0F;
   private static final float USERNAME_WARNING_ALPHA = 28.0F;
   private static final String USERNAME_RENDER_ICON = "P";
   private static final String USERNAME_RENDER_PREFIX = "User:";
   private static final float USERNAME_RENDER_ICON_GAP = 4.0F;
   private static final float USERNAME_RENDER_LABEL_GAP = 3.0F;
   private static final float ROW_HEIGHT = 23.0F;
   private static final float ROW_GAP = 4.0F;
   private static final float EDITOR_PADDING = 4.0F;
   private static final float EDITOR_GAP = 4.0F;
   private static final float EDITOR_FIELD_HEIGHT = 23.0F;
   private static final float EDITOR_FIELD_WIDTH = 122.0F;
   private static final float EDITOR_PANEL_RADIUS = 8.0F;
   private static final String LABEL_FIELD_ICON = "Q";
   private static final String URL_FIELD_ICON = "R";
   private static final float ADD_TEXT_SIZE = 6.0F;
   private static final float ADD_ICON_SIZE = 8.5F;
   private static final float ADD_ICON_GAP = 4.0F;
   private static final String EXISTING_CUSTOM_BUTTON_LABEL = "Своя кнопка уже есть";
   private static final String ADD_BUTTON_LABEL = "Добавить кнопку";
   private static final String ADD_MEASURE_ICON = "S";
   private static final float ADD_PANEL_RADIUS = 6.0F;
   private static final float ADD_DISABLED_ALPHA = 70.0F;
   private static final String ADD_RENDER_ICON = "S";
   private static final float HINT_TEXT_SIZE = 6.0F;
   private static final float HINT_Y = 40.0F;
   private static final float HINT_ALPHA = 165.0F;
   private static final String SAVE_HINT = "Изменения применятся после закрытия экрана";
   private static final String URL_CHARACTER_HINT = "В ссылке допустимы только английские символы";
   private static final float CLICK_EDITOR_PADDING = 4.0F;
   private static final float CLICK_EDITOR_GAP = 4.0F;
   private static final float CLICK_FIELD_HEIGHT = 23.0F;
   private static final float CLICK_FIELD_WIDTH = 122.0F;
   private static final float CLICK_PREVIEW_ICON_HEIGHT = 43.0F;
   private static final float CLICK_EDITOR_WIDTH = 256.0F;
   private static final float CLICK_PREVIEW_WIDTH = 256.0F;
   private static final float REMOVE_ROW_HEIGHT = 23.0F;
   private static final float REMOVE_ROW_GAP = 4.0F;
   private static final String BUTTON_ADDED_MESSAGE = "§a[Discord] §fКнопка добавлена. §7В своём профиле вы её не увидите — Discord их владельцу не показывает, но остальным она видна.";
   private static final float HEIGHT_ROW_HEIGHT = 23.0F;
   private static final float HEIGHT_ROW_GAP = 4.0F;
   private static final float HEIGHT_PADDING = 4.0F;
   private static final float HEIGHT_ICON_SIZE = 43.0F;
   private static final float TEXT_FONT_RANGE_MIN = 4.92F;
   private static final float TEXT_FONT_RANGE_MAX = 7.77F;
   private static final float ICON_FONT_RANGE_MIN = 8.0F;
   private static final float ICON_FONT_RANGE_MAX = 9.435F;
   private static final float USERNAME_WARNING_DURATION_MILLIS = 460.0F;
   private static final String HTTP_URL_PREFIX = "http://";
   private static final String HTTPS_URL_PREFIX = "https://";
   private static final float ICON_LABEL_GAP = 4.0F;
   private static final float OPAQUE_ALPHA = 255.0F;
   private static final float ROW_REMOVAL_THRESHOLD = 0.01F;
   private static final float ROW_DRAW_THRESHOLD = 0.01F;

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   @Override
   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      this.labelField.draggingSelection = false;
      this.urlField.draggingSelection = false;
      return super.mouseReleased(mouseX, mouseY, button);
   }

   private sg.DiscordPresenceSettingsScreen.Field getFocusedField() {
      if (this.labelField.focused) {
         return this.labelField;
      } else {
         return this.urlField.focused ? this.urlField : null;
      }
   }

   public static float[] getIconFontRange() {
      return new float[]{ICON_FONT_RANGE_MIN, ICON_FONT_RANGE_MAX};
   }

   private boolean contains(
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

   private int getProfileRoleColor(int alpha) {
      RoleObject role = null;

      try {
         ProfileInformationModel profile = ProfileAPI.get() == null ? null : ProfileAPI.get().getModel();
         if (profile != null) {
            role = profile.getRole();
         }
      } catch (Throwable profileFailure) {
      }

      if (role == null) {
         return ColorUtils.argb(148, 155, 164, alpha);
      }

      return switch (role) {
         case ADMIN -> ColorUtils.argb(237, 66, 69, alpha);
         case YOUTUBE -> ColorUtils.argb(235, 69, 158, alpha);
         case BETA -> ColorUtils.argb(88, 101, 242, alpha);
         default -> ColorUtils.argb(148, 155, 164, alpha);
      };
   }

   private String normalizeButtonUrl(String url) {
      return !url.startsWith(HTTP_URL_PREFIX) && !url.startsWith(HTTPS_URL_PREFIX)
         ? "https://" + url
         : url;
   }

   public static boolean isEditingText() {
      return Minecraft.getInstance().screen instanceof sg.DiscordPresenceSettingsScreen screen && screen.getFocusedField() != null;
   }

   private void renderAddButton(float x, float y, float width, float height) {
      float textSize = this.scale(ADD_TEXT_SIZE);
      float iconSize = this.scale(ADD_ICON_SIZE);
      float iconGap = this.scale(ADD_ICON_GAP);
      int alpha = this.getAlpha();
      boolean customButtonExists = this.buttons.size() >= 2;
      String label = customButtonExists ? EXISTING_CUSTOM_BUTTON_LABEL : ADD_BUTTON_LABEL;
      float iconWidth = Fonts.ICONS_NEW.get(iconSize).stringWidth(ADD_MEASURE_ICON);
      float labelWidth = Fonts.SUS_MEDIUM.get(textSize).stringWidth(label);
      float contentX = x
         + width / 2.0F
         - (iconWidth + iconGap + labelWidth) / 2.0F;
      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y,
         width,
         height,
         this.scale(ADD_PANEL_RADIUS),
         customButtonExists ? ColorUtils.argb(255, 255, 255, Math.round(ADD_DISABLED_ALPHA * this.alpha)) : this.whiteWithAlpha(255)
      );
      int textColor = ColorUtils.argb(12, 12, 12, alpha);
      Fonts.ICONS_NEW
         .get(iconSize)
         .drawStringVerticallyCentered(ADD_RENDER_ICON, contentX, y + height / 2.0F, textColor);
      Fonts.SUS_MEDIUM
         .get(textSize)
         .drawStringVerticallyCentered(
            label,
            contentX + iconWidth + iconGap,
            y + height / 2.0F,
            textColor
         );
   }

   private void renderPresencePreview(
      float x,
      float y,
      float width,
      float height,
      float mouseX,
      float mouseY
   ) {
      float padding = this.scale(PREVIEW_PADDING);
      float iconSize = this.scale(PREVIEW_ICON_SIZE);
      this.drawPanel(x, y, width, height, this.scale(PREVIEW_PANEL_RADIUS));
      sg.ShaderGuiDrawing.Texture.draw(
         PREVIEW_ICON_RESOURCE,
         x + padding,
         y + padding,
         iconSize,
         iconSize,
         this.whiteWithAlpha(255)
      );
      this.renderPresenceInfo(
         x + padding + iconSize + this.scale(PREVIEW_INFO_GAP),
         y + padding,
         width - padding * 2.0F - iconSize - this.scale(PREVIEW_INFO_TRAILING_GAP),
         iconSize,
         mouseX,
         mouseY
      );
      this.renderButtonRows(
         x + padding,
         y + padding + iconSize + this.scale(PREVIEW_ROWS_GAP),
         width - padding * 2.0F,
         mouseX,
         mouseY
      );
      this.renderRoleBadge(
         x + padding,
         y + padding,
         iconSize,
         mouseX,
         mouseY
      );
   }

   private boolean canInsertLabelCharacter(sg.DiscordPresenceSettingsScreen.Field field) {
      int selectionLength = field.hasSelection() ? field.getSelectionEnd() - field.getSelectionStart() : 0;
      return field.text.length() - selectionLength < 29;
   }

   void withScissor(
      float x, float y, float width, float height, Runnable draw
   ) {
      if (this.graphics == null) {
         draw.run();
      } else {
         this.layout.enableScissor(this.graphics, x, y, width, height);

         try {
            draw.run();
         } finally {
            this.layout.disableScissor(this.graphics);
         }
      }
   }

   private boolean removeButtonAt(Vector2f mouse, float x, float y, float width) {
      float rowHeight = this.scale(REMOVE_ROW_HEIGHT);
      float rowGap = this.scale(REMOVE_ROW_GAP);
      float[] rowY = new float[]{y};

      for (sg.DiscordPresenceSettingsScreen.Row row : this.buttonRows) {
         if (!row.removed
            && this.contains(
               mouse.x,
               mouse.y,
               x,
               rowY[0],
               width,
               rowHeight * row.visibilityAnimation.getValue()
            )) {
            if (row.required) {
               return true;
            }

            row.removed = true;
            this.buttons.remove(row.button);
            return true;
         }

         rowY[0] += (rowHeight + rowGap) * row.visibilityAnimation.getValue();
      }

      return false;
   }

   @Override
   public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
   }

   private void renderButtonEditor(float x, float y, float width, float height) {
      float padding = this.scale(EDITOR_PADDING);
      float gap = this.scale(EDITOR_GAP);
      float fieldHeight = this.scale(EDITOR_FIELD_HEIGHT);
      float fieldWidth = this.scale(EDITOR_FIELD_WIDTH);
      this.drawPanel(x, y, width, height, this.scale(EDITOR_PANEL_RADIUS));
      this.labelField
         .render(
            this,
            LABEL_FIELD_ICON,
            x + padding,
            y + padding,
            fieldWidth,
            fieldHeight
         );
      this.urlField
         .render(
            this,
            URL_FIELD_ICON,
            x + padding + fieldWidth + gap,
            y + padding,
            fieldWidth,
            fieldHeight
         );
      this.renderAddButton(
         x + padding,
         y + padding + fieldHeight + gap,
         width - padding * 2.0F,
         fieldHeight
      );
   }

   private void renderPresenceInfo(
      float x,
      float y,
      float width,
      float height,
      float mouseX,
      float mouseY
   ) {
      float padding = this.scale(INFO_PADDING);
      float lineGap = this.scale(INFO_LINE_GAP);
      float titleSize = this.scale(VERSION_TEXT_SIZE);
      float textSize = this.scale(INFO_TEXT_SIZE);
      float iconSize = this.scale(INFO_ICON_SIZE);
      int alpha = this.getAlpha();
      this.drawPanel(x, y, width, height, this.scale(INFO_PANEL_RADIUS));
      float lineY = y + padding;
      float titleY = lineY;
      this.withScissor(
         x + padding,
         titleY - this.scale(1.0F),
         width - padding * 2.0F,
         Fonts.SUS_MEDIUM.get(titleSize).fontSize() + this.scale(2.0F),
         () -> Fonts.SUS_MEDIUM
            .get(titleSize)
            .drawString(this.presence.getVersionLabel(), x + padding, titleY, this.whiteWithAlpha(255))
      );
      lineY += Fonts.SUS_MEDIUM.get(titleSize).fontSize() + lineGap;
      this.renderUsername(
         x + padding,
         lineY,
         width - padding * 2.0F,
         textSize,
         this.scale(USERNAME_ICON_SIZE),
         mouseX,
         mouseY
      );
      lineY += Fonts.SUS_MEDIUM.get(textSize).fontSize() + lineGap;
      this.renderIconLabel(
         ELAPSED_TIME_ICON,
         this.presence.getElapsedTime(),
         x + padding,
         lineY,
         iconSize,
         textSize,
         ColorUtils.argb(155, 219, 177, alpha)
      );
   }

   @Override
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      sg.DiscordPresenceSettingsScreen.Field focusedField = this.getFocusedField();
      if (focusedField != null) {
         if (keyCode == 256 || keyCode == 257) {
            return this.clearTextFieldFocus();
         } else if ((modifiers & 2) != 0 && keyCode == 86) {
            String clipboard = Minecraft.getInstance().keyboardHandler.getClipboard();
            focusedField.insertText(
               focusedField == this.urlField ? this.sanitizeUrlText(clipboard) : this.truncateLabelInsertion(focusedField, clipboard)
            );
            return true;
         } else {
            return focusedField.keyPressed(keyCode, modifiers);
         }
      } else if (keyCode == 256) {
         this.onClose();
         return true;
      } else {
         return super.keyPressed(keyCode, scanCode, modifiers);
      }
   }

   private void saveButtons() {
      if (!this.saved) {
         this.saved = true;
         this.clearTextFieldFocus();
         if (!this.originalButtons.equals(this.buttons)) {
            boolean customButtonAdded = this.buttons
               .stream()
               .anyMatch(button -> !this.presence.isRequiredButton(button) && !this.originalButtons.contains(button));
            this.presence.setCustomButtons(this.buttons);
            if (customButtonAdded) {
               ClientChat.send(BUTTON_ADDED_MESSAGE);
            }
         }
      }
   }

   @Override
   public void onClose() {
      if (!this.closing) {
         this.closing = true;
         this.saveButtons();
      }
   }

   private int getAlpha() {
      return Math.round(OPAQUE_ALPHA * this.alpha);
   }

   public DiscordPresenceSettingsScreen() {
      super(Component.literal(SCREEN_TITLE));
      this.visibilityAnimation = new Animation(Easing.SINE_IN_OUT, VISIBILITY_DURATION_MILLIS);
      this.usernameHoverAnimation = new Animation(Easing.SINE_IN_OUT, USERNAME_HOVER_DURATION_MILLIS);
      this.roleBadgeAnimation = new Animation(Easing.SINE_IN_OUT, ROLE_BADGE_DURATION_MILLIS);
      this.labelField = new sg.DiscordPresenceSettingsScreen.Field(LABEL_PLACEHOLDER);
      this.urlField = new sg.DiscordPresenceSettingsScreen.Field(URL_PLACEHOLDER);
      this.buttons = new ArrayList<>();
      this.originalButtons = new ArrayList<>();
      this.buttonRows = new ArrayList<>();
      this.scale = 1.0F;
      this.originalButtons.addAll(this.presence.getButtons());
      this.buttons.addAll(this.originalButtons);
      this.visibilityAnimation.snapTo(0.0F);
   }

   private boolean focusFieldAt(
      sg.DiscordPresenceSettingsScreen.Field field,
      Vector2f mouse,
      float x,
      float y,
      float width,
      float height
   ) {
      if (!this.contains(
         mouse.x, mouse.y, x, y, width, height
      )) {
         return false;
      }

      this.labelField.setFocused(field == this.labelField);
      this.urlField.setFocused(field == this.urlField);
      field.beginSelection(mouse.x);
      return true;
   }

   private void renderRoleBadge(
      float x, float y, float iconSize, float mouseX, float mouseY
   ) {
      String roleName = this.getRoleName();
      this.roleBadgeAnimation
         .animateTo(
            !roleName.isEmpty()
                  && this.contains(
                     mouseX,
                     mouseY,
                     x,
                     y,
                     iconSize,
                     iconSize
                  )
               ? 1.0F
               : 0.0F
         );
      float visibility = this.roleBadgeAnimation.getValue();
      if (!(visibility <= ROLE_BADGE_VISIBILITY_THRESHOLD) && !roleName.isEmpty()) {
         int alpha = Math.round(ROLE_BADGE_ALPHA_SCALE * this.alpha * visibility);
         int roleColor = this.getProfileRoleColor(alpha);
         float textSize = this.scale(ROLE_BADGE_TEXT_SIZE);
         float dotSize = this.scale(ROLE_BADGE_DOT_SIZE);
         float padding = this.scale(ROLE_BADGE_PADDING);
         float gap = this.scale(ROLE_BADGE_DOT_GAP);
         float width = padding * 2.0F
            + dotSize
            + gap
            + Fonts.SUS_MEDIUM.get(textSize).stringWidth(roleName);
         float height = Fonts.SUS_MEDIUM.get(textSize).fontSize() + this.scale(ROLE_BADGE_HEIGHT_PADDING);
         float badgeX = x + (iconSize - width) / 2.0F;
         float badgeY = y
            + iconSize
            - height
            + (1.0F - visibility) * this.scale(ROLE_BADGE_TRAVEL_DISTANCE);
         sg.ShaderGuiDrawing.Rounded.draw(
            badgeX,
            badgeY,
            width,
            height,
            height / 2.0F,
            ColorUtils.withAlpha(roleColor, Math.round(ROLE_BADGE_FILL_ALPHA * this.alpha * visibility))
         );
         sg.ShaderGuiDrawing.RoundedOutline.draw(
            badgeX,
            badgeY,
            width,
            height,
            height / 2.0F,
            ColorUtils.withAlpha(roleColor, Math.round(ROLE_BADGE_OUTLINE_ALPHA * this.alpha * visibility)),
            this.scale(ROLE_BADGE_OUTLINE_THICKNESS)
         );
         float centerY = badgeY + height / 2.0F;
         sg.ShaderGuiDrawing.Rounded.draw(
            badgeX + padding,
            centerY - dotSize / 2.0F,
            dotSize,
            dotSize,
            dotSize / 2.0F,
            roleColor
         );
         Fonts.SUS_MEDIUM
            .get(textSize)
            .drawStringVerticallyCentered(
               roleName,
               badgeX + padding + dotSize + gap,
               centerY,
               ColorUtils.argb(255, 255, 255, alpha)
            );
      }
   }

   @Override
   public boolean mouseDragged(
      double mouseX, double mouseY, int button, double dragX, double dragY
   ) {
      sg.DiscordPresenceSettingsScreen.Field focusedField = this.getFocusedField();
      if (focusedField != null && button == 0) {
         focusedField.dragSelection(GuiTransform.scaleMouse(mouseX, mouseY).x);
         return true;
      } else {
         return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
      }
   }

   @Override
   public boolean charTyped(char character, int modifiers) {
      sg.DiscordPresenceSettingsScreen.Field focusedField = this.getFocusedField();
      if (focusedField == null) {
         return super.charTyped(character, modifiers);
      } else if (focusedField == this.urlField && !this.isUrlCharacter(character)) {
         return true;
      } else {
         return focusedField != this.urlField && !this.canInsertLabelCharacter(focusedField) ? true : focusedField.insertCharacter(character);
      }
   }

   @Override
   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      this.graphics = graphics;
      this.visibilityAnimation.animateTo(this.closing ? 0.0F : 1.0F);
      this.alpha = this.visibilityAnimation.getValue();
      if (this.closing && this.alpha <= CLOSE_VISIBILITY_THRESHOLD) {
         if (this.minecraft != null) {
            this.minecraft.setScreen(BritvaClient.getInstance().getClickGui());
         }
      } else {
         this.scale = 1.0F + (1.0F - this.alpha) * CLOSE_SCALE_GAIN;
         GuiTransform.push();

         try {
            this.layout.getTheme().updateMaterialStyle(this.alpha);
            this.syncButtonRows();
            this.buttonRows.forEach(row -> row.visibilityAnimation.animateTo(row.removed ? 0.0F : 1.0F));
            float previewHeight = this.getPreviewHeight();
            float previewWidth = this.scale(PREVIEW_WIDTH);
            float previewX = GuiTransform.getScreenWidth() / 2.0F - previewWidth / 2.0F;
            float previewY = GuiTransform.getScreenHeight() / 2.0F
               - (previewHeight + this.scale(EDITOR_LAYOUT_GAP) + this.scale(EDITOR_LAYOUT_HEIGHT)) / 2.0F;
            this.previewX = previewX;
            this.previewY = previewY;
            this.previewHeight = previewHeight;
            Vector2f mouse = GuiTransform.scaleMouse(mouseX, mouseY);
            this.renderHints();
            if (this.opacityLayer.begin(this.alpha)) {
               float savedAlpha = this.alpha;
               this.alpha = 1.0F;

               try {
                  this.renderPresencePreview(
                     previewX,
                     previewY,
                     previewWidth,
                     previewHeight,
                     mouse.x,
                     mouse.y
                  );
                  this.renderButtonEditor(
                     previewX,
                     previewY + previewHeight + this.scale(EDITOR_RENDER_GAP),
                     previewWidth,
                     this.scale(EDITOR_RENDER_HEIGHT)
                  );
                  return;
               } finally {
                  this.opacityLayer.end();
                  this.alpha = savedAlpha;
               }
            }
         } finally {
            GuiTransform.pop();
         }
      }
   }

   private String getRoleName() {
      String roleName = BritvaClient.getInstance().roleName;
      return roleName != null && !roleName.isBlank() ? roleName : "";
   }

   private String sanitizeUrlText(String text) {
      if (text == null) {
         return "";
      }

      StringBuilder result = new StringBuilder();
      text.chars()
         .filter(character -> this.isUrlCharacter((char)character))
         .forEach(acceptedCharacter -> result.append((char)acceptedCharacter));
      return result.toString();
   }

   public static float[] getTextFontRange() {
      return new float[]{TEXT_FONT_RANGE_MIN, TEXT_FONT_RANGE_MAX};
   }

   private void syncButtonRows() {
      this.buttonRows.forEach(existingRow -> {
         if (!this.buttons.contains(existingRow.button)) {
            existingRow.removed = true;
         }
      });
      this.buttons.forEach(button -> {
         if (!this.buttonRows.stream().anyMatch(matchingRow -> matchingRow.button == button)) {
            this.buttonRows.add(new sg.DiscordPresenceSettingsScreen.Row(button, this.presence.isRequiredButton(button)));
         }
      });
   }

   private String truncateLabelInsertion(sg.DiscordPresenceSettingsScreen.Field field, String text) {
      if (text != null && !text.isEmpty()) {
         int selectionLength = field.hasSelection() ? field.getSelectionEnd() - field.getSelectionStart() : 0;
         int remainingCharacters = 29 - field.text.length() + selectionLength;
         return text.length() > remainingCharacters
            ? text.substring(0, Math.max(remainingCharacters, 0))
            : text;
      } else {
         return "";
      }
   }

   private boolean clearTextFieldFocus() {
      this.labelField.clearFocus();
      this.urlField.clearFocus();
      return true;
   }

   private boolean clickUsername(Vector2f mouse) {
      if (!(this.usernameWidth <= 0.0F) && this.contains(mouse.x, mouse.y, this.usernameX, this.usernameY, this.usernameWidth, this.usernameHeight)) {
         this.clearTextFieldFocus();
         this.usernameWarningStartedMillis = System.currentTimeMillis();
         return true;
      } else {
         return false;
      }
   }

   private int whiteWithAlpha(int alpha) {
      return ColorUtils.argb(255, 255, 255, Math.round(alpha * this.alpha));
   }

   private float getPreviewHeight() {
      float rowHeight = this.scale(HEIGHT_ROW_HEIGHT);
      float rowGap = this.scale(HEIGHT_ROW_GAP);
      float[] totalHeight = new float[]{0.0F};
      this.buttonRows
         .forEach(
            row -> totalHeight[0] += row.visibilityAnimation.getValue()
               * (rowHeight + rowGap)
         );
      if (totalHeight[0] > 0.0F) {
         totalHeight[0] -= rowGap;
      }

      return this.scale(HEIGHT_PADDING) * 2.0F
         + this.scale(HEIGHT_ICON_SIZE)
         + (totalHeight[0] > 0.0F ? rowGap + totalHeight[0] : 0.0F);
   }

   private boolean isUrlCharacter(char character) {
      return character >= ' ' && character <= '~';
   }

   private void renderHints() {
      float textSize = this.scale(HINT_TEXT_SIZE);
      float y = this.scale(HINT_Y);
      int color = ColorUtils.argb(255, 255, 255, Math.round(HINT_ALPHA * this.alpha));
      float centerX = GuiTransform.getScreenWidth() / 2.0F;
      Fonts.SUS_MEDIUM
         .get(textSize)
         .drawStringHorizontallyCentered(SAVE_HINT, centerX, y, color);
      Fonts.SUS_MEDIUM
         .get(textSize)
         .drawStringHorizontallyCentered(
            URL_CHARACTER_HINT,
            centerX,
            y + Fonts.SUS_MEDIUM.get(textSize).fontSize() + this.scale(2.0F),
            color
         );
   }

   private void renderUsername(
      float x,
      float y,
      float width,
      float textSize,
      float iconSize,
      float mouseX,
      float mouseY
   ) {
      int alpha = this.getAlpha();
      float textHeight = Fonts.SUS_MEDIUM.get(textSize).fontSize();
      float iconWidth = Fonts.ICONS_NEW.get(iconSize).stringWidth(USERNAME_MEASURE_ICON);
      float prefixWidth = Fonts.SUS_MEDIUM.get(textSize).stringWidth(USERNAME_MEASURE_PREFIX);
      float usernameWidth = Fonts.SUS_MEDIUM.get(textSize).stringWidth(this.presence.getUsername());
      float contentWidth = Math.min(
         width,
         iconWidth + this.scale(USERNAME_MEASURE_ICON_GAP) + prefixWidth + this.scale(USERNAME_MEASURE_LABEL_GAP) + usernameWidth
      );
      this.usernameX = x;
      this.usernameY = y;
      this.usernameWidth = contentWidth;
      this.usernameHeight = textHeight;
      this.usernameHoverAnimation
         .animateTo(
            this.contains(
                  mouseX,
                  mouseY,
                  x,
                  y,
                  contentWidth,
                  textHeight
               )
               ? 1.0F
               : 0.0F
         );
      float warningProgress = this.getUsernameWarningProgress();
      float shakeOffset = warningProgress <= 0.0F
         ? 0.0F
         : (float)Math.sin((1.0F - warningProgress) * USERNAME_SHAKE_PI * USERNAME_SHAKE_OSCILLATIONS)
            * warningProgress
            * warningProgress
            * this.scale(USERNAME_SHAKE_AMPLITUDE);
      int normalColor = ColorUtils.argb(197, 195, 195, alpha);
      int hoverColor = ColorUtils.argb(255, 255, 255, alpha);
      int textColor = ColorUtils.lerp(normalColor, hoverColor, this.usernameHoverAnimation.getValue());
      if (warningProgress > 0.0F) {
         textColor = ColorUtils.lerp(
            textColor, ColorUtils.argb(214, 106, 106, alpha), warningProgress
         );
      }

      if (warningProgress > 0.0F) {
         float warningPadding = this.scale(USERNAME_WARNING_PADDING);
         sg.ShaderGuiDrawing.Rounded.draw(
            x + shakeOffset - warningPadding,
            y - this.scale(USERNAME_WARNING_Y_INSET),
            contentWidth + warningPadding * 2.0F,
            textHeight + this.scale(USERNAME_WARNING_HEIGHT_PADDING),
            this.scale(USERNAME_WARNING_RADIUS),
            ColorUtils.argb(214, 106, 106, Math.round(USERNAME_WARNING_ALPHA * this.alpha * warningProgress))
         );
      }

      this.renderIconLabel(
         USERNAME_RENDER_ICON,
         USERNAME_RENDER_PREFIX,
         x + shakeOffset,
         y,
         iconSize,
         textSize,
         textColor
      );
      Fonts.SUS_MEDIUM
         .get(textSize)
         .drawString(
            this.presence.getUsername(),
            x
               + shakeOffset
               + iconWidth
               + this.scale(USERNAME_RENDER_ICON_GAP)
               + prefixWidth
               + this.scale(USERNAME_RENDER_LABEL_GAP),
            y,
            textColor
         );
   }

   int getThemeColor() {
      return this.layout.getTheme().animatedPaletteColor(this.getAlpha());
   }

   void drawPanel(float x, float y, float width, float height, float radius) {
      this.layout
         .getTheme()
         .drawPanel(x, y, width, height, radius, this.alpha);
   }

   @Override
   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (button != 0) {
         return super.mouseClicked(mouseX, mouseY, button);
      }

      Vector2f mouse = GuiTransform.scaleMouse(mouseX, mouseY);
      float previewX = this.previewX;
      float previewY = this.previewY;
      float previewHeight = this.previewHeight;
      float padding = this.scale(CLICK_EDITOR_PADDING);
      float gap = this.scale(CLICK_EDITOR_GAP);
      float fieldHeight = this.scale(CLICK_FIELD_HEIGHT);
      float fieldWidth = this.scale(CLICK_FIELD_WIDTH);
      float previewIconSize = this.scale(CLICK_PREVIEW_ICON_HEIGHT);
      sg.DiscordPresenceSettingsScreen.Field focusedField = this.getFocusedField();
      if (focusedField != null && !focusedField.contains(mouse.x, mouse.y)) {
         this.clearTextFieldFocus();
      }

      if (this.clickUsername(mouse)) {
         return true;
      } else if (this.addCustomButtonAt(
         mouse,
         previewX + padding,
         previewY
            + previewHeight
            + gap
            + padding
            + fieldHeight
            + gap,
         this.scale(CLICK_EDITOR_WIDTH) - padding * 2.0F,
         fieldHeight
      )) {
         return true;
      } else if (this.focusFieldAt(
         this.labelField,
         mouse,
         previewX + padding,
         previewY + previewHeight + gap + padding,
         fieldWidth,
         fieldHeight
      )) {
         return true;
      } else if (this.focusFieldAt(
         this.urlField,
         mouse,
         previewX + padding + fieldWidth + gap,
         previewY + previewHeight + gap + padding,
         fieldWidth,
         fieldHeight
      )) {
         return true;
      } else {
         return !this.labelField.focused && !this.urlField.focused
            ? this.removeButtonAt(
               mouse,
               previewX + padding,
               previewY + padding + previewIconSize + gap,
               this.scale(CLICK_PREVIEW_WIDTH) - padding * 2.0F
            )
            : this.clearTextFieldFocus();
      }
   }

   float scale(float value) {
      return value * this.scale;
   }

   private float getUsernameWarningProgress() {
      if (this.usernameWarningStartedMillis == 0L) {
         return 0.0F;
      } else {
         float progress = (float)(System.currentTimeMillis() - this.usernameWarningStartedMillis) / USERNAME_WARNING_DURATION_MILLIS;
         if (progress >= 1.0F) {
            this.usernameWarningStartedMillis = 0L;
            return 0.0F;
         } else {
            return 1.0F - progress;
         }
      }
   }

   private void renderButtonRows(
      float x, float y, float width, float mouseX, float mouseY
   ) {
      float rowHeight = this.scale(ROW_HEIGHT);
      float rowGap = this.scale(ROW_GAP);
      float[] rowY = new float[]{y};
      this.buttonRows
         .forEach(
            row -> {
               row.hoverAnimation
                  .animateTo(
                     !row.removed
                           && this.contains(
                              mouseX,
                              mouseY,
                              x,
                              rowY[0],
                              width,
                              rowHeight * row.visibilityAnimation.getValue()
                           )
                        ? 1.0F
                        : 0.0F
                  );
               if (row.visibilityAnimation.getValue() > ROW_DRAW_THRESHOLD) {
                  row.render(this, x, rowY[0], width, rowHeight);
               }

               rowY[0] += (rowHeight + rowGap) * row.visibilityAnimation.getValue();
            }
         );
      this.buttonRows.removeIf(removedRow -> removedRow.removed && removedRow.visibilityAnimation.getValue() <= ROW_REMOVAL_THRESHOLD);
   }

   private void renderIconLabel(
      String icon,
      String label,
      float x,
      float y,
      float iconSize,
      float textSize,
      int color
   ) {
      float textHeight = Fonts.SUS_MEDIUM.get(textSize).fontSize();
      Fonts.ICONS_NEW
         .get(iconSize)
         .drawStringVerticallyCentered(icon, x, y + textHeight / 2.0F, color);
      Fonts.SUS_MEDIUM
         .get(textSize)
         .drawString(
            label,
            x + Fonts.ICONS_NEW.get(iconSize).stringWidth(icon) + this.scale(ICON_LABEL_GAP),
            y,
            color
         );
   }

   private boolean addCustomButtonAt(
      Vector2f mouse, float x, float y, float width, float height
   ) {
      if (!this.contains(
         mouse.x, mouse.y, x, y, width, height
      )) {
         return false;
      } else if (!this.labelField.text.isBlank() && !this.urlField.text.isBlank()) {
         this.buttons.removeIf(removedButton -> !this.presence.isRequiredButton(removedButton));
         String label = this.labelField.text.length() > 29 ? this.labelField.text.substring(0, 29) : this.labelField.text;
         this.buttons.add(new DiscordRichPresence.Button(label, this.normalizeButtonUrl(this.urlField.text)));
         this.labelField.clear();
         this.urlField.clear();
         return true;
      } else {
         return true;
      }
   }

   private static final class Field {
      private final List<sg.DiscordPresenceSettingsScreen.Field.CharAnim> characterAnimations = new ArrayList<>();
      private final List<sg.DiscordPresenceSettingsScreen.Field.Ghost> deletedCharacters = new ArrayList<>();
      private final Animation focusAnimation;
      private final Animation cursorAnimation;
      private final Animation selectionAnimation;
      private final String placeholder;
      private String text;
      private boolean focused;
      private boolean draggingSelection;
      private boolean cursorInitialized;
      private int cursorIndex;
      private int selectionAnchor;
      private float textX;
      private float textWidth;
      private float x;
      private float y;
      private float width;
      private float height;
      private static final long FOCUS_DURATION_MILLIS = 120L;
      private static final long CURSOR_DURATION_MILLIS = 75L;
      private static final long SELECTION_DURATION_MILLIS = 90L;
      private static final float PADDING = 8.0F;
      private static final float ICON_GAP = 4.0F;
      private static final float TEXT_SIZE = 6.0F;
      private static final float ICON_SIZE = 8.5F;
      private static final float PANEL_RADIUS = 6.0F;
      private static final float SELECTION_WIDTH_PADDING = 4.0F;
      private static final float SELECTION_ALPHA_FACTOR = 0.35F;
      private static final long CURSOR_BLINK_MILLIS = 520L;
      private static final long CURSOR_BLINK_PERIOD = 2L;
      private static final float CURSOR_DIM_ALPHA = 0.7F;
      private static final float CURSOR_WIDTH = 1.3F;
      private static final float CHARACTER_BASE_SCALE = 0.84F;
      private static final float CHARACTER_SCALE_GAIN = 0.16F;
      private static final float CURSOR_MEASURE_TEXT_SIZE = 6.0F;
      private static final float DELETED_CHARACTER_MEASURE_SIZE = 6.0F;
      private static final float GHOST_BASE_SCALE = 0.82F;
      private static final float GHOST_SCALE_GAIN = 0.18F;
      private static final float GHOST_REMOVAL_THRESHOLD = 0.03F;

      private int getCursorIndexAt(float relativeX) {
         float width = 0.0F;

         for (int index = 0; index < this.text.length(); index++) {
            float characterWidth = Fonts.SUS_MEDIUM.get(CURSOR_MEASURE_TEXT_SIZE).stringWidth(String.valueOf(this.text.charAt(index)));
            if (relativeX < width + characterWidth / 2.0F) {
               return index;
            }

            width += characterWidth;
         }

         return this.text.length();
      }

      private void dragSelection(float mouseX) {
         if (this.draggingSelection) {
            this.cursorIndex = this.getCursorIndexAt(mouseX - this.textX);
         }
      }

      private void renderAnimatedText(
         sg.DiscordPresenceSettingsScreen screen,
         float x,
         float y,
         float textSize,
         int color,
         int alpha
      ) {
         float[] characterX = new float[]{x};

         for (int index = 0; index < this.text.length(); index++) {
            sg.DiscordPresenceSettingsScreen.Field.CharAnim characterAnimation = this.characterAnimations.get(index);
            characterAnimation.visibilityAnimation.animateTo(1.0F);
            characterAnimation.updateOffset(characterX[0] - x);
            float visibility = characterAnimation.visibilityAnimation.getValue();
            String character = String.valueOf(this.text.charAt(index));
            this.renderScaledText(
               character,
               x + characterAnimation.offsetAnimation.getValue(),
               y,
               textSize,
               CHARACTER_BASE_SCALE + visibility * CHARACTER_SCALE_GAIN,
               ColorUtils.withAlpha(color, Math.round(ColorUtils.alpha(color) * visibility))
            );
            characterX[0] += Fonts.SUS_MEDIUM.get(textSize).stringWidth(character);
         }

         this.deletedCharacters.removeIf(removedGhost -> removedGhost.visibilityAnimation.getValue() <= GHOST_REMOVAL_THRESHOLD && removedGhost.visibilityAnimation.isFinished());
         this.deletedCharacters
            .forEach(
               ghost -> {
                  ghost.visibilityAnimation.animateTo(0.0F);
                  float ghostVisibility = ghost.visibilityAnimation.getValue();
                  this.renderScaledText(
                     String.valueOf(ghost.character),
                     x + ghost.offset,
                     y,
                     textSize,
                     GHOST_BASE_SCALE + ghostVisibility * GHOST_SCALE_GAIN,
                     ColorUtils.argb(255, 255, 255, Math.round(alpha * ghostVisibility))
                  );
               }
            );
      }

      private boolean deleteForward() {
         if (this.hasSelection()) {
            this.deleteSelection();
            return true;
         }

         if (this.cursorIndex >= this.text.length()) {
            return true;
         }

         this.spawnDeletedCharacters(this.cursorIndex, this.cursorIndex + 1);
         this.text = this.text.substring(0, this.cursorIndex) + this.text.substring(this.cursorIndex + 1);
         if (this.cursorIndex < this.characterAnimations.size()) {
            this.characterAnimations.remove(this.cursorIndex);
         }

         return true;
      }

      private void render(
         sg.DiscordPresenceSettingsScreen screen,
         String icon,
         float x,
         float y,
         float width,
         float height
      ) {
         float padding = screen.scale(PADDING);
         float iconGap = screen.scale(ICON_GAP);
         float textSize = screen.scale(TEXT_SIZE);
         float iconSize = screen.scale(ICON_SIZE);
         int alpha = screen.getAlpha();
         this.focusAnimation.animateTo(this.focused ? 1.0F : 0.0F);
         this.selectionAnimation.animateTo(this.hasSelection() ? 1.0F : 0.0F);
         this.syncCharacterAnimations();
         int textColor = ColorUtils.lerp(
            ColorUtils.argb(130, 131, 130, alpha), ColorUtils.argb(255, 255, 255, alpha), this.focusAnimation.getValue()
         );
         float iconWidth = Fonts.ICONS_NEW.get(iconSize).stringWidth(icon);
         this.setBounds(x, y, width, height);
         this.textX = x + padding + iconWidth + iconGap;
         this.textWidth = width - padding * 2.0F - iconWidth - iconGap;
         screen.drawPanel(
            x, y, width, height, screen.scale(PANEL_RADIUS)
         );
         Fonts.ICONS_NEW
            .get(iconSize)
            .drawStringVerticallyCentered(
               icon,
               x + padding,
               y + height / 2.0F,
               textColor
            );
         float textY = y
            + height / 2.0F
            - Fonts.SUS_MEDIUM.get(textSize).fontSize() / 2.0F;
         float scissorPadding = screen.scale(2.0F);
         screen.withScissor(
            this.textX - screen.scale(2.0F),
            textY - scissorPadding,
            this.textWidth + screen.scale(1.0F),
            Fonts.SUS_MEDIUM.get(textSize).fontSize() + scissorPadding * 2.0F,
            () -> {
               this.renderSelection(screen, textY, textSize, alpha);
               if (this.text.isEmpty() && !this.focused) {
                  Fonts.SUS_MEDIUM.get(textSize).drawString(this.placeholder, this.textX, textY, textColor);
               } else {
                  this.renderAnimatedText(
                     screen,
                     this.textX,
                     textY,
                     textSize,
                     textColor,
                     alpha
                  );
               }

               this.renderCursor(screen, textY, textSize, alpha);
            }
         );
      }

      private boolean deleteBackward() {
         if (this.hasSelection()) {
            this.deleteSelection();
            return true;
         }

         if (this.cursorIndex <= 0) {
            return true;
         }

         this.spawnDeletedCharacters(this.cursorIndex - 1, this.cursorIndex);
         this.text = this.text.substring(0, this.cursorIndex - 1) + this.text.substring(this.cursorIndex);
         if (this.cursorIndex - 1 < this.characterAnimations.size()) {
            this.characterAnimations.remove(this.cursorIndex - 1);
         }

         this.cursorIndex--;
         this.selectionAnchor = this.cursorIndex;
         return true;
      }

      private int getSelectionStart() {
         return Math.min(this.cursorIndex, this.selectionAnchor);
      }

      private void beginSelection(float mouseX) {
         this.cursorIndex = this.getCursorIndexAt(mouseX - this.textX);
         this.selectionAnchor = this.cursorIndex;
         this.draggingSelection = true;
      }

      private void syncCharacterAnimations() {
         while (this.characterAnimations.size() < this.text.length()) {
            this.characterAnimations.add(new sg.DiscordPresenceSettingsScreen.Field.CharAnim(true));
         }

         while (this.characterAnimations.size() > this.text.length()) {
            this.characterAnimations.remove(this.characterAnimations.size() - 1);
         }

         this.cursorIndex = Math.min(this.cursorIndex, this.text.length());
         this.selectionAnchor = Math.min(this.selectionAnchor, this.text.length());
         if (!this.focused) {
            this.selectionAnchor = this.cursorIndex;
         }
      }

      private void spawnDeletedCharacters(int start, int end) {
         for (int index = start; index < end; index++) {
            this.deletedCharacters
               .add(
                  new sg.DiscordPresenceSettingsScreen.Field.Ghost(
                     this.text.charAt(index), Fonts.SUS_MEDIUM.get(DELETED_CHARACTER_MEASURE_SIZE).stringWidth(this.text.substring(0, index))
                  )
               );
         }
      }

      private boolean insertCharacter(char character) {
         if (Character.isISOControl(character)) {
            return false;
         }

         this.deleteSelection();
         this.text = this.text.substring(0, this.cursorIndex) + character + this.text.substring(this.cursorIndex);
         this.characterAnimations.add(this.cursorIndex, new sg.DiscordPresenceSettingsScreen.Field.CharAnim(false));
         this.cursorIndex++;
         this.selectionAnchor = this.cursorIndex;
         return true;
      }

      private boolean contains(float mouseX, float mouseY) {
         return mouseX >= this.x
            && mouseX <= this.x + this.width
            && mouseY >= this.y
            && mouseY <= this.y + this.height;
      }

      private void clear() {
         this.text = "";
         this.cursorIndex = 0;
         this.selectionAnchor = 0;
      }

      private void copySelection() {
         if (this.hasSelection()) {
            Minecraft.getInstance().keyboardHandler.setClipboard(this.text.substring(this.getSelectionStart(), this.getSelectionEnd()));
         }
      }

      private void renderSelection(sg.DiscordPresenceSettingsScreen screen, float y, float textSize, int alpha) {
         if (this.hasSelection()) {
            float selectionX = this.textX
               + Fonts.SUS_MEDIUM.get(textSize).stringWidth(this.text.substring(0, this.getSelectionStart()));
            float selectionWidth = Fonts.SUS_MEDIUM.get(textSize).stringWidth(this.text.substring(this.getSelectionStart(), this.getSelectionEnd()));
            float textHeight = Fonts.SUS_MEDIUM.get(textSize).fontSize();
            sg.ShaderGuiDrawing.Rounded.draw(
               selectionX - screen.scale(2.0F),
               y - screen.scale(1.0F),
               selectionWidth + screen.scale(SELECTION_WIDTH_PADDING),
               textHeight + screen.scale(2.0F),
               screen.scale(2.0F),
               ColorUtils.argb(66, 135, 245, Math.round(alpha * SELECTION_ALPHA_FACTOR * this.selectionAnimation.getValue()))
            );
         }
      }

      private void setFocused(boolean focused) {
         this.focused = focused;
         if (!this.focused) {
            this.clearFocus();
         }
      }

      private boolean moveCursor(boolean right, boolean select) {
         int previousCursor = this.cursorIndex;
         this.cursorIndex = Math.max(0, Math.min(this.text.length(), this.cursorIndex + (right ? 1 : -1)));
         if (select && !this.hasSelection()) {
            this.selectionAnchor = previousCursor;
         }

         if (!select) {
            this.selectionAnchor = this.cursorIndex;
         }

         return true;
      }

      private void setBounds(float x, float y, float width, float height) {
         this.x = x;
         this.y = y;
         this.width = width;
         this.height = height;
      }

      private boolean moveCursorToEdge(boolean end, boolean select) {
         int previousCursor = this.cursorIndex;
         this.cursorIndex = end ? this.text.length() : 0;
         if (select && !this.hasSelection()) {
            this.selectionAnchor = previousCursor;
         }

         if (!select) {
            this.selectionAnchor = this.cursorIndex;
         }

         return true;
      }

      private int getSelectionEnd() {
         return Math.max(this.cursorIndex, this.selectionAnchor);
      }

      private void deleteSelection() {
         if (this.hasSelection()) {
            int start = this.getSelectionStart();
            int end = this.getSelectionEnd();
            this.spawnDeletedCharacters(start, end);
            this.text = this.text.substring(0, start) + this.text.substring(end);

            for (int index = end - 1;
               index >= start;
               index--
            ) {
               if (index < this.characterAnimations.size()) {
                  this.characterAnimations.remove(index);
               }
            }

            this.cursorIndex = start;
            this.selectionAnchor = this.cursorIndex;
         }
      }

      private void renderScaledText(
         String text,
         float x,
         float y,
         float textSize,
         float scale,
         int color
      ) {
         float scaledSize = textSize * scale;
         float width = Fonts.SUS_MEDIUM.get(textSize).stringWidth(text);
         float height = Fonts.SUS_MEDIUM.get(textSize).fontSize();
         float scaledWidth = Fonts.SUS_MEDIUM.get(scaledSize).stringWidth(text);
         float scaledHeight = Fonts.SUS_MEDIUM.get(scaledSize).fontSize();
         Fonts.SUS_MEDIUM
            .get(scaledSize)
            .drawString(
               text,
               x + (width - scaledWidth) / 2.0F,
               y + (height - scaledHeight) / 2.0F,
               color
            );
      }

      private boolean keyPressed(int keyCode, int modifiers) {
         boolean control = (modifiers & 2) != 0;
         boolean shift = (modifiers & 1) != 0;
         if (control && keyCode == 65) {
            this.selectionAnchor = 0;
            this.cursorIndex = this.text.length();
            return true;
         } else if (control && keyCode == 67) {
            this.copySelection();
            return true;
         } else if (control && keyCode == 88) {
            this.copySelection();
            this.deleteSelection();
            return true;
         } else if (keyCode == 259) {
            return this.deleteBackward();
         } else if (keyCode == 261) {
            return this.deleteForward();
         } else if (keyCode == 263 || keyCode == 262) {
            return this.moveCursor(keyCode == 262, shift);
         } else {
            return keyCode != 268 && keyCode != 269 ? true : this.moveCursorToEdge(keyCode == 269, shift);
         }
      }

      private void insertText(String text) {
         if (text != null && !text.isEmpty()) {
            this.deleteSelection();
            this.text = this.text.substring(0, this.cursorIndex) + text + this.text.substring(this.cursorIndex);
            int[] index = new int[]{this.cursorIndex};
            text.chars()
               .forEach(character -> this.characterAnimations.add((int)(index[0]++), new sg.DiscordPresenceSettingsScreen.Field.CharAnim(false)));
            this.cursorIndex = this.cursorIndex + text.length();
            this.selectionAnchor = this.cursorIndex;
         }
      }

      private Field(String placeholder) {
         this.focusAnimation = new Animation(Easing.SINE_IN_OUT, FOCUS_DURATION_MILLIS);
         this.cursorAnimation = new Animation(Easing.SINE_IN_OUT, CURSOR_DURATION_MILLIS);
         this.selectionAnimation = new Animation(Easing.SINE_IN_OUT, SELECTION_DURATION_MILLIS);
         this.text = "";
         this.placeholder = placeholder;
      }

      private void clearFocus() {
         this.focused = false;
         this.draggingSelection = false;
         this.selectionAnchor = this.cursorIndex;
      }

      private void renderCursor(sg.DiscordPresenceSettingsScreen screen, float y, float textSize, int alpha) {
         if (this.focused && !this.hasSelection()) {
            float cursorX = this.textX + Fonts.SUS_MEDIUM.get(textSize).stringWidth(this.text.substring(0, this.cursorIndex));
            if (!this.cursorInitialized) {
               this.cursorAnimation.snapTo(cursorX);
               this.cursorInitialized = true;
            }

            this.cursorAnimation.animateTo(cursorX);
            float blinkAlpha = System.currentTimeMillis() / CURSOR_BLINK_MILLIS % CURSOR_BLINK_PERIOD == 0L ? 1.0F : CURSOR_DIM_ALPHA;
            float cursorHeight = Fonts.SUS_MEDIUM.get(textSize).fontSize() + screen.scale(2.0F);
            float cursorWidth = screen.scale(CURSOR_WIDTH);
            int cursorColor = ColorUtils.withAlpha(
               screen.getThemeColor(), Math.round(alpha * blinkAlpha * this.focusAnimation.getValue())
            );
            sg.ShaderGuiDrawing.Rounded.draw(
               this.cursorAnimation.getValue(),
               y - screen.scale(1.0F),
               cursorWidth,
               cursorHeight,
               cursorWidth / 2.0F,
               cursorColor
            );
         }
      }

      private boolean hasSelection() {
         return this.cursorIndex != this.selectionAnchor;
      }

      private static final class CharAnim {
         private final Animation visibilityAnimation;
         private final Animation offsetAnimation;
         private boolean offsetInitialized;
         private static final long VISIBILITY_DURATION_MILLIS = 130L;
         private static final long OFFSET_DURATION_MILLIS = 120L;

         private void updateOffset(float offset) {
            if (!this.offsetInitialized) {
               this.offsetAnimation.snapTo(offset);
               this.offsetInitialized = true;
            }

            this.offsetAnimation.animateTo(offset);
         }

         private CharAnim(boolean visible) {
            this.visibilityAnimation = new Animation(Easing.SINE_OUT, VISIBILITY_DURATION_MILLIS);
            this.offsetAnimation = new Animation(Easing.SINE_OUT, OFFSET_DURATION_MILLIS);
            this.visibilityAnimation.snapTo(visible ? 1.0F : 0.0F);
         }
      }

      private static final class Ghost {
         private final char character;
         private final float offset;
         private final Animation visibilityAnimation;
         private static final long FADE_DURATION_MILLIS = 110L;

         private Ghost(char character, float offset) {
            this.visibilityAnimation = new Animation(Easing.SINE_IN_OUT, FADE_DURATION_MILLIS);
            this.character = character;
            this.offset = offset;
            this.visibilityAnimation.snapTo(1.0F);
         }
      }
   }

   private static final class Row {
      private final DiscordRichPresence.Button button;
      private final Animation visibilityAnimation;
      private final Animation hoverAnimation;
      private final boolean required;
      private boolean removed;
      private static final long VISIBILITY_DURATION_MILLIS = 220L;
      private static final long HOVER_DURATION_MILLIS = 130L;
      private static final float TEXT_SIZE = 6.0F;
      private static final float ICON_SIZE = 8.5F;
      private static final float ALPHA_SCALE = 255.0F;
      private static final float COLLAPSE_CENTER_FACTOR = 0.5F;
      private static final float ICON_GAP = 4.0F;
      private static final String REMOVE_MEASURE_ICON = "s";
      private static final float PANEL_RADIUS = 6.0F;
      private static final float REMOVE_ICON_VISIBILITY_THRESHOLD = 0.01F;
      private static final String REMOVE_RENDER_ICON = "s";

      private void render(
         sg.DiscordPresenceSettingsScreen screen,
         float x,
         float y,
         float width,
         float height
      ) {
         float textSize = screen.scale(TEXT_SIZE);
         float iconSize = screen.scale(ICON_SIZE);
         float visibility = this.visibilityAnimation.getValue();
         int alpha = Math.round(ALPHA_SCALE * screen.alpha * visibility);
         float animatedY = y + height * (1.0F - visibility) * COLLAPSE_CENTER_FACTOR;
         float animatedHeight = height * visibility;
         float hoverVisibility = this.required ? 0.0F : this.hoverAnimation.getValue();
         float iconGap = screen.scale(ICON_GAP);
         float iconWidth = Fonts.ICONS_NEW.get(iconSize).stringWidth(REMOVE_MEASURE_ICON);
         float labelWidth = Fonts.SUS_MEDIUM.get(textSize).stringWidth(this.button.name());
         float contentWidth = labelWidth
            + (iconWidth + iconGap) * hoverVisibility;
         float contentX = x + width / 2.0F - contentWidth / 2.0F;
         float savedAlpha = screen.alpha;
         screen.alpha = savedAlpha * visibility;
         screen.drawPanel(
            x, animatedY, width, animatedHeight, screen.scale(PANEL_RADIUS)
         );
         screen.alpha = savedAlpha;
         screen.withScissor(
            x,
            animatedY,
            width,
            animatedHeight,
            () -> {
               if (hoverVisibility > REMOVE_ICON_VISIBILITY_THRESHOLD) {
                  Fonts.ICONS_NEW
                     .get(iconSize)
                     .drawStringVerticallyCentered(
                        REMOVE_RENDER_ICON,
                        contentX,
                        animatedY + animatedHeight / 2.0F,
                        ColorUtils.argb(190, 190, 189, Math.round(alpha * hoverVisibility))
                     );
               }

               Fonts.SUS_MEDIUM
                  .get(textSize)
                  .drawStringVerticallyCentered(
                     this.button.name(),
                     contentX + (iconWidth + iconGap) * hoverVisibility,
                     animatedY + animatedHeight / 2.0F,
                     ColorUtils.argb(190, 190, 189, alpha)
                  );
            }
         );
      }

      private Row(DiscordRichPresence.Button button, boolean required) {
         this.visibilityAnimation = new Animation(Easing.SINE_IN_OUT, VISIBILITY_DURATION_MILLIS);
         this.hoverAnimation = new Animation(Easing.SINE_IN_OUT, HOVER_DURATION_MILLIS);
         this.button = button;
         this.required = required;
         this.visibilityAnimation.snapTo(0.0F);
      }
   }
}
