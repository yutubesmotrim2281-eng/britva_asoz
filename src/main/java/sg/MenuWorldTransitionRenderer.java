package sg;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;

public final class MenuWorldTransitionRenderer {
   private static final Logger LOGGER = LogUtils.getLogger();
   static final boolean slowIntroEnabled = Boolean.getBoolean(sg.MenuWorldTransitionRenderer.SLOW_INTRO_PROPERTY);
   private static final float жз = 0.22F;
   private static final float жС = 0.42F;
   private static final float жЗ = 0.3F;
   private static final float жЮ = 0.26F;
   private static final float жЛ = 0.62F;
   private static final float ж_ = 0.28F;
   private static final float жм = 0.04F;
   private static final float жШ = 0.36F;
   private static final float жд = 0.44F;
   private static final float Iч = 0.24F;
   private static final float IЬ = 0.06F;
   private static final float IБ = 0.84F;
   private static final float I2 = 24.0F;
   private static final float I西 = 720.0F;
   private static final long к7 = 560L;
   private static final float IЙ = 260.0F;
   private static final float Iн = 240.0F;
   private static final float Iк = 1150.0F;
   private static final float Iр = 4200.0F;
   private static final float Iй = 0.025F;
   private static final long кщ = 40L;
   private static final int цу = 8;
   private static final int ц3 = 0;
   private static final int цП = 1;
   private static final int цэ = 15675965;
   private static boolean returningFromWorld;
   private static final int ц1 = 4;
   private static final int цО = 24;
   private static final float[] QUAD_CORNERS = new float[]{
      sg.MenuWorldTransitionRenderer.FIRST_CORNER_X, sg.MenuWorldTransitionRenderer.FIRST_CORNER_Y, 1.0F, sg.MenuWorldTransitionRenderer.SECOND_CORNER_Y, sg.MenuWorldTransitionRenderer.THIRD_CORNER_X, 1.0F, 1.0F, 1.0F
   };
   private static final Matrix4f modelView = new Matrix4f();
   private static final Matrix4f projection = new Matrix4f();
   private static final Matrix4f snapshotModelView = new Matrix4f();
   private static final Matrix4f inverseViewProjection = new Matrix4f();
   private static final Matrix4f identityMatrix = new Matrix4f();
   private static sg.UiShaderProgram shader;
   private static ByteBuffer quadData;
   private static int vao;
   private static int vbo;
   private static int snapshotTexture;
   private static int snapshotWidth;
   private static int snapshotHeight;
   private static int snapshotMipLevels;
   private static boolean snapshotNeedsMipmaps;
   private static int frozenTexture;
   private static int frozenWidth;
   private static int frozenHeight;
   private static int currentTexture;
   private static int currentWidth;
   private static int currentHeight;
   private static boolean transitionArmed;
   private static boolean viewCaptured;
   private static boolean matricesCaptured;
   private static float inverseProjectionScaleX = 1.0F;
   private static float inverseProjectionScaleY = 1.0F;
   private static long viewCapturedMillis;
   private static final long кЩ = 1500L;
   private static final long кl = 12000L;
   private static long snapshotMillis;
   private static long transitionStartMillis;
   private static boolean coveringMenu;
   private static boolean frozenTextureCaptured;
   private static boolean secondaryTextureBound;
   private static long animationMillis;
   private static long lastAnimationMillis = sg.MenuWorldTransitionRenderer.INITIAL_LAST_ANIMATION_MILLIS;
   private static float zoom = 1.0F;
   private static final long кУ = 220L;
   private static final sg.UiMotion.Spring spring = new sg.UiMotion.Spring(sg.UiMotion.STANDARD_CURVE, 0.0F);
   private static final sg.UiMotion.Spring statusWidthSpring = new sg.UiMotion.Spring(sg.UiMotion.STANDARD_CURVE, 0.0F);
   private static sg.TextWipeTransition statusText = new sg.TextWipeTransition();
   private static boolean initializeStatusWidth = true;
   private static final float MIN_PROJECTION_X_SCALE = 1.0E-4F;
   private static final float MIN_PROJECTION_Y_SCALE = 1.0E-4F;
   private static final String PREWARM_FAILURE_MESSAGE = "заставка: разогрев не удался";
   private static final long MAX_SNAPSHOT_AGE_MILLIS = 1500L;
   private static final long INITIAL_ANIMATION_TIMESTAMP = -1L;
   private static final long LOADING_TIMEOUT_MILLIS = 12000L;
   private static final long LOADING_STATUS_DELAY_MILLIS = 220L;
   private static final float STATUS_RELEASE_VISIBILITY_THRESHOLD = 0.04F;
   private static final long MIN_RETURN_ANIMATION_MILLIS = 560L;
   private static final float MIN_STATUS_DRAW_ALPHA = 0.01F;
   private static final String SAVING_WORLD_MESSAGE = "Сохраняем мир";
   private static final String RETURNING_TO_MENU_MESSAGE = "Возвращаемся в меню";
   private static final float STATUS_FONT_SIZE = 12.0F;
   private static final float SPINNER_DIAMETER = 18.0F;
   private static final float STATUS_HORIZONTAL_PADDING = 16.0F;
   private static final float STATUS_ICON_TEXT_GAP = 10.0F;
   private static final float STATUS_PANEL_HEIGHT = 40.0F;
   private static final float STATUS_FREE_VERTICAL_FRACTION = 0.16000003F;
   private static final float STATUS_TOP_BAND_FACTOR = 0.5F;
   private static final float STATUS_VERTICAL_CENTER_FACTOR = 0.5F;
   private static final float STATUS_HIDDEN_TRANSLATION = 10.0F;
   private static final float STATUS_PANEL_SHADE_ALPHA = 0.12F;
   private static final int STATUS_PANEL_SHADE_COLOR = 318767103;
   private static final long SPINNER_PERIOD_MILLIS = 960L;
   private static final float SPINNER_PERIOD_FLOAT_MILLIS = 960.0F;
   private static final float SPINNER_DOT_DIAMETER = 3.2F;
   private static final double SPINNER_FULL_TURN = Math.PI * 2;
   private static final double SPINNER_ANGLE_DIVISOR = 8.0;
   private static final double SPINNER_START_ANGLE_OFFSET = Math.PI / 2;
   private static final float SPINNER_PHASE_DOT_COUNT = 8.0F;
   private static final float SPINNER_PHASE_DISTANCE_DIVISOR = 8.0F;
   private static final float SPINNER_MIN_DOT_OPACITY = 0.22F;
   private static final float SPINNER_DOT_OPACITY_RANGE = 0.78F;
   private static final int STATUS_TEXT_COLOR = -788742;
   private static final int SNAPSHOT_TEXTURE_UNIT = 33984;
   private static final int FROZEN_TEXTURE_UNIT = 33984;
   private static final int READ_FRAMEBUFFER_BINDING = 36010;
   private static final int FROZEN_READ_FRAMEBUFFER_TARGET = 36008;
   private static final int FROZEN_RESTORE_FRAMEBUFFER_TARGET = 36008;
   private static final int CURRENT_TEXTURE_UNIT = 33984;
   private static final int CURRENT_READ_FRAMEBUFFER_TARGET = 36008;
   private static final int TEXTURE_WRAP_S_CLAMP = 33071;
   private static final int TEXTURE_WRAP_T_CLAMP = 33071;
   private static final long MAX_ANIMATION_STEP_MILLIS = 40L;
   private static final float RETURN_TRANSITION_END_PROGRESS = 0.44F;
   private static final float LOADING_OVERLAY_FADE_DURATION = 0.22F;
   private static final int MOJANG_BACKGROUND_COLOR = 15675965;
   private static final String LOADING_MODE_UNIFORM = "uMode";
   private static final String LOADING_ALPHA_UNIFORM = "uAlpha";
   private static final String LOADING_EDGE_UNIFORM = "uEdge";
   private static final float LOADING_EDGE_DURATION = 0.42F;
   private static final float LOADING_EDGE_START = 1.9F;
   private static final String LOADING_BEND_UNIFORM = "uBend";
   private static final float LOADING_BEND_DURATION = 0.3F;
   private static final String LOADING_DISSOLVE_UNIFORM = "uDissolve";
   private static final float LOADING_DISSOLVE_DELAY = 0.26F;
   private static final float LOADING_DISSOLVE_DURATION = 0.62F;
   private static final float LOADING_DISSOLVE_START = -0.3F;
   private static final float LOADING_DISSOLVE_END = 1.3F;
   private static final String LOADING_TIME_UNIFORM = "uTime";
   private static final float LOADING_MILLIS_PER_SECOND = 1000.0F;
   private static final String LOADING_ZOOM_UNIFORM = "uZoom";
   private static final String LOADING_CARD_UNIFORM = "uCard";
   private static final String LOADING_FOG_UNIFORM = "uFog";
   private static final String LOADING_HANDOFF_UNIFORM = "uHandoff";
   private static final String LOADING_INK_UNIFORM = "uInk";
   private static final float INK_RED_CHANNEL_SCALE = 255.0F;
   private static final float INK_GREEN_CHANNEL_SCALE = 255.0F;
   private static final float INK_BLUE_CHANNEL_SCALE = 255.0F;
   private static final float LOADING_INK_DURATION = 0.28F;
   private static final String LOADING_TRACE_STAGE = "enter";
   private static final float TRACE_LOADING_EDGE_DURATION = 0.42F;
   private static final float TRACE_LOADING_EDGE_START = 1.9F;
   private static final float TRACE_LOADING_BEND_DURATION = 0.3F;
   private static final float TRACE_LOADING_DISSOLVE_DELAY = 0.26F;
   private static final float TRACE_LOADING_DISSOLVE_DURATION = 0.62F;
   private static final float TRACE_LOADING_DISSOLVE_START = -0.3F;
   private static final float TRACE_LOADING_DISSOLVE_END = 1.3F;
   private static final float TRACE_LOADING_INK_DURATION = 0.28F;
   private static final float CURRENT_CAPTURE_PROGRESS_LIMIT = 0.24F;
   private static final float CARD_REVEAL_DURATION_MILLIS = 720.0F;
   private static final float MIN_CARD_RESOLUTION_SCALE = 0.62F;
   private static final float MAX_CARD_RESOLUTION_SCALE = 2.4F;
   private static final float CARD_REFERENCE_WIDTH = 1920.0F;
   private static final float CARD_REFERENCE_HEIGHT = 1080.0F;
   private static final float CARD_TILT_DELAY_MILLIS = 240.0F;
   private static final float CARD_TILT_DURATION_MILLIS = 1150.0F;
   private static final float CARD_TILT_START = -1.9F;
   private static final float CARD_TILT_END = 1.9F;
   private static final float ZOOM_PROGRESS_RANGE = 0.025F;
   private static final float ZOOM_DURATION_MILLIS = 4200.0F;
   private static final String SNAPSHOT_MODE_UNIFORM = "uMode";
   private static final String SNAPSHOT_ALPHA_UNIFORM = "uAlpha";
   private static final String SNAPSHOT_EDGE_UNIFORM = "uEdge";
   private static final float SNAPSHOT_EDGE_VALUE = 3.0F;
   private static final String SNAPSHOT_BEND_UNIFORM = "uBend";
   private static final String SNAPSHOT_TIME_UNIFORM = "uTime";
   private static final float SNAPSHOT_MILLIS_PER_SECOND = 1000.0F;
   private static final String SNAPSHOT_ZOOM_UNIFORM = "uZoom";
   private static final String SNAPSHOT_CARD_UNIFORM = "uCard";
   private static final float CARD_REVEALED_SCALE = 0.84F;
   private static final float CARD_BORDER_RADIUS = 24.0F;
   private static final String SNAPSHOT_INK_UNIFORM = "uInk";
   private static final String SCREEN_DISSOLVE_UNIFORM = "uDissolve";
   private static final float SCREEN_DISSOLVE_VALUE = -0.3F;
   private static final String SCREEN_FOG_UNIFORM = "uFog";
   private static final String SCREEN_HANDOFF_UNIFORM = "uHandoff";
   private static final float FROZEN_HANDOFF_DURATION_MILLIS = 260.0F;
   private static final double FOG_MIP_REFERENCE_HEIGHT = 17.0;
   private static final double FOG_MIP_LOG_BASE = 2.0;
   private static final float FOG_FADE_DURATION = 0.24F;
   private static final String WORLD_DISSOLVE_UNIFORM = "uDissolve";
   private static final float WORLD_DISSOLVE_DELAY = 0.04F;
   private static final float WORLD_DISSOLVE_DURATION = 0.36F;
   private static final float WORLD_DISSOLVE_START = -0.12F;
   private static final float WORLD_DISSOLVE_END = 1.12F;
   private static final String WORLD_FOG_UNIFORM = "uFog";
   private static final float FOG_OPACITY_MIP_SCALE = 0.8F;
   private static final float FOG_SECOND_COMPONENT_DURATION = 0.06F;
   private static final String WORLD_HANDOFF_UNIFORM = "uHandoff";
   private static final String SNAPSHOT_TRACE_STAGE = "card";
   private static final float TRACE_WORLD_DISSOLVE_DELAY = 0.04F;
   private static final float TRACE_WORLD_DISSOLVE_DURATION = 0.36F;
   private static final float TRACE_WORLD_DISSOLVE_START = -0.12F;
   private static final float TRACE_WORLD_DISSOLVE_END = 1.12F;
   private static final int COMPOSITE_TEXTURE_UNIT = 33984;
   private static final String TEXTURE_UNIFORM = "uTexture";
   private static final String COMPOSITE_WORLD_UNIFORM = "uWorld";
   private static final String TEXTURE_SIZE_UNIFORM = "uSize";
   private static final String MIP_LEVELS_UNIFORM = "uLevels";
   private static final String GLOW_UNIFORM = "uGlow";
   private static final String SCREEN_MODE_UNIFORM = "uScreen";
   private static final String SCREEN_TAN_UNIFORM = "uTan";
   private static final String SCREEN_INVERSE_UNIFORM = "uInverse";
   private static final String SCREEN_ANCHOR_VIEW_UNIFORM = "uAnchorView";
   private static final String WORLD_TAN_UNIFORM = "uTan";
   private static final String WORLD_INVERSE_UNIFORM = "uInverse";
   private static final String WORLD_ANCHOR_VIEW_UNIFORM = "uAnchorView";
   private static final int SECONDARY_TEXTURE_UNIT = 33985;
   private static final int SECONDARY_RESTORE_TEXTURE_UNIT = 33984;
   private static final String SECONDARY_WORLD_UNIFORM = "uWorld";
   private static final int DRAW_VERTEX_ARRAY_BINDING = 34229;
   private static final int UNBIND_SECONDARY_TEXTURE_UNIT = 33985;
   private static final int UNBIND_RESTORE_TEXTURE_UNIT = 33984;
   private static final float DISSOLVE_QUADRATIC_WEIGHT = 0.5F;
   private static final float DISSOLVE_LINEAR_WEIGHT = 0.5F;
   private static final float SMOOTHERSTEP_QUINTIC_COEFFICIENT = 6.0F;
   private static final float SMOOTHERSTEP_QUARTIC_COEFFICIENT = 15.0F;
   private static final float SMOOTHERSTEP_CUBIC_COEFFICIENT = 10.0F;
   private static final long QUAD_VERTEX_STRIDE_BYTES = 24L;
   private static final long QUAD_POSITION_Y_OFFSET = 4L;
   private static final long QUAD_POSITION_Z_OFFSET = 8L;
   private static final long QUAD_POSITION_W_OFFSET = 12L;
   private static final long QUAD_UV_U_OFFSET = 16L;
   private static final float QUAD_UV_U_SCALE = 0.5F;
   private static final long QUAD_UV_V_OFFSET = 20L;
   private static final float QUAD_UV_V_SCALE = 0.5F;
   private static final int CREATE_VERTEX_ARRAY_BINDING = 34229;
   private static final int QUAD_BIND_ARRAY_BUFFER = 34962;
   private static final int QUAD_UPLOAD_ARRAY_BUFFER = 34962;
   private static final int QUAD_STATIC_DRAW = 35044;
   private static final long QUAD_UV_ATTRIBUTE_OFFSET = 16L;
   private static final int QUAD_UNBIND_ARRAY_BUFFER = 34962;
   private static final String SLOW_INTRO_PROPERTY = "britva.intro.slow";
   private static final float FIRST_CORNER_X = -1.0F;
   private static final float FIRST_CORNER_Y = -1.0F;
   private static final float SECOND_CORNER_Y = -1.0F;
   private static final float THIRD_CORNER_X = -1.0F;
   private static final long INITIAL_LAST_ANIMATION_MILLIS = -1L;

