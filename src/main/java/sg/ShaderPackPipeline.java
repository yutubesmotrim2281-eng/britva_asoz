package sg;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import com.mojang.logging.LogUtils;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderProgram;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL42;
import org.slf4j.Logger;

final class ShaderPackPipeline implements AutoCloseable {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final String не = "britva:primary";
   private static final boolean SHADER_DIAGNOSTICS_ENABLED = Boolean.getBoolean(sg.ShaderPackPipeline.SHADER_DIAGNOSTICS_PROPERTY);
   private static final String ни = "#version 330 core\nin vec3 Position;\nin vec2 UV0;\nout vec2 iris_uv;\nvoid main() { gl_Position = vec4(Position.xy * 2.0 - 1.0, 0.0, 1.0); iris_uv = UV0; }\n";
   private static final String н诶 = "#version 330 core\nuniform sampler2D colortex0;\nin vec2 iris_uv;\nout vec4 iris_color;\nvoid main() { iris_color = vec4(texture(colortex0, iris_uv).rgb, 1.0); }\n";
   private final sg.ShaderPackDefinition pack;
   private final sg.ShaderFrameState frame;
   private final sg.ShaderPackUniformContext uniforms;
   private final sg.ShaderPackTextures textures;
   private final sg.ShaderPackImageResources images;
   private final sg.ShaderPackImageResources.ShaderStorageBuffers buffers;
   private final Map<String, sg.ShaderPackProgram.ImageSource> imageSources = new LinkedHashMap<>();
   private final Map<String, List<List<sg.ShaderPackComputeProgram>>> computePrograms = new LinkedHashMap<>();
   private final List<sg.ShaderPackComputeProgram> setupComputePrograms = new ArrayList<>();
   private final sg.ShaderRenderTargets renderTargets;
   private final sg.ShaderShadowTargets shadowTargets;
   private final sg.UnitQuadMesh fullscreenQuad;
   private final Map<String, sg.ShaderPackProgram.Sampler> gbuffersSamplers = new LinkedHashMap<>();
   private final Map<String, sg.ShaderPackProgram.Sampler> compositeSamplers = new LinkedHashMap<>();
   private final Map<String, sg.ShaderPackProgram.Sampler> deferredSamplers = new LinkedHashMap<>();
   private final Map<String, sg.ShaderPackProgram.Sampler> prepareSamplers = new LinkedHashMap<>();
   private final List<sg.ShaderPackProgram> preparePrograms = new ArrayList<>();
   private final Map<String, Map<String, sg.ShaderPackProgram.Sampler>> inputSamplers = new HashMap<>();
   private final Map<String, Map<String, sg.ShaderPackProgram.Sampler>> stageSamplers = new LinkedHashMap<>();
   private final Map<String, Set<Integer>> stageWriteBuffers = new LinkedHashMap<>();
   private final Map<String, int[]> frameProgramSelections = new LinkedHashMap<>();
   private final Map<String, int[]> totalProgramSelections = new LinkedHashMap<>();
   private final Map<sg.ShaderPackPipeline.ProgramVariant, sg.ShaderPackProgram> compiledVariants = new HashMap<>();
   private final Map<sg.ShaderPackPipeline.ProgramVariant, sg.ShaderPackProgram.PendingCompilation> pendingVariants = new LinkedHashMap<>();
   private List<sg.ShaderPackProgram.PendingCompilation> pendingPrepare = List.of();
   private List<sg.ShaderPackProgram.PendingCompilation> pendingDeferred = List.of();
   private List<sg.ShaderPackProgram.PendingCompilation> pendingComposite = List.of();
   private sg.ShaderPackProgram.PendingCompilation pendingFinal;
   private final List<sg.ShaderPackProgram> deferredPrograms = new ArrayList<>();
   private final List<sg.ShaderPackProgram> compositePrograms = new ArrayList<>();
   private final Set<String> errors = new LinkedHashSet<>();
   private final List<String> newErrors = new ArrayList<>();
   private sg.ShaderPackProgram finalProgram;
   private int renderStage = 0;
   private boolean frameActive;
   private boolean shadowPass;
   private boolean deferredComplete;
   private boolean handPass;
   private int mainFramebuffer;
   private boolean scaledViewport;
   private int uniformFrame;
   private static final boolean STAGE_TIMING_ENABLED = Boolean.getBoolean(sg.ShaderPackPipeline.STAGE_TIMING_PROPERTY);
   private static final boolean SHADOW_DISTANCE_CULLING_DISABLED = Boolean.getBoolean(sg.ShaderPackPipeline.SHADOW_DISTANCE_CULLING_DISABLED_PROPERTY);
   private final Map<String, long[]> stageTimings = new LinkedHashMap<>();
   private long stageStartNanos;
   private String timedStage;
   private int timedFrames;
   static final List<sg.ShaderPackPipeline.PrewarmVariant> PREWARM_VARIANTS = List.of(
      new sg.ShaderPackPipeline.PrewarmVariant(sg.ShaderRenderKey.TERRAIN_SOLID, sg.ShaderPackVertexFormats.TERRAIN),
      new sg.ShaderPackPipeline.PrewarmVariant(sg.ShaderRenderKey.TERRAIN_CUTOUT, sg.ShaderPackVertexFormats.TERRAIN),
      new sg.ShaderPackPipeline.PrewarmVariant(sg.ShaderRenderKey.TERRAIN_TRANSLUCENT, sg.ShaderPackVertexFormats.TERRAIN),
      new sg.ShaderPackPipeline.PrewarmVariant(sg.ShaderRenderKey.CRUMBLING, sg.ShaderPackVertexFormats.TERRAIN),
      new sg.ShaderPackPipeline.PrewarmVariant(sg.ShaderRenderKey.ENTITIES_SOLID, com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY),
      new sg.ShaderPackPipeline.PrewarmVariant(sg.ShaderRenderKey.ENTITIES_CUTOUT, com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY),
      new sg.ShaderPackPipeline.PrewarmVariant(sg.ShaderRenderKey.ENTITIES_TRANSLUCENT, com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY),
      new sg.ShaderPackPipeline.PrewarmVariant(sg.ShaderRenderKey.ENTITIES_EYES, com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY),
      new sg.ShaderPackPipeline.PrewarmVariant(sg.ShaderRenderKey.BLOCK_ENTITY, com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY),
      new sg.ShaderPackPipeline.PrewarmVariant(sg.ShaderRenderKey.BE_TRANSLUCENT, com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY),
      new sg.ShaderPackPipeline.PrewarmVariant(sg.ShaderRenderKey.HAND_CUTOUT, com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY),
      new sg.ShaderPackPipeline.PrewarmVariant(sg.ShaderRenderKey.HAND_TRANSLUCENT, com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY),
      new sg.ShaderPackPipeline.PrewarmVariant(sg.ShaderRenderKey.PARTICLES, com.mojang.blaze3d.vertex.DefaultVertexFormat.PARTICLE),
      new sg.ShaderPackPipeline.PrewarmVariant(sg.ShaderRenderKey.WEATHER, com.mojang.blaze3d.vertex.DefaultVertexFormat.PARTICLE),
      new sg.ShaderPackPipeline.PrewarmVariant(sg.ShaderRenderKey.SKY_BASIC, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION),
      new sg.ShaderPackPipeline.PrewarmVariant(sg.ShaderRenderKey.SKY_BASIC_COLOR, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR),
      new sg.ShaderPackPipeline.PrewarmVariant(sg.ShaderRenderKey.SKY_TEXTURED, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX),
      new sg.ShaderPackPipeline.PrewarmVariant(sg.ShaderRenderKey.SKY_TEXTURED_COLOR, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR),
      new sg.ShaderPackPipeline.PrewarmVariant(sg.ShaderRenderKey.CLOUDS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR),
      new sg.ShaderPackPipeline.PrewarmVariant(sg.ShaderRenderKey.LINES, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR_NORMAL),
      new sg.ShaderPackPipeline.PrewarmVariant(sg.ShaderRenderKey.GLINT, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX),
      new sg.ShaderPackPipeline.PrewarmVariant(sg.ShaderRenderKey.TEXT, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP),
      new sg.ShaderPackPipeline.PrewarmVariant(sg.ShaderRenderKey.TEXT_BE, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP),
      new sg.ShaderPackPipeline.PrewarmVariant(sg.ShaderRenderKey.TEXT_BG, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR_LIGHTMAP),
      new sg.ShaderPackPipeline.PrewarmVariant(sg.ShaderRenderKey.BEACON, com.mojang.blaze3d.vertex.DefaultVertexFormat.BLOCK),
      new sg.ShaderPackPipeline.PrewarmVariant(sg.ShaderRenderKey.SHADOW_TERRAIN_SOLID, sg.ShaderPackVertexFormats.TERRAIN),
      new sg.ShaderPackPipeline.PrewarmVariant(sg.ShaderRenderKey.SHADOW_TERRAIN_CUTOUT, sg.ShaderPackVertexFormats.TERRAIN),
      new sg.ShaderPackPipeline.PrewarmVariant(sg.ShaderRenderKey.SHADOW_TRANSLUCENT, sg.ShaderPackVertexFormats.TERRAIN),
      new sg.ShaderPackPipeline.PrewarmVariant(sg.ShaderRenderKey.SHADOW_ENTITIES_CUTOUT, com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY),
      new sg.ShaderPackPipeline.PrewarmVariant(sg.ShaderRenderKey.SHADOW_TEXT, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP),
      new sg.ShaderPackPipeline.PrewarmVariant(sg.ShaderRenderKey.SHADOW_TEXT_BG, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR_LIGHTMAP)
   );
   private boolean glowingEntity;
   private boolean handDepthCopied;
   private FloatBuffer centerDepthBuffer;
   private boolean lateHandPass;
   static int translucentPassDispatchCount;
   static int skippedTranslucentPassCount;
   static int missingDeferredParticleRendererCount;
   private int checkedFrames;
   private String checkedStage;
   private static final String PIPELINE_BUILD_GL_ERROR_WARNING = "ошибка GL 0x{} на шаге сборки: {}";
   private static final String PIPELINE_BUILD_ENTRY_CHECKPOINT = "вход в сборку";
   private static final String PACK_IMAGES_BUILD_CHECKPOINT = "образы пака";
   private static final String STORAGE_BUFFERS_BUILD_CHECKPOINT = "буферы SSBO";
   private static final String RENDER_TARGETS_BUILD_CHECKPOINT = "цели отрисовки";
   private static final String SHADOW_TARGETS_BUILD_CHECKPOINT = "цели теней";
   private static final String FULLSCREEN_QUAD_BUILD_CHECKPOINT = "полноэкранный квад";
   private static final String IMAGE_SOURCES_BUILD_CHECKPOINT = "создание образов";
   private static final String PREPARE_COMPILATION_STAGE = "prepare";
   private static final String DEFERRED_COMPILATION_STAGE = "deferred";
   private static final String COMPOSITE_COMPILATION_STAGE = "composite";
   private static final String FINAL_COMPILATION_SAMPLER_STAGE = "composite";
   private static final String COMPUTE_PROGRAM_BUILD_CHECKPOINT = "связка компьют-программ";
   private static final String COMPILATION_QUEUE_TIMING_MESSAGE = "Шейдерпак {}: очередь из {} программ отдана драйверу за {} мс";
   private static final long QUEUE_NANOSECONDS_PER_MILLISECOND = 1000000L;
   private static final String SETUP_MEMORY_BARRIER_CHECKPOINT = "барьер после setup";
   private static final String PIPELINE_BUILD_EXIT_CHECKPOINT = "конец сборки";
   private static final String DISABLED_IMAGE_SAMPLER_TOKEN = "none";
   private static final String SETUP_COMPUTE_SAMPLER_STAGE = "setup";
   private static final String SETUP_COMPUTE_PRIMARY_SAMPLER_NAME = "britva:primary";
   private static final String ROOT_DIMENSION_IDENTITY_LABEL = "корень";
   private static final String GBUFFER_PRIMARY_SAMPLER_NAME = "britva:primary";
   private static final String GBUFFER_GTEXTURE_SAMPLER_NAME = "gtexture";
   private static final String GBUFFER_TEX_SAMPLER_NAME = "tex";
   private static final String GBUFFER_TEXTURE_SAMPLER_NAME = "texture";
   private static final String GBUFFER_LIGHTMAP_SAMPLER_NAME = "lightmap";
   private static final String GBUFFER_OVERLAY_SAMPLER_NAME = "iris_overlay";
   private static final String GBUFFER_NORMAL_SAMPLER_NAME = "normals";
   private static final String GBUFFER_SPECULAR_SAMPLER_NAME = "specular";
   private static final String COMPOSITE_PRIMARY_COLOR_SAMPLER_KEY = "colortex0";
   private static final String COMPOSITE_PRIMARY_ALIAS_KEY = "britva:primary";
   private static final String COMPOSITE_GTEXTURE_ALIAS_KEY = "gtexture";
   private static final String COMPOSITE_TEX_ALIAS_KEY = "tex";
   private static final String GBUFFER_TEXTURE_STAGE = "gbuffers";
   private static final String PREPARE_TEXTURE_STAGE = "prepare";
   private static final String DEFERRED_TEXTURE_STAGE = "deferred";
   private static final String COMPOSITE_TEXTURE_STAGE = "composite";
   private static final String GBUFFER_CUSTOM_TEXTURE_STAGE = "gbuffers";
   private static final String TEXTURE_INPUT_CACHE_TOKEN = "t";
   private static final String LIGHT_INPUT_CACHE_TOKEN = "l";
   private static final String OVERLAY_INPUT_CACHE_TOKEN = "o";
   private static final String PRIMARY_SHADOW_DEPTH_SAMPLER_NAME = "shadowtex0";
   private static final String SHADOW_DEPTH_ALIAS_SAMPLER_NAME = "shadow";
   private static final String SHADOW_ALIAS_SOURCE_SAMPLER_KEY = "shadowtex0";
   private static final String WATER_SHADOW_ALIAS_SAMPLER_NAME = "watershadow";
   private static final String WATER_SHADOW_ALIAS_SOURCE_KEY = "shadowtex0";
   private static final String SECONDARY_SHADOW_DEPTH_SAMPLER_NAME = "shadowtex1";
   private static final String PRIMARY_SHADOW_COLOR_SAMPLER_NAME = "shadowcolor0";
   private static final String SHADOW_COLOR_ALIAS_SAMPLER_NAME = "shadowcolor";
   private static final String SHADOW_COLOR_ALIAS_SOURCE_KEY = "shadowcolor0";
   private static final String SECONDARY_SHADOW_COLOR_SAMPLER_NAME = "shadowcolor1";
   private static final String PRIMARY_DEPTH_SAMPLER_NAME = "depthtex0";
   private static final String GDEPTH_ALIAS_SAMPLER_NAME = "gdepthtex";
   private static final String GDEPTH_ALIAS_SOURCE_SAMPLER_KEY = "depthtex0";
   private static final String SECONDARY_DEPTH_SAMPLER_NAME = "depthtex1";
   private static final String HAND_DEPTH_SAMPLER_NAME = "depthtex2";
   private static final String NOISE_SAMPLER_NAME = "noisetex";
   private static final String STAGE_PRIMARY_COLOR_SAMPLER_KEY = "colortex0";
   private static final String STAGE_PRIMARY_ALIAS_KEY = "britva:primary";
   private static final String STAGE_GTEXTURE_ALIAS_KEY = "gtexture";
   private static final String STAGE_TEX_ALIAS_KEY = "tex";
   private static final String FULLSCREEN_PRIMARY_SAMPLER_NAME = "britva:primary";
   private static final String PREWARM_PRIMARY_SAMPLER_NAME = "britva:primary";
   private static final String PREPARE_PENDING_COMPILATION_STAGE = "prepare";
   private static final String DEFERRED_PENDING_COMPILATION_STAGE = "deferred";
   private static final String BUILTIN_FINAL_PROGRAM_NAME = "final (встроенный)";
   private static final String BUILTIN_FINAL_VERTEX_SOURCE = "#version 330 core\nin vec3 Position;\nin vec2 UV0;\nout vec2 iris_uv;\nvoid main() { gl_Position = vec4(Position.xy * 2.0 - 1.0, 0.0, 1.0); iris_uv = UV0; }\n";
   private static final String BUILTIN_FINAL_FRAGMENT_SOURCE = "#version 330 core\nuniform sampler2D colortex0;\nin vec2 iris_uv;\nout vec4 iris_color;\nvoid main() { iris_color = vec4(texture(colortex0, iris_uv).rgb, 1.0); }\n";
   private static final String BUILTIN_FINAL_DIRECTIVES_SOURCE = "#version 330 core\nuniform sampler2D colortex0;\nin vec2 iris_uv;\nout vec4 iris_color;\nvoid main() { iris_color = vec4(texture(colortex0, iris_uv).rgb, 1.0); }\n";
   private static final String BUILTIN_FINAL_PRIMARY_SAMPLER_NAME = "britva:primary";
   private static final String VARIANT_COMPILATION_TIMING_MESSAGE = "Шейдерпак {}: вариант {} [{}] собран по ходу за {} мс";
   private static final String MISSING_VARIANT_PROGRAM_LABEL = "—";
   private static final long VARIANT_NANOSECONDS_PER_MILLISECOND = 1000000L;
   private static final String VARIANT_PRIMARY_SAMPLER_NAME = "britva:primary";
   private static final String VANILLA_POSITION_ATTRIBUTE = "Position";
   private static final String VANILLA_COLOR_ATTRIBUTE = "Color";
   private static final String VANILLA_UV_ZERO_ATTRIBUTE = "UV0";
   private static final String VANILLA_UV_ONE_ATTRIBUTE = "UV1";
   private static final String VANILLA_UV_TWO_ATTRIBUTE = "UV2";
   private static final String VANILLA_NORMAL_ATTRIBUTE = "Normal";
   private static final String IRIS_POSITION_ATTRIBUTE = "iris_Position";
   private static final String IRIS_COLOR_ATTRIBUTE = "iris_Color";
   private static final String IRIS_UV_ZERO_ATTRIBUTE = "iris_UV0";
   private static final String IRIS_UV_ONE_ATTRIBUTE = "iris_UV1";
   private static final String IRIS_UV_TWO_ATTRIBUTE = "iris_UV2";
   private static final String IRIS_NORMAL_ATTRIBUTE = "iris_Normal";
   private static final String PACK_ERROR_WARNING = "Шейдерпак: {}";
   private static final String SHADOW_DISTANCE_CULLING_TRUE_TOKEN = "TRUE";
   private static final String LEVEL_RENDER_ENTRY_CHECKPOINT = "вход в beginLevel";
   private static final String PER_STAGE_TIMING_MESSAGE = "Шейдерпак {}: по стадиям — {}";
   private static final String UNIFORM_DUMP_FILENAME = "uniforms.txt";
   private static final String PROBLEM_DUMP_FILENAME = "problems.txt";
   private static final String PROBLEM_DUMP_LINE_SEPARATOR = "\n";
   private static final String FRAME_SELECTION_DUMP_FILENAME = "draws.txt";
   private static final String TOTAL_SELECTION_DUMP_PIPELINE_PREFIX = "конвейер ";
   private static final String TOTAL_SELECTION_DUMP_HEADER_SUFFIX = "; за весь прогон: выборов, из них без программы пака\n";
   private static final String TOTAL_SELECTION_DUMP_FILENAME = "draws_all.txt";
   private static final String GBUFFER_RENDER_TARGET_DUMP_PREFIX = "1_gbuffer";
   private static final String COMPOSITE_RENDER_TARGET_DUMP_PREFIX = "2_composite";
   private static final int END_FRAME_FRAMEBUFFER_BIND_TARGET = 36160;
   private static final String FINAL_PROGRAM_DUMP_KEY = "final";
   private static final String INITIAL_RENDER_TARGET_DUMP_PREFIX = "1";
   private static final String PRIMARY_DEPTH_DUMP_NAME = "depthtex0";
   private static final String SECONDARY_DEPTH_DUMP_NAME = "depthtex1";
   private static final String SHADOW_DEPTH_DUMP_NAME = "shadowtex0";
   private static final String SHADOW_COLOR_DUMP_NAME = "shadowcolor0";
   private static final float MINIMUM_CENTER_DEPTH_HALF_LIFE = 0.01F;
   private static final double CENTER_DEPTH_HALF_LIFE_DECAY_BASE = 0.5;
   private static final float CENTER_DEPTH_DECAY_FRAME_TIME_SCALE = 100.0F;
   private static final String BEFORE_DEFERRED_PARTICLES_CHECKPOINT = "перед частицами до deferred";
   private static final String AFTER_DEFERRED_PARTICLES_CHECKPOINT = "после частиц до deferred";
   private static final String BEFORE_DEFERRED_HAND_CHECKPOINT = "перед рукой до deferred";
   private static final String TRANSLUCENT_ENTRY_CHECKPOINT = "начало прозрачного";
   private static final String DEFERRED_FULLSCREEN_STAGE = "deferred";
   private static final String COMPOSITE_FULLSCREEN_STAGE = "composite";
   private static final String NO_TIMING_DATA_LABEL = "замера нет";
   private static final double TIMING_NANOSECONDS_PER_MILLISECOND = 1000000.0;
   private static final String TIMING_STAGE_SEPARATOR = "; ";
   private static final String TIMING_STAGE_FORMAT = "%s %.3f мс ×%.1f";
   private static final String TIMING_TOTAL_FORMAT = "кадров %d, всего %.3f мс: ";
   private static final String COMPUTE_DISPATCH_DISABLED_PROPERTY = "britva.shaders.nocompute";
   private static final String FINAL_TIMING_STAGE = "final";
   private static final int FINAL_FRAMEBUFFER_BIND_TARGET = 36160;
   private static final String BEFORE_SHADOW_RENDER_CHECKPOINT = "перед тенями";
   private static final String AFTER_SHADOW_RENDER_CHECKPOINT = "после теней";
   private static final String SHADOW_COMPOSITE_COMPUTE_STAGE = "shadowcomp";
   private static final String PREPARE_ENTRY_CHECKPOINT = "вход в prepare";
   private static final String PREPARE_COMPUTE_STAGE_KEY = "prepare";
   private static final String PREPARE_FULLSCREEN_STAGE = "prepare";
   private static final String SHADOW_TIMING_STAGE_LABEL = "тени";
   private static final double DISABLED_SHADOW_RENDER_DISTANCE = -1.0;
   private static final int MAIN_FRAMEBUFFER_BIND_TARGET = 36160;
   private static final int TEXTURE_BINDING_CLEAR_UNIT_BASE = 33984;
   private static final String TOTAL_SELECTION_KEY_SEPARATOR = ": ";
   private static final String TOTAL_SELECTION_COUNT_SEPARATOR = ", ";
   private static final String FRAME_SELECTION_KEY_SEPARATOR = ": ";
   private static final String FRAME_SELECTION_COUNT_SEPARATOR = ", ";
   private static final String DISABLED_GTEXTURE_SAMPLER_KEY = "gtexture";
   private static final String DISABLED_TEX_SAMPLER_KEY = "tex";
   private static final String DISABLED_TEXTURE_SAMPLER_KEY = "texture";
   private static final String DISABLED_GCOLOR_SAMPLER_KEY = "gcolor";
   private static final String DISABLED_COLORTEX_ZERO_SAMPLER_KEY = "colortex0";
   private static final String DISABLED_LIGHTMAP_SAMPLER_KEY = "lightmap";
   private static final String DISABLED_OVERLAY_SAMPLER_KEY = "iris_overlay";
   private static final String PREPARE_COMPUTE_SAMPLER_STAGE = "prepare";
   private static final String DEFERRED_COMPUTE_SAMPLER_STAGE = "deferred";
   private static final String SHADOW_COMPOSITE_COMPUTE_SAMPLER_STAGE = "shadowcomp";
   private static final String COMPUTE_PRIMARY_SAMPLER_NAME = "britva:primary";
   private static final String SHADER_DIAGNOSTICS_PROPERTY = "britva.shaders.check";
   private static final String STAGE_TIMING_PROPERTY = "britva.shaders.timing";
   private static final String SHADOW_DISTANCE_CULLING_DISABLED_PROPERTY = "britva.shaders.noshadowcull";

