package net.minecraft.server.level;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.EntityGetter;
import net.minecraft.world.phys.AABB;

public interface ServerEntityGetter extends EntityGetter {
   @Nullable
   default Player getNearestPlayer(TargetingConditions arg0_m9ef77529f0bb33b9, LivingEntity arg1_m9ef77529f0bb33b9) {
      return this.getNearestEntity(
         this.players(),
         arg0_m9ef77529f0bb33b9,
         arg1_m9ef77529f0bb33b9,
         arg1_m9ef77529f0bb33b9.getX(),
         arg1_m9ef77529f0bb33b9.getY(),
         arg1_m9ef77529f0bb33b9.getZ()
      );
   }

   default List<Player> getNearbyPlayers(TargetingConditions arg0_m6d79190b9ad8c10d, LivingEntity arg1_m6d79190b9ad8c10d, AABB arg2_m6d79190b9ad8c10d) {
      List<Player> local4_1_m6d79190b9ad8c10d = new ArrayList<>();

      for (Player local6_3_m6d79190b9ad8c10d : this.players()) {
         if (arg2_m6d79190b9ad8c10d.contains(local6_3_m6d79190b9ad8c10d.getX(), local6_3_m6d79190b9ad8c10d.getY(), local6_3_m6d79190b9ad8c10d.getZ())
            && arg0_m6d79190b9ad8c10d.test(this.getLevel(), arg1_m6d79190b9ad8c10d, local6_3_m6d79190b9ad8c10d)) {
            local4_1_m6d79190b9ad8c10d.add(local6_3_m6d79190b9ad8c10d);
         }
      }

      return local4_1_m6d79190b9ad8c10d;
   }

   @Nullable
   default <T extends LivingEntity> T getNearestEntity(
      Class<? extends T> arg0_mc3bed299afd9b05e,
      TargetingConditions arg1_mc3bed299afd9b05e,
      @Nullable LivingEntity arg2_mc3bed299afd9b05e,
      double arg3_mc3bed299afd9b05e,
      double arg4_mc3bed299afd9b05e,
      double arg5_mc3bed299afd9b05e,
      AABB arg6_mc3bed299afd9b05e
   ) {
      return this.getNearestEntity(
         this.getEntitiesOfClass(arg0_mc3bed299afd9b05e, arg6_mc3bed299afd9b05e, arg0_m03fb2f5d6c18759a -> true),
         arg1_mc3bed299afd9b05e,
         arg2_mc3bed299afd9b05e,
         arg3_mc3bed299afd9b05e,
         arg4_mc3bed299afd9b05e,
         arg5_mc3bed299afd9b05e
      );
   }

   ServerLevel getLevel();

   default <T extends LivingEntity> List<T> getNearbyEntities(
      Class<T> arg0_me72e4ce3fefa52ea, TargetingConditions arg1_me72e4ce3fefa52ea, LivingEntity arg2_me72e4ce3fefa52ea, AABB arg3_me72e4ce3fefa52ea
   ) {
      List<T> local5_1_me72e4ce3fefa52ea = this.getEntitiesOfClass(arg0_me72e4ce3fefa52ea, arg3_me72e4ce3fefa52ea, arg0_mfe79b8711723914b -> true);
      List<T> local6_2_me72e4ce3fefa52ea = new ArrayList<>();

      for (T local8_4_me72e4ce3fefa52ea : local5_1_me72e4ce3fefa52ea) {
         if (arg1_me72e4ce3fefa52ea.test(this.getLevel(), arg2_me72e4ce3fefa52ea, local8_4_me72e4ce3fefa52ea)) {
            local6_2_me72e4ce3fefa52ea.add(local8_4_me72e4ce3fefa52ea);
         }
      }

      return local6_2_me72e4ce3fefa52ea;
   }

   @Nullable
   default Player getNearestPlayer(
      TargetingConditions arg0_m3adb3698380aba14, double arg1_m3adb3698380aba14, double arg2_m3adb3698380aba14, double arg3_m3adb3698380aba14
   ) {
      return this.getNearestEntity(this.players(), arg0_m3adb3698380aba14, null, arg1_m3adb3698380aba14, arg2_m3adb3698380aba14, arg3_m3adb3698380aba14);
   }

   @Nullable
   default Player getNearestPlayer(
      TargetingConditions arg0_m2c644d6a50bf3fe3,
      LivingEntity arg1_m2c644d6a50bf3fe3,
      double arg2_m2c644d6a50bf3fe3,
      double arg3_m2c644d6a50bf3fe3,
      double arg4_m2c644d6a50bf3fe3
   ) {
      return this.getNearestEntity(
         this.players(), arg0_m2c644d6a50bf3fe3, arg1_m2c644d6a50bf3fe3, arg2_m2c644d6a50bf3fe3, arg3_m2c644d6a50bf3fe3, arg4_m2c644d6a50bf3fe3
      );
   }

   @Nullable
   default <T extends LivingEntity> T getNearestEntity(
      List<? extends T> arg0_m61cb8cd99d18cb79,
      TargetingConditions arg1_m61cb8cd99d18cb79,
      @Nullable LivingEntity arg2_m61cb8cd99d18cb79,
      double arg3_m61cb8cd99d18cb79,
      double arg4_m61cb8cd99d18cb79,
      double arg5_m61cb8cd99d18cb79
   ) {
      double local10_1_m61cb8cd99d18cb79 = -1.0;
      T local12_2_m61cb8cd99d18cb79 = null;

      for (T local14_4_m61cb8cd99d18cb79 : arg0_m61cb8cd99d18cb79) {
         if (arg1_m61cb8cd99d18cb79.test(this.getLevel(), arg2_m61cb8cd99d18cb79, local14_4_m61cb8cd99d18cb79)) {
            double local15_5_m61cb8cd99d18cb79 = local14_4_m61cb8cd99d18cb79.distanceToSqr(
               arg3_m61cb8cd99d18cb79, arg4_m61cb8cd99d18cb79, arg5_m61cb8cd99d18cb79
            );
            if (local10_1_m61cb8cd99d18cb79 == -1.0 || local15_5_m61cb8cd99d18cb79 < local10_1_m61cb8cd99d18cb79) {
               local10_1_m61cb8cd99d18cb79 = local15_5_m61cb8cd99d18cb79;
               local12_2_m61cb8cd99d18cb79 = local14_4_m61cb8cd99d18cb79;
            }
         }
      }

      return local12_2_m61cb8cd99d18cb79;
   }
}
