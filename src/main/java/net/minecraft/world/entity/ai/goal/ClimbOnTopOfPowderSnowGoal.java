package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;

public class ClimbOnTopOfPowderSnowGoal extends Goal {
   private final Mob mob;
   private final Level level;

   @Override
   public boolean requiresUpdateEveryTick() {
      return true;
   }

   @Override
   public boolean canUse() {
      boolean local1_4_m45a934b68a1dd683 = this.mob.wasInPowderSnow || this.mob.isInPowderSnow;
      if (local1_4_m45a934b68a1dd683 && this.mob.getType().is(EntityTypeTags.POWDER_SNOW_WALKABLE_MOBS)) {
         BlockPos local2_5_m45a934b68a1dd683 = this.mob.blockPosition().above();
         BlockState local3_6_m45a934b68a1dd683 = this.level.getBlockState(local2_5_m45a934b68a1dd683);
         return local3_6_m45a934b68a1dd683.is(Blocks.POWDER_SNOW)
            || local3_6_m45a934b68a1dd683.getCollisionShape(this.level, local2_5_m45a934b68a1dd683) == Shapes.empty();
      } else {
         return false;
      }
   }

   @Override
   public void tick() {
      this.mob.getJumpControl().jump();
   }

   public ClimbOnTopOfPowderSnowGoal(Mob arg0_m39326b01315566e5, Level arg1_m39326b01315566e5) {
      this.mob = arg0_m39326b01315566e5;
      this.level = arg1_m39326b01315566e5;
      this.setFlags(EnumSet.of(Goal.Flag.JUMP));
   }
}
