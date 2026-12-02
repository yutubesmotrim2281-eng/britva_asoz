package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.MultifaceSpreadeableBlock;

public class MultifaceGrowthConfiguration implements FeatureConfiguration {
   public static final Codec<MultifaceGrowthConfiguration> CODEC = RecordCodecBuilder.create(
      arg0_m0bdcdc5dd2671fa9 -> arg0_m0bdcdc5dd2671fa9.group(
            BuiltInRegistries.BLOCK
               .byNameCodec()
               .fieldOf("block")
               .flatXmap(MultifaceGrowthConfiguration::apply, DataResult::success)
               .orElse((MultifaceSpreadeableBlock)Blocks.GLOW_LICHEN)
               .forGetter(arg0_m2ff359d747990b5d -> arg0_m2ff359d747990b5d.placeBlock),
            Codec.intRange(1, 64).fieldOf("search_range").orElse(10).forGetter(arg0_m43936fb018aefe1a -> arg0_m43936fb018aefe1a.searchRange),
            Codec.BOOL.fieldOf("can_place_on_floor").orElse(false).forGetter(arg0_mdba822c36309e2cd -> arg0_mdba822c36309e2cd.canPlaceOnFloor),
            Codec.BOOL.fieldOf("can_place_on_ceiling").orElse(false).forGetter(arg0_mc0d4a14cba64e07e -> arg0_mc0d4a14cba64e07e.canPlaceOnCeiling),
            Codec.BOOL.fieldOf("can_place_on_wall").orElse(false).forGetter(arg0_me28bae74e4c1a666 -> arg0_me28bae74e4c1a666.canPlaceOnWall),
            Codec.floatRange(0.0F, 1.0F)
               .fieldOf("chance_of_spreading")
               .orElse(0.5F)
               .forGetter(arg0_m4d01d5e6d36ae425 -> arg0_m4d01d5e6d36ae425.chanceOfSpreading),
            RegistryCodecs.homogeneousList(Registries.BLOCK)
               .fieldOf("can_be_placed_on")
               .forGetter(arg0_m34e81d5d037319e0 -> arg0_m34e81d5d037319e0.canBePlacedOn)
         )
         .apply(arg0_m0bdcdc5dd2671fa9, MultifaceGrowthConfiguration::new)
   );
   public final MultifaceSpreadeableBlock placeBlock;
   public final int searchRange;
   public final boolean canPlaceOnFloor;
   public final boolean canPlaceOnCeiling;
   public final boolean canPlaceOnWall;
   public final float chanceOfSpreading;
   public final HolderSet<Block> canBePlacedOn;
   private final ObjectArrayList<Direction> validDirections;

   public List<Direction> getShuffledDirections(RandomSource arg0_m176a46bef2c1587b) {
      return Util.shuffledCopy(this.validDirections, arg0_m176a46bef2c1587b);
   }

   private static DataResult<MultifaceSpreadeableBlock> apply(Block arg0_m426f97322023c801) {
      return arg0_m426f97322023c801 instanceof MultifaceSpreadeableBlock local1_1_m426f97322023c801
         ? DataResult.success(local1_1_m426f97322023c801)
         : DataResult.error(() -> "Growth block should be a multiface spreadeable block");
   }

   public MultifaceGrowthConfiguration(
      MultifaceSpreadeableBlock arg0_m889b50aa35c94cca,
      int arg1_m889b50aa35c94cca,
      boolean arg2_m889b50aa35c94cca,
      boolean arg3_m889b50aa35c94cca,
      boolean arg4_m889b50aa35c94cca,
      float arg5_m889b50aa35c94cca,
      HolderSet<Block> arg6_m889b50aa35c94cca
   ) {
      this.placeBlock = arg0_m889b50aa35c94cca;
      this.searchRange = arg1_m889b50aa35c94cca;
      this.canPlaceOnFloor = arg2_m889b50aa35c94cca;
      this.canPlaceOnCeiling = arg3_m889b50aa35c94cca;
      this.canPlaceOnWall = arg4_m889b50aa35c94cca;
      this.chanceOfSpreading = arg5_m889b50aa35c94cca;
      this.canBePlacedOn = arg6_m889b50aa35c94cca;
      this.validDirections = new ObjectArrayList<>(6);
      if (arg3_m889b50aa35c94cca) {
         this.validDirections.add(Direction.UP);
      }

      if (arg2_m889b50aa35c94cca) {
         this.validDirections.add(Direction.DOWN);
      }

      if (arg4_m889b50aa35c94cca) {
         Direction.Plane.HORIZONTAL.forEach(this.validDirections::add);
      }
   }

   public List<Direction> getShuffledDirectionsExcept(RandomSource arg0_m94b7c46c1c13a61f, Direction arg1_m94b7c46c1c13a61f) {
      return Util.toShuffledList(
         this.validDirections.stream().filter(arg1_mb164e5e3efab9231 -> arg1_mb164e5e3efab9231 != arg1_m94b7c46c1c13a61f), arg0_m94b7c46c1c13a61f
      );
   }
}
