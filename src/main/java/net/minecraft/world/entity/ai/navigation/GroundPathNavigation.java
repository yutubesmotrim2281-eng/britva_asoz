package net.minecraft.world.entity.ai.navigation;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.Vec3;

public class GroundPathNavigation extends PathNavigation {
   private boolean avoidSun;

   @Override
   protected Vec3 getTempMobPos() {
      return new Vec3(this.mob.getX(), this.getSurfaceY(), this.mob.getZ());
   }

   @Override
   protected PathFinder createPathFinder(int arg0_mace34065d2eb9733) {
      this.nodeEvaluator = new WalkNodeEvaluator();
      return new PathFinder(this.nodeEvaluator, arg0_mace34065d2eb9733);
   }

   public void setAvoidSun(boolean arg0_m522bc97ce99569ee) {
      this.avoidSun = arg0_m522bc97ce99569ee;
   }

   private int getSurfaceY() {
      if (this.mob.isInWater() && this.canFloat()) {
         int local1_1_m333732125a6597c4 = this.mob.getBlockY();
         BlockState local2_2_m333732125a6597c4 = this.level.getBlockState(BlockPos.containing(this.mob.getX(), local1_1_m333732125a6597c4, this.mob.getZ()));
         int local3_3_m333732125a6597c4 = 0;

         while (local2_2_m333732125a6597c4.is(Blocks.WATER)) {
            local2_2_m333732125a6597c4 = this.level.getBlockState(BlockPos.containing(this.mob.getX(), ++local1_1_m333732125a6597c4, this.mob.getZ()));
            if (++local3_3_m333732125a6597c4 > 16) {
               return this.mob.getBlockY();
            }
         }

         return local1_1_m333732125a6597c4;
      } else {
         return Mth.floor(this.mob.getY() + 0.5);
      }
   }

   public void setCanWalkOverFences(boolean arg0_meebcbef420736e56) {
      this.nodeEvaluator.setCanWalkOverFences(arg0_meebcbef420736e56);
   }

   protected boolean hasValidPathType(PathType arg0_m021735f899493796) {
      if (arg0_m021735f899493796 == PathType.WATER) {
         return false;
      } else {
         return arg0_m021735f899493796 == PathType.LAVA ? false : arg0_m021735f899493796 != PathType.OPEN;
      }
   }

   public GroundPathNavigation(Mob arg0_m08706d5cdbcb3917, Level arg1_m08706d5cdbcb3917) {
      super(arg0_m08706d5cdbcb3917, arg1_m08706d5cdbcb3917);
   }

   public void setCanOpenDoors(boolean arg0_m0eabcfe050b0f871) {
      this.nodeEvaluator.setCanOpenDoors(arg0_m0eabcfe050b0f871);
   }

   @Override
   protected void trimPath() {
      super.trimPath();
      if (this.avoidSun) {
         if (this.level.canSeeSky(BlockPos.containing(this.mob.getX(), this.mob.getY() + 0.5, this.mob.getZ()))) {
            return;
         }

         for (int local1_2_mec66f26911b76148 = 0; local1_2_mec66f26911b76148 < this.path.getNodeCount(); local1_2_mec66f26911b76148++) {
            Node local2_3_mec66f26911b76148 = this.path.getNode(local1_2_mec66f26911b76148);
            if (this.level.canSeeSky(new BlockPos(local2_3_mec66f26911b76148.x, local2_3_mec66f26911b76148.y, local2_3_mec66f26911b76148.z))) {
               this.path.truncateNodes(local1_2_mec66f26911b76148);
               return;
            }
         }
      }
   }

   @Override
   public Path createPath(Entity arg0_m5d9b5bf72bbb7060, int arg1_m5d9b5bf72bbb7060) {
      return this.createPath(arg0_m5d9b5bf72bbb7060.blockPosition(), arg1_m5d9b5bf72bbb7060);
   }

   @Override
   public Path createPath(BlockPos arg0_m3c0727949af01e53, int arg1_m3c0727949af01e53) {
      LevelChunk local3_1_m3c0727949af01e53 = this.level
         .getChunkSource()
         .getChunkNow(SectionPos.blockToSectionCoord(arg0_m3c0727949af01e53.getX()), SectionPos.blockToSectionCoord(arg0_m3c0727949af01e53.getZ()));
      if (local3_1_m3c0727949af01e53 == null) {
         return null;
      }

      if (local3_1_m3c0727949af01e53.getBlockState(arg0_m3c0727949af01e53).isAir()) {
         BlockPos.MutableBlockPos local4_3_m3c0727949af01e53 = arg0_m3c0727949af01e53.mutable().move(Direction.DOWN);

         while (local4_3_m3c0727949af01e53.getY() > this.level.getMinY() && local3_1_m3c0727949af01e53.getBlockState(local4_3_m3c0727949af01e53).isAir()) {
            local4_3_m3c0727949af01e53.move(Direction.DOWN);
         }

         if (local4_3_m3c0727949af01e53.getY() > this.level.getMinY()) {
            return super.createPath(local4_3_m3c0727949af01e53.above(), arg1_m3c0727949af01e53);
         }

         local4_3_m3c0727949af01e53.setY(arg0_m3c0727949af01e53.getY() + 1);

         while (local4_3_m3c0727949af01e53.getY() <= this.level.getMaxY() && local3_1_m3c0727949af01e53.getBlockState(local4_3_m3c0727949af01e53).isAir()) {
            local4_3_m3c0727949af01e53.move(Direction.UP);
         }

         arg0_m3c0727949af01e53 = local4_3_m3c0727949af01e53;
      }

      if (!local3_1_m3c0727949af01e53.getBlockState(arg0_m3c0727949af01e53).isSolid()) {
         return super.createPath(arg0_m3c0727949af01e53, arg1_m3c0727949af01e53);
      }

      BlockPos.MutableBlockPos local4_10_m3c0727949af01e53 = arg0_m3c0727949af01e53.mutable().move(Direction.UP);

      while (local4_10_m3c0727949af01e53.getY() <= this.level.getMaxY() && local3_1_m3c0727949af01e53.getBlockState(local4_10_m3c0727949af01e53).isSolid()) {
         local4_10_m3c0727949af01e53.move(Direction.UP);
      }

      return super.createPath(local4_10_m3c0727949af01e53.immutable(), arg1_m3c0727949af01e53);
   }

   @Override
   protected boolean canUpdatePath() {
      return this.mob.onGround() || this.mob.isInLiquid() || this.mob.isPassenger();
   }
}
