package britva.client;

import britva.client.api.MinecraftAccess;
import britva.client.bot.BotSessionManager;
import britva.client.command.impl.MacroCommand;
import britva.client.config.ModuleConfigSerializer;
import britva.client.discord.DiscordRichPresence;
import britva.client.event.EventBus;
import britva.client.event.Subscribe;
import britva.client.event.impl.ClientShutdownEvent;
import britva.client.event.impl.EventPacket;
import britva.client.event.impl.KeyboardBindEvent;
import britva.client.event.impl.MouseBindEvent;
import britva.client.event.impl.PlayerUpdateEvent;
import britva.client.event.impl.RenderEvent;
import britva.client.friend.FriendManager;
import britva.client.module.api.Module;
import britva.client.module.api.Modules;
import britva.client.module.api.Setting;
import britva.client.module.impl.player.AutoBuy;
import britva.client.module.impl.player.AutoSetup;
import britva.client.module.impl.utils.Bots;
import britva.client.render.ColorUtils;
import britva.client.screen.autobuy.AutoBuyGui;
import britva.client.screen.basefinder.BaseFinderGui;
import britva.client.screen.equalizer.EqualizerGui;
import britva.client.screen.gui.ClickGui;
import britva.client.screen.loot.LootGui;
import britva.client.setting.KeybindSetting;
import britva.client.ui.notification.NotificationManager;
import britva.client.ui.theme.ThemeManager;
import britva.client.ui.theme.ThemeRenderer;
import britva.client.util.rotation.RotationHandlers;
import britva.client.util.time.Stopwatch;
import britva.client.util.world.ClientWorldUtils;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.Generated;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.network.protocol.game.ClientboundBossEventPacket;
import net.minecraft.world.item.ItemStack;
import ru.dreamix.protection.api.impl.profile.ProfileAPI;
import ru.dreamix.protection.api.impl.profile.objects.RoleObject;
import sg.DiscordPresenceSettingsScreen;
import sg.GeometryDashCoordinator;
import sg.ChatWireChainRenderer;
import sg.ProxyConfigStore;
import sg.AuctionPurchaseTracker;
import sg.DisabledTelegramSender;
import sg.AutoBuyEntryInstances;
import sg.DroneCoordinator;
import sg.OfflineNicknameStore;
import sg.NeuroBoostCoordinator;
import sg.HudEditor;
import sg.AutoBuyConfig;
import sg.InventoryActions;
import sg.AnimeAuraRenderer;
import sg.ContainerItemSearch;
import sg.AutoBuyItemEditor;
import sg.CameraRotationTaskController;
import sg.MemeCardRoulette;
import sg.AutoBuyHistoryOverlay;

