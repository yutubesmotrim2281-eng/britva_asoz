package net.minecraft.world.entity.monster.warden;

import java.util.Arrays;
import net.minecraft.Util;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

public enum AngerLevel {
   CALM(0, SoundEvents.WARDEN_AMBIENT, SoundEvents.WARDEN_LISTENING),
   AGITATED(40, SoundEvents.WARDEN_AGITATED, SoundEvents.WARDEN_LISTENING_ANGRY),
   ANGRY(80, SoundEvents.WARDEN_ANGRY, SoundEvents.WARDEN_LISTENING_ANGRY);

   private static final AngerLevel[] SORTED_LEVELS = Util.make(
      values(),
      arg0_ma68fe991203ebd8f -> Arrays.sort(
         arg0_ma68fe991203ebd8f,
         (arg0_m9ad3e62066f80db1, arg1_m9ad3e62066f80db1) -> Integer.compare(arg1_m9ad3e62066f80db1.minimumAnger, arg0_m9ad3e62066f80db1.minimumAnger)
      )
   );
   private final int minimumAnger;
   private final SoundEvent ambientSound;
   private final SoundEvent listeningSound;

   AngerLevel(int arg2_m5ffb05802f3108d8, SoundEvent arg3_m5ffb05802f3108d8, SoundEvent arg4_m5ffb05802f3108d8) {
      this.minimumAnger = arg2_m5ffb05802f3108d8;
      this.ambientSound = arg3_m5ffb05802f3108d8;
      this.listeningSound = arg4_m5ffb05802f3108d8;
   }

   public int getMinimumAnger() {
      return this.minimumAnger;
   }

   public SoundEvent getAmbientSound() {
      return this.ambientSound;
   }

   public SoundEvent getListeningSound() {
      return this.listeningSound;
   }

   public static AngerLevel byAnger(int arg0_ma3d24fcd92fe4d5f) {
      for (AngerLevel local4_2_ma3d24fcd92fe4d5f : SORTED_LEVELS) {
         if (arg0_ma3d24fcd92fe4d5f >= local4_2_ma3d24fcd92fe4d5f.minimumAnger) {
            return local4_2_ma3d24fcd92fe4d5f;
         }
      }

      return CALM;
   }

   public boolean isAngry() {
      return this == ANGRY;
   }
}
