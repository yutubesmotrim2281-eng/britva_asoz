package net.minecraft.world.level.block.entity.trialspawner;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.OminousItemSpawner;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

public enum TrialSpawnerState implements StringRepresentable {
   INACTIVE("inactive", 0, TrialSpawnerState.ParticleEmission.NONE, -1.0, false),
   WAITING_FOR_PLAYERS("waiting_for_players", 4, TrialSpawnerState.ParticleEmission.SMALL_FLAMES, 200.0, true),
   ACTIVE("active", 8, TrialSpawnerState.ParticleEmission.FLAMES_AND_SMOKE, 1000.0, true),
   WAITING_FOR_REWARD_EJECTION("waiting_for_reward_ejection", 8, TrialSpawnerState.ParticleEmission.SMALL_FLAMES, -1.0, false),
   EJECTING_REWARD("ejecting_reward", 8, TrialSpawnerState.ParticleEmission.SMALL_FLAMES, -1.0, false),
   COOLDOWN("cooldown", 0, TrialSpawnerState.ParticleEmission.SMOKE_INSIDE_AND_TOP_FACE, -1.0, false);

   private static final float DELAY_BEFORE_EJECT_AFTER_KILLING_LAST_MOB = 40.0F;
   private static final int TIME_BETWEEN_EACH_EJECTION = Mth.floor(30.0F);
   private final String name;
   private final int lightLevel;
   private final double spinningMobSpeed;
   private final TrialSpawnerState.ParticleEmission particleEmission;
   private final boolean isCapableOfSpawning;

   TrialSpawnerState(
      String arg2_m01796fba3c05103a,
      int arg3_m01796fba3c05103a,
      TrialSpawnerState.ParticleEmission arg4_m01796fba3c05103a,
      double arg5_m01796fba3c05103a,
      boolean arg6_m01796fba3c05103a
   ) {
      this.name = arg2_m01796fba3c05103a;
      this.lightLevel = arg3_m01796fba3c05103a;
      this.particleEmission = arg4_m01796fba3c05103a;
      this.spinningMobSpeed = arg5_m01796fba3c05103a;
      this.isCapableOfSpawning = arg6_m01796fba3c05103a;
   }

