package net.minecraft.world.level.levelgen.structure.structures;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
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
import net.minecraft.world.level.levelgen.structure.templatesystem.AlwaysTrueTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockRotProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.CappedProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.PosAlwaysTrueTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.ProcessorRule;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.levelgen.structure.templatesystem.rule.blockentity.AppendLoot;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootTable;

public class OceanRuinPieces {
   static final StructureProcessor WARM_SUSPICIOUS_BLOCK_PROCESSOR = archyRuleProcessor(
      Blocks.SAND, Blocks.SUSPICIOUS_SAND, BuiltInLootTables.OCEAN_RUIN_WARM_ARCHAEOLOGY
   );
   static final StructureProcessor COLD_SUSPICIOUS_BLOCK_PROCESSOR = archyRuleProcessor(
      Blocks.GRAVEL, Blocks.SUSPICIOUS_GRAVEL, BuiltInLootTables.OCEAN_RUIN_COLD_ARCHAEOLOGY
   );
   private static final ResourceLocation[] WARM_RUINS = new ResourceLocation[]{
      ResourceLocation.withDefaultNamespace("underwater_ruin/warm_1"),
      ResourceLocation.withDefaultNamespace("underwater_ruin/warm_2"),
      ResourceLocation.withDefaultNamespace("underwater_ruin/warm_3"),
      ResourceLocation.withDefaultNamespace("underwater_ruin/warm_4"),
      ResourceLocation.withDefaultNamespace("underwater_ruin/warm_5"),
      ResourceLocation.withDefaultNamespace("underwater_ruin/warm_6"),
      ResourceLocation.withDefaultNamespace("underwater_ruin/warm_7"),
      ResourceLocation.withDefaultNamespace("underwater_ruin/warm_8")
   };
   private static final ResourceLocation[] RUINS_BRICK = new ResourceLocation[]{
      ResourceLocation.withDefaultNamespace("underwater_ruin/brick_1"),
      ResourceLocation.withDefaultNamespace("underwater_ruin/brick_2"),
      ResourceLocation.withDefaultNamespace("underwater_ruin/brick_3"),
      ResourceLocation.withDefaultNamespace("underwater_ruin/brick_4"),
      ResourceLocation.withDefaultNamespace("underwater_ruin/brick_5"),
      ResourceLocation.withDefaultNamespace("underwater_ruin/brick_6"),
      ResourceLocation.withDefaultNamespace("underwater_ruin/brick_7"),
      ResourceLocation.withDefaultNamespace("underwater_ruin/brick_8")
   };
   private static final ResourceLocation[] RUINS_CRACKED = new ResourceLocation[]{
      ResourceLocation.withDefaultNamespace("underwater_ruin/cracked_1"),
      ResourceLocation.withDefaultNamespace("underwater_ruin/cracked_2"),
      ResourceLocation.withDefaultNamespace("underwater_ruin/cracked_3"),
      ResourceLocation.withDefaultNamespace("underwater_ruin/cracked_4"),
      ResourceLocation.withDefaultNamespace("underwater_ruin/cracked_5"),
      ResourceLocation.withDefaultNamespace("underwater_ruin/cracked_6"),
      ResourceLocation.withDefaultNamespace("underwater_ruin/cracked_7"),
      ResourceLocation.withDefaultNamespace("underwater_ruin/cracked_8")
   };
   private static final ResourceLocation[] RUINS_MOSSY = new ResourceLocation[]{
      ResourceLocation.withDefaultNamespace("underwater_ruin/mossy_1"),
      ResourceLocation.withDefaultNamespace("underwater_ruin/mossy_2"),
      ResourceLocation.withDefaultNamespace("underwater_ruin/mossy_3"),
      ResourceLocation.withDefaultNamespace("underwater_ruin/mossy_4"),
      ResourceLocation.withDefaultNamespace("underwater_ruin/mossy_5"),
      ResourceLocation.withDefaultNamespace("underwater_ruin/mossy_6"),
      ResourceLocation.withDefaultNamespace("underwater_ruin/mossy_7"),
      ResourceLocation.withDefaultNamespace("underwater_ruin/mossy_8")
   };
   private static final ResourceLocation[] BIG_RUINS_BRICK = new ResourceLocation[]{
      ResourceLocation.withDefaultNamespace("underwater_ruin/big_brick_1"),
      ResourceLocation.withDefaultNamespace("underwater_ruin/big_brick_2"),
      ResourceLocation.withDefaultNamespace("underwater_ruin/big_brick_3"),
      ResourceLocation.withDefaultNamespace("underwater_ruin/big_brick_8")
   };
   private static final ResourceLocation[] BIG_RUINS_MOSSY = new ResourceLocation[]{
      ResourceLocation.withDefaultNamespace("underwater_ruin/big_mossy_1"),
      ResourceLocation.withDefaultNamespace("underwater_ruin/big_mossy_2"),
      ResourceLocation.withDefaultNamespace("underwater_ruin/big_mossy_3"),
      ResourceLocation.withDefaultNamespace("underwater_ruin/big_mossy_8")
   };
   private static final ResourceLocation[] BIG_RUINS_CRACKED = new ResourceLocation[]{
      ResourceLocation.withDefaultNamespace("underwater_ruin/big_cracked_1"),
      ResourceLocation.withDefaultNamespace("underwater_ruin/big_cracked_2"),
      ResourceLocation.withDefaultNamespace("underwater_ruin/big_cracked_3"),
      ResourceLocation.withDefaultNamespace("underwater_ruin/big_cracked_8")
   };
   private static final ResourceLocation[] BIG_WARM_RUINS = new ResourceLocation[]{
      ResourceLocation.withDefaultNamespace("underwater_ruin/big_warm_4"),
      ResourceLocation.withDefaultNamespace("underwater_ruin/big_warm_5"),
      ResourceLocation.withDefaultNamespace("underwater_ruin/big_warm_6"),
      ResourceLocation.withDefaultNamespace("underwater_ruin/big_warm_7")
   };

