package net.minecraft.client.multiplayer.chat.report;

import com.mojang.authlib.minecraft.report.AbuseReport;
import com.mojang.authlib.minecraft.report.AbuseReportLimits;
import com.mojang.datafixers.util.Either;
import java.time.Instant;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class Report {
   protected final UUID reportId;
   protected final Instant createdAt;
   protected final UUID reportedProfileId;
   protected String comments = "";
   @Nullable
   protected ReportReason reason;
   protected boolean attested;

   public abstract Report copy();

   public Report(UUID var1, Instant var2, UUID var3) {
      this.reportId = var1;
      this.createdAt = var2;
      this.reportedProfileId = var3;
   }

   public abstract Screen createScreen(Screen var1, ReportingContext var2);

   public boolean isReportedPlayer(UUID var1) {
      return var1.equals(this.reportedProfileId);
   }

   @OnlyIn(Dist.CLIENT)
   public abstract static class Builder<R extends Report> {
      protected final R report;
      protected final AbuseReportLimits limits;

      public UUID reportedProfileId() {
         return this.report.reportedProfileId;
      }

      public void setComments(String arg0_me17df774ab03bbd0) {
         this.report.comments = arg0_me17df774ab03bbd0;
      }

      public String comments() {
         return this.report.comments;
      }

      public boolean attested() {
         return this.report().attested;
      }

      public abstract boolean hasContent();

      @Nullable
      public ReportReason reason() {
         return this.report.reason;
      }

      @Nullable
      public Report.CannotBuildReason checkBuildable() {
         return !this.report().attested ? Report.CannotBuildReason.NOT_ATTESTED : null;
      }

      public abstract Either<Report.Result, Report.CannotBuildReason> build(ReportingContext var1);

      public void setReason(ReportReason arg0_m5ec0e79785621c98) {
         this.report.reason = arg0_m5ec0e79785621c98;
      }

      public void setAttested(boolean arg0_me7f7567bc186f270) {
         this.report.attested = arg0_me7f7567bc186f270;
      }

      public R report() {
         return this.report;
      }

      protected Builder(R arg0_m78679d394c71a220, AbuseReportLimits arg1_m78679d394c71a220) {
         this.report = arg0_m78679d394c71a220;
         this.limits = arg1_m78679d394c71a220;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public record CannotBuildReason(Component message) {
      public static final Report.CannotBuildReason NO_REASON = new Report.CannotBuildReason(Component.translatable("gui.abuseReport.send.no_reason"));
      public static final Report.CannotBuildReason NO_REPORTED_MESSAGES = new Report.CannotBuildReason(
         Component.translatable("gui.chatReport.send.no_reported_messages")
      );
      public static final Report.CannotBuildReason TOO_MANY_MESSAGES = new Report.CannotBuildReason(
         Component.translatable("gui.chatReport.send.too_many_messages")
      );
      public static final Report.CannotBuildReason COMMENT_TOO_LONG = new Report.CannotBuildReason(
         Component.translatable("gui.abuseReport.send.comment_too_long")
      );
      public static final Report.CannotBuildReason NOT_ATTESTED = new Report.CannotBuildReason(Component.translatable("gui.abuseReport.send.not_attested"));

      public Tooltip tooltip() {
         return Tooltip.create(this.message);
      }
   }

   @OnlyIn(Dist.CLIENT)
   public record Result(UUID id, ReportType reportType, AbuseReport report) {
   }
}
