package net.minecraft.world.level.levelgen.feature.rootplacers;

import com.mojang.datafixers.Products.P3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import com.mojang.serialization.codecs.RecordCodecBuilder.Mu;
import java.util.Optional;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public abstract class RootPlacer {
   public static final Codec<RootPlacer> CODEC = BuiltInRegistries.ROOT_PLACER_TYPE.byNameCodec().dispatch(RootPlacer::type, RootPlacerType::codec);
   protected final IntProvider trunkOffsetY;
   protected final BlockStateProvider rootProvider;
   protected final Optional<AboveRootPlacement> aboveRootPlacement;

   public RootPlacer(IntProvider arg0_madc1629174ffafe6, BlockStateProvider arg1_madc1629174ffafe6, Optional<AboveRootPlacement> arg2_madc1629174ffafe6) {
      this.trunkOffsetY = arg0_madc1629174ffafe6;
      this.rootProvider = arg1_madc1629174ffafe6;
      this.aboveRootPlacement = arg2_madc1629174ffafe6;
   }

   protected abstract RootPlacerType<?> type();

   protected void placeRoot(
      LevelSimulatedReader arg0_mb00e32a2bfc3137e,
      BiConsumer<BlockPos, BlockState> arg1_mb00e32a2bfc3137e,
      RandomSource arg2_mb00e32a2bfc3137e,
      BlockPos arg3_mb00e32a2bfc3137e,
      TreeConfiguration arg4_mb00e32a2bfc3137e
   ) {
      if (this.canPlaceRoot(arg0_mb00e32a2bfc3137e, arg3_mb00e32a2bfc3137e)) {
         arg1_mb00e32a2bfc3137e.accept(
            arg3_mb00e32a2bfc3137e,
            this.getPotentiallyWaterloggedState(
               arg0_mb00e32a2bfc3137e, arg3_mb00e32a2bfc3137e, this.rootProvider.getState(arg2_mb00e32a2bfc3137e, arg3_mb00e32a2bfc3137e)
            )
         );
         if (this.aboveRootPlacement.isPresent()) {
            AboveRootPlacement local6_1_mb00e32a2bfc3137e = this.aboveRootPlacement.get();
            BlockPos local7_2_mb00e32a2bfc3137e = arg3_mb00e32a2bfc3137e.above();
            if (arg2_mb00e32a2bfc3137e.nextFloat() < local6_1_mb00e32a2bfc3137e.aboveRootPlacementChance()
               && arg0_mb00e32a2bfc3137e.isStateAtPosition(local7_2_mb00e32a2bfc3137e, BlockBehaviour.BlockStateBase::isAir)) {
               arg1_mb00e32a2bfc3137e.accept(
                  local7_2_mb00e32a2bfc3137e,
                  this.getPotentiallyWaterloggedState(
                     arg0_mb00e32a2bfc3137e,
                     local7_2_mb00e32a2bfc3137e,
                     local6_1_mb00e32a2bfc3137e.aboveRootProvider().getState(arg2_mb00e32a2bfc3137e, local7_2_mb00e32a2bfc3137e)
                  )
               );
            }
         }
      }
   }

   protected static <P extends RootPlacer> P3<Mu<P>, IntProvider, BlockStateProvider, Optional<AboveRootPlacement>> rootPlacerParts(
      Instance<P> arg0_m134e92b0710875db
   ) {
      return arg0_m134e92b0710875db.group(
         IntProvider.CODEC.fieldOf("trunk_offset_y").forGetter(arg0_m528810f4fdf17a37 -> arg0_m528810f4fdf17a37.trunkOffsetY),
         BlockStateProvider.CODEC.fieldOf("root_provider").forGetter(arg0_mc111ad33d8b7ecf0 -> arg0_mc111ad33d8b7ecf0.rootProvider),
         AboveRootPlacement.CODEC.optionalFieldOf("above_root_placement").forGetter(arg0_mfff3d749d0c766e5 -> arg0_mfff3d749d0c766e5.aboveRootPlacement)
      );
   }

   public BlockPos getTrunkOrigin(BlockPos arg0_m5056108e8768e8d6, RandomSource arg1_m5056108e8768e8d6) {
      return arg0_m5056108e8768e8d6.above(this.trunkOffsetY.sample(arg1_m5056108e8768e8d6));
   }

   protected boolean canPlaceRoot(LevelSimulatedReader arg0_ma979204ee8df3b5d, BlockPos arg1_ma979204ee8df3b5d) {
      return TreeFeature.validTreePos(arg0_ma979204ee8df3b5d, arg1_ma979204ee8df3b5d);
   }

   protected BlockState getPotentiallyWaterloggedState(
      LevelSimulatedReader arg0_mbbf7634d1d7f67c5, BlockPos arg1_mbbf7634d1d7f67c5, BlockState arg2_mbbf7634d1d7f67c5
   ) {
      if (arg2_mbbf7634d1d7f67c5.hasProperty(BlockStateProperties.WATERLOGGED)) {
         boolean local4_1_mbbf7634d1d7f67c5 = arg0_mbbf7634d1d7f67c5.isFluidAtPosition(
            arg1_mbbf7634d1d7f67c5, arg0_m3973521490681154 -> arg0_m3973521490681154.is(FluidTags.WATER)
         );
         return arg2_mbbf7634d1d7f67c5.setValue(BlockStateProperties.WATERLOGGED, local4_1_mbbf7634d1d7f67c5);
      } else {
         return arg2_mbbf7634d1d7f67c5;
      }
   }

   public abstract boolean placeRoots(
      LevelSimulatedReader var1, BiConsumer<BlockPos, BlockState> var2, RandomSource var3, BlockPos var4, BlockPos var5, TreeConfiguration var6
   );
}
