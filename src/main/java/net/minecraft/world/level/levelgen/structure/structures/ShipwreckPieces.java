package net.minecraft.world.level.levelgen.structure.structures;

import java.util.Map;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootTable;

public class ShipwreckPieces {
   private static final int NUMBER_OF_BLOCKS_ALLOWED_IN_WORLD_GEN_REGION = 32;
   static final BlockPos PIVOT = new BlockPos(4, 0, 15);
   private static final ResourceLocation[] STRUCTURE_LOCATION_BEACHED = new ResourceLocation[]{
      ResourceLocation.withDefaultNamespace("shipwreck/with_mast"),
      ResourceLocation.withDefaultNamespace("shipwreck/sideways_full"),
      ResourceLocation.withDefaultNamespace("shipwreck/sideways_fronthalf"),
      ResourceLocation.withDefaultNamespace("shipwreck/sideways_backhalf"),
      ResourceLocation.withDefaultNamespace("shipwreck/rightsideup_full"),
      ResourceLocation.withDefaultNamespace("shipwreck/rightsideup_fronthalf"),
      ResourceLocation.withDefaultNamespace("shipwreck/rightsideup_backhalf"),
      ResourceLocation.withDefaultNamespace("shipwreck/with_mast_degraded"),
      ResourceLocation.withDefaultNamespace("shipwreck/rightsideup_full_degraded"),
      ResourceLocation.withDefaultNamespace("shipwreck/rightsideup_fronthalf_degraded"),
      ResourceLocation.withDefaultNamespace("shipwreck/rightsideup_backhalf_degraded")
   };
   private static final ResourceLocation[] STRUCTURE_LOCATION_OCEAN = new ResourceLocation[]{
      ResourceLocation.withDefaultNamespace("shipwreck/with_mast"),
      ResourceLocation.withDefaultNamespace("shipwreck/upsidedown_full"),
      ResourceLocation.withDefaultNamespace("shipwreck/upsidedown_fronthalf"),
      ResourceLocation.withDefaultNamespace("shipwreck/upsidedown_backhalf"),
      ResourceLocation.withDefaultNamespace("shipwreck/sideways_full"),
      ResourceLocation.withDefaultNamespace("shipwreck/sideways_fronthalf"),
      ResourceLocation.withDefaultNamespace("shipwreck/sideways_backhalf"),
      ResourceLocation.withDefaultNamespace("shipwreck/rightsideup_full"),
      ResourceLocation.withDefaultNamespace("shipwreck/rightsideup_fronthalf"),
      ResourceLocation.withDefaultNamespace("shipwreck/rightsideup_backhalf"),
      ResourceLocation.withDefaultNamespace("shipwreck/with_mast_degraded"),
      ResourceLocation.withDefaultNamespace("shipwreck/upsidedown_full_degraded"),
      ResourceLocation.withDefaultNamespace("shipwreck/upsidedown_fronthalf_degraded"),
      ResourceLocation.withDefaultNamespace("shipwreck/upsidedown_backhalf_degraded"),
      ResourceLocation.withDefaultNamespace("shipwreck/sideways_full_degraded"),
      ResourceLocation.withDefaultNamespace("shipwreck/sideways_fronthalf_degraded"),
      ResourceLocation.withDefaultNamespace("shipwreck/sideways_backhalf_degraded"),
      ResourceLocation.withDefaultNamespace("shipwreck/rightsideup_full_degraded"),
      ResourceLocation.withDefaultNamespace("shipwreck/rightsideup_fronthalf_degraded"),
      ResourceLocation.withDefaultNamespace("shipwreck/rightsideup_backhalf_degraded")
   };
   static final Map<String, ResourceKey<LootTable>> MARKERS_TO_LOOT = Map.of(
      "map_chest", BuiltInLootTables.SHIPWRECK_MAP, "treasure_chest", BuiltInLootTables.SHIPWRECK_TREASURE, "supply_chest", BuiltInLootTables.SHIPWRECK_SUPPLY
   );

