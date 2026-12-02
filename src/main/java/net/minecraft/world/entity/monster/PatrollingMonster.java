package net.minecraft.world.entity.monster;

import java.util.EnumSet;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

public abstract class PatrollingMonster extends Monster {
   @Nullable
   private BlockPos patrolTarget;
   private boolean patrolLeader;
   private boolean patrolling;

   public void findPatrolTarget() {
      this.patrolTarget = this.blockPosition().offset(-500 + this.random.nextInt(1000), 0, -500 + this.random.nextInt(1000));
      this.patrolling = true;
   }

   protected void setPatrolling(boolean arg0_ma34610324f542701) {
      this.patrolling = arg0_ma34610324f542701;
   }

   public void setPatrolLeader(boolean arg0_m1e07c2054c7bf98f) {
      this.patrolLeader = arg0_m1e07c2054c7bf98f;
      this.patrolling = true;
   }

   protected boolean isPatrolling() {
      return this.patrolling;
   }

   @Override
   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(4, new PatrollingMonster.LongDistancePatrolGoal<>(this, 0.7, 0.595));
   }

   public boolean canBeLeader() {
      return true;
   }

   public boolean canJoinPatrol() {
      return true;
   }

   @Nullable
   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_m13d429c53bd98965,
      DifficultyInstance arg1_m13d429c53bd98965,
      EntitySpawnReason arg2_m13d429c53bd98965,
      @Nullable SpawnGroupData arg3_m13d429c53bd98965
   ) {
      if (arg2_m13d429c53bd98965 != EntitySpawnReason.PATROL
         && arg2_m13d429c53bd98965 != EntitySpawnReason.EVENT
         && arg2_m13d429c53bd98965 != EntitySpawnReason.STRUCTURE
         && arg0_m13d429c53bd98965.getRandom().nextFloat() < 0.06F
         && this.canBeLeader()) {
         this.patrolLeader = true;
      }

      if (this.isPatrolLeader()) {
         this.setItemSlot(EquipmentSlot.HEAD, Raid.getOminousBannerInstance(this.registryAccess().lookupOrThrow(Registries.BANNER_PATTERN)));
         this.setDropChance(EquipmentSlot.HEAD, 2.0F);
      }

      if (arg2_m13d429c53bd98965 == EntitySpawnReason.PATROL) {
         this.patrolling = true;
      }

      return super.finalizeSpawn(arg0_m13d429c53bd98965, arg1_m13d429c53bd98965, arg2_m13d429c53bd98965, arg3_m13d429c53bd98965);
   }

   public boolean isPatrolLeader() {
      return this.patrolLeader;
   }

   public void setPatrolTarget(BlockPos arg0_m26ed7eca8743015f) {
      this.patrolTarget = arg0_m26ed7eca8743015f;
      this.patrolling = true;
   }

   protected PatrollingMonster(EntityType<? extends PatrollingMonster> arg0_m7a0305d8b81ef9d2, Level arg1_m7a0305d8b81ef9d2) {
      super(arg0_m7a0305d8b81ef9d2, arg1_m7a0305d8b81ef9d2);
   }

   @Override
   public boolean removeWhenFarAway(double arg0_ma6143b422e7ea9d0) {
      return !this.patrolling || arg0_ma6143b422e7ea9d0 > 16384.0;
   }

   public boolean hasPatrolTarget() {
      return this.patrolTarget != null;
   }

   public BlockPos getPatrolTarget() {
      return this.patrolTarget;
   }

   public static boolean checkPatrollingMonsterSpawnRules(
      EntityType<? extends PatrollingMonster> arg0_me945776316692d95,
      LevelAccessor arg1_me945776316692d95,
      EntitySpawnReason arg2_me945776316692d95,
      BlockPos arg3_me945776316692d95,
      RandomSource arg4_me945776316692d95
   ) {
      return arg1_me945776316692d95.getBrightness(LightLayer.BLOCK, arg3_me945776316692d95) > 8
         ? false
         : checkAnyLightMonsterSpawnRules(
            arg0_me945776316692d95, arg1_me945776316692d95, arg2_me945776316692d95, arg3_me945776316692d95, arg4_me945776316692d95
         );
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_mf2bd955e85154612) {
      super.readAdditionalSaveData(arg0_mf2bd955e85154612);
      NbtUtils.readBlockPos(arg0_mf2bd955e85154612, "patrol_target").ifPresent(arg0_m232354a3cfae57c4 -> this.patrolTarget = arg0_m232354a3cfae57c4);
      this.patrolLeader = arg0_mf2bd955e85154612.getBoolean("PatrolLeader");
      this.patrolling = arg0_mf2bd955e85154612.getBoolean("Patrolling");
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m274114457611535a) {
      super.addAdditionalSaveData(arg0_m274114457611535a);
      if (this.patrolTarget != null) {
         arg0_m274114457611535a.put("patrol_target", NbtUtils.writeBlockPos(this.patrolTarget));
      }

      arg0_m274114457611535a.putBoolean("PatrolLeader", this.patrolLeader);
      arg0_m274114457611535a.putBoolean("Patrolling", this.patrolling);
   }

   public static class LongDistancePatrolGoal<T extends PatrollingMonster> extends Goal {
      private static final int NAVIGATION_FAILED_COOLDOWN = 200;
      private final T mob;
      private final double speedModifier;
      private final double leaderSpeedModifier;
      private long cooldownUntil;

      private boolean moveRandomly() {
         RandomSource local1_1_m9b9fb3ed1bddef75 = this.mob.getRandom();
         BlockPos local2_2_m9b9fb3ed1bddef75 = this.mob
            .level()
            .getHeightmapPos(
               Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
               this.mob.blockPosition().offset(-8 + local1_1_m9b9fb3ed1bddef75.nextInt(16), 0, -8 + local1_1_m9b9fb3ed1bddef75.nextInt(16))
            );
         return this.mob
            .getNavigation()
            .moveTo(local2_2_m9b9fb3ed1bddef75.getX(), local2_2_m9b9fb3ed1bddef75.getY(), local2_2_m9b9fb3ed1bddef75.getZ(), this.speedModifier);
      }

      @Override
      public boolean canUse() {
         boolean local1_3_m5b704c27f6405142 = this.mob.level().getGameTime() < this.cooldownUntil;
         return this.mob.isPatrolling()
            && this.mob.getTarget() == null
            && !this.mob.hasControllingPassenger()
            && this.mob.hasPatrolTarget()
            && !local1_3_m5b704c27f6405142;
      }

      @Override
      public void tick() {
         boolean local1_1_mcf33f931afbf6df4 = this.mob.isPatrolLeader();
         PathNavigation local2_2_mcf33f931afbf6df4 = this.mob.getNavigation();
         if (local2_2_mcf33f931afbf6df4.isDone()) {
            List<PatrollingMonster> local3_3_mcf33f931afbf6df4 = this.findPatrolCompanions();
            if (this.mob.isPatrolling() && local3_3_mcf33f931afbf6df4.isEmpty()) {
               this.mob.setPatrolling(false);
            } else if (local1_1_mcf33f931afbf6df4 && this.mob.getPatrolTarget().closerToCenterThan(this.mob.position(), 10.0)) {
               this.mob.findPatrolTarget();
            } else {
               Vec3 local4_6_mcf33f931afbf6df4 = Vec3.atBottomCenterOf(this.mob.getPatrolTarget());
               Vec3 local5_7_mcf33f931afbf6df4 = this.mob.position();
               Vec3 local6_8_mcf33f931afbf6df4 = local5_7_mcf33f931afbf6df4.subtract(local4_6_mcf33f931afbf6df4);
               local4_6_mcf33f931afbf6df4 = local6_8_mcf33f931afbf6df4.yRot(90.0F).scale(0.4).add(local4_6_mcf33f931afbf6df4);
               Vec3 local7_9_mcf33f931afbf6df4 = local4_6_mcf33f931afbf6df4.subtract(local5_7_mcf33f931afbf6df4)
                  .normalize()
                  .scale(10.0)
                  .add(local5_7_mcf33f931afbf6df4);
               BlockPos local8_10_mcf33f931afbf6df4 = BlockPos.containing(local7_9_mcf33f931afbf6df4);
               local8_10_mcf33f931afbf6df4 = this.mob.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, local8_10_mcf33f931afbf6df4);
               if (!local2_2_mcf33f931afbf6df4.moveTo(
                  local8_10_mcf33f931afbf6df4.getX(),
                  local8_10_mcf33f931afbf6df4.getY(),
                  local8_10_mcf33f931afbf6df4.getZ(),
                  local1_1_mcf33f931afbf6df4 ? this.leaderSpeedModifier : this.speedModifier
               )) {
                  this.moveRandomly();
                  this.cooldownUntil = this.mob.level().getGameTime() + 200L;
               } else if (local1_1_mcf33f931afbf6df4) {
                  for (PatrollingMonster local10_15_mcf33f931afbf6df4 : local3_3_mcf33f931afbf6df4) {
                     local10_15_mcf33f931afbf6df4.setPatrolTarget(local8_10_mcf33f931afbf6df4);
                  }
               }
            }
         }
      }

      @Override
      public void start() {
      }

      @Override
      public void stop() {
      }

      private List<PatrollingMonster> findPatrolCompanions() {
         return this.mob
            .level()
            .getEntitiesOfClass(
               PatrollingMonster.class,
               this.mob.getBoundingBox().inflate(16.0),
               arg0_m081560a816f68c1e -> arg0_m081560a816f68c1e.canJoinPatrol() && !arg0_m081560a816f68c1e.is(this.mob)
            );
      }

      public LongDistancePatrolGoal(T arg0_mb2c29ed7a2a29915, double arg1_mb2c29ed7a2a29915, double arg2_mb2c29ed7a2a29915) {
         this.mob = arg0_mb2c29ed7a2a29915;
         this.speedModifier = arg1_mb2c29ed7a2a29915;
         this.leaderSpeedModifier = arg2_mb2c29ed7a2a29915;
         this.cooldownUntil = -1L;
         this.setFlags(EnumSet.of(Goal.Flag.MOVE));
      }
   }
}