   private static void ensureQuad() {
      if (quadData == null) {
         quadData = MemoryUtil.memAlloc(96).order(ByteOrder.nativeOrder());
         long bufferAddress = MemoryUtil.memAddress(quadData);

         for (int cornerIndex = 0; cornerIndex < 4; cornerIndex++) {
            long vertexAddress = bufferAddress + cornerIndex * QUAD_VERTEX_STRIDE_BYTES;
            MemoryUtil.memPutFloat(vertexAddress, QUAD_CORNERS[cornerIndex * 2]);
            MemoryUtil.memPutFloat(vertexAddress + QUAD_POSITION_Y_OFFSET, QUAD_CORNERS[cornerIndex * 2 + 1]);
            MemoryUtil.memPutFloat(vertexAddress + QUAD_POSITION_Z_OFFSET, 1.0F);
            MemoryUtil.memPutFloat(vertexAddress + QUAD_POSITION_W_OFFSET, 1.0F);
            MemoryUtil.memPutFloat(vertexAddress + QUAD_UV_U_OFFSET, (QUAD_CORNERS[cornerIndex * 2] + 1.0F) * QUAD_UV_U_SCALE);
            MemoryUtil.memPutFloat(vertexAddress + QUAD_UV_V_OFFSET, (QUAD_CORNERS[cornerIndex * 2 + 1] + 1.0F) * QUAD_UV_V_SCALE);
         }

         quadData.position(0);
         quadData.limit(96);
         int previousVao = GL11.glGetInteger(CREATE_VERTEX_ARRAY_BINDING);
         vao = GL30.glGenVertexArrays();
         vbo = GL15.glGenBuffers();
         GL30.glBindVertexArray(vao);
         GlStateManager._glBindBuffer(QUAD_BIND_ARRAY_BUFFER, vbo);
         GL15.glBufferData(QUAD_UPLOAD_ARRAY_BUFFER, quadData, QUAD_STATIC_DRAW);
         GL20.glEnableVertexAttribArray(0);
         GL20.glVertexAttribPointer(0, 4, 5126, false, 24, 0L);
         GL20.glEnableVertexAttribArray(2);
         GL20.glVertexAttribPointer(2, 2, 5126, false, 24, QUAD_UV_ATTRIBUTE_OFFSET);
         GL30.glBindVertexArray(previousVao);
         GlStateManager._glBindBuffer(QUAD_UNBIND_ARRAY_BUFFER, 0);
      }
   }