public class BritvaClient implements MinecraftAccess {
   private static final BritvaClient INSTANCE = new BritvaClient();
   private final EventBus eventBus = EventBus.getInstance();
   private final Modules modules = Modules.getInstance();
   private ClickGui clickGui;
   private long startupTime;
   private static ThemeRenderer theme;
   DiscordRichPresence discordPresence;
   public static boolean autoResellEnabled = false;
   private FriendManager friendManager;
   public static String username;
   public AutoBuyGui autoBuyGui;
   private RotationHandlers rotationHandlers;
   public static boolean betaAccess;
   public NotificationManager notifications;
   public static boolean р2 = false;
   public static boolean alphaNoticeEnabled = false;
   public boolean privilegedRole = false;
   public String roleName;
   public static boolean renderServicesInitialized = false;
   private boolean storedBooleanValue = true;
   private static final Pattern auctionBuyMarkerPattern = Pattern.compile(BritvaClient.AUCTION_BUY_MARKER_REGEX, 32);
   private static final Pattern auctionPricePattern = Pattern.compile(BritvaClient.AUCTION_PRICE_REGEX, 32);
   Stopwatch updateNoticeTimer = new Stopwatch();
   Stopwatch versionCheckTimer = new Stopwatch();
   volatile String latestVersion = "";
   private boolean versionCheckRunning = false;
   private static final long р3 = 1200000L;
   private static final String DISCORD_URL = "https://discord.gg/britva";
   private static final String SUPPORT_TELEGRAM_URL = "https://t.me/djeremi_black";
   private boolean bugReportNoticeShown;
   private static final String VERSION_ENDPOINT = "https://pastebin.com/raw/uwgLC70t";
   private static final String SOCIAL_LINK_ENDPOINT = "https://pastebin.com/raw/hB2hmsZk";
   private static final long SOCIAL_NOTICE_INTERVAL = 1800000L;
   private static final Pattern HOST_PATTERN = Pattern.compile(BritvaClient.SOCIAL_HOST_REGEX);
   private boolean socialNoticeShown;
   private volatile String socialLink;
   private volatile boolean socialCheckRunning;
   private boolean socialCheckAttempted;
   private final Stopwatch socialCheckTimer = new Stopwatch();
   private static final String CRACKED_PROFILE_DISPLAY_NAME = "cracked by @paznoprads";
   private static final long CRACKED_PROFILE_SUBSCRIPTION_TIME = Long.MAX_VALUE;
   private static final long CRACKED_PROFILE_EXPIRATION_TIME = Long.MAX_VALUE;
   private static final String AUCTION_PRICE_GROUP_SEPARATOR = ",";
   private static final long AUCTION_PRICE_PARSE_FAILURE = Long.MAX_VALUE;
   private static final long AUCTION_PRICE_NUMBER_FAILURE = Long.MAX_VALUE;
   private static final long AUCTION_PRICE_NO_MATCH = Long.MAX_VALUE;
   private static final long BUG_NOTICE_DELAY_MILLIS = 1200000L;
   private static final String BUG_NOTICE_TITLE = "Нашли баг?";
   private static final String BUG_NOTICE_MESSAGE = "Напишите нам в телеграм или в тикеты Discord";
   private static final String BUG_NOTICE_ACTION = "Написать";
   private static final double VERSION_CHECK_DELAY_MILLIS = 590000.0;
   private static final String VERSION_CHECK_THREAD_NAME = "Britva-VersionCheck";
   private static final double UPDATE_NOTICE_DELAY_MILLIS = 600000.0;
   private static final String UPDATE_NOTICE_TITLE = "Вышла новая версия";
   private static final String UPDATE_NOTICE_MESSAGE = "Список изменений есть в телеграм канале";
   private static final String UPDATE_NOTICE_ACTION = "Открыть";
   private static final String VERSION_REQUEST_ENDPOINT = "https://pastebin.com/raw/uwgLC70t";
   private static final String VERSION_REQUEST_USER_AGENT_HEADER = "User-Agent";
   private static final String VERSION_REQUEST_USER_AGENT = "Mozilla/5.0";
   private static final String VERSION_RESPONSE_CHARSET = "UTF-8";
   private static final String SOCIAL_NOTICE_TITLE = "У нас появился TikTok";
   private static final String SOCIAL_NOTICE_MESSAGE = "Там будут сливы обновлений";
   private static final String SOCIAL_NOTICE_ACTION = "Открыть";
   private static final long SOCIAL_CHECK_DELAY_MILLIS = 1800000L;
   private static final String SOCIAL_CHECK_THREAD_NAME = "Britva-TikTokCheck";
   private static final String SOCIAL_REQUEST_ENDPOINT = "https://pastebin.com/raw/hB2hmsZk";
   private static final String SOCIAL_REQUEST_USER_AGENT_HEADER = "User-Agent";
   private static final String SOCIAL_REQUEST_USER_AGENT = "Mozilla/5.0";
   private static final String UNICODE_BOM = "\ufeff";
   private static final String HTTP_PREFIX = "http://";
   private static final String HTTPS_PREFIX = "https://";
   private static final String HOST_DOT = ".";
   private static final String TELEGRAM_MENU_URL = "https://t.me/britvamyst";
   private static final String DISCORD_MENU_URL = "https://discord.gg/britva";
   private static final String DISCORD_BUG_URL = "https://discord.gg/britva";
   private static final String TELEGRAM_BUG_URL = "https://t.me/djeremi_black";
   private static final String AUCTION_BUY_MARKER_REGEX = "literal\\{\\s*➥\\s*Нажмите\\s*\\}.*?literal\\{\\s*купить\\s*\\}";
   private static final String AUCTION_PRICE_REGEX = "Цен[аa]:\\s*\\}\\[style=\\{color=#FFFFE6[^\\]]*?siblings=\\[literal\\{\\s*\\$?\\s*([\\d,]+)\\s*\\}\\[style=\\{color=#00FF00";
   private static final String SOCIAL_HOST_REGEX = "(?i)([a-z0-9-]+\\.)+[a-z]{2,}(/\\S*)?";

