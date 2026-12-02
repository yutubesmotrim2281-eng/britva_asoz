package net.minecraft.client.particle;

import com.google.common.collect.EvictingQueue;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Queues;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.SpriteLoader;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleGroup;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;
import net.minecraft.client.particle.WakeParticle;
import net.minecraft.client.particle.BubblePopParticle;
import net.minecraft.client.particle.WhiteSmokeParticle;
import net.minecraft.client.particle.BubbleColumnUpParticle;
import net.minecraft.client.particle.SnowflakeParticle;
import net.minecraft.client.particle.SmokeParticle;
import net.minecraft.client.particle.WhiteAshParticle;
import sg.ShaderPackManager;
import net.minecraft.client.particle.ExplodeParticle;
import net.minecraft.client.particle.SpitParticle;
import net.minecraft.client.particle.BubbleParticle;
import net.minecraft.client.particle.LargeSmokeParticle;

@OnlyIn(Dist.CLIENT)
public class ParticleEngine implements PreparableReloadListener {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final FileToIdConverter PARTICLE_LISTER = FileToIdConverter.json("particles");
   private static final ResourceLocation PARTICLES_ATLAS_INFO = ResourceLocation.withDefaultNamespace("particles");
   private static final int MAX_PARTICLES_PER_LAYER = 16384;
   private static final List<ParticleRenderType> RENDER_ORDER = List.of(
      ParticleRenderType.TERRAIN_SHEET, ParticleRenderType.PARTICLE_SHEET_OPAQUE, ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT
   );
   protected ClientLevel level;
   private final Map<ParticleRenderType, Queue<Particle>> particles = Maps.newIdentityHashMap();
   private final Queue<TrackingEmitter> trackingEmitters = Queues.newArrayDeque();
   private final TextureManager textureManager;
   private final RandomSource random = RandomSource.create();
   private final Int2ObjectMap<ParticleProvider<?>> providers = new Int2ObjectOpenHashMap<>();
   private final Queue<Particle> particlesToAdd = Queues.newArrayDeque();
   private final Map<ResourceLocation, ParticleEngine.MutableSpriteSet> spriteSets = Maps.newHashMap();
   private final TextureAtlas textureAtlas;
   private final Object2IntOpenHashMap<ParticleGroup> trackedParticleCounts = new Object2IntOpenHashMap<>();
   private static final Map<String, Integer> britvaDrawn = new LinkedHashMap<>();
   private static boolean britvaCount;

   private <T extends ParticleOptions> void register(ParticleType<T> arg0_m4213c9a999b3d353, ParticleProvider.Sprite<T> arg1_m4213c9a999b3d353) {
      this.register(
         arg0_m4213c9a999b3d353,
         arg1_me0c6dc0d30a641ac -> (arg2_me79b45d42e7eee0a, arg3_me79b45d42e7eee0a, arg4_me79b45d42e7eee0a, arg5_me79b45d42e7eee0a, arg6_me79b45d42e7eee0a, arg7_me79b45d42e7eee0a, arg8_me79b45d42e7eee0a, arg9_me79b45d42e7eee0a) -> {
            TextureSheetParticle local16_1_me79b45d42e7eee0a = arg1_m4213c9a999b3d353.createParticle(
               arg2_me79b45d42e7eee0a,
               arg3_me79b45d42e7eee0a,
               arg4_me79b45d42e7eee0a,
               arg5_me79b45d42e7eee0a,
               arg6_me79b45d42e7eee0a,
               arg7_me79b45d42e7eee0a,
               arg8_me79b45d42e7eee0a,
               arg9_me79b45d42e7eee0a
            );
            if (local16_1_me79b45d42e7eee0a != null) {
               local16_1_me79b45d42e7eee0a.pickSprite(arg1_me0c6dc0d30a641ac);
            }

            return local16_1_me79b45d42e7eee0a;
         }
      );
   }

   private static String short_(String arg0_m37977e3fd1488450) {
      int local1_1_m37977e3fd1488450 = arg0_m37977e3fd1488450.indexOf("name=");
      int local2_2_m37977e3fd1488450 = arg0_m37977e3fd1488450.indexOf(44, local1_1_m37977e3fd1488450);
      return local1_1_m37977e3fd1488450 >= 0 && local2_2_m37977e3fd1488450 >= 0
         ? arg0_m37977e3fd1488450.substring(local1_1_m37977e3fd1488450 + 5, local2_2_m37977e3fd1488450)
         : arg0_m37977e3fd1488450;
   }

