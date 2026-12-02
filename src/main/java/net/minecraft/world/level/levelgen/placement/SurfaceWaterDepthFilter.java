package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.Heightmap;

public class SurfaceWaterDepthFilter extends PlacementFilter {
   public static final MapCodec<SurfaceWaterDepthFilter> CODEC = RecordCodecBuilder.mapCodec(
      arg0_mf4fd026ea98f9fa5 -> arg0_mf4fd026ea98f9fa5.group(
            Codec.INT.fieldOf("max_water_depth").forGetter(arg0_m7baa0f54c248c29e -> arg0_m7baa0f54c248c29e.maxWaterDepth)
         )
         .apply(arg0_mf4fd026ea98f9fa5, SurfaceWaterDepthFilter::new)
   );
   private final int maxWaterDepth;

   @Override
   public PlacementModifierType<?> type() {
      return PlacementModifierType.SURFACE_WATER_DEPTH_FILTER;
   }

   private SurfaceWaterDepthFilter(int arg0_m5e4c3389ae6b9195) {
      this.maxWaterDepth = arg0_m5e4c3389ae6b9195;
   }

   @Override
   protected boolean shouldPlace(PlacementContext arg0_m229461dbac9e0a58, RandomSource arg1_m229461dbac9e0a58, BlockPos arg2_m229461dbac9e0a58) {
      int local4_1_m229461dbac9e0a58 = arg0_m229461dbac9e0a58.getHeight(
         Heightmap.Types.OCEAN_FLOOR, arg2_m229461dbac9e0a58.getX(), arg2_m229461dbac9e0a58.getZ()
      );
      int local5_2_m229461dbac9e0a58 = arg0_m229461dbac9e0a58.getHeight(
         Heightmap.Types.WORLD_SURFACE, arg2_m229461dbac9e0a58.getX(), arg2_m229461dbac9e0a58.getZ()
      );
      return local5_2_m229461dbac9e0a58 - local4_1_m229461dbac9e0a58 <= this.maxWaterDepth;
   }

   public static SurfaceWaterDepthFilter forMaxDepth(int arg0_m5036a0e60171b8dd) {
      return new SurfaceWaterDepthFilter(arg0_m5036a0e60171b8dd);
   }
}
