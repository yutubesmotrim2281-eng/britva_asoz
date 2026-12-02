package net.minecraft.world.entity.ai.goal;

import com.google.common.collect.Lists;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.PoiTypeTags;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.ai.util.GoalUtils;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

public class MoveThroughVillageGoal extends Goal {
   protected final PathfinderMob mob;
   private final double speedModifier;
   @Nullable
   private Path path;
   private BlockPos poiPos;
   private final boolean onlyAtNight;
   private final List<BlockPos> visited = Lists.newArrayList();
   private final int distanceToPoi;
   private final BooleanSupplier canDealWithDoors;

   @Override
   public void stop() {
      if (this.mob.getNavigation().isDone() || this.poiPos.closerToCenterThan(this.mob.position(), this.distanceToPoi)) {
         this.visited.add(this.poiPos);
      }
   }

   @Override
   public boolean canUse() {
      if (!GoalUtils.hasGroundPathNavigation(this.mob)) {
         return false;
      }

      this.updateVisited();
      if (this.onlyAtNight && this.mob.level().isDay()) {
         return false;
      }

      ServerLevel local1_3_mc9cf0e0292543b9d = (ServerLevel)this.mob.level();
      BlockPos local2_4_mc9cf0e0292543b9d = this.mob.blockPosition();
      if (!local1_3_mc9cf0e0292543b9d.isCloseToVillage(local2_4_mc9cf0e0292543b9d, 6)) {
         return false;
      }

      Vec3 local3_6_mc9cf0e0292543b9d = LandRandomPos.getPos(
         this.mob,
         15,
         7,
         arg2_mc8e73da34910f39f -> {
            if (!local1_3_mc9cf0e0292543b9d.isVillage(arg2_mc8e73da34910f39f)) {
               return Double.NEGATIVE_INFINITY;
            }

            Optional<BlockPos> local4_2_mc8e73da34910f39f = local1_3_mc9cf0e0292543b9d.getPoiManager()
               .find(
                  arg0_mea53d83a6bdfffc0 -> arg0_mea53d83a6bdfffc0.is(PoiTypeTags.VILLAGE),
                  this::hasNotVisited,
                  arg2_mc8e73da34910f39f,
                  10,
                  PoiManager.Occupancy.IS_OCCUPIED
               );
            return local4_2_mc8e73da34910f39f.<Double>map(arg1_mcdb841d7da1bd04c -> -arg1_mcdb841d7da1bd04c.distSqr(local2_4_mc9cf0e0292543b9d))
               .orElse(Double.NEGATIVE_INFINITY);
         }
      );
      if (local3_6_mc9cf0e0292543b9d == null) {
         return false;
      }

      Optional<BlockPos> local4_8_mc9cf0e0292543b9d = local1_3_mc9cf0e0292543b9d.getPoiManager()
         .find(
            arg0_m324c03235fc7133d -> arg0_m324c03235fc7133d.is(PoiTypeTags.VILLAGE),
            this::hasNotVisited,
            BlockPos.containing(local3_6_mc9cf0e0292543b9d),
            10,
            PoiManager.Occupancy.IS_OCCUPIED
         );
      if (local4_8_mc9cf0e0292543b9d.isEmpty()) {
         return false;
      }

      this.poiPos = local4_8_mc9cf0e0292543b9d.get().immutable();
      GroundPathNavigation local5_10_mc9cf0e0292543b9d = (GroundPathNavigation)this.mob.getNavigation();
      local5_10_mc9cf0e0292543b9d.setCanOpenDoors(this.canDealWithDoors.getAsBoolean());
      this.path = local5_10_mc9cf0e0292543b9d.createPath(this.poiPos, 0);
      local5_10_mc9cf0e0292543b9d.setCanOpenDoors(true);
      if (this.path == null) {
         Vec3 local6_11_mc9cf0e0292543b9d = DefaultRandomPos.getPosTowards(this.mob, 10, 7, Vec3.atBottomCenterOf(this.poiPos), (float) (Math.PI / 2));
         if (local6_11_mc9cf0e0292543b9d == null) {
            return false;
         }

         local5_10_mc9cf0e0292543b9d.setCanOpenDoors(this.canDealWithDoors.getAsBoolean());
         this.path = this.mob.getNavigation().createPath(local6_11_mc9cf0e0292543b9d.x, local6_11_mc9cf0e0292543b9d.y, local6_11_mc9cf0e0292543b9d.z, 0);
         local5_10_mc9cf0e0292543b9d.setCanOpenDoors(true);
         if (this.path == null) {
            return false;
         }
      }

      for (int local6_14_mc9cf0e0292543b9d = 0; local6_14_mc9cf0e0292543b9d < this.path.getNodeCount(); local6_14_mc9cf0e0292543b9d++) {
         Node local7_15_mc9cf0e0292543b9d = this.path.getNode(local6_14_mc9cf0e0292543b9d);
         BlockPos local8_16_mc9cf0e0292543b9d = new BlockPos(local7_15_mc9cf0e0292543b9d.x, local7_15_mc9cf0e0292543b9d.y + 1, local7_15_mc9cf0e0292543b9d.z);
         if (DoorBlock.isWoodenDoor(this.mob.level(), local8_16_mc9cf0e0292543b9d)) {
            this.path = this.mob.getNavigation().createPath(local7_15_mc9cf0e0292543b9d.x, local7_15_mc9cf0e0292543b9d.y, local7_15_mc9cf0e0292543b9d.z, 0);
            break;
         }
      }

      return this.path != null;
   }

   private void updateVisited() {
      if (this.visited.size() > 15) {
         this.visited.remove(0);
      }
   }

   private boolean hasNotVisited(BlockPos arg0_mf797c87472ef501d) {
      for (BlockPos local3_2_mf797c87472ef501d : this.visited) {
         if (Objects.equals(arg0_mf797c87472ef501d, local3_2_mf797c87472ef501d)) {
            return false;
         }
      }

      return true;
   }

   @Override
   public boolean canContinueToUse() {
      return this.mob.getNavigation().isDone() ? false : !this.poiPos.closerToCenterThan(this.mob.position(), this.mob.getBbWidth() + this.distanceToPoi);
   }

   @Override
   public void start() {
      this.mob.getNavigation().moveTo(this.path, this.speedModifier);
   }

   public MoveThroughVillageGoal(
      PathfinderMob arg0_m072343ed4f7a899a,
      double arg1_m072343ed4f7a899a,
      boolean arg2_m072343ed4f7a899a,
      int arg3_m072343ed4f7a899a,
      BooleanSupplier arg4_m072343ed4f7a899a
   ) {
      this.mob = arg0_m072343ed4f7a899a;
      this.speedModifier = arg1_m072343ed4f7a899a;
      this.onlyAtNight = arg2_m072343ed4f7a899a;
      this.distanceToPoi = arg3_m072343ed4f7a899a;
      this.canDealWithDoors = arg4_m072343ed4f7a899a;
      this.setFlags(EnumSet.of(Goal.Flag.MOVE));
      if (!GoalUtils.hasGroundPathNavigation(arg0_m072343ed4f7a899a)) {
         throw new IllegalArgumentException("Unsupported mob for MoveThroughVillageGoal");
      }
   }
}
