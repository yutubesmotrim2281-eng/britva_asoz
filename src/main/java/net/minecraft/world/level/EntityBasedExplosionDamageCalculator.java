package net.minecraft.world.level;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

public class EntityBasedExplosionDamageCalculator extends ExplosionDamageCalculator {
   private final Entity source;

   public EntityBasedExplosionDamageCalculator(Entity arg0_me511548e6dd96ee2) {
      this.source = arg0_me511548e6dd96ee2;
   }

   @Override
   public boolean shouldBlockExplode(
      Explosion arg0_m281f4909f7113ff5,
      BlockGetter arg1_m281f4909f7113ff5,
      BlockPos arg2_m281f4909f7113ff5,
      BlockState arg3_m281f4909f7113ff5,
      float arg4_m281f4909f7113ff5
   ) {
      return this.source
         .shouldBlockExplode(arg0_m281f4909f7113ff5, arg1_m281f4909f7113ff5, arg2_m281f4909f7113ff5, arg3_m281f4909f7113ff5, arg4_m281f4909f7113ff5);
   }

   @Override
   public Optional<Float> getBlockExplosionResistance(
      Explosion arg0_mce8f62bfa1afb36f,
      BlockGetter arg1_mce8f62bfa1afb36f,
      BlockPos arg2_mce8f62bfa1afb36f,
      BlockState arg3_mce8f62bfa1afb36f,
      FluidState arg4_mce8f62bfa1afb36f
   ) {
      return super.getBlockExplosionResistance(
            arg0_mce8f62bfa1afb36f, arg1_mce8f62bfa1afb36f, arg2_mce8f62bfa1afb36f, arg3_mce8f62bfa1afb36f, arg4_mce8f62bfa1afb36f
         )
         .map(
            arg5_m1c491cbc4b48bfb2 -> this.source
               .getBlockExplosionResistance(
                  arg0_mce8f62bfa1afb36f,
                  arg1_mce8f62bfa1afb36f,
                  arg2_mce8f62bfa1afb36f,
                  arg3_mce8f62bfa1afb36f,
                  arg4_mce8f62bfa1afb36f,
                  arg5_m1c491cbc4b48bfb2
               )
         );
   }
}
