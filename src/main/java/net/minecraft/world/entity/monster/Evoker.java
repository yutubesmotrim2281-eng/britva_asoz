package net.minecraft.world.entity.monster;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.monster.creaking.Creaking;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.scores.PlayerTeam;

public class Evoker extends SpellcasterIllager {
   @Nullable
   private Sheep wololoTarget;

   void setWololoTarget(@Nullable Sheep arg0_m202d67c19610a8d4) {
      this.wololoTarget = arg0_m202d67c19610a8d4;
   }

   public Evoker(EntityType<? extends Evoker> arg0_me694f6bfe7ab2f76, Level arg1_me694f6bfe7ab2f76) {
      super(arg0_me694f6bfe7ab2f76, arg1_me694f6bfe7ab2f76);
      this.xpReward = 10;
   }

   @Override
   protected boolean considersEntityAsAlly(Entity arg0_m3d83a50e0047e27d) {
      if (arg0_m3d83a50e0047e27d == this) {
         return true;
      } else if (super.considersEntityAsAlly(arg0_m3d83a50e0047e27d)) {
         return true;
      } else {
         return arg0_m3d83a50e0047e27d instanceof Vex local2_3_m3d83a50e0047e27d && local2_3_m3d83a50e0047e27d.getOwner() != null
            ? this.considersEntityAsAlly(local2_3_m3d83a50e0047e27d.getOwner())
            : false;
      }
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_mc2a8a449f79466eb) {
      super.addAdditionalSaveData(arg0_mc2a8a449f79466eb);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m35a3c4b558291d84) {
      super.defineSynchedData(arg0_m35a3c4b558291d84);
   }

   @Override
   public void applyRaidBuffs(ServerLevel arg0_mee8ad74cd12239a1, int arg1_mee8ad74cd12239a1, boolean arg2_mee8ad74cd12239a1) {
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.EVOKER_AMBIENT;
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_mb556597bdec1f252) {
      super.readAdditionalSaveData(arg0_mb556597bdec1f252);
   }

   @Override
   public SoundEvent getCelebrateSound() {
      return SoundEvents.EVOKER_CELEBRATE;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m99e3d9b72f85c107) {
      return SoundEvents.EVOKER_HURT;
   }

