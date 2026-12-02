package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

public class StrollThroughVillageGoal extends Goal {
   private static final int DISTANCE_THRESHOLD = 10;
   private final PathfinderMob mob;
   private final int interval;
   @Nullable
   private BlockPos wantedPos;

   @Override
   public boolean canUse() {
      if (this.mob.hasControllingPassenger()) {
         return false;
      }

      if (this.mob.level().isDay()) {
         return false;
      }

      if (this.mob.getRandom().nextInt(this.interval) != 0) {
         return false;
      }

      ServerLevel local1_4_m3e9b91d162a4e6da = (ServerLevel)this.mob.level();
      BlockPos local2_5_m3e9b91d162a4e6da = this.mob.blockPosition();
      if (!local1_4_m3e9b91d162a4e6da.isCloseToVillage(local2_5_m3e9b91d162a4e6da, 6)) {
         return false;
      }

      Vec3 local3_7_m3e9b91d162a4e6da = LandRandomPos.getPos(
         this.mob, 15, 7, arg1_m4981736a4f0ff5ba -> -local1_4_m3e9b91d162a4e6da.sectionsToVillage(SectionPos.of(arg1_m4981736a4f0ff5ba))
      );
      this.wantedPos = local3_7_m3e9b91d162a4e6da == null ? null : BlockPos.containing(local3_7_m3e9b91d162a4e6da);
      return this.wantedPos != null;
   }

   public StrollThroughVillageGoal(PathfinderMob arg0_mb72e212a3fcaaf3c, int arg1_mb72e212a3fcaaf3c) {
      this.mob = arg0_mb72e212a3fcaaf3c;
      this.interval = reducedTickDelay(arg1_mb72e212a3fcaaf3c);
      this.setFlags(EnumSet.of(Goal.Flag.MOVE));
   }

   @Override
   public void tick() {
      if (this.wantedPos != null) {
         PathNavigation local1_1_m74603d42bc5a2a7a = this.mob.getNavigation();
         if (local1_1_m74603d42bc5a2a7a.isDone() && !this.wantedPos.closerToCenterThan(this.mob.position(), 10.0)) {
            Vec3 local2_2_m74603d42bc5a2a7a = Vec3.atBottomCenterOf(this.wantedPos);
            Vec3 local3_3_m74603d42bc5a2a7a = this.mob.position();
            Vec3 local4_4_m74603d42bc5a2a7a = local3_3_m74603d42bc5a2a7a.subtract(local2_2_m74603d42bc5a2a7a);
            local2_2_m74603d42bc5a2a7a = local4_4_m74603d42bc5a2a7a.scale(0.4).add(local2_2_m74603d42bc5a2a7a);
            Vec3 local5_5_m74603d42bc5a2a7a = local2_2_m74603d42bc5a2a7a.subtract(local3_3_m74603d42bc5a2a7a)
               .normalize()
               .scale(10.0)
               .add(local3_3_m74603d42bc5a2a7a);
            BlockPos local6_6_m74603d42bc5a2a7a = BlockPos.containing(local5_5_m74603d42bc5a2a7a);
            local6_6_m74603d42bc5a2a7a = this.mob.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, local6_6_m74603d42bc5a2a7a);
            if (!local1_1_m74603d42bc5a2a7a.moveTo(local6_6_m74603d42bc5a2a7a.getX(), local6_6_m74603d42bc5a2a7a.getY(), local6_6_m74603d42bc5a2a7a.getZ(), 1.0)
               )
             {
               this.moveRandomly();
            }
         }
      }
   }

   private void moveRandomly() {
      RandomSource local1_1_m3285cde594ee3f9b = this.mob.getRandom();
      BlockPos local2_2_m3285cde594ee3f9b = this.mob
         .level()
         .getHeightmapPos(
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            this.mob.blockPosition().offset(-8 + local1_1_m3285cde594ee3f9b.nextInt(16), 0, -8 + local1_1_m3285cde594ee3f9b.nextInt(16))
         );
      this.mob.getNavigation().moveTo(local2_2_m3285cde594ee3f9b.getX(), local2_2_m3285cde594ee3f9b.getY(), local2_2_m3285cde594ee3f9b.getZ(), 1.0);
   }

   @Override
   public boolean canContinueToUse() {
      return this.wantedPos != null && !this.mob.getNavigation().isDone() && this.mob.getNavigation().getTargetPos().equals(this.wantedPos);
   }
}
