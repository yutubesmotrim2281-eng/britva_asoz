package sg;

import britva.client.module.impl.render.ChinaHat;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.Util;
import net.minecraft.client.CameraType;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.CommonListenerCookie;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.telemetry.TelemetryEventSender;
import net.minecraft.client.telemetry.WorldSessionTelemetryManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundLevelChunkPacketData;
import net.minecraft.server.ServerLinks;
import net.minecraft.stats.StatsCounter;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;

public final class MenuWorldManager {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int гl = 10;
   private static boolean chunkRebuildRequested;
   private static final int гВ = 12;
   private static final int г9 = 6;
   private static final long шя = 400L;
   private static final long шЭ = 5000L;
   private static final long шД = 8000L;
   private static final long ш弟 = 600L;
   private static final long шт = 6000000L;
   private static final long ш7 = 25000L;
   private static final long шщ = 3400L;
   private static final double нВ = 22.0;
   private static final float аФ = -89.9F;
   private static final long шЖ = 90L;
   private static final double н9 = 0.035;
   private static final float аш = 22.0F;
   private static final float аж = 110.0F;
   private static final float аI = 14.0F;
   private static final float аК = 30.0F;
   private static final double[] PREVIEW_SPAWN_DISTANCES = new double[]{
      sg.MenuWorldManager.PRIMARY_PREVIEW_SPAWN_DISTANCE, sg.MenuWorldManager.NEAR_PREVIEW_SPAWN_DISTANCE, sg.MenuWorldManager.FAR_PREVIEW_SPAWN_DISTANCE, sg.MenuWorldManager.CLOSE_PREVIEW_SPAWN_DISTANCE
   };
   private static final float[] PREVIEW_SPAWN_YAW_OFFSETS = new float[]{
      sg.MenuWorldManager.PRIMARY_PREVIEW_SPAWN_YAW_OFFSET, sg.MenuWorldManager.SMALL_PREVIEW_SPAWN_YAW_OFFSET, sg.MenuWorldManager.LARGE_PREVIEW_SPAWN_YAW_OFFSET, sg.MenuWorldManager.MIN_PREVIEW_SPAWN_YAW_OFFSET, sg.MenuWorldManager.MAX_PREVIEW_SPAWN_YAW_OFFSET
   };
   private static final float а4 = 20.0F;
   private static final float ац = 1.5F;
   private static final double нх = 1.8;
   private static final float аа = 1.0F;
   private static final float ао = 3.5F;
   private static final float ае = 3.4F;
   private static final long шЩ = 560L;
   private static final float аи = -14.0F;
   private static final double нЫ = 0.95;
   private static float accountPreviewBlend;
   private static final Matrix4f capturedModelView = new Matrix4f();
   private static final Matrix4f capturedProjection = new Matrix4f();
   private static boolean matricesCaptured;
   private static sg.MenuWorldSeason selectedSeason = sg.MenuWorldSeason.SUMMER;
   private static sg.MenuWorldTimeOfDay selectedTimeOfDay;
   private static long selectedTimeTicks = sg.MenuWorldManager.INITIAL_SELECTED_TIME_TICKS;
   private static boolean settingsLoaded;
   private static long previousPreviewFrameMillis;
   private static sg.MenuWorldManager.Session session;
   private static boolean contextBound;
   private static boolean renderedThisFrame;
   private static boolean introReleased = true;
   private static boolean introCoverRequested;
   private static boolean earlyIntroRelease;
   private static final float а6 = 0.55F;
   private static long loadingHoldStartedMillis = sg.MenuWorldManager.INITIAL_LOADING_HOLD_MILLIS;
   private static long nextDebugLogMillis;
   private static long debugLogUntilMillis;
   private static ClientLevel previousLevel;
   private static LocalPlayer previousPlayer;
   private static Entity previousCameraEntity;
   private static HitResult previousHitResult;
   private static Entity previousCrosshairEntity;
   private static boolean previousHideGui;
   private static CameraType previousCameraType = CameraType.FIRST_PERSON;
   private static final float аг = 1.0F;
   private static final float ал = 7.0F;
   private static final float аХ = 3.5F;
   private static final long UNSET_RELIGHT_MILLIS = -1L;
   private static final long INTRO_DEBUG_WINDOW_MILLIS = 3900L;
   private static final long DEBUG_LOG_PERIOD_MILLIS = 1000L;
   private static final long INITIAL_DEBUG_LOG_PERIOD_MILLIS = 400L;
   private static final String SKY_DEBUG_LOG_TEMPLATE = "britva sky: {}";
   private static final long CLOSED_LOADING_HOLD_MILLIS = -1L;
   private static final float INTRO_INITIAL_FOV = 110.0F;
   private static final float INTRO_FINAL_FOV = 22.0F;
   private static final long UNSET_CUSTOM_TIME_TICKS = -1L;
   private static final long DAY_LENGTH_TICKS = 24000L;
   private static final float HEAD_YAW_FREQUENCY = 0.045F;
   private static final float HEAD_YAW_AMPLITUDE = 7.0F;
   private static final float HEAD_PITCH_FREQUENCY = 0.031F;
   private static final float HEAD_PITCH_PHASE = 1.7F;
   private static final float HEAD_PITCH_AMPLITUDE = 3.5F;
   private static final float PREVIEW_RENDER_ALPHA_EPSILON = 0.001F;
   private static final float PREVIEW_SWAP_DURATION_FLOAT_MILLIS = 560.0F;
   private static final float SWAP_SMOOTHSTEP_COEFFICIENT = 3.0F;
   private static final float SWAP_SLICE_INITIAL_HEIGHT = 33.0F;
   private static final float SWAP_SLICE_HEIGHT_RANGE = 34.0F;
   private static final float ASSEMBLY_BEAM_ALPHA_GAIN = 8.0F;
   private static final float LABEL_RENDER_ALPHA_EPSILON = 0.004F;
   private static final float LABEL_REVEAL_LIFT = 0.35F;
   private static final double LABEL_HEIGHT_OFFSET = 0.55;
   private static final float LABEL_WORLD_SCALE = 0.025F;
   private static final float LABEL_MAX_ALPHA = 255.0F;
   private static final float LABEL_BACKGROUND_MAX_ALPHA = 64.0F;
   private static final float LABEL_SEE_THROUGH_MAX_ALPHA = 32.0F;
   private static final int LABEL_SEE_THROUGH_RGB = 16777215;
   private static final int LABEL_NORMAL_RGB = 16777215;
   private static final float INTRO_MENU_UNCOVER_PROGRESS = 0.55F;
   private static final long LOADING_OVERLAY_HOLD_LIMIT_MILLIS = 25000L;
   private static final float MENU_RENDER_DISTANCE_BLOCKS = 144.0F;
   private static final String SAVE_SEASON_KEY = "season";
   private static final String SAVE_TIME_KEY = "time";
   private static final String SAVE_TICKS_KEY = "ticks";
   private static final String SAVE_SETTINGS_FAILURE_MESSAGE = "Не удалось сохранить сцену меню";
   private static final String SETTINGS_DIRECTORY = "britva";
   private static final String SETTINGS_FILENAME = "menu.json";
   private static final String LOAD_SEASON_KEY = "season";
   private static final String LOAD_TIME_KEY = "time";
   private static final String CHECK_TICKS_KEY = "ticks";
   private static final String LOAD_TICKS_KEY = "ticks";
   private static final long MISSING_SETTINGS_TIME_TICKS = -1L;
   private static final String LOAD_SETTINGS_FAILURE_MESSAGE = "Сцена меню не прочиталась";
   private static final String WORLD_LOAD_FAILURE_MESSAGE = "Мир главного меню не загрузился, остаётся панорама";
   private static final long SLOW_WORLD_LOAD_THRESHOLD_MILLIS = 1000L;
   private static final String WORLD_LOAD_DURATION_LOG_TEMPLATE = "Мир меню собирался {} мс";
   private static final long UNSET_BOUND_WARMUP_MILLIS = -1L;
   private static final long UNSET_BOUND_INTRO_MILLIS = -1L;
   private static final long SHADER_LOAD_TIMEOUT_MILLIS = 8000L;
   private static final long SEASON_WARMUP_BUDGET_NANOS = 6000000L;
   private static final long WARMUP_MAX_WAIT_MILLIS = 5000L;
   private static final long WARMUP_MIN_WAIT_MILLIS = 400L;
   private static final long POST_REVEAL_RELIGHT_DELAY_MILLIS = 600L;
   private static final float CAMERA_MILLIS_PER_SECOND = 1000.0F;
   private static final float PREVIEW_BLEND_SMOOTHSTEP_COEFFICIENT = 3.0F;
   private static final float IDLE_CAMERA_YAW_AMPLITUDE = 14.0F;
   private static final float PREVIEW_CAMERA_YAW_AMPLITUDE = 1.5F;
   private static final float PREVIEW_CAMERA_PITCH_AMPLITUDE = 0.6F;
   private static final float CAMERA_YAW_FREQUENCY = 0.09F;
   private static final float CAMERA_MIN_SCENE_PITCH = -30.0F;
   private static final float CAMERA_MAX_SCENE_PITCH = 30.0F;
   private static final float CAMERA_PITCH_FREQUENCY = 0.06F;
   private static final float CAMERA_PITCH_PHASE = 1.3F;
   private static final double MIN_PREVIEW_LOOK_DISTANCE = 1.0E-4;
   private static final double PREVIEW_LOOK_HEIGHT = 0.95;
   private static final double CAMERA_DEGREES_PER_RADIAN = 180.0 / Math.PI;
   private static final float CAMERA_YAW_OFFSET = 90.0F;
   private static final float PREVIEW_CAMERA_YAW_BIAS = -14.0F;
   private static final float INTRO_RISE_FINAL_PITCH = -89.9F;
   private static final float PREVIEW_MILLIS_PER_SECOND = 1000.0F;
   private static final float MAX_PREVIEW_DELTA_SECONDS = 0.1F;
   private static final float ACCOUNT_PREVIEW_BLEND_SPEED = 3.4F;
   private static final float PREVIEW_HIDE_HAT_THRESHOLD = 0.2F;
   private static final float PREVIEW_SHOW_ALPHA_SPEED = 0.75F;
   private static final float PREVIEW_HIDE_ALPHA_SPEED = 1.6F;
   private static final float HAT_REVEAL_PREVIEW_ALPHA_THRESHOLD = 0.999F;
   private static final float HAT_HIDE_LABEL_ALPHA_THRESHOLD = 0.25F;
   private static final float HAT_REVEAL_SPEED = 2.54F;
   private static final float HAT_HIDE_SPEED = 3.72F;
   private static final float LABEL_REVEAL_HAT_PROGRESS_THRESHOLD = 0.7F;
   private static final float LABEL_SHOW_ALPHA_SPEED = 4.39F;
   private static final float LABEL_HIDE_ALPHA_SPEED = 5.75F;
   private static final double PLAYER_DEGREES_PER_RADIAN = 180.0 / Math.PI;
   private static final float PLAYER_YAW_OFFSET = 90.0F;
   private static final float INITIAL_PREVIEW_YAW_BIAS = 20.0F;
   private static final double SPAWN_BLOCK_CENTER_X = 0.5;
   private static final double SPAWN_BLOCK_CENTER_Z = 0.5;
   private static final double REQUIRED_PLAYER_HEADROOM = 1.8;
   private static final float ROTATION_MILLIS_PER_SECOND = 1000.0F;
   private static final float MAX_ROTATION_DELTA_SECONDS = 0.1F;
   private static final float ANGULAR_VELOCITY_BLEND = 0.5F;
   private static final float ANGULAR_VELOCITY_DAMPING = -3.5F;
   private static final double CAMERA_RISE_CLEARANCE = 0.4;
   private static final long DEBUG_LOG_DURATION_MILLIS = 30000L;
   private static final long MISSING_STATE_INTRO_MILLIS = -1L;
   private static final double MISSING_STATE_RISE_DISTANCE = -1.0;
   private static final String MISSING_AMBIENT_SEASON_LABEL = "-";
   private static final long MISSING_STATE_TIME_TICKS = -1L;
   private static final String MISSING_SCREEN_LABEL = "none";
   private static final String MISSING_OVERLAY_LABEL = "none";
   private static final String MISSING_MODEL_LIGHT_LABEL = "none";
   private static final long INTRO_DELAY_MILLIS = 90L;
   private static final long INTRO_DURATION_MILLIS = 3400L;
   private static final float INTRO_DURATION_FLOAT_MILLIS = 3400.0F;
   private static final float SMOOTHERSTEP_QUINTIC_COEFFICIENT = 6.0F;
   private static final float SMOOTHERSTEP_QUARTIC_COEFFICIENT = 15.0F;
   private static final float SMOOTHERSTEP_CUBIC_COEFFICIENT = 10.0F;
   private static final float INTRO_EASING_BLEND = 0.55F;
   private static final double ACCELERATION_DECAY_GAIN = 0.035;
   private static final double ACCELERATION_DECAY_SCALE = 0.035;
   private static final double ACCELERATION_NORMALIZATION_GAIN = 0.035;
   private static final double ACCELERATION_NORMALIZATION_EXPONENT = -28.57142857142857;
   private static final String SKIPPED_CHUNK_LOG_TEMPLATE = "Пропущен чанк мира меню {}";
   private static final String CHUNK_GENERATION_FAILURE_MESSAGE = "Чанки мира меню перестали генерироваться";
   private static final double PRIMARY_PREVIEW_SPAWN_DISTANCE = 4.4;
   private static final double NEAR_PREVIEW_SPAWN_DISTANCE = 3.8;
   private static final double FAR_PREVIEW_SPAWN_DISTANCE = 5.0;
   private static final double CLOSE_PREVIEW_SPAWN_DISTANCE = 3.2;
   private static final float PRIMARY_PREVIEW_SPAWN_YAW_OFFSET = 14.0F;
   private static final float SMALL_PREVIEW_SPAWN_YAW_OFFSET = 10.0F;
   private static final float LARGE_PREVIEW_SPAWN_YAW_OFFSET = 18.0F;
   private static final float MIN_PREVIEW_SPAWN_YAW_OFFSET = 6.0F;
   private static final float MAX_PREVIEW_SPAWN_YAW_OFFSET = 22.0F;
   private static final long INITIAL_SELECTED_TIME_TICKS = -1L;
   private static final long INITIAL_LOADING_HOLD_MILLIS = -1L;

