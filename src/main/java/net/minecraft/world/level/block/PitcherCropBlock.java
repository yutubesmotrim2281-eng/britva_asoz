package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.item.ItemStack;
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
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class PitcherCropBlock extends DoublePlantBlock implements BonemealableBlock {
   public static final MapCodec<PitcherCropBlock> CODEC = simpleCodec(PitcherCropBlock::new);
   public static final IntegerProperty AGE = BlockStateProperties.AGE_4;
   public static final int MAX_AGE = 4;
   private static final int DOUBLE_PLANT_AGE_INTERSECTION = 3;
   private static final int BONEMEAL_INCREASE = 1;
   private static final VoxelShape FULL_UPPER_SHAPE = Block.box(3.0, 0.0, 3.0, 13.0, 15.0, 13.0);
   private static final VoxelShape FULL_LOWER_SHAPE = Block.box(3.0, -1.0, 3.0, 13.0, 16.0, 13.0);
   private static final VoxelShape COLLISION_SHAPE_BULB = Block.box(5.0, -1.0, 5.0, 11.0, 3.0, 11.0);
   private static final VoxelShape COLLISION_SHAPE_CROP = Block.box(3.0, -1.0, 3.0, 13.0, 5.0, 13.0);
   private static final VoxelShape[] UPPER_SHAPE_BY_AGE = new VoxelShape[]{Block.box(3.0, 0.0, 3.0, 13.0, 11.0, 13.0), FULL_UPPER_SHAPE};
   private static final VoxelShape[] LOWER_SHAPE_BY_AGE = new VoxelShape[]{
      COLLISION_SHAPE_BULB, Block.box(3.0, -1.0, 3.0, 13.0, 14.0, 13.0), FULL_LOWER_SHAPE, FULL_LOWER_SHAPE, FULL_LOWER_SHAPE
   };

   private static boolean canGrowInto(LevelReader arg0_meda0798978afaebb, BlockPos arg1_meda0798978afaebb) {
      BlockState local2_1_meda0798978afaebb = arg0_meda0798978afaebb.getBlockState(arg1_meda0798978afaebb);
      return local2_1_meda0798978afaebb.isAir() || local2_1_meda0798978afaebb.is(Blocks.PITCHER_CROP);
   }

   @Override
   public VoxelShape getCollisionShape(
      BlockState arg0_m0018940753c5a8fa, BlockGetter arg1_m0018940753c5a8fa, BlockPos arg2_m0018940753c5a8fa, CollisionContext arg3_m0018940753c5a8fa
   ) {
      if (arg0_m0018940753c5a8fa.getValue(AGE) == 0) {
         return COLLISION_SHAPE_BULB;
      } else {
         return arg0_m0018940753c5a8fa.getValue(HALF) == DoubleBlockHalf.LOWER
            ? COLLISION_SHAPE_CROP
            : super.getCollisionShape(arg0_m0018940753c5a8fa, arg1_m0018940753c5a8fa, arg2_m0018940753c5a8fa, arg3_m0018940753c5a8fa);
      }
   }

   @Override
   public boolean canSurvive(BlockState arg0_m8e8b7275944d2703, LevelReader arg1_m8e8b7275944d2703, BlockPos arg2_m8e8b7275944d2703) {
      return isLower(arg0_m8e8b7275944d2703) && !sufficientLight(arg1_m8e8b7275944d2703, arg2_m8e8b7275944d2703)
         ? false
         : super.canSurvive(arg0_m8e8b7275944d2703, arg1_m8e8b7275944d2703, arg2_m8e8b7275944d2703);
   }

   @Override
   public boolean canBeReplaced(BlockState arg0_m6be7c1ddf8305476, BlockPlaceContext arg1_m6be7c1ddf8305476) {
      return false;
   }

   private static boolean isLower(BlockState arg0_m17fb50c4a61411ab) {
      return arg0_m17fb50c4a61411ab.is(Blocks.PITCHER_CROP) && arg0_m17fb50c4a61411ab.getValue(HALF) == DoubleBlockHalf.LOWER;
   }

   @Override
   protected boolean mayPlaceOn(BlockState arg0_m09c039a660b2a92d, BlockGetter arg1_m09c039a660b2a92d, BlockPos arg2_m09c039a660b2a92d) {
      return arg0_m09c039a660b2a92d.is(Blocks.FARMLAND);
   }

   @Override
   public VoxelShape getShape(
      BlockState arg0_mf5322681725ee27c, BlockGetter arg1_mf5322681725ee27c, BlockPos arg2_mf5322681725ee27c, CollisionContext arg3_mf5322681725ee27c
   ) {
      return arg0_mf5322681725ee27c.getValue(HALF) == DoubleBlockHalf.UPPER
         ? UPPER_SHAPE_BY_AGE[Math.min(Math.abs(4 - (arg0_mf5322681725ee27c.getValue(AGE) + 1)), UPPER_SHAPE_BY_AGE.length - 1)]
         : LOWER_SHAPE_BY_AGE[arg0_mf5322681725ee27c.getValue(AGE)];
   }

   @Nullable
   private PitcherCropBlock.PosAndState getLowerHalf(LevelReader arg0_m589d08651c1f8d71, BlockPos arg1_m589d08651c1f8d71, BlockState arg2_m589d08651c1f8d71) {
      if (isLower(arg2_m589d08651c1f8d71)) {
         return new PitcherCropBlock.PosAndState(arg1_m589d08651c1f8d71, arg2_m589d08651c1f8d71);
      }

      BlockPos local4_2_m589d08651c1f8d71 = arg1_m589d08651c1f8d71.below();
      BlockState local5_3_m589d08651c1f8d71 = arg0_m589d08651c1f8d71.getBlockState(local4_2_m589d08651c1f8d71);
      return isLower(local5_3_m589d08651c1f8d71) ? new PitcherCropBlock.PosAndState(local4_2_m589d08651c1f8d71, local5_3_m589d08651c1f8d71) : null;
   }

   private boolean canGrow(LevelReader arg0_m863e1b14c0d43a8c, BlockPos arg1_m863e1b14c0d43a8c, BlockState arg2_m863e1b14c0d43a8c, int arg3_m863e1b14c0d43a8c) {
      return !this.isMaxAge(arg2_m863e1b14c0d43a8c)
         && sufficientLight(arg0_m863e1b14c0d43a8c, arg1_m863e1b14c0d43a8c)
         && (!isDouble(arg3_m863e1b14c0d43a8c) || canGrowInto(arg0_m863e1b14c0d43a8c, arg1_m863e1b14c0d43a8c.above()));
   }

   private void grow(ServerLevel arg0_mc5d37c289f411e5d, BlockState arg1_mc5d37c289f411e5d, BlockPos arg2_mc5d37c289f411e5d, int arg3_mc5d37c289f411e5d) {
      int local5_1_mc5d37c289f411e5d = Math.min(arg1_mc5d37c289f411e5d.getValue(AGE) + arg3_mc5d37c289f411e5d, 4);
      if (this.canGrow(arg0_mc5d37c289f411e5d, arg2_mc5d37c289f411e5d, arg1_mc5d37c289f411e5d, local5_1_mc5d37c289f411e5d)) {
         BlockState local6_2_mc5d37c289f411e5d = arg1_mc5d37c289f411e5d.setValue(AGE, local5_1_mc5d37c289f411e5d);
         arg0_mc5d37c289f411e5d.setBlock(arg2_mc5d37c289f411e5d, local6_2_mc5d37c289f411e5d, 2);
         if (isDouble(local5_1_mc5d37c289f411e5d)) {
            arg0_mc5d37c289f411e5d.setBlock(arg2_mc5d37c289f411e5d.above(), local6_2_mc5d37c289f411e5d.setValue(HALF, DoubleBlockHalf.UPPER), 3);
         }
      }
   }

   @Override
   public boolean isBonemealSuccess(
      Level arg0_m5dbb2a4c91ed8427, RandomSource arg1_m5dbb2a4c91ed8427, BlockPos arg2_m5dbb2a4c91ed8427, BlockState arg3_m5dbb2a4c91ed8427
   ) {
      return true;
   }

   @Override
   public boolean isValidBonemealTarget(LevelReader arg0_m1ae07fc3433d3a21, BlockPos arg1_m1ae07fc3433d3a21, BlockState arg2_m1ae07fc3433d3a21) {
      PitcherCropBlock.PosAndState local4_1_m1ae07fc3433d3a21 = this.getLowerHalf(arg0_m1ae07fc3433d3a21, arg1_m1ae07fc3433d3a21, arg2_m1ae07fc3433d3a21);
      return local4_1_m1ae07fc3433d3a21 == null
         ? false
         : this.canGrow(
            arg0_m1ae07fc3433d3a21, local4_1_m1ae07fc3433d3a21.pos, local4_1_m1ae07fc3433d3a21.state, local4_1_m1ae07fc3433d3a21.state.getValue(AGE) + 1
         );
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m7eaaaa39d09bb3c5) {
      return this.defaultBlockState();
   }

   @Override
   public void entityInside(BlockState arg0_me207affdd58082c7, Level arg1_me207affdd58082c7, BlockPos arg2_me207affdd58082c7, Entity arg3_me207affdd58082c7) {
      if (arg1_me207affdd58082c7 instanceof ServerLevel local5_1_me207affdd58082c7
         && arg3_me207affdd58082c7 instanceof Ravager
         && local5_1_me207affdd58082c7.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
         local5_1_me207affdd58082c7.destroyBlock(arg2_me207affdd58082c7, true, arg3_me207affdd58082c7);
      }

      super.entityInside(arg0_me207affdd58082c7, arg1_me207affdd58082c7, arg2_me207affdd58082c7, arg3_me207affdd58082c7);
   }

   public PitcherCropBlock(BlockBehaviour.Properties arg0_m260333411f3d907f) {
      super(arg0_m260333411f3d907f);
   }

   private static boolean sufficientLight(LevelReader arg0_mb37d38be1491a54b, BlockPos arg1_mb37d38be1491a54b) {
      return CropBlock.hasSufficientLight(arg0_mb37d38be1491a54b, arg1_mb37d38be1491a54b);
   }

   @Override
   public MapCodec<PitcherCropBlock> codec() {
      return CODEC;
   }

   private static boolean isDouble(int arg0_m6c52d730e1fc1c32) {
      return arg0_m6c52d730e1fc1c32 >= 3;
   }

   @Override
   public void performBonemeal(
      ServerLevel arg0_mcdfdfb05e5654179, RandomSource arg1_mcdfdfb05e5654179, BlockPos arg2_mcdfdfb05e5654179, BlockState arg3_mcdfdfb05e5654179
   ) {
      PitcherCropBlock.PosAndState local5_1_mcdfdfb05e5654179 = this.getLowerHalf(arg0_mcdfdfb05e5654179, arg2_mcdfdfb05e5654179, arg3_mcdfdfb05e5654179);
      if (local5_1_mcdfdfb05e5654179 != null) {
         this.grow(arg0_mcdfdfb05e5654179, local5_1_mcdfdfb05e5654179.state, local5_1_mcdfdfb05e5654179.pos, 1);
      }
   }

   private boolean isMaxAge(BlockState arg0_mc92d88a2cdce59e4) {
      return arg0_mc92d88a2cdce59e4.getValue(AGE) >= 4;
   }

   @Override
   public BlockState updateShape(
      BlockState arg0_mdae36728af034ac9,
      LevelReader arg1_mdae36728af034ac9,
      ScheduledTickAccess arg2_mdae36728af034ac9,
      BlockPos arg3_mdae36728af034ac9,
      Direction arg4_mdae36728af034ac9,
      BlockPos arg5_mdae36728af034ac9,
      BlockState arg6_mdae36728af034ac9,
      RandomSource arg7_mdae36728af034ac9
   ) {
      if (isDouble(arg0_mdae36728af034ac9.getValue(AGE))) {
         return super.updateShape(
            arg0_mdae36728af034ac9,
            arg1_mdae36728af034ac9,
            arg2_mdae36728af034ac9,
            arg3_mdae36728af034ac9,
            arg4_mdae36728af034ac9,
            arg5_mdae36728af034ac9,
            arg6_mdae36728af034ac9,
            arg7_mdae36728af034ac9
         );
      } else {
         return arg0_mdae36728af034ac9.canSurvive(arg1_mdae36728af034ac9, arg3_mdae36728af034ac9) ? arg0_mdae36728af034ac9 : Blocks.AIR.defaultBlockState();
      }
   }

   @Override
   public boolean isRandomlyTicking(BlockState arg0_m8f6bbf449a65ef8b) {
      return arg0_m8f6bbf449a65ef8b.getValue(HALF) == DoubleBlockHalf.LOWER && !this.isMaxAge(arg0_m8f6bbf449a65ef8b);
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m595738640d1b86d1) {
      arg0_m595738640d1b86d1.add(AGE);
      super.createBlockStateDefinition(arg0_m595738640d1b86d1);
   }

   @Override
   public void randomTick(
      BlockState arg0_m31aca6b69b572745, ServerLevel arg1_m31aca6b69b572745, BlockPos arg2_m31aca6b69b572745, RandomSource arg3_m31aca6b69b572745
   ) {
      float local5_1_m31aca6b69b572745 = CropBlock.getGrowthSpeed(this, arg1_m31aca6b69b572745, arg2_m31aca6b69b572745);
      boolean local6_4_m31aca6b69b572745 = arg3_m31aca6b69b572745.nextInt((int)(25.0F / local5_1_m31aca6b69b572745) + 1) == 0;
      if (local6_4_m31aca6b69b572745) {
         this.grow(arg1_m31aca6b69b572745, arg0_m31aca6b69b572745, arg2_m31aca6b69b572745, 1);
      }
   }

   @Override
   public void setPlacedBy(
      Level arg0_m8e143b23968a6325,
      BlockPos arg1_m8e143b23968a6325,
      BlockState arg2_m8e143b23968a6325,
      LivingEntity arg3_m8e143b23968a6325,
      ItemStack arg4_m8e143b23968a6325
   ) {
   }

   record PosAndState(BlockPos pos, BlockState state) {
   }
}
