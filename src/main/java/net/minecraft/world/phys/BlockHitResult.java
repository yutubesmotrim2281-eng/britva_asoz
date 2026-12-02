package net.minecraft.world.phys;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

public class BlockHitResult extends HitResult {
   private final Direction direction;
   private final BlockPos blockPos;
   private final boolean miss;
   private final boolean inside;
   private final boolean worldBorderHit;

   public BlockPos getBlockPos() {
      return this.blockPos;
   }

   private BlockHitResult(
      boolean arg0_m2333322c84762846,
      Vec3 arg1_m2333322c84762846,
      Direction arg2_m2333322c84762846,
      BlockPos arg3_m2333322c84762846,
      boolean arg4_m2333322c84762846,
      boolean arg5_m2333322c84762846
   ) {
      super(arg1_m2333322c84762846);
      this.miss = arg0_m2333322c84762846;
      this.direction = arg2_m2333322c84762846;
      this.blockPos = arg3_m2333322c84762846;
      this.inside = arg4_m2333322c84762846;
      this.worldBorderHit = arg5_m2333322c84762846;
   }

   public Direction getDirection() {
      return this.direction;
   }

   public BlockHitResult(Vec3 arg0_m86f2c413a389d856, Direction arg1_m86f2c413a389d856, BlockPos arg2_m86f2c413a389d856, boolean arg3_m86f2c413a389d856) {
      this(false, arg0_m86f2c413a389d856, arg1_m86f2c413a389d856, arg2_m86f2c413a389d856, arg3_m86f2c413a389d856, false);
   }

   public boolean isWorldBorderHit() {
      return this.worldBorderHit;
   }

   public BlockHitResult withDirection(Direction arg0_m1b8f30081d97c9bc) {
      return new BlockHitResult(this.miss, this.location, arg0_m1b8f30081d97c9bc, this.blockPos, this.inside, this.worldBorderHit);
   }

   public boolean isInside() {
      return this.inside;
   }

   public BlockHitResult withPosition(BlockPos arg0_m3d0960b6e6479db8) {
      return new BlockHitResult(this.miss, this.location, this.direction, arg0_m3d0960b6e6479db8, this.inside, this.worldBorderHit);
   }

   public BlockHitResult(
      Vec3 arg0_m93253ce999069d7a,
      Direction arg1_m93253ce999069d7a,
      BlockPos arg2_m93253ce999069d7a,
      boolean arg3_m93253ce999069d7a,
      boolean arg4_m93253ce999069d7a
   ) {
      this(false, arg0_m93253ce999069d7a, arg1_m93253ce999069d7a, arg2_m93253ce999069d7a, arg3_m93253ce999069d7a, arg4_m93253ce999069d7a);
   }

   public static BlockHitResult miss(Vec3 arg0_me23759254dc8a36d, Direction arg1_me23759254dc8a36d, BlockPos arg2_me23759254dc8a36d) {
      return new BlockHitResult(true, arg0_me23759254dc8a36d, arg1_me23759254dc8a36d, arg2_me23759254dc8a36d, false, false);
   }

   public BlockHitResult hitBorder() {
      return new BlockHitResult(this.miss, this.location, this.direction, this.blockPos, this.inside, true);
   }

   @Override
   public HitResult.Type getType() {
      return this.miss ? HitResult.Type.MISS : HitResult.Type.BLOCK;
   }
}
