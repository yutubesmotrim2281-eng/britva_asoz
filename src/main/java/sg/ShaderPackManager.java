package sg;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.client.Camera;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.CompiledShaderProgram;
import net.minecraft.client.renderer.FogParameters;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderProgram;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;
import org.slf4j.Logger;

public final class ShaderPackManager {
   public static final int шК = 0;
   public static final int ш4 = 1;
   public static final int шц = 2;
   public static final int ша = 4;
   public static final int шо = 5;
   public static final int ше = 6;
   public static final int ши = 7;
   public static final int ш诶 = 11;
   public static final int ш6 = 12;
   public static final int шг = 19;
   public static final int шл = 20;
   public static final int шХ = 21;
   public static final int шЦ = 13;
   public static final int шъ = 14;
   public static final int шя = 15;
   public static final int шЭ = 22;
   public static final String string7 = "";
   public static final String string5 = "builtin:bsl";
   private static final String string9 = "builtin:";
   private static final String string2 = "file:";
   private static final Logger LOGGER = LogUtils.getLogger();
   private static CompletableFuture<sg.ShaderPackDefinition> loadingFuture;
   private static sg.ShaderPackDefinition pack;
   private static boolean clearTargetsRequested;
   private static int worldIdentity;
   private static sg.ShaderPackPipeline pipeline;
   private static String currentKey;
   private static String loadingKey;
   private static String failedKey;
   private static String selectedPack;
   private static boolean enabled;
   private static boolean newPackLoaded;
   private static final String string4 = "world0@minecraft:overworld";
   private static String pendingError;
   static final Vector3f fogColor = new Vector3f();
   static FogParameters fogParameters = FogParameters.NO_FOG;
   private static boolean lastWorldUsesPack;
   private static final List<sg.ShaderPackManager.DeferredEffect> deferredEffects = new ArrayList<>();
   private static boolean worldRenderActive;
   private static boolean translucentMainHand;
   private static boolean translucentOffHand;
   private static boolean skipMainHand;
   private static boolean skipOffHand;
   private static boolean lateHandPass;
   private static Runnable handRenderer;
   public static final int ш弟 = 0;
   public static final int шт = 1;
   public static final int ш7 = 2;
   public static final int шщ = 3;
   private static Runnable particleRenderer;
   private static boolean lateParticlesActive;
   private static final String MENU_WORLD_REQUEST_PACK_KEY = "builtin:bsl|world0@minecraft:overworld";
   private static final String LEGACY_BUILTIN_SELECTION_KEY = "builtin:britva";
   private static final String MIGRATED_BUILTIN_SELECTION_KEY = "builtin:bsl";
   private static final String SELECTION_SAVE_FAILURE_WARNING = "Не удалось сохранить выбор шейдеров";
   private static final String SHADERPACKS_DIRECTORY_NAME = "shaderpacks";
   private static final String PACK_DIRECTORY_READ_FAILURE_WARNING = "Не удалось прочитать папку шейдеров";
   private static final String DISABLED_PACK_DISPLAY_NAME = "Выключены";
   private static final String BUILTIN_BSL_DISPLAY_MATCH_KEY = "builtin:bsl";
   private static final String BUILTIN_BSL_DISPLAY_NAME = "BSL · встроенный";
   private static final String DISPLAY_FILE_PACK_DETECTION_PREFIX = "file:";
   private static final String DISPLAY_FILE_PACK_REMOVAL_PREFIX = "file:";
   private static final String PACK_DISPLAY_ARCHIVE_EXTENSION = ".zip";
   private static final String SELECTION_SETTINGS_DIRECTORY = "britva";
   private static final String SELECTION_SETTINGS_FILENAME = "shaders.txt";
   private static final String NETHER_DIMENSION_SHADER_DIRECTORY = "world-1";
   private static final String END_DIMENSION_SHADER_DIRECTORY = "world1";
   private static final String DEFAULT_DIMENSION_SHADER_DIRECTORY = "world0";
   private static final String WRAPPED_JAVA_ERROR_MESSAGE_PREFIX = "java.";
   private static final String BUILTIN_RESOURCE_DETECTION_PREFIX = "builtin:";
   private static final String BUILTIN_RESOURCE_REMOVAL_PREFIX = "builtin:";
   private static final String FILE_RESOURCE_REMOVAL_PREFIX = "file:";
   private static final String DIRECTORY_PACK_SHADER_FOLDER = "shaders";
   private static final String ARCHIVE_SHADER_ROOT_PATH = "/shaders";
   private static final String ARCHIVE_ROOT_PATH = "/";
   private static final String MISSING_ARCHIVE_SHADER_DIRECTORY_ERROR = "В архиве нет папки shaders";
   private static final String PACK_LOAD_FAILURE_WARNING = "Шейдерный пак не загрузился";
   private static final String LOADED_BSL_PACK_KEY_PREFIX = "builtin:bsl|";
   private static final String FAILED_BSL_PACK_KEY_PREFIX = "builtin:bsl|";
   private static final String MENU_WORLD_PACK_IDENTITY_KEY = "builtin:bsl|world0@minecraft:overworld";
   private static final String MENU_WORLD_BSL_ENABLE_PREFIX = "builtin:bsl|";
   private static final String OFF_CLOUD_TOKEN = "off";
   private static final String FALSE_CLOUD_TOKEN = "false";
   private static final String FAST_CLOUD_TOKEN = "fast";
   private static final String FANCY_CLOUD_TOKEN = "fancy";
   private static final String TRUE_FANCY_CLOUD_TOKEN = "true";
   private static final String MENU_WORLD_BSL_MATCH_PREFIX = "builtin:bsl|";
   private static final String PIPELINE_CREATION_FAILURE_WARNING = "Шейдерный конвейер не собрался";
   private static final String PROGRAM_COUNT_MANY_LABEL = "программ";
   private static final String PROGRAM_COUNT_SINGULAR_LABEL = "программа";
   private static final String PROGRAM_COUNT_FEW_LABEL = "программы";
   private static final double DEFAULT_ENTITY_SHADOW_DISTANCE = 64.0;
   private static final double RENDER_DISTANCE_CHUNK_SIZE = 16.0;
   private static final String DEFERRED_EFFECT_FAILURE_WARNING = "Эффект поверх шейдеров упал";
   private static final String TRANSLUCENT_HAND_SPLITTING_DISABLED_PROPERTY = "britva.shaders.nohandwater";
   private static final String DEFERRED_HAND_RENDERING_DISABLED_PROPERTY = "britva.shaders.nohandsplit";
   private static final String SPLIT_HAND_RENDERING_DISABLED_PROPERTY = "britva.shaders.nohandsplit";
   private static final String HAND_DEPTH_PRESERVATION_DISABLED_PROPERTY = "britva.shaders.nohanddepth";
   private static final String PARTICLE_ORDERING_DISABLED_PROPERTY = "britva.shaders.noparticleorder";
   private static final String PARTICLE_ORDER_BEFORE_TOKEN = "BEFORE";
   private static final String PARTICLE_ORDER_MIXED_TOKEN = "MIXED";
   private static final String DEFERRED_PARTICLE_ORDER_BEFORE_TOKEN = "BEFORE";
   private static final int SHADING_LANGUAGE_VERSION_PARAMETER = 35724;
   private static final String NESTED_ARCHIVE_SHADER_DIRECTORY_NAME = "shaders";
   private static final String PACK_LIST_SHADER_DIRECTORY_NAME = "shaders";
   private static final String PACK_LIST_ARCHIVE_EXTENSION = ".zip";

