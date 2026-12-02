package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class SlimeBlock extends HalfTransparentBlock {
   public static final MapCodec<SlimeBlock> CODEC = simpleCodec(SlimeBlock::new);

   @Override
   public void updateEntityMovementAfterFallOn(BlockGetter arg0_m0f2a9acba1c0c770, Entity arg1_m0f2a9acba1c0c770) {
      if (arg1_m0f2a9acba1c0c770.isSuppressingBounce()) {
         super.updateEntityMovementAfterFallOn(arg0_m0f2a9acba1c0c770, arg1_m0f2a9acba1c0c770);
      } else {
         this.bounceUp(arg1_m0f2a9acba1c0c770);
      }
   }

   @Override
   public MapCodec<SlimeBlock> codec() {
      return CODEC;
   }

   private void bounceUp(Entity arg0_m58e4f0dede1e37ac) {
      Vec3 local2_1_m58e4f0dede1e37ac = arg0_m58e4f0dede1e37ac.getDeltaMovement();
      if (local2_1_m58e4f0dede1e37ac.y < 0.0) {
         double local3_4_m58e4f0dede1e37ac = arg0_m58e4f0dede1e37ac instanceof LivingEntity ? 1.0 : 0.8;
         arg0_m58e4f0dede1e37ac.setDeltaMovement(
            local2_1_m58e4f0dede1e37ac.x, -local2_1_m58e4f0dede1e37ac.y * local3_4_m58e4f0dede1e37ac, local2_1_m58e4f0dede1e37ac.z
         );
      }
   }

   @Override
   public void stepOn(Level arg0_m21690a069bab840c, BlockPos arg1_m21690a069bab840c, BlockState arg2_m21690a069bab840c, Entity arg3_m21690a069bab840c) {
      double local5_1_m21690a069bab840c = Math.abs(arg3_m21690a069bab840c.getDeltaMovement().y);
      if (local5_1_m21690a069bab840c < 0.1 && !arg3_m21690a069bab840c.isSteppingCarefully()) {
         double local7_2_m21690a069bab840c = 0.4 + local5_1_m21690a069bab840c * 0.2;
         arg3_m21690a069bab840c.setDeltaMovement(
            arg3_m21690a069bab840c.getDeltaMovement().multiply(local7_2_m21690a069bab840c, 1.0, local7_2_m21690a069bab840c)
         );
      }

      super.stepOn(arg0_m21690a069bab840c, arg1_m21690a069bab840c, arg2_m21690a069bab840c, arg3_m21690a069bab840c);
   }

   public SlimeBlock(BlockBehaviour.Properties arg0_m60c233bb8366ae86) {
      super(arg0_m60c233bb8366ae86);
   }

   @Override
   public void fallOn(
      Level arg0_m144423c7a0b9d754,
      BlockState arg1_m144423c7a0b9d754,
      BlockPos arg2_m144423c7a0b9d754,
      Entity arg3_m144423c7a0b9d754,
      float arg4_m144423c7a0b9d754
   ) {
      if (!arg3_m144423c7a0b9d754.isSuppressingBounce()) {
         arg3_m144423c7a0b9d754.causeFallDamage(arg4_m144423c7a0b9d754, 0.0F, arg0_m144423c7a0b9d754.damageSources().fall());
      }
   }
}
