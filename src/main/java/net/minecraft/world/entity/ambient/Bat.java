package net.minecraft.world.entity.ambient;

import java.time.LocalDate;
import java.time.temporal.ChronoField;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

public class Bat extends AmbientCreature {
   public static final float FLAP_LENGTH_SECONDS = 0.5F;
   public static final float TICKS_PER_FLAP = 10.0F;
   private static final EntityDataAccessor<Byte> DATA_ID_FLAGS = SynchedEntityData.defineId(Bat.class, EntityDataSerializers.BYTE);
   private static final int FLAG_RESTING = 1;
   private static final TargetingConditions BAT_RESTING_TARGETING = TargetingConditions.forNonCombat().range(4.0);
   public final AnimationState flyAnimationState = new AnimationState();
   public final AnimationState restAnimationState = new AnimationState();
   @Nullable
   private BlockPos targetPosition;

   @Override
   protected float getSoundVolume() {
      return 0.1F;
   }

   @Override
   protected void customServerAiStep(ServerLevel arg0_m1d48553d4325becb) {
      super.customServerAiStep(arg0_m1d48553d4325becb);
      BlockPos local2_1_m1d48553d4325becb = this.blockPosition();
      BlockPos local3_2_m1d48553d4325becb = local2_1_m1d48553d4325becb.above();
      if (this.isResting()) {
         boolean local4_3_m1d48553d4325becb = this.isSilent();
         if (arg0_m1d48553d4325becb.getBlockState(local3_2_m1d48553d4325becb).isRedstoneConductor(arg0_m1d48553d4325becb, local2_1_m1d48553d4325becb)) {
            if (this.random.nextInt(200) == 0) {
               this.yHeadRot = this.random.nextInt(360);
            }

            if (arg0_m1d48553d4325becb.getNearestPlayer(BAT_RESTING_TARGETING, this) != null) {
               this.setResting(false);
               if (!local4_3_m1d48553d4325becb) {
                  arg0_m1d48553d4325becb.levelEvent(null, 1025, local2_1_m1d48553d4325becb, 0);
               }
            }
         } else {
            this.setResting(false);
            if (!local4_3_m1d48553d4325becb) {
               arg0_m1d48553d4325becb.levelEvent(null, 1025, local2_1_m1d48553d4325becb, 0);
            }
         }
      } else {
         if (this.targetPosition != null
            && (!arg0_m1d48553d4325becb.isEmptyBlock(this.targetPosition) || this.targetPosition.getY() <= arg0_m1d48553d4325becb.getMinY())) {
            this.targetPosition = null;
         }

         if (this.targetPosition == null || this.random.nextInt(30) == 0 || this.targetPosition.closerToCenterThan(this.position(), 2.0)) {
            this.targetPosition = BlockPos.containing(
               this.getX() + this.random.nextInt(7) - this.random.nextInt(7),
               this.getY() + this.random.nextInt(6) - 2.0,
               this.getZ() + this.random.nextInt(7) - this.random.nextInt(7)
            );
         }

         double local4_12_m1d48553d4325becb = this.targetPosition.getX() + 0.5 - this.getX();
         double local6_13_m1d48553d4325becb = this.targetPosition.getY() + 0.1 - this.getY();
         double local8_14_m1d48553d4325becb = this.targetPosition.getZ() + 0.5 - this.getZ();
         Vec3 local10_15_m1d48553d4325becb = this.getDeltaMovement();
         Vec3 local11_16_m1d48553d4325becb = local10_15_m1d48553d4325becb.add(
            (Math.signum(local4_12_m1d48553d4325becb) * 0.5 - local10_15_m1d48553d4325becb.x) * 0.1F,
            (Math.signum(local6_13_m1d48553d4325becb) * 0.7F - local10_15_m1d48553d4325becb.y) * 0.1F,
            (Math.signum(local8_14_m1d48553d4325becb) * 0.5 - local10_15_m1d48553d4325becb.z) * 0.1F
         );
         this.setDeltaMovement(local11_16_m1d48553d4325becb);
         float local12_17_m1d48553d4325becb = (float)(Mth.atan2(local11_16_m1d48553d4325becb.z, local11_16_m1d48553d4325becb.x) * 180.0 / (float) Math.PI)
            - 90.0F;
         float local13_18_m1d48553d4325becb = Mth.wrapDegrees(local12_17_m1d48553d4325becb - this.getYRot());
         this.zza = 0.5F;
         this.setYRot(this.getYRot() + local13_18_m1d48553d4325becb);
         if (this.random.nextInt(100) == 0
            && arg0_m1d48553d4325becb.getBlockState(local3_2_m1d48553d4325becb).isRedstoneConductor(arg0_m1d48553d4325becb, local3_2_m1d48553d4325becb)) {
            this.setResting(true);
         }
      }
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_mc28e283d4c118c2f) {
      super.readAdditionalSaveData(arg0_mc28e283d4c118c2f);
      this.entityData.set(DATA_ID_FLAGS, arg0_mc28e283d4c118c2f.getByte("BatFlags"));
   }

