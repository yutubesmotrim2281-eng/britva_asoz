package net.minecraft.world.entity.monster;

import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.PathType;

public class WitherSkeleton extends AbstractSkeleton {
   @Override
   public boolean doHurtTarget(ServerLevel arg0_mc24c541481779228, Entity arg1_mc24c541481779228) {
      if (!super.doHurtTarget(arg0_mc24c541481779228, arg1_mc24c541481779228)) {
         return false;
      }

      if (arg1_mc24c541481779228 instanceof LivingEntity) {
         ((LivingEntity)arg1_mc24c541481779228).addEffect(new MobEffectInstance(MobEffects.WITHER, 200), this);
      }

      return true;
   }

   @Override
   protected void populateDefaultEquipmentSlots(RandomSource arg0_m8dbf6fab96a0297e, DifficultyInstance arg1_m8dbf6fab96a0297e) {
      this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.STONE_SWORD));
   }

   @Override
   protected void populateDefaultEquipmentEnchantments(
      ServerLevelAccessor arg0_m09af4f40d836ca92, RandomSource arg1_m09af4f40d836ca92, DifficultyInstance arg2_m09af4f40d836ca92
   ) {
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.WITHER_SKELETON_DEATH;
   }

   @Override
   protected void registerGoals() {
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractPiglin.class, true));
      super.registerGoals();
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_me08fd40f7c7ce947) {
      return SoundEvents.WITHER_SKELETON_HURT;
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.WITHER_SKELETON_AMBIENT;
   }

   @Override
   public TagKey<Item> getPreferredWeaponType() {
      return null;
   }

   @Override
   protected void dropCustomDeathLoot(ServerLevel arg0_m98c441614bc1889d, DamageSource arg1_m98c441614bc1889d, boolean arg2_m98c441614bc1889d) {
      super.dropCustomDeathLoot(arg0_m98c441614bc1889d, arg1_m98c441614bc1889d, arg2_m98c441614bc1889d);
      if (arg1_m98c441614bc1889d.getEntity() instanceof Creeper local4_1_m98c441614bc1889d && local4_1_m98c441614bc1889d.canDropMobsSkull()) {
         local4_1_m98c441614bc1889d.increaseDroppedSkulls();
         this.spawnAtLocation(arg0_m98c441614bc1889d, Items.WITHER_SKELETON_SKULL);
      }
   }

   @Override
   protected AbstractArrow getArrow(ItemStack arg0_m0bc1bc5cafe62232, float arg1_m0bc1bc5cafe62232, @Nullable ItemStack arg2_m0bc1bc5cafe62232) {
      AbstractArrow local4_1_m0bc1bc5cafe62232 = super.getArrow(arg0_m0bc1bc5cafe62232, arg1_m0bc1bc5cafe62232, arg2_m0bc1bc5cafe62232);
      local4_1_m0bc1bc5cafe62232.igniteForSeconds(100.0F);
      return local4_1_m0bc1bc5cafe62232;
   }

   @Override
   public boolean canHoldItem(ItemStack arg0_m25b9fc5ef2fc579f) {
      return !arg0_m25b9fc5ef2fc579f.is(ItemTags.WITHER_SKELETON_DISLIKED_WEAPONS) && super.canHoldItem(arg0_m25b9fc5ef2fc579f);
   }

   @Override
   public boolean canBeAffected(MobEffectInstance arg0_mf91f8282744a6002) {
      return arg0_mf91f8282744a6002.is(MobEffects.WITHER) ? false : super.canBeAffected(arg0_mf91f8282744a6002);
   }

   public WitherSkeleton(EntityType<? extends WitherSkeleton> arg0_m3fe50b6f9dcd5f20, Level arg1_m3fe50b6f9dcd5f20) {
      super(arg0_m3fe50b6f9dcd5f20, arg1_m3fe50b6f9dcd5f20);
      this.setPathfindingMalus(PathType.LAVA, 8.0F);
   }

   @Override
   SoundEvent getStepSound() {
      return SoundEvents.WITHER_SKELETON_STEP;
   }

   @Nullable
   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_m2c7da5f84efaca6a,
      DifficultyInstance arg1_m2c7da5f84efaca6a,
      EntitySpawnReason arg2_m2c7da5f84efaca6a,
      @Nullable SpawnGroupData arg3_m2c7da5f84efaca6a
   ) {
      SpawnGroupData local5_1_m2c7da5f84efaca6a = super.finalizeSpawn(
         arg0_m2c7da5f84efaca6a, arg1_m2c7da5f84efaca6a, arg2_m2c7da5f84efaca6a, arg3_m2c7da5f84efaca6a
      );
      this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(4.0);
      this.reassessWeaponGoal();
      return local5_1_m2c7da5f84efaca6a;
   }
}