   @Generated
   public void setClickGui(ClickGui clickGui) {
      this.clickGui = clickGui;
   }

   public static long parseAuctionPrice(String listingText) {
      if (listingText == null) {
         return CRACKED_PROFILE_SUBSCRIPTION_TIME;
      }

      Matcher buyMarkerMatcher = auctionBuyMarkerPattern.matcher(listingText);
      if (!buyMarkerMatcher.find()) {
         return CRACKED_PROFILE_EXPIRATION_TIME;
      }

      String priceSection = listingText.substring(buyMarkerMatcher.end());
      Matcher priceMatcher = auctionPricePattern.matcher(priceSection);
      if (priceMatcher.find()) {
         String priceDigits = priceMatcher.group(1).replace(AUCTION_PRICE_GROUP_SEPARATOR, "");
         if (priceDigits.isEmpty()) {
            return AUCTION_PRICE_PARSE_FAILURE;
         }

         try {
            return Long.parseLong(priceDigits);
         } catch (NumberFormatException invalidPrice) {
            return AUCTION_PRICE_NUMBER_FAILURE;
         }
      } else {
         return AUCTION_PRICE_NO_MATCH;
      }
   }

   public static boolean isTextInputActive() {
      try {
         if (Bots.isAnyFieldFocused()) {
            return true;
         }

         if (sg.DiscordPresenceSettingsScreen.isEditingText()) {
            return true;
         }

         if (BaseFinderGui.isCurrentInputFocused()) {
            return true;
         }

         if (sg.ContainerItemSearch.isCurrentSearchFocused()) {
            return true;
         }

         if (EqualizerGui.isNameFocused()) {
            return true;
         }

         if (LootGui.isSearchFocused()) {
            return true;
         }

         if (ClickGui.isSearchFocused()) {
            return true;
         }
      } catch (Throwable inputInspectionFailure) {
      }

      return false;
   }

   private void dispatchSettingKeybind(int key) {
      if (!isTextInputActive()) {
         for (Module module : this.modules.getModules()) {
            boolean activeForPrimarySession = module.isActiveForPrimarySession();

            for (Setting<?> setting : module.getSettings()) {
               if (setting instanceof KeybindSetting keybindSetting
                  && (activeForPrimarySession || keybindSetting.getScreenSupplier() != null || keybindSetting.isListening())) {
                  keybindSetting.handleKey(key, Minecraft.getInstance());
               }
            }
         }
      }
   }

