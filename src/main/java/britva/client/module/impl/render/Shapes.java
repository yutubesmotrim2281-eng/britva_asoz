package britva.client.module.impl.render;

import britva.client.event.Subscribe;
import britva.client.event.impl.PlayerUpdateEvent;
import britva.client.event.impl.WorldRenderEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.render.ColorUtils;
import britva.client.setting.SliderSetting;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.CoreShaders;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import sg.LazyValue;
import sg.WorldLineQuads;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import sg.FibonacciSphereMeshCache;
import sg.ClientTextureCache;
import com.mojang.blaze3d.vertex.BufferUploader;

public class Shapes extends Module {
   public static sg.LazyValue<Shapes> INSTANCE = sg.LazyValue.of(() -> Module.getModule(Shapes.class));
   public SliderSetting countSetting;
   public SliderSetting nodeCountSetting;
   public SliderSetting lineWidthSetting;
   public SliderSetting radiusSetting;
   private static final String string6 = "image/fireflys.png";
   private static final double БЯ = 2.2;
   private static final double БO = 0.75;
   private static final double Бф = 4.5;
   private static final double Бы = 0.42;
   private static final double Бь = 0.05;
   private final List<Shapes.Body> bodies;
   private final List<Shapes.Body> visibleBodies;
   private final Random random;
   private boolean wasSwinging;
   private Shapes.Figure figure;
   private int cachedNodeCount;
   private final float[] colorComponents;
   private final Quaternionf rotationQuaternion;
   private final Matrix3f rotationMatrix;
   private final Vector3f cameraForward;
   private final Vector3f cameraRight;
   private final Vector3f cameraUp;
   private double[] collisionBoxes;
   private int collisionBoxCount;
   private final net.minecraft.world.phys.shapes.Shapes.DoubleLineConsumer collisionBoxConsumer;
   private static final String MODULE_NAME = "Shapes";
   private static final String MODULE_DESCRIPTION = "Геосферы, плавающие вокруг игрока";
   private static final String COUNT_LABEL = "Количество";
   private static final float DEFAULT_COUNT = 16.0F;
   private static final float MIN_COUNT = 3.0F;
   private static final float MAX_COUNT = 60.0F;
   private static final String NODE_COUNT_LABEL = "Узлов";
   private static final float DEFAULT_NODE_COUNT = 42.0F;
   private static final float MIN_NODE_COUNT = 12.0F;
   private static final float MAX_NODE_COUNT = 200.0F;
   private static final String LINE_WIDTH_LABEL = "Толщина линий";
   private static final float DEFAULT_LINE_WIDTH = 1.2F;
   private static final float MIN_LINE_WIDTH = 0.5F;
   private static final float MAX_LINE_WIDTH = 3.0F;
   private static final float LINE_WIDTH_STEP = 0.1F;
   private static final String RADIUS_LABEL = "Радиус";
   private static final float DEFAULT_RADIUS = 18.0F;
   private static final float MIN_RADIUS = 6.0F;
   private static final float MAX_RADIUS = 40.0F;
   private static final String FIGURES_ALIAS = "фигуры";
   private static final String SHAPES_ALIAS = "shapes";
   private static final String GEOSPHERE_ALIAS = "геосфера";
   private static final String PARTICLES_ALIAS = "частицы";
   private static final String ATMOSPHERE_ALIAS = "атмосфера";
   private static final double MIN_MOVEMENT_SPEED = 1.0E-9;
   private static final double MAX_MOVEMENT_SUBSTEPS = 8.0;
   private static final double SUBSTEP_RADIUS_FRACTION = 0.5;
   private static final double COLLISION_BOUNDS_PADDING = 0.5;
   private static final double MIN_BOX_NORMAL_DISTANCE = 1.0E-7;
   private static final double INITIAL_NEAREST_FACE_DISTANCE = Double.MAX_VALUE;
   private static final double MIN_X_FACE_NORMAL = -1.0;
   private static final double MIN_Y_FACE_NORMAL = -1.0;
   private static final double MIN_Z_FACE_NORMAL = -1.0;
   private static final double COLLISION_PUSH_X_EPSILON = 1.0E-5;
   private static final double COLLISION_PUSH_Y_EPSILON = 1.0E-5;
   private static final double COLLISION_PUSH_Z_EPSILON = 1.0E-5;
   private static final double BOUNCE_X_MULTIPLIER = 1.75;
   private static final double BOUNCE_Y_MULTIPLIER = 1.75;
   private static final double BOUNCE_Z_MULTIPLIER = 1.75;
   private static final float WORLD_COLLISION_GLOW = 0.35F;
   private static final double ORBIT_CENTER_HEIGHT = 2.5;
   private static final double MIN_ORBIT_DISTANCE = 1.0E-4;
   private static final double MAX_ORBIT_ACCELERATION = 0.05;
   private static final double ORBIT_ACCELERATION_GAIN = 0.012;
   private static final double MIN_BODY_DISTANCE_SQUARED = 1.0E-6;
   private static final double PAIR_PENETRATION_FRACTION = 0.5;
   private static final float FIRST_BODY_COLLISION_GLOW = 0.25F;
   private static final float SECOND_BODY_COLLISION_GLOW = 0.25F;
   private static final double MAX_SWING_DISTANCE = 4.5;
   private static final double INITIAL_SWING_SCORE = Double.MAX_VALUE;
   private static final double SWING_SCORE_DISTANCE_WEIGHT = 0.05;
   private static final double MIN_SWING_NORMAL_DISTANCE = 1.0E-4;
   private static final double SWING_IMPULSE = 0.42;
   private static final double SWING_DISTANCE_FADE_FRACTION = 0.5;
   private static final double SWING_FADE_DISTANCE = 4.5;
   private static final double SWING_ANGULAR_IMPULSE = 0.05;
   private static final double SPAWN_FALLBACK_HEIGHT = 2.0;
   private static final double MAX_SPAWN_HEIGHT = 5.0;
   private static final double MIN_SPAWN_VELOCITY_X = -1.0;
   private static final double MAX_SPAWN_VELOCITY_Y = 2.0;
   private static final double MIN_SPAWN_VELOCITY_Z = -1.0;
   private static final double SPAWN_VELOCITY_SCALE = 0.04;
   private static final double MIN_ANGULAR_VELOCITY_X = -1.0;
   private static final double MIN_ANGULAR_VELOCITY_Y = -1.0;
   private static final double MIN_ANGULAR_VELOCITY_Z = -1.0;
   private static final double SPAWN_ANGULAR_VELOCITY_SCALE = 0.025;
   private static final double MIN_LIFETIME_TICKS = 60.0;
   private static final double MAX_LIFETIME_TICKS = 160.0;
   private static final double MIN_BODY_SCALE = 0.5;
   private static final float CAMERA_FORWARD_Z = -1.0F;
   private static final String NODE_TEXTURE = "image/fireflys.png";
   private static final float BASE_EDGE_ALPHA = 0.75F;
   private static final float GLOW_EDGE_ALPHA = 0.25F;
   private static final double NODE_SIZE_MULTIPLIER = 2.2;
   private static final float RED_NORMALIZER = 255.0F;
   private static final float GREEN_NORMALIZER = 255.0F;
   private static final float BLUE_NORMALIZER = 255.0F;
   private static final float ALPHA_NORMALIZER = 255.0F;
   private static final float MIN_RENDER_ALPHA = 0.01F;
   private static final double MIN_FORWARD_PROJECTION = -1.5;
   private static final double GLOW_SCALE_INCREMENT = 0.45;
   private static final double NODE_SIZE_NUMERATOR = 0.075;
   private static final double MIN_NODE_SIZE = 0.01;
   private static final double MAX_NODE_SIZE = 0.026;
   private static final double FIGURE_REACH = 0.5;