   public static void selectTimeOfDay(sg.MenuWorldTimeOfDay timeOfDay) {
      selectedTimeOfDay = timeOfDay;
      selectedTimeTicks = UNSET_CUSTOM_TIME_TICKS;
      saveSettings();
      if (isSceneInteractive()) {
         session.simulation.startTimeLapse(timeOfDay);
      }
   }

   private static void applyChunk(
      Minecraft minecraft,
      sg.MenuWorldManager.Session currentSession,
      ClientLevel level,
      LevelLightEngine lightEngine,
      sg.MenuWorldManager.MenuChunk menuChunk
   ) {
      ChunkPos chunkPos = menuChunk.pos();
      ClientboundLevelChunkPacketData packetData = menuChunk.data();
      LevelChunk levelChunk = level.getChunkSource()
         .replaceWithPacketData(
            chunkPos.x,
            chunkPos.z,
            packetData.getReadBuffer(),
            packetData.getHeightmaps(),
            packetData.getBlockEntitiesTagsConsumer(chunkPos.x, chunkPos.z)
         );
      if (levelChunk != null) {
         if (menuChunk.light() != null) {
            for (sg.MenuWorldResourceLoader.LightSection lightSection : menuChunk.light()) {
               SectionPos sectionPos = SectionPos.of(chunkPos, lightSection.y());
               if (lightSection.sky() != null) {
                  lightEngine.queueSectionData(LightLayer.SKY, sectionPos, lightSection.sky());
               }

               if (lightSection.block() != null) {
                  lightEngine.queueSectionData(LightLayer.BLOCK, sectionPos, lightSection.block());
               }
            }
         }

         lightEngine.setLightEnabled(chunkPos, true);
         LevelChunkSection[] sections = levelChunk.getSections();

         for (int sectionIndex = 0; sectionIndex < sections.length; sectionIndex++) {
            lightEngine.updateSectionStatus(
               SectionPos.of(chunkPos, level.getSectionYFromSectionIndex(sectionIndex)),
               sections[sectionIndex].hasOnlyAir()
            );
         }

         minecraft.levelRenderer
            .setSectionRangeDirty(
               chunkPos.x - 1,
               level.getMinSectionY(),
               chunkPos.z - 1,
               chunkPos.x + 1,
               level.getMaxSectionY(),
               chunkPos.z + 1
            );
         minecraft.levelRenderer.onChunkReadyToRender(chunkPos);
         if (menuChunk.light() == null) {
            currentSession.pendingLighting.add(chunkPos);
         }
      }
   }

   public static boolean isRenderingMenuWorld() {
      return contextBound;
   }

   public static long timeTicks() {
      sg.MenuWorldManager.Session currentSession = session;
      return currentSession != null && currentSession.simulation != null
         ? (long)currentSession.simulation.timeTicks()
         : timeOfDay().ticks;
   }

   public static sg.MenuWorldTimeOfDay timeOfDay() {
      sg.MenuWorldManager.Session currentSession = session;
      if (currentSession != null && currentSession.simulation != null) {
         return currentSession.simulation.timeOfDay();
      } else {
         return selectedTimeOfDay != null ? selectedTimeOfDay : sg.MenuWorldTimeOfDay.DAY;
      }
   }

   private static byte enabledModelParts(Minecraft minecraft) {
      int enabledPartsMask = 0;

      for (PlayerModelPart modelPart : PlayerModelPart.values()) {
         if (minecraft.options.isModelPartEnabled(modelPart)) {
            enabledPartsMask |= modelPart.getMask();
         }
      }

      return (byte)enabledPartsMask;
   }

   public static void close() {
      restoreContext();
      ChinaHat.clearMenuHat();
      sg.ScrambledTextTransition.reset();
      renderedThisFrame = false;
      loadingHoldStartedMillis = CLOSED_LOADING_HOLD_MILLIS;
      introReleased = true;
      earlyIntroRelease = false;
      accountPreviewBlend = 0.0F;
      previousPreviewFrameMillis = 0L;
      if (session != null) {
         session.cancelled = true;
         session = null;
      }

      sg.MenuWorldTransitionRenderer.close();
      sg.ShaderPackManager.closePack();
   }

   public static int renderDistanceChunks(int requestedDistance) {
      Minecraft minecraft = Minecraft.getInstance();
      return minecraft != null && minecraft.levelRenderer != null && isMenuWorld(minecraft.levelRenderer.getLevel())
         ? 10
         : requestedDistance;
   }

