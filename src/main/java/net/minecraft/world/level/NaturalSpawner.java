package net.minecraft.world.level;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.structures.NetherFortressStructure;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import net.minecraft.util.VisibleForDebug;

public final class NaturalSpawner {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int MIN_SPAWN_DISTANCE = 24;
   public static final int SPAWN_DISTANCE_CHUNK = 8;
   public static final int SPAWN_DISTANCE_BLOCK = 128;
   static final int MAGIC_NUMBER = (int)Math.pow(17.0, 2.0);
   private static final MobCategory[] SPAWNING_CATEGORIES = Stream.of(MobCategory.values())
      .filter(arg0_m24b4af15e7ecad4e -> arg0_m24b4af15e7ecad4e != MobCategory.MISC)
      .toArray(MobCategory[]::new);

   private static WeightedRandomList<MobSpawnSettings.SpawnerData> mobsAt(
      ServerLevel arg0_m63a438f0c1fa799b,
      StructureManager arg1_m63a438f0c1fa799b,
      ChunkGenerator arg2_m63a438f0c1fa799b,
      MobCategory arg3_m63a438f0c1fa799b,
      BlockPos arg4_m63a438f0c1fa799b,
      @Nullable Holder<Biome> arg5_m63a438f0c1fa799b
   ) {
      return isInNetherFortressBounds(arg4_m63a438f0c1fa799b, arg0_m63a438f0c1fa799b, arg3_m63a438f0c1fa799b, arg1_m63a438f0c1fa799b)
         ? NetherFortressStructure.FORTRESS_ENEMIES
         : arg2_m63a438f0c1fa799b.getMobsAt(
            arg5_m63a438f0c1fa799b != null ? arg5_m63a438f0c1fa799b : arg0_m63a438f0c1fa799b.getBiome(arg4_m63a438f0c1fa799b),
            arg1_m63a438f0c1fa799b,
            arg3_m63a438f0c1fa799b,
            arg4_m63a438f0c1fa799b
         );
   }

   private static boolean isValidSpawnPostitionForType(
      ServerLevel arg0_m4eed786feff4b62f,
      MobCategory arg1_m4eed786feff4b62f,
      StructureManager arg2_m4eed786feff4b62f,
      ChunkGenerator arg3_m4eed786feff4b62f,
      MobSpawnSettings.SpawnerData arg4_m4eed786feff4b62f,
      BlockPos.MutableBlockPos arg5_m4eed786feff4b62f,
      double arg6_m4eed786feff4b62f
   ) {
      EntityType<?> local8_1_m4eed786feff4b62f = arg4_m4eed786feff4b62f.type;
      if (local8_1_m4eed786feff4b62f.getCategory() == MobCategory.MISC) {
         return false;
      } else if (!local8_1_m4eed786feff4b62f.canSpawnFarFromPlayer()
         && arg6_m4eed786feff4b62f
            > local8_1_m4eed786feff4b62f.getCategory().getDespawnDistance() * local8_1_m4eed786feff4b62f.getCategory().getDespawnDistance()) {
         return false;
      } else if (!local8_1_m4eed786feff4b62f.canSummon()
         || !canSpawnMobAt(
            arg0_m4eed786feff4b62f, arg2_m4eed786feff4b62f, arg3_m4eed786feff4b62f, arg1_m4eed786feff4b62f, arg4_m4eed786feff4b62f, arg5_m4eed786feff4b62f
         )) {
         return false;
      } else if (!SpawnPlacements.isSpawnPositionOk(local8_1_m4eed786feff4b62f, arg0_m4eed786feff4b62f, arg5_m4eed786feff4b62f)) {
         return false;
      } else {
         return !SpawnPlacements.checkSpawnRules(
               local8_1_m4eed786feff4b62f, arg0_m4eed786feff4b62f, EntitySpawnReason.NATURAL, arg5_m4eed786feff4b62f, arg0_m4eed786feff4b62f.random
            )
            ? false
            : arg0_m4eed786feff4b62f.noCollision(
               local8_1_m4eed786feff4b62f.getSpawnAABB(arg5_m4eed786feff4b62f.getX() + 0.5, arg5_m4eed786feff4b62f.getY(), arg5_m4eed786feff4b62f.getZ() + 0.5)
            );
      }
   }

   private static Optional<MobSpawnSettings.SpawnerData> getRandomSpawnMobAt(
      ServerLevel arg0_m5be59bbeb556b9d2,
      StructureManager arg1_m5be59bbeb556b9d2,
      ChunkGenerator arg2_m5be59bbeb556b9d2,
      MobCategory arg3_m5be59bbeb556b9d2,
      RandomSource arg4_m5be59bbeb556b9d2,
      BlockPos arg5_m5be59bbeb556b9d2
   ) {
      Holder<Biome> local6_1_m5be59bbeb556b9d2 = arg0_m5be59bbeb556b9d2.getBiome(arg5_m5be59bbeb556b9d2);
      return arg3_m5be59bbeb556b9d2 == MobCategory.WATER_AMBIENT
            && local6_1_m5be59bbeb556b9d2.is(BiomeTags.REDUCED_WATER_AMBIENT_SPAWNS)
            && arg4_m5be59bbeb556b9d2.nextFloat() < 0.98F
         ? Optional.empty()
         : mobsAt(
               arg0_m5be59bbeb556b9d2,
               arg1_m5be59bbeb556b9d2,
               arg2_m5be59bbeb556b9d2,
               arg3_m5be59bbeb556b9d2,
               arg5_m5be59bbeb556b9d2,
               local6_1_m5be59bbeb556b9d2
            )
            .getRandom(arg4_m5be59bbeb556b9d2);
   }