   public static boolean isCoveringMenu() {
      return coveringMenu;
   }

   private static void renderLoadingOverlayComposite(boolean screenSpace, float introProgress) {
      float alpha = screenSpace ? 1.0F - smootherstep(introProgress / LOADING_OVERLAY_FADE_DURATION) : 1.0F;
      if (!(alpha <= 0.0F)) {
         beginComposite(false);
         int backgroundColor = Minecraft.getInstance().options.darkMojangStudiosBackground().get() ? 0 : MOJANG_BACKGROUND_COLOR;
         shader.setUniformInt(LOADING_MODE_UNIFORM, 0);
         shader.setUniform(LOADING_ALPHA_UNIFORM, alpha);
         shader.setUniform(LOADING_EDGE_UNIFORM, Mth.lerp(smootherstep(introProgress / LOADING_EDGE_DURATION), LOADING_EDGE_START, 1.0F));
         shader.setUniform(LOADING_BEND_UNIFORM, smootherstep(introProgress / LOADING_BEND_DURATION));
         shader.setUniform(LOADING_DISSOLVE_UNIFORM, Mth.lerp(easeDissolve((introProgress - LOADING_DISSOLVE_DELAY) / LOADING_DISSOLVE_DURATION), LOADING_DISSOLVE_START, LOADING_DISSOLVE_END));
         shader.setUniform(LOADING_TIME_UNIFORM, (float)(Util.getMillis() - viewCapturedMillis) / LOADING_MILLIS_PER_SECOND);
         shader.setUniform(LOADING_ZOOM_UNIFORM, 1.0F);
         shader.setUniform(LOADING_CARD_UNIFORM, 1.0F, 0.0F, 0.0F, 0.0F);
         shader.setUniform(LOADING_FOG_UNIFORM, 0.0F, 0.0F, 0.0F, 1.0F);
         shader.setUniform(LOADING_HANDOFF_UNIFORM, 0.0F);
         shader.setUniform(
            LOADING_INK_UNIFORM,
            (backgroundColor >> 16 & 0xFF) / INK_RED_CHANNEL_SCALE,
            (backgroundColor >> 8 & 0xFF) / INK_GREEN_CHANNEL_SCALE,
            (backgroundColor & 0xFF) / INK_BLUE_CHANNEL_SCALE,
            smootherstep(introProgress / LOADING_INK_DURATION)
         );
         if (sg.MenuIntroTraceRecorder.isEnabled() && screenSpace) {
            sg.MenuIntroTraceRecorder.recordFrame(
               LOADING_TRACE_STAGE,
               introProgress,
               alpha,
               Mth.lerp(smootherstep(introProgress / TRACE_LOADING_EDGE_DURATION), TRACE_LOADING_EDGE_START, 1.0F),
               smootherstep(introProgress / TRACE_LOADING_BEND_DURATION),
               Mth.lerp(easeDissolve((introProgress - TRACE_LOADING_DISSOLVE_DELAY) / TRACE_LOADING_DISSOLVE_DURATION), TRACE_LOADING_DISSOLVE_START, TRACE_LOADING_DISSOLVE_END),
               smootherstep(introProgress / TRACE_LOADING_INK_DURATION)
            );
         }

         drawQuad();
      }
   }

