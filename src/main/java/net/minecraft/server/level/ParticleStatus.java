package net.minecraft.server.level;

import java.util.function.IntFunction;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.OptionEnum;

public enum ParticleStatus implements OptionEnum {
   ALL(0, "options.particles.all"),
   DECREASED(1, "options.particles.decreased"),
   MINIMAL(2, "options.particles.minimal");

   private static final IntFunction<ParticleStatus> BY_ID = ByIdMap.continuous(ParticleStatus::getId, values(), ByIdMap.OutOfBoundsStrategy.WRAP);
   private final int id;
   private final String key;

   ParticleStatus(int arg2_m97e2867942a57d97, String arg3_m97e2867942a57d97) {
      this.id = arg2_m97e2867942a57d97;
      this.key = arg3_m97e2867942a57d97;
   }

   @Override
   public String getKey() {
      return this.key;
   }

   @Override
   public int getId() {
      return this.id;
   }

   public static ParticleStatus byId(int arg0_mfc2fe024c54033a6) {
      return BY_ID.apply(arg0_mfc2fe024c54033a6);
   }
}
