package net.minecraft.client.gui.screens.inventory.tooltip;

import java.util.Objects;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.inventory.tooltip.BundleTooltip;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;

@OnlyIn(Dist.CLIENT)
public interface ClientTooltipComponent {
   int getHeight(Font var1);

   default boolean showTooltipWithItemInHand() {
      return false;
   }

   int getWidth(Font var1);

   default void renderText(
      Font arg0_m7d0c1433e48abbaf,
      int arg1_m7d0c1433e48abbaf,
      int arg2_m7d0c1433e48abbaf,
      Matrix4f arg3_m7d0c1433e48abbaf,
      MultiBufferSource.BufferSource arg4_m7d0c1433e48abbaf
   ) {
   }

   static ClientTooltipComponent create(FormattedCharSequence arg0_m90e93c10868cef57) {
      return new ClientTextTooltip(arg0_m90e93c10868cef57);
   }

   default void renderImage(
      Font arg0_m55768a36bee8191e,
      int arg1_m55768a36bee8191e,
      int arg2_m55768a36bee8191e,
      int arg3_m55768a36bee8191e,
      int arg4_m55768a36bee8191e,
      GuiGraphics arg5_m55768a36bee8191e
   ) {
   }

   static ClientTooltipComponent create(TooltipComponent arg0_m39b48ae163232adf) {
      Objects.requireNonNull(arg0_m39b48ae163232adf);

      return switch (arg0_m39b48ae163232adf) {
         case BundleTooltip local3_3_m39b48ae163232adf -> new ClientBundleTooltip(local3_3_m39b48ae163232adf.contents());
         case ClientActivePlayersTooltip.ActivePlayersTooltip local4_5_m39b48ae163232adf -> new ClientActivePlayersTooltip(local4_5_m39b48ae163232adf);
         default -> throw new IllegalArgumentException("Unknown TooltipComponent");
      };
   }
}
