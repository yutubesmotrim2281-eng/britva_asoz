package britva.client.ui.notification;

import britva.client.BritvaClient;
import britva.client.event.Subscribe;
import britva.client.event.impl.MouseButtonEvent;
import britva.client.event.impl.MouseMoveEvent;
import britva.client.event.impl.RenderEvent;
import britva.client.module.api.HudElementModule;
import britva.client.module.api.Module;
import britva.client.module.impl.render.ClientStyle;
import britva.client.module.impl.render.HUD;
import britva.client.render.GuiTransform;
import britva.client.render.font.Fonts;
import britva.client.screen.alpha.AlphaNoticeScreen;
import britva.client.screen.changelog.ChangelogScreen;
import britva.client.screen.gui.ClickGui;
import britva.client.ui.theme.ThemeRenderer;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import org.lwjgl.glfw.GLFW;
import sg.FpvDroneController;
import sg.UiAnimationClock;
import sg.HudPreferencesStore;
import sg.HudEditor;
import sg.HudLabelFormatter;
import sg.ShaderGuiDrawing;

public final class NotificationManager {
   private static NotificationManager.NotificationsHudController hudController;
   public static final int MAX_VISIBLE_NOTIFICATIONS = 4;
   private static final long рФ = 2200L;
   private static final String Йк = "Notifications";
   private final ThemeRenderer themeRenderer = new ThemeRenderer();
   private final List<NotificationManager.Notification> notifications = new ArrayList<>();
   private float mouseX;
   private float mouseY;
   private long nextNotificationId;
   private long previousFrameMillis;
   private boolean lifetimePausedByHover;
   private final Map<Module, Boolean> previousModuleStates;
   private long lastModulePollMillis;
   private String pendingTextClickId;
   private float textPressX;
   private float textPressY;
   private static final float Iщ = 2.0F;
   private static final long INITIAL_FRAME_TIME_SENTINEL = -4611686018427387904L;
   private static final long INITIAL_MODULE_POLL_SENTINEL = -4611686018427387904L;
   private static final String AUTO_BUY_DEDUP_EXCLUSION = "AutoBuy";
   private static final String AUTO_SELL_DEDUP_EXCLUSION = "AutoSell";
   private static final String AUTO_SETUP_DEDUP_EXCLUSION = "AutoSetup";
   private static final String UNAVAILABLE_ITEM_DEDUP_EXCLUSION = "Этот предмет недоступен";
   private static final String SOUND_PREFERENCE_KEY = "sound";
   private static final float WARNING_CHIME_PITCH = 0.9F;
   private static final float DEFAULT_CHIME_PITCH = 1.35F;
   private static final float CHIME_VOLUME = 0.7F;
   private static final String PREFERENCE_GROUP = "Notifications";
   private static final String ACTION_PART = "ACTION";
   private static final String CLOSE_PART = "CLOSE";
   private static final String COPY_TEXT_PART = "TEXT";
   private static final long MODULE_POLL_RESET_MILLIS = 500L;
   private static final String UPDATED_MODULE_ENABLED_TEXT = "Включён";
   private static final String UPDATED_MODULE_DISABLED_TEXT = "Выключен";
   private static final String MODULE_STATUS_ICON = "3";
   private static final String NEW_MODULE_ENABLED_TEXT = "Включён";
   private static final String NEW_MODULE_DISABLED_TEXT = "Выключен";
   private static final long MODULE_NOTIFICATION_DURATION_MILLIS = 2200L;
   private static final String PRESS_TEXT_PART = "TEXT";
   private static final String RELEASE_TEXT_PART = "TEXT";
   private static final String MODULES_PREFERENCE_KEY = "modules";
   private static final long FRAME_DELTA_SENTINEL = -4611686018427387904L;
   private static final long MAX_FRAME_DELTA_MILLIS = 250L;
   private static final float FALLBACK_CARD_WIDTH = 144.0F;
   private static final float FALLBACK_CARD_HEIGHT = 37.0F;
   private static final float FALLBACK_SCREEN_MARGIN = 12.0F;
   private static final float FALLBACK_CARD_GAP = 4.0F;

   public void show(String iconText, String title, long durationMillis) {
      this.show(iconText, title, "", "", "", durationMillis);
   }

   public void showUntilDismissed(
      String iconText,
      String title,
      String description,
      String actionIconText,
      String actionText,
      Runnable action
   ) {
      if (!this.hasDuplicateTitle(title)) {
         this.addNotification(
            new NotificationManager.Notification(
               iconText,
               title,
               description,
               actionIconText,
               actionText,
               action,
               1L,
               NotificationManager.NotificationLifetime.DISMISS
            )
         );
      }
   }