   int shadowResolution() {
      return this.shadowTargets.resolution();
   }

   sg.ShaderFrameState getFrame() {
      return this.frame;
   }

   private void runFullscreenStage(List<sg.ShaderPackProgram> programs, String stageName) {
      this.beginStage(stageName);
      this.finishStageCompilations(stageName);
      Map<Integer, Boolean> preFlips = this.pack.properties.bufferFlips.get(stageName + "_pre");
      if (preFlips != null) {
         preFlips.forEach((bufferIndex, flipEnabled) -> {
            if (flipEnabled && bufferIndex >= 0 && bufferIndex < 16) {
               this.renderTargets.flipColor(bufferIndex);
            }
         });
      }

      List<List<sg.ShaderPackComputeProgram>> computeStages = this.computePrograms.getOrDefault(stageName, List.of());
      int stageCount = Math.max(programs.size(), computeStages.size());

      for (int programIndex = 0; programIndex < stageCount; programIndex++) {
         if (this.dispatchComputePrograms(computeStages, programIndex)) {
            computeMemoryBarrier();
         }

         sg.ShaderPackProgram program = programIndex < programs.size()
            ? programs.get(programIndex)
            : null;
         if (program != null) {
            this.drawFullscreenProgram(program);
            this.flipProgramTargets(program, programIndex == 0 ? stageName : stageName + programIndex);
         }
      }

      GlStateManager._enableDepthTest();
      this.finishStage();
   }

