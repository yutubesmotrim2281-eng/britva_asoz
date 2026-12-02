package net.minecraft.world.entity.ai.goal;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FurnaceBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;

public class CatSitOnBlockGoal extends MoveToBlockGoal {
   private final Cat cat;

   @Override
   protected boolean isValidTarget(LevelReader arg0_m3369a4d17fc38242, BlockPos arg1_m3369a4d17fc38242) {
      if (!arg0_m3369a4d17fc38242.isEmptyBlock(arg1_m3369a4d17fc38242.above())) {
         return false;
      } else {
         BlockState local3_2_m3369a4d17fc38242 = arg0_m3369a4d17fc38242.getBlockState(arg1_m3369a4d17fc38242);
         if (local3_2_m3369a4d17fc38242.is(Blocks.CHEST)) {
            return ChestBlockEntity.getOpenCount(arg0_m3369a4d17fc38242, arg1_m3369a4d17fc38242) < 1;
         } else {
            return local3_2_m3369a4d17fc38242.is(Blocks.FURNACE) && local3_2_m3369a4d17fc38242.getValue(FurnaceBlock.LIT)
               ? true
               : local3_2_m3369a4d17fc38242.is(
                  BlockTags.BEDS,
                  arg0_m56d55a035789acd7 -> arg0_m56d55a035789acd7.getOptionalValue(BedBlock.PART)
                     .map(arg0_m79a1e12932f171bf -> arg0_m79a1e12932f171bf != BedPart.HEAD)
                     .orElse(true)
               );
         }
      }
   }

   @Override
   public void start() {
      super.start();
      this.cat.setInSittingPose(false);
   }

   public CatSitOnBlockGoal(Cat arg0_m322835f3dae699f4, double arg1_m322835f3dae699f4) {
      super(arg0_m322835f3dae699f4, arg1_m322835f3dae699f4, 8);
      this.cat = arg0_m322835f3dae699f4;
   }

   @Override
   public void stop() {
      super.stop();
      this.cat.setInSittingPose(false);
   }

   @Override
   public boolean canUse() {
      return this.cat.isTame() && !this.cat.isOrderedToSit() && super.canUse();
   }

   @Override
   public void tick() {
      super.tick();
      this.cat.setInSittingPose(this.isReachedTarget());
   }
}
