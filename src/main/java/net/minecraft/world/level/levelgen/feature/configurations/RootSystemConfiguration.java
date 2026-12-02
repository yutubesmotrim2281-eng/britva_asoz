package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class RootSystemConfiguration implements FeatureConfiguration {
   public static final Codec<RootSystemConfiguration> CODEC = RecordCodecBuilder.create(
      arg0_m7696e62ea58212ae -> arg0_m7696e62ea58212ae.group(
            PlacedFeature.CODEC.fieldOf("feature").forGetter(arg0_m191e725a0047321e -> arg0_m191e725a0047321e.treeFeature),
            Codec.intRange(1, 64)
               .fieldOf("required_vertical_space_for_tree")
               .forGetter(arg0_m6df25a5192cf8484 -> arg0_m6df25a5192cf8484.requiredVerticalSpaceForTree),
            Codec.intRange(1, 64).fieldOf("root_radius").forGetter(arg0_md1512363a655b9cf -> arg0_md1512363a655b9cf.rootRadius),
            TagKey.hashedCodec(Registries.BLOCK).fieldOf("root_replaceable").forGetter(arg0_mf4675ab656959ab8 -> arg0_mf4675ab656959ab8.rootReplaceable),
            BlockStateProvider.CODEC.fieldOf("root_state_provider").forGetter(arg0_m12eb40e3e1adb4c3 -> arg0_m12eb40e3e1adb4c3.rootStateProvider),
            Codec.intRange(1, 256).fieldOf("root_placement_attempts").forGetter(arg0_m3915c1fc03907b9c -> arg0_m3915c1fc03907b9c.rootPlacementAttempts),
            Codec.intRange(1, 4096).fieldOf("root_column_max_height").forGetter(arg0_m5cf45a44142ffdce -> arg0_m5cf45a44142ffdce.rootColumnMaxHeight),
            Codec.intRange(1, 64).fieldOf("hanging_root_radius").forGetter(arg0_m329a80551a9de594 -> arg0_m329a80551a9de594.hangingRootRadius),
            Codec.intRange(0, 16).fieldOf("hanging_roots_vertical_span").forGetter(arg0_m4348bc5989473fa0 -> arg0_m4348bc5989473fa0.hangingRootsVerticalSpan),
            BlockStateProvider.CODEC
               .fieldOf("hanging_root_state_provider")
               .forGetter(arg0_m25e8b08854fbb0ca -> arg0_m25e8b08854fbb0ca.hangingRootStateProvider),
            Codec.intRange(1, 256)
               .fieldOf("hanging_root_placement_attempts")
               .forGetter(arg0_mc40c6ada241eca5e -> arg0_mc40c6ada241eca5e.hangingRootPlacementAttempts),
            Codec.intRange(1, 64)
               .fieldOf("allowed_vertical_water_for_tree")
               .forGetter(arg0_m974b6cb1ab2c097f -> arg0_m974b6cb1ab2c097f.allowedVerticalWaterForTree),
            BlockPredicate.CODEC.fieldOf("allowed_tree_position").forGetter(arg0_m3d8860890c585074 -> arg0_m3d8860890c585074.allowedTreePosition)
         )
         .apply(arg0_m7696e62ea58212ae, RootSystemConfiguration::new)
   );
   public final Holder<PlacedFeature> treeFeature;
   public final int requiredVerticalSpaceForTree;
   public final int rootRadius;
   public final TagKey<Block> rootReplaceable;
   public final BlockStateProvider rootStateProvider;
   public final int rootPlacementAttempts;
   public final int rootColumnMaxHeight;
   public final int hangingRootRadius;
   public final int hangingRootsVerticalSpan;
   public final BlockStateProvider hangingRootStateProvider;
   public final int hangingRootPlacementAttempts;
   public final int allowedVerticalWaterForTree;
   public final BlockPredicate allowedTreePosition;

   public RootSystemConfiguration(
      Holder<PlacedFeature> arg0_mcd671f58413a4462,
      int arg1_mcd671f58413a4462,
      int arg2_mcd671f58413a4462,
      TagKey<Block> arg3_mcd671f58413a4462,
      BlockStateProvider arg4_mcd671f58413a4462,
      int arg5_mcd671f58413a4462,
      int arg6_mcd671f58413a4462,
      int arg7_mcd671f58413a4462,
      int arg8_mcd671f58413a4462,
      BlockStateProvider arg9_mcd671f58413a4462,
      int arg10_mcd671f58413a4462,
      int arg11_mcd671f58413a4462,
      BlockPredicate arg12_mcd671f58413a4462
   ) {
      this.treeFeature = arg0_mcd671f58413a4462;
      this.requiredVerticalSpaceForTree = arg1_mcd671f58413a4462;
      this.rootRadius = arg2_mcd671f58413a4462;
      this.rootReplaceable = arg3_mcd671f58413a4462;
      this.rootStateProvider = arg4_mcd671f58413a4462;
      this.rootPlacementAttempts = arg5_mcd671f58413a4462;
      this.rootColumnMaxHeight = arg6_mcd671f58413a4462;
      this.hangingRootRadius = arg7_mcd671f58413a4462;
      this.hangingRootsVerticalSpan = arg8_mcd671f58413a4462;
      this.hangingRootStateProvider = arg9_mcd671f58413a4462;
      this.hangingRootPlacementAttempts = arg10_mcd671f58413a4462;
      this.allowedVerticalWaterForTree = arg11_mcd671f58413a4462;
      this.allowedTreePosition = arg12_mcd671f58413a4462;
   }
}
