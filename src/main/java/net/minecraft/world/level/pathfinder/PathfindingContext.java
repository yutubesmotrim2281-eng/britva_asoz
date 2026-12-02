package net.minecraft.world.level.pathfinder;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.block.state.BlockState;

public class PathfindingContext {
   private final CollisionGetter level;
   @Nullable
   private final PathTypeCache cache;
   private final BlockPos mobPosition;
   private final BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();

   public BlockState getBlockState(BlockPos arg0_m22395cfa88e47f22) {
      return this.level.getBlockState(arg0_m22395cfa88e47f22);
   }

   public PathfindingContext(CollisionGetter arg0_m3bb46c1b2c387ee3, Mob arg1_m3bb46c1b2c387ee3) {
      this.level = arg0_m3bb46c1b2c387ee3;
      if (arg1_m3bb46c1b2c387ee3.level() instanceof ServerLevel local3_1_m3bb46c1b2c387ee3) {
         this.cache = local3_1_m3bb46c1b2c387ee3.getPathTypeCache();
      } else {
         this.cache = null;
      }

      this.mobPosition = arg1_m3bb46c1b2c387ee3.blockPosition();
   }

   public CollisionGetter level() {
      return this.level;
   }

   public PathType getPathTypeFromState(int arg0_m86aba2c6c5c94fea, int arg1_m86aba2c6c5c94fea, int arg2_m86aba2c6c5c94fea) {
      BlockPos local4_1_m86aba2c6c5c94fea = this.mutablePos.set(arg0_m86aba2c6c5c94fea, arg1_m86aba2c6c5c94fea, arg2_m86aba2c6c5c94fea);
      return this.cache == null
         ? WalkNodeEvaluator.getPathTypeFromState(this.level, local4_1_m86aba2c6c5c94fea)
         : this.cache.getOrCompute(this.level, local4_1_m86aba2c6c5c94fea);
   }

   public BlockPos mobPosition() {
      return this.mobPosition;
   }
}
