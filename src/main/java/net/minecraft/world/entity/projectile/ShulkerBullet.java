package net.minecraft.world.entity.projectile;

import com.google.common.base.MoreObjects;
import com.google.common.collect.Lists;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class ShulkerBullet extends Projectile {
   private static final double SPEED = 0.15;
   @Nullable
   private Entity finalTarget;
   @Nullable
   private Direction currentMoveDirection;
   private int flightSteps;
   private double targetDeltaX;
   private double targetDeltaY;
   private double targetDeltaZ;
   @Nullable
   private UUID targetId;

   @Override
   public boolean shouldRenderAtSqrDistance(double arg0_m38ed0f1bb13be09d) {
      return arg0_m38ed0f1bb13be09d < 16384.0;
   }

   @Override
   public boolean hurtServer(ServerLevel arg0_me9e716746d73be15, DamageSource arg1_me9e716746d73be15, float arg2_me9e716746d73be15) {
      this.playSound(SoundEvents.SHULKER_BULLET_HURT, 1.0F, 1.0F);
      arg0_me9e716746d73be15.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY(), this.getZ(), 15, 0.2, 0.2, 0.2, 0.0);
      this.destroy();
      return true;
   }

   @Override
   public void tick() {
      super.tick();
      HitResult local1_1_m866e210de9b353e6 = null;
      if (!this.level().isClientSide) {
         if (this.finalTarget == null && this.targetId != null) {
            this.finalTarget = ((ServerLevel)this.level()).getEntity(this.targetId);
            if (this.finalTarget == null) {
               this.targetId = null;
            }
         }

         if (this.finalTarget != null && this.finalTarget.isAlive() && (!(this.finalTarget instanceof Player) || !this.finalTarget.isSpectator())) {
            this.targetDeltaX = Mth.clamp(this.targetDeltaX * 1.025, -1.0, 1.0);
            this.targetDeltaY = Mth.clamp(this.targetDeltaY * 1.025, -1.0, 1.0);
            this.targetDeltaZ = Mth.clamp(this.targetDeltaZ * 1.025, -1.0, 1.0);
            Vec3 local2_5_m866e210de9b353e6 = this.getDeltaMovement();
            this.setDeltaMovement(
               local2_5_m866e210de9b353e6.add(
                  (this.targetDeltaX - local2_5_m866e210de9b353e6.x) * 0.2,
                  (this.targetDeltaY - local2_5_m866e210de9b353e6.y) * 0.2,
                  (this.targetDeltaZ - local2_5_m866e210de9b353e6.z) * 0.2
               )
            );
         } else {
            this.applyGravity();
         }

         local1_1_m866e210de9b353e6 = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
      }

      Vec3 local2_8_m866e210de9b353e6 = this.getDeltaMovement();
      this.setPos(this.position().add(local2_8_m866e210de9b353e6));
      this.applyEffectsFromBlocks();
      if (this.portalProcess != null && this.portalProcess.isInsidePortalThisTick()) {
         this.handlePortal();
      }

      if (local1_1_m866e210de9b353e6 != null && this.isAlive() && local1_1_m866e210de9b353e6.getType() != HitResult.Type.MISS) {
         this.hitTargetOrDeflectSelf(local1_1_m866e210de9b353e6);
      }

      ProjectileUtil.rotateTowardsMovement(this, 0.5F);
      if (this.level().isClientSide) {
         this.level()
            .addParticle(
               ParticleTypes.END_ROD,
               this.getX() - local2_8_m866e210de9b353e6.x,
               this.getY() - local2_8_m866e210de9b353e6.y + 0.15,
               this.getZ() - local2_8_m866e210de9b353e6.z,
               0.0,
               0.0,
               0.0
            );
      } else if (this.finalTarget != null && !this.finalTarget.isRemoved()) {
         if (this.flightSteps > 0) {
            this.flightSteps--;
            if (this.flightSteps == 0) {
               this.selectNextMoveDirection(this.currentMoveDirection == null ? null : this.currentMoveDirection.getAxis());
            }
         }

         if (this.currentMoveDirection != null) {
            BlockPos local3_15_m866e210de9b353e6 = this.blockPosition();
            Direction.Axis local4_16_m866e210de9b353e6 = this.currentMoveDirection.getAxis();
            if (this.level().loadedAndEntityCanStandOn(local3_15_m866e210de9b353e6.relative(this.currentMoveDirection), this)) {
               this.selectNextMoveDirection(local4_16_m866e210de9b353e6);
            } else {
               BlockPos local5_18_m866e210de9b353e6 = this.finalTarget.blockPosition();
               if (local4_16_m866e210de9b353e6 == Direction.Axis.X && local3_15_m866e210de9b353e6.getX() == local5_18_m866e210de9b353e6.getX()
                  || local4_16_m866e210de9b353e6 == Direction.Axis.Z && local3_15_m866e210de9b353e6.getZ() == local5_18_m866e210de9b353e6.getZ()
                  || local4_16_m866e210de9b353e6 == Direction.Axis.Y && local3_15_m866e210de9b353e6.getY() == local5_18_m866e210de9b353e6.getY()) {
                  this.selectNextMoveDirection(local4_16_m866e210de9b353e6);
               }
            }
         }
      }
   }

   @Override
   public float getLightLevelDependentMagicValue() {
      return 1.0F;
   }

   @Override
   public void checkDespawn() {
      if (this.level().getDifficulty() == Difficulty.PEACEFUL) {
         this.discard();
      }
   }

   private void setMoveDirection(@Nullable Direction arg0_m609fb63f6954a34c) {
      this.currentMoveDirection = arg0_m609fb63f6954a34c;
   }

   @Nullable
   private Direction getMoveDirection() {
      return this.currentMoveDirection;
   }

   @Override
   public boolean isPickable() {
      return true;
   }

   @Override
   public void recreateFromPacket(ClientboundAddEntityPacket arg0_m6625fb9c4b8d5738) {
      super.recreateFromPacket(arg0_m6625fb9c4b8d5738);
      double local2_1_m6625fb9c4b8d5738 = arg0_m6625fb9c4b8d5738.getXa();
      double local4_2_m6625fb9c4b8d5738 = arg0_m6625fb9c4b8d5738.getYa();
      double local6_3_m6625fb9c4b8d5738 = arg0_m6625fb9c4b8d5738.getZa();
      this.setDeltaMovement(local2_1_m6625fb9c4b8d5738, local4_2_m6625fb9c4b8d5738, local6_3_m6625fb9c4b8d5738);
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag arg0_m2835eb7a5616a388) {
      super.addAdditionalSaveData(arg0_m2835eb7a5616a388);
      if (this.finalTarget != null) {
         arg0_m2835eb7a5616a388.putUUID("Target", this.finalTarget.getUUID());
      }

      if (this.currentMoveDirection != null) {
         arg0_m2835eb7a5616a388.putInt("Dir", this.currentMoveDirection.get3DDataValue());
      }

      arg0_m2835eb7a5616a388.putInt("Steps", this.flightSteps);
      arg0_m2835eb7a5616a388.putDouble("TXD", this.targetDeltaX);
      arg0_m2835eb7a5616a388.putDouble("TYD", this.targetDeltaY);
      arg0_m2835eb7a5616a388.putDouble("TZD", this.targetDeltaZ);
   }

   @Override
   protected void onHit(HitResult arg0_maa819d123729585e) {
      super.onHit(arg0_maa819d123729585e);
      this.destroy();
   }

   public ShulkerBullet(Level arg0_mfd1de67c5e89d50a, LivingEntity arg1_mfd1de67c5e89d50a, Entity arg2_mfd1de67c5e89d50a, Direction.Axis arg3_mfd1de67c5e89d50a) {
      this(EntityType.SHULKER_BULLET, arg0_mfd1de67c5e89d50a);
      this.setOwner(arg1_mfd1de67c5e89d50a);
      Vec3 local5_1_mfd1de67c5e89d50a = arg1_mfd1de67c5e89d50a.getBoundingBox().getCenter();
      this.moveTo(local5_1_mfd1de67c5e89d50a.x, local5_1_mfd1de67c5e89d50a.y, local5_1_mfd1de67c5e89d50a.z, this.getYRot(), this.getXRot());
      this.finalTarget = arg2_mfd1de67c5e89d50a;
      this.currentMoveDirection = Direction.UP;
      this.selectNextMoveDirection(arg3_mfd1de67c5e89d50a);
   }

   @Override
   protected boolean canHitEntity(Entity arg0_m176b4c9009dc7246) {
      return super.canHitEntity(arg0_m176b4c9009dc7246) && !arg0_m176b4c9009dc7246.noPhysics;
   }

   @Override
   public SoundSource getSoundSource() {
      return SoundSource.HOSTILE;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m26f7c93c093cc740) {
   }

   @Override
   public boolean hurtClient(DamageSource arg0_ma8a0107af16cafa3) {
      return true;
   }

   private void destroy() {
      this.discard();
      this.level().gameEvent(GameEvent.ENTITY_DAMAGE, this.position(), GameEvent.Context.of(this));
   }

   public ShulkerBullet(EntityType<? extends ShulkerBullet> arg0_mf076c691c73ae8f2, Level arg1_mf076c691c73ae8f2) {
      super(arg0_mf076c691c73ae8f2, arg1_mf076c691c73ae8f2);
      this.noPhysics = true;
   }

   @Override
   public boolean isOnFire() {
      return false;
   }

   @Override
   protected void onHitBlock(BlockHitResult arg0_m3ba726ee8fac5bcd) {
      super.onHitBlock(arg0_m3ba726ee8fac5bcd);
      ((ServerLevel)this.level()).sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY(), this.getZ(), 2, 0.2, 0.2, 0.2, 0.0);
      this.playSound(SoundEvents.SHULKER_BULLET_HIT, 1.0F, 1.0F);
   }

   @Override
   protected double getDefaultGravity() {
      return 0.04;
   }

   private void selectNextMoveDirection(@Nullable Direction.Axis arg0_m2f5d01a060afb930) {
      double local2_1_m2f5d01a060afb930 = 0.5;
      BlockPos local4_2_m2f5d01a060afb930;
      if (this.finalTarget == null) {
         local4_2_m2f5d01a060afb930 = this.blockPosition().below();
      } else {
         local2_1_m2f5d01a060afb930 = this.finalTarget.getBbHeight() * 0.5;
         local4_2_m2f5d01a060afb930 = BlockPos.containing(
            this.finalTarget.getX(), this.finalTarget.getY() + local2_1_m2f5d01a060afb930, this.finalTarget.getZ()
         );
      }

      double local5_5_m2f5d01a060afb930 = local4_2_m2f5d01a060afb930.getX() + 0.5;
      double local7_6_m2f5d01a060afb930 = local4_2_m2f5d01a060afb930.getY() + local2_1_m2f5d01a060afb930;
      double local9_7_m2f5d01a060afb930 = local4_2_m2f5d01a060afb930.getZ() + 0.5;
      Direction local11_8_m2f5d01a060afb930 = null;
      if (!local4_2_m2f5d01a060afb930.closerToCenterThan(this.position(), 2.0)) {
         BlockPos local12_9_m2f5d01a060afb930 = this.blockPosition();
         List<Direction> local13_10_m2f5d01a060afb930 = Lists.newArrayList();
         if (arg0_m2f5d01a060afb930 != Direction.Axis.X) {
            if (local12_9_m2f5d01a060afb930.getX() < local4_2_m2f5d01a060afb930.getX() && this.level().isEmptyBlock(local12_9_m2f5d01a060afb930.east())) {
               local13_10_m2f5d01a060afb930.add(Direction.EAST);
            } else if (local12_9_m2f5d01a060afb930.getX() > local4_2_m2f5d01a060afb930.getX() && this.level().isEmptyBlock(local12_9_m2f5d01a060afb930.west())) {
               local13_10_m2f5d01a060afb930.add(Direction.WEST);
            }
         }

         if (arg0_m2f5d01a060afb930 != Direction.Axis.Y) {
            if (local12_9_m2f5d01a060afb930.getY() < local4_2_m2f5d01a060afb930.getY() && this.level().isEmptyBlock(local12_9_m2f5d01a060afb930.above())) {
               local13_10_m2f5d01a060afb930.add(Direction.UP);
            } else if (local12_9_m2f5d01a060afb930.getY() > local4_2_m2f5d01a060afb930.getY() && this.level().isEmptyBlock(local12_9_m2f5d01a060afb930.below())
               )
             {
               local13_10_m2f5d01a060afb930.add(Direction.DOWN);
            }
         }

         if (arg0_m2f5d01a060afb930 != Direction.Axis.Z) {
            if (local12_9_m2f5d01a060afb930.getZ() < local4_2_m2f5d01a060afb930.getZ() && this.level().isEmptyBlock(local12_9_m2f5d01a060afb930.south())) {
               local13_10_m2f5d01a060afb930.add(Direction.SOUTH);
            } else if (local12_9_m2f5d01a060afb930.getZ() > local4_2_m2f5d01a060afb930.getZ() && this.level().isEmptyBlock(local12_9_m2f5d01a060afb930.north())
               )
             {
               local13_10_m2f5d01a060afb930.add(Direction.NORTH);
            }
         }

         local11_8_m2f5d01a060afb930 = Direction.getRandom(this.random);
         if (local13_10_m2f5d01a060afb930.isEmpty()) {
            for (int local14_17_m2f5d01a060afb930 = 5;
               !this.level().isEmptyBlock(local12_9_m2f5d01a060afb930.relative(local11_8_m2f5d01a060afb930)) && local14_17_m2f5d01a060afb930 > 0;
               local14_17_m2f5d01a060afb930--
            ) {
               local11_8_m2f5d01a060afb930 = Direction.getRandom(this.random);
            }
         } else {
            local11_8_m2f5d01a060afb930 = local13_10_m2f5d01a060afb930.get(this.random.nextInt(local13_10_m2f5d01a060afb930.size()));
         }

         local5_5_m2f5d01a060afb930 = this.getX() + local11_8_m2f5d01a060afb930.getStepX();
         local7_6_m2f5d01a060afb930 = this.getY() + local11_8_m2f5d01a060afb930.getStepY();
         local9_7_m2f5d01a060afb930 = this.getZ() + local11_8_m2f5d01a060afb930.getStepZ();
      }

      this.setMoveDirection(local11_8_m2f5d01a060afb930);
      double local12_22_m2f5d01a060afb930 = local5_5_m2f5d01a060afb930 - this.getX();
      double local14_23_m2f5d01a060afb930 = local7_6_m2f5d01a060afb930 - this.getY();
      double local16_24_m2f5d01a060afb930 = local9_7_m2f5d01a060afb930 - this.getZ();
      double local18_25_m2f5d01a060afb930 = Math.sqrt(
         local12_22_m2f5d01a060afb930 * local12_22_m2f5d01a060afb930
            + local14_23_m2f5d01a060afb930 * local14_23_m2f5d01a060afb930
            + local16_24_m2f5d01a060afb930 * local16_24_m2f5d01a060afb930
      );
      if (local18_25_m2f5d01a060afb930 == 0.0) {
         this.targetDeltaX = 0.0;
         this.targetDeltaY = 0.0;
         this.targetDeltaZ = 0.0;
      } else {
         this.targetDeltaX = local12_22_m2f5d01a060afb930 / local18_25_m2f5d01a060afb930 * 0.15;
         this.targetDeltaY = local14_23_m2f5d01a060afb930 / local18_25_m2f5d01a060afb930 * 0.15;
         this.targetDeltaZ = local16_24_m2f5d01a060afb930 / local18_25_m2f5d01a060afb930 * 0.15;
      }

      this.hasImpulse = true;
      this.flightSteps = 10 + this.random.nextInt(5) * 10;
   }

   @Override
   protected void onHitEntity(EntityHitResult arg0_m8bf11f366ebb9446) {
      super.onHitEntity(arg0_m8bf11f366ebb9446);
      Entity local2_1_m8bf11f366ebb9446 = arg0_m8bf11f366ebb9446.getEntity();
      Entity local3_2_m8bf11f366ebb9446 = this.getOwner();
      LivingEntity local4_5_m8bf11f366ebb9446 = local3_2_m8bf11f366ebb9446 instanceof LivingEntity ? (LivingEntity)local3_2_m8bf11f366ebb9446 : null;
      DamageSource local5_6_m8bf11f366ebb9446 = this.damageSources().mobProjectile(this, local4_5_m8bf11f366ebb9446);
      boolean local6_7_m8bf11f366ebb9446 = local2_1_m8bf11f366ebb9446.hurtOrSimulate(local5_6_m8bf11f366ebb9446, 4.0F);
      if (local6_7_m8bf11f366ebb9446) {
         if (this.level() instanceof ServerLevel local7_8_m8bf11f366ebb9446) {
            EnchantmentHelper.doPostAttackEffects(local7_8_m8bf11f366ebb9446, local2_1_m8bf11f366ebb9446, local5_6_m8bf11f366ebb9446);
         }

         if (local2_1_m8bf11f366ebb9446 instanceof LivingEntity local7_10_m8bf11f366ebb9446) {
            local7_10_m8bf11f366ebb9446.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 200), MoreObjects.firstNonNull(local3_2_m8bf11f366ebb9446, this));
         }
      }
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag arg0_m1e3ced293ec6e195) {
      super.readAdditionalSaveData(arg0_m1e3ced293ec6e195);
      this.flightSteps = arg0_m1e3ced293ec6e195.getInt("Steps");
      this.targetDeltaX = arg0_m1e3ced293ec6e195.getDouble("TXD");
      this.targetDeltaY = arg0_m1e3ced293ec6e195.getDouble("TYD");
      this.targetDeltaZ = arg0_m1e3ced293ec6e195.getDouble("TZD");
      if (arg0_m1e3ced293ec6e195.contains("Dir", 99)) {
         this.currentMoveDirection = Direction.from3DDataValue(arg0_m1e3ced293ec6e195.getInt("Dir"));
      }

      if (arg0_m1e3ced293ec6e195.hasUUID("Target")) {
         this.targetId = arg0_m1e3ced293ec6e195.getUUID("Target");
      }
   }
}