   public static ShipwreckPieces.ShipwreckPiece addRandomPiece(
      StructureTemplateManager arg0_m749d9dbd7ad67ef1,
      BlockPos arg1_m749d9dbd7ad67ef1,
      Rotation arg2_m749d9dbd7ad67ef1,
      StructurePieceAccessor arg3_m749d9dbd7ad67ef1,
      RandomSource arg4_m749d9dbd7ad67ef1,
      boolean arg5_m749d9dbd7ad67ef1
   ) {
      ResourceLocation local6_3_m749d9dbd7ad67ef1 = Util.getRandom(
         arg5_m749d9dbd7ad67ef1 ? STRUCTURE_LOCATION_BEACHED : STRUCTURE_LOCATION_OCEAN, arg4_m749d9dbd7ad67ef1
      );
      ShipwreckPieces.ShipwreckPiece local7_4_m749d9dbd7ad67ef1 = new ShipwreckPieces.ShipwreckPiece(
         arg0_m749d9dbd7ad67ef1, local6_3_m749d9dbd7ad67ef1, arg1_m749d9dbd7ad67ef1, arg2_m749d9dbd7ad67ef1, arg5_m749d9dbd7ad67ef1
      );
      arg3_m749d9dbd7ad67ef1.addPiece(local7_4_m749d9dbd7ad67ef1);
      return local7_4_m749d9dbd7ad67ef1;
   }

   public static class ShipwreckPiece extends TemplateStructurePiece {
      private final boolean isBeached;

      public ShipwreckPiece(StructureTemplateManager arg0_m3dc152287576bdbc, CompoundTag arg1_m3dc152287576bdbc) {
         super(
            StructurePieceType.SHIPWRECK_PIECE,
            arg1_m3dc152287576bdbc,
            arg0_m3dc152287576bdbc,
            arg1_mfce7c7ac65714bf6 -> makeSettings(Rotation.valueOf(arg1_m3dc152287576bdbc.getString("Rot")))
         );
         this.isBeached = arg1_m3dc152287576bdbc.getBoolean("isBeached");
      }

      @Override
      public void postProcess(
         WorldGenLevel arg0_ma688e2554f0d9cca,
         StructureManager arg1_ma688e2554f0d9cca,
         ChunkGenerator arg2_ma688e2554f0d9cca,
         RandomSource arg3_ma688e2554f0d9cca,
         BoundingBox arg4_ma688e2554f0d9cca,
         ChunkPos arg5_ma688e2554f0d9cca,
         BlockPos arg6_ma688e2554f0d9cca
      ) {
         if (this.isTooBigToFitInWorldGenRegion()) {
            super.postProcess(
               arg0_ma688e2554f0d9cca,
               arg1_ma688e2554f0d9cca,
               arg2_ma688e2554f0d9cca,
               arg3_ma688e2554f0d9cca,
               arg4_ma688e2554f0d9cca,
               arg5_ma688e2554f0d9cca,
               arg6_ma688e2554f0d9cca
            );
         } else {
            int local8_2_ma688e2554f0d9cca = arg0_ma688e2554f0d9cca.getMaxY() + 1;
            int local9_3_ma688e2554f0d9cca = 0;
            Vec3i local10_4_ma688e2554f0d9cca = this.template.getSize();
            Heightmap.Types local11_7_ma688e2554f0d9cca = this.isBeached ? Heightmap.Types.WORLD_SURFACE_WG : Heightmap.Types.OCEAN_FLOOR_WG;
            int local12_8_ma688e2554f0d9cca = local10_4_ma688e2554f0d9cca.getX() * local10_4_ma688e2554f0d9cca.getZ();
            if (local12_8_ma688e2554f0d9cca == 0) {
               local9_3_ma688e2554f0d9cca = arg0_ma688e2554f0d9cca.getHeight(
                  local11_7_ma688e2554f0d9cca, this.templatePosition.getX(), this.templatePosition.getZ()
               );
            } else {
               BlockPos local13_10_ma688e2554f0d9cca = this.templatePosition
                  .offset(local10_4_ma688e2554f0d9cca.getX() - 1, 0, local10_4_ma688e2554f0d9cca.getZ() - 1);

               for (BlockPos local15_12_ma688e2554f0d9cca : BlockPos.betweenClosed(this.templatePosition, local13_10_ma688e2554f0d9cca)) {
                  int local16_13_ma688e2554f0d9cca = arg0_ma688e2554f0d9cca.getHeight(
                     local11_7_ma688e2554f0d9cca, local15_12_ma688e2554f0d9cca.getX(), local15_12_ma688e2554f0d9cca.getZ()
                  );
                  local9_3_ma688e2554f0d9cca += local16_13_ma688e2554f0d9cca;
                  local8_2_ma688e2554f0d9cca = Math.min(local8_2_ma688e2554f0d9cca, local16_13_ma688e2554f0d9cca);
               }

               local9_3_ma688e2554f0d9cca /= local12_8_ma688e2554f0d9cca;
            }

            this.adjustPositionHeight(
               this.isBeached ? this.calculateBeachedPosition(local8_2_ma688e2554f0d9cca, arg3_ma688e2554f0d9cca) : local9_3_ma688e2554f0d9cca
            );
            super.postProcess(
               arg0_ma688e2554f0d9cca,
               arg1_ma688e2554f0d9cca,
               arg2_ma688e2554f0d9cca,
               arg3_ma688e2554f0d9cca,
               arg4_ma688e2554f0d9cca,
               arg5_ma688e2554f0d9cca,
               arg6_ma688e2554f0d9cca
            );
         }
      }

