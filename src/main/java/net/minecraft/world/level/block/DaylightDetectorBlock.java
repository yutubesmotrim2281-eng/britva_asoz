package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.DaylightDetectorBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class DaylightDetectorBlock extends BaseEntityBlock {
   public static final MapCodec<DaylightDetectorBlock> CODEC = simpleCodec(DaylightDetectorBlock::new);
   public static final IntegerProperty POWER = BlockStateProperties.POWER;
   public static final BooleanProperty INVERTED = BlockStateProperties.INVERTED;
   protected static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 6.0, 16.0);

   @Override
   protected boolean isSignalSource(BlockState arg0_mab56e0f138320282) {
      return true;
   }

   @Nullable
   @Override
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
      Level arg0_mb695381a9fbbe0bd, BlockState arg1_mb695381a9fbbe0bd, BlockEntityType<T> arg2_mb695381a9fbbe0bd
   ) {
      return !arg0_mb695381a9fbbe0bd.isClientSide && arg0_mb695381a9fbbe0bd.dimensionType().hasSkyLight()
         ? createTickerHelper(arg2_mb695381a9fbbe0bd, BlockEntityType.DAYLIGHT_DETECTOR, DaylightDetectorBlock::tickEntity)
         : null;
   }

   @Override
   protected boolean useShapeForLightOcclusion(BlockState arg0_m83d9a7f8e5fa1039) {
      return true;
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m37ca5623980d3f02, BlockGetter arg1_m37ca5623980d3f02, BlockPos arg2_m37ca5623980d3f02, CollisionContext arg3_m37ca5623980d3f02
   ) {
      return SHAPE;
   }

   private static void updateSignalStrength(BlockState arg0_m9cbc429a09bb04a9, Level arg1_m9cbc429a09bb04a9, BlockPos arg2_m9cbc429a09bb04a9) {
      int local3_1_m9cbc429a09bb04a9 = arg1_m9cbc429a09bb04a9.getBrightness(LightLayer.SKY, arg2_m9cbc429a09bb04a9) - arg1_m9cbc429a09bb04a9.getSkyDarken();
      float local4_2_m9cbc429a09bb04a9 = arg1_m9cbc429a09bb04a9.getSunAngle(1.0F);
      boolean local5_3_m9cbc429a09bb04a9 = arg0_m9cbc429a09bb04a9.getValue(INVERTED);
      if (local5_3_m9cbc429a09bb04a9) {
         local3_1_m9cbc429a09bb04a9 = 15 - local3_1_m9cbc429a09bb04a9;
      } else if (local3_1_m9cbc429a09bb04a9 > 0) {
         float local6_7_m9cbc429a09bb04a9 = local4_2_m9cbc429a09bb04a9 < (float) Math.PI ? 0.0F : (float) (Math.PI * 2);
         local4_2_m9cbc429a09bb04a9 += (local6_7_m9cbc429a09bb04a9 - local4_2_m9cbc429a09bb04a9) * 0.2F;
         local3_1_m9cbc429a09bb04a9 = Math.round(local3_1_m9cbc429a09bb04a9 * Mth.cos(local4_2_m9cbc429a09bb04a9));
      }

      local3_1_m9cbc429a09bb04a9 = Mth.clamp(local3_1_m9cbc429a09bb04a9, 0, 15);
      if (arg0_m9cbc429a09bb04a9.getValue(POWER) != local3_1_m9cbc429a09bb04a9) {
         arg1_m9cbc429a09bb04a9.setBlock(arg2_m9cbc429a09bb04a9, arg0_m9cbc429a09bb04a9.setValue(POWER, local3_1_m9cbc429a09bb04a9), 3);
      }
   }

   @Override
   public MapCodec<DaylightDetectorBlock> codec() {
      return CODEC;
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos arg0_mc976ed2ccd11d59f, BlockState arg1_mc976ed2ccd11d59f) {
      return new DaylightDetectorBlockEntity(arg0_mc976ed2ccd11d59f, arg1_mc976ed2ccd11d59f);
   }

   @Override
   protected int getSignal(
      BlockState arg0_m91a449c85ec84857, BlockGetter arg1_m91a449c85ec84857, BlockPos arg2_m91a449c85ec84857, Direction arg3_m91a449c85ec84857
   ) {
      return arg0_m91a449c85ec84857.getValue(POWER);
   }

   public DaylightDetectorBlock(BlockBehaviour.Properties arg0_m15201324e98d1311) {
      super(arg0_m15201324e98d1311);
      this.registerDefaultState(this.stateDefinition.any().setValue(POWER, 0).setValue(INVERTED, false));
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m25cc5c7479b8825c) {
      arg0_m25cc5c7479b8825c.add(POWER, INVERTED);
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_me9ca1aa746f59f04,
      Level arg1_me9ca1aa746f59f04,
      BlockPos arg2_me9ca1aa746f59f04,
      Player arg3_me9ca1aa746f59f04,
      BlockHitResult arg4_me9ca1aa746f59f04
   ) {
      if (!arg3_me9ca1aa746f59f04.mayBuild()) {
         return super.useWithoutItem(arg0_me9ca1aa746f59f04, arg1_me9ca1aa746f59f04, arg2_me9ca1aa746f59f04, arg3_me9ca1aa746f59f04, arg4_me9ca1aa746f59f04);
      }

      if (!arg1_me9ca1aa746f59f04.isClientSide) {
         BlockState local6_2_me9ca1aa746f59f04 = arg0_me9ca1aa746f59f04.cycle(INVERTED);
         arg1_me9ca1aa746f59f04.setBlock(arg2_me9ca1aa746f59f04, local6_2_me9ca1aa746f59f04, 2);
         arg1_me9ca1aa746f59f04.gameEvent(
            GameEvent.BLOCK_CHANGE, arg2_me9ca1aa746f59f04, GameEvent.Context.of(arg3_me9ca1aa746f59f04, local6_2_me9ca1aa746f59f04)
         );
         updateSignalStrength(local6_2_me9ca1aa746f59f04, arg1_me9ca1aa746f59f04, arg2_me9ca1aa746f59f04);
      }

      return InteractionResult.SUCCESS;
   }

   private static void tickEntity(
      Level arg0_m7f41510014823138, BlockPos arg1_m7f41510014823138, BlockState arg2_m7f41510014823138, DaylightDetectorBlockEntity arg3_m7f41510014823138
   ) {
      if (arg0_m7f41510014823138.getGameTime() % 20L == 0L) {
         updateSignalStrength(arg2_m7f41510014823138, arg0_m7f41510014823138, arg1_m7f41510014823138);
      }
   }
}
