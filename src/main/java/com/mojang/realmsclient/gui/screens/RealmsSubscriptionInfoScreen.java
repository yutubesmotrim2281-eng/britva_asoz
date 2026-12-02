package com.mojang.realmsclient.gui.screens;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.RealmsMainScreen;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.Subscription;
import com.mojang.realmsclient.exception.RealmsServiceException;
import java.text.DateFormat;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import javax.annotation.Nullable;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.FittingMultiLineTextWidget;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.util.CommonLinks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class RealmsSubscriptionInfoScreen extends RealmsScreen {
   static final Logger LOGGER = LogUtils.getLogger();
   private static final Component SUBSCRIPTION_TITLE = Component.translatable("mco.configure.world.subscription.title");
   private static final Component SUBSCRIPTION_START_LABEL = Component.translatable("mco.configure.world.subscription.start");
   private static final Component TIME_LEFT_LABEL = Component.translatable("mco.configure.world.subscription.timeleft");
   private static final Component DAYS_LEFT_LABEL = Component.translatable("mco.configure.world.subscription.recurring.daysleft");
   private static final Component SUBSCRIPTION_EXPIRED_TEXT = Component.translatable("mco.configure.world.subscription.expired");
   private static final Component SUBSCRIPTION_LESS_THAN_A_DAY_TEXT = Component.translatable("mco.configure.world.subscription.less_than_a_day");
   private static final Component UNKNOWN = Component.translatable("mco.configure.world.subscription.unknown");
   private static final Component RECURRING_INFO = Component.translatable("mco.configure.world.subscription.recurring.info");
   private final Screen lastScreen;
   final RealmsServer serverData;
   final Screen mainScreen;
   private Component daysLeft = UNKNOWN;
   private Component startDate = UNKNOWN;
   @Nullable
   private Subscription.SubscriptionType type;

   private void deleteRealm() {
      (new Thread("Realms-delete-realm") {
            @Override
            public void run() {
               try {
                  RealmsClient local1_1_m11925fa5b37e19b3 = RealmsClient.create();
                  local1_1_m11925fa5b37e19b3.deleteRealm(RealmsSubscriptionInfoScreen.this.serverData.id);
               } catch (RealmsServiceException local1_4_m11925fa5b37e19b3) {
                  RealmsSubscriptionInfoScreen.LOGGER.error("Couldn't delete world", local1_4_m11925fa5b37e19b3);
               }

               RealmsSubscriptionInfoScreen.this.minecraft
                  .execute(() -> RealmsSubscriptionInfoScreen.this.minecraft.setScreen(RealmsSubscriptionInfoScreen.this.mainScreen));
            }
         })
         .start();
      this.minecraft.setScreen(this);
   }

   private void getSubscription(long arg0_mb824b238837e8027) {
      RealmsClient local3_1_mb824b238837e8027 = RealmsClient.create();

      try {
         Subscription local4_2_mb824b238837e8027 = local3_1_mb824b238837e8027.subscriptionFor(arg0_mb824b238837e8027);
         this.daysLeft = this.daysLeftPresentation(local4_2_mb824b238837e8027.daysLeft);
         this.startDate = localPresentation(local4_2_mb824b238837e8027.startDate);
         this.type = local4_2_mb824b238837e8027.type;
      } catch (RealmsServiceException local4_5_mb824b238837e8027) {
         LOGGER.error("Couldn't get subscription", local4_5_mb824b238837e8027);
         this.minecraft.setScreen(new RealmsGenericErrorScreen(local4_5_mb824b238837e8027, this.lastScreen));
      }
   }

   public RealmsSubscriptionInfoScreen(Screen arg0_m5e6c81ccc3364e0a, RealmsServer arg1_m5e6c81ccc3364e0a, Screen arg2_m5e6c81ccc3364e0a) {
      super(GameNarrator.NO_TITLE);
      this.lastScreen = arg0_m5e6c81ccc3364e0a;
      this.serverData = arg1_m5e6c81ccc3364e0a;
      this.mainScreen = arg2_m5e6c81ccc3364e0a;
   }

   @Override
   public void init() {
      this.getSubscription(this.serverData.id);
      this.addRenderableWidget(
         Button.builder(
               Component.translatable("mco.configure.world.subscription.extend"),
               arg0_md2ad1a5680c8b3d3 -> ConfirmLinkScreen.confirmLinkNow(
                  this, CommonLinks.extendRealms(this.serverData.remoteSubscriptionId, this.minecraft.getUser().getProfileId())
               )
            )
            .bounds(this.width / 2 - 100, row(6), 200, 20)
            .build()
      );
      if (this.serverData.expired) {
         this.addRenderableWidget(
            Button.builder(
                  Component.translatable("mco.configure.world.delete.button"),
                  arg0_mf7f43b2365e18214 -> this.minecraft
                     .setScreen(
                        RealmsPopups.warningPopupScreen(
                           this, Component.translatable("mco.configure.world.delete.question.line1"), arg0_m3176eb27dca31ef7 -> this.deleteRealm()
                        )
                     )
               )
               .bounds(this.width / 2 - 100, row(10), 200, 20)
               .build()
         );
      } else if (RealmsMainScreen.isSnapshot() && this.serverData.parentWorldName != null) {
         this.addRenderableWidget(
            new FittingMultiLineTextWidget(
               this.width / 2 - 100, row(8), 200, 46, Component.translatable("mco.snapshot.subscription.info", this.serverData.parentWorldName), this.font
            )
         );
      } else {
         this.addRenderableWidget(new FittingMultiLineTextWidget(this.width / 2 - 100, row(8), 200, 46, RECURRING_INFO, this.font));
      }

      this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_BACK, arg0_m93820a084ae99aae -> this.onClose()).bounds(this.width / 2 - 100, row(12), 200, 20).build()
      );
   }

   private static Component localPresentation(long arg0_mb82a4a5555cbd3b6) {
      Calendar local2_1_mb82a4a5555cbd3b6 = new GregorianCalendar(TimeZone.getDefault());
      local2_1_mb82a4a5555cbd3b6.setTimeInMillis(arg0_mb82a4a5555cbd3b6);
      return Component.literal(DateFormat.getDateTimeInstance().format(local2_1_mb82a4a5555cbd3b6.getTime()));
   }

   private Component daysLeftPresentation(int arg0_mcdbbc0a06d3f226c) {
      if (arg0_mcdbbc0a06d3f226c < 0 && this.serverData.expired) {
         return SUBSCRIPTION_EXPIRED_TEXT;
      } else if (arg0_mcdbbc0a06d3f226c <= 1) {
         return SUBSCRIPTION_LESS_THAN_A_DAY_TEXT;
      } else {
         int local2_3_mcdbbc0a06d3f226c = arg0_mcdbbc0a06d3f226c / 30;
         int local3_4_mcdbbc0a06d3f226c = arg0_mcdbbc0a06d3f226c % 30;
         boolean local4_7_mcdbbc0a06d3f226c = local2_3_mcdbbc0a06d3f226c > 0;
         boolean local5_10_mcdbbc0a06d3f226c = local3_4_mcdbbc0a06d3f226c > 0;
         if (local4_7_mcdbbc0a06d3f226c && local5_10_mcdbbc0a06d3f226c) {
            return Component.translatable("mco.configure.world.subscription.remaining.months.days", local2_3_mcdbbc0a06d3f226c, local3_4_mcdbbc0a06d3f226c);
         } else if (local4_7_mcdbbc0a06d3f226c) {
            return Component.translatable("mco.configure.world.subscription.remaining.months", local2_3_mcdbbc0a06d3f226c);
         } else {
            return local5_10_mcdbbc0a06d3f226c
               ? Component.translatable("mco.configure.world.subscription.remaining.days", local3_4_mcdbbc0a06d3f226c)
               : Component.empty();
         }
      }
   }

   @Override
   public Component getNarrationMessage() {
      return CommonComponents.joinLines(SUBSCRIPTION_TITLE, SUBSCRIPTION_START_LABEL, this.startDate, TIME_LEFT_LABEL, this.daysLeft);
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.lastScreen);
   }

   @Override
   public void render(GuiGraphics arg0_m59e0e22607bc8a89, int arg1_m59e0e22607bc8a89, int arg2_m59e0e22607bc8a89, float arg3_m59e0e22607bc8a89) {
      super.render(arg0_m59e0e22607bc8a89, arg1_m59e0e22607bc8a89, arg2_m59e0e22607bc8a89, arg3_m59e0e22607bc8a89);
      int local5_1_m59e0e22607bc8a89 = this.width / 2 - 100;
      arg0_m59e0e22607bc8a89.drawCenteredString(this.font, SUBSCRIPTION_TITLE, this.width / 2, 17, -1);
      arg0_m59e0e22607bc8a89.drawString(this.font, SUBSCRIPTION_START_LABEL, local5_1_m59e0e22607bc8a89, row(0), -6250336);
      arg0_m59e0e22607bc8a89.drawString(this.font, this.startDate, local5_1_m59e0e22607bc8a89, row(1), -1);
      if (this.type == Subscription.SubscriptionType.NORMAL) {
         arg0_m59e0e22607bc8a89.drawString(this.font, TIME_LEFT_LABEL, local5_1_m59e0e22607bc8a89, row(3), -6250336);
      } else if (this.type == Subscription.SubscriptionType.RECURRING) {
         arg0_m59e0e22607bc8a89.drawString(this.font, DAYS_LEFT_LABEL, local5_1_m59e0e22607bc8a89, row(3), -6250336);
      }

      arg0_m59e0e22607bc8a89.drawString(this.font, this.daysLeft, local5_1_m59e0e22607bc8a89, row(4), -1);
   }
}
