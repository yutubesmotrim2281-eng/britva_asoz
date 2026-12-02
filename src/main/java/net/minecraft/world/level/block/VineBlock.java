package net.minecraft.world.level.block;

import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.MapCodec;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class VineBlock extends Block {
   public static final MapCodec<VineBlock> CODEC = simpleCodec(VineBlock::new);
   public static final BooleanProperty UP = PipeBlock.UP;
   public static final BooleanProperty NORTH = PipeBlock.NORTH;
   public static final BooleanProperty EAST = PipeBlock.EAST;
   public static final BooleanProperty SOUTH = PipeBlock.SOUTH;
   public static final BooleanProperty WEST = PipeBlock.WEST;
   public static final Map<Direction, BooleanProperty> PROPERTY_BY_DIRECTION = PipeBlock.PROPERTY_BY_DIRECTION
      .entrySet()
      .stream()
      .filter(arg0_me65865b907ab120b -> arg0_me65865b907ab120b.getKey() != Direction.DOWN)
      .collect(Util.toMap());
   protected static final float AABB_OFFSET = 1.0F;
   private static final VoxelShape UP_AABB = Block.box(0.0, 15.0, 0.0, 16.0, 16.0, 16.0);
   private static final VoxelShape WEST_AABB = Block.box(0.0, 0.0, 0.0, 1.0, 16.0, 16.0);
   private static final VoxelShape EAST_AABB = Block.box(15.0, 0.0, 0.0, 16.0, 16.0, 16.0);
   private static final VoxelShape NORTH_AABB = Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 1.0);
   private static final VoxelShape SOUTH_AABB = Block.box(0.0, 0.0, 15.0, 16.0, 16.0, 16.0);
   private final Map<BlockState, VoxelShape> shapesCache;

   private boolean canSupportAtFace(BlockGetter arg0_m27e7cead874e57c0, BlockPos arg1_m27e7cead874e57c0, Direction arg2_m27e7cead874e57c0) {
      if (arg2_m27e7cead874e57c0 == Direction.DOWN) {
         return false;
      }

      BlockPos local4_2_m27e7cead874e57c0 = arg1_m27e7cead874e57c0.relative(arg2_m27e7cead874e57c0);
      if (isAcceptableNeighbour(arg0_m27e7cead874e57c0, local4_2_m27e7cead874e57c0, arg2_m27e7cead874e57c0)) {
         return true;
      }

      if (arg2_m27e7cead874e57c0.getAxis() == Direction.Axis.Y) {
         return false;
      }

      BooleanProperty local5_5_m27e7cead874e57c0 = PROPERTY_BY_DIRECTION.get(arg2_m27e7cead874e57c0);
      BlockState local6_6_m27e7cead874e57c0 = arg0_m27e7cead874e57c0.getBlockState(arg1_m27e7cead874e57c0.above());
      return local6_6_m27e7cead874e57c0.is(this) && local6_6_m27e7cead874e57c0.getValue(local5_5_m27e7cead874e57c0);
   }

   private BlockState copyRandomFaces(BlockState arg0_mc11b19a1bb3b42d8, BlockState arg1_mc11b19a1bb3b42d8, RandomSource arg2_mc11b19a1bb3b42d8) {
      for (Direction local5_2_mc11b19a1bb3b42d8 : Direction.Plane.HORIZONTAL) {
         if (arg2_mc11b19a1bb3b42d8.nextBoolean()) {
            BooleanProperty local6_3_mc11b19a1bb3b42d8 = getPropertyForFace(local5_2_mc11b19a1bb3b42d8);
            if (arg0_mc11b19a1bb3b42d8.getValue(local6_3_mc11b19a1bb3b42d8)) {
               arg1_mc11b19a1bb3b42d8 = arg1_mc11b19a1bb3b42d8.setValue(local6_3_mc11b19a1bb3b42d8, true);
            }
         }
      }

      return arg1_mc11b19a1bb3b42d8;
   }

   public VineBlock(BlockBehaviour.Properties arg0_m5c581d35e2fb6ae6) {
      super(arg0_m5c581d35e2fb6ae6);
      this.registerDefaultState(
         this.stateDefinition.any().setValue(UP, false).setValue(NORTH, false).setValue(EAST, false).setValue(SOUTH, false).setValue(WEST, false)
      );
      this.shapesCache = ImmutableMap.copyOf(
         this.stateDefinition.getPossibleStates().stream().collect(Collectors.toMap(Function.identity(), VineBlock::calculateShape))
      );
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m04989199df959c9a) {
      arg0_m04989199df959c9a.add(UP, NORTH, EAST, SOUTH, WEST);
   }

   private boolean canSpread(BlockGetter arg0_m2f8b9e0758cc8cc2, BlockPos arg1_m2f8b9e0758cc8cc2) {
      int local3_1_m2f8b9e0758cc8cc2 = 4;
      Iterable<BlockPos> local4_2_m2f8b9e0758cc8cc2 = BlockPos.betweenClosed(
         arg1_m2f8b9e0758cc8cc2.getX() - 4,
         arg1_m2f8b9e0758cc8cc2.getY() - 1,
         arg1_m2f8b9e0758cc8cc2.getZ() - 4,
         arg1_m2f8b9e0758cc8cc2.getX() + 4,
         arg1_m2f8b9e0758cc8cc2.getY() + 1,
         arg1_m2f8b9e0758cc8cc2.getZ() + 4
      );
      int local5_3_m2f8b9e0758cc8cc2 = 5;

      for (BlockPos local7_5_m2f8b9e0758cc8cc2 : local4_2_m2f8b9e0758cc8cc2) {
         if (arg0_m2f8b9e0758cc8cc2.getBlockState(local7_5_m2f8b9e0758cc8cc2).is(this)) {
            if (--local5_3_m2f8b9e0758cc8cc2 <= 0) {
               return false;
            }
         }
      }

      return true;
   }

   public static boolean isAcceptableNeighbour(BlockGetter arg0_maf58f617e2610135, BlockPos arg1_maf58f617e2610135, Direction arg2_maf58f617e2610135) {
      return MultifaceBlock.canAttachTo(
         arg0_maf58f617e2610135, arg2_maf58f617e2610135, arg1_maf58f617e2610135, arg0_maf58f617e2610135.getBlockState(arg1_maf58f617e2610135)
      );
   }

   private boolean hasHorizontalConnection(BlockState arg0_m4157ff0a5bdba76f) {
      return arg0_m4157ff0a5bdba76f.getValue(NORTH)
         || arg0_m4157ff0a5bdba76f.getValue(EAST)
         || arg0_m4157ff0a5bdba76f.getValue(SOUTH)
         || arg0_m4157ff0a5bdba76f.getValue(WEST);
   }

   @Override
   protected BlockState mirror(BlockState arg0_m042a47ab62dc92ef, Mirror arg1_m042a47ab62dc92ef) {
      switch (arg1_m042a47ab62dc92ef) {
         case LEFT_RIGHT:
            return arg0_m042a47ab62dc92ef.setValue(NORTH, arg0_m042a47ab62dc92ef.getValue(SOUTH)).setValue(SOUTH, arg0_m042a47ab62dc92ef.getValue(NORTH));
         case FRONT_BACK:
            return arg0_m042a47ab62dc92ef.setValue(EAST, arg0_m042a47ab62dc92ef.getValue(WEST)).setValue(WEST, arg0_m042a47ab62dc92ef.getValue(EAST));
         default:
            return super.mirror(arg0_m042a47ab62dc92ef, arg1_m042a47ab62dc92ef);
      }
   }

   @Override
   protected boolean propagatesSkylightDown(BlockState arg0_mb20fe51d5e932f64) {
      return true;
   }

   @Override
   protected void randomTick(
      BlockState arg0_m996a374b27cf1cc0, ServerLevel arg1_m996a374b27cf1cc0, BlockPos arg2_m996a374b27cf1cc0, RandomSource arg3_m996a374b27cf1cc0
   ) {
      if (arg1_m996a374b27cf1cc0.getGameRules().getBoolean(GameRules.RULE_DO_VINES_SPREAD) && arg3_m996a374b27cf1cc0.nextInt(4) == 0) {
         Direction local5_1_m996a374b27cf1cc0 = Direction.getRandom(arg3_m996a374b27cf1cc0);
         BlockPos local6_2_m996a374b27cf1cc0 = arg2_m996a374b27cf1cc0.above();
         if (local5_1_m996a374b27cf1cc0.getAxis().isHorizontal() && !arg0_m996a374b27cf1cc0.getValue(getPropertyForFace(local5_1_m996a374b27cf1cc0))) {
            if (this.canSpread(arg1_m996a374b27cf1cc0, arg2_m996a374b27cf1cc0)) {
               BlockPos local7_3_m996a374b27cf1cc0 = arg2_m996a374b27cf1cc0.relative(local5_1_m996a374b27cf1cc0);
               BlockState local8_4_m996a374b27cf1cc0 = arg1_m996a374b27cf1cc0.getBlockState(local7_3_m996a374b27cf1cc0);
               if (local8_4_m996a374b27cf1cc0.isAir()) {
                  Direction local9_5_m996a374b27cf1cc0 = local5_1_m996a374b27cf1cc0.getClockWise();
                  Direction local10_6_m996a374b27cf1cc0 = local5_1_m996a374b27cf1cc0.getCounterClockWise();
                  boolean local11_7_m996a374b27cf1cc0 = arg0_m996a374b27cf1cc0.getValue(getPropertyForFace(local9_5_m996a374b27cf1cc0));
                  boolean local12_8_m996a374b27cf1cc0 = arg0_m996a374b27cf1cc0.getValue(getPropertyForFace(local10_6_m996a374b27cf1cc0));
                  BlockPos local13_9_m996a374b27cf1cc0 = local7_3_m996a374b27cf1cc0.relative(local9_5_m996a374b27cf1cc0);
                  BlockPos local14_10_m996a374b27cf1cc0 = local7_3_m996a374b27cf1cc0.relative(local10_6_m996a374b27cf1cc0);
                  if (local11_7_m996a374b27cf1cc0 && isAcceptableNeighbour(arg1_m996a374b27cf1cc0, local13_9_m996a374b27cf1cc0, local9_5_m996a374b27cf1cc0)) {
                     arg1_m996a374b27cf1cc0.setBlock(
                        local7_3_m996a374b27cf1cc0, this.defaultBlockState().setValue(getPropertyForFace(local9_5_m996a374b27cf1cc0), true), 2
                     );
                  } else if (local12_8_m996a374b27cf1cc0
                     && isAcceptableNeighbour(arg1_m996a374b27cf1cc0, local14_10_m996a374b27cf1cc0, local10_6_m996a374b27cf1cc0)) {
                     arg1_m996a374b27cf1cc0.setBlock(
                        local7_3_m996a374b27cf1cc0, this.defaultBlockState().setValue(getPropertyForFace(local10_6_m996a374b27cf1cc0), true), 2
                     );
                  } else {
                     Direction local15_13_m996a374b27cf1cc0 = local5_1_m996a374b27cf1cc0.getOpposite();
                     if (local11_7_m996a374b27cf1cc0
                        && arg1_m996a374b27cf1cc0.isEmptyBlock(local13_9_m996a374b27cf1cc0)
                        && isAcceptableNeighbour(
                           arg1_m996a374b27cf1cc0, arg2_m996a374b27cf1cc0.relative(local9_5_m996a374b27cf1cc0), local15_13_m996a374b27cf1cc0
                        )) {
                        arg1_m996a374b27cf1cc0.setBlock(
                           local13_9_m996a374b27cf1cc0, this.defaultBlockState().setValue(getPropertyForFace(local15_13_m996a374b27cf1cc0), true), 2
                        );
                     } else if (local12_8_m996a374b27cf1cc0
                        && arg1_m996a374b27cf1cc0.isEmptyBlock(local14_10_m996a374b27cf1cc0)
                        && isAcceptableNeighbour(
                           arg1_m996a374b27cf1cc0, arg2_m996a374b27cf1cc0.relative(local10_6_m996a374b27cf1cc0), local15_13_m996a374b27cf1cc0
                        )) {
                        arg1_m996a374b27cf1cc0.setBlock(
                           local14_10_m996a374b27cf1cc0, this.defaultBlockState().setValue(getPropertyForFace(local15_13_m996a374b27cf1cc0), true), 2
                        );
                     } else if (arg3_m996a374b27cf1cc0.nextFloat() < 0.05
                        && isAcceptableNeighbour(arg1_m996a374b27cf1cc0, local7_3_m996a374b27cf1cc0.above(), Direction.UP)) {
                        arg1_m996a374b27cf1cc0.setBlock(local7_3_m996a374b27cf1cc0, this.defaultBlockState().setValue(UP, true), 2);
                     }
                  }
               } else if (isAcceptableNeighbour(arg1_m996a374b27cf1cc0, local7_3_m996a374b27cf1cc0, local5_1_m996a374b27cf1cc0)) {
                  arg1_m996a374b27cf1cc0.setBlock(
                     arg2_m996a374b27cf1cc0, arg0_m996a374b27cf1cc0.setValue(getPropertyForFace(local5_1_m996a374b27cf1cc0), true), 2
                  );
               }
            }
         } else {
            if (local5_1_m996a374b27cf1cc0 == Direction.UP && arg2_m996a374b27cf1cc0.getY() < arg1_m996a374b27cf1cc0.getMaxY()) {
               if (this.canSupportAtFace(arg1_m996a374b27cf1cc0, arg2_m996a374b27cf1cc0, local5_1_m996a374b27cf1cc0)) {
                  arg1_m996a374b27cf1cc0.setBlock(arg2_m996a374b27cf1cc0, arg0_m996a374b27cf1cc0.setValue(UP, true), 2);
                  return;
               }

               if (arg1_m996a374b27cf1cc0.isEmptyBlock(local6_2_m996a374b27cf1cc0)) {
                  if (!this.canSpread(arg1_m996a374b27cf1cc0, arg2_m996a374b27cf1cc0)) {
                     return;
                  }

                  BlockState local7_22_m996a374b27cf1cc0 = arg0_m996a374b27cf1cc0;

                  for (Direction local9_24_m996a374b27cf1cc0 : Direction.Plane.HORIZONTAL) {
                     if (arg3_m996a374b27cf1cc0.nextBoolean()
                        || !isAcceptableNeighbour(
                           arg1_m996a374b27cf1cc0, local6_2_m996a374b27cf1cc0.relative(local9_24_m996a374b27cf1cc0), local9_24_m996a374b27cf1cc0
                        )) {
                        local7_22_m996a374b27cf1cc0 = local7_22_m996a374b27cf1cc0.setValue(getPropertyForFace(local9_24_m996a374b27cf1cc0), false);
                     }
                  }

                  if (this.hasHorizontalConnection(local7_22_m996a374b27cf1cc0)) {
                     arg1_m996a374b27cf1cc0.setBlock(local6_2_m996a374b27cf1cc0, local7_22_m996a374b27cf1cc0, 2);
                  }

                  return;
               }
            }

            if (arg2_m996a374b27cf1cc0.getY() > arg1_m996a374b27cf1cc0.getMinY()) {
               BlockPos local7_30_m996a374b27cf1cc0 = arg2_m996a374b27cf1cc0.below();
               BlockState local8_31_m996a374b27cf1cc0 = arg1_m996a374b27cf1cc0.getBlockState(local7_30_m996a374b27cf1cc0);
               if (local8_31_m996a374b27cf1cc0.isAir() || local8_31_m996a374b27cf1cc0.is(this)) {
                  BlockState local9_35_m996a374b27cf1cc0 = local8_31_m996a374b27cf1cc0.isAir() ? this.defaultBlockState() : local8_31_m996a374b27cf1cc0;
                  BlockState local10_36_m996a374b27cf1cc0 = this.copyRandomFaces(arg0_m996a374b27cf1cc0, local9_35_m996a374b27cf1cc0, arg3_m996a374b27cf1cc0);
                  if (local9_35_m996a374b27cf1cc0 != local10_36_m996a374b27cf1cc0 && this.hasHorizontalConnection(local10_36_m996a374b27cf1cc0)) {
                     arg1_m996a374b27cf1cc0.setBlock(local7_30_m996a374b27cf1cc0, local10_36_m996a374b27cf1cc0, 2);
                  }
               }
            }
         }
      }
   }

   public static BooleanProperty getPropertyForFace(Direction arg0_md4926103ebc3e4ee) {
      return PROPERTY_BY_DIRECTION.get(arg0_md4926103ebc3e4ee);
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m483836b51120189e, BlockGetter arg1_m483836b51120189e, BlockPos arg2_m483836b51120189e, CollisionContext arg3_m483836b51120189e
   ) {
      return this.shapesCache.get(arg0_m483836b51120189e);
   }

   private int countFaces(BlockState arg0_mb11c22c4bb0ef930) {
      int local2_1_mb11c22c4bb0ef930 = 0;

      for (BooleanProperty local4_3_mb11c22c4bb0ef930 : PROPERTY_BY_DIRECTION.values()) {
         if (arg0_mb11c22c4bb0ef930.getValue(local4_3_mb11c22c4bb0ef930)) {
            local2_1_mb11c22c4bb0ef930++;
         }
      }

      return local2_1_mb11c22c4bb0ef930;
   }

   @Override
   protected boolean canSurvive(BlockState arg0_m7385761924e50bce, LevelReader arg1_m7385761924e50bce, BlockPos arg2_m7385761924e50bce) {
      return this.hasFaces(this.getUpdatedState(arg0_m7385761924e50bce, arg1_m7385761924e50bce, arg2_m7385761924e50bce));
   }

   @Override
   protected boolean canBeReplaced(BlockState arg0_mf2b9c9752e018541, BlockPlaceContext arg1_mf2b9c9752e018541) {
      BlockState local3_1_mf2b9c9752e018541 = arg1_mf2b9c9752e018541.getLevel().getBlockState(arg1_mf2b9c9752e018541.getClickedPos());
      return local3_1_mf2b9c9752e018541.is(this)
         ? this.countFaces(local3_1_mf2b9c9752e018541) < PROPERTY_BY_DIRECTION.size()
         : super.canBeReplaced(arg0_mf2b9c9752e018541, arg1_mf2b9c9752e018541);
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_m20da2b6eb555a54f,
      LevelReader arg1_m20da2b6eb555a54f,
      ScheduledTickAccess arg2_m20da2b6eb555a54f,
      BlockPos arg3_m20da2b6eb555a54f,
      Direction arg4_m20da2b6eb555a54f,
      BlockPos arg5_m20da2b6eb555a54f,
      BlockState arg6_m20da2b6eb555a54f,
      RandomSource arg7_m20da2b6eb555a54f
   ) {
      if (arg4_m20da2b6eb555a54f == Direction.DOWN) {
         return super.updateShape(
            arg0_m20da2b6eb555a54f,
            arg1_m20da2b6eb555a54f,
            arg2_m20da2b6eb555a54f,
            arg3_m20da2b6eb555a54f,
            arg4_m20da2b6eb555a54f,
            arg5_m20da2b6eb555a54f,
            arg6_m20da2b6eb555a54f,
            arg7_m20da2b6eb555a54f
         );
      }

      BlockState local9_2_m20da2b6eb555a54f = this.getUpdatedState(arg0_m20da2b6eb555a54f, arg1_m20da2b6eb555a54f, arg3_m20da2b6eb555a54f);
      return !this.hasFaces(local9_2_m20da2b6eb555a54f) ? Blocks.AIR.defaultBlockState() : local9_2_m20da2b6eb555a54f;
   }

   @Override
   protected BlockState rotate(BlockState arg0_mce8fff92ae4aa8dc, Rotation arg1_mce8fff92ae4aa8dc) {
      switch (arg1_mce8fff92ae4aa8dc) {
         case CLOCKWISE_180:
            return arg0_mce8fff92ae4aa8dc.setValue(NORTH, arg0_mce8fff92ae4aa8dc.getValue(SOUTH))
               .setValue(EAST, arg0_mce8fff92ae4aa8dc.getValue(WEST))
               .setValue(SOUTH, arg0_mce8fff92ae4aa8dc.getValue(NORTH))
               .setValue(WEST, arg0_mce8fff92ae4aa8dc.getValue(EAST));
         case COUNTERCLOCKWISE_90:
            return arg0_mce8fff92ae4aa8dc.setValue(NORTH, arg0_mce8fff92ae4aa8dc.getValue(EAST))
               .setValue(EAST, arg0_mce8fff92ae4aa8dc.getValue(SOUTH))
               .setValue(SOUTH, arg0_mce8fff92ae4aa8dc.getValue(WEST))
               .setValue(WEST, arg0_mce8fff92ae4aa8dc.getValue(NORTH));
         case CLOCKWISE_90:
            return arg0_mce8fff92ae4aa8dc.setValue(NORTH, arg0_mce8fff92ae4aa8dc.getValue(WEST))
               .setValue(EAST, arg0_mce8fff92ae4aa8dc.getValue(NORTH))
               .setValue(SOUTH, arg0_mce8fff92ae4aa8dc.getValue(EAST))
               .setValue(WEST, arg0_mce8fff92ae4aa8dc.getValue(SOUTH));
         default:
            return arg0_mce8fff92ae4aa8dc;
      }
   }

   private BlockState getUpdatedState(BlockState arg0_m06af8ecb2370edbc, BlockGetter arg1_m06af8ecb2370edbc, BlockPos arg2_m06af8ecb2370edbc) {
      BlockPos local4_1_m06af8ecb2370edbc = arg2_m06af8ecb2370edbc.above();
      if (arg0_m06af8ecb2370edbc.getValue(UP)) {
         arg0_m06af8ecb2370edbc = arg0_m06af8ecb2370edbc.setValue(UP, isAcceptableNeighbour(arg1_m06af8ecb2370edbc, local4_1_m06af8ecb2370edbc, Direction.DOWN));
      }

      BlockState local5_3_m06af8ecb2370edbc = null;

      for (Direction local7_5_m06af8ecb2370edbc : Direction.Plane.HORIZONTAL) {
         BooleanProperty local8_6_m06af8ecb2370edbc = getPropertyForFace(local7_5_m06af8ecb2370edbc);
         if (arg0_m06af8ecb2370edbc.getValue(local8_6_m06af8ecb2370edbc)) {
            boolean local9_7_m06af8ecb2370edbc = this.canSupportAtFace(arg1_m06af8ecb2370edbc, arg2_m06af8ecb2370edbc, local7_5_m06af8ecb2370edbc);
            if (!local9_7_m06af8ecb2370edbc) {
               if (local5_3_m06af8ecb2370edbc == null) {
                  local5_3_m06af8ecb2370edbc = arg1_m06af8ecb2370edbc.getBlockState(local4_1_m06af8ecb2370edbc);
               }

               local9_7_m06af8ecb2370edbc = local5_3_m06af8ecb2370edbc.is(this) && local5_3_m06af8ecb2370edbc.getValue(local8_6_m06af8ecb2370edbc);
            }

            arg0_m06af8ecb2370edbc = arg0_m06af8ecb2370edbc.setValue(local8_6_m06af8ecb2370edbc, local9_7_m06af8ecb2370edbc);
         }
      }

      return arg0_m06af8ecb2370edbc;
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_mf99417d544520b96) {
      BlockState local2_1_mf99417d544520b96 = arg0_mf99417d544520b96.getLevel().getBlockState(arg0_mf99417d544520b96.getClickedPos());
      boolean local3_2_mf99417d544520b96 = local2_1_mf99417d544520b96.is(this);
      BlockState local4_5_mf99417d544520b96 = local3_2_mf99417d544520b96 ? local2_1_mf99417d544520b96 : this.defaultBlockState();

      for (Direction local8_7_mf99417d544520b96 : arg0_mf99417d544520b96.getNearestLookingDirections()) {
         if (local8_7_mf99417d544520b96 != Direction.DOWN) {
            BooleanProperty local9_8_mf99417d544520b96 = getPropertyForFace(local8_7_mf99417d544520b96);
            boolean local10_11_mf99417d544520b96 = local3_2_mf99417d544520b96 && local2_1_mf99417d544520b96.getValue(local9_8_mf99417d544520b96);
            if (!local10_11_mf99417d544520b96
               && this.canSupportAtFace(arg0_mf99417d544520b96.getLevel(), arg0_mf99417d544520b96.getClickedPos(), local8_7_mf99417d544520b96)) {
               return local4_5_mf99417d544520b96.setValue(local9_8_mf99417d544520b96, true);
            }
         }
      }

      return local3_2_mf99417d544520b96 ? local4_5_mf99417d544520b96 : null;
   }

   private boolean hasFaces(BlockState arg0_mad658b0284fd376b) {
      return this.countFaces(arg0_mad658b0284fd376b) > 0;
   }

   @Override
   public MapCodec<VineBlock> codec() {
      return CODEC;
   }

   private static VoxelShape calculateShape(BlockState arg0_m0fa1af6f59c54b8d) {
      VoxelShape local1_1_m0fa1af6f59c54b8d = Shapes.empty();
      if (arg0_m0fa1af6f59c54b8d.getValue(UP)) {
         local1_1_m0fa1af6f59c54b8d = UP_AABB;
      }

      if (arg0_m0fa1af6f59c54b8d.getValue(NORTH)) {
         local1_1_m0fa1af6f59c54b8d = Shapes.or(local1_1_m0fa1af6f59c54b8d, NORTH_AABB);
      }

      if (arg0_m0fa1af6f59c54b8d.getValue(SOUTH)) {
         local1_1_m0fa1af6f59c54b8d = Shapes.or(local1_1_m0fa1af6f59c54b8d, SOUTH_AABB);
      }

      if (arg0_m0fa1af6f59c54b8d.getValue(EAST)) {
         local1_1_m0fa1af6f59c54b8d = Shapes.or(local1_1_m0fa1af6f59c54b8d, EAST_AABB);
      }

      if (arg0_m0fa1af6f59c54b8d.getValue(WEST)) {
         local1_1_m0fa1af6f59c54b8d = Shapes.or(local1_1_m0fa1af6f59c54b8d, WEST_AABB);
      }

      return local1_1_m0fa1af6f59c54b8d.isEmpty() ? Shapes.block() : local1_1_m0fa1af6f59c54b8d;
   }
}
