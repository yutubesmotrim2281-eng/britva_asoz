package net.minecraft.client.model.geom.builders;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
@FunctionalInterface
public interface MeshTransformer {
   static MeshTransformer scaling(float arg0_m81ba39935ae8ee27) {
      float local1_1_m81ba39935ae8ee27 = 24.016F * (1.0F - arg0_m81ba39935ae8ee27);
      return arg2_m0b050e5b246f2d30 -> arg2_m0b050e5b246f2d30.transformed(
         arg2_mdf1f28cd9739077a -> arg2_mdf1f28cd9739077a.scaled(arg0_m81ba39935ae8ee27).translated(0.0F, local1_1_m81ba39935ae8ee27, 0.0F)
      );
   }

   MeshDefinition apply(MeshDefinition var1);
}
