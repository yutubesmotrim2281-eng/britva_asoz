package net.minecraft.world.level.block.entity.trialspawner;

import com.google.common.collect.Sets;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.random.WeightedEntry;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

public class TrialSpawnerData {
   public static final String TAG_SPAWN_DATA = "spawn_data";
   private static final String TAG_NEXT_MOB_SPAWNS_AT = "next_mob_spawns_at";
   private static final int DELAY_BETWEEN_PLAYER_SCANS = 20;
   private static final int TRIAL_OMEN_PER_BAD_OMEN_LEVEL = 18000;
   public static MapCodec<TrialSpawnerData> MAP_CODEC = RecordCodecBuilder.mapCodec(
      arg0_meda253ae3b0248df -> arg0_meda253ae3b0248df.group(
            UUIDUtil.CODEC_SET
               .lenientOptionalFieldOf("registered_players", Sets.newHashSet())
               .forGetter(arg0_mba6ec68067cde28b -> arg0_mba6ec68067cde28b.detectedPlayers),
            UUIDUtil.CODEC_SET
               .lenientOptionalFieldOf("current_mobs", Sets.newHashSet())
               .forGetter(arg0_mb5aff9818ab40fcc -> arg0_mb5aff9818ab40fcc.currentMobs),
            Codec.LONG.lenientOptionalFieldOf("cooldown_ends_at", 0L).forGetter(arg0_mf5ff2d5bd83a826f -> arg0_mf5ff2d5bd83a826f.cooldownEndsAt),
            Codec.LONG.lenientOptionalFieldOf("next_mob_spawns_at", 0L).forGetter(arg0_m297ca1efd1ef4d9b -> arg0_m297ca1efd1ef4d9b.nextMobSpawnsAt),
            Codec.intRange(0, Integer.MAX_VALUE)
               .lenientOptionalFieldOf("total_mobs_spawned", 0)
               .forGetter(arg0_mbcc531d11c2e7ec5 -> arg0_mbcc531d11c2e7ec5.totalMobsSpawned),
            SpawnData.CODEC.lenientOptionalFieldOf("spawn_data").forGetter(arg0_m2e7069c9befb9fae -> arg0_m2e7069c9befb9fae.nextSpawnData),
            ResourceKey.codec(Registries.LOOT_TABLE)
               .lenientOptionalFieldOf("ejecting_loot_table")
               .forGetter(arg0_m4e016059b9d57ef5 -> arg0_m4e016059b9d57ef5.ejectingLootTable)
         )
         .apply(arg0_meda253ae3b0248df, TrialSpawnerData::new)
   );
   protected final Set<UUID> detectedPlayers = new HashSet<>();
   protected final Set<UUID> currentMobs = new HashSet<>();
   protected long cooldownEndsAt;
   protected long nextMobSpawnsAt;
   protected int totalMobsSpawned;
   protected Optional<SpawnData> nextSpawnData;
   protected Optional<ResourceKey<LootTable>> ejectingLootTable;
   @Nullable
   protected Entity displayEntity;
   @Nullable
   private SimpleWeightedRandomList<ItemStack> dispensing;
   protected double spin;
   protected double oSpin;

   public void reset() {
      this.currentMobs.clear();
      this.nextSpawnData = Optional.empty();
      this.resetStatistics();
   }

   public boolean isReadyToOpenShutter(ServerLevel arg0_md0681a5ba0a23152, float arg1_md0681a5ba0a23152, int arg2_md0681a5ba0a23152) {
      long local4_1_md0681a5ba0a23152 = this.cooldownEndsAt - arg2_md0681a5ba0a23152;
      return (float)arg0_md0681a5ba0a23152.getGameTime() >= (float)local4_1_md0681a5ba0a23152 + arg1_md0681a5ba0a23152;
   }

