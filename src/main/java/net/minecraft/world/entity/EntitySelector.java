package net.minecraft.world.entity;

import com.google.common.base.Predicates;
import java.util.function.Predicate;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.scores.Team;

public final class EntitySelector {
   public static final Predicate<Entity> ENTITY_STILL_ALIVE = Entity::isAlive;
   public static final Predicate<Entity> LIVING_ENTITY_STILL_ALIVE = arg0_mfbd9dc7f98f25ccc -> arg0_mfbd9dc7f98f25ccc.isAlive()
      && arg0_mfbd9dc7f98f25ccc instanceof LivingEntity;
   public static final Predicate<Entity> ENTITY_NOT_BEING_RIDDEN = arg0_mb637295408e60487 -> arg0_mb637295408e60487.isAlive()
      && !arg0_mb637295408e60487.isVehicle()
      && !arg0_mb637295408e60487.isPassenger();
   public static final Predicate<Entity> CONTAINER_ENTITY_SELECTOR = arg0_m4bec2e2f930da16a -> arg0_m4bec2e2f930da16a instanceof Container
      && arg0_m4bec2e2f930da16a.isAlive();
   public static final Predicate<Entity> NO_CREATIVE_OR_SPECTATOR = arg0_m463174d1d79ba9d7 -> !(arg0_m463174d1d79ba9d7 instanceof Player)
      || !arg0_m463174d1d79ba9d7.isSpectator() && !((Player)arg0_m463174d1d79ba9d7).isCreative();
   public static final Predicate<Entity> NO_SPECTATORS = arg0_m7b3d220170398d7c -> !arg0_m7b3d220170398d7c.isSpectator();
   public static final Predicate<Entity> CAN_BE_COLLIDED_WITH = NO_SPECTATORS.and(Entity::canBeCollidedWith);
   public static final Predicate<Entity> CAN_BE_PICKED = NO_SPECTATORS.and(Entity::isPickable);

   public static Predicate<Entity> withinDistance(
      double arg0_m0096976c1c012cbf, double arg1_m0096976c1c012cbf, double arg2_m0096976c1c012cbf, double arg3_m0096976c1c012cbf
   ) {
      double local8_1_m0096976c1c012cbf = arg3_m0096976c1c012cbf * arg3_m0096976c1c012cbf;
      return arg4_m3c47b356d349ae77 -> arg4_m3c47b356d349ae77 != null
         && arg4_m3c47b356d349ae77.distanceToSqr(arg0_m0096976c1c012cbf, arg1_m0096976c1c012cbf, arg2_m0096976c1c012cbf) <= local8_1_m0096976c1c012cbf;
   }

   public static Predicate<Entity> pushableBy(Entity arg0_m0d50281a28f2ff60) {
      Team local1_1_m0d50281a28f2ff60 = arg0_m0d50281a28f2ff60.getTeam();
      Team.CollisionRule local2_4_m0d50281a28f2ff60 = local1_1_m0d50281a28f2ff60 == null
         ? Team.CollisionRule.ALWAYS
         : local1_1_m0d50281a28f2ff60.getCollisionRule();
      return local2_4_m0d50281a28f2ff60 == Team.CollisionRule.NEVER
         ? Predicates.alwaysFalse()
         : NO_SPECTATORS.and(
            arg3_mddbdd76b03d6fc83 -> {
               if (!arg3_mddbdd76b03d6fc83.isPushable()) {
                  return false;
               }

               if (!arg0_m0d50281a28f2ff60.level().isClientSide || arg3_mddbdd76b03d6fc83 instanceof Player && ((Player)arg3_mddbdd76b03d6fc83).isLocalPlayer()
                  )
                {
                  Team local4_3_mddbdd76b03d6fc83 = arg3_mddbdd76b03d6fc83.getTeam();
                  Team.CollisionRule local5_6_mddbdd76b03d6fc83 = local4_3_mddbdd76b03d6fc83 == null
                     ? Team.CollisionRule.ALWAYS
                     : local4_3_mddbdd76b03d6fc83.getCollisionRule();
                  if (local5_6_mddbdd76b03d6fc83 == Team.CollisionRule.NEVER) {
                     return false;
                  }

                  boolean local6_10_mddbdd76b03d6fc83 = local1_1_m0d50281a28f2ff60 != null && local1_1_m0d50281a28f2ff60.isAlliedTo(local4_3_mddbdd76b03d6fc83);
                  return (local2_4_m0d50281a28f2ff60 == Team.CollisionRule.PUSH_OWN_TEAM || local5_6_mddbdd76b03d6fc83 == Team.CollisionRule.PUSH_OWN_TEAM)
                        && local6_10_mddbdd76b03d6fc83
                     ? false
                     : local2_4_m0d50281a28f2ff60 != Team.CollisionRule.PUSH_OTHER_TEAMS && local5_6_mddbdd76b03d6fc83 != Team.CollisionRule.PUSH_OTHER_TEAMS
                        || local6_10_mddbdd76b03d6fc83;
               } else {
                  return false;
               }
            }
         );
   }

   public static Predicate<Entity> notRiding(Entity arg0_m5213b76611e93ee1) {
      return arg1_m1cc7a396053a8ade -> {
         while (arg1_m1cc7a396053a8ade.isPassenger()) {
            arg1_m1cc7a396053a8ade = arg1_m1cc7a396053a8ade.getVehicle();
            if (arg1_m1cc7a396053a8ade == arg0_m5213b76611e93ee1) {
               return false;
            }
         }

         return true;
      };
   }

   private EntitySelector() {
   }
}