   private boolean resolveBoxCollision(Shapes.Body body, int boxOffset, double radius) {
      double minX = this.collisionBoxes[boxOffset];
      double minY = this.collisionBoxes[boxOffset + 1];
      double minZ = this.collisionBoxes[boxOffset + 2];
      double maxX = this.collisionBoxes[boxOffset + 3];
      double maxY = this.collisionBoxes[boxOffset + 4];
      double maxZ = this.collisionBoxes[boxOffset + 5];
      double closestX = Mth.clamp(body.position.x, minX, maxX);
      double closestY = Mth.clamp(body.position.y, minY, maxY);
      double closestZ = Mth.clamp(body.position.z, minZ, maxZ);
      double deltaX = body.position.x - closestX;
      double deltaY = body.position.y - closestY;
      double deltaZ = body.position.z - closestZ;
      double distanceSquared = deltaX * deltaX
         + deltaY * deltaY
         + deltaZ * deltaZ;
      if (distanceSquared >= radius * radius) {
         return false;
      }

      double distance = Math.sqrt(distanceSquared);
      double normalX;
      double normalY;
      double normalZ;
      double penetration;
      if (distance < MIN_BOX_NORMAL_DISTANCE) {
         double nearestFaceDistance = INITIAL_NEAREST_FACE_DISTANCE;
         normalX = 0.0;
         normalY = 1.0;
         normalZ = 0.0;
         double[] faceDistances = new double[]{
            body.position.x - minX,
            maxX - body.position.x,
            body.position.y - minY,
            maxY - body.position.y,
            body.position.z - minZ,
            maxZ - body.position.z
         };

         for (int faceIndex = 0; faceIndex < 6; faceIndex++) {
            double faceDistance = Math.abs(faceDistances[faceIndex]);
            if (!(faceDistance >= nearestFaceDistance)) {
               nearestFaceDistance = faceDistance;
               normalX = faceIndex == 0 ? MIN_X_FACE_NORMAL : (faceIndex == 1 ? 1.0 : 0.0);
               normalY = faceIndex == 2 ? MIN_Y_FACE_NORMAL : (faceIndex == 3 ? 1.0 : 0.0);
               normalZ = faceIndex == 4 ? MIN_Z_FACE_NORMAL : (faceIndex == 5 ? 1.0 : 0.0);
            }
         }

         penetration = radius + nearestFaceDistance;
      } else {
         normalX = deltaX / distance;
         normalY = deltaY / distance;
         normalZ = deltaZ / distance;
         penetration = radius - distance;
      }

      body.position = body.position
         .add(
            normalX * (penetration + COLLISION_PUSH_X_EPSILON),
            normalY * (penetration + COLLISION_PUSH_Y_EPSILON),
            normalZ * (penetration + COLLISION_PUSH_Z_EPSILON)
         );
      double normalVelocity = body.velocity.x * normalX
         + body.velocity.y * normalY
         + body.velocity.z * normalZ;
      if (normalVelocity < 0.0) {
         body.velocity = body.velocity
            .subtract(
               normalX * BOUNCE_X_MULTIPLIER * normalVelocity,
               normalY * BOUNCE_Y_MULTIPLIER * normalVelocity,
               normalZ * BOUNCE_Z_MULTIPLIER * normalVelocity
            );
         body.addImpactGlow(WORLD_COLLISION_GLOW);
      }

      return true;
   }

