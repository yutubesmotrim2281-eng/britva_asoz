package net.minecraft.client.gui.spectator;

import com.google.common.base.MoreObjects;
import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.spectator.categories.SpectatorPage;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SpectatorMenu {
   static final ResourceLocation CLOSE_SPRITE = ResourceLocation.withDefaultNamespace("spectator/close");
   static final ResourceLocation SCROLL_LEFT_SPRITE = ResourceLocation.withDefaultNamespace("spectator/scroll_left");
   static final ResourceLocation SCROLL_RIGHT_SPRITE = ResourceLocation.withDefaultNamespace("spectator/scroll_right");
   private static final SpectatorMenuItem CLOSE_ITEM = new SpectatorMenu.CloseSpectatorItem();
   private static final SpectatorMenuItem SCROLL_LEFT = new SpectatorMenu.ScrollMenuItem(-1, true);
   private static final SpectatorMenuItem SCROLL_RIGHT_ENABLED = new SpectatorMenu.ScrollMenuItem(1, true);
   private static final SpectatorMenuItem SCROLL_RIGHT_DISABLED = new SpectatorMenu.ScrollMenuItem(1, false);
   private static final int MAX_PER_PAGE = 8;
   static final Component CLOSE_MENU_TEXT = Component.translatable("spectatorMenu.close");
   static final Component PREVIOUS_PAGE_TEXT = Component.translatable("spectatorMenu.previous_page");
   static final Component NEXT_PAGE_TEXT = Component.translatable("spectatorMenu.next_page");
   public static final SpectatorMenuItem EMPTY_SLOT = new SpectatorMenuItem() {
      @Override
      public boolean isEnabled() {
         return false;
      }

      @Override
      public void selectItem(SpectatorMenu arg0_m5e832c41100d7428) {
      }

      @Override
      public Component getName() {
         return CommonComponents.EMPTY;
      }

      @Override
      public void renderIcon(GuiGraphics arg0_m0d9b1e2db9baff16, float arg1_m0d9b1e2db9baff16, float arg2_m0d9b1e2db9baff16) {
      }
   };
   private final SpectatorMenuListener listener;
   private SpectatorMenuCategory category;
   private int selectedSlot = -1;
   int page;

   public SpectatorMenuCategory getSelectedCategory() {
      return this.category;
   }

   public int getSelectedSlot() {
      return this.selectedSlot;
   }

   public List<SpectatorMenuItem> getItems() {
      List<SpectatorMenuItem> local1_1_m35f0e14547180807 = Lists.newArrayList();

      for (int local2_2_m35f0e14547180807 = 0; local2_2_m35f0e14547180807 <= 8; local2_2_m35f0e14547180807++) {
         local1_1_m35f0e14547180807.add(this.getItem(local2_2_m35f0e14547180807));
      }

      return local1_1_m35f0e14547180807;
   }

   public void selectCategory(SpectatorMenuCategory arg0_mf0a2301d537881f4) {
      this.category = arg0_mf0a2301d537881f4;
      this.selectedSlot = -1;
      this.page = 0;
   }

   public SpectatorPage getCurrentPage() {
      return new SpectatorPage(this.getItems(), this.selectedSlot);
   }

   public SpectatorMenuItem getSelectedItem() {
      return this.getItem(this.selectedSlot);
   }

   public void selectSlot(int arg0_m33d453c7efdadbde) {
      SpectatorMenuItem local2_1_m33d453c7efdadbde = this.getItem(arg0_m33d453c7efdadbde);
      if (local2_1_m33d453c7efdadbde != EMPTY_SLOT) {
         if (this.selectedSlot == arg0_m33d453c7efdadbde && local2_1_m33d453c7efdadbde.isEnabled()) {
            local2_1_m33d453c7efdadbde.selectItem(this);
         } else {
            this.selectedSlot = arg0_m33d453c7efdadbde;
         }
      }
   }

   public SpectatorMenu(SpectatorMenuListener arg0_m178c148eb98596be) {
      this.category = new RootSpectatorMenuCategory();
      this.listener = arg0_m178c148eb98596be;
   }

   public SpectatorMenuItem getItem(int arg0_ma8979ec492aef47c) {
      int local2_1_ma8979ec492aef47c = arg0_ma8979ec492aef47c + this.page * 6;
      if (this.page > 0 && arg0_ma8979ec492aef47c == 0) {
         return SCROLL_LEFT;
      } else if (arg0_ma8979ec492aef47c == 7) {
         return local2_1_ma8979ec492aef47c < this.category.getItems().size() ? SCROLL_RIGHT_ENABLED : SCROLL_RIGHT_DISABLED;
      } else if (arg0_ma8979ec492aef47c == 8) {
         return CLOSE_ITEM;
      } else {
         return local2_1_ma8979ec492aef47c >= 0 && local2_1_ma8979ec492aef47c < this.category.getItems().size()
            ? MoreObjects.firstNonNull(this.category.getItems().get(local2_1_ma8979ec492aef47c), EMPTY_SLOT)
            : EMPTY_SLOT;
      }
   }

   public void exit() {
      this.listener.onSpectatorMenuClosed(this);
   }

   @OnlyIn(Dist.CLIENT)
   static class CloseSpectatorItem implements SpectatorMenuItem {
      @Override
      public Component getName() {
         return SpectatorMenu.CLOSE_MENU_TEXT;
      }

      @Override
      public void renderIcon(GuiGraphics arg0_m8138d72fc0fe397e, float arg1_m8138d72fc0fe397e, float arg2_m8138d72fc0fe397e) {
         arg0_m8138d72fc0fe397e.blitSprite(
            RenderType::guiTextured,
            SpectatorMenu.CLOSE_SPRITE,
            0,
            0,
            16,
            16,
            ARGB.colorFromFloat(arg2_m8138d72fc0fe397e, arg1_m8138d72fc0fe397e, arg1_m8138d72fc0fe397e, arg1_m8138d72fc0fe397e)
         );
      }

      @Override
      public boolean isEnabled() {
         return true;
      }

      @Override
      public void selectItem(SpectatorMenu arg0_mbda705312cc16c7a) {
         arg0_mbda705312cc16c7a.exit();
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class ScrollMenuItem implements SpectatorMenuItem {
      private final int direction;
      private final boolean enabled;

      @Override
      public Component getName() {
         return this.direction < 0 ? SpectatorMenu.PREVIOUS_PAGE_TEXT : SpectatorMenu.NEXT_PAGE_TEXT;
      }

      @Override
      public void selectItem(SpectatorMenu arg0_m8b0513b0e2407959) {
         arg0_m8b0513b0e2407959.page = arg0_m8b0513b0e2407959.page + this.direction;
      }

      @Override
      public void renderIcon(GuiGraphics arg0_m3d203a51d64219f5, float arg1_m3d203a51d64219f5, float arg2_m3d203a51d64219f5) {
         int local4_1_m3d203a51d64219f5 = ARGB.colorFromFloat(arg2_m3d203a51d64219f5, arg1_m3d203a51d64219f5, arg1_m3d203a51d64219f5, arg1_m3d203a51d64219f5);
         if (this.direction < 0) {
            arg0_m3d203a51d64219f5.blitSprite(RenderType::guiTextured, SpectatorMenu.SCROLL_LEFT_SPRITE, 0, 0, 16, 16, local4_1_m3d203a51d64219f5);
         } else {
            arg0_m3d203a51d64219f5.blitSprite(RenderType::guiTextured, SpectatorMenu.SCROLL_RIGHT_SPRITE, 0, 0, 16, 16, local4_1_m3d203a51d64219f5);
         }
      }

      public ScrollMenuItem(int arg0_me4840bf58cf6c630, boolean arg1_me4840bf58cf6c630) {
         this.direction = arg0_me4840bf58cf6c630;
         this.enabled = arg1_me4840bf58cf6c630;
      }

      @Override
      public boolean isEnabled() {
         return this.enabled;
      }
   }
}