   public void destroy(BlockPos arg0_m890f7359b7532869, BlockState arg1_m890f7359b7532869) {
      if (!arg1_m890f7359b7532869.isAir() && arg1_m890f7359b7532869.shouldSpawnTerrainParticles()) {
         VoxelShape local3_1_m890f7359b7532869 = arg1_m890f7359b7532869.getShape(this.level, arg0_m890f7359b7532869);
         double local4_2_m890f7359b7532869 = 0.25;
         local3_1_m890f7359b7532869.forAllBoxes(
            (arg2_m15be156b881e443f, arg3_m15be156b881e443f, arg4_m15be156b881e443f, arg5_m15be156b881e443f, arg6_m15be156b881e443f, arg7_m15be156b881e443f) -> {
               double local15_1_m15be156b881e443f = Math.min(1.0, arg5_m15be156b881e443f - arg2_m15be156b881e443f);
               double local17_2_m15be156b881e443f = Math.min(1.0, arg6_m15be156b881e443f - arg3_m15be156b881e443f);
               double local19_3_m15be156b881e443f = Math.min(1.0, arg7_m15be156b881e443f - arg4_m15be156b881e443f);
               int local21_4_m15be156b881e443f = Math.max(2, Mth.ceil(local15_1_m15be156b881e443f / 0.25));
               int local22_5_m15be156b881e443f = Math.max(2, Mth.ceil(local17_2_m15be156b881e443f / 0.25));
               int local23_6_m15be156b881e443f = Math.max(2, Mth.ceil(local19_3_m15be156b881e443f / 0.25));

               for (int local24_7_m15be156b881e443f = 0; local24_7_m15be156b881e443f < local21_4_m15be156b881e443f; local24_7_m15be156b881e443f++) {
                  for (int local25_8_m15be156b881e443f = 0; local25_8_m15be156b881e443f < local22_5_m15be156b881e443f; local25_8_m15be156b881e443f++) {
                     for (int local26_9_m15be156b881e443f = 0; local26_9_m15be156b881e443f < local23_6_m15be156b881e443f; local26_9_m15be156b881e443f++) {
                        double local27_10_m15be156b881e443f = (local24_7_m15be156b881e443f + 0.5) / local21_4_m15be156b881e443f;
                        double local29_11_m15be156b881e443f = (local25_8_m15be156b881e443f + 0.5) / local22_5_m15be156b881e443f;
                        double local31_12_m15be156b881e443f = (local26_9_m15be156b881e443f + 0.5) / local23_6_m15be156b881e443f;
                        double local33_13_m15be156b881e443f = local27_10_m15be156b881e443f * local15_1_m15be156b881e443f + arg2_m15be156b881e443f;
                        double local35_14_m15be156b881e443f = local29_11_m15be156b881e443f * local17_2_m15be156b881e443f + arg3_m15be156b881e443f;
                        double local37_15_m15be156b881e443f = local31_12_m15be156b881e443f * local19_3_m15be156b881e443f + arg4_m15be156b881e443f;
                        this.add(
                           new TerrainParticle(
                              this.level,
                              arg0_m890f7359b7532869.getX() + local33_13_m15be156b881e443f,
                              arg0_m890f7359b7532869.getY() + local35_14_m15be156b881e443f,
                              arg0_m890f7359b7532869.getZ() + local37_15_m15be156b881e443f,
                              local27_10_m15be156b881e443f - 0.5,
                              local29_11_m15be156b881e443f - 0.5,
                              local31_12_m15be156b881e443f - 0.5,
                              arg1_m890f7359b7532869,
                              arg0_m890f7359b7532869
                           )
                        );
                     }
                  }
               }
            }
         );
      }
   }

   @Override
   public CompletableFuture<Void> reload(
      PreparableReloadListener.PreparationBarrier arg0_md11666a4f7291168,
      ResourceManager arg1_md11666a4f7291168,
      Executor arg2_md11666a4f7291168,
      Executor arg3_md11666a4f7291168
   ) {
      @OnlyIn(Dist.CLIENT)
      record ParticleDefinition(ResourceLocation id, Optional<List<ResourceLocation>> sprites) {
      }

      CompletableFuture<List<ParticleDefinition>> local5_1_md11666a4f7291168 = CompletableFuture.<Map<ResourceLocation, Resource>>supplyAsync(
            () -> PARTICLE_LISTER.listMatchingResources(arg1_md11666a4f7291168), arg2_md11666a4f7291168
         )
         .thenCompose(
            arg1_mebf508f360f62b0b -> {
               List<CompletableFuture<ParticleDefinition>> local3_1_mebf508f360f62b0b = new ArrayList<>(arg1_mebf508f360f62b0b.size());
               arg1_mebf508f360f62b0b.forEach(
                  (arg2_m16798820ce7bfad1, arg3_m16798820ce7bfad1) -> {
                     ResourceLocation local5_1_m16798820ce7bfad1 = PARTICLE_LISTER.fileToId(arg2_m16798820ce7bfad1);
                     local3_1_mebf508f360f62b0b.add(
                        CompletableFuture.supplyAsync(
                           () -> new ParticleDefinition(
                              local5_1_m16798820ce7bfad1, this.loadParticleDescription(local5_1_m16798820ce7bfad1, arg3_m16798820ce7bfad1)
                           ),
                           arg2_md11666a4f7291168
                        )
                     );
                  }
               );
               return Util.sequence(local3_1_mebf508f360f62b0b);
            }
         );
      CompletableFuture<SpriteLoader.Preparations> local6_2_md11666a4f7291168 = SpriteLoader.create(this.textureAtlas)
         .loadAndStitch(arg1_md11666a4f7291168, PARTICLES_ATLAS_INFO, 0, arg2_md11666a4f7291168)
         .thenCompose(SpriteLoader.Preparations::waitForUpload);
      return CompletableFuture.allOf(local6_2_md11666a4f7291168, local5_1_md11666a4f7291168)
         .thenCompose(arg0_md11666a4f7291168::wait)
         .thenAcceptAsync(
            arg2_m5e605be98a5c89b9 -> {
               this.clearParticles();
               ProfilerFiller local4_1_m5e605be98a5c89b9 = Profiler.get();
               local4_1_m5e605be98a5c89b9.push("upload");
               SpriteLoader.Preparations local5_2_m5e605be98a5c89b9 = local6_2_md11666a4f7291168.join();
               this.textureAtlas.upload(local5_2_m5e605be98a5c89b9);
               local4_1_m5e605be98a5c89b9.popPush("bindSpriteSets");
               Set<ResourceLocation> local6_3_m5e605be98a5c89b9 = new HashSet<>();
               TextureAtlasSprite local7_4_m5e605be98a5c89b9 = local5_2_m5e605be98a5c89b9.missing();
               local5_1_md11666a4f7291168.join().forEach(arg3_mfff7358f2935b36a -> {
                  Optional<List<ResourceLocation>> local5_1_mfff7358f2935b36a = arg3_mfff7358f2935b36a.sprites();
                  if (!local5_1_mfff7358f2935b36a.isEmpty()) {
                     List<TextureAtlasSprite> local6_2_mfff7358f2935b36a = new ArrayList<>();

                     for (ResourceLocation local8_4_mfff7358f2935b36a : local5_1_mfff7358f2935b36a.get()) {
                        TextureAtlasSprite local9_5_mfff7358f2935b36a = local5_2_m5e605be98a5c89b9.regions().get(local8_4_mfff7358f2935b36a);
                        if (local9_5_mfff7358f2935b36a == null) {
                           local6_3_m5e605be98a5c89b9.add(local8_4_mfff7358f2935b36a);
                           local6_2_mfff7358f2935b36a.add(local7_4_m5e605be98a5c89b9);
                        } else {
                           local6_2_mfff7358f2935b36a.add(local9_5_mfff7358f2935b36a);
                        }
                     }

                     if (local6_2_mfff7358f2935b36a.isEmpty()) {
                        local6_2_mfff7358f2935b36a.add(local7_4_m5e605be98a5c89b9);
                     }

                     this.spriteSets.get(arg3_mfff7358f2935b36a.id()).rebind(local6_2_mfff7358f2935b36a);
                  }
               });
               if (!local6_3_m5e605be98a5c89b9.isEmpty()) {
                  LOGGER.warn(
                     "Missing particle sprites: {}",
                     local6_3_m5e605be98a5c89b9.stream().sorted().map(ResourceLocation::toString).collect(Collectors.joining(","))
                  );
               }

               local4_1_m5e605be98a5c89b9.pop();
            },
            arg3_md11666a4f7291168
         );
   }

