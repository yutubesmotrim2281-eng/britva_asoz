package net.minecraft.client.gui.components.events;

import javax.annotation.Nullable;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.components.TabOrderedElement;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.navigation.ScreenDirection;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public interface GuiEventListener extends TabOrderedElement {
   long DOUBLE_CLICK_THRESHOLD_MS = 250L;

   default ScreenRectangle getBorderForArrowNavigation(ScreenDirection arg0_maafda74d353c6537) {
      return this.getRectangle().getBorder(arg0_maafda74d353c6537);
   }

   @Nullable
   default ComponentPath getCurrentFocusPath() {
      return this.isFocused() ? ComponentPath.leaf(this) : null;
   }

   default boolean mouseDragged(
      double arg0_m08613a46bf982023, double arg1_m08613a46bf982023, int arg2_m08613a46bf982023, double arg3_m08613a46bf982023, double arg4_m08613a46bf982023
   ) {
      return false;
   }

   default void mouseMoved(double arg0_mc41a24553d99c2b6, double arg1_mc41a24553d99c2b6) {
   }

   default boolean mouseClicked(double arg0_m06bbb87e56e30a6e, double arg1_m06bbb87e56e30a6e, int arg2_m06bbb87e56e30a6e) {
      return false;
   }

   void setFocused(boolean var1);

   @Nullable
   default ComponentPath nextFocusPath(FocusNavigationEvent arg0_m395e1bec8d48373e) {
      return null;
   }

   default boolean keyPressed(int arg0_mfd296f478178125c, int arg1_mfd296f478178125c, int arg2_mfd296f478178125c) {
      return false;
   }

   boolean isFocused();

   default boolean charTyped(char arg0_m10282a6352160d30, int arg1_m10282a6352160d30) {
      return false;
   }

   default ScreenRectangle getRectangle() {
      return ScreenRectangle.empty();
   }

   default boolean keyReleased(int arg0_mbc568b8edc3612c7, int arg1_mbc568b8edc3612c7, int arg2_mbc568b8edc3612c7) {
      return false;
   }

   default boolean mouseScrolled(double arg0_m243428ad27ebd873, double arg1_m243428ad27ebd873, double arg2_m243428ad27ebd873, double arg3_m243428ad27ebd873) {
      return false;
   }

   default boolean isMouseOver(double arg0_m8b3e3fd97ed63e91, double arg1_m8b3e3fd97ed63e91) {
      return false;
   }

   default boolean mouseReleased(double arg0_m0d168e6aebd5b8bf, double arg1_m0d168e6aebd5b8bf, int arg2_m0d168e6aebd5b8bf) {
      return false;
   }
}
