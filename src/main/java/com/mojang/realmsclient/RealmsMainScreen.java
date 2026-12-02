package com.mojang.realmsclient;

import com.google.common.collect.Lists;
import com.google.common.util.concurrent.RateLimiter;
import com.mojang.authlib.yggdrasil.ProfileResult;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.Ping;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.RealmsNotification;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.RealmsServerPlayerLists;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.gui.RealmsDataFetcher;
import com.mojang.realmsclient.gui.screens.AddRealmPopupScreen;
import com.mojang.realmsclient.gui.screens.RealmsConfigureWorldScreen;
import com.mojang.realmsclient.gui.screens.RealmsGenericErrorScreen;
import com.mojang.realmsclient.gui.screens.RealmsLongRunningMcoTaskScreen;
import com.mojang.realmsclient.gui.screens.RealmsPendingInvitesScreen;
import com.mojang.realmsclient.gui.screens.RealmsPopups;
import com.mojang.realmsclient.gui.task.DataFetcher;
import com.mojang.realmsclient.util.RealmsPersistence;
import com.mojang.realmsclient.util.RealmsUtil;
import com.mojang.realmsclient.util.task.GetServerDetailsTask;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.FocusableTextWidget;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.ImageWidget;
import net.minecraft.client.gui.components.LoadingDotsWidget;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.components.PopupScreen;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.WidgetTooltipHolder;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.Layout;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.layouts.SpacerElement;
import net.minecraft.client.gui.navigation.CommonInputs;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientActivePlayersTooltip;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.CommonLinks;
import net.minecraft.util.Mth;
import net.minecraft.world.level.GameType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import com.mojang.math.Axis;
import com.mojang.realmsclient.dto.RegionPingResult;
import com.mojang.realmsclient.dto.PingResult;
import com.mojang.realmsclient.gui.RealmsServerList;
import com.mojang.realmsclient.gui.screens.RealmsCreateRealmScreen;

@OnlyIn(Dist.CLIENT)
public class RealmsMainScreen extends RealmsScreen {
   static final ResourceLocation INFO_SPRITE = ResourceLocation.withDefaultNamespace("icon/info");
   static final ResourceLocation NEW_REALM_SPRITE = ResourceLocation.withDefaultNamespace("icon/new_realm");
   static final ResourceLocation EXPIRED_SPRITE = ResourceLocation.withDefaultNamespace("realm_status/expired");
   static final ResourceLocation EXPIRES_SOON_SPRITE = ResourceLocation.withDefaultNamespace("realm_status/expires_soon");
   static final ResourceLocation OPEN_SPRITE = ResourceLocation.withDefaultNamespace("realm_status/open");
   static final ResourceLocation CLOSED_SPRITE = ResourceLocation.withDefaultNamespace("realm_status/closed");
   private static final ResourceLocation INVITE_SPRITE = ResourceLocation.withDefaultNamespace("icon/invite");
   private static final ResourceLocation NEWS_SPRITE = ResourceLocation.withDefaultNamespace("icon/news");
   public static final ResourceLocation HARDCORE_MODE_SPRITE = ResourceLocation.withDefaultNamespace("hud/heart/hardcore_full");
   static final Logger LOGGER = LogUtils.getLogger();
   private static final ResourceLocation LOGO_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/title/realms.png");
   private static final ResourceLocation NO_REALMS_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/realms/no_realms.png");
   private static final Component TITLE = Component.translatable("menu.online");
   private static final Component LOADING_TEXT = Component.translatable("mco.selectServer.loading");
   static final Component SERVER_UNITIALIZED_TEXT = Component.translatable("mco.selectServer.uninitialized");
   static final Component SUBSCRIPTION_EXPIRED_TEXT = Component.translatable("mco.selectServer.expiredList");
   private static final Component SUBSCRIPTION_RENEW_TEXT = Component.translatable("mco.selectServer.expiredRenew");
   static final Component TRIAL_EXPIRED_TEXT = Component.translatable("mco.selectServer.expiredTrial");
   private static final Component PLAY_TEXT = Component.translatable("mco.selectServer.play");
   private static final Component LEAVE_SERVER_TEXT = Component.translatable("mco.selectServer.leave");
   private static final Component CONFIGURE_SERVER_TEXT = Component.translatable("mco.selectServer.configure");
   static final Component SERVER_EXPIRED_TOOLTIP = Component.translatable("mco.selectServer.expired");
   static final Component SERVER_EXPIRES_SOON_TOOLTIP = Component.translatable("mco.selectServer.expires.soon");
   static final Component SERVER_EXPIRES_IN_DAY_TOOLTIP = Component.translatable("mco.selectServer.expires.day");
   static final Component SERVER_OPEN_TOOLTIP = Component.translatable("mco.selectServer.open");
   static final Component SERVER_CLOSED_TOOLTIP = Component.translatable("mco.selectServer.closed");
   static final Component UNITIALIZED_WORLD_NARRATION = Component.translatable("gui.narrate.button", SERVER_UNITIALIZED_TEXT);
   private static final Component NO_REALMS_TEXT = Component.translatable("mco.selectServer.noRealms");
   private static final Component NO_PENDING_INVITES = Component.translatable("mco.invites.nopending");
   private static final Component PENDING_INVITES = Component.translatable("mco.invites.pending");
   private static final Component INCOMPATIBLE_POPUP_TITLE = Component.translatable("mco.compatibility.incompatible.popup.title");
   private static final Component INCOMPATIBLE_RELEASE_TYPE_POPUP_MESSAGE = Component.translatable("mco.compatibility.incompatible.releaseType.popup.message");
   private static final int BUTTON_WIDTH = 100;
   private static final int BUTTON_COLUMNS = 3;
   private static final int BUTTON_SPACING = 4;
   private static final int CONTENT_WIDTH = 308;
   private static final int чф = 128;
   private static final int LOGO_HEIGHT = 34;
   private static final int чь = 128;
   private static final int LOGO_TEXTURE_HEIGHT = 64;
   private static final int LOGO_PADDING = 5;
   private static final int HEADER_HEIGHT = 44;
   private static final int FOOTER_PADDING = 11;
   private static final int NEW_REALM_SPRITE_WIDTH = 40;
   private static final int NEW_REALM_SPRITE_HEIGHT = 20;
   private static final int ENTRY_WIDTH = 216;
   private static final int ITEM_HEIGHT = 36;
   private static final boolean SNAPSHOT = !SharedConstants.getCurrentVersion().isStable();
   private static boolean snapshotToggle = SNAPSHOT;
   private final CompletableFuture<RealmsAvailability.Result> availability = RealmsAvailability.get();
   @Nullable
   private DataFetcher.Subscription dataSubscription;
   private final Set<UUID> handledSeenNotifications = new HashSet<>();
   private static boolean regionsPinged;
   private final RateLimiter inviteNarrationLimiter;
   private final Screen lastScreen;
   private Button playButton;
   private Button backButton;
   private Button renewButton;
   private Button configureButton;
   private Button leaveButton;
   RealmsMainScreen.RealmSelectionList realmSelectionList;
   com.mojang.realmsclient.gui.RealmsServerList serverList;
   List<RealmsServer> availableSnapshotServers = List.of();
   RealmsServerPlayerLists onlinePlayersPerRealm = new RealmsServerPlayerLists();
   private volatile boolean trialsAvailable;
   @Nullable
   private volatile String newsLink;
   long lastClickTime;
   final List<RealmsNotification> list = new ArrayList<>();
   private Button addRealmButton;
   private RealmsMainScreen.NotificationButton pendingInvitesButton;
   private RealmsMainScreen.NotificationButton newsButton;
   private RealmsMainScreen.LayoutState activeLayoutState;
   @Nullable
   private HeaderAndFooterLayout layout;

   private HeaderAndFooterLayout createLayout(RealmsMainScreen.LayoutState arg0_m9bf253c4ff554c3c) {
      HeaderAndFooterLayout local2_1_m9bf253c4ff554c3c = new HeaderAndFooterLayout(this);
      local2_1_m9bf253c4ff554c3c.setHeaderHeight(44);
      local2_1_m9bf253c4ff554c3c.addToHeader(this.createHeader());
      Layout local3_2_m9bf253c4ff554c3c = this.createFooter(arg0_m9bf253c4ff554c3c);
      local3_2_m9bf253c4ff554c3c.arrangeElements();
      local2_1_m9bf253c4ff554c3c.setFooterHeight(local3_2_m9bf253c4ff554c3c.getHeight() + 22);
      local2_1_m9bf253c4ff554c3c.addToFooter(local3_2_m9bf253c4ff554c3c);
      switch (arg0_m9bf253c4ff554c3c) {
         case LOADING:
            local2_1_m9bf253c4ff554c3c.addToContents(new LoadingDotsWidget(this.font, LOADING_TEXT));
            break;
         case NO_REALMS:
            local2_1_m9bf253c4ff554c3c.addToContents(this.createNoRealmsContent());
            break;
         case LIST:
            local2_1_m9bf253c4ff554c3c.addToContents(this.realmSelectionList);
      }

      return local2_1_m9bf253c4ff554c3c;
   }

   private boolean isSelfOwnedNonExpiredServer(RealmsServer arg0_m95e7579266d65ff8) {
      return isSelfOwnedServer(arg0_m95e7579266d65ff8) && !arg0_m95e7579266d65ff8.expired;
   }

   private boolean shouldConfigureButtonBeActive(RealmsServer arg0_mceb2d50215100548) {
      return isSelfOwnedServer(arg0_mceb2d50215100548) && arg0_mceb2d50215100548.state != RealmsServer.State.UNINITIALIZED;
   }

   private void leaveClicked(@Nullable RealmsServer arg0_mf8c5d738c967206d) {
      if (arg0_mf8c5d738c967206d != null && !this.minecraft.isLocalPlayer(arg0_mf8c5d738c967206d.ownerUUID)) {
         Component local2_1_mf8c5d738c967206d = Component.translatable("mco.configure.world.leave.question.line1");
         this.minecraft.setScreen(RealmsPopups.infoPopupScreen(this, local2_1_mf8c5d738c967206d, arg1_m842af364b544caad -> this.leaveServer(arg0_mf8c5d738c967206d)));
      }
   }

   @Override
   public Component getNarrationMessage() {
      return switch (this.activeLayoutState) {
         case LOADING -> CommonComponents.joinForNarration(super.getNarrationMessage(), LOADING_TEXT);
         case NO_REALMS -> CommonComponents.joinForNarration(super.getNarrationMessage(), NO_REALMS_TEXT);
         case LIST -> super.getNarrationMessage();
      };
   }

   private void pingRegions() {
      new Thread(() -> {
         List<com.mojang.realmsclient.dto.RegionPingResult> local1_1_mf9b4195cdf3fbc63 = Ping.pingAllRegions();
         RealmsClient local2_2_mf9b4195cdf3fbc63 = RealmsClient.create();
         com.mojang.realmsclient.dto.PingResult local3_3_mf9b4195cdf3fbc63 = new com.mojang.realmsclient.dto.PingResult();
         local3_3_mf9b4195cdf3fbc63.pingResults = local1_1_mf9b4195cdf3fbc63;
         local3_3_mf9b4195cdf3fbc63.realmIds = this.getOwnedNonExpiredRealmIds();

         try {
            local2_2_mf9b4195cdf3fbc63.sendPingResults(local3_3_mf9b4195cdf3fbc63);
         } catch (Throwable local4_7_mf9b4195cdf3fbc63) {
            LOGGER.warn("Could not send ping result to Realms: ", local4_7_mf9b4195cdf3fbc63);
         }
      }).start();
   }

