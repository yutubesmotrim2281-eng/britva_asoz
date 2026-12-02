package net.minecraft.world.level.redstone;

import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public interface NeighborUpdater {
   Direction[] UPDATE_ORDER = new Direction[]{Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH};

   static void executeUpdate(
      Level arg0_md8034fee4ae4cc3c,
      BlockState arg1_md8034fee4ae4cc3c,
      BlockPos arg2_md8034fee4ae4cc3c,
      Block arg3_md8034fee4ae4cc3c,
      @Nullable Orientation arg4_md8034fee4ae4cc3c,
      boolean arg5_md8034fee4ae4cc3c
   ) {
      try {
         arg1_md8034fee4ae4cc3c.handleNeighborChanged(
            arg0_md8034fee4ae4cc3c, arg2_md8034fee4ae4cc3c, arg3_md8034fee4ae4cc3c, arg4_md8034fee4ae4cc3c, arg5_md8034fee4ae4cc3c
         );
      } catch (Throwable local6_3_md8034fee4ae4cc3c) {
         CrashReport local7_4_md8034fee4ae4cc3c = CrashReport.forThrowable(local6_3_md8034fee4ae4cc3c, "Exception while updating neighbours");
         CrashReportCategory local8_5_md8034fee4ae4cc3c = local7_4_md8034fee4ae4cc3c.addCategory("Block being updated");
         local8_5_md8034fee4ae4cc3c.setDetail(
            "Source block type",
            () -> {
               try {
                  return String.format(
                     Locale.ROOT,
                     "ID #%s (%s // %s)",
                     BuiltInRegistries.BLOCK.getKey(arg3_md8034fee4ae4cc3c),
                     arg3_md8034fee4ae4cc3c.getDescriptionId(),
                     arg3_md8034fee4ae4cc3c.getClass().getCanonicalName()
                  );
               } catch (Throwable local1_3_m819387d527fd5da7) {
                  return "ID #" + BuiltInRegistries.BLOCK.getKey(arg3_md8034fee4ae4cc3c);
               }
            }
         );
         CrashReportCategory.populateBlockDetails(local8_5_md8034fee4ae4cc3c, arg0_md8034fee4ae4cc3c, arg2_md8034fee4ae4cc3c, arg1_md8034fee4ae4cc3c);
         throw new ReportedException(local7_4_md8034fee4ae4cc3c);
      }
   }

   void shapeUpdate(Direction var1, BlockState var2, BlockPos var3, BlockPos var4, int var5, int var6);

   void neighborChanged(BlockState var1, BlockPos var2, Block var3, @Nullable Orientation var4, boolean var5);

   static void executeShapeUpdate(
      LevelAccessor arg0_m164c2bc0a45ba828,
      Direction arg1_m164c2bc0a45ba828,
      BlockPos arg2_m164c2bc0a45ba828,
      BlockPos arg3_m164c2bc0a45ba828,
      BlockState arg4_m164c2bc0a45ba828,
      int arg5_m164c2bc0a45ba828,
      int arg6_m164c2bc0a45ba828
   ) {
      BlockState local7_1_m164c2bc0a45ba828 = arg0_m164c2bc0a45ba828.getBlockState(arg2_m164c2bc0a45ba828);
      if ((arg5_m164c2bc0a45ba828 & 128) == 0 || !local7_1_m164c2bc0a45ba828.is(Blocks.REDSTONE_WIRE)) {
         BlockState local8_3_m164c2bc0a45ba828 = local7_1_m164c2bc0a45ba828.updateShape(
            arg0_m164c2bc0a45ba828,
            arg0_m164c2bc0a45ba828,
            arg2_m164c2bc0a45ba828,
            arg1_m164c2bc0a45ba828,
            arg3_m164c2bc0a45ba828,
            arg4_m164c2bc0a45ba828,
            arg0_m164c2bc0a45ba828.getRandom()
         );
         Block.updateOrDestroy(
            local7_1_m164c2bc0a45ba828,
            local8_3_m164c2bc0a45ba828,
            arg0_m164c2bc0a45ba828,
            arg2_m164c2bc0a45ba828,
            arg5_m164c2bc0a45ba828,
            arg6_m164c2bc0a45ba828
         );
      }
   }

   void neighborChanged(BlockPos var1, Block var2, @Nullable Orientation var3);

   default void updateNeighborsAtExceptFromFacing(
      BlockPos arg0_mcb11db7a357d1478, Block arg1_mcb11db7a357d1478, @Nullable Direction arg2_mcb11db7a357d1478, @Nullable Orientation arg3_mcb11db7a357d1478
   ) {
      for (Direction local8_2_mcb11db7a357d1478 : UPDATE_ORDER) {
         if (local8_2_mcb11db7a357d1478 != arg2_mcb11db7a357d1478) {
            this.neighborChanged(arg0_mcb11db7a357d1478.relative(local8_2_mcb11db7a357d1478), arg1_mcb11db7a357d1478, null);
         }
      }
   }
}
