package net.minecraft.client.gui.screens.reporting;

import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.Optionull;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.layouts.SpacerElement;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.chat.report.ReportReason;
import net.minecraft.client.multiplayer.chat.report.ReportType;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonLinks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ReportReasonSelectionScreen extends Screen {
   private static final Component REASON_TITLE = Component.translatable("gui.abuseReport.reason.title");
   private static final Component REASON_DESCRIPTION = Component.translatable("gui.abuseReport.reason.description");
   private static final Component READ_INFO_LABEL = Component.translatable("gui.abuseReport.read_info");
   private static final int DESCRIPTION_BOX_WIDTH = 320;
   private static final int DESCRIPTION_BOX_HEIGHT = 62;
   private static final int PADDING = 4;
   @Nullable
   private final Screen lastScreen;
   @Nullable
   private ReportReasonSelectionScreen.ReasonSelectionList reasonSelectionList;
   @Nullable
   ReportReason currentlySelectedReason;
   private final Consumer<ReportReason> onSelectedReason;
   final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
   final ReportType reportType;

   private int descriptionHeight() {
      return 62;
   }

   int listHeight() {
      return this.layout.getContentHeight() - this.descriptionHeight() - 8;
   }

   public ReportReasonSelectionScreen(
      @Nullable Screen arg0_m40d8928100539317,
      @Nullable ReportReason arg1_m40d8928100539317,
      ReportType arg2_m40d8928100539317,
      Consumer<ReportReason> arg3_m40d8928100539317
   ) {
      super(REASON_TITLE);
      this.lastScreen = arg0_m40d8928100539317;
      this.currentlySelectedReason = arg1_m40d8928100539317;
      this.onSelectedReason = arg3_m40d8928100539317;
      this.reportType = arg2_m40d8928100539317;
   }

   @Override
   protected void repositionElements() {
      this.layout.arrangeElements();
      if (this.reasonSelectionList != null) {
         this.reasonSelectionList.updateSizeAndPosition(this.width, this.listHeight(), this.layout.getHeaderHeight());
      }
   }

   @Override
   protected void init() {
      this.layout.addTitleHeader(REASON_TITLE, this.font);
      LinearLayout local1_1_m30f663349a025da5 = this.layout.addToContents(LinearLayout.vertical().spacing(4));
      this.reasonSelectionList = local1_1_m30f663349a025da5.addChild(new ReportReasonSelectionScreen.ReasonSelectionList(this.minecraft));
      ReportReasonSelectionScreen.ReasonSelectionList.Entry local2_2_m30f663349a025da5 = Optionull.map(
         this.currentlySelectedReason, this.reasonSelectionList::findEntry
      );
      this.reasonSelectionList.setSelected(local2_2_m30f663349a025da5);
      local1_1_m30f663349a025da5.addChild(SpacerElement.height(this.descriptionHeight()));
      LinearLayout local3_3_m30f663349a025da5 = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
      local3_3_m30f663349a025da5.addChild(Button.builder(READ_INFO_LABEL, ConfirmLinkScreen.confirmLink(this, CommonLinks.REPORTING_HELP)).build());
      local3_3_m30f663349a025da5.addChild(Button.builder(CommonComponents.GUI_DONE, arg0_m94d1640ac5c5b37f -> {
         ReportReasonSelectionScreen.ReasonSelectionList.Entry local2_1_m94d1640ac5c5b37f = this.reasonSelectionList.getSelected();
         if (local2_1_m94d1640ac5c5b37f != null) {
            this.onSelectedReason.accept(local2_1_m94d1640ac5c5b37f.getReason());
         }

         this.minecraft.setScreen(this.lastScreen);
      }).build());
      this.layout.visitWidgets(arg0_mefac2994b19d3565 -> {
         AbstractWidget local2_1_mefac2994b19d3565 = this.addRenderableWidget(arg0_mefac2994b19d3565);
      });
      this.repositionElements();
   }

   private int descriptionBottom() {
      return this.height - this.layout.getFooterHeight() - 4;
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.lastScreen);
   }

   private int descriptionTop() {
      return this.descriptionBottom() - this.descriptionHeight();
   }

   private int descriptionLeft() {
      return (this.width - 320) / 2;
   }

   private int descriptionWidth() {
      return 320;
   }

   @Override
   public void render(GuiGraphics arg0_m966caacc3d110f16, int arg1_m966caacc3d110f16, int arg2_m966caacc3d110f16, float arg3_m966caacc3d110f16) {
      super.render(arg0_m966caacc3d110f16, arg1_m966caacc3d110f16, arg2_m966caacc3d110f16, arg3_m966caacc3d110f16);
      arg0_m966caacc3d110f16.fill(this.descriptionLeft(), this.descriptionTop(), this.descriptionRight(), this.descriptionBottom(), -16777216);
      arg0_m966caacc3d110f16.renderOutline(this.descriptionLeft(), this.descriptionTop(), this.descriptionWidth(), this.descriptionHeight(), -1);
      arg0_m966caacc3d110f16.drawString(this.font, REASON_DESCRIPTION, this.descriptionLeft() + 4, this.descriptionTop() + 4, -1);
      ReportReasonSelectionScreen.ReasonSelectionList.Entry local5_1_m966caacc3d110f16 = this.reasonSelectionList.getSelected();
      if (local5_1_m966caacc3d110f16 != null) {
         int local6_2_m966caacc3d110f16 = this.descriptionLeft() + 4 + 16;
         int local7_3_m966caacc3d110f16 = this.descriptionRight() - 4;
         int local8_4_m966caacc3d110f16 = this.descriptionTop() + 4 + 9 + 2;
         int local9_5_m966caacc3d110f16 = this.descriptionBottom() - 4;
         int local10_6_m966caacc3d110f16 = local7_3_m966caacc3d110f16 - local6_2_m966caacc3d110f16;
         int local11_7_m966caacc3d110f16 = local9_5_m966caacc3d110f16 - local8_4_m966caacc3d110f16;
         int local12_8_m966caacc3d110f16 = this.font.wordWrapHeight(local5_1_m966caacc3d110f16.reason.description(), local10_6_m966caacc3d110f16);
         arg0_m966caacc3d110f16.drawWordWrap(
            this.font,
            local5_1_m966caacc3d110f16.reason.description(),
            local6_2_m966caacc3d110f16,
            local8_4_m966caacc3d110f16 + (local11_7_m966caacc3d110f16 - local12_8_m966caacc3d110f16) / 2,
            local10_6_m966caacc3d110f16,
            -1
         );
      }
   }

   private int descriptionRight() {
      return (this.width + 320) / 2;
   }

   @OnlyIn(Dist.CLIENT)
   public class ReasonSelectionList extends ObjectSelectionList<ReportReasonSelectionScreen.ReasonSelectionList.Entry> {
      @Override
      public int getRowWidth() {
         return 320;
      }

      public ReasonSelectionList(Minecraft var2) {
         super(
            var2,
            ReportReasonSelectionScreen.this.width,
            ReportReasonSelectionScreen.this.listHeight(),
            ReportReasonSelectionScreen.this.layout.getHeaderHeight(),
            18
         );

         for (ReportReason var6 : ReportReason.values()) {
            if (!ReportReason.getIncompatibleCategories(ReportReasonSelectionScreen.this.reportType).contains(var6)) {
               this.addEntry(new ReportReasonSelectionScreen.ReasonSelectionList.Entry(var6));
            }
         }
      }

      @Nullable
      public ReportReasonSelectionScreen.ReasonSelectionList.Entry findEntry(ReportReason var1) {
         return this.children().stream().filter(var1x -> var1x.reason == var1).findFirst().orElse(null);
      }

      public void setSelected(@Nullable ReportReasonSelectionScreen.ReasonSelectionList.Entry var1) {
         super.setSelected(var1);
         ReportReasonSelectionScreen.this.currentlySelectedReason = var1 != null ? var1.getReason() : null;
      }

      @OnlyIn(Dist.CLIENT)
      public class Entry extends ObjectSelectionList.Entry<ReportReasonSelectionScreen.ReasonSelectionList.Entry> {
         final ReportReason reason;

         @Override
         public void render(
            GuiGraphics arg0_m65cbfb07a595008c,
            int arg1_m65cbfb07a595008c,
            int arg2_m65cbfb07a595008c,
            int arg3_m65cbfb07a595008c,
            int arg4_m65cbfb07a595008c,
            int arg5_m65cbfb07a595008c,
            int arg6_m65cbfb07a595008c,
            int arg7_m65cbfb07a595008c,
            boolean arg8_m65cbfb07a595008c,
            float arg9_m65cbfb07a595008c
         ) {
            int local11_1_m65cbfb07a595008c = arg3_m65cbfb07a595008c + 1;
            int local12_2_m65cbfb07a595008c = arg2_m65cbfb07a595008c + (arg5_m65cbfb07a595008c - 9) / 2 + 1;
            arg0_m65cbfb07a595008c.drawString(
               ReportReasonSelectionScreen.this.font, this.reason.title(), local11_1_m65cbfb07a595008c, local12_2_m65cbfb07a595008c, -1
            );
         }

         public ReportReason getReason() {
            return this.reason;
         }

         public Entry(ReportReason arg1_m4782bb843148187b) {
            this.reason = arg1_m4782bb843148187b;
         }

         @Override
         public Component getNarration() {
            return Component.translatable("gui.abuseReport.reason.narration", this.reason.title(), this.reason.description());
         }

         @Override
         public boolean mouseClicked(double arg0_mffc4daf2ae1423b6, double arg1_mffc4daf2ae1423b6, int arg2_mffc4daf2ae1423b6) {
            ReasonSelectionList.this.setSelected(this);
            return super.mouseClicked(arg0_mffc4daf2ae1423b6, arg1_mffc4daf2ae1423b6, arg2_mffc4daf2ae1423b6);
         }
      }
   }
}
