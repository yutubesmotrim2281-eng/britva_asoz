package net.minecraft.world.entity.ai.goal;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;

public class DolphinJumpGoal extends JumpGoal {
   private static final int[] STEPS_TO_CHECK = new int[]{0, 1, 4, 5, 6, 7};
   private final Dolphin dolphin;
   private final int interval;
   private boolean breached;

   @Override
   public boolean canContinueToUse() {
      double local1_1_mfa0881efa3b3cf4c = this.dolphin.getDeltaMovement().y;
      return (
            !(local1_1_mfa0881efa3b3cf4c * local1_1_mfa0881efa3b3cf4c < 0.03F)
               || this.dolphin.getXRot() == 0.0F
               || !(Math.abs(this.dolphin.getXRot()) < 10.0F)
               || !this.dolphin.isInWater()
         )
         && !this.dolphin.onGround();
   }

   @Override
   public void stop() {
      this.dolphin.setXRot(0.0F);
   }

   @Override
   public boolean isInterruptable() {
      return false;
   }

   @Override
   public boolean canUse() {
      if (this.dolphin.getRandom().nextInt(this.interval) != 0) {
         return false;
      }

      Direction local1_2_m49c60e1dfeefb168 = this.dolphin.getMotionDirection();
      int local2_3_m49c60e1dfeefb168 = local1_2_m49c60e1dfeefb168.getStepX();
      int local3_4_m49c60e1dfeefb168 = local1_2_m49c60e1dfeefb168.getStepZ();
      BlockPos local4_5_m49c60e1dfeefb168 = this.dolphin.blockPosition();

      for (int local8_7_m49c60e1dfeefb168 : STEPS_TO_CHECK) {
         if (!this.waterIsClear(local4_5_m49c60e1dfeefb168, local2_3_m49c60e1dfeefb168, local3_4_m49c60e1dfeefb168, local8_7_m49c60e1dfeefb168)
            || !this.surfaceIsClear(local4_5_m49c60e1dfeefb168, local2_3_m49c60e1dfeefb168, local3_4_m49c60e1dfeefb168, local8_7_m49c60e1dfeefb168)) {
            return false;
         }
      }

      return true;
   }

   private boolean waterIsClear(BlockPos arg0_ma73bc6a9ee3d6399, int arg1_ma73bc6a9ee3d6399, int arg2_ma73bc6a9ee3d6399, int arg3_ma73bc6a9ee3d6399) {
      BlockPos local5_1_ma73bc6a9ee3d6399 = arg0_ma73bc6a9ee3d6399.offset(
         arg1_ma73bc6a9ee3d6399 * arg3_ma73bc6a9ee3d6399, 0, arg2_ma73bc6a9ee3d6399 * arg3_ma73bc6a9ee3d6399
      );
      return this.dolphin.level().getFluidState(local5_1_ma73bc6a9ee3d6399).is(FluidTags.WATER)
         && !this.dolphin.level().getBlockState(local5_1_ma73bc6a9ee3d6399).blocksMotion();
   }

   @Override
   public void tick() {
      boolean local1_1_m4b5c9465b6a68a42 = this.breached;
      if (!local1_1_m4b5c9465b6a68a42) {
         FluidState local2_2_m4b5c9465b6a68a42 = this.dolphin.level().getFluidState(this.dolphin.blockPosition());
         this.breached = local2_2_m4b5c9465b6a68a42.is(FluidTags.WATER);
      }

      if (this.breached && !local1_1_m4b5c9465b6a68a42) {
         this.dolphin.playSound(SoundEvents.DOLPHIN_JUMP, 1.0F, 1.0F);
      }

      Vec3 local2_5_m4b5c9465b6a68a42 = this.dolphin.getDeltaMovement();
      if (local2_5_m4b5c9465b6a68a42.y * local2_5_m4b5c9465b6a68a42.y < 0.03F && this.dolphin.getXRot() != 0.0F) {
         this.dolphin.setXRot(Mth.rotLerp(0.2F, this.dolphin.getXRot(), 0.0F));
      } else if (local2_5_m4b5c9465b6a68a42.length() > 1.0E-5F) {
         double local3_7_m4b5c9465b6a68a42 = local2_5_m4b5c9465b6a68a42.horizontalDistance();
         double local5_8_m4b5c9465b6a68a42 = Math.atan2(-local2_5_m4b5c9465b6a68a42.y, local3_7_m4b5c9465b6a68a42) * 180.0 / (float) Math.PI;
         this.dolphin.setXRot((float)local5_8_m4b5c9465b6a68a42);
      }
   }

   private boolean surfaceIsClear(BlockPos arg0_m9602bfa4f8bffd4a, int arg1_m9602bfa4f8bffd4a, int arg2_m9602bfa4f8bffd4a, int arg3_m9602bfa4f8bffd4a) {
      return this.dolphin
            .level()
            .getBlockState(arg0_m9602bfa4f8bffd4a.offset(arg1_m9602bfa4f8bffd4a * arg3_m9602bfa4f8bffd4a, 1, arg2_m9602bfa4f8bffd4a * arg3_m9602bfa4f8bffd4a))
            .isAir()
         && this.dolphin
            .level()
            .getBlockState(arg0_m9602bfa4f8bffd4a.offset(arg1_m9602bfa4f8bffd4a * arg3_m9602bfa4f8bffd4a, 2, arg2_m9602bfa4f8bffd4a * arg3_m9602bfa4f8bffd4a))
            .isAir();
   }

   @Override
   public void start() {
      Direction local1_1_me530bcbfcb39c952 = this.dolphin.getMotionDirection();
      this.dolphin
         .setDeltaMovement(this.dolphin.getDeltaMovement().add(local1_1_me530bcbfcb39c952.getStepX() * 0.6, 0.7, local1_1_me530bcbfcb39c952.getStepZ() * 0.6));
      this.dolphin.getNavigation().stop();
   }

   public DolphinJumpGoal(Dolphin arg0_m09ad13361b75bd65, int arg1_m09ad13361b75bd65) {
      this.dolphin = arg0_m09ad13361b75bd65;
      this.interval = reducedTickDelay(arg1_m09ad13361b75bd65);
   }
}
