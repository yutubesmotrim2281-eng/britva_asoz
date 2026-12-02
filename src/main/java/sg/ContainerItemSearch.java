package sg;

import britva.client.BritvaClient;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class ContainerItemSearch {
   private static final Minecraft minecraft = Minecraft.getInstance();
   private static final int EDITOR_HEIGHT = 14;
   private static final int EDITOR_TOP_GAP = 4;
   private final EditBox editBox;
   private final Font font;
   private String suggestion = "";
   private static final int intValue2 = 200;
   private static final int MIN_HIGHLIGHT_BRIGHTNESS = 190;
   private static final String SEARCH_LABEL = "Поиск";
   private static final String SEARCH_HINT = "поиск по названию";
   private static final float HIGHLIGHT_BRIGHTNESS_TARGET = 190.0F;
   private static final int HIGHLIGHT_ALPHA = -939524096;
   private static final String FORMATTING_CODE_REGEX = "§.";
   private static final String DISPLAY_PREFIX_REGEX = "^(?:\\s*[\\[(][^\\])]*[\\])])+";
   private static final String LEADING_SYMBOL_REGEX = "^[^\\p{L}\\p{N}]+";
   private static final int SUGGESTION_COLOR = 1442840575;

   private void updateSuggestion() {
      this.suggestion = "";
      String query = this.getQuery().toLowerCase(Locale.ROOT);
      if (!query.isEmpty() && minecraft.player != null) {
         AbstractContainerMenu menu = minecraft.player.containerMenu;
         int containerSlots = menu.slots.size() - 36;
         if (containerSlots < 0) {
            containerSlots = menu.slots.size();
         }

         String substringSuggestion = "";

         for (int slotIndex = 0; slotIndex < containerSlots; slotIndex++) {
            Slot slot = menu.getSlot(slotIndex);
            ItemStack stack = slot.getItem();
            if (!stack.isEmpty()) {
               String displayName = stack.getHoverName().getString();
               String normalizedName = displayName.toLowerCase(Locale.ROOT);
               if (normalizedName.startsWith(query)) {
                  this.suggestion = displayName;
                  return;
               }

               String strippedName = stripDisplayPrefixes(displayName);
               if (!strippedName.isEmpty() && strippedName.toLowerCase(Locale.ROOT).startsWith(query)) {
                  this.suggestion = strippedName;
                  return;
               }

               if (substringSuggestion.isEmpty() && normalizedName.contains(query)) {
                  substringSuggestion = strippedName.isEmpty() ? displayName : strippedName;
               }
            }
         }

         this.suggestion = substringSuggestion;
      }
   }

   public String getQuery() {
      return this.editBox.getValue().trim();
   }

   private static String normalizedName(ItemStack stack) {
      return stack.getHoverName().getString().toLowerCase(Locale.ROOT);
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      boolean insideEditor = mouseX >= this.editBox.getX()
         && mouseX <= this.editBox.getX() + this.editBox.getWidth()
         && mouseY >= this.editBox.getY()
         && mouseY <= this.editBox.getY() + 14;
      this.editBox.setFocused(insideEditor);
      return insideEditor && this.editBox.mouseClicked(mouseX, mouseY, button);
   }

   public boolean charTyped(char character, int modifiers) {
      return this.editBox.isFocused() && this.editBox.charTyped(character, modifiers);
   }

   public ContainerItemSearch(
      Screen screen, Font font, int containerX, int containerY, int containerWidth
   ) {
      this.font = font;
      this.editBox = new EditBox(
         font, containerX, containerY - 14 - 4, containerWidth, 14, Component.literal(SEARCH_LABEL)
      );
      this.editBox.setMaxLength(64);
      this.editBox.setBordered(true);
      this.editBox.setHint(Component.literal(SEARCH_HINT));
      this.editBox.setResponder(queryText -> this.updateSuggestion());
   }

   public boolean matches(ItemStack stack) {
      String query = this.getQuery();
      return !query.isEmpty() && stack != null && !stack.isEmpty()
         ? normalizedName(stack).contains(query.toLowerCase(Locale.ROOT))
         : false;
   }

   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (!this.editBox.isFocused()) {
         return false;
      }

      if (keyCode == 258) {
         if (!this.suggestion.isEmpty()) {
            this.editBox.setValue(this.suggestion);
            this.editBox.moveCursorToEnd(false);
         }

         return true;
      } else if (keyCode == 256) {
         this.editBox.setFocused(false);
         return true;
      } else {
         return this.editBox.keyPressed(keyCode, scanCode, modifiers);
      }
   }

   public EditBox getEditBox() {
      return this.editBox;
   }

   public static boolean isCurrentSearchFocused() {
      return minecraft.screen instanceof AbstractContainerScreen<?> screen
         && screen.britvaSearch != null
         && screen.britvaSearch.isFocused();
   }

   public boolean isFocused() {
      return this.editBox.isFocused();
   }

   private static String stripDisplayPrefixes(String displayName) {
      String stripped = displayName.replaceAll(FORMATTING_CODE_REGEX, "");
      stripped = stripped.replaceAll(DISPLAY_PREFIX_REGEX, "");
      stripped = stripped.replaceAll(LEADING_SYMBOL_REGEX, "");
      return stripped.trim();
   }

   public static boolean supportsContainer(Component title, AbstractContainerMenu menu) {
      return !(menu instanceof ChestMenu) && !(menu instanceof ShulkerBoxMenu)
         ? false
         : title != null && title.getContents() instanceof TranslatableContents;
   }

   public int getHighlightColor() {
      int themeColor = BritvaClient.getTheme().accentColor();
      int red = themeColor >> 16 & 0xFF;
      int green = themeColor >> 8 & 0xFF;
      int blue = themeColor & 0xFF;
      int brightness = Math.max(red, Math.max(green, blue));
      if (brightness == 0) {
         blue = 190;
         green = 190;
         red = 190;
      } else if (brightness < 190) {
         float brightnessScale = HIGHLIGHT_BRIGHTNESS_TARGET / brightness;
         red = Math.min(255, Math.round(red * brightnessScale));
         green = Math.min(255, Math.round(green * brightnessScale));
         blue = Math.min(255, Math.round(blue * brightnessScale));
      }

      return HIGHLIGHT_ALPHA | red << 16 | green << 8 | blue;
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      this.editBox.render(graphics, mouseX, mouseY, partialTick);
      String query = this.getQuery();
      if (!query.isEmpty() && !this.suggestion.isEmpty()) {
         if (this.suggestion.toLowerCase(Locale.ROOT).startsWith(query.toLowerCase(Locale.ROOT))) {
            String suggestionSuffix = this.suggestion.substring(query.length());
            if (!suggestionSuffix.isEmpty()) {
               int suggestionX = this.editBox.getX() + 4 + this.font.width(this.editBox.getValue());
               int suggestionY = this.editBox.getY();
               java.util.Objects.requireNonNull(this.font);
               suggestionY += (14 - 9) / 2;
               graphics.drawString(this.font, suggestionSuffix, suggestionX, suggestionY, SUGGESTION_COLOR, false);
            }
         }
      }
   }
}
