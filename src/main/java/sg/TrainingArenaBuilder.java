package sg;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class TrainingArenaBuilder {
   private static final int ДI = 1;
   private static final int ДК = 2;
   private static final double кю = 2.4;
   private static final int Д4 = 14;
   private static final int Дц = 5;
   private static final int Да = 14;
   private static final int До = 6000;
   private static final int Де = 18;
   private final AABB arenaBounds;
   private final AABB lobbyBounds;
   private final AABB doorwayBounds;
   private final Vec3 origin;
   private final Vec3 arenaCenter;
   private final Map<BlockPos, BlockState> originalBlocks = new HashMap<>();
   private final List<BlockPos> doorwayFloorPositions = new ArrayList<>();
   private final List<Vec3> pillarBasePositions = new ArrayList<>();
   private final List<BlockPos> queuedPositions = new ArrayList<>();
   private final List<BlockState> queuedStates = new ArrayList<>();
   private int buildIndex;
   private int skippedBlockCount;
   private int placedBlockCount;
   private long buildTimeNanos;
   private final Direction forwardDirection;
   private final int doorwayMinAcross;
   private final int doorwayMaxAcross;
   private ClientLevel level;
   private static final double DOORWAY_HEIGHT = 2.4;
   private static final double FORWARD_X_AXIS_THRESHOLD = 0.5;
   private static final double DOORWAY_X_AXIS_THRESHOLD = 0.5;
   private static final double LOBBY_PADDING_X = 0.35;
   private static final double LOBBY_PADDING_Y = 0.6;
   private static final double LOBBY_PADDING_Z = 0.35;
   private static final double ARENA_ACTIVE_PADDING_Y = 2.0;
   private static final double DOORWAY_ACTIVE_PADDING_X = 1.5;
   private static final double DOORWAY_ACTIVE_PADDING_Y = 1.5;
   private static final double DOORWAY_ACTIVE_PADDING_Z = 1.5;
   private static final double NANOS_PER_MILLISECOND = 1000000.0;
   private static final long PILLAR_X_NOISE_SEED = 7L;
   private static final double PILLAR_X_JITTER_RANGE = 5.0;
   private static final long PILLAR_Z_NOISE_SEED = 11L;
   private static final double PILLAR_Z_JITTER_RANGE = 5.0;
   private static final long PILLAR_HEIGHT_NOISE_SEED = 13L;
   private static final double PILLAR_HEIGHT_VARIATION = 4.0;
   private static final double PILLAR_CENTER_X_OFFSET = 0.5;
   private static final double PILLAR_CENTER_Z_OFFSET = 0.5;
   private static final double CLEAR_SPAWN_RADIUS = 14.0;
   private static final double ORIGIN_DISTANCE_CENTER_X_OFFSET = 0.5;
   private static final double ORIGIN_DISTANCE_CENTER_Z_OFFSET = 0.5;
   private static final double ARENA_DISTANCE_CENTER_X_OFFSET = 0.5;
   private static final double ARENA_DISTANCE_CENTER_Z_OFFSET = 0.5;
   private static final double DOORWAY_TERRAIN_CLEAR_PADDING_X = 3.0;
   private static final double DOORWAY_TERRAIN_CLEAR_PADDING_Y = 8.0;
   private static final double DOORWAY_TERRAIN_CLEAR_PADDING_Z = 3.0;
   private static final double TERRAIN_BLOCK_CENTER_X_OFFSET = 0.5;
   private static final double TERRAIN_BLOCK_CENTER_Y_OFFSET = 0.5;
   private static final double TERRAIN_BLOCK_CENTER_Z_OFFSET = 0.5;
   private static final double COARSE_NOISE_WEIGHT = 0.65;
   private static final long FINE_NOISE_SEED = 5L;
   private static final double FINE_NOISE_WEIGHT = 0.35;
   private static final double TERRAIN_FADE_DISTANCE = 8.0;
   private static final double TERRAIN_HEIGHT_SCALE = 5.0;
   private static final double TERRAIN_CLEAR_RADIUS = 14.0;
   private static final double NOISE_X_SMOOTHSTEP_BASE = 3.0;
   private static final double NOISE_X_SMOOTHSTEP_SCALE = 2.0;
   private static final double NOISE_Z_SMOOTHSTEP_BASE = 3.0;
   private static final double NOISE_Z_SMOOTHSTEP_SCALE = 2.0;
   private static final long HASH_X_MULTIPLIER = -7046029254386353131L;
   private static final long HASH_Z_MULTIPLIER = -4417276706812531889L;
   private static final long HASH_SEED_MULTIPLIER = 1609587929392839161L;
   private static final long HASH_AVALANCHE_MULTIPLIER = -49064778989728563L;
   private static final double NOISE_UNIT_DIVISOR = 9.007199E15F;

   public AABB arenaBounds() {
      return this.arenaBounds;
   }

   TrainingArenaBuilder(
      Vec3 origin,
      Vec3 forward,
      Vec3 sideways,
      double arenaHalfWidth,
      double arenaLength,
      double entryOffset,
      double arenaHeight,
      double lobbyLength,
      double lobbyHalfWidth,
      double lobbyHeight
   ) {
      this.origin = origin;
      this.arenaBounds = orientedBounds(
         origin,
         forward,
         sideways,
         -entryOffset,
         arenaLength,
         arenaHalfWidth,
         arenaHeight
      );
      this.lobbyBounds = orientedBounds(
         origin,
         forward,
         sideways,
         -entryOffset - lobbyLength,
         -entryOffset,
         lobbyHalfWidth,
         lobbyHeight
      );
      this.doorwayBounds = orientedBounds(origin, forward, sideways, -entryOffset - 1.0, -entryOffset + 1.0, 1.0, DOORWAY_HEIGHT);
      this.arenaCenter = this.arenaBounds.getCenter();
      this.forwardDirection = (Math.abs(forward.x) > FORWARD_X_AXIS_THRESHOLD
            ? (forward.x > 0.0 ? Direction.WEST : Direction.EAST)
            : (forward.z > 0.0 ? Direction.NORTH : Direction.SOUTH))
         .getOpposite();
      boolean forwardAlongX = Math.abs(forward.x) > DOORWAY_X_AXIS_THRESHOLD;
      double doorwayAcrossCenter = forwardAlongX ? this.doorwayBounds.getCenter().z : this.doorwayBounds.getCenter().x;
      this.doorwayMinAcross = (int)Math.floor(doorwayAcrossCenter) - 1;
      this.doorwayMaxAcross = this.doorwayMinAcross + 2;
   }

   void buildBatch(ClientLevel level) {
      long startedAtNanos = System.nanoTime();

      for (int batchEnd = Math.min(this.queuedPositions.size(), this.buildIndex + 6000); this.buildIndex < batchEnd; this.buildIndex++) {
         BlockPos position = this.queuedPositions.get(this.buildIndex);
         if (!isChunkLoaded(level, position)) {
            this.skippedBlockCount++;
         } else {
            this.originalBlocks.putIfAbsent(position, level.getBlockState(position));
            level.setBlock(position, this.queuedStates.get(this.buildIndex), 18);
            this.placedBlockCount++;
         }
      }

      this.buildTimeNanos = this.buildTimeNanos + (System.nanoTime() - startedAtNanos);
      if (this.buildIndex >= this.queuedPositions.size() && this.doorwayFloorPositions.isEmpty()) {
         this.placeDoorwayFloor(level);
      }
   }

   public List<BlockPos> doorwayFloorPositions() {
      return this.doorwayFloorPositions;
   }

   boolean restoreBatch(ClientLevel level) {
      Iterator<Entry<BlockPos, BlockState>> iterator = this.originalBlocks.entrySet().iterator();

      for (int restoredCount = 0; restoredCount < 6000 && iterator.hasNext(); restoredCount++) {
         Entry<BlockPos, BlockState> entry = iterator.next();
         level.setBlock(entry.getKey(), entry.getValue(), 18);
         iterator.remove();
      }

      if (!this.originalBlocks.isEmpty()) {
         return false;
      }

      this.queuedPositions.clear();
      this.queuedStates.clear();
      this.doorwayFloorPositions.clear();
      this.pillarBasePositions.clear();
      this.buildIndex = 0;
      this.skippedBlockCount = 0;
      this.placedBlockCount = 0;
      this.buildTimeNanos = 0L;
      return true;
   }

   public boolean containsActiveArea(Vec3 position) {
      return this.arenaBounds.inflate(1.0, ARENA_ACTIVE_PADDING_Y, 1.0).contains(position)
         || this.lobbyBounds.inflate(1.0, 1.0, 1.0).contains(position)
         || this.doorwayBounds.inflate(DOORWAY_ACTIVE_PADDING_X, DOORWAY_ACTIVE_PADDING_Y, DOORWAY_ACTIVE_PADDING_Z).contains(position);
   }

   private static double hashNoise(int x, int z, long seed) {
      long hash = x * HASH_X_MULTIPLIER ^ z * HASH_Z_MULTIPLIER ^ seed * HASH_SEED_MULTIPLIER;
      hash ^= hash >>> 33;
      hash *= HASH_AVALANCHE_MULTIPLIER;
      hash ^= hash >>> 33;
      return (hash >>> 11) / NOISE_UNIT_DIVISOR;
   }

   private boolean isClearSpawnZone(int x, int z) {
      return this.nearestSpawnCenterDistance(x, z) < CLEAR_SPAWN_RADIUS;
   }

   private void placeDoorwayFloor(ClientLevel level) {
      BlockState floorState = Blocks.DEEPSLATE_TILE_SLAB.defaultBlockState();
      int floorY = (int)Math.floor(this.arenaBounds.minY);
      boolean forwardAlongZ = this.forwardDirection == Direction.NORTH || this.forwardDirection == Direction.SOUTH;
      int doorwayForwardCenter = (int)Math.floor(forwardAlongZ ? this.doorwayBounds.getCenter().z : this.doorwayBounds.getCenter().x);

      for (int acrossOffset = 0; acrossOffset < 2; acrossOffset++) {
         int across = this.doorwayMinAcross + acrossOffset;

         for (int forwardOffset = -1; forwardOffset <= 1; forwardOffset++) {
            BlockPos position = forwardAlongZ
               ? new BlockPos(across, floorY, doorwayForwardCenter + forwardOffset)
               : new BlockPos(doorwayForwardCenter + forwardOffset, floorY, across);
            this.placeImmediate(level, position, floorState);
            this.doorwayFloorPositions.add(position);
         }
      }
   }

   public int queuedBlockCount() {
      return this.queuedPositions.size();
   }

   private static AABB orientedBounds(
      Vec3 origin,
      Vec3 forward,
      Vec3 sideways,
      double startForward,
      double endForward,
      double halfWidth,
      double height
   ) {
      double firstX = origin.x
         + forward.x * startForward
         + sideways.x * halfWidth;
      double secondX = origin.x
         + forward.x * endForward
         - sideways.x * halfWidth;
      double firstZ = origin.z
         + forward.z * startForward
         + sideways.z * halfWidth;
      double secondZ = origin.z
         + forward.z * endForward
         - sideways.z * halfWidth;
      return new AABB(
         Math.min(firstX, secondX),
         origin.y,
         Math.min(firstZ, secondZ),
         Math.max(firstX, secondX),
         origin.y + height,
         Math.max(firstZ, secondZ)
      );
   }

   private void queueArenaLayout(ClientLevel level) {
      BlockState floorState = Blocks.DEEPSLATE_TILES.defaultBlockState();
      BlockState terrainState = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
      BlockState wallState = Blocks.DEEPSLATE_BRICKS.defaultBlockState();
      BlockState ceilingState = Blocks.DEEPSLATE.defaultBlockState();
      BlockState lightState = Blocks.SEA_LANTERN.defaultBlockState();
      BlockState airState = Blocks.AIR.defaultBlockState();
      int minX = (int)Math.floor(this.arenaBounds.minX);
      int maxX = (int)Math.ceil(this.arenaBounds.maxX) - 1;
      int minZ = (int)Math.floor(this.arenaBounds.minZ);
      int maxZ = (int)Math.ceil(this.arenaBounds.maxZ) - 1;
      int floorY = (int)Math.floor(this.arenaBounds.minY);
      int ceilingY = (int)Math.ceil(this.arenaBounds.maxY);
      int width = maxX - minX + 1;
      int depth = maxZ - minZ + 1;
      int[] heights = new int[width * depth];

      for (int x = minX;
         x <= maxX;
         x++
      ) {
         for (int z = minZ;
            z <= maxZ;
            z++
         ) {
            heights[x
               - minX
               + (z - minZ) * width] = this.terrainHeight(
               x, z
            );
         }
      }

      for (int smoothingPass = 0; smoothingPass < 6; smoothingPass++) {
         for (int x = minX;
            x <= maxX;
            x++
         ) {
            for (int z = minZ;
               z <= maxZ;
               z++
            ) {
               int index = x
                  - minX
                  + (z - minZ) * width;
               int neighborMinHeight = heights[index];
               if (x > minX) {
                  neighborMinHeight = Math.min(neighborMinHeight, heights[index - 1]);
               }

               if (x < maxX) {
                  neighborMinHeight = Math.min(neighborMinHeight, heights[index + 1]);
               }

               if (z > minZ) {
                  neighborMinHeight = Math.min(
                     neighborMinHeight, heights[index - width]
                  );
               }

               if (z < maxZ) {
                  neighborMinHeight = Math.min(
                     neighborMinHeight, heights[index + width]
                  );
               }

               if (heights[index] > neighborMinHeight + 1) {
                  heights[index] = neighborMinHeight + 1;
               }
            }
         }
      }

      for (int x = minX;
         x <= maxX;
         x++
      ) {
         for (int z = minZ;
            z <= maxZ;
            z++
         ) {
            this.queueBlock(new BlockPos(x, floorY - 1, z), floorState);
            int height = heights[x
               - minX
               + (z - minZ) * width];

            for (int heightOffset = 0; heightOffset < height; heightOffset++) {
               this.queueBlock(
                  new BlockPos(x, floorY + heightOffset, z),
                  terrainState
               );
            }

            for (int clearHeightOffset = height;
               clearHeightOffset + floorY < ceilingY;
               clearHeightOffset++
            ) {
               BlockPos position = new BlockPos(
                  x, floorY + clearHeightOffset, z
               );
               if (!isChunkLoaded(level, position) || !level.getBlockState(position).isAir()) {
                  this.queueBlock(position, airState);
               }
            }
         }
      }

      for (int wallY = floorY - 1;
         wallY <= ceilingY;
         wallY++
      ) {
         for (int wallX = minX - 1;
            wallX <= maxX + 1;
            wallX++
         ) {
            for (int zWallOffset = 1; zWallOffset <= 1; zWallOffset++) {
               this.queueBlock(
                  new BlockPos(wallX, wallY, minZ - zWallOffset),
                  wallState
               );
               this.queueBlock(
                  new BlockPos(wallX, wallY, maxZ + zWallOffset),
                  wallState
               );
            }
         }

         for (int wallZ = minZ;
            wallZ <= maxZ;
            wallZ++
         ) {
            for (int xWallOffset = 1; xWallOffset <= 1; xWallOffset++) {
               this.queueBlock(
                  new BlockPos(minX - xWallOffset, wallY, wallZ),
                  wallState
               );
               this.queueBlock(
                  new BlockPos(maxX + xWallOffset, wallY, wallZ),
                  wallState
               );
            }
         }
      }

      for (int ceilingX = minX - 1;
         ceilingX <= maxX + 1;
         ceilingX++
      ) {
         for (int ceilingZ = minZ - 1;
            ceilingZ <= maxZ + 1;
            ceilingZ++
         ) {
            boolean lightPosition = Math.floorMod(ceilingX, 7) == 0 && Math.floorMod(ceilingZ, 7) == 0;
            this.queueBlock(
               new BlockPos(ceilingX, ceilingY, ceilingZ),
               lightPosition ? lightState : ceilingState
            );
         }
      }

      this.queuePillars(
         minX,
         maxX,
         minZ,
         maxZ,
         floorY,
         heights,
         width,
         terrainState,
         lightState
      );
      this.queueLobbyLayout(wallState, ceilingState, lightState, airState);
   }

   private double nearestSpawnCenterDistance(int x, int z) {
      double fromOriginX = x + ORIGIN_DISTANCE_CENTER_X_OFFSET - this.origin.x;
      double fromOriginZ = z + ORIGIN_DISTANCE_CENTER_Z_OFFSET - this.origin.z;
      double fromArenaCenterX = x + ARENA_DISTANCE_CENTER_X_OFFSET - this.arenaCenter.x;
      double fromArenaCenterZ = z + ARENA_DISTANCE_CENTER_Z_OFFSET - this.arenaCenter.z;
      return Math.sqrt(
         Math.min(
            fromOriginX * fromOriginX + fromOriginZ * fromOriginZ,
            fromArenaCenterX * fromArenaCenterX + fromArenaCenterZ * fromArenaCenterZ
         )
      );
   }

   public boolean isReady() {
      return this.isBuildComplete() && this.skippedBlockCount == 0;
   }

   public AABB lobbyBounds() {
      return this.lobbyBounds;
   }

   public int skippedBlockCount() {
      return this.skippedBlockCount;
   }

   public double buildTimeMillis() {
      return this.buildTimeNanos / NANOS_PER_MILLISECOND;
   }

   void start(ClientLevel level) {
      if (this.queuedPositions.isEmpty()) {
         this.level = level;
         this.placeSpawnPlatform(level);
         this.queueArenaLayout(level);
         this.buildBatch(level);
      }
   }

   private static double smoothNoise(int x, int z, int spacing, long seed) {
      int gridX = Math.floorDiv(x, spacing);
      int gridZ = Math.floorDiv(z, spacing);
      double blendX = (x - (double)gridX * spacing) / spacing;
      double blendZ = (z - (double)gridZ * spacing) / spacing;
      blendX = blendX * blendX * (NOISE_X_SMOOTHSTEP_BASE - NOISE_X_SMOOTHSTEP_SCALE * blendX);
      blendZ = blendZ * blendZ * (NOISE_Z_SMOOTHSTEP_BASE - NOISE_Z_SMOOTHSTEP_SCALE * blendZ);
      double noise00 = hashNoise(gridX, gridZ, seed);
      double noise10 = hashNoise(gridX + 1, gridZ, seed);
      double noise01 = hashNoise(gridX, gridZ + 1, seed);
      double noise11 = hashNoise(gridX + 1, gridZ + 1, seed);
      return (noise00 * (1.0 - blendX) + noise10 * blendX)
            * (1.0 - blendZ)
         + (noise01 * (1.0 - blendX) + noise11 * blendX)
            * blendZ;
   }

   private void placeSpawnPlatform(ClientLevel level) {
      BlockState floorState = Blocks.DEEPSLATE_TILES.defaultBlockState();
      int floorY = (int)Math.floor(this.arenaBounds.minY) - 1;
      int centerX = (int)Math.floor(this.origin.x);
      int centerZ = (int)Math.floor(this.origin.z);

      for (int x = centerX - 4;
         x <= centerX + 4;
         x++
      ) {
         for (int z = centerZ - 4;
            z <= centerZ + 4;
            z++
         ) {
            this.placeImmediate(
               level,
               new BlockPos(x, floorY, z),
               floorState
            );
         }
      }
   }

   public List<Vec3> pillarBasePositions() {
      return this.pillarBasePositions;
   }

   private void queuePillars(
      int minX,
      int maxX,
      int minZ,
      int maxZ,
      int floorY,
      int[] heights,
      int width,
      BlockState pillarState,
      BlockState lightState
   ) {
      for (int gridX = minX + 8;
         gridX < maxX - 6;
         gridX += 13
      ) {
         for (int gridZ = minZ + 8;
            gridZ < maxZ - 6;
            gridZ += 13
         ) {
            int pillarX = gridX + (int)(hashNoise(gridX, gridZ, PILLAR_X_NOISE_SEED) * PILLAR_X_JITTER_RANGE) - 2;
            int pillarZ = gridZ + (int)(hashNoise(gridX, gridZ, PILLAR_Z_NOISE_SEED) * PILLAR_Z_JITTER_RANGE) - 2;
            if (pillarX > minX
               && pillarX < maxX
               && pillarZ > minZ
               && pillarZ < maxZ
               && !this.isClearSpawnZone(pillarX, pillarZ)) {
               int pillarHeight = 3 + (int)(hashNoise(pillarX, pillarZ, PILLAR_HEIGHT_NOISE_SEED) * PILLAR_HEIGHT_VARIATION);
               int pillarBaseY = floorY
                  + heights[pillarX
                     - minX
                     + (pillarZ - minZ) * width];
               this.pillarBasePositions.add(new Vec3(pillarX + PILLAR_CENTER_X_OFFSET, pillarBaseY, pillarZ + PILLAR_CENTER_Z_OFFSET));

               for (int heightOffset = 0; heightOffset < pillarHeight; heightOffset++) {
                  this.queueBlock(
                     new BlockPos(pillarX, pillarBaseY + heightOffset, pillarZ),
                     heightOffset == pillarHeight - 1 ? lightState : pillarState
                  );
               }
            }
         }
      }
   }

   public float buildProgress() {
      return this.queuedPositions.isEmpty() ? 0.0F : Math.min(1.0F, (float)this.buildIndex / this.queuedPositions.size());
   }

   private int terrainHeight(int x, int z) {
      if (this.isClearSpawnZone(x, z)) {
         return 0;
      }

      if (this.doorwayBounds.inflate(DOORWAY_TERRAIN_CLEAR_PADDING_X, DOORWAY_TERRAIN_CLEAR_PADDING_Y, DOORWAY_TERRAIN_CLEAR_PADDING_Z).contains(x + TERRAIN_BLOCK_CENTER_X_OFFSET, this.doorwayBounds.minY + TERRAIN_BLOCK_CENTER_Y_OFFSET, z + TERRAIN_BLOCK_CENTER_Z_OFFSET)) {
         return 0;
      }

      double noise = smoothNoise(x, z, 14, 1L) * COARSE_NOISE_WEIGHT
         + smoothNoise(x, z, Math.max(2, 7), FINE_NOISE_SEED) * FINE_NOISE_WEIGHT;
      double distanceFade = Math.min(1.0, this.distanceFromClearSpawnZone(x, z) / TERRAIN_FADE_DISTANCE);
      return (int)Math.round(noise * TERRAIN_HEIGHT_SCALE * distanceFade);
   }

   private void placeImmediate(ClientLevel level, BlockPos position, BlockState state) {
      if (!isChunkLoaded(level, position)) {
         this.skippedBlockCount++;
      } else {
         this.originalBlocks.putIfAbsent(position.immutable(), level.getBlockState(position));
         level.setBlock(position, state, 18);
         this.placedBlockCount++;
      }
   }

   private static boolean isChunkLoaded(ClientLevel level, BlockPos position) {
      return level.getChunkSource()
         .hasChunk(SectionPos.blockToSectionCoord(position.getX()), SectionPos.blockToSectionCoord(position.getZ()));
   }

   public ClientLevel level() {
      return this.level;
   }

   public AABB doorwayBounds() {
      return this.doorwayBounds;
   }

   public boolean isBuildComplete() {
      return !this.queuedPositions.isEmpty() && this.buildIndex >= this.queuedPositions.size();
   }

   public int placedBlockCount() {
      return this.placedBlockCount;
   }

   private void queueLobbyLayout(BlockState floorState, BlockState ceilingState, BlockState lightState, BlockState airState) {
      int minX = (int)Math.floor(this.lobbyBounds.minX);
      int maxX = (int)Math.ceil(this.lobbyBounds.maxX) - 1;
      int minZ = (int)Math.floor(this.lobbyBounds.minZ);
      int maxZ = (int)Math.ceil(this.lobbyBounds.maxZ) - 1;
      int floorY = (int)Math.floor(this.lobbyBounds.minY);
      int ceilingY = (int)Math.ceil(this.lobbyBounds.maxY);

      for (int x = minX - 1;
         x <= maxX + 1;
         x++
      ) {
         for (int z = minZ - 1;
            z <= maxZ + 1;
            z++
         ) {
            this.queueBlock(new BlockPos(x, floorY - 1, z), floorState);
            this.queueBlock(
               new BlockPos(x, ceilingY, z),
               Math.floorMod(x + z, 5) == 0 ? lightState : ceilingState
            );
            boolean wallPosition = x < minX
               || x > maxX
               || z < minZ
               || z > maxZ;

            for (int y = floorY;
               y < ceilingY;
               y++
            ) {
               BlockPos position = new BlockPos(x, y, z);
               if (wallPosition) {
                  if (!this.isDoorwayOpening(x, z, y - floorY)) {
                     this.queueBlock(position, floorState);
                  }
               } else {
                  this.queueBlock(position, airState);
               }
            }
         }
      }
   }

   private void queueBlock(BlockPos position, BlockState state) {
      this.queuedPositions.add(position);
      this.queuedStates.add(state);
   }

   private boolean isDoorwayOpening(int x, int z, int heightOffset) {
      if (heightOffset >= 2) {
         return false;
      }

      boolean forwardAlongZ = this.forwardDirection == Direction.NORTH || this.forwardDirection == Direction.SOUTH;
      int across = forwardAlongZ ? x : z;
      int forward = forwardAlongZ ? z : x;
      int doorwayForwardCenter = (int)Math.floor(forwardAlongZ ? this.doorwayBounds.getCenter().z : this.doorwayBounds.getCenter().x);
      return across >= this.doorwayMinAcross
         && across < this.doorwayMaxAcross
         && Math.abs(forward - doorwayForwardCenter) <= 1;
   }

   private double distanceFromClearSpawnZone(int x, int z) {
      return Math.max(0.0, this.nearestSpawnCenterDistance(x, z) - TERRAIN_CLEAR_RADIUS);
   }

   public boolean containsLobby(Vec3 position) {
      return this.lobbyBounds.inflate(LOBBY_PADDING_X, LOBBY_PADDING_Y, LOBBY_PADDING_Z).contains(position);
   }
}
