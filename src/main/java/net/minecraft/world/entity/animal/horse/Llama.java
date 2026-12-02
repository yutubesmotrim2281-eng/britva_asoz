package net.minecraft.world.entity.animal.horse;

import com.mojang.serialization.Codec;
import java.util.function.IntFunction;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.VariantHolder;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LlamaFollowCaravanGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.RunAroundLikeCrazyGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.LlamaSpit;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class Llama extends AbstractChestedHorse implements RangedAttackMob, VariantHolder<Llama.Variant> {
   private static final int MAX_STRENGTH = 5;
   private static final EntityDataAccessor<Integer> DATA_STRENGTH_ID = SynchedEntityData.defineId(Llama.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> DATA_VARIANT_ID = SynchedEntityData.defineId(Llama.class, EntityDataSerializers.INT);
   private static final EntityDimensions BABY_DIMENSIONS = EntityType.LLAMA
      .getDimensions()
      .withAttachments(EntityAttachments.builder().attach(EntityAttachment.PASSENGER, 0.0F, EntityType.LLAMA.getHeight() - 0.8125F, -0.3F))
      .scale(0.5F);
   boolean didSpit;
   @Nullable
   private Llama caravanHead;
   @Nullable
   private Llama caravanTail;

   private void setStrength(int arg0_m4643155469e54f53) {
      this.entityData.set(DATA_STRENGTH_ID, Math.max(1, Math.min(5, arg0_m4643155469e54f53)));
   }

   void setDidSpit(boolean arg0_m73aff0d59a3e6070) {
      this.didSpit = arg0_m73aff0d59a3e6070;
   }

   private void spit(LivingEntity arg0_mc19dacbf58a27055) {
      LlamaSpit local2_1_mc19dacbf58a27055 = new LlamaSpit(this.level(), this);
      double local3_2_mc19dacbf58a27055 = arg0_mc19dacbf58a27055.getX() - this.getX();
      double local5_3_mc19dacbf58a27055 = arg0_mc19dacbf58a27055.getY(0.3333333333333333) - local2_1_mc19dacbf58a27055.getY();
      double local7_4_mc19dacbf58a27055 = arg0_mc19dacbf58a27055.getZ() - this.getZ();
      double local9_5_mc19dacbf58a27055 = Math.sqrt(
            local3_2_mc19dacbf58a27055 * local3_2_mc19dacbf58a27055 + local7_4_mc19dacbf58a27055 * local7_4_mc19dacbf58a27055
         )
         * 0.2F;
      if (this.level() instanceof ServerLevel local11_6_mc19dacbf58a27055) {
         Projectile.spawnProjectileUsingShoot(
            local2_1_mc19dacbf58a27055,
            local11_6_mc19dacbf58a27055,
            ItemStack.EMPTY,
            local3_2_mc19dacbf58a27055,
            local5_3_mc19dacbf58a27055 + local9_5_mc19dacbf58a27055,
            local7_4_mc19dacbf58a27055,
            1.5F,
            10.0F
         );
      }

      if (!this.isSilent()) {
         this.level()
            .playSound(
               null,
               this.getX(),
               this.getY(),
               this.getZ(),
               SoundEvents.LLAMA_SPIT,
               this.getSoundSource(),
               1.0F,
               1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.2F
            );
      }

      this.didSpit = true;
   }

   public boolean isTraderLlama() {
      return false;
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m8e2bfeaa55531cbd) {
      super.addAdditionalSaveData(arg0_m8e2bfeaa55531cbd);
      arg0_m8e2bfeaa55531cbd.putInt("Variant", this.getVariant().id);
      arg0_m8e2bfeaa55531cbd.putInt("Strength", this.getStrength());
   }

   @Override
   public boolean causeFallDamage(float arg0_m84631fd017eea212, float arg1_m84631fd017eea212, DamageSource arg2_m84631fd017eea212) {
      int local4_1_m84631fd017eea212 = this.calculateFallDamage(arg0_m84631fd017eea212, arg1_m84631fd017eea212);
      if (local4_1_m84631fd017eea212 <= 0) {
         return false;
      }

      if (arg0_m84631fd017eea212 >= 6.0F) {
         this.hurt(arg2_m84631fd017eea212, local4_1_m84631fd017eea212);
         if (this.isVehicle()) {
            for (Entity local6_4_m84631fd017eea212 : this.getIndirectPassengers()) {
               local6_4_m84631fd017eea212.hurt(arg2_m84631fd017eea212, local4_1_m84631fd017eea212);
            }
         }
      }

      this.playBlockFallSound();
      return true;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_ma9165b8d5e083730) {
      return SoundEvents.LLAMA_HURT;
   }

   @Override
   protected void playChestEquipsSound() {
      this.playSound(SoundEvents.LLAMA_CHEST, 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_mceb5a8153c26573a) {
      super.defineSynchedData(arg0_mceb5a8153c26573a);
      arg0_mceb5a8153c26573a.define(DATA_STRENGTH_ID, 0);
      arg0_mceb5a8153c26573a.define(DATA_VARIANT_ID, 0);
   }

   @Override
   protected void playStepSound(BlockPos arg0_m684663332b9420eb, BlockState arg1_m684663332b9420eb) {
      this.playSound(SoundEvents.LLAMA_STEP, 0.15F, 1.0F);
   }

   public int getStrength() {
      return this.entityData.get(DATA_STRENGTH_ID);
   }

   public boolean inCaravan() {
      return this.caravanHead != null;
   }

   @Override
   public boolean isFood(ItemStack arg0_m336fdac5b5d1f9b4) {
      return arg0_m336fdac5b5d1f9b4.is(ItemTags.LLAMA_FOOD);
   }

   @Override
   protected double followLeashSpeed() {
      return 2.0;
   }

   @Override
   public int getInventoryColumns() {
      return this.hasChest() ? this.getStrength() : 0;
   }

   public void setVariant(Llama.Variant arg0_m7cd62ff47b731845) {
      this.entityData.set(DATA_VARIANT_ID, arg0_m7cd62ff47b731845.id);
   }

   @Override
   public int getMaxTemper() {
      return 30;
   }

   @Override
   protected void followMommy(ServerLevel arg0_m43555055fa189ed1) {
      if (!this.inCaravan() && this.isBaby()) {
         super.followMommy(arg0_m43555055fa189ed1);
      }
   }

   @Override
   public void performRangedAttack(LivingEntity arg0_m56573cd6cd3660c7, float arg1_m56573cd6cd3660c7) {
      this.spit(arg0_m56573cd6cd3660c7);
   }

   @Override
   protected Vec3 getPassengerAttachmentPoint(Entity arg0_m13b0038b844108bd, EntityDimensions arg1_m13b0038b844108bd, float arg2_m13b0038b844108bd) {
      return getDefaultPassengerAttachmentPoint(this, arg0_m13b0038b844108bd, arg1_m13b0038b844108bd.attachments());
   }

   public boolean hasCaravanTail() {
      return this.caravanTail != null;
   }

   public void joinCaravan(Llama arg0_m64771a1dd5afd5af) {
      this.caravanHead = arg0_m64771a1dd5afd5af;
      this.caravanHead.caravanTail = this;
   }

   public void leaveCaravan() {
      if (this.caravanHead != null) {
         this.caravanHead.caravanTail = null;
      }

      this.caravanHead = null;
   }

   @Override
   public boolean canUseSlot(EquipmentSlot arg0_mf4f545539da78682) {
      return true;
   }

   @Override
   public Vec3 getLeashOffset() {
      return new Vec3(0.0, 0.75 * this.getEyeHeight(), this.getBbWidth() * 0.5);
   }

   @Override
   public boolean isSaddleable() {
      return false;
   }

   @Override
   protected boolean handleEating(Player arg0_m2bfd9d8a3c256bf8, ItemStack arg1_m2bfd9d8a3c256bf8) {
      int local3_1_m2bfd9d8a3c256bf8 = 0;
      int local4_2_m2bfd9d8a3c256bf8 = 0;
      float local5_3_m2bfd9d8a3c256bf8 = 0.0F;
      boolean local6_4_m2bfd9d8a3c256bf8 = false;
      if (arg1_m2bfd9d8a3c256bf8.is(Items.WHEAT)) {
         local3_1_m2bfd9d8a3c256bf8 = 10;
         local4_2_m2bfd9d8a3c256bf8 = 3;
         local5_3_m2bfd9d8a3c256bf8 = 2.0F;
      } else if (arg1_m2bfd9d8a3c256bf8.is(Blocks.HAY_BLOCK.asItem())) {
         local3_1_m2bfd9d8a3c256bf8 = 90;
         local4_2_m2bfd9d8a3c256bf8 = 6;
         local5_3_m2bfd9d8a3c256bf8 = 10.0F;
         if (this.isTamed() && this.getAge() == 0 && this.canFallInLove()) {
            local6_4_m2bfd9d8a3c256bf8 = true;
            this.setInLove(arg0_m2bfd9d8a3c256bf8);
         }
      }

      if (this.getHealth() < this.getMaxHealth() && local5_3_m2bfd9d8a3c256bf8 > 0.0F) {
         this.heal(local5_3_m2bfd9d8a3c256bf8);
         local6_4_m2bfd9d8a3c256bf8 = true;
      }

      if (this.isBaby() && local3_1_m2bfd9d8a3c256bf8 > 0) {
         this.level().addParticle(ParticleTypes.HAPPY_VILLAGER, this.getRandomX(1.0), this.getRandomY() + 0.5, this.getRandomZ(1.0), 0.0, 0.0, 0.0);
         if (!this.level().isClientSide) {
            this.ageUp(local3_1_m2bfd9d8a3c256bf8);
         }

         local6_4_m2bfd9d8a3c256bf8 = true;
      }

      if (local4_2_m2bfd9d8a3c256bf8 > 0 && (local6_4_m2bfd9d8a3c256bf8 || !this.isTamed()) && this.getTemper() < this.getMaxTemper()) {
         local6_4_m2bfd9d8a3c256bf8 = true;
         if (!this.level().isClientSide) {
            this.modifyTemper(local4_2_m2bfd9d8a3c256bf8);
         }
      }

      if (local6_4_m2bfd9d8a3c256bf8 && !this.isSilent()) {
         SoundEvent local7_12_m2bfd9d8a3c256bf8 = this.getEatingSound();
         if (local7_12_m2bfd9d8a3c256bf8 != null) {
            this.level()
               .playSound(
                  null,
                  this.getX(),
                  this.getY(),
                  this.getZ(),
                  this.getEatingSound(),
                  this.getSoundSource(),
                  1.0F,
                  1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.2F
               );
         }
      }

      return local6_4_m2bfd9d8a3c256bf8;
   }

   @Nullable
   @Override
   protected SoundEvent getEatingSound() {
      return SoundEvents.LLAMA_EAT;
   }

   @Override
   public EntityDimensions getDefaultDimensions(Pose arg0_mf10cfceb679ebb8d) {
      return this.isBaby() ? BABY_DIMENSIONS : super.getDefaultDimensions(arg0_mf10cfceb679ebb8d);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return createBaseChestedHorseAttributes();
   }

   @Nullable
   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_m53f4ca7adc22a7aa,
      DifficultyInstance arg1_m53f4ca7adc22a7aa,
      EntitySpawnReason arg2_m53f4ca7adc22a7aa,
      @Nullable SpawnGroupData arg3_m53f4ca7adc22a7aa
   ) {
      RandomSource local5_1_m53f4ca7adc22a7aa = arg0_m53f4ca7adc22a7aa.getRandom();
      this.setRandomStrength(local5_1_m53f4ca7adc22a7aa);
      Llama.Variant local6_2_m53f4ca7adc22a7aa;
      if (arg3_m53f4ca7adc22a7aa instanceof Llama.LlamaGroupData) {
         local6_2_m53f4ca7adc22a7aa = ((Llama.LlamaGroupData)arg3_m53f4ca7adc22a7aa).variant;
      } else {
         local6_2_m53f4ca7adc22a7aa = Util.getRandom(Llama.Variant.values(), local5_1_m53f4ca7adc22a7aa);
         arg3_m53f4ca7adc22a7aa = new Llama.LlamaGroupData(local6_2_m53f4ca7adc22a7aa);
      }

      this.setVariant(local6_2_m53f4ca7adc22a7aa);
      return super.finalizeSpawn(arg0_m53f4ca7adc22a7aa, arg1_m53f4ca7adc22a7aa, arg2_m53f4ca7adc22a7aa, arg3_m53f4ca7adc22a7aa);
   }

   @Nullable
   public Llama getBreedOffspring(ServerLevel arg0_m2a8e26d3e9c1cca5, AgeableMob arg1_m2a8e26d3e9c1cca5) {
      Llama local3_1_m2a8e26d3e9c1cca5 = this.makeNewLlama();
      if (local3_1_m2a8e26d3e9c1cca5 != null) {
         this.setOffspringAttributes(arg1_m2a8e26d3e9c1cca5, local3_1_m2a8e26d3e9c1cca5);
         Llama local4_2_m2a8e26d3e9c1cca5 = (Llama)arg1_m2a8e26d3e9c1cca5;
         int local5_3_m2a8e26d3e9c1cca5 = this.random.nextInt(Math.max(this.getStrength(), local4_2_m2a8e26d3e9c1cca5.getStrength())) + 1;
         if (this.random.nextFloat() < 0.03F) {
            local5_3_m2a8e26d3e9c1cca5++;
         }

         local3_1_m2a8e26d3e9c1cca5.setStrength(local5_3_m2a8e26d3e9c1cca5);
         local3_1_m2a8e26d3e9c1cca5.setVariant(this.random.nextBoolean() ? this.getVariant() : local4_2_m2a8e26d3e9c1cca5.getVariant());
      }

      return local3_1_m2a8e26d3e9c1cca5;
   }

   @Override
   public boolean isImmobile() {
      return this.isDeadOrDying() || this.isEating();
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new RunAroundLikeCrazyGoal(this, 1.2));
      this.goalSelector.addGoal(2, new LlamaFollowCaravanGoal(this, 2.1F));
      this.goalSelector.addGoal(3, new RangedAttackGoal(this, 1.25, 40, 20.0F));
      this.goalSelector.addGoal(3, new PanicGoal(this, 1.2));
      this.goalSelector.addGoal(4, new BreedGoal(this, 1.0));
      this.goalSelector.addGoal(5, new TemptGoal(this, 1.25, arg0_m119f9a196b3e361f -> arg0_m119f9a196b3e361f.is(ItemTags.LLAMA_TEMPT_ITEMS), false));
      this.goalSelector.addGoal(6, new FollowParentGoal(this, 1.0));
      this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.7));
      this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 6.0F));
      this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new Llama.LlamaHurtByTargetGoal(this));
      this.targetSelector.addGoal(2, new Llama.LlamaAttackWolfGoal(this));
   }

   @Override
   protected boolean canPerformRearing() {
      return false;
   }

   public Llama(EntityType<? extends Llama> arg0_md3e6c623570c6476, Level arg1_md3e6c623570c6476) {
      super(arg0_md3e6c623570c6476, arg1_md3e6c623570c6476);
      this.getNavigation().setRequiredPathLength(40.0F);
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.LLAMA_AMBIENT;
   }

   @Override
   public boolean canMate(Animal arg0_mce4d1cc90634b140) {
      return arg0_mce4d1cc90634b140 != this && arg0_mce4d1cc90634b140 instanceof Llama && this.canParent() && ((Llama)arg0_mce4d1cc90634b140).canParent();
   }

   @Override
   protected SoundEvent getAngrySound() {
      return SoundEvents.LLAMA_ANGRY;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.LLAMA_DEATH;
   }

   @Nullable
   public Llama getCaravanHead() {
      return this.caravanHead;
   }

   @Nullable
   protected Llama makeNewLlama() {
      return EntityType.LLAMA.create(this.level(), EntitySpawnReason.BREEDING);
   }

   public Llama.Variant getVariant() {
      return Llama.Variant.byId(this.entityData.get(DATA_VARIANT_ID));
   }

   @Override
   public boolean canEatGrass() {
      return false;
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_mccd5bc1b9b83ab6d) {
      this.setStrength(arg0_mccd5bc1b9b83ab6d.getInt("Strength"));
      super.readAdditionalSaveData(arg0_mccd5bc1b9b83ab6d);
      this.setVariant(Llama.Variant.byId(arg0_mccd5bc1b9b83ab6d.getInt("Variant")));
   }

   private void setRandomStrength(RandomSource arg0_ma45073eef42bfae3) {
      int local2_3_ma45073eef42bfae3 = arg0_ma45073eef42bfae3.nextFloat() < 0.04F ? 5 : 3;
      this.setStrength(1 + arg0_ma45073eef42bfae3.nextInt(local2_3_ma45073eef42bfae3));
   }

   static class LlamaAttackWolfGoal extends NearestAttackableTargetGoal<Wolf> {
      @Override
      protected double getFollowDistance() {
         return super.getFollowDistance() * 0.25;
      }

      public LlamaAttackWolfGoal(Llama var1) {
         super(var1, Wolf.class, 16, false, true, (var0, var1x) -> !((Wolf)var0).isTame());
      }
   }

   static class LlamaGroupData extends AgeableMob.AgeableMobGroupData {
      public final Llama.Variant variant;

      LlamaGroupData(Llama.Variant var1) {
         super(true);
         this.variant = var1;
      }
   }

   static class LlamaHurtByTargetGoal extends HurtByTargetGoal {
      @Override
      public boolean canContinueToUse() {
         if (this.mob instanceof Llama var1 && var1.didSpit) {
            var1.setDidSpit(false);
            return false;
         } else {
            return super.canContinueToUse();
         }
      }

      public LlamaHurtByTargetGoal(Llama var1) {
         super(var1);
      }
   }

   public enum Variant implements StringRepresentable {
      CREAMY(0, "creamy"),
      WHITE(1, "white"),
      BROWN(2, "brown"),
      GRAY(3, "gray");

      public static final Codec<Llama.Variant> CODEC = StringRepresentable.fromEnum(Llama.Variant::values);
      private static final IntFunction<Llama.Variant> BY_ID = ByIdMap.continuous(Llama.Variant::getId, values(), ByIdMap.OutOfBoundsStrategy.CLAMP);
      final int id;
      private final String name;

      Variant(int arg2_mab60fce9fc7b97e3, String arg3_mab60fce9fc7b97e3) {
         this.id = arg2_mab60fce9fc7b97e3;
         this.name = arg3_mab60fce9fc7b97e3;
      }

      public int getId() {
         return this.id;
      }

      public static Llama.Variant byId(int arg0_m668cd5da9fc6d862) {
         return BY_ID.apply(arg0_m668cd5da9fc6d862);
      }

      @Override
      public String getSerializedName() {
         return this.name;
      }
   }
}
