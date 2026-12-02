package sg;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class TrainingCorridorBuilder {
   private static final int BLOCKS_PER_BATCH = 6000;
   private static final int BLOCK_UPDATE_FLAGS = 18;
   private final Vec3 origin;
   private final Vec3 forward;
   private final Vec3 right;
   private final double backwardLength;
   private final double forwardLength;
   private final double halfWidth;
   private final double height;
   private final AABB bounds;
   private final Map<BlockPos, BlockState> originalBlocks = new HashMap<>();
   private final List<BlockPos> plannedPositions = new ArrayList<>();
   private final List<BlockState> plannedStates = new ArrayList<>();
   private int nextBlockIndex;
   private int skippedBlocks;
   private ClientLevel level;
   private static final double CONTAINMENT_VERTICAL_PADDING = 1.5;
   private static final double ENTRANCE_FORWARD_LIMIT = 2.0;
   private static final double BOUNDS_MIN_X_PADDING = 0.5;
   private static final double BOUNDS_MIN_Y_PADDING = 0.5;
   private static final double BOUNDS_MIN_Z_PADDING = 0.5;
   private static final double BOUNDS_MAX_X_PADDING = 0.5;
   private static final double BOUNDS_MAX_Z_PADDING = 0.5;

   private void queueBlock(BlockPos position, BlockState state) {
      this.plannedPositions.add(position);
      this.plannedStates.add(state);
   }

   public float progress() {
      return this.plannedPositions.isEmpty() ? 0.0F : Math.min(1.0F, (float)this.nextBlockIndex / this.plannedPositions.size());
   }

   private void planCorridor(ClientLevel level) {
      BlockState floor = Blocks.DEEPSLATE_TILES.defaultBlockState();
      BlockState centerLine = Blocks.POLISHED_DIORITE.defaultBlockState();
      BlockState edgeLine = Blocks.POLISHED_BLACKSTONE.defaultBlockState();
      BlockState wall = Blocks.DEEPSLATE_BRICKS.defaultBlockState();
      BlockState ceiling = Blocks.DEEPSLATE.defaultBlockState();
      BlockState ceilingLight = Blocks.SEA_LANTERN.defaultBlockState();
      BlockState originFloor = Blocks.WARPED_NYLIUM.defaultBlockState();
      BlockState air = Blocks.AIR.defaultBlockState();
      int floorY = (int)Math.floor(this.origin.y);
      int ceilingY = floorY + (int)this.height;
      int halfWidth = (int)this.halfWidth;
      int minForward = -((int)this.backwardLength) - 1;
      int maxForward = (int)this.forwardLength + 1;

      for (int floorForwardOffset = minForward;
         floorForwardOffset <= maxForward;
         floorForwardOffset++
      ) {
         for (int floorRightOffset = -halfWidth - 1;
            floorRightOffset <= halfWidth + 1;
            floorRightOffset++
         ) {
            BlockPos floorBlockPos = this.localBlockPosition(floorForwardOffset, floorRightOffset, floorY - 1);
            boolean floorSideWall = Math.abs(floorRightOffset) > halfWidth;
            BlockState floorState;
            if (floorSideWall) {
               floorState = wall;
            } else if (floorForwardOffset == 0) {
               floorState = originFloor;
            } else if (floorRightOffset == 0) {
               floorState = centerLine;
            } else if (Math.abs(floorRightOffset) == halfWidth) {
               floorState = edgeLine;
            } else {
               floorState = floor;
            }

            this.queueBlock(floorBlockPos, floorState);
         }
      }

      for (int wallForwardOffset = minForward;
         wallForwardOffset <= maxForward;
         wallForwardOffset++
      ) {
         for (int wallY = floorY;
            wallY <= ceilingY;
            wallY++
         ) {
            for (int wallRightOffset = -halfWidth - 1;
               wallRightOffset <= halfWidth + 1;
               wallRightOffset++
            ) {
               BlockPos wallBlockPos = this.localBlockPosition(wallForwardOffset, wallRightOffset, wallY);
               boolean wallSideWall = Math.abs(wallRightOffset) > halfWidth;
               boolean wallEndWall = wallForwardOffset == minForward
                  || wallForwardOffset == maxForward;
               if (wallY == ceilingY) {
                  this.queueBlock(
                     wallBlockPos,
                     Math.floorMod(wallForwardOffset, 4) == 0 && wallRightOffset == 0
                        ? ceilingLight
                        : ceiling
                  );
               } else if (wallSideWall || wallEndWall) {
                  this.queueBlock(wallBlockPos, wall);
               } else if (!isChunkLoaded(level, wallBlockPos)
                  || !level.getBlockState(wallBlockPos).isAir()) {
                  this.queueBlock(wallBlockPos, air);
               }
            }
         }
      }
   }

   private BlockPos localBlockPosition(int forwardOffset, int rightOffset, int y) {
      double x = this.origin.x + this.forward.x * forwardOffset + this.right.x * rightOffset;
      double z = this.origin.z + this.forward.z * forwardOffset + this.right.z * rightOffset;
      return new BlockPos((int)Math.floor(x), y, (int)Math.floor(z));
   }

   public int skippedBlocks() {
      return this.skippedBlocks;
   }

   public AABB bounds() {
      return this.bounds;
   }

   boolean restoreBatch(ClientLevel level) {
      Iterator<Entry<BlockPos, BlockState>> remaining = this.originalBlocks.entrySet().iterator();

      for (int restored = 0; restored < 6000 && remaining.hasNext(); restored++) {
         Entry<BlockPos, BlockState> original = remaining.next();
         level.setBlock(original.getKey(), original.getValue(), 18);
         remaining.remove();
      }

      if (!this.originalBlocks.isEmpty()) {
         return false;
      }

      this.plannedPositions.clear();
      this.plannedStates.clear();
      this.nextBlockIndex = 0;
      this.skippedBlocks = 0;
      return true;
   }

   public boolean isComplete() {
      return !this.plannedPositions.isEmpty() && this.nextBlockIndex >= this.plannedPositions.size();
   }

   void start(ClientLevel level) {
      if (this.plannedPositions.isEmpty()) {
         this.level = level;
         this.planCorridor(level);
         this.applyBatch(level);
      }
   }

   private AABB localBounds(double minForward, double maxForward, double halfWidth, double height) {
      double firstCornerX = this.origin.x + this.forward.x * minForward + this.right.x * halfWidth;
      double secondCornerX = this.origin.x + this.forward.x * maxForward - this.right.x * halfWidth;
      double firstCornerZ = this.origin.z + this.forward.z * minForward + this.right.z * halfWidth;
      double secondCornerZ = this.origin.z + this.forward.z * maxForward - this.right.z * halfWidth;
      return new AABB(
         Math.min(firstCornerX, secondCornerX) - BOUNDS_MIN_X_PADDING,
         this.origin.y - BOUNDS_MIN_Y_PADDING,
         Math.min(firstCornerZ, secondCornerZ) - BOUNDS_MIN_Z_PADDING,
         Math.max(firstCornerX, secondCornerX) + BOUNDS_MAX_X_PADDING,
         this.origin.y + height,
         Math.max(firstCornerZ, secondCornerZ) + BOUNDS_MAX_Z_PADDING
      );
   }

   public boolean contains(Vec3 position) {
      return this.bounds.inflate(1.0, CONTAINMENT_VERTICAL_PADDING, 1.0).contains(position);
   }

   public ClientLevel level() {
      return this.level;
   }

   private static boolean isChunkLoaded(ClientLevel level, BlockPos position) {
      return level.getChunkSource()
         .hasChunk(SectionPos.blockToSectionCoord(position.getX()), SectionPos.blockToSectionCoord(position.getZ()));
   }

   TrainingCorridorBuilder(
      Vec3 origin,
      Vec3 forward,
      Vec3 right,
      double backwardLength,
      double forwardLength,
      double halfWidth,
      double height
   ) {
      this.origin = origin;
      this.forward = forward;
      this.right = right;
      this.backwardLength = backwardLength;
      this.forwardLength = forwardLength;
      this.halfWidth = halfWidth;
      this.height = height;
      this.bounds = this.localBounds(-backwardLength, forwardLength, halfWidth, height);
   }

   void applyBatch(ClientLevel level) {
      for (int batchEnd = Math.min(this.plannedPositions.size(), this.nextBlockIndex + 6000); this.nextBlockIndex < batchEnd; this.nextBlockIndex++) {
         BlockPos position = this.plannedPositions.get(this.nextBlockIndex);
         if (!isChunkLoaded(level, position)) {
            this.skippedBlocks++;
         } else {
            this.originalBlocks.putIfAbsent(position, level.getBlockState(position));
            level.setBlock(position, this.plannedStates.get(this.nextBlockIndex), 18);
         }
      }
   }

   public boolean isNearEntrance(Vec3 position) {
      double forwardDistance = position.subtract(this.origin).dot(this.forward);
      return this.contains(position) && forwardDistance < ENTRANCE_FORWARD_LIMIT;
   }
}
