package sg;

import britva.client.bot.BotSession;
import britva.client.bot.BotSessionManager;
import britva.client.render.ColorUtils;
import britva.client.render.font.Fonts;
import britva.client.ui.theme.ThemeRenderer;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ChatComponent;

public final class BotChatTabs {
   private static final int ы = 4;
   private static final float у = 13.0F;
   private static final float floatValue2 = 3.0F;
   private static final float П = 4.0F;
   private static final float э = 3.0F;
   private static final ThemeRenderer themeRenderer = new ThemeRenderer();
   private static String selectedNick;
   private static final Animation scrollAnimation = new Animation(Easing.CUBIC_OUT, sg.BotChatTabs.SCROLL_ANIMATION_MILLIS);
   private static float targetScroll;
   private static final Map<String, Animation> selectionAnimations = new HashMap<>();
   private static final List<sg.BotChatTabs.Tab> tabs = new ArrayList<>();
   private static BotSession lastMainSession;
   private static final float TAB_TOP_HEIGHT = 13.0F;
   private static final float TAB_CHAT_GAP = 3.0F;
   private static final float MIN_TAB_Y = 5.0F;
   private static final float CLAMPED_TAB_Y = 5.0F;
   private static final float MAX_TAB_WIDTH = 96.0F;
   private static final float VIEWPORT_GAPS = 9.0F;
   private static final float VISIBLE_TAB_COUNT = 4.0F;
   private static final float VIEWPORT_TAB_COUNT = 4.0F;
   private static final float VIEWPORT_EXTRA_WIDTH = 9.0F;
   private static final float TABS_LEFT = 4.0F;
   private static final float CONTENT_TAB_GAP = 3.0F;
   private static final float LAST_CONTENT_GAP = 3.0F;
   private static final float SCROLLBAR_THRESHOLD = 0.5F;
   private static final float SCROLLBAR_TOP_OFFSET = 3.0F;
   private static final float SCROLLBAR_BACKGROUND_MARGIN = 1.5F;
   private static final float BACKGROUND_TAB_HEIGHT = 13.0F;
   private static final float BACKGROUND_EXTRA_WIDTH = 4.0F;
   private static final float BACKGROUND_CORNER_RADIUS = 4.0F;
   private static final float SCISSOR_TAB_HEIGHT = 13.0F;
   private static final float TAB_X_GAP = 3.0F;
   private static final String MAIN_TAB_LABEL = "основной";
   private static final float RENDER_TAB_HEIGHT = 13.0F;
   private static final float TAB_CORNER_RADIUS = 3.5F;
   private static final float LABEL_FONT_SIZE = 6.5F;
   private static final float TRUNCATION_FONT_SIZE = 6.5F;
   private static final float LABEL_HORIZONTAL_PADDING = 6.0F;
   private static final float LABEL_Y_OFFSET = 6.5F;
   private static final float HITBOX_TAB_HEIGHT = 13.0F;
   private static final float SCROLLBAR_Y_OFFSET = 3.0F;
   private static final float TRACK_CORNER_RADIUS = 0.5F;
   private static final float THUMB_CORNER_RADIUS = 0.5F;
   private static final float ACTIVE_BOT_FONT_SIZE = 6.5F;
   private static final float ACTIVE_BOT_RIGHT_MARGIN = 6.0F;
   private static final float ACTIVE_BOT_BOTTOM_MARGIN = 8.0F;
   private static final float SCROLL_STEP = 40.0F;
   private static final long SELECTION_ANIMATION_MILLIS = 200L;
   private static final long SCROLL_ANIMATION_MILLIS = 260L;

   private static void disableTabScissor() {
      RenderSystem.disableScissor();
   }

   public static BotSession getPlayableSelectedSession() {
      BotSession session = getSelectedSession();
      if (session == null) {
         return null;
      } else {
         return session.getPlayer() != null
               && session.getLevel() != null
               && session.getGameMode() != null
            ? session
            : null;
      }
   }

   private BotChatTabs() {
   }

   public static String getSelectedNick() {
      return selectedNick;
   }

   public static int getChatGuiTicks() {
      BotSession session = getSelectedSession();
      return session != null && session.getGui() != null
         ? session.getGui().getGuiTicks()
         : Minecraft.getInstance().gui.getGuiTicks();
   }

   public static boolean mouseScrolled(double mouseX, double mouseY, double scrollY) {
      if (tabs.isEmpty()) {
         return false;
      } else {
         sg.BotChatTabs.Tab firstTab = tabs.get(0);
         float top = firstTab.y() - 2.0F;
         float bottom = firstTab.y() + firstTab.h() + 2.0F;
         if (!(mouseY < top) && !(mouseY > bottom)) {
            targetScroll = targetScroll - (float)scrollY * SCROLL_STEP;
            return true;
         } else {
            return false;
         }
      }
   }

