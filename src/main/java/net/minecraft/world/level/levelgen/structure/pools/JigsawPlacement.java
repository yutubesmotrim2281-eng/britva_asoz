package net.minecraft.world.level.levelgen.structure.pools;

import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.Pools;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.SequencedPriorityIterator;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasLookup;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.apache.commons.lang3.mutable.MutableObject;
import org.slf4j.Logger;

public class JigsawPlacement {
   static final Logger LOGGER = LogUtils.getLogger();
   private static final int UNSET_HEIGHT = Integer.MIN_VALUE;

   private static Optional<BlockPos> getRandomNamedJigsaw(
      StructurePoolElement arg0_m5ca0cda045de929b,
      ResourceLocation arg1_m5ca0cda045de929b,
      BlockPos arg2_m5ca0cda045de929b,
      Rotation arg3_m5ca0cda045de929b,
      StructureTemplateManager arg4_m5ca0cda045de929b,
      WorldgenRandom arg5_m5ca0cda045de929b
   ) {
      for (StructureTemplate.JigsawBlockInfo local7_2_m5ca0cda045de929b : arg0_m5ca0cda045de929b.getShuffledJigsawBlocks(
         arg4_m5ca0cda045de929b, arg2_m5ca0cda045de929b, arg3_m5ca0cda045de929b, arg5_m5ca0cda045de929b
      )) {
         if (arg1_m5ca0cda045de929b.equals(local7_2_m5ca0cda045de929b.name())) {
            return Optional.of(local7_2_m5ca0cda045de929b.info().pos());
         }
      }

      return Optional.empty();
   }

   private static void addPieces(
      RandomState arg0_m3b8cf8cf426f894f,
      int arg1_m3b8cf8cf426f894f,
      boolean arg2_m3b8cf8cf426f894f,
      ChunkGenerator arg3_m3b8cf8cf426f894f,
      StructureTemplateManager arg4_m3b8cf8cf426f894f,
      LevelHeightAccessor arg5_m3b8cf8cf426f894f,
      RandomSource arg6_m3b8cf8cf426f894f,
      Registry<StructureTemplatePool> arg7_m3b8cf8cf426f894f,
      PoolElementStructurePiece arg8_m3b8cf8cf426f894f,
      List<PoolElementStructurePiece> arg9_m3b8cf8cf426f894f,
      VoxelShape arg10_m3b8cf8cf426f894f,
      PoolAliasLookup arg11_m3b8cf8cf426f894f,
      LiquidSettings arg12_m3b8cf8cf426f894f
   ) {
      JigsawPlacement.Placer local13_1_m3b8cf8cf426f894f = new JigsawPlacement.Placer(
         arg7_m3b8cf8cf426f894f, arg1_m3b8cf8cf426f894f, arg3_m3b8cf8cf426f894f, arg4_m3b8cf8cf426f894f, arg9_m3b8cf8cf426f894f, arg6_m3b8cf8cf426f894f
      );
      local13_1_m3b8cf8cf426f894f.tryPlacingChildren(
         arg8_m3b8cf8cf426f894f,
         new MutableObject<>(arg10_m3b8cf8cf426f894f),
         0,
         arg2_m3b8cf8cf426f894f,
         arg5_m3b8cf8cf426f894f,
         arg0_m3b8cf8cf426f894f,
         arg11_m3b8cf8cf426f894f,
         arg12_m3b8cf8cf426f894f
      );

      while (local13_1_m3b8cf8cf426f894f.placing.hasNext()) {
         JigsawPlacement.PieceState local14_3_m3b8cf8cf426f894f = local13_1_m3b8cf8cf426f894f.placing.next();
         local13_1_m3b8cf8cf426f894f.tryPlacingChildren(
            local14_3_m3b8cf8cf426f894f.piece,
            local14_3_m3b8cf8cf426f894f.free,
            local14_3_m3b8cf8cf426f894f.depth,
            arg2_m3b8cf8cf426f894f,
            arg5_m3b8cf8cf426f894f,
            arg0_m3b8cf8cf426f894f,
            arg11_m3b8cf8cf426f894f,
            arg12_m3b8cf8cf426f894f
         );
      }
   }

