package net.minecraft.world.level.levelgen.structure.structures;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

public class NetherFossilStructure extends Structure {
   public static final MapCodec<NetherFossilStructure> CODEC = RecordCodecBuilder.mapCodec(
      arg0_mb7572b0a08f54292 -> arg0_mb7572b0a08f54292.group(
            settingsCodec(arg0_mb7572b0a08f54292), HeightProvider.CODEC.fieldOf("height").forGetter(arg0_m0456f75f9ab72fa5 -> arg0_m0456f75f9ab72fa5.height)
         )
         .apply(arg0_mb7572b0a08f54292, NetherFossilStructure::new)
   );
   public final HeightProvider height;

   @Override
   public StructureType<?> type() {
      return StructureType.NETHER_FOSSIL;
   }

   @Override
   public Optional<Structure.GenerationStub> findGenerationPoint(Structure.GenerationContext arg0_mf0b8c505fd4129c6) {
      WorldgenRandom local2_1_mf0b8c505fd4129c6 = arg0_mf0b8c505fd4129c6.random();
      int local3_2_mf0b8c505fd4129c6 = arg0_mf0b8c505fd4129c6.chunkPos().getMinBlockX() + local2_1_mf0b8c505fd4129c6.nextInt(16);
      int local4_3_mf0b8c505fd4129c6 = arg0_mf0b8c505fd4129c6.chunkPos().getMinBlockZ() + local2_1_mf0b8c505fd4129c6.nextInt(16);
      int local5_4_mf0b8c505fd4129c6 = arg0_mf0b8c505fd4129c6.chunkGenerator().getSeaLevel();
      WorldGenerationContext local6_5_mf0b8c505fd4129c6 = new WorldGenerationContext(
         arg0_mf0b8c505fd4129c6.chunkGenerator(), arg0_mf0b8c505fd4129c6.heightAccessor()
      );
      int local7_6_mf0b8c505fd4129c6 = this.height.sample(local2_1_mf0b8c505fd4129c6, local6_5_mf0b8c505fd4129c6);
      NoiseColumn local8_7_mf0b8c505fd4129c6 = arg0_mf0b8c505fd4129c6.chunkGenerator()
         .getBaseColumn(local3_2_mf0b8c505fd4129c6, local4_3_mf0b8c505fd4129c6, arg0_mf0b8c505fd4129c6.heightAccessor(), arg0_mf0b8c505fd4129c6.randomState());
      BlockPos.MutableBlockPos local9_8_mf0b8c505fd4129c6 = new BlockPos.MutableBlockPos(
         local3_2_mf0b8c505fd4129c6, local7_6_mf0b8c505fd4129c6, local4_3_mf0b8c505fd4129c6
      );

      while (local7_6_mf0b8c505fd4129c6 > local5_4_mf0b8c505fd4129c6) {
         BlockState local10_9_mf0b8c505fd4129c6 = local8_7_mf0b8c505fd4129c6.getBlock(local7_6_mf0b8c505fd4129c6);
         BlockState local11_10_mf0b8c505fd4129c6 = local8_7_mf0b8c505fd4129c6.getBlock(--local7_6_mf0b8c505fd4129c6);
         if (local10_9_mf0b8c505fd4129c6.isAir()
            && (
               local11_10_mf0b8c505fd4129c6.is(Blocks.SOUL_SAND)
                  || local11_10_mf0b8c505fd4129c6.isFaceSturdy(
                     EmptyBlockGetter.INSTANCE, local9_8_mf0b8c505fd4129c6.setY(local7_6_mf0b8c505fd4129c6), Direction.UP
                  )
            )) {
            break;
         }
      }

      if (local7_6_mf0b8c505fd4129c6 <= local5_4_mf0b8c505fd4129c6) {
         return Optional.empty();
      }

      BlockPos local10_14_mf0b8c505fd4129c6 = new BlockPos(local3_2_mf0b8c505fd4129c6, local7_6_mf0b8c505fd4129c6, local4_3_mf0b8c505fd4129c6);
      return Optional.of(
         new Structure.GenerationStub(
            local10_14_mf0b8c505fd4129c6,
            arg3_m640244cd28fe545f -> NetherFossilPieces.addPieces(
               arg0_mf0b8c505fd4129c6.structureTemplateManager(), arg3_m640244cd28fe545f, local2_1_mf0b8c505fd4129c6, local10_14_mf0b8c505fd4129c6
            )
         )
      );
   }

   public NetherFossilStructure(Structure.StructureSettings arg0_m8cb52554efd7be4f, HeightProvider arg1_m8cb52554efd7be4f) {
      super(arg0_m8cb52554efd7be4f);
      this.height = arg1_m8cb52554efd7be4f;
   }
}