   public void tick() {
      this.particles.forEach((arg0_m133fbcf6ce1d489e, arg1_m133fbcf6ce1d489e) -> {
         Profiler.get().push(arg0_m133fbcf6ce1d489e.toString());
         this.tickParticleList(arg1_m133fbcf6ce1d489e);
         Profiler.get().pop();
      });
      if (!this.trackingEmitters.isEmpty()) {
         List<TrackingEmitter> local1_1_m18cee55f1f500d5e = Lists.newArrayList();

         for (TrackingEmitter local3_3_m18cee55f1f500d5e : this.trackingEmitters) {
            local3_3_m18cee55f1f500d5e.tick();
            if (!local3_3_m18cee55f1f500d5e.isAlive()) {
               local1_1_m18cee55f1f500d5e.add(local3_3_m18cee55f1f500d5e);
            }
         }

         this.trackingEmitters.removeAll(local1_1_m18cee55f1f500d5e);
      }

      Particle local1_8_m18cee55f1f500d5e;
      if (!this.particlesToAdd.isEmpty()) {
         while ((local1_8_m18cee55f1f500d5e = this.particlesToAdd.poll()) != null) {
            this.particles
               .computeIfAbsent(local1_8_m18cee55f1f500d5e.getRenderType(), arg0_m9895064e6c35b293 -> EvictingQueue.create(16384))
               .add(local1_8_m18cee55f1f500d5e);
         }
      }
   }

   private static void renderParticleType(
      Camera arg0_m0d93150e5842cb4a,
      float arg1_m0d93150e5842cb4a,
      MultiBufferSource.BufferSource arg2_m0d93150e5842cb4a,
      ParticleRenderType arg3_m0d93150e5842cb4a,
      Queue<Particle> arg4_m0d93150e5842cb4a
   ) {
      VertexConsumer local5_1_m0d93150e5842cb4a = arg2_m0d93150e5842cb4a.getBuffer(Objects.requireNonNull(arg3_m0d93150e5842cb4a.renderType()));
      if (britvaCount) {
         britvaDrawn.merge(arg3_m0d93150e5842cb4a.toString(), arg4_m0d93150e5842cb4a.size(), Integer::sum);
      }

      for (Particle local7_4_m0d93150e5842cb4a : arg4_m0d93150e5842cb4a) {
         try {
            local7_4_m0d93150e5842cb4a.render(local5_1_m0d93150e5842cb4a, arg0_m0d93150e5842cb4a, arg1_m0d93150e5842cb4a);
         } catch (Throwable local8_7_m0d93150e5842cb4a) {
            CrashReport local9_8_m0d93150e5842cb4a = CrashReport.forThrowable(local8_7_m0d93150e5842cb4a, "Rendering Particle");
            CrashReportCategory local10_9_m0d93150e5842cb4a = local9_8_m0d93150e5842cb4a.addCategory("Particle being rendered");
            local10_9_m0d93150e5842cb4a.setDetail("Particle", local7_4_m0d93150e5842cb4a::toString);
            local10_9_m0d93150e5842cb4a.setDetail("Particle Type", arg3_m0d93150e5842cb4a::toString);
            throw new ReportedException(local9_8_m0d93150e5842cb4a);
         }
      }
   }

   private void clearParticles() {
      this.particles.clear();
      this.particlesToAdd.clear();
      this.trackingEmitters.clear();
      this.trackedParticleCounts.clear();
   }

   @Nullable
   private <T extends ParticleOptions> Particle makeParticle(
      T arg0_maa3048d8a774ee4e,
      double arg1_maa3048d8a774ee4e,
      double arg2_maa3048d8a774ee4e,
      double arg3_maa3048d8a774ee4e,
      double arg4_maa3048d8a774ee4e,
      double arg5_maa3048d8a774ee4e,
      double arg6_maa3048d8a774ee4e
   ) {
      ParticleProvider<T> local14_1_maa3048d8a774ee4e = (ParticleProvider<T>)this.providers
         .get(BuiltInRegistries.PARTICLE_TYPE.getId(arg0_maa3048d8a774ee4e.getType()));
      return local14_1_maa3048d8a774ee4e == null
         ? null
         : local14_1_maa3048d8a774ee4e.createParticle(
            arg0_maa3048d8a774ee4e,
            this.level,
            arg1_maa3048d8a774ee4e,
            arg2_maa3048d8a774ee4e,
            arg3_maa3048d8a774ee4e,
            arg4_maa3048d8a774ee4e,
            arg5_maa3048d8a774ee4e,
            arg6_maa3048d8a774ee4e
         );
   }