   private void resolveWorldCollisions(Shapes.Body body, double radius) {
      for (int pass = 0; pass < 4; pass++) {
         boolean collided = false;

         for (int boxIndex = 0; boxIndex < this.collisionBoxCount; boxIndex++) {
            if (this.resolveBoxCollision(body, boxIndex * 6, radius)) {
               collided = true;
            }
         }

         if (!collided) {
            return;
         }
      }
   }

   private void moveBody(Shapes.Body body, Shapes.Figure figure) {
      double radius = body.scale * figure.reach;
      double speed = body.velocity.length();
      if (!(speed < MIN_MOVEMENT_SPEED)) {
         this.collectCollisionBoxes(body.position, body.position.add(body.velocity), radius);
         if (this.collisionBoxCount == 0) {
            body.position = body.position.add(body.velocity);
         } else {
            int substeps = (int)Math.min(MAX_MOVEMENT_SUBSTEPS, Math.max(1.0, Math.ceil(speed / (radius * SUBSTEP_RADIUS_FRACTION))));
            Vec3 stepVelocity = body.velocity.scale(1.0 / substeps);

            for (int step = 0; step < substeps; step++) {
               body.position = body.position.add(stepVelocity);
               this.resolveWorldCollisions(body, radius);
            }
         }
      }
   }

   private void emitBillboardQuad(
      BufferBuilder buffer,
      double x,
      double y,
      double z,
      double halfSize,
      int color
   ) {
      this.emitBillboardVertex(
         buffer,
         x,
         y,
         z,
         -halfSize,
         -halfSize,
         0.0F,
         1.0F,
         color
      );
      this.emitBillboardVertex(
         buffer,
         x,
         y,
         z,
         halfSize,
         -halfSize,
         1.0F,
         1.0F,
         color
      );
      this.emitBillboardVertex(
         buffer,
         x,
         y,
         z,
         halfSize,
         halfSize,
         1.0F,
         0.0F,
         color
      );
      this.emitBillboardVertex(
         buffer,
         x,
         y,
         z,
         -halfSize,
         halfSize,
         0.0F,
         0.0F,
         color
      );
   }

   private Shapes.Figure getFigure() {
      int nodeCount = this.nodeCountSetting.getValue().intValue();
      if (this.figure != null && this.cachedNodeCount == nodeCount) {
         return this.figure;
      }

      this.cachedNodeCount = nodeCount;
      this.figure = buildFigure(nodeCount);
      return this.figure;
   }