   private static ResourceLocation getSmallWarmRuin(RandomSource arg0_mc0bed86a3b7e5cfa) {
      return Util.getRandom(WARM_RUINS, arg0_mc0bed86a3b7e5cfa);
   }

   private static StructureProcessor archyRuleProcessor(
      Block arg0_m0a9a917528a36d92, Block arg1_m0a9a917528a36d92, ResourceKey<LootTable> arg2_m0a9a917528a36d92
   ) {
      return new CappedProcessor(
         new RuleProcessor(
            List.of(
               new ProcessorRule(
                  new BlockMatchTest(arg0_m0a9a917528a36d92),
                  AlwaysTrueTest.INSTANCE,
                  PosAlwaysTrueTest.INSTANCE,
                  arg1_m0a9a917528a36d92.defaultBlockState(),
                  new AppendLoot(arg2_m0a9a917528a36d92)
               )
            )
         ),
         ConstantInt.of(5)
      );
   }

   private static ResourceLocation getBigWarmRuin(RandomSource arg0_m9a06e4bc8b0ea63d) {
      return Util.getRandom(BIG_WARM_RUINS, arg0_m9a06e4bc8b0ea63d);
   }

   public static void addPieces(
      StructureTemplateManager arg0_m017dd7c4af2cba4a,
      BlockPos arg1_m017dd7c4af2cba4a,
      Rotation arg2_m017dd7c4af2cba4a,
      StructurePieceAccessor arg3_m017dd7c4af2cba4a,
      RandomSource arg4_m017dd7c4af2cba4a,
      OceanRuinStructure arg5_m017dd7c4af2cba4a
   ) {
      boolean local6_3_m017dd7c4af2cba4a = arg4_m017dd7c4af2cba4a.nextFloat() <= arg5_m017dd7c4af2cba4a.largeProbability;
      float local7_6_m017dd7c4af2cba4a = local6_3_m017dd7c4af2cba4a ? 0.9F : 0.8F;
      addPiece(
         arg0_m017dd7c4af2cba4a,
         arg1_m017dd7c4af2cba4a,
         arg2_m017dd7c4af2cba4a,
         arg3_m017dd7c4af2cba4a,
         arg4_m017dd7c4af2cba4a,
         arg5_m017dd7c4af2cba4a,
         local6_3_m017dd7c4af2cba4a,
         local7_6_m017dd7c4af2cba4a
      );
      if (local6_3_m017dd7c4af2cba4a && arg4_m017dd7c4af2cba4a.nextFloat() <= arg5_m017dd7c4af2cba4a.clusterProbability) {
         addClusterRuins(
            arg0_m017dd7c4af2cba4a, arg4_m017dd7c4af2cba4a, arg2_m017dd7c4af2cba4a, arg1_m017dd7c4af2cba4a, arg5_m017dd7c4af2cba4a, arg3_m017dd7c4af2cba4a
         );
      }
   }