   public static Optional<Structure.GenerationStub> addPieces(
      Structure.GenerationContext arg0_m78805ee245fb0c83,
      Holder<StructureTemplatePool> arg1_m78805ee245fb0c83,
      Optional<ResourceLocation> arg2_m78805ee245fb0c83,
      int arg3_m78805ee245fb0c83,
      BlockPos arg4_m78805ee245fb0c83,
      boolean arg5_m78805ee245fb0c83,
      Optional<Heightmap.Types> arg6_m78805ee245fb0c83,
      int arg7_m78805ee245fb0c83,
      PoolAliasLookup arg8_m78805ee245fb0c83,
      DimensionPadding arg9_m78805ee245fb0c83,
      LiquidSettings arg10_m78805ee245fb0c83
   ) {
      RegistryAccess local11_1_m78805ee245fb0c83 = arg0_m78805ee245fb0c83.registryAccess();
      ChunkGenerator local12_2_m78805ee245fb0c83 = arg0_m78805ee245fb0c83.chunkGenerator();
      StructureTemplateManager local13_3_m78805ee245fb0c83 = arg0_m78805ee245fb0c83.structureTemplateManager();
      LevelHeightAccessor local14_4_m78805ee245fb0c83 = arg0_m78805ee245fb0c83.heightAccessor();
      WorldgenRandom local15_5_m78805ee245fb0c83 = arg0_m78805ee245fb0c83.random();
      Registry<StructureTemplatePool> local16_6_m78805ee245fb0c83 = local11_1_m78805ee245fb0c83.lookupOrThrow(Registries.TEMPLATE_POOL);
      Rotation local17_7_m78805ee245fb0c83 = Rotation.getRandom(local15_5_m78805ee245fb0c83);
      StructureTemplatePool local18_8_m78805ee245fb0c83 = arg1_m78805ee245fb0c83.unwrapKey()
         .flatMap(
            arg2_m7e0b0051c05a927f -> local16_6_m78805ee245fb0c83.getOptional(
               arg8_m78805ee245fb0c83.lookup((ResourceKey<StructureTemplatePool>)arg2_m7e0b0051c05a927f)
            )
         )
         .orElse(arg1_m78805ee245fb0c83.value());
      StructurePoolElement local19_9_m78805ee245fb0c83 = local18_8_m78805ee245fb0c83.getRandomTemplate(local15_5_m78805ee245fb0c83);
      if (local19_9_m78805ee245fb0c83 == EmptyPoolElement.INSTANCE) {
         return Optional.empty();
      }

      BlockPos local20_14_m78805ee245fb0c83;
      if (arg2_m78805ee245fb0c83.isPresent()) {
         ResourceLocation local21_11_m78805ee245fb0c83 = arg2_m78805ee245fb0c83.get();
         Optional<BlockPos> local22_12_m78805ee245fb0c83 = getRandomNamedJigsaw(
            local19_9_m78805ee245fb0c83,
            local21_11_m78805ee245fb0c83,
            arg4_m78805ee245fb0c83,
            local17_7_m78805ee245fb0c83,
            local13_3_m78805ee245fb0c83,
            local15_5_m78805ee245fb0c83
         );
         if (local22_12_m78805ee245fb0c83.isEmpty()) {
            LOGGER.error(
               "No starting jigsaw {} found in start pool {}",
               local21_11_m78805ee245fb0c83,
               arg1_m78805ee245fb0c83.unwrapKey().map(arg0_mcd9f8c11b8a46f30 -> arg0_mcd9f8c11b8a46f30.location().toString()).orElse("<unregistered>")
            );
            return Optional.empty();
         }

         local20_14_m78805ee245fb0c83 = local22_12_m78805ee245fb0c83.get();
      } else {
         local20_14_m78805ee245fb0c83 = arg4_m78805ee245fb0c83;
      }

      Vec3i local21_17_m78805ee245fb0c83 = local20_14_m78805ee245fb0c83.subtract(arg4_m78805ee245fb0c83);
      BlockPos local22_18_m78805ee245fb0c83 = arg4_m78805ee245fb0c83.subtract(local21_17_m78805ee245fb0c83);
      PoolElementStructurePiece local23_19_m78805ee245fb0c83 = new PoolElementStructurePiece(
         local13_3_m78805ee245fb0c83,
         local19_9_m78805ee245fb0c83,
         local22_18_m78805ee245fb0c83,
         local19_9_m78805ee245fb0c83.getGroundLevelDelta(),
         local17_7_m78805ee245fb0c83,
         local19_9_m78805ee245fb0c83.getBoundingBox(local13_3_m78805ee245fb0c83, local22_18_m78805ee245fb0c83, local17_7_m78805ee245fb0c83),
         arg10_m78805ee245fb0c83
      );
      BoundingBox local24_20_m78805ee245fb0c83 = local23_19_m78805ee245fb0c83.getBoundingBox();
      int local25_21_m78805ee245fb0c83 = (local24_20_m78805ee245fb0c83.maxX() + local24_20_m78805ee245fb0c83.minX()) / 2;
      int local26_22_m78805ee245fb0c83 = (local24_20_m78805ee245fb0c83.maxZ() + local24_20_m78805ee245fb0c83.minZ()) / 2;
      int local27_25_m78805ee245fb0c83 = arg6_m78805ee245fb0c83.isEmpty()
         ? local22_18_m78805ee245fb0c83.getY()
         : arg4_m78805ee245fb0c83.getY()
            + local12_2_m78805ee245fb0c83.getFirstFreeHeight(
               local25_21_m78805ee245fb0c83,
               local26_22_m78805ee245fb0c83,
               arg6_m78805ee245fb0c83.get(),
               local14_4_m78805ee245fb0c83,
               arg0_m78805ee245fb0c83.randomState()
            );
      int local28_26_m78805ee245fb0c83 = local24_20_m78805ee245fb0c83.minY() + local23_19_m78805ee245fb0c83.getGroundLevelDelta();
      local23_19_m78805ee245fb0c83.move(0, local27_25_m78805ee245fb0c83 - local28_26_m78805ee245fb0c83, 0);
      if (isStartTooCloseToWorldHeightLimits(local14_4_m78805ee245fb0c83, arg9_m78805ee245fb0c83, local23_19_m78805ee245fb0c83.getBoundingBox())) {
         LOGGER.debug(
            "Center piece {} with bounding box {} does not fit dimension padding {}",
            local19_9_m78805ee245fb0c83,
            local23_19_m78805ee245fb0c83.getBoundingBox(),
            arg9_m78805ee245fb0c83
         );
         return Optional.empty();
      } else {
         int local29_28_m78805ee245fb0c83 = local27_25_m78805ee245fb0c83 + local21_17_m78805ee245fb0c83.getY();
         return Optional.of(
            new Structure.GenerationStub(
               new BlockPos(local25_21_m78805ee245fb0c83, local29_28_m78805ee245fb0c83, local26_22_m78805ee245fb0c83),
               arg17_m06d310ec3120938a -> {
                  List<PoolElementStructurePiece> local18_1_m06d310ec3120938a = Lists.newArrayList();
                  local18_1_m06d310ec3120938a.add(local23_19_m78805ee245fb0c83);
                  if (arg3_m78805ee245fb0c83 > 0) {
                     AABB local19_2_m06d310ec3120938a = new AABB(
                        local25_21_m78805ee245fb0c83 - arg7_m78805ee245fb0c83,
                        Math.max(local29_28_m78805ee245fb0c83 - arg7_m78805ee245fb0c83, local14_4_m78805ee245fb0c83.getMinY() + arg9_m78805ee245fb0c83.bottom()),
                        local26_22_m78805ee245fb0c83 - arg7_m78805ee245fb0c83,
                        local25_21_m78805ee245fb0c83 + arg7_m78805ee245fb0c83 + 1,
                        Math.min(
                           local29_28_m78805ee245fb0c83 + arg7_m78805ee245fb0c83 + 1, local14_4_m78805ee245fb0c83.getMaxY() + 1 - arg9_m78805ee245fb0c83.top()
                        ),
                        local26_22_m78805ee245fb0c83 + arg7_m78805ee245fb0c83 + 1
                     );
                     VoxelShape local20_3_m06d310ec3120938a = Shapes.join(
                        Shapes.create(local19_2_m06d310ec3120938a), Shapes.create(AABB.of(local24_20_m78805ee245fb0c83)), BooleanOp.ONLY_FIRST
                     );
                     addPieces(
                        arg0_m78805ee245fb0c83.randomState(),
                        arg3_m78805ee245fb0c83,
                        arg5_m78805ee245fb0c83,
                        local12_2_m78805ee245fb0c83,
                        local13_3_m78805ee245fb0c83,
                        local14_4_m78805ee245fb0c83,
                        local15_5_m78805ee245fb0c83,
                        local16_6_m78805ee245fb0c83,
                        local23_19_m78805ee245fb0c83,
                        local18_1_m06d310ec3120938a,
                        local20_3_m06d310ec3120938a,
                        arg8_m78805ee245fb0c83,
                        arg10_m78805ee245fb0c83
                     );
                     local18_1_m06d310ec3120938a.forEach(arg17_m06d310ec3120938a::addPiece);
                  }
               }
            )
         );
      }
   }

