package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class ConcretePowderBlock extends FallingBlock {
   public static final MapCodec<ConcretePowderBlock> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m8098e0fe269763f3 -> arg0_m8098e0fe269763f3.group(
            BuiltInRegistries.BLOCK.byNameCodec().fieldOf("concrete").forGetter(arg0_md63dab61932d5116 -> arg0_md63dab61932d5116.concrete), propertiesCodec()
         )
         .apply(arg0_m8098e0fe269763f3, ConcretePowderBlock::new)
   );
   private final Block concrete;

   private static boolean canSolidify(BlockState arg0_meb55a930520c1d38) {
      return arg0_meb55a930520c1d38.getFluidState().is(FluidTags.WATER);
   }

   @Override
   public MapCodec<ConcretePowderBlock> codec() {
      return CODEC;
   }

   @Override
   public int getDustColor(BlockState arg0_m0b42411a808a6a35, BlockGetter arg1_m0b42411a808a6a35, BlockPos arg2_m0b42411a808a6a35) {
      return arg0_m0b42411a808a6a35.getMapColor(arg1_m0b42411a808a6a35, arg2_m0b42411a808a6a35).col;
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_mbffa74a674ed329b,
      LevelReader arg1_mbffa74a674ed329b,
      ScheduledTickAccess arg2_mbffa74a674ed329b,
      BlockPos arg3_mbffa74a674ed329b,
      Direction arg4_mbffa74a674ed329b,
      BlockPos arg5_mbffa74a674ed329b,
      BlockState arg6_mbffa74a674ed329b,
      RandomSource arg7_mbffa74a674ed329b
   ) {
      return touchesLiquid(arg1_mbffa74a674ed329b, arg3_mbffa74a674ed329b)
         ? this.concrete.defaultBlockState()
         : super.updateShape(
            arg0_mbffa74a674ed329b,
            arg1_mbffa74a674ed329b,
            arg2_mbffa74a674ed329b,
            arg3_mbffa74a674ed329b,
            arg4_mbffa74a674ed329b,
            arg5_mbffa74a674ed329b,
            arg6_mbffa74a674ed329b,
            arg7_mbffa74a674ed329b
         );
   }

   @Override
   public void onLand(
      Level arg0_m281e0065a5d2e1c0,
      BlockPos arg1_m281e0065a5d2e1c0,
      BlockState arg2_m281e0065a5d2e1c0,
      BlockState arg3_m281e0065a5d2e1c0,
      FallingBlockEntity arg4_m281e0065a5d2e1c0
   ) {
      if (shouldSolidify(arg0_m281e0065a5d2e1c0, arg1_m281e0065a5d2e1c0, arg3_m281e0065a5d2e1c0)) {
         arg0_m281e0065a5d2e1c0.setBlock(arg1_m281e0065a5d2e1c0, this.concrete.defaultBlockState(), 3);
      }
   }

   private static boolean shouldSolidify(BlockGetter arg0_ma5260077315b19d6, BlockPos arg1_ma5260077315b19d6, BlockState arg2_ma5260077315b19d6) {
      return canSolidify(arg2_ma5260077315b19d6) || touchesLiquid(arg0_ma5260077315b19d6, arg1_ma5260077315b19d6);
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m98e2c20c37dc1044) {
      BlockGetter local2_1_m98e2c20c37dc1044 = arg0_m98e2c20c37dc1044.getLevel();
      BlockPos local3_2_m98e2c20c37dc1044 = arg0_m98e2c20c37dc1044.getClickedPos();
      BlockState local4_3_m98e2c20c37dc1044 = local2_1_m98e2c20c37dc1044.getBlockState(local3_2_m98e2c20c37dc1044);
      return shouldSolidify(local2_1_m98e2c20c37dc1044, local3_2_m98e2c20c37dc1044, local4_3_m98e2c20c37dc1044)
         ? this.concrete.defaultBlockState()
         : super.getStateForPlacement(arg0_m98e2c20c37dc1044);
   }

   private static boolean touchesLiquid(BlockGetter arg0_mcbb4642316e5ee57, BlockPos arg1_mcbb4642316e5ee57) {
      boolean local2_1_mcbb4642316e5ee57 = false;
      BlockPos.MutableBlockPos local3_2_mcbb4642316e5ee57 = arg1_mcbb4642316e5ee57.mutable();

      for (Direction local7_4_mcbb4642316e5ee57 : Direction.values()) {
         BlockState local8_5_mcbb4642316e5ee57 = arg0_mcbb4642316e5ee57.getBlockState(local3_2_mcbb4642316e5ee57);
         if (local7_4_mcbb4642316e5ee57 != Direction.DOWN || canSolidify(local8_5_mcbb4642316e5ee57)) {
            local3_2_mcbb4642316e5ee57.setWithOffset(arg1_mcbb4642316e5ee57, local7_4_mcbb4642316e5ee57);
            local8_5_mcbb4642316e5ee57 = arg0_mcbb4642316e5ee57.getBlockState(local3_2_mcbb4642316e5ee57);
            if (canSolidify(local8_5_mcbb4642316e5ee57)
               && !local8_5_mcbb4642316e5ee57.isFaceSturdy(arg0_mcbb4642316e5ee57, arg1_mcbb4642316e5ee57, local7_4_mcbb4642316e5ee57.getOpposite())) {
               local2_1_mcbb4642316e5ee57 = true;
               break;
            }
         }
      }

      return local2_1_mcbb4642316e5ee57;
   }

   public ConcretePowderBlock(Block arg0_mecd7d1896967134b, BlockBehaviour.Properties arg1_mecd7d1896967134b) {
      super(arg1_mecd7d1896967134b);
      this.concrete = arg0_mecd7d1896967134b;
   }
}
