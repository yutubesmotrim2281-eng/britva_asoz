package net.minecraft.world.level;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

public class SimpleExplosionDamageCalculator extends ExplosionDamageCalculator {
   private final boolean explodesBlocks;
   private final boolean damagesEntities;
   private final Optional<Float> knockbackMultiplier;
   private final Optional<HolderSet<Block>> immuneBlocks;

   public SimpleExplosionDamageCalculator(
      boolean arg0_m865302471967786c, boolean arg1_m865302471967786c, Optional<Float> arg2_m865302471967786c, Optional<HolderSet<Block>> arg3_m865302471967786c
   ) {
      this.explodesBlocks = arg0_m865302471967786c;
      this.damagesEntities = arg1_m865302471967786c;
      this.knockbackMultiplier = arg2_m865302471967786c;
      this.immuneBlocks = arg3_m865302471967786c;
   }

   @Override
   public boolean shouldDamageEntity(Explosion arg0_m1cbdd9f2a09ac987, Entity arg1_m1cbdd9f2a09ac987) {
      return this.damagesEntities;
   }

   @Override
   public Optional<Float> getBlockExplosionResistance(
      Explosion arg0_m052039beb5b61f82,
      BlockGetter arg1_m052039beb5b61f82,
      BlockPos arg2_m052039beb5b61f82,
      BlockState arg3_m052039beb5b61f82,
      FluidState arg4_m052039beb5b61f82
   ) {
      if (this.immuneBlocks.isPresent()) {
         return arg3_m052039beb5b61f82.is(this.immuneBlocks.get()) ? Optional.of(3600000.0F) : Optional.empty();
      } else {
         return super.getBlockExplosionResistance(
            arg0_m052039beb5b61f82, arg1_m052039beb5b61f82, arg2_m052039beb5b61f82, arg3_m052039beb5b61f82, arg4_m052039beb5b61f82
         );
      }
   }

   @Override
   public boolean shouldBlockExplode(
      Explosion arg0_m48cab9f5530f4e98,
      BlockGetter arg1_m48cab9f5530f4e98,
      BlockPos arg2_m48cab9f5530f4e98,
      BlockState arg3_m48cab9f5530f4e98,
      float arg4_m48cab9f5530f4e98
   ) {
      return this.explodesBlocks;
   }

   @Override
   public float getKnockbackMultiplier(Entity arg0_m77bae3e28c23f63c) {
      boolean local2_2_m77bae3e28c23f63c;
      if (arg0_m77bae3e28c23f63c instanceof Player local3_1_m77bae3e28c23f63c && local3_1_m77bae3e28c23f63c.getAbilities().flying) {
         local2_2_m77bae3e28c23f63c = true;
      } else {
         local2_2_m77bae3e28c23f63c = false;
      }

      boolean local3_5_m77bae3e28c23f63c = local2_2_m77bae3e28c23f63c;
      return local3_5_m77bae3e28c23f63c ? 0.0F : this.knockbackMultiplier.orElseGet(() -> super.getKnockbackMultiplier(arg0_m77bae3e28c23f63c));
   }
}
