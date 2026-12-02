package net.minecraft.client.gui.screens.inventory;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.Arrays;
import java.util.List;
import java.util.ListIterator;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.StringSplitter;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.font.TextFieldHelper;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.protocol.game.ServerboundEditBookPacket;
import net.minecraft.server.network.Filterable;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.StringUtil;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.WritableBookContent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.apache.commons.lang3.mutable.MutableInt;

@OnlyIn(Dist.CLIENT)
public class BookEditScreen extends Screen {
   private static final int TEXT_WIDTH = 114;
   private static final int TEXT_HEIGHT = 128;
   private static final int IMAGE_WIDTH = 192;
   private static final int IMAGE_HEIGHT = 192;
   private static final int BACKGROUND_TEXTURE_WIDTH = 256;
   private static final int BACKGROUND_TEXTURE_HEIGHT = 256;
   private static final Component EDIT_TITLE_LABEL = Component.translatable("book.editTitle");
   private static final Component FINALIZE_WARNING_LABEL = Component.translatable("book.finalizeWarning");
   private static final FormattedCharSequence BLACK_CURSOR = FormattedCharSequence.forward("_", Style.EMPTY.withColor(ChatFormatting.BLACK));
   private static final FormattedCharSequence GRAY_CURSOR = FormattedCharSequence.forward("_", Style.EMPTY.withColor(ChatFormatting.GRAY));
   private final Player owner;
   private final ItemStack book;
   private boolean isModified;
   private boolean isSigning;
   private int frameTick;
   private int currentPage;
   private final List<String> pages = Lists.newArrayList();
   private String title = "";
   private final TextFieldHelper pageEdit = new TextFieldHelper(
      this::getCurrentPageText,
      this::setCurrentPageText,
      this::getClipboard,
      this::setClipboard,
      arg0_mfaef8bcbf710ce13 -> arg0_mfaef8bcbf710ce13.length() < 1024 && this.font.wordWrapHeight(arg0_mfaef8bcbf710ce13, 114) <= 128
   );
   private final TextFieldHelper titleEdit = new TextFieldHelper(
      () -> this.title,
      arg0_ma09422581a9cd59f -> this.title = arg0_ma09422581a9cd59f,
      this::getClipboard,
      this::setClipboard,
      arg0_m75da23b866feb7dd -> arg0_m75da23b866feb7dd.length() < 16
   );
   private long lastClickTime;
   private int lastIndex = -1;
   private PageButton forwardButton;
   private PageButton backButton;
   private Button doneButton;
   private Button signButton;
   private Button finalizeButton;
   private Button cancelButton;
   private final InteractionHand hand;
   @Nullable
   private BookEditScreen.DisplayCache displayCache = BookEditScreen.DisplayCache.EMPTY;
   private Component pageMsg = CommonComponents.EMPTY;
   private final Component ownerText;

