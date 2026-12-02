package net.minecraft.world.entity.projectile;

import com.mojang.logging.LogUtils;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

public class FishingHook extends Projectile {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final RandomSource syncronizedRandom = RandomSource.create();
   private boolean biting;
   private int outOfWaterTime;
   private static final int MAX_OUT_OF_WATER_TIME = 10;
   private static final EntityDataAccessor<Integer> DATA_HOOKED_ENTITY = SynchedEntityData.defineId(FishingHook.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> DATA_BITING = SynchedEntityData.defineId(FishingHook.class, EntityDataSerializers.BOOLEAN);
   private int life;
   private int nibble;
   private int timeUntilLured;
   private int timeUntilHooked;
   private float fishAngle;
   private boolean openWater = true;
   @Nullable
   private Entity hookedIn;
   private FishingHook.FishHookState currentState = FishingHook.FishHookState.FLYING;
   private final int luck;
   private final int lureSpeed;

   private void checkCollision() {
      HitResult local1_1_mb79e620bac8be2e3 = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
      this.hitTargetOrDeflectSelf(local1_1_mb79e620bac8be2e3);
   }

   @Override
   public void recreateFromPacket(ClientboundAddEntityPacket arg0_mf1aa128abb7f6694) {
      super.recreateFromPacket(arg0_mf1aa128abb7f6694);
      if (this.getPlayerOwner() == null) {
         int local2_1_mf1aa128abb7f6694 = arg0_mf1aa128abb7f6694.getData();
         LOGGER.error(
            "Failed to recreate fishing hook on client. {} (id: {}) is not a valid owner.",
            this.level().getEntity(local2_1_mf1aa128abb7f6694),
            local2_1_mf1aa128abb7f6694
         );
         this.discard();
      }
   }

   protected void pullEntity(Entity arg0_m1ae41ec82faee2c6) {
      Entity local2_1_m1ae41ec82faee2c6 = this.getOwner();
      if (local2_1_m1ae41ec82faee2c6 != null) {
         Vec3 local3_2_m1ae41ec82faee2c6 = new Vec3(
               local2_1_m1ae41ec82faee2c6.getX() - this.getX(),
               local2_1_m1ae41ec82faee2c6.getY() - this.getY(),
               local2_1_m1ae41ec82faee2c6.getZ() - this.getZ()
            )
            .scale(0.1);
         arg0_m1ae41ec82faee2c6.setDeltaMovement(arg0_m1ae41ec82faee2c6.getDeltaMovement().add(local3_2_m1ae41ec82faee2c6));
      }
   }

   @Override
   public void tick() {
      this.syncronizedRandom.setSeed(this.getUUID().getLeastSignificantBits() ^ this.level().getGameTime());
      super.tick();
      Player local1_1_mb0a9e98c4e6213cd = this.getPlayerOwner();
      if (local1_1_mb0a9e98c4e6213cd == null) {
         this.discard();
      } else if (this.level().isClientSide || !this.shouldStopFishing(local1_1_mb0a9e98c4e6213cd)) {
         if (this.onGround()) {
            this.life++;
            if (this.life >= 1200) {
               this.discard();
               return;
            }
         } else {
            this.life = 0;
         }

         float local2_6_mb0a9e98c4e6213cd = 0.0F;
         BlockPos local3_7_mb0a9e98c4e6213cd = this.blockPosition();
         FluidState local4_8_mb0a9e98c4e6213cd = this.level().getFluidState(local3_7_mb0a9e98c4e6213cd);
         if (local4_8_mb0a9e98c4e6213cd.is(FluidTags.WATER)) {
            local2_6_mb0a9e98c4e6213cd = local4_8_mb0a9e98c4e6213cd.getHeight(this.level(), local3_7_mb0a9e98c4e6213cd);
         }

         boolean local5_12_mb0a9e98c4e6213cd = local2_6_mb0a9e98c4e6213cd > 0.0F;
         if (this.currentState == FishingHook.FishHookState.FLYING) {
            if (this.hookedIn != null) {
               this.setDeltaMovement(Vec3.ZERO);
               this.currentState = FishingHook.FishHookState.HOOKED_IN_ENTITY;
               return;
            }

            if (local5_12_mb0a9e98c4e6213cd) {
               this.setDeltaMovement(this.getDeltaMovement().multiply(0.3, 0.2, 0.3));
               this.currentState = FishingHook.FishHookState.BOBBING;
               return;
            }

            this.checkCollision();
         } else {
            if (this.currentState == FishingHook.FishHookState.HOOKED_IN_ENTITY) {
               if (this.hookedIn != null) {
                  if (!this.hookedIn.isRemoved() && this.hookedIn.level().dimension() == this.level().dimension()) {
                     this.setPos(this.hookedIn.getX(), this.hookedIn.getY(0.8), this.hookedIn.getZ());
                  } else {
                     this.setHookedEntity(null);
                     this.currentState = FishingHook.FishHookState.FLYING;
                  }
               }

               return;
            }

            if (this.currentState == FishingHook.FishHookState.BOBBING) {
               Vec3 local6_19_mb0a9e98c4e6213cd = this.getDeltaMovement();
               double local7_20_mb0a9e98c4e6213cd = this.getY()
                  + local6_19_mb0a9e98c4e6213cd.y
                  - local3_7_mb0a9e98c4e6213cd.getY()
                  - local2_6_mb0a9e98c4e6213cd;
               if (Math.abs(local7_20_mb0a9e98c4e6213cd) < 0.01) {
                  local7_20_mb0a9e98c4e6213cd += Math.signum(local7_20_mb0a9e98c4e6213cd) * 0.1;
               }

               this.setDeltaMovement(
                  local6_19_mb0a9e98c4e6213cd.x * 0.9,
                  local6_19_mb0a9e98c4e6213cd.y - local7_20_mb0a9e98c4e6213cd * this.random.nextFloat() * 0.2,
                  local6_19_mb0a9e98c4e6213cd.z * 0.9
               );
               if (this.nibble <= 0 && this.timeUntilHooked <= 0) {
                  this.openWater = true;
               } else {
                  this.openWater = this.openWater && this.outOfWaterTime < 10 && this.calculateOpenWater(local3_7_mb0a9e98c4e6213cd);
               }

               if (local5_12_mb0a9e98c4e6213cd) {
                  this.outOfWaterTime = Math.max(0, this.outOfWaterTime - 1);
                  if (this.biting) {
                     this.setDeltaMovement(
                        this.getDeltaMovement().add(0.0, -0.1 * this.syncronizedRandom.nextFloat() * this.syncronizedRandom.nextFloat(), 0.0)
                     );
                  }

                  if (!this.level().isClientSide) {
                     this.catchingFish(local3_7_mb0a9e98c4e6213cd);
                  }
               } else {
                  this.outOfWaterTime = Math.min(10, this.outOfWaterTime + 1);
               }
            }
         }

         if (!local4_8_mb0a9e98c4e6213cd.is(FluidTags.WATER)) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.03, 0.0));
         }

