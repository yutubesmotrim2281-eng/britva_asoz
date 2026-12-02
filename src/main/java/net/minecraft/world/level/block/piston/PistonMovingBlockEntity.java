package net.minecraft.world.level.block.piston;

import java.util.Iterator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.PistonType;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class PistonMovingBlockEntity extends BlockEntity {
   private static final int TICKS_TO_EXTEND = 2;
   private static final double PUSH_OFFSET = 0.01;
   public static final double TICK_MOVEMENT = 0.51;
   private BlockState movedState = Blocks.AIR.defaultBlockState();
   private Direction direction;
   private boolean extending;
   private boolean isSourcePiston;
   private static final ThreadLocal<Direction> NOCLIP = ThreadLocal.withInitial(() -> null);
   private float progress;
   private float progressO;
   private long lastTicked;
   private int deathTicks;

   @Override
   protected void loadAdditional(CompoundTag arg0_m122fdfce384b433d, HolderLookup.Provider arg1_m122fdfce384b433d) {
      super.loadAdditional(arg0_m122fdfce384b433d, arg1_m122fdfce384b433d);
      HolderGetter<Block> local3_3_m122fdfce384b433d = this.level != null ? this.level.holderLookup(Registries.BLOCK) : BuiltInRegistries.BLOCK;
      this.movedState = NbtUtils.readBlockState(local3_3_m122fdfce384b433d, arg0_m122fdfce384b433d.getCompound("blockState"));
      this.direction = Direction.from3DDataValue(arg0_m122fdfce384b433d.getInt("facing"));
      this.progress = arg0_m122fdfce384b433d.getFloat("progress");
      this.progressO = this.progress;
      this.extending = arg0_m122fdfce384b433d.getBoolean("extending");
      this.isSourcePiston = arg0_m122fdfce384b433d.getBoolean("source");
   }

   public Direction getMovementDirection() {
      return this.extending ? this.direction : this.direction.getOpposite();
   }

   public boolean isExtending() {
      return this.extending;
   }

   public Direction getDirection() {
      return this.direction;
   }

   private static void fixEntityWithinPistonBase(
      BlockPos arg0_m7e9bdd4bc0fc9f47, Entity arg1_m7e9bdd4bc0fc9f47, Direction arg2_m7e9bdd4bc0fc9f47, double arg3_m7e9bdd4bc0fc9f47
   ) {
      AABB local5_1_m7e9bdd4bc0fc9f47 = arg1_m7e9bdd4bc0fc9f47.getBoundingBox();
      AABB local6_2_m7e9bdd4bc0fc9f47 = Shapes.block().bounds().move(arg0_m7e9bdd4bc0fc9f47);
      if (local5_1_m7e9bdd4bc0fc9f47.intersects(local6_2_m7e9bdd4bc0fc9f47)) {
         Direction local7_3_m7e9bdd4bc0fc9f47 = arg2_m7e9bdd4bc0fc9f47.getOpposite();
         double local8_4_m7e9bdd4bc0fc9f47 = getMovement(local6_2_m7e9bdd4bc0fc9f47, local7_3_m7e9bdd4bc0fc9f47, local5_1_m7e9bdd4bc0fc9f47) + 0.01;
         double local10_5_m7e9bdd4bc0fc9f47 = getMovement(
               local6_2_m7e9bdd4bc0fc9f47, local7_3_m7e9bdd4bc0fc9f47, local5_1_m7e9bdd4bc0fc9f47.intersect(local6_2_m7e9bdd4bc0fc9f47)
            )
            + 0.01;
         if (Math.abs(local8_4_m7e9bdd4bc0fc9f47 - local10_5_m7e9bdd4bc0fc9f47) < 0.01) {
            local8_4_m7e9bdd4bc0fc9f47 = Math.min(local8_4_m7e9bdd4bc0fc9f47, arg3_m7e9bdd4bc0fc9f47) + 0.01;
            moveEntityByPiston(arg2_m7e9bdd4bc0fc9f47, arg1_m7e9bdd4bc0fc9f47, local8_4_m7e9bdd4bc0fc9f47, local7_3_m7e9bdd4bc0fc9f47);
         }
      }
   }

   private boolean isStickyForEntities() {
      return this.movedState.is(Blocks.HONEY_BLOCK);
   }

   private static void moveStuckEntities(
      Level arg0_mb3064b8a000c2f5f, BlockPos arg1_mb3064b8a000c2f5f, float arg2_mb3064b8a000c2f5f, PistonMovingBlockEntity arg3_mb3064b8a000c2f5f
   ) {
      if (arg3_mb3064b8a000c2f5f.isStickyForEntities()) {
         Direction local4_1_mb3064b8a000c2f5f = arg3_mb3064b8a000c2f5f.getMovementDirection();
         if (local4_1_mb3064b8a000c2f5f.getAxis().isHorizontal()) {
            double local5_2_mb3064b8a000c2f5f = arg3_mb3064b8a000c2f5f.movedState
               .getCollisionShape(arg0_mb3064b8a000c2f5f, arg1_mb3064b8a000c2f5f)
               .max(Direction.Axis.Y);
            AABB local7_3_mb3064b8a000c2f5f = moveByPositionAndProgress(
               arg1_mb3064b8a000c2f5f, new AABB(0.0, local5_2_mb3064b8a000c2f5f, 0.0, 1.0, 1.5000010000000001, 1.0), arg3_mb3064b8a000c2f5f
            );
            double local8_4_mb3064b8a000c2f5f = arg2_mb3064b8a000c2f5f - arg3_mb3064b8a000c2f5f.progress;

            for (Entity local11_6_mb3064b8a000c2f5f : arg0_mb3064b8a000c2f5f.getEntities(
               (Entity)null,
               local7_3_mb3064b8a000c2f5f,
               arg2_mb9ba8c9e0278bb10 -> matchesStickyCritera(local7_3_mb3064b8a000c2f5f, arg2_mb9ba8c9e0278bb10, arg1_mb3064b8a000c2f5f)
            )) {
               moveEntityByPiston(local4_1_mb3064b8a000c2f5f, local11_6_mb3064b8a000c2f5f, local8_4_mb3064b8a000c2f5f, local4_1_mb3064b8a000c2f5f);
            }
         }
      }
   }

   @Override
   protected void saveAdditional(CompoundTag arg0_m8cb5e3947284b8a3, HolderLookup.Provider arg1_m8cb5e3947284b8a3) {
      super.saveAdditional(arg0_m8cb5e3947284b8a3, arg1_m8cb5e3947284b8a3);
      arg0_m8cb5e3947284b8a3.put("blockState", NbtUtils.writeBlockState(this.movedState));
      arg0_m8cb5e3947284b8a3.putInt("facing", this.direction.get3DDataValue());
      arg0_m8cb5e3947284b8a3.putFloat("progress", this.progressO);
      arg0_m8cb5e3947284b8a3.putBoolean("extending", this.extending);
      arg0_m8cb5e3947284b8a3.putBoolean("source", this.isSourcePiston);
   }

   private BlockState getCollisionRelatedBlockState() {
      return !this.isExtending() && this.isSourcePiston() && this.movedState.getBlock() instanceof PistonBaseBlock
         ? Blocks.PISTON_HEAD
            .defaultBlockState()
            .setValue(PistonHeadBlock.SHORT, this.progress > 0.25F)
            .setValue(PistonHeadBlock.TYPE, this.movedState.is(Blocks.STICKY_PISTON) ? PistonType.STICKY : PistonType.DEFAULT)
            .setValue(PistonHeadBlock.FACING, this.movedState.getValue(PistonBaseBlock.FACING))
         : this.movedState;
   }

   @Override
   public CompoundTag getUpdateTag(HolderLookup.Provider arg0_m9d870e530398db3f) {
      return this.saveCustomOnly(arg0_m9d870e530398db3f);
   }

   public void finalTick() {
      if (this.level != null && (this.progressO < 1.0F || this.level.isClientSide)) {
         this.progress = 1.0F;
         this.progressO = this.progress;
         this.level.removeBlockEntity(this.worldPosition);
         this.setRemoved();
         if (this.level.getBlockState(this.worldPosition).is(Blocks.MOVING_PISTON)) {
            BlockState local1_2_m0cad2aaa2f886677;
            if (this.isSourcePiston) {
               local1_2_m0cad2aaa2f886677 = Blocks.AIR.defaultBlockState();
            } else {
               local1_2_m0cad2aaa2f886677 = Block.updateFromNeighbourShapes(this.movedState, this.level, this.worldPosition);
            }

            this.level.setBlock(this.worldPosition, local1_2_m0cad2aaa2f886677, 3);
            this.level
               .neighborChanged(
                  this.worldPosition,
                  local1_2_m0cad2aaa2f886677.getBlock(),
                  ExperimentalRedstoneUtils.initialOrientation(this.level, this.getPushDirection(), null)
               );
         }
      }
   }

   public float getProgress(float arg0_m62c2e694e1fd40ce) {
      if (arg0_m62c2e694e1fd40ce > 1.0F) {
         arg0_m62c2e694e1fd40ce = 1.0F;
      }

      return Mth.lerp(arg0_m62c2e694e1fd40ce, this.progressO, this.progress);
   }

   public float getXOff(float arg0_med6f231790edadc4) {
      return this.direction.getStepX() * this.getExtendedProgress(this.getProgress(arg0_med6f231790edadc4));
   }

   public VoxelShape getCollisionShape(BlockGetter arg0_m4f10f407cf2f7fd9, BlockPos arg1_m4f10f407cf2f7fd9) {
      VoxelShape local3_1_m4f10f407cf2f7fd9;
      if (!this.extending && this.isSourcePiston && this.movedState.getBlock() instanceof PistonBaseBlock) {
         local3_1_m4f10f407cf2f7fd9 = this.movedState
            .setValue(PistonBaseBlock.EXTENDED, true)
            .getCollisionShape(arg0_m4f10f407cf2f7fd9, arg1_m4f10f407cf2f7fd9);
      } else {
         local3_1_m4f10f407cf2f7fd9 = Shapes.empty();
      }

      Direction local4_4_m4f10f407cf2f7fd9 = NOCLIP.get();
      if (this.progress < 1.0 && local4_4_m4f10f407cf2f7fd9 == this.getMovementDirection()) {
         return local3_1_m4f10f407cf2f7fd9;
      }

      BlockState local5_10_m4f10f407cf2f7fd9;
      if (this.isSourcePiston()) {
         local5_10_m4f10f407cf2f7fd9 = Blocks.PISTON_HEAD
            .defaultBlockState()
            .setValue(PistonHeadBlock.FACING, this.direction)
            .setValue(PistonHeadBlock.SHORT, this.extending != 1.0F - this.progress < 0.25F);
      } else {
         local5_10_m4f10f407cf2f7fd9 = this.movedState;
      }

      float local6_13_m4f10f407cf2f7fd9 = this.getExtendedProgress(this.progress);
      double local7_14_m4f10f407cf2f7fd9 = this.direction.getStepX() * local6_13_m4f10f407cf2f7fd9;
      double local9_15_m4f10f407cf2f7fd9 = this.direction.getStepY() * local6_13_m4f10f407cf2f7fd9;
      double local11_16_m4f10f407cf2f7fd9 = this.direction.getStepZ() * local6_13_m4f10f407cf2f7fd9;
      return Shapes.or(
         local3_1_m4f10f407cf2f7fd9,
         local5_10_m4f10f407cf2f7fd9.getCollisionShape(arg0_m4f10f407cf2f7fd9, arg1_m4f10f407cf2f7fd9)
            .move(local7_14_m4f10f407cf2f7fd9, local9_15_m4f10f407cf2f7fd9, local11_16_m4f10f407cf2f7fd9)
      );
   }

   private static void moveEntityByPiston(
      Direction arg0_mfcc697756b4b4362, Entity arg1_mfcc697756b4b4362, double arg2_mfcc697756b4b4362, Direction arg3_mfcc697756b4b4362
   ) {
      NOCLIP.set(arg0_mfcc697756b4b4362);
      arg1_mfcc697756b4b4362.move(
         MoverType.PISTON,
         new Vec3(
            arg2_mfcc697756b4b4362 * arg3_mfcc697756b4b4362.getStepX(),
            arg2_mfcc697756b4b4362 * arg3_mfcc697756b4b4362.getStepY(),
            arg2_mfcc697756b4b4362 * arg3_mfcc697756b4b4362.getStepZ()
         )
      );
      arg1_mfcc697756b4b4362.applyEffectsFromBlocks();
      NOCLIP.set(null);
   }

   public PistonMovingBlockEntity(
      BlockPos arg0_m8755e4b4e91a6e21,
      BlockState arg1_m8755e4b4e91a6e21,
      BlockState arg2_m8755e4b4e91a6e21,
      Direction arg3_m8755e4b4e91a6e21,
      boolean arg4_m8755e4b4e91a6e21,
      boolean arg5_m8755e4b4e91a6e21
   ) {
      this(arg0_m8755e4b4e91a6e21, arg1_m8755e4b4e91a6e21);
      this.movedState = arg2_m8755e4b4e91a6e21;
      this.direction = arg3_m8755e4b4e91a6e21;
      this.extending = arg4_m8755e4b4e91a6e21;
      this.isSourcePiston = arg5_m8755e4b4e91a6e21;
   }

   public boolean isSourcePiston() {
      return this.isSourcePiston;
   }

   @Override
   public void setLevel(Level arg0_m63042bb405903c36) {
      super.setLevel(arg0_m63042bb405903c36);
      if (arg0_m63042bb405903c36.holderLookup(Registries.BLOCK).get(this.movedState.getBlock().builtInRegistryHolder().key()).isEmpty()) {
         this.movedState = Blocks.AIR.defaultBlockState();
      }
   }

   private static double getMovement(AABB arg0_m08a4c077703658f0, Direction arg1_m08a4c077703658f0, AABB arg2_m08a4c077703658f0) {
      switch (arg1_m08a4c077703658f0) {
         case EAST:
            return arg0_m08a4c077703658f0.maxX - arg2_m08a4c077703658f0.minX;
         case WEST:
            return arg2_m08a4c077703658f0.maxX - arg0_m08a4c077703658f0.minX;
         case UP:
         default:
            return arg0_m08a4c077703658f0.maxY - arg2_m08a4c077703658f0.minY;
         case DOWN:
            return arg2_m08a4c077703658f0.maxY - arg0_m08a4c077703658f0.minY;
         case SOUTH:
            return arg0_m08a4c077703658f0.maxZ - arg2_m08a4c077703658f0.minZ;
         case NORTH:
            return arg2_m08a4c077703658f0.maxZ - arg0_m08a4c077703658f0.minZ;
      }
   }

   public PistonMovingBlockEntity(BlockPos arg0_mceb27be481a5aae5, BlockState arg1_mceb27be481a5aae5) {
      super(BlockEntityType.PISTON, arg0_mceb27be481a5aae5, arg1_mceb27be481a5aae5);
   }

   private static AABB moveByPositionAndProgress(BlockPos arg0_m2d1b29e83b52b372, AABB arg1_m2d1b29e83b52b372, PistonMovingBlockEntity arg2_m2d1b29e83b52b372) {
      double local3_1_m2d1b29e83b52b372 = arg2_m2d1b29e83b52b372.getExtendedProgress(arg2_m2d1b29e83b52b372.progress);
      return arg1_m2d1b29e83b52b372.move(
         arg0_m2d1b29e83b52b372.getX() + local3_1_m2d1b29e83b52b372 * arg2_m2d1b29e83b52b372.direction.getStepX(),
         arg0_m2d1b29e83b52b372.getY() + local3_1_m2d1b29e83b52b372 * arg2_m2d1b29e83b52b372.direction.getStepY(),
         arg0_m2d1b29e83b52b372.getZ() + local3_1_m2d1b29e83b52b372 * arg2_m2d1b29e83b52b372.direction.getStepZ()
      );
   }

   public BlockState getMovedState() {
      return this.movedState;
   }

   public float getZOff(float arg0_m3de8f1de2c776a94) {
      return this.direction.getStepZ() * this.getExtendedProgress(this.getProgress(arg0_m3de8f1de2c776a94));
   }

   private float getExtendedProgress(float arg0_m0fc3ffc2bcd3f6fb) {
      return this.extending ? arg0_m0fc3ffc2bcd3f6fb - 1.0F : 1.0F - arg0_m0fc3ffc2bcd3f6fb;
   }

   public float getYOff(float arg0_m67b417ea95e06d1e) {
      return this.direction.getStepY() * this.getExtendedProgress(this.getProgress(arg0_m67b417ea95e06d1e));
   }

   public Direction getPushDirection() {
      return this.extending ? this.direction : this.direction.getOpposite();
   }

   public long getLastTicked() {
      return this.lastTicked;
   }

   private static void moveCollidedEntities(
      Level arg0_mbbc97dd59705a6bb, BlockPos arg1_mbbc97dd59705a6bb, float arg2_mbbc97dd59705a6bb, PistonMovingBlockEntity arg3_mbbc97dd59705a6bb
   ) {
      Direction local4_1_mbbc97dd59705a6bb = arg3_mbbc97dd59705a6bb.getMovementDirection();
      double local5_2_mbbc97dd59705a6bb = arg2_mbbc97dd59705a6bb - arg3_mbbc97dd59705a6bb.progress;
      VoxelShape local7_3_mbbc97dd59705a6bb = arg3_mbbc97dd59705a6bb.getCollisionRelatedBlockState()
         .getCollisionShape(arg0_mbbc97dd59705a6bb, arg1_mbbc97dd59705a6bb);
      if (!local7_3_mbbc97dd59705a6bb.isEmpty()) {
         AABB local8_4_mbbc97dd59705a6bb = moveByPositionAndProgress(arg1_mbbc97dd59705a6bb, local7_3_mbbc97dd59705a6bb.bounds(), arg3_mbbc97dd59705a6bb);
         List<Entity> local9_5_mbbc97dd59705a6bb = arg0_mbbc97dd59705a6bb.getEntities(
            null,
            PistonMath.getMovementArea(local8_4_mbbc97dd59705a6bb, local4_1_mbbc97dd59705a6bb, local5_2_mbbc97dd59705a6bb).minmax(local8_4_mbbc97dd59705a6bb)
         );
         if (!local9_5_mbbc97dd59705a6bb.isEmpty()) {
            List<AABB> local10_6_mbbc97dd59705a6bb = local7_3_mbbc97dd59705a6bb.toAabbs();
            boolean local11_7_mbbc97dd59705a6bb = arg3_mbbc97dd59705a6bb.movedState.is(Blocks.SLIME_BLOCK);
            java.util.Iterator<net.minecraft.world.entity.Entity> local12_8_mbbc97dd59705a6bb = local9_5_mbbc97dd59705a6bb.iterator();

            while (true) {
               Entity local13_10_mbbc97dd59705a6bb;
               while (true) {
                  if (!local12_8_mbbc97dd59705a6bb.hasNext()) {
                     return;
                  }

                  local13_10_mbbc97dd59705a6bb = (Entity)local12_8_mbbc97dd59705a6bb.next();
                  if (local13_10_mbbc97dd59705a6bb.getPistonPushReaction() != PushReaction.IGNORE) {
                     if (!local11_7_mbbc97dd59705a6bb) {
                        break;
                     }

                     if (!(local13_10_mbbc97dd59705a6bb instanceof ServerPlayer)) {
                        Vec3 local14_12_mbbc97dd59705a6bb = local13_10_mbbc97dd59705a6bb.getDeltaMovement();
                        double local15_13_mbbc97dd59705a6bb = local14_12_mbbc97dd59705a6bb.x;
                        double local17_14_mbbc97dd59705a6bb = local14_12_mbbc97dd59705a6bb.y;
                        double local19_15_mbbc97dd59705a6bb = local14_12_mbbc97dd59705a6bb.z;
                        switch (local4_1_mbbc97dd59705a6bb.getAxis()) {
                           case X:
                              local15_13_mbbc97dd59705a6bb = local4_1_mbbc97dd59705a6bb.getStepX();
                              break;
                           case Y:
                              local17_14_mbbc97dd59705a6bb = local4_1_mbbc97dd59705a6bb.getStepY();
                              break;
                           case Z:
                              local19_15_mbbc97dd59705a6bb = local4_1_mbbc97dd59705a6bb.getStepZ();
                        }

                        local13_10_mbbc97dd59705a6bb.setDeltaMovement(local15_13_mbbc97dd59705a6bb, local17_14_mbbc97dd59705a6bb, local19_15_mbbc97dd59705a6bb);
                        break;
                     }
                  }
               }

               double local14_21_mbbc97dd59705a6bb = 0.0;

               for (AABB local17_23_mbbc97dd59705a6bb : local10_6_mbbc97dd59705a6bb) {
                  AABB local18_24_mbbc97dd59705a6bb = PistonMath.getMovementArea(
                     moveByPositionAndProgress(arg1_mbbc97dd59705a6bb, local17_23_mbbc97dd59705a6bb, arg3_mbbc97dd59705a6bb),
                     local4_1_mbbc97dd59705a6bb,
                     local5_2_mbbc97dd59705a6bb
                  );
                  AABB local19_25_mbbc97dd59705a6bb = local13_10_mbbc97dd59705a6bb.getBoundingBox();
                  if (local18_24_mbbc97dd59705a6bb.intersects(local19_25_mbbc97dd59705a6bb)) {
                     local14_21_mbbc97dd59705a6bb = Math.max(
                        local14_21_mbbc97dd59705a6bb, getMovement(local18_24_mbbc97dd59705a6bb, local4_1_mbbc97dd59705a6bb, local19_25_mbbc97dd59705a6bb)
                     );
                     if (local14_21_mbbc97dd59705a6bb >= local5_2_mbbc97dd59705a6bb) {
                        break;
                     }
                  }
               }

               if (!(local14_21_mbbc97dd59705a6bb <= 0.0)) {
                  local14_21_mbbc97dd59705a6bb = Math.min(local14_21_mbbc97dd59705a6bb, local5_2_mbbc97dd59705a6bb) + 0.01;
                  moveEntityByPiston(local4_1_mbbc97dd59705a6bb, local13_10_mbbc97dd59705a6bb, local14_21_mbbc97dd59705a6bb, local4_1_mbbc97dd59705a6bb);
                  if (!arg3_mbbc97dd59705a6bb.extending && arg3_mbbc97dd59705a6bb.isSourcePiston) {
                     fixEntityWithinPistonBase(arg1_mbbc97dd59705a6bb, local13_10_mbbc97dd59705a6bb, local4_1_mbbc97dd59705a6bb, local5_2_mbbc97dd59705a6bb);
                  }
               }
            }
         }
      }
   }

   private static boolean matchesStickyCritera(AABB arg0_med582b627df13b9b, Entity arg1_med582b627df13b9b, BlockPos arg2_med582b627df13b9b) {
      return arg1_med582b627df13b9b.getPistonPushReaction() == PushReaction.NORMAL
         && arg1_med582b627df13b9b.onGround()
         && (
            arg1_med582b627df13b9b.isSupportedBy(arg2_med582b627df13b9b)
               || arg1_med582b627df13b9b.getX() >= arg0_med582b627df13b9b.minX
                  && arg1_med582b627df13b9b.getX() <= arg0_med582b627df13b9b.maxX
                  && arg1_med582b627df13b9b.getZ() >= arg0_med582b627df13b9b.minZ
                  && arg1_med582b627df13b9b.getZ() <= arg0_med582b627df13b9b.maxZ
         );
   }

   public static void tick(
      Level arg0_m95bdd5347719773d, BlockPos arg1_m95bdd5347719773d, BlockState arg2_m95bdd5347719773d, PistonMovingBlockEntity arg3_m95bdd5347719773d
   ) {
      arg3_m95bdd5347719773d.lastTicked = arg0_m95bdd5347719773d.getGameTime();
      arg3_m95bdd5347719773d.progressO = arg3_m95bdd5347719773d.progress;
      if (arg3_m95bdd5347719773d.progressO >= 1.0F) {
         if (arg0_m95bdd5347719773d.isClientSide && arg3_m95bdd5347719773d.deathTicks < 5) {
            arg3_m95bdd5347719773d.deathTicks++;
         } else {
            arg0_m95bdd5347719773d.removeBlockEntity(arg1_m95bdd5347719773d);
            arg3_m95bdd5347719773d.setRemoved();
            if (arg0_m95bdd5347719773d.getBlockState(arg1_m95bdd5347719773d).is(Blocks.MOVING_PISTON)) {
               BlockState local4_2_m95bdd5347719773d = Block.updateFromNeighbourShapes(
                  arg3_m95bdd5347719773d.movedState, arg0_m95bdd5347719773d, arg1_m95bdd5347719773d
               );
               if (local4_2_m95bdd5347719773d.isAir()) {
                  arg0_m95bdd5347719773d.setBlock(arg1_m95bdd5347719773d, arg3_m95bdd5347719773d.movedState, 84);
                  Block.updateOrDestroy(arg3_m95bdd5347719773d.movedState, local4_2_m95bdd5347719773d, arg0_m95bdd5347719773d, arg1_m95bdd5347719773d, 3);
               } else {
                  if (local4_2_m95bdd5347719773d.hasProperty(BlockStateProperties.WATERLOGGED)
                     && local4_2_m95bdd5347719773d.getValue(BlockStateProperties.WATERLOGGED)) {
                     local4_2_m95bdd5347719773d = local4_2_m95bdd5347719773d.setValue(BlockStateProperties.WATERLOGGED, false);
                  }

                  arg0_m95bdd5347719773d.setBlock(arg1_m95bdd5347719773d, local4_2_m95bdd5347719773d, 67);
                  arg0_m95bdd5347719773d.neighborChanged(
                     arg1_m95bdd5347719773d,
                     local4_2_m95bdd5347719773d.getBlock(),
                     ExperimentalRedstoneUtils.initialOrientation(arg0_m95bdd5347719773d, arg3_m95bdd5347719773d.getPushDirection(), null)
                  );
               }
            }
         }
      } else {
         float local4_7_m95bdd5347719773d = arg3_m95bdd5347719773d.progress + 0.5F;
         moveCollidedEntities(arg0_m95bdd5347719773d, arg1_m95bdd5347719773d, local4_7_m95bdd5347719773d, arg3_m95bdd5347719773d);
         moveStuckEntities(arg0_m95bdd5347719773d, arg1_m95bdd5347719773d, local4_7_m95bdd5347719773d, arg3_m95bdd5347719773d);
         arg3_m95bdd5347719773d.progress = local4_7_m95bdd5347719773d;
         if (arg3_m95bdd5347719773d.progress >= 1.0F) {
            arg3_m95bdd5347719773d.progress = 1.0F;
         }
      }
   }
}
