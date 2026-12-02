package net.minecraft.world.entity.ai.goal;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;

public class MoveBackToVillageGoal extends RandomStrollGoal {
   private static final int MAX_XZ_DIST = 10;
   private static final int MAX_Y_DIST = 7;

   public MoveBackToVillageGoal(PathfinderMob arg0_m6db3f854ebe89d96, double arg1_m6db3f854ebe89d96, boolean arg2_m6db3f854ebe89d96) {
      super(arg0_m6db3f854ebe89d96, arg1_m6db3f854ebe89d96, 10, arg2_m6db3f854ebe89d96);
   }

   @Nullable
   @Override
   protected Vec3 getPosition() {
      ServerLevel local1_1_mfc10b4dbe3746a0c = (ServerLevel)this.mob.level();
      BlockPos local2_2_mfc10b4dbe3746a0c = this.mob.blockPosition();
      SectionPos local3_3_mfc10b4dbe3746a0c = SectionPos.of(local2_2_mfc10b4dbe3746a0c);
      SectionPos local4_4_mfc10b4dbe3746a0c = BehaviorUtils.findSectionClosestToVillage(local1_1_mfc10b4dbe3746a0c, local3_3_mfc10b4dbe3746a0c, 2);
      return local4_4_mfc10b4dbe3746a0c != local3_3_mfc10b4dbe3746a0c
         ? DefaultRandomPos.getPosTowards(this.mob, 10, 7, Vec3.atBottomCenterOf(local4_4_mfc10b4dbe3746a0c.center()), (float) (Math.PI / 2))
         : null;
   }

   @Override
   public boolean canUse() {
      ServerLevel local1_1_m3f3e45e91a76bd39 = (ServerLevel)this.mob.level();
      BlockPos local2_2_m3f3e45e91a76bd39 = this.mob.blockPosition();
      return local1_1_m3f3e45e91a76bd39.isVillage(local2_2_m3f3e45e91a76bd39) ? false : super.canUse();
   }
}
