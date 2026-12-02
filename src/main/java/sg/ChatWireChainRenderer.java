package sg;

import britva.client.event.Subscribe;
import britva.client.event.impl.RenderEvent;
import britva.client.event.impl.WorldChangeEvent;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.CoreShaders;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class ChatWireChainRenderer {
   private static final int кБ = -38476;
   private static final int к2 = -65536;
   private static final int к西 = 255;
   private static final int кЙ = 255;
   private static final int кн = 105;
   private static final int кк = 180;
   private static final int кр = 255;
   private static final int кй = 255;
   private static final int кв = 0;
   private static final int кФ = 0;
   private static final RenderType WIRE_RENDER_TYPE = RenderType.create(
      sg.ChatWireChainRenderer.RENDER_TYPE_NAME,
      com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR,
      VertexFormat.Mode.DEBUG_LINES,
      4096,
      false,
      true,
      RenderType.CompositeState.builder()
         .setShaderState(new RenderStateShard.ShaderStateShard(CoreShaders.POSITION_COLOR))
         .setLineState(new RenderStateShard.LineStateShard(OptionalDouble.of(sg.ChatWireChainRenderer.LINE_WIDTH)))
         .setLayeringState(RenderStateShard.VIEW_OFFSET_Z_LAYERING)
         .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
         .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
         .setCullState(RenderStateShard.NO_CULL)
         .setWriteMaskState(RenderStateShard.COLOR_WRITE)
         .createCompositeState(false)
   );
   private static final int кш = 9;
   private static final float ЙO = 1.0F;
   private static final float Йф = 0.125F;
   private static final float Йы = 0.11F;
   private static final float Йь = 0.12F;
   private static final int кж = 16;
   private static final float Й必 = 0.012F;
   private static final float Й0 = 0.86F;
   private static final float Йс = 0.55F;
   private static final int кI = 8;
   private static final float Йу = 0.002F;
   private static final float Й3 = 0.0F;
   private static final float ЙП = 0.92F;
   private static final float Йэ = 0.28F;
   private static final float Й1 = 3.2F;
   private static final float ЙО = 2.6F;
   private static final float Йз = 0.3F;
   private static final float ЙС = 0.82F;
   private static final float ЙЗ = 0.55F;
   private static final float[] ringCosines = new float[16];
   private static final float[] ringSines = new float[16];
   private static final int кК = 8;
   private static final int к4 = 12;
   private static final int кц = 10;
   private static final int ка = 16;
   private static final float[] baseSphereAzimuthCosines12 = new float[13];
   private static final float[] baseSphereAzimuthSines12 = new float[13];
   private static final float[] tipSpherePolarCosines8 = new float[9];
   private static final float[] tipSpherePolarSines8 = new float[9];
   private static final float[] baseSphereAzimuthCosines16 = new float[17];
   private static final float[] baseSphereAzimuthSines16 = new float[17];
   private static final float[] baseSpherePolarCosines10 = new float[11];
   private static final float[] baseSpherePolarSines10 = new float[11];
   private final Map<UUID, sg.ChatWireChainRenderer.Chain> chains = new HashMap<>();
   private final Minecraft minecraft = Minecraft.getInstance();
   private final ByteBufferBuilder buffer;
   private final List<LivingEntity> nearbyPlayers;
   private final Vector3f anchor;
   private final Vector3f forward;
   private final Vector3f inertialDirection;
   private final Vector3f simulationScratch;
   private final Vector3f targetScratch;
   private final Vector3f entityVelocity;
   private final Vector3f acceleration;
   private final Vector3f offsetCorrection;
   private final Vector3f tangent;
   private final Vector3f ringRight;
   private final Vector3f ringUp;
   private final Vector3f referenceAxis;
   private static final Vector3f WORLD_UP;
   private static final Vector3f WORLD_RIGHT;
   private static final Vector3f ZERO_VECTOR;
   private final BlockPos.MutableBlockPos mutableBlockPos;
   private static final int BUFFER_CAPACITY = 262144;
   private static final float NEARBY_RADIUS = 12.0F;
   private static final float ANCHOR_FORWARD_OFFSET = 0.2F;
   private static final double ANCHOR_HEIGHT_FRACTION = 0.32;
   private static final double ANCHOR_Y_OFFSET = 0.15;
   private static final float ACCELERATION_X_GAIN = 3.2F;
   private static final float ACCELERATION_Y_GAIN = 2.6F;
   private static final float ACCELERATION_Z_GAIN = 3.2F;
   private static final double FALLING_OFFSET_GAIN = 0.35;
   private static final double MAX_FALLING_OFFSET = 0.3;
   private static final float MAX_DESIRED_OFFSET_SQUARED = 0.3025F;
   private static final float MAX_DESIRED_OFFSET = 0.55F;
   private static final float OFFSET_SPRING_GAIN = 0.3F;
   private static final float OFFSET_VELOCITY_DAMPING = 0.82F;
   private static final float MAX_ACTUAL_OFFSET_SQUARED = 0.3025F;
   private static final float MAX_ACTUAL_OFFSET = 0.55F;
   private static final float MIN_DIRECTION_SQUARED = 1.0E-6F;
   private static final float INITIAL_SEGMENT_LENGTH = 0.125F;
   private static final float REMOTE_GRAVITY = 0.012F;
   private static final float LOCAL_BEND_STRENGTH = 0.92F;
   private static final float REMOTE_BEND_STRENGTH = 0.55F;
   private static final float VERLET_DAMPING = 0.86F;
   private static final float ANCHORED_SEGMENT_LENGTH = 0.125F;
   private static final float ALIGNMENT_PROGRESS_DIVISOR = 8.0F;
   private static final float LOCAL_ALIGNMENT_GAIN = 0.28F;
   private static final float LOCAL_ALIGNMENT_DECAY = 0.45F;
   private static final float ALIGNMENT_SEGMENT_LENGTH = 0.125F;
   private static final float MIN_SEGMENT_LENGTH_SQUARED = 1.0E-10F;
   private static final float CONSTRAINT_SEGMENT_LENGTH = 0.125F;
   private static final float START_CONSTRAINT_WEIGHT = 0.5F;
   private static final float END_CONSTRAINT_WEIGHT = 0.5F;
   private static final float NEIGHBOR_AVERAGE_FACTOR = 0.5F;
   private static final float BEND_GAIN = 0.25F;
   private static final float TIP_COLLISION_RADIUS = 0.12F;
   private static final float BODY_COLLISION_RADIUS = 0.11F;
   private static final float MIN_BOX_DISTANCE_SQUARED = 1.0E-8F;
   private static final float OUTSIDE_COLLISION_MARGIN = 0.002F;
   private static final float MIN_X_COLLISION_MARGIN = 0.002F;
   private static final float MAX_X_COLLISION_MARGIN = 0.002F;
   private static final float MIN_Y_COLLISION_MARGIN = 0.002F;
   private static final float MAX_Y_COLLISION_MARGIN = 0.002F;
   private static final float MIN_Z_COLLISION_MARGIN = 0.002F;
   private static final float MAX_Z_COLLISION_MARGIN = 0.002F;
   private static final float MIN_TANGENT_SQUARED = 1.0E-8F;
   private static final float REFERENCE_AXIS_THRESHOLD = 0.95F;
   private static final float RING_PROGRESS_DIVISOR = 8.0F;
   private static final float START_RING_RADIUS = 0.11F;
   private static final float END_RING_RADIUS = 0.0935F;
   private static final float TIP_SPHERE_RADIUS = 0.12F;
   private static final double BASE_HEIGHT_FRACTION = 0.32;
   private static final float LEFT_BASE_SPHERE_X = -0.14F;
   private static final float RIGHT_BASE_SPHERE_X = 0.14F;
   private static final double BASE_SPHERE_Y_OFFSET = 0.15;
   private static final double BASE_SPHERE_FORWARD_OFFSET = 0.2;
   private static final float BASE_SPHERE_RADIUS = 0.16F;
   private static final long STALE_CHAIN_TICKS = 40L;
   private static final String RENDER_TYPE_NAME = "gid";
   private static final double LINE_WIDTH = 1.5;
   private static final double RING_FULL_TURN = Math.PI * 2;
   private static final double RING_TABLE_DIVISOR = 16.0;
   private static final double SPHERE12_FULL_TURN = Math.PI * 2;
   private static final double SPHERE12_AZIMUTH_DIVISOR = 12.0;
   private static final double TIP_HALF_TURN = Math.PI;
   private static final double TIP_POLAR_DIVISOR = 8.0;
   private static final double SPHERE16_FULL_TURN = Math.PI * 2;
   private static final double SPHERE16_AZIMUTH_DIVISOR = 16.0;
   private static final double BASE_HALF_TURN = Math.PI;
   private static final double BASE_POLAR_DIVISOR = 10.0;

   static {
      for (int ringIndex = 0; ringIndex < 16; ringIndex++) {
         double ringAngle = RING_FULL_TURN * ringIndex / RING_TABLE_DIVISOR;
         ringCosines[ringIndex] = (float)Math.cos(ringAngle);
         ringSines[ringIndex] = (float)Math.sin(ringAngle);
      }

      for (int baseAzimuthIndex = 0; baseAzimuthIndex <= 12; baseAzimuthIndex++) {
         double baseAzimuthAngle = SPHERE12_FULL_TURN * baseAzimuthIndex / SPHERE12_AZIMUTH_DIVISOR;
         baseSphereAzimuthCosines12[baseAzimuthIndex] = (float)Math.cos(baseAzimuthAngle);
         baseSphereAzimuthSines12[baseAzimuthIndex] = (float)Math.sin(baseAzimuthAngle);
      }

      for (int tipPolarIndex = 0; tipPolarIndex <= 8; tipPolarIndex++) {
         double tipPolarAngle = TIP_HALF_TURN * tipPolarIndex / TIP_POLAR_DIVISOR;
         tipSpherePolarCosines8[tipPolarIndex] = (float)Math.cos(tipPolarAngle);
         tipSpherePolarSines8[tipPolarIndex] = (float)Math.sin(tipPolarAngle);
      }

      for (int denseAzimuthIndex = 0; denseAzimuthIndex <= 16; denseAzimuthIndex++) {
         double denseAzimuthAngle = SPHERE16_FULL_TURN * denseAzimuthIndex / SPHERE16_AZIMUTH_DIVISOR;
         baseSphereAzimuthCosines16[denseAzimuthIndex] = (float)Math.cos(denseAzimuthAngle);
         baseSphereAzimuthSines16[denseAzimuthIndex] = (float)Math.sin(denseAzimuthAngle);
      }

      for (int basePolarIndex = 0; basePolarIndex <= 10; basePolarIndex++) {
         double basePolarAngle = BASE_HALF_TURN * basePolarIndex / BASE_POLAR_DIVISOR;
         baseSpherePolarCosines10[basePolarIndex] = (float)Math.cos(basePolarAngle);
         baseSpherePolarSines10[basePolarIndex] = (float)Math.sin(basePolarAngle);
      }

      WORLD_UP = new Vector3f(0.0F, 1.0F, 0.0F);
      WORLD_RIGHT = new Vector3f(1.0F, 0.0F, 0.0F);
      ZERO_VECTOR = new Vector3f(0.0F, 0.0F, 0.0F);
   }

   private void resolveBoxCollision(
      Vector3f point,
      double minX,
      double minY,
      double minZ,
      double maxX,
      double maxY,
      double maxZ,
      float radius
   ) {
      float closestX = (float)Mth.clamp(point.x, minX, maxX);
      float closestY = (float)Mth.clamp(point.y, minY, maxY);
      float closestZ = (float)Mth.clamp(point.z, minZ, maxZ);
      float deltaX = point.x - closestX;
      float deltaY = point.y - closestY;
      float deltaZ = point.z - closestZ;
      float distanceSquared = deltaX * deltaX
         + deltaY * deltaY
         + deltaZ * deltaZ;
      if (distanceSquared > MIN_BOX_DISTANCE_SQUARED) {
         if (!(distanceSquared >= radius * radius)) {
            float distance = (float)Math.sqrt(distanceSquared);
            float correction = (radius - distance + OUTSIDE_COLLISION_MARGIN) / distance;
            point.x += deltaX * correction;
            point.y += deltaY * correction;
            point.z += deltaZ * correction;
         }
      } else {
         double minXDistance = point.x - minX;
         double maxXDistance = maxX - point.x;
         double minYDistance = point.y - minY;
         double maxYDistance = maxY - point.y;
         double minZDistance = point.z - minZ;
         double maxZDistance = maxZ - point.z;
         int nearestFace = 0;
         double nearestDistance = minXDistance;
         if (maxXDistance < nearestDistance) {
            nearestFace = 1;
            nearestDistance = maxXDistance;
         }

         if (minYDistance < nearestDistance) {
            nearestFace = 2;
            nearestDistance = minYDistance;
         }

         if (maxYDistance < nearestDistance) {
            nearestFace = 3;
            nearestDistance = maxYDistance;
         }

         if (minZDistance < nearestDistance) {
            nearestFace = 4;
            nearestDistance = minZDistance;
         }

         if (maxZDistance < nearestDistance) {
            nearestFace = 5;
         }

         switch (nearestFace) {
            case 0:
               point.x = (float)minX - radius - MIN_X_COLLISION_MARGIN;
               break;
            case 1:
               point.x = (float)maxX + radius + MAX_X_COLLISION_MARGIN;
               break;
            case 2:
               point.y = (float)minY - radius - MIN_Y_COLLISION_MARGIN;
               break;
            case 3:
               point.y = (float)maxY + radius + MAX_Y_COLLISION_MARGIN;
               break;
            case 4:
               point.z = (float)minZ - radius - MIN_Z_COLLISION_MARGIN;
               break;
            case 5:
               point.z = (float)maxZ + radius + MAX_Z_COLLISION_MARGIN;
         }
      }
   }

   @Subscribe
   public void onPostEntitiesRender(RenderEvent.WorldRenderStageEvent.PostEntitiesRenderEvent event) {
      if (ChatScreen.omagad) {
         if (this.minecraft.level != null && this.minecraft.player != null) {
            float partialTick = this.minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false);
            PoseStack poseStack = new PoseStack();
            Vec3 camera = this.minecraft.gameRenderer.getMainCamera().getPosition();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableCull();
            RenderSystem.depthMask(false);
            MultiBufferSource.BufferSource bufferSource = MultiBufferSource.immediate(this.buffer);

            try {
               VertexConsumer vertices = bufferSource.getBuffer(WIRE_RENDER_TYPE);
               this.nearbyPlayers.clear();

               for (AbstractClientPlayer nearbyPlayer : this.minecraft.level.players()) {
                  if (nearbyPlayer.isAlive() && !(nearbyPlayer.distanceTo(this.minecraft.player) > NEARBY_RADIUS)) {
                     this.nearbyPlayers.add(nearbyPlayer);
                  }
               }

               long gameTime = this.minecraft.level.getGameTime();
               int playerIndex = 0;

               for (int playerCount = this.nearbyPlayers.size();
                  playerIndex < playerCount;
                  playerIndex++
               ) {
                  LivingEntity entity = this.nearbyPlayers.get(playerIndex);
                  sg.ChatWireChainRenderer.Chain chain = this.updateChain(entity, gameTime);

                  for (int nodeIndex = 0; nodeIndex < 9; nodeIndex++) {
                     chain.renderPositions[nodeIndex]
                        .set(chain.tickStartPositions[nodeIndex])
                        .lerp(chain.positions[nodeIndex], partialTick);
                  }

                  poseStack.pushPose();
                  poseStack.translate(-camera.x, -camera.y, -camera.z);
                  this.drawChain(vertices, poseStack.last().pose(), chain);
                  poseStack.popPose();
                  this.drawBaseSpheres(
                     vertices,
                     poseStack,
                     entity,
                     camera,
                     partialTick
                  );
               }

               this.chains.entrySet().removeIf(entry -> gameTime - entry.getValue().lastUpdatedTick > STALE_CHAIN_TICKS);
               bufferSource.endBatch();
            } finally {
               this.buffer.clear();
               RenderSystem.depthMask(true);
               RenderSystem.enableCull();
               RenderSystem.disableBlend();
            }
         }
      }
   }

   private void drawWireSphere(
      VertexConsumer vertices,
      Matrix4f matrix,
      Vector3f center,
      float radius,
      int polarSegments,
      int azimuthSegments,
      float[] polarCosines,
      float[] polarSines,
      float[] azimuthCosines,
      float[] azimuthSines,
      int red,
      int green,
      int blue,
      int alpha
   ) {
      float centerX = center.x;
      float centerY = center.y;
      float centerZ = center.z;

      for (int latitudeIndex = 0; latitudeIndex <= polarSegments; latitudeIndex++) {
         float latitudeY = radius * polarCosines[latitudeIndex];
         float latitudeRadius = radius * polarSines[latitudeIndex];

         for (int longitudeIndex = 0; longitudeIndex < azimuthSegments; longitudeIndex++) {
            vertices.addVertex(
                  matrix,
                  centerX + latitudeRadius * azimuthCosines[longitudeIndex],
                  centerY + latitudeY,
                  centerZ + latitudeRadius * azimuthSines[longitudeIndex]
               )
               .setColor(red, green, blue, alpha);
            vertices.addVertex(
                  matrix,
                  centerX + latitudeRadius * azimuthCosines[longitudeIndex + 1],
                  centerY + latitudeY,
                  centerZ + latitudeRadius * azimuthSines[longitudeIndex + 1]
               )
               .setColor(red, green, blue, alpha);
         }
      }

      for (int meridianIndex = 0; meridianIndex < azimuthSegments; meridianIndex++) {
         float meridianCosine = azimuthCosines[meridianIndex];
         float meridianSine = azimuthSines[meridianIndex];

         for (int polarIndex = 0; polarIndex < polarSegments; polarIndex++) {
            float startRadius = radius * polarSines[polarIndex];
            float startHeight = radius * polarCosines[polarIndex];
            float endRadius = radius * polarSines[polarIndex + 1];
            float endHeight = radius * polarCosines[polarIndex + 1];
            vertices.addVertex(
                  matrix,
                  centerX + startRadius * meridianCosine,
                  centerY + startHeight,
                  centerZ + startRadius * meridianSine
               )
               .setColor(red, green, blue, alpha);
            vertices.addVertex(
                  matrix,
                  centerX + endRadius * meridianCosine,
                  centerY + endHeight,
                  centerZ + endRadius * meridianSine
               )
               .setColor(red, green, blue, alpha);
         }
      }
   }

   private void drawBaseSpheres(
      VertexConsumer vertices,
      PoseStack poseStack,
      LivingEntity entity,
      Vec3 camera,
      float partialTick
   ) {
      double entityX = Mth.lerp(partialTick, entity.xOld, entity.getX());
      double entityY = Mth.lerp(partialTick, entity.yOld, entity.getY())
         + entity.getBbHeight() * BASE_HEIGHT_FRACTION;
      double entityZ = Mth.lerp(partialTick, entity.zOld, entity.getZ());
      float yaw = Mth.lerp(partialTick, entity.yRotO, entity.getYRot());
      poseStack.pushPose();
      poseStack.translate(
         entityX - camera.x,
         entityY - camera.y,
         entityZ - camera.z
      );
      poseStack.mulPose(new Quaternionf().rotateY((float)Math.toRadians(-yaw)));

      for (int sphereIndex = 0; sphereIndex < 2; sphereIndex++) {
         float sphereX = sphereIndex == 0 ? LEFT_BASE_SPHERE_X : RIGHT_BASE_SPHERE_X;
         poseStack.pushPose();
         poseStack.translate(sphereX, BASE_SPHERE_Y_OFFSET, BASE_SPHERE_FORWARD_OFFSET);
         this.drawWireSphere(vertices, poseStack.last().pose(), ZERO_VECTOR, BASE_SPHERE_RADIUS, 10, 16, baseSpherePolarCosines10, baseSpherePolarSines10, baseSphereAzimuthCosines16, baseSphereAzimuthSines16, 255, 105, 180, 255);
         poseStack.popPose();
      }

      poseStack.popPose();
   }

   @Subscribe
   public void onWorldChange(WorldChangeEvent event) {
      if (ChatScreen.omagad) {
         this.chains.clear();
      }
   }

   private sg.ChatWireChainRenderer.Chain updateChain(LivingEntity entity, long gameTime) {
      sg.ChatWireChainRenderer.Chain chain = this.chains
         .computeIfAbsent(entity.getUUID(), uuid -> new sg.ChatWireChainRenderer.Chain());
      if (chain.lastUpdatedTick == gameTime) {
         return chain;
      }

      chain.lastUpdatedTick = gameTime;
      boolean localPlayer = entity == this.minecraft.player;
      this.computeAnchor(entity, this.anchor);
      this.computeForward(entity, this.forward);
      if (localPlayer) {
         this.computeInertialDirection(entity, chain, this.forward, this.inertialDirection);
      } else {
         this.inertialDirection.set(this.forward);
      }

      if (!chain.initialized) {
         for (int initializeNodeIndex = 0; initializeNodeIndex < 9; initializeNodeIndex++) {
            chain.positions[initializeNodeIndex].set(this.anchor).fma(INITIAL_SEGMENT_LENGTH * initializeNodeIndex, this.forward);
            chain.previousPositions[initializeNodeIndex].set(chain.positions[initializeNodeIndex]);
         }

         chain.previousEntityVelocity.set(0.0F, 0.0F, 0.0F);
         chain.initialized = true;
      }

      for (int snapshotNodeIndex = 0; snapshotNodeIndex < 9; snapshotNodeIndex++) {
         chain.tickStartPositions[snapshotNodeIndex].set(chain.positions[snapshotNodeIndex]);
      }

      float gravity = localPlayer ? 0.0F : REMOTE_GRAVITY;
      float bendStrength = localPlayer ? LOCAL_BEND_STRENGTH : REMOTE_BEND_STRENGTH;

      for (int integrateNodeIndex = 1; integrateNodeIndex < 9; integrateNodeIndex++) {
         this.simulationScratch.set(chain.positions[integrateNodeIndex]).sub(chain.previousPositions[integrateNodeIndex]).mul(VERLET_DAMPING);
         chain.previousPositions[integrateNodeIndex].set(chain.positions[integrateNodeIndex]);
         chain.positions[integrateNodeIndex].add(this.simulationScratch);
         chain.positions[integrateNodeIndex].y -= gravity;
      }

      Level level = entity.level();

      for (int constraintIteration = 0; constraintIteration < 8; constraintIteration++) {
         chain.positions[0].set(this.anchor);
         chain.positions[1].set(this.anchor).fma(ANCHORED_SEGMENT_LENGTH, this.inertialDirection);
         if (localPlayer) {
            for (int alignmentNodeIndex = 2; alignmentNodeIndex < 9; alignmentNodeIndex++) {
               float longitudinalFraction = alignmentNodeIndex / ALIGNMENT_PROGRESS_DIVISOR;
               float alignmentGain = LOCAL_ALIGNMENT_GAIN * (1.0F - longitudinalFraction * LOCAL_ALIGNMENT_DECAY);
               this.targetScratch.set(this.anchor).fma(ALIGNMENT_SEGMENT_LENGTH * alignmentNodeIndex, this.inertialDirection);
               chain.positions[alignmentNodeIndex].lerp(this.targetScratch, alignmentGain);
            }
         }

         for (int segmentIndex = 0; segmentIndex < 8; segmentIndex++) {
            Vector3f segmentStart = chain.positions[segmentIndex];
            Vector3f segmentEnd = chain.positions[segmentIndex + 1];
            this.simulationScratch.set(segmentEnd).sub(segmentStart);
            float lengthSquared = this.simulationScratch.lengthSquared();
            if (!(lengthSquared < MIN_SEGMENT_LENGTH_SQUARED)) {
               float length = (float)Math.sqrt(lengthSquared);
               float correction = (length - CONSTRAINT_SEGMENT_LENGTH) / length;
               float startWeight = segmentIndex <= 1 ? 0.0F : START_CONSTRAINT_WEIGHT;
               float endWeight = segmentIndex <= 1 ? 1.0F : END_CONSTRAINT_WEIGHT;
               segmentStart.fma(correction * startWeight, this.simulationScratch);
               segmentEnd.fma(-correction * endWeight, this.simulationScratch);
            }
         }

         for (int bendNodeIndex = 1; bendNodeIndex < 8; bendNodeIndex++) {
            this.simulationScratch
               .set(chain.positions[bendNodeIndex - 1])
               .add(chain.positions[bendNodeIndex + 1])
               .mul(NEIGHBOR_AVERAGE_FACTOR);
            chain.positions[bendNodeIndex].lerp(this.simulationScratch, bendStrength * BEND_GAIN);
         }

         for (int collisionNodeIndex = 2; collisionNodeIndex < 9; collisionNodeIndex++) {
            float collisionRadius = collisionNodeIndex == 8 ? TIP_COLLISION_RADIUS : BODY_COLLISION_RADIUS;
            this.resolveWorldCollision(level, chain.positions[collisionNodeIndex], collisionRadius);
         }
      }

      return chain;
   }

   private void computeAnchor(LivingEntity entity, Vector3f output) {
      float yawRadians = (float)Math.toRadians(-entity.getYRot());
      output.set(0.0F, 0.0F, ANCHOR_FORWARD_OFFSET).rotateY(yawRadians);
      output.add(
         (float)entity.getX(),
         (float)(entity.getY() + entity.getBbHeight() * ANCHOR_HEIGHT_FRACTION + ANCHOR_Y_OFFSET),
         (float)entity.getZ()
      );
   }

   public ChatWireChainRenderer() {
      this.buffer = new ByteBufferBuilder(BUFFER_CAPACITY);
      this.nearbyPlayers = new ArrayList<>();
      this.anchor = new Vector3f();
      this.forward = new Vector3f();
      this.inertialDirection = new Vector3f();
      this.simulationScratch = new Vector3f();
      this.targetScratch = new Vector3f();
      this.entityVelocity = new Vector3f();
      this.acceleration = new Vector3f();
      this.offsetCorrection = new Vector3f();
      this.tangent = new Vector3f();
      this.ringRight = new Vector3f();
      this.ringUp = new Vector3f();
      this.referenceAxis = new Vector3f();
      this.mutableBlockPos = new BlockPos.MutableBlockPos();
   }

   private void computeInertialDirection(
      LivingEntity entity, sg.ChatWireChainRenderer.Chain chain, Vector3f forward, Vector3f output
   ) {
      Vec3 velocity = entity.getDeltaMovement();
      this.entityVelocity.set((float)velocity.x, (float)velocity.y, (float)velocity.z);
      this.acceleration.set(this.entityVelocity).sub(chain.previousEntityVelocity);
      chain.previousEntityVelocity.set(this.entityVelocity);
      this.targetScratch.set(-this.acceleration.x * ACCELERATION_X_GAIN, -this.acceleration.y * ACCELERATION_Y_GAIN, -this.acceleration.z * ACCELERATION_Z_GAIN);
      this.targetScratch.y = this.targetScratch.y - (float)Mth.clamp(-velocity.y * FALLING_OFFSET_GAIN, 0.0, MAX_FALLING_OFFSET);
      if (this.targetScratch.lengthSquared() > MAX_DESIRED_OFFSET_SQUARED) {
         this.targetScratch.normalize().mul(MAX_DESIRED_OFFSET);
      }

      this.offsetCorrection.set(this.targetScratch).sub(chain.inertialOffset).mul(OFFSET_SPRING_GAIN);
      chain.offsetVelocity.add(this.offsetCorrection).mul(OFFSET_VELOCITY_DAMPING);
      chain.inertialOffset.add(chain.offsetVelocity);
      if (chain.inertialOffset.lengthSquared() > MAX_ACTUAL_OFFSET_SQUARED) {
         chain.inertialOffset.normalize().mul(MAX_ACTUAL_OFFSET);
      }

      output.set(forward).add(chain.inertialOffset);
      if (output.lengthSquared() < MIN_DIRECTION_SQUARED) {
         output.set(forward);
      } else {
         output.normalize();
      }
   }

   private void drawChain(VertexConsumer vertices, Matrix4f matrix, sg.ChatWireChainRenderer.Chain chain) {
      for (int nodeIndex = 0; nodeIndex < 9; nodeIndex++) {
         if (nodeIndex < 8) {
            this.tangent
               .set(chain.renderPositions[nodeIndex + 1])
               .sub(chain.renderPositions[nodeIndex]);
         } else {
            this.tangent
               .set(chain.renderPositions[nodeIndex])
               .sub(chain.renderPositions[nodeIndex - 1]);
         }

         if (this.tangent.lengthSquared() < MIN_TANGENT_SQUARED) {
            this.tangent.set(0.0F, 0.0F, 1.0F);
         }

         this.tangent.normalize();
         this.referenceAxis.set(Math.abs(this.tangent.y) > REFERENCE_AXIS_THRESHOLD ? WORLD_RIGHT : WORLD_UP);
         this.ringRight.set(this.referenceAxis).cross(this.tangent).normalize();
         this.ringUp.set(this.tangent).cross(this.ringRight).normalize();
         float longitudinalFraction = nodeIndex / RING_PROGRESS_DIVISOR;
         float radius = Mth.lerp(longitudinalFraction, START_RING_RADIUS, END_RING_RADIUS);
         Vector3f[] ring = chain.rings[nodeIndex];
         Vector3f center = chain.renderPositions[nodeIndex];

         for (int ringVertexIndex = 0; ringVertexIndex < 16; ringVertexIndex++) {
            ring[ringVertexIndex]
               .set(center)
               .fma(ringCosines[ringVertexIndex] * radius, this.ringRight)
               .fma(ringSines[ringVertexIndex] * radius, this.ringUp);
         }
      }

      for (int emittedNodeIndex = 0; emittedNodeIndex < 9; emittedNodeIndex++) {
         Vector3f[] currentRing = chain.rings[emittedNodeIndex];
         Vector3f[] nextRing = emittedNodeIndex < 8
            ? chain.rings[emittedNodeIndex + 1]
            : null;

         for (int segmentIndex = 0; segmentIndex < 16; segmentIndex++) {
            Vector3f start = currentRing[segmentIndex];
            Vector3f end = currentRing[segmentIndex + 1 & 15];
            this.line(vertices, matrix, start, end, 255, 105, 180, 255);
            if (nextRing != null && (segmentIndex & 3) == 0) {
               this.line(
                  vertices,
                  matrix,
                  start,
                  nextRing[segmentIndex],
                  255,
                  105,
                  180,
                  255
               );
            }
         }
      }

      this.drawWireSphere(
         vertices,
         matrix,
         chain.renderPositions[8],
         TIP_SPHERE_RADIUS,
         8,
         12,
         tipSpherePolarCosines8,
         tipSpherePolarSines8,
         baseSphereAzimuthCosines12,
         baseSphereAzimuthSines12,
         255,
         0,
         0,
         255
      );
   }

   private void resolveWorldCollision(Level level, Vector3f point, float radius) {
      float minX = point.x - radius;
      float maxX = point.x + radius;
      float minY = point.y - radius;
      float maxY = point.y + radius;
      float minZ = point.z - radius;
      float maxZ = point.z + radius;
      int minBlockX = Mth.floor(minX);
      int maxBlockX = Mth.floor(maxX);
      int minBlockY = Mth.floor(minY);
      int maxBlockY = Mth.floor(maxY);
      int minBlockZ = Mth.floor(minZ);
      int maxBlockZ = Mth.floor(maxZ);

      for (int blockX = minBlockX;
         blockX <= maxBlockX;
         blockX++
      ) {
         for (int blockY = minBlockY;
            blockY <= maxBlockY;
            blockY++
         ) {
            for (int blockZ = minBlockZ;
               blockZ <= maxBlockZ;
               blockZ++
            ) {
               this.mutableBlockPos.set(blockX, blockY, blockZ);
               VoxelShape shape = level.getBlockState(this.mutableBlockPos)
                  .getCollisionShape(level, this.mutableBlockPos);
               if (!shape.isEmpty()) {
                  double shapeMinX = shape.min(Direction.Axis.X) + blockX;
                  double shapeMaxX = shape.max(Direction.Axis.X) + blockX;
                  double shapeMinY = shape.min(Direction.Axis.Y) + blockY;
                  double shapeMaxY = shape.max(Direction.Axis.Y) + blockY;
                  double shapeMinZ = shape.min(Direction.Axis.Z) + blockZ;
                  double shapeMaxZ = shape.max(Direction.Axis.Z) + blockZ;
                  if (!(shapeMaxX <= minX)
                     && !(shapeMinX >= maxX)
                     && !(shapeMaxY <= minY)
                     && !(shapeMinY >= maxY)
                     && !(shapeMaxZ <= minZ)
                     && !(shapeMinZ >= maxZ)) {
                     List<AABB> boxes = shape.toAabbs();
                     int boxIndex = 0;

                     for (int boxCount = boxes.size();
                        boxIndex < boxCount;
                        boxIndex++
                     ) {
                        AABB box = boxes.get(boxIndex);
                        double boxMinX = box.minX + blockX;
                        double boxMaxX = box.maxX + blockX;
                        double boxMinY = box.minY + blockY;
                        double boxMaxY = box.maxY + blockY;
                        double boxMinZ = box.minZ + blockZ;
                        double boxMaxZ = box.maxZ + blockZ;
                        if (!(boxMaxX <= minX)
                           && !(boxMinX >= maxX)
                           && !(boxMaxY <= minY)
                           && !(boxMinY >= maxY)
                           && !(boxMaxZ <= minZ)
                           && !(boxMinZ >= maxZ)) {
                           this.resolveBoxCollision(
                              point,
                              boxMinX,
                              boxMinY,
                              boxMinZ,
                              boxMaxX,
                              boxMaxY,
                              boxMaxZ,
                              radius
                           );
                           minX = point.x - radius;
                           maxX = point.x + radius;
                           minY = point.y - radius;
                           maxY = point.y + radius;
                           minZ = point.z - radius;
                           maxZ = point.z + radius;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void computeForward(LivingEntity entity, Vector3f output) {
      float yawRadians = (float)Math.toRadians(-entity.getYRot());
      output.set(0.0F, 0.0F, 1.0F).rotateY(yawRadians);
   }

   private void line(
      VertexConsumer vertices,
      Matrix4f matrix,
      Vector3f start,
      Vector3f end,
      int red,
      int green,
      int blue,
      int alpha
   ) {
      vertices.addVertex(matrix, start.x, start.y, start.z)
         .setColor(red, green, blue, alpha);
      vertices.addVertex(matrix, end.x, end.y, end.z)
         .setColor(red, green, blue, alpha);
   }

   private static class Chain {
      final Vector3f[] positions = new Vector3f[9];
      final Vector3f[] previousPositions = new Vector3f[9];
      final Vector3f[] renderPositions = new Vector3f[9];
      final Vector3f[] tickStartPositions = new Vector3f[9];
      final Vector3f[][] rings = new Vector3f[9][16];
      final Vector3f inertialOffset = new Vector3f();
      final Vector3f offsetVelocity = new Vector3f();
      final Vector3f previousEntityVelocity = new Vector3f();
      boolean initialized;
      long lastUpdatedTick;
      private static final long UNINITIALIZED_TICK = Long.MIN_VALUE;

      Chain() {
         this.lastUpdatedTick = UNINITIALIZED_TICK;

         for (int nodeIndex = 0; nodeIndex < 9; nodeIndex++) {
            this.positions[nodeIndex] = new Vector3f();
            this.previousPositions[nodeIndex] = new Vector3f();
            this.renderPositions[nodeIndex] = new Vector3f();
            this.tickStartPositions[nodeIndex] = new Vector3f();

            for (int ringVertexIndex = 0; ringVertexIndex < 16; ringVertexIndex++) {
               this.rings[nodeIndex][ringVertexIndex] = new Vector3f();
            }
         }
      }
   }
}
