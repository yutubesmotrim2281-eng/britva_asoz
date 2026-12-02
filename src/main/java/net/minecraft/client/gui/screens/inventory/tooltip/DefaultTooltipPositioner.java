package net.minecraft.client.gui.screens.inventory.tooltip;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Vector2i;
import org.joml.Vector2ic;

@OnlyIn(Dist.CLIENT)
public class DefaultTooltipPositioner implements ClientTooltipPositioner {
   public static final ClientTooltipPositioner INSTANCE = new DefaultTooltipPositioner();

   private void positionTooltip(
      int arg0_me438cd0f2eac8019, int arg1_me438cd0f2eac8019, Vector2i arg2_me438cd0f2eac8019, int arg3_me438cd0f2eac8019, int arg4_me438cd0f2eac8019
   ) {
      if (arg2_me438cd0f2eac8019.x + arg3_me438cd0f2eac8019 > arg0_me438cd0f2eac8019) {
         arg2_me438cd0f2eac8019.x = Math.max(arg2_me438cd0f2eac8019.x - 24 - arg3_me438cd0f2eac8019, 4);
      }

      int local6_2_me438cd0f2eac8019 = arg4_me438cd0f2eac8019 + 3;
      if (arg2_me438cd0f2eac8019.y + local6_2_me438cd0f2eac8019 > arg1_me438cd0f2eac8019) {
         arg2_me438cd0f2eac8019.y = arg1_me438cd0f2eac8019 - local6_2_me438cd0f2eac8019;
      }
   }

   private DefaultTooltipPositioner() {
   }

   @Override
   public Vector2ic positionTooltip(
      int arg0_mc48b529e8f8700ef,
      int arg1_mc48b529e8f8700ef,
      int arg2_mc48b529e8f8700ef,
      int arg3_mc48b529e8f8700ef,
      int arg4_mc48b529e8f8700ef,
      int arg5_mc48b529e8f8700ef
   ) {
      Vector2i local7_1_mc48b529e8f8700ef = new Vector2i(arg2_mc48b529e8f8700ef, arg3_mc48b529e8f8700ef).add(12, -12);
      this.positionTooltip(arg0_mc48b529e8f8700ef, arg1_mc48b529e8f8700ef, local7_1_mc48b529e8f8700ef, arg4_mc48b529e8f8700ef, arg5_mc48b529e8f8700ef);
      return local7_1_mc48b529e8f8700ef;
   }
}