   private static boolean isStartTooCloseToWorldHeightLimits(
      LevelHeightAccessor arg0_m72a4a518a255d335, DimensionPadding arg1_m72a4a518a255d335, BoundingBox arg2_m72a4a518a255d335
   ) {
      if (arg1_m72a4a518a255d335 == DimensionPadding.ZERO) {
         return false;
      }

      int local3_2_m72a4a518a255d335 = arg0_m72a4a518a255d335.getMinY() + arg1_m72a4a518a255d335.bottom();
      int local4_3_m72a4a518a255d335 = arg0_m72a4a518a255d335.getMaxY() - arg1_m72a4a518a255d335.top();
      return arg2_m72a4a518a255d335.minY() < local3_2_m72a4a518a255d335 || arg2_m72a4a518a255d335.maxY() > local4_3_m72a4a518a255d335;
   }

   public static boolean generateJigsaw(
      ServerLevel arg0_m0e05efe56d59cfa8,
      Holder<StructureTemplatePool> arg1_m0e05efe56d59cfa8,
      ResourceLocation arg2_m0e05efe56d59cfa8,
      int arg3_m0e05efe56d59cfa8,
      BlockPos arg4_m0e05efe56d59cfa8,
      boolean arg5_m0e05efe56d59cfa8
   ) {
      ChunkGenerator local6_1_m0e05efe56d59cfa8 = arg0_m0e05efe56d59cfa8.getChunkSource().getGenerator();
      StructureTemplateManager local7_2_m0e05efe56d59cfa8 = arg0_m0e05efe56d59cfa8.getStructureManager();
      StructureManager local8_3_m0e05efe56d59cfa8 = arg0_m0e05efe56d59cfa8.structureManager();
      RandomSource local9_4_m0e05efe56d59cfa8 = arg0_m0e05efe56d59cfa8.getRandom();
      Structure.GenerationContext local10_5_m0e05efe56d59cfa8 = new Structure.GenerationContext(
         arg0_m0e05efe56d59cfa8.registryAccess(),
         local6_1_m0e05efe56d59cfa8,
         local6_1_m0e05efe56d59cfa8.getBiomeSource(),
         arg0_m0e05efe56d59cfa8.getChunkSource().randomState(),
         local7_2_m0e05efe56d59cfa8,
         arg0_m0e05efe56d59cfa8.getSeed(),
         new ChunkPos(arg4_m0e05efe56d59cfa8),
         arg0_m0e05efe56d59cfa8,
         arg0_m8648484b4cad96c8 -> true
      );
      Optional<Structure.GenerationStub> local11_6_m0e05efe56d59cfa8 = addPieces(
         local10_5_m0e05efe56d59cfa8,
         arg1_m0e05efe56d59cfa8,
         Optional.of(arg2_m0e05efe56d59cfa8),
         arg3_m0e05efe56d59cfa8,
         arg4_m0e05efe56d59cfa8,
         false,
         Optional.empty(),
         128,
         PoolAliasLookup.EMPTY,
         JigsawStructure.DEFAULT_DIMENSION_PADDING,
         JigsawStructure.DEFAULT_LIQUID_SETTINGS
      );
      if (local11_6_m0e05efe56d59cfa8.isPresent()) {
         StructurePiecesBuilder local12_7_m0e05efe56d59cfa8 = local11_6_m0e05efe56d59cfa8.get().getPiecesBuilder();

         for (StructurePiece local14_9_m0e05efe56d59cfa8 : local12_7_m0e05efe56d59cfa8.build().pieces()) {
            if (local14_9_m0e05efe56d59cfa8 instanceof PoolElementStructurePiece local15_10_m0e05efe56d59cfa8) {
               local15_10_m0e05efe56d59cfa8.place(
                  arg0_m0e05efe56d59cfa8,
                  local8_3_m0e05efe56d59cfa8,
                  local6_1_m0e05efe56d59cfa8,
                  local9_4_m0e05efe56d59cfa8,
                  BoundingBox.infinite(),
                  arg4_m0e05efe56d59cfa8,
                  arg5_m0e05efe56d59cfa8
               );
            }
         }

         return true;
      } else {
         return false;
      }
   }

