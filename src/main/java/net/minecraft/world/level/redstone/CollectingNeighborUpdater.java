package net.minecraft.world.level.redstone;

import com.mojang.logging.LogUtils;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;

public class CollectingNeighborUpdater implements NeighborUpdater {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final Level level;
   private final int maxChainedNeighborUpdates;
   private final ArrayDeque<CollectingNeighborUpdater.NeighborUpdates> stack = new ArrayDeque<>();
   private final List<CollectingNeighborUpdater.NeighborUpdates> addedThisLayer = new ArrayList<>();
   private int count = 0;

   @Override
   public void shapeUpdate(
      Direction arg0_m1547d1d81694453e,
      BlockState arg1_m1547d1d81694453e,
      BlockPos arg2_m1547d1d81694453e,
      BlockPos arg3_m1547d1d81694453e,
      int arg4_m1547d1d81694453e,
      int arg5_m1547d1d81694453e
   ) {
      this.addAndRun(
         arg2_m1547d1d81694453e,
         new CollectingNeighborUpdater.ShapeUpdate(
            arg0_m1547d1d81694453e,
            arg1_m1547d1d81694453e,
            arg2_m1547d1d81694453e.immutable(),
            arg3_m1547d1d81694453e.immutable(),
            arg4_m1547d1d81694453e,
            arg5_m1547d1d81694453e
         )
      );
   }

   public CollectingNeighborUpdater(Level arg0_mc05d34c9134f7f12, int arg1_mc05d34c9134f7f12) {
      this.level = arg0_mc05d34c9134f7f12;
      this.maxChainedNeighborUpdates = arg1_mc05d34c9134f7f12;
   }

   @Override
   public void neighborChanged(BlockPos arg0_md36e7c5ef78e2574, Block arg1_md36e7c5ef78e2574, @Nullable Orientation arg2_md36e7c5ef78e2574) {
      this.addAndRun(
         arg0_md36e7c5ef78e2574, new CollectingNeighborUpdater.SimpleNeighborUpdate(arg0_md36e7c5ef78e2574, arg1_md36e7c5ef78e2574, arg2_md36e7c5ef78e2574)
      );
   }

   @Override
   public void neighborChanged(
      BlockState arg0_m167c847e45238abe,
      BlockPos arg1_m167c847e45238abe,
      Block arg2_m167c847e45238abe,
      @Nullable Orientation arg3_m167c847e45238abe,
      boolean arg4_m167c847e45238abe
   ) {
      this.addAndRun(
         arg1_m167c847e45238abe,
         new CollectingNeighborUpdater.FullNeighborUpdate(
            arg0_m167c847e45238abe, arg1_m167c847e45238abe.immutable(), arg2_m167c847e45238abe, arg3_m167c847e45238abe, arg4_m167c847e45238abe
         )
      );
   }

   private void runUpdates() {
      try {
         while (!this.stack.isEmpty() || !this.addedThisLayer.isEmpty()) {
            for (int local1_2_m3424e09534ccdf93 = this.addedThisLayer.size() - 1; local1_2_m3424e09534ccdf93 >= 0; local1_2_m3424e09534ccdf93--) {
               this.stack.push(this.addedThisLayer.get(local1_2_m3424e09534ccdf93));
            }

            this.addedThisLayer.clear();
            CollectingNeighborUpdater.NeighborUpdates local1_4_m3424e09534ccdf93 = this.stack.peek();

            while (this.addedThisLayer.isEmpty()) {
               if (!local1_4_m3424e09534ccdf93.runNext(this.level)) {
                  this.stack.pop();
                  break;
               }
            }
         }
      } finally {
         this.stack.clear();
         this.addedThisLayer.clear();
         this.count = 0;
      }
   }

   @Override
   public void updateNeighborsAtExceptFromFacing(
      BlockPos arg0_m9b051e2503825826, Block arg1_m9b051e2503825826, @Nullable Direction arg2_m9b051e2503825826, @Nullable Orientation arg3_m9b051e2503825826
   ) {
      this.addAndRun(
         arg0_m9b051e2503825826,
         new CollectingNeighborUpdater.MultiNeighborUpdate(
            arg0_m9b051e2503825826.immutable(), arg1_m9b051e2503825826, arg3_m9b051e2503825826, arg2_m9b051e2503825826
         )
      );
   }

