package net.minecraft.world.level.block;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.mojang.serialization.MapCodec;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlags;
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
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.RedstoneSide;
import net.minecraft.world.level.redstone.DefaultRedstoneWireEvaluator;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.world.level.redstone.ExperimentalRedstoneWireEvaluator;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.redstone.RedstoneWireEvaluator;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class RedStoneWireBlock extends Block {
   public static final MapCodec<RedStoneWireBlock> CODEC = simpleCodec(RedStoneWireBlock::new);
   public static final EnumProperty<RedstoneSide> NORTH = BlockStateProperties.NORTH_REDSTONE;
   public static final EnumProperty<RedstoneSide> EAST = BlockStateProperties.EAST_REDSTONE;
   public static final EnumProperty<RedstoneSide> SOUTH = BlockStateProperties.SOUTH_REDSTONE;
   public static final EnumProperty<RedstoneSide> WEST = BlockStateProperties.WEST_REDSTONE;
   public static final IntegerProperty POWER = BlockStateProperties.POWER;
   public static final Map<Direction, EnumProperty<RedstoneSide>> PROPERTY_BY_DIRECTION = Maps.newEnumMap(
      ImmutableMap.of(Direction.NORTH, NORTH, Direction.EAST, EAST, Direction.SOUTH, SOUTH, Direction.WEST, WEST)
   );
   protected static final int H = 1;
   protected static final int W = 3;
   protected static final int E = 13;
   protected static final int N = 3;
   protected static final int S = 13;
   private static final VoxelShape SHAPE_DOT = Block.box(3.0, 0.0, 3.0, 13.0, 1.0, 13.0);
   private static final Map<Direction, VoxelShape> SHAPES_FLOOR = Maps.newEnumMap(
      ImmutableMap.of(
         Direction.NORTH,
         Block.box(3.0, 0.0, 0.0, 13.0, 1.0, 13.0),
         Direction.SOUTH,
         Block.box(3.0, 0.0, 3.0, 13.0, 1.0, 16.0),
         Direction.EAST,
         Block.box(3.0, 0.0, 3.0, 16.0, 1.0, 13.0),
         Direction.WEST,
         Block.box(0.0, 0.0, 3.0, 13.0, 1.0, 13.0)
      )
   );
   private static final Map<Direction, VoxelShape> SHAPES_UP = Maps.newEnumMap(
      ImmutableMap.of(
         Direction.NORTH,
         Shapes.or(SHAPES_FLOOR.get(Direction.NORTH), Block.box(3.0, 0.0, 0.0, 13.0, 16.0, 1.0)),
         Direction.SOUTH,
         Shapes.or(SHAPES_FLOOR.get(Direction.SOUTH), Block.box(3.0, 0.0, 15.0, 13.0, 16.0, 16.0)),
         Direction.EAST,
         Shapes.or(SHAPES_FLOOR.get(Direction.EAST), Block.box(15.0, 0.0, 3.0, 16.0, 16.0, 13.0)),
         Direction.WEST,
         Shapes.or(SHAPES_FLOOR.get(Direction.WEST), Block.box(0.0, 0.0, 3.0, 1.0, 16.0, 13.0))
      )
   );
   private static final Map<BlockState, VoxelShape> SHAPES_CACHE = Maps.newHashMap();
   private static final int[] COLORS = Util.make(
      new int[16],
      arg0_mb4710edcaa013811 -> {
         for (int local1_1_mb4710edcaa013811 = 0; local1_1_mb4710edcaa013811 <= 15; local1_1_mb4710edcaa013811++) {
            float local2_2_mb4710edcaa013811 = local1_1_mb4710edcaa013811 / 15.0F;
            float local3_5_mb4710edcaa013811 = local2_2_mb4710edcaa013811 * 0.6F + (local2_2_mb4710edcaa013811 > 0.0F ? 0.4F : 0.3F);
            float local4_6_mb4710edcaa013811 = Mth.clamp(local2_2_mb4710edcaa013811 * local2_2_mb4710edcaa013811 * 0.7F - 0.5F, 0.0F, 1.0F);
            float local5_7_mb4710edcaa013811 = Mth.clamp(local2_2_mb4710edcaa013811 * local2_2_mb4710edcaa013811 * 0.6F - 0.7F, 0.0F, 1.0F);
            arg0_mb4710edcaa013811[local1_1_mb4710edcaa013811] = ARGB.colorFromFloat(
               1.0F, local3_5_mb4710edcaa013811, local4_6_mb4710edcaa013811, local5_7_mb4710edcaa013811
            );
         }
      }
   );
   private static final float PARTICLE_DENSITY = 0.2F;
   private final BlockState crossState;
   private final RedstoneWireEvaluator evaluator = new DefaultRedstoneWireEvaluator(this);
   private boolean shouldSignal = true;

   @Override
   protected void onPlace(
      BlockState arg0_m212348e0ded0c382,
      Level arg1_m212348e0ded0c382,
      BlockPos arg2_m212348e0ded0c382,
      BlockState arg3_m212348e0ded0c382,
      boolean arg4_m212348e0ded0c382
   ) {
      if (!arg3_m212348e0ded0c382.is(arg0_m212348e0ded0c382.getBlock()) && !arg1_m212348e0ded0c382.isClientSide) {
         this.updatePowerStrength(arg1_m212348e0ded0c382, arg2_m212348e0ded0c382, arg0_m212348e0ded0c382, null, true);

         for (Direction local7_2_m212348e0ded0c382 : Direction.Plane.VERTICAL) {
            arg1_m212348e0ded0c382.updateNeighborsAt(arg2_m212348e0ded0c382.relative(local7_2_m212348e0ded0c382), this);
         }

         this.updateNeighborsOfNeighboringWires(arg1_m212348e0ded0c382, arg2_m212348e0ded0c382);
      }
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m9ee1eb6c61e94fc6, BlockGetter arg1_m9ee1eb6c61e94fc6, BlockPos arg2_m9ee1eb6c61e94fc6, CollisionContext arg3_m9ee1eb6c61e94fc6
   ) {
      return SHAPES_CACHE.get(arg0_m9ee1eb6c61e94fc6.setValue(POWER, 0));
   }

   private boolean canSurviveOn(BlockGetter arg0_m05c7678a6050ec6a, BlockPos arg1_m05c7678a6050ec6a, BlockState arg2_m05c7678a6050ec6a) {
      return arg2_m05c7678a6050ec6a.isFaceSturdy(arg0_m05c7678a6050ec6a, arg1_m05c7678a6050ec6a, Direction.UP) || arg2_m05c7678a6050ec6a.is(Blocks.HOPPER);
   }

   private static boolean isDot(BlockState arg0_m210612e8d21f6eaf) {
      return !arg0_m210612e8d21f6eaf.getValue(NORTH).isConnected()
         && !arg0_m210612e8d21f6eaf.getValue(SOUTH).isConnected()
         && !arg0_m210612e8d21f6eaf.getValue(EAST).isConnected()
         && !arg0_m210612e8d21f6eaf.getValue(WEST).isConnected();
   }

   private void checkCornerChangeAt(Level arg0_mbed61ff63b2cfcb6, BlockPos arg1_mbed61ff63b2cfcb6) {
      if (arg0_mbed61ff63b2cfcb6.getBlockState(arg1_mbed61ff63b2cfcb6).is(this)) {
         arg0_mbed61ff63b2cfcb6.updateNeighborsAt(arg1_mbed61ff63b2cfcb6, this);

         for (Direction local6_2_mbed61ff63b2cfcb6 : Direction.values()) {
            arg0_mbed61ff63b2cfcb6.updateNeighborsAt(arg1_mbed61ff63b2cfcb6.relative(local6_2_mbed61ff63b2cfcb6), this);
         }
      }
   }

   private static boolean isCross(BlockState arg0_m12d95657227df1b4) {
      return arg0_m12d95657227df1b4.getValue(NORTH).isConnected()
         && arg0_m12d95657227df1b4.getValue(SOUTH).isConnected()
         && arg0_m12d95657227df1b4.getValue(EAST).isConnected()
         && arg0_m12d95657227df1b4.getValue(WEST).isConnected();
   }

   protected static boolean shouldConnectTo(BlockState arg0_m4ed306a68a322c13) {
      return shouldConnectTo(arg0_m4ed306a68a322c13, null);
   }

   public int getBlockSignal(Level arg0_me737b3f1607119f7, BlockPos arg1_me737b3f1607119f7) {
      this.shouldSignal = false;
      int local3_1_me737b3f1607119f7 = arg0_me737b3f1607119f7.getBestNeighborSignal(arg1_me737b3f1607119f7);
      this.shouldSignal = true;
      return local3_1_me737b3f1607119f7;
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m953cf09c14fb8044) {
      arg0_m953cf09c14fb8044.add(NORTH, EAST, SOUTH, WEST, POWER);
   }

   public static int getColorForPower(int arg0_m5d87a3012acea13a) {
      return COLORS[arg0_m5d87a3012acea13a];
   }

   private static void spawnParticlesAlongLine(
      Level arg0_ma8d1af3aa8e9d30b,
      RandomSource arg1_ma8d1af3aa8e9d30b,
      BlockPos arg2_ma8d1af3aa8e9d30b,
      int arg3_ma8d1af3aa8e9d30b,
      Direction arg4_ma8d1af3aa8e9d30b,
      Direction arg5_ma8d1af3aa8e9d30b,
      float arg6_ma8d1af3aa8e9d30b,
      float arg7_ma8d1af3aa8e9d30b
   ) {
      float local8_1_ma8d1af3aa8e9d30b = arg7_ma8d1af3aa8e9d30b - arg6_ma8d1af3aa8e9d30b;
      if (!(arg1_ma8d1af3aa8e9d30b.nextFloat() >= 0.2F * local8_1_ma8d1af3aa8e9d30b)) {
         float local9_2_ma8d1af3aa8e9d30b = 0.4375F;
         float local10_3_ma8d1af3aa8e9d30b = arg6_ma8d1af3aa8e9d30b + local8_1_ma8d1af3aa8e9d30b * arg1_ma8d1af3aa8e9d30b.nextFloat();
         double local11_4_ma8d1af3aa8e9d30b = 0.5
            + 0.4375F * arg4_ma8d1af3aa8e9d30b.getStepX()
            + local10_3_ma8d1af3aa8e9d30b * arg5_ma8d1af3aa8e9d30b.getStepX();
         double local13_5_ma8d1af3aa8e9d30b = 0.5
            + 0.4375F * arg4_ma8d1af3aa8e9d30b.getStepY()
            + local10_3_ma8d1af3aa8e9d30b * arg5_ma8d1af3aa8e9d30b.getStepY();
         double local15_6_ma8d1af3aa8e9d30b = 0.5
            + 0.4375F * arg4_ma8d1af3aa8e9d30b.getStepZ()
            + local10_3_ma8d1af3aa8e9d30b * arg5_ma8d1af3aa8e9d30b.getStepZ();
         arg0_ma8d1af3aa8e9d30b.addParticle(
            new DustParticleOptions(arg3_ma8d1af3aa8e9d30b, 1.0F),
            arg2_ma8d1af3aa8e9d30b.getX() + local11_4_ma8d1af3aa8e9d30b,
            arg2_ma8d1af3aa8e9d30b.getY() + local13_5_ma8d1af3aa8e9d30b,
            arg2_ma8d1af3aa8e9d30b.getZ() + local15_6_ma8d1af3aa8e9d30b,
            0.0,
            0.0,
            0.0
         );
      }
   }

   private VoxelShape calculateShape(BlockState arg0_m1aafa4cdb13678c6) {
      VoxelShape local2_1_m1aafa4cdb13678c6 = SHAPE_DOT;

      for (Direction local4_3_m1aafa4cdb13678c6 : Direction.Plane.HORIZONTAL) {
         RedstoneSide local5_4_m1aafa4cdb13678c6 = arg0_m1aafa4cdb13678c6.getValue(PROPERTY_BY_DIRECTION.get(local4_3_m1aafa4cdb13678c6));
         if (local5_4_m1aafa4cdb13678c6 == RedstoneSide.SIDE) {
            local2_1_m1aafa4cdb13678c6 = Shapes.or(local2_1_m1aafa4cdb13678c6, SHAPES_FLOOR.get(local4_3_m1aafa4cdb13678c6));
         } else if (local5_4_m1aafa4cdb13678c6 == RedstoneSide.UP) {
            local2_1_m1aafa4cdb13678c6 = Shapes.or(local2_1_m1aafa4cdb13678c6, SHAPES_UP.get(local4_3_m1aafa4cdb13678c6));
         }
      }

      return local2_1_m1aafa4cdb13678c6;
   }

   public RedStoneWireBlock(BlockBehaviour.Properties arg0_m3011ecba78040a00) {
      super(arg0_m3011ecba78040a00);
      this.registerDefaultState(
         this.stateDefinition
            .any()
            .setValue(NORTH, RedstoneSide.NONE)
            .setValue(EAST, RedstoneSide.NONE)
            .setValue(SOUTH, RedstoneSide.NONE)
            .setValue(WEST, RedstoneSide.NONE)
            .setValue(POWER, 0)
      );
      this.crossState = this.defaultBlockState()
         .setValue(NORTH, RedstoneSide.SIDE)
         .setValue(EAST, RedstoneSide.SIDE)
         .setValue(SOUTH, RedstoneSide.SIDE)
         .setValue(WEST, RedstoneSide.SIDE);

      for (BlockState local3_2_m3011ecba78040a00 : this.getStateDefinition().getPossibleStates()) {
         if (local3_2_m3011ecba78040a00.getValue(POWER) == 0) {
            SHAPES_CACHE.put(local3_2_m3011ecba78040a00, this.calculateShape(local3_2_m3011ecba78040a00));
         }
      }
   }

   private void updatePowerStrength(
      Level arg0_mcb4d25a062f8e94e,
      BlockPos arg1_mcb4d25a062f8e94e,
      BlockState arg2_mcb4d25a062f8e94e,
      @Nullable Orientation arg3_mcb4d25a062f8e94e,
      boolean arg4_mcb4d25a062f8e94e
   ) {
      if (useExperimentalEvaluator(arg0_mcb4d25a062f8e94e)) {
         new ExperimentalRedstoneWireEvaluator(this)
            .updatePowerStrength(arg0_mcb4d25a062f8e94e, arg1_mcb4d25a062f8e94e, arg2_mcb4d25a062f8e94e, arg3_mcb4d25a062f8e94e, arg4_mcb4d25a062f8e94e);
      } else {
         this.evaluator
            .updatePowerStrength(arg0_mcb4d25a062f8e94e, arg1_mcb4d25a062f8e94e, arg2_mcb4d25a062f8e94e, arg3_mcb4d25a062f8e94e, arg4_mcb4d25a062f8e94e);
      }
   }

   @Override
   protected void onRemove(
      BlockState arg0_mc6bc238fa97addd5,
      Level arg1_mc6bc238fa97addd5,
      BlockPos arg2_mc6bc238fa97addd5,
      BlockState arg3_mc6bc238fa97addd5,
      boolean arg4_mc6bc238fa97addd5
   ) {
      if (!arg4_mc6bc238fa97addd5 && !arg0_mc6bc238fa97addd5.is(arg3_mc6bc238fa97addd5.getBlock())) {
         super.onRemove(arg0_mc6bc238fa97addd5, arg1_mc6bc238fa97addd5, arg2_mc6bc238fa97addd5, arg3_mc6bc238fa97addd5, arg4_mc6bc238fa97addd5);
         if (!arg1_mc6bc238fa97addd5.isClientSide) {
            for (Direction local9_2_mc6bc238fa97addd5 : Direction.values()) {
               arg1_mc6bc238fa97addd5.updateNeighborsAt(arg2_mc6bc238fa97addd5.relative(local9_2_mc6bc238fa97addd5), this);
            }

            this.updatePowerStrength(arg1_mc6bc238fa97addd5, arg2_mc6bc238fa97addd5, arg0_mc6bc238fa97addd5, null, false);
            this.updateNeighborsOfNeighboringWires(arg1_mc6bc238fa97addd5, arg2_mc6bc238fa97addd5);
         }
      }
   }

   private static boolean useExperimentalEvaluator(Level arg0_m001e1f8bf3e7c7b2) {
      return arg0_m001e1f8bf3e7c7b2.enabledFeatures().contains(FeatureFlags.REDSTONE_EXPERIMENTS);
   }

   @Override
   public MapCodec<RedStoneWireBlock> codec() {
      return CODEC;
   }

   private BlockState getMissingConnections(BlockGetter arg0_mee78e4e6a6d0a83b, BlockState arg1_mee78e4e6a6d0a83b, BlockPos arg2_mee78e4e6a6d0a83b) {
      boolean local4_3_mee78e4e6a6d0a83b = !arg0_mee78e4e6a6d0a83b.getBlockState(arg2_mee78e4e6a6d0a83b.above())
         .isRedstoneConductor(arg0_mee78e4e6a6d0a83b, arg2_mee78e4e6a6d0a83b);

      for (Direction local6_5_mee78e4e6a6d0a83b : Direction.Plane.HORIZONTAL) {
         if (!arg1_mee78e4e6a6d0a83b.getValue(PROPERTY_BY_DIRECTION.get(local6_5_mee78e4e6a6d0a83b)).isConnected()) {
            RedstoneSide local7_6_mee78e4e6a6d0a83b = this.getConnectingSide(
               arg0_mee78e4e6a6d0a83b, arg2_mee78e4e6a6d0a83b, local6_5_mee78e4e6a6d0a83b, local4_3_mee78e4e6a6d0a83b
            );
            arg1_mee78e4e6a6d0a83b = arg1_mee78e4e6a6d0a83b.setValue(PROPERTY_BY_DIRECTION.get(local6_5_mee78e4e6a6d0a83b), local7_6_mee78e4e6a6d0a83b);
         }
      }

      return arg1_mee78e4e6a6d0a83b;
   }

   protected static boolean shouldConnectTo(BlockState arg0_m8321f3137b85fd68, @Nullable Direction arg1_m8321f3137b85fd68) {
      if (arg0_m8321f3137b85fd68.is(Blocks.REDSTONE_WIRE)) {
         return true;
      } else if (arg0_m8321f3137b85fd68.is(Blocks.REPEATER)) {
         Direction local2_2_m8321f3137b85fd68 = arg0_m8321f3137b85fd68.getValue(RepeaterBlock.FACING);
         return local2_2_m8321f3137b85fd68 == arg1_m8321f3137b85fd68 || local2_2_m8321f3137b85fd68.getOpposite() == arg1_m8321f3137b85fd68;
      } else {
         return arg0_m8321f3137b85fd68.is(Blocks.OBSERVER)
            ? arg1_m8321f3137b85fd68 == arg0_m8321f3137b85fd68.getValue(ObserverBlock.FACING)
            : arg0_m8321f3137b85fd68.isSignalSource() && arg1_m8321f3137b85fd68 != null;
      }
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_ma95e4b94a1340718,
      Level arg1_ma95e4b94a1340718,
      BlockPos arg2_ma95e4b94a1340718,
      Player arg3_ma95e4b94a1340718,
      BlockHitResult arg4_ma95e4b94a1340718
   ) {
      if (!arg3_ma95e4b94a1340718.getAbilities().mayBuild) {
         return InteractionResult.PASS;
      }

      if (isCross(arg0_ma95e4b94a1340718) || isDot(arg0_ma95e4b94a1340718)) {
         BlockState local6_5_ma95e4b94a1340718 = isCross(arg0_ma95e4b94a1340718) ? this.defaultBlockState() : this.crossState;
         local6_5_ma95e4b94a1340718 = local6_5_ma95e4b94a1340718.setValue(POWER, arg0_ma95e4b94a1340718.getValue(POWER));
         local6_5_ma95e4b94a1340718 = this.getConnectionState(arg1_ma95e4b94a1340718, local6_5_ma95e4b94a1340718, arg2_ma95e4b94a1340718);
         if (local6_5_ma95e4b94a1340718 != arg0_ma95e4b94a1340718) {
            arg1_ma95e4b94a1340718.setBlock(arg2_ma95e4b94a1340718, local6_5_ma95e4b94a1340718, 3);
            this.updatesOnShapeChange(arg1_ma95e4b94a1340718, arg2_ma95e4b94a1340718, arg0_ma95e4b94a1340718, local6_5_ma95e4b94a1340718);
            return InteractionResult.SUCCESS;
         }
      }

      return InteractionResult.PASS;
   }

   private RedstoneSide getConnectingSide(
      BlockGetter arg0_m23fee244ccd026ee, BlockPos arg1_m23fee244ccd026ee, Direction arg2_m23fee244ccd026ee, boolean arg3_m23fee244ccd026ee
   ) {
      BlockPos local5_1_m23fee244ccd026ee = arg1_m23fee244ccd026ee.relative(arg2_m23fee244ccd026ee);
      BlockState local6_2_m23fee244ccd026ee = arg0_m23fee244ccd026ee.getBlockState(local5_1_m23fee244ccd026ee);
      if (arg3_m23fee244ccd026ee) {
         boolean local7_6_m23fee244ccd026ee = local6_2_m23fee244ccd026ee.getBlock() instanceof TrapDoorBlock
            || this.canSurviveOn(arg0_m23fee244ccd026ee, local5_1_m23fee244ccd026ee, local6_2_m23fee244ccd026ee);
         if (local7_6_m23fee244ccd026ee && shouldConnectTo(arg0_m23fee244ccd026ee.getBlockState(local5_1_m23fee244ccd026ee.above()))) {
            if (local6_2_m23fee244ccd026ee.isFaceSturdy(arg0_m23fee244ccd026ee, local5_1_m23fee244ccd026ee, arg2_m23fee244ccd026ee.getOpposite())) {
               return RedstoneSide.UP;
            }

            return RedstoneSide.SIDE;
         }
      }

      return shouldConnectTo(local6_2_m23fee244ccd026ee, arg2_m23fee244ccd026ee)
            || !local6_2_m23fee244ccd026ee.isRedstoneConductor(arg0_m23fee244ccd026ee, local5_1_m23fee244ccd026ee)
               && shouldConnectTo(arg0_m23fee244ccd026ee.getBlockState(local5_1_m23fee244ccd026ee.below()))
         ? RedstoneSide.SIDE
         : RedstoneSide.NONE;
   }

   @Override
   protected boolean isSignalSource(BlockState arg0_mb5d2bce3b13d38f6) {
      return this.shouldSignal;
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_m8370ff2fc945e7e5,
      LevelReader arg1_m8370ff2fc945e7e5,
      ScheduledTickAccess arg2_m8370ff2fc945e7e5,
      BlockPos arg3_m8370ff2fc945e7e5,
      Direction arg4_m8370ff2fc945e7e5,
      BlockPos arg5_m8370ff2fc945e7e5,
      BlockState arg6_m8370ff2fc945e7e5,
      RandomSource arg7_m8370ff2fc945e7e5
   ) {
      if (arg4_m8370ff2fc945e7e5 == Direction.DOWN) {
         return !this.canSurviveOn(arg1_m8370ff2fc945e7e5, arg5_m8370ff2fc945e7e5, arg6_m8370ff2fc945e7e5)
            ? Blocks.AIR.defaultBlockState()
            : arg0_m8370ff2fc945e7e5;
      }

      if (arg4_m8370ff2fc945e7e5 == Direction.UP) {
         return this.getConnectionState(arg1_m8370ff2fc945e7e5, arg0_m8370ff2fc945e7e5, arg3_m8370ff2fc945e7e5);
      }

      RedstoneSide local9_5_m8370ff2fc945e7e5 = this.getConnectingSide(arg1_m8370ff2fc945e7e5, arg3_m8370ff2fc945e7e5, arg4_m8370ff2fc945e7e5);
      return local9_5_m8370ff2fc945e7e5.isConnected() == arg0_m8370ff2fc945e7e5.getValue(PROPERTY_BY_DIRECTION.get(arg4_m8370ff2fc945e7e5)).isConnected()
            && !isCross(arg0_m8370ff2fc945e7e5)
         ? arg0_m8370ff2fc945e7e5.setValue(PROPERTY_BY_DIRECTION.get(arg4_m8370ff2fc945e7e5), local9_5_m8370ff2fc945e7e5)
         : this.getConnectionState(
            arg1_m8370ff2fc945e7e5,
            this.crossState
               .setValue(POWER, arg0_m8370ff2fc945e7e5.getValue(POWER))
               .setValue(PROPERTY_BY_DIRECTION.get(arg4_m8370ff2fc945e7e5), local9_5_m8370ff2fc945e7e5),
            arg3_m8370ff2fc945e7e5
         );
   }

   private void updateNeighborsOfNeighboringWires(Level arg0_ma6ec55def2ea2dd2, BlockPos arg1_ma6ec55def2ea2dd2) {
      for (Direction local4_2_ma6ec55def2ea2dd2 : Direction.Plane.HORIZONTAL) {
         this.checkCornerChangeAt(arg0_ma6ec55def2ea2dd2, arg1_ma6ec55def2ea2dd2.relative(local4_2_ma6ec55def2ea2dd2));
      }

      for (Direction local4_6_ma6ec55def2ea2dd2 : Direction.Plane.HORIZONTAL) {
         BlockPos local5_7_ma6ec55def2ea2dd2 = arg1_ma6ec55def2ea2dd2.relative(local4_6_ma6ec55def2ea2dd2);
         if (arg0_ma6ec55def2ea2dd2.getBlockState(local5_7_ma6ec55def2ea2dd2).isRedstoneConductor(arg0_ma6ec55def2ea2dd2, local5_7_ma6ec55def2ea2dd2)) {
            this.checkCornerChangeAt(arg0_ma6ec55def2ea2dd2, local5_7_ma6ec55def2ea2dd2.above());
         } else {
            this.checkCornerChangeAt(arg0_ma6ec55def2ea2dd2, local5_7_ma6ec55def2ea2dd2.below());
         }
      }
   }

   @Override
   protected void updateIndirectNeighbourShapes(
      BlockState arg0_m13383111540b7f29,
      LevelAccessor arg1_m13383111540b7f29,
      BlockPos arg2_m13383111540b7f29,
      int arg3_m13383111540b7f29,
      int arg4_m13383111540b7f29
   ) {
      BlockPos.MutableBlockPos local6_1_m13383111540b7f29 = new BlockPos.MutableBlockPos();

      for (Direction local8_3_m13383111540b7f29 : Direction.Plane.HORIZONTAL) {
         RedstoneSide local9_4_m13383111540b7f29 = arg0_m13383111540b7f29.getValue(PROPERTY_BY_DIRECTION.get(local8_3_m13383111540b7f29));
         if (local9_4_m13383111540b7f29 != RedstoneSide.NONE
            && !arg1_m13383111540b7f29.getBlockState(local6_1_m13383111540b7f29.setWithOffset(arg2_m13383111540b7f29, local8_3_m13383111540b7f29)).is(this)) {
            local6_1_m13383111540b7f29.move(Direction.DOWN);
            BlockState local10_5_m13383111540b7f29 = arg1_m13383111540b7f29.getBlockState(local6_1_m13383111540b7f29);
            if (local10_5_m13383111540b7f29.is(this)) {
               BlockPos local11_6_m13383111540b7f29 = local6_1_m13383111540b7f29.relative(local8_3_m13383111540b7f29.getOpposite());
               arg1_m13383111540b7f29.neighborShapeChanged(
                  local8_3_m13383111540b7f29.getOpposite(),
                  local6_1_m13383111540b7f29,
                  local11_6_m13383111540b7f29,
                  arg1_m13383111540b7f29.getBlockState(local11_6_m13383111540b7f29),
                  arg3_m13383111540b7f29,
                  arg4_m13383111540b7f29
               );
            }

            local6_1_m13383111540b7f29.setWithOffset(arg2_m13383111540b7f29, local8_3_m13383111540b7f29).move(Direction.UP);
            BlockState local11_8_m13383111540b7f29 = arg1_m13383111540b7f29.getBlockState(local6_1_m13383111540b7f29);
            if (local11_8_m13383111540b7f29.is(this)) {
               BlockPos local12_9_m13383111540b7f29 = local6_1_m13383111540b7f29.relative(local8_3_m13383111540b7f29.getOpposite());
               arg1_m13383111540b7f29.neighborShapeChanged(
                  local8_3_m13383111540b7f29.getOpposite(),
                  local6_1_m13383111540b7f29,
                  local12_9_m13383111540b7f29,
                  arg1_m13383111540b7f29.getBlockState(local12_9_m13383111540b7f29),
                  arg3_m13383111540b7f29,
                  arg4_m13383111540b7f29
               );
            }
         }
      }
   }

   @Override
   protected boolean canSurvive(BlockState arg0_m6949aad657ff8a22, LevelReader arg1_m6949aad657ff8a22, BlockPos arg2_m6949aad657ff8a22) {
      BlockPos local4_1_m6949aad657ff8a22 = arg2_m6949aad657ff8a22.below();
      BlockState local5_2_m6949aad657ff8a22 = arg1_m6949aad657ff8a22.getBlockState(local4_1_m6949aad657ff8a22);
      return this.canSurviveOn(arg1_m6949aad657ff8a22, local4_1_m6949aad657ff8a22, local5_2_m6949aad657ff8a22);
   }

   @Override
   protected int getDirectSignal(
      BlockState arg0_m04faf8d0fbace54a, BlockGetter arg1_m04faf8d0fbace54a, BlockPos arg2_m04faf8d0fbace54a, Direction arg3_m04faf8d0fbace54a
   ) {
      return !this.shouldSignal ? 0 : arg0_m04faf8d0fbace54a.getSignal(arg1_m04faf8d0fbace54a, arg2_m04faf8d0fbace54a, arg3_m04faf8d0fbace54a);
   }

   private BlockState getConnectionState(BlockGetter arg0_m14fffd4349c46db6, BlockState arg1_m14fffd4349c46db6, BlockPos arg2_m14fffd4349c46db6) {
      boolean local4_1_m14fffd4349c46db6 = isDot(arg1_m14fffd4349c46db6);
      arg1_m14fffd4349c46db6 = this.getMissingConnections(
         arg0_m14fffd4349c46db6, this.defaultBlockState().setValue(POWER, arg1_m14fffd4349c46db6.getValue(POWER)), arg2_m14fffd4349c46db6
      );
      if (local4_1_m14fffd4349c46db6 && isDot(arg1_m14fffd4349c46db6)) {
         return arg1_m14fffd4349c46db6;
      }

      boolean local5_3_m14fffd4349c46db6 = arg1_m14fffd4349c46db6.getValue(NORTH).isConnected();
      boolean local6_4_m14fffd4349c46db6 = arg1_m14fffd4349c46db6.getValue(SOUTH).isConnected();
      boolean local7_5_m14fffd4349c46db6 = arg1_m14fffd4349c46db6.getValue(EAST).isConnected();
      boolean local8_6_m14fffd4349c46db6 = arg1_m14fffd4349c46db6.getValue(WEST).isConnected();
      boolean local9_9_m14fffd4349c46db6 = !local5_3_m14fffd4349c46db6 && !local6_4_m14fffd4349c46db6;
      boolean local10_12_m14fffd4349c46db6 = !local7_5_m14fffd4349c46db6 && !local8_6_m14fffd4349c46db6;
      if (!local8_6_m14fffd4349c46db6 && local9_9_m14fffd4349c46db6) {
         arg1_m14fffd4349c46db6 = arg1_m14fffd4349c46db6.setValue(WEST, RedstoneSide.SIDE);
      }

      if (!local7_5_m14fffd4349c46db6 && local9_9_m14fffd4349c46db6) {
         arg1_m14fffd4349c46db6 = arg1_m14fffd4349c46db6.setValue(EAST, RedstoneSide.SIDE);
      }

      if (!local5_3_m14fffd4349c46db6 && local10_12_m14fffd4349c46db6) {
         arg1_m14fffd4349c46db6 = arg1_m14fffd4349c46db6.setValue(NORTH, RedstoneSide.SIDE);
      }

      if (!local6_4_m14fffd4349c46db6 && local10_12_m14fffd4349c46db6) {
         arg1_m14fffd4349c46db6 = arg1_m14fffd4349c46db6.setValue(SOUTH, RedstoneSide.SIDE);
      }

      return arg1_m14fffd4349c46db6;
   }

   @Override
   public void animateTick(
      BlockState arg0_m39df16a1374658f6, Level arg1_m39df16a1374658f6, BlockPos arg2_m39df16a1374658f6, RandomSource arg3_m39df16a1374658f6
   ) {
      int local5_1_m39df16a1374658f6 = arg0_m39df16a1374658f6.getValue(POWER);
      if (local5_1_m39df16a1374658f6 != 0) {
         for (Direction local7_3_m39df16a1374658f6 : Direction.Plane.HORIZONTAL) {
            RedstoneSide local8_4_m39df16a1374658f6 = arg0_m39df16a1374658f6.getValue(PROPERTY_BY_DIRECTION.get(local7_3_m39df16a1374658f6));
            switch (local8_4_m39df16a1374658f6) {
               case UP:
                  spawnParticlesAlongLine(
                     arg1_m39df16a1374658f6,
                     arg3_m39df16a1374658f6,
                     arg2_m39df16a1374658f6,
                     COLORS[local5_1_m39df16a1374658f6],
                     local7_3_m39df16a1374658f6,
                     Direction.UP,
                     -0.5F,
                     0.5F
                  );
               case SIDE:
                  spawnParticlesAlongLine(
                     arg1_m39df16a1374658f6,
                     arg3_m39df16a1374658f6,
                     arg2_m39df16a1374658f6,
                     COLORS[local5_1_m39df16a1374658f6],
                     Direction.DOWN,
                     local7_3_m39df16a1374658f6,
                     0.0F,
                     0.5F
                  );
                  break;
               case NONE:
               default:
                  spawnParticlesAlongLine(
                     arg1_m39df16a1374658f6,
                     arg3_m39df16a1374658f6,
                     arg2_m39df16a1374658f6,
                     COLORS[local5_1_m39df16a1374658f6],
                     Direction.DOWN,
                     local7_3_m39df16a1374658f6,
                     0.0F,
                     0.3F
                  );
            }
         }
      }
   }

   @Override
   protected void neighborChanged(
      BlockState arg0_m6fdc3fe3a8bc309a,
      Level arg1_m6fdc3fe3a8bc309a,
      BlockPos arg2_m6fdc3fe3a8bc309a,
      Block arg3_m6fdc3fe3a8bc309a,
      @Nullable Orientation arg4_m6fdc3fe3a8bc309a,
      boolean arg5_m6fdc3fe3a8bc309a
   ) {
      if (!arg1_m6fdc3fe3a8bc309a.isClientSide && (arg3_m6fdc3fe3a8bc309a != this || !useExperimentalEvaluator(arg1_m6fdc3fe3a8bc309a))) {
         if (arg0_m6fdc3fe3a8bc309a.canSurvive(arg1_m6fdc3fe3a8bc309a, arg2_m6fdc3fe3a8bc309a)) {
            this.updatePowerStrength(arg1_m6fdc3fe3a8bc309a, arg2_m6fdc3fe3a8bc309a, arg0_m6fdc3fe3a8bc309a, arg4_m6fdc3fe3a8bc309a, false);
         } else {
            dropResources(arg0_m6fdc3fe3a8bc309a, arg1_m6fdc3fe3a8bc309a, arg2_m6fdc3fe3a8bc309a);
            arg1_m6fdc3fe3a8bc309a.removeBlock(arg2_m6fdc3fe3a8bc309a, false);
         }
      }
   }

   private void updatesOnShapeChange(
      Level arg0_mf96979efb21b82c9, BlockPos arg1_mf96979efb21b82c9, BlockState arg2_mf96979efb21b82c9, BlockState arg3_mf96979efb21b82c9
   ) {
      Orientation local5_1_mf96979efb21b82c9 = ExperimentalRedstoneUtils.initialOrientation(arg0_mf96979efb21b82c9, null, Direction.UP);

      for (Direction local7_3_mf96979efb21b82c9 : Direction.Plane.HORIZONTAL) {
         BlockPos local8_4_mf96979efb21b82c9 = arg1_mf96979efb21b82c9.relative(local7_3_mf96979efb21b82c9);
         if (arg2_mf96979efb21b82c9.getValue(PROPERTY_BY_DIRECTION.get(local7_3_mf96979efb21b82c9)).isConnected()
               != arg3_mf96979efb21b82c9.getValue(PROPERTY_BY_DIRECTION.get(local7_3_mf96979efb21b82c9)).isConnected()
            && arg0_mf96979efb21b82c9.getBlockState(local8_4_mf96979efb21b82c9).isRedstoneConductor(arg0_mf96979efb21b82c9, local8_4_mf96979efb21b82c9)) {
            arg0_mf96979efb21b82c9.updateNeighborsAtExceptFromFacing(
               local8_4_mf96979efb21b82c9,
               arg3_mf96979efb21b82c9.getBlock(),
               local7_3_mf96979efb21b82c9.getOpposite(),
               ExperimentalRedstoneUtils.withFront(local5_1_mf96979efb21b82c9, local7_3_mf96979efb21b82c9)
            );
         }
      }
   }

   private RedstoneSide getConnectingSide(BlockGetter arg0_m2ebe2dd9116f188f, BlockPos arg1_m2ebe2dd9116f188f, Direction arg2_m2ebe2dd9116f188f) {
      return this.getConnectingSide(
         arg0_m2ebe2dd9116f188f,
         arg1_m2ebe2dd9116f188f,
         arg2_m2ebe2dd9116f188f,
         !arg0_m2ebe2dd9116f188f.getBlockState(arg1_m2ebe2dd9116f188f.above()).isRedstoneConductor(arg0_m2ebe2dd9116f188f, arg1_m2ebe2dd9116f188f)
      );
   }

   @Override
   protected int getSignal(
      BlockState arg0_mb13a73899e716cc0, BlockGetter arg1_mb13a73899e716cc0, BlockPos arg2_mb13a73899e716cc0, Direction arg3_mb13a73899e716cc0
   ) {
      if (this.shouldSignal && arg3_mb13a73899e716cc0 != Direction.DOWN) {
         int local5_1_mb13a73899e716cc0 = arg0_mb13a73899e716cc0.getValue(POWER);
         if (local5_1_mb13a73899e716cc0 == 0) {
            return 0;
         } else {
            return arg3_mb13a73899e716cc0 != Direction.UP
                  && !this.getConnectionState(arg1_mb13a73899e716cc0, arg0_mb13a73899e716cc0, arg2_mb13a73899e716cc0)
                     .getValue(PROPERTY_BY_DIRECTION.get(arg3_mb13a73899e716cc0.getOpposite()))
                     .isConnected()
               ? 0
               : local5_1_mb13a73899e716cc0;
         }
      } else {
         return 0;
      }
   }

   @Override
   protected BlockState mirror(BlockState arg0_mb68d36913338b2f7, Mirror arg1_mb68d36913338b2f7) {
      switch (arg1_mb68d36913338b2f7) {
         case LEFT_RIGHT:
            return arg0_mb68d36913338b2f7.setValue(NORTH, arg0_mb68d36913338b2f7.getValue(SOUTH)).setValue(SOUTH, arg0_mb68d36913338b2f7.getValue(NORTH));
         case FRONT_BACK:
            return arg0_mb68d36913338b2f7.setValue(EAST, arg0_mb68d36913338b2f7.getValue(WEST)).setValue(WEST, arg0_mb68d36913338b2f7.getValue(EAST));
         default:
            return super.mirror(arg0_mb68d36913338b2f7, arg1_mb68d36913338b2f7);
      }
   }

   @Override
   protected BlockState rotate(BlockState arg0_m23dd61ba16a4d40d, Rotation arg1_m23dd61ba16a4d40d) {
      switch (arg1_m23dd61ba16a4d40d) {
         case CLOCKWISE_180:
            return arg0_m23dd61ba16a4d40d.setValue(NORTH, arg0_m23dd61ba16a4d40d.getValue(SOUTH))
               .setValue(EAST, arg0_m23dd61ba16a4d40d.getValue(WEST))
               .setValue(SOUTH, arg0_m23dd61ba16a4d40d.getValue(NORTH))
               .setValue(WEST, arg0_m23dd61ba16a4d40d.getValue(EAST));
         case COUNTERCLOCKWISE_90:
            return arg0_m23dd61ba16a4d40d.setValue(NORTH, arg0_m23dd61ba16a4d40d.getValue(EAST))
               .setValue(EAST, arg0_m23dd61ba16a4d40d.getValue(SOUTH))
               .setValue(SOUTH, arg0_m23dd61ba16a4d40d.getValue(WEST))
               .setValue(WEST, arg0_m23dd61ba16a4d40d.getValue(NORTH));
         case CLOCKWISE_90:
            return arg0_m23dd61ba16a4d40d.setValue(NORTH, arg0_m23dd61ba16a4d40d.getValue(WEST))
               .setValue(EAST, arg0_m23dd61ba16a4d40d.getValue(NORTH))
               .setValue(SOUTH, arg0_m23dd61ba16a4d40d.getValue(EAST))
               .setValue(WEST, arg0_m23dd61ba16a4d40d.getValue(SOUTH));
         default:
            return arg0_m23dd61ba16a4d40d;
      }
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m0af7390ff19656a9) {
      return this.getConnectionState(arg0_m0af7390ff19656a9.getLevel(), this.crossState, arg0_m0af7390ff19656a9.getClickedPos());
   }
}
