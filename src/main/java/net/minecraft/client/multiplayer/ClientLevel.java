package net.minecraft.client.multiplayer;

import britva.client.bot.BotSessionManager;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Queues;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BooleanSupplier;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintCache;
import net.minecraft.client.multiplayer.prediction.BlockStatePredictionHandler;
import net.minecraft.client.particle.FireworkParticles;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.LevelEventHandler;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.resources.sounds.EntityBoundSoundInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Cursor3D;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.ARGB;
import net.minecraft.util.CubicSampler;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.profiling.Zone;
import net.minecraft.world.Difficulty;
import net.minecraft.world.TickRateManager;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.crafting.RecipeAccess;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.FuelValues;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.entity.EntityTickList;
import net.minecraft.world.level.entity.LevelCallback;
import net.minecraft.world.level.entity.LevelEntityGetter;
import net.minecraft.world.level.entity.TransientEntitySectionManager;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.storage.WritableLevelData;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.ticks.BlackholeTickAccess;
import net.minecraft.world.ticks.LevelTickAccess;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;
import sg.ShaderPackManager;
import sg.WorldGeometryChangeHooks;

@OnlyIn(Dist.CLIENT)
public class ClientLevel extends Level {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final double FLUID_PARTICLE_SPAWN_OFFSET = 0.05;
   private static final int NORMAL_LIGHT_UPDATES_PER_FRAME = 10;
   private static final int LIGHT_UPDATE_QUEUE_SIZE_THRESHOLD = 1000;
   final EntityTickList tickingEntities = new EntityTickList();
   private final TransientEntitySectionManager<Entity> entityStorage = new TransientEntitySectionManager<>(Entity.class, new ClientLevel.EntityCallbacks());
   private final ClientPacketListener connection;
   private final LevelRenderer levelRenderer;
   private final LevelEventHandler levelEventHandler;
   public final ClientLevel.ClientLevelData clientLevelData;
   private final DimensionSpecialEffects effects;
   private final TickRateManager tickRateManager;
   private final Minecraft minecraft = Minecraft.getInstance();
   final List<AbstractClientPlayer> players = Lists.newArrayList();
   final List<EnderDragonPart> dragonParts = Lists.newArrayList();
   private final Map<MapId, MapItemSavedData> mapData = Maps.newHashMap();
   private static final int CLOUD_COLOR = -1;
   private int skyFlashTime;
   private final Object2ObjectArrayMap<ColorResolver, BlockTintCache> tintCaches = Util.make(
      new Object2ObjectArrayMap<>(3),
      arg0_m0ba5c72f8d78a445 -> {
         arg0_m0ba5c72f8d78a445.put(
            BiomeColors.GRASS_COLOR_RESOLVER,
            new BlockTintCache(arg0_m81588fb4ba9f07f0 -> this.calculateBlockTint(arg0_m81588fb4ba9f07f0, BiomeColors.GRASS_COLOR_RESOLVER))
         );
         arg0_m0ba5c72f8d78a445.put(
            BiomeColors.FOLIAGE_COLOR_RESOLVER,
            new BlockTintCache(arg0_m30b19b1535534d35 -> this.calculateBlockTint(arg0_m30b19b1535534d35, BiomeColors.FOLIAGE_COLOR_RESOLVER))
         );
         arg0_m0ba5c72f8d78a445.put(
            BiomeColors.WATER_COLOR_RESOLVER,
            new BlockTintCache(arg0_m7495e2649c001e25 -> this.calculateBlockTint(arg0_m7495e2649c001e25, BiomeColors.WATER_COLOR_RESOLVER))
         );
      }
   );
   private final ClientChunkCache chunkSource;
   private final Deque<Runnable> lightUpdateQueue = Queues.newArrayDeque();
   private int serverSimulationDistance;
   private final BlockStatePredictionHandler blockStatePredictionHandler = new BlockStatePredictionHandler();
   private final int seaLevel;
   private boolean tickDayTime;
   private static final Set<Item> MARKER_PARTICLE_ITEMS = Set.of(Items.BARRIER, Items.LIGHT);

   @Override
   public void globalLevelEvent(int arg0_m8a7a07dcfbe46689, BlockPos arg1_m8a7a07dcfbe46689, int arg2_m8a7a07dcfbe46689) {
      if (!this.britvaSkipRender()) {
         this.levelEventHandler.globalLevelEvent(arg0_m8a7a07dcfbe46689, arg1_m8a7a07dcfbe46689, arg2_m8a7a07dcfbe46689);
      }
   }

   @Override
   public void setMapData(MapId arg0_md59187ffad848600, MapItemSavedData arg1_md59187ffad848600) {
   }

   @Override
   public boolean shouldTickDeath(Entity arg0_m920f43514b4b6fca) {
      return arg0_m920f43514b4b6fca.chunkPosition().getChessboardDistance(this.minecraft.player.chunkPosition()) <= this.serverSimulationDistance;
   }

   BlockStatePredictionHandler getBlockStatePredictionHandler() {
      return this.blockStatePredictionHandler;
   }

   private void playSound(
      double arg0_mb8f099725d5bca80,
      double arg1_mb8f099725d5bca80,
      double arg2_mb8f099725d5bca80,
      SoundEvent arg3_mb8f099725d5bca80,
      SoundSource arg4_mb8f099725d5bca80,
      float arg5_mb8f099725d5bca80,
      float arg6_mb8f099725d5bca80,
      boolean arg7_mb8f099725d5bca80,
      long arg8_mb8f099725d5bca80
   ) {
      if (!this.britvaSkipRender()) {
         double local14_2_mb8f099725d5bca80 = this.minecraft
            .gameRenderer
            .getMainCamera()
            .getPosition()
            .distanceToSqr(arg0_mb8f099725d5bca80, arg1_mb8f099725d5bca80, arg2_mb8f099725d5bca80);
         SimpleSoundInstance local16_3_mb8f099725d5bca80 = new SimpleSoundInstance(
            arg3_mb8f099725d5bca80,
            arg4_mb8f099725d5bca80,
            arg5_mb8f099725d5bca80,
            arg6_mb8f099725d5bca80,
            RandomSource.create(arg8_mb8f099725d5bca80),
            arg0_mb8f099725d5bca80,
            arg1_mb8f099725d5bca80,
            arg2_mb8f099725d5bca80
         );
         if (arg7_mb8f099725d5bca80 && local14_2_mb8f099725d5bca80 > 100.0) {
            double local17_4_mb8f099725d5bca80 = Math.sqrt(local14_2_mb8f099725d5bca80) / 40.0;
            this.minecraft.getSoundManager().playDelayed(local16_3_mb8f099725d5bca80, (int)(local17_4_mb8f099725d5bca80 * 20.0));
         } else {
            this.minecraft.getSoundManager().play(local16_3_mb8f099725d5bca80);
         }
      }
   }

   public void setServerSimulationDistance(int arg0_m535b60b78b6e0642) {
      this.serverSimulationDistance = arg0_m535b60b78b6e0642;
   }

   @Override
   public TickRateManager tickRateManager() {
      return this.tickRateManager;
   }

