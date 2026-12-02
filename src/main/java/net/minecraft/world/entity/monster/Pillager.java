package net.minecraft.world.entity.monster;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RangedCrossbowAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.creaking.Creaking;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.InventoryCarrier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.providers.EnchantmentProvider;
import net.minecraft.world.item.enchantment.providers.VanillaEnchantmentProviders;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;

public class Pillager extends AbstractIllager implements CrossbowAttackMob, InventoryCarrier {
   private static final EntityDataAccessor<Boolean> IS_CHARGING_CROSSBOW = SynchedEntityData.defineId(Pillager.class, EntityDataSerializers.BOOLEAN);
   private static final int INVENTORY_SIZE = 5;
   private static final int SLOT_OFFSET = 300;
   private final SimpleContainer inventory = new SimpleContainer(5);

   @Nullable
   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_m25d85962e543f405,
      DifficultyInstance arg1_m25d85962e543f405,
      EntitySpawnReason arg2_m25d85962e543f405,
      @Nullable SpawnGroupData arg3_m25d85962e543f405
   ) {
      RandomSource local5_1_m25d85962e543f405 = arg0_m25d85962e543f405.getRandom();
      this.populateDefaultEquipmentSlots(local5_1_m25d85962e543f405, arg1_m25d85962e543f405);
      this.populateDefaultEquipmentEnchantments(arg0_m25d85962e543f405, local5_1_m25d85962e543f405, arg1_m25d85962e543f405);
      return super.finalizeSpawn(arg0_m25d85962e543f405, arg1_m25d85962e543f405, arg2_m25d85962e543f405, arg3_m25d85962e543f405);
   }

   @Override
   public int getMaxSpawnClusterSize() {
      return 1;
   }

   @Override
   protected void enchantSpawnedWeapon(
      ServerLevelAccessor arg0_m3c31df2b764c6ceb, RandomSource arg1_m3c31df2b764c6ceb, DifficultyInstance arg2_m3c31df2b764c6ceb
   ) {
      super.enchantSpawnedWeapon(arg0_m3c31df2b764c6ceb, arg1_m3c31df2b764c6ceb, arg2_m3c31df2b764c6ceb);
      if (arg1_m3c31df2b764c6ceb.nextInt(300) == 0) {
         ItemStack local4_1_m3c31df2b764c6ceb = this.getMainHandItem();
         if (local4_1_m3c31df2b764c6ceb.is(Items.CROSSBOW)) {
            EnchantmentHelper.enchantItemFromProvider(
               local4_1_m3c31df2b764c6ceb,
               arg0_m3c31df2b764c6ceb.registryAccess(),
               VanillaEnchantmentProviders.PILLAGER_SPAWN_CROSSBOW,
               arg2_m3c31df2b764c6ceb,
               arg1_m3c31df2b764c6ceb
            );
         }
      }
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.PILLAGER_AMBIENT;
   }

   @Override
   protected void pickUpItem(ServerLevel arg0_mbafd90c655410e48, ItemEntity arg1_mbafd90c655410e48) {
      ItemStack local3_1_mbafd90c655410e48 = arg1_mbafd90c655410e48.getItem();
      if (local3_1_mbafd90c655410e48.getItem() instanceof BannerItem) {
         super.pickUpItem(arg0_mbafd90c655410e48, arg1_mbafd90c655410e48);
      } else if (this.wantsItem(local3_1_mbafd90c655410e48)) {
         this.onItemPickup(arg1_mbafd90c655410e48);
         ItemStack local4_3_mbafd90c655410e48 = this.inventory.addItem(local3_1_mbafd90c655410e48);
         if (local4_3_mbafd90c655410e48.isEmpty()) {
            arg1_mbafd90c655410e48.discard();
         } else {
            local3_1_mbafd90c655410e48.setCount(local4_3_mbafd90c655410e48.getCount());
         }
      }
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m45abc33c11af164f) {
      super.addAdditionalSaveData(arg0_m45abc33c11af164f);
      this.writeInventoryToTag(arg0_m45abc33c11af164f, this.registryAccess());
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_mdafd256a99cacb6c) {
      super.readAdditionalSaveData(arg0_mdafd256a99cacb6c);
      this.readInventoryFromTag(arg0_mdafd256a99cacb6c, this.registryAccess());
      this.setCanPickUpLoot(true);
   }

   @Override
   public float getWalkTargetValue(BlockPos arg0_m66daf8be36d26ea4, LevelReader arg1_m66daf8be36d26ea4) {
      return 0.0F;
   }

   @Override
   public TagKey<Item> getPreferredWeaponType() {
      return ItemTags.PILLAGER_PREFERRED_WEAPONS;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_mfe79a3e9445a8ff8) {
      super.defineSynchedData(arg0_mfe79a3e9445a8ff8);
      arg0_mfe79a3e9445a8ff8.define(IS_CHARGING_CROSSBOW, false);
   }

   private boolean wantsItem(ItemStack arg0_m1eef9f2144f319e8) {
      return this.hasActiveRaid() && arg0_m1eef9f2144f319e8.is(Items.WHITE_BANNER);
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.PILLAGER_DEATH;
   }

   public Pillager(EntityType<? extends Pillager> arg0_m5994c12165ddf634, Level arg1_m5994c12165ddf634) {
      super(arg0_m5994c12165ddf634, arg1_m5994c12165ddf634);
   }

   @Override
   public SimpleContainer getInventory() {
      return this.inventory;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_mc8c1c559cf0ec0e3) {
      return SoundEvents.PILLAGER_HURT;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MOVEMENT_SPEED, 0.35F)
         .add(Attributes.MAX_HEALTH, 24.0)
         .add(Attributes.ATTACK_DAMAGE, 5.0)
         .add(Attributes.FOLLOW_RANGE, 32.0);
   }

   @Override
   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Creaking.class, 8.0F, 1.0, 1.2));
      this.goalSelector.addGoal(2, new Raider.HoldGroundAttackGoal(this, 10.0F));
      this.goalSelector.addGoal(3, new RangedCrossbowAttackGoal<>(this, 1.0, 8.0F));
      this.goalSelector.addGoal(8, new RandomStrollGoal(this, 0.6));
      this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 15.0F, 1.0F));
      this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 15.0F));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, Raider.class).setAlertOthers());
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, false));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true));
   }

   @Override
   public boolean canFireProjectileWeapon(ProjectileWeaponItem arg0_mb6db4c1b1289124a) {
      return arg0_mb6db4c1b1289124a == Items.CROSSBOW;
   }

   @Override
   public void onCrossbowAttackPerformed() {
      this.noActionTime = 0;
   }

   @Override
   public SlotAccess getSlot(int arg0_m17620e4628d3b5e2) {
      int local2_1_m17620e4628d3b5e2 = arg0_m17620e4628d3b5e2 - 300;
      return local2_1_m17620e4628d3b5e2 >= 0 && local2_1_m17620e4628d3b5e2 < this.inventory.getContainerSize()
         ? SlotAccess.forContainer(this.inventory, local2_1_m17620e4628d3b5e2)
         : super.getSlot(arg0_m17620e4628d3b5e2);
   }

   @Override
   public AbstractIllager.IllagerArmPose getArmPose() {
      if (this.isChargingCrossbow()) {
         return AbstractIllager.IllagerArmPose.CROSSBOW_CHARGE;
      } else if (this.isHolding(Items.CROSSBOW)) {
         return AbstractIllager.IllagerArmPose.CROSSBOW_HOLD;
      } else {
         return this.isAggressive() ? AbstractIllager.IllagerArmPose.ATTACKING : AbstractIllager.IllagerArmPose.NEUTRAL;
      }
   }

   @Override
   public void setChargingCrossbow(boolean arg0_ma770cc4385242b5d) {
      this.entityData.set(IS_CHARGING_CROSSBOW, arg0_ma770cc4385242b5d);
   }

   @Override
   public SoundEvent getCelebrateSound() {
      return SoundEvents.PILLAGER_CELEBRATE;
   }

   @Override
   public void performRangedAttack(LivingEntity arg0_md183d5b09c9d71a7, float arg1_md183d5b09c9d71a7) {
      this.performCrossbowAttack(this, 1.6F);
   }

   public boolean isChargingCrossbow() {
      return this.entityData.get(IS_CHARGING_CROSSBOW);
   }

   @Override
   public void applyRaidBuffs(ServerLevel arg0_mc5467286c737d7cc, int arg1_mc5467286c737d7cc, boolean arg2_mc5467286c737d7cc) {
      Raid local4_1_mc5467286c737d7cc = this.getCurrentRaid();
      boolean local5_4_mc5467286c737d7cc = this.random.nextFloat() <= local4_1_mc5467286c737d7cc.getEnchantOdds();
      if (local5_4_mc5467286c737d7cc) {
         ItemStack local6_5_mc5467286c737d7cc = new ItemStack(Items.CROSSBOW);
         ResourceKey<EnchantmentProvider> local7_6_mc5467286c737d7cc;
         if (arg1_mc5467286c737d7cc > local4_1_mc5467286c737d7cc.getNumGroups(Difficulty.NORMAL)) {
            local7_6_mc5467286c737d7cc = VanillaEnchantmentProviders.RAID_PILLAGER_POST_WAVE_5;
         } else if (arg1_mc5467286c737d7cc > local4_1_mc5467286c737d7cc.getNumGroups(Difficulty.EASY)) {
            local7_6_mc5467286c737d7cc = VanillaEnchantmentProviders.RAID_PILLAGER_POST_WAVE_3;
         } else {
            local7_6_mc5467286c737d7cc = null;
         }

         if (local7_6_mc5467286c737d7cc != null) {
            EnchantmentHelper.enchantItemFromProvider(
               local6_5_mc5467286c737d7cc,
               arg0_mc5467286c737d7cc.registryAccess(),
               local7_6_mc5467286c737d7cc,
               arg0_mc5467286c737d7cc.getCurrentDifficultyAt(this.blockPosition()),
               this.getRandom()
            );
            this.setItemSlot(EquipmentSlot.MAINHAND, local6_5_mc5467286c737d7cc);
         }
      }
   }

   @Override
   protected void populateDefaultEquipmentSlots(RandomSource arg0_mcdd4e5c88f55fb91, DifficultyInstance arg1_mcdd4e5c88f55fb91) {
      this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.CROSSBOW));
   }
}
