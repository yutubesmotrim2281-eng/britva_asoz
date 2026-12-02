package net.minecraft.world.entity.ai.behavior.warden;

import com.google.common.collect.ImmutableMap;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.phys.Vec3;

public class SonicBoom extends Behavior<Warden> {
   private static final int DISTANCE_XZ = 15;
   private static final int DISTANCE_Y = 20;
   private static final double KNOCKBACK_VERTICAL = 0.5;
   private static final double KNOCKBACK_HORIZONTAL = 2.5;
   public static final int COOLDOWN = 40;
   private static final int TICKS_BEFORE_PLAYING_SOUND = Mth.ceil(34.0);
   private static final int DURATION = Mth.ceil(60.0F);

   protected void tick(ServerLevel arg0_m3e33cda327993322, Warden arg1_m3e33cda327993322, long arg2_m3e33cda327993322) {
      arg1_m3e33cda327993322.getBrain()
         .getMemory(MemoryModuleType.ATTACK_TARGET)
         .ifPresent(arg1_m72dc228414b528a5 -> arg1_m3e33cda327993322.getLookControl().setLookAt(arg1_m72dc228414b528a5.position()));
      if (!arg1_m3e33cda327993322.getBrain().hasMemoryValue(MemoryModuleType.SONIC_BOOM_SOUND_DELAY)
         && !arg1_m3e33cda327993322.getBrain().hasMemoryValue(MemoryModuleType.SONIC_BOOM_SOUND_COOLDOWN)) {
         arg1_m3e33cda327993322.getBrain()
            .setMemoryWithExpiry(MemoryModuleType.SONIC_BOOM_SOUND_COOLDOWN, Unit.INSTANCE, DURATION - TICKS_BEFORE_PLAYING_SOUND);
         arg1_m3e33cda327993322.getBrain()
            .getMemory(MemoryModuleType.ATTACK_TARGET)
            .filter(arg1_m3e33cda327993322::canTargetEntity)
            .filter(arg1_ma219de70ecdf488e -> arg1_m3e33cda327993322.closerThan(arg1_ma219de70ecdf488e, 15.0, 20.0))
            .ifPresent(
               arg2_m2e545ee814edc7e2 -> {
                  Vec3 local3_1_m2e545ee814edc7e2 = arg1_m3e33cda327993322.position()
                     .add(arg1_m3e33cda327993322.getAttachments().get(EntityAttachment.WARDEN_CHEST, 0, arg1_m3e33cda327993322.getYRot()));
                  Vec3 local4_2_m2e545ee814edc7e2 = arg2_m2e545ee814edc7e2.getEyePosition().subtract(local3_1_m2e545ee814edc7e2);
                  Vec3 local5_3_m2e545ee814edc7e2 = local4_2_m2e545ee814edc7e2.normalize();
                  int local6_4_m2e545ee814edc7e2 = Mth.floor(local4_2_m2e545ee814edc7e2.length()) + 7;

                  for (int local7_5_m2e545ee814edc7e2 = 1; local7_5_m2e545ee814edc7e2 < local6_4_m2e545ee814edc7e2; local7_5_m2e545ee814edc7e2++) {
                     Vec3 local8_6_m2e545ee814edc7e2 = local3_1_m2e545ee814edc7e2.add(local5_3_m2e545ee814edc7e2.scale(local7_5_m2e545ee814edc7e2));
                     arg0_m3e33cda327993322.sendParticles(
                        ParticleTypes.SONIC_BOOM,
                        local8_6_m2e545ee814edc7e2.x,
                        local8_6_m2e545ee814edc7e2.y,
                        local8_6_m2e545ee814edc7e2.z,
                        1,
                        0.0,
                        0.0,
                        0.0,
                        0.0
                     );
                  }

                  arg1_m3e33cda327993322.playSound(SoundEvents.WARDEN_SONIC_BOOM, 3.0F, 1.0F);
                  if (arg2_m2e545ee814edc7e2.hurtServer(arg0_m3e33cda327993322, arg0_m3e33cda327993322.damageSources().sonicBoom(arg1_m3e33cda327993322), 10.0F)
                     )
                   {
                     double local7_9_m2e545ee814edc7e2 = 0.5 * (1.0 - arg2_m2e545ee814edc7e2.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
                     double local9_10_m2e545ee814edc7e2 = 2.5 * (1.0 - arg2_m2e545ee814edc7e2.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
                     arg2_m2e545ee814edc7e2.push(
                        local5_3_m2e545ee814edc7e2.x() * local9_10_m2e545ee814edc7e2,
                        local5_3_m2e545ee814edc7e2.y() * local7_9_m2e545ee814edc7e2,
                        local5_3_m2e545ee814edc7e2.z() * local9_10_m2e545ee814edc7e2
                     );
                  }
               }
            );
      }
   }

   protected void stop(ServerLevel arg0_mc94569e5d4376022, Warden arg1_mc94569e5d4376022, long arg2_mc94569e5d4376022) {
      setCooldown(arg1_mc94569e5d4376022, 40);
   }

   public SonicBoom() {
      super(
         ImmutableMap.of(
            MemoryModuleType.ATTACK_TARGET,
            MemoryStatus.VALUE_PRESENT,
            MemoryModuleType.SONIC_BOOM_COOLDOWN,
            MemoryStatus.VALUE_ABSENT,
            MemoryModuleType.SONIC_BOOM_SOUND_COOLDOWN,
            MemoryStatus.REGISTERED,
            MemoryModuleType.SONIC_BOOM_SOUND_DELAY,
            MemoryStatus.REGISTERED
         ),
         DURATION
      );
   }

   protected boolean checkExtraStartConditions(ServerLevel arg0_mcfcf82b64fc46baf, Warden arg1_mcfcf82b64fc46baf) {
      return arg1_mcfcf82b64fc46baf.closerThan(arg1_mcfcf82b64fc46baf.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).get(), 15.0, 20.0);
   }

   public static void setCooldown(LivingEntity arg0_m5098e75417532f32, int arg1_m5098e75417532f32) {
      arg0_m5098e75417532f32.getBrain().setMemoryWithExpiry(MemoryModuleType.SONIC_BOOM_COOLDOWN, Unit.INSTANCE, arg1_m5098e75417532f32);
   }

   protected void start(ServerLevel arg0_m41190d29d7bb2690, Warden arg1_m41190d29d7bb2690, long arg2_m41190d29d7bb2690) {
      arg1_m41190d29d7bb2690.getBrain().setMemoryWithExpiry(MemoryModuleType.ATTACK_COOLING_DOWN, true, DURATION);
      arg1_m41190d29d7bb2690.getBrain().setMemoryWithExpiry(MemoryModuleType.SONIC_BOOM_SOUND_DELAY, Unit.INSTANCE, TICKS_BEFORE_PLAYING_SOUND);
      arg0_m41190d29d7bb2690.broadcastEntityEvent(arg1_m41190d29d7bb2690, (byte)62);
      arg1_m41190d29d7bb2690.playSound(SoundEvents.WARDEN_SONIC_CHARGE, 3.0F, 1.0F);
   }

   protected boolean canStillUse(ServerLevel arg0_m336dccb70aab36ae, Warden arg1_m336dccb70aab36ae, long arg2_m336dccb70aab36ae) {
      return true;
   }
}
