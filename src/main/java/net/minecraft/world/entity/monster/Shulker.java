package net.minecraft.world.entity.monster;

import java.util.EnumSet;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.VariantHolder;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class Shulker extends AbstractGolem implements VariantHolder<Optional<DyeColor>>, Enemy {
   private static final ResourceLocation COVERED_ARMOR_MODIFIER_ID = ResourceLocation.withDefaultNamespace("covered");
   private static final AttributeModifier COVERED_ARMOR_MODIFIER = new AttributeModifier(COVERED_ARMOR_MODIFIER_ID, 20.0, AttributeModifier.Operation.ADD_VALUE);
   protected static final EntityDataAccessor<Direction> DATA_ATTACH_FACE_ID = SynchedEntityData.defineId(Shulker.class, EntityDataSerializers.DIRECTION);
   protected static final EntityDataAccessor<Byte> DATA_PEEK_ID = SynchedEntityData.defineId(Shulker.class, EntityDataSerializers.BYTE);
   protected static final EntityDataAccessor<Byte> DATA_COLOR_ID = SynchedEntityData.defineId(Shulker.class, EntityDataSerializers.BYTE);
   private static final int TELEPORT_STEPS = 6;
   private static final byte NO_COLOR = 16;
   private static final byte DEFAULT_COLOR = 16;
   private static final int MAX_TELEPORT_DISTANCE = 8;
   private static final int OTHER_SHULKER_SCAN_RADIUS = 8;
   private static final int OTHER_SHULKER_LIMIT = 5;
   private static final float PEEK_PER_TICK = 0.05F;
   static final Vector3f FORWARD = Util.make(() -> {
      Vec3i local0_0_mcc2537b37d21c923 = Direction.SOUTH.getUnitVec3i();
      return new Vector3f(local0_0_mcc2537b37d21c923.getX(), local0_0_mcc2537b37d21c923.getY(), local0_0_mcc2537b37d21c923.getZ());
   });
   private static final float MAX_SCALE = 3.0F;
   private float currentPeekAmountO;
   private float currentPeekAmount;
   @Nullable
   private BlockPos clientOldAttachPosition;
   private int clientSideTeleportInterpolation;
   private static final float MAX_LID_OPEN = 1.0F;

   @Override
   public void lerpTo(
      double arg0_m6b2073b2a3e0fa9e,
      double arg1_m6b2073b2a3e0fa9e,
      double arg2_m6b2073b2a3e0fa9e,
      float arg3_m6b2073b2a3e0fa9e,
      float arg4_m6b2073b2a3e0fa9e,
      int arg5_m6b2073b2a3e0fa9e
   ) {
      this.lerpSteps = 0;
      this.setPos(arg0_m6b2073b2a3e0fa9e, arg1_m6b2073b2a3e0fa9e, arg2_m6b2073b2a3e0fa9e);
      this.setRot(arg3_m6b2073b2a3e0fa9e, arg4_m6b2073b2a3e0fa9e);
   }

   @Override
   public void move(MoverType arg0_m77a2a079bcbb108f, Vec3 arg1_m77a2a079bcbb108f) {
      if (arg0_m77a2a079bcbb108f == MoverType.SHULKER_BOX) {
         this.teleportSomewhere();
      } else {
         super.move(arg0_m77a2a079bcbb108f, arg1_m77a2a079bcbb108f);
      }
   }

   @Override
   public boolean canBeCollidedWith() {
      return this.isAlive();
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_mcf9a3c43008bace0) {
      super.addAdditionalSaveData(arg0_mcf9a3c43008bace0);
      arg0_mcf9a3c43008bace0.putByte("AttachFace", (byte)this.getAttachFace().get3DDataValue());
      arg0_mcf9a3c43008bace0.putByte("Peek", this.entityData.get(DATA_PEEK_ID));
      arg0_mcf9a3c43008bace0.putByte("Color", this.entityData.get(DATA_COLOR_ID));
   }

   public Optional<DyeColor> getVariant() {
      return Optional.ofNullable(this.getColor());
   }

   private boolean isPositionBlocked(BlockPos arg0_m4dabd6dcd8e3b9e5) {
      BlockState local2_1_m4dabd6dcd8e3b9e5 = this.level().getBlockState(arg0_m4dabd6dcd8e3b9e5);
      if (local2_1_m4dabd6dcd8e3b9e5.isAir()) {
         return false;
      }

      boolean local3_5_m4dabd6dcd8e3b9e5 = local2_1_m4dabd6dcd8e3b9e5.is(Blocks.MOVING_PISTON) && arg0_m4dabd6dcd8e3b9e5.equals(this.blockPosition());
      return !local3_5_m4dabd6dcd8e3b9e5;
   }

   private void setAttachFace(Direction arg0_m526b41e2fcdf0224) {
      this.entityData.set(DATA_ATTACH_FACE_ID, arg0_m526b41e2fcdf0224);
   }

   @Override
   public void stopRiding() {
      super.stopRiding();
      if (this.level().isClientSide) {
         this.clientOldAttachPosition = this.blockPosition();
      }

      this.yBodyRotO = 0.0F;
      this.yBodyRot = 0.0F;
   }

   @Override
   public void playAmbientSound() {
      if (!this.isClosed()) {
         super.playAmbientSound();
      }
   }

   private void onPeekAmountChange() {
      this.reapplyPosition();
      float local1_1_m675534199c0d5c55 = getPhysicalPeek(this.currentPeekAmount);
      float local2_2_m675534199c0d5c55 = getPhysicalPeek(this.currentPeekAmountO);
      Direction local3_3_m675534199c0d5c55 = this.getAttachFace().getOpposite();
      float local4_4_m675534199c0d5c55 = (local1_1_m675534199c0d5c55 - local2_2_m675534199c0d5c55) * this.getScale();
      if (!(local4_4_m675534199c0d5c55 <= 0.0F)) {
         for (Entity local6_6_m675534199c0d5c55 : this.level()
            .getEntities(
               this,
               getProgressDeltaAabb(this.getScale(), local3_3_m675534199c0d5c55, local2_2_m675534199c0d5c55, local1_1_m675534199c0d5c55, this.position()),
               EntitySelector.NO_SPECTATORS.and(arg0_m6cb71d02b70da8e7 -> !arg0_m6cb71d02b70da8e7.isPassengerOfSameVehicle(this))
            )) {
            if (!(local6_6_m675534199c0d5c55 instanceof Shulker) && !local6_6_m675534199c0d5c55.noPhysics) {
               local6_6_m675534199c0d5c55.move(
                  MoverType.SHULKER,
                  new Vec3(
                     local4_4_m675534199c0d5c55 * local3_3_m675534199c0d5c55.getStepX(),
                     local4_4_m675534199c0d5c55 * local3_3_m675534199c0d5c55.getStepY(),
                     local4_4_m675534199c0d5c55 * local3_3_m675534199c0d5c55.getStepZ()
                  )
               );
            }
         }
      }
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.SHULKER_DEATH;
   }

   public static AABB getProgressDeltaAabb(
      float arg0_m717d2f52a9795c23, Direction arg1_m717d2f52a9795c23, float arg2_m717d2f52a9795c23, float arg3_m717d2f52a9795c23, Vec3 arg4_m717d2f52a9795c23
   ) {
      AABB local5_1_m717d2f52a9795c23 = new AABB(
         -arg0_m717d2f52a9795c23 * 0.5, 0.0, -arg0_m717d2f52a9795c23 * 0.5, arg0_m717d2f52a9795c23 * 0.5, arg0_m717d2f52a9795c23, arg0_m717d2f52a9795c23 * 0.5
      );
      double local6_2_m717d2f52a9795c23 = Math.max(arg2_m717d2f52a9795c23, arg3_m717d2f52a9795c23);
      double local8_3_m717d2f52a9795c23 = Math.min(arg2_m717d2f52a9795c23, arg3_m717d2f52a9795c23);
      AABB local10_4_m717d2f52a9795c23 = local5_1_m717d2f52a9795c23.expandTowards(
            arg1_m717d2f52a9795c23.getStepX() * local6_2_m717d2f52a9795c23 * arg0_m717d2f52a9795c23,
            arg1_m717d2f52a9795c23.getStepY() * local6_2_m717d2f52a9795c23 * arg0_m717d2f52a9795c23,
            arg1_m717d2f52a9795c23.getStepZ() * local6_2_m717d2f52a9795c23 * arg0_m717d2f52a9795c23
         )
         .contract(
            -arg1_m717d2f52a9795c23.getStepX() * (1.0 + local8_3_m717d2f52a9795c23) * arg0_m717d2f52a9795c23,
            -arg1_m717d2f52a9795c23.getStepY() * (1.0 + local8_3_m717d2f52a9795c23) * arg0_m717d2f52a9795c23,
            -arg1_m717d2f52a9795c23.getStepZ() * (1.0 + local8_3_m717d2f52a9795c23) * arg0_m717d2f52a9795c23
         );
      return local10_4_m717d2f52a9795c23.move(arg4_m717d2f52a9795c23.x, arg4_m717d2f52a9795c23.y, arg4_m717d2f52a9795c23.z);
   }

   @Override
   public SoundSource getSoundSource() {
      return SoundSource.HOSTILE;
   }

   private boolean isClosed() {
      return this.getRawPeekAmount() == 0;
   }

   public void setVariant(Optional<DyeColor> arg0_mf7cb3b02c62a6ccc) {
      this.entityData.set(DATA_COLOR_ID, arg0_mf7cb3b02c62a6ccc.<Byte>map(arg0_m60dd4a9ad1e4e244 -> (byte)arg0_m60dd4a9ad1e4e244.getId()).orElse((byte)16));
   }

   void setRawPeekAmount(int arg0_ma6ddff1520eaca14) {
      if (!this.level().isClientSide) {
         this.getAttribute(Attributes.ARMOR).removeModifier(COVERED_ARMOR_MODIFIER_ID);
         if (arg0_ma6ddff1520eaca14 == 0) {
            this.getAttribute(Attributes.ARMOR).addPermanentModifier(COVERED_ARMOR_MODIFIER);
            this.playSound(SoundEvents.SHULKER_CLOSE, 1.0F, 1.0F);
            this.gameEvent(GameEvent.CONTAINER_CLOSE);
         } else {
            this.playSound(SoundEvents.SHULKER_OPEN, 1.0F, 1.0F);
            this.gameEvent(GameEvent.CONTAINER_OPEN);
         }
      }

      this.entityData.set(DATA_PEEK_ID, (byte)arg0_ma6ddff1520eaca14);
   }

   @Override
   public int getMaxHeadXRot() {
      return 180;
   }

   @Override
   public void push(Entity arg0_mf961af63791d9978) {
   }

   @Override
   protected AABB makeBoundingBox(Vec3 arg0_mf448de1d2c127781) {
      float local2_1_mf448de1d2c127781 = getPhysicalPeek(this.currentPeekAmount);
      Direction local3_2_mf448de1d2c127781 = this.getAttachFace().getOpposite();
      return getProgressAabb(this.getScale(), local3_2_mf448de1d2c127781, local2_1_mf448de1d2c127781, arg0_mf448de1d2c127781);
   }

   private int getRawPeekAmount() {
      return this.entityData.get(DATA_PEEK_ID);
   }

   private static float getPhysicalPeek(float arg0_m504b11582f8aaba1) {
      return 0.5F - Mth.sin((0.5F + arg0_m504b11582f8aaba1) * (float) Math.PI) * 0.5F;
   }

   private void hitByShulkerBullet() {
      Vec3 local1_1_mac4dec5d11bee289 = this.position();
      AABB local2_2_mac4dec5d11bee289 = this.getBoundingBox();
      if (!this.isClosed() && this.teleportSomewhere()) {
         int local3_3_mac4dec5d11bee289 = this.level().getEntities(EntityType.SHULKER, local2_2_mac4dec5d11bee289.inflate(8.0), Entity::isAlive).size();
         float local4_4_mac4dec5d11bee289 = (local3_3_mac4dec5d11bee289 - 1) / 5.0F;
         if (!(this.level().random.nextFloat() < local4_4_mac4dec5d11bee289)) {
            Shulker local5_5_mac4dec5d11bee289 = EntityType.SHULKER.create(this.level(), EntitySpawnReason.BREEDING);
            if (local5_5_mac4dec5d11bee289 != null) {
               local5_5_mac4dec5d11bee289.setVariant(this.getVariant());
               local5_5_mac4dec5d11bee289.moveTo(local1_1_mac4dec5d11bee289);
               this.level().addFreshEntity(local5_5_mac4dec5d11bee289);
            }
         }
      }
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m131014fbd48d6406) {
      super.defineSynchedData(arg0_m131014fbd48d6406);
      arg0_m131014fbd48d6406.define(DATA_ATTACH_FACE_ID, Direction.DOWN);
      arg0_m131014fbd48d6406.define(DATA_PEEK_ID, (byte)0);
      arg0_m131014fbd48d6406.define(DATA_COLOR_ID, (byte)16);
   }

   @Override
   public void setDeltaMovement(Vec3 arg0_mf6d61f9d676089a0) {
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> arg0_m7856b1fb6d9f1aac) {
      if (DATA_ATTACH_FACE_ID.equals(arg0_m7856b1fb6d9f1aac)) {
         this.setBoundingBox(this.makeBoundingBox());
      }

      super.onSyncedDataUpdated(arg0_m7856b1fb6d9f1aac);
   }

   private void findNewAttachment() {
      Direction local1_1_mcc40acad4439154f = this.findAttachableSurface(this.blockPosition());
      if (local1_1_mcc40acad4439154f != null) {
         this.setAttachFace(local1_1_mcc40acad4439154f);
      } else {
         this.teleportSomewhere();
      }
   }

   @Override
   public void recreateFromPacket(ClientboundAddEntityPacket arg0_me85d90aaa811c9d5) {
      super.recreateFromPacket(arg0_me85d90aaa811c9d5);
      this.yBodyRot = 0.0F;
      this.yBodyRotO = 0.0F;
   }

   public static AABB getProgressAabb(float arg0_mb01eb9753c4e7e9c, Direction arg1_mb01eb9753c4e7e9c, float arg2_mb01eb9753c4e7e9c, Vec3 arg3_mb01eb9753c4e7e9c) {
      return getProgressDeltaAabb(arg0_mb01eb9753c4e7e9c, arg1_mb01eb9753c4e7e9c, -1.0F, arg2_mb01eb9753c4e7e9c, arg3_mb01eb9753c4e7e9c);
   }

   @Nullable
   public DyeColor getColor() {
      byte local1_1_md6fd4ecd047fa36a = this.entityData.get(DATA_COLOR_ID);
      return local1_1_md6fd4ecd047fa36a != 16 && local1_1_md6fd4ecd047fa36a <= 15 ? DyeColor.byId(local1_1_md6fd4ecd047fa36a) : null;
   }

   private boolean updatePeekAmount() {
      this.currentPeekAmountO = this.currentPeekAmount;
      float local1_1_m7eb787a6492fdf69 = this.getRawPeekAmount() * 0.01F;
      if (this.currentPeekAmount == local1_1_m7eb787a6492fdf69) {
         return false;
      }

      if (this.currentPeekAmount > local1_1_m7eb787a6492fdf69) {
         this.currentPeekAmount = Mth.clamp(this.currentPeekAmount - 0.05F, local1_1_m7eb787a6492fdf69, 1.0F);
      } else {
         this.currentPeekAmount = Mth.clamp(this.currentPeekAmount + 0.05F, 0.0F, local1_1_m7eb787a6492fdf69);
      }

      return true;
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_mee42aabd3b3fb3cd) {
      super.readAdditionalSaveData(arg0_mee42aabd3b3fb3cd);
      this.setAttachFace(Direction.from3DDataValue(arg0_mee42aabd3b3fb3cd.getByte("AttachFace")));
      this.entityData.set(DATA_PEEK_ID, arg0_mee42aabd3b3fb3cd.getByte("Peek"));
      if (arg0_mee42aabd3b3fb3cd.contains("Color", 99)) {
         this.entityData.set(DATA_COLOR_ID, arg0_mee42aabd3b3fb3cd.getByte("Color"));
      }
   }

   @Override
   public boolean hurtServer(ServerLevel arg0_me7cf33ce4b19482f, DamageSource arg1_me7cf33ce4b19482f, float arg2_me7cf33ce4b19482f) {
      if (this.isClosed()) {
         Entity local4_1_me7cf33ce4b19482f = arg1_me7cf33ce4b19482f.getDirectEntity();
         if (local4_1_me7cf33ce4b19482f instanceof AbstractArrow) {
            return false;
         }
      }

      if (!super.hurtServer(arg0_me7cf33ce4b19482f, arg1_me7cf33ce4b19482f, arg2_me7cf33ce4b19482f)) {
         return false;
      }

      if (this.getHealth() < this.getMaxHealth() * 0.5 && this.random.nextInt(4) == 0) {
         this.teleportSomewhere();
      } else if (arg1_me7cf33ce4b19482f.is(DamageTypeTags.IS_PROJECTILE)) {
         Entity local4_5_me7cf33ce4b19482f = arg1_me7cf33ce4b19482f.getDirectEntity();
         if (local4_5_me7cf33ce4b19482f != null && local4_5_me7cf33ce4b19482f.getType() == EntityType.SHULKER_BULLET) {
            this.hitByShulkerBullet();
         }
      }

      return true;
   }

   @Override
   public void tick() {
      super.tick();
      if (!this.level().isClientSide && !this.isPassenger() && !this.canStayAt(this.blockPosition(), this.getAttachFace())) {
         this.findNewAttachment();
      }

      if (this.updatePeekAmount()) {
         this.onPeekAmountChange();
      }

      if (this.level().isClientSide) {
         if (this.clientSideTeleportInterpolation > 0) {
            this.clientSideTeleportInterpolation--;
         } else {
            this.clientOldAttachPosition = null;
         }
      }
   }

   @Override
   public void setPos(double arg0_mac826faf7a158af3, double arg1_mac826faf7a158af3, double arg2_mac826faf7a158af3) {
      BlockPos local7_1_mac826faf7a158af3 = this.blockPosition();
      if (this.isPassenger()) {
         super.setPos(arg0_mac826faf7a158af3, arg1_mac826faf7a158af3, arg2_mac826faf7a158af3);
      } else {
         super.setPos(Mth.floor(arg0_mac826faf7a158af3) + 0.5, Mth.floor(arg1_mac826faf7a158af3 + 0.5), Mth.floor(arg2_mac826faf7a158af3) + 0.5);
      }

      if (this.tickCount != 0) {
         BlockPos local8_4_mac826faf7a158af3 = this.blockPosition();
         if (!local8_4_mac826faf7a158af3.equals(local7_1_mac826faf7a158af3)) {
            this.entityData.set(DATA_PEEK_ID, (byte)0);
            this.hasImpulse = true;
            if (this.level().isClientSide && !this.isPassenger() && !local8_4_mac826faf7a158af3.equals(this.clientOldAttachPosition)) {
               this.clientOldAttachPosition = local7_1_mac826faf7a158af3;
               this.clientSideTeleportInterpolation = 6;
               this.xOld = this.getX();
               this.yOld = this.getY();
               this.zOld = this.getZ();
            }
         }
      }
   }

   @Override
   public int getMaxHeadYRot() {
      return 180;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 30.0);
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_ma464b44a4e557a90) {
      return this.isClosed() ? SoundEvents.SHULKER_HURT_CLOSED : SoundEvents.SHULKER_HURT;
   }

   @Nullable
   protected Direction findAttachableSurface(BlockPos arg0_ma28cd298ddd9f542) {
      for (Direction local5_2_ma28cd298ddd9f542 : Direction.values()) {
         if (this.canStayAt(arg0_ma28cd298ddd9f542, local5_2_ma28cd298ddd9f542)) {
            return local5_2_ma28cd298ddd9f542;
         }
      }

      return null;
   }

   public Shulker(EntityType<? extends Shulker> arg0_m62c1f188619dee96, Level arg1_m62c1f188619dee96) {
      super(arg0_m62c1f188619dee96, arg1_m62c1f188619dee96);
      this.xpReward = 5;
      this.lookControl = new Shulker.ShulkerLookControl(this);
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.SHULKER_AMBIENT;
   }

   public Direction getAttachFace() {
      return this.entityData.get(DATA_ATTACH_FACE_ID);
   }

   public float getClientPeekAmount(float arg0_m9dc02fc74e18c9d7) {
      return Mth.lerp(arg0_m9dc02fc74e18c9d7, this.currentPeekAmountO, this.currentPeekAmount);
   }

   protected boolean teleportSomewhere() {
      if (!this.isNoAi() && this.isAlive()) {
         BlockPos local1_1_m98b2a69427b5c788 = this.blockPosition();

         for (int local2_2_m98b2a69427b5c788 = 0; local2_2_m98b2a69427b5c788 < 5; local2_2_m98b2a69427b5c788++) {
            BlockPos local3_3_m98b2a69427b5c788 = local1_1_m98b2a69427b5c788.offset(
               Mth.randomBetweenInclusive(this.random, -8, 8), Mth.randomBetweenInclusive(this.random, -8, 8), Mth.randomBetweenInclusive(this.random, -8, 8)
            );
            if (local3_3_m98b2a69427b5c788.getY() > this.level().getMinY()
               && this.level().isEmptyBlock(local3_3_m98b2a69427b5c788)
               && this.level().getWorldBorder().isWithinBounds(local3_3_m98b2a69427b5c788)
               && this.level().noCollision(this, new AABB(local3_3_m98b2a69427b5c788).deflate(1.0E-6))) {
               Direction local4_4_m98b2a69427b5c788 = this.findAttachableSurface(local3_3_m98b2a69427b5c788);
               if (local4_4_m98b2a69427b5c788 != null) {
                  this.unRide();
                  this.setAttachFace(local4_4_m98b2a69427b5c788);
                  this.playSound(SoundEvents.SHULKER_TELEPORT, 1.0F, 1.0F);
                  this.setPos(local3_3_m98b2a69427b5c788.getX() + 0.5, local3_3_m98b2a69427b5c788.getY(), local3_3_m98b2a69427b5c788.getZ() + 0.5);
                  this.level().gameEvent(GameEvent.TELEPORT, local1_1_m98b2a69427b5c788, GameEvent.Context.of(this));
                  this.entityData.set(DATA_PEEK_ID, (byte)0);
                  this.setTarget(null);
                  return true;
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   boolean canStayAt(BlockPos arg0_m957e1ca0897186a2, Direction arg1_m957e1ca0897186a2) {
      if (this.isPositionBlocked(arg0_m957e1ca0897186a2)) {
         return false;
      }

      Direction local3_2_m957e1ca0897186a2 = arg1_m957e1ca0897186a2.getOpposite();
      if (!this.level().loadedAndEntityCanStandOnFace(arg0_m957e1ca0897186a2.relative(arg1_m957e1ca0897186a2), this, local3_2_m957e1ca0897186a2)) {
         return false;
      }

      AABB local4_4_m957e1ca0897186a2 = getProgressAabb(this.getScale(), local3_2_m957e1ca0897186a2, 1.0F, arg0_m957e1ca0897186a2.getBottomCenter())
         .deflate(1.0E-6);
      return this.level().noCollision(this, local4_4_m957e1ca0897186a2);
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 8.0F, 0.02F, true));
      this.goalSelector.addGoal(4, new Shulker.ShulkerAttackGoal());
      this.goalSelector.addGoal(7, new Shulker.ShulkerPeekGoal());
      this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, this.getClass()).setAlertOthers());
      this.targetSelector.addGoal(2, new Shulker.ShulkerNearestAttackGoal(this));
      this.targetSelector.addGoal(3, new Shulker.ShulkerDefenseAttackGoal(this));
   }

   @Override
   protected BodyRotationControl createBodyControl() {
      return new Shulker.ShulkerBodyRotationControl(this);
   }

   @Nullable
   public Vec3 getRenderPosition(float arg0_m9c62051eb795cfca) {
      if (this.clientOldAttachPosition != null && this.clientSideTeleportInterpolation > 0) {
         double local2_1_m9c62051eb795cfca = (this.clientSideTeleportInterpolation - arg0_m9c62051eb795cfca) / 6.0;
         local2_1_m9c62051eb795cfca *= local2_1_m9c62051eb795cfca;
         local2_1_m9c62051eb795cfca *= this.getScale();
         BlockPos local4_2_m9c62051eb795cfca = this.blockPosition();
         double local5_3_m9c62051eb795cfca = (local4_2_m9c62051eb795cfca.getX() - this.clientOldAttachPosition.getX()) * local2_1_m9c62051eb795cfca;
         double local7_4_m9c62051eb795cfca = (local4_2_m9c62051eb795cfca.getY() - this.clientOldAttachPosition.getY()) * local2_1_m9c62051eb795cfca;
         double local9_5_m9c62051eb795cfca = (local4_2_m9c62051eb795cfca.getZ() - this.clientOldAttachPosition.getZ()) * local2_1_m9c62051eb795cfca;
         return new Vec3(-local5_3_m9c62051eb795cfca, -local7_4_m9c62051eb795cfca, -local9_5_m9c62051eb795cfca);
      } else {
         return null;
      }
   }

   @Nullable
   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_m1524d50fc96e7b5b,
      DifficultyInstance arg1_m1524d50fc96e7b5b,
      EntitySpawnReason arg2_m1524d50fc96e7b5b,
      @Nullable SpawnGroupData arg3_m1524d50fc96e7b5b
   ) {
      this.setYRot(0.0F);
      this.yHeadRot = this.getYRot();
      this.setOldPosAndRot();
      return super.finalizeSpawn(arg0_m1524d50fc96e7b5b, arg1_m1524d50fc96e7b5b, arg2_m1524d50fc96e7b5b, arg3_m1524d50fc96e7b5b);
   }

   @Override
   protected Entity.MovementEmission getMovementEmission() {
      return Entity.MovementEmission.NONE;
   }

   @Override
   protected float sanitizeScale(float arg0_m9189cb07a9f27fdb) {
      return Math.min(arg0_m9189cb07a9f27fdb, 3.0F);
   }

   @Override
   public boolean startRiding(Entity arg0_mff9e74bdd6504d88, boolean arg1_mff9e74bdd6504d88) {
      if (this.level().isClientSide()) {
         this.clientOldAttachPosition = null;
         this.clientSideTeleportInterpolation = 0;
      }

      this.setAttachFace(Direction.DOWN);
      return super.startRiding(arg0_mff9e74bdd6504d88, arg1_mff9e74bdd6504d88);
   }

   @Override
   public Vec3 getDeltaMovement() {
      return Vec3.ZERO;
   }

   class ShulkerAttackGoal extends Goal {
      private int attackTime;

      @Override
      public boolean requiresUpdateEveryTick() {
         return true;
      }

      public ShulkerAttackGoal() {
         this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
      }

      @Override
      public void start() {
         this.attackTime = 20;
         Shulker.this.setRawPeekAmount(100);
      }

      @Override
      public boolean canUse() {
         LivingEntity local1_1_m32aab903faf912fa = Shulker.this.getTarget();
         return local1_1_m32aab903faf912fa != null && local1_1_m32aab903faf912fa.isAlive()
            ? Shulker.this.level().getDifficulty() != Difficulty.PEACEFUL
            : false;
      }

      @Override
      public void stop() {
         Shulker.this.setRawPeekAmount(0);
      }

      @Override
      public void tick() {
         if (Shulker.this.level().getDifficulty() != Difficulty.PEACEFUL) {
            this.attackTime--;
            LivingEntity local1_1_me22ae3e936f5b727 = Shulker.this.getTarget();
            if (local1_1_me22ae3e936f5b727 != null) {
               Shulker.this.getLookControl().setLookAt(local1_1_me22ae3e936f5b727, 180.0F, 180.0F);
               double local2_2_me22ae3e936f5b727 = Shulker.this.distanceToSqr(local1_1_me22ae3e936f5b727);
               if (local2_2_me22ae3e936f5b727 < 400.0) {
                  if (this.attackTime <= 0) {
                     this.attackTime = 20 + Shulker.this.random.nextInt(10) * 20 / 2;
                     Shulker.this.level()
                        .addFreshEntity(
                           new ShulkerBullet(Shulker.this.level(), Shulker.this, local1_1_me22ae3e936f5b727, Shulker.this.getAttachFace().getAxis())
                        );
                     Shulker.this.playSound(SoundEvents.SHULKER_SHOOT, 2.0F, (Shulker.this.random.nextFloat() - Shulker.this.random.nextFloat()) * 0.2F + 1.0F);
                  }
               } else {
                  Shulker.this.setTarget(null);
               }

               super.tick();
            }
         }
      }
   }

   static class ShulkerBodyRotationControl extends BodyRotationControl {
      public ShulkerBodyRotationControl(Mob var1) {
         super(var1);
      }

      @Override
      public void clientTick() {
      }
   }

   static class ShulkerDefenseAttackGoal extends NearestAttackableTargetGoal<LivingEntity> {
      public ShulkerDefenseAttackGoal(Shulker arg0_m2714120cd8ca3589) {
         super(
            arg0_m2714120cd8ca3589,
            LivingEntity.class,
            10,
            true,
            false,
            (arg0_mcb4be3b95a583b1c, arg1_mcb4be3b95a583b1c) -> arg0_mcb4be3b95a583b1c instanceof Enemy
         );
      }

      @Override
      protected AABB getTargetSearchArea(double arg0_m5a5afe63bac4eec0) {
         Direction local3_1_m5a5afe63bac4eec0 = ((Shulker)this.mob).getAttachFace();
         if (local3_1_m5a5afe63bac4eec0.getAxis() == Direction.Axis.X) {
            return this.mob.getBoundingBox().inflate(4.0, arg0_m5a5afe63bac4eec0, arg0_m5a5afe63bac4eec0);
         } else {
            return local3_1_m5a5afe63bac4eec0.getAxis() == Direction.Axis.Z
               ? this.mob.getBoundingBox().inflate(arg0_m5a5afe63bac4eec0, arg0_m5a5afe63bac4eec0, 4.0)
               : this.mob.getBoundingBox().inflate(arg0_m5a5afe63bac4eec0, 4.0, arg0_m5a5afe63bac4eec0);
         }
      }

      @Override
      public boolean canUse() {
         return this.mob.getTeam() == null ? false : super.canUse();
      }
   }

   class ShulkerLookControl extends LookControl {
      @Override
      protected void clampHeadRotationToBody() {
      }

      @Override
      protected Optional<Float> getYRotD() {
         Direction local1_1_m6956fc57e9930543 = Shulker.this.getAttachFace().getOpposite();
         Vector3f local2_2_m6956fc57e9930543 = local1_1_m6956fc57e9930543.getRotation().transform(new Vector3f(Shulker.FORWARD));
         Vec3i local3_3_m6956fc57e9930543 = local1_1_m6956fc57e9930543.getUnitVec3i();
         Vector3f local4_4_m6956fc57e9930543 = new Vector3f(
            local3_3_m6956fc57e9930543.getX(), local3_3_m6956fc57e9930543.getY(), local3_3_m6956fc57e9930543.getZ()
         );
         local4_4_m6956fc57e9930543.cross(local2_2_m6956fc57e9930543);
         double local5_5_m6956fc57e9930543 = this.wantedX - this.mob.getX();
         double local7_6_m6956fc57e9930543 = this.wantedY - this.mob.getEyeY();
         double local9_7_m6956fc57e9930543 = this.wantedZ - this.mob.getZ();
         Vector3f local11_8_m6956fc57e9930543 = new Vector3f(
            (float)local5_5_m6956fc57e9930543, (float)local7_6_m6956fc57e9930543, (float)local9_7_m6956fc57e9930543
         );
         float local12_9_m6956fc57e9930543 = local4_4_m6956fc57e9930543.dot(local11_8_m6956fc57e9930543);
         float local13_10_m6956fc57e9930543 = local2_2_m6956fc57e9930543.dot(local11_8_m6956fc57e9930543);
         return !(Math.abs(local12_9_m6956fc57e9930543) > 1.0E-5F) && !(Math.abs(local13_10_m6956fc57e9930543) > 1.0E-5F)
            ? Optional.empty()
            : Optional.of((float)(Mth.atan2(-local12_9_m6956fc57e9930543, local13_10_m6956fc57e9930543) * 180.0 / (float) Math.PI));
      }

      public ShulkerLookControl(Mob arg1_m699ea52d3fdf1066) {
         super(arg1_m699ea52d3fdf1066);
      }

      @Override
      protected Optional<Float> getXRotD() {
         return Optional.of(0.0F);
      }
   }

   class ShulkerNearestAttackGoal extends NearestAttackableTargetGoal<Player> {
      @Override
      public boolean canUse() {
         return Shulker.this.level().getDifficulty() == Difficulty.PEACEFUL ? false : super.canUse();
      }

      @Override
      protected AABB getTargetSearchArea(double arg0_mad4d167fd6d3adc6) {
         Direction local3_1_mad4d167fd6d3adc6 = ((Shulker)this.mob).getAttachFace();
         if (local3_1_mad4d167fd6d3adc6.getAxis() == Direction.Axis.X) {
            return this.mob.getBoundingBox().inflate(4.0, arg0_mad4d167fd6d3adc6, arg0_mad4d167fd6d3adc6);
         } else {
            return local3_1_mad4d167fd6d3adc6.getAxis() == Direction.Axis.Z
               ? this.mob.getBoundingBox().inflate(arg0_mad4d167fd6d3adc6, arg0_mad4d167fd6d3adc6, 4.0)
               : this.mob.getBoundingBox().inflate(arg0_mad4d167fd6d3adc6, 4.0, arg0_mad4d167fd6d3adc6);
         }
      }

      public ShulkerNearestAttackGoal(Shulker arg1_mcb9d0efbf3cf6d87) {
         super(arg1_mcb9d0efbf3cf6d87, Player.class, true);
      }
   }

   class ShulkerPeekGoal extends Goal {
      private int peekTime;

      @Override
      public boolean canUse() {
         return Shulker.this.getTarget() == null
            && Shulker.this.random.nextInt(reducedTickDelay(40)) == 0
            && Shulker.this.canStayAt(Shulker.this.blockPosition(), Shulker.this.getAttachFace());
      }

      @Override
      public void tick() {
         this.peekTime--;
      }

      @Override
      public void start() {
         this.peekTime = this.adjustedTickDelay(20 * (1 + Shulker.this.random.nextInt(3)));
         Shulker.this.setRawPeekAmount(30);
      }

      @Override
      public void stop() {
         if (Shulker.this.getTarget() == null) {
            Shulker.this.setRawPeekAmount(0);
         }
      }

      @Override
      public boolean canContinueToUse() {
         return Shulker.this.getTarget() == null && this.peekTime > 0;
      }
   }
}
