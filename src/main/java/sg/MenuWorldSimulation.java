package sg;

import com.mojang.math.Transformation;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Brightness;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.SnowyDirtBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

final class MenuWorldSimulation {
   private static final int Эз = 18;
   private static final long жУ = 2300L;
   private static final double кУ = 1.8;
   private static final double к8 = 150.0;
   private static final double к5 = 14.0;
   private static final double к衣 = 24.0;
   private static final double кЪ = 2.75;
   private static final int ЭС = 1600;
   private static final int ЭЗ = 3;
   private static final long ж8 = 160L;
   private static final long ж5 = 70L;
   private static final int ЭЮ = 12;
   private static final long ж衣 = 2600L;
   private static final long жЪ = 250L;
   private static final long жЧ = 1400L;
   private static final int ЭЛ = 24000;
   private static final BlockState[] AUTUMN_PARTICLE_BLOCKS = new BlockState[]{
      Blocks.ORANGE_CONCRETE.defaultBlockState(),
      Blocks.RED_CONCRETE.defaultBlockState(),
      Blocks.YELLOW_CONCRETE.defaultBlockState(),
      Blocks.BROWN_TERRACOTTA.defaultBlockState()
   };
   private static final Direction[] FLOWER_DIRECTIONS = new Direction[]{Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
   private final ClientLevel level;
   private final sg.MenuWorldSceneParameters scene;
   private final ChunkPos centerChunk;
   private final int chunkRadius;
   private final double forwardX;
   private final double forwardZ;
   private final double lateralX;
   private final double lateralZ;
   private final RandomSource random;
   private double timeTicks;
   private sg.MenuWorldTimeOfDay timeOfDay;
   private final Long2ObjectOpenHashMap<BlockState> originalBlockStates = new Long2ObjectOpenHashMap<>();
   private final Long2ObjectOpenHashMap<LongArrayList> modifiedColumnPositions = new Long2ObjectOpenHashMap<>();
   private final Long2ObjectOpenHashMap<List<Holder<Biome>>> originalChunkBiomes = new Long2ObjectOpenHashMap<>();
   private sg.MenuWorldSeason targetSeason = sg.MenuWorldSeason.SUMMER;
   private sg.MenuWorldSeason ambientSeason = sg.MenuWorldSeason.SUMMER;
   private int spawnedParticleCount;
   private float winterFactor;
   private long[] seasonColumns;
   private sg.MenuWorldSimulation.SeasonWave seasonWave;
   private sg.MenuWorldSimulation.TimeLapse timeLapse;
   private long simulationMillis;
   private sg.MenuWorldSeason warmingSeason;
   private int warmupColumnIndex;
   private int warmupChunkIndex;
   static boolean seasonParticlesEnabled = true;
   private static final long UNINITIALIZED_SIMULATION_MILLIS = -1L;
   private static final float SEASON_TRANSITION_DURATION_MILLIS = 2600.0F;
   private static final double DEFAULT_SEASON_WAVE_FORWARD_OFFSET_X = 4.0;
   private static final double DEFAULT_SEASON_WAVE_FORWARD_OFFSET_Z = 4.0;
   private static final long SET_TIME_DAY_TICKS = 24000L;
   private static final long MAX_SIMULATION_STEP_MILLIS = 250L;
   private static final long SERVER_TIME_DAY_TICKS = 24000L;
   private static final double GENERIC_SEASON_PARTICLE_MIN_FORWARD_DISTANCE = 2.0;
   private static final double GENERIC_SEASON_PARTICLE_MAX_FORWARD_DISTANCE = 14.0;
   private static final double GENERIC_SEASON_PARTICLE_MAX_HEIGHT = 9.0;
   private static final double GENERIC_SEASON_PARTICLE_VELOCITY_Y = -0.02;
   private static final double PITCH_SHAKE_MILLIS_PER_SECOND = 1000.0;
   private static final double PITCH_SHAKE_DECAY_RATE = 3.2;
   private static final double PITCH_SHAKE_ANGULAR_FREQUENCY = 34.0;
   private static final double PITCH_SHAKE_AMPLITUDE = 0.6;
   private static final double YAW_SHAKE_MILLIS_PER_SECOND = 1000.0;
   private static final double YAW_SHAKE_DECAY_RATE = 3.2;
   private static final double YAW_SHAKE_ANGULAR_FREQUENCY = 27.0;
   private static final double YAW_SHAKE_PHASE_OFFSET = 1.1;
   private static final double YAW_SHAKE_AMPLITUDE = 0.4;
   private static final float INITIAL_BLOCK_DISPLAY_SCALE = 1.01F;
   private static final float DISPLAY_PIVOT_HALF_EXTENT = 0.5F;
   private static final float DISPLAY_BLOCK_CENTER_X = 0.5F;
   private static final float DISPLAY_BLOCK_CENTER_Y = 0.5F;
   private static final float DISPLAY_BLOCK_CENTER_Z = 0.5F;
   private static final double VISIBLE_COLUMN_CENTER_X = 0.5;
   private static final double VISIBLE_COLUMN_CENTER_Z = 0.5;
   private static final double VISIBLE_COLUMN_MIN_FORWARD_DISTANCE = -1.5;
   private static final double VISIBLE_COLUMN_MAX_DISTANCE_SQUARED = 576.0;
   private static final double VISIBLE_COLUMN_LATERAL_SLOPE = 2.75;
   private static final double VISIBLE_COLUMN_LATERAL_PADDING = 3.0;
   private static final double SCENE_COLUMN_CENTER_X = 0.5;
   private static final double SCENE_COLUMN_CENTER_Z = 0.5;
   private static final double SCENE_COLUMN_MIN_FORWARD_DISTANCE = -14.0;
   private static final double SCENE_COLUMN_MAX_FORWARD_DISTANCE = 150.0;
   private static final double SCENE_COLUMN_MAX_DISTANCE_SQUARED = 22500.0;
   private static final long EXTRA_SNOW_LAYER_SEED_MASK = 12L;
   private static final long AUTUMN_GRASS_SEED_MASK = 3L;
   private static final long AUTUMN_BUSH_SEED_MASK = 15L;
   private static final long SPRING_WHEAT_AGE_SEED_MASK = 3L;
   private static final long SPRING_FLOWER_DENSITY_SEED_MASK = 15L;
   private static final long SPRING_FLOWER_DENSITY_THRESHOLD = 2L;
   private static final long FLOWER_DIRECTION_SEED_MASK = 3L;
   private static final long FLOWER_TYPE_SEED_MASK = 7L;
   private static final double SNOW_LATERAL_SPEED_BASE = 0.28;
   private static final double SNOW_LATERAL_SPEED_RANDOM_RANGE = 0.22;
   private static final double SNOW_MIN_FORWARD_DISTANCE = 1.5;
   private static final double SNOW_MAX_FORWARD_DISTANCE = 21.5;
   private static final double SNOW_MIN_HEIGHT = -0.5;
   private static final double SNOW_MAX_HEIGHT = 6.5;
   private static final double SNOW_FORWARD_VELOCITY_X_FACTOR = 0.04;
   private static final double SNOW_VELOCITY_Y = -0.04;
   private static final double SNOW_FORWARD_VELOCITY_Z_FACTOR = 0.04;
   private static final double AUTUMN_MIN_FORWARD_DISTANCE = 1.5;
   private static final double AUTUMN_MAX_FORWARD_DISTANCE = 21.5;
   private static final double AUTUMN_MIN_HEIGHT = -0.5;
   private static final double AUTUMN_MAX_HEIGHT = 6.5;
   private static final double AUTUMN_LATERAL_VELOCITY_X_FACTOR = 0.06;
   private static final double AUTUMN_VELOCITY_Y = -0.02;
   private static final double AUTUMN_LATERAL_VELOCITY_Z_FACTOR = 0.06;
   private static final double CHERRY_MIN_FORWARD_DISTANCE = 2.0;
   private static final double CHERRY_MAX_FORWARD_DISTANCE = 26.0;
   private static final double CHERRY_MAX_HEIGHT = 9.0;
   private static final double CHERRY_LATERAL_VELOCITY_X_FACTOR = 0.05;
   private static final double CHERRY_VELOCITY_Y = -0.015;
   private static final double CHERRY_LATERAL_VELOCITY_Z_FACTOR = 0.05;
   private static final double PARTICLE_SIGNED_RANDOM_RANGE = 2.0;
   private static final double PARTICLE_LATERAL_SPREAD_DISTANCE_FACTOR = 1.2;
   private static final double PARTICLE_LATERAL_SPREAD_BASE = 4.0;
   private static final float CUBIC_EASE_MIDPOINT = 0.5F;
   private static final float CUBIC_EASE_FIRST_HALF_MULTIPLIER = 4.0F;
   private static final float CUBIC_EASE_SECOND_HALF_MULTIPLIER = -2.0F;
   private static final double CUBIC_EASE_POWER = 3.0;
   private static final float SMOOTHSTEP_CUBIC_COEFFICIENT = 3.0F;

   private BlockState[] readColumnSlice(int columnX, int columnZ, int minimumY, int blockCount) {
      BlockState[] columnStates = new BlockState[blockCount];
      BlockPos.MutableBlockPos mutablePosition = new BlockPos.MutableBlockPos();

      for (int yOffset = 0; yOffset < blockCount; yOffset++) {
         columnStates[yOffset] = this.level
            .getBlockState(mutablePosition.set(columnX, minimumY + yOffset, columnZ));
      }

      return columnStates;
   }

   private static boolean isPathOrFarmland(BlockState blockState) {
      return blockState.is(Blocks.DIRT_PATH) || blockState.is(Blocks.FARMLAND);
   }

   sg.MenuWorldTimeOfDay timeOfDay() {
      return this.timeLapse != null ? this.timeLapse.targetTimeOfDay : this.timeOfDay;
   }

   private static void playSound(SoundEvent soundEvent, float volume, float pitch) {
      Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(soundEvent, volume, pitch));
   }