   public static void releaseIntroEarly() {
      introReleased = true;
      earlyIntroRelease = true;
   }

   private static void startLoading(Minecraft minecraft) {
      loadSettings();
      sg.MenuWorldManager.Session newSession = new sg.MenuWorldManager.Session();
      newSession.loadStartedMillis = Util.getMillis();
      session = newSession;
      sg.MenuWorldRegistryCache.Loaded cachedRegistries = sg.MenuWorldRegistryCache.getIfLoaded();
      if (cachedRegistries != null) {
         createSessionWorld(newSession, cachedRegistries);
      } else {
         CompletableFuture.supplyAsync(sg.MenuWorldRegistryCache::load, Util.backgroundExecutor())
            .thenAcceptAsync(loadedRegistries -> createSessionWorld(newSession, loadedRegistries), minecraft)
            .whenComplete((completionResult, loadFailure) -> {
               if (loadFailure != null) {
                  minecraft.execute(() -> reportLoadFailure(newSession, loadFailure));
               }
            });
      }
   }

   private static float introAcceleration(float progress) {
      double acceleratedProgress = progress - ACCELERATION_DECAY_GAIN * (1.0 - Math.exp(-progress / ACCELERATION_DECAY_SCALE));
      double normalization = 1.0 - ACCELERATION_NORMALIZATION_GAIN * (1.0 - Math.exp(ACCELERATION_NORMALIZATION_EXPONENT));
      return (float)(acceleratedProgress / normalization);
   }

   private static Vec3 findPreviewSpawn(ClientLevel level, sg.MenuWorldSceneParameters scene) {
      int sceneBlockY = Mth.floor(scene.y());
      sg.MenuWorldSceneParameters.PlayerSpot playerSpot = scene.player();
      if (playerSpot != null) {
         double configuredStandingY = findStandingHeight(
            level, Mth.floor(playerSpot.x()), Mth.floor(playerSpot.z()), sceneBlockY
         );
         if (!Double.isNaN(configuredStandingY)) {
            return new Vec3(playerSpot.x(), configuredStandingY, playerSpot.z());
         }
      }

      for (double spawnDistance : PREVIEW_SPAWN_DISTANCES) {
         for (float yawOffset : PREVIEW_SPAWN_YAW_OFFSETS) {
            float yawRadians = (float)Math.toRadians(scene.yaw() + yawOffset);
            int candidateX = Mth.floor(scene.x() - Mth.sin(yawRadians) * spawnDistance);
            int candidateZ = Mth.floor(scene.z() + Mth.cos(yawRadians) * spawnDistance);
            double standingY = findStandingHeight(
               level, candidateX, candidateZ, sceneBlockY
            );
            if (!Double.isNaN(standingY)) {
               return new Vec3(candidateX + SPAWN_BLOCK_CENTER_X, standingY, candidateZ + SPAWN_BLOCK_CENTER_Z);
            }
         }
      }

      return null;
   }

   public static boolean shouldHoldLoadingOverlay() {
      sg.MenuWorldManager.Session currentSession = session;
      if (renderedThisFrame && currentSession != null && currentSession.isReady() && !currentSession.revealed) {
         long nowMillis = Util.getMillis();
         if (loadingHoldStartedMillis < 0L) {
            loadingHoldStartedMillis = nowMillis;
         }

         return nowMillis - loadingHoldStartedMillis < LOADING_OVERLAY_HOLD_LIMIT_MILLIS;
      } else {
         return false;
      }
   }

   public static void holdIntro() {
      introReleased = false;
      introCoverRequested = true;
   }

   public static void requestChunkRebuild() {
      chunkRebuildRequested = true;
   }

   public static void releaseIntro() {
      introReleased = true;
      earlyIntroRelease = false;
   }

   private static void rebuildChunksIfRequested(Minecraft minecraft, sg.MenuWorldManager.Session currentSession) {
      if (chunkRebuildRequested && minecraft.levelRenderer.getLevel() == currentSession.level) {
         chunkRebuildRequested = false;
         ClientLevel level = currentSession.level;
         ChunkPos centerChunk = currentSession.scene.center();

         for (int chunkX = centerChunk.x - 10;
            chunkX <= centerChunk.x + 10;
            chunkX++
         ) {
            for (int chunkZ = centerChunk.z - 10;
               chunkZ <= centerChunk.z + 10;
               chunkZ++
            ) {
               if (level.getChunkSource().hasChunk(chunkX, chunkZ)) {
                  minecraft.levelRenderer.onChunkReadyToRender(new ChunkPos(chunkX, chunkZ));
               }
            }
         }

         minecraft.levelRenderer
            .setSectionRangeDirty(
               centerChunk.x - 10,
               level.getMinSectionY(),
               centerChunk.z - 10,
               centerChunk.x + 10,
               level.getMaxSectionY(),
               centerChunk.z + 10
            );
      }
   }

   public static void enableDebugLogging() {
      debugLogUntilMillis = Util.getMillis() + DEBUG_LOG_DURATION_MILLIS;
   }

   public static void beginFrame(boolean updateAndRender) {
      Minecraft minecraft = Minecraft.getInstance();
      restoreContext();
      renderedThisFrame = false;
      if (canRenderMenuWorld(minecraft)) {
         if (session == null) {
            startLoading(minecraft);
         }

         sg.MenuWorldManager.Session currentSession = session;
         if (currentSession != null && currentSession.isReady()) {
            bindLevelRenderers(minecraft, currentSession);
            drainPendingChunks(minecraft, currentSession);
            rebuildChunksIfRequested(minecraft, currentSession);
            sg.ShaderPackManager.requestMenuWorldPack();
            if (sg.ShaderPackManager.finishLoading() && sg.ShaderPackManager.consumeNewPackLoaded()) {
               minecraft.levelRenderer.allChanged();
            }

            if (currentSession.relightAtMillis > 0L && Util.getMillis() >= currentSession.relightAtMillis) {
               currentSession.relightAtMillis = UNSET_RELIGHT_MILLIS;
               if (sg.MenuWorldTransitionRenderer.slowIntroEnabled) {
                  minecraft.levelRenderer.allChanged();
               } else {
                  minecraft.levelRenderer.britvaRelight();
               }
            }

            if (updateAndRender) {
               revealWhenReady(minecraft, currentSession);
               currentSession.simulation.update();
               updateAccountPreview(minecraft, currentSession);
               updatePreviewRotation(minecraft, currentSession);
               bindContext(minecraft, currentSession);
               renderedThisFrame = true;
            }
         }
      }

      long nowMillis = Util.getMillis();
      if (nowMillis >= nextDebugLogMillis
         && (
            nowMillis < debugLogUntilMillis
               || minecraft.getOverlay() != null
               || session != null && session.introStartedMillis > 0L && nowMillis - session.introStartedMillis < INTRO_DEBUG_WINDOW_MILLIS
         )) {
         nextDebugLogMillis = nowMillis + (nowMillis < debugLogUntilMillis ? DEBUG_LOG_PERIOD_MILLIS : INITIAL_DEBUG_LOG_PERIOD_MILLIS);
         LOGGER.info(SKY_DEBUG_LOG_TEMPLATE, describeState());
      }
   }

   private static void loadChunks(sg.MenuWorldManager.Session currentSession, ClientLevel level, sg.MenuWorldSceneParameters scene) {
      sg.MenuWorldResourceLoader regionLoader = currentSession.loadedFromRegionFiles ? new sg.MenuWorldResourceLoader() : null;

      try {
         for (ChunkPos chunkPos : orderedChunkPositions(scene.center())) {
            if (currentSession.cancelled) {
               return;
            }

            try {
               if (regionLoader != null) {
                  sg.MenuWorldResourceLoader.LoadedChunk loadedChunk = regionLoader.loadChunk(level, chunkPos);
                  if (loadedChunk != null) {
                     currentSession.pendingChunks
                        .add(
                           new sg.MenuWorldManager.MenuChunk(
                              chunkPos,
                              new ClientboundLevelChunkPacketData(loadedChunk.chunk()),
                              loadedChunk.light()
                           )
                        );
                  }
               } else {
                  LevelChunk generatedChunk = new LevelChunk(level, chunkPos);
                  sg.MenuWorldTerrainGenerator.generateChunk(generatedChunk);
                  currentSession.pendingChunks
                     .add(new sg.MenuWorldManager.MenuChunk(chunkPos, new ClientboundLevelChunkPacketData(generatedChunk), null));
               }
            } catch (Exception chunkFailure) {
               LOGGER.debug(SKIPPED_CHUNK_LOG_TEMPLATE, chunkPos, chunkFailure);
            }
         }
      } catch (RuntimeException generationFailure) {
         LOGGER.warn(CHUNK_GENERATION_FAILURE_MESSAGE, generationFailure);
      } finally {
         currentSession.chunksGenerated = true;
      }
   }

   private static Path settingsFile() {
      return Minecraft.getInstance().gameDirectory.toPath().resolve(SETTINGS_DIRECTORY).resolve(SETTINGS_FILENAME);
   }