   private static void upgradeRealmAndPlay(RealmsServer arg0_m970b0c6a701475bc, Screen arg1_m970b0c6a701475bc) {
      Component local2_1_m970b0c6a701475bc = Component.translatable("mco.compatibility.upgrade.title").withColor(-171);
      Component local3_2_m970b0c6a701475bc = Component.translatable("mco.compatibility.upgrade");
      Component local4_3_m970b0c6a701475bc = Component.literal(arg0_m970b0c6a701475bc.activeVersion).withColor(-171);
      Component local5_4_m970b0c6a701475bc = Component.literal(SharedConstants.getCurrentVersion().getName()).withColor(-171);
      Component local6_7_m970b0c6a701475bc = isSelfOwnedServer(arg0_m970b0c6a701475bc)
         ? Component.translatable("mco.compatibility.upgrade.description", local4_3_m970b0c6a701475bc, local5_4_m970b0c6a701475bc)
         : Component.translatable("mco.compatibility.upgrade.friend.description", local4_3_m970b0c6a701475bc, local5_4_m970b0c6a701475bc);
      confirmToPlay(arg0_m970b0c6a701475bc, arg1_m970b0c6a701475bc, local2_1_m970b0c6a701475bc, local6_7_m970b0c6a701475bc, local3_2_m970b0c6a701475bc);
   }

   public static void refreshServerList() {
      Minecraft.getInstance().realmsDataFetcher().task.reset();
   }

   private static void confirmToPlay(
      RealmsServer arg0_m403e33119395884b,
      Screen arg1_m403e33119395884b,
      Component arg2_m403e33119395884b,
      Component arg3_m403e33119395884b,
      Component arg4_m403e33119395884b
   ) {
      Minecraft.getInstance()
         .setScreen(
            new PopupScreen.Builder(arg1_m403e33119395884b, arg2_m403e33119395884b)
               .setMessage(arg3_m403e33119395884b)
               .addButton(
                  arg4_m403e33119395884b,
                  arg2_ma23e2a5660ce64a8 -> {
                     Minecraft.getInstance()
                        .setScreen(
                           new RealmsLongRunningMcoTaskScreen(arg1_m403e33119395884b, new GetServerDetailsTask(arg1_m403e33119395884b, arg0_m403e33119395884b))
                        );
                     refreshServerList();
                  }
               )
               .addButton(CommonComponents.GUI_CANCEL, PopupScreen::onClose)
               .build()
         );
   }

   public static Component getGameModeComponent(int arg0_mb5abeffee750a31e, boolean arg1_mb5abeffee750a31e) {
      return arg1_mb5abeffee750a31e
         ? Component.translatable("gameMode.hardcore").withColor(-65536)
         : GameType.byId(arg0_mb5abeffee750a31e).getLongDisplayName();
   }

   boolean shouldPlayButtonBeActive(RealmsServer arg0_m1b7f680a01b918f1) {
      boolean local2_3_m1b7f680a01b918f1 = !arg0_m1b7f680a01b918f1.expired && arg0_m1b7f680a01b918f1.state == RealmsServer.State.OPEN;
      return local2_3_m1b7f680a01b918f1
         && (arg0_m1b7f680a01b918f1.isCompatible() || arg0_m1b7f680a01b918f1.needsUpgrade() || isSelfOwnedServer(arg0_m1b7f680a01b918f1));
   }

   static boolean isSelfOwnedServer(RealmsServer arg0_m86a0e4926457d524) {
      return Minecraft.getInstance().isLocalPlayer(arg0_m86a0e4926457d524.ownerUUID);
   }

   private void refreshListAndLayout() {
      this.realmSelectionList.refreshEntries(this, this.getSelectedServer());
      this.updateLayout();
      this.updateButtonStates();
   }

   void updateButtonStates() {
      RealmsServer local1_1_m1577766e705edc32 = this.getSelectedServer();
      this.addRealmButton.active = this.activeLayoutState != RealmsMainScreen.LayoutState.LOADING;
      this.playButton.active = local1_1_m1577766e705edc32 != null && this.shouldPlayButtonBeActive(local1_1_m1577766e705edc32);
      this.renewButton.active = local1_1_m1577766e705edc32 != null && this.shouldRenewButtonBeActive(local1_1_m1577766e705edc32);
      this.leaveButton.active = local1_1_m1577766e705edc32 != null && this.shouldLeaveButtonBeActive(local1_1_m1577766e705edc32);
      this.configureButton.active = local1_1_m1577766e705edc32 != null && this.shouldConfigureButtonBeActive(local1_1_m1577766e705edc32);
   }

   private void updateLayout(RealmsMainScreen.LayoutState arg0_m9b83503ee9ab34b1) {
      if (this.activeLayoutState != arg0_m9b83503ee9ab34b1) {
         if (this.layout != null) {
            this.layout.visitWidgets(arg0_m67e1d7e1a038be3f -> this.removeWidget(arg0_m67e1d7e1a038be3f));
         }

         this.layout = this.createLayout(arg0_m9b83503ee9ab34b1);
         this.activeLayoutState = arg0_m9b83503ee9ab34b1;
         this.layout.visitWidgets(arg0_m9154e23abe269fc8 -> {
            AbstractWidget local2_1_m9154e23abe269fc8 = this.addRenderableWidget(arg0_m9154e23abe269fc8);
         });
         this.repositionElements();
      }
   }

   public static void refreshPendingInvites() {
      Minecraft.getInstance().realmsDataFetcher().pendingInvitesTask.reset();
   }

   @Override
   public void init() {
      this.serverList = new com.mojang.realmsclient.gui.RealmsServerList(this.minecraft);
      this.realmSelectionList = new RealmsMainScreen.RealmSelectionList();
      Component local1_1_me2a9ed8571ccf6f3 = Component.translatable("mco.invites.title");
      this.pendingInvitesButton = new RealmsMainScreen.NotificationButton(
         local1_1_me2a9ed8571ccf6f3,
         INVITE_SPRITE,
         arg1_md246232f5a0eb7aa -> this.minecraft.setScreen(new RealmsPendingInvitesScreen(this, local1_1_me2a9ed8571ccf6f3))
      );
      Component local2_2_me2a9ed8571ccf6f3 = Component.translatable("mco.news");
      this.newsButton = new RealmsMainScreen.NotificationButton(local2_2_me2a9ed8571ccf6f3, NEWS_SPRITE, arg0_m42ec34d7c1df7a05 -> {
         String local2_1_m42ec34d7c1df7a05 = this.newsLink;
         if (local2_1_m42ec34d7c1df7a05 != null) {
            ConfirmLinkScreen.confirmLinkNow(this, local2_1_m42ec34d7c1df7a05);
            if (this.newsButton.notificationCount() != 0) {
               RealmsPersistence.RealmsPersistenceData local3_2_m42ec34d7c1df7a05 = RealmsPersistence.readFile();
               local3_2_m42ec34d7c1df7a05.hasUnreadNews = false;
               RealmsPersistence.writeFile(local3_2_m42ec34d7c1df7a05);
               this.newsButton.setNotificationCount(0);
            }
         }
      });
      this.newsButton.setTooltip(Tooltip.create(local2_2_me2a9ed8571ccf6f3));
      this.playButton = Button.builder(PLAY_TEXT, arg0_md706c628872b9e1f -> play(this.getSelectedServer(), this)).width(100).build();
      this.configureButton = Button.builder(CONFIGURE_SERVER_TEXT, arg0_maee79e8af29f8852 -> this.configureClicked(this.getSelectedServer())).width(100).build();
      this.renewButton = Button.builder(SUBSCRIPTION_RENEW_TEXT, arg0_m1a1cf8bc66afb23d -> this.onRenew(this.getSelectedServer())).width(100).build();
      this.leaveButton = Button.builder(LEAVE_SERVER_TEXT, arg0_mce50d4b4c0e2b648 -> this.leaveClicked(this.getSelectedServer())).width(100).build();
      this.addRealmButton = Button.builder(Component.translatable("mco.selectServer.purchase"), arg0_m9e4c0206b3b24414 -> this.openTrialAvailablePopup()).size(100, 20).build();
      this.backButton = Button.builder(CommonComponents.GUI_BACK, arg0_m36d1a2bce573201a -> this.onClose()).width(100).build();
      if (RealmsClient.ENVIRONMENT == RealmsClient.Environment.STAGE) {
         this.addRenderableWidget(
            CycleButton.booleanBuilder(Component.literal("Snapshot"), Component.literal("Release"))
               .create(5, 5, 100, 20, Component.literal("Realm"), (arg0_m25c28eed532764b4, arg1_m25c28eed532764b4) -> {
                  snapshotToggle = arg1_m25c28eed532764b4;
                  this.availableSnapshotServers = List.of();
                  this.debugRefreshDataFetchers();
               })
         );
      }

      this.updateLayout(RealmsMainScreen.LayoutState.LOADING);
      this.updateButtonStates();
      this.availability.thenAcceptAsync(arg0_m12cf35c3f496bf50 -> {
         Screen local2_1_m12cf35c3f496bf50 = arg0_m12cf35c3f496bf50.createErrorScreen(this.lastScreen);
         if (local2_1_m12cf35c3f496bf50 == null) {
            this.dataSubscription = this.initDataFetcher(this.minecraft.realmsDataFetcher());
         } else {
            this.minecraft.setScreen(local2_1_m12cf35c3f496bf50);
         }
      }, this.screenExecutor);
   }

   private Layout createFooter(RealmsMainScreen.LayoutState arg0_mf37ecb141c99e6b5) {
      GridLayout local2_1_mf37ecb141c99e6b5 = new GridLayout().spacing(4);
      GridLayout.RowHelper local3_2_mf37ecb141c99e6b5 = local2_1_mf37ecb141c99e6b5.createRowHelper(3);
      if (arg0_mf37ecb141c99e6b5 == RealmsMainScreen.LayoutState.LIST) {
         local3_2_mf37ecb141c99e6b5.addChild(this.playButton);
         local3_2_mf37ecb141c99e6b5.addChild(this.configureButton);
         local3_2_mf37ecb141c99e6b5.addChild(this.renewButton);
         local3_2_mf37ecb141c99e6b5.addChild(this.leaveButton);
      }

      local3_2_mf37ecb141c99e6b5.addChild(this.addRealmButton);
      local3_2_mf37ecb141c99e6b5.addChild(this.backButton);
      return local2_1_mf37ecb141c99e6b5;
   }

   @Override
   public void tick() {
      super.tick();
      if (this.dataSubscription != null) {
         this.dataSubscription.tick();
      }
   }

   private LinearLayout createNoRealmsContent() {
      LinearLayout local1_1_m30d129512cf660f7 = LinearLayout.vertical().spacing(8);
      local1_1_m30d129512cf660f7.defaultCellSetting().alignHorizontallyCenter();
      local1_1_m30d129512cf660f7.addChild(ImageWidget.texture(130, 64, NO_REALMS_LOCATION, 130, 64));
      FocusableTextWidget local2_2_m30d129512cf660f7 = new FocusableTextWidget(308, NO_REALMS_TEXT, this.font, false, 4);
      local1_1_m30d129512cf660f7.addChild(local2_2_m30d129512cf660f7);
      return local1_1_m30d129512cf660f7;
   }

