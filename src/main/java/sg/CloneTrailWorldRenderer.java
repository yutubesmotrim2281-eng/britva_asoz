package sg;

import com.mojang.blaze3d.buffers.BufferUsage;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import javax.annotation.Nullable;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.CompiledShaderProgram;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class CloneTrailWorldRenderer {
   private static final float ас = 0.8F;
   private static final float ау = 1.8F;
   private static final float а3 = 0.09F;
   private static long lastFrameNanos;
   private static Level level;
   @Nullable
   private static com.mojang.blaze3d.pipeline.TextureTarget sceneCopyTarget;
   @Nullable
   private static VertexBuffer shatterVertexBuffer;
   @Nullable
   private static VertexBuffer silhouetteVertexBuffer;
   private static final PoseStack capturePoseStack = new PoseStack();
   private static final float NANOS_PER_SECOND = 1.0E9F;
   private static final float MAX_FRAME_SECONDS = 0.1F;
   private static final float PLAYER_BODY_YAW_OFFSET = 180.0F;
   private static final float PLAYER_MIRROR_X = -1.0F;
   private static final float PLAYER_MIRROR_Y = -1.0F;
   private static final float PLAYER_SCALE_X = 0.9375F;
   private static final float PLAYER_SCALE_Y = 0.9375F;
   private static final float PLAYER_SCALE_Z = 0.9375F;
   private static final float PLAYER_Y_OFFSET = -1.501F;
   private static final int SILHOUETTE_BLEND_MAX = 32776;
   private static final int RESTORE_BLEND_ADD = 32774;
   private static final float SHATTER_DEPTH_ALPHA_THRESHOLD = 0.5F;
   private static final int READ_FRAMEBUFFER_TARGET = 36008;
   private static final int DRAW_FRAMEBUFFER_TARGET = 36009;
   private static final int FRAMEBUFFER_TARGET = 36160;
   private static final float MIN_SILHOUETTE_LIFETIME = 0.05F;
   private static final double SILHOUETTE_FADE_EXPONENT = 1.3F;
   private static final float SILHOUETTE_ALPHA = 0.6F;
   private static final float MIN_SILHOUETTE_ALPHA = 0.004F;
   private static final float MIN_SHATTER_DELAY = 0.02F;
   private static final float SHATTER_FADE_IN_SECONDS = 0.09F;
   private static final float MIN_SHATTER_MESH_ALPHA = 0.004F;
   private static final float MESH_ALPHA_CHANNEL_MAX = 255.0F;
   private static final float MESH_ALPHA_ROUNDING = 0.5F;
   private static final int MESH_WHITE_RGB = 16777215;
   private static final float SHARD_HEIGHT_DELAY_SCALE = 0.1F;
   private static final float SHARD_RANDOM_DELAY_SCALE = 0.05F;
   private static final float SHARD_MAX_AGE = 0.62F;
   private static final float MIN_RADIAL_LENGTH = 1.0E-4F;
   private static final float SHARD_MIN_RADIAL_SPEED = 0.7F;
   private static final float SHARD_RADIAL_SPEED_RANGE = 0.8F;
   private static final float SHARD_MIN_FORWARD_SPEED = 0.4F;
   private static final float SHARD_FORWARD_SPEED_RANGE = 0.4F;
   private static final float SHARD_MIN_UPWARD_SPEED = 0.35F;
   private static final float SHARD_UPWARD_SPEED_RANGE = 0.8F;
   private static final float SHARD_GRAVITY = 2.6F;
   private static final float SHARD_FULL_TURN = (float) (Math.PI * 2);
   private static final float SHARD_MIN_SPIN = 7.0F;
   private static final float SHARD_SPIN_RANGE = 8.0F;
   private static final float SHARD_SHRINK_AMOUNT = 0.4F;
   private static final float SHARD_SHRINK_DURATION = 0.6F;
   private static final float SHARD_FADE_START = 0.25F;
   private static final float SHARD_FADE_END = 0.62F;
   private static final float MIN_SHARD_ALPHA = 0.004F;
   private static final float SHARD_ALPHA_CHANNEL_MAX = 255.0F;
   private static final float SHARD_ALPHA_ROUNDING = 0.5F;
   private static final int SHARD_WHITE_RGB = 16777215;
   private static final double FADE_PLAYER_CENTER_Y = 0.9F;
   private static final float FADE_NEAR_DISTANCE = 0.8F;
   private static final float FADE_FAR_DISTANCE = 1.8F;
   private static final float SMOOTHSTEP_CUBIC_GAIN = 3.0F;

   private static float smoothstep(float edge0, float edge1, float value) {
      float fraction = Mth.clamp(
         (value - edge0) / (edge1 - edge0), 0.0F, 1.0F
      );
      return fraction * fraction * (SMOOTHSTEP_CUBIC_GAIN - 2.0F * fraction);
   }

   @Nullable
   static ResourceLocation emitSilhouetteTrails(BufferBuilder buffer, Vec3 camera) {
      double now = sg.CloneTrailMeshCapture.simulationTime;
      float lifetime = Math.max(MIN_SILHOUETTE_LIFETIME, sg.CloneTrailMeshCapture.silhouetteLifetime);
      ResourceLocation texture = null;

      for (sg.CloneTrailMeshCapture.Mesh mesh : sg.CloneTrailMeshCapture.silhouetteMeshes) {
         float age = (float)(now - mesh.createdAt);
         if (!(age < 0.0F) && !(age > lifetime)) {
            float alpha = (float)Math.pow(1.0F - age / lifetime, SILHOUETTE_FADE_EXPONENT)
               * SILHOUETTE_ALPHA
               * distanceFade(mesh, camera);
            if (!(alpha <= MIN_SILHOUETTE_ALPHA)) {
               texture = mesh.skinTexture;
               emitCapturedMesh(buffer, mesh, camera, alpha);
            }
         }
      }

      return texture;
   }

   public static void reset() {
      sg.CloneTrailMeshCapture.reset();
      level = null;
      lastFrameNanos = 0L;
      sg.CloneTrailBloom.releaseTargets();
      if (sceneCopyTarget != null && RenderSystem.isOnRenderThread()) {
         sceneCopyTarget.destroyBuffers();
         sceneCopyTarget = null;
         Minecraft.getInstance().getMainRenderTarget().bindWrite(false);
      }
   }

   @Nullable
   static ResourceLocation emitShatterTrails(BufferBuilder buffer, Vec3 camera) {
      double now = sg.CloneTrailMeshCapture.simulationTime;
      float shatterDelay = Math.max(MIN_SHATTER_DELAY, sg.CloneTrailMeshCapture.shatterDelay);
      ResourceLocation texture = null;

      for (sg.CloneTrailMeshCapture.Mesh mesh : sg.CloneTrailMeshCapture.shatterMeshes) {
         float age = (float)(now - mesh.createdAt);
         if (!(age < 0.0F)) {
            float alpha = Math.min(1.0F, age / SHATTER_FADE_IN_SECONDS)
               * distanceFade(mesh, camera);
            if (!(alpha <= MIN_SHATTER_MESH_ALPHA)) {
               texture = mesh.skinTexture;
               if (age < shatterDelay) {
                  emitCapturedMesh(buffer, mesh, camera, alpha);
               } else {
                  emitShatteredMesh(
                     buffer,
                     mesh,
                     camera,
                     age - shatterDelay,
                     alpha
                  );
               }
            }
         }
      }

      return texture;
   }

   private static void renderShatterTrails(Vec3 camera, int color) {
      CompiledShaderProgram shader = sg.CloneShaders.getGlass(color, 0.0F);
      if (shader != null) {
         BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL);
         ResourceLocation texture = emitShatterTrails(buffer, camera);
         MeshData meshData = buffer.build();
         if (meshData != null && texture != null) {
            copyScene();
            if (shatterVertexBuffer == null) {
               shatterVertexBuffer = new VertexBuffer(BufferUsage.DYNAMIC_WRITE);
            }

            shatterVertexBuffer.bind();
            shatterVertexBuffer.upload(meshData);
            RenderSystem.setShaderTexture(0, sceneCopyTarget.getColorTextureId());
            RenderSystem.setShaderTexture(1, texture);
            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(515);
            RenderSystem.disableCull();
            RenderSystem.disableBlend();
            RenderSystem.colorMask(false, false, false, false);
            RenderSystem.depthMask(true);
            shatterVertexBuffer.drawWithShader(RenderSystem.getModelViewMatrix(), RenderSystem.getProjectionMatrix(), sg.CloneShaders.getGlass(color, SHATTER_DEPTH_ALPHA_THRESHOLD));
            RenderSystem.colorMask(true, true, true, true);
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.blendFuncSeparate(
               GlStateManager.SourceFactor.SRC_ALPHA,
               GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
               GlStateManager.SourceFactor.ONE,
               GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA
            );
            shatterVertexBuffer.drawWithShader(RenderSystem.getModelViewMatrix(), RenderSystem.getProjectionMatrix(), sg.CloneShaders.getGlass(color, 0.0F));
            RenderSystem.depthMask(true);
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.enableCull();
            VertexBuffer.unbind();
            RenderSystem.setShaderTexture(0, 0);
            RenderSystem.setShaderTexture(1, 0);
         } else {
            if (meshData != null) {
               meshData.close();
            }
         }
      }
   }

   private static void emitShatteredMesh(
      BufferBuilder buffer,
      sg.CloneTrailMeshCapture.Mesh mesh,
      Vec3 camera,
      float shatterAge,
      float meshAlpha
   ) {
      float offsetX = (float)(mesh.x - camera.x);
      float offsetY = (float)(mesh.y - camera.y);
      float offsetZ = (float)(mesh.z - camera.z);
      float[] pieces = mesh.fragments;

      for (int pieceIndex = 0; pieceIndex < mesh.fragmentCount; pieceIndex++) {
         int pieceOffset = pieceIndex * 20;
         float randomValue = pieces[pieceOffset + 18];
         float heightFraction = pieces[pieceOffset + 19];
         float centerX = pieces[pieceOffset];
         float centerY = pieces[pieceOffset + 1];
         float centerZ = pieces[pieceOffset + 2];
         float axisUX = pieces[pieceOffset + 3];
         float axisUY = pieces[pieceOffset + 4];
         float axisUZ = pieces[pieceOffset + 5];
         float axisVX = pieces[pieceOffset + 6];
         float axisVY = pieces[pieceOffset + 7];
         float axisVZ = pieces[pieceOffset + 8];
         float normalX = pieces[pieceOffset + 9];
         float normalY = pieces[pieceOffset + 10];
         float normalZ = pieces[pieceOffset + 11];
         float alpha = meshAlpha;
         float age = shatterAge
            - (SHARD_HEIGHT_DELAY_SCALE * (1.0F - heightFraction) + SHARD_RANDOM_DELAY_SCALE * randomValue);
         if (age > 0.0F) {
            if (age >= SHARD_MAX_AGE) {
               continue;
            }

            int seed = Float.floatToIntBits(randomValue);
            float radialX = centerX;
            float radialZ = centerZ;
            float radialLength = Mth.sqrt(
               radialX * radialX + radialZ * radialZ
            );
            if (radialLength < MIN_RADIAL_LENGTH) {
               radialX = mesh.facingX;
               radialZ = mesh.facingZ;
               radialLength = 1.0F;
            }

            float radialSpeed = (SHARD_MIN_RADIAL_SPEED + SHARD_RADIAL_SPEED_RANGE * sg.SkinTrailParticleSystem.hashUnit(seed, 1))
               / radialLength;
            float forwardSpeed = SHARD_MIN_FORWARD_SPEED + SHARD_FORWARD_SPEED_RANGE * sg.SkinTrailParticleSystem.hashUnit(seed, 2);
            float upwardSpeed = SHARD_MIN_UPWARD_SPEED + SHARD_UPWARD_SPEED_RANGE * sg.SkinTrailParticleSystem.hashUnit(seed, 3);
            centerX += (
                  radialX * radialSpeed + mesh.facingX * forwardSpeed
               )
               * age;
            centerY += upwardSpeed * age
               - SHARD_GRAVITY * age * age;
            centerZ += (
                  radialZ * radialSpeed + mesh.facingZ * forwardSpeed
               )
               * age;
            float rotationAxisY = sg.SkinTrailParticleSystem.hashUnit(seed, 11) * 2.0F - 1.0F;
            float rotationAzimuth = sg.SkinTrailParticleSystem.hashUnit(seed, 12) * SHARD_FULL_TURN;
            float rotationRadius = Mth.sqrt(Math.max(0.0F, 1.0F - rotationAxisY * rotationAxisY));
            float rotationAxisX = rotationRadius * Mth.cos(rotationAzimuth);
            float rotationAxisVertical = rotationAxisY;
            float rotationAxisZ = rotationRadius * Mth.sin(rotationAzimuth);
            float angle = (SHARD_MIN_SPIN + SHARD_SPIN_RANGE * sg.SkinTrailParticleSystem.hashUnit(seed, 4)) * age;
            float cosine = Mth.cos(angle);
            float sine = Mth.sin(angle);
            float shrink = 1.0F - SHARD_SHRINK_AMOUNT * smoothstep(0.0F, SHARD_SHRINK_DURATION, age);
            float projection = (
                  rotationAxisX * axisUX
                     + rotationAxisVertical * axisUY
                     + rotationAxisZ * axisUZ
               )
               * (1.0F - cosine);
            float rotatedUX = (
                  axisUX * cosine
                     + (rotationAxisVertical * axisUZ - rotationAxisZ * axisUY)
                        * sine
                     + rotationAxisX * projection
               )
               * shrink;
            float rotatedUY = (
                  axisUY * cosine
                     + (rotationAxisZ * axisUX - rotationAxisX * axisUZ)
                        * sine
                     + rotationAxisVertical * projection
               )
               * shrink;
            float rotatedUZ = (
                  axisUZ * cosine
                     + (rotationAxisX * axisUY - rotationAxisVertical * axisUX)
                        * sine
                     + rotationAxisZ * projection
               )
               * shrink;
            projection = (
                  rotationAxisX * axisVX
                     + rotationAxisVertical * axisVY
                     + rotationAxisZ * axisVZ
               )
               * (1.0F - cosine);
            float rotatedVX = (
                  axisVX * cosine
                     + (rotationAxisVertical * axisVZ - rotationAxisZ * axisVY)
                        * sine
                     + rotationAxisX * projection
               )
               * shrink;
            float rotatedVY = (
                  axisVY * cosine
                     + (rotationAxisZ * axisVX - rotationAxisX * axisVZ)
                        * sine
                     + rotationAxisVertical * projection
               )
               * shrink;
            float rotatedVZ = (
                  axisVZ * cosine
                     + (rotationAxisX * axisVY - rotationAxisVertical * axisVX)
                        * sine
                     + rotationAxisZ * projection
               )
               * shrink;
            projection = (
                  rotationAxisX * normalX
                     + rotationAxisVertical * normalY
                     + rotationAxisZ * normalZ
               )
               * (1.0F - cosine);
            float rotatedNormalX = normalX * cosine
               + (rotationAxisVertical * normalZ - rotationAxisZ * normalY)
                  * sine
               + rotationAxisX * projection;
            float rotatedNormalY = normalY * cosine
               + (rotationAxisZ * normalX - rotationAxisX * normalZ)
                  * sine
               + rotationAxisVertical * projection;
            float rotatedNormalZ = normalZ * cosine
               + (rotationAxisX * normalY - rotationAxisVertical * normalX)
                  * sine
               + rotationAxisZ * projection;
            axisUX = rotatedUX;
            axisUY = rotatedUY;
            axisUZ = rotatedUZ;
            axisVX = rotatedVX;
            axisVY = rotatedVY;
            axisVZ = rotatedVZ;
            normalX = rotatedNormalX;
            normalY = rotatedNormalY;
            normalZ = rotatedNormalZ;
            alpha *= 1.0F - smoothstep(SHARD_FADE_START, SHARD_FADE_END, age);
         }

         if (!(alpha <= MIN_SHARD_ALPHA)) {
            int color = Mth.clamp((int)(alpha * SHARD_ALPHA_CHANNEL_MAX + SHARD_ALPHA_ROUNDING), 0, 255) << 24 | SHARD_WHITE_RGB;
            float u0 = pieces[pieceOffset + 12];
            float v0 = pieces[pieceOffset + 13];
            float duU = pieces[pieceOffset + 14];
            float dvU = pieces[pieceOffset + 15];
            float duV = pieces[pieceOffset + 16];
            float dvV = pieces[pieceOffset + 17];
            float worldX = offsetX + centerX;
            float worldY = offsetY + centerY;
            float worldZ = offsetZ + centerZ;
            buffer.addVertex(
                  worldX - axisUX - axisVX,
                  worldY - axisUY - axisVY,
                  worldZ - axisUZ - axisVZ
               )
               .setUv(u0, v0)
               .setColor(color)
               .setNormal(normalX, normalY, normalZ);
            buffer.addVertex(
                  worldX + axisUX - axisVX,
                  worldY + axisUY - axisVY,
                  worldZ + axisUZ - axisVZ
               )
               .setUv(u0 + duU, v0 + dvU)
               .setColor(color)
               .setNormal(normalX, normalY, normalZ);
            buffer.addVertex(
                  worldX + axisUX + axisVX,
                  worldY + axisUY + axisVY,
                  worldZ + axisUZ + axisVZ
               )
               .setUv(
                  u0 + duU + duV,
                  v0 + dvU + dvV
               )
               .setColor(color)
               .setNormal(normalX, normalY, normalZ);
            buffer.addVertex(
                  worldX - axisUX + axisVX,
                  worldY - axisUY + axisVY,
                  worldZ - axisUZ + axisVZ
               )
               .setUv(u0 + duV, v0 + dvV)
               .setColor(color)
               .setNormal(normalX, normalY, normalZ);
         }
      }
   }

   private static void captureLocalPlayer(LocalPlayer player, float partialTick, Vec3 camera) {
      if (Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player) instanceof PlayerRenderer renderer) {
         PlayerRenderState renderState = renderer.createRenderState(player, partialTick);
         PlayerModel model = renderer.getModel();
         model.setupAnim(renderState);
         Vec3 renderOffset = renderer.getRenderOffset(renderState);
         PoseStack poseStack = capturePoseStack;
         poseStack.setIdentity();
         poseStack.translate(
            renderState.x - camera.x + renderOffset.x,
            renderState.y - camera.y + renderOffset.y,
            renderState.z - camera.z + renderOffset.z
         );
         poseStack.scale(renderState.scale, renderState.scale, renderState.scale);
         poseStack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(PLAYER_BODY_YAW_OFFSET - renderState.bodyRot));
         poseStack.scale(PLAYER_MIRROR_X, PLAYER_MIRROR_Y, 1.0F);
         poseStack.scale(PLAYER_SCALE_X, PLAYER_SCALE_Y, PLAYER_SCALE_Z);
         poseStack.translate(0.0F, PLAYER_Y_OFFSET, 0.0F);
         sg.CloneTrailMeshCapture.capture(renderState, model, poseStack, camera);
      }
   }

   private static void renderSilhouetteTrails(Vec3 camera, int color, float bloomStrength) {
      CompiledShaderProgram shader = sg.CloneShaders.getGlow();
      if (shader != null) {
         BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL);
         ResourceLocation texture = emitSilhouetteTrails(buffer, camera);
         MeshData meshData = buffer.build();
         if (meshData != null && texture != null) {
            if (silhouetteVertexBuffer == null) {
               silhouetteVertexBuffer = new VertexBuffer(BufferUsage.DYNAMIC_WRITE);
            }

            silhouetteVertexBuffer.bind();
            silhouetteVertexBuffer.upload(meshData);
            if (!sg.CloneTrailBloom.beginCapture()) {
               VertexBuffer.unbind();
            } else {
               RenderSystem.setShaderTexture(1, texture);
               RenderSystem.enableDepthTest();
               RenderSystem.depthFunc(515);
               RenderSystem.depthMask(false);
               RenderSystem.disableCull();
               RenderSystem.enableBlend();
               RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
               RenderSystem.blendEquation(SILHOUETTE_BLEND_MAX);
               silhouetteVertexBuffer.drawWithShader(RenderSystem.getModelViewMatrix(), RenderSystem.getProjectionMatrix(), shader);
               RenderSystem.blendEquation(RESTORE_BLEND_ADD);
               RenderSystem.enableCull();
               VertexBuffer.unbind();
               RenderSystem.setShaderTexture(1, 0);
               sg.CloneTrailBloom.composite(color, bloomStrength);
            }
         } else {
            if (meshData != null) {
               meshData.close();
            }
         }
      }
   }

   public static void render(Camera camera, float partialTick) {
      sg.RenderEffectSettingsSnapshot settings = sg.RenderEffectSettingsSnapshot.refreshAndGet();
      Minecraft minecraft = Minecraft.getInstance();
      LocalPlayer player = minecraft.player;
      boolean enabled = settings.cloneSilhouettesEnabled
         && minecraft.level != null
         && player != null
         && !sg.MenuWorldManager.isMenuWorld(minecraft.level);
      sg.CloneTrailMeshCapture.captureEnabled = enabled;
      if (!enabled) {
         if (level != null) {
            reset();
         }

         sg.CloneTrailMeshCapture.captureOccurred = false;
      } else {
         if (minecraft.level != level) {
            sg.CloneTrailMeshCapture.reset();
            level = minecraft.level;
         }

         long now = System.nanoTime();
         float deltaSeconds = lastFrameNanos == 0L ? 0.0F : Mth.clamp((float)(now - lastFrameNanos) / NANOS_PER_SECOND, 0.0F, MAX_FRAME_SECONDS);
         lastFrameNanos = now;
         if (minecraft.isPaused()) {
            deltaSeconds = 0.0F;
         }

         sg.CloneTrailMeshCapture.simulationTime += deltaSeconds;
         sg.CloneTrailMeshCapture.shatterClonesEnabled = settings.cloneGlassEnabled;
         sg.CloneTrailMeshCapture.silhouettesEnabled = true;
         sg.CloneTrailMeshCapture.cloneSpacing = settings.cloneSpacing;
         sg.CloneTrailMeshCapture.shatterDelay = settings.cloneBreakDelaySeconds;
         sg.CloneTrailMeshCapture.silhouetteSpacing = settings.silhouetteSpacing;
         sg.CloneTrailMeshCapture.silhouetteLifetime = settings.silhouetteFadeSeconds;
         Vec3 cameraPosition = camera.getPosition();
         boolean firstPerson = minecraft.options.getCameraType().isFirstPerson();
         if (!sg.CloneTrailMeshCapture.captureOccurred && deltaSeconds > 0.0F && (!firstPerson || settings.cloneFirstPerson)) {
            captureLocalPlayer(player, partialTick, cameraPosition);
         }

         sg.CloneTrailMeshCapture.captureOccurred = false;
         sg.CloneTrailMeshCapture.expireMeshes();
         int color = settings.silhouetteColor;
         if (!sg.CloneTrailMeshCapture.silhouetteMeshes.isEmpty()) {
            renderSilhouetteTrails(cameraPosition, color, settings.silhouetteGlowStrength);
         }

         if (!sg.CloneTrailMeshCapture.shatterMeshes.isEmpty()) {
            renderShatterTrails(cameraPosition, color);
         }
      }
   }

   private static void emitCapturedMesh(
      BufferBuilder buffer, sg.CloneTrailMeshCapture.Mesh mesh, Vec3 camera, float alpha
   ) {
      float offsetX = (float)(mesh.x - camera.x);
      float offsetY = (float)(mesh.y - camera.y);
      float offsetZ = (float)(mesh.z - camera.z);
      int color = Mth.clamp((int)(alpha * MESH_ALPHA_CHANNEL_MAX + MESH_ALPHA_ROUNDING), 0, 255) << 24 | MESH_WHITE_RGB;
      float[] positions = mesh.positions;
      float[] uvs = mesh.uvs;
      float[] normals = mesh.normals;

      for (int vertexIndex = 0; vertexIndex < mesh.vertexCount; vertexIndex++) {
         buffer.addVertex(
               offsetX + positions[vertexIndex * 3],
               offsetY + positions[vertexIndex * 3 + 1],
               offsetZ + positions[vertexIndex * 3 + 2]
            )
            .setUv(uvs[vertexIndex * 2], uvs[vertexIndex * 2 + 1])
            .setColor(color)
            .setNormal(
               normals[vertexIndex * 3],
               normals[vertexIndex * 3 + 1],
               normals[vertexIndex * 3 + 2]
            );
      }
   }

   private static void copyScene() {
      RenderTarget mainTarget = Minecraft.getInstance().getMainRenderTarget();
      int width = mainTarget.width;
      int height = mainTarget.height;
      if (sceneCopyTarget == null || sceneCopyTarget.width != width || sceneCopyTarget.height != height) {
         if (sceneCopyTarget != null) {
            sceneCopyTarget.destroyBuffers();
         }

         sceneCopyTarget = new com.mojang.blaze3d.pipeline.TextureTarget(width, height, false);
         sceneCopyTarget.setClearColor(0.0F, 0.0F, 0.0F, 1.0F);
      }

      GlStateManager._glBindFramebuffer(READ_FRAMEBUFFER_TARGET, mainTarget.frameBufferId);
      GlStateManager._glBindFramebuffer(DRAW_FRAMEBUFFER_TARGET, sceneCopyTarget.frameBufferId);
      GlStateManager._glBlitFrameBuffer(
         0, 0, width, height, 0, 0, width, height, 16384, 9728
      );
      GlStateManager._glBindFramebuffer(FRAMEBUFFER_TARGET, mainTarget.frameBufferId);
   }

   private CloneTrailWorldRenderer() {
   }

   private static float distanceFade(sg.CloneTrailMeshCapture.Mesh mesh, Vec3 camera) {
      double deltaX = mesh.x - camera.x;
      double deltaY = mesh.y + FADE_PLAYER_CENTER_Y - camera.y;
      double deltaZ = mesh.z - camera.z;
      float distance = (float)Math.sqrt(
         deltaX * deltaX
            + deltaY * deltaY
            + deltaZ * deltaZ
      );
      return smoothstep(FADE_NEAR_DISTANCE, FADE_FAR_DISTANCE, distance);
   }
}
