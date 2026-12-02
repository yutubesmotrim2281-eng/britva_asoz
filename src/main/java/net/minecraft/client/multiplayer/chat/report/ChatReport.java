package net.minecraft.client.multiplayer.chat.report;

import com.google.common.collect.Lists;
import com.mojang.authlib.minecraft.report.AbuseReport;
import com.mojang.authlib.minecraft.report.AbuseReportLimits;
import com.mojang.authlib.minecraft.report.ReportChatMessage;
import com.mojang.authlib.minecraft.report.ReportEvidence;
import com.mojang.authlib.minecraft.report.ReportedEntity;
import com.mojang.datafixers.util.Either;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.nio.ByteBuffer;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.Optionull;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.reporting.ChatReportScreen;
import net.minecraft.client.multiplayer.chat.LoggedChatMessage;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.SignedMessageBody;
import net.minecraft.network.chat.SignedMessageLink;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.apache.commons.lang3.StringUtils;

@OnlyIn(Dist.CLIENT)
public class ChatReport extends Report {
   final IntSet reportedMessages = new IntOpenHashSet();

   ChatReport(UUID arg0_m143618076e1bbb31, Instant arg1_m143618076e1bbb31, UUID arg2_m143618076e1bbb31) {
      super(arg0_m143618076e1bbb31, arg1_m143618076e1bbb31, arg2_m143618076e1bbb31);
   }

   public ChatReport copy() {
      ChatReport local1_1_me0254663f2996c14 = new ChatReport(this.reportId, this.createdAt, this.reportedProfileId);
      local1_1_me0254663f2996c14.reportedMessages.addAll(this.reportedMessages);
      local1_1_me0254663f2996c14.comments = this.comments;
      local1_1_me0254663f2996c14.reason = this.reason;
      local1_1_me0254663f2996c14.attested = this.attested;
      return local1_1_me0254663f2996c14;
   }

   @Override
   public Screen createScreen(Screen arg0_me7ffe40934c5b760, ReportingContext arg1_me7ffe40934c5b760) {
      return new ChatReportScreen(arg0_me7ffe40934c5b760, arg1_me7ffe40934c5b760, this);
   }

