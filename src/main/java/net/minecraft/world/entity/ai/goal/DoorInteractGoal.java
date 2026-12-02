package net.minecraft.world.entity.ai.goal;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.util.GoalUtils;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;

public abstract class DoorInteractGoal extends Goal {
   protected Mob mob;
   protected BlockPos doorPos = BlockPos.ZERO;
   protected boolean hasDoor;
   private boolean passed;
   private float doorOpenDirX;
   private float doorOpenDirZ;

   public DoorInteractGoal(Mob arg0_m1c30b6d0872dd86f) {
      this.mob = arg0_m1c30b6d0872dd86f;
      if (!GoalUtils.hasGroundPathNavigation(arg0_m1c30b6d0872dd86f)) {
         throw new IllegalArgumentException("Unsupported mob type for DoorInteractGoal");
      }
   }

   protected boolean isOpen() {
      if (!this.hasDoor) {
         return false;
      } else {
         BlockState local1_2_m1cc4fd6ef2be27be = this.mob.level().getBlockState(this.doorPos);
         if (!(local1_2_m1cc4fd6ef2be27be.getBlock() instanceof DoorBlock)) {
            this.hasDoor = false;
            return false;
         } else {
            return local1_2_m1cc4fd6ef2be27be.getValue(DoorBlock.OPEN);
         }
      }
   }

   @Override
   public void tick() {
      float local1_1_mb1be77186825d189 = (float)(this.doorPos.getX() + 0.5 - this.mob.getX());
      float local2_2_mb1be77186825d189 = (float)(this.doorPos.getZ() + 0.5 - this.mob.getZ());
      float local3_3_mb1be77186825d189 = this.doorOpenDirX * local1_1_mb1be77186825d189 + this.doorOpenDirZ * local2_2_mb1be77186825d189;
      if (local3_3_mb1be77186825d189 < 0.0F) {
         this.passed = true;
      }
   }

   @Override
   public boolean canUse() {
      if (!GoalUtils.hasGroundPathNavigation(this.mob)) {
         return false;
      }

      if (!this.mob.horizontalCollision) {
         return false;
      }

      GroundPathNavigation local1_3_mea15c72c38679f69 = (GroundPathNavigation)this.mob.getNavigation();
      Path local2_4_mea15c72c38679f69 = local1_3_mea15c72c38679f69.getPath();
      if (local2_4_mea15c72c38679f69 != null && !local2_4_mea15c72c38679f69.isDone()) {
         for (int local3_5_mea15c72c38679f69 = 0;
            local3_5_mea15c72c38679f69 < Math.min(local2_4_mea15c72c38679f69.getNextNodeIndex() + 2, local2_4_mea15c72c38679f69.getNodeCount());
            local3_5_mea15c72c38679f69++
         ) {
            Node local4_6_mea15c72c38679f69 = local2_4_mea15c72c38679f69.getNode(local3_5_mea15c72c38679f69);
            this.doorPos = new BlockPos(local4_6_mea15c72c38679f69.x, local4_6_mea15c72c38679f69.y + 1, local4_6_mea15c72c38679f69.z);
            if (!(this.mob.distanceToSqr(this.doorPos.getX(), this.mob.getY(), this.doorPos.getZ()) > 2.25)) {
               this.hasDoor = DoorBlock.isWoodenDoor(this.mob.level(), this.doorPos);
               if (this.hasDoor) {
                  return true;
               }
            }
         }

         this.doorPos = this.mob.blockPosition().above();
         this.hasDoor = DoorBlock.isWoodenDoor(this.mob.level(), this.doorPos);
         return this.hasDoor;
      } else {
         return false;
      }
   }

   protected void setOpen(boolean arg0_mf6d41044ad3f41d0) {
      if (this.hasDoor) {
         BlockState local2_1_mf6d41044ad3f41d0 = this.mob.level().getBlockState(this.doorPos);
         if (local2_1_mf6d41044ad3f41d0.getBlock() instanceof DoorBlock) {
            ((DoorBlock)local2_1_mf6d41044ad3f41d0.getBlock())
               .setOpen(this.mob, this.mob.level(), local2_1_mf6d41044ad3f41d0, this.doorPos, arg0_mf6d41044ad3f41d0);
         }
      }
   }

   @Override
   public boolean requiresUpdateEveryTick() {
      return true;
   }

   @Override
   public boolean canContinueToUse() {
      return !this.passed;
   }

   @Override
   public void start() {
      this.passed = false;
      this.doorOpenDirX = (float)(this.doorPos.getX() + 0.5 - this.mob.getX());
      this.doorOpenDirZ = (float)(this.doorPos.getZ() + 0.5 - this.mob.getZ());
   }
}
