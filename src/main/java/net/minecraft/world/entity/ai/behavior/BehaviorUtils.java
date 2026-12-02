package net.minecraft.world.entity.ai.behavior;

import java.util.Comparator;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.Vec3;

public class BehaviorUtils {
   public static boolean isWithinAttackRange(Mob arg0_mf50e39566c7b3849, LivingEntity arg1_mf50e39566c7b3849, int arg2_mf50e39566c7b3849) {
      if (arg0_mf50e39566c7b3849.getMainHandItem().getItem() instanceof ProjectileWeaponItem local3_1_mf50e39566c7b3849
         && arg0_mf50e39566c7b3849.canFireProjectileWeapon(local3_1_mf50e39566c7b3849)) {
         int local4_2_mf50e39566c7b3849 = local3_1_mf50e39566c7b3849.getDefaultProjectileRange() - arg2_mf50e39566c7b3849;
         return arg0_mf50e39566c7b3849.closerThan(arg1_mf50e39566c7b3849, local4_2_mf50e39566c7b3849);
      } else {
         return arg0_mf50e39566c7b3849.isWithinMeleeAttackRange(arg1_mf50e39566c7b3849);
      }
   }

   private static boolean targetIsValid(
      Brain<?> arg0_m6c1bde552e167d4a, MemoryModuleType<? extends LivingEntity> arg1_m6c1bde552e167d4a, Predicate<LivingEntity> arg2_m6c1bde552e167d4a
   ) {
      return arg0_m6c1bde552e167d4a.getMemory(arg1_m6c1bde552e167d4a)
         .filter(arg2_m6c1bde552e167d4a)
         .filter(LivingEntity::isAlive)
         .filter(arg1_m14f1f6e60b8a5055 -> entityIsVisible(arg0_m6c1bde552e167d4a, arg1_m14f1f6e60b8a5055))
         .isPresent();
   }

   public static boolean canSee(LivingEntity arg0_mca2c1ba6f4984ad5, LivingEntity arg1_mca2c1ba6f4984ad5) {
      Brain<?> local2_1_mca2c1ba6f4984ad5 = arg0_mca2c1ba6f4984ad5.getBrain();
      return !local2_1_mca2c1ba6f4984ad5.hasMemoryValue(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
         ? false
         : local2_1_mca2c1ba6f4984ad5.getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES).get().contains(arg1_mca2c1ba6f4984ad5);
   }

   public static boolean targetIsValid(
      Brain<?> arg0_m7e78170b941f779c, MemoryModuleType<? extends LivingEntity> arg1_m7e78170b941f779c, EntityType<?> arg2_m7e78170b941f779c
   ) {
      return targetIsValid(arg0_m7e78170b941f779c, arg1_m7e78170b941f779c, arg1_m8f47839544b1fb98 -> arg1_m8f47839544b1fb98.getType() == arg2_m7e78170b941f779c);
   }

