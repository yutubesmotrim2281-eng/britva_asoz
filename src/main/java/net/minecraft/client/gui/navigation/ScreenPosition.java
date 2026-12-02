package net.minecraft.client.gui.navigation;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record ScreenPosition(int x, int y) {
   public ScreenPosition step(ScreenDirection arg0_md82d40ee294830c6) {
      return switch (arg0_md82d40ee294830c6) {
         case DOWN -> new ScreenPosition(this.x, this.y + 1);
         case UP -> new ScreenPosition(this.x, this.y - 1);
         case LEFT -> new ScreenPosition(this.x - 1, this.y);
         case RIGHT -> new ScreenPosition(this.x + 1, this.y);
      };
   }

   public static ScreenPosition of(ScreenAxis arg0_me7c489d73a9bda34, int arg1_me7c489d73a9bda34, int arg2_me7c489d73a9bda34) {
      return switch (arg0_me7c489d73a9bda34) {
         case HORIZONTAL -> new ScreenPosition(arg1_me7c489d73a9bda34, arg2_me7c489d73a9bda34);
         case VERTICAL -> new ScreenPosition(arg2_me7c489d73a9bda34, arg1_me7c489d73a9bda34);
      };
   }

   public int getCoordinate(ScreenAxis arg0_m549a716f608d2e70) {
      return switch (arg0_m549a716f608d2e70) {
         case HORIZONTAL -> this.x;
         case VERTICAL -> this.y;
      };
   }
}