   private void tickParticleList(Collection<Particle> arg0_m968b898998a45149) {
      if (!arg0_m968b898998a45149.isEmpty()) {
         Iterator<Particle> local2_1_m968b898998a45149 = arg0_m968b898998a45149.iterator();

         while (local2_1_m968b898998a45149.hasNext()) {
            Particle local3_2_m968b898998a45149 = local2_1_m968b898998a45149.next();
            this.tickParticle(local3_2_m968b898998a45149);
            if (!local3_2_m968b898998a45149.isAlive()) {
               local3_2_m968b898998a45149.getParticleGroup().ifPresent(arg0_m68e105fda01fdb10 -> this.updateCount(arg0_m68e105fda01fdb10, -1));
               local2_1_m968b898998a45149.remove();
            }
         }
      }
   }

   private <T extends ParticleOptions> void register(
      ParticleType<T> arg0_ma0b6d1a75fad1526, ParticleEngine.SpriteParticleRegistration<T> arg1_ma0b6d1a75fad1526
   ) {
      ParticleEngine.MutableSpriteSet local3_1_ma0b6d1a75fad1526 = new ParticleEngine.MutableSpriteSet();
      this.spriteSets.put(BuiltInRegistries.PARTICLE_TYPE.getKey(arg0_ma0b6d1a75fad1526), local3_1_ma0b6d1a75fad1526);
      this.providers.put(BuiltInRegistries.PARTICLE_TYPE.getId(arg0_ma0b6d1a75fad1526), arg1_ma0b6d1a75fad1526.create(local3_1_ma0b6d1a75fad1526));
   }

   public ParticleEngine(ClientLevel arg0_m430ceebabb51074b, TextureManager arg1_m430ceebabb51074b) {
      this.textureAtlas = new TextureAtlas(TextureAtlas.LOCATION_PARTICLES);
      arg1_m430ceebabb51074b.register(this.textureAtlas.location(), this.textureAtlas);
      this.level = arg0_m430ceebabb51074b;
      this.textureManager = arg1_m430ceebabb51074b;
      this.registerProviders();
   }

   @Nullable
   public Particle createParticle(
      ParticleOptions arg0_macec8513f242e2e7,
      double arg1_macec8513f242e2e7,
      double arg2_macec8513f242e2e7,
      double arg3_macec8513f242e2e7,
      double arg4_macec8513f242e2e7,
      double arg5_macec8513f242e2e7,
      double arg6_macec8513f242e2e7
   ) {
      Particle local14_1_macec8513f242e2e7 = this.makeParticle(
         arg0_macec8513f242e2e7,
         arg1_macec8513f242e2e7,
         arg2_macec8513f242e2e7,
         arg3_macec8513f242e2e7,
         arg4_macec8513f242e2e7,
         arg5_macec8513f242e2e7,
         arg6_macec8513f242e2e7
      );
      if (local14_1_macec8513f242e2e7 != null) {
         this.add(local14_1_macec8513f242e2e7);
         return local14_1_macec8513f242e2e7;
      } else {
         return null;
      }
   }

   public void close() {
      this.textureAtlas.clearTextureData();
   }

   public void createTrackingEmitter(Entity arg0_mafb8a1db9df4caa9, ParticleOptions arg1_mafb8a1db9df4caa9, int arg2_mafb8a1db9df4caa9) {
      this.trackingEmitters.add(new TrackingEmitter(this.level, arg0_mafb8a1db9df4caa9, arg1_mafb8a1db9df4caa9, arg2_mafb8a1db9df4caa9));
   }

   private boolean hasSpaceInParticleLimit(ParticleGroup arg0_m5ee39428c6a90e63) {
      return this.trackedParticleCounts.getInt(arg0_m5ee39428c6a90e63) < arg0_m5ee39428c6a90e63.getLimit();
   }

   public String countParticles() {
      return String.valueOf(this.particles.values().stream().mapToInt(Collection::size).sum());
   }

