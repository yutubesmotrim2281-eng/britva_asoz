package net.minecraft.world.level.block;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import com.mojang.serialization.MapCodec;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.WallSide;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class WallBlock extends Block implements SimpleWaterloggedBlock {
   public static final MapCodec<WallBlock> CODEC = simpleCodec(WallBlock::new);
   public static final BooleanProperty UP = BlockStateProperties.UP;
   public static final EnumProperty<WallSide> EAST_WALL = BlockStateProperties.EAST_WALL;
   public static final EnumProperty<WallSide> NORTH_WALL = BlockStateProperties.NORTH_WALL;
   public static final EnumProperty<WallSide> SOUTH_WALL = BlockStateProperties.SOUTH_WALL;
   public static final EnumProperty<WallSide> WEST_WALL = BlockStateProperties.WEST_WALL;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   private final Map<BlockState, VoxelShape> shapeByIndex;
   private final Map<BlockState, VoxelShape> collisionShapeByIndex;
   private static final int WALL_WIDTH = 3;
   private static final int WALL_HEIGHT = 14;
   private static final int POST_WIDTH = 4;
   private static final int POST_COVER_WIDTH = 1;
   private static final int WALL_COVER_START = 7;
   private static final int WALL_COVER_END = 9;
   private static final VoxelShape POST_TEST = Block.box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0);
   private static final VoxelShape NORTH_TEST = Block.box(7.0, 0.0, 0.0, 9.0, 16.0, 9.0);
   private static final VoxelShape SOUTH_TEST = Block.box(7.0, 0.0, 7.0, 9.0, 16.0, 16.0);
   private static final VoxelShape WEST_TEST = Block.box(0.0, 0.0, 7.0, 9.0, 16.0, 9.0);
   private static final VoxelShape EAST_TEST = Block.box(7.0, 0.0, 7.0, 16.0, 16.0, 9.0);

   @Override
   protected boolean propagatesSkylightDown(BlockState arg0_m9ce2bc5b8cacc36a) {
      return !arg0_m9ce2bc5b8cacc36a.getValue(WATERLOGGED);
   }

   @Override
   public MapCodec<WallBlock> codec() {
      return CODEC;
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_me67effa37f1574a7, PathComputationType arg1_me67effa37f1574a7) {
      return false;
   }

   public WallBlock(BlockBehaviour.Properties arg0_m2800e866bcf00ae9) {
      super(arg0_m2800e866bcf00ae9);
      this.registerDefaultState(
         this.stateDefinition
            .any()
            .setValue(UP, true)
            .setValue(NORTH_WALL, WallSide.NONE)
            .setValue(EAST_WALL, WallSide.NONE)
            .setValue(SOUTH_WALL, WallSide.NONE)
            .setValue(WEST_WALL, WallSide.NONE)
            .setValue(WATERLOGGED, false)
      );
      this.shapeByIndex = this.makeShapes(4.0F, 3.0F, 16.0F, 0.0F, 14.0F, 16.0F);
      this.collisionShapeByIndex = this.makeShapes(4.0F, 3.0F, 24.0F, 0.0F, 24.0F, 24.0F);
   }

   private static VoxelShape applyWallShape(
      VoxelShape arg0_mb32afc6a6b07f7b9, WallSide arg1_mb32afc6a6b07f7b9, VoxelShape arg2_mb32afc6a6b07f7b9, VoxelShape arg3_mb32afc6a6b07f7b9
   ) {
      if (arg1_mb32afc6a6b07f7b9 == WallSide.TALL) {
         return Shapes.or(arg0_mb32afc6a6b07f7b9, arg3_mb32afc6a6b07f7b9);
      } else {
         return arg1_mb32afc6a6b07f7b9 == WallSide.LOW ? Shapes.or(arg0_mb32afc6a6b07f7b9, arg2_mb32afc6a6b07f7b9) : arg0_mb32afc6a6b07f7b9;
      }
   }

   private static boolean isConnected(BlockState arg0_m7519fc74569b2e16, Property<WallSide> arg1_m7519fc74569b2e16) {
      return arg0_m7519fc74569b2e16.getValue(arg1_m7519fc74569b2e16) != WallSide.NONE;
   }

   private BlockState updateSides(
      BlockState arg0_m16905ce3cfe42f27,
      boolean arg1_m16905ce3cfe42f27,
      boolean arg2_m16905ce3cfe42f27,
      boolean arg3_m16905ce3cfe42f27,
      boolean arg4_m16905ce3cfe42f27,
      VoxelShape arg5_m16905ce3cfe42f27
   ) {
      return arg0_m16905ce3cfe42f27.setValue(NORTH_WALL, this.makeWallState(arg1_m16905ce3cfe42f27, arg5_m16905ce3cfe42f27, NORTH_TEST))
         .setValue(EAST_WALL, this.makeWallState(arg2_m16905ce3cfe42f27, arg5_m16905ce3cfe42f27, EAST_TEST))
         .setValue(SOUTH_WALL, this.makeWallState(arg3_m16905ce3cfe42f27, arg5_m16905ce3cfe42f27, SOUTH_TEST))
         .setValue(WEST_WALL, this.makeWallState(arg4_m16905ce3cfe42f27, arg5_m16905ce3cfe42f27, WEST_TEST));
   }

   @Override
   protected VoxelShape getCollisionShape(
      BlockState arg0_m2a096dab7f4c0403, BlockGetter arg1_m2a096dab7f4c0403, BlockPos arg2_m2a096dab7f4c0403, CollisionContext arg3_m2a096dab7f4c0403
   ) {
      return this.collisionShapeByIndex.get(arg0_m2a096dab7f4c0403);
   }

   private BlockState sideUpdate(
      LevelReader arg0_m0b536adc6db783d7,
      BlockPos arg1_m0b536adc6db783d7,
      BlockState arg2_m0b536adc6db783d7,
      BlockPos arg3_m0b536adc6db783d7,
      BlockState arg4_m0b536adc6db783d7,
      Direction arg5_m0b536adc6db783d7
   ) {
      Direction local7_1_m0b536adc6db783d7 = arg5_m0b536adc6db783d7.getOpposite();
      boolean local8_4_m0b536adc6db783d7 = arg5_m0b536adc6db783d7 == Direction.NORTH
         ? this.connectsTo(
            arg4_m0b536adc6db783d7,
            arg4_m0b536adc6db783d7.isFaceSturdy(arg0_m0b536adc6db783d7, arg3_m0b536adc6db783d7, local7_1_m0b536adc6db783d7),
            local7_1_m0b536adc6db783d7
         )
         : isConnected(arg2_m0b536adc6db783d7, NORTH_WALL);
      boolean local9_7_m0b536adc6db783d7 = arg5_m0b536adc6db783d7 == Direction.EAST
         ? this.connectsTo(
            arg4_m0b536adc6db783d7,
            arg4_m0b536adc6db783d7.isFaceSturdy(arg0_m0b536adc6db783d7, arg3_m0b536adc6db783d7, local7_1_m0b536adc6db783d7),
            local7_1_m0b536adc6db783d7
         )
         : isConnected(arg2_m0b536adc6db783d7, EAST_WALL);
      boolean local10_10_m0b536adc6db783d7 = arg5_m0b536adc6db783d7 == Direction.SOUTH
         ? this.connectsTo(
            arg4_m0b536adc6db783d7,
            arg4_m0b536adc6db783d7.isFaceSturdy(arg0_m0b536adc6db783d7, arg3_m0b536adc6db783d7, local7_1_m0b536adc6db783d7),
            local7_1_m0b536adc6db783d7
         )
         : isConnected(arg2_m0b536adc6db783d7, SOUTH_WALL);
      boolean local11_13_m0b536adc6db783d7 = arg5_m0b536adc6db783d7 == Direction.WEST
         ? this.connectsTo(
            arg4_m0b536adc6db783d7,
            arg4_m0b536adc6db783d7.isFaceSturdy(arg0_m0b536adc6db783d7, arg3_m0b536adc6db783d7, local7_1_m0b536adc6db783d7),
            local7_1_m0b536adc6db783d7
         )
         : isConnected(arg2_m0b536adc6db783d7, WEST_WALL);
      BlockPos local12_14_m0b536adc6db783d7 = arg1_m0b536adc6db783d7.above();
      BlockState local13_15_m0b536adc6db783d7 = arg0_m0b536adc6db783d7.getBlockState(local12_14_m0b536adc6db783d7);
      return this.updateShape(
         arg0_m0b536adc6db783d7,
         arg2_m0b536adc6db783d7,
         local12_14_m0b536adc6db783d7,
         local13_15_m0b536adc6db783d7,
         local8_4_m0b536adc6db783d7,
         local9_7_m0b536adc6db783d7,
         local10_10_m0b536adc6db783d7,
         local11_13_m0b536adc6db783d7
      );
   }

   private static boolean isCovered(VoxelShape arg0_m9ae8c6f91728d439, VoxelShape arg1_m9ae8c6f91728d439) {
      return !Shapes.joinIsNotEmpty(arg1_m9ae8c6f91728d439, arg0_m9ae8c6f91728d439, BooleanOp.ONLY_FIRST);
   }

   private BlockState updateShape(
      LevelReader arg0_mda64a94aad9fa0bf,
      BlockState arg1_mda64a94aad9fa0bf,
      BlockPos arg2_mda64a94aad9fa0bf,
      BlockState arg3_mda64a94aad9fa0bf,
      boolean arg4_mda64a94aad9fa0bf,
      boolean arg5_mda64a94aad9fa0bf,
      boolean arg6_mda64a94aad9fa0bf,
      boolean arg7_mda64a94aad9fa0bf
   ) {
      VoxelShape local9_1_mda64a94aad9fa0bf = arg3_mda64a94aad9fa0bf.getCollisionShape(arg0_mda64a94aad9fa0bf, arg2_mda64a94aad9fa0bf)
         .getFaceShape(Direction.DOWN);
      BlockState local10_2_mda64a94aad9fa0bf = this.updateSides(
         arg1_mda64a94aad9fa0bf, arg4_mda64a94aad9fa0bf, arg5_mda64a94aad9fa0bf, arg6_mda64a94aad9fa0bf, arg7_mda64a94aad9fa0bf, local9_1_mda64a94aad9fa0bf
      );
      return local10_2_mda64a94aad9fa0bf.setValue(UP, this.shouldRaisePost(local10_2_mda64a94aad9fa0bf, arg3_mda64a94aad9fa0bf, local9_1_mda64a94aad9fa0bf));
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m0e88f7ffc3f1689a) {
      arg0_m0e88f7ffc3f1689a.add(UP, NORTH_WALL, EAST_WALL, WEST_WALL, SOUTH_WALL, WATERLOGGED);
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m903e694a2e07b30f, BlockGetter arg1_m903e694a2e07b30f, BlockPos arg2_m903e694a2e07b30f, CollisionContext arg3_m903e694a2e07b30f
   ) {
      return this.shapeByIndex.get(arg0_m903e694a2e07b30f);
   }

   private boolean shouldRaisePost(BlockState arg0_m29fc32aa6eda1f9b, BlockState arg1_m29fc32aa6eda1f9b, VoxelShape arg2_m29fc32aa6eda1f9b) {
      boolean local4_3_m29fc32aa6eda1f9b = arg1_m29fc32aa6eda1f9b.getBlock() instanceof WallBlock && arg1_m29fc32aa6eda1f9b.getValue(UP);
      if (local4_3_m29fc32aa6eda1f9b) {
         return true;
      }

      WallSide local5_5_m29fc32aa6eda1f9b = arg0_m29fc32aa6eda1f9b.getValue(NORTH_WALL);
      WallSide local6_6_m29fc32aa6eda1f9b = arg0_m29fc32aa6eda1f9b.getValue(SOUTH_WALL);
      WallSide local7_7_m29fc32aa6eda1f9b = arg0_m29fc32aa6eda1f9b.getValue(EAST_WALL);
      WallSide local8_8_m29fc32aa6eda1f9b = arg0_m29fc32aa6eda1f9b.getValue(WEST_WALL);
      boolean local9_11_m29fc32aa6eda1f9b = local6_6_m29fc32aa6eda1f9b == WallSide.NONE;
      boolean local10_14_m29fc32aa6eda1f9b = local8_8_m29fc32aa6eda1f9b == WallSide.NONE;
      boolean local11_17_m29fc32aa6eda1f9b = local7_7_m29fc32aa6eda1f9b == WallSide.NONE;
      boolean local12_20_m29fc32aa6eda1f9b = local5_5_m29fc32aa6eda1f9b == WallSide.NONE;
      boolean local13_25_m29fc32aa6eda1f9b = local12_20_m29fc32aa6eda1f9b
            && local9_11_m29fc32aa6eda1f9b
            && local10_14_m29fc32aa6eda1f9b
            && local11_17_m29fc32aa6eda1f9b
         || local12_20_m29fc32aa6eda1f9b != local9_11_m29fc32aa6eda1f9b
         || local10_14_m29fc32aa6eda1f9b != local11_17_m29fc32aa6eda1f9b;
      if (local13_25_m29fc32aa6eda1f9b) {
         return true;
      }

      boolean local14_31_m29fc32aa6eda1f9b = local5_5_m29fc32aa6eda1f9b == WallSide.TALL && local6_6_m29fc32aa6eda1f9b == WallSide.TALL
         || local7_7_m29fc32aa6eda1f9b == WallSide.TALL && local8_8_m29fc32aa6eda1f9b == WallSide.TALL;
      return local14_31_m29fc32aa6eda1f9b ? false : arg1_m29fc32aa6eda1f9b.is(BlockTags.WALL_POST_OVERRIDE) || isCovered(arg2_m29fc32aa6eda1f9b, POST_TEST);
   }

   private BlockState topUpdate(
      LevelReader arg0_m1b98c70945d1a38c, BlockState arg1_m1b98c70945d1a38c, BlockPos arg2_m1b98c70945d1a38c, BlockState arg3_m1b98c70945d1a38c
   ) {
      boolean local5_1_m1b98c70945d1a38c = isConnected(arg1_m1b98c70945d1a38c, NORTH_WALL);
      boolean local6_2_m1b98c70945d1a38c = isConnected(arg1_m1b98c70945d1a38c, EAST_WALL);
      boolean local7_3_m1b98c70945d1a38c = isConnected(arg1_m1b98c70945d1a38c, SOUTH_WALL);
      boolean local8_4_m1b98c70945d1a38c = isConnected(arg1_m1b98c70945d1a38c, WEST_WALL);
      return this.updateShape(
         arg0_m1b98c70945d1a38c,
         arg1_m1b98c70945d1a38c,
         arg2_m1b98c70945d1a38c,
         arg3_m1b98c70945d1a38c,
         local5_1_m1b98c70945d1a38c,
         local6_2_m1b98c70945d1a38c,
         local7_3_m1b98c70945d1a38c,
         local8_4_m1b98c70945d1a38c
      );
   }

   private Map<BlockState, VoxelShape> makeShapes(
      float arg0_m1f17d45d8e4168a8,
      float arg1_m1f17d45d8e4168a8,
      float arg2_m1f17d45d8e4168a8,
      float arg3_m1f17d45d8e4168a8,
      float arg4_m1f17d45d8e4168a8,
      float arg5_m1f17d45d8e4168a8
   ) {
      float local7_1_m1f17d45d8e4168a8 = 8.0F - arg0_m1f17d45d8e4168a8;
      float local8_2_m1f17d45d8e4168a8 = 8.0F + arg0_m1f17d45d8e4168a8;
      float local9_3_m1f17d45d8e4168a8 = 8.0F - arg1_m1f17d45d8e4168a8;
      float local10_4_m1f17d45d8e4168a8 = 8.0F + arg1_m1f17d45d8e4168a8;
      VoxelShape local11_5_m1f17d45d8e4168a8 = Block.box(
         local7_1_m1f17d45d8e4168a8, 0.0, local7_1_m1f17d45d8e4168a8, local8_2_m1f17d45d8e4168a8, arg2_m1f17d45d8e4168a8, local8_2_m1f17d45d8e4168a8
      );
      VoxelShape local12_6_m1f17d45d8e4168a8 = Block.box(
         local9_3_m1f17d45d8e4168a8, arg3_m1f17d45d8e4168a8, 0.0, local10_4_m1f17d45d8e4168a8, arg4_m1f17d45d8e4168a8, local10_4_m1f17d45d8e4168a8
      );
      VoxelShape local13_7_m1f17d45d8e4168a8 = Block.box(
         local9_3_m1f17d45d8e4168a8, arg3_m1f17d45d8e4168a8, local9_3_m1f17d45d8e4168a8, local10_4_m1f17d45d8e4168a8, arg4_m1f17d45d8e4168a8, 16.0
      );
      VoxelShape local14_8_m1f17d45d8e4168a8 = Block.box(
         0.0, arg3_m1f17d45d8e4168a8, local9_3_m1f17d45d8e4168a8, local10_4_m1f17d45d8e4168a8, arg4_m1f17d45d8e4168a8, local10_4_m1f17d45d8e4168a8
      );
      VoxelShape local15_9_m1f17d45d8e4168a8 = Block.box(
         local9_3_m1f17d45d8e4168a8, arg3_m1f17d45d8e4168a8, local9_3_m1f17d45d8e4168a8, 16.0, arg4_m1f17d45d8e4168a8, local10_4_m1f17d45d8e4168a8
      );
      VoxelShape local16_10_m1f17d45d8e4168a8 = Block.box(
         local9_3_m1f17d45d8e4168a8, arg3_m1f17d45d8e4168a8, 0.0, local10_4_m1f17d45d8e4168a8, arg5_m1f17d45d8e4168a8, local10_4_m1f17d45d8e4168a8
      );
      VoxelShape local17_11_m1f17d45d8e4168a8 = Block.box(
         local9_3_m1f17d45d8e4168a8, arg3_m1f17d45d8e4168a8, local9_3_m1f17d45d8e4168a8, local10_4_m1f17d45d8e4168a8, arg5_m1f17d45d8e4168a8, 16.0
      );
      VoxelShape local18_12_m1f17d45d8e4168a8 = Block.box(
         0.0, arg3_m1f17d45d8e4168a8, local9_3_m1f17d45d8e4168a8, local10_4_m1f17d45d8e4168a8, arg5_m1f17d45d8e4168a8, local10_4_m1f17d45d8e4168a8
      );
      VoxelShape local19_13_m1f17d45d8e4168a8 = Block.box(
         local9_3_m1f17d45d8e4168a8, arg3_m1f17d45d8e4168a8, local9_3_m1f17d45d8e4168a8, 16.0, arg5_m1f17d45d8e4168a8, local10_4_m1f17d45d8e4168a8
      );
      Builder<BlockState, VoxelShape> local20_14_m1f17d45d8e4168a8 = ImmutableMap.builder();

      for (Boolean local22_16_m1f17d45d8e4168a8 : UP.getPossibleValues()) {
         for (WallSide local24_18_m1f17d45d8e4168a8 : EAST_WALL.getPossibleValues()) {
            for (WallSide local26_20_m1f17d45d8e4168a8 : NORTH_WALL.getPossibleValues()) {
               for (WallSide local28_22_m1f17d45d8e4168a8 : WEST_WALL.getPossibleValues()) {
                  for (WallSide local30_24_m1f17d45d8e4168a8 : SOUTH_WALL.getPossibleValues()) {
                     VoxelShape local31_25_m1f17d45d8e4168a8 = Shapes.empty();
                     local31_25_m1f17d45d8e4168a8 = applyWallShape(
                        local31_25_m1f17d45d8e4168a8, local24_18_m1f17d45d8e4168a8, local15_9_m1f17d45d8e4168a8, local19_13_m1f17d45d8e4168a8
                     );
                     local31_25_m1f17d45d8e4168a8 = applyWallShape(
                        local31_25_m1f17d45d8e4168a8, local28_22_m1f17d45d8e4168a8, local14_8_m1f17d45d8e4168a8, local18_12_m1f17d45d8e4168a8
                     );
                     local31_25_m1f17d45d8e4168a8 = applyWallShape(
                        local31_25_m1f17d45d8e4168a8, local26_20_m1f17d45d8e4168a8, local12_6_m1f17d45d8e4168a8, local16_10_m1f17d45d8e4168a8
                     );
                     local31_25_m1f17d45d8e4168a8 = applyWallShape(
                        local31_25_m1f17d45d8e4168a8, local30_24_m1f17d45d8e4168a8, local13_7_m1f17d45d8e4168a8, local17_11_m1f17d45d8e4168a8
                     );
                     if (local22_16_m1f17d45d8e4168a8) {
                        local31_25_m1f17d45d8e4168a8 = Shapes.or(local31_25_m1f17d45d8e4168a8, local11_5_m1f17d45d8e4168a8);
                     }

                     BlockState local32_27_m1f17d45d8e4168a8 = this.defaultBlockState()
                        .setValue(UP, local22_16_m1f17d45d8e4168a8)
                        .setValue(EAST_WALL, local24_18_m1f17d45d8e4168a8)
                        .setValue(WEST_WALL, local28_22_m1f17d45d8e4168a8)
                        .setValue(NORTH_WALL, local26_20_m1f17d45d8e4168a8)
                        .setValue(SOUTH_WALL, local30_24_m1f17d45d8e4168a8);
                     local20_14_m1f17d45d8e4168a8.put(local32_27_m1f17d45d8e4168a8.setValue(WATERLOGGED, false), local31_25_m1f17d45d8e4168a8);
                     local20_14_m1f17d45d8e4168a8.put(local32_27_m1f17d45d8e4168a8.setValue(WATERLOGGED, true), local31_25_m1f17d45d8e4168a8);
                  }
               }
            }
         }
      }

      return local20_14_m1f17d45d8e4168a8.build();
   }

   private boolean connectsTo(BlockState arg0_mbe4094d4300c8579, boolean arg1_mbe4094d4300c8579, Direction arg2_mbe4094d4300c8579) {
      Block local4_1_mbe4094d4300c8579 = arg0_mbe4094d4300c8579.getBlock();
      boolean local5_4_mbe4094d4300c8579 = local4_1_mbe4094d4300c8579 instanceof FenceGateBlock
         && FenceGateBlock.connectsToDirection(arg0_mbe4094d4300c8579, arg2_mbe4094d4300c8579);
      return arg0_mbe4094d4300c8579.is(BlockTags.WALLS)
         || !isExceptionForConnection(arg0_mbe4094d4300c8579) && arg1_mbe4094d4300c8579
         || local4_1_mbe4094d4300c8579 instanceof IronBarsBlock
         || local5_4_mbe4094d4300c8579;
   }

   private WallSide makeWallState(boolean arg0_md058ac702bfc4ca2, VoxelShape arg1_md058ac702bfc4ca2, VoxelShape arg2_md058ac702bfc4ca2) {
      if (arg0_md058ac702bfc4ca2) {
         return isCovered(arg1_md058ac702bfc4ca2, arg2_md058ac702bfc4ca2) ? WallSide.TALL : WallSide.LOW;
      } else {
         return WallSide.NONE;
      }
   }

   @Override
   protected BlockState mirror(BlockState arg0_mffadab18c278b321, Mirror arg1_mffadab18c278b321) {
      switch (arg1_mffadab18c278b321) {
         case LEFT_RIGHT:
            return arg0_mffadab18c278b321.setValue(NORTH_WALL, arg0_mffadab18c278b321.getValue(SOUTH_WALL))
               .setValue(SOUTH_WALL, arg0_mffadab18c278b321.getValue(NORTH_WALL));
         case FRONT_BACK:
            return arg0_mffadab18c278b321.setValue(EAST_WALL, arg0_mffadab18c278b321.getValue(WEST_WALL))
               .setValue(WEST_WALL, arg0_mffadab18c278b321.getValue(EAST_WALL));
         default:
            return super.mirror(arg0_mffadab18c278b321, arg1_mffadab18c278b321);
      }
   }

   @Override
   protected FluidState getFluidState(BlockState arg0_m3d06c47674e30d1c) {
      return arg0_m3d06c47674e30d1c.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(arg0_m3d06c47674e30d1c);
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_m06a1282f7257c9bc,
      LevelReader arg1_m06a1282f7257c9bc,
      ScheduledTickAccess arg2_m06a1282f7257c9bc,
      BlockPos arg3_m06a1282f7257c9bc,
      Direction arg4_m06a1282f7257c9bc,
      BlockPos arg5_m06a1282f7257c9bc,
      BlockState arg6_m06a1282f7257c9bc,
      RandomSource arg7_m06a1282f7257c9bc
   ) {
      if (arg0_m06a1282f7257c9bc.getValue(WATERLOGGED)) {
         arg2_m06a1282f7257c9bc.scheduleTick(arg3_m06a1282f7257c9bc, Fluids.WATER, Fluids.WATER.getTickDelay(arg1_m06a1282f7257c9bc));
      }

      if (arg4_m06a1282f7257c9bc == Direction.DOWN) {
         return super.updateShape(
            arg0_m06a1282f7257c9bc,
            arg1_m06a1282f7257c9bc,
            arg2_m06a1282f7257c9bc,
            arg3_m06a1282f7257c9bc,
            arg4_m06a1282f7257c9bc,
            arg5_m06a1282f7257c9bc,
            arg6_m06a1282f7257c9bc,
            arg7_m06a1282f7257c9bc
         );
      } else {
         return arg4_m06a1282f7257c9bc == Direction.UP
            ? this.topUpdate(arg1_m06a1282f7257c9bc, arg0_m06a1282f7257c9bc, arg5_m06a1282f7257c9bc, arg6_m06a1282f7257c9bc)
            : this.sideUpdate(
               arg1_m06a1282f7257c9bc, arg3_m06a1282f7257c9bc, arg0_m06a1282f7257c9bc, arg5_m06a1282f7257c9bc, arg6_m06a1282f7257c9bc, arg4_m06a1282f7257c9bc
            );
      }
   }

   @Override
   protected BlockState rotate(BlockState arg0_m7a50d06d21f18fa8, Rotation arg1_m7a50d06d21f18fa8) {
      switch (arg1_m7a50d06d21f18fa8) {
         case CLOCKWISE_180:
            return arg0_m7a50d06d21f18fa8.setValue(NORTH_WALL, arg0_m7a50d06d21f18fa8.getValue(SOUTH_WALL))
               .setValue(EAST_WALL, arg0_m7a50d06d21f18fa8.getValue(WEST_WALL))
               .setValue(SOUTH_WALL, arg0_m7a50d06d21f18fa8.getValue(NORTH_WALL))
               .setValue(WEST_WALL, arg0_m7a50d06d21f18fa8.getValue(EAST_WALL));
         case COUNTERCLOCKWISE_90:
            return arg0_m7a50d06d21f18fa8.setValue(NORTH_WALL, arg0_m7a50d06d21f18fa8.getValue(EAST_WALL))
               .setValue(EAST_WALL, arg0_m7a50d06d21f18fa8.getValue(SOUTH_WALL))
               .setValue(SOUTH_WALL, arg0_m7a50d06d21f18fa8.getValue(WEST_WALL))
               .setValue(WEST_WALL, arg0_m7a50d06d21f18fa8.getValue(NORTH_WALL));
         case CLOCKWISE_90:
            return arg0_m7a50d06d21f18fa8.setValue(NORTH_WALL, arg0_m7a50d06d21f18fa8.getValue(WEST_WALL))
               .setValue(EAST_WALL, arg0_m7a50d06d21f18fa8.getValue(NORTH_WALL))
               .setValue(SOUTH_WALL, arg0_m7a50d06d21f18fa8.getValue(EAST_WALL))
               .setValue(WEST_WALL, arg0_m7a50d06d21f18fa8.getValue(SOUTH_WALL));
         default:
            return arg0_m7a50d06d21f18fa8;
      }
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m09b5e8afbb3943ef) {
      LevelReader local2_1_m09b5e8afbb3943ef = arg0_m09b5e8afbb3943ef.getLevel();
      BlockPos local3_2_m09b5e8afbb3943ef = arg0_m09b5e8afbb3943ef.getClickedPos();
      FluidState local4_3_m09b5e8afbb3943ef = arg0_m09b5e8afbb3943ef.getLevel().getFluidState(arg0_m09b5e8afbb3943ef.getClickedPos());
      BlockPos local5_4_m09b5e8afbb3943ef = local3_2_m09b5e8afbb3943ef.north();
      BlockPos local6_5_m09b5e8afbb3943ef = local3_2_m09b5e8afbb3943ef.east();
      BlockPos local7_6_m09b5e8afbb3943ef = local3_2_m09b5e8afbb3943ef.south();
      BlockPos local8_7_m09b5e8afbb3943ef = local3_2_m09b5e8afbb3943ef.west();
      BlockPos local9_8_m09b5e8afbb3943ef = local3_2_m09b5e8afbb3943ef.above();
      BlockState local10_9_m09b5e8afbb3943ef = local2_1_m09b5e8afbb3943ef.getBlockState(local5_4_m09b5e8afbb3943ef);
      BlockState local11_10_m09b5e8afbb3943ef = local2_1_m09b5e8afbb3943ef.getBlockState(local6_5_m09b5e8afbb3943ef);
      BlockState local12_11_m09b5e8afbb3943ef = local2_1_m09b5e8afbb3943ef.getBlockState(local7_6_m09b5e8afbb3943ef);
      BlockState local13_12_m09b5e8afbb3943ef = local2_1_m09b5e8afbb3943ef.getBlockState(local8_7_m09b5e8afbb3943ef);
      BlockState local14_13_m09b5e8afbb3943ef = local2_1_m09b5e8afbb3943ef.getBlockState(local9_8_m09b5e8afbb3943ef);
      boolean local15_14_m09b5e8afbb3943ef = this.connectsTo(
         local10_9_m09b5e8afbb3943ef,
         local10_9_m09b5e8afbb3943ef.isFaceSturdy(local2_1_m09b5e8afbb3943ef, local5_4_m09b5e8afbb3943ef, Direction.SOUTH),
         Direction.SOUTH
      );
      boolean local16_15_m09b5e8afbb3943ef = this.connectsTo(
         local11_10_m09b5e8afbb3943ef,
         local11_10_m09b5e8afbb3943ef.isFaceSturdy(local2_1_m09b5e8afbb3943ef, local6_5_m09b5e8afbb3943ef, Direction.WEST),
         Direction.WEST
      );
      boolean local17_16_m09b5e8afbb3943ef = this.connectsTo(
         local12_11_m09b5e8afbb3943ef,
         local12_11_m09b5e8afbb3943ef.isFaceSturdy(local2_1_m09b5e8afbb3943ef, local7_6_m09b5e8afbb3943ef, Direction.NORTH),
         Direction.NORTH
      );
      boolean local18_17_m09b5e8afbb3943ef = this.connectsTo(
         local13_12_m09b5e8afbb3943ef,
         local13_12_m09b5e8afbb3943ef.isFaceSturdy(local2_1_m09b5e8afbb3943ef, local8_7_m09b5e8afbb3943ef, Direction.EAST),
         Direction.EAST
      );
      BlockState local19_20_m09b5e8afbb3943ef = this.defaultBlockState().setValue(WATERLOGGED, local4_3_m09b5e8afbb3943ef.getType() == Fluids.WATER);
      return this.updateShape(
         local2_1_m09b5e8afbb3943ef,
         local19_20_m09b5e8afbb3943ef,
         local9_8_m09b5e8afbb3943ef,
         local14_13_m09b5e8afbb3943ef,
         local15_14_m09b5e8afbb3943ef,
         local16_15_m09b5e8afbb3943ef,
         local17_16_m09b5e8afbb3943ef,
         local18_17_m09b5e8afbb3943ef
      );
   }
}
