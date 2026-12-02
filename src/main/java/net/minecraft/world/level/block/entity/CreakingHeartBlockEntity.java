package net.minecraft.world.level.block.entity;

import com.mojang.datafixers.util.Either;
import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.TrailParticleOption;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.SpawnUtil;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.creaking.Creaking;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CreakingHeartBlock;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.mutable.Mutable;
import org.apache.commons.lang3.mutable.MutableObject;

public class CreakingHeartBlockEntity extends BlockEntity {
   private static final int PLAYER_DETECTION_RANGE = 32;
   public static final int CREAKING_ROAMING_RADIUS = 32;
   private static final int DISTANCE_CREAKING_TOO_FAR = 34;
   private static final int SPAWN_RANGE_XZ = 16;
   private static final int SPAWN_RANGE_Y = 8;
   private static final int ATTEMPTS_PER_SPAWN = 5;
   private static final int UPDATE_TICKS = 20;
   private static final int UPDATE_TICKS_VARIANCE = 5;
   private static final int HURT_CALL_TOTAL_TICKS = 100;
   private static final int NUMBER_OF_HURT_CALLS = 10;
   private static final int HURT_CALL_INTERVAL = 10;
   private static final int HURT_CALL_PARTICLE_TICKS = 50;
   private static final int MAX_DEPTH = 2;
   private static final int MAX_COUNT = 64;
   private static final int TICKS_GRACE_PERIOD = 30;
   private static final Optional<Creaking> NO_CREAKING = Optional.empty();
   @Nullable
   private Either<Creaking, UUID> creakingInfo;
   private long ticksExisted;
   private int ticker;
   private int emitter;
   @Nullable
   private Vec3 emitterTarget;
   private int outputSignal;

