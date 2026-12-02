package net.minecraft.world.level.levelgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.feature.configurations.GeodeConfiguration;

public class GeodeCrackSettings {
   public static final Codec<GeodeCrackSettings> CODEC = RecordCodecBuilder.create(
      arg0_m4033e5bdf22c51dd -> arg0_m4033e5bdf22c51dd.group(
            GeodeConfiguration.CHANCE_RANGE
               .fieldOf("generate_crack_chance")
               .orElse(1.0)
               .forGetter(arg0_m68a10747a183eb55 -> arg0_m68a10747a183eb55.generateCrackChance),
            Codec.doubleRange(0.0, 5.0).fieldOf("base_crack_size").orElse(2.0).forGetter(arg0_mc6150e7da56391b9 -> arg0_mc6150e7da56391b9.baseCrackSize),
            Codec.intRange(0, 10).fieldOf("crack_point_offset").orElse(2).forGetter(arg0_mebf763f59cd1f7bb -> arg0_mebf763f59cd1f7bb.crackPointOffset)
         )
         .apply(arg0_m4033e5bdf22c51dd, GeodeCrackSettings::new)
   );
   public final double generateCrackChance;
   public final double baseCrackSize;
   public final int crackPointOffset;

   public GeodeCrackSettings(double arg0_ma7e9ac2824f7b530, double arg1_ma7e9ac2824f7b530, int arg2_ma7e9ac2824f7b530) {
      this.generateCrackChance = arg0_ma7e9ac2824f7b530;
      this.baseCrackSize = arg1_ma7e9ac2824f7b530;
      this.crackPointOffset = arg2_ma7e9ac2824f7b530;
   }
}