   public BritvaClient() {
      ProfileAPI.create(CRACKED_PROFILE_DISPLAY_NAME, 0, RoleObject.ADMIN);
      this.roleName = ProfileAPI.get().getModel().getRole().toString();
      username = ProfileAPI.get().getModel().getName();
      if (ProfileAPI.get().getModel().getRole() != RoleObject.YOUTUBE && ProfileAPI.get().getModel().getRole() != RoleObject.ADMIN) {
         this.privilegedRole = false;
      } else {
         this.privilegedRole = true;
      }

      if (ProfileAPI.get().getModel().getRole() == RoleObject.DEFAULT) {
         betaAccess = false;
      } else {
         betaAccess = true;
      }

      this.modules.registerAdminModules();
      this.autoBuyGui = new AutoBuyGui();
      this.eventBus.register(this);
      if (betaAccess) {
         sg.AuctionPurchaseTracker.currentTracker();
         this.eventBus.register(sg.AutoBuyHistoryOverlay.getInstance());
      }

      this.startupTime = System.currentTimeMillis();
      this.eventBus.register(sg.MemeCardRoulette.INSTANCE);
      this.eventBus.register(sg.AnimeAuraRenderer.INSTANCE);
      this.eventBus.register(sg.DroneCoordinator.INSTANCE);
      this.eventBus.register(sg.NeuroBoostCoordinator.INSTANCE);
      this.eventBus.register(sg.GeometryDashCoordinator.INSTANCE);
      sg.OfflineNicknameStore.getInstance().applySelected();
      this.notifications = new NotificationManager();
      this.eventBus.register(new sg.ChatWireChainRenderer());
      this.eventBus.register(this.notifications);
      this.eventBus.register(sg.HudEditor.getInstance());
      sg.HudEditor.getInstance().reloadLayout();
      sg.DisabledTelegramSender.method_86c70dd314();
      sg.AutoBuyEntryInstances.getInstance().initializeEntries();
      sg.ProxyConfigStore.load();
      ModuleConfigSerializer.getInstance().loadDefault();
      ThemeManager.getInstance().load();
      theme = new ThemeRenderer();
      this.friendManager = new FriendManager();
      this.friendManager.initialize();
      sg.AutoBuyConfig.getInstance().loadDefault();
      this.discordPresence = new DiscordRichPresence();
      this.discordPresence.initialize();
      this.clickGui = new ClickGui();
      this.rotationHandlers = new RotationHandlers();
      sg.AutoBuyConfig.getInstance().loadOptions(AutoBuyGui.getGlobalBindings());
   }

   @Generated
   public EventBus getEventBus() {
      return this.eventBus;
   }

   @Generated
   public void setSocialCheckRunning(boolean socialCheckRunning) {
      this.socialCheckRunning = socialCheckRunning;
   }

   @Subscribe
   public void onMouseBind(MouseBindEvent event) {
      if (!isTextInputActive()) {
         if (event.action != 1 || !AutoBuyGui.triggerGlobalBind(event.key)) {
            this.dispatchModuleKeybind(event.key, event.action);
            if (event.action == 1) {
               this.dispatchSettingKeybind(event.key);
            }
         }
      }
   }

   @Generated
   public boolean isBugReportNoticeShown() {
      return this.bugReportNoticeShown;
   }

   @Generated
   public void setFriendManager(FriendManager friendManager) {
      this.friendManager = friendManager;
   }

   @Generated
   public void setBugReportNoticeShown(boolean bugReportNoticeShown) {
      this.bugReportNoticeShown = bugReportNoticeShown;
   }

   @Generated
   public boolean isVersionCheckRunning() {
      return this.versionCheckRunning;
   }

   @Generated
   public void setSocialNoticeShown(boolean socialNoticeShown) {
      this.socialNoticeShown = socialNoticeShown;
   }

   @Subscribe
   public void onShutdown(ClientShutdownEvent event) {
      sg.HudEditor.getInstance().saveLayoutAndPreferences();
   }

   @Generated
   public Stopwatch getUpdateNoticeTimer() {
      return this.updateNoticeTimer;
   }

   @Generated
   public FriendManager getFriendManager() {
      return this.friendManager;
   }

   private void dispatchModuleKeybind(int key, int action) {
      for (Module module : this.modules.getModules()) {
         if (module.getKeybind() != -1 && module.getKeybind() == key) {
            if (module.isHoldKeybind()) {
               module.setEnabled(action == 1);
            } else if (action == 1) {
               module.toggle();
            }
         }
      }
   }

   @Generated
   public boolean isPrivilegedRole() {
      return this.privilegedRole;
   }

   @Generated
   public String getLatestVersion() {
      return this.latestVersion;
   }

   @Generated
   public Stopwatch getVersionCheckTimer() {
      return this.versionCheckTimer;
   }

   @Generated
   public void setAutoBuyGui(AutoBuyGui autoBuyGui) {
      this.autoBuyGui = autoBuyGui;
   }

