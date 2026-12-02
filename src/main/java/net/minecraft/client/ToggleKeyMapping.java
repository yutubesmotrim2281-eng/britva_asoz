package net.minecraft.client;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.function.BooleanSupplier;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ToggleKeyMapping extends KeyMapping {
   private final BooleanSupplier needsToggle;

   public ToggleKeyMapping(String arg0_md202bc4f0de8f786, int arg1_md202bc4f0de8f786, String arg2_md202bc4f0de8f786, BooleanSupplier arg3_md202bc4f0de8f786) {
      super(arg0_md202bc4f0de8f786, InputConstants.Type.KEYSYM, arg1_md202bc4f0de8f786, arg2_md202bc4f0de8f786);
      this.needsToggle = arg3_md202bc4f0de8f786;
   }

   protected void reset() {
      super.setDown(false);
   }

   @Override
   public void setDown(boolean arg0_mde447ef50ac8f6b8) {
      if (this.needsToggle.getAsBoolean()) {
         if (arg0_mde447ef50ac8f6b8) {
            super.setDown(!this.isDown());
         }
      } else {
         super.setDown(arg0_mde447ef50ac8f6b8);
      }
   }
}