   private void pushLookedAtBody(Shapes.Figure figure) {
      Vec3 eye = mc.player.getEyePosition();
      Vec3 look = mc.player.getLookAngle();
      double maxDistance = MAX_SWING_DISTANCE;
      HitResult hitResult = mc.hitResult;
      if (hitResult != null && hitResult.getType() != HitResult.Type.MISS) {
         maxDistance = Math.min(maxDistance, hitResult.getLocation().distanceTo(eye));
      }

      Shapes.Body selectedBody = null;
      double bestScore = INITIAL_SWING_SCORE;
      double selectedDistance = 0.0;

      for (Shapes.Body body : this.bodies) {
         double radius = body.scale * figure.reach;
         double deltaX = body.position.x - eye.x;
         double deltaY = body.position.y - eye.y;
         double deltaZ = body.position.z - eye.z;
         double projection = deltaX * look.x
            + deltaY * look.y
            + deltaZ * look.z;
         if (!(projection <= 0.0)) {
            double perpendicularDistanceSquared = deltaX * deltaX
               + deltaY * deltaY
               + deltaZ * deltaZ
               - projection * projection;
            if (!(perpendicularDistanceSquared >= radius * radius)) {
               double hitDistance = projection
                  - Math.sqrt(radius * radius - perpendicularDistanceSquared);
               if (!(hitDistance > maxDistance)) {
                  double relativeOffset = Math.sqrt(Math.max(0.0, perpendicularDistanceSquared)) / radius;
                  double score = relativeOffset + Math.max(0.0, hitDistance) * SWING_SCORE_DISTANCE_WEIGHT;
                  if (!(score >= bestScore)) {
                     bestScore = score;
                     selectedDistance = Math.max(0.0, hitDistance);
                     selectedBody = body;
                  }
               }
            }
         }
      }

      if (selectedBody != null) {
         Vec3 hitPoint = eye.add(look.scale(selectedDistance));
         Vec3 hitToCenter = selectedBody.position.subtract(hitPoint);
         double normalDistance = hitToCenter.length();
         Vec3 impulseDirection = normalDistance > MIN_SWING_NORMAL_DISTANCE
            ? hitToCenter.scale(1.0 / normalDistance)
            : look;
         double impulse = SWING_IMPULSE * (1.0 - SWING_DISTANCE_FADE_FRACTION * Mth.clamp(selectedDistance / SWING_FADE_DISTANCE, 0.0, 1.0));
         selectedBody.velocity = selectedBody.velocity.add(impulseDirection.scale(impulse));
         selectedBody.angularVelocity = selectedBody.angularVelocity.add(look.cross(impulseDirection).scale(SWING_ANGULAR_IMPULSE));
         selectedBody.addImpactGlow(1.0F);
      }
   }

   @Subscribe
   public void onPlayerUpdate(PlayerUpdateEvent event) {
      if (mc.player != null) {
         this.bodies.removeIf(body -> body.ageTicks++ > body.lifetimeTicks);
         int maxBodies = this.countSetting.getValue().intValue();
         if (this.bodies.size() > maxBodies) {
            this.bodies.remove(this.bodies.size() - 1);
         }

         Shapes.Figure figure = this.getFigure();

         for (Shapes.Body body : this.bodies) {
            body.tick();
            this.moveBody(body, figure);
            this.applyOrbitAttraction(body);
         }

         this.resolveBodyCollisions(figure);
         boolean swinging = mc.player.swinging;
         if (swinging && !this.wasSwinging) {
            this.pushLookedAtBody(figure);
         }

         this.wasSwinging = swinging;
         if (this.bodies.size() < maxBodies) {
            this.bodies.add(this.spawnBody());
         }
      }
   }

   private void addCollisionBox(
      double minX,
      double minY,
      double minZ,
      double maxX,
      double maxY,
      double maxZ
   ) {
      int offset = this.collisionBoxCount * 6;
      if (offset + 6 > this.collisionBoxes.length) {
         this.collisionBoxes = Arrays.copyOf(this.collisionBoxes, this.collisionBoxes.length * 2);
      }

      this.collisionBoxes[offset] = minX;
      this.collisionBoxes[offset + 1] = minY;
      this.collisionBoxes[offset + 2] = minZ;
      this.collisionBoxes[offset + 3] = maxX;
      this.collisionBoxes[offset + 4] = maxY;
      this.collisionBoxes[offset + 5] = maxZ;
      this.collisionBoxCount++;
   }