   private static void prewarmShader() {
      if (!slowIntroEnabled) {
         try {
            if (shader == null) {
               shader = sg.UiShaderProgram.create(new sg.MenuWorldTransitionFragmentSource());
            }

            sg.UiRenderer.ensureIconAtlasLoaded();
         } catch (RuntimeException prewarmFailure) {
            LOGGER.warn(PREWARM_FAILURE_MESSAGE, prewarmFailure);
         }
      }
   }

   private static void captureSnapshot(Minecraft minecraft) {
      RenderTarget mainTarget = minecraft.getMainRenderTarget();
      if (mainTarget.width > 0 && mainTarget.height > 0) {
         GlStateManager._activeTexture(SNAPSHOT_TEXTURE_UNIT);
         if (snapshotTexture == 0 || snapshotWidth != mainTarget.width || snapshotHeight != mainTarget.height) {
            if (snapshotTexture != 0) {
               TextureUtil.releaseTextureId(snapshotTexture);
            }

            snapshotWidth = mainTarget.width;
            snapshotHeight = mainTarget.height;
            snapshotMipLevels = mipLevels(snapshotWidth, snapshotHeight);
            snapshotTexture = TextureUtil.generateTextureId();
            GlStateManager._bindTexture(0);
            GlStateManager._bindTexture(snapshotTexture);
            configureTexture(true);
            TextureUtil.prepareImage(snapshotTexture, snapshotMipLevels, snapshotWidth, snapshotHeight);
            viewCaptured = false;
         }

         GlStateManager._bindTexture(0);
         GlStateManager._bindTexture(snapshotTexture);
         GL11.glCopyTexSubImage2D(3553, 0, 0, 0, 0, 0, snapshotWidth, snapshotHeight);
         GlStateManager._bindTexture(0);
         snapshotNeedsMipmaps = true;
      }
   }

