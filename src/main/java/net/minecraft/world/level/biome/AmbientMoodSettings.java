package net.minecraft.world.level.biome;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

public class AmbientMoodSettings {
   public static final Codec<AmbientMoodSettings> CODEC = RecordCodecBuilder.create(
      arg0_m5bc9df8632c5abae -> arg0_m5bc9df8632c5abae.group(
            SoundEvent.CODEC.fieldOf("sound").forGetter(arg0_m06274ea9c054ac26 -> arg0_m06274ea9c054ac26.soundEvent),
            Codec.INT.fieldOf("tick_delay").forGetter(arg0_me767298c294f3c39 -> arg0_me767298c294f3c39.tickDelay),
            Codec.INT.fieldOf("block_search_extent").forGetter(arg0_m02984089f1b20829 -> arg0_m02984089f1b20829.blockSearchExtent),
            Codec.DOUBLE.fieldOf("offset").forGetter(arg0_m93a9be0a112e82ac -> arg0_m93a9be0a112e82ac.soundPositionOffset)
         )
         .apply(arg0_m5bc9df8632c5abae, AmbientMoodSettings::new)
   );
   public static final AmbientMoodSettings LEGACY_CAVE_SETTINGS = new AmbientMoodSettings(SoundEvents.AMBIENT_CAVE, 6000, 8, 2.0);
   private final Holder<SoundEvent> soundEvent;
   private final int tickDelay;
   private final int blockSearchExtent;
   private final double soundPositionOffset;

   public int getBlockSearchExtent() {
      return this.blockSearchExtent;
   }

   public AmbientMoodSettings(Holder<SoundEvent> arg0_m37537bb6072dd9d5, int arg1_m37537bb6072dd9d5, int arg2_m37537bb6072dd9d5, double arg3_m37537bb6072dd9d5) {
      this.soundEvent = arg0_m37537bb6072dd9d5;
      this.tickDelay = arg1_m37537bb6072dd9d5;
      this.blockSearchExtent = arg2_m37537bb6072dd9d5;
      this.soundPositionOffset = arg3_m37537bb6072dd9d5;
   }

   public Holder<SoundEvent> getSoundEvent() {
      return this.soundEvent;
   }

   public double getSoundPositionOffset() {
      return this.soundPositionOffset;
   }

   public int getTickDelay() {
      return this.tickDelay;
   }
}
