package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.piston.MovingPistonBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class FarmBlock extends Block {
   public static final MapCodec<FarmBlock> CODEC = simpleCodec(FarmBlock::new);
   public static final IntegerProperty MOISTURE = BlockStateProperties.MOISTURE;
   protected static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 15.0, 16.0);
   public static final int MAX_MOISTURE = 7;

   @Override
   public void fallOn(
      Level arg0_m97f64fa219ec6aa2,
      BlockState arg1_m97f64fa219ec6aa2,
      BlockPos arg2_m97f64fa219ec6aa2,
      Entity arg3_m97f64fa219ec6aa2,
      float arg4_m97f64fa219ec6aa2
   ) {
      if (arg0_m97f64fa219ec6aa2 instanceof ServerLevel local6_1_m97f64fa219ec6aa2
         && arg0_m97f64fa219ec6aa2.random.nextFloat() < arg4_m97f64fa219ec6aa2 - 0.5F
         && arg3_m97f64fa219ec6aa2 instanceof LivingEntity
         && (arg3_m97f64fa219ec6aa2 instanceof Player || local6_1_m97f64fa219ec6aa2.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING))
         && arg3_m97f64fa219ec6aa2.getBbWidth() * arg3_m97f64fa219ec6aa2.getBbWidth() * arg3_m97f64fa219ec6aa2.getBbHeight() > 0.512F) {
         turnToDirt(arg3_m97f64fa219ec6aa2, arg1_m97f64fa219ec6aa2, arg0_m97f64fa219ec6aa2, arg2_m97f64fa219ec6aa2);
      }

      super.fallOn(arg0_m97f64fa219ec6aa2, arg1_m97f64fa219ec6aa2, arg2_m97f64fa219ec6aa2, arg3_m97f64fa219ec6aa2, arg4_m97f64fa219ec6aa2);
   }

   @Override
   protected boolean canSurvive(BlockState arg0_m97c73d8fb3c16028, LevelReader arg1_m97c73d8fb3c16028, BlockPos arg2_m97c73d8fb3c16028) {
      BlockState local4_1_m97c73d8fb3c16028 = arg1_m97c73d8fb3c16028.getBlockState(arg2_m97c73d8fb3c16028.above());
      return !local4_1_m97c73d8fb3c16028.isSolid()
         || local4_1_m97c73d8fb3c16028.getBlock() instanceof FenceGateBlock
         || local4_1_m97c73d8fb3c16028.getBlock() instanceof MovingPistonBlock;
   }

   private static boolean isNearWater(LevelReader arg0_m6867087cbe09a5d6, BlockPos arg1_m6867087cbe09a5d6) {
      for (BlockPos local3_2_m6867087cbe09a5d6 : BlockPos.betweenClosed(arg1_m6867087cbe09a5d6.offset(-4, 0, -4), arg1_m6867087cbe09a5d6.offset(4, 1, 4))) {
         if (arg0_m6867087cbe09a5d6.getFluidState(local3_2_m6867087cbe09a5d6).is(FluidTags.WATER)) {
            return true;
         }
      }

      return false;
   }

   private static boolean shouldMaintainFarmland(BlockGetter arg0_me5ef830e3b8eeb79, BlockPos arg1_me5ef830e3b8eeb79) {
      return arg0_me5ef830e3b8eeb79.getBlockState(arg1_me5ef830e3b8eeb79.above()).is(BlockTags.MAINTAINS_FARMLAND);
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_mf8208f652af432ed,
      LevelReader arg1_mf8208f652af432ed,
      ScheduledTickAccess arg2_mf8208f652af432ed,
      BlockPos arg3_mf8208f652af432ed,
      Direction arg4_mf8208f652af432ed,
      BlockPos arg5_mf8208f652af432ed,
      BlockState arg6_mf8208f652af432ed,
      RandomSource arg7_mf8208f652af432ed
   ) {
      if (arg4_mf8208f652af432ed == Direction.UP && !arg0_mf8208f652af432ed.canSurvive(arg1_mf8208f652af432ed, arg3_mf8208f652af432ed)) {
         arg2_mf8208f652af432ed.scheduleTick(arg3_mf8208f652af432ed, this, 1);
      }

      return super.updateShape(
         arg0_mf8208f652af432ed,
         arg1_mf8208f652af432ed,
         arg2_mf8208f652af432ed,
         arg3_mf8208f652af432ed,
         arg4_mf8208f652af432ed,
         arg5_mf8208f652af432ed,
         arg6_mf8208f652af432ed,
         arg7_mf8208f652af432ed
      );
   }

   @Override
   protected void randomTick(
      BlockState arg0_m2be58bb3290eb38e, ServerLevel arg1_m2be58bb3290eb38e, BlockPos arg2_m2be58bb3290eb38e, RandomSource arg3_m2be58bb3290eb38e
   ) {
      int local5_1_m2be58bb3290eb38e = arg0_m2be58bb3290eb38e.getValue(MOISTURE);
      if (!isNearWater(arg1_m2be58bb3290eb38e, arg2_m2be58bb3290eb38e) && !arg1_m2be58bb3290eb38e.isRainingAt(arg2_m2be58bb3290eb38e.above())) {
         if (local5_1_m2be58bb3290eb38e > 0) {
            arg1_m2be58bb3290eb38e.setBlock(arg2_m2be58bb3290eb38e, arg0_m2be58bb3290eb38e.setValue(MOISTURE, local5_1_m2be58bb3290eb38e - 1), 2);
         } else if (!shouldMaintainFarmland(arg1_m2be58bb3290eb38e, arg2_m2be58bb3290eb38e)) {
            turnToDirt(null, arg0_m2be58bb3290eb38e, arg1_m2be58bb3290eb38e, arg2_m2be58bb3290eb38e);
         }
      } else if (local5_1_m2be58bb3290eb38e < 7) {
         arg1_m2be58bb3290eb38e.setBlock(arg2_m2be58bb3290eb38e, arg0_m2be58bb3290eb38e.setValue(MOISTURE, 7), 2);
      }
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_m1794e8cf57186556, PathComputationType arg1_m1794e8cf57186556) {
      return false;
   }

   protected FarmBlock(BlockBehaviour.Properties arg0_m3d17074ed188ed01) {
      super(arg0_m3d17074ed188ed01);
      this.registerDefaultState(this.stateDefinition.any().setValue(MOISTURE, 0));
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_mb1c216a366bc8d87) {
      return !this.defaultBlockState().canSurvive(arg0_mb1c216a366bc8d87.getLevel(), arg0_mb1c216a366bc8d87.getClickedPos())
         ? Blocks.DIRT.defaultBlockState()
         : super.getStateForPlacement(arg0_mb1c216a366bc8d87);
   }

   @Override
   public MapCodec<FarmBlock> codec() {
      return CODEC;
   }

   @Override
   protected void tick(
      BlockState arg0_m8e1516ae14b2f1bb, ServerLevel arg1_m8e1516ae14b2f1bb, BlockPos arg2_m8e1516ae14b2f1bb, RandomSource arg3_m8e1516ae14b2f1bb
   ) {
      if (!arg0_m8e1516ae14b2f1bb.canSurvive(arg1_m8e1516ae14b2f1bb, arg2_m8e1516ae14b2f1bb)) {
         turnToDirt(null, arg0_m8e1516ae14b2f1bb, arg1_m8e1516ae14b2f1bb, arg2_m8e1516ae14b2f1bb);
      }
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m1e64aa7e5ad58786) {
      arg0_m1e64aa7e5ad58786.add(MOISTURE);
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m126b194ef01141e9, BlockGetter arg1_m126b194ef01141e9, BlockPos arg2_m126b194ef01141e9, CollisionContext arg3_m126b194ef01141e9
   ) {
      return SHAPE;
   }

   public static void turnToDirt(
      @Nullable Entity arg0_m02ec26d118d7d1ce, BlockState arg1_m02ec26d118d7d1ce, Level arg2_m02ec26d118d7d1ce, BlockPos arg3_m02ec26d118d7d1ce
   ) {
      BlockState local4_1_m02ec26d118d7d1ce = pushEntitiesUp(
         arg1_m02ec26d118d7d1ce, Blocks.DIRT.defaultBlockState(), arg2_m02ec26d118d7d1ce, arg3_m02ec26d118d7d1ce
      );
      arg2_m02ec26d118d7d1ce.setBlockAndUpdate(arg3_m02ec26d118d7d1ce, local4_1_m02ec26d118d7d1ce);
      arg2_m02ec26d118d7d1ce.gameEvent(GameEvent.BLOCK_CHANGE, arg3_m02ec26d118d7d1ce, GameEvent.Context.of(arg0_m02ec26d118d7d1ce, local4_1_m02ec26d118d7d1ce));
   }

   @Override
   protected boolean useShapeForLightOcclusion(BlockState arg0_m4721efb9d2e7f6b0) {
      return true;
   }
}
