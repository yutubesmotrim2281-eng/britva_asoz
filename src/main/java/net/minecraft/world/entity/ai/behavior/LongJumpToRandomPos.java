package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.random.WeightedEntry;
import net.minecraft.util.random.WeightedRandom;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.Vec3;

public class LongJumpToRandomPos<E extends Mob> extends Behavior<E> {
   protected static final int FIND_JUMP_TRIES = 20;
   private static final int PREPARE_JUMP_DURATION = 40;
   protected static final int MIN_PATHFIND_DISTANCE_TO_VALID_JUMP = 8;
   private static final int TIME_OUT_DURATION = 200;
   private static final List<Integer> ALLOWED_ANGLES = Lists.newArrayList(65, 70, 75, 80);
   private final UniformInt timeBetweenLongJumps;
   protected final int maxLongJumpHeight;
   protected final int maxLongJumpWidth;
   protected final float maxJumpVelocityMultiplier;
   protected List<LongJumpToRandomPos.PossibleJump> jumpCandidates = Lists.newArrayList();
   protected Optional<Vec3> initialPosition = Optional.empty();
   @Nullable
   protected Vec3 chosenJump;
   protected int findJumpTries;
   protected long prepareJumpStart;
   private final Function<E, SoundEvent> getJumpSound;
   private final BiPredicate<E, BlockPos> acceptableLandingSpot;

   protected void tick(ServerLevel arg0_m3bf2666b3b430f24, E arg1_m3bf2666b3b430f24, long arg2_m3bf2666b3b430f24) {
      if (this.chosenJump != null) {
         if (arg2_m3bf2666b3b430f24 - this.prepareJumpStart >= 40L) {
            arg1_m3bf2666b3b430f24.setYRot(arg1_m3bf2666b3b430f24.yBodyRot);
            arg1_m3bf2666b3b430f24.setDiscardFriction(true);
            double local5_1_m3bf2666b3b430f24 = this.chosenJump.length();
            double local7_2_m3bf2666b3b430f24 = local5_1_m3bf2666b3b430f24 + arg1_m3bf2666b3b430f24.getJumpBoostPower();
            arg1_m3bf2666b3b430f24.setDeltaMovement(this.chosenJump.scale(local7_2_m3bf2666b3b430f24 / local5_1_m3bf2666b3b430f24));
            arg1_m3bf2666b3b430f24.getBrain().setMemory(MemoryModuleType.LONG_JUMP_MID_JUMP, true);
            arg0_m3bf2666b3b430f24.playSound(null, arg1_m3bf2666b3b430f24, this.getJumpSound.apply(arg1_m3bf2666b3b430f24), SoundSource.NEUTRAL, 1.0F, 1.0F);
         }
      } else {
         this.findJumpTries--;
         this.pickCandidate(arg0_m3bf2666b3b430f24, arg1_m3bf2666b3b430f24, arg2_m3bf2666b3b430f24);
      }
   }

   protected boolean canStillUse(ServerLevel arg0_m46512856952f89bf, Mob arg1_m46512856952f89bf, long arg2_m46512856952f89bf) {
      boolean local5_4_m46512856952f89bf = this.initialPosition.isPresent()
         && this.initialPosition.get().equals(arg1_m46512856952f89bf.position())
         && this.findJumpTries > 0
         && !arg1_m46512856952f89bf.isInWaterOrBubble()
         && (this.chosenJump != null || !this.jumpCandidates.isEmpty());
      if (!local5_4_m46512856952f89bf && arg1_m46512856952f89bf.getBrain().getMemory(MemoryModuleType.LONG_JUMP_MID_JUMP).isEmpty()) {
         arg1_m46512856952f89bf.getBrain()
            .setMemory(MemoryModuleType.LONG_JUMP_COOLDOWN_TICKS, this.timeBetweenLongJumps.sample(arg0_m46512856952f89bf.random) / 2);
         arg1_m46512856952f89bf.getBrain().eraseMemory(MemoryModuleType.LOOK_TARGET);
      }

      return local5_4_m46512856952f89bf;
   }

   public static <E extends Mob> boolean defaultAcceptableLandingSpot(E arg0_ma628d5d8b630ac05, BlockPos arg1_ma628d5d8b630ac05) {
      Level local2_1_ma628d5d8b630ac05 = arg0_ma628d5d8b630ac05.level();
      BlockPos local3_2_ma628d5d8b630ac05 = arg1_ma628d5d8b630ac05.below();
      return local2_1_ma628d5d8b630ac05.getBlockState(local3_2_ma628d5d8b630ac05).isSolidRender()
         && arg0_ma628d5d8b630ac05.getPathfindingMalus(WalkNodeEvaluator.getPathTypeStatic(arg0_ma628d5d8b630ac05, arg1_ma628d5d8b630ac05)) == 0.0F;
   }

