package net.minecraft.world.level.levelgen.structure;

import com.mojang.logging.LogUtils;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.structures.OceanMonumentStructure;
import org.slf4j.Logger;

public final class StructureStart {
   public static final String INVALID_START_ID = "INVALID";
   public static final StructureStart INVALID_START = new StructureStart(null, new ChunkPos(0, 0), 0, new PiecesContainer(List.of()));
   private static final Logger LOGGER = LogUtils.getLogger();
   private final Structure structure;
   private final PiecesContainer pieceContainer;
   private final ChunkPos chunkPos;
   private int references;
   @Nullable
   private volatile BoundingBox cachedBoundingBox;

   public int getReferences() {
      return this.references;
   }

   public BoundingBox getBoundingBox() {
      BoundingBox local1_1_mb026564c054cc365 = this.cachedBoundingBox;
      if (local1_1_mb026564c054cc365 == null) {
         local1_1_mb026564c054cc365 = this.structure.adjustBoundingBox(this.pieceContainer.calculateBoundingBox());
         this.cachedBoundingBox = local1_1_mb026564c054cc365;
      }

      return local1_1_mb026564c054cc365;
   }

   public boolean isValid() {
      return !this.pieceContainer.isEmpty();
   }

   @Nullable
   public static StructureStart loadStaticStart(
      StructurePieceSerializationContext arg0_m2b53a8ffe5213680, CompoundTag arg1_m2b53a8ffe5213680, long arg2_m2b53a8ffe5213680
   ) {
      String local4_1_m2b53a8ffe5213680 = arg1_m2b53a8ffe5213680.getString("id");
      if ("INVALID".equals(local4_1_m2b53a8ffe5213680)) {
         return INVALID_START;
      }

      Registry<Structure> local5_3_m2b53a8ffe5213680 = arg0_m2b53a8ffe5213680.registryAccess().lookupOrThrow(Registries.STRUCTURE);
      Structure local6_4_m2b53a8ffe5213680 = local5_3_m2b53a8ffe5213680.getValue(ResourceLocation.parse(local4_1_m2b53a8ffe5213680));
      if (local6_4_m2b53a8ffe5213680 == null) {
         LOGGER.error("Unknown stucture id: {}", local4_1_m2b53a8ffe5213680);
         return null;
      }

      ChunkPos local7_6_m2b53a8ffe5213680 = new ChunkPos(arg1_m2b53a8ffe5213680.getInt("ChunkX"), arg1_m2b53a8ffe5213680.getInt("ChunkZ"));
      int local8_7_m2b53a8ffe5213680 = arg1_m2b53a8ffe5213680.getInt("references");
      ListTag local9_8_m2b53a8ffe5213680 = arg1_m2b53a8ffe5213680.getList("Children", 10);

      try {
         PiecesContainer local10_9_m2b53a8ffe5213680 = PiecesContainer.load(local9_8_m2b53a8ffe5213680, arg0_m2b53a8ffe5213680);
         if (local6_4_m2b53a8ffe5213680 instanceof OceanMonumentStructure) {
            local10_9_m2b53a8ffe5213680 = OceanMonumentStructure.regeneratePiecesAfterLoad(
               local7_6_m2b53a8ffe5213680, arg2_m2b53a8ffe5213680, local10_9_m2b53a8ffe5213680
            );
         }

         return new StructureStart(local6_4_m2b53a8ffe5213680, local7_6_m2b53a8ffe5213680, local8_7_m2b53a8ffe5213680, local10_9_m2b53a8ffe5213680);
      } catch (Exception local10_13_m2b53a8ffe5213680) {
         LOGGER.error("Failed Start with id {}", local4_1_m2b53a8ffe5213680, local10_13_m2b53a8ffe5213680);
         return null;
      }
   }

   public boolean canBeReferenced() {
      return this.references < this.getMaxReferences();
   }

   public Structure getStructure() {
      return this.structure;
   }

