package net.minecraft.client.gui.screens.inventory.tooltip;

import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Vector2i;
import org.joml.Vector2ic;

@OnlyIn(Dist.CLIENT)
public class MenuTooltipPositioner implements ClientTooltipPositioner {
   private static final int MARGIN = 5;
   private static final int MOUSE_OFFSET_X = 12;
   public static final int MAX_OVERLAP_WITH_WIDGET = 3;
   public static final int MAX_DISTANCE_TO_WIDGET = 5;
   private final ScreenRectangle screenRectangle;

   private static int getOffset(int arg0_mf0ab4c55e7a58909, int arg1_mf0ab4c55e7a58909, int arg2_mf0ab4c55e7a58909) {
      int local3_1_mf0ab4c55e7a58909 = Math.min(Math.abs(arg0_mf0ab4c55e7a58909 - arg1_mf0ab4c55e7a58909), arg2_mf0ab4c55e7a58909);
      return Math.round(Mth.lerp((float)local3_1_mf0ab4c55e7a58909 / arg2_mf0ab4c55e7a58909, arg2_mf0ab4c55e7a58909 - 3, 5.0F));
   }

   @Override
   public Vector2ic positionTooltip(
      int arg0_m9e9253e0926e8a18,
      int arg1_m9e9253e0926e8a18,
      int arg2_m9e9253e0926e8a18,
      int arg3_m9e9253e0926e8a18,
      int arg4_m9e9253e0926e8a18,
      int arg5_m9e9253e0926e8a18
   ) {
      Vector2i local7_1_m9e9253e0926e8a18 = new Vector2i(arg2_m9e9253e0926e8a18 + 12, arg3_m9e9253e0926e8a18);
      if (local7_1_m9e9253e0926e8a18.x + arg4_m9e9253e0926e8a18 > arg0_m9e9253e0926e8a18 - 5) {
         local7_1_m9e9253e0926e8a18.x = Math.max(arg2_m9e9253e0926e8a18 - 12 - arg4_m9e9253e0926e8a18, 9);
      }

      local7_1_m9e9253e0926e8a18.y += 3;
      int local8_3_m9e9253e0926e8a18 = arg5_m9e9253e0926e8a18 + 3 + 3;
      int local9_4_m9e9253e0926e8a18 = this.screenRectangle.bottom() + 3 + getOffset(0, 0, this.screenRectangle.height());
      int local10_5_m9e9253e0926e8a18 = arg1_m9e9253e0926e8a18 - 5;
      if (local9_4_m9e9253e0926e8a18 + local8_3_m9e9253e0926e8a18 <= local10_5_m9e9253e0926e8a18) {
         local7_1_m9e9253e0926e8a18.y = local7_1_m9e9253e0926e8a18.y
            + getOffset(local7_1_m9e9253e0926e8a18.y, this.screenRectangle.top(), this.screenRectangle.height());
      } else {
         local7_1_m9e9253e0926e8a18.y = local7_1_m9e9253e0926e8a18.y
            - (local8_3_m9e9253e0926e8a18 + getOffset(local7_1_m9e9253e0926e8a18.y, this.screenRectangle.bottom(), this.screenRectangle.height()));
      }

      return local7_1_m9e9253e0926e8a18;
   }

   public MenuTooltipPositioner(ScreenRectangle arg0_md6e768b0feed389c) {
      this.screenRectangle = arg0_md6e768b0feed389c;
   }
}
