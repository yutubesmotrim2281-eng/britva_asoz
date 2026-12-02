package net.minecraft.client.renderer.debug;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Map;
import net.minecraft.Util;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class GameTestDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
   private static final float PADDING = 0.02F;
   private final Map<BlockPos, GameTestDebugRenderer.Marker> markers = Maps.newHashMap();

   @Override
   public void render(
      PoseStack arg0_m07ac6f7f44c72737,
      MultiBufferSource arg1_m07ac6f7f44c72737,
      double arg2_m07ac6f7f44c72737,
      double arg3_m07ac6f7f44c72737,
      double arg4_m07ac6f7f44c72737
   ) {
      long local9_1_m07ac6f7f44c72737 = Util.getMillis();
      this.markers.entrySet().removeIf(arg1_m647a3d5ecb405424 -> local9_1_m07ac6f7f44c72737 > arg1_m647a3d5ecb405424.getValue().removeAtTime);
      this.markers
         .forEach(
            (arg2_m214a109cd71308c9, arg3_m214a109cd71308c9) -> this.renderMarker(
               arg0_m07ac6f7f44c72737, arg1_m07ac6f7f44c72737, arg2_m214a109cd71308c9, arg3_m214a109cd71308c9
            )
         );
   }

   public void addMarker(BlockPos arg0_m88fe63604f3003ca, int arg1_m88fe63604f3003ca, String arg2_m88fe63604f3003ca, int arg3_m88fe63604f3003ca) {
      this.markers
         .put(
            arg0_m88fe63604f3003ca, new GameTestDebugRenderer.Marker(arg1_m88fe63604f3003ca, arg2_m88fe63604f3003ca, Util.getMillis() + arg3_m88fe63604f3003ca)
         );
   }

   @Override
   public void clear() {
      this.markers.clear();
   }

   private void renderMarker(
      PoseStack arg0_m94225d895add4f9e,
      MultiBufferSource arg1_m94225d895add4f9e,
      BlockPos arg2_m94225d895add4f9e,
      GameTestDebugRenderer.Marker arg3_m94225d895add4f9e
   ) {
      DebugRenderer.renderFilledBox(
         arg0_m94225d895add4f9e,
         arg1_m94225d895add4f9e,
         arg2_m94225d895add4f9e,
         0.02F,
         arg3_m94225d895add4f9e.getR(),
         arg3_m94225d895add4f9e.getG(),
         arg3_m94225d895add4f9e.getB(),
         arg3_m94225d895add4f9e.getA() * 0.75F
      );
      if (!arg3_m94225d895add4f9e.text.isEmpty()) {
         double local5_1_m94225d895add4f9e = arg2_m94225d895add4f9e.getX() + 0.5;
         double local7_2_m94225d895add4f9e = arg2_m94225d895add4f9e.getY() + 1.2;
         double local9_3_m94225d895add4f9e = arg2_m94225d895add4f9e.getZ() + 0.5;
         DebugRenderer.renderFloatingText(
            arg0_m94225d895add4f9e,
            arg1_m94225d895add4f9e,
            arg3_m94225d895add4f9e.text,
            local5_1_m94225d895add4f9e,
            local7_2_m94225d895add4f9e,
            local9_3_m94225d895add4f9e,
            -1,
            0.01F,
            true,
            0.0F,
            true
         );
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class Marker {
      public int color;
      public String text;
      public long removeAtTime;

      public float getR() {
         return (this.color >> 16 & 0xFF) / 255.0F;
      }

      public float getG() {
         return (this.color >> 8 & 0xFF) / 255.0F;
      }

      public float getB() {
         return (this.color & 0xFF) / 255.0F;
      }

      public Marker(int arg0_m4dafe554d6909dda, String arg1_m4dafe554d6909dda, long arg2_m4dafe554d6909dda) {
         this.color = arg0_m4dafe554d6909dda;
         this.text = arg1_m4dafe554d6909dda;
         this.removeAtTime = arg2_m4dafe554d6909dda;
      }

      public float getA() {
         return (this.color >> 24 & 0xFF) / 255.0F;
      }
   }
}