   @Override
   protected void init() {
      this.clearDisplayCache();
      this.signButton = this.addRenderableWidget(Button.builder(Component.translatable("book.signButton"), arg0_mb88cabebab17efdd -> {
         this.isSigning = true;
         this.updateButtonVisibility();
      }).bounds(this.width / 2 - 100, 196, 98, 20).build());
      this.doneButton = this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, arg0_mc66269248ff39a4f -> {
         this.minecraft.setScreen(null);
         this.saveChanges(false);
      }).bounds(this.width / 2 + 2, 196, 98, 20).build());
      this.finalizeButton = this.addRenderableWidget(Button.builder(Component.translatable("book.finalizeButton"), arg0_m4fbb8fd4b4b2b860 -> {
         if (this.isSigning) {
            this.saveChanges(true);
            this.minecraft.setScreen(null);
         }
      }).bounds(this.width / 2 - 100, 196, 98, 20).build());
      this.cancelButton = this.addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, arg0_mb57e4cd5df0d6c9a -> {
         if (this.isSigning) {
            this.isSigning = false;
         }

         this.updateButtonVisibility();
      }).bounds(this.width / 2 + 2, 196, 98, 20).build());
      int local1_1_ma8bfaa6fbd9cda73 = (this.width - 192) / 2;
      int local2_2_ma8bfaa6fbd9cda73 = 2;
      this.forwardButton = this.addRenderableWidget(
         new PageButton(local1_1_ma8bfaa6fbd9cda73 + 116, 159, true, arg0_mdc804b96a1258aa7 -> this.pageForward(), true)
      );
      this.backButton = this.addRenderableWidget(new PageButton(local1_1_ma8bfaa6fbd9cda73 + 43, 159, false, arg0_mc7b4e56bb43458cb -> this.pageBack(), true));
      this.updateButtonVisibility();
   }

   @Override
   public boolean mouseClicked(double arg0_m99ba9e83f67ab98b, double arg1_m99ba9e83f67ab98b, int arg2_m99ba9e83f67ab98b) {
      if (super.mouseClicked(arg0_m99ba9e83f67ab98b, arg1_m99ba9e83f67ab98b, arg2_m99ba9e83f67ab98b)) {
         return true;
      }

      if (arg2_m99ba9e83f67ab98b == 0) {
         long local6_2_m99ba9e83f67ab98b = Util.getMillis();
         BookEditScreen.DisplayCache local8_3_m99ba9e83f67ab98b = this.getDisplayCache();
         int local9_4_m99ba9e83f67ab98b = local8_3_m99ba9e83f67ab98b.getIndexAtPosition(
            this.font, this.convertScreenToLocal(new BookEditScreen.Pos2i((int)arg0_m99ba9e83f67ab98b, (int)arg1_m99ba9e83f67ab98b))
         );
         if (local9_4_m99ba9e83f67ab98b >= 0) {
            if (local9_4_m99ba9e83f67ab98b != this.lastIndex || local6_2_m99ba9e83f67ab98b - this.lastClickTime >= 250L) {
               this.pageEdit.setCursorPos(local9_4_m99ba9e83f67ab98b, Screen.hasShiftDown());
            } else if (!this.pageEdit.isSelecting()) {
               this.selectWord(local9_4_m99ba9e83f67ab98b);
            } else {
               this.pageEdit.selectAll();
            }

            this.clearDisplayCache();
         }

         this.lastIndex = local9_4_m99ba9e83f67ab98b;
         this.lastClickTime = local6_2_m99ba9e83f67ab98b;
      }

      return true;
   }

   private void appendPageToBook() {
      if (this.getNumPages() < 100) {
         this.pages.add("");
         this.isModified = true;
      }
   }

   private void keyEnd() {
      if (Screen.hasControlDown()) {
         this.pageEdit.setCursorToEnd(Screen.hasShiftDown());
      } else {
         BookEditScreen.DisplayCache local1_2_m8aa71bb482f3e815 = this.getDisplayCache();
         int local2_3_m8aa71bb482f3e815 = this.pageEdit.getCursorPos();
         int local3_4_m8aa71bb482f3e815 = local1_2_m8aa71bb482f3e815.findLineEnd(local2_3_m8aa71bb482f3e815);
         this.pageEdit.setCursorPos(local3_4_m8aa71bb482f3e815, Screen.hasShiftDown());
      }
   }

   private void keyHome() {
      if (Screen.hasControlDown()) {
         this.pageEdit.setCursorToStart(Screen.hasShiftDown());
      } else {
         int local1_2_mb8c4a4e9be711648 = this.pageEdit.getCursorPos();
         int local2_3_mb8c4a4e9be711648 = this.getDisplayCache().findLineStart(local1_2_mb8c4a4e9be711648);
         this.pageEdit.setCursorPos(local2_3_mb8c4a4e9be711648, Screen.hasShiftDown());
      }
   }

   private void changeLine(int arg0_m37a83ebed78891a1) {
      int local2_1_m37a83ebed78891a1 = this.pageEdit.getCursorPos();
      int local3_2_m37a83ebed78891a1 = this.getDisplayCache().changeLine(local2_1_m37a83ebed78891a1, arg0_m37a83ebed78891a1);
      this.pageEdit.setCursorPos(local3_2_m37a83ebed78891a1, Screen.hasShiftDown());
   }

   private void clearDisplayCache() {
      this.displayCache = null;
   }

   private boolean bookKeyPressed(int arg0_mecde989ca89e14cd, int arg1_mecde989ca89e14cd, int arg2_mecde989ca89e14cd) {
      if (Screen.isSelectAll(arg0_mecde989ca89e14cd)) {
         this.pageEdit.selectAll();
         return true;
      }

      if (Screen.isCopy(arg0_mecde989ca89e14cd)) {
         this.pageEdit.copy();
         return true;
      }

      if (Screen.isPaste(arg0_mecde989ca89e14cd)) {
         this.pageEdit.paste();
         return true;
      }

      if (Screen.isCut(arg0_mecde989ca89e14cd)) {
         this.pageEdit.cut();
         return true;
      }

      TextFieldHelper.CursorStep local4_7_mecde989ca89e14cd = Screen.hasControlDown() ? TextFieldHelper.CursorStep.WORD : TextFieldHelper.CursorStep.CHARACTER;
      switch (arg0_mecde989ca89e14cd) {
         case 257:
         case 335:
            this.pageEdit.insertText("\n");
            return true;
         case 259:
            this.pageEdit.removeFromCursor(-1, local4_7_mecde989ca89e14cd);
            return true;
         case 261:
            this.pageEdit.removeFromCursor(1, local4_7_mecde989ca89e14cd);
            return true;
         case 262:
            this.pageEdit.moveBy(1, Screen.hasShiftDown(), local4_7_mecde989ca89e14cd);
            return true;
         case 263:
            this.pageEdit.moveBy(-1, Screen.hasShiftDown(), local4_7_mecde989ca89e14cd);
            return true;
         case 264:
            this.keyDown();
            return true;
         case 265:
            this.keyUp();
            return true;
         case 266:
            this.backButton.onPress();
            return true;
         case 267:
            this.forwardButton.onPress();
            return true;
         case 268:
            this.keyHome();
            return true;
         case 269:
            this.keyEnd();
            return true;
         default:
            return false;
      }
   }

   private void updateLocalCopy() {
      this.book.set(DataComponents.WRITABLE_BOOK_CONTENT, new WritableBookContent(this.pages.stream().map(Filterable::passThrough).toList()));
   }

   private void pageBack() {
      if (this.currentPage > 0) {
         this.currentPage--;
      }

      this.updateButtonVisibility();
      this.clearDisplayCacheAfterPageChange();
   }

   private void clearDisplayCacheAfterPageChange() {
      this.pageEdit.setCursorToEnd();
      this.clearDisplayCache();
   }

   @Override
   public void renderBackground(GuiGraphics arg0_m0477466b7b0d5259, int arg1_m0477466b7b0d5259, int arg2_m0477466b7b0d5259, float arg3_m0477466b7b0d5259) {
      this.renderTransparentBackground(arg0_m0477466b7b0d5259);
      arg0_m0477466b7b0d5259.blit(RenderType::guiTextured, BookViewScreen.BOOK_LOCATION, (this.width - 192) / 2, 2, 0.0F, 0.0F, 192, 192, 256, 256);
   }

   private void keyUp() {
      this.changeLine(-1);
   }

   @Override
   public boolean mouseDragged(
      double arg0_m0c6cb18aad60597e, double arg1_m0c6cb18aad60597e, int arg2_m0c6cb18aad60597e, double arg3_m0c6cb18aad60597e, double arg4_m0c6cb18aad60597e
   ) {
      if (super.mouseDragged(arg0_m0c6cb18aad60597e, arg1_m0c6cb18aad60597e, arg2_m0c6cb18aad60597e, arg3_m0c6cb18aad60597e, arg4_m0c6cb18aad60597e)) {
         return true;
      }

      if (arg2_m0c6cb18aad60597e == 0) {
         BookEditScreen.DisplayCache local10_2_m0c6cb18aad60597e = this.getDisplayCache();
         int local11_3_m0c6cb18aad60597e = local10_2_m0c6cb18aad60597e.getIndexAtPosition(
            this.font, this.convertScreenToLocal(new BookEditScreen.Pos2i((int)arg0_m0c6cb18aad60597e, (int)arg1_m0c6cb18aad60597e))
         );
         this.pageEdit.setCursorPos(local11_3_m0c6cb18aad60597e, true);
         this.clearDisplayCache();
      }

      return true;
   }

   private void renderHighlight(GuiGraphics arg0_md6a0cea6049b2000, Rect2i[] arg1_md6a0cea6049b2000) {
      for (Rect2i local6_2_md6a0cea6049b2000 : arg1_md6a0cea6049b2000) {
         int local7_3_md6a0cea6049b2000 = local6_2_md6a0cea6049b2000.getX();
         int local8_4_md6a0cea6049b2000 = local6_2_md6a0cea6049b2000.getY();
         int local9_5_md6a0cea6049b2000 = local7_3_md6a0cea6049b2000 + local6_2_md6a0cea6049b2000.getWidth();
         int local10_6_md6a0cea6049b2000 = local8_4_md6a0cea6049b2000 + local6_2_md6a0cea6049b2000.getHeight();
         arg0_md6a0cea6049b2000.fill(
            RenderType.guiTextHighlight(),
            local7_3_md6a0cea6049b2000,
            local8_4_md6a0cea6049b2000,
            local9_5_md6a0cea6049b2000,
            local10_6_md6a0cea6049b2000,
            -16776961
         );
      }
   }

   private Rect2i createSelection(BookEditScreen.Pos2i arg0_m83433012c17d8fbc, BookEditScreen.Pos2i arg1_m83433012c17d8fbc) {
      BookEditScreen.Pos2i local3_1_m83433012c17d8fbc = this.convertLocalToScreen(arg0_m83433012c17d8fbc);
      BookEditScreen.Pos2i local4_2_m83433012c17d8fbc = this.convertLocalToScreen(arg1_m83433012c17d8fbc);
      int local5_3_m83433012c17d8fbc = Math.min(local3_1_m83433012c17d8fbc.x, local4_2_m83433012c17d8fbc.x);
      int local6_4_m83433012c17d8fbc = Math.max(local3_1_m83433012c17d8fbc.x, local4_2_m83433012c17d8fbc.x);
      int local7_5_m83433012c17d8fbc = Math.min(local3_1_m83433012c17d8fbc.y, local4_2_m83433012c17d8fbc.y);
      int local8_6_m83433012c17d8fbc = Math.max(local3_1_m83433012c17d8fbc.y, local4_2_m83433012c17d8fbc.y);
      return new Rect2i(
         local5_3_m83433012c17d8fbc,
         local7_5_m83433012c17d8fbc,
         local6_4_m83433012c17d8fbc - local5_3_m83433012c17d8fbc,
         local8_6_m83433012c17d8fbc - local7_5_m83433012c17d8fbc
      );
   }

   private BookEditScreen.Pos2i convertLocalToScreen(BookEditScreen.Pos2i arg0_m3a03919ade7ba08e) {
      return new BookEditScreen.Pos2i(arg0_m3a03919ade7ba08e.x + (this.width - 192) / 2 + 36, arg0_m3a03919ade7ba08e.y + 32);
   }

   @Override
   public void tick() {
      super.tick();
      this.frameTick++;
   }

   private BookEditScreen.Pos2i convertScreenToLocal(BookEditScreen.Pos2i arg0_m2e97ae38ffd14bef) {
      return new BookEditScreen.Pos2i(arg0_m2e97ae38ffd14bef.x - (this.width - 192) / 2 - 36, arg0_m2e97ae38ffd14bef.y - 32);
   }

   @Override
   public boolean keyPressed(int arg0_m625455618f335055, int arg1_m625455618f335055, int arg2_m625455618f335055) {
      if (super.keyPressed(arg0_m625455618f335055, arg1_m625455618f335055, arg2_m625455618f335055)) {
         return true;
      } else if (this.isSigning) {
         return this.titleKeyPressed(arg0_m625455618f335055, arg1_m625455618f335055, arg2_m625455618f335055);
      } else {
         boolean local4_3_m625455618f335055 = this.bookKeyPressed(arg0_m625455618f335055, arg1_m625455618f335055, arg2_m625455618f335055);
         if (local4_3_m625455618f335055) {
            this.clearDisplayCache();
            return true;
         } else {
            return false;
         }
      }
   }

   private String getClipboard() {
      return this.minecraft != null ? TextFieldHelper.getClipboardContents(this.minecraft) : "";
   }

   @Override
   public void render(GuiGraphics arg0_mc99a6cb6c0f82f2d, int arg1_mc99a6cb6c0f82f2d, int arg2_mc99a6cb6c0f82f2d, float arg3_mc99a6cb6c0f82f2d) {
      super.render(arg0_mc99a6cb6c0f82f2d, arg1_mc99a6cb6c0f82f2d, arg2_mc99a6cb6c0f82f2d, arg3_mc99a6cb6c0f82f2d);
      this.setFocused(null);
      int local5_1_mc99a6cb6c0f82f2d = (this.width - 192) / 2;
      int local6_2_mc99a6cb6c0f82f2d = 2;
      if (this.isSigning) {
         boolean local7_5_mc99a6cb6c0f82f2d = this.frameTick / 6 % 2 == 0;
         FormattedCharSequence local8_8_mc99a6cb6c0f82f2d = FormattedCharSequence.composite(
            FormattedCharSequence.forward(this.title, Style.EMPTY), local7_5_mc99a6cb6c0f82f2d ? BLACK_CURSOR : GRAY_CURSOR
         );
         int local9_9_mc99a6cb6c0f82f2d = this.font.width(EDIT_TITLE_LABEL);
         arg0_mc99a6cb6c0f82f2d.drawString(this.font, EDIT_TITLE_LABEL, local5_1_mc99a6cb6c0f82f2d + 36 + (114 - local9_9_mc99a6cb6c0f82f2d) / 2, 34, 0, false);
         int local10_10_mc99a6cb6c0f82f2d = this.font.width(local8_8_mc99a6cb6c0f82f2d);
         arg0_mc99a6cb6c0f82f2d.drawString(
            this.font, local8_8_mc99a6cb6c0f82f2d, local5_1_mc99a6cb6c0f82f2d + 36 + (114 - local10_10_mc99a6cb6c0f82f2d) / 2, 50, 0, false
         );
         int local11_11_mc99a6cb6c0f82f2d = this.font.width(this.ownerText);
         arg0_mc99a6cb6c0f82f2d.drawString(this.font, this.ownerText, local5_1_mc99a6cb6c0f82f2d + 36 + (114 - local11_11_mc99a6cb6c0f82f2d) / 2, 60, 0, false);
         arg0_mc99a6cb6c0f82f2d.drawWordWrap(this.font, FINALIZE_WARNING_LABEL, local5_1_mc99a6cb6c0f82f2d + 36, 82, 114, 0, false);
      } else {
         int local7_14_mc99a6cb6c0f82f2d = this.font.width(this.pageMsg);
         arg0_mc99a6cb6c0f82f2d.drawString(this.font, this.pageMsg, local5_1_mc99a6cb6c0f82f2d - local7_14_mc99a6cb6c0f82f2d + 192 - 44, 18, 0, false);
         BookEditScreen.DisplayCache local8_15_mc99a6cb6c0f82f2d = this.getDisplayCache();

         for (BookEditScreen.LineInfo local12_17_mc99a6cb6c0f82f2d : local8_15_mc99a6cb6c0f82f2d.lines) {
            arg0_mc99a6cb6c0f82f2d.drawString(
               this.font, local12_17_mc99a6cb6c0f82f2d.asComponent, local12_17_mc99a6cb6c0f82f2d.x, local12_17_mc99a6cb6c0f82f2d.y, -16777216, false
            );
         }

         this.renderHighlight(arg0_mc99a6cb6c0f82f2d, local8_15_mc99a6cb6c0f82f2d.selection);
         this.renderCursor(arg0_mc99a6cb6c0f82f2d, local8_15_mc99a6cb6c0f82f2d.cursor, local8_15_mc99a6cb6c0f82f2d.cursorAtEnd);
      }
   }

   private void keyDown() {
      this.changeLine(1);
   }

   private BookEditScreen.DisplayCache getDisplayCache() {
      if (this.displayCache == null) {
         this.displayCache = this.rebuildDisplayCache();
         this.pageMsg = Component.translatable("book.pageIndicator", this.currentPage + 1, this.getNumPages());
      }

      return this.displayCache;
   }

   private boolean titleKeyPressed(int arg0_m02a91e42faf027ba, int arg1_m02a91e42faf027ba, int arg2_m02a91e42faf027ba) {
      switch (arg0_m02a91e42faf027ba) {
         case 257:
         case 335:
            if (!this.title.isEmpty()) {
               this.saveChanges(true);
               this.minecraft.setScreen(null);
            }

            return true;
         case 259:
            this.titleEdit.removeCharsFromCursor(-1);
            this.updateButtonVisibility();
            this.isModified = true;
            return true;
         default:
            return false;
      }
   }

   private void updateButtonVisibility() {
      this.backButton.visible = !this.isSigning && this.currentPage > 0;
      this.forwardButton.visible = !this.isSigning;
      this.doneButton.visible = !this.isSigning;
      this.signButton.visible = !this.isSigning;
      this.cancelButton.visible = this.isSigning;
      this.finalizeButton.visible = this.isSigning;
      this.finalizeButton.active = !StringUtil.isBlank(this.title);
   }

   private void saveChanges(boolean arg0_mce46226c04453838) {
      if (this.isModified) {
         this.eraseEmptyTrailingPages();
         this.updateLocalCopy();
         int local2_3_mce46226c04453838 = this.hand == InteractionHand.MAIN_HAND ? this.owner.getInventory().selected : 40;
         this.minecraft
            .getConnection()
            .send(
               new ServerboundEditBookPacket(local2_3_mce46226c04453838, this.pages, arg0_mce46226c04453838 ? Optional.of(this.title.trim()) : Optional.empty())
            );
      }
   }

   private void eraseEmptyTrailingPages() {
      ListIterator<String> local1_1_m200b7c69511a2ef5 = this.pages.listIterator(this.pages.size());

      while (local1_1_m200b7c69511a2ef5.hasPrevious() && local1_1_m200b7c69511a2ef5.previous().isEmpty()) {
         local1_1_m200b7c69511a2ef5.remove();
      }
   }

   private int getNumPages() {
      return this.pages.size();
   }

   public BookEditScreen(
      Player arg0_m09aa1be23037e09e, ItemStack arg1_m09aa1be23037e09e, InteractionHand arg2_m09aa1be23037e09e, WritableBookContent arg3_m09aa1be23037e09e
   ) {
      super(GameNarrator.NO_TITLE);
      this.owner = arg0_m09aa1be23037e09e;
      this.book = arg1_m09aa1be23037e09e;
      this.hand = arg2_m09aa1be23037e09e;
      arg3_m09aa1be23037e09e.getPages(Minecraft.getInstance().isTextFilteringEnabled()).forEach(this.pages::add);
      if (this.pages.isEmpty()) {
         this.pages.add("");
      }

      this.ownerText = Component.translatable("book.byAuthor", arg0_m09aa1be23037e09e.getName()).withStyle(ChatFormatting.DARK_GRAY);
   }

   static int findLineFromPos(int[] arg0_md4b4145dbb147a5b, int arg1_md4b4145dbb147a5b) {
      int local2_1_md4b4145dbb147a5b = Arrays.binarySearch(arg0_md4b4145dbb147a5b, arg1_md4b4145dbb147a5b);
      return local2_1_md4b4145dbb147a5b < 0 ? -(local2_1_md4b4145dbb147a5b + 2) : local2_1_md4b4145dbb147a5b;
   }

   private String getCurrentPageText() {
      return this.currentPage >= 0 && this.currentPage < this.pages.size() ? this.pages.get(this.currentPage) : "";
   }

   private void pageForward() {
      if (this.currentPage < this.getNumPages() - 1) {
         this.currentPage++;
      } else {
         this.appendPageToBook();
         if (this.currentPage < this.getNumPages() - 1) {
            this.currentPage++;
         }
      }

      this.updateButtonVisibility();
      this.clearDisplayCacheAfterPageChange();
   }

   private Rect2i createPartialLineSelection(
      String arg0_maf192d81899b6a87,
      StringSplitter arg1_maf192d81899b6a87,
      int arg2_maf192d81899b6a87,
      int arg3_maf192d81899b6a87,
      int arg4_maf192d81899b6a87,
      int arg5_maf192d81899b6a87
   ) {
      String local7_1_maf192d81899b6a87 = arg0_maf192d81899b6a87.substring(arg5_maf192d81899b6a87, arg2_maf192d81899b6a87);
      String local8_2_maf192d81899b6a87 = arg0_maf192d81899b6a87.substring(arg5_maf192d81899b6a87, arg3_maf192d81899b6a87);
      BookEditScreen.Pos2i local9_3_maf192d81899b6a87 = new BookEditScreen.Pos2i(
         (int)arg1_maf192d81899b6a87.stringWidth(local7_1_maf192d81899b6a87), arg4_maf192d81899b6a87
      );
      BookEditScreen.Pos2i local10_4_maf192d81899b6a87 = new BookEditScreen.Pos2i(
         (int)arg1_maf192d81899b6a87.stringWidth(local8_2_maf192d81899b6a87), arg4_maf192d81899b6a87 + 9
      );
      return this.createSelection(local9_3_maf192d81899b6a87, local10_4_maf192d81899b6a87);
   }

   private BookEditScreen.DisplayCache rebuildDisplayCache() {
      String local1_1_m499d2eadccfad0c1 = this.getCurrentPageText();
      if (local1_1_m499d2eadccfad0c1.isEmpty()) {
         return BookEditScreen.DisplayCache.EMPTY;
      }

      int local2_3_m499d2eadccfad0c1 = this.pageEdit.getCursorPos();
      int local3_4_m499d2eadccfad0c1 = this.pageEdit.getSelectionPos();
      IntList local4_5_m499d2eadccfad0c1 = new IntArrayList();
      List<BookEditScreen.LineInfo> local5_6_m499d2eadccfad0c1 = Lists.newArrayList();
      MutableInt local6_7_m499d2eadccfad0c1 = new MutableInt();
      MutableBoolean local7_8_m499d2eadccfad0c1 = new MutableBoolean();
      StringSplitter local8_9_m499d2eadccfad0c1 = this.font.getSplitter();
      local8_9_m499d2eadccfad0c1.splitLines(
         local1_1_m499d2eadccfad0c1,
         114,
         Style.EMPTY,
         true,
         (arg5_mde1180ce71718c01, arg6_mde1180ce71718c01, arg7_mde1180ce71718c01) -> {
            int local9_1_mde1180ce71718c01 = local6_7_m499d2eadccfad0c1.getAndIncrement();
            String local10_2_mde1180ce71718c01 = local1_1_m499d2eadccfad0c1.substring(arg6_mde1180ce71718c01, arg7_mde1180ce71718c01);
            local7_8_m499d2eadccfad0c1.setValue(local10_2_mde1180ce71718c01.endsWith("\n"));
            String local11_3_mde1180ce71718c01 = StringUtils.stripEnd(local10_2_mde1180ce71718c01, " \n");
            int local12_4_mde1180ce71718c01 = local9_1_mde1180ce71718c01 * 9;
            BookEditScreen.Pos2i local13_5_mde1180ce71718c01 = this.convertLocalToScreen(new BookEditScreen.Pos2i(0, local12_4_mde1180ce71718c01));
            local4_5_m499d2eadccfad0c1.add(arg6_mde1180ce71718c01);
            local5_6_m499d2eadccfad0c1.add(
               new BookEditScreen.LineInfo(arg5_mde1180ce71718c01, local11_3_mde1180ce71718c01, local13_5_mde1180ce71718c01.x, local13_5_mde1180ce71718c01.y)
            );
         }
      );
      int[] local9_10_m499d2eadccfad0c1 = local4_5_m499d2eadccfad0c1.toIntArray();
      boolean local10_13_m499d2eadccfad0c1 = local2_3_m499d2eadccfad0c1 == local1_1_m499d2eadccfad0c1.length();
      BookEditScreen.Pos2i local11_14_m499d2eadccfad0c1;
      if (local10_13_m499d2eadccfad0c1 && local7_8_m499d2eadccfad0c1.isTrue()) {
         local11_14_m499d2eadccfad0c1 = new BookEditScreen.Pos2i(0, local5_6_m499d2eadccfad0c1.size() * 9);
      } else {
         int local12_16_m499d2eadccfad0c1 = findLineFromPos(local9_10_m499d2eadccfad0c1, local2_3_m499d2eadccfad0c1);
         int local13_17_m499d2eadccfad0c1 = this.font
            .width(local1_1_m499d2eadccfad0c1.substring(local9_10_m499d2eadccfad0c1[local12_16_m499d2eadccfad0c1], local2_3_m499d2eadccfad0c1));
         local11_14_m499d2eadccfad0c1 = new BookEditScreen.Pos2i(local13_17_m499d2eadccfad0c1, local12_16_m499d2eadccfad0c1 * 9);
      }

      List<Rect2i> local12_19_m499d2eadccfad0c1 = Lists.newArrayList();
      if (local2_3_m499d2eadccfad0c1 != local3_4_m499d2eadccfad0c1) {
         int local13_20_m499d2eadccfad0c1 = Math.min(local2_3_m499d2eadccfad0c1, local3_4_m499d2eadccfad0c1);
         int local14_21_m499d2eadccfad0c1 = Math.max(local2_3_m499d2eadccfad0c1, local3_4_m499d2eadccfad0c1);
         int local15_22_m499d2eadccfad0c1 = findLineFromPos(local9_10_m499d2eadccfad0c1, local13_20_m499d2eadccfad0c1);
         int local16_23_m499d2eadccfad0c1 = findLineFromPos(local9_10_m499d2eadccfad0c1, local14_21_m499d2eadccfad0c1);
         if (local15_22_m499d2eadccfad0c1 == local16_23_m499d2eadccfad0c1) {
            int local17_24_m499d2eadccfad0c1 = local15_22_m499d2eadccfad0c1 * 9;
            int local18_25_m499d2eadccfad0c1 = local9_10_m499d2eadccfad0c1[local15_22_m499d2eadccfad0c1];
            local12_19_m499d2eadccfad0c1.add(
               this.createPartialLineSelection(
                  local1_1_m499d2eadccfad0c1,
                  local8_9_m499d2eadccfad0c1,
                  local13_20_m499d2eadccfad0c1,
                  local14_21_m499d2eadccfad0c1,
                  local17_24_m499d2eadccfad0c1,
                  local18_25_m499d2eadccfad0c1
               )
            );
         } else {
            int local17_30_m499d2eadccfad0c1 = local15_22_m499d2eadccfad0c1 + 1 > local9_10_m499d2eadccfad0c1.length
               ? local1_1_m499d2eadccfad0c1.length()
               : local9_10_m499d2eadccfad0c1[local15_22_m499d2eadccfad0c1 + 1];
            local12_19_m499d2eadccfad0c1.add(
               this.createPartialLineSelection(
                  local1_1_m499d2eadccfad0c1,
                  local8_9_m499d2eadccfad0c1,
                  local13_20_m499d2eadccfad0c1,
                  local17_30_m499d2eadccfad0c1,
                  local15_22_m499d2eadccfad0c1 * 9,
                  local9_10_m499d2eadccfad0c1[local15_22_m499d2eadccfad0c1]
               )
            );

            for (int local18_31_m499d2eadccfad0c1 = local15_22_m499d2eadccfad0c1 + 1;
               local18_31_m499d2eadccfad0c1 < local16_23_m499d2eadccfad0c1;
               local18_31_m499d2eadccfad0c1++
            ) {
               int local19_32_m499d2eadccfad0c1 = local18_31_m499d2eadccfad0c1 * 9;
               String local20_33_m499d2eadccfad0c1 = local1_1_m499d2eadccfad0c1.substring(
                  local9_10_m499d2eadccfad0c1[local18_31_m499d2eadccfad0c1], local9_10_m499d2eadccfad0c1[local18_31_m499d2eadccfad0c1 + 1]
               );
               int local21_34_m499d2eadccfad0c1 = (int)local8_9_m499d2eadccfad0c1.stringWidth(local20_33_m499d2eadccfad0c1);
               local12_19_m499d2eadccfad0c1.add(
                  this.createSelection(
                     new BookEditScreen.Pos2i(0, local19_32_m499d2eadccfad0c1),
                     new BookEditScreen.Pos2i(local21_34_m499d2eadccfad0c1, local19_32_m499d2eadccfad0c1 + 9)
                  )
               );
            }

            local12_19_m499d2eadccfad0c1.add(
               this.createPartialLineSelection(
                  local1_1_m499d2eadccfad0c1,
                  local8_9_m499d2eadccfad0c1,
                  local9_10_m499d2eadccfad0c1[local16_23_m499d2eadccfad0c1],
                  local14_21_m499d2eadccfad0c1,
                  local16_23_m499d2eadccfad0c1 * 9,
                  local9_10_m499d2eadccfad0c1[local16_23_m499d2eadccfad0c1]
               )
            );
         }
      }

      return new BookEditScreen.DisplayCache(
         local1_1_m499d2eadccfad0c1,
         local11_14_m499d2eadccfad0c1,
         local10_13_m499d2eadccfad0c1,
         local9_10_m499d2eadccfad0c1,
         local5_6_m499d2eadccfad0c1.toArray(new BookEditScreen.LineInfo[0]),
         local12_19_m499d2eadccfad0c1.toArray(new Rect2i[0])
      );
   }

   private void renderCursor(GuiGraphics arg0_mcb5cef38dda3654c, BookEditScreen.Pos2i arg1_mcb5cef38dda3654c, boolean arg2_mcb5cef38dda3654c) {
      if (this.frameTick / 6 % 2 == 0) {
         arg1_mcb5cef38dda3654c = this.convertLocalToScreen(arg1_mcb5cef38dda3654c);
         if (!arg2_mcb5cef38dda3654c) {
            arg0_mcb5cef38dda3654c.fill(
               arg1_mcb5cef38dda3654c.x, arg1_mcb5cef38dda3654c.y - 1, arg1_mcb5cef38dda3654c.x + 1, arg1_mcb5cef38dda3654c.y + 9, -16777216
            );
         } else {
            arg0_mcb5cef38dda3654c.drawString(this.font, "_", arg1_mcb5cef38dda3654c.x, arg1_mcb5cef38dda3654c.y, 0, false);
         }
      }
   }

   @Override
   public boolean charTyped(char arg0_m97e021e2eb0e4490, int arg1_m97e021e2eb0e4490) {
      if (super.charTyped(arg0_m97e021e2eb0e4490, arg1_m97e021e2eb0e4490)) {
         return true;
      }

      if (this.isSigning) {
         boolean local3_2_m97e021e2eb0e4490 = this.titleEdit.charTyped(arg0_m97e021e2eb0e4490);
         if (local3_2_m97e021e2eb0e4490) {
            this.updateButtonVisibility();
            this.isModified = true;
            return true;
         } else {
            return false;
         }
      } else if (StringUtil.isAllowedChatCharacter(arg0_m97e021e2eb0e4490)) {
         this.pageEdit.insertText(Character.toString(arg0_m97e021e2eb0e4490));
         this.clearDisplayCache();
         return true;
      } else {
         return false;
      }
   }

   private void setClipboard(String arg0_m171f26a6a766bee6) {
      if (this.minecraft != null) {
         TextFieldHelper.setClipboardContents(this.minecraft, arg0_m171f26a6a766bee6);
      }
   }

   private void setCurrentPageText(String arg0_m94db73e8d15695ee) {
      if (this.currentPage >= 0 && this.currentPage < this.pages.size()) {
         this.pages.set(this.currentPage, arg0_m94db73e8d15695ee);
         this.isModified = true;
         this.clearDisplayCache();
      }
   }

   private void selectWord(int arg0_m83976533b939b66e) {
      String local2_1_m83976533b939b66e = this.getCurrentPageText();
      this.pageEdit
         .setSelectionRange(
            StringSplitter.getWordPosition(local2_1_m83976533b939b66e, -1, arg0_m83976533b939b66e, false),
            StringSplitter.getWordPosition(local2_1_m83976533b939b66e, 1, arg0_m83976533b939b66e, false)
         );
   }

   @OnlyIn(Dist.CLIENT)
   static class DisplayCache {
      static final BookEditScreen.DisplayCache EMPTY = new BookEditScreen.DisplayCache(
         "",
         new BookEditScreen.Pos2i(0, 0),
         true,
         new int[]{0},
         new BookEditScreen.LineInfo[]{new BookEditScreen.LineInfo(Style.EMPTY, "", 0, 0)},
         new Rect2i[0]
      );
      private final String fullText;
      final BookEditScreen.Pos2i cursor;
      final boolean cursorAtEnd;
      private final int[] lineStarts;
      final BookEditScreen.LineInfo[] lines;
      final Rect2i[] selection;

      public int changeLine(int arg0_m752505b0f9dbe1a4, int arg1_m752505b0f9dbe1a4) {
         int local3_1_m752505b0f9dbe1a4 = BookEditScreen.findLineFromPos(this.lineStarts, arg0_m752505b0f9dbe1a4);
         int local4_2_m752505b0f9dbe1a4 = local3_1_m752505b0f9dbe1a4 + arg1_m752505b0f9dbe1a4;
         int local5_5_m752505b0f9dbe1a4;
         if (0 <= local4_2_m752505b0f9dbe1a4 && local4_2_m752505b0f9dbe1a4 < this.lineStarts.length) {
            int local6_3_m752505b0f9dbe1a4 = arg0_m752505b0f9dbe1a4 - this.lineStarts[local3_1_m752505b0f9dbe1a4];
            int local7_4_m752505b0f9dbe1a4 = this.lines[local4_2_m752505b0f9dbe1a4].contents.length();
            local5_5_m752505b0f9dbe1a4 = this.lineStarts[local4_2_m752505b0f9dbe1a4] + Math.min(local6_3_m752505b0f9dbe1a4, local7_4_m752505b0f9dbe1a4);
         } else {
            local5_5_m752505b0f9dbe1a4 = arg0_m752505b0f9dbe1a4;
         }

         return local5_5_m752505b0f9dbe1a4;
      }

      public DisplayCache(
         String arg0_md9c9499d7fbae15a,
         BookEditScreen.Pos2i arg1_md9c9499d7fbae15a,
         boolean arg2_md9c9499d7fbae15a,
         int[] arg3_md9c9499d7fbae15a,
         BookEditScreen.LineInfo[] arg4_md9c9499d7fbae15a,
         Rect2i[] arg5_md9c9499d7fbae15a
      ) {
         this.fullText = arg0_md9c9499d7fbae15a;
         this.cursor = arg1_md9c9499d7fbae15a;
         this.cursorAtEnd = arg2_md9c9499d7fbae15a;
         this.lineStarts = arg3_md9c9499d7fbae15a;
         this.lines = arg4_md9c9499d7fbae15a;
         this.selection = arg5_md9c9499d7fbae15a;
      }

      public int findLineEnd(int arg0_m44f5e450175fbd55) {
         int local2_1_m44f5e450175fbd55 = BookEditScreen.findLineFromPos(this.lineStarts, arg0_m44f5e450175fbd55);
         return this.lineStarts[local2_1_m44f5e450175fbd55] + this.lines[local2_1_m44f5e450175fbd55].contents.length();
      }

      public int getIndexAtPosition(Font arg0_m1c1070b0f1b0ea02, BookEditScreen.Pos2i arg1_m1c1070b0f1b0ea02) {
         int local3_1_m1c1070b0f1b0ea02 = arg1_m1c1070b0f1b0ea02.y / 9;
         if (local3_1_m1c1070b0f1b0ea02 < 0) {
            return 0;
         }

         if (local3_1_m1c1070b0f1b0ea02 >= this.lines.length) {
            return this.fullText.length();
         }

         BookEditScreen.LineInfo local4_4_m1c1070b0f1b0ea02 = this.lines[local3_1_m1c1070b0f1b0ea02];
         return this.lineStarts[local3_1_m1c1070b0f1b0ea02]
            + arg0_m1c1070b0f1b0ea02.getSplitter()
               .plainIndexAtWidth(local4_4_m1c1070b0f1b0ea02.contents, arg1_m1c1070b0f1b0ea02.x, local4_4_m1c1070b0f1b0ea02.style);
      }

      public int findLineStart(int arg0_m7e66b6c9d3990d84) {
         int local2_1_m7e66b6c9d3990d84 = BookEditScreen.findLineFromPos(this.lineStarts, arg0_m7e66b6c9d3990d84);
         return this.lineStarts[local2_1_m7e66b6c9d3990d84];
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class LineInfo {
      final Style style;
      final String contents;
      final Component asComponent;
      final int x;
      final int y;

      public LineInfo(Style arg0_m8d8a232493c5a432, String arg1_m8d8a232493c5a432, int arg2_m8d8a232493c5a432, int arg3_m8d8a232493c5a432) {
         this.style = arg0_m8d8a232493c5a432;
         this.contents = arg1_m8d8a232493c5a432;
         this.x = arg2_m8d8a232493c5a432;
         this.y = arg3_m8d8a232493c5a432;
         this.asComponent = Component.literal(arg1_m8d8a232493c5a432).setStyle(arg0_m8d8a232493c5a432);
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class Pos2i {
      public final int x;
      public final int y;

      Pos2i(int arg0_m301458d73976e6d0, int arg1_m301458d73976e6d0) {
         this.x = arg0_m301458d73976e6d0;
         this.y = arg1_m301458d73976e6d0;
      }
   }
}
