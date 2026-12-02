package net.minecraft.world.level.levelgen.structure.structures;

import com.google.common.collect.ImmutableMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

public class IglooPieces {
   public static final int GENERATION_HEIGHT = 90;
   static final ResourceLocation STRUCTURE_LOCATION_IGLOO = ResourceLocation.withDefaultNamespace("igloo/top");
   private static final ResourceLocation STRUCTURE_LOCATION_LADDER = ResourceLocation.withDefaultNamespace("igloo/middle");
   private static final ResourceLocation STRUCTURE_LOCATION_LABORATORY = ResourceLocation.withDefaultNamespace("igloo/bottom");
   static final Map<ResourceLocation, BlockPos> PIVOTS = ImmutableMap.of(
      STRUCTURE_LOCATION_IGLOO, new BlockPos(3, 5, 5), STRUCTURE_LOCATION_LADDER, new BlockPos(1, 3, 1), STRUCTURE_LOCATION_LABORATORY, new BlockPos(3, 6, 7)
   );
   static final Map<ResourceLocation, BlockPos> OFFSETS = ImmutableMap.of(
      STRUCTURE_LOCATION_IGLOO, BlockPos.ZERO, STRUCTURE_LOCATION_LADDER, new BlockPos(2, -3, 4), STRUCTURE_LOCATION_LABORATORY, new BlockPos(0, -3, -2)
   );

   public static void addPieces(
      StructureTemplateManager arg0_mb0e40c11574e5cfd,
      BlockPos arg1_mb0e40c11574e5cfd,
      Rotation arg2_mb0e40c11574e5cfd,
      StructurePieceAccessor arg3_mb0e40c11574e5cfd,
      RandomSource arg4_mb0e40c11574e5cfd
   ) {
      if (arg4_mb0e40c11574e5cfd.nextDouble() < 0.5) {
         int local5_1_mb0e40c11574e5cfd = arg4_mb0e40c11574e5cfd.nextInt(8) + 4;
         arg3_mb0e40c11574e5cfd.addPiece(
            new IglooPieces.IglooPiece(
               arg0_mb0e40c11574e5cfd, STRUCTURE_LOCATION_LABORATORY, arg1_mb0e40c11574e5cfd, arg2_mb0e40c11574e5cfd, local5_1_mb0e40c11574e5cfd * 3
            )
         );

         for (int local6_2_mb0e40c11574e5cfd = 0; local6_2_mb0e40c11574e5cfd < local5_1_mb0e40c11574e5cfd - 1; local6_2_mb0e40c11574e5cfd++) {
            arg3_mb0e40c11574e5cfd.addPiece(
               new IglooPieces.IglooPiece(
                  arg0_mb0e40c11574e5cfd, STRUCTURE_LOCATION_LADDER, arg1_mb0e40c11574e5cfd, arg2_mb0e40c11574e5cfd, local6_2_mb0e40c11574e5cfd * 3
               )
            );
         }
      }

      arg3_mb0e40c11574e5cfd.addPiece(
         new IglooPieces.IglooPiece(arg0_mb0e40c11574e5cfd, STRUCTURE_LOCATION_IGLOO, arg1_mb0e40c11574e5cfd, arg2_mb0e40c11574e5cfd, 0)
      );
   }

   public static class IglooPiece extends TemplateStructurePiece {
      public IglooPiece(StructureTemplateManager arg0_m5ac0e8095373f564, CompoundTag arg1_m5ac0e8095373f564) {
         super(
            StructurePieceType.IGLOO,
            arg1_m5ac0e8095373f564,
            arg0_m5ac0e8095373f564,
            arg1_mbad88f73eb2a4308 -> makeSettings(Rotation.valueOf(arg1_m5ac0e8095373f564.getString("Rot")), arg1_mbad88f73eb2a4308)
         );
      }

      private static StructurePlaceSettings makeSettings(Rotation arg0_m9ad536a0a8b89063, ResourceLocation arg1_m9ad536a0a8b89063) {
         return new StructurePlaceSettings()
            .setRotation(arg0_m9ad536a0a8b89063)
            .setMirror(Mirror.NONE)
            .setRotationPivot(IglooPieces.PIVOTS.get(arg1_m9ad536a0a8b89063))
            .addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK)
            .setLiquidSettings(LiquidSettings.IGNORE_WATERLOGGING);
      }

      private static BlockPos makePosition(ResourceLocation arg0_m744b1768bf5710d4, BlockPos arg1_m744b1768bf5710d4, int arg2_m744b1768bf5710d4) {
         return arg1_m744b1768bf5710d4.offset(IglooPieces.OFFSETS.get(arg0_m744b1768bf5710d4)).below(arg2_m744b1768bf5710d4);
      }

      @Override
      protected void addAdditionalSaveData(StructurePieceSerializationContext arg0_m0ca6d1470ca69153, CompoundTag arg1_m0ca6d1470ca69153) {
         super.addAdditionalSaveData(arg0_m0ca6d1470ca69153, arg1_m0ca6d1470ca69153);
         arg1_m0ca6d1470ca69153.putString("Rot", this.placeSettings.getRotation().name());
      }