   public void toggleReported(int arg0_mde9326c9a933e844, AbuseReportLimits arg1_mde9326c9a933e844) {
      if (this.reportedMessages.contains(arg0_mde9326c9a933e844)) {
         this.reportedMessages.remove(arg0_mde9326c9a933e844);
      } else if (this.reportedMessages.size() < arg1_mde9326c9a933e844.maxReportedMessageCount()) {
         this.reportedMessages.add(arg0_mde9326c9a933e844);
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class Builder extends Report.Builder<ChatReport> {
      @Override
      public Either<Report.Result, Report.CannotBuildReason> build(ReportingContext arg0_m8e3c0e42319b0072) {
         Report.CannotBuildReason local2_1_m8e3c0e42319b0072 = this.checkBuildable();
         if (local2_1_m8e3c0e42319b0072 != null) {
            return Either.right(local2_1_m8e3c0e42319b0072);
         }

         String local3_3_m8e3c0e42319b0072 = Objects.requireNonNull(this.report.reason).backendName();
         ReportEvidence local4_4_m8e3c0e42319b0072 = this.buildEvidence(arg0_m8e3c0e42319b0072);
         ReportedEntity local5_5_m8e3c0e42319b0072 = new ReportedEntity(this.report.reportedProfileId);
         AbuseReport local6_6_m8e3c0e42319b0072 = AbuseReport.chat(
            this.report.comments, local3_3_m8e3c0e42319b0072, local4_4_m8e3c0e42319b0072, local5_5_m8e3c0e42319b0072, this.report.createdAt
         );
         return Either.left(new Report.Result(this.report.reportId, ReportType.CHAT, local6_6_m8e3c0e42319b0072));
      }

      public IntSet reportedMessages() {
         return this.report.reportedMessages;
      }

      @Nullable
      @Override
      public Report.CannotBuildReason checkBuildable() {
         if (this.report.reportedMessages.isEmpty()) {
            return Report.CannotBuildReason.NO_REPORTED_MESSAGES;
         } else if (this.report.reportedMessages.size() > this.limits.maxReportedMessageCount()) {
            return Report.CannotBuildReason.TOO_MANY_MESSAGES;
         } else if (this.report.reason == null) {
            return Report.CannotBuildReason.NO_REASON;
         } else {
            return this.report.comments.length() > this.limits.maxOpinionCommentsLength() ? Report.CannotBuildReason.COMMENT_TOO_LONG : super.checkBuildable();
         }
      }

      @Override
      public boolean hasContent() {
         return StringUtils.isNotEmpty(this.comments()) || !this.reportedMessages().isEmpty() || this.reason() != null;
      }

      public ChatReport.Builder copy() {
         return new ChatReport.Builder(this.report.copy(), this.limits);
      }

      private ReportChatMessage buildReportedChatMessage(LoggedChatMessage.Player arg0_m2bb4593896de375f, boolean arg1_m2bb4593896de375f) {
         SignedMessageLink local3_1_m2bb4593896de375f = arg0_m2bb4593896de375f.message().link();
         SignedMessageBody local4_2_m2bb4593896de375f = arg0_m2bb4593896de375f.message().signedBody();
         List<ByteBuffer> local5_3_m2bb4593896de375f = local4_2_m2bb4593896de375f.lastSeen().entries().stream().map(MessageSignature::asByteBuffer).toList();
         ByteBuffer local6_4_m2bb4593896de375f = Optionull.map(arg0_m2bb4593896de375f.message().signature(), MessageSignature::asByteBuffer);
         return new ReportChatMessage(
            local3_1_m2bb4593896de375f.index(),
            local3_1_m2bb4593896de375f.sender(),
            local3_1_m2bb4593896de375f.sessionId(),
            local4_2_m2bb4593896de375f.timeStamp(),
            local4_2_m2bb4593896de375f.salt(),
            local5_3_m2bb4593896de375f,
            local4_2_m2bb4593896de375f.content(),
            local6_4_m2bb4593896de375f,
            arg1_m2bb4593896de375f
         );
      }

      public Builder(ChatReport arg0_m57ed76c169fa1ba7, AbuseReportLimits arg1_m57ed76c169fa1ba7) {
         super(arg0_m57ed76c169fa1ba7, arg1_m57ed76c169fa1ba7);
      }

      public Builder(UUID arg0_m0082568951772e6a, AbuseReportLimits arg1_m0082568951772e6a) {
         super(new ChatReport(UUID.randomUUID(), Instant.now(), arg0_m0082568951772e6a), arg1_m0082568951772e6a);
      }

      private ReportEvidence buildEvidence(ReportingContext arg0_md6ea3bfa9a55a8f6) {
         List<ReportChatMessage> local2_1_md6ea3bfa9a55a8f6 = new ArrayList<>();
         ChatReportContextBuilder local3_2_md6ea3bfa9a55a8f6 = new ChatReportContextBuilder(this.limits.leadingContextMessageCount());
         local3_2_md6ea3bfa9a55a8f6.collectAllContext(
            arg0_md6ea3bfa9a55a8f6.chatLog(),
            this.report.reportedMessages,
            (arg1_mdbdebba93ee4055f, arg2_mdbdebba93ee4055f) -> local2_1_md6ea3bfa9a55a8f6.add(
               this.buildReportedChatMessage(arg2_mdbdebba93ee4055f, this.isReported(arg1_mdbdebba93ee4055f))
            )
         );
         return new ReportEvidence(Lists.reverse(local2_1_md6ea3bfa9a55a8f6));
      }

      public void toggleReported(int arg0_m4d897d3ae3e8bc6a) {
         this.report.toggleReported(arg0_m4d897d3ae3e8bc6a, this.limits);
      }

      public boolean isReported(int arg0_ma0e6fc39189e23f3) {
         return this.report.reportedMessages.contains(arg0_ma0e6fc39189e23f3);
      }
   }
}
