package net.minecraft.client.gui.screens;

import java.net.URI;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonLinks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class NoticeWithLinkScreen extends Screen {
   private static final Component SYMLINK_WORLD_TITLE = Component.translatable("symlink_warning.title.world").withStyle(ChatFormatting.BOLD);
   private static final Component SYMLINK_WORLD_MESSAGE_TEXT = Component.translatable(
      "symlink_warning.message.world", Component.translationArg(CommonLinks.SYMLINK_HELP)
   );
   private static final Component SYMLINK_PACK_TITLE = Component.translatable("symlink_warning.title.pack").withStyle(ChatFormatting.BOLD);
   private static final Component SYMLINK_PACK_MESSAGE_TEXT = Component.translatable(
      "symlink_warning.message.pack", Component.translationArg(CommonLinks.SYMLINK_HELP)
   );
   private final Component message;
   private final URI uri;
   private final Runnable onClose;
   private final GridLayout layout = new GridLayout().rowSpacing(10);

   @Override
   protected void init() {
      super.init();
      this.layout.defaultCellSetting().alignHorizontallyCenter();
      GridLayout.RowHelper local1_1_ma7aacb466973a85b = this.layout.createRowHelper(1);
      local1_1_ma7aacb466973a85b.addChild(new StringWidget(this.title, this.font));
      local1_1_ma7aacb466973a85b.addChild(new MultiLineTextWidget(this.message, this.font).setMaxWidth(this.width - 50).setCentered(true));
      int local2_2_ma7aacb466973a85b = 120;
      GridLayout local3_3_ma7aacb466973a85b = new GridLayout().columnSpacing(5);
      GridLayout.RowHelper local4_4_ma7aacb466973a85b = local3_3_ma7aacb466973a85b.createRowHelper(3);
      local4_4_ma7aacb466973a85b.addChild(
         Button.builder(CommonComponents.GUI_OPEN_IN_BROWSER, arg0_ma28e06fc292519b2 -> Util.getPlatform().openUri(this.uri)).size(120, 20).build()
      );
      local4_4_ma7aacb466973a85b.addChild(
         Button.builder(CommonComponents.GUI_COPY_LINK_TO_CLIPBOARD, arg0_mbf20bf4c0ffca71c -> this.minecraft.keyboardHandler.setClipboard(this.uri.toString()))
            .size(120, 20)
            .build()
      );
      local4_4_ma7aacb466973a85b.addChild(Button.builder(CommonComponents.GUI_BACK, arg0_mcaf7e7eb0372afeb -> this.onClose()).size(120, 20).build());
      local1_1_ma7aacb466973a85b.addChild(local3_3_ma7aacb466973a85b);
      this.repositionElements();
      this.layout.visitWidgets(this::addRenderableWidget);
   }

   @Override
   protected void repositionElements() {
      this.layout.arrangeElements();
      FrameLayout.centerInRectangle(this.layout, this.getRectangle());
   }

   @Override
   public Component getNarrationMessage() {
      return CommonComponents.joinForNarration(super.getNarrationMessage(), this.message);
   }

   public NoticeWithLinkScreen(Component arg0_m8ef90d8d45d83a61, Component arg1_m8ef90d8d45d83a61, URI arg2_m8ef90d8d45d83a61, Runnable arg3_m8ef90d8d45d83a61) {
      super(arg0_m8ef90d8d45d83a61);
      this.message = arg1_m8ef90d8d45d83a61;
      this.uri = arg2_m8ef90d8d45d83a61;
      this.onClose = arg3_m8ef90d8d45d83a61;
   }

   public static Screen createWorldSymlinkWarningScreen(Runnable arg0_m269e1502cf5397b0) {
      return new NoticeWithLinkScreen(SYMLINK_WORLD_TITLE, SYMLINK_WORLD_MESSAGE_TEXT, CommonLinks.SYMLINK_HELP, arg0_m269e1502cf5397b0);
   }

   public static Screen createPackSymlinkWarningScreen(Runnable arg0_m8699dafaddf415f1) {
      return new NoticeWithLinkScreen(SYMLINK_PACK_TITLE, SYMLINK_PACK_MESSAGE_TEXT, CommonLinks.SYMLINK_HELP, arg0_m8699dafaddf415f1);
   }

   @Override
   public void onClose() {
      this.onClose.run();
   }
}
