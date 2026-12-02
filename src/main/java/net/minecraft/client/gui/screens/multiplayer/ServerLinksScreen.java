package net.minecraft.client.gui.screens.multiplayer;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.ServerLinks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ServerLinksScreen extends Screen {
   private static final int LINK_BUTTON_WIDTH = 310;
   private static final int DEFAULT_ITEM_HEIGHT = 25;
   private static final Component TITLE = Component.translatable("menu.server_links.title");
   private final Screen lastScreen;
   @Nullable
   private ServerLinksScreen.LinkList list;
   final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
   final ServerLinks links;

   @Override
   protected void repositionElements() {
      this.layout.arrangeElements();
      if (this.list != null) {
         this.list.updateSize(this.width, this.layout);
      }
   }

   @Override
   protected void init() {
      this.layout.addTitleHeader(this.title, this.font);
      this.list = this.layout.addToContents(new ServerLinksScreen.LinkList(this.minecraft, this.width, this));
      this.layout.addToFooter(Button.builder(CommonComponents.GUI_BACK, var1 -> this.onClose()).width(200).build());
      this.layout.visitWidgets(var1 -> {
         AbstractWidget var2 = this.addRenderableWidget(var1);
      });
      this.repositionElements();
   }

   public ServerLinksScreen(Screen var1, ServerLinks var2) {
      super(TITLE);
      this.lastScreen = var1;
      this.links = var2;
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.lastScreen);
   }

   @OnlyIn(Dist.CLIENT)
   static class LinkList extends ContainerObjectSelectionList<ServerLinksScreen.LinkListEntry> {
      public LinkList(Minecraft arg0_m50bbe11608e6a783, int arg1_m50bbe11608e6a783, ServerLinksScreen arg2_m50bbe11608e6a783) {
         super(
            arg0_m50bbe11608e6a783,
            arg1_m50bbe11608e6a783,
            arg2_m50bbe11608e6a783.layout.getContentHeight(),
            arg2_m50bbe11608e6a783.layout.getHeaderHeight(),
            25
         );
         arg2_m50bbe11608e6a783.links
            .entries()
            .forEach(arg1_m9979f5896eaaf14f -> this.addEntry(new ServerLinksScreen.LinkListEntry(arg2_m50bbe11608e6a783, arg1_m9979f5896eaaf14f)));
      }

      @Override
      public int getRowWidth() {
         return 310;
      }

      @Override
      public void updateSize(int arg0_mfe8ae59be675e612, HeaderAndFooterLayout arg1_mfe8ae59be675e612) {
         super.updateSize(arg0_mfe8ae59be675e612, arg1_mfe8ae59be675e612);
         int local3_1_mfe8ae59be675e612 = arg0_mfe8ae59be675e612 / 2 - 155;
         this.children().forEach(arg1_m45aa7583e3a90acb -> arg1_m45aa7583e3a90acb.button.setX(local3_1_mfe8ae59be675e612));
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class LinkListEntry extends ContainerObjectSelectionList.Entry<ServerLinksScreen.LinkListEntry> {
      final AbstractWidget button;

      @Override
      public List<? extends NarratableEntry> narratables() {
         return List.of(this.button);
      }

      @Override
      public List<? extends GuiEventListener> children() {
         return List.of(this.button);
      }

      @Override
      public void render(
         GuiGraphics arg0_mb1e40549414def3c,
         int arg1_mb1e40549414def3c,
         int arg2_mb1e40549414def3c,
         int arg3_mb1e40549414def3c,
         int arg4_mb1e40549414def3c,
         int arg5_mb1e40549414def3c,
         int arg6_mb1e40549414def3c,
         int arg7_mb1e40549414def3c,
         boolean arg8_mb1e40549414def3c,
         float arg9_mb1e40549414def3c
      ) {
         this.button.setY(arg2_mb1e40549414def3c);
         this.button.render(arg0_mb1e40549414def3c, arg6_mb1e40549414def3c, arg7_mb1e40549414def3c, arg9_mb1e40549414def3c);
      }

      LinkListEntry(Screen arg0_m18f55b821480c233, ServerLinks.Entry arg1_m18f55b821480c233) {
         this.button = Button.builder(
               arg1_m18f55b821480c233.displayName(), ConfirmLinkScreen.confirmLink(arg0_m18f55b821480c233, arg1_m18f55b821480c233.link(), false)
            )
            .width(310)
            .build();
      }
   }
}