   private static Optional<Pair<Player, Holder<MobEffect>>> findPlayerWithOminousEffect(ServerLevel arg0_m601c3257b2ef4665, List<UUID> arg1_m601c3257b2ef4665) {
      Player local2_1_m601c3257b2ef4665 = null;

      for (UUID local4_3_m601c3257b2ef4665 : arg1_m601c3257b2ef4665) {
         Player local5_4_m601c3257b2ef4665 = arg0_m601c3257b2ef4665.getPlayerByUUID(local4_3_m601c3257b2ef4665);
         if (local5_4_m601c3257b2ef4665 != null) {
            Holder<MobEffect> local6_5_m601c3257b2ef4665 = MobEffects.TRIAL_OMEN;
            if (local5_4_m601c3257b2ef4665.hasEffect(local6_5_m601c3257b2ef4665)) {
               return Optional.of(Pair.of(local5_4_m601c3257b2ef4665, local6_5_m601c3257b2ef4665));
            }

            if (local5_4_m601c3257b2ef4665.hasEffect(MobEffects.BAD_OMEN)) {
               local2_1_m601c3257b2ef4665 = local5_4_m601c3257b2ef4665;
            }
         }
      }

      return Optional.ofNullable(local2_1_m601c3257b2ef4665).map(arg0_m1db786b971a84ed3 -> Pair.of(arg0_m1db786b971a84ed3, MobEffects.BAD_OMEN));
   }

   public boolean isCooldownFinished(ServerLevel arg0_m2083efe98e611491) {
      return arg0_m2083efe98e611491.getGameTime() >= this.cooldownEndsAt;
   }

   protected SpawnData getOrCreateNextSpawnData(TrialSpawner arg0_mb17328b5d8277bed, RandomSource arg1_mb17328b5d8277bed) {
      if (this.nextSpawnData.isPresent()) {
         return this.nextSpawnData.get();
      }

      SimpleWeightedRandomList<SpawnData> local3_2_mb17328b5d8277bed = arg0_mb17328b5d8277bed.getConfig().spawnPotentialsDefinition();
      Optional<SpawnData> local4_5_mb17328b5d8277bed = local3_2_mb17328b5d8277bed.isEmpty()
         ? this.nextSpawnData
         : local3_2_mb17328b5d8277bed.getRandom(arg1_mb17328b5d8277bed).map(WeightedEntry.Wrapper::data);
      this.nextSpawnData = Optional.of(local4_5_mb17328b5d8277bed.orElseGet(SpawnData::new));
      arg0_mb17328b5d8277bed.markUpdated();
      return this.nextSpawnData.get();
   }

   public TrialSpawnerData(
      Set<UUID> arg0_mb77dfe9fc9f4a3d8,
      Set<UUID> arg1_mb77dfe9fc9f4a3d8,
      long arg2_mb77dfe9fc9f4a3d8,
      long arg3_mb77dfe9fc9f4a3d8,
      int arg4_mb77dfe9fc9f4a3d8,
      Optional<SpawnData> arg5_mb77dfe9fc9f4a3d8,
      Optional<ResourceKey<LootTable>> arg6_mb77dfe9fc9f4a3d8
   ) {
      this.detectedPlayers.addAll(arg0_mb77dfe9fc9f4a3d8);
      this.currentMobs.addAll(arg1_mb77dfe9fc9f4a3d8);
      this.cooldownEndsAt = arg2_mb77dfe9fc9f4a3d8;
      this.nextMobSpawnsAt = arg3_mb77dfe9fc9f4a3d8;
      this.totalMobsSpawned = arg4_mb77dfe9fc9f4a3d8;
      this.nextSpawnData = arg5_mb77dfe9fc9f4a3d8;
      this.ejectingLootTable = arg6_mb77dfe9fc9f4a3d8;
   }

