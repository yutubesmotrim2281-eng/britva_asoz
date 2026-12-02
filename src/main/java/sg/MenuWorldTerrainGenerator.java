package sg;

import java.util.EnumSet;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

final class MenuWorldTerrainGenerator {
   private static final int еЯ = 62;
   private static final int еO = 48;
   private static final int еф = -40;
   private static final long йц = 11200L;
   private static final long йа = 7093848277458182510L;
   private static final SimplexNoise baseNoise = new SimplexNoise(RandomSource.create(sg.MenuWorldTerrainGenerator.BASE_NOISE_SEED));
   private static final SimplexNoise detailNoise = new SimplexNoise(RandomSource.create(sg.MenuWorldTerrainGenerator.DETAIL_NOISE_SEED));
   private static final SimplexNoise ridgeNoise = new SimplexNoise(RandomSource.create(sg.MenuWorldTerrainGenerator.RIDGE_NOISE_SEED));
   private static final SimplexNoise surfaceNoise = new SimplexNoise(RandomSource.create(sg.MenuWorldTerrainGenerator.SURFACE_NOISE_SEED));
   private static final BlockState STONE = Blocks.STONE.defaultBlockState();
   private static final BlockState DIRT = Blocks.DIRT.defaultBlockState();
   private static final BlockState GRASS = Blocks.GRASS_BLOCK.defaultBlockState();
   private static final BlockState SAND = Blocks.SAND.defaultBlockState();
   private static final BlockState GRAVEL = Blocks.GRAVEL.defaultBlockState();
   private static final BlockState SNOWY_GRASS = Blocks.GRASS_BLOCK.defaultBlockState().setValue(BlockStateProperties.SNOWY, true);
   private static final BlockState WATER = Blocks.WATER.defaultBlockState();
   private static final BlockState DIRT_PATH = Blocks.DIRT_PATH.defaultBlockState();
   private static final BlockState MOIST_FARMLAND = Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, 7);
   private static final BlockState MATURE_WHEAT = Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 7);
   private static final BlockState SHORT_GRASS = Blocks.SHORT_GRASS.defaultBlockState();
   private static final BlockState TALL_GRASS_LOWER = Blocks.TALL_GRASS.defaultBlockState();
   private static final BlockState TALL_GRASS_UPPER = Blocks.TALL_GRASS.defaultBlockState().setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER);
   private static final BlockState OAK_LOG = Blocks.OAK_LOG.defaultBlockState();
   private static final BlockState BIRCH_LOG = Blocks.BIRCH_LOG.defaultBlockState();
   private static final BlockState OAK_LEAVES = Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
   private static final BlockState BIRCH_LEAVES = Blocks.BIRCH_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
   private static final BlockState[] FLOWERS = new BlockState[]{
      Blocks.DANDELION.defaultBlockState(),
      Blocks.POPPY.defaultBlockState(),
      Blocks.CORNFLOWER.defaultBlockState(),
      Blocks.OXEYE_DAISY.defaultBlockState(),
      Blocks.AZURE_BLUET.defaultBlockState()
   };
   private static final double CAMERA_X = 0.5;
   private static final double CAMERA_Z = -39.5;
   private static final float CAMERA_PITCH_DEGREES = 4.0F;
   private static final long SCENE_TIME_TICKS = 11200L;
   private static final double BASE_NOISE_X_SCALE = 96.0;
   private static final double BASE_NOISE_Z_SCALE = 96.0;
   private static final double BASE_NOISE_AMPLITUDE = 4.0;
   private static final double DETAIL_NOISE_X_SCALE = 24.0;
   private static final double DETAIL_NOISE_Z_SCALE = 24.0;
   private static final double DETAIL_NOISE_AMPLITUDE = 1.2;
   private static final double Z_BLEND_START = 40.0;
   private static final double Z_BLEND_END = 110.0;
   private static final double Z_BOUNDARY_NOISE_SCALE = 48.0;
   private static final double Z_BOUNDARY_NOISE_OFFSET = 3.7;
   private static final double Z_BOUNDARY_NOISE_AMPLITUDE = 18.0;
   private static final double SIDE_BLEND_START = 50.0;
   private static final double SIDE_BLEND_END = 120.0;
   private static final double SIDE_BOUNDARY_NOISE_SCALE = 40.0;
   private static final double SIDE_BOUNDARY_NOISE_OFFSET = 9.1;
   private static final double SIDE_BOUNDARY_NOISE_AMPLITUDE = 16.0;
   private static final double SIDE_BLEND_STRENGTH = 0.75;
   private static final double RIDGE_NOISE_X_SCALE = 64.0;
   private static final double RIDGE_NOISE_Z_SCALE = 64.0;
   private static final double MOUNTAIN_BASE_RISE = 24.0;
   private static final double MOUNTAIN_RIDGE_RISE = 62.0;
   private static final double DEPRESSION_BLEND_START = 0.55;
   private static final double DEPRESSION_BLEND_END = 0.8;
   private static final double DEPRESSION_NOISE_X_SCALE = 55.0;
   private static final double DEPRESSION_NOISE_X_OFFSET = 11.0;
   private static final double DEPRESSION_NOISE_Z_SCALE = 55.0;
   private static final double DEPRESSION_NOISE_Z_OFFSET = 4.0;
   private static final double DEPRESSION_DEPTH = 9.0;
   private static final double BASE_HEIGHT = 66.0;
   private static final double PATH_BEND_AMPLITUDE = 5.0;
   private static final double PATH_BEND_SCALE = 23.0;
   private static final double FIELD_NOISE_X_SCALE = 28.0;
   private static final double FIELD_NOISE_Z_SCALE = 28.0;
   private static final double FIELD_NOISE_THRESHOLD = -0.45;
   private static final long VEGETATION_SELECTION_MASK = 1023L;
   private static final long TREE_RANDOM_SEED = 7093848277458182510L;
   private static final double SMOOTHSTEP_BASE_FACTOR = 3.0;
   private static final double SMOOTHSTEP_LINEAR_FACTOR = 2.0;
   private static final long BASE_NOISE_SEED = 7093848277458182510L;
   private static final long DETAIL_NOISE_SEED = 7093848277458182511L;
   private static final long RIDGE_NOISE_SEED = 7093848277458182512L;
   private static final long SURFACE_NOISE_SEED = 7093848277458182513L;

   private static void fillColumn(
      LevelChunk chunk, int worldX, int worldZ, int surfaceY, int slope
   ) {
      sg.MenuWorldTerrainGenerator.Surface surface = surfaceAt(worldX, worldZ, surfaceY, slope);

      BlockState soil = switch (surface) {
         case SAND -> SAND;
         case STONE, SNOW -> STONE;
         default -> DIRT;
      };

      for (int stoneY = 48; stoneY < surfaceY - 3; stoneY++) {
         setBlock(chunk, worldX, stoneY, worldZ, STONE, false);
      }

      for (int soilY = Math.max(48, surfaceY - 3);
         soilY < surfaceY;
         soilY++
      ) {
         setBlock(chunk, worldX, soilY, worldZ, soil, false);
      }

      switch (surface) {
         case GRASS:
            setBlock(chunk, worldX, surfaceY, worldZ, GRASS, false);
            decorateGrass(chunk, worldX, worldZ, surfaceY);
            break;
         case FIELD:
            setBlock(chunk, worldX, surfaceY, worldZ, MOIST_FARMLAND, false);
            setBlock(chunk, worldX, surfaceY + 1, worldZ, MATURE_WHEAT, false);
            break;
         case CHANNEL:
            setBlock(chunk, worldX, surfaceY, worldZ, WATER, false);
            break;
         case PATH:
            setBlock(chunk, worldX, surfaceY, worldZ, DIRT_PATH, false);
            break;
         case SAND:
            setBlock(chunk, worldX, surfaceY, worldZ, SAND, false);
            break;
         case STONE:
            setBlock(chunk, worldX, surfaceY, worldZ, STONE, false);
            break;
         case SNOW:
            setBlock(chunk, worldX, surfaceY, worldZ, SNOWY_GRASS, false);
            break;
         case SEABED:
            setBlock(chunk, worldX, surfaceY, worldZ, surfaceY >= 60 ? SAND : GRAVEL, false);

            for (int waterY = surfaceY + 1; waterY <= 62; waterY++) {
               setBlock(chunk, worldX, waterY, worldZ, WATER, false);
            }
      }
   }

   private static int terrainHeight(int worldX, int worldZ) {
      double heightNoise = baseNoise.getValue(worldX / BASE_NOISE_X_SCALE, worldZ / BASE_NOISE_Z_SCALE) * BASE_NOISE_AMPLITUDE
         + detailNoise.getValue(worldX / DETAIL_NOISE_X_SCALE, worldZ / DETAIL_NOISE_Z_SCALE) * DETAIL_NOISE_AMPLITUDE;
      double zMountainBlend = smoothstep(Z_BLEND_START, Z_BLEND_END, worldZ + baseNoise.getValue(worldX / Z_BOUNDARY_NOISE_SCALE, Z_BOUNDARY_NOISE_OFFSET) * Z_BOUNDARY_NOISE_AMPLITUDE);
      double sideMountainBlend = smoothstep(SIDE_BLEND_START, SIDE_BLEND_END, Math.abs(worldX) + detailNoise.getValue(worldZ / SIDE_BOUNDARY_NOISE_SCALE, SIDE_BOUNDARY_NOISE_OFFSET) * SIDE_BOUNDARY_NOISE_AMPLITUDE) * SIDE_BLEND_STRENGTH;
      double mountainBlend = Math.max(zMountainBlend, sideMountainBlend);
      double ridgeStrength = 1.0 - Math.abs(ridgeNoise.getValue(worldX / RIDGE_NOISE_X_SCALE, worldZ / RIDGE_NOISE_Z_SCALE));
      double mountainRise = mountainBlend * (MOUNTAIN_BASE_RISE + ridgeStrength * ridgeStrength * MOUNTAIN_RIDGE_RISE);
      double depression = smoothstep(DEPRESSION_BLEND_START, DEPRESSION_BLEND_END, surfaceNoise.getValue(worldX / DEPRESSION_NOISE_X_SCALE + DEPRESSION_NOISE_X_OFFSET, worldZ / DEPRESSION_NOISE_Z_SCALE - DEPRESSION_NOISE_Z_OFFSET))
         * (1.0 - mountainBlend)
         * DEPRESSION_DEPTH;
      return Mth.floor(BASE_HEIGHT + heightNoise + mountainRise - depression);
   }

   private static void decorateGrass(LevelChunk chunk, int worldX, int worldZ, int surfaceY) {
      long vegetationSeed = Mth.getSeed(worldX, surfaceY, worldZ);
      int vegetationChoice = (int)(vegetationSeed & VEGETATION_SELECTION_MASK);
      if (vegetationChoice < 110) {
         setBlock(chunk, worldX, surfaceY + 1, worldZ, SHORT_GRASS, false);
      } else if (vegetationChoice < 122) {
         setBlock(chunk, worldX, surfaceY + 1, worldZ, TALL_GRASS_LOWER, false);
         setBlock(chunk, worldX, surfaceY + 2, worldZ, TALL_GRASS_UPPER, false);
      } else if (vegetationChoice < 138) {
         setBlock(
            chunk,
            worldX,
            surfaceY + 1,
            worldZ,
            FLOWERS[(int)Math.floorMod((long)(vegetationSeed >>> 10), (long)FLOWERS.length)],
            false
         );
      }
   }

   static void generateChunk(LevelChunk chunk) {
      ChunkPos chunkPosition = chunk.getPos();
      int minWorldX = chunkPosition.getMinBlockX();
      int minWorldZ = chunkPosition.getMinBlockZ();
      int[] heights = new int[324];

      for (int sampleZ = -1; sampleZ <= 16; sampleZ++) {
         for (int sampleX = -1; sampleX <= 16; sampleX++) {
            heights[(sampleZ + 1) * 18 + sampleX + 1] = terrainHeight(
               minWorldX + sampleX, minWorldZ + sampleZ
            );
         }
      }

      for (int localZ = 0; localZ < 16; localZ++) {
         for (int localX = 0; localX < 16; localX++) {
            int heightIndex = (localZ + 1) * 18 + localX + 1;
            int slope = Math.max(
               Math.abs(heights[heightIndex + 1] - heights[heightIndex - 1]),
               Math.abs(heights[heightIndex + 18] - heights[heightIndex - 18])
            );
            fillColumn(
               chunk,
               minWorldX + localX,
               minWorldZ + localZ,
               heights[heightIndex],
               slope
            );
         }
      }

      for (int neighborChunkZ = -1; neighborChunkZ <= 1; neighborChunkZ++) {
         for (int neighborChunkX = -1; neighborChunkX <= 1; neighborChunkX++) {
            generateTrees(chunk, chunkPosition.x + neighborChunkX, chunkPosition.z + neighborChunkZ);
         }
      }

      Heightmap.primeHeightmaps(
         chunk,
         EnumSet.of(Heightmap.Types.WORLD_SURFACE, Heightmap.Types.MOTION_BLOCKING, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Heightmap.Types.OCEAN_FLOOR)
      );
   }

   private static void generateTrees(LevelChunk chunk, int chunkX, int chunkZ) {
      RandomSource random = RandomSource.create(Mth.getSeed(chunkX, 0, chunkZ) ^ TREE_RANDOM_SEED);
      int treeCount = random.nextInt(4);

      for (int treeIndex = 0; treeIndex < treeCount; treeIndex++) {
         int worldX = chunkX * 16 + 2 + random.nextInt(12);
         int worldZ = chunkZ * 16 + 2 + random.nextInt(12);
         boolean birch = random.nextInt(3) == 0;
         int treeHeight = (birch ? 5 : 4) + random.nextInt(3);
         if (canGrowTree(worldX, worldZ)) {
            growTree(
               chunk,
               worldX,
               terrainHeight(worldX, worldZ) + 1,
               worldZ,
               treeHeight,
               birch
            );
         }
      }
   }

   private static double smoothstep(double start, double end, double value) {
      double progress = Mth.clamp(
         (value - start) / (end - start), 0.0, 1.0
      );
      return progress * progress * (SMOOTHSTEP_BASE_FACTOR - SMOOTHSTEP_LINEAR_FACTOR * progress);
   }

   private static boolean canGrowTree(int worldX, int worldZ) {
      if (Math.abs(worldX) < 16 && worldZ > -50 && worldZ < -16) {
         return false;
      }

      int surfaceY = terrainHeight(worldX, worldZ);
      int slope = Math.max(
         Math.abs(terrainHeight(worldX + 1, worldZ) - terrainHeight(worldX - 1, worldZ)),
         Math.abs(terrainHeight(worldX, worldZ + 1) - terrainHeight(worldX, worldZ - 1))
      );
      return surfaceAt(worldX, worldZ, surfaceY, slope) == sg.MenuWorldTerrainGenerator.Surface.GRASS;
   }

   private static sg.MenuWorldTerrainGenerator.Surface surfaceAt(int worldX, int worldZ, int surfaceY, int slope) {
      if (surfaceY < 62) {
         return sg.MenuWorldTerrainGenerator.Surface.SEABED;
      } else if (surfaceY > 132) {
         return sg.MenuWorldTerrainGenerator.Surface.SNOW;
      } else if (surfaceY > 100 || slope >= 3) {
         return sg.MenuWorldTerrainGenerator.Surface.STONE;
      } else if (surfaceY <= 63) {
         return sg.MenuWorldTerrainGenerator.Surface.SAND;
      } else if (worldZ >= -44
         && worldZ <= 40
         && Math.abs(worldX - PATH_BEND_AMPLITUDE * Math.sin(worldZ / PATH_BEND_SCALE)) <= 1.0) {
         return sg.MenuWorldTerrainGenerator.Surface.PATH;
      } else {
         boolean isField = Math.abs(worldX) < 44
            && worldZ > -30
            && worldZ < 35
            && slope <= 1
            && surfaceNoise.getValue(worldX / FIELD_NOISE_X_SCALE, worldZ / FIELD_NOISE_Z_SCALE) > FIELD_NOISE_THRESHOLD;
         if (isField) {
            return Math.floorMod(worldX + 4, 9) == 0 ? sg.MenuWorldTerrainGenerator.Surface.CHANNEL : sg.MenuWorldTerrainGenerator.Surface.FIELD;
         } else {
            return sg.MenuWorldTerrainGenerator.Surface.GRASS;
         }
      }
   }

   private MenuWorldTerrainGenerator() {
   }

   private static void setBlock(
      LevelChunk chunk,
      int worldX,
      int worldY,
      int worldZ,
      BlockState state,
      boolean onlyIfAir
   ) {
      ChunkPos chunkPosition = chunk.getPos();
      int localX = worldX - chunkPosition.getMinBlockX();
      int localZ = worldZ - chunkPosition.getMinBlockZ();
      if (localX >= 0 && localX <= 15 && localZ >= 0 && localZ <= 15) {
         LevelChunkSection[] sections = chunk.getSections();
         int sectionIndex = chunk.getSectionIndex(worldY);
         if (sectionIndex >= 0 && sectionIndex < sections.length) {
            LevelChunkSection section = sections[sectionIndex];
            if (!onlyIfAir
               || section.getBlockState(localX, worldY & 15, localZ).isAir()) {
               section.setBlockState(
                  localX, worldY & 15, localZ, state, false
               );
            }
         }
      }
   }

   private static void growTree(
      LevelChunk chunk,
      int worldX,
      int baseY,
      int worldZ,
      int height,
      boolean birch
   ) {
      BlockState log = birch ? BIRCH_LOG : OAK_LOG;
      BlockState leaves = birch ? BIRCH_LEAVES : OAK_LEAVES;
      int topTrunkY = baseY + height - 1;

      for (int leafY = topTrunkY - 2;
         leafY <= topTrunkY + 1;
         leafY++
      ) {
         int leafRadius = leafY >= topTrunkY ? 1 : 2;

         for (int offsetX = -leafRadius;
            offsetX <= leafRadius;
            offsetX++
         ) {
            for (int offsetZ = -leafRadius;
               offsetZ <= leafRadius;
               offsetZ++
            ) {
               boolean isCorner = Math.abs(offsetX) == leafRadius
                  && Math.abs(offsetZ) == leafRadius;
               if (!isCorner
                  || leafY <= topTrunkY
                     && (
                           Mth.getSeed(
                                 worldX + offsetX,
                                 leafY,
                                 worldZ + offsetZ
                              )
                              & 1L
                        )
                        != 0L) {
                  setBlock(
                     chunk,
                     worldX + offsetX,
                     leafY,
                     worldZ + offsetZ,
                     leaves,
                     true
                  );
               }
            }
         }
      }

      for (int trunkY = baseY; trunkY <= topTrunkY; trunkY++) {
         setBlock(chunk, worldX, trunkY, worldZ, log, false);
      }
   }

   static sg.MenuWorldSceneParameters sceneParameters() {
      int cameraGroundY = terrainHeight(0, -40);
      return new sg.MenuWorldSceneParameters(CAMERA_X, cameraGroundY + 1.0, CAMERA_Z, 0.0F, CAMERA_PITCH_DEGREES, SCENE_TIME_TICKS, null);
   }

   private enum Surface {
      GRASS,
      FIELD,
      CHANNEL,
      PATH,
      SAND,
      STONE,
      SNOW,
      SEABED;
   }
}
