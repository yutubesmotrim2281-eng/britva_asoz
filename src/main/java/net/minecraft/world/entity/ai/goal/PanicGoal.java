package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;

public class PanicGoal extends Goal {
   public static final int WATER_CHECK_DISTANCE_VERTICAL = 1;
   protected final PathfinderMob mob;
   protected final double speedModifier;
   protected double posX;
   protected double posY;
   protected double posZ;
   protected boolean isRunning;
   private final Function<PathfinderMob, TagKey<DamageType>> panicCausingDamageTypes;

   @Override
   public void stop() {
      this.isRunning = false;
   }

   public PanicGoal(PathfinderMob arg0_m94c72d2fcce9f8f9, double arg1_m94c72d2fcce9f8f9, Function<PathfinderMob, TagKey<DamageType>> arg2_m94c72d2fcce9f8f9) {
      this.mob = arg0_m94c72d2fcce9f8f9;
      this.speedModifier = arg1_m94c72d2fcce9f8f9;
      this.panicCausingDamageTypes = arg2_m94c72d2fcce9f8f9;
      this.setFlags(EnumSet.of(Goal.Flag.MOVE));
   }

   public PanicGoal(PathfinderMob arg0_mb1bb86ba036931e3, double arg1_mb1bb86ba036931e3, TagKey<DamageType> arg2_mb1bb86ba036931e3) {
      this(arg0_mb1bb86ba036931e3, arg1_mb1bb86ba036931e3, arg1_m08ae036a7f9cef69 -> arg2_mb1bb86ba036931e3);
   }

   protected boolean shouldPanic() {
      return this.mob.getLastDamageSource() != null && this.mob.getLastDamageSource().is(this.panicCausingDamageTypes.apply(this.mob));
   }

   public boolean isRunning() {
      return this.isRunning;
   }

   protected boolean findRandomPosition() {
      Vec3 local1_1_mc8ce5a4a1c193e93 = DefaultRandomPos.getPos(this.mob, 5, 4);
      if (local1_1_mc8ce5a4a1c193e93 == null) {
         return false;
      }

      this.posX = local1_1_mc8ce5a4a1c193e93.x;
      this.posY = local1_1_mc8ce5a4a1c193e93.y;
      this.posZ = local1_1_mc8ce5a4a1c193e93.z;
      return true;
   }

   public PanicGoal(PathfinderMob arg0_m6678d76a4b2e2bb9, double arg1_m6678d76a4b2e2bb9) {
      this(arg0_m6678d76a4b2e2bb9, arg1_m6678d76a4b2e2bb9, DamageTypeTags.PANIC_CAUSES);
   }

   @Override
   public boolean canUse() {
      if (!this.shouldPanic()) {
         return false;
      }

      if (this.mob.isOnFire()) {
         BlockPos local1_2_mcd714a4c8faf3ff2 = this.lookForWater(this.mob.level(), this.mob, 5);
         if (local1_2_mcd714a4c8faf3ff2 != null) {
            this.posX = local1_2_mcd714a4c8faf3ff2.getX();
            this.posY = local1_2_mcd714a4c8faf3ff2.getY();
            this.posZ = local1_2_mcd714a4c8faf3ff2.getZ();
            return true;
         }
      }

      return this.findRandomPosition();
   }

   @Nullable
   protected BlockPos lookForWater(BlockGetter arg0_m562deefe690a7433, Entity arg1_m562deefe690a7433, int arg2_m562deefe690a7433) {
      BlockPos local4_1_m562deefe690a7433 = arg1_m562deefe690a7433.blockPosition();
      return !arg0_m562deefe690a7433.getBlockState(local4_1_m562deefe690a7433).getCollisionShape(arg0_m562deefe690a7433, local4_1_m562deefe690a7433).isEmpty()
         ? null
         : BlockPos.findClosestMatch(
               arg1_m562deefe690a7433.blockPosition(),
               arg2_m562deefe690a7433,
               1,
               arg1_m38999dce87b94954 -> arg0_m562deefe690a7433.getFluidState(arg1_m38999dce87b94954).is(FluidTags.WATER)
            )
            .orElse(null);
   }

   @Override
   public void start() {
      this.mob.getNavigation().moveTo(this.posX, this.posY, this.posZ, this.speedModifier);
      this.isRunning = true;
   }

   @Override
   public boolean canContinueToUse() {
      return !this.mob.getNavigation().isDone();
   }
}