   protected void pickCandidate(ServerLevel arg0_mb0d124d1c4312436, E arg1_mb0d124d1c4312436, long arg2_mb0d124d1c4312436) {
      while (!this.jumpCandidates.isEmpty()) {
         Optional<LongJumpToRandomPos.PossibleJump> local5_1_mb0d124d1c4312436 = this.getJumpCandidate(arg0_mb0d124d1c4312436);
         if (!local5_1_mb0d124d1c4312436.isEmpty()) {
            LongJumpToRandomPos.PossibleJump local6_2_mb0d124d1c4312436 = local5_1_mb0d124d1c4312436.get();
            BlockPos local7_3_mb0d124d1c4312436 = local6_2_mb0d124d1c4312436.getJumpTarget();
            if (this.isAcceptableLandingPosition(arg0_mb0d124d1c4312436, arg1_mb0d124d1c4312436, local7_3_mb0d124d1c4312436)) {
               Vec3 local8_4_mb0d124d1c4312436 = Vec3.atCenterOf(local7_3_mb0d124d1c4312436);
               Vec3 local9_5_mb0d124d1c4312436 = this.calculateOptimalJumpVector(arg1_mb0d124d1c4312436, local8_4_mb0d124d1c4312436);
               if (local9_5_mb0d124d1c4312436 != null) {
                  arg1_mb0d124d1c4312436.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, new BlockPosTracker(local7_3_mb0d124d1c4312436));
                  PathNavigation local10_6_mb0d124d1c4312436 = arg1_mb0d124d1c4312436.getNavigation();
                  Path local11_7_mb0d124d1c4312436 = local10_6_mb0d124d1c4312436.createPath(local7_3_mb0d124d1c4312436, 0, 8);
                  if (local11_7_mb0d124d1c4312436 == null || !local11_7_mb0d124d1c4312436.canReach()) {
                     this.chosenJump = local9_5_mb0d124d1c4312436;
                     this.prepareJumpStart = arg2_mb0d124d1c4312436;
                     return;
                  }
               }
            }
         }
      }
   }

   protected Optional<LongJumpToRandomPos.PossibleJump> getJumpCandidate(ServerLevel arg0_m2a22a29ef3e4fa0d) {
      Optional<LongJumpToRandomPos.PossibleJump> local2_1_m2a22a29ef3e4fa0d = WeightedRandom.getRandomItem(arg0_m2a22a29ef3e4fa0d.random, this.jumpCandidates);
      local2_1_m2a22a29ef3e4fa0d.ifPresent(this.jumpCandidates::remove);
      return local2_1_m2a22a29ef3e4fa0d;
   }

   public LongJumpToRandomPos(
      UniformInt arg0_m7a2947b6c3e2c322,
      int arg1_m7a2947b6c3e2c322,
      int arg2_m7a2947b6c3e2c322,
      float arg3_m7a2947b6c3e2c322,
      Function<E, SoundEvent> arg4_m7a2947b6c3e2c322,
      BiPredicate<E, BlockPos> arg5_m7a2947b6c3e2c322
   ) {
      super(
         ImmutableMap.of(
            MemoryModuleType.LOOK_TARGET,
            MemoryStatus.REGISTERED,
            MemoryModuleType.LONG_JUMP_COOLDOWN_TICKS,
            MemoryStatus.VALUE_ABSENT,
            MemoryModuleType.LONG_JUMP_MID_JUMP,
            MemoryStatus.VALUE_ABSENT
         ),
         200
      );
      this.timeBetweenLongJumps = arg0_m7a2947b6c3e2c322;
      this.maxLongJumpHeight = arg1_m7a2947b6c3e2c322;
      this.maxLongJumpWidth = arg2_m7a2947b6c3e2c322;
      this.maxJumpVelocityMultiplier = arg3_m7a2947b6c3e2c322;
      this.getJumpSound = arg4_m7a2947b6c3e2c322;
      this.acceptableLandingSpot = arg5_m7a2947b6c3e2c322;
   }

   protected void start(ServerLevel arg0_mc22efcf9fd690abf, E arg1_mc22efcf9fd690abf, long arg2_mc22efcf9fd690abf) {
      this.chosenJump = null;
      this.findJumpTries = 20;
      this.initialPosition = Optional.of(arg1_mc22efcf9fd690abf.position());
      BlockPos local5_1_mc22efcf9fd690abf = arg1_mc22efcf9fd690abf.blockPosition();
      int local6_2_mc22efcf9fd690abf = local5_1_mc22efcf9fd690abf.getX();
      int local7_3_mc22efcf9fd690abf = local5_1_mc22efcf9fd690abf.getY();
      int local8_4_mc22efcf9fd690abf = local5_1_mc22efcf9fd690abf.getZ();
      this.jumpCandidates = BlockPos.betweenClosedStream(
            local6_2_mc22efcf9fd690abf - this.maxLongJumpWidth,
            local7_3_mc22efcf9fd690abf - this.maxLongJumpHeight,
            local8_4_mc22efcf9fd690abf - this.maxLongJumpWidth,
            local6_2_mc22efcf9fd690abf + this.maxLongJumpWidth,
            local7_3_mc22efcf9fd690abf + this.maxLongJumpHeight,
            local8_4_mc22efcf9fd690abf + this.maxLongJumpWidth
         )
         .filter(arg1_maf0ae81347b8114f -> !arg1_maf0ae81347b8114f.equals(local5_1_mc22efcf9fd690abf))
         .map(
            arg1_mcf20427fd34b54cb -> new LongJumpToRandomPos.PossibleJump(
               arg1_mcf20427fd34b54cb.immutable(), Mth.ceil(local5_1_mc22efcf9fd690abf.distSqr(arg1_mcf20427fd34b54cb))
            )
         )
         .collect(Collectors.toCollection(Lists::newArrayList));
   }

   @Nullable
   protected Vec3 calculateOptimalJumpVector(Mob arg0_me3301984d3f7535c, Vec3 arg1_me3301984d3f7535c) {
      List<Integer> local3_1_me3301984d3f7535c = Lists.newArrayList(ALLOWED_ANGLES);
      Collections.shuffle(local3_1_me3301984d3f7535c);
      float local4_2_me3301984d3f7535c = (float)(arg0_me3301984d3f7535c.getAttributeValue(Attributes.JUMP_STRENGTH) * this.maxJumpVelocityMultiplier);

      for (int local6_4_me3301984d3f7535c : local3_1_me3301984d3f7535c) {
         Optional<Vec3> local7_5_me3301984d3f7535c = LongJumpUtil.calculateJumpVectorForAngle(
            arg0_me3301984d3f7535c, arg1_me3301984d3f7535c, local4_2_me3301984d3f7535c, local6_4_me3301984d3f7535c, true
         );
         if (local7_5_me3301984d3f7535c.isPresent()) {
            return local7_5_me3301984d3f7535c.get();
         }
      }

      return null;
   }

   private boolean isAcceptableLandingPosition(ServerLevel arg0_m4c4eab4b280a05aa, E arg1_m4c4eab4b280a05aa, BlockPos arg2_m4c4eab4b280a05aa) {
      BlockPos local4_1_m4c4eab4b280a05aa = arg1_m4c4eab4b280a05aa.blockPosition();
      int local5_2_m4c4eab4b280a05aa = local4_1_m4c4eab4b280a05aa.getX();
      int local6_3_m4c4eab4b280a05aa = local4_1_m4c4eab4b280a05aa.getZ();
      return local5_2_m4c4eab4b280a05aa == arg2_m4c4eab4b280a05aa.getX() && local6_3_m4c4eab4b280a05aa == arg2_m4c4eab4b280a05aa.getZ()
         ? false
         : this.acceptableLandingSpot.test(arg1_m4c4eab4b280a05aa, arg2_m4c4eab4b280a05aa);
   }

   protected boolean checkExtraStartConditions(ServerLevel arg0_m4b7556bf1fd4b8b0, Mob arg1_m4b7556bf1fd4b8b0) {
      boolean local3_3_m4b7556bf1fd4b8b0 = arg1_m4b7556bf1fd4b8b0.onGround()
         && !arg1_m4b7556bf1fd4b8b0.isInWater()
         && !arg1_m4b7556bf1fd4b8b0.isInLava()
         && !arg0_m4b7556bf1fd4b8b0.getBlockState(arg1_m4b7556bf1fd4b8b0.blockPosition()).is(Blocks.HONEY_BLOCK);
      if (!local3_3_m4b7556bf1fd4b8b0) {
         arg1_m4b7556bf1fd4b8b0.getBrain()
            .setMemory(MemoryModuleType.LONG_JUMP_COOLDOWN_TICKS, this.timeBetweenLongJumps.sample(arg0_m4b7556bf1fd4b8b0.random) / 2);
      }

      return local3_3_m4b7556bf1fd4b8b0;
   }

   public LongJumpToRandomPos(
      UniformInt arg0_m4d7ae7b12b0f17bc,
      int arg1_m4d7ae7b12b0f17bc,
      int arg2_m4d7ae7b12b0f17bc,
      float arg3_m4d7ae7b12b0f17bc,
      Function<E, SoundEvent> arg4_m4d7ae7b12b0f17bc
   ) {
      this(
         arg0_m4d7ae7b12b0f17bc,
         arg1_m4d7ae7b12b0f17bc,
         arg2_m4d7ae7b12b0f17bc,
         arg3_m4d7ae7b12b0f17bc,
         arg4_m4d7ae7b12b0f17bc,
         LongJumpToRandomPos::defaultAcceptableLandingSpot
      );
   }

   public static class PossibleJump extends WeightedEntry.IntrusiveBase {
      private final BlockPos jumpTarget;

      public PossibleJump(BlockPos arg0_ma8d2f3e5f429d4e8, int arg1_ma8d2f3e5f429d4e8) {
         super(arg1_ma8d2f3e5f429d4e8);
         this.jumpTarget = arg0_ma8d2f3e5f429d4e8;
      }

      public BlockPos getJumpTarget() {
         return this.jumpTarget;
      }
   }
}
