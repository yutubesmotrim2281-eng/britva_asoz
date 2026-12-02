package sg;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class BlockHitWaveState {
   private static final int MAX_WAVES = 8;
   private static final int MAX_BLOCKS = 512;
   private static final double VERTICAL_DISTANCE_WEIGHT = 0.35;
   private static final List<sg.BlockHitWaveState.Wave> waves = new ArrayList<>();
   private static int lastAttackedEntityId = -1;
   private static long lastAttackTick = sg.BlockHitWaveState.NO_ATTACK_TICK;
   private static final long RECENT_ATTACK_TICKS_ALIAS = 10L;
   private static final long RECENT_ATTACK_TICKS = 10L;
   private static final long NO_ATTACK_TICK = Long.MIN_VALUE;

   public static List<sg.BlockHitWaveState.Wave> activeWaves(long gameTick) {
      waves.removeIf(wave -> gameTick - wave.createdAtTick >= wave.lifespanTicks);
      return waves;
   }

   public static void spawnAtEntity(Entity entity, long gameTick) {
      spawn(entity.level(), entity.getX(), entity.getY(), entity.getZ(), gameTick);
   }

   public static boolean isRecentAttack(Entity entity, long gameTick) {
      return entity.getId() == lastAttackedEntityId && gameTick - lastAttackTick <= RECENT_ATTACK_TICKS;
   }

   public static void spawn(
      Level level, double x, double y, double z, long gameTick
   ) {
      sg.RenderEffectSettings settings = sg.RenderEffectSettings.get();
      if (settings.criticalEffectEnabled) {
         while (waves.size() >= 8) {
            waves.remove(0);
         }

         waves.add(
            new sg.BlockHitWaveState.Wave(
               level,
               x,
               y,
               z,
               gameTick,
               settings
            )
         );
      }
   }

   public static void recordAttack(int entityId, long gameTick) {
      lastAttackedEntityId = entityId;
      lastAttackTick = gameTick;
   }

   public static final class Wave {
      final double originX;
      final double originY;
      final double originZ;
      final long createdAtTick;
      final int lifespanTicks;
      final float maxRadius;
      final int color;
      final float[] packedBlocks;
      final float[] blockDistances;
      int blockCount;
      private static final float SYNTHETIC_GRID_X_ORIGIN = 11.0F;
      private static final float SYNTHETIC_GRID_Z_ORIGIN = 11.0F;
      private static final double VISUAL_MIN_X_LIMIT = 0.01;
      private static final double VISUAL_MAX_X_LIMIT = 0.99;
      private static final double VISUAL_MIN_Z_LIMIT = 0.01;
      private static final double VISUAL_MAX_Z_LIMIT = 0.99;
      private static final double VISUAL_MIN_Y_LIMIT = 0.01;
      private static final double VISUAL_MAX_Y_LIMIT = 0.5;
      private static final double X_CENTER_SCALE = 0.5;
      private static final double Z_CENTER_SCALE = 0.5;
      private static final double VERTICAL_DISTANCE_WEIGHT = 0.35;

      Wave(
         Level level,
         double x,
         double y,
         double z,
         long gameTick,
         sg.RenderEffectSettings settings
      ) {
         this.originX = x;
         this.originY = y;
         this.originZ = z;
         this.createdAtTick = gameTick;
         this.lifespanTicks = Math.max(2, settings.criticalEffectDurationTicks);
         this.maxRadius = Math.max(1.0F, settings.criticalEffectRadius);
         this.color = settings.criticalEffectColor;
         this.packedBlocks = new float[3072];
         this.blockDistances = new float[512];
         this.collectBlocks(level);
      }

      public float distance(int index) {
         return this.blockDistances[index];
      }

      public float progress(long gameTick, float partialTick) {
         return Mth.clamp(((float)(gameTick - this.createdAtTick) + partialTick) / this.lifespanTicks, 0.0F, 1.0F);
      }

      Wave(
         double x,
         double y,
         double z,
         long gameTick,
         int lifespanTicks,
         float radius,
         int color,
         int blockCount
      ) {
         this.originX = x;
         this.originY = y;
         this.originZ = z;
         this.createdAtTick = gameTick;
         this.lifespanTicks = lifespanTicks;
         this.maxRadius = radius;
         this.color = color;
         this.packedBlocks = new float[3072];
         this.blockDistances = new float[512];
         this.blockCount = Math.min(512, blockCount);

         for (int index = 0; index < this.blockCount; index++) {
            int offset = index * 6;
            float dx = index % 23 - SYNTHETIC_GRID_X_ORIGIN;
            float dz = index / 23 % 23 - SYNTHETIC_GRID_Z_ORIGIN;
            this.packedBlocks[offset] = (float)x + dx;
            this.packedBlocks[offset + 1] = (float)y - 1.0F;
            this.packedBlocks[offset + 2] = (float)z + dz;
            this.packedBlocks[offset + 3] = 1.0F;
            this.packedBlocks[offset + 4] = 1.0F;
            this.packedBlocks[offset + 5] = 1.0F;
            this.blockDistances[index] = (float)Math.sqrt(
               dx * dx + dz * dz
            );
         }
      }

      public int color() {
         return this.color;
      }

      public int blockCount() {
         return this.blockCount;
      }

      public float radius(float progress) {
         float remaining = 1.0F - progress;
         return this.maxRadius * (1.0F - remaining * remaining * remaining);
      }

      public float positionComponent(int index, int axis) {
         return this.packedBlocks[index * 6 + axis];
      }

      private void collectBlocks(Level level) {
         int scanRadius = Mth.ceil(this.maxRadius) + 1;
         int originBlockX = Mth.floor(this.originX);
         int originBlockY = Mth.floor(this.originY);
         int originBlockZ = Mth.floor(this.originZ);
         BlockPos.MutableBlockPos position = new BlockPos.MutableBlockPos();

         for (int dx = -scanRadius;
            dx <= scanRadius;
            dx++
         ) {
            for (int dz = -scanRadius;
               dz <= scanRadius;
               dz++
            ) {
               for (int dy = 2; dy >= -scanRadius; dy--) {
                  if (this.blockCount >= 512) {
                     return;
                  }

                  position.set(
                     originBlockX + dx,
                     originBlockY + dy,
                     originBlockZ + dz
                  );
                  BlockState state = level.getBlockState(position);
                  VoxelShape shape = state.getCollisionShape(level, position);
                  if (shape.isEmpty()) {
                     VoxelShape visualShape = state.getShape(level, position);
                     if (visualShape.isEmpty()) {
                        continue;
                     }

                     AABB visualBounds = visualShape.bounds();
                     if (visualBounds.minX > VISUAL_MIN_X_LIMIT
                        || visualBounds.maxX < VISUAL_MAX_X_LIMIT
                        || visualBounds.minZ > VISUAL_MIN_Z_LIMIT
                        || visualBounds.maxZ < VISUAL_MAX_Z_LIMIT
                        || visualBounds.minY > VISUAL_MIN_Y_LIMIT
                        || visualBounds.maxY > VISUAL_MAX_Y_LIMIT) {
                        continue;
                     }

                     shape = visualShape;
                  }

                  position.set(
                     originBlockX + dx,
                     originBlockY + dy + 1,
                     originBlockZ + dz
                  );
                  if (level.getBlockState(position)
                     .getCollisionShape(level, position)
                     .isEmpty()) {
                     AABB bounds = shape.bounds();
                     double centerDx = originBlockX + dx
                        + (bounds.minX + bounds.maxX) * X_CENTER_SCALE
                        - this.originX;
                     double topDy = originBlockY + dy
                        + bounds.maxY
                        - this.originY;
                     double centerDz = originBlockZ + dz
                        + (bounds.minZ + bounds.maxZ) * Z_CENTER_SCALE
                        - this.originZ;
                     float distance = (float)Math.sqrt(
                        centerDx * centerDx
                           + centerDz * centerDz
                           + topDy * topDy * VERTICAL_DISTANCE_WEIGHT
                     );
                     if (!(distance > this.maxRadius)) {
                        int offset = this.blockCount * 6;
                        this.packedBlocks[offset] = (float)(
                           originBlockX + dx + bounds.minX
                        );
                        this.packedBlocks[offset + 1] = (float)(
                           originBlockY + dy + bounds.minY
                        );
                        this.packedBlocks[offset + 2] = (float)(
                           originBlockZ + dz + bounds.minZ
                        );
                        this.packedBlocks[offset + 3] = (float)(bounds.maxX - bounds.minX);
                        this.packedBlocks[offset + 4] = (float)(bounds.maxY - bounds.minY);
                        this.packedBlocks[offset + 5] = (float)(bounds.maxZ - bounds.minZ);
                        this.blockDistances[this.blockCount] = distance;
                        this.blockCount++;
                     }
                     break;
                  }
               }
            }
         }
      }

      public float sizeComponent(int index, int axis) {
         return this.packedBlocks[index * 6 + 3 + axis];
      }
   }
}