   @Subscribe
   private void onMouseButton(MouseButtonEvent event) {
      this.updateMousePosition();
      if (event.getButton() == 0) {
         if (event.getAction() == 0) {
            this.finishTextClick();
         } else if (event.getAction() == 1) {
            this.pendingTextClickId = null;
            if (!sg.FpvDroneController.isCameraOwner()) {
               if (Minecraft.getInstance().screen != null) {
                  if (!AlphaNoticeScreen.isOpen() && !ChangelogScreen.isOpen()) {
                     if (!ClickGui.isOverPageButton(this.mouseX, this.mouseY)) {
                        if (hudController != null && hudController.areNotificationsVisible()) {
                           if (!sg.HudEditor.getInstance().isPointerOverEditorControl(this.mouseX, this.mouseY)) {
                              String[] hit = hudController.hitTestNotification(this.mouseX, this.mouseY);
                              if (hit != null) {
                                 if (hit[1].equals(PRESS_TEXT_PART) && Minecraft.getInstance().screen instanceof ChatScreen) {
                                    this.pendingTextClickId = hit[0];
                                    this.textPressX = this.mouseX;
                                    this.textPressY = this.mouseY;
                                 } else {
                                    if (this.handleNotificationPart(hit[0], hit[1])) {
                                       event.cancel();
                                    }
                                 }
                              }
                           }
                        } else {
                           this.notifications
                              .stream()
                              .filter(notification -> notification.handleFallbackClick(this.mouseX, this.mouseY))
                              .findFirst()
                              .ifPresent(notification -> event.cancel());
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void updateMousePosition() {
      double[] cursorX = new double[1];
      double[] cursorY = new double[1];
      GLFW.glfwGetCursorPos(Minecraft.getInstance().getWindow().getWindow(), cursorX, cursorY);
      float coordinateScale = 2.0F;
      this.mouseX = (float)(cursorX[0] / coordinateScale);
      this.mouseY = (float)(cursorY[0] / coordinateScale);
   }

   public static void setHudController(NotificationManager.NotificationsHudController controller) {
      hudController = controller;
   }

   @Subscribe
   private void onMouseMove(MouseMoveEvent event) {
      this.updateMousePosition();
   }

   private static boolean getBooleanPreference(String key, boolean defaultValue) {
      return sg.HudPreferencesStore.getInstance().getOption(PREFERENCE_GROUP, key, defaultValue);
   }

   public void show(
      String iconText,
      String title,
      String description,
      String actionIconText,
      String actionText,
      long durationMillis
   ) {
      this.show(
         iconText, title, description, actionIconText, actionText, null, durationMillis
      );
   }

   private void playNotificationSound(NotificationManager.Notification notification) {
      if (notification.moduleName == null && getBooleanPreference(SOUND_PREFERENCE_KEY, false)) {
         try {
            float pitch = notification.type != NotificationManager.NotificationType.BAD
                  && notification.type != NotificationManager.NotificationType.WARN
               ? DEFAULT_CHIME_PITCH
               : WARNING_CHIME_PITCH;
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.AMETHYST_BLOCK_CHIME, pitch, CHIME_VOLUME));
         } catch (Throwable soundFailure) {
         }
      }
   }

   private boolean handleNotificationPart(String notificationId, String part) {
      for (NotificationManager.Notification notification : this.notifications) {
         if (notification.id.equals(notificationId) && !notification.dismissed && !notification.isExpired()) {
            switch (part) {
               case ACTION_PART:
                  notification.runAction();
                  return true;
               case CLOSE_PART:
                  notification.dismissed = true;
                  return true;
               case COPY_TEXT_PART:
                  if (notification.moduleName == null && !notification.description.isEmpty()) {
                     Minecraft.getInstance().keyboardHandler.setClipboard(notification.description);
                     notification.copiedAtMillis = sg.UiAnimationClock.millis();
                     return true;
                  }

                  return false;
               default:
                  return false;
            }
         }
      }

      return false;
   }

   public void showWithDescription(String iconText, String title, String description, long durationMillis) {
      this.show(iconText, title, description, "", "", durationMillis);
   }

   @Subscribe
   private void onHudRender(RenderEvent.HudRenderEvent.PostSleepOverlayRenderEvent event) {
      long nowMillis = System.currentTimeMillis();
      boolean controllerVisible = hudController != null && hudController.areNotificationsVisible();
      if (controllerVisible && getBooleanPreference(MODULES_PREFERENCE_KEY, true)) {
         this.pollModuleStates(nowMillis);
      }

      long frameDeltaMillis = this.previousFrameMillis == FRAME_DELTA_SENTINEL ? 0L : Math.max(0L, Math.min(MAX_FRAME_DELTA_MILLIS, nowMillis - this.previousFrameMillis));
      this.previousFrameMillis = nowMillis;
      boolean lifetimePaused = this.lifetimePausedByHover;
      this.lifetimePausedByHover = false;
      int visibleIndex = 0;

      for (NotificationManager.Notification notification : this.notifications) {
         if (!notification.dismissed && !notification.isExpired()) {
            boolean countedAsVisible = !controllerVisible || visibleIndex < 4;
            visibleIndex++;
            if (notification.lifetimeStarted && !lifetimePaused && countedAsVisible) {
               notification.elapsedMillis += frameDeltaMillis;
            }
         }
      }

      if (controllerVisible) {
         this.notifications.removeIf(notification -> notification.dismissed || notification.isExpired());
      } else if (!this.notifications.isEmpty()) {
         boolean renderBlocked = sg.FpvDroneController.isCameraOwner();
         this.themeRenderer.updateMaterialStyle(1.0F);
         float cardWidth = FALLBACK_CARD_WIDTH;
         float cardHeight = FALLBACK_CARD_HEIGHT;
         float screenMargin = FALLBACK_SCREEN_MARGIN;
         float cardGap = FALLBACK_CARD_GAP;
         GuiTransform.push();

         try {
            float cardX = GuiTransform.getScreenWidth() - cardWidth - screenMargin;
            float[] nextCardY = new float[]{screenMargin};
            this.notifications.removeIf(notification -> notification.moduleName != null || notification.hasFinishedExiting());
            this.notifications
               .forEach(
                  notification -> {
                     boolean retainsLayoutSlot = !notification.shouldAnimateOut();
                     notification.updatePositionAndVisibility(retainsLayoutSlot ? nextCardY[0] : notification.getAnimatedY());
                     if (!renderBlocked) {
                        notification.renderFallbackCard(
                           this.themeRenderer,
                           cardX,
                           notification.getAnimatedY(),
                           cardWidth,
                           cardHeight,
                           this.mouseX,
                           this.mouseY
                        );
                        if (Minecraft.getInstance().screen != null
                           && notification.containsPoint(
                              this.mouseX,
                              this.mouseY,
                              cardX,
                              notification.getAnimatedY(),
                              cardWidth,
                              cardHeight
                           )) {
                           this.lifetimePausedByHover = true;
                        }
                     }

                     if (retainsLayoutSlot) {
                        nextCardY[0] += cardHeight + cardGap;
                     }
                  }
               );
         } finally {
            GuiTransform.pop();
         }
      }
   }

   public boolean hasNotifications() {
      return !this.notifications.isEmpty();
   }

   private void addNotification(NotificationManager.Notification notification) {
      notification.id = "n" + this.nextNotificationId++;
      this.notifications.add(notification);
      this.playNotificationSound(notification);
   }

   public List<NotificationManager.Notification> getVisibleNotifications() {
      List<NotificationManager.Notification> visibleNotifications = new ArrayList<>(4);

      for (NotificationManager.Notification notification : this.notifications) {
         if (!notification.dismissed && !notification.isExpired()) {
            visibleNotifications.add(notification);
            if (visibleNotifications.size() == 4) {
               break;
            }
         }
      }

      return visibleNotifications;
   }

   private boolean hasDuplicateTitle(String title) {
      String normalizedTitle = title == null ? "" : title;
      if (!normalizedTitle.equals(AUTO_BUY_DEDUP_EXCLUSION)
         && !normalizedTitle.equals(AUTO_SELL_DEDUP_EXCLUSION)
         && !normalizedTitle.equals(AUTO_SETUP_DEDUP_EXCLUSION)
         && !normalizedTitle.equals(UNAVAILABLE_ITEM_DEDUP_EXCLUSION)) {
         for (NotificationManager.Notification notification : this.notifications) {
            if (!notification.dismissed && notification.title.equals(normalizedTitle)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private void finishTextClick() {
      String notificationId = this.pendingTextClickId;
      this.pendingTextClickId = null;
      if (notificationId != null) {
         if (!(Math.abs(this.mouseX - this.textPressX) > 2.0F) && !(Math.abs(this.mouseY - this.textPressY) > 2.0F)) {
            this.handleNotificationPart(notificationId, RELEASE_TEXT_PART);
         }
      }
   }

   private void showModuleStatus(String moduleName, boolean enabled, int iconCode) {
      for (NotificationManager.Notification existingNotification : this.notifications) {
         if (moduleName.equals(existingNotification.moduleName) && !existingNotification.dismissed && !existingNotification.isExpired()) {
            existingNotification.moduleEnabled = enabled;
            existingNotification.description = enabled ? UPDATED_MODULE_ENABLED_TEXT : UPDATED_MODULE_DISABLED_TEXT;
            existingNotification.elapsedMillis = 0L;
            return;
         }
      }

      NotificationManager.Notification notification = new NotificationManager.Notification(
         MODULE_STATUS_ICON, moduleName, enabled ? NEW_MODULE_ENABLED_TEXT : NEW_MODULE_DISABLED_TEXT, "", "", null, MODULE_NOTIFICATION_DURATION_MILLIS, NotificationManager.NotificationLifetime.AUTO
      );
      notification.moduleName = moduleName;
      notification.moduleEnabled = enabled;
      notification.iconCode = iconCode;
      notification.id = "module:" + moduleName;
      this.notifications.add(notification);
   }

   private void pollModuleStates(long nowMillis) {
      boolean pollGapExceeded = nowMillis - this.lastModulePollMillis > MODULE_POLL_RESET_MILLIS;
      this.lastModulePollMillis = nowMillis;
      Module lastChangedModule = null;
      int changedModuleCount = 0;

      for (Module module : BritvaClient.getInstance().getModules().getModules()) {
         if (!(module instanceof HudElementModule)
            && !(module instanceof HUD)
            && !(module instanceof ClientStyle)) {
            boolean active = module.isActiveForPrimarySession();
            Boolean previousActive = this.previousModuleStates.put(module, active);
            if (previousActive != null && previousActive != active) {
               changedModuleCount++;
               lastChangedModule = module;
            }
         }
      }

      if (!pollGapExceeded && lastChangedModule != null && changedModuleCount <= 2) {
         this.showModuleStatus(lastChangedModule.getName(), this.previousModuleStates.get(lastChangedModule), sg.HudLabelFormatter.getCategoryIconCode(lastChangedModule.getCategory()));
      }
   }

   public void show(
      String iconText,
      String title,
      String description,
      String actionIconText,
      String actionText,
      Runnable action,
      long durationMillis
   ) {
      if (!this.hasDuplicateTitle(title)) {
         this.addNotification(
            new NotificationManager.Notification(
               iconText,
               title,
               description,
               actionIconText,
               actionText,
               action,
               durationMillis,
               NotificationManager.NotificationLifetime.AUTO
            )
         );
      }
   }

   public void showStartingOnClick(
      String iconText,
      String title,
      String description,
      String actionIconText,
      String actionText,
      Runnable action,
      long durationMillis
   ) {
      if (!this.hasDuplicateTitle(title)) {
         this.addNotification(
            new NotificationManager.Notification(
               iconText,
               title,
               description,
               actionIconText,
               actionText,
               action,
               durationMillis,
               NotificationManager.NotificationLifetime.START_ON_CLICK
            )
         );
      }
   }

   public void pauseLifetimeWhileHovered(boolean hovered) {
      this.lifetimePausedByHover |= hovered;
   }

   public NotificationManager.NotificationBuilder builder(
      NotificationManager.NotificationType type, int iconCode, String title
   ) {
      return new NotificationManager.NotificationBuilder(type, iconCode, title);
   }

   public NotificationManager() {
      this.previousFrameMillis = INITIAL_FRAME_TIME_SENTINEL;
      this.previousModuleStates = new IdentityHashMap<>();
      this.lastModulePollMillis = INITIAL_MODULE_POLL_SENTINEL;
   }

   public static final class Notification {
      private static final float Фв = 1.07F;
      private final Animation visibilityAnimation;
      private final Animation yAnimation;
      private final Animation actionHoverAnimation;
      private final Animation descriptionHoverAnimation;
      private final String iconText;
      private final String title;
      private final String actionIconText;
      private final String actionText;
      private String description;
      private final Runnable action;
      private final long durationMillis;
      private final NotificationManager.NotificationLifetime notificationLifetime;
      private boolean lifetimeStarted;
      private boolean dismissed;
      private float actionX;
      private float actionY;
      private float actionWidth;
      private float actionHeight;
      private float descriptionX;
      private float descriptionY;
      private float descriptionWidth;
      private float descriptionHeight;
      private boolean yAnimationInitialized;
      private long elapsedMillis;
      private String id = "";
      private NotificationManager.NotificationType type = NotificationManager.NotificationType.INFO;
      private int iconCode = 117;
      private int actionIconCode;
      private long copiedAtMillis;
      private String moduleName;
      private boolean moduleEnabled;
      private static final long UNCOPIED_TIME_SENTINEL = -4611686018427387904L;
      private static final float HIDDEN_PROGRESS_SENTINEL = -1.0F;
      private static final float INITIAL_Y_OFFSET = 8.0F;
      private static final float CARD_PADDING = 8.0F;
      private static final float TITLE_GAP = 4.0F;
      private static final float CARD_CORNER_RADIUS = 8.0F;
      private static final float TITLE_FONT_SIZE = 6.42F;
      private static final float DESCRIPTION_FONT_SIZE = 5.3500004F;
      private static final float ICON_FONT_SIZE = 6.42F;
      private static final float DESCRIPTION_HIT_HEIGHT = 13.910001F;
      private static final float TITLE_ROW_HEIGHT = 11.77F;
      private static final float DESCRIPTION_LINE_GAP = 1.07F;
      private static final float ENTER_SLIDE_DISTANCE = 18.0F;
      private static final float MAX_ALPHA = 255.0F;
      private static final float DESCRIPTION_BASE_ALPHA_FACTOR = 0.62F;
      private static final float DESCRIPTION_HOVER_ALPHA_FACTOR = 0.26F;
      private static final float ACTION_ICON_FONT_SIZE = 6.42F;
      private static final float ACTION_TEXT_FONT_SIZE = 6.42F;
      private static final float ACTION_ICON_TEXT_GAP = 3.0F;
      private static final float ACTION_BASE_ALPHA_FACTOR = 0.62F;
      private static final float ACTION_HOVER_ALPHA_FACTOR = 0.38F;
      private static final float ACTION_ICON_Y_OFFSET = 0.535F;
      private static final float MEASURE_ACTION_ICON_FONT_SIZE = 6.42F;
      private static final float MEASURE_ACTION_TEXT_FONT_SIZE = 6.42F;
      private static final float MEASURE_ACTION_ICON_TEXT_GAP = 3.0F;
      private static final float TIME_BAR_BACKGROUND_ALPHA_FACTOR = 0.5F;
      private static final float DISMISSED_ALPHA_THRESHOLD = 0.01F;
      private static final float EXPIRED_ALPHA_THRESHOLD = 0.01F;
      private static final float EXIT_START_LIFETIME_FACTOR = 0.88F;
      private static final String ELLIPSIS = "...";
      private static final String WORD_SEPARATOR = " ";

      private void renderFallbackCard(
         ThemeRenderer themeRenderer,
         float x,
         float y,
         float width,
         float height,
         float mouseX,
         float mouseY
      ) {
         float padding = CARD_PADDING;
         float titleGap = TITLE_GAP;
         float timeBarWidth = 2.0F;
         float cornerRadius = CARD_CORNER_RADIUS;
         float titleFontSize = TITLE_FONT_SIZE;
         float descriptionFontSize = DESCRIPTION_FONT_SIZE;
         float iconFontSize = ICON_FONT_SIZE;
         float descriptionHitHeight = DESCRIPTION_HIT_HEIGHT;
         float titleRowHeight = TITLE_ROW_HEIGHT;
         float descriptionLineGap = DESCRIPTION_LINE_GAP;
         float visibility = this.visibilityAnimation.getValue();
         float slideOffset = (1.0F - visibility) * ENTER_SLIDE_DISTANCE;
         float renderX = x + slideOffset;
         int alpha = Math.round(MAX_ALPHA * visibility);
         if (alpha > 2) {
            boolean showTimeBar = this.hasTimeBar();
            float reservedTimeBarWidth = showTimeBar ? timeBarWidth : 0.0F;
            float contentRight = renderX
               + width
               - padding
               - reservedTimeBarWidth;
            float titleX = renderX
               + padding
               + (this.iconText.isEmpty() ? 0.0F : Fonts.ICONS.get(iconFontSize).stringWidth(this.iconText) + titleGap);
            float titleY = y + padding;
            float descriptionY = titleY + titleRowHeight;
            float titleRight = contentRight - (showTimeBar ? padding : 0.0F);
            themeRenderer.drawPanel(
               renderX,
               y,
               width,
               height,
               cornerRadius,
               visibility
            );
            float actionWidth = this.measureActionWidth();
            String visibleTitle = this.ellipsizeText(
               titleFontSize,
               this.title,
               titleRight - titleX - actionWidth - titleGap
            );
            float titleEndX = titleX
               + Fonts.SUS_MEDIUM.get(titleFontSize).stringWidth(visibleTitle);
            float actionMaxWidth = Math.max(
               0.0F,
               contentRight
                  - (showTimeBar ? titleGap : 0.0F)
                  - titleEndX
                  - titleGap
            );
            float descriptionMaxWidth = Math.max(
               0.0F,
               contentRight
                  - (showTimeBar ? titleGap : 0.0F)
                  - renderX
                  - padding * 2.0F
            );
            if (titleRight - titleX > 1.0F) {
               Fonts.SUS_MEDIUM
                  .get(titleFontSize)
                  .drawString(
                     visibleTitle,
                     titleX,
                     titleY,
                     themeRenderer.white(alpha)
                  );
            }

            if (!this.iconText.isEmpty()) {
               Fonts.ICONS
                  .get(iconFontSize)
                  .drawString(
                     this.iconText,
                     renderX + padding,
                     titleY,
                     themeRenderer.white(alpha)
                  );
            }

            this.setDescriptionBounds(
               renderX + padding,
               descriptionY,
               descriptionMaxWidth,
               descriptionHitHeight
            );
            this.descriptionHoverAnimation
               .animateTo(
                  this.containsPoint(
                        mouseX,
                        mouseY,
                        this.descriptionX,
                        descriptionY,
                        descriptionMaxWidth,
                        descriptionHitHeight
                     )
                     ? 1.0F
                     : 0.0F
               );
            this.renderDescription(
               themeRenderer,
               renderX + padding,
               descriptionY,
               descriptionMaxWidth,
               descriptionFontSize,
               descriptionLineGap,
               alpha
            );
            this.renderAction(
               themeRenderer,
               contentRight - (showTimeBar ? titleGap : 0.0F),
               titleY,
               actionMaxWidth,
               alpha,
               mouseX,
               mouseY
            );
            if (showTimeBar) {
               this.renderTimeBar(
                  themeRenderer,
                  contentRight,
                  y + padding,
                  timeBarWidth,
                  height - padding * 2.0F,
                  alpha
               );
            }
         }
      }

      private float measureActionWidth() {
         if (this.actionIconText.isEmpty() && this.actionText.isEmpty()) {
            return 0.0F;
         }

         float iconFontSize = MEASURE_ACTION_ICON_FONT_SIZE;
         float textFontSize = MEASURE_ACTION_TEXT_FONT_SIZE;
         float iconTextGap = MEASURE_ACTION_ICON_TEXT_GAP;
         float textWidth = this.actionText.isEmpty() ? 0.0F : Fonts.SUS_MEDIUM.get(textFontSize).stringWidth(this.actionText);
         float iconWidth = this.actionIconText.isEmpty() ? 0.0F : Fonts.ICONS.get(iconFontSize).stringWidth(this.actionIconText);
         return textWidth + iconWidth + (!this.actionIconText.isEmpty() && !this.actionText.isEmpty() ? iconTextGap : 0.0F);
      }

      boolean isExpired() {
         return this.lifetimeStarted && this.notificationLifetime != NotificationManager.NotificationLifetime.DISMISS && this.elapsedMillis > this.durationMillis;
      }

      private Notification(
         String iconText,
         String title,
         String description,
         String actionIconText,
         String actionText,
         Runnable action,
         long durationMillis,
         NotificationManager.NotificationLifetime lifetime
      ) {
         this.copiedAtMillis = UNCOPIED_TIME_SENTINEL;
         int visibilityAnimationMillis = 260;
         int yAnimationMillis = 300;
         int actionHoverAnimationMillis = 160;
         int descriptionHoverAnimationMillis = 160;
         this.iconText = iconText == null ? "" : iconText;
         this.title = title == null ? "" : title;
         this.description = description == null ? "" : description;
         this.actionIconText = actionIconText == null ? "" : actionIconText;
         this.actionText = actionText == null ? "" : actionText;
         this.action = action;
         this.durationMillis = Math.max(1L, durationMillis);
         this.notificationLifetime = lifetime;
         this.lifetimeStarted = lifetime == NotificationManager.NotificationLifetime.AUTO;
         this.visibilityAnimation = new Animation(Easing.CUBIC_OUT, visibilityAnimationMillis);
         this.yAnimation = new Animation(Easing.SINE_IN_OUT, yAnimationMillis);
         this.actionHoverAnimation = new Animation(Easing.SINE_IN_OUT, actionHoverAnimationMillis);
         this.descriptionHoverAnimation = new Animation(Easing.SINE_IN_OUT, descriptionHoverAnimationMillis);
      }

      public int getActionIconCode() {
         return this.actionIconCode;
      }

      private void startLifetime() {
         if (!this.lifetimeStarted) {
            this.lifetimeStarted = true;
            this.elapsedMillis = 0L;
         }
      }

      public NotificationManager.NotificationType getType() {
         return this.type;
      }

      private boolean hasFinishedExiting() {
         if (this.dismissed) {
            return this.visibilityAnimation.getValue() <= DISMISSED_ALPHA_THRESHOLD;
         } else {
            return !this.lifetimeStarted ? false : this.elapsedMillis > this.durationMillis && this.visibilityAnimation.getValue() <= EXPIRED_ALPHA_THRESHOLD;
         }
      }

      public float getRemainingLifetimeFraction() {
         if (this.notificationLifetime == NotificationManager.NotificationLifetime.DISMISS) {
            return HIDDEN_PROGRESS_SENTINEL;
         } else {
            return !this.lifetimeStarted ? 1.0F : Math.max(0.0F, 1.0F - (float)this.elapsedMillis / (float)this.durationMillis);
         }
      }

      private float getAnimatedY() {
         return this.yAnimation.getValue();
      }

      private boolean hasTimeBar() {
         return this.notificationLifetime != NotificationManager.NotificationLifetime.DISMISS;
      }

      void runAction() {
         if (this.action != null) {
            try {
               this.action.run();
            } catch (Throwable actionFailure) {
            }
         }

         if (this.notificationLifetime == NotificationManager.NotificationLifetime.START_ON_CLICK && !this.lifetimeStarted) {
            this.startLifetime();
         } else {
            this.dismissed = true;
         }
      }

      private void renderDescription(
         ThemeRenderer themeRenderer,
         float x,
         float y,
         float maxWidth,
         float fontSize,
         float lineGap,
         int alpha
      ) {
         if (!this.description.isEmpty() && !(maxWidth <= 1.0F)) {
            float lineHeight = Fonts.SUS_MEDIUM.get(fontSize).fontHeight();
            int color = themeRenderer.white(
               Math.round(alpha * (DESCRIPTION_BASE_ALPHA_FACTOR + DESCRIPTION_HOVER_ALPHA_FACTOR * this.descriptionHoverAnimation.getValue()))
            );
            List<String> lines = this.wrapText(fontSize, this.description, maxWidth, 2);
            if (!lines.isEmpty()) {
               Fonts.SUS_MEDIUM
                  .get(fontSize)
                  .drawString(lines.get(0), x, y, color);
            }

            if (lines.size() > 1) {
               Fonts.SUS_MEDIUM
                  .get(fontSize)
                  .drawString(
                     lines.get(1),
                     x,
                     y + lineHeight + lineGap,
                     color
                  );
            }
         }
      }

      public long getCopiedAtMillis() {
         return this.copiedAtMillis;
      }

      public Boolean getModuleEnabledState() {
         return this.moduleName == null ? null : this.moduleEnabled;
      }

      private void setDescriptionBounds(float x, float y, float width, float height) {
         this.descriptionX = x;
         this.descriptionY = y;
         this.descriptionWidth = width;
         this.descriptionHeight = height;
      }

      private void renderAction(
         ThemeRenderer themeRenderer,
         float rightX,
         float y,
         float maxWidth,
         int alpha,
         float mouseX,
         float mouseY
      ) {
         if (this.actionIconText.isEmpty() && this.actionText.isEmpty()) {
            this.setActionBounds(0.0F, 0.0F, 0.0F, 0.0F);
         } else {
            float iconFontSize = ACTION_ICON_FONT_SIZE;
            float textFontSize = ACTION_TEXT_FONT_SIZE;
            float iconTextGap = ACTION_ICON_TEXT_GAP;
            float iconWidth = this.actionIconText.isEmpty() ? 0.0F : Fonts.ICONS.get(iconFontSize).stringWidth(this.actionIconText);
            float gapWidth = !this.actionIconText.isEmpty() && !this.actionText.isEmpty() ? iconTextGap : 0.0F;
            float textMaxWidth = Math.max(0.0F, maxWidth - iconWidth - gapWidth);
            String visibleText = this.ellipsizeText(textFontSize, this.actionText, textMaxWidth);
            float textWidth = Fonts.SUS_MEDIUM.get(textFontSize).stringWidth(visibleText);
            float actionX = rightX
               - textWidth
               - iconWidth
               - gapWidth;
            this.setActionBounds(
               actionX,
               y,
               textWidth + iconWidth + gapWidth,
               Fonts.SUS_MEDIUM.get(textFontSize).fontHeight()
            );
            this.actionHoverAnimation.animateTo(this.containsPoint(mouseX, mouseY, this.actionX, this.actionY, this.actionWidth, this.actionHeight) ? 1.0F : 0.0F);
            int color = themeRenderer.white(
               Math.round(alpha * (ACTION_BASE_ALPHA_FACTOR + ACTION_HOVER_ALPHA_FACTOR * this.actionHoverAnimation.getValue()))
            );
            if (!this.actionText.isEmpty()) {
               Fonts.SUS_MEDIUM
                  .get(textFontSize)
                  .drawString(visibleText, actionX, y, color);
            }

            if (!this.actionIconText.isEmpty()) {
               Fonts.ICONS
                  .get(iconFontSize)
                  .drawString(
                     this.actionIconText,
                     actionX + textWidth + (this.actionText.isEmpty() ? 0.0F : iconTextGap),
                     y - ACTION_ICON_Y_OFFSET,
                     color
                  );
            }
         }
      }

      public String getTitle() {
         return this.title;
      }

      public int getIconCode() {
         return this.iconCode;
      }

      public String getDescription() {
         return this.description;
      }

      private boolean handleFallbackClick(float mouseX, float mouseY) {
         boolean actionHit = !this.actionIconText.isEmpty() || !this.actionText.isEmpty();
         actionHit = actionHit && this.containsPoint(mouseX, mouseY, this.actionX, this.actionY, this.actionWidth, this.actionHeight);
         if (actionHit) {
            this.runAction();
            return true;
         } else if (!this.description.isEmpty() && this.containsPoint(mouseX, mouseY, this.descriptionX, this.descriptionY, this.descriptionWidth, this.descriptionHeight)) {
            Minecraft.getInstance().keyboardHandler.setClipboard(this.description);
            return true;
         } else {
            return false;
         }
      }

      private boolean shouldAnimateOut() {
         if (this.dismissed) {
            return true;
         }

         if (!this.lifetimeStarted) {
            return false;
         }

         float exitStartFraction = EXIT_START_LIFETIME_FACTOR;
         return (float)this.elapsedMillis > (float)this.durationMillis * exitStartFraction;
      }

      private List<String> wrapText(float fontSize, String text, float maxWidth, int maxLines) {
         List<String> lines = new ArrayList<>();
         String[] words = text.split(WORD_SEPARATOR);
         StringBuilder lineBuilder = new StringBuilder();
         int wordIndex = 0;

         while (wordIndex < words.length) {
            if (lines.size() >= maxLines) {
               return lines;
            }

            String word = words[wordIndex++];
            String candidateLine = lineBuilder.isEmpty()
               ? word
               : lineBuilder + " " + word;
            if (Fonts.SUS_MEDIUM.get(fontSize).stringWidth(candidateLine) <= maxWidth) {
               lineBuilder.setLength(0);
               lineBuilder.append(candidateLine);
            } else {
               if (!lineBuilder.isEmpty()) {
                  lines.add(lineBuilder.toString());
               }

               lineBuilder.setLength(0);
               lineBuilder.append(word);
            }
         }

         if (!lineBuilder.isEmpty() && lines.size() < maxLines) {
            lines.add(lineBuilder.toString());
         }

         return lines;
      }

      public String getId() {
         return this.id;
      }

      private boolean containsPoint(
         float mouseX,
         float mouseY,
         float x,
         float y,
         float width,
         float height
      ) {
         return mouseX >= x
            && mouseY >= y
            && mouseX <= x + width
            && mouseY <= y + height;
      }

      private void updatePositionAndVisibility(float targetY) {
         this.visibilityAnimation.animateTo(this.shouldAnimateOut() ? 0.0F : 1.0F);
         if (!this.yAnimationInitialized) {
            this.yAnimation.snapTo(targetY - INITIAL_Y_OFFSET);
            this.yAnimationInitialized = true;
         }

         this.yAnimation.animateTo(targetY);
      }

      private String ellipsizeText(float fontSize, String text, float maxWidth) {
         if (maxWidth <= 1.0F) {
            return "";
         }

         if (!text.isEmpty()
            && !(Fonts.SUS_MEDIUM.get(fontSize).stringWidth(text) <= maxWidth)) {
            String ellipsis = ELLIPSIS;
            String visibleText = text;

            while (
               !visibleText.isEmpty()
                  && Fonts.SUS_MEDIUM.get(fontSize).stringWidth(visibleText + ellipsis)
                     > maxWidth
            ) {
               visibleText = visibleText.substring(0, visibleText.length() - 1);
            }

            return visibleText.isEmpty() ? ellipsis : visibleText + ellipsis;
         } else {
            return text;
         }
      }

      private void renderTimeBar(
         ThemeRenderer themeRenderer,
         float x,
         float y,
         float width,
         float height,
         int alpha
      ) {
         float remainingFraction = this.lifetimeStarted ? Math.max(0.0F, 1.0F - (float)this.elapsedMillis / (float)this.durationMillis) : 1.0F;
         sg.ShaderGuiDrawing.Rounded.draw(
            x,
            y,
            width,
            height,
            width / 2.0F,
            themeRenderer.hoverSurface(Math.round(alpha * TIME_BAR_BACKGROUND_ALPHA_FACTOR))
         );
         sg.ShaderGuiDrawing.Rounded.draw(
            x,
            y + height * (1.0F - remainingFraction),
            width,
            height * remainingFraction,
            width / 2.0F,
            themeRenderer.white(alpha)
         );
      }

      public String getActionText() {
         return this.actionText;
      }

      private void setActionBounds(float x, float y, float width, float height) {
         this.actionX = x;
         this.actionY = y;
         this.actionWidth = width;
         this.actionHeight = height;
      }
   }

   public final class NotificationBuilder {
      private final NotificationManager.NotificationType type;
      private final int iconCode;
      private final String title;
      private String description = "";
      private String actionText = "";
      private int actionIconCode;
      private Runnable action;
      private long durationMillis;
      private NotificationManager.NotificationLifetime notificationLifetime;
      private static final long DEFAULT_DURATION_MILLIS = 5000L;
      private static final String NOTIFICATION_ICON_TEXT = "3";
      private static final String ACTION_ICON_TEXT = "8";

      public NotificationManager.NotificationBuilder durationMillis(long durationMillis) {
         this.durationMillis = Math.max(1L, durationMillis);
         return this;
      }

      private NotificationBuilder(NotificationManager.NotificationType type, int iconCode, String title) {
         this.durationMillis = DEFAULT_DURATION_MILLIS;
         this.notificationLifetime = NotificationManager.NotificationLifetime.AUTO;
         this.type = type;
         this.iconCode = iconCode;
         this.title = title == null ? "" : title;
      }

      public NotificationManager.NotificationBuilder description(String description) {
         this.description = description == null ? "" : description;
         return this;
      }

      public NotificationManager.NotificationBuilder untilDismissed() {
         this.notificationLifetime = NotificationManager.NotificationLifetime.DISMISS;
         return this;
      }

      public NotificationManager.NotificationBuilder action(String text, int iconCode, Runnable action) {
         this.actionText = text == null ? "" : text;
         this.actionIconCode = iconCode;
         this.action = action;
         return this;
      }

      public void show() {
         if (!NotificationManager.this.hasDuplicateTitle(this.title)) {
            NotificationManager.Notification notification = new NotificationManager.Notification(
               NOTIFICATION_ICON_TEXT,
               this.title,
               this.description,
               this.actionText.isEmpty() ? "" : ACTION_ICON_TEXT,
               this.actionText,
               this.action,
               this.notificationLifetime == NotificationManager.NotificationLifetime.DISMISS ? 1L : this.durationMillis,
               this.notificationLifetime
            );
            notification.type = this.type;
            notification.iconCode = this.iconCode;
            notification.actionIconCode = this.actionIconCode;
            NotificationManager.this.addNotification(notification);
         }
      }
   }

   private enum NotificationLifetime {
      AUTO,
      DISMISS,
      START_ON_CLICK;
   }

   public enum NotificationType {
      INFO,
      GOOD,
      WARN,
      BAD;
   }

   public interface NotificationsHudController {
      String[] hitTestNotification(float mouseX, float mouseY);

      boolean areNotificationsVisible();
   }
}
