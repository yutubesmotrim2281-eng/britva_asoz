package net.minecraft.client.gui.screens.inventory;

import java.util.Objects;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.inventory.LecternMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class LecternScreen extends BookViewScreen implements MenuAccess<LecternMenu> {
   private final LecternMenu menu;
   private final ContainerListener listener = new ContainerListener() {
      @Override
      public void slotChanged(AbstractContainerMenu arg0_m8cbcb46866a08d44, int arg1_m8cbcb46866a08d44, ItemStack arg2_m8cbcb46866a08d44) {
         LecternScreen.this.bookChanged();
      }

      @Override
      public void dataChanged(AbstractContainerMenu arg0_m434421cea7c3737c, int arg1_m434421cea7c3737c, int arg2_m434421cea7c3737c) {
         if (arg1_m434421cea7c3737c == 0) {
            LecternScreen.this.pageChanged();
         }
      }
   };

   @Override
   protected void pageForward() {
      this.sendButtonClick(2);
   }

   void bookChanged() {
      ItemStack local1_1_m2b028b6a55b89d34 = this.menu.getBook();
      this.setBookAccess(Objects.requireNonNullElse(BookViewScreen.BookAccess.fromItem(local1_1_m2b028b6a55b89d34), BookViewScreen.EMPTY_ACCESS));
   }

   public LecternScreen(LecternMenu arg0_m0019ca0c916fbb35, Inventory arg1_m0019ca0c916fbb35, Component arg2_m0019ca0c916fbb35) {
      this.menu = arg0_m0019ca0c916fbb35;
   }

   @Override
   protected void closeScreen() {
      this.minecraft.player.closeContainer();
   }

   @Override
   protected void createMenuControls() {
      if (this.minecraft.player.mayBuild()) {
         this.addRenderableWidget(
            Button.builder(CommonComponents.GUI_DONE, arg0_mfa72b684f037e8ec -> this.onClose()).bounds(this.width / 2 - 100, 196, 98, 20).build()
         );
         this.addRenderableWidget(
            Button.builder(Component.translatable("lectern.take_book"), arg0_m94f6e00dd779952a -> this.sendButtonClick(3))
               .bounds(this.width / 2 + 2, 196, 98, 20)
               .build()
         );
      } else {
         super.createMenuControls();
      }
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   @Override
   protected void init() {
      super.init();
      this.menu.addSlotListener(this.listener);
   }

   @Override
   public void onClose() {
      this.minecraft.player.closeContainer();
      super.onClose();
   }

   @Override
   protected boolean forcePage(int arg0_m29350d36a12831d1) {
      if (arg0_m29350d36a12831d1 != this.menu.getPage()) {
         this.sendButtonClick(100 + arg0_m29350d36a12831d1);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void removed() {
      super.removed();
      this.menu.removeSlotListener(this.listener);
   }

   public LecternMenu getMenu() {
      return this.menu;
   }

   private void sendButtonClick(int arg0_m815e1df81f92c140) {
      this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, arg0_m815e1df81f92c140);
   }

   void pageChanged() {
      this.setPage(this.menu.getPage());
   }

   @Override
   protected void pageBack() {
      this.sendButtonClick(1);
   }
}
