package net.minecraft.client.model.geom.builders;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class MaterialDefinition {
   final int xTexSize;
   final int yTexSize;

   public MaterialDefinition(int arg0_mfa69fe19317b746a, int arg1_mfa69fe19317b746a) {
      this.xTexSize = arg0_mfa69fe19317b746a;
      this.yTexSize = arg1_mfa69fe19317b746a;
   }
}
