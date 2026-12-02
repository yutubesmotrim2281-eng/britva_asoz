package net.minecraft.world.entity.boss.enderdragon;

import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhaseManager;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.end.EndDragonFight;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.EndPodiumFeature;
import net.minecraft.world.level.pathfinder.BinaryHeap;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

public class EnderDragon extends Mob implements Enemy {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final EntityDataAccessor<Integer> DATA_PHASE = SynchedEntityData.defineId(EnderDragon.class, EntityDataSerializers.INT);
   private static final TargetingConditions CRYSTAL_DESTROY_TARGETING = TargetingConditions.forCombat().range(64.0);
   private static final int GROWL_INTERVAL_MIN = 200;
   private static final int GROWL_INTERVAL_MAX = 400;
   private static final float SITTING_ALLOWED_DAMAGE_PERCENTAGE = 0.25F;
   private static final String DRAGON_DEATH_TIME_KEY = "DragonDeathTime";
   private static final String DRAGON_PHASE_KEY = "DragonPhase";
   public final DragonFlightHistory flightHistory = new DragonFlightHistory();
   private final EnderDragonPart[] subEntities;
   public final EnderDragonPart head;
   private final EnderDragonPart neck;
   private final EnderDragonPart body;
   private final EnderDragonPart tail1;
   private final EnderDragonPart tail2;
   private final EnderDragonPart tail3;
   private final EnderDragonPart wing1;
   private final EnderDragonPart wing2;
   public float oFlapTime;
   public float flapTime;
   public boolean inWall;
   public int dragonDeathTime;
   public float yRotA;
   @Nullable
   public EndCrystal nearestCrystal;
   @Nullable
   private EndDragonFight dragonFight;
   private BlockPos fightOrigin = BlockPos.ZERO;
   private final EnderDragonPhaseManager phaseManager;
   private int growlTime = 100;
   private float sittingDamageReceived;
   private final Node[] nodes = new Node[24];
   private final int[] nodeAdjacency = new int[24];
   private final BinaryHeap openSet = new BinaryHeap();

   private void hurt(ServerLevel arg0_m4fcc4d0d562b5efa, List<Entity> arg1_m4fcc4d0d562b5efa) {
      for (Entity local4_2_m4fcc4d0d562b5efa : arg1_m4fcc4d0d562b5efa) {
         if (local4_2_m4fcc4d0d562b5efa instanceof LivingEntity) {
            DamageSource local5_3_m4fcc4d0d562b5efa = this.damageSources().mobAttack(this);
            local4_2_m4fcc4d0d562b5efa.hurtServer(arg0_m4fcc4d0d562b5efa, local5_3_m4fcc4d0d562b5efa, 10.0F);
            EnchantmentHelper.doPostAttackEffects(arg0_m4fcc4d0d562b5efa, local4_2_m4fcc4d0d562b5efa, local5_3_m4fcc4d0d562b5efa);
         }
      }
   }

   @Override
   public void recreateFromPacket(ClientboundAddEntityPacket arg0_mafacf20a2dbaf9d0) {
      super.recreateFromPacket(arg0_mafacf20a2dbaf9d0);
      EnderDragonPart[] local2_1_mafacf20a2dbaf9d0 = this.getSubEntities();

      for (int local3_2_mafacf20a2dbaf9d0 = 0; local3_2_mafacf20a2dbaf9d0 < local2_1_mafacf20a2dbaf9d0.length; local3_2_mafacf20a2dbaf9d0++) {
         local2_1_mafacf20a2dbaf9d0[local3_2_mafacf20a2dbaf9d0].setId(local3_2_mafacf20a2dbaf9d0 + arg0_mafacf20a2dbaf9d0.getId() + 1);
      }
   }

   public EnderDragonPart[] getSubEntities() {
      return this.subEntities;
   }

   public int findClosestNode() {
      if (this.nodes[0] == null) {
         for (int local1_1_m6b00933c762cdade = 0; local1_1_m6b00933c762cdade < 24; local1_1_m6b00933c762cdade++) {
            int local2_2_m6b00933c762cdade = 5;
            int local3_3_m6b00933c762cdade;
            int local4_4_m6b00933c762cdade;
            if (local1_1_m6b00933c762cdade < 12) {
               local3_3_m6b00933c762cdade = Mth.floor(60.0F * Mth.cos(2.0F * ((float) -Math.PI + (float) (Math.PI / 12) * local1_1_m6b00933c762cdade)));
               local4_4_m6b00933c762cdade = Mth.floor(60.0F * Mth.sin(2.0F * ((float) -Math.PI + (float) (Math.PI / 12) * local1_1_m6b00933c762cdade)));
            } else if (local1_1_m6b00933c762cdade < 20) {
               int local5_6_m6b00933c762cdade = local1_1_m6b00933c762cdade - 12;
               local3_3_m6b00933c762cdade = Mth.floor(40.0F * Mth.cos(2.0F * ((float) -Math.PI + (float) (Math.PI / 8) * local5_6_m6b00933c762cdade)));
               local4_4_m6b00933c762cdade = Mth.floor(40.0F * Mth.sin(2.0F * ((float) -Math.PI + (float) (Math.PI / 8) * local5_6_m6b00933c762cdade)));
               local2_2_m6b00933c762cdade += 10;
            } else {
               int local5_11_m6b00933c762cdade = local1_1_m6b00933c762cdade - 20;
               local3_3_m6b00933c762cdade = Mth.floor(20.0F * Mth.cos(2.0F * ((float) -Math.PI + (float) (Math.PI / 4) * local5_11_m6b00933c762cdade)));
               local4_4_m6b00933c762cdade = Mth.floor(20.0F * Mth.sin(2.0F * ((float) -Math.PI + (float) (Math.PI / 4) * local5_11_m6b00933c762cdade)));
            }

            int local5_14_m6b00933c762cdade = Math.max(
               73,
               this.level()
                     .getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(local3_3_m6b00933c762cdade, 0, local4_4_m6b00933c762cdade))
                     .getY()
                  + local2_2_m6b00933c762cdade
            );
            this.nodes[local1_1_m6b00933c762cdade] = new Node(local3_3_m6b00933c762cdade, local5_14_m6b00933c762cdade, local4_4_m6b00933c762cdade);
         }

         this.nodeAdjacency[0] = 6146;
         this.nodeAdjacency[1] = 8197;
         this.nodeAdjacency[2] = 8202;
         this.nodeAdjacency[3] = 16404;
         this.nodeAdjacency[4] = 32808;
         this.nodeAdjacency[5] = 32848;
         this.nodeAdjacency[6] = 65696;
         this.nodeAdjacency[7] = 131392;
         this.nodeAdjacency[8] = 131712;
         this.nodeAdjacency[9] = 263424;
         this.nodeAdjacency[10] = 526848;
         this.nodeAdjacency[11] = 525313;
         this.nodeAdjacency[12] = 1581057;
         this.nodeAdjacency[13] = 3166214;
         this.nodeAdjacency[14] = 2138120;
         this.nodeAdjacency[15] = 6373424;
         this.nodeAdjacency[16] = 4358208;
         this.nodeAdjacency[17] = 12910976;
         this.nodeAdjacency[18] = 9044480;
         this.nodeAdjacency[19] = 9706496;
         this.nodeAdjacency[20] = 15216640;
         this.nodeAdjacency[21] = 13688832;
         this.nodeAdjacency[22] = 11763712;
         this.nodeAdjacency[23] = 8257536;
      }

