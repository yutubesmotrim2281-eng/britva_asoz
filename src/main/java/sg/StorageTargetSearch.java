package sg;

import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.Vec3;

public final class StorageTargetSearch {
   private static final int SIGN_STORAGE_PRIORITY = 0;
   private static final int BARREL_PRIORITY = 1;
   private static final int PLAIN_CHEST_PRIORITY = 2;
   private static final int INITIAL_PRIORITY = Integer.MAX_VALUE;
   private static final double INITIAL_DISTANCE_SQUARED = Double.MAX_VALUE;
   private static final int INVALID_BLOCK_PRIORITY = Integer.MAX_VALUE;
   private static final int HOPPER_CHEST_PRIORITY = Integer.MAX_VALUE;
   private static final int INVALID_STORAGE_PRIORITY = Integer.MAX_VALUE;
   private static final String NO_STORAGE_LABEL = "ничего";
   private static final String BARREL_LABEL = "бочка";
   private static final String SIGN_STORAGE_LABEL = "склад с табличкой";
   private static final String CHEST_LABEL = "сундук";

   public static boolean isSupplyContainer(Level level, BlockPos position) {
      return level != null && position != null && priority(level, position) != INVALID_STORAGE_PRIORITY;
   }

   public static boolean hasHopperUnderEitherHalf(Level level, BlockPos position) {
      if (hasHopperOrUnloadedSupport(level, position)) {
         return true;
      }

      BlockPos partner = doubleChestPartner(level, position);
      return partner != null && hasHopperOrUnloadedSupport(level, partner);
   }

   public static boolean isSameContainer(Level level, BlockPos first, BlockPos second) {
      if (first == null || second == null) {
         return false;
      }

      if (first.equals(second)) {
         return true;
      }

      BlockPos partner = doubleChestPartner(level, first);
      return partner != null && partner.equals(second);
   }

   public static BlockPos preferUnsignedHalf(Level level, BlockPos position) {
      if (!hasAdjacentSign(level, position)) {
         return position;
      }

      BlockPos partner = doubleChestPartner(level, position);
      return partner != null && !hasAdjacentSign(level, partner) ? partner : position;
   }

   private static boolean hasSignOrUnloadedNeighbor(Level level, BlockPos position) {
      if (position == null) {
         return false;
      }

      for (Direction neighborDirection : Direction.values()) {
         BlockPos neighborPosition = position.relative(neighborDirection);
         if (!level.getChunkSource().hasChunk(neighborPosition.getX() >> 4, neighborPosition.getZ() >> 4)) {
            return true;
         }

         if (level.getBlockState(neighborPosition).getBlock() instanceof SignBlock) {
            return true;
         }
      }

      return false;
   }

   private static int priority(Level level, BlockPos position) {
      BlockState state = level.getBlockState(position);
      Block block = state.getBlock();
      if (block == Blocks.BARREL) {
         return 1;
      } else if (block != Blocks.CHEST && block != Blocks.TRAPPED_CHEST) {
         return INVALID_BLOCK_PRIORITY;
      } else if (!hasAdjacentSign(level, position)
         && !hasAdjacentSign(level, doubleChestPartner(level, position))) {
         return hasHopperUnderEitherHalf(level, position) ? HOPPER_CHEST_PRIORITY : 2;
      } else {
         return 0;
      }
   }

   public static boolean hasAdjacentSign(Level level, BlockPos position) {
      if (position == null) {
         return false;
      }

      for (Direction neighborDirection : Direction.values()) {
         if (level.getBlockState(position.relative(neighborDirection)).getBlock() instanceof SignBlock) {
            return true;
         }
      }

      return false;
   }

   private static boolean hasHopperOrUnloadedSupport(Level level, BlockPos position) {
      BlockPos below = position.below();
      return !level.getChunkSource().hasChunk(below.getX() >> 4, below.getZ() >> 4)
         ? true
         : level.getBlockState(below).getBlock() instanceof HopperBlock;
   }

   public static BlockPos doubleChestPartner(Level level, BlockPos position) {
      BlockState state = level.getBlockState(position);
      if (!(state.getBlock() instanceof ChestBlock)) {
         return null;
      } else {
         return state.getValue(ChestBlock.TYPE) == ChestType.SINGLE
            ? null
            : position.relative(ChestBlock.getConnectedDirection(state));
      }
   }

   public static boolean isSignStorage(Level level, BlockPos position) {
      Block block = level.getBlockState(position).getBlock();
      if (block != Blocks.CHEST && block != Blocks.TRAPPED_CHEST) {
         return false;
      }

      if (hasSignOrUnloadedNeighbor(level, position)) {
         return true;
      }

      BlockPos partner = doubleChestPartner(level, position);
      return partner != null && hasSignOrUnloadedNeighbor(level, partner);
   }

   private StorageTargetSearch() {
   }

   public static String describe(Level level, BlockPos position) {
      if (level != null && position != null) {
         Block block = level.getBlockState(position).getBlock();
         if (block == Blocks.BARREL) {
            return BARREL_LABEL;
         } else {
            return isSignStorage(level, position) ? SIGN_STORAGE_LABEL : CHEST_LABEL;
         }
      } else {
         return NO_STORAGE_LABEL;
      }
   }

   public static BlockPos findBestNearby(
      Level level, Player player, double radius, Predicate<BlockPos> allowed
   ) {
      if (level != null && player != null) {
         BlockPos best = null;
         int bestPriority = INITIAL_PRIORITY;
         double bestDistanceSquared = INITIAL_DISTANCE_SQUARED;
         BlockPos center = player.blockPosition();
         int searchRadius = (int)Math.ceil(radius);

         for (int offsetX = -searchRadius;
            offsetX <= searchRadius;
            offsetX++
         ) {
            for (int offsetY = -searchRadius;
               offsetY <= searchRadius;
               offsetY++
            ) {
               for (int offsetZ = -searchRadius;
                  offsetZ <= searchRadius;
                  offsetZ++
               ) {
                  BlockPos candidate = center.offset(
                     offsetX, offsetY, offsetZ
                  );
                  int candidatePriority = priority(level, candidate);
                  if (candidatePriority <= bestPriority) {
                     BlockPos interactionPosition = preferUnsignedHalf(level, candidate);
                     if (allowed.test(interactionPosition)) {
                        double distanceSquared = player.distanceToSqr(Vec3.atCenterOf(interactionPosition));
                        if (candidatePriority < bestPriority || distanceSquared < bestDistanceSquared) {
                           bestPriority = candidatePriority;
                           bestDistanceSquared = distanceSquared;
                           best = interactionPosition;
                        }
                     }
                  }
               }
            }
         }

         return best;
      } else {
         return null;
      }
   }
}
