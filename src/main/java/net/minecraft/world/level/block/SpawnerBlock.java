package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Spawner;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class SpawnerBlock extends BaseEntityBlock {
   public static final MapCodec<SpawnerBlock> CODEC = simpleCodec(SpawnerBlock::new);

   @Nullable
   @Override
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
      Level arg0_m3cb4c07083820721, BlockState arg1_m3cb4c07083820721, BlockEntityType<T> arg2_m3cb4c07083820721
   ) {
      return createTickerHelper(
         arg2_m3cb4c07083820721,
         BlockEntityType.MOB_SPAWNER,
         arg0_m3cb4c07083820721.isClientSide ? SpawnerBlockEntity::clientTick : SpawnerBlockEntity::serverTick
      );
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos arg0_m2c0383684f1e120c, BlockState arg1_m2c0383684f1e120c) {
      return new SpawnerBlockEntity(arg0_m2c0383684f1e120c, arg1_m2c0383684f1e120c);
   }

   @Override
   public MapCodec<SpawnerBlock> codec() {
      return CODEC;
   }

   @Override
   public void appendHoverText(
      ItemStack arg0_m64851d2b6f0e017b, Item.TooltipContext arg1_m64851d2b6f0e017b, List<Component> arg2_m64851d2b6f0e017b, TooltipFlag arg3_m64851d2b6f0e017b
   ) {
      super.appendHoverText(arg0_m64851d2b6f0e017b, arg1_m64851d2b6f0e017b, arg2_m64851d2b6f0e017b, arg3_m64851d2b6f0e017b);
      Spawner.appendHoverText(arg0_m64851d2b6f0e017b, arg2_m64851d2b6f0e017b, "SpawnData");
   }

   protected SpawnerBlock(BlockBehaviour.Properties arg0_m0ca39a8699571149) {
      super(arg0_m0ca39a8699571149);
   }

   @Override
   protected void spawnAfterBreak(
      BlockState arg0_med1dc5cca53aa1df,
      ServerLevel arg1_med1dc5cca53aa1df,
      BlockPos arg2_med1dc5cca53aa1df,
      ItemStack arg3_med1dc5cca53aa1df,
      boolean arg4_med1dc5cca53aa1df
   ) {
      super.spawnAfterBreak(arg0_med1dc5cca53aa1df, arg1_med1dc5cca53aa1df, arg2_med1dc5cca53aa1df, arg3_med1dc5cca53aa1df, arg4_med1dc5cca53aa1df);
      if (arg4_med1dc5cca53aa1df) {
         int local6_1_med1dc5cca53aa1df = 15 + arg1_med1dc5cca53aa1df.random.nextInt(15) + arg1_med1dc5cca53aa1df.random.nextInt(15);
         this.popExperience(arg1_med1dc5cca53aa1df, arg2_med1dc5cca53aa1df, local6_1_med1dc5cca53aa1df);
      }
   }
}