   public void crack(BlockPos arg0_m4b2bc37a8ce76fbe, Direction arg1_m4b2bc37a8ce76fbe) {
      BlockState local3_1_m4b2bc37a8ce76fbe = this.level.getBlockState(arg0_m4b2bc37a8ce76fbe);
      if (local3_1_m4b2bc37a8ce76fbe.getRenderShape() != RenderShape.INVISIBLE && local3_1_m4b2bc37a8ce76fbe.shouldSpawnTerrainParticles()) {
         int local4_2_m4b2bc37a8ce76fbe = arg0_m4b2bc37a8ce76fbe.getX();
         int local5_3_m4b2bc37a8ce76fbe = arg0_m4b2bc37a8ce76fbe.getY();
         int local6_4_m4b2bc37a8ce76fbe = arg0_m4b2bc37a8ce76fbe.getZ();
         float local7_5_m4b2bc37a8ce76fbe = 0.1F;
         AABB local8_6_m4b2bc37a8ce76fbe = local3_1_m4b2bc37a8ce76fbe.getShape(this.level, arg0_m4b2bc37a8ce76fbe).bounds();
         double local9_7_m4b2bc37a8ce76fbe = local4_2_m4b2bc37a8ce76fbe
            + this.random.nextDouble() * (local8_6_m4b2bc37a8ce76fbe.maxX - local8_6_m4b2bc37a8ce76fbe.minX - 0.2F)
            + 0.1F
            + local8_6_m4b2bc37a8ce76fbe.minX;
         double local11_8_m4b2bc37a8ce76fbe = local5_3_m4b2bc37a8ce76fbe
            + this.random.nextDouble() * (local8_6_m4b2bc37a8ce76fbe.maxY - local8_6_m4b2bc37a8ce76fbe.minY - 0.2F)
            + 0.1F
            + local8_6_m4b2bc37a8ce76fbe.minY;
         double local13_9_m4b2bc37a8ce76fbe = local6_4_m4b2bc37a8ce76fbe
            + this.random.nextDouble() * (local8_6_m4b2bc37a8ce76fbe.maxZ - local8_6_m4b2bc37a8ce76fbe.minZ - 0.2F)
            + 0.1F
            + local8_6_m4b2bc37a8ce76fbe.minZ;
         if (arg1_m4b2bc37a8ce76fbe == Direction.DOWN) {
            local11_8_m4b2bc37a8ce76fbe = local5_3_m4b2bc37a8ce76fbe + local8_6_m4b2bc37a8ce76fbe.minY - 0.1F;
         }

         if (arg1_m4b2bc37a8ce76fbe == Direction.UP) {
            local11_8_m4b2bc37a8ce76fbe = local5_3_m4b2bc37a8ce76fbe + local8_6_m4b2bc37a8ce76fbe.maxY + 0.1F;
         }

         if (arg1_m4b2bc37a8ce76fbe == Direction.NORTH) {
            local13_9_m4b2bc37a8ce76fbe = local6_4_m4b2bc37a8ce76fbe + local8_6_m4b2bc37a8ce76fbe.minZ - 0.1F;
         }

         if (arg1_m4b2bc37a8ce76fbe == Direction.SOUTH) {
            local13_9_m4b2bc37a8ce76fbe = local6_4_m4b2bc37a8ce76fbe + local8_6_m4b2bc37a8ce76fbe.maxZ + 0.1F;
         }

         if (arg1_m4b2bc37a8ce76fbe == Direction.WEST) {
            local9_7_m4b2bc37a8ce76fbe = local4_2_m4b2bc37a8ce76fbe + local8_6_m4b2bc37a8ce76fbe.minX - 0.1F;
         }

         if (arg1_m4b2bc37a8ce76fbe == Direction.EAST) {
            local9_7_m4b2bc37a8ce76fbe = local4_2_m4b2bc37a8ce76fbe + local8_6_m4b2bc37a8ce76fbe.maxX + 0.1F;
         }

         this.add(
            new TerrainParticle(
                  this.level,
                  local9_7_m4b2bc37a8ce76fbe,
                  local11_8_m4b2bc37a8ce76fbe,
                  local13_9_m4b2bc37a8ce76fbe,
                  0.0,
                  0.0,
                  0.0,
                  local3_1_m4b2bc37a8ce76fbe,
                  arg0_m4b2bc37a8ce76fbe
               )
               .setPower(0.2F)
               .scale(0.6F)
         );
      }
   }

   private Optional<List<ResourceLocation>> loadParticleDescription(ResourceLocation arg0_m03ba6adb385b5353, Resource arg1_m03ba6adb385b5353) {
      if (!this.spriteSets.containsKey(arg0_m03ba6adb385b5353)) {
         LOGGER.debug("Redundant texture list for particle: {}", arg0_m03ba6adb385b5353);
         return Optional.empty();
      }

      try (Reader local4_2_m03ba6adb385b5353 = arg1_m03ba6adb385b5353.openAsReader()) {
         ParticleDescription local5_3_m03ba6adb385b5353 = ParticleDescription.fromJson(GsonHelper.parse(local4_2_m03ba6adb385b5353));
         return Optional.of(local5_3_m03ba6adb385b5353.getTextures());
      } catch (IOException local3_13_m03ba6adb385b5353) {
         throw new IllegalStateException("Failed to load description for particle " + arg0_m03ba6adb385b5353, local3_13_m03ba6adb385b5353);
      }
   }

   public void render(Camera arg0_m1d250c13050a8eba, float arg1_m1d250c13050a8eba, MultiBufferSource.BufferSource arg2_m1d250c13050a8eba) {
      this.render(arg0_m1d250c13050a8eba, arg1_m1d250c13050a8eba, arg2_m1d250c13050a8eba, 0);
   }

   public void setLevel(@Nullable ClientLevel arg0_m1c3306655352f919) {
      this.level = arg0_m1c3306655352f919;
      this.clearParticles();
      this.trackingEmitters.clear();
   }

   public static String britvaDrawn() {
      britvaCount = true;
      if (britvaDrawn.isEmpty()) {
         return "нет";
      }

      StringBuilder local0_1_me9bb1d68c0b2926c = new StringBuilder();
      britvaDrawn.forEach(
         (arg1_mfa36ef6c56110241, arg2_mfa36ef6c56110241) -> local0_1_me9bb1d68c0b2926c.append(short_(arg1_mfa36ef6c56110241))
            .append(':')
            .append(arg2_mfa36ef6c56110241)
            .append(' ')
      );
      return local0_1_me9bb1d68c0b2926c.toString().trim();
   }

   private <T extends ParticleOptions> void register(ParticleType<T> arg0_m5b933bccb21b925c, ParticleProvider<T> arg1_m5b933bccb21b925c) {
      this.providers.put(BuiltInRegistries.PARTICLE_TYPE.getId(arg0_m5b933bccb21b925c), arg1_m5b933bccb21b925c);
   }

   private void tickParticle(Particle arg0_m98eb031de60acfd0) {
      try {
         arg0_m98eb031de60acfd0.tick();
      } catch (Throwable local2_3_m98eb031de60acfd0) {
         CrashReport local3_4_m98eb031de60acfd0 = CrashReport.forThrowable(local2_3_m98eb031de60acfd0, "Ticking Particle");
         CrashReportCategory local4_5_m98eb031de60acfd0 = local3_4_m98eb031de60acfd0.addCategory("Particle being ticked");
         local4_5_m98eb031de60acfd0.setDetail("Particle", arg0_m98eb031de60acfd0::toString);
         local4_5_m98eb031de60acfd0.setDetail("Particle Type", arg0_m98eb031de60acfd0.getRenderType()::toString);
         throw new ReportedException(local3_4_m98eb031de60acfd0);
      }
   }