   public int calculateBlockTint(BlockPos arg0_m544a63d9a22dc5c2, ColorResolver arg1_m544a63d9a22dc5c2) {
      int local3_1_m544a63d9a22dc5c2 = Minecraft.getInstance().options.biomeBlendRadius().get();
      if (local3_1_m544a63d9a22dc5c2 == 0) {
         return arg1_m544a63d9a22dc5c2.getColor(this.getBiome(arg0_m544a63d9a22dc5c2).value(), arg0_m544a63d9a22dc5c2.getX(), arg0_m544a63d9a22dc5c2.getZ());
      }

      int local4_3_m544a63d9a22dc5c2 = (local3_1_m544a63d9a22dc5c2 * 2 + 1) * (local3_1_m544a63d9a22dc5c2 * 2 + 1);
      int local5_4_m544a63d9a22dc5c2 = 0;
      int local6_5_m544a63d9a22dc5c2 = 0;
      int local7_6_m544a63d9a22dc5c2 = 0;
      Cursor3D local8_7_m544a63d9a22dc5c2 = new Cursor3D(
         arg0_m544a63d9a22dc5c2.getX() - local3_1_m544a63d9a22dc5c2,
         arg0_m544a63d9a22dc5c2.getY(),
         arg0_m544a63d9a22dc5c2.getZ() - local3_1_m544a63d9a22dc5c2,
         arg0_m544a63d9a22dc5c2.getX() + local3_1_m544a63d9a22dc5c2,
         arg0_m544a63d9a22dc5c2.getY(),
         arg0_m544a63d9a22dc5c2.getZ() + local3_1_m544a63d9a22dc5c2
      );
      BlockPos.MutableBlockPos local9_8_m544a63d9a22dc5c2 = new BlockPos.MutableBlockPos();

      while (local8_7_m544a63d9a22dc5c2.advance()) {
         local9_8_m544a63d9a22dc5c2.set(local8_7_m544a63d9a22dc5c2.nextX(), local8_7_m544a63d9a22dc5c2.nextY(), local8_7_m544a63d9a22dc5c2.nextZ());
         int local10_9_m544a63d9a22dc5c2 = arg1_m544a63d9a22dc5c2.getColor(
            this.getBiome(local9_8_m544a63d9a22dc5c2).value(), local9_8_m544a63d9a22dc5c2.getX(), local9_8_m544a63d9a22dc5c2.getZ()
         );
         local5_4_m544a63d9a22dc5c2 += (local10_9_m544a63d9a22dc5c2 & 0xFF0000) >> 16;
         local6_5_m544a63d9a22dc5c2 += (local10_9_m544a63d9a22dc5c2 & 0xFF00) >> 8;
         local7_6_m544a63d9a22dc5c2 += local10_9_m544a63d9a22dc5c2 & 0xFF;
      }

      return (local5_4_m544a63d9a22dc5c2 / local4_3_m544a63d9a22dc5c2 & 0xFF) << 16
         | (local6_5_m544a63d9a22dc5c2 / local4_3_m544a63d9a22dc5c2 & 0xFF) << 8
         | local7_6_m544a63d9a22dc5c2 / local4_3_m544a63d9a22dc5c2 & 0xFF;
   }

   private void spawnFluidParticle(
      double arg0_m1f7b1eb0acf67988,
      double arg1_m1f7b1eb0acf67988,
      double arg2_m1f7b1eb0acf67988,
      double arg3_m1f7b1eb0acf67988,
      double arg4_m1f7b1eb0acf67988,
      ParticleOptions arg5_m1f7b1eb0acf67988
   ) {
      this.addParticle(
         arg5_m1f7b1eb0acf67988,
         Mth.lerp(this.random.nextDouble(), arg0_m1f7b1eb0acf67988, arg1_m1f7b1eb0acf67988),
         arg4_m1f7b1eb0acf67988,
         Mth.lerp(this.random.nextDouble(), arg2_m1f7b1eb0acf67988, arg3_m1f7b1eb0acf67988),
         0.0,
         0.0,
         0.0
      );
   }

   public int getCloudColor(float arg0_mb49ca627c062dcbf) {
      int local2_1_mb49ca627c062dcbf = -1;
      float local3_2_mb49ca627c062dcbf = this.getRainLevel(arg0_mb49ca627c062dcbf);
      if (local3_2_mb49ca627c062dcbf > 0.0F) {
         int local4_3_mb49ca627c062dcbf = ARGB.scaleRGB(ARGB.greyscale(local2_1_mb49ca627c062dcbf), 0.6F);
         local2_1_mb49ca627c062dcbf = ARGB.lerp(local3_2_mb49ca627c062dcbf * 0.95F, local2_1_mb49ca627c062dcbf, local4_3_mb49ca627c062dcbf);
      }

      float local4_5_mb49ca627c062dcbf = this.getTimeOfDay(arg0_mb49ca627c062dcbf);
      float local5_6_mb49ca627c062dcbf = Mth.cos(local4_5_mb49ca627c062dcbf * (float) (Math.PI * 2)) * 2.0F + 0.5F;
      local5_6_mb49ca627c062dcbf = Mth.clamp(local5_6_mb49ca627c062dcbf, 0.0F, 1.0F);
      local2_1_mb49ca627c062dcbf = ARGB.multiply(
         local2_1_mb49ca627c062dcbf,
         ARGB.colorFromFloat(
            1.0F, local5_6_mb49ca627c062dcbf * 0.9F + 0.1F, local5_6_mb49ca627c062dcbf * 0.9F + 0.1F, local5_6_mb49ca627c062dcbf * 0.85F + 0.15F
         )
      );
      float local6_7_mb49ca627c062dcbf = this.getThunderLevel(arg0_mb49ca627c062dcbf);
      if (local6_7_mb49ca627c062dcbf > 0.0F) {
         int local7_8_mb49ca627c062dcbf = ARGB.scaleRGB(ARGB.greyscale(local2_1_mb49ca627c062dcbf), 0.2F);
         local2_1_mb49ca627c062dcbf = ARGB.lerp(local6_7_mb49ca627c062dcbf * 0.95F, local2_1_mb49ca627c062dcbf, local7_8_mb49ca627c062dcbf);
      }

      return local2_1_mb49ca627c062dcbf;
   }

   public void setSectionRangeDirty(
      int arg0_mbec42b0099c6946b,
      int arg1_mbec42b0099c6946b,
      int arg2_mbec42b0099c6946b,
      int arg3_mbec42b0099c6946b,
      int arg4_mbec42b0099c6946b,
      int arg5_mbec42b0099c6946b
   ) {
      if (!this.britvaSkipRender()) {
         this.levelRenderer
            .setSectionRangeDirty(
               arg0_mbec42b0099c6946b, arg1_mbec42b0099c6946b, arg2_mbec42b0099c6946b, arg3_mbec42b0099c6946b, arg4_mbec42b0099c6946b, arg5_mbec42b0099c6946b
            );
      }
   }

   public void onChunkLoaded(ChunkPos arg0_m46503e42f8584a0c) {
      this.tintCaches
         .forEach(
            (arg1_m2a3bec36eaf8eb33, arg2_m2a3bec36eaf8eb33) -> arg2_m2a3bec36eaf8eb33.invalidateForChunk(arg0_m46503e42f8584a0c.x, arg0_m46503e42f8584a0c.z)
         );
      this.entityStorage.startTicking(arg0_m46503e42f8584a0c);
      sg.WorldGeometryChangeHooks.notifyChunkChanged(this, arg0_m46503e42f8584a0c.x, arg0_m46503e42f8584a0c.z);
   }

   @Override
   public LevelTickAccess<Fluid> getFluidTicks() {
      return BlackholeTickAccess.emptyLevelList();
   }

