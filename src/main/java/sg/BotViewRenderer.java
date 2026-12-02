package sg;

import britva.client.bot.BotSession;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class BotViewRenderer {
   private static final int ЭД = 128;
   private static final int Э弟 = 72;
   private static final long ж6 = 140L;
   private static final double кВ = 48.0;
   private static final double к9 = 70.0;
   private static final int Эт = 192;
   private static final int Э7 = 12;
   private DynamicTexture texture;
   private long lastUpdateMillis;
   private long updateIntervalMillis;
   private LocalPlayer lastPlayer;
   private final float[] depthSamples;
   private static final long INITIAL_UPDATE_INTERVAL_MILLIS = 140L;
   private static final long NANOS_PER_MILLISECOND = 1000000L;
   private static final long MIN_UPDATE_INTERVAL_MILLIS = 140L;
   private static final long MAX_UPDATE_INTERVAL_MILLIS = 1000L;
   private static final long UPDATE_COST_MULTIPLIER = 12L;
   private static final double CAMERA_ASPECT_RATIO = 1.7777777777777777;
   private static final double CAMERA_FOV_DEGREES = 70.0;
   private static final double CAMERA_HALF_FOV_DIVISOR = 2.0;
   private static final double CAMERA_VERTICAL_NDC_SCALE = 2.0;
   private static final double CAMERA_ROW_PIXEL_CENTER = 0.5;
   private static final double CAMERA_IMAGE_HEIGHT = 72.0;
   private static final double CAMERA_HORIZONTAL_NDC_SCALE = 2.0;
   private static final double CAMERA_COLUMN_PIXEL_CENTER = 0.5;
   private static final double CAMERA_IMAGE_WIDTH = 128.0;
   private static final double ZERO_RAY_X_STEP_DISTANCE = Double.MAX_VALUE;
   private static final double ZERO_RAY_Y_STEP_DISTANCE = Double.MAX_VALUE;
   private static final double ZERO_RAY_Z_STEP_DISTANCE = Double.MAX_VALUE;
   private static final double ZERO_RAY_X_BOUNDARY_DISTANCE = Double.MAX_VALUE;
   private static final double ZERO_RAY_Y_BOUNDARY_DISTANCE = Double.MAX_VALUE;
   private static final double ZERO_RAY_Z_BOUNDARY_DISTANCE = Double.MAX_VALUE;
   private static final double MAX_RAY_DISTANCE = 48.0;
   private static final double SHAPE_RAY_END_X_DISTANCE = 48.0;
   private static final double SHAPE_RAY_END_Y_DISTANCE = 48.0;
   private static final double SHAPE_RAY_END_Z_DISTANCE = 48.0;
   private static final float X_AXIS_FACE_SHADE = 0.6F;
   private static final float Z_AXIS_FACE_SHADE = 0.8F;
   private static final float BOTTOM_FACE_SHADE = 0.5F;
   private static final float NORTH_SOUTH_FACE_SHADE = 0.8F;
   private static final float EAST_WEST_FACE_SHADE = 0.6F;
   private static final double MIN_DISTANCE_BRIGHTNESS = 0.25;
   private static final double DISTANCE_SHADE_RANGE = 48.0;
   private static final int BLOCK_OPAQUE_ALPHA = -16777216;
   private static final float NO_HIT_DEPTH = Float.MAX_VALUE;
   private static final float SKY_RED_BASE = 90.0F;
   private static final float SKY_RED_GRADIENT = 40.0F;
   private static final float SKY_GREEN_BASE = 120.0F;
   private static final float SKY_GREEN_GRADIENT = 45.0F;
   private static final float SKY_BLUE_BASE = 170.0F;
   private static final float SKY_BLUE_GRADIENT = 40.0F;
   private static final int SKY_OPAQUE_ALPHA = -16777216;
   private static final int GROUND_COLOR = -15066594;
   private static final double ENTITY_CENTER_HEIGHT_DIVISOR = 2.0;
   private static final double ENTITY_NEAR_DEPTH = 0.1;
   private static final double ENTITY_ASPECT_RATIO = 1.7777777777777777;
   private static final double ENTITY_FOV_DEGREES = 70.0;
   private static final double ENTITY_HALF_FOV_DIVISOR = 2.0;
   private static final double ENTITY_NDC_MIN_X = -1.0;
   private static final double ENTITY_NDC_MIN_Y = -1.0;
   private static final double ENTITY_PIXEL_X_NDC_DIVISOR = 2.0;
   private static final double ENTITY_IMAGE_WIDTH = 128.0;
   private static final double ENTITY_PIXEL_Y_NDC_DIVISOR = 2.0;
   private static final double ENTITY_IMAGE_HEIGHT = 72.0;
   private static final double ENTITY_DEPTH_TOLERANCE = 0.5;
   private static final double ENTITY_HEIGHT_NDC_DIVISOR = 2.0;
   private static final double ENTITY_NORMALIZED_X_DIVISOR = 2.0;
   private static final double ENTITY_NORMALIZED_Y_DIVISOR = 2.0;

   public void release() {
      if (this.texture != null) {
         this.texture.close();
         this.texture = null;
         this.lastPlayer = null;
      }
   }

   public float[] projectEntity(BotSession session, Entity entity) {
      LocalPlayer player = session.getPlayer();
      if (player == null) {
         return null;
      }

      double yawRadians = Math.toRadians(player.getYRot());
      double pitchRadians = Math.toRadians(player.getXRot());
      double forwardX = -Math.sin(yawRadians) * Math.cos(pitchRadians);
      double forwardY = -Math.sin(pitchRadians);
      double forwardZ = Math.cos(yawRadians) * Math.cos(pitchRadians);
      double rightX = -Math.cos(yawRadians);
      double rightY = 0.0;
      double rightZ = -Math.sin(yawRadians);
      double upX = rightY * forwardZ
         - rightZ * forwardY;
      double upY = rightZ * forwardX
         - rightX * forwardZ;
      double upZ = rightX * forwardY
         - rightY * forwardX;
      double deltaX = entity.getX() - player.getX();
      double deltaY = entity.getY() + entity.getBbHeight() / ENTITY_CENTER_HEIGHT_DIVISOR - player.getEyeY();
      double deltaZ = entity.getZ() - player.getZ();
      double forwardDepth = deltaX * forwardX
         + deltaY * forwardY
         + deltaZ * forwardZ;
      if (forwardDepth <= ENTITY_NEAR_DEPTH) {
         return null;
      }

      double aspectRatio = ENTITY_ASPECT_RATIO;
      double halfFovTangent = Math.tan(Math.toRadians(ENTITY_FOV_DEGREES) / ENTITY_HALF_FOV_DIVISOR);
      double ndcX = (
            deltaX * rightX
               + deltaY * rightY
               + deltaZ * rightZ
         )
         / forwardDepth
         / (halfFovTangent * aspectRatio);
      double ndcY = (
            deltaX * upX
               + deltaY * upY
               + deltaZ * upZ
         )
         / forwardDepth
         / halfFovTangent;
      if (!(ndcX < ENTITY_NDC_MIN_X)
         && !(ndcX > 1.0)
         && !(ndcY < ENTITY_NDC_MIN_Y)
         && !(ndcY > 1.0)) {
         int pixelX = (int)((ndcX + 1.0) / ENTITY_PIXEL_X_NDC_DIVISOR * ENTITY_IMAGE_WIDTH);
         int pixelY = (int)((1.0 - ndcY) / ENTITY_PIXEL_Y_NDC_DIVISOR * ENTITY_IMAGE_HEIGHT);
         pixelX = Math.max(0, Math.min(127, pixelX));
         pixelY = Math.max(0, Math.min(71, pixelY));
         double entityDistance = Math.sqrt(
            deltaX * deltaX
               + deltaY * deltaY
               + deltaZ * deltaZ
         );
         if (this.depthSamples[pixelY * 128 + pixelX] + ENTITY_DEPTH_TOLERANCE < entityDistance) {
            return null;
         }

         double normalizedHeight = entity.getBbHeight() / forwardDepth / (halfFovTangent * ENTITY_HEIGHT_NDC_DIVISOR);
         return new float[]{
            (float)((ndcX + 1.0) / ENTITY_NORMALIZED_X_DIVISOR),
            (float)((1.0 - ndcY) / ENTITY_NORMALIZED_Y_DIVISOR),
            entity instanceof Player ? 1.0F : 0.0F,
            (float)normalizedHeight
         };
      } else {
         return null;
      }
   }

   public int height() {
      return 72;
   }

   public BotViewRenderer() {
      this.updateIntervalMillis = INITIAL_UPDATE_INTERVAL_MILLIS;
      this.depthSamples = new float[9216];
   }

   private int raycastColor(
      ClientLevel level,
      BlockPos.MutableBlockPos position,
      double originX,
      double originY,
      double originZ,
      double directionX,
      double directionY,
      double directionZ,
      int pixelIndex,
      double verticalCameraOffset
   ) {
      int blockX = (int)Math.floor(originX);
      int blockY = (int)Math.floor(originY);
      int blockZ = (int)Math.floor(originZ);
      int stepX = directionX > 0.0 ? 1 : -1;
      int stepY = directionY > 0.0 ? 1 : -1;
      int stepZ = directionZ > 0.0 ? 1 : -1;
      double deltaDistanceX = directionX == 0.0 ? ZERO_RAY_X_STEP_DISTANCE : Math.abs(1.0 / directionX);
      double deltaDistanceY = directionY == 0.0 ? ZERO_RAY_Y_STEP_DISTANCE : Math.abs(1.0 / directionY);
      double deltaDistanceZ = directionZ == 0.0 ? ZERO_RAY_Z_STEP_DISTANCE : Math.abs(1.0 / directionZ);
      double nextBoundaryX = directionX == 0.0
         ? ZERO_RAY_X_BOUNDARY_DISTANCE
         : (directionX > 0.0 ? blockX + 1 - originX : originX - blockX)
            * deltaDistanceX;
      double nextBoundaryY = directionY == 0.0
         ? ZERO_RAY_Y_BOUNDARY_DISTANCE
         : (directionY > 0.0 ? blockY + 1 - originY : originY - blockY)
            * deltaDistanceY;
      double nextBoundaryZ = directionZ == 0.0
         ? ZERO_RAY_Z_BOUNDARY_DISTANCE
         : (directionZ > 0.0 ? blockZ + 1 - originZ : originZ - blockZ)
            * deltaDistanceZ;
      double rayDistance = 0.0;
      int unusedZero = 0;
      int steps = 0;
      int cachedChunkX = blockX >> 4;
      int cachedChunkZ = blockZ >> 4;
      boolean chunkLoaded = true;

      while (rayDistance < MAX_RAY_DISTANCE && steps++ < 192) {
         byte crossedAxis;
         if (nextBoundaryX < nextBoundaryY && nextBoundaryX < nextBoundaryZ) {
            blockX += stepX;
            rayDistance = nextBoundaryX;
            nextBoundaryX += deltaDistanceX;
            crossedAxis = 0;
         } else if (nextBoundaryY < nextBoundaryZ) {
            blockY += stepY;
            rayDistance = nextBoundaryY;
            nextBoundaryY += deltaDistanceY;
            crossedAxis = 1;
         } else {
            blockZ += stepZ;
            rayDistance = nextBoundaryZ;
            nextBoundaryZ += deltaDistanceZ;
            crossedAxis = 2;
         }

         if (blockY >= level.getMinY() && blockY <= level.getMaxY()) {
            int chunkX = blockX >> 4;
            int chunkZ = blockZ >> 4;
            if (chunkX != cachedChunkX || chunkZ != cachedChunkZ) {
               cachedChunkX = chunkX;
               cachedChunkZ = chunkZ;
               chunkLoaded = level.getChunkSource().hasChunk(chunkX, chunkZ);
            }

            if (chunkLoaded) {
               position.set(blockX, blockY, blockZ);
               BlockState state = level.getBlockState(position);
               if (state.isAir()) {
                  continue;
               }

               int color = this.blockColor(level, position, state);
               if (color == 0) {
                  continue;
               }

               double hitDistance = rayDistance;
               Direction hitFace = null;
               VoxelShape shape = state.getShape(level, position);
               if (shape != Shapes.block()) {
                  if (!shape.isEmpty()) {
                     Vec3 rayStart = new Vec3(originX, originY, originZ);
                     Vec3 rayEnd = new Vec3(
                        originX + directionX * SHAPE_RAY_END_X_DISTANCE,
                        originY + directionY * SHAPE_RAY_END_Y_DISTANCE,
                        originZ + directionZ * SHAPE_RAY_END_Z_DISTANCE
                     );
                     BlockHitResult shapeHit = shape.clip(
                        rayStart, rayEnd, position
                     );
                     if (shapeHit == null) {
                        continue;
                     }

                     hitDistance = shapeHit.getLocation().distanceTo(rayStart);
                     hitFace = shapeHit.getDirection();
                  } else if (state.getFluidState().isEmpty()) {
                     continue;
                  }
               }

               this.depthSamples[pixelIndex] = (float)hitDistance;
               float faceShade;
               if (hitFace == null) {
                  faceShade = crossedAxis == 1 ? 1.0F : (crossedAxis == 0 ? X_AXIS_FACE_SHADE : Z_AXIS_FACE_SHADE);
               } else {
                  switch (hitFace) {
                     case UP:
                        faceShade = 1.0F;
                        break;
                     case DOWN:
                        faceShade = BOTTOM_FACE_SHADE;
                        break;
                     case NORTH:
                     case SOUTH:
                        faceShade = NORTH_SOUTH_FACE_SHADE;
                        break;
                     default:
                        faceShade = EAST_WEST_FACE_SHADE;
                  }
               }

               float surfaceShade = faceShade;
               float distanceShade = (float)Math.max(MIN_DISTANCE_BRIGHTNESS, 1.0 - hitDistance / DISTANCE_SHADE_RANGE);
               float brightness = surfaceShade * distanceShade;
               int red = (int)((color >> 16 & 0xFF) * brightness);
               int green = (int)((color >> 8 & 0xFF) * brightness);
               int blue = (int)((color & 0xFF) * brightness);
               return BLOCK_OPAQUE_ALPHA | red << 16 | green << 8 | blue;
            }
         } else if (!(directionY > 0.0)) {
            continue;
         }
         break;
      }

      this.depthSamples[pixelIndex] = NO_HIT_DEPTH;
      return this.skyColor(verticalCameraOffset);
   }

   private int skyColor(double verticalCameraOffset) {
      if (verticalCameraOffset >= 0.0) {
         float verticalFraction = (float)Math.min(1.0, verticalCameraOffset);
         int red = (int)(SKY_RED_BASE + SKY_RED_GRADIENT * (1.0F - verticalFraction));
         int green = (int)(SKY_GREEN_BASE + SKY_GREEN_GRADIENT * (1.0F - verticalFraction));
         int blue = (int)(SKY_BLUE_BASE + SKY_BLUE_GRADIENT * (1.0F - verticalFraction));
         return SKY_OPAQUE_ALPHA | red << 16 | green << 8 | blue;
      } else {
         return GROUND_COLOR;
      }
   }

   private void renderPixels(LocalPlayer player, ClientLevel level) {
      NativeImage pixels = this.texture.getPixels();
      if (pixels != null) {
         double originX = player.getX();
         double originY = player.getEyeY();
         double originZ = player.getZ();
         float yawDegrees = player.getYRot();
         float pitchDegrees = player.getXRot();
         double yawRadians = Math.toRadians(yawDegrees);
         double pitchRadians = Math.toRadians(pitchDegrees);
         double forwardX = -Math.sin(yawRadians) * Math.cos(pitchRadians);
         double forwardY = -Math.sin(pitchRadians);
         double forwardZ = Math.cos(yawRadians) * Math.cos(pitchRadians);
         double rightX = -Math.cos(yawRadians);
         double rightY = 0.0;
         double rightZ = -Math.sin(yawRadians);
         double upX = rightY * forwardZ
            - rightZ * forwardY;
         double upY = rightZ * forwardX
            - rightX * forwardZ;
         double upZ = rightX * forwardY
            - rightY * forwardX;
         double aspectRatio = CAMERA_ASPECT_RATIO;
         double halfFovTangent = Math.tan(Math.toRadians(CAMERA_FOV_DEGREES) / CAMERA_HALF_FOV_DIVISOR);
         BlockPos.MutableBlockPos position = new BlockPos.MutableBlockPos();

         for (int pixelY = 0; pixelY < 72; pixelY++) {
            double verticalCameraOffset = (1.0 - CAMERA_VERTICAL_NDC_SCALE * (pixelY + CAMERA_ROW_PIXEL_CENTER) / CAMERA_IMAGE_HEIGHT) * halfFovTangent;

            for (int pixelX = 0; pixelX < 128; pixelX++) {
               double horizontalCameraOffset = (CAMERA_HORIZONTAL_NDC_SCALE * (pixelX + CAMERA_COLUMN_PIXEL_CENTER) / CAMERA_IMAGE_WIDTH - 1.0)
                  * halfFovTangent
                  * aspectRatio;
               double directionX = forwardX
                  + rightX * horizontalCameraOffset
                  + upX * verticalCameraOffset;
               double directionY = forwardY
                  + rightY * horizontalCameraOffset
                  + upY * verticalCameraOffset;
               double directionZ = forwardZ
                  + rightZ * horizontalCameraOffset
                  + upZ * verticalCameraOffset;
               double directionLength = Math.sqrt(
                  directionX * directionX
                     + directionY * directionY
                     + directionZ * directionZ
               );
               directionX /= directionLength;
               directionY /= directionLength;
               directionZ /= directionLength;
               int pixelIndex = pixelY * 128 + pixelX;
               int color = this.raycastColor(
                  level,
                  position,
                  originX,
                  originY,
                  originZ,
                  directionX,
                  directionY,
                  directionZ,
                  pixelIndex,
                  verticalCameraOffset
               );
               pixels.setPixel(pixelX, pixelY, color);
            }
         }
      }
   }

   private int blockColor(ClientLevel level, BlockPos position, BlockState state) {
      int mapColor = state.getMapColor(level, position).col;
      if (mapColor == 0) {
         return 0;
      }

      try {
         int biomeTint = level.getBlockTint(position, BiomeColors.GRASS_COLOR_RESOLVER);
         if (state.is(BlockTags.LEAVES)) {
            biomeTint = level.getBlockTint(position, BiomeColors.FOLIAGE_COLOR_RESOLVER);
         } else if (!state.is(Blocks.GRASS_BLOCK) && !state.is(BlockTags.REPLACEABLE_BY_TREES)) {
            return mapColor;
         }

         int red = ((mapColor >> 16 & 0xFF) + (biomeTint >> 16 & 0xFF)) / 2;
         int green = ((mapColor >> 8 & 0xFF) + (biomeTint >> 8 & 0xFF)) / 2;
         int blue = ((mapColor & 0xFF) + (biomeTint & 0xFF)) / 2;
         return red << 16 | green << 8 | blue;
      } catch (Throwable tintFailure) {
         return mapColor;
      }
   }

   public int textureId(BotSession session) {
      LocalPlayer player = session.getPlayer();
      ClientLevel level = session.getLevel();
      if (player != null && level != null) {
         long nowMillis = System.currentTimeMillis();
         if (this.texture == null) {
            this.texture = new DynamicTexture(128, 72, false);
            this.lastUpdateMillis = 0L;
         }

         if (player != this.lastPlayer || nowMillis - this.lastUpdateMillis >= this.updateIntervalMillis) {
            this.lastPlayer = player;
            this.lastUpdateMillis = nowMillis;
            long renderStartedNanos = System.nanoTime();
            this.renderPixels(player, level);
            this.texture.upload();
            long renderMillis = (System.nanoTime() - renderStartedNanos) / NANOS_PER_MILLISECOND;
            this.updateIntervalMillis = Math.max(MIN_UPDATE_INTERVAL_MILLIS, Math.min(MAX_UPDATE_INTERVAL_MILLIS, renderMillis * UPDATE_COST_MULTIPLIER));
         }

         return this.texture.getId();
      } else {
         return -1;
      }
   }

   public int width() {
      return 128;
   }
}