   TrialSpawnerState tickAndGetNext(BlockPos arg0_m464ffb47f555c4ae, TrialSpawner arg1_m464ffb47f555c4ae, ServerLevel arg2_m464ffb47f555c4ae) {
      TrialSpawnerData local4_1_m464ffb47f555c4ae = arg1_m464ffb47f555c4ae.getData();
      TrialSpawnerConfig local5_2_m464ffb47f555c4ae = arg1_m464ffb47f555c4ae.getConfig();

      return switch (this) {
         case INACTIVE -> local4_1_m464ffb47f555c4ae.getOrCreateDisplayEntity(arg1_m464ffb47f555c4ae, arg2_m464ffb47f555c4ae, WAITING_FOR_PLAYERS) == null
            ? this
            : WAITING_FOR_PLAYERS;
         case WAITING_FOR_PLAYERS -> {
            if (!arg1_m464ffb47f555c4ae.canSpawnInLevel(arg2_m464ffb47f555c4ae)) {
               local4_1_m464ffb47f555c4ae.resetStatistics();
               yield this;
            } else if (!local4_1_m464ffb47f555c4ae.hasMobToSpawn(arg1_m464ffb47f555c4ae, arg2_m464ffb47f555c4ae.random)) {
               yield INACTIVE;
            } else {
               local4_1_m464ffb47f555c4ae.tryDetectPlayers(arg2_m464ffb47f555c4ae, arg0_m464ffb47f555c4ae, arg1_m464ffb47f555c4ae);
               yield local4_1_m464ffb47f555c4ae.detectedPlayers.isEmpty() ? this : ACTIVE;
            }
         }
         case ACTIVE -> {
            if (!arg1_m464ffb47f555c4ae.canSpawnInLevel(arg2_m464ffb47f555c4ae)) {
               local4_1_m464ffb47f555c4ae.resetStatistics();
               yield WAITING_FOR_PLAYERS;
            } else if (!local4_1_m464ffb47f555c4ae.hasMobToSpawn(arg1_m464ffb47f555c4ae, arg2_m464ffb47f555c4ae.random)) {
               yield INACTIVE;
            } else {
               int local6_13_m464ffb47f555c4ae = local4_1_m464ffb47f555c4ae.countAdditionalPlayers(arg0_m464ffb47f555c4ae);
               local4_1_m464ffb47f555c4ae.tryDetectPlayers(arg2_m464ffb47f555c4ae, arg0_m464ffb47f555c4ae, arg1_m464ffb47f555c4ae);
               if (arg1_m464ffb47f555c4ae.isOminous()) {
                  this.spawnOminousOminousItemSpawner(arg2_m464ffb47f555c4ae, arg0_m464ffb47f555c4ae, arg1_m464ffb47f555c4ae);
               }

               if (local4_1_m464ffb47f555c4ae.hasFinishedSpawningAllMobs(local5_2_m464ffb47f555c4ae, local6_13_m464ffb47f555c4ae)) {
                  if (local4_1_m464ffb47f555c4ae.haveAllCurrentMobsDied()) {
                     local4_1_m464ffb47f555c4ae.cooldownEndsAt = arg2_m464ffb47f555c4ae.getGameTime() + arg1_m464ffb47f555c4ae.getTargetCooldownLength();
                     local4_1_m464ffb47f555c4ae.totalMobsSpawned = 0;
                     local4_1_m464ffb47f555c4ae.nextMobSpawnsAt = 0L;
                     yield WAITING_FOR_REWARD_EJECTION;
                  }
               } else if (local4_1_m464ffb47f555c4ae.isReadyToSpawnNextMob(arg2_m464ffb47f555c4ae, local5_2_m464ffb47f555c4ae, local6_13_m464ffb47f555c4ae)) {
                  arg1_m464ffb47f555c4ae.spawnMob(arg2_m464ffb47f555c4ae, arg0_m464ffb47f555c4ae).ifPresent(arg4_md1de6ca5c1ef413c -> {
                     local4_1_m464ffb47f555c4ae.currentMobs.add(arg4_md1de6ca5c1ef413c);
                     local4_1_m464ffb47f555c4ae.totalMobsSpawned++;
                     local4_1_m464ffb47f555c4ae.nextMobSpawnsAt = arg2_m464ffb47f555c4ae.getGameTime() + local5_2_m464ffb47f555c4ae.ticksBetweenSpawn();
                     local5_2_m464ffb47f555c4ae.spawnPotentialsDefinition().getRandom(arg2_m464ffb47f555c4ae.getRandom()).ifPresent(arg2_m10e61dd550ba8e58 -> {
                        local4_1_m464ffb47f555c4ae.nextSpawnData = Optional.of(arg2_m10e61dd550ba8e58.data());
                        arg1_m464ffb47f555c4ae.markUpdated();
                     });
                  });
               }

               yield this;
            }
         }
         case WAITING_FOR_REWARD_EJECTION -> {
            if (local4_1_m464ffb47f555c4ae.isReadyToOpenShutter(arg2_m464ffb47f555c4ae, 40.0F, arg1_m464ffb47f555c4ae.getTargetCooldownLength())) {
               arg2_m464ffb47f555c4ae.playSound(null, arg0_m464ffb47f555c4ae, SoundEvents.TRIAL_SPAWNER_OPEN_SHUTTER, SoundSource.BLOCKS);
               yield EJECTING_REWARD;
            } else {
               yield this;
            }
         }
         case EJECTING_REWARD -> {
            if (!local4_1_m464ffb47f555c4ae.isReadyToEjectItems(
               arg2_m464ffb47f555c4ae, TIME_BETWEEN_EACH_EJECTION, arg1_m464ffb47f555c4ae.getTargetCooldownLength()
            )) {
               yield this;
            } else if (local4_1_m464ffb47f555c4ae.detectedPlayers.isEmpty()) {
               arg2_m464ffb47f555c4ae.playSound(null, arg0_m464ffb47f555c4ae, SoundEvents.TRIAL_SPAWNER_CLOSE_SHUTTER, SoundSource.BLOCKS);
               local4_1_m464ffb47f555c4ae.ejectingLootTable = Optional.empty();
               yield COOLDOWN;
            } else {
               if (local4_1_m464ffb47f555c4ae.ejectingLootTable.isEmpty()) {
                  local4_1_m464ffb47f555c4ae.ejectingLootTable = local5_2_m464ffb47f555c4ae.lootTablesToEject()
                     .getRandomValue(arg2_m464ffb47f555c4ae.getRandom());
               }

               local4_1_m464ffb47f555c4ae.ejectingLootTable
                  .ifPresent(
                     arg3_meec2a54a1b7a5b5c -> arg1_m464ffb47f555c4ae.ejectReward(
                        arg2_m464ffb47f555c4ae, arg0_m464ffb47f555c4ae, (ResourceKey<LootTable>)arg3_meec2a54a1b7a5b5c
                     )
                  );
               local4_1_m464ffb47f555c4ae.detectedPlayers.remove(local4_1_m464ffb47f555c4ae.detectedPlayers.iterator().next());
               yield this;
            }
         }
         case COOLDOWN -> {
            local4_1_m464ffb47f555c4ae.tryDetectPlayers(arg2_m464ffb47f555c4ae, arg0_m464ffb47f555c4ae, arg1_m464ffb47f555c4ae);
            if (!local4_1_m464ffb47f555c4ae.detectedPlayers.isEmpty()) {
               local4_1_m464ffb47f555c4ae.totalMobsSpawned = 0;
               local4_1_m464ffb47f555c4ae.nextMobSpawnsAt = 0L;
               yield ACTIVE;
            } else if (local4_1_m464ffb47f555c4ae.isCooldownFinished(arg2_m464ffb47f555c4ae)) {
               arg1_m464ffb47f555c4ae.removeOminous(arg2_m464ffb47f555c4ae, arg0_m464ffb47f555c4ae);
               local4_1_m464ffb47f555c4ae.reset();
               yield WAITING_FOR_PLAYERS;
            } else {
               yield this;
            }
         }
      };
   }

