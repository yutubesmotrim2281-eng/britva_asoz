package net.minecraft.world.level.levelgen.structure.placement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;

public class RandomSpreadStructurePlacement extends StructurePlacement {
   public static final MapCodec<RandomSpreadStructurePlacement> CODEC = RecordCodecBuilder.<RandomSpreadStructurePlacement>mapCodec(
         arg0_m8e5a9d6c7210961d -> placementCodec(arg0_m8e5a9d6c7210961d)
            .and(
               arg0_m8e5a9d6c7210961d.group(
                  Codec.intRange(0, 4096).fieldOf("spacing").forGetter(RandomSpreadStructurePlacement::spacing),
                  Codec.intRange(0, 4096).fieldOf("separation").forGetter(RandomSpreadStructurePlacement::separation),
                  RandomSpreadType.CODEC.optionalFieldOf("spread_type", RandomSpreadType.LINEAR).forGetter(RandomSpreadStructurePlacement::spreadType)
               )
            )
            .apply(arg0_m8e5a9d6c7210961d, RandomSpreadStructurePlacement::new)
      )
      .validate(RandomSpreadStructurePlacement::validate);
   private final int spacing;
   private final int separation;
   private final RandomSpreadType spreadType;

   public int separation() {
      return this.separation;
   }

   public RandomSpreadType spreadType() {
      return this.spreadType;
   }

   @Override
   public StructurePlacementType<?> type() {
      return StructurePlacementType.RANDOM_SPREAD;
   }

   public RandomSpreadStructurePlacement(
      Vec3i arg0_m377e4df9a5f07706,
      StructurePlacement.FrequencyReductionMethod arg1_m377e4df9a5f07706,
      float arg2_m377e4df9a5f07706,
      int arg3_m377e4df9a5f07706,
      Optional<StructurePlacement.ExclusionZone> arg4_m377e4df9a5f07706,
      int arg5_m377e4df9a5f07706,
      int arg6_m377e4df9a5f07706,
      RandomSpreadType arg7_m377e4df9a5f07706
   ) {
      super(arg0_m377e4df9a5f07706, arg1_m377e4df9a5f07706, arg2_m377e4df9a5f07706, arg3_m377e4df9a5f07706, arg4_m377e4df9a5f07706);
      this.spacing = arg5_m377e4df9a5f07706;
      this.separation = arg6_m377e4df9a5f07706;
      this.spreadType = arg7_m377e4df9a5f07706;
   }

   public ChunkPos getPotentialStructureChunk(long arg0_m9d837bf827ebdcf1, int arg1_m9d837bf827ebdcf1, int arg2_m9d837bf827ebdcf1) {
      int local5_1_m9d837bf827ebdcf1 = Math.floorDiv(arg1_m9d837bf827ebdcf1, this.spacing);
      int local6_2_m9d837bf827ebdcf1 = Math.floorDiv(arg2_m9d837bf827ebdcf1, this.spacing);
      WorldgenRandom local7_3_m9d837bf827ebdcf1 = new WorldgenRandom(new LegacyRandomSource(0L));
      local7_3_m9d837bf827ebdcf1.setLargeFeatureWithSalt(arg0_m9d837bf827ebdcf1, local5_1_m9d837bf827ebdcf1, local6_2_m9d837bf827ebdcf1, this.salt());
      int local8_4_m9d837bf827ebdcf1 = this.spacing - this.separation;
      int local9_5_m9d837bf827ebdcf1 = this.spreadType.evaluate(local7_3_m9d837bf827ebdcf1, local8_4_m9d837bf827ebdcf1);
      int local10_6_m9d837bf827ebdcf1 = this.spreadType.evaluate(local7_3_m9d837bf827ebdcf1, local8_4_m9d837bf827ebdcf1);
      return new ChunkPos(
         local5_1_m9d837bf827ebdcf1 * this.spacing + local9_5_m9d837bf827ebdcf1, local6_2_m9d837bf827ebdcf1 * this.spacing + local10_6_m9d837bf827ebdcf1
      );
   }

   public RandomSpreadStructurePlacement(
      int arg0_m452f46f41447794a, int arg1_m452f46f41447794a, RandomSpreadType arg2_m452f46f41447794a, int arg3_m452f46f41447794a
   ) {
      this(
         Vec3i.ZERO,
         StructurePlacement.FrequencyReductionMethod.DEFAULT,
         1.0F,
         arg3_m452f46f41447794a,
         Optional.empty(),
         arg0_m452f46f41447794a,
         arg1_m452f46f41447794a,
         arg2_m452f46f41447794a
      );
   }

   @Override
   protected boolean isPlacementChunk(ChunkGeneratorStructureState arg0_m1d2434036efe7ba0, int arg1_m1d2434036efe7ba0, int arg2_m1d2434036efe7ba0) {
      ChunkPos local4_1_m1d2434036efe7ba0 = this.getPotentialStructureChunk(
         arg0_m1d2434036efe7ba0.getLevelSeed(), arg1_m1d2434036efe7ba0, arg2_m1d2434036efe7ba0
      );
      return local4_1_m1d2434036efe7ba0.x == arg1_m1d2434036efe7ba0 && local4_1_m1d2434036efe7ba0.z == arg2_m1d2434036efe7ba0;
   }

   public int spacing() {
      return this.spacing;
   }

   private static DataResult<RandomSpreadStructurePlacement> validate(RandomSpreadStructurePlacement arg0_m9f764395dd4a3a1b) {
      return arg0_m9f764395dd4a3a1b.spacing <= arg0_m9f764395dd4a3a1b.separation
         ? DataResult.error(() -> "Spacing has to be larger than separation")
         : DataResult.success(arg0_m9f764395dd4a3a1b);
   }
}