   private void resolveBodyCollisions(Shapes.Figure figure) {
      double reach = figure.reach;

      for (int firstIndex = 0; firstIndex < this.bodies.size(); firstIndex++) {
         Shapes.Body firstBody = this.bodies.get(firstIndex);

         for (int secondIndex = firstIndex + 1; secondIndex < this.bodies.size(); secondIndex++) {
            Shapes.Body secondBody = this.bodies.get(secondIndex);
            double combinedRadius = (firstBody.scale + secondBody.scale) * reach;
            double deltaX = secondBody.position.x - firstBody.position.x;
            double deltaY = secondBody.position.y - firstBody.position.y;
            double deltaZ = secondBody.position.z - firstBody.position.z;
            double distanceSquared = deltaX * deltaX
               + deltaY * deltaY
               + deltaZ * deltaZ;
            if (!(distanceSquared > combinedRadius * combinedRadius) && !(distanceSquared < MIN_BODY_DISTANCE_SQUARED)) {
               double distance = Math.sqrt(distanceSquared);
               double normalX = deltaX / distance;
               double normalY = deltaY / distance;
               double normalZ = deltaZ / distance;
               double firstNormalVelocity = firstBody.velocity.x * normalX
                  + firstBody.velocity.y * normalY
                  + firstBody.velocity.z * normalZ;
               double secondNormalVelocity = secondBody.velocity.x * normalX
                  + secondBody.velocity.y * normalY
                  + secondBody.velocity.z * normalZ;
               if (!(firstNormalVelocity - secondNormalVelocity <= 0.0)) {
                  double velocityExchange = secondNormalVelocity - firstNormalVelocity;
                  firstBody.velocity = firstBody.velocity
                     .add(
                        normalX * velocityExchange,
                        normalY * velocityExchange,
                        normalZ * velocityExchange
                     );
                  secondBody.velocity = secondBody.velocity
                     .subtract(
                        normalX * velocityExchange,
                        normalY * velocityExchange,
                        normalZ * velocityExchange
                     );
                  double halfPenetration = (combinedRadius - distance) * PAIR_PENETRATION_FRACTION;
                  firstBody.position = firstBody.position
                     .subtract(
                        normalX * halfPenetration,
                        normalY * halfPenetration,
                        normalZ * halfPenetration
                     );
                  secondBody.position = secondBody.position
                     .add(
                        normalX * halfPenetration,
                        normalY * halfPenetration,
                        normalZ * halfPenetration
                     );
                  firstBody.addImpactGlow(FIRST_BODY_COLLISION_GLOW);
                  secondBody.addImpactGlow(SECOND_BODY_COLLISION_GLOW);
               }
            }
         }
      }
   }

   private double randomBetween(double minimum, double maximum) {
      return minimum + this.random.nextDouble() * (maximum - minimum);
   }

   private Shapes.Body spawnBody() {
      double spawnRadius = this.radiusSetting.getValue().floatValue();
      Vec3 position = mc.player.position().add(0.0, SPAWN_FALLBACK_HEIGHT, 0.0);

      for (int attempt = 0; attempt < 8; attempt++) {
         Vec3 candidate = mc.player
            .position()
            .add(
               this.randomBetween(-spawnRadius, spawnRadius),
               this.randomBetween(0.0, MAX_SPAWN_HEIGHT),
               this.randomBetween(-spawnRadius, spawnRadius)
            );
         if (mc.level.getBlockState(BlockPos.containing(candidate)).isAir()) {
            position = candidate;
            break;
         }
      }

      Vec3 velocity = new Vec3(this.randomBetween(MIN_SPAWN_VELOCITY_X, 1.0), this.randomBetween(0.0, MAX_SPAWN_VELOCITY_Y), this.randomBetween(MIN_SPAWN_VELOCITY_Z, 1.0)).scale(SPAWN_VELOCITY_SCALE);
      Vec3 angularVelocity = new Vec3(this.randomBetween(MIN_ANGULAR_VELOCITY_X, 1.0), this.randomBetween(MIN_ANGULAR_VELOCITY_Y, 1.0), this.randomBetween(MIN_ANGULAR_VELOCITY_Z, 1.0)).scale(SPAWN_ANGULAR_VELOCITY_SCALE);
      return new Shapes.Body(position, velocity, angularVelocity, (int)this.randomBetween(MIN_LIFETIME_TICKS, MAX_LIFETIME_TICKS), (float)this.randomBetween(MIN_BODY_SCALE, 1.0));
   }

   private void applyOrbitAttraction(Shapes.Body body) {
      double deltaX = body.position.x - mc.player.getX();
      double deltaY = body.position.y - mc.player.getY() - ORBIT_CENTER_HEIGHT;
      double deltaZ = body.position.z - mc.player.getZ();
      double distance = Math.sqrt(
         deltaX * deltaX
            + deltaY * deltaY
            + deltaZ * deltaZ
      );
      double radius = this.radiusSetting.getValue().floatValue();
      if (!(distance <= radius) && !(distance < MIN_ORBIT_DISTANCE)) {
         double acceleration = Math.min(MAX_ORBIT_ACCELERATION, (distance - radius) * ORBIT_ACCELERATION_GAIN) / distance;
         body.velocity = body.velocity
            .subtract(
               deltaX * acceleration,
               deltaY * acceleration,
               deltaZ * acceleration
            );
      }
   }

