package britva.client.module.impl.player;

import baritone.Baritone;
import baritone.api.BaritoneAPI;
import baritone.api.pathing.goals.GoalBlock;
import baritone.api.utils.MoveGeom;
import baritone.api.utils.Voxels;
import baritone.utils.WorldVoxels;
import britva.client.api.MinecraftAccess;
import it.unimi.dsi.fastutil.longs.Long2BooleanOpenHashMap;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import sg.PlanningVector3;
import sg.WorldReachabilitySearch;
import sg.LootCandidate;
import sg.LootReachability;
import sg.ReachableCellSearch;
import sg.MovementTraceRecorder;

final class VBSuckerTargetPlanner {
   private final VBSucker module;
   private final List<VBSuckerTargetPlanner.TargetEntry> targets = new ArrayList<>();
   private final Map<UUID, VBSuckerTargetPlanner.ItemMemory> itemMemories = new HashMap<>();
   private final List<UUID> queuedItemIds = new ArrayList<>();
   private final VBSuckerWorldGeometry worldGeometry = new VBSuckerWorldGeometry();
   private final List<BlockPos> patrolPoints = new ArrayList<>();
   private final Set<VBSuckerTargetPlanner.Cube> scannedCubes = new HashSet<>();
   private final Set<VBSuckerTargetPlanner.Cube> queuedCubes = new HashSet<>();
   private final ArrayDeque<VBSuckerTargetPlanner.Cube> cubeScanQueue = new ArrayDeque<>();
   private final Map<VBSuckerTargetPlanner.Cube, Integer> minMagmaHeightByCube = new HashMap<>();
   private final Map<UUID, VBSuckerTargetPlanner.FlightMemory> flightMemories = new HashMap<>();
   private Vec3 patrolCenter;
   private long patrolUpdatedAt;
   private BlockPos patrolAnchor;
   private VBSuckerTargetPlanner.Cube scanningCube;
   private int cubeBlockIndex;
   private long nextCubeScanAt;
   private BlockPos detectedStair;
   private boolean hasSlab;
   private VBSuckerTargetPlanner.ReachSnap reachabilitySnapshot;
   private BlockPos snapshotOrigin;
   private long snapshotUpdatedAt;
   private sg.WorldReachabilitySearch.Params snapshotParams;
   private long lastStandCacheCleanupAt;
   private boolean desiredDropSeen;
   private long lastDesiredDropAt;
   private long plannerTick;
   private boolean inventoryFullNoticeShown;
   private final Map<Integer, Long> rejectionTraceTickByEntityId = new HashMap<>();
   private static final long Б弟 = 5000L;
   private final Map<VBSuckerTargetPlanner.Cube, Long> magmaMissRetryAtByCube = new HashMap<>();
   private static final double чв = 9.0;
   static final double чФ = 5.3;
   private VBSuckerTargetPlanner.ReachSnap cachedLandingSnapshot;
   private sg.PlanningVector3 cachedLandingStart;
   private sg.PlanningVector3 cachedLandingEnd;
   private double cachedLandingMinDistance;
   private BlockPos cachedLandingGoal;
   private static final double чж = 4.5;
   private static final double чI = 3.3;
   private static final double чК = 0.6;
   private static final boolean EVADE_TIME_ENABLED = !VBSuckerTargetPlanner.DISABLED_PROPERTY_VALUE.equals(System.getProperty(VBSuckerTargetPlanner.EVADE_TIME_PROPERTY));
   private static final double ч4 = 2.0;
   private static final int[] LANDING_SAMPLE_TICKS = new int[]{6, 12, 20, 30};
   private static final int Йе = 160;
   private final Voxels collisionVoxels = new Voxels() {
      @Override
      public boolean boxFree(
         double minX,
         double minY,
         double minZ,
         double maxX,
         double maxY,
         double maxZ
      ) {
         return MinecraftAccess.mc.level != null
            && MinecraftAccess.mc
               .level
               .noBlockCollision(
                  MinecraftAccess.mc.player,
                  new AABB(
                     minX,
                     minY,
                     minZ,
                     maxX,
                     maxY,
                     maxZ
                  )
               );
      }

      @Override
      public boolean solid(int x, int y, int z) {
         BlockPos position = new BlockPos(x, y, z);
         return MinecraftAccess.mc.level != null
            && !MinecraftAccess.mc
               .level
               .getBlockState(position)
               .getCollisionShape(MinecraftAccess.mc.level, position)
               .isEmpty();
      }

      @Override
      public boolean fluid(int x, int y, int z) {
         return MinecraftAccess.mc.level != null
            && !MinecraftAccess.mc.level.getFluidState(new BlockPos(x, y, z)).isEmpty();
      }
   };
   static final int Йи = 400;
   private double cachedMoveSpeed;
   static final int Й诶 = 60;
   private static final ResourceLocation SPRINTING_MODIFIER_ID = ResourceLocation.withDefaultNamespace(VBSuckerTargetPlanner.SPRINTING_MODIFIER_PATH);
   private static final ResourceLocation SLOWNESS_MODIFIER_ID = ResourceLocation.withDefaultNamespace(VBSuckerTargetPlanner.SLOWNESS_MODIFIER_PATH);
   static final double ча = 0.045;
   private static final double чо = 0.65;
   private final Long2BooleanOpenHashMap knockFlightCache;
   private long knockFlightCacheTick;
   private Object knockFlightCacheLevel;
   private Voxels knockFlightVoxels;
   private final Long2BooleanOpenHashMap waterColumnCache;
   private long waterColumnCacheTick;
   private Object waterColumnCacheLevel;
   private final BlockPos.MutableBlockPos waterColumnCursor;
   private List<VBSuckerTargetPlanner.Candidate> candidates;
   private static final double INITIAL_MOVE_SPEED = 0.28;
   private static final long INITIAL_KNOCK_CACHE_TICK = -4611686018427387904L;
   private static final long INITIAL_WATER_CACHE_TICK = -4611686018427387904L;
   private static final double INITIAL_CANDIDATE_SCORE = Double.MAX_VALUE;
   private static final double NEAR_GROUND_RADIUS = 4.0;
   private static final double NEAR_AIR_RADIUS = 3.0;
   private static final double NEAR_TARGET_RADIUS = 4.0;
   private static final String UNNAMED_REJECTION = "unnamed";
   private static final String INVENTORY_FULL_REJECTION = "invfull";
   private static final String GROUND_TRACE_SUFFIX = " ground";
   private static final String AIR_TRACE_SUFFIX = " air";
   private static final double SPAWN_VELOCITY_RECHECK_THRESHOLD = 0.25;
   private static final String NO_GOAL_REJECTION = "nogoal";
   private static final String NO_ORIGIN_REJECTION = "noorigin";
   private static final double REJECTION_TRACE_RADIUS_SQUARED = 256.0;
   private static final long REJECTION_TRACE_INTERVAL_TICKS = 100L;
   private static final long LANDING_CACHE_MAX_AGE_MILLIS = 100L;
   private static final double LANDING_CACHE_POSITION_TOLERANCE_SQUARED = 0.04;
   private static final double LANDING_CACHE_VELOCITY_TOLERANCE_SQUARED = 0.0025;
   private static final double LANDING_CELL_CENTER_X = 0.5;
   private static final double LANDING_CELL_CENTER_Z = 0.5;
   private static final String DESIRED_DROP_NAME_FRAGMENT = "упс";
   private static final long CUBE_SCAN_INTERVAL_MILLIS = 15L;
   private static final long PATROL_REFRESH_INTERVAL_MILLIS = 250L;
   private static final double FULL_CIRCLE_DEGREES = 360.0;
   private static final double MIN_PATROL_RADIUS = 2.0;
   private static final double FULL_CIRCLE_RADIANS = Math.PI * 2;
   private static final double PATROL_ANCHOR_CENTER_X = 0.5;
   private static final double PATROL_ANCHOR_CENTER_Z = 0.5;
   private static final long MAGMA_MISS_RETRY_INTERVAL_MILLIS = 5000L;
   private static final double MAX_GOAL_PICKUP_RADIUS = 0.9;
   private static final int INITIAL_PICKUP_GOAL_STEPS = Integer.MAX_VALUE;
   private static final double INITIAL_PICKUP_GOAL_DISTANCE_SQUARED = Double.MAX_VALUE;
   private static final long MAX_LANDING_GOAL_SAMPLES = 2L;
   private static final double MAX_CELL_PICKUP_RADIUS = 0.9;
   private static final double LOWER_VERTICAL_PICKUP_MARGIN = 0.75;
   private static final double UPPER_VERTICAL_PICKUP_MARGIN = 0.5;
   private static final double UPPER_VERTICAL_PICKUP_REACH = 1.2;
   private static final double NEARBY_CELL_CENTER_X = 0.5;
   private static final double NEARBY_CELL_CENTER_Z = 0.5;
   private static final double NEARBY_CELL_VERTICAL_DISTANCE_WEIGHT = 0.25;
   private static final double LANDING_CACHE_START_EPSILON = 1.0E-6;
   private static final double LANDING_CACHE_END_EPSILON = 1.0E-6;
   private static final double LANDING_CACHE_MIN_DISTANCE_EPSILON = 1.0E-6;
   private static final double FALLBACK_LANDING_SEARCH_RADIUS = 6.0;
   private static final double INITIAL_LANDING_GOAL_COST = Double.MAX_VALUE;
   private static final double LANDING_GOAL_CELL_CENTER_X = 0.5;
   private static final double LANDING_GOAL_CELL_CENTER_Z = 0.5;
   private static final double LANDING_GOAL_RADIUS_SQUARED = 36.0;
   private static final double LANDING_PROGRESS_CELL_CENTER_X = 0.5;
   private static final double LANDING_PROGRESS_CELL_CENTER_Z = 0.5;
   private static final double LANDING_PROGRESS_DIRECTION_EPSILON = 1.0E-6;
   private static final double LANDING_LATERAL_DIRECTION_EPSILON = 1.0E-6;
   private static final double LANDING_MAX_LATERAL_RATIO = 0.6;
   private static final double LANDING_DROP_HEIGHT_COST = 4.5;
   private static final double LANDING_FORWARD_PROGRESS_BONUS = 3.3;
   private static final double FORWARD_CONE_CELL_CENTER_X = 0.5;
   private static final double FORWARD_CONE_CELL_CENTER_Z = 0.5;
   private static final double FORWARD_CONE_DIRECTION_EPSILON = 1.0E-6;
   private static final double MAX_DETOUR_TIME_RATIO = 2.0;
   private static final double DETOUR_TIME_ALLOWANCE_TICKS = 20.0;
   private static final long NO_TERRAIN_GOAL_KEY = Long.MIN_VALUE;
   private static final long NO_REACHABLE_GOAL_KEY = Long.MIN_VALUE;
   private static final double DIRECTIONAL_GOAL_DISTANCE_EPSILON = 1.0E-6;
   private static final double DIRECTIONAL_CELL_CENTER_X = 0.5;
   private static final double DIRECTIONAL_CELL_CENTER_Z = 0.5;
   private static final double PICKUP_CELL_INSET = 0.2;
   private static final double PICKUP_CELL_HEIGHT = 1.8;
   private static final double REACHABILITY_CELL_HEIGHT = 1.8;
   private static final double INVALID_BOUNDS_DISTANCE_SQUARED = Double.MAX_VALUE;
   private static final double MILLIS_PER_QUEUE_SECOND = 1000.0;
   private static final double MAX_QUEUE_WAIT_BONUS_SECONDS = 6.0;
   private static final double REACH_STEP_SCORE_WEIGHT = 0.03;
   private static final double BASE_MOVEMENT_ATTRIBUTE = 0.1;
   private static final double MIN_MOVEMENT_ATTRIBUTE_RATIO = 0.1;
   private static final double CONTEST_VERTICAL_RANGE = 10.0;
   private static final double CONTEST_VIEW_DIRECTION_EPSILON_SQUARED = 1.0E-6;
   private static final double CONTEST_VIEW_ALIGNMENT_SCALE = 0.5;
   private static final double CONTEST_DEFAULT_VIEW_ALIGNMENT = 0.5;
   private static final double CONTEST_BASE_VIEW_WEIGHT = 0.65;
   private static final double CONTEST_ALIGNMENT_WEIGHT = 0.35;
   private static final double SPRINTING_CONTEST_MULTIPLIER = 1.15;
   private static final double INITIAL_WATER_IMMERSION_THRESHOLD = 0.1;
   private static final double STATIONARY_ITEM_SPEED_SQUARED_THRESHOLD = 1.0E-5;
   private static final double FLOATING_ITEM_SURFACE_TOLERANCE = 0.8;
   private static final double ITEM_COLLISION_EPSILON = 1.0E-7;
   private static final double SIMULATED_WATER_IMMERSION_THRESHOLD = 0.1;
   private static final double LAVA_IMMERSION_THRESHOLD = 0.1;
   private static final double SUBMERGED_FLOOR_DRAG = 0.98;
   private static final double SUBMERGED_HORIZONTAL_DRAG = 0.98;
   private static final double SUBMERGED_VERTICAL_DRAG = 0.98;
   private static final double GROUNDED_ITEM_DRAG = 0.98;
   private static final double STOPPED_ITEM_X_SPEED_THRESHOLD = 0.001;
   private static final double STOPPED_ITEM_Z_SPEED_THRESHOLD = 0.001;
   private static final double AIRBORNE_ITEM_X_DRAG = 0.98;
   private static final double AIRBORNE_ITEM_Y_DRAG = 0.98;
   private static final double AIRBORNE_ITEM_Z_DRAG = 0.98;
   private static final double DIVE_MIN_DOWNWARD_VELOCITY = -0.03;
   private static final double DIVE_COLLISION_EPSILON = 1.0E-7;
   private static final double DIVE_X_DRAG = 0.98;
   private static final double DIVE_Y_DRAG = 0.98;
   private static final double DIVE_Z_DRAG = 0.98;
   private static final double SUBMERGED_GOAL_Y_EPSILON = 0.01;
   private static final double MAX_SUBMERGED_PICKUP_RADIUS = 0.9;
   private static final int INITIAL_SUBMERGED_GOAL_STEPS = Integer.MAX_VALUE;
   private static final double FLUID_SURFACE_Y_EPSILON = 0.01;
   private static final double FLOOR_FRICTION_Y_OFFSET = 0.999999;
   private static final double BUOYANT_ITEM_X_DRAG = 0.99;
   private static final double MAX_ITEM_BUOYANCY_VELOCITY = 0.06;
   private static final double ITEM_BUOYANCY_ACCELERATION = 5.0E-4;
   private static final double BUOYANT_ITEM_Z_DRAG = 0.99;
   private static final double FLUID_BOUNDS_DEFLATION = 0.001;
   private static final long AIRBORNE_SNAPSHOT_STALE_MILLIS = 4000L;
   private static final double MIN_REACHABILITY_MOVE_SPEED = 0.1;
   private static final double REACHABILITY_NODE_RANGE_FACTOR = 1.4;
   private static final double WATER_STEP_COST = 9.0;
   private static final double WATER_TICKS_PER_BLOCK = 5.3;
   private static final double WATER_CELL_Y_EPSILON = 0.01;
   private static final double MAX_EXIT_PICKUP_RADIUS = 0.9;
   private static final double EXIT_CELL_Y_EPSILON = 0.01;
   private static final int INITIAL_CELL_EXIT_COST = Integer.MAX_VALUE;
   private static final double SURFACE_EXIT_BODY_HEIGHT = 1.75;
   private static final double SURFACE_ASCENT_SPEED = 0.2;
   private static final int NO_CELL_EXIT_COST = Integer.MAX_VALUE;
   private static final double MIN_ESCAPE_MOVE_SPEED = 0.1;
   private static final double INITIAL_ESCAPE_COST = Double.MAX_VALUE;
   private static final double INITIAL_PREVIOUS_ESCAPE_COST = Double.MAX_VALUE;
   private static final double ESCAPE_DISTANCE_WEIGHT = 0.5;
   private static final double ESCAPE_CELL_CENTER_X = 0.5;
   private static final double ESCAPE_CELL_CENTER_Z = 0.5;
   private static final double PREVIOUS_ESCAPE_COST_ALLOWANCE = 20.0;
   private static final double DIRECT_CORRIDOR_GOAL_CENTER_X = 0.5;
   private static final double DIRECT_CORRIDOR_GOAL_CENTER_Z = 0.5;
   private static final double MIN_CORRIDOR_MOVE_SPEED = 0.1;
   private static final double MAX_CORRIDOR_TIME_RATIO = 1.3;
   private static final double CORRIDOR_TIME_ALLOWANCE = 6.0;
   private static final double CORRIDOR_LATERAL_X_RADIUS = 0.45;
   private static final double CORRIDOR_LATERAL_Z_RADIUS = 0.45;
   private static final double CORRIDOR_START_Y_EPSILON = 0.01;
   private static final double CORRIDOR_SAMPLE_SPACING = 0.4;
   private static final double CORRIDOR_SAMPLE_PROGRESS_SPACING = 0.4;
   private static final int NO_CORRIDOR_HEIGHT = Integer.MIN_VALUE;
   private static final int NO_DRY_HEIGHT_AT_FLUID = Integer.MIN_VALUE;
   private static final int NO_REACHABLE_DRY_HEIGHT = Integer.MIN_VALUE;
   private static final double HEADING_BASE_Y_EPSILON = 0.01;
   private static final double MIN_USABLE_MOVEMENT_ATTRIBUTE = 0.045;
   private static final double MIN_ESTIMATED_MOVE_SPEED = 0.1;
   private static final double SPRINT_SPEED_ATTRIBUTE_FACTOR = 2.806;
   private static final double WALK_SPEED_ATTRIBUTE_FACTOR = 2.159;
   private static final double SPRINT_ATTRIBUTE_MULTIPLIER = 1.3;
   private static final double SEVERE_SLOWNESS_ATTRIBUTE_THRESHOLD = 0.045;
   private static final double KNOCK_MIN_HORIZONTAL_DISTANCE = 0.05;
   private static final long KNOCK_CACHE_MAX_AGE_TICKS = 10L;
   private static final double KNOCK_START_Y_EPSILON = 0.01;
   private static final long KNOCK_CACHE_START_HASH_FACTOR = 31L;
   private static final long KNOCK_CACHE_THREAT_HASH_FACTOR = 7919L;
   private static final double KNOCK_HORIZONTAL_SPEED = 0.65;
   private static final double KNOCK_VERTICAL_SPEED = 0.4;
   private static final long WATER_COLUMN_CACHE_MAX_AGE_TICKS = 20L;
   private static final double WATER_COLUMN_SAMPLE_OFFSET = 0.5;
   private static final double MIN_SUBMERGED_ASCENT_DEPTH = 2.2;
   private static final double SUBMERGED_SURFACE_BODY_HEIGHT = 1.75;
   private static final double SUBMERGED_START_BODY_OFFSET = 0.45;
   private static final double INITIAL_SNAPSHOT_ORIGIN_DISTANCE_SQUARED = Double.MAX_VALUE;
   private static final long DESIRED_DROP_MEMORY_MILLIS = 750L;
   private static final double INITIAL_THROW_VERTICAL_VELOCITY = 0.62;
   private static final double THROW_AGE_GRAVITY = 0.04;
   private static final double THROW_AGE_VERTICAL_DRAG = 0.98;
   private static final long DEFAULT_PICKUP_WAIT_TICKS = 10L;
   private static final double STACK_ITEM_WEIGHT_INCREMENT = 0.15;
   private static final double HEADING_CHECK_Y_EPSILON = 0.01;
   private static final double NEAR_HEADING_CHECK_DISTANCE = 0.9;
   private static final double FAR_HEADING_CHECK_DISTANCE = 1.8;
   private static final double PATROL_VECTOR_CENTER_X = 0.5;
   private static final double PATROL_VECTOR_CENTER_Z = 0.5;
   private static final double LANDING_PATH_MATCH_TOLERANCE_SQUARED = 0.0025;
   private static final long REJECTION_TRACE_EXPIRATION_TICKS = 400L;
   private static final double NO_FIRST_PICKUP_DISTANCE_SQUARED = Double.MAX_VALUE;
   private static final double NO_SECOND_PICKUP_DISTANCE_SQUARED = Double.MAX_VALUE;
   private static final String DISABLED_PROPERTY_VALUE = "false";
   private static final String EVADE_TIME_PROPERTY = "target.evadeTime";
   private static final String SPRINTING_MODIFIER_PATH = "sprinting";
   private static final String SLOWNESS_MODIFIER_PATH = "effect.slowness";

