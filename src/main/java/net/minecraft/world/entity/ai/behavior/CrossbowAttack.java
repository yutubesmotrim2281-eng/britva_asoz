package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.monster.CrossbowAttackMob;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ChargedProjectiles;

public class CrossbowAttack<E extends Mob & CrossbowAttackMob, T extends LivingEntity> extends Behavior<E> {
   private static final int TIMEOUT = 1200;
   private int attackDelay;
   private CrossbowAttack.CrossbowState crossbowState = CrossbowAttack.CrossbowState.UNCHARGED;

   private static LivingEntity getAttackTarget(LivingEntity arg0_md5f832258757a9d9) {
      return arg0_md5f832258757a9d9.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).get();
   }

   protected void tick(ServerLevel arg0_m3f69b966c6ad9155, E arg1_m3f69b966c6ad9155, long arg2_m3f69b966c6ad9155) {
      LivingEntity local5_1_m3f69b966c6ad9155 = getAttackTarget(arg1_m3f69b966c6ad9155);
      this.lookAtTarget(arg1_m3f69b966c6ad9155, local5_1_m3f69b966c6ad9155);
      this.crossbowAttack(arg1_m3f69b966c6ad9155, local5_1_m3f69b966c6ad9155);
   }

   protected boolean checkExtraStartConditions(ServerLevel arg0_m30c80f89179aca98, E arg1_m30c80f89179aca98) {
      LivingEntity local3_1_m30c80f89179aca98 = getAttackTarget(arg1_m30c80f89179aca98);
      return arg1_m30c80f89179aca98.isHolding(Items.CROSSBOW)
         && BehaviorUtils.canSee(arg1_m30c80f89179aca98, local3_1_m30c80f89179aca98)
         && BehaviorUtils.isWithinAttackRange(arg1_m30c80f89179aca98, local3_1_m30c80f89179aca98, 0);
   }

   protected void stop(ServerLevel arg0_md82287b66ee7dd83, E arg1_md82287b66ee7dd83, long arg2_md82287b66ee7dd83) {
      if (arg1_md82287b66ee7dd83.isUsingItem()) {
         arg1_md82287b66ee7dd83.stopUsingItem();
      }

      if (arg1_md82287b66ee7dd83.isHolding(Items.CROSSBOW)) {
         arg1_md82287b66ee7dd83.setChargingCrossbow(false);
         arg1_md82287b66ee7dd83.getUseItem().set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY);
      }
   }

   private void lookAtTarget(Mob arg0_m56776586390ba7b8, LivingEntity arg1_m56776586390ba7b8) {
      arg0_m56776586390ba7b8.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, new EntityTracker(arg1_m56776586390ba7b8, true));
   }

   private void crossbowAttack(E arg0_mf34bc8a3a54eb705, LivingEntity arg1_mf34bc8a3a54eb705) {
      if (this.crossbowState == CrossbowAttack.CrossbowState.UNCHARGED) {
         arg0_mf34bc8a3a54eb705.startUsingItem(ProjectileUtil.getWeaponHoldingHand(arg0_mf34bc8a3a54eb705, Items.CROSSBOW));
         this.crossbowState = CrossbowAttack.CrossbowState.CHARGING;
         arg0_mf34bc8a3a54eb705.setChargingCrossbow(true);
      } else if (this.crossbowState == CrossbowAttack.CrossbowState.CHARGING) {
         if (!arg0_mf34bc8a3a54eb705.isUsingItem()) {
            this.crossbowState = CrossbowAttack.CrossbowState.UNCHARGED;
         }

         int local3_3_mf34bc8a3a54eb705 = arg0_mf34bc8a3a54eb705.getTicksUsingItem();
         ItemStack local4_4_mf34bc8a3a54eb705 = arg0_mf34bc8a3a54eb705.getUseItem();
         if (local3_3_mf34bc8a3a54eb705 >= CrossbowItem.getChargeDuration(local4_4_mf34bc8a3a54eb705, arg0_mf34bc8a3a54eb705)) {
            arg0_mf34bc8a3a54eb705.releaseUsingItem();
            this.crossbowState = CrossbowAttack.CrossbowState.CHARGED;
            this.attackDelay = 20 + arg0_mf34bc8a3a54eb705.getRandom().nextInt(20);
            arg0_mf34bc8a3a54eb705.setChargingCrossbow(false);
         }
      } else if (this.crossbowState == CrossbowAttack.CrossbowState.CHARGED) {
         this.attackDelay--;
         if (this.attackDelay == 0) {
            this.crossbowState = CrossbowAttack.CrossbowState.READY_TO_ATTACK;
         }
      } else if (this.crossbowState == CrossbowAttack.CrossbowState.READY_TO_ATTACK) {
         arg0_mf34bc8a3a54eb705.performRangedAttack(arg1_mf34bc8a3a54eb705, 1.0F);
         this.crossbowState = CrossbowAttack.CrossbowState.UNCHARGED;
      }
   }

   public CrossbowAttack() {
      super(ImmutableMap.of(MemoryModuleType.LOOK_TARGET, MemoryStatus.REGISTERED, MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT), 1200);
   }

   protected boolean canStillUse(ServerLevel arg0_me6d4b78ecdb56428, E arg1_me6d4b78ecdb56428, long arg2_me6d4b78ecdb56428) {
      return arg1_me6d4b78ecdb56428.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET)
         && this.checkExtraStartConditions(arg0_me6d4b78ecdb56428, arg1_me6d4b78ecdb56428);
   }

   enum CrossbowState {
      UNCHARGED,
      CHARGING,
      CHARGED,
      READY_TO_ATTACK;
   }
}