   public void creakingHurt() {
      if (this.getCreakingProtector().orElse(null) instanceof Creaking local1_1_m8d3c3ea46af311f0
         && this.level instanceof ServerLevel local2_2_m8d3c3ea46af311f0
         && this.emitter <= 0) {
         this.emitParticles(local2_2_m8d3c3ea46af311f0, 20, false);
         int local3_3_m8d3c3ea46af311f0 = this.level.getRandom().nextIntBetweenInclusive(2, 3);

         for (int local4_4_m8d3c3ea46af311f0 = 0; local4_4_m8d3c3ea46af311f0 < local3_3_m8d3c3ea46af311f0; local4_4_m8d3c3ea46af311f0++) {
            this.spreadResin().ifPresent(arg0_m50979a36f14839ab -> {
               this.level.playSound((Player)null, arg0_m50979a36f14839ab, SoundEvents.RESIN_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
               this.level.gameEvent(GameEvent.BLOCK_PLACE, arg0_m50979a36f14839ab, GameEvent.Context.of(this.level.getBlockState(arg0_m50979a36f14839ab)));
            });
         }

         this.emitter = 100;
         this.emitterTarget = local1_1_m8d3c3ea46af311f0.getBoundingBox().getCenter();
      }
   }

   public CreakingHeartBlockEntity(BlockPos arg0_me6af935cea3b4a0e, BlockState arg1_me6af935cea3b4a0e) {
      super(BlockEntityType.CREAKING_HEART, arg0_me6af935cea3b4a0e, arg1_me6af935cea3b4a0e);
   }

   public int getAnalogOutputSignal() {
      return this.outputSignal;
   }

   private Optional<BlockPos> spreadResin() {
      Mutable<BlockPos> local1_1_mfb5d9ebd19e59f28 = new MutableObject<>(null);
      BlockPos.breadthFirstTraversal(
         this.worldPosition,
         2,
         64,
         (arg0_md24464583dd4040f, arg1_md24464583dd4040f) -> {
            for (Direction local4_2_md24464583dd4040f : Util.shuffledCopy(Direction.values(), this.level.random)) {
               BlockPos local5_3_md24464583dd4040f = arg0_md24464583dd4040f.relative(local4_2_md24464583dd4040f);
               if (this.level.getBlockState(local5_3_md24464583dd4040f).is(BlockTags.PALE_OAK_LOGS)) {
                  arg1_md24464583dd4040f.accept(local5_3_md24464583dd4040f);
               }
            }
         },
         arg1_m13e436da2af34d73 -> {
            if (!this.level.getBlockState(arg1_m13e436da2af34d73).is(BlockTags.PALE_OAK_LOGS)) {
               return BlockPos.TraversalNodeStatus.ACCEPT;
            }

            for (Direction local4_3_m13e436da2af34d73 : Util.shuffledCopy(Direction.values(), this.level.random)) {
               BlockPos local5_4_m13e436da2af34d73 = arg1_m13e436da2af34d73.relative(local4_3_m13e436da2af34d73);
               BlockState local6_5_m13e436da2af34d73 = this.level.getBlockState(local5_4_m13e436da2af34d73);
               Direction local7_6_m13e436da2af34d73 = local4_3_m13e436da2af34d73.getOpposite();
               if (local6_5_m13e436da2af34d73.isAir()) {
                  local6_5_m13e436da2af34d73 = Blocks.RESIN_CLUMP.defaultBlockState();
               } else if (local6_5_m13e436da2af34d73.is(Blocks.WATER) && local6_5_m13e436da2af34d73.getFluidState().isSource()) {
                  local6_5_m13e436da2af34d73 = Blocks.RESIN_CLUMP.defaultBlockState().setValue(MultifaceBlock.WATERLOGGED, true);
               }

               if (local6_5_m13e436da2af34d73.is(Blocks.RESIN_CLUMP) && !MultifaceBlock.hasFace(local6_5_m13e436da2af34d73, local7_6_m13e436da2af34d73)) {
                  this.level
                     .setBlock(
                        local5_4_m13e436da2af34d73, local6_5_m13e436da2af34d73.setValue(MultifaceBlock.getFaceProperty(local7_6_m13e436da2af34d73), true), 3
                     );
                  local1_1_mfb5d9ebd19e59f28.setValue(local5_4_m13e436da2af34d73);
                  return BlockPos.TraversalNodeStatus.STOP;
               }
            }

            return BlockPos.TraversalNodeStatus.ACCEPT;
         }
      );
      return Optional.ofNullable(local1_1_mfb5d9ebd19e59f28.getValue());
   }

   private void clearCreakingInfo() {
      this.creakingInfo = null;
      this.setChanged();
   }

   @Override
   protected void saveAdditional(CompoundTag arg0_md63533368c8eec66, HolderLookup.Provider arg1_md63533368c8eec66) {
      super.saveAdditional(arg0_md63533368c8eec66, arg1_md63533368c8eec66);
      if (this.creakingInfo != null) {
         arg0_md63533368c8eec66.putUUID("creaking", this.creakingInfo.map(Entity::getUUID, arg0_m2754b47111ecf1b0 -> (UUID)arg0_m2754b47111ecf1b0));
      }
   }

   private double distanceToCreaking() {
      return this.getCreakingProtector()
         .map(arg0_m47d4e35566d523b4 -> Math.sqrt(arg0_m47d4e35566d523b4.distanceToSqr(Vec3.atBottomCenterOf(this.getBlockPos()))))
         .orElse(0.0);
   }

   public void removeProtector(@Nullable DamageSource arg0_m83747a13ea277f2c) {
      if (this.getCreakingProtector().orElse(null) instanceof Creaking local2_1_m83747a13ea277f2c) {
         if (arg0_m83747a13ea277f2c == null) {
            local2_1_m83747a13ea277f2c.tearDown();
         } else {
            local2_1_m83747a13ea277f2c.creakingDeathEffects(arg0_m83747a13ea277f2c);
            local2_1_m83747a13ea277f2c.setTearingDown();
            local2_1_m83747a13ea277f2c.setHealth(0.0F);
         }

         this.clearCreakingInfo();
      }
   }

   public void setCreakingInfo(UUID arg0_m7157281e59b87e6a) {
      this.creakingInfo = Either.right(arg0_m7157281e59b87e6a);
      this.ticksExisted = 0L;
      this.setChanged();
   }

   public int computeAnalogOutputSignal() {
      if (this.creakingInfo != null && !this.getCreakingProtector().isEmpty()) {
         double local1_1_m9d8f7790ee9d6d47 = this.distanceToCreaking();
         double local3_2_m9d8f7790ee9d6d47 = Math.clamp(local1_1_m9d8f7790ee9d6d47, 0.0, 32.0) / 32.0;
         return 15 - (int)Math.floor(local3_2_m9d8f7790ee9d6d47 * 15.0);
      } else {
         return 0;
      }
   }

   public static void serverTick(
      Level arg0_me7a9f2720aeec7b5, BlockPos arg1_me7a9f2720aeec7b5, BlockState arg2_me7a9f2720aeec7b5, CreakingHeartBlockEntity arg3_me7a9f2720aeec7b5
   ) {
      arg3_me7a9f2720aeec7b5.ticksExisted++;
      if (arg0_me7a9f2720aeec7b5 instanceof ServerLevel local4_1_me7a9f2720aeec7b5) {
         int local5_2_me7a9f2720aeec7b5 = arg3_me7a9f2720aeec7b5.computeAnalogOutputSignal();
         if (arg3_me7a9f2720aeec7b5.outputSignal != local5_2_me7a9f2720aeec7b5) {
            arg3_me7a9f2720aeec7b5.outputSignal = local5_2_me7a9f2720aeec7b5;
            arg0_me7a9f2720aeec7b5.updateNeighbourForOutputSignal(arg1_me7a9f2720aeec7b5, Blocks.CREAKING_HEART);
         }

         if (arg3_me7a9f2720aeec7b5.emitter > 0) {
            if (arg3_me7a9f2720aeec7b5.emitter > 50) {
               arg3_me7a9f2720aeec7b5.emitParticles(local4_1_me7a9f2720aeec7b5, 1, true);
               arg3_me7a9f2720aeec7b5.emitParticles(local4_1_me7a9f2720aeec7b5, 1, false);
            }

            if (arg3_me7a9f2720aeec7b5.emitter % 10 == 0 && arg3_me7a9f2720aeec7b5.emitterTarget != null) {
               arg3_me7a9f2720aeec7b5.getCreakingProtector()
                  .ifPresent(arg1_mccf2a94219378624 -> arg3_me7a9f2720aeec7b5.emitterTarget = arg1_mccf2a94219378624.getBoundingBox().getCenter());
               Vec3 local6_5_me7a9f2720aeec7b5 = Vec3.atCenterOf(arg1_me7a9f2720aeec7b5);
               float local7_6_me7a9f2720aeec7b5 = 0.2F + 0.8F * (100 - arg3_me7a9f2720aeec7b5.emitter) / 100.0F;
               Vec3 local8_7_me7a9f2720aeec7b5 = local6_5_me7a9f2720aeec7b5.subtract(arg3_me7a9f2720aeec7b5.emitterTarget)
                  .scale(local7_6_me7a9f2720aeec7b5)
                  .add(arg3_me7a9f2720aeec7b5.emitterTarget);
               BlockPos local9_8_me7a9f2720aeec7b5 = BlockPos.containing(local8_7_me7a9f2720aeec7b5);
               float local10_9_me7a9f2720aeec7b5 = arg3_me7a9f2720aeec7b5.emitter / 2.0F / 100.0F + 0.5F;
               local4_1_me7a9f2720aeec7b5.playSound(
                  (Player)null, local9_8_me7a9f2720aeec7b5, SoundEvents.CREAKING_HEART_HURT, SoundSource.BLOCKS, local10_9_me7a9f2720aeec7b5, 1.0F
               );
            }

            arg3_me7a9f2720aeec7b5.emitter--;
         }

         if (arg3_me7a9f2720aeec7b5.ticker-- < 0) {
            arg3_me7a9f2720aeec7b5.ticker = arg3_me7a9f2720aeec7b5.level == null ? 20 : arg3_me7a9f2720aeec7b5.level.random.nextInt(5) + 20;
            if (arg3_me7a9f2720aeec7b5.creakingInfo == null) {
               if (!CreakingHeartBlock.hasRequiredLogs(arg2_me7a9f2720aeec7b5, arg0_me7a9f2720aeec7b5, arg1_me7a9f2720aeec7b5)) {
                  arg0_me7a9f2720aeec7b5.setBlock(arg1_me7a9f2720aeec7b5, arg2_me7a9f2720aeec7b5.setValue(CreakingHeartBlock.ACTIVE, false), 3);
               } else if (arg2_me7a9f2720aeec7b5.getValue(CreakingHeartBlock.ACTIVE)
                  && CreakingHeartBlock.isNaturalNight(arg0_me7a9f2720aeec7b5)
                  && arg0_me7a9f2720aeec7b5.getDifficulty() != Difficulty.PEACEFUL
                  && local4_1_me7a9f2720aeec7b5.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) {
                  Player local6_15_me7a9f2720aeec7b5 = arg0_me7a9f2720aeec7b5.getNearestPlayer(
                     arg1_me7a9f2720aeec7b5.getX(), arg1_me7a9f2720aeec7b5.getY(), arg1_me7a9f2720aeec7b5.getZ(), 32.0, false
                  );
                  if (local6_15_me7a9f2720aeec7b5 != null) {
                     Creaking local7_16_me7a9f2720aeec7b5 = spawnProtector(local4_1_me7a9f2720aeec7b5, arg3_me7a9f2720aeec7b5);
                     if (local7_16_me7a9f2720aeec7b5 != null) {
                        arg3_me7a9f2720aeec7b5.setCreakingInfo(local7_16_me7a9f2720aeec7b5);
                        local7_16_me7a9f2720aeec7b5.makeSound(SoundEvents.CREAKING_SPAWN);
                        arg0_me7a9f2720aeec7b5.playSound(
                           (Player)null, arg3_me7a9f2720aeec7b5.getBlockPos(), SoundEvents.CREAKING_HEART_SPAWN, SoundSource.BLOCKS, 1.0F, 1.0F
                        );
                     }
                  }
               }
            } else {
               Optional<Creaking> local6_19_me7a9f2720aeec7b5 = arg3_me7a9f2720aeec7b5.getCreakingProtector();
               if (local6_19_me7a9f2720aeec7b5.isPresent()) {
                  Creaking local7_20_me7a9f2720aeec7b5 = local6_19_me7a9f2720aeec7b5.get();
                  if (!CreakingHeartBlock.isNaturalNight(arg0_me7a9f2720aeec7b5)
                     || arg3_me7a9f2720aeec7b5.distanceToCreaking() > 34.0
                     || local7_20_me7a9f2720aeec7b5.playerIsStuckInYou()) {
                     arg3_me7a9f2720aeec7b5.removeProtector(null);
                     return;
                  }

                  if (!CreakingHeartBlock.hasRequiredLogs(arg2_me7a9f2720aeec7b5, arg0_me7a9f2720aeec7b5, arg1_me7a9f2720aeec7b5)
                     && arg3_me7a9f2720aeec7b5.creakingInfo == null) {
                     arg0_me7a9f2720aeec7b5.setBlock(arg1_me7a9f2720aeec7b5, arg2_me7a9f2720aeec7b5.setValue(CreakingHeartBlock.ACTIVE, false), 3);
                  }
               }
            }
         }
      }
   }

   @Override
   protected void loadAdditional(CompoundTag arg0_meafb31cba6c6a9c4, HolderLookup.Provider arg1_meafb31cba6c6a9c4) {
      super.loadAdditional(arg0_meafb31cba6c6a9c4, arg1_meafb31cba6c6a9c4);
      if (arg0_meafb31cba6c6a9c4.contains("creaking")) {
         this.setCreakingInfo(arg0_meafb31cba6c6a9c4.getUUID("creaking"));
      } else {
         this.clearCreakingInfo();
      }
   }

   private Optional<Creaking> getCreakingProtector() {
      if (this.creakingInfo == null) {
         return NO_CREAKING;
      }

      if (this.creakingInfo.left().isPresent()) {
         Creaking local1_2_mbd5146fb28ec3b2c = this.creakingInfo.left().get();
         if (!local1_2_mbd5146fb28ec3b2c.isRemoved()) {
            return Optional.of(local1_2_mbd5146fb28ec3b2c);
         }

         this.setCreakingInfo(local1_2_mbd5146fb28ec3b2c.getUUID());
      }

      if (this.level instanceof ServerLevel local1_5_mbd5146fb28ec3b2c && this.creakingInfo.right().isPresent()) {
         UUID local2_6_mbd5146fb28ec3b2c = this.creakingInfo.right().get();
         if (local1_5_mbd5146fb28ec3b2c.getEntity(local2_6_mbd5146fb28ec3b2c) instanceof Creaking local3_7_mbd5146fb28ec3b2c) {
            this.setCreakingInfo(local3_7_mbd5146fb28ec3b2c);
            return Optional.of(local3_7_mbd5146fb28ec3b2c);
         } else {
            if (this.ticksExisted >= 30L) {
               this.clearCreakingInfo();
            }

            return NO_CREAKING;
         }
      } else {
         return NO_CREAKING;
      }
   }

   private void emitParticles(ServerLevel arg0_mab4ff23e09cd74db, int arg1_mab4ff23e09cd74db, boolean arg2_mab4ff23e09cd74db) {
      if (this.getCreakingProtector().orElse(null) instanceof Creaking local4_1_mab4ff23e09cd74db) {
         int local5_4_mab4ff23e09cd74db = arg2_mab4ff23e09cd74db ? 16545810 : 6250335;
         RandomSource local6_5_mab4ff23e09cd74db = arg0_mab4ff23e09cd74db.random;

         for (double local7_6_mab4ff23e09cd74db = 0.0; local7_6_mab4ff23e09cd74db < arg1_mab4ff23e09cd74db; local7_6_mab4ff23e09cd74db++) {
            AABB local9_7_mab4ff23e09cd74db = local4_1_mab4ff23e09cd74db.getBoundingBox();
            Vec3 local10_8_mab4ff23e09cd74db = local9_7_mab4ff23e09cd74db.getMinPosition()
               .add(
                  local6_5_mab4ff23e09cd74db.nextDouble() * local9_7_mab4ff23e09cd74db.getXsize(),
                  local6_5_mab4ff23e09cd74db.nextDouble() * local9_7_mab4ff23e09cd74db.getYsize(),
                  local6_5_mab4ff23e09cd74db.nextDouble() * local9_7_mab4ff23e09cd74db.getZsize()
               );
            Vec3 local11_9_mab4ff23e09cd74db = Vec3.atLowerCornerOf(this.getBlockPos())
               .add(local6_5_mab4ff23e09cd74db.nextDouble(), local6_5_mab4ff23e09cd74db.nextDouble(), local6_5_mab4ff23e09cd74db.nextDouble());
            if (arg2_mab4ff23e09cd74db) {
               Vec3 local12_10_mab4ff23e09cd74db = local10_8_mab4ff23e09cd74db;
               local10_8_mab4ff23e09cd74db = local11_9_mab4ff23e09cd74db;
               local11_9_mab4ff23e09cd74db = local12_10_mab4ff23e09cd74db;
            }

            TrailParticleOption local12_12_mab4ff23e09cd74db = new TrailParticleOption(
               local11_9_mab4ff23e09cd74db, local5_4_mab4ff23e09cd74db, local6_5_mab4ff23e09cd74db.nextInt(40) + 10
            );
            arg0_mab4ff23e09cd74db.sendParticles(
               local12_12_mab4ff23e09cd74db,
               true,
               true,
               local10_8_mab4ff23e09cd74db.x,
               local10_8_mab4ff23e09cd74db.y,
               local10_8_mab4ff23e09cd74db.z,
               1,
               0.0,
               0.0,
               0.0,
               0.0
            );
         }
      }
   }

   @Override
   public CompoundTag getUpdateTag(HolderLookup.Provider arg0_mdb81bf77a3e5ebdf) {
      return this.saveCustomOnly(arg0_mdb81bf77a3e5ebdf);
   }

   public boolean isProtector(Creaking arg0_m379ec1126c3e14b6) {
      return this.getCreakingProtector().map(arg1_mc4520ea6e5ea3d42 -> arg1_mc4520ea6e5ea3d42 == arg0_m379ec1126c3e14b6).orElse(false);
   }

   @Nullable
   private static Creaking spawnProtector(ServerLevel arg0_mf77f24b8537567f1, CreakingHeartBlockEntity arg1_mf77f24b8537567f1) {
      BlockPos local2_1_mf77f24b8537567f1 = arg1_mf77f24b8537567f1.getBlockPos();
      Optional<Creaking> local3_2_mf77f24b8537567f1 = SpawnUtil.trySpawnMob(
         EntityType.CREAKING,
         EntitySpawnReason.SPAWNER,
         arg0_mf77f24b8537567f1,
         local2_1_mf77f24b8537567f1,
         5,
         16,
         8,
         SpawnUtil.Strategy.ON_TOP_OF_COLLIDER_NO_LEAVES,
         true
      );
      if (local3_2_mf77f24b8537567f1.isEmpty()) {
         return null;
      }

      Creaking local4_4_mf77f24b8537567f1 = local3_2_mf77f24b8537567f1.get();
      arg0_mf77f24b8537567f1.gameEvent(local4_4_mf77f24b8537567f1, GameEvent.ENTITY_PLACE, local4_4_mf77f24b8537567f1.position());
      arg0_mf77f24b8537567f1.broadcastEntityEvent(local4_4_mf77f24b8537567f1, (byte)60);
      local4_4_mf77f24b8537567f1.setTransient(local2_1_mf77f24b8537567f1);
      return local4_4_mf77f24b8537567f1;
   }

   public void setCreakingInfo(Creaking arg0_m1a277b15b12c7d4f) {
      this.creakingInfo = Either.left(arg0_m1a277b15b12c7d4f);
      this.setChanged();
   }

   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }
}
