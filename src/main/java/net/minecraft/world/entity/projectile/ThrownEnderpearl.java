package net.minecraft.world.entity.projectile;

import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class ThrownEnderpearl extends ThrowableItemProjectile {
   private long ticketTimer = 0L;

   private void deregisterFromCurrentOwner() {
      if (this.getOwner() instanceof ServerPlayer local1_1_m767a345a1752350c) {
         local1_1_m767a345a1752350c.deregisterEnderPearl(this);
      }
   }

   private static boolean isAllowedToTeleportOwner(Entity arg0_m3d5878e31c7e7844, Level arg1_m3d5878e31c7e7844) {
      if (arg0_m3d5878e31c7e7844.level().dimension() != arg1_m3d5878e31c7e7844.dimension()) {
         return arg0_m3d5878e31c7e7844.canUsePortal(true);
      } else {
         return arg0_m3d5878e31c7e7844 instanceof LivingEntity local2_1_m3d5878e31c7e7844
            ? local2_1_m3d5878e31c7e7844.isAlive() && !local2_1_m3d5878e31c7e7844.isSleeping()
            : arg0_m3d5878e31c7e7844.isAlive();
      }
   }

   @Override
   public boolean canTeleport(Level arg0_m4a7613821cf6034e, Level arg1_m4a7613821cf6034e) {
      return arg0_m4a7613821cf6034e.dimension() == Level.END
            && arg1_m4a7613821cf6034e.dimension() == Level.OVERWORLD
            && this.getOwner() instanceof ServerPlayer local3_1_m4a7613821cf6034e
         ? super.canTeleport(arg0_m4a7613821cf6034e, arg1_m4a7613821cf6034e) && local3_1_m4a7613821cf6034e.seenCredits
         : super.canTeleport(arg0_m4a7613821cf6034e, arg1_m4a7613821cf6034e);
   }

   @Override
   public void setOwner(@Nullable Entity arg0_me86f8e9aa48e7178) {
      this.deregisterFromCurrentOwner();
      super.setOwner(arg0_me86f8e9aa48e7178);
      this.registerToCurrentOwner();
   }

   public ThrownEnderpearl(EntityType<? extends ThrownEnderpearl> arg0_m51bf588b948286f8, Level arg1_m51bf588b948286f8) {
      super(arg0_m51bf588b948286f8, arg1_m51bf588b948286f8);
   }

   @Override
   protected void onHitEntity(EntityHitResult arg0_md641224c421906ca) {
      super.onHitEntity(arg0_md641224c421906ca);
      arg0_md641224c421906ca.getEntity().hurt(this.damageSources().thrown(this, this.getOwner()), 0.0F);
   }

   @Override
   protected void setOwnerThroughUUID(UUID arg0_m4a6cb8bde285209d) {
      this.deregisterFromCurrentOwner();
      super.setOwnerThroughUUID(arg0_m4a6cb8bde285209d);
      this.registerToCurrentOwner();
   }

   @Override
   public void tick() {
      int local1_1_m92e611f489589399 = SectionPos.blockToSectionCoord(this.position().x());
      int local2_2_m92e611f489589399 = SectionPos.blockToSectionCoord(this.position().z());
      Entity local3_3_m92e611f489589399 = this.getOwner();
      if (local3_3_m92e611f489589399 instanceof ServerPlayer local4_4_m92e611f489589399
         && !local3_3_m92e611f489589399.isAlive()
         && local4_4_m92e611f489589399.serverLevel().getGameRules().getBoolean(GameRules.RULE_ENDER_PEARLS_VANISH_ON_DEATH)) {
         this.discard();
      } else {
         super.tick();
      }

      if (this.isAlive()) {
         BlockPos local4_7_m92e611f489589399 = BlockPos.containing(this.position());
         if ((
               --this.ticketTimer <= 0L
                  || local1_1_m92e611f489589399 != SectionPos.blockToSectionCoord(local4_7_m92e611f489589399.getX())
                  || local2_2_m92e611f489589399 != SectionPos.blockToSectionCoord(local4_7_m92e611f489589399.getZ())
            )
            && local3_3_m92e611f489589399 instanceof ServerPlayer local5_9_m92e611f489589399) {
            this.ticketTimer = local5_9_m92e611f489589399.registerAndUpdateEnderPearlTicket(this);
         }
      }
   }

   @Nullable
   @Override
   protected Entity findOwner(UUID arg0_mbb9fdea970a040f1) {
      if (this.level() instanceof ServerLevel local2_1_mbb9fdea970a040f1) {
         Entity local3_2_mbb9fdea970a040f1 = super.findOwner(arg0_mbb9fdea970a040f1);
         if (local3_2_mbb9fdea970a040f1 != null) {
            return local3_2_mbb9fdea970a040f1;
         }

         for (ServerLevel local5_5_mbb9fdea970a040f1 : local2_1_mbb9fdea970a040f1.getServer().getAllLevels()) {
            if (local5_5_mbb9fdea970a040f1 != local2_1_mbb9fdea970a040f1) {
               local3_2_mbb9fdea970a040f1 = local5_5_mbb9fdea970a040f1.getEntity(arg0_mbb9fdea970a040f1);
               if (local3_2_mbb9fdea970a040f1 != null) {
                  return local3_2_mbb9fdea970a040f1;
               }
            }
         }

         return null;
      } else {
         return null;
      }
   }

   @Override
   public void onRemoval(Entity.RemovalReason arg0_mc73303a5d1cebc68) {
      if (arg0_mc73303a5d1cebc68 != Entity.RemovalReason.UNLOADED_WITH_PLAYER) {
         this.deregisterFromCurrentOwner();
      }

      super.onRemoval(arg0_mc73303a5d1cebc68);
   }

   @Nullable
   @Override
   public Entity teleport(TeleportTransition arg0_m66af007584ac9243) {
      Entity local2_1_m66af007584ac9243 = super.teleport(arg0_m66af007584ac9243);
      if (local2_1_m66af007584ac9243 != null) {
         local2_1_m66af007584ac9243.placePortalTicket(BlockPos.containing(local2_1_m66af007584ac9243.position()));
      }

      return local2_1_m66af007584ac9243;
   }

   @Override
   protected void onHit(HitResult arg0_m623e3f457b03d6c1) {
      super.onHit(arg0_m623e3f457b03d6c1);

      for (int local2_1_m623e3f457b03d6c1 = 0; local2_1_m623e3f457b03d6c1 < 32; local2_1_m623e3f457b03d6c1++) {
         this.level()
            .addParticle(
               ParticleTypes.PORTAL,
               this.getX(),
               this.getY() + this.random.nextDouble() * 2.0,
               this.getZ(),
               this.random.nextGaussian(),
               0.0,
               this.random.nextGaussian()
            );
      }

      if (this.level() instanceof ServerLevel local2_3_m623e3f457b03d6c1 && !this.isRemoved()) {
         Entity local3_4_m623e3f457b03d6c1 = this.getOwner();
         if (local3_4_m623e3f457b03d6c1 != null && isAllowedToTeleportOwner(local3_4_m623e3f457b03d6c1, local2_3_m623e3f457b03d6c1)) {
            if (local3_4_m623e3f457b03d6c1.isPassenger()) {
               local3_4_m623e3f457b03d6c1.unRide();
            }

            Vec3 local4_6_m623e3f457b03d6c1 = this.oldPosition();
            if (local3_4_m623e3f457b03d6c1 instanceof ServerPlayer local5_7_m623e3f457b03d6c1) {
               if (local5_7_m623e3f457b03d6c1.connection.isAcceptingMessages()) {
                  if (this.random.nextFloat() < 0.05F && local2_3_m623e3f457b03d6c1.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) {
                     Endermite local6_8_m623e3f457b03d6c1 = EntityType.ENDERMITE.create(local2_3_m623e3f457b03d6c1, EntitySpawnReason.TRIGGERED);
                     if (local6_8_m623e3f457b03d6c1 != null) {
                        local6_8_m623e3f457b03d6c1.moveTo(
                           local3_4_m623e3f457b03d6c1.getX(),
                           local3_4_m623e3f457b03d6c1.getY(),
                           local3_4_m623e3f457b03d6c1.getZ(),
                           local3_4_m623e3f457b03d6c1.getYRot(),
                           local3_4_m623e3f457b03d6c1.getXRot()
                        );
                        local2_3_m623e3f457b03d6c1.addFreshEntity(local6_8_m623e3f457b03d6c1);
                     }
                  }

                  if (this.isOnPortalCooldown()) {
                     local3_4_m623e3f457b03d6c1.setPortalCooldown();
                  }

                  ServerPlayer local6_11_m623e3f457b03d6c1 = local5_7_m623e3f457b03d6c1.teleport(
                     new TeleportTransition(
                        local2_3_m623e3f457b03d6c1,
                        local4_6_m623e3f457b03d6c1,
                        Vec3.ZERO,
                        0.0F,
                        0.0F,
                        Relative.union(Relative.ROTATION, Relative.DELTA),
                        TeleportTransition.DO_NOTHING
                     )
                  );
                  if (local6_11_m623e3f457b03d6c1 != null) {
                     local6_11_m623e3f457b03d6c1.resetFallDistance();
                     local6_11_m623e3f457b03d6c1.resetCurrentImpulseContext();
                     local6_11_m623e3f457b03d6c1.hurtServer(local5_7_m623e3f457b03d6c1.serverLevel(), this.damageSources().enderPearl(), 5.0F);
                  }

                  this.playSound(local2_3_m623e3f457b03d6c1, local4_6_m623e3f457b03d6c1);
               }
            } else {
               Entity local6_15_m623e3f457b03d6c1 = local3_4_m623e3f457b03d6c1.teleport(
                  new TeleportTransition(
                     local2_3_m623e3f457b03d6c1,
                     local4_6_m623e3f457b03d6c1,
                     local3_4_m623e3f457b03d6c1.getDeltaMovement(),
                     local3_4_m623e3f457b03d6c1.getYRot(),
                     local3_4_m623e3f457b03d6c1.getXRot(),
                     TeleportTransition.DO_NOTHING
                  )
               );
               if (local6_15_m623e3f457b03d6c1 != null) {
                  local6_15_m623e3f457b03d6c1.resetFallDistance();
               }

               this.playSound(local2_3_m623e3f457b03d6c1, local4_6_m623e3f457b03d6c1);
            }

            this.discard();
         } else {
            this.discard();
         }
      }
   }

   @Override
   protected Item getDefaultItem() {
      return Items.ENDER_PEARL;
   }

   @Override
   protected void onInsideBlock(BlockState arg0_m1f24935cab65ed61) {
      super.onInsideBlock(arg0_m1f24935cab65ed61);
      if (arg0_m1f24935cab65ed61.is(Blocks.END_GATEWAY) && this.getOwner() instanceof ServerPlayer local2_1_m1f24935cab65ed61) {
         local2_1_m1f24935cab65ed61.onInsideBlock(arg0_m1f24935cab65ed61);
      }
   }

   private void playSound(Level arg0_me85042eed14352a3, Vec3 arg1_me85042eed14352a3) {
      arg0_me85042eed14352a3.playSound(
         null, arg1_me85042eed14352a3.x, arg1_me85042eed14352a3.y, arg1_me85042eed14352a3.z, SoundEvents.PLAYER_TELEPORT, SoundSource.PLAYERS
      );
   }

   private void registerToCurrentOwner() {
      if (this.getOwner() instanceof ServerPlayer local1_1_m0b00a8b4813d4f94) {
         local1_1_m0b00a8b4813d4f94.registerEnderPearl(this);
      }
   }

   public ThrownEnderpearl(Level arg0_m669e8abc0224832e, LivingEntity arg1_m669e8abc0224832e, ItemStack arg2_m669e8abc0224832e) {
      super(EntityType.ENDER_PEARL, arg1_m669e8abc0224832e, arg0_m669e8abc0224832e, arg2_m669e8abc0224832e);
   }
}