   public void doAnimateTick(
      int arg0_mc1419e0263b7ca12,
      int arg1_mc1419e0263b7ca12,
      int arg2_mc1419e0263b7ca12,
      int arg3_mc1419e0263b7ca12,
      RandomSource arg4_mc1419e0263b7ca12,
      @Nullable Block arg5_mc1419e0263b7ca12,
      BlockPos.MutableBlockPos arg6_mc1419e0263b7ca12
   ) {
      int local8_1_mc1419e0263b7ca12 = arg0_mc1419e0263b7ca12 + this.random.nextInt(arg3_mc1419e0263b7ca12) - this.random.nextInt(arg3_mc1419e0263b7ca12);
      int local9_2_mc1419e0263b7ca12 = arg1_mc1419e0263b7ca12 + this.random.nextInt(arg3_mc1419e0263b7ca12) - this.random.nextInt(arg3_mc1419e0263b7ca12);
      int local10_3_mc1419e0263b7ca12 = arg2_mc1419e0263b7ca12 + this.random.nextInt(arg3_mc1419e0263b7ca12) - this.random.nextInt(arg3_mc1419e0263b7ca12);
      arg6_mc1419e0263b7ca12.set(local8_1_mc1419e0263b7ca12, local9_2_mc1419e0263b7ca12, local10_3_mc1419e0263b7ca12);
      BlockState local11_4_mc1419e0263b7ca12 = this.getBlockState(arg6_mc1419e0263b7ca12);
      local11_4_mc1419e0263b7ca12.getBlock().animateTick(local11_4_mc1419e0263b7ca12, this, arg6_mc1419e0263b7ca12, arg4_mc1419e0263b7ca12);
      FluidState local12_5_mc1419e0263b7ca12 = this.getFluidState(arg6_mc1419e0263b7ca12);
      if (!local12_5_mc1419e0263b7ca12.isEmpty()) {
         local12_5_mc1419e0263b7ca12.animateTick(this, arg6_mc1419e0263b7ca12, arg4_mc1419e0263b7ca12);
         ParticleOptions local13_6_mc1419e0263b7ca12 = local12_5_mc1419e0263b7ca12.getDripParticle();
         if (local13_6_mc1419e0263b7ca12 != null && this.random.nextInt(10) == 0) {
            boolean local14_7_mc1419e0263b7ca12 = local11_4_mc1419e0263b7ca12.isFaceSturdy(this, arg6_mc1419e0263b7ca12, Direction.DOWN);
            BlockPos local15_8_mc1419e0263b7ca12 = arg6_mc1419e0263b7ca12.below();
            this.trySpawnDripParticles(
               local15_8_mc1419e0263b7ca12, this.getBlockState(local15_8_mc1419e0263b7ca12), local13_6_mc1419e0263b7ca12, local14_7_mc1419e0263b7ca12
            );
         }
      }

      if (arg5_mc1419e0263b7ca12 == local11_4_mc1419e0263b7ca12.getBlock()) {
         this.addParticle(
            new BlockParticleOption(ParticleTypes.BLOCK_MARKER, local11_4_mc1419e0263b7ca12),
            local8_1_mc1419e0263b7ca12 + 0.5,
            local9_2_mc1419e0263b7ca12 + 0.5,
            local10_3_mc1419e0263b7ca12 + 0.5,
            0.0,
            0.0,
            0.0
         );
      }

      if (!local11_4_mc1419e0263b7ca12.isCollisionShapeFullBlock(this, arg6_mc1419e0263b7ca12)) {
         this.getBiome(arg6_mc1419e0263b7ca12)
            .value()
            .getAmbientParticle()
            .ifPresent(
               arg1_mdf8091544e796f1f -> {
                  if (arg1_mdf8091544e796f1f.canSpawn(this.random)) {
                     this.addParticle(
                        arg1_mdf8091544e796f1f.getOptions(),
                        arg6_mc1419e0263b7ca12.getX() + this.random.nextDouble(),
                        arg6_mc1419e0263b7ca12.getY() + this.random.nextDouble(),
                        arg6_mc1419e0263b7ca12.getZ() + this.random.nextDouble(),
                        0.0,
                        0.0,
                        0.0
                     );
                  }
               }
            );
      }
   }

   public List<EnderDragonPart> dragonParts() {
      return this.dragonParts;
   }

   @Override
   public int getBlockTint(BlockPos arg0_me39f80d6e58c97db, ColorResolver arg1_me39f80d6e58c97db) {
      BlockTintCache local3_1_me39f80d6e58c97db = this.tintCaches.get(arg1_me39f80d6e58c97db);
      return local3_1_me39f80d6e58c97db.getColor(arg0_me39f80d6e58c97db);
   }

   public void animateTick(int arg0_mf23480886aa57efa, int arg1_mf23480886aa57efa, int arg2_mf23480886aa57efa) {
      int local4_1_mf23480886aa57efa = 32;
      RandomSource local5_2_mf23480886aa57efa = RandomSource.create();
      Block local6_3_mf23480886aa57efa = this.getMarkerParticleTarget();
      BlockPos.MutableBlockPos local7_4_mf23480886aa57efa = new BlockPos.MutableBlockPos();

      for (int local8_5_mf23480886aa57efa = 0; local8_5_mf23480886aa57efa < 667; local8_5_mf23480886aa57efa++) {
         this.doAnimateTick(
            arg0_mf23480886aa57efa,
            arg1_mf23480886aa57efa,
            arg2_mf23480886aa57efa,
            16,
            local5_2_mf23480886aa57efa,
            local6_3_mf23480886aa57efa,
            local7_4_mf23480886aa57efa
         );
         this.doAnimateTick(
            arg0_mf23480886aa57efa,
            arg1_mf23480886aa57efa,
            arg2_mf23480886aa57efa,
            32,
            local5_2_mf23480886aa57efa,
            local6_3_mf23480886aa57efa,
            local7_4_mf23480886aa57efa
         );
      }
   }

   @Override
   public void createFireworks(
      double arg0_m4075866904246333,
      double arg1_m4075866904246333,
      double arg2_m4075866904246333,
      double arg3_m4075866904246333,
      double arg4_m4075866904246333,
      double arg5_m4075866904246333,
      List<FireworkExplosion> arg6_m4075866904246333
   ) {
      if (!this.britvaSkipRender()) {
         if (arg6_m4075866904246333.isEmpty()) {
            for (int local14_2_m4075866904246333 = 0; local14_2_m4075866904246333 < this.random.nextInt(3) + 2; local14_2_m4075866904246333++) {
               this.addParticle(
                  ParticleTypes.POOF,
                  arg0_m4075866904246333,
                  arg1_m4075866904246333,
                  arg2_m4075866904246333,
                  this.random.nextGaussian() * 0.05,
                  0.005,
                  this.random.nextGaussian() * 0.05
               );
            }
         } else {
            this.minecraft
               .particleEngine
               .add(
                  new FireworkParticles.Starter(
                     this,
                     arg0_m4075866904246333,
                     arg1_m4075866904246333,
                     arg2_m4075866904246333,
                     arg3_m4075866904246333,
                     arg4_m4075866904246333,
                     arg5_m4075866904246333,
                     this.minecraft.particleEngine,
                     arg6_m4075866904246333
                  )
               );
         }
      }
   }

   public DimensionSpecialEffects effects() {
      return this.effects;
   }

   public void queueLightUpdate(Runnable arg0_m4269ffbbe64d13be) {
      this.lightUpdateQueue.add(arg0_m4269ffbbe64d13be);
   }

   @Override
   public void disconnect() {
      this.connection.getConnection().disconnect(Component.translatable("multiplayer.status.quitting"));
   }

   @Override
   public void explode(
      @Nullable Entity arg0_mddaadaf2ecbeec2f,
      @Nullable DamageSource arg1_mddaadaf2ecbeec2f,
      @Nullable ExplosionDamageCalculator arg2_mddaadaf2ecbeec2f,
      double arg3_mddaadaf2ecbeec2f,
      double arg4_mddaadaf2ecbeec2f,
      double arg5_mddaadaf2ecbeec2f,
      float arg6_mddaadaf2ecbeec2f,
      boolean arg7_mddaadaf2ecbeec2f,
      Level.ExplosionInteraction arg8_mddaadaf2ecbeec2f,
      ParticleOptions arg9_mddaadaf2ecbeec2f,
      ParticleOptions arg10_mddaadaf2ecbeec2f,
      Holder<SoundEvent> arg11_mddaadaf2ecbeec2f
   ) {
   }

   @Override
   public Scoreboard getScoreboard() {
      return this.connection.scoreboard();
   }

   public void setSectionDirtyWithNeighbors(int arg0_m19adcb343a0e8fa6, int arg1_m19adcb343a0e8fa6, int arg2_m19adcb343a0e8fa6) {
      if (!this.britvaSkipRender()) {
         this.levelRenderer.setSectionDirtyWithNeighbors(arg0_m19adcb343a0e8fa6, arg1_m19adcb343a0e8fa6, arg2_m19adcb343a0e8fa6);
      }
   }

