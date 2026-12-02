package sg;

import britva.client.module.impl.player.AutoSell;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.awt.Color;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.function.Predicate;
import lombok.Generated;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

public class AutoBuyItemEditor {
   private final Minecraft minecraft = Minecraft.getInstance();
   private final EditBox[] editBoxes = new EditBox[3];
   private final Button[] buttons = new Button[4];
   private final NumberFormat numberFormat = NumberFormat.getInstance(Locale.US);
   private AbstractSliderButton percentSlider;
   private boolean visible = false;
   public static boolean editorVisible = false;
   private int percent = 50;
   private boolean draggingPercent = false;
   private String itemName = "";
   private EditBox focusedEditBox = null;
   private static final String BUY_PRICE_INPUT_LABEL = "Buy Price";
   private static final String BUY_PRICE_COMMIT_LABEL = "Done";
   private static final String SELL_COUNT_INPUT_LABEL = "Sell Count";
   private static final String SELL_COUNT_COMMIT_LABEL = "Done";
   private static final String SELL_PRICE_INPUT_LABEL = "Sell Price";
   private static final String SELL_PRICE_COMMIT_LABEL = "Done";
   private static final double INITIAL_PERCENT_SLIDER_VALUE = 0.5;
   private static final String PRICE_INPUT_PATTERN = "[0-9,]*";
   private static final String FIXED_SELL_MODE = "Фиксированная";
   private static final String SELL_PRICE_GROUP_SEPARATOR = ",";
   private static final String BUY_PRICE_GROUP_SEPARATOR = ",";
   private static final String ZERO_PRICE = "0";
   private static final double PERCENT_SCALE = 100.0;
   private static final String BUY_PRICE_LABEL = "Buy Price";
   private static final String SELL_COUNT_LABEL = "Sell Count";
   private static final String SELL_PRICE_LABEL = "Sell Price";
   private static final String AUTO_SETUP_LABEL = "AutoSetup";
   private static final String FORMAT_GROUP_SEPARATOR = ",";

   private void refreshBuyPrice() {
      this.editBoxes[0].setValue(this.formatNumber(sg.AutoBuyItemSettings.getPrice(this.itemName)));
   }

   private void commitFocusedInput() {
      if (this.focusedEditBox == this.editBoxes[0]) {
         this.commitBuyPrice();
      } else if (this.focusedEditBox == this.editBoxes[1]) {
         this.commitSellCount();
      } else if (this.focusedEditBox == this.editBoxes[2]) {
         this.commitSellPrice();
      }
   }

   public boolean mouseDragged(
      double mouseX, double mouseY, int button, double deltaX, double deltaY
   ) {
      if (!this.visible) {
         return false;
      } else {
         return this.draggingPercent && this.percentSlider != null
            ? this.percentSlider
               .mouseDragged(mouseX, mouseY, button, deltaX, deltaY)
            : false;
      }
   }

   private void commitBuyPrice(EditBox editBox, boolean commit) {
      try {
         String text = editBox.getValue().replaceAll(BUY_PRICE_GROUP_SEPARATOR, "").trim();
         int price = text.isEmpty() ? 0 : Integer.parseInt(text);
         if (commit) {
            sg.AutoBuyItemSettings.get();
            sg.AutoBuyItemSettings.setPrice(this.itemName, price);
         }

         this.refreshBuyPriceAvailability();
      } catch (Exception ignoredBuyPriceError) {
      }
   }

   private void refreshBuyPriceAvailability() {
      if (!sg.AutoBuyItemSettings.hasPrice(this.itemName)) {
         this.editBoxes[0].setValue(ZERO_PRICE);
      } else {
         this.refreshBuyPrice();
      }
   }

   private EditBox createEditBox(int x, int y, String label, Predicate<String> filter) {
      EditBox editBox = new EditBox(
         this.minecraft.font, x, y, 80, 18, Component.literal(label)
      );
      editBox.setFilter(filter);
      editBox.setMaxLength(11);
      return editBox;
   }

