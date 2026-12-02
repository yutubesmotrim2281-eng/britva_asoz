package net.minecraft.client.gui.layouts;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.Util;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class FrameLayout extends AbstractLayout {
   private final List<FrameLayout.ChildContainer> children = new ArrayList<>();
   private int minWidth;
   private int minHeight;
   private final LayoutSettings defaultChildLayoutSettings = LayoutSettings.defaults().align(0.5F, 0.5F);

   public static void alignInDimension(
      int arg0_m3ca2cb9964bd3308,
      int arg1_m3ca2cb9964bd3308,
      int arg2_m3ca2cb9964bd3308,
      Consumer<Integer> arg3_m3ca2cb9964bd3308,
      float arg4_m3ca2cb9964bd3308
   ) {
      int local5_1_m3ca2cb9964bd3308 = (int)Mth.lerp(arg4_m3ca2cb9964bd3308, 0.0F, arg1_m3ca2cb9964bd3308 - arg2_m3ca2cb9964bd3308);
      arg3_m3ca2cb9964bd3308.accept(arg0_m3ca2cb9964bd3308 + local5_1_m3ca2cb9964bd3308);
   }

   public LayoutSettings newChildLayoutSettings() {
      return this.defaultChildLayoutSettings.copy();
   }

   public LayoutSettings defaultChildLayoutSetting() {
      return this.defaultChildLayoutSettings;
   }

   @Override
   public void arrangeElements() {
      super.arrangeElements();
      int local1_1_mb81b354db2b61ee8 = this.minWidth;
      int local2_2_mb81b354db2b61ee8 = this.minHeight;

      for (FrameLayout.ChildContainer local4_4_mb81b354db2b61ee8 : this.children) {
         local1_1_mb81b354db2b61ee8 = Math.max(local1_1_mb81b354db2b61ee8, local4_4_mb81b354db2b61ee8.getWidth());
         local2_2_mb81b354db2b61ee8 = Math.max(local2_2_mb81b354db2b61ee8, local4_4_mb81b354db2b61ee8.getHeight());
      }

      for (FrameLayout.ChildContainer local4_8_mb81b354db2b61ee8 : this.children) {
         local4_8_mb81b354db2b61ee8.setX(this.getX(), local1_1_mb81b354db2b61ee8);
         local4_8_mb81b354db2b61ee8.setY(this.getY(), local2_2_mb81b354db2b61ee8);
      }

      this.width = local1_1_mb81b354db2b61ee8;
      this.height = local2_2_mb81b354db2b61ee8;
   }

   public static void centerInRectangle(LayoutElement arg0_m9f5f806e7ac351e6, ScreenRectangle arg1_m9f5f806e7ac351e6) {
      centerInRectangle(
         arg0_m9f5f806e7ac351e6,
         arg1_m9f5f806e7ac351e6.position().x(),
         arg1_m9f5f806e7ac351e6.position().y(),
         arg1_m9f5f806e7ac351e6.width(),
         arg1_m9f5f806e7ac351e6.height()
      );
   }

   public <T extends LayoutElement> T addChild(T arg0_m8e154dfdf626f1ce, LayoutSettings arg1_m8e154dfdf626f1ce) {
      this.children.add(new FrameLayout.ChildContainer(arg0_m8e154dfdf626f1ce, arg1_m8e154dfdf626f1ce));
      return arg0_m8e154dfdf626f1ce;
   }

   public FrameLayout setMinHeight(int arg0_md61bdd565793f25e) {
      this.minHeight = arg0_md61bdd565793f25e;
      return this;
   }

   public static void alignInRectangle(
      LayoutElement arg0_m47114afc01745573, ScreenRectangle arg1_m47114afc01745573, float arg2_m47114afc01745573, float arg3_m47114afc01745573
   ) {
      alignInRectangle(
         arg0_m47114afc01745573,
         arg1_m47114afc01745573.left(),
         arg1_m47114afc01745573.top(),
         arg1_m47114afc01745573.width(),
         arg1_m47114afc01745573.height(),
         arg2_m47114afc01745573,
         arg3_m47114afc01745573
      );
   }

   public static void alignInRectangle(
      LayoutElement arg0_m016272bc2fc674b9,
      int arg1_m016272bc2fc674b9,
      int arg2_m016272bc2fc674b9,
      int arg3_m016272bc2fc674b9,
      int arg4_m016272bc2fc674b9,
      float arg5_m016272bc2fc674b9,
      float arg6_m016272bc2fc674b9
   ) {
      alignInDimension(arg1_m016272bc2fc674b9, arg3_m016272bc2fc674b9, arg0_m016272bc2fc674b9.getWidth(), arg0_m016272bc2fc674b9::setX, arg5_m016272bc2fc674b9);
      alignInDimension(arg2_m016272bc2fc674b9, arg4_m016272bc2fc674b9, arg0_m016272bc2fc674b9.getHeight(), arg0_m016272bc2fc674b9::setY, arg6_m016272bc2fc674b9);
   }

   public static void centerInRectangle(
      LayoutElement arg0_m29766820a760e935, int arg1_m29766820a760e935, int arg2_m29766820a760e935, int arg3_m29766820a760e935, int arg4_m29766820a760e935
   ) {
      alignInRectangle(arg0_m29766820a760e935, arg1_m29766820a760e935, arg2_m29766820a760e935, arg3_m29766820a760e935, arg4_m29766820a760e935, 0.5F, 0.5F);
   }

   public FrameLayout() {
      this(0, 0, 0, 0);
   }

   public FrameLayout(int arg0_mdbef6a1823c99b8a, int arg1_mdbef6a1823c99b8a, int arg2_mdbef6a1823c99b8a, int arg3_mdbef6a1823c99b8a) {
      super(arg0_mdbef6a1823c99b8a, arg1_mdbef6a1823c99b8a, arg2_mdbef6a1823c99b8a, arg3_mdbef6a1823c99b8a);
      this.setMinDimensions(arg2_mdbef6a1823c99b8a, arg3_mdbef6a1823c99b8a);
   }

   public <T extends LayoutElement> T addChild(T arg0_m402177c904f69708) {
      return this.addChild(arg0_m402177c904f69708, this.newChildLayoutSettings());
   }

   public FrameLayout(int arg0_m958faf65a152b4ff, int arg1_m958faf65a152b4ff) {
      this(0, 0, arg0_m958faf65a152b4ff, arg1_m958faf65a152b4ff);
   }

   public FrameLayout setMinDimensions(int arg0_m428147b3901601e5, int arg1_m428147b3901601e5) {
      return this.setMinWidth(arg0_m428147b3901601e5).setMinHeight(arg1_m428147b3901601e5);
   }

   public FrameLayout setMinWidth(int arg0_ma02228d671020d97) {
      this.minWidth = arg0_ma02228d671020d97;
      return this;
   }

   public <T extends LayoutElement> T addChild(T arg0_m94ec14ad3aeb1caf, Consumer<LayoutSettings> arg1_m94ec14ad3aeb1caf) {
      return this.addChild(arg0_m94ec14ad3aeb1caf, Util.make(this.newChildLayoutSettings(), arg1_m94ec14ad3aeb1caf));
   }

   @Override
   public void visitChildren(Consumer<LayoutElement> arg0_mc7080e2ee5bcee33) {
      this.children.forEach(arg1_m9fc9da0b49478196 -> arg0_mc7080e2ee5bcee33.accept(arg1_m9fc9da0b49478196.child));
   }

   @OnlyIn(Dist.CLIENT)
   static class ChildContainer extends AbstractLayout.AbstractChildWrapper {
      protected ChildContainer(LayoutElement var1, LayoutSettings var2) {
         super(var1, var2);
      }
   }
}