   private void checkFrameGlError(String label) {
      if (SHADER_DIAGNOSTICS_ENABLED && this.checkedFrames < 4) {
         checkGlError(label);
      }
   }

   private void renderShadows(List<SectionRenderDispatcher.RenderSection> sections, Vec3 cameraPosition, Runnable entityRenderer) {
      sg.ShaderPackProperties properties = this.pack.properties;
      if (this.pack.findProgramWithFallback(sg.ShaderProgramId.SHADOW) != null && !Boolean.FALSE.equals(properties.shadowEnabled)) {
         boolean renderTerrain = !Boolean.FALSE.equals(properties.shadowTerrain);
         this.beginStage(SHADOW_TIMING_STAGE_LABEL);
         this.beginShadowPass();
         if (renderTerrain) {
            this.renderShadowTerrain(sections, cameraPosition, RenderType.solid(), sg.ShaderRenderKey.SHADOW_TERRAIN_SOLID);
            this.renderShadowTerrain(sections, cameraPosition, RenderType.cutoutMipped(), sg.ShaderRenderKey.SHADOW_TERRAIN_CUTOUT);
            this.renderShadowTerrain(sections, cameraPosition, RenderType.cutout(), sg.ShaderRenderKey.SHADOW_TERRAIN_CUTOUT);
         }

         this.renderShadowEntities(entityRenderer);
         this.shadowTargets.copyDepth();
         if (renderTerrain && !Boolean.FALSE.equals(properties.shadowTranslucent)) {
            this.renderShadowTerrain(sections, cameraPosition, RenderType.translucent(), sg.ShaderRenderKey.SHADOW_TRANSLUCENT);
         }

         this.endShadowPass();
         this.finishStage();
      }
   }

   private static String[] attributeLayout(VertexFormat format) {
      List<String> attributeNames = format.getElementAttributeNames();
      String[] layout = new String[attributeNames.size()];

      for (int attributeIndex = 0; attributeIndex < layout.length; attributeIndex++) {
         layout[attributeIndex] = switch ((String)attributeNames.get(attributeIndex)) {
            case VANILLA_POSITION_ATTRIBUTE -> IRIS_POSITION_ATTRIBUTE;
            case VANILLA_COLOR_ATTRIBUTE -> IRIS_COLOR_ATTRIBUTE;
            case VANILLA_UV_ZERO_ATTRIBUTE -> IRIS_UV_ZERO_ATTRIBUTE;
            case VANILLA_UV_ONE_ATTRIBUTE -> IRIS_UV_ONE_ATTRIBUTE;
            case VANILLA_UV_TWO_ATTRIBUTE -> IRIS_UV_TWO_ATTRIBUTE;
            case VANILLA_NORMAL_ATTRIBUTE -> IRIS_NORMAL_ATTRIBUTE;
            default -> (String)attributeNames.get(attributeIndex);
         };
      }

      return layout;
   }

   boolean writesRainDepth() {
      return sg.ShaderPackProperties.booleanOrDefault(this.pack.properties.rainDepth, false);
   }

   @Override
   public void close() {
      this.compiledVariants.values().forEach(program -> {
         if (program != null) {
            program.close();
         }
      });
      this.deferredPrograms.forEach(program -> {
         if (program != null) {
            program.close();
         }
      });
      this.compositePrograms.forEach(program -> {
         if (program != null) {
            program.close();
         }
      });
      this.preparePrograms.forEach(program -> {
         if (program != null) {
            program.close();
         }
      });
      this.computePrograms
         .values()
         .forEach(stagedPrograms -> stagedPrograms.forEach(computePrograms -> computePrograms.forEach(sg.ShaderPackComputeProgram::close)));
      this.setupComputePrograms.forEach(sg.ShaderPackComputeProgram::close);
      List<sg.ShaderPackProgram.PendingCompilation> pendingCompilations = new ArrayList<>(this.pendingVariants.values());
      pendingCompilations.addAll(this.pendingPrepare);
      pendingCompilations.addAll(this.pendingDeferred);
      pendingCompilations.addAll(this.pendingComposite);
      if (this.pendingFinal != null) {
         pendingCompilations.add(this.pendingFinal);
      }

      for (sg.ShaderPackProgram.PendingCompilation pendingCompilation : pendingCompilations) {
         try {
            pendingCompilation.finish().close();
         } catch (RuntimeException closeFailure) {
         }
      }

      this.pendingVariants.clear();
      if (this.finalProgram != null) {
         this.finalProgram.close();
      }

      this.fullscreenQuad.close();
      this.shadowTargets.close();
      this.renderTargets.close();
      this.textures.close();
      this.images.close();
      this.buffers.close();
   }

   private void finishStage() {
      if (SHADER_DIAGNOSTICS_ENABLED && this.checkedFrames < 4 && this.checkedStage != null) {
         checkGlError("после " + this.checkedStage);
         this.checkedStage = null;
      }

      if (STAGE_TIMING_ENABLED && this.timedStage != null) {
         long[] timings = this.stageTimings.computeIfAbsent(this.timedStage, unusedStageName -> new long[2]);
         timings[0] += System.nanoTime() - this.stageStartNanos;
         timings[1]++;
         this.timedStage = null;
      }
   }

   private static boolean outsideShadowDistance(BlockPos sectionOrigin, Vec3 cameraPosition, double distance) {
      double outsideX = Math.max(
         sectionOrigin.getX() - cameraPosition.x, cameraPosition.x - (sectionOrigin.getX() + 16)
      );
      double outsideZ = Math.max(
         sectionOrigin.getZ() - cameraPosition.z, cameraPosition.z - (sectionOrigin.getZ() + 16)
      );
      return outsideX > distance || outsideZ > distance;
   }

   boolean usesShadowDistanceCulling() {
      String shadowCulling = this.pack.properties.shadowCulling;
      return shadowCulling == null || SHADOW_DISTANCE_CULLING_TRUE_TOKEN.equals(shadowCulling);
   }

   boolean beginLateHandPass() {
      if (!this.frameActive) {
         return false;
      }

      if (!this.handDepthCopied) {
         this.renderTargets.copyDepth(2, this.mainFramebuffer);
         this.handDepthCopied = true;
      }

      this.updateCenterDepth();
      this.handPass = true;
      this.lateHandPass = true;
      this.setRenderStage(23);
      GlStateManager._enableBlend();
      GlStateManager._depthMask(true);
      GlStateManager._depthFunc(519);
      this.bindHandOrBasicTarget();
      return true;
   }

   private void recordProgramSelection(String programName, boolean hasPackProgram) {
      int[] frameCounts = this.frameProgramSelections.computeIfAbsent(programName, unusedProgramName -> new int[2]);
      int[] totalCounts = this.totalProgramSelections.computeIfAbsent(programName, unusedProgramName -> new int[2]);
      frameCounts[0]++;
      totalCounts[0]++;
      if (!hasPackProgram) {
         frameCounts[1]++;
         totalCounts[1]++;
      }
   }

   private void dumpRenderTargets(String prefix) {
      int width = this.renderTargets.width();
      int height = this.renderTargets.height();

      for (int bufferIndex = 0; bufferIndex < 16; bufferIndex++) {
         sg.ShaderBufferDumper.dumpColorTexture(
            prefix + "_colortex" + bufferIndex,
            this.renderTargets.currentColorTexture(bufferIndex),
            this.renderTargets.colorWidth(bufferIndex),
            this.renderTargets.colorHeight(bufferIndex)
         );
      }

      if (prefix.startsWith(INITIAL_RENDER_TARGET_DUMP_PREFIX)) {
         sg.ShaderBufferDumper.dumpDepthTexture(PRIMARY_DEPTH_DUMP_NAME, this.renderTargets.depthTexture(0), width, height);
         sg.ShaderBufferDumper.dumpDepthTexture(SECONDARY_DEPTH_DUMP_NAME, this.renderTargets.depthTexture(1), width, height);
         int shadowResolution = this.shadowTargets.resolution();
         sg.ShaderBufferDumper.dumpDepthTexture(SHADOW_DEPTH_DUMP_NAME, this.shadowTargets.depthTexture(0, true), shadowResolution, shadowResolution);
         sg.ShaderBufferDumper.dumpColorTexture(SHADOW_COLOR_DUMP_NAME, this.shadowTargets.colorTexture(0, true), shadowResolution, shadowResolution);
      }
   }

   boolean isFrameActive() {
      return this.frameActive;
   }

   private sg.ShaderPackProgram finishCompilation(sg.ShaderPackProgram.PendingCompilation pendingCompilation) {
      try {
         return pendingCompilation.finish();
      } catch (RuntimeException compilationFailure) {
         this.reportError(compilationFailure.getMessage());
         return null;
      }
   }

