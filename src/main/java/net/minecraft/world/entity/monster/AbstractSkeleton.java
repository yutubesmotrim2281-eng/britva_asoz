package net.minecraft.world.entity.monster;

import java.time.LocalDate;
import java.time.temporal.ChronoField;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FleeSunGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import net.minecraft.world.entity.ai.goal.RestrictSunGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public abstract class AbstractSkeleton extends Monster implements RangedAttackMob {
   private static final int HARD_ATTACK_INTERVAL = 20;
   private static final int NORMAL_ATTACK_INTERVAL = 40;
   private final RangedBowAttackGoal<AbstractSkeleton> bowGoal = new RangedBowAttackGoal<>(this, 1.0, 20, 15.0F);
   private final MeleeAttackGoal meleeGoal = new MeleeAttackGoal(this, 1.2, false) {
      @Override
      public void stop() {
         super.stop();
         AbstractSkeleton.this.setAggressive(false);
      }

      @Override
      public void start() {
         super.start();
         AbstractSkeleton.this.setAggressive(true);
      }
   };

   @Override
   protected void populateDefaultEquipmentSlots(RandomSource arg0_m8b642b3e454af61b, DifficultyInstance arg1_m8b642b3e454af61b) {
      super.populateDefaultEquipmentSlots(arg0_m8b642b3e454af61b, arg1_m8b642b3e454af61b);
      this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m6e68110a182c0713) {
      super.readAdditionalSaveData(arg0_m6e68110a182c0713);
      this.reassessWeaponGoal();
   }

   @Override
   public void rideTick() {
      super.rideTick();
      if (this.getControlledVehicle() instanceof PathfinderMob local1_1_mdc8b49c422be1cc7) {
         this.yBodyRot = local1_1_mdc8b49c422be1cc7.yBodyRot;
      }
   }

   public boolean isShaking() {
      return this.isFullyFrozen();
   }

   @Override
   public void setItemSlot(EquipmentSlot arg0_mb6212e0f66761c37, ItemStack arg1_mb6212e0f66761c37) {
      super.setItemSlot(arg0_mb6212e0f66761c37, arg1_mb6212e0f66761c37);
      if (!this.level().isClientSide) {
         this.reassessWeaponGoal();
      }
   }

   public void reassessWeaponGoal() {
      if (this.level() != null && !this.level().isClientSide) {
         this.goalSelector.removeGoal(this.meleeGoal);
         this.goalSelector.removeGoal(this.bowGoal);
         ItemStack local1_1_m1a4a36dfe5fe051e = this.getItemInHand(ProjectileUtil.getWeaponHoldingHand(this, Items.BOW));
         if (local1_1_m1a4a36dfe5fe051e.is(Items.BOW)) {
            int local2_2_m1a4a36dfe5fe051e = this.getHardAttackInterval();
            if (this.level().getDifficulty() != Difficulty.HARD) {
               local2_2_m1a4a36dfe5fe051e = this.getAttackInterval();
            }

            this.bowGoal.setMinAttackInterval(local2_2_m1a4a36dfe5fe051e);
            this.goalSelector.addGoal(4, this.bowGoal);
         } else {
            this.goalSelector.addGoal(4, this.meleeGoal);
         }
      }
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(2, new RestrictSunGoal(this));
      this.goalSelector.addGoal(3, new FleeSunGoal(this, 1.0));
      this.goalSelector.addGoal(3, new AvoidEntityGoal<>(this, Wolf.class, 6.0F, 1.0, 1.2));
      this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0));
      this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Turtle.class, 10, true, false, Turtle.BABY_ON_LAND_SELECTOR));
   }

   @Override
   public boolean canFireProjectileWeapon(ProjectileWeaponItem arg0_m81da170b9bb07175) {
      return arg0_m81da170b9bb07175 == Items.BOW;
   }

   @Override
   public void performRangedAttack(LivingEntity arg0_m2c932e080eac0c59, float arg1_m2c932e080eac0c59) {
      ItemStack local3_1_m2c932e080eac0c59 = this.getItemInHand(ProjectileUtil.getWeaponHoldingHand(this, Items.BOW));
      ItemStack local4_2_m2c932e080eac0c59 = this.getProjectile(local3_1_m2c932e080eac0c59);
      AbstractArrow local5_3_m2c932e080eac0c59 = this.getArrow(local4_2_m2c932e080eac0c59, arg1_m2c932e080eac0c59, local3_1_m2c932e080eac0c59);
      double local6_4_m2c932e080eac0c59 = arg0_m2c932e080eac0c59.getX() - this.getX();
      double local8_5_m2c932e080eac0c59 = arg0_m2c932e080eac0c59.getY(0.3333333333333333) - local5_3_m2c932e080eac0c59.getY();
      double local10_6_m2c932e080eac0c59 = arg0_m2c932e080eac0c59.getZ() - this.getZ();
      double local12_7_m2c932e080eac0c59 = Math.sqrt(
         local6_4_m2c932e080eac0c59 * local6_4_m2c932e080eac0c59 + local10_6_m2c932e080eac0c59 * local10_6_m2c932e080eac0c59
      );
      if (this.level() instanceof ServerLevel local14_8_m2c932e080eac0c59) {
         Projectile.spawnProjectileUsingShoot(
            local5_3_m2c932e080eac0c59,
            local14_8_m2c932e080eac0c59,
            local4_2_m2c932e080eac0c59,
            local6_4_m2c932e080eac0c59,
            local8_5_m2c932e080eac0c59 + local12_7_m2c932e080eac0c59 * 0.2F,
            local10_6_m2c932e080eac0c59,
            1.6F,
            14 - local14_8_m2c932e080eac0c59.getDifficulty().getId() * 4
         );
      }

      this.playSound(SoundEvents.SKELETON_SHOOT, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
   }

   @Override
   protected void playStepSound(BlockPos arg0_m9bb97e431d384436, BlockState arg1_m9bb97e431d384436) {
      this.playSound(this.getStepSound(), 0.15F, 1.0F);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes().add(Attributes.MOVEMENT_SPEED, 0.25);
   }

   @Override
   public void aiStep() {
      boolean local1_1_mdf9618cadc69fc08 = this.isSunBurnTick();
      if (local1_1_mdf9618cadc69fc08) {
         ItemStack local2_2_mdf9618cadc69fc08 = this.getItemBySlot(EquipmentSlot.HEAD);
         if (!local2_2_mdf9618cadc69fc08.isEmpty()) {
            if (local2_2_mdf9618cadc69fc08.isDamageableItem()) {
               Item local3_3_mdf9618cadc69fc08 = local2_2_mdf9618cadc69fc08.getItem();
               local2_2_mdf9618cadc69fc08.setDamageValue(local2_2_mdf9618cadc69fc08.getDamageValue() + this.random.nextInt(2));
               if (local2_2_mdf9618cadc69fc08.getDamageValue() >= local2_2_mdf9618cadc69fc08.getMaxDamage()) {
                  this.onEquippedItemBroken(local3_3_mdf9618cadc69fc08, EquipmentSlot.HEAD);
                  this.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
               }
            }

            local1_1_mdf9618cadc69fc08 = false;
         }

         if (local1_1_mdf9618cadc69fc08) {
            this.igniteForSeconds(8.0F);
         }
      }

      super.aiStep();
   }

   @Override
   public TagKey<Item> getPreferredWeaponType() {
      return ItemTags.SKELETON_PREFERRED_WEAPONS;
   }

   protected AbstractArrow getArrow(ItemStack arg0_ma8f7658d89e5f0dd, float arg1_ma8f7658d89e5f0dd, @Nullable ItemStack arg2_ma8f7658d89e5f0dd) {
      return ProjectileUtil.getMobArrow(this, arg0_ma8f7658d89e5f0dd, arg1_ma8f7658d89e5f0dd, arg2_ma8f7658d89e5f0dd);
   }

   @Nullable
   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_m9ddce98811af683a,
      DifficultyInstance arg1_m9ddce98811af683a,
      EntitySpawnReason arg2_m9ddce98811af683a,
      @Nullable SpawnGroupData arg3_m9ddce98811af683a
   ) {
      arg3_m9ddce98811af683a = super.finalizeSpawn(arg0_m9ddce98811af683a, arg1_m9ddce98811af683a, arg2_m9ddce98811af683a, arg3_m9ddce98811af683a);
      RandomSource local5_1_m9ddce98811af683a = arg0_m9ddce98811af683a.getRandom();
      this.populateDefaultEquipmentSlots(local5_1_m9ddce98811af683a, arg1_m9ddce98811af683a);
      this.populateDefaultEquipmentEnchantments(arg0_m9ddce98811af683a, local5_1_m9ddce98811af683a, arg1_m9ddce98811af683a);
      this.reassessWeaponGoal();
      this.setCanPickUpLoot(local5_1_m9ddce98811af683a.nextFloat() < 0.55F * arg1_m9ddce98811af683a.getSpecialMultiplier());
      if (this.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
         LocalDate local6_4_m9ddce98811af683a = LocalDate.now();
         int local7_5_m9ddce98811af683a = local6_4_m9ddce98811af683a.get(ChronoField.DAY_OF_MONTH);
         int local8_6_m9ddce98811af683a = local6_4_m9ddce98811af683a.get(ChronoField.MONTH_OF_YEAR);
         if (local8_6_m9ddce98811af683a == 10 && local7_5_m9ddce98811af683a == 31 && local5_1_m9ddce98811af683a.nextFloat() < 0.25F) {
            this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(local5_1_m9ddce98811af683a.nextFloat() < 0.1F ? Blocks.JACK_O_LANTERN : Blocks.CARVED_PUMPKIN));
            this.armorDropChances[EquipmentSlot.HEAD.getIndex()] = 0.0F;
         }
      }

      return arg3_m9ddce98811af683a;
   }

   protected int getHardAttackInterval() {
      return 20;
   }

   abstract SoundEvent getStepSound();

   protected int getAttackInterval() {
      return 40;
   }

   protected AbstractSkeleton(EntityType<? extends AbstractSkeleton> arg0_mbe345ea8bbe8f540, Level arg1_mbe345ea8bbe8f540) {
      super(arg0_mbe345ea8bbe8f540, arg1_mbe345ea8bbe8f540);
      this.reassessWeaponGoal();
   }
}
