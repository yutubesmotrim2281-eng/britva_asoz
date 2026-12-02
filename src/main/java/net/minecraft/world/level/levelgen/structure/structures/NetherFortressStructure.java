package net.minecraft.world.level.levelgen.structure.structures;

import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;

public class NetherFortressStructure extends Structure {
   public static final WeightedRandomList<MobSpawnSettings.SpawnerData> FORTRESS_ENEMIES = WeightedRandomList.create(
      new MobSpawnSettings.SpawnerData(EntityType.BLAZE, 10, 2, 3),
      new MobSpawnSettings.SpawnerData(EntityType.ZOMBIFIED_PIGLIN, 5, 4, 4),
      new MobSpawnSettings.SpawnerData(EntityType.WITHER_SKELETON, 8, 5, 5),
      new MobSpawnSettings.SpawnerData(EntityType.SKELETON, 2, 5, 5),
      new MobSpawnSettings.SpawnerData(EntityType.MAGMA_CUBE, 3, 4, 4)
   );
   public static final MapCodec<NetherFortressStructure> CODEC = simpleCodec(NetherFortressStructure::new);

   private static void generatePieces(StructurePiecesBuilder arg0_m9a3dc43770ddba8a, Structure.GenerationContext arg1_m9a3dc43770ddba8a) {
      NetherFortressPieces.StartPiece local2_1_m9a3dc43770ddba8a = new NetherFortressPieces.StartPiece(
         arg1_m9a3dc43770ddba8a.random(), arg1_m9a3dc43770ddba8a.chunkPos().getBlockX(2), arg1_m9a3dc43770ddba8a.chunkPos().getBlockZ(2)
      );
      arg0_m9a3dc43770ddba8a.addPiece(local2_1_m9a3dc43770ddba8a);
      local2_1_m9a3dc43770ddba8a.addChildren(local2_1_m9a3dc43770ddba8a, arg0_m9a3dc43770ddba8a, arg1_m9a3dc43770ddba8a.random());
      List<StructurePiece> local3_2_m9a3dc43770ddba8a = local2_1_m9a3dc43770ddba8a.pendingChildren;

      while (!local3_2_m9a3dc43770ddba8a.isEmpty()) {
         int local4_3_m9a3dc43770ddba8a = arg1_m9a3dc43770ddba8a.random().nextInt(local3_2_m9a3dc43770ddba8a.size());
         StructurePiece local5_4_m9a3dc43770ddba8a = local3_2_m9a3dc43770ddba8a.remove(local4_3_m9a3dc43770ddba8a);
         local5_4_m9a3dc43770ddba8a.addChildren(local2_1_m9a3dc43770ddba8a, arg0_m9a3dc43770ddba8a, arg1_m9a3dc43770ddba8a.random());
      }

      arg0_m9a3dc43770ddba8a.moveInsideHeights(arg1_m9a3dc43770ddba8a.random(), 48, 70);
   }

   public NetherFortressStructure(Structure.StructureSettings arg0_m2dfa60364f8bd05b) {
      super(arg0_m2dfa60364f8bd05b);
   }

   @Override
   public Optional<Structure.GenerationStub> findGenerationPoint(Structure.GenerationContext arg0_mf18efa50923d807e) {
      ChunkPos local2_1_mf18efa50923d807e = arg0_mf18efa50923d807e.chunkPos();
      BlockPos local3_2_mf18efa50923d807e = new BlockPos(local2_1_mf18efa50923d807e.getMinBlockX(), 64, local2_1_mf18efa50923d807e.getMinBlockZ());
      return Optional.of(
         new Structure.GenerationStub(local3_2_mf18efa50923d807e, arg1_m25d6df79afa1f478 -> generatePieces(arg1_m25d6df79afa1f478, arg0_mf18efa50923d807e))
      );
   }

   @Override
   public StructureType<?> type() {
      return StructureType.FORTRESS;
   }
}