   private static void renderCustomParticles(
      Camera arg0_mbc7b44a2b5e852ab,
      float arg1_mbc7b44a2b5e852ab,
      MultiBufferSource.BufferSource arg2_mbc7b44a2b5e852ab,
      Queue<Particle> arg3_mbc7b44a2b5e852ab
   ) {
      PoseStack local4_1_mbc7b44a2b5e852ab = new PoseStack();

      for (Particle local6_3_mbc7b44a2b5e852ab : arg3_mbc7b44a2b5e852ab) {
         try {
            local6_3_mbc7b44a2b5e852ab.renderCustom(local4_1_mbc7b44a2b5e852ab, arg2_mbc7b44a2b5e852ab, arg0_mbc7b44a2b5e852ab, arg1_mbc7b44a2b5e852ab);
         } catch (Throwable local7_6_mbc7b44a2b5e852ab) {
            CrashReport local8_7_mbc7b44a2b5e852ab = CrashReport.forThrowable(local7_6_mbc7b44a2b5e852ab, "Rendering Particle");
            CrashReportCategory local9_8_mbc7b44a2b5e852ab = local8_7_mbc7b44a2b5e852ab.addCategory("Particle being rendered");
            local9_8_mbc7b44a2b5e852ab.setDetail("Particle", local6_3_mbc7b44a2b5e852ab::toString);
            local9_8_mbc7b44a2b5e852ab.setDetail("Particle Type", "Custom");
            throw new ReportedException(local8_7_mbc7b44a2b5e852ab);
         }
      }
   }

   public void add(Particle arg0_m70bfd7cd9779578a) {
      Optional<ParticleGroup> local2_1_m70bfd7cd9779578a = arg0_m70bfd7cd9779578a.getParticleGroup();
      if (local2_1_m70bfd7cd9779578a.isPresent()) {
         if (this.hasSpaceInParticleLimit(local2_1_m70bfd7cd9779578a.get())) {
            this.particlesToAdd.add(arg0_m70bfd7cd9779578a);
            this.updateCount(local2_1_m70bfd7cd9779578a.get(), 1);
         }
      } else {
         this.particlesToAdd.add(arg0_m70bfd7cd9779578a);
      }
   }

   public void render(
      Camera arg0_mf2ac389068d1f4b0, float arg1_mf2ac389068d1f4b0, MultiBufferSource.BufferSource arg2_mf2ac389068d1f4b0, int arg3_mf2ac389068d1f4b0
   ) {
      if (britvaCount) {
         britvaDrawn.merge("вызовов части " + arg3_mf2ac389068d1f4b0, 1, Integer::sum);
      }

      for (ParticleRenderType local6_3_mf2ac389068d1f4b0 : RENDER_ORDER) {
         if (sg.ShaderPackManager.shouldRenderParticle(local6_3_mf2ac389068d1f4b0, arg3_mf2ac389068d1f4b0)) {
            Queue<Particle> local7_5_mf2ac389068d1f4b0 = this.particles.get(local6_3_mf2ac389068d1f4b0);
            if (local7_5_mf2ac389068d1f4b0 != null && !local7_5_mf2ac389068d1f4b0.isEmpty()) {
               renderParticleType(
                  arg0_mf2ac389068d1f4b0, arg1_mf2ac389068d1f4b0, arg2_mf2ac389068d1f4b0, local6_3_mf2ac389068d1f4b0, local7_5_mf2ac389068d1f4b0
               );
            }
         }
      }

      if (sg.ShaderPackManager.shouldRenderParticle(ParticleRenderType.CUSTOM, arg3_mf2ac389068d1f4b0)) {
         Queue<Particle> local5_8_mf2ac389068d1f4b0 = this.particles.get(ParticleRenderType.CUSTOM);
         if (local5_8_mf2ac389068d1f4b0 != null && !local5_8_mf2ac389068d1f4b0.isEmpty()) {
            renderCustomParticles(arg0_mf2ac389068d1f4b0, arg1_mf2ac389068d1f4b0, arg2_mf2ac389068d1f4b0, local5_8_mf2ac389068d1f4b0);
         }
      }

      arg2_mf2ac389068d1f4b0.endBatch();
   }

   public void createTrackingEmitter(Entity arg0_me421ab169e7731e9, ParticleOptions arg1_me421ab169e7731e9) {
      this.trackingEmitters.add(new TrackingEmitter(this.level, arg0_me421ab169e7731e9, arg1_me421ab169e7731e9));
   }

