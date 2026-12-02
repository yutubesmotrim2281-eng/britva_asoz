package net.minecraft.world.level;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;

public class ExplosionDamageCalculator {
   public Optional<Float> getBlockExplosionResistance(
      Explosion arg0_mf5ea9a7b3234b6cb,
      BlockGetter arg1_mf5ea9a7b3234b6cb,
      BlockPos arg2_mf5ea9a7b3234b6cb,
      BlockState arg3_mf5ea9a7b3234b6cb,
      FluidState arg4_mf5ea9a7b3234b6cb
   ) {
      return arg3_mf5ea9a7b3234b6cb.isAir() && arg4_mf5ea9a7b3234b6cb.isEmpty()
         ? Optional.empty()
         : Optional.of(Math.max(arg3_mf5ea9a7b3234b6cb.getBlock().getExplosionResistance(), arg4_mf5ea9a7b3234b6cb.getExplosionResistance()));
   }

   public float getEntityDamageAmount(Explosion arg0_md43143a6652986da, Entity arg1_md43143a6652986da, float arg2_md43143a6652986da) {
      float local4_1_md43143a6652986da = arg0_md43143a6652986da.radius() * 2.0F;
      Vec3 local5_2_md43143a6652986da = arg0_md43143a6652986da.center();
      double local6_3_md43143a6652986da = Math.sqrt(arg1_md43143a6652986da.distanceToSqr(local5_2_md43143a6652986da)) / local4_1_md43143a6652986da;
      double local8_4_md43143a6652986da = (1.0 - local6_3_md43143a6652986da) * arg2_md43143a6652986da;
      return (float)((local8_4_md43143a6652986da * local8_4_md43143a6652986da + local8_4_md43143a6652986da) / 2.0 * 7.0 * local4_1_md43143a6652986da + 1.0);
   }

   public boolean shouldDamageEntity(Explosion arg0_md23b843681e91a6e, Entity arg1_md23b843681e91a6e) {
      return true;
   }

   public float getKnockbackMultiplier(Entity arg0_mc905b20ebad06faf) {
      return 1.0F;
   }

   public boolean shouldBlockExplode(
      Explosion arg0_m747b0f174ae6dc82,
      BlockGetter arg1_m747b0f174ae6dc82,
      BlockPos arg2_m747b0f174ae6dc82,
      BlockState arg3_m747b0f174ae6dc82,
      float arg4_m747b0f174ae6dc82
   ) {
      return true;
   }
}