   private static void renderSnapshotComposite(boolean screenSpace, float introProgress) {
      if (!screenSpace && introProgress < CURRENT_CAPTURE_PROGRESS_LIMIT) {
         captureCurrentTexture(Minecraft.getInstance().getMainRenderTarget());
      }

      beginComposite(screenSpace);
      float cardProgress = sg.UiMotion.criticallyDampedEase((float)animationMillis / CARD_REVEAL_DURATION_MILLIS);
      float resolutionScale = Math.max(MIN_CARD_RESOLUTION_SCALE, Math.min(MAX_CARD_RESOLUTION_SCALE, Math.min(snapshotWidth / CARD_REFERENCE_WIDTH, snapshotHeight / CARD_REFERENCE_HEIGHT)));
      float cardTilt = Mth.lerp(Mth.clamp(((float)animationMillis - CARD_TILT_DELAY_MILLIS) / CARD_TILT_DURATION_MILLIS, 0.0F, 1.0F), CARD_TILT_START, CARD_TILT_END);
      zoom = 1.0F + ZOOM_PROGRESS_RANGE * smootherstep((float)animationMillis / ZOOM_DURATION_MILLIS);
      shader.setUniformInt(SNAPSHOT_MODE_UNIFORM, 1);
      shader.setUniform(SNAPSHOT_ALPHA_UNIFORM, 1.0F);
      shader.setUniform(SNAPSHOT_EDGE_UNIFORM, SNAPSHOT_EDGE_VALUE);
      shader.setUniform(SNAPSHOT_BEND_UNIFORM, 0.0F);
      shader.setUniform(SNAPSHOT_TIME_UNIFORM, (float)animationMillis / SNAPSHOT_MILLIS_PER_SECOND);
      shader.setUniform(SNAPSHOT_ZOOM_UNIFORM, zoom);
      shader.setUniform(
         SNAPSHOT_CARD_UNIFORM,
         Mth.lerp(cardProgress, 1.0F, CARD_REVEALED_SCALE),
         CARD_BORDER_RADIUS * resolutionScale * cardProgress,
         cardProgress,
         cardTilt
      );
      shader.setUniform(SNAPSHOT_INK_UNIFORM, 0.0F, 0.0F, 0.0F, 0.0F);
      if (screenSpace) {
         shader.setUniform(SCREEN_DISSOLVE_UNIFORM, SCREEN_DISSOLVE_VALUE);
         shader.setUniform(SCREEN_FOG_UNIFORM, 1.0F, 0.0F, 0.0F, 1.0F);
         shader.setUniform(SCREEN_HANDOFF_UNIFORM, frozenTextureCaptured ? 1.0F - smootherstep((float)animationMillis / FROZEN_HANDOFF_DURATION_MILLIS) : 0.0F);
         if (frozenTextureCaptured) {
            bindSecondaryTexture(frozenTexture);
         }
      } else {
         float baseFogMipLevel = Mth.clamp((float)(Math.log(snapshotHeight / FOG_MIP_REFERENCE_HEIGHT) / Math.log(FOG_MIP_LOG_BASE)), 0.0F, snapshotMipLevels);
         float fogFade = 1.0F - Mth.clamp(introProgress / FOG_FADE_DURATION, 0.0F, 1.0F);
         float fogMipLevel = baseFogMipLevel * fogFade * fogFade;
         shader.setUniform(WORLD_DISSOLVE_UNIFORM, Mth.lerp(easeDissolve((introProgress - WORLD_DISSOLVE_DELAY) / WORLD_DISSOLVE_DURATION), WORLD_DISSOLVE_START, WORLD_DISSOLVE_END));
         shader.setUniform(
            WORLD_FOG_UNIFORM,
            Mth.clamp(fogMipLevel / FOG_OPACITY_MIP_SCALE, 0.0F, 1.0F),
            smootherstep(introProgress / FOG_SECOND_COMPONENT_DURATION),
            fogMipLevel,
            baseFogMipLevel
         );
         shader.setUniform(WORLD_HANDOFF_UNIFORM, 0.0F);
         bindSecondaryTexture(currentTexture);
      }

      if (sg.MenuIntroTraceRecorder.isEnabled() && !screenSpace) {
         sg.MenuIntroTraceRecorder.recordFrame(
            SNAPSHOT_TRACE_STAGE,
            introProgress,
            cardProgress,
            cardTilt,
            zoom,
            Mth.lerp(easeDissolve((introProgress - TRACE_WORLD_DISSOLVE_DELAY) / TRACE_WORLD_DISSOLVE_DURATION), TRACE_WORLD_DISSOLVE_START, TRACE_WORLD_DISSOLVE_END),
            0.0F
         );
      }

      drawQuad();
   }

   private static void configureTexture(boolean mipmapped) {
      GlStateManager._texParameter(3553, 10241, mipmapped ? 9987 : 9729);
      GlStateManager._texParameter(3553, 10240, 9729);
      GlStateManager._texParameter(3553, 10242, TEXTURE_WRAP_S_CLAMP);
      GlStateManager._texParameter(3553, 10243, TEXTURE_WRAP_T_CLAMP);
   }

