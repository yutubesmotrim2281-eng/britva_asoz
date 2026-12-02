package net.minecraft.client.renderer;

import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import britva.client.BritvaClient;
import britva.client.api.MinecraftAccess;
import britva.client.event.impl.RenderEvent;
import britva.client.event.impl.WorldRenderEvent;
import britva.client.module.impl.player.VBSuckerPerformanceProfiler;
import britva.client.module.impl.render.CustomWorld;
import britva.client.module.impl.render.SkyShader;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.framegraph.FramePass;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.resource.ResourceHandle;
import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexMultiConsumer;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.SortedSet;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.PrioritizeChunkUpdates;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.chunk.RenderRegionCache;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.BlockDestructionProgress;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.profiling.Zone;
import net.minecraft.world.TickRateManager;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Quaternionf;
import org.joml.Vector4f;
import org.slf4j.Logger;
import sg.MenuIntroTraceRecorder;
import sg.SparkTrailBillboardRenderer;
import sg.EntityChamsRenderCoordinator;
import sg.MenuWorldTransitionRenderer;
import com.mojang.blaze3d.platform.Lighting;
import sg.SkinTrailWorldRenderer;
import sg.FxMoteRenderer;
import com.mojang.blaze3d.pipeline.TextureTarget;
import sg.MenuWorldManager;
import sg.AlwaysVisibleFrustum;
import com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator;
import sg.JumpRingRenderer;
import sg.CombatAbilityPreviewRenderer;
import com.mojang.blaze3d.resource.RenderTargetDescriptor;
import sg.HitParticleBillboardRenderer;
import sg.ShaderPackManager;
import sg.BlockWaveRenderer;
import sg.PlayerPoseEffectRenderer;
import sg.CloneTrailWorldRenderer;
import net.minecraft.util.VisibleForDebug;

@OnlyIn(Dist.CLIENT)
public class LevelRenderer implements ResourceManagerReloadListener, AutoCloseable {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final ResourceLocation TRANSPARENCY_POST_CHAIN_ID = ResourceLocation.withDefaultNamespace("transparency");
   private static final ResourceLocation ENTITY_OUTLINE_POST_CHAIN_ID = ResourceLocation.withDefaultNamespace("entity_outline");
   public static final int SECTION_SIZE = 16;
   public static final int HALF_SECTION_SIZE = 8;
   public static final int NEARBY_SECTION_DISTANCE_IN_BLOCKS = 32;
   private static final int MINIMUM_TRANSPARENT_SORT_COUNT = 15;
   private final Minecraft minecraft;
   private final EntityRenderDispatcher entityRenderDispatcher;
   private final BlockEntityRenderDispatcher blockEntityRenderDispatcher;
   private final RenderBuffers renderBuffers;
   private final SkyRenderer skyRenderer = new SkyRenderer();
   private final CloudRenderer cloudRenderer = new CloudRenderer();
   private final WorldBorderRenderer worldBorderRenderer = new WorldBorderRenderer();
   private final WeatherEffectRenderer weatherEffectRenderer = new WeatherEffectRenderer();
   @Nullable
   private ClientLevel level;
   private final SectionOcclusionGraph sectionOcclusionGraph = new SectionOcclusionGraph();
   private final ObjectArrayList<SectionRenderDispatcher.RenderSection> visibleSections = new ObjectArrayList<>(10000);
   private final ObjectArrayList<SectionRenderDispatcher.RenderSection> nearbyVisibleSections = new ObjectArrayList<>(50);
   private final Set<BlockEntity> globalBlockEntities = Sets.newHashSet();
   @Nullable
   private ViewArea viewArea;
   private int ticks;
   private final Int2ObjectMap<BlockDestructionProgress> destroyingBlocks = new Int2ObjectOpenHashMap<>();
   private final Long2ObjectMap<SortedSet<BlockDestructionProgress>> destructionProgress = new Long2ObjectOpenHashMap<>();
   @Nullable
   private RenderTarget entityOutlineTarget;
   private final LevelTargetBundle targets = new LevelTargetBundle();
   private int lastCameraSectionX = Integer.MIN_VALUE;
   private int lastCameraSectionY = Integer.MIN_VALUE;
   private int lastCameraSectionZ = Integer.MIN_VALUE;
   private double prevCamX = Double.MIN_VALUE;
   private double prevCamY = Double.MIN_VALUE;
   private double prevCamZ = Double.MIN_VALUE;
   private double prevCamRotX = Double.MIN_VALUE;
   private double prevCamRotY = Double.MIN_VALUE;
   @Nullable
   private SectionRenderDispatcher sectionRenderDispatcher;
   private int lastViewDistance = -1;
   private final List<Entity> visibleEntities = new ArrayList<>();
   private int visibleEntityCount;
   private Frustum cullingFrustum;
   private boolean captureFrustum;
   @Nullable
   private Frustum capturedFrustum;
   @Nullable
   private BlockPos lastTranslucentSortBlockPos;
   private int translucencyResortIterationIndex;
   private static int fogTargetRgb = -1;
   private static float fogR = -1.0F;
   private static float fogG = -1.0F;
   private static float fogB = -1.0F;
   private static long fogLastNanos = 0L;
   private static final float FOG_SPEED = 4.0F;

   public static int getLightColor(BlockAndTintGetter arg0_mf230b822c1f7116c, BlockState arg1_mf230b822c1f7116c, BlockPos arg2_mf230b822c1f7116c) {
      if (arg1_mf230b822c1f7116c.emissiveRendering(arg0_mf230b822c1f7116c, arg2_mf230b822c1f7116c)) {
         return 15728880;
      }

      int local3_2_mf230b822c1f7116c = arg0_mf230b822c1f7116c.getBrightness(LightLayer.SKY, arg2_mf230b822c1f7116c);
      int local4_3_mf230b822c1f7116c = arg0_mf230b822c1f7116c.getBrightness(LightLayer.BLOCK, arg2_mf230b822c1f7116c);
      int local5_4_mf230b822c1f7116c = arg1_mf230b822c1f7116c.getLightEmission();
      if (local4_3_mf230b822c1f7116c < local5_4_mf230b822c1f7116c) {
         local4_3_mf230b822c1f7116c = local5_4_mf230b822c1f7116c;
      }

      return local3_2_mf230b822c1f7116c << 20 | local4_3_mf230b822c1f7116c << 4;
   }

   private void renderSectionLayer(
      RenderType arg0_mf914562864bfd422,
      double arg1_mf914562864bfd422,
      double arg2_mf914562864bfd422,
      double arg3_mf914562864bfd422,
      Matrix4f arg4_mf914562864bfd422,
      Matrix4f arg5_mf914562864bfd422
   ) {
      RenderSystem.assertOnRenderThread();
      sg.ShaderPackManager.setTerrainRenderStage(arg0_mf914562864bfd422);
      Zone local10_1_mf914562864bfd422 = Profiler.get().zone(() -> "render_" + arg0_mf914562864bfd422.name);
      local10_1_mf914562864bfd422.addText(arg0_mf914562864bfd422::toString);
      boolean local11_4_mf914562864bfd422 = arg0_mf914562864bfd422 != RenderType.translucent();
      ObjectListIterator<SectionRenderDispatcher.RenderSection> local12_7_mf914562864bfd422 = this.visibleSections
         .listIterator(local11_4_mf914562864bfd422 ? 0 : this.visibleSections.size());
      arg0_mf914562864bfd422.setupRenderState();
      CompiledShaderProgram local13_8_mf914562864bfd422 = RenderSystem.getShader();
      if (local13_8_mf914562864bfd422 == null) {
         arg0_mf914562864bfd422.clearRenderState();
         local10_1_mf914562864bfd422.close();
      } else {
         local13_8_mf914562864bfd422.setDefaultUniforms(VertexFormat.Mode.QUADS, arg4_mf914562864bfd422, arg5_mf914562864bfd422, this.minecraft.getWindow());
         local13_8_mf914562864bfd422.apply();
         Uniform local14_10_mf914562864bfd422 = local13_8_mf914562864bfd422.getUniform("Contrast");
         if (local14_10_mf914562864bfd422 != null) {
            local14_10_mf914562864bfd422.set(CustomWorld.getBlockContrastStrength());
            local14_10_mf914562864bfd422.upload();
         }

         Uniform local15_12_mf914562864bfd422 = local13_8_mf914562864bfd422.MODEL_OFFSET;

         while (local11_4_mf914562864bfd422 ? local12_7_mf914562864bfd422.hasNext() : local12_7_mf914562864bfd422.hasPrevious()) {
            SectionRenderDispatcher.RenderSection local16_17_mf914562864bfd422 = local11_4_mf914562864bfd422
               ? local12_7_mf914562864bfd422.next()
               : local12_7_mf914562864bfd422.previous();
            if (!local16_17_mf914562864bfd422.getCompiled().isEmpty(arg0_mf914562864bfd422)) {
               VertexBuffer local17_18_mf914562864bfd422 = local16_17_mf914562864bfd422.getBuffer(arg0_mf914562864bfd422);
               BlockPos local18_19_mf914562864bfd422 = local16_17_mf914562864bfd422.getOrigin();
               if (local15_12_mf914562864bfd422 != null) {
                  local15_12_mf914562864bfd422.set(
                     (float)(local18_19_mf914562864bfd422.getX() - arg1_mf914562864bfd422),
                     (float)(local18_19_mf914562864bfd422.getY() - arg2_mf914562864bfd422),
                     (float)(local18_19_mf914562864bfd422.getZ() - arg3_mf914562864bfd422)
                  );
                  local15_12_mf914562864bfd422.upload();
               }

               local17_18_mf914562864bfd422.bind();
               local17_18_mf914562864bfd422.draw();
            }
         }

         if (local15_12_mf914562864bfd422 != null) {
            local15_12_mf914562864bfd422.set(0.0F, 0.0F, 0.0F);
         }

         local13_8_mf914562864bfd422.clear();
         VertexBuffer.unbind();
         local10_1_mf914562864bfd422.close();
         arg0_mf914562864bfd422.clearRenderState();
      }
   }

   public double getTotalSections() {
      return this.viewArea.sections.length;
   }

   public int countRenderedSections() {
      int local1_1_m71bbaaf0b4f4430a = 0;

      for (SectionRenderDispatcher.RenderSection local3_3_m71bbaaf0b4f4430a : this.visibleSections) {
         if (local3_3_m71bbaaf0b4f4430a.getCompiled().hasRenderableLayers()) {
            local1_1_m71bbaaf0b4f4430a++;
         }
      }

      return local1_1_m71bbaaf0b4f4430a;
   }