   private void commitSellPrice() {
      try {
         String text = this.editBoxes[2].getValue().replaceAll(SELL_PRICE_GROUP_SEPARATOR, "").trim();
         int price = text.isEmpty() ? 0 : Integer.parseInt(text);
         sg.AutoBuyConfig.getInstance().getGuiSettings().put(this.sellPriceConfigKey(), new JsonPrimitive(price));
         sg.AutoBuyConfig.getInstance().saveActive();
      } catch (Exception ignoredSellPriceError) {
      }
   }

   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      if (!this.visible) {
         return false;
      } else if (this.draggingPercent) {
         this.draggingPercent = false;
         this.percentSlider.mouseReleased(mouseX, mouseY, button);
         return true;
      } else {
         return false;
      }
   }

   private String sellCountConfigKey() {
      return "count_" + this.itemName;
   }

   @Generated
   public String getItemName() {
      return this.itemName;
   }

   private void createControls(int left, int top) {
      int controlsTop = top + 10;
      int buyControlsX = left - 84;
      int sellControlsX = left + 179;
      this.editBoxes[0] = this.createEditBox(buyControlsX, controlsTop, BUY_PRICE_INPUT_LABEL, this::isValidPriceInput);
      this.buttons[0] = this.createButton(buyControlsX, controlsTop + 30, BUY_PRICE_COMMIT_LABEL, this::commitBuyPrice);
      this.editBoxes[1] = this.createEditBox(sellControlsX, controlsTop, SELL_COUNT_INPUT_LABEL, this::isValidSellCount);
      this.buttons[1] = this.createButton(sellControlsX, controlsTop + 30, SELL_COUNT_COMMIT_LABEL, this::commitSellCount);
      this.editBoxes[2] = this.createEditBox(sellControlsX, controlsTop + 60, SELL_PRICE_INPUT_LABEL, this::isValidPriceInput);
      this.buttons[2] = this.createButton(sellControlsX, controlsTop + 90, SELL_PRICE_COMMIT_LABEL, this::commitSellPrice);
      this.percentSlider = new AbstractSliderButton(buyControlsX, controlsTop + 70, 80, 20, Component.literal(""), INITIAL_PERCENT_SLIDER_VALUE) {
         private static final double PERCENT_SCALE = 100.0;

         @Override
         protected void applyValue() {
         }

         @Override
         public void updateMessage() {
            int percent = (int)(this.value * PERCENT_SCALE);
            sg.AutoBuyItemEditor.this.percent = percent;
            this.setMessage(Component.literal("Percent: " + percent + "%"));
            sg.AutoBuyConfig.getInstance().getGuiSettings().put(sg.AutoBuyItemEditor.this.percentConfigKey(), new JsonPrimitive(sg.AutoBuyItemEditor.this.percent));
            sg.AutoBuyConfig.getInstance().saveActive();
         }
      };
   }

   private boolean isValidPriceInput(String text) {
      return text.isEmpty() || text.matches(PRICE_INPUT_PATTERN);
   }

   private boolean isFixedSellMode() {
      try {
         return AutoSell.instance.get().sellMode.isSelected(FIXED_SELL_MODE);
      } catch (Exception ignoredModeError) {
         return false;
      }
   }

   public static void setAllPercents(int percent) {
      for (String itemName : sg.AuctionItemNames.UNIT_PRICED_ITEMS.keySet()) {
         sg.AutoBuyConfig.getInstance().getGuiSettings().put("percent_" + itemName, new JsonPrimitive(percent));
      }

      sg.AutoBuyConfig.getInstance().saveActive();
   }

   private void formatPriceInput(EditBox editBox) {
      try {
         if (editBox == this.editBoxes[1]) {
            return;
         }

         String text = editBox.getValue().replace(FORMAT_GROUP_SEPARATOR, "");
         if (text.isEmpty()) {
            return;
         }

         int value = Integer.parseInt(text);
         String formatted = this.numberFormat.format(value);
         if (!formatted.equals(editBox.getValue())) {
            editBox.setValue(formatted);
            editBox.setCursorPosition(formatted.length());
         }
      } catch (Exception ignoredFormatError) {
      }
   }

   public void tick() {
      if (this.visible) {
         for (EditBox editBox : this.editBoxes) {
            if (editBox != null && editBox.isFocused()) {
               editBox.setCursorPosition(editBox.getCursorPosition());
            }
         }
      }
   }

   public boolean hasFocusedInput() {
      return this.visible && this.focusedEditBox != null;
   }

   private String formatNumber(int number) {
      return this.numberFormat.format(number);
   }

   public boolean charTyped(char character, int modifiers) {
      if (!this.visible || this.focusedEditBox == null) {
         return false;
      } else if (this.focusedEditBox.charTyped(character, modifiers)) {
         this.formatPriceInput(this.focusedEditBox);
         return true;
      } else {
         return false;
      }
   }

   private String sellPriceConfigKey() {
      return "sellprice_" + this.itemName;
   }

   private boolean isValidSellCount(String text) {
      if (text.isEmpty()) {
         return true;
      }

      try {
         int count = Integer.parseInt(text);
         return count > 0 && count <= 64;
      } catch (Exception ignoredParseError) {
         return false;
      }
   }

   public AutoBuyItemEditor(int left, int top) {
      this.numberFormat.setGroupingUsed(true);
      this.createControls(left, top);
   }

   public void setItemName(String itemName) {
      this.itemName = itemName;
      JsonElement percentValue = sg.AutoBuyConfig.getInstance().getGuiSettings().get(this.percentConfigKey());
      if (percentValue != null && percentValue.isJsonPrimitive()) {
         this.percent = percentValue.getAsInt();
      } else {
         this.percent = 75;
         sg.AutoBuyConfig.getInstance().getGuiSettings().put(this.percentConfigKey(), new JsonPrimitive(this.percent));
         sg.AutoBuyConfig.getInstance().saveActive();
      }

      if (this.percentSlider != null) {
         this.percentSlider.value = this.percent / PERCENT_SCALE;
         this.percentSlider.updateMessage();
      }

      if (this.editBoxes[1] != null) {
         JsonElement countValue = sg.AutoBuyConfig.getInstance().getGuiSettings().get(this.sellCountConfigKey());
         int count = countValue != null && countValue.isJsonPrimitive()
            ? countValue.getAsInt()
            : 1;
         this.editBoxes[1].setValue(String.valueOf(count));
      }

      if (this.editBoxes[2] != null) {
         JsonElement sellPriceValue = sg.AutoBuyConfig.getInstance().getGuiSettings().get(this.sellPriceConfigKey());
         int sellPrice = sellPriceValue != null && sellPriceValue.isJsonPrimitive()
            ? sellPriceValue.getAsInt()
            : 0;
         this.editBoxes[2].setValue(this.formatNumber(sellPrice));
      }

      this.refreshBuyPriceAvailability();
   }

   private void commitBuyPrice() {
      this.commitBuyPrice(this.editBoxes[0], true);
   }

   private Button createButton(int x, int y, String label, Runnable action) {
      return Button.builder(Component.literal(label), button -> action.run())
         .bounds(x, y, 80, 18)
         .build();
   }

   @Generated
   public boolean isVisible() {
      return this.visible;
   }

   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (!this.visible || this.focusedEditBox == null) {
         return false;
      } else if (keyCode == 257 || keyCode == 335) {
         this.commitFocusedInput();
         return true;
      } else if (this.focusedEditBox.keyPressed(keyCode, scanCode, modifiers)) {
         this.formatPriceInput(this.focusedEditBox);
         return true;
      } else {
         return false;
      }
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      editorVisible = this.visible;
      if (this.visible) {
         Font font = this.minecraft.font;
         this.editBoxes[0].render(graphics, mouseX, mouseY, partialTick);
         this.buttons[0].render(graphics, mouseX, mouseY, partialTick);
         graphics.drawString(
            font, BUY_PRICE_LABEL, this.editBoxes[0].getX() + 17, this.editBoxes[0].getY() - 10, Color.WHITE.getRGB()
         );
         if (sg.AuctionItemNames.isUnitPriced(this.itemName)) {
            this.editBoxes[1].render(graphics, mouseX, mouseY, partialTick);
            this.buttons[1].render(graphics, mouseX, mouseY, partialTick);
            graphics.drawString(
               font, SELL_COUNT_LABEL, this.editBoxes[1].getX() + 17, this.editBoxes[1].getY() - 10, Color.WHITE.getRGB()
            );
         }

         if (this.isFixedSellMode()) {
            this.editBoxes[2].render(graphics, mouseX, mouseY, partialTick);
            this.buttons[2].render(graphics, mouseX, mouseY, partialTick);
            graphics.drawString(
               font, SELL_PRICE_LABEL, this.editBoxes[2].getX() + 17, this.editBoxes[2].getY() - 10, Color.WHITE.getRGB()
            );
         }

         int sliderCenterX = this.percentSlider.x + this.percentSlider.getWidth() / 2;
         String label = AUTO_SETUP_LABEL;
         int labelWidth = font.width(label);
         graphics.drawString(
            font,
            label,
            sliderCenterX - labelWidth / 2,
            this.percentSlider.getY() - 12,
            Color.WHITE.getRGB()
         );
         this.percentSlider.render(graphics, mouseX, mouseY, partialTick);
      }
   }

   private void commitSellCount() {
      try {
         String text = this.editBoxes[1].getValue().trim();
         int count = text.isEmpty() ? 1 : Integer.parseInt(text);
         if (count < 1) {
            count = 1;
         }

         if (count > 64) {
            count = 64;
         }

         sg.AutoBuyConfig.getInstance().getGuiSettings().put(this.sellCountConfigKey(), new JsonPrimitive(count));
         sg.AutoBuyConfig.getInstance().saveActive();
      } catch (Exception ignoredSellCountError) {
      }
   }

   private void focusInput(EditBox focused) {
      if (this.focusedEditBox != null) {
         this.focusedEditBox.setFocused(false);
      }

      this.focusedEditBox = focused;

      for (EditBox editBox : this.editBoxes) {
         if (editBox != null) {
            editBox.setFocused(editBox == focused);
         }
      }
   }

   @Generated
   public void setVisible(boolean visible) {
      this.visible = visible;
   }

   private String percentConfigKey() {
      return "percent_" + this.itemName;
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (!this.visible) {
         return false;
      }

      if (this.percentSlider != null && this.percentSlider.mouseClicked(mouseX, mouseY, button)) {
         this.draggingPercent = true;
         this.focusInput(null);
         return true;
      }

      for (int inputIndex = 0; inputIndex < this.editBoxes.length; inputIndex++) {
         EditBox editBox = this.editBoxes[inputIndex];
         if (editBox != null) {
            boolean inputVisible;
            if (inputIndex == 0) {
               inputVisible = true;
            } else if (inputIndex == 1) {
               inputVisible = sg.AuctionItemNames.isUnitPriced(this.itemName);
            } else if (inputIndex == 2) {
               inputVisible = this.isFixedSellMode();
            } else {
               inputVisible = false;
            }

            if (inputVisible && editBox.mouseClicked(mouseX, mouseY, button)) {
               this.focusInput(editBox);
               return true;
            }
         }
      }

      for (int buttonIndex = 0; buttonIndex < this.buttons.length; buttonIndex++) {
         Button clickedButton = this.buttons[buttonIndex];
         if (clickedButton != null
            && (buttonIndex != 1 || sg.AuctionItemNames.isUnitPriced(this.itemName))
            && (buttonIndex != 2 || this.isFixedSellMode())
            && clickedButton.mouseClicked(mouseX, mouseY, button)) {
            this.focusInput(null);
            return true;
         }
      }

      this.focusInput(null);
      return false;
   }
}
