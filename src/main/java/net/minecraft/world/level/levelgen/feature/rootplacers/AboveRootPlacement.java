package net.minecraft.world.level.levelgen.feature.rootplacers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public record AboveRootPlacement(BlockStateProvider aboveRootProvider, float aboveRootPlacementChance) {
   public static final Codec<AboveRootPlacement> CODEC = RecordCodecBuilder.create(
      arg0_mdebbd313a53a9fda -> arg0_mdebbd313a53a9fda.group(
            BlockStateProvider.CODEC.fieldOf("above_root_provider").forGetter(arg0_m00a908a57d9928bf -> arg0_m00a908a57d9928bf.aboveRootProvider),
            Codec.floatRange(0.0F, 1.0F)
               .fieldOf("above_root_placement_chance")
               .forGetter(arg0_me9c4f016e45c7cc0 -> arg0_me9c4f016e45c7cc0.aboveRootPlacementChance)
         )
         .apply(arg0_mdebbd313a53a9fda, AboveRootPlacement::new)
   );
}