   private void enqueueNearbyCubes() {
      if (MinecraftAccess.mc.player != null) {
         VBSuckerTargetPlanner.Cube playerCube = this.cubeContaining(MinecraftAccess.mc.player.position());
         int cubeRadius = 1;
         this.enqueueCube(playerCube);

         for (int offsetX = -cubeRadius;
            offsetX <= cubeRadius;
            offsetX++
         ) {
            for (int offsetY = -cubeRadius;
               offsetY <= cubeRadius;
               offsetY++
            ) {
               for (int offsetZ = -cubeRadius;
                  offsetZ <= cubeRadius;
                  offsetZ++
               ) {
                  if (offsetX != 0 || offsetY != 0 || offsetZ != 0) {
                     this.enqueueCube(
                        new VBSuckerTargetPlanner.Cube(
                           playerCube.x() + offsetX,
                           playerCube.y() + offsetY,
                           playerCube.z() + offsetZ
                        )
                     );
                  }
               }
            }
         }
      }
   }

   private Integer findNeighborMinMagmaHeight(VBSuckerTargetPlanner.Cube cube) {
      long now = System.currentTimeMillis();
      Integer minMagmaHeight = null;

      for (int offsetX = -1; offsetX <= 1; offsetX++) {
         for (int offsetY = -1; offsetY <= 1; offsetY++) {
            for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
               VBSuckerTargetPlanner.Cube neighborCube = new VBSuckerTargetPlanner.Cube(
                  cube.x() + offsetX,
                  cube.y() + offsetY,
                  cube.z() + offsetZ
               );
               Long lastMissAt = this.magmaMissRetryAtByCube.get(neighborCube);
               if (lastMissAt == null || now - lastMissAt >= MAGMA_MISS_RETRY_INTERVAL_MILLIS) {
                  Integer neighborMinHeight = this.scanCubeMinMagmaHeight(neighborCube);
                  if (neighborMinHeight == null) {
                     this.magmaMissRetryAtByCube.put(neighborCube, now);
                  } else {
                     this.magmaMissRetryAtByCube.remove(neighborCube);
                     this.minMagmaHeightByCube.put(neighborCube, neighborMinHeight);
                     if (minMagmaHeight == null || neighborMinHeight < minMagmaHeight) {
                        minMagmaHeight = neighborMinHeight;
                     }
                  }
               }
            }
         }
      }

