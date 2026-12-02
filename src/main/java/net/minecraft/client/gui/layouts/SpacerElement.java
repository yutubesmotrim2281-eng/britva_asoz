package net.minecraft.client.gui.layouts;

import java.util.function.Consumer;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SpacerElement implements LayoutElement {
   private int x;
   private int y;
   private final int width;
   private final int height;

   public SpacerElement(int arg0_m0c5d353712eb155f, int arg1_m0c5d353712eb155f, int arg2_m0c5d353712eb155f, int arg3_m0c5d353712eb155f) {
      this.x = arg0_m0c5d353712eb155f;
      this.y = arg1_m0c5d353712eb155f;
      this.width = arg2_m0c5d353712eb155f;
      this.height = arg3_m0c5d353712eb155f;
   }

   public static SpacerElement width(int arg0_me489d62e0b9ef78f) {
      return new SpacerElement(arg0_me489d62e0b9ef78f, 0);
   }

   public static SpacerElement height(int arg0_m2ef2ea249bba133d) {
      return new SpacerElement(0, arg0_m2ef2ea249bba133d);
   }

   @Override
   public int getX() {
      return this.x;
   }

   @Override
   public int getY() {
      return this.y;
   }

   @Override
   public int getWidth() {
      return this.width;
   }

   @Override
   public int getHeight() {
      return this.height;
   }

   @Override
   public void visitWidgets(Consumer<AbstractWidget> arg0_m6215b08af892a451) {
   }

   @Override
   public void setX(int arg0_mcfcbaa2345e960a7) {
      this.x = arg0_mcfcbaa2345e960a7;
   }

   @Override
   public void setY(int arg0_m5d9eddf18f3dd088) {
      this.y = arg0_m5d9eddf18f3dd088;
   }

   public SpacerElement(int arg0_m07368f211be502fe, int arg1_m07368f211be502fe) {
      this(0, 0, arg0_m07368f211be502fe, arg1_m07368f211be502fe);
   }
}
