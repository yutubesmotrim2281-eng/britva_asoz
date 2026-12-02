package net.minecraft.world.level;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public interface EntityGetter {
   <T extends Entity> List<T> getEntities(EntityTypeTest<Entity, T> var1, AABB var2, Predicate<? super T> var3);

   @Nullable
   default Player getNearestPlayer(Entity arg0_m2c10f10f3b426168, double arg1_m2c10f10f3b426168) {
      return this.getNearestPlayer(arg0_m2c10f10f3b426168.getX(), arg0_m2c10f10f3b426168.getY(), arg0_m2c10f10f3b426168.getZ(), arg1_m2c10f10f3b426168, false);
   }

   default <T extends Entity> List<T> getEntitiesOfClass(Class<T> arg0_mf845c7be808fe0d9, AABB arg1_mf845c7be808fe0d9) {
      return this.getEntitiesOfClass(arg0_mf845c7be808fe0d9, arg1_mf845c7be808fe0d9, EntitySelector.NO_SPECTATORS);
   }

   @Nullable
   default Player getPlayerByUUID(UUID arg0_m2e0bafd0df532c8e) {
      for (int local2_1_m2e0bafd0df532c8e = 0; local2_1_m2e0bafd0df532c8e < this.players().size(); local2_1_m2e0bafd0df532c8e++) {
         Player local3_2_m2e0bafd0df532c8e = this.players().get(local2_1_m2e0bafd0df532c8e);
         if (arg0_m2e0bafd0df532c8e.equals(local3_2_m2e0bafd0df532c8e.getUUID())) {
            return local3_2_m2e0bafd0df532c8e;
         }
      }

      return null;
   }

   @Nullable
   default Player getNearestPlayer(
      double arg0_mb05dd9a3deaff0f1,
      double arg1_mb05dd9a3deaff0f1,
      double arg2_mb05dd9a3deaff0f1,
      double arg3_mb05dd9a3deaff0f1,
      @Nullable Predicate<Entity> arg4_mb05dd9a3deaff0f1
   ) {
      double local10_1_mb05dd9a3deaff0f1 = -1.0;
      Player local12_2_mb05dd9a3deaff0f1 = null;

      for (Player local14_4_mb05dd9a3deaff0f1 : this.players()) {
         if (arg4_mb05dd9a3deaff0f1 == null || arg4_mb05dd9a3deaff0f1.test(local14_4_mb05dd9a3deaff0f1)) {
            double local15_6_mb05dd9a3deaff0f1 = local14_4_mb05dd9a3deaff0f1.distanceToSqr(
               arg0_mb05dd9a3deaff0f1, arg1_mb05dd9a3deaff0f1, arg2_mb05dd9a3deaff0f1
            );
            if ((arg3_mb05dd9a3deaff0f1 < 0.0 || local15_6_mb05dd9a3deaff0f1 < arg3_mb05dd9a3deaff0f1 * arg3_mb05dd9a3deaff0f1)
               && (local10_1_mb05dd9a3deaff0f1 == -1.0 || local15_6_mb05dd9a3deaff0f1 < local10_1_mb05dd9a3deaff0f1)) {
               local10_1_mb05dd9a3deaff0f1 = local15_6_mb05dd9a3deaff0f1;
               local12_2_mb05dd9a3deaff0f1 = local14_4_mb05dd9a3deaff0f1;
            }
         }
      }

      return local12_2_mb05dd9a3deaff0f1;
   }

   default boolean hasNearbyAlivePlayer(
      double arg0_m171b334405cc3815, double arg1_m171b334405cc3815, double arg2_m171b334405cc3815, double arg3_m171b334405cc3815
   ) {
      for (Player local10_2_m171b334405cc3815 : this.players()) {
         if (EntitySelector.NO_SPECTATORS.test(local10_2_m171b334405cc3815) && EntitySelector.LIVING_ENTITY_STILL_ALIVE.test(local10_2_m171b334405cc3815)) {
            double local11_3_m171b334405cc3815 = local10_2_m171b334405cc3815.distanceToSqr(
               arg0_m171b334405cc3815, arg1_m171b334405cc3815, arg2_m171b334405cc3815
            );
            if (arg3_m171b334405cc3815 < 0.0 || local11_3_m171b334405cc3815 < arg3_m171b334405cc3815 * arg3_m171b334405cc3815) {
               return true;
            }
         }
      }

      return false;
   }

   default boolean isUnobstructed(@Nullable Entity arg0_mb1de9560f3c5fff0, VoxelShape arg1_mb1de9560f3c5fff0) {
      if (arg1_mb1de9560f3c5fff0.isEmpty()) {
         return true;
      }

      for (Entity local4_3_mb1de9560f3c5fff0 : this.getEntities(arg0_mb1de9560f3c5fff0, arg1_mb1de9560f3c5fff0.bounds())) {
         if (!local4_3_mb1de9560f3c5fff0.isRemoved()
            && local4_3_mb1de9560f3c5fff0.blocksBuilding
            && (arg0_mb1de9560f3c5fff0 == null || !local4_3_mb1de9560f3c5fff0.isPassengerOfSameVehicle(arg0_mb1de9560f3c5fff0))
            && Shapes.joinIsNotEmpty(arg1_mb1de9560f3c5fff0, Shapes.create(local4_3_mb1de9560f3c5fff0.getBoundingBox()), BooleanOp.AND)) {
            return false;
         }
      }

      return true;
   }

   default <T extends Entity> List<T> getEntitiesOfClass(
      Class<T> arg0_m200a06414122c637, AABB arg1_m200a06414122c637, Predicate<? super T> arg2_m200a06414122c637
   ) {
      return this.getEntities(EntityTypeTest.forClass(arg0_m200a06414122c637), arg1_m200a06414122c637, arg2_m200a06414122c637);
   }

   default List<VoxelShape> getEntityCollisions(@Nullable Entity arg0_m69e7c4d5f730dba0, AABB arg1_m69e7c4d5f730dba0) {
      if (arg1_m69e7c4d5f730dba0.getSize() < 1.0E-7) {
         return List.of();
      }

      Predicate<Entity> local3_4_m69e7c4d5f730dba0 = arg0_m69e7c4d5f730dba0 == null
         ? EntitySelector.CAN_BE_COLLIDED_WITH
         : EntitySelector.NO_SPECTATORS.and(arg0_m69e7c4d5f730dba0::canCollideWith);
      List<Entity> local4_5_m69e7c4d5f730dba0 = this.getEntities(arg0_m69e7c4d5f730dba0, arg1_m69e7c4d5f730dba0.inflate(1.0E-7), local3_4_m69e7c4d5f730dba0);
      if (local4_5_m69e7c4d5f730dba0.isEmpty()) {
         return List.of();
      }

      Builder<VoxelShape> local5_7_m69e7c4d5f730dba0 = ImmutableList.builderWithExpectedSize(local4_5_m69e7c4d5f730dba0.size());

      for (Entity local7_9_m69e7c4d5f730dba0 : local4_5_m69e7c4d5f730dba0) {
         local5_7_m69e7c4d5f730dba0.add(Shapes.create(local7_9_m69e7c4d5f730dba0.getBoundingBox()));
      }

      return local5_7_m69e7c4d5f730dba0.build();
   }

   @Nullable
   default Player getNearestPlayer(
      double arg0_m7a606934a6d7a101,
      double arg1_m7a606934a6d7a101,
      double arg2_m7a606934a6d7a101,
      double arg3_m7a606934a6d7a101,
      boolean arg4_m7a606934a6d7a101
   ) {
      Predicate<Entity> local10_3_m7a606934a6d7a101 = arg4_m7a606934a6d7a101 ? EntitySelector.NO_CREATIVE_OR_SPECTATOR : EntitySelector.NO_SPECTATORS;
      return this.getNearestPlayer(arg0_m7a606934a6d7a101, arg1_m7a606934a6d7a101, arg2_m7a606934a6d7a101, arg3_m7a606934a6d7a101, local10_3_m7a606934a6d7a101);
   }

   List<Entity> getEntities(@Nullable Entity var1, AABB var2, Predicate<? super Entity> var3);

   default List<Entity> getEntities(@Nullable Entity arg0_m83dcc3c5eff4f03e, AABB arg1_m83dcc3c5eff4f03e) {
      return this.getEntities(arg0_m83dcc3c5eff4f03e, arg1_m83dcc3c5eff4f03e, EntitySelector.NO_SPECTATORS);
   }

   List<? extends Player> players();
}
