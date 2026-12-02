package net.minecraft.world.entity;

import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.OldUsersConverter;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.scores.PlayerTeam;

public abstract class TamableAnimal extends Animal implements OwnableEntity {
   public static final int TELEPORT_WHEN_DISTANCE_IS_SQ = 144;
   private static final int MIN_HORIZONTAL_DISTANCE_FROM_TARGET_AFTER_TELEPORTING = 2;
   private static final int MAX_HORIZONTAL_DISTANCE_FROM_TARGET_AFTER_TELEPORTING = 3;
   private static final int MAX_VERTICAL_DISTANCE_FROM_TARGET_AFTER_TELEPORTING = 1;
   protected static final EntityDataAccessor<Byte> DATA_FLAGS_ID = SynchedEntityData.defineId(TamableAnimal.class, EntityDataSerializers.BYTE);
   protected static final EntityDataAccessor<Optional<UUID>> DATA_OWNERUUID_ID = SynchedEntityData.defineId(
      TamableAnimal.class, EntityDataSerializers.OPTIONAL_UUID
   );
   private boolean orderedToSit;

   @Override
   public void handleEntityEvent(byte arg0_m04554dee7dfca5b3) {
      if (arg0_m04554dee7dfca5b3 == 7) {
         this.spawnTamingParticles(true);
      } else if (arg0_m04554dee7dfca5b3 == 6) {
         this.spawnTamingParticles(false);
      } else {
         super.handleEntityEvent(arg0_m04554dee7dfca5b3);
      }
   }

   private boolean canTeleportTo(BlockPos arg0_m9f5c377516ff0a46) {
      PathType local2_1_m9f5c377516ff0a46 = WalkNodeEvaluator.getPathTypeStatic(this, arg0_m9f5c377516ff0a46);
      if (local2_1_m9f5c377516ff0a46 != PathType.WALKABLE) {
         return false;
      }

      BlockState local3_3_m9f5c377516ff0a46 = this.level().getBlockState(arg0_m9f5c377516ff0a46.below());
      if (!this.canFlyToOwner() && local3_3_m9f5c377516ff0a46.getBlock() instanceof LeavesBlock) {
         return false;
      }

      BlockPos local4_5_m9f5c377516ff0a46 = arg0_m9f5c377516ff0a46.subtract(this.blockPosition());
      return this.level().noCollision(this, this.getBoundingBox().move(local4_5_m9f5c377516ff0a46));
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m9bed79083a162a3c) {
      super.addAdditionalSaveData(arg0_m9bed79083a162a3c);
      if (this.getOwnerUUID() != null) {
         arg0_m9bed79083a162a3c.putUUID("Owner", this.getOwnerUUID());
      }

      arg0_m9bed79083a162a3c.putBoolean("Sitting", this.orderedToSit);
   }

   @Override
   public boolean handleLeashAtDistance(Entity arg0_m014b535b2a773b0a, float arg1_m014b535b2a773b0a) {
      if (this.isInSittingPose()) {
         if (arg1_m014b535b2a773b0a > 10.0F) {
            this.dropLeash();
         }

         return false;
      } else {
         return super.handleLeashAtDistance(arg0_m014b535b2a773b0a, arg1_m014b535b2a773b0a);
      }
   }

   public boolean isOwnedBy(LivingEntity arg0_m0b85dde37513f25a) {
      return arg0_m0b85dde37513f25a == this.getOwner();
   }

   public boolean wantsToAttack(LivingEntity arg0_m5ac21794038e38e9, LivingEntity arg1_m5ac21794038e38e9) {
      return true;
   }

   public void setInSittingPose(boolean arg0_m5470d4e6e625a1aa) {
      byte local2_1_m5470d4e6e625a1aa = this.entityData.get(DATA_FLAGS_ID);
      if (arg0_m5470d4e6e625a1aa) {
         this.entityData.set(DATA_FLAGS_ID, (byte)(local2_1_m5470d4e6e625a1aa | 1));
      } else {
         this.entityData.set(DATA_FLAGS_ID, (byte)(local2_1_m5470d4e6e625a1aa & -2));
      }
   }

   protected void spawnTamingParticles(boolean arg0_m06505618a9d51fac) {
      ParticleOptions local2_1_m06505618a9d51fac = ParticleTypes.HEART;
      if (!arg0_m06505618a9d51fac) {
         local2_1_m06505618a9d51fac = ParticleTypes.SMOKE;
      }

      for (int local3_3_m06505618a9d51fac = 0; local3_3_m06505618a9d51fac < 7; local3_3_m06505618a9d51fac++) {
         double local4_4_m06505618a9d51fac = this.random.nextGaussian() * 0.02;
         double local6_5_m06505618a9d51fac = this.random.nextGaussian() * 0.02;
         double local8_6_m06505618a9d51fac = this.random.nextGaussian() * 0.02;
         this.level()
            .addParticle(
               local2_1_m06505618a9d51fac,
               this.getRandomX(1.0),
               this.getRandomY() + 0.5,
               this.getRandomZ(1.0),
               local4_4_m06505618a9d51fac,
               local6_5_m06505618a9d51fac,
               local8_6_m06505618a9d51fac
            );
      }
   }

