package net.minecraft.world.level.block.entity.trialspawner;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.block.TrialSpawnerBlock;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

public final class TrialSpawner {
   public static final String NORMAL_CONFIG_TAG_NAME = "normal_config";
   public static final String OMINOUS_CONFIG_TAG_NAME = "ominous_config";
   public static final int DETECT_PLAYER_SPAWN_BUFFER = 40;
   private static final int DEFAULT_TARGET_COOLDOWN_LENGTH = 36000;
   private static final int DEFAULT_PLAYER_SCAN_RANGE = 14;
   private static final int MAX_MOB_TRACKING_DISTANCE = 47;
   private static final int MAX_MOB_TRACKING_DISTANCE_SQR = Mth.square(47);
   private static final float SPAWNING_AMBIENT_SOUND_CHANCE = 0.02F;
   private Holder<TrialSpawnerConfig> normalConfig;
   private Holder<TrialSpawnerConfig> ominousConfig;
   private final TrialSpawnerData data;
   private final int requiredPlayerRange;
   private final int targetCooldownLength;
   private final TrialSpawner.StateAccessor stateAccessor;
   private PlayerDetector playerDetector;
   private final PlayerDetector.EntitySelector entitySelector;
   private boolean overridePeacefulAndMobSpawnRule;
   private boolean isOminous;

   public TrialSpawnerData getData() {
      return this.data;
   }

   public int getTargetCooldownLength() {
      return this.targetCooldownLength;
   }

   public void tickClient(Level arg0_m491d15df2f19917a, BlockPos arg1_m491d15df2f19917a, boolean arg2_m491d15df2f19917a) {
      TrialSpawnerState local4_1_m491d15df2f19917a = this.getState();
      local4_1_m491d15df2f19917a.emitParticles(arg0_m491d15df2f19917a, arg1_m491d15df2f19917a, arg2_m491d15df2f19917a);
      if (local4_1_m491d15df2f19917a.hasSpinningMob()) {
         double local5_2_m491d15df2f19917a = Math.max(0L, this.data.nextMobSpawnsAt - arg0_m491d15df2f19917a.getGameTime());
         this.data.oSpin = this.data.spin;
         this.data.spin = (this.data.spin + local4_1_m491d15df2f19917a.spinningMobSpeed() / (local5_2_m491d15df2f19917a + 200.0)) % 360.0;
      }

      if (local4_1_m491d15df2f19917a.isCapableOfSpawning()) {
         RandomSource local5_4_m491d15df2f19917a = arg0_m491d15df2f19917a.getRandom();
         if (local5_4_m491d15df2f19917a.nextFloat() <= 0.02F) {
            SoundEvent local6_7_m491d15df2f19917a = arg2_m491d15df2f19917a ? SoundEvents.TRIAL_SPAWNER_AMBIENT_OMINOUS : SoundEvents.TRIAL_SPAWNER_AMBIENT;
            arg0_m491d15df2f19917a.playLocalSound(
               arg1_m491d15df2f19917a,
               local6_7_m491d15df2f19917a,
               SoundSource.BLOCKS,
               local5_4_m491d15df2f19917a.nextFloat() * 0.25F + 0.75F,
               local5_4_m491d15df2f19917a.nextFloat() + 0.5F,
               false
            );
         }
      }
   }

   public void overrideEntityToSpawn(EntityType<?> arg0_m4f68416fcb163334, Level arg1_m4f68416fcb163334) {
      this.data.reset();
      this.normalConfig = Holder.direct(this.normalConfig.value().withSpawning(arg0_m4f68416fcb163334));
      this.ominousConfig = Holder.direct(this.ominousConfig.value().withSpawning(arg0_m4f68416fcb163334));
      this.setState(arg1_m4f68416fcb163334, TrialSpawnerState.INACTIVE);
   }

   public TrialSpawnerConfig getConfig() {
      return this.isOminous ? this.getOminousConfig() : this.getNormalConfig();
   }

   public PlayerDetector.EntitySelector getEntitySelector() {
      return this.entitySelector;
   }