   private static void renderLoadingStatus(GuiGraphics graphics, float alpha, long nowMillis) {
      Minecraft minecraft = Minecraft.getInstance();
      sg.UiRenderer.beginGuiFrame(graphics);
      float scale = sg.UiRenderer.resolutionScale();
      float screenWidth = minecraft.getWindow().getGuiScaledWidth();
      float screenHeight = minecraft.getWindow().getGuiScaledHeight();
      String message = minecraft.level != null ? SAVING_WORLD_MESSAGE : RETURNING_TO_MENU_MESSAGE;
      float fontSize = STATUS_FONT_SIZE * scale;
      float spinnerDiameter = SPINNER_DIAMETER * scale;
      float horizontalPadding = STATUS_HORIZONTAL_PADDING * scale;
      float iconTextGap = STATUS_ICON_TEXT_GAP * scale;
      float panelHeight = STATUS_PANEL_HEIGHT * scale;
      float desiredWidth = horizontalPadding * 2.0F
         + spinnerDiameter
         + iconTextGap
         + sg.UiRenderer.textWidth(message, fontSize);
      if (initializeStatusWidth) {
         statusWidthSpring.reset(desiredWidth);
         initializeStatusWidth = false;
      }

      float panelWidth = statusWidthSpring.update(desiredWidth);
      float panelX = (screenWidth - panelWidth) / 2.0F;
      float topBandHeight = screenHeight * STATUS_FREE_VERTICAL_FRACTION * STATUS_TOP_BAND_FACTOR;
      float panelY = screenHeight
         - (topBandHeight + panelHeight) * STATUS_VERTICAL_CENTER_FACTOR
         + (1.0F - alpha) * STATUS_HIDDEN_TRANSLATION * scale;
      sg.UiRenderer.drawFixedShadePanel(
         panelX,
         panelY,
         panelWidth,
         panelHeight,
         sg.CornerRadii.all(panelHeight / 2.0F),
         alpha,
         STATUS_PANEL_SHADE_ALPHA,
         STATUS_PANEL_SHADE_COLOR
      );
      float spinnerCenterX = panelX + horizontalPadding + spinnerDiameter / 2.0F;
      float spinnerCenterY = panelY + panelHeight / 2.0F;
      float spinnerPhase = (float)(nowMillis % SPINNER_PERIOD_MILLIS) / SPINNER_PERIOD_FLOAT_MILLIS;
      float dotDiameter = SPINNER_DOT_DIAMETER * scale;

      for (int dotIndex = 0; dotIndex < 8; dotIndex++) {
         double dotAngle = SPINNER_FULL_TURN * dotIndex / SPINNER_ANGLE_DIVISOR - SPINNER_START_ANGLE_OFFSET;
         float phaseDistance = Math.floorMod((int)Math.floor(spinnerPhase * SPINNER_PHASE_DOT_COUNT) - dotIndex, 8) / SPINNER_PHASE_DISTANCE_DIVISOR;
         float dotOpacity = SPINNER_MIN_DOT_OPACITY + SPINNER_DOT_OPACITY_RANGE * (1.0F - phaseDistance);
         float dotOffsetX = (float)Math.cos(dotAngle)
            * (spinnerDiameter / 2.0F - dotDiameter / 2.0F);
         float dotOffsetY = (float)Math.sin(dotAngle)
            * (spinnerDiameter / 2.0F - dotDiameter / 2.0F);
         int dotColor = sg.UiStyleMath.scaleAlpha(-1, alpha * dotOpacity);
         sg.UiRenderer.drawEllipse(
            spinnerCenterX + dotOffsetX - dotDiameter / 2.0F,
            spinnerCenterY + dotOffsetY - dotDiameter / 2.0F,
            dotDiameter,
            dotDiameter,
            dotColor,
            dotColor,
            0.0F
         );
      }

      statusText.render(
         message,
         panelX + horizontalPadding + spinnerDiameter + iconTextGap,
         spinnerCenterY - fontSize / 2.0F,
         fontSize,
         sg.UiStyleMath.scaleAlpha(STATUS_TEXT_COLOR, alpha),
         0
      );
      sg.UiRenderer.renderGuiBatches(graphics);
   }

   public static boolean isTransitionArmed() {
      return transitionArmed;
   }

   private static void beginComposite(boolean screenSpace) {
      ensureQuad();
      if (shader == null) {
         shader = sg.UiShaderProgram.create(new sg.MenuWorldTransitionFragmentSource());
      }

      GlStateManager._activeTexture(COMPOSITE_TEXTURE_UNIT);
      generateSnapshotMipmaps();
      GlStateManager._disableDepthTest();
      GlStateManager._depthMask(false);
      GlStateManager._disableCull();
      GlStateManager._enableBlend();
      GlStateManager._blendFuncSeparate(1, 771, 1, 771);
      GlStateManager._bindTexture(0);
      GlStateManager._bindTexture(snapshotTexture);
      shader.bind();
      shader.setUniformInt(TEXTURE_UNIFORM, 0);
      shader.setUniformInt(COMPOSITE_WORLD_UNIFORM, 0);
      shader.setUniform(TEXTURE_SIZE_UNIFORM, snapshotWidth, snapshotHeight);
      shader.setUniform(MIP_LEVELS_UNIFORM, snapshotMipLevels);
      shader.setUniform(GLOW_UNIFORM, 1.0F);
      shader.setUniform(SCREEN_MODE_UNIFORM, screenSpace ? 1.0F : 0.0F);
      if (screenSpace) {
         shader.setUniform(SCREEN_TAN_UNIFORM, 1.0F, 1.0F);
         shader.setUniformMatrix(SCREEN_INVERSE_UNIFORM, identityMatrix);
         shader.setUniformMatrix(SCREEN_ANCHOR_VIEW_UNIFORM, identityMatrix);
      } else {
         inverseViewProjection.set(projection).mul(modelView).invert();
         shader.setUniform(WORLD_TAN_UNIFORM, inverseProjectionScaleX, inverseProjectionScaleY);
         shader.setUniformMatrix(WORLD_INVERSE_UNIFORM, inverseViewProjection);
         shader.setUniformMatrix(WORLD_ANCHOR_VIEW_UNIFORM, snapshotModelView);
      }
   }

