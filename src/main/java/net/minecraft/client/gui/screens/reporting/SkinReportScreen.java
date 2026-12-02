package net.minecraft.client.gui.screens.reporting;

import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.PlayerSkinWidget;
import net.minecraft.client.gui.layouts.CommonLayouts;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.chat.report.ReportReason;
import net.minecraft.client.multiplayer.chat.report.ReportType;
import net.minecraft.client.multiplayer.chat.report.ReportingContext;
import net.minecraft.client.multiplayer.chat.report.SkinReport;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SkinReportScreen extends AbstractReportScreen<SkinReport.Builder> {
   private static final int SKIN_WIDTH = 85;
   private static final int FORM_WIDTH = 178;
   private static final Component TITLE = Component.translatable("gui.abuseReport.skin.title");
   private MultiLineEditBox commentBox;
   private Button selectReasonButton;

   private SkinReportScreen(Screen arg0_mb0bfec54b47b99ff, ReportingContext arg1_mb0bfec54b47b99ff, SkinReport.Builder arg2_mb0bfec54b47b99ff) {
      super(TITLE, arg0_mb0bfec54b47b99ff, arg1_mb0bfec54b47b99ff, arg2_mb0bfec54b47b99ff);
   }

   public SkinReportScreen(Screen arg0_md9ce923a497c0222, ReportingContext arg1_md9ce923a497c0222, SkinReport arg2_md9ce923a497c0222) {
      this(arg0_md9ce923a497c0222, arg1_md9ce923a497c0222, new SkinReport.Builder(arg2_md9ce923a497c0222, arg1_md9ce923a497c0222.sender().reportLimits()));
   }

   @Override
   protected void addContent() {
      LinearLayout local1_1_m4d6361403a05ebd2 = this.layout.addChild(LinearLayout.horizontal().spacing(8));
      local1_1_m4d6361403a05ebd2.defaultCellSetting().alignVerticallyMiddle();
      local1_1_m4d6361403a05ebd2.addChild(new PlayerSkinWidget(85, 120, this.minecraft.getEntityModels(), this.reportBuilder.report().getSkinGetter()));
      LinearLayout local2_2_m4d6361403a05ebd2 = local1_1_m4d6361403a05ebd2.addChild(LinearLayout.vertical().spacing(8));
      this.selectReasonButton = Button.builder(
            SELECT_REASON,
            arg0_mb70bf229064bd816 -> this.minecraft
               .setScreen(new ReportReasonSelectionScreen(this, this.reportBuilder.reason(), ReportType.SKIN, arg0_m964f620c301aecec -> {
                  this.reportBuilder.setReason(arg0_m964f620c301aecec);
                  this.onReportChanged();
               }))
         )
         .width(178)
         .build();
      local2_2_m4d6361403a05ebd2.addChild(CommonLayouts.labeledElement(this.font, this.selectReasonButton, OBSERVED_WHAT_LABEL));
      this.commentBox = this.createCommentBox(178, 72, arg0_mda7fb0964a85be6d -> {
         this.reportBuilder.setComments(arg0_mda7fb0964a85be6d);
         this.onReportChanged();
      });
      local2_2_m4d6361403a05ebd2.addChild(
         CommonLayouts.labeledElement(this.font, this.commentBox, MORE_COMMENTS_LABEL, arg0_m5d6f9b6e2201c8f5 -> arg0_m5d6f9b6e2201c8f5.paddingBottom(12))
      );
   }

   @Override
   protected void onReportChanged() {
      ReportReason local1_1_m3e39ce52b085f2bb = this.reportBuilder.reason();
      if (local1_1_m3e39ce52b085f2bb != null) {
         this.selectReasonButton.setMessage(local1_1_m3e39ce52b085f2bb.title());
      } else {
         this.selectReasonButton.setMessage(SELECT_REASON);
      }

      super.onReportChanged();
   }

   @Override
   public boolean mouseReleased(double arg0_mfc81a61ffb34d3a2, double arg1_mfc81a61ffb34d3a2, int arg2_mfc81a61ffb34d3a2) {
      return super.mouseReleased(arg0_mfc81a61ffb34d3a2, arg1_mfc81a61ffb34d3a2, arg2_mfc81a61ffb34d3a2)
         ? true
         : this.commentBox.mouseReleased(arg0_mfc81a61ffb34d3a2, arg1_mfc81a61ffb34d3a2, arg2_mfc81a61ffb34d3a2);
   }

   public SkinReportScreen(
      Screen arg0_m5491ab95db21160e, ReportingContext arg1_m5491ab95db21160e, UUID arg2_m5491ab95db21160e, Supplier<PlayerSkin> arg3_m5491ab95db21160e
   ) {
      this(
         arg0_m5491ab95db21160e,
         arg1_m5491ab95db21160e,
         new SkinReport.Builder(arg2_m5491ab95db21160e, arg3_m5491ab95db21160e, arg1_m5491ab95db21160e.sender().reportLimits())
      );
   }
}