   public static int mainParticleFilter() {
      if (!lateParticlesActive) {
         return 0;
      } else {
         return deferredParticleFilter() == 0 ? 3 : 2;
      }
   }

   public static boolean hasFailedSelectedPack() {
      return failedKey != null && !getSelectedPack().isEmpty() && failedKey.startsWith(getSelectedPack() + "|");
   }

   public static double entityShadowDistance() {
      if (pack == null) {
         return DEFAULT_ENTITY_SHADOW_DISTANCE;
      }

      double baseShadowDistance = Math.min(pack.directives.shadowDistance, Minecraft.getInstance().options.getEffectiveRenderDistance() * RENDER_DISTANCE_CHUNK_SIZE);
      float distanceMultiplier = pack.directives.entityShadowDistanceMultiplier;
      return distanceMultiplier > 0.0F ? baseShadowDistance * distanceMultiplier : baseShadowDistance;
   }

   private static sg.ShaderPackResources openResources(String packKey) {
      if (packKey.startsWith(BUILTIN_RESOURCE_DETECTION_PREFIX)) {
         return new sg.ShaderPackResources("/britva/shaderpacks/" + packKey.substring(BUILTIN_RESOURCE_REMOVAL_PREFIX.length()) + "/shaders/");
      }

      Path packPath = shaderpacksDirectory().resolve(packKey.substring(FILE_RESOURCE_REMOVAL_PREFIX.length()));

      try {
         if (Files.isDirectory(packPath)) {
            return new sg.ShaderPackResources(packPath.resolve(DIRECTORY_PACK_SHADER_FOLDER), null);
         }

         FileSystem archiveFileSystem = FileSystems.newFileSystem(packPath);
         Path shaderRoot = archiveFileSystem.getPath(ARCHIVE_SHADER_ROOT_PATH);
         if (!Files.isDirectory(shaderRoot)) {
            try (Stream<Path> entries = Files.list(archiveFileSystem.getPath(ARCHIVE_ROOT_PATH))) {
               shaderRoot = entries.<Path>map(entryPath -> entryPath.resolve(NESTED_ARCHIVE_SHADER_DIRECTORY_NAME))
                  .filter(candidateRoot -> Files.isDirectory(candidateRoot))
                  .findFirst()
                  .orElse(null);
            }
         }

         if (shaderRoot == null) {
            archiveFileSystem.close();
            throw new IllegalStateException(MISSING_ARCHIVE_SHADER_DIRECTORY_ERROR);
         } else {
            return new sg.ShaderPackResources(shaderRoot, archiveFileSystem);
         }
      } catch (IOException openFailure) {
         throw new IllegalStateException("Не удалось открыть шейдерпак " + packPath, openFailure);
      }
   }