   private static boolean isRightDistanceToPlayerAndSpawnPoint(
      ServerLevel arg0_mee9e443b6f1a861f, ChunkAccess arg1_mee9e443b6f1a861f, BlockPos.MutableBlockPos arg2_mee9e443b6f1a861f, double arg3_mee9e443b6f1a861f
   ) {
      if (arg3_mee9e443b6f1a861f <= 576.0) {
         return false;
      } else {
         return arg0_mee9e443b6f1a861f.getSharedSpawnPos()
               .closerToCenterThan(new Vec3(arg2_mee9e443b6f1a861f.getX() + 0.5, arg2_mee9e443b6f1a861f.getY(), arg2_mee9e443b6f1a861f.getZ() + 0.5), 24.0)
            ? false
            : Objects.equals(new ChunkPos(arg2_mee9e443b6f1a861f), arg1_mee9e443b6f1a861f.getPos())
               || arg0_mee9e443b6f1a861f.isNaturalSpawningAllowed(arg2_mee9e443b6f1a861f);
      }
   }

   @net.minecraft.util.VisibleForDebug
   public static void spawnCategoryForPosition(MobCategory arg0_m18654ffa8e9e32eb, ServerLevel arg1_m18654ffa8e9e32eb, BlockPos arg2_m18654ffa8e9e32eb) {
      spawnCategoryForPosition(
         arg0_m18654ffa8e9e32eb,
         arg1_m18654ffa8e9e32eb,
         arg1_m18654ffa8e9e32eb.getChunk(arg2_m18654ffa8e9e32eb),
         arg2_m18654ffa8e9e32eb,
         (arg0_mfb1858790f826bb3, arg1_mfb1858790f826bb3, arg2_mfb1858790f826bb3) -> true,
         (arg0_mf36c2b8e00ddb144, arg1_mf36c2b8e00ddb144) -> {}
      );
   }

   public static void spawnCategoryForChunk(
      MobCategory arg0_ma26890f025fb08ae,
      ServerLevel arg1_ma26890f025fb08ae,
      LevelChunk arg2_ma26890f025fb08ae,
      NaturalSpawner.SpawnPredicate arg3_ma26890f025fb08ae,
      NaturalSpawner.AfterSpawnCallback arg4_ma26890f025fb08ae
   ) {
      BlockPos local5_1_ma26890f025fb08ae = getRandomPosWithin(arg1_ma26890f025fb08ae, arg2_ma26890f025fb08ae);
      if (local5_1_ma26890f025fb08ae.getY() >= arg1_ma26890f025fb08ae.getMinY() + 1) {
         spawnCategoryForPosition(
            arg0_ma26890f025fb08ae, arg1_ma26890f025fb08ae, arg2_ma26890f025fb08ae, local5_1_ma26890f025fb08ae, arg3_ma26890f025fb08ae, arg4_ma26890f025fb08ae
         );
      }
   }

   private static boolean canSpawnMobAt(
      ServerLevel arg0_m263c2828fc3c0750,
      StructureManager arg1_m263c2828fc3c0750,
      ChunkGenerator arg2_m263c2828fc3c0750,
      MobCategory arg3_m263c2828fc3c0750,
      MobSpawnSettings.SpawnerData arg4_m263c2828fc3c0750,
      BlockPos arg5_m263c2828fc3c0750
   ) {
      return mobsAt(arg0_m263c2828fc3c0750, arg1_m263c2828fc3c0750, arg2_m263c2828fc3c0750, arg3_m263c2828fc3c0750, arg5_m263c2828fc3c0750, null)
         .unwrap()
         .contains(arg4_m263c2828fc3c0750);
   }

   private static BlockPos getRandomPosWithin(Level arg0_ma4ddc245f787e1f7, LevelChunk arg1_ma4ddc245f787e1f7) {
      ChunkPos local2_1_ma4ddc245f787e1f7 = arg1_ma4ddc245f787e1f7.getPos();
      int local3_2_ma4ddc245f787e1f7 = local2_1_ma4ddc245f787e1f7.getMinBlockX() + arg0_ma4ddc245f787e1f7.random.nextInt(16);
      int local4_3_ma4ddc245f787e1f7 = local2_1_ma4ddc245f787e1f7.getMinBlockZ() + arg0_ma4ddc245f787e1f7.random.nextInt(16);
      int local5_4_ma4ddc245f787e1f7 = arg1_ma4ddc245f787e1f7.getHeight(Heightmap.Types.WORLD_SURFACE, local3_2_ma4ddc245f787e1f7, local4_3_ma4ddc245f787e1f7)
         + 1;
      int local6_5_ma4ddc245f787e1f7 = Mth.randomBetweenInclusive(arg0_ma4ddc245f787e1f7.random, arg0_ma4ddc245f787e1f7.getMinY(), local5_4_ma4ddc245f787e1f7);
      return new BlockPos(local3_2_ma4ddc245f787e1f7, local6_5_ma4ddc245f787e1f7, local4_3_ma4ddc245f787e1f7);
   }