   private void spawnOminousOminousItemSpawner(ServerLevel arg0_m69b326995ad3b992, BlockPos arg1_m69b326995ad3b992, TrialSpawner arg2_m69b326995ad3b992) {
      TrialSpawnerData local4_1_m69b326995ad3b992 = arg2_m69b326995ad3b992.getData();
      TrialSpawnerConfig local5_2_m69b326995ad3b992 = arg2_m69b326995ad3b992.getConfig();
      ItemStack local6_3_m69b326995ad3b992 = local4_1_m69b326995ad3b992.getDispensingItems(
            arg0_m69b326995ad3b992, local5_2_m69b326995ad3b992, arg1_m69b326995ad3b992
         )
         .getRandomValue(arg0_m69b326995ad3b992.random)
         .orElse(ItemStack.EMPTY);
      if (!local6_3_m69b326995ad3b992.isEmpty() && this.timeToSpawnItemSpawner(arg0_m69b326995ad3b992, local4_1_m69b326995ad3b992)) {
         calculatePositionToSpawnSpawner(arg0_m69b326995ad3b992, arg1_m69b326995ad3b992, arg2_m69b326995ad3b992, local4_1_m69b326995ad3b992)
            .ifPresent(
               arg4_m4a7aa92ce0ed7859 -> {
                  OminousItemSpawner local5_1_m4a7aa92ce0ed7859 = OminousItemSpawner.create(arg0_m69b326995ad3b992, local6_3_m69b326995ad3b992);
                  local5_1_m4a7aa92ce0ed7859.moveTo(arg4_m4a7aa92ce0ed7859);
                  arg0_m69b326995ad3b992.addFreshEntity(local5_1_m4a7aa92ce0ed7859);
                  float local6_2_m4a7aa92ce0ed7859 = (arg0_m69b326995ad3b992.getRandom().nextFloat() - arg0_m69b326995ad3b992.getRandom().nextFloat()) * 0.2F
                     + 1.0F;
                  arg0_m69b326995ad3b992.playSound(
                     (Player)null,
                     BlockPos.containing(arg4_m4a7aa92ce0ed7859),
                     SoundEvents.TRIAL_SPAWNER_SPAWN_ITEM_BEGIN,
                     SoundSource.BLOCKS,
                     1.0F,
                     local6_2_m4a7aa92ce0ed7859
                  );
                  local4_1_m69b326995ad3b992.cooldownEndsAt = arg0_m69b326995ad3b992.getGameTime()
                     + arg2_m69b326995ad3b992.getOminousConfig().ticksBetweenItemSpawners();
               }
            );
      }
   }

   private static Optional<Vec3> calculatePositionToSpawnSpawner(
      ServerLevel arg0_m8e5faf6c3257f709, BlockPos arg1_m8e5faf6c3257f709, TrialSpawner arg2_m8e5faf6c3257f709, TrialSpawnerData arg3_m8e5faf6c3257f709
   ) {
      List<Player> local4_1_m8e5faf6c3257f709 = arg3_m8e5faf6c3257f709.detectedPlayers
         .stream()
         .map(arg0_m8e5faf6c3257f709::getPlayerByUUID)
         .filter(Objects::nonNull)
         .filter(
            arg2_m0cc42476c6eb5f45 -> !arg2_m0cc42476c6eb5f45.isCreative()
               && !arg2_m0cc42476c6eb5f45.isSpectator()
               && arg2_m0cc42476c6eb5f45.isAlive()
               && arg2_m0cc42476c6eb5f45.distanceToSqr(arg1_m8e5faf6c3257f709.getCenter()) <= Mth.square(arg2_m8e5faf6c3257f709.getRequiredPlayerRange())
         )
         .toList();
      if (local4_1_m8e5faf6c3257f709.isEmpty()) {
         return Optional.empty();
      }

      Entity local5_3_m8e5faf6c3257f709 = selectEntityToSpawnItemAbove(
         local4_1_m8e5faf6c3257f709, arg3_m8e5faf6c3257f709.currentMobs, arg2_m8e5faf6c3257f709, arg1_m8e5faf6c3257f709, arg0_m8e5faf6c3257f709
      );
      return local5_3_m8e5faf6c3257f709 == null ? Optional.empty() : calculatePositionAbove(local5_3_m8e5faf6c3257f709, arg0_m8e5faf6c3257f709);
   }