   private static BlockState springFlower(long columnSeed) {
      Direction flowerFacing = FLOWER_DIRECTIONS[(int)(columnSeed >>> 8 & FLOWER_DIRECTION_SEED_MASK)];
      int flowerAmount = 2 + (int)(columnSeed >>> 4 & 1L) * 2;

      return switch ((int)(columnSeed >>> 12 & FLOWER_TYPE_SEED_MASK)) {
         case 0, 1, 2 -> (BlockState)Blocks.PINK_PETALS
            .defaultBlockState()
            .setValue(BlockStateProperties.FLOWER_AMOUNT, flowerAmount)
            .setValue(BlockStateProperties.HORIZONTAL_FACING, flowerFacing);
         case 3 -> Blocks.AZURE_BLUET.defaultBlockState();
         case 4 -> Blocks.OXEYE_DAISY.defaultBlockState();
         case 5 -> Blocks.ALLIUM.defaultBlockState();
         case 6 -> Blocks.CORNFLOWER.defaultBlockState();
         default -> Blocks.DANDELION.defaultBlockState();
      };
   }

   private void spawnSnowParticles() {
      for (int particleIndex = 0; particleIndex < 16; particleIndex++) {
         double lateralSpeed = SNOW_LATERAL_SPEED_BASE + this.random.nextDouble() * SNOW_LATERAL_SPEED_RANDOM_RANGE;
         this.spawnParticle(
            ParticleTypes.SNOWFLAKE,
            SNOW_MIN_FORWARD_DISTANCE,
            SNOW_MAX_FORWARD_DISTANCE,
            SNOW_MIN_HEIGHT,
            SNOW_MAX_HEIGHT,
            this.lateralX * lateralSpeed - this.forwardX * SNOW_FORWARD_VELOCITY_X_FACTOR,
            SNOW_VELOCITY_Y,
            this.lateralZ * lateralSpeed - this.forwardZ * SNOW_FORWARD_VELOCITY_Z_FACTOR
         );
      }
   }

   sg.MenuWorldSeason ambientSeason() {
      return this.ambientSeason;
   }

   boolean isBusy() {
      return this.seasonWave != null || this.timeLapse != null;
   }

   void applySeasonAndTime(sg.MenuWorldSeason requestedSeason, sg.MenuWorldTimeOfDay requestedTimeOfDay) {
      if (requestedSeason != this.targetSeason) {
         for (long packedColumn : this.seasonColumns()) {
            this.applySeasonColumn(BlockPos.getX(packedColumn), BlockPos.getZ(packedColumn), requestedSeason);
         }

         for (long packedChunk : this.chunkPositions()) {
            this.applyBiomeWave(packedChunk, this.targetSeason, requestedSeason, 0.0, 0.0, Double.POSITIVE_INFINITY);
         }

         this.targetSeason = requestedSeason;
         this.ambientSeason = requestedSeason;
         this.winterFactor = requestedSeason.winterFactor;
      }

      if (requestedTimeOfDay != null) {
         this.timeOfDay = requestedTimeOfDay;
         this.timeTicks = requestedTimeOfDay.ticks;
      }
   }

   int spawnedParticleCount() {
      return this.spawnedParticleCount;
   }

   private long[] seasonColumns() {
      if (this.seasonColumns != null) {
         return this.seasonColumns;
      }

      LongArrayList columns = new LongArrayList();
      int minimumColumnX = (this.centerChunk.x - this.chunkRadius) * 16;
      int maximumColumnX = (this.centerChunk.x + this.chunkRadius) * 16 + 15;
      int minimumColumnZ = (this.centerChunk.z - this.chunkRadius) * 16;
      int maximumColumnZ = (this.centerChunk.z + this.chunkRadius) * 16 + 15;

      for (int columnX = minimumColumnX; columnX <= maximumColumnX; columnX++) {
         for (int columnZ = minimumColumnZ;
            columnZ <= maximumColumnZ;
            columnZ++
         ) {
            double relativeX = columnX + SCENE_COLUMN_CENTER_X - this.scene.x();
            double relativeZ = columnZ + SCENE_COLUMN_CENTER_Z - this.scene.z();
            double forwardDistance = relativeX * this.forwardX + relativeZ * this.forwardZ;
            if (forwardDistance >= SCENE_COLUMN_MIN_FORWARD_DISTANCE
               && forwardDistance <= SCENE_COLUMN_MAX_FORWARD_DISTANCE
               && relativeX * relativeX + relativeZ * relativeZ <= SCENE_COLUMN_MAX_DISTANCE_SQUARED) {
               columns.add(BlockPos.asLong(columnX, 0, columnZ));
            }
         }
      }

      this.seasonColumns = columns.toLongArray();
      return this.seasonColumns;
   }

   private static boolean hasBlockModel(BlockState blockState) {
      return blockState.getRenderShape() == RenderShape.MODEL;
   }

   private void applySeasonColumn(int columnX, int columnZ, sg.MenuWorldSeason requestedSeason) {
      LongArrayList modifiedPositions = this.modifiedColumnPositions.remove(BlockPos.asLong(columnX, 0, columnZ));
      if (modifiedPositions != null) {
         for (int positionIndex = 0; positionIndex < modifiedPositions.size(); positionIndex++) {
            long packedPosition = modifiedPositions.getLong(positionIndex);
            BlockState originalState = this.originalBlockStates.remove(packedPosition);
            if (originalState != null) {
               this.level.setBlock(BlockPos.of(packedPosition), originalState, 18);
            }
         }
      }

      switch (requestedSeason) {
         case WINTER:
            this.applyWinterColumn(columnX, columnZ);
            break;
         case AUTUMN:
            this.applyAutumnColumn(columnX, columnZ);
            break;
         case SPRING:
            this.applySpringColumn(columnX, columnZ);
      }
   }

   private static List<Holder<Biome>> snapshotBiomes(LevelChunk chunk) {
      LevelChunkSection[] sections = chunk.getSections();
      List<Holder<Biome>> biomeSnapshot = new ArrayList<>(sections.length * 64);

      for (LevelChunkSection section : sections) {
         for (int quartY = 0; quartY < 4; quartY++) {
            for (int quartZ = 0; quartZ < 4; quartZ++) {
               for (int quartX = 0; quartX < 4; quartX++) {
                  biomeSnapshot.add(
                     section.getNoiseBiome(quartX, quartY, quartZ)
                  );
               }
            }
         }
      }

      return biomeSnapshot;
   }

   private float gaussian(float standardDeviation) {
      return (float)this.random.nextGaussian() * standardDeviation;
   }

