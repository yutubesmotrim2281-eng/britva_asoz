package net.minecraft.client.gui.components;

import java.util.OptionalInt;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.SingleKeyCache;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class MultiLineTextWidget extends AbstractStringWidget {
   private OptionalInt maxWidth = OptionalInt.empty();
   private OptionalInt maxRows = OptionalInt.empty();
   private final SingleKeyCache<MultiLineTextWidget.CacheKey, MultiLineLabel> cache;
   private boolean centered = false;

   public MultiLineTextWidget(int arg0_m6904f64e9c56e152, int arg1_m6904f64e9c56e152, Component arg2_m6904f64e9c56e152, Font arg3_m6904f64e9c56e152) {
      super(arg0_m6904f64e9c56e152, arg1_m6904f64e9c56e152, 0, 0, arg2_m6904f64e9c56e152, arg3_m6904f64e9c56e152);
      this.cache = Util.singleKeyCache(
         arg1_ma3101f407068fa40 -> arg1_ma3101f407068fa40.maxRows.isPresent()
            ? MultiLineLabel.create(
               arg3_m6904f64e9c56e152, arg1_ma3101f407068fa40.maxWidth, arg1_ma3101f407068fa40.maxRows.getAsInt(), arg1_ma3101f407068fa40.message
            )
            : MultiLineLabel.create(arg3_m6904f64e9c56e152, arg1_ma3101f407068fa40.message, arg1_ma3101f407068fa40.maxWidth)
      );
      this.active = false;
   }

   public MultiLineTextWidget(Component arg0_mfd17f0e8c578b5a7, Font arg1_mfd17f0e8c578b5a7) {
      this(0, 0, arg0_mfd17f0e8c578b5a7, arg1_mfd17f0e8c578b5a7);
   }

   public MultiLineTextWidget setMaxRows(int arg0_mff9735d2f40a38ad) {
      this.maxRows = OptionalInt.of(arg0_mff9735d2f40a38ad);
      return this;
   }

   @Override
   public int getWidth() {
      return this.cache.getValue(this.getFreshCacheKey()).getWidth();
   }

   public MultiLineTextWidget setColor(int arg0_mdb44d96673553c01) {
      super.setColor(arg0_mdb44d96673553c01);
      return this;
   }

   public MultiLineTextWidget setCentered(boolean arg0_mc6cdcf89c8dca204) {
      this.centered = arg0_mc6cdcf89c8dca204;
      return this;
   }

   @Override
   public void renderWidget(GuiGraphics arg0_med8799c05d83b4dd, int arg1_med8799c05d83b4dd, int arg2_med8799c05d83b4dd, float arg3_med8799c05d83b4dd) {
      MultiLineLabel local5_1_med8799c05d83b4dd = this.cache.getValue(this.getFreshCacheKey());
      int local6_2_med8799c05d83b4dd = this.getX();
      int local7_3_med8799c05d83b4dd = this.getY();
      int local8_4_med8799c05d83b4dd = 9;
      int local9_5_med8799c05d83b4dd = this.getColor();
      if (this.centered) {
         local5_1_med8799c05d83b4dd.renderCentered(
            arg0_med8799c05d83b4dd,
            local6_2_med8799c05d83b4dd + this.getWidth() / 2,
            local7_3_med8799c05d83b4dd,
            local8_4_med8799c05d83b4dd,
            local9_5_med8799c05d83b4dd
         );
      } else {
         local5_1_med8799c05d83b4dd.renderLeftAligned(
            arg0_med8799c05d83b4dd, local6_2_med8799c05d83b4dd, local7_3_med8799c05d83b4dd, local8_4_med8799c05d83b4dd, local9_5_med8799c05d83b4dd
         );
      }
   }

   @Override
   public int getHeight() {
      return this.cache.getValue(this.getFreshCacheKey()).getLineCount() * 9;
   }

   private MultiLineTextWidget.CacheKey getFreshCacheKey() {
      return new MultiLineTextWidget.CacheKey(this.getMessage(), this.maxWidth.orElse(Integer.MAX_VALUE), this.maxRows);
   }

   public MultiLineTextWidget setMaxWidth(int arg0_m78b4369c1c38d127) {
      this.maxWidth = OptionalInt.of(arg0_m78b4369c1c38d127);
      return this;
   }

   @OnlyIn(Dist.CLIENT)
   record CacheKey(Component message, int maxWidth, OptionalInt maxRows) {
   }
}
