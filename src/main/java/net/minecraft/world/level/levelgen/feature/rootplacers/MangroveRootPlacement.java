package net.minecraft.world.level.levelgen.feature.rootplacers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public record MangroveRootPlacement(
   HolderSet<Block> canGrowThrough,
   HolderSet<Block> muddyRootsIn,
   BlockStateProvider muddyRootsProvider,
   int maxRootWidth,
   int maxRootLength,
   float randomSkewChance
) {
   public static final Codec<MangroveRootPlacement> CODEC = RecordCodecBuilder.create(
      arg0_m12b19baf99dbfcfb -> arg0_m12b19baf99dbfcfb.group(
            RegistryCodecs.homogeneousList(Registries.BLOCK)
               .fieldOf("can_grow_through")
               .forGetter(arg0_m75d63026ff3b641d -> arg0_m75d63026ff3b641d.canGrowThrough),
            RegistryCodecs.homogeneousList(Registries.BLOCK).fieldOf("muddy_roots_in").forGetter(arg0_m4c2e2070cec8aacf -> arg0_m4c2e2070cec8aacf.muddyRootsIn),
            BlockStateProvider.CODEC.fieldOf("muddy_roots_provider").forGetter(arg0_madc1680064965ed3 -> arg0_madc1680064965ed3.muddyRootsProvider),
            Codec.intRange(1, 12).fieldOf("max_root_width").forGetter(arg0_m71484a8f152680f7 -> arg0_m71484a8f152680f7.maxRootWidth),
            Codec.intRange(1, 64).fieldOf("max_root_length").forGetter(arg0_m232115fce41bdba7 -> arg0_m232115fce41bdba7.maxRootLength),
            Codec.floatRange(0.0F, 1.0F).fieldOf("random_skew_chance").forGetter(arg0_m9faa4a0545f3f0c8 -> arg0_m9faa4a0545f3f0c8.randomSkewChance)
         )
         .apply(arg0_m12b19baf99dbfcfb, MangroveRootPlacement::new)
   );
}