   private boolean prepareBodyRender(Shapes.Body body, Shapes.Figure figure, Vec3 cameraPosition, float partialTick) {
      body.renderAlpha = body.getFadeAlpha(partialTick);
      if (body.renderAlpha <= MIN_RENDER_ALPHA) {
         return false;
      }

      double relativeX = Mth.lerp(partialTick, body.previousPosition.x, body.position.x) - cameraPosition.x;
      double relativeY = Mth.lerp(partialTick, body.previousPosition.y, body.position.y) - cameraPosition.y;
      double relativeZ = Mth.lerp(partialTick, body.previousPosition.z, body.position.z) - cameraPosition.z;
      if (relativeX * this.cameraForward.x + relativeY * this.cameraForward.y + relativeZ * this.cameraForward.z < MIN_FORWARD_PROJECTION) {
         return false;
      }

      body.interpolatedGlow = Mth.lerp(partialTick, body.previousImpactGlow, body.impactGlow);
      double renderScale = body.scale * (1.0 + GLOW_SCALE_INCREMENT * body.interpolatedGlow);
      body.renderScale = renderScale;
      this.rotationQuaternion
         .rotationXYZ(
            (float)Mth.lerp(partialTick, body.previousRotationX, body.rotationX),
            (float)Mth.lerp(partialTick, body.previousRotationY, body.rotationY),
            (float)Mth.lerp(partialTick, body.previousRotationZ, body.rotationZ)
         );
      this.rotationMatrix.set(this.rotationQuaternion);
      float m00 = this.rotationMatrix.m00;
      float m01 = this.rotationMatrix.m01;
      float m02 = this.rotationMatrix.m02;
      float m10 = this.rotationMatrix.m10;
      float m11 = this.rotationMatrix.m11;
      float m12 = this.rotationMatrix.m12;
      float m20 = this.rotationMatrix.m20;
      float m21 = this.rotationMatrix.m21;
      float m22 = this.rotationMatrix.m22;
      float[] points = figure.points;
      float[] transformedPoints = body.getTransformedPoints(points.length);

      for (int pointOffset = 0; pointOffset < points.length; pointOffset += 3) {
         float x = points[pointOffset];
         float y = points[pointOffset + 1];
         float z = points[pointOffset + 2];
         transformedPoints[pointOffset] = (float)(
            relativeX
               + (
                     m00 * x
                        + m10 * y
                        + m20 * z
                  )
                  * renderScale
         );
         transformedPoints[pointOffset + 1] = (float)(
            relativeY
               + (
                     m01 * x
                        + m11 * y
                        + m21 * z
                  )
                  * renderScale
         );
         transformedPoints[pointOffset + 2] = (float)(
            relativeZ
               + (
                     m02 * x
                        + m12 * y
                        + m22 * z
                  )
                  * renderScale
         );
      }

      return true;
   }

   private void collectCollisionBoxes(Vec3 from, Vec3 to, double radius) {
      this.collisionBoxCount = 0;
      double padding = radius + COLLISION_BOUNDS_PADDING;
      AABB bounds = new AABB(
         Math.min(from.x, to.x) - padding,
         Math.min(from.y, to.y) - padding,
         Math.min(from.z, to.z) - padding,
         Math.max(from.x, to.x) + padding,
         Math.max(from.y, to.y) + padding,
         Math.max(from.z, to.z) + padding
      );

      for (VoxelShape collisionShape : mc.level.getBlockCollisions(null, bounds)) {
         collisionShape.forAllBoxes(this.collisionBoxConsumer);
      }
   }

   private static Shapes.Figure buildFigure(int nodeCount) {
      sg.FibonacciSphereMeshCache.Mesh mesh = sg.FibonacciSphereMeshCache.get(nodeCount);
      float[][] meshPoints = mesh.points();
      float[] points = new float[meshPoints.length * 3];

      for (int pointIndex = 0; pointIndex < meshPoints.length; pointIndex++) {
         points[pointIndex * 3] = meshPoints[pointIndex][0];
         points[pointIndex * 3 + 1] = meshPoints[pointIndex][1];
         points[pointIndex * 3 + 2] = meshPoints[pointIndex][2];
      }

      int[][] meshEdges = mesh.edges();
      int[] edges = new int[meshEdges.length * 2];

      for (int edgeIndex = 0; edgeIndex < meshEdges.length; edgeIndex++) {
         edges[edgeIndex * 2] = meshEdges[edgeIndex][0];
         edges[edgeIndex * 2 + 1] = meshEdges[edgeIndex][1];
      }

      double dotSize = Mth.clamp(NODE_SIZE_NUMERATOR / Math.sqrt(meshPoints.length), MIN_NODE_SIZE, MAX_NODE_SIZE);
      return new Shapes.Figure(points, edges, dotSize, FIGURE_REACH);
   }

