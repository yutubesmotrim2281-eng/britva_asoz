package net.minecraft.world.level.block;

import java.util.Collection;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

public interface SculkBehaviour {
   SculkBehaviour DEFAULT = new SculkBehaviour() {
      @Override
      public int attemptUseCharge(
         SculkSpreader.ChargeCursor arg0_m9fca8946d1e2b8dd,
         LevelAccessor arg1_m9fca8946d1e2b8dd,
         BlockPos arg2_m9fca8946d1e2b8dd,
         RandomSource arg3_m9fca8946d1e2b8dd,
         SculkSpreader arg4_m9fca8946d1e2b8dd,
         boolean arg5_m9fca8946d1e2b8dd
      ) {
         return arg0_m9fca8946d1e2b8dd.getDecayDelay() > 0 ? arg0_m9fca8946d1e2b8dd.getCharge() : 0;
      }

      @Override
      public int updateDecayDelay(int arg0_m3f4a22eba4e9cce5) {
         return Math.max(arg0_m3f4a22eba4e9cce5 - 1, 0);
      }

      @Override
      public boolean attemptSpreadVein(
         LevelAccessor arg0_m3c8c2ddfea26da22,
         BlockPos arg1_m3c8c2ddfea26da22,
         BlockState arg2_m3c8c2ddfea26da22,
         @Nullable Collection<Direction> arg3_m3c8c2ddfea26da22,
         boolean arg4_m3c8c2ddfea26da22
      ) {
         if (arg3_m3c8c2ddfea26da22 == null) {
            return ((SculkVeinBlock)Blocks.SCULK_VEIN)
                  .getSameSpaceSpreader()
                  .spreadAll(
                     arg0_m3c8c2ddfea26da22.getBlockState(arg1_m3c8c2ddfea26da22), arg0_m3c8c2ddfea26da22, arg1_m3c8c2ddfea26da22, arg4_m3c8c2ddfea26da22
                  )
               > 0L;
         } else if (arg3_m3c8c2ddfea26da22.isEmpty()) {
            return SculkBehaviour.super.attemptSpreadVein(
               arg0_m3c8c2ddfea26da22, arg1_m3c8c2ddfea26da22, arg2_m3c8c2ddfea26da22, arg3_m3c8c2ddfea26da22, arg4_m3c8c2ddfea26da22
            );
         } else {
            return !arg2_m3c8c2ddfea26da22.isAir() && !arg2_m3c8c2ddfea26da22.getFluidState().is(Fluids.WATER)
               ? false
               : SculkVeinBlock.regrow(arg0_m3c8c2ddfea26da22, arg1_m3c8c2ddfea26da22, arg2_m3c8c2ddfea26da22, arg3_m3c8c2ddfea26da22);
         }
      }
   };

   int attemptUseCharge(SculkSpreader.ChargeCursor var1, LevelAccessor var2, BlockPos var3, RandomSource var4, SculkSpreader var5, boolean var6);

   default void onDischarged(
      LevelAccessor arg0_mb94910650b9e9010, BlockState arg1_mb94910650b9e9010, BlockPos arg2_mb94910650b9e9010, RandomSource arg3_mb94910650b9e9010
   ) {
   }

   default byte getSculkSpreadDelay() {
      return 1;
   }

   default boolean attemptSpreadVein(
      LevelAccessor arg0_mb4102002a801de2e,
      BlockPos arg1_mb4102002a801de2e,
      BlockState arg2_mb4102002a801de2e,
      @Nullable Collection<Direction> arg3_mb4102002a801de2e,
      boolean arg4_mb4102002a801de2e
   ) {
      return ((MultifaceSpreadeableBlock)Blocks.SCULK_VEIN)
            .getSpreader()
            .spreadAll(arg2_mb4102002a801de2e, arg0_mb4102002a801de2e, arg1_mb4102002a801de2e, arg4_mb4102002a801de2e)
         > 0L;
   }

   default boolean depositCharge(LevelAccessor arg0_m3001e268a6d4e7e1, BlockPos arg1_m3001e268a6d4e7e1, RandomSource arg2_m3001e268a6d4e7e1) {
      return false;
   }

   default boolean canChangeBlockStateOnSpread() {
      return true;
   }

   default int updateDecayDelay(int arg0_m046dc009bdf73030) {
      return 1;
   }
}
