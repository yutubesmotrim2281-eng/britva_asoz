package net.minecraft.client.gui.layouts;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public interface LayoutSettings {
   LayoutSettings alignHorizontally(float var1);

   LayoutSettings paddingTop(int var1);

   LayoutSettings align(float var1, float var2);

   LayoutSettings padding(int var1, int var2, int var3, int var4);

   LayoutSettings.LayoutSettingsImpl getExposed();

   default LayoutSettings alignVerticallyBottom() {
      return this.alignVertically(1.0F);
   }

   default LayoutSettings alignHorizontallyLeft() {
      return this.alignHorizontally(0.0F);
   }

   LayoutSettings alignVertically(float var1);

   default LayoutSettings alignHorizontallyRight() {
      return this.alignHorizontally(1.0F);
   }

   LayoutSettings paddingVertical(int var1);

   LayoutSettings paddingRight(int var1);

   static LayoutSettings defaults() {
      return new LayoutSettings.LayoutSettingsImpl();
   }

   LayoutSettings paddingBottom(int var1);

   default LayoutSettings alignVerticallyMiddle() {
      return this.alignVertically(0.5F);
   }

   default LayoutSettings alignHorizontallyCenter() {
      return this.alignHorizontally(0.5F);
   }

   LayoutSettings padding(int var1, int var2);

   LayoutSettings paddingLeft(int var1);

   LayoutSettings copy();

   default LayoutSettings alignVerticallyTop() {
      return this.alignVertically(0.0F);
   }

   LayoutSettings padding(int var1);

   LayoutSettings paddingHorizontal(int var1);

   @OnlyIn(Dist.CLIENT)
   class LayoutSettingsImpl implements LayoutSettings {
      public int paddingLeft;
      public int paddingTop;
      public int paddingRight;
      public int paddingBottom;
      public float xAlignment;
      public float yAlignment;

      public LayoutSettings.LayoutSettingsImpl align(float arg0_mc01744437f2aa195, float arg1_mc01744437f2aa195) {
         this.xAlignment = arg0_mc01744437f2aa195;
         this.yAlignment = arg1_mc01744437f2aa195;
         return this;
      }

      public LayoutSettings.LayoutSettingsImpl paddingLeft(int arg0_m4eaea9bac8cb4134) {
         this.paddingLeft = arg0_m4eaea9bac8cb4134;
         return this;
      }

      public LayoutSettings.LayoutSettingsImpl alignHorizontally(float arg0_mab30a9628728b0ea) {
         this.xAlignment = arg0_mab30a9628728b0ea;
         return this;
      }

      @Override
      public LayoutSettings.LayoutSettingsImpl getExposed() {
         return this;
      }

      public LayoutSettings.LayoutSettingsImpl paddingTop(int arg0_m80cffc38714ef6d4) {
         this.paddingTop = arg0_m80cffc38714ef6d4;
         return this;
      }

      public LayoutSettings.LayoutSettingsImpl paddingHorizontal(int arg0_me90e2c00c3f77496) {
         return this.paddingLeft(arg0_me90e2c00c3f77496).paddingRight(arg0_me90e2c00c3f77496);
      }

      public LayoutSettingsImpl() {
      }

      public LayoutSettings.LayoutSettingsImpl alignVertically(float arg0_mc6b1bc0d5e2dfa1a) {
         this.yAlignment = arg0_mc6b1bc0d5e2dfa1a;
         return this;
      }

      public LayoutSettings.LayoutSettingsImpl paddingRight(int arg0_ma46f0cf90af4ae42) {
         this.paddingRight = arg0_ma46f0cf90af4ae42;
         return this;
      }

      public LayoutSettings.LayoutSettingsImpl padding(int arg0_ma91aa3b8897c9c1e, int arg1_ma91aa3b8897c9c1e) {
         return this.paddingHorizontal(arg0_ma91aa3b8897c9c1e).paddingVertical(arg1_ma91aa3b8897c9c1e);
      }

      public LayoutSettingsImpl(LayoutSettings.LayoutSettingsImpl arg0_m2ee6d8ec7468fb77) {
         this.paddingLeft = arg0_m2ee6d8ec7468fb77.paddingLeft;
         this.paddingTop = arg0_m2ee6d8ec7468fb77.paddingTop;
         this.paddingRight = arg0_m2ee6d8ec7468fb77.paddingRight;
         this.paddingBottom = arg0_m2ee6d8ec7468fb77.paddingBottom;
         this.xAlignment = arg0_m2ee6d8ec7468fb77.xAlignment;
         this.yAlignment = arg0_m2ee6d8ec7468fb77.yAlignment;
      }

      public LayoutSettings.LayoutSettingsImpl padding(
         int arg0_ma96e324464af5e64, int arg1_ma96e324464af5e64, int arg2_ma96e324464af5e64, int arg3_ma96e324464af5e64
      ) {
         return this.paddingLeft(arg0_ma96e324464af5e64)
            .paddingRight(arg2_ma96e324464af5e64)
            .paddingTop(arg1_ma96e324464af5e64)
            .paddingBottom(arg3_ma96e324464af5e64);
      }

      public LayoutSettings.LayoutSettingsImpl copy() {
         return new LayoutSettings.LayoutSettingsImpl(this);
      }

      public LayoutSettings.LayoutSettingsImpl paddingVertical(int arg0_m0302d308d1f351b9) {
         return this.paddingTop(arg0_m0302d308d1f351b9).paddingBottom(arg0_m0302d308d1f351b9);
      }

      public LayoutSettings.LayoutSettingsImpl paddingBottom(int arg0_m1eadbf4c8bfb435d) {
         this.paddingBottom = arg0_m1eadbf4c8bfb435d;
         return this;
      }

      public LayoutSettings.LayoutSettingsImpl padding(int arg0_medd7b0ae2f2722ca) {
         return this.padding(arg0_medd7b0ae2f2722ca, arg0_medd7b0ae2f2722ca);
      }
   }
}
