package net.minecraft.client.gui.navigation;

import it.unimi.dsi.fastutil.ints.IntComparator;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public enum ScreenDirection {
   UP,
   DOWN,
   LEFT,
   RIGHT;

   private final IntComparator coordinateValueComparator = (arg0_m3f50624029a95553, arg1_m3f50624029a95553) -> arg0_m3f50624029a95553 == arg1_m3f50624029a95553
      ? 0
      : (this.isBefore(arg0_m3f50624029a95553, arg1_m3f50624029a95553) ? -1 : 1);

   public ScreenAxis getAxis() {
      return switch (this) {
         case UP, DOWN -> ScreenAxis.VERTICAL;
         case LEFT, RIGHT -> ScreenAxis.HORIZONTAL;
      };
   }

   public ScreenDirection getOpposite() {
      return switch (this) {
         case UP -> DOWN;
         case DOWN -> UP;
         case LEFT -> RIGHT;
         case RIGHT -> LEFT;
      };
   }

   public boolean isPositive() {
      return switch (this) {
         case UP, LEFT -> false;
         case DOWN, RIGHT -> true;
      };
   }

   public boolean isAfter(int arg0_m8521ac0c4e47e309, int arg1_m8521ac0c4e47e309) {
      return this.isPositive() ? arg0_m8521ac0c4e47e309 > arg1_m8521ac0c4e47e309 : arg1_m8521ac0c4e47e309 > arg0_m8521ac0c4e47e309;
   }

   public boolean isBefore(int arg0_mb0e914c5c4e68884, int arg1_mb0e914c5c4e68884) {
      return this.isPositive() ? arg0_mb0e914c5c4e68884 < arg1_mb0e914c5c4e68884 : arg1_mb0e914c5c4e68884 < arg0_mb0e914c5c4e68884;
   }

   public IntComparator coordinateValueComparator() {
      return this.coordinateValueComparator;
   }
}
