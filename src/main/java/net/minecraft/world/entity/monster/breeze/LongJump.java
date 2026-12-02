package net.minecraft.world.entity.monster.breeze;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Map;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Unit;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.LongJumpUtil;
import net.minecraft.world.entity.ai.behavior.Swim;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class LongJump extends Behavior<Breeze> {
   private static final int REQUIRED_AIR_BLOCKS_ABOVE = 4;
   private static final int JUMP_COOLDOWN_TICKS = 10;
   private static final int JUMP_COOLDOWN_WHEN_HURT_TICKS = 2;
   private static final int INHALING_DURATION_TICKS = Math.round(10.0F);
   private static final float DEFAULT_FOLLOW_RANGE = 24.0F;
   private static final float DEFAULT_MAX_JUMP_VELOCITY = 1.4F;
   private static final float MAX_JUMP_VELOCITY_MULTIPLIER = 0.058333334F;
   private static final ObjectArrayList<Integer> ALLOWED_ANGLES = new ObjectArrayList<>(Lists.newArrayList(40, 55, 60, 75, 80));

   public static boolean canRun(ServerLevel arg0_m3a91d4e88986cb57, Breeze arg1_m3a91d4e88986cb57) {
      if (!arg1_m3a91d4e88986cb57.onGround() && !arg1_m3a91d4e88986cb57.isInWater()) {
         return false;
      }

      if (Swim.shouldSwim(arg1_m3a91d4e88986cb57)) {
         return false;
      }

      if (arg1_m3a91d4e88986cb57.getBrain().checkMemory(MemoryModuleType.BREEZE_JUMP_TARGET, MemoryStatus.VALUE_PRESENT)) {
         return true;
      }

      LivingEntity local2_4_m3a91d4e88986cb57 = arg1_m3a91d4e88986cb57.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null);
      if (local2_4_m3a91d4e88986cb57 == null) {
         return false;
      }

      if (outOfAggroRange(arg1_m3a91d4e88986cb57, local2_4_m3a91d4e88986cb57)) {
         arg1_m3a91d4e88986cb57.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
         return false;
      }

      if (tooCloseForJump(arg1_m3a91d4e88986cb57, local2_4_m3a91d4e88986cb57)) {
         return false;
      }

      if (!canJumpFromCurrentPosition(arg0_m3a91d4e88986cb57, arg1_m3a91d4e88986cb57)) {
         return false;
      }

      BlockPos local3_9_m3a91d4e88986cb57 = snapToSurface(
         arg1_m3a91d4e88986cb57, BreezeUtil.randomPointBehindTarget(local2_4_m3a91d4e88986cb57, arg1_m3a91d4e88986cb57.getRandom())
      );
      if (local3_9_m3a91d4e88986cb57 == null) {
         return false;
      }

      BlockState local4_11_m3a91d4e88986cb57 = arg0_m3a91d4e88986cb57.getBlockState(local3_9_m3a91d4e88986cb57.below());
      if (arg1_m3a91d4e88986cb57.getType().isBlockDangerous(local4_11_m3a91d4e88986cb57)) {
         return false;
      }

      if (!BreezeUtil.hasLineOfSight(arg1_m3a91d4e88986cb57, local3_9_m3a91d4e88986cb57.getCenter())
         && !BreezeUtil.hasLineOfSight(arg1_m3a91d4e88986cb57, local3_9_m3a91d4e88986cb57.above(4).getCenter())) {
         return false;
      }

      arg1_m3a91d4e88986cb57.getBrain().setMemory(MemoryModuleType.BREEZE_JUMP_TARGET, local3_9_m3a91d4e88986cb57);
      return true;
   }

   protected void start(ServerLevel arg0_mf017a2cedf98720c, Breeze arg1_mf017a2cedf98720c, long arg2_mf017a2cedf98720c) {
      if (arg1_mf017a2cedf98720c.getBrain().checkMemory(MemoryModuleType.BREEZE_JUMP_INHALING, MemoryStatus.VALUE_ABSENT)) {
         arg1_mf017a2cedf98720c.getBrain().setMemoryWithExpiry(MemoryModuleType.BREEZE_JUMP_INHALING, Unit.INSTANCE, INHALING_DURATION_TICKS);
      }

      arg1_mf017a2cedf98720c.setPose(Pose.INHALING);
      arg0_mf017a2cedf98720c.playSound(null, arg1_mf017a2cedf98720c, SoundEvents.BREEZE_CHARGE, SoundSource.HOSTILE, 1.0F, 1.0F);
      arg1_mf017a2cedf98720c.getBrain()
         .getMemory(MemoryModuleType.BREEZE_JUMP_TARGET)
         .ifPresent(arg1_mb50bef342ae0f741 -> arg1_mf017a2cedf98720c.lookAt(EntityAnchorArgument.Anchor.EYES, arg1_mb50bef342ae0f741.getCenter()));
   }

   private static boolean tooCloseForJump(Breeze arg0_mc2bbdd2bc42e1ae5, LivingEntity arg1_mc2bbdd2bc42e1ae5) {
      return arg1_mc2bbdd2bc42e1ae5.distanceTo(arg0_mc2bbdd2bc42e1ae5) - 4.0F <= 0.0F;
   }

   @VisibleForTesting
   public LongJump() {
      super(
         Map.of(
            MemoryModuleType.ATTACK_TARGET,
            MemoryStatus.VALUE_PRESENT,
            MemoryModuleType.BREEZE_JUMP_COOLDOWN,
            MemoryStatus.VALUE_ABSENT,
            MemoryModuleType.BREEZE_JUMP_INHALING,
            MemoryStatus.REGISTERED,
            MemoryModuleType.BREEZE_JUMP_TARGET,
            MemoryStatus.REGISTERED,
            MemoryModuleType.BREEZE_SHOOT,
            MemoryStatus.VALUE_ABSENT,
            MemoryModuleType.WALK_TARGET,
            MemoryStatus.VALUE_ABSENT,
            MemoryModuleType.BREEZE_LEAVING_WATER,
            MemoryStatus.REGISTERED
         ),
         200
      );
   }

   @Nullable
   private static BlockPos snapToSurface(LivingEntity arg0_m51d62a3f1f996660, Vec3 arg1_m51d62a3f1f996660) {
      ClipContext local2_1_m51d62a3f1f996660 = new ClipContext(
         arg1_m51d62a3f1f996660,
         arg1_m51d62a3f1f996660.relative(Direction.DOWN, 10.0),
         ClipContext.Block.COLLIDER,
         ClipContext.Fluid.NONE,
         arg0_m51d62a3f1f996660
      );
      HitResult local3_2_m51d62a3f1f996660 = arg0_m51d62a3f1f996660.level().clip(local2_1_m51d62a3f1f996660);
      if (local3_2_m51d62a3f1f996660.getType() == HitResult.Type.BLOCK) {
         return BlockPos.containing(local3_2_m51d62a3f1f996660.getLocation()).above();
      }

      ClipContext local4_4_m51d62a3f1f996660 = new ClipContext(
         arg1_m51d62a3f1f996660,
         arg1_m51d62a3f1f996660.relative(Direction.UP, 10.0),
         ClipContext.Block.COLLIDER,
         ClipContext.Fluid.NONE,
         arg0_m51d62a3f1f996660
      );
      HitResult local5_5_m51d62a3f1f996660 = arg0_m51d62a3f1f996660.level().clip(local4_4_m51d62a3f1f996660);
      return local5_5_m51d62a3f1f996660.getType() == HitResult.Type.BLOCK ? BlockPos.containing(local5_5_m51d62a3f1f996660.getLocation()).above() : null;
   }

   private static boolean isFinishedInhaling(Breeze arg0_m200162a14298011a) {
      return arg0_m200162a14298011a.getBrain().getMemory(MemoryModuleType.BREEZE_JUMP_INHALING).isEmpty() && arg0_m200162a14298011a.getPose() == Pose.INHALING;
   }

   private static Optional<Vec3> calculateOptimalJumpVector(Breeze arg0_mc2409c697dc5eb68, RandomSource arg1_mc2409c697dc5eb68, Vec3 arg2_mc2409c697dc5eb68) {
      for (int local4_2_mc2409c697dc5eb68 : Util.shuffledCopy(ALLOWED_ANGLES, arg1_mc2409c697dc5eb68)) {
         float local5_3_mc2409c697dc5eb68 = 0.058333334F * (float)arg0_mc2409c697dc5eb68.getAttributeValue(Attributes.FOLLOW_RANGE);
         Optional<Vec3> local6_4_mc2409c697dc5eb68 = LongJumpUtil.calculateJumpVectorForAngle(
            arg0_mc2409c697dc5eb68, arg2_mc2409c697dc5eb68, local5_3_mc2409c697dc5eb68, local4_2_mc2409c697dc5eb68, false
         );
         if (local6_4_mc2409c697dc5eb68.isPresent()) {
            if (arg0_mc2409c697dc5eb68.hasEffect(MobEffects.JUMP)) {
               double local7_5_mc2409c697dc5eb68 = local6_4_mc2409c697dc5eb68.get().normalize().y * arg0_mc2409c697dc5eb68.getJumpBoostPower();
               return local6_4_mc2409c697dc5eb68.map(arg1_m116371ddb60b2e73 -> arg1_m116371ddb60b2e73.add(0.0, local7_5_mc2409c697dc5eb68, 0.0));
            }

            return local6_4_mc2409c697dc5eb68;
         }
      }

      return Optional.empty();
   }

   private static boolean outOfAggroRange(Breeze arg0_m9bf37239f54998f6, LivingEntity arg1_m9bf37239f54998f6) {
      return !arg1_m9bf37239f54998f6.closerThan(arg0_m9bf37239f54998f6, arg0_m9bf37239f54998f6.getAttributeValue(Attributes.FOLLOW_RANGE));
   }

   protected void tick(ServerLevel arg0_m92dbe2d4dd187aa4, Breeze arg1_m92dbe2d4dd187aa4, long arg2_m92dbe2d4dd187aa4) {
      boolean local5_1_m92dbe2d4dd187aa4 = arg1_m92dbe2d4dd187aa4.isInWater();
      if (!local5_1_m92dbe2d4dd187aa4 && arg1_m92dbe2d4dd187aa4.getBrain().checkMemory(MemoryModuleType.BREEZE_LEAVING_WATER, MemoryStatus.VALUE_PRESENT)) {
         arg1_m92dbe2d4dd187aa4.getBrain().eraseMemory(MemoryModuleType.BREEZE_LEAVING_WATER);
      }

      if (isFinishedInhaling(arg1_m92dbe2d4dd187aa4)) {
         Vec3 local6_3_m92dbe2d4dd187aa4 = arg1_m92dbe2d4dd187aa4.getBrain()
            .getMemory(MemoryModuleType.BREEZE_JUMP_TARGET)
            .flatMap(
               arg1_me82a4f6eb5b38a82 -> calculateOptimalJumpVector(
                  arg1_m92dbe2d4dd187aa4, arg1_m92dbe2d4dd187aa4.getRandom(), Vec3.atBottomCenterOf(arg1_me82a4f6eb5b38a82)
               )
            )
            .orElse(null);
         if (local6_3_m92dbe2d4dd187aa4 == null) {
            arg1_m92dbe2d4dd187aa4.setPose(Pose.STANDING);
            return;
         }

         if (local5_1_m92dbe2d4dd187aa4) {
            arg1_m92dbe2d4dd187aa4.getBrain().setMemory(MemoryModuleType.BREEZE_LEAVING_WATER, Unit.INSTANCE);
         }

         arg1_m92dbe2d4dd187aa4.playSound(SoundEvents.BREEZE_JUMP, 1.0F, 1.0F);
         arg1_m92dbe2d4dd187aa4.setPose(Pose.LONG_JUMPING);
         arg1_m92dbe2d4dd187aa4.setYRot(arg1_m92dbe2d4dd187aa4.yBodyRot);
         arg1_m92dbe2d4dd187aa4.setDiscardFriction(true);
         arg1_m92dbe2d4dd187aa4.setDeltaMovement(local6_3_m92dbe2d4dd187aa4);
      } else if (isFinishedJumping(arg1_m92dbe2d4dd187aa4)) {
         arg1_m92dbe2d4dd187aa4.playSound(SoundEvents.BREEZE_LAND, 1.0F, 1.0F);
         arg1_m92dbe2d4dd187aa4.setPose(Pose.STANDING);
         arg1_m92dbe2d4dd187aa4.setDiscardFriction(false);
         boolean local6_8_m92dbe2d4dd187aa4 = arg1_m92dbe2d4dd187aa4.getBrain().hasMemoryValue(MemoryModuleType.HURT_BY);
         arg1_m92dbe2d4dd187aa4.getBrain().setMemoryWithExpiry(MemoryModuleType.BREEZE_JUMP_COOLDOWN, Unit.INSTANCE, local6_8_m92dbe2d4dd187aa4 ? 2L : 10L);
         arg1_m92dbe2d4dd187aa4.getBrain().setMemoryWithExpiry(MemoryModuleType.BREEZE_SHOOT, Unit.INSTANCE, 100L);
      }
   }

   protected boolean canStillUse(ServerLevel arg0_mef04f1bbbc86751b, Breeze arg1_mef04f1bbbc86751b, long arg2_mef04f1bbbc86751b) {
      return arg1_mef04f1bbbc86751b.getPose() != Pose.STANDING && !arg1_mef04f1bbbc86751b.getBrain().hasMemoryValue(MemoryModuleType.BREEZE_JUMP_COOLDOWN);
   }

   protected boolean checkExtraStartConditions(ServerLevel arg0_m0e279ab45853ea1f, Breeze arg1_m0e279ab45853ea1f) {
      return canRun(arg0_m0e279ab45853ea1f, arg1_m0e279ab45853ea1f);
   }

   private static boolean canJumpFromCurrentPosition(ServerLevel arg0_m8e51ee87254fd798, Breeze arg1_m8e51ee87254fd798) {
      BlockPos local2_1_m8e51ee87254fd798 = arg1_m8e51ee87254fd798.blockPosition();
      if (arg0_m8e51ee87254fd798.getBlockState(local2_1_m8e51ee87254fd798).is(Blocks.HONEY_BLOCK)) {
         return false;
      }

      for (int local3_3_m8e51ee87254fd798 = 1; local3_3_m8e51ee87254fd798 <= 4; local3_3_m8e51ee87254fd798++) {
         BlockPos local4_4_m8e51ee87254fd798 = local2_1_m8e51ee87254fd798.relative(Direction.UP, local3_3_m8e51ee87254fd798);
         if (!arg0_m8e51ee87254fd798.getBlockState(local4_4_m8e51ee87254fd798).isAir()
            && !arg0_m8e51ee87254fd798.getFluidState(local4_4_m8e51ee87254fd798).is(FluidTags.WATER)) {
            return false;
         }
      }

      return true;
   }

   private static boolean isFinishedJumping(Breeze arg0_mc6adbbd573ff2ea2) {
      boolean local1_3_mc6adbbd573ff2ea2 = arg0_mc6adbbd573ff2ea2.getPose() == Pose.LONG_JUMPING;
      boolean local2_4_mc6adbbd573ff2ea2 = arg0_mc6adbbd573ff2ea2.onGround();
      boolean local3_7_mc6adbbd573ff2ea2 = arg0_mc6adbbd573ff2ea2.isInWater()
         && arg0_mc6adbbd573ff2ea2.getBrain().checkMemory(MemoryModuleType.BREEZE_LEAVING_WATER, MemoryStatus.VALUE_ABSENT);
      return local1_3_mc6adbbd573ff2ea2 && (local2_4_mc6adbbd573ff2ea2 || local3_7_mc6adbbd573ff2ea2);
   }

   protected void stop(ServerLevel arg0_m1ffc817a371c5aab, Breeze arg1_m1ffc817a371c5aab, long arg2_m1ffc817a371c5aab) {
      if (arg1_m1ffc817a371c5aab.getPose() == Pose.LONG_JUMPING || arg1_m1ffc817a371c5aab.getPose() == Pose.INHALING) {
         arg1_m1ffc817a371c5aab.setPose(Pose.STANDING);
      }

      arg1_m1ffc817a371c5aab.getBrain().eraseMemory(MemoryModuleType.BREEZE_JUMP_TARGET);
      arg1_m1ffc817a371c5aab.getBrain().eraseMemory(MemoryModuleType.BREEZE_JUMP_INHALING);
      arg1_m1ffc817a371c5aab.getBrain().eraseMemory(MemoryModuleType.BREEZE_LEAVING_WATER);
   }
}