   private static Optional<Vec3> calculatePositionAbove(Entity arg0_m9f0edefa189a2d9a, ServerLevel arg1_m9f0edefa189a2d9a) {
      Vec3 local2_1_m9f0edefa189a2d9a = arg0_m9f0edefa189a2d9a.position();
      Vec3 local3_2_m9f0edefa189a2d9a = local2_1_m9f0edefa189a2d9a.relative(
         Direction.UP, arg0_m9f0edefa189a2d9a.getBbHeight() + 2.0F + arg1_m9f0edefa189a2d9a.random.nextInt(4)
      );
      BlockHitResult local4_3_m9f0edefa189a2d9a = arg1_m9f0edefa189a2d9a.clip(
         new ClipContext(local2_1_m9f0edefa189a2d9a, local3_2_m9f0edefa189a2d9a, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, CollisionContext.empty())
      );
      Vec3 local5_4_m9f0edefa189a2d9a = local4_3_m9f0edefa189a2d9a.getBlockPos().getCenter().relative(Direction.DOWN, 1.0);
      BlockPos local6_5_m9f0edefa189a2d9a = BlockPos.containing(local5_4_m9f0edefa189a2d9a);
      return !arg1_m9f0edefa189a2d9a.getBlockState(local6_5_m9f0edefa189a2d9a).getCollisionShape(arg1_m9f0edefa189a2d9a, local6_5_m9f0edefa189a2d9a).isEmpty()
         ? Optional.empty()
         : Optional.of(local5_4_m9f0edefa189a2d9a);
   }

   @Nullable
   private static Entity selectEntityToSpawnItemAbove(
      List<Player> arg0_ma05ef1df3194f0a1,
      Set<UUID> arg1_ma05ef1df3194f0a1,
      TrialSpawner arg2_ma05ef1df3194f0a1,
      BlockPos arg3_ma05ef1df3194f0a1,
      ServerLevel arg4_ma05ef1df3194f0a1
   ) {
      Stream<Entity> local5_1_ma05ef1df3194f0a1 = arg1_ma05ef1df3194f0a1.stream()
         .map(arg4_ma05ef1df3194f0a1::getEntity)
         .filter(Objects::nonNull)
         .filter(
            arg2_m5bc2b4af11f15fc0 -> arg2_m5bc2b4af11f15fc0.isAlive()
               && arg2_m5bc2b4af11f15fc0.distanceToSqr(arg3_ma05ef1df3194f0a1.getCenter()) <= Mth.square(arg2_ma05ef1df3194f0a1.getRequiredPlayerRange())
         );
      List<? extends Entity> local6_4_ma05ef1df3194f0a1 = arg4_ma05ef1df3194f0a1.random.nextBoolean()
         ? local5_1_ma05ef1df3194f0a1.toList()
         : arg0_ma05ef1df3194f0a1;
      if (local6_4_ma05ef1df3194f0a1.isEmpty()) {
         return null;
      } else {
         return local6_4_ma05ef1df3194f0a1.size() == 1
            ? local6_4_ma05ef1df3194f0a1.getFirst()
            : Util.getRandom(local6_4_ma05ef1df3194f0a1, arg4_ma05ef1df3194f0a1.random);
      }
   }

   private boolean timeToSpawnItemSpawner(ServerLevel arg0_mce43241378ee824c, TrialSpawnerData arg1_mce43241378ee824c) {
      return arg0_mce43241378ee824c.getGameTime() >= arg1_mce43241378ee824c.cooldownEndsAt;
   }

   public int lightLevel() {
      return this.lightLevel;
   }

   public double spinningMobSpeed() {
      return this.spinningMobSpeed;
   }

   public boolean hasSpinningMob() {
      return this.spinningMobSpeed >= 0.0;
   }