   private void registerProviders() {
      this.register(ParticleTypes.ANGRY_VILLAGER, HeartParticle.AngryVillagerProvider::new);
      this.register(ParticleTypes.BLOCK_MARKER, new BlockMarker.Provider());
      this.register(ParticleTypes.BLOCK, new TerrainParticle.Provider());
      this.register(ParticleTypes.BUBBLE, net.minecraft.client.particle.BubbleParticle.Provider::new);
      this.register(ParticleTypes.BUBBLE_COLUMN_UP, net.minecraft.client.particle.BubbleColumnUpParticle.Provider::new);
      this.register(ParticleTypes.BUBBLE_POP, net.minecraft.client.particle.BubblePopParticle.Provider::new);
      this.register(ParticleTypes.CAMPFIRE_COSY_SMOKE, CampfireSmokeParticle.CosyProvider::new);
      this.register(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, CampfireSmokeParticle.SignalProvider::new);
      this.register(ParticleTypes.CLOUD, PlayerCloudParticle.Provider::new);
      this.register(ParticleTypes.COMPOSTER, SuspendedTownParticle.ComposterFillProvider::new);
      this.register(ParticleTypes.CRIT, CritParticle.Provider::new);
      this.register(ParticleTypes.CURRENT_DOWN, WaterCurrentDownParticle.Provider::new);
      this.register(ParticleTypes.DAMAGE_INDICATOR, CritParticle.DamageIndicatorProvider::new);
      this.register(ParticleTypes.DRAGON_BREATH, DragonBreathParticle.Provider::new);
      this.register(ParticleTypes.DOLPHIN, SuspendedTownParticle.DolphinSpeedProvider::new);
      this.register(ParticleTypes.DRIPPING_LAVA, DripParticle::createLavaHangParticle);
      this.register(ParticleTypes.FALLING_LAVA, DripParticle::createLavaFallParticle);
      this.register(ParticleTypes.LANDING_LAVA, DripParticle::createLavaLandParticle);
      this.register(ParticleTypes.DRIPPING_WATER, DripParticle::createWaterHangParticle);
      this.register(ParticleTypes.FALLING_WATER, DripParticle::createWaterFallParticle);
      this.register(ParticleTypes.DUST, DustParticle.Provider::new);
      this.register(ParticleTypes.DUST_COLOR_TRANSITION, DustColorTransitionParticle.Provider::new);
      this.register(ParticleTypes.EFFECT, SpellParticle.Provider::new);
      this.register(ParticleTypes.ELDER_GUARDIAN, new MobAppearanceParticle.Provider());
      this.register(ParticleTypes.ENCHANTED_HIT, CritParticle.MagicProvider::new);
      this.register(ParticleTypes.ENCHANT, FlyTowardsPositionParticle.EnchantProvider::new);
      this.register(ParticleTypes.END_ROD, EndRodParticle.Provider::new);
      this.register(ParticleTypes.ENTITY_EFFECT, SpellParticle.MobEffectProvider::new);
      this.register(ParticleTypes.EXPLOSION_EMITTER, new HugeExplosionSeedParticle.Provider());
      this.register(ParticleTypes.EXPLOSION, HugeExplosionParticle.Provider::new);
      this.register(ParticleTypes.SONIC_BOOM, SonicBoomParticle.Provider::new);
      this.register(ParticleTypes.FALLING_DUST, FallingDustParticle.Provider::new);
      this.register(ParticleTypes.GUST, GustParticle.Provider::new);
      this.register(ParticleTypes.SMALL_GUST, GustParticle.SmallProvider::new);
      this.register(ParticleTypes.GUST_EMITTER_LARGE, new GustSeedParticle.Provider(3.0, 7, 0));
      this.register(ParticleTypes.GUST_EMITTER_SMALL, new GustSeedParticle.Provider(1.0, 3, 2));
      this.register(ParticleTypes.FIREWORK, FireworkParticles.SparkProvider::new);
      this.register(ParticleTypes.FISHING, net.minecraft.client.particle.WakeParticle.Provider::new);
      this.register(ParticleTypes.FLAME, FlameParticle.Provider::new);
      this.register(ParticleTypes.INFESTED, SpellParticle.Provider::new);
      this.register(ParticleTypes.SCULK_SOUL, SoulParticle.EmissiveProvider::new);
      this.register(ParticleTypes.SCULK_CHARGE, SculkChargeParticle.Provider::new);
      this.register(ParticleTypes.SCULK_CHARGE_POP, SculkChargePopParticle.Provider::new);
      this.register(ParticleTypes.SOUL, SoulParticle.Provider::new);
      this.register(ParticleTypes.SOUL_FIRE_FLAME, FlameParticle.Provider::new);
      this.register(ParticleTypes.FLASH, FireworkParticles.FlashProvider::new);
      this.register(ParticleTypes.HAPPY_VILLAGER, SuspendedTownParticle.HappyVillagerProvider::new);
      this.register(ParticleTypes.HEART, HeartParticle.Provider::new);
      this.register(ParticleTypes.INSTANT_EFFECT, SpellParticle.InstantProvider::new);
      this.register(ParticleTypes.ITEM, new BreakingItemParticle.Provider());
      this.register(ParticleTypes.ITEM_SLIME, new BreakingItemParticle.SlimeProvider());
      this.register(ParticleTypes.ITEM_COBWEB, new BreakingItemParticle.CobwebProvider());
      this.register(ParticleTypes.ITEM_SNOWBALL, new BreakingItemParticle.SnowballProvider());
      this.register(ParticleTypes.LARGE_SMOKE, net.minecraft.client.particle.LargeSmokeParticle.Provider::new);
      this.register(ParticleTypes.LAVA, LavaParticle.Provider::new);
      this.register(ParticleTypes.MYCELIUM, SuspendedTownParticle.Provider::new);
      this.register(ParticleTypes.NAUTILUS, FlyTowardsPositionParticle.NautilusProvider::new);
      this.register(ParticleTypes.NOTE, NoteParticle.Provider::new);
      this.register(ParticleTypes.POOF, net.minecraft.client.particle.ExplodeParticle.Provider::new);
      this.register(ParticleTypes.PORTAL, PortalParticle.Provider::new);
      this.register(ParticleTypes.RAIN, WaterDropParticle.Provider::new);
      this.register(ParticleTypes.SMOKE, net.minecraft.client.particle.SmokeParticle.Provider::new);
      this.register(ParticleTypes.WHITE_SMOKE, net.minecraft.client.particle.WhiteSmokeParticle.Provider::new);
      this.register(ParticleTypes.SNEEZE, PlayerCloudParticle.SneezeProvider::new);
      this.register(ParticleTypes.SNOWFLAKE, net.minecraft.client.particle.SnowflakeParticle.Provider::new);
      this.register(ParticleTypes.SPIT, net.minecraft.client.particle.SpitParticle.Provider::new);
      this.register(ParticleTypes.SWEEP_ATTACK, AttackSweepParticle.Provider::new);
      this.register(ParticleTypes.TOTEM_OF_UNDYING, TotemParticle.Provider::new);
      this.register(ParticleTypes.SQUID_INK, SquidInkParticle.Provider::new);
      this.register(ParticleTypes.UNDERWATER, SuspendedParticle.UnderwaterProvider::new);
      this.register(ParticleTypes.SPLASH, SplashParticle.Provider::new);
      this.register(ParticleTypes.WITCH, SpellParticle.WitchProvider::new);
      this.register(ParticleTypes.DRIPPING_HONEY, DripParticle::createHoneyHangParticle);
      this.register(ParticleTypes.FALLING_HONEY, DripParticle::createHoneyFallParticle);
      this.register(ParticleTypes.LANDING_HONEY, DripParticle::createHoneyLandParticle);
      this.register(ParticleTypes.FALLING_NECTAR, DripParticle::createNectarFallParticle);
      this.register(ParticleTypes.FALLING_SPORE_BLOSSOM, DripParticle::createSporeBlossomFallParticle);
      this.register(ParticleTypes.SPORE_BLOSSOM_AIR, SuspendedParticle.SporeBlossomAirProvider::new);
      this.register(ParticleTypes.ASH, AshParticle.Provider::new);
      this.register(ParticleTypes.CRIMSON_SPORE, SuspendedParticle.CrimsonSporeProvider::new);
      this.register(ParticleTypes.WARPED_SPORE, SuspendedParticle.WarpedSporeProvider::new);
      this.register(ParticleTypes.DRIPPING_OBSIDIAN_TEAR, DripParticle::createObsidianTearHangParticle);
      this.register(ParticleTypes.FALLING_OBSIDIAN_TEAR, DripParticle::createObsidianTearFallParticle);
      this.register(ParticleTypes.LANDING_OBSIDIAN_TEAR, DripParticle::createObsidianTearLandParticle);
      this.register(ParticleTypes.REVERSE_PORTAL, ReversePortalParticle.ReversePortalProvider::new);
      this.register(ParticleTypes.WHITE_ASH, net.minecraft.client.particle.WhiteAshParticle.Provider::new);
      this.register(ParticleTypes.SMALL_FLAME, FlameParticle.SmallFlameProvider::new);
      this.register(ParticleTypes.DRIPPING_DRIPSTONE_WATER, DripParticle::createDripstoneWaterHangParticle);
      this.register(ParticleTypes.FALLING_DRIPSTONE_WATER, DripParticle::createDripstoneWaterFallParticle);
      this.register(ParticleTypes.CHERRY_LEAVES, FallingLeavesParticle.CherryProvider::new);
      this.register(ParticleTypes.PALE_OAK_LEAVES, FallingLeavesParticle.PaleOakProvider::new);
      this.register(ParticleTypes.DRIPPING_DRIPSTONE_LAVA, DripParticle::createDripstoneLavaHangParticle);
      this.register(ParticleTypes.FALLING_DRIPSTONE_LAVA, DripParticle::createDripstoneLavaFallParticle);
      this.register(ParticleTypes.VIBRATION, VibrationSignalParticle.Provider::new);
      this.register(ParticleTypes.TRAIL, TrailParticle.Provider::new);
      this.register(ParticleTypes.GLOW_SQUID_INK, SquidInkParticle.GlowInkProvider::new);
      this.register(ParticleTypes.GLOW, GlowParticle.GlowSquidProvider::new);
      this.register(ParticleTypes.WAX_ON, GlowParticle.WaxOnProvider::new);
      this.register(ParticleTypes.WAX_OFF, GlowParticle.WaxOffProvider::new);
      this.register(ParticleTypes.ELECTRIC_SPARK, GlowParticle.ElectricSparkProvider::new);
      this.register(ParticleTypes.SCRAPE, GlowParticle.ScrapeProvider::new);
      this.register(ParticleTypes.SHRIEK, ShriekParticle.Provider::new);
      this.register(ParticleTypes.EGG_CRACK, SuspendedTownParticle.EggCrackProvider::new);
      this.register(ParticleTypes.DUST_PLUME, DustPlumeParticle.Provider::new);
      this.register(ParticleTypes.TRIAL_SPAWNER_DETECTED_PLAYER, TrialSpawnerDetectionParticle.Provider::new);
      this.register(ParticleTypes.TRIAL_SPAWNER_DETECTED_PLAYER_OMINOUS, TrialSpawnerDetectionParticle.Provider::new);
      this.register(ParticleTypes.VAULT_CONNECTION, FlyTowardsPositionParticle.VaultConnectionProvider::new);
      this.register(ParticleTypes.DUST_PILLAR, new TerrainParticle.DustPillarProvider());
      this.register(ParticleTypes.RAID_OMEN, SpellParticle.Provider::new);
      this.register(ParticleTypes.TRIAL_OMEN, SpellParticle.Provider::new);
      this.register(ParticleTypes.OMINOUS_SPAWNING, FlyStraightTowardsParticle.OminousSpawnProvider::new);
      this.register(ParticleTypes.BLOCK_CRUMBLE, new TerrainParticle.CrumblingProvider());
   }