         this.move(MoverType.SELF, this.getDeltaMovement());
         this.applyEffectsFromBlocks();
         this.updateRotation();
         if (this.currentState == FishingHook.FishHookState.FLYING && (this.onGround() || this.horizontalCollision)) {
            this.setDeltaMovement(Vec3.ZERO);
         }

         double local6_32_mb0a9e98c4e6213cd = 0.92;
         this.setDeltaMovement(this.getDeltaMovement().scale(0.92));
         this.reapplyPosition();
      }
   }

   private FishingHook(
      EntityType<? extends FishingHook> arg0_m3c998e76ec992ccd, Level arg1_m3c998e76ec992ccd, int arg2_m3c998e76ec992ccd, int arg3_m3c998e76ec992ccd
   ) {
      super(arg0_m3c998e76ec992ccd, arg1_m3c998e76ec992ccd);
      this.luck = Math.max(0, arg2_m3c998e76ec992ccd);
      this.lureSpeed = Math.max(0, arg3_m3c998e76ec992ccd);
   }

   @Override
   public boolean shouldRenderAtSqrDistance(double arg0_m655ab45374889271) {
      double local3_1_m655ab45374889271 = 64.0;
      return arg0_m655ab45374889271 < 4096.0;
   }

   public FishingHook(Player arg0_m40847cd1fb2aed65, Level arg1_m40847cd1fb2aed65, int arg2_m40847cd1fb2aed65, int arg3_m40847cd1fb2aed65) {
      this(EntityType.FISHING_BOBBER, arg1_m40847cd1fb2aed65, arg2_m40847cd1fb2aed65, arg3_m40847cd1fb2aed65);
      this.setOwner(arg0_m40847cd1fb2aed65);
      float local5_1_m40847cd1fb2aed65 = arg0_m40847cd1fb2aed65.getXRot();
      float local6_2_m40847cd1fb2aed65 = arg0_m40847cd1fb2aed65.getYRot();
      float local7_3_m40847cd1fb2aed65 = Mth.cos(-local6_2_m40847cd1fb2aed65 * (float) (Math.PI / 180.0) - (float) Math.PI);
      float local8_4_m40847cd1fb2aed65 = Mth.sin(-local6_2_m40847cd1fb2aed65 * (float) (Math.PI / 180.0) - (float) Math.PI);
      float local9_5_m40847cd1fb2aed65 = -Mth.cos(-local5_1_m40847cd1fb2aed65 * (float) (Math.PI / 180.0));
      float local10_6_m40847cd1fb2aed65 = Mth.sin(-local5_1_m40847cd1fb2aed65 * (float) (Math.PI / 180.0));
      double local11_7_m40847cd1fb2aed65 = arg0_m40847cd1fb2aed65.getX() - local8_4_m40847cd1fb2aed65 * 0.3;
      double local13_8_m40847cd1fb2aed65 = arg0_m40847cd1fb2aed65.getEyeY();
      double local15_9_m40847cd1fb2aed65 = arg0_m40847cd1fb2aed65.getZ() - local7_3_m40847cd1fb2aed65 * 0.3;
      this.moveTo(local11_7_m40847cd1fb2aed65, local13_8_m40847cd1fb2aed65, local15_9_m40847cd1fb2aed65, local6_2_m40847cd1fb2aed65, local5_1_m40847cd1fb2aed65);
      Vec3 local17_10_m40847cd1fb2aed65 = new Vec3(
         -local8_4_m40847cd1fb2aed65, Mth.clamp(-(local10_6_m40847cd1fb2aed65 / local9_5_m40847cd1fb2aed65), -5.0F, 5.0F), -local7_3_m40847cd1fb2aed65
      );
      double local18_11_m40847cd1fb2aed65 = local17_10_m40847cd1fb2aed65.length();
      local17_10_m40847cd1fb2aed65 = local17_10_m40847cd1fb2aed65.multiply(
         0.6 / local18_11_m40847cd1fb2aed65 + this.random.triangle(0.5, 0.0103365),
         0.6 / local18_11_m40847cd1fb2aed65 + this.random.triangle(0.5, 0.0103365),
         0.6 / local18_11_m40847cd1fb2aed65 + this.random.triangle(0.5, 0.0103365)
      );
      this.setDeltaMovement(local17_10_m40847cd1fb2aed65);
      this.setYRot((float)(Mth.atan2(local17_10_m40847cd1fb2aed65.x, local17_10_m40847cd1fb2aed65.z) * 180.0 / (float) Math.PI));
      this.setXRot((float)(Mth.atan2(local17_10_m40847cd1fb2aed65.y, local17_10_m40847cd1fb2aed65.horizontalDistance()) * 180.0 / (float) Math.PI));
      this.yRotO = this.getYRot();
      this.xRotO = this.getXRot();
   }

   public FishingHook(EntityType<? extends FishingHook> arg0_m630feb2d8c4e7fcc, Level arg1_m630feb2d8c4e7fcc) {
      this(arg0_m630feb2d8c4e7fcc, arg1_m630feb2d8c4e7fcc, 0, 0);
   }

   @Override
   protected boolean canHitEntity(Entity arg0_mbe2e1e1f7e4e5081) {
      return super.canHitEntity(arg0_mbe2e1e1f7e4e5081) || arg0_mbe2e1e1f7e4e5081.isAlive() && arg0_mbe2e1e1f7e4e5081 instanceof ItemEntity;
   }

   @Override
   protected Entity.MovementEmission getMovementEmission() {
      return Entity.MovementEmission.NONE;
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> arg0_m94d97cb290064405) {
      if (DATA_HOOKED_ENTITY.equals(arg0_m94d97cb290064405)) {
         int local2_1_m94d97cb290064405 = this.getEntityData().get(DATA_HOOKED_ENTITY);
         this.hookedIn = local2_1_m94d97cb290064405 > 0 ? this.level().getEntity(local2_1_m94d97cb290064405 - 1) : null;
      }

      if (DATA_BITING.equals(arg0_m94d97cb290064405)) {
         this.biting = this.getEntityData().get(DATA_BITING);
         if (this.biting) {
            this.setDeltaMovement(this.getDeltaMovement().x, -0.4F * Mth.nextFloat(this.syncronizedRandom, 0.6F, 1.0F), this.getDeltaMovement().z);
         }
      }

      super.onSyncedDataUpdated(arg0_m94d97cb290064405);
   }

   @Override
   public void remove(Entity.RemovalReason arg0_m10a3864bc9e57a73) {
      this.updateOwnerInfo(null);
      super.remove(arg0_m10a3864bc9e57a73);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m45052d36e1f821ff) {
      arg0_m45052d36e1f821ff.define(DATA_HOOKED_ENTITY, 0);
      arg0_m45052d36e1f821ff.define(DATA_BITING, false);
   }

   private void catchingFish(BlockPos arg0_m883856cd4102e665) {
      ServerLevel local2_1_m883856cd4102e665 = (ServerLevel)this.level();
      int local3_2_m883856cd4102e665 = 1;
      BlockPos local4_3_m883856cd4102e665 = arg0_m883856cd4102e665.above();
      if (this.random.nextFloat() < 0.25F && this.level().isRainingAt(local4_3_m883856cd4102e665)) {
         local3_2_m883856cd4102e665++;
      }

      if (this.random.nextFloat() < 0.5F && !this.level().canSeeSky(local4_3_m883856cd4102e665)) {
         local3_2_m883856cd4102e665--;
      }

      if (this.nibble > 0) {
         this.nibble--;
         if (this.nibble <= 0) {
            this.timeUntilLured = 0;
            this.timeUntilHooked = 0;
            this.getEntityData().set(DATA_BITING, false);
         }
      } else if (this.timeUntilHooked > 0) {
         this.timeUntilHooked -= local3_2_m883856cd4102e665;
         if (this.timeUntilHooked > 0) {
            this.fishAngle = this.fishAngle + (float)this.random.triangle(0.0, 9.188);
            float local5_7_m883856cd4102e665 = this.fishAngle * (float) (Math.PI / 180.0);
            float local6_8_m883856cd4102e665 = Mth.sin(local5_7_m883856cd4102e665);
            float local7_9_m883856cd4102e665 = Mth.cos(local5_7_m883856cd4102e665);
            double local8_10_m883856cd4102e665 = this.getX() + local6_8_m883856cd4102e665 * this.timeUntilHooked * 0.1F;
            double local10_11_m883856cd4102e665 = Mth.floor(this.getY()) + 1.0F;
            double local12_12_m883856cd4102e665 = this.getZ() + local7_9_m883856cd4102e665 * this.timeUntilHooked * 0.1F;
            BlockState local14_13_m883856cd4102e665 = local2_1_m883856cd4102e665.getBlockState(
               BlockPos.containing(local8_10_m883856cd4102e665, local10_11_m883856cd4102e665 - 1.0, local12_12_m883856cd4102e665)
            );
            if (local14_13_m883856cd4102e665.is(Blocks.WATER)) {
               if (this.random.nextFloat() < 0.15F) {
                  local2_1_m883856cd4102e665.sendParticles(
                     ParticleTypes.BUBBLE,
                     local8_10_m883856cd4102e665,
                     local10_11_m883856cd4102e665 - 0.1F,
                     local12_12_m883856cd4102e665,
                     1,
                     local6_8_m883856cd4102e665,
                     0.1,
                     local7_9_m883856cd4102e665,
                     0.0
                  );
               }

               float local15_15_m883856cd4102e665 = local6_8_m883856cd4102e665 * 0.04F;
               float local16_16_m883856cd4102e665 = local7_9_m883856cd4102e665 * 0.04F;
               local2_1_m883856cd4102e665.sendParticles(
                  ParticleTypes.FISHING,
                  local8_10_m883856cd4102e665,
                  local10_11_m883856cd4102e665,
                  local12_12_m883856cd4102e665,
                  0,
                  local16_16_m883856cd4102e665,
                  0.01,
                  -local15_15_m883856cd4102e665,
                  1.0
               );
               local2_1_m883856cd4102e665.sendParticles(
                  ParticleTypes.FISHING,
                  local8_10_m883856cd4102e665,
                  local10_11_m883856cd4102e665,
                  local12_12_m883856cd4102e665,
                  0,
                  -local16_16_m883856cd4102e665,
                  0.01,
                  local15_15_m883856cd4102e665,
                  1.0
               );
            }
         } else {
            this.playSound(SoundEvents.FISHING_BOBBER_SPLASH, 0.25F, 1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.4F);
            double local5_19_m883856cd4102e665 = this.getY() + 0.5;
            local2_1_m883856cd4102e665.sendParticles(
               ParticleTypes.BUBBLE,
               this.getX(),
               local5_19_m883856cd4102e665,
               this.getZ(),
               (int)(1.0F + this.getBbWidth() * 20.0F),
               this.getBbWidth(),
               0.0,
               this.getBbWidth(),
               0.2F
            );
            local2_1_m883856cd4102e665.sendParticles(
               ParticleTypes.FISHING,
               this.getX(),
               local5_19_m883856cd4102e665,
               this.getZ(),
               (int)(1.0F + this.getBbWidth() * 20.0F),
               this.getBbWidth(),
               0.0,
               this.getBbWidth(),
               0.2F
            );
            this.nibble = Mth.nextInt(this.random, 20, 40);
            this.getEntityData().set(DATA_BITING, true);
         }
      } else if (this.timeUntilLured > 0) {
         this.timeUntilLured -= local3_2_m883856cd4102e665;
         float local5_22_m883856cd4102e665 = 0.15F;
         if (this.timeUntilLured < 20) {
            local5_22_m883856cd4102e665 += (20 - this.timeUntilLured) * 0.05F;
         } else if (this.timeUntilLured < 40) {
            local5_22_m883856cd4102e665 += (40 - this.timeUntilLured) * 0.02F;
         } else if (this.timeUntilLured < 60) {
            local5_22_m883856cd4102e665 += (60 - this.timeUntilLured) * 0.01F;
         }

         if (this.random.nextFloat() < local5_22_m883856cd4102e665) {
            float local6_26_m883856cd4102e665 = Mth.nextFloat(this.random, 0.0F, 360.0F) * (float) (Math.PI / 180.0);
            float local7_27_m883856cd4102e665 = Mth.nextFloat(this.random, 25.0F, 60.0F);
            double local8_28_m883856cd4102e665 = this.getX() + Mth.sin(local6_26_m883856cd4102e665) * local7_27_m883856cd4102e665 * 0.1;
            double local10_29_m883856cd4102e665 = Mth.floor(this.getY()) + 1.0F;
            double local12_30_m883856cd4102e665 = this.getZ() + Mth.cos(local6_26_m883856cd4102e665) * local7_27_m883856cd4102e665 * 0.1;
            BlockState local14_31_m883856cd4102e665 = local2_1_m883856cd4102e665.getBlockState(
               BlockPos.containing(local8_28_m883856cd4102e665, local10_29_m883856cd4102e665 - 1.0, local12_30_m883856cd4102e665)
            );
            if (local14_31_m883856cd4102e665.is(Blocks.WATER)) {
               local2_1_m883856cd4102e665.sendParticles(
                  ParticleTypes.SPLASH,
                  local8_28_m883856cd4102e665,
                  local10_29_m883856cd4102e665,
                  local12_30_m883856cd4102e665,
                  2 + this.random.nextInt(2),
                  0.1F,
                  0.0,
                  0.1F,
                  0.0
               );
            }
         }

         if (this.timeUntilLured <= 0) {
            this.fishAngle = Mth.nextFloat(this.random, 0.0F, 360.0F);
            this.timeUntilHooked = Mth.nextInt(this.random, 20, 80);
         }
      } else {
         this.timeUntilLured = Mth.nextInt(this.random, 100, 600);
         this.timeUntilLured = this.timeUntilLured - this.lureSpeed;
      }
   }

   public boolean isOpenWaterFishing() {
      return this.openWater;
   }

   private FishingHook.OpenWaterType getOpenWaterTypeForBlock(BlockPos arg0_mb7f7f65ad4f15150) {
      BlockState local2_1_mb7f7f65ad4f15150 = this.level().getBlockState(arg0_mb7f7f65ad4f15150);
      if (!local2_1_mb7f7f65ad4f15150.isAir() && !local2_1_mb7f7f65ad4f15150.is(Blocks.LILY_PAD)) {
         FluidState local3_2_mb7f7f65ad4f15150 = local2_1_mb7f7f65ad4f15150.getFluidState();
         return local3_2_mb7f7f65ad4f15150.is(FluidTags.WATER)
               && local3_2_mb7f7f65ad4f15150.isSource()
               && local2_1_mb7f7f65ad4f15150.getCollisionShape(this.level(), arg0_mb7f7f65ad4f15150).isEmpty()
            ? FishingHook.OpenWaterType.INSIDE_WATER
            : FishingHook.OpenWaterType.INVALID;
      } else {
         return FishingHook.OpenWaterType.ABOVE_WATER;
      }
   }

   private void setHookedEntity(@Nullable Entity arg0_m6ea9258354525901) {
      this.hookedIn = arg0_m6ea9258354525901;
      this.getEntityData().set(DATA_HOOKED_ENTITY, arg0_m6ea9258354525901 == null ? 0 : arg0_m6ea9258354525901.getId() + 1);
   }

   @Override
   public void lerpTo(
      double arg0_m5ee57ea3a18338f6,
      double arg1_m5ee57ea3a18338f6,
      double arg2_m5ee57ea3a18338f6,
      float arg3_m5ee57ea3a18338f6,
      float arg4_m5ee57ea3a18338f6,
      int arg5_m5ee57ea3a18338f6
   ) {
   }

   @Override
   public void handleEntityEvent(byte arg0_md603cd2957829654) {
      if (arg0_md603cd2957829654 == 31 && this.level().isClientSide && this.hookedIn instanceof Player && ((Player)this.hookedIn).isLocalPlayer()) {
         this.pullEntity(this.hookedIn);
      }

      super.handleEntityEvent(arg0_md603cd2957829654);
   }

   @Nullable
   public Player getPlayerOwner() {
      Entity local1_1_mbb81be524986b61a = this.getOwner();
      return local1_1_mbb81be524986b61a instanceof Player ? (Player)local1_1_mbb81be524986b61a : null;
   }

   @Override
   public void setOwner(@Nullable Entity arg0_mbaf0801a267dfc92) {
      super.setOwner(arg0_mbaf0801a267dfc92);
      this.updateOwnerInfo(this);
   }

   @Override
   protected void onHitEntity(EntityHitResult arg0_m380b633f327775a0) {
      super.onHitEntity(arg0_m380b633f327775a0);
      if (!this.level().isClientSide) {
         this.setHookedEntity(arg0_m380b633f327775a0.getEntity());
      }
   }

   private boolean shouldStopFishing(Player arg0_mf0c0b82ced005e1c) {
      ItemStack local2_1_mf0c0b82ced005e1c = arg0_mf0c0b82ced005e1c.getMainHandItem();
      ItemStack local3_2_mf0c0b82ced005e1c = arg0_mf0c0b82ced005e1c.getOffhandItem();
      boolean local4_3_mf0c0b82ced005e1c = local2_1_mf0c0b82ced005e1c.is(Items.FISHING_ROD);
      boolean local5_4_mf0c0b82ced005e1c = local3_2_mf0c0b82ced005e1c.is(Items.FISHING_ROD);
      if (!arg0_mf0c0b82ced005e1c.isRemoved()
         && arg0_mf0c0b82ced005e1c.isAlive()
         && (local4_3_mf0c0b82ced005e1c || local5_4_mf0c0b82ced005e1c)
         && !(this.distanceToSqr(arg0_mf0c0b82ced005e1c) > 1024.0)) {
         return false;
      }

      this.discard();
      return true;
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m41b32a9805849dfb) {
   }

   private void updateOwnerInfo(@Nullable FishingHook arg0_m3c9bcb3f86491e9b) {
      Player local2_1_m3c9bcb3f86491e9b = this.getPlayerOwner();
      if (local2_1_m3c9bcb3f86491e9b != null) {
         local2_1_m3c9bcb3f86491e9b.fishing = arg0_m3c9bcb3f86491e9b;
      }
   }

   @Override
   protected boolean shouldBounceOnWorldBorder() {
      return true;
   }

   private FishingHook.OpenWaterType getOpenWaterTypeForArea(BlockPos arg0_m074ec022a8c40319, BlockPos arg1_m074ec022a8c40319) {
      return BlockPos.betweenClosedStream(arg0_m074ec022a8c40319, arg1_m074ec022a8c40319)
         .map(this::getOpenWaterTypeForBlock)
         .reduce(
            (arg0_mbcc0b8358d1773ac, arg1_mbcc0b8358d1773ac) -> arg0_mbcc0b8358d1773ac == arg1_mbcc0b8358d1773ac
               ? arg0_mbcc0b8358d1773ac
               : FishingHook.OpenWaterType.INVALID
         )
         .orElse(FishingHook.OpenWaterType.INVALID);
   }

   @Override
   public boolean canUsePortal(boolean arg0_m8b3fd089575154fa) {
      return false;
   }

   @Override
   public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity arg0_mcb2cd5d971cbc115) {
      Entity local2_1_mcb2cd5d971cbc115 = this.getOwner();
      return new ClientboundAddEntityPacket(
         this, arg0_mcb2cd5d971cbc115, local2_1_mcb2cd5d971cbc115 == null ? this.getId() : local2_1_mcb2cd5d971cbc115.getId()
      );
   }

   private boolean calculateOpenWater(BlockPos arg0_m9e0fabbc4c704720) {
      FishingHook.OpenWaterType local2_1_m9e0fabbc4c704720 = FishingHook.OpenWaterType.INVALID;

      for (int local3_2_m9e0fabbc4c704720 = -1; local3_2_m9e0fabbc4c704720 <= 2; local3_2_m9e0fabbc4c704720++) {
         FishingHook.OpenWaterType local4_3_m9e0fabbc4c704720 = this.getOpenWaterTypeForArea(
            arg0_m9e0fabbc4c704720.offset(-2, local3_2_m9e0fabbc4c704720, -2), arg0_m9e0fabbc4c704720.offset(2, local3_2_m9e0fabbc4c704720, 2)
         );
         switch (local4_3_m9e0fabbc4c704720) {
            case ABOVE_WATER:
               if (local2_1_m9e0fabbc4c704720 == FishingHook.OpenWaterType.INVALID) {
                  return false;
               }
               break;
            case INSIDE_WATER:
               if (local2_1_m9e0fabbc4c704720 == FishingHook.OpenWaterType.ABOVE_WATER) {
                  return false;
               }
               break;
            case INVALID:
               return false;
         }

         local2_1_m9e0fabbc4c704720 = local4_3_m9e0fabbc4c704720;
      }

      return true;
   }

   @Override
   public void onClientRemoval() {
      this.updateOwnerInfo(null);
   }

   public int retrieve(ItemStack arg0_m3e299697b0c64e99) {
      Player local2_1_m3e299697b0c64e99 = this.getPlayerOwner();
      if (!this.level().isClientSide && local2_1_m3e299697b0c64e99 != null && !this.shouldStopFishing(local2_1_m3e299697b0c64e99)) {
         int local3_2_m3e299697b0c64e99 = 0;
         if (this.hookedIn != null) {
            this.pullEntity(this.hookedIn);
            CriteriaTriggers.FISHING_ROD_HOOKED.trigger((ServerPlayer)local2_1_m3e299697b0c64e99, arg0_m3e299697b0c64e99, this, Collections.emptyList());
            this.level().broadcastEntityEvent(this, (byte)31);
            local3_2_m3e299697b0c64e99 = this.hookedIn instanceof ItemEntity ? 3 : 5;
         } else if (this.nibble > 0) {
            LootParams local4_6_m3e299697b0c64e99 = new LootParams.Builder((ServerLevel)this.level())
               .withParameter(LootContextParams.ORIGIN, this.position())
               .withParameter(LootContextParams.TOOL, arg0_m3e299697b0c64e99)
               .withParameter(LootContextParams.THIS_ENTITY, this)
               .withLuck(this.luck + local2_1_m3e299697b0c64e99.getLuck())
               .create(LootContextParamSets.FISHING);
            LootTable local5_7_m3e299697b0c64e99 = this.level().getServer().reloadableRegistries().getLootTable(BuiltInLootTables.FISHING);
            List<ItemStack> local6_8_m3e299697b0c64e99 = local5_7_m3e299697b0c64e99.getRandomItems(local4_6_m3e299697b0c64e99);
            CriteriaTriggers.FISHING_ROD_HOOKED.trigger((ServerPlayer)local2_1_m3e299697b0c64e99, arg0_m3e299697b0c64e99, this, local6_8_m3e299697b0c64e99);

            for (ItemStack local8_10_m3e299697b0c64e99 : local6_8_m3e299697b0c64e99) {
               ItemEntity local9_11_m3e299697b0c64e99 = new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(), local8_10_m3e299697b0c64e99);
               double local10_12_m3e299697b0c64e99 = local2_1_m3e299697b0c64e99.getX() - this.getX();
               double local12_13_m3e299697b0c64e99 = local2_1_m3e299697b0c64e99.getY() - this.getY();
               double local14_14_m3e299697b0c64e99 = local2_1_m3e299697b0c64e99.getZ() - this.getZ();
               double local16_15_m3e299697b0c64e99 = 0.1;
               local9_11_m3e299697b0c64e99.setDeltaMovement(
                  local10_12_m3e299697b0c64e99 * 0.1,
                  local12_13_m3e299697b0c64e99 * 0.1
                     + Math.sqrt(
                           Math.sqrt(
                              local10_12_m3e299697b0c64e99 * local10_12_m3e299697b0c64e99
                                 + local12_13_m3e299697b0c64e99 * local12_13_m3e299697b0c64e99
                                 + local14_14_m3e299697b0c64e99 * local14_14_m3e299697b0c64e99
                           )
                        )
                        * 0.08,
                  local14_14_m3e299697b0c64e99 * 0.1
               );
               this.level().addFreshEntity(local9_11_m3e299697b0c64e99);
               local2_1_m3e299697b0c64e99.level()
                  .addFreshEntity(
                     new ExperienceOrb(
                        local2_1_m3e299697b0c64e99.level(),
                        local2_1_m3e299697b0c64e99.getX(),
                        local2_1_m3e299697b0c64e99.getY() + 0.5,
                        local2_1_m3e299697b0c64e99.getZ() + 0.5,
                        this.random.nextInt(6) + 1
                     )
                  );
               if (local8_10_m3e299697b0c64e99.is(ItemTags.FISHES)) {
                  local2_1_m3e299697b0c64e99.awardStat(Stats.FISH_CAUGHT, 1);
               }
            }

            local3_2_m3e299697b0c64e99 = 1;
         }

         if (this.onGround()) {
            local3_2_m3e299697b0c64e99 = 2;
         }

         this.discard();
         return local3_2_m3e299697b0c64e99;
      } else {
         return 0;
      }
   }

   @Nullable
   public Entity getHookedIn() {
      return this.hookedIn;
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_mafca5426e711fc03) {
   }

   @Override
   protected void onHitBlock(BlockHitResult arg0_maa49968ac28856ce) {
      super.onHitBlock(arg0_maa49968ac28856ce);
      this.setDeltaMovement(this.getDeltaMovement().normalize().scale(arg0_maa49968ac28856ce.distanceTo(this)));
   }

   enum FishHookState {
      FLYING,
      HOOKED_IN_ENTITY,
      BOBBING;
   }

   enum OpenWaterType {
      ABOVE_WATER,
      INSIDE_WATER,
      INVALID;
   }
}