   private static void addClusterRuins(
      StructureTemplateManager arg0_m23b5e8573fd472d2,
      RandomSource arg1_m23b5e8573fd472d2,
      Rotation arg2_m23b5e8573fd472d2,
      BlockPos arg3_m23b5e8573fd472d2,
      OceanRuinStructure arg4_m23b5e8573fd472d2,
      StructurePieceAccessor arg5_m23b5e8573fd472d2
   ) {
      BlockPos local6_1_m23b5e8573fd472d2 = new BlockPos(arg3_m23b5e8573fd472d2.getX(), 90, arg3_m23b5e8573fd472d2.getZ());
      BlockPos local7_2_m23b5e8573fd472d2 = StructureTemplate.transform(new BlockPos(15, 0, 15), Mirror.NONE, arg2_m23b5e8573fd472d2, BlockPos.ZERO)
         .offset(local6_1_m23b5e8573fd472d2);
      BoundingBox local8_3_m23b5e8573fd472d2 = BoundingBox.fromCorners(local6_1_m23b5e8573fd472d2, local7_2_m23b5e8573fd472d2);
      BlockPos local9_4_m23b5e8573fd472d2 = new BlockPos(
         Math.min(local6_1_m23b5e8573fd472d2.getX(), local7_2_m23b5e8573fd472d2.getX()),
         local6_1_m23b5e8573fd472d2.getY(),
         Math.min(local6_1_m23b5e8573fd472d2.getZ(), local7_2_m23b5e8573fd472d2.getZ())
      );
      List<BlockPos> local10_5_m23b5e8573fd472d2 = allPositions(arg1_m23b5e8573fd472d2, local9_4_m23b5e8573fd472d2);
      int local11_6_m23b5e8573fd472d2 = Mth.nextInt(arg1_m23b5e8573fd472d2, 4, 8);

      for (int local12_7_m23b5e8573fd472d2 = 0; local12_7_m23b5e8573fd472d2 < local11_6_m23b5e8573fd472d2; local12_7_m23b5e8573fd472d2++) {
         if (!local10_5_m23b5e8573fd472d2.isEmpty()) {
            int local13_8_m23b5e8573fd472d2 = arg1_m23b5e8573fd472d2.nextInt(local10_5_m23b5e8573fd472d2.size());
            BlockPos local14_9_m23b5e8573fd472d2 = local10_5_m23b5e8573fd472d2.remove(local13_8_m23b5e8573fd472d2);
            Rotation local15_10_m23b5e8573fd472d2 = Rotation.getRandom(arg1_m23b5e8573fd472d2);
            BlockPos local16_11_m23b5e8573fd472d2 = StructureTemplate.transform(new BlockPos(5, 0, 6), Mirror.NONE, local15_10_m23b5e8573fd472d2, BlockPos.ZERO)
               .offset(local14_9_m23b5e8573fd472d2);
            BoundingBox local17_12_m23b5e8573fd472d2 = BoundingBox.fromCorners(local14_9_m23b5e8573fd472d2, local16_11_m23b5e8573fd472d2);
            if (!local17_12_m23b5e8573fd472d2.intersects(local8_3_m23b5e8573fd472d2)) {
               addPiece(
                  arg0_m23b5e8573fd472d2,
                  local14_9_m23b5e8573fd472d2,
                  local15_10_m23b5e8573fd472d2,
                  arg5_m23b5e8573fd472d2,
                  arg1_m23b5e8573fd472d2,
                  arg4_m23b5e8573fd472d2,
                  false,
                  0.8F
               );
            }
         }
      }
   }

