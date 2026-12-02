package net.minecraft.client.multiplayer.chat.report;

import com.mojang.authlib.minecraft.UserApiService;
import java.util.Objects;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.chat.ChatLog;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class ReportingContext {
   private static final int LOG_CAPACITY = 1024;
   private final AbuseReportSender sender;
   private final ReportEnvironment environment;
   private final ChatLog chatLog;
   @Nullable
   private Report draftReport;

   public static ReportingContext create(ReportEnvironment arg0_ma62c1acf90af2020, UserApiService arg1_ma62c1acf90af2020) {
      ChatLog local2_1_ma62c1acf90af2020 = new ChatLog(1024);
      AbuseReportSender local3_2_ma62c1acf90af2020 = AbuseReportSender.create(arg0_ma62c1acf90af2020, arg1_ma62c1acf90af2020);
      return new ReportingContext(local3_2_ma62c1acf90af2020, arg0_ma62c1acf90af2020, local2_1_ma62c1acf90af2020);
   }

   public void setReportDraft(@Nullable Report arg0_m1e07b6026a3c8a4f) {
      this.draftReport = arg0_m1e07b6026a3c8a4f;
   }

   public AbuseReportSender sender() {
      return this.sender;
   }

   public boolean hasDraftReportFor(UUID arg0_mb22adeb223a4e7ec) {
      return this.hasDraftReport() && this.draftReport.isReportedPlayer(arg0_mb22adeb223a4e7ec);
   }

   public boolean hasDraftReport() {
      return this.draftReport != null;
   }

   public void draftReportHandled(
      Minecraft arg0_mcbad7d05fec3a513, Screen arg1_mcbad7d05fec3a513, Runnable arg2_mcbad7d05fec3a513, boolean arg3_mcbad7d05fec3a513
   ) {
      if (this.draftReport != null) {
         Report local5_1_mcbad7d05fec3a513 = this.draftReport.copy();
         arg0_mcbad7d05fec3a513.setScreen(
            new ConfirmScreen(
               arg4_m5844eb7fe89c9381 -> {
                  this.setReportDraft(null);
                  if (arg4_m5844eb7fe89c9381) {
                     arg0_mcbad7d05fec3a513.setScreen(local5_1_mcbad7d05fec3a513.createScreen(arg1_mcbad7d05fec3a513, this));
                  } else {
                     arg2_mcbad7d05fec3a513.run();
                  }
               },
               Component.translatable(arg3_mcbad7d05fec3a513 ? "gui.abuseReport.draft.quittotitle.title" : "gui.abuseReport.draft.title"),
               Component.translatable(arg3_mcbad7d05fec3a513 ? "gui.abuseReport.draft.quittotitle.content" : "gui.abuseReport.draft.content"),
               Component.translatable("gui.abuseReport.draft.edit"),
               Component.translatable("gui.abuseReport.draft.discard")
            )
         );
      } else {
         arg2_mcbad7d05fec3a513.run();
      }
   }

   public ReportingContext(AbuseReportSender arg0_mfcf3d88513b8ca2d, ReportEnvironment arg1_mfcf3d88513b8ca2d, ChatLog arg2_mfcf3d88513b8ca2d) {
      this.sender = arg0_mfcf3d88513b8ca2d;
      this.environment = arg1_mfcf3d88513b8ca2d;
      this.chatLog = arg2_mfcf3d88513b8ca2d;
   }

   public boolean matches(ReportEnvironment arg0_m13345746643d60b1) {
      return Objects.equals(this.environment, arg0_m13345746643d60b1);
   }

   public ChatLog chatLog() {
      return this.chatLog;
   }
}
