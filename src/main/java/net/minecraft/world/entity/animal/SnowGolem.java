package net.minecraft.world.entity.animal;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Shearable;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.phys.Vec3;

public class SnowGolem extends AbstractGolem implements Shearable, RangedAttackMob {
   private static final EntityDataAccessor<Byte> DATA_PUMPKIN_ID = SynchedEntityData.defineId(SnowGolem.class, EntityDataSerializers.BYTE);
   private static final byte PUMPKIN_FLAG = 16;

   @Override
   public void performRangedAttack(LivingEntity arg0_mf15a6ad683fd5f73, float arg1_mf15a6ad683fd5f73) {
      double local3_1_mf15a6ad683fd5f73 = arg0_mf15a6ad683fd5f73.getX() - this.getX();
      double local5_2_mf15a6ad683fd5f73 = arg0_mf15a6ad683fd5f73.getEyeY() - 1.1F;
      double local7_3_mf15a6ad683fd5f73 = arg0_mf15a6ad683fd5f73.getZ() - this.getZ();
      double local9_4_mf15a6ad683fd5f73 = Math.sqrt(
            local3_1_mf15a6ad683fd5f73 * local3_1_mf15a6ad683fd5f73 + local7_3_mf15a6ad683fd5f73 * local7_3_mf15a6ad683fd5f73
         )
         * 0.2F;
      if (this.level() instanceof ServerLevel local11_5_mf15a6ad683fd5f73) {
         ItemStack local12_6_mf15a6ad683fd5f73 = new ItemStack(Items.SNOWBALL);
         Projectile.spawnProjectile(
            new Snowball(local11_5_mf15a6ad683fd5f73, this, local12_6_mf15a6ad683fd5f73),
            local11_5_mf15a6ad683fd5f73,
            local12_6_mf15a6ad683fd5f73,
            arg4_m36f6b9c57943f48e -> arg4_m36f6b9c57943f48e.shoot(
               local3_1_mf15a6ad683fd5f73,
               local5_2_mf15a6ad683fd5f73 + local9_4_mf15a6ad683fd5f73 - arg4_m36f6b9c57943f48e.getY(),
               local7_3_mf15a6ad683fd5f73,
               1.6F,
               12.0F
            )
         );
      }

      this.playSound(SoundEvents.SNOW_GOLEM_SHOOT, 1.0F, 0.4F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
   }

   @Nullable
   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.SNOW_GOLEM_AMBIENT;
   }

   public void setPumpkin(boolean arg0_me3b3e087f315317c) {
      byte local2_1_me3b3e087f315317c = this.entityData.get(DATA_PUMPKIN_ID);
      if (arg0_me3b3e087f315317c) {
         this.entityData.set(DATA_PUMPKIN_ID, (byte)(local2_1_me3b3e087f315317c | 16));
      } else {
         this.entityData.set(DATA_PUMPKIN_ID, (byte)(local2_1_me3b3e087f315317c & -17));
      }
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_mb08c1a4a6d0054d1) {
      super.addAdditionalSaveData(arg0_mb08c1a4a6d0054d1);
      arg0_mb08c1a4a6d0054d1.putBoolean("Pumpkin", this.hasPumpkin());
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m97b32a5db79d0a92) {
      super.defineSynchedData(arg0_m97b32a5db79d0a92);
      arg0_m97b32a5db79d0a92.define(DATA_PUMPKIN_ID, (byte)16);
   }