   private void applyWinterColumn(int columnX, int columnZ) {
      int surfaceY = this.level.getHeight(Heightmap.Types.WORLD_SURFACE, columnX, columnZ);
      BlockPos.MutableBlockPos mutablePosition = new BlockPos.MutableBlockPos(
         columnX, surfaceY - 1, columnZ
      );
      BlockState surfaceState = this.level.getBlockState(mutablePosition);
      if (!surfaceState.isAir() && !surfaceState.is(Blocks.SNOW) && !surfaceState.is(Blocks.ICE)) {
         FluidState fluidState = surfaceState.getFluidState();
         if (isPathOrFarmland(surfaceState)) {
            this.setSeasonBlock(mutablePosition, Blocks.SNOW_BLOCK.defaultBlockState());
         }

         if (!fluidState.isEmpty()) {
            if (surfaceState.is(Blocks.WATER) && fluidState.isSource()) {
               this.setSeasonBlock(mutablePosition, Blocks.ICE.defaultBlockState());
            }
         } else {
            long columnSeed = Mth.getSeed(columnX, surfaceY, columnZ);
            int snowLayers = 1 + (int)(columnSeed & 1L) + ((columnSeed & EXTRA_SNOW_LAYER_SEED_MASK) == 0L ? 1 : 0);
            BlockState snowState = Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, snowLayers);
            if (surfaceState.getCollisionShape(this.level, mutablePosition).isEmpty()) {
               if (surfaceState.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)
                  && surfaceState.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER) {
                  this.setSeasonBlock(mutablePosition, Blocks.AIR.defaultBlockState());
                  mutablePosition.move(0, -1, 0);
               }

               this.setSeasonBlock(mutablePosition, snowState);
               this.makeGroundSnowy(mutablePosition.below());
            } else {
               BlockPos abovePosition = mutablePosition.above();
               if (this.level.getBlockState(abovePosition).isAir() && snowState.canSurvive(this.level, abovePosition)) {
                  this.setSeasonBlock(abovePosition, snowState);
               }

               this.makeGroundSnowy(mutablePosition);
            }
         }
      }
   }

   sg.MenuWorldSeason season() {
      return this.targetSeason;
   }

   private void applyAutumnColumn(int columnX, int columnZ) {
      int surfaceY = this.level.getHeight(Heightmap.Types.WORLD_SURFACE, columnX, columnZ);
      BlockPos surfacePosition = new BlockPos(columnX, surfaceY - 1, columnZ);
      BlockState surfaceState = this.level.getBlockState(surfacePosition);
      long columnSeed = Mth.getSeed(columnX, 17, columnZ);
      if (surfaceState.is(Blocks.SHORT_GRASS)) {
         if ((columnSeed & AUTUMN_GRASS_SEED_MASK) != 0L) {
            this.setSeasonBlock(surfacePosition, Blocks.DEAD_BUSH.defaultBlockState());
         }
      } else if (surfaceState.is(Blocks.GRASS_BLOCK)
         && (columnSeed & AUTUMN_BUSH_SEED_MASK) == 0L
         && this.level.getBlockState(surfacePosition.above()).isAir()) {
         this.setSeasonBlock(surfacePosition.above(), Blocks.DEAD_BUSH.defaultBlockState());
      }
   }

   private static float easeOutQuart(float progress) {
      float remainingProgress = 1.0F - progress;
      return 1.0F - remainingProgress * remainingProgress * remainingProgress * remainingProgress;
   }

   void startTimeLapse(sg.MenuWorldTimeOfDay requestedTimeOfDay) {
      if (!this.isBusy() && requestedTimeOfDay != this.timeOfDay) {
         this.timeLapse = new sg.MenuWorldSimulation.TimeLapse(requestedTimeOfDay);
      }
   }

   private static float easeInOutCubic(float progress) {
      return progress < CUBIC_EASE_MIDPOINT
         ? CUBIC_EASE_FIRST_HALF_MULTIPLIER * progress * progress * progress
         : 1.0F - (float)Math.pow(CUBIC_EASE_SECOND_HALF_MULTIPLIER * progress + 2.0F, CUBIC_EASE_POWER) / 2.0F;
   }

   void update() {
      long wallClockMillis = Util.getMillis();
      this.simulationMillis = this.simulationMillis < 0L ? wallClockMillis : this.simulationMillis + Math.min(wallClockMillis - this.simulationMillis, MAX_SIMULATION_STEP_MILLIS);
      long updateMillis = this.simulationMillis;
      if (this.seasonWave != null) {
         this.seasonWave.update(updateMillis);
      }

      if (this.timeLapse != null) {
         this.timeLapse.update(updateMillis);
      }

      this.level.setTimeFromServer(this.level.getGameTime(), Math.floorMod((long)this.timeTicks, SERVER_TIME_DAY_TICKS), false);
   }

   boolean warmupSeason(sg.MenuWorldSeason requestedSeason, sg.MenuWorldTimeOfDay requestedTimeOfDay, long nanoTimeBudget) {
      if (requestedTimeOfDay != null) {
         this.timeOfDay = requestedTimeOfDay;
         this.timeTicks = requestedTimeOfDay.ticks;
      }

      if (requestedSeason == this.targetSeason) {
         this.warmingSeason = null;
         return true;
      }

      if (this.warmingSeason != requestedSeason) {
         this.warmingSeason = requestedSeason;
         this.warmupColumnIndex = 0;
         this.warmupChunkIndex = 0;
      }

      long deadlineNanos = System.nanoTime() + nanoTimeBudget;
      long[] columns = this.seasonColumns();

      while (this.warmupColumnIndex < columns.length) {
         long packedColumn = columns[this.warmupColumnIndex++];
         this.applySeasonColumn(BlockPos.getX(packedColumn), BlockPos.getZ(packedColumn), requestedSeason);
         if ((this.warmupColumnIndex & 7) == 0 && System.nanoTime() > deadlineNanos) {
            return false;
         }
      }

      long[] chunks = this.chunkPositions();

      while (this.warmupChunkIndex < chunks.length) {
         this.applyBiomeWave(chunks[this.warmupChunkIndex++], this.targetSeason, requestedSeason, 0.0, 0.0, Double.POSITIVE_INFINITY);
         if (System.nanoTime() > deadlineNanos) {
            return false;
         }
      }

      this.targetSeason = requestedSeason;
      this.ambientSeason = requestedSeason;
      this.winterFactor = requestedSeason.winterFactor;
      this.warmingSeason = null;
      return true;
   }

   private void applyBiomeWave(
      long packedChunk,
      sg.MenuWorldSeason previousSeason,
      sg.MenuWorldSeason nextSeason,
      double originX,
      double originZ,
      double waveRadius
   ) {
      if (previousSeason.replacementBiome != null || nextSeason.replacementBiome != null) {
         LevelChunk chunk = this.level
            .getChunkSource()
            .getChunk(ChunkPos.getX(packedChunk), ChunkPos.getZ(packedChunk), false);
         if (chunk != null) {
            List<Holder<Biome>> biomeSnapshot = this.originalChunkBiomes
               .computeIfAbsent(packedChunk, missingChunkKey -> snapshotBiomes(chunk));
            Holder<Biome> previousReplacementBiome = this.replacementBiome(previousSeason);
            Holder<Biome> nextReplacementBiome = this.replacementBiome(nextSeason);
            int minimumSectionY = this.level.getMinSectionY();
            double waveRadiusSquared = waveRadius * waveRadius;
            chunk.fillBiomesFromNoise(
               (quartX, quartY, quartZ, climateSampler) -> {
                  double relativeX = quartX * 4 + 2 - originX;
                  double relativeZ = quartZ * 4 + 2 - originZ;
                  Holder<Biome> replacementBiome = relativeX * relativeX
                           + relativeZ * relativeZ
                        <= waveRadiusSquared
                     ? nextReplacementBiome
                     : previousReplacementBiome;
                  return replacementBiome != null
                     ? replacementBiome
                     : biomeSnapshot.get(
                        ((quartY >> 2) - minimumSectionY) * 64
                           + (quartY & 3) * 16
                           + (quartZ & 3) * 4
                           + (quartX & 3)
                     );
               },
               null
            );
            ChunkPos chunkPosition = chunk.getPos();
            this.level.clearTintCaches();
            Minecraft.getInstance()
               .levelRenderer
               .setSectionRangeDirty(
                  chunkPosition.x - 1,
                  this.level.getMinSectionY(),
                  chunkPosition.z - 1,
                  chunkPosition.x + 1,
                  this.level.getMaxSectionY(),
                  chunkPosition.z + 1
               );
         }
      }
   }

   private void spawnAutumnParticles() {
      for (int particleIndex = 0; particleIndex < 24; particleIndex++) {
         this.spawnParticle(
            new BlockParticleOption(ParticleTypes.FALLING_DUST, AUTUMN_PARTICLE_BLOCKS[this.random.nextInt(AUTUMN_PARTICLE_BLOCKS.length)]),
            AUTUMN_MIN_FORWARD_DISTANCE,
            AUTUMN_MAX_FORWARD_DISTANCE,
            AUTUMN_MIN_HEIGHT,
            AUTUMN_MAX_HEIGHT,
            this.lateralX * AUTUMN_LATERAL_VELOCITY_X_FACTOR,
            AUTUMN_VELOCITY_Y,
            this.lateralZ * AUTUMN_LATERAL_VELOCITY_Z_FACTOR
         );
      }
   }

   private void applySpringColumn(int columnX, int columnZ) {
      int surfaceY = this.level.getHeight(Heightmap.Types.WORLD_SURFACE, columnX, columnZ);
      BlockPos surfacePosition = new BlockPos(columnX, surfaceY - 1, columnZ);
      BlockState surfaceState = this.level.getBlockState(surfacePosition);
      long columnSeed = Mth.getSeed(columnX, 29, columnZ);
      if (surfaceState.hasProperty(BlockStateProperties.AGE_7) && surfaceState.is(Blocks.WHEAT)) {
         this.setSeasonBlock(
            surfacePosition, surfaceState.setValue(BlockStateProperties.AGE_7, 1 + (int)(columnSeed & SPRING_WHEAT_AGE_SEED_MASK))
         );
      } else if (surfaceState.is(Blocks.GRASS_BLOCK)
         && (columnSeed & SPRING_FLOWER_DENSITY_SEED_MASK) < SPRING_FLOWER_DENSITY_THRESHOLD
         && this.level.getBlockState(surfacePosition.above()).isAir()) {
         this.setSeasonBlock(surfacePosition.above(), springFlower(columnSeed));
      }
   }

   private Holder<Biome> replacementBiome(sg.MenuWorldSeason requestedSeason) {
      return requestedSeason.replacementBiome == null ? null : this.level.registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(requestedSeason.replacementBiome);
   }

   private static float easeOutCubic(float progress) {
      float remainingProgress = 1.0F - progress;
      return 1.0F - remainingProgress * remainingProgress * remainingProgress;
   }

   private boolean isVisibleColumn(int columnX, int columnZ) {
      double relativeX = columnX + VISIBLE_COLUMN_CENTER_X - this.scene.x();
      double relativeZ = columnZ + VISIBLE_COLUMN_CENTER_Z - this.scene.z();
      double forwardDistance = relativeX * this.forwardX + relativeZ * this.forwardZ;
      double lateralDistance = Math.abs(relativeX * this.lateralX + relativeZ * this.lateralZ);
      return forwardDistance > VISIBLE_COLUMN_MIN_FORWARD_DISTANCE
         && relativeX * relativeX + relativeZ * relativeZ <= VISIBLE_COLUMN_MAX_DISTANCE_SQUARED
         && lateralDistance <= forwardDistance * VISIBLE_COLUMN_LATERAL_SLOPE + VISIBLE_COLUMN_LATERAL_PADDING;
   }

   void setTimeTicks(long requestedTimeTicks) {
      if (this.timeLapse == null) {
         this.timeTicks = Math.floorMod(requestedTimeTicks, SET_TIME_DAY_TICKS);
         this.timeOfDay = sg.MenuWorldTimeOfDay.nearest(requestedTimeTicks);
      }
   }

   private void setSeasonBlock(BlockPos position, BlockState requestedState) {
      long packedPosition = position.asLong();
      if (!this.originalBlockStates.containsKey(packedPosition)) {
         this.originalBlockStates.put(packedPosition, this.level.getBlockState(position));
         this.modifiedColumnPositions
            .computeIfAbsent(BlockPos.asLong(position.getX(), 0, position.getZ()), missingColumnKey -> new LongArrayList())
            .add(packedPosition);
      }

      this.level.setBlock(position, requestedState, 18);
   }

   void spawnSeasonParticles(boolean snowParticles, int particleCount) {
      for (int particleIndex = 0; particleIndex < particleCount; particleIndex++) {
         this.spawnParticle(
            snowParticles ? ParticleTypes.SNOWFLAKE : new BlockParticleOption(ParticleTypes.FALLING_DUST, AUTUMN_PARTICLE_BLOCKS[0]),
            GENERIC_SEASON_PARTICLE_MIN_FORWARD_DISTANCE,
            GENERIC_SEASON_PARTICLE_MAX_FORWARD_DISTANCE,
            1.0,
            GENERIC_SEASON_PARTICLE_MAX_HEIGHT,
            0.0,
            GENERIC_SEASON_PARTICLE_VELOCITY_Y,
            0.0
         );
      }
   }

   MenuWorldSimulation(ClientLevel clientLevel, sg.MenuWorldSceneParameters sceneParameters, int radiusInChunks) {
      this.simulationMillis = UNINITIALIZED_SIMULATION_MILLIS;
      this.level = clientLevel;
      this.scene = sceneParameters;
      this.centerChunk = sceneParameters.center();
      this.chunkRadius = radiusInChunks;
      this.random = clientLevel.random;
      this.timeTicks = sceneParameters.timeOfDay();
      this.timeOfDay = sg.MenuWorldTimeOfDay.nearest(sceneParameters.timeOfDay());
      float yawRadians = (float)Math.toRadians(sceneParameters.yaw());
      this.forwardX = -Mth.sin(yawRadians);
      this.forwardZ = Mth.cos(yawRadians);
      this.lateralX = -Mth.cos(yawRadians);
      this.lateralZ = -Mth.sin(yawRadians);
   }

   private long[] chunkPositions() {
      int chunkDiameter = this.chunkRadius * 2 + 1;
      long[] packedChunks = new long[chunkDiameter * chunkDiameter];
      int chunkIndex = 0;

      for (int chunkX = this.centerChunk.x - this.chunkRadius; chunkX <= this.centerChunk.x + this.chunkRadius; chunkX++) {
         for (int chunkZ = this.centerChunk.z - this.chunkRadius; chunkZ <= this.centerChunk.z + this.chunkRadius; chunkZ++) {
            packedChunks[chunkIndex++] = ChunkPos.asLong(chunkX, chunkZ);
         }
      }

      return packedChunks;
   }

   double timeTicks() {
      return this.timeTicks;
   }

   private Display.BlockDisplay createBlockDisplay(BlockPos position, BlockState blockState, Brightness brightness) {
      Display.BlockDisplay blockDisplay = new Display.BlockDisplay(EntityType.BLOCK_DISPLAY, this.level);
      blockDisplay.setBlockState(blockState);
      blockDisplay.setBrightnessOverride(brightness);
      blockDisplay.setViewRange(2.0F);
      double displayX = position.getX();
      double displayY = position.getY();
      double displayZ = position.getZ();
      blockDisplay.setPos(displayX, displayY, displayZ);
      blockDisplay.xo = displayX;
      blockDisplay.yo = displayY;
      blockDisplay.zo = displayZ;
      blockDisplay.xOld = displayX;
      blockDisplay.yOld = displayY;
      blockDisplay.zOld = displayZ;
      transformBlockDisplay(blockDisplay, 0.0F, 0.0F, 0.0F, new Quaternionf(), INITIAL_BLOCK_DISPLAY_SCALE);
      this.level.addEntity(blockDisplay);
      return blockDisplay;
   }

   private void spawnParticle(
      ParticleOptions particleOptions,
      double minimumForwardDistance,
      double maximumForwardDistance,
      double minimumHeight,
      double maximumHeight,
      double velocityX,
      double velocityY,
      double velocityZ
   ) {
      double forwardDistance = minimumForwardDistance + this.random.nextDouble() * (maximumForwardDistance - minimumForwardDistance);
      double lateralDistance = (this.random.nextDouble() * PARTICLE_SIGNED_RANDOM_RANGE - 1.0)
         * (forwardDistance * PARTICLE_LATERAL_SPREAD_DISTANCE_FACTOR + PARTICLE_LATERAL_SPREAD_BASE);
      double particleX = this.scene.x() + this.forwardX * forwardDistance + this.lateralX * lateralDistance;
      double particleZ = this.scene.z() + this.forwardZ * forwardDistance + this.lateralZ * lateralDistance;
      double particleY = this.scene.y()
         + minimumHeight
         + this.random.nextDouble() * (maximumHeight - minimumHeight);
      this.spawnedParticleCount++;
      this.level
         .addParticle(
            particleOptions,
            true,
            false,
            particleX,
            particleY,
            particleZ,
            velocityX,
            velocityY,
            velocityZ
         );
   }

   private static float smoothstep(float lowerEdge, float upperEdge, float value) {
      float normalizedValue = Mth.clamp(
         (value - lowerEdge) / (upperEdge - lowerEdge), 0.0F, 1.0F
      );
      return normalizedValue * normalizedValue * (SMOOTHSTEP_CUBIC_COEFFICIENT - 2.0F * normalizedValue);
   }

   float pitchShake() {
      sg.MenuWorldSimulation.SeasonWave activeWave = this.seasonWave;
      if (activeWave == null) {
         return 0.0F;
      }

      double elapsedSeconds = (Util.getMillis() - activeWave.startedAtMillis) / PITCH_SHAKE_MILLIS_PER_SECOND;
      return (float)(Math.exp(-elapsedSeconds * PITCH_SHAKE_DECAY_RATE) * Math.sin(elapsedSeconds * PITCH_SHAKE_ANGULAR_FREQUENCY) * PITCH_SHAKE_AMPLITUDE);
   }

   private ParticleOptions seasonParticle(sg.MenuWorldSeason requestedSeason) {
      return switch (requestedSeason) {
         case WINTER -> ParticleTypes.SNOWFLAKE;
         case AUTUMN -> new BlockParticleOption(ParticleTypes.FALLING_DUST, AUTUMN_PARTICLE_BLOCKS[this.random.nextInt(AUTUMN_PARTICLE_BLOCKS.length)]);
         case SPRING -> ParticleTypes.CHERRY_LEAVES;
         case SUMMER -> ParticleTypes.HAPPY_VILLAGER;
      };
   }

   sg.SeasonTransition seasonTransition() {
      sg.MenuWorldSimulation.SeasonWave activeWave = this.seasonWave;
      if (activeWave == null) {
         return null;
      }

      float transitionProgress = (float)(Util.getMillis() - activeWave.startedAtMillis) / SEASON_TRANSITION_DURATION_MILLIS;
      return transitionProgress >= 1.0F ? null : new sg.SeasonTransition(transitionProgress, activeWave.targetSeason);
   }

   void startSeasonWave(sg.MenuWorldSeason requestedSeason, Vec3 requestedOrigin) {
      if (!this.isBusy() && requestedSeason != this.targetSeason) {
         Vec3 waveOrigin = requestedOrigin != null
            ? requestedOrigin
            : new Vec3(this.scene.x() + this.forwardX * DEFAULT_SEASON_WAVE_FORWARD_OFFSET_X, this.scene.y() - 1.0, this.scene.z() + this.forwardZ * DEFAULT_SEASON_WAVE_FORWARD_OFFSET_Z);
         this.seasonWave = new sg.MenuWorldSimulation.SeasonWave(this.targetSeason, requestedSeason, waveOrigin, requestedOrigin != null);
         this.targetSeason = requestedSeason;
      }
   }

   private void spawnCherryParticles() {
      for (int particleIndex = 0; particleIndex < 5; particleIndex++) {
         this.spawnParticle(ParticleTypes.CHERRY_LEAVES, CHERRY_MIN_FORWARD_DISTANCE, CHERRY_MAX_FORWARD_DISTANCE, 1.0, CHERRY_MAX_HEIGHT, this.lateralX * CHERRY_LATERAL_VELOCITY_X_FACTOR, CHERRY_VELOCITY_Y, this.lateralZ * CHERRY_LATERAL_VELOCITY_Z_FACTOR);
      }
   }

   void tickAmbient() {
      this.level.setRainLevel(0.0F);
      if (seasonParticlesEnabled) {
         switch (this.ambientSeason) {
            case WINTER:
               this.spawnSnowParticles();
               break;
            case AUTUMN:
               this.spawnAutumnParticles();
               break;
            case SPRING:
               this.spawnCherryParticles();
         }
      }
   }

   float yawShake() {
      sg.MenuWorldSimulation.SeasonWave activeWave = this.seasonWave;
      if (activeWave == null) {
         return 0.0F;
      }

      double elapsedSeconds = (Util.getMillis() - activeWave.startedAtMillis) / YAW_SHAKE_MILLIS_PER_SECOND;
      return (float)(Math.exp(-elapsedSeconds * YAW_SHAKE_DECAY_RATE) * Math.sin(elapsedSeconds * YAW_SHAKE_ANGULAR_FREQUENCY + YAW_SHAKE_PHASE_OFFSET) * YAW_SHAKE_AMPLITUDE);
   }

   private void makeGroundSnowy(BlockPos position) {
      BlockState groundState = this.level.getBlockState(position);
      if (isPathOrFarmland(groundState)) {
         this.setSeasonBlock(position, Blocks.SNOW_BLOCK.defaultBlockState());
      } else if (groundState.hasProperty(SnowyDirtBlock.SNOWY) && !groundState.getValue(SnowyDirtBlock.SNOWY)) {
         this.setSeasonBlock(position, groundState.setValue(SnowyDirtBlock.SNOWY, true));
      }
   }

   private static void transformBlockDisplay(
      Display.BlockDisplay blockDisplay,
      float offsetX,
      float offsetY,
      float offsetZ,
      Quaternionf rotation,
      float scale
   ) {
      if (blockDisplay != null) {
         Vector3f rotatedHalfSize = new Vector3f(DISPLAY_PIVOT_HALF_EXTENT * scale).rotate(rotation);
         Vector3f translation = new Vector3f(
            offsetX + DISPLAY_BLOCK_CENTER_X - rotatedHalfSize.x,
            offsetY + DISPLAY_BLOCK_CENTER_Y - rotatedHalfSize.y,
            offsetZ + DISPLAY_BLOCK_CENTER_Z - rotatedHalfSize.z
         );
         blockDisplay.setTransformation(
            new Transformation(translation, rotation, new Vector3f(scale), new Quaternionf())
         );
         blockDisplay.tick();
      }
   }

   private boolean isNonCollidingBlockModel(BlockState blockState, BlockPos position) {
      return hasBlockModel(blockState)
         && blockState.getFluidState().isEmpty()
         && blockState.getCollisionShape(this.level, position).isEmpty();
   }

   private final class TimeLapse {
      final sg.MenuWorldTimeOfDay targetTimeOfDay;
      final long startedAtMillis = Util.getMillis();
      final double startTimeTicks = sg.MenuWorldSimulation.this.timeTicks;
      final double forwardTickDistance;
      private static final long START_TIME_DAY_TICKS = 24000L;
      private static final long FORWARD_DISTANCE_DAY_TICKS = 24000L;
      private static final float TIME_LAPSE_DURATION_MILLIS = 1400.0F;
      private static final long COMPLETION_TIME_DAY_TICKS = 24000L;

      TimeLapse(sg.MenuWorldTimeOfDay requestedTimeOfDay) {
         this.targetTimeOfDay = requestedTimeOfDay;
         this.forwardTickDistance = Math.floorMod(requestedTimeOfDay.ticks - Math.floorMod((long)sg.MenuWorldSimulation.this.timeTicks, START_TIME_DAY_TICKS), FORWARD_DISTANCE_DAY_TICKS);
      }

      void update(long updateMillis) {
         float progress = Mth.clamp((float)(updateMillis - this.startedAtMillis) / TIME_LAPSE_DURATION_MILLIS, 0.0F, 1.0F);
         sg.MenuWorldSimulation.this.timeTicks = this.startTimeTicks + this.forwardTickDistance * sg.MenuWorldSimulation.easeInOutCubic(progress);
         if (progress >= 1.0F) {
            sg.MenuWorldSimulation.this.timeTicks = Math.floorMod((long)(this.startTimeTicks + this.forwardTickDistance), COMPLETION_TIME_DAY_TICKS);
            sg.MenuWorldSimulation.this.timeOfDay = this.targetTimeOfDay;
            sg.MenuWorldSimulation.this.timeLapse = null;
         }
      }
   }

   private final class SeasonWave {
      final sg.MenuWorldSeason previousSeason;
      final sg.MenuWorldSeason targetSeason;
      final long startedAtMillis = Util.getMillis();
      final double originX;
      final double originY;
      final double originZ;
      final boolean preserveOriginColumn;
      final long[] columns;
      final long[] sortedColumnDistances;
      final double maxRadius;
      final long[] chunks;
      final double[] chunkNearDistances;
      final double[] chunkFarDistances;
      final long[] chunkUpdateMillis;
      final boolean[] chunkComplete;
      final List<sg.MenuWorldSimulation.SeasonWave.BlockShard> shards = new ArrayList<>();
      int nextColumnIndex;
      int completedChunks;
      int activeDisplays;
      long nextChimeMillis;
      private static final double SORTED_COLUMN_CENTER_X = 0.5;
      private static final double SORTED_COLUMN_CENTER_Z = 0.5;
      private static final double SORTED_COLUMN_DISTANCE_ENCODING_SCALE = 16.0;
      private static final double MAX_COLUMN_RADIUS_DECODING_SCALE = 16.0;
      private static final double CHUNK_ORIGIN_X_BLOCKS = 16.0;
      private static final double CHUNK_ORIGIN_Z_BLOCKS = 16.0;
      private static final double CHUNK_NEAR_X_EXTENT = 16.0;
      private static final double CHUNK_NEAR_Z_EXTENT = 16.0;
      private static final double CHUNK_FAR_X_EXTENT = 16.0;
      private static final double CHUNK_FAR_Z_EXTENT = 16.0;
      private static final double CHUNK_DISTANCE_ENCODING_SCALE = 16.0;
      private static final float WAVE_DURATION_MILLIS = 2300.0F;
      private static final double WAVE_INITIAL_RADIUS = 0.8;
      private static final double WAVE_RADIUS_EASING_POWER = 1.8;
      private static final double ACTIVE_COLUMN_DISTANCE_DECODING_SCALE = 16.0;
      private static final double MAX_CHIME_RADIUS = 30.0;
      private static final long MIN_CHIME_INTERVAL_MILLIS = 70L;
      private static final float CHIME_PITCH_BASE = 0.8F;
      private static final float CHIME_PITCH_RANDOM_RANGE = 0.9F;
      private static final float CHIME_VOLUME = 0.3F;
      private static final double WINTER_FACTOR_TRANSITION_RADIUS = 45.0;
      private static final double AMBIENT_SEASON_SWITCH_RADIUS = 20.0;
      private static final double SHARD_BLOCK_CENTER_X = 0.5;
      private static final double SHARD_BLOCK_CENTER_Z = 0.5;
      private static final double SHARD_DIRECTION_X_MIN_RADIUS = 0.01;
      private static final double SHARD_DIRECTION_Z_MIN_RADIUS = 0.01;
      private static final float SHARD_BLOCK_PARTICLE_VELOCITY_X = 0.2F;
      private static final double SHARD_BLOCK_PARTICLE_VELOCITY_Y = 0.3;
      private static final float SHARD_BLOCK_PARTICLE_VELOCITY_Z = 0.2F;
      private static final double INITIAL_BURST_ANGLE_STEP_RADIANS = 0.1308996938995747;
      private static final double INITIAL_CLOUD_BURST_OFFSET_X = 0.6;
      private static final double INITIAL_CLOUD_BURST_OFFSET_Y = 0.1;
      private static final double INITIAL_CLOUD_BURST_OFFSET_Z = 0.6;
      private static final double INITIAL_CLOUD_BURST_VELOCITY_X = 0.42;
      private static final double INITIAL_CLOUD_BURST_VELOCITY_Y = 0.01;
      private static final double INITIAL_CLOUD_BURST_VELOCITY_Z = 0.42;
      private static final double INITIAL_SPARK_BURST_GAUSSIAN_X = 0.35;
      private static final double INITIAL_SPARK_BURST_RANDOM_Y = 0.3;
      private static final double INITIAL_SPARK_BURST_GAUSSIAN_Z = 0.35;
      private static final float SONIC_BOOM_PITCH = 1.5F;
      private static final float SONIC_BOOM_VOLUME = 0.22F;
      private static final float BEACON_ACTIVATION_PITCH = 1.6F;
      private static final float BEACON_ACTIVATION_VOLUME = 0.5F;
      private static final float WIND_CHARGE_PITCH = 0.7F;
      private static final float WIND_CHARGE_VOLUME = 0.6F;
      private static final double MAX_RING_PARTICLE_RADIUS = 120.0;
      private static final double MAX_RING_PARTICLE_COUNT = 28.0;
      private static final double BASE_RING_PARTICLE_COUNT = 6.0;
      private static final double RING_RANDOM_ANGLE_PI = Math.PI;
      private static final double RING_RANDOM_ANGLE_PI_MULTIPLIER = 2.0;
      private static final double RING_VISIBILITY_LATERAL_SLOPE = 2.75;
      private static final double RING_END_ROD_RANDOM_HEIGHT = 0.4;
      private static final double RING_END_ROD_VELOCITY_X = 0.02;
      private static final double RING_END_ROD_BASE_VELOCITY_Y = 0.05;
      private static final double RING_END_ROD_RANDOM_VELOCITY_Y = 0.12;
      private static final double RING_END_ROD_VELOCITY_Z = 0.02;
      private static final double RING_SPARK_BASE_HEIGHT = 0.1;
      private static final double RING_SPARK_RANDOM_HEIGHT = 0.8;
      private static final double RING_SPARK_VELOCITY_X = 0.2;
      private static final double RING_SPARK_VELOCITY_Y = 0.1;
      private static final double RING_SPARK_VELOCITY_Z = 0.2;
      private static final double RING_SEASON_PARTICLE_BASE_HEIGHT = 0.3;
      private static final double RING_SEASON_PARTICLE_RANDOM_HEIGHT = 1.8;
      private static final double RING_SEASON_PARTICLE_VELOCITY_X = 0.12;
      private static final double RING_SEASON_PARTICLE_VELOCITY_Y = 0.02;
      private static final double RING_SEASON_PARTICLE_VELOCITY_Z = 0.12;
      private static final long MIN_CHUNK_UPDATE_INTERVAL_MILLIS = 70L;

      void updateChunkBiomes(long updateMillis, double waveRadius) {
         int updatedChunkCount = 0;

         for (int chunkIndex = 0; chunkIndex < this.chunks.length && updatedChunkCount < 12; chunkIndex++) {
            if (!this.chunkComplete[chunkIndex] && !(this.chunkNearDistances[chunkIndex] > waveRadius)) {
               boolean fullyCovered = this.chunkFarDistances[chunkIndex] <= waveRadius;
               if (fullyCovered || updateMillis - this.chunkUpdateMillis[chunkIndex] >= MIN_CHUNK_UPDATE_INTERVAL_MILLIS) {
                  sg.MenuWorldSimulation.this.applyBiomeWave(
                     this.chunks[chunkIndex],
                     this.previousSeason,
                     this.targetSeason,
                     this.originX,
                     this.originZ,
                     fullyCovered ? Double.POSITIVE_INFINITY : waveRadius
                  );
                  this.chunkUpdateMillis[chunkIndex] = updateMillis;
                  updatedChunkCount++;
                  if (fullyCovered) {
                     this.chunkComplete[chunkIndex] = true;
                     this.completedChunks++;
                  }
               }
            }
         }
      }

      void spawnRingParticles(double ringRadius) {
         if (!(ringRadius > MAX_RING_PARTICLE_RADIUS)) {
            ClientLevel clientLevel = sg.MenuWorldSimulation.this.level;
            RandomSource randomSource = sg.MenuWorldSimulation.this.random;
            int targetParticleCount = (int)Math.min(MAX_RING_PARTICLE_COUNT, BASE_RING_PARTICLE_COUNT + ringRadius);
            int spawnedRingParticleCount = 0;

            for (int attemptIndex = 0;
               attemptIndex < targetParticleCount * 3 && spawnedRingParticleCount < targetParticleCount;
               attemptIndex++
            ) {
               double ringAngle = randomSource.nextDouble() * RING_RANDOM_ANGLE_PI * RING_RANDOM_ANGLE_PI_MULTIPLIER;
               double radialX = Math.cos(ringAngle);
               double radialZ = Math.sin(ringAngle);
               double particleX = this.originX + radialX * ringRadius;
               double particleZ = this.originZ + radialZ * ringRadius;
               double relativeX = particleX - sg.MenuWorldSimulation.this.scene.x();
               double relativeZ = particleZ - sg.MenuWorldSimulation.this.scene.z();
               double forwardDistance = relativeX * sg.MenuWorldSimulation.this.forwardX
                  + relativeZ * sg.MenuWorldSimulation.this.forwardZ;
               if (!(forwardDistance < 1.0)
                  && !(
                     Math.abs(relativeX * sg.MenuWorldSimulation.this.lateralX + relativeZ * sg.MenuWorldSimulation.this.lateralZ)
                        > forwardDistance * RING_VISIBILITY_LATERAL_SLOPE
                  )) {
                  double surfaceY = clientLevel.getHeight(
                     Heightmap.Types.MOTION_BLOCKING, Mth.floor(particleX), Mth.floor(particleZ)
                  );
                  if ((spawnedRingParticleCount & 1) == 0) {
                     clientLevel.addParticle(
                        ParticleTypes.END_ROD,
                        true,
                        false,
                        particleX,
                        surfaceY + randomSource.nextDouble() * RING_END_ROD_RANDOM_HEIGHT,
                        particleZ,
                        radialX * RING_END_ROD_VELOCITY_X,
                        RING_END_ROD_BASE_VELOCITY_Y + randomSource.nextDouble() * RING_END_ROD_RANDOM_VELOCITY_Y,
                        radialZ * RING_END_ROD_VELOCITY_Z
                     );
                  } else {
                     clientLevel.addParticle(
                        ParticleTypes.ELECTRIC_SPARK,
                        true,
                        false,
                        particleX,
                        surfaceY + RING_SPARK_BASE_HEIGHT + randomSource.nextDouble() * RING_SPARK_RANDOM_HEIGHT,
                        particleZ,
                        radialX * RING_SPARK_VELOCITY_X,
                        RING_SPARK_VELOCITY_Y,
                        radialZ * RING_SPARK_VELOCITY_Z
                     );
                  }

                  if (spawnedRingParticleCount % 3 == 0) {
                     clientLevel.addParticle(
                        sg.MenuWorldSimulation.this.seasonParticle(this.targetSeason),
                        true,
                        false,
                        particleX,
                        surfaceY + RING_SEASON_PARTICLE_BASE_HEIGHT + randomSource.nextDouble() * RING_SEASON_PARTICLE_RANDOM_HEIGHT,
                        particleZ,
                        radialX * RING_SEASON_PARTICLE_VELOCITY_X,
                        RING_SEASON_PARTICLE_VELOCITY_Y,
                        radialZ * RING_SEASON_PARTICLE_VELOCITY_Z
                     );
                  }

                  spawnedRingParticleCount++;
               }
            }
         }
      }

      void update(long updateMillis) {
         float waveProgress = Mth.clamp((float)(updateMillis - this.startedAtMillis) / WAVE_DURATION_MILLIS, 0.0F, 1.0F);

         double waveRadius;
         for (waveRadius = waveProgress >= 1.0F
               ? Double.POSITIVE_INFINITY
               : WAVE_INITIAL_RADIUS + this.maxRadius * Math.pow(waveProgress, WAVE_RADIUS_EASING_POWER);
            this.nextColumnIndex < this.sortedColumnDistances.length && (this.sortedColumnDistances[this.nextColumnIndex] >>> 32) / ACTIVE_COLUMN_DISTANCE_DECODING_SCALE <= waveRadius;
            this.nextColumnIndex++
         ) {
            long packedColumn = this.columns[(int)this.sortedColumnDistances[this.nextColumnIndex]];
            this.animateColumn(BlockPos.getX(packedColumn), BlockPos.getZ(packedColumn), updateMillis);
         }

         this.updateChunkBiomes(updateMillis, waveRadius);
         if (waveProgress < 1.0F) {
            this.spawnRingParticles(waveRadius);
            if (waveRadius < MAX_CHIME_RADIUS && updateMillis >= this.nextChimeMillis) {
               this.nextChimeMillis = updateMillis + MIN_CHIME_INTERVAL_MILLIS + sg.MenuWorldSimulation.this.random.nextInt(110);
               sg.MenuWorldSimulation.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, CHIME_PITCH_BASE + sg.MenuWorldSimulation.this.random.nextFloat() * CHIME_PITCH_RANDOM_RANGE, CHIME_VOLUME);
            }
         }

         this.shards.removeIf(shard -> shard.updateAndIsFinished(updateMillis));
         sg.MenuWorldSimulation.this.winterFactor = Mth.lerp((float)Mth.clamp(waveRadius / WINTER_FACTOR_TRANSITION_RADIUS, 0.0, 1.0), this.previousSeason.winterFactor, this.targetSeason.winterFactor);
         if (waveRadius >= AMBIENT_SEASON_SWITCH_RADIUS) {
            sg.MenuWorldSimulation.this.ambientSeason = this.targetSeason;
         }

         if (this.nextColumnIndex >= this.sortedColumnDistances.length && this.shards.isEmpty() && this.completedChunks >= this.chunks.length) {
            sg.MenuWorldSimulation.this.ambientSeason = this.targetSeason;
            sg.MenuWorldSimulation.this.winterFactor = this.targetSeason.winterFactor;
            sg.MenuWorldSimulation.this.seasonWave = null;
         }
      }

      void animateColumn(int columnX, int columnZ, long updateMillis) {
         boolean isOriginColumn = this.preserveOriginColumn && columnX == Mth.floor(this.originX) && columnZ == Mth.floor(this.originZ);
         if (this.activeDisplays < 1600 && !isOriginColumn && sg.MenuWorldSimulation.this.isVisibleColumn(columnX, columnZ)) {
            ClientLevel clientLevel = sg.MenuWorldSimulation.this.level;
            int previousSurfaceY = clientLevel.getHeight(Heightmap.Types.WORLD_SURFACE, columnX, columnZ);
            int sliceMinimumY = previousSurfaceY - 3;
            int sliceBlockCount = 6;
            BlockState[] previousStates = sg.MenuWorldSimulation.this.readColumnSlice(
               columnX, columnZ, sliceMinimumY, sliceBlockCount
            );
            sg.MenuWorldSimulation.this.applySeasonColumn(columnX, columnZ, this.targetSeason);
            BlockState[] nextStates = sg.MenuWorldSimulation.this.readColumnSlice(
               columnX, columnZ, sliceMinimumY, sliceBlockCount
            );
            BlockPos brightnessPosition = new BlockPos(
               columnX,
               Math.max(
                  previousSurfaceY,
                  clientLevel.getHeight(Heightmap.Types.WORLD_SURFACE, columnX, columnZ)
               ),
               columnZ
            );
            Brightness brightness = new Brightness(
               clientLevel.getBrightness(LightLayer.BLOCK, brightnessPosition),
               clientLevel.getBrightness(LightLayer.SKY, brightnessPosition)
            );
            BlockPos.MutableBlockPos mutablePosition = new BlockPos.MutableBlockPos();
            int createdShardCount = 0;
            boolean coveredByNonemptyBlock = false;

            for (int sliceIndex = sliceBlockCount - 1;
               sliceIndex >= 0 && createdShardCount < 3;
               sliceIndex--
            ) {
               BlockState previousState = previousStates[sliceIndex];
               BlockState nextState = nextStates[sliceIndex];
               mutablePosition.set(columnX, sliceMinimumY + sliceIndex, columnZ);
               boolean hasVisibleModel = sg.MenuWorldSimulation.hasBlockModel(previousState) || sg.MenuWorldSimulation.hasBlockModel(nextState);
               boolean stateChanged = previousState != nextState;
               boolean exposedNewState = !coveredByNonemptyBlock
                  && (nextState.isSolidRender() || sg.MenuWorldSimulation.this.isNonCollidingBlockModel(nextState, mutablePosition));
               if (hasVisibleModel
                  && (stateChanged || exposedNewState)
                  && !previousState.hasBlockEntity()
                  && !nextState.hasBlockEntity()) {
                  this.createShard(
                     mutablePosition.immutable(),
                     previousState,
                     nextState,
                     brightness,
                     updateMillis
                  );
                  createdShardCount++;
               } else if (!nextState.isAir()) {
                  coveredByNonemptyBlock = true;
               }

               if (previousState.isSolidRender()
                  || nextState.isSolidRender()
                  || !previousState.getFluidState().isEmpty()
                  || !nextState.getFluidState().isEmpty()) {
                  break;
               }
            }
         } else {
            sg.MenuWorldSimulation.this.applySeasonColumn(columnX, columnZ, this.targetSeason);
         }
      }

      void createShard(
         BlockPos position,
         BlockState previousState,
         BlockState nextState,
         Brightness brightness,
         long updateMillis
      ) {
         RandomSource randomSource = sg.MenuWorldSimulation.this.random;
         double relativeX = position.getX() + SHARD_BLOCK_CENTER_X - this.originX;
         double relativeZ = position.getZ() + SHARD_BLOCK_CENTER_Z - this.originZ;
         double radialDistance = Math.sqrt(
            relativeX * relativeX + relativeZ * relativeZ
         );
         float radialX = (float)(
            radialDistance > SHARD_DIRECTION_X_MIN_RADIUS ? relativeX / radialDistance : sg.MenuWorldSimulation.this.forwardX
         );
         float radialZ = (float)(
            radialDistance > SHARD_DIRECTION_Z_MIN_RADIUS ? relativeZ / radialDistance : sg.MenuWorldSimulation.this.forwardZ
         );
         sg.MenuWorldSimulation.SeasonWave.BlockShard shard = new sg.MenuWorldSimulation.SeasonWave.BlockShard(
            position,
            nextState,
            brightness,
            updateMillis,
            radialX,
            radialZ,
            sg.MenuWorldSimulation.hasBlockModel(nextState)
         );
         if (sg.MenuWorldSimulation.hasBlockModel(previousState)) {
            shard.outgoingDisplay = sg.MenuWorldSimulation.this.createBlockDisplay(position, previousState, brightness);
            this.activeDisplays++;
            if (randomSource.nextInt(3) == 0) {
               sg.MenuWorldSimulation.this.level
                  .addParticle(
                     new BlockParticleOption(ParticleTypes.BLOCK, previousState),
                     true,
                     false,
                     position.getX() + randomSource.nextDouble(),
                     position.getY() + 1.0,
                     position.getZ() + randomSource.nextDouble(),
                     radialX * SHARD_BLOCK_PARTICLE_VELOCITY_X,
                     SHARD_BLOCK_PARTICLE_VELOCITY_Y,
                     radialZ * SHARD_BLOCK_PARTICLE_VELOCITY_Z
                  );
            }
         }

         if (shard.incomingActive) {
            this.activeDisplays++;
            sg.MenuWorldSimulation.this.level
               .setBlock(position, sg.MenuWorldSimulation.hasBlockModel(previousState) ? Blocks.AIR.defaultBlockState() : previousState, 18);
         }

         this.shards.add(shard);
      }

      SeasonWave(sg.MenuWorldSeason previousSeason, sg.MenuWorldSeason nextSeason, Vec3 waveOrigin, boolean keepOriginColumn) {
         this.previousSeason = previousSeason;
         this.targetSeason = nextSeason;
         this.originX = waveOrigin.x;
         this.originY = waveOrigin.y;
         this.originZ = waveOrigin.z;
         this.preserveOriginColumn = keepOriginColumn;
         this.columns = sg.MenuWorldSimulation.this.seasonColumns();
         this.sortedColumnDistances = new long[this.columns.length];

         for (int columnIndex = 0; columnIndex < this.columns.length; columnIndex++) {
            double relativeColumnX = BlockPos.getX(this.columns[columnIndex]) + SORTED_COLUMN_CENTER_X - this.originX;
            double relativeColumnZ = BlockPos.getZ(this.columns[columnIndex]) + SORTED_COLUMN_CENTER_Z - this.originZ;
            this.sortedColumnDistances[columnIndex] = (long)(
                     Math.sqrt(relativeColumnX * relativeColumnX + relativeColumnZ * relativeColumnZ)
                        * SORTED_COLUMN_DISTANCE_ENCODING_SCALE
                  )
                  << 32
               | columnIndex;
         }

         Arrays.sort(this.sortedColumnDistances);
         this.maxRadius = this.sortedColumnDistances.length == 0 ? 0.0 : (this.sortedColumnDistances[this.sortedColumnDistances.length - 1] >>> 32) / MAX_COLUMN_RADIUS_DECODING_SCALE;
         long[] packedChunks = sg.MenuWorldSimulation.this.chunkPositions();
         long[] sortedChunkDistances = new long[packedChunks.length];
         double[] nearDistances = new double[packedChunks.length];
         double[] farDistances = new double[packedChunks.length];

         for (int chunkIndex = 0; chunkIndex < packedChunks.length; chunkIndex++) {
            double chunkMinimumX = ChunkPos.getX(packedChunks[chunkIndex]) * CHUNK_ORIGIN_X_BLOCKS;
            double chunkMinimumZ = ChunkPos.getZ(packedChunks[chunkIndex]) * CHUNK_ORIGIN_Z_BLOCKS;
            double nearXDistance = Math.max(
               0.0, Math.max(chunkMinimumX - this.originX, this.originX - (chunkMinimumX + CHUNK_NEAR_X_EXTENT))
            );
            double nearZDistance = Math.max(
               0.0, Math.max(chunkMinimumZ - this.originZ, this.originZ - (chunkMinimumZ + CHUNK_NEAR_Z_EXTENT))
            );
            double farXDistance = Math.max(
               Math.abs(chunkMinimumX - this.originX), Math.abs(chunkMinimumX + CHUNK_FAR_X_EXTENT - this.originX)
            );
            double farZDistance = Math.max(
               Math.abs(chunkMinimumZ - this.originZ), Math.abs(chunkMinimumZ + CHUNK_FAR_Z_EXTENT - this.originZ)
            );
            nearDistances[chunkIndex] = Math.sqrt(
               nearXDistance * nearXDistance + nearZDistance * nearZDistance
            );
            farDistances[chunkIndex] = Math.sqrt(
               farXDistance * farXDistance + farZDistance * farZDistance
            );
            sortedChunkDistances[chunkIndex] = (long)(nearDistances[chunkIndex] * CHUNK_DISTANCE_ENCODING_SCALE) << 32
               | chunkIndex;
         }

         Arrays.sort(sortedChunkDistances);
         this.chunks = new long[packedChunks.length];
         this.chunkNearDistances = new double[packedChunks.length];
         this.chunkFarDistances = new double[packedChunks.length];

         for (int sortedIndex = 0; sortedIndex < packedChunks.length; sortedIndex++) {
            int sourceChunkIndex = (int)sortedChunkDistances[sortedIndex];
            this.chunks[sortedIndex] = packedChunks[sourceChunkIndex];
            this.chunkNearDistances[sortedIndex] = nearDistances[sourceChunkIndex];
            this.chunkFarDistances[sortedIndex] = farDistances[sourceChunkIndex];
         }

         this.chunkUpdateMillis = new long[packedChunks.length];
         this.chunkComplete = new boolean[packedChunks.length];
         this.spawnInitialBurst();
      }

      void spawnInitialBurst() {
         ClientLevel clientLevel = sg.MenuWorldSimulation.this.level;
         RandomSource randomSource = sg.MenuWorldSimulation.this.random;
         double burstY = this.originY + 1.0;
         clientLevel.addParticle(ParticleTypes.SONIC_BOOM, true, false, this.originX, burstY, this.originZ, 0.0, 0.0, 0.0);
         clientLevel.addParticle(ParticleTypes.FLASH, true, false, this.originX, burstY, this.originZ, 0.0, 0.0, 0.0);

         for (int cloudIndex = 0; cloudIndex < 48; cloudIndex++) {
            double ringAngle = cloudIndex * INITIAL_BURST_ANGLE_STEP_RADIANS;
            double radialX = Math.cos(ringAngle);
            double radialZ = Math.sin(ringAngle);
            clientLevel.addParticle(
               ParticleTypes.CLOUD,
               true,
               false,
               this.originX + radialX * INITIAL_CLOUD_BURST_OFFSET_X,
               this.originY + INITIAL_CLOUD_BURST_OFFSET_Y,
               this.originZ + radialZ * INITIAL_CLOUD_BURST_OFFSET_Z,
               radialX * INITIAL_CLOUD_BURST_VELOCITY_X,
               INITIAL_CLOUD_BURST_VELOCITY_Y,
               radialZ * INITIAL_CLOUD_BURST_VELOCITY_Z
            );
         }

         for (int sparkIndex = 0; sparkIndex < 24; sparkIndex++) {
            clientLevel.addParticle(
               ParticleTypes.ELECTRIC_SPARK,
               true,
               false,
               this.originX,
               burstY,
               this.originZ,
               randomSource.nextGaussian() * INITIAL_SPARK_BURST_GAUSSIAN_X,
               randomSource.nextDouble() * INITIAL_SPARK_BURST_RANDOM_Y,
               randomSource.nextGaussian() * INITIAL_SPARK_BURST_GAUSSIAN_Z
            );
         }

         sg.MenuWorldSimulation.playSound(SoundEvents.WARDEN_SONIC_BOOM, SONIC_BOOM_PITCH, SONIC_BOOM_VOLUME);
         sg.MenuWorldSimulation.playSound(SoundEvents.BEACON_ACTIVATE, BEACON_ACTIVATION_PITCH, BEACON_ACTIVATION_VOLUME);
         sg.MenuWorldSimulation.playSound(SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), WIND_CHARGE_PITCH, WIND_CHARGE_VOLUME);
      }

      private final class BlockShard {
         final BlockPos position;
         final BlockState targetState;
         final Brightness brightness;
         final long startedAtMillis;
         final float radialX;
         final float radialZ;
         final long outgoingDurationMillis;
         final Vector3f outgoingRotationAxis;
         final float outgoingAngle;
         final long incomingDelayMillis;
         final long incomingDurationMillis;
         final Vector3f incomingOffset;
         final Vector3f incomingRotationAxis;
         final float incomingAngle;
         Display.BlockDisplay outgoingDisplay;
         Display.BlockDisplay incomingDisplay;
         boolean incomingActive;
         long placedAtMillis;
         private static final long UNPLACED_BLOCK_MILLIS = -1L;
         private static final long BASE_OUTGOING_DURATION_MILLIS = 850L;
         private static final float OUTGOING_ROTATION_AXIS_GAUSSIAN_X = 0.35F;
         private static final float OUTGOING_ROTATION_AXIS_GAUSSIAN_Y = 0.35F;
         private static final float OUTGOING_ROTATION_AXIS_GAUSSIAN_Z = 0.35F;
         private static final float OUTGOING_ROTATION_PI = (float) Math.PI;
         private static final float BASE_OUTGOING_ROTATION_PI_FACTOR = 1.4F;
         private static final float RANDOM_OUTGOING_ROTATION_PI_RANGE = 2.2F;
         private static final long BASE_INCOMING_DELAY_MILLIS = 120L;
         private static final long BASE_INCOMING_DURATION_MILLIS = 480L;
         private static final float BASE_INCOMING_HEIGHT = 2.4F;
         private static final float RANDOM_INCOMING_HEIGHT_RANGE = 2.6F;
         private static final float BASE_INCOMING_RADIAL_DISTANCE = 0.6F;
         private static final float RANDOM_INCOMING_RADIAL_RANGE = 1.8F;
         private static final float INCOMING_LATERAL_GAUSSIAN_SCALE = 0.8F;
         private static final float INCOMING_ROTATION_AXIS_Y_BIAS = 0.01F;
         private static final float INCOMING_ROTATION_PI = (float) Math.PI;
         private static final float BASE_INCOMING_ROTATION_PI_FACTOR = 1.2F;
         private static final float RANDOM_INCOMING_ROTATION_PI_RANGE = 1.2F;
         private static final double FINISHED_OUTGOING_PARTICLE_CENTER_X = 0.5;
         private static final float FINISHED_OUTGOING_PARTICLE_RADIAL_X = 2.1F;
         private static final double FINISHED_OUTGOING_PARTICLE_CENTER_Z = 0.5;
         private static final float FINISHED_OUTGOING_PARTICLE_RADIAL_Z = 2.1F;
         private static final double FINISHED_OUTGOING_PARTICLE_HEIGHT = 4.5;
         private static final double FINISHED_OUTGOING_PARTICLE_VELOCITY_Y = 0.02;
         private static final float OUTGOING_RADIAL_LINEAR_COEFFICIENT = 0.5F;
         private static final float OUTGOING_RADIAL_QUADRATIC_COEFFICIENT = 1.6F;
         private static final float OUTGOING_HEIGHT_EASING_COEFFICIENT = 1.3F;
         private static final float OUTGOING_HEIGHT_QUADRATIC_COEFFICIENT = 2.7F;
         private static final float OUTGOING_DISPLAY_INITIAL_SCALE = 1.01F;
         private static final float OUTGOING_DISPLAY_SHRINK_START = 0.3F;
         private static final float INCOMING_DISPLAY_INITIAL_SCALE = 0.3F;
         private static final float INCOMING_DISPLAY_SCALE_RANGE = 0.702F;
         private static final long PLACED_DISPLAY_HOLD_MILLIS = 160L;
         private static final float PLACED_DISPLAY_SCALE = 1.002F;
         private static final double PLACED_BLOCK_PARTICLE_CENTER_X = 0.5;
         private static final double PLACED_BLOCK_PARTICLE_HEIGHT = 1.1;
         private static final double PLACED_BLOCK_PARTICLE_CENTER_Z = 0.5;
         private static final float PLACED_BLOCK_PARTICLE_GAUSSIAN_X = 0.05F;
         private static final double PLACED_BLOCK_PARTICLE_VELOCITY_Y = 0.06;
         private static final float PLACED_BLOCK_PARTICLE_GAUSSIAN_Z = 0.05F;

         boolean updateAndIsFinished(long updateMillis) {
            long elapsedMillis = updateMillis - this.startedAtMillis;
            if (this.outgoingDisplay != null) {
               float outgoingProgress = (float)elapsedMillis / (float)this.outgoingDurationMillis;
               if (outgoingProgress >= 1.0F) {
                  double endParticleX = this.position.getX() + FINISHED_OUTGOING_PARTICLE_CENTER_X + this.radialX * FINISHED_OUTGOING_PARTICLE_RADIAL_X;
                  double endParticleZ = this.position.getZ() + FINISHED_OUTGOING_PARTICLE_CENTER_Z + this.radialZ * FINISHED_OUTGOING_PARTICLE_RADIAL_Z;
                  sg.MenuWorldSimulation.this.level
                     .addParticle(
                        ParticleTypes.END_ROD, true, false, endParticleX, this.position.getY() + FINISHED_OUTGOING_PARTICLE_HEIGHT, endParticleZ, 0.0, FINISHED_OUTGOING_PARTICLE_VELOCITY_Y, 0.0
                     );
                  this.removeDisplay(this.outgoingDisplay);
                  this.outgoingDisplay = null;
               } else {
                  float radialOffset = OUTGOING_RADIAL_LINEAR_COEFFICIENT * outgoingProgress + OUTGOING_RADIAL_QUADRATIC_COEFFICIENT * outgoingProgress * outgoingProgress;
                  float verticalOffset = OUTGOING_HEIGHT_EASING_COEFFICIENT * (1.0F - (1.0F - outgoingProgress) * (1.0F - outgoingProgress))
                     + OUTGOING_HEIGHT_QUADRATIC_COEFFICIENT * outgoingProgress * outgoingProgress;
                  Quaternionf outgoingRotation = new Quaternionf().rotationAxis(this.outgoingAngle * outgoingProgress, this.outgoingRotationAxis);
                  float outgoingScale = OUTGOING_DISPLAY_INITIAL_SCALE * (1.0F - sg.MenuWorldSimulation.smoothstep(OUTGOING_DISPLAY_SHRINK_START, 1.0F, outgoingProgress));
                  sg.MenuWorldSimulation.transformBlockDisplay(
                     this.outgoingDisplay,
                     this.radialX * radialOffset,
                     verticalOffset,
                     this.radialZ * radialOffset,
                     outgoingRotation,
                     outgoingScale
                  );
               }
            }

            if (this.incomingActive) {
               long incomingElapsedMillis = elapsedMillis - this.incomingDelayMillis;
               if (incomingElapsedMillis >= 0L) {
                  if (this.placedAtMillis < 0L) {
                     if (this.incomingDisplay == null) {
                        this.incomingDisplay = sg.MenuWorldSimulation.this.createBlockDisplay(this.position, this.targetState, this.brightness);
                     }

                     float incomingProgress = Math.min(1.0F, (float)incomingElapsedMillis / (float)this.incomingDurationMillis);
                     float remainingOffsetFactor = 1.0F - sg.MenuWorldSimulation.easeOutCubic(incomingProgress);
                     float remainingRotationFactor = 1.0F - sg.MenuWorldSimulation.easeOutQuart(incomingProgress);
                     Quaternionf incomingRotation = new Quaternionf().rotationAxis(this.incomingAngle * remainingRotationFactor, this.incomingRotationAxis);
                     float incomingScale = INCOMING_DISPLAY_INITIAL_SCALE + INCOMING_DISPLAY_SCALE_RANGE * (1.0F - remainingOffsetFactor);
                     sg.MenuWorldSimulation.transformBlockDisplay(
                        this.incomingDisplay,
                        this.incomingOffset.x * remainingOffsetFactor,
                        this.incomingOffset.y * remainingOffsetFactor,
                        this.incomingOffset.z * remainingOffsetFactor,
                        incomingRotation,
                        incomingScale
                     );
                     if (incomingProgress >= 1.0F) {
                        this.placeTargetBlock(updateMillis);
                     }
                  } else if (updateMillis - this.placedAtMillis >= PLACED_DISPLAY_HOLD_MILLIS) {
                     this.removeDisplay(this.incomingDisplay);
                     this.incomingDisplay = null;
                     this.incomingActive = false;
                  }
               }
            }

            return this.outgoingDisplay == null && !this.incomingActive;
         }

         void placeTargetBlock(long updateMillis) {
            this.placedAtMillis = updateMillis;
            sg.MenuWorldSimulation.this.level.setBlock(this.position, this.targetState, 18);
            sg.MenuWorldSimulation.transformBlockDisplay(this.incomingDisplay, 0.0F, 0.0F, 0.0F, new Quaternionf(), PLACED_DISPLAY_SCALE);
            if (sg.MenuWorldSimulation.this.random.nextInt(3) == 0) {
               sg.MenuWorldSimulation.this.level
                  .addParticle(
                     sg.MenuWorldSimulation.this.seasonParticle(sg.MenuWorldSimulation.SeasonWave.this.targetSeason),
                     true,
                     false,
                     this.position.getX() + PLACED_BLOCK_PARTICLE_CENTER_X,
                     this.position.getY() + PLACED_BLOCK_PARTICLE_HEIGHT,
                     this.position.getZ() + PLACED_BLOCK_PARTICLE_CENTER_Z,
                     sg.MenuWorldSimulation.this.gaussian(PLACED_BLOCK_PARTICLE_GAUSSIAN_X),
                     PLACED_BLOCK_PARTICLE_VELOCITY_Y,
                     sg.MenuWorldSimulation.this.gaussian(PLACED_BLOCK_PARTICLE_GAUSSIAN_Z)
                  );
            }
         }

         BlockShard(
            BlockPos blockPosition,
            BlockState requestedState,
            Brightness lightBrightness,
            long startMillis,
            float outwardX,
            float outwardZ,
            boolean createIncomingDisplay
         ) {
            this.placedAtMillis = UNPLACED_BLOCK_MILLIS;
            RandomSource randomSource = sg.MenuWorldSimulation.this.random;
            this.position = blockPosition;
            this.targetState = requestedState;
            this.brightness = lightBrightness;
            this.startedAtMillis = startMillis;
            this.radialX = outwardX;
            this.radialZ = outwardZ;
            this.incomingActive = createIncomingDisplay;
            this.outgoingDurationMillis = BASE_OUTGOING_DURATION_MILLIS + randomSource.nextInt(450);
            this.outgoingRotationAxis = new Vector3f(
                  -outwardZ + sg.MenuWorldSimulation.this.gaussian(OUTGOING_ROTATION_AXIS_GAUSSIAN_X),
                  sg.MenuWorldSimulation.this.gaussian(OUTGOING_ROTATION_AXIS_GAUSSIAN_Y),
                  outwardX + sg.MenuWorldSimulation.this.gaussian(OUTGOING_ROTATION_AXIS_GAUSSIAN_Z)
               )
               .normalize();
            this.outgoingAngle = OUTGOING_ROTATION_PI * (BASE_OUTGOING_ROTATION_PI_FACTOR + randomSource.nextFloat() * RANDOM_OUTGOING_ROTATION_PI_RANGE);
            this.incomingDelayMillis = BASE_INCOMING_DELAY_MILLIS + randomSource.nextInt(260);
            this.incomingDurationMillis = BASE_INCOMING_DURATION_MILLIS + randomSource.nextInt(240);
            float verticalOffset = BASE_INCOMING_HEIGHT + randomSource.nextFloat() * RANDOM_INCOMING_HEIGHT_RANGE;
            float radialOffset = BASE_INCOMING_RADIAL_DISTANCE + randomSource.nextFloat() * RANDOM_INCOMING_RADIAL_RANGE;
            float lateralOffset = sg.MenuWorldSimulation.this.gaussian(INCOMING_LATERAL_GAUSSIAN_SCALE);
            this.incomingOffset = new Vector3f(
               outwardX * radialOffset - outwardZ * lateralOffset,
               verticalOffset,
               outwardZ * radialOffset + outwardX * lateralOffset
            );
            this.incomingRotationAxis = new Vector3f(sg.MenuWorldSimulation.this.gaussian(1.0F), sg.MenuWorldSimulation.this.gaussian(1.0F) + INCOMING_ROTATION_AXIS_Y_BIAS, sg.MenuWorldSimulation.this.gaussian(1.0F)).normalize();
            this.incomingAngle = INCOMING_ROTATION_PI * (BASE_INCOMING_ROTATION_PI_FACTOR + randomSource.nextFloat() * RANDOM_INCOMING_ROTATION_PI_RANGE);
         }

         private void removeDisplay(Display.BlockDisplay blockDisplay) {
            if (blockDisplay != null) {
               sg.MenuWorldSimulation.this.level.removeEntity(blockDisplay.getId(), Entity.RemovalReason.DISCARDED);
               sg.MenuWorldSimulation.SeasonWave.this.activeDisplays--;
            }
         }
      }
   }
}