   private void addMainPass(
      FrameGraphBuilder arg0_m67c62801fea0d874,
      Frustum arg1_m67c62801fea0d874,
      Camera arg2_m67c62801fea0d874,
      Matrix4f arg3_m67c62801fea0d874,
      Matrix4f arg4_m67c62801fea0d874,
      FogParameters arg5_m67c62801fea0d874,
      boolean arg6_m67c62801fea0d874,
      boolean arg7_m67c62801fea0d874,
      DeltaTracker arg8_m67c62801fea0d874,
      ProfilerFiller arg9_m67c62801fea0d874
   ) {
      FramePass local11_1_m67c62801fea0d874 = arg0_m67c62801fea0d874.addPass("main");
      this.targets.main = local11_1_m67c62801fea0d874.readsAndWrites(this.targets.main);
      if (this.targets.translucent != null) {
         this.targets.translucent = local11_1_m67c62801fea0d874.readsAndWrites(this.targets.translucent);
      }

      if (this.targets.itemEntity != null) {
         this.targets.itemEntity = local11_1_m67c62801fea0d874.readsAndWrites(this.targets.itemEntity);
      }

      if (this.targets.weather != null) {
         this.targets.weather = local11_1_m67c62801fea0d874.readsAndWrites(this.targets.weather);
      }

      if (arg7_m67c62801fea0d874 && this.targets.entityOutline != null) {
         this.targets.entityOutline = local11_1_m67c62801fea0d874.readsAndWrites(this.targets.entityOutline);
      }

      ResourceHandle<RenderTarget> local12_6_m67c62801fea0d874 = this.targets.main;
      ResourceHandle<RenderTarget> local13_7_m67c62801fea0d874 = this.targets.translucent;
      ResourceHandle<RenderTarget> local14_8_m67c62801fea0d874 = this.targets.itemEntity;
      ResourceHandle<RenderTarget> local15_9_m67c62801fea0d874 = this.targets.weather;
      ResourceHandle<RenderTarget> local16_10_m67c62801fea0d874 = this.targets.entityOutline;
      local11_1_m67c62801fea0d874.executes(
         () -> {
            RenderSystem.setShaderFog(arg5_m67c62801fea0d874);
            float local14_1_m20f4c1c22f085a32 = arg8_m67c62801fea0d874.getGameTimeDeltaPartialTick(false);
            Vec3 local15_2_m20f4c1c22f085a32 = arg2_m67c62801fea0d874.getPosition();
            double local16_3_m20f4c1c22f085a32 = local15_2_m20f4c1c22f085a32.x();
            double local18_4_m20f4c1c22f085a32 = local15_2_m20f4c1c22f085a32.y();
            double local20_5_m20f4c1c22f085a32 = local15_2_m20f4c1c22f085a32.z();
            arg9_m67c62801fea0d874.push("terrain");
            this.renderSectionLayer(
               RenderType.solid(),
               local16_3_m20f4c1c22f085a32,
               local18_4_m20f4c1c22f085a32,
               local20_5_m20f4c1c22f085a32,
               arg3_m67c62801fea0d874,
               arg4_m67c62801fea0d874
            );
            this.renderSectionLayer(
               RenderType.cutoutMipped(),
               local16_3_m20f4c1c22f085a32,
               local18_4_m20f4c1c22f085a32,
               local20_5_m20f4c1c22f085a32,
               arg3_m67c62801fea0d874,
               arg4_m67c62801fea0d874
            );
            this.renderSectionLayer(
               RenderType.cutout(),
               local16_3_m20f4c1c22f085a32,
               local18_4_m20f4c1c22f085a32,
               local20_5_m20f4c1c22f085a32,
               arg3_m67c62801fea0d874,
               arg4_m67c62801fea0d874
            );
            if (this.level.effects().constantAmbientLight()) {
               com.mojang.blaze3d.platform.Lighting.setupNetherLevel();
            } else {
               com.mojang.blaze3d.platform.Lighting.setupLevel();
            }

            if (local14_8_m67c62801fea0d874 != null) {
               local14_8_m67c62801fea0d874.get().setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
               local14_8_m67c62801fea0d874.get().clear();
               local14_8_m67c62801fea0d874.get().copyDepthFrom(this.minecraft.getMainRenderTarget());
               local12_6_m67c62801fea0d874.get().bindWrite(false);
            }

            if (local15_9_m67c62801fea0d874 != null) {
               local15_9_m67c62801fea0d874.get().setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
               local15_9_m67c62801fea0d874.get().clear();
            }

            if (this.shouldShowEntityOutlines() && local16_10_m67c62801fea0d874 != null) {
               local16_10_m67c62801fea0d874.get().setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
               local16_10_m67c62801fea0d874.get().clear();
               local12_6_m67c62801fea0d874.get().bindWrite(false);
            }

            PoseStack local22_11_m20f4c1c22f085a32 = new PoseStack();
            MultiBufferSource.BufferSource local23_12_m20f4c1c22f085a32 = this.renderBuffers.bufferSource();
            MultiBufferSource.BufferSource local24_13_m20f4c1c22f085a32 = this.renderBuffers.crumblingBufferSource();
            BritvaClient.getInstance().getEventBus().post(new RenderEvent.WorldRenderStageEvent.PreEntitiesRenderEvent(MinecraftAccess.partialTick));
            sg.EntityChamsRenderCoordinator.prepare();
            arg9_m67c62801fea0d874.popPush("entities");
            sg.ShaderPackManager.setRenderStage(11);
            this.renderEntities(
               local22_11_m20f4c1c22f085a32, local23_12_m20f4c1c22f085a32, arg2_m67c62801fea0d874, arg8_m67c62801fea0d874, this.visibleEntities
            );
            sg.ShaderPackManager.setRenderedEntity((Entity)null, local23_12_m20f4c1c22f085a32::endBatch);
            BritvaClient.getInstance().getEventBus().post(new RenderEvent.WorldRenderStageEvent.PostEntitiesRenderEvent(MinecraftAccess.partialTick));
            local23_12_m20f4c1c22f085a32.endLastBatch();
            this.checkPoseStack(local22_11_m20f4c1c22f085a32);
            arg9_m67c62801fea0d874.popPush("blockentities");
            sg.ShaderPackManager.setRenderStage(12);
            this.renderBlockEntities(
               local22_11_m20f4c1c22f085a32, local23_12_m20f4c1c22f085a32, local24_13_m20f4c1c22f085a32, arg2_m67c62801fea0d874, local14_1_m20f4c1c22f085a32
            );
            sg.ShaderPackManager.setRenderedBlockEntity((BlockEntity)null, local23_12_m20f4c1c22f085a32::endBatch);
            local23_12_m20f4c1c22f085a32.endLastBatch();
            this.checkPoseStack(local22_11_m20f4c1c22f085a32);
            local23_12_m20f4c1c22f085a32.endBatch(RenderType.solid());
            local23_12_m20f4c1c22f085a32.endBatch(RenderType.endPortal());
            local23_12_m20f4c1c22f085a32.endBatch(RenderType.endGateway());
            local23_12_m20f4c1c22f085a32.endBatch(Sheets.solidBlockSheet());
            local23_12_m20f4c1c22f085a32.endBatch(Sheets.cutoutBlockSheet());
            local23_12_m20f4c1c22f085a32.endBatch(Sheets.bedSheet());
            local23_12_m20f4c1c22f085a32.endBatch(Sheets.shulkerBoxSheet());
            local23_12_m20f4c1c22f085a32.endBatch(Sheets.signSheet());
            local23_12_m20f4c1c22f085a32.endBatch(Sheets.hangingSignSheet());
            local23_12_m20f4c1c22f085a32.endBatch(Sheets.chestSheet());
            this.renderBuffers.outlineBufferSource().endOutlineBatch();
            if (arg6_m67c62801fea0d874) {
               sg.ShaderPackManager.setRenderStage(14);
               this.renderBlockOutline(arg2_m67c62801fea0d874, local23_12_m20f4c1c22f085a32, local22_11_m20f4c1c22f085a32, false);
               sg.ShaderPackManager.setRenderStage(0);
            }

            arg9_m67c62801fea0d874.popPush("debug");
            sg.ShaderPackManager.setRenderStage(15);
            this.minecraft
               .debugRenderer
               .render(
                  local22_11_m20f4c1c22f085a32,
                  arg1_m67c62801fea0d874,
                  local23_12_m20f4c1c22f085a32,
                  local16_3_m20f4c1c22f085a32,
                  local18_4_m20f4c1c22f085a32,
                  local20_5_m20f4c1c22f085a32
               );
            local23_12_m20f4c1c22f085a32.endLastBatch();
            sg.ShaderPackManager.setRenderStage(0);
            this.checkPoseStack(local22_11_m20f4c1c22f085a32);
            local23_12_m20f4c1c22f085a32.endBatch(Sheets.translucentItemSheet());
            local23_12_m20f4c1c22f085a32.endBatch(Sheets.bannerSheet());
            local23_12_m20f4c1c22f085a32.endBatch(Sheets.shieldSheet());
            local23_12_m20f4c1c22f085a32.endBatch(RenderType.armorEntityGlint());
            local23_12_m20f4c1c22f085a32.endBatch(RenderType.glint());
            local23_12_m20f4c1c22f085a32.endBatch(RenderType.glintTranslucent());
            local23_12_m20f4c1c22f085a32.endBatch(RenderType.entityGlint());
            arg9_m67c62801fea0d874.popPush("destroyProgress");
            sg.ShaderPackManager.setRenderStage(13);
            this.renderBlockDestroyAnimation(local22_11_m20f4c1c22f085a32, arg2_m67c62801fea0d874, local24_13_m20f4c1c22f085a32);
            local24_13_m20f4c1c22f085a32.endBatch();
            sg.ShaderPackManager.setRenderStage(0);
            this.checkPoseStack(local22_11_m20f4c1c22f085a32);
            local23_12_m20f4c1c22f085a32.endBatch(RenderType.waterMask());
            local23_12_m20f4c1c22f085a32.endBatch();
            if (local13_7_m67c62801fea0d874 != null) {
               local13_7_m67c62801fea0d874.get().setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
               local13_7_m67c62801fea0d874.get().clear();
               local13_7_m67c62801fea0d874.get().copyDepthFrom(local12_6_m67c62801fea0d874.get());
            }

            arg9_m67c62801fea0d874.popPush("translucent");
            sg.ShaderPackManager.beginTranslucentPass();
            this.renderSectionLayer(
               RenderType.translucent(),
               local16_3_m20f4c1c22f085a32,
               local18_4_m20f4c1c22f085a32,
               local20_5_m20f4c1c22f085a32,
               arg3_m67c62801fea0d874,
               arg4_m67c62801fea0d874
            );
            arg9_m67c62801fea0d874.popPush("string");
            this.renderSectionLayer(
               RenderType.tripwire(),
               local16_3_m20f4c1c22f085a32,
               local18_4_m20f4c1c22f085a32,
               local20_5_m20f4c1c22f085a32,
               arg3_m67c62801fea0d874,
               arg4_m67c62801fea0d874
            );
            if (arg6_m67c62801fea0d874) {
               sg.ShaderPackManager.setRenderStage(14);
               this.renderBlockOutline(arg2_m67c62801fea0d874, local23_12_m20f4c1c22f085a32, local22_11_m20f4c1c22f085a32, true);
               sg.ShaderPackManager.setRenderStage(0);
            }

            local23_12_m20f4c1c22f085a32.endBatch();
            arg9_m67c62801fea0d874.pop();
            BritvaClient.getInstance().getEventBus().post(new RenderEvent.WorldRenderStageEvent.PostWorldRenderEvent(MinecraftAccess.partialTick));
         }
      );
   }

   public void addParticle(
      ParticleOptions arg0_mddf1ecd0d46f77da,
      boolean arg1_mddf1ecd0d46f77da,
      boolean arg2_mddf1ecd0d46f77da,
      double arg3_mddf1ecd0d46f77da,
      double arg4_mddf1ecd0d46f77da,
      double arg5_mddf1ecd0d46f77da,
      double arg6_mddf1ecd0d46f77da,
      double arg7_mddf1ecd0d46f77da,
      double arg8_mddf1ecd0d46f77da
   ) {
      try {
         this.addParticleInternal(
            arg0_mddf1ecd0d46f77da,
            arg1_mddf1ecd0d46f77da,
            arg2_mddf1ecd0d46f77da,
            arg3_mddf1ecd0d46f77da,
            arg4_mddf1ecd0d46f77da,
            arg5_mddf1ecd0d46f77da,
            arg6_mddf1ecd0d46f77da,
            arg7_mddf1ecd0d46f77da,
            arg8_mddf1ecd0d46f77da
         );
      } catch (Throwable local16_3_mddf1ecd0d46f77da) {
         CrashReport local17_4_mddf1ecd0d46f77da = CrashReport.forThrowable(local16_3_mddf1ecd0d46f77da, "Exception while adding particle");
         CrashReportCategory local18_5_mddf1ecd0d46f77da = local17_4_mddf1ecd0d46f77da.addCategory("Particle being added");
         local18_5_mddf1ecd0d46f77da.setDetail("ID", BuiltInRegistries.PARTICLE_TYPE.getKey(arg0_mddf1ecd0d46f77da.getType()));
         local18_5_mddf1ecd0d46f77da.setDetail(
            "Parameters",
            () -> ParticleTypes.CODEC.encodeStart(this.level.registryAccess().createSerializationContext(NbtOps.INSTANCE), arg0_mddf1ecd0d46f77da).toString()
         );
         local18_5_mddf1ecd0d46f77da.setDetail(
            "Position", () -> CrashReportCategory.formatLocation(this.level, arg3_mddf1ecd0d46f77da, arg4_mddf1ecd0d46f77da, arg5_mddf1ecd0d46f77da)
         );
         throw new ReportedException(local17_4_mddf1ecd0d46f77da);
      }
   }

   public void blockChanged(
      BlockGetter arg0_mcdcf0dcc4de90fe1,
      BlockPos arg1_mcdcf0dcc4de90fe1,
      BlockState arg2_mcdcf0dcc4de90fe1,
      BlockState arg3_mcdcf0dcc4de90fe1,
      int arg4_mcdcf0dcc4de90fe1
   ) {
      this.setBlockDirty(arg1_mcdcf0dcc4de90fe1, (arg4_mcdcf0dcc4de90fe1 & 8) != 0);
   }

   private void compileSections(Camera arg0_m95f72099be33fa16) {
      ProfilerFiller local2_1_m95f72099be33fa16 = Profiler.get();
      local2_1_m95f72099be33fa16.push("populate_sections_to_compile");
      RenderRegionCache local3_2_m95f72099be33fa16 = new RenderRegionCache();
      BlockPos local4_3_m95f72099be33fa16 = arg0_m95f72099be33fa16.getBlockPosition();
      List<SectionRenderDispatcher.RenderSection> local5_4_m95f72099be33fa16 = Lists.newArrayList();

      for (SectionRenderDispatcher.RenderSection local7_6_m95f72099be33fa16 : this.visibleSections) {
         if (local7_6_m95f72099be33fa16.isDirty() && local7_6_m95f72099be33fa16.hasAllNeighbors()) {
            boolean local8_7_m95f72099be33fa16 = false;
            if (this.minecraft.options.prioritizeChunkUpdates().get() == PrioritizeChunkUpdates.NEARBY) {
               BlockPos local9_8_m95f72099be33fa16 = local7_6_m95f72099be33fa16.getOrigin().offset(8, 8, 8);
               local8_7_m95f72099be33fa16 = local9_8_m95f72099be33fa16.distSqr(local4_3_m95f72099be33fa16) < 768.0
                  || local7_6_m95f72099be33fa16.isDirtyFromPlayer();
            } else if (this.minecraft.options.prioritizeChunkUpdates().get() == PrioritizeChunkUpdates.PLAYER_AFFECTED) {
               local8_7_m95f72099be33fa16 = local7_6_m95f72099be33fa16.isDirtyFromPlayer();
            }

            if (local8_7_m95f72099be33fa16) {
               local2_1_m95f72099be33fa16.push("build_near_sync");
               this.sectionRenderDispatcher.rebuildSectionSync(local7_6_m95f72099be33fa16, local3_2_m95f72099be33fa16);
               local7_6_m95f72099be33fa16.setNotDirty();
               local2_1_m95f72099be33fa16.pop();
            } else {
               local5_4_m95f72099be33fa16.add(local7_6_m95f72099be33fa16);
            }
         }
      }

      local2_1_m95f72099be33fa16.popPush("upload");
      this.sectionRenderDispatcher.uploadAllPendingUploads();
      local2_1_m95f72099be33fa16.popPush("schedule_async_compile");

      for (SectionRenderDispatcher.RenderSection local7_19_m95f72099be33fa16 : local5_4_m95f72099be33fa16) {
         local7_19_m95f72099be33fa16.rebuildSectionAsync(this.sectionRenderDispatcher, local3_2_m95f72099be33fa16);
         local7_19_m95f72099be33fa16.setNotDirty();
      }

      local2_1_m95f72099be33fa16.pop();
      this.scheduleTranslucentSectionResort(arg0_m95f72099be33fa16.getPosition());
   }

   public void setBlocksDirty(
      int arg0_m1b5ce868c7779a32,
      int arg1_m1b5ce868c7779a32,
      int arg2_m1b5ce868c7779a32,
      int arg3_m1b5ce868c7779a32,
      int arg4_m1b5ce868c7779a32,
      int arg5_m1b5ce868c7779a32
   ) {
      for (int local7_1_m1b5ce868c7779a32 = arg2_m1b5ce868c7779a32 - 1; local7_1_m1b5ce868c7779a32 <= arg5_m1b5ce868c7779a32 + 1; local7_1_m1b5ce868c7779a32++) {
         for (int local8_2_m1b5ce868c7779a32 = arg0_m1b5ce868c7779a32 - 1;
            local8_2_m1b5ce868c7779a32 <= arg3_m1b5ce868c7779a32 + 1;
            local8_2_m1b5ce868c7779a32++
         ) {
            for (int local9_3_m1b5ce868c7779a32 = arg1_m1b5ce868c7779a32 - 1;
               local9_3_m1b5ce868c7779a32 <= arg4_m1b5ce868c7779a32 + 1;
               local9_3_m1b5ce868c7779a32++
            ) {
               this.setSectionDirty(
                  SectionPos.blockToSectionCoord(local8_2_m1b5ce868c7779a32),
                  SectionPos.blockToSectionCoord(local9_3_m1b5ce868c7779a32),
                  SectionPos.blockToSectionCoord(local7_1_m1b5ce868c7779a32)
               );
            }
         }
      }
   }

