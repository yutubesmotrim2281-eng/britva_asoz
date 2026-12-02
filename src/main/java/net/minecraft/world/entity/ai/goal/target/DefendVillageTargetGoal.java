package net.minecraft.world.entity.ai.goal.target;

import java.util.EnumSet;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

public class DefendVillageTargetGoal extends TargetGoal {
   private final IronGolem golem;
   @Nullable
   private LivingEntity potentialTarget;
   private final TargetingConditions attackTargeting = TargetingConditions.forCombat().range(64.0);

   @Override
   public boolean canUse() {
      AABB local1_1_m63d697cb9e868735 = this.golem.getBoundingBox().inflate(10.0, 8.0, 10.0);
      ServerLevel local2_2_m63d697cb9e868735 = getServerLevel(this.golem);
      List<? extends LivingEntity> local3_3_m63d697cb9e868735 = local2_2_m63d697cb9e868735.getNearbyEntities(
         Villager.class, this.attackTargeting, this.golem, local1_1_m63d697cb9e868735
      );
      List<Player> local4_4_m63d697cb9e868735 = local2_2_m63d697cb9e868735.getNearbyPlayers(this.attackTargeting, this.golem, local1_1_m63d697cb9e868735);

      for (LivingEntity local6_6_m63d697cb9e868735 : local3_3_m63d697cb9e868735) {
         Villager local7_7_m63d697cb9e868735 = (Villager)local6_6_m63d697cb9e868735;

         for (Player local9_9_m63d697cb9e868735 : local4_4_m63d697cb9e868735) {
            int local10_10_m63d697cb9e868735 = local7_7_m63d697cb9e868735.getPlayerReputation(local9_9_m63d697cb9e868735);
            if (local10_10_m63d697cb9e868735 <= -100) {
               this.potentialTarget = local9_9_m63d697cb9e868735;
            }
         }
      }

      return this.potentialTarget == null
         ? false
         : !(this.potentialTarget instanceof Player) || !this.potentialTarget.isSpectator() && !((Player)this.potentialTarget).isCreative();
   }

   @Override
   public void start() {
      this.golem.setTarget(this.potentialTarget);
      super.start();
   }

   public DefendVillageTargetGoal(IronGolem arg0_m655c1b839f3675ce) {
      super(arg0_m655c1b839f3675ce, false, true);
      this.golem = arg0_m655c1b839f3675ce;
      this.setFlags(EnumSet.of(Goal.Flag.TARGET));
   }
}