   private static List<BlockPos> allPositions(RandomSource arg0_mcea85d1eb46f2573, BlockPos arg1_mcea85d1eb46f2573) {
      List<BlockPos> local2_1_mcea85d1eb46f2573 = Lists.newArrayList();
      local2_1_mcea85d1eb46f2573.add(
         arg1_mcea85d1eb46f2573.offset(-16 + Mth.nextInt(arg0_mcea85d1eb46f2573, 1, 8), 0, 16 + Mth.nextInt(arg0_mcea85d1eb46f2573, 1, 7))
      );
      local2_1_mcea85d1eb46f2573.add(
         arg1_mcea85d1eb46f2573.offset(-16 + Mth.nextInt(arg0_mcea85d1eb46f2573, 1, 8), 0, Mth.nextInt(arg0_mcea85d1eb46f2573, 1, 7))
      );
      local2_1_mcea85d1eb46f2573.add(
         arg1_mcea85d1eb46f2573.offset(-16 + Mth.nextInt(arg0_mcea85d1eb46f2573, 1, 8), 0, -16 + Mth.nextInt(arg0_mcea85d1eb46f2573, 4, 8))
      );
      local2_1_mcea85d1eb46f2573.add(
         arg1_mcea85d1eb46f2573.offset(Mth.nextInt(arg0_mcea85d1eb46f2573, 1, 7), 0, 16 + Mth.nextInt(arg0_mcea85d1eb46f2573, 1, 7))
      );
      local2_1_mcea85d1eb46f2573.add(
         arg1_mcea85d1eb46f2573.offset(Mth.nextInt(arg0_mcea85d1eb46f2573, 1, 7), 0, -16 + Mth.nextInt(arg0_mcea85d1eb46f2573, 4, 6))
      );
      local2_1_mcea85d1eb46f2573.add(
         arg1_mcea85d1eb46f2573.offset(16 + Mth.nextInt(arg0_mcea85d1eb46f2573, 1, 7), 0, 16 + Mth.nextInt(arg0_mcea85d1eb46f2573, 3, 8))
      );
      local2_1_mcea85d1eb46f2573.add(
         arg1_mcea85d1eb46f2573.offset(16 + Mth.nextInt(arg0_mcea85d1eb46f2573, 1, 7), 0, Mth.nextInt(arg0_mcea85d1eb46f2573, 1, 7))
      );
      local2_1_mcea85d1eb46f2573.add(
         arg1_mcea85d1eb46f2573.offset(16 + Mth.nextInt(arg0_mcea85d1eb46f2573, 1, 7), 0, -16 + Mth.nextInt(arg0_mcea85d1eb46f2573, 4, 8))
      );
      return local2_1_mcea85d1eb46f2573;
   }

