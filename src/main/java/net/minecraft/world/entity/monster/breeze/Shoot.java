package net.minecraft.world.entity.monster.breeze;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.ImmutableMap;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.windcharge.BreezeWindCharge;
import net.minecraft.world.item.ItemStack;

public class Shoot extends Behavior<Breeze> {
   private static final int ATTACK_RANGE_MAX_SQRT = 256;
   private static final int UNCERTAINTY_BASE = 5;
   private static final int UNCERTAINTY_MULTIPLIER = 4;
   private static final float PROJECTILE_MOVEMENT_SCALE = 0.7F;
   private static final int SHOOT_INITIAL_DELAY_TICKS = Math.round(15.0F);
   private static final int SHOOT_RECOVER_DELAY_TICKS = Math.round(4.0F);
   private static final int SHOOT_COOLDOWN_TICKS = Math.round(10.0F);

   private static boolean isTargetWithinRange(Breeze arg0_m302af202baacabcc, LivingEntity arg1_m302af202baacabcc) {
      double local2_1_m302af202baacabcc = arg0_m302af202baacabcc.position().distanceToSqr(arg1_m302af202baacabcc.position());
      return local2_1_m302af202baacabcc < 256.0;
   }

   protected void tick(ServerLevel arg0_m90af0f212d991d9b, Breeze arg1_m90af0f212d991d9b, long arg2_m90af0f212d991d9b) {
      Brain<Breeze> local5_1_m90af0f212d991d9b = arg1_m90af0f212d991d9b.getBrain();
      LivingEntity local6_2_m90af0f212d991d9b = local5_1_m90af0f212d991d9b.getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null);
      if (local6_2_m90af0f212d991d9b != null) {
         arg1_m90af0f212d991d9b.lookAt(EntityAnchorArgument.Anchor.EYES, local6_2_m90af0f212d991d9b.position());
         if (!local5_1_m90af0f212d991d9b.getMemory(MemoryModuleType.BREEZE_SHOOT_CHARGING).isPresent()
            && !local5_1_m90af0f212d991d9b.getMemory(MemoryModuleType.BREEZE_SHOOT_RECOVERING).isPresent()) {
            local5_1_m90af0f212d991d9b.setMemoryWithExpiry(MemoryModuleType.BREEZE_SHOOT_RECOVERING, Unit.INSTANCE, SHOOT_RECOVER_DELAY_TICKS);
            double local7_3_m90af0f212d991d9b = local6_2_m90af0f212d991d9b.getX() - arg1_m90af0f212d991d9b.getX();
            double local9_6_m90af0f212d991d9b = local6_2_m90af0f212d991d9b.getY(local6_2_m90af0f212d991d9b.isPassenger() ? 0.8 : 0.3)
               - arg1_m90af0f212d991d9b.getFiringYPosition();
            double local11_7_m90af0f212d991d9b = local6_2_m90af0f212d991d9b.getZ() - arg1_m90af0f212d991d9b.getZ();
            Projectile.spawnProjectileUsingShoot(
               new BreezeWindCharge(arg1_m90af0f212d991d9b, arg0_m90af0f212d991d9b),
               arg0_m90af0f212d991d9b,
               ItemStack.EMPTY,
               local7_3_m90af0f212d991d9b,
               local9_6_m90af0f212d991d9b,
               local11_7_m90af0f212d991d9b,
               0.7F,
               5 - arg0_m90af0f212d991d9b.getDifficulty().getId() * 4
            );
            arg1_m90af0f212d991d9b.playSound(SoundEvents.BREEZE_SHOOT, 1.5F, 1.0F);
         }
      }
   }

   protected void stop(ServerLevel arg0_m23f4b197d50063d3, Breeze arg1_m23f4b197d50063d3, long arg2_m23f4b197d50063d3) {
      if (arg1_m23f4b197d50063d3.getPose() == Pose.SHOOTING) {
         arg1_m23f4b197d50063d3.setPose(Pose.STANDING);
      }

      arg1_m23f4b197d50063d3.getBrain().setMemoryWithExpiry(MemoryModuleType.BREEZE_SHOOT_COOLDOWN, Unit.INSTANCE, SHOOT_COOLDOWN_TICKS);
      arg1_m23f4b197d50063d3.getBrain().eraseMemory(MemoryModuleType.BREEZE_SHOOT);
   }

   protected boolean checkExtraStartConditions(ServerLevel arg0_m1a085484670e3894, Breeze arg1_m1a085484670e3894) {
      return arg1_m1a085484670e3894.getPose() != Pose.STANDING
         ? false
         : arg1_m1a085484670e3894.getBrain()
            .getMemory(MemoryModuleType.ATTACK_TARGET)
            .map(arg1_ma2a4f8a855dc74db -> isTargetWithinRange(arg1_m1a085484670e3894, arg1_ma2a4f8a855dc74db))
            .map(arg1_m3abc5d2baabed5b4 -> {
               if (!arg1_m3abc5d2baabed5b4) {
                  arg1_m1a085484670e3894.getBrain().eraseMemory(MemoryModuleType.BREEZE_SHOOT);
               }

               return (Boolean)arg1_m3abc5d2baabed5b4;
            })
            .orElse(false);
   }

   protected void start(ServerLevel arg0_m344d61d817cc6a8c, Breeze arg1_m344d61d817cc6a8c, long arg2_m344d61d817cc6a8c) {
      arg1_m344d61d817cc6a8c.getBrain()
         .getMemory(MemoryModuleType.ATTACK_TARGET)
         .ifPresent(arg1_m0468db901e57a823 -> arg1_m344d61d817cc6a8c.setPose(Pose.SHOOTING));
      arg1_m344d61d817cc6a8c.getBrain().setMemoryWithExpiry(MemoryModuleType.BREEZE_SHOOT_CHARGING, Unit.INSTANCE, SHOOT_INITIAL_DELAY_TICKS);
      arg1_m344d61d817cc6a8c.playSound(SoundEvents.BREEZE_INHALE, 1.0F, 1.0F);
   }

   @VisibleForTesting
   public Shoot() {
      super(
         ImmutableMap.of(
            MemoryModuleType.ATTACK_TARGET,
            MemoryStatus.VALUE_PRESENT,
            MemoryModuleType.BREEZE_SHOOT_COOLDOWN,
            MemoryStatus.VALUE_ABSENT,
            MemoryModuleType.BREEZE_SHOOT_CHARGING,
            MemoryStatus.VALUE_ABSENT,
            MemoryModuleType.BREEZE_SHOOT_RECOVERING,
            MemoryStatus.VALUE_ABSENT,
            MemoryModuleType.BREEZE_SHOOT,
            MemoryStatus.VALUE_PRESENT,
            MemoryModuleType.WALK_TARGET,
            MemoryStatus.VALUE_ABSENT,
            MemoryModuleType.BREEZE_JUMP_TARGET,
            MemoryStatus.VALUE_ABSENT
         ),
         SHOOT_INITIAL_DELAY_TICKS + 1 + SHOOT_RECOVER_DELAY_TICKS
      );
   }

   protected boolean canStillUse(ServerLevel arg0_m365296dd42791704, Breeze arg1_m365296dd42791704, long arg2_m365296dd42791704) {
      return arg1_m365296dd42791704.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET)
         && arg1_m365296dd42791704.getBrain().hasMemoryValue(MemoryModuleType.BREEZE_SHOOT);
   }
}