   public ClientLevel(
      ClientPacketListener arg0_m5bc7590d11f1925a,
      ClientLevel.ClientLevelData arg1_m5bc7590d11f1925a,
      ResourceKey<Level> arg2_m5bc7590d11f1925a,
      Holder<DimensionType> arg3_m5bc7590d11f1925a,
      int arg4_m5bc7590d11f1925a,
      int arg5_m5bc7590d11f1925a,
      LevelRenderer arg6_m5bc7590d11f1925a,
      boolean arg7_m5bc7590d11f1925a,
      long arg8_m5bc7590d11f1925a,
      int arg9_m5bc7590d11f1925a
   ) {
      super(
         arg1_m5bc7590d11f1925a,
         arg2_m5bc7590d11f1925a,
         arg0_m5bc7590d11f1925a.registryAccess(),
         arg3_m5bc7590d11f1925a,
         true,
         arg7_m5bc7590d11f1925a,
         arg8_m5bc7590d11f1925a,
         1000000
      );
      this.connection = arg0_m5bc7590d11f1925a;
      this.chunkSource = new ClientChunkCache(this, arg4_m5bc7590d11f1925a);
      this.tickRateManager = new TickRateManager();
      this.clientLevelData = arg1_m5bc7590d11f1925a;
      this.levelRenderer = arg6_m5bc7590d11f1925a;
      this.seaLevel = arg9_m5bc7590d11f1925a;
      this.levelEventHandler = new LevelEventHandler(this.minecraft, this, arg6_m5bc7590d11f1925a);
      this.effects = DimensionSpecialEffects.forType(arg3_m5bc7590d11f1925a.value());
      this.setDefaultSpawnPos(new BlockPos(8, 64, 8), 0.0F);
      this.serverSimulationDistance = arg5_m5bc7590d11f1925a;
      this.updateSkyBrightness();
      this.prepareWeather();
   }

   @Override
   public FuelValues fuelValues() {
      return this.connection.fuelValues();
   }

   @Override
   public RecipeAccess recipeAccess() {
      return this.connection.recipes();
   }

   @Override
   public void playLocalSound(
      double arg0_mb50f87ff52cc9dbd,
      double arg1_mb50f87ff52cc9dbd,
      double arg2_mb50f87ff52cc9dbd,
      SoundEvent arg3_mb50f87ff52cc9dbd,
      SoundSource arg4_mb50f87ff52cc9dbd,
      float arg5_mb50f87ff52cc9dbd,
      float arg6_mb50f87ff52cc9dbd,
      boolean arg7_mb50f87ff52cc9dbd
   ) {
      this.playSound(
         arg0_mb50f87ff52cc9dbd,
         arg1_mb50f87ff52cc9dbd,
         arg2_mb50f87ff52cc9dbd,
         arg3_mb50f87ff52cc9dbd,
         arg4_mb50f87ff52cc9dbd,
         arg5_mb50f87ff52cc9dbd,
         arg6_mb50f87ff52cc9dbd,
         arg7_mb50f87ff52cc9dbd,
         this.random.nextLong()
      );
   }

   @Nullable
   @Override
   public Entity getEntity(int arg0_ma319fa304d3fbbb8) {
      return this.getEntities().get(arg0_ma319fa304d3fbbb8);
   }

   public void overrideMapData(MapId arg0_m882fe82fc14ec169, MapItemSavedData arg1_m882fe82fc14ec169) {
      this.mapData.put(arg0_m882fe82fc14ec169, arg1_m882fe82fc14ec169);
   }

   @Override
   public PotionBrewing potionBrewing() {
      return this.connection.potionBrewing();
   }

   public int getSkyColor(Vec3 arg0_m659cddfd44ff6429, float arg1_m659cddfd44ff6429) {
      float local3_1_m659cddfd44ff6429 = this.getTimeOfDay(arg1_m659cddfd44ff6429);
      Vec3 local4_2_m659cddfd44ff6429 = arg0_m659cddfd44ff6429.subtract(2.0, 2.0, 2.0).scale(0.25);
      Vec3 local5_3_m659cddfd44ff6429 = CubicSampler.gaussianSampleVec3(
         local4_2_m659cddfd44ff6429,
         (arg0_mab288833fbbea605, arg1_mab288833fbbea605, arg2_mab288833fbbea605) -> Vec3.fromRGB24(
            this.getBiomeManager().getNoiseBiomeAtQuart(arg0_mab288833fbbea605, arg1_mab288833fbbea605, arg2_mab288833fbbea605).value().getSkyColor()
         )
      );
      float local6_4_m659cddfd44ff6429 = Mth.cos(local3_1_m659cddfd44ff6429 * (float) (Math.PI * 2)) * 2.0F + 0.5F;
      local6_4_m659cddfd44ff6429 = Mth.clamp(local6_4_m659cddfd44ff6429, 0.0F, 1.0F);
      local5_3_m659cddfd44ff6429 = local5_3_m659cddfd44ff6429.scale(local6_4_m659cddfd44ff6429);
      int local7_5_m659cddfd44ff6429 = ARGB.color(local5_3_m659cddfd44ff6429);
      float local8_6_m659cddfd44ff6429 = this.getRainLevel(arg1_m659cddfd44ff6429);
      if (local8_6_m659cddfd44ff6429 > 0.0F) {
         float local9_7_m659cddfd44ff6429 = 0.6F;
         float local10_8_m659cddfd44ff6429 = local8_6_m659cddfd44ff6429 * 0.75F;
         int local11_9_m659cddfd44ff6429 = ARGB.scaleRGB(ARGB.greyscale(local7_5_m659cddfd44ff6429), 0.6F);
         local7_5_m659cddfd44ff6429 = ARGB.lerp(local10_8_m659cddfd44ff6429, local7_5_m659cddfd44ff6429, local11_9_m659cddfd44ff6429);
      }

      float local9_11_m659cddfd44ff6429 = this.getThunderLevel(arg1_m659cddfd44ff6429);
      if (local9_11_m659cddfd44ff6429 > 0.0F) {
         float local10_12_m659cddfd44ff6429 = 0.2F;
         float local11_13_m659cddfd44ff6429 = local9_11_m659cddfd44ff6429 * 0.75F;
         int local12_14_m659cddfd44ff6429 = ARGB.scaleRGB(ARGB.greyscale(local7_5_m659cddfd44ff6429), 0.2F);
         local7_5_m659cddfd44ff6429 = ARGB.lerp(local11_13_m659cddfd44ff6429, local7_5_m659cddfd44ff6429, local12_14_m659cddfd44ff6429);
      }

      int local10_16_m659cddfd44ff6429 = this.getSkyFlashTime();
      if (local10_16_m659cddfd44ff6429 > 0) {
         float local11_17_m659cddfd44ff6429 = Math.min(local10_16_m659cddfd44ff6429 - arg1_m659cddfd44ff6429, 1.0F);
         local11_17_m659cddfd44ff6429 *= 0.45F;
         local7_5_m659cddfd44ff6429 = ARGB.lerp(local11_17_m659cddfd44ff6429, local7_5_m659cddfd44ff6429, ARGB.color(204, 204, 255));
      }

      return local7_5_m659cddfd44ff6429;
   }

   @Override
   public void destroyBlockProgress(int arg0_m7fb36159821e3391, BlockPos arg1_m7fb36159821e3391, int arg2_m7fb36159821e3391) {
      if (!this.britvaSkipRender()) {
         this.levelRenderer.destroyBlockProgress(arg0_m7fb36159821e3391, arg1_m7fb36159821e3391, arg2_m7fb36159821e3391);
      }
   }

   @Override
   public void playLocalSound(
      Entity arg0_m4f07373bbcb22eac,
      SoundEvent arg1_m4f07373bbcb22eac,
      SoundSource arg2_m4f07373bbcb22eac,
      float arg3_m4f07373bbcb22eac,
      float arg4_m4f07373bbcb22eac
   ) {
      if (!this.britvaSkipRender()) {
         this.minecraft
            .getSoundManager()
            .play(
               new EntityBoundSoundInstance(
                  arg1_m4f07373bbcb22eac,
                  arg2_m4f07373bbcb22eac,
                  arg3_m4f07373bbcb22eac,
                  arg4_m4f07373bbcb22eac,
                  arg0_m4f07373bbcb22eac,
                  this.random.nextLong()
               )
            );
      }
   }

   public void setTimeFromServer(long arg0_m11e6f7a752b78653, long arg1_m11e6f7a752b78653, boolean arg2_m11e6f7a752b78653) {
      this.clientLevelData.setGameTime(arg0_m11e6f7a752b78653);
      this.clientLevelData.setDayTime(arg1_m11e6f7a752b78653);
      this.tickDayTime = arg2_m11e6f7a752b78653;
   }

