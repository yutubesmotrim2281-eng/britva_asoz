package net.minecraft.world.level.block.entity;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ConduitBlockEntity extends BlockEntity {
   private static final int BLOCK_REFRESH_RATE = 2;
   private static final int EFFECT_DURATION = 13;
   private static final float ROTATION_SPEED = -0.0375F;
   private static final int MIN_ACTIVE_SIZE = 16;
   private static final int MIN_KILL_SIZE = 42;
   private static final int KILL_RANGE = 8;
   private static final Block[] VALID_BLOCKS = new Block[]{Blocks.PRISMARINE, Blocks.PRISMARINE_BRICKS, Blocks.SEA_LANTERN, Blocks.DARK_PRISMARINE};
   public int tickCount;
   private float activeRotation;
   private boolean isActive;
   private boolean isHunting;
   private final List<BlockPos> effectBlocks = Lists.newArrayList();
   @Nullable
   private LivingEntity destroyTarget;
   @Nullable
   private UUID destroyTargetUUID;
   private long nextAmbientSoundActivation;

   public float getActiveRotation(float arg0_ma0cf3bb254a20c1c) {
      return (this.activeRotation + arg0_ma0cf3bb254a20c1c) * -0.0375F;
   }

   public static void clientTick(
      Level arg0_m9a5fcc7eea56e7a4, BlockPos arg1_m9a5fcc7eea56e7a4, BlockState arg2_m9a5fcc7eea56e7a4, ConduitBlockEntity arg3_m9a5fcc7eea56e7a4
   ) {
      arg3_m9a5fcc7eea56e7a4.tickCount++;
      long local4_1_m9a5fcc7eea56e7a4 = arg0_m9a5fcc7eea56e7a4.getGameTime();
      List<BlockPos> local6_2_m9a5fcc7eea56e7a4 = arg3_m9a5fcc7eea56e7a4.effectBlocks;
      if (local4_1_m9a5fcc7eea56e7a4 % 40L == 0L) {
         arg3_m9a5fcc7eea56e7a4.isActive = updateShape(arg0_m9a5fcc7eea56e7a4, arg1_m9a5fcc7eea56e7a4, local6_2_m9a5fcc7eea56e7a4);
         updateHunting(arg3_m9a5fcc7eea56e7a4, local6_2_m9a5fcc7eea56e7a4);
      }

      updateClientTarget(arg0_m9a5fcc7eea56e7a4, arg1_m9a5fcc7eea56e7a4, arg3_m9a5fcc7eea56e7a4);
      animationTick(
         arg0_m9a5fcc7eea56e7a4, arg1_m9a5fcc7eea56e7a4, local6_2_m9a5fcc7eea56e7a4, arg3_m9a5fcc7eea56e7a4.destroyTarget, arg3_m9a5fcc7eea56e7a4.tickCount
      );
      if (arg3_m9a5fcc7eea56e7a4.isActive()) {
         arg3_m9a5fcc7eea56e7a4.activeRotation++;
      }
   }

   public boolean isActive() {
      return this.isActive;
   }

   private void setHunting(boolean arg0_m7ea23c080a8fdaef) {
      this.isHunting = arg0_m7ea23c080a8fdaef;
   }

   private static void updateHunting(ConduitBlockEntity arg0_m1f496fecb99f62f4, List<BlockPos> arg1_m1f496fecb99f62f4) {
      arg0_m1f496fecb99f62f4.setHunting(arg1_m1f496fecb99f62f4.size() >= 42);
   }

   private static void animationTick(
      Level arg0_md24d7730f8ed9c34,
      BlockPos arg1_md24d7730f8ed9c34,
      List<BlockPos> arg2_md24d7730f8ed9c34,
      @Nullable Entity arg3_md24d7730f8ed9c34,
      int arg4_md24d7730f8ed9c34
   ) {
      RandomSource local5_1_md24d7730f8ed9c34 = arg0_md24d7730f8ed9c34.random;
      double local6_2_md24d7730f8ed9c34 = Mth.sin((arg4_md24d7730f8ed9c34 + 35) * 0.1F) / 2.0F + 0.5F;
      local6_2_md24d7730f8ed9c34 = (local6_2_md24d7730f8ed9c34 * local6_2_md24d7730f8ed9c34 + local6_2_md24d7730f8ed9c34) * 0.3F;
      Vec3 local8_3_md24d7730f8ed9c34 = new Vec3(
         arg1_md24d7730f8ed9c34.getX() + 0.5, arg1_md24d7730f8ed9c34.getY() + 1.5 + local6_2_md24d7730f8ed9c34, arg1_md24d7730f8ed9c34.getZ() + 0.5
      );

      for (BlockPos local10_5_md24d7730f8ed9c34 : arg2_md24d7730f8ed9c34) {
         if (local5_1_md24d7730f8ed9c34.nextInt(50) == 0) {
            BlockPos local11_6_md24d7730f8ed9c34 = local10_5_md24d7730f8ed9c34.subtract(arg1_md24d7730f8ed9c34);
            float local12_7_md24d7730f8ed9c34 = -0.5F + local5_1_md24d7730f8ed9c34.nextFloat() + local11_6_md24d7730f8ed9c34.getX();
            float local13_8_md24d7730f8ed9c34 = -2.0F + local5_1_md24d7730f8ed9c34.nextFloat() + local11_6_md24d7730f8ed9c34.getY();
            float local14_9_md24d7730f8ed9c34 = -0.5F + local5_1_md24d7730f8ed9c34.nextFloat() + local11_6_md24d7730f8ed9c34.getZ();
            arg0_md24d7730f8ed9c34.addParticle(
               ParticleTypes.NAUTILUS,
               local8_3_md24d7730f8ed9c34.x,
               local8_3_md24d7730f8ed9c34.y,
               local8_3_md24d7730f8ed9c34.z,
               local12_7_md24d7730f8ed9c34,
               local13_8_md24d7730f8ed9c34,
               local14_9_md24d7730f8ed9c34
            );
         }
      }

      if (arg3_md24d7730f8ed9c34 != null) {
         Vec3 local9_12_md24d7730f8ed9c34 = new Vec3(arg3_md24d7730f8ed9c34.getX(), arg3_md24d7730f8ed9c34.getEyeY(), arg3_md24d7730f8ed9c34.getZ());
         float local10_13_md24d7730f8ed9c34 = (-0.5F + local5_1_md24d7730f8ed9c34.nextFloat()) * (3.0F + arg3_md24d7730f8ed9c34.getBbWidth());
         float local11_14_md24d7730f8ed9c34 = -1.0F + local5_1_md24d7730f8ed9c34.nextFloat() * arg3_md24d7730f8ed9c34.getBbHeight();
         float local12_15_md24d7730f8ed9c34 = (-0.5F + local5_1_md24d7730f8ed9c34.nextFloat()) * (3.0F + arg3_md24d7730f8ed9c34.getBbWidth());
         Vec3 local13_16_md24d7730f8ed9c34 = new Vec3(local10_13_md24d7730f8ed9c34, local11_14_md24d7730f8ed9c34, local12_15_md24d7730f8ed9c34);
         arg0_md24d7730f8ed9c34.addParticle(
            ParticleTypes.NAUTILUS,
            local9_12_md24d7730f8ed9c34.x,
            local9_12_md24d7730f8ed9c34.y,
            local9_12_md24d7730f8ed9c34.z,
            local13_16_md24d7730f8ed9c34.x,
            local13_16_md24d7730f8ed9c34.y,
            local13_16_md24d7730f8ed9c34.z
         );
      }
   }

   private static boolean updateShape(Level arg0_m122f33431907087c, BlockPos arg1_m122f33431907087c, List<BlockPos> arg2_m122f33431907087c) {
      arg2_m122f33431907087c.clear();

      for (int local3_1_m122f33431907087c = -1; local3_1_m122f33431907087c <= 1; local3_1_m122f33431907087c++) {
         for (int local4_2_m122f33431907087c = -1; local4_2_m122f33431907087c <= 1; local4_2_m122f33431907087c++) {
            for (int local5_3_m122f33431907087c = -1; local5_3_m122f33431907087c <= 1; local5_3_m122f33431907087c++) {
               BlockPos local6_4_m122f33431907087c = arg1_m122f33431907087c.offset(
                  local3_1_m122f33431907087c, local4_2_m122f33431907087c, local5_3_m122f33431907087c
               );
               if (!arg0_m122f33431907087c.isWaterAt(local6_4_m122f33431907087c)) {
                  return false;
               }
            }
         }
      }

      for (int local3_9_m122f33431907087c = -2; local3_9_m122f33431907087c <= 2; local3_9_m122f33431907087c++) {
         for (int local4_10_m122f33431907087c = -2; local4_10_m122f33431907087c <= 2; local4_10_m122f33431907087c++) {
            for (int local5_11_m122f33431907087c = -2; local5_11_m122f33431907087c <= 2; local5_11_m122f33431907087c++) {
               int local6_12_m122f33431907087c = Math.abs(local3_9_m122f33431907087c);
               int local7_13_m122f33431907087c = Math.abs(local4_10_m122f33431907087c);
               int local8_14_m122f33431907087c = Math.abs(local5_11_m122f33431907087c);
               if ((local6_12_m122f33431907087c > 1 || local7_13_m122f33431907087c > 1 || local8_14_m122f33431907087c > 1)
                  && (
                     local3_9_m122f33431907087c == 0 && (local7_13_m122f33431907087c == 2 || local8_14_m122f33431907087c == 2)
                        || local4_10_m122f33431907087c == 0 && (local6_12_m122f33431907087c == 2 || local8_14_m122f33431907087c == 2)
                        || local5_11_m122f33431907087c == 0 && (local6_12_m122f33431907087c == 2 || local7_13_m122f33431907087c == 2)
                  )) {
                  BlockPos local9_19_m122f33431907087c = arg1_m122f33431907087c.offset(
                     local3_9_m122f33431907087c, local4_10_m122f33431907087c, local5_11_m122f33431907087c
                  );
                  BlockState local10_20_m122f33431907087c = arg0_m122f33431907087c.getBlockState(local9_19_m122f33431907087c);

                  for (Block local14_22_m122f33431907087c : VALID_BLOCKS) {
                     if (local10_20_m122f33431907087c.is(local14_22_m122f33431907087c)) {
                        arg2_m122f33431907087c.add(local9_19_m122f33431907087c);
                     }
                  }
               }
            }
         }
      }

      return arg2_m122f33431907087c.size() >= 16;
   }

   public ConduitBlockEntity(BlockPos arg0_me5600a9f02f1cff4, BlockState arg1_me5600a9f02f1cff4) {
      super(BlockEntityType.CONDUIT, arg0_me5600a9f02f1cff4, arg1_me5600a9f02f1cff4);
   }

   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   @Override
   public CompoundTag getUpdateTag(HolderLookup.Provider arg0_medba921880676a12) {
      return this.saveCustomOnly(arg0_medba921880676a12);
   }

   @Override
   protected void loadAdditional(CompoundTag arg0_m0e49c0da164ddb8d, HolderLookup.Provider arg1_m0e49c0da164ddb8d) {
      super.loadAdditional(arg0_m0e49c0da164ddb8d, arg1_m0e49c0da164ddb8d);
      if (arg0_m0e49c0da164ddb8d.hasUUID("Target")) {
         this.destroyTargetUUID = arg0_m0e49c0da164ddb8d.getUUID("Target");
      } else {
         this.destroyTargetUUID = null;
      }
   }

   public static void serverTick(
      Level arg0_m5c0856d68372cea9, BlockPos arg1_m5c0856d68372cea9, BlockState arg2_m5c0856d68372cea9, ConduitBlockEntity arg3_m5c0856d68372cea9
   ) {
      arg3_m5c0856d68372cea9.tickCount++;
      long local4_1_m5c0856d68372cea9 = arg0_m5c0856d68372cea9.getGameTime();
      List<BlockPos> local6_2_m5c0856d68372cea9 = arg3_m5c0856d68372cea9.effectBlocks;
      if (local4_1_m5c0856d68372cea9 % 40L == 0L) {
         boolean local7_3_m5c0856d68372cea9 = updateShape(arg0_m5c0856d68372cea9, arg1_m5c0856d68372cea9, local6_2_m5c0856d68372cea9);
         if (local7_3_m5c0856d68372cea9 != arg3_m5c0856d68372cea9.isActive) {
            SoundEvent local8_6_m5c0856d68372cea9 = local7_3_m5c0856d68372cea9 ? SoundEvents.CONDUIT_ACTIVATE : SoundEvents.CONDUIT_DEACTIVATE;
            arg0_m5c0856d68372cea9.playSound((Player)null, arg1_m5c0856d68372cea9, local8_6_m5c0856d68372cea9, SoundSource.BLOCKS, 1.0F, 1.0F);
         }

         arg3_m5c0856d68372cea9.isActive = local7_3_m5c0856d68372cea9;
         updateHunting(arg3_m5c0856d68372cea9, local6_2_m5c0856d68372cea9);
         if (local7_3_m5c0856d68372cea9) {
            applyEffects(arg0_m5c0856d68372cea9, arg1_m5c0856d68372cea9, local6_2_m5c0856d68372cea9);
            updateDestroyTarget(arg0_m5c0856d68372cea9, arg1_m5c0856d68372cea9, arg2_m5c0856d68372cea9, local6_2_m5c0856d68372cea9, arg3_m5c0856d68372cea9);
         }
      }

      if (arg3_m5c0856d68372cea9.isActive()) {
         if (local4_1_m5c0856d68372cea9 % 80L == 0L) {
            arg0_m5c0856d68372cea9.playSound((Player)null, arg1_m5c0856d68372cea9, SoundEvents.CONDUIT_AMBIENT, SoundSource.BLOCKS, 1.0F, 1.0F);
         }

         if (local4_1_m5c0856d68372cea9 > arg3_m5c0856d68372cea9.nextAmbientSoundActivation) {
            arg3_m5c0856d68372cea9.nextAmbientSoundActivation = local4_1_m5c0856d68372cea9 + 60L + arg0_m5c0856d68372cea9.getRandom().nextInt(40);
            arg0_m5c0856d68372cea9.playSound((Player)null, arg1_m5c0856d68372cea9, SoundEvents.CONDUIT_AMBIENT_SHORT, SoundSource.BLOCKS, 1.0F, 1.0F);
         }
      }
   }

   @Nullable
   private static LivingEntity findDestroyTarget(Level arg0_me69e0c00a5e68a9a, BlockPos arg1_me69e0c00a5e68a9a, UUID arg2_me69e0c00a5e68a9a) {
      List<LivingEntity> local3_1_me69e0c00a5e68a9a = arg0_me69e0c00a5e68a9a.getEntitiesOfClass(
         LivingEntity.class,
         getDestroyRangeAABB(arg1_me69e0c00a5e68a9a),
         arg1_md6a948a93950cc58 -> arg1_md6a948a93950cc58.getUUID().equals(arg2_me69e0c00a5e68a9a)
      );
      return local3_1_me69e0c00a5e68a9a.size() == 1 ? local3_1_me69e0c00a5e68a9a.get(0) : null;
   }

   private static AABB getDestroyRangeAABB(BlockPos arg0_m6d518d2c755090da) {
      int local1_1_m6d518d2c755090da = arg0_m6d518d2c755090da.getX();
      int local2_2_m6d518d2c755090da = arg0_m6d518d2c755090da.getY();
      int local3_3_m6d518d2c755090da = arg0_m6d518d2c755090da.getZ();
      return new AABB(
            local1_1_m6d518d2c755090da,
            local2_2_m6d518d2c755090da,
            local3_3_m6d518d2c755090da,
            local1_1_m6d518d2c755090da + 1,
            local2_2_m6d518d2c755090da + 1,
            local3_3_m6d518d2c755090da + 1
         )
         .inflate(8.0);
   }

   private static void updateDestroyTarget(
      Level arg0_me38d1da0dedfc897,
      BlockPos arg1_me38d1da0dedfc897,
      BlockState arg2_me38d1da0dedfc897,
      List<BlockPos> arg3_me38d1da0dedfc897,
      ConduitBlockEntity arg4_me38d1da0dedfc897
   ) {
      LivingEntity local5_1_me38d1da0dedfc897 = arg4_me38d1da0dedfc897.destroyTarget;
      int local6_2_me38d1da0dedfc897 = arg3_me38d1da0dedfc897.size();
      if (local6_2_me38d1da0dedfc897 < 42) {
         arg4_me38d1da0dedfc897.destroyTarget = null;
      } else if (arg4_me38d1da0dedfc897.destroyTarget == null && arg4_me38d1da0dedfc897.destroyTargetUUID != null) {
         arg4_me38d1da0dedfc897.destroyTarget = findDestroyTarget(arg0_me38d1da0dedfc897, arg1_me38d1da0dedfc897, arg4_me38d1da0dedfc897.destroyTargetUUID);
         arg4_me38d1da0dedfc897.destroyTargetUUID = null;
      } else if (arg4_me38d1da0dedfc897.destroyTarget == null) {
         List<LivingEntity> local7_5_me38d1da0dedfc897 = arg0_me38d1da0dedfc897.getEntitiesOfClass(
            LivingEntity.class,
            getDestroyRangeAABB(arg1_me38d1da0dedfc897),
            arg0_m776c3e2cbbb0ef4d -> arg0_m776c3e2cbbb0ef4d instanceof Enemy && arg0_m776c3e2cbbb0ef4d.isInWaterOrRain()
         );
         if (!local7_5_me38d1da0dedfc897.isEmpty()) {
            arg4_me38d1da0dedfc897.destroyTarget = local7_5_me38d1da0dedfc897.get(arg0_me38d1da0dedfc897.random.nextInt(local7_5_me38d1da0dedfc897.size()));
         }
      } else if (!arg4_me38d1da0dedfc897.destroyTarget.isAlive()
         || !arg1_me38d1da0dedfc897.closerThan(arg4_me38d1da0dedfc897.destroyTarget.blockPosition(), 8.0)) {
         arg4_me38d1da0dedfc897.destroyTarget = null;
      }

      if (arg4_me38d1da0dedfc897.destroyTarget != null) {
         arg0_me38d1da0dedfc897.playSound(
            null,
            arg4_me38d1da0dedfc897.destroyTarget.getX(),
            arg4_me38d1da0dedfc897.destroyTarget.getY(),
            arg4_me38d1da0dedfc897.destroyTarget.getZ(),
            SoundEvents.CONDUIT_ATTACK_TARGET,
            SoundSource.BLOCKS,
            1.0F,
            1.0F
         );
         arg4_me38d1da0dedfc897.destroyTarget.hurt(arg0_me38d1da0dedfc897.damageSources().magic(), 4.0F);
      }

      if (local5_1_me38d1da0dedfc897 != arg4_me38d1da0dedfc897.destroyTarget) {
         arg0_me38d1da0dedfc897.sendBlockUpdated(arg1_me38d1da0dedfc897, arg2_me38d1da0dedfc897, arg2_me38d1da0dedfc897, 2);
      }
   }

   @Override
   protected void saveAdditional(CompoundTag arg0_m30f5c88299518506, HolderLookup.Provider arg1_m30f5c88299518506) {
      super.saveAdditional(arg0_m30f5c88299518506, arg1_m30f5c88299518506);
      if (this.destroyTarget != null) {
         arg0_m30f5c88299518506.putUUID("Target", this.destroyTarget.getUUID());
      }
   }

   public boolean isHunting() {
      return this.isHunting;
   }

   private static void updateClientTarget(Level arg0_m18374f5e182e4114, BlockPos arg1_m18374f5e182e4114, ConduitBlockEntity arg2_m18374f5e182e4114) {
      if (arg2_m18374f5e182e4114.destroyTargetUUID == null) {
         arg2_m18374f5e182e4114.destroyTarget = null;
      } else if (arg2_m18374f5e182e4114.destroyTarget == null
         || !arg2_m18374f5e182e4114.destroyTarget.getUUID().equals(arg2_m18374f5e182e4114.destroyTargetUUID)) {
         arg2_m18374f5e182e4114.destroyTarget = findDestroyTarget(arg0_m18374f5e182e4114, arg1_m18374f5e182e4114, arg2_m18374f5e182e4114.destroyTargetUUID);
         if (arg2_m18374f5e182e4114.destroyTarget == null) {
            arg2_m18374f5e182e4114.destroyTargetUUID = null;
         }
      }
   }

   private static void applyEffects(Level arg0_mba4ebc1b8552fdef, BlockPos arg1_mba4ebc1b8552fdef, List<BlockPos> arg2_mba4ebc1b8552fdef) {
      int local3_1_mba4ebc1b8552fdef = arg2_mba4ebc1b8552fdef.size();
      int local4_2_mba4ebc1b8552fdef = local3_1_mba4ebc1b8552fdef / 7 * 16;
      int local5_3_mba4ebc1b8552fdef = arg1_mba4ebc1b8552fdef.getX();
      int local6_4_mba4ebc1b8552fdef = arg1_mba4ebc1b8552fdef.getY();
      int local7_5_mba4ebc1b8552fdef = arg1_mba4ebc1b8552fdef.getZ();
      AABB local8_6_mba4ebc1b8552fdef = new AABB(
            local5_3_mba4ebc1b8552fdef,
            local6_4_mba4ebc1b8552fdef,
            local7_5_mba4ebc1b8552fdef,
            local5_3_mba4ebc1b8552fdef + 1,
            local6_4_mba4ebc1b8552fdef + 1,
            local7_5_mba4ebc1b8552fdef + 1
         )
         .inflate(local4_2_mba4ebc1b8552fdef)
         .expandTowards(0.0, arg0_mba4ebc1b8552fdef.getHeight(), 0.0);
      List<Player> local9_7_mba4ebc1b8552fdef = arg0_mba4ebc1b8552fdef.getEntitiesOfClass(Player.class, local8_6_mba4ebc1b8552fdef);
      if (!local9_7_mba4ebc1b8552fdef.isEmpty()) {
         for (Player local11_9_mba4ebc1b8552fdef : local9_7_mba4ebc1b8552fdef) {
            if (arg1_mba4ebc1b8552fdef.closerThan(local11_9_mba4ebc1b8552fdef.blockPosition(), local4_2_mba4ebc1b8552fdef)
               && local11_9_mba4ebc1b8552fdef.isInWaterOrRain()) {
               local11_9_mba4ebc1b8552fdef.addEffect(new MobEffectInstance(MobEffects.CONDUIT_POWER, 260, 0, true, true));
            }
         }
      }
   }
}
