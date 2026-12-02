package net.minecraft.sounds;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;

public class Music {
   public static final Codec<Music> CODEC = RecordCodecBuilder.create(
      arg0_m6a5d41f904a6d7e7 -> arg0_m6a5d41f904a6d7e7.group(
            SoundEvent.CODEC.fieldOf("sound").forGetter(arg0_m3476a780b22b711e -> arg0_m3476a780b22b711e.event),
            Codec.INT.fieldOf("min_delay").forGetter(arg0_mfaf373473e1150cd -> arg0_mfaf373473e1150cd.minDelay),
            Codec.INT.fieldOf("max_delay").forGetter(arg0_m271fff05cb6a4152 -> arg0_m271fff05cb6a4152.maxDelay),
            Codec.BOOL.fieldOf("replace_current_music").forGetter(arg0_m9160b4d6127ef9a7 -> arg0_m9160b4d6127ef9a7.replaceCurrentMusic)
         )
         .apply(arg0_m6a5d41f904a6d7e7, Music::new)
   );
   private final Holder<SoundEvent> event;
   private final int minDelay;
   private final int maxDelay;
   private final boolean replaceCurrentMusic;

   public Music(Holder<SoundEvent> arg0_m4cbc6a65370614a3, int arg1_m4cbc6a65370614a3, int arg2_m4cbc6a65370614a3, boolean arg3_m4cbc6a65370614a3) {
      this.event = arg0_m4cbc6a65370614a3;
      this.minDelay = arg1_m4cbc6a65370614a3;
      this.maxDelay = arg2_m4cbc6a65370614a3;
      this.replaceCurrentMusic = arg3_m4cbc6a65370614a3;
   }

   public int getMaxDelay() {
      return this.maxDelay;
   }

   public Holder<SoundEvent> getEvent() {
      return this.event;
   }

   public boolean replaceCurrentMusic() {
      return this.replaceCurrentMusic;
   }

   public int getMinDelay() {
      return this.minDelay;
   }
}
