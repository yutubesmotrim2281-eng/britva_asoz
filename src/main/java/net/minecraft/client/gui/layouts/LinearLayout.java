package net.minecraft.client.gui.layouts;

import java.util.function.Consumer;
import net.minecraft.Util;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class LinearLayout implements Layout {
   private final GridLayout wrapped;
   private final LinearLayout.Orientation orientation;
   private int nextChildIndex = 0;

   public LayoutSettings newCellSettings() {
      return this.wrapped.newCellSettings();
   }

   public <T extends LayoutElement> T addChild(T arg0_m3968fd430531ea2d, LayoutSettings arg1_m3968fd430531ea2d) {
      return this.orientation.addChild(this.wrapped, arg0_m3968fd430531ea2d, this.nextChildIndex++, arg1_m3968fd430531ea2d);
   }

   public static LinearLayout horizontal() {
      return new LinearLayout(LinearLayout.Orientation.HORIZONTAL);
   }

   @Override
   public int getWidth() {
      return this.wrapped.getWidth();
   }

   public LinearLayout spacing(int arg0_m33205455f0af96c4) {
      this.orientation.setSpacing(this.wrapped, arg0_m33205455f0af96c4);
      return this;
   }

   public LayoutSettings defaultCellSetting() {
      return this.wrapped.defaultCellSetting();
   }

   public <T extends LayoutElement> T addChild(T arg0_mb6b12c1903068aa4, Consumer<LayoutSettings> arg1_mb6b12c1903068aa4) {
      return this.orientation.addChild(this.wrapped, arg0_mb6b12c1903068aa4, this.nextChildIndex++, Util.make(this.newCellSettings(), arg1_mb6b12c1903068aa4));
   }

   public LinearLayout(int arg0_mdd39d6a727de50de, int arg1_mdd39d6a727de50de, LinearLayout.Orientation arg2_mdd39d6a727de50de) {
      this.wrapped = new GridLayout(arg0_mdd39d6a727de50de, arg1_mdd39d6a727de50de);
      this.orientation = arg2_mdd39d6a727de50de;
   }

   @Override
   public int getHeight() {
      return this.wrapped.getHeight();
   }

   @Override
   public void setX(int arg0_m102ad5855dbcde1f) {
      this.wrapped.setX(arg0_m102ad5855dbcde1f);
   }

   public static LinearLayout vertical() {
      return new LinearLayout(LinearLayout.Orientation.VERTICAL);
   }

   @Override
   public int getY() {
      return this.wrapped.getY();
   }

   @Override
   public int getX() {
      return this.wrapped.getX();
   }

   @Override
   public void visitChildren(Consumer<LayoutElement> arg0_medb73f3d3cec1df0) {
      this.wrapped.visitChildren(arg0_medb73f3d3cec1df0);
   }

   @Override
   public void setY(int arg0_mf8bdc11d9f1150a0) {
      this.wrapped.setY(arg0_mf8bdc11d9f1150a0);
   }

   public <T extends LayoutElement> T addChild(T arg0_md41a00d4ff489660) {
      return this.addChild(arg0_md41a00d4ff489660, this.newCellSettings());
   }

   @Override
   public void arrangeElements() {
      this.wrapped.arrangeElements();
   }

   private LinearLayout(LinearLayout.Orientation arg0_m5d3759a2818c9e56) {
      this(0, 0, arg0_m5d3759a2818c9e56);
   }

   @OnlyIn(Dist.CLIENT)
   public enum Orientation {
      HORIZONTAL,
      VERTICAL;

      void setSpacing(GridLayout arg0_m4debcb87e2fc2009, int arg1_m4debcb87e2fc2009) {
         switch (this) {
            case HORIZONTAL:
               arg0_m4debcb87e2fc2009.columnSpacing(arg1_m4debcb87e2fc2009);
               break;
            case VERTICAL:
               arg0_m4debcb87e2fc2009.rowSpacing(arg1_m4debcb87e2fc2009);
         }
      }

      public <T extends LayoutElement> T addChild(
         GridLayout arg0_me5d2554664b70f65, T arg1_me5d2554664b70f65, int arg2_me5d2554664b70f65, LayoutSettings arg3_me5d2554664b70f65
      ) {
         return (T)(switch (this) {
            case HORIZONTAL -> arg0_me5d2554664b70f65.addChild(arg1_me5d2554664b70f65, 0, arg2_me5d2554664b70f65, arg3_me5d2554664b70f65);
            case VERTICAL -> arg0_me5d2554664b70f65.addChild(arg1_me5d2554664b70f65, arg2_me5d2554664b70f65, 0, arg3_me5d2554664b70f65);
         });
      }
   }
}