   private static void addPiece(
      StructureTemplateManager arg0_m21301116f67f5677,
      BlockPos arg1_m21301116f67f5677,
      Rotation arg2_m21301116f67f5677,
      StructurePieceAccessor arg3_m21301116f67f5677,
      RandomSource arg4_m21301116f67f5677,
      OceanRuinStructure arg5_m21301116f67f5677,
      boolean arg6_m21301116f67f5677,
      float arg7_m21301116f67f5677
   ) {
      switch (arg5_m21301116f67f5677.biomeTemp) {
         case WARM:
         default:
            ResourceLocation local8_4_m21301116f67f5677 = arg6_m21301116f67f5677
               ? getBigWarmRuin(arg4_m21301116f67f5677)
               : getSmallWarmRuin(arg4_m21301116f67f5677);
            arg3_m21301116f67f5677.addPiece(
               new OceanRuinPieces.OceanRuinPiece(
                  arg0_m21301116f67f5677,
                  local8_4_m21301116f67f5677,
                  arg1_m21301116f67f5677,
                  arg2_m21301116f67f5677,
                  arg7_m21301116f67f5677,
                  arg5_m21301116f67f5677.biomeTemp,
                  arg6_m21301116f67f5677
               )
            );
            break;
         case COLD:
            ResourceLocation[] local9_8_m21301116f67f5677 = arg6_m21301116f67f5677 ? BIG_RUINS_BRICK : RUINS_BRICK;
            ResourceLocation[] local10_11_m21301116f67f5677 = arg6_m21301116f67f5677 ? BIG_RUINS_CRACKED : RUINS_CRACKED;
            ResourceLocation[] local11_14_m21301116f67f5677 = arg6_m21301116f67f5677 ? BIG_RUINS_MOSSY : RUINS_MOSSY;
            int local12_15_m21301116f67f5677 = arg4_m21301116f67f5677.nextInt(local9_8_m21301116f67f5677.length);
            arg3_m21301116f67f5677.addPiece(
               new OceanRuinPieces.OceanRuinPiece(
                  arg0_m21301116f67f5677,
                  local9_8_m21301116f67f5677[local12_15_m21301116f67f5677],
                  arg1_m21301116f67f5677,
                  arg2_m21301116f67f5677,
                  arg7_m21301116f67f5677,
                  arg5_m21301116f67f5677.biomeTemp,
                  arg6_m21301116f67f5677
               )
            );
            arg3_m21301116f67f5677.addPiece(
               new OceanRuinPieces.OceanRuinPiece(
                  arg0_m21301116f67f5677,
                  local10_11_m21301116f67f5677[local12_15_m21301116f67f5677],
                  arg1_m21301116f67f5677,
                  arg2_m21301116f67f5677,
                  0.7F,
                  arg5_m21301116f67f5677.biomeTemp,
                  arg6_m21301116f67f5677
               )
            );
            arg3_m21301116f67f5677.addPiece(
               new OceanRuinPieces.OceanRuinPiece(
                  arg0_m21301116f67f5677,
                  local11_14_m21301116f67f5677[local12_15_m21301116f67f5677],
                  arg1_m21301116f67f5677,
                  arg2_m21301116f67f5677,
                  0.5F,
                  arg5_m21301116f67f5677.biomeTemp,
                  arg6_m21301116f67f5677
               )
            );
      }
   }

   public static class OceanRuinPiece extends TemplateStructurePiece {
      private final OceanRuinStructure.Type biomeType;
      private final float integrity;
      private final boolean isLarge;

