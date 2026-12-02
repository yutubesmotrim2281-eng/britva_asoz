package net.minecraft.client.gui.screens.reporting;

import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.CommonLayouts;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.chat.report.NameReport;
import net.minecraft.client.multiplayer.chat.report.ReportingContext;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class NameReportScreen extends AbstractReportScreen<NameReport.Builder> {
   private static final Component TITLE = Component.translatable("gui.abuseReport.name.title");
   private static final Component COMMENT_BOX_LABEL = Component.translatable("gui.abuseReport.name.comment_box_label");
   @Nullable
   private MultiLineEditBox commentBox;

   private NameReportScreen(Screen arg0_me8e63c878d122efa, ReportingContext arg1_me8e63c878d122efa, NameReport.Builder arg2_me8e63c878d122efa) {
      super(TITLE, arg0_me8e63c878d122efa, arg1_me8e63c878d122efa, arg2_me8e63c878d122efa);
   }

   public NameReportScreen(Screen arg0_mc0c188350764e5b8, ReportingContext arg1_mc0c188350764e5b8, UUID arg2_mc0c188350764e5b8, String arg3_mc0c188350764e5b8) {
      this(
         arg0_mc0c188350764e5b8,
         arg1_mc0c188350764e5b8,
         new NameReport.Builder(arg2_mc0c188350764e5b8, arg3_mc0c188350764e5b8, arg1_mc0c188350764e5b8.sender().reportLimits())
      );
   }

   @Override
   public boolean mouseReleased(double arg0_m386f3e06cf11f7ea, double arg1_m386f3e06cf11f7ea, int arg2_m386f3e06cf11f7ea) {
      if (super.mouseReleased(arg0_m386f3e06cf11f7ea, arg1_m386f3e06cf11f7ea, arg2_m386f3e06cf11f7ea)) {
         return true;
      } else {
         return this.commentBox != null ? this.commentBox.mouseReleased(arg0_m386f3e06cf11f7ea, arg1_m386f3e06cf11f7ea, arg2_m386f3e06cf11f7ea) : false;
      }
   }

   public NameReportScreen(Screen arg0_me2200ee5ca377a80, ReportingContext arg1_me2200ee5ca377a80, NameReport arg2_me2200ee5ca377a80) {
      this(arg0_me2200ee5ca377a80, arg1_me2200ee5ca377a80, new NameReport.Builder(arg2_me2200ee5ca377a80, arg1_me2200ee5ca377a80.sender().reportLimits()));
   }

   @Override
   protected void addContent() {
      Component local1_1_mf3690bbd9f994661 = Component.literal(this.reportBuilder.report().getReportedName()).withStyle(ChatFormatting.YELLOW);
      this.layout
         .addChild(
            new StringWidget(Component.translatable("gui.abuseReport.name.reporting", local1_1_mf3690bbd9f994661), this.font),
            arg0_m568d1f0e48fdaa64 -> arg0_m568d1f0e48fdaa64.alignHorizontallyCenter().padding(0, 8)
         );
      this.commentBox = this.createCommentBox(280, 72, arg0_mf934c232afb381f3 -> {
         this.reportBuilder.setComments(arg0_mf934c232afb381f3);
         this.onReportChanged();
      });
      this.layout
         .addChild(
            CommonLayouts.labeledElement(this.font, this.commentBox, COMMENT_BOX_LABEL, arg0_m2d38d3202b2c5e64 -> arg0_m2d38d3202b2c5e64.paddingBottom(12))
         );
   }
}
