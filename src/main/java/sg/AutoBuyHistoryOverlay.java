package sg;

import britva.client.event.Subscribe;
import britva.client.module.impl.player.AutoBuy;
import britva.client.render.GuiTransform;
import net.minecraft.client.Minecraft;
import org.joml.Vector2f;

public final class AutoBuyHistoryOverlay {
   private static final sg.AutoBuyHistoryOverlay INSTANCE = new sg.AutoBuyHistoryOverlay();
   private final sg.AutoBuyHistoryPanel historyPanel = new sg.AutoBuyHistoryPanel();
   private static final float PANEL_WIDTH = 150.0F;
   private static final float PANEL_GAP = 6.0F;
   private static final float PANEL_HEIGHT = 200.0F;
   private static final String SEARCH_TITLE = "Поиск";

   @Subscribe
   public void onMouseScroll(sg.ContainerOverlayEvents.Scroll event) {
      if (AutoBuy.isHistoryEnabled()) {
         String screenTitle = event.getScreen().getTitle().getString();
         if (this.shouldSkipScreen(screenTitle)) {
            return;
         }

         sg.AutoBuyHistoryOverlay.Rect panelRect = this.computeRect(event.getScreen().guiLeft(), event.getScreen().guiTop());
         Vector2f scaledMouse = GuiTransform.scaleMouse(event.getMouseX(), event.getMouseY());
         if (this.historyPanel
            .mouseScrolled(
               event.getScrollAmount(),
               scaledMouse.x,
               scaledMouse.y,
               panelRect.x(),
               panelRect.y(),
               panelRect.w(),
               panelRect.h(),
               panelRect.hudScale()
            )) {
            event.cancel();
         }
      }
   }

   @Subscribe
   public void onRender(sg.ContainerOverlayEvents.Render event) {
      if (AutoBuy.isHistoryEnabled()) {
         String screenTitle = event.getScreen().getTitle().getString();
         if (this.shouldSkipScreen(screenTitle)) {
            return;
         }

         sg.AutoBuyHistoryOverlay.Rect panelRect = this.computeRect(event.getScreen().guiLeft(), event.getScreen().guiTop());
         GuiTransform.push();

         try {
            Vector2f scaledMouse = GuiTransform.scaleMouse(event.getMouseX(), event.getMouseY());
            this.historyPanel
               .render(
                  event.getGraphics(),
                  panelRect.x(),
                  panelRect.y(),
                  panelRect.w(),
                  panelRect.h(),
                  scaledMouse.x,
                  scaledMouse.y,
                  panelRect.guiCoordinateScale(),
                  panelRect.hudScale()
               );
         } finally {
            GuiTransform.pop();
         }
      }
   }

   public static sg.AutoBuyHistoryOverlay getInstance() {
      return INSTANCE;
   }

   @Subscribe
   public void onMouseClick(sg.ContainerOverlayEvents.Click event) {
      if (AutoBuy.isHistoryEnabled()) {
         String screenTitle = event.getScreen().getTitle().getString();
         if (this.shouldSkipScreen(screenTitle)) {
            return;
         }

         sg.AutoBuyHistoryOverlay.Rect panelRect = this.computeRect(event.getScreen().guiLeft(), event.getScreen().guiTop());
         Vector2f scaledMouse = GuiTransform.scaleMouse(event.getMouseX(), event.getMouseY());
         if (this.historyPanel
            .mouseClicked(
               scaledMouse.x,
               scaledMouse.y,
               event.getButton(),
               panelRect.x(),
               panelRect.y(),
               panelRect.w(),
               panelRect.h(),
               panelRect.hudScale()
            )) {
            event.cancel();
         }
      }
   }

   private sg.AutoBuyHistoryOverlay.Rect computeRect(int guiLeft, int guiTop) {
      float guiScaleFactor = (float)Minecraft.getInstance().getWindow().getGuiScale() / 2.0F;
      float hudScale = sg.HudEditor.getInstance().getLocalHudScale();
      float panelWidth = PANEL_WIDTH * hudScale;
      float panelGap = PANEL_GAP * hudScale;
      float panelX = guiLeft * guiScaleFactor - panelWidth - panelGap;
      float panelY = guiTop * guiScaleFactor;
      float panelHeight = PANEL_HEIGHT * hudScale;
      return new sg.AutoBuyHistoryOverlay.Rect(
         panelX,
         panelY,
         panelWidth,
         panelHeight,
         guiScaleFactor,
         hudScale
      );
   }

   private boolean shouldSkipScreen(String title) {
      if (title == null || title.isEmpty()) {
         return true;
      } else {
         return !sg.AuctionScreenTitles.isAuctionTitle(title) ? true : title.contains(SEARCH_TITLE);
      }
   }

   private record Rect(float x, float y, float w, float h, float guiCoordinateScale, float hudScale) {
   }
}