   private void updateCount(ParticleGroup arg0_me9111d2c86c102e1, int arg1_me9111d2c86c102e1) {
      this.trackedParticleCounts.addTo(arg0_me9111d2c86c102e1, arg1_me9111d2c86c102e1);
   }

   @OnlyIn(Dist.CLIENT)
   static class MutableSpriteSet implements SpriteSet {
      private List<TextureAtlasSprite> sprites;

      @Override
      public TextureAtlasSprite get(int arg0_m11f54af811dbc59d, int arg1_m11f54af811dbc59d) {
         return this.sprites.get(arg0_m11f54af811dbc59d * (this.sprites.size() - 1) / arg1_m11f54af811dbc59d);
      }

      @Override
      public TextureAtlasSprite get(RandomSource arg0_mee74968bcf1c9f8b) {
         return this.sprites.get(arg0_mee74968bcf1c9f8b.nextInt(this.sprites.size()));
      }

      public void rebind(List<TextureAtlasSprite> arg0_macffb8f4e3d27009) {
         this.sprites = ImmutableList.copyOf(arg0_macffb8f4e3d27009);
      }
   }

   @FunctionalInterface
   @OnlyIn(Dist.CLIENT)
   interface SpriteParticleRegistration<T extends ParticleOptions> {
      ParticleProvider<T> create(SpriteSet var1);
   }
}
