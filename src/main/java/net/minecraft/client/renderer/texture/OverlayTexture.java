package net.minecraft.client.renderer.texture;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.util.ARGB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class OverlayTexture implements AutoCloseable {
   private static final int SIZE = 16;
   public static final int NO_WHITE_U = 0;
   public static final int RED_OVERLAY_V = 3;
   public static final int WHITE_OVERLAY_V = 10;
   public static final int NO_OVERLAY = pack(0, 10);
   private final DynamicTexture texture = new DynamicTexture(16, 16, false);

   public static int pack(int arg0_m78d6cdf6b2730096, int arg1_m78d6cdf6b2730096) {
      return arg0_m78d6cdf6b2730096 | arg1_m78d6cdf6b2730096 << 16;
   }

   public int britvaTexture() {
      return this.texture.getId();
   }

   public static int u(float arg0_m39773e84c5bdc84a) {
      return (int)(arg0_m39773e84c5bdc84a * 15.0F);
   }

   public static int pack(float arg0_m4a0e0f75176ae784, boolean arg1_m4a0e0f75176ae784) {
      return pack(u(arg0_m4a0e0f75176ae784), v(arg1_m4a0e0f75176ae784));
   }

   public static int v(boolean arg0_m5cc2f0ae0961aba0) {
      return arg0_m5cc2f0ae0961aba0 ? 3 : 10;
   }

   public void setupOverlayColor() {
      RenderSystem.setupOverlayColor(this.texture.getId(), 16);
   }

   @Override
   public void close() {
      this.texture.close();
   }

   public OverlayTexture() {
      NativeImage local1_1_ma549c2e7c950763d = this.texture.getPixels();

      for (int local2_2_ma549c2e7c950763d = 0; local2_2_ma549c2e7c950763d < 16; local2_2_ma549c2e7c950763d++) {
         for (int local3_3_ma549c2e7c950763d = 0; local3_3_ma549c2e7c950763d < 16; local3_3_ma549c2e7c950763d++) {
            if (local2_2_ma549c2e7c950763d < 8) {
               local1_1_ma549c2e7c950763d.setPixel(local3_3_ma549c2e7c950763d, local2_2_ma549c2e7c950763d, -1291911168);
            } else {
               int local4_5_ma549c2e7c950763d = (int)((1.0F - local3_3_ma549c2e7c950763d / 15.0F * 0.75F) * 255.0F);
               local1_1_ma549c2e7c950763d.setPixel(local3_3_ma549c2e7c950763d, local2_2_ma549c2e7c950763d, ARGB.color(local4_5_ma549c2e7c950763d, -1));
            }
         }
      }

      RenderSystem.activeTexture(33985);
      this.texture.bind();
      this.texture.setFilter(false, false);
      this.texture.setClamp(true);
      local1_1_ma549c2e7c950763d.upload(0, 0, 0, 0, 0, local1_1_ma549c2e7c950763d.getWidth(), local1_1_ma549c2e7c950763d.getHeight(), false);
      RenderSystem.activeTexture(33984);
   }

   public void teardownOverlayColor() {
      RenderSystem.teardownOverlayColor();
   }
}