   private void addAndRun(BlockPos arg0_m4d176c54aa65a7d6, CollectingNeighborUpdater.NeighborUpdates arg1_m4d176c54aa65a7d6) {
      boolean local3_3_m4d176c54aa65a7d6 = this.count > 0;
      boolean local4_6_m4d176c54aa65a7d6 = this.maxChainedNeighborUpdates >= 0 && this.count >= this.maxChainedNeighborUpdates;
      this.count++;
      if (!local4_6_m4d176c54aa65a7d6) {
         if (local3_3_m4d176c54aa65a7d6) {
            this.addedThisLayer.add(arg1_m4d176c54aa65a7d6);
         } else {
            this.stack.push(arg1_m4d176c54aa65a7d6);
         }
      } else if (this.count - 1 == this.maxChainedNeighborUpdates) {
         LOGGER.error("Too many chained neighbor updates. Skipping the rest. First skipped position: " + arg0_m4d176c54aa65a7d6.toShortString());
      }

      if (!local3_3_m4d176c54aa65a7d6) {
         this.runUpdates();
      }
   }

   record FullNeighborUpdate(BlockState state, BlockPos pos, Block block, @Nullable Orientation orientation, boolean movedByPiston)
      implements CollectingNeighborUpdater.NeighborUpdates {
      @Override
      public boolean runNext(Level arg0_mee6bc8d1d705533d) {
         NeighborUpdater.executeUpdate(arg0_mee6bc8d1d705533d, this.state, this.pos, this.block, this.orientation, this.movedByPiston);
         return false;
      }
   }

   static final class MultiNeighborUpdate implements CollectingNeighborUpdater.NeighborUpdates {
      private final BlockPos sourcePos;
      private final Block sourceBlock;
      @Nullable
      private Orientation orientation;
      @Nullable
      private final Direction skipDirection;
      private int idx = 0;

      MultiNeighborUpdate(BlockPos var1, Block var2, @Nullable Orientation var3, @Nullable Direction var4) {
         this.sourcePos = var1;
         this.sourceBlock = var2;
         this.orientation = var3;
         this.skipDirection = var4;
         if (NeighborUpdater.UPDATE_ORDER[this.idx] == var4) {
            this.idx++;
         }
      }

      @Override
      public boolean runNext(Level var1) {
         Direction var2 = NeighborUpdater.UPDATE_ORDER[this.idx++];
         BlockPos var3 = this.sourcePos.relative(var2);
         BlockState var4 = var1.getBlockState(var3);
         Orientation var5 = null;
         if (var1.enabledFeatures().contains(FeatureFlags.REDSTONE_EXPERIMENTS)) {
            if (this.orientation == null) {
               this.orientation = ExperimentalRedstoneUtils.initialOrientation(var1, this.skipDirection == null ? null : this.skipDirection.getOpposite(), null);
            }

            var5 = this.orientation.withFront(var2);
         }

         NeighborUpdater.executeUpdate(var1, var4, var3, this.sourceBlock, var5, false);
         if (this.idx < NeighborUpdater.UPDATE_ORDER.length && NeighborUpdater.UPDATE_ORDER[this.idx] == this.skipDirection) {
            this.idx++;
         }

         return this.idx < NeighborUpdater.UPDATE_ORDER.length;
      }
   }

   interface NeighborUpdates {
      boolean runNext(Level var1);
   }

   record ShapeUpdate(Direction direction, BlockState neighborState, BlockPos pos, BlockPos neighborPos, int updateFlags, int updateLimit)
      implements CollectingNeighborUpdater.NeighborUpdates {
      @Override
      public boolean runNext(Level arg0_m2295c817e863c653) {
         NeighborUpdater.executeShapeUpdate(
            arg0_m2295c817e863c653, this.direction, this.pos, this.neighborPos, this.neighborState, this.updateFlags, this.updateLimit
         );
         return false;
      }
   }

   record SimpleNeighborUpdate(BlockPos pos, Block block, @Nullable Orientation orientation) implements CollectingNeighborUpdater.NeighborUpdates {
      @Override
      public boolean runNext(Level var1) {
         BlockState var2 = var1.getBlockState(this.pos);
         NeighborUpdater.executeUpdate(var1, var2, this.pos, this.block, this.orientation, false);
         return false;
      }
   }
}