   private static void loadSettings() {
      if (!settingsLoaded) {
         settingsLoaded = true;
         Path settingsPath = settingsFile();
         if (Files.isRegularFile(settingsPath)) {
            try {
               JsonObject settings = JsonParser.parseString(Files.readString(settingsPath, StandardCharsets.UTF_8))
                  .getAsJsonObject();
               selectedSeason = sg.MenuWorldSeason.valueOf(settings.get(LOAD_SEASON_KEY).getAsString());
               selectedTimeOfDay = sg.MenuWorldTimeOfDay.valueOf(settings.get(LOAD_TIME_KEY).getAsString());
               selectedTimeTicks = settings.has(CHECK_TICKS_KEY) ? settings.get(LOAD_TICKS_KEY).getAsLong() : MISSING_SETTINGS_TIME_TICKS;
            } catch (IOException | RuntimeException readFailure) {
               LOGGER.warn(LOAD_SETTINGS_FAILURE_MESSAGE, readFailure);
            }
         }
      }
   }

   public static boolean isRevealedThisFrame() {
      sg.MenuWorldManager.Session currentSession = session;
      return renderedThisFrame && currentSession != null && currentSession.revealed;
   }

   private static void createSessionWorld(sg.MenuWorldManager.Session currentSession, sg.MenuWorldRegistryCache.Loaded loadedRegistries) {
      Minecraft minecraft = Minecraft.getInstance();
      if (currentSession == session && !currentSession.cancelled) {
         if (minecraft.level != null) {
            session = null;
         } else {
            loadedRegistries.staticTags().forEach(Registry.PendingTags::apply);
            sg.MenuWorldSceneParameters resourceScene = sg.MenuWorldResourceLoader.loadSceneParameters();
            sg.MenuWorldSceneParameters scene = resourceScene != null ? resourceScene : sg.MenuWorldTerrainGenerator.sceneParameters();
            CommonListenerCookie listenerCookie = new CommonListenerCookie(
               minecraft.getGameProfile(),
               new WorldSessionTelemetryManager(TelemetryEventSender.DISABLED, false, null, null),
               loadedRegistries.registries(),
               loadedRegistries.enabledFeatures(),
               null,
               null,
               null,
               Map.of(),
               null,
               Map.of(),
               ServerLinks.EMPTY
            );
            ClientPacketListener packetListener = new ClientPacketListener(
               minecraft, new Connection(PacketFlow.CLIENTBOUND), listenerCookie
            );
            Holder<DimensionType> dimensionType = loadedRegistries.registries()
               .lookupOrThrow(Registries.DIMENSION_TYPE)
               .getOrThrow(BuiltinDimensionTypes.OVERWORLD);
            ClientLevel level = new ClientLevel(
               packetListener,
               new ClientLevel.ClientLevelData(Difficulty.PEACEFUL, false, false),
               Level.OVERWORLD,
               dimensionType,
               10,
               10,
               minecraft.levelRenderer,
               false,
               0L,
               63
            );
            level.setTimeFromServer(0L, scene.timeOfDay(), false);
            packetListener.setLevel(level);
            ChunkPos centerChunk = scene.center();
            level.getChunkSource().updateViewCenter(centerChunk.x, centerChunk.z);
            LocalPlayer cameraPlayer = new LocalPlayer(
               minecraft, level, packetListener, new StatsCounter(), new ClientRecipeBook(), false, false
            );
            cameraPlayer.moveTo(
               scene.x(),
               scene.y(),
               scene.z(),
               scene.yaw(),
               scene.pitch()
            );
            currentSession.scene = scene;
            currentSession.loadedFromRegionFiles = resourceScene != null;
            currentSession.packetListener = packetListener;
            currentSession.level = level;
            currentSession.simulation = new sg.MenuWorldSimulation(level, scene, 10);
            currentSession.cameraPlayer = cameraPlayer;
            currentSession.levelCreatedMillis = Util.getMillis();
            long loadDurationMillis = currentSession.levelCreatedMillis - currentSession.loadStartedMillis;
            if (loadDurationMillis > SLOW_WORLD_LOAD_THRESHOLD_MILLIS) {
               LOGGER.info(WORLD_LOAD_DURATION_LOG_TEMPLATE, loadDurationMillis);
            }

            CompletableFuture.runAsync(() -> loadChunks(currentSession, level, scene), Util.backgroundExecutor());
         }
      }
   }

   public static boolean isMenuWorld(Level level) {
      sg.MenuWorldManager.Session currentSession = session;
      return currentSession != null && currentSession.level == level;
   }

   public static void restoreContext() {
      if (contextBound) {
         restoreContext(Minecraft.getInstance());
      }
   }

   private static void bindContext(Minecraft minecraft, sg.MenuWorldManager.Session currentSession) {
      if (!contextBound) {
         previousLevel = minecraft.level;
         previousPlayer = minecraft.player;
         previousCameraEntity = minecraft.cameraEntity;
         previousHitResult = minecraft.hitResult;
         previousCrosshairEntity = minecraft.crosshairPickEntity;
         previousHideGui = minecraft.options.hideGui;
         previousCameraType = minecraft.options.getCameraType();
         updateCameraPose(currentSession);
         minecraft.level = currentSession.level;
         minecraft.player = currentSession.cameraPlayer;
         minecraft.cameraEntity = currentSession.cameraPlayer;
         minecraft.options.hideGui = true;
         minecraft.options.setCameraType(CameraType.FIRST_PERSON);
         contextBound = true;
         sg.ShaderPackManager.requestMenuWorldPack();
         if (sg.ShaderPackManager.finishLoading()) {
            sg.ShaderPackManager.enableMenuWorldPack();
         }
      }
   }

   public static boolean isPreviewPlayer(Entity entity) {
      sg.MenuWorldManager.Session currentSession = session;
      return currentSession != null && currentSession.previewPlayer == entity;
   }

   public static void saveSettings() {
      JsonObject settings = new JsonObject();
      settings.addProperty(SAVE_SEASON_KEY, selectedSeason.name());
      settings.addProperty(SAVE_TIME_KEY, (selectedTimeOfDay == null ? sg.MenuWorldTimeOfDay.DAY : selectedTimeOfDay).name());
      settings.addProperty(SAVE_TICKS_KEY, selectedTimeTicks);

      try {
         Path settingsPath = settingsFile();
         Files.createDirectories(settingsPath.getParent());
         Files.writeString(settingsPath, settings.toString(), StandardCharsets.UTF_8);
      } catch (IOException writeFailure) {
         LOGGER.warn(SAVE_SETTINGS_FAILURE_MESSAGE, writeFailure);
      }
   }

   private static void updateAccountPreview(Minecraft minecraft, sg.MenuWorldManager.Session currentSession) {
      long nowMillis = Util.getMillis();
      float deltaSeconds = previousPreviewFrameMillis == 0L ? 0.0F : Mth.clamp((float)(nowMillis - previousPreviewFrameMillis) / PREVIEW_MILLIS_PER_SECOND, 0.0F, MAX_PREVIEW_DELTA_SECONDS);
      previousPreviewFrameMillis = nowMillis;
      boolean accountScreenOpen = minecraft.screen instanceof sg.OfflineAccountScreen;
      float targetBlend = accountScreenOpen ? 1.0F : 0.0F;
      float blendStep = ACCOUNT_PREVIEW_BLEND_SPEED * deltaSeconds;
      accountPreviewBlend = accountPreviewBlend < targetBlend
         ? Math.min(targetBlend, accountPreviewBlend + blendStep)
         : Math.max(targetBlend, accountPreviewBlend - blendStep);
      String username = sg.OfflineNicknames.getCurrent();
      if (accountScreenOpen && currentSession.previewPlayer == null) {
         currentSession.previewAlpha = 0.0F;
         createPreviewPlayer(minecraft, currentSession, username, false);
      }

      boolean usernameChanged = currentSession.previewPlayer != null
         && username != null
         && !username.equals(currentSession.previewUsername);
      if (usernameChanged && accountScreenOpen && currentSession.previewAlpha >= 1.0F) {
         sg.SkinAssemblyRenderer previousRenderer = currentSession.previewRenderer;
         currentSession.level.removeEntity(currentSession.previewPlayer.getId(), Entity.RemovalReason.DISCARDED);
         currentSession.previewPlayer = null;
         createPreviewPlayer(minecraft, currentSession, username, true);
         if (currentSession.previewPlayer != null) {
            currentSession.previousPreviewRenderer = previousRenderer;
            currentSession.previewSwapStartedMillis = nowMillis;
            usernameChanged = false;
         }
      }

      boolean showPreview = accountScreenOpen && !usernameChanged;
      float targetAlpha = showPreview ? 1.0F : (currentSession.hatRevealProgress <= PREVIEW_HIDE_HAT_THRESHOLD ? 0.0F : currentSession.previewAlpha);
      float alphaStep = (targetAlpha > currentSession.previewAlpha ? PREVIEW_SHOW_ALPHA_SPEED : PREVIEW_HIDE_ALPHA_SPEED)
         * deltaSeconds;
      currentSession.previewAlpha = currentSession.previewAlpha < targetAlpha
         ? Math.min(targetAlpha, currentSession.previewAlpha + alphaStep)
         : Math.max(targetAlpha, currentSession.previewAlpha - alphaStep);
      float targetHatProgress = showPreview && currentSession.previewAlpha >= HAT_REVEAL_PREVIEW_ALPHA_THRESHOLD ? 1.0F : 0.0F;
      if (!showPreview && currentSession.nameLabelAlpha > HAT_HIDE_LABEL_ALPHA_THRESHOLD) {
         targetHatProgress = currentSession.hatRevealProgress;
      }

      currentSession.hatRevealProgress = approach(
         currentSession.hatRevealProgress,
         targetHatProgress,
         (targetHatProgress > currentSession.hatRevealProgress ? HAT_REVEAL_SPEED : HAT_HIDE_SPEED) * deltaSeconds
      );
      float targetLabelAlpha = showPreview && currentSession.hatRevealProgress >= LABEL_REVEAL_HAT_PROGRESS_THRESHOLD ? 1.0F : 0.0F;
      currentSession.nameLabelAlpha = approach(
         currentSession.nameLabelAlpha,
         targetLabelAlpha,
         (targetLabelAlpha > currentSession.nameLabelAlpha ? LABEL_SHOW_ALPHA_SPEED : LABEL_HIDE_ALPHA_SPEED) * deltaSeconds
      );
      if (currentSession.previewPlayer != null && currentSession.previewAlpha <= 0.0F && (usernameChanged || !accountScreenOpen)) {
         currentSession.level.removeEntity(currentSession.previewPlayer.getId(), Entity.RemovalReason.DISCARDED);
         currentSession.previewPlayer = null;
         if (accountScreenOpen) {
            createPreviewPlayer(minecraft, currentSession, username, true);
         }
      }

      synchronizePreviewPose(currentSession);
   }

