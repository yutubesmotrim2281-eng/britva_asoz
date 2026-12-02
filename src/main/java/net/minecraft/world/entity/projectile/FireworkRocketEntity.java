package net.minecraft.world.entity.projectile;

import baritone.utils.accessor.IFireworkRocketEntity;
import britva.client.BritvaClient;
import britva.client.event.impl.MovementRotationEvent;
import it.unimi.dsi.fastutil.doubles.DoubleDoubleImmutablePair;
import java.util.List;
import java.util.OptionalInt;
import javax.annotation.Nullable;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class FireworkRocketEntity extends Projectile implements IFireworkRocketEntity, ItemSupplier {
   private static final EntityDataAccessor<ItemStack> DATA_ID_FIREWORKS_ITEM = SynchedEntityData.defineId(
      FireworkRocketEntity.class, EntityDataSerializers.ITEM_STACK
   );
   private static final EntityDataAccessor<OptionalInt> DATA_ATTACHED_TO_TARGET = SynchedEntityData.defineId(
      FireworkRocketEntity.class, EntityDataSerializers.OPTIONAL_UNSIGNED_INT
   );
   private static final EntityDataAccessor<Boolean> DATA_SHOT_AT_ANGLE = SynchedEntityData.defineId(FireworkRocketEntity.class, EntityDataSerializers.BOOLEAN);
   private int life;
   private int lifetime;
   @Nullable
   private LivingEntity attachedToEntity;

   public FireworkRocketEntity(
      Level arg0_mf9d9e2338faeb085,
      ItemStack arg1_mf9d9e2338faeb085,
      double arg2_mf9d9e2338faeb085,
      double arg3_mf9d9e2338faeb085,
      double arg4_mf9d9e2338faeb085,
      boolean arg5_mf9d9e2338faeb085
   ) {
      this(arg0_mf9d9e2338faeb085, arg2_mf9d9e2338faeb085, arg3_mf9d9e2338faeb085, arg4_mf9d9e2338faeb085, arg1_mf9d9e2338faeb085);
      this.entityData.set(DATA_SHOT_AT_ANGLE, arg5_mf9d9e2338faeb085);
   }

   public final Vec3 getVectorForRotation(float arg0_mf09873d90b60ec1f, float arg1_mf09873d90b60ec1f) {
      float local3_1_mf09873d90b60ec1f = arg0_mf09873d90b60ec1f * (float) (Math.PI / 180.0);
      float local4_2_mf09873d90b60ec1f = -arg1_mf09873d90b60ec1f * (float) (Math.PI / 180.0);
      float local5_3_mf09873d90b60ec1f = Mth.cos(local4_2_mf09873d90b60ec1f);
      float local6_4_mf09873d90b60ec1f = Mth.sin(local4_2_mf09873d90b60ec1f);
      float local7_5_mf09873d90b60ec1f = Mth.cos(local3_1_mf09873d90b60ec1f);
      float local8_6_mf09873d90b60ec1f = Mth.sin(local3_1_mf09873d90b60ec1f);
      return new Vec3(
         local6_4_mf09873d90b60ec1f * local7_5_mf09873d90b60ec1f, -local8_6_mf09873d90b60ec1f, local5_3_mf09873d90b60ec1f * local7_5_mf09873d90b60ec1f
      );
   }

   public FireworkRocketEntity(
      Level arg0_m32c4d77136f26fcd,
      double arg1_m32c4d77136f26fcd,
      double arg2_m32c4d77136f26fcd,
      double arg3_m32c4d77136f26fcd,
      ItemStack arg4_m32c4d77136f26fcd
   ) {
      super(EntityType.FIREWORK_ROCKET, arg0_m32c4d77136f26fcd);
      this.life = 0;
      this.setPos(arg1_m32c4d77136f26fcd, arg2_m32c4d77136f26fcd, arg3_m32c4d77136f26fcd);
      this.entityData.set(DATA_ID_FIREWORKS_ITEM, arg4_m32c4d77136f26fcd.copy());
      int local9_1_m32c4d77136f26fcd = 1;
      Fireworks local10_2_m32c4d77136f26fcd = arg4_m32c4d77136f26fcd.get(DataComponents.FIREWORKS);
      if (local10_2_m32c4d77136f26fcd != null) {
         local9_1_m32c4d77136f26fcd += local10_2_m32c4d77136f26fcd.flightDuration();
      }

      this.setDeltaMovement(this.random.triangle(0.0, 0.002297), 0.05, this.random.triangle(0.0, 0.002297));
      this.lifetime = 10 * local9_1_m32c4d77136f26fcd + this.random.nextInt(6) + this.random.nextInt(7);
   }

   private List<FireworkExplosion> getExplosions() {
      ItemStack local1_1_mfc5630c8c9cef8c7 = this.entityData.get(DATA_ID_FIREWORKS_ITEM);
      Fireworks local2_2_mfc5630c8c9cef8c7 = local1_1_mfc5630c8c9cef8c7.get(DataComponents.FIREWORKS);
      return local2_2_mfc5630c8c9cef8c7 != null ? local2_2_mfc5630c8c9cef8c7.explosions() : List.of();
   }

   @Override
   protected void onHitEntity(EntityHitResult arg0_m58d478296e4b9230) {
      super.onHitEntity(arg0_m58d478296e4b9230);
      if (this.level() instanceof ServerLevel local2_1_m58d478296e4b9230) {
         this.explode(local2_1_m58d478296e4b9230);
      }
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_mb7891b639fa68450) {
      arg0_mb7891b639fa68450.define(DATA_ID_FIREWORKS_ITEM, getDefaultItem());
      arg0_mb7891b639fa68450.define(DATA_ATTACHED_TO_TARGET, OptionalInt.empty());
      arg0_mb7891b639fa68450.define(DATA_SHOT_AT_ANGLE, false);
   }

   @Override
   public ItemStack getItem() {
      return this.entityData.get(DATA_ID_FIREWORKS_ITEM);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m80f697fa8b68a6ae) {
      super.readAdditionalSaveData(arg0_m80f697fa8b68a6ae);
      this.life = arg0_m80f697fa8b68a6ae.getInt("Life");
      this.lifetime = arg0_m80f697fa8b68a6ae.getInt("LifeTime");
      if (arg0_m80f697fa8b68a6ae.contains("FireworksItem", 10)) {
         this.entityData
            .set(
               DATA_ID_FIREWORKS_ITEM,
               ItemStack.parse(this.registryAccess(), arg0_m80f697fa8b68a6ae.getCompound("FireworksItem")).orElseGet(FireworkRocketEntity::getDefaultItem)
            );
      } else {
         this.entityData.set(DATA_ID_FIREWORKS_ITEM, getDefaultItem());
      }

      if (arg0_m80f697fa8b68a6ae.contains("ShotAtAngle")) {
         this.entityData.set(DATA_SHOT_AT_ANGLE, arg0_m80f697fa8b68a6ae.getBoolean("ShotAtAngle"));
      }
   }

   @Override
   public boolean shouldRenderAtSqrDistance(double arg0_m0cef801181ced7ca) {
      return arg0_m0cef801181ced7ca < 4096.0 && !this.isAttachedToEntity();
   }

   public boolean isShotAtAngle() {
      return this.entityData.get(DATA_SHOT_AT_ANGLE);
   }

   private boolean isAttachedToEntity() {
      return this.entityData.get(DATA_ATTACHED_TO_TARGET).isPresent();
   }

   @Override
   public boolean isAttackable() {
      return false;
   }

   @Override
   protected void onHitBlock(BlockHitResult arg0_m8a9ca962e1d73540) {
      BlockPos local2_1_m8a9ca962e1d73540 = new BlockPos(arg0_m8a9ca962e1d73540.getBlockPos());
      this.level().getBlockState(local2_1_m8a9ca962e1d73540).entityInside(this.level(), local2_1_m8a9ca962e1d73540, this);
      if (this.level() instanceof ServerLevel local3_2_m8a9ca962e1d73540 && this.hasExplosion()) {
         this.explode(local3_2_m8a9ca962e1d73540);
      }

      super.onHitBlock(arg0_m8a9ca962e1d73540);
   }

   public FireworkRocketEntity(
      Level arg0_mb6824a9d33ebb030,
      ItemStack arg1_mb6824a9d33ebb030,
      Entity arg2_mb6824a9d33ebb030,
      double arg3_mb6824a9d33ebb030,
      double arg4_mb6824a9d33ebb030,
      double arg5_mb6824a9d33ebb030,
      boolean arg6_mb6824a9d33ebb030
   ) {
      this(arg0_mb6824a9d33ebb030, arg1_mb6824a9d33ebb030, arg3_mb6824a9d33ebb030, arg4_mb6824a9d33ebb030, arg5_mb6824a9d33ebb030, arg6_mb6824a9d33ebb030);
      this.setOwner(arg2_mb6824a9d33ebb030);
   }

   public FireworkRocketEntity(EntityType<? extends FireworkRocketEntity> arg0_m015921c36dc8589b, Level arg1_m015921c36dc8589b) {
      super(arg0_m015921c36dc8589b, arg1_m015921c36dc8589b);
   }

   public FireworkRocketEntity(
      Level arg0_md9b66555846fa15d,
      @Nullable Entity arg1_md9b66555846fa15d,
      double arg2_md9b66555846fa15d,
      double arg3_md9b66555846fa15d,
      double arg4_md9b66555846fa15d,
      ItemStack arg5_md9b66555846fa15d
   ) {
      this(arg0_md9b66555846fa15d, arg2_md9b66555846fa15d, arg3_md9b66555846fa15d, arg4_md9b66555846fa15d, arg5_md9b66555846fa15d);
      this.setOwner(arg1_md9b66555846fa15d);
   }

   @Override
   public DoubleDoubleImmutablePair calculateHorizontalHurtKnockbackDirection(LivingEntity arg0_mf1700dc4e70ebc76, DamageSource arg1_mf1700dc4e70ebc76) {
      double local3_1_mf1700dc4e70ebc76 = arg0_mf1700dc4e70ebc76.position().x - this.position().x;
      double local5_2_mf1700dc4e70ebc76 = arg0_mf1700dc4e70ebc76.position().z - this.position().z;
      return DoubleDoubleImmutablePair.of(local3_1_mf1700dc4e70ebc76, local5_2_mf1700dc4e70ebc76);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m3a1e2bacb1097bdf) {
      super.addAdditionalSaveData(arg0_m3a1e2bacb1097bdf);
      arg0_m3a1e2bacb1097bdf.putInt("Life", this.life);
      arg0_m3a1e2bacb1097bdf.putInt("LifeTime", this.lifetime);
      arg0_m3a1e2bacb1097bdf.put("FireworksItem", this.getItem().save(this.registryAccess()));
      arg0_m3a1e2bacb1097bdf.putBoolean("ShotAtAngle", this.entityData.get(DATA_SHOT_AT_ANGLE));
   }

   private static ItemStack getDefaultItem() {
      return new ItemStack(Items.FIREWORK_ROCKET);
   }

   @Override
   public void handleEntityEvent(byte arg0_m047641ef1d750cd4) {
      if (arg0_m047641ef1d750cd4 == 17 && this.level().isClientSide) {
         Vec3 local2_1_m047641ef1d750cd4 = this.getDeltaMovement();
         this.level()
            .createFireworks(
               this.getX(),
               this.getY(),
               this.getZ(),
               local2_1_m047641ef1d750cd4.x,
               local2_1_m047641ef1d750cd4.y,
               local2_1_m047641ef1d750cd4.z,
               this.getExplosions()
            );
      }

      super.handleEntityEvent(arg0_m047641ef1d750cd4);
   }

   private boolean hasExplosion() {
      return !this.getExplosions().isEmpty();
   }

   private void explode(ServerLevel arg0_m8d6f763d396c0399) {
      arg0_m8d6f763d396c0399.broadcastEntityEvent(this, (byte)17);
      this.gameEvent(GameEvent.EXPLODE, this.getOwner());
      this.dealExplosionDamage(arg0_m8d6f763d396c0399);
      this.discard();
   }

   public FireworkRocketEntity(Level arg0_me8a26a1938358d1e, ItemStack arg1_me8a26a1938358d1e, LivingEntity arg2_me8a26a1938358d1e) {
      this(
         arg0_me8a26a1938358d1e,
         arg2_me8a26a1938358d1e,
         arg2_me8a26a1938358d1e.getX(),
         arg2_me8a26a1938358d1e.getY(),
         arg2_me8a26a1938358d1e.getZ(),
         arg1_me8a26a1938358d1e
      );
      this.entityData.set(DATA_ATTACHED_TO_TARGET, OptionalInt.of(arg2_me8a26a1938358d1e.getId()));
      this.attachedToEntity = arg2_me8a26a1938358d1e;
   }

   private void dealExplosionDamage(ServerLevel arg0_m45bf1f03d8ae6340) {
      float local2_1_m45bf1f03d8ae6340 = 0.0F;
      List<FireworkExplosion> local3_2_m45bf1f03d8ae6340 = this.getExplosions();
      if (!local3_2_m45bf1f03d8ae6340.isEmpty()) {
         local2_1_m45bf1f03d8ae6340 = 5.0F + local3_2_m45bf1f03d8ae6340.size() * 2;
      }

      if (local2_1_m45bf1f03d8ae6340 > 0.0F) {
         if (this.attachedToEntity != null) {
            this.attachedToEntity
               .hurtServer(arg0_m45bf1f03d8ae6340, this.damageSources().fireworks(this, this.getOwner()), 5.0F + local3_2_m45bf1f03d8ae6340.size() * 2);
         }

         double local4_5_m45bf1f03d8ae6340 = 5.0;
         Vec3 local6_6_m45bf1f03d8ae6340 = this.position();

         for (LivingEntity local8_8_m45bf1f03d8ae6340 : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(5.0))) {
            if (local8_8_m45bf1f03d8ae6340 != this.attachedToEntity && !(this.distanceToSqr(local8_8_m45bf1f03d8ae6340) > 25.0)) {
               boolean local9_9_m45bf1f03d8ae6340 = false;

               for (int local10_10_m45bf1f03d8ae6340 = 0; local10_10_m45bf1f03d8ae6340 < 2; local10_10_m45bf1f03d8ae6340++) {
                  Vec3 local11_11_m45bf1f03d8ae6340 = new Vec3(
                     local8_8_m45bf1f03d8ae6340.getX(), local8_8_m45bf1f03d8ae6340.getY(0.5 * local10_10_m45bf1f03d8ae6340), local8_8_m45bf1f03d8ae6340.getZ()
                  );
                  HitResult local12_12_m45bf1f03d8ae6340 = this.level()
                     .clip(new ClipContext(local6_6_m45bf1f03d8ae6340, local11_11_m45bf1f03d8ae6340, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
                  if (local12_12_m45bf1f03d8ae6340.getType() == HitResult.Type.MISS) {
                     local9_9_m45bf1f03d8ae6340 = true;
                     break;
                  }
               }

               if (local9_9_m45bf1f03d8ae6340) {
                  float local10_15_m45bf1f03d8ae6340 = local2_1_m45bf1f03d8ae6340 * (float)Math.sqrt((5.0 - this.distanceTo(local8_8_m45bf1f03d8ae6340)) / 5.0);
                  local8_8_m45bf1f03d8ae6340.hurtServer(
                     arg0_m45bf1f03d8ae6340, this.damageSources().fireworks(this, this.getOwner()), local10_15_m45bf1f03d8ae6340
                  );
               }
            }
         }
      }
   }

   @Override
   public LivingEntity getBoostedEntity() {
      if (this.isAttachedToEntity() && this.attachedToEntity == null) {
         Entity local1_1_m0412409065ad69bc = this.level().getEntity(this.entityData.get(DATA_ATTACHED_TO_TARGET).getAsInt());
         if (local1_1_m0412409065ad69bc instanceof LivingEntity) {
            this.attachedToEntity = (LivingEntity)local1_1_m0412409065ad69bc;
         }
      }

      return this.attachedToEntity;
   }

   @Override
   public boolean shouldRender(double arg0_m802808f7954d2269, double arg1_m802808f7954d2269, double arg2_m802808f7954d2269) {
      return super.shouldRender(arg0_m802808f7954d2269, arg1_m802808f7954d2269, arg2_m802808f7954d2269) && !this.isAttachedToEntity();
   }

   @Override
   public void tick() {
      super.tick();
      HitResult local1_12_m75dea9ea338f3bae;
      if (this.isAttachedToEntity()) {
         if (this.attachedToEntity == null) {
            this.entityData.get(DATA_ATTACHED_TO_TARGET).ifPresent(arg0_ma3d87b536f8ae0d1 -> {
               Entity local2_1_ma3d87b536f8ae0d1 = this.level().getEntity(arg0_ma3d87b536f8ae0d1);
               if (local2_1_ma3d87b536f8ae0d1 instanceof LivingEntity) {
                  this.attachedToEntity = (LivingEntity)local2_1_ma3d87b536f8ae0d1;
               }
            });
         }

         if (this.attachedToEntity != null) {
            Vec3 local2_8_m75dea9ea338f3bae;
            if (this.attachedToEntity.isFallFlying()) {
               Vec3 local3_2_m75dea9ea338f3bae = this.attachedToEntity.getLookAngle();
               if (this.attachedToEntity instanceof LocalPlayer) {
                  MovementRotationEvent local4_3_m75dea9ea338f3bae = new MovementRotationEvent(this.attachedToEntity.getYRot(), this.attachedToEntity.getXRot());
                  BritvaClient.getInstance().getEventBus().post(local4_3_m75dea9ea338f3bae);
                  local3_2_m75dea9ea338f3bae = this.getVectorForRotation(local4_3_m75dea9ea338f3bae.getPitch(), local4_3_m75dea9ea338f3bae.getYaw());
               }

               double local4_5_m75dea9ea338f3bae = 1.5;
               double local6_6_m75dea9ea338f3bae = 0.1;
               Vec3 local8_7_m75dea9ea338f3bae = this.attachedToEntity.getDeltaMovement();
               this.attachedToEntity
                  .setDeltaMovement(
                     local8_7_m75dea9ea338f3bae.add(
                        local3_2_m75dea9ea338f3bae.x * 0.1 + (local3_2_m75dea9ea338f3bae.x * 1.5 - local8_7_m75dea9ea338f3bae.x) * 0.5,
                        local3_2_m75dea9ea338f3bae.y * 0.1 + (local3_2_m75dea9ea338f3bae.y * 1.5 - local8_7_m75dea9ea338f3bae.y) * 0.5,
                        local3_2_m75dea9ea338f3bae.z * 0.1 + (local3_2_m75dea9ea338f3bae.z * 1.5 - local8_7_m75dea9ea338f3bae.z) * 0.5
                     )
                  );
               local2_8_m75dea9ea338f3bae = this.attachedToEntity.getHandHoldingItemAngle(Items.FIREWORK_ROCKET);
            } else {
               local2_8_m75dea9ea338f3bae = Vec3.ZERO;
            }

            this.setPos(
               this.attachedToEntity.getX() + local2_8_m75dea9ea338f3bae.x,
               this.attachedToEntity.getY() + local2_8_m75dea9ea338f3bae.y,
               this.attachedToEntity.getZ() + local2_8_m75dea9ea338f3bae.z
            );
            this.setDeltaMovement(this.attachedToEntity.getDeltaMovement());
         }

         local1_12_m75dea9ea338f3bae = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
      } else {
         if (!this.isShotAtAngle()) {
            double local2_16_m75dea9ea338f3bae = this.horizontalCollision ? 1.0 : 1.15;
            this.setDeltaMovement(this.getDeltaMovement().multiply(local2_16_m75dea9ea338f3bae, 1.0, local2_16_m75dea9ea338f3bae).add(0.0, 0.04, 0.0));
         }

         Vec3 local2_18_m75dea9ea338f3bae = this.getDeltaMovement();
         local1_12_m75dea9ea338f3bae = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
         this.move(MoverType.SELF, local2_18_m75dea9ea338f3bae);
         this.applyEffectsFromBlocks();
         this.setDeltaMovement(local2_18_m75dea9ea338f3bae);
      }

      if (!this.noPhysics && this.isAlive() && local1_12_m75dea9ea338f3bae.getType() != HitResult.Type.MISS) {
         this.hitTargetOrDeflectSelf(local1_12_m75dea9ea338f3bae);
         this.hasImpulse = true;
      }

      this.updateRotation();
      if (this.life == 0 && !this.isSilent()) {
         this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.AMBIENT, 3.0F, 1.0F);
      }

      this.life++;
      if (this.level().isClientSide && this.life % 2 < 2) {
         this.level()
            .addParticle(
               ParticleTypes.FIREWORK,
               this.getX(),
               this.getY(),
               this.getZ(),
               this.random.nextGaussian() * 0.05,
               -this.getDeltaMovement().y * 0.5,
               this.random.nextGaussian() * 0.05
            );
      }

      if (this.life > this.lifetime && this.level() instanceof ServerLevel local2_24_m75dea9ea338f3bae) {
         this.explode(local2_24_m75dea9ea338f3bae);
      }
   }
}