   public static boolean isBslLoadedOrFailed() {
      return finishLoading() && currentKey != null && currentKey.startsWith(LOADED_BSL_PACK_KEY_PREFIX) || failedKey != null && failedKey.startsWith(FAILED_BSL_PACK_KEY_PREFIX);
   }

   public static boolean consumeNewPackLoaded() {
      boolean wasNewPackLoaded = newPackLoaded;
      newPackLoaded = false;
      return wasNewPackLoaded;
   }

   public static boolean shouldRenderVignette() {
      return isPropertyEnabled(properties -> properties.vignette);
   }

   static sg.ShaderPackResources openResources(String packKey, boolean loadSavedOptions) {
      sg.ShaderPackResources resources = openResources(packKey);
      if (loadSavedOptions) {
         resources.optionValues = sg.ShaderPackOptionsModel.readSavedOverrides(packKey);
      }

      return resources;
   }

   static void setSkippedHands(boolean skipMain, boolean skipOff) {
      skipMainHand = skipMain;
      skipOffHand = skipOff;
   }

   public static boolean shouldPreserveHandDepth() {
      return worldRenderActive && pipeline != null && pipeline.isFrameActive() && !Boolean.getBoolean(HAND_DEPTH_PRESERVATION_DISABLED_PROPERTY);
   }

   public static void beginFrame(Camera camera, Matrix4f modelView, Matrix4f projection, float partialTick) {
      if (enabled) {
         Minecraft minecraft = Minecraft.getInstance();
         boolean scaledRenderTarget = sg.ShaderVideoSettings.renderResolutionMultiplier() != 1.0F;
         int renderWidth = sg.ShaderVideoSettings.scaledRenderDimension(minecraft.getMainRenderTarget().width);
         int renderHeight = sg.ShaderVideoSettings.scaledRenderDimension(minecraft.getMainRenderTarget().height);
         int externalDepthTexture = scaledRenderTarget ? 0 : minecraft.getMainRenderTarget().getDepthTextureId();
         int mainFramebuffer = minecraft.getMainRenderTarget().frameBufferId;
         int currentWorldIdentity = System.identityHashCode(minecraft.level);
         if (pipeline != null && currentWorldIdentity != worldIdentity) {
            pipeline.resetWorldHistory();
         }

         worldIdentity = currentWorldIdentity;
         if (pipeline == null) {
            if (pack == null) {
               return;
            }

            try {
               pipeline = new sg.ShaderPackPipeline(pack, renderWidth, renderHeight, externalDepthTexture, mainFramebuffer);
            } catch (RuntimeException pipelineFailure) {
               failedKey = currentKey;
               enabled = false;
               pack.resources.close();
               pack = null;
               currentKey = null;
               minecraft.levelRenderer.allChanged();
               LOGGER.warn(PIPELINE_CREATION_FAILURE_WARNING, pipelineFailure);
               return;
            }
         }

         if (clearTargetsRequested) {
            clearTargetsRequested = false;
            pipeline.clearTargets();
         }

         pipeline.beginFrame(
            camera,
            modelView,
            projection,
            partialTick,
            renderWidth,
            renderHeight,
            externalDepthTexture,
            mainFramebuffer
         );
         reportNewPipelineErrors(minecraft);
      }
   }

   public static void endHandPass() {
      setSkippedHands(false, false);
      lateHandPass = false;
      if (pipeline != null) {
         pipeline.endHandPass();
      }
   }

   public static boolean isShaderWorld(Level level) {
      return enabled && pipeline != null && level != null && !sg.MenuWorldManager.isMenuWorld(level);
   }

   static sg.ShaderPackPipeline getActivePipeline() {
      return enabled ? pipeline : null;
   }

   public static boolean advanceLateHandPass() {
      if (!lateHandPass) {
         return false;
      }

      lateHandPass = false;
      pipeline.advanceLateHandPass();
      return true;
   }

   public static boolean hasActivePipeline() {
      return enabled && pipeline != null;
   }

   public static void beginHandPass() {
      skipTranslucentHands();
      if (pipeline != null) {
         pipeline.beginHandPass();
      }
   }

   public static String describeTranslucentPassCounts() {
      return sg.ShaderPackPipeline.translucentPassDispatchCount + "/" + sg.ShaderPackPipeline.skippedTranslucentPassCount + "/" + sg.ShaderPackPipeline.missingDeferredParticleRendererCount;
   }

   private static boolean matchesLoadedWorld(Level level) {
      if (pack == null || currentKey == null || level == null) {
         return false;
      }

      if (sg.MenuWorldManager.isMenuWorld(level)) {
         return currentKey.startsWith(MENU_WORLD_BSL_MATCH_PREFIX);
      }

      String packKey = getSelectedPack();
      return !packKey.isEmpty() && currentKey.equals(packKey + "|" + dimensionKey(level));
   }

   public static void renderShadowAndPreparePasses(List<SectionRenderDispatcher.RenderSection> renderSections, Vec3 cameraPosition, Runnable entityRenderer) {
      if (pipeline != null && enabled) {
         pipeline.renderShadowAndPreparePasses(renderSections, cameraPosition, entityRenderer);
      }
   }

