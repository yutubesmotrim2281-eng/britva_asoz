package com.mojang.realmsclient.gui;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class RowButton {
   public final int width;
   public final int height;
   public final int xOffset;
   public final int yOffset;

   public void drawForRowAt(
      GuiGraphics arg0_mdad050fccf20c25c, int arg1_mdad050fccf20c25c, int arg2_mdad050fccf20c25c, int arg3_mdad050fccf20c25c, int arg4_mdad050fccf20c25c
   ) {
      int local6_1_mdad050fccf20c25c = arg1_mdad050fccf20c25c + this.xOffset;
      int local7_2_mdad050fccf20c25c = arg2_mdad050fccf20c25c + this.yOffset;
      boolean local8_5_mdad050fccf20c25c = arg3_mdad050fccf20c25c >= local6_1_mdad050fccf20c25c
         && arg3_mdad050fccf20c25c <= local6_1_mdad050fccf20c25c + this.width
         && arg4_mdad050fccf20c25c >= local7_2_mdad050fccf20c25c
         && arg4_mdad050fccf20c25c <= local7_2_mdad050fccf20c25c + this.height;
      this.draw(arg0_mdad050fccf20c25c, local6_1_mdad050fccf20c25c, local7_2_mdad050fccf20c25c, local8_5_mdad050fccf20c25c);
   }

   public RowButton(int arg0_m0138c9426195b14d, int arg1_m0138c9426195b14d, int arg2_m0138c9426195b14d, int arg3_m0138c9426195b14d) {
      this.width = arg0_m0138c9426195b14d;
      this.height = arg1_m0138c9426195b14d;
      this.xOffset = arg2_m0138c9426195b14d;
      this.yOffset = arg3_m0138c9426195b14d;
   }

   public static void rowButtonMouseClicked(
      AbstractSelectionList<?> arg0_m1063267d36e97396,
      ObjectSelectionList.Entry<?> arg1_m1063267d36e97396,
      List<RowButton> arg2_m1063267d36e97396,
      int arg3_m1063267d36e97396,
      double arg4_m1063267d36e97396,
      double arg5_m1063267d36e97396
   ) {
      int local8_1_m1063267d36e97396 = arg0_m1063267d36e97396.children().indexOf(arg1_m1063267d36e97396);
      if (local8_1_m1063267d36e97396 > -1) {
         arg0_m1063267d36e97396.setSelectedIndex(local8_1_m1063267d36e97396);
         int local9_2_m1063267d36e97396 = arg0_m1063267d36e97396.getRowLeft();
         int local10_3_m1063267d36e97396 = arg0_m1063267d36e97396.getRowTop(local8_1_m1063267d36e97396);
         int local11_4_m1063267d36e97396 = (int)(arg4_m1063267d36e97396 - local9_2_m1063267d36e97396);
         int local12_5_m1063267d36e97396 = (int)(arg5_m1063267d36e97396 - local10_3_m1063267d36e97396);

         for (RowButton local14_7_m1063267d36e97396 : arg2_m1063267d36e97396) {
            if (local11_4_m1063267d36e97396 >= local14_7_m1063267d36e97396.xOffset
               && local11_4_m1063267d36e97396 <= local14_7_m1063267d36e97396.getRight()
               && local12_5_m1063267d36e97396 >= local14_7_m1063267d36e97396.yOffset
               && local12_5_m1063267d36e97396 <= local14_7_m1063267d36e97396.getBottom()) {
               local14_7_m1063267d36e97396.onClick(local8_1_m1063267d36e97396);
            }
         }
      }
   }

   protected abstract void draw(GuiGraphics var1, int var2, int var3, boolean var4);

   public abstract void onClick(int var1);

   public int getRight() {
      return this.xOffset + this.width;
   }

   public int getBottom() {
      return this.yOffset + this.height;
   }

   public static void drawButtonsInRow(
      GuiGraphics arg0_mb1df26e551bbae7a,
      List<RowButton> arg1_mb1df26e551bbae7a,
      AbstractSelectionList<?> arg2_mb1df26e551bbae7a,
      int arg3_mb1df26e551bbae7a,
      int arg4_mb1df26e551bbae7a,
      int arg5_mb1df26e551bbae7a,
      int arg6_mb1df26e551bbae7a
   ) {
      for (RowButton local8_2_mb1df26e551bbae7a : arg1_mb1df26e551bbae7a) {
         if (arg2_mb1df26e551bbae7a.getRowWidth() > local8_2_mb1df26e551bbae7a.getRight()) {
            local8_2_mb1df26e551bbae7a.drawForRowAt(
               arg0_mb1df26e551bbae7a, arg3_mb1df26e551bbae7a, arg4_mb1df26e551bbae7a, arg5_mb1df26e551bbae7a, arg6_mb1df26e551bbae7a
            );
         }
      }
   }
}