   @Override
   public void playSeededSound(
      @Nullable Player arg0_m630a06f1e73ab9ff,
      double arg1_m630a06f1e73ab9ff,
      double arg2_m630a06f1e73ab9ff,
      double arg3_m630a06f1e73ab9ff,
      Holder<SoundEvent> arg4_m630a06f1e73ab9ff,
      SoundSource arg5_m630a06f1e73ab9ff,
      float arg6_m630a06f1e73ab9ff,
      float arg7_m630a06f1e73ab9ff,
      long arg8_m630a06f1e73ab9ff
   ) {
      if (!this.britvaSkipRender()) {
         if (arg0_m630a06f1e73ab9ff == this.minecraft.player) {
            this.playSound(
               arg1_m630a06f1e73ab9ff,
               arg2_m630a06f1e73ab9ff,
               arg3_m630a06f1e73ab9ff,
               arg4_m630a06f1e73ab9ff.value(),
               arg5_m630a06f1e73ab9ff,
               arg6_m630a06f1e73ab9ff,
               arg7_m630a06f1e73ab9ff,
               false,
               arg8_m630a06f1e73ab9ff
            );
         }
      }
   }

   public int getEntityCount() {
      return this.entityStorage.count();
   }

   @Override
   public boolean setBlock(BlockPos arg0_m54fdc58e849740f9, BlockState arg1_m54fdc58e849740f9, int arg2_m54fdc58e849740f9, int arg3_m54fdc58e849740f9) {
      if (this.blockStatePredictionHandler.isPredicting()) {
         BlockState local5_1_m54fdc58e849740f9 = this.getBlockState(arg0_m54fdc58e849740f9);
         boolean local6_2_m54fdc58e849740f9 = super.setBlock(arg0_m54fdc58e849740f9, arg1_m54fdc58e849740f9, arg2_m54fdc58e849740f9, arg3_m54fdc58e849740f9);
         if (local6_2_m54fdc58e849740f9) {
            this.blockStatePredictionHandler.retainKnownServerState(arg0_m54fdc58e849740f9, local5_1_m54fdc58e849740f9, this.minecraft.player);
         }

         return local6_2_m54fdc58e849740f9;
      } else {
         return super.setBlock(arg0_m54fdc58e849740f9, arg1_m54fdc58e849740f9, arg2_m54fdc58e849740f9, arg3_m54fdc58e849740f9);
      }
   }

   @Override
   public FeatureFlagSet enabledFeatures() {
      return this.connection.enabledFeatures();
   }

   @Override
   public boolean hasChunk(int arg0_m75a9cf0100f7903a, int arg1_m75a9cf0100f7903a) {
      return true;
   }

   @Override
   public void sendPacketToServer(Packet<?> arg0_m7b2e6f1c92874084) {
      this.connection.send(arg0_m7b2e6f1c92874084);
   }

   protected Map<MapId, MapItemSavedData> getAllMapData() {
      return ImmutableMap.copyOf(this.mapData);
   }

   public void removeEntity(int arg0_mac0a14b1c42c83c8, Entity.RemovalReason arg1_mac0a14b1c42c83c8) {
      Entity local3_1_mac0a14b1c42c83c8 = this.getEntities().get(arg0_mac0a14b1c42c83c8);
      if (local3_1_mac0a14b1c42c83c8 != null) {
         local3_1_mac0a14b1c42c83c8.setRemoved(arg1_mac0a14b1c42c83c8);
         local3_1_mac0a14b1c42c83c8.onClientRemoval();
      }
   }

   @Override
   public void addAlwaysVisibleParticle(
      ParticleOptions arg0_mc7fda9aeab24d0df,
      boolean arg1_mc7fda9aeab24d0df,
      double arg2_mc7fda9aeab24d0df,
      double arg3_mc7fda9aeab24d0df,
      double arg4_mc7fda9aeab24d0df,
      double arg5_mc7fda9aeab24d0df,
      double arg6_mc7fda9aeab24d0df,
      double arg7_mc7fda9aeab24d0df
   ) {
      if (!this.britvaSkipRender()) {
         this.levelRenderer
            .addParticle(
               arg0_mc7fda9aeab24d0df,
               arg0_mc7fda9aeab24d0df.getType().getOverrideLimiter() || arg1_mc7fda9aeab24d0df,
               true,
               arg2_mc7fda9aeab24d0df,
               arg3_mc7fda9aeab24d0df,
               arg4_mc7fda9aeab24d0df,
               arg5_mc7fda9aeab24d0df,
               arg6_mc7fda9aeab24d0df,
               arg7_mc7fda9aeab24d0df
            );
      }
   }

   @Nullable
   private Block getMarkerParticleTarget() {
      if (this.minecraft.gameMode.getPlayerMode() == GameType.CREATIVE) {
         ItemStack local1_1_m088141145e6b64cd = this.minecraft.player.getMainHandItem();
         Item local2_2_m088141145e6b64cd = local1_1_m088141145e6b64cd.getItem();
         if (MARKER_PARTICLE_ITEMS.contains(local2_2_m088141145e6b64cd) && local2_2_m088141145e6b64cd instanceof BlockItem local3_3_m088141145e6b64cd) {
            return local3_3_m088141145e6b64cd.getBlock();
         }
      }

      return null;
   }

   public void pollLightUpdates() {
      int local1_1_m466f079cdc562930 = this.lightUpdateQueue.size();
      int local2_4_m466f079cdc562930 = local1_1_m466f079cdc562930 < 1000 ? Math.max(10, local1_1_m466f079cdc562930 / 10) : local1_1_m466f079cdc562930;

      for (int local3_5_m466f079cdc562930 = 0; local3_5_m466f079cdc562930 < local2_4_m466f079cdc562930; local3_5_m466f079cdc562930++) {
         Runnable local4_6_m466f079cdc562930 = this.lightUpdateQueue.poll();
         if (local4_6_m466f079cdc562930 == null) {
            break;
         }

         local4_6_m466f079cdc562930.run();
      }
   }

   @Override
   public void levelEvent(@Nullable Player arg0_m02393cfb3a72f8c6, int arg1_m02393cfb3a72f8c6, BlockPos arg2_m02393cfb3a72f8c6, int arg3_m02393cfb3a72f8c6) {
      if (!this.britvaSkipRender()) {
         try {
            this.levelEventHandler.levelEvent(arg1_m02393cfb3a72f8c6, arg2_m02393cfb3a72f8c6, arg3_m02393cfb3a72f8c6);
         } catch (Throwable local5_4_m02393cfb3a72f8c6) {
            CrashReport local6_5_m02393cfb3a72f8c6 = CrashReport.forThrowable(local5_4_m02393cfb3a72f8c6, "Playing level event");
            CrashReportCategory local7_6_m02393cfb3a72f8c6 = local6_5_m02393cfb3a72f8c6.addCategory("Level event being played");
            local7_6_m02393cfb3a72f8c6.setDetail("Block coordinates", CrashReportCategory.formatLocation(this, arg2_m02393cfb3a72f8c6));
            local7_6_m02393cfb3a72f8c6.setDetail("Event source", arg0_m02393cfb3a72f8c6);
            local7_6_m02393cfb3a72f8c6.setDetail("Event type", arg1_m02393cfb3a72f8c6);
            local7_6_m02393cfb3a72f8c6.setDetail("Event data", arg3_m02393cfb3a72f8c6);
            throw new ReportedException(local6_5_m02393cfb3a72f8c6);
         }
      }
   }

   @Override
   public int getSeaLevel() {
      return this.seaLevel;
   }

   @Override
   public List<AbstractClientPlayer> players() {
      return this.players;
   }

   public Iterable<Entity> entitiesForRendering() {
      return this.getEntities().getAll();
   }

   @Override
   public void addDestroyBlockEffect(BlockPos arg0_m305e8a118cb5196a, BlockState arg1_m305e8a118cb5196a) {
      this.minecraft.particleEngine.destroy(arg0_m305e8a118cb5196a, arg1_m305e8a118cb5196a);
   }

   public void tickEntities() {
      ProfilerFiller local1_1_md8cdd32865f211ed = Profiler.get();
      local1_1_md8cdd32865f211ed.push("entities");
      this.tickingEntities.forEach(arg0_m827dd5d032b5273e -> {
         if (!arg0_m827dd5d032b5273e.isRemoved() && !arg0_m827dd5d032b5273e.isPassenger() && !this.tickRateManager.isEntityFrozen(arg0_m827dd5d032b5273e)) {
            this.guardEntityTick(this::tickNonPassenger, arg0_m827dd5d032b5273e);
         }
      });
      local1_1_md8cdd32865f211ed.pop();
      this.tickBlockEntities();
   }