      public IglooPiece(
         StructureTemplateManager arg0_mc06271a036e81fcc,
         ResourceLocation arg1_mc06271a036e81fcc,
         BlockPos arg2_mc06271a036e81fcc,
         Rotation arg3_mc06271a036e81fcc,
         int arg4_mc06271a036e81fcc
      ) {
         super(
            StructurePieceType.IGLOO,
            0,
            arg0_mc06271a036e81fcc,
            arg1_mc06271a036e81fcc,
            arg1_mc06271a036e81fcc.toString(),
            makeSettings(arg3_mc06271a036e81fcc, arg1_mc06271a036e81fcc),
            makePosition(arg1_mc06271a036e81fcc, arg2_mc06271a036e81fcc, arg4_mc06271a036e81fcc)
         );
      }

      @Override
      public void postProcess(
         WorldGenLevel arg0_m09a32d0e8bec4c37,
         StructureManager arg1_m09a32d0e8bec4c37,
         ChunkGenerator arg2_m09a32d0e8bec4c37,
         RandomSource arg3_m09a32d0e8bec4c37,
         BoundingBox arg4_m09a32d0e8bec4c37,
         ChunkPos arg5_m09a32d0e8bec4c37,
         BlockPos arg6_m09a32d0e8bec4c37
      ) {
         ResourceLocation local8_1_m09a32d0e8bec4c37 = ResourceLocation.parse(this.templateName);
         StructurePlaceSettings local9_2_m09a32d0e8bec4c37 = makeSettings(this.placeSettings.getRotation(), local8_1_m09a32d0e8bec4c37);
         BlockPos local10_3_m09a32d0e8bec4c37 = IglooPieces.OFFSETS.get(local8_1_m09a32d0e8bec4c37);
         BlockPos local11_4_m09a32d0e8bec4c37 = this.templatePosition
            .offset(
               StructureTemplate.calculateRelativePosition(
                  local9_2_m09a32d0e8bec4c37, new BlockPos(3 - local10_3_m09a32d0e8bec4c37.getX(), 0, -local10_3_m09a32d0e8bec4c37.getZ())
               )
            );
         int local12_5_m09a32d0e8bec4c37 = arg0_m09a32d0e8bec4c37.getHeight(
            Heightmap.Types.WORLD_SURFACE_WG, local11_4_m09a32d0e8bec4c37.getX(), local11_4_m09a32d0e8bec4c37.getZ()
         );
         BlockPos local13_6_m09a32d0e8bec4c37 = this.templatePosition;
         this.templatePosition = this.templatePosition.offset(0, local12_5_m09a32d0e8bec4c37 - 90 - 1, 0);
         super.postProcess(
            arg0_m09a32d0e8bec4c37,
            arg1_m09a32d0e8bec4c37,
            arg2_m09a32d0e8bec4c37,
            arg3_m09a32d0e8bec4c37,
            arg4_m09a32d0e8bec4c37,
            arg5_m09a32d0e8bec4c37,
            arg6_m09a32d0e8bec4c37
         );
         if (local8_1_m09a32d0e8bec4c37.equals(IglooPieces.STRUCTURE_LOCATION_IGLOO)) {
            BlockPos local14_7_m09a32d0e8bec4c37 = this.templatePosition
               .offset(StructureTemplate.calculateRelativePosition(local9_2_m09a32d0e8bec4c37, new BlockPos(3, 0, 5)));
            BlockState local15_8_m09a32d0e8bec4c37 = arg0_m09a32d0e8bec4c37.getBlockState(local14_7_m09a32d0e8bec4c37.below());
            if (!local15_8_m09a32d0e8bec4c37.isAir() && !local15_8_m09a32d0e8bec4c37.is(Blocks.LADDER)) {
               arg0_m09a32d0e8bec4c37.setBlock(local14_7_m09a32d0e8bec4c37, Blocks.SNOW_BLOCK.defaultBlockState(), 3);
            }
         }

         this.templatePosition = local13_6_m09a32d0e8bec4c37;
      }

      @Override
      protected void handleDataMarker(
         String arg0_m9a5b1a571c48a12f,
         BlockPos arg1_m9a5b1a571c48a12f,
         ServerLevelAccessor arg2_m9a5b1a571c48a12f,
         RandomSource arg3_m9a5b1a571c48a12f,
         BoundingBox arg4_m9a5b1a571c48a12f
      ) {
         if ("chest".equals(arg0_m9a5b1a571c48a12f)) {
            arg2_m9a5b1a571c48a12f.setBlock(arg1_m9a5b1a571c48a12f, Blocks.AIR.defaultBlockState(), 3);
            BlockEntity local6_1_m9a5b1a571c48a12f = arg2_m9a5b1a571c48a12f.getBlockEntity(arg1_m9a5b1a571c48a12f.below());
            if (local6_1_m9a5b1a571c48a12f instanceof ChestBlockEntity) {
               ((ChestBlockEntity)local6_1_m9a5b1a571c48a12f).setLootTable(BuiltInLootTables.IGLOO_CHEST, arg3_m9a5b1a571c48a12f.nextLong());
            }
         }
      }
   }
}