   @Generated
   public void setVersionCheckTimer(Stopwatch versionCheckTimer) {
      this.versionCheckTimer = versionCheckTimer;
   }

   @Generated
   public void setStoredBooleanValue(boolean value) {
      this.storedBooleanValue = value;
   }

   @Generated
   public DiscordRichPresence getDiscordPresence() {
      return this.discordPresence;
   }

   public static String fetchLatestVersionOrEmpty() {
      try {
         String versionLine = fetchVersionLine();
         return versionLine == null ? "" : versionLine.trim();
      } catch (Exception versionFailure) {
         return "";
      }
   }

   @Generated
   public boolean isSocialCheckRunning() {
      return this.socialCheckRunning;
   }

   @Generated
   public String getSocialLink() {
      return this.socialLink;
   }

   @Generated
   public NotificationManager getNotifications() {
      return this.notifications;
   }

   @Subscribe
   public void onPlayerUpdate(PlayerUpdateEvent event) {
      if (ChatScreen.tok.hasElapsed(ChatScreen.time, false)) {
         ChatScreen.omagad = false;
      }

      if (!this.bugReportNoticeShown && this.startupTime != 0L && System.currentTimeMillis() - this.startupTime >= BUG_NOTICE_DELAY_MILLIS) {
         this.bugReportNoticeShown = true;
         this.notifications.builder(NotificationManager.NotificationType.INFO, 118, BUG_NOTICE_TITLE).description(BUG_NOTICE_MESSAGE).action(BUG_NOTICE_ACTION, 120, () -> {
            this.openUri(DISCORD_BUG_URL);
            this.openUri(TELEGRAM_BUG_URL);
         }).untilDismissed().show();
      }

      this.updateSocialNotice();
      if (this.versionCheckTimer.hasElapsed(VERSION_CHECK_DELAY_MILLIS, true) && !this.versionCheckRunning) {
         this.versionCheckRunning = true;
         Thread versionCheckThread = new Thread(() -> {
            this.latestVersion = fetchLatestVersionOrEmpty();
            this.versionCheckRunning = false;
         }, VERSION_CHECK_THREAD_NAME);
         versionCheckThread.setDaemon(true);
         versionCheckThread.start();
      }

      if (this.updateNoticeTimer.hasElapsed(UPDATE_NOTICE_DELAY_MILLIS, true) && !this.getClientVersion().contains(this.latestVersion)) {
         getInstance().notifications.builder(NotificationManager.NotificationType.INFO, 89, UPDATE_NOTICE_TITLE).description(UPDATE_NOTICE_MESSAGE).action(UPDATE_NOTICE_ACTION, 120, () -> {
            this.openUri(TELEGRAM_MENU_URL);
            this.openUri(DISCORD_MENU_URL);
         }).untilDismissed().show();
      }
   }

   static String normalizeSocialLink(String responseLine) {
      String normalizedLink = responseLine.replace(UNICODE_BOM, "").trim();
      if (!normalizedLink.isEmpty() && !normalizedLink.chars().anyMatch(Character::isWhitespace)) {
         String lowercaseLink = normalizedLink.toLowerCase(Locale.ROOT);
         if (!lowercaseLink.startsWith(HTTP_PREFIX) && !lowercaseLink.startsWith(HTTPS_PREFIX)) {
            if (!HOST_PATTERN.matcher(normalizedLink).matches()) {
               return null;
            }

            normalizedLink = "https://" + normalizedLink;
         }

         try {
            String host = new URI(normalizedLink).getHost();
            return host != null && host.contains(HOST_DOT) ? normalizedLink : null;
         } catch (URISyntaxException invalidUri) {
            return null;
         }
      } else {
         return null;
      }
   }

   @Generated
   public RotationHandlers getRotationHandlers() {
      return this.rotationHandlers;
   }

   @Generated
   public void setLatestVersion(String latestVersion) {
      this.latestVersion = latestVersion;
   }

   @Generated
   public String getRoleName() {
      return this.roleName;
   }

