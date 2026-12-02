package net.minecraft.world.entity;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.scores.Scoreboard;

public enum ConversionType {
   SINGLE(true) {
      @Override
      void convert(Mob arg0_md3554911ab738bb4, Mob arg1_md3554911ab738bb4, ConversionParams arg2_md3554911ab738bb4) {
         Entity local4_1_md3554911ab738bb4 = arg0_md3554911ab738bb4.getFirstPassenger();
         arg1_md3554911ab738bb4.copyPosition(arg0_md3554911ab738bb4);
         arg1_md3554911ab738bb4.setDeltaMovement(arg0_md3554911ab738bb4.getDeltaMovement());
         if (local4_1_md3554911ab738bb4 != null) {
            local4_1_md3554911ab738bb4.stopRiding();
            local4_1_md3554911ab738bb4.boardingCooldown = 0;

            for (Entity local6_3_md3554911ab738bb4 : arg1_md3554911ab738bb4.getPassengers()) {
               local6_3_md3554911ab738bb4.stopRiding();
               local6_3_md3554911ab738bb4.remove(Entity.RemovalReason.DISCARDED);
            }

            local4_1_md3554911ab738bb4.startRiding(arg1_md3554911ab738bb4);
         }

         Entity local5_7_md3554911ab738bb4 = arg0_md3554911ab738bb4.getVehicle();
         if (local5_7_md3554911ab738bb4 != null) {
            arg0_md3554911ab738bb4.stopRiding();
            arg1_md3554911ab738bb4.startRiding(local5_7_md3554911ab738bb4);
         }

         if (arg2_md3554911ab738bb4.keepEquipment()) {
            for (EquipmentSlot local7_10_md3554911ab738bb4 : EquipmentSlot.VALUES) {
               ItemStack local8_11_md3554911ab738bb4 = arg0_md3554911ab738bb4.getItemBySlot(local7_10_md3554911ab738bb4);
               if (!local8_11_md3554911ab738bb4.isEmpty()) {
                  arg1_md3554911ab738bb4.setItemSlot(local7_10_md3554911ab738bb4, local8_11_md3554911ab738bb4.copyAndClear());
                  arg1_md3554911ab738bb4.setDropChance(local7_10_md3554911ab738bb4, arg0_md3554911ab738bb4.getEquipmentDropChance(local7_10_md3554911ab738bb4));
               }
            }
         }

         arg1_md3554911ab738bb4.fallDistance = arg0_md3554911ab738bb4.fallDistance;
         arg1_md3554911ab738bb4.setSharedFlag(7, arg0_md3554911ab738bb4.isFallFlying());
         arg1_md3554911ab738bb4.lastHurtByPlayerTime = arg0_md3554911ab738bb4.lastHurtByPlayerTime;
         arg1_md3554911ab738bb4.hurtTime = arg0_md3554911ab738bb4.hurtTime;
         arg1_md3554911ab738bb4.yBodyRot = arg0_md3554911ab738bb4.yBodyRot;
         arg1_md3554911ab738bb4.setOnGround(arg0_md3554911ab738bb4.onGround());
         arg0_md3554911ab738bb4.getSleepingPos().ifPresent(arg1_md3554911ab738bb4::setSleepingPos);
         Entity local6_14_md3554911ab738bb4 = arg0_md3554911ab738bb4.getLeashHolder();
         if (local6_14_md3554911ab738bb4 != null) {
            arg1_md3554911ab738bb4.setLeashedTo(local6_14_md3554911ab738bb4, true);
         }

         this.convertCommon(arg0_md3554911ab738bb4, arg1_md3554911ab738bb4, arg2_md3554911ab738bb4);
      }
   },
   SPLIT_ON_DEATH(false) {
      @Override
      void convert(Mob arg0_md5db56d32bfb3a19, Mob arg1_md5db56d32bfb3a19, ConversionParams arg2_md5db56d32bfb3a19) {
         Entity local4_1_md5db56d32bfb3a19 = arg0_md5db56d32bfb3a19.getFirstPassenger();
         if (local4_1_md5db56d32bfb3a19 != null) {
            local4_1_md5db56d32bfb3a19.stopRiding();
         }

         Entity local5_3_md5db56d32bfb3a19 = arg0_md5db56d32bfb3a19.getLeashHolder();
         if (local5_3_md5db56d32bfb3a19 != null) {
            arg0_md5db56d32bfb3a19.dropLeash();
         }

         this.convertCommon(arg0_md5db56d32bfb3a19, arg1_md5db56d32bfb3a19, arg2_md5db56d32bfb3a19);
      }
   };

   private final boolean discardAfterConversion;

   ConversionType(boolean arg2_mf34bcfdd2650688e) {
      this.discardAfterConversion = arg2_mf34bcfdd2650688e;
   }

   public boolean shouldDiscardAfterConversion() {
      return this.discardAfterConversion;
   }

   abstract void convert(Mob var1, Mob var2, ConversionParams var3);

