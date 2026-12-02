package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public abstract class BaseEntityBlock extends Block implements EntityBlock {
   @Nullable
   @Override
   protected MenuProvider getMenuProvider(BlockState arg0_mc8a0c4fcb3573adc, Level arg1_mc8a0c4fcb3573adc, BlockPos arg2_mc8a0c4fcb3573adc) {
      BlockEntity local4_1_mc8a0c4fcb3573adc = arg1_mc8a0c4fcb3573adc.getBlockEntity(arg2_mc8a0c4fcb3573adc);
      return local4_1_mc8a0c4fcb3573adc instanceof MenuProvider ? (MenuProvider)local4_1_mc8a0c4fcb3573adc : null;
   }

   @Nullable
   protected static <E extends BlockEntity, A extends BlockEntity> BlockEntityTicker<A> createTickerHelper(
      BlockEntityType<A> arg0_mcd9d34d780a81ef9, BlockEntityType<E> arg1_mcd9d34d780a81ef9, BlockEntityTicker<? super E> arg2_mcd9d34d780a81ef9
   ) {
      return arg1_mcd9d34d780a81ef9 == arg0_mcd9d34d780a81ef9 ? (BlockEntityTicker<A>)arg2_mcd9d34d780a81ef9 : null;
   }

   protected BaseEntityBlock(BlockBehaviour.Properties arg0_m75b5792fdbda818f) {
      super(arg0_m75b5792fdbda818f);
   }

   @Override
   protected abstract MapCodec<? extends BaseEntityBlock> codec();

   @Override
   protected boolean triggerEvent(
      BlockState arg0_maf795d293ba7a81c, Level arg1_maf795d293ba7a81c, BlockPos arg2_maf795d293ba7a81c, int arg3_maf795d293ba7a81c, int arg4_maf795d293ba7a81c
   ) {
      super.triggerEvent(arg0_maf795d293ba7a81c, arg1_maf795d293ba7a81c, arg2_maf795d293ba7a81c, arg3_maf795d293ba7a81c, arg4_maf795d293ba7a81c);
      BlockEntity local6_1_maf795d293ba7a81c = arg1_maf795d293ba7a81c.getBlockEntity(arg2_maf795d293ba7a81c);
      return local6_1_maf795d293ba7a81c == null ? false : local6_1_maf795d293ba7a81c.triggerEvent(arg3_maf795d293ba7a81c, arg4_maf795d293ba7a81c);
   }
}