   public void tryDetectPlayers(ServerLevel arg0_m327afedf074b6e6a, BlockPos arg1_m327afedf074b6e6a, TrialSpawner arg2_m327afedf074b6e6a) {
      boolean local4_3_m327afedf074b6e6a = (arg1_m327afedf074b6e6a.asLong() + arg0_m327afedf074b6e6a.getGameTime()) % 20L != 0L;
      if (!local4_3_m327afedf074b6e6a && (!arg2_m327afedf074b6e6a.getState().equals(TrialSpawnerState.COOLDOWN) || !arg2_m327afedf074b6e6a.isOminous())) {
         List<UUID> local5_5_m327afedf074b6e6a = arg2_m327afedf074b6e6a.getPlayerDetector()
            .detect(
               arg0_m327afedf074b6e6a,
               arg2_m327afedf074b6e6a.getEntitySelector(),
               arg1_m327afedf074b6e6a,
               arg2_m327afedf074b6e6a.getRequiredPlayerRange(),
               true
            );
         boolean local6_7_m327afedf074b6e6a;
         if (!arg2_m327afedf074b6e6a.isOminous() && !local5_5_m327afedf074b6e6a.isEmpty()) {
            Optional<Pair<Player, Holder<MobEffect>>> local7_6_m327afedf074b6e6a = findPlayerWithOminousEffect(
               arg0_m327afedf074b6e6a, local5_5_m327afedf074b6e6a
            );
            local7_6_m327afedf074b6e6a.ifPresent(arg3_mb15253f97f2db9e3 -> {
               Player local4_1_mb15253f97f2db9e3 = arg3_mb15253f97f2db9e3.getFirst();
               if (arg3_mb15253f97f2db9e3.getSecond() == MobEffects.BAD_OMEN) {
                  transformBadOmenIntoTrialOmen(local4_1_mb15253f97f2db9e3);
               }

               arg0_m327afedf074b6e6a.levelEvent(3020, BlockPos.containing(local4_1_mb15253f97f2db9e3.getEyePosition()), 0);
               arg2_m327afedf074b6e6a.applyOminous(arg0_m327afedf074b6e6a, arg1_m327afedf074b6e6a);
            });
            local6_7_m327afedf074b6e6a = local7_6_m327afedf074b6e6a.isPresent();
         } else {
            local6_7_m327afedf074b6e6a = false;
         }

         if (!arg2_m327afedf074b6e6a.getState().equals(TrialSpawnerState.COOLDOWN) || local6_7_m327afedf074b6e6a) {
            boolean local7_11_m327afedf074b6e6a = arg2_m327afedf074b6e6a.getData().detectedPlayers.isEmpty();
            List<UUID> local8_14_m327afedf074b6e6a = local7_11_m327afedf074b6e6a
               ? local5_5_m327afedf074b6e6a
               : arg2_m327afedf074b6e6a.getPlayerDetector()
                  .detect(
                     arg0_m327afedf074b6e6a,
                     arg2_m327afedf074b6e6a.getEntitySelector(),
                     arg1_m327afedf074b6e6a,
                     arg2_m327afedf074b6e6a.getRequiredPlayerRange(),
                     false
                  );
            if (this.detectedPlayers.addAll(local8_14_m327afedf074b6e6a)) {
               this.nextMobSpawnsAt = Math.max(arg0_m327afedf074b6e6a.getGameTime() + 40L, this.nextMobSpawnsAt);
               if (!local6_7_m327afedf074b6e6a) {
                  int local9_17_m327afedf074b6e6a = arg2_m327afedf074b6e6a.isOminous() ? 3019 : 3013;
                  arg0_m327afedf074b6e6a.levelEvent(local9_17_m327afedf074b6e6a, arg1_m327afedf074b6e6a, this.detectedPlayers.size());
               }
            }
         }
      }
   }

   public double getOSpin() {
      return this.oSpin;
   }

   private static void transformBadOmenIntoTrialOmen(Player arg0_m7ae896125c1b27f0) {
      MobEffectInstance local1_1_m7ae896125c1b27f0 = arg0_m7ae896125c1b27f0.getEffect(MobEffects.BAD_OMEN);
      if (local1_1_m7ae896125c1b27f0 != null) {
         int local2_2_m7ae896125c1b27f0 = local1_1_m7ae896125c1b27f0.getAmplifier() + 1;
         int local3_3_m7ae896125c1b27f0 = 18000 * local2_2_m7ae896125c1b27f0;
         arg0_m7ae896125c1b27f0.removeEffect(MobEffects.BAD_OMEN);
         arg0_m7ae896125c1b27f0.addEffect(new MobEffectInstance(MobEffects.TRIAL_OMEN, local3_3_m7ae896125c1b27f0, 0));
      }
   }

   public boolean isReadyToEjectItems(ServerLevel arg0_md954022e485cbb64, float arg1_md954022e485cbb64, int arg2_md954022e485cbb64) {
      long local4_1_md954022e485cbb64 = this.cooldownEndsAt - arg2_md954022e485cbb64;
      return (float)(arg0_md954022e485cbb64.getGameTime() - local4_1_md954022e485cbb64) % arg1_md954022e485cbb64 == 0.0F;
   }