   public static boolean isInNetherFortressBounds(
      BlockPos arg0_m63c3647ccb3fb461, ServerLevel arg1_m63c3647ccb3fb461, MobCategory arg2_m63c3647ccb3fb461, StructureManager arg3_m63c3647ccb3fb461
   ) {
      if (arg2_m63c3647ccb3fb461 == MobCategory.MONSTER && arg1_m63c3647ccb3fb461.getBlockState(arg0_m63c3647ccb3fb461.below()).is(Blocks.NETHER_BRICKS)) {
         Structure local4_1_m63c3647ccb3fb461 = arg3_m63c3647ccb3fb461.registryAccess()
            .lookupOrThrow(Registries.STRUCTURE)
            .getValue(BuiltinStructures.FORTRESS);
         return local4_1_m63c3647ccb3fb461 == null
            ? false
            : arg3_m63c3647ccb3fb461.getStructureAt(arg0_m63c3647ccb3fb461, local4_1_m63c3647ccb3fb461).isValid();
      } else {
         return false;
      }
   }

   @Nullable
   private static Mob getMobForSpawn(ServerLevel arg0_m0aaa0e06e47ca868, EntityType<?> arg1_m0aaa0e06e47ca868) {
      try {
         Entity local2_1_m0aaa0e06e47ca868 = arg1_m0aaa0e06e47ca868.create(arg0_m0aaa0e06e47ca868, EntitySpawnReason.NATURAL);
         if (local2_1_m0aaa0e06e47ca868 instanceof Mob) {
            return (Mob)local2_1_m0aaa0e06e47ca868;
         }

         LOGGER.warn("Can't spawn entity of type: {}", BuiltInRegistries.ENTITY_TYPE.getKey(arg1_m0aaa0e06e47ca868));
      } catch (Exception local2_6_m0aaa0e06e47ca868) {
         LOGGER.warn("Failed to create mob", local2_6_m0aaa0e06e47ca868);
      }

      return null;
   }

   private static BlockPos getTopNonCollidingPos(
      LevelReader arg0_md95252a64974b4f0, EntityType<?> arg1_md95252a64974b4f0, int arg2_md95252a64974b4f0, int arg3_md95252a64974b4f0
   ) {
      int local4_1_md95252a64974b4f0 = arg0_md95252a64974b4f0.getHeight(
         SpawnPlacements.getHeightmapType(arg1_md95252a64974b4f0), arg2_md95252a64974b4f0, arg3_md95252a64974b4f0
      );
      BlockPos.MutableBlockPos local5_2_md95252a64974b4f0 = new BlockPos.MutableBlockPos(
         arg2_md95252a64974b4f0, local4_1_md95252a64974b4f0, arg3_md95252a64974b4f0
      );
      if (arg0_md95252a64974b4f0.dimensionType().hasCeiling()) {
         do {
            local5_2_md95252a64974b4f0.move(Direction.DOWN);
         } while (!arg0_md95252a64974b4f0.getBlockState(local5_2_md95252a64974b4f0).isAir());

         do {
            local5_2_md95252a64974b4f0.move(Direction.DOWN);
         } while (
            arg0_md95252a64974b4f0.getBlockState(local5_2_md95252a64974b4f0).isAir() && local5_2_md95252a64974b4f0.getY() > arg0_md95252a64974b4f0.getMinY()
         );
      }

      return SpawnPlacements.getPlacementType(arg1_md95252a64974b4f0).adjustSpawnPosition(arg0_md95252a64974b4f0, local5_2_md95252a64974b4f0.immutable());
   }

   public static NaturalSpawner.SpawnState createState(
      int arg0_m26e660135c6f7e41,
      Iterable<Entity> arg1_m26e660135c6f7e41,
      NaturalSpawner.ChunkGetter arg2_m26e660135c6f7e41,
      LocalMobCapCalculator arg3_m26e660135c6f7e41
   ) {
      PotentialCalculator local4_1_m26e660135c6f7e41 = new PotentialCalculator();
      Object2IntOpenHashMap<MobCategory> local5_2_m26e660135c6f7e41 = new Object2IntOpenHashMap<>();

      for (Entity local7_4_m26e660135c6f7e41 : arg1_m26e660135c6f7e41) {
         if (!(
            local7_4_m26e660135c6f7e41 instanceof Mob local8_5_m26e660135c6f7e41
               && (local8_5_m26e660135c6f7e41.isPersistenceRequired() || local8_5_m26e660135c6f7e41.requiresCustomPersistence())
         )) {
            MobCategory local8_7_m26e660135c6f7e41 = local7_4_m26e660135c6f7e41.getType().getCategory();
            if (local8_7_m26e660135c6f7e41 != MobCategory.MISC) {
               BlockPos local9_8_m26e660135c6f7e41 = local7_4_m26e660135c6f7e41.blockPosition();
               arg2_m26e660135c6f7e41.query(
                  ChunkPos.asLong(local9_8_m26e660135c6f7e41),
                  arg6_meaa813f0d04a2116 -> {
                     MobSpawnSettings.MobSpawnCost local7_1_meaa813f0d04a2116 = getRoughBiome(local9_8_m26e660135c6f7e41, arg6_meaa813f0d04a2116)
                        .getMobSettings()
                        .getMobSpawnCost(local7_4_m26e660135c6f7e41.getType());
                     if (local7_1_meaa813f0d04a2116 != null) {
                        local4_1_m26e660135c6f7e41.addCharge(local7_4_m26e660135c6f7e41.blockPosition(), local7_1_meaa813f0d04a2116.charge());
                     }

                     if (local7_4_m26e660135c6f7e41 instanceof Mob) {
                        arg3_m26e660135c6f7e41.addMob(arg6_meaa813f0d04a2116.getPos(), local8_7_m26e660135c6f7e41);
                     }

                     local5_2_m26e660135c6f7e41.addTo(local8_7_m26e660135c6f7e41, 1);
                  }
               );
            }
         }
      }

      return new NaturalSpawner.SpawnState(arg0_m26e660135c6f7e41, local5_2_m26e660135c6f7e41, local4_1_m26e660135c6f7e41, arg3_m26e660135c6f7e41);
   }

