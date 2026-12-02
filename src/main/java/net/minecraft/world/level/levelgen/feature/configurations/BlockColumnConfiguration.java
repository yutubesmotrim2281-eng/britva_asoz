package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public record BlockColumnConfiguration(List<BlockColumnConfiguration.Layer> layers, Direction direction, BlockPredicate allowedPlacement, boolean prioritizeTip)
   implements FeatureConfiguration {
   public static final Codec<BlockColumnConfiguration> CODEC = RecordCodecBuilder.create(
      arg0_me519e7ba9d126b4a -> arg0_me519e7ba9d126b4a.group(
            BlockColumnConfiguration.Layer.CODEC.listOf().fieldOf("layers").forGetter(BlockColumnConfiguration::layers),
            Direction.CODEC.fieldOf("direction").forGetter(BlockColumnConfiguration::direction),
            BlockPredicate.CODEC.fieldOf("allowed_placement").forGetter(BlockColumnConfiguration::allowedPlacement),
            Codec.BOOL.fieldOf("prioritize_tip").forGetter(BlockColumnConfiguration::prioritizeTip)
         )
         .apply(arg0_me519e7ba9d126b4a, BlockColumnConfiguration::new)
   );

   public static BlockColumnConfiguration simple(IntProvider arg0_m7286819bda35e6cf, BlockStateProvider arg1_m7286819bda35e6cf) {
      return new BlockColumnConfiguration(
         List.of(layer(arg0_m7286819bda35e6cf, arg1_m7286819bda35e6cf)), Direction.UP, BlockPredicate.ONLY_IN_AIR_PREDICATE, false
      );
   }

   public static BlockColumnConfiguration.Layer layer(IntProvider arg0_m339441dec2db444d, BlockStateProvider arg1_m339441dec2db444d) {
      return new BlockColumnConfiguration.Layer(arg0_m339441dec2db444d, arg1_m339441dec2db444d);
   }

   public record Layer(IntProvider height, BlockStateProvider state) {
      public static final Codec<BlockColumnConfiguration.Layer> CODEC = RecordCodecBuilder.create(
         var0 -> var0.group(
               IntProvider.NON_NEGATIVE_CODEC.fieldOf("height").forGetter(BlockColumnConfiguration.Layer::height),
               BlockStateProvider.CODEC.fieldOf("provider").forGetter(BlockColumnConfiguration.Layer::state)
            )
            .apply(var0, BlockColumnConfiguration.Layer::new)
      );
   }
}