   private void onRenew(@Nullable RealmsServer arg0_m57082d699ca6c01a) {
      if (arg0_m57082d699ca6c01a != null) {
         String local2_1_m57082d699ca6c01a = CommonLinks.extendRealms(
            arg0_m57082d699ca6c01a.remoteSubscriptionId, this.minecraft.getUser().getProfileId(), arg0_m57082d699ca6c01a.expiredTrial
         );
         this.minecraft.keyboardHandler.setClipboard(local2_1_m57082d699ca6c01a);
         Util.getPlatform().openUri(local2_1_m57082d699ca6c01a);
      }
   }

   private void configureClicked(@Nullable RealmsServer arg0_m84b030d03d472713) {
      if (arg0_m84b030d03d472713 != null && this.minecraft.isLocalPlayer(arg0_m84b030d03d472713.ownerUUID)) {
         this.minecraft.setScreen(new RealmsConfigureWorldScreen(this, arg0_m84b030d03d472713.id));
      }
   }

   public static boolean isSnapshot() {
      return SNAPSHOT && snapshotToggle;
   }

   @Override
   public void render(GuiGraphics arg0_md4c531d518a4539d, int arg1_md4c531d518a4539d, int arg2_md4c531d518a4539d, float arg3_md4c531d518a4539d) {
      super.render(arg0_md4c531d518a4539d, arg1_md4c531d518a4539d, arg2_md4c531d518a4539d, arg3_md4c531d518a4539d);
      if (isSnapshot()) {
         arg0_md4c531d518a4539d.drawString(this.font, "Minecraft " + SharedConstants.getCurrentVersion().getName(), 2, this.height - 10, -1);
      }

      if (this.trialsAvailable && this.addRealmButton.active) {
         AddRealmPopupScreen.renderDiamond(arg0_md4c531d518a4539d, this.addRealmButton);
      }

      switch (RealmsClient.ENVIRONMENT) {
         case STAGE:
            this.renderEnvironment(arg0_md4c531d518a4539d, "STAGE!", -256);
            break;
         case LOCAL:
            this.renderEnvironment(arg0_md4c531d518a4539d, "LOCAL!", 8388479);
      }
   }

   public static Component getVersionComponent(String arg0_m72d50f46b82bd316, int arg1_m72d50f46b82bd316) {
      return StringUtils.isBlank(arg0_m72d50f46b82bd316) ? CommonComponents.EMPTY : Component.literal(arg0_m72d50f46b82bd316).withColor(arg1_m72d50f46b82bd316);
   }

   private void openTrialAvailablePopup() {
      this.minecraft.setScreen(new AddRealmPopupScreen(this, this.trialsAvailable));
   }

   public static Component getVersionComponent(String arg0_m5f7cc150c74e762c, boolean arg1_m5f7cc150c74e762c) {
      return getVersionComponent(arg0_m5f7cc150c74e762c, arg1_m5f7cc150c74e762c ? -8355712 : -2142128);
   }

   @Nullable
   private RealmsServer getSelectedServer() {
      return this.realmSelectionList.getSelected() instanceof RealmsMainScreen.ServerEntry local1_1_m22e9f92e8da57439
         ? local1_1_m22e9f92e8da57439.getServer()
         : null;
   }

   public static void play(@Nullable RealmsServer arg0_macda2156bfd33734, Screen arg1_macda2156bfd33734, boolean arg2_macda2156bfd33734) {
      if (arg0_macda2156bfd33734 != null) {
         if (!isSnapshot() || arg2_macda2156bfd33734 || arg0_macda2156bfd33734.isMinigameActive()) {
            Minecraft.getInstance()
               .setScreen(new RealmsLongRunningMcoTaskScreen(arg1_macda2156bfd33734, new GetServerDetailsTask(arg1_macda2156bfd33734, arg0_macda2156bfd33734)));
            return;
         }

         switch (arg0_macda2156bfd33734.compatibility) {
            case COMPATIBLE:
               Minecraft.getInstance()
                  .setScreen(
                     new RealmsLongRunningMcoTaskScreen(arg1_macda2156bfd33734, new GetServerDetailsTask(arg1_macda2156bfd33734, arg0_macda2156bfd33734))
                  );
               break;
            case UNVERIFIABLE:
               confirmToPlay(
                  arg0_macda2156bfd33734,
                  arg1_macda2156bfd33734,
                  Component.translatable("mco.compatibility.unverifiable.title").withColor(-171),
                  Component.translatable("mco.compatibility.unverifiable.message"),
                  CommonComponents.GUI_CONTINUE
               );
               break;
            case NEEDS_DOWNGRADE:
               confirmToPlay(
                  arg0_macda2156bfd33734,
                  arg1_macda2156bfd33734,
                  Component.translatable("selectWorld.backupQuestion.downgrade").withColor(-2142128),
                  Component.translatable(
                     "mco.compatibility.downgrade.description",
                     Component.literal(arg0_macda2156bfd33734.activeVersion).withColor(-171),
                     Component.literal(SharedConstants.getCurrentVersion().getName()).withColor(-171)
                  ),
                  Component.translatable("mco.compatibility.downgrade")
               );
               break;
            case NEEDS_UPGRADE:
               upgradeRealmAndPlay(arg0_macda2156bfd33734, arg1_macda2156bfd33734);
               break;
            case INCOMPATIBLE:
               Minecraft.getInstance()
                  .setScreen(
                     new PopupScreen.Builder(arg1_macda2156bfd33734, INCOMPATIBLE_POPUP_TITLE)
                        .setMessage(
                           Component.translatable(
                              "mco.compatibility.incompatible.series.popup.message",
                              Component.literal(arg0_macda2156bfd33734.activeVersion).withColor(-171),
                              Component.literal(SharedConstants.getCurrentVersion().getName()).withColor(-171)
                           )
                        )
                        .addButton(CommonComponents.GUI_BACK, PopupScreen::onClose)
                        .build()
                  );
               break;
            case RELEASE_TYPE_INCOMPATIBLE:
               Minecraft.getInstance()
                  .setScreen(
                     new PopupScreen.Builder(arg1_macda2156bfd33734, INCOMPATIBLE_POPUP_TITLE)
                        .setMessage(INCOMPATIBLE_RELEASE_TYPE_POPUP_MESSAGE)
                        .addButton(CommonComponents.GUI_BACK, PopupScreen::onClose)
                        .build()
                  );
         }
      }
   }