   private static long lowResolutionPosition(ServerLevel arg0_mf5ef1f8564093ed7, BlockPos arg1_mf5ef1f8564093ed7) {
      BlockPos local2_1_mf5ef1f8564093ed7 = new BlockPos(
         Mth.floor(arg1_mf5ef1f8564093ed7.getX() / 30.0F), Mth.floor(arg1_mf5ef1f8564093ed7.getY() / 20.0F), Mth.floor(arg1_mf5ef1f8564093ed7.getZ() / 30.0F)
      );
      return arg0_mf5ef1f8564093ed7.getSeed() + local2_1_mf5ef1f8564093ed7.asLong();
   }

   public void resetStatistics() {
      this.detectedPlayers.clear();
      this.totalMobsSpawned = 0;
      this.nextMobSpawnsAt = 0L;
      this.cooldownEndsAt = 0L;
   }

   public void resetAfterBecomingOminous(TrialSpawner arg0_mc773f4506eed8f39, ServerLevel arg1_mc773f4506eed8f39) {
      this.currentMobs.stream().map(arg1_mc773f4506eed8f39::getEntity).forEach(arg1_m0182ca4f9b55d323 -> {
         if (arg1_m0182ca4f9b55d323 != null) {
            arg1_mc773f4506eed8f39.levelEvent(3012, arg1_m0182ca4f9b55d323.blockPosition(), TrialSpawner.FlameParticle.NORMAL.encode());
            if (arg1_m0182ca4f9b55d323 instanceof Mob local2_1_m0182ca4f9b55d323) {
               local2_1_m0182ca4f9b55d323.dropPreservedEquipment(arg1_mc773f4506eed8f39);
            }

            arg1_m0182ca4f9b55d323.remove(Entity.RemovalReason.DISCARDED);
         }
      });
      if (!arg0_mc773f4506eed8f39.getOminousConfig().spawnPotentialsDefinition().isEmpty()) {
         this.nextSpawnData = Optional.empty();
      }

      this.totalMobsSpawned = 0;
      this.currentMobs.clear();
      this.nextMobSpawnsAt = arg1_mc773f4506eed8f39.getGameTime() + arg0_mc773f4506eed8f39.getOminousConfig().ticksBetweenSpawn();
      arg0_mc773f4506eed8f39.markUpdated();
      this.cooldownEndsAt = arg1_mc773f4506eed8f39.getGameTime() + arg0_mc773f4506eed8f39.getOminousConfig().ticksBetweenItemSpawners();
   }

   @Nullable
   public Entity getOrCreateDisplayEntity(TrialSpawner arg0_m71bab438b68455e2, Level arg1_m71bab438b68455e2, TrialSpawnerState arg2_m71bab438b68455e2) {
      if (!arg2_m71bab438b68455e2.hasSpinningMob()) {
         return null;
      }

      if (this.displayEntity == null) {
         CompoundTag local4_2_m71bab438b68455e2 = this.getOrCreateNextSpawnData(arg0_m71bab438b68455e2, arg1_m71bab438b68455e2.getRandom()).getEntityToSpawn();
         if (local4_2_m71bab438b68455e2.contains("id", 8)) {
            this.displayEntity = EntityType.loadEntityRecursive(
               local4_2_m71bab438b68455e2, arg1_m71bab438b68455e2, EntitySpawnReason.TRIAL_SPAWNER, Function.identity()
            );
         }
      }

      return this.displayEntity;
   }

   public boolean isReadyToSpawnNextMob(ServerLevel arg0_md64f57b97e9bf313, TrialSpawnerConfig arg1_md64f57b97e9bf313, int arg2_md64f57b97e9bf313) {
      return arg0_md64f57b97e9bf313.getGameTime() >= this.nextMobSpawnsAt
         && this.currentMobs.size() < arg1_md64f57b97e9bf313.calculateTargetSimultaneousMobs(arg2_md64f57b97e9bf313);
   }

