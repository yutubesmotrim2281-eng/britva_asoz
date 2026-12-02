package net.minecraft.world.entity;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Iterables;
import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Vec3i;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.JumpControl;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.sensing.Sensing;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractBoat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.enchantment.providers.VanillaEnchantmentProviders;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;

public abstract class Mob extends LivingEntity implements Leashable, Targeting, EquipmentUser {
   private static final EntityDataAccessor<Byte> DATA_MOB_FLAGS_ID = SynchedEntityData.defineId(Mob.class, EntityDataSerializers.BYTE);
   private static final int MOB_FLAG_NO_AI = 1;
   private static final int MOB_FLAG_LEFTHANDED = 2;
   private static final int MOB_FLAG_AGGRESSIVE = 4;
   protected static final int PICKUP_REACH = 1;
   private static final Vec3i ITEM_PICKUP_REACH = new Vec3i(1, 0, 1);
   private static final List<EquipmentSlot> EQUIPMENT_POPULATION_ORDER = List.of(
      EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
   );
   public static final float MAX_WEARING_ARMOR_CHANCE = 0.15F;
   public static final float MAX_PICKUP_LOOT_CHANCE = 0.55F;
   public static final float MAX_ENCHANTED_ARMOR_CHANCE = 0.5F;
   public static final float MAX_ENCHANTED_WEAPON_CHANCE = 0.25F;
   public static final float DEFAULT_EQUIPMENT_DROP_CHANCE = 0.085F;
   public static final float PRESERVE_ITEM_DROP_CHANCE_THRESHOLD = 1.0F;
   public static final int PRESERVE_ITEM_DROP_CHANCE = 2;
   public static final int UPDATE_GOAL_SELECTOR_EVERY_N_TICKS = 2;
   private static final double DEFAULT_ATTACK_REACH = Math.sqrt(2.04F) - 0.6F;
   protected static final ResourceLocation RANDOM_SPAWN_BONUS_ID = ResourceLocation.withDefaultNamespace("random_spawn_bonus");
   public int ambientSoundTime;
   protected int xpReward;
   protected LookControl lookControl;
   protected MoveControl moveControl;
   protected JumpControl jumpControl;
   private final BodyRotationControl bodyRotationControl;
   protected PathNavigation navigation;
   protected final GoalSelector goalSelector;
   protected final GoalSelector targetSelector;
   @Nullable
   private LivingEntity target;
   private final Sensing sensing;
   private final NonNullList<ItemStack> handItems = NonNullList.withSize(2, ItemStack.EMPTY);
   protected final float[] handDropChances = new float[2];
   private final NonNullList<ItemStack> armorItems = NonNullList.withSize(4, ItemStack.EMPTY);
   protected final float[] armorDropChances = new float[4];
   private ItemStack bodyArmorItem = ItemStack.EMPTY;
   protected float bodyArmorDropChance;
   private boolean canPickUpLoot;
   private boolean persistenceRequired;
   private final Map<PathType, Float> pathfindingMalus = Maps.newEnumMap(PathType.class);
   private Optional<ResourceKey<LootTable>> lootTable = Optional.empty();
   private long lootTableSeed;
   @Nullable
   private Leashable.LeashData leashData;
   private BlockPos restrictCenter = BlockPos.ZERO;
   private float restrictRadius = -1.0F;