   private void registerShadowSamplers() {
      Map<String, sg.ShaderPackProgram.Sampler> shadowSamplers = new LinkedHashMap<>();
      shadowSamplers.put(PRIMARY_SHADOW_DEPTH_SAMPLER_NAME, sg.ShaderPackProgram.Sampler.shadow(() -> this.shadowTargets.depthTexture(0, true)));
      shadowSamplers.put(SHADOW_DEPTH_ALIAS_SAMPLER_NAME, shadowSamplers.get(SHADOW_ALIAS_SOURCE_SAMPLER_KEY));
      shadowSamplers.put(WATER_SHADOW_ALIAS_SAMPLER_NAME, shadowSamplers.get(WATER_SHADOW_ALIAS_SOURCE_KEY));
      shadowSamplers.put(SECONDARY_SHADOW_DEPTH_SAMPLER_NAME, sg.ShaderPackProgram.Sampler.shadow(() -> this.shadowTargets.depthTexture(1, true)));
      shadowSamplers.put(PRIMARY_SHADOW_COLOR_SAMPLER_NAME, sg.ShaderPackProgram.Sampler.shadow(() -> this.shadowTargets.colorTexture(0, true)));
      shadowSamplers.put(SHADOW_COLOR_ALIAS_SAMPLER_NAME, shadowSamplers.get(SHADOW_COLOR_ALIAS_SOURCE_KEY));
      shadowSamplers.put(SECONDARY_SHADOW_COLOR_SAMPLER_NAME, sg.ShaderPackProgram.Sampler.shadow(() -> this.shadowTargets.colorTexture(1, true)));
      shadowSamplers.put(PRIMARY_DEPTH_SAMPLER_NAME, sg.ShaderPackProgram.Sampler.of(() -> this.renderTargets.depthTexture(0)));
      shadowSamplers.put(GDEPTH_ALIAS_SAMPLER_NAME, shadowSamplers.get(GDEPTH_ALIAS_SOURCE_SAMPLER_KEY));
      shadowSamplers.put(SECONDARY_DEPTH_SAMPLER_NAME, sg.ShaderPackProgram.Sampler.of(() -> this.renderTargets.depthTexture(1)));
      shadowSamplers.put(HAND_DEPTH_SAMPLER_NAME, sg.ShaderPackProgram.Sampler.of(() -> this.renderTargets.depthTexture(2)));
      shadowSamplers.put(NOISE_SAMPLER_NAME, sg.ShaderPackProgram.Sampler.of(() -> this.textures.noiseTexture(this.pack)));
      this.gbuffersSamplers.putAll(shadowSamplers);
      this.compositeSamplers.putAll(shadowSamplers);
      this.deferredSamplers.putAll(shadowSamplers);
      this.prepareSamplers.putAll(shadowSamplers);
   }

   private void registerSamplers() {
      sg.ShaderPackProgram.Sampler primarySampler = sg.ShaderPackProgram.Sampler.of(() -> RenderSystem.getShaderTexture(0));
      this.registerGbuffersSampler(GBUFFER_PRIMARY_SAMPLER_NAME, primarySampler);
      this.registerGbuffersSampler(GBUFFER_GTEXTURE_SAMPLER_NAME, primarySampler);
      this.registerGbuffersSampler(GBUFFER_TEX_SAMPLER_NAME, primarySampler);
      this.registerGbuffersSampler(GBUFFER_TEXTURE_SAMPLER_NAME, primarySampler);
      this.registerGbuffersSampler(GBUFFER_LIGHTMAP_SAMPLER_NAME, sg.ShaderPackProgram.Sampler.of(sg.ShaderPackPipeline::lightmapTexture));
      this.registerGbuffersSampler(GBUFFER_OVERLAY_SAMPLER_NAME, sg.ShaderPackProgram.Sampler.of(sg.ShaderPackPipeline::overlayTexture));
      this.registerGbuffersSampler(GBUFFER_NORMAL_SAMPLER_NAME, sg.ShaderPackProgram.Sampler.of(() -> sg.MaterialTextureMaps.normalTextureOrDefault(this.textures.flatNormalTexture)));
      this.registerGbuffersSampler(GBUFFER_SPECULAR_SAMPLER_NAME, sg.ShaderPackProgram.Sampler.of(() -> sg.MaterialTextureMaps.specularTextureOrDefault(this.textures.transparentTexture)));
      this.registerShadowSamplers();

      for (int bufferIndex = 0; bufferIndex < 16; bufferIndex++) {
         int capturedBufferIndex = bufferIndex;
         sg.ShaderPackProgram.Sampler colorSampler = sg.ShaderPackProgram.Sampler.of(() -> this.renderTargets.currentColorTexture(capturedBufferIndex));
         this.compositeSamplers.put("colortex" + bufferIndex, colorSampler);
         this.deferredSamplers.put("colortex" + bufferIndex, colorSampler);
         this.prepareSamplers.put("colortex" + bufferIndex, colorSampler);
         if (bufferIndex >= 4) {
            this.gbuffersSamplers.put("colortex" + bufferIndex, colorSampler);
         }

         if (bufferIndex < sg.ShaderPackDirectives.COLOR_BUFFER_ALIASES.length) {
            this.compositeSamplers.put(sg.ShaderPackDirectives.COLOR_BUFFER_ALIASES[bufferIndex], colorSampler);
            this.deferredSamplers.put(sg.ShaderPackDirectives.COLOR_BUFFER_ALIASES[bufferIndex], colorSampler);
            this.prepareSamplers.put(sg.ShaderPackDirectives.COLOR_BUFFER_ALIASES[bufferIndex], colorSampler);
            if (bufferIndex >= 4) {
               this.gbuffersSamplers.put(sg.ShaderPackDirectives.COLOR_BUFFER_ALIASES[bufferIndex], colorSampler);
            }
         }
      }

      sg.ShaderPackProgram.Sampler colortex0Sampler = this.compositeSamplers.get(COMPOSITE_PRIMARY_COLOR_SAMPLER_KEY);

      for (Map<String, sg.ShaderPackProgram.Sampler> samplerMap : List.of(this.compositeSamplers, this.deferredSamplers, this.prepareSamplers)) {
         samplerMap.put(COMPOSITE_PRIMARY_ALIAS_KEY, colortex0Sampler);
         samplerMap.put(COMPOSITE_GTEXTURE_ALIAS_KEY, colortex0Sampler);
         samplerMap.put(COMPOSITE_TEX_ALIAS_KEY, colortex0Sampler);
      }

      this.loadStageTextures(GBUFFER_TEXTURE_STAGE);
      this.loadStageTextures(PREPARE_TEXTURE_STAGE);
      this.loadStageTextures(DEFERRED_TEXTURE_STAGE);
      this.loadStageTextures(COMPOSITE_TEXTURE_STAGE);
      this.loadCustomTextures();
      this.gbuffersSamplers.putAll(this.stageSamplers.getOrDefault(GBUFFER_CUSTOM_TEXTURE_STAGE, Map.of()));
   }

   private void compileComputePrograms() {
      this.pack
         .computePrograms
         .forEach(
            (stageName, sourceGroups) -> {
               Map<String, sg.ShaderPackProgram.Sampler> baseSamplers = switch (stageName) {
                  case PREPARE_COMPUTE_SAMPLER_STAGE -> this.prepareSamplers;
                  case DEFERRED_COMPUTE_SAMPLER_STAGE -> this.deferredSamplers;
                  case SHADOW_COMPOSITE_COMPUTE_SAMPLER_STAGE -> this.gbuffersSamplers;
                  default -> this.compositeSamplers;
               };
               Map<String, sg.ShaderPackProgram.Sampler> computeSamplers = this.stageSamplers(baseSamplers, stageName, true);
               List<List<sg.ShaderPackComputeProgram>> compiledGroups = new ArrayList<>();

               for (List<sg.ComputeProgramSource> sourceGroup : sourceGroups) {
                  List<sg.ShaderPackComputeProgram> compiledGroup = new ArrayList<>();

                  for (sg.ComputeProgramSource source : sourceGroup) {
                     try {
                        compiledGroup.add(
                           sg.ShaderPackComputeProgram.compile(source, computeSamplers, COMPUTE_PRIMARY_SAMPLER_NAME, this.uniforms.getUniformStore(), this)
                        );
                     } catch (RuntimeException compilationFailure) {
                        this.reportError(compilationFailure.getMessage());
                     }
                  }

                  compiledGroups.add(compiledGroup);
               }

               this.computePrograms.put(stageName, compiledGroups);
            }
         );

      for (sg.ComputeProgramSource source : this.pack.setupComputePrograms) {
         try {
            this.setupComputePrograms.add(sg.ShaderPackComputeProgram.compile(source, this.stageSamplers(this.compositeSamplers, SETUP_COMPUTE_SAMPLER_STAGE, true), SETUP_COMPUTE_PRIMARY_SAMPLER_NAME, this.uniforms.getUniformStore(), this));
         } catch (RuntimeException compilationFailure) {
            this.reportError(compilationFailure.getMessage());
         }
      }
   }

   private List<sg.ShaderPackProgram.PendingCompilation> beginFullscreenCompilations(
      List<sg.ShaderProgramSource> sources, String stageName, Map<String, sg.ShaderPackProgram.Sampler> samplers
   ) {
      List<sg.ShaderPackProgram.PendingCompilation> pendingCompilations = new ArrayList<>();

      for (int programIndex = 0; programIndex < sources.size(); programIndex++) {
         sg.ShaderProgramSource source = sources.get(programIndex);
         pendingCompilations.add(
            source == null
               ? null
               : this.beginFullscreenCompilation(source, this.stageSamplers(samplers, stageName, false), false)
         );
         this.collectStageWriteBuffers(
            source,
            stageName,
            programIndex == 0 ? stageName : stageName + programIndex
         );
      }

      return pendingCompilations;
   }

   private void bindHandOrBasicTarget() {
      if (this.lateHandPass) {
         this.renderTargets.depthOnlyFramebuffer().bind();
         this.applyScaledViewport();
      } else {
         sg.ShaderProgramSource basicSource = this.pack.findProgramWithFallback(sg.ShaderProgramId.BASIC);
         this.renderTargets.framebuffer(basicSource == null ? new int[]{0} : basicSource.directives.drawBuffers).bind();
         this.applyScaledViewport();
      }
   }

   private void reportError(String message) {
      if (message != null && this.errors.add(message)) {
         LOGGER.warn(PACK_ERROR_WARNING, message);
         this.newErrors.add(message);
      }
   }

   int blockId(BlockState state) {
      return this.pack.blockIds.getId(state);
   }

   void resetWorldHistory() {
      this.renderTargets.invalidateSize();
      this.frame.resetHistory();
   }

   private void loadCustomTextures() {
      Map<String, String> customTextures = new LinkedHashMap<>();

      for (sg.ShaderPackProperties.RawTexture rawTexture : this.pack.properties.rawTextures) {
         customTextures.put(rawTexture.name(), rawTexture.value());
      }

      customTextures.putAll(this.pack.properties.customTextures);
      customTextures.forEach(
         (samplerName, texturePath) -> {
            sg.ShaderPackTextures.Loaded loadedTexture = this.textures.load(this.pack.resources, texturePath);
            if (loadedTexture == null) {
               this.reportError("текстура " + samplerName + ": не загрузилась " + texturePath);
            } else {
               sg.ShaderPackProgram.Sampler sampler = new sg.ShaderPackProgram.Sampler(
                  loadedTexture::id, false, loadedTexture.target()
               );

               for (Map<String, sg.ShaderPackProgram.Sampler> samplerMap : List.of(this.gbuffersSamplers, this.compositeSamplers, this.deferredSamplers, this.prepareSamplers)) {
                  samplerMap.put(samplerName, sampler);
               }
            }
         }
      );
   }

   void renderShadowAndPreparePasses(List<SectionRenderDispatcher.RenderSection> sections, Vec3 cameraPosition, Runnable entityRenderer) {
      if (this.frameActive) {
         boolean prepareBeforeShadow = Boolean.TRUE.equals(this.pack.properties.prepareBeforeShadow);
         if (prepareBeforeShadow) {
            this.renderPreparePasses();
         }

         this.checkFrameGlError(BEFORE_SHADOW_RENDER_CHECKPOINT);
         this.renderShadows(sections, cameraPosition, entityRenderer);
         this.checkFrameGlError(AFTER_SHADOW_RENDER_CHECKPOINT);
         List<List<sg.ShaderPackComputeProgram>> shadowComputeStages = this.computePrograms.getOrDefault(SHADOW_COMPOSITE_COMPUTE_STAGE, List.of());

         for (int stageIndex = 0; stageIndex < shadowComputeStages.size(); stageIndex++) {
            if (this.dispatchComputePrograms(shadowComputeStages, stageIndex)) {
               computeMemoryBarrier();
            }
         }

         if (!prepareBeforeShadow) {
            this.renderPreparePasses();
         }
      }
   }