   record PieceState(PoolElementStructurePiece piece, MutableObject<VoxelShape> free, int depth) {
   }

   static final class Placer {
      private final Registry<StructureTemplatePool> pools;
      private final int maxDepth;
      private final ChunkGenerator chunkGenerator;
      private final StructureTemplateManager structureTemplateManager;
      private final List<? super PoolElementStructurePiece> pieces;
      private final RandomSource random;
      final SequencedPriorityIterator<JigsawPlacement.PieceState> placing = new SequencedPriorityIterator<>();

      private static ResourceKey<StructureTemplatePool> readPoolKey(
         StructureTemplate.JigsawBlockInfo arg0_mafa7d4f3c90bf493, PoolAliasLookup arg1_mafa7d4f3c90bf493
      ) {
         return arg1_mafa7d4f3c90bf493.lookup(Pools.createKey(arg0_mafa7d4f3c90bf493.pool()));
      }

      Placer(
         Registry<StructureTemplatePool> arg0_m4a88cad27c97e8a9,
         int arg1_m4a88cad27c97e8a9,
         ChunkGenerator arg2_m4a88cad27c97e8a9,
         StructureTemplateManager arg3_m4a88cad27c97e8a9,
         List<? super PoolElementStructurePiece> arg4_m4a88cad27c97e8a9,
         RandomSource arg5_m4a88cad27c97e8a9
      ) {
         this.pools = arg0_m4a88cad27c97e8a9;
         this.maxDepth = arg1_m4a88cad27c97e8a9;
         this.chunkGenerator = arg2_m4a88cad27c97e8a9;
         this.structureTemplateManager = arg3_m4a88cad27c97e8a9;
         this.pieces = arg4_m4a88cad27c97e8a9;
         this.random = arg5_m4a88cad27c97e8a9;
      }