   public static void renderTabs(GuiGraphics graphics) {
      tabs.clear();
      List<BotSession> sessions = getOrderedSessions();
      if (sessions.size() >= 2) {
         Minecraft minecraft = Minecraft.getInstance();
         ChatComponent mainChat = minecraft.gui.getChat();
         ChatComponent selectedChat = getSelectedChat();
         float tabY = selectedChat.britvaTopY(graphics.guiHeight()) - TAB_TOP_HEIGHT - TAB_CHAT_GAP;
         if (tabY < MIN_TAB_Y) {
            tabY = CLAMPED_TAB_Y;
         }

         float chatWidth = (float)(mainChat.getWidth() * mainChat.getScale());
         float tabWidth = Math.min(MAX_TAB_WIDTH, (chatWidth - VIEWPORT_GAPS) / VISIBLE_TAB_COUNT);
         float viewportWidth = VIEWPORT_TAB_COUNT * tabWidth + VIEWPORT_EXTRA_WIDTH;
         float left = TABS_LEFT;
         float maxScroll = Math.max(
            0.0F, sessions.size() * (tabWidth + CONTENT_TAB_GAP) - LAST_CONTENT_GAP - viewportWidth
         );
         targetScroll = Math.max(0.0F, Math.min(maxScroll, targetScroll));
         scrollAnimation.animateTo(targetScroll);
         float scroll = scrollAnimation.getValue();
         boolean needsScrollbar = maxScroll > SCROLLBAR_THRESHOLD;
         float backgroundTop = needsScrollbar ? tabY - SCROLLBAR_TOP_OFFSET - SCROLLBAR_BACKGROUND_MARGIN : tabY - 2.0F;
         float backgroundHeight = tabY + BACKGROUND_TAB_HEIGHT + 2.0F - backgroundTop;
         sg.ShaderGuiDrawing.Rounded.draw(
            left - 2.0F,
            backgroundTop,
            viewportWidth + BACKGROUND_EXTRA_WIDTH,
            backgroundHeight,
            BACKGROUND_CORNER_RADIUS,
            ColorUtils.argb(0, 0, 0, 120)
         );
         enableTabScissor(left, tabY, left + viewportWidth, tabY + SCISSOR_TAB_HEIGHT);

         try {
            for (int index = 0; index < sessions.size(); index++) {
               BotSession session = sessions.get(index);
               float tabX = left
                  + index * (tabWidth + TAB_X_GAP)
                  - scroll;
               if (!(tabX + tabWidth < left - 1.0F)
                  && !(tabX > left + viewportWidth + 1.0F)) {
                  boolean mainTab = index == 0;
                  String nick = session.getNickname();
                  String label = mainTab ? MAIN_TAB_LABEL : nick;
                  boolean selected = mainTab ? selectedNick == null : nick.equalsIgnoreCase(selectedNick);
                  Animation selectionAnimation = selectionAnimations.computeIfAbsent(nick, animationNickKey -> {
                     Animation animation = new Animation(Easing.SINE_IN_OUT, SELECTION_ANIMATION_MILLIS);
                     animation.snapTo(selected ? 1.0F : 0.0F);
                     return animation;
                  });
                  selectionAnimation.animateTo(selected ? 1.0F : 0.0F);
                  float selectionProgress = selectionAnimation.getValue();
                  int backgroundColor = ColorUtils.lerp(ColorUtils.argb(255, 255, 255, 18), themeRenderer.accentColor(210), selectionProgress);
                  sg.ShaderGuiDrawing.Rounded.draw(
                     tabX, tabY, tabWidth, RENDER_TAB_HEIGHT, TAB_CORNER_RADIUS, backgroundColor
                  );
                  int labelColor = ColorUtils.lerp(
                     ColorUtils.argb(200, 200, 200, 220), ColorUtils.argb(255, 255, 255, 255), selectionProgress
                  );
                  Fonts.SUS_MEDIUM
                     .get(LABEL_FONT_SIZE)
                     .drawStringCenteredBoth(
                        truncateLabel(label, TRUNCATION_FONT_SIZE, tabWidth - LABEL_HORIZONTAL_PADDING),
                        tabX + tabWidth / 2.0F,
                        tabY + LABEL_Y_OFFSET,
                        labelColor
                     );
                  tabs.add(
                     new sg.BotChatTabs.Tab(
                        mainTab ? null : nick,
                        label,
                        tabX,
                        tabY,
                        tabWidth,
                        HITBOX_TAB_HEIGHT
                     )
                  );
               }
            }
         } finally {
            disableTabScissor();
         }

         if (needsScrollbar) {
            float scrollbarY = tabY - SCROLLBAR_Y_OFFSET;
            sg.ShaderGuiDrawing.Rounded.draw(
               left, scrollbarY, viewportWidth, 1.0F, TRACK_CORNER_RADIUS, ColorUtils.argb(255, 255, 255, 30)
            );
            float thumbWidth = viewportWidth
               * (viewportWidth / (viewportWidth + maxScroll));
            float thumbX = left
               + (viewportWidth - thumbWidth)
                  * (maxScroll == 0.0F ? 0.0F : scroll / maxScroll);
            sg.ShaderGuiDrawing.Rounded.draw(
               thumbX, scrollbarY, thumbWidth, 1.0F, THUMB_CORNER_RADIUS, themeRenderer.accentColor(200)
            );
         }
      }
   }