      @Override
      protected void handleDataMarker(
         String arg0_mdb68fafcc63823ca,
         BlockPos arg1_mdb68fafcc63823ca,
         ServerLevelAccessor arg2_mdb68fafcc63823ca,
         RandomSource arg3_mdb68fafcc63823ca,
         BoundingBox arg4_mdb68fafcc63823ca
      ) {
         if ("chest".equals(arg0_mdb68fafcc63823ca)) {
            arg2_mdb68fafcc63823ca.setBlock(
               arg1_mdb68fafcc63823ca,
               Blocks.CHEST
                  .defaultBlockState()
                  .setValue(ChestBlock.WATERLOGGED, arg2_mdb68fafcc63823ca.getFluidState(arg1_mdb68fafcc63823ca).is(FluidTags.WATER)),
               2
            );
            BlockEntity local6_1_mdb68fafcc63823ca = arg2_mdb68fafcc63823ca.getBlockEntity(arg1_mdb68fafcc63823ca);
            if (local6_1_mdb68fafcc63823ca instanceof ChestBlockEntity) {
               ((ChestBlockEntity)local6_1_mdb68fafcc63823ca)
                  .setLootTable(
                     this.isLarge ? BuiltInLootTables.UNDERWATER_RUIN_BIG : BuiltInLootTables.UNDERWATER_RUIN_SMALL, arg3_mdb68fafcc63823ca.nextLong()
                  );
            }
         } else if ("drowned".equals(arg0_mdb68fafcc63823ca)) {
            Drowned local6_6_mdb68fafcc63823ca = EntityType.DROWNED.create(arg2_mdb68fafcc63823ca.getLevel(), EntitySpawnReason.STRUCTURE);
            if (local6_6_mdb68fafcc63823ca != null) {
               local6_6_mdb68fafcc63823ca.setPersistenceRequired();
               local6_6_mdb68fafcc63823ca.moveTo(arg1_mdb68fafcc63823ca, 0.0F, 0.0F);
               local6_6_mdb68fafcc63823ca.finalizeSpawn(
                  arg2_mdb68fafcc63823ca, arg2_mdb68fafcc63823ca.getCurrentDifficultyAt(arg1_mdb68fafcc63823ca), EntitySpawnReason.STRUCTURE, null
               );
               arg2_mdb68fafcc63823ca.addFreshEntityWithPassengers(local6_6_mdb68fafcc63823ca);
               if (arg1_mdb68fafcc63823ca.getY() > arg2_mdb68fafcc63823ca.getSeaLevel()) {
                  arg2_mdb68fafcc63823ca.setBlock(arg1_mdb68fafcc63823ca, Blocks.AIR.defaultBlockState(), 2);
               } else {
                  arg2_mdb68fafcc63823ca.setBlock(arg1_mdb68fafcc63823ca, Blocks.WATER.defaultBlockState(), 2);
               }
            }
         }
      }

      private static StructurePlaceSettings makeSettings(
         Rotation arg0_m6450fb2ff04cf988, float arg1_m6450fb2ff04cf988, OceanRuinStructure.Type arg2_m6450fb2ff04cf988
      ) {
         StructureProcessor local3_3_m6450fb2ff04cf988 = arg2_m6450fb2ff04cf988 == OceanRuinStructure.Type.COLD
            ? OceanRuinPieces.COLD_SUSPICIOUS_BLOCK_PROCESSOR
            : OceanRuinPieces.WARM_SUSPICIOUS_BLOCK_PROCESSOR;
         return new StructurePlaceSettings()
            .setRotation(arg0_m6450fb2ff04cf988)
            .setMirror(Mirror.NONE)
            .addProcessor(new BlockRotProcessor(arg1_m6450fb2ff04cf988))
            .addProcessor(BlockIgnoreProcessor.STRUCTURE_AND_AIR)
            .addProcessor(local3_3_m6450fb2ff04cf988);
      }

      private OceanRuinPiece(
         StructureTemplateManager arg0_m10982669f5fa1397,
         CompoundTag arg1_m10982669f5fa1397,
         Rotation arg2_m10982669f5fa1397,
         float arg3_m10982669f5fa1397,
         OceanRuinStructure.Type arg4_m10982669f5fa1397,
         boolean arg5_m10982669f5fa1397
      ) {
         super(
            StructurePieceType.OCEAN_RUIN,
            arg1_m10982669f5fa1397,
            arg0_m10982669f5fa1397,
            arg3_m21446880111f90e7 -> makeSettings(arg2_m10982669f5fa1397, arg3_m10982669f5fa1397, arg4_m10982669f5fa1397)
         );
         this.integrity = arg3_m10982669f5fa1397;
         this.biomeType = arg4_m10982669f5fa1397;
         this.isLarge = arg5_m10982669f5fa1397;
      }

      @Override
      protected void addAdditionalSaveData(StructurePieceSerializationContext arg0_m6c14ba6a1f1f6cca, CompoundTag arg1_m6c14ba6a1f1f6cca) {
         super.addAdditionalSaveData(arg0_m6c14ba6a1f1f6cca, arg1_m6c14ba6a1f1f6cca);
         arg1_m6c14ba6a1f1f6cca.putString("Rot", this.placeSettings.getRotation().name());
         arg1_m6c14ba6a1f1f6cca.putFloat("Integrity", this.integrity);
         arg1_m6c14ba6a1f1f6cca.putString("BiomeType", this.biomeType.toString());
         arg1_m6c14ba6a1f1f6cca.putBoolean("IsLarge", this.isLarge);
      }

