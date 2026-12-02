package sg;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class SkinTrailWorldRenderer {
   private static final sg.SkinTrailParticleSystem.Pose pose = new sg.SkinTrailParticleSystem.Pose();
   private static final float[] capturedPartMatrices = new float[64];
   private static final boolean[] capturedLayerVisibility = new boolean[4];
   private static final Matrix4f rootMatrix = new Matrix4f();
   private static final Matrix4f partMatrix = new Matrix4f();
   private static final Quaternionf rotation = new Quaternionf();
   private static final sg.SkinTrailWorldRenderer.Quads quadSink = new sg.SkinTrailWorldRenderer.Quads();
   private static final sg.SkinTrailParticleSystem.World worldRaycast = sg.SkinTrailWorldRenderer::clipFraction;
   private static boolean enabled;
   private static boolean hasCapturedPose;
   private static long lastFrameNanos;
   private static double simulationSeconds;
   private static Level lastLevel;
   private static final float MODEL_X_UNITS = 16.0F;
   private static final float MODEL_Y_UNITS = 16.0F;
   private static final float MODEL_Z_UNITS = 16.0F;
   private static final float NANOS_PER_SECOND = 1.0E9F;
   private static final float MAX_FRAME_DELTA = 0.1F;
   private static final float CROUCH_VERTICAL_OFFSET = -2.0F;
   private static final float CROUCH_OFFSET_MODEL_UNITS = 16.0F;
   private static final float BODY_YAW_OFFSET = 180.0F;
   private static final float BODY_YAW_RADIANS = (float) (Math.PI / 180.0);
   private static final float MODEL_X_FLIP = -1.0F;
   private static final float MODEL_Y_FLIP = -1.0F;
   private static final float PLAYER_MODEL_SCALE = 0.9375F;
   private static final float MODEL_VERTICAL_OFFSET = -1.501F;
   private static final float WALK_FREQUENCY = 0.6662F;
   private static final float WALK_LEG_AMPLITUDE = 1.4F;
   private static final float CROUCH_LEG_Z = 4.0F;
   private static final float CROUCH_HEAD_Y = 4.2F;
   private static final float HEAD_PITCH_RADIANS = (float) (Math.PI / 180.0);
   private static final float HEAD_YAW_RADIANS = (float) (Math.PI / 180.0);
   private static final float CROUCH_BODY_Y = 3.2F;
   private static final float CROUCH_BODY_PITCH = 0.5F;
   private static final float RIGHT_LEG_X = -1.9F;
   private static final float RIGHT_LEG_Y = 12.0F;
   private static final float RIGHT_LEG_YAW = 0.005F;
   private static final float RIGHT_LEG_ROLL = 0.005F;
   private static final float LEFT_LEG_X = 1.9F;
   private static final float LEFT_LEG_Y = 12.0F;
   private static final float LEFT_LEG_YAW = -0.005F;
   private static final float LEFT_LEG_ROLL = -0.005F;
   private static final float POSE_X_UNITS = 16.0F;
   private static final float POSE_Y_UNITS = 16.0F;
   private static final float POSE_Z_UNITS = 16.0F;
   private static final double MIN_RAY_LENGTH = 1.0E-9;

   private static void buildFallbackPose(
      LocalPlayer player,
      Vec3 position,
      Vec3 cameraPosition,
      float partialTick,
      sg.SkinTrailParticleSystem.Pose pose
   ) {
      boolean crouching = player.isCrouching();
      float playerScale = player.getScale();
      float bodyYaw = Mth.rotLerp(partialTick, player.yBodyRotO, player.yBodyRot);
      float headYaw = Mth.rotLerp(partialTick, player.yHeadRotO, player.yHeadRot);
      float headPitch = player.getViewXRot(partialTick);
      rootMatrix.translation(
            (float)(position.x - cameraPosition.x),
            (float)(position.y - cameraPosition.y) + (crouching ? playerScale * CROUCH_VERTICAL_OFFSET / CROUCH_OFFSET_MODEL_UNITS : 0.0F),
            (float)(position.z - cameraPosition.z)
         )
         .scale(playerScale)
         .rotateY((BODY_YAW_OFFSET - bodyYaw) * BODY_YAW_RADIANS)
         .scale(MODEL_X_FLIP, MODEL_Y_FLIP, 1.0F)
         .scale(PLAYER_MODEL_SCALE)
         .translate(0.0F, MODEL_VERTICAL_OFFSET, 0.0F);
      float walkPosition = player.walkAnimation.position(partialTick);
      float walkSpeed = Math.min(1.0F, player.walkAnimation.speed(partialTick));
      float legSwing = Mth.cos(walkPosition * WALK_FREQUENCY) * WALK_LEG_AMPLITUDE * walkSpeed;
      float legZ = crouching ? CROUCH_LEG_Z : 0.0F;
      writePartMatrix(
         pose,
         0,
         0.0F,
         crouching ? CROUCH_HEAD_Y : 0.0F,
         0.0F,
         headPitch * HEAD_PITCH_RADIANS,
         Mth.wrapDegrees(headYaw - bodyYaw) * HEAD_YAW_RADIANS,
         0.0F
      );
      writePartMatrix(pose, 1, 0.0F, crouching ? CROUCH_BODY_Y : 0.0F, 0.0F, crouching ? CROUCH_BODY_PITCH : 0.0F, 0.0F, 0.0F);
      writePartMatrix(pose, 2, RIGHT_LEG_X, RIGHT_LEG_Y, legZ, legSwing, RIGHT_LEG_YAW, RIGHT_LEG_ROLL);
      writePartMatrix(pose, 3, LEFT_LEG_X, LEFT_LEG_Y, legZ, -legSwing, LEFT_LEG_YAW, LEFT_LEG_ROLL);
      pose.layerVisible[0] = player.isModelPartShown(PlayerModelPart.HAT);
      pose.layerVisible[1] = player.isModelPartShown(PlayerModelPart.JACKET);
      pose.layerVisible[2] = player.isModelPartShown(PlayerModelPart.RIGHT_PANTS_LEG);
      pose.layerVisible[3] = player.isModelPartShown(PlayerModelPart.LEFT_PANTS_LEG);
   }

   private static double clipFraction(
      double startX,
      double startY,
      double startZ,
      double endX,
      double endY,
      double endZ,
      float[] normal
   ) {
      Level level = Minecraft.getInstance().level;
      if (level == null) {
         return Double.NaN;
      }

      Vec3 start = new Vec3(startX, startY, startZ);
      Vec3 end = new Vec3(endX, endY, endZ);
      BlockHitResult hit = level.clip(
         new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty())
      );
      if (hit.getType() == HitResult.Type.MISS) {
         return Double.NaN;
      }

      Direction direction = hit.getDirection();
      normal[0] = direction.getStepX();
      normal[1] = direction.getStepY();
      normal[2] = direction.getStepZ();
      double rayLength = start.distanceTo(end);
      return rayLength < MIN_RAY_LENGTH
         ? 0.0
         : Mth.clamp(start.distanceTo(hit.getLocation()) / rayLength, 0.0, 1.0);
   }

   private static void drawBuffer(BufferBuilder buffer, RenderType renderType) {
      MeshData mesh = buffer.build();
      if (mesh != null) {
         renderType.draw(mesh);
      }
   }

   private static void applySettings(sg.RenderEffectSettingsSnapshot settings) {
      sg.SkinTrailParticleSystem.piecesPerBlock = settings.clonePieceDensity;
      sg.SkinTrailParticleSystem.idlePiecesPerSecond = settings.cloneIdlePieceDensity;
      sg.SkinTrailParticleSystem.sandSubdivision = settings.cloneSandSubdivision;
      sg.SkinTrailParticleSystem.piecePixelSize = settings.clonePieceSize;
      sg.SkinTrailParticleSystem.pieceFlightSeconds = settings.clonePieceFallSpeed;
      sg.SkinTrailParticleSystem.sandLifetimeSeconds = settings.cloneSandLifespanSeconds;
      sg.SkinTrailParticleSystem.pieceSpread = settings.clonePieceSpread;
      sg.SkinTrailParticleSystem.spawnPartMask = settings.clonePieceSpawnMask;
      sg.SkinTrailParticleSystem.useThemeSandColor = settings.cloneSandThemeColor;
      sg.SkinTrailParticleSystem.sandColor = settings.cloneSandColor;
   }

   public static void capturePlayerPose(PlayerRenderState state, PlayerModel model, PoseStack poseStack) {
      if (enabled) {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft.player != null
            && state.britvaId == minecraft.player.getId()
            && RenderSystem.getProjectionType() == ProjectionType.PERSPECTIVE) {
            rootMatrix.set(poseStack.last().pose());
            applyPartTransform(rootMatrix, model.root());
            capturePartMatrix(0, model.head);
            capturePartMatrix(1, model.body);
            capturePartMatrix(2, model.rightLeg);
            capturePartMatrix(3, model.leftLeg);
            capturedLayerVisibility[0] = model.hat.visible;
            capturedLayerVisibility[1] = model.jacket.visible;
            capturedLayerVisibility[2] = model.rightPants.visible;
            capturedLayerVisibility[3] = model.leftPants.visible;
            hasCapturedPose = true;
         }
      }
   }

   private SkinTrailWorldRenderer() {
   }

   private static sg.SkinTrailParticleSystem.Skin skinPixels(LocalPlayer player) {
      return sg.TexturePixelCache.getPixels(player.getSkin().texture());
   }

   private static sg.SkinTrailParticleSystem.Pose playerPose(LocalPlayer player, Vec3 cameraPosition, float partialTick) {
      sg.SkinTrailParticleSystem.Pose currentPose = pose;
      Vec3 position = player.getPosition(partialTick);
      currentPose.cameraX = cameraPosition.x;
      currentPose.cameraY = cameraPosition.y;
      currentPose.cameraZ = cameraPosition.z;
      currentPose.playerX = position.x;
      currentPose.playerY = position.y;
      currentPose.playerZ = position.z;
      if (hasCapturedPose) {
         System.arraycopy(capturedPartMatrices, 0, currentPose.partMatrices, 0, capturedPartMatrices.length);
         System.arraycopy(capturedLayerVisibility, 0, currentPose.layerVisible, 0, capturedLayerVisibility.length);
      } else {
         buildFallbackPose(player, position, cameraPosition, partialTick, currentPose);
      }

      currentPose.valid = true;
      return currentPose;
   }

   public static void reset() {
      sg.SkinTrailParticleSystem.reset();
      lastLevel = null;
      lastFrameNanos = 0L;
      simulationSeconds = 0.0;
   }

   private static void capturePartMatrix(int partIndex, ModelPart part) {
      partMatrix.set(rootMatrix);
      applyPartTransform(partMatrix, part);
      partMatrix.get(capturedPartMatrices, partIndex * 16);
   }

   private static void writePartMatrix(
      sg.SkinTrailParticleSystem.Pose pose,
      int partIndex,
      float x,
      float y,
      float z,
      float pitch,
      float yaw,
      float roll
   ) {
      partMatrix.set(rootMatrix).translate(x / POSE_X_UNITS, y / POSE_Y_UNITS, z / POSE_Z_UNITS);
      if (pitch != 0.0F || yaw != 0.0F || roll != 0.0F) {
         partMatrix.rotate(rotation.rotationZYX(roll, yaw, pitch));
      }

      partMatrix.get(pose.partMatrices, partIndex * 16);
   }

   private static void applyPartTransform(Matrix4f matrix, ModelPart part) {
      matrix.translate(part.x / MODEL_X_UNITS, part.y / MODEL_Y_UNITS, part.z / MODEL_Z_UNITS);
      if (part.xRot != 0.0F || part.yRot != 0.0F || part.zRot != 0.0F) {
         matrix.rotate(rotation.rotationZYX(part.zRot, part.yRot, part.xRot));
      }

      if (part.xScale != 1.0F || part.yScale != 1.0F || part.zScale != 1.0F) {
         matrix.scale(part.xScale, part.yScale, part.zScale);
      }
   }

   public static void render(Camera camera, float partialTick) {
      sg.RenderEffectSettingsSnapshot settings = sg.RenderEffectSettingsSnapshot.refreshAndGet();
      Minecraft minecraft = Minecraft.getInstance();
      LocalPlayer player = minecraft.player;
      boolean active = settings.clonePiecesEnabled
         && minecraft.level != null
         && player != null
         && !sg.MenuWorldManager.isMenuWorld(minecraft.level);
      enabled = active;
      if (!active) {
         if (lastLevel != null) {
            reset();
         }

         hasCapturedPose = false;
      } else {
         if (minecraft.level != lastLevel) {
            sg.SkinTrailParticleSystem.reset();
            lastLevel = minecraft.level;
         }

         long now = System.nanoTime();
         float deltaSeconds = lastFrameNanos == 0L ? 0.0F : Mth.clamp((float)(now - lastFrameNanos) / NANOS_PER_SECOND, 0.0F, MAX_FRAME_DELTA);
         lastFrameNanos = now;
         if (minecraft.isPaused()) {
            deltaSeconds = 0.0F;
         }

         simulationSeconds += deltaSeconds;
         applySettings(settings);
         Vec3 cameraPosition = camera.getPosition();
         boolean firstPerson = minecraft.options.getCameraType().isFirstPerson();
         boolean spawnAllowed = deltaSeconds > 0.0F
            && !player.isSpectator()
            && !player.isInvisible()
            && (!firstPerson || settings.clonePiecesFirstPerson);
         sg.SkinTrailParticleSystem.Pose pose = playerPose(player, cameraPosition, partialTick);
         int light = minecraft.getEntityRenderDispatcher()
            .getPackedLightCoords(player, partialTick);
         sg.SkinTrailParticleSystem.update(
            simulationSeconds,
            deltaSeconds,
            pose,
            skinPixels(player),
            worldRaycast,
            light,
            spawnAllowed
         );
         hasCapturedPose = false;
         if (sg.SkinTrailParticleSystem.getPieceCount() != 0) {
            Vector3f look = camera.getLookVector();
            Vector3f left = camera.getLeftVector();
            Vector3f up = camera.getUpVector();
            BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR_LIGHTMAP);
            quadSink.buffer = buffer;
            sg.SkinTrailParticleSystem.renderFlyingPieces(
               cameraPosition.x,
               cameraPosition.y,
               cameraPosition.z,
               look.x(),
               look.y(),
               look.z(),
               quadSink
            );
            drawBuffer(buffer, RenderType.britvaSkinPieces());
            buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR_LIGHTMAP);
            quadSink.buffer = buffer;
            sg.SkinTrailParticleSystem.renderSand(
               cameraPosition.x,
               cameraPosition.y,
               cameraPosition.z,
               look.x(),
               look.y(),
               look.z(),
               -left.x(),
               -left.y(),
               -left.z(),
               up.x(),
               up.y(),
               up.z(),
               quadSink
            );
            drawBuffer(buffer, RenderType.britvaSkinDust());
            quadSink.buffer = null;
         }
      }
   }

   private static final class Quads implements sg.SkinTrailParticleSystem.Sink {
      BufferBuilder buffer;

      @Override
      public void quad(
         float centerX,
         float centerY,
         float centerZ,
         float halfAxisX,
         float halfAxisY,
         float halfAxisZ,
         float halfSideX,
         float halfSideY,
         float halfSideZ,
         int color,
         int light
      ) {
         BufferBuilder buffer = this.buffer;
         buffer.addVertex(
               centerX - halfAxisX - halfSideX,
               centerY - halfAxisY - halfSideY,
               centerZ - halfAxisZ - halfSideZ
            )
            .setColor(color)
            .setLight(light);
         buffer.addVertex(
               centerX - halfAxisX + halfSideX,
               centerY - halfAxisY + halfSideY,
               centerZ - halfAxisZ + halfSideZ
            )
            .setColor(color)
            .setLight(light);
         buffer.addVertex(
               centerX + halfAxisX + halfSideX,
               centerY + halfAxisY + halfSideY,
               centerZ + halfAxisZ + halfSideZ
            )
            .setColor(color)
            .setLight(light);
         buffer.addVertex(
               centerX + halfAxisX - halfSideX,
               centerY + halfAxisY - halfSideY,
               centerZ + halfAxisZ - halfSideZ
            )
            .setColor(color)
            .setLight(light);
      }
   }
}