      void tryPlacingChildren(
         PoolElementStructurePiece arg0_ma3a55e5ce42b99d7,
         MutableObject<VoxelShape> arg1_ma3a55e5ce42b99d7,
         int arg2_ma3a55e5ce42b99d7,
         boolean arg3_ma3a55e5ce42b99d7,
         LevelHeightAccessor arg4_ma3a55e5ce42b99d7,
         RandomState arg5_ma3a55e5ce42b99d7,
         PoolAliasLookup arg6_ma3a55e5ce42b99d7,
         LiquidSettings arg7_ma3a55e5ce42b99d7
      ) {
         StructurePoolElement local9_1_ma3a55e5ce42b99d7 = arg0_ma3a55e5ce42b99d7.getElement();
         BlockPos local10_2_ma3a55e5ce42b99d7 = arg0_ma3a55e5ce42b99d7.getPosition();
         Rotation local11_3_ma3a55e5ce42b99d7 = arg0_ma3a55e5ce42b99d7.getRotation();
         StructureTemplatePool.Projection local12_4_ma3a55e5ce42b99d7 = local9_1_ma3a55e5ce42b99d7.getProjection();
         boolean local13_7_ma3a55e5ce42b99d7 = local12_4_ma3a55e5ce42b99d7 == StructureTemplatePool.Projection.RIGID;
         MutableObject<VoxelShape> local14_8_ma3a55e5ce42b99d7 = new MutableObject<>();
         BoundingBox local15_9_ma3a55e5ce42b99d7 = arg0_ma3a55e5ce42b99d7.getBoundingBox();
         int local16_10_ma3a55e5ce42b99d7 = local15_9_ma3a55e5ce42b99d7.minY();

         label128:
         for (StructureTemplate.JigsawBlockInfo local18_12_ma3a55e5ce42b99d7 : local9_1_ma3a55e5ce42b99d7.getShuffledJigsawBlocks(
            this.structureTemplateManager, local10_2_ma3a55e5ce42b99d7, local11_3_ma3a55e5ce42b99d7, this.random
         )) {
            StructureTemplate.StructureBlockInfo local19_13_ma3a55e5ce42b99d7 = local18_12_ma3a55e5ce42b99d7.info();
            Direction local20_14_ma3a55e5ce42b99d7 = JigsawBlock.getFrontFacing(local19_13_ma3a55e5ce42b99d7.state());
            BlockPos local21_15_ma3a55e5ce42b99d7 = local19_13_ma3a55e5ce42b99d7.pos();
            BlockPos local22_16_ma3a55e5ce42b99d7 = local21_15_ma3a55e5ce42b99d7.relative(local20_14_ma3a55e5ce42b99d7);
            int local23_17_ma3a55e5ce42b99d7 = local21_15_ma3a55e5ce42b99d7.getY() - local16_10_ma3a55e5ce42b99d7;
            int local24_18_ma3a55e5ce42b99d7 = Integer.MIN_VALUE;
            ResourceKey<StructureTemplatePool> local25_19_ma3a55e5ce42b99d7 = readPoolKey(local18_12_ma3a55e5ce42b99d7, arg6_ma3a55e5ce42b99d7);
            Optional<? extends Holder<StructureTemplatePool>> local26_20_ma3a55e5ce42b99d7 = this.pools.get(local25_19_ma3a55e5ce42b99d7);
            if (local26_20_ma3a55e5ce42b99d7.isEmpty()) {
               JigsawPlacement.LOGGER.warn("Empty or non-existent pool: {}", local25_19_ma3a55e5ce42b99d7.location());
            } else {
               Holder<StructureTemplatePool> local27_22_ma3a55e5ce42b99d7 = (Holder<StructureTemplatePool>)local26_20_ma3a55e5ce42b99d7.get();
               if (local27_22_ma3a55e5ce42b99d7.value().size() == 0 && !local27_22_ma3a55e5ce42b99d7.is(Pools.EMPTY)) {
                  JigsawPlacement.LOGGER.warn("Empty or non-existent pool: {}", local25_19_ma3a55e5ce42b99d7.location());
               } else {
                  Holder<StructureTemplatePool> local28_24_ma3a55e5ce42b99d7 = local27_22_ma3a55e5ce42b99d7.value().getFallback();
                  if (local28_24_ma3a55e5ce42b99d7.value().size() == 0 && !local28_24_ma3a55e5ce42b99d7.is(Pools.EMPTY)) {
                     JigsawPlacement.LOGGER
                        .warn(
                           "Empty or non-existent fallback pool: {}",
                           local28_24_ma3a55e5ce42b99d7.unwrapKey()
                              .map(arg0_m2102bce7846c450e -> arg0_m2102bce7846c450e.location().toString())
                              .orElse("<unregistered>")
                        );
                  } else {
                     boolean local29_26_ma3a55e5ce42b99d7 = local15_9_ma3a55e5ce42b99d7.isInside(local22_16_ma3a55e5ce42b99d7);
                     MutableObject<VoxelShape> local30_27_ma3a55e5ce42b99d7;
                     if (local29_26_ma3a55e5ce42b99d7) {
                        local30_27_ma3a55e5ce42b99d7 = local14_8_ma3a55e5ce42b99d7;
                        if (local14_8_ma3a55e5ce42b99d7.getValue() == null) {
                           local14_8_ma3a55e5ce42b99d7.setValue(Shapes.create(AABB.of(local15_9_ma3a55e5ce42b99d7)));
                        }
                     } else {
                        local30_27_ma3a55e5ce42b99d7 = arg1_ma3a55e5ce42b99d7;
                     }

                     List<StructurePoolElement> local31_30_ma3a55e5ce42b99d7 = Lists.newArrayList();
                     if (arg2_ma3a55e5ce42b99d7 != this.maxDepth) {
                        local31_30_ma3a55e5ce42b99d7.addAll(local27_22_ma3a55e5ce42b99d7.value().getShuffledTemplates(this.random));
                     }

                     local31_30_ma3a55e5ce42b99d7.addAll(local28_24_ma3a55e5ce42b99d7.value().getShuffledTemplates(this.random));
                     int local32_32_ma3a55e5ce42b99d7 = local18_12_ma3a55e5ce42b99d7.placementPriority();

                     for (StructurePoolElement local34_34_ma3a55e5ce42b99d7 : local31_30_ma3a55e5ce42b99d7) {
                        if (local34_34_ma3a55e5ce42b99d7 == EmptyPoolElement.INSTANCE) {
                           break;
                        }

                        for (Rotation local36_37_ma3a55e5ce42b99d7 : Rotation.getShuffled(this.random)) {
                           List<StructureTemplate.JigsawBlockInfo> local37_38_ma3a55e5ce42b99d7 = local34_34_ma3a55e5ce42b99d7.getShuffledJigsawBlocks(
                              this.structureTemplateManager, BlockPos.ZERO, local36_37_ma3a55e5ce42b99d7, this.random
                           );
                           BoundingBox local38_39_ma3a55e5ce42b99d7 = local34_34_ma3a55e5ce42b99d7.getBoundingBox(
                              this.structureTemplateManager, BlockPos.ZERO, local36_37_ma3a55e5ce42b99d7
                           );
                           int local39_40_ma3a55e5ce42b99d7;
                           if (arg3_ma3a55e5ce42b99d7 && local38_39_ma3a55e5ce42b99d7.getYSpan() <= 16) {
                              local39_40_ma3a55e5ce42b99d7 = local37_38_ma3a55e5ce42b99d7.stream()
                                 .mapToInt(
                                    arg2_m9aab25a31ae009e6 -> {
                                       StructureTemplate.StructureBlockInfo local4_1_m9aab25a31ae009e6 = arg2_m9aab25a31ae009e6.info();
                                       if (!local38_39_ma3a55e5ce42b99d7.isInside(
                                          local4_1_m9aab25a31ae009e6.pos().relative(JigsawBlock.getFrontFacing(local4_1_m9aab25a31ae009e6.state()))
                                       )) {
                                          return 0;
                                       }

                                       ResourceKey<StructureTemplatePool> local5_3_m9aab25a31ae009e6 = readPoolKey(
                                          arg2_m9aab25a31ae009e6, arg6_ma3a55e5ce42b99d7
                                       );
                                       Optional<? extends Holder<StructureTemplatePool>> local6_4_m9aab25a31ae009e6 = this.pools
                                          .get(local5_3_m9aab25a31ae009e6);
                                       Optional<Holder<StructureTemplatePool>> local7_5_m9aab25a31ae009e6 = local6_4_m9aab25a31ae009e6.map(
                                          arg0_mc41df4bab418c3ca -> arg0_mc41df4bab418c3ca.value().getFallback()
                                       );
                                       int local8_6_m9aab25a31ae009e6 = local6_4_m9aab25a31ae009e6.<Integer>map(
                                             arg0_m6c0bc2fe66cbf8ff -> arg0_m6c0bc2fe66cbf8ff.value().getMaxSize(this.structureTemplateManager)
                                          )
                                          .orElse(0);
                                       int local9_7_m9aab25a31ae009e6 = local7_5_m9aab25a31ae009e6.<Integer>map(
                                             arg0_m30e6ab66477f4815 -> arg0_m30e6ab66477f4815.value().getMaxSize(this.structureTemplateManager)
                                          )
                                          .orElse(0);
                                       return Math.max(local8_6_m9aab25a31ae009e6, local9_7_m9aab25a31ae009e6);
                                    }
                                 )
                                 .max()
                                 .orElse(0);
                           } else {
                              local39_40_ma3a55e5ce42b99d7 = 0;
                           }

                           for (StructureTemplate.JigsawBlockInfo local41_44_ma3a55e5ce42b99d7 : local37_38_ma3a55e5ce42b99d7) {
                              if (JigsawBlock.canAttach(local18_12_ma3a55e5ce42b99d7, local41_44_ma3a55e5ce42b99d7)) {
                                 BlockPos local42_45_ma3a55e5ce42b99d7 = local41_44_ma3a55e5ce42b99d7.info().pos();
                                 BlockPos local43_46_ma3a55e5ce42b99d7 = local22_16_ma3a55e5ce42b99d7.subtract(local42_45_ma3a55e5ce42b99d7);
                                 BoundingBox local44_47_ma3a55e5ce42b99d7 = local34_34_ma3a55e5ce42b99d7.getBoundingBox(
                                    this.structureTemplateManager, local43_46_ma3a55e5ce42b99d7, local36_37_ma3a55e5ce42b99d7
                                 );
                                 int local45_48_ma3a55e5ce42b99d7 = local44_47_ma3a55e5ce42b99d7.minY();
                                 StructureTemplatePool.Projection local46_49_ma3a55e5ce42b99d7 = local34_34_ma3a55e5ce42b99d7.getProjection();
                                 boolean local47_52_ma3a55e5ce42b99d7 = local46_49_ma3a55e5ce42b99d7 == StructureTemplatePool.Projection.RIGID;
                                 int local48_53_ma3a55e5ce42b99d7 = local42_45_ma3a55e5ce42b99d7.getY();
                                 int local49_54_ma3a55e5ce42b99d7 = local23_17_ma3a55e5ce42b99d7
                                    - local48_53_ma3a55e5ce42b99d7
                                    + JigsawBlock.getFrontFacing(local19_13_ma3a55e5ce42b99d7.state()).getStepY();
                                 int local50_55_ma3a55e5ce42b99d7;
                                 if (local13_7_ma3a55e5ce42b99d7 && local47_52_ma3a55e5ce42b99d7) {
                                    local50_55_ma3a55e5ce42b99d7 = local16_10_ma3a55e5ce42b99d7 + local49_54_ma3a55e5ce42b99d7;
                                 } else {
                                    if (local24_18_ma3a55e5ce42b99d7 == Integer.MIN_VALUE) {
                                       local24_18_ma3a55e5ce42b99d7 = this.chunkGenerator
                                          .getFirstFreeHeight(
                                             local21_15_ma3a55e5ce42b99d7.getX(),
                                             local21_15_ma3a55e5ce42b99d7.getZ(),
                                             Heightmap.Types.WORLD_SURFACE_WG,
                                             arg4_ma3a55e5ce42b99d7,
                                             arg5_ma3a55e5ce42b99d7
                                          );
                                    }

                                    local50_55_ma3a55e5ce42b99d7 = local24_18_ma3a55e5ce42b99d7 - local48_53_ma3a55e5ce42b99d7;
                                 }

                                 int local51_59_ma3a55e5ce42b99d7 = local50_55_ma3a55e5ce42b99d7 - local45_48_ma3a55e5ce42b99d7;
                                 BoundingBox local52_60_ma3a55e5ce42b99d7 = local44_47_ma3a55e5ce42b99d7.moved(0, local51_59_ma3a55e5ce42b99d7, 0);
                                 BlockPos local53_61_ma3a55e5ce42b99d7 = local43_46_ma3a55e5ce42b99d7.offset(0, local51_59_ma3a55e5ce42b99d7, 0);
                                 if (local39_40_ma3a55e5ce42b99d7 > 0) {
                                    int local54_62_ma3a55e5ce42b99d7 = Math.max(
                                       local39_40_ma3a55e5ce42b99d7 + 1, local52_60_ma3a55e5ce42b99d7.maxY() - local52_60_ma3a55e5ce42b99d7.minY()
                                    );
                                    local52_60_ma3a55e5ce42b99d7.encapsulate(
                                       new BlockPos(
                                          local52_60_ma3a55e5ce42b99d7.minX(),
                                          local52_60_ma3a55e5ce42b99d7.minY() + local54_62_ma3a55e5ce42b99d7,
                                          local52_60_ma3a55e5ce42b99d7.minZ()
                                       )
                                    );
                                 }

                                 if (!Shapes.joinIsNotEmpty(
                                    local30_27_ma3a55e5ce42b99d7.getValue(),
                                    Shapes.create(AABB.of(local52_60_ma3a55e5ce42b99d7).deflate(0.25)),
                                    BooleanOp.ONLY_SECOND
                                 )) {
                                    local30_27_ma3a55e5ce42b99d7.setValue(
                                       Shapes.joinUnoptimized(
                                          local30_27_ma3a55e5ce42b99d7.getValue(), Shapes.create(AABB.of(local52_60_ma3a55e5ce42b99d7)), BooleanOp.ONLY_FIRST
                                       )
                                    );
                                    int local54_64_ma3a55e5ce42b99d7 = arg0_ma3a55e5ce42b99d7.getGroundLevelDelta();
                                    int local55_65_ma3a55e5ce42b99d7;
                                    if (local47_52_ma3a55e5ce42b99d7) {
                                       local55_65_ma3a55e5ce42b99d7 = local54_64_ma3a55e5ce42b99d7 - local49_54_ma3a55e5ce42b99d7;
                                    } else {
                                       local55_65_ma3a55e5ce42b99d7 = local34_34_ma3a55e5ce42b99d7.getGroundLevelDelta();
                                    }

                                    PoolElementStructurePiece local56_68_ma3a55e5ce42b99d7 = new PoolElementStructurePiece(
                                       this.structureTemplateManager,
                                       local34_34_ma3a55e5ce42b99d7,
                                       local53_61_ma3a55e5ce42b99d7,
                                       local55_65_ma3a55e5ce42b99d7,
                                       local36_37_ma3a55e5ce42b99d7,
                                       local52_60_ma3a55e5ce42b99d7,
                                       arg7_ma3a55e5ce42b99d7
                                    );
                                    int local57_69_ma3a55e5ce42b99d7;
                                    if (local13_7_ma3a55e5ce42b99d7) {
                                       local57_69_ma3a55e5ce42b99d7 = local16_10_ma3a55e5ce42b99d7 + local23_17_ma3a55e5ce42b99d7;
                                    } else if (local47_52_ma3a55e5ce42b99d7) {
                                       local57_69_ma3a55e5ce42b99d7 = local50_55_ma3a55e5ce42b99d7 + local48_53_ma3a55e5ce42b99d7;
                                    } else {
                                       if (local24_18_ma3a55e5ce42b99d7 == Integer.MIN_VALUE) {
                                          local24_18_ma3a55e5ce42b99d7 = this.chunkGenerator
                                             .getFirstFreeHeight(
                                                local21_15_ma3a55e5ce42b99d7.getX(),
                                                local21_15_ma3a55e5ce42b99d7.getZ(),
                                                Heightmap.Types.WORLD_SURFACE_WG,
                                                arg4_ma3a55e5ce42b99d7,
                                                arg5_ma3a55e5ce42b99d7
                                             );
                                       }

                                       local57_69_ma3a55e5ce42b99d7 = local24_18_ma3a55e5ce42b99d7 + local49_54_ma3a55e5ce42b99d7 / 2;
                                    }

                                    arg0_ma3a55e5ce42b99d7.addJunction(
                                       new JigsawJunction(
                                          local22_16_ma3a55e5ce42b99d7.getX(),
                                          local57_69_ma3a55e5ce42b99d7 - local23_17_ma3a55e5ce42b99d7 + local54_64_ma3a55e5ce42b99d7,
                                          local22_16_ma3a55e5ce42b99d7.getZ(),
                                          local49_54_ma3a55e5ce42b99d7,
                                          local46_49_ma3a55e5ce42b99d7
                                       )
                                    );
                                    local56_68_ma3a55e5ce42b99d7.addJunction(
                                       new JigsawJunction(
                                          local21_15_ma3a55e5ce42b99d7.getX(),
                                          local57_69_ma3a55e5ce42b99d7 - local48_53_ma3a55e5ce42b99d7 + local55_65_ma3a55e5ce42b99d7,
                                          local21_15_ma3a55e5ce42b99d7.getZ(),
                                          -local49_54_ma3a55e5ce42b99d7,
                                          local12_4_ma3a55e5ce42b99d7
                                       )
                                    );
                                    this.pieces.add(local56_68_ma3a55e5ce42b99d7);
                                    if (arg2_ma3a55e5ce42b99d7 + 1 <= this.maxDepth) {
                                       JigsawPlacement.PieceState local58_75_ma3a55e5ce42b99d7 = new JigsawPlacement.PieceState(
                                          local56_68_ma3a55e5ce42b99d7, local30_27_ma3a55e5ce42b99d7, arg2_ma3a55e5ce42b99d7 + 1
                                       );
                                       this.placing.add(local58_75_ma3a55e5ce42b99d7, local32_32_ma3a55e5ce42b99d7);
                                    }
                                    continue label128;
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
