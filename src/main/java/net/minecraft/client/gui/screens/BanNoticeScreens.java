package net.minecraft.client.gui.screens;

import com.mojang.authlib.minecraft.BanDetails;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.multiplayer.chat.report.BanReason;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.Style;
import net.minecraft.util.CommonLinks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.apache.commons.lang3.StringUtils;

@OnlyIn(Dist.CLIENT)
public class BanNoticeScreens {
   private static final Component TEMPORARY_BAN_TITLE = Component.translatable("gui.banned.title.temporary").withStyle(ChatFormatting.BOLD);
   private static final Component PERMANENT_BAN_TITLE = Component.translatable("gui.banned.title.permanent").withStyle(ChatFormatting.BOLD);
   public static final Component NAME_BAN_TITLE = Component.translatable("gui.banned.name.title").withStyle(ChatFormatting.BOLD);
   private static final Component SKIN_BAN_TITLE = Component.translatable("gui.banned.skin.title").withStyle(ChatFormatting.BOLD);
   private static final Component SKIN_BAN_DESCRIPTION = Component.translatable(
      "gui.banned.skin.description", Component.translationArg(CommonLinks.SUSPENSION_HELP)
   );

   private static Component getBanStatusText(BanDetails arg0_med6011016fec10be) {
      if (isTemporaryBan(arg0_med6011016fec10be)) {
         Component local1_1_med6011016fec10be = getBanDurationText(arg0_med6011016fec10be);
         return Component.translatable(
            "gui.banned.description.temporary",
            Component.translatable("gui.banned.description.temporary.duration", local1_1_med6011016fec10be).withStyle(ChatFormatting.BOLD)
         );
      } else {
         return Component.translatable("gui.banned.description.permanent").withStyle(ChatFormatting.BOLD);
      }
   }

   private static boolean isTemporaryBan(BanDetails arg0_m4a66ef8696031e73) {
      return arg0_m4a66ef8696031e73.expires() != null;
   }

   private static Component getBannedTitle(BanDetails arg0_mb73044dfbcbf93e2) {
      return isTemporaryBan(arg0_mb73044dfbcbf93e2) ? TEMPORARY_BAN_TITLE : PERMANENT_BAN_TITLE;
   }

   private static Component getBanDurationText(BanDetails arg0_mdc80b9825fb2274c) {
      Duration local1_1_mdc80b9825fb2274c = Duration.between(Instant.now(), arg0_mdc80b9825fb2274c.expires());
      long local2_2_mdc80b9825fb2274c = local1_1_mdc80b9825fb2274c.toHours();
      if (local2_2_mdc80b9825fb2274c > 72L) {
         return CommonComponents.days(local1_1_mdc80b9825fb2274c.toDays());
      } else {
         return local2_2_mdc80b9825fb2274c < 1L
            ? CommonComponents.minutes(local1_1_mdc80b9825fb2274c.toMinutes())
            : CommonComponents.hours(local1_1_mdc80b9825fb2274c.toHours());
      }
   }

   public static ConfirmLinkScreen create(BooleanConsumer arg0_m7818012b3680509b, BanDetails arg1_m7818012b3680509b) {
      return new ConfirmLinkScreen(
         arg0_m7818012b3680509b,
         getBannedTitle(arg1_m7818012b3680509b),
         getBannedScreenText(arg1_m7818012b3680509b),
         CommonLinks.SUSPENSION_HELP,
         CommonComponents.GUI_ACKNOWLEDGE,
         true
      );
   }

   public static ConfirmLinkScreen createNameBan(String arg0_ma264f78ca29aeec2, Runnable arg1_ma264f78ca29aeec2) {
      URI local2_1_ma264f78ca29aeec2 = CommonLinks.SUSPENSION_HELP;
      return new ConfirmLinkScreen(
         arg2_maed27064d451ce93 -> {
            if (arg2_maed27064d451ce93) {
               Util.getPlatform().openUri(local2_1_ma264f78ca29aeec2);
            }

            arg1_ma264f78ca29aeec2.run();
         },
         NAME_BAN_TITLE,
         Component.translatable(
            "gui.banned.name.description",
            Component.literal(arg0_ma264f78ca29aeec2).withStyle(ChatFormatting.YELLOW),
            Component.translationArg(CommonLinks.SUSPENSION_HELP)
         ),
         local2_1_ma264f78ca29aeec2,
         CommonComponents.GUI_ACKNOWLEDGE,
         true
      );
   }

   private static Component getBannedScreenText(BanDetails arg0_m430f839aa82154bc) {
      return Component.translatable(
         "gui.banned.description",
         getBanReasonText(arg0_m430f839aa82154bc),
         getBanStatusText(arg0_m430f839aa82154bc),
         Component.translationArg(CommonLinks.SUSPENSION_HELP)
      );
   }

   private static Component getBanReasonText(BanDetails arg0_m04fe61ad308080d3) {
      String local1_1_m04fe61ad308080d3 = arg0_m04fe61ad308080d3.reason();
      String local2_2_m04fe61ad308080d3 = arg0_m04fe61ad308080d3.reasonMessage();
      if (StringUtils.isNumeric(local1_1_m04fe61ad308080d3)) {
         int local3_3_m04fe61ad308080d3 = Integer.parseInt(local1_1_m04fe61ad308080d3);
         BanReason local4_4_m04fe61ad308080d3 = BanReason.byId(local3_3_m04fe61ad308080d3);
         Component local5_5_m04fe61ad308080d3;
         if (local4_4_m04fe61ad308080d3 != null) {
            local5_5_m04fe61ad308080d3 = ComponentUtils.mergeStyles(local4_4_m04fe61ad308080d3.title().copy(), Style.EMPTY.withBold(true));
         } else if (local2_2_m04fe61ad308080d3 != null) {
            local5_5_m04fe61ad308080d3 = Component.translatable(
                  "gui.banned.description.reason_id_message", local3_3_m04fe61ad308080d3, local2_2_m04fe61ad308080d3
               )
               .withStyle(ChatFormatting.BOLD);
         } else {
            local5_5_m04fe61ad308080d3 = Component.translatable("gui.banned.description.reason_id", local3_3_m04fe61ad308080d3).withStyle(ChatFormatting.BOLD);
         }

         return Component.translatable("gui.banned.description.reason", local5_5_m04fe61ad308080d3);
      } else {
         return Component.translatable("gui.banned.description.unknownreason");
      }
   }

   public static ConfirmLinkScreen createSkinBan(Runnable arg0_m0f6e80da8cb30d48) {
      URI local1_1_m0f6e80da8cb30d48 = CommonLinks.SUSPENSION_HELP;
      return new ConfirmLinkScreen(arg2_m8975be69e22e63bf -> {
         if (arg2_m8975be69e22e63bf) {
            Util.getPlatform().openUri(local1_1_m0f6e80da8cb30d48);
         }

         arg0_m0f6e80da8cb30d48.run();
      }, SKIN_BAN_TITLE, SKIN_BAN_DESCRIPTION, local1_1_m0f6e80da8cb30d48, CommonComponents.GUI_ACKNOWLEDGE, true);
   }
}
