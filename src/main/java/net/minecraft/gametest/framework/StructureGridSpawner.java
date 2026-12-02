package net.minecraft.gametest.framework;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;

public class StructureGridSpawner implements GameTestRunner.StructureSpawner {
   private static final int SPACE_BETWEEN_COLUMNS = 5;
   private static final int SPACE_BETWEEN_ROWS = 6;
   private final int testsPerRow;
   private int currentRowCount;
   private AABB rowBounds;
   private final BlockPos.MutableBlockPos nextTestNorthWestCorner;
   private final BlockPos firstTestNorthWestCorner;
   private final boolean clearOnBatch;
   private float maxX = -1.0F;
   private final Collection<GameTestInfo> testInLastBatch = new ArrayList<>();

   public StructureGridSpawner(BlockPos arg0_mfdd48f45de4d0f61, int arg1_mfdd48f45de4d0f61, boolean arg2_mfdd48f45de4d0f61) {
      this.testsPerRow = arg1_mfdd48f45de4d0f61;
      this.nextTestNorthWestCorner = arg0_mfdd48f45de4d0f61.mutable();
      this.rowBounds = new AABB(this.nextTestNorthWestCorner);
      this.firstTestNorthWestCorner = arg0_mfdd48f45de4d0f61;
      this.clearOnBatch = arg2_mfdd48f45de4d0f61;
   }

   @Override
   public void onBatchStart(ServerLevel arg0_m4374f7f1dadee28d) {
      if (this.clearOnBatch) {
         this.testInLastBatch.forEach(arg1_m86356263d85d1f56 -> {
            BoundingBox local2_1_m86356263d85d1f56 = StructureUtils.getStructureBoundingBox(arg1_m86356263d85d1f56.getStructureBlockEntity());
            StructureUtils.clearSpaceForStructure(local2_1_m86356263d85d1f56, arg0_m4374f7f1dadee28d);
         });
         this.testInLastBatch.clear();
         this.rowBounds = new AABB(this.firstTestNorthWestCorner);
         this.nextTestNorthWestCorner.set(this.firstTestNorthWestCorner);
      }
   }

   @Override
   public Optional<GameTestInfo> spawnStructure(GameTestInfo arg0_m91e77793fc1b61e8) {
      BlockPos local2_1_m91e77793fc1b61e8 = new BlockPos(this.nextTestNorthWestCorner);
      arg0_m91e77793fc1b61e8.setNorthWestCorner(local2_1_m91e77793fc1b61e8);
      arg0_m91e77793fc1b61e8.prepareTestStructure();
      AABB local3_2_m91e77793fc1b61e8 = StructureUtils.getStructureBounds(arg0_m91e77793fc1b61e8.getStructureBlockEntity());
      this.rowBounds = this.rowBounds.minmax(local3_2_m91e77793fc1b61e8);
      this.nextTestNorthWestCorner.move((int)local3_2_m91e77793fc1b61e8.getXsize() + 5, 0, 0);
      if (this.nextTestNorthWestCorner.getX() > this.maxX) {
         this.maxX = this.nextTestNorthWestCorner.getX();
      }

      if (++this.currentRowCount >= this.testsPerRow) {
         this.currentRowCount = 0;
         this.nextTestNorthWestCorner.move(0, 0, (int)this.rowBounds.getZsize() + 6);
         this.nextTestNorthWestCorner.setX(this.firstTestNorthWestCorner.getX());
         this.rowBounds = new AABB(this.nextTestNorthWestCorner);
      }

      this.testInLastBatch.add(arg0_m91e77793fc1b61e8);
      return Optional.of(arg0_m91e77793fc1b61e8);
   }
}