   private void teleportToAroundBlockPos(BlockPos arg0_m21912f65cf65427c) {
      for (int local2_1_m21912f65cf65427c = 0; local2_1_m21912f65cf65427c < 10; local2_1_m21912f65cf65427c++) {
         int local3_2_m21912f65cf65427c = this.random.nextIntBetweenInclusive(-3, 3);
         int local4_3_m21912f65cf65427c = this.random.nextIntBetweenInclusive(-3, 3);
         if (Math.abs(local3_2_m21912f65cf65427c) >= 2 || Math.abs(local4_3_m21912f65cf65427c) >= 2) {
            int local5_5_m21912f65cf65427c = this.random.nextIntBetweenInclusive(-1, 1);
            if (this.maybeTeleportTo(
               arg0_m21912f65cf65427c.getX() + local3_2_m21912f65cf65427c,
               arg0_m21912f65cf65427c.getY() + local5_5_m21912f65cf65427c,
               arg0_m21912f65cf65427c.getZ() + local4_3_m21912f65cf65427c
            )) {
               return;
            }
         }
      }
   }

   @Override
   public PlayerTeam getTeam() {
      if (this.isTame()) {
         LivingEntity local1_1_md75a554d98499cd7 = this.getOwner();
         if (local1_1_md75a554d98499cd7 != null) {
            return local1_1_md75a554d98499cd7.getTeam();
         }
      }

      return super.getTeam();
   }

   public void tryToTeleportToOwner() {
      LivingEntity local1_1_mc8b9fb6f9c5ca856 = this.getOwner();
      if (local1_1_mc8b9fb6f9c5ca856 != null) {
         this.teleportToAroundBlockPos(local1_1_mc8b9fb6f9c5ca856.blockPosition());
      }
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m6413f58ae8738436) {
      super.defineSynchedData(arg0_m6413f58ae8738436);
      arg0_m6413f58ae8738436.define(DATA_FLAGS_ID, (byte)0);
      arg0_m6413f58ae8738436.define(DATA_OWNERUUID_ID, Optional.empty());
   }

   @Nullable
   @Override
   public UUID getOwnerUUID() {
      return this.entityData.get(DATA_OWNERUUID_ID).orElse(null);
   }

   @Override
   public void die(DamageSource arg0_m044b9e33c1b08d5d) {
      if (this.level() instanceof ServerLevel local2_1_m044b9e33c1b08d5d
         && local2_1_m044b9e33c1b08d5d.getGameRules().getBoolean(GameRules.RULE_SHOWDEATHMESSAGES)
         && this.getOwner() instanceof ServerPlayer local3_2_m044b9e33c1b08d5d) {
         local3_2_m044b9e33c1b08d5d.sendSystemMessage(this.getCombatTracker().getDeathMessage());
      }

      super.die(arg0_m044b9e33c1b08d5d);
   }

   public void setOwnerUUID(@Nullable UUID arg0_mfb7cf7fe98c1102b) {
      this.entityData.set(DATA_OWNERUUID_ID, Optional.ofNullable(arg0_mfb7cf7fe98c1102b));
   }

   @Override
   public boolean canBeLeashed() {
      return true;
   }

   public boolean isInSittingPose() {
      return (this.entityData.get(DATA_FLAGS_ID) & 1) != 0;
   }

   public void setTame(boolean arg0_mb2a2c42544604c54, boolean arg1_mb2a2c42544604c54) {
      byte local3_1_mb2a2c42544604c54 = this.entityData.get(DATA_FLAGS_ID);
      if (arg0_mb2a2c42544604c54) {
         this.entityData.set(DATA_FLAGS_ID, (byte)(local3_1_mb2a2c42544604c54 | 4));
      } else {
         this.entityData.set(DATA_FLAGS_ID, (byte)(local3_1_mb2a2c42544604c54 & -5));
      }

      if (arg1_mb2a2c42544604c54) {
         this.applyTamingSideEffects();
      }
   }

   public boolean shouldTryTeleportToOwner() {
      LivingEntity local1_1_m1c72ece7fff6e354 = this.getOwner();
      return local1_1_m1c72ece7fff6e354 != null && this.distanceToSqr(this.getOwner()) >= 144.0;
   }

   @Override
   public boolean canAttack(LivingEntity arg0_m4996817658ea8939) {
      return this.isOwnedBy(arg0_m4996817658ea8939) ? false : super.canAttack(arg0_m4996817658ea8939);
   }