   public boolean isCapableOfSpawning() {
      return this.isCapableOfSpawning;
   }

   public void emitParticles(Level arg0_m0dc155d643e45ee8, BlockPos arg1_m0dc155d643e45ee8, boolean arg2_m0dc155d643e45ee8) {
      this.particleEmission.emit(arg0_m0dc155d643e45ee8, arg0_m0dc155d643e45ee8.getRandom(), arg1_m0dc155d643e45ee8, arg2_m0dc155d643e45ee8);
   }

   @Override
   public String getSerializedName() {
      return this.name;
   }

   static class LightLevel {
      private static final int UNLIT = 0;
      private static final int HALF_LIT = 4;
      private static final int LIT = 8;

      private LightLevel() {
      }
   }

   interface ParticleEmission {
      TrialSpawnerState.ParticleEmission NONE = (arg0_m80e2eb8fbef1ab3a, arg1_m80e2eb8fbef1ab3a, arg2_m80e2eb8fbef1ab3a, arg3_m80e2eb8fbef1ab3a) -> {};
      TrialSpawnerState.ParticleEmission SMALL_FLAMES = (arg0_m29cafa9786c326f0, arg1_m29cafa9786c326f0, arg2_m29cafa9786c326f0, arg3_m29cafa9786c326f0) -> {
         if (arg1_m29cafa9786c326f0.nextInt(2) == 0) {
            Vec3 local4_1_m29cafa9786c326f0 = arg2_m29cafa9786c326f0.getCenter().offsetRandom(arg1_m29cafa9786c326f0, 0.9F);
            addParticle(arg3_m29cafa9786c326f0 ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.SMALL_FLAME, local4_1_m29cafa9786c326f0, arg0_m29cafa9786c326f0);
         }
      };
      TrialSpawnerState.ParticleEmission FLAMES_AND_SMOKE = (arg0_ma6181d632cad60c4, arg1_ma6181d632cad60c4, arg2_ma6181d632cad60c4, arg3_ma6181d632cad60c4) -> {
         Vec3 local4_1_ma6181d632cad60c4 = arg2_ma6181d632cad60c4.getCenter().offsetRandom(arg1_ma6181d632cad60c4, 1.0F);
         addParticle(ParticleTypes.SMOKE, local4_1_ma6181d632cad60c4, arg0_ma6181d632cad60c4);
         addParticle(arg3_ma6181d632cad60c4 ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME, local4_1_ma6181d632cad60c4, arg0_ma6181d632cad60c4);
      };
      TrialSpawnerState.ParticleEmission SMOKE_INSIDE_AND_TOP_FACE = (arg0_mf46a3778727f9314, arg1_mf46a3778727f9314, arg2_mf46a3778727f9314, arg3_mf46a3778727f9314) -> {
         Vec3 local4_1_mf46a3778727f9314 = arg2_mf46a3778727f9314.getCenter().offsetRandom(arg1_mf46a3778727f9314, 0.9F);
         if (arg1_mf46a3778727f9314.nextInt(3) == 0) {
            addParticle(ParticleTypes.SMOKE, local4_1_mf46a3778727f9314, arg0_mf46a3778727f9314);
         }

         if (arg0_mf46a3778727f9314.getGameTime() % 20L == 0L) {
            Vec3 local5_3_mf46a3778727f9314 = arg2_mf46a3778727f9314.getCenter().add(0.0, 0.5, 0.0);
            int local6_4_mf46a3778727f9314 = arg0_mf46a3778727f9314.getRandom().nextInt(4) + 20;

            for (int local7_5_mf46a3778727f9314 = 0; local7_5_mf46a3778727f9314 < local6_4_mf46a3778727f9314; local7_5_mf46a3778727f9314++) {
               addParticle(ParticleTypes.SMOKE, local5_3_mf46a3778727f9314, arg0_mf46a3778727f9314);
            }
         }
      };

      private static void addParticle(SimpleParticleType arg0_m058618b817980aa7, Vec3 arg1_m058618b817980aa7, Level arg2_m058618b817980aa7) {
         arg2_m058618b817980aa7.addParticle(
            arg0_m058618b817980aa7, arg1_m058618b817980aa7.x(), arg1_m058618b817980aa7.y(), arg1_m058618b817980aa7.z(), 0.0, 0.0, 0.0
         );
      }

      void emit(Level var1, RandomSource var2, BlockPos var3, boolean var4);
   }

   static class SpinningMob {
      private static final double NONE = -1.0;
      private static final double SLOW = 200.0;
      private static final double FAST = 1000.0;

      private SpinningMob() {
      }
   }
}
