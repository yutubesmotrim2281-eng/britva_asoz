package net.minecraft.world.entity.monster;

import java.util.EnumSet;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BreakDoorGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.util.GoalUtils;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.creaking.Creaking;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.providers.EnchantmentProvider;
import net.minecraft.world.item.enchantment.providers.VanillaEnchantmentProviders;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

public class Vindicator extends AbstractIllager {
   private static final String TAG_JOHNNY = "Johnny";
   static final Predicate<Difficulty> DOOR_BREAKING_PREDICATE = arg0_mb7feb5b525ccf564 -> arg0_mb7feb5b525ccf564 == Difficulty.NORMAL
      || arg0_mb7feb5b525ccf564 == Difficulty.HARD;
   boolean isJohnny;

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m7effed31d2bb3d40) {
      super.addAdditionalSaveData(arg0_m7effed31d2bb3d40);
      if (this.isJohnny) {
         arg0_m7effed31d2bb3d40.putBoolean("Johnny", true);
      }
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.VINDICATOR_DEATH;
   }

   @Override
   public void setCustomName(@Nullable Component arg0_mbfdf99fe6e8ecdb3) {
      super.setCustomName(arg0_mbfdf99fe6e8ecdb3);
      if (!this.isJohnny && arg0_mbfdf99fe6e8ecdb3 != null && arg0_mbfdf99fe6e8ecdb3.getString().equals("Johnny")) {
         this.isJohnny = true;
      }
   }

   @Override
   protected void populateDefaultEquipmentSlots(RandomSource arg0_me38d0df6382cf2c4, DifficultyInstance arg1_me38d0df6382cf2c4) {
      if (this.getCurrentRaid() == null) {
         this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_AXE));
      }
   }

   @Override
   public SoundEvent getCelebrateSound() {
      return SoundEvents.VINDICATOR_CELEBRATE;
   }

   @Override
   protected void customServerAiStep(ServerLevel arg0_m15f249e7dbd11687) {
      if (!this.isNoAi() && GoalUtils.hasGroundPathNavigation(this)) {
         boolean local2_1_m15f249e7dbd11687 = arg0_m15f249e7dbd11687.isRaided(this.blockPosition());
         ((GroundPathNavigation)this.getNavigation()).setCanOpenDoors(local2_1_m15f249e7dbd11687);
      }

      super.customServerAiStep(arg0_m15f249e7dbd11687);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_md7f3a855c7927b50) {
      super.readAdditionalSaveData(arg0_md7f3a855c7927b50);
      if (arg0_md7f3a855c7927b50.contains("Johnny", 99)) {
         this.isJohnny = arg0_md7f3a855c7927b50.getBoolean("Johnny");
      }
   }

   public Vindicator(EntityType<? extends Vindicator> arg0_m93e22f3167682084, Level arg1_m93e22f3167682084) {
      super(arg0_m93e22f3167682084, arg1_m93e22f3167682084);
   }

   @Override
   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Creaking.class, 8.0F, 1.0, 1.2));
      this.goalSelector.addGoal(2, new Vindicator.VindicatorBreakDoorGoal(this));
      this.goalSelector.addGoal(3, new AbstractIllager.RaiderOpenDoorGoal(this));
      this.goalSelector.addGoal(4, new Raider.HoldGroundAttackGoal(this, 10.0F));
      this.goalSelector.addGoal(5, new MeleeAttackGoal(this, 1.0, false));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, Raider.class).setAlertOthers());
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true));
      this.targetSelector.addGoal(4, new Vindicator.VindicatorJohnnyAttackGoal(this));
      this.goalSelector.addGoal(8, new RandomStrollGoal(this, 0.6));
      this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 3.0F, 1.0F));
      this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8.0F));
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m6873d9b1d4d76b87) {
      return SoundEvents.VINDICATOR_HURT;
   }

   @Override
   public void applyRaidBuffs(ServerLevel arg0_m9e0be2e0d1edda2e, int arg1_m9e0be2e0d1edda2e, boolean arg2_m9e0be2e0d1edda2e) {
      ItemStack local4_1_m9e0be2e0d1edda2e = new ItemStack(Items.IRON_AXE);
      Raid local5_2_m9e0be2e0d1edda2e = this.getCurrentRaid();
      boolean local6_5_m9e0be2e0d1edda2e = this.random.nextFloat() <= local5_2_m9e0be2e0d1edda2e.getEnchantOdds();
      if (local6_5_m9e0be2e0d1edda2e) {
         ResourceKey<EnchantmentProvider> local7_8_m9e0be2e0d1edda2e = arg1_m9e0be2e0d1edda2e > local5_2_m9e0be2e0d1edda2e.getNumGroups(Difficulty.NORMAL)
            ? VanillaEnchantmentProviders.RAID_VINDICATOR_POST_WAVE_5
            : VanillaEnchantmentProviders.RAID_VINDICATOR;
         EnchantmentHelper.enchantItemFromProvider(
            local4_1_m9e0be2e0d1edda2e,
            arg0_m9e0be2e0d1edda2e.registryAccess(),
            local7_8_m9e0be2e0d1edda2e,
            arg0_m9e0be2e0d1edda2e.getCurrentDifficultyAt(this.blockPosition()),
            this.random
         );
      }

      this.setItemSlot(EquipmentSlot.MAINHAND, local4_1_m9e0be2e0d1edda2e);
   }

   @Nullable
   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_m44c0577331f806ec,
      DifficultyInstance arg1_m44c0577331f806ec,
      EntitySpawnReason arg2_m44c0577331f806ec,
      @Nullable SpawnGroupData arg3_m44c0577331f806ec
   ) {
      SpawnGroupData local5_1_m44c0577331f806ec = super.finalizeSpawn(
         arg0_m44c0577331f806ec, arg1_m44c0577331f806ec, arg2_m44c0577331f806ec, arg3_m44c0577331f806ec
      );
      ((GroundPathNavigation)this.getNavigation()).setCanOpenDoors(true);
      RandomSource local6_2_m44c0577331f806ec = arg0_m44c0577331f806ec.getRandom();
      this.populateDefaultEquipmentSlots(local6_2_m44c0577331f806ec, arg1_m44c0577331f806ec);
      this.populateDefaultEquipmentEnchantments(arg0_m44c0577331f806ec, local6_2_m44c0577331f806ec, arg1_m44c0577331f806ec);
      return local5_1_m44c0577331f806ec;
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.VINDICATOR_AMBIENT;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MOVEMENT_SPEED, 0.35F)
         .add(Attributes.FOLLOW_RANGE, 12.0)
         .add(Attributes.MAX_HEALTH, 24.0)
         .add(Attributes.ATTACK_DAMAGE, 5.0);
   }

   @Override
   public AbstractIllager.IllagerArmPose getArmPose() {
      if (this.isAggressive()) {
         return AbstractIllager.IllagerArmPose.ATTACKING;
      } else {
         return this.isCelebrating() ? AbstractIllager.IllagerArmPose.CELEBRATING : AbstractIllager.IllagerArmPose.CROSSED;
      }
   }

   static class VindicatorBreakDoorGoal extends BreakDoorGoal {
      public VindicatorBreakDoorGoal(Mob var1) {
         super(var1, 6, Vindicator.DOOR_BREAKING_PREDICATE);
         this.setFlags(EnumSet.of(Goal.Flag.MOVE));
      }

      @Override
      public void start() {
         super.start();
         this.mob.setNoActionTime(0);
      }

      @Override
      public boolean canUse() {
         Vindicator var1 = (Vindicator)this.mob;
         return var1.hasActiveRaid() && var1.random.nextInt(reducedTickDelay(10)) == 0 && super.canUse();
      }

      @Override
      public boolean canContinueToUse() {
         Vindicator var1 = (Vindicator)this.mob;
         return var1.hasActiveRaid() && super.canContinueToUse();
      }
   }

   static class VindicatorJohnnyAttackGoal extends NearestAttackableTargetGoal<LivingEntity> {
      @Override
      public void start() {
         super.start();
         this.mob.setNoActionTime(0);
      }

      public VindicatorJohnnyAttackGoal(Vindicator var1) {
         super(var1, LivingEntity.class, 0, true, true, (var0, var1x) -> var0.attackable());
      }

      @Override
      public boolean canUse() {
         return ((Vindicator)this.mob).isJohnny && super.canUse();
      }
   }
}
