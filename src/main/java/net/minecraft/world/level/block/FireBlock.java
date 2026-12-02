package net.minecraft.world.level.block;

import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class FireBlock extends BaseFireBlock {
   public static final MapCodec<FireBlock> CODEC = simpleCodec(FireBlock::new);
   public static final int MAX_AGE = 15;
   public static final IntegerProperty AGE = BlockStateProperties.AGE_15;
   public static final BooleanProperty NORTH = PipeBlock.NORTH;
   public static final BooleanProperty EAST = PipeBlock.EAST;
   public static final BooleanProperty SOUTH = PipeBlock.SOUTH;
   public static final BooleanProperty WEST = PipeBlock.WEST;
   public static final BooleanProperty UP = PipeBlock.UP;
   private static final Map<Direction, BooleanProperty> PROPERTY_BY_DIRECTION = PipeBlock.PROPERTY_BY_DIRECTION
      .entrySet()
      .stream()
      .filter(arg0_mccb808ed1f54e4c2 -> arg0_mccb808ed1f54e4c2.getKey() != Direction.DOWN)
      .collect(Util.toMap());
   private static final VoxelShape UP_AABB = Block.box(0.0, 15.0, 0.0, 16.0, 16.0, 16.0);
   private static final VoxelShape WEST_AABB = Block.box(0.0, 0.0, 0.0, 1.0, 16.0, 16.0);
   private static final VoxelShape EAST_AABB = Block.box(15.0, 0.0, 0.0, 16.0, 16.0, 16.0);
   private static final VoxelShape NORTH_AABB = Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 1.0);
   private static final VoxelShape SOUTH_AABB = Block.box(0.0, 0.0, 15.0, 16.0, 16.0, 16.0);
   private final Map<BlockState, VoxelShape> shapesCache;
   private static final int IGNITE_INSTANT = 60;
   private static final int IGNITE_EASY = 30;
   private static final int IGNITE_MEDIUM = 15;
   private static final int IGNITE_HARD = 5;
   private static final int BURN_INSTANT = 100;
   private static final int BURN_EASY = 60;
   private static final int BURN_MEDIUM = 20;
   private static final int BURN_HARD = 5;
   private final Object2IntMap<Block> igniteOdds = new Object2IntOpenHashMap<>();
   private final Object2IntMap<Block> burnOdds = new Object2IntOpenHashMap<>();

   private BlockState getStateWithAge(LevelReader arg0_m80a07908ce90ce09, BlockPos arg1_m80a07908ce90ce09, int arg2_m80a07908ce90ce09) {
      BlockState local4_1_m80a07908ce90ce09 = getState(arg0_m80a07908ce90ce09, arg1_m80a07908ce90ce09);
      return local4_1_m80a07908ce90ce09.is(Blocks.FIRE) ? local4_1_m80a07908ce90ce09.setValue(AGE, arg2_m80a07908ce90ce09) : local4_1_m80a07908ce90ce09;
   }

   @Override
   protected void tick(
      BlockState arg0_m24b45ce37f067aff, ServerLevel arg1_m24b45ce37f067aff, BlockPos arg2_m24b45ce37f067aff, RandomSource arg3_m24b45ce37f067aff
   ) {
      arg1_m24b45ce37f067aff.scheduleTick(arg2_m24b45ce37f067aff, this, getFireTickDelay(arg1_m24b45ce37f067aff.random));
      if (arg1_m24b45ce37f067aff.getGameRules().getBoolean(GameRules.RULE_DOFIRETICK)) {
         if (!arg0_m24b45ce37f067aff.canSurvive(arg1_m24b45ce37f067aff, arg2_m24b45ce37f067aff)) {
            arg1_m24b45ce37f067aff.removeBlock(arg2_m24b45ce37f067aff, false);
         }

         BlockState local5_2_m24b45ce37f067aff = arg1_m24b45ce37f067aff.getBlockState(arg2_m24b45ce37f067aff.below());
         boolean local6_3_m24b45ce37f067aff = local5_2_m24b45ce37f067aff.is(arg1_m24b45ce37f067aff.dimensionType().infiniburn());
         int local7_4_m24b45ce37f067aff = arg0_m24b45ce37f067aff.getValue(AGE);
         if (!local6_3_m24b45ce37f067aff
            && arg1_m24b45ce37f067aff.isRaining()
            && this.isNearRain(arg1_m24b45ce37f067aff, arg2_m24b45ce37f067aff)
            && arg3_m24b45ce37f067aff.nextFloat() < 0.2F + local7_4_m24b45ce37f067aff * 0.03F) {
            arg1_m24b45ce37f067aff.removeBlock(arg2_m24b45ce37f067aff, false);
         } else {
            int local8_6_m24b45ce37f067aff = Math.min(15, local7_4_m24b45ce37f067aff + arg3_m24b45ce37f067aff.nextInt(3) / 2);
            if (local7_4_m24b45ce37f067aff != local8_6_m24b45ce37f067aff) {
               arg0_m24b45ce37f067aff = arg0_m24b45ce37f067aff.setValue(AGE, local8_6_m24b45ce37f067aff);
               arg1_m24b45ce37f067aff.setBlock(arg2_m24b45ce37f067aff, arg0_m24b45ce37f067aff, 4);
            }

            if (!local6_3_m24b45ce37f067aff) {
               if (!this.isValidFireLocation(arg1_m24b45ce37f067aff, arg2_m24b45ce37f067aff)) {
                  BlockPos local9_8_m24b45ce37f067aff = arg2_m24b45ce37f067aff.below();
                  if (!arg1_m24b45ce37f067aff.getBlockState(local9_8_m24b45ce37f067aff)
                        .isFaceSturdy(arg1_m24b45ce37f067aff, local9_8_m24b45ce37f067aff, Direction.UP)
                     || local7_4_m24b45ce37f067aff > 3) {
                     arg1_m24b45ce37f067aff.removeBlock(arg2_m24b45ce37f067aff, false);
                  }

                  return;
               }

               if (local7_4_m24b45ce37f067aff == 15
                  && arg3_m24b45ce37f067aff.nextInt(4) == 0
                  && !this.canBurn(arg1_m24b45ce37f067aff.getBlockState(arg2_m24b45ce37f067aff.below()))) {
                  arg1_m24b45ce37f067aff.removeBlock(arg2_m24b45ce37f067aff, false);
                  return;
               }
            }

            boolean local9_13_m24b45ce37f067aff = arg1_m24b45ce37f067aff.getBiome(arg2_m24b45ce37f067aff).is(BiomeTags.INCREASED_FIRE_BURNOUT);
            int local10_16_m24b45ce37f067aff = local9_13_m24b45ce37f067aff ? -50 : 0;
            this.checkBurnOut(
               arg1_m24b45ce37f067aff, arg2_m24b45ce37f067aff.east(), 300 + local10_16_m24b45ce37f067aff, arg3_m24b45ce37f067aff, local7_4_m24b45ce37f067aff
            );
            this.checkBurnOut(
               arg1_m24b45ce37f067aff, arg2_m24b45ce37f067aff.west(), 300 + local10_16_m24b45ce37f067aff, arg3_m24b45ce37f067aff, local7_4_m24b45ce37f067aff
            );
            this.checkBurnOut(
               arg1_m24b45ce37f067aff, arg2_m24b45ce37f067aff.below(), 250 + local10_16_m24b45ce37f067aff, arg3_m24b45ce37f067aff, local7_4_m24b45ce37f067aff
            );
            this.checkBurnOut(
               arg1_m24b45ce37f067aff, arg2_m24b45ce37f067aff.above(), 250 + local10_16_m24b45ce37f067aff, arg3_m24b45ce37f067aff, local7_4_m24b45ce37f067aff
            );
            this.checkBurnOut(
               arg1_m24b45ce37f067aff, arg2_m24b45ce37f067aff.north(), 300 + local10_16_m24b45ce37f067aff, arg3_m24b45ce37f067aff, local7_4_m24b45ce37f067aff
            );
            this.checkBurnOut(
               arg1_m24b45ce37f067aff, arg2_m24b45ce37f067aff.south(), 300 + local10_16_m24b45ce37f067aff, arg3_m24b45ce37f067aff, local7_4_m24b45ce37f067aff
            );
            BlockPos.MutableBlockPos local11_17_m24b45ce37f067aff = new BlockPos.MutableBlockPos();

            for (int local12_18_m24b45ce37f067aff = -1; local12_18_m24b45ce37f067aff <= 1; local12_18_m24b45ce37f067aff++) {
               for (int local13_19_m24b45ce37f067aff = -1; local13_19_m24b45ce37f067aff <= 1; local13_19_m24b45ce37f067aff++) {
                  for (int local14_20_m24b45ce37f067aff = -1; local14_20_m24b45ce37f067aff <= 4; local14_20_m24b45ce37f067aff++) {
                     if (local12_18_m24b45ce37f067aff != 0 || local14_20_m24b45ce37f067aff != 0 || local13_19_m24b45ce37f067aff != 0) {
                        int local15_22_m24b45ce37f067aff = 100;
                        if (local14_20_m24b45ce37f067aff > 1) {
                           local15_22_m24b45ce37f067aff += (local14_20_m24b45ce37f067aff - 1) * 100;
                        }

                        local11_17_m24b45ce37f067aff.setWithOffset(
                           arg2_m24b45ce37f067aff, local12_18_m24b45ce37f067aff, local14_20_m24b45ce37f067aff, local13_19_m24b45ce37f067aff
                        );
                        int local16_24_m24b45ce37f067aff = this.getIgniteOdds(arg1_m24b45ce37f067aff, local11_17_m24b45ce37f067aff);
                        if (local16_24_m24b45ce37f067aff > 0) {
                           int local17_25_m24b45ce37f067aff = (local16_24_m24b45ce37f067aff + 40 + arg1_m24b45ce37f067aff.getDifficulty().getId() * 7)
                              / (local7_4_m24b45ce37f067aff + 30);
                           if (local9_13_m24b45ce37f067aff) {
                              local17_25_m24b45ce37f067aff /= 2;
                           }

                           if (local17_25_m24b45ce37f067aff > 0
                              && arg3_m24b45ce37f067aff.nextInt(local15_22_m24b45ce37f067aff) <= local17_25_m24b45ce37f067aff
                              && (!arg1_m24b45ce37f067aff.isRaining() || !this.isNearRain(arg1_m24b45ce37f067aff, local11_17_m24b45ce37f067aff))) {
                              int local18_28_m24b45ce37f067aff = Math.min(15, local7_4_m24b45ce37f067aff + arg3_m24b45ce37f067aff.nextInt(5) / 4);
                              arg1_m24b45ce37f067aff.setBlock(
                                 local11_17_m24b45ce37f067aff,
                                 this.getStateWithAge(arg1_m24b45ce37f067aff, local11_17_m24b45ce37f067aff, local18_28_m24b45ce37f067aff),
                                 3
                              );
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   protected boolean canSurvive(BlockState arg0_m37d8da50920f7775, LevelReader arg1_m37d8da50920f7775, BlockPos arg2_m37d8da50920f7775) {
      BlockPos local4_1_m37d8da50920f7775 = arg2_m37d8da50920f7775.below();
      return arg1_m37d8da50920f7775.getBlockState(local4_1_m37d8da50920f7775).isFaceSturdy(arg1_m37d8da50920f7775, local4_1_m37d8da50920f7775, Direction.UP)
         || this.isValidFireLocation(arg1_m37d8da50920f7775, arg2_m37d8da50920f7775);
   }

   private int getBurnOdds(BlockState arg0_mc479ca12e934c940) {
      return arg0_mc479ca12e934c940.hasProperty(BlockStateProperties.WATERLOGGED) && arg0_mc479ca12e934c940.getValue(BlockStateProperties.WATERLOGGED)
         ? 0
         : this.burnOdds.getInt(arg0_mc479ca12e934c940.getBlock());
   }

   protected BlockState getStateForPlacement(BlockGetter arg0_m1a5396a1bb6be105, BlockPos arg1_m1a5396a1bb6be105) {
      BlockPos local3_1_m1a5396a1bb6be105 = arg1_m1a5396a1bb6be105.below();
      BlockState local4_2_m1a5396a1bb6be105 = arg0_m1a5396a1bb6be105.getBlockState(local3_1_m1a5396a1bb6be105);
      if (!this.canBurn(local4_2_m1a5396a1bb6be105)
         && !local4_2_m1a5396a1bb6be105.isFaceSturdy(arg0_m1a5396a1bb6be105, local3_1_m1a5396a1bb6be105, Direction.UP)) {
         BlockState local5_3_m1a5396a1bb6be105 = this.defaultBlockState();

         for (Direction local9_5_m1a5396a1bb6be105 : Direction.values()) {
            BooleanProperty local10_6_m1a5396a1bb6be105 = PROPERTY_BY_DIRECTION.get(local9_5_m1a5396a1bb6be105);
            if (local10_6_m1a5396a1bb6be105 != null) {
               local5_3_m1a5396a1bb6be105 = local5_3_m1a5396a1bb6be105.setValue(
                  local10_6_m1a5396a1bb6be105, this.canBurn(arg0_m1a5396a1bb6be105.getBlockState(arg1_m1a5396a1bb6be105.relative(local9_5_m1a5396a1bb6be105)))
               );
            }
         }

         return local5_3_m1a5396a1bb6be105;
      } else {
         return this.defaultBlockState();
      }
   }

   public FireBlock(BlockBehaviour.Properties arg0_me5228939fa940bc7) {
      super(arg0_me5228939fa940bc7, 1.0F);
      this.registerDefaultState(
         this.stateDefinition
            .any()
            .setValue(AGE, 0)
            .setValue(NORTH, false)
            .setValue(EAST, false)
            .setValue(SOUTH, false)
            .setValue(WEST, false)
            .setValue(UP, false)
      );
      this.shapesCache = ImmutableMap.copyOf(
         this.stateDefinition
            .getPossibleStates()
            .stream()
            .filter(arg0_mffa89d67592e5837 -> arg0_mffa89d67592e5837.getValue(AGE) == 0)
            .collect(Collectors.toMap(Function.identity(), FireBlock::calculateShape))
      );
   }

   private static int getFireTickDelay(RandomSource arg0_m57ae053fae2cf632) {
      return 30 + arg0_m57ae053fae2cf632.nextInt(10);
   }

   @Override
   public MapCodec<FireBlock> codec() {
      return CODEC;
   }

   @Override
   protected boolean canBurn(BlockState arg0_m337144148f2ce82c) {
      return this.getIgniteOdds(arg0_m337144148f2ce82c) > 0;
   }

   private int getIgniteOdds(BlockState arg0_me55cd5353baa6d29) {
      return arg0_me55cd5353baa6d29.hasProperty(BlockStateProperties.WATERLOGGED) && arg0_me55cd5353baa6d29.getValue(BlockStateProperties.WATERLOGGED)
         ? 0
         : this.igniteOdds.getInt(arg0_me55cd5353baa6d29.getBlock());
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m1808191df80256bb) {
      arg0_m1808191df80256bb.add(AGE, NORTH, EAST, SOUTH, WEST, UP);
   }

   private int getIgniteOdds(LevelReader arg0_m3e5ba34cdcbe41eb, BlockPos arg1_m3e5ba34cdcbe41eb) {
      if (!arg0_m3e5ba34cdcbe41eb.isEmptyBlock(arg1_m3e5ba34cdcbe41eb)) {
         return 0;
      }

      int local3_2_m3e5ba34cdcbe41eb = 0;

      for (Direction local7_4_m3e5ba34cdcbe41eb : Direction.values()) {
         BlockState local8_5_m3e5ba34cdcbe41eb = arg0_m3e5ba34cdcbe41eb.getBlockState(arg1_m3e5ba34cdcbe41eb.relative(local7_4_m3e5ba34cdcbe41eb));
         local3_2_m3e5ba34cdcbe41eb = Math.max(this.getIgniteOdds(local8_5_m3e5ba34cdcbe41eb), local3_2_m3e5ba34cdcbe41eb);
      }

      return local3_2_m3e5ba34cdcbe41eb;
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_mfb8a4ca912e9a8a6,
      LevelReader arg1_mfb8a4ca912e9a8a6,
      ScheduledTickAccess arg2_mfb8a4ca912e9a8a6,
      BlockPos arg3_mfb8a4ca912e9a8a6,
      Direction arg4_mfb8a4ca912e9a8a6,
      BlockPos arg5_mfb8a4ca912e9a8a6,
      BlockState arg6_mfb8a4ca912e9a8a6,
      RandomSource arg7_mfb8a4ca912e9a8a6
   ) {
      return this.canSurvive(arg0_mfb8a4ca912e9a8a6, arg1_mfb8a4ca912e9a8a6, arg3_mfb8a4ca912e9a8a6)
         ? this.getStateWithAge(arg1_mfb8a4ca912e9a8a6, arg3_mfb8a4ca912e9a8a6, arg0_mfb8a4ca912e9a8a6.getValue(AGE))
         : Blocks.AIR.defaultBlockState();
   }

   @Override
   protected void onPlace(
      BlockState arg0_m1cddae6ecff69010,
      Level arg1_m1cddae6ecff69010,
      BlockPos arg2_m1cddae6ecff69010,
      BlockState arg3_m1cddae6ecff69010,
      boolean arg4_m1cddae6ecff69010
   ) {
      super.onPlace(arg0_m1cddae6ecff69010, arg1_m1cddae6ecff69010, arg2_m1cddae6ecff69010, arg3_m1cddae6ecff69010, arg4_m1cddae6ecff69010);
      arg1_m1cddae6ecff69010.scheduleTick(arg2_m1cddae6ecff69010, this, getFireTickDelay(arg1_m1cddae6ecff69010.random));
   }

   private boolean isValidFireLocation(BlockGetter arg0_maff012568387f8c7, BlockPos arg1_maff012568387f8c7) {
      for (Direction local6_2_maff012568387f8c7 : Direction.values()) {
         if (this.canBurn(arg0_maff012568387f8c7.getBlockState(arg1_maff012568387f8c7.relative(local6_2_maff012568387f8c7)))) {
            return true;
         }
      }

      return false;
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_mde4fe9966943bf66) {
      return this.getStateForPlacement(arg0_mde4fe9966943bf66.getLevel(), arg0_mde4fe9966943bf66.getClickedPos());
   }

   public static void bootStrap() {
      FireBlock local0_0_mc0b6e98112d81399 = (FireBlock)Blocks.FIRE;
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.OAK_PLANKS, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.SPRUCE_PLANKS, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.BIRCH_PLANKS, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.JUNGLE_PLANKS, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.ACACIA_PLANKS, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.CHERRY_PLANKS, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.DARK_OAK_PLANKS, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.PALE_OAK_PLANKS, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.MANGROVE_PLANKS, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.BAMBOO_PLANKS, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.BAMBOO_MOSAIC, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.OAK_SLAB, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.SPRUCE_SLAB, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.BIRCH_SLAB, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.JUNGLE_SLAB, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.ACACIA_SLAB, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.CHERRY_SLAB, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.DARK_OAK_SLAB, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.PALE_OAK_SLAB, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.MANGROVE_SLAB, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.BAMBOO_SLAB, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.BAMBOO_MOSAIC_SLAB, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.OAK_FENCE_GATE, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.SPRUCE_FENCE_GATE, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.BIRCH_FENCE_GATE, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.JUNGLE_FENCE_GATE, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.ACACIA_FENCE_GATE, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.CHERRY_FENCE_GATE, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.DARK_OAK_FENCE_GATE, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.PALE_OAK_FENCE_GATE, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.MANGROVE_FENCE_GATE, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.BAMBOO_FENCE_GATE, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.OAK_FENCE, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.SPRUCE_FENCE, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.BIRCH_FENCE, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.JUNGLE_FENCE, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.ACACIA_FENCE, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.CHERRY_FENCE, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.DARK_OAK_FENCE, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.PALE_OAK_FENCE, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.MANGROVE_FENCE, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.BAMBOO_FENCE, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.OAK_STAIRS, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.BIRCH_STAIRS, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.SPRUCE_STAIRS, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.JUNGLE_STAIRS, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.ACACIA_STAIRS, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.CHERRY_STAIRS, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.DARK_OAK_STAIRS, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.PALE_OAK_STAIRS, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.MANGROVE_STAIRS, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.BAMBOO_STAIRS, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.BAMBOO_MOSAIC_STAIRS, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.OAK_LOG, 5, 5);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.SPRUCE_LOG, 5, 5);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.BIRCH_LOG, 5, 5);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.JUNGLE_LOG, 5, 5);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.ACACIA_LOG, 5, 5);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.CHERRY_LOG, 5, 5);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.PALE_OAK_LOG, 5, 5);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.DARK_OAK_LOG, 5, 5);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.MANGROVE_LOG, 5, 5);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.BAMBOO_BLOCK, 5, 5);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.STRIPPED_OAK_LOG, 5, 5);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.STRIPPED_SPRUCE_LOG, 5, 5);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.STRIPPED_BIRCH_LOG, 5, 5);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.STRIPPED_JUNGLE_LOG, 5, 5);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.STRIPPED_ACACIA_LOG, 5, 5);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.STRIPPED_CHERRY_LOG, 5, 5);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.STRIPPED_DARK_OAK_LOG, 5, 5);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.STRIPPED_PALE_OAK_LOG, 5, 5);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.STRIPPED_MANGROVE_LOG, 5, 5);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.STRIPPED_BAMBOO_BLOCK, 5, 5);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.STRIPPED_OAK_WOOD, 5, 5);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.STRIPPED_SPRUCE_WOOD, 5, 5);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.STRIPPED_BIRCH_WOOD, 5, 5);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.STRIPPED_JUNGLE_WOOD, 5, 5);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.STRIPPED_ACACIA_WOOD, 5, 5);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.STRIPPED_CHERRY_WOOD, 5, 5);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.STRIPPED_DARK_OAK_WOOD, 5, 5);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.STRIPPED_PALE_OAK_WOOD, 5, 5);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.STRIPPED_MANGROVE_WOOD, 5, 5);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.OAK_WOOD, 5, 5);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.SPRUCE_WOOD, 5, 5);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.BIRCH_WOOD, 5, 5);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.JUNGLE_WOOD, 5, 5);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.ACACIA_WOOD, 5, 5);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.CHERRY_WOOD, 5, 5);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.PALE_OAK_WOOD, 5, 5);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.DARK_OAK_WOOD, 5, 5);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.MANGROVE_WOOD, 5, 5);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.MANGROVE_ROOTS, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.OAK_LEAVES, 30, 60);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.SPRUCE_LEAVES, 30, 60);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.BIRCH_LEAVES, 30, 60);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.JUNGLE_LEAVES, 30, 60);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.ACACIA_LEAVES, 30, 60);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.CHERRY_LEAVES, 30, 60);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.DARK_OAK_LEAVES, 30, 60);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.PALE_OAK_LEAVES, 30, 60);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.MANGROVE_LEAVES, 30, 60);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.BOOKSHELF, 30, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.TNT, 15, 100);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.SHORT_GRASS, 60, 100);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.FERN, 60, 100);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.DEAD_BUSH, 60, 100);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.SUNFLOWER, 60, 100);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.LILAC, 60, 100);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.ROSE_BUSH, 60, 100);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.PEONY, 60, 100);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.TALL_GRASS, 60, 100);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.LARGE_FERN, 60, 100);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.DANDELION, 60, 100);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.POPPY, 60, 100);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.OPEN_EYEBLOSSOM, 60, 100);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.CLOSED_EYEBLOSSOM, 60, 100);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.BLUE_ORCHID, 60, 100);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.ALLIUM, 60, 100);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.AZURE_BLUET, 60, 100);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.RED_TULIP, 60, 100);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.ORANGE_TULIP, 60, 100);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.WHITE_TULIP, 60, 100);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.PINK_TULIP, 60, 100);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.OXEYE_DAISY, 60, 100);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.CORNFLOWER, 60, 100);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.LILY_OF_THE_VALLEY, 60, 100);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.TORCHFLOWER, 60, 100);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.PITCHER_PLANT, 60, 100);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.WITHER_ROSE, 60, 100);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.PINK_PETALS, 60, 100);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.WHITE_WOOL, 30, 60);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.ORANGE_WOOL, 30, 60);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.MAGENTA_WOOL, 30, 60);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.LIGHT_BLUE_WOOL, 30, 60);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.YELLOW_WOOL, 30, 60);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.LIME_WOOL, 30, 60);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.PINK_WOOL, 30, 60);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.GRAY_WOOL, 30, 60);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.LIGHT_GRAY_WOOL, 30, 60);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.CYAN_WOOL, 30, 60);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.PURPLE_WOOL, 30, 60);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.BLUE_WOOL, 30, 60);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.BROWN_WOOL, 30, 60);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.GREEN_WOOL, 30, 60);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.RED_WOOL, 30, 60);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.BLACK_WOOL, 30, 60);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.VINE, 15, 100);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.COAL_BLOCK, 5, 5);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.HAY_BLOCK, 60, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.TARGET, 15, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.WHITE_CARPET, 60, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.ORANGE_CARPET, 60, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.MAGENTA_CARPET, 60, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.LIGHT_BLUE_CARPET, 60, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.YELLOW_CARPET, 60, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.LIME_CARPET, 60, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.PINK_CARPET, 60, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.GRAY_CARPET, 60, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.LIGHT_GRAY_CARPET, 60, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.CYAN_CARPET, 60, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.PURPLE_CARPET, 60, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.BLUE_CARPET, 60, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.BROWN_CARPET, 60, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.GREEN_CARPET, 60, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.RED_CARPET, 60, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.BLACK_CARPET, 60, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.PALE_MOSS_BLOCK, 5, 100);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.PALE_MOSS_CARPET, 5, 100);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.PALE_HANGING_MOSS, 5, 100);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.DRIED_KELP_BLOCK, 30, 60);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.BAMBOO, 60, 60);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.SCAFFOLDING, 60, 60);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.LECTERN, 30, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.COMPOSTER, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.SWEET_BERRY_BUSH, 60, 100);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.BEEHIVE, 5, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.BEE_NEST, 30, 20);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.AZALEA_LEAVES, 30, 60);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.FLOWERING_AZALEA_LEAVES, 30, 60);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.CAVE_VINES, 15, 60);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.CAVE_VINES_PLANT, 15, 60);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.SPORE_BLOSSOM, 60, 100);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.AZALEA, 30, 60);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.FLOWERING_AZALEA, 30, 60);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.BIG_DRIPLEAF, 60, 100);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.BIG_DRIPLEAF_STEM, 60, 100);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.SMALL_DRIPLEAF, 60, 100);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.HANGING_ROOTS, 30, 60);
      local0_0_mc0b6e98112d81399.setFlammable(Blocks.GLOW_LICHEN, 15, 100);
   }

   public void setFlammable(Block arg0_m085c21956e9e1723, int arg1_m085c21956e9e1723, int arg2_m085c21956e9e1723) {
      this.igniteOdds.put(arg0_m085c21956e9e1723, arg1_m085c21956e9e1723);
      this.burnOdds.put(arg0_m085c21956e9e1723, arg2_m085c21956e9e1723);
   }

   protected boolean isNearRain(Level arg0_m2e4645048cbca946, BlockPos arg1_m2e4645048cbca946) {
      return arg0_m2e4645048cbca946.isRainingAt(arg1_m2e4645048cbca946)
         || arg0_m2e4645048cbca946.isRainingAt(arg1_m2e4645048cbca946.west())
         || arg0_m2e4645048cbca946.isRainingAt(arg1_m2e4645048cbca946.east())
         || arg0_m2e4645048cbca946.isRainingAt(arg1_m2e4645048cbca946.north())
         || arg0_m2e4645048cbca946.isRainingAt(arg1_m2e4645048cbca946.south());
   }

   private void checkBurnOut(
      Level arg0_mae9b0205093d40d7,
      BlockPos arg1_mae9b0205093d40d7,
      int arg2_mae9b0205093d40d7,
      RandomSource arg3_mae9b0205093d40d7,
      int arg4_mae9b0205093d40d7
   ) {
      int local6_1_mae9b0205093d40d7 = this.getBurnOdds(arg0_mae9b0205093d40d7.getBlockState(arg1_mae9b0205093d40d7));
      if (arg3_mae9b0205093d40d7.nextInt(arg2_mae9b0205093d40d7) < local6_1_mae9b0205093d40d7) {
         BlockState local7_2_mae9b0205093d40d7 = arg0_mae9b0205093d40d7.getBlockState(arg1_mae9b0205093d40d7);
         if (arg3_mae9b0205093d40d7.nextInt(arg4_mae9b0205093d40d7 + 10) < 5 && !arg0_mae9b0205093d40d7.isRainingAt(arg1_mae9b0205093d40d7)) {
            int local8_3_mae9b0205093d40d7 = Math.min(arg4_mae9b0205093d40d7 + arg3_mae9b0205093d40d7.nextInt(5) / 4, 15);
            arg0_mae9b0205093d40d7.setBlock(
               arg1_mae9b0205093d40d7, this.getStateWithAge(arg0_mae9b0205093d40d7, arg1_mae9b0205093d40d7, local8_3_mae9b0205093d40d7), 3
            );
         } else {
            arg0_mae9b0205093d40d7.removeBlock(arg1_mae9b0205093d40d7, false);
         }

         Block local8_7_mae9b0205093d40d7 = local7_2_mae9b0205093d40d7.getBlock();
         if (local8_7_mae9b0205093d40d7 instanceof TntBlock) {
            TntBlock.explode(arg0_mae9b0205093d40d7, arg1_mae9b0205093d40d7);
         }
      }
   }

   private static VoxelShape calculateShape(BlockState arg0_m0b2cac30f3190ec7) {
      VoxelShape local1_1_m0b2cac30f3190ec7 = Shapes.empty();
      if (arg0_m0b2cac30f3190ec7.getValue(UP)) {
         local1_1_m0b2cac30f3190ec7 = UP_AABB;
      }

      if (arg0_m0b2cac30f3190ec7.getValue(NORTH)) {
         local1_1_m0b2cac30f3190ec7 = Shapes.or(local1_1_m0b2cac30f3190ec7, NORTH_AABB);
      }

      if (arg0_m0b2cac30f3190ec7.getValue(SOUTH)) {
         local1_1_m0b2cac30f3190ec7 = Shapes.or(local1_1_m0b2cac30f3190ec7, SOUTH_AABB);
      }

      if (arg0_m0b2cac30f3190ec7.getValue(EAST)) {
         local1_1_m0b2cac30f3190ec7 = Shapes.or(local1_1_m0b2cac30f3190ec7, EAST_AABB);
      }

      if (arg0_m0b2cac30f3190ec7.getValue(WEST)) {
         local1_1_m0b2cac30f3190ec7 = Shapes.or(local1_1_m0b2cac30f3190ec7, WEST_AABB);
      }

      return local1_1_m0b2cac30f3190ec7.isEmpty() ? DOWN_AABB : local1_1_m0b2cac30f3190ec7;
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_ma48fdc60638ce0fe, BlockGetter arg1_ma48fdc60638ce0fe, BlockPos arg2_ma48fdc60638ce0fe, CollisionContext arg3_ma48fdc60638ce0fe
   ) {
      return this.shapesCache.get(arg0_ma48fdc60638ce0fe.setValue(AGE, 0));
   }
}
