package net.minecraft.client.gui.screens.worldselection;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.Layout;
import net.minecraft.client.gui.layouts.SpacerElement;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
class SwitchGrid {
   private static final int DEFAULT_SWITCH_BUTTON_WIDTH = 44;
   private final List<SwitchGrid.LabeledSwitch> switches;
   private final Layout layout;

   public static SwitchGrid.Builder builder(int arg0_m74967a844bd7eaec) {
      return new SwitchGrid.Builder(arg0_m74967a844bd7eaec);
   }

   public Layout layout() {
      return this.layout;
   }

   public void refreshStates() {
      this.switches.forEach(SwitchGrid.LabeledSwitch::refreshState);
   }

   SwitchGrid(List<SwitchGrid.LabeledSwitch> arg0_m5479f36cfeef2ca5, Layout arg1_m5479f36cfeef2ca5) {
      this.switches = arg0_m5479f36cfeef2ca5;
      this.layout = arg1_m5479f36cfeef2ca5;
   }

   @OnlyIn(Dist.CLIENT)
   public static class Builder {
      final int width;
      private final List<SwitchGrid.SwitchBuilder> switchBuilders = new ArrayList<>();
      int paddingLeft;
      int rowSpacing = 4;
      int rowCount;
      Optional<SwitchGrid.InfoUnderneathSettings> infoUnderneath = Optional.empty();

      public SwitchGrid.SwitchBuilder addSwitch(
         Component arg0_m04b1d84837766789, BooleanSupplier arg1_m04b1d84837766789, Consumer<Boolean> arg2_m04b1d84837766789
      ) {
         SwitchGrid.SwitchBuilder local4_1_m04b1d84837766789 = new SwitchGrid.SwitchBuilder(
            arg0_m04b1d84837766789, arg1_m04b1d84837766789, arg2_m04b1d84837766789, 44
         );
         this.switchBuilders.add(local4_1_m04b1d84837766789);
         return local4_1_m04b1d84837766789;
      }

      void increaseRow() {
         this.rowCount++;
      }

      public Builder(int arg0_m581512792d0a008e) {
         this.width = arg0_m581512792d0a008e;
      }

      public SwitchGrid.Builder withInfoUnderneath(int arg0_mf86bd1a305c1783b, boolean arg1_mf86bd1a305c1783b) {
         this.infoUnderneath = Optional.of(new SwitchGrid.InfoUnderneathSettings(arg0_mf86bd1a305c1783b, arg1_mf86bd1a305c1783b));
         return this;
      }

      public SwitchGrid build() {
         GridLayout local1_1_m3643f9e6c7fe7b6c = new GridLayout().rowSpacing(this.rowSpacing);
         local1_1_m3643f9e6c7fe7b6c.addChild(SpacerElement.width(this.width - 44), 0, 0);
         local1_1_m3643f9e6c7fe7b6c.addChild(SpacerElement.width(44), 0, 1);
         List<SwitchGrid.LabeledSwitch> local2_2_m3643f9e6c7fe7b6c = new ArrayList<>();
         this.rowCount = 0;

         for (SwitchGrid.SwitchBuilder local4_4_m3643f9e6c7fe7b6c : this.switchBuilders) {
            local2_2_m3643f9e6c7fe7b6c.add(local4_4_m3643f9e6c7fe7b6c.build(this, local1_1_m3643f9e6c7fe7b6c, 0));
         }

         local1_1_m3643f9e6c7fe7b6c.arrangeElements();
         SwitchGrid local3_7_m3643f9e6c7fe7b6c = new SwitchGrid(local2_2_m3643f9e6c7fe7b6c, local1_1_m3643f9e6c7fe7b6c);
         local3_7_m3643f9e6c7fe7b6c.refreshStates();
         return local3_7_m3643f9e6c7fe7b6c;
      }

      public SwitchGrid.Builder withRowSpacing(int arg0_m4093f70a8e92e0bf) {
         this.rowSpacing = arg0_m4093f70a8e92e0bf;
         return this;
      }

      public SwitchGrid.Builder withPaddingLeft(int arg0_m34411ad37a94fea3) {
         this.paddingLeft = arg0_m34411ad37a94fea3;
         return this;
      }
   }

   @OnlyIn(Dist.CLIENT)
   record InfoUnderneathSettings(int maxInfoRows, boolean alwaysMaxHeight) {
   }