   private static String fetchVersionLine() throws Exception {
      HttpURLConnection connection = (HttpURLConnection)new URL(VERSION_REQUEST_ENDPOINT).openConnection();
      connection.setRequestProperty(VERSION_REQUEST_USER_AGENT_HEADER, VERSION_REQUEST_USER_AGENT);
      connection.setConnectTimeout(10000);
      connection.setReadTimeout(10000);

      try (BufferedReader responseReader = new BufferedReader(new InputStreamReader(connection.getInputStream(), VERSION_RESPONSE_CHARSET))) {
         return responseReader.readLine();
      }
   }

   @Generated
   public void setVersionCheckRunning(boolean versionCheckRunning) {
      this.versionCheckRunning = versionCheckRunning;
   }

   @Generated
   public void setPrivilegedRole(boolean privilegedRole) {
      this.privilegedRole = privilegedRole;
   }

   public static String getSlotComponentsText(int slotIndex) {
      if (mc.player != null && mc.player.containerMenu != null && slotIndex >= 0 && slotIndex < mc.player.containerMenu.slots.size()) {
         ItemStack stack = mc.player.containerMenu.getSlot(slotIndex).getItem();
         DataComponentMap components = stack.getComponents();
         return components != null ? components.toString() : "";
      } else {
         return "";
      }
   }

   @Generated
   public void setRotationHandlers(RotationHandlers rotationHandlers) {
      this.rotationHandlers = rotationHandlers;
   }

   @Generated
   public long getStartupTime() {
      return this.startupTime;
   }

   @Generated
   public boolean getStoredBooleanValue() {
      return this.storedBooleanValue;
   }

   @Generated
   public static ThemeRenderer getTheme() {
      return theme;
   }

   @Generated
   public void setSocialCheckAttempted(boolean socialCheckAttempted) {
      this.socialCheckAttempted = socialCheckAttempted;
   }

   @Generated
   public ClickGui getClickGui() {
      return this.clickGui;
   }

   @Subscribe
   public void onKeyboardBind(KeyboardBindEvent event) {
      if (!isTextInputActive()) {
         if (event.action == 1 && event.key == AutoBuy.INSTANCE.get().menuKey.getKey()) {
            mc.setScreen(this.autoBuyGui);
         }

         if (event.action != 1 || !AutoBuyGui.triggerGlobalBind(event.key)) {
            if (event.action == 1 && event.key == 344 && this.clickGui != null) {
               Minecraft.getInstance().setScreen(this.clickGui);
            }

            if (event.action != 1 || !MacroCommand.executeForKey(event.key)) {
               this.dispatchModuleKeybind(event.key, event.action);
               if (event.action == 1) {
                  this.dispatchSettingKeybind(event.key);
               }
            }
         }
      }
   }

   @Subscribe
   public void onAutoBuyMouseBind(MouseBindEvent event) {
      if (event.action == 1 && event.key == AutoBuy.INSTANCE.get().menuKey.getKey()) {
         mc.setScreen(this.autoBuyGui);
      }
   }

   public void openUri(String uri) {
      try {
         Util.getPlatform().openUri(uri);
      } catch (Throwable openUriFailure) {
      }
   }

   @Generated
   public void setStartupTime(long startupTime) {
      this.startupTime = startupTime;
   }

   @Generated
   public boolean isSocialCheckAttempted() {
      return this.socialCheckAttempted;
   }

   @Generated
   public void setNotifications(NotificationManager notifications) {
      this.notifications = notifications;
   }

   private static String fetchSocialLink() {
      try {
         HttpURLConnection connection = (HttpURLConnection)URI.create(SOCIAL_REQUEST_ENDPOINT).toURL().openConnection();
         connection.setRequestProperty(SOCIAL_REQUEST_USER_AGENT_HEADER, SOCIAL_REQUEST_USER_AGENT);
         connection.setConnectTimeout(10000);
         connection.setReadTimeout(10000);

         try {
            if (connection.getResponseCode() != 200) {
               return null;
            }

            String responseLine;
            try (BufferedReader responseReader = new BufferedReader(
                  new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8)
               )) {
               while ((responseLine = responseReader.readLine()) != null) {
                  if (!responseLine.isBlank()) {
                     return normalizeSocialLink(responseLine);
                  }
               }
            }
         } finally {
            connection.disconnect();
         }
      } catch (Exception socialLinkFailure) {
      }