   public boolean isOrderedToSit() {
      return this.orderedToSit;
   }

   public void setOrderedToSit(boolean arg0_m21ad1ddab18ce20a) {
      this.orderedToSit = arg0_m21ad1ddab18ce20a;
   }

   protected boolean canFlyToOwner() {
      return false;
   }

   private boolean maybeTeleportTo(int arg0_ma73c0359d01d490e, int arg1_ma73c0359d01d490e, int arg2_ma73c0359d01d490e) {
      if (!this.canTeleportTo(new BlockPos(arg0_ma73c0359d01d490e, arg1_ma73c0359d01d490e, arg2_ma73c0359d01d490e))) {
         return false;
      }

      this.moveTo(arg0_ma73c0359d01d490e + 0.5, arg1_ma73c0359d01d490e, arg2_ma73c0359d01d490e + 0.5, this.getYRot(), this.getXRot());
      this.navigation.stop();
      return true;
   }

   protected void applyTamingSideEffects() {
   }

   public void tame(Player arg0_meab55b1f28226cc1) {
      this.setTame(true, true);
      this.setOwnerUUID(arg0_meab55b1f28226cc1.getUUID());
      if (arg0_meab55b1f28226cc1 instanceof ServerPlayer local2_1_meab55b1f28226cc1) {
         CriteriaTriggers.TAME_ANIMAL.trigger(local2_1_meab55b1f28226cc1, this);
      }
   }

   public final boolean unableToMoveToOwner() {
      return this.isOrderedToSit() || this.isPassenger() || this.mayBeLeashed() || this.getOwner() != null && this.getOwner().isSpectator();
   }

   public boolean isTame() {
      return (this.entityData.get(DATA_FLAGS_ID) & 4) != 0;
   }

   @Override
   protected boolean considersEntityAsAlly(Entity arg0_m01ac819b74da80f0) {
      if (this.isTame()) {
         LivingEntity local2_1_m01ac819b74da80f0 = this.getOwner();
         if (arg0_m01ac819b74da80f0 == local2_1_m01ac819b74da80f0) {
            return true;
         }

         if (local2_1_m01ac819b74da80f0 != null) {
            return local2_1_m01ac819b74da80f0.considersEntityAsAlly(arg0_m01ac819b74da80f0);
         }
      }

      return super.considersEntityAsAlly(arg0_m01ac819b74da80f0);
   }

   protected TamableAnimal(EntityType<? extends TamableAnimal> arg0_m3a372fe9ba214271, Level arg1_m3a372fe9ba214271) {
      super(arg0_m3a372fe9ba214271, arg1_m3a372fe9ba214271);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_mcff4a1adc08d45c8) {
      super.readAdditionalSaveData(arg0_mcff4a1adc08d45c8);
      UUID local2_1_mcff4a1adc08d45c8;
      if (arg0_mcff4a1adc08d45c8.hasUUID("Owner")) {
         local2_1_mcff4a1adc08d45c8 = arg0_mcff4a1adc08d45c8.getUUID("Owner");
      } else {
         String local3_3_mcff4a1adc08d45c8 = arg0_mcff4a1adc08d45c8.getString("Owner");
         local2_1_mcff4a1adc08d45c8 = OldUsersConverter.convertMobOwnerIfNecessary(this.getServer(), local3_3_mcff4a1adc08d45c8);
      }

      if (local2_1_mcff4a1adc08d45c8 != null) {
         try {
            this.setOwnerUUID(local2_1_mcff4a1adc08d45c8);
            this.setTame(true, false);
         } catch (Throwable local3_8_mcff4a1adc08d45c8) {
            this.setTame(false, true);
         }
      } else {
         this.setOwnerUUID(null);
         this.setTame(false, true);
      }

      this.orderedToSit = arg0_mcff4a1adc08d45c8.getBoolean("Sitting");
      this.setInSittingPose(this.orderedToSit);
   }

   public class TamableAnimalPanicGoal extends PanicGoal {
      @Override
      public void tick() {
         if (!TamableAnimal.this.unableToMoveToOwner() && TamableAnimal.this.shouldTryTeleportToOwner()) {
            TamableAnimal.this.tryToTeleportToOwner();
         }

         super.tick();
      }

      public TamableAnimalPanicGoal(double arg1_ma77e1fcf779ec7cf) {
         super(TamableAnimal.this, arg1_ma77e1fcf779ec7cf);
      }

      public TamableAnimalPanicGoal(double arg1_mf02a5e4a69deae3c, TagKey<DamageType> arg2_mf02a5e4a69deae3c) {
         super(TamableAnimal.this, arg1_mf02a5e4a69deae3c, arg2_mf02a5e4a69deae3c);
      }
   }
}