   public static void spawnForChunk(
      ServerLevel arg0_m4cedd8bff1304ff7,
      LevelChunk arg1_m4cedd8bff1304ff7,
      NaturalSpawner.SpawnState arg2_m4cedd8bff1304ff7,
      List<MobCategory> arg3_m4cedd8bff1304ff7
   ) {
      ProfilerFiller local4_1_m4cedd8bff1304ff7 = Profiler.get();
      local4_1_m4cedd8bff1304ff7.push("spawner");

      for (MobCategory local6_3_m4cedd8bff1304ff7 : arg3_m4cedd8bff1304ff7) {
         if (arg2_m4cedd8bff1304ff7.canSpawnForCategoryLocal(local6_3_m4cedd8bff1304ff7, arg1_m4cedd8bff1304ff7.getPos())) {
            spawnCategoryForChunk(
               local6_3_m4cedd8bff1304ff7, arg0_m4cedd8bff1304ff7, arg1_m4cedd8bff1304ff7, arg2_m4cedd8bff1304ff7::canSpawn, arg2_m4cedd8bff1304ff7::afterSpawn
            );
         }
      }

      local4_1_m4cedd8bff1304ff7.pop();
   }

   private static boolean isValidPositionForMob(ServerLevel arg0_m55cd53a55e1671e0, Mob arg1_m55cd53a55e1671e0, double arg2_m55cd53a55e1671e0) {
      return arg2_m55cd53a55e1671e0
               > arg1_m55cd53a55e1671e0.getType().getCategory().getDespawnDistance() * arg1_m55cd53a55e1671e0.getType().getCategory().getDespawnDistance()
            && arg1_m55cd53a55e1671e0.removeWhenFarAway(arg2_m55cd53a55e1671e0)
         ? false
         : arg1_m55cd53a55e1671e0.checkSpawnRules(arg0_m55cd53a55e1671e0, EntitySpawnReason.NATURAL)
            && arg1_m55cd53a55e1671e0.checkSpawnObstruction(arg0_m55cd53a55e1671e0);
   }

   private NaturalSpawner() {
   }