   private void renderDeferredParticles() {
      this.checkFrameGlError(BEFORE_DEFERRED_PARTICLES_CHECKPOINT);
      Runnable particleRenderer = sg.ShaderPackManager.takeDeferredParticleRenderer();
      if (particleRenderer == null) {
         missingDeferredParticleRendererCount++;
      } else {
         this.setRenderStage(19);
         this.bindHandOrBasicTarget();
         particleRenderer.run();
         this.setRenderStage(0);
         this.bindHandOrBasicTarget();
         this.checkFrameGlError(AFTER_DEFERRED_PARTICLES_CHECKPOINT);
      }
   }

   private void renderDeferredHand() {
      this.checkFrameGlError(BEFORE_DEFERRED_HAND_CHECKPOINT);
      if (sg.ShaderPackManager.shouldSplitHandRendering()) {
         this.renderTargets.copyDepth(2, this.mainFramebuffer);
         this.handDepthCopied = true;
         Runnable handRenderer = sg.ShaderPackManager.takeDeferredHandRenderer();
         if (handRenderer != null) {
            Matrix4f savedProjection = new Matrix4f(RenderSystem.getProjectionMatrix());
            ProjectionType savedProjectionType = RenderSystem.getProjectionType();
            Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
            modelViewStack.pushMatrix();
            modelViewStack.identity();
            this.handPass = true;
            this.setRenderStage(16);
            sg.ShaderPackManager.skipTranslucentHands();
            this.bindHandOrBasicTarget();
            handRenderer.run();
            sg.ShaderPackManager.setSkippedHands(false, false);
            this.setRenderStage(0);
            this.handPass = false;
            this.frame.renderedItemId = -1;
            modelViewStack.popMatrix();
            RenderSystem.setProjectionMatrix(savedProjection, savedProjectionType);
            this.bindHandOrBasicTarget();
         }
      }
   }

   private void collectStageWriteBuffers(sg.ShaderProgramSource source, String stageName, String programName) {
      Set<Integer> writeBuffers = this.stageWriteBuffers.computeIfAbsent(stageName, unusedStageName -> new LinkedHashSet<>());
      Map<Integer, Boolean> bufferFlips = this.pack.properties.bufferFlips.get(programName);
      if (source != null) {
         for (int bufferIndex : source.directives.drawBuffers) {
            if (bufferIndex >= 0
               && !Boolean.FALSE.equals(bufferFlips == null ? null : bufferFlips.get(bufferIndex))) {
               writeBuffers.add(bufferIndex);
            }
         }
      }

      if (bufferFlips != null) {
         bufferFlips.forEach((bufferIndex, flipEnabled) -> {
            if (flipEnabled) {
               writeBuffers.add(bufferIndex);
            }
         });
      }
   }

   private void beginStage(String stageName) {
      if (SHADER_DIAGNOSTICS_ENABLED && this.checkedFrames < 4) {
         this.checkedStage = stageName;
         checkGlError("перед " + stageName);
      }

      if (STAGE_TIMING_ENABLED) {
         this.timedStage = stageName;
         this.stageStartNanos = System.nanoTime();
      }
   }

   void endShadowPass() {
      GlStateManager.setCullDisabledAndLocked(false);
      this.shadowPass = false;
      this.bindMainFramebuffer();
      GlStateManager._viewport(0, 0, this.renderTargets.width(), this.renderTargets.height());
   }

   int renderStage() {
      return this.renderStage;
   }

   String describeIdentity() {
      return (this.pack.dimensionDirectory.isEmpty() ? ROOT_DIMENSION_IDENTITY_LABEL : this.pack.dimensionDirectory) + "#" + Integer.toHexString(System.identityHashCode(this));
   }

   private boolean dispatchComputePrograms(List<List<sg.ShaderPackComputeProgram>> programGroups, int groupIndex) {
      if (groupIndex < programGroups.size() && !Boolean.getBoolean(COMPUTE_DISPATCH_DISABLED_PROPERTY)) {
         boolean dispatched = false;

         for (sg.ShaderPackComputeProgram program : programGroups.get(groupIndex)) {
            program.dispatch(this.renderTargets.width(), this.renderTargets.height());
            dispatched = true;
         }

         return dispatched;
      } else {
         return false;
      }
   }

   private void updateCenterDepth() {
      if (this.frameActive && !this.shadowPass && this.pack.usesCenterDepthSmooth) {
         if (this.centerDepthBuffer == null) {
            this.centerDepthBuffer = BufferUtils.createFloatBuffer(1);
         }

         this.centerDepthBuffer.clear();
         GL11.glReadPixels(this.renderTargets.width() / 2, this.renderTargets.height() / 2, 1, 1, 6402, 5126, this.centerDepthBuffer);
         float centerDepth = this.centerDepthBuffer.get(0);
         float halfLife = Math.max(MINIMUM_CENTER_DEPTH_HALF_LIFE, this.pack.directives.centerDepthHalflife);
         float historyWeight = (float)Math.exp(Math.log(CENTER_DEPTH_HALF_LIFE_DECAY_BASE) * (this.frame.frameTime * CENTER_DEPTH_DECAY_FRAME_TIME_SCALE) / halfLife);
         this.frame.centerDepthSmooth = this.frame.centerDepthSmooth * historyWeight + centerDepth * (1.0F - historyWeight);
      }
   }

   static sg.GlslCompatibilityTransformer.Inputs transformInputs(
      sg.ShaderRenderKey renderKey, VertexFormat format, sg.ShaderPackProperties.AlphaTest alphaTest
   ) {
      String comparisonOperator = alphaTest != null ? alphaTest.operator : renderKey.alpha.comparisonOperator;
      boolean vertexAlpha = alphaTest == null && renderKey.alpha == sg.ShaderRenderKey.Alpha.VERTEX;
      return new sg.GlslCompatibilityTransformer.Inputs(
         format.contains(VertexFormatElement.UV0),
         format.contains(VertexFormatElement.COLOR),
         format.contains(VertexFormatElement.NORMAL),
         format.contains(VertexFormatElement.UV2),
         format.contains(VertexFormatElement.UV1),
         renderKey.isGlint(),
         renderKey.isText(),
         renderKey.isLines(),
         renderKey.usesChunkOffset(),
         vertexAlpha,
         comparisonOperator
      );
   }

   void beginTranslucentPass() {
      if (this.frameActive && !this.deferredComplete) {
         translucentPassDispatchCount++;
         this.checkFrameGlError(TRANSLUCENT_ENTRY_CHECKPOINT);
         this.updateCenterDepth();
         this.renderDeferredHand();
         this.renderTargets.copyDepth(1, this.mainFramebuffer);
         this.renderDeferredParticles();
         this.renderDeferredPasses();
         this.bindHandOrBasicTarget();
      } else {
         skippedTranslucentPassCount++;
      }
   }

   void setBlockEntityId(int blockEntityId, Runnable flushRenderer) {
      if (this.frameActive && this.frame.blockEntityId != blockEntityId) {
         if (this.pack.usesBlockEntityId && flushRenderer != null) {
            flushRenderer.run();
         }

         this.frame.blockEntityId = blockEntityId;
      }
   }

   private void renderPreparePasses() {
      this.checkFrameGlError(PREPARE_ENTRY_CHECKPOINT);
      if (!this.preparePrograms.isEmpty() || !this.pendingPrepare.isEmpty() || this.computePrograms.containsKey(PREPARE_COMPUTE_STAGE_KEY)) {
         this.runFullscreenStage(this.preparePrograms, PREPARE_FULLSCREEN_STAGE);
         this.bindMainFramebuffer();
         GlStateManager._viewport(0, 0, this.renderTargets.width(), this.renderTargets.height());
      }
   }

   Matrix4f shadowProjection() {
      return this.frame.shadowProjection;
   }

   List<String> drainNewErrors() {
      List<String> errorsSnapshot = new ArrayList<>(this.newErrors);
      this.newErrors.clear();
      return errorsSnapshot;
   }

   void clearTargets() {
      this.renderTargets.invalidateSize();
   }

   String particleOrdering() {
      return this.pack.properties.particleOrdering;
   }

   private sg.ShaderPackProgram compileVariant(sg.ShaderRenderKey renderKey, VertexFormat format, String skipThroughProgramName) {
      boolean skipping = skipThroughProgramName != null;

      for (sg.ShaderProgramId programId = renderKey.programId;
         programId != null;
         programId = programId.fallback()
      ) {
         sg.ShaderProgramSource source = this.pack.getProgram(programId);
         if (source != null) {
            if (skipping) {
               skipping = !source.name.equals(skipThroughProgramName);
            } else {
               try {
                  sg.GlslCompatibilityTransformer.Inputs inputs = transformInputs(
                     renderKey, format, source.directives.alphaTest
                  );
                  String[] sources = source.sourcesForInputs(inputs);
                  return sg.ShaderPackProgram.compile(
                     source.name,
                     sources[0],
                     sources[1],
                     source.directives,
                     attributeLayout(format),
                     this.samplersForInputs(inputs),
                     VARIANT_PRIMARY_SAMPLER_NAME,
                     this.uniforms.getUniformStore(),
                     this,
                     renderKey,
                     false,
                     false
                  );
               } catch (RuntimeException compilationFailure) {
                  this.reportError(
                     source.name
                        + " ["
                        + renderKey.name().toLowerCase(Locale.ROOT)
                        + "]: "
                        + compilationFailure.getMessage()
                  );
               }
            }
         }
      }

      return null;
   }

   String describeTimings() {
      if (this.timedFrames == 0) {
         return NO_TIMING_DATA_LABEL;
      }

      StringBuilder summary = new StringBuilder();
      double totalMillis = 0.0;

      for (Entry<String, long[]> stageEntry : this.stageTimings.entrySet()) {
         double averageMillis = stageEntry.getValue()[0] / TIMING_NANOSECONDS_PER_MILLISECOND / this.timedFrames;
         totalMillis += averageMillis;
         summary.append(summary.length() == 0 ? "" : TIMING_STAGE_SEPARATOR)
            .append(
               String.format(
                  Locale.ROOT, TIMING_STAGE_FORMAT, stageEntry.getKey(), averageMillis, (double)stageEntry.getValue()[1] / this.timedFrames
               )
            );
      }

      return String.format(Locale.ROOT, TIMING_TOTAL_FORMAT, this.timedFrames, totalMillis) + summary;
   }

   private Map<String, sg.ShaderPackProgram.Sampler> samplersForInputs(sg.GlslCompatibilityTransformer.Inputs inputs) {
      String samplerKey = (inputs.texture() ? TEXTURE_INPUT_CACHE_TOKEN : "")
         + (inputs.light() ? LIGHT_INPUT_CACHE_TOKEN : "")
         + (inputs.overlay() ? OVERLAY_INPUT_CACHE_TOKEN : "");
      return samplerKey.length() == 3 ? this.gbuffersSamplers : this.inputSamplers.computeIfAbsent(samplerKey, unusedSamplerKey -> {
         Map<String, sg.ShaderPackProgram.Sampler> samplers = new LinkedHashMap<>(this.gbuffersSamplers);
         sg.ShaderPackProgram.Sampler whiteSampler = sg.ShaderPackProgram.Sampler.of(() -> this.textures.whiteTexture);
         if (!inputs.texture()) {
            for (String samplerName : new String[]{DISABLED_GTEXTURE_SAMPLER_KEY, DISABLED_TEX_SAMPLER_KEY, DISABLED_TEXTURE_SAMPLER_KEY, DISABLED_GCOLOR_SAMPLER_KEY, DISABLED_COLORTEX_ZERO_SAMPLER_KEY}) {
               samplers.put(samplerName, whiteSampler);
            }
         }

         if (!inputs.light()) {
            samplers.put(DISABLED_LIGHTMAP_SAMPLER_KEY, whiteSampler);
         }

         if (!inputs.overlay()) {
            samplers.put(DISABLED_OVERLAY_SAMPLER_KEY, whiteSampler);
         }

         return samplers;
      });
   }