   public static void captureMatrices(Matrix4f modelViewMatrix, Matrix4f projectionMatrix) {
      modelView.set(modelViewMatrix);
      projection.set(projectionMatrix);
      matricesCaptured = true;
      if (!viewCaptured && transitionArmed && sg.MenuWorldManager.isIntroReleasedAndRevealed()) {
         snapshotModelView.set(modelView);
         inverseProjectionScaleX = 1.0F / Math.max(MIN_PROJECTION_X_SCALE, Math.abs(projection.m00()));
         inverseProjectionScaleY = 1.0F / Math.max(MIN_PROJECTION_Y_SCALE, Math.abs(projection.m11()));
         viewCapturedMillis = Util.getMillis();
         viewCaptured = true;
      }
   }

   private static float easeDissolve(float progress) {
      float clampedProgress = Mth.clamp(progress, 0.0F, 1.0F);
      return clampedProgress * (2.0F - clampedProgress) * DISSOLVE_QUADRATIC_WEIGHT + clampedProgress * DISSOLVE_LINEAR_WEIGHT;
   }

   public static void armTransition() {
      sg.MenuWorldManager.enableDebugLogging();
      sg.MenuWorldManager.holdIntro();
      if (snapshotTexture != 0 && Util.getMillis() - snapshotMillis <= MAX_SNAPSHOT_AGE_MILLIS) {
         transitionArmed = true;
         viewCaptured = false;
         returningFromWorld = true;
         zoom = 1.0F;
         animationMillis = 0L;
         lastAnimationMillis = INITIAL_ANIMATION_TIMESTAMP;
         frozenTextureCaptured = captureFrozenTexture();
         spring.reset(0.0F);
         statusText = new sg.TextWipeTransition();
         initializeStatusWidth = true;
         coveringMenu = true;
         transitionStartMillis = Util.getMillis();
      } else {
         sg.MenuWorldManager.releaseIntroEarly();
      }
   }

   private static void drawQuad() {
      int previousVao = GL11.glGetInteger(DRAW_VERTEX_ARRAY_BINDING);
      GL30.glBindVertexArray(vao);
      GL11.glDrawArrays(5, 0, 4);
      GL30.glBindVertexArray(previousVao);
      shader.unbind();
      if (secondaryTextureBound) {
         GlStateManager._activeTexture(UNBIND_SECONDARY_TEXTURE_UNIT);
         GlStateManager._bindTexture(0);
         GlStateManager._activeTexture(UNBIND_RESTORE_TEXTURE_UNIT);
         secondaryTextureBound = false;
      }

      GlStateManager._bindTexture(0);
      GlStateManager._enableCull();
   }

   private static boolean captureFrozenTexture() {
      RenderTarget mainTarget = Minecraft.getInstance().getMainRenderTarget();
      if (mainTarget.width == snapshotWidth && mainTarget.height == snapshotHeight) {
         GlStateManager._activeTexture(FROZEN_TEXTURE_UNIT);
         if (frozenTexture == 0 || frozenWidth != snapshotWidth || frozenHeight != snapshotHeight) {
            if (frozenTexture != 0) {
               TextureUtil.releaseTextureId(frozenTexture);
            }

            frozenWidth = snapshotWidth;
            frozenHeight = snapshotHeight;
            frozenTexture = TextureUtil.generateTextureId();
            GlStateManager._bindTexture(0);
            GlStateManager._bindTexture(frozenTexture);
            configureTexture(false);
            TextureUtil.prepareImage(frozenTexture, 0, snapshotWidth, snapshotHeight);
         }

         int readFramebuffer = GL11.glGetInteger(READ_FRAMEBUFFER_BINDING);
         GlStateManager._glBindFramebuffer(FROZEN_READ_FRAMEBUFFER_TARGET, mainTarget.frameBufferId);
         GlStateManager._bindTexture(0);
         GlStateManager._bindTexture(frozenTexture);
         GL11.glCopyTexSubImage2D(3553, 0, 0, 0, 0, 0, snapshotWidth, snapshotHeight);
         GlStateManager._bindTexture(0);
         GlStateManager._glBindFramebuffer(FROZEN_RESTORE_FRAMEBUFFER_TARGET, readFramebuffer);
         return true;
      } else {
         return false;
      }
   }

   public static boolean isViewCaptured() {
      return viewCaptured;
   }

   public static void renderOverlayTransition() {
      renderTransition(true);
   }

   public static void renderLoadingTransition(GuiGraphics graphics) {
      if (coveringMenu) {
         long nowMillis = Util.getMillis();
         if ((!viewCaptured || !sg.MenuWorldManager.isIntroReleasedAndRevealed()) && !(Minecraft.getInstance().getOverlay() instanceof LoadingOverlay)) {
            if (nowMillis - transitionStartMillis > LOADING_TIMEOUT_MILLIS) {
               coveringMenu = false;
               transitionArmed = false;
               sg.MenuWorldManager.releaseIntro();
            } else {
               boolean menuReady = sg.MenuWorldManager.isReadyAndRevealed();
               float statusVisibility = Mth.clamp(
                  spring.update(!menuReady && nowMillis - transitionStartMillis > LOADING_STATUS_DELAY_MILLIS ? 1.0F : 0.0F), 0.0F, 1.0F
               );
               advanceAnimation();
               if (menuReady && statusVisibility < STATUS_RELEASE_VISIBILITY_THRESHOLD && animationMillis >= MIN_RETURN_ANIMATION_MILLIS) {
                  sg.MenuWorldManager.releaseIntro();
               }

               Minecraft.getInstance().getMainRenderTarget().bindWrite(true);
               renderSnapshotComposite(true, 0.0F);
               GlStateManager._depthMask(true);
               GlStateManager._enableDepthTest();
               RenderSystem.defaultBlendFunc();
               if (statusVisibility > MIN_STATUS_DRAW_ALPHA) {
                  renderLoadingStatus(graphics, statusVisibility, nowMillis);
               }
            }
         } else {
            coveringMenu = false;
         }
      }
   }