   public static boolean shouldCoverMenu() {
      sg.MenuWorldManager.Session currentSession = session;
      if (introCoverRequested && renderedThisFrame && currentSession != null && currentSession.isReady()) {
         if (introReleased && (currentSession.revealed || earlyIntroRelease)) {
            if (introProgress(currentSession) >= INTRO_MENU_UNCOVER_PROGRESS) {
               introCoverRequested = false;
               return false;
            } else {
               return true;
            }
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   private static void synchronizePreviewPose(sg.MenuWorldManager.Session currentSession) {
      RemotePlayer previewPlayer = currentSession.previewPlayer;
      if (previewPlayer != null) {
         previewPlayer.xo = previewPlayer.getX();
         previewPlayer.yo = previewPlayer.getY();
         previewPlayer.zo = previewPlayer.getZ();
         previewPlayer.xOld = previewPlayer.getX();
         previewPlayer.yOld = previewPlayer.getY();
         previewPlayer.zOld = previewPlayer.getZ();
         float yaw = currentSession.previewYaw;
         previewPlayer.setYRot(yaw);
         previewPlayer.yRotO = yaw;
         previewPlayer.yBodyRot = yaw;
         previewPlayer.yBodyRotO = yaw;
         previewPlayer.yHeadRot = yaw;
         previewPlayer.yHeadRotO = yaw;
         previewPlayer.setXRot(0.0F);
         previewPlayer.xRotO = 0.0F;
      }
   }

   private static void updatePreviewRotation(Minecraft minecraft, sg.MenuWorldManager.Session currentSession) {
      long nowMillis = Util.getMillis();
      float deltaSeconds = currentSession.previousMouseFrameMillis == 0L
         ? 0.0F
         : Mth.clamp((float)(nowMillis - currentSession.previousMouseFrameMillis) / ROTATION_MILLIS_PER_SECOND, 0.0F, MAX_ROTATION_DELTA_SECONDS);
      currentSession.previousMouseFrameMillis = nowMillis;
      if (currentSession.previewPlayer != null) {
         Window window = minecraft.getWindow();
         boolean mousePressed = GLFW.glfwGetMouseButton(window.getWindow(), 0) == 1;
         double guiMouseX = minecraft.mouseHandler.xpos()
            * window.getGuiScaledWidth()
            / window.getScreenWidth();
         double guiMouseY = minecraft.mouseHandler.ypos()
            * window.getGuiScaledHeight()
            / window.getScreenHeight();
         if (mousePressed && !currentSession.mouseDown) {
            currentSession.draggingPreview = minecraft.screen instanceof sg.OfflineAccountScreen
               && minecraft.screen.getChildAt(guiMouseX, guiMouseY).isEmpty();
            currentSession.previousMouseX = guiMouseX;
         }

         currentSession.mouseDown = mousePressed;
         if (mousePressed && currentSession.draggingPreview) {
            float deltaYaw = (float)(currentSession.previousMouseX - guiMouseX) * 1.0F;
            currentSession.previousMouseX = guiMouseX;
            currentSession.previewYaw += deltaYaw;
            if (deltaSeconds > 0.0F) {
               currentSession.previewAngularVelocity = Mth.lerp(ANGULAR_VELOCITY_BLEND, currentSession.previewAngularVelocity, deltaYaw / deltaSeconds);
            }
         } else {
            currentSession.draggingPreview = false;
            currentSession.previewYaw = currentSession.previewYaw + currentSession.previewAngularVelocity * deltaSeconds;
            currentSession.previewAngularVelocity = currentSession.previewAngularVelocity * (float)Math.exp(ANGULAR_VELOCITY_DAMPING * deltaSeconds);
         }

         currentSession.previewYaw = Mth.wrapDegrees(currentSession.previewYaw);
      }
   }

   public static void renderPreviewPlayer(float partialTick) {
      sg.MenuWorldManager.Session currentSession = session;
      if (currentSession != null && currentSession.previewPlayer != null && contextBound && matricesCaptured) {
         float previewAlpha = Mth.clamp(currentSession.previewAlpha, 0.0F, 1.0F);
         if (!(previewAlpha <= PREVIEW_RENDER_ALPHA_EPSILON)) {
            Minecraft minecraft = Minecraft.getInstance();
            Vec3 cameraPosition = minecraft.gameRenderer.getMainCamera().getPosition();
            RemotePlayer previewPlayer = currentSession.previewPlayer;
            Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
            Matrix4f savedProjection = new Matrix4f(RenderSystem.getProjectionMatrix());
            ProjectionType savedProjectionType = RenderSystem.getProjectionType();
            modelViewStack.pushMatrix();
            modelViewStack.set(capturedModelView);
            RenderSystem.setProjectionMatrix(capturedProjection, ProjectionType.PERSPECTIVE);
            com.mojang.blaze3d.platform.Lighting.setupLevel();
            minecraft.gameRenderer.lightTexture().turnOnLightLayer();
            MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
            EntityRenderDispatcher entityRenderer = minecraft.getEntityRenderDispatcher();
            int packedLight = entityRenderer.getPackedLightCoords(previewPlayer, partialTick);
            PoseStack playerPose = new PoseStack();
            playerPose.translate(
               previewPlayer.getX() - cameraPosition.x,
               previewPlayer.getY() - cameraPosition.y,
               previewPlayer.getZ() - cameraPosition.z
            );
            playerPose.scale(1.0F, 1.0F, 1.0F);
            float swapProgress = currentSession.previousPreviewRenderer == null
               ? 1.0F
               : Mth.clamp((float)(Util.getMillis() - currentSession.previewSwapStartedMillis) / PREVIEW_SWAP_DURATION_FLOAT_MILLIS, 0.0F, 1.0F);
            if (swapProgress < 1.0F && currentSession.previewRenderer != null) {
               float easedSwapProgress = swapProgress
                  * swapProgress
                  * (SWAP_SMOOTHSTEP_COEFFICIENT - 2.0F * swapProgress);
               float sliceHeight = SWAP_SLICE_INITIAL_HEIGHT - easedSwapProgress * SWAP_SLICE_HEIGHT_RANGE;
               currentSession.previousPreviewRenderer
                  .renderHeightSlice(
                     playerPose,
                     buffers,
                     sliceHeight,
                     false,
                     currentSession.previewYaw,
                     packedLight
                  );
               currentSession.previewRenderer
                  .renderHeightSlice(
                     playerPose,
                     buffers,
                     sliceHeight,
                     true,
                     currentSession.previewYaw,
                     packedLight
                  );
               buffers.endBatch();
               sg.SkinAssemblyRenderer.renderAssemblyBeam(
                  playerPose,
                  buffers,
                  sliceHeight,
                  Math.min(1.0F, Math.min(swapProgress, 1.0F - swapProgress) * ASSEMBLY_BEAM_ALPHA_GAIN),
                  currentSession.previewYaw
               );
               buffers.endBatch();
            } else {
               currentSession.previousPreviewRenderer = null;
               if (sg.SkinAssemblyRenderer.isAssemblyComplete(previewAlpha)) {
                  entityRenderer.render(
                     previewPlayer,
                     0.0,
                     0.0,
                     0.0,
                     partialTick,
                     playerPose,
                     buffers,
                     packedLight
                  );
                  buffers.endBatch();
               }

               if (currentSession.previewRenderer != null) {
                  currentSession.previewRenderer
                     .renderAssembly(
                        playerPose,
                        buffers,
                        previewAlpha,
                        currentSession.previewYaw,
                        packedLight
                     );
                  buffers.endBatch();
               }
            }

            ChinaHat.renderMenuHat();
            String username = sg.ScrambledTextTransition.update(currentSession.previewUsername);
            float labelAlpha = Mth.clamp(currentSession.nameLabelAlpha, 0.0F, 1.0F);
            if (!username.isEmpty() && labelAlpha > LABEL_RENDER_ALPHA_EPSILON) {
               float labelLift = (1.0F - labelAlpha) * LABEL_REVEAL_LIFT;
               PoseStack labelPose = new PoseStack();
               labelPose.translate(
                  previewPlayer.getX() - cameraPosition.x,
                  previewPlayer.getY()
                     + (previewPlayer.getBbHeight() + LABEL_HEIGHT_OFFSET) * 1.0
                     + labelLift
                     - cameraPosition.y,
                  previewPlayer.getZ() - cameraPosition.z
               );
               labelPose.mulPose(minecraft.gameRenderer.getMainCamera().rotation());
               float labelScale = LABEL_WORLD_SCALE;
               labelPose.scale(labelScale, -labelScale, labelScale);
               Font font = minecraft.font;
               float textX = -font.width(username) / 2.0F;
               int textAlpha = (int)(LABEL_MAX_ALPHA * labelAlpha);
               int backgroundColor = (int)(LABEL_BACKGROUND_MAX_ALPHA * labelAlpha) << 24;
               int seeThroughColor = Math.max(4, (int)(LABEL_SEE_THROUGH_MAX_ALPHA * labelAlpha)) << 24 | LABEL_SEE_THROUGH_RGB;
               Matrix4f labelMatrix = labelPose.last().pose();
               font.drawInBatch(
                  username,
                  textX,
                  0.0F,
                  seeThroughColor,
                  false,
                  labelMatrix,
                  buffers,
                  Font.DisplayMode.SEE_THROUGH,
                  backgroundColor,
                  packedLight
               );
               font.drawInBatch(
                  username,
                  textX,
                  0.0F,
                  Math.max(4, textAlpha) << 24 | LABEL_NORMAL_RGB,
                  false,
                  labelMatrix,
                  buffers,
                  Font.DisplayMode.NORMAL,
                  0,
                  packedLight
               );
               buffers.endBatch();
            }

            minecraft.gameRenderer.lightTexture().turnOffLightLayer();
            RenderSystem.setProjectionMatrix(savedProjection, savedProjectionType);
            modelViewStack.popMatrix();
         }
      }
   }

   private static void animatePreviewHead(sg.MenuWorldManager.Session currentSession) {
      RemotePlayer previewPlayer = currentSession.previewPlayer;
      float tickAge = previewPlayer.tickCount;
      float headYaw = currentSession.previewYaw + Mth.sin(tickAge * HEAD_YAW_FREQUENCY) * HEAD_YAW_AMPLITUDE;
      float headPitch = Mth.sin(tickAge * HEAD_PITCH_FREQUENCY + HEAD_PITCH_PHASE) * HEAD_PITCH_AMPLITUDE;
      previewPlayer.yHeadRotO = previewPlayer.yHeadRot;
      previewPlayer.xRotO = previewPlayer.getXRot();
      previewPlayer.yHeadRot = headYaw;
      previewPlayer.setXRot(headPitch);
   }

   private static void drainPendingChunks(Minecraft minecraft, sg.MenuWorldManager.Session currentSession) {
      if (minecraft.isGameLoadFinished()) {
         ClientLevel level = currentSession.level;
         LevelLightEngine lightEngine = level.getChunkSource().getLightEngine();

         for (int chunkIndex = 0; chunkIndex < 12; chunkIndex++) {
            sg.MenuWorldManager.MenuChunk pendingChunk = currentSession.pendingChunks.poll();
            if (pendingChunk == null) {
               break;
            }

            applyChunk(minecraft, currentSession, level, lightEngine, pendingChunk);
         }

         if (currentSession.chunksGenerated && currentSession.pendingChunks.isEmpty()) {
            for (int lightingIndex = 0; lightingIndex < 6 && !currentSession.pendingLighting.isEmpty(); lightingIndex++) {
               lightEngine.propagateLightSources(currentSession.pendingLighting.poll());
            }
         }
      }
   }

   private static void bindLevelRenderers(Minecraft minecraft, sg.MenuWorldManager.Session currentSession) {
      if (minecraft.levelRenderer.getLevel() != currentSession.level) {
         ClientLevel level = currentSession.level;
         minecraft.levelRenderer.setLevel(level);
         minecraft.particleEngine.setLevel(level);
         minecraft.getBlockEntityRenderDispatcher().setLevel(level);
         currentSession.revealed = false;
         currentSession.sceneWarmupStartedMillis = UNSET_BOUND_WARMUP_MILLIS;
         currentSession.introStartedMillis = UNSET_BOUND_INTRO_MILLIS;
         ChunkPos centerChunk = currentSession.scene.center();
         minecraft.levelRenderer
            .setSectionRangeDirty(
               centerChunk.x - 10,
               level.getMinSectionY(),
               centerChunk.z - 10,
               centerChunk.x + 10,
               level.getMaxSectionY(),
               centerChunk.z + 10
            );
      }
   }

   private static double cameraRiseDistance(
      sg.MenuWorldManager.Session currentSession, double cameraX, double cameraY, double cameraZ
   ) {
      if (currentSession.cameraRiseDistance < 0.0) {
         ClientLevel level = currentSession.level;
         BlockPos.MutableBlockPos samplePos = new BlockPos.MutableBlockPos();
         int cameraBlockY = Mth.floor(cameraY);
         double riseDistance = 0.0;

         for (int blockOffset = 1; blockOffset <= 22; blockOffset++) {
            samplePos.set(
               Mth.floor(cameraX), cameraBlockY + blockOffset, Mth.floor(cameraZ)
            );
            if (!level.getBlockState(samplePos)
               .getCollisionShape(level, samplePos)
               .isEmpty()) {
               break;
            }

            riseDistance = blockOffset - CAMERA_RISE_CLEARANCE;
         }

         currentSession.cameraRiseDistance = Math.max(riseDistance, 0.0);
      }

      return currentSession.cameraRiseDistance;
   }

   public static float previewAlpha() {
      sg.MenuWorldManager.Session currentSession = session;
      return currentSession == null ? 0.0F : Mth.clamp(currentSession.previewAlpha, 0.0F, 1.0F);
   }

   private static List<ChunkPos> orderedChunkPositions(ChunkPos centerChunk) {
      List<ChunkPos> chunkPositions = new ArrayList<>();

      for (int offsetZ = -10; offsetZ <= 10; offsetZ++) {
         for (int offsetX = -10; offsetX <= 10; offsetX++) {
            chunkPositions.add(
               new ChunkPos(centerChunk.x + offsetX, centerChunk.z + offsetZ)
            );
         }
      }

      chunkPositions.sort(
         Comparator.comparingInt(
            chunkPos -> Mth.square(chunkPos.x - centerChunk.x)
               + Mth.square(chunkPos.z - centerChunk.z)
         )
      );
      return chunkPositions;
   }

   public static boolean isIntroHeld() {
      return !introReleased;
   }

   public static sg.SeasonTransition seasonTransition() {
      sg.MenuWorldManager.Session currentSession = session;
      return currentSession != null && currentSession.simulation != null ? currentSession.simulation.seasonTransition() : null;
   }

   private static void restoreContext(Minecraft minecraft) {
      if (contextBound) {
         minecraft.level = previousLevel;
         minecraft.player = previousPlayer;
         minecraft.cameraEntity = previousCameraEntity;
         minecraft.hitResult = previousHitResult;
         minecraft.crosshairPickEntity = previousCrosshairEntity;
         minecraft.options.hideGui = previousHideGui;
         minecraft.options.setCameraType(previousCameraType);
         previousLevel = null;
         previousPlayer = null;
         previousCameraEntity = null;
         previousHitResult = null;
         previousCrosshairEntity = null;
         contextBound = false;
         sg.ShaderPackManager.disableRendering();
      }
   }

   public static void setTimeTicks(long timeTicks) {
      sg.MenuWorldManager.Session currentSession = session;
      selectedTimeOfDay = sg.MenuWorldTimeOfDay.nearest(timeTicks);
      selectedTimeTicks = Math.floorMod(timeTicks, DAY_LENGTH_TICKS);
      if (currentSession != null && currentSession.simulation != null && currentSession.revealed) {
         currentSession.simulation.setTimeTicks(timeTicks);
      }
   }

   public static boolean isReadyForRendering() {
      sg.MenuWorldManager.Session currentSession = session;
      return renderedThisFrame && currentSession != null && currentSession.isReady();
   }

   public static void tick() {
      Minecraft minecraft = Minecraft.getInstance();
      restoreContext();
      sg.MenuWorldManager.Session currentSession = session;
      if (currentSession != null
         && currentSession.isReady()
         && canRenderMenuWorld(minecraft)
         && minecraft.levelRenderer.getLevel() == currentSession.level
         && minecraft.gameRenderer.getMainCamera().getEntity() == currentSession.cameraPlayer) {
         bindContext(minecraft, currentSession);

         try {
            minecraft.gameRenderer.tick();
            minecraft.levelRenderer.tick();
            if (currentSession.previewPlayer != null) {
               currentSession.previewPlayer.tickCount++;
               animatePreviewHead(currentSession);
            }

            currentSession.level.tick(() -> true);
            currentSession.simulation.tickAmbient();
            minecraft.particleEngine.tick();
         } finally {
            restoreContext(minecraft);
         }
      }
   }

   public static float renderDistanceBlocks(float requestedDistance) {
      return contextBound ? Math.min(requestedDistance, MENU_RENDER_DISTANCE_BLOCKS) : requestedDistance;
   }

   private static boolean canRenderMenuWorld(Minecraft minecraft) {
      if (minecraft.level != null || minecraft.player != null) {
         return false;
      } else {
         return minecraft.getOverlay() instanceof LoadingOverlay
            ? true
            : minecraft.isGameLoadFinished()
               && minecraft.getOverlay() == null
               && minecraft.screen != null
               && !(minecraft.screen instanceof LevelLoadingScreen)
               && !(minecraft.screen instanceof ReceivingLevelScreen)
               && !(minecraft.screen instanceof ConnectScreen);
      }
   }

   public static String describeState() {
      sg.MenuWorldManager.Session currentSession = session;
      return "rendered="
         + renderedThisFrame
         + " released="
         + introReleased
         + " ready="
         + (currentSession != null && currentSession.isReady())
         + " settled="
         + (currentSession != null && currentSession.isSettled())
         + " revealed="
         + (currentSession != null && currentSession.revealed)
         + " started="
         + (currentSession == null ? MISSING_STATE_INTRO_MILLIS : currentSession.introStartedMillis)
         + " hold="
         + loadingHoldStartedMillis
         + " armed="
         + sg.MenuWorldTransitionRenderer.isTransitionArmed()
         + " anchored="
         + sg.MenuWorldTransitionRenderer.isViewCaptured()
         + " rise="
         + (currentSession == null ? MISSING_STATE_RISE_DISTANCE : currentSession.cameraRiseDistance)
         + " covering="
         + sg.MenuWorldTransitionRenderer.isCoveringMenu()
         + " intro="
         + introProgress()
         + " pitch="
         + (currentSession != null && currentSession.cameraPlayer != null ? currentSession.cameraPlayer.getXRot() : 0.0F)
         + " busy="
         + (
            currentSession != null
               && currentSession.simulation != null
               && currentSession.simulation.isBusy()
         )
         + " season="
         + (
            currentSession != null && currentSession.simulation != null
               ? currentSession.simulation.season()
               : selectedSeason
         )
         + " ambient="
         + (
            currentSession != null && currentSession.simulation != null
               ? currentSession.simulation.ambientSeason()
               : MISSING_AMBIENT_SEASON_LABEL
         )
         + " spawned="
         + (currentSession != null && currentSession.simulation != null ? currentSession.simulation.spawnedParticleCount() : -1)
         + " alive="
         + Minecraft.getInstance().particleEngine.countParticles()
         + " translucent="
         + sg.ShaderPackManager.describeTranslucentPassCounts()
         + " drawn="
         + ParticleEngine.britvaDrawn()
         + " overlay_alpha="
         + LoadingOverlay.britvaAlpha()
         + " daytime="
         + (
            currentSession != null && currentSession.simulation != null
               ? (long)currentSession.simulation.timeTicks()
               : MISSING_STATE_TIME_TICKS
         )
         + " screen="
         + (Minecraft.getInstance().screen == null ? MISSING_SCREEN_LABEL : Minecraft.getInstance().screen.getClass().getSimpleName())
         + " overlay="
         + (Minecraft.getInstance().getOverlay() == null ? MISSING_OVERLAY_LABEL : Minecraft.getInstance().getOverlay().getClass().getSimpleName())
         + " shaders="
         + sg.ShaderPackManager.describeState()
         + " modelLight="
         + (
            currentSession != null && currentSession.previewPlayer != null
               ? currentSession.level.getBrightness(LightLayer.SKY, currentSession.previewPlayer.blockPosition())
                  + ":"
                  + currentSession.level.getBrightness(LightLayer.BLOCK, currentSession.previewPlayer.blockPosition())
               : MISSING_MODEL_LIGHT_LABEL
         );
   }

   public static boolean isReadyAndRevealed() {
      sg.MenuWorldManager.Session currentSession = session;
      return renderedThisFrame && currentSession != null && currentSession.isReady() && currentSession.revealed;
   }

   public static void selectSeason(sg.MenuWorldSeason season) {
      selectedSeason = season;
      saveSettings();
      if (isSceneInteractive()) {
         RemotePlayer previewPlayer = session.previewPlayer;
         Vec3 waveOrigin = previewPlayer == null
            ? null
            : new Vec3(previewPlayer.getX(), previewPlayer.getY(), previewPlayer.getZ());
         session.simulation.startSeasonWave(season, waveOrigin);
      }
   }

   public static float introProgress() {
      sg.MenuWorldManager.Session currentSession = session;
      return currentSession == null ? 1.0F : introProgress(currentSession);
   }

   private MenuWorldManager() {
   }

   public static boolean isPreviewEntity(Entity entity) {
      sg.MenuWorldManager.Session currentSession = session;
      return currentSession != null
         && currentSession.previewPlayer != null
         && currentSession.previewPlayer == entity;
   }

   public static float fieldOfView(float requestedFov) {
      sg.MenuWorldManager.Session currentSession = session;
      if (contextBound && currentSession != null) {
         float remainingIntro = 1.0F - introProgress(currentSession);
         return Mth.lerp(remainingIntro, INTRO_INITIAL_FOV, INTRO_FINAL_FOV);
      } else {
         return requestedFov;
      }
   }

   private static void revealWhenReady(Minecraft minecraft, sg.MenuWorldManager.Session currentSession) {
      if (!currentSession.revealed
         && currentSession.isSettled()
         && (sg.ShaderPackManager.isBslLoadedOrFailed() || Util.getMillis() - currentSession.levelCreatedMillis > SHADER_LOAD_TIMEOUT_MILLIS)) {
         long nowMillis = Util.getMillis();
         if (currentSession.sceneWarmupStartedMillis < 0L) {
            if (!currentSession.simulation.warmupSeason(selectedSeason, selectedTimeOfDay, SEASON_WARMUP_BUDGET_NANOS)) {
               return;
            }

            currentSession.sceneWarmupStartedMillis = nowMillis;
            if (selectedTimeTicks >= 0L) {
               currentSession.simulation.setTimeTicks(selectedTimeTicks);
            }
         }

         long warmupElapsedMillis = nowMillis - currentSession.sceneWarmupStartedMillis;
         if (warmupElapsedMillis >= WARMUP_MAX_WAIT_MILLIS
            || warmupElapsedMillis >= WARMUP_MIN_WAIT_MILLIS && minecraft.levelRenderer.hasRenderedAllSections()) {
            currentSession.revealed = true;
            currentSession.relightAtMillis = nowMillis + POST_REVEAL_RELIGHT_DELAY_MILLIS;
         }
      }
   }

   public static void setSeasonParticlesEnabled(boolean enabled) {
      sg.MenuWorldSimulation.seasonParticlesEnabled = enabled;
   }

   private static float approach(float value, float target, float step) {
      return value < target
         ? Math.min(target, value + step)
         : Math.max(target, value - step);
   }

   public static boolean isIntroReleasedAndRevealed() {
      sg.MenuWorldManager.Session currentSession = session;
      return introReleased && currentSession != null && currentSession.revealed;
   }

   public static float hatRevealProgress() {
      sg.MenuWorldManager.Session currentSession = session;
      return currentSession == null ? 0.0F : Mth.clamp(currentSession.hatRevealProgress, 0.0F, 1.0F);
   }

   private static void updateCameraPose(sg.MenuWorldManager.Session currentSession) {
      sg.MenuWorldSceneParameters scene = currentSession.scene;
      float elapsedSeconds = (float)(Util.getMillis() - currentSession.levelCreatedMillis) / CAMERA_MILLIS_PER_SECOND;
      float easedPreviewBlend = accountPreviewBlend * accountPreviewBlend * (PREVIEW_BLEND_SMOOTHSTEP_COEFFICIENT - 2.0F * accountPreviewBlend);
      float yawAmplitude = Mth.lerp(easedPreviewBlend, IDLE_CAMERA_YAW_AMPLITUDE, PREVIEW_CAMERA_YAW_AMPLITUDE);
      float pitchAmplitude = Mth.lerp(easedPreviewBlend, 2.0F, PREVIEW_CAMERA_PITCH_AMPLITUDE);
      float introProgress = introProgress(currentSession);
      float yaw = scene.yaw()
         + Mth.sin(elapsedSeconds * CAMERA_YAW_FREQUENCY) * yawAmplitude * introProgress;
      float pitch = Mth.clamp(scene.pitch(), CAMERA_MIN_SCENE_PITCH, CAMERA_MAX_SCENE_PITCH)
         + Mth.sin(elapsedSeconds * CAMERA_PITCH_FREQUENCY + CAMERA_PITCH_PHASE) * pitchAmplitude * introProgress;
      yaw += currentSession.simulation.yawShake() * introProgress;
      pitch += currentSession.simulation.pitchShake() * introProgress;
      double cameraX = scene.x();
      double cameraY = scene.y();
      double cameraZ = scene.z();
      if (easedPreviewBlend > 0.0F && currentSession.previewPlayer != null) {
         RemotePlayer previewPlayer = currentSession.previewPlayer;
         double deltaX = previewPlayer.getX() - cameraX;
         double deltaZ = previewPlayer.getZ() - cameraZ;
         double horizontalDistance = Math.sqrt(
            deltaX * deltaX + deltaZ * deltaZ
         );
         if (horizontalDistance > MIN_PREVIEW_LOOK_DISTANCE) {
            double lookDeltaX = deltaX;
            double lookDeltaZ = deltaZ;
            double lookDeltaY = previewPlayer.getY() + PREVIEW_LOOK_HEIGHT - cameraY;
            double lookHorizontalDistance = Math.sqrt(
               lookDeltaX * lookDeltaX + lookDeltaZ * lookDeltaZ
            );
            float targetYaw = (float)(Mth.atan2(lookDeltaZ, lookDeltaX) * CAMERA_DEGREES_PER_RADIAN)
               - CAMERA_YAW_OFFSET
               + PREVIEW_CAMERA_YAW_BIAS;
            float targetPitch = (float)(-Math.toDegrees(Math.atan2(lookDeltaY, lookHorizontalDistance)));
            yaw += Mth.wrapDegrees(targetYaw - yaw) * easedPreviewBlend;
            pitch += (targetPitch - pitch) * easedPreviewBlend;
         }
      }

      float remainingIntro = 1.0F - introProgress(currentSession);
      if (remainingIntro > 0.0F) {
         cameraY += cameraRiseDistance(currentSession, cameraX, cameraY, cameraZ)
            * remainingIntro;
         pitch = Mth.lerp(remainingIntro, pitch, INTRO_RISE_FINAL_PITCH);
      }

      LocalPlayer cameraPlayer = currentSession.cameraPlayer;
      cameraPlayer.moveTo(
         cameraX, cameraY, cameraZ, yaw, pitch
      );
      cameraPlayer.yRotO = yaw;
      cameraPlayer.xRotO = pitch;
   }

   public static boolean isPreviewUsername(String username) {
      sg.MenuWorldManager.Session currentSession = session;
      return currentSession != null
         && currentSession.previewPlayer != null
         && currentSession.previewUsername != null
         && currentSession.previewUsername.equals(username);
   }

   private static void reportLoadFailure(sg.MenuWorldManager.Session currentSession, Throwable loadFailure) {
      currentSession.loadFailed = true;
      LOGGER.warn(WORLD_LOAD_FAILURE_MESSAGE, loadFailure);
   }

   private static double findStandingHeight(ClientLevel level, int blockX, int blockZ, int referenceY) {
      BlockPos.MutableBlockPos samplePos = new BlockPos.MutableBlockPos();

      for (int blockY = referenceY + 2; blockY >= referenceY - 6; blockY--) {
         samplePos.set(blockX, blockY, blockZ);
         if (!level.getFluidState(samplePos).isEmpty()) {
            return Double.NaN;
         }

         VoxelShape collisionShape = level.getBlockState(samplePos)
            .getCollisionShape(level, samplePos);
         if (!collisionShape.isEmpty()) {
            double standingY = blockY + collisionShape.max(Direction.Axis.Y);

            for (int headroomY = blockY + 1;
               headroomY <= Mth.floor(standingY + REQUIRED_PLAYER_HEADROOM);
               headroomY++
            ) {
               samplePos.set(blockX, headroomY, blockZ);
               if (!level.getBlockState(samplePos)
                     .getCollisionShape(level, samplePos)
                     .isEmpty()
                  || !level.getFluidState(samplePos).isEmpty()) {
                  return Double.NaN;
               }
            }

            return standingY;
         }
      }

      return Double.NaN;
   }

   public static void spawnSeasonParticles(boolean snow, int particleCount) {
      sg.MenuWorldManager.Session currentSession = session;
      if (currentSession != null && currentSession.simulation != null) {
         currentSession.simulation.spawnSeasonParticles(snow, particleCount);
      }
   }

   public static boolean isSceneInteractive() {
      sg.MenuWorldManager.Session currentSession = session;
      return currentSession != null
         && currentSession.simulation != null
         && currentSession.revealed
         && !currentSession.simulation.isBusy();
   }

   public static sg.MenuWorldSeason season() {
      sg.MenuWorldManager.Session currentSession = session;
      return currentSession != null && currentSession.simulation != null
         ? currentSession.simulation.season()
         : selectedSeason;
   }

   public static void captureMatrices(Matrix4f modelView, Matrix4f projection) {
      capturedModelView.set(modelView);
      capturedProjection.set(projection);
      matricesCaptured = true;
   }

   private static void createPreviewPlayer(
      Minecraft minecraft, sg.MenuWorldManager.Session currentSession, String username, boolean preserveYaw
   ) {
      Vec3 spawnPosition = findPreviewSpawn(currentSession.level, currentSession.scene);
      if (spawnPosition != null) {
         GameProfile profile = username != null && !username.isEmpty()
            ? new GameProfile(UUID.nameUUIDFromBytes(("OfflinePlayer:" + username).getBytes(StandardCharsets.UTF_8)), username)
            : minecraft.getGameProfile();
         currentSession.previewUsername = profile.getName();
         currentSession.previewRenderer = sg.SkinAssemblyRenderer.create(DefaultPlayerSkin.get(profile.getId()), currentSession.level.random);
         currentSession.packetListener.playerInfoMap.put(profile.getId(), new PlayerInfo(profile, false));
         RemotePlayer previewPlayer = new RemotePlayer(currentSession.level, profile);
         previewPlayer.getEntityData().set(Player.DATA_PLAYER_MODE_CUSTOMISATION, enabledModelParts(minecraft));
         double cameraDeltaX = currentSession.scene.x() - spawnPosition.x;
         double cameraDeltaZ = currentSession.scene.z() - spawnPosition.z;
         float facingYaw = (float)(Mth.atan2(cameraDeltaZ, cameraDeltaX) * PLAYER_DEGREES_PER_RADIAN) - PLAYER_YAW_OFFSET;
         if (!preserveYaw) {
            currentSession.previewYaw = Mth.wrapDegrees(facingYaw + INITIAL_PREVIEW_YAW_BIAS);
         }

         previewPlayer.moveTo(
            spawnPosition.x, spawnPosition.y, spawnPosition.z, currentSession.previewYaw, 0.0F
         );
         currentSession.level.addEntity(previewPlayer);
         currentSession.previewPlayer = previewPlayer;
      }
   }

   private static float introProgress(sg.MenuWorldManager.Session currentSession) {
      if (introReleased && (currentSession.revealed || earlyIntroRelease)) {
         if (currentSession.introStartedMillis < 0L) {
            currentSession.introStartedMillis = Util.getMillis();
         }

         long elapsedMillis = Util.getMillis() - currentSession.introStartedMillis - INTRO_DELAY_MILLIS;
         if (elapsedMillis <= 0L) {
            return 0.0F;
         }

         if (elapsedMillis >= INTRO_DURATION_MILLIS) {
            return 1.0F;
         }

         float acceleratedProgress = introAcceleration((float)elapsedMillis / INTRO_DURATION_FLOAT_MILLIS);
         float smootherstepProgress = acceleratedProgress
            * acceleratedProgress
            * acceleratedProgress
            * (acceleratedProgress * (acceleratedProgress * SMOOTHERSTEP_QUINTIC_COEFFICIENT - SMOOTHERSTEP_QUARTIC_COEFFICIENT) + SMOOTHERSTEP_CUBIC_COEFFICIENT);
         float remainingProgress = 1.0F - acceleratedProgress;
         return Mth.lerp(INTRO_EASING_BLEND, smootherstepProgress, 1.0F - remainingProgress * remainingProgress * remainingProgress);
      } else {
         return 0.0F;
      }
   }

   public static boolean isContextBound() {
      return contextBound;
   }

   private record MenuChunk(ChunkPos pos, ClientboundLevelChunkPacketData data, List<sg.MenuWorldResourceLoader.LightSection> light) {
   }

   private static final class Session {
      final ConcurrentLinkedQueue<sg.MenuWorldManager.MenuChunk> pendingChunks = new ConcurrentLinkedQueue<>();
      final ArrayDeque<ChunkPos> pendingLighting = new ArrayDeque<>();
      volatile boolean cancelled;
      volatile boolean chunksGenerated;
      boolean loadFailed;
      sg.MenuWorldSceneParameters scene;
      boolean loadedFromRegionFiles;
      ClientPacketListener packetListener;
      ClientLevel level;
      sg.MenuWorldSimulation simulation;
      LocalPlayer cameraPlayer;
      long loadStartedMillis;
      long levelCreatedMillis;
      long sceneWarmupStartedMillis;
      RemotePlayer previewPlayer;
      sg.SkinAssemblyRenderer previewRenderer;
      sg.SkinAssemblyRenderer previousPreviewRenderer;
      long previewSwapStartedMillis;
      String previewUsername;
      float previewAlpha;
      float hatRevealProgress;
      float nameLabelAlpha;
      float previewYaw;
      float previewAngularVelocity;
      boolean draggingPreview;
      boolean mouseDown;
      double previousMouseX;
      long previousMouseFrameMillis;
      boolean revealed;
      double cameraRiseDistance;
      long relightAtMillis;
      long introStartedMillis;
      private static final long UNSET_SCENE_WARMUP_MILLIS = -1L;
      private static final double UNSET_CAMERA_RISE_DISTANCE = -1.0;
      private static final long UNSET_RELIGHT_MILLIS = -1L;
      private static final long UNSET_INTRO_MILLIS = -1L;

      boolean isReady() {
         return !this.loadFailed
            && this.scene != null
            && this.packetListener != null
            && this.level != null
            && this.cameraPlayer != null
            && this.simulation != null;
      }

      boolean isSettled() {
         return this.chunksGenerated && this.pendingChunks.isEmpty() && this.pendingLighting.isEmpty();
      }

      private Session() {
         this.sceneWarmupStartedMillis = UNSET_SCENE_WARMUP_MILLIS;
         this.cameraRiseDistance = UNSET_CAMERA_RISE_DISTANCE;
         this.relightAtMillis = UNSET_RELIGHT_MILLIS;
         this.introStartedMillis = UNSET_INTRO_MILLIS;
      }
   }
}
