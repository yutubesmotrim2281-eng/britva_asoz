package net.minecraft.client.gui.components.spectator;

import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.spectator.SpectatorMenu;
import net.minecraft.client.gui.spectator.SpectatorMenuItem;
import net.minecraft.client.gui.spectator.SpectatorMenuListener;
import net.minecraft.client.gui.spectator.categories.SpectatorPage;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SpectatorGui implements SpectatorMenuListener {
   private static final ResourceLocation HOTBAR_SPRITE = ResourceLocation.withDefaultNamespace("hud/hotbar");
   private static final ResourceLocation HOTBAR_SELECTION_SPRITE = ResourceLocation.withDefaultNamespace("hud/hotbar_selection");
   private static final long FADE_OUT_DELAY = 5000L;
   private static final long FADE_OUT_TIME = 2000L;
   private final Minecraft minecraft;
   private long lastSelectionTime;
   @Nullable
   private SpectatorMenu menu;

   @Override
   public void onSpectatorMenuClosed(SpectatorMenu arg0_m2cbc59139840278c) {
      this.menu = null;
      this.lastSelectionTime = 0L;
   }

   public void renderTooltip(GuiGraphics arg0_m21a18a735e130734) {
      int local2_1_m21a18a735e130734 = (int)(this.getHotbarAlpha() * 255.0F);
      if (local2_1_m21a18a735e130734 > 3 && this.menu != null) {
         SpectatorMenuItem local3_2_m21a18a735e130734 = this.menu.getSelectedItem();
         Component local4_5_m21a18a735e130734 = local3_2_m21a18a735e130734 == SpectatorMenu.EMPTY_SLOT
            ? this.menu.getSelectedCategory().getPrompt()
            : local3_2_m21a18a735e130734.getName();
         if (local4_5_m21a18a735e130734 != null) {
            int local5_6_m21a18a735e130734 = this.minecraft.font.width(local4_5_m21a18a735e130734);
            int local6_7_m21a18a735e130734 = (arg0_m21a18a735e130734.guiWidth() - local5_6_m21a18a735e130734) / 2;
            int local7_8_m21a18a735e130734 = arg0_m21a18a735e130734.guiHeight() - 35;
            arg0_m21a18a735e130734.drawStringWithBackdrop(
               this.minecraft.font,
               local4_5_m21a18a735e130734,
               local6_7_m21a18a735e130734,
               local7_8_m21a18a735e130734,
               local5_6_m21a18a735e130734,
               ARGB.color(local2_1_m21a18a735e130734, -1)
            );
         }
      }
   }

   private float getHotbarAlpha() {
      long local1_1_m65a9eca7305a8d06 = this.lastSelectionTime - Util.getMillis() + 5000L;
      return Mth.clamp((float)local1_1_m65a9eca7305a8d06 / 2000.0F, 0.0F, 1.0F);
   }

   private void renderSlot(
      GuiGraphics arg0_m36e60354fd51f422,
      int arg1_m36e60354fd51f422,
      int arg2_m36e60354fd51f422,
      float arg3_m36e60354fd51f422,
      float arg4_m36e60354fd51f422,
      SpectatorMenuItem arg5_m36e60354fd51f422
   ) {
      if (arg5_m36e60354fd51f422 != SpectatorMenu.EMPTY_SLOT) {
         arg0_m36e60354fd51f422.pose().pushPose();
         arg0_m36e60354fd51f422.pose().translate(arg2_m36e60354fd51f422, arg3_m36e60354fd51f422, 0.0F);
         float local7_3_m36e60354fd51f422 = arg5_m36e60354fd51f422.isEnabled() ? 1.0F : 0.25F;
         arg5_m36e60354fd51f422.renderIcon(arg0_m36e60354fd51f422, local7_3_m36e60354fd51f422, arg4_m36e60354fd51f422);
         arg0_m36e60354fd51f422.pose().popPose();
         int local8_4_m36e60354fd51f422 = (int)(arg4_m36e60354fd51f422 * 255.0F);
         if (local8_4_m36e60354fd51f422 > 3 && arg5_m36e60354fd51f422.isEnabled()) {
            Component local9_5_m36e60354fd51f422 = this.minecraft.options.keyHotbarSlots[arg1_m36e60354fd51f422].getTranslatedKeyMessage();
            arg0_m36e60354fd51f422.drawString(
               this.minecraft.font,
               local9_5_m36e60354fd51f422,
               arg2_m36e60354fd51f422 + 19 - 2 - this.minecraft.font.width(local9_5_m36e60354fd51f422),
               (int)arg3_m36e60354fd51f422 + 6 + 3,
               16777215 + (local8_4_m36e60354fd51f422 << 24)
            );
         }
      }
   }

   protected void renderPage(
      GuiGraphics arg0_md592cdb463a314c5,
      float arg1_md592cdb463a314c5,
      int arg2_md592cdb463a314c5,
      int arg3_md592cdb463a314c5,
      SpectatorPage arg4_md592cdb463a314c5
   ) {
      int local6_1_md592cdb463a314c5 = ARGB.white(arg1_md592cdb463a314c5);
      arg0_md592cdb463a314c5.blitSprite(
         RenderType::guiTextured, HOTBAR_SPRITE, arg2_md592cdb463a314c5 - 91, arg3_md592cdb463a314c5, 182, 22, local6_1_md592cdb463a314c5
      );
      if (arg4_md592cdb463a314c5.getSelectedSlot() >= 0) {
         arg0_md592cdb463a314c5.blitSprite(
            RenderType::guiTextured,
            HOTBAR_SELECTION_SPRITE,
            arg2_md592cdb463a314c5 - 91 - 1 + arg4_md592cdb463a314c5.getSelectedSlot() * 20,
            arg3_md592cdb463a314c5 - 1,
            24,
            23,
            local6_1_md592cdb463a314c5
         );
      }

      for (int local7_3_md592cdb463a314c5 = 0; local7_3_md592cdb463a314c5 < 9; local7_3_md592cdb463a314c5++) {
         this.renderSlot(
            arg0_md592cdb463a314c5,
            local7_3_md592cdb463a314c5,
            arg0_md592cdb463a314c5.guiWidth() / 2 - 90 + local7_3_md592cdb463a314c5 * 20 + 2,
            arg3_md592cdb463a314c5 + 3,
            arg1_md592cdb463a314c5,
            arg4_md592cdb463a314c5.getItem(local7_3_md592cdb463a314c5)
         );
      }
   }

   public void onMouseMiddleClick() {
      this.lastSelectionTime = Util.getMillis();
      if (this.isMenuActive()) {
         int local1_1_m4cc00ac0d3860852 = this.menu.getSelectedSlot();
         if (local1_1_m4cc00ac0d3860852 != -1) {
            this.menu.selectSlot(local1_1_m4cc00ac0d3860852);
         }
      } else {
         this.menu = new SpectatorMenu(this);
      }
   }

   public void renderHotbar(GuiGraphics arg0_mbcc3eed191aac685) {
      if (this.menu != null) {
         float local2_1_mbcc3eed191aac685 = this.getHotbarAlpha();
         if (local2_1_mbcc3eed191aac685 <= 0.0F) {
            this.menu.exit();
         } else {
            int local3_3_mbcc3eed191aac685 = arg0_mbcc3eed191aac685.guiWidth() / 2;
            arg0_mbcc3eed191aac685.pose().pushPose();
            arg0_mbcc3eed191aac685.pose().translate(0.0F, 0.0F, -90.0F);
            int local4_4_mbcc3eed191aac685 = Mth.floor(arg0_mbcc3eed191aac685.guiHeight() - 22.0F * local2_1_mbcc3eed191aac685);
            SpectatorPage local5_5_mbcc3eed191aac685 = this.menu.getCurrentPage();
            this.renderPage(
               arg0_mbcc3eed191aac685, local2_1_mbcc3eed191aac685, local3_3_mbcc3eed191aac685, local4_4_mbcc3eed191aac685, local5_5_mbcc3eed191aac685
            );
            arg0_mbcc3eed191aac685.pose().popPose();
         }
      }
   }

   public void onHotbarSelected(int arg0_m0b0867dde5898cec) {
      this.lastSelectionTime = Util.getMillis();
      if (this.menu != null) {
         this.menu.selectSlot(arg0_m0b0867dde5898cec);
      } else {
         this.menu = new SpectatorMenu(this);
      }
   }

   public SpectatorGui(Minecraft arg0_me32462df9ba5f020) {
      this.minecraft = arg0_me32462df9ba5f020;
   }

   public boolean isMenuActive() {
      return this.menu != null;
   }

   public void onMouseScrolled(int arg0_m9bc3b2e3b922f086) {
      int local2_1_m9bc3b2e3b922f086 = this.menu.getSelectedSlot() + arg0_m9bc3b2e3b922f086;

      while (
         local2_1_m9bc3b2e3b922f086 >= 0
            && local2_1_m9bc3b2e3b922f086 <= 8
            && (this.menu.getItem(local2_1_m9bc3b2e3b922f086) == SpectatorMenu.EMPTY_SLOT || !this.menu.getItem(local2_1_m9bc3b2e3b922f086).isEnabled())
      ) {
         local2_1_m9bc3b2e3b922f086 += arg0_m9bc3b2e3b922f086;
      }

      if (local2_1_m9bc3b2e3b922f086 >= 0 && local2_1_m9bc3b2e3b922f086 <= 8) {
         this.menu.selectSlot(local2_1_m9bc3b2e3b922f086);
         this.lastSelectionTime = Util.getMillis();
      }
   }
}