   private static void bindSecondaryTexture(int textureId) {
      GlStateManager._activeTexture(SECONDARY_TEXTURE_UNIT);
      GlStateManager._bindTexture(0);
      GlStateManager._bindTexture(textureId);
      GlStateManager._activeTexture(SECONDARY_RESTORE_TEXTURE_UNIT);
      shader.setUniformInt(SECONDARY_WORLD_UNIFORM, 1);
      secondaryTextureBound = true;
   }

   private static int mipLevels(int width, int height) {
      return Math.min(8, 31 - Integer.numberOfLeadingZeros(Math.max(1, Math.min(width, height))));
   }

   public static void close() {
      if (snapshotTexture != 0) {
         TextureUtil.releaseTextureId(snapshotTexture);
         snapshotTexture = 0;
      }

      if (frozenTexture != 0) {
         TextureUtil.releaseTextureId(frozenTexture);
         frozenTexture = 0;
      }

      if (currentTexture != 0) {
         TextureUtil.releaseTextureId(currentTexture);
         currentTexture = 0;
      }

      if (vbo != 0) {
         GL15.glDeleteBuffers(vbo);
         vbo = 0;
      }

      if (vao != 0) {
         GL30.glDeleteVertexArrays(vao);
         vao = 0;
      }

      if (shader != null) {
         shader.close();
         shader = null;
      }

      if (quadData != null) {
         MemoryUtil.memFree(quadData);
         quadData = null;
      }

      snapshotWidth = 0;
      snapshotHeight = 0;
      snapshotMipLevels = 0;
      snapshotNeedsMipmaps = false;
      frozenWidth = 0;
      frozenHeight = 0;
      currentWidth = 0;
      currentHeight = 0;
      frozenTextureCaptured = false;
      returningFromWorld = false;
      coveringMenu = false;
      transitionArmed = false;
      viewCaptured = false;
      matricesCaptured = false;
   }

   private static float smootherstep(float progress) {
      float clampedProgress = Mth.clamp(progress, 0.0F, 1.0F);
      return clampedProgress
         * clampedProgress
         * clampedProgress
         * (clampedProgress * (clampedProgress * SMOOTHERSTEP_QUINTIC_COEFFICIENT - SMOOTHERSTEP_QUARTIC_COEFFICIENT) + SMOOTHERSTEP_CUBIC_COEFFICIENT);
   }

   private static void advanceAnimation() {
      long nowMillis = Util.getMillis();
      if (lastAnimationMillis >= 0L) {
         animationMillis = animationMillis + Math.min(MAX_ANIMATION_STEP_MILLIS, Math.max(0L, nowMillis - lastAnimationMillis));
      }

      lastAnimationMillis = nowMillis;
   }

   public static void capturePausedWorld() {
      Minecraft minecraft = Minecraft.getInstance();
      if (!coveringMenu && minecraft.level != null && !sg.MenuWorldManager.isRenderingMenuWorld() && minecraft.screen instanceof PauseScreen) {
         captureSnapshot(minecraft);
         snapshotMillis = Util.getMillis();
      }
   }

   public static void renderWorldTransition() {
      renderTransition(false);
   }

   private static void captureCurrentTexture(RenderTarget target) {
      GlStateManager._activeTexture(CURRENT_TEXTURE_UNIT);
      if (currentTexture == 0 || currentWidth != target.width || currentHeight != target.height) {
         if (currentTexture != 0) {
            TextureUtil.releaseTextureId(currentTexture);
         }

         currentWidth = target.width;
         currentHeight = target.height;
         currentTexture = TextureUtil.generateTextureId();
         GlStateManager._bindTexture(0);
         GlStateManager._bindTexture(currentTexture);
         configureTexture(true);
         TextureUtil.prepareImage(currentTexture, mipLevels(currentWidth, currentHeight), currentWidth, currentHeight);
      }

      GlStateManager._glBindFramebuffer(CURRENT_READ_FRAMEBUFFER_TARGET, target.frameBufferId);
      GlStateManager._bindTexture(0);
      GlStateManager._bindTexture(currentTexture);
      GL11.glCopyTexSubImage2D(3553, 0, 0, 0, 0, 0, currentWidth, currentHeight);
      GL30.glGenerateMipmap(3553);
      GlStateManager._bindTexture(0);
      target.bindWrite(false);
   }

   public static void captureLoadingOverlay() {
      Minecraft minecraft = Minecraft.getInstance();
      if (!sg.MenuWorldManager.isIntroReleasedAndRevealed() && minecraft.getOverlay() instanceof LoadingOverlay) {
         captureSnapshot(minecraft);
         transitionArmed = true;
         returningFromWorld = false;
         zoom = 1.0F;
         prewarmShader();
      }
   }

   private static void renderTransition(boolean screenSpace) {
      if (transitionArmed && viewCaptured && matricesCaptured && !sg.MenuWorldManager.isIntroHeld()) {
         float introProgress = sg.MenuWorldManager.introProgress();
         if (!(introProgress >= 1.0F) && (!returningFromWorld || !(introProgress >= RETURN_TRANSITION_END_PROGRESS))) {
            if (!returningFromWorld) {
               renderLoadingOverlayComposite(screenSpace, introProgress);
            } else if (screenSpace) {
               advanceAnimation();
               renderSnapshotComposite(false, introProgress);
            }
         } else {
            close();
         }
      }
   }

   private MenuWorldTransitionRenderer() {
   }

   private static void generateSnapshotMipmaps() {
      if (snapshotNeedsMipmaps && snapshotTexture != 0) {
         GlStateManager._bindTexture(0);
         GlStateManager._bindTexture(snapshotTexture);
         GL30.glGenerateMipmap(3553);
         GlStateManager._bindTexture(0);
         snapshotNeedsMipmaps = false;
      }
   }
}