      @Override
      public void postProcess(
         WorldGenLevel arg0_m360cc50076a09728,
         StructureManager arg1_m360cc50076a09728,
         ChunkGenerator arg2_m360cc50076a09728,
         RandomSource arg3_m360cc50076a09728,
         BoundingBox arg4_m360cc50076a09728,
         ChunkPos arg5_m360cc50076a09728,
         BlockPos arg6_m360cc50076a09728
      ) {
         int local8_1_m360cc50076a09728 = arg0_m360cc50076a09728.getHeight(
            Heightmap.Types.OCEAN_FLOOR_WG, this.templatePosition.getX(), this.templatePosition.getZ()
         );
         this.templatePosition = new BlockPos(this.templatePosition.getX(), local8_1_m360cc50076a09728, this.templatePosition.getZ());
         BlockPos local9_2_m360cc50076a09728 = StructureTemplate.transform(
               new BlockPos(this.template.getSize().getX() - 1, 0, this.template.getSize().getZ() - 1),
               Mirror.NONE,
               this.placeSettings.getRotation(),
               BlockPos.ZERO
            )
            .offset(this.templatePosition);
         this.templatePosition = new BlockPos(
            this.templatePosition.getX(),
            this.getHeight(this.templatePosition, arg0_m360cc50076a09728, local9_2_m360cc50076a09728),
            this.templatePosition.getZ()
         );
         super.postProcess(
            arg0_m360cc50076a09728,
            arg1_m360cc50076a09728,
            arg2_m360cc50076a09728,
            arg3_m360cc50076a09728,
            arg4_m360cc50076a09728,
            arg5_m360cc50076a09728,
            arg6_m360cc50076a09728
         );
      }

      public static OceanRuinPieces.OceanRuinPiece create(StructureTemplateManager arg0_mc833cdc914e8036f, CompoundTag arg1_mc833cdc914e8036f) {
         Rotation local2_1_mc833cdc914e8036f = Rotation.valueOf(arg1_mc833cdc914e8036f.getString("Rot"));
         float local3_2_mc833cdc914e8036f = arg1_mc833cdc914e8036f.getFloat("Integrity");
         OceanRuinStructure.Type local4_3_mc833cdc914e8036f = OceanRuinStructure.Type.valueOf(arg1_mc833cdc914e8036f.getString("BiomeType"));
         boolean local5_4_mc833cdc914e8036f = arg1_mc833cdc914e8036f.getBoolean("IsLarge");
         return new OceanRuinPieces.OceanRuinPiece(
            arg0_mc833cdc914e8036f,
            arg1_mc833cdc914e8036f,
            local2_1_mc833cdc914e8036f,
            local3_2_mc833cdc914e8036f,
            local4_3_mc833cdc914e8036f,
            local5_4_mc833cdc914e8036f
         );
      }

