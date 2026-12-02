package net.minecraft.client.gui.screens.inventory.tooltip;

import com.mojang.authlib.yggdrasil.ProfileResult;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ClientActivePlayersTooltip implements ClientTooltipComponent {
   private static final int SKIN_SIZE = 10;
   private static final int PADDING = 2;
   private final List<ProfileResult> activePlayers;

   @Override
   public int getWidth(Font arg0_me42265e1ae6ea32b) {
      int local2_1_me42265e1ae6ea32b = 0;

      for (ProfileResult local4_3_me42265e1ae6ea32b : this.activePlayers) {
         int local5_4_me42265e1ae6ea32b = arg0_me42265e1ae6ea32b.width(local4_3_me42265e1ae6ea32b.profile().getName());
         if (local5_4_me42265e1ae6ea32b > local2_1_me42265e1ae6ea32b) {
            local2_1_me42265e1ae6ea32b = local5_4_me42265e1ae6ea32b;
         }
      }

      return local2_1_me42265e1ae6ea32b + 10 + 6;
   }

   @Override
   public void renderImage(
      Font arg0_mc4fd23361e68ab64,
      int arg1_mc4fd23361e68ab64,
      int arg2_mc4fd23361e68ab64,
      int arg3_mc4fd23361e68ab64,
      int arg4_mc4fd23361e68ab64,
      GuiGraphics arg5_mc4fd23361e68ab64
   ) {
      for (int local7_1_mc4fd23361e68ab64 = 0; local7_1_mc4fd23361e68ab64 < this.activePlayers.size(); local7_1_mc4fd23361e68ab64++) {
         ProfileResult local8_2_mc4fd23361e68ab64 = this.activePlayers.get(local7_1_mc4fd23361e68ab64);
         int local9_3_mc4fd23361e68ab64 = arg2_mc4fd23361e68ab64 + 2 + local7_1_mc4fd23361e68ab64 * 12;
         PlayerFaceRenderer.draw(
            arg5_mc4fd23361e68ab64,
            Minecraft.getInstance().getSkinManager().getInsecureSkin(local8_2_mc4fd23361e68ab64.profile()),
            arg1_mc4fd23361e68ab64 + 2,
            local9_3_mc4fd23361e68ab64,
            10
         );
         arg5_mc4fd23361e68ab64.drawString(
            arg0_mc4fd23361e68ab64, local8_2_mc4fd23361e68ab64.profile().getName(), arg1_mc4fd23361e68ab64 + 10 + 4, local9_3_mc4fd23361e68ab64 + 2, -1
         );
      }
   }

   @Override
   public int getHeight(Font arg0_mcfb3f99e17351245) {
      return this.activePlayers.size() * 12 + 2;
   }

   public ClientActivePlayersTooltip(ClientActivePlayersTooltip.ActivePlayersTooltip arg0_m98a8fa62f0feae4d) {
      this.activePlayers = arg0_m98a8fa62f0feae4d.profiles();
   }

   @OnlyIn(Dist.CLIENT)
   public record ActivePlayersTooltip(List<ProfileResult> profiles) implements TooltipComponent {
   }
}
