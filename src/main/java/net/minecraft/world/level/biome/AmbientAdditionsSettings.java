package net.minecraft.world.level.biome;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;

public class AmbientAdditionsSettings {
   public static final Codec<AmbientAdditionsSettings> CODEC = RecordCodecBuilder.create(
      arg0_me5a099db93433a82 -> arg0_me5a099db93433a82.group(
            SoundEvent.CODEC.fieldOf("sound").forGetter(arg0_m17618c15a1239900 -> arg0_m17618c15a1239900.soundEvent),
            Codec.DOUBLE.fieldOf("tick_chance").forGetter(arg0_m3f9626172867c3a6 -> arg0_m3f9626172867c3a6.tickChance)
         )
         .apply(arg0_me5a099db93433a82, AmbientAdditionsSettings::new)
   );
   private final Holder<SoundEvent> soundEvent;
   private final double tickChance;

   public Holder<SoundEvent> getSoundEvent() {
      return this.soundEvent;
   }

   public double getTickChance() {
      return this.tickChance;
   }

   public AmbientAdditionsSettings(Holder<SoundEvent> arg0_m89cabd228c67395f, double arg1_m89cabd228c67395f) {
      this.soundEvent = arg0_m89cabd228c67395f;
      this.tickChance = arg1_m89cabd228c67395f;
   }
}