   @Nullable
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_m0d8e9020144e28a4,
      DifficultyInstance arg1_m0d8e9020144e28a4,
      EntitySpawnReason arg2_m0d8e9020144e28a4,
      @Nullable SpawnGroupData arg3_m0d8e9020144e28a4
   ) {
      RandomSource local5_1_m0d8e9020144e28a4 = arg0_m0d8e9020144e28a4.getRandom();
      AttributeInstance local6_2_m0d8e9020144e28a4 = Objects.requireNonNull(this.getAttribute(Attributes.FOLLOW_RANGE));
      if (!local6_2_m0d8e9020144e28a4.hasModifier(RANDOM_SPAWN_BONUS_ID)) {
         local6_2_m0d8e9020144e28a4.addPermanentModifier(
            new AttributeModifier(
               RANDOM_SPAWN_BONUS_ID, local5_1_m0d8e9020144e28a4.triangle(0.0, 0.11485000000000001), AttributeModifier.Operation.ADD_MULTIPLIED_BASE
            )
         );
      }

      this.setLeftHanded(local5_1_m0d8e9020144e28a4.nextFloat() < 0.05F);
      return arg3_m0d8e9020144e28a4;
   }

   public boolean canHoldItem(ItemStack arg0_m93b8e83f9210e354) {
      return true;
   }

   @Override
   public void onLeashRemoved() {
      if (this.getLeashData() == null) {
         this.clearRestriction();
      }
   }

   @Override
   public Iterable<ItemStack> getHandSlots() {
      return this.handItems;
   }

   protected AABB getAttackBoundingBox() {
      Entity local1_1_mce69fa6693077d8e = this.getVehicle();
      AABB local2_4_mce69fa6693077d8e;
      if (local1_1_mce69fa6693077d8e != null) {
         AABB local3_2_mce69fa6693077d8e = local1_1_mce69fa6693077d8e.getBoundingBox();
         AABB local4_3_mce69fa6693077d8e = this.getBoundingBox();
         local2_4_mce69fa6693077d8e = new AABB(
            Math.min(local4_3_mce69fa6693077d8e.minX, local3_2_mce69fa6693077d8e.minX),
            local4_3_mce69fa6693077d8e.minY,
            Math.min(local4_3_mce69fa6693077d8e.minZ, local3_2_mce69fa6693077d8e.minZ),
            Math.max(local4_3_mce69fa6693077d8e.maxX, local3_2_mce69fa6693077d8e.maxX),
            local4_3_mce69fa6693077d8e.maxY,
            Math.max(local4_3_mce69fa6693077d8e.maxZ, local3_2_mce69fa6693077d8e.maxZ)
         );
      } else {
         local2_4_mce69fa6693077d8e = this.getBoundingBox();
      }

      return local2_4_mce69fa6693077d8e.inflate(DEFAULT_ATTACK_REACH, 0.0, DEFAULT_ATTACK_REACH);
   }

   public LookControl getLookControl() {
      return this.lookControl;
   }

   @Override
   public void baseTick() {
      super.baseTick();
      ProfilerFiller local1_1_me81a3208df2014f4 = Profiler.get();
      local1_1_me81a3208df2014f4.push("mobBaseTick");
      if (this.isAlive() && this.random.nextInt(1000) < this.ambientSoundTime++) {
         this.resetAmbientSoundTime();
         this.playAmbientSound();
      }

      local1_1_me81a3208df2014f4.pop();
   }

   @Override
   protected void playHurtSound(DamageSource arg0_mc0764f053175d029) {
      this.resetAmbientSoundTime();
      super.playHurtSound(arg0_mc0764f053175d029);
   }

   public static boolean checkMobSpawnRules(
      EntityType<? extends Mob> arg0_m4a3da799721893a1,
      LevelAccessor arg1_m4a3da799721893a1,
      EntitySpawnReason arg2_m4a3da799721893a1,
      BlockPos arg3_m4a3da799721893a1,
      RandomSource arg4_m4a3da799721893a1
   ) {
      BlockPos local5_1_m4a3da799721893a1 = arg3_m4a3da799721893a1.below();
      return EntitySpawnReason.isSpawner(arg2_m4a3da799721893a1)
         || arg1_m4a3da799721893a1.getBlockState(local5_1_m4a3da799721893a1)
            .isValidSpawn(arg1_m4a3da799721893a1, local5_1_m4a3da799721893a1, arg0_m4a3da799721893a1);
   }

   @Override
   public void leashTooFarBehaviour() {
      Leashable.super.leashTooFarBehaviour();
      this.goalSelector.disableControlFlag(Goal.Flag.MOVE);
   }

   protected void onOffspringSpawnedFromEgg(Player arg0_m1f735434ded5d47a, Mob arg1_m1f735434ded5d47a) {
   }

   @Override
   public HumanoidArm getMainArm() {
      return this.isLeftHanded() ? HumanoidArm.LEFT : HumanoidArm.RIGHT;
   }

   public int getMaxHeadYRot() {
      return 75;
   }

   public boolean isWithinMeleeAttackRange(LivingEntity arg0_ma0d0edf86c9e910e) {
      return this.getAttackBoundingBox().intersects(arg0_ma0d0edf86c9e910e.getHitbox());
   }

   public boolean removeWhenFarAway(double arg0_m67adc9f145ba1d28) {
      return true;
   }

   public void removeAllGoals(Predicate<Goal> arg0_m5c528596b2cd72aa) {
      this.goalSelector.removeAllGoals(arg0_m5c528596b2cd72aa);
   }

   @Override
   protected final void serverAiStep() {
      this.noActionTime++;
      ProfilerFiller local1_1_m5890d6465e97f958 = Profiler.get();
      local1_1_m5890d6465e97f958.push("sensing");
      this.sensing.tick();
      local1_1_m5890d6465e97f958.pop();
      int local2_2_m5890d6465e97f958 = this.tickCount + this.getId();
      if (local2_2_m5890d6465e97f958 % 2 != 0 && this.tickCount > 1) {
         local1_1_m5890d6465e97f958.push("targetSelector");
         this.targetSelector.tickRunningGoals(false);
         local1_1_m5890d6465e97f958.pop();
         local1_1_m5890d6465e97f958.push("goalSelector");
         this.goalSelector.tickRunningGoals(false);
         local1_1_m5890d6465e97f958.pop();
      } else {
         local1_1_m5890d6465e97f958.push("targetSelector");
         this.targetSelector.tick();
         local1_1_m5890d6465e97f958.pop();
         local1_1_m5890d6465e97f958.push("goalSelector");
         this.goalSelector.tick();
         local1_1_m5890d6465e97f958.pop();
      }

      local1_1_m5890d6465e97f958.push("navigation");
      this.navigation.tick();
      local1_1_m5890d6465e97f958.pop();
      local1_1_m5890d6465e97f958.push("mob tick");
      this.customServerAiStep((ServerLevel)this.level());
      local1_1_m5890d6465e97f958.pop();
      local1_1_m5890d6465e97f958.push("controls");
      local1_1_m5890d6465e97f958.push("move");
      this.moveControl.tick();
      local1_1_m5890d6465e97f958.popPush("look");
      this.lookControl.tick();
      local1_1_m5890d6465e97f958.popPush("jump");
      this.jumpControl.tick();
      local1_1_m5890d6465e97f958.pop();
      local1_1_m5890d6465e97f958.pop();
      this.sendDebugPackets();
   }

   public boolean hasRestriction() {
      return this.restrictRadius != -1.0F;
   }

   public void setTarget(@Nullable LivingEntity arg0_mb4db49b81efe6336) {
      this.target = arg0_mb4db49b81efe6336;
   }

   public boolean isPersistenceRequired() {
      return this.persistenceRequired;
   }

   protected boolean shouldDespawnInPeaceful() {
      return false;
   }

   public void clearRestriction() {
      this.restrictRadius = -1.0F;
   }

   @Override
   public void setLeashData(@Nullable Leashable.LeashData arg0_m22cf93e9a9a8c992) {
      this.leashData = arg0_m22cf93e9a9a8c992;
   }

   public void setCanPickUpLoot(boolean arg0_m4916009660e6d7e5) {
      this.canPickUpLoot = arg0_m4916009660e6d7e5;
   }

   public boolean checkSpawnRules(LevelAccessor arg0_ma477fb314edad7a5, EntitySpawnReason arg1_ma477fb314edad7a5) {
      return true;
   }

   @Nullable
   public TagKey<Item> getPreferredWeaponType() {
      return null;
   }

   public void lookAt(Entity arg0_m8f2a7b08acbf1809, float arg1_m8f2a7b08acbf1809, float arg2_m8f2a7b08acbf1809) {
      double local4_1_m8f2a7b08acbf1809 = arg0_m8f2a7b08acbf1809.getX() - this.getX();
      double local6_2_m8f2a7b08acbf1809 = arg0_m8f2a7b08acbf1809.getZ() - this.getZ();
      double local8_4_m8f2a7b08acbf1809;
      if (arg0_m8f2a7b08acbf1809 instanceof LivingEntity local10_3_m8f2a7b08acbf1809) {
         local8_4_m8f2a7b08acbf1809 = local10_3_m8f2a7b08acbf1809.getEyeY() - this.getEyeY();
      } else {
         local8_4_m8f2a7b08acbf1809 = (arg0_m8f2a7b08acbf1809.getBoundingBox().minY + arg0_m8f2a7b08acbf1809.getBoundingBox().maxY) / 2.0 - this.getEyeY();
      }

      double local10_7_m8f2a7b08acbf1809 = Math.sqrt(
         local4_1_m8f2a7b08acbf1809 * local4_1_m8f2a7b08acbf1809 + local6_2_m8f2a7b08acbf1809 * local6_2_m8f2a7b08acbf1809
      );
      float local12_8_m8f2a7b08acbf1809 = (float)(Mth.atan2(local6_2_m8f2a7b08acbf1809, local4_1_m8f2a7b08acbf1809) * 180.0 / (float) Math.PI) - 90.0F;
      float local13_9_m8f2a7b08acbf1809 = (float)(-(Mth.atan2(local8_4_m8f2a7b08acbf1809, local10_7_m8f2a7b08acbf1809) * 180.0 / (float) Math.PI));
      this.setXRot(this.rotlerp(this.getXRot(), local13_9_m8f2a7b08acbf1809, arg2_m8f2a7b08acbf1809));
      this.setYRot(this.rotlerp(this.getYRot(), local12_8_m8f2a7b08acbf1809, arg1_m8f2a7b08acbf1809));
   }

   @Nullable
   public static Item getEquipmentForSlot(EquipmentSlot arg0_m78abfe0ef2db993f, int arg1_m78abfe0ef2db993f) {
      switch (arg0_m78abfe0ef2db993f) {
         case HEAD:
            if (arg1_m78abfe0ef2db993f == 0) {
               return Items.LEATHER_HELMET;
            } else if (arg1_m78abfe0ef2db993f == 1) {
               return Items.GOLDEN_HELMET;
            } else if (arg1_m78abfe0ef2db993f == 2) {
               return Items.CHAINMAIL_HELMET;
            } else if (arg1_m78abfe0ef2db993f == 3) {
               return Items.IRON_HELMET;
            } else if (arg1_m78abfe0ef2db993f == 4) {
               return Items.DIAMOND_HELMET;
            }
         case CHEST:
            if (arg1_m78abfe0ef2db993f == 0) {
               return Items.LEATHER_CHESTPLATE;
            } else if (arg1_m78abfe0ef2db993f == 1) {
               return Items.GOLDEN_CHESTPLATE;
            } else if (arg1_m78abfe0ef2db993f == 2) {
               return Items.CHAINMAIL_CHESTPLATE;
            } else if (arg1_m78abfe0ef2db993f == 3) {
               return Items.IRON_CHESTPLATE;
            } else if (arg1_m78abfe0ef2db993f == 4) {
               return Items.DIAMOND_CHESTPLATE;
            }
         case LEGS:
            if (arg1_m78abfe0ef2db993f == 0) {
               return Items.LEATHER_LEGGINGS;
            } else if (arg1_m78abfe0ef2db993f == 1) {
               return Items.GOLDEN_LEGGINGS;
            } else if (arg1_m78abfe0ef2db993f == 2) {
               return Items.CHAINMAIL_LEGGINGS;
            } else if (arg1_m78abfe0ef2db993f == 3) {
               return Items.IRON_LEGGINGS;
            } else if (arg1_m78abfe0ef2db993f == 4) {
               return Items.DIAMOND_LEGGINGS;
            }
         case FEET:
            if (arg1_m78abfe0ef2db993f == 0) {
               return Items.LEATHER_BOOTS;
            } else if (arg1_m78abfe0ef2db993f == 1) {
               return Items.GOLDEN_BOOTS;
            } else if (arg1_m78abfe0ef2db993f == 2) {
               return Items.CHAINMAIL_BOOTS;
            } else if (arg1_m78abfe0ef2db993f == 3) {
               return Items.IRON_BOOTS;
            } else if (arg1_m78abfe0ef2db993f == 4) {
               return Items.DIAMOND_BOOTS;
            }
         default:
            return null;
      }
   }

   @Override
   protected void onAttributeUpdated(Holder<Attribute> arg0_meec2c9dd4ef9553c) {
      super.onAttributeUpdated(arg0_meec2c9dd4ef9553c);
      if (arg0_meec2c9dd4ef9553c.is(Attributes.FOLLOW_RANGE) || arg0_meec2c9dd4ef9553c.is(Attributes.TEMPT_RANGE)) {
         this.getNavigation().updatePathfinderMaxVisitedNodes();
      }
   }

   public int getMaxHeadXRot() {
      return 40;
   }

   public void setBaby(boolean arg0_m89fe6ef1d47291cf) {
   }

   @Override
   protected boolean canDispenserEquipIntoSlot(EquipmentSlot arg0_m119b17518c29176d) {
      return this.canPickUpLoot();
   }

   public Set<EquipmentSlot> dropPreservedEquipment(ServerLevel arg0_m0ff3b0d047d6229c, Predicate<ItemStack> arg1_m0ff3b0d047d6229c) {
      Set<EquipmentSlot> local3_1_m0ff3b0d047d6229c = new HashSet<>();

      for (EquipmentSlot local5_3_m0ff3b0d047d6229c : EquipmentSlot.VALUES) {
         ItemStack local6_4_m0ff3b0d047d6229c = this.getItemBySlot(local5_3_m0ff3b0d047d6229c);
         if (!local6_4_m0ff3b0d047d6229c.isEmpty()) {
            if (!arg1_m0ff3b0d047d6229c.test(local6_4_m0ff3b0d047d6229c)) {
               local3_1_m0ff3b0d047d6229c.add(local5_3_m0ff3b0d047d6229c);
            } else {
               double local7_6_m0ff3b0d047d6229c = this.getEquipmentDropChance(local5_3_m0ff3b0d047d6229c);
               if (local7_6_m0ff3b0d047d6229c > 1.0) {
                  this.setItemSlot(local5_3_m0ff3b0d047d6229c, ItemStack.EMPTY);
                  this.spawnAtLocation(arg0_m0ff3b0d047d6229c, local6_4_m0ff3b0d047d6229c);
               }
            }
         }
      }

      return local3_1_m0ff3b0d047d6229c;
   }

   public void restrictTo(BlockPos arg0_m3d97d25fbd22cd12, int arg1_m3d97d25fbd22cd12) {
      this.restrictCenter = arg0_m3d97d25fbd22cd12;
      this.restrictRadius = arg1_m3d97d25fbd22cd12;
   }

   protected void pickUpItem(ServerLevel arg0_mb5dbba5706baaa5e, ItemEntity arg1_mb5dbba5706baaa5e) {
      ItemStack local3_1_mb5dbba5706baaa5e = arg1_mb5dbba5706baaa5e.getItem();
      ItemStack local4_2_mb5dbba5706baaa5e = this.equipItemIfPossible(arg0_mb5dbba5706baaa5e, local3_1_mb5dbba5706baaa5e.copy());
      if (!local4_2_mb5dbba5706baaa5e.isEmpty()) {
         this.onItemPickup(arg1_mb5dbba5706baaa5e);
         this.take(arg1_mb5dbba5706baaa5e, local4_2_mb5dbba5706baaa5e.getCount());
         local3_1_mb5dbba5706baaa5e.shrink(local4_2_mb5dbba5706baaa5e.getCount());
         if (local3_1_mb5dbba5706baaa5e.isEmpty()) {
            arg1_mb5dbba5706baaa5e.discard();
         }
      }
   }

   public boolean isWithinRestriction() {
      return this.isWithinRestriction(this.blockPosition());
   }

   @Override
   protected float tickHeadTurn(float arg0_m68875d9300c754a6, float arg1_m68875d9300c754a6) {
      this.bodyRotationControl.clientTick();
      return arg1_m68875d9300c754a6;
   }

   @Nullable
   public <T extends Mob> T convertTo(
      EntityType<T> arg0_md7f4f9a09c5ab60d, ConversionParams arg1_md7f4f9a09c5ab60d, ConversionParams.AfterConversion<T> arg2_md7f4f9a09c5ab60d
   ) {
      return this.convertTo(arg0_md7f4f9a09c5ab60d, arg1_md7f4f9a09c5ab60d, EntitySpawnReason.CONVERSION, arg2_md7f4f9a09c5ab60d);
   }

   public boolean isAggressive() {
      return (this.entityData.get(DATA_MOB_FLAGS_ID) & 4) != 0;
   }

   protected void enchantSpawnedWeapon(
      ServerLevelAccessor arg0_mb5a02a676276fe2b, RandomSource arg1_mb5a02a676276fe2b, DifficultyInstance arg2_mb5a02a676276fe2b
   ) {
      this.enchantSpawnedEquipment(arg0_mb5a02a676276fe2b, EquipmentSlot.MAINHAND, arg1_mb5a02a676276fe2b, 0.25F, arg2_mb5a02a676276fe2b);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m685b4d89586fd19c) {
      super.readAdditionalSaveData(arg0_m685b4d89586fd19c);
      this.setCanPickUpLoot(arg0_m685b4d89586fd19c.getBoolean("CanPickUpLoot"));
      this.persistenceRequired = arg0_m685b4d89586fd19c.getBoolean("PersistenceRequired");
      if (arg0_m685b4d89586fd19c.contains("ArmorItems", 9)) {
         ListTag local2_1_m685b4d89586fd19c = arg0_m685b4d89586fd19c.getList("ArmorItems", 10);

         for (int local3_2_m685b4d89586fd19c = 0; local3_2_m685b4d89586fd19c < this.armorItems.size(); local3_2_m685b4d89586fd19c++) {
            CompoundTag local4_3_m685b4d89586fd19c = local2_1_m685b4d89586fd19c.getCompound(local3_2_m685b4d89586fd19c);
            this.armorItems.set(local3_2_m685b4d89586fd19c, ItemStack.parseOptional(this.registryAccess(), local4_3_m685b4d89586fd19c));
         }
      } else {
         this.armorItems.replaceAll(arg0_m14032a137e0e53e9 -> ItemStack.EMPTY);
      }

      if (arg0_m685b4d89586fd19c.contains("ArmorDropChances", 9)) {
         ListTag local2_8_m685b4d89586fd19c = arg0_m685b4d89586fd19c.getList("ArmorDropChances", 5);

         for (int local3_9_m685b4d89586fd19c = 0; local3_9_m685b4d89586fd19c < local2_8_m685b4d89586fd19c.size(); local3_9_m685b4d89586fd19c++) {
            this.armorDropChances[local3_9_m685b4d89586fd19c] = local2_8_m685b4d89586fd19c.getFloat(local3_9_m685b4d89586fd19c);
         }
      } else {
         Arrays.fill(this.armorDropChances, 0.0F);
      }

      if (arg0_m685b4d89586fd19c.contains("HandItems", 9)) {
         ListTag local2_13_m685b4d89586fd19c = arg0_m685b4d89586fd19c.getList("HandItems", 10);

         for (int local3_14_m685b4d89586fd19c = 0; local3_14_m685b4d89586fd19c < this.handItems.size(); local3_14_m685b4d89586fd19c++) {
            CompoundTag local4_15_m685b4d89586fd19c = local2_13_m685b4d89586fd19c.getCompound(local3_14_m685b4d89586fd19c);
            this.handItems.set(local3_14_m685b4d89586fd19c, ItemStack.parseOptional(this.registryAccess(), local4_15_m685b4d89586fd19c));
         }
      } else {
         this.handItems.replaceAll(arg0_m21f208320ea79bb1 -> ItemStack.EMPTY);
      }

      if (arg0_m685b4d89586fd19c.contains("HandDropChances", 9)) {
         ListTag local2_20_m685b4d89586fd19c = arg0_m685b4d89586fd19c.getList("HandDropChances", 5);

         for (int local3_21_m685b4d89586fd19c = 0; local3_21_m685b4d89586fd19c < local2_20_m685b4d89586fd19c.size(); local3_21_m685b4d89586fd19c++) {
            this.handDropChances[local3_21_m685b4d89586fd19c] = local2_20_m685b4d89586fd19c.getFloat(local3_21_m685b4d89586fd19c);
         }
      } else {
         Arrays.fill(this.handDropChances, 0.0F);
      }

      if (arg0_m685b4d89586fd19c.contains("body_armor_item", 10)) {
         this.bodyArmorItem = ItemStack.parse(this.registryAccess(), arg0_m685b4d89586fd19c.getCompound("body_armor_item")).orElse(ItemStack.EMPTY);
         this.bodyArmorDropChance = arg0_m685b4d89586fd19c.getFloat("body_armor_drop_chance");
      } else {
         this.bodyArmorItem = ItemStack.EMPTY;
      }

      this.readLeashData(arg0_m685b4d89586fd19c);
      this.setLeftHanded(arg0_m685b4d89586fd19c.getBoolean("LeftHanded"));
      if (arg0_m685b4d89586fd19c.contains("DeathLootTable", 8)) {
         this.lootTable = Optional.of(ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.parse(arg0_m685b4d89586fd19c.getString("DeathLootTable"))));
      } else {
         this.lootTable = Optional.empty();
      }

      this.lootTableSeed = arg0_m685b4d89586fd19c.getLong("DeathLootTableSeed");
      this.setNoAi(arg0_m685b4d89586fd19c.getBoolean("NoAI"));
   }

   @Override
   public boolean doHurtTarget(ServerLevel arg0_m8842a01e9708bc91, Entity arg1_m8842a01e9708bc91) {
      float local3_1_m8842a01e9708bc91 = (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE);
      ItemStack local4_2_m8842a01e9708bc91 = this.getWeaponItem();
      DamageSource local5_3_m8842a01e9708bc91 = Optional.ofNullable(local4_2_m8842a01e9708bc91.getItem().getDamageSource(this))
         .orElse(this.damageSources().mobAttack(this));
      local3_1_m8842a01e9708bc91 = EnchantmentHelper.modifyDamage(
         arg0_m8842a01e9708bc91, local4_2_m8842a01e9708bc91, arg1_m8842a01e9708bc91, local5_3_m8842a01e9708bc91, local3_1_m8842a01e9708bc91
      );
      local3_1_m8842a01e9708bc91 += local4_2_m8842a01e9708bc91.getItem()
         .getAttackDamageBonus(arg1_m8842a01e9708bc91, local3_1_m8842a01e9708bc91, local5_3_m8842a01e9708bc91);
      boolean local6_4_m8842a01e9708bc91 = arg1_m8842a01e9708bc91.hurtServer(arg0_m8842a01e9708bc91, local5_3_m8842a01e9708bc91, local3_1_m8842a01e9708bc91);
      if (local6_4_m8842a01e9708bc91) {
         float local7_5_m8842a01e9708bc91 = this.getKnockback(arg1_m8842a01e9708bc91, local5_3_m8842a01e9708bc91);
         if (local7_5_m8842a01e9708bc91 > 0.0F && arg1_m8842a01e9708bc91 instanceof LivingEntity local8_6_m8842a01e9708bc91) {
            local8_6_m8842a01e9708bc91.knockback(
               local7_5_m8842a01e9708bc91 * 0.5F, Mth.sin(this.getYRot() * (float) (Math.PI / 180.0)), -Mth.cos(this.getYRot() * (float) (Math.PI / 180.0))
            );
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.6, 1.0, 0.6));
         }

         if (arg1_m8842a01e9708bc91 instanceof LivingEntity local8_8_m8842a01e9708bc91) {
            local4_2_m8842a01e9708bc91.hurtEnemy(local8_8_m8842a01e9708bc91, this);
         }

         EnchantmentHelper.doPostAttackEffects(arg0_m8842a01e9708bc91, arg1_m8842a01e9708bc91, local5_3_m8842a01e9708bc91);
         this.setLastHurtMob(arg1_m8842a01e9708bc91);
         this.playAttackSound();
      }

      return local6_4_m8842a01e9708bc91;
   }

   private void resetAmbientSoundTime() {
      this.ambientSoundTime = -this.getAmbientSoundInterval();
   }

   private boolean compareArmor(ItemStack arg0_mc2dcf01dd94271ad, ItemStack arg1_mc2dcf01dd94271ad, EquipmentSlot arg2_mc2dcf01dd94271ad) {
      if (EnchantmentHelper.has(arg1_mc2dcf01dd94271ad, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE)) {
         return false;
      } else {
         double local4_2_mc2dcf01dd94271ad = this.getApproximateAttributeWith(arg0_mc2dcf01dd94271ad, Attributes.ARMOR, arg2_mc2dcf01dd94271ad);
         double local6_3_mc2dcf01dd94271ad = this.getApproximateAttributeWith(arg1_mc2dcf01dd94271ad, Attributes.ARMOR, arg2_mc2dcf01dd94271ad);
         double local8_4_mc2dcf01dd94271ad = this.getApproximateAttributeWith(arg0_mc2dcf01dd94271ad, Attributes.ARMOR_TOUGHNESS, arg2_mc2dcf01dd94271ad);
         double local10_5_mc2dcf01dd94271ad = this.getApproximateAttributeWith(arg1_mc2dcf01dd94271ad, Attributes.ARMOR_TOUGHNESS, arg2_mc2dcf01dd94271ad);
         if (local4_2_mc2dcf01dd94271ad != local6_3_mc2dcf01dd94271ad) {
            return local4_2_mc2dcf01dd94271ad > local6_3_mc2dcf01dd94271ad;
         } else {
            return local8_4_mc2dcf01dd94271ad != local10_5_mc2dcf01dd94271ad
               ? local8_4_mc2dcf01dd94271ad > local10_5_mc2dcf01dd94271ad
               : this.canReplaceEqualItem(arg0_mc2dcf01dd94271ad, arg1_mc2dcf01dd94271ad);
         }
      }
   }

   @VisibleForTesting
   public float[] getHandDropChances() {
      return this.handDropChances;
   }

   public int getHeadRotSpeed() {
      return 10;
   }

   public boolean isNoAi() {
      return (this.entityData.get(DATA_MOB_FLAGS_ID) & 1) != 0;
   }

   public void playAmbientSound() {
      this.makeSound(this.getAmbientSound());
   }

   public void setAggressive(boolean arg0_m60b176cda2f21504) {
      byte local2_1_m60b176cda2f21504 = this.entityData.get(DATA_MOB_FLAGS_ID);
      this.entityData.set(DATA_MOB_FLAGS_ID, arg0_m60b176cda2f21504 ? (byte)(local2_1_m60b176cda2f21504 | 4) : (byte)(local2_1_m60b176cda2f21504 & -5));
   }

   public float getPathfindingMalus(PathType arg0_m250f208d1263619e) {
      Mob local2_2_m250f208d1263619e;
      if (this.getControlledVehicle() instanceof Mob local3_1_m250f208d1263619e && local3_1_m250f208d1263619e.shouldPassengersInheritMalus()) {
         local2_2_m250f208d1263619e = local3_1_m250f208d1263619e;
      } else {
         local2_2_m250f208d1263619e = this;
      }

      Float local3_5_m250f208d1263619e = local2_2_m250f208d1263619e.pathfindingMalus.get(arg0_m250f208d1263619e);
      return local3_5_m250f208d1263619e == null ? arg0_m250f208d1263619e.getMalus() : local3_5_m250f208d1263619e;
   }

   protected float getEquipmentDropChance(EquipmentSlot arg0_m57dc099a9bcd5008) {
      return switch (arg0_m57dc099a9bcd5008.getType()) {
         case HAND -> this.handDropChances[arg0_m57dc099a9bcd5008.getIndex()];
         case HUMANOID_ARMOR -> this.armorDropChances[arg0_m57dc099a9bcd5008.getIndex()];
         case ANIMAL_ARMOR -> this.bodyArmorDropChance;
      };
   }

   @Override
   public Iterable<ItemStack> getArmorSlots() {
      return this.armorItems;
   }

   @Override
   protected void dropFromLootTable(ServerLevel arg0_mae8626ed9e6247c6, DamageSource arg1_mae8626ed9e6247c6, boolean arg2_mae8626ed9e6247c6) {
      super.dropFromLootTable(arg0_mae8626ed9e6247c6, arg1_mae8626ed9e6247c6, arg2_mae8626ed9e6247c6);
      this.lootTable = Optional.empty();
   }

   @Nullable
   @Override
   public ItemStack getPickResult() {
      SpawnEggItem local1_1_mbf19f6f138cd009a = SpawnEggItem.byId(this.getType());
      return local1_1_mbf19f6f138cd009a == null ? null : new ItemStack(local1_1_mbf19f6f138cd009a);
   }

   public void equip(ResourceKey<LootTable> arg0_mc9d524928171a4f7, Map<EquipmentSlot, Float> arg1_mc9d524928171a4f7) {
      if (this.level() instanceof ServerLevel local3_1_mc9d524928171a4f7) {
         this.equip(arg0_mc9d524928171a4f7, this.createEquipmentParams(local3_1_mc9d524928171a4f7), arg1_mc9d524928171a4f7);
      }
   }

   public BlockPos getRestrictCenter() {
      return this.restrictCenter;
   }

   public void ate() {
      this.gameEvent(GameEvent.EAT);
   }

   @Override
   public void tick() {
      super.tick();
      if (!this.level().isClientSide && this.tickCount % 5 == 0) {
         this.updateControlFlags();
      }
   }

   public void setPersistenceRequired() {
      this.persistenceRequired = true;
   }

   @Override
   public void setSpeed(float arg0_mcb0bb091e39f9490) {
      super.setSpeed(arg0_mcb0bb091e39f9490);
      this.setZza(arg0_mcb0bb091e39f9490);
   }

   @Override
   public final InteractionResult interact(Player arg0_m15549a24881dd685, InteractionHand arg1_m15549a24881dd685) {
      if (!this.isAlive()) {
         return InteractionResult.PASS;
      } else {
         InteractionResult local3_2_m15549a24881dd685 = this.checkAndHandleImportantInteractions(arg0_m15549a24881dd685, arg1_m15549a24881dd685);
         if (local3_2_m15549a24881dd685.consumesAction()) {
            this.gameEvent(GameEvent.ENTITY_INTERACT, arg0_m15549a24881dd685);
            return local3_2_m15549a24881dd685;
         } else {
            InteractionResult local4_4_m15549a24881dd685 = super.interact(arg0_m15549a24881dd685, arg1_m15549a24881dd685);
            if (local4_4_m15549a24881dd685 != InteractionResult.PASS) {
               return local4_4_m15549a24881dd685;
            } else {
               local3_2_m15549a24881dd685 = this.mobInteract(arg0_m15549a24881dd685, arg1_m15549a24881dd685);
               if (local3_2_m15549a24881dd685.consumesAction()) {
                  this.gameEvent(GameEvent.ENTITY_INTERACT, arg0_m15549a24881dd685);
                  return local3_2_m15549a24881dd685;
               } else {
                  return InteractionResult.PASS;
               }
            }
         }
      }
   }

   protected void enchantSpawnedArmor(
      ServerLevelAccessor arg0_mfb518d53ee7749fa,
      RandomSource arg1_mfb518d53ee7749fa,
      EquipmentSlot arg2_mfb518d53ee7749fa,
      DifficultyInstance arg3_mfb518d53ee7749fa
   ) {
      this.enchantSpawnedEquipment(arg0_mfb518d53ee7749fa, arg2_mfb518d53ee7749fa, arg1_mfb518d53ee7749fa, 0.5F, arg3_mfb518d53ee7749fa);
   }

   protected void setItemSlotAndDropWhenKilled(EquipmentSlot arg0_m9b838e0f151f662b, ItemStack arg1_m9b838e0f151f662b) {
      this.setItemSlot(arg0_m9b838e0f151f662b, arg1_m9b838e0f151f662b);
      this.setGuaranteedDrop(arg0_m9b838e0f151f662b);
      this.persistenceRequired = true;
   }

   @Nullable
   protected SoundEvent getAmbientSound() {
      return null;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_me7daaabb7fc64f13) {
      super.defineSynchedData(arg0_me7daaabb7fc64f13);
      arg0_me7daaabb7fc64f13.define(DATA_MOB_FLAGS_ID, (byte)0);
   }

   public void setBodyArmorItem(ItemStack arg0_mafb10c7b62975ce1) {
      this.setItemSlotAndDropWhenKilled(EquipmentSlot.BODY, arg0_mafb10c7b62975ce1);
   }

   @Override
   public boolean canUseSlot(EquipmentSlot arg0_m29e630f11a842ed7) {
      return arg0_m29e630f11a842ed7 != EquipmentSlot.BODY;
   }

   protected BodyRotationControl createBodyControl() {
      return new BodyRotationControl(this);
   }

   protected Vec3i getPickupReach() {
      return ITEM_PICKUP_REACH;
   }

   public boolean wantsToPickUp(ServerLevel arg0_mfa1e4e4d4483c2b9, ItemStack arg1_mfa1e4e4d4483c2b9) {
      return this.canHoldItem(arg1_mfa1e4e4d4483c2b9);
   }

   public boolean isWearingBodyArmor() {
      return !this.getItemBySlot(EquipmentSlot.BODY).isEmpty();
   }

   protected void clampHeadRotationToBody() {
      float local1_1_m4dc22a83f12cbc79 = this.getMaxHeadYRot();
      float local2_2_m4dc22a83f12cbc79 = this.getYHeadRot();
      float local3_3_m4dc22a83f12cbc79 = Mth.wrapDegrees(this.yBodyRot - local2_2_m4dc22a83f12cbc79);
      float local4_4_m4dc22a83f12cbc79 = Mth.clamp(
         Mth.wrapDegrees(this.yBodyRot - local2_2_m4dc22a83f12cbc79), -local1_1_m4dc22a83f12cbc79, local1_1_m4dc22a83f12cbc79
      );
      float local5_5_m4dc22a83f12cbc79 = local2_2_m4dc22a83f12cbc79 + local3_3_m4dc22a83f12cbc79 - local4_4_m4dc22a83f12cbc79;
      this.setYHeadRot(local5_5_m4dc22a83f12cbc79);
   }

   private float rotlerp(float arg0_m55be697b9fcb9b67, float arg1_m55be697b9fcb9b67, float arg2_m55be697b9fcb9b67) {
      float local4_1_m55be697b9fcb9b67 = Mth.wrapDegrees(arg1_m55be697b9fcb9b67 - arg0_m55be697b9fcb9b67);
      if (local4_1_m55be697b9fcb9b67 > arg2_m55be697b9fcb9b67) {
         local4_1_m55be697b9fcb9b67 = arg2_m55be697b9fcb9b67;
      }

      if (local4_1_m55be697b9fcb9b67 < -arg2_m55be697b9fcb9b67) {
         local4_1_m55be697b9fcb9b67 = -arg2_m55be697b9fcb9b67;
      }

      return arg0_m55be697b9fcb9b67 + local4_1_m55be697b9fcb9b67;
   }

   public boolean requiresCustomPersistence() {
      return this.isPassenger();
   }

   public void spawnAnim() {
      if (this.level().isClientSide) {
         this.makePoofParticles();
      } else {
         this.level().broadcastEntityEvent(this, (byte)20);
      }
   }

   public void setXxa(float arg0_mf99a2467b559c443) {
      this.xxa = arg0_mf99a2467b559c443;
   }

   public void setPathfindingMalus(PathType arg0_m58e7f6801f8f4cb5, float arg1_m58e7f6801f8f4cb5) {
      this.pathfindingMalus.put(arg0_m58e7f6801f8f4cb5, arg1_m58e7f6801f8f4cb5);
   }

   public void onPathfindingStart() {
   }

   public boolean checkSpawnObstruction(LevelReader arg0_m6e1021c0da0e9cb6) {
      return !arg0_m6e1021c0da0e9cb6.containsAnyLiquid(this.getBoundingBox()) && arg0_m6e1021c0da0e9cb6.isUnobstructed(this);
   }

   @Nullable
   @Override
   public LivingEntity getControllingPassenger() {
      Entity local1_1_ma82160f59ba6bbb2 = this.getFirstPassenger();
      return !this.isNoAi() && local1_1_ma82160f59ba6bbb2 instanceof Mob local2_2_ma82160f59ba6bbb2 && local1_1_ma82160f59ba6bbb2.canControlVehicle()
         ? local2_2_ma82160f59ba6bbb2
         : null;
   }

   @Override
   public ItemStack getItemBySlot(EquipmentSlot arg0_mbed0683ae2164572) {
      return switch (arg0_mbed0683ae2164572.getType()) {
         case HAND -> (ItemStack)this.handItems.get(arg0_mbed0683ae2164572.getIndex());
         case HUMANOID_ARMOR -> (ItemStack)this.armorItems.get(arg0_mbed0683ae2164572.getIndex());
         case ANIMAL_ARMOR -> this.bodyArmorItem;
      };
   }

   @Override
   public void handleEntityEvent(byte arg0_mce23f5fed408c0c5) {
      if (arg0_mce23f5fed408c0c5 == 20) {
         this.spawnAnim();
      } else {
         super.handleEntityEvent(arg0_mce23f5fed408c0c5);
      }
   }

   @Override
   public long getLootTableSeed() {
      return this.lootTableSeed;
   }

   @Override
   public void checkDespawn() {
      if (this.level().getDifficulty() == Difficulty.PEACEFUL && this.shouldDespawnInPeaceful()) {
         this.discard();
      } else if (!this.isPersistenceRequired() && !this.requiresCustomPersistence()) {
         Entity local1_2_m1a2cd389a9a19dda = this.level().getNearestPlayer(this, -1.0);
         if (local1_2_m1a2cd389a9a19dda != null) {
            double local2_3_m1a2cd389a9a19dda = local1_2_m1a2cd389a9a19dda.distanceToSqr(this);
            int local4_4_m1a2cd389a9a19dda = this.getType().getCategory().getDespawnDistance();
            int local5_5_m1a2cd389a9a19dda = local4_4_m1a2cd389a9a19dda * local4_4_m1a2cd389a9a19dda;
            if (local2_3_m1a2cd389a9a19dda > local5_5_m1a2cd389a9a19dda && this.removeWhenFarAway(local2_3_m1a2cd389a9a19dda)) {
               this.discard();
            }

            int local6_7_m1a2cd389a9a19dda = this.getType().getCategory().getNoDespawnDistance();
            int local7_8_m1a2cd389a9a19dda = local6_7_m1a2cd389a9a19dda * local6_7_m1a2cd389a9a19dda;
            if (this.noActionTime > 600
               && this.random.nextInt(800) == 0
               && local2_3_m1a2cd389a9a19dda > local7_8_m1a2cd389a9a19dda
               && this.removeWhenFarAway(local2_3_m1a2cd389a9a19dda)) {
               this.discard();
            } else if (local2_3_m1a2cd389a9a19dda < local7_8_m1a2cd389a9a19dda) {
               this.noActionTime = 0;
            }
         }
      } else {
         this.noActionTime = 0;
      }
   }

   @Override
   public boolean canAttackType(EntityType<?> arg0_mb5baab23e6f53beb) {
      return arg0_mb5baab23e6f53beb != EntityType.GHAST;
   }

   @Override
   public boolean isEffectiveAi() {
      return super.isEffectiveAi() && !this.isNoAi();
   }

   private void enchantSpawnedEquipment(
      ServerLevelAccessor arg0_m3f3fc72dc15c5274,
      EquipmentSlot arg1_m3f3fc72dc15c5274,
      RandomSource arg2_m3f3fc72dc15c5274,
      float arg3_m3f3fc72dc15c5274,
      DifficultyInstance arg4_m3f3fc72dc15c5274
   ) {
      ItemStack local6_1_m3f3fc72dc15c5274 = this.getItemBySlot(arg1_m3f3fc72dc15c5274);
      if (!local6_1_m3f3fc72dc15c5274.isEmpty() && arg2_m3f3fc72dc15c5274.nextFloat() < arg3_m3f3fc72dc15c5274 * arg4_m3f3fc72dc15c5274.getSpecialMultiplier()) {
         EnchantmentHelper.enchantItemFromProvider(
            local6_1_m3f3fc72dc15c5274,
            arg0_m3f3fc72dc15c5274.registryAccess(),
            VanillaEnchantmentProviders.MOB_SPAWN_EQUIPMENT,
            arg4_m3f3fc72dc15c5274,
            arg2_m3f3fc72dc15c5274
         );
         this.setItemSlot(arg1_m3f3fc72dc15c5274, local6_1_m3f3fc72dc15c5274);
      }
   }

   @VisibleForTesting
   public float[] getArmorDropChances() {
      return this.armorDropChances;
   }

   public void setNoAi(boolean arg0_m60ec9a2673f58564) {
      byte local2_1_m60ec9a2673f58564 = this.entityData.get(DATA_MOB_FLAGS_ID);
      this.entityData.set(DATA_MOB_FLAGS_ID, arg0_m60ec9a2673f58564 ? (byte)(local2_1_m60ec9a2673f58564 | 1) : (byte)(local2_1_m60ec9a2673f58564 & -2));
   }

   public JumpControl getJumpControl() {
      return this.jumpControl;
   }

   @Nullable
   public <T extends Mob> T convertTo(
      EntityType<T> arg0_mf5265cd43d882e6f,
      ConversionParams arg1_mf5265cd43d882e6f,
      EntitySpawnReason arg2_mf5265cd43d882e6f,
      ConversionParams.AfterConversion<T> arg3_mf5265cd43d882e6f
   ) {
      if (this.isRemoved()) {
         return null;
      }

      T local5_2_mf5265cd43d882e6f = (T)arg0_mf5265cd43d882e6f.create(this.level(), arg2_mf5265cd43d882e6f);
      if (local5_2_mf5265cd43d882e6f == null) {
         return null;
      }

      arg1_mf5265cd43d882e6f.type().convert(this, local5_2_mf5265cd43d882e6f, arg1_mf5265cd43d882e6f);
      arg3_mf5265cd43d882e6f.finalizeConversion(local5_2_mf5265cd43d882e6f);
      if (this.level() instanceof ServerLevel local6_4_mf5265cd43d882e6f) {
         local6_4_mf5265cd43d882e6f.addFreshEntity(local5_2_mf5265cd43d882e6f);
      }

      if (arg1_mf5265cd43d882e6f.type().shouldDiscardAfterConversion()) {
         this.discard();
      }

      return local5_2_mf5265cd43d882e6f;
   }

   private LootParams createEquipmentParams(ServerLevel arg0_ma5dd8068dd915e72) {
      return new LootParams.Builder(arg0_ma5dd8068dd915e72)
         .withParameter(LootContextParams.ORIGIN, this.position())
         .withParameter(LootContextParams.THIS_ENTITY, this)
         .create(LootContextParamSets.EQUIPMENT);
   }

   public void setYya(float arg0_mceffabb99ea1e603) {
      this.yya = arg0_mceffabb99ea1e603;
   }

   protected void customServerAiStep(ServerLevel arg0_mf0ee017e51a8f6f3) {
   }

   public ItemStack getBodyArmorItem() {
      return this.bodyArmorItem;
   }

   public int getAmbientSoundInterval() {
      return 80;
   }

   @Override
   public int getMaxFallDistance() {
      if (this.getTarget() == null) {
         return this.getComfortableFallDistance(0.0F);
      }

      int local1_2_m9c926d9a7ff00ba9 = (int)(this.getHealth() - this.getMaxHealth() * 0.33F);
      local1_2_m9c926d9a7ff00ba9 -= (3 - this.level().getDifficulty().getId()) * 4;
      if (local1_2_m9c926d9a7ff00ba9 < 0) {
         local1_2_m9c926d9a7ff00ba9 = 0;
      }

      return this.getComfortableFallDistance(local1_2_m9c926d9a7ff00ba9);
   }

   @Override
   public void setItemSlot(EquipmentSlot arg0_maef8f6988eb8d860, ItemStack arg1_maef8f6988eb8d860) {
      this.verifyEquippedItem(arg1_maef8f6988eb8d860);
      switch (arg0_maef8f6988eb8d860.getType()) {
         case HAND:
            this.onEquipItem(arg0_maef8f6988eb8d860, this.handItems.set(arg0_maef8f6988eb8d860.getIndex(), arg1_maef8f6988eb8d860), arg1_maef8f6988eb8d860);
            break;
         case HUMANOID_ARMOR:
            this.onEquipItem(arg0_maef8f6988eb8d860, this.armorItems.set(arg0_maef8f6988eb8d860.getIndex(), arg1_maef8f6988eb8d860), arg1_maef8f6988eb8d860);
            break;
         case ANIMAL_ARMOR:
            ItemStack local3_4_maef8f6988eb8d860 = this.bodyArmorItem;
            this.bodyArmorItem = arg1_maef8f6988eb8d860;
            this.onEquipItem(arg0_maef8f6988eb8d860, local3_4_maef8f6988eb8d860, arg1_maef8f6988eb8d860);
      }
   }

   protected PathNavigation createNavigation(Level arg0_m43aff0ee21aadb5c) {
      return new GroundPathNavigation(this, arg0_m43aff0ee21aadb5c);
   }

   protected boolean shouldPassengersInheritMalus() {
      return false;
   }

   @Override
   protected int getBaseExperienceReward(ServerLevel arg0_m39015e5fc25eb50a) {
      if (this.xpReward > 0) {
         int local2_1_m39015e5fc25eb50a = this.xpReward;

         for (int local3_2_m39015e5fc25eb50a = 0; local3_2_m39015e5fc25eb50a < this.armorItems.size(); local3_2_m39015e5fc25eb50a++) {
            if (!this.armorItems.get(local3_2_m39015e5fc25eb50a).isEmpty() && this.armorDropChances[local3_2_m39015e5fc25eb50a] <= 1.0F) {
               local2_1_m39015e5fc25eb50a += 1 + this.random.nextInt(3);
            }
         }

         for (int local3_5_m39015e5fc25eb50a = 0; local3_5_m39015e5fc25eb50a < this.handItems.size(); local3_5_m39015e5fc25eb50a++) {
            if (!this.handItems.get(local3_5_m39015e5fc25eb50a).isEmpty() && this.handDropChances[local3_5_m39015e5fc25eb50a] <= 1.0F) {
               local2_1_m39015e5fc25eb50a += 1 + this.random.nextInt(3);
            }
         }

         if (!this.bodyArmorItem.isEmpty() && this.bodyArmorDropChance <= 1.0F) {
            local2_1_m39015e5fc25eb50a += 1 + this.random.nextInt(3);
         }

         return local2_1_m39015e5fc25eb50a;
      } else {
         return this.xpReward;
      }
   }

   public boolean isLeftHanded() {
      return (this.entityData.get(DATA_MOB_FLAGS_ID) & 2) != 0;
   }

   public ItemStack equipItemIfPossible(ServerLevel arg0_m3970b64de2ddaa07, ItemStack arg1_m3970b64de2ddaa07) {
      EquipmentSlot local3_1_m3970b64de2ddaa07 = this.getEquipmentSlotForItem(arg1_m3970b64de2ddaa07);
      ItemStack local4_2_m3970b64de2ddaa07 = this.getItemBySlot(local3_1_m3970b64de2ddaa07);
      boolean local5_3_m3970b64de2ddaa07 = this.canReplaceCurrentItem(arg1_m3970b64de2ddaa07, local4_2_m3970b64de2ddaa07, local3_1_m3970b64de2ddaa07);
      if (local3_1_m3970b64de2ddaa07.isArmor() && !local5_3_m3970b64de2ddaa07) {
         local3_1_m3970b64de2ddaa07 = EquipmentSlot.MAINHAND;
         local4_2_m3970b64de2ddaa07 = this.getItemBySlot(local3_1_m3970b64de2ddaa07);
         local5_3_m3970b64de2ddaa07 = local4_2_m3970b64de2ddaa07.isEmpty();
      }

      if (local5_3_m3970b64de2ddaa07 && this.canHoldItem(arg1_m3970b64de2ddaa07)) {
         double local6_5_m3970b64de2ddaa07 = this.getEquipmentDropChance(local3_1_m3970b64de2ddaa07);
         if (!local4_2_m3970b64de2ddaa07.isEmpty() && Math.max(this.random.nextFloat() - 0.1F, 0.0F) < local6_5_m3970b64de2ddaa07) {
            this.spawnAtLocation(arg0_m3970b64de2ddaa07, local4_2_m3970b64de2ddaa07);
         }

         ItemStack local8_7_m3970b64de2ddaa07 = local3_1_m3970b64de2ddaa07.limit(arg1_m3970b64de2ddaa07);
         this.setItemSlotAndDropWhenKilled(local3_1_m3970b64de2ddaa07, local8_7_m3970b64de2ddaa07);
         return local8_7_m3970b64de2ddaa07;
      } else {
         return ItemStack.EMPTY;
      }
   }

   @Override
   public boolean canPickUpLoot() {
      return this.canPickUpLoot;
   }

   @Override
   public boolean canBeLeashed() {
      return !(this instanceof Enemy);
   }

   public MoveControl getMoveControl() {
      return this.getControlledVehicle() instanceof Mob local1_1_m22059cddf8e661a9 ? local1_1_m22059cddf8e661a9.getMoveControl() : this.moveControl;
   }

   public boolean isMaxGroupSizeReached(int arg0_me754a47db9a6667a) {
      return false;
   }

   public void onPathfindingDone() {
   }

   protected boolean isSunBurnTick() {
      if (this.level().isDay() && !this.level().isClientSide) {
         float local1_1_m841ccef752ec3947 = this.getLightLevelDependentMagicValue();
         BlockPos local2_2_m841ccef752ec3947 = BlockPos.containing(this.getX(), this.getEyeY(), this.getZ());
         boolean local3_6_m841ccef752ec3947 = this.isInWaterRainOrBubble() || this.isInPowderSnow || this.wasInPowderSnow;
         if (local1_1_m841ccef752ec3947 > 0.5F
            && this.random.nextFloat() * 30.0F < (local1_1_m841ccef752ec3947 - 0.4F) * 2.0F
            && !local3_6_m841ccef752ec3947
            && this.level().canSeeSky(local2_2_m841ccef752ec3947)) {
            return true;
         }
      }

      return false;
   }

   public Sensing getSensing() {
      return this.sensing;
   }

   public PathNavigation getNavigation() {
      return this.getControlledVehicle() instanceof Mob local1_1_ma59870bdd2fd8429 ? local1_1_ma59870bdd2fd8429.getNavigation() : this.navigation;
   }

   protected void registerGoals() {
   }

   @Nullable
   @Override
   public LivingEntity getTarget() {
      return this.target;
   }

   protected void playAttackSound() {
   }

   @Override
   protected void dropCustomDeathLoot(ServerLevel arg0_m46e06465e38792d3, DamageSource arg1_m46e06465e38792d3, boolean arg2_m46e06465e38792d3) {
      super.dropCustomDeathLoot(arg0_m46e06465e38792d3, arg1_m46e06465e38792d3, arg2_m46e06465e38792d3);

      for (EquipmentSlot local5_2_m46e06465e38792d3 : EquipmentSlot.VALUES) {
         ItemStack local6_3_m46e06465e38792d3 = this.getItemBySlot(local5_2_m46e06465e38792d3);
         float local7_4_m46e06465e38792d3 = this.getEquipmentDropChance(local5_2_m46e06465e38792d3);
         if (local7_4_m46e06465e38792d3 != 0.0F) {
            boolean local8_7_m46e06465e38792d3 = local7_4_m46e06465e38792d3 > 1.0F;
            if (arg1_m46e06465e38792d3.getEntity() instanceof LivingEntity local10_9_m46e06465e38792d3
               && this.level() instanceof ServerLevel local11_10_m46e06465e38792d3) {
               local7_4_m46e06465e38792d3 = EnchantmentHelper.processEquipmentDropChance(
                  local11_10_m46e06465e38792d3, local10_9_m46e06465e38792d3, arg1_m46e06465e38792d3, local7_4_m46e06465e38792d3
               );
            }

            if (!local6_3_m46e06465e38792d3.isEmpty()
               && !EnchantmentHelper.has(local6_3_m46e06465e38792d3, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP)
               && (arg2_m46e06465e38792d3 || local8_7_m46e06465e38792d3)
               && this.random.nextFloat() < local7_4_m46e06465e38792d3) {
               if (!local8_7_m46e06465e38792d3 && local6_3_m46e06465e38792d3.isDamageableItem()) {
                  local6_3_m46e06465e38792d3.setDamageValue(
                     local6_3_m46e06465e38792d3.getMaxDamage()
                        - this.random.nextInt(1 + this.random.nextInt(Math.max(local6_3_m46e06465e38792d3.getMaxDamage() - 3, 1)))
                  );
               }

               this.spawnAtLocation(arg0_m46e06465e38792d3, local6_3_m46e06465e38792d3);
               this.setItemSlot(local5_2_m46e06465e38792d3, ItemStack.EMPTY);
            }
         }
      }
   }

   public void setGuaranteedDrop(EquipmentSlot arg0_m530ef063267bc59c) {
      switch (arg0_m530ef063267bc59c.getType()) {
         case HAND:
            this.handDropChances[arg0_m530ef063267bc59c.getIndex()] = 2.0F;
            break;
         case HUMANOID_ARMOR:
            this.armorDropChances[arg0_m530ef063267bc59c.getIndex()] = 2.0F;
            break;
         case ANIMAL_ARMOR:
            this.bodyArmorDropChance = 2.0F;
      }
   }

   public float getRestrictRadius() {
      return this.restrictRadius;
   }

   protected void updateControlFlags() {
      boolean local1_3_m71078d0c6ebd0650 = !(this.getControllingPassenger() instanceof Mob);
      boolean local2_6_m71078d0c6ebd0650 = !(this.getVehicle() instanceof AbstractBoat);
      this.goalSelector.setControlFlag(Goal.Flag.MOVE, local1_3_m71078d0c6ebd0650);
      this.goalSelector.setControlFlag(Goal.Flag.JUMP, local1_3_m71078d0c6ebd0650 && local2_6_m71078d0c6ebd0650);
      this.goalSelector.setControlFlag(Goal.Flag.LOOK, local1_3_m71078d0c6ebd0650);
   }

   public void dropPreservedEquipment(ServerLevel arg0_me81a24d430a02188) {
      this.dropPreservedEquipment(arg0_me81a24d430a02188, arg0_mcfac702e37047696 -> true);
   }

   @Override
   protected void jumpInLiquid(TagKey<Fluid> arg0_m8bc6994af2cb9110) {
      if (this.getNavigation().canFloat()) {
         super.jumpInLiquid(arg0_m8bc6994af2cb9110);
      } else {
         this.setDeltaMovement(this.getDeltaMovement().add(0.0, 0.3, 0.0));
      }
   }

   public int getMaxSpawnClusterSize() {
      return 4;
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m8435ac041b7e5cd3) {
      super.addAdditionalSaveData(arg0_m8435ac041b7e5cd3);
      arg0_m8435ac041b7e5cd3.putBoolean("CanPickUpLoot", this.canPickUpLoot());
      arg0_m8435ac041b7e5cd3.putBoolean("PersistenceRequired", this.persistenceRequired);
      ListTag local2_1_m8435ac041b7e5cd3 = new ListTag();

      for (ItemStack local4_3_m8435ac041b7e5cd3 : this.armorItems) {
         if (!local4_3_m8435ac041b7e5cd3.isEmpty()) {
            local2_1_m8435ac041b7e5cd3.add(local4_3_m8435ac041b7e5cd3.save(this.registryAccess()));
         } else {
            local2_1_m8435ac041b7e5cd3.add(new CompoundTag());
         }
      }

      arg0_m8435ac041b7e5cd3.put("ArmorItems", local2_1_m8435ac041b7e5cd3);
      ListTag local3_7_m8435ac041b7e5cd3 = new ListTag();

      for (float local7_9_m8435ac041b7e5cd3 : this.armorDropChances) {
         local3_7_m8435ac041b7e5cd3.add(FloatTag.valueOf(local7_9_m8435ac041b7e5cd3));
      }

      arg0_m8435ac041b7e5cd3.put("ArmorDropChances", local3_7_m8435ac041b7e5cd3);
      ListTag local4_12_m8435ac041b7e5cd3 = new ListTag();

      for (ItemStack local6_14_m8435ac041b7e5cd3 : this.handItems) {
         if (!local6_14_m8435ac041b7e5cd3.isEmpty()) {
            local4_12_m8435ac041b7e5cd3.add(local6_14_m8435ac041b7e5cd3.save(this.registryAccess()));
         } else {
            local4_12_m8435ac041b7e5cd3.add(new CompoundTag());
         }
      }

      arg0_m8435ac041b7e5cd3.put("HandItems", local4_12_m8435ac041b7e5cd3);
      ListTag local5_18_m8435ac041b7e5cd3 = new ListTag();

      for (float local9_20_m8435ac041b7e5cd3 : this.handDropChances) {
         local5_18_m8435ac041b7e5cd3.add(FloatTag.valueOf(local9_20_m8435ac041b7e5cd3));
      }

      arg0_m8435ac041b7e5cd3.put("HandDropChances", local5_18_m8435ac041b7e5cd3);
      if (!this.bodyArmorItem.isEmpty()) {
         arg0_m8435ac041b7e5cd3.put("body_armor_item", this.bodyArmorItem.save(this.registryAccess()));
         arg0_m8435ac041b7e5cd3.putFloat("body_armor_drop_chance", this.bodyArmorDropChance);
      }

      this.writeLeashData(arg0_m8435ac041b7e5cd3, this.leashData);
      arg0_m8435ac041b7e5cd3.putBoolean("LeftHanded", this.isLeftHanded());
      if (this.lootTable.isPresent()) {
         arg0_m8435ac041b7e5cd3.putString("DeathLootTable", this.lootTable.get().location().toString());
      }

      if (this.lootTableSeed != 0L) {
         arg0_m8435ac041b7e5cd3.putLong("DeathLootTableSeed", this.lootTableSeed);
      }

      if (this.isNoAi()) {
         arg0_m8435ac041b7e5cd3.putBoolean("NoAI", this.isNoAi());
      }
   }

   public void setLeftHanded(boolean arg0_m0bc717949dc64b9b) {
      byte local2_1_m0bc717949dc64b9b = this.entityData.get(DATA_MOB_FLAGS_ID);
      this.entityData.set(DATA_MOB_FLAGS_ID, arg0_m0bc717949dc64b9b ? (byte)(local2_1_m0bc717949dc64b9b | 2) : (byte)(local2_1_m0bc717949dc64b9b & -3));
   }

   @Override
   public Iterable<ItemStack> getArmorAndBodyArmorSlots() {
      return this.bodyArmorItem.isEmpty() ? this.armorItems : Iterables.concat(this.armorItems, List.of(this.bodyArmorItem));
   }

   public boolean isWithinRestriction(BlockPos arg0_ma28fecc50b8b761a) {
      return this.restrictRadius == -1.0F ? true : this.restrictCenter.distSqr(arg0_ma28fecc50b8b761a) < this.restrictRadius * this.restrictRadius;
   }

   public boolean canFireProjectileWeapon(ProjectileWeaponItem arg0_mdf6a676edf6f683e) {
      return false;
   }

   private double getApproximateAttributeWith(ItemStack arg0_m63d0580af4a426a3, Holder<Attribute> arg1_m63d0580af4a426a3, EquipmentSlot arg2_m63d0580af4a426a3) {
      double local4_3_m63d0580af4a426a3 = this.getAttributes().hasAttribute(arg1_m63d0580af4a426a3) ? this.getAttributeBaseValue(arg1_m63d0580af4a426a3) : 0.0;
      ItemAttributeModifiers local6_4_m63d0580af4a426a3 = arg0_m63d0580af4a426a3.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
      return local6_4_m63d0580af4a426a3.compute(local4_3_m63d0580af4a426a3, arg2_m63d0580af4a426a3);
   }

   @Override
   public boolean startRiding(Entity arg0_m782958cbb6ef78dc, boolean arg1_m782958cbb6ef78dc) {
      boolean local3_1_m782958cbb6ef78dc = super.startRiding(arg0_m782958cbb6ef78dc, arg1_m782958cbb6ef78dc);
      if (local3_1_m782958cbb6ef78dc && this.isLeashed()) {
         this.dropLeash();
      }

      return local3_1_m782958cbb6ef78dc;
   }

   public boolean canReplaceEqualItem(ItemStack arg0_m431b26beb186e1e3, ItemStack arg1_m431b26beb186e1e3) {
      Set<Entry<Holder<Enchantment>>> local3_1_m431b26beb186e1e3 = arg1_m431b26beb186e1e3.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY)
         .entrySet();
      Set<Entry<Holder<Enchantment>>> local4_2_m431b26beb186e1e3 = arg0_m431b26beb186e1e3.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY)
         .entrySet();
      if (local4_2_m431b26beb186e1e3.size() != local3_1_m431b26beb186e1e3.size()) {
         return local4_2_m431b26beb186e1e3.size() > local3_1_m431b26beb186e1e3.size();
      }

      int local5_6_m431b26beb186e1e3 = arg0_m431b26beb186e1e3.getDamageValue();
      int local6_7_m431b26beb186e1e3 = arg1_m431b26beb186e1e3.getDamageValue();
      return local5_6_m431b26beb186e1e3 != local6_7_m431b26beb186e1e3
         ? local5_6_m431b26beb186e1e3 < local6_7_m431b26beb186e1e3
         : arg0_m431b26beb186e1e3.has(DataComponents.CUSTOM_NAME) && !arg1_m431b26beb186e1e3.has(DataComponents.CUSTOM_NAME);
   }

   private InteractionResult checkAndHandleImportantInteractions(Player arg0_m0d080bdbd87b49e5, InteractionHand arg1_m0d080bdbd87b49e5) {
      ItemStack local3_1_m0d080bdbd87b49e5 = arg0_m0d080bdbd87b49e5.getItemInHand(arg1_m0d080bdbd87b49e5);
      if (local3_1_m0d080bdbd87b49e5.is(Items.NAME_TAG)) {
         InteractionResult local4_2_m0d080bdbd87b49e5 = local3_1_m0d080bdbd87b49e5.interactLivingEntity(arg0_m0d080bdbd87b49e5, this, arg1_m0d080bdbd87b49e5);
         if (local4_2_m0d080bdbd87b49e5.consumesAction()) {
            return local4_2_m0d080bdbd87b49e5;
         }
      }

      if (local3_1_m0d080bdbd87b49e5.getItem() instanceof SpawnEggItem) {
         if (this.level() instanceof ServerLevel) {
            SpawnEggItem local4_4_m0d080bdbd87b49e5 = (SpawnEggItem)local3_1_m0d080bdbd87b49e5.getItem();
            Optional<Mob> local5_5_m0d080bdbd87b49e5 = local4_4_m0d080bdbd87b49e5.spawnOffspringFromSpawnEgg(
               arg0_m0d080bdbd87b49e5, this, (EntityType<? extends Mob>)this.getType(), (ServerLevel)this.level(), this.position(), local3_1_m0d080bdbd87b49e5
            );
            local5_5_m0d080bdbd87b49e5.ifPresent(arg1_m5fcd57e58b8133d8 -> this.onOffspringSpawnedFromEgg(arg0_m0d080bdbd87b49e5, arg1_m5fcd57e58b8133d8));
            if (local5_5_m0d080bdbd87b49e5.isEmpty()) {
               return InteractionResult.PASS;
            }
         }

         return InteractionResult.SUCCESS_SERVER;
      } else {
         return InteractionResult.PASS;
      }
   }

   protected boolean canReplaceCurrentItem(ItemStack arg0_mf3810e929e48f75b, ItemStack arg1_mf3810e929e48f75b, EquipmentSlot arg2_mf3810e929e48f75b) {
      if (arg1_mf3810e929e48f75b.isEmpty()) {
         return true;
      } else if (arg2_mf3810e929e48f75b.isArmor()) {
         return this.compareArmor(arg0_mf3810e929e48f75b, arg1_mf3810e929e48f75b, arg2_mf3810e929e48f75b);
      } else {
         return arg2_mf3810e929e48f75b == EquipmentSlot.MAINHAND
            ? this.compareWeapons(arg0_mf3810e929e48f75b, arg1_mf3810e929e48f75b, arg2_mf3810e929e48f75b)
            : false;
      }
   }

   @Override
   public void aiStep() {
      super.aiStep();
      ProfilerFiller local1_1_m9e9627bfdc08ab1d = Profiler.get();
      local1_1_m9e9627bfdc08ab1d.push("looting");
      if (this.level() instanceof ServerLevel local2_2_m9e9627bfdc08ab1d
         && this.canPickUpLoot()
         && this.isAlive()
         && !this.dead
         && local2_2_m9e9627bfdc08ab1d.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
         Vec3i local3_3_m9e9627bfdc08ab1d = this.getPickupReach();

         for (ItemEntity local5_5_m9e9627bfdc08ab1d : this.level()
            .getEntitiesOfClass(
               ItemEntity.class,
               this.getBoundingBox().inflate(local3_3_m9e9627bfdc08ab1d.getX(), local3_3_m9e9627bfdc08ab1d.getY(), local3_3_m9e9627bfdc08ab1d.getZ())
            )) {
            if (!local5_5_m9e9627bfdc08ab1d.isRemoved()
               && !local5_5_m9e9627bfdc08ab1d.getItem().isEmpty()
               && !local5_5_m9e9627bfdc08ab1d.hasPickUpDelay()
               && this.wantsToPickUp(local2_2_m9e9627bfdc08ab1d, local5_5_m9e9627bfdc08ab1d.getItem())) {
               this.pickUpItem(local2_2_m9e9627bfdc08ab1d, local5_5_m9e9627bfdc08ab1d);
            }
         }
      }

      local1_1_m9e9627bfdc08ab1d.pop();
   }

   protected void populateDefaultEquipmentEnchantments(
      ServerLevelAccessor arg0_m8c5d125123bf7919, RandomSource arg1_m8c5d125123bf7919, DifficultyInstance arg2_m8c5d125123bf7919
   ) {
      this.enchantSpawnedWeapon(arg0_m8c5d125123bf7919, arg1_m8c5d125123bf7919, arg2_m8c5d125123bf7919);

      for (EquipmentSlot local5_2_m8c5d125123bf7919 : EquipmentSlot.VALUES) {
         if (local5_2_m8c5d125123bf7919.getType() == EquipmentSlot.Type.HUMANOID_ARMOR) {
            this.enchantSpawnedArmor(arg0_m8c5d125123bf7919, arg1_m8c5d125123bf7919, local5_2_m8c5d125123bf7919, arg2_m8c5d125123bf7919);
         }
      }
   }

   public void stopInPlace() {
      this.getNavigation().stop();
      this.setXxa(0.0F);
      this.setYya(0.0F);
      this.setSpeed(0.0F);
   }

   private boolean compareWeapons(ItemStack arg0_mde3a3938b110fbf2, ItemStack arg1_mde3a3938b110fbf2, EquipmentSlot arg2_mde3a3938b110fbf2) {
      TagKey<Item> local4_1_mde3a3938b110fbf2 = this.getPreferredWeaponType();
      if (local4_1_mde3a3938b110fbf2 != null) {
         if (arg1_mde3a3938b110fbf2.is(local4_1_mde3a3938b110fbf2) && !arg0_mde3a3938b110fbf2.is(local4_1_mde3a3938b110fbf2)) {
            return false;
         }

         if (!arg1_mde3a3938b110fbf2.is(local4_1_mde3a3938b110fbf2) && arg0_mde3a3938b110fbf2.is(local4_1_mde3a3938b110fbf2)) {
            return true;
         }
      }

      double local5_4_mde3a3938b110fbf2 = this.getApproximateAttributeWith(arg0_mde3a3938b110fbf2, Attributes.ATTACK_DAMAGE, arg2_mde3a3938b110fbf2);
      double local7_5_mde3a3938b110fbf2 = this.getApproximateAttributeWith(arg1_mde3a3938b110fbf2, Attributes.ATTACK_DAMAGE, arg2_mde3a3938b110fbf2);
      return local5_4_mde3a3938b110fbf2 != local7_5_mde3a3938b110fbf2
         ? local5_4_mde3a3938b110fbf2 > local7_5_mde3a3938b110fbf2
         : this.canReplaceEqualItem(arg0_mde3a3938b110fbf2, arg1_mde3a3938b110fbf2);
   }

   public static AttributeSupplier.Builder createMobAttributes() {
      return LivingEntity.createLivingAttributes().add(Attributes.FOLLOW_RANGE, 16.0);
   }

   @Override
   protected void removeAfterChangingDimensions() {
      super.removeAfterChangingDimensions();
      this.getAllSlots().forEach(arg0_m9524e1c54a010b0f -> {
         if (!arg0_m9524e1c54a010b0f.isEmpty()) {
            arg0_m9524e1c54a010b0f.setCount(0);
         }
      });
   }

   protected void populateDefaultEquipmentSlots(RandomSource arg0_m64c718a518d0da5f, DifficultyInstance arg1_m64c718a518d0da5f) {
      if (arg0_m64c718a518d0da5f.nextFloat() < 0.15F * arg1_m64c718a518d0da5f.getSpecialMultiplier()) {
         int local3_1_m64c718a518d0da5f = arg0_m64c718a518d0da5f.nextInt(2);
         float local4_4_m64c718a518d0da5f = this.level().getDifficulty() == Difficulty.HARD ? 0.1F : 0.25F;
         if (arg0_m64c718a518d0da5f.nextFloat() < 0.095F) {
            local3_1_m64c718a518d0da5f++;
         }

         if (arg0_m64c718a518d0da5f.nextFloat() < 0.095F) {
            local3_1_m64c718a518d0da5f++;
         }

         if (arg0_m64c718a518d0da5f.nextFloat() < 0.095F) {
            local3_1_m64c718a518d0da5f++;
         }

         boolean local5_8_m64c718a518d0da5f = true;

         for (EquipmentSlot local7_10_m64c718a518d0da5f : EQUIPMENT_POPULATION_ORDER) {
            ItemStack local8_11_m64c718a518d0da5f = this.getItemBySlot(local7_10_m64c718a518d0da5f);
            if (!local5_8_m64c718a518d0da5f && arg0_m64c718a518d0da5f.nextFloat() < local4_4_m64c718a518d0da5f) {
               break;
            }

            local5_8_m64c718a518d0da5f = false;
            if (local8_11_m64c718a518d0da5f.isEmpty()) {
               Item local9_13_m64c718a518d0da5f = getEquipmentForSlot(local7_10_m64c718a518d0da5f, local3_1_m64c718a518d0da5f);
               if (local9_13_m64c718a518d0da5f != null) {
                  this.setItemSlot(local7_10_m64c718a518d0da5f, new ItemStack(local9_13_m64c718a518d0da5f));
               }
            }
         }
      }
   }

   public void setZza(float arg0_m7429c455d3816800) {
      this.zza = arg0_m7429c455d3816800;
   }

   @Nullable
   @Override
   public Leashable.LeashData getLeashData() {
      return this.leashData;
   }

   public void equip(EquipmentTable arg0_mdfd835f640406032) {
      this.equip(arg0_mdfd835f640406032.lootTable(), arg0_mdfd835f640406032.slotDropChances());
   }

   @Override
   public final Optional<ResourceKey<LootTable>> getLootTable() {
      return this.lootTable.isPresent() ? this.lootTable : super.getLootTable();
   }

   @Nullable
   protected final LivingEntity getTargetFromBrain() {
      return this.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null);
   }

   @Override
   public void setDropChance(EquipmentSlot arg0_mbf008eecaae65088, float arg1_mbf008eecaae65088) {
      switch (arg0_mbf008eecaae65088.getType()) {
         case HAND:
            this.handDropChances[arg0_mbf008eecaae65088.getIndex()] = arg1_mbf008eecaae65088;
            break;
         case HUMANOID_ARMOR:
            this.armorDropChances[arg0_mbf008eecaae65088.getIndex()] = arg1_mbf008eecaae65088;
            break;
         case ANIMAL_ARMOR:
            this.bodyArmorDropChance = arg1_mbf008eecaae65088;
      }
   }

   @VisibleForTesting
   public void removeFreeWill() {
      this.removeAllGoals(arg0_m156783206d7474da -> true);
      this.getBrain().removeAllBehaviors();
   }

   protected InteractionResult mobInteract(Player arg0_m9361e3d5c7ab9bd8, InteractionHand arg1_m9361e3d5c7ab9bd8) {
      return InteractionResult.PASS;
   }

   protected void sendDebugPackets() {
      DebugPackets.sendGoalSelector(this.level(), this, this.goalSelector);
   }

   protected Mob(EntityType<? extends Mob> arg0_m1efc830179a82b73, Level arg1_m1efc830179a82b73) {
      super(arg0_m1efc830179a82b73, arg1_m1efc830179a82b73);
      this.goalSelector = new GoalSelector();
      this.targetSelector = new GoalSelector();
      this.lookControl = new LookControl(this);
      this.moveControl = new MoveControl(this);
      this.jumpControl = new JumpControl(this);
      this.bodyRotationControl = this.createBodyControl();
      this.navigation = this.createNavigation(arg1_m1efc830179a82b73);
      this.sensing = new Sensing(this);
      Arrays.fill(this.armorDropChances, 0.085F);
      Arrays.fill(this.handDropChances, 0.085F);
      this.bodyArmorDropChance = 0.085F;
      if (arg1_m1efc830179a82b73 instanceof ServerLevel) {
         this.registerGoals();
      }
   }
}