   @Override
   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new Evoker.EvokerCastingSpellGoal());
      this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Player.class, 8.0F, 0.6, 1.0));
      this.goalSelector.addGoal(3, new AvoidEntityGoal<>(this, Creaking.class, 8.0F, 0.6, 1.0));
      this.goalSelector.addGoal(4, new Evoker.EvokerSummonSpellGoal());
      this.goalSelector.addGoal(5, new Evoker.EvokerAttackSpellGoal());
      this.goalSelector.addGoal(6, new Evoker.EvokerWololoSpellGoal());
      this.goalSelector.addGoal(8, new RandomStrollGoal(this, 0.6));
      this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 3.0F, 1.0F));
      this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8.0F));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, Raider.class).setAlertOthers());
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true).setUnseenMemoryTicks(300));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, false).setUnseenMemoryTicks(300));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, false));
   }

   @Override
   protected SoundEvent getCastingSoundEvent() {
      return SoundEvents.EVOKER_CAST_SPELL;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes().add(Attributes.MOVEMENT_SPEED, 0.5).add(Attributes.FOLLOW_RANGE, 12.0).add(Attributes.MAX_HEALTH, 24.0);
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.EVOKER_DEATH;
   }

   @Nullable
   Sheep getWololoTarget() {
      return this.wololoTarget;
   }

   class EvokerAttackSpellGoal extends SpellcasterIllager.SpellcasterUseSpellGoal {
      @Override
      protected int getCastingInterval() {
         return 100;
      }

      @Override
      protected SoundEvent getSpellPrepareSound() {
         return SoundEvents.EVOKER_PREPARE_ATTACK;
      }

      @Override
      protected SpellcasterIllager.IllagerSpell getSpell() {
         return SpellcasterIllager.IllagerSpell.FANGS;
      }

      @Override
      protected void performSpellCasting() {
         LivingEntity local1_1_m3a81b0335853ce38 = Evoker.this.getTarget();
         double local2_2_m3a81b0335853ce38 = Math.min(local1_1_m3a81b0335853ce38.getY(), Evoker.this.getY());
         double local4_3_m3a81b0335853ce38 = Math.max(local1_1_m3a81b0335853ce38.getY(), Evoker.this.getY()) + 1.0;
         float local6_4_m3a81b0335853ce38 = (float)Mth.atan2(
            local1_1_m3a81b0335853ce38.getZ() - Evoker.this.getZ(), local1_1_m3a81b0335853ce38.getX() - Evoker.this.getX()
         );
         if (Evoker.this.distanceToSqr(local1_1_m3a81b0335853ce38) < 9.0) {
            for (int local7_5_m3a81b0335853ce38 = 0; local7_5_m3a81b0335853ce38 < 5; local7_5_m3a81b0335853ce38++) {
               float local8_6_m3a81b0335853ce38 = local6_4_m3a81b0335853ce38 + local7_5_m3a81b0335853ce38 * (float) Math.PI * 0.4F;
               this.createSpellEntity(
                  Evoker.this.getX() + Mth.cos(local8_6_m3a81b0335853ce38) * 1.5,
                  Evoker.this.getZ() + Mth.sin(local8_6_m3a81b0335853ce38) * 1.5,
                  local2_2_m3a81b0335853ce38,
                  local4_3_m3a81b0335853ce38,
                  local8_6_m3a81b0335853ce38,
                  0
               );
            }

            for (int local7_9_m3a81b0335853ce38 = 0; local7_9_m3a81b0335853ce38 < 8; local7_9_m3a81b0335853ce38++) {
               float local8_10_m3a81b0335853ce38 = local6_4_m3a81b0335853ce38
                  + local7_9_m3a81b0335853ce38 * (float) Math.PI * 2.0F / 8.0F
                  + (float) (Math.PI * 2.0 / 5.0);
               this.createSpellEntity(
                  Evoker.this.getX() + Mth.cos(local8_10_m3a81b0335853ce38) * 2.5,
                  Evoker.this.getZ() + Mth.sin(local8_10_m3a81b0335853ce38) * 2.5,
                  local2_2_m3a81b0335853ce38,
                  local4_3_m3a81b0335853ce38,
                  local8_10_m3a81b0335853ce38,
                  3
               );
            }
         } else {
            for (int local7_14_m3a81b0335853ce38 = 0; local7_14_m3a81b0335853ce38 < 16; local7_14_m3a81b0335853ce38++) {
               double local8_15_m3a81b0335853ce38 = 1.25 * (local7_14_m3a81b0335853ce38 + 1);
               int local10_16_m3a81b0335853ce38 = 1 * local7_14_m3a81b0335853ce38;
               this.createSpellEntity(
                  Evoker.this.getX() + Mth.cos(local6_4_m3a81b0335853ce38) * local8_15_m3a81b0335853ce38,
                  Evoker.this.getZ() + Mth.sin(local6_4_m3a81b0335853ce38) * local8_15_m3a81b0335853ce38,
                  local2_2_m3a81b0335853ce38,
                  local4_3_m3a81b0335853ce38,
                  local6_4_m3a81b0335853ce38,
                  local10_16_m3a81b0335853ce38
               );
            }
         }
      }

      private void createSpellEntity(
         double arg0_ma94ea6b1685e5235,
         double arg1_ma94ea6b1685e5235,
         double arg2_ma94ea6b1685e5235,
         double arg3_ma94ea6b1685e5235,
         float arg4_ma94ea6b1685e5235,
         int arg5_ma94ea6b1685e5235
      ) {
         BlockPos local11_1_ma94ea6b1685e5235 = BlockPos.containing(arg0_ma94ea6b1685e5235, arg3_ma94ea6b1685e5235, arg1_ma94ea6b1685e5235);
         boolean local12_2_ma94ea6b1685e5235 = false;
         double local13_3_ma94ea6b1685e5235 = 0.0;

         do {
            BlockPos local15_4_ma94ea6b1685e5235 = local11_1_ma94ea6b1685e5235.below();
            BlockState local16_5_ma94ea6b1685e5235 = Evoker.this.level().getBlockState(local15_4_ma94ea6b1685e5235);
            if (local16_5_ma94ea6b1685e5235.isFaceSturdy(Evoker.this.level(), local15_4_ma94ea6b1685e5235, Direction.UP)) {
               if (!Evoker.this.level().isEmptyBlock(local11_1_ma94ea6b1685e5235)) {
                  BlockState local17_6_ma94ea6b1685e5235 = Evoker.this.level().getBlockState(local11_1_ma94ea6b1685e5235);
                  VoxelShape local18_7_ma94ea6b1685e5235 = local17_6_ma94ea6b1685e5235.getCollisionShape(Evoker.this.level(), local11_1_ma94ea6b1685e5235);
                  if (!local18_7_ma94ea6b1685e5235.isEmpty()) {
                     local13_3_ma94ea6b1685e5235 = local18_7_ma94ea6b1685e5235.max(Direction.Axis.Y);
                  }
               }

               local12_2_ma94ea6b1685e5235 = true;
               break;
            }

            local11_1_ma94ea6b1685e5235 = local11_1_ma94ea6b1685e5235.below();
         } while (local11_1_ma94ea6b1685e5235.getY() >= Mth.floor(arg2_ma94ea6b1685e5235) - 1);

         if (local12_2_ma94ea6b1685e5235) {
            Evoker.this.level()
               .addFreshEntity(
                  new EvokerFangs(
                     Evoker.this.level(),
                     arg0_ma94ea6b1685e5235,
                     local11_1_ma94ea6b1685e5235.getY() + local13_3_ma94ea6b1685e5235,
                     arg1_ma94ea6b1685e5235,
                     arg4_ma94ea6b1685e5235,
                     arg5_ma94ea6b1685e5235,
                     Evoker.this
                  )
               );
            Evoker.this.level()
               .gameEvent(
                  GameEvent.ENTITY_PLACE,
                  new Vec3(arg0_ma94ea6b1685e5235, local11_1_ma94ea6b1685e5235.getY() + local13_3_ma94ea6b1685e5235, arg1_ma94ea6b1685e5235),
                  GameEvent.Context.of(Evoker.this)
               );
         }
      }

      @Override
      protected int getCastingTime() {
         return 40;
      }
   }

   class EvokerCastingSpellGoal extends SpellcasterIllager.SpellcasterCastingSpellGoal {
      @Override
      public void tick() {
         if (Evoker.this.getTarget() != null) {
            Evoker.this.getLookControl().setLookAt(Evoker.this.getTarget(), Evoker.this.getMaxHeadYRot(), Evoker.this.getMaxHeadXRot());
         } else if (Evoker.this.getWololoTarget() != null) {
            Evoker.this.getLookControl().setLookAt(Evoker.this.getWololoTarget(), Evoker.this.getMaxHeadYRot(), Evoker.this.getMaxHeadXRot());
         }
      }
   }

   class EvokerSummonSpellGoal extends SpellcasterIllager.SpellcasterUseSpellGoal {
      private final TargetingConditions vexCountTargeting = TargetingConditions.forNonCombat().range(16.0).ignoreLineOfSight().ignoreInvisibilityTesting();

      @Override
      protected void performSpellCasting() {
         ServerLevel local1_1_m20e92f9b9545c11a = (ServerLevel)Evoker.this.level();
         PlayerTeam local2_2_m20e92f9b9545c11a = Evoker.this.getTeam();

         for (int local3_3_m20e92f9b9545c11a = 0; local3_3_m20e92f9b9545c11a < 3; local3_3_m20e92f9b9545c11a++) {
            BlockPos local4_4_m20e92f9b9545c11a = Evoker.this.blockPosition().offset(-2 + Evoker.this.random.nextInt(5), 1, -2 + Evoker.this.random.nextInt(5));
            Vex local5_5_m20e92f9b9545c11a = EntityType.VEX.create(Evoker.this.level(), EntitySpawnReason.MOB_SUMMONED);
            if (local5_5_m20e92f9b9545c11a != null) {
               local5_5_m20e92f9b9545c11a.moveTo(local4_4_m20e92f9b9545c11a, 0.0F, 0.0F);
               local5_5_m20e92f9b9545c11a.finalizeSpawn(
                  local1_1_m20e92f9b9545c11a, Evoker.this.level().getCurrentDifficultyAt(local4_4_m20e92f9b9545c11a), EntitySpawnReason.MOB_SUMMONED, null
               );
               local5_5_m20e92f9b9545c11a.setOwner(Evoker.this);
               local5_5_m20e92f9b9545c11a.setBoundOrigin(local4_4_m20e92f9b9545c11a);
               local5_5_m20e92f9b9545c11a.setLimitedLife(20 * (30 + Evoker.this.random.nextInt(90)));
               if (local2_2_m20e92f9b9545c11a != null) {
                  local1_1_m20e92f9b9545c11a.getScoreboard().addPlayerToTeam(local5_5_m20e92f9b9545c11a.getScoreboardName(), local2_2_m20e92f9b9545c11a);
               }

               local1_1_m20e92f9b9545c11a.addFreshEntityWithPassengers(local5_5_m20e92f9b9545c11a);
               local1_1_m20e92f9b9545c11a.gameEvent(GameEvent.ENTITY_PLACE, local4_4_m20e92f9b9545c11a, GameEvent.Context.of(Evoker.this));
            }
         }
      }

      @Override
      protected int getCastingInterval() {
         return 340;
      }

      @Override
      protected int getCastingTime() {
         return 100;
      }

      @Override
      protected SpellcasterIllager.IllagerSpell getSpell() {
         return SpellcasterIllager.IllagerSpell.SUMMON_VEX;
      }

      @Override
      public boolean canUse() {
         if (!super.canUse()) {
            return false;
         }

         int local1_2_mc2e1db320d582786 = getServerLevel(Evoker.this.level())
            .getNearbyEntities(Vex.class, this.vexCountTargeting, Evoker.this, Evoker.this.getBoundingBox().inflate(16.0))
            .size();
         return Evoker.this.random.nextInt(8) + 1 > local1_2_mc2e1db320d582786;
      }

      @Override
      protected SoundEvent getSpellPrepareSound() {
         return SoundEvents.EVOKER_PREPARE_SUMMON;
      }
   }

   public class EvokerWololoSpellGoal extends SpellcasterIllager.SpellcasterUseSpellGoal {
      private final TargetingConditions wololoTargeting = TargetingConditions.forNonCombat()
         .range(16.0)
         .selector((var0, var1x) -> ((Sheep)var0).getColor() == DyeColor.BLUE);

      @Override
      protected int getCastWarmupTime() {
         return 40;
      }

      @Override
      public boolean canUse() {
         if (Evoker.this.getTarget() != null) {
            return false;
         }

         if (Evoker.this.isCastingSpell()) {
            return false;
         }

         if (Evoker.this.tickCount < this.nextAttackTickCount) {
            return false;
         }

         ServerLevel var1 = getServerLevel(Evoker.this.level());
         if (!var1.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
            return false;
         }

         java.util.List<net.minecraft.world.entity.animal.Sheep> var2 = var1.getNearbyEntities(Sheep.class, this.wololoTargeting, Evoker.this, Evoker.this.getBoundingBox().inflate(16.0, 4.0, 16.0));
         if (var2.isEmpty()) {
            return false;
         }

         Evoker.this.setWololoTarget((Sheep)var2.get(Evoker.this.random.nextInt(var2.size())));
         return true;
      }

      @Override
      protected SoundEvent getSpellPrepareSound() {
         return SoundEvents.EVOKER_PREPARE_WOLOLO;
      }

      @Override
      protected SpellcasterIllager.IllagerSpell getSpell() {
         return SpellcasterIllager.IllagerSpell.WOLOLO;
      }

      @Override
      protected int getCastingTime() {
         return 60;
      }

      @Override
      public boolean canContinueToUse() {
         return Evoker.this.getWololoTarget() != null && this.attackWarmupDelay > 0;
      }

      @Override
      protected void performSpellCasting() {
         Sheep var1 = Evoker.this.getWololoTarget();
         if (var1 != null && var1.isAlive()) {
            var1.setColor(DyeColor.RED);
         }
      }

      @Override
      public void stop() {
         super.stop();
         Evoker.this.setWololoTarget(null);
      }

      @Override
      protected int getCastingInterval() {
         return 140;
      }
   }
}
