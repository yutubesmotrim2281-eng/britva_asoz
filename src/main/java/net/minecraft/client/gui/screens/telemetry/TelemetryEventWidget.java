package net.minecraft.client.gui.screens.telemetry;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.DoubleConsumer;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractTextAreaWidget;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.layouts.Layout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.layouts.SpacerElement;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.telemetry.TelemetryEventType;
import net.minecraft.client.telemetry.TelemetryProperty;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TelemetryEventWidget extends AbstractTextAreaWidget {
   private static final int HEADER_HORIZONTAL_PADDING = 32;
   private static final String TELEMETRY_REQUIRED_TRANSLATION_KEY = "telemetry.event.required";
   private static final String TELEMETRY_OPTIONAL_TRANSLATION_KEY = "telemetry.event.optional";
   private static final String TELEMETRY_OPTIONAL_DISABLED_TRANSLATION_KEY = "telemetry.event.optional.disabled";
   private static final Component PROPERTY_TITLE = Component.translatable("telemetry_info.property_title").withStyle(ChatFormatting.UNDERLINE);
   private final Font font;
   private TelemetryEventWidget.Content content;
   @Nullable
   private DoubleConsumer onScrolledListener;

   private int containerWidth() {
      return this.width - this.totalInnerPadding();
   }

   private void addEventTypeProperties(
      TelemetryEventType arg0_mf4f261ffcd8a3087, TelemetryEventWidget.ContentBuilder arg1_mf4f261ffcd8a3087, boolean arg2_mf4f261ffcd8a3087
   ) {
      for (TelemetryProperty<?> local5_2_mf4f261ffcd8a3087 : arg0_mf4f261ffcd8a3087.properties()) {
         arg1_mf4f261ffcd8a3087.addLine(this.font, this.grayOutIfDisabled(local5_2_mf4f261ffcd8a3087.title(), arg2_mf4f261ffcd8a3087));
      }
   }

   public void setOnScrolledListener(@Nullable DoubleConsumer arg0_meff30d976cf130b6) {
      this.onScrolledListener = arg0_meff30d976cf130b6;
   }

   private TelemetryEventWidget.Content buildContent(boolean arg0_m60bf3609014a77e9) {
      TelemetryEventWidget.ContentBuilder local2_1_m60bf3609014a77e9 = new TelemetryEventWidget.ContentBuilder(this.containerWidth());
      List<TelemetryEventType> local3_2_m60bf3609014a77e9 = new ArrayList<>(TelemetryEventType.values());
      local3_2_m60bf3609014a77e9.sort(Comparator.comparing(TelemetryEventType::isOptIn));

      for (int local4_3_m60bf3609014a77e9 = 0; local4_3_m60bf3609014a77e9 < local3_2_m60bf3609014a77e9.size(); local4_3_m60bf3609014a77e9++) {
         TelemetryEventType local5_4_m60bf3609014a77e9 = local3_2_m60bf3609014a77e9.get(local4_3_m60bf3609014a77e9);
         boolean local6_7_m60bf3609014a77e9 = local5_4_m60bf3609014a77e9.isOptIn() && !arg0_m60bf3609014a77e9;
         this.addEventType(local2_1_m60bf3609014a77e9, local5_4_m60bf3609014a77e9, local6_7_m60bf3609014a77e9);
         if (local4_3_m60bf3609014a77e9 < local3_2_m60bf3609014a77e9.size() - 1) {
            local2_1_m60bf3609014a77e9.addSpacer(9);
         }
      }

      return local2_1_m60bf3609014a77e9.build();
   }

   private void addEventType(
      TelemetryEventWidget.ContentBuilder arg0_maa8d3a193afb63c3, TelemetryEventType arg1_maa8d3a193afb63c3, boolean arg2_maa8d3a193afb63c3
   ) {
      String local4_4_maa8d3a193afb63c3 = arg1_maa8d3a193afb63c3.isOptIn()
         ? (arg2_maa8d3a193afb63c3 ? "telemetry.event.optional.disabled" : "telemetry.event.optional")
         : "telemetry.event.required";
      arg0_maa8d3a193afb63c3.addHeader(
         this.font, this.grayOutIfDisabled(Component.translatable(local4_4_maa8d3a193afb63c3, arg1_maa8d3a193afb63c3.title()), arg2_maa8d3a193afb63c3)
      );
      arg0_maa8d3a193afb63c3.addHeader(this.font, arg1_maa8d3a193afb63c3.description().withStyle(ChatFormatting.GRAY));
      arg0_maa8d3a193afb63c3.addSpacer(4);
      arg0_maa8d3a193afb63c3.addLine(this.font, this.grayOutIfDisabled(PROPERTY_TITLE, arg2_maa8d3a193afb63c3), 2);
      this.addEventTypeProperties(arg1_maa8d3a193afb63c3, arg0_maa8d3a193afb63c3, arg2_maa8d3a193afb63c3);
   }

   public TelemetryEventWidget(
      int arg0_m7db68591edc9116c, int arg1_m7db68591edc9116c, int arg2_m7db68591edc9116c, int arg3_m7db68591edc9116c, Font arg4_m7db68591edc9116c
   ) {
      super(arg0_m7db68591edc9116c, arg1_m7db68591edc9116c, arg2_m7db68591edc9116c, arg3_m7db68591edc9116c, Component.empty());
      this.font = arg4_m7db68591edc9116c;
      this.content = this.buildContent(Minecraft.getInstance().telemetryOptInExtra());
   }

   @Override
   protected void renderContents(GuiGraphics arg0_m655087e8816bba8b, int arg1_m655087e8816bba8b, int arg2_m655087e8816bba8b, float arg3_m655087e8816bba8b) {
      int local5_1_m655087e8816bba8b = this.getInnerTop();
      int local6_2_m655087e8816bba8b = this.getInnerLeft();
      arg0_m655087e8816bba8b.pose().pushPose();
      arg0_m655087e8816bba8b.pose().translate(local6_2_m655087e8816bba8b, local5_1_m655087e8816bba8b, 0.0);
      this.content
         .container()
         .visitWidgets(
            arg4_m37cee92364b426b1 -> arg4_m37cee92364b426b1.render(
               arg0_m655087e8816bba8b, arg1_m655087e8816bba8b, arg2_m655087e8816bba8b, arg3_m655087e8816bba8b
            )
         );
      arg0_m655087e8816bba8b.pose().popPose();
   }

   @Override
   public void setScrollAmount(double arg0_mbbdcfced9aa24145) {
      super.setScrollAmount(arg0_mbbdcfced9aa24145);
      if (this.onScrolledListener != null) {
         this.onScrolledListener.accept(this.scrollAmount());
      }
   }

   private Component grayOutIfDisabled(Component arg0_mcf14cc118ebd4d46, boolean arg1_mcf14cc118ebd4d46) {
      return arg1_mcf14cc118ebd4d46 ? arg0_mcf14cc118ebd4d46.copy().withStyle(ChatFormatting.GRAY) : arg0_mcf14cc118ebd4d46;
   }

   @Override
   protected int getInnerHeight() {
      return this.content.container().getHeight();
   }

   @Override
   protected void updateWidgetNarration(NarrationElementOutput arg0_mb847a75b69c87790) {
      arg0_mb847a75b69c87790.add(NarratedElementType.TITLE, this.content.narration());
   }

   public void onOptInChanged(boolean arg0_m50b9d7437e1b21de) {
      this.content = this.buildContent(arg0_m50b9d7437e1b21de);
      this.refreshScrollAmount();
   }

   @Override
   protected double scrollRate() {
      return 9.0;
   }

   public void updateLayout() {
      this.content = this.buildContent(Minecraft.getInstance().telemetryOptInExtra());
      this.refreshScrollAmount();
   }

   @OnlyIn(Dist.CLIENT)
   record Content(Layout container, Component narration) {
   }

   @OnlyIn(Dist.CLIENT)
   static class ContentBuilder {
      private final int width;
      private final LinearLayout layout;
      private final MutableComponent narration = Component.empty();

      public void addSpacer(int arg0_m3da05198780b8272) {
         this.layout.addChild(SpacerElement.height(arg0_m3da05198780b8272));
      }

      public void addLine(Font arg0_m0e089f33cc023176, Component arg1_m0e089f33cc023176) {
         this.addLine(arg0_m0e089f33cc023176, arg1_m0e089f33cc023176, 0);
      }

      public TelemetryEventWidget.Content build() {
         this.layout.arrangeElements();
         return new TelemetryEventWidget.Content(this.layout, this.narration);
      }

      public ContentBuilder(int arg0_m6db06fb6edbcf629) {
         this.width = arg0_m6db06fb6edbcf629;
         this.layout = LinearLayout.vertical();
         this.layout.defaultCellSetting().alignHorizontallyLeft();
         this.layout.addChild(SpacerElement.width(arg0_m6db06fb6edbcf629));
      }

      public void addLine(Font arg0_m563115a35bcf4d63, Component arg1_m563115a35bcf4d63, int arg2_m563115a35bcf4d63) {
         this.layout
            .addChild(
               new MultiLineTextWidget(arg1_m563115a35bcf4d63, arg0_m563115a35bcf4d63).setMaxWidth(this.width),
               arg1_m8db763c15b602a22 -> arg1_m8db763c15b602a22.paddingBottom(arg2_m563115a35bcf4d63)
            );
         this.narration.append(arg1_m563115a35bcf4d63).append("\n");
      }

      public void addHeader(Font arg0_m28b05e2774ba9395, Component arg1_m28b05e2774ba9395) {
         this.layout
            .addChild(
               new MultiLineTextWidget(arg1_m28b05e2774ba9395, arg0_m28b05e2774ba9395).setMaxWidth(this.width - 64).setCentered(true),
               arg0_m8b8f6263e29b999f -> arg0_m8b8f6263e29b999f.alignHorizontallyCenter().paddingHorizontal(32)
            );
         this.narration.append(arg1_m28b05e2774ba9395).append("\n");
      }
   }
}