   public boolean isResting() {
      return (this.entityData.get(DATA_ID_FLAGS) & 1) != 0;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 6.0);
   }

   @Override
   public boolean isIgnoringBlockTriggers() {
      return true;
   }

   private static boolean isHalloween() {
      LocalDate local0_0_m63672161e459c241 = LocalDate.now();
      int local1_1_m63672161e459c241 = local0_0_m63672161e459c241.get(ChronoField.DAY_OF_MONTH);
      int local2_2_m63672161e459c241 = local0_0_m63672161e459c241.get(ChronoField.MONTH_OF_YEAR);
      return local2_2_m63672161e459c241 == 10 && local1_1_m63672161e459c241 >= 20 || local2_2_m63672161e459c241 == 11 && local1_1_m63672161e459c241 <= 3;
   }

   public void setResting(boolean arg0_mbaf07a970a258146) {
      byte local2_1_mbaf07a970a258146 = this.entityData.get(DATA_ID_FLAGS);
      if (arg0_mbaf07a970a258146) {
         this.entityData.set(DATA_ID_FLAGS, (byte)(local2_1_mbaf07a970a258146 | 1));
      } else {
         this.entityData.set(DATA_ID_FLAGS, (byte)(local2_1_mbaf07a970a258146 & -2));
      }
   }

   public Bat(EntityType<? extends Bat> arg0_m61abff85034ca4f8, Level arg1_m61abff85034ca4f8) {
      super(arg0_m61abff85034ca4f8, arg1_m61abff85034ca4f8);
      if (!arg1_m61abff85034ca4f8.isClientSide) {
         this.setResting(true);
      }
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m98cd794bcd5ebfa9) {
      super.defineSynchedData(arg0_m98cd794bcd5ebfa9);
      arg0_m98cd794bcd5ebfa9.define(DATA_ID_FLAGS, (byte)0);
   }

   public static boolean checkBatSpawnRules(
      EntityType<Bat> arg0_me454e68b5a56d878,
      LevelAccessor arg1_me454e68b5a56d878,
      EntitySpawnReason arg2_me454e68b5a56d878,
      BlockPos arg3_me454e68b5a56d878,
      RandomSource arg4_me454e68b5a56d878
   ) {
      if (arg3_me454e68b5a56d878.getY() >= arg1_me454e68b5a56d878.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, arg3_me454e68b5a56d878).getY()) {
         return false;
      }

      int local5_2_me454e68b5a56d878 = arg1_me454e68b5a56d878.getMaxLocalRawBrightness(arg3_me454e68b5a56d878);
      int local6_3_me454e68b5a56d878 = 4;
      if (isHalloween()) {
         local6_3_me454e68b5a56d878 = 7;
      } else if (arg4_me454e68b5a56d878.nextBoolean()) {
         return false;
      }

      if (local5_2_me454e68b5a56d878 > arg4_me454e68b5a56d878.nextInt(local6_3_me454e68b5a56d878)) {
         return false;
      } else {
         return !arg1_me454e68b5a56d878.getBlockState(arg3_me454e68b5a56d878.below()).is(BlockTags.BATS_SPAWNABLE_ON)
            ? false
            : checkMobSpawnRules(arg0_me454e68b5a56d878, arg1_me454e68b5a56d878, arg2_me454e68b5a56d878, arg3_me454e68b5a56d878, arg4_me454e68b5a56d878);
      }
   }

   @Override
   protected void checkFallDamage(
      double arg0_mcfb020416d35f980, boolean arg1_mcfb020416d35f980, BlockState arg2_mcfb020416d35f980, BlockPos arg3_mcfb020416d35f980
   ) {
   }

   @Nullable
   @Override
   public SoundEvent getAmbientSound() {
      return this.isResting() && this.random.nextInt(4) != 0 ? null : SoundEvents.BAT_AMBIENT;
   }

   @Override
   public boolean isFlapping() {
      return !this.isResting() && this.tickCount % 10.0F == 0.0F;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.BAT_DEATH;
   }

   @Override
   protected Entity.MovementEmission getMovementEmission() {
      return Entity.MovementEmission.EVENTS;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_me65bb6f20809cb53) {
      return SoundEvents.BAT_HURT;
   }

   @Override
   public boolean hurtServer(ServerLevel arg0_md7d694a8dc1c7d2c, DamageSource arg1_md7d694a8dc1c7d2c, float arg2_md7d694a8dc1c7d2c) {
      if (this.isInvulnerableTo(arg0_md7d694a8dc1c7d2c, arg1_md7d694a8dc1c7d2c)) {
         return false;
      }

      if (this.isResting()) {
         this.setResting(false);
      }

      return super.hurtServer(arg0_md7d694a8dc1c7d2c, arg1_md7d694a8dc1c7d2c, arg2_md7d694a8dc1c7d2c);
   }

   @Override
   public void tick() {
      super.tick();
      if (this.isResting()) {
         this.setDeltaMovement(Vec3.ZERO);
         this.setPosRaw(this.getX(), Mth.floor(this.getY()) + 1.0 - this.getBbHeight(), this.getZ());
      } else {
         this.setDeltaMovement(this.getDeltaMovement().multiply(1.0, 0.6, 1.0));
      }

      this.setupAnimationStates();
   }

   private void setupAnimationStates() {
      if (this.isResting()) {
         this.flyAnimationState.stop();
         this.restAnimationState.startIfStopped(this.tickCount);
      } else {
         this.restAnimationState.stop();
         this.flyAnimationState.startIfStopped(this.tickCount);
      }
   }

   @Override
   protected void doPush(Entity arg0_m9176a6e017ff57bb) {
   }

   @Override
   protected void pushEntities() {
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_mf78b97cc96968545) {
      super.addAdditionalSaveData(arg0_mf78b97cc96968545);
      arg0_mf78b97cc96968545.putByte("BatFlags", this.entityData.get(DATA_ID_FLAGS));
   }

   @Override
   public float getVoicePitch() {
      return super.getVoicePitch() * 0.95F;
   }

   @Override
   public boolean isPushable() {
      return false;
   }
}