      private static StructurePlaceSettings makeSettings(Rotation arg0_m549e272a6d54602c) {
         return new StructurePlaceSettings()
            .setRotation(arg0_m549e272a6d54602c)
            .setMirror(Mirror.NONE)
            .setRotationPivot(ShipwreckPieces.PIVOT)
            .addProcessor(BlockIgnoreProcessor.STRUCTURE_AND_AIR);
      }

      @Override
      protected void handleDataMarker(
         String arg0_ma7be6c558c3de66f,
         BlockPos arg1_ma7be6c558c3de66f,
         ServerLevelAccessor arg2_ma7be6c558c3de66f,
         RandomSource arg3_ma7be6c558c3de66f,
         BoundingBox arg4_ma7be6c558c3de66f
      ) {
         ResourceKey<LootTable> local6_1_ma7be6c558c3de66f = ShipwreckPieces.MARKERS_TO_LOOT.get(arg0_ma7be6c558c3de66f);
         if (local6_1_ma7be6c558c3de66f != null) {
            RandomizableContainer.setBlockEntityLootTable(
               arg2_ma7be6c558c3de66f, arg3_ma7be6c558c3de66f, arg1_ma7be6c558c3de66f.below(), local6_1_ma7be6c558c3de66f
            );
         }
      }

      public boolean isTooBigToFitInWorldGenRegion() {
         Vec3i local1_1_m1e14ff5577990274 = this.template.getSize();
         return local1_1_m1e14ff5577990274.getX() > 32 || local1_1_m1e14ff5577990274.getY() > 32;
      }

      @Override
      protected void addAdditionalSaveData(StructurePieceSerializationContext arg0_m2645685d0e37cc53, CompoundTag arg1_m2645685d0e37cc53) {
         super.addAdditionalSaveData(arg0_m2645685d0e37cc53, arg1_m2645685d0e37cc53);
         arg1_m2645685d0e37cc53.putBoolean("isBeached", this.isBeached);
         arg1_m2645685d0e37cc53.putString("Rot", this.placeSettings.getRotation().name());
      }

      public void adjustPositionHeight(int arg0_m5a8350bac81711f6) {
         this.templatePosition = new BlockPos(this.templatePosition.getX(), arg0_m5a8350bac81711f6, this.templatePosition.getZ());
      }

      public int calculateBeachedPosition(int arg0_m3acd5105ccecda9b, RandomSource arg1_m3acd5105ccecda9b) {
         return arg0_m3acd5105ccecda9b - this.template.getSize().getY() / 2 - arg1_m3acd5105ccecda9b.nextInt(3);
      }

      public ShipwreckPiece(
         StructureTemplateManager arg0_m1180c892f1200851,
         ResourceLocation arg1_m1180c892f1200851,
         BlockPos arg2_m1180c892f1200851,
         Rotation arg3_m1180c892f1200851,
         boolean arg4_m1180c892f1200851
      ) {
         super(
            StructurePieceType.SHIPWRECK_PIECE,
            0,
            arg0_m1180c892f1200851,
            arg1_m1180c892f1200851,
            arg1_m1180c892f1200851.toString(),
            makeSettings(arg3_m1180c892f1200851),
            arg2_m1180c892f1200851
         );
         this.isBeached = arg4_m1180c892f1200851;
      }
   }
}