   @Override
   public void playSeededSound(
      @Nullable Player arg0_m06b1040f78a8c2a9,
      Entity arg1_m06b1040f78a8c2a9,
      Holder<SoundEvent> arg2_m06b1040f78a8c2a9,
      SoundSource arg3_m06b1040f78a8c2a9,
      float arg4_m06b1040f78a8c2a9,
      float arg5_m06b1040f78a8c2a9,
      long arg6_m06b1040f78a8c2a9
   ) {
      if (!this.britvaSkipRender()) {
         if (arg0_m06b1040f78a8c2a9 == this.minecraft.player) {
            this.minecraft
               .getSoundManager()
               .play(
                  new EntityBoundSoundInstance(
                     arg2_m06b1040f78a8c2a9.value(),
                     arg3_m06b1040f78a8c2a9,
                     arg4_m06b1040f78a8c2a9,
                     arg5_m06b1040f78a8c2a9,
                     arg1_m06b1040f78a8c2a9,
                     arg6_m06b1040f78a8c2a9
                  )
               );
         }
      }
   }

   @Override
   public void setBlocksDirty(BlockPos arg0_m6097fc266a3de10e, BlockState arg1_m6097fc266a3de10e, BlockState arg2_m6097fc266a3de10e) {
      sg.WorldGeometryChangeHooks.notifyBlockChanged(this, arg0_m6097fc266a3de10e);
      if (!this.britvaSkipRender()) {
         this.levelRenderer.setBlockDirty(arg0_m6097fc266a3de10e, arg1_m6097fc266a3de10e, arg2_m6097fc266a3de10e);
      }
   }

   public void addEntity(Entity arg0_m692c88ba65c6535c) {
      this.removeEntity(arg0_m692c88ba65c6535c.getId(), Entity.RemovalReason.DISCARDED);
      this.entityStorage.addEntity(arg0_m692c88ba65c6535c);
   }

   @Override
   public String toString() {
      return "ClientLevel";
   }

   @Override
   public MapId getFreeMapId() {
      return new MapId(0);
   }

   public ClientLevel.ClientLevelData getLevelData() {
      return this.clientLevelData;
   }

   public boolean isTickingEntity(Entity arg0_mf5dd4767588413a5) {
      return this.tickingEntities.contains(arg0_mf5dd4767588413a5);
   }

   @Override
   public String gatherChunkSourceStats() {
      return "Chunks[C] W: " + this.chunkSource.gatherStats() + " E: " + this.entityStorage.gatherStats();
   }

   @Override
   public void sendBlockUpdated(
      BlockPos arg0_me954295d4b61891f, BlockState arg1_me954295d4b61891f, BlockState arg2_me954295d4b61891f, int arg3_me954295d4b61891f
   ) {
      if (!this.britvaSkipRender()) {
         this.levelRenderer.blockChanged(this, arg0_me954295d4b61891f, arg1_me954295d4b61891f, arg2_me954295d4b61891f, arg3_me954295d4b61891f);
      }
   }

   private boolean britvaSkipRender() {
      return BotSessionManager.getInstance().isContextSwapped();
   }

   public ClientChunkCache getChunkSource() {
      return this.chunkSource;
   }

   @Override
   protected LevelEntityGetter<Entity> getEntities() {
      return this.entityStorage.getEntityGetter();
   }

   @Nullable
   @Override
   public MapItemSavedData getMapData(MapId arg0_mc637b9633a7054f4) {
      return this.mapData.get(arg0_mc637b9633a7054f4);
   }

   @Override
   public CrashReportCategory fillReportDetails(CrashReport arg0_m66143d6daf0591cf) {
      CrashReportCategory local2_1_m66143d6daf0591cf = super.fillReportDetails(arg0_m66143d6daf0591cf);
      local2_1_m66143d6daf0591cf.setDetail("Server brand", () -> this.minecraft.player.connection.serverBrand());
      local2_1_m66143d6daf0591cf.setDetail(
         "Server type", () -> this.minecraft.getSingleplayerServer() == null ? "Non-integrated multiplayer server" : "Integrated singleplayer server"
      );
      local2_1_m66143d6daf0591cf.setDetail("Tracked entity count", () -> String.valueOf(this.getEntityCount()));
      return local2_1_m66143d6daf0591cf;
   }

   public void tick(BooleanSupplier arg0_m6d7ce15ed6972a63) {
      this.getWorldBorder().tick();
      this.updateSkyBrightness();
      if (this.tickRateManager().runsNormally()) {
         this.tickTime();
      }

      if (this.skyFlashTime > 0) {
         this.setSkyFlashTime(this.skyFlashTime - 1);
      }

      try (Zone local2_3_m6d7ce15ed6972a63 = Profiler.get().zone("blocks")) {
         this.chunkSource.tick(arg0_m6d7ce15ed6972a63, true);
      }
   }

   private void spawnParticle(
      BlockPos arg0_md7f927d9e15c99a4, ParticleOptions arg1_md7f927d9e15c99a4, VoxelShape arg2_md7f927d9e15c99a4, double arg3_md7f927d9e15c99a4
   ) {
      this.spawnFluidParticle(
         arg0_md7f927d9e15c99a4.getX() + arg2_md7f927d9e15c99a4.min(Direction.Axis.X),
         arg0_md7f927d9e15c99a4.getX() + arg2_md7f927d9e15c99a4.max(Direction.Axis.X),
         arg0_md7f927d9e15c99a4.getZ() + arg2_md7f927d9e15c99a4.min(Direction.Axis.Z),
         arg0_md7f927d9e15c99a4.getZ() + arg2_md7f927d9e15c99a4.max(Direction.Axis.Z),
         arg3_md7f927d9e15c99a4,
         arg1_md7f927d9e15c99a4
      );
   }

   @Override
   public void gameEvent(Holder<GameEvent> arg0_m53970441be505e73, Vec3 arg1_m53970441be505e73, GameEvent.Context arg2_m53970441be505e73) {
   }

   public void handleBlockChangedAck(int arg0_m940fde57e9eaa875) {
      this.blockStatePredictionHandler.endPredictionsUpTo(arg0_m940fde57e9eaa875, this);
   }

   @Override
   public LevelTickAccess<Block> getBlockTicks() {
      return BlackholeTickAccess.emptyLevelList();
   }

   private void trySpawnDripParticles(
      BlockPos arg0_m9fba5039040a458c, BlockState arg1_m9fba5039040a458c, ParticleOptions arg2_m9fba5039040a458c, boolean arg3_m9fba5039040a458c
   ) {
      if (arg1_m9fba5039040a458c.getFluidState().isEmpty()) {
         VoxelShape local5_1_m9fba5039040a458c = arg1_m9fba5039040a458c.getCollisionShape(this, arg0_m9fba5039040a458c);
         double local6_2_m9fba5039040a458c = local5_1_m9fba5039040a458c.max(Direction.Axis.Y);
         if (local6_2_m9fba5039040a458c < 1.0) {
            if (arg3_m9fba5039040a458c) {
               this.spawnFluidParticle(
                  arg0_m9fba5039040a458c.getX(),
                  arg0_m9fba5039040a458c.getX() + 1,
                  arg0_m9fba5039040a458c.getZ(),
                  arg0_m9fba5039040a458c.getZ() + 1,
                  arg0_m9fba5039040a458c.getY() + 1 - 0.05,
                  arg2_m9fba5039040a458c
               );
            }
         } else if (!arg1_m9fba5039040a458c.is(BlockTags.IMPERMEABLE)) {
            double local8_4_m9fba5039040a458c = local5_1_m9fba5039040a458c.min(Direction.Axis.Y);
            if (local8_4_m9fba5039040a458c > 0.0) {
               this.spawnParticle(
                  arg0_m9fba5039040a458c, arg2_m9fba5039040a458c, local5_1_m9fba5039040a458c, arg0_m9fba5039040a458c.getY() + local8_4_m9fba5039040a458c - 0.05
               );
            } else {
               BlockPos local10_6_m9fba5039040a458c = arg0_m9fba5039040a458c.below();
               BlockState local11_7_m9fba5039040a458c = this.getBlockState(local10_6_m9fba5039040a458c);
               VoxelShape local12_8_m9fba5039040a458c = local11_7_m9fba5039040a458c.getCollisionShape(this, local10_6_m9fba5039040a458c);
               double local13_9_m9fba5039040a458c = local12_8_m9fba5039040a458c.max(Direction.Axis.Y);
               if (local13_9_m9fba5039040a458c < 1.0 && local11_7_m9fba5039040a458c.getFluidState().isEmpty()) {
                  this.spawnParticle(arg0_m9fba5039040a458c, arg2_m9fba5039040a458c, local5_1_m9fba5039040a458c, arg0_m9fba5039040a458c.getY() - 0.05);
               }
            }
         }
      }
   }

