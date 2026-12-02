package britva.client.module.impl.hud;

import britva.client.BritvaClient;
import britva.client.module.api.Category;
import britva.client.module.api.HudElementModule;
import britva.client.screen.alpha.AlphaNoticeScreen;
import britva.client.screen.changelog.ChangelogScreen;
import britva.client.ui.notification.NotificationManager;
import java.util.List;
import net.minecraft.client.gui.screens.ChatScreen;
import sg.UiContourGeometry;
import sg.HudWidgetContextMenu;
import sg.NotificationCardRenderer;
import sg.HudEditor;
import sg.UiTheme;
import sg.HudDragState;
import sg.UiRenderBackend;
import sg.HudRenderCoordinator;

public class Notifications extends HudElementModule implements NotificationManager.NotificationsHudController {
   private final sg.NotificationCardRenderer cardRenderer = new sg.NotificationCardRenderer();
   private final float[] renderedSize = new float[2];
   private float renderScale = 1.0F;
   private static final String MODULE_NAME = "Notifications";
   private static final float DEFAULT_X = 813.0F;
   private static final float DEFAULT_Y = 6.0F;
   private static final float DEFAULT_WIDTH = 141.0F;
   private static final float DEFAULT_HEIGHT = 40.0F;
   private static final String DESCRIPTION_OPTION_KEY = "desc";
   private static final String TIME_BAR_OPTION_KEY = "bar";
   private static final float HIDDEN_PROGRESS_SENTINEL = -1.0F;
   private static final String PREVIEW_CARD_ID = "preview";
   private static final String PREVIEW_TITLE = "Уведомления";
   private static final String PREVIEW_DESCRIPTION = "Так выглядят сообщения клиента. Правой кнопкой — настройки";
   private static final float PREVIEW_HIDDEN_PROGRESS_SENTINEL = -1.0F;
   private static final double MOUSE_X_DIVISOR = 2.0;
   private static final double MOUSE_Y_DIVISOR = 2.0;
   private static final String PREVIEW_HIT_ID = "preview";
   private static final int SUCCESS_COLOR = -11740828;
   private static final int ERROR_COLOR = -42414;
   private static final String SETTINGS_TITLE = "Уведомления";
   private static final String TIME_BAR_LABEL = "Полоска времени";
   private static final String TIME_BAR_KEY = "bar";
   private static final String DESCRIPTION_LABEL = "Описание";
   private static final String DESCRIPTION_KEY = "desc";
   private static final String SOUND_LABEL = "Звук";
   private static final String SOUND_KEY = "sound";
   private static final String MODULE_NOTIFICATION_LABEL = "Уведомления о модулях";
   private static final String MODULE_NOTIFICATION_KEY = "modules";

   @Override
   public List<sg.HudWidgetContextMenu.Option> createSettingsOptions() {
      return List.of(this.createBooleanOption(TIME_BAR_LABEL, TIME_BAR_KEY, true), this.createBooleanOption(DESCRIPTION_LABEL, DESCRIPTION_KEY, true), this.createBooleanOption(SOUND_LABEL, SOUND_KEY, false), this.createBooleanOption(MODULE_NOTIFICATION_LABEL, MODULE_NOTIFICATION_KEY, true));
   }