   @OnlyIn(Dist.CLIENT)
   record LabeledSwitch(CycleButton<Boolean> button, BooleanSupplier stateSupplier, @Nullable BooleanSupplier isActiveCondition) {
      public void refreshState() {
         this.button.setValue(this.stateSupplier.getAsBoolean());
         if (this.isActiveCondition != null) {
            this.button.active = this.isActiveCondition.getAsBoolean();
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class SwitchBuilder {
      private final Component label;
      private final BooleanSupplier stateSupplier;
      private final Consumer<Boolean> onClicked;
      @Nullable
      private Component info;
      @Nullable
      private BooleanSupplier isActiveCondition;
      private final int buttonWidth;

      SwitchGrid.LabeledSwitch build(SwitchGrid.Builder arg0_m03df7bab92d25de9, GridLayout arg1_m03df7bab92d25de9, int arg2_m03df7bab92d25de9) {
         arg0_m03df7bab92d25de9.increaseRow();
         StringWidget local4_1_m03df7bab92d25de9 = new StringWidget(this.label, Minecraft.getInstance().font).alignLeft();
         arg1_m03df7bab92d25de9.addChild(
            local4_1_m03df7bab92d25de9,
            arg0_m03df7bab92d25de9.rowCount,
            arg2_m03df7bab92d25de9,
            arg1_m03df7bab92d25de9.newCellSettings().align(0.0F, 0.5F).paddingLeft(arg0_m03df7bab92d25de9.paddingLeft)
         );
         Optional<SwitchGrid.InfoUnderneathSettings> local5_2_m03df7bab92d25de9 = arg0_m03df7bab92d25de9.infoUnderneath;
         CycleButton.Builder<Boolean> local6_3_m03df7bab92d25de9 = CycleButton.onOffBuilder(this.stateSupplier.getAsBoolean());
         local6_3_m03df7bab92d25de9.displayOnlyValue();
         boolean local7_6_m03df7bab92d25de9 = this.info != null && local5_2_m03df7bab92d25de9.isEmpty();
         if (local7_6_m03df7bab92d25de9) {
            Tooltip local8_7_m03df7bab92d25de9 = Tooltip.create(this.info);
            local6_3_m03df7bab92d25de9.withTooltip(arg1_mf6a6cf940f7f6f8d -> local8_7_m03df7bab92d25de9);
         }

         if (this.info != null && !local7_6_m03df7bab92d25de9) {
            local6_3_m03df7bab92d25de9.withCustomNarration(
               arg0_mfb01c9571f6a306b -> CommonComponents.joinForNarration(this.label, arg0_mfb01c9571f6a306b.createDefaultNarrationMessage(), this.info)
            );
         } else {
            local6_3_m03df7bab92d25de9.withCustomNarration(
               arg0_m54de8559c738f249 -> CommonComponents.joinForNarration(this.label, arg0_m54de8559c738f249.createDefaultNarrationMessage())
            );
         }

         CycleButton<Boolean> local8_11_m03df7bab92d25de9 = local6_3_m03df7bab92d25de9.create(
            0, 0, this.buttonWidth, 20, Component.empty(), (arg0_m836bf5d158104beb, arg1_m836bf5d158104beb) -> this.onClicked.accept(arg1_m836bf5d158104beb)
         );
         if (this.isActiveCondition != null) {
            local8_11_m03df7bab92d25de9.active = this.isActiveCondition.getAsBoolean();
         }

         arg1_m03df7bab92d25de9.addChild(
            local8_11_m03df7bab92d25de9,
            arg0_m03df7bab92d25de9.rowCount,
            arg2_m03df7bab92d25de9 + 1,
            arg1_m03df7bab92d25de9.newCellSettings().alignHorizontallyRight()
         );
         if (this.info != null) {
            local5_2_m03df7bab92d25de9.ifPresent(
               arg3_m4c1c278d69267359 -> {
                  Component local5_1_m4c1c278d69267359 = this.info.copy().withStyle(ChatFormatting.GRAY);
                  Font local6_2_m4c1c278d69267359 = Minecraft.getInstance().font;
                  MultiLineTextWidget local7_3_m4c1c278d69267359 = new MultiLineTextWidget(local5_1_m4c1c278d69267359, local6_2_m4c1c278d69267359);
                  local7_3_m4c1c278d69267359.setMaxWidth(arg0_m03df7bab92d25de9.width - arg0_m03df7bab92d25de9.paddingLeft - this.buttonWidth);
                  local7_3_m4c1c278d69267359.setMaxRows(arg3_m4c1c278d69267359.maxInfoRows());
                  arg0_m03df7bab92d25de9.increaseRow();
                  int local8_6_m4c1c278d69267359 = arg3_m4c1c278d69267359.alwaysMaxHeight
                     ? 9 * arg3_m4c1c278d69267359.maxInfoRows - local7_3_m4c1c278d69267359.getHeight()
                     : 0;
                  arg1_m03df7bab92d25de9.addChild(
                     local7_3_m4c1c278d69267359,
                     arg0_m03df7bab92d25de9.rowCount,
                     arg2_m03df7bab92d25de9,
                     arg1_m03df7bab92d25de9.newCellSettings().paddingTop(-arg0_m03df7bab92d25de9.rowSpacing).paddingBottom(local8_6_m4c1c278d69267359)
                  );
               }
            );
         }

         return new SwitchGrid.LabeledSwitch(local8_11_m03df7bab92d25de9, this.stateSupplier, this.isActiveCondition);
      }

      SwitchBuilder(
         Component arg0_mf48e81b34f059e8e, BooleanSupplier arg1_mf48e81b34f059e8e, Consumer<Boolean> arg2_mf48e81b34f059e8e, int arg3_mf48e81b34f059e8e
      ) {
         this.label = arg0_mf48e81b34f059e8e;
         this.stateSupplier = arg1_mf48e81b34f059e8e;
         this.onClicked = arg2_mf48e81b34f059e8e;
         this.buttonWidth = arg3_mf48e81b34f059e8e;
      }

      public SwitchGrid.SwitchBuilder withInfo(Component arg0_md64a6cd293ead6f5) {
         this.info = arg0_md64a6cd293ead6f5;
         return this;
      }

      public SwitchGrid.SwitchBuilder withIsActiveCondition(BooleanSupplier arg0_m1ebedc8a4880d127) {
         this.isActiveCondition = arg0_m1ebedc8a4880d127;
         return this;
      }
   }
}