   public void doEntityOutline() {
      if (this.shouldShowEntityOutlines()) {
         RenderSystem.enableBlend();
         RenderSystem.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ZERO,
            GlStateManager.DestFactor.ONE
         );
         this.entityOutlineTarget.blitAndBlendToScreen(this.minecraft.getWindow().getWidth(), this.minecraft.getWindow().getHeight());
         RenderSystem.disableBlend();
         RenderSystem.defaultBlendFunc();
      }
   }

   @Nullable
   public RenderTarget getItemEntityTarget() {
      return this.targets.itemEntity != null ? this.targets.itemEntity.get() : null;
   }

   private void addParticlesPass(
      FrameGraphBuilder arg0_m5270ffcdee246289, Camera arg1_m5270ffcdee246289, float arg2_m5270ffcdee246289, FogParameters arg3_m5270ffcdee246289
   ) {
      FramePass local5_1_m5270ffcdee246289 = arg0_m5270ffcdee246289.addPass("particles");
      if (this.targets.particles != null) {
         this.targets.particles = local5_1_m5270ffcdee246289.readsAndWrites(this.targets.particles);
         local5_1_m5270ffcdee246289.reads(this.targets.main);
      } else {
         this.targets.main = local5_1_m5270ffcdee246289.readsAndWrites(this.targets.main);
      }

      ResourceHandle<RenderTarget> local6_4_m5270ffcdee246289 = this.targets.main;
      ResourceHandle<RenderTarget> local7_5_m5270ffcdee246289 = this.targets.particles;
      sg.ShaderPackManager.setParticleRenderer(
         () -> this.minecraft.particleEngine.render(arg1_m5270ffcdee246289, arg2_m5270ffcdee246289, this.renderBuffers.bufferSource(), sg.ShaderPackManager.deferredParticleFilter())
      );
      local5_1_m5270ffcdee246289.executes(() -> {
         RenderSystem.setShaderFog(arg3_m5270ffcdee246289);
         if (local7_5_m5270ffcdee246289 != null) {
            local7_5_m5270ffcdee246289.get().setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
            local7_5_m5270ffcdee246289.get().clear();
            local7_5_m5270ffcdee246289.get().copyDepthFrom(local6_4_m5270ffcdee246289.get());
         }

         sg.ShaderPackManager.setRenderStage(19);
         this.minecraft.particleEngine.render(arg1_m5270ffcdee246289, arg2_m5270ffcdee246289, this.renderBuffers.bufferSource(), sg.ShaderPackManager.mainParticleFilter());
         sg.ShaderPackManager.setRenderStage(0);
      });
   }

   private void setSectionDirty(int arg0_m322ba509b9aa6f61, int arg1_m322ba509b9aa6f61, int arg2_m322ba509b9aa6f61, boolean arg3_m322ba509b9aa6f61) {
      if (this.viewArea != null) {
         this.viewArea.setDirty(arg0_m322ba509b9aa6f61, arg1_m322ba509b9aa6f61, arg2_m322ba509b9aa6f61, arg3_m322ba509b9aa6f61);
      }
   }

   private void checkPoseStack(PoseStack arg0_md5d453b745adf6d7) {
      if (!arg0_md5d453b745adf6d7.clear()) {
         throw new IllegalStateException("Pose stack not empty");
      }
   }

   public void tick() {
      if (this.level.tickRateManager().runsNormally()) {
         this.ticks++;
      }

      if (this.ticks % 20 == 0) {
         Iterator<BlockDestructionProgress> local1_2_m2c959d007efb9e99 = this.destroyingBlocks.values().iterator();

         while (local1_2_m2c959d007efb9e99.hasNext()) {
            BlockDestructionProgress local2_3_m2c959d007efb9e99 = local1_2_m2c959d007efb9e99.next();
            int local3_4_m2c959d007efb9e99 = local2_3_m2c959d007efb9e99.getUpdatedRenderTick();
            if (this.ticks - local3_4_m2c959d007efb9e99 > 400) {
               local1_2_m2c959d007efb9e99.remove();
               this.removeProgress(local2_3_m2c959d007efb9e99);
            }
         }
      }
   }

   private ParticleStatus calculateParticleLevel(boolean arg0_ma99fdc92124993ce) {
      ParticleStatus local2_1_ma99fdc92124993ce = this.minecraft.options.particles().get();
      if (arg0_ma99fdc92124993ce && local2_1_ma99fdc92124993ce == ParticleStatus.MINIMAL && this.level.random.nextInt(10) == 0) {
         local2_1_ma99fdc92124993ce = ParticleStatus.DECREASED;
      }

      if (local2_1_ma99fdc92124993ce == ParticleStatus.DECREASED && this.level.random.nextInt(3) == 0) {
         local2_1_ma99fdc92124993ce = ParticleStatus.MINIMAL;
      }

      return local2_1_ma99fdc92124993ce;
   }

   private void removeProgress(BlockDestructionProgress arg0_m3480fc98aea22707) {
      long local2_1_m3480fc98aea22707 = arg0_m3480fc98aea22707.getPos().asLong();
      Set<BlockDestructionProgress> local4_2_m3480fc98aea22707 = this.destructionProgress.get(local2_1_m3480fc98aea22707);
      local4_2_m3480fc98aea22707.remove(arg0_m3480fc98aea22707);
      if (local4_2_m3480fc98aea22707.isEmpty()) {
         this.destructionProgress.remove(local2_1_m3480fc98aea22707);
      }
   }

   private void britvaEffectPasses(FrameGraphBuilder arg0_m5c795973cf577339, Camera arg1_m5c795973cf577339, float arg2_m5c795973cf577339) {
      long local4_1_m5c795973cf577339 = this.level.getGameTime();
      if (sg.ShaderPackManager.isShaderWorld(this.level)) {
         sg.ShaderPackManager.deferEffect(() -> {
            sg.BlockWaveRenderer.render(arg1_m5c795973cf577339, local4_1_m5c795973cf577339, arg2_m5c795973cf577339);
            sg.HitParticleBillboardRenderer.render(arg1_m5c795973cf577339, local4_1_m5c795973cf577339, arg2_m5c795973cf577339);
            sg.CombatAbilityPreviewRenderer.render(arg1_m5c795973cf577339, local4_1_m5c795973cf577339, arg2_m5c795973cf577339);
            sg.PlayerPoseEffectRenderer.render(arg1_m5c795973cf577339, local4_1_m5c795973cf577339, arg2_m5c795973cf577339);
            sg.SparkTrailBillboardRenderer.render(arg1_m5c795973cf577339, arg2_m5c795973cf577339);
            sg.SkinTrailWorldRenderer.render(arg1_m5c795973cf577339, arg2_m5c795973cf577339);
            sg.CloneTrailWorldRenderer.render(arg1_m5c795973cf577339, arg2_m5c795973cf577339);
            sg.FxMoteRenderer.render(arg1_m5c795973cf577339, arg2_m5c795973cf577339);
            sg.JumpRingRenderer.render(arg1_m5c795973cf577339, arg2_m5c795973cf577339);
         });
      } else {
         FramePass local6_3_m5c795973cf577339 = arg0_m5c795973cf577339.addPass("britva_hit_particles");
         this.targets.main = local6_3_m5c795973cf577339.readsAndWrites(this.targets.main);
         local6_3_m5c795973cf577339.executes(() -> {
            sg.BlockWaveRenderer.render(arg1_m5c795973cf577339, local4_1_m5c795973cf577339, arg2_m5c795973cf577339);
            sg.HitParticleBillboardRenderer.render(arg1_m5c795973cf577339, local4_1_m5c795973cf577339, arg2_m5c795973cf577339);
         });
         FramePass local7_4_m5c795973cf577339 = arg0_m5c795973cf577339.addPass("britva_ability_preview");
         this.targets.main = local7_4_m5c795973cf577339.readsAndWrites(this.targets.main);
         local7_4_m5c795973cf577339.executes(() -> sg.CombatAbilityPreviewRenderer.render(arg1_m5c795973cf577339, local4_1_m5c795973cf577339, arg2_m5c795973cf577339));
         FramePass local8_5_m5c795973cf577339 = arg0_m5c795973cf577339.addPass("britva_model_esp");
         this.targets.main = local8_5_m5c795973cf577339.readsAndWrites(this.targets.main);
         local8_5_m5c795973cf577339.executes(() -> sg.PlayerPoseEffectRenderer.render(arg1_m5c795973cf577339, local4_1_m5c795973cf577339, arg2_m5c795973cf577339));
         FramePass local9_6_m5c795973cf577339 = arg0_m5c795973cf577339.addPass("britva_fx_trail");
         this.targets.main = local9_6_m5c795973cf577339.readsAndWrites(this.targets.main);
         local9_6_m5c795973cf577339.executes(() -> {
            sg.SparkTrailBillboardRenderer.render(arg1_m5c795973cf577339, arg2_m5c795973cf577339);
            sg.SkinTrailWorldRenderer.render(arg1_m5c795973cf577339, arg2_m5c795973cf577339);
            sg.CloneTrailWorldRenderer.render(arg1_m5c795973cf577339, arg2_m5c795973cf577339);
         });
         FramePass local10_7_m5c795973cf577339 = arg0_m5c795973cf577339.addPass("britva_fx_particles");
         this.targets.main = local10_7_m5c795973cf577339.readsAndWrites(this.targets.main);
         local10_7_m5c795973cf577339.executes(() -> sg.FxMoteRenderer.render(arg1_m5c795973cf577339, arg2_m5c795973cf577339));
         FramePass local11_8_m5c795973cf577339 = arg0_m5c795973cf577339.addPass("britva_fx_jump_rings");
         this.targets.main = local11_8_m5c795973cf577339.readsAndWrites(this.targets.main);
         local11_8_m5c795973cf577339.executes(() -> sg.JumpRingRenderer.render(arg1_m5c795973cf577339, arg2_m5c795973cf577339));
      }
   }

   public void setSectionDirtyWithNeighbors(int arg0_me12619536eba37f0, int arg1_me12619536eba37f0, int arg2_me12619536eba37f0) {
      this.setSectionRangeDirty(
         arg0_me12619536eba37f0 - 1,
         arg1_me12619536eba37f0 - 1,
         arg2_me12619536eba37f0 - 1,
         arg0_me12619536eba37f0 + 1,
         arg1_me12619536eba37f0 + 1,
         arg2_me12619536eba37f0 + 1
      );
   }

   private static float[] fogThemeColor() {
      int local0_0_m4318991bbf8d95c1 = BritvaClient.getTheme().accentRed();
      int local1_1_m4318991bbf8d95c1 = BritvaClient.getTheme().accentGreen();
      int local2_2_m4318991bbf8d95c1 = BritvaClient.getTheme().accentBlue();
      int local3_3_m4318991bbf8d95c1 = local0_0_m4318991bbf8d95c1 << 16 | local1_1_m4318991bbf8d95c1 << 8 | local2_2_m4318991bbf8d95c1;
      long local4_4_m4318991bbf8d95c1 = System.nanoTime();
      if (fogR < 0.0F) {
         fogR = local0_0_m4318991bbf8d95c1;
         fogG = local1_1_m4318991bbf8d95c1;
         fogB = local2_2_m4318991bbf8d95c1;
         fogTargetRgb = local3_3_m4318991bbf8d95c1;
         fogLastNanos = local4_4_m4318991bbf8d95c1;
         return new float[]{fogR, fogG, fogB};
      }

      float local6_6_m4318991bbf8d95c1 = (float)(local4_4_m4318991bbf8d95c1 - fogLastNanos) / 1.0E9F;
      fogLastNanos = local4_4_m4318991bbf8d95c1;
      if (local6_6_m4318991bbf8d95c1 < 0.0F) {
         local6_6_m4318991bbf8d95c1 = 0.0F;
      }

      if (local6_6_m4318991bbf8d95c1 > 0.1F) {
         local6_6_m4318991bbf8d95c1 = 0.1F;
      }

      fogTargetRgb = local3_3_m4318991bbf8d95c1;
      float local7_9_m4318991bbf8d95c1 = 1.0F - (float)Math.exp(-4.0F * local6_6_m4318991bbf8d95c1);
      fogR = fogR + (local0_0_m4318991bbf8d95c1 - fogR) * local7_9_m4318991bbf8d95c1;
      fogG = fogG + (local1_1_m4318991bbf8d95c1 - fogG) * local7_9_m4318991bbf8d95c1;
      fogB = fogB + (local2_2_m4318991bbf8d95c1 - fogB) * local7_9_m4318991bbf8d95c1;
      return new float[]{fogR, fogG, fogB};
   }

   @Nullable
   public RenderTarget getCloudsTarget() {
      return this.targets.clouds != null ? this.targets.clouds.get() : null;
   }

   @Nullable
   public RenderTarget getWeatherTarget() {
      return this.targets.weather != null ? this.targets.weather.get() : null;
   }

   public void needsUpdate() {
      this.sectionOcclusionGraph.invalidate();
      this.cloudRenderer.markForRebuild();
   }

   @Nullable
   public RenderTarget getParticlesTarget() {
      return this.targets.particles != null ? this.targets.particles.get() : null;
   }

   public void killFrustum() {
      this.capturedFrustum = null;
   }

   protected boolean shouldShowEntityOutlines() {
      return !this.minecraft.gameRenderer.isPanoramicMode() && this.entityOutlineTarget != null && this.minecraft.player != null;
   }

   public <T extends ParticleOptions> void addParticle(
      T arg0_ma558c2ac39b29842,
      double arg1_ma558c2ac39b29842,
      double arg2_ma558c2ac39b29842,
      double arg3_ma558c2ac39b29842,
      double arg4_ma558c2ac39b29842,
      double arg5_ma558c2ac39b29842,
      double arg6_ma558c2ac39b29842
   ) {
      this.addParticle(
         arg0_ma558c2ac39b29842,
         arg0_ma558c2ac39b29842.getType().getOverrideLimiter(),
         arg1_ma558c2ac39b29842,
         arg2_ma558c2ac39b29842,
         arg3_ma558c2ac39b29842,
         arg4_ma558c2ac39b29842,
         arg5_ma558c2ac39b29842,
         arg6_ma558c2ac39b29842
      );
   }

   private boolean doesMobEffectBlockSky(Camera arg0_m68eafc53691bf7be) {
      return arg0_m68eafc53691bf7be.getEntity() instanceof LivingEntity local2_1_m68eafc53691bf7be
         ? local2_1_m68eafc53691bf7be.hasEffect(MobEffects.BLINDNESS) || local2_1_m68eafc53691bf7be.hasEffect(MobEffects.DARKNESS)
         : false;
   }

   @Nullable
   private PostChain getTransparencyChain() {
      if (!Minecraft.useShaderTransparency()) {
         return null;
      }

      PostChain local1_2_m4167a19933451bfc = this.minecraft.getShaderManager().getPostChain(TRANSPARENCY_POST_CHAIN_ID, LevelTargetBundle.SORTING_TARGETS);
      if (local1_2_m4167a19933451bfc == null) {
         this.minecraft.options.graphicsMode().set(GraphicsStatus.FANCY);
         this.minecraft.options.save();
      }

      return local1_2_m4167a19933451bfc;
   }

   public void onChunkReadyToRender(ChunkPos arg0_md0a2cc58aced3797) {
      this.sectionOcclusionGraph.onChunkReadyToRender(arg0_md0a2cc58aced3797);
   }

   private void renderBlockEntities(
      PoseStack arg0_mf50472365726956b,
      MultiBufferSource.BufferSource arg1_mf50472365726956b,
      MultiBufferSource.BufferSource arg2_mf50472365726956b,
      Camera arg3_mf50472365726956b,
      float arg4_mf50472365726956b
   ) {
      Vec3 local6_1_mf50472365726956b = arg3_mf50472365726956b.getPosition();
      double local7_2_mf50472365726956b = local6_1_mf50472365726956b.x();
      double local9_3_mf50472365726956b = local6_1_mf50472365726956b.y();
      double local11_4_mf50472365726956b = local6_1_mf50472365726956b.z();

      for (SectionRenderDispatcher.RenderSection local14_6_mf50472365726956b : this.visibleSections) {
         List<BlockEntity> local15_7_mf50472365726956b = local14_6_mf50472365726956b.getCompiled().getRenderableBlockEntities();
         if (!local15_7_mf50472365726956b.isEmpty()) {
            for (BlockEntity local17_9_mf50472365726956b : local15_7_mf50472365726956b) {
               BlockPos local18_10_mf50472365726956b = local17_9_mf50472365726956b.getBlockPos();
               MultiBufferSource local19_11_mf50472365726956b = arg1_mf50472365726956b;
               arg0_mf50472365726956b.pushPose();
               arg0_mf50472365726956b.translate(
                  local18_10_mf50472365726956b.getX() - local7_2_mf50472365726956b,
                  local18_10_mf50472365726956b.getY() - local9_3_mf50472365726956b,
                  local18_10_mf50472365726956b.getZ() - local11_4_mf50472365726956b
               );
               SortedSet<BlockDestructionProgress> local20_12_mf50472365726956b = this.destructionProgress.get(local18_10_mf50472365726956b.asLong());
               if (local20_12_mf50472365726956b != null && !local20_12_mf50472365726956b.isEmpty()) {
                  int local21_13_mf50472365726956b = local20_12_mf50472365726956b.last().getProgress();
                  if (local21_13_mf50472365726956b >= 0) {
                     PoseStack.Pose local22_14_mf50472365726956b = arg0_mf50472365726956b.last();
                     VertexConsumer local23_15_mf50472365726956b = new com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator(
                        arg2_mf50472365726956b.getBuffer(ModelBakery.DESTROY_TYPES.get(local21_13_mf50472365726956b)), local22_14_mf50472365726956b, 1.0F
                     );
                     local19_11_mf50472365726956b = arg2_m92d14a9c616f551c -> {
                        VertexConsumer local3_1_m92d14a9c616f551c = arg1_mf50472365726956b.getBuffer(arg2_m92d14a9c616f551c);
                        return arg2_m92d14a9c616f551c.affectsCrumbling()
                           ? VertexMultiConsumer.create(local23_15_mf50472365726956b, local3_1_m92d14a9c616f551c)
                           : local3_1_m92d14a9c616f551c;
                     };
                  }
               }

               sg.ShaderPackManager.setRenderedBlockEntity(local17_9_mf50472365726956b, arg1_mf50472365726956b::endBatch);
               this.blockEntityRenderDispatcher
                  .render(local17_9_mf50472365726956b, arg4_mf50472365726956b, arg0_mf50472365726956b, local19_11_mf50472365726956b);
               if (sg.EntityChamsRenderCoordinator.isStorageChamsEnabled() && sg.EntityChamsRenderCoordinator.isStorageTarget(local17_9_mf50472365726956b)) {
                  this.blockEntityRenderDispatcher
                     .render(
                        local17_9_mf50472365726956b,
                        arg4_mf50472365726956b,
                        arg0_mf50472365726956b,
                        sg.EntityChamsRenderCoordinator.wrap(arg1_mf50472365726956b)
                     );
               }

               arg0_mf50472365726956b.popPose();
            }
         }
      }

      synchronized (this.globalBlockEntities) {
         for (BlockEntity local15_23_mf50472365726956b : this.globalBlockEntities) {
            BlockPos local16_24_mf50472365726956b = local15_23_mf50472365726956b.getBlockPos();
            arg0_mf50472365726956b.pushPose();
            arg0_mf50472365726956b.translate(
               local16_24_mf50472365726956b.getX() - local7_2_mf50472365726956b,
               local16_24_mf50472365726956b.getY() - local9_3_mf50472365726956b,
               local16_24_mf50472365726956b.getZ() - local11_4_mf50472365726956b
            );
            sg.ShaderPackManager.setRenderedBlockEntity(local15_23_mf50472365726956b, arg1_mf50472365726956b::endBatch);
            this.blockEntityRenderDispatcher.render(local15_23_mf50472365726956b, arg4_mf50472365726956b, arg0_mf50472365726956b, arg1_mf50472365726956b);
            arg0_mf50472365726956b.popPose();
         }
      }
   }

   public void initOutline() {
      if (this.entityOutlineTarget != null) {
         this.entityOutlineTarget.destroyBuffers();
      }

      this.entityOutlineTarget = new com.mojang.blaze3d.pipeline.TextureTarget(this.minecraft.getWindow().getWidth(), this.minecraft.getWindow().getHeight(), true);
      this.entityOutlineTarget.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
   }

   public void captureFrustum() {
      this.captureFrustum = true;
   }

   @Nullable
   public RenderTarget entityOutlineTarget() {
      return this.targets.entityOutline != null ? this.targets.entityOutline.get() : null;
   }

   public void setLevel(@Nullable ClientLevel arg0_m7efc7af2bbf8f78e) {
      this.lastCameraSectionX = Integer.MIN_VALUE;
      this.lastCameraSectionY = Integer.MIN_VALUE;
      this.lastCameraSectionZ = Integer.MIN_VALUE;
      this.entityRenderDispatcher.setLevel(arg0_m7efc7af2bbf8f78e);
      this.level = arg0_m7efc7af2bbf8f78e;
      if (arg0_m7efc7af2bbf8f78e != null) {
         this.allChanged();
      } else {
         if (this.viewArea != null) {
            this.viewArea.releaseAllBuffers();
            this.viewArea = null;
         }

         if (this.sectionRenderDispatcher != null) {
            this.sectionRenderDispatcher.dispose();
         }

         this.sectionRenderDispatcher = null;
         this.globalBlockEntities.clear();
         this.sectionOcclusionGraph.waitAndReset(null);
         this.clearVisibleSections();
      }
   }

   public void setSectionDirty(int arg0_m3348af15dfa35b1b, int arg1_m3348af15dfa35b1b, int arg2_m3348af15dfa35b1b) {
      this.setSectionDirty(arg0_m3348af15dfa35b1b, arg1_m3348af15dfa35b1b, arg2_m3348af15dfa35b1b, false);
   }

   private boolean collectVisibleEntities(Camera arg0_m5cb737e50c39c5fc, Frustum arg1_m5cb737e50c39c5fc, List<Entity> arg2_m5cb737e50c39c5fc) {
      Vec3 local4_1_m5cb737e50c39c5fc = arg0_m5cb737e50c39c5fc.getPosition();
      double local5_2_m5cb737e50c39c5fc = local4_1_m5cb737e50c39c5fc.x();
      double local7_3_m5cb737e50c39c5fc = local4_1_m5cb737e50c39c5fc.y();
      double local9_4_m5cb737e50c39c5fc = local4_1_m5cb737e50c39c5fc.z();
      boolean local11_5_m5cb737e50c39c5fc = false;
      boolean local12_6_m5cb737e50c39c5fc = this.shouldShowEntityOutlines();
      Entity.setViewScale(Mth.clamp(this.minecraft.options.getEffectiveRenderDistance() / 8.0, 1.0, 2.5) * this.minecraft.options.entityDistanceScaling().get());

      for (Entity local14_8_m5cb737e50c39c5fc : this.level.entitiesForRendering()) {
         if (this.entityRenderDispatcher
               .shouldRender(
                  local14_8_m5cb737e50c39c5fc, arg1_m5cb737e50c39c5fc, local5_2_m5cb737e50c39c5fc, local7_3_m5cb737e50c39c5fc, local9_4_m5cb737e50c39c5fc
               )
            || local14_8_m5cb737e50c39c5fc.hasIndirectPassenger(this.minecraft.player)) {
            BlockPos local15_10_m5cb737e50c39c5fc = local14_8_m5cb737e50c39c5fc.blockPosition();
            if ((this.level.isOutsideBuildHeight(local15_10_m5cb737e50c39c5fc.getY()) || this.isSectionCompiled(local15_10_m5cb737e50c39c5fc))
               && (
                  local14_8_m5cb737e50c39c5fc != arg0_m5cb737e50c39c5fc.getEntity()
                     || arg0_m5cb737e50c39c5fc.isDetached()
                     || arg0_m5cb737e50c39c5fc.getEntity() instanceof LivingEntity && ((LivingEntity)arg0_m5cb737e50c39c5fc.getEntity()).isSleeping()
               )
               && (!(local14_8_m5cb737e50c39c5fc instanceof LocalPlayer) || arg0_m5cb737e50c39c5fc.getEntity() == local14_8_m5cb737e50c39c5fc)) {
               arg2_m5cb737e50c39c5fc.add(local14_8_m5cb737e50c39c5fc);
               if (local12_6_m5cb737e50c39c5fc && this.minecraft.shouldEntityAppearGlowing(local14_8_m5cb737e50c39c5fc)) {
                  local11_5_m5cb737e50c39c5fc = true;
               }
            }
         }
      }

      return local11_5_m5cb737e50c39c5fc;
   }

   public String getEntityStatistics() {
      return "E: " + this.visibleEntityCount + "/" + this.level.getEntityCount() + ", SD: " + this.level.getServerSimulationDistance();
   }

   private void addWeatherPass(
      FrameGraphBuilder arg0_m689f2314e350f4db, Vec3 arg1_m689f2314e350f4db, float arg2_m689f2314e350f4db, FogParameters arg3_m689f2314e350f4db
   ) {
      int local5_1_m689f2314e350f4db = this.minecraft.options.getEffectiveRenderDistance() * 16;
      float local6_2_m689f2314e350f4db = this.minecraft.gameRenderer.getDepthFar();
      FramePass local7_3_m689f2314e350f4db = arg0_m689f2314e350f4db.addPass("weather");
      if (this.targets.weather != null) {
         this.targets.weather = local7_3_m689f2314e350f4db.readsAndWrites(this.targets.weather);
      } else {
         this.targets.main = local7_3_m689f2314e350f4db.readsAndWrites(this.targets.main);
      }

      local7_3_m689f2314e350f4db.executes(() -> {
         RenderSystem.setShaderFog(arg3_m689f2314e350f4db);
         MultiBufferSource.BufferSource local6_1_me1b23769a5d50243 = this.renderBuffers.bufferSource();
         sg.ShaderPackManager.setRenderStage(21);
         this.weatherEffectRenderer.render(this.minecraft.level, local6_1_me1b23769a5d50243, this.ticks, arg2_m689f2314e350f4db, arg1_m689f2314e350f4db);
         local6_1_me1b23769a5d50243.endBatch();
         sg.ShaderPackManager.setRenderStage(0);
         sg.ShaderPackManager.setRenderStage(22);
         this.worldBorderRenderer.render(this.level.getWorldBorder(), arg1_m689f2314e350f4db, local5_1_m689f2314e350f4db, local6_2_m689f2314e350f4db);
         local6_1_me1b23769a5d50243.endBatch();
         sg.ShaderPackManager.setRenderStage(0);
      });
   }

   public void resize(int arg0_mfe763f83ba4083dd, int arg1_mfe763f83ba4083dd) {
      this.needsUpdate();
      if (this.entityOutlineTarget != null) {
         this.entityOutlineTarget.resize(arg0_mfe763f83ba4083dd, arg1_mfe763f83ba4083dd);
      }
   }

   private void renderEntities(
      PoseStack arg0_m74db74235ae62ad9,
      MultiBufferSource.BufferSource arg1_m74db74235ae62ad9,
      Camera arg2_m74db74235ae62ad9,
      DeltaTracker arg3_m74db74235ae62ad9,
      List<Entity> arg4_m74db74235ae62ad9
   ) {
      Vec3 local6_1_m74db74235ae62ad9 = arg2_m74db74235ae62ad9.getPosition();
      double local7_2_m74db74235ae62ad9 = local6_1_m74db74235ae62ad9.x();
      double local9_3_m74db74235ae62ad9 = local6_1_m74db74235ae62ad9.y();
      double local11_4_m74db74235ae62ad9 = local6_1_m74db74235ae62ad9.z();
      TickRateManager local13_5_m74db74235ae62ad9 = this.minecraft.level.tickRateManager();
      boolean local14_6_m74db74235ae62ad9 = this.shouldShowEntityOutlines();

      for (Entity local16_8_m74db74235ae62ad9 : arg4_m74db74235ae62ad9) {
         if (local16_8_m74db74235ae62ad9.tickCount == 0) {
            local16_8_m74db74235ae62ad9.xOld = local16_8_m74db74235ae62ad9.getX();
            local16_8_m74db74235ae62ad9.yOld = local16_8_m74db74235ae62ad9.getY();
            local16_8_m74db74235ae62ad9.zOld = local16_8_m74db74235ae62ad9.getZ();
         }

         MultiBufferSource local17_11_m74db74235ae62ad9;
         if (local14_6_m74db74235ae62ad9 && this.minecraft.shouldEntityAppearGlowing(local16_8_m74db74235ae62ad9)) {
            OutlineBufferSource local18_10_m74db74235ae62ad9 = this.renderBuffers.outlineBufferSource();
            local17_11_m74db74235ae62ad9 = local18_10_m74db74235ae62ad9;
            int local19_12_m74db74235ae62ad9 = local16_8_m74db74235ae62ad9.getTeamColor();
            local18_10_m74db74235ae62ad9.setColor(
               ARGB.red(local19_12_m74db74235ae62ad9), ARGB.green(local19_12_m74db74235ae62ad9), ARGB.blue(local19_12_m74db74235ae62ad9), 255
            );
         } else {
            local17_11_m74db74235ae62ad9 = arg1_m74db74235ae62ad9;
         }

         float local18_18_m74db74235ae62ad9 = arg3_m74db74235ae62ad9.getGameTimeDeltaPartialTick(
            !local13_5_m74db74235ae62ad9.isEntityFrozen(local16_8_m74db74235ae62ad9)
         );
         if (!sg.MenuWorldManager.isPreviewEntity(local16_8_m74db74235ae62ad9)) {
            sg.ShaderPackManager.setRenderedEntity(local16_8_m74db74235ae62ad9, arg1_m74db74235ae62ad9::endBatch);
            this.renderEntity(
               local16_8_m74db74235ae62ad9,
               local7_2_m74db74235ae62ad9,
               local9_3_m74db74235ae62ad9,
               local11_4_m74db74235ae62ad9,
               local18_18_m74db74235ae62ad9,
               arg0_m74db74235ae62ad9,
               local17_11_m74db74235ae62ad9
            );
         }
      }
   }

   private void setupRender(Camera arg0_m750da79e42c1ba38, Frustum arg1_m750da79e42c1ba38, boolean arg2_m750da79e42c1ba38, boolean arg3_m750da79e42c1ba38) {
      Vec3 local5_1_m750da79e42c1ba38 = arg0_m750da79e42c1ba38.getPosition();
      if (this.minecraft.options.getEffectiveRenderDistance() != this.lastViewDistance) {
         this.allChanged();
      }

      ProfilerFiller local6_3_m750da79e42c1ba38 = Profiler.get();
      local6_3_m750da79e42c1ba38.push("camera");
      int local7_4_m750da79e42c1ba38 = SectionPos.posToSectionCoord(local5_1_m750da79e42c1ba38.x());
      int local8_5_m750da79e42c1ba38 = SectionPos.posToSectionCoord(local5_1_m750da79e42c1ba38.y());
      int local9_6_m750da79e42c1ba38 = SectionPos.posToSectionCoord(local5_1_m750da79e42c1ba38.z());
      if (this.lastCameraSectionX != local7_4_m750da79e42c1ba38
         || this.lastCameraSectionY != local8_5_m750da79e42c1ba38
         || this.lastCameraSectionZ != local9_6_m750da79e42c1ba38) {
         this.lastCameraSectionX = local7_4_m750da79e42c1ba38;
         this.lastCameraSectionY = local8_5_m750da79e42c1ba38;
         this.lastCameraSectionZ = local9_6_m750da79e42c1ba38;
         this.viewArea.repositionCamera(SectionPos.of(local5_1_m750da79e42c1ba38));
      }

      this.sectionRenderDispatcher.setCamera(local5_1_m750da79e42c1ba38);
      local6_3_m750da79e42c1ba38.popPush("cull");
      double local10_9_m750da79e42c1ba38 = Math.floor(local5_1_m750da79e42c1ba38.x / 8.0);
      double local12_10_m750da79e42c1ba38 = Math.floor(local5_1_m750da79e42c1ba38.y / 8.0);
      double local14_11_m750da79e42c1ba38 = Math.floor(local5_1_m750da79e42c1ba38.z / 8.0);
      if (local10_9_m750da79e42c1ba38 != this.prevCamX || local12_10_m750da79e42c1ba38 != this.prevCamY || local14_11_m750da79e42c1ba38 != this.prevCamZ) {
         this.sectionOcclusionGraph.invalidate();
      }

      this.prevCamX = local10_9_m750da79e42c1ba38;
      this.prevCamY = local12_10_m750da79e42c1ba38;
      this.prevCamZ = local14_11_m750da79e42c1ba38;
      local6_3_m750da79e42c1ba38.popPush("update");
      if (!arg2_m750da79e42c1ba38) {
         boolean local16_14_m750da79e42c1ba38 = this.minecraft.smartCull;
         if (arg3_m750da79e42c1ba38 && this.level.getBlockState(arg0_m750da79e42c1ba38.getBlockPosition()).isSolidRender()) {
            local16_14_m750da79e42c1ba38 = false;
         }

         local6_3_m750da79e42c1ba38.push("section_occlusion_graph");
         this.sectionOcclusionGraph
            .update(
               local16_14_m750da79e42c1ba38,
               arg0_m750da79e42c1ba38,
               arg1_m750da79e42c1ba38,
               this.visibleSections,
               this.level.getChunkSource().getLoadedEmptySections()
            );
         local6_3_m750da79e42c1ba38.pop();
         double local17_16_m750da79e42c1ba38 = Math.floor(arg0_m750da79e42c1ba38.getXRot() / 2.0F);
         double local19_17_m750da79e42c1ba38 = Math.floor(arg0_m750da79e42c1ba38.getYRot() / 2.0F);
         if (this.sectionOcclusionGraph.consumeFrustumUpdate()
            || local17_16_m750da79e42c1ba38 != this.prevCamRotX
            || local19_17_m750da79e42c1ba38 != this.prevCamRotY) {
            this.applyFrustum(offsetFrustum(arg1_m750da79e42c1ba38));
            this.prevCamRotX = local17_16_m750da79e42c1ba38;
            this.prevCamRotY = local19_17_m750da79e42c1ba38;
         }
      }

      local6_3_m750da79e42c1ba38.pop();
   }

   @Nullable
   Particle addParticleInternal(
      ParticleOptions arg0_m1f230d37b5872bd4,
      boolean arg1_m1f230d37b5872bd4,
      double arg2_m1f230d37b5872bd4,
      double arg3_m1f230d37b5872bd4,
      double arg4_m1f230d37b5872bd4,
      double arg5_m1f230d37b5872bd4,
      double arg6_m1f230d37b5872bd4,
      double arg7_m1f230d37b5872bd4
   ) {
      return this.addParticleInternal(
         arg0_m1f230d37b5872bd4,
         arg1_m1f230d37b5872bd4,
         false,
         arg2_m1f230d37b5872bd4,
         arg3_m1f230d37b5872bd4,
         arg4_m1f230d37b5872bd4,
         arg5_m1f230d37b5872bd4,
         arg6_m1f230d37b5872bd4,
         arg7_m1f230d37b5872bd4
      );
   }

   public void tickParticles(Camera arg0_m2b25783a7d810440) {
      this.weatherEffectRenderer.tickRainParticles(this.minecraft.level, arg0_m2b25783a7d810440, this.ticks, this.minecraft.options.particles().get());
   }

   public void addParticle(
      ParticleOptions arg0_m40059d4cee0cfb75,
      boolean arg1_m40059d4cee0cfb75,
      double arg2_m40059d4cee0cfb75,
      double arg3_m40059d4cee0cfb75,
      double arg4_m40059d4cee0cfb75,
      double arg5_m40059d4cee0cfb75,
      double arg6_m40059d4cee0cfb75,
      double arg7_m40059d4cee0cfb75
   ) {
      this.addParticle(
         arg0_m40059d4cee0cfb75,
         arg1_m40059d4cee0cfb75,
         false,
         arg2_m40059d4cee0cfb75,
         arg3_m40059d4cee0cfb75,
         arg4_m40059d4cee0cfb75,
         arg5_m40059d4cee0cfb75,
         arg6_m40059d4cee0cfb75,
         arg7_m40059d4cee0cfb75
      );
   }

   public String getSectionStatistics() {
      int local1_1_m0fdf9f818ad87e7a = this.viewArea.sections.length;
      int local2_2_m0fdf9f818ad87e7a = this.countRenderedSections();
      return String.format(
         Locale.ROOT,
         "C: %d/%d %sD: %d, %s",
         local2_2_m0fdf9f818ad87e7a,
         local1_1_m0fdf9f818ad87e7a,
         this.minecraft.smartCull ? "(s) " : "",
         this.lastViewDistance,
         this.sectionRenderDispatcher == null ? "null" : this.sectionRenderDispatcher.getStats()
      );
   }

   private void clearVisibleSections() {
      this.visibleSections.clear();
      this.nearbyVisibleSections.clear();
   }

   @Nullable
   public Frustum getCapturedFrustum() {
      return this.capturedFrustum;
   }

   private void renderBlockOutline(
      Camera arg0_m665d682511907819, MultiBufferSource.BufferSource arg1_m665d682511907819, PoseStack arg2_m665d682511907819, boolean arg3_m665d682511907819
   ) {
      if (this.minecraft.hitResult instanceof BlockHitResult local5_1_m665d682511907819 && local5_1_m665d682511907819.getType() != HitResult.Type.MISS) {
         BlockPos local6_2_m665d682511907819 = local5_1_m665d682511907819.getBlockPos();
         BlockState local7_3_m665d682511907819 = this.level.getBlockState(local6_2_m665d682511907819);
         if (!local7_3_m665d682511907819.isAir() && this.level.getWorldBorder().isWithinBounds(local6_2_m665d682511907819)) {
            boolean local8_4_m665d682511907819 = ItemBlockRenderTypes.getChunkRenderType(local7_3_m665d682511907819).sortOnUpload();
            if (local8_4_m665d682511907819 != arg3_m665d682511907819) {
               return;
            }

            Vec3 local9_6_m665d682511907819 = arg0_m665d682511907819.getPosition();
            Boolean local10_7_m665d682511907819 = this.minecraft.options.highContrastBlockOutline().get();
            if (local10_7_m665d682511907819) {
               VertexConsumer local11_8_m665d682511907819 = arg1_m665d682511907819.getBuffer(RenderType.secondaryBlockOutline());
               this.renderHitOutline(
                  arg2_m665d682511907819,
                  local11_8_m665d682511907819,
                  arg0_m665d682511907819.getEntity(),
                  local9_6_m665d682511907819.x,
                  local9_6_m665d682511907819.y,
                  local9_6_m665d682511907819.z,
                  local6_2_m665d682511907819,
                  local7_3_m665d682511907819,
                  -16777216
               );
            }

            VertexConsumer local11_10_m665d682511907819 = arg1_m665d682511907819.getBuffer(RenderType.lines());
            int local12_13_m665d682511907819 = local10_7_m665d682511907819 ? -11010079 : ARGB.color(102, -16777216);
            this.renderHitOutline(
               arg2_m665d682511907819,
               local11_10_m665d682511907819,
               arg0_m665d682511907819.getEntity(),
               local9_6_m665d682511907819.x,
               local9_6_m665d682511907819.y,
               local9_6_m665d682511907819.z,
               local6_2_m665d682511907819,
               local7_3_m665d682511907819,
               local12_13_m665d682511907819
            );
            arg1_m665d682511907819.endLastBatch();
         }
      }
   }

   public void updateGlobalBlockEntities(Collection<BlockEntity> arg0_m11e1f776a9e09b46, Collection<BlockEntity> arg1_m11e1f776a9e09b46) {
      synchronized (this.globalBlockEntities) {
         this.globalBlockEntities.removeAll(arg0_m11e1f776a9e09b46);
         this.globalBlockEntities.addAll(arg1_m11e1f776a9e09b46);
      }
   }

   private void setBlockDirty(BlockPos arg0_m9ff4f82187eb7627, boolean arg1_m9ff4f82187eb7627) {
      for (int local3_1_m9ff4f82187eb7627 = arg0_m9ff4f82187eb7627.getZ() - 1;
         local3_1_m9ff4f82187eb7627 <= arg0_m9ff4f82187eb7627.getZ() + 1;
         local3_1_m9ff4f82187eb7627++
      ) {
         for (int local4_2_m9ff4f82187eb7627 = arg0_m9ff4f82187eb7627.getX() - 1;
            local4_2_m9ff4f82187eb7627 <= arg0_m9ff4f82187eb7627.getX() + 1;
            local4_2_m9ff4f82187eb7627++
         ) {
            for (int local5_3_m9ff4f82187eb7627 = arg0_m9ff4f82187eb7627.getY() - 1;
               local5_3_m9ff4f82187eb7627 <= arg0_m9ff4f82187eb7627.getY() + 1;
               local5_3_m9ff4f82187eb7627++
            ) {
               this.setSectionDirty(
                  SectionPos.blockToSectionCoord(local4_2_m9ff4f82187eb7627),
                  SectionPos.blockToSectionCoord(local5_3_m9ff4f82187eb7627),
                  SectionPos.blockToSectionCoord(local3_1_m9ff4f82187eb7627),
                  arg1_m9ff4f82187eb7627
               );
            }
         }
      }
   }

   private boolean shouldRenderDarkDisc(float arg0_mfff6511baa603457) {
      return this.minecraft.player.getEyePosition(arg0_mfff6511baa603457).y - this.level.getLevelData().getHorizonHeight(this.level) < 0.0;
   }

   public void onSectionBecomingNonEmpty(long arg0_mbeceb0f931021dac) {
      if (this.viewArea != null) {
         SectionRenderDispatcher.RenderSection local3_2_mbeceb0f931021dac = this.viewArea.getRenderSection(arg0_mbeceb0f931021dac);
         if (local3_2_mbeceb0f931021dac != null) {
            this.sectionOcclusionGraph.schedulePropagationFrom(local3_2_mbeceb0f931021dac);
         }
      }
   }

   @Override
   public void close() {
      if (this.entityOutlineTarget != null) {
         this.entityOutlineTarget.destroyBuffers();
      }

      this.skyRenderer.close();
      this.cloudRenderer.close();
   }

   public void destroyBlockProgress(int arg0_m8a21d44630633cf8, BlockPos arg1_m8a21d44630633cf8, int arg2_m8a21d44630633cf8) {
      if (arg2_m8a21d44630633cf8 >= 0 && arg2_m8a21d44630633cf8 < 10) {
         BlockDestructionProgress local4_1_m8a21d44630633cf8 = this.destroyingBlocks.get(arg0_m8a21d44630633cf8);
         if (local4_1_m8a21d44630633cf8 != null) {
            this.removeProgress(local4_1_m8a21d44630633cf8);
         }

         if (local4_1_m8a21d44630633cf8 == null
            || local4_1_m8a21d44630633cf8.getPos().getX() != arg1_m8a21d44630633cf8.getX()
            || local4_1_m8a21d44630633cf8.getPos().getY() != arg1_m8a21d44630633cf8.getY()
            || local4_1_m8a21d44630633cf8.getPos().getZ() != arg1_m8a21d44630633cf8.getZ()) {
            local4_1_m8a21d44630633cf8 = new BlockDestructionProgress(arg0_m8a21d44630633cf8, arg1_m8a21d44630633cf8);
            this.destroyingBlocks.put(arg0_m8a21d44630633cf8, local4_1_m8a21d44630633cf8);
         }

         local4_1_m8a21d44630633cf8.setProgress(arg2_m8a21d44630633cf8);
         local4_1_m8a21d44630633cf8.updateTick(this.ticks);
         this.destructionProgress
            .computeIfAbsent(local4_1_m8a21d44630633cf8.getPos().asLong(), arg0_ma2921811c0a0c70a -> Sets.newTreeSet())
            .add(local4_1_m8a21d44630633cf8);
      } else {
         BlockDestructionProgress local4_7_m8a21d44630633cf8 = this.destroyingBlocks.remove(arg0_m8a21d44630633cf8);
         if (local4_7_m8a21d44630633cf8 != null) {
            this.removeProgress(local4_7_m8a21d44630633cf8);
         }
      }
   }

   public ClientLevel getLevel() {
      return this.level;
   }

   public void addRecentlyCompiledSection(SectionRenderDispatcher.RenderSection arg0_mc77cf6f8fefed2bc) {
      this.sectionOcclusionGraph.schedulePropagationFrom(arg0_mc77cf6f8fefed2bc);
   }

   private void scheduleTranslucentSectionResort(Vec3 arg0_m410a80c211dff8e1) {
      if (!this.visibleSections.isEmpty()) {
         BlockPos local2_1_m410a80c211dff8e1 = BlockPos.containing(arg0_m410a80c211dff8e1);
         boolean local3_4_m410a80c211dff8e1 = !local2_1_m410a80c211dff8e1.equals(this.lastTranslucentSortBlockPos);
         Profiler.get().push("translucent_sort");
         SectionRenderDispatcher.TranslucencyPointOfView local4_5_m410a80c211dff8e1 = new SectionRenderDispatcher.TranslucencyPointOfView();

         for (SectionRenderDispatcher.RenderSection local6_7_m410a80c211dff8e1 : this.nearbyVisibleSections) {
            this.scheduleResort(local6_7_m410a80c211dff8e1, local4_5_m410a80c211dff8e1, arg0_m410a80c211dff8e1, local3_4_m410a80c211dff8e1, true);
         }

         this.translucencyResortIterationIndex = this.translucencyResortIterationIndex % this.visibleSections.size();
         int local5_10_m410a80c211dff8e1 = Math.max(this.visibleSections.size() / 8, 15);

         while (local5_10_m410a80c211dff8e1-- > 0) {
            int local6_11_m410a80c211dff8e1 = this.translucencyResortIterationIndex++ % this.visibleSections.size();
            this.scheduleResort(
               this.visibleSections.get(local6_11_m410a80c211dff8e1), local4_5_m410a80c211dff8e1, arg0_m410a80c211dff8e1, local3_4_m410a80c211dff8e1, false
            );
         }

         this.lastTranslucentSortBlockPos = local2_1_m410a80c211dff8e1;
         Profiler.get().pop();
      }
   }

   @Nullable
   private Particle addParticleInternal(
      ParticleOptions arg0_m7147e7570f123ecb,
      boolean arg1_m7147e7570f123ecb,
      boolean arg2_m7147e7570f123ecb,
      double arg3_m7147e7570f123ecb,
      double arg4_m7147e7570f123ecb,
      double arg5_m7147e7570f123ecb,
      double arg6_m7147e7570f123ecb,
      double arg7_m7147e7570f123ecb,
      double arg8_m7147e7570f123ecb
   ) {
      Camera local16_1_m7147e7570f123ecb = this.minecraft.gameRenderer.getMainCamera();
      ParticleStatus local17_2_m7147e7570f123ecb = this.calculateParticleLevel(arg2_m7147e7570f123ecb);
      if (arg1_m7147e7570f123ecb) {
         return this.minecraft
            .particleEngine
            .createParticle(
               arg0_m7147e7570f123ecb,
               arg3_m7147e7570f123ecb,
               arg4_m7147e7570f123ecb,
               arg5_m7147e7570f123ecb,
               arg6_m7147e7570f123ecb,
               arg7_m7147e7570f123ecb,
               arg8_m7147e7570f123ecb
            );
      } else if (local16_1_m7147e7570f123ecb.getPosition().distanceToSqr(arg3_m7147e7570f123ecb, arg4_m7147e7570f123ecb, arg5_m7147e7570f123ecb) > 1024.0) {
         return null;
      } else {
         return local17_2_m7147e7570f123ecb == ParticleStatus.MINIMAL
            ? null
            : this.minecraft
               .particleEngine
               .createParticle(
                  arg0_m7147e7570f123ecb,
                  arg3_m7147e7570f123ecb,
                  arg4_m7147e7570f123ecb,
                  arg5_m7147e7570f123ecb,
                  arg6_m7147e7570f123ecb,
                  arg7_m7147e7570f123ecb,
                  arg8_m7147e7570f123ecb
               );
      }
   }

   @Override
   public void onResourceManagerReload(ResourceManager arg0_mc1caeef640e563dd) {
      this.initOutline();
   }

   public void renderLevel(
      GraphicsResourceAllocator arg0_m3e5764f8baede590,
      DeltaTracker arg1_m3e5764f8baede590,
      boolean arg2_m3e5764f8baede590,
      Camera arg3_m3e5764f8baede590,
      GameRenderer arg4_m3e5764f8baede590,
      Matrix4f arg5_m3e5764f8baede590,
      Matrix4f arg6_m3e5764f8baede590
   ) {
      float local8_1_m3e5764f8baede590 = arg1_m3e5764f8baede590.getGameTimeDeltaPartialTick(false);
      RenderSystem.setShaderGameTime(this.level.getGameTime(), local8_1_m3e5764f8baede590);
      this.blockEntityRenderDispatcher.prepare(this.level, arg3_m3e5764f8baede590, this.minecraft.hitResult);
      this.entityRenderDispatcher.prepare(this.level, arg3_m3e5764f8baede590, this.minecraft.crosshairPickEntity);
      final ProfilerFiller local9_2_m3e5764f8baede590 = Profiler.get();
      local9_2_m3e5764f8baede590.popPush("light_update_queue");
      this.level.pollLightUpdates();
      local9_2_m3e5764f8baede590.popPush("light_updates");
      this.level.getChunkSource().getLightEngine().runLightUpdates();
      Vec3 local10_3_m3e5764f8baede590 = arg3_m3e5764f8baede590.getPosition();
      double local11_4_m3e5764f8baede590 = local10_3_m3e5764f8baede590.x();
      double local13_5_m3e5764f8baede590 = local10_3_m3e5764f8baede590.y();
      double local15_6_m3e5764f8baede590 = local10_3_m3e5764f8baede590.z();
      local9_2_m3e5764f8baede590.popPush("culling");
      boolean local17_9_m3e5764f8baede590 = this.capturedFrustum != null;
      Frustum local18_12_m3e5764f8baede590 = local17_9_m3e5764f8baede590 ? this.capturedFrustum : this.cullingFrustum;
      Profiler.get().popPush("captureFrustum");
      if (this.captureFrustum) {
         this.capturedFrustum = local17_9_m3e5764f8baede590 ? new Frustum(arg5_m3e5764f8baede590, arg6_m3e5764f8baede590) : local18_12_m3e5764f8baede590;
         this.capturedFrustum.prepare(local11_4_m3e5764f8baede590, local13_5_m3e5764f8baede590, local15_6_m3e5764f8baede590);
         this.captureFrustum = false;
      }

      local9_2_m3e5764f8baede590.popPush("fog");
      float local19_16_m3e5764f8baede590 = arg4_m3e5764f8baede590.getRenderDistance();
      boolean local20_20_m3e5764f8baede590 = this.minecraft
            .level
            .effects()
            .isFoggyAt(Mth.floor(local11_4_m3e5764f8baede590), Mth.floor(local13_5_m3e5764f8baede590))
         || this.minecraft.gui.getBossOverlay().shouldCreateWorldFog();
      boolean local21_21_m3e5764f8baede590 = CustomWorld.INSTANCE.get().isActiveForPrimarySession();
      float local22_22_m3e5764f8baede590 = CustomWorld.INSTANCE.get().fogOpacity.getValue();
      Vector4f local23_23_m3e5764f8baede590 = FogRenderer.computeFogColor(
         arg3_m3e5764f8baede590,
         local8_1_m3e5764f8baede590,
         this.minecraft.level,
         this.minecraft.options.getEffectiveRenderDistance(),
         arg4_m3e5764f8baede590.getDarkenWorldAmount(local8_1_m3e5764f8baede590)
      );
      FogParameters local24_24_m3e5764f8baede590 = FogRenderer.setupFog(
         arg3_m3e5764f8baede590,
         FogRenderer.FogMode.FOG_TERRAIN,
         local23_23_m3e5764f8baede590,
         local19_16_m3e5764f8baede590,
         local20_20_m3e5764f8baede590,
         local8_1_m3e5764f8baede590
      );
      sg.ShaderPackManager.setFog(
         local23_23_m3e5764f8baede590,
         sg.ShaderPackManager.isEnabled()
            ? FogRenderer.setupFog(
               arg3_m3e5764f8baede590,
               FogRenderer.FogMode.FOG_TERRAIN,
               local23_23_m3e5764f8baede590,
               local19_16_m3e5764f8baede590,
               local20_20_m3e5764f8baede590,
               local8_1_m3e5764f8baede590,
               false
            )
            : local24_24_m3e5764f8baede590
      );
      FogParameters local25_27_m3e5764f8baede590 = FogRenderer.setupFog(
         arg3_m3e5764f8baede590,
         FogRenderer.FogMode.FOG_SKY,
         local23_23_m3e5764f8baede590,
         local19_16_m3e5764f8baede590,
         local20_20_m3e5764f8baede590,
         local8_1_m3e5764f8baede590
      );
      if (local21_21_m3e5764f8baede590 && !CustomWorld.isEnhancedFogEnabled()) {
         local24_24_m3e5764f8baede590 = applyCustomFog(local24_24_m3e5764f8baede590, local22_22_m3e5764f8baede590);
         local25_27_m3e5764f8baede590 = applyCustomFog(local25_27_m3e5764f8baede590, local22_22_m3e5764f8baede590);
      }

      local9_2_m3e5764f8baede590.popPush("cullEntities");
      boolean local26_29_m3e5764f8baede590 = this.collectVisibleEntities(arg3_m3e5764f8baede590, local18_12_m3e5764f8baede590, this.visibleEntities);
      this.visibleEntityCount = this.visibleEntities.size();
      local9_2_m3e5764f8baede590.popPush("terrain_setup");
      this.setupRender(arg3_m3e5764f8baede590, local18_12_m3e5764f8baede590, local17_9_m3e5764f8baede590, this.minecraft.player.isSpectator());
      local9_2_m3e5764f8baede590.popPush("compile_sections");
      this.compileSections(arg3_m3e5764f8baede590);
      Matrix4fStack local27_30_m3e5764f8baede590 = RenderSystem.getModelViewStack();
      local27_30_m3e5764f8baede590.pushMatrix();
      local27_30_m3e5764f8baede590.mul(arg5_m3e5764f8baede590);
      FrameGraphBuilder local28_31_m3e5764f8baede590 = new FrameGraphBuilder();
      this.targets.main = local28_31_m3e5764f8baede590.importExternal("main", this.minecraft.getMainRenderTarget());
      int local29_32_m3e5764f8baede590 = this.minecraft.getMainRenderTarget().width;
      int local30_33_m3e5764f8baede590 = this.minecraft.getMainRenderTarget().height;
      com.mojang.blaze3d.resource.RenderTargetDescriptor local31_34_m3e5764f8baede590 = new com.mojang.blaze3d.resource.RenderTargetDescriptor(local29_32_m3e5764f8baede590, local30_33_m3e5764f8baede590, true);
      PostChain local32_35_m3e5764f8baede590 = this.getTransparencyChain();
      if (local32_35_m3e5764f8baede590 != null) {
         this.targets.translucent = local28_31_m3e5764f8baede590.createInternal("translucent", local31_34_m3e5764f8baede590);
         this.targets.itemEntity = local28_31_m3e5764f8baede590.createInternal("item_entity", local31_34_m3e5764f8baede590);
         this.targets.particles = local28_31_m3e5764f8baede590.createInternal("particles", local31_34_m3e5764f8baede590);
         this.targets.weather = local28_31_m3e5764f8baede590.createInternal("weather", local31_34_m3e5764f8baede590);
         this.targets.clouds = local28_31_m3e5764f8baede590.createInternal("clouds", local31_34_m3e5764f8baede590);
      }

      if (this.entityOutlineTarget != null) {
         this.targets.entityOutline = local28_31_m3e5764f8baede590.importExternal("entity_outline", this.entityOutlineTarget);
      }

      FramePass local33_38_m3e5764f8baede590 = local28_31_m3e5764f8baede590.addPass("clear");
      this.targets.main = local33_38_m3e5764f8baede590.readsAndWrites(this.targets.main);
      Vector4f local34_39_m3e5764f8baede590 = CustomWorld.tintFogColor(arg3_m3e5764f8baede590, local23_23_m3e5764f8baede590);
      local33_38_m3e5764f8baede590.executes(() -> {
         RenderSystem.clearColor(local34_39_m3e5764f8baede590.x, local34_39_m3e5764f8baede590.y, local34_39_m3e5764f8baede590.z, 0.0F);
         RenderSystem.clear(16640);
      });
      if (!local20_20_m3e5764f8baede590) {
         this.addSkyPass(local28_31_m3e5764f8baede590, arg3_m3e5764f8baede590, local8_1_m3e5764f8baede590, local25_27_m3e5764f8baede590);
      }

      this.addMainPass(
         local28_31_m3e5764f8baede590,
         local18_12_m3e5764f8baede590,
         arg3_m3e5764f8baede590,
         arg5_m3e5764f8baede590,
         arg6_m3e5764f8baede590,
         local24_24_m3e5764f8baede590,
         arg2_m3e5764f8baede590,
         local26_29_m3e5764f8baede590,
         arg1_m3e5764f8baede590,
         local9_2_m3e5764f8baede590
      );
      PostChain local35_41_m3e5764f8baede590 = this.minecraft.getShaderManager().getPostChain(ENTITY_OUTLINE_POST_CHAIN_ID, LevelTargetBundle.OUTLINE_TARGETS);
      if (local26_29_m3e5764f8baede590 && local35_41_m3e5764f8baede590 != null) {
         local35_41_m3e5764f8baede590.addToFrame(local28_31_m3e5764f8baede590, local29_32_m3e5764f8baede590, local30_33_m3e5764f8baede590, this.targets);
      }

      this.addParticlesPass(local28_31_m3e5764f8baede590, arg3_m3e5764f8baede590, local8_1_m3e5764f8baede590, local24_24_m3e5764f8baede590);
      this.britvaEffectPasses(local28_31_m3e5764f8baede590, arg3_m3e5764f8baede590, local8_1_m3e5764f8baede590);
      CloudStatus local36_43_m3e5764f8baede590 = sg.ShaderPackManager.resolveCloudStatus(this.minecraft.options.getCloudsType());
      if (local36_43_m3e5764f8baede590 != CloudStatus.OFF) {
         float local37_44_m3e5764f8baede590 = this.level.effects().getCloudHeight();
         if (!Float.isNaN(local37_44_m3e5764f8baede590)) {
            float local38_45_m3e5764f8baede590 = this.ticks + local8_1_m3e5764f8baede590;
            int local39_46_m3e5764f8baede590 = this.level.getCloudColor(local8_1_m3e5764f8baede590);
            this.addCloudsPass(
               local28_31_m3e5764f8baede590,
               arg5_m3e5764f8baede590,
               arg6_m3e5764f8baede590,
               local36_43_m3e5764f8baede590,
               arg3_m3e5764f8baede590.getPosition(),
               local38_45_m3e5764f8baede590,
               local39_46_m3e5764f8baede590,
               local37_44_m3e5764f8baede590 + 0.33F,
               local24_24_m3e5764f8baede590
            );
         }
      }

      if (sg.ShaderPackManager.shouldRenderWeather()) {
         this.addWeatherPass(local28_31_m3e5764f8baede590, arg3_m3e5764f8baede590.getPosition(), local8_1_m3e5764f8baede590, local24_24_m3e5764f8baede590);
      }

      if (local32_35_m3e5764f8baede590 != null) {
         local32_35_m3e5764f8baede590.addToFrame(local28_31_m3e5764f8baede590, local29_32_m3e5764f8baede590, local30_33_m3e5764f8baede590, this.targets);
      }

      this.addLateDebugPass(local28_31_m3e5764f8baede590, local10_3_m3e5764f8baede590, local24_24_m3e5764f8baede590);
      FramePass local37_50_m3e5764f8baede590 = local28_31_m3e5764f8baede590.addPass("britva_render3d");
      this.targets.main = local37_50_m3e5764f8baede590.readsAndWrites(this.targets.main);
      FogParameters local38_51_m3e5764f8baede590 = local24_24_m3e5764f8baede590;
      local37_50_m3e5764f8baede590.executes(
         () -> {
            RenderSystem.setShaderFog(local38_51_m3e5764f8baede590);
            PoseStack local11_1_me9db896cbaa03d6f = new PoseStack();
            local11_1_me9db896cbaa03d6f.mulPose(arg3_m3e5764f8baede590.rotation().conjugate(new Quaternionf()));
            WorldRenderEvent local12_2_me9db896cbaa03d6f = new WorldRenderEvent(
               local11_1_me9db896cbaa03d6f,
               arg6_m3e5764f8baede590,
               arg3_m3e5764f8baede590,
               this,
               local8_1_m3e5764f8baede590,
               0L,
               local11_4_m3e5764f8baede590,
               local13_5_m3e5764f8baede590,
               local15_6_m3e5764f8baede590
            );
            BritvaClient.getInstance().getEventBus().post(local12_2_me9db896cbaa03d6f);
         }
      );
      local9_2_m3e5764f8baede590.popPush("framegraph");
      sg.MenuWorldTransitionRenderer.captureMatrices(arg5_m3e5764f8baede590, arg6_m3e5764f8baede590);
      sg.ShaderPackManager.beginFrame(arg3_m3e5764f8baede590, arg5_m3e5764f8baede590, arg6_m3e5764f8baede590, local8_1_m3e5764f8baede590);
      sg.ShaderPackManager.renderShadowAndPreparePasses(
         this.visibleSections,
         local10_3_m3e5764f8baede590,
         () -> this.britvaShadowCasters(arg3_m3e5764f8baede590, arg1_m3e5764f8baede590, local8_1_m3e5764f8baede590)
      );
      local28_31_m3e5764f8baede590.execute(arg0_m3e5764f8baede590, new FrameGraphBuilder.Inspector() {
         @Override
         public void afterExecutePass(String var1) {
            local9_2_m3e5764f8baede590.pop();
         }

         @Override
         public void beforeExecutePass(String var1) {
            local9_2_m3e5764f8baede590.push(var1);
         }
      });
      sg.ShaderPackManager.endFrameOutsideWorldRendering();
      sg.MenuWorldManager.captureMatrices(arg5_m3e5764f8baede590, arg6_m3e5764f8baede590);
      this.minecraft.getMainRenderTarget().bindWrite(false);
      this.visibleEntities.clear();
      this.targets.clear();
      local27_30_m3e5764f8baede590.popMatrix();
      RenderSystem.depthMask(true);
      RenderSystem.disableBlend();
      RenderSystem.setShaderFog(FogParameters.NO_FOG);
      long local37_53_m3e5764f8baede590 = VBSuckerPerformanceProfiler.beginStage(VBSuckerPerformanceProfiler.Stage.BARITONE3D);

      for (IBaritone local40_55_m3e5764f8baede590 : BaritoneAPI.getProvider().getAllBaritones()) {
         PoseStack local41_56_m3e5764f8baede590 = new PoseStack();
         local41_56_m3e5764f8baede590.mulPose(arg5_m3e5764f8baede590);
         local40_55_m3e5764f8baede590.getGameEventHandler()
            .onRenderPass(
               new baritone.api.event.events.RenderEvent(
                  arg1_m3e5764f8baede590.getGameTimeDeltaPartialTick(false), local41_56_m3e5764f8baede590, arg6_m3e5764f8baede590
               )
            );
      }

      VBSuckerPerformanceProfiler.endStage(VBSuckerPerformanceProfiler.Stage.BARITONE3D, local37_53_m3e5764f8baede590);
   }

   private static FogParameters applyCustomFog(FogParameters arg0_m768ccd33edd50d6e, float arg1_m768ccd33edd50d6e) {
      float[] local2_1_m768ccd33edd50d6e = fogThemeColor();
      return new FogParameters(
         arg0_m768ccd33edd50d6e.start(),
         arg0_m768ccd33edd50d6e.end(),
         arg0_m768ccd33edd50d6e.shape(),
         local2_1_m768ccd33edd50d6e[0] / 255.0F,
         local2_1_m768ccd33edd50d6e[1] / 255.0F,
         local2_1_m768ccd33edd50d6e[2] / 255.0F,
         arg1_m768ccd33edd50d6e / 255.0F
      );
   }

   public CloudRenderer getCloudRenderer() {
      return this.cloudRenderer;
   }

   private void addLateDebugPass(FrameGraphBuilder arg0_mf83e699fcb012719, Vec3 arg1_mf83e699fcb012719, FogParameters arg2_mf83e699fcb012719) {
      FramePass local4_1_mf83e699fcb012719 = arg0_mf83e699fcb012719.addPass("late_debug");
      this.targets.main = local4_1_mf83e699fcb012719.readsAndWrites(this.targets.main);
      if (this.targets.itemEntity != null) {
         this.targets.itemEntity = local4_1_mf83e699fcb012719.readsAndWrites(this.targets.itemEntity);
      }

      ResourceHandle<RenderTarget> local5_3_mf83e699fcb012719 = this.targets.main;
      local4_1_mf83e699fcb012719.executes(
         () -> {
            RenderSystem.setShaderFog(arg2_mf83e699fcb012719);
            local5_3_mf83e699fcb012719.get().bindWrite(false);
            PoseStack local4_1_m8d557b1689738f74 = new PoseStack();
            MultiBufferSource.BufferSource local5_2_m8d557b1689738f74 = this.renderBuffers.bufferSource();
            this.minecraft
               .debugRenderer
               .renderAfterTranslucents(
                  local4_1_m8d557b1689738f74, local5_2_m8d557b1689738f74, arg1_mf83e699fcb012719.x, arg1_mf83e699fcb012719.y, arg1_mf83e699fcb012719.z
               );
            local5_2_m8d557b1689738f74.endLastBatch();
            this.checkPoseStack(local4_1_m8d557b1689738f74);
         }
      );
   }

   public static int getLightColor(BlockAndTintGetter arg0_me27a8f2e963b0602, BlockPos arg1_me27a8f2e963b0602) {
      return getLightColor(arg0_me27a8f2e963b0602, arg0_me27a8f2e963b0602.getBlockState(arg1_me27a8f2e963b0602), arg1_me27a8f2e963b0602);
   }

   public LevelRenderer(
      Minecraft arg0_mea7a6ac68a8477da,
      EntityRenderDispatcher arg1_mea7a6ac68a8477da,
      BlockEntityRenderDispatcher arg2_mea7a6ac68a8477da,
      RenderBuffers arg3_mea7a6ac68a8477da
   ) {
      this.minecraft = arg0_mea7a6ac68a8477da;
      this.entityRenderDispatcher = arg1_mea7a6ac68a8477da;
      this.blockEntityRenderDispatcher = arg2_mea7a6ac68a8477da;
      this.renderBuffers = arg3_mea7a6ac68a8477da;
   }

   public double getLastViewDistance() {
      return this.lastViewDistance;
   }

   private void scheduleResort(
      SectionRenderDispatcher.RenderSection arg0_mce42a103cd62cd62,
      SectionRenderDispatcher.TranslucencyPointOfView arg1_mce42a103cd62cd62,
      Vec3 arg2_mce42a103cd62cd62,
      boolean arg3_mce42a103cd62cd62,
      boolean arg4_mce42a103cd62cd62
   ) {
      arg1_mce42a103cd62cd62.set(arg2_mce42a103cd62cd62, arg0_mce42a103cd62cd62.getSectionNode());
      boolean local6_3_mce42a103cd62cd62 = !arg1_mce42a103cd62cd62.equals(arg0_mce42a103cd62cd62.pointOfView.get());
      boolean local7_7_mce42a103cd62cd62 = arg3_mce42a103cd62cd62 && (arg1_mce42a103cd62cd62.isAxisAligned() || arg4_mce42a103cd62cd62);
      if ((local7_7_mce42a103cd62cd62 || local6_3_mce42a103cd62cd62)
         && !arg0_mce42a103cd62cd62.transparencyResortingScheduled()
         && arg0_mce42a103cd62cd62.hasTranslucentGeometry()) {
         arg0_mce42a103cd62cd62.resortTransparency(this.sectionRenderDispatcher);
      }
   }

   public boolean isSectionCompiled(BlockPos arg0_m8d0fe462e9c69d72) {
      if (this.viewArea == null) {
         return false;
      }

      SectionRenderDispatcher.RenderSection local2_2_m8d0fe462e9c69d72 = this.viewArea.getRenderSectionAt(arg0_m8d0fe462e9c69d72);
      return local2_2_m8d0fe462e9c69d72 != null && local2_2_m8d0fe462e9c69d72.compiled.get() != SectionRenderDispatcher.CompiledSection.UNCOMPILED;
   }

   private void renderEntity(
      Entity arg0_m42aa3407710ef83c,
      double arg1_m42aa3407710ef83c,
      double arg2_m42aa3407710ef83c,
      double arg3_m42aa3407710ef83c,
      float arg4_m42aa3407710ef83c,
      PoseStack arg5_m42aa3407710ef83c,
      MultiBufferSource arg6_m42aa3407710ef83c
   ) {
      double local11_1_m42aa3407710ef83c = Mth.lerp(arg4_m42aa3407710ef83c, arg0_m42aa3407710ef83c.xOld, arg0_m42aa3407710ef83c.getX());
      double local13_2_m42aa3407710ef83c = Mth.lerp(arg4_m42aa3407710ef83c, arg0_m42aa3407710ef83c.yOld, arg0_m42aa3407710ef83c.getY());
      double local15_3_m42aa3407710ef83c = Mth.lerp(arg4_m42aa3407710ef83c, arg0_m42aa3407710ef83c.zOld, arg0_m42aa3407710ef83c.getZ());
      this.entityRenderDispatcher
         .render(
            arg0_m42aa3407710ef83c,
            local11_1_m42aa3407710ef83c - arg1_m42aa3407710ef83c,
            local13_2_m42aa3407710ef83c - arg2_m42aa3407710ef83c,
            local15_3_m42aa3407710ef83c - arg3_m42aa3407710ef83c,
            arg4_m42aa3407710ef83c,
            arg5_m42aa3407710ef83c,
            arg6_m42aa3407710ef83c,
            this.entityRenderDispatcher.getPackedLightCoords(arg0_m42aa3407710ef83c, arg4_m42aa3407710ef83c)
         );
   }

   public void allChanged() {
      sg.MenuIntroTraceRecorder.recordSectionRebuild();
      if (this.level != null) {
         this.level.clearTintCaches();
         if (this.sectionRenderDispatcher == null) {
            this.sectionRenderDispatcher = new SectionRenderDispatcher(
               this.level,
               this,
               Util.backgroundExecutor(),
               this.renderBuffers,
               this.minecraft.getBlockRenderer(),
               this.minecraft.getBlockEntityRenderDispatcher()
            );
         } else {
            this.sectionRenderDispatcher.setLevel(this.level);
         }

         this.cloudRenderer.markForRebuild();
         ItemBlockRenderTypes.setFancy(Minecraft.useFancyGraphics());
         this.lastViewDistance = this.minecraft.options.getEffectiveRenderDistance();
         if (this.viewArea != null) {
            this.viewArea.releaseAllBuffers();
         }

         this.sectionRenderDispatcher.blockUntilClear();
         synchronized (this.globalBlockEntities) {
            this.globalBlockEntities.clear();
         }

         this.viewArea = new ViewArea(this.sectionRenderDispatcher, this.level, this.minecraft.options.getEffectiveRenderDistance(), this);
         this.sectionOcclusionGraph.waitAndReset(this.viewArea);
         this.clearVisibleSections();
         Camera local1_9_m5b54e4e8d65814ac = this.minecraft.gameRenderer.getMainCamera();
         this.viewArea.repositionCamera(SectionPos.of(local1_9_m5b54e4e8d65814ac.getPosition()));
         sg.MenuWorldManager.requestChunkRebuild();
      }
   }

   private void britvaShadowCasters(Camera arg0_mc88108c62f8ff780, DeltaTracker arg1_mc88108c62f8ff780, float arg2_mc88108c62f8ff780) {
      Vec3 local4_1_mc88108c62f8ff780 = arg0_mc88108c62f8ff780.getPosition();
      PoseStack local5_2_mc88108c62f8ff780 = new PoseStack();
      MultiBufferSource.BufferSource local6_3_mc88108c62f8ff780 = this.renderBuffers.bufferSource();
      double local7_4_mc88108c62f8ff780 = sg.ShaderPackManager.entityShadowDistance();
      TickRateManager local9_5_mc88108c62f8ff780 = this.level.tickRateManager();
      boolean local10_6_mc88108c62f8ff780 = sg.ShaderPackManager.shouldRenderShadowEntities();
      boolean local11_9_mc88108c62f8ff780 = !local10_6_mc88108c62f8ff780 && sg.ShaderPackManager.shouldRenderShadowPlayer();
      if (local10_6_mc88108c62f8ff780 || local11_9_mc88108c62f8ff780) {
         this.entityRenderDispatcher.setRenderShadow(false);

         try {
            for (Entity local13_13_mc88108c62f8ff780 : this.level.entitiesForRendering()) {
               if (!(local13_13_mc88108c62f8ff780.distanceToSqr(local4_1_mc88108c62f8ff780) > local7_4_mc88108c62f8ff780 * local7_4_mc88108c62f8ff780)
                  && !sg.MenuWorldManager.isPreviewEntity(local13_13_mc88108c62f8ff780)
                  && (!(local13_13_mc88108c62f8ff780 instanceof LocalPlayer) || arg0_mc88108c62f8ff780.getEntity() == local13_13_mc88108c62f8ff780)
                  && (!local11_9_mc88108c62f8ff780 || local13_13_mc88108c62f8ff780 == arg0_mc88108c62f8ff780.getEntity())) {
                  float local14_18_mc88108c62f8ff780 = arg1_mc88108c62f8ff780.getGameTimeDeltaPartialTick(
                     !local9_5_mc88108c62f8ff780.isEntityFrozen(local13_13_mc88108c62f8ff780)
                  );
                  this.renderEntity(
                     local13_13_mc88108c62f8ff780,
                     local4_1_mc88108c62f8ff780.x,
                     local4_1_mc88108c62f8ff780.y,
                     local4_1_mc88108c62f8ff780.z,
                     local14_18_mc88108c62f8ff780,
                     local5_2_mc88108c62f8ff780,
                     local6_3_mc88108c62f8ff780
                  );
               }
            }

            local6_3_mc88108c62f8ff780.endBatch();
         } finally {
            this.entityRenderDispatcher.setRenderShadow(this.minecraft.options.entityShadows().get());
         }
      }

      if (sg.ShaderPackManager.shouldRenderShadowBlockEntities()) {
         for (SectionRenderDispatcher.RenderSection local13_26_mc88108c62f8ff780 : this.visibleSections) {
            for (BlockEntity local15_28_mc88108c62f8ff780 : local13_26_mc88108c62f8ff780.getCompiled().getRenderableBlockEntities()) {
               BlockPos local16_29_mc88108c62f8ff780 = local15_28_mc88108c62f8ff780.getBlockPos();
               if (!(
                  local16_29_mc88108c62f8ff780.distToCenterSqr(local4_1_mc88108c62f8ff780.x, local4_1_mc88108c62f8ff780.y, local4_1_mc88108c62f8ff780.z)
                     > local7_4_mc88108c62f8ff780 * local7_4_mc88108c62f8ff780
               )) {
                  local5_2_mc88108c62f8ff780.pushPose();
                  local5_2_mc88108c62f8ff780.translate(
                     local16_29_mc88108c62f8ff780.getX() - local4_1_mc88108c62f8ff780.x,
                     local16_29_mc88108c62f8ff780.getY() - local4_1_mc88108c62f8ff780.y,
                     local16_29_mc88108c62f8ff780.getZ() - local4_1_mc88108c62f8ff780.z
                  );
                  this.blockEntityRenderDispatcher
                     .render(local15_28_mc88108c62f8ff780, arg2_mc88108c62f8ff780, local5_2_mc88108c62f8ff780, local6_3_mc88108c62f8ff780);
                  local5_2_mc88108c62f8ff780.popPose();
               }
            }
         }

         local6_3_mc88108c62f8ff780.endBatch();
      }
   }

   private void addCloudsPass(
      FrameGraphBuilder arg0_mf31984511a086df9,
      Matrix4f arg1_mf31984511a086df9,
      Matrix4f arg2_mf31984511a086df9,
      CloudStatus arg3_mf31984511a086df9,
      Vec3 arg4_mf31984511a086df9,
      float arg5_mf31984511a086df9,
      int arg6_mf31984511a086df9,
      float arg7_mf31984511a086df9,
      FogParameters arg8_mf31984511a086df9
   ) {
      FramePass local10_1_mf31984511a086df9 = arg0_mf31984511a086df9.addPass("clouds");
      if (this.targets.clouds != null) {
         this.targets.clouds = local10_1_mf31984511a086df9.readsAndWrites(this.targets.clouds);
      } else {
         this.targets.main = local10_1_mf31984511a086df9.readsAndWrites(this.targets.main);
      }

      ResourceHandle<RenderTarget> local11_4_mf31984511a086df9 = this.targets.clouds;
      local10_1_mf31984511a086df9.executes(
         () -> {
            if (local11_4_mf31984511a086df9 != null) {
               local11_4_mf31984511a086df9.get().setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
               local11_4_mf31984511a086df9.get().clear();
            }

            RenderSystem.setShaderFog(arg8_mf31984511a086df9);
            sg.ShaderPackManager.setRenderStage(20);
            this.cloudRenderer
               .render(
                  arg6_mf31984511a086df9,
                  arg3_mf31984511a086df9,
                  arg7_mf31984511a086df9,
                  arg1_mf31984511a086df9,
                  arg2_mf31984511a086df9,
                  arg4_mf31984511a086df9,
                  arg5_mf31984511a086df9
               );
            sg.ShaderPackManager.setRenderStage(0);
         }
      );
   }

   public void britvaRelight() {
      if (this.level != null && this.viewArea != null) {
         this.level.clearTintCaches();
         this.viewArea.britvaMarkAllDirty();
      }
   }

   public int britvaDestroyStage(int arg0_m588c96c349e211b0, BlockPos arg1_m588c96c349e211b0) {
      BlockDestructionProgress local3_1_m588c96c349e211b0 = this.destroyingBlocks.get(arg0_m588c96c349e211b0);
      return local3_1_m588c96c349e211b0 != null && local3_1_m588c96c349e211b0.getPos().equals(arg1_m588c96c349e211b0)
         ? local3_1_m588c96c349e211b0.getProgress()
         : -1;
   }

   private void addSkyPass(
      FrameGraphBuilder arg0_m86e2d0b0c6503854, Camera arg1_m86e2d0b0c6503854, float arg2_m86e2d0b0c6503854, FogParameters arg3_m86e2d0b0c6503854
   ) {
      FogType local5_1_m86e2d0b0c6503854 = arg1_m86e2d0b0c6503854.getFluidInCamera();
      if (local5_1_m86e2d0b0c6503854 != FogType.POWDER_SNOW
         && local5_1_m86e2d0b0c6503854 != FogType.LAVA
         && !this.doesMobEffectBlockSky(arg1_m86e2d0b0c6503854)) {
         DimensionSpecialEffects local6_2_m86e2d0b0c6503854 = this.level.effects();
         DimensionSpecialEffects.SkyType local7_3_m86e2d0b0c6503854 = local6_2_m86e2d0b0c6503854.skyType();
         if (local7_3_m86e2d0b0c6503854 != DimensionSpecialEffects.SkyType.NONE) {
            FramePass local8_4_m86e2d0b0c6503854 = arg0_m86e2d0b0c6503854.addPass("sky");
            this.targets.main = local8_4_m86e2d0b0c6503854.readsAndWrites(this.targets.main);
            local8_4_m86e2d0b0c6503854.executes(
               () -> {
                  RenderSystem.setShaderFog(arg3_m86e2d0b0c6503854);
                  if (local7_3_m86e2d0b0c6503854 == DimensionSpecialEffects.SkyType.END) {
                     this.skyRenderer.renderEndSky();
                  } else {
                     PoseStack local5_2_m22c959dd5d8c1b80 = new PoseStack();
                     float local6_3_m22c959dd5d8c1b80 = this.level.getSunAngle(arg2_m86e2d0b0c6503854);
                     float local7_4_m22c959dd5d8c1b80 = this.level.getTimeOfDay(arg2_m86e2d0b0c6503854);
                     float local8_5_m22c959dd5d8c1b80 = 1.0F - this.level.getRainLevel(arg2_m86e2d0b0c6503854);
                     float local9_6_m22c959dd5d8c1b80 = this.level.getStarBrightness(arg2_m86e2d0b0c6503854) * local8_5_m22c959dd5d8c1b80;
                     int local10_7_m22c959dd5d8c1b80 = local6_2_m86e2d0b0c6503854.getSunriseOrSunsetColor(local7_4_m22c959dd5d8c1b80);
                     int local11_8_m22c959dd5d8c1b80 = this.level.getMoonPhase();
                     int local12_9_m22c959dd5d8c1b80 = this.level
                        .getSkyColor(this.minecraft.gameRenderer.getMainCamera().getPosition(), arg2_m86e2d0b0c6503854);
                     float local13_10_m22c959dd5d8c1b80 = ARGB.redFloat(local12_9_m22c959dd5d8c1b80);
                     float local14_11_m22c959dd5d8c1b80 = ARGB.greenFloat(local12_9_m22c959dd5d8c1b80);
                     float local15_12_m22c959dd5d8c1b80 = ARGB.blueFloat(local12_9_m22c959dd5d8c1b80);
                     sg.ShaderPackManager.setRenderStage(1);
                     if (!sg.MenuWorldManager.isRenderingMenuWorld() && !sg.ShaderPackManager.hasActivePipeline()) {
                        this.skyRenderer.renderSkyDisc(local13_10_m22c959dd5d8c1b80, local14_11_m22c959dd5d8c1b80, local15_12_m22c959dd5d8c1b80);
                     } else {
                        this.skyRenderer.renderSkyDome(local13_10_m22c959dd5d8c1b80, local14_11_m22c959dd5d8c1b80, local15_12_m22c959dd5d8c1b80);
                     }

                     MultiBufferSource.BufferSource local16_16_m22c959dd5d8c1b80 = this.renderBuffers.bufferSource();
                     if (local6_2_m86e2d0b0c6503854.isSunriseOrSunset(local7_4_m22c959dd5d8c1b80) && !SkyShader.shouldHideSunAndStars()) {
                        sg.ShaderPackManager.setRenderStage(2);
                        this.skyRenderer
                           .renderSunriseAndSunset(
                              local5_2_m22c959dd5d8c1b80, local16_16_m22c959dd5d8c1b80, local6_3_m22c959dd5d8c1b80, local10_7_m22c959dd5d8c1b80
                           );
                        local16_16_m22c959dd5d8c1b80.endBatch();
                     }

                     if (!SkyShader.shouldHideSunAndStars()) {
                        this.skyRenderer
                           .renderSunMoonAndStars(
                              local5_2_m22c959dd5d8c1b80,
                              local16_16_m22c959dd5d8c1b80,
                              local7_4_m22c959dd5d8c1b80,
                              local11_8_m22c959dd5d8c1b80,
                              local8_5_m22c959dd5d8c1b80,
                              local9_6_m22c959dd5d8c1b80,
                              arg3_m86e2d0b0c6503854
                           );
                     }

                     local16_16_m22c959dd5d8c1b80.endBatch();
                     SkyShader.drawAuroraSky(this.level, arg2_m86e2d0b0c6503854, local9_6_m22c959dd5d8c1b80);
                     sg.MenuWorldTransitionRenderer.renderWorldTransition();
                     if (this.shouldRenderDarkDisc(arg2_m86e2d0b0c6503854) && !SkyShader.isFullscreenSkyActive()) {
                        sg.ShaderPackManager.setRenderStage(7);
                        this.skyRenderer.renderDarkDisc(local5_2_m22c959dd5d8c1b80);
                     }

                     sg.ShaderPackManager.setRenderStage(0);
                  }
               }
            );
         }
      }
   }

   public void prepareCullFrustum(Vec3 arg0_m6d5efd5bcf55409c, Matrix4f arg1_m6d5efd5bcf55409c, Matrix4f arg2_m6d5efd5bcf55409c) {
      this.cullingFrustum = sg.ShaderPackManager.shouldUseFrustumCulling()
         ? new Frustum(arg1_m6d5efd5bcf55409c, arg2_m6d5efd5bcf55409c)
         : new sg.AlwaysVisibleFrustum(arg1_m6d5efd5bcf55409c, arg2_m6d5efd5bcf55409c);
      this.cullingFrustum.prepare(arg0_m6d5efd5bcf55409c.x(), arg0_m6d5efd5bcf55409c.y(), arg0_m6d5efd5bcf55409c.z());
   }

   @net.minecraft.util.VisibleForDebug
   public ObjectArrayList<SectionRenderDispatcher.RenderSection> getVisibleSections() {
      return this.visibleSections;
   }

   public SectionRenderDispatcher getSectionRenderDispatcher() {
      return this.sectionRenderDispatcher;
   }

   private void renderBlockDestroyAnimation(
      PoseStack arg0_mb3586e7718183e27, Camera arg1_mb3586e7718183e27, MultiBufferSource.BufferSource arg2_mb3586e7718183e27
   ) {
      Vec3 local4_1_mb3586e7718183e27 = arg1_mb3586e7718183e27.getPosition();
      double local5_2_mb3586e7718183e27 = local4_1_mb3586e7718183e27.x();
      double local7_3_mb3586e7718183e27 = local4_1_mb3586e7718183e27.y();
      double local9_4_mb3586e7718183e27 = local4_1_mb3586e7718183e27.z();

      for (Entry<SortedSet<BlockDestructionProgress>> local12_6_mb3586e7718183e27 : this.destructionProgress.long2ObjectEntrySet()) {
         BlockPos local13_7_mb3586e7718183e27 = BlockPos.of(local12_6_mb3586e7718183e27.getLongKey());
         if (!(local13_7_mb3586e7718183e27.distToCenterSqr(local5_2_mb3586e7718183e27, local7_3_mb3586e7718183e27, local9_4_mb3586e7718183e27) > 1024.0)) {
            SortedSet<BlockDestructionProgress> local14_8_mb3586e7718183e27 = local12_6_mb3586e7718183e27.getValue();
            if (local14_8_mb3586e7718183e27 != null && !local14_8_mb3586e7718183e27.isEmpty()) {
               int local15_9_mb3586e7718183e27 = local14_8_mb3586e7718183e27.last().getProgress();
               arg0_mb3586e7718183e27.pushPose();
               arg0_mb3586e7718183e27.translate(
                  local13_7_mb3586e7718183e27.getX() - local5_2_mb3586e7718183e27,
                  local13_7_mb3586e7718183e27.getY() - local7_3_mb3586e7718183e27,
                  local13_7_mb3586e7718183e27.getZ() - local9_4_mb3586e7718183e27
               );
               PoseStack.Pose local16_10_mb3586e7718183e27 = arg0_mb3586e7718183e27.last();
               VertexConsumer local17_11_mb3586e7718183e27 = new com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator(
                  arg2_mb3586e7718183e27.getBuffer(ModelBakery.DESTROY_TYPES.get(local15_9_mb3586e7718183e27)), local16_10_mb3586e7718183e27, 1.0F
               );
               this.minecraft
                  .getBlockRenderer()
                  .renderBreakingTexture(
                     this.level.getBlockState(local13_7_mb3586e7718183e27),
                     local13_7_mb3586e7718183e27,
                     this.level,
                     arg0_mb3586e7718183e27,
                     local17_11_mb3586e7718183e27
                  );
               arg0_mb3586e7718183e27.popPose();
            }
         }
      }
   }

   public void setSectionRangeDirty(
      int arg0_m9ad01da34c6ad1e1,
      int arg1_m9ad01da34c6ad1e1,
      int arg2_m9ad01da34c6ad1e1,
      int arg3_m9ad01da34c6ad1e1,
      int arg4_m9ad01da34c6ad1e1,
      int arg5_m9ad01da34c6ad1e1
   ) {
      for (int local7_1_m9ad01da34c6ad1e1 = arg2_m9ad01da34c6ad1e1; local7_1_m9ad01da34c6ad1e1 <= arg5_m9ad01da34c6ad1e1; local7_1_m9ad01da34c6ad1e1++) {
         for (int local8_2_m9ad01da34c6ad1e1 = arg0_m9ad01da34c6ad1e1; local8_2_m9ad01da34c6ad1e1 <= arg3_m9ad01da34c6ad1e1; local8_2_m9ad01da34c6ad1e1++) {
            for (int local9_3_m9ad01da34c6ad1e1 = arg1_m9ad01da34c6ad1e1; local9_3_m9ad01da34c6ad1e1 <= arg4_m9ad01da34c6ad1e1; local9_3_m9ad01da34c6ad1e1++) {
               this.setSectionDirty(local8_2_m9ad01da34c6ad1e1, local9_3_m9ad01da34c6ad1e1, local7_1_m9ad01da34c6ad1e1);
            }
         }
      }
   }

   @Nullable
   public RenderTarget getTranslucentTarget() {
      return this.targets.translucent != null ? this.targets.translucent.get() : null;
   }

   public void setBlockDirty(BlockPos arg0_m4e6468cf1f028f8b, BlockState arg1_m4e6468cf1f028f8b, BlockState arg2_m4e6468cf1f028f8b) {
      if (this.minecraft.getModelManager().requiresRender(arg1_m4e6468cf1f028f8b, arg2_m4e6468cf1f028f8b)) {
         this.setBlocksDirty(
            arg0_m4e6468cf1f028f8b.getX(),
            arg0_m4e6468cf1f028f8b.getY(),
            arg0_m4e6468cf1f028f8b.getZ(),
            arg0_m4e6468cf1f028f8b.getX(),
            arg0_m4e6468cf1f028f8b.getY(),
            arg0_m4e6468cf1f028f8b.getZ()
         );
      }
   }

   @net.minecraft.util.VisibleForDebug
   public SectionOcclusionGraph getSectionOcclusionGraph() {
      return this.sectionOcclusionGraph;
   }

   private void renderHitOutline(
      PoseStack arg0_mddaab99a7d2c1373,
      VertexConsumer arg1_mddaab99a7d2c1373,
      Entity arg2_mddaab99a7d2c1373,
      double arg3_mddaab99a7d2c1373,
      double arg4_mddaab99a7d2c1373,
      double arg5_mddaab99a7d2c1373,
      BlockPos arg6_mddaab99a7d2c1373,
      BlockState arg7_mddaab99a7d2c1373,
      int arg8_mddaab99a7d2c1373
   ) {
      ShapeRenderer.renderShape(
         arg0_mddaab99a7d2c1373,
         arg1_mddaab99a7d2c1373,
         arg7_mddaab99a7d2c1373.getShape(this.level, arg6_mddaab99a7d2c1373, CollisionContext.of(arg2_mddaab99a7d2c1373)),
         arg6_mddaab99a7d2c1373.getX() - arg3_mddaab99a7d2c1373,
         arg6_mddaab99a7d2c1373.getY() - arg4_mddaab99a7d2c1373,
         arg6_mddaab99a7d2c1373.getZ() - arg5_mddaab99a7d2c1373,
         arg8_mddaab99a7d2c1373
      );
   }

   private void applyFrustum(Frustum arg0_m1cd5ab0071af3594) {
      if (!Minecraft.getInstance().isSameThread()) {
         throw new IllegalStateException("applyFrustum called from wrong thread: " + Thread.currentThread().getName());
      }

      Profiler.get().push("apply_frustum");
      this.clearVisibleSections();
      this.sectionOcclusionGraph.addSectionsInFrustum(arg0_m1cd5ab0071af3594, this.visibleSections, this.nearbyVisibleSections);
      Profiler.get().pop();
   }

   public boolean hasRenderedAllSections() {
      return this.sectionRenderDispatcher.isQueueEmpty();
   }

   public static Frustum offsetFrustum(Frustum arg0_mb92bd6aa9635a8ef) {
      return new Frustum(arg0_mb92bd6aa9635a8ef).offsetToFullyIncludeCameraCube(8);
   }
}
