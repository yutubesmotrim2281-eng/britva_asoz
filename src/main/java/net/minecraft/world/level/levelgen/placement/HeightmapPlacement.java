package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.Heightmap;

public class HeightmapPlacement extends PlacementModifier {
   public static final MapCodec<HeightmapPlacement> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m8d17b367b49ae6e3 -> arg0_m8d17b367b49ae6e3.group(
            Heightmap.Types.CODEC.fieldOf("heightmap").forGetter(arg0_ma2c2e8e54b7ef251 -> arg0_ma2c2e8e54b7ef251.heightmap)
         )
         .apply(arg0_m8d17b367b49ae6e3, HeightmapPlacement::new)
   );
   private final Heightmap.Types heightmap;

   @Override
   public PlacementModifierType<?> type() {
      return PlacementModifierType.HEIGHTMAP;
   }

   private HeightmapPlacement(Heightmap.Types arg0_mc2740785ad214b0f) {
      this.heightmap = arg0_mc2740785ad214b0f;
   }

   public static HeightmapPlacement onHeightmap(Heightmap.Types arg0_m50183a7b41654f3d) {
      return new HeightmapPlacement(arg0_m50183a7b41654f3d);
   }

   @Override
   public Stream<BlockPos> getPositions(PlacementContext arg0_m97dcfc08123d315d, RandomSource arg1_m97dcfc08123d315d, BlockPos arg2_m97dcfc08123d315d) {
      int local4_1_m97dcfc08123d315d = arg2_m97dcfc08123d315d.getX();
      int local5_2_m97dcfc08123d315d = arg2_m97dcfc08123d315d.getZ();
      int local6_3_m97dcfc08123d315d = arg0_m97dcfc08123d315d.getHeight(this.heightmap, local4_1_m97dcfc08123d315d, local5_2_m97dcfc08123d315d);
      return local6_3_m97dcfc08123d315d > arg0_m97dcfc08123d315d.getMinY()
         ? Stream.of(new BlockPos(local4_1_m97dcfc08123d315d, local6_3_m97dcfc08123d315d, local5_2_m97dcfc08123d315d))
         : Stream.of();
   }
}
