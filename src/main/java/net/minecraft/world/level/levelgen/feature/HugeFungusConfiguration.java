package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

public class HugeFungusConfiguration implements FeatureConfiguration {
   public static final Codec<HugeFungusConfiguration> CODEC = RecordCodecBuilder.create(
      arg0_ma711471f078e94e7 -> arg0_ma711471f078e94e7.group(
            BlockState.CODEC.fieldOf("valid_base_block").forGetter(arg0_m3d3a12c2470c3705 -> arg0_m3d3a12c2470c3705.validBaseState),
            BlockState.CODEC.fieldOf("stem_state").forGetter(arg0_md2ac0c75b1640f9b -> arg0_md2ac0c75b1640f9b.stemState),
            BlockState.CODEC.fieldOf("hat_state").forGetter(arg0_m8b9357b81c8e5186 -> arg0_m8b9357b81c8e5186.hatState),
            BlockState.CODEC.fieldOf("decor_state").forGetter(arg0_m0e21ce2755490d8e -> arg0_m0e21ce2755490d8e.decorState),
            BlockPredicate.CODEC.fieldOf("replaceable_blocks").forGetter(arg0_mc77686028e0cd930 -> arg0_mc77686028e0cd930.replaceableBlocks),
            Codec.BOOL.fieldOf("planted").orElse(false).forGetter(arg0_ma6ffc050e80c7aaf -> arg0_ma6ffc050e80c7aaf.planted)
         )
         .apply(arg0_ma711471f078e94e7, HugeFungusConfiguration::new)
   );
   public final BlockState validBaseState;
   public final BlockState stemState;
   public final BlockState hatState;
   public final BlockState decorState;
   public final BlockPredicate replaceableBlocks;
   public final boolean planted;

   public HugeFungusConfiguration(
      BlockState arg0_ma64aeb5dd3eb1d97,
      BlockState arg1_ma64aeb5dd3eb1d97,
      BlockState arg2_ma64aeb5dd3eb1d97,
      BlockState arg3_ma64aeb5dd3eb1d97,
      BlockPredicate arg4_ma64aeb5dd3eb1d97,
      boolean arg5_ma64aeb5dd3eb1d97
   ) {
      this.validBaseState = arg0_ma64aeb5dd3eb1d97;
      this.stemState = arg1_ma64aeb5dd3eb1d97;
      this.hatState = arg2_ma64aeb5dd3eb1d97;
      this.decorState = arg3_ma64aeb5dd3eb1d97;
      this.replaceableBlocks = arg4_ma64aeb5dd3eb1d97;
      this.planted = arg5_ma64aeb5dd3eb1d97;
   }
}