   private static boolean inLineOfSight(Level arg0_m09ddc1c5054d50f4, Vec3 arg1_m09ddc1c5054d50f4, Vec3 arg2_m09ddc1c5054d50f4) {
      BlockHitResult local3_1_m09ddc1c5054d50f4 = arg0_m09ddc1c5054d50f4.clip(
         new ClipContext(arg2_m09ddc1c5054d50f4, arg1_m09ddc1c5054d50f4, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, CollisionContext.empty())
      );
      return local3_1_m09ddc1c5054d50f4.getBlockPos().equals(BlockPos.containing(arg1_m09ddc1c5054d50f4))
         || local3_1_m09ddc1c5054d50f4.getType() == HitResult.Type.MISS;
   }

   public boolean canSpawnInLevel(ServerLevel arg0_mba976c8907b4fe89) {
      if (this.overridePeacefulAndMobSpawnRule) {
         return true;
      } else {
         return arg0_mba976c8907b4fe89.getDifficulty() == Difficulty.PEACEFUL
            ? false
            : arg0_mba976c8907b4fe89.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING);
      }
   }

   public PlayerDetector getPlayerDetector() {
      return this.playerDetector;
   }

   public TrialSpawner(
      Holder<TrialSpawnerConfig> arg0_m7f814a693b4c4af6,
      Holder<TrialSpawnerConfig> arg1_m7f814a693b4c4af6,
      TrialSpawnerData arg2_m7f814a693b4c4af6,
      int arg3_m7f814a693b4c4af6,
      int arg4_m7f814a693b4c4af6,
      TrialSpawner.StateAccessor arg5_m7f814a693b4c4af6,
      PlayerDetector arg6_m7f814a693b4c4af6,
      PlayerDetector.EntitySelector arg7_m7f814a693b4c4af6
   ) {
      this.normalConfig = arg0_m7f814a693b4c4af6;
      this.ominousConfig = arg1_m7f814a693b4c4af6;
      this.data = arg2_m7f814a693b4c4af6;
      this.targetCooldownLength = arg3_m7f814a693b4c4af6;
      this.requiredPlayerRange = arg4_m7f814a693b4c4af6;
      this.stateAccessor = arg5_m7f814a693b4c4af6;
      this.playerDetector = arg6_m7f814a693b4c4af6;
      this.entitySelector = arg7_m7f814a693b4c4af6;
   }

   public static void addDetectPlayerParticles(
      Level arg0_me85e49f8e4f458c4,
      BlockPos arg1_me85e49f8e4f458c4,
      RandomSource arg2_me85e49f8e4f458c4,
      int arg3_me85e49f8e4f458c4,
      ParticleOptions arg4_me85e49f8e4f458c4
   ) {
      for (int local5_1_me85e49f8e4f458c4 = 0; local5_1_me85e49f8e4f458c4 < 30 + Math.min(arg3_me85e49f8e4f458c4, 10) * 5; local5_1_me85e49f8e4f458c4++) {
         double local6_2_me85e49f8e4f458c4 = (2.0F * arg2_me85e49f8e4f458c4.nextFloat() - 1.0F) * 0.65;
         double local8_3_me85e49f8e4f458c4 = (2.0F * arg2_me85e49f8e4f458c4.nextFloat() - 1.0F) * 0.65;
         double local10_4_me85e49f8e4f458c4 = arg1_me85e49f8e4f458c4.getX() + 0.5 + local6_2_me85e49f8e4f458c4;
         double local12_5_me85e49f8e4f458c4 = arg1_me85e49f8e4f458c4.getY() + 0.1 + arg2_me85e49f8e4f458c4.nextFloat() * 0.8;
         double local14_6_me85e49f8e4f458c4 = arg1_me85e49f8e4f458c4.getZ() + 0.5 + local8_3_me85e49f8e4f458c4;
         arg0_me85e49f8e4f458c4.addParticle(
            arg4_me85e49f8e4f458c4, local10_4_me85e49f8e4f458c4, local12_5_me85e49f8e4f458c4, local14_6_me85e49f8e4f458c4, 0.0, 0.0, 0.0
         );
      }
   }

   public void applyOminous(ServerLevel arg0_mcaa201c95321cc2f, BlockPos arg1_mcaa201c95321cc2f) {
      arg0_mcaa201c95321cc2f.setBlock(
         arg1_mcaa201c95321cc2f, arg0_mcaa201c95321cc2f.getBlockState(arg1_mcaa201c95321cc2f).setValue(TrialSpawnerBlock.OMINOUS, true), 3
      );
      arg0_mcaa201c95321cc2f.levelEvent(3020, arg1_mcaa201c95321cc2f, 1);
      this.isOminous = true;
      this.data.resetAfterBecomingOminous(this, arg0_mcaa201c95321cc2f);
   }

   public TrialSpawnerState getState() {
      return this.stateAccessor.getState();
   }

   public void setState(Level arg0_mcfbe705486fea180, TrialSpawnerState arg1_mcfbe705486fea180) {
      this.stateAccessor.setState(arg0_mcfbe705486fea180, arg1_mcfbe705486fea180);
   }

   public void tickServer(ServerLevel arg0_m521d1c14c7064b7b, BlockPos arg1_m521d1c14c7064b7b, boolean arg2_m521d1c14c7064b7b) {
      this.isOminous = arg2_m521d1c14c7064b7b;
      TrialSpawnerState local4_1_m521d1c14c7064b7b = this.getState();
      if (this.data
         .currentMobs
         .removeIf(arg2_m869d99d67c61f751 -> shouldMobBeUntracked(arg0_m521d1c14c7064b7b, arg1_m521d1c14c7064b7b, arg2_m869d99d67c61f751))) {
         this.data.nextMobSpawnsAt = arg0_m521d1c14c7064b7b.getGameTime() + this.getConfig().ticksBetweenSpawn();
      }

      TrialSpawnerState local5_3_m521d1c14c7064b7b = local4_1_m521d1c14c7064b7b.tickAndGetNext(arg1_m521d1c14c7064b7b, this, arg0_m521d1c14c7064b7b);
      if (local5_3_m521d1c14c7064b7b != local4_1_m521d1c14c7064b7b) {
         this.setState(arg0_m521d1c14c7064b7b, local5_3_m521d1c14c7064b7b);
      }
   }

   @Deprecated(forRemoval = true)
   @VisibleForTesting
   public void setPlayerDetector(PlayerDetector arg0_mb69a763879f757ee) {
      this.playerDetector = arg0_mb69a763879f757ee;
   }

   public static void addEjectItemParticles(Level arg0_me3a2a24fae32d000, BlockPos arg1_me3a2a24fae32d000, RandomSource arg2_me3a2a24fae32d000) {
      for (int local3_1_me3a2a24fae32d000 = 0; local3_1_me3a2a24fae32d000 < 20; local3_1_me3a2a24fae32d000++) {
         double local4_2_me3a2a24fae32d000 = arg1_me3a2a24fae32d000.getX() + 0.4 + arg2_me3a2a24fae32d000.nextDouble() * 0.2;
         double local6_3_me3a2a24fae32d000 = arg1_me3a2a24fae32d000.getY() + 0.4 + arg2_me3a2a24fae32d000.nextDouble() * 0.2;
         double local8_4_me3a2a24fae32d000 = arg1_me3a2a24fae32d000.getZ() + 0.4 + arg2_me3a2a24fae32d000.nextDouble() * 0.2;
         double local10_5_me3a2a24fae32d000 = arg2_me3a2a24fae32d000.nextGaussian() * 0.02;
         double local12_6_me3a2a24fae32d000 = arg2_me3a2a24fae32d000.nextGaussian() * 0.02;
         double local14_7_me3a2a24fae32d000 = arg2_me3a2a24fae32d000.nextGaussian() * 0.02;
         arg0_me3a2a24fae32d000.addParticle(
            ParticleTypes.SMALL_FLAME,
            local4_2_me3a2a24fae32d000,
            local6_3_me3a2a24fae32d000,
            local8_4_me3a2a24fae32d000,
            local10_5_me3a2a24fae32d000,
            local12_6_me3a2a24fae32d000,
            local14_7_me3a2a24fae32d000 * 0.25
         );
         arg0_me3a2a24fae32d000.addParticle(
            ParticleTypes.SMOKE,
            local4_2_me3a2a24fae32d000,
            local6_3_me3a2a24fae32d000,
            local8_4_me3a2a24fae32d000,
            local10_5_me3a2a24fae32d000,
            local12_6_me3a2a24fae32d000,
            local14_7_me3a2a24fae32d000
         );
      }
   }

   private static boolean shouldMobBeUntracked(ServerLevel arg0_md511c397308b025b, BlockPos arg1_md511c397308b025b, UUID arg2_md511c397308b025b) {
      Entity local3_1_md511c397308b025b = arg0_md511c397308b025b.getEntity(arg2_md511c397308b025b);
      return local3_1_md511c397308b025b == null
         || !local3_1_md511c397308b025b.isAlive()
         || !local3_1_md511c397308b025b.level().dimension().equals(arg0_md511c397308b025b.dimension())
         || local3_1_md511c397308b025b.blockPosition().distSqr(arg1_md511c397308b025b) > MAX_MOB_TRACKING_DISTANCE_SQR;
   }

   public void markUpdated() {
      this.stateAccessor.markUpdated();
   }

   public boolean isOminous() {
      return this.isOminous;
   }

   public Optional<UUID> spawnMob(ServerLevel arg0_m95fa130e26f04a56, BlockPos arg1_m95fa130e26f04a56) {
      RandomSource local3_1_m95fa130e26f04a56 = arg0_m95fa130e26f04a56.getRandom();
      SpawnData local4_2_m95fa130e26f04a56 = this.data.getOrCreateNextSpawnData(this, arg0_m95fa130e26f04a56.getRandom());
      CompoundTag local5_3_m95fa130e26f04a56 = local4_2_m95fa130e26f04a56.entityToSpawn();
      ListTag local6_4_m95fa130e26f04a56 = local5_3_m95fa130e26f04a56.getList("Pos", 6);
      Optional<EntityType<?>> local7_5_m95fa130e26f04a56 = EntityType.by(local5_3_m95fa130e26f04a56);
      if (local7_5_m95fa130e26f04a56.isEmpty()) {
         return Optional.empty();
      }

      int local8_7_m95fa130e26f04a56 = local6_4_m95fa130e26f04a56.size();
      double local9_10_m95fa130e26f04a56 = local8_7_m95fa130e26f04a56 >= 1
         ? local6_4_m95fa130e26f04a56.getDouble(0)
         : arg1_m95fa130e26f04a56.getX()
            + (local3_1_m95fa130e26f04a56.nextDouble() - local3_1_m95fa130e26f04a56.nextDouble()) * this.getConfig().spawnRange()
            + 0.5;
      double local11_13_m95fa130e26f04a56 = local8_7_m95fa130e26f04a56 >= 2
         ? local6_4_m95fa130e26f04a56.getDouble(1)
         : arg1_m95fa130e26f04a56.getY() + local3_1_m95fa130e26f04a56.nextInt(3) - 1;
      double local13_16_m95fa130e26f04a56 = local8_7_m95fa130e26f04a56 >= 3
         ? local6_4_m95fa130e26f04a56.getDouble(2)
         : arg1_m95fa130e26f04a56.getZ()
            + (local3_1_m95fa130e26f04a56.nextDouble() - local3_1_m95fa130e26f04a56.nextDouble()) * this.getConfig().spawnRange()
            + 0.5;
      if (!arg0_m95fa130e26f04a56.noCollision(
         local7_5_m95fa130e26f04a56.get().getSpawnAABB(local9_10_m95fa130e26f04a56, local11_13_m95fa130e26f04a56, local13_16_m95fa130e26f04a56)
      )) {
         return Optional.empty();
      }

      Vec3 local15_18_m95fa130e26f04a56 = new Vec3(local9_10_m95fa130e26f04a56, local11_13_m95fa130e26f04a56, local13_16_m95fa130e26f04a56);
      if (!inLineOfSight(arg0_m95fa130e26f04a56, arg1_m95fa130e26f04a56.getCenter(), local15_18_m95fa130e26f04a56)) {
         return Optional.empty();
      }

      BlockPos local16_20_m95fa130e26f04a56 = BlockPos.containing(local15_18_m95fa130e26f04a56);
      if (!SpawnPlacements.checkSpawnRules(
         local7_5_m95fa130e26f04a56.get(),
         arg0_m95fa130e26f04a56,
         EntitySpawnReason.TRIAL_SPAWNER,
         local16_20_m95fa130e26f04a56,
         arg0_m95fa130e26f04a56.getRandom()
      )) {
         return Optional.empty();
      }

      if (local4_2_m95fa130e26f04a56.getCustomSpawnRules().isPresent()) {
         SpawnData.CustomSpawnRules local17_22_m95fa130e26f04a56 = local4_2_m95fa130e26f04a56.getCustomSpawnRules().get();
         if (!local17_22_m95fa130e26f04a56.isValidPosition(local16_20_m95fa130e26f04a56, arg0_m95fa130e26f04a56)) {
            return Optional.empty();
         }
      }

      Entity local17_24_m95fa130e26f04a56 = EntityType.loadEntityRecursive(
         local5_3_m95fa130e26f04a56,
         arg0_m95fa130e26f04a56,
         EntitySpawnReason.TRIAL_SPAWNER,
         arg4_md8cacb13564ab8e6 -> {
            arg4_md8cacb13564ab8e6.moveTo(
               local9_10_m95fa130e26f04a56, local11_13_m95fa130e26f04a56, local13_16_m95fa130e26f04a56, local3_1_m95fa130e26f04a56.nextFloat() * 360.0F, 0.0F
            );
            return arg4_md8cacb13564ab8e6;
         }
      );
      if (local17_24_m95fa130e26f04a56 == null) {
         return Optional.empty();
      }

      if (local17_24_m95fa130e26f04a56 instanceof Mob local18_26_m95fa130e26f04a56) {
         if (!local18_26_m95fa130e26f04a56.checkSpawnObstruction(arg0_m95fa130e26f04a56)) {
            return Optional.empty();
         }

         boolean local19_30_m95fa130e26f04a56 = local4_2_m95fa130e26f04a56.getEntityToSpawn().size() == 1
            && local4_2_m95fa130e26f04a56.getEntityToSpawn().contains("id", 8);
         if (local19_30_m95fa130e26f04a56) {
            local18_26_m95fa130e26f04a56.finalizeSpawn(
               arg0_m95fa130e26f04a56,
               arg0_m95fa130e26f04a56.getCurrentDifficultyAt(local18_26_m95fa130e26f04a56.blockPosition()),
               EntitySpawnReason.TRIAL_SPAWNER,
               null
            );
         }

         local18_26_m95fa130e26f04a56.setPersistenceRequired();
         local4_2_m95fa130e26f04a56.getEquipment().ifPresent(local18_26_m95fa130e26f04a56::equip);
      }

      if (!arg0_m95fa130e26f04a56.tryAddFreshEntityWithPassengers(local17_24_m95fa130e26f04a56)) {
         return Optional.empty();
      }

      TrialSpawner.FlameParticle local18_36_m95fa130e26f04a56 = this.isOminous ? TrialSpawner.FlameParticle.OMINOUS : TrialSpawner.FlameParticle.NORMAL;
      arg0_m95fa130e26f04a56.levelEvent(3011, arg1_m95fa130e26f04a56, local18_36_m95fa130e26f04a56.encode());
      arg0_m95fa130e26f04a56.levelEvent(3012, local16_20_m95fa130e26f04a56, local18_36_m95fa130e26f04a56.encode());
      arg0_m95fa130e26f04a56.gameEvent(local17_24_m95fa130e26f04a56, GameEvent.ENTITY_PLACE, local16_20_m95fa130e26f04a56);
      return Optional.of(local17_24_m95fa130e26f04a56.getUUID());
   }

   public static void addSpawnParticles(
      Level arg0_ma03d92844a12ca85, BlockPos arg1_ma03d92844a12ca85, RandomSource arg2_ma03d92844a12ca85, SimpleParticleType arg3_ma03d92844a12ca85
   ) {
      for (int local4_1_ma03d92844a12ca85 = 0; local4_1_ma03d92844a12ca85 < 20; local4_1_ma03d92844a12ca85++) {
         double local5_2_ma03d92844a12ca85 = arg1_ma03d92844a12ca85.getX() + 0.5 + (arg2_ma03d92844a12ca85.nextDouble() - 0.5) * 2.0;
         double local7_3_ma03d92844a12ca85 = arg1_ma03d92844a12ca85.getY() + 0.5 + (arg2_ma03d92844a12ca85.nextDouble() - 0.5) * 2.0;
         double local9_4_ma03d92844a12ca85 = arg1_ma03d92844a12ca85.getZ() + 0.5 + (arg2_ma03d92844a12ca85.nextDouble() - 0.5) * 2.0;
         arg0_ma03d92844a12ca85.addParticle(
            ParticleTypes.SMOKE, local5_2_ma03d92844a12ca85, local7_3_ma03d92844a12ca85, local9_4_ma03d92844a12ca85, 0.0, 0.0, 0.0
         );
         arg0_ma03d92844a12ca85.addParticle(
            arg3_ma03d92844a12ca85, local5_2_ma03d92844a12ca85, local7_3_ma03d92844a12ca85, local9_4_ma03d92844a12ca85, 0.0, 0.0, 0.0
         );
      }
   }

   public void removeOminous(ServerLevel arg0_m8977bcbfa8f3ae81, BlockPos arg1_m8977bcbfa8f3ae81) {
      arg0_m8977bcbfa8f3ae81.setBlock(
         arg1_m8977bcbfa8f3ae81, arg0_m8977bcbfa8f3ae81.getBlockState(arg1_m8977bcbfa8f3ae81).setValue(TrialSpawnerBlock.OMINOUS, false), 3
      );
      this.isOminous = false;
   }

   @Deprecated(forRemoval = true)
   @VisibleForTesting
   public void overridePeacefulAndMobSpawnRule() {
      this.overridePeacefulAndMobSpawnRule = true;
   }

   public Codec<TrialSpawner> codec() {
      return RecordCodecBuilder.create(
         arg0_m29d70fdcd26fa109 -> arg0_m29d70fdcd26fa109.group(
               TrialSpawnerConfig.CODEC
                  .optionalFieldOf("normal_config", Holder.direct(TrialSpawnerConfig.DEFAULT))
                  .forGetter(arg0_me428c637f971efdc -> arg0_me428c637f971efdc.normalConfig),
               TrialSpawnerConfig.CODEC
                  .optionalFieldOf("ominous_config", Holder.direct(TrialSpawnerConfig.DEFAULT))
                  .forGetter(arg0_mff3b7f95cdb3bc7a -> arg0_mff3b7f95cdb3bc7a.ominousConfig),
               TrialSpawnerData.MAP_CODEC.forGetter(TrialSpawner::getData),
               Codec.intRange(0, Integer.MAX_VALUE).optionalFieldOf("target_cooldown_length", 36000).forGetter(TrialSpawner::getTargetCooldownLength),
               Codec.intRange(1, 128).optionalFieldOf("required_player_range", 14).forGetter(TrialSpawner::getRequiredPlayerRange)
            )
            .apply(
               arg0_m29d70fdcd26fa109,
               (arg0_m6ee47f5ffc1cf072, arg1_m6ee47f5ffc1cf072, arg2_m6ee47f5ffc1cf072, arg3_m6ee47f5ffc1cf072, arg4_m6ee47f5ffc1cf072) -> new TrialSpawner(
                  arg0_m6ee47f5ffc1cf072,
                  arg1_m6ee47f5ffc1cf072,
                  arg2_m6ee47f5ffc1cf072,
                  arg3_m6ee47f5ffc1cf072,
                  arg4_m6ee47f5ffc1cf072,
                  this.stateAccessor,
                  this.playerDetector,
                  this.entitySelector
               )
            )
      );
   }

   @VisibleForTesting
   public TrialSpawnerConfig getNormalConfig() {
      return this.normalConfig.value();
   }

   public int getRequiredPlayerRange() {
      return this.requiredPlayerRange;
   }

   @VisibleForTesting
   public TrialSpawnerConfig getOminousConfig() {
      return this.ominousConfig.value();
   }

   public void ejectReward(ServerLevel arg0_m85baeaba4b461d87, BlockPos arg1_m85baeaba4b461d87, ResourceKey<LootTable> arg2_m85baeaba4b461d87) {
      LootTable local4_1_m85baeaba4b461d87 = arg0_m85baeaba4b461d87.getServer().reloadableRegistries().getLootTable(arg2_m85baeaba4b461d87);
      LootParams local5_2_m85baeaba4b461d87 = new LootParams.Builder(arg0_m85baeaba4b461d87).create(LootContextParamSets.EMPTY);
      ObjectArrayList<ItemStack> local6_3_m85baeaba4b461d87 = local4_1_m85baeaba4b461d87.getRandomItems(local5_2_m85baeaba4b461d87);
      if (!local6_3_m85baeaba4b461d87.isEmpty()) {
         for (ItemStack local8_5_m85baeaba4b461d87 : local6_3_m85baeaba4b461d87) {
            DefaultDispenseItemBehavior.spawnItem(
               arg0_m85baeaba4b461d87, local8_5_m85baeaba4b461d87, 2, Direction.UP, Vec3.atBottomCenterOf(arg1_m85baeaba4b461d87).relative(Direction.UP, 1.2)
            );
         }

         arg0_m85baeaba4b461d87.levelEvent(3014, arg1_m85baeaba4b461d87, 0);
      }
   }

   public TrialSpawner(
      TrialSpawner.StateAccessor arg0_mac7f2fce6bbfb842, PlayerDetector arg1_mac7f2fce6bbfb842, PlayerDetector.EntitySelector arg2_mac7f2fce6bbfb842
   ) {
      this(
         Holder.direct(TrialSpawnerConfig.DEFAULT),
         Holder.direct(TrialSpawnerConfig.DEFAULT),
         new TrialSpawnerData(),
         36000,
         14,
         arg0_mac7f2fce6bbfb842,
         arg1_mac7f2fce6bbfb842,
         arg2_mac7f2fce6bbfb842
      );
   }

   public static void addBecomeOminousParticles(Level arg0_ma99718cfa122909c, BlockPos arg1_ma99718cfa122909c, RandomSource arg2_ma99718cfa122909c) {
      for (int local3_1_ma99718cfa122909c = 0; local3_1_ma99718cfa122909c < 20; local3_1_ma99718cfa122909c++) {
         double local4_2_ma99718cfa122909c = arg1_ma99718cfa122909c.getX() + 0.5 + (arg2_ma99718cfa122909c.nextDouble() - 0.5) * 2.0;
         double local6_3_ma99718cfa122909c = arg1_ma99718cfa122909c.getY() + 0.5 + (arg2_ma99718cfa122909c.nextDouble() - 0.5) * 2.0;
         double local8_4_ma99718cfa122909c = arg1_ma99718cfa122909c.getZ() + 0.5 + (arg2_ma99718cfa122909c.nextDouble() - 0.5) * 2.0;
         double local10_5_ma99718cfa122909c = arg2_ma99718cfa122909c.nextGaussian() * 0.02;
         double local12_6_ma99718cfa122909c = arg2_ma99718cfa122909c.nextGaussian() * 0.02;
         double local14_7_ma99718cfa122909c = arg2_ma99718cfa122909c.nextGaussian() * 0.02;
         arg0_ma99718cfa122909c.addParticle(
            ParticleTypes.TRIAL_OMEN,
            local4_2_ma99718cfa122909c,
            local6_3_ma99718cfa122909c,
            local8_4_ma99718cfa122909c,
            local10_5_ma99718cfa122909c,
            local12_6_ma99718cfa122909c,
            local14_7_ma99718cfa122909c
         );
         arg0_ma99718cfa122909c.addParticle(
            ParticleTypes.SOUL_FIRE_FLAME,
            local4_2_ma99718cfa122909c,
            local6_3_ma99718cfa122909c,
            local8_4_ma99718cfa122909c,
            local10_5_ma99718cfa122909c,
            local12_6_ma99718cfa122909c,
            local14_7_ma99718cfa122909c
         );
      }
   }

   public enum FlameParticle {
      NORMAL(ParticleTypes.FLAME),
      OMINOUS(ParticleTypes.SOUL_FIRE_FLAME);

      public final SimpleParticleType particleType;

      FlameParticle(SimpleParticleType arg2_m8634be1f7498ffb0) {
         this.particleType = arg2_m8634be1f7498ffb0;
      }

      public static TrialSpawner.FlameParticle decode(int arg0_m739dfe8c58151008) {
         TrialSpawner.FlameParticle[] local1_1_m739dfe8c58151008 = values();
         return arg0_m739dfe8c58151008 <= local1_1_m739dfe8c58151008.length && arg0_m739dfe8c58151008 >= 0
            ? local1_1_m739dfe8c58151008[arg0_m739dfe8c58151008]
            : NORMAL;
      }

      public int encode() {
         return this.ordinal();
      }
   }

   public interface StateAccessor {
      void markUpdated();

      TrialSpawnerState getState();

      void setState(Level var1, TrialSpawnerState var2);
   }
}
