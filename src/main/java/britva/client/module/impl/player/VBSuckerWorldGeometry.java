package britva.client.module.impl.player;

import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.Settings;
import baritone.pathing.movement.MovementHelper;
import baritone.utils.BlockStateInterface;
import britva.client.api.MinecraftAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import sg.PathfindingWorldCellCache;
import sg.WorldGeometryChangeHooks;

final class VBSuckerWorldGeometry implements sg.WorldGeometryChangeHooks.Listener, sg.PathfindingWorldCellCache.Probe {
   final sg.PathfindingWorldCellCache cellCache = new sg.PathfindingWorldCellCache(this);
   private final BlockPos.MutableBlockPos probePosition = new BlockPos.MutableBlockPos();
   private Level level;
   private volatile boolean pendingReset;
   private int lastSettingsHash;
   private BlockStateInterface blockStateInterface;
   private boolean blockStateInterfaceResolved;
   private static final int INITIAL_SETTINGS_HASH = Integer.MIN_VALUE;
   private static final double CAPSULE_MIN_X = 0.2;
   private static final double CAPSULE_MIN_Z = 0.2;
   private static final double CAPSULE_MAX_X = 0.8;
   private static final double CAPSULE_HEIGHT = 1.8;
   private static final double CAPSULE_MAX_Z = 0.8;

   @Override
   public double floorHeightOffset(int x, int y, int z) {
      Level level = MinecraftAccess.mc.level;
      if (level == null) {
         return 0.0;
      }

      this.probePosition.set(x, y - 1, z);
      VoxelShape shape = level.getBlockState(this.probePosition)
         .getCollisionShape(level, this.probePosition);
      return shape.isEmpty() ? 0.0 : shape.max(Direction.Axis.Y) - 1.0;
   }

   @Override
   public boolean isAirCell(int x, int y, int z) {
      Level level = MinecraftAccess.mc.level;
      if (level == null) {
         return false;
      }

      this.probePosition.set(x, y, z);
      return !level.getFluidState(this.probePosition).isEmpty()
         ? false
         : level.getBlockState(this.probePosition).getCollisionShape(level, this.probePosition).isEmpty();
   }

   void beginFrame() {
      Level level = MinecraftAccess.mc.level;
      int settingsHash = settingsHash();
      if (level != this.level || this.pendingReset || settingsHash != this.lastSettingsHash) {
         this.cellCache.clear();
         this.level = level;
         this.lastSettingsHash = settingsHash;
         this.pendingReset = false;
      }

      this.cellCache.validateChunkIdentities();
      this.blockStateInterface = null;
      this.blockStateInterfaceResolved = false;
   }

   private static int settingsHash() {
      try {
         Settings settings = BaritoneAPI.getSettings();
         int flags = (settings.allowWalkOnMagmaBlocks.value ? 1 : 0)
            | (settings.allowVines.value ? 2 : 0)
            | (settings.allowWalkOnBottomSlab.value ? 4 : 0)
            | (settings.allowWalkOnChests.value ? 8 : 0)
            | (settings.assumeWalkOnWater.value ? 16 : 0)
            | (settings.assumeWalkOnLava.value ? 32 : 0);
         return flags * 31 + settings.blocksToAvoid.value.hashCode();
      } catch (Throwable ignoredSettingsFailure) {
         return 0;
      }
   }

   @Override
   public Object chunkIdentity(int chunkX, int chunkZ) {
      Level level = MinecraftAccess.mc.level;
      return level == null
         ? null
         : level.getChunkSource().getChunk(chunkX, chunkZ, ChunkStatus.FULL, false);
   }

   private BlockStateInterface blockStateInterface() {
      if (!this.blockStateInterfaceResolved) {
         this.blockStateInterfaceResolved = true;

         try {
            IBaritone baritone = BaritoneAPI.getProvider().getPrimaryBaritone();
            this.blockStateInterface = baritone == null ? null : new BlockStateInterface(baritone.getPlayerContext());
         } catch (Throwable ignoredBaritoneFailure) {
            this.blockStateInterface = null;
         }
      }

      return this.blockStateInterface;
   }

   @Override
   public boolean isStandable(int x, int y, int z) {
      Level level = MinecraftAccess.mc.level;
      if (level != null && MinecraftAccess.mc.player != null) {
         if (y >= level.getMinY() + 1 && y <= level.getMaxY() - 2) {
            this.probePosition.set(x, y - 1, z);
            if (level.getBlockState(this.probePosition).getCollisionShape(level, this.probePosition).isEmpty()) {
               return false;
            }

            this.probePosition.set(x, y, z);
            if (!level.getFluidState(this.probePosition).isEmpty()) {
               return false;
            }

            this.probePosition.set(x, y + 1, z);
            if (!level.getFluidState(this.probePosition).isEmpty()) {
               return false;
            }

            if (!level.noBlockCollision(
               MinecraftAccess.mc.player,
               new AABB(
                  x + CAPSULE_MIN_X,
                  y,
                  z + CAPSULE_MIN_Z,
                  x + CAPSULE_MAX_X,
                  y + CAPSULE_HEIGHT,
                  z + CAPSULE_MAX_Z
               )
            )) {
               return false;
            }

            BlockStateInterface blockStateInterface = this.blockStateInterface();
            if (blockStateInterface == null) {
               return true;
            }

            try {
               return MovementHelper.canWalkOn(blockStateInterface, x, y - 1, z)
                  && MovementHelper.canWalkThrough(blockStateInterface, x, y, z)
                  && MovementHelper.canWalkThrough(blockStateInterface, x, y + 1, z);
            } catch (Throwable ignoredMovementFailure) {
               return true;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   VBSuckerWorldGeometry() {
      this.lastSettingsHash = INITIAL_SETTINGS_HASH;
      sg.WorldGeometryChangeHooks.addListener(this);
   }

   @Override
   public boolean isWaterSurface(int x, int y, int z) {
      Level level = MinecraftAccess.mc.level;
      if (level != null
         && y >= level.getMinY() + 1
         && y <= level.getMaxY() - 2) {
         this.probePosition.set(x, y, z);
         FluidState fluid = level.getFluidState(this.probePosition);
         if (fluid.isEmpty() || !fluid.is(FluidTags.WATER)) {
            return false;
         }

         if (!level.getBlockState(this.probePosition).getCollisionShape(level, this.probePosition).isEmpty()) {
            return false;
         }

         this.probePosition.set(x, y + 1, z);
         return !level.getFluidState(this.probePosition).isEmpty()
            ? false
            : level.getBlockState(this.probePosition).getCollisionShape(level, this.probePosition).isEmpty();
      } else {
         return false;
      }
   }

   void reset() {
      this.cellCache.clear();
      this.blockStateInterface = null;
      this.blockStateInterfaceResolved = false;
   }

   @Override
   public void onChunkChanged(Level level, int chunkX, int chunkZ) {
      if (level == this.level) {
         if (!MinecraftAccess.mc.isSameThread()) {
            this.pendingReset = true;
         } else {
            this.cellCache.invalidateChunkNeighborhood(chunkX, chunkZ);
         }
      }
   }

   @Override
   public void onBlockChanged(Level level, int x, int y, int z) {
      if (level == this.level) {
         if (!MinecraftAccess.mc.isSameThread()) {
            this.pendingReset = true;
         } else {
            this.cellCache.invalidateBlockNeighborhood(x, y, z);
         }
      }
   }
}