   private static <T> void callRealmsClient(RealmsMainScreen.RealmsCall<T> arg0_m62531090403d929b, Consumer<T> arg1_m62531090403d929b) {
      Minecraft local2_1_m62531090403d929b = Minecraft.getInstance();
      CompletableFuture.<T>supplyAsync(() -> {
         try {
            return arg0_m62531090403d929b.request(RealmsClient.create(local2_1_m62531090403d929b));
         } catch (RealmsServiceException local2_3_mcb183cc414d4f4c3) {
            throw new RuntimeException(local2_3_mcb183cc414d4f4c3);
         }
      }).thenAcceptAsync(arg1_m62531090403d929b, local2_1_m62531090403d929b).exceptionally(arg0_m20c7ad02c918c2d5 -> {
         LOGGER.error("Failed to execute call to Realms Service", arg0_m20c7ad02c918c2d5);
         return null;
      });
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.lastScreen);
   }

   void dismissNotification(UUID arg0_md013d625b7558853) {
      callRealmsClient(arg1_m94cb853983681e57 -> {
         arg1_m94cb853983681e57.notificationsDismiss(List.of(arg0_md013d625b7558853));
         return null;
      }, arg1_m386719de79bb0338 -> {
         this.list.removeIf(arg1_m03c753dc57db9eab -> arg1_m03c753dc57db9eab.dismissable() && arg0_md013d625b7558853.equals(arg1_m03c753dc57db9eab.uuid()));
         this.refreshListAndLayout();
      });
   }

   private boolean shouldRenewButtonBeActive(RealmsServer arg0_mb2be1bff5ce7594b) {
      return arg0_mb2be1bff5ce7594b.expired && isSelfOwnedServer(arg0_mb2be1bff5ce7594b);
   }

   private void renderEnvironment(GuiGraphics arg0_m42ff919fba8bedbb, String arg1_m42ff919fba8bedbb, int arg2_m42ff919fba8bedbb) {
      arg0_m42ff919fba8bedbb.pose().pushPose();
      arg0_m42ff919fba8bedbb.pose().translate(this.width / 2 - 25, 20.0F, 0.0F);
      arg0_m42ff919fba8bedbb.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(-20.0F));
      arg0_m42ff919fba8bedbb.pose().scale(1.5F, 1.5F, 1.5F);
      arg0_m42ff919fba8bedbb.drawString(this.font, arg1_m42ff919fba8bedbb, 0, 0, arg2_m42ff919fba8bedbb);
      arg0_m42ff919fba8bedbb.pose().popPose();
   }

   public RealmsMainScreen(Screen arg0_me04ee13a7b8d1e9d) {
      super(TITLE);
      this.lastScreen = arg0_me04ee13a7b8d1e9d;
      this.inviteNarrationLimiter = RateLimiter.create(0.016666668F);
   }

   private List<Long> getOwnedNonExpiredRealmIds() {
      List<Long> local1_1_m46318a231a6bbe3f = Lists.newArrayList();

      for (RealmsServer local3_3_m46318a231a6bbe3f : this.serverList) {
         if (this.isSelfOwnedNonExpiredServer(local3_3_m46318a231a6bbe3f)) {
            local1_1_m46318a231a6bbe3f.add(local3_3_m46318a231a6bbe3f.id);
         }
      }

      return local1_1_m46318a231a6bbe3f;
   }

   @Override
   protected void repositionElements() {
      if (this.layout != null) {
         this.realmSelectionList.updateSize(this.width, this.layout);
         this.layout.arrangeElements();
      }
   }

   private void updateLayout() {
      if (this.serverList.isEmpty() && this.availableSnapshotServers.isEmpty() && this.list.isEmpty()) {
         this.updateLayout(RealmsMainScreen.LayoutState.NO_REALMS);
      } else {
         this.updateLayout(RealmsMainScreen.LayoutState.LIST);
      }
   }

   private Layout createHeader() {
      int local1_1_m698fda989c0e8b82 = 90;
      LinearLayout local2_2_m698fda989c0e8b82 = LinearLayout.horizontal().spacing(4);
      local2_2_m698fda989c0e8b82.defaultCellSetting().alignVerticallyMiddle();
      local2_2_m698fda989c0e8b82.addChild(this.pendingInvitesButton);
      local2_2_m698fda989c0e8b82.addChild(this.newsButton);
      LinearLayout local3_3_m698fda989c0e8b82 = LinearLayout.horizontal();
      local3_3_m698fda989c0e8b82.defaultCellSetting().alignVerticallyMiddle();
      local3_3_m698fda989c0e8b82.addChild(SpacerElement.width(90));
      local3_3_m698fda989c0e8b82.addChild(ImageWidget.texture(128, 34, LOGO_LOCATION, 128, 64), LayoutSettings::alignHorizontallyCenter);
      local3_3_m698fda989c0e8b82.addChild(new FrameLayout(90, 44)).addChild(local2_2_m698fda989c0e8b82, LayoutSettings::alignHorizontallyRight);
      return local3_3_m698fda989c0e8b82;
   }

   private boolean shouldLeaveButtonBeActive(RealmsServer arg0_m0174bc2adb682f1c) {
      return !isSelfOwnedServer(arg0_m0174bc2adb682f1c);
   }

   private void debugRefreshDataFetchers() {
      for (DataFetcher.Task<?> local2_2_m73bb9217b066b711 : this.minecraft.realmsDataFetcher().getTasks()) {
         local2_2_m73bb9217b066b711.reset();
      }
   }

   public void resetScreen() {
      this.realmSelectionList.setSelected((RealmsMainScreen.Entry)null);
      refreshServerList();
   }

   public static void play(@Nullable RealmsServer arg0_m9a4b7155b72af66e, Screen arg1_m9a4b7155b72af66e) {
      play(arg0_m9a4b7155b72af66e, arg1_m9a4b7155b72af66e, false);
   }

   void markNotificationsAsSeen(Collection<RealmsNotification> arg0_m705f222aa00c5664) {
      List<UUID> local2_1_m705f222aa00c5664 = new ArrayList<>(arg0_m705f222aa00c5664.size());

      for (RealmsNotification local4_3_m705f222aa00c5664 : arg0_m705f222aa00c5664) {
         if (!local4_3_m705f222aa00c5664.seen() && !this.handledSeenNotifications.contains(local4_3_m705f222aa00c5664.uuid())) {
            local2_1_m705f222aa00c5664.add(local4_3_m705f222aa00c5664.uuid());
         }
      }

      if (!local2_1_m705f222aa00c5664.isEmpty()) {
         callRealmsClient(arg1_m65ccca627300fa06 -> {
            arg1_m65ccca627300fa06.notificationsSeen(local2_1_m705f222aa00c5664);
            return null;
         }, arg1_m079871b2bfa74e52 -> this.handledSeenNotifications.addAll(local2_1_m705f222aa00c5664));
      }
   }

   private void leaveServer(final RealmsServer arg0_mbc2dbe622a176552) {
      (new Thread("Realms-leave-server") {
            @Override
            public void run() {
               try {
                  RealmsClient local1_1_mdb76c3419c215080 = RealmsClient.create();
                  local1_1_mdb76c3419c215080.uninviteMyselfFrom(arg0_mbc2dbe622a176552.id);
                  RealmsMainScreen.this.minecraft.execute(RealmsMainScreen::refreshServerList);
               } catch (RealmsServiceException local1_4_mdb76c3419c215080) {
                  RealmsMainScreen.LOGGER.error("Couldn't configure world", local1_4_mdb76c3419c215080);
                  RealmsMainScreen.this.minecraft
                     .execute(() -> RealmsMainScreen.this.minecraft.setScreen(new RealmsGenericErrorScreen(local1_4_mdb76c3419c215080, RealmsMainScreen.this)));
               }
            }
         })
         .start();
      this.minecraft.setScreen(this);
   }

   private DataFetcher.Subscription initDataFetcher(RealmsDataFetcher arg0_m4695b3447e7b4dfc) {
      DataFetcher.Subscription local2_1_m4695b3447e7b4dfc = arg0_m4695b3447e7b4dfc.dataFetcher.createSubscription();
      local2_1_m4695b3447e7b4dfc.subscribe(arg0_m4695b3447e7b4dfc.task, arg0_m13264af918531783 -> {
         this.serverList.updateServersList(arg0_m13264af918531783.serverList());
         this.availableSnapshotServers = arg0_m13264af918531783.availableSnapshotServers();
         this.refreshListAndLayout();
         boolean local2_1_m13264af918531783 = false;

         for (RealmsServer local4_3_m13264af918531783 : this.serverList) {
            if (this.isSelfOwnedNonExpiredServer(local4_3_m13264af918531783)) {
               local2_1_m13264af918531783 = true;
            }
         }

         if (!regionsPinged && local2_1_m13264af918531783) {
            regionsPinged = true;
            this.pingRegions();
         }
      });
      callRealmsClient(RealmsClient::getNotifications, arg0_m15a62f58d24dc248 -> {
         this.list.clear();
         this.list.addAll(arg0_m15a62f58d24dc248);

         for (RealmsNotification local3_2_m15a62f58d24dc248 : arg0_m15a62f58d24dc248) {
            if (local3_2_m15a62f58d24dc248 instanceof RealmsNotification.InfoPopup local4_3_m15a62f58d24dc248) {
               PopupScreen local5_4_m15a62f58d24dc248 = local4_3_m15a62f58d24dc248.buildScreen(this, this::dismissNotification);
               if (local5_4_m15a62f58d24dc248 != null) {
                  this.minecraft.setScreen(local5_4_m15a62f58d24dc248);
                  this.markNotificationsAsSeen(List.of(local3_2_m15a62f58d24dc248));
                  break;
               }
            }
         }

         if (!this.list.isEmpty() && this.activeLayoutState != RealmsMainScreen.LayoutState.LOADING) {
            this.refreshListAndLayout();
         }
      });
      local2_1_m4695b3447e7b4dfc.subscribe(arg0_m4695b3447e7b4dfc.pendingInvitesTask, arg0_ma21d3a783233184c -> {
         this.pendingInvitesButton.setNotificationCount(arg0_ma21d3a783233184c);
         this.pendingInvitesButton.setTooltip(arg0_ma21d3a783233184c == 0 ? Tooltip.create(NO_PENDING_INVITES) : Tooltip.create(PENDING_INVITES));
         if (arg0_ma21d3a783233184c > 0 && this.inviteNarrationLimiter.tryAcquire(1)) {
            this.minecraft.getNarrator().sayNow(Component.translatable("mco.configure.world.invite.narration", arg0_ma21d3a783233184c));
         }
      });
      local2_1_m4695b3447e7b4dfc.subscribe(arg0_m4695b3447e7b4dfc.trialAvailabilityTask, arg0_m5b6f45e609026d52 -> this.trialsAvailable = arg0_m5b6f45e609026d52);
      local2_1_m4695b3447e7b4dfc.subscribe(arg0_m4695b3447e7b4dfc.onlinePlayersTask, arg0_m819412034a17a0a8 -> this.onlinePlayersPerRealm = arg0_m819412034a17a0a8);
      local2_1_m4695b3447e7b4dfc.subscribe(arg0_m4695b3447e7b4dfc.newsTask, arg1_m7b8eb63c115f6ff2 -> {
         arg0_m4695b3447e7b4dfc.newsManager.updateUnreadNews(arg1_m7b8eb63c115f6ff2);
         this.newsLink = arg0_m4695b3447e7b4dfc.newsManager.newsLink();
         this.newsButton.setNotificationCount(arg0_m4695b3447e7b4dfc.newsManager.hasUnreadNews() ? Integer.MAX_VALUE : 0);
      });
      return local2_1_m4695b3447e7b4dfc;
   }

   @OnlyIn(Dist.CLIENT)
   class AvailableSnapshotEntry extends RealmsMainScreen.Entry {
      private static final Component START_SNAPSHOT_REALM = Component.translatable("mco.snapshot.start");
      private static final int TEXT_PADDING = 5;
      private final WidgetTooltipHolder tooltip = new WidgetTooltipHolder();
      private final RealmsServer parent;

      @Override
      public boolean keyPressed(int arg0_md8135908deb7da5f, int arg1_md8135908deb7da5f, int arg2_md8135908deb7da5f) {
         if (CommonInputs.selected(arg0_md8135908deb7da5f)) {
            this.addSnapshotRealm();
            return false;
         } else {
            return super.keyPressed(arg0_md8135908deb7da5f, arg1_md8135908deb7da5f, arg2_md8135908deb7da5f);
         }
      }

      @Override
      public boolean mouseClicked(double arg0_m0c6765c6141c67b2, double arg1_m0c6765c6141c67b2, int arg2_m0c6765c6141c67b2) {
         this.addSnapshotRealm();
         return true;
      }

      public AvailableSnapshotEntry(RealmsServer arg1_m50936e8f5ac0078c) {
         this.parent = arg1_m50936e8f5ac0078c;
         this.tooltip.set(Tooltip.create(Component.translatable("mco.snapshot.tooltip")));
      }

      private void addSnapshotRealm() {
         RealmsMainScreen.this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
         RealmsMainScreen.this.minecraft
            .setScreen(
               new PopupScreen.Builder(RealmsMainScreen.this, Component.translatable("mco.snapshot.createSnapshotPopup.title"))
                  .setMessage(Component.translatable("mco.snapshot.createSnapshotPopup.text"))
                  .addButton(
                     Component.translatable("mco.selectServer.create"),
                     arg0_m38637a5df14e43c4 -> RealmsMainScreen.this.minecraft.setScreen(new com.mojang.realmsclient.gui.screens.RealmsCreateRealmScreen(RealmsMainScreen.this, this.parent, true))
                  )
                  .addButton(CommonComponents.GUI_CANCEL, PopupScreen::onClose)
                  .build()
            );
      }

      @Override
      public Component getNarration() {
         return Component.translatable(
            "gui.narrate.button",
            CommonComponents.joinForNarration(
               START_SNAPSHOT_REALM, Component.translatable("mco.snapshot.description", Objects.requireNonNullElse(this.parent.name, "unknown server"))
            )
         );
      }

      @Override
      public void render(
         GuiGraphics arg0_m8c4378e95ad5842f,
         int arg1_m8c4378e95ad5842f,
         int arg2_m8c4378e95ad5842f,
         int arg3_m8c4378e95ad5842f,
         int arg4_m8c4378e95ad5842f,
         int arg5_m8c4378e95ad5842f,
         int arg6_m8c4378e95ad5842f,
         int arg7_m8c4378e95ad5842f,
         boolean arg8_m8c4378e95ad5842f,
         float arg9_m8c4378e95ad5842f
      ) {
         arg0_m8c4378e95ad5842f.blitSprite(
            RenderType::guiTextured,
            RealmsMainScreen.NEW_REALM_SPRITE,
            arg3_m8c4378e95ad5842f - 5,
            arg2_m8c4378e95ad5842f + arg5_m8c4378e95ad5842f / 2 - 10,
            40,
            20
         );
         int local11_1_m8c4378e95ad5842f = arg2_m8c4378e95ad5842f + arg5_m8c4378e95ad5842f / 2 - 4;
         arg0_m8c4378e95ad5842f.drawString(
            RealmsMainScreen.this.font, START_SNAPSHOT_REALM, arg3_m8c4378e95ad5842f + 40 - 2, local11_1_m8c4378e95ad5842f - 5, 8388479
         );
         arg0_m8c4378e95ad5842f.drawString(
            RealmsMainScreen.this.font,
            Component.translatable("mco.snapshot.description", Objects.requireNonNullElse(this.parent.name, "unknown server")),
            arg3_m8c4378e95ad5842f + 40 - 2,
            local11_1_m8c4378e95ad5842f + 5,
            -8355712
         );
         this.tooltip
            .refreshTooltipForNextRenderPass(
               arg8_m8c4378e95ad5842f,
               this.isFocused(),
               new ScreenRectangle(arg3_m8c4378e95ad5842f, arg2_m8c4378e95ad5842f, arg4_m8c4378e95ad5842f, arg5_m8c4378e95ad5842f)
            );
      }
   }

   @OnlyIn(Dist.CLIENT)
   class ButtonEntry extends RealmsMainScreen.Entry {
      private final Button button;

      @Override
      public Component getNarration() {
         return this.button.getMessage();
      }

      @Override
      public boolean keyPressed(int arg0_m352df8907ffaf9f8, int arg1_m352df8907ffaf9f8, int arg2_m352df8907ffaf9f8) {
         return this.button.keyPressed(arg0_m352df8907ffaf9f8, arg1_m352df8907ffaf9f8, arg2_m352df8907ffaf9f8)
            ? true
            : super.keyPressed(arg0_m352df8907ffaf9f8, arg1_m352df8907ffaf9f8, arg2_m352df8907ffaf9f8);
      }

      @Override
      public void setFocused(boolean arg0_m4e81e5fb3302afb7) {
         super.setFocused(arg0_m4e81e5fb3302afb7);
         this.button.setFocused(arg0_m4e81e5fb3302afb7);
      }

      @Override
      public void render(
         GuiGraphics arg0_m772cb8ebdb9e5dbc,
         int arg1_m772cb8ebdb9e5dbc,
         int arg2_m772cb8ebdb9e5dbc,
         int arg3_m772cb8ebdb9e5dbc,
         int arg4_m772cb8ebdb9e5dbc,
         int arg5_m772cb8ebdb9e5dbc,
         int arg6_m772cb8ebdb9e5dbc,
         int arg7_m772cb8ebdb9e5dbc,
         boolean arg8_m772cb8ebdb9e5dbc,
         float arg9_m772cb8ebdb9e5dbc
      ) {
         this.button.setPosition(RealmsMainScreen.this.width / 2 - 75, arg2_m772cb8ebdb9e5dbc + 4);
         this.button.render(arg0_m772cb8ebdb9e5dbc, arg6_m772cb8ebdb9e5dbc, arg7_m772cb8ebdb9e5dbc, arg9_m772cb8ebdb9e5dbc);
      }

      public ButtonEntry(Button arg1_mef538a2a564ca2be) {
         this.button = arg1_mef538a2a564ca2be;
      }

      @Override
      public boolean mouseClicked(double arg0_m5e1dd3988de061c5, double arg1_m5e1dd3988de061c5, int arg2_m5e1dd3988de061c5) {
         this.button.mouseClicked(arg0_m5e1dd3988de061c5, arg1_m5e1dd3988de061c5, arg2_m5e1dd3988de061c5);
         return super.mouseClicked(arg0_m5e1dd3988de061c5, arg1_m5e1dd3988de061c5, arg2_m5e1dd3988de061c5);
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class CrossButton extends ImageButton {
      private static final WidgetSprites SPRITES = new WidgetSprites(
         ResourceLocation.withDefaultNamespace("widget/cross_button"), ResourceLocation.withDefaultNamespace("widget/cross_button_highlighted")
      );

      protected CrossButton(Button.OnPress arg0_m0ee4375594ccb104, Component arg1_m0ee4375594ccb104) {
         super(0, 0, 14, 14, SPRITES, arg0_m0ee4375594ccb104);
         this.setTooltip(Tooltip.create(arg1_m0ee4375594ccb104));
      }
   }

   @OnlyIn(Dist.CLIENT)
   class EmptyEntry extends RealmsMainScreen.Entry {
      @Override
      public void render(
         GuiGraphics arg0_m74f0e6db150ba569,
         int arg1_m74f0e6db150ba569,
         int arg2_m74f0e6db150ba569,
         int arg3_m74f0e6db150ba569,
         int arg4_m74f0e6db150ba569,
         int arg5_m74f0e6db150ba569,
         int arg6_m74f0e6db150ba569,
         int arg7_m74f0e6db150ba569,
         boolean arg8_m74f0e6db150ba569,
         float arg9_m74f0e6db150ba569
      ) {
      }

      @Override
      public Component getNarration() {
         return Component.empty();
      }
   }

   @OnlyIn(Dist.CLIENT)
   abstract class Entry extends ObjectSelectionList.Entry<RealmsMainScreen.Entry> {
      protected static final int STATUS_LIGHT_WIDTH = 10;
      private static final int STATUS_LIGHT_HEIGHT = 28;
      protected static final int PADDING_X = 7;
      protected static final int PADDING_Y = 2;

      protected int firstLineY(int arg0_m9985c8bde2f2cfad) {
         return arg0_m9985c8bde2f2cfad + 1;
      }

      protected int gameModeTextX(int arg0_mc444f6327bfe48b4, int arg1_mc444f6327bfe48b4, Component arg2_mc444f6327bfe48b4) {
         return arg0_mc444f6327bfe48b4 + arg1_mc444f6327bfe48b4 - RealmsMainScreen.this.font.width(arg2_mc444f6327bfe48b4) - 20;
      }

      protected int lineHeight() {
         return 11;
      }

      protected void renderClampedString(
         GuiGraphics arg0_md9c616b3e8aa1dc2,
         @Nullable String arg1_md9c616b3e8aa1dc2,
         int arg2_md9c616b3e8aa1dc2,
         int arg3_md9c616b3e8aa1dc2,
         int arg4_md9c616b3e8aa1dc2,
         int arg5_md9c616b3e8aa1dc2
      ) {
         if (arg1_md9c616b3e8aa1dc2 != null) {
            int local7_1_md9c616b3e8aa1dc2 = arg4_md9c616b3e8aa1dc2 - arg2_md9c616b3e8aa1dc2;
            if (RealmsMainScreen.this.font.width(arg1_md9c616b3e8aa1dc2) > local7_1_md9c616b3e8aa1dc2) {
               String local8_2_md9c616b3e8aa1dc2 = RealmsMainScreen.this.font
                  .plainSubstrByWidth(arg1_md9c616b3e8aa1dc2, local7_1_md9c616b3e8aa1dc2 - RealmsMainScreen.this.font.width("... "));
               arg0_md9c616b3e8aa1dc2.drawString(
                  RealmsMainScreen.this.font, local8_2_md9c616b3e8aa1dc2 + "...", arg2_md9c616b3e8aa1dc2, arg3_md9c616b3e8aa1dc2, arg5_md9c616b3e8aa1dc2
               );
            } else {
               arg0_md9c616b3e8aa1dc2.drawString(
                  RealmsMainScreen.this.font, arg1_md9c616b3e8aa1dc2, arg2_md9c616b3e8aa1dc2, arg3_md9c616b3e8aa1dc2, arg5_md9c616b3e8aa1dc2
               );
            }
         }
      }

      private void drawRealmStatus(
         GuiGraphics arg0_m13d283d866942a3b,
         int arg1_m13d283d866942a3b,
         int arg2_m13d283d866942a3b,
         int arg3_m13d283d866942a3b,
         int arg4_m13d283d866942a3b,
         ResourceLocation arg5_m13d283d866942a3b,
         Supplier<Component> arg6_m13d283d866942a3b
      ) {
         arg0_m13d283d866942a3b.blitSprite(RenderType::guiTextured, arg5_m13d283d866942a3b, arg1_m13d283d866942a3b, arg2_m13d283d866942a3b, 10, 28);
         if (RealmsMainScreen.this.realmSelectionList.isMouseOver(arg3_m13d283d866942a3b, arg4_m13d283d866942a3b)
            && arg3_m13d283d866942a3b >= arg1_m13d283d866942a3b
            && arg3_m13d283d866942a3b <= arg1_m13d283d866942a3b + 10
            && arg4_m13d283d866942a3b >= arg2_m13d283d866942a3b
            && arg4_m13d283d866942a3b <= arg2_m13d283d866942a3b + 28) {
            RealmsMainScreen.this.setTooltipForNextRenderPass(arg6_m13d283d866942a3b.get());
         }
      }

      protected int renderGameMode(
         RealmsServer arg0_m6e58c013910cbee6,
         GuiGraphics arg1_m6e58c013910cbee6,
         int arg2_m6e58c013910cbee6,
         int arg3_m6e58c013910cbee6,
         int arg4_m6e58c013910cbee6
      ) {
         boolean local6_1_m6e58c013910cbee6 = arg0_m6e58c013910cbee6.isHardcore;
         int local7_2_m6e58c013910cbee6 = arg0_m6e58c013910cbee6.gameMode;
         int local8_3_m6e58c013910cbee6 = arg2_m6e58c013910cbee6;
         if (GameType.isValidId(local7_2_m6e58c013910cbee6)) {
            Component local9_4_m6e58c013910cbee6 = RealmsMainScreen.getGameModeComponent(local7_2_m6e58c013910cbee6, local6_1_m6e58c013910cbee6);
            local8_3_m6e58c013910cbee6 = this.gameModeTextX(arg2_m6e58c013910cbee6, arg3_m6e58c013910cbee6, local9_4_m6e58c013910cbee6);
            arg1_m6e58c013910cbee6.drawString(
               RealmsMainScreen.this.font, local9_4_m6e58c013910cbee6, local8_3_m6e58c013910cbee6, this.secondLineY(arg4_m6e58c013910cbee6), -8355712
            );
         }

         if (local6_1_m6e58c013910cbee6) {
            local8_3_m6e58c013910cbee6 -= 10;
            arg1_m6e58c013910cbee6.blitSprite(
               RenderType::guiTextured, RealmsMainScreen.HARDCORE_MODE_SPRITE, local8_3_m6e58c013910cbee6, this.secondLineY(arg4_m6e58c013910cbee6), 8, 8
            );
         }

         return local8_3_m6e58c013910cbee6;
      }

      protected void renderThirdLine(
         GuiGraphics arg0_m9d9ff30e83b5fbfe, int arg1_m9d9ff30e83b5fbfe, int arg2_m9d9ff30e83b5fbfe, RealmsServer arg3_m9d9ff30e83b5fbfe
      ) {
         int local5_1_m9d9ff30e83b5fbfe = this.textX(arg2_m9d9ff30e83b5fbfe);
         int local6_2_m9d9ff30e83b5fbfe = this.firstLineY(arg1_m9d9ff30e83b5fbfe);
         int local7_3_m9d9ff30e83b5fbfe = this.thirdLineY(local6_2_m9d9ff30e83b5fbfe);
         if (!RealmsMainScreen.isSelfOwnedServer(arg3_m9d9ff30e83b5fbfe)) {
            arg0_m9d9ff30e83b5fbfe.drawString(
               RealmsMainScreen.this.font, arg3_m9d9ff30e83b5fbfe.owner, local5_1_m9d9ff30e83b5fbfe, this.thirdLineY(local6_2_m9d9ff30e83b5fbfe), -8355712
            );
         } else if (arg3_m9d9ff30e83b5fbfe.expired) {
            Component local8_7_m9d9ff30e83b5fbfe = arg3_m9d9ff30e83b5fbfe.expiredTrial
               ? RealmsMainScreen.TRIAL_EXPIRED_TEXT
               : RealmsMainScreen.SUBSCRIPTION_EXPIRED_TEXT;
            arg0_m9d9ff30e83b5fbfe.drawString(
               RealmsMainScreen.this.font, local8_7_m9d9ff30e83b5fbfe, local5_1_m9d9ff30e83b5fbfe, local7_3_m9d9ff30e83b5fbfe, -2142128
            );
         }
      }

      protected int versionTextX(int arg0_m11637b991b9f8b34, int arg1_m11637b991b9f8b34, Component arg2_m11637b991b9f8b34) {
         return arg0_m11637b991b9f8b34 + arg1_m11637b991b9f8b34 - RealmsMainScreen.this.font.width(arg2_m11637b991b9f8b34) - 20;
      }

      protected int textX(int arg0_mac4092db1efd74af) {
         return arg0_mac4092db1efd74af + 36 + 2;
      }

      protected void renderStatusLights(
         RealmsServer arg0_mb427873f6870c83f,
         GuiGraphics arg1_mb427873f6870c83f,
         int arg2_mb427873f6870c83f,
         int arg3_mb427873f6870c83f,
         int arg4_mb427873f6870c83f,
         int arg5_mb427873f6870c83f
      ) {
         int local7_1_mb427873f6870c83f = arg2_mb427873f6870c83f - 10 - 7;
         int local8_2_mb427873f6870c83f = arg3_mb427873f6870c83f + 2;
         if (arg0_mb427873f6870c83f.expired) {
            this.drawRealmStatus(
               arg1_mb427873f6870c83f,
               local7_1_mb427873f6870c83f,
               local8_2_mb427873f6870c83f,
               arg4_mb427873f6870c83f,
               arg5_mb427873f6870c83f,
               RealmsMainScreen.EXPIRED_SPRITE,
               () -> RealmsMainScreen.SERVER_EXPIRED_TOOLTIP
            );
         } else if (arg0_mb427873f6870c83f.state == RealmsServer.State.CLOSED) {
            this.drawRealmStatus(
               arg1_mb427873f6870c83f,
               local7_1_mb427873f6870c83f,
               local8_2_mb427873f6870c83f,
               arg4_mb427873f6870c83f,
               arg5_mb427873f6870c83f,
               RealmsMainScreen.CLOSED_SPRITE,
               () -> RealmsMainScreen.SERVER_CLOSED_TOOLTIP
            );
         } else if (RealmsMainScreen.isSelfOwnedServer(arg0_mb427873f6870c83f) && arg0_mb427873f6870c83f.daysLeft < 7) {
            this.drawRealmStatus(
               arg1_mb427873f6870c83f,
               local7_1_mb427873f6870c83f,
               local8_2_mb427873f6870c83f,
               arg4_mb427873f6870c83f,
               arg5_mb427873f6870c83f,
               RealmsMainScreen.EXPIRES_SOON_SPRITE,
               () -> {
                  if (arg0_mb427873f6870c83f.daysLeft <= 0) {
                     return RealmsMainScreen.SERVER_EXPIRES_SOON_TOOLTIP;
                  } else {
                     return arg0_mb427873f6870c83f.daysLeft == 1
                        ? RealmsMainScreen.SERVER_EXPIRES_IN_DAY_TOOLTIP
                        : Component.translatable("mco.selectServer.expires.days", arg0_mb427873f6870c83f.daysLeft);
                  }
               }
            );
         } else if (arg0_mb427873f6870c83f.state == RealmsServer.State.OPEN) {
            this.drawRealmStatus(
               arg1_mb427873f6870c83f,
               local7_1_mb427873f6870c83f,
               local8_2_mb427873f6870c83f,
               arg4_mb427873f6870c83f,
               arg5_mb427873f6870c83f,
               RealmsMainScreen.OPEN_SPRITE,
               () -> RealmsMainScreen.SERVER_OPEN_TOOLTIP
            );
         }
      }

      protected int thirdLineY(int arg0_m907f89cef457f86d) {
         return arg0_m907f89cef457f86d + this.lineHeight() * 2;
      }

      protected int secondLineY(int arg0_m3bef7fca962ae713) {
         return arg0_m3bef7fca962ae713 + this.lineHeight();
      }
   }

   @OnlyIn(Dist.CLIENT)
   enum LayoutState {
      LOADING,
      NO_REALMS,
      LIST;
   }

   @OnlyIn(Dist.CLIENT)
   static class NotificationButton extends SpriteIconButton.CenteredIcon {
      private static final ResourceLocation[] NOTIFICATION_ICONS = new ResourceLocation[]{
         ResourceLocation.withDefaultNamespace("notification/1"),
         ResourceLocation.withDefaultNamespace("notification/2"),
         ResourceLocation.withDefaultNamespace("notification/3"),
         ResourceLocation.withDefaultNamespace("notification/4"),
         ResourceLocation.withDefaultNamespace("notification/5"),
         ResourceLocation.withDefaultNamespace("notification/more")
      };
      private static final int UNKNOWN_COUNT = Integer.MAX_VALUE;
      private static final int SIZE = 20;
      private static final int SPRITE_SIZE = 14;
      private int notificationCount;

      public void setNotificationCount(int arg0_m0e1a33f14b643edb) {
         this.notificationCount = arg0_m0e1a33f14b643edb;
      }

      @Override
      public void renderWidget(GuiGraphics arg0_m354df989a675180c, int arg1_m354df989a675180c, int arg2_m354df989a675180c, float arg3_m354df989a675180c) {
         super.renderWidget(arg0_m354df989a675180c, arg1_m354df989a675180c, arg2_m354df989a675180c, arg3_m354df989a675180c);
         if (this.active && this.notificationCount != 0) {
            this.drawNotificationCounter(arg0_m354df989a675180c);
         }
      }

      public NotificationButton(Component arg0_mf245a2ce19fb18f4, ResourceLocation arg1_mf245a2ce19fb18f4, Button.OnPress arg2_mf245a2ce19fb18f4) {
         super(20, 20, arg0_mf245a2ce19fb18f4, 14, 14, arg1_mf245a2ce19fb18f4, arg2_mf245a2ce19fb18f4, null);
      }

      int notificationCount() {
         return this.notificationCount;
      }

      private void drawNotificationCounter(GuiGraphics arg0_m33b0abb3ec468850) {
         arg0_m33b0abb3ec468850.blitSprite(
            RenderType::guiTextured, NOTIFICATION_ICONS[Math.min(this.notificationCount, 6) - 1], this.getX() + this.getWidth() - 5, this.getY() - 3, 8, 8
         );
      }
   }

   @OnlyIn(Dist.CLIENT)
   class NotificationMessageEntry extends RealmsMainScreen.Entry {
      private static final int SIDE_MARGINS = 40;
      private static final int OUTLINE_COLOR = -12303292;
      private final Component text;
      private final int frameItemHeight;
      private final List<AbstractWidget> children = new ArrayList<>();
      @Nullable
      private final RealmsMainScreen.CrossButton dismissButton;
      private final MultiLineTextWidget textWidget;
      private final GridLayout gridLayout;
      private final FrameLayout textFrame;
      private int lastEntryWidth = -1;

      @Override
      public Component getNarration() {
         return this.text;
      }

      private void updateEntryWidth(int arg0_md4b6814e5224da68) {
         if (this.lastEntryWidth != arg0_md4b6814e5224da68) {
            this.refreshLayout(arg0_md4b6814e5224da68);
            this.lastEntryWidth = arg0_md4b6814e5224da68;
         }
      }

      @Override
      public void render(
         GuiGraphics arg0_m3273501396ce2b2a,
         int arg1_m3273501396ce2b2a,
         int arg2_m3273501396ce2b2a,
         int arg3_m3273501396ce2b2a,
         int arg4_m3273501396ce2b2a,
         int arg5_m3273501396ce2b2a,
         int arg6_m3273501396ce2b2a,
         int arg7_m3273501396ce2b2a,
         boolean arg8_m3273501396ce2b2a,
         float arg9_m3273501396ce2b2a
      ) {
         this.gridLayout.setPosition(arg3_m3273501396ce2b2a, arg2_m3273501396ce2b2a);
         this.updateEntryWidth(arg4_m3273501396ce2b2a - 4);
         this.children
            .forEach(
               arg4_m62e3d8a95d176275 -> arg4_m62e3d8a95d176275.render(
                  arg0_m3273501396ce2b2a, arg6_m3273501396ce2b2a, arg7_m3273501396ce2b2a, arg9_m3273501396ce2b2a
               )
            );
      }

      @Override
      public void renderBack(
         GuiGraphics arg0_mb36e4962a6af1237,
         int arg1_mb36e4962a6af1237,
         int arg2_mb36e4962a6af1237,
         int arg3_mb36e4962a6af1237,
         int arg4_mb36e4962a6af1237,
         int arg5_mb36e4962a6af1237,
         int arg6_mb36e4962a6af1237,
         int arg7_mb36e4962a6af1237,
         boolean arg8_mb36e4962a6af1237,
         float arg9_mb36e4962a6af1237
      ) {
         super.renderBack(
            arg0_mb36e4962a6af1237,
            arg1_mb36e4962a6af1237,
            arg2_mb36e4962a6af1237,
            arg3_mb36e4962a6af1237,
            arg4_mb36e4962a6af1237,
            arg5_mb36e4962a6af1237,
            arg6_mb36e4962a6af1237,
            arg7_mb36e4962a6af1237,
            arg8_mb36e4962a6af1237,
            arg9_mb36e4962a6af1237
         );
         arg0_mb36e4962a6af1237.renderOutline(arg3_mb36e4962a6af1237 - 2, arg2_mb36e4962a6af1237 - 2, arg4_mb36e4962a6af1237, 36 * this.frameItemHeight - 2, -12303292);
      }

      @Override
      public boolean keyPressed(int arg0_m316605c6cfeff8bf, int arg1_m316605c6cfeff8bf, int arg2_m316605c6cfeff8bf) {
         return this.dismissButton != null && this.dismissButton.keyPressed(arg0_m316605c6cfeff8bf, arg1_m316605c6cfeff8bf, arg2_m316605c6cfeff8bf)
            ? true
            : super.keyPressed(arg0_m316605c6cfeff8bf, arg1_m316605c6cfeff8bf, arg2_m316605c6cfeff8bf);
      }

      private void refreshLayout(int arg0_mc020d1c80dd0a4eb) {
         int local2_1_mc020d1c80dd0a4eb = arg0_mc020d1c80dd0a4eb - 80;
         this.textFrame.setMinWidth(local2_1_mc020d1c80dd0a4eb);
         this.textWidget.setMaxWidth(local2_1_mc020d1c80dd0a4eb);
         this.gridLayout.arrangeElements();
      }

      public NotificationMessageEntry(Component arg1_mf65995c80667fd1d, int arg2_mf65995c80667fd1d, RealmsNotification arg3_mf65995c80667fd1d) {
         this.text = arg1_mf65995c80667fd1d;
         this.frameItemHeight = arg2_mf65995c80667fd1d;
         this.gridLayout = new GridLayout();
         int local5_1_mf65995c80667fd1d = 7;
         this.gridLayout.addChild(ImageWidget.sprite(20, 20, RealmsMainScreen.INFO_SPRITE), 0, 0, this.gridLayout.newCellSettings().padding(7, 7, 0, 0));
         this.gridLayout.addChild(SpacerElement.width(40), 0, 0);
         this.textFrame = this.gridLayout
            .addChild(new FrameLayout(0, 27 * (arg2_mf65995c80667fd1d - 1)), 0, 1, this.gridLayout.newCellSettings().paddingTop(7));
         this.textWidget = this.textFrame
            .addChild(
               new MultiLineTextWidget(arg1_mf65995c80667fd1d, RealmsMainScreen.this.font).setCentered(true),
               this.textFrame.newChildLayoutSettings().alignHorizontallyCenter().alignVerticallyTop()
            );
         this.gridLayout.addChild(SpacerElement.width(40), 0, 2);
         if (arg3_mf65995c80667fd1d.dismissable()) {
            this.dismissButton = this.gridLayout
               .addChild(
                  new RealmsMainScreen.CrossButton(
                     arg1_m79ddb967b14702f1 -> RealmsMainScreen.this.dismissNotification(arg3_mf65995c80667fd1d.uuid()),
                     Component.translatable("mco.notification.dismiss")
                  ),
                  0,
                  2,
                  this.gridLayout.newCellSettings().alignHorizontallyRight().padding(0, 7, 7, 0)
               );
         } else {
            this.dismissButton = null;
         }

         this.gridLayout.visitWidgets(this.children::add);
      }

      @Override
      public boolean mouseClicked(double arg0_mcb41dda049d09a70, double arg1_mcb41dda049d09a70, int arg2_mcb41dda049d09a70) {
         if (this.dismissButton != null) {
            this.dismissButton.mouseClicked(arg0_mcb41dda049d09a70, arg1_mcb41dda049d09a70, arg2_mcb41dda049d09a70);
         }

         return super.mouseClicked(arg0_mcb41dda049d09a70, arg1_mcb41dda049d09a70, arg2_mcb41dda049d09a70);
      }
   }

   @OnlyIn(Dist.CLIENT)
   class ParentEntry extends RealmsMainScreen.Entry {
      private final RealmsServer server;
      private final WidgetTooltipHolder tooltip = new WidgetTooltipHolder();

      @Override
      public Component getNarration() {
         return Component.literal(Objects.requireNonNullElse(this.server.name, "unknown server"));
      }

      @Override
      public void render(
         GuiGraphics arg0_mf10d3a75bc86251e,
         int arg1_mf10d3a75bc86251e,
         int arg2_mf10d3a75bc86251e,
         int arg3_mf10d3a75bc86251e,
         int arg4_mf10d3a75bc86251e,
         int arg5_mf10d3a75bc86251e,
         int arg6_mf10d3a75bc86251e,
         int arg7_mf10d3a75bc86251e,
         boolean arg8_mf10d3a75bc86251e,
         float arg9_mf10d3a75bc86251e
      ) {
         int local11_1_mf10d3a75bc86251e = this.textX(arg3_mf10d3a75bc86251e);
         int local12_2_mf10d3a75bc86251e = this.firstLineY(arg2_mf10d3a75bc86251e);
         RealmsUtil.renderPlayerFace(arg0_mf10d3a75bc86251e, arg3_mf10d3a75bc86251e, arg2_mf10d3a75bc86251e, 32, this.server.ownerUUID);
         Component local13_3_mf10d3a75bc86251e = RealmsMainScreen.getVersionComponent(this.server.activeVersion, -8355712);
         int local14_4_mf10d3a75bc86251e = this.versionTextX(arg3_mf10d3a75bc86251e, arg4_mf10d3a75bc86251e, local13_3_mf10d3a75bc86251e);
         this.renderClampedString(
            arg0_mf10d3a75bc86251e, this.server.getName(), local11_1_mf10d3a75bc86251e, local12_2_mf10d3a75bc86251e, local14_4_mf10d3a75bc86251e, -8355712
         );
         if (local13_3_mf10d3a75bc86251e != CommonComponents.EMPTY) {
            arg0_mf10d3a75bc86251e.drawString(
               RealmsMainScreen.this.font, local13_3_mf10d3a75bc86251e, local14_4_mf10d3a75bc86251e, local12_2_mf10d3a75bc86251e, -8355712
            );
         }

         int local15_6_mf10d3a75bc86251e = arg3_mf10d3a75bc86251e;
         if (!this.server.isMinigameActive()) {
            local15_6_mf10d3a75bc86251e = this.renderGameMode(
               this.server, arg0_mf10d3a75bc86251e, arg3_mf10d3a75bc86251e, arg4_mf10d3a75bc86251e, local12_2_mf10d3a75bc86251e
            );
         }

         this.renderClampedString(
            arg0_mf10d3a75bc86251e,
            this.server.getDescription(),
            local11_1_mf10d3a75bc86251e,
            this.secondLineY(local12_2_mf10d3a75bc86251e),
            local15_6_mf10d3a75bc86251e,
            -8355712
         );
         this.renderThirdLine(arg0_mf10d3a75bc86251e, arg2_mf10d3a75bc86251e, arg3_mf10d3a75bc86251e, this.server);
         this.renderStatusLights(
            this.server,
            arg0_mf10d3a75bc86251e,
            arg3_mf10d3a75bc86251e + arg4_mf10d3a75bc86251e,
            arg2_mf10d3a75bc86251e,
            arg6_mf10d3a75bc86251e,
            arg7_mf10d3a75bc86251e
         );
         this.tooltip
            .refreshTooltipForNextRenderPass(
               arg8_mf10d3a75bc86251e,
               this.isFocused(),
               new ScreenRectangle(arg3_mf10d3a75bc86251e, arg2_mf10d3a75bc86251e, arg4_mf10d3a75bc86251e, arg5_mf10d3a75bc86251e)
            );
      }

      public ParentEntry(RealmsServer arg1_m0a5dc4d713060b3f) {
         this.server = arg1_m0a5dc4d713060b3f;
         if (!arg1_m0a5dc4d713060b3f.expired) {
            this.tooltip.set(Tooltip.create(Component.translatable("mco.snapshot.parent.tooltip")));
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   class RealmSelectionList extends ObjectSelectionList<RealmsMainScreen.Entry> {
      void refreshEntries(RealmsMainScreen arg0_m987b9021aa2bc3a3, @Nullable RealmsServer arg1_m987b9021aa2bc3a3) {
         this.clearEntries();

         for (RealmsNotification local4_2_m987b9021aa2bc3a3 : RealmsMainScreen.this.list) {
            if (local4_2_m987b9021aa2bc3a3 instanceof RealmsNotification.VisitUrl local5_3_m987b9021aa2bc3a3) {
               this.addEntriesForNotification(local5_3_m987b9021aa2bc3a3, arg0_m987b9021aa2bc3a3);
               RealmsMainScreen.this.markNotificationsAsSeen(List.of(local4_2_m987b9021aa2bc3a3));
               break;
            }
         }

         this.refreshServerEntries(arg1_m987b9021aa2bc3a3);
      }

      private void addEntriesForNotification(RealmsNotification.VisitUrl arg0_m388c77892117108a, RealmsMainScreen arg1_m388c77892117108a) {
         Component local3_1_m388c77892117108a = arg0_m388c77892117108a.getMessage();
         int local4_2_m388c77892117108a = RealmsMainScreen.this.font.wordWrapHeight(local3_1_m388c77892117108a, 216);
         int local5_3_m388c77892117108a = Mth.positiveCeilDiv(local4_2_m388c77892117108a + 7, 36) - 1;
         this.addEntry(RealmsMainScreen.this.new NotificationMessageEntry(local3_1_m388c77892117108a, local5_3_m388c77892117108a + 2, arg0_m388c77892117108a));

         for (int local6_4_m388c77892117108a = 0; local6_4_m388c77892117108a < local5_3_m388c77892117108a; local6_4_m388c77892117108a++) {
            this.addEntry(RealmsMainScreen.this.new EmptyEntry());
         }

         this.addEntry(RealmsMainScreen.this.new ButtonEntry(arg0_m388c77892117108a.buildOpenLinkButton(arg1_m388c77892117108a)));
      }

      public void setSelected(@Nullable RealmsMainScreen.Entry arg0_m027c8e4adcb55262) {
         super.setSelected(arg0_m027c8e4adcb55262);
         RealmsMainScreen.this.updateButtonStates();
      }

      public RealmSelectionList() {
         super(Minecraft.getInstance(), RealmsMainScreen.this.width, RealmsMainScreen.this.height, 0, 36);
      }

      private void refreshServerEntries(@Nullable RealmsServer arg0_m6675fbebadde7d9e) {
         for (RealmsServer local3_2_m6675fbebadde7d9e : RealmsMainScreen.this.availableSnapshotServers) {
            this.addEntry(RealmsMainScreen.this.new AvailableSnapshotEntry(local3_2_m6675fbebadde7d9e));
         }

         for (RealmsServer local3_6_m6675fbebadde7d9e : RealmsMainScreen.this.serverList) {
            RealmsMainScreen.Entry local4_8_m6675fbebadde7d9e;
            if (RealmsMainScreen.isSnapshot() && !local3_6_m6675fbebadde7d9e.isSnapshotRealm()) {
               if (local3_6_m6675fbebadde7d9e.state == RealmsServer.State.UNINITIALIZED) {
                  continue;
               }

               local4_8_m6675fbebadde7d9e = RealmsMainScreen.this.new ParentEntry(local3_6_m6675fbebadde7d9e);
            } else {
               local4_8_m6675fbebadde7d9e = RealmsMainScreen.this.new ServerEntry(local3_6_m6675fbebadde7d9e);
            }

            this.addEntry(local4_8_m6675fbebadde7d9e);
            if (arg0_m6675fbebadde7d9e != null && arg0_m6675fbebadde7d9e.id == local3_6_m6675fbebadde7d9e.id) {
               this.setSelected(local4_8_m6675fbebadde7d9e);
            }
         }
      }

      @Override
      public int getRowWidth() {
         return 300;
      }
   }

   @OnlyIn(Dist.CLIENT)
   interface RealmsCall<T> {
      T request(RealmsClient var1) throws RealmsServiceException;
   }

   @OnlyIn(Dist.CLIENT)
   class ServerEntry extends RealmsMainScreen.Entry {
      private static final Component ONLINE_PLAYERS_TOOLTIP_HEADER = Component.translatable("mco.onlinePlayers");
      private static final int PLAYERS_ONLINE_SPRITE_SIZE = 9;
      private static final int SKIN_HEAD_LARGE_WIDTH = 36;
      private final RealmsServer serverData;
      private final WidgetTooltipHolder tooltip = new WidgetTooltipHolder();

      private void createUnitializedRealm() {
         RealmsMainScreen.this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
         com.mojang.realmsclient.gui.screens.RealmsCreateRealmScreen local1_1_m940fc8972141c806 = new com.mojang.realmsclient.gui.screens.RealmsCreateRealmScreen(RealmsMainScreen.this, this.serverData, this.serverData.isSnapshotRealm());
         RealmsMainScreen.this.minecraft.setScreen(local1_1_m940fc8972141c806);
      }

      @Override
      public boolean keyPressed(int arg0_m51e1039ff21e11e6, int arg1_m51e1039ff21e11e6, int arg2_m51e1039ff21e11e6) {
         if (CommonInputs.selected(arg0_m51e1039ff21e11e6)) {
            if (this.serverData.state == RealmsServer.State.UNINITIALIZED) {
               this.createUnitializedRealm();
               return true;
            }

            if (RealmsMainScreen.this.shouldPlayButtonBeActive(this.serverData)) {
               this.playRealm();
               return true;
            }
         }

         return super.keyPressed(arg0_m51e1039ff21e11e6, arg1_m51e1039ff21e11e6, arg2_m51e1039ff21e11e6);
      }

      public RealmsServer getServer() {
         return this.serverData;
      }

      private void playRealm() {
         RealmsMainScreen.this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
         RealmsMainScreen.play(this.serverData, RealmsMainScreen.this);
      }

      @Override
      public boolean mouseClicked(double arg0_m3ab977f980bafbd8, double arg1_m3ab977f980bafbd8, int arg2_m3ab977f980bafbd8) {
         if (this.serverData.state == RealmsServer.State.UNINITIALIZED) {
            this.createUnitializedRealm();
         } else if (RealmsMainScreen.this.shouldPlayButtonBeActive(this.serverData)) {
            if (Util.getMillis() - RealmsMainScreen.this.lastClickTime < 250L && this.isFocused()) {
               this.playRealm();
            }

            RealmsMainScreen.this.lastClickTime = Util.getMillis();
         }

         return true;
      }

      @Override
      public void render(
         GuiGraphics arg0_m18d55b023214ba7b,
         int arg1_m18d55b023214ba7b,
         int arg2_m18d55b023214ba7b,
         int arg3_m18d55b023214ba7b,
         int arg4_m18d55b023214ba7b,
         int arg5_m18d55b023214ba7b,
         int arg6_m18d55b023214ba7b,
         int arg7_m18d55b023214ba7b,
         boolean arg8_m18d55b023214ba7b,
         float arg9_m18d55b023214ba7b
      ) {
         if (this.serverData.state == RealmsServer.State.UNINITIALIZED) {
            arg0_m18d55b023214ba7b.blitSprite(
               RenderType::guiTextured,
               RealmsMainScreen.NEW_REALM_SPRITE,
               arg3_m18d55b023214ba7b - 5,
               arg2_m18d55b023214ba7b + arg5_m18d55b023214ba7b / 2 - 10,
               40,
               20
            );
            int local11_1_m18d55b023214ba7b = arg2_m18d55b023214ba7b + arg5_m18d55b023214ba7b / 2 - 4;
            arg0_m18d55b023214ba7b.drawString(
               RealmsMainScreen.this.font, RealmsMainScreen.SERVER_UNITIALIZED_TEXT, arg3_m18d55b023214ba7b + 40 - 2, local11_1_m18d55b023214ba7b, 8388479
            );
         } else {
            this.renderStatusLights(
               this.serverData, arg0_m18d55b023214ba7b, arg3_m18d55b023214ba7b + 36, arg2_m18d55b023214ba7b, arg6_m18d55b023214ba7b, arg7_m18d55b023214ba7b
            );
            RealmsUtil.renderPlayerFace(arg0_m18d55b023214ba7b, arg3_m18d55b023214ba7b, arg2_m18d55b023214ba7b, 32, this.serverData.ownerUUID);
            this.renderFirstLine(arg0_m18d55b023214ba7b, arg2_m18d55b023214ba7b, arg3_m18d55b023214ba7b, arg4_m18d55b023214ba7b);
            this.renderSecondLine(arg0_m18d55b023214ba7b, arg2_m18d55b023214ba7b, arg3_m18d55b023214ba7b, arg4_m18d55b023214ba7b);
            this.renderThirdLine(arg0_m18d55b023214ba7b, arg2_m18d55b023214ba7b, arg3_m18d55b023214ba7b, this.serverData);
            boolean local11_4_m18d55b023214ba7b = this.renderOnlinePlayers(
               arg0_m18d55b023214ba7b,
               arg2_m18d55b023214ba7b,
               arg3_m18d55b023214ba7b,
               arg4_m18d55b023214ba7b,
               arg5_m18d55b023214ba7b,
               arg6_m18d55b023214ba7b,
               arg7_m18d55b023214ba7b
            );
            this.renderStatusLights(
               this.serverData,
               arg0_m18d55b023214ba7b,
               arg3_m18d55b023214ba7b + arg4_m18d55b023214ba7b,
               arg2_m18d55b023214ba7b,
               arg6_m18d55b023214ba7b,
               arg7_m18d55b023214ba7b
            );
            if (!local11_4_m18d55b023214ba7b) {
               this.tooltip
                  .refreshTooltipForNextRenderPass(
                     arg8_m18d55b023214ba7b,
                     this.isFocused(),
                     new ScreenRectangle(arg3_m18d55b023214ba7b, arg2_m18d55b023214ba7b, arg4_m18d55b023214ba7b, arg5_m18d55b023214ba7b)
                  );
            }
         }
      }

      private void renderFirstLine(GuiGraphics arg0_mcc56bac58f1306aa, int arg1_mcc56bac58f1306aa, int arg2_mcc56bac58f1306aa, int arg3_mcc56bac58f1306aa) {
         int local5_1_mcc56bac58f1306aa = this.textX(arg2_mcc56bac58f1306aa);
         int local6_2_mcc56bac58f1306aa = this.firstLineY(arg1_mcc56bac58f1306aa);
         Component local7_3_mcc56bac58f1306aa = RealmsMainScreen.getVersionComponent(this.serverData.activeVersion, this.serverData.isCompatible());
         int local8_4_mcc56bac58f1306aa = this.versionTextX(arg2_mcc56bac58f1306aa, arg3_mcc56bac58f1306aa, local7_3_mcc56bac58f1306aa);
         this.renderClampedString(
            arg0_mcc56bac58f1306aa, this.serverData.getName(), local5_1_mcc56bac58f1306aa, local6_2_mcc56bac58f1306aa, local8_4_mcc56bac58f1306aa, -1
         );
         if (local7_3_mcc56bac58f1306aa != CommonComponents.EMPTY && !this.serverData.isMinigameActive()) {
            arg0_mcc56bac58f1306aa.drawString(
               RealmsMainScreen.this.font, local7_3_mcc56bac58f1306aa, local8_4_mcc56bac58f1306aa, local6_2_mcc56bac58f1306aa, -8355712
            );
         }
      }

      private void renderSecondLine(GuiGraphics arg0_m0a5d594f288f1c2f, int arg1_m0a5d594f288f1c2f, int arg2_m0a5d594f288f1c2f, int arg3_m0a5d594f288f1c2f) {
         int local5_1_m0a5d594f288f1c2f = this.textX(arg2_m0a5d594f288f1c2f);
         int local6_2_m0a5d594f288f1c2f = this.firstLineY(arg1_m0a5d594f288f1c2f);
         int local7_3_m0a5d594f288f1c2f = this.secondLineY(local6_2_m0a5d594f288f1c2f);
         String local8_4_m0a5d594f288f1c2f = this.serverData.getMinigameName();
         boolean local9_5_m0a5d594f288f1c2f = this.serverData.isMinigameActive();
         if (local9_5_m0a5d594f288f1c2f && local8_4_m0a5d594f288f1c2f != null) {
            Component local10_6_m0a5d594f288f1c2f = Component.literal(local8_4_m0a5d594f288f1c2f).withStyle(ChatFormatting.GRAY);
            arg0_m0a5d594f288f1c2f.drawString(
               RealmsMainScreen.this.font,
               Component.translatable("mco.selectServer.minigameName", local10_6_m0a5d594f288f1c2f).withColor(-171),
               local5_1_m0a5d594f288f1c2f,
               local7_3_m0a5d594f288f1c2f,
               -1
            );
         } else {
            int local10_9_m0a5d594f288f1c2f = this.renderGameMode(
               this.serverData, arg0_m0a5d594f288f1c2f, arg2_m0a5d594f288f1c2f, arg3_m0a5d594f288f1c2f, local6_2_m0a5d594f288f1c2f
            );
            this.renderClampedString(
               arg0_m0a5d594f288f1c2f,
               this.serverData.getDescription(),
               local5_1_m0a5d594f288f1c2f,
               this.secondLineY(local6_2_m0a5d594f288f1c2f),
               local10_9_m0a5d594f288f1c2f,
               -8355712
            );
         }
      }

      @Override
      public Component getNarration() {
         return this.serverData.state == RealmsServer.State.UNINITIALIZED
            ? RealmsMainScreen.UNITIALIZED_WORLD_NARRATION
            : Component.translatable("narrator.select", Objects.requireNonNullElse(this.serverData.name, "unknown server"));
      }

      public ServerEntry(RealmsServer arg1_m502cf447fb5d5695) {
         this.serverData = arg1_m502cf447fb5d5695;
         boolean local3_1_m502cf447fb5d5695 = RealmsMainScreen.isSelfOwnedServer(arg1_m502cf447fb5d5695);
         if (RealmsMainScreen.isSnapshot() && local3_1_m502cf447fb5d5695 && arg1_m502cf447fb5d5695.isSnapshotRealm()) {
            this.tooltip.set(Tooltip.create(Component.translatable("mco.snapshot.paired", arg1_m502cf447fb5d5695.parentWorldName)));
         } else if (!local3_1_m502cf447fb5d5695 && arg1_m502cf447fb5d5695.needsDowngrade()) {
            this.tooltip.set(Tooltip.create(Component.translatable("mco.snapshot.friendsRealm.downgrade", arg1_m502cf447fb5d5695.activeVersion)));
         }
      }

      private boolean renderOnlinePlayers(
         GuiGraphics arg0_m4858844dfa96ad78,
         int arg1_m4858844dfa96ad78,
         int arg2_m4858844dfa96ad78,
         int arg3_m4858844dfa96ad78,
         int arg4_m4858844dfa96ad78,
         int arg5_m4858844dfa96ad78,
         int arg6_m4858844dfa96ad78
      ) {
         List<ProfileResult> local8_1_m4858844dfa96ad78 = RealmsMainScreen.this.onlinePlayersPerRealm.getProfileResultsFor(this.serverData.id);
         if (!local8_1_m4858844dfa96ad78.isEmpty()) {
            int local9_2_m4858844dfa96ad78 = arg2_m4858844dfa96ad78 + arg3_m4858844dfa96ad78 - 21;
            int local10_3_m4858844dfa96ad78 = arg1_m4858844dfa96ad78 + arg4_m4858844dfa96ad78 - 9 - 2;
            int local11_4_m4858844dfa96ad78 = local9_2_m4858844dfa96ad78;

            for (int local12_5_m4858844dfa96ad78 = 0; local12_5_m4858844dfa96ad78 < local8_1_m4858844dfa96ad78.size(); local12_5_m4858844dfa96ad78++) {
               local11_4_m4858844dfa96ad78 -= 9 + (local12_5_m4858844dfa96ad78 == 0 ? 0 : 3);
               PlayerFaceRenderer.draw(
                  arg0_m4858844dfa96ad78,
                  Minecraft.getInstance().getSkinManager().getInsecureSkin(local8_1_m4858844dfa96ad78.get(local12_5_m4858844dfa96ad78).profile()),
                  local11_4_m4858844dfa96ad78,
                  local10_3_m4858844dfa96ad78,
                  9
               );
            }

            if (arg5_m4858844dfa96ad78 >= local11_4_m4858844dfa96ad78
               && arg5_m4858844dfa96ad78 <= local9_2_m4858844dfa96ad78
               && arg6_m4858844dfa96ad78 >= local10_3_m4858844dfa96ad78
               && arg6_m4858844dfa96ad78 <= local10_3_m4858844dfa96ad78 + 9) {
               arg0_m4858844dfa96ad78.renderTooltip(
                  RealmsMainScreen.this.font,
                  List.of(ONLINE_PLAYERS_TOOLTIP_HEADER),
                  Optional.of(new ClientActivePlayersTooltip.ActivePlayersTooltip(local8_1_m4858844dfa96ad78)),
                  arg5_m4858844dfa96ad78,
                  arg6_m4858844dfa96ad78
               );
               return true;
            }
         }

         return false;
      }
   }
}