   void convertCommon(Mob arg0_m55c250a4ef2933d6, Mob arg1_m55c250a4ef2933d6, ConversionParams arg2_m55c250a4ef2933d6) {
      arg1_m55c250a4ef2933d6.setAbsorptionAmount(arg0_m55c250a4ef2933d6.getAbsorptionAmount());

      for (MobEffectInstance local5_2_m55c250a4ef2933d6 : arg0_m55c250a4ef2933d6.getActiveEffects()) {
         arg1_m55c250a4ef2933d6.addEffect(new MobEffectInstance(local5_2_m55c250a4ef2933d6));
      }

      if (arg0_m55c250a4ef2933d6.isBaby()) {
         arg1_m55c250a4ef2933d6.setBaby(true);
      }

      if (arg0_m55c250a4ef2933d6 instanceof AgeableMob local4_6_m55c250a4ef2933d6 && arg1_m55c250a4ef2933d6 instanceof AgeableMob local5_7_m55c250a4ef2933d6) {
         local5_7_m55c250a4ef2933d6.setAge(local4_6_m55c250a4ef2933d6.getAge());
         local5_7_m55c250a4ef2933d6.forcedAge = local4_6_m55c250a4ef2933d6.forcedAge;
         local5_7_m55c250a4ef2933d6.forcedAgeTimer = local4_6_m55c250a4ef2933d6.forcedAgeTimer;
      }

      Brain<?> local4_9_m55c250a4ef2933d6 = arg0_m55c250a4ef2933d6.getBrain();
      Brain<?> local5_10_m55c250a4ef2933d6 = arg1_m55c250a4ef2933d6.getBrain();
      if (local4_9_m55c250a4ef2933d6.checkMemory(MemoryModuleType.ANGRY_AT, MemoryStatus.REGISTERED)
         && local4_9_m55c250a4ef2933d6.hasMemoryValue(MemoryModuleType.ANGRY_AT)) {
         local5_10_m55c250a4ef2933d6.setMemory(MemoryModuleType.ANGRY_AT, local4_9_m55c250a4ef2933d6.getMemory(MemoryModuleType.ANGRY_AT));
      }

      if (arg2_m55c250a4ef2933d6.preserveCanPickUpLoot()) {
         arg1_m55c250a4ef2933d6.setCanPickUpLoot(arg0_m55c250a4ef2933d6.canPickUpLoot());
      }

      arg1_m55c250a4ef2933d6.setLeftHanded(arg0_m55c250a4ef2933d6.isLeftHanded());
      arg1_m55c250a4ef2933d6.setNoAi(arg0_m55c250a4ef2933d6.isNoAi());
      if (arg0_m55c250a4ef2933d6.isPersistenceRequired()) {
         arg1_m55c250a4ef2933d6.setPersistenceRequired();
      }

      if (arg0_m55c250a4ef2933d6.hasCustomName()) {
         arg1_m55c250a4ef2933d6.setCustomName(arg0_m55c250a4ef2933d6.getCustomName());
         arg1_m55c250a4ef2933d6.setCustomNameVisible(arg0_m55c250a4ef2933d6.isCustomNameVisible());
      }

      arg1_m55c250a4ef2933d6.setSharedFlagOnFire(arg0_m55c250a4ef2933d6.isOnFire());
      arg1_m55c250a4ef2933d6.setInvulnerable(arg0_m55c250a4ef2933d6.isInvulnerable());
      arg1_m55c250a4ef2933d6.setNoGravity(arg0_m55c250a4ef2933d6.isNoGravity());
      arg1_m55c250a4ef2933d6.setPortalCooldown(arg0_m55c250a4ef2933d6.getPortalCooldown());
      arg1_m55c250a4ef2933d6.setSilent(arg0_m55c250a4ef2933d6.isSilent());
      arg0_m55c250a4ef2933d6.getTags().forEach(arg1_m55c250a4ef2933d6::addTag);
      if (arg2_m55c250a4ef2933d6.team() != null) {
         Scoreboard local6_15_m55c250a4ef2933d6 = arg1_m55c250a4ef2933d6.level().getScoreboard();
         local6_15_m55c250a4ef2933d6.addPlayerToTeam(arg1_m55c250a4ef2933d6.getStringUUID(), arg2_m55c250a4ef2933d6.team());
         if (arg0_m55c250a4ef2933d6.getTeam() != null && arg0_m55c250a4ef2933d6.getTeam() == arg2_m55c250a4ef2933d6.team()) {
            local6_15_m55c250a4ef2933d6.removePlayerFromTeam(arg0_m55c250a4ef2933d6.getStringUUID(), arg0_m55c250a4ef2933d6.getTeam());
         }
      }

      if (arg0_m55c250a4ef2933d6 instanceof Zombie local6_17_m55c250a4ef2933d6
         && local6_17_m55c250a4ef2933d6.canBreakDoors()
         && arg1_m55c250a4ef2933d6 instanceof Zombie local7_18_m55c250a4ef2933d6) {
         local7_18_m55c250a4ef2933d6.setCanBreakDoors(true);
      }
   }
}