   private static void cancelLoading() {
      CompletableFuture<sg.ShaderPackDefinition> pendingLoad = loadingFuture;
      loadingFuture = null;
      loadingKey = null;
      if (pendingLoad != null) {
         pendingLoad.thenAccept(loadedPack -> loadedPack.resources.close());
      }
   }

   private static String programCountWord(int count) {
      int lastTwoDigits = count % 100;
      int lastDigit = count % 10;
      if ((lastTwoDigits < 11 || lastTwoDigits > 14) && lastDigit != 0 && lastDigit < 5) {
         return lastDigit == 1 ? PROGRAM_COUNT_SINGULAR_LABEL : PROGRAM_COUNT_FEW_LABEL;
      } else {
         return PROGRAM_COUNT_MANY_LABEL;
      }
   }

   public static boolean hasOpaqueHand() {
      return !translucentMainHand || !translucentOffHand;
   }

   public static boolean isWorldReadyForRendering() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.level != null && !sg.MenuWorldManager.isMenuWorld(minecraft.level)) {
         String packKey = getSelectedPack();
         if (packKey.isEmpty()) {
            return true;
         } else {
            return (packKey + "|" + dimensionKey(minecraft.level)).equals(failedKey)
               ? true
               : enabled
                  && pipeline != null
                  && worldIdentity == System.identityHashCode(minecraft.level)
                  && minecraft.levelRenderer.hasRenderedAllSections();
         }
      } else {
         return true;
      }
   }

   private static Path selectionFile() {
      return Minecraft.getInstance().gameDirectory.toPath().resolve(SELECTION_SETTINGS_DIRECTORY).resolve(SELECTION_SETTINGS_FILENAME);
   }

   public static Set<String> existingResources(String packKey, Collection<String> resourcePaths) {
      Set<String> existingPaths = new HashSet<>();
      if (packKey != null && !packKey.isEmpty()) {
         try (sg.ShaderPackResources resources = openResources(packKey)) {
            for (String resourcePath : resourcePaths) {
               if (resources.exists(resourcePath)) {
                  existingPaths.add(resourcePath);
               }
            }
         } catch (RuntimeException resourceFailure) {
         }

         return existingPaths;
      } else {
         return existingPaths;
      }
   }

   public static Path shaderpacksDirectory() {
      return Minecraft.getInstance().gameDirectory.toPath().resolve(SHADERPACKS_DIRECTORY_NAME);
   }

   public static boolean hasHandRenderer() {
      return handRenderer != null;
   }

   static boolean shouldSplitHandRendering() {
      return worldRenderActive && !Boolean.getBoolean(SPLIT_HAND_RENDERING_DISABLED_PROPERTY);
   }

   private ShaderPackManager() {
   }

   public static String describeState() {
      return "[key="
         + currentKey
         + " loading="
         + loadingKey
         + " failed="
         + failedKey
         + " pack="
         + (pack != null)
         + " enabled="
         + enabled
         + " pipeline="
         + (pipeline != null)
         + " world="
         + getSelectedPack()
         + "]";
   }

   public static boolean shouldRenderStars() {
      return isPropertyEnabled(properties -> properties.stars);
   }

   public static int blockId(BlockState blockState) {
      return pack == null ? 0 : pack.blockIds.getId(blockState);
   }

   public static void selectPack(String packKey) {
      String normalizedSelection = packKey == null ? "" : packKey;
      if (!normalizedSelection.equals(getSelectedPack())) {
         selectedPack = normalizedSelection;
         failedKey = null;

         try {
            Path selectionPath = selectionFile();
            Files.createDirectories(selectionPath.getParent());
            Files.writeString(selectionPath, normalizedSelection, StandardCharsets.UTF_8);
         } catch (IOException saveFailure) {
            LOGGER.warn(SELECTION_SAVE_FAILURE_WARNING, saveFailure);
         }

         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft.level != null && !sg.MenuWorldManager.isMenuWorld(minecraft.level)) {
            enabled = false;
            minecraft.levelRenderer.allChanged();
         }
      }
   }

   public static void setRenderedItem(ItemStack itemStack, MultiBufferSource buffers) {
      if (pipeline != null && pipeline.isFrameActive()) {
         Runnable flushBuffers = buffers instanceof MultiBufferSource.BufferSource
            ? ((MultiBufferSource.BufferSource)buffers)::endBatch
            : null;
         pipeline.setRenderedItemId(itemStack != null && !itemStack.isEmpty() ? pipeline.itemId(itemStack) : -1, flushBuffers);
      }
   }

   public static void setRenderStage(int renderStage) {
      if (pipeline != null && pipeline.isFrameActive()) {
         pipeline.setRenderStage(renderStage);
      }
   }

   public static void setParticleRenderer(Runnable renderer) {
      particleRenderer = renderer;
      lateParticlesActive = false;
   }

   private static sg.ShaderPackProperties activeProperties() {
      return enabled && pack != null ? pack.properties : null;
   }

   private static String errorSummary(Throwable failure) {
      Throwable cause = failure;

      while (
         cause.getCause() != null
            && cause.getMessage() != null
            && cause.getMessage().startsWith(WRAPPED_JAVA_ERROR_MESSAGE_PREFIX)
      ) {
         cause = cause.getCause();
      }

      String message = cause.getMessage() == null
         ? cause.toString()
         : cause.getMessage();
      return message.length() > 200 ? message.substring(0, 200) + "…" : message;
   }

   private static Map<String, String> createEnvironmentDefines() {
      Map<String, String> defines = sg.ShaderEnvironmentDefines.createDefines(
         GL11.glGetString(7938), GL11.glGetString(SHADING_LANGUAGE_VERSION_PARAMETER), GL11.glGetString(7936), GL11.glGetString(7937)
      );
      sg.ShaderBiomeIds.addDefines(defines);
      return defines;
   }

   public static boolean shouldRenderShadowBlockEntities() {
      sg.ShaderPackProperties properties = activeProperties();
      return properties == null || !Boolean.FALSE.equals(properties.shadowBlockEntities);
   }

   public static void enableMenuWorldPack() {
      enabled = currentKey != null && currentKey.startsWith(MENU_WORLD_BSL_ENABLE_PREFIX) && pack != null;
   }

   public static List<String> listExternalPacks() {
      List<String> packKeys = new ArrayList<>();
      Path packsDirectory = shaderpacksDirectory();
      if (!Files.isDirectory(packsDirectory)) {
         return packKeys;
      }

      try (Stream<Path> entries = Files.list(packsDirectory)) {
         entries.sorted()
            .forEach(
               entryPath -> {
                  String filename = entryPath.getFileName().toString();
                  if (Files.isDirectory(entryPath) && Files.isDirectory(entryPath.resolve(PACK_LIST_SHADER_DIRECTORY_NAME))
                     || Files.isRegularFile(entryPath) && filename.toLowerCase(Locale.ROOT).endsWith(PACK_LIST_ARCHIVE_EXTENSION)) {
                     packKeys.add("file:" + filename);
                  }
               }
            );
      } catch (IOException readFailure) {
         LOGGER.warn(PACK_DIRECTORY_READ_FAILURE_WARNING, readFailure);
      }

      return packKeys;
   }

   public static boolean usesShaderTransparency() {
      return pipeline != null && pipeline.isFrameActive() ? pipeline.writesRainDepth() : Minecraft.useShaderTransparency();
   }

   public static void closePipeline() {
      enabled = false;
      if (pipeline != null) {
         pipeline.close();
         pipeline = null;
      }
   }

   private static sg.ShaderPackDefinition loadDefinition(String worldPackKey, Map<String, String> environmentDefines) {
      int separatorIndex = worldPackKey.lastIndexOf(124);
      return new sg.ShaderPackDefinition(
         openResources(worldPackKey.substring(0, separatorIndex), true),
         worldPackKey.substring(separatorIndex + 1),
         environmentDefines
      );
   }

   static Map<String, String> getEnvironmentDefines() {
      return createEnvironmentDefines();
   }

   public static CompiledShaderProgram selectProgram(ShaderProgram vanillaProgram) {
      sg.ShaderPackPipeline activePipeline = getActivePipeline();
      return activePipeline == null ? null : activePipeline.selectProgram(vanillaProgram);
   }

   public static void endFrameOutsideWorldRendering() {
      if (!worldRenderActive) {
         endFrame();
      }
   }

   public static void reloadPack(String packKey) {
      if (currentKey != null && currentKey.startsWith(packKey + "|")) {
         closePack();
         failedKey = null;
         Minecraft.getInstance().levelRenderer.allChanged();
      }
   }

   public static void setDarknessFactors(float darknessFactor, float darknessLightFactor) {
      sg.ShaderFrameState.darknessFactor = darknessFactor;
      sg.ShaderFrameState.darknessLightFactor = darknessLightFactor;
   }

   public static void setFog(Vector4f color, FogParameters parameters) {
      fogColor.set(color.x, color.y, color.z);
      fogParameters = parameters;
   }

   public static boolean beginWorldRendering(Level level) {
      worldRenderActive = enabled
         && pipeline != null
         && level != null
         && !sg.MenuWorldManager.isMenuWorld(level)
         && !sg.HandChamsCaptureBuffer.isActive()
         && !sg.HandTrailRenderer.isEnabled();
      skipMainHand = false;
      skipOffHand = false;
      ItemInHandRenderer itemRenderer = Minecraft.getInstance().gameRenderer.itemInHandRenderer;
      boolean splitTranslucentHands = shouldSplitHandRendering() && !Boolean.getBoolean(TRANSLUCENT_HAND_SPLITTING_DISABLED_PROPERTY);
      translucentMainHand = splitTranslucentHands && isTranslucentBlockItem(itemRenderer.britvaMainItem());
      translucentOffHand = splitTranslucentHands && isTranslucentBlockItem(itemRenderer.britvaOffItem());
      return worldRenderActive;
   }

   public static void onWorldLoaded(ClientLevel level) {
      if (level != null && !sg.MenuWorldManager.isMenuWorld(level)) {
         if (pendingError != null && Minecraft.getInstance().gui != null) {
            Minecraft.getInstance().gui.getChat().addMessage(Component.literal("§cШейдерпак «" + displayPackName(getSelectedPack()) + "» не загрузился: " + pendingError));
            pendingError = null;
         }

         String packKey = getSelectedPack();
         if (packKey.isEmpty()) {
            enabled = false;
            updateWorldPackState(level);
         } else {
            requestLoad(packKey + "|" + dimensionKey(level));
            enabled = finishLoading();
            if (enabled && consumeNewPackLoaded()) {
               lastWorldUsesPack = worldUsesPack(level);
               Minecraft.getInstance().levelRenderer.allChanged();
            } else {
               updateWorldPackState(level);
            }
         }
      }
   }

   public static boolean beginLateHandPass() {
      if (!translucentMainHand && !translucentOffHand) {
         return false;
      }

      setSkippedHands(!translucentMainHand, !translucentOffHand);
      lateHandPass = pipeline != null && pipeline.beginLateHandPass();
      return true;
   }

   public static boolean shouldRenderParticle(ParticleRenderType renderType, int filterMode) {
      if (filterMode == 0) {
         return true;
      }

      if (filterMode == 3) {
         return false;
      }

      boolean opaqueParticle = renderType == ParticleRenderType.PARTICLE_SHEET_OPAQUE
         || renderType == ParticleRenderType.TERRAIN_SHEET;
      return filterMode == 1 ? opaqueParticle : !opaqueParticle;
   }

   public static CloudStatus resolveCloudStatus(CloudStatus requestedStatus) {
      sg.ShaderPackProperties properties = activeProperties();
      if (properties != null && properties.clouds != null) {
         return switch (properties.clouds.trim().toLowerCase(Locale.ROOT)) {
            case OFF_CLOUD_TOKEN, FALSE_CLOUD_TOKEN -> CloudStatus.OFF;
            case FAST_CLOUD_TOKEN -> CloudStatus.FAST;
            case FANCY_CLOUD_TOKEN, TRUE_FANCY_CLOUD_TOKEN -> CloudStatus.FANCY;
            default -> requestedStatus;
         };
      } else {
         return requestedStatus;
      }
   }

   public static Vector3f fogColor() {
      return fogColor;
   }

   public static boolean usesEntityTangents() {
      return enabled && pack != null && pack.usesEntityTangents;
   }

   public static boolean shouldRenderMoon() {
      return isPropertyEnabled(properties -> properties.moon);
   }

   private static void runDeferredEffects() {
      if (!deferredEffects.isEmpty()) {
         List<sg.ShaderPackManager.DeferredEffect> pendingEffects = new ArrayList<>(deferredEffects);
         deferredEffects.clear();
         Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
         Matrix4f savedProjection = new Matrix4f(RenderSystem.getProjectionMatrix());
         ProjectionType savedProjectionType = RenderSystem.getProjectionType();
         Minecraft.getInstance().getMainRenderTarget().bindWrite(false);

         for (sg.ShaderPackManager.DeferredEffect deferredEffect : pendingEffects) {
            modelViewStack.pushMatrix();
            modelViewStack.set(deferredEffect.modelView);
            RenderSystem.setProjectionMatrix(deferredEffect.projection, deferredEffect.type);

            try {
               deferredEffect.effect.run();
            } catch (RuntimeException effectFailure) {
               LOGGER.warn(DEFERRED_EFFECT_FAILURE_WARNING, effectFailure);
            } finally {
               modelViewStack.popMatrix();
            }
         }

         RenderSystem.setProjectionMatrix(savedProjection, savedProjectionType);
      }
   }

   public static boolean shouldRenderSun() {
      return isPropertyEnabled(properties -> properties.sun);
   }

   public static boolean usesModernLighting(Level level) {
      return matchesLoadedWorld(level) && !sg.ShaderPackProperties.booleanOrDefault(pack.properties.oldLighting, false);
   }

   public static void setTerrainRenderStage(RenderType renderType) {
      if (pipeline != null && pipeline.isFrameActive()) {
         if (renderType == RenderType.solid()) {
            pipeline.setRenderStage(8);
         } else if (renderType == RenderType.cutoutMipped()) {
            pipeline.setRenderStage(9);
         } else if (renderType == RenderType.cutout()) {
            pipeline.setRenderStage(10);
         } else if (renderType == RenderType.translucent()) {
            pipeline.setRenderStage(17);
         } else if (renderType == RenderType.tripwire()) {
            pipeline.setRenderStage(18);
         }
      }
   }

   private static void requestLoad(String worldPackKey) {
      if (!worldPackKey.equals(failedKey) && !worldPackKey.equals(loadingKey) && (!worldPackKey.equals(currentKey) || pack == null)) {
         closePipeline();
         if (pack != null) {
            pack.resources.close();
            pack = null;
         }

         cancelLoading();
         currentKey = worldPackKey;
         loadingKey = worldPackKey;
         newPackLoaded = false;
         Map<String, String> environmentDefines = createEnvironmentDefines();
         loadingFuture = CompletableFuture.supplyAsync(() -> loadDefinition(worldPackKey, environmentDefines));
      }
   }

   public static boolean usesOldLighting() {
      return pack != null && sg.ShaderPackProperties.booleanOrDefault(pack.properties.oldLighting, false);
   }

   public static boolean usesSeparateAmbientOcclusion() {
      return pack != null && sg.ShaderPackProperties.booleanOrDefault(pack.properties.separateAmbientOcclusion, false);
   }

   public static boolean shouldRenderShadowPlayer() {
      sg.ShaderPackProperties properties = activeProperties();
      return properties != null && Boolean.TRUE.equals(properties.shadowPlayer);
   }

   private static boolean isTranslucentBlockItem(ItemStack itemStack) {
      if (itemStack != null && itemStack.getItem() instanceof BlockItem blockItem) {
         Block block = blockItem.getBlock();
         return block != null
            && ItemBlockRenderTypes.getChunkRenderType(block.defaultBlockState()) == RenderType.translucent();
      } else {
         return false;
      }
   }

   public static void requestMenuWorldPack() {
      requestLoad(MENU_WORLD_REQUEST_PACK_KEY);
   }

   public static boolean shouldUseFrustumCulling() {
      return pipeline == null || !pipeline.isFrameActive() || pipeline.shouldUseFrustumCulling();
   }

   public static void beginTranslucentPass() {
      if (pipeline != null) {
         pipeline.beginTranslucentPass();
      }
   }

   public static boolean shouldSkipHand(InteractionHand hand) {
      return hand == InteractionHand.MAIN_HAND ? skipMainHand : skipOffHand;
   }

   public static int deferredParticleFilter() {
      return pipeline != null && DEFERRED_PARTICLE_ORDER_BEFORE_TOKEN.equals(pipeline.particleOrdering()) ? 0 : 1;
   }

   public static boolean shouldRenderShadowEntities() {
      sg.ShaderPackProperties properties = activeProperties();
      return properties == null || !Boolean.FALSE.equals(properties.shadowEntities);
   }

   private static void updateWorldPackState(ClientLevel level) {
      boolean usesPack = worldUsesPack(level);
      if (usesPack != lastWorldUsesPack) {
         lastWorldUsesPack = usesPack;
         Minecraft.getInstance().levelRenderer.allChanged();
      }
   }

   public static boolean shouldRenderUnderwaterOverlay() {
      return isPropertyEnabled(properties -> properties.underwaterOverlay);
   }

   public static void setRenderedEntity(Entity entity, Runnable beforeIdChange) {
      if (pipeline != null && pipeline.isFrameActive()) {
         pipeline.setEntityId(entity == null ? -1 : pipeline.entityId(entity.getType()), beforeIdChange);
         pipeline.setGlowingEntity(entity != null && Minecraft.getInstance().shouldEntityAppearGlowing(entity));
      }
   }

   public static boolean finishLoading() {
      if (pack != null) {
         return pack != null;
      }

      if (loadingFuture == null || !loadingFuture.isDone()) {
         return false;
      }

      try {
         label72:
         try {
            sg.ShaderPackDefinition loadedPack = loadingFuture.join();
            if (currentKey != null && currentKey.equals(loadingKey)) {
               pack = loadedPack;
               newPackLoaded = true;
            } else {
               loadedPack.resources.close();
            }
            break label72;
         } catch (RuntimeException loadFailure) {
            failedKey = loadingKey;
            LOGGER.warn(PACK_LOAD_FAILURE_WARNING, loadFailure);
            pendingError = isMenuWorldPackKey(failedKey) && getSelectedPack().isEmpty() ? null : errorSummary(loadFailure);
            return false;
         }
      } finally {
         loadingFuture = null;
         loadingKey = null;
      }

      return pack != null;
   }

   public static boolean shouldRenderWeather() {
      return isPropertyEnabled(properties -> properties.weather);
   }

   public static void setRenderedBlockEntity(BlockEntity blockEntity, Runnable beforeIdChange) {
      if (pipeline != null && pipeline.isFrameActive()) {
         pipeline.setBlockEntityId(blockEntity == null ? -1 : pipeline.blockId(blockEntity.getBlockState()), beforeIdChange);
      }
   }

   public static boolean worldUsesPack(Level level) {
      return matchesLoadedWorld(level);
   }

   public static void setHandRenderer(Runnable renderer) {
      handRenderer = renderer;
   }

   public static boolean requestBufferDump() {
      if (pipeline == null) {
         return false;
      }

      sg.ShaderBufferDumper.requestDump();
      return true;
   }

   public static void requestClearTargets() {
      clearTargetsRequested = true;
   }

   private static boolean isPropertyEnabled(Function<sg.ShaderPackProperties, Boolean> propertySelector) {
      sg.ShaderPackProperties properties = activeProperties();
      return properties == null || !Boolean.FALSE.equals(propertySelector.apply(properties));
   }

   public static void disableRendering() {
      enabled = false;
   }

   static Runnable takeDeferredParticleRenderer() {
      Runnable deferredRenderer = particleRenderer;
      particleRenderer = null;
      if (deferredRenderer != null && deferredParticleOrdering() != 0) {
         lateParticlesActive = true;
         return deferredRenderer;
      } else {
         return null;
      }
   }

   public static float sunPathRotation() {
      return pack == null ? 0.0F : pack.directives.sunPathRotation;
   }

   public static String getSelectedPack() {
      if (selectedPack == null) {
         try {
            Path selectionPath = selectionFile();
            selectedPack = Files.isRegularFile(selectionPath) ? Files.readString(selectionPath, StandardCharsets.UTF_8).trim() : "";
            if (selectedPack.equals(LEGACY_BUILTIN_SELECTION_KEY)) {
               selectedPack = MIGRATED_BUILTIN_SELECTION_KEY;
            }
         } catch (IOException readFailure) {
            selectedPack = "";
         }
      }

      return selectedPack;
   }

   public static byte[] readResourceBytes(String packKey, String resourcePath) {
      if (packKey != null && !packKey.isEmpty()) {
         try (sg.ShaderPackResources resources = openResources(packKey)) {
            return resources.readBytes(resourcePath);
         } catch (RuntimeException readFailure) {
            return null;
         }
      } else {
         return null;
      }
   }

   private static boolean isMenuWorldPackKey(String worldPackKey) {
      return worldPackKey != null && worldPackKey.equals(MENU_WORLD_PACK_IDENTITY_KEY);
   }

   public static boolean isEnabled() {
      return enabled;
   }

   public static void endFrame() {
      worldRenderActive = false;
      if (pipeline != null) {
         pipeline.endFrame();
      }

      runDeferredEffects();
   }

   public static List<String> errors() {
      return pipeline == null ? List.of() : new ArrayList<>(pipeline.errors());
   }

   static void skipTranslucentHands() {
      setSkippedHands(translucentMainHand, translucentOffHand);
   }

   private static void reportNewPipelineErrors(Minecraft minecraft) {
      List<String> newErrors = pipeline.drainNewErrors();
      if (!newErrors.isEmpty() && !sg.MenuWorldManager.isMenuWorld(minecraft.level) && minecraft.gui != null) {
         minecraft.gui
            .getChat()
            .addMessage(
               Component.literal(
                  "§6Шейдерпак «"
                     + displayPackName(getSelectedPack())
                     + "»: "
                     + newErrors.size()
                     + " "
                     + programCountWord(newErrors.size())
                     + " с ошибкой, подробности в logs/latest.log"
               )
            );
      }
   }

   static Runnable takeDeferredHandRenderer() {
      if (Boolean.getBoolean(DEFERRED_HAND_RENDERING_DISABLED_PROPERTY)) {
         return null;
      }

      Runnable deferredRenderer = handRenderer;
      handRenderer = null;
      return deferredRenderer;
   }

   public static void deferEffect(Runnable effect) {
      deferredEffects.add(
         new sg.ShaderPackManager.DeferredEffect(
            effect,
            new Matrix4f(RenderSystem.getModelViewMatrix()),
            new Matrix4f(RenderSystem.getProjectionMatrix()),
            RenderSystem.getProjectionType()
         )
      );
   }

   public static String displayPackName(String packKey) {
      if (packKey.isEmpty()) {
         return DISABLED_PACK_DISPLAY_NAME;
      }

      if (packKey.equals(BUILTIN_BSL_DISPLAY_MATCH_KEY)) {
         return BUILTIN_BSL_DISPLAY_NAME;
      }

      String filename = packKey.startsWith(DISPLAY_FILE_PACK_DETECTION_PREFIX) ? packKey.substring(DISPLAY_FILE_PACK_REMOVAL_PREFIX.length()) : packKey;
      return filename.toLowerCase(Locale.ROOT).endsWith(PACK_DISPLAY_ARCHIVE_EXTENSION)
         ? filename.substring(0, filename.length() - 4)
         : filename;
   }

   public static int deferredParticleOrdering() {
      if (pipeline == null || !pipeline.isFrameActive()) {
         return 0;
      }

      if (Boolean.getBoolean(PARTICLE_ORDERING_DISABLED_PROPERTY)) {
         return 0;
      }

      String ordering = pipeline.particleOrdering();
      return !PARTICLE_ORDER_BEFORE_TOKEN.equals(ordering) && !PARTICLE_ORDER_MIXED_TOKEN.equals(ordering) ? 0 : 2;
   }

   public static void setHandPass(boolean active) {
      if (pipeline != null) {
         pipeline.setHandPass(active);
      }
   }

   private static String dimensionKey(Level level) {
      String dimensionDirectory;
      if (level.dimension() == Level.NETHER) {
         dimensionDirectory = NETHER_DIMENSION_SHADER_DIRECTORY;
      } else if (level.dimension() == Level.END) {
         dimensionDirectory = END_DIMENSION_SHADER_DIRECTORY;
      } else {
         dimensionDirectory = DEFAULT_DIMENSION_SHADER_DIRECTORY;
      }

      return dimensionDirectory + "@" + level.dimension().location();
   }

   public static void closePack() {
      closePipeline();
      if (pack != null) {
         pack.resources.close();
         pack = null;
      }

      currentKey = null;
      newPackLoaded = false;
      cancelLoading();
   }

   private record DeferredEffect(Runnable effect, Matrix4f modelView, Matrix4f projection, ProjectionType type) {
   }
}