   public static void lookAtEntity(LivingEntity arg0_m0cdba4da7e879915, LivingEntity arg1_m0cdba4da7e879915) {
      arg0_m0cdba4da7e879915.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, new EntityTracker(arg1_m0cdba4da7e879915, true));
   }

   private BehaviorUtils() {
   }

   public static void setWalkAndLookTargetMemories(
      LivingEntity arg0_m7bc77acc942ea853, PositionTracker arg1_m7bc77acc942ea853, float arg2_m7bc77acc942ea853, int arg3_m7bc77acc942ea853
   ) {
      WalkTarget local4_1_m7bc77acc942ea853 = new WalkTarget(arg1_m7bc77acc942ea853, arg2_m7bc77acc942ea853, arg3_m7bc77acc942ea853);
      arg0_m7bc77acc942ea853.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, arg1_m7bc77acc942ea853);
      arg0_m7bc77acc942ea853.getBrain().setMemory(MemoryModuleType.WALK_TARGET, local4_1_m7bc77acc942ea853);
   }

   @Nullable
   public static Vec3 getRandomSwimmablePos(PathfinderMob arg0_m51e8932a457c3630, int arg1_m51e8932a457c3630, int arg2_m51e8932a457c3630) {
      Vec3 local3_1_m51e8932a457c3630 = DefaultRandomPos.getPos(arg0_m51e8932a457c3630, arg1_m51e8932a457c3630, arg2_m51e8932a457c3630);
      int local4_2_m51e8932a457c3630 = 0;

      while (
         local3_1_m51e8932a457c3630 != null
            && !arg0_m51e8932a457c3630.level().getBlockState(BlockPos.containing(local3_1_m51e8932a457c3630)).isPathfindable(PathComputationType.WATER)
            && local4_2_m51e8932a457c3630++ < 10
      ) {
         local3_1_m51e8932a457c3630 = DefaultRandomPos.getPos(arg0_m51e8932a457c3630, arg1_m51e8932a457c3630, arg2_m51e8932a457c3630);
      }

      return local3_1_m51e8932a457c3630;
   }

   private static void lookAtEachOther(LivingEntity arg0_mbd857d2ec615afc7, LivingEntity arg1_mbd857d2ec615afc7) {
      lookAtEntity(arg0_mbd857d2ec615afc7, arg1_mbd857d2ec615afc7);
      lookAtEntity(arg1_mbd857d2ec615afc7, arg0_mbd857d2ec615afc7);
   }

   public static boolean entityIsVisible(Brain<?> arg0_m41ea1330d2b3ea9a, LivingEntity arg1_m41ea1330d2b3ea9a) {
      Optional<NearestVisibleLivingEntities> local2_1_m41ea1330d2b3ea9a = arg0_m41ea1330d2b3ea9a.getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES);
      return local2_1_m41ea1330d2b3ea9a.isPresent() && local2_1_m41ea1330d2b3ea9a.get().contains(arg1_m41ea1330d2b3ea9a);
   }

   public static SectionPos findSectionClosestToVillage(ServerLevel arg0_m63eab86099c922e3, SectionPos arg1_m63eab86099c922e3, int arg2_m63eab86099c922e3) {
      int local3_1_m63eab86099c922e3 = arg0_m63eab86099c922e3.sectionsToVillage(arg1_m63eab86099c922e3);
      return SectionPos.cube(arg1_m63eab86099c922e3, arg2_m63eab86099c922e3)
         .filter(arg2_m172cea33816f9b0b -> arg0_m63eab86099c922e3.sectionsToVillage(arg2_m172cea33816f9b0b) < local3_1_m63eab86099c922e3)
         .min(Comparator.comparingInt(arg0_m63eab86099c922e3::sectionsToVillage))
         .orElse(arg1_m63eab86099c922e3);
   }

   private static void setWalkAndLookTargetMemoriesToEachOther(
      LivingEntity arg0_m165d8e088ea91ce9, LivingEntity arg1_m165d8e088ea91ce9, float arg2_m165d8e088ea91ce9, int arg3_m165d8e088ea91ce9
   ) {
      setWalkAndLookTargetMemories(arg0_m165d8e088ea91ce9, arg1_m165d8e088ea91ce9, arg2_m165d8e088ea91ce9, arg3_m165d8e088ea91ce9);
      setWalkAndLookTargetMemories(arg1_m165d8e088ea91ce9, arg0_m165d8e088ea91ce9, arg2_m165d8e088ea91ce9, arg3_m165d8e088ea91ce9);
   }

   public static void throwItem(
      LivingEntity arg0_md7743a816ab32719,
      ItemStack arg1_md7743a816ab32719,
      Vec3 arg2_md7743a816ab32719,
      Vec3 arg3_md7743a816ab32719,
      float arg4_md7743a816ab32719
   ) {
      double local5_1_md7743a816ab32719 = arg0_md7743a816ab32719.getEyeY() - arg4_md7743a816ab32719;
      ItemEntity local7_2_md7743a816ab32719 = new ItemEntity(
         arg0_md7743a816ab32719.level(), arg0_md7743a816ab32719.getX(), local5_1_md7743a816ab32719, arg0_md7743a816ab32719.getZ(), arg1_md7743a816ab32719
      );
      local7_2_md7743a816ab32719.setThrower(arg0_md7743a816ab32719);
      Vec3 local8_3_md7743a816ab32719 = arg2_md7743a816ab32719.subtract(arg0_md7743a816ab32719.position());
      local8_3_md7743a816ab32719 = local8_3_md7743a816ab32719.normalize()
         .multiply(arg3_md7743a816ab32719.x, arg3_md7743a816ab32719.y, arg3_md7743a816ab32719.z);
      local7_2_md7743a816ab32719.setDeltaMovement(local8_3_md7743a816ab32719);
      local7_2_md7743a816ab32719.setDefaultPickUpDelay();
      arg0_md7743a816ab32719.level().addFreshEntity(local7_2_md7743a816ab32719);
   }

   public static void lockGazeAndWalkToEachOther(
      LivingEntity arg0_mdbfdef1e1b6d2d7b, LivingEntity arg1_mdbfdef1e1b6d2d7b, float arg2_mdbfdef1e1b6d2d7b, int arg3_mdbfdef1e1b6d2d7b
   ) {
      lookAtEachOther(arg0_mdbfdef1e1b6d2d7b, arg1_mdbfdef1e1b6d2d7b);
      setWalkAndLookTargetMemoriesToEachOther(arg0_mdbfdef1e1b6d2d7b, arg1_mdbfdef1e1b6d2d7b, arg2_mdbfdef1e1b6d2d7b, arg3_mdbfdef1e1b6d2d7b);
   }

   public static void setWalkAndLookTargetMemories(
      LivingEntity arg0_m98273330d70aae4f, BlockPos arg1_m98273330d70aae4f, float arg2_m98273330d70aae4f, int arg3_m98273330d70aae4f
   ) {
      setWalkAndLookTargetMemories(arg0_m98273330d70aae4f, new BlockPosTracker(arg1_m98273330d70aae4f), arg2_m98273330d70aae4f, arg3_m98273330d70aae4f);
   }

   public static boolean isOtherTargetMuchFurtherAwayThanCurrentAttackTarget(
      LivingEntity arg0_mf0161d75ef28f543, LivingEntity arg1_mf0161d75ef28f543, double arg2_mf0161d75ef28f543
   ) {
      Optional<LivingEntity> local4_1_mf0161d75ef28f543 = arg0_mf0161d75ef28f543.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET);
      if (local4_1_mf0161d75ef28f543.isEmpty()) {
         return false;
      }

      double local5_3_mf0161d75ef28f543 = arg0_mf0161d75ef28f543.distanceToSqr(local4_1_mf0161d75ef28f543.get().position());
      double local7_4_mf0161d75ef28f543 = arg0_mf0161d75ef28f543.distanceToSqr(arg1_mf0161d75ef28f543.position());
      return local7_4_mf0161d75ef28f543 > local5_3_mf0161d75ef28f543 + arg2_mf0161d75ef28f543 * arg2_mf0161d75ef28f543;
   }

   public static Optional<LivingEntity> getLivingEntityFromUUIDMemory(LivingEntity arg0_ma95cc463454ca353, MemoryModuleType<UUID> arg1_ma95cc463454ca353) {
      Optional<UUID> local2_1_ma95cc463454ca353 = arg0_ma95cc463454ca353.getBrain().getMemory(arg1_ma95cc463454ca353);
      return local2_1_ma95cc463454ca353.<Entity>map(arg1_m321362c3ee133993 -> ((ServerLevel)arg0_ma95cc463454ca353.level()).getEntity(arg1_m321362c3ee133993))
         .map(arg0_m3462e9fd9aa0c0f1 -> arg0_m3462e9fd9aa0c0f1 instanceof LivingEntity local1_1_m3462e9fd9aa0c0f1 ? local1_1_m3462e9fd9aa0c0f1 : null);
   }

   public static void setWalkAndLookTargetMemories(
      LivingEntity arg0_m80ba149ccc036b94, Entity arg1_m80ba149ccc036b94, float arg2_m80ba149ccc036b94, int arg3_m80ba149ccc036b94
   ) {
      setWalkAndLookTargetMemories(arg0_m80ba149ccc036b94, new EntityTracker(arg1_m80ba149ccc036b94, true), arg2_m80ba149ccc036b94, arg3_m80ba149ccc036b94);
   }

   public static LivingEntity getNearestTarget(
      LivingEntity arg0_m6f0fd4079b8f0c22, Optional<LivingEntity> arg1_m6f0fd4079b8f0c22, LivingEntity arg2_m6f0fd4079b8f0c22
   ) {
      return arg1_m6f0fd4079b8f0c22.isEmpty()
         ? arg2_m6f0fd4079b8f0c22
         : getTargetNearestMe(arg0_m6f0fd4079b8f0c22, arg1_m6f0fd4079b8f0c22.get(), arg2_m6f0fd4079b8f0c22);
   }

   public static LivingEntity getTargetNearestMe(LivingEntity arg0_m2c4edf784d4957e8, LivingEntity arg1_m2c4edf784d4957e8, LivingEntity arg2_m2c4edf784d4957e8) {
      Vec3 local3_1_m2c4edf784d4957e8 = arg1_m2c4edf784d4957e8.position();
      Vec3 local4_2_m2c4edf784d4957e8 = arg2_m2c4edf784d4957e8.position();
      return arg0_m2c4edf784d4957e8.distanceToSqr(local3_1_m2c4edf784d4957e8) < arg0_m2c4edf784d4957e8.distanceToSqr(local4_2_m2c4edf784d4957e8)
         ? arg1_m2c4edf784d4957e8
         : arg2_m2c4edf784d4957e8;
   }

   public static boolean isBreeding(LivingEntity arg0_ma5e47129bab096de) {
      return arg0_ma5e47129bab096de.getBrain().hasMemoryValue(MemoryModuleType.BREED_TARGET);
   }

   public static void throwItem(LivingEntity arg0_m3505bf5dcdbc456c, ItemStack arg1_m3505bf5dcdbc456c, Vec3 arg2_m3505bf5dcdbc456c) {
      Vec3 local3_1_m3505bf5dcdbc456c = new Vec3(0.3F, 0.3F, 0.3F);
      throwItem(arg0_m3505bf5dcdbc456c, arg1_m3505bf5dcdbc456c, arg2_m3505bf5dcdbc456c, local3_1_m3505bf5dcdbc456c, 0.3F);
   }
}