   public static void onChatScreenRemoved() {
   }

   public static boolean mouseClicked(double mouseX, double mouseY) {
      for (sg.BotChatTabs.Tab tab : tabs) {
         if (mouseX >= tab.x()
            && mouseX <= tab.x() + tab.w()
            && mouseY >= tab.y()
            && mouseY <= tab.y() + tab.h()) {
            selectedNick = tab.nick();
            return true;
         }
      }

      return false;
   }

   private static void enableTabScissor(float left, float top, float right, float bottom) {
      Window window = Minecraft.getInstance().getWindow();
      float guiScale = (float)window.getGuiScale();
      int pixelX = (int)Math.floor(left * guiScale);
      int pixelY = (int)Math.floor(window.getHeight() - bottom * guiScale);
      int pixelWidth = (int)Math.ceil(right * guiScale) - pixelX;
      int pixelHeight = (int)Math.ceil(bottom * guiScale)
         - (int)Math.floor(top * guiScale);
      RenderSystem.enableScissor(
         pixelX, pixelY, Math.max(0, pixelWidth), Math.max(0, pixelHeight)
      );
   }

   public static void renderSelectedBotLabel(GuiGraphics graphics) {
      BotSession session = getSelectedSession();
      if (session != null) {
         String label = "пишешь от " + session.getNickname();
         float fontSize = ACTIVE_BOT_FONT_SIZE;
         float labelWidth = Fonts.SUS_MEDIUM.get(fontSize).stringWidth(label);
         float screenWidth = graphics.guiWidth();
         float screenHeight = graphics.guiHeight();
         Fonts.SUS_MEDIUM
            .get(fontSize)
            .drawStringVerticallyCentered(
               label,
               screenWidth - labelWidth - ACTIVE_BOT_RIGHT_MARGIN,
               screenHeight - ACTIVE_BOT_BOTTOM_MARGIN,
               themeRenderer.accentColor(230)
            );
      }
   }

   private static List<BotSession> getOrderedSessions() {
      List<BotSession> sessions = new ArrayList<>();

      try {
         BotSession mainSession = BotSessionManager.getInstance().getControlledSession();
         if (mainSession != null) {
            sessions.add(mainSession);
         }

         for (BotSession session : BotSessionManager.getInstance().getSessions()) {
            if (session != mainSession) {
               sessions.add(session);
            }
         }
      } catch (Throwable var4) {
      }

      return sessions;
   }

   public static ChatComponent getSelectedChat() {
      syncMainSession();
      Minecraft minecraft = Minecraft.getInstance();
      ChatComponent mainChat = minecraft.gui.getChat();
      if (selectedNick == null) {
         return mainChat;
      }

      for (BotSession session : getOrderedSessions()) {
         if (selectedNick.equalsIgnoreCase(session.getNickname())) {
            ChatComponent botChat = session.getGui() == null
               ? null
               : session.getGui().getChat();
            if (botChat != null) {
               return botChat;
            }
         }
      }

      selectedNick = null;
      return mainChat;
   }

   public static BotSession getSelectedSession() {
      if (selectedNick == null) {
         return null;
      }

      for (BotSession session : getOrderedSessions()) {
         if (selectedNick.equalsIgnoreCase(session.getNickname())) {
            return session;
         }
      }

      return null;
   }

   private static void syncMainSession() {
      BotSession mainSession;
      try {
         mainSession = BotSessionManager.getInstance().getControlledSession();
      } catch (Throwable failure) {
         return;
      }

      if (mainSession != lastMainSession) {
         lastMainSession = mainSession;
         selectedNick = null;
      }
   }

   private static String truncateLabel(String text, float fontSize, float maxWidth) {
      if (Fonts.SUS_MEDIUM.get(fontSize).stringWidth(text) <= maxWidth) {
         return text;
      }

      StringBuilder truncated = new StringBuilder();

      for (int index = 0;
         index < text.length()
            && !(
               Fonts.SUS_MEDIUM
                     .get(fontSize)
                     .stringWidth(truncated.toString() + text.charAt(index) + "..")
                  > maxWidth
            );
         index++
      ) {
         truncated.append(text.charAt(index));
      }

      return truncated + "..";
   }

   private record Tab(String nick, String label, float x, float y, float w, float h) {
   }
}
