package net.minecraft.world.level.block;

import com.google.common.base.MoreObjects;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class TripWireHookBlock extends Block {
   public static final MapCodec<TripWireHookBlock> CODEC = simpleCodec(TripWireHookBlock::new);
   public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
   public static final BooleanProperty ATTACHED = BlockStateProperties.ATTACHED;
   protected static final int WIRE_DIST_MIN = 1;
   protected static final int WIRE_DIST_MAX = 42;
   private static final int RECHECK_PERIOD = 10;
   protected static final int AABB_OFFSET = 3;
   protected static final VoxelShape NORTH_AABB = Block.box(5.0, 0.0, 10.0, 11.0, 10.0, 16.0);
   protected static final VoxelShape SOUTH_AABB = Block.box(5.0, 0.0, 0.0, 11.0, 10.0, 6.0);
   protected static final VoxelShape WEST_AABB = Block.box(10.0, 0.0, 5.0, 16.0, 10.0, 11.0);
   protected static final VoxelShape EAST_AABB = Block.box(0.0, 0.0, 5.0, 6.0, 10.0, 11.0);

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m1ab808c4a03676d2, BlockGetter arg1_m1ab808c4a03676d2, BlockPos arg2_m1ab808c4a03676d2, CollisionContext arg3_m1ab808c4a03676d2
   ) {
      switch ((Direction)arg0_m1ab808c4a03676d2.getValue(FACING)) {
         case EAST:
         default:
            return EAST_AABB;
         case WEST:
            return WEST_AABB;
         case SOUTH:
            return SOUTH_AABB;
         case NORTH:
            return NORTH_AABB;
      }
   }

   @Override
   protected boolean isSignalSource(BlockState arg0_m485379c97108d2f5) {
      return true;
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m4db0cec7cbf7abd0) {
      arg0_m4db0cec7cbf7abd0.add(FACING, POWERED, ATTACHED);
   }

   @Override
   protected int getDirectSignal(
      BlockState arg0_m46f81d46d5f44929, BlockGetter arg1_m46f81d46d5f44929, BlockPos arg2_m46f81d46d5f44929, Direction arg3_m46f81d46d5f44929
   ) {
      if (!arg0_m46f81d46d5f44929.getValue(POWERED)) {
         return 0;
      } else {
         return arg0_m46f81d46d5f44929.getValue(FACING) == arg3_m46f81d46d5f44929 ? 15 : 0;
      }
   }

   private static void emitState(
      Level arg0_m4994b62b003de78f,
      BlockPos arg1_m4994b62b003de78f,
      boolean arg2_m4994b62b003de78f,
      boolean arg3_m4994b62b003de78f,
      boolean arg4_m4994b62b003de78f,
      boolean arg5_m4994b62b003de78f
   ) {
      if (arg3_m4994b62b003de78f && !arg5_m4994b62b003de78f) {
         arg0_m4994b62b003de78f.playSound((Player)null, arg1_m4994b62b003de78f, SoundEvents.TRIPWIRE_CLICK_ON, SoundSource.BLOCKS, 0.4F, 0.6F);
         arg0_m4994b62b003de78f.gameEvent(null, GameEvent.BLOCK_ACTIVATE, arg1_m4994b62b003de78f);
      } else if (!arg3_m4994b62b003de78f && arg5_m4994b62b003de78f) {
         arg0_m4994b62b003de78f.playSound((Player)null, arg1_m4994b62b003de78f, SoundEvents.TRIPWIRE_CLICK_OFF, SoundSource.BLOCKS, 0.4F, 0.5F);
         arg0_m4994b62b003de78f.gameEvent(null, GameEvent.BLOCK_DEACTIVATE, arg1_m4994b62b003de78f);
      } else if (arg2_m4994b62b003de78f && !arg4_m4994b62b003de78f) {
         arg0_m4994b62b003de78f.playSound((Player)null, arg1_m4994b62b003de78f, SoundEvents.TRIPWIRE_ATTACH, SoundSource.BLOCKS, 0.4F, 0.7F);
         arg0_m4994b62b003de78f.gameEvent(null, GameEvent.BLOCK_ATTACH, arg1_m4994b62b003de78f);
      } else if (!arg2_m4994b62b003de78f && arg4_m4994b62b003de78f) {
         arg0_m4994b62b003de78f.playSound(
            (Player)null,
            arg1_m4994b62b003de78f,
            SoundEvents.TRIPWIRE_DETACH,
            SoundSource.BLOCKS,
            0.4F,
            1.2F / (arg0_m4994b62b003de78f.random.nextFloat() * 0.2F + 0.9F)
         );
         arg0_m4994b62b003de78f.gameEvent(null, GameEvent.BLOCK_DETACH, arg1_m4994b62b003de78f);
      }
   }

   public static void calculateState(
      Level arg0_m316f2f9a33bce40b,
      BlockPos arg1_m316f2f9a33bce40b,
      BlockState arg2_m316f2f9a33bce40b,
      boolean arg3_m316f2f9a33bce40b,
      boolean arg4_m316f2f9a33bce40b,
      int arg5_m316f2f9a33bce40b,
      @Nullable BlockState arg6_m316f2f9a33bce40b
   ) {
      Optional<Direction> local7_1_m316f2f9a33bce40b = arg2_m316f2f9a33bce40b.getOptionalValue(FACING);
      if (local7_1_m316f2f9a33bce40b.isPresent()) {
         Direction local8_2_m316f2f9a33bce40b = local7_1_m316f2f9a33bce40b.get();
         boolean local9_3_m316f2f9a33bce40b = arg2_m316f2f9a33bce40b.getOptionalValue(ATTACHED).orElse(false);
         boolean local10_4_m316f2f9a33bce40b = arg2_m316f2f9a33bce40b.getOptionalValue(POWERED).orElse(false);
         Block local11_5_m316f2f9a33bce40b = arg2_m316f2f9a33bce40b.getBlock();
         boolean local12_8_m316f2f9a33bce40b = !arg3_m316f2f9a33bce40b;
         boolean local13_9_m316f2f9a33bce40b = false;
         int local14_10_m316f2f9a33bce40b = 0;
         BlockState[] local15_11_m316f2f9a33bce40b = new BlockState[42];

         for (int local16_12_m316f2f9a33bce40b = 1; local16_12_m316f2f9a33bce40b < 42; local16_12_m316f2f9a33bce40b++) {
            BlockPos local17_13_m316f2f9a33bce40b = arg1_m316f2f9a33bce40b.relative(local8_2_m316f2f9a33bce40b, local16_12_m316f2f9a33bce40b);
            BlockState local18_14_m316f2f9a33bce40b = arg0_m316f2f9a33bce40b.getBlockState(local17_13_m316f2f9a33bce40b);
            if (local18_14_m316f2f9a33bce40b.is(Blocks.TRIPWIRE_HOOK)) {
               if (local18_14_m316f2f9a33bce40b.getValue(FACING) == local8_2_m316f2f9a33bce40b.getOpposite()) {
                  local14_10_m316f2f9a33bce40b = local16_12_m316f2f9a33bce40b;
               }
               break;
            }

            if (!local18_14_m316f2f9a33bce40b.is(Blocks.TRIPWIRE) && local16_12_m316f2f9a33bce40b != arg5_m316f2f9a33bce40b) {
               local15_11_m316f2f9a33bce40b[local16_12_m316f2f9a33bce40b] = null;
               local12_8_m316f2f9a33bce40b = false;
            } else {
               if (local16_12_m316f2f9a33bce40b == arg5_m316f2f9a33bce40b) {
                  local18_14_m316f2f9a33bce40b = MoreObjects.firstNonNull(arg6_m316f2f9a33bce40b, local18_14_m316f2f9a33bce40b);
               }

               boolean local19_20_m316f2f9a33bce40b = !local18_14_m316f2f9a33bce40b.getValue(TripWireBlock.DISARMED);
               boolean local20_21_m316f2f9a33bce40b = local18_14_m316f2f9a33bce40b.getValue(TripWireBlock.POWERED);
               local13_9_m316f2f9a33bce40b |= local19_20_m316f2f9a33bce40b && local20_21_m316f2f9a33bce40b;
               local15_11_m316f2f9a33bce40b[local16_12_m316f2f9a33bce40b] = local18_14_m316f2f9a33bce40b;
               if (local16_12_m316f2f9a33bce40b == arg5_m316f2f9a33bce40b) {
                  arg0_m316f2f9a33bce40b.scheduleTick(arg1_m316f2f9a33bce40b, local11_5_m316f2f9a33bce40b, 10);
                  local12_8_m316f2f9a33bce40b &= local19_20_m316f2f9a33bce40b;
               }
            }
         }

         local12_8_m316f2f9a33bce40b &= local14_10_m316f2f9a33bce40b > 1;
         local13_9_m316f2f9a33bce40b &= local12_8_m316f2f9a33bce40b;
         BlockState local16_28_m316f2f9a33bce40b = local11_5_m316f2f9a33bce40b.defaultBlockState()
            .trySetValue(ATTACHED, local12_8_m316f2f9a33bce40b)
            .trySetValue(POWERED, local13_9_m316f2f9a33bce40b);
         if (local14_10_m316f2f9a33bce40b > 0) {
            BlockPos local17_29_m316f2f9a33bce40b = arg1_m316f2f9a33bce40b.relative(local8_2_m316f2f9a33bce40b, local14_10_m316f2f9a33bce40b);
            Direction local18_30_m316f2f9a33bce40b = local8_2_m316f2f9a33bce40b.getOpposite();
            arg0_m316f2f9a33bce40b.setBlock(local17_29_m316f2f9a33bce40b, local16_28_m316f2f9a33bce40b.setValue(FACING, local18_30_m316f2f9a33bce40b), 3);
            notifyNeighbors(local11_5_m316f2f9a33bce40b, arg0_m316f2f9a33bce40b, local17_29_m316f2f9a33bce40b, local18_30_m316f2f9a33bce40b);
            emitState(
               arg0_m316f2f9a33bce40b,
               local17_29_m316f2f9a33bce40b,
               local12_8_m316f2f9a33bce40b,
               local13_9_m316f2f9a33bce40b,
               local9_3_m316f2f9a33bce40b,
               local10_4_m316f2f9a33bce40b
            );
         }

         emitState(
            arg0_m316f2f9a33bce40b,
            arg1_m316f2f9a33bce40b,
            local12_8_m316f2f9a33bce40b,
            local13_9_m316f2f9a33bce40b,
            local9_3_m316f2f9a33bce40b,
            local10_4_m316f2f9a33bce40b
         );
         if (!arg3_m316f2f9a33bce40b) {
            arg0_m316f2f9a33bce40b.setBlock(arg1_m316f2f9a33bce40b, local16_28_m316f2f9a33bce40b.setValue(FACING, local8_2_m316f2f9a33bce40b), 3);
            if (arg4_m316f2f9a33bce40b) {
               notifyNeighbors(local11_5_m316f2f9a33bce40b, arg0_m316f2f9a33bce40b, arg1_m316f2f9a33bce40b, local8_2_m316f2f9a33bce40b);
            }
         }

         if (local9_3_m316f2f9a33bce40b != local12_8_m316f2f9a33bce40b) {
            for (int local17_33_m316f2f9a33bce40b = 1; local17_33_m316f2f9a33bce40b < local14_10_m316f2f9a33bce40b; local17_33_m316f2f9a33bce40b++) {
               BlockPos local18_34_m316f2f9a33bce40b = arg1_m316f2f9a33bce40b.relative(local8_2_m316f2f9a33bce40b, local17_33_m316f2f9a33bce40b);
               BlockState local19_35_m316f2f9a33bce40b = local15_11_m316f2f9a33bce40b[local17_33_m316f2f9a33bce40b];
               if (local19_35_m316f2f9a33bce40b != null) {
                  BlockState local20_36_m316f2f9a33bce40b = arg0_m316f2f9a33bce40b.getBlockState(local18_34_m316f2f9a33bce40b);
                  if (local20_36_m316f2f9a33bce40b.is(Blocks.TRIPWIRE) || local20_36_m316f2f9a33bce40b.is(Blocks.TRIPWIRE_HOOK)) {
                     arg0_m316f2f9a33bce40b.setBlock(
                        local18_34_m316f2f9a33bce40b, local19_35_m316f2f9a33bce40b.trySetValue(ATTACHED, local12_8_m316f2f9a33bce40b), 3
                     );
                  }
               }
            }
         }
      }
   }

   public TripWireHookBlock(BlockBehaviour.Properties arg0_md29ba5e18a8b720a) {
      super(arg0_md29ba5e18a8b720a);
      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(POWERED, false).setValue(ATTACHED, false));
   }

   @Override
   protected BlockState rotate(BlockState arg0_m4de970c9e9e1ae1d, Rotation arg1_m4de970c9e9e1ae1d) {
      return arg0_m4de970c9e9e1ae1d.setValue(FACING, arg1_m4de970c9e9e1ae1d.rotate(arg0_m4de970c9e9e1ae1d.getValue(FACING)));
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m02a540c25978f44c) {
      BlockState local2_1_m02a540c25978f44c = this.defaultBlockState().setValue(POWERED, false).setValue(ATTACHED, false);
      LevelReader local3_2_m02a540c25978f44c = arg0_m02a540c25978f44c.getLevel();
      BlockPos local4_3_m02a540c25978f44c = arg0_m02a540c25978f44c.getClickedPos();
      Direction[] local5_4_m02a540c25978f44c = arg0_m02a540c25978f44c.getNearestLookingDirections();

      for (Direction local9_6_m02a540c25978f44c : local5_4_m02a540c25978f44c) {
         if (local9_6_m02a540c25978f44c.getAxis().isHorizontal()) {
            Direction local10_7_m02a540c25978f44c = local9_6_m02a540c25978f44c.getOpposite();
            local2_1_m02a540c25978f44c = local2_1_m02a540c25978f44c.setValue(FACING, local10_7_m02a540c25978f44c);
            if (local2_1_m02a540c25978f44c.canSurvive(local3_2_m02a540c25978f44c, local4_3_m02a540c25978f44c)) {
               return local2_1_m02a540c25978f44c;
            }
         }
      }

      return null;
   }

   private static void notifyNeighbors(
      Block arg0_m210b1a14891274f1, Level arg1_m210b1a14891274f1, BlockPos arg2_m210b1a14891274f1, Direction arg3_m210b1a14891274f1
   ) {
      Direction local4_1_m210b1a14891274f1 = arg3_m210b1a14891274f1.getOpposite();
      Orientation local5_2_m210b1a14891274f1 = ExperimentalRedstoneUtils.initialOrientation(arg1_m210b1a14891274f1, local4_1_m210b1a14891274f1, Direction.UP);
      arg1_m210b1a14891274f1.updateNeighborsAt(arg2_m210b1a14891274f1, arg0_m210b1a14891274f1, local5_2_m210b1a14891274f1);
      arg1_m210b1a14891274f1.updateNeighborsAt(arg2_m210b1a14891274f1.relative(local4_1_m210b1a14891274f1), arg0_m210b1a14891274f1, local5_2_m210b1a14891274f1);
   }

   @Override
   protected BlockState mirror(BlockState arg0_ma18dd5e8e15e2c92, Mirror arg1_ma18dd5e8e15e2c92) {
      return arg0_ma18dd5e8e15e2c92.rotate(arg1_ma18dd5e8e15e2c92.getRotation(arg0_ma18dd5e8e15e2c92.getValue(FACING)));
   }

   @Override
   public MapCodec<TripWireHookBlock> codec() {
      return CODEC;
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_m080215eea8b3362d,
      LevelReader arg1_m080215eea8b3362d,
      ScheduledTickAccess arg2_m080215eea8b3362d,
      BlockPos arg3_m080215eea8b3362d,
      Direction arg4_m080215eea8b3362d,
      BlockPos arg5_m080215eea8b3362d,
      BlockState arg6_m080215eea8b3362d,
      RandomSource arg7_m080215eea8b3362d
   ) {
      return arg4_m080215eea8b3362d.getOpposite() == arg0_m080215eea8b3362d.getValue(FACING)
            && !arg0_m080215eea8b3362d.canSurvive(arg1_m080215eea8b3362d, arg3_m080215eea8b3362d)
         ? Blocks.AIR.defaultBlockState()
         : super.updateShape(
            arg0_m080215eea8b3362d,
            arg1_m080215eea8b3362d,
            arg2_m080215eea8b3362d,
            arg3_m080215eea8b3362d,
            arg4_m080215eea8b3362d,
            arg5_m080215eea8b3362d,
            arg6_m080215eea8b3362d,
            arg7_m080215eea8b3362d
         );
   }

   @Override
   protected void tick(
      BlockState arg0_m286f80eae1ad8eee, ServerLevel arg1_m286f80eae1ad8eee, BlockPos arg2_m286f80eae1ad8eee, RandomSource arg3_m286f80eae1ad8eee
   ) {
      calculateState(arg1_m286f80eae1ad8eee, arg2_m286f80eae1ad8eee, arg0_m286f80eae1ad8eee, false, true, -1, null);
   }

   @Override
   public void setPlacedBy(
      Level arg0_m2d388196a432420d,
      BlockPos arg1_m2d388196a432420d,
      BlockState arg2_m2d388196a432420d,
      LivingEntity arg3_m2d388196a432420d,
      ItemStack arg4_m2d388196a432420d
   ) {
      calculateState(arg0_m2d388196a432420d, arg1_m2d388196a432420d, arg2_m2d388196a432420d, false, false, -1, null);
   }

   @Override
   protected void onRemove(
      BlockState arg0_m7035ed5cc3123b32,
      Level arg1_m7035ed5cc3123b32,
      BlockPos arg2_m7035ed5cc3123b32,
      BlockState arg3_m7035ed5cc3123b32,
      boolean arg4_m7035ed5cc3123b32
   ) {
      if (!arg4_m7035ed5cc3123b32 && !arg0_m7035ed5cc3123b32.is(arg3_m7035ed5cc3123b32.getBlock())) {
         boolean local6_1_m7035ed5cc3123b32 = arg0_m7035ed5cc3123b32.getValue(ATTACHED);
         boolean local7_2_m7035ed5cc3123b32 = arg0_m7035ed5cc3123b32.getValue(POWERED);
         if (local6_1_m7035ed5cc3123b32 || local7_2_m7035ed5cc3123b32) {
            calculateState(arg1_m7035ed5cc3123b32, arg2_m7035ed5cc3123b32, arg0_m7035ed5cc3123b32, true, false, -1, null);
         }

         if (local7_2_m7035ed5cc3123b32) {
            notifyNeighbors(this, arg1_m7035ed5cc3123b32, arg2_m7035ed5cc3123b32, arg0_m7035ed5cc3123b32.getValue(FACING));
         }

         super.onRemove(arg0_m7035ed5cc3123b32, arg1_m7035ed5cc3123b32, arg2_m7035ed5cc3123b32, arg3_m7035ed5cc3123b32, arg4_m7035ed5cc3123b32);
      }
   }

   @Override
   protected int getSignal(
      BlockState arg0_mac27cbb1374d49ca, BlockGetter arg1_mac27cbb1374d49ca, BlockPos arg2_mac27cbb1374d49ca, Direction arg3_mac27cbb1374d49ca
   ) {
      return arg0_mac27cbb1374d49ca.getValue(POWERED) ? 15 : 0;
   }

   @Override
   protected boolean canSurvive(BlockState arg0_m846821ee18b774a0, LevelReader arg1_m846821ee18b774a0, BlockPos arg2_m846821ee18b774a0) {
      Direction local4_1_m846821ee18b774a0 = arg0_m846821ee18b774a0.getValue(FACING);
      BlockPos local5_2_m846821ee18b774a0 = arg2_m846821ee18b774a0.relative(local4_1_m846821ee18b774a0.getOpposite());
      BlockState local6_3_m846821ee18b774a0 = arg1_m846821ee18b774a0.getBlockState(local5_2_m846821ee18b774a0);
      return local4_1_m846821ee18b774a0.getAxis().isHorizontal()
         && local6_3_m846821ee18b774a0.isFaceSturdy(arg1_m846821ee18b774a0, local5_2_m846821ee18b774a0, local4_1_m846821ee18b774a0);
   }
}
