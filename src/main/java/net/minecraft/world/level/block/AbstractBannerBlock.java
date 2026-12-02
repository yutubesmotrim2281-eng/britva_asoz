package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public abstract class AbstractBannerBlock extends BaseEntityBlock {
   private final DyeColor color;

   @Override
   protected ItemStack getCloneItemStack(
      LevelReader arg0_m2fd63f07dd34a0b8, BlockPos arg1_m2fd63f07dd34a0b8, BlockState arg2_m2fd63f07dd34a0b8, boolean arg3_m2fd63f07dd34a0b8
   ) {
      return arg0_m2fd63f07dd34a0b8.getBlockEntity(arg1_m2fd63f07dd34a0b8) instanceof BannerBlockEntity local5_1_m2fd63f07dd34a0b8
         ? local5_1_m2fd63f07dd34a0b8.getItem()
         : super.getCloneItemStack(arg0_m2fd63f07dd34a0b8, arg1_m2fd63f07dd34a0b8, arg2_m2fd63f07dd34a0b8, arg3_m2fd63f07dd34a0b8);
   }

   @Override
   protected abstract MapCodec<? extends AbstractBannerBlock> codec();

   @Override
   public BlockEntity newBlockEntity(BlockPos arg0_m2f03685e89ae8a61, BlockState arg1_m2f03685e89ae8a61) {
      return new BannerBlockEntity(arg0_m2f03685e89ae8a61, arg1_m2f03685e89ae8a61, this.color);
   }

   protected AbstractBannerBlock(DyeColor arg0_m45c52264def2917a, BlockBehaviour.Properties arg1_m45c52264def2917a) {
      super(arg1_m45c52264def2917a);
      this.color = arg0_m45c52264def2917a;
   }

   public DyeColor getColor() {
      return this.color;
   }

   @Override
   public boolean isPossibleToRespawnInThis(BlockState arg0_m0b223d344ef5776c) {
      return true;
   }
}
