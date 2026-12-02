package net.minecraft.world.entity.ai.behavior;

import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.Util;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.animal.allay.AllayAi;
import net.minecraft.world.entity.npc.InventoryCarrier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class GoAndGiveItemsToTarget<E extends LivingEntity & InventoryCarrier> extends Behavior<E> {
   private static final int CLOSE_ENOUGH_DISTANCE_TO_TARGET = 3;
   private static final int ITEM_PICKUP_COOLDOWN_AFTER_THROWING = 60;
   private final Function<LivingEntity, Optional<PositionTracker>> targetPositionGetter;
   private final float speedModifier;

   private boolean canThrowItemToTarget(E arg0_m968a8deb51b221ca) {
      if (arg0_m968a8deb51b221ca.getInventory().isEmpty()) {
         return false;
      }

      Optional<PositionTracker> local2_2_m968a8deb51b221ca = this.targetPositionGetter.apply(arg0_m968a8deb51b221ca);
      return local2_2_m968a8deb51b221ca.isPresent();
   }

   @Override
   protected boolean canStillUse(ServerLevel arg0_m6416d678b2061895, E arg1_m6416d678b2061895, long arg2_m6416d678b2061895) {
      return this.canThrowItemToTarget(arg1_m6416d678b2061895);
   }

   @Override
   protected void tick(ServerLevel arg0_mec976cba2fbbc063, E arg1_mec976cba2fbbc063, long arg2_mec976cba2fbbc063) {
      Optional<PositionTracker> local5_1_mec976cba2fbbc063 = this.targetPositionGetter.apply(arg1_mec976cba2fbbc063);
      if (!local5_1_mec976cba2fbbc063.isEmpty()) {
         PositionTracker local6_2_mec976cba2fbbc063 = local5_1_mec976cba2fbbc063.get();
         double local7_3_mec976cba2fbbc063 = local6_2_mec976cba2fbbc063.currentPosition().distanceTo(arg1_mec976cba2fbbc063.getEyePosition());
         if (local7_3_mec976cba2fbbc063 < 3.0) {
            ItemStack local9_4_mec976cba2fbbc063 = arg1_mec976cba2fbbc063.getInventory().removeItem(0, 1);
            if (!local9_4_mec976cba2fbbc063.isEmpty()) {
               throwItem(arg1_mec976cba2fbbc063, local9_4_mec976cba2fbbc063, getThrowPosition(local6_2_mec976cba2fbbc063));
               if (arg1_mec976cba2fbbc063 instanceof Allay local10_5_mec976cba2fbbc063) {
                  AllayAi.getLikedPlayer(local10_5_mec976cba2fbbc063)
                     .ifPresent(
                        arg2_m6b72b83ad3257724 -> this.triggerDropItemOnBlock(local6_2_mec976cba2fbbc063, local9_4_mec976cba2fbbc063, arg2_m6b72b83ad3257724)
                     );
               }

               arg1_mec976cba2fbbc063.getBrain().setMemory(MemoryModuleType.ITEM_PICKUP_COOLDOWN_TICKS, 60);
            }
         }
      }
   }

   public static void throwItem(LivingEntity arg0_m6294b0fbbbe0d0e2, ItemStack arg1_m6294b0fbbbe0d0e2, Vec3 arg2_m6294b0fbbbe0d0e2) {
      Vec3 local3_1_m6294b0fbbbe0d0e2 = new Vec3(0.2F, 0.3F, 0.2F);
      BehaviorUtils.throwItem(arg0_m6294b0fbbbe0d0e2, arg1_m6294b0fbbbe0d0e2, arg2_m6294b0fbbbe0d0e2, local3_1_m6294b0fbbbe0d0e2, 0.2F);
      Level local4_2_m6294b0fbbbe0d0e2 = arg0_m6294b0fbbbe0d0e2.level();
      if (local4_2_m6294b0fbbbe0d0e2.getGameTime() % 7L == 0L && local4_2_m6294b0fbbbe0d0e2.random.nextDouble() < 0.9) {
         float local5_3_m6294b0fbbbe0d0e2 = Util.getRandom(Allay.THROW_SOUND_PITCHES, local4_2_m6294b0fbbbe0d0e2.getRandom());
         local4_2_m6294b0fbbbe0d0e2.playSound(null, arg0_m6294b0fbbbe0d0e2, SoundEvents.ALLAY_THROW, SoundSource.NEUTRAL, 1.0F, local5_3_m6294b0fbbbe0d0e2);
      }
   }

   public GoAndGiveItemsToTarget(
      Function<LivingEntity, Optional<PositionTracker>> arg0_m900ece9ad7a1bbf9, float arg1_m900ece9ad7a1bbf9, int arg2_m900ece9ad7a1bbf9
   ) {
      super(
         Map.of(
            MemoryModuleType.LOOK_TARGET,
            MemoryStatus.REGISTERED,
            MemoryModuleType.WALK_TARGET,
            MemoryStatus.REGISTERED,
            MemoryModuleType.ITEM_PICKUP_COOLDOWN_TICKS,
            MemoryStatus.REGISTERED
         ),
         arg2_m900ece9ad7a1bbf9
      );
      this.targetPositionGetter = arg0_m900ece9ad7a1bbf9;
      this.speedModifier = arg1_m900ece9ad7a1bbf9;
   }

   @Override
   protected void start(ServerLevel arg0_mb830fe687287d0c1, E arg1_mb830fe687287d0c1, long arg2_mb830fe687287d0c1) {
      this.targetPositionGetter
         .apply(arg1_mb830fe687287d0c1)
         .ifPresent(arg1_mf509bb241f52bc52 -> BehaviorUtils.setWalkAndLookTargetMemories(arg1_mb830fe687287d0c1, arg1_mf509bb241f52bc52, this.speedModifier, 3));
   }

   private static Vec3 getThrowPosition(PositionTracker arg0_mcb7d0cfb16cb5143) {
      return arg0_mcb7d0cfb16cb5143.currentPosition().add(0.0, 1.0, 0.0);
   }

   private void triggerDropItemOnBlock(PositionTracker arg0_m4d27f10c400857eb, ItemStack arg1_m4d27f10c400857eb, ServerPlayer arg2_m4d27f10c400857eb) {
      BlockPos local4_1_m4d27f10c400857eb = arg0_m4d27f10c400857eb.currentBlockPosition().below();
      CriteriaTriggers.ALLAY_DROP_ITEM_ON_BLOCK.trigger(arg2_m4d27f10c400857eb, local4_1_m4d27f10c400857eb, arg1_m4d27f10c400857eb);
   }

   @Override
   protected boolean checkExtraStartConditions(ServerLevel arg0_m3755f0a4711f0126, E arg1_m3755f0a4711f0126) {
      return this.canThrowItemToTarget(arg1_m3755f0a4711f0126);
   }
}
