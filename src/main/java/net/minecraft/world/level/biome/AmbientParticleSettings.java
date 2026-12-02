package net.minecraft.world.level.biome;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;

public class AmbientParticleSettings {
   public static final Codec<AmbientParticleSettings> CODEC = RecordCodecBuilder.create(
      arg0_m46ac1415234fc7bc -> arg0_m46ac1415234fc7bc.group(
            ParticleTypes.CODEC.fieldOf("options").forGetter(arg0_m8104e9f5fcd35dd1 -> arg0_m8104e9f5fcd35dd1.options),
            Codec.FLOAT.fieldOf("probability").forGetter(arg0_m6028a08513edaa5d -> arg0_m6028a08513edaa5d.probability)
         )
         .apply(arg0_m46ac1415234fc7bc, AmbientParticleSettings::new)
   );
   private final ParticleOptions options;
   private final float probability;

   public ParticleOptions getOptions() {
      return this.options;
   }

   public boolean canSpawn(RandomSource arg0_m5c883a2717e15f58) {
      return arg0_m5c883a2717e15f58.nextFloat() <= this.probability;
   }

   public AmbientParticleSettings(ParticleOptions arg0_m7e4ab624fa374344, float arg1_m7e4ab624fa374344) {
      this.options = arg0_m7e4ab624fa374344;
      this.probability = arg1_m7e4ab624fa374344;
   }
}
