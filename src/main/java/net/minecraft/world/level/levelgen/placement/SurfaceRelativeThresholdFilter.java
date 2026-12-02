package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.Heightmap;

public class SurfaceRelativeThresholdFilter extends PlacementFilter {
   public static final MapCodec<SurfaceRelativeThresholdFilter> CODEC = RecordCodecBuilder.mapCodec(
      arg0_mca18045fad2ea8ee -> arg0_mca18045fad2ea8ee.group(
            Heightmap.Types.CODEC.fieldOf("heightmap").forGetter(arg0_m29404a9c34d302f4 -> arg0_m29404a9c34d302f4.heightmap),
            Codec.INT.optionalFieldOf("min_inclusive", Integer.MIN_VALUE).forGetter(arg0_m28818bce0f90cf89 -> arg0_m28818bce0f90cf89.minInclusive),
            Codec.INT.optionalFieldOf("max_inclusive", Integer.MAX_VALUE).forGetter(arg0_m14fea9331d30f520 -> arg0_m14fea9331d30f520.maxInclusive)
         )
         .apply(arg0_mca18045fad2ea8ee, SurfaceRelativeThresholdFilter::new)
   );
   private final Heightmap.Types heightmap;
   private final int minInclusive;
   private final int maxInclusive;

   private SurfaceRelativeThresholdFilter(Heightmap.Types arg0_m071b5b581ce374c1, int arg1_m071b5b581ce374c1, int arg2_m071b5b581ce374c1) {
      this.heightmap = arg0_m071b5b581ce374c1;
      this.minInclusive = arg1_m071b5b581ce374c1;
      this.maxInclusive = arg2_m071b5b581ce374c1;
   }

   public static SurfaceRelativeThresholdFilter of(Heightmap.Types arg0_m9a1e53d7d1ad0c32, int arg1_m9a1e53d7d1ad0c32, int arg2_m9a1e53d7d1ad0c32) {
      return new SurfaceRelativeThresholdFilter(arg0_m9a1e53d7d1ad0c32, arg1_m9a1e53d7d1ad0c32, arg2_m9a1e53d7d1ad0c32);
   }

   @Override
   public PlacementModifierType<?> type() {
      return PlacementModifierType.SURFACE_RELATIVE_THRESHOLD_FILTER;
   }

   @Override
   protected boolean shouldPlace(PlacementContext arg0_mc3b514f9cff7c208, RandomSource arg1_mc3b514f9cff7c208, BlockPos arg2_mc3b514f9cff7c208) {
      long local4_1_mc3b514f9cff7c208 = arg0_mc3b514f9cff7c208.getHeight(this.heightmap, arg2_mc3b514f9cff7c208.getX(), arg2_mc3b514f9cff7c208.getZ());
      long local6_2_mc3b514f9cff7c208 = local4_1_mc3b514f9cff7c208 + this.minInclusive;
      long local8_3_mc3b514f9cff7c208 = local4_1_mc3b514f9cff7c208 + this.maxInclusive;
      return local6_2_mc3b514f9cff7c208 <= arg2_mc3b514f9cff7c208.getY() && arg2_mc3b514f9cff7c208.getY() <= local8_3_mc3b514f9cff7c208;
   }
}