   boolean isShadowPass() {
      return this.shadowPass;
   }

   private void renderShadowEntities(Runnable entityRenderer) {
      if (entityRenderer != null) {
         Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
         Matrix4f savedProjection = new Matrix4f(RenderSystem.getProjectionMatrix());
         ProjectionType savedProjectionType = RenderSystem.getProjectionType();
         modelViewStack.pushMatrix();
         modelViewStack.set(this.frame.shadowModelView);
         RenderSystem.setProjectionMatrix(new Matrix4f(this.frame.shadowProjection), ProjectionType.ORTHOGRAPHIC);

         try {
            entityRenderer.run();
         } catch (RuntimeException renderFailure) {
            this.reportError("тени сущностей: " + renderFailure);
         } finally {
            RenderSystem.setProjectionMatrix(savedProjection, savedProjectionType);
            modelViewStack.popMatrix();
            this.shadowTargets.framebuffer().bind();
            GlStateManager._viewport(0, 0, this.shadowTargets.resolution(), this.shadowTargets.resolution());
         }
      }
   }

   private void loadStageTextures(String stageName) {
      Map<String, String> texturePaths = this.pack.properties.stageTextures.get(stageName);
      if (texturePaths != null) {
         Map<String, sg.ShaderPackProgram.Sampler> loadedSamplers = new LinkedHashMap<>();
         texturePaths.forEach(
            (samplerName, texturePath) -> {
               sg.ShaderPackTextures.Loaded loadedTexture = this.textures.load(this.pack.resources, texturePath);
               if (loadedTexture == null) {
                  this.reportError("текстура " + stageName + "." + samplerName + ": не загрузилась " + texturePath);
               } else {
                  loadedSamplers.put(
                     samplerName, new sg.ShaderPackProgram.Sampler(loadedTexture::id, false, loadedTexture.target())
                  );
               }
            }
         );
         this.stageSamplers.put(stageName, loadedSamplers);
      }
   }

   void setRenderedItemId(int renderedItemId, Runnable flushRenderer) {
      if (this.frameActive && this.frame.renderedItemId != renderedItemId) {
         if (this.pack.usesRenderedItemId && flushRenderer != null) {
            flushRenderer.run();
         }

         this.frame.renderedItemId = renderedItemId;
      }
   }

   private Map<sg.ShaderPackPipeline.ProgramVariant, sg.ShaderPackProgram.PendingCompilation> beginPrewarmCompilation() {
      Map<sg.ShaderPackPipeline.ProgramVariant, sg.ShaderPackProgram.PendingCompilation> pendingCompilations = new HashMap<>();

      for (sg.ShaderPackPipeline.PrewarmVariant prewarmVariant : PREWARM_VARIANTS) {
         sg.ShaderProgramSource source = this.pack.findProgramWithFallback(prewarmVariant.key().programId);
         if (source != null) {
            try {
               sg.GlslCompatibilityTransformer.Inputs inputs = transformInputs(
                  prewarmVariant.key(), prewarmVariant.format(), source.directives.alphaTest
               );
               String[] sources = source.sourcesForInputs(inputs);
               pendingCompilations.put(
                  new sg.ShaderPackPipeline.ProgramVariant(prewarmVariant.key(), prewarmVariant.format()),
                  sg.ShaderPackProgram.beginCompilation(
                     source.name,
                     sources[0],
                     sources[1],
                     source.directives,
                     attributeLayout(prewarmVariant.format()),
                     this.samplersForInputs(inputs),
                     PREWARM_PRIMARY_SAMPLER_NAME,
                     this.uniforms.getUniformStore(),
                     this,
                     prewarmVariant.key(),
                     false,
                     false
                  )
               );
            } catch (RuntimeException prewarmFailure) {
            }
         }
      }

      return pendingCompilations;
   }

   sg.ShaderPackDefinition getPack() {
      return this.pack;
   }

   sg.ShaderPackProgram getOrCompileVariant(sg.ShaderRenderKey renderKey, VertexFormat format) {
      sg.ShaderPackPipeline.ProgramVariant variant = new sg.ShaderPackPipeline.ProgramVariant(renderKey, format);
      if (this.compiledVariants.containsKey(variant)) {
         return this.compiledVariants.get(variant);
      }

      sg.ShaderPackProgram.PendingCompilation pendingCompilation = this.pendingVariants.remove(variant);
      if (pendingCompilation != null) {
         sg.ShaderPackProgram program;
         try {
            program = pendingCompilation.finish();
         } catch (RuntimeException compilationFailure) {
            this.reportError(
               pendingCompilation.name()
                  + " ["
                  + renderKey.name().toLowerCase(Locale.ROOT)
                  + "]: "
                  + compilationFailure.getMessage()
            );
            program = this.compileVariant(renderKey, format, pendingCompilation.name());
         }

         this.compiledVariants.put(variant, program);
         return program;
      } else {
         long compileStartNanos = System.nanoTime();
         sg.ShaderPackProgram compiledProgram = this.compileVariant(renderKey, format, (String)null);
         this.compiledVariants.put(variant, compiledProgram);
         LOGGER.info(
            VARIANT_COMPILATION_TIMING_MESSAGE,
            this.describeIdentity(),
            compiledProgram == null ? MISSING_VARIANT_PROGRAM_LABEL : compiledProgram.getName(),
            renderKey.name().toLowerCase(Locale.ROOT),
            (System.nanoTime() - compileStartNanos) / VARIANT_NANOSECONDS_PER_MILLISECOND
         );
         return compiledProgram;
      }
   }

   void setGlowingEntity(boolean glowingEntity) {
      this.glowingEntity = glowingEntity;
   }

   private void applyScaledViewport() {
      if (this.scaledViewport) {
         GlStateManager._viewport(0, 0, this.renderTargets.width(), this.renderTargets.height());
      }
   }

   void advanceLateHandPass() {
      this.lateHandPass = false;
      GlStateManager._depthFunc(515);
      this.bindHandOrBasicTarget();
   }

   private void bindMainFramebuffer() {
      sg.ShaderFramebuffer.bindFramebuffer(MAIN_FRAMEBUFFER_BIND_TARGET, this.mainFramebuffer);
   }

   private static void checkGlError(String label) {
      if (SHADER_DIAGNOSTICS_ENABLED) {
         int errorCode = GL11.glGetError();
         if (errorCode != 0) {
            LOGGER.warn(PIPELINE_BUILD_GL_ERROR_WARNING, Integer.toHexString(errorCode), label);
         }
      }
   }

   private void renderDeferredPasses() {
      if (!this.deferredComplete) {
         this.deferredComplete = true;
         this.runFullscreenStage(this.deferredPrograms, DEFERRED_FULLSCREEN_STAGE);
      }
   }

   Matrix4f shadowModelView() {
      return this.frame.shadowModelView;
   }

   private static void computeMemoryBarrier() {
      GL42.glMemoryBarrier(8232);
   }

   void afterProgramClear(sg.ShaderPackProgram program) {
      program.applyPerTargetBlend(true);
      if (!this.shadowPass && this.frameActive && !program.isComposite()) {
         this.bindHandOrBasicTarget();
      }
   }

   ShaderPackPipeline(
      sg.ShaderPackDefinition pack, int width, int height, int externalDepthTexture, int mainFramebuffer
   ) {
      checkGlError(PIPELINE_BUILD_ENTRY_CHECKPOINT);
      this.pack = pack;
      this.frame = new sg.ShaderFrameState(pack);
      this.uniforms = new sg.ShaderPackUniformContext(this.frame, pack.directives, pack.properties);
      this.textures = new sg.ShaderPackTextures(pack.directives.noiseTextureResolution);
      this.images = new sg.ShaderPackImageResources(pack.properties.images, width, height);
      checkGlError(PACK_IMAGES_BUILD_CHECKPOINT);
      this.buffers = new sg.ShaderPackImageResources.ShaderStorageBuffers(pack.properties.bufferObjects);
      this.buffers.bind();
      checkGlError(STORAGE_BUFFERS_BUILD_CHECKPOINT);
      this.renderTargets = new sg.ShaderRenderTargets(
         pack.directives, pack.properties.bufferSizes, width, height, externalDepthTexture
      );
      checkGlError(RENDER_TARGETS_BUILD_CHECKPOINT);
      this.shadowTargets = new sg.ShaderShadowTargets(pack.directives);
      checkGlError(SHADOW_TARGETS_BUILD_CHECKPOINT);
      this.fullscreenQuad = new sg.UnitQuadMesh();
      checkGlError(FULLSCREEN_QUAD_BUILD_CHECKPOINT);
      this.mainFramebuffer = mainFramebuffer;
      this.pack.errors.forEach(this::reportError);
      this.registerSamplers();
      this.registerImageSources();
      checkGlError(IMAGE_SOURCES_BUILD_CHECKPOINT);
      sg.ShaderPackProgram.configureParallelCompilation();
      long compilationStartNanos = System.nanoTime();
      List<sg.ShaderPackProgram.PendingCompilation> pendingPrepare = this.beginFullscreenCompilations(pack.preparePrograms, PREPARE_COMPILATION_STAGE, this.prepareSamplers);
      List<sg.ShaderPackProgram.PendingCompilation> pendingDeferred = this.beginFullscreenCompilations(pack.deferredPrograms, DEFERRED_COMPILATION_STAGE, this.deferredSamplers);
      List<sg.ShaderPackProgram.PendingCompilation> pendingComposite = this.beginFullscreenCompilations(pack.compositePrograms, COMPOSITE_COMPILATION_STAGE, this.compositeSamplers);
      sg.ShaderPackProgram.PendingCompilation pendingFinal = pack.finalProgram == null
         ? null
         : this.beginFullscreenCompilation(pack.finalProgram, this.stageSamplers(this.compositeSamplers, FINAL_COMPILATION_SAMPLER_STAGE, true), true);
      this.pendingPrepare = pendingPrepare;
      this.pendingDeferred = pendingDeferred;
      this.pendingComposite = pendingComposite;
      this.pendingFinal = pendingFinal;
      this.pendingVariants.putAll(this.beginPrewarmCompilation());
      this.compileComputePrograms();
      checkGlError(COMPUTE_PROGRAM_BUILD_CHECKPOINT);
      LOGGER.info(
         COMPILATION_QUEUE_TIMING_MESSAGE,
         this.describeIdentity(),
         this.pendingVariants.size() + pendingPrepare.size() + pendingDeferred.size() + pendingComposite.size() + 1,
         (System.nanoTime() - compilationStartNanos) / QUEUE_NANOSECONDS_PER_MILLISECOND
      );

      for (sg.ShaderPackComputeProgram setupProgram : this.setupComputePrograms) {
         setupProgram.dispatch(this.renderTargets.width(), this.renderTargets.height());
         checkGlError("setup-проход " + setupProgram);
      }

      if (!this.setupComputePrograms.isEmpty()) {
         computeMemoryBarrier();
         checkGlError(SETUP_MEMORY_BARRIER_CHECKPOINT);
      }

      checkGlError(PIPELINE_BUILD_EXIT_CHECKPOINT);
   }

   private static int overlayTexture() {
      int textureId = RenderSystem.getShaderTexture(1);
      return textureId != 0 ? textureId : Minecraft.getInstance().gameRenderer.overlayTexture().britvaTexture();
   }

   private void finishCompilations(List<sg.ShaderPackProgram.PendingCompilation> pendingCompilations, List<sg.ShaderPackProgram> programs) {
      for (sg.ShaderPackProgram.PendingCompilation pendingCompilation : pendingCompilations) {
         programs.add(pendingCompilation == null ? null : this.finishCompilation(pendingCompilation));
      }
   }

