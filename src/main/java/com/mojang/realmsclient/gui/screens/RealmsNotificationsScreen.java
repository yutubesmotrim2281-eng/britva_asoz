package com.mojang.realmsclient.gui.screens;

import com.mojang.realmsclient.RealmsAvailability;
import com.mojang.realmsclient.dto.RealmsNotification;
import com.mojang.realmsclient.gui.RealmsDataFetcher;
import com.mojang.realmsclient.gui.task.DataFetcher;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RealmsNotificationsScreen extends RealmsScreen {
   private static final ResourceLocation UNSEEN_NOTIFICATION_SPRITE = ResourceLocation.withDefaultNamespace("icon/unseen_notification");
   private static final ResourceLocation NEWS_SPRITE = ResourceLocation.withDefaultNamespace("icon/news");
   private static final ResourceLocation INVITE_SPRITE = ResourceLocation.withDefaultNamespace("icon/invite");
   private static final ResourceLocation TRIAL_AVAILABLE_SPRITE = ResourceLocation.withDefaultNamespace("icon/trial_available");
   private final CompletableFuture<Boolean> validClient = RealmsAvailability.get()
      .thenApply(arg0_m31bd20572e85a877 -> arg0_m31bd20572e85a877.type() == RealmsAvailability.Type.SUCCESS);
   @Nullable
   private DataFetcher.Subscription realmsDataSubscription;
   @Nullable
   private RealmsNotificationsScreen.DataFetcherConfiguration currentConfiguration;
   private volatile int numberOfPendingInvites;
   private static boolean trialAvailable;
   private static boolean hasUnreadNews;
   private static boolean hasUnseenNotifications;
   private final RealmsNotificationsScreen.DataFetcherConfiguration showAll = new RealmsNotificationsScreen.DataFetcherConfiguration() {
      @Override
      public DataFetcher.Subscription initDataFetcher(RealmsDataFetcher arg0_ma184c392c1f4ea65) {
         DataFetcher.Subscription local2_1_ma184c392c1f4ea65 = arg0_ma184c392c1f4ea65.dataFetcher.createSubscription();
         RealmsNotificationsScreen.this.addNewsAndInvitesSubscriptions(arg0_ma184c392c1f4ea65, local2_1_ma184c392c1f4ea65);
         RealmsNotificationsScreen.this.addNotificationsSubscriptions(arg0_ma184c392c1f4ea65, local2_1_ma184c392c1f4ea65);
         return local2_1_ma184c392c1f4ea65;
      }

      @Override
      public boolean showOldNotifications() {
         return true;
      }
   };
   private final RealmsNotificationsScreen.DataFetcherConfiguration dataFetcherConfiguration = new RealmsNotificationsScreen.DataFetcherConfiguration() {
      @Override
      public boolean showOldNotifications() {
         return false;
      }

      @Override
      public DataFetcher.Subscription initDataFetcher(RealmsDataFetcher arg0_m3f6f73a2e6668658) {
         DataFetcher.Subscription local2_1_m3f6f73a2e6668658 = arg0_m3f6f73a2e6668658.dataFetcher.createSubscription();
         RealmsNotificationsScreen.this.addNotificationsSubscriptions(arg0_m3f6f73a2e6668658, local2_1_m3f6f73a2e6668658);
         return local2_1_m3f6f73a2e6668658;
      }
   };

   public RealmsNotificationsScreen() {
      super(GameNarrator.NO_TITLE);
   }

   @Override
   public void tick() {
      RealmsNotificationsScreen.DataFetcherConfiguration local1_1_mc0f3de0bd6d811dd = this.getConfiguration();
      if (!Objects.equals(this.currentConfiguration, local1_1_mc0f3de0bd6d811dd)) {
         this.currentConfiguration = local1_1_mc0f3de0bd6d811dd;
         if (this.currentConfiguration != null) {
            this.realmsDataSubscription = this.currentConfiguration.initDataFetcher(this.minecraft.realmsDataFetcher());
         } else {
            this.realmsDataSubscription = null;
         }
      }

      if (this.realmsDataSubscription != null) {
         this.realmsDataSubscription.tick();
      }
   }

   private boolean getRealmsNotificationsEnabled() {
      return this.minecraft.options.realmsNotifications().get();
   }

   void addNewsAndInvitesSubscriptions(RealmsDataFetcher arg0_m7696300fb8c7cce7, DataFetcher.Subscription arg1_m7696300fb8c7cce7) {
      arg1_m7696300fb8c7cce7.subscribe(arg0_m7696300fb8c7cce7.pendingInvitesTask, arg0_m0b70d54fead86d90 -> this.numberOfPendingInvites = arg0_m0b70d54fead86d90);
      arg1_m7696300fb8c7cce7.subscribe(arg0_m7696300fb8c7cce7.trialAvailabilityTask, arg0_m9a2f74d49473c607 -> trialAvailable = arg0_m9a2f74d49473c607);
      arg1_m7696300fb8c7cce7.subscribe(arg0_m7696300fb8c7cce7.newsTask, arg1_md6bd854f91fc1ed9 -> {
         arg0_m7696300fb8c7cce7.newsManager.updateUnreadNews(arg1_md6bd854f91fc1ed9);
         hasUnreadNews = arg0_m7696300fb8c7cce7.newsManager.hasUnreadNews();
      });
   }

   void addNotificationsSubscriptions(RealmsDataFetcher arg0_m46adc0e19969cdec, DataFetcher.Subscription arg1_m46adc0e19969cdec) {
      arg1_m46adc0e19969cdec.subscribe(arg0_m46adc0e19969cdec.notificationsTask, arg0_m64b26e35a94043ee -> {
         hasUnseenNotifications = false;

         for (RealmsNotification local2_2_m64b26e35a94043ee : arg0_m64b26e35a94043ee) {
            if (!local2_2_m64b26e35a94043ee.seen()) {
               hasUnseenNotifications = true;
               break;
            }
         }
      });
   }

   @Override
   public void init() {
      if (this.realmsDataSubscription != null) {
         this.realmsDataSubscription.forceUpdate();
      }
   }

   private void drawIcons(GuiGraphics arg0_mb121028fcc2e5481) {
      int local2_1_mb121028fcc2e5481 = this.numberOfPendingInvites;
      int local3_2_mb121028fcc2e5481 = 24;
      int local4_3_mb121028fcc2e5481 = this.height / 4 + 48;
      int local5_4_mb121028fcc2e5481 = this.width / 2 + 100;
      int local6_5_mb121028fcc2e5481 = local4_3_mb121028fcc2e5481 + 48 + 2;
      int local7_6_mb121028fcc2e5481 = local5_4_mb121028fcc2e5481 - 3;
      if (hasUnseenNotifications) {
         arg0_mb121028fcc2e5481.blitSprite(
            RenderType::guiTextured, UNSEEN_NOTIFICATION_SPRITE, local7_6_mb121028fcc2e5481 - 12, local6_5_mb121028fcc2e5481 + 3, 10, 10
         );
         local7_6_mb121028fcc2e5481 -= 16;
      }

      if (this.currentConfiguration != null && this.currentConfiguration.showOldNotifications()) {
         if (hasUnreadNews) {
            arg0_mb121028fcc2e5481.blitSprite(RenderType::guiTextured, NEWS_SPRITE, local7_6_mb121028fcc2e5481 - 14, local6_5_mb121028fcc2e5481 + 1, 14, 14);
            local7_6_mb121028fcc2e5481 -= 16;
         }

         if (local2_1_mb121028fcc2e5481 != 0) {
            arg0_mb121028fcc2e5481.blitSprite(RenderType::guiTextured, INVITE_SPRITE, local7_6_mb121028fcc2e5481 - 14, local6_5_mb121028fcc2e5481 + 1, 14, 14);
            local7_6_mb121028fcc2e5481 -= 16;
         }

         if (trialAvailable) {
            arg0_mb121028fcc2e5481.blitSprite(
               RenderType::guiTextured, TRIAL_AVAILABLE_SPRITE, local7_6_mb121028fcc2e5481 - 10, local6_5_mb121028fcc2e5481 + 4, 8, 8
            );
         }
      }
   }

   @Override
   public void added() {
      super.added();
      this.minecraft.realmsDataFetcher().notificationsTask.reset();
   }

   @Override
   public void renderBackground(GuiGraphics arg0_m115d97447f41baf9, int arg1_m115d97447f41baf9, int arg2_m115d97447f41baf9, float arg3_m115d97447f41baf9) {
   }

   @Override
   public void render(GuiGraphics arg0_m4db7a00aa08af264, int arg1_m4db7a00aa08af264, int arg2_m4db7a00aa08af264, float arg3_m4db7a00aa08af264) {
      super.render(arg0_m4db7a00aa08af264, arg1_m4db7a00aa08af264, arg2_m4db7a00aa08af264, arg3_m4db7a00aa08af264);
      if (this.validClient.getNow(false)) {
         this.drawIcons(arg0_m4db7a00aa08af264);
      }
   }

   @Nullable
   private RealmsNotificationsScreen.DataFetcherConfiguration getConfiguration() {
      boolean local1_3_m369eefa61ef4ade9 = this.inTitleScreen() && this.validClient.getNow(false);
      if (!local1_3_m369eefa61ef4ade9) {
         return null;
      } else {
         return this.getRealmsNotificationsEnabled() ? this.showAll : this.dataFetcherConfiguration;
      }
   }

   private boolean inTitleScreen() {
      return this.minecraft.screen instanceof TitleScreen;
   }

   @OnlyIn(Dist.CLIENT)
   interface DataFetcherConfiguration {
      DataFetcher.Subscription initDataFetcher(RealmsDataFetcher var1);

      boolean showOldNotifications();
   }
}