   private void emitBillboardVertex(
      BufferBuilder buffer,
      double x,
      double y,
      double z,
      double rightOffset,
      double upOffset,
      float u,
      float v,
      int color
   ) {
      buffer.addVertex(
            (float)(x + this.cameraRight.x * rightOffset + this.cameraUp.x * upOffset),
            (float)(y + this.cameraRight.y * rightOffset + this.cameraUp.y * upOffset),
            (float)(z + this.cameraRight.z * rightOffset + this.cameraUp.z * upOffset)
         )
         .setUv(u, v)
         .setColor(color);
   }

   private void renderEdges(Shapes.Figure figure, int color) {
      BufferBuilder buffer = sg.WorldLineQuads.begin();
      double halfWidth = sg.WorldLineQuads.screenWidthScale(this.lineWidthSetting.getValue().floatValue());
      int[] edges = figure.edges;

      for (Shapes.Body body : this.visibleBodies) {
         this.setColorComponents(ColorUtils.multiplyAlpha(color, (BASE_EDGE_ALPHA + GLOW_EDGE_ALPHA * body.interpolatedGlow) * body.renderAlpha));
         float[] points = body.transformedPoints;

         for (int edgeOffset = 0; edgeOffset < edges.length; edgeOffset += 2) {
            int firstPointOffset = edges[edgeOffset] * 3;
            int secondPointOffset = edges[edgeOffset + 1] * 3;
            sg.WorldLineQuads.appendLine(
               buffer,
               points[firstPointOffset],
               points[firstPointOffset + 1],
               points[firstPointOffset + 2],
               points[secondPointOffset],
               points[secondPointOffset + 1],
               points[secondPointOffset + 2],
               halfWidth,
               this.colorComponents
            );
         }
      }

      this.drawBuffer(buffer);
   }

   private void renderNodes(Shapes.Figure figure, int color) {
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR);

      for (Shapes.Body body : this.visibleBodies) {
         double halfSize = figure.dotSize * body.renderScale * NODE_SIZE_MULTIPLIER;
         int nodeColor = ColorUtils.multiplyAlpha(color, body.renderAlpha);
         float[] points = body.transformedPoints;

         for (int pointOffset = 0; pointOffset < points.length; pointOffset += 3) {
            this.emitBillboardQuad(
               buffer,
               points[pointOffset],
               points[pointOffset + 1],
               points[pointOffset + 2],
               halfSize,
               nodeColor
            );
         }
      }

