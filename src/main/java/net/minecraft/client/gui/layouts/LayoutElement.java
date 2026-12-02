package net.minecraft.client.gui.layouts;

import java.util.function.Consumer;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public interface LayoutElement {
   int getY();

   default void setPosition(int arg0_mf800f03927394724, int arg1_mf800f03927394724) {
      this.setX(arg0_mf800f03927394724);
      this.setY(arg1_mf800f03927394724);
   }

   int getWidth();

   void setY(int var1);

   void visitWidgets(Consumer<AbstractWidget> var1);

   int getHeight();

   void setX(int var1);

   int getX();

   default ScreenRectangle getRectangle() {
      return new ScreenRectangle(this.getX(), this.getY(), this.getWidth(), this.getHeight());
   }
}