   private void drawFullscreenProgram(sg.ShaderPackProgram program) {
      this.generateInputMipmaps(program);
      GlStateManager._disableBlend();
      GlStateManager._disableDepthTest();
      program.setDefaultUniforms(VertexFormat.Mode.QUADS, new Matrix4f(), new Matrix4f(), Minecraft.getInstance().getWindow());
      program.apply();
      int viewportBufferIndex = -1;

      for (int drawBufferIndex : program.getDirectives().drawBuffers) {
         if (drawBufferIndex >= 0) {
            viewportBufferIndex = drawBufferIndex;
            break;
         }
      }

      program.applyViewport(
         viewportBufferIndex < 0 ? this.renderTargets.width() : this.renderTargets.colorWidth(viewportBufferIndex),
         viewportBufferIndex < 0 ? this.renderTargets.height() : this.renderTargets.colorHeight(viewportBufferIndex)
      );
      this.fullscreenQuad.draw();
      program.clear();
      GlStateManager._viewport(0, 0, this.renderTargets.width(), this.renderTargets.height());
   }

   private void generateInputMipmaps(sg.ShaderPackProgram program) {
      boolean[] mipmappedBuffers = program.getDirectives().mipmappedBuffers;

      for (int bufferIndex = 0; bufferIndex < mipmappedBuffers.length; bufferIndex++) {
         if (mipmappedBuffers[bufferIndex]) {
            GlStateManager._bindTexture(0);
            GlStateManager._bindTexture(this.renderTargets.currentColorTexture(bufferIndex));
            GL30.glGenerateMipmap(3553);
            GlStateManager._texParameter(3553, 10241, this.renderTargets.isIntegerColor(bufferIndex) ? 9984 : 9987);
            GlStateManager._bindTexture(0);
            this.renderTargets.markFilterRestore(bufferIndex);
         }
      }
   }

   sg.ShaderPackProgram selectProgram(ShaderProgram vanillaProgram) {
      if (!this.frameActive) {
         return null;
      }

      sg.ShaderRenderKey renderKey = sg.ShaderRenderKey.select(vanillaProgram, this.renderStage, this.handPass, this.shadowPass);
      if (this.glowingEntity && !this.shadowPass) {
         renderKey = sg.ShaderRenderKey.glowingVariant(renderKey);
      }

      if (renderKey == null) {
         if (SHADER_DIAGNOSTICS_ENABLED) {
            this.recordProgramSelection("без ключа: " + vanillaProgram.configId(), false);
         }

         return null;
      } else {
         VertexFormat format = renderKey.usesExtendedTerrainFormat() ? sg.ShaderPackVertexFormats.TERRAIN : vanillaProgram.vertexFormat();
         sg.ShaderPackProgram program = this.getOrCompileVariant(renderKey, format);
         if (SHADER_DIAGNOSTICS_ENABLED) {
            this.recordProgramSelection(
               renderKey.name().toLowerCase(Locale.ROOT) + " " + vanillaProgram.configId(), program != null
            );
         }

         return program;
      }
   }

   void beginHandPass() {
      if (this.frameActive) {
         if (!this.handDepthCopied) {
            this.renderTargets.copyDepth(2, this.mainFramebuffer);
            this.handDepthCopied = true;
         }

         this.handPass = true;
         this.setRenderStage(16);
         this.bindHandOrBasicTarget();
      }
   }

   void setHandPass(boolean handPass) {
      this.handPass = handPass;
   }

   private sg.ShaderPackProgram.PendingCompilation beginFullscreenCompilation(
      sg.ShaderProgramSource source, Map<String, sg.ShaderPackProgram.Sampler> samplers, boolean finalPass
   ) {
      return sg.ShaderPackProgram.beginCompilation(
         source.name,
         source.vertexSource,
         source.fragmentSource,
         source.directives,
         sg.ShaderPackProgram.FULLSCREEN_LAYOUT,
         samplers,
         FULLSCREEN_PRIMARY_SAMPLER_NAME,
         this.uniforms.getUniformStore(),
         this,
         null,
         true,
         finalPass
      );
   }

   void beginFrame(
      Camera camera,
      Matrix4f modelView,
      Matrix4f projection,
      float partialTick,
      int width,
      int height,
      int externalDepthTexture,
      int mainFramebuffer
   ) {
      this.checkFrameGlError(LEVEL_RENDER_ENTRY_CHECKPOINT);
      this.mainFramebuffer = mainFramebuffer;
      this.uniformFrame++;
      this.renderTargets.resize(width, height, externalDepthTexture);
      this.images.resize(width, height);
      this.images.clearFrameImages();
      this.renderTargets.restoreColorFilters();
      this.frame.updateFrame(camera, modelView, projection, partialTick);
      this.uniforms.updateFrame();
      this.renderTargets.resetColorFlips();
      this.deferredComplete = false;
      this.frameActive = true;
      if (SHADER_DIAGNOSTICS_ENABLED) {
         this.frameProgramSelections.clear();
      }

      this.setRenderStage(0);
      this.renderTargets.clearFrameColors(new float[]{this.frame.fogColor.x, this.frame.fogColor.y, this.frame.fogColor.z, 1.0F});
      this.renderTargets.clearOwnedDepth();
      this.scaledViewport = this.renderTargets.width() != Minecraft.getInstance().getMainRenderTarget().width;
      this.bindMainFramebuffer();
   }

   private void renderShadowTerrain(
      List<SectionRenderDispatcher.RenderSection> sections,
      Vec3 cameraPosition,
      RenderType renderType,
      sg.ShaderRenderKey renderKey
   ) {
      RenderType terrainRenderType = renderType;
      sg.ShaderPackProgram program = this.getOrCompileVariant(renderKey, sg.ShaderPackVertexFormats.TERRAIN);
      if (program != null) {
         terrainRenderType.setupRenderState();
         program.setDefaultUniforms(
            VertexFormat.Mode.QUADS, this.frame.shadowModelView, this.frame.shadowProjection, Minecraft.getInstance().getWindow()
         );
         program.apply();
         GlStateManager._viewport(0, 0, this.shadowTargets.resolution(), this.shadowTargets.resolution());
         Uniform modelOffset = program.MODEL_OFFSET;
         double shadowDistance = !SHADOW_DISTANCE_CULLING_DISABLED && this.usesShadowDistanceCulling() ? this.pack.directives.shadowRenderDistance() : DISABLED_SHADOW_RENDER_DISTANCE;

         for (SectionRenderDispatcher.RenderSection section : sections) {
            if (!section.getCompiled().isEmpty(terrainRenderType)) {
               VertexBuffer vertexBuffer = section.getBuffer(terrainRenderType);
               BlockPos sectionOrigin = section.getOrigin();
               if (!(shadowDistance > 0.0) || !outsideShadowDistance(sectionOrigin, cameraPosition, shadowDistance)) {
                  if (modelOffset != null) {
                     modelOffset.set(
                        (float)(sectionOrigin.getX() - cameraPosition.x),
                        (float)(sectionOrigin.getY() - cameraPosition.y),
                        (float)(sectionOrigin.getZ() - cameraPosition.z)
                     );
                     modelOffset.upload();
                  }

                  vertexBuffer.bind();
                  vertexBuffer.draw();
               }
            }
         }

         if (modelOffset != null) {
            modelOffset.set(0.0F, 0.0F, 0.0F);
         }

         VertexBuffer.unbind();
         program.clear();
         terrainRenderType.clearRenderState();
      }
   }

   private static int lightmapTexture() {
      int textureId = RenderSystem.getShaderTexture(2);
      return textureId != 0 ? textureId : Minecraft.getInstance().gameRenderer.lightTexture().britvaTexture();
   }

   boolean shouldUseFrustumCulling() {
      return !Boolean.FALSE.equals(this.pack.properties.frustumCulling);
   }

   private void ensureFinalProgram() {
      if (this.finalProgram == null) {
         sg.ShaderPackProgram program = this.pendingFinal == null ? null : this.finishCompilation(this.pendingFinal);
         this.pendingFinal = null;
         if (program == null) {
            program = sg.ShaderPackProgram.compile(
               BUILTIN_FINAL_PROGRAM_NAME,
               BUILTIN_FINAL_VERTEX_SOURCE,
               BUILTIN_FINAL_FRAGMENT_SOURCE,
               sg.ShaderProgramDirectives.parse(BUILTIN_FINAL_DIRECTIVES_SOURCE, new sg.GlslConstantDeclarations()),
               sg.ShaderPackProgram.FULLSCREEN_LAYOUT,
               this.compositeSamplers,
               BUILTIN_FINAL_PRIMARY_SAMPLER_NAME,
               this.uniforms.getUniformStore(),
               this,
               null,
               true,
               true
            );
         }

         this.finalProgram = program;
      }
   }

   Set<String> errors() {
      return this.errors;
   }

   private void dumpProgramSources() {
      Map<String, sg.ShaderPackProgram> programs = new LinkedHashMap<>();
      this.compiledVariants
         .forEach(
            (variant, program) -> {
               if (program != null) {
                  programs.put(
                     program.getName() + "__" + variant.key().name().toLowerCase(Locale.ROOT), program
                  );
               }
            }
         );
      this.deferredPrograms
         .stream()
         .filter(Objects::nonNull)
         .forEach(program -> programs.put(program.getName(), program));
      this.compositePrograms
         .stream()
         .filter(Objects::nonNull)
         .forEach(program -> programs.put(program.getName(), program));
      if (this.finalProgram != null) {
         programs.put(FINAL_PROGRAM_DUMP_KEY, this.finalProgram);
      }

      programs.forEach((fileName, program) -> {
         sg.ShaderBufferDumper.writeText("programs/" + fileName + ".vsh", program.vertexSource);
         sg.ShaderBufferDumper.writeText("programs/" + fileName + ".fsh", program.fragmentSource);
      });
   }

   private void registerGbuffersSampler(String name, sg.ShaderPackProgram.Sampler sampler) {
      this.gbuffersSamplers.put(name, sampler);
   }

   void beginShadowPass() {
      this.shadowPass = true;
      this.shadowTargets.begin();
   }

   void setEntityId(int entityId, Runnable flushRenderer) {
      if (this.frameActive) {
         boolean separateDraws = this.pack.properties.separateEntityDraws;
         if (this.frame.entityId != entityId || separateDraws) {
            if ((separateDraws || this.frame.usesEntityIds()) && flushRenderer != null) {
               flushRenderer.run();
            }

            this.frame.entityId = entityId;
         }
      }
   }

   void clearTextureBindings() {
      int activeTexture = GlStateManager._getActiveTexture();

      for (int textureUnit = 0; textureUnit < 32; textureUnit++) {
         GlStateManager._activeTexture(TEXTURE_BINDING_CLEAR_UNIT_BASE + textureUnit);
         GlStateManager._bindTexture(0);
      }

      GlStateManager._activeTexture(activeTexture);
      GlStateManager._depthFunc(515);
   }