      this.drawBuffer(buffer);
   }

   private void drawBuffer(BufferBuilder buffer) {
      MeshData meshData = buffer.build();
      if (meshData != null) {
         com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(meshData);
      }
   }

   private void setColorComponents(int color) {
      this.colorComponents[0] = (color >> 16 & 0xFF) / RED_NORMALIZER;
      this.colorComponents[1] = (color >> 8 & 0xFF) / GREEN_NORMALIZER;
      this.colorComponents[2] = (color & 0xFF) / BLUE_NORMALIZER;
      this.colorComponents[3] = (color >>> 24 & 0xFF) / ALPHA_NORMALIZER;
   }

   public Shapes() {
      super(MODULE_NAME, Category.Render, -1, MODULE_DESCRIPTION);
      this.countSetting = new SliderSetting(COUNT_LABEL, DEFAULT_COUNT, MIN_COUNT, MAX_COUNT, 1.0F);
      this.nodeCountSetting = new SliderSetting(NODE_COUNT_LABEL, DEFAULT_NODE_COUNT, MIN_NODE_COUNT, MAX_NODE_COUNT, 1.0F);
      this.lineWidthSetting = new SliderSetting(LINE_WIDTH_LABEL, DEFAULT_LINE_WIDTH, MIN_LINE_WIDTH, MAX_LINE_WIDTH, LINE_WIDTH_STEP);
      this.radiusSetting = new SliderSetting(RADIUS_LABEL, DEFAULT_RADIUS, MIN_RADIUS, MAX_RADIUS, 1.0F);
      this.bodies = new ArrayList<>();
      this.visibleBodies = new ArrayList<>();
      this.random = new Random();
      this.cachedNodeCount = -1;
      this.colorComponents = new float[4];
      this.rotationQuaternion = new Quaternionf();
      this.rotationMatrix = new Matrix3f();
      this.cameraForward = new Vector3f();
      this.cameraRight = new Vector3f();
      this.cameraUp = new Vector3f();
      this.collisionBoxes = new double[384];
      this.collisionBoxConsumer = this::addCollisionBox;
      this.addSettings(this.countSetting, this.nodeCountSetting, this.lineWidthSetting, this.radiusSetting);
      this.addSearchAliases(FIGURES_ALIAS, SHAPES_ALIAS, GEOSPHERE_ALIAS, PARTICLES_ALIAS, ATMOSPHERE_ALIAS);
   }

   @Override
   protected void onDisabled() {
      super.onDisabled();
      this.bodies.clear();
      this.visibleBodies.clear();
      this.wasSwinging = false;
   }

   @Subscribe
   public void onWorldRender(WorldRenderEvent event) {
      if (!this.bodies.isEmpty() && mc.level != null) {
         Camera camera = event.getCamera();
         Vec3 cameraPosition = camera.getPosition();
         float partialTick = event.getPartialTick();
         int color = ColorUtils.replaceAlpha(ColorUtils.getThemeColor(), 255);
         Shapes.Figure figure = this.getFigure();
         this.cameraForward.set(0.0F, 0.0F, CAMERA_FORWARD_Z);
         camera.rotation().transform(this.cameraForward);
         this.cameraRight.set(1.0F, 0.0F, 0.0F);
         camera.rotation().transform(this.cameraRight);
         this.cameraUp.set(0.0F, 1.0F, 0.0F);
         camera.rotation().transform(this.cameraUp);
         this.visibleBodies.clear();

         for (Shapes.Body body : this.bodies) {
            if (this.prepareBodyRender(body, figure, cameraPosition, partialTick)) {
               this.visibleBodies.add(body);
            }
         }

         if (!this.visibleBodies.isEmpty()) {
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.disableCull();
            RenderSystem.setShader(CoreShaders.POSITION_COLOR);
            this.renderEdges(figure, color);
            DynamicTexture nodeTexture = sg.ClientTextureCache.get(NODE_TEXTURE);
            if (nodeTexture != null) {
               RenderSystem.setShader(CoreShaders.POSITION_TEX_COLOR);
               RenderSystem.setShaderTexture(0, nodeTexture.getId());
               this.renderNodes(figure, color);
               RenderSystem.setShaderTexture(0, 0);
            }

            RenderSystem.depthMask(true);
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
         }
      }
   }

   private static final class Body {
      private Vec3 position;
      private Vec3 previousPosition;
      private Vec3 velocity;
      private Vec3 angularVelocity;
      private double rotationX;
      private double rotationY;
      private double rotationZ;
      private double previousRotationX;
      private double previousRotationY;
      private double previousRotationZ;
      private final int lifetimeTicks;
      private final float scale;
      private int ageTicks;
      private float impactGlow;
      private float previousImpactGlow;
      private double renderScale;
      private float renderAlpha;
      private float interpolatedGlow;
      private float[] transformedPoints = new float[0];
      private static final float GLOW_DECAY_PER_TICK = 0.11F;
      private static final double VELOCITY_DAMPING = 0.99;
      private static final double ANGULAR_VELOCITY_DAMPING = 0.99;
      private static final float MAX_FADE_TICKS = 20.0F;
      private static final float LIFETIME_FADE_DIVISOR = 3.0F;

      private Body(
         Vec3 position, Vec3 velocity, Vec3 angularVelocity, int lifetimeTicks, float scale
      ) {
         this.position = position;
         this.previousPosition = position;
         this.velocity = velocity;
         this.angularVelocity = angularVelocity;
         this.lifetimeTicks = lifetimeTicks;
         this.scale = scale;
      }

      private void tick() {
         this.previousPosition = this.position;
         this.previousRotationX = this.rotationX;
         this.previousRotationY = this.rotationY;
         this.previousRotationZ = this.rotationZ;
         this.previousImpactGlow = this.impactGlow;
         this.impactGlow = Math.max(0.0F, this.impactGlow - GLOW_DECAY_PER_TICK);
         this.rotationX = this.rotationX + this.angularVelocity.x;
         this.rotationY = this.rotationY + this.angularVelocity.y;
         this.rotationZ = this.rotationZ + this.angularVelocity.z;
         this.velocity = this.velocity.scale(VELOCITY_DAMPING);
         this.angularVelocity = this.angularVelocity.scale(ANGULAR_VELOCITY_DAMPING);
      }

      private float[] getTransformedPoints(int coordinateCount) {
         if (this.transformedPoints.length != coordinateCount) {
            this.transformedPoints = new float[coordinateCount];
         }

         return this.transformedPoints;
      }

      private float getFadeAlpha(float partialTick) {
         float interpolatedAge = this.ageTicks + partialTick;
         float fadeTicks = Math.min(MAX_FADE_TICKS, this.lifetimeTicks / LIFETIME_FADE_DIVISOR);
         if (interpolatedAge < fadeTicks) {
            return Mth.clamp(interpolatedAge / fadeTicks, 0.0F, 1.0F);
         }

         float remainingTicks = this.lifetimeTicks - interpolatedAge;
         return remainingTicks < fadeTicks ? Mth.clamp(remainingTicks / fadeTicks, 0.0F, 1.0F) : 1.0F;
      }

      private void addImpactGlow(float glow) {
         this.impactGlow = Math.max(this.impactGlow, glow);
      }
   }

   private record Figure(float[] points, int[] edges, double dotSize, double reach) {
   }
}