   public int getSkyFlashTime() {
      return this.minecraft.options.hideLightningFlash().get() ? 0 : this.skyFlashTime;
   }

   public float getStarBrightness(float arg0_m7c9dd3abc0c64011) {
      float local2_1_m7c9dd3abc0c64011 = this.getTimeOfDay(arg0_m7c9dd3abc0c64011);
      float local3_2_m7c9dd3abc0c64011 = 1.0F - (Mth.cos(local2_1_m7c9dd3abc0c64011 * (float) (Math.PI * 2)) * 2.0F + 0.25F);
      local3_2_m7c9dd3abc0c64011 = Mth.clamp(local3_2_m7c9dd3abc0c64011, 0.0F, 1.0F);
      return local3_2_m7c9dd3abc0c64011 * local3_2_m7c9dd3abc0c64011 * 0.5F;
   }

   @Override
   public void addParticle(
      ParticleOptions arg0_mc6b322fca42ffd98,
      boolean arg1_mc6b322fca42ffd98,
      boolean arg2_mc6b322fca42ffd98,
      double arg3_mc6b322fca42ffd98,
      double arg4_mc6b322fca42ffd98,
      double arg5_mc6b322fca42ffd98,
      double arg6_mc6b322fca42ffd98,
      double arg7_mc6b322fca42ffd98,
      double arg8_mc6b322fca42ffd98
   ) {
      if (!this.britvaSkipRender()) {
         this.levelRenderer
            .addParticle(
               arg0_mc6b322fca42ffd98,
               arg0_mc6b322fca42ffd98.getType().getOverrideLimiter() || arg1_mc6b322fca42ffd98,
               arg2_mc6b322fca42ffd98,
               arg3_mc6b322fca42ffd98,
               arg4_mc6b322fca42ffd98,
               arg5_mc6b322fca42ffd98,
               arg6_mc6b322fca42ffd98,
               arg7_mc6b322fca42ffd98,
               arg8_mc6b322fca42ffd98
            );
      }
   }

   @Override
   public float getShade(Direction arg0_md90119c3784dfe72, boolean arg1_md90119c3784dfe72) {
      if (sg.ShaderPackManager.usesModernLighting(this)) {
         return 1.0F;
      }

      boolean local3_2_md90119c3784dfe72 = this.effects().constantAmbientLight();
      if (!arg1_md90119c3784dfe72) {
         return local3_2_md90119c3784dfe72 ? 0.9F : 1.0F;
      }

      switch (arg0_md90119c3784dfe72) {
         case DOWN:
            return local3_2_md90119c3784dfe72 ? 0.9F : 0.5F;
         case UP:
            return local3_2_md90119c3784dfe72 ? 0.9F : 1.0F;
         case NORTH:
         case SOUTH:
            return 0.8F;
         case WEST:
         case EAST:
            return 0.6F;
         default:
            return 1.0F;
      }
   }

   private void tickPassenger(Entity arg0_m177d73e6595293e7, Entity arg1_m177d73e6595293e7) {
      if (!arg1_m177d73e6595293e7.isRemoved() && arg1_m177d73e6595293e7.getVehicle() == arg0_m177d73e6595293e7) {
         if (arg1_m177d73e6595293e7 instanceof Player || this.tickingEntities.contains(arg1_m177d73e6595293e7)) {
            arg1_m177d73e6595293e7.setOldPosAndRot();
            arg1_m177d73e6595293e7.tickCount++;
            arg1_m177d73e6595293e7.rideTick();

            for (Entity local4_5_m177d73e6595293e7 : arg1_m177d73e6595293e7.getPassengers()) {
               this.tickPassenger(arg1_m177d73e6595293e7, local4_5_m177d73e6595293e7);
            }
         }
      } else {
         arg1_m177d73e6595293e7.stopRiding();
      }
   }

   public void unload(LevelChunk arg0_m77c406b6a79f722d) {
      arg0_m77c406b6a79f722d.clearAllBlockEntities();
      this.chunkSource.getLightEngine().setLightEnabled(arg0_m77c406b6a79f722d.getPos(), false);
      this.entityStorage.stopTicking(arg0_m77c406b6a79f722d.getPos());
      sg.WorldGeometryChangeHooks.notifyChunkChanged(this, arg0_m77c406b6a79f722d.getPos().x, arg0_m77c406b6a79f722d.getPos().z);
   }

   public void clearTintCaches() {
      this.tintCaches.forEach((arg0_m1ff64c6a27ddff91, arg1_m1ff64c6a27ddff91) -> arg1_m1ff64c6a27ddff91.invalidateAll());
   }

   public void syncBlockState(BlockPos arg0_mb714a9c42d488f97, BlockState arg1_mb714a9c42d488f97, Vec3 arg2_mb714a9c42d488f97) {
      BlockState local4_1_mb714a9c42d488f97 = this.getBlockState(arg0_mb714a9c42d488f97);
      if (local4_1_mb714a9c42d488f97 != arg1_mb714a9c42d488f97) {
         this.setBlock(arg0_mb714a9c42d488f97, arg1_mb714a9c42d488f97, 19);
         Player local5_2_mb714a9c42d488f97 = this.minecraft.player;
         if (this == local5_2_mb714a9c42d488f97.level() && local5_2_mb714a9c42d488f97.isColliding(arg0_mb714a9c42d488f97, arg1_mb714a9c42d488f97)) {
            local5_2_mb714a9c42d488f97.absMoveTo(arg2_mb714a9c42d488f97.x, arg2_mb714a9c42d488f97.y, arg2_mb714a9c42d488f97.z);
         }
      }
   }

   public void onSectionBecomingNonEmpty(long arg0_m8a2c07a724f50090) {
      if (!BotSessionManager.getInstance().isContextSwapped()) {
         this.levelRenderer.onSectionBecomingNonEmpty(arg0_m8a2c07a724f50090);
      }
   }

   public void setDefaultSpawnPos(BlockPos arg0_mf6ea4591812584a2, float arg1_mf6ea4591812584a2) {
      this.levelData.setSpawn(arg0_mf6ea4591812584a2, arg1_mf6ea4591812584a2);
   }

   protected void addMapData(Map<MapId, MapItemSavedData> arg0_m76f04e6cac09bed5) {
      this.mapData.putAll(arg0_m76f04e6cac09bed5);
   }

   public void tickNonPassenger(Entity arg0_m9f6fa9ce7aa273a3) {
      arg0_m9f6fa9ce7aa273a3.setOldPosAndRot();
      arg0_m9f6fa9ce7aa273a3.tickCount++;
      Profiler.get().push(() -> BuiltInRegistries.ENTITY_TYPE.getKey(arg0_m9f6fa9ce7aa273a3.getType()).toString());
      arg0_m9f6fa9ce7aa273a3.tick();
      Profiler.get().pop();

      for (Entity local3_2_m9f6fa9ce7aa273a3 : arg0_m9f6fa9ce7aa273a3.getPassengers()) {
         this.tickPassenger(arg0_m9f6fa9ce7aa273a3, local3_2_m9f6fa9ce7aa273a3);
      }
   }