   private Map<String, sg.ShaderPackProgram.Sampler> stageSamplers(
      Map<String, sg.ShaderPackProgram.Sampler> baseSamplers, String stageName, boolean readExistingWriteBuffers
   ) {
      Map<String, sg.ShaderPackProgram.Sampler> stageSpecificSamplers = this.stageSamplers.get(stageName);
      if (stageSpecificSamplers != null && !stageSpecificSamplers.isEmpty()) {
         Set<Integer> writeBuffers = readExistingWriteBuffers
            ? this.stageWriteBuffers.getOrDefault(stageName, Set.of())
            : Set.copyOf(this.stageWriteBuffers.computeIfAbsent(stageName, unusedStageName -> new LinkedHashSet<>()));
         Map<String, sg.ShaderPackProgram.Sampler> samplers = new LinkedHashMap<>(baseSamplers);
         stageSpecificSamplers.forEach((samplerName, sampler) -> {
            int bufferIndex = sg.ShaderPackProperties.colorBufferIndex(samplerName);
            if (bufferIndex < 0 || !writeBuffers.contains(bufferIndex)) {
               samplers.put(samplerName, sampler);
            }
         });
         sg.ShaderPackProgram.Sampler primarySampler = samplers.get(STAGE_PRIMARY_COLOR_SAMPLER_KEY);
         if (primarySampler != null) {
            samplers.put(STAGE_PRIMARY_ALIAS_KEY, primarySampler);
            samplers.put(STAGE_GTEXTURE_ALIAS_KEY, primarySampler);
            samplers.put(STAGE_TEX_ALIAS_KEY, primarySampler);
         }

         return samplers;
      } else {
         return baseSamplers;
      }
   }

   int uniformFrame() {
      return this.uniformFrame;
   }

   int entityId(EntityType<?> entityType) {
      return this.frame.entityId(entityType);
   }

   Map<String, sg.ShaderPackProgram.ImageSource> imageSources() {
      return this.imageSources;
   }

   private void registerImageSources() {
      for (int colorBufferIndex = 0; colorBufferIndex < 16; colorBufferIndex++) {
         int capturedColorBufferIndex = colorBufferIndex;
         this.imageSources
            .put(
               "colorimg" + colorBufferIndex,
               new sg.ShaderPackProgram.ImageSource(
                  () -> this.renderTargets.currentColorTexture(capturedColorBufferIndex), this.pack.directives.colorTargets[colorBufferIndex].internalFormat(), 3553
               )
            );
      }

      for (int shadowColorIndex = 0; shadowColorIndex < 2; shadowColorIndex++) {
         int capturedShadowColorIndex = shadowColorIndex;
         this.imageSources
            .put(
               "shadowcolorimg" + shadowColorIndex,
               new sg.ShaderPackProgram.ImageSource(
                  () -> this.shadowTargets.colorTexture(capturedShadowColorIndex, true), this.pack.directives.shadowColorTargets[shadowColorIndex].internalFormat(), 3553
               )
            );
      }

      for (sg.ShaderPackProperties.ImageSpec imageSpec : this.images.getSpecs()) {
         this.imageSources
            .put(
               imageSpec.name(),
               new sg.ShaderPackProgram.ImageSource(
                  () -> this.images.getTextureId(imageSpec.name()), imageSpec.internalFormat(), imageSpec.target()
               )
            );
         if (!imageSpec.sampler().equals(DISABLED_IMAGE_SAMPLER_TOKEN)) {
            sg.ShaderPackProgram.Sampler sampler = new sg.ShaderPackProgram.Sampler(
               () -> this.images.getTextureId(imageSpec.name()), false, imageSpec.target()
            );

            for (Map<String, sg.ShaderPackProgram.Sampler> samplerMap : List.of(this.gbuffersSamplers, this.compositeSamplers, this.deferredSamplers, this.prepareSamplers)) {
               samplerMap.put(imageSpec.sampler(), sampler);
            }
         }
      }
   }

   void endFrame() {
      if (this.frameActive) {
         if (SHADER_DIAGNOSTICS_ENABLED && this.checkedFrames < 4) {
            this.checkedFrames++;
            checkGlError("начало кадра " + this.checkedFrames);
         }

         if (STAGE_TIMING_ENABLED) {
            this.timedFrames++;
            if (this.timedFrames % 600 == 0) {
               LOGGER.info(PER_STAGE_TIMING_MESSAGE, this.describeIdentity(), this.describeTimings());
            }
         }

         this.renderDeferredPasses();
         if (!this.handDepthCopied) {
            this.renderTargets.copyDepth(2, this.mainFramebuffer);
         }

         this.handDepthCopied = false;
         boolean dumpRequested = sg.ShaderBufferDumper.isDumpRequested();
         if (dumpRequested) {
            sg.ShaderBufferDumper.beginDump();
            sg.ShaderBufferDumper.writeText(UNIFORM_DUMP_FILENAME, this.uniforms.getUniformStore().describeValues());
            sg.ShaderBufferDumper.writeText(PROBLEM_DUMP_FILENAME, String.join(PROBLEM_DUMP_LINE_SEPARATOR, this.errors));
            if (SHADER_DIAGNOSTICS_ENABLED) {
               StringBuilder frameSelectionSummary = new StringBuilder(
                  "конвейер " + this.describeIdentity() + "; ключ и ванильная программа: выборов, из них без программы пака\n"
               );
               this.frameProgramSelections
                  .forEach(
                     (programName, counts) -> frameSelectionSummary.append(programName)
                        .append(FRAME_SELECTION_KEY_SEPARATOR)
                        .append(counts[0])
                        .append(FRAME_SELECTION_COUNT_SEPARATOR)
                        .append(counts[1])
                        .append('\n')
                  );
               sg.ShaderBufferDumper.writeText(FRAME_SELECTION_DUMP_FILENAME, frameSelectionSummary.toString());
               StringBuilder totalSelectionSummary = new StringBuilder(TOTAL_SELECTION_DUMP_PIPELINE_PREFIX).append(this.describeIdentity()).append(TOTAL_SELECTION_DUMP_HEADER_SUFFIX);
               this.totalProgramSelections
                  .forEach(
                     (programName, counts) -> totalSelectionSummary.append(programName)
                        .append(TOTAL_SELECTION_KEY_SEPARATOR)
                        .append(counts[0])
                        .append(TOTAL_SELECTION_COUNT_SEPARATOR)
                        .append(counts[1])
                        .append('\n')
                  );
               sg.ShaderBufferDumper.writeText(TOTAL_SELECTION_DUMP_FILENAME, totalSelectionSummary.toString());
            }

            this.dumpProgramSources();
            this.dumpRenderTargets(GBUFFER_RENDER_TARGET_DUMP_PREFIX);
         }

         this.renderCompositePasses();
         if (dumpRequested) {
            this.dumpRenderTargets(COMPOSITE_RENDER_TARGET_DUMP_PREFIX);
            sg.ShaderBufferDumper.finishDump();
         }

         this.renderFinalPass();
         this.renderTargets.copyPersistentColorsToMain();
         this.frameActive = false;
         this.setRenderStage(0);
         sg.ShaderFramebuffer.bindFramebuffer(END_FRAME_FRAMEBUFFER_BIND_TARGET, this.mainFramebuffer);
         GlStateManager._viewport(0, 0, Minecraft.getInstance().getMainRenderTarget().width, Minecraft.getInstance().getMainRenderTarget().height);
         GlStateManager._enableDepthTest();
         GlStateManager._depthMask(true);
         GlStateManager._enableBlend();
         GlStateManager._colorMask(true, true, true, true);
      }
   }

   private void finishStageCompilations(String stageName) {
      switch (stageName) {
         case PREPARE_PENDING_COMPILATION_STAGE:
            if (!this.pendingPrepare.isEmpty()) {
               this.finishCompilations(this.pendingPrepare, this.preparePrograms);
               this.pendingPrepare = List.of();
            }

            return;
         case DEFERRED_PENDING_COMPILATION_STAGE:
            if (!this.pendingDeferred.isEmpty()) {
               this.finishCompilations(this.pendingDeferred, this.deferredPrograms);
               this.pendingDeferred = List.of();
            }

            return;
         default:
            if (!this.pendingComposite.isEmpty()) {
               this.finishCompilations(this.pendingComposite, this.compositePrograms);
               this.pendingComposite = List.of();
            }
      }
   }

   int itemId(ItemStack stack) {
      return this.frame.itemId(stack);
   }

   void bindProgramTarget(sg.ShaderPackProgram program) {
      if (program.isFinalPass()) {
         this.bindMainFramebuffer();
      } else if (this.shadowPass) {
         this.shadowTargets.framebuffer().bind();
         GlStateManager._disableBlend();
      } else if (this.frameActive) {
         if (this.lateHandPass) {
            this.renderTargets.depthOnlyFramebuffer().bind();
            this.applyScaledViewport();
         } else if (this.renderStage == 13 && this.pack.getProgram(sg.ShaderProgramId.DAMAGED_BLOCK) == null) {
            this.renderTargets.framebuffer(new int[]{0}).bind();
            this.applyScaledViewport();
            program.applyBlendOverrides();
         } else {
            int[] drawBuffers = program.getDirectives().drawBuffers;
            sg.ShaderFramebuffer framebuffer = program.isComposite()
               ? this.renderTargets.framebuffer(drawBuffers, false)
               : this.renderTargets.framebuffer(drawBuffers);
            framebuffer.bind();
            this.applyScaledViewport();
            program.applyBlendOverrides();
         }
      }
   }

   private void renderFinalPass() {
      this.beginStage(FINAL_TIMING_STAGE);
      this.ensureFinalProgram();
      sg.ShaderFramebuffer.bindFramebuffer(FINAL_FRAMEBUFFER_BIND_TARGET, this.mainFramebuffer);
      GlStateManager._viewport(0, 0, Minecraft.getInstance().getMainRenderTarget().width, Minecraft.getInstance().getMainRenderTarget().height);
      GlStateManager._disableBlend();
      GlStateManager._disableDepthTest();
      this.generateInputMipmaps(this.finalProgram);
      this.finalProgram.setDefaultUniforms(VertexFormat.Mode.QUADS, new Matrix4f(), new Matrix4f(), Minecraft.getInstance().getWindow());
      this.finalProgram.apply();
      this.fullscreenQuad.draw();
      this.finalProgram.clear();
      this.finishStage();
   }

   private void flipProgramTargets(sg.ShaderPackProgram program, String programName) {
      Map<Integer, Boolean> bufferFlips = this.pack.properties.bufferFlips.get(programName);
      boolean[] writtenBuffers = new boolean[16];

      for (int drawBufferIndex : program.getDirectives().drawBuffers) {
         if (drawBufferIndex >= 0 && drawBufferIndex < writtenBuffers.length) {
            writtenBuffers[drawBufferIndex] = true;
         }
      }

      for (int bufferIndex = 0; bufferIndex < writtenBuffers.length; bufferIndex++) {
         Boolean flipOverride = bufferFlips == null ? null : bufferFlips.get(bufferIndex);
         if (flipOverride == null ? writtenBuffers[bufferIndex] : flipOverride) {
            this.renderTargets.flipColor(bufferIndex);
         }
      }
   }

   private int programCount() {
      int count = 1 + this.pendingVariants.size() + this.pendingPrepare.size() + this.pendingDeferred.size() + this.pendingComposite.size();

      for (List<sg.ShaderPackProgram> programs : List.of(this.preparePrograms, this.deferredPrograms, this.compositePrograms)) {
         count += (int)programs.stream().filter(Objects::nonNull).count();
      }

      return count + (int)this.compiledVariants.values().stream().filter(Objects::nonNull).count();
   }

   void setRenderStage(int renderStage) {
      this.renderStage = renderStage;
      this.checkFrameGlError("фаза " + renderStage);
      this.frame.renderStage = renderStage;
   }

   private void renderCompositePasses() {
      this.runFullscreenStage(this.compositePrograms, COMPOSITE_FULLSCREEN_STAGE);
   }

   void updatePerDrawUniforms() {
      this.uniforms.updatePerDraw();
   }

   void endHandPass() {
      this.handPass = false;
      this.lateHandPass = false;
      this.frame.renderedItemId = -1;
      this.setRenderStage(0);
      GlStateManager._depthFunc(515);
      if (this.frameActive) {
         this.bindHandOrBasicTarget();
      }
   }

   private record ProgramVariant(sg.ShaderRenderKey key, VertexFormat format) {
   }

   record PrewarmVariant(sg.ShaderRenderKey key, VertexFormat format) {
   }
}
