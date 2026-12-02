package net.minecraft.world.level.biome;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;

public class CheckerboardColumnBiomeSource extends BiomeSource {
   public static final MapCodec<CheckerboardColumnBiomeSource> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m63d1cb8868488003 -> arg0_m63d1cb8868488003.group(
            Biome.LIST_CODEC.fieldOf("biomes").forGetter(arg0_m66aaefc33a4c0426 -> arg0_m66aaefc33a4c0426.allowedBiomes),
            Codec.intRange(0, 62).fieldOf("scale").orElse(2).forGetter(arg0_m86d574bc2e426c9a -> arg0_m86d574bc2e426c9a.size)
         )
         .apply(arg0_m63d1cb8868488003, CheckerboardColumnBiomeSource::new)
   );
   private final HolderSet<Biome> allowedBiomes;
   private final int bitShift;
   private final int size;

   public CheckerboardColumnBiomeSource(HolderSet<Biome> arg0_md374b76a40675920, int arg1_md374b76a40675920) {
      this.allowedBiomes = arg0_md374b76a40675920;
      this.bitShift = arg1_md374b76a40675920 + 2;
      this.size = arg1_md374b76a40675920;
   }

   @Override
   protected MapCodec<? extends BiomeSource> codec() {
      return CODEC;
   }

   @Override
   public Holder<Biome> getNoiseBiome(
      int arg0_m88d0fe813944b097, int arg1_m88d0fe813944b097, int arg2_m88d0fe813944b097, Climate.Sampler arg3_m88d0fe813944b097
   ) {
      return this.allowedBiomes
         .get(Math.floorMod((arg0_m88d0fe813944b097 >> this.bitShift) + (arg2_m88d0fe813944b097 >> this.bitShift), this.allowedBiomes.size()));
   }

   @Override
   protected Stream<Holder<Biome>> collectPossibleBiomes() {
      return this.allowedBiomes.stream();
   }
}
