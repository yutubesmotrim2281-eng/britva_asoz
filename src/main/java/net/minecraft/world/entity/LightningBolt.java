package net.minecraft.world.entity;

import com.google.common.collect.Sets;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightningRodBlock;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class LightningBolt extends Entity {
   private static final int START_LIFE = 2;
   private static final double DAMAGE_RADIUS = 3.0;
   private static final double DETECTION_RADIUS = 15.0;
   private int life;
   public long seed;
   private int flashes;
   private boolean visualOnly;
   @Nullable
   private ServerPlayer cause;
   private final Set<Entity> hitEntities = Sets.newHashSet();
   private int blocksSetOnFire;

   private void powerLightningRod() {
      BlockPos local1_1_m524a6d0eee1ca5b5 = this.getStrikePosition();
      BlockState local2_2_m524a6d0eee1ca5b5 = this.level().getBlockState(local1_1_m524a6d0eee1ca5b5);
      if (local2_2_m524a6d0eee1ca5b5.is(Blocks.LIGHTNING_ROD)) {
         ((LightningRodBlock)local2_2_m524a6d0eee1ca5b5.getBlock()).onLightningStrike(local2_2_m524a6d0eee1ca5b5, this.level(), local1_1_m524a6d0eee1ca5b5);
      }
   }

   @Override
   public void tick() {
      super.tick();
      if (this.life == 2) {
         if (this.level().isClientSide()) {
            this.level()
               .playLocalSound(
                  this.getX(),
                  this.getY(),
                  this.getZ(),
                  SoundEvents.LIGHTNING_BOLT_THUNDER,
                  SoundSource.WEATHER,
                  10000.0F,
                  0.8F + this.random.nextFloat() * 0.2F,
                  false
               );
            this.level()
               .playLocalSound(
                  this.getX(),
                  this.getY(),
                  this.getZ(),
                  SoundEvents.LIGHTNING_BOLT_IMPACT,
                  SoundSource.WEATHER,
                  2.0F,
                  0.5F + this.random.nextFloat() * 0.2F,
                  false
               );
         } else {
            Difficulty local1_2_m4587abcb21841f22 = this.level().getDifficulty();
            if (local1_2_m4587abcb21841f22 == Difficulty.NORMAL || local1_2_m4587abcb21841f22 == Difficulty.HARD) {
               this.spawnFire(4);
            }

            this.powerLightningRod();
            clearCopperOnLightningStrike(this.level(), this.getStrikePosition());
            this.gameEvent(GameEvent.LIGHTNING_STRIKE);
         }
      }

      this.life--;
      if (this.life < 0) {
         if (this.flashes == 0) {
            if (this.level() instanceof ServerLevel) {
               List<Entity> local1_6_m4587abcb21841f22 = this.level()
                  .getEntities(
                     this,
                     new AABB(this.getX() - 15.0, this.getY() - 15.0, this.getZ() - 15.0, this.getX() + 15.0, this.getY() + 6.0 + 15.0, this.getZ() + 15.0),
                     arg0_mccf3631cdf35dabf -> arg0_mccf3631cdf35dabf.isAlive() && !this.hitEntities.contains(arg0_mccf3631cdf35dabf)
                  );

               for (ServerPlayer local3_8_m4587abcb21841f22 : ((ServerLevel)this.level())
                  .getPlayers(arg0_m10daffc9f3173a0a -> arg0_m10daffc9f3173a0a.distanceTo(this) < 256.0F)) {
                  CriteriaTriggers.LIGHTNING_STRIKE.trigger(local3_8_m4587abcb21841f22, this, local1_6_m4587abcb21841f22);
               }
            }

            this.discard();
         } else if (this.life < -this.random.nextInt(10)) {
            this.flashes--;
            this.life = 1;
            this.seed = this.random.nextLong();
            this.spawnFire(0);
         }
      }

      if (this.life >= 0) {
         if (!(this.level() instanceof ServerLevel)) {
            this.level().setSkyFlashTime(2);
         } else if (!this.visualOnly) {
            List<Entity> local1_14_m4587abcb21841f22 = this.level()
               .getEntities(
                  this,
                  new AABB(this.getX() - 3.0, this.getY() - 3.0, this.getZ() - 3.0, this.getX() + 3.0, this.getY() + 6.0 + 3.0, this.getZ() + 3.0),
                  Entity::isAlive
               );

            for (Entity local3_16_m4587abcb21841f22 : local1_14_m4587abcb21841f22) {
               local3_16_m4587abcb21841f22.thunderHit((ServerLevel)this.level(), this);
            }

            this.hitEntities.addAll(local1_14_m4587abcb21841f22);
            if (this.cause != null) {
               CriteriaTriggers.CHANNELED_LIGHTNING.trigger(this.cause, local1_14_m4587abcb21841f22);
            }
         }
      }
   }

   @Override
   public SoundSource getSoundSource() {
      return SoundSource.WEATHER;
   }

   @Override
   public final boolean hurtServer(ServerLevel arg0_m30546afb5909a3d0, DamageSource arg1_m30546afb5909a3d0, float arg2_m30546afb5909a3d0) {
      return false;
   }

   private void spawnFire(int arg0_m95f661688ff90b4f) {
      if (!this.visualOnly
         && this.level() instanceof ServerLevel local2_1_m95f661688ff90b4f
         && local2_1_m95f661688ff90b4f.getGameRules().getBoolean(GameRules.RULE_DOFIRETICK)) {
         BlockPos local3_2_m95f661688ff90b4f = this.blockPosition();
         BlockState local4_3_m95f661688ff90b4f = BaseFireBlock.getState(this.level(), local3_2_m95f661688ff90b4f);
         if (this.level().getBlockState(local3_2_m95f661688ff90b4f).isAir() && local4_3_m95f661688ff90b4f.canSurvive(this.level(), local3_2_m95f661688ff90b4f)) {
            this.level().setBlockAndUpdate(local3_2_m95f661688ff90b4f, local4_3_m95f661688ff90b4f);
            this.blocksSetOnFire++;
         }

         for (int local5_5_m95f661688ff90b4f = 0; local5_5_m95f661688ff90b4f < arg0_m95f661688ff90b4f; local5_5_m95f661688ff90b4f++) {
            BlockPos local6_6_m95f661688ff90b4f = local3_2_m95f661688ff90b4f.offset(
               this.random.nextInt(3) - 1, this.random.nextInt(3) - 1, this.random.nextInt(3) - 1
            );
            local4_3_m95f661688ff90b4f = BaseFireBlock.getState(this.level(), local6_6_m95f661688ff90b4f);
            if (this.level().getBlockState(local6_6_m95f661688ff90b4f).isAir()
               && local4_3_m95f661688ff90b4f.canSurvive(this.level(), local6_6_m95f661688ff90b4f)) {
               this.level().setBlockAndUpdate(local6_6_m95f661688ff90b4f, local4_3_m95f661688ff90b4f);
               this.blocksSetOnFire++;
            }
         }
      }
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m4ecae787d0643146) {
   }

   private BlockPos getStrikePosition() {
      Vec3 local1_1_m1d3f55cdfbc06919 = this.position();
      return BlockPos.containing(local1_1_m1d3f55cdfbc06919.x, local1_1_m1d3f55cdfbc06919.y - 1.0E-6, local1_1_m1d3f55cdfbc06919.z);
   }

   private static void randomWalkCleaningCopper(
      Level arg0_m8a713eb4fb4e9ab0, BlockPos arg1_m8a713eb4fb4e9ab0, BlockPos.MutableBlockPos arg2_m8a713eb4fb4e9ab0, int arg3_m8a713eb4fb4e9ab0
   ) {
      arg2_m8a713eb4fb4e9ab0.set(arg1_m8a713eb4fb4e9ab0);

      for (int local4_1_m8a713eb4fb4e9ab0 = 0; local4_1_m8a713eb4fb4e9ab0 < arg3_m8a713eb4fb4e9ab0; local4_1_m8a713eb4fb4e9ab0++) {
         Optional<BlockPos> local5_2_m8a713eb4fb4e9ab0 = randomStepCleaningCopper(arg0_m8a713eb4fb4e9ab0, arg2_m8a713eb4fb4e9ab0);
         if (local5_2_m8a713eb4fb4e9ab0.isEmpty()) {
            break;
         }

         arg2_m8a713eb4fb4e9ab0.set(local5_2_m8a713eb4fb4e9ab0.get());
      }
   }

   public void setVisualOnly(boolean arg0_m2cb92b399f89c289) {
      this.visualOnly = arg0_m2cb92b399f89c289;
   }

   public LightningBolt(EntityType<? extends LightningBolt> arg0_mf82935f3117a5c8f, Level arg1_mf82935f3117a5c8f) {
      super(arg0_mf82935f3117a5c8f, arg1_mf82935f3117a5c8f);
      this.life = 2;
      this.seed = this.random.nextLong();
      this.flashes = this.random.nextInt(3) + 1;
   }

   private static Optional<BlockPos> randomStepCleaningCopper(Level arg0_m436803daa061425b, BlockPos arg1_m436803daa061425b) {
      for (BlockPos local3_2_m436803daa061425b : BlockPos.randomInCube(arg0_m436803daa061425b.random, 10, arg1_m436803daa061425b, 1)) {
         BlockState local4_3_m436803daa061425b = arg0_m436803daa061425b.getBlockState(local3_2_m436803daa061425b);
         if (local4_3_m436803daa061425b.getBlock() instanceof WeatheringCopper) {
            WeatheringCopper.getPrevious(local4_3_m436803daa061425b)
               .ifPresent(arg2_mf3e27e623329122a -> arg0_m436803daa061425b.setBlockAndUpdate(local3_2_m436803daa061425b, arg2_mf3e27e623329122a));
            arg0_m436803daa061425b.levelEvent(3002, local3_2_m436803daa061425b, -1);
            return Optional.of(local3_2_m436803daa061425b);
         }
      }

      return Optional.empty();
   }

   public int getBlocksSetOnFire() {
      return this.blocksSetOnFire;
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag arg0_mf0f0c68d58288a44) {
   }

   @Override
   public boolean shouldRenderAtSqrDistance(double arg0_m203f200785f01b30) {
      double local3_1_m203f200785f01b30 = 64.0 * getViewScale();
      return arg0_m203f200785f01b30 < local3_1_m203f200785f01b30 * local3_1_m203f200785f01b30;
   }

   public Stream<Entity> getHitEntities() {
      return this.hitEntities.stream().filter(Entity::isAlive);
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag arg0_m1d7674d9b9671644) {
   }

   @Nullable
   public ServerPlayer getCause() {
      return this.cause;
   }

   public void setCause(@Nullable ServerPlayer arg0_ma19e3e51f830ae7a) {
      this.cause = arg0_ma19e3e51f830ae7a;
   }

   private static void clearCopperOnLightningStrike(Level arg0_mdde42e395041c3eb, BlockPos arg1_mdde42e395041c3eb) {
      BlockState local2_1_mdde42e395041c3eb = arg0_mdde42e395041c3eb.getBlockState(arg1_mdde42e395041c3eb);
      BlockPos local3_2_mdde42e395041c3eb;
      BlockState local4_3_mdde42e395041c3eb;
      if (local2_1_mdde42e395041c3eb.is(Blocks.LIGHTNING_ROD)) {
         local3_2_mdde42e395041c3eb = arg1_mdde42e395041c3eb.relative(local2_1_mdde42e395041c3eb.getValue(LightningRodBlock.FACING).getOpposite());
         local4_3_mdde42e395041c3eb = arg0_mdde42e395041c3eb.getBlockState(local3_2_mdde42e395041c3eb);
      } else {
         local3_2_mdde42e395041c3eb = arg1_mdde42e395041c3eb;
         local4_3_mdde42e395041c3eb = local2_1_mdde42e395041c3eb;
      }

      if (local4_3_mdde42e395041c3eb.getBlock() instanceof WeatheringCopper) {
         arg0_mdde42e395041c3eb.setBlockAndUpdate(
            local3_2_mdde42e395041c3eb, WeatheringCopper.getFirst(arg0_mdde42e395041c3eb.getBlockState(local3_2_mdde42e395041c3eb))
         );
         BlockPos.MutableBlockPos local5_7_mdde42e395041c3eb = arg1_mdde42e395041c3eb.mutable();
         int local6_8_mdde42e395041c3eb = arg0_mdde42e395041c3eb.random.nextInt(3) + 3;

         for (int local7_9_mdde42e395041c3eb = 0; local7_9_mdde42e395041c3eb < local6_8_mdde42e395041c3eb; local7_9_mdde42e395041c3eb++) {
            int local8_10_mdde42e395041c3eb = arg0_mdde42e395041c3eb.random.nextInt(8) + 1;
            randomWalkCleaningCopper(arg0_mdde42e395041c3eb, local3_2_mdde42e395041c3eb, local5_7_mdde42e395041c3eb, local8_10_mdde42e395041c3eb);
         }
      }
   }
}
