package net.minecraft.world.level.block;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.mojang.serialization.MapCodec;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.WallSide;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class MossyCarpetBlock extends Block implements BonemealableBlock {
   public static final MapCodec<MossyCarpetBlock> CODEC = simpleCodec(MossyCarpetBlock::new);
   public static final BooleanProperty BASE = BlockStateProperties.BOTTOM;
   private static final EnumProperty<WallSide> NORTH = BlockStateProperties.NORTH_WALL;
   private static final EnumProperty<WallSide> EAST = BlockStateProperties.EAST_WALL;
   private static final EnumProperty<WallSide> SOUTH = BlockStateProperties.SOUTH_WALL;
   private static final EnumProperty<WallSide> WEST = BlockStateProperties.WEST_WALL;
   private static final Map<Direction, EnumProperty<WallSide>> PROPERTY_BY_DIRECTION = ImmutableMap.copyOf(
      Util.make(Maps.newEnumMap(Direction.class), arg0_m20b1cba1a27e4a04 -> {
         arg0_m20b1cba1a27e4a04.put(Direction.NORTH, NORTH);
         arg0_m20b1cba1a27e4a04.put(Direction.EAST, EAST);
         arg0_m20b1cba1a27e4a04.put(Direction.SOUTH, SOUTH);
         arg0_m20b1cba1a27e4a04.put(Direction.WEST, WEST);
      })
   );
   private static final float AABB_OFFSET = 1.0F;
   private static final VoxelShape DOWN_AABB = Block.box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0);
   private static final VoxelShape WEST_AABB = Block.box(0.0, 0.0, 0.0, 1.0, 16.0, 16.0);
   private static final VoxelShape EAST_AABB = Block.box(15.0, 0.0, 0.0, 16.0, 16.0, 16.0);
   private static final VoxelShape NORTH_AABB = Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 1.0);
   private static final VoxelShape SOUTH_AABB = Block.box(0.0, 0.0, 15.0, 16.0, 16.0, 16.0);
   private static final int SHORT_HEIGHT = 10;
   private static final VoxelShape WEST_SHORT_AABB = Block.box(0.0, 0.0, 0.0, 1.0, 10.0, 16.0);
   private static final VoxelShape EAST_SHORT_AABB = Block.box(15.0, 0.0, 0.0, 16.0, 10.0, 16.0);
   private static final VoxelShape NORTH_SHORT_AABB = Block.box(0.0, 0.0, 0.0, 16.0, 10.0, 1.0);
   private static final VoxelShape SOUTH_SHORT_AABB = Block.box(0.0, 0.0, 15.0, 16.0, 10.0, 16.0);
   private final Map<BlockState, VoxelShape> shapesCache;

   private static BlockState getUpdatedState(
      BlockState arg0_m88b55acbede417a4, BlockGetter arg1_m88b55acbede417a4, BlockPos arg2_m88b55acbede417a4, boolean arg3_m88b55acbede417a4
   ) {
      BlockState local4_1_m88b55acbede417a4 = null;
      BlockState local5_2_m88b55acbede417a4 = null;
      arg3_m88b55acbede417a4 |= arg0_m88b55acbede417a4.getValue(BASE);

      for (Direction local7_4_m88b55acbede417a4 : Direction.Plane.HORIZONTAL) {
         EnumProperty<WallSide> local8_5_m88b55acbede417a4 = getPropertyForFace(local7_4_m88b55acbede417a4);
         WallSide local9_9_m88b55acbede417a4 = canSupportAtFace(arg1_m88b55acbede417a4, arg2_m88b55acbede417a4, local7_4_m88b55acbede417a4)
            ? (arg3_m88b55acbede417a4 ? WallSide.LOW : arg0_m88b55acbede417a4.getValue(local8_5_m88b55acbede417a4))
            : WallSide.NONE;
         if (local9_9_m88b55acbede417a4 == WallSide.LOW) {
            if (local4_1_m88b55acbede417a4 == null) {
               local4_1_m88b55acbede417a4 = arg1_m88b55acbede417a4.getBlockState(arg2_m88b55acbede417a4.above());
            }

            if (local4_1_m88b55acbede417a4.is(Blocks.PALE_MOSS_CARPET)
               && local4_1_m88b55acbede417a4.getValue(local8_5_m88b55acbede417a4) != WallSide.NONE
               && !local4_1_m88b55acbede417a4.getValue(BASE)) {
               local9_9_m88b55acbede417a4 = WallSide.TALL;
            }

            if (!arg0_m88b55acbede417a4.getValue(BASE)) {
               if (local5_2_m88b55acbede417a4 == null) {
                  local5_2_m88b55acbede417a4 = arg1_m88b55acbede417a4.getBlockState(arg2_m88b55acbede417a4.below());
               }

               if (local5_2_m88b55acbede417a4.is(Blocks.PALE_MOSS_CARPET) && local5_2_m88b55acbede417a4.getValue(local8_5_m88b55acbede417a4) == WallSide.NONE) {
                  local9_9_m88b55acbede417a4 = WallSide.NONE;
               }
            }
         }

         arg0_m88b55acbede417a4 = arg0_m88b55acbede417a4.setValue(local8_5_m88b55acbede417a4, local9_9_m88b55acbede417a4);
      }

      return arg0_m88b55acbede417a4;
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_md35c85200ff789e1, BlockGetter arg1_md35c85200ff789e1, BlockPos arg2_md35c85200ff789e1, CollisionContext arg3_md35c85200ff789e1
   ) {
      return this.shapesCache.get(arg0_md35c85200ff789e1);
   }

   private static VoxelShape calculateShape(BlockState arg0_m3ab8f72fd21fb172) {
      VoxelShape local1_1_m3ab8f72fd21fb172 = Shapes.empty();
      if (arg0_m3ab8f72fd21fb172.getValue(BASE)) {
         local1_1_m3ab8f72fd21fb172 = DOWN_AABB;
      }
      local1_1_m3ab8f72fd21fb172 = switch ((WallSide)arg0_m3ab8f72fd21fb172.getValue(NORTH)) {
         case NONE -> local1_1_m3ab8f72fd21fb172;
         case LOW -> Shapes.or(local1_1_m3ab8f72fd21fb172, NORTH_SHORT_AABB);
         case TALL -> Shapes.or(local1_1_m3ab8f72fd21fb172, NORTH_AABB);
      };

      local1_1_m3ab8f72fd21fb172 = switch ((WallSide)arg0_m3ab8f72fd21fb172.getValue(SOUTH)) {
         case NONE -> local1_1_m3ab8f72fd21fb172;
         case LOW -> Shapes.or(local1_1_m3ab8f72fd21fb172, SOUTH_SHORT_AABB);
         case TALL -> Shapes.or(local1_1_m3ab8f72fd21fb172, SOUTH_AABB);
      };

      local1_1_m3ab8f72fd21fb172 = switch ((WallSide)arg0_m3ab8f72fd21fb172.getValue(EAST)) {
         case NONE -> local1_1_m3ab8f72fd21fb172;
         case LOW -> Shapes.or(local1_1_m3ab8f72fd21fb172, EAST_SHORT_AABB);
         case TALL -> Shapes.or(local1_1_m3ab8f72fd21fb172, EAST_AABB);
      };

      local1_1_m3ab8f72fd21fb172 = switch ((WallSide)arg0_m3ab8f72fd21fb172.getValue(WEST)) {
         case NONE -> local1_1_m3ab8f72fd21fb172;
         case LOW -> Shapes.or(local1_1_m3ab8f72fd21fb172, WEST_SHORT_AABB);
         case TALL -> Shapes.or(local1_1_m3ab8f72fd21fb172, WEST_AABB);
      };
      return local1_1_m3ab8f72fd21fb172.isEmpty() ? Shapes.block() : local1_1_m3ab8f72fd21fb172;
   }

   @Override
   protected BlockState mirror(BlockState arg0_m49330236d7e91d13, Mirror arg1_m49330236d7e91d13) {
      return switch (arg1_m49330236d7e91d13) {
         case LEFT_RIGHT -> (BlockState)arg0_m49330236d7e91d13.setValue(NORTH, arg0_m49330236d7e91d13.getValue(SOUTH))
            .setValue(SOUTH, arg0_m49330236d7e91d13.getValue(NORTH));
         case FRONT_BACK -> (BlockState)arg0_m49330236d7e91d13.setValue(EAST, arg0_m49330236d7e91d13.getValue(WEST))
            .setValue(WEST, arg0_m49330236d7e91d13.getValue(EAST));
         default -> super.mirror(arg0_m49330236d7e91d13, arg1_m49330236d7e91d13);
      };
   }

   @Override
   protected VoxelShape getOcclusionShape(BlockState arg0_m6240ca6bddb66dd2) {
      return Shapes.empty();
   }

   @Override
   protected boolean propagatesSkylightDown(BlockState arg0_ma975c6ff9e0ef1f7) {
      return true;
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m23142bb4ebfc5a33) {
      return getUpdatedState(this.defaultBlockState(), arg0_m23142bb4ebfc5a33.getLevel(), arg0_m23142bb4ebfc5a33.getClickedPos(), true);
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_mb243117f6183ac51) {
      arg0_mb243117f6183ac51.add(BASE, NORTH, EAST, SOUTH, WEST);
   }

   @Override
   public void setPlacedBy(
      Level arg0_mf833b499af19f6bf,
      BlockPos arg1_mf833b499af19f6bf,
      BlockState arg2_mf833b499af19f6bf,
      @Nullable LivingEntity arg3_mf833b499af19f6bf,
      ItemStack arg4_mf833b499af19f6bf
   ) {
      if (!arg0_mf833b499af19f6bf.isClientSide) {
         RandomSource local6_1_mf833b499af19f6bf = arg0_mf833b499af19f6bf.getRandom();
         BlockState local7_2_mf833b499af19f6bf = createTopperWithSideChance(
            arg0_mf833b499af19f6bf, arg1_mf833b499af19f6bf, local6_1_mf833b499af19f6bf::nextBoolean
         );
         if (!local7_2_mf833b499af19f6bf.isAir()) {
            arg0_mf833b499af19f6bf.setBlock(arg1_mf833b499af19f6bf.above(), local7_2_mf833b499af19f6bf, 3);
         }
      }
   }

   private static boolean hasFaces(BlockState arg0_m9905df99659a09f7) {
      if (arg0_m9905df99659a09f7.getValue(BASE)) {
         return true;
      }

      for (EnumProperty<WallSide> local2_3_m9905df99659a09f7 : PROPERTY_BY_DIRECTION.values()) {
         if (arg0_m9905df99659a09f7.getValue(local2_3_m9905df99659a09f7) != WallSide.NONE) {
            return true;
         }
      }

      return false;
   }

   public static void placeAt(
      LevelAccessor arg0_mf593aceaea2fe44a, BlockPos arg1_mf593aceaea2fe44a, RandomSource arg2_mf593aceaea2fe44a, int arg3_mf593aceaea2fe44a
   ) {
      BlockState local4_1_mf593aceaea2fe44a = Blocks.PALE_MOSS_CARPET.defaultBlockState();
      BlockState local5_2_mf593aceaea2fe44a = getUpdatedState(local4_1_mf593aceaea2fe44a, arg0_mf593aceaea2fe44a, arg1_mf593aceaea2fe44a, true);
      arg0_mf593aceaea2fe44a.setBlock(arg1_mf593aceaea2fe44a, local5_2_mf593aceaea2fe44a, 3);
      BlockState local6_3_mf593aceaea2fe44a = createTopperWithSideChance(arg0_mf593aceaea2fe44a, arg1_mf593aceaea2fe44a, arg2_mf593aceaea2fe44a::nextBoolean);
      if (!local6_3_mf593aceaea2fe44a.isAir()) {
         arg0_mf593aceaea2fe44a.setBlock(arg1_mf593aceaea2fe44a.above(), local6_3_mf593aceaea2fe44a, arg3_mf593aceaea2fe44a);
      }
   }

   @Override
   protected BlockState rotate(BlockState arg0_ma354bd5133f1eeaa, Rotation arg1_ma354bd5133f1eeaa) {
      return switch (arg1_ma354bd5133f1eeaa) {
         case CLOCKWISE_180 -> (BlockState)arg0_ma354bd5133f1eeaa.setValue(NORTH, arg0_ma354bd5133f1eeaa.getValue(SOUTH))
            .setValue(EAST, arg0_ma354bd5133f1eeaa.getValue(WEST))
            .setValue(SOUTH, arg0_ma354bd5133f1eeaa.getValue(NORTH))
            .setValue(WEST, arg0_ma354bd5133f1eeaa.getValue(EAST));
         case COUNTERCLOCKWISE_90 -> (BlockState)arg0_ma354bd5133f1eeaa.setValue(NORTH, arg0_ma354bd5133f1eeaa.getValue(EAST))
            .setValue(EAST, arg0_ma354bd5133f1eeaa.getValue(SOUTH))
            .setValue(SOUTH, arg0_ma354bd5133f1eeaa.getValue(WEST))
            .setValue(WEST, arg0_ma354bd5133f1eeaa.getValue(NORTH));
         case CLOCKWISE_90 -> (BlockState)arg0_ma354bd5133f1eeaa.setValue(NORTH, arg0_ma354bd5133f1eeaa.getValue(WEST))
            .setValue(EAST, arg0_ma354bd5133f1eeaa.getValue(NORTH))
            .setValue(SOUTH, arg0_ma354bd5133f1eeaa.getValue(EAST))
            .setValue(WEST, arg0_ma354bd5133f1eeaa.getValue(SOUTH));
         default -> arg0_ma354bd5133f1eeaa;
      };
   }

   private static boolean canSupportAtFace(BlockGetter arg0_mc29ee8d97a0aca07, BlockPos arg1_mc29ee8d97a0aca07, Direction arg2_mc29ee8d97a0aca07) {
      return arg2_mc29ee8d97a0aca07 == Direction.UP
         ? false
         : MultifaceBlock.canAttachTo(arg0_mc29ee8d97a0aca07, arg1_mc29ee8d97a0aca07, arg2_mc29ee8d97a0aca07);
   }

   @Override
   public boolean isBonemealSuccess(
      Level arg0_m7190ef0c85c06970, RandomSource arg1_m7190ef0c85c06970, BlockPos arg2_m7190ef0c85c06970, BlockState arg3_m7190ef0c85c06970
   ) {
      return true;
   }

   public MossyCarpetBlock(BlockBehaviour.Properties arg0_mdf6ce08f4efbc03a) {
      super(arg0_mdf6ce08f4efbc03a);
      this.registerDefaultState(
         this.stateDefinition
            .any()
            .setValue(BASE, true)
            .setValue(NORTH, WallSide.NONE)
            .setValue(EAST, WallSide.NONE)
            .setValue(SOUTH, WallSide.NONE)
            .setValue(WEST, WallSide.NONE)
      );
      this.shapesCache = ImmutableMap.copyOf(
         this.stateDefinition.getPossibleStates().stream().collect(Collectors.toMap(Function.identity(), MossyCarpetBlock::calculateShape))
      );
   }

   @Nullable
   public static EnumProperty<WallSide> getPropertyForFace(Direction arg0_ma8337674969af2f9) {
      return PROPERTY_BY_DIRECTION.get(arg0_ma8337674969af2f9);
   }

   @Override
   public void performBonemeal(
      ServerLevel arg0_m06dd79100ab353cf, RandomSource arg1_m06dd79100ab353cf, BlockPos arg2_m06dd79100ab353cf, BlockState arg3_m06dd79100ab353cf
   ) {
      BlockState local5_1_m06dd79100ab353cf = createTopperWithSideChance(arg0_m06dd79100ab353cf, arg2_m06dd79100ab353cf, () -> true);
      if (!local5_1_m06dd79100ab353cf.isAir()) {
         arg0_m06dd79100ab353cf.setBlock(arg2_m06dd79100ab353cf.above(), local5_1_m06dd79100ab353cf, 3);
      }
   }

   @Override
   public MapCodec<MossyCarpetBlock> codec() {
      return CODEC;
   }

   @Override
   protected boolean canSurvive(BlockState arg0_mf57d1592d7fa644d, LevelReader arg1_mf57d1592d7fa644d, BlockPos arg2_mf57d1592d7fa644d) {
      BlockState local4_1_mf57d1592d7fa644d = arg1_mf57d1592d7fa644d.getBlockState(arg2_mf57d1592d7fa644d.below());
      return arg0_mf57d1592d7fa644d.getValue(BASE)
         ? !local4_1_mf57d1592d7fa644d.isAir()
         : local4_1_mf57d1592d7fa644d.is(this) && local4_1_mf57d1592d7fa644d.getValue(BASE);
   }

   @Override
   public boolean isValidBonemealTarget(LevelReader arg0_mc9195be07a39505e, BlockPos arg1_mc9195be07a39505e, BlockState arg2_mc9195be07a39505e) {
      return arg2_mc9195be07a39505e.getValue(BASE) && !createTopperWithSideChance(arg0_mc9195be07a39505e, arg1_mc9195be07a39505e, () -> true).isAir();
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_m0cbf6a74c4adbab1,
      LevelReader arg1_m0cbf6a74c4adbab1,
      ScheduledTickAccess arg2_m0cbf6a74c4adbab1,
      BlockPos arg3_m0cbf6a74c4adbab1,
      Direction arg4_m0cbf6a74c4adbab1,
      BlockPos arg5_m0cbf6a74c4adbab1,
      BlockState arg6_m0cbf6a74c4adbab1,
      RandomSource arg7_m0cbf6a74c4adbab1
   ) {
      if (!arg0_m0cbf6a74c4adbab1.canSurvive(arg1_m0cbf6a74c4adbab1, arg3_m0cbf6a74c4adbab1)) {
         return Blocks.AIR.defaultBlockState();
      }

      BlockState local9_2_m0cbf6a74c4adbab1 = getUpdatedState(arg0_m0cbf6a74c4adbab1, arg1_m0cbf6a74c4adbab1, arg3_m0cbf6a74c4adbab1, false);
      return !hasFaces(local9_2_m0cbf6a74c4adbab1) ? Blocks.AIR.defaultBlockState() : local9_2_m0cbf6a74c4adbab1;
   }

   @Override
   protected VoxelShape getCollisionShape(
      BlockState arg0_m10d456c19467068e, BlockGetter arg1_m10d456c19467068e, BlockPos arg2_m10d456c19467068e, CollisionContext arg3_m10d456c19467068e
   ) {
      return arg0_m10d456c19467068e.getValue(BASE) ? DOWN_AABB : Shapes.empty();
   }

   private static BlockState createTopperWithSideChance(
      BlockGetter arg0_m0be6ca23f1d3491c, BlockPos arg1_m0be6ca23f1d3491c, BooleanSupplier arg2_m0be6ca23f1d3491c
   ) {
      BlockPos local3_1_m0be6ca23f1d3491c = arg1_m0be6ca23f1d3491c.above();
      BlockState local4_2_m0be6ca23f1d3491c = arg0_m0be6ca23f1d3491c.getBlockState(local3_1_m0be6ca23f1d3491c);
      boolean local5_3_m0be6ca23f1d3491c = local4_2_m0be6ca23f1d3491c.is(Blocks.PALE_MOSS_CARPET);
      if ((!local5_3_m0be6ca23f1d3491c || !local4_2_m0be6ca23f1d3491c.getValue(BASE))
         && (local5_3_m0be6ca23f1d3491c || local4_2_m0be6ca23f1d3491c.canBeReplaced())) {
         BlockState local6_6_m0be6ca23f1d3491c = Blocks.PALE_MOSS_CARPET.defaultBlockState().setValue(BASE, false);
         BlockState local7_7_m0be6ca23f1d3491c = getUpdatedState(local6_6_m0be6ca23f1d3491c, arg0_m0be6ca23f1d3491c, arg1_m0be6ca23f1d3491c.above(), true);

         for (Direction local9_9_m0be6ca23f1d3491c : Direction.Plane.HORIZONTAL) {
            EnumProperty<WallSide> local10_10_m0be6ca23f1d3491c = getPropertyForFace(local9_9_m0be6ca23f1d3491c);
            if (local7_7_m0be6ca23f1d3491c.getValue(local10_10_m0be6ca23f1d3491c) != WallSide.NONE && !arg2_m0be6ca23f1d3491c.getAsBoolean()) {
               local7_7_m0be6ca23f1d3491c = local7_7_m0be6ca23f1d3491c.setValue(local10_10_m0be6ca23f1d3491c, WallSide.NONE);
            }
         }

         return hasFaces(local7_7_m0be6ca23f1d3491c) && local7_7_m0be6ca23f1d3491c != local4_2_m0be6ca23f1d3491c
            ? local7_7_m0be6ca23f1d3491c
            : Blocks.AIR.defaultBlockState();
      } else {
         return Blocks.AIR.defaultBlockState();
      }
   }
}