      return this.findClosestNode(this.getX(), this.getY(), this.getZ());
   }

   @Override
   public SoundSource getSoundSource() {
      return SoundSource.HOSTILE;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m6eaa93e53f8063c4) {
      super.defineSynchedData(arg0_m6eaa93e53f8063c4);
      arg0_m6eaa93e53f8063c4.define(DATA_PHASE, EnderDragonPhase.HOVERING.getId());
   }

   public Vec3 getHeadLookVector(float arg0_me91a3f7a5fe80d87) {
      DragonPhaseInstance local2_1_me91a3f7a5fe80d87 = this.phaseManager.getCurrentPhase();
      EnderDragonPhase<? extends DragonPhaseInstance> local3_2_me91a3f7a5fe80d87 = local2_1_me91a3f7a5fe80d87.getPhase();
      Vec3 local4_9_me91a3f7a5fe80d87;
      if (local3_2_me91a3f7a5fe80d87 == EnderDragonPhase.LANDING || local3_2_me91a3f7a5fe80d87 == EnderDragonPhase.TAKEOFF) {
         BlockPos local5_4_me91a3f7a5fe80d87 = this.level()
            .getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, EndPodiumFeature.getLocation(this.fightOrigin));
         float local6_5_me91a3f7a5fe80d87 = Math.max((float)Math.sqrt(local5_4_me91a3f7a5fe80d87.distToCenterSqr(this.position())) / 4.0F, 1.0F);
         float local7_6_me91a3f7a5fe80d87 = 6.0F / local6_5_me91a3f7a5fe80d87;
         float local8_7_me91a3f7a5fe80d87 = this.getXRot();
         float local9_8_me91a3f7a5fe80d87 = 1.5F;
         this.setXRot(-local7_6_me91a3f7a5fe80d87 * 1.5F * 5.0F);
         local4_9_me91a3f7a5fe80d87 = this.getViewVector(arg0_me91a3f7a5fe80d87);
         this.setXRot(local8_7_me91a3f7a5fe80d87);
      } else if (local2_1_me91a3f7a5fe80d87.isSitting()) {
         float local5_12_me91a3f7a5fe80d87 = this.getXRot();
         float local6_13_me91a3f7a5fe80d87 = 1.5F;
         this.setXRot(-45.0F);
         local4_9_me91a3f7a5fe80d87 = this.getViewVector(arg0_me91a3f7a5fe80d87);
         this.setXRot(local5_12_me91a3f7a5fe80d87);
      } else {
         local4_9_me91a3f7a5fe80d87 = this.getViewVector(arg0_me91a3f7a5fe80d87);
      }

      return local4_9_me91a3f7a5fe80d87;
   }

   public EnderDragonPhaseManager getPhaseManager() {
      return this.phaseManager;
   }

   @Override
   protected void tickDeath() {
      if (this.dragonFight != null) {
         this.dragonFight.updateDragon(this);
      }

      this.dragonDeathTime++;
      if (this.dragonDeathTime >= 180 && this.dragonDeathTime <= 200) {
         float local1_2_mb719eac331dee669 = (this.random.nextFloat() - 0.5F) * 8.0F;
         float local2_3_mb719eac331dee669 = (this.random.nextFloat() - 0.5F) * 4.0F;
         float local3_4_mb719eac331dee669 = (this.random.nextFloat() - 0.5F) * 8.0F;
         this.level()
            .addParticle(
               ParticleTypes.EXPLOSION_EMITTER,
               this.getX() + local1_2_mb719eac331dee669,
               this.getY() + 2.0 + local2_3_mb719eac331dee669,
               this.getZ() + local3_4_mb719eac331dee669,
               0.0,
               0.0,
               0.0
            );
      }

      int local1_6_mb719eac331dee669 = 500;
      if (this.dragonFight != null && !this.dragonFight.hasPreviouslyKilledDragon()) {
         local1_6_mb719eac331dee669 = 12000;
      }

      if (this.level() instanceof ServerLevel local2_8_mb719eac331dee669) {
         if (this.dragonDeathTime > 150 && this.dragonDeathTime % 5 == 0 && local2_8_mb719eac331dee669.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
            ExperienceOrb.award(local2_8_mb719eac331dee669, this.position(), Mth.floor(local1_6_mb719eac331dee669 * 0.08F));
         }

         if (this.dragonDeathTime == 1 && !this.isSilent()) {
            local2_8_mb719eac331dee669.globalLevelEvent(1028, this.blockPosition(), 0);
         }
      }

      Vec3 local2_11_mb719eac331dee669 = new Vec3(0.0, 0.1F, 0.0);
      this.move(MoverType.SELF, local2_11_mb719eac331dee669);

      for (EnderDragonPart local6_13_mb719eac331dee669 : this.subEntities) {
         local6_13_mb719eac331dee669.setOldPosAndRot();
         local6_13_mb719eac331dee669.setPos(local6_13_mb719eac331dee669.position().add(local2_11_mb719eac331dee669));
      }

      if (this.dragonDeathTime == 200 && this.level() instanceof ServerLevel local3_16_mb719eac331dee669) {
         if (local3_16_mb719eac331dee669.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
            ExperienceOrb.award(local3_16_mb719eac331dee669, this.position(), Mth.floor(local1_6_mb719eac331dee669 * 0.2F));
         }

         if (this.dragonFight != null) {
            this.dragonFight.setDragonKilled(this);
         }

         this.remove(Entity.RemovalReason.KILLED);
         this.gameEvent(GameEvent.ENTITY_DIE);
      }
   }

   public void setFightOrigin(BlockPos arg0_m18041f4bb17567b3) {
      this.fightOrigin = arg0_m18041f4bb17567b3;
   }

   public BlockPos getFightOrigin() {
      return this.fightOrigin;
   }

   @Override
   protected boolean canRide(Entity arg0_m1a9606fbe64ef204) {
      return false;
   }

   @Override
   public boolean hurtServer(ServerLevel arg0_mc4fbbbd30774c657, DamageSource arg1_mc4fbbbd30774c657, float arg2_mc4fbbbd30774c657) {
      return this.hurt(arg0_mc4fbbbd30774c657, this.body, arg1_mc4fbbbd30774c657, arg2_mc4fbbbd30774c657);
   }

   @Override
   public void aiStep() {
      this.processFlappingMovement();
      if (this.level().isClientSide) {
         this.setHealth(this.getHealth());
         if (!this.isSilent() && !this.phaseManager.getCurrentPhase().isSitting() && --this.growlTime < 0) {
            this.level()
               .playLocalSound(
                  this.getX(),
                  this.getY(),
                  this.getZ(),
                  SoundEvents.ENDER_DRAGON_GROWL,
                  this.getSoundSource(),
                  2.5F,
                  0.8F + this.random.nextFloat() * 0.3F,
                  false
               );
            this.growlTime = 200 + this.random.nextInt(200);
         }
      }

      if (this.dragonFight == null && this.level() instanceof ServerLevel local1_2_m54c0677b50863218) {
         EndDragonFight local2_3_m54c0677b50863218 = local1_2_m54c0677b50863218.getDragonFight();
         if (local2_3_m54c0677b50863218 != null && this.getUUID().equals(local2_3_m54c0677b50863218.getDragonUUID())) {
            this.dragonFight = local2_3_m54c0677b50863218;
         }
      }

      this.oFlapTime = this.flapTime;
      if (this.isDeadOrDying()) {
         float local1_5_m54c0677b50863218 = (this.random.nextFloat() - 0.5F) * 8.0F;
         float local2_6_m54c0677b50863218 = (this.random.nextFloat() - 0.5F) * 4.0F;
         float local3_7_m54c0677b50863218 = (this.random.nextFloat() - 0.5F) * 8.0F;
         this.level()
            .addParticle(
               ParticleTypes.EXPLOSION,
               this.getX() + local1_5_m54c0677b50863218,
               this.getY() + 2.0 + local2_6_m54c0677b50863218,
               this.getZ() + local3_7_m54c0677b50863218,
               0.0,
               0.0,
               0.0
            );
      } else {
         this.checkCrystals();
         Vec3 local1_10_m54c0677b50863218 = this.getDeltaMovement();
         float local2_11_m54c0677b50863218 = 0.2F / ((float)local1_10_m54c0677b50863218.horizontalDistance() * 10.0F + 1.0F);
         local2_11_m54c0677b50863218 *= (float)Math.pow(2.0, local1_10_m54c0677b50863218.y);
         if (this.phaseManager.getCurrentPhase().isSitting()) {
            this.flapTime += 0.1F;
         } else if (this.inWall) {
            this.flapTime += local2_11_m54c0677b50863218 * 0.5F;
         } else {
            this.flapTime += local2_11_m54c0677b50863218;
         }

         this.setYRot(Mth.wrapDegrees(this.getYRot()));
         if (this.isNoAi()) {
            this.flapTime = 0.5F;
         } else {
            this.flightHistory.record(this.getY(), this.getYRot());
            if (this.level() instanceof ServerLevel local3_16_m54c0677b50863218) {
               DragonPhaseInstance local4_17_m54c0677b50863218 = this.phaseManager.getCurrentPhase();
               local4_17_m54c0677b50863218.doServerTick(local3_16_m54c0677b50863218);
               if (this.phaseManager.getCurrentPhase() != local4_17_m54c0677b50863218) {
                  local4_17_m54c0677b50863218 = this.phaseManager.getCurrentPhase();
                  local4_17_m54c0677b50863218.doServerTick(local3_16_m54c0677b50863218);
               }

               Vec3 local5_19_m54c0677b50863218 = local4_17_m54c0677b50863218.getFlyTargetLocation();
               if (local5_19_m54c0677b50863218 != null) {
                  double local6_20_m54c0677b50863218 = local5_19_m54c0677b50863218.x - this.getX();
                  double local8_21_m54c0677b50863218 = local5_19_m54c0677b50863218.y - this.getY();
                  double local10_22_m54c0677b50863218 = local5_19_m54c0677b50863218.z - this.getZ();
                  double local12_23_m54c0677b50863218 = local6_20_m54c0677b50863218 * local6_20_m54c0677b50863218
                     + local8_21_m54c0677b50863218 * local8_21_m54c0677b50863218
                     + local10_22_m54c0677b50863218 * local10_22_m54c0677b50863218;
                  float local14_24_m54c0677b50863218 = local4_17_m54c0677b50863218.getFlySpeed();
                  double local15_25_m54c0677b50863218 = Math.sqrt(
                     local6_20_m54c0677b50863218 * local6_20_m54c0677b50863218 + local10_22_m54c0677b50863218 * local10_22_m54c0677b50863218
                  );
                  if (local15_25_m54c0677b50863218 > 0.0) {
                     local8_21_m54c0677b50863218 = Mth.clamp(
                        local8_21_m54c0677b50863218 / local15_25_m54c0677b50863218, -local14_24_m54c0677b50863218, local14_24_m54c0677b50863218
                     );
                  }

                  this.setDeltaMovement(this.getDeltaMovement().add(0.0, local8_21_m54c0677b50863218 * 0.01, 0.0));
                  this.setYRot(Mth.wrapDegrees(this.getYRot()));
                  Vec3 local17_27_m54c0677b50863218 = local5_19_m54c0677b50863218.subtract(this.getX(), this.getY(), this.getZ()).normalize();
                  Vec3 local18_28_m54c0677b50863218 = new Vec3(
                        Mth.sin(this.getYRot() * (float) (Math.PI / 180.0)), this.getDeltaMovement().y, -Mth.cos(this.getYRot() * (float) (Math.PI / 180.0))
                     )
                     .normalize();
                  float local19_29_m54c0677b50863218 = Math.max(((float)local18_28_m54c0677b50863218.dot(local17_27_m54c0677b50863218) + 0.5F) / 1.5F, 0.0F);
                  if (Math.abs(local6_20_m54c0677b50863218) > 1.0E-5F || Math.abs(local10_22_m54c0677b50863218) > 1.0E-5F) {
                     float local20_31_m54c0677b50863218 = Mth.clamp(
                        Mth.wrapDegrees(
                           180.0F - (float)Mth.atan2(local6_20_m54c0677b50863218, local10_22_m54c0677b50863218) * (180.0F / (float)Math.PI) - this.getYRot()
                        ),
                        -50.0F,
                        50.0F
                     );
                     this.yRotA *= 0.8F;
                     this.yRotA = this.yRotA + local20_31_m54c0677b50863218 * local4_17_m54c0677b50863218.getTurnSpeed();
                     this.setYRot(this.getYRot() + this.yRotA * 0.1F);
                  }

                  float local20_33_m54c0677b50863218 = (float)(2.0 / (local12_23_m54c0677b50863218 + 1.0));
                  float local21_34_m54c0677b50863218 = 0.06F;
                  this.moveRelative(
                     0.06F * (local19_29_m54c0677b50863218 * local20_33_m54c0677b50863218 + (1.0F - local20_33_m54c0677b50863218)), new Vec3(0.0, 0.0, -1.0)
                  );
                  if (this.inWall) {
                     this.move(MoverType.SELF, this.getDeltaMovement().scale(0.8F));
                  } else {
                     this.move(MoverType.SELF, this.getDeltaMovement());
                  }

                  Vec3 local22_37_m54c0677b50863218 = this.getDeltaMovement().normalize();
                  double local23_38_m54c0677b50863218 = 0.8 + 0.15 * (local22_37_m54c0677b50863218.dot(local18_28_m54c0677b50863218) + 1.0) / 2.0;
                  this.setDeltaMovement(this.getDeltaMovement().multiply(local23_38_m54c0677b50863218, 0.91F, local23_38_m54c0677b50863218));
               }
            } else {
               if (this.lerpSteps > 0) {
                  this.lerpPositionAndRotationStep(this.lerpSteps, this.lerpX, this.lerpY, this.lerpZ, this.lerpYRot, this.lerpXRot);
                  this.lerpSteps--;
               }

               this.phaseManager.getCurrentPhase().doClientTick();
            }

            if (!this.level().isClientSide()) {
               this.applyEffectsFromBlocks();
            }

            this.yBodyRot = this.getYRot();
            Vec3[] local3_44_m54c0677b50863218 = new Vec3[this.subEntities.length];

            for (int local4_45_m54c0677b50863218 = 0; local4_45_m54c0677b50863218 < this.subEntities.length; local4_45_m54c0677b50863218++) {
               local3_44_m54c0677b50863218[local4_45_m54c0677b50863218] = new Vec3(
                  this.subEntities[local4_45_m54c0677b50863218].getX(),
                  this.subEntities[local4_45_m54c0677b50863218].getY(),
                  this.subEntities[local4_45_m54c0677b50863218].getZ()
               );
            }

            float local4_47_m54c0677b50863218 = (float)(this.flightHistory.get(5).y() - this.flightHistory.get(10).y()) * 10.0F * (float) (Math.PI / 180.0);
            float local5_48_m54c0677b50863218 = Mth.cos(local4_47_m54c0677b50863218);
            float local6_49_m54c0677b50863218 = Mth.sin(local4_47_m54c0677b50863218);
            float local7_50_m54c0677b50863218 = this.getYRot() * (float) (Math.PI / 180.0);
            float local8_51_m54c0677b50863218 = Mth.sin(local7_50_m54c0677b50863218);
            float local9_52_m54c0677b50863218 = Mth.cos(local7_50_m54c0677b50863218);
            this.tickPart(this.body, local8_51_m54c0677b50863218 * 0.5F, 0.0, -local9_52_m54c0677b50863218 * 0.5F);
            this.tickPart(this.wing1, local9_52_m54c0677b50863218 * 4.5F, 2.0, local8_51_m54c0677b50863218 * 4.5F);
            this.tickPart(this.wing2, local9_52_m54c0677b50863218 * -4.5F, 2.0, local8_51_m54c0677b50863218 * -4.5F);
            if (this.level() instanceof ServerLevel local10_53_m54c0677b50863218 && this.hurtTime == 0) {
               this.knockBack(
                  local10_53_m54c0677b50863218,
                  local10_53_m54c0677b50863218.getEntities(
                     this, this.wing1.getBoundingBox().inflate(4.0, 2.0, 4.0).move(0.0, -2.0, 0.0), EntitySelector.NO_CREATIVE_OR_SPECTATOR
                  )
               );
               this.knockBack(
                  local10_53_m54c0677b50863218,
                  local10_53_m54c0677b50863218.getEntities(
                     this, this.wing2.getBoundingBox().inflate(4.0, 2.0, 4.0).move(0.0, -2.0, 0.0), EntitySelector.NO_CREATIVE_OR_SPECTATOR
                  )
               );
               this.hurt(
                  local10_53_m54c0677b50863218,
                  local10_53_m54c0677b50863218.getEntities(this, this.head.getBoundingBox().inflate(1.0), EntitySelector.NO_CREATIVE_OR_SPECTATOR)
               );
               this.hurt(
                  local10_53_m54c0677b50863218,
                  local10_53_m54c0677b50863218.getEntities(this, this.neck.getBoundingBox().inflate(1.0), EntitySelector.NO_CREATIVE_OR_SPECTATOR)
               );
            }

            float local10_55_m54c0677b50863218 = Mth.sin(this.getYRot() * (float) (Math.PI / 180.0) - this.yRotA * 0.01F);
            float local11_56_m54c0677b50863218 = Mth.cos(this.getYRot() * (float) (Math.PI / 180.0) - this.yRotA * 0.01F);
            float local12_57_m54c0677b50863218 = this.getHeadYOffset();
            this.tickPart(
               this.head,
               local10_55_m54c0677b50863218 * 6.5F * local5_48_m54c0677b50863218,
               local12_57_m54c0677b50863218 + local6_49_m54c0677b50863218 * 6.5F,
               -local11_56_m54c0677b50863218 * 6.5F * local5_48_m54c0677b50863218
            );
            this.tickPart(
               this.neck,
               local10_55_m54c0677b50863218 * 5.5F * local5_48_m54c0677b50863218,
               local12_57_m54c0677b50863218 + local6_49_m54c0677b50863218 * 5.5F,
               -local11_56_m54c0677b50863218 * 5.5F * local5_48_m54c0677b50863218
            );
            DragonFlightHistory.Sample local13_58_m54c0677b50863218 = this.flightHistory.get(5);

            for (int local14_59_m54c0677b50863218 = 0; local14_59_m54c0677b50863218 < 3; local14_59_m54c0677b50863218++) {
               EnderDragonPart local15_60_m54c0677b50863218 = null;
               if (local14_59_m54c0677b50863218 == 0) {
                  local15_60_m54c0677b50863218 = this.tail1;
               }

               if (local14_59_m54c0677b50863218 == 1) {
                  local15_60_m54c0677b50863218 = this.tail2;
               }

               if (local14_59_m54c0677b50863218 == 2) {
                  local15_60_m54c0677b50863218 = this.tail3;
               }

               DragonFlightHistory.Sample local16_64_m54c0677b50863218 = this.flightHistory.get(12 + local14_59_m54c0677b50863218 * 2);
               float local17_65_m54c0677b50863218 = this.getYRot() * (float) (Math.PI / 180.0)
                  + this.rotWrap(local16_64_m54c0677b50863218.yRot() - local13_58_m54c0677b50863218.yRot()) * (float) (Math.PI / 180.0);
               float local18_66_m54c0677b50863218 = Mth.sin(local17_65_m54c0677b50863218);
               float local19_67_m54c0677b50863218 = Mth.cos(local17_65_m54c0677b50863218);
               float local20_68_m54c0677b50863218 = 1.5F;
               float local21_69_m54c0677b50863218 = (local14_59_m54c0677b50863218 + 1) * 2.0F;
               this.tickPart(
                  local15_60_m54c0677b50863218,
                  -(local8_51_m54c0677b50863218 * 1.5F + local18_66_m54c0677b50863218 * local21_69_m54c0677b50863218) * local5_48_m54c0677b50863218,
                  local16_64_m54c0677b50863218.y()
                     - local13_58_m54c0677b50863218.y()
                     - (local21_69_m54c0677b50863218 + 1.5F) * local6_49_m54c0677b50863218
                     + 1.5,
                  (local9_52_m54c0677b50863218 * 1.5F + local19_67_m54c0677b50863218 * local21_69_m54c0677b50863218) * local5_48_m54c0677b50863218
               );
            }

            if (this.level() instanceof ServerLevel local14_72_m54c0677b50863218) {
               this.inWall = this.checkWalls(local14_72_m54c0677b50863218, this.head.getBoundingBox())
                  | this.checkWalls(local14_72_m54c0677b50863218, this.neck.getBoundingBox())
                  | this.checkWalls(local14_72_m54c0677b50863218, this.body.getBoundingBox());
               if (this.dragonFight != null) {
                  this.dragonFight.updateDragon(this);
               }
            }

            for (int local14_74_m54c0677b50863218 = 0; local14_74_m54c0677b50863218 < this.subEntities.length; local14_74_m54c0677b50863218++) {
               this.subEntities[local14_74_m54c0677b50863218].xo = local3_44_m54c0677b50863218[local14_74_m54c0677b50863218].x;
               this.subEntities[local14_74_m54c0677b50863218].yo = local3_44_m54c0677b50863218[local14_74_m54c0677b50863218].y;
               this.subEntities[local14_74_m54c0677b50863218].zo = local3_44_m54c0677b50863218[local14_74_m54c0677b50863218].z;
               this.subEntities[local14_74_m54c0677b50863218].xOld = local3_44_m54c0677b50863218[local14_74_m54c0677b50863218].x;
               this.subEntities[local14_74_m54c0677b50863218].yOld = local3_44_m54c0677b50863218[local14_74_m54c0677b50863218].y;
               this.subEntities[local14_74_m54c0677b50863218].zOld = local3_44_m54c0677b50863218[local14_74_m54c0677b50863218].z;
            }
         }
      }
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> arg0_m9467e8ed1911ef95) {
      if (DATA_PHASE.equals(arg0_m9467e8ed1911ef95) && this.level().isClientSide) {
         this.phaseManager.setPhase(EnderDragonPhase.getById(this.getEntityData().get(DATA_PHASE)));
      }

      super.onSyncedDataUpdated(arg0_m9467e8ed1911ef95);
   }

   private boolean checkWalls(ServerLevel arg0_m68338c06c9b3b951, AABB arg1_m68338c06c9b3b951) {
      int local3_1_m68338c06c9b3b951 = Mth.floor(arg1_m68338c06c9b3b951.minX);
      int local4_2_m68338c06c9b3b951 = Mth.floor(arg1_m68338c06c9b3b951.minY);
      int local5_3_m68338c06c9b3b951 = Mth.floor(arg1_m68338c06c9b3b951.minZ);
      int local6_4_m68338c06c9b3b951 = Mth.floor(arg1_m68338c06c9b3b951.maxX);
      int local7_5_m68338c06c9b3b951 = Mth.floor(arg1_m68338c06c9b3b951.maxY);
      int local8_6_m68338c06c9b3b951 = Mth.floor(arg1_m68338c06c9b3b951.maxZ);
      boolean local9_7_m68338c06c9b3b951 = false;
      boolean local10_8_m68338c06c9b3b951 = false;

      for (int local11_9_m68338c06c9b3b951 = local3_1_m68338c06c9b3b951;
         local11_9_m68338c06c9b3b951 <= local6_4_m68338c06c9b3b951;
         local11_9_m68338c06c9b3b951++
      ) {
         for (int local12_10_m68338c06c9b3b951 = local4_2_m68338c06c9b3b951;
            local12_10_m68338c06c9b3b951 <= local7_5_m68338c06c9b3b951;
            local12_10_m68338c06c9b3b951++
         ) {
            for (int local13_11_m68338c06c9b3b951 = local5_3_m68338c06c9b3b951;
               local13_11_m68338c06c9b3b951 <= local8_6_m68338c06c9b3b951;
               local13_11_m68338c06c9b3b951++
            ) {
               BlockPos local14_12_m68338c06c9b3b951 = new BlockPos(local11_9_m68338c06c9b3b951, local12_10_m68338c06c9b3b951, local13_11_m68338c06c9b3b951);
               BlockState local15_13_m68338c06c9b3b951 = arg0_m68338c06c9b3b951.getBlockState(local14_12_m68338c06c9b3b951);
               if (!local15_13_m68338c06c9b3b951.isAir() && !local15_13_m68338c06c9b3b951.is(BlockTags.DRAGON_TRANSPARENT)) {
                  if (arg0_m68338c06c9b3b951.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING) && !local15_13_m68338c06c9b3b951.is(BlockTags.DRAGON_IMMUNE)
                     )
                   {
                     local10_8_m68338c06c9b3b951 = arg0_m68338c06c9b3b951.removeBlock(local14_12_m68338c06c9b3b951, false) || local10_8_m68338c06c9b3b951;
                  } else {
                     local9_7_m68338c06c9b3b951 = true;
                  }
               }
            }
         }
      }

      if (local10_8_m68338c06c9b3b951) {
         BlockPos local11_22_m68338c06c9b3b951 = new BlockPos(
            local3_1_m68338c06c9b3b951 + this.random.nextInt(local6_4_m68338c06c9b3b951 - local3_1_m68338c06c9b3b951 + 1),
            local4_2_m68338c06c9b3b951 + this.random.nextInt(local7_5_m68338c06c9b3b951 - local4_2_m68338c06c9b3b951 + 1),
            local5_3_m68338c06c9b3b951 + this.random.nextInt(local8_6_m68338c06c9b3b951 - local5_3_m68338c06c9b3b951 + 1)
         );
         arg0_m68338c06c9b3b951.levelEvent(2008, local11_22_m68338c06c9b3b951, 0);
      }

      return local9_7_m68338c06c9b3b951;
   }

   @Override
   public void checkDespawn() {
   }

   public void setDragonFight(EndDragonFight arg0_m6169c7c5f7b4dba0) {
      this.dragonFight = arg0_m6169c7c5f7b4dba0;
   }

   protected void reallyHurt(ServerLevel arg0_me559974e2dca4153, DamageSource arg1_me559974e2dca4153, float arg2_me559974e2dca4153) {
      super.hurtServer(arg0_me559974e2dca4153, arg1_me559974e2dca4153, arg2_me559974e2dca4153);
   }

   @Override
   protected float sanitizeScale(float arg0_med0779e2abca104b) {
      return 1.0F;
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m52fc08c784617df2) {
      super.addAdditionalSaveData(arg0_m52fc08c784617df2);
      arg0_m52fc08c784617df2.putInt("DragonPhase", this.phaseManager.getCurrentPhase().getPhase().getId());
      arg0_m52fc08c784617df2.putInt("DragonDeathTime", this.dragonDeathTime);
   }

   private void tickPart(EnderDragonPart arg0_m7841171fb8653e2d, double arg1_m7841171fb8653e2d, double arg2_m7841171fb8653e2d, double arg3_m7841171fb8653e2d) {
      arg0_m7841171fb8653e2d.setPos(this.getX() + arg1_m7841171fb8653e2d, this.getY() + arg2_m7841171fb8653e2d, this.getZ() + arg3_m7841171fb8653e2d);
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m1ade0e20c6528f27) {
      return SoundEvents.ENDER_DRAGON_HURT;
   }

   @Override
   public void onFlap() {
      if (this.level().isClientSide && !this.isSilent()) {
         this.level()
            .playLocalSound(
               this.getX(), this.getY(), this.getZ(), SoundEvents.ENDER_DRAGON_FLAP, this.getSoundSource(), 5.0F, 0.8F + this.random.nextFloat() * 0.3F, false
            );
      }
   }

   public EnderDragon(EntityType<? extends EnderDragon> arg0_m2e3471476e8380ef, Level arg1_m2e3471476e8380ef) {
      super(EntityType.ENDER_DRAGON, arg1_m2e3471476e8380ef);
      this.head = new EnderDragonPart(this, "head", 1.0F, 1.0F);
      this.neck = new EnderDragonPart(this, "neck", 3.0F, 3.0F);
      this.body = new EnderDragonPart(this, "body", 5.0F, 3.0F);
      this.tail1 = new EnderDragonPart(this, "tail", 2.0F, 2.0F);
      this.tail2 = new EnderDragonPart(this, "tail", 2.0F, 2.0F);
      this.tail3 = new EnderDragonPart(this, "tail", 2.0F, 2.0F);
      this.wing1 = new EnderDragonPart(this, "wing", 4.0F, 2.0F);
      this.wing2 = new EnderDragonPart(this, "wing", 4.0F, 2.0F);
      this.subEntities = new EnderDragonPart[]{this.head, this.neck, this.body, this.tail1, this.tail2, this.tail3, this.wing1, this.wing2};
      this.setHealth(this.getMaxHealth());
      this.noPhysics = true;
      this.phaseManager = new EnderDragonPhaseManager(this);
   }

   private Path reconstructPath(Node arg0_m7cf7fd98daa9781c, Node arg1_m7cf7fd98daa9781c) {
      List<Node> local3_1_m7cf7fd98daa9781c = Lists.newArrayList();
      Node local4_2_m7cf7fd98daa9781c = arg1_m7cf7fd98daa9781c;
      local3_1_m7cf7fd98daa9781c.add(0, arg1_m7cf7fd98daa9781c);

      while (local4_2_m7cf7fd98daa9781c.cameFrom != null) {
         local4_2_m7cf7fd98daa9781c = local4_2_m7cf7fd98daa9781c.cameFrom;
         local3_1_m7cf7fd98daa9781c.add(0, local4_2_m7cf7fd98daa9781c);
      }

      return new Path(local3_1_m7cf7fd98daa9781c, new BlockPos(arg1_m7cf7fd98daa9781c.x, arg1_m7cf7fd98daa9781c.y, arg1_m7cf7fd98daa9781c.z), true);
   }

   public boolean hurt(
      ServerLevel arg0_m1c82a9804185980f, EnderDragonPart arg1_m1c82a9804185980f, DamageSource arg2_m1c82a9804185980f, float arg3_m1c82a9804185980f
   ) {
      if (this.phaseManager.getCurrentPhase().getPhase() == EnderDragonPhase.DYING) {
         return false;
      }

      arg3_m1c82a9804185980f = this.phaseManager.getCurrentPhase().onHurt(arg2_m1c82a9804185980f, arg3_m1c82a9804185980f);
      if (arg1_m1c82a9804185980f != this.head) {
         arg3_m1c82a9804185980f = arg3_m1c82a9804185980f / 4.0F + Math.min(arg3_m1c82a9804185980f, 1.0F);
      }

      if (arg3_m1c82a9804185980f < 0.01F) {
         return false;
      }

      if (arg2_m1c82a9804185980f.getEntity() instanceof Player || arg2_m1c82a9804185980f.is(DamageTypeTags.ALWAYS_HURTS_ENDER_DRAGONS)) {
         float local5_5_m1c82a9804185980f = this.getHealth();
         this.reallyHurt(arg0_m1c82a9804185980f, arg2_m1c82a9804185980f, arg3_m1c82a9804185980f);
         if (this.isDeadOrDying() && !this.phaseManager.getCurrentPhase().isSitting()) {
            this.setHealth(1.0F);
            this.phaseManager.setPhase(EnderDragonPhase.DYING);
         }

         if (this.phaseManager.getCurrentPhase().isSitting()) {
            this.sittingDamageReceived = this.sittingDamageReceived + local5_5_m1c82a9804185980f - this.getHealth();
            if (this.sittingDamageReceived > 0.25F * this.getMaxHealth()) {
               this.sittingDamageReceived = 0.0F;
               this.phaseManager.setPhase(EnderDragonPhase.TAKEOFF);
            }
         }
      }

      return true;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 200.0);
   }

   private float getHeadYOffset() {
      if (this.phaseManager.getCurrentPhase().isSitting()) {
         return -1.0F;
      }

      DragonFlightHistory.Sample local1_2_mab343569c9d0ec4b = this.flightHistory.get(5);
      DragonFlightHistory.Sample local2_3_mab343569c9d0ec4b = this.flightHistory.get(0);
      return (float)(local1_2_mab343569c9d0ec4b.y() - local2_3_mab343569c9d0ec4b.y());
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.ENDER_DRAGON_AMBIENT;
   }

   private void knockBack(ServerLevel arg0_m9ba6c01b972bea09, List<Entity> arg1_m9ba6c01b972bea09) {
      double local3_1_m9ba6c01b972bea09 = (this.body.getBoundingBox().minX + this.body.getBoundingBox().maxX) / 2.0;
      double local5_2_m9ba6c01b972bea09 = (this.body.getBoundingBox().minZ + this.body.getBoundingBox().maxZ) / 2.0;

      for (Entity local8_4_m9ba6c01b972bea09 : arg1_m9ba6c01b972bea09) {
         if (local8_4_m9ba6c01b972bea09 instanceof LivingEntity local9_5_m9ba6c01b972bea09) {
            double local10_6_m9ba6c01b972bea09 = local8_4_m9ba6c01b972bea09.getX() - local3_1_m9ba6c01b972bea09;
            double local12_7_m9ba6c01b972bea09 = local8_4_m9ba6c01b972bea09.getZ() - local5_2_m9ba6c01b972bea09;
            double local14_8_m9ba6c01b972bea09 = Math.max(
               local10_6_m9ba6c01b972bea09 * local10_6_m9ba6c01b972bea09 + local12_7_m9ba6c01b972bea09 * local12_7_m9ba6c01b972bea09, 0.1
            );
            local8_4_m9ba6c01b972bea09.push(
               local10_6_m9ba6c01b972bea09 / local14_8_m9ba6c01b972bea09 * 4.0, 0.2F, local12_7_m9ba6c01b972bea09 / local14_8_m9ba6c01b972bea09 * 4.0
            );
            if (!this.phaseManager.getCurrentPhase().isSitting()
               && local9_5_m9ba6c01b972bea09.getLastHurtByMobTimestamp() < local8_4_m9ba6c01b972bea09.tickCount - 2) {
               DamageSource local16_9_m9ba6c01b972bea09 = this.damageSources().mobAttack(this);
               local8_4_m9ba6c01b972bea09.hurtServer(arg0_m9ba6c01b972bea09, local16_9_m9ba6c01b972bea09, 5.0F);
               EnchantmentHelper.doPostAttackEffects(arg0_m9ba6c01b972bea09, local8_4_m9ba6c01b972bea09, local16_9_m9ba6c01b972bea09);
            }
         }
      }
   }

   @Override
   public void kill(ServerLevel arg0_m7201efdfc3c7faaa) {
      this.remove(Entity.RemovalReason.KILLED);
      this.gameEvent(GameEvent.ENTITY_DIE);
      if (this.dragonFight != null) {
         this.dragonFight.updateDragon(this);
         this.dragonFight.setDragonKilled(this);
      }
   }

   @Override
   public boolean addEffect(MobEffectInstance arg0_m4a2c2ee56397b971, @Nullable Entity arg1_m4a2c2ee56397b971) {
      return false;
   }

   @Override
   public boolean canAttack(LivingEntity arg0_ma9cb3ae704c9acd7) {
      return arg0_ma9cb3ae704c9acd7.canBeSeenAsEnemy();
   }

   @Override
   public boolean isPickable() {
      return false;
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m77204ac75ec20c00) {
      super.readAdditionalSaveData(arg0_m77204ac75ec20c00);
      if (arg0_m77204ac75ec20c00.contains("DragonPhase")) {
         this.phaseManager.setPhase(EnderDragonPhase.getById(arg0_m77204ac75ec20c00.getInt("DragonPhase")));
      }

      if (arg0_m77204ac75ec20c00.contains("DragonDeathTime")) {
         this.dragonDeathTime = arg0_m77204ac75ec20c00.getInt("DragonDeathTime");
      }
   }

   @Nullable
   public EndDragonFight getDragonFight() {
      return this.dragonFight;
   }

   public int findClosestNode(double arg0_mf0fc11d37139d741, double arg1_mf0fc11d37139d741, double arg2_mf0fc11d37139d741) {
      float local7_1_mf0fc11d37139d741 = 10000.0F;
      int local8_2_mf0fc11d37139d741 = 0;
      Node local9_3_mf0fc11d37139d741 = new Node(Mth.floor(arg0_mf0fc11d37139d741), Mth.floor(arg1_mf0fc11d37139d741), Mth.floor(arg2_mf0fc11d37139d741));
      int local10_4_mf0fc11d37139d741 = 0;
      if (this.dragonFight == null || this.dragonFight.getCrystalsAlive() == 0) {
         local10_4_mf0fc11d37139d741 = 12;
      }

      for (int local11_7_mf0fc11d37139d741 = local10_4_mf0fc11d37139d741; local11_7_mf0fc11d37139d741 < 24; local11_7_mf0fc11d37139d741++) {
         if (this.nodes[local11_7_mf0fc11d37139d741] != null) {
            float local12_8_mf0fc11d37139d741 = this.nodes[local11_7_mf0fc11d37139d741].distanceToSqr(local9_3_mf0fc11d37139d741);
            if (local12_8_mf0fc11d37139d741 < local7_1_mf0fc11d37139d741) {
               local7_1_mf0fc11d37139d741 = local12_8_mf0fc11d37139d741;
               local8_2_mf0fc11d37139d741 = local11_7_mf0fc11d37139d741;
            }
         }
      }

      return local8_2_mf0fc11d37139d741;
   }

   @Override
   public boolean canUsePortal(boolean arg0_mb2e68543fd9b45e1) {
      return false;
   }

   @Override
   protected float getSoundVolume() {
      return 5.0F;
   }

   @Override
   public boolean isFlapping() {
      float local1_1_m66d9f57712296c08 = Mth.cos(this.flapTime * (float) (Math.PI * 2));
      float local2_2_m66d9f57712296c08 = Mth.cos(this.oFlapTime * (float) (Math.PI * 2));
      return local2_2_m66d9f57712296c08 <= -0.3F && local1_1_m66d9f57712296c08 >= -0.3F;
   }

   private void checkCrystals() {
      if (this.nearestCrystal != null) {
         if (this.nearestCrystal.isRemoved()) {
            this.nearestCrystal = null;
         } else if (this.tickCount % 10 == 0 && this.getHealth() < this.getMaxHealth()) {
            this.setHealth(this.getHealth() + 1.0F);
         }
      }

      if (this.random.nextInt(10) == 0) {
         List<EndCrystal> local1_3_mb47375a70056c0b7 = this.level().getEntitiesOfClass(EndCrystal.class, this.getBoundingBox().inflate(32.0));
         EndCrystal local2_4_mb47375a70056c0b7 = null;
         double local3_5_mb47375a70056c0b7 = Double.MAX_VALUE;

         for (EndCrystal local6_7_mb47375a70056c0b7 : local1_3_mb47375a70056c0b7) {
            double local7_8_mb47375a70056c0b7 = local6_7_mb47375a70056c0b7.distanceToSqr(this);
            if (local7_8_mb47375a70056c0b7 < local3_5_mb47375a70056c0b7) {
               local3_5_mb47375a70056c0b7 = local7_8_mb47375a70056c0b7;
               local2_4_mb47375a70056c0b7 = local6_7_mb47375a70056c0b7;
            }
         }

         this.nearestCrystal = local2_4_mb47375a70056c0b7;
      }
   }

   public void onCrystalDestroyed(
      ServerLevel arg0_mf8c2fbddf7d325f8, EndCrystal arg1_mf8c2fbddf7d325f8, BlockPos arg2_mf8c2fbddf7d325f8, DamageSource arg3_mf8c2fbddf7d325f8
   ) {
      Player local5_1_mf8c2fbddf7d325f8;
      if (arg3_mf8c2fbddf7d325f8.getEntity() instanceof Player) {
         local5_1_mf8c2fbddf7d325f8 = (Player)arg3_mf8c2fbddf7d325f8.getEntity();
      } else {
         local5_1_mf8c2fbddf7d325f8 = arg0_mf8c2fbddf7d325f8.getNearestPlayer(
            CRYSTAL_DESTROY_TARGETING, arg2_mf8c2fbddf7d325f8.getX(), arg2_mf8c2fbddf7d325f8.getY(), arg2_mf8c2fbddf7d325f8.getZ()
         );
      }

      if (arg1_mf8c2fbddf7d325f8 == this.nearestCrystal) {
         this.hurt(arg0_mf8c2fbddf7d325f8, this.head, this.damageSources().explosion(arg1_mf8c2fbddf7d325f8, local5_1_mf8c2fbddf7d325f8), 10.0F);
      }

      this.phaseManager
         .getCurrentPhase()
         .onCrystalDestroyed(arg1_mf8c2fbddf7d325f8, arg2_mf8c2fbddf7d325f8, arg3_mf8c2fbddf7d325f8, local5_1_mf8c2fbddf7d325f8);
   }

   @Nullable
   public Path findPath(int arg0_ma58019d0e6d04c56, int arg1_ma58019d0e6d04c56, @Nullable Node arg2_ma58019d0e6d04c56) {
      for (int local4_1_ma58019d0e6d04c56 = 0; local4_1_ma58019d0e6d04c56 < 24; local4_1_ma58019d0e6d04c56++) {
         Node local5_2_ma58019d0e6d04c56 = this.nodes[local4_1_ma58019d0e6d04c56];
         local5_2_ma58019d0e6d04c56.closed = false;
         local5_2_ma58019d0e6d04c56.f = 0.0F;
         local5_2_ma58019d0e6d04c56.g = 0.0F;
         local5_2_ma58019d0e6d04c56.h = 0.0F;
         local5_2_ma58019d0e6d04c56.cameFrom = null;
         local5_2_ma58019d0e6d04c56.heapIdx = -1;
      }

      Node local4_5_ma58019d0e6d04c56 = this.nodes[arg0_ma58019d0e6d04c56];
      Node local5_6_ma58019d0e6d04c56 = this.nodes[arg1_ma58019d0e6d04c56];
      local4_5_ma58019d0e6d04c56.g = 0.0F;
      local4_5_ma58019d0e6d04c56.h = local4_5_ma58019d0e6d04c56.distanceTo(local5_6_ma58019d0e6d04c56);
      local4_5_ma58019d0e6d04c56.f = local4_5_ma58019d0e6d04c56.h;
      this.openSet.clear();
      this.openSet.insert(local4_5_ma58019d0e6d04c56);
      Node local6_7_ma58019d0e6d04c56 = local4_5_ma58019d0e6d04c56;
      int local7_8_ma58019d0e6d04c56 = 0;
      if (this.dragonFight == null || this.dragonFight.getCrystalsAlive() == 0) {
         local7_8_ma58019d0e6d04c56 = 12;
      }

      while (!this.openSet.isEmpty()) {
         Node local8_11_ma58019d0e6d04c56 = this.openSet.pop();
         if (local8_11_ma58019d0e6d04c56.equals(local5_6_ma58019d0e6d04c56)) {
            if (arg2_ma58019d0e6d04c56 != null) {
               arg2_ma58019d0e6d04c56.cameFrom = local5_6_ma58019d0e6d04c56;
               local5_6_ma58019d0e6d04c56 = arg2_ma58019d0e6d04c56;
            }

            return this.reconstructPath(local4_5_ma58019d0e6d04c56, local5_6_ma58019d0e6d04c56);
         }

         if (local8_11_ma58019d0e6d04c56.distanceTo(local5_6_ma58019d0e6d04c56) < local6_7_ma58019d0e6d04c56.distanceTo(local5_6_ma58019d0e6d04c56)) {
            local6_7_ma58019d0e6d04c56 = local8_11_ma58019d0e6d04c56;
         }

         local8_11_ma58019d0e6d04c56.closed = true;
         int local9_15_ma58019d0e6d04c56 = 0;

         for (int local10_16_ma58019d0e6d04c56 = 0; local10_16_ma58019d0e6d04c56 < 24; local10_16_ma58019d0e6d04c56++) {
            if (this.nodes[local10_16_ma58019d0e6d04c56] == local8_11_ma58019d0e6d04c56) {
               local9_15_ma58019d0e6d04c56 = local10_16_ma58019d0e6d04c56;
               break;
            }
         }

         for (int local10_19_ma58019d0e6d04c56 = local7_8_ma58019d0e6d04c56; local10_19_ma58019d0e6d04c56 < 24; local10_19_ma58019d0e6d04c56++) {
            if ((this.nodeAdjacency[local9_15_ma58019d0e6d04c56] & 1 << local10_19_ma58019d0e6d04c56) > 0) {
               Node local11_20_ma58019d0e6d04c56 = this.nodes[local10_19_ma58019d0e6d04c56];
               if (!local11_20_ma58019d0e6d04c56.closed) {
                  float local12_21_ma58019d0e6d04c56 = local8_11_ma58019d0e6d04c56.g + local8_11_ma58019d0e6d04c56.distanceTo(local11_20_ma58019d0e6d04c56);
                  if (!local11_20_ma58019d0e6d04c56.inOpenSet() || local12_21_ma58019d0e6d04c56 < local11_20_ma58019d0e6d04c56.g) {
                     local11_20_ma58019d0e6d04c56.cameFrom = local8_11_ma58019d0e6d04c56;
                     local11_20_ma58019d0e6d04c56.g = local12_21_ma58019d0e6d04c56;
                     local11_20_ma58019d0e6d04c56.h = local11_20_ma58019d0e6d04c56.distanceTo(local5_6_ma58019d0e6d04c56);
                     if (local11_20_ma58019d0e6d04c56.inOpenSet()) {
                        this.openSet.changeCost(local11_20_ma58019d0e6d04c56, local11_20_ma58019d0e6d04c56.g + local11_20_ma58019d0e6d04c56.h);
                     } else {
                        local11_20_ma58019d0e6d04c56.f = local11_20_ma58019d0e6d04c56.g + local11_20_ma58019d0e6d04c56.h;
                        this.openSet.insert(local11_20_ma58019d0e6d04c56);
                     }
                  }
               }
            }
         }
      }

      if (local6_7_ma58019d0e6d04c56 == local4_5_ma58019d0e6d04c56) {
         return null;
      }

      LOGGER.debug("Failed to find path from {} to {}", arg0_ma58019d0e6d04c56, arg1_ma58019d0e6d04c56);
      if (arg2_ma58019d0e6d04c56 != null) {
         arg2_ma58019d0e6d04c56.cameFrom = local6_7_ma58019d0e6d04c56;
         local6_7_ma58019d0e6d04c56 = arg2_ma58019d0e6d04c56;
      }

      return this.reconstructPath(local4_5_ma58019d0e6d04c56, local6_7_ma58019d0e6d04c56);
   }

   private float rotWrap(double arg0_ma06ccfb14605aec4) {
      return (float)Mth.wrapDegrees(arg0_ma06ccfb14605aec4);
   }
}