      return minMagmaHeight;
   }

   private double movementAttributeWithoutSprint(boolean ignoreSlowness) {
      AttributeInstance movementAttribute = MinecraftAccess.mc.player.getAttribute(Attributes.MOVEMENT_SPEED);
      if (movementAttribute == null) {
         return this.moveSpeedWithoutSprint();
      }

      double baseValue = movementAttribute.getBaseValue();
      double baseMultiplier = 0.0;
      double totalMultiplier = 1.0;

      for (AttributeModifier modifier : movementAttribute.getModifiers()) {
         if (!modifier.id().equals(SPRINTING_MODIFIER_ID) && (!ignoreSlowness || !modifier.id().equals(SLOWNESS_MODIFIER_ID))) {
            switch (modifier.operation()) {
               case ADD_VALUE:
                  baseValue += modifier.amount();
                  break;
               case ADD_MULTIPLIED_BASE:
                  baseMultiplier += modifier.amount();
                  break;
               case ADD_MULTIPLIED_TOTAL:
                  totalMultiplier *= 1.0 + modifier.amount();
            }
         }
      }

      return Math.max(0.0, baseValue * (1.0 + baseMultiplier) * totalMultiplier);
   }

   private int findReachableDryHeight(
      VBSuckerTargetPlanner.ReachSnap snapshot, double x, double z, int preferredY
   ) {
      int blockX = (int)Math.floor(x);
      int blockZ = (int)Math.floor(z);

      for (int heightOffset : new int[]{0, -1, 1}) {
         if (snapshot.steps
            .containsKey(BlockPos.asLong(blockX, preferredY + heightOffset, blockZ))) {
            if (!MinecraftAccess.mc
               .level
               .getFluidState(new BlockPos(blockX, preferredY + heightOffset, blockZ))
               .isEmpty()) {
               return NO_DRY_HEIGHT_AT_FLUID;
            }

            return preferredY + heightOffset;
         }
      }

      return NO_REACHABLE_DRY_HEIGHT;
   }

   boolean isWaterAt(sg.PlanningVector3 position) {
      if (position != null && MinecraftAccess.mc.level != null) {
         BlockPos blockPosition = new BlockPos(
            (int)Math.floor(position.x()), (int)Math.floor(position.y() + WATER_CELL_Y_EPSILON), (int)Math.floor(position.z())
         );
         return MinecraftAccess.mc.level.getFluidState(blockPosition).is(FluidTags.WATER)
            || MinecraftAccess.mc.level.getFluidState(blockPosition.below()).is(FluidTags.WATER);
      } else {
         return false;
      }
   }

   private static sg.PlanningVector3 planningVector(Vec3 position) {
      return new sg.PlanningVector3(position.x, position.y, position.z);
   }

   private Integer findMinMagmaHeight(BlockPos position) {
      if (position == null) {
         return null;
      }

      VBSuckerTargetPlanner.Cube centerCube = this.cubeContaining(Vec3.atCenterOf(position));
      Integer minMagmaHeight = null;

      for (int offsetX = -1; offsetX <= 1; offsetX++) {
         for (int offsetY = -1; offsetY <= 1; offsetY++) {
            for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
               VBSuckerTargetPlanner.Cube neighborCube = new VBSuckerTargetPlanner.Cube(
                  centerCube.x() + offsetX,
                  centerCube.y() + offsetY,
                  centerCube.z() + offsetZ
               );
               Integer neighborMinHeight = this.minMagmaHeightByCube.get(neighborCube);
               if (neighborMinHeight != null && (minMagmaHeight == null || neighborMinHeight < minMagmaHeight)) {
                  minMagmaHeight = neighborMinHeight;
               }
            }
         }
      }

      return minMagmaHeight != null ? minMagmaHeight : this.findNeighborMinMagmaHeight(centerCube);
   }

   boolean isNearbyReachable(sg.PlanningVector3 position) {
      VBSuckerTargetPlanner.ReachSnap snapshot = this.reachabilitySnapshot;
      return snapshot != null && position != null && !snapshot.steps.isEmpty()
         ? sg.ReachableCellSearch.hasNearby(
            snapshot.steps,
            snapshot.mainland,
            snapshot.back,
            position.x(),
            position.y(),
            position.z(),
            this::isFluidCell
         )
         : true;
   }

   private boolean isAirCell(BlockPos position) {
      return this.worldGeometry.cellCache.isAirCell(position.getX(), position.getY(), position.getZ());
   }

   List<sg.LootCandidate> lootCandidates(long tick) {
      List<sg.LootCandidate> lootCandidates = new ArrayList<>(this.candidates.size());

      for (VBSuckerTargetPlanner.Candidate candidate : this.candidates) {
         if (candidate.goalPos != null && candidate.entity != null) {
            VBSuckerTargetPlanner.ItemMemory itemMemory = this.itemMemories.get(candidate.entity.getUUID());
            long firstSeenTick = itemMemory != null
                  && itemMemory.spawnObservedTick != 0L
                  && itemMemory.spawnObservedTick <= tick
               ? itemMemory.spawnObservedTick
               : tick;
            long ageTicks = tick
               - firstSeenTick
               + (itemMemory == null ? 0 : itemMemory.estimatedThrowAgeTicks);
            long pickupWaitTicks = candidate.event ? this.module.getEventPickupDelayTicks().getValue().longValue() : DEFAULT_PICKUP_WAIT_TICKS;
            int remainingWaitTicks = (int)Math.max(0L, pickupWaitTicks - ageTicks);
            double stackWeight = 1.0 + STACK_ITEM_WEIGHT_INCREMENT * Math.max(0, Math.min(64, candidate.count) - 1);
            Vec3 landingPosition = candidate.landingPos != null
               ? candidate.landingPos
               : candidate.exactPos;
            sg.PlanningVector3[] remainingPath = null;
            if (candidate.path != null && !candidate.path.isEmpty()) {
               remainingPath = new sg.PlanningVector3[candidate.path.size()];

               for (int pathIndex = 0; pathIndex < remainingPath.length; pathIndex++) {
                  remainingPath[pathIndex] = planningVector(
                     candidate.path.get(pathIndex)
                  );
               }
            }

            lootCandidates.add(
               new sg.LootCandidate(
                  candidate.entity.getId(),
                  stackWeight,
                  planningVector(candidate.exactPos),
                  candidate.onGround,
                  planningVector(landingPosition),
                  candidate.onGround ? 0 : Math.max(0, candidate.landingDelay),
                  remainingWaitTicks,
                  remainingPath
               )
            );
         }
      }

      return lootCandidates;
   }

   boolean hasRecentlySeenDesiredDrop() {
      return this.desiredDropSeen && System.currentTimeMillis() - this.lastDesiredDropAt <= DESIRED_DROP_MEMORY_MILLIS;
   }

   Integer reachableHeightInHeading(Vec3 position, float yaw, double distance) {
      VBSuckerTargetPlanner.ReachSnap snapshot = this.reachabilitySnapshot;
      if (snapshot != null && !snapshot.steps.isEmpty()) {
         double directionX = -Math.sin(Math.toRadians(yaw));
         double directionZ = Math.cos(Math.toRadians(yaw));
         int baseY = (int)Math.floor(position.y + HEADING_BASE_Y_EPSILON);
         int targetX = (int)Math.floor(position.x + directionX * distance);
         int targetZ = (int)Math.floor(position.z + directionZ * distance);

         for (int heightOffset : new int[]{0, 1, -1}) {
            if (snapshot.steps
               .containsKey(
                  BlockPos.asLong(targetX, baseY + heightOffset, targetZ)
               )) {
               return heightOffset;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private boolean isWithinPickupRange(AABB bounds, Vec3 position, double horizontalRadiusSquared) {
      return this.isWithinVerticalPickupRange(bounds, position)
         && this.horizontalDistanceSquaredToBounds(bounds, position) <= horizontalRadiusSquared;
   }

   private static boolean isExcessiveDetour(VBSuckerTargetPlanner.ReachSnap snapshot, long cellKey) {
      Integer travelTicks = snapshot.time.get(cellKey);
      if (travelTicks == null) {
         return true;
      }

      double horizontalDistance = Math.hypot(
         BlockPos.getX(cellKey) - snapshot.origin.getX(),
         BlockPos.getZ(cellKey) - snapshot.origin.getZ()
      );
      return travelTicks.intValue() > MAX_DETOUR_TIME_RATIO * Math.max(1.0, horizontalDistance) * snapshot.flatTicks + DETOUR_TIME_ALLOWANCE_TICKS;
   }

   private void detectPatrolAnchor(BlockPos position, BlockState blockState) {
      if (this.patrolAnchor == null && MinecraftAccess.mc.level != null && position != null) {
         if (this.isStair(blockState) && this.detectedStair == null) {
            this.detectedStair = position.immutable();
         }

         if (this.isSlab(blockState)) {
            this.hasSlab = true;
         }

         if (this.hasSlab && this.detectedStair != null) {
            BlockPos standableAnchor = this.findStandableAboveStair(this.detectedStair);
            if (standableAnchor != null) {
               this.patrolAnchor = standableAnchor.immutable();
            }
         }
      }
   }

   private void tickPatrol(long now, boolean enqueueChunks) {
      if (MinecraftAccess.mc.level != null && MinecraftAccess.mc.player != null) {
         if (enqueueChunks) {
            this.enqueueNearbyCubes();
         }

         this.scanQueuedCubes(now);
         this.refreshPatrolPoints(now);
      }
   }

   private boolean hasDryTwoBlockClearance(double x, double z, int y) {
      BlockPos feetPosition = BlockPos.containing(x, y, z);
      BlockPos headPosition = feetPosition.above();
      return MinecraftAccess.mc
            .level
            .getBlockState(feetPosition)
            .getCollisionShape(MinecraftAccess.mc.level, feetPosition)
            .isEmpty()
         && MinecraftAccess.mc
            .level
            .getBlockState(headPosition)
            .getCollisionShape(MinecraftAccess.mc.level, headPosition)
            .isEmpty()
         && MinecraftAccess.mc.level.getFluidState(feetPosition).isEmpty();
   }

   private boolean isSlab(BlockState blockState) {
      return blockState != null && blockState.getBlock() instanceof SlabBlock;
   }

   private BlockPos findStandableAboveStair(BlockPos stairPosition) {
      if (stairPosition == null) {
         return null;
      }

      if (this.isStandable(stairPosition.above())) {
         return stairPosition.above().immutable();
      }

      if (this.isStandable(stairPosition)) {
         return stairPosition.immutable();
      }

      BlockPos twoBlocksAbove = stairPosition.above().above();
      return this.isStandable(twoBlocksAbove) ? twoBlocksAbove.immutable() : null;
   }

   private boolean isStandable(BlockPos position) {
      return position != null
         && this.worldGeometry.cellCache.isStandable(position.getX(), position.getY(), position.getZ());
   }

   private void recordMagmaHeight(BlockPos position, BlockState blockState) {
      if (MinecraftAccess.mc.level != null && position != null && this.scanningCube != null) {
         if (blockState.getBlock() == Blocks.MAGMA_BLOCK) {
            Integer previousMinHeight = this.minMagmaHeightByCube.get(this.scanningCube);
            if (previousMinHeight == null || position.getY() < previousMinHeight) {
               this.minMagmaHeightByCube.put(this.scanningCube, position.getY());
            }
         }
      }
   }

   private void traceRejectedItem(ItemEntity entity, String reason) {
      if (MinecraftAccess.mc.player != null && entity != null) {
         if (this.itemMemories.containsKey(entity.getUUID())) {
            if (!(MinecraftAccess.mc.player.distanceToSqr(entity.position()) > REJECTION_TRACE_RADIUS_SQUARED)) {
               Long lastTraceTick = this.rejectionTraceTickByEntityId.get(entity.getId());
               if (lastTraceTick == null || this.plannerTick - lastTraceTick >= REJECTION_TRACE_INTERVAL_TICKS) {
                  this.rejectionTraceTickByEntityId.put(entity.getId(), this.plannerTick);
                  if (this.rejectionTraceTickByEntityId.size() > 64) {
                     this.rejectionTraceTickByEntityId.entrySet().removeIf(traceEntry -> this.plannerTick - traceEntry.getValue() > REJECTION_TRACE_EXPIRATION_TICKS);
                  }

                  sg.MovementTraceRecorder.appendMark("sight drop " + entity.getId() + " " + reason);
               }
            }
         }
      }
   }

   private BlockPos cubeBlockPosition(VBSuckerTargetPlanner.Cube cube, int index) {
      if (cube != null && index >= 0 && index < 4096) {
         int localY = index & 15;
         int localZ = index >> 4 & 15;
         int localX = index >> 8 & 15;
         int worldX = (cube.x() << 4) + localX;
         int worldY = (cube.y() << 4) + localY;
         int worldZ = (cube.z() << 4) + localZ;
         return worldY >= 0 && worldY <= 255
            ? new BlockPos(worldX, worldY, worldZ)
            : null;
      } else {
         return null;
      }
   }

   BlockPos findNearbyReachable(sg.PlanningVector3 position, double radius, boolean excludeTraps) {
      return this.findNearbyReachable(position, radius, excludeTraps, false);
   }

   long plannerTick() {
      return this.plannerTick;
   }

   private AABB cellBounds(BlockPos position) {
      double height = REACHABILITY_CELL_HEIGHT;
      return new AABB(
         position.getX(),
         position.getY(),
         position.getZ(),
         position.getX() + 1.0,
         position.getY() + height,
         position.getZ() + 1.0
      );
   }

   private double horizontalDistanceSquaredToBounds(AABB bounds, Vec3 position) {
      double deltaX = this.clamp(position.x, bounds.minX, bounds.maxX)
         - position.x;
      double deltaZ = this.clamp(position.z, bounds.minZ, bounds.maxZ)
         - position.z;
      return deltaX * deltaX + deltaZ * deltaZ;
   }

   BlockPos cachedLandingGoal(sg.PlanningVector3 start, sg.PlanningVector3 end, double minDistance) {
      if (start != null && end != null) {
         VBSuckerTargetPlanner.ReachSnap snapshot = this.reachabilitySnapshot;
         if (this.cachedLandingSnapshot == snapshot
            && this.cachedLandingStart != null
            && this.cachedLandingStart.flatDist(start) < LANDING_CACHE_START_EPSILON
            && this.cachedLandingEnd.flatDist(end) < LANDING_CACHE_END_EPSILON
            && Math.abs(this.cachedLandingMinDistance - minDistance) < LANDING_CACHE_MIN_DISTANCE_EPSILON) {
            return this.cachedLandingGoal;
         }

         BlockPos goal = this.evadeLandingGoal(start, end, minDistance);
         this.cachedLandingSnapshot = snapshot;
         this.cachedLandingStart = start;
         this.cachedLandingEnd = end;
         this.cachedLandingMinDistance = minDistance;
         this.cachedLandingGoal = goal;
         return goal;
      } else {
         return null;
      }
   }

   int exitCost(sg.PlanningVector3 position) {
      VBSuckerTargetPlanner.ReachSnap snapshot = this.reachabilitySnapshot;
      if (snapshot != null
         && position != null
         && MinecraftAccess.mc.level != null
         && !snapshot.steps.isEmpty()) {
         Vec3 exactPosition = new Vec3(position.x(), position.y(), position.z());
         double pickupRadiusSquared = this.square(Math.min(this.module.getReachDistance(), MAX_EXIT_PICKUP_RADIUS));
         int blockX = (int)Math.floor(position.x());
         int blockY = (int)Math.floor(position.y() + EXIT_CELL_Y_EPSILON);
         int blockZ = (int)Math.floor(position.z());
         boolean hasNonStandablePickupCell = false;
         boolean hasTrappedStandablePickupCell = false;
         int minExitCost = INITIAL_CELL_EXIT_COST;

         for (int offsetX = -1; offsetX <= 1; offsetX++) {
            for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
               for (int offsetY = -2; offsetY <= 1; offsetY++) {
                  BlockPos cellPosition = new BlockPos(
                     blockX + offsetX,
                     blockY + offsetY,
                     blockZ + offsetZ
                  );
                  if (snapshot.steps.containsKey(cellPosition.asLong())
                     && this.isWithinPickupRange(this.cellBounds(cellPosition), exactPosition, pickupRadiusSquared)) {
                     if (this.isStandable(cellPosition)) {
                        if (snapshot.back.isEmpty() || snapshot.back.contains(cellPosition.asLong())) {
                           return 0;
                        }

                        hasTrappedStandablePickupCell = true;
                     } else {
                        hasNonStandablePickupCell = true;
                        Integer cellExitCost = snapshot.exit.get(cellPosition.asLong());
                        if (cellExitCost != null && cellExitCost < minExitCost) {
                           minExitCost = cellExitCost;
                        }
                     }
                  }
               }
            }
         }

         if (!hasNonStandablePickupCell && !hasTrappedStandablePickupCell) {
            double surfaceY = MoveGeom.diveSurface(
               this.collisionVoxels, position.x(), position.y(), position.z()
            );
            VBSuckerTargetPlanner.GoalResult surfaceGoal = Double.isNaN(surfaceY)
               ? null
               : this.submergedPickupGoal(exactPosition, snapshot);
            if (surfaceGoal != null && this.isWaterSurface(surfaceGoal.pos)) {
               Integer surfaceExitCost = snapshot.exit.get(surfaceGoal.pos.asLong());
               return surfaceExitCost == null
                  ? 400
                  : surfaceExitCost + (int)Math.ceil(Math.max(0.0, surfaceY - SURFACE_EXIT_BODY_HEIGHT - position.y()) / SURFACE_ASCENT_SPEED);
            }
         }

         if (!hasNonStandablePickupCell) {
            return hasTrappedStandablePickupCell ? 400 : 0;
         } else {
            return minExitCost == NO_CELL_EXIT_COST ? 400 : minExitCost;
         }
      } else {
         return 0;
      }
   }

   private boolean canPickUpFromCell(BlockPos cellPosition, Vec3 exactPosition, Vec3 landingPosition) {
      AABB bounds = this.cellBounds(cellPosition);
      double pickupRadiusSquared = this.square(Math.min(this.module.getReachDistance(), MAX_CELL_PICKUP_RADIUS));
      return this.isWithinPickupRange(bounds, exactPosition, pickupRadiusSquared)
         ? true
         : landingPosition != null && this.isWithinPickupRange(bounds, landingPosition, pickupRadiusSquared);
   }

   private Vec3 pickupPosition(VBSuckerTargetPlanner.Candidate candidate) {
      if (candidate == null) {
         return null;
      } else if (candidate.onGround) {
         return candidate.exactPos;
      } else {
         return candidate.landingPos != null ? candidate.landingPos : candidate.exactPos;
      }
   }

   private boolean landingPathMatchesPosition(VBSuckerTargetPlanner.Landing landing, Vec3 position) {
      if (landing.path() != null && !landing.path().isEmpty()) {
         long elapsedTicks = this.plannerTick - landing.at();
         return elapsedTicks >= 1L
            && elapsedTicks <= landing.path().size()
            && landing.path().get((int)elapsedTicks - 1).distanceToSqr(position) < LANDING_PATH_MATCH_TOLERANCE_SQUARED;
      } else {
         return false;
      }
   }

   BlockPos directionalGoal(sg.PlanningVector3 start, sg.PlanningVector3 end) {
      return this.directionalGoal(start, end, false);
   }

   private double fluidSurfaceHeight(Vec3 position) {
      BlockPos fluidPosition = BlockPos.containing(position.x, position.y + FLUID_SURFACE_Y_EPSILON, position.z);
      if (MinecraftAccess.mc.level.getFluidState(fluidPosition).isEmpty()) {
         return position.y;
      }

      for (int heightOffset = 0;
         heightOffset < 24 && !MinecraftAccess.mc.level.getFluidState(fluidPosition.above()).isEmpty();
         heightOffset++
      ) {
         fluidPosition = fluidPosition.above();
      }

      return fluidPosition.getY()
         + MinecraftAccess.mc.level.getFluidState(fluidPosition).getHeight(MinecraftAccess.mc.level, fluidPosition);
   }

   BlockPos terrainTop(double x, double z) {
      if (MinecraftAccess.mc.level == null) {
         return null;
      }

      int blockX = (int)Math.floor(x);
      int blockZ = (int)Math.floor(z);
      int terrainHeight = MinecraftAccess.mc
         .level
         .getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, blockX, blockZ);
      return new BlockPos(blockX, terrainHeight, blockZ);
   }

   private double geometricTravelCost(
      Vec3 start,
      BlockPos startCell,
      Vec3 end,
      BlockPos endCell,
      boolean onGround
   ) {
      VBSucker.ScoreSettings scoreSettings = this.module.getVbSettings().score();
      int verticalDelta = (int)Math.round(start.y - end.y);
      double moveSpeed = this.movementAttributeRatio();
      double geometricCost = GoalBlock.calculate(
            start.x - end.x, verticalDelta, start.z - end.z
         )
         / moveSpeed;
      if (startCell != null && endCell != null) {
         geometricCost += GoalBlock.calculate(
               startCell.getX() - endCell.getX(),
               startCell.getY() - endCell.getY(),
               startCell.getZ() - endCell.getZ()
            )
            * scoreSettings.goalBlend()
            / moveSpeed;
      }

      if (!onGround) {
         geometricCost += scoreSettings.airborneTravelPenalty();
      }

      if (verticalDelta < 0) {
         geometricCost += Math.abs(verticalDelta) * scoreSettings.descendPenalty();
      }

      return Math.max(1.0, geometricCost);
   }

   private List<VBSuckerTargetPlanner.Candidate> collectCandidates(
      Vec3 playerPosition, double maxDistanceSquared, long now, VBSuckerTargetPlanner.ReachSnap snapshot
   ) {
      List<VBSuckerTargetPlanner.Candidate> foundCandidates = new ArrayList<>();
      if (MinecraftAccess.mc.level != null && MinecraftAccess.mc.player != null) {
         AABB searchBounds = MinecraftAccess.mc
            .player
            .getBoundingBox()
            .inflate(this.module.getSearchRadius().getValue().floatValue());

         for (ItemEntity entity : MinecraftAccess.mc.level.getEntitiesOfClass(ItemEntity.class, searchBounds)) {
            if (entity.isAlive()) {
               Item item = entity.getItem().getItem();
               boolean eventItem = this.module.isCatalogItem(item)
                  && this.hasDesiredDropName(entity);
               if (!eventItem) {
                  this.traceRejectedItem(entity, UNNAMED_REJECTION);
               } else if (!this.canAcceptItem(entity.getItem())) {
                  this.traceRejectedItem(entity, INVENTORY_FULL_REJECTION);
               } else {
                  Vec3 exactPosition = entity.position();
                  if (!(playerPosition.distanceToSqr(exactPosition) > maxDistanceSquared)) {
                     VBSuckerTargetPlanner.ItemMemory itemMemory = this.itemMemories.get(entity.getUUID());
                     if (itemMemory == null) {
                        itemMemory = new VBSuckerTargetPlanner.ItemMemory(now);
                        itemMemory.spawnObservedTick = this.plannerTick;
                        itemMemory.estimatedThrowAgeTicks = this.estimateThrowAge(entity);
                        itemMemory.initialVerticalVelocity = entity.getDeltaMovement().y;
                        this.itemMemories.put(entity.getUUID(), itemMemory);
                        sg.MovementTraceRecorder.appendMark("seen " + entity.getId() + (entity.onGround() ? GROUND_TRACE_SUFFIX : AIR_TRACE_SUFFIX));
                     } else if (!itemMemory.secondObservationProcessed) {
                        itemMemory.secondObservationProcessed = true;
                        if (!entity.onGround()
                           && Math.abs(entity.getDeltaMovement().y - itemMemory.initialVerticalVelocity) > SPAWN_VELOCITY_RECHECK_THRESHOLD) {
                           itemMemory.spawnObservedTick = this.plannerTick;
                           itemMemory.estimatedThrowAgeTicks = this.estimateThrowAge(entity);
                        }
                     }

                     itemMemory.lastSeenAt = now;
                     VBSuckerTargetPlanner.Landing landing = this.predictStableLanding(entity, now);
                     Vec3 landingPosition = landing.pos();
                     VBSuckerTargetPlanner.GoalResult goal = this.selectPickupGoal(
                        entity, landing, snapshot
                     );
                     if (goal != null && goal.pos() != null) {
                        VBSuckerTargetPlanner.PlayerRisk playerRisk = this.playerContestRisk(exactPosition);
                        foundCandidates.add(
                           new VBSuckerTargetPlanner.Candidate(
                              entity,
                              item,
                              entity.getItem().getHoverName().getString(),
                              entity.getItem().getCount(),
                              exactPosition,
                              landingPosition,
                              landing.ticks(),
                              entity.onGround(),
                              playerRisk.count(),
                              playerRisk.risk(),
                              (int)Math.floor(exactPosition.x) >> 4,
                              (int)Math.floor(exactPosition.z) >> 4,
                              itemMemory.queuedSince > 0L ? now - itemMemory.queuedSince : 0L,
                              goal.pos,
                              goal.steps,
                              eventItem,
                              this.remainingLandingPath(landing)
                           )
                        );
                     } else {
                        this.traceRejectedItem(entity, goal == null ? NO_GOAL_REJECTION : NO_ORIGIN_REJECTION);
                     }
                  }
               }
            }
         }

         foundCandidates.sort(Comparator.comparingInt(candidate -> candidate.reachSteps));
         this.candidates = foundCandidates;
         return foundCandidates;
      } else {
         return foundCandidates;
      }
   }

   private String stripFormattingAndTrim(String text) {
      if (text == null) {
         return null;
      }

      String trimmedText = text.trim();
      if (trimmedText.isEmpty()) {
         return trimmedText;
      }

      StringBuilder unformattedText = new StringBuilder(trimmedText.length());

      for (int characterIndex = 0; characterIndex < trimmedText.length(); characterIndex++) {
         char character = trimmedText.charAt(characterIndex);
         if (character == 167 && characterIndex + 1 < trimmedText.length()) {
            characterIndex++;
         } else {
            unformattedText.append(character);
         }
      }

      return unformattedText.toString();
   }

   private boolean containsCandidateId(List<VBSuckerTargetPlanner.Candidate> candidates, UUID itemId) {
      for (VBSuckerTargetPlanner.Candidate candidate : candidates) {
         if (candidate.entity.getUUID().equals(itemId)) {
            return true;
         }
      }

      return false;
   }

   double estimateMoveSpeed() {
      if (MinecraftAccess.mc.player == null) {
         return this.cachedMoveSpeed;
      }

      if (MinecraftAccess.mc.player.isInWater()) {
         return this.cachedMoveSpeed;
      }

      MobEffectInstance slownessEffect = MinecraftAccess.mc.player.getEffect(MobEffects.MOVEMENT_SLOWDOWN);
      boolean ignoreExpiringSlowness = slownessEffect != null
         && !slownessEffect.isInfiniteDuration()
         && slownessEffect.getDuration() <= 60;
      double movementAttribute = this.movementAttributeWithoutSprint(ignoreExpiringSlowness);
      if (movementAttribute < MIN_USABLE_MOVEMENT_ATTRIBUTE) {
         return this.cachedMoveSpeed;
      }

      boolean canSprint = MinecraftAccess.mc.player.getFoodData().getFoodLevel() > 6;
      double moveSpeed = Math.max(MIN_ESTIMATED_MOVE_SPEED, movementAttribute * (canSprint ? SPRINT_SPEED_ATTRIBUTE_FACTOR : WALK_SPEED_ATTRIBUTE_FACTOR));
      this.cachedMoveSpeed = moveSpeed;
      return moveSpeed;
   }

   boolean hasDirectDryCorridor(Vec3 start, BlockPos goal) {
      VBSuckerTargetPlanner.ReachSnap snapshot = this.reachabilitySnapshot;
      if (snapshot != null && !snapshot.steps.isEmpty() && MinecraftAccess.mc.level != null) {
         Integer goalSteps = snapshot.steps.get(goal.asLong());
         if (goalSteps == null) {
            return false;
         }

         double deltaX = goal.getX() + DIRECT_CORRIDOR_GOAL_CENTER_X - start.x;
         double deltaZ = goal.getZ() + DIRECT_CORRIDOR_GOAL_CENTER_Z - start.z;
         double horizontalDistance = Math.sqrt(
            deltaX * deltaX + deltaZ * deltaZ
         );
         if (horizontalDistance < 1.0) {
            return true;
         }

         if (goalSteps.intValue() > horizontalDistance / Math.max(MIN_CORRIDOR_MOVE_SPEED, this.estimateMoveSpeed()) * MAX_CORRIDOR_TIME_RATIO + CORRIDOR_TIME_ALLOWANCE) {
            return false;
         }

         double lateralX = -deltaZ / horizontalDistance * CORRIDOR_LATERAL_X_RADIUS;
         double lateralZ = deltaX / horizontalDistance * CORRIDOR_LATERAL_Z_RADIUS;
         int previousY = (int)Math.floor(start.y + CORRIDOR_START_Y_EPSILON);
         int sampleCount = (int)Math.ceil(horizontalDistance / CORRIDOR_SAMPLE_SPACING);

         for (int sampleIndex = 1; sampleIndex <= sampleCount; sampleIndex++) {
            double progress = Math.min(1.0, sampleIndex * CORRIDOR_SAMPLE_PROGRESS_SPACING / horizontalDistance);
            double sampleX = start.x + deltaX * progress;
            double sampleZ = start.z + deltaZ * progress;
            int reachableY = this.findReachableDryHeight(
               snapshot, sampleX, sampleZ, previousY
            );
            if (reachableY == NO_CORRIDOR_HEIGHT) {
               return false;
            }

            if (!this.hasDryTwoBlockClearance(
                  sampleX + lateralX,
                  sampleZ + lateralZ,
                  reachableY
               )
               || !this.hasDryTwoBlockClearance(
                  sampleX - lateralX,
                  sampleZ - lateralZ,
                  reachableY
               )) {
               return false;
            }

            previousY = reachableY;
         }

         return Math.abs(previousY - goal.getY()) <= 1;
      } else {
         return false;
      }
   }

   List<BlockPos> patrolPoints() {
      return Collections.unmodifiableList(this.patrolPoints);
   }

   private int estimateThrowAge(ItemEntity entity) {
      if (entity.onGround()) {
         return 200;
      }

      double observedVerticalVelocity = entity.getDeltaMovement().y;
      double predictedVerticalVelocity = INITIAL_THROW_VERTICAL_VELOCITY;

      for (int ageTicks = 0; ageTicks < 80; ageTicks++) {
         if (predictedVerticalVelocity <= observedVerticalVelocity) {
            return ageTicks;
         }

         predictedVerticalVelocity = (predictedVerticalVelocity - THROW_AGE_GRAVITY) * THROW_AGE_VERTICAL_DRAG;
      }

      return 80;
   }

   BlockPos candidateGoal(int entityId) {
      for (VBSuckerTargetPlanner.Candidate candidate : this.candidates) {
         if (candidate.entity != null && candidate.entity.getId() == entityId) {
            return candidate.goalPos;
         }
      }

      return null;
   }

   private boolean hasSolidSupport(BlockPos position) {
      if (MinecraftAccess.mc.level != null && position != null) {
         BlockPos floorPosition = position.below();
         if (MinecraftAccess.mc
            .level
            .getBlockState(floorPosition)
            .getCollisionShape(MinecraftAccess.mc.level, floorPosition)
            .isEmpty()) {
            return false;
         } else {
            return !MinecraftAccess.mc
                  .level
                  .getBlockState(position)
                  .getCollisionShape(MinecraftAccess.mc.level, position)
                  .isEmpty()
               ? false
               : this.isStandable(position);
         }
      } else {
         return false;
      }
   }

   private LinkedHashSet<BlockPos> collectPickupGoals(
      Vec3 exactPosition, VBSuckerTargetPlanner.Landing landing, VBSuckerTargetPlanner.ReachSnap snapshot
   ) {
      VBSucker.TargetSettings targetSettings = this.module.getVbSettings().target();
      LinkedHashSet<BlockPos> goalPositions = new LinkedHashSet<>();
      Vec3 landingPosition = landing == null ? null : landing.pos();
      this.addPickupGoalsAround(exactPosition, exactPosition, landingPosition, snapshot, goalPositions);
      if (landingPosition != null) {
         this.addPickupGoalsAround(landingPosition, exactPosition, landingPosition, snapshot, goalPositions);
      }

      if (landing != null) {
         landing.samples()
            .stream()
            .limit(MAX_LANDING_GOAL_SAMPLES)
            .forEach(
               samplePosition -> this.addPickupGoalsAround(
                  samplePosition, exactPosition, samplePosition, snapshot, goalPositions
               )
            );
      }

      if (goalPositions.size() > targetSettings.goalCandidates()) {
         List<BlockPos> sortedGoals = new ArrayList<>(goalPositions);
         sortedGoals.sort(
            Comparator.comparingDouble(goalPosition -> this.distanceSquaredToBounds(this.cellBounds(goalPosition), exactPosition))
         );
         goalPositions.clear();

         for (int goalIndex = 0;
            goalIndex < Math.min(targetSettings.goalCandidates(), sortedGoals.size());
            goalIndex++
         ) {
            goalPositions.add(sortedGoals.get(goalIndex));
         }
      }

      return goalPositions;
   }

   private int submergedSurfaceTravelCost(VBSuckerTargetPlanner.ReachSnap snapshot, sg.PlanningVector3 position) {
      Integer surfaceTravelTicks = null;
      double surfaceHeightDifference = 0.0;
      if (MinecraftAccess.mc.level != null && position != null) {
         double surfaceY = MoveGeom.diveSurface(this.collisionVoxels, position.x(), position.y(), position.z());
         if (!Double.isNaN(surfaceY) && surfaceY - position.y() > MIN_SUBMERGED_ASCENT_DEPTH) {
            VBSuckerTargetPlanner.GoalResult surfaceGoal = this.submergedPickupGoal(
               new Vec3(position.x(), position.y(), position.z()), snapshot
            );
            if (surfaceGoal != null) {
               surfaceTravelTicks = snapshot.time.get(surfaceGoal.pos.asLong());
               surfaceHeightDifference = surfaceY - SUBMERGED_SURFACE_BODY_HEIGHT - (position.y() + SUBMERGED_START_BODY_OFFSET);
            }
         }
      }

      return surfaceTravelTicks == null ? -1 : surfaceTravelTicks + MoveGeom.diveEta(1.0, surfaceHeightDifference);
   }

   double waterFractionAlongSegment(double startX, double startZ, double endX, double endZ) {
      if (MinecraftAccess.mc.level == null) {
         return 0.0;
      }

      if (this.plannerTick - this.waterColumnCacheTick > WATER_COLUMN_CACHE_MAX_AGE_TICKS || this.waterColumnCacheLevel != MinecraftAccess.mc.level) {
         this.waterColumnCache.clear();
         this.waterColumnCacheTick = this.plannerTick;
         this.waterColumnCacheLevel = MinecraftAccess.mc.level;
      }

      double segmentLength = Math.hypot(endX - startX, endZ - startZ);
      int sampleCount = Math.max(1, (int)Math.ceil(segmentLength));
      int waterSamples = 0;

      for (int sampleIndex = 0; sampleIndex < sampleCount; sampleIndex++) {
         double progress = (sampleIndex + WATER_COLUMN_SAMPLE_OFFSET) / sampleCount;
         int sampleX = (int)Math.floor(
            startX + (endX - startX) * progress
         );
         int sampleZ = (int)Math.floor(
            startZ + (endZ - startZ) * progress
         );
         long columnKey = BlockPos.asLong(sampleX, 0, sampleZ);
         boolean waterColumn;
         if (this.waterColumnCache.containsKey(columnKey)) {
            waterColumn = this.waterColumnCache.get(columnKey);
         } else {
            int terrainHeight = MinecraftAccess.mc
                  .level
                  .getHeight(Heightmap.Types.MOTION_BLOCKING, sampleX, sampleZ)
               - 1;
            waterColumn = MinecraftAccess.mc
               .level
               .getFluidState(this.waterColumnCursor.set(sampleX, terrainHeight, sampleZ))
               .is(FluidTags.WATER);
            this.waterColumnCache.put(columnKey, waterColumn);
         }

         if (waterColumn) {
            waterSamples++;
         }
      }

      return (double)waterSamples / sampleCount;
   }

   private BlockPos floorPosition(Vec3 position) {
      return position == null
         ? null
         : new BlockPos((int)Math.floor(position.x), (int)Math.floor(position.y), (int)Math.floor(position.z));
   }

   private VBSuckerTargetPlanner.Landing simulateDiveLanding(
      ItemEntity entity, Vec3 position, Vec3 velocity, AABB bounds
   ) {
      int ticks = 0;

      while (ticks < 80 && velocity.y < DIVE_MIN_DOWNWARD_VELOCITY) {
         velocity = this.applyItemGravityOrBuoyancy(entity, velocity, true);
         Vec3 collisionVelocity = Entity.collideBoundingBox(
            entity, velocity, bounds, MinecraftAccess.mc.level, List.of(), false, false
         );
         position = position.add(collisionVelocity);
         bounds = bounds.move(collisionVelocity);
         ticks++;
         boolean verticalCollision = Math.abs(collisionVelocity.y - velocity.y) > DIVE_COLLISION_EPSILON;
         velocity = new Vec3(
            collisionVelocity.x * DIVE_X_DRAG, verticalCollision ? 0.0 : collisionVelocity.y * DIVE_Y_DRAG, collisionVelocity.z * DIVE_Z_DRAG
         );
         if (verticalCollision) {
            break;
         }
      }

      return Double.isNaN(MoveGeom.diveSurface(this.collisionVoxels, position.x, position.y, position.z))
         ? null
         : new VBSuckerTargetPlanner.Landing(
            position, ticks, List.of(), this.floorPosition(position), List.of(), this.plannerTick, true
         );
   }

   VBSuckerTargetPlanner(VBSucker module) {
      this.cachedMoveSpeed = INITIAL_MOVE_SPEED;
      this.knockFlightCache = new Long2BooleanOpenHashMap();
      this.knockFlightCacheTick = INITIAL_KNOCK_CACHE_TICK;
      this.waterColumnCache = new Long2BooleanOpenHashMap();
      this.waterColumnCacheTick = INITIAL_WATER_CACHE_TICK;
      this.waterColumnCursor = new BlockPos.MutableBlockPos();
      this.candidates = Collections.emptyList();
      this.module = module;
   }

   private boolean isWithinVerticalPickupRange(AABB bounds, Vec3 position) {
      return position != null
         && position.y >= bounds.minY - LOWER_VERTICAL_PICKUP_MARGIN
         && position.y <= bounds.maxY + UPPER_VERTICAL_PICKUP_MARGIN + UPPER_VERTICAL_PICKUP_REACH;
   }

   BlockPos mainlandEscapeGoal(sg.PlanningVector3 position, BlockPos previousGoal) {
      VBSuckerTargetPlanner.ReachSnap snapshot = this.reachabilitySnapshot;
      if (snapshot != null && !snapshot.mainland.isEmpty()) {
         double moveSpeed = Math.max(MIN_ESCAPE_MOVE_SPEED, this.estimateMoveSpeed());
         BlockPos bestGoal = null;
         double bestCost = INITIAL_ESCAPE_COST;
         double previousGoalCost = INITIAL_PREVIOUS_ESCAPE_COST;

         for (long cellKey : snapshot.mainland) {
            Integer steps = snapshot.steps.get(cellKey);
            if (steps != null) {
               BlockPos cellPosition = BlockPos.of(cellKey);
               double cellCost = steps.intValue();
               if (position != null) {
                  cellCost += ESCAPE_DISTANCE_WEIGHT
                     * Math.hypot(
                        cellPosition.getX() + ESCAPE_CELL_CENTER_X - position.x(),
                        cellPosition.getZ() + ESCAPE_CELL_CENTER_Z - position.z()
                     )
                     / moveSpeed;
               }

               if (previousGoal != null && cellKey == previousGoal.asLong()) {
                  previousGoalCost = cellCost;
               }

               if (cellCost < bestCost) {
                  bestCost = cellCost;
                  bestGoal = cellPosition;
               }
            }
         }

         return previousGoal != null && previousGoalCost <= bestCost + PREVIOUS_ESCAPE_COST_ALLOWANCE
            ? previousGoal
            : bestGoal;
      } else {
         return null;
      }
   }

   boolean canSimulateKnockFlight(sg.PlanningVector3 start, sg.PlanningVector3 threat) {
      if (start != null && threat != null && MinecraftAccess.mc.level != null && MinecraftAccess.mc.player != null) {
         double awayX = start.x() - threat.x();
         double awayZ = start.z() - threat.z();
         double horizontalDistance = Math.hypot(awayX, awayZ);
         if (horizontalDistance < KNOCK_MIN_HORIZONTAL_DISTANCE) {
            return false;
         }

         if (this.plannerTick - this.knockFlightCacheTick > KNOCK_CACHE_MAX_AGE_TICKS || this.knockFlightCacheLevel != MinecraftAccess.mc.level) {
            this.knockFlightCache.clear();
            this.knockFlightCacheTick = this.plannerTick;
            this.knockFlightCacheLevel = MinecraftAccess.mc.level;
            this.knockFlightVoxels = new WorldVoxels(MinecraftAccess.mc.level, MinecraftAccess.mc.player);
         }

         int startX = (int)Math.floor(start.x());
         int startY = (int)Math.floor(start.y() + KNOCK_START_Y_EPSILON);
         int startZ = (int)Math.floor(start.z());
         long cacheKey = BlockPos.asLong(startX, startY, startZ) * KNOCK_CACHE_START_HASH_FACTOR
            + (long)Math.floor(threat.x()) * KNOCK_CACHE_THREAT_HASH_FACTOR
            + (long)Math.floor(threat.z());
         if (this.knockFlightCache.containsKey(cacheKey)) {
            return this.knockFlightCache.get(cacheKey);
         }

         boolean canLand = false;

         for (int simulationStartY = startY + 1;
            simulationStartY >= startY - 3;
            simulationStartY--
         ) {
            if (MoveGeom.supported(this.knockFlightVoxels, start.x(), simulationStartY, start.z())
               && MoveGeom.bodyFits(this.knockFlightVoxels, start.x(), simulationStartY, start.z())) {
               double knockScale = KNOCK_HORIZONTAL_SPEED / horizontalDistance;
               canLand = MoveGeom.knockFlight(
                     this.knockFlightVoxels,
                     start.x(),
                     simulationStartY,
                     start.z(),
                     awayX * knockScale,
                     KNOCK_VERTICAL_SPEED,
                     awayZ * knockScale,
                     0.0F,
                     0,
                     false,
                     simulationStartY,
                     null
                  )
                  > 0;
               break;
            }
         }

         this.knockFlightCache.put(cacheKey, canLand);
         return canLand;
      } else {
         return false;
      }
   }

   private boolean isStandableOrWaterSurface(BlockPos position) {
      return this.isStandable(position) || this.isWaterSurface(position);
   }

   List<VBSuckerTargetPlanner.TargetEntry> targets() {
      return Collections.unmodifiableList(this.targets);
   }

   private VBSuckerTargetPlanner.ReachSnap buildReachabilitySnapshot(BlockPos origin, sg.WorldReachabilitySearch.Params params) {
      long startedNanos = System.nanoTime();
      long queriesBefore = this.worldGeometry.cellCache.queryCount;
      long missesBefore = this.worldGeometry.cellCache.cacheMissCount;
      sg.WorldReachabilitySearch.Snap snapshot = sg.WorldReachabilitySearch.search(
         this.worldGeometry.cellCache,
         origin.getX(),
         origin.getY(),
         origin.getZ(),
         params
      );
      int cacheRadius = sg.WorldReachabilitySearch.cacheHorizontalRadius(params) + 3;
      this.worldGeometry
         .cellCache
         .setActiveBounds(
            origin.getX() - cacheRadius,
            origin.getY() - params.verticalRadius - 6,
            origin.getZ() - cacheRadius,
            origin.getX() + cacheRadius,
            origin.getY() + params.verticalRadius + 6,
            origin.getZ() + cacheRadius
         );
      VBSuckerPerformanceProfiler.recordSnapshot(
         System.nanoTime() - startedNanos,
         this.worldGeometry.cellCache.queryCount - queriesBefore,
         this.worldGeometry.cellCache.cacheMissCount - missesBefore,
         snapshot.costs.size()
      );
      return new VBSuckerTargetPlanner.ReachSnap(
         origin,
         snapshot.costs,
         snapshot.alternateExitCosts,
         snapshot.mainLand,
         snapshot.returnable,
         snapshot.alternateCosts,
         snapshot.waterTouchedPath,
         params.walkCost
      );
   }

   private sg.WorldReachabilitySearch.Params reachabilityParams() {
      VBSucker.TargetSettings targetSettings = this.module.getVbSettings().target();
      sg.WorldReachabilitySearch.Params params = new sg.WorldReachabilitySearch.Params();
      params.walkCost = 1.0 / Math.max(MIN_REACHABILITY_MOVE_SPEED, this.estimateMoveSpeed());
      params.horizontalRadius = Math.max(18, Math.min(48, (int)Math.ceil(this.module.getSearchRadius().getValue().floatValue()) + 4));
      params.verticalRadius = Math.min(48, params.horizontalRadius / 2);
      params.maxReachedNodes = Math.max(
         targetSettings.reachMinNodes(),
         Math.min(targetSettings.reachMaxNodes(), (int)(this.square(this.module.getSearchRadius().getValue().floatValue()) * REACHABILITY_NODE_RANGE_FACTOR))
      );
      params.maxFallDistance = this.maxDryFallHeight();
      params.waterCost = WATER_STEP_COST;
      params.alternateWaterCost = WATER_TICKS_PER_BLOCK;
      return params;
   }

   BlockPos findNearbyReachable(sg.PlanningVector3 position, double radius, boolean excludeTraps, boolean requireMainland) {
      return this.findNearbyReachable(position, radius, excludeTraps, requireMainland, false);
   }

   private BlockPos chooseSnapshotOrigin() {
      if (MinecraftAccess.mc.player == null) {
         return null;
      }

      BlockPos playerBlockPosition = MinecraftAccess.mc.player.blockPosition();
      BlockPos bestOrigin = null;
      double bestDistanceSquared = INITIAL_SNAPSHOT_ORIGIN_DISTANCE_SQUARED;

      for (int offsetX = -1; offsetX <= 1; offsetX++) {
         for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
            for (int offsetY = -2; offsetY <= 2; offsetY++) {
               BlockPos standablePosition = playerBlockPosition.offset(
                  offsetX, offsetY, offsetZ
               );
               if (this.isStandable(standablePosition)) {
                  double distanceSquared = MinecraftAccess.mc.player.position().distanceToSqr(Vec3.atCenterOf(standablePosition));
                  if (distanceSquared < bestDistanceSquared) {
                     bestDistanceSquared = distanceSquared;
                     bestOrigin = standablePosition.immutable();
                  }
               }
            }
         }
      }

      if (bestOrigin != null) {
         return bestOrigin;
      }

      if (MinecraftAccess.mc.player.isInWater()) {
         for (int offsetX = -1; offsetX <= 1; offsetX++) {
            for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
               for (int offsetY = -2; offsetY <= 1; offsetY++) {
                  BlockPos waterPosition = playerBlockPosition.offset(
                     offsetX, offsetY, offsetZ
                  );
                  if (this.isWaterSurface(waterPosition)) {
                     double distanceSquared = MinecraftAccess.mc.player.position().distanceToSqr(Vec3.atCenterOf(waterPosition));
                     if (distanceSquared < bestDistanceSquared) {
                        bestDistanceSquared = distanceSquared;
                        bestOrigin = waterPosition.immutable();
                     }
                  }
               }
            }
         }

         if (bestOrigin != null) {
            return bestOrigin;
         }
      }

      int maxDownDistance = 6;

      for (int downDistance = 0; downDistance <= maxDownDistance; downDistance++) {
         BlockPos positionBelow = playerBlockPosition.below(downDistance);
         if (this.isStandable(positionBelow)) {
            return positionBelow.immutable();
         }
      }

      int maxUpDistance = 2;

      for (int upDistance = 1; upDistance <= maxUpDistance; upDistance++) {
         BlockPos positionAbove = playerBlockPosition.above(upDistance);
         if (this.isStandable(positionAbove)) {
            return positionAbove.immutable();
         }
      }

      return null;
   }

   private boolean advanceCubeQueue() {
      if (this.scanningCube != null) {
         return true;
      }

      VBSuckerTargetPlanner.Cube nextCube = this.cubeScanQueue.pollFirst();
      if (nextCube == null) {
         return false;
      }

      this.queuedCubes.remove(nextCube);
      if (this.scannedCubes.contains(nextCube)) {
         return this.advanceCubeQueue();
      }

      this.scanningCube = nextCube;
      this.cubeBlockIndex = 0;
      this.detectedStair = null;
      this.hasSlab = false;
      return true;
   }

   private BlockPos findStandableHeight(int x, int z, int minY, int maxY) {
      for (int y = maxY; y >= minY; y--) {
         BlockPos position = new BlockPos(x, y, z);
         if (this.hasSolidSupport(position)) {
            return position.immutable();
         }
      }

      return null;
   }

   private Integer scanCubeMinMagmaHeight(VBSuckerTargetPlanner.Cube cube) {
      if (cube != null && MinecraftAccess.mc.level != null) {
         int minX = cube.x() << 4;
         int minY = Math.max(0, cube.y() << 4);
         int minZ = cube.z() << 4;
         int maxY = Math.min(255, minY + 15);
         Integer minMagmaHeight = null;

         for (int x = minX;
            x < minX + 16;
            x++
         ) {
            for (int y = minY;
               y <= maxY;
               y++
            ) {
               for (int z = minZ;
                  z < minZ + 16;
                  z++
               ) {
                  if (MinecraftAccess.mc
                           .level
                           .getBlockState(new BlockPos(x, y, z))
                           .getBlock()
                        == Blocks.MAGMA_BLOCK
                     && (minMagmaHeight == null || y < minMagmaHeight)) {
                     minMagmaHeight = y;
                  }
               }
            }
         }

         return minMagmaHeight;
      } else {
         return null;
      }
   }

   sg.PlanningVector3 patrolAnchorVector() {
      return this.patrolAnchor == null ? null : new sg.PlanningVector3(this.patrolAnchor.getX() + PATROL_VECTOR_CENTER_X, this.patrolAnchor.getY(), this.patrolAnchor.getZ() + PATROL_VECTOR_CENTER_Z);
   }

   sg.LootReachability lootReachability() {
      return new sg.LootReachability() {
         private static final double DROP_HEIGHT_COST = 4.5;
         private static final double MAX_START_DISTANCE = 1.5;
         private static final double CELL_Y_EPSILON = 0.01;

         @Override
         public int getLandingArrivalCost(sg.PlanningVector3 start, sg.PlanningVector3 end, double minDistance) {
            BlockPos landingGoal = VBSuckerTargetPlanner.this.cachedLandingGoal(start, end, minDistance);
            VBSuckerTargetPlanner.ReachSnap snapshot = VBSuckerTargetPlanner.this.reachabilitySnapshot;
            if (landingGoal != null && snapshot != null) {
               Integer travelTicks = snapshot.time.get(landingGoal.asLong());
               return travelTicks == null
                  ? -1
                  : (int)Math.round(travelTicks.intValue() + DROP_HEIGHT_COST * Math.max(0.0, start.y() - landingGoal.getY()));
            } else {
               return -1;
            }
         }

         @Override
         public boolean hasReachableLanding(
            sg.PlanningVector3 start, sg.PlanningVector3 end, double minDistance
         ) {
            return VBSuckerTargetPlanner.this.cachedLandingGoal(start, end, minDistance) != null;
         }

         @Override
         public int getExitCost(sg.PlanningVector3 position) {
            return VBSuckerTargetPlanner.this.exitCost(position);
         }

         @Override
         public double getWaterFraction(sg.PlanningVector3 start, sg.PlanningVector3 end) {
            return VBSuckerTargetPlanner.this.waterFractionAlongSegment(start.x(), start.z(), end.x(), end.z());
         }

         @Override
         public int getTravelCost(sg.PlanningVector3 start, sg.PlanningVector3 end, double speed) {
            VBSuckerTargetPlanner.ReachSnap snapshot = VBSuckerTargetPlanner.this.reachabilitySnapshot;
            if (snapshot != null && !snapshot.time.isEmpty() && MinecraftAccess.mc.player != null) {
               if (Math.hypot(start.x() - MinecraftAccess.mc.player.getX(), start.z() - MinecraftAccess.mc.player.getZ())
                  > MAX_START_DISTANCE) {
                  return -1;
               }

               int submergedTravelTicks = VBSuckerTargetPlanner.this.submergedSurfaceTravelCost(snapshot, end);
               if (submergedTravelTicks >= 0) {
                  return submergedTravelTicks;
               }

               int endX = (int)Math.floor(end.x());
               int endZ = (int)Math.floor(end.z());
               int endY = (int)Math.floor(end.y() + CELL_Y_EPSILON);

               for (int heightOffset : new int[]{0, 1, -1}) {
                  Integer cellTravelTicks = snapshot.time
                     .get(BlockPos.asLong(endX, endY + heightOffset, endZ));
                  if (cellTravelTicks != null) {
                     return cellTravelTicks;
                  }
               }

               Integer minNearbyTravelTicks = null;

               for (int offsetX = -1; offsetX <= 1; offsetX++) {
                  for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
                     for (int offsetY = -1; offsetY <= 1; offsetY++) {
                        Integer nearbyTravelTicks = snapshot.time
                           .get(
                              BlockPos.asLong(
                                 endX + offsetX,
                                 endY + offsetY,
                                 endZ + offsetZ
                              )
                           );
                        if (nearbyTravelTicks != null
                           && (minNearbyTravelTicks == null || nearbyTravelTicks < minNearbyTravelTicks)) {
                           minNearbyTravelTicks = nearbyTravelTicks;
                        }
                     }
                  }
               }

               return minNearbyTravelTicks == null ? -1 : minNearbyTravelTicks + 2;
            } else {
               return -1;
            }
         }

         @Override
         public boolean hasNearbyReachableCell(sg.PlanningVector3 position) {
            return VBSuckerTargetPlanner.this.isNearbyReachable(position);
         }

         @Override
         public boolean canSimulateKnockFlight(sg.PlanningVector3 start, sg.PlanningVector3 threat) {
            return VBSuckerTargetPlanner.this.canSimulateKnockFlight(start, threat);
         }
      };
   }

   boolean isMovementSeverelySlowed() {
      if (MinecraftAccess.mc.player == null) {
         return false;
      } else {
         return MinecraftAccess.mc.player.isFullyFrozen() ? true : !MinecraftAccess.mc.player.isInWater() && this.movementAttributeWithoutSprint(false) < SEVERE_SLOWNESS_ATTRIBUTE_THRESHOLD;
      }
   }

   private VBSuckerTargetPlanner.Cube cubeContaining(Vec3 position) {
      int cubeX = (int)Math.floor(position.x) >> 4;
      int cubeY = (int)Math.floor(position.y) >> 4;
      int cubeZ = (int)Math.floor(position.z) >> 4;
      return new VBSuckerTargetPlanner.Cube(cubeX, cubeY, cubeZ);
   }

   Baritone.TrapCells trappedCells() {
      VBSuckerTargetPlanner.ReachSnap snapshot = this.reachabilitySnapshot;
      return snapshot != null && !snapshot.back.isEmpty() && !snapshot.steps.isEmpty()
         ? (x, y, z) -> {
            long cellKey = BlockPos.asLong(x, y, z);
            return snapshot.steps.containsKey(cellKey)
               && !snapshot.back.contains(cellKey);
         }
         : null;
   }

   boolean hasReachableHeightAtGoal(sg.PlanningVector3 position, BlockPos goal) {
      VBSuckerTargetPlanner.ReachSnap snapshot = this.reachabilitySnapshot;
      if (snapshot != null && position != null && goal != null) {
         int blockX = (int)Math.floor(position.x());
         int blockZ = (int)Math.floor(position.z());

         for (int heightOffset = -1; heightOffset <= 1; heightOffset++) {
            if (snapshot.steps
               .containsKey(BlockPos.asLong(blockX, goal.getY() + heightOffset, blockZ))
               )
             {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private VBSuckerTargetPlanner.Landing predictStableLanding(ItemEntity entity, long now) {
      Vec3 position = entity.position();
      Vec3 velocity = entity.getDeltaMovement();
      VBSuckerTargetPlanner.FlightMemory flightMemory = this.flightMemories.get(entity.getUUID());
      long cacheMaxAgeMillis = LANDING_CACHE_MAX_AGE_MILLIS;
      double maxPositionDifferenceSquared = LANDING_CACHE_POSITION_TOLERANCE_SQUARED;
      double maxVelocityDifferenceSquared = LANDING_CACHE_VELOCITY_TOLERANCE_SQUARED;
      if (flightMemory != null
         && now - flightMemory.at() < cacheMaxAgeMillis
         && flightMemory.onGround() == entity.onGround()
         && flightMemory.pos().distanceToSqr(position) <= maxPositionDifferenceSquared
         && flightMemory.motion().distanceToSqr(velocity) <= maxVelocityDifferenceSquared) {
         return flightMemory.landing();
      } else if (entity.onGround()
         && flightMemory != null
         && flightMemory.onGround()
         && flightMemory.landing() != null
         && this.landingPathMatchesPosition(flightMemory.landing(), position)) {
         return flightMemory.landing();
      } else {
         VBSuckerTargetPlanner.Landing landing = this.simulateItemLanding(entity);
         if (!entity.onGround() && !landing.dive()) {
            VBSuckerTargetPlanner.Landing stableLanding = this.stabilizeLandingCell(flightMemory, landing);
            BlockPos candidateCell = landing.cell();
            int candidateHits = flightMemory != null
                  && candidateCell != null
                  && candidateCell.equals(flightMemory.candidateCell())
               ? flightMemory.candidateHits() + 1
               : (candidateCell == null ? 0 : 1);
            this.flightMemories
               .put(
                  entity.getUUID(),
                  new VBSuckerTargetPlanner.FlightMemory(
                     now,
                     position,
                     velocity,
                     entity.onGround(),
                     stableLanding,
                     candidateCell,
                     candidateHits
                  )
               );
            return stableLanding;
         } else {
            this.flightMemories
               .put(
                  entity.getUUID(),
                  new VBSuckerTargetPlanner.FlightMemory(
                     now,
                     position,
                     velocity,
                     entity.onGround(),
                     landing,
                     landing.cell(),
                     1
                  )
               );
            return landing;
         }
      }
   }

   private void enqueueCube(VBSuckerTargetPlanner.Cube cube) {
      if (cube != null && !this.scannedCubes.contains(cube) && this.queuedCubes.add(cube)) {
         this.cubeScanQueue.addLast(cube);
      }
   }

   boolean isTrappedCell(BlockPos position) {
      VBSuckerTargetPlanner.ReachSnap snapshot = this.reachabilitySnapshot;
      return snapshot != null
         && !snapshot.back.isEmpty()
         && snapshot.steps.containsKey(position.asLong())
         && !snapshot.back.contains(position.asLong());
   }

   private void updateItemMemories(long now, Set<UUID> queuedIds) {
      this.itemMemories.forEach((itemId, itemMemory) -> {
         if (queuedIds.contains(itemId)) {
            if (itemMemory.queuedSince == 0L) {
               itemMemory.queuedSince = now;
            }
         } else {
            itemMemory.queuedSince = 0L;
         }
      });
      long memoryTimeoutMillis = this.module.getVbSettings().target().queueMemory();
      this.itemMemories.entrySet().removeIf(itemEntry -> now - itemEntry.getValue().lastSeenAt > memoryTimeoutMillis);
      this.flightMemories.entrySet().removeIf(flightEntry -> now - flightEntry.getValue().at() > memoryTimeoutMillis);
   }

   private VBSuckerTargetPlanner.Landing retainPreviousLandingCell(VBSuckerTargetPlanner.FlightMemory flightMemory, VBSuckerTargetPlanner.Landing landing) {
      return flightMemory != null
            && !flightMemory.onGround()
            && flightMemory.landing() != null
            && flightMemory.landing().cell() != null
         ? new VBSuckerTargetPlanner.Landing(
            flightMemory.landing().pos(),
            landing.ticks(),
            landing.samples(),
            flightMemory.landing().cell(),
            landing.path(),
            landing.at()
         )
         : landing;
   }

   private double fluidImmersionHeight(AABB bounds, TagKey<Fluid> fluidTag) {
      if (MinecraftAccess.mc.level == null) {
         return 0.0;
      }

      AABB innerBounds = bounds.deflate(FLUID_BOUNDS_DEFLATION);
      int minX = (int)Math.floor(innerBounds.minX);
      int maxX = (int)Math.ceil(innerBounds.maxX);
      int minY = (int)Math.floor(innerBounds.minY);
      int maxY = (int)Math.ceil(innerBounds.maxY);
      int minZ = (int)Math.floor(innerBounds.minZ);
      int maxZ = (int)Math.ceil(innerBounds.maxZ);
      double maxImmersionHeight = 0.0;
      BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

      for (int x = minX;
         x < maxX;
         x++
      ) {
         for (int y = minY;
            y < maxY;
            y++
         ) {
            for (int z = minZ;
               z < maxZ;
               z++
            ) {
               cursor.set(x, y, z);
               FluidState fluidState = MinecraftAccess.mc.level.getFluidState(cursor);
               if (fluidState.is(fluidTag)) {
                  double surfaceY = y
                     + fluidState.getHeight(MinecraftAccess.mc.level, cursor);
                  if (surfaceY >= innerBounds.minY) {
                     maxImmersionHeight = Math.max(maxImmersionHeight, surfaceY - innerBounds.minY);
                  }
               }
            }
         }
      }

      return maxImmersionHeight;
   }

   private boolean isFluidCell(long cellKey) {
      return MinecraftAccess.mc.level != null && !MinecraftAccess.mc.level.getFluidState(BlockPos.of(cellKey)).isEmpty();
   }

   private int maxDryFallHeight() {
      try {
         Integer configuredMaxFall = BaritoneAPI.getSettings().maxFallHeightNoWater.value;
         return configuredMaxFall == null ? 3 : Math.max(1, Math.min(4, configuredMaxFall));
      } catch (Throwable ignoredSettingsFailure) {
         return 3;
      }
   }

   private double candidateScore(
      VBSuckerTargetPlanner.Candidate candidate, int queueIndex, double distance, double travelTicks
   ) {
      VBSucker.ScoreSettings scoreSettings = this.module.getVbSettings().score();
      double contestScale = Math.max(0.0, this.module.getPlayerAvoidance().getValue().floatValue());
      double contestPenalty = candidate.playerRisk
         * (candidate.onGround ? scoreSettings.contestGround() : scoreSettings.contestAir())
         * contestScale;
      double waitBonus = Math.min(candidate.queuedFor / MILLIS_PER_QUEUE_SECOND, MAX_QUEUE_WAIT_BONUS_SECONDS) * scoreSettings.waitBonus();
      double stackBonus = Math.min(candidate.count, 64) * scoreSettings.stackBonus();
      double ageBonus = Math.min(candidate.entity.getAge(), 200) * scoreSettings.ageBonus();
      double travelPenalty = (
            distance * scoreSettings.distWeight() + travelTicks * scoreSettings.travelWeight()
         )
         / scoreSettings.itemWeight();
      double landingWaitTicks = candidate.onGround ? 0.0 : Math.max(0.0, candidate.landingDelay - travelTicks);
      travelPenalty += landingWaitTicks * scoreSettings.travelWeight();
      travelPenalty += contestPenalty
         + candidate.reachSteps * REACH_STEP_SCORE_WEIGHT
         + (candidate.onGround ? 0.0 : scoreSettings.airbornePenalty())
         + queueIndex * scoreSettings.chainPenalty();
      return travelPenalty - (waitBonus + stackBonus + ageBonus);
   }

   private VBSuckerTargetPlanner.GoalResult selectPickupGoal(
      ItemEntity entity, VBSuckerTargetPlanner.Landing landing, VBSuckerTargetPlanner.ReachSnap snapshot
   ) {
      if (MinecraftAccess.mc.player != null && MinecraftAccess.mc.level != null && !snapshot.steps.isEmpty()) {
         Vec3 exactPosition = entity.position();
         Vec3 landingPosition = landing == null ? null : landing.pos();
         double pickupRadiusSquared = this.square(Math.min(this.module.getReachDistance(), MAX_GOAL_PICKUP_RADIUS));
         if (this.isWithinPickupRange(MinecraftAccess.mc.player.getBoundingBox(), exactPosition, pickupRadiusSquared)) {
            return new VBSuckerTargetPlanner.GoalResult(snapshot.origin, 0);
         }

         boolean diving = landing != null && landing.dive();
         boolean requiresLandingGoal = !diving && (!entity.onGround() || entity.isInWater());
         BlockPos exactCell = this.floorPosition(exactPosition);
         Integer exactSteps = snapshot.steps.get(exactCell.asLong());
         if (!requiresLandingGoal
            && exactSteps != null
            && this.canPickUpFromCell(exactCell, exactPosition, landingPosition)) {
            return new VBSuckerTargetPlanner.GoalResult(exactCell, exactSteps);
         }

         LinkedHashSet<BlockPos> pickupGoals = this.collectPickupGoals(exactPosition, landing, snapshot);
         BlockPos bestGoal = null;
         int bestSteps = INITIAL_PICKUP_GOAL_STEPS;
         double bestDistanceSquared = INITIAL_PICKUP_GOAL_DISTANCE_SQUARED;
         boolean bestTrapped = true;

         for (BlockPos goal : pickupGoals) {
            Integer steps = snapshot.steps.get(goal.asLong());
            if (steps != null) {
               boolean trapped = !snapshot.back.isEmpty()
                  && !snapshot.back.contains(goal.asLong());
               if (!trapped || bestTrapped) {
                  AABB goalBounds = this.cellBounds(goal);
                  if (requiresLandingGoal
                     ? this.airbornePickupGoal(
                        goalBounds,
                        steps,
                        exactPosition,
                        landing,
                        pickupRadiusSquared
                     )
                     : this.isWithinVerticalPickupRange(goalBounds, exactPosition)
                        || landingPosition != null && this.isWithinVerticalPickupRange(goalBounds, landingPosition)) {
                     double distanceSquared = this.distanceSquaredToBounds(goalBounds, exactPosition);
                     if (landingPosition != null) {
                        distanceSquared = Math.min(distanceSquared, this.distanceSquaredToBounds(goalBounds, landingPosition));
                     }

                     if (bestTrapped && !trapped
                        || steps < bestSteps
                        || steps == bestSteps && distanceSquared < bestDistanceSquared) {
                        bestSteps = steps;
                        bestDistanceSquared = distanceSquared;
                        bestGoal = goal;
                        bestTrapped = trapped;
                     }
                  }
               }
            }
         }

         if (diving) {
            VBSuckerTargetPlanner.GoalResult surfaceGoal = this.submergedPickupGoal(landingPosition, snapshot);
            if (surfaceGoal != null
               && (bestGoal == null || bestTrapped || surfaceGoal.steps < bestSteps)) {
               return surfaceGoal;
            }
         }

         return bestGoal == null ? null : new VBSuckerTargetPlanner.GoalResult(bestGoal, bestSteps);
      } else {
         return null;
      }
   }

   private void beginGeometryFrame(long now) {
      this.worldGeometry.beginFrame();
      if (now - this.lastStandCacheCleanupAt > this.module.getVbSettings().target().standCacheCleanup()) {
         this.lastStandCacheCleanupAt = now;
         if (MinecraftAccess.mc.player != null) {
            this.worldGeometry.cellCache.trimToChunkRadius(MinecraftAccess.mc.player.getBlockX(), MinecraftAccess.mc.player.getBlockZ(), 7);
         }
      }
   }

   private void refreshPatrolPoints(long now) {
      long refreshIntervalMillis = PATROL_REFRESH_INTERVAL_MILLIS;
      if (now - this.patrolUpdatedAt >= refreshIntervalMillis) {
         this.patrolUpdatedAt = now;
         this.patrolPoints.clear();
         if (MinecraftAccess.mc.level != null && this.patrolAnchor != null) {
            Integer minMagmaY = this.findMinMagmaHeight(this.patrolAnchor);
            if (minMagmaY == null) {
               this.patrolCenter = null;
            } else {
               int heightRadius = 3;
               int minY = Math.max(2, minMagmaY - heightRadius);
               int maxY = Math.min(254, minMagmaY + heightRadius);
               int angleStepDegrees = Math.clamp(this.module.getPatrolPointSpacing().getValue().intValue(), 30, 180);
               int pointCount = Math.clamp((int)Math.round(FULL_CIRCLE_DEGREES / angleStepDegrees), 4, 32);
               double patrolRadius = Math.max(MIN_PATROL_RADIUS, this.module.getPatrolRadius());
               Set<Long> seenPointKeys = new HashSet<>();

               for (int pointIndex = 0; pointIndex < pointCount; pointIndex++) {
                  double angleRadians = FULL_CIRCLE_RADIANS * pointIndex / pointCount;
                  double pointX = this.patrolAnchor.getX() + PATROL_ANCHOR_CENTER_X + Math.cos(angleRadians) * patrolRadius;
                  double pointZ = this.patrolAnchor.getZ() + PATROL_ANCHOR_CENTER_Z + Math.sin(angleRadians) * patrolRadius;
                  BlockPos standablePoint = this.findNearbyStandableColumn(
                     pointX, pointZ, minY, maxY
                  );
                  if (standablePoint != null && seenPointKeys.add(standablePoint.asLong())) {
                     this.patrolPoints.add(standablePoint.immutable());
                  }
               }

               if (this.patrolPoints.isEmpty()) {
                  this.patrolCenter = null;
               } else {
                  this.patrolCenter = Vec3.atCenterOf(this.patrolAnchor);
               }
            }
         } else {
            this.patrolCenter = null;
         }
      }
   }

   private void scanQueuedCubes(long now) {
      if (MinecraftAccess.mc.level != null) {
         long scanIntervalMillis = CUBE_SCAN_INTERVAL_MILLIS;
         if (now >= this.nextCubeScanAt) {
            int blockBudget = 8000;
            int scannedBlocks = 0;

            while (scannedBlocks < blockBudget && this.advanceCubeQueue()) {
               BlockPos position = this.cubeBlockPosition(this.scanningCube, this.cubeBlockIndex++);
               if (position != null) {
                  BlockState blockState = MinecraftAccess.mc.level.getBlockState(position);
                  this.recordMagmaHeight(position, blockState);
                  this.detectPatrolAnchor(position, blockState);
               }

               scannedBlocks++;
               if (this.cubeBlockIndex >= 4096) {
                  this.finishCubeScan();
               }
            }

            this.nextCubeScanAt = now + scanIntervalMillis;
         }
      }
   }

   private static boolean isForwardOf(
      BlockPos cell, sg.PlanningVector3 start, sg.PlanningVector3 end, double minDistance
   ) {
      double cellDeltaX = cell.getX() + FORWARD_CONE_CELL_CENTER_X - start.x();
      double cellDeltaZ = cell.getZ() + FORWARD_CONE_CELL_CENTER_Z - start.z();
      double directionX = end.x() - start.x();
      double directionZ = end.z() - start.z();
      double directionLength = Math.hypot(directionX, directionZ);
      if (!(directionLength < FORWARD_CONE_DIRECTION_EPSILON) && !(Math.hypot(cellDeltaX, cellDeltaZ) < minDistance)) {
         double forwardDistance = (
               cellDeltaX * directionX + cellDeltaZ * directionZ
            )
            / directionLength;
         double lateralDistance = Math.abs(
               cellDeltaX * directionZ - cellDeltaZ * directionX
            )
            / directionLength;
         return forwardDistance > 0.0 && lateralDistance < forwardDistance;
      } else {
         return false;
      }
   }

   private double distanceSquaredToBounds(AABB bounds, Vec3 position) {
      if (bounds != null && position != null) {
         double deltaX = this.clamp(position.x, bounds.minX, bounds.maxX)
            - position.x;
         double deltaY = this.clamp(position.y, bounds.minY, bounds.maxY)
            - position.y;
         double deltaZ = this.clamp(position.z, bounds.minZ, bounds.maxZ)
            - position.z;
         return deltaX * deltaX
            + deltaY * deltaY
            + deltaZ * deltaZ;
      } else {
         return INVALID_BOUNDS_DISTANCE_SQUARED;
      }
   }

   private VBSuckerTargetPlanner.GoalResult submergedPickupGoal(Vec3 position, VBSuckerTargetPlanner.ReachSnap snapshot) {
      if (position != null
         && snapshot != null
         && !snapshot.steps.isEmpty()
         && !Double.isNaN(MoveGeom.diveSurface(this.collisionVoxels, position.x, position.y, position.z))) {
         int blockX = (int)Math.floor(position.x);
         int blockY = (int)Math.floor(position.y + SUBMERGED_GOAL_Y_EPSILON);
         int blockZ = (int)Math.floor(position.z);
         double pickupRadiusSquared = this.square(Math.min(this.module.getReachDistance(), MAX_SUBMERGED_PICKUP_RADIUS));
         BlockPos bestGoal = null;
         int bestSteps = INITIAL_SUBMERGED_GOAL_STEPS;
         boolean bestTrapped = true;
         BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

         for (int offsetX = -1; offsetX <= 1; offsetX++) {
            for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
               for (int y = blockY;
                  y <= blockY + 6 + 1;
                  y++
               ) {
                  Integer steps = snapshot.steps
                     .get(
                        BlockPos.asLong(
                           blockX + offsetX,
                           y,
                           blockZ + offsetZ
                        )
                     );
                  if (steps != null) {
                     BlockPos cellPosition = new BlockPos(
                        blockX + offsetX,
                        y,
                        blockZ + offsetZ
                     );
                     boolean trapped = !snapshot.back.isEmpty()
                        && !snapshot.back.contains(cellPosition.asLong());
                     if (this.horizontalDistanceSquaredToBounds(this.cellBounds(cellPosition), position) <= pickupRadiusSquared
                        && (!trapped || bestTrapped)
                        && (bestTrapped && !trapped || steps < bestSteps)) {
                        bestGoal = cellPosition;
                        bestSteps = steps;
                        bestTrapped = trapped;
                     }
                     break;
                  }

                  if (MinecraftAccess.mc
                     .level
                     .getFluidState(
                        cursor.set(
                           blockX + offsetX,
                           y,
                           blockZ + offsetZ
                        )
                     )
                     .isEmpty()) {
                     break;
                  }
               }
            }
         }

         return bestGoal == null ? null : new VBSuckerTargetPlanner.GoalResult(bestGoal, bestSteps);
      } else {
         return null;
      }
   }

   private double movementAttributeRatio() {
      if (MinecraftAccess.mc.player == null) {
         return 1.0;
      }

      double baseMovementSpeed = BASE_MOVEMENT_ATTRIBUTE;
      return Math.max(MIN_MOVEMENT_ATTRIBUTE_RATIO, MinecraftAccess.mc.player.getAttributeValue(Attributes.MOVEMENT_SPEED) / baseMovementSpeed);
   }

   BlockPos directionalGoal(sg.PlanningVector3 start, sg.PlanningVector3 end, boolean requireDryRoute) {
      VBSuckerTargetPlanner.ReachSnap snapshot = this.reachabilitySnapshot;
      if (snapshot != null && start != null && end != null) {
         double directionX = end.x() - start.x();
         double directionZ = end.z() - start.z();
         double directionLength = Math.sqrt(
            directionX * directionX + directionZ * directionZ
         );
         if (directionLength < DIRECTIONAL_GOAL_DISTANCE_EPSILON) {
            return null;
         }

         directionX /= directionLength;
         directionZ /= directionLength;
         long bestCellKey = 0L;
         boolean foundGoal = false;
         double bestForwardDistance = 1.0;
         boolean requireReturnSafe = !snapshot.back.isEmpty();

         for (long cellKey : snapshot.steps.keySet()) {
            double cellDeltaX = BlockPos.getX(cellKey) + DIRECTIONAL_CELL_CENTER_X - start.x();
            double cellDeltaZ = BlockPos.getZ(cellKey) + DIRECTIONAL_CELL_CENTER_Z - start.z();
            double forwardDistance = cellDeltaX * directionX
               + cellDeltaZ * directionZ;
            if (!(forwardDistance <= bestForwardDistance)
               && !(
                  Math.abs(cellDeltaX * directionZ - cellDeltaZ * directionX)
                     >= forwardDistance
               )
               && (!requireDryRoute || !(forwardDistance > directionLength + 1.0))
               && (!requireReturnSafe || snapshot.back.contains(cellKey))
               && (
                  !requireDryRoute
                     || !snapshot.wetRoute.contains(cellKey)
                        && !isExcessiveDetour(snapshot, cellKey)
                        && !this.isFluidCell(cellKey)
               )) {
               bestForwardDistance = forwardDistance;
               bestCellKey = cellKey;
               foundGoal = true;
            }
         }

         return foundGoal ? BlockPos.of(bestCellKey) : null;
      } else {
         return null;
      }
   }

   private boolean isStair(BlockState blockState) {
      return blockState != null && blockState.getBlock() instanceof StairBlock;
   }

   double moveSpeedWithoutSprint() {
      double movementSpeed = MinecraftAccess.mc.player.getAttributeValue(Attributes.MOVEMENT_SPEED);
      return MinecraftAccess.mc.player.isSprinting() ? movementSpeed / SPRINT_ATTRIBUTE_MULTIPLIER : movementSpeed;
   }

   boolean reachableHeadingHeight(Vec3 position, float yaw) {
      VBSuckerTargetPlanner.ReachSnap snapshot = this.reachabilitySnapshot;
      if (snapshot != null && !snapshot.steps.isEmpty()) {
         double directionX = -Math.sin(Math.toRadians(yaw));
         double directionZ = Math.cos(Math.toRadians(yaw));
         int baseY = (int)Math.floor(position.y + HEADING_CHECK_Y_EPSILON);

         for (double sampleDistance : new double[]{NEAR_HEADING_CHECK_DISTANCE, FAR_HEADING_CHECK_DISTANCE}) {
            int sampleX = (int)Math.floor(position.x + directionX * sampleDistance);
            int sampleZ = (int)Math.floor(position.z + directionZ * sampleDistance);
            boolean foundHeight = false;

            for (int heightOffset = -1; heightOffset <= 1 && !foundHeight; heightOffset++) {
               foundHeight = snapshot.steps
                  .containsKey(
                     BlockPos.asLong(sampleX, baseY + heightOffset, sampleZ)
                  );
            }

            if (!foundHeight) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private BlockPos evadeLandingGoal(sg.PlanningVector3 start, sg.PlanningVector3 end, double minDistance) {
      if (EVADE_TIME_ENABLED) {
         BlockPos timeWeightedGoal = this.timeWeightedLandingGoal(start, end, minDistance);
         if (timeWeightedGoal != null) {
            return timeWeightedGoal;
         }
      }

      BlockPos nearbyGoal = this.findNearbyReachable(end, FALLBACK_LANDING_SEARCH_RADIUS, true, false, true);
      if (nearbyGoal == null || !isForwardOf(nearbyGoal, start, end, minDistance)) {
         nearbyGoal = this.directionalGoal(start, end, true);
      }

      return nearbyGoal != null && isForwardOf(nearbyGoal, start, end, minDistance)
         ? nearbyGoal
         : null;
   }

   private BlockPos findNearbyStandableColumn(double x, double z, int minY, int maxY) {
      int blockX = (int)Math.floor(x);
      int blockZ = (int)Math.floor(z);

      for (int radius = 0; radius <= 2; radius++) {
         for (int offsetX = -radius;
            offsetX <= radius;
            offsetX++
         ) {
            for (int offsetZ = -radius;
               offsetZ <= radius;
               offsetZ++
            ) {
               BlockPos standablePosition = this.findStandableHeight(
                  blockX + offsetX,
                  blockZ + offsetZ,
                  minY,
                  maxY
               );
               if (standablePosition != null) {
                  return standablePosition.immutable();
               }
            }
         }
      }

      return null;
   }

   BlockPos findNearbyReachable(sg.PlanningVector3 position, double radius) {
      return this.findNearbyReachable(position, radius, false, false);
   }

   private boolean isWaterSurface(BlockPos position) {
      return position != null
         && this.worldGeometry
            .cellCache
            .isWaterSurface(position.getX(), position.getY(), position.getZ());
   }

   double[] landingCoordinates(ItemEntity entity) {
      if (entity != null && !entity.onGround()) {
         VBSuckerTargetPlanner.Landing landing = this.simulateItemLanding(entity);
         return landing != null && landing.pos() != null
            ? new double[]{
               landing.pos().x, landing.pos().y, landing.pos().z, landing.ticks()
            }
            : null;
      } else {
         return null;
      }
   }

   private Vec3 applyItemGravityOrBuoyancy(ItemEntity entity, Vec3 velocity, boolean inWater) {
      return inWater
         ? new Vec3(velocity.x * BUOYANT_ITEM_X_DRAG, velocity.y + (velocity.y < MAX_ITEM_BUOYANCY_VELOCITY ? ITEM_BUOYANCY_ACCELERATION : 0.0), velocity.z * BUOYANT_ITEM_Z_DRAG)
         : velocity.add(0.0, -entity.getGravity(), 0.0);
   }

   private VBSuckerTargetPlanner.ReachSnap refreshReachabilitySnapshot(long now) {
      if (MinecraftAccess.mc.player != null && MinecraftAccess.mc.level != null) {
         VBSucker.TargetSettings targetSettings = this.module.getVbSettings().target();
         BlockPos origin = this.chooseSnapshotOrigin();
         if (origin == null) {
            long staleTimeoutMillis = targetSettings.snapshotStale();
            long airborneStaleTimeoutMillis = AIRBORNE_SNAPSHOT_STALE_MILLIS;
            if (MinecraftAccess.mc.player != null && !MinecraftAccess.mc.player.onGround()) {
               staleTimeoutMillis = Math.max(staleTimeoutMillis, airborneStaleTimeoutMillis);
            }

            return this.reachabilitySnapshot != null && now - this.snapshotUpdatedAt <= staleTimeoutMillis
               ? this.reachabilitySnapshot
               : VBSuckerTargetPlanner.ReachSnap.empty();
         } else {
            if (this.reachabilitySnapshot != null && origin.equals(this.snapshotOrigin)) {
               if (now - this.snapshotUpdatedAt < targetSettings.snapshotRebuild()) {
                  return this.reachabilitySnapshot;
               }

               if (!this.worldGeometry.cellCache.isActiveBoundsDirty() && this.reachabilityParams().sameParameters(this.snapshotParams)) {
                  this.snapshotUpdatedAt = now;
                  return this.reachabilitySnapshot;
               }
            }

            sg.WorldReachabilitySearch.Params params = this.reachabilityParams();
            this.reachabilitySnapshot = this.buildReachabilitySnapshot(origin, params);
            this.snapshotOrigin = origin;
            this.snapshotUpdatedAt = now;
            this.snapshotParams = params;
            return this.reachabilitySnapshot;
         }
      } else {
         return VBSuckerTargetPlanner.ReachSnap.empty();
      }
   }

   private boolean canAcceptItem(ItemStack stack) {
      Inventory inventory = MinecraftAccess.mc.player.getInventory();
      boolean hasCapacity = inventory.getFreeSlot() >= 0
         || inventory.getSlotWithRemainingSpace(stack) >= 0;
      if (!hasCapacity && !this.inventoryFullNoticeShown) {
         this.inventoryFullNoticeShown = true;
         sg.MovementTraceRecorder.appendMark("inventory full for " + BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath());
      } else if (hasCapacity && inventory.getFreeSlot() >= 0) {
         this.inventoryFullNoticeShown = false;
      }

      return hasCapacity;
   }

   void reset() {
      this.targets.clear();
      this.itemMemories.clear();
      this.flightMemories.clear();
      this.queuedItemIds.clear();
      this.worldGeometry.reset();
      this.patrolPoints.clear();
      this.scannedCubes.clear();
      this.queuedCubes.clear();
      this.cubeScanQueue.clear();
      this.minMagmaHeightByCube.clear();
      this.magmaMissRetryAtByCube.clear();
      this.patrolCenter = null;
      this.patrolUpdatedAt = 0L;
      this.patrolAnchor = null;
      this.scanningCube = null;
      this.cubeBlockIndex = 0;
      this.nextCubeScanAt = 0L;
      this.detectedStair = null;
      this.hasSlab = false;
      this.reachabilitySnapshot = null;
      this.snapshotOrigin = null;
      this.snapshotUpdatedAt = 0L;
      this.snapshotParams = null;
      this.desiredDropSeen = false;
      this.lastDesiredDropAt = 0L;
   }

   private List<VBSuckerTargetPlanner.Candidate> prioritizeNearbyCandidates(
      List<VBSuckerTargetPlanner.Candidate> allCandidates,
      List<VBSuckerTargetPlanner.Candidate> existingQueue,
      Vec3 playerPosition,
      int queueLimit
   ) {
      if (queueLimit > 0 && !allCandidates.isEmpty() && playerPosition != null) {
         double nearGroundRadius = NEAR_GROUND_RADIUS;
         double nearAirRadius = NEAR_AIR_RADIUS;
         int maxLandingDelay = 20;
         double nearTargetRadius = NEAR_TARGET_RADIUS;
         double nearGroundRadiusSquared = this.square(nearGroundRadius);
         double nearAirRadiusSquared = this.square(nearAirRadius);
         double nearTargetRadiusSquared = this.square(nearTargetRadius);
         List<VBSuckerTargetPlanner.Candidate> nearbyCandidates = new ArrayList<>();

         for (VBSuckerTargetPlanner.Candidate candidate : allCandidates) {
            Vec3 pickupPosition = this.pickupPosition(candidate);
            if (pickupPosition != null) {
               double distanceSquared = playerPosition.distanceToSqr(pickupPosition);
               if (candidate.onGround && distanceSquared <= nearGroundRadiusSquared) {
                  nearbyCandidates.add(candidate);
               } else if (!candidate.onGround
                  && candidate.landingDelay <= maxLandingDelay
                  && distanceSquared <= nearAirRadiusSquared) {
                  nearbyCandidates.add(candidate);
               }
            }
         }

         this.sortNearbyCandidates(nearbyCandidates, playerPosition);
         Integer currentTargetId = this.module.getPathingController().getCurrentTargetId();
         VBSuckerTargetPlanner.Candidate currentCandidate = currentTargetId == null
            ? null
            : this.candidateByEntityId(allCandidates, currentTargetId);
         VBSuckerTargetPlanner.Candidate anchorCandidate = currentCandidate != null
            ? currentCandidate
            : (existingQueue.isEmpty() ? null : existingQueue.get(0));
         Vec3 anchorPosition = this.pickupPosition(anchorCandidate);
         UUID anchorId = anchorCandidate != null && anchorCandidate.entity != null
            ? anchorCandidate.entity.getUUID()
            : null;
         List<VBSuckerTargetPlanner.Candidate> nearAnchorCandidates = new ArrayList<>();
         if (anchorPosition != null) {
            for (VBSuckerTargetPlanner.Candidate candidate : allCandidates) {
               if (candidate != null
                  && candidate.entity != null
                  && !candidate.entity.getUUID().equals(anchorId)) {
                  Vec3 pickupPosition = this.pickupPosition(candidate);
                  if (pickupPosition != null
                     && !(anchorPosition.distanceToSqr(pickupPosition) > nearTargetRadiusSquared)
                     && (candidate.onGround || candidate.landingDelay <= maxLandingDelay)) {
                     nearAnchorCandidates.add(candidate);
                  }
               }
            }

            this.sortNearbyCandidates(nearAnchorCandidates, anchorPosition);
         }

         List<VBSuckerTargetPlanner.Candidate> prioritizedQueue = new ArrayList<>(
            Math.min(queueLimit, existingQueue.size() + nearbyCandidates.size() + nearAnchorCandidates.size() + 1)
         );

         for (VBSuckerTargetPlanner.Candidate nearbyCandidate : nearbyCandidates) {
            if (prioritizedQueue.size() >= queueLimit) {
               break;
            }

            if (!this.containsCandidateId(prioritizedQueue, nearbyCandidate.entity.getUUID())) {
               prioritizedQueue.add(nearbyCandidate);
            }
         }

         if (anchorCandidate != null
            && anchorCandidate.entity != null
            && prioritizedQueue.size() < queueLimit
            && !this.containsCandidateId(prioritizedQueue, anchorCandidate.entity.getUUID())) {
            prioritizedQueue.add(anchorCandidate);
         }

         for (VBSuckerTargetPlanner.Candidate nearAnchorCandidate : nearAnchorCandidates) {
            if (prioritizedQueue.size() >= queueLimit) {
               break;
            }

            if (!this.containsCandidateId(prioritizedQueue, nearAnchorCandidate.entity.getUUID())) {
               prioritizedQueue.add(nearAnchorCandidate);
            }
         }

         for (VBSuckerTargetPlanner.Candidate queuedCandidate : existingQueue) {
            if (prioritizedQueue.size() >= queueLimit) {
               break;
            }

            if (!this.containsCandidateId(prioritizedQueue, queuedCandidate.entity.getUUID())) {
               prioritizedQueue.add(queuedCandidate);
            }
         }

         return prioritizedQueue.isEmpty() ? existingQueue : prioritizedQueue;
      } else {
         return existingQueue;
      }
   }

   private void addPickupGoalsAround(
      Vec3 anchorPosition,
      Vec3 exactPosition,
      Vec3 landingPosition,
      VBSuckerTargetPlanner.ReachSnap snapshot,
      Set<BlockPos> goals
   ) {
      VBSucker.TargetSettings targetSettings = this.module.getVbSettings().target();
      int blockX = (int)Math.floor(anchorPosition.x);
      int blockY = (int)Math.floor(anchorPosition.y);
      int blockZ = (int)Math.floor(anchorPosition.z);
      int horizontalRadius = this.module.getSearchRadius().getValue() > targetSettings.farRangeThreshold()
         ? targetSettings.farAnchorRadius()
         : targetSettings.nearAnchorRadius();
      int verticalRadius = targetSettings.anchorVertical();

      for (int offsetX = -horizontalRadius;
         offsetX <= horizontalRadius;
         offsetX++
      ) {
         for (int offsetZ = -horizontalRadius;
            offsetZ <= horizontalRadius;
            offsetZ++
         ) {
            for (int offsetY = -verticalRadius;
               offsetY <= verticalRadius;
               offsetY++
            ) {
               BlockPos cellPosition = new BlockPos(
                  blockX + offsetX,
                  blockY + offsetY,
                  blockZ + offsetZ
               );
               if (snapshot.steps.containsKey(cellPosition.asLong())
                  && this.canPickUpFromCell(cellPosition, exactPosition, landingPosition)) {
                  goals.add(cellPosition.immutable());
               }
            }
         }
      }
   }

   private VBSuckerTargetPlanner.Landing centerLandingOnCell(VBSuckerTargetPlanner.Landing landing, BlockPos cell) {
      if (landing != null && cell != null && landing.pos() != null) {
         Vec3 centeredPosition = new Vec3(cell.getX() + LANDING_CELL_CENTER_X, landing.pos().y, cell.getZ() + LANDING_CELL_CENTER_Z);
         return new VBSuckerTargetPlanner.Landing(
            centeredPosition,
            landing.ticks(),
            landing.samples(),
            cell,
            landing.path(),
            landing.at()
         );
      } else {
         return landing;
      }
   }

   private double clamp(double value, double min, double max) {
      return Math.max(min, Math.min(max, value));
   }

   private VBSuckerTargetPlanner.Landing stabilizeLandingCell(VBSuckerTargetPlanner.FlightMemory flightMemory, VBSuckerTargetPlanner.Landing landing) {
      if (landing == null) {
         return null;
      }

      if (landing.cell() == null) {
         return this.retainPreviousLandingCell(flightMemory, landing);
      }

      if (flightMemory != null
         && !flightMemory.onGround()
         && flightMemory.landing() != null
         && flightMemory.landing().cell() != null) {
         BlockPos previousCell = flightMemory.landing().cell();
         if (previousCell.equals(landing.cell())) {
            return this.centerLandingOnCell(landing, previousCell);
         }

         boolean confirmedCandidateCell = landing.cell().equals(flightMemory.candidateCell())
            && flightMemory.candidateHits() >= 1;
         return confirmedCandidateCell
            ? this.centerLandingOnCell(landing, landing.cell())
            : this.centerLandingOnCell(landing, previousCell);
      } else {
         return this.centerLandingOnCell(landing, landing.cell());
      }
   }

   private List<Vec3> remainingLandingPath(VBSuckerTargetPlanner.Landing landing) {
      if (landing != null && landing.path() != null && !landing.path().isEmpty()) {
         int elapsedTicks = (int)Math.max(0L, Math.min(landing.path().size(), this.plannerTick - landing.at()));
         return elapsedTicks == 0
            ? landing.path()
            : landing.path().subList(elapsedTicks, landing.path().size());
      } else {
         return List.of();
      }
   }

   private double floorFriction(Vec3 position) {
      return MinecraftAccess.mc
         .level
         .getBlockState(BlockPos.containing(position.x, position.y - FLOOR_FRICTION_Y_OFFSET, position.z))
         .getBlock()
         .getFriction();
   }

   Integer reachSteps(BlockPos position) {
      VBSuckerTargetPlanner.ReachSnap snapshot = this.reachabilitySnapshot;
      return snapshot != null && position != null
         ? snapshot.steps.get(position.asLong())
         : null;
   }

   private void sortNearbyCandidates(List<VBSuckerTargetPlanner.Candidate> candidates, Vec3 playerPosition) {
      if (candidates != null && candidates.size() >= 2 && playerPosition != null) {
         candidates.sort((first, second) -> {
            if (first.onGround != second.onGround) {
               return first.onGround ? -1 : 1;
            }

            if (!first.onGround && first.landingDelay != second.landingDelay) {
               return Integer.compare(first.landingDelay, second.landingDelay);
            }

            Vec3 firstPosition = this.pickupPosition(first);
            Vec3 secondPosition = this.pickupPosition(second);
            double firstDistanceSquared = firstPosition == null ? NO_FIRST_PICKUP_DISTANCE_SQUARED : playerPosition.distanceToSqr(firstPosition);
            double secondDistanceSquared = secondPosition == null ? NO_SECOND_PICKUP_DISTANCE_SQUARED : playerPosition.distanceToSqr(secondPosition);
            return Double.compare(firstDistanceSquared, secondDistanceSquared);
         });
      }
   }

   private BlockPos timeWeightedLandingGoal(sg.PlanningVector3 start, sg.PlanningVector3 end, double minDistance) {
      VBSuckerTargetPlanner.ReachSnap snapshot = this.reachabilitySnapshot;
      if (snapshot != null && !snapshot.steps.isEmpty()) {
         long bestCellKey = 0L;
         double bestCost = INITIAL_LANDING_GOAL_COST;
         boolean foundGoal = false;
         boolean requireReturnSafe = !snapshot.back.isEmpty();

         for (long cellKey : snapshot.steps.keySet()) {
            double deltaFromEndX = BlockPos.getX(cellKey) + LANDING_GOAL_CELL_CENTER_X - end.x();
            double deltaFromEndZ = BlockPos.getZ(cellKey) + LANDING_GOAL_CELL_CENTER_Z - end.z();
            if (!(deltaFromEndX * deltaFromEndX + deltaFromEndZ * deltaFromEndZ > LANDING_GOAL_RADIUS_SQUARED)) {
               Integer travelTicks = snapshot.time.get(cellKey);
               if (travelTicks != null) {
                  double cellDeltaX = BlockPos.getX(cellKey) + LANDING_PROGRESS_CELL_CENTER_X - start.x();
                  double cellDeltaZ = BlockPos.getZ(cellKey) + LANDING_PROGRESS_CELL_CENTER_Z - start.z();
                  double directionX = end.x() - start.x();
                  double directionZ = end.z() - start.z();
                  double directionLength = Math.hypot(directionX, directionZ);
                  double forwardProgress = directionLength < LANDING_PROGRESS_DIRECTION_EPSILON
                     ? 0.0
                     : (cellDeltaX * directionX + cellDeltaZ * directionZ)
                        / directionLength;
                  double lateralDistance = directionLength < LANDING_LATERAL_DIRECTION_EPSILON
                     ? 0.0
                     : Math.abs(cellDeltaX * directionZ - cellDeltaZ * directionX)
                        / directionLength;
                  if (!(forwardProgress <= 0.0) && !(lateralDistance >= LANDING_MAX_LATERAL_RATIO * forwardProgress)) {
                     double cellCost = travelTicks.intValue()
                        + LANDING_DROP_HEIGHT_COST * Math.max(0.0, start.y() - BlockPos.getY(cellKey))
                        - LANDING_FORWARD_PROGRESS_BONUS * forwardProgress;
                     if (!(cellCost >= bestCost)
                        && (!requireReturnSafe || snapshot.back.contains(cellKey))
                        && !snapshot.wetRoute.contains(cellKey)
                        && !isExcessiveDetour(snapshot, cellKey)
                        && !this.isFluidCell(cellKey)
                        && isForwardOf(BlockPos.of(cellKey), start, end, minDistance)) {
                        bestCost = cellCost;
                        bestCellKey = cellKey;
                        foundGoal = true;
                     }
                  }
               }
            }
         }

         return foundGoal ? BlockPos.of(bestCellKey).immutable() : null;
      } else {
         return null;
      }
   }

   private double square(double value) {
      return value * value;
   }

   void tickTargets() {
      this.targets.clear();
      if (MinecraftAccess.mc.player != null && MinecraftAccess.mc.level != null) {
         this.plannerTick++;
         long now = System.currentTimeMillis();
         double searchRadiusSquared = this.square(this.module.getSearchRadius().getValue().floatValue());
         Vec3 playerPosition = MinecraftAccess.mc.player.position();
         long snapshotStageStartedNanos = VBSuckerPerformanceProfiler.beginStage(VBSuckerPerformanceProfiler.Stage.SNAP);
         this.beginGeometryFrame(now);
         VBSuckerTargetPlanner.ReachSnap snapshot = this.refreshReachabilitySnapshot(now);
         VBSuckerPerformanceProfiler.endStage(VBSuckerPerformanceProfiler.Stage.SNAP, snapshotStageStartedNanos);
         snapshotStageStartedNanos = VBSuckerPerformanceProfiler.beginStage(VBSuckerPerformanceProfiler.Stage.CANDIDATES);
         List<VBSuckerTargetPlanner.Candidate> foundCandidates = this.collectCandidates(
            playerPosition, searchRadiusSquared, now, snapshot
         );
         this.desiredDropSeen = this.hasDesiredDropNear(playerPosition, searchRadiusSquared);
         VBSuckerPerformanceProfiler.endStage(VBSuckerPerformanceProfiler.Stage.CANDIDATES, snapshotStageStartedNanos);
         if (this.desiredDropSeen) {
            this.lastDesiredDropAt = now;
         }

         snapshotStageStartedNanos = VBSuckerPerformanceProfiler.beginStage(VBSuckerPerformanceProfiler.Stage.PATROL);
         this.tickPatrol(now, foundCandidates.isEmpty() && !this.desiredDropSeen);
         VBSuckerPerformanceProfiler.endStage(VBSuckerPerformanceProfiler.Stage.PATROL, snapshotStageStartedNanos);
         int queueLimit = this.module.getMinimumPlannedTargets().getValue().intValue();
         if (!foundCandidates.isEmpty() && queueLimit > 0) {
            Map<UUID, VBSuckerTargetPlanner.Candidate> candidatesById = new HashMap<>();
            foundCandidates.forEach(
               candidate -> candidatesById.put(candidate.entity.getUUID(), candidate)
            );
            this.queuedItemIds.removeIf(itemId -> !candidatesById.containsKey(itemId));

            while (this.queuedItemIds.size() > queueLimit) {
               this.queuedItemIds.remove(this.queuedItemIds.size() - 1);
            }

            List<VBSuckerTargetPlanner.Candidate> selectedQueue = new ArrayList<>();
            Set<UUID> selectedIds = new HashSet<>();
            List<VBSuckerTargetPlanner.Candidate> queueToReuse = selectedQueue;
            this.queuedItemIds.forEach(itemId -> {
               VBSuckerTargetPlanner.Candidate candidate = candidatesById.get(itemId);
               if (candidate != null && queueToReuse.size() < queueLimit) {
                  queueToReuse.add(candidate);
                  selectedIds.add(itemId);
               }
            });
            if (this.module.getDynamicTargetUpdates().getValue()) {
               selectedQueue = this.prioritizeNearbyCandidates(
                  foundCandidates, selectedQueue, playerPosition, queueLimit
               );
               selectedIds.clear();
               selectedQueue.forEach(candidate -> selectedIds.add(candidate.entity.getUUID()));
            }

            Vec3 routePosition = playerPosition;
            BlockPos routeCell = snapshot.origin;

            for (VBSuckerTargetPlanner.Candidate queuedCandidate : selectedQueue) {
               routePosition = this.pickupPosition(queuedCandidate);
               routeCell = queuedCandidate.goalPos;
            }

            List<VBSuckerTargetPlanner.Candidate> remainingCandidates = new ArrayList<>(foundCandidates);
            remainingCandidates.removeIf(candidate -> selectedIds.contains(candidate.entity.getUUID()));

            while (!remainingCandidates.isEmpty() && selectedQueue.size() < queueLimit) {
               VBSuckerTargetPlanner.Candidate bestCandidate = null;
               double bestScore = INITIAL_CANDIDATE_SCORE;
               int queueIndex = selectedQueue.size();

               for (VBSuckerTargetPlanner.Candidate candidate : remainingCandidates) {
                  Vec3 pickupPosition = this.pickupPosition(candidate);
                  double distance = routePosition.distanceTo(pickupPosition);
                  double travelTicks = this.geometricTravelCost(
                     routePosition,
                     routeCell,
                     pickupPosition,
                     candidate.goalPos,
                     candidate.onGround
                  );
                  double score = this.candidateScore(
                     candidate, queueIndex, distance, travelTicks
                  );
                  if (score < bestScore) {
                     bestScore = score;
                     bestCandidate = candidate;
                  }
               }

               if (bestCandidate == null) {
                  break;
               }

               selectedQueue.add(bestCandidate);
               selectedIds.add(bestCandidate.entity.getUUID());
               remainingCandidates.remove(bestCandidate);
               routePosition = this.pickupPosition(bestCandidate);
               routeCell = bestCandidate.goalPos;
            }

            Set<UUID> queuedIds = new HashSet<>();
            this.queuedItemIds.clear();
            routePosition = playerPosition;
            routeCell = snapshot.origin;

            for (int queueIndex = 0; queueIndex < selectedQueue.size(); queueIndex++) {
               VBSuckerTargetPlanner.Candidate candidate = selectedQueue.get(queueIndex);
               Vec3 pickupPosition = this.pickupPosition(candidate);
               double distance = routePosition.distanceTo(pickupPosition);
               double travelTicks = this.geometricTravelCost(
                  routePosition,
                  routeCell,
                  pickupPosition,
                  candidate.goalPos,
                  candidate.onGround
               );
               this.targets
                  .add(
                     new VBSuckerTargetPlanner.TargetEntry(
                        candidate.entity,
                        candidate.item,
                        candidate.displayName,
                        candidate.count,
                        candidate.exactPos,
                        candidate.landingPos,
                        candidate.landingDelay,
                        candidate.onGround,
                        candidate.nearbyPlayers,
                        candidate.chunkX,
                        candidate.chunkZ,
                        true,
                        candidate.queuedFor,
                        candidate.goalPos,
                        candidate.reachSteps,
                        distance,
                        travelTicks,
                        this.candidateScore(candidate, queueIndex, distance, travelTicks)
                     )
                  );
               queuedIds.add(candidate.entity.getUUID());
               this.queuedItemIds.add(candidate.entity.getUUID());
               routePosition = pickupPosition;
               routeCell = candidate.goalPos;
            }

            this.updateItemMemories(now, queuedIds);
         } else {
            this.queuedItemIds.clear();
            this.updateItemMemories(now, Collections.emptySet());
         }
      }
   }

   private boolean airbornePickupGoal(
      AABB bounds,
      int reachSteps,
      Vec3 exactPosition,
      VBSuckerTargetPlanner.Landing landing,
      double pickupRadiusSquared
   ) {
      if (landing != null
         && landing.pos() != null
         && this.isWithinPickupRange(bounds, landing.pos(), pickupRadiusSquared)) {
         return true;
      }

      if (reachSteps <= 2 && this.isWithinPickupRange(bounds, exactPosition, pickupRadiusSquared)) {
         return true;
      }

      if (landing == null) {
         return false;
      }

      List<Vec3> samplePositions = landing.samples();

      for (int sampleIndex = 0; sampleIndex < Math.min(2, samplePositions.size()); sampleIndex++) {
         if (reachSteps <= LANDING_SAMPLE_TICKS[sampleIndex]
            && this.isWithinPickupRange(bounds, samplePositions.get(sampleIndex), pickupRadiusSquared)) {
            return true;
         }
      }

      return false;
   }

   private VBSuckerTargetPlanner.PlayerRisk playerContestRisk(Vec3 position) {
      if (!(this.module.getPlayerAvoidance().getValue() <= 0.0F) && MinecraftAccess.mc.level != null && MinecraftAccess.mc.player != null) {
         double contestRadiusSquared = this.module.getVbSettings().score().contestRadiusSq();
         int nearbyPlayers = 0;
         double contestRisk = 0.0;

         for (Player player : MinecraftAccess.mc.level.players()) {
            if (player != null
               && player != MinecraftAccess.mc.player
               && player.isAlive()
               && !player.isSpectator()) {
               double deltaX = player.getX() - position.x;
               double deltaY = player.getEyeY() - position.y;
               double deltaZ = player.getZ() - position.z;
               double distanceSquared = deltaX * deltaX
                  + deltaY * deltaY
                  + deltaZ * deltaZ;
               if (!(distanceSquared > contestRadiusSquared)) {
                  nearbyPlayers++;
                  double distanceWeight = 1.0 - Math.min(1.0, distanceSquared / contestRadiusSquared);
                  double verticalWeight = this.clamp(1.0 - Math.abs(deltaY) / CONTEST_VERTICAL_RANGE, 0.0, 1.0);
                  Vec3 directionToItem = position.subtract(player.getEyePosition(1.0F));
                  double viewAlignment = directionToItem.lengthSqr() > CONTEST_VIEW_DIRECTION_EPSILON_SQUARED
                     ? (player.getViewVector(1.0F).normalize().dot(directionToItem.normalize()) + 1.0) * CONTEST_VIEW_ALIGNMENT_SCALE
                     : CONTEST_DEFAULT_VIEW_ALIGNMENT;
                  contestRisk += distanceWeight
                     * (CONTEST_BASE_VIEW_WEIGHT + CONTEST_ALIGNMENT_WEIGHT * viewAlignment)
                     * verticalWeight
                     * (player.isSprinting() ? SPRINTING_CONTEST_MULTIPLIER : 1.0);
               }
            }
         }

         return new VBSuckerTargetPlanner.PlayerRisk(nearbyPlayers, contestRisk);
      } else {
         return new VBSuckerTargetPlanner.PlayerRisk(0, 0.0);
      }
   }

   private VBSuckerTargetPlanner.Landing simulateItemLanding(ItemEntity entity) {
      Vec3 velocity = entity.getDeltaMovement();
      Vec3 position = entity.position();
      AABB bounds = entity.getBoundingBox();
      boolean initiallyInWater = this.fluidImmersionHeight(bounds, FluidTags.WATER) > INITIAL_WATER_IMMERSION_THRESHOLD;
      if (entity.onGround() && !initiallyInWater && velocity.horizontalDistanceSqr() <= STATIONARY_ITEM_SPEED_SQUARED_THRESHOLD) {
         return new VBSuckerTargetPlanner.Landing(
            position, 0, List.of(), this.floorPosition(position), List.of(), this.plannerTick
         );
      }

      if (initiallyInWater && position.y >= this.fluidSurfaceHeight(position) - FLOATING_ITEM_SURFACE_TOLERANCE) {
         return new VBSuckerTargetPlanner.Landing(
            position, 0, List.of(), this.floorPosition(position), List.of(), this.plannerTick
         );
      }

      if (initiallyInWater
         && !Double.isNaN(MoveGeom.diveSurface(this.collisionVoxels, position.x, position.y, position.z))) {
         VBSuckerTargetPlanner.Landing diveLanding = this.simulateDiveLanding(
            entity, position, velocity, bounds
         );
         if (diveLanding != null) {
            return diveLanding;
         }
      }

      int maxSimulationTicks = 600;
      double collisionEpsilon = ITEM_COLLISION_EPSILON;
      List<Vec3> samplePositions = new ArrayList<>(LANDING_SAMPLE_TICKS.length);
      List<Vec3> landingPath = new ArrayList<>();
      boolean recordLandingPath = true;
      int firstGroundTick = entity.onGround() && !initiallyInWater ? 0 : -1;
      boolean hasEnteredWater = initiallyInWater;

      for (int tick = 0; tick < maxSimulationTicks; tick++) {
         boolean inWater = this.fluidImmersionHeight(bounds, FluidTags.WATER) > SIMULATED_WATER_IMMERSION_THRESHOLD;
         if (!inWater && hasEnteredWater) {
            return new VBSuckerTargetPlanner.Landing(
               position,
               tick,
               samplePositions,
               this.floorPosition(position),
               landingPath,
               this.plannerTick
            );
         }

         if (!inWater && this.fluidImmersionHeight(bounds, FluidTags.LAVA) > LAVA_IMMERSION_THRESHOLD) {
            return new VBSuckerTargetPlanner.Landing(
               position, maxSimulationTicks, samplePositions, null, landingPath, this.plannerTick
            );
         }

         velocity = this.applyItemGravityOrBuoyancy(entity, velocity, inWater);
         Vec3 collisionVelocity = Entity.collideBoundingBox(
            entity, velocity, bounds, MinecraftAccess.mc.level, List.of(), false, false
         );
         position = position.add(collisionVelocity);
         bounds = bounds.move(collisionVelocity);

         for (int sampleIndex = 0; sampleIndex < LANDING_SAMPLE_TICKS.length; sampleIndex++) {
            if (tick + 1 == LANDING_SAMPLE_TICKS[sampleIndex]) {
               samplePositions.add(position);
            }
         }

         boolean landedOnFloor = velocity.y < -collisionEpsilon
            && collisionVelocity.y > velocity.y + collisionEpsilon;
         if (inWater) {
            hasEnteredWater = true;
            recordLandingPath = false;
            double waterHorizontalDrag = landedOnFloor ? this.floorFriction(position) * SUBMERGED_FLOOR_DRAG : SUBMERGED_HORIZONTAL_DRAG;
            boolean verticalCollision = Math.abs(collisionVelocity.y - velocity.y) > collisionEpsilon;
            velocity = new Vec3(
               collisionVelocity.x * waterHorizontalDrag,
               verticalCollision ? 0.0 : collisionVelocity.y * SUBMERGED_VERTICAL_DRAG,
               collisionVelocity.z * waterHorizontalDrag
            );
         } else {
            if (landedOnFloor && firstGroundTick < 0) {
               firstGroundTick = tick + 1;
            }

            if (firstGroundTick >= 0 && !landedOnFloor) {
               recordLandingPath = false;
            }

            if (recordLandingPath && landingPath.size() < 160) {
               landingPath.add(position);
            }

            if (landedOnFloor) {
               double groundHorizontalDrag = this.floorFriction(position) * GROUNDED_ITEM_DRAG;
               velocity = new Vec3(
                  collisionVelocity.x * groundHorizontalDrag, 0.0, collisionVelocity.z * groundHorizontalDrag
               );
               if (Math.abs(velocity.x) < STOPPED_ITEM_X_SPEED_THRESHOLD && Math.abs(velocity.z) < STOPPED_ITEM_Z_SPEED_THRESHOLD) {
                  return new VBSuckerTargetPlanner.Landing(
                     position,
                     firstGroundTick,
                     samplePositions,
                     this.floorPosition(position),
                     landingPath,
                     this.plannerTick
                  );
               }
            } else {
               velocity = collisionVelocity.multiply(AIRBORNE_ITEM_X_DRAG, AIRBORNE_ITEM_Y_DRAG, AIRBORNE_ITEM_Z_DRAG);
            }

            if (position.y < MinecraftAccess.mc.level.getMinY()) {
               break;
            }
         }
      }

      return firstGroundTick >= 0
         ? new VBSuckerTargetPlanner.Landing(
            position,
            firstGroundTick,
            samplePositions,
            this.floorPosition(position),
            landingPath,
            this.plannerTick
         )
         : new VBSuckerTargetPlanner.Landing(
            position, maxSimulationTicks, samplePositions, null, landingPath, this.plannerTick
         );
   }

   private VBSuckerTargetPlanner.Candidate candidateByEntityId(List<VBSuckerTargetPlanner.Candidate> candidates, int entityId) {
      if (candidates == null) {
         return null;
      }

      for (VBSuckerTargetPlanner.Candidate candidate : candidates) {
         if (candidate != null
            && candidate.entity != null
            && candidate.entity.getId() == entityId) {
            return candidate;
         }
      }

      return null;
   }

   BlockPos findNearbyReachable(
      sg.PlanningVector3 position,
      double radius,
      boolean excludeFluids,
      boolean requireMainland,
      boolean requireDryRoute
   ) {
      VBSuckerTargetPlanner.ReachSnap snapshot = this.reachabilitySnapshot;
      if (snapshot != null && position != null) {
         long bestCellKey = 0L;
         boolean foundGoal = false;
         double bestDistanceSquared = radius * radius;
         boolean hasMainlandConstraint = requireMainland && !snapshot.mainland.isEmpty();
         boolean requireReturnSafe = !snapshot.back.isEmpty();

         for (long cellKey : snapshot.steps.keySet()) {
            double deltaX = BlockPos.getX(cellKey) + NEARBY_CELL_CENTER_X - position.x();
            double deltaZ = BlockPos.getZ(cellKey) + NEARBY_CELL_CENTER_Z - position.z();
            double deltaY = BlockPos.getY(cellKey) - position.y();
            double distanceSquared = deltaX * deltaX
               + deltaZ * deltaZ
               + NEARBY_CELL_VERTICAL_DISTANCE_WEIGHT * deltaY * deltaY;
            if (!(distanceSquared >= bestDistanceSquared)
               && (!hasMainlandConstraint || snapshot.mainland.contains(cellKey))
               && (!requireReturnSafe || snapshot.back.contains(cellKey))
               && (
                  !requireDryRoute
                     || !snapshot.wetRoute.contains(cellKey)
                        && !isExcessiveDetour(snapshot, cellKey)
               )
               && (!excludeFluids || !this.isFluidCell(cellKey))) {
               bestDistanceSquared = distanceSquared;
               bestCellKey = cellKey;
               foundGoal = true;
            }
         }

         return foundGoal ? BlockPos.of(bestCellKey) : null;
      } else {
         return null;
      }
   }

   BlockPos nearestReachableGoal(sg.PlanningVector3 position) {
      VBSuckerTargetPlanner.ReachSnap snapshot = this.reachabilitySnapshot;
      if (snapshot != null && position != null) {
         BlockPos terrainGoal = this.terrainTop(position.x(), position.z());
         long goalKey = sg.ReachableCellSearch.findWithFallback(
            snapshot.steps,
            snapshot.mainland,
            snapshot.back,
            position.x(),
            position.y(),
            position.z(),
            terrainGoal == null ? NO_TERRAIN_GOAL_KEY : terrainGoal.asLong(),
            this::isFluidCell
         );
         return goalKey == NO_REACHABLE_GOAL_KEY ? null : BlockPos.of(goalKey).immutable();
      } else {
         return null;
      }
   }

   private void finishCubeScan() {
      if (this.scanningCube != null) {
         this.scannedCubes.add(this.scanningCube);
      }

      this.scanningCube = null;
      this.cubeBlockIndex = 0;
      this.detectedStair = null;
      this.hasSlab = false;
   }

   private AABB pickupCellBounds(BlockPos position) {
      double inset = PICKUP_CELL_INSET;
      double height = PICKUP_CELL_HEIGHT;
      return new AABB(
         position.getX() + inset,
         position.getY(),
         position.getZ() + inset,
         position.getX() + 1.0 - inset,
         position.getY() + height,
         position.getZ() + 1.0 - inset
      );
   }

   Vec3 patrolCenter() {
      return this.patrolCenter;
   }

   private boolean hasDesiredDropName(ItemEntity entity) {
      String itemName = this.stripFormattingAndTrim(entity.getItem().getHoverName().getString());
      String entityName = this.stripFormattingAndTrim(entity.getName().getString());
      String desiredNameFragment = DESIRED_DROP_NAME_FRAGMENT;
      return itemName != null && itemName.toLowerCase(Locale.ROOT).contains(desiredNameFragment)
         || entityName != null && entityName.toLowerCase(Locale.ROOT).contains(desiredNameFragment);
   }

   int reachableCellCount() {
      VBSuckerTargetPlanner.ReachSnap snapshot = this.reachabilitySnapshot;
      return snapshot == null ? 0 : snapshot.steps.size();
   }

   private boolean hasDesiredDropNear(Vec3 position, double maxDistanceSquared) {
      if (MinecraftAccess.mc.level != null && position != null) {
         AABB searchBounds = MinecraftAccess.mc
            .player
            .getBoundingBox()
            .inflate(this.module.getSearchRadius().getValue().floatValue());

         for (ItemEntity entity : MinecraftAccess.mc.level.getEntitiesOfClass(ItemEntity.class, searchBounds)) {
            if (entity.isAlive()
               && !(position.distanceToSqr(entity.position()) > maxDistanceSquared)
               && this.module.isSupportedItem(entity.getItem().getItem())
               && this.hasDesiredDropName(entity)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private record Candidate(
      ItemEntity entity,
      Item item,
      String displayName,
      int count,
      Vec3 exactPos,
      Vec3 landingPos,
      int landingDelay,
      boolean onGround,
      int nearbyPlayers,
      double playerRisk,
      int chunkX,
      int chunkZ,
      long queuedFor,
      BlockPos goalPos,
      int reachSteps,
      boolean event,
      List<Vec3> path
   ) {
   }

   private record Cube(int x, int y, int z) {
   }

   private record FlightMemory(
      long at, Vec3 pos, Vec3 motion, boolean onGround, VBSuckerTargetPlanner.Landing landing, BlockPos candidateCell, int candidateHits
   ) {
   }

   private record GoalResult(BlockPos pos, int steps) {
   }

   private static final class ItemMemory {
      long lastSeenAt;
      long queuedSince;
      long spawnObservedTick;
      int estimatedThrowAgeTicks;
      double initialVerticalVelocity;
      boolean secondObservationProcessed;

      ItemMemory(long lastSeenAt) {
         this.lastSeenAt = lastSeenAt;
      }
   }

   private record Landing(Vec3 pos, int ticks, List<Vec3> samples, BlockPos cell, List<Vec3> path, long at, boolean dive) {
      Landing(Vec3 position, int ticks, List<Vec3> samples, BlockPos cell) {
         this(position, ticks, samples, cell, List.of(), 0L, false);
      }

      Landing(
         Vec3 position,
         int ticks,
         List<Vec3> samples,
         BlockPos cell,
         List<Vec3> path,
         long tick
      ) {
         this(
            position,
            ticks,
            samples,
            cell,
            path,
            tick,
            false
         );
      }
   }

   private record PlayerRisk(int count, double risk) {
   }

   private record ReachSnap(
      BlockPos origin,
      Map<Long, Integer> steps,
      Map<Long, Integer> exit,
      Set<Long> mainland,
      Set<Long> back,
      Map<Long, Integer> time,
      Set<Long> wetRoute,
      double flatTicks
   ) {
      static VBSuckerTargetPlanner.ReachSnap empty() {
         return new VBSuckerTargetPlanner.ReachSnap(
            BlockPos.ZERO,
            Collections.emptyMap(),
            Collections.emptyMap(),
            Collections.emptySet(),
            Collections.emptySet(),
            Collections.emptyMap(),
            Collections.emptySet(),
            3.571428571428571
         );
      }
   }

   record TargetEntry(
      ItemEntity entity,
      Item item,
      String displayName,
      int count,
      Vec3 exactPos,
      Vec3 landingPos,
      int landingDelay,
      boolean onGround,
      int nearbyPlayers,
      int chunkX,
      int chunkZ,
      boolean captured,
      long queuedFor,
      BlockPos goalPos,
      int reachSteps,
      double distToPlayer,
      double travelTicks,
      double score
   ) {
      String getQueueName() {
         return this.count > 1 ? this.displayName + " x" + this.count : this.displayName;
      }
   }
}
