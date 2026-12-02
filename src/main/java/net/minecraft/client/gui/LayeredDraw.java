package net.minecraft.client.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.client.DeltaTracker;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class LayeredDraw {
   public static final float Z_SEPARATION = 200.0F;
   private final List<LayeredDraw.Layer> layers = new ArrayList<>();

   private void renderInner(GuiGraphics var1, DeltaTracker var2) {
      for (LayeredDraw.Layer var4 : this.layers) {
         var4.render(var1, var2);
         var1.pose().translate(0.0F, 0.0F, 200.0F);
      }
   }

   public LayeredDraw add(LayeredDraw.Layer var1) {
      this.layers.add(var1);
      return this;
   }

   public void render(GuiGraphics var1, DeltaTracker var2) {
      var1.pose().pushPose();
      this.renderInner(var1, var2);
      var1.pose().popPose();
   }

   public LayeredDraw add(LayeredDraw var1, BooleanSupplier var2) {
      return this.add((var2x, var3) -> {
         if (var2.getAsBoolean()) {
            var1.renderInner(var2x, var3);
         }
      });
   }

   @OnlyIn(Dist.CLIENT)
   public interface Layer {
      void render(GuiGraphics var1, DeltaTracker var2);
   }
}
