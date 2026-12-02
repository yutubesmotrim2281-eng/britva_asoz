package net.minecraft.client.gui.screens.inventory;

import britva.client.BritvaClient;
import britva.client.module.impl.player.AutoBuy;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import sg.ContainerOverlayEvents;

@OnlyIn(Dist.CLIENT)
public class ContainerScreen extends AbstractContainerScreen<ChestMenu> {
   private static final ResourceLocation CONTAINER_BACKGROUND = ResourceLocation.withDefaultNamespace("textures/gui/container/generic_54.png");
   private final int containerRows;

   public int guiLeft() {
      return this.leftPos;
   }

   @Override
   protected void renderBg(GuiGraphics arg0_mf3e0095d8214c33e, float arg1_mf3e0095d8214c33e, int arg2_mf3e0095d8214c33e, int arg3_mf3e0095d8214c33e) {
      int local5_1_mf3e0095d8214c33e = (this.width - this.imageWidth) / 2;
      int local6_2_mf3e0095d8214c33e = (this.height - this.imageHeight) / 2;
      arg0_mf3e0095d8214c33e.blit(
         RenderType::guiTextured,
         CONTAINER_BACKGROUND,
         local5_1_mf3e0095d8214c33e,
         local6_2_mf3e0095d8214c33e,
         0.0F,
         0.0F,
         this.imageWidth,
         this.containerRows * 18 + 17,
         256,
         256
      );
      arg0_mf3e0095d8214c33e.blit(
         RenderType::guiTextured,
         CONTAINER_BACKGROUND,
         local5_1_mf3e0095d8214c33e,
         local6_2_mf3e0095d8214c33e + this.containerRows * 18 + 17,
         0.0F,
         126.0F,
         this.imageWidth,
         96,
         256,
         256
      );
   }

   public int guiTop() {
      return this.topPos;
   }

   @Override
   public boolean mouseClicked(double arg0_mbcf77f26089fe1a9, double arg1_mbcf77f26089fe1a9, int arg2_mbcf77f26089fe1a9) {
      if (AutoBuy.isCurrentContainerSuppressed()) {
         return true;
      }

      sg.ContainerOverlayEvents.Click local6_2_mbcf77f26089fe1a9 = new sg.ContainerOverlayEvents.Click(
         this, arg0_mbcf77f26089fe1a9, arg1_mbcf77f26089fe1a9, arg2_mbcf77f26089fe1a9
      );
      BritvaClient.getInstance().getEventBus().post(local6_2_mbcf77f26089fe1a9);
      return local6_2_mbcf77f26089fe1a9.isCancelled() ? true : super.mouseClicked(arg0_mbcf77f26089fe1a9, arg1_mbcf77f26089fe1a9, arg2_mbcf77f26089fe1a9);
   }

   public ContainerScreen(ChestMenu arg0_m41f5de7419f5c82a, Inventory arg1_m41f5de7419f5c82a, Component arg2_m41f5de7419f5c82a) {
      super(arg0_m41f5de7419f5c82a, arg1_m41f5de7419f5c82a, arg2_m41f5de7419f5c82a);
      this.containerRows = arg0_m41f5de7419f5c82a.getRowCount();
      this.imageHeight = 114 + this.containerRows * 18;
      this.inventoryLabelY = this.imageHeight - 94;
   }

   @Override
   public void render(GuiGraphics arg0_mbeaa97c5a39f689f, int arg1_mbeaa97c5a39f689f, int arg2_mbeaa97c5a39f689f, float arg3_mbeaa97c5a39f689f) {
      if (!AutoBuy.isCurrentContainerSuppressed()) {
         super.render(arg0_mbeaa97c5a39f689f, arg1_mbeaa97c5a39f689f, arg2_mbeaa97c5a39f689f, arg3_mbeaa97c5a39f689f);
         BritvaClient.getInstance()
            .getEventBus()
            .post(new sg.ContainerOverlayEvents.Render(this, arg0_mbeaa97c5a39f689f, arg1_mbeaa97c5a39f689f, arg2_mbeaa97c5a39f689f));
         this.renderTooltip(arg0_mbeaa97c5a39f689f, arg1_mbeaa97c5a39f689f, arg2_mbeaa97c5a39f689f);
      }
   }

   @Override
   public boolean mouseScrolled(double arg0_m5e525a78f6238081, double arg1_m5e525a78f6238081, double arg2_m5e525a78f6238081, double arg3_m5e525a78f6238081) {
      if (AutoBuy.isCurrentContainerSuppressed()) {
         return true;
      }

      sg.ContainerOverlayEvents.Scroll local9_2_m5e525a78f6238081 = new sg.ContainerOverlayEvents.Scroll(
         this, arg0_m5e525a78f6238081, arg1_m5e525a78f6238081, arg3_m5e525a78f6238081
      );
      BritvaClient.getInstance().getEventBus().post(local9_2_m5e525a78f6238081);
      return local9_2_m5e525a78f6238081.isCancelled()
         ? true
         : super.mouseScrolled(arg0_m5e525a78f6238081, arg1_m5e525a78f6238081, arg2_m5e525a78f6238081, arg3_m5e525a78f6238081);
   }
}
