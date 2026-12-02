package net.minecraft.client.gui.screens.inventory;

import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.WritableBookContent;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BookViewScreen extends Screen {
   public static final int PAGE_INDICATOR_TEXT_Y_OFFSET = 16;
   public static final int PAGE_TEXT_X_OFFSET = 36;
   public static final int PAGE_TEXT_Y_OFFSET = 30;
   private static final int BACKGROUND_TEXTURE_WIDTH = 256;
   private static final int BACKGROUND_TEXTURE_HEIGHT = 256;
   public static final BookViewScreen.BookAccess EMPTY_ACCESS = new BookViewScreen.BookAccess(List.of());
   public static final ResourceLocation BOOK_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/book.png");
   protected static final int TEXT_WIDTH = 114;
   protected static final int TEXT_HEIGHT = 128;
   protected static final int IMAGE_WIDTH = 192;
   protected static final int IMAGE_HEIGHT = 192;
   private BookViewScreen.BookAccess bookAccess;
   private int currentPage;
   private List<FormattedCharSequence> cachedPageComponents = Collections.emptyList();
   private int cachedPage = -1;
   private Component pageMsg = CommonComponents.EMPTY;
   private PageButton forwardButton;
   private PageButton backButton;
   private final boolean playTurnSound;

   protected void closeScreen() {
      this.minecraft.setScreen(null);
   }

   public BookViewScreen(BookViewScreen.BookAccess arg0_mf45659d35d825ad3) {
      this(arg0_mf45659d35d825ad3, true);
   }

   @Override
   public boolean keyPressed(int arg0_mef2bb6d5d70f18b2, int arg1_mef2bb6d5d70f18b2, int arg2_mef2bb6d5d70f18b2) {
      if (super.keyPressed(arg0_mef2bb6d5d70f18b2, arg1_mef2bb6d5d70f18b2, arg2_mef2bb6d5d70f18b2)) {
         return true;
      }

      switch (arg0_mef2bb6d5d70f18b2) {
         case 266:
            this.backButton.onPress();
            return true;
         case 267:
            this.forwardButton.onPress();
            return true;
         default:
            return false;
      }
   }

   private int getNumPages() {
      return this.bookAccess.getPageCount();
   }

   @Override
   public void render(GuiGraphics arg0_md825f6c6c497b06f, int arg1_md825f6c6c497b06f, int arg2_md825f6c6c497b06f, float arg3_md825f6c6c497b06f) {
      super.render(arg0_md825f6c6c497b06f, arg1_md825f6c6c497b06f, arg2_md825f6c6c497b06f, arg3_md825f6c6c497b06f);
      int local5_1_md825f6c6c497b06f = (this.width - 192) / 2;
      int local6_2_md825f6c6c497b06f = 2;
      if (this.cachedPage != this.currentPage) {
         FormattedText local7_3_md825f6c6c497b06f = this.bookAccess.getPage(this.currentPage);
         this.cachedPageComponents = this.font.split(local7_3_md825f6c6c497b06f, 114);
         this.pageMsg = Component.translatable("book.pageIndicator", this.currentPage + 1, Math.max(this.getNumPages(), 1));
      }

      this.cachedPage = this.currentPage;
      int local7_5_md825f6c6c497b06f = this.font.width(this.pageMsg);
      arg0_md825f6c6c497b06f.drawString(this.font, this.pageMsg, local5_1_md825f6c6c497b06f - local7_5_md825f6c6c497b06f + 192 - 44, 18, 0, false);
      int local8_6_md825f6c6c497b06f = Math.min(14, this.cachedPageComponents.size());

      for (int local9_7_md825f6c6c497b06f = 0; local9_7_md825f6c6c497b06f < local8_6_md825f6c6c497b06f; local9_7_md825f6c6c497b06f++) {
         FormattedCharSequence local10_8_md825f6c6c497b06f = this.cachedPageComponents.get(local9_7_md825f6c6c497b06f);
         arg0_md825f6c6c497b06f.drawString(
            this.font, local10_8_md825f6c6c497b06f, local5_1_md825f6c6c497b06f + 36, 32 + local9_7_md825f6c6c497b06f * 9, 0, false
         );
      }

      Style local9_11_md825f6c6c497b06f = this.getClickedComponentStyleAt(arg1_md825f6c6c497b06f, arg2_md825f6c6c497b06f);
      if (local9_11_md825f6c6c497b06f != null) {
         arg0_md825f6c6c497b06f.renderComponentHoverEffect(this.font, local9_11_md825f6c6c497b06f, arg1_md825f6c6c497b06f, arg2_md825f6c6c497b06f);
      }
   }

   @Override
   public void renderBackground(GuiGraphics arg0_med46506f5ea38f27, int arg1_med46506f5ea38f27, int arg2_med46506f5ea38f27, float arg3_med46506f5ea38f27) {
      this.renderTransparentBackground(arg0_med46506f5ea38f27);
      arg0_med46506f5ea38f27.blit(RenderType::guiTextured, BOOK_LOCATION, (this.width - 192) / 2, 2, 0.0F, 0.0F, 192, 192, 256, 256);
   }

   public BookViewScreen() {
      this(EMPTY_ACCESS, false);
   }

   protected boolean forcePage(int arg0_m268d5b5e22e407e3) {
      return this.setPage(arg0_m268d5b5e22e407e3);
   }

   @Nullable
   public Style getClickedComponentStyleAt(double arg0_m9cbfdc917dff4115, double arg1_m9cbfdc917dff4115) {
      if (this.cachedPageComponents.isEmpty()) {
         return null;
      }

      int local5_2_m9cbfdc917dff4115 = Mth.floor(arg0_m9cbfdc917dff4115 - (this.width - 192) / 2 - 36.0);
      int local6_3_m9cbfdc917dff4115 = Mth.floor(arg1_m9cbfdc917dff4115 - 2.0 - 30.0);
      if (local5_2_m9cbfdc917dff4115 >= 0 && local6_3_m9cbfdc917dff4115 >= 0) {
         int local7_4_m9cbfdc917dff4115 = Math.min(14, this.cachedPageComponents.size());
         if (local5_2_m9cbfdc917dff4115 <= 114 && local6_3_m9cbfdc917dff4115 < 9 * local7_4_m9cbfdc917dff4115 + local7_4_m9cbfdc917dff4115) {
            int local8_5_m9cbfdc917dff4115 = local6_3_m9cbfdc917dff4115 / 9;
            if (local8_5_m9cbfdc917dff4115 >= 0 && local8_5_m9cbfdc917dff4115 < this.cachedPageComponents.size()) {
               FormattedCharSequence local9_6_m9cbfdc917dff4115 = this.cachedPageComponents.get(local8_5_m9cbfdc917dff4115);
               return this.minecraft.font.getSplitter().componentStyleAtWidth(local9_6_m9cbfdc917dff4115, local5_2_m9cbfdc917dff4115);
            } else {
               return null;
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   protected void pageBack() {
      if (this.currentPage > 0) {
         this.currentPage--;
      }

      this.updateButtonVisibility();
   }

   @Override
   protected void init() {
      this.createMenuControls();
      this.createPageControlButtons();
   }

   private void updateButtonVisibility() {
      this.forwardButton.visible = this.currentPage < this.getNumPages() - 1;
      this.backButton.visible = this.currentPage > 0;
   }

   protected void createPageControlButtons() {
      int local1_1_mefb697824130a84a = (this.width - 192) / 2;
      int local2_2_mefb697824130a84a = 2;
      this.forwardButton = this.addRenderableWidget(
         new PageButton(local1_1_mefb697824130a84a + 116, 159, true, arg0_m1f47e68e7a3a8a99 -> this.pageForward(), this.playTurnSound)
      );
      this.backButton = this.addRenderableWidget(
         new PageButton(local1_1_mefb697824130a84a + 43, 159, false, arg0_me20861bc4bfb311d -> this.pageBack(), this.playTurnSound)
      );
      this.updateButtonVisibility();
   }

   private BookViewScreen(BookViewScreen.BookAccess arg0_m381546b396fd5d49, boolean arg1_m381546b396fd5d49) {
      super(GameNarrator.NO_TITLE);
      this.bookAccess = arg0_m381546b396fd5d49;
      this.playTurnSound = arg1_m381546b396fd5d49;
   }

   protected void pageForward() {
      if (this.currentPage < this.getNumPages() - 1) {
         this.currentPage++;
      }

      this.updateButtonVisibility();
   }

   protected void createMenuControls() {
      this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_DONE, arg0_md8ac8d2e71970bbc -> this.onClose()).bounds(this.width / 2 - 100, 196, 200, 20).build()
      );
   }

   @Override
   public boolean handleComponentClicked(Style arg0_m28b2467f2296401b) {
      ClickEvent local2_1_m28b2467f2296401b = arg0_m28b2467f2296401b.getClickEvent();
      if (local2_1_m28b2467f2296401b == null) {
         return false;
      }

      if (local2_1_m28b2467f2296401b.getAction() == ClickEvent.Action.CHANGE_PAGE) {
         String local3_3_m28b2467f2296401b = local2_1_m28b2467f2296401b.getValue();

         try {
            int local4_4_m28b2467f2296401b = Integer.parseInt(local3_3_m28b2467f2296401b) - 1;
            return this.forcePage(local4_4_m28b2467f2296401b);
         } catch (Exception local4_7_m28b2467f2296401b) {
            return false;
         }
      } else {
         boolean local3_9_m28b2467f2296401b = super.handleComponentClicked(arg0_m28b2467f2296401b);
         if (local3_9_m28b2467f2296401b && local2_1_m28b2467f2296401b.getAction() == ClickEvent.Action.RUN_COMMAND) {
            this.closeScreen();
         }

         return local3_9_m28b2467f2296401b;
      }
   }

   public void setBookAccess(BookViewScreen.BookAccess arg0_m921e787094549d4b) {
      this.bookAccess = arg0_m921e787094549d4b;
      this.currentPage = Mth.clamp(this.currentPage, 0, arg0_m921e787094549d4b.getPageCount());
      this.updateButtonVisibility();
      this.cachedPage = -1;
   }

   @Override
   public boolean mouseClicked(double arg0_me49216e86e60a5b3, double arg1_me49216e86e60a5b3, int arg2_me49216e86e60a5b3) {
      if (arg2_me49216e86e60a5b3 == 0) {
         Style local6_1_me49216e86e60a5b3 = this.getClickedComponentStyleAt(arg0_me49216e86e60a5b3, arg1_me49216e86e60a5b3);
         if (local6_1_me49216e86e60a5b3 != null && this.handleComponentClicked(local6_1_me49216e86e60a5b3)) {
            return true;
         }
      }

      return super.mouseClicked(arg0_me49216e86e60a5b3, arg1_me49216e86e60a5b3, arg2_me49216e86e60a5b3);
   }

   public boolean setPage(int arg0_m8ebf9d42578a078f) {
      int local2_1_m8ebf9d42578a078f = Mth.clamp(arg0_m8ebf9d42578a078f, 0, this.bookAccess.getPageCount() - 1);
      if (local2_1_m8ebf9d42578a078f != this.currentPage) {
         this.currentPage = local2_1_m8ebf9d42578a078f;
         this.updateButtonVisibility();
         this.cachedPage = -1;
         return true;
      } else {
         return false;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public record BookAccess(List<Component> pages) {
      @Nullable
      public static BookViewScreen.BookAccess fromItem(ItemStack arg0_m5740992c39587ca0) {
         boolean local1_1_m5740992c39587ca0 = Minecraft.getInstance().isTextFilteringEnabled();
         WrittenBookContent local2_2_m5740992c39587ca0 = arg0_m5740992c39587ca0.get(DataComponents.WRITTEN_BOOK_CONTENT);
         if (local2_2_m5740992c39587ca0 != null) {
            return new BookViewScreen.BookAccess(local2_2_m5740992c39587ca0.getPages(local1_1_m5740992c39587ca0));
         }

         WritableBookContent local3_4_m5740992c39587ca0 = arg0_m5740992c39587ca0.get(DataComponents.WRITABLE_BOOK_CONTENT);
         return local3_4_m5740992c39587ca0 != null
            ? new BookViewScreen.BookAccess(
               local3_4_m5740992c39587ca0.getPages(local1_1_m5740992c39587ca0).map(Component::literal).map(Component.class::cast).toList()
            )
            : null;
      }

      public int getPageCount() {
         return this.pages.size();
      }

      public FormattedText getPage(int arg0_m320c118a24b7b0f5) {
         return arg0_m320c118a24b7b0f5 >= 0 && arg0_m320c118a24b7b0f5 < this.getPageCount() ? this.pages.get(arg0_m320c118a24b7b0f5) : FormattedText.EMPTY;
      }
   }
}