   @Override
   public void render(sg.UiRenderBackend backend) {
      sg.HudDragState dragState = this.getDragState();
      NotificationManager notificationManager = BritvaClient.getInstance().notifications;
      boolean showDescription = this.getBooleanPreference(DESCRIPTION_OPTION_KEY, true);
      boolean showTimeBar = this.getBooleanPreference(TIME_BAR_OPTION_KEY, true);
      this.cardRenderer.beginFrame();
      List<NotificationManager.Notification> notifications = notificationManager.getVisibleNotifications();

      for (NotificationManager.Notification notification : notifications) {
         boolean hasModuleStatus = notification.getModuleEnabledState() != null;
         sg.NotificationCardRenderer.Card card = this.cardRenderer
            .requestCard(notification.getId())
            .withIconAndColor(notification.getIconCode(), getTypeColor(notification.getType()))
            .withTitle(notification.getTitle())
            .withDescription(showDescription && !hasModuleStatus ? notification.getDescription() : "")
            .withProgress(showTimeBar ? notification.getRemainingLifetimeFraction() : HIDDEN_PROGRESS_SENTINEL)
            .withCopiedAtMillis(notification.getCopiedAtMillis());
         if (!notification.getActionText().isEmpty()) {
            card.withAction(notification.getActionText(), notification.getActionIconCode());
         }

         Boolean moduleStatus = notification.getModuleEnabledState();
         if (moduleStatus != null) {
            card.withModuleToggle(moduleStatus).disableTextSelection();
         }
      }

      if (notifications.isEmpty() && mc.screen instanceof ChatScreen) {
         this.cardRenderer
            .requestCard(PREVIEW_CARD_ID)
            .withIconAndColor(117, sg.UiTheme.accentColor)
            .withTitle(PREVIEW_TITLE)
            .withDescription(showDescription ? PREVIEW_DESCRIPTION : "")
            .withProgress(showTimeBar ? 1.0F : PREVIEW_HIDDEN_PROGRESS_SENTINEL)
            .disableInteractions();
      }

      float renderX = dragState.getRenderX();
      float renderY = dragState.getRenderY();
      this.renderScale = sg.HudRenderCoordinator.screenScale() * this.getAnimatedScale();
      float cardMouseX = Float.NaN;
      float cardMouseY = Float.NaN;
      boolean modalNoticeOpen = AlphaNoticeScreen.isOpen() || ChangelogScreen.isOpen();
      if (mc.screen != null && !modalNoticeOpen) {
         float screenMouseX = (float)(mc.mouseHandler.xpos() / MOUSE_X_DIVISOR);
         float screenMouseY = (float)(mc.mouseHandler.ypos() / MOUSE_Y_DIVISOR);
         if (!sg.HudEditor.getInstance().isPointerOverEditorControl(screenMouseX, screenMouseY)) {
            cardMouseX = renderX + (screenMouseX - renderX) / this.renderScale;
            cardMouseY = renderY + (screenMouseY - renderY) / this.renderScale;
         }
      }

      this.cardRenderer
         .render(backend, renderX, renderY, cardMouseX, cardMouseY, this.renderedSize);
      String hoveredCardId = this.cardRenderer.getHoveredCardId();
      notificationManager.pauseLifetimeWhileHovered(
         hoveredCardId != null && !hoveredCardId.equals(PREVIEW_HIT_ID)
            || sg.HudEditor.getInstance().isContextMenuFor(this)
      );
      dragState.resize(this.renderedSize[0], this.renderedSize[1]);
   }

   @Override
   public int getIconCode() {
      return 117;
   }

   @Override
   protected boolean hasVisibleContent() {
      if (!sg.HudRenderCoordinator.canRenderHud()) {
         return false;
      }

      NotificationManager notificationManager = BritvaClient.getInstance().notifications;
      return notificationManager.hasNotifications() || this.cardRenderer.hasCards() || mc.screen instanceof ChatScreen;
   }

   @Override
   public void renderImmediate() {
   }

   @Override
   public String[] hitTestNotification(float mouseX, float mouseY) {
      sg.HudDragState dragState = this.getDragState();
      float renderX = dragState.getRenderX();
      float renderY = dragState.getRenderY();
      sg.NotificationCardRenderer.Hit hit = this.cardRenderer
         .hitTest(
            renderX,
            renderX + (mouseX - renderX) / this.renderScale,
            renderY + (mouseY - renderY) / this.renderScale
         );
      return hit.id() == null ? null : new String[]{hit.id(), hit.part().name()};
   }

   private static int getTypeColor(NotificationManager.NotificationType type) {
      return switch (type) {
         case GOOD -> SUCCESS_COLOR;
         case WARN -> -13312;
         case BAD -> ERROR_COLOR;
         default -> sg.UiTheme.accentColor;
      };
   }

   @Override
   protected boolean bypassesElementSelection() {
      return true;
   }

   @Override
   protected boolean canHideWhenInactive() {
      return true;
   }

   @Override
   public boolean anchorsSettingsToBounds() {
      return true;
   }

   public Notifications() {
      super(MODULE_NAME, Category.Render, -1, DEFAULT_X, DEFAULT_Y, DEFAULT_WIDTH, DEFAULT_HEIGHT);
      NotificationManager.setHudController(this);
   }

   @Override
   public String getSettingsTitle() {
      return SETTINGS_TITLE;
   }

   @Override
   public void appendOutlineContour(
      sg.UiContourGeometry contour,
      float x,
      float y,
      float width,
      float height,
      float scale
   ) {
      this.cardRenderer.appendOutlineContour(contour, x, y, scale);
   }

   @Override
   public boolean areNotificationsVisible() {
      return this.isEnabled() && sg.HudRenderCoordinator.canRenderHud();
   }
}
