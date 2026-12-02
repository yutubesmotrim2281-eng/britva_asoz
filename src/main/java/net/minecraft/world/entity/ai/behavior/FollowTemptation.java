package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.Util;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.player.Player;

public class FollowTemptation extends Behavior<PathfinderMob> {
   public static final int TEMPTATION_COOLDOWN = 100;
   public static final double DEFAULT_CLOSE_ENOUGH_DIST = 2.5;
   public static final double BACKED_UP_CLOSE_ENOUGH_DIST = 3.5;
   private final Function<LivingEntity, Float> speedModifier;
   private final Function<LivingEntity, Double> closeEnoughDistance;

   protected boolean canStillUse(ServerLevel arg0_md6eb352dfac7f6b9, PathfinderMob arg1_md6eb352dfac7f6b9, long arg2_md6eb352dfac7f6b9) {
      return this.getTemptingPlayer(arg1_md6eb352dfac7f6b9).isPresent()
         && !arg1_md6eb352dfac7f6b9.getBrain().hasMemoryValue(MemoryModuleType.BREED_TARGET)
         && !arg1_md6eb352dfac7f6b9.getBrain().hasMemoryValue(MemoryModuleType.IS_PANICKING);
   }

   public FollowTemptation(Function<LivingEntity, Float> arg0_m76264a4e0cc16088) {
      this(arg0_m76264a4e0cc16088, arg0_ma126340605927e2c -> 2.5);
   }

   public FollowTemptation(Function<LivingEntity, Float> arg0_m1a531a8e47f8f325, Function<LivingEntity, Double> arg1_m1a531a8e47f8f325) {
      super(Util.make(() -> {
         Builder<MemoryModuleType<?>, MemoryStatus> local0_0_me4d81ee3d4ace9ca = ImmutableMap.builder();
         local0_0_me4d81ee3d4ace9ca.put(MemoryModuleType.LOOK_TARGET, MemoryStatus.REGISTERED);
         local0_0_me4d81ee3d4ace9ca.put(MemoryModuleType.WALK_TARGET, MemoryStatus.REGISTERED);
         local0_0_me4d81ee3d4ace9ca.put(MemoryModuleType.TEMPTATION_COOLDOWN_TICKS, MemoryStatus.VALUE_ABSENT);
         local0_0_me4d81ee3d4ace9ca.put(MemoryModuleType.IS_TEMPTED, MemoryStatus.REGISTERED);
         local0_0_me4d81ee3d4ace9ca.put(MemoryModuleType.TEMPTING_PLAYER, MemoryStatus.VALUE_PRESENT);
         local0_0_me4d81ee3d4ace9ca.put(MemoryModuleType.BREED_TARGET, MemoryStatus.VALUE_ABSENT);
         local0_0_me4d81ee3d4ace9ca.put(MemoryModuleType.IS_PANICKING, MemoryStatus.VALUE_ABSENT);
         return local0_0_me4d81ee3d4ace9ca.build();
      }));
      this.speedModifier = arg0_m1a531a8e47f8f325;
      this.closeEnoughDistance = arg1_m1a531a8e47f8f325;
   }

   private Optional<Player> getTemptingPlayer(PathfinderMob arg0_m8d3d874070916fdc) {
      return arg0_m8d3d874070916fdc.getBrain().getMemory(MemoryModuleType.TEMPTING_PLAYER);
   }

   protected void start(ServerLevel arg0_m856e32357acb8b92, PathfinderMob arg1_m856e32357acb8b92, long arg2_m856e32357acb8b92) {
      arg1_m856e32357acb8b92.getBrain().setMemory(MemoryModuleType.IS_TEMPTED, true);
   }

   protected void stop(ServerLevel arg0_m5b4a7e455f3b04ed, PathfinderMob arg1_m5b4a7e455f3b04ed, long arg2_m5b4a7e455f3b04ed) {
      Brain<?> local5_1_m5b4a7e455f3b04ed = arg1_m5b4a7e455f3b04ed.getBrain();
      local5_1_m5b4a7e455f3b04ed.setMemory(MemoryModuleType.TEMPTATION_COOLDOWN_TICKS, 100);
      local5_1_m5b4a7e455f3b04ed.setMemory(MemoryModuleType.IS_TEMPTED, false);
      local5_1_m5b4a7e455f3b04ed.eraseMemory(MemoryModuleType.WALK_TARGET);
      local5_1_m5b4a7e455f3b04ed.eraseMemory(MemoryModuleType.LOOK_TARGET);
   }

   protected float getSpeedModifier(PathfinderMob arg0_me8c530e6d39a11ae) {
      return this.speedModifier.apply(arg0_me8c530e6d39a11ae);
   }

   @Override
   protected boolean timedOut(long arg0_me3f2ab8b9b9d8e7a) {
      return false;
   }

   protected void tick(ServerLevel arg0_m2f2becf9d52c70e9, PathfinderMob arg1_m2f2becf9d52c70e9, long arg2_m2f2becf9d52c70e9) {
      Player local5_1_m2f2becf9d52c70e9 = this.getTemptingPlayer(arg1_m2f2becf9d52c70e9).get();
      Brain<?> local6_2_m2f2becf9d52c70e9 = arg1_m2f2becf9d52c70e9.getBrain();
      local6_2_m2f2becf9d52c70e9.setMemory(MemoryModuleType.LOOK_TARGET, new EntityTracker(local5_1_m2f2becf9d52c70e9, true));
      double local7_3_m2f2becf9d52c70e9 = this.closeEnoughDistance.apply(arg1_m2f2becf9d52c70e9);
      if (arg1_m2f2becf9d52c70e9.distanceToSqr(local5_1_m2f2becf9d52c70e9) < Mth.square(local7_3_m2f2becf9d52c70e9)) {
         local6_2_m2f2becf9d52c70e9.eraseMemory(MemoryModuleType.WALK_TARGET);
      } else {
         local6_2_m2f2becf9d52c70e9.setMemory(
            MemoryModuleType.WALK_TARGET,
            new WalkTarget(new EntityTracker(local5_1_m2f2becf9d52c70e9, false), this.getSpeedModifier(arg1_m2f2becf9d52c70e9), 2)
         );
      }
   }
}
