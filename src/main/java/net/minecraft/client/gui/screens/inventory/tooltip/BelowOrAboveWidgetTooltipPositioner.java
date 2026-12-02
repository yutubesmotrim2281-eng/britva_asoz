package net.minecraft.client.gui.screens.inventory.tooltip;

import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Vector2i;
import org.joml.Vector2ic;

@OnlyIn(Dist.CLIENT)
public class BelowOrAboveWidgetTooltipPositioner implements ClientTooltipPositioner {
   private final ScreenRectangle screenRectangle;

   public BelowOrAboveWidgetTooltipPositioner(ScreenRectangle arg0_me6e2983e285133e0) {
      this.screenRectangle = arg0_me6e2983e285133e0;
   }

   @Override
   public Vector2ic positionTooltip(
      int arg0_mb9db8449e42e6c92,
      int arg1_mb9db8449e42e6c92,
      int arg2_mb9db8449e42e6c92,
      int arg3_mb9db8449e42e6c92,
      int arg4_mb9db8449e42e6c92,
      int arg5_mb9db8449e42e6c92
   ) {
      Vector2i local7_1_mb9db8449e42e6c92 = new Vector2i();
      local7_1_mb9db8449e42e6c92.x = this.screenRectangle.left() + 3;
      local7_1_mb9db8449e42e6c92.y = this.screenRectangle.bottom() + 3 + 1;
      if (local7_1_mb9db8449e42e6c92.y + arg5_mb9db8449e42e6c92 + 3 > arg1_mb9db8449e42e6c92) {
         local7_1_mb9db8449e42e6c92.y = this.screenRectangle.top() - arg5_mb9db8449e42e6c92 - 3 - 1;
      }

      if (local7_1_mb9db8449e42e6c92.x + arg4_mb9db8449e42e6c92 > arg0_mb9db8449e42e6c92) {
         local7_1_mb9db8449e42e6c92.x = Math.max(this.screenRectangle.right() - arg4_mb9db8449e42e6c92 - 3, 4);
      }

      return local7_1_mb9db8449e42e6c92;
   }
}