      private int getHeight(BlockPos arg0_m51d34a53b8cdbbac, BlockGetter arg1_m51d34a53b8cdbbac, BlockPos arg2_m51d34a53b8cdbbac) {
         int local4_1_m51d34a53b8cdbbac = arg0_m51d34a53b8cdbbac.getY();
         int local5_2_m51d34a53b8cdbbac = 512;
         int local6_3_m51d34a53b8cdbbac = local4_1_m51d34a53b8cdbbac - 1;
         int local7_4_m51d34a53b8cdbbac = 0;

         for (BlockPos local9_6_m51d34a53b8cdbbac : BlockPos.betweenClosed(arg0_m51d34a53b8cdbbac, arg2_m51d34a53b8cdbbac)) {
            int local10_7_m51d34a53b8cdbbac = local9_6_m51d34a53b8cdbbac.getX();
            int local11_8_m51d34a53b8cdbbac = local9_6_m51d34a53b8cdbbac.getZ();
            int local12_9_m51d34a53b8cdbbac = arg0_m51d34a53b8cdbbac.getY() - 1;
            BlockPos.MutableBlockPos local13_10_m51d34a53b8cdbbac = new BlockPos.MutableBlockPos(
               local10_7_m51d34a53b8cdbbac, local12_9_m51d34a53b8cdbbac, local11_8_m51d34a53b8cdbbac
            );
            BlockState local14_11_m51d34a53b8cdbbac = arg1_m51d34a53b8cdbbac.getBlockState(local13_10_m51d34a53b8cdbbac);

            for (FluidState local15_12_m51d34a53b8cdbbac = arg1_m51d34a53b8cdbbac.getFluidState(local13_10_m51d34a53b8cdbbac);
               (local14_11_m51d34a53b8cdbbac.isAir() || local15_12_m51d34a53b8cdbbac.is(FluidTags.WATER) || local14_11_m51d34a53b8cdbbac.is(BlockTags.ICE))
                  && local12_9_m51d34a53b8cdbbac > arg1_m51d34a53b8cdbbac.getMinY() + 1;
               local15_12_m51d34a53b8cdbbac = arg1_m51d34a53b8cdbbac.getFluidState(local13_10_m51d34a53b8cdbbac)
            ) {
               local13_10_m51d34a53b8cdbbac.set(local10_7_m51d34a53b8cdbbac, --local12_9_m51d34a53b8cdbbac, local11_8_m51d34a53b8cdbbac);
               local14_11_m51d34a53b8cdbbac = arg1_m51d34a53b8cdbbac.getBlockState(local13_10_m51d34a53b8cdbbac);
            }

            local5_2_m51d34a53b8cdbbac = Math.min(local5_2_m51d34a53b8cdbbac, local12_9_m51d34a53b8cdbbac);
            if (local12_9_m51d34a53b8cdbbac < local6_3_m51d34a53b8cdbbac - 2) {
               local7_4_m51d34a53b8cdbbac++;
            }
         }

         int local8_17_m51d34a53b8cdbbac = Math.abs(arg0_m51d34a53b8cdbbac.getX() - arg2_m51d34a53b8cdbbac.getX());
         if (local6_3_m51d34a53b8cdbbac - local5_2_m51d34a53b8cdbbac > 2 && local7_4_m51d34a53b8cdbbac > local8_17_m51d34a53b8cdbbac - 2) {
            local4_1_m51d34a53b8cdbbac = local5_2_m51d34a53b8cdbbac + 1;
         }

         return local4_1_m51d34a53b8cdbbac;
      }

      public OceanRuinPiece(
         StructureTemplateManager arg0_mf4e3ee9ee598d5d8,
         ResourceLocation arg1_mf4e3ee9ee598d5d8,
         BlockPos arg2_mf4e3ee9ee598d5d8,
         Rotation arg3_mf4e3ee9ee598d5d8,
         float arg4_mf4e3ee9ee598d5d8,
         OceanRuinStructure.Type arg5_mf4e3ee9ee598d5d8,
         boolean arg6_mf4e3ee9ee598d5d8
      ) {
         super(
            StructurePieceType.OCEAN_RUIN,
            0,
            arg0_mf4e3ee9ee598d5d8,
            arg1_mf4e3ee9ee598d5d8,
            arg1_mf4e3ee9ee598d5d8.toString(),
            makeSettings(arg3_mf4e3ee9ee598d5d8, arg4_mf4e3ee9ee598d5d8, arg5_mf4e3ee9ee598d5d8),
            arg2_mf4e3ee9ee598d5d8
         );
         this.integrity = arg4_mf4e3ee9ee598d5d8;
         this.biomeType = arg5_mf4e3ee9ee598d5d8;
         this.isLarge = arg6_mf4e3ee9ee598d5d8;
      }
   }
}