   public static void spawnCategoryForPosition(
      MobCategory arg0_m531b5e46618cf961,
      ServerLevel arg1_m531b5e46618cf961,
      ChunkAccess arg2_m531b5e46618cf961,
      BlockPos arg3_m531b5e46618cf961,
      NaturalSpawner.SpawnPredicate arg4_m531b5e46618cf961,
      NaturalSpawner.AfterSpawnCallback arg5_m531b5e46618cf961
   ) {
      StructureManager local6_1_m531b5e46618cf961 = arg1_m531b5e46618cf961.structureManager();
      ChunkGenerator local7_2_m531b5e46618cf961 = arg1_m531b5e46618cf961.getChunkSource().getGenerator();
      int local8_3_m531b5e46618cf961 = arg3_m531b5e46618cf961.getY();
      BlockState local9_4_m531b5e46618cf961 = arg2_m531b5e46618cf961.getBlockState(arg3_m531b5e46618cf961);
      if (!local9_4_m531b5e46618cf961.isRedstoneConductor(arg2_m531b5e46618cf961, arg3_m531b5e46618cf961)) {
         BlockPos.MutableBlockPos local10_5_m531b5e46618cf961 = new BlockPos.MutableBlockPos();
         int local11_6_m531b5e46618cf961 = 0;

         for (int local12_7_m531b5e46618cf961 = 0; local12_7_m531b5e46618cf961 < 3; local12_7_m531b5e46618cf961++) {
            int local13_8_m531b5e46618cf961 = arg3_m531b5e46618cf961.getX();
            int local14_9_m531b5e46618cf961 = arg3_m531b5e46618cf961.getZ();
            int local15_10_m531b5e46618cf961 = 6;
            MobSpawnSettings.SpawnerData local16_11_m531b5e46618cf961 = null;
            SpawnGroupData local17_12_m531b5e46618cf961 = null;
            int local18_13_m531b5e46618cf961 = Mth.ceil(arg1_m531b5e46618cf961.random.nextFloat() * 4.0F);
            int local19_14_m531b5e46618cf961 = 0;

            for (int local20_15_m531b5e46618cf961 = 0; local20_15_m531b5e46618cf961 < local18_13_m531b5e46618cf961; local20_15_m531b5e46618cf961++) {
               local13_8_m531b5e46618cf961 += arg1_m531b5e46618cf961.random.nextInt(6) - arg1_m531b5e46618cf961.random.nextInt(6);
               local14_9_m531b5e46618cf961 += arg1_m531b5e46618cf961.random.nextInt(6) - arg1_m531b5e46618cf961.random.nextInt(6);
               local10_5_m531b5e46618cf961.set(local13_8_m531b5e46618cf961, local8_3_m531b5e46618cf961, local14_9_m531b5e46618cf961);
               double local21_16_m531b5e46618cf961 = local13_8_m531b5e46618cf961 + 0.5;
               double local23_17_m531b5e46618cf961 = local14_9_m531b5e46618cf961 + 0.5;
               Player local25_18_m531b5e46618cf961 = arg1_m531b5e46618cf961.getNearestPlayer(
                  local21_16_m531b5e46618cf961, local8_3_m531b5e46618cf961, local23_17_m531b5e46618cf961, -1.0, false
               );
               if (local25_18_m531b5e46618cf961 != null) {
                  double local26_19_m531b5e46618cf961 = local25_18_m531b5e46618cf961.distanceToSqr(
                     local21_16_m531b5e46618cf961, local8_3_m531b5e46618cf961, local23_17_m531b5e46618cf961
                  );
                  if (isRightDistanceToPlayerAndSpawnPoint(
                     arg1_m531b5e46618cf961, arg2_m531b5e46618cf961, local10_5_m531b5e46618cf961, local26_19_m531b5e46618cf961
                  )) {
                     if (local16_11_m531b5e46618cf961 == null) {
                        Optional<MobSpawnSettings.SpawnerData> local28_20_m531b5e46618cf961 = getRandomSpawnMobAt(
                           arg1_m531b5e46618cf961,
                           local6_1_m531b5e46618cf961,
                           local7_2_m531b5e46618cf961,
                           arg0_m531b5e46618cf961,
                           arg1_m531b5e46618cf961.random,
                           local10_5_m531b5e46618cf961
                        );
                        if (local28_20_m531b5e46618cf961.isEmpty()) {
                           break;
                        }

                        local16_11_m531b5e46618cf961 = local28_20_m531b5e46618cf961.get();
                        local18_13_m531b5e46618cf961 = local16_11_m531b5e46618cf961.minCount
                           + arg1_m531b5e46618cf961.random.nextInt(1 + local16_11_m531b5e46618cf961.maxCount - local16_11_m531b5e46618cf961.minCount);
                     }

                     if (isValidSpawnPostitionForType(
                           arg1_m531b5e46618cf961,
                           arg0_m531b5e46618cf961,
                           local6_1_m531b5e46618cf961,
                           local7_2_m531b5e46618cf961,
                           local16_11_m531b5e46618cf961,
                           local10_5_m531b5e46618cf961,
                           local26_19_m531b5e46618cf961
                        )
                        && arg4_m531b5e46618cf961.test(local16_11_m531b5e46618cf961.type, local10_5_m531b5e46618cf961, arg2_m531b5e46618cf961)) {
                        Mob local28_23_m531b5e46618cf961 = getMobForSpawn(arg1_m531b5e46618cf961, local16_11_m531b5e46618cf961.type);
                        if (local28_23_m531b5e46618cf961 == null) {
                           return;
                        }

                        local28_23_m531b5e46618cf961.moveTo(
                           local21_16_m531b5e46618cf961,
                           local8_3_m531b5e46618cf961,
                           local23_17_m531b5e46618cf961,
                           arg1_m531b5e46618cf961.random.nextFloat() * 360.0F,
                           0.0F
                        );
                        if (isValidPositionForMob(arg1_m531b5e46618cf961, local28_23_m531b5e46618cf961, local26_19_m531b5e46618cf961)) {
                           local17_12_m531b5e46618cf961 = local28_23_m531b5e46618cf961.finalizeSpawn(
                              arg1_m531b5e46618cf961,
                              arg1_m531b5e46618cf961.getCurrentDifficultyAt(local28_23_m531b5e46618cf961.blockPosition()),
                              EntitySpawnReason.NATURAL,
                              local17_12_m531b5e46618cf961
                           );
                           local11_6_m531b5e46618cf961++;
                           local19_14_m531b5e46618cf961++;
                           arg1_m531b5e46618cf961.addFreshEntityWithPassengers(local28_23_m531b5e46618cf961);
                           arg5_m531b5e46618cf961.run(local28_23_m531b5e46618cf961, arg2_m531b5e46618cf961);
                           if (local11_6_m531b5e46618cf961 >= local28_23_m531b5e46618cf961.getMaxSpawnClusterSize()) {
                              return;
                           }

                           if (local28_23_m531b5e46618cf961.isMaxGroupSizeReached(local19_14_m531b5e46618cf961)) {
                              break;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static boolean isValidEmptySpawnBlock(
      BlockGetter arg0_mfd16778cbd4be254,
      BlockPos arg1_mfd16778cbd4be254,
      BlockState arg2_mfd16778cbd4be254,
      FluidState arg3_mfd16778cbd4be254,
      EntityType<?> arg4_mfd16778cbd4be254
   ) {
      if (arg2_mfd16778cbd4be254.isCollisionShapeFullBlock(arg0_mfd16778cbd4be254, arg1_mfd16778cbd4be254)) {
         return false;
      } else if (arg2_mfd16778cbd4be254.isSignalSource()) {
         return false;
      } else if (!arg3_mfd16778cbd4be254.isEmpty()) {
         return false;
      } else {
         return arg2_mfd16778cbd4be254.is(BlockTags.PREVENT_MOB_SPAWNING_INSIDE) ? false : !arg4_mfd16778cbd4be254.isBlockDangerous(arg2_mfd16778cbd4be254);
      }
   }

   public static List<MobCategory> getFilteredSpawningCategories(
      NaturalSpawner.SpawnState arg0_ma7c411875b28efde, boolean arg1_ma7c411875b28efde, boolean arg2_ma7c411875b28efde, boolean arg3_ma7c411875b28efde
   ) {
      List<MobCategory> local4_1_ma7c411875b28efde = new ArrayList<>(SPAWNING_CATEGORIES.length);

      for (MobCategory local8_3_ma7c411875b28efde : SPAWNING_CATEGORIES) {
         if ((arg1_ma7c411875b28efde || !local8_3_ma7c411875b28efde.isFriendly())
            && (arg2_ma7c411875b28efde || local8_3_ma7c411875b28efde.isFriendly())
            && (arg3_ma7c411875b28efde || !local8_3_ma7c411875b28efde.isPersistent())
            && arg0_ma7c411875b28efde.canSpawnForCategoryGlobal(local8_3_ma7c411875b28efde)) {
            local4_1_ma7c411875b28efde.add(local8_3_ma7c411875b28efde);
         }
      }

      return local4_1_ma7c411875b28efde;
   }

   static Biome getRoughBiome(BlockPos arg0_m774b6d6c01621f84, ChunkAccess arg1_m774b6d6c01621f84) {
      return arg1_m774b6d6c01621f84.getNoiseBiome(
            QuartPos.fromBlock(arg0_m774b6d6c01621f84.getX()),
            QuartPos.fromBlock(arg0_m774b6d6c01621f84.getY()),
            QuartPos.fromBlock(arg0_m774b6d6c01621f84.getZ())
         )
         .value();
   }

   public static void spawnMobsForChunkGeneration(
      ServerLevelAccessor arg0_mc5ea2bfc5ebed6ab, Holder<Biome> arg1_mc5ea2bfc5ebed6ab, ChunkPos arg2_mc5ea2bfc5ebed6ab, RandomSource arg3_mc5ea2bfc5ebed6ab
   ) {
      MobSpawnSettings local4_1_mc5ea2bfc5ebed6ab = arg1_mc5ea2bfc5ebed6ab.value().getMobSettings();
      WeightedRandomList<MobSpawnSettings.SpawnerData> local5_2_mc5ea2bfc5ebed6ab = local4_1_mc5ea2bfc5ebed6ab.getMobs(MobCategory.CREATURE);
      if (!local5_2_mc5ea2bfc5ebed6ab.isEmpty()) {
         int local6_3_mc5ea2bfc5ebed6ab = arg2_mc5ea2bfc5ebed6ab.getMinBlockX();
         int local7_4_mc5ea2bfc5ebed6ab = arg2_mc5ea2bfc5ebed6ab.getMinBlockZ();

         while (arg3_mc5ea2bfc5ebed6ab.nextFloat() < local4_1_mc5ea2bfc5ebed6ab.getCreatureProbability()) {
            Optional<MobSpawnSettings.SpawnerData> local8_5_mc5ea2bfc5ebed6ab = local5_2_mc5ea2bfc5ebed6ab.getRandom(arg3_mc5ea2bfc5ebed6ab);
            if (!local8_5_mc5ea2bfc5ebed6ab.isEmpty()) {
               MobSpawnSettings.SpawnerData local9_6_mc5ea2bfc5ebed6ab = local8_5_mc5ea2bfc5ebed6ab.get();
               int local10_7_mc5ea2bfc5ebed6ab = local9_6_mc5ea2bfc5ebed6ab.minCount
                  + arg3_mc5ea2bfc5ebed6ab.nextInt(1 + local9_6_mc5ea2bfc5ebed6ab.maxCount - local9_6_mc5ea2bfc5ebed6ab.minCount);
               SpawnGroupData local11_8_mc5ea2bfc5ebed6ab = null;
               int local12_9_mc5ea2bfc5ebed6ab = local6_3_mc5ea2bfc5ebed6ab + arg3_mc5ea2bfc5ebed6ab.nextInt(16);
               int local13_10_mc5ea2bfc5ebed6ab = local7_4_mc5ea2bfc5ebed6ab + arg3_mc5ea2bfc5ebed6ab.nextInt(16);
               int local14_11_mc5ea2bfc5ebed6ab = local12_9_mc5ea2bfc5ebed6ab;
               int local15_12_mc5ea2bfc5ebed6ab = local13_10_mc5ea2bfc5ebed6ab;

               for (int local16_13_mc5ea2bfc5ebed6ab = 0; local16_13_mc5ea2bfc5ebed6ab < local10_7_mc5ea2bfc5ebed6ab; local16_13_mc5ea2bfc5ebed6ab++) {
                  boolean local17_14_mc5ea2bfc5ebed6ab = false;

                  for (int local18_15_mc5ea2bfc5ebed6ab = 0; !local17_14_mc5ea2bfc5ebed6ab && local18_15_mc5ea2bfc5ebed6ab < 4; local18_15_mc5ea2bfc5ebed6ab++) {
                     BlockPos local19_16_mc5ea2bfc5ebed6ab = getTopNonCollidingPos(
                        arg0_mc5ea2bfc5ebed6ab, local9_6_mc5ea2bfc5ebed6ab.type, local12_9_mc5ea2bfc5ebed6ab, local13_10_mc5ea2bfc5ebed6ab
                     );
                     if (local9_6_mc5ea2bfc5ebed6ab.type.canSummon()
                        && SpawnPlacements.isSpawnPositionOk(local9_6_mc5ea2bfc5ebed6ab.type, arg0_mc5ea2bfc5ebed6ab, local19_16_mc5ea2bfc5ebed6ab)) {
                        float local20_17_mc5ea2bfc5ebed6ab = local9_6_mc5ea2bfc5ebed6ab.type.getWidth();
                        double local21_18_mc5ea2bfc5ebed6ab = Mth.clamp(
                           local12_9_mc5ea2bfc5ebed6ab,
                           (double)local6_3_mc5ea2bfc5ebed6ab + local20_17_mc5ea2bfc5ebed6ab,
                           local6_3_mc5ea2bfc5ebed6ab + 16.0 - local20_17_mc5ea2bfc5ebed6ab
                        );
                        double local23_19_mc5ea2bfc5ebed6ab = Mth.clamp(
                           local13_10_mc5ea2bfc5ebed6ab,
                           (double)local7_4_mc5ea2bfc5ebed6ab + local20_17_mc5ea2bfc5ebed6ab,
                           local7_4_mc5ea2bfc5ebed6ab + 16.0 - local20_17_mc5ea2bfc5ebed6ab
                        );
                        if (!arg0_mc5ea2bfc5ebed6ab.noCollision(
                              local9_6_mc5ea2bfc5ebed6ab.type
                                 .getSpawnAABB(local21_18_mc5ea2bfc5ebed6ab, local19_16_mc5ea2bfc5ebed6ab.getY(), local23_19_mc5ea2bfc5ebed6ab)
                           )
                           || !SpawnPlacements.checkSpawnRules(
                              local9_6_mc5ea2bfc5ebed6ab.type,
                              arg0_mc5ea2bfc5ebed6ab,
                              EntitySpawnReason.CHUNK_GENERATION,
                              BlockPos.containing(local21_18_mc5ea2bfc5ebed6ab, local19_16_mc5ea2bfc5ebed6ab.getY(), local23_19_mc5ea2bfc5ebed6ab),
                              arg0_mc5ea2bfc5ebed6ab.getRandom()
                           )) {
                           continue;
                        }

                        Entity local25_21_mc5ea2bfc5ebed6ab;
                        try {
                           local25_21_mc5ea2bfc5ebed6ab = local9_6_mc5ea2bfc5ebed6ab.type.create(arg0_mc5ea2bfc5ebed6ab.getLevel(), EntitySpawnReason.NATURAL);
                        } catch (Exception local26_23_mc5ea2bfc5ebed6ab) {
                           LOGGER.warn("Failed to create mob", local26_23_mc5ea2bfc5ebed6ab);
                           continue;
                        }

                        if (local25_21_mc5ea2bfc5ebed6ab == null) {
                           continue;
                        }

                        local25_21_mc5ea2bfc5ebed6ab.moveTo(
                           local21_18_mc5ea2bfc5ebed6ab,
                           local19_16_mc5ea2bfc5ebed6ab.getY(),
                           local23_19_mc5ea2bfc5ebed6ab,
                           arg3_mc5ea2bfc5ebed6ab.nextFloat() * 360.0F,
                           0.0F
                        );
                        if (local25_21_mc5ea2bfc5ebed6ab instanceof Mob local26_26_mc5ea2bfc5ebed6ab
                           && local26_26_mc5ea2bfc5ebed6ab.checkSpawnRules(arg0_mc5ea2bfc5ebed6ab, EntitySpawnReason.CHUNK_GENERATION)
                           && local26_26_mc5ea2bfc5ebed6ab.checkSpawnObstruction(arg0_mc5ea2bfc5ebed6ab)) {
                           local11_8_mc5ea2bfc5ebed6ab = local26_26_mc5ea2bfc5ebed6ab.finalizeSpawn(
                              arg0_mc5ea2bfc5ebed6ab,
                              arg0_mc5ea2bfc5ebed6ab.getCurrentDifficultyAt(local26_26_mc5ea2bfc5ebed6ab.blockPosition()),
                              EntitySpawnReason.CHUNK_GENERATION,
                              local11_8_mc5ea2bfc5ebed6ab
                           );
                           arg0_mc5ea2bfc5ebed6ab.addFreshEntityWithPassengers(local26_26_mc5ea2bfc5ebed6ab);
                           local17_14_mc5ea2bfc5ebed6ab = true;
                        }
                     }

                     local12_9_mc5ea2bfc5ebed6ab += arg3_mc5ea2bfc5ebed6ab.nextInt(5) - arg3_mc5ea2bfc5ebed6ab.nextInt(5);

                     for (local13_10_mc5ea2bfc5ebed6ab += arg3_mc5ea2bfc5ebed6ab.nextInt(5) - arg3_mc5ea2bfc5ebed6ab.nextInt(5);
                        local12_9_mc5ea2bfc5ebed6ab < local6_3_mc5ea2bfc5ebed6ab
                           || local12_9_mc5ea2bfc5ebed6ab >= local6_3_mc5ea2bfc5ebed6ab + 16
                           || local13_10_mc5ea2bfc5ebed6ab < local7_4_mc5ea2bfc5ebed6ab
                           || local13_10_mc5ea2bfc5ebed6ab >= local7_4_mc5ea2bfc5ebed6ab + 16;
                        local13_10_mc5ea2bfc5ebed6ab = local15_12_mc5ea2bfc5ebed6ab + arg3_mc5ea2bfc5ebed6ab.nextInt(5) - arg3_mc5ea2bfc5ebed6ab.nextInt(5)
                     ) {
                        local12_9_mc5ea2bfc5ebed6ab = local14_11_mc5ea2bfc5ebed6ab + arg3_mc5ea2bfc5ebed6ab.nextInt(5) - arg3_mc5ea2bfc5ebed6ab.nextInt(5);
                     }
                  }
               }
            }
         }
      }
   }

   @FunctionalInterface
   public interface AfterSpawnCallback {
      void run(Mob var1, ChunkAccess var2);
   }

   @FunctionalInterface
   public interface ChunkGetter {
      void query(long var1, Consumer<LevelChunk> var3);
   }

   @FunctionalInterface
   public interface SpawnPredicate {
      boolean test(EntityType<?> var1, BlockPos var2, ChunkAccess var3);
   }

   public static class SpawnState {
      private final int spawnableChunkCount;
      private final Object2IntOpenHashMap<MobCategory> mobCategoryCounts;
      private final PotentialCalculator spawnPotential;
      private final Object2IntMap<MobCategory> unmodifiableMobCategoryCounts;
      private final LocalMobCapCalculator localMobCapCalculator;
      @Nullable
      private BlockPos lastCheckedPos;
      @Nullable
      private EntityType<?> lastCheckedType;
      private double lastCharge;

      boolean canSpawnForCategoryLocal(MobCategory arg0_m3d11f7316bf50e49, ChunkPos arg1_m3d11f7316bf50e49) {
         return this.localMobCapCalculator.canSpawn(arg0_m3d11f7316bf50e49, arg1_m3d11f7316bf50e49);
      }

      private void afterSpawn(Mob arg0_m84db4f94ea930d9f, ChunkAccess arg1_m84db4f94ea930d9f) {
         EntityType<?> local3_1_m84db4f94ea930d9f = arg0_m84db4f94ea930d9f.getType();
         BlockPos local4_2_m84db4f94ea930d9f = arg0_m84db4f94ea930d9f.blockPosition();
         double local5_3_m84db4f94ea930d9f;
         if (local4_2_m84db4f94ea930d9f.equals(this.lastCheckedPos) && local3_1_m84db4f94ea930d9f == this.lastCheckedType) {
            local5_3_m84db4f94ea930d9f = this.lastCharge;
         } else {
            MobSpawnSettings.MobSpawnCost local7_5_m84db4f94ea930d9f = NaturalSpawner.getRoughBiome(local4_2_m84db4f94ea930d9f, arg1_m84db4f94ea930d9f)
               .getMobSettings()
               .getMobSpawnCost(local3_1_m84db4f94ea930d9f);
            if (local7_5_m84db4f94ea930d9f != null) {
               local5_3_m84db4f94ea930d9f = local7_5_m84db4f94ea930d9f.charge();
            } else {
               local5_3_m84db4f94ea930d9f = 0.0;
            }
         }

         this.spawnPotential.addCharge(local4_2_m84db4f94ea930d9f, local5_3_m84db4f94ea930d9f);
         MobCategory local7_9_m84db4f94ea930d9f = local3_1_m84db4f94ea930d9f.getCategory();
         this.mobCategoryCounts.addTo(local7_9_m84db4f94ea930d9f, 1);
         this.localMobCapCalculator.addMob(new ChunkPos(local4_2_m84db4f94ea930d9f), local7_9_m84db4f94ea930d9f);
      }

      public Object2IntMap<MobCategory> getMobCategoryCounts() {
         return this.unmodifiableMobCategoryCounts;
      }

      SpawnState(
         int arg0_mfde16f74963aca09,
         Object2IntOpenHashMap<MobCategory> arg1_mfde16f74963aca09,
         PotentialCalculator arg2_mfde16f74963aca09,
         LocalMobCapCalculator arg3_mfde16f74963aca09
      ) {
         this.spawnableChunkCount = arg0_mfde16f74963aca09;
         this.mobCategoryCounts = arg1_mfde16f74963aca09;
         this.spawnPotential = arg2_mfde16f74963aca09;
         this.localMobCapCalculator = arg3_mfde16f74963aca09;
         this.unmodifiableMobCategoryCounts = Object2IntMaps.unmodifiable(arg1_mfde16f74963aca09);
      }

      private boolean canSpawn(EntityType<?> arg0_m5e8437838ef3960b, BlockPos arg1_m5e8437838ef3960b, ChunkAccess arg2_m5e8437838ef3960b) {
         this.lastCheckedPos = arg1_m5e8437838ef3960b;
         this.lastCheckedType = arg0_m5e8437838ef3960b;
         MobSpawnSettings.MobSpawnCost local4_1_m5e8437838ef3960b = NaturalSpawner.getRoughBiome(arg1_m5e8437838ef3960b, arg2_m5e8437838ef3960b)
            .getMobSettings()
            .getMobSpawnCost(arg0_m5e8437838ef3960b);
         if (local4_1_m5e8437838ef3960b == null) {
            this.lastCharge = 0.0;
            return true;
         } else {
            double local5_3_m5e8437838ef3960b = local4_1_m5e8437838ef3960b.charge();
            this.lastCharge = local5_3_m5e8437838ef3960b;
            double local7_4_m5e8437838ef3960b = this.spawnPotential.getPotentialEnergyChange(arg1_m5e8437838ef3960b, local5_3_m5e8437838ef3960b);
            return local7_4_m5e8437838ef3960b <= local4_1_m5e8437838ef3960b.energyBudget();
         }
      }

      boolean canSpawnForCategoryGlobal(MobCategory arg0_ma357eb31072bfde1) {
         int local2_1_ma357eb31072bfde1 = arg0_ma357eb31072bfde1.getMaxInstancesPerChunk() * this.spawnableChunkCount / NaturalSpawner.MAGIC_NUMBER;
         return this.mobCategoryCounts.getInt(arg0_ma357eb31072bfde1) < local2_1_ma357eb31072bfde1;
      }

      public int getSpawnableChunkCount() {
         return this.spawnableChunkCount;
      }
   }
}