   @Nullable
   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m8ef1b5983de47fb4) {
      return SoundEvents.SNOW_GOLEM_HURT;
   }

   @Override
   public Vec3 getLeashOffset() {
      return new Vec3(0.0, 0.75F * this.getEyeHeight(), this.getBbWidth() * 0.4F);
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (this.level() instanceof ServerLevel local1_1_mdc70af5f8337a2c3) {
         if (this.level().getBiome(this.blockPosition()).is(BiomeTags.SNOW_GOLEM_MELTS)) {
            this.hurtServer(local1_1_mdc70af5f8337a2c3, this.damageSources().onFire(), 1.0F);
         }

         if (!local1_1_mdc70af5f8337a2c3.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
            return;
         }

         BlockState local2_4_mdc70af5f8337a2c3 = Blocks.SNOW.defaultBlockState();

         for (int local3_5_mdc70af5f8337a2c3 = 0; local3_5_mdc70af5f8337a2c3 < 4; local3_5_mdc70af5f8337a2c3++) {
            int local4_6_mdc70af5f8337a2c3 = Mth.floor(this.getX() + (local3_5_mdc70af5f8337a2c3 % 2 * 2 - 1) * 0.25F);
            int local5_7_mdc70af5f8337a2c3 = Mth.floor(this.getY());
            int local6_8_mdc70af5f8337a2c3 = Mth.floor(this.getZ() + (local3_5_mdc70af5f8337a2c3 / 2 % 2 * 2 - 1) * 0.25F);
            BlockPos local7_9_mdc70af5f8337a2c3 = new BlockPos(local4_6_mdc70af5f8337a2c3, local5_7_mdc70af5f8337a2c3, local6_8_mdc70af5f8337a2c3);
            if (this.level().getBlockState(local7_9_mdc70af5f8337a2c3).isAir()
               && local2_4_mdc70af5f8337a2c3.canSurvive(this.level(), local7_9_mdc70af5f8337a2c3)) {
               this.level().setBlockAndUpdate(local7_9_mdc70af5f8337a2c3, local2_4_mdc70af5f8337a2c3);
               this.level().gameEvent(GameEvent.BLOCK_PLACE, local7_9_mdc70af5f8337a2c3, GameEvent.Context.of(this, local2_4_mdc70af5f8337a2c3));
            }
         }
      }
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 4.0).add(Attributes.MOVEMENT_SPEED, 0.2F);
   }

   @Override
   protected InteractionResult mobInteract(Player arg0_m17444327d3eb13b4, InteractionHand arg1_m17444327d3eb13b4) {
      ItemStack local3_1_m17444327d3eb13b4 = arg0_m17444327d3eb13b4.getItemInHand(arg1_m17444327d3eb13b4);
      if (local3_1_m17444327d3eb13b4.is(Items.SHEARS) && this.readyForShearing()) {
         if (this.level() instanceof ServerLevel local4_2_m17444327d3eb13b4) {
            this.shear(local4_2_m17444327d3eb13b4, SoundSource.PLAYERS, local3_1_m17444327d3eb13b4);
            this.gameEvent(GameEvent.SHEAR, arg0_m17444327d3eb13b4);
            local3_1_m17444327d3eb13b4.hurtAndBreak(1, arg0_m17444327d3eb13b4, getSlotForHand(arg1_m17444327d3eb13b4));
         }

         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.PASS;
      }
   }

   @Override
   public void shear(ServerLevel arg0_m91d7111257eed7ad, SoundSource arg1_m91d7111257eed7ad, ItemStack arg2_m91d7111257eed7ad) {
      arg0_m91d7111257eed7ad.playSound(null, this, SoundEvents.SNOW_GOLEM_SHEAR, arg1_m91d7111257eed7ad, 1.0F, 1.0F);
      this.setPumpkin(false);
      this.dropFromShearingLootTable(
         arg0_m91d7111257eed7ad,
         BuiltInLootTables.SHEAR_SNOW_GOLEM,
         arg2_m91d7111257eed7ad,
         (arg0_m723eb6a7a750ab27, arg1_m723eb6a7a750ab27) -> this.spawnAtLocation(arg0_m723eb6a7a750ab27, arg1_m723eb6a7a750ab27, (float)this.getEyeHeight())
      );
   }

   @Nullable
   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.SNOW_GOLEM_DEATH;
   }

   public boolean hasPumpkin() {
      return (this.entityData.get(DATA_PUMPKIN_ID) & 16) != 0;
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(1, new RangedAttackGoal(this, 1.25, 20, 10.0F));
      this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 1.0, 1.0000001E-5F));
      this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 6.0F));
      this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
      this.targetSelector
         .addGoal(
            1,
            new NearestAttackableTargetGoal<>(
               this, Mob.class, 10, true, false, (arg0_m28cd0c3f8a7f79bf, arg1_m28cd0c3f8a7f79bf) -> arg0_m28cd0c3f8a7f79bf instanceof Enemy
            )
         );
   }

   @Override
   public boolean isSensitiveToWater() {
      return true;
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m88a438db6ac9889a) {
      super.readAdditionalSaveData(arg0_m88a438db6ac9889a);
      if (arg0_m88a438db6ac9889a.contains("Pumpkin")) {
         this.setPumpkin(arg0_m88a438db6ac9889a.getBoolean("Pumpkin"));
      }
   }

   public SnowGolem(EntityType<? extends SnowGolem> arg0_m992a286767b8a9ab, Level arg1_m992a286767b8a9ab) {
      super(arg0_m992a286767b8a9ab, arg1_m992a286767b8a9ab);
   }

   @Override
   public boolean readyForShearing() {
      return this.isAlive() && this.hasPumpkin();
   }
}
