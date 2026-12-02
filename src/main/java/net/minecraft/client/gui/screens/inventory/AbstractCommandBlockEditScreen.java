package net.minecraft.client.gui.screens.inventory;

import net.minecraft.client.GameNarrator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.BaseCommandBlock;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class AbstractCommandBlockEditScreen extends Screen {
   private static final Component SET_COMMAND_LABEL = Component.translatable("advMode.setCommand");
   private static final Component COMMAND_LABEL = Component.translatable("advMode.command");
   private static final Component PREVIOUS_OUTPUT_LABEL = Component.translatable("advMode.previousOutput");
   protected EditBox commandEdit;
   protected EditBox previousEdit;
   protected Button doneButton;
   protected Button cancelButton;
   protected CycleButton<Boolean> outputButton;
   CommandSuggestions commandSuggestions;

   abstract int getPreviousY();

   @Override
   public void tick() {
      if (!this.getCommandBlock().isValid()) {
         this.onClose();
      }
   }

   @Override
   public boolean mouseClicked(double arg0_m2d0e002c09bdf55b, double arg1_m2d0e002c09bdf55b, int arg2_m2d0e002c09bdf55b) {
      return this.commandSuggestions.mouseClicked(arg0_m2d0e002c09bdf55b, arg1_m2d0e002c09bdf55b, arg2_m2d0e002c09bdf55b)
         ? true
         : super.mouseClicked(arg0_m2d0e002c09bdf55b, arg1_m2d0e002c09bdf55b, arg2_m2d0e002c09bdf55b);
   }

   abstract BaseCommandBlock getCommandBlock();

   @Override
   public void resize(Minecraft arg0_m3db6a986f566ff69, int arg1_m3db6a986f566ff69, int arg2_m3db6a986f566ff69) {
      String local4_1_m3db6a986f566ff69 = this.commandEdit.getValue();
      this.init(arg0_m3db6a986f566ff69, arg1_m3db6a986f566ff69, arg2_m3db6a986f566ff69);
      this.commandEdit.setValue(local4_1_m3db6a986f566ff69);
      this.commandSuggestions.updateCommandInfo();
   }

   @Override
   public boolean keyPressed(int arg0_ma558781ab8146b97, int arg1_ma558781ab8146b97, int arg2_ma558781ab8146b97) {
      if (this.commandSuggestions.keyPressed(arg0_ma558781ab8146b97, arg1_ma558781ab8146b97, arg2_ma558781ab8146b97)) {
         return true;
      }

      if (super.keyPressed(arg0_ma558781ab8146b97, arg1_ma558781ab8146b97, arg2_ma558781ab8146b97)) {
         return true;
      }

      if (arg0_ma558781ab8146b97 != 257 && arg0_ma558781ab8146b97 != 335) {
         return false;
      }

      this.onDone();
      return true;
   }

   @Override
   public void renderBackground(GuiGraphics arg0_m43f144d8d67bc60b, int arg1_m43f144d8d67bc60b, int arg2_m43f144d8d67bc60b, float arg3_m43f144d8d67bc60b) {
      this.renderTransparentBackground(arg0_m43f144d8d67bc60b);
   }

   @Override
   protected void setInitialFocus() {
      this.setInitialFocus(this.commandEdit);
   }

   @Override
   public boolean mouseScrolled(double arg0_m3efad4129a05d33b, double arg1_m3efad4129a05d33b, double arg2_m3efad4129a05d33b, double arg3_m3efad4129a05d33b) {
      return this.commandSuggestions.mouseScrolled(arg3_m3efad4129a05d33b)
         ? true
         : super.mouseScrolled(arg0_m3efad4129a05d33b, arg1_m3efad4129a05d33b, arg2_m3efad4129a05d33b, arg3_m3efad4129a05d33b);
   }

   protected void onDone() {
      BaseCommandBlock local1_1_m367c64f3f12eb3c3 = this.getCommandBlock();
      this.populateAndSendPacket(local1_1_m367c64f3f12eb3c3);
      if (!local1_1_m367c64f3f12eb3c3.isTrackOutput()) {
         local1_1_m367c64f3f12eb3c3.setLastOutput(null);
      }

      this.minecraft.setScreen(null);
   }

   @Override
   protected void init() {
      this.doneButton = this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_DONE, arg0_ma2013b93c4e81d6e -> this.onDone())
            .bounds(this.width / 2 - 4 - 150, this.height / 4 + 120 + 12, 150, 20)
            .build()
      );
      this.cancelButton = this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_CANCEL, arg0_m6fa5c0ad947156fc -> this.onClose())
            .bounds(this.width / 2 + 4, this.height / 4 + 120 + 12, 150, 20)
            .build()
      );
      boolean local1_1_m9e8d7291ac7146b9 = this.getCommandBlock().isTrackOutput();
      this.outputButton = this.addRenderableWidget(
         CycleButton.booleanBuilder(Component.literal("O"), Component.literal("X"))
            .withInitialValue(local1_1_m9e8d7291ac7146b9)
            .displayOnlyValue()
            .create(
               this.width / 2 + 150 - 20,
               this.getPreviousY(),
               20,
               20,
               Component.translatable("advMode.trackOutput"),
               (arg0_m129c1db1b95bc42f, arg1_m129c1db1b95bc42f) -> {
                  BaseCommandBlock local3_1_m129c1db1b95bc42f = this.getCommandBlock();
                  local3_1_m129c1db1b95bc42f.setTrackOutput(arg1_m129c1db1b95bc42f);
                  this.updatePreviousOutput(arg1_m129c1db1b95bc42f);
               }
            )
      );
      this.commandEdit = new EditBox(this.font, this.width / 2 - 150, 50, 300, 20, Component.translatable("advMode.command")) {
         @Override
         protected MutableComponent createNarrationMessage() {
            return super.createNarrationMessage().append(AbstractCommandBlockEditScreen.this.commandSuggestions.getNarrationMessage());
         }
      };
      this.commandEdit.setMaxLength(32500);
      this.commandEdit.setResponder(this::onEdited);
      this.addWidget(this.commandEdit);
      this.previousEdit = new EditBox(this.font, this.width / 2 - 150, this.getPreviousY(), 276, 20, Component.translatable("advMode.previousOutput"));
      this.previousEdit.setMaxLength(32500);
      this.previousEdit.setEditable(false);
      this.previousEdit.setValue("-");
      this.addWidget(this.previousEdit);
      this.commandSuggestions = new CommandSuggestions(this.minecraft, this, this.commandEdit, this.font, true, true, 0, 7, false, Integer.MIN_VALUE);
      this.commandSuggestions.setAllowSuggestions(true);
      this.commandSuggestions.updateCommandInfo();
      this.updatePreviousOutput(local1_1_m9e8d7291ac7146b9);
   }

   protected abstract void populateAndSendPacket(BaseCommandBlock var1);

   public AbstractCommandBlockEditScreen() {
      super(GameNarrator.NO_TITLE);
   }

   @Override
   public void render(GuiGraphics arg0_m943f99ef7ad14ace, int arg1_m943f99ef7ad14ace, int arg2_m943f99ef7ad14ace, float arg3_m943f99ef7ad14ace) {
      super.render(arg0_m943f99ef7ad14ace, arg1_m943f99ef7ad14ace, arg2_m943f99ef7ad14ace, arg3_m943f99ef7ad14ace);
      arg0_m943f99ef7ad14ace.drawCenteredString(this.font, SET_COMMAND_LABEL, this.width / 2, 20, 16777215);
      arg0_m943f99ef7ad14ace.drawString(this.font, COMMAND_LABEL, this.width / 2 - 150 + 1, 40, 10526880);
      this.commandEdit.render(arg0_m943f99ef7ad14ace, arg1_m943f99ef7ad14ace, arg2_m943f99ef7ad14ace, arg3_m943f99ef7ad14ace);
      int local5_1_m943f99ef7ad14ace = 75;
      if (!this.previousEdit.getValue().isEmpty()) {
         local5_1_m943f99ef7ad14ace += 46 + this.getPreviousY() - 135;
         arg0_m943f99ef7ad14ace.drawString(this.font, PREVIOUS_OUTPUT_LABEL, this.width / 2 - 150 + 1, local5_1_m943f99ef7ad14ace + 4, 10526880);
         this.previousEdit.render(arg0_m943f99ef7ad14ace, arg1_m943f99ef7ad14ace, arg2_m943f99ef7ad14ace, arg3_m943f99ef7ad14ace);
      }

      this.commandSuggestions.render(arg0_m943f99ef7ad14ace, arg1_m943f99ef7ad14ace, arg2_m943f99ef7ad14ace);
   }

   private void onEdited(String arg0_mc360b4c4668339f2) {
      this.commandSuggestions.updateCommandInfo();
   }

   protected void updatePreviousOutput(boolean arg0_m1cae5f15deb3e478) {
      this.previousEdit.setValue(arg0_m1cae5f15deb3e478 ? this.getCommandBlock().getLastOutput().getString() : "-");
   }

   @Override
   protected Component getUsageNarration() {
      return this.commandSuggestions.isVisible() ? this.commandSuggestions.getUsageNarration() : super.getUsageNarration();
   }
}