   public boolean hasFinishedSpawningAllMobs(TrialSpawnerConfig arg0_m534498bf65d0f10e, int arg1_m534498bf65d0f10e) {
      return this.totalMobsSpawned >= arg0_m534498bf65d0f10e.calculateTargetTotalMobs(arg1_m534498bf65d0f10e);
   }

   public TrialSpawnerData() {
      this(Collections.emptySet(), Collections.emptySet(), 0L, 0L, 0, Optional.empty(), Optional.empty());
   }

   SimpleWeightedRandomList<ItemStack> getDispensingItems(
      ServerLevel arg0_ma74a71590a089cc0, TrialSpawnerConfig arg1_ma74a71590a089cc0, BlockPos arg2_ma74a71590a089cc0
   ) {
      if (this.dispensing != null) {
         return this.dispensing;
      }

      LootTable local4_2_ma74a71590a089cc0 = arg0_ma74a71590a089cc0.getServer()
         .reloadableRegistries()
         .getLootTable(arg1_ma74a71590a089cc0.itemsToDropWhenOminous());
      LootParams local5_3_ma74a71590a089cc0 = new LootParams.Builder(arg0_ma74a71590a089cc0).create(LootContextParamSets.EMPTY);
      long local6_4_ma74a71590a089cc0 = lowResolutionPosition(arg0_ma74a71590a089cc0, arg2_ma74a71590a089cc0);
      ObjectArrayList<ItemStack> local8_5_ma74a71590a089cc0 = local4_2_ma74a71590a089cc0.getRandomItems(local5_3_ma74a71590a089cc0, local6_4_ma74a71590a089cc0);
      if (local8_5_ma74a71590a089cc0.isEmpty()) {
         return SimpleWeightedRandomList.empty();
      }

      SimpleWeightedRandomList.Builder<ItemStack> local9_7_ma74a71590a089cc0 = new SimpleWeightedRandomList.Builder<>();

      for (ItemStack local11_9_ma74a71590a089cc0 : local8_5_ma74a71590a089cc0) {
         local9_7_ma74a71590a089cc0.add(local11_9_ma74a71590a089cc0.copyWithCount(1), local11_9_ma74a71590a089cc0.getCount());
      }

      this.dispensing = local9_7_ma74a71590a089cc0.build();
      return this.dispensing;
   }

   public CompoundTag getUpdateTag(TrialSpawnerState arg0_m4b1f1712a4f649c6) {
      CompoundTag local2_1_m4b1f1712a4f649c6 = new CompoundTag();
      if (arg0_m4b1f1712a4f649c6 == TrialSpawnerState.ACTIVE) {
         local2_1_m4b1f1712a4f649c6.putLong("next_mob_spawns_at", this.nextMobSpawnsAt);
      }

      this.nextSpawnData
         .ifPresent(
            arg1_me93e9232971b2500 -> local2_1_m4b1f1712a4f649c6.put(
               "spawn_data",
               SpawnData.CODEC.encodeStart(NbtOps.INSTANCE, arg1_me93e9232971b2500).result().orElseThrow(() -> new IllegalStateException("Invalid SpawnData"))
            )
         );
      return local2_1_m4b1f1712a4f649c6;
   }

   public boolean haveAllCurrentMobsDied() {
      return this.currentMobs.isEmpty();
   }

   public int countAdditionalPlayers(BlockPos arg0_mf9ea67b4c3201437) {
      if (this.detectedPlayers.isEmpty()) {
         Util.logAndPauseIfInIde("Trial Spawner at " + arg0_mf9ea67b4c3201437 + " has no detected players");
      }

      return Math.max(0, this.detectedPlayers.size() - 1);
   }

   public double getSpin() {
      return this.spin;
   }

   public boolean hasMobToSpawn(TrialSpawner arg0_m9096cbb6eb86a286, RandomSource arg1_m9096cbb6eb86a286) {
      boolean local3_1_m9096cbb6eb86a286 = this.getOrCreateNextSpawnData(arg0_m9096cbb6eb86a286, arg1_m9096cbb6eb86a286).getEntityToSpawn().contains("id", 8);
      return local3_1_m9096cbb6eb86a286 || !arg0_m9096cbb6eb86a286.getConfig().spawnPotentialsDefinition().isEmpty();
   }
}
