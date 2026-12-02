package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BrewingStandBlock extends BaseEntityBlock {
   public static final MapCodec<BrewingStandBlock> CODEC = simpleCodec(BrewingStandBlock::new);
   public static final BooleanProperty[] HAS_BOTTLE = new BooleanProperty[]{
      BlockStateProperties.HAS_BOTTLE_0, BlockStateProperties.HAS_BOTTLE_1, BlockStateProperties.HAS_BOTTLE_2
   };
   protected static final VoxelShape SHAPE = Shapes.or(Block.box(1.0, 0.0, 1.0, 15.0, 2.0, 15.0), Block.box(7.0, 0.0, 7.0, 9.0, 14.0, 9.0));

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_me21208ee2a04e8ba) {
      arg0_me21208ee2a04e8ba.add(HAS_BOTTLE[0], HAS_BOTTLE[1], HAS_BOTTLE[2]);
   }

   @Override
   public void animateTick(
      BlockState arg0_m150f34b88cd32b5d, Level arg1_m150f34b88cd32b5d, BlockPos arg2_m150f34b88cd32b5d, RandomSource arg3_m150f34b88cd32b5d
   ) {
      double local5_1_m150f34b88cd32b5d = arg2_m150f34b88cd32b5d.getX() + 0.4 + arg3_m150f34b88cd32b5d.nextFloat() * 0.2;
      double local7_2_m150f34b88cd32b5d = arg2_m150f34b88cd32b5d.getY() + 0.7 + arg3_m150f34b88cd32b5d.nextFloat() * 0.3;
      double local9_3_m150f34b88cd32b5d = arg2_m150f34b88cd32b5d.getZ() + 0.4 + arg3_m150f34b88cd32b5d.nextFloat() * 0.2;
      arg1_m150f34b88cd32b5d.addParticle(ParticleTypes.SMOKE, local5_1_m150f34b88cd32b5d, local7_2_m150f34b88cd32b5d, local9_3_m150f34b88cd32b5d, 0.0, 0.0, 0.0);
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_me708715ed6e16593, PathComputationType arg1_me708715ed6e16593) {
      return false;
   }

   @Override
   protected void onRemove(
      BlockState arg0_mee3582493ebd86ae,
      Level arg1_mee3582493ebd86ae,
      BlockPos arg2_mee3582493ebd86ae,
      BlockState arg3_mee3582493ebd86ae,
      boolean arg4_mee3582493ebd86ae
   ) {
      Containers.dropContentsOnDestroy(arg0_mee3582493ebd86ae, arg3_mee3582493ebd86ae, arg1_mee3582493ebd86ae, arg2_mee3582493ebd86ae);
      super.onRemove(arg0_mee3582493ebd86ae, arg1_mee3582493ebd86ae, arg2_mee3582493ebd86ae, arg3_mee3582493ebd86ae, arg4_mee3582493ebd86ae);
   }

   @Nullable
   @Override
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
      Level arg0_m84d5fdeb5d478884, BlockState arg1_m84d5fdeb5d478884, BlockEntityType<T> arg2_m84d5fdeb5d478884
   ) {
      return arg0_m84d5fdeb5d478884.isClientSide
         ? null
         : createTickerHelper(arg2_m84d5fdeb5d478884, BlockEntityType.BREWING_STAND, BrewingStandBlockEntity::serverTick);
   }

   @Override
   public MapCodec<BrewingStandBlock> codec() {
      return CODEC;
   }

   @Override
   protected int getAnalogOutputSignal(BlockState arg0_m1eba1f79cce5684f, Level arg1_m1eba1f79cce5684f, BlockPos arg2_m1eba1f79cce5684f) {
      return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(arg1_m1eba1f79cce5684f.getBlockEntity(arg2_m1eba1f79cce5684f));
   }

   public BrewingStandBlock(BlockBehaviour.Properties arg0_m520c3617042dcfb4) {
      super(arg0_m520c3617042dcfb4);
      this.registerDefaultState(this.stateDefinition.any().setValue(HAS_BOTTLE[0], false).setValue(HAS_BOTTLE[1], false).setValue(HAS_BOTTLE[2], false));
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos arg0_md1f76184e2580e8e, BlockState arg1_md1f76184e2580e8e) {
      return new BrewingStandBlockEntity(arg0_md1f76184e2580e8e, arg1_md1f76184e2580e8e);
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_m3345ad003ff44719,
      Level arg1_m3345ad003ff44719,
      BlockPos arg2_m3345ad003ff44719,
      Player arg3_m3345ad003ff44719,
      BlockHitResult arg4_m3345ad003ff44719
   ) {
      if (!arg1_m3345ad003ff44719.isClientSide
         && arg1_m3345ad003ff44719.getBlockEntity(arg2_m3345ad003ff44719) instanceof BrewingStandBlockEntity local6_1_m3345ad003ff44719) {
         arg3_m3345ad003ff44719.openMenu(local6_1_m3345ad003ff44719);
         arg3_m3345ad003ff44719.awardStat(Stats.INTERACT_WITH_BREWINGSTAND);
      }

      return InteractionResult.SUCCESS;
   }

   @Override
   protected boolean hasAnalogOutputSignal(BlockState arg0_m9dbd0bd3f149ffe5) {
      return true;
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_mf63a877f85adeb5e, BlockGetter arg1_mf63a877f85adeb5e, BlockPos arg2_mf63a877f85adeb5e, CollisionContext arg3_mf63a877f85adeb5e
   ) {
      return SHAPE;
   }
}
