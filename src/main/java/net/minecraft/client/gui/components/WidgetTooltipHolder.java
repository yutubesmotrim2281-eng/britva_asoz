package net.minecraft.client.gui.components;

import java.time.Duration;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.BelowOrAboveWidgetTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.MenuTooltipPositioner;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class WidgetTooltipHolder {
   @Nullable
   private Tooltip tooltip;
   private Duration delay = Duration.ZERO;
   private long displayStartTime;
   private boolean wasDisplayed;

   public void setDelay(Duration arg0_ma69b866824d72e18) {
      this.delay = arg0_ma69b866824d72e18;
   }

   public void set(@Nullable Tooltip arg0_mb9d05b52615f56ad) {
      this.tooltip = arg0_mb9d05b52615f56ad;
   }

   public void updateNarration(NarrationElementOutput arg0_mec8b254a55e70f67) {
      if (this.tooltip != null) {
         this.tooltip.updateNarration(arg0_mec8b254a55e70f67);
      }
   }

   private ClientTooltipPositioner createTooltipPositioner(
      ScreenRectangle arg0_mdd7644d1e492aa0d, boolean arg1_mdd7644d1e492aa0d, boolean arg2_mdd7644d1e492aa0d
   ) {
      return !arg1_mdd7644d1e492aa0d && arg2_mdd7644d1e492aa0d && Minecraft.getInstance().getLastInputType().isKeyboard()
         ? new BelowOrAboveWidgetTooltipPositioner(arg0_mdd7644d1e492aa0d)
         : new MenuTooltipPositioner(arg0_mdd7644d1e492aa0d);
   }

   public void refreshTooltipForNextRenderPass(boolean arg0_m11cbe8d5cf2f4f56, boolean arg1_m11cbe8d5cf2f4f56, ScreenRectangle arg2_m11cbe8d5cf2f4f56) {
      if (this.tooltip == null) {
         this.wasDisplayed = false;
      } else {
         boolean local4_5_m11cbe8d5cf2f4f56 = arg0_m11cbe8d5cf2f4f56 || arg1_m11cbe8d5cf2f4f56 && Minecraft.getInstance().getLastInputType().isKeyboard();
         if (local4_5_m11cbe8d5cf2f4f56 != this.wasDisplayed) {
            if (local4_5_m11cbe8d5cf2f4f56) {
               this.displayStartTime = Util.getMillis();
            }

            this.wasDisplayed = local4_5_m11cbe8d5cf2f4f56;
         }

         if (local4_5_m11cbe8d5cf2f4f56 && Util.getMillis() - this.displayStartTime > this.delay.toMillis()) {
            Screen local5_8_m11cbe8d5cf2f4f56 = Minecraft.getInstance().screen;
            if (local5_8_m11cbe8d5cf2f4f56 != null) {
               local5_8_m11cbe8d5cf2f4f56.setTooltipForNextRenderPass(
                  this.tooltip, this.createTooltipPositioner(arg2_m11cbe8d5cf2f4f56, arg0_m11cbe8d5cf2f4f56, arg1_m11cbe8d5cf2f4f56), arg1_m11cbe8d5cf2f4f56
               );
            }
         }
      }
   }

   @Nullable
   public Tooltip get() {
      return this.tooltip;
   }
}