   @Override
   public void addParticle(
      ParticleOptions arg0_mf0e9c28d02627f90,
      double arg1_mf0e9c28d02627f90,
      double arg2_mf0e9c28d02627f90,
      double arg3_mf0e9c28d02627f90,
      double arg4_mf0e9c28d02627f90,
      double arg5_mf0e9c28d02627f90,
      double arg6_mf0e9c28d02627f90
   ) {
      if (!this.britvaSkipRender()) {
         this.levelRenderer
            .addParticle(
               arg0_mf0e9c28d02627f90,
               arg0_mf0e9c28d02627f90.getType().getOverrideLimiter(),
               arg1_mf0e9c28d02627f90,
               arg2_mf0e9c28d02627f90,
               arg3_mf0e9c28d02627f90,
               arg4_mf0e9c28d02627f90,
               arg5_mf0e9c28d02627f90,
               arg6_mf0e9c28d02627f90
            );
      }
   }

   private void tickTime() {
      this.clientLevelData.setGameTime(this.clientLevelData.getGameTime() + 1L);
      if (this.tickDayTime) {
         this.clientLevelData.setDayTime(this.clientLevelData.getDayTime() + 1L);
      }
   }

   public int getServerSimulationDistance() {
      return this.serverSimulationDistance;
   }

   @Override
   public void setSkyFlashTime(int arg0_m7ce0737f8ab27dc4) {
      this.skyFlashTime = arg0_m7ce0737f8ab27dc4;
   }

   @Override
   public Holder<Biome> getUncachedNoiseBiome(int arg0_m0e03cb04e631aca1, int arg1_m0e03cb04e631aca1, int arg2_m0e03cb04e631aca1) {
      return this.registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(Biomes.PLAINS);
   }

   @Override
   public void addAlwaysVisibleParticle(
      ParticleOptions arg0_mb0c0639da0f88915,
      double arg1_mb0c0639da0f88915,
      double arg2_mb0c0639da0f88915,
      double arg3_mb0c0639da0f88915,
      double arg4_mb0c0639da0f88915,
      double arg5_mb0c0639da0f88915,
      double arg6_mb0c0639da0f88915
   ) {
      if (!this.britvaSkipRender()) {
         this.levelRenderer
            .addParticle(
               arg0_mb0c0639da0f88915,
               false,
               true,
               arg1_mb0c0639da0f88915,
               arg2_mb0c0639da0f88915,
               arg3_mb0c0639da0f88915,
               arg4_mb0c0639da0f88915,
               arg5_mb0c0639da0f88915,
               arg6_mb0c0639da0f88915
            );
      }
   }

   public float getSkyDarken(float arg0_mfd412cd2d1cf8da1) {
      float local2_1_mfd412cd2d1cf8da1 = this.getTimeOfDay(arg0_mfd412cd2d1cf8da1);
      float local3_2_mfd412cd2d1cf8da1 = 1.0F - (Mth.cos(local2_1_mfd412cd2d1cf8da1 * (float) (Math.PI * 2)) * 2.0F + 0.2F);
      local3_2_mfd412cd2d1cf8da1 = Mth.clamp(local3_2_mfd412cd2d1cf8da1, 0.0F, 1.0F);
      local3_2_mfd412cd2d1cf8da1 = 1.0F - local3_2_mfd412cd2d1cf8da1;
      local3_2_mfd412cd2d1cf8da1 *= 1.0F - this.getRainLevel(arg0_mfd412cd2d1cf8da1) * 5.0F / 16.0F;
      local3_2_mfd412cd2d1cf8da1 *= 1.0F - this.getThunderLevel(arg0_mfd412cd2d1cf8da1) * 5.0F / 16.0F;
      return local3_2_mfd412cd2d1cf8da1 * 0.8F + 0.2F;
   }

   public void setServerVerifiedBlockState(BlockPos arg0_mb9f63d690c147475, BlockState arg1_mb9f63d690c147475, int arg2_mb9f63d690c147475) {
      if (!this.blockStatePredictionHandler.updateKnownServerState(arg0_mb9f63d690c147475, arg1_mb9f63d690c147475)) {
         super.setBlock(arg0_mb9f63d690c147475, arg1_mb9f63d690c147475, arg2_mb9f63d690c147475, 512);
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class ClientLevelData implements WritableLevelData {
      private final boolean hardcore;
      private final boolean isFlat;
      private BlockPos spawnPos;
      private float spawnAngle;
      private long gameTime;
      private long dayTime;
      private boolean raining;
      private Difficulty difficulty;
      private boolean difficultyLocked;

      @Override
      public boolean isRaining() {
         return this.raining;
      }

      @Override
      public float getSpawnAngle() {
         return this.spawnAngle;
      }

      public float getClearColorScale() {
         return this.isFlat ? 1.0F : 0.03125F;
      }

      @Override
      public boolean isDifficultyLocked() {
         return this.difficultyLocked;
      }

      @Override
      public long getGameTime() {
         return this.gameTime;
      }

      public void setGameTime(long arg0_m14e3d31cc6c7f76f) {
         this.gameTime = arg0_m14e3d31cc6c7f76f;
      }

      @Override
      public Difficulty getDifficulty() {
         return this.difficulty;
      }

      public void setDayTime(long arg0_m893817c61aef1290) {
         this.dayTime = arg0_m893817c61aef1290;
      }

      @Override
      public long getDayTime() {
         return this.dayTime;
      }

      public double getHorizonHeight(LevelHeightAccessor arg0_m9bd1eb79463b8736) {
         return this.isFlat ? arg0_m9bd1eb79463b8736.getMinY() : 63.0;
      }

      @Override
      public void fillCrashReportCategory(CrashReportCategory arg0_m2d7ae65dd5514687, LevelHeightAccessor arg1_m2d7ae65dd5514687) {
         WritableLevelData.super.fillCrashReportCategory(arg0_m2d7ae65dd5514687, arg1_m2d7ae65dd5514687);
      }

      public ClientLevelData(Difficulty arg0_m603c5a96953bc31d, boolean arg1_m603c5a96953bc31d, boolean arg2_m603c5a96953bc31d) {
         this.difficulty = arg0_m603c5a96953bc31d;
         this.hardcore = arg1_m603c5a96953bc31d;
         this.isFlat = arg2_m603c5a96953bc31d;
      }

      @Override
      public void setSpawn(BlockPos arg0_m6926198e7990863a, float arg1_m6926198e7990863a) {
         this.spawnPos = arg0_m6926198e7990863a.immutable();
         this.spawnAngle = arg1_m6926198e7990863a;
      }

      @Override
      public boolean isHardcore() {
         return this.hardcore;
      }

      public void setDifficulty(Difficulty arg0_mb8c3f6c1646179db) {
         this.difficulty = arg0_mb8c3f6c1646179db;
      }

      @Override
      public void setRaining(boolean arg0_ma4808412ecdd7305) {
         this.raining = arg0_ma4808412ecdd7305;
      }

      public void setDifficultyLocked(boolean arg0_m017266e115048f98) {
         this.difficultyLocked = arg0_m017266e115048f98;
      }

      @Override
      public boolean isThundering() {
         return false;
      }

      @Override
      public BlockPos getSpawnPos() {
         return this.spawnPos;
      }
   }

   @OnlyIn(Dist.CLIENT)
   final class EntityCallbacks implements LevelCallback<Entity> {
      public void onTickingEnd(Entity var1) {
         ClientLevel.this.tickingEntities.remove(var1);
      }

      public void onTickingStart(Entity var1) {
         ClientLevel.this.tickingEntities.add(var1);
      }

      public void onDestroyed(Entity var1) {
      }

      public void onSectionChange(Entity var1) {
      }

      public void onTrackingEnd(Entity var1) {
         var1.unRide();
         Objects.requireNonNull(var1);
         switch (var1) {
            case AbstractClientPlayer var4:
               ClientLevel.this.players.remove(var4);
               break;
            case EnderDragon var5:
               ClientLevel.this.dragonParts.removeAll(Arrays.asList(var5.getSubEntities()));
               break;
            default:
         }
      }

      public void onCreated(Entity var1) {
      }

      public void onTrackingStart(Entity var1) {
         Objects.requireNonNull(var1);
         switch (var1) {
            case AbstractClientPlayer var4:
               ClientLevel.this.players.add(var4);
               break;
            case EnderDragon var5:
               ClientLevel.this.dragonParts.addAll(Arrays.asList(var5.getSubEntities()));
               break;
            default:
         }
      }
   }
}