   public List<StructurePiece> getPieces() {
      return this.pieceContainer.pieces();
   }

   public void addReference() {
      this.references++;
   }

   public CompoundTag createTag(StructurePieceSerializationContext arg0_m578698055f3aae46, ChunkPos arg1_m578698055f3aae46) {
      CompoundTag local3_1_m578698055f3aae46 = new CompoundTag();
      if (this.isValid()) {
         local3_1_m578698055f3aae46.putString(
            "id", arg0_m578698055f3aae46.registryAccess().lookupOrThrow(Registries.STRUCTURE).getKey(this.structure).toString()
         );
         local3_1_m578698055f3aae46.putInt("ChunkX", arg1_m578698055f3aae46.x);
         local3_1_m578698055f3aae46.putInt("ChunkZ", arg1_m578698055f3aae46.z);
         local3_1_m578698055f3aae46.putInt("references", this.references);
         local3_1_m578698055f3aae46.put("Children", this.pieceContainer.save(arg0_m578698055f3aae46));
         return local3_1_m578698055f3aae46;
      } else {
         local3_1_m578698055f3aae46.putString("id", "INVALID");
         return local3_1_m578698055f3aae46;
      }
   }

   public ChunkPos getChunkPos() {
      return this.chunkPos;
   }

   public StructureStart(Structure arg0_m28d41f7ed513bedf, ChunkPos arg1_m28d41f7ed513bedf, int arg2_m28d41f7ed513bedf, PiecesContainer arg3_m28d41f7ed513bedf) {
      this.structure = arg0_m28d41f7ed513bedf;
      this.chunkPos = arg1_m28d41f7ed513bedf;
      this.references = arg2_m28d41f7ed513bedf;
      this.pieceContainer = arg3_m28d41f7ed513bedf;
   }

   protected int getMaxReferences() {
      return 1;
   }

   public void placeInChunk(
      WorldGenLevel arg0_m037283e76dd02d17,
      StructureManager arg1_m037283e76dd02d17,
      ChunkGenerator arg2_m037283e76dd02d17,
      RandomSource arg3_m037283e76dd02d17,
      BoundingBox arg4_m037283e76dd02d17,
      ChunkPos arg5_m037283e76dd02d17
   ) {
      List<StructurePiece> local7_1_m037283e76dd02d17 = this.pieceContainer.pieces();
      if (!local7_1_m037283e76dd02d17.isEmpty()) {
         BoundingBox local8_2_m037283e76dd02d17 = local7_1_m037283e76dd02d17.get(0).boundingBox;
         BlockPos local9_3_m037283e76dd02d17 = local8_2_m037283e76dd02d17.getCenter();
         BlockPos local10_4_m037283e76dd02d17 = new BlockPos(
            local9_3_m037283e76dd02d17.getX(), local8_2_m037283e76dd02d17.minY(), local9_3_m037283e76dd02d17.getZ()
         );

         for (StructurePiece local12_6_m037283e76dd02d17 : local7_1_m037283e76dd02d17) {
            if (local12_6_m037283e76dd02d17.getBoundingBox().intersects(arg4_m037283e76dd02d17)) {
               local12_6_m037283e76dd02d17.postProcess(
                  arg0_m037283e76dd02d17,
                  arg1_m037283e76dd02d17,
                  arg2_m037283e76dd02d17,
                  arg3_m037283e76dd02d17,
                  arg4_m037283e76dd02d17,
                  arg5_m037283e76dd02d17,
                  local10_4_m037283e76dd02d17
               );
            }
         }

         this.structure
            .afterPlace(
               arg0_m037283e76dd02d17,
               arg1_m037283e76dd02d17,
               arg2_m037283e76dd02d17,
               arg3_m037283e76dd02d17,
               arg4_m037283e76dd02d17,
               arg5_m037283e76dd02d17,
               this.pieceContainer
            );
      }
   }
}
