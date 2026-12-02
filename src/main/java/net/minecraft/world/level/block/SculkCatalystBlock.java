package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.SculkCatalystBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public class SculkCatalystBlock extends BaseEntityBlock {
   public static final MapCodec<SculkCatalystBlock> CODEC = simpleCodec(SculkCatalystBlock::new);
   public static final BooleanProperty PULSE = BlockStateProperties.BLOOM;
   private final IntProvider xpRange = ConstantInt.of(5);

   public SculkCatalystBlock(BlockBehaviour.Properties arg0_m5e164fa296edcf56) {
      super(arg0_m5e164fa296edcf56);
      this.registerDefaultState(this.stateDefinition.any().setValue(PULSE, false));
   }

   @Override
   public MapCodec<SculkCatalystBlock> codec() {
      return CODEC;
   }

   @Override
   protected void spawnAfterBreak(
      BlockState arg0_mfe5c7d4fc5262bad,
      ServerLevel arg1_mfe5c7d4fc5262bad,
      BlockPos arg2_mfe5c7d4fc5262bad,
      ItemStack arg3_mfe5c7d4fc5262bad,
      boolean arg4_mfe5c7d4fc5262bad
   ) {
      super.spawnAfterBreak(arg0_mfe5c7d4fc5262bad, arg1_mfe5c7d4fc5262bad, arg2_mfe5c7d4fc5262bad, arg3_mfe5c7d4fc5262bad, arg4_mfe5c7d4fc5262bad);
      if (arg4_mfe5c7d4fc5262bad) {
         this.tryDropExperience(arg1_mfe5c7d4fc5262bad, arg2_mfe5c7d4fc5262bad, arg3_mfe5c7d4fc5262bad, this.xpRange);
      }
   }

   @Nullable
   @Override
   public BlockEntity newBlockEntity(BlockPos arg0_m22566d9f5628ce1a, BlockState arg1_m22566d9f5628ce1a) {
      return new SculkCatalystBlockEntity(arg0_m22566d9f5628ce1a, arg1_m22566d9f5628ce1a);
   }

   @Nullable
   @Override
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
      Level arg0_m260705e90dd7ea3b, BlockState arg1_m260705e90dd7ea3b, BlockEntityType<T> arg2_m260705e90dd7ea3b
   ) {
      return arg0_m260705e90dd7ea3b.isClientSide
         ? null
         : createTickerHelper(arg2_m260705e90dd7ea3b, BlockEntityType.SCULK_CATALYST, SculkCatalystBlockEntity::serverTick);
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m76bd80bee8585252) {
      arg0_m76bd80bee8585252.add(PULSE);
   }

   @Override
   protected void tick(
      BlockState arg0_m7032fc3e8f3db8c3, ServerLevel arg1_m7032fc3e8f3db8c3, BlockPos arg2_m7032fc3e8f3db8c3, RandomSource arg3_m7032fc3e8f3db8c3
   ) {
      if (arg0_m7032fc3e8f3db8c3.getValue(PULSE)) {
         arg1_m7032fc3e8f3db8c3.setBlock(arg2_m7032fc3e8f3db8c3, arg0_m7032fc3e8f3db8c3.setValue(PULSE, false), 3);
      }
   }
}
