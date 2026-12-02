package net.minecraft.world.level.levelgen.structure.structures;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;

public class OceanRuinStructure extends Structure {
   public static final MapCodec<OceanRuinStructure> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m2acec86a7933f074 -> arg0_m2acec86a7933f074.group(
            settingsCodec(arg0_m2acec86a7933f074),
            OceanRuinStructure.Type.CODEC.fieldOf("biome_temp").forGetter(arg0_m808134620d3079c5 -> arg0_m808134620d3079c5.biomeTemp),
            Codec.floatRange(0.0F, 1.0F).fieldOf("large_probability").forGetter(arg0_m52d7cff080c801f5 -> arg0_m52d7cff080c801f5.largeProbability),
            Codec.floatRange(0.0F, 1.0F).fieldOf("cluster_probability").forGetter(arg0_m4897947c2256ca72 -> arg0_m4897947c2256ca72.clusterProbability)
         )
         .apply(arg0_m2acec86a7933f074, OceanRuinStructure::new)
   );
   public final OceanRuinStructure.Type biomeTemp;
   public final float largeProbability;
   public final float clusterProbability;

   public OceanRuinStructure(
      Structure.StructureSettings arg0_m0180b72aa873ab67,
      OceanRuinStructure.Type arg1_m0180b72aa873ab67,
      float arg2_m0180b72aa873ab67,
      float arg3_m0180b72aa873ab67
   ) {
      super(arg0_m0180b72aa873ab67);
      this.biomeTemp = arg1_m0180b72aa873ab67;
      this.largeProbability = arg2_m0180b72aa873ab67;
      this.clusterProbability = arg3_m0180b72aa873ab67;
   }

   private void generatePieces(StructurePiecesBuilder arg0_m31a8d3a370103762, Structure.GenerationContext arg1_m31a8d3a370103762) {
      BlockPos local3_1_m31a8d3a370103762 = new BlockPos(arg1_m31a8d3a370103762.chunkPos().getMinBlockX(), 90, arg1_m31a8d3a370103762.chunkPos().getMinBlockZ());
      Rotation local4_2_m31a8d3a370103762 = Rotation.getRandom(arg1_m31a8d3a370103762.random());
      OceanRuinPieces.addPieces(
         arg1_m31a8d3a370103762.structureTemplateManager(),
         local3_1_m31a8d3a370103762,
         local4_2_m31a8d3a370103762,
         arg0_m31a8d3a370103762,
         arg1_m31a8d3a370103762.random(),
         this
      );
   }

   @Override
   public Optional<Structure.GenerationStub> findGenerationPoint(Structure.GenerationContext arg0_m1e92e8b23921e08d) {
      return onTopOfChunkCenter(
         arg0_m1e92e8b23921e08d, Heightmap.Types.OCEAN_FLOOR_WG, arg1_m31369c24e4a71ca0 -> this.generatePieces(arg1_m31369c24e4a71ca0, arg0_m1e92e8b23921e08d)
      );
   }

   @Override
   public StructureType<?> type() {
      return StructureType.OCEAN_RUIN;
   }

   public enum Type implements StringRepresentable {
      WARM("warm"),
      COLD("cold");

      public static final Codec<OceanRuinStructure.Type> CODEC = StringRepresentable.fromEnum(OceanRuinStructure.Type::values);
      private final String name;

      Type(String var3) {
         this.name = var3;
      }

      public String getName() {
         return this.name;
      }

      @Override
      public String getSerializedName() {
         return this.name;
      }
   }
}
