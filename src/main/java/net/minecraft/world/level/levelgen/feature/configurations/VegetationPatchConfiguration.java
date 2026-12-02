package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.placement.CaveSurface;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class VegetationPatchConfiguration implements FeatureConfiguration {
   public static final Codec<VegetationPatchConfiguration> CODEC = RecordCodecBuilder.create(
      arg0_m263a5369d4803cdd -> arg0_m263a5369d4803cdd.group(
            TagKey.hashedCodec(Registries.BLOCK).fieldOf("replaceable").forGetter(arg0_md6d9ea49ccd019ad -> arg0_md6d9ea49ccd019ad.replaceable),
            BlockStateProvider.CODEC.fieldOf("ground_state").forGetter(arg0_m9120dfb0f6feeb86 -> arg0_m9120dfb0f6feeb86.groundState),
            PlacedFeature.CODEC.fieldOf("vegetation_feature").forGetter(arg0_me16a213710d95c09 -> arg0_me16a213710d95c09.vegetationFeature),
            CaveSurface.CODEC.fieldOf("surface").forGetter(arg0_mc23ac6b1392ab386 -> arg0_mc23ac6b1392ab386.surface),
            IntProvider.codec(1, 128).fieldOf("depth").forGetter(arg0_m06a16f4a8950db49 -> arg0_m06a16f4a8950db49.depth),
            Codec.floatRange(0.0F, 1.0F)
               .fieldOf("extra_bottom_block_chance")
               .forGetter(arg0_m99c358883c707963 -> arg0_m99c358883c707963.extraBottomBlockChance),
            Codec.intRange(1, 256).fieldOf("vertical_range").forGetter(arg0_me0f4aec0edbb6682 -> arg0_me0f4aec0edbb6682.verticalRange),
            Codec.floatRange(0.0F, 1.0F).fieldOf("vegetation_chance").forGetter(arg0_m1c279a0e70a5a9ef -> arg0_m1c279a0e70a5a9ef.vegetationChance),
            IntProvider.CODEC.fieldOf("xz_radius").forGetter(arg0_mbe8dde35571831ef -> arg0_mbe8dde35571831ef.xzRadius),
            Codec.floatRange(0.0F, 1.0F).fieldOf("extra_edge_column_chance").forGetter(arg0_m1d567feafcc23824 -> arg0_m1d567feafcc23824.extraEdgeColumnChance)
         )
         .apply(arg0_m263a5369d4803cdd, VegetationPatchConfiguration::new)
   );
   public final TagKey<Block> replaceable;
   public final BlockStateProvider groundState;
   public final Holder<PlacedFeature> vegetationFeature;
   public final CaveSurface surface;
   public final IntProvider depth;
   public final float extraBottomBlockChance;
   public final int verticalRange;
   public final float vegetationChance;
   public final IntProvider xzRadius;
   public final float extraEdgeColumnChance;

   public VegetationPatchConfiguration(
      TagKey<Block> arg0_m377134be6c69b674,
      BlockStateProvider arg1_m377134be6c69b674,
      Holder<PlacedFeature> arg2_m377134be6c69b674,
      CaveSurface arg3_m377134be6c69b674,
      IntProvider arg4_m377134be6c69b674,
      float arg5_m377134be6c69b674,
      int arg6_m377134be6c69b674,
      float arg7_m377134be6c69b674,
      IntProvider arg8_m377134be6c69b674,
      float arg9_m377134be6c69b674
   ) {
      this.replaceable = arg0_m377134be6c69b674;
      this.groundState = arg1_m377134be6c69b674;
      this.vegetationFeature = arg2_m377134be6c69b674;
      this.surface = arg3_m377134be6c69b674;
      this.depth = arg4_m377134be6c69b674;
      this.extraBottomBlockChance = arg5_m377134be6c69b674;
      this.verticalRange = arg6_m377134be6c69b674;
      this.vegetationChance = arg7_m377134be6c69b674;
      this.xzRadius = arg8_m377134be6c69b674;
      this.extraEdgeColumnChance = arg9_m377134be6c69b674;
   }
}
