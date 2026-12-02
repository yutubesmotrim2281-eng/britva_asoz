package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

public class InteractGoal extends LookAtPlayerGoal {
   public InteractGoal(
      Mob arg0_mcca720a43fcbff4e, Class<? extends LivingEntity> arg1_mcca720a43fcbff4e, float arg2_mcca720a43fcbff4e, float arg3_mcca720a43fcbff4e
   ) {
      super(arg0_mcca720a43fcbff4e, arg1_mcca720a43fcbff4e, arg2_mcca720a43fcbff4e, arg3_mcca720a43fcbff4e);
      this.setFlags(EnumSet.of(Goal.Flag.LOOK, Goal.Flag.MOVE));
   }

   public InteractGoal(Mob arg0_m53db1cd46f88f774, Class<? extends LivingEntity> arg1_m53db1cd46f88f774, float arg2_m53db1cd46f88f774) {
      super(arg0_m53db1cd46f88f774, arg1_m53db1cd46f88f774, arg2_m53db1cd46f88f774);
      this.setFlags(EnumSet.of(Goal.Flag.LOOK, Goal.Flag.MOVE));
   }
}