      return null;
   }

   @Subscribe
   public void onPreCameraOverlay(RenderEvent.HudRenderEvent.PreCameraOverlayRenderEvent event) {
      if (!renderServicesInitialized) {
         this.rotationHandlers.initialize();
         this.eventBus.register(new sg.CameraRotationTaskController());
         this.eventBus.register(new sg.InventoryActions());
         renderServicesInitialized = true;
      }

      ColorUtils.updateThemeColor();
      if (AutoSetup.lastDiscountPercent == -1) {
         AutoSetup.lastDiscountPercent = AutoSetup.discountPercent.getValue().intValue();
      } else {
         if (AutoSetup.lastDiscountPercent != AutoSetup.discountPercent.getValue().intValue()) {
            sg.AutoBuyItemEditor.setAllPercents(AutoSetup.discountPercent.getValue().intValue());
            sg.AutoBuyConfig.getInstance().loadPreset(false);
            AutoSetup.lastDiscountPercent = AutoSetup.discountPercent.getValue().intValue();
         }
      }
   }

   @Generated
   public void setSocialLink(String socialLink) {
      this.socialLink = socialLink;
   }

   @Generated
   public void setDiscordPresence(DiscordRichPresence discordPresence) {
      this.discordPresence = discordPresence;
   }

   @Generated
   public static BritvaClient getInstance() {
      return INSTANCE;
   }

   @Generated
   public boolean isSocialNoticeShown() {
      return this.socialNoticeShown;
   }

   @Subscribe
   public void onPacket(EventPacket event) {
      if (event.getPacket() instanceof ClientboundBossEventPacket bossPacket) {
         BotSessionManager.getInstance().executeInCurrentSessionContext(() -> ClientWorldUtils.onBossbarPacket(bossPacket));
      }
   }

   @Generated
   public Stopwatch getSocialCheckTimer() {
      return this.socialCheckTimer;
   }

   @Generated
   public void setUpdateNoticeTimer(Stopwatch updateNoticeTimer) {
      this.updateNoticeTimer = updateNoticeTimer;
   }

   @Generated
   public AutoBuyGui getAutoBuyGui() {
      return this.autoBuyGui;
   }

   @Generated
   public void setRoleName(String roleName) {
      this.roleName = roleName;
   }

   @Generated
   public Modules getModules() {
      return this.modules;
   }

   private void updateSocialNotice() {
      if (!this.socialNoticeShown) {
         String socialLink = this.socialLink;
         if (socialLink != null) {
            this.socialNoticeShown = true;
            this.notifications
               .builder(NotificationManager.NotificationType.INFO, 121, SOCIAL_NOTICE_TITLE)
               .description(SOCIAL_NOTICE_MESSAGE)
               .action(SOCIAL_NOTICE_ACTION, 121, () -> this.openUri(socialLink))
               .untilDismissed()
               .show();
         } else if (!this.socialCheckRunning && (!this.socialCheckAttempted || this.socialCheckTimer.hasElapsed(SOCIAL_CHECK_DELAY_MILLIS))) {
            this.socialCheckAttempted = true;
            this.socialCheckTimer.reset();
            this.socialCheckRunning = true;
            Thread socialCheckThread = new Thread(() -> {
               try {
                  this.socialLink = fetchSocialLink();
               } finally {
                  this.socialCheckRunning = false;
               }
            }, SOCIAL_CHECK_THREAD_NAME);
            socialCheckThread.setDaemon(true);
            socialCheckThread.start();
         }
      }
   }

   public static String getStackComponentsText(ItemStack stack) {
      DataComponentMap components = stack.getComponents();
      return components != null ? components.toString() : null;
   }
}
