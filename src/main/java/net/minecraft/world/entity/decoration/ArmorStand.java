package net.minecraft.world.entity.decoration;

import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Rotations;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ArmorStand extends LivingEntity {
   public static final int WOBBLE_TIME = 5;
   private static final boolean ENABLE_ARMS = true;
   public static final Rotations DEFAULT_HEAD_POSE = new Rotations(0.0F, 0.0F, 0.0F);
   public static final Rotations DEFAULT_BODY_POSE = new Rotations(0.0F, 0.0F, 0.0F);
   public static final Rotations DEFAULT_LEFT_ARM_POSE = new Rotations(-10.0F, 0.0F, -10.0F);
   public static final Rotations DEFAULT_RIGHT_ARM_POSE = new Rotations(-15.0F, 0.0F, 10.0F);
   public static final Rotations DEFAULT_LEFT_LEG_POSE = new Rotations(-1.0F, 0.0F, -1.0F);
   public static final Rotations DEFAULT_RIGHT_LEG_POSE = new Rotations(1.0F, 0.0F, 1.0F);
   private static final EntityDimensions MARKER_DIMENSIONS = EntityDimensions.fixed(0.0F, 0.0F);
   private static final EntityDimensions BABY_DIMENSIONS = EntityType.ARMOR_STAND.getDimensions().scale(0.5F).withEyeHeight(0.9875F);
   private static final double FEET_OFFSET = 0.1;
   private static final double CHEST_OFFSET = 0.9;
   private static final double LEGS_OFFSET = 0.4;
   private static final double HEAD_OFFSET = 1.6;
   public static final int DISABLE_TAKING_OFFSET = 8;
   public static final int DISABLE_PUTTING_OFFSET = 16;
   public static final int CLIENT_FLAG_SMALL = 1;
   public static final int CLIENT_FLAG_SHOW_ARMS = 4;
   public static final int CLIENT_FLAG_NO_BASEPLATE = 8;
   public static final int CLIENT_FLAG_MARKER = 16;
   public static final EntityDataAccessor<Byte> DATA_CLIENT_FLAGS = SynchedEntityData.defineId(ArmorStand.class, EntityDataSerializers.BYTE);
   public static final EntityDataAccessor<Rotations> DATA_HEAD_POSE = SynchedEntityData.defineId(ArmorStand.class, EntityDataSerializers.ROTATIONS);
   public static final EntityDataAccessor<Rotations> DATA_BODY_POSE = SynchedEntityData.defineId(ArmorStand.class, EntityDataSerializers.ROTATIONS);
   public static final EntityDataAccessor<Rotations> DATA_LEFT_ARM_POSE = SynchedEntityData.defineId(ArmorStand.class, EntityDataSerializers.ROTATIONS);
   public static final EntityDataAccessor<Rotations> DATA_RIGHT_ARM_POSE = SynchedEntityData.defineId(ArmorStand.class, EntityDataSerializers.ROTATIONS);
   public static final EntityDataAccessor<Rotations> DATA_LEFT_LEG_POSE = SynchedEntityData.defineId(ArmorStand.class, EntityDataSerializers.ROTATIONS);
   public static final EntityDataAccessor<Rotations> DATA_RIGHT_LEG_POSE = SynchedEntityData.defineId(ArmorStand.class, EntityDataSerializers.ROTATIONS);
   private static final Predicate<Entity> RIDABLE_MINECARTS = arg0_mf1a27c792e3dea34 -> arg0_mf1a27c792e3dea34 instanceof AbstractMinecart local1_1_mf1a27c792e3dea34
      && local1_1_mf1a27c792e3dea34.isRideable();
   private final NonNullList<ItemStack> handItems = NonNullList.withSize(2, ItemStack.EMPTY);
   private final NonNullList<ItemStack> armorItems = NonNullList.withSize(4, ItemStack.EMPTY);
   private boolean invisible;
   public long lastHit;
   private int disabledSlots;
   private Rotations headPose = DEFAULT_HEAD_POSE;
   private Rotations bodyPose = DEFAULT_BODY_POSE;
   private Rotations leftArmPose = DEFAULT_LEFT_ARM_POSE;
   private Rotations rightArmPose = DEFAULT_RIGHT_ARM_POSE;
   private Rotations leftLegPose = DEFAULT_LEFT_LEG_POSE;
   private Rotations rightLegPose = DEFAULT_RIGHT_LEG_POSE;

   @Override
   public void travel(Vec3 arg0_m66f905e9cddce56f) {
      if (this.hasPhysics()) {
         super.travel(arg0_m66f905e9cddce56f);
      }
   }

   @Nullable
   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m726ef6a31ecdd9f7) {
      return SoundEvents.ARMOR_STAND_HIT;
   }

   public Rotations getBodyPose() {
      return this.bodyPose;
   }

   public void setBodyPose(Rotations arg0_m55b983b27e8a7ca4) {
      this.bodyPose = arg0_m55b983b27e8a7ca4;
      this.entityData.set(DATA_BODY_POSE, arg0_m55b983b27e8a7ca4);
   }

   private void readPose(CompoundTag arg0_m700b2b45d4203d76) {
      ListTag local2_1_m700b2b45d4203d76 = arg0_m700b2b45d4203d76.getList("Head", 5);
      this.setHeadPose(local2_1_m700b2b45d4203d76.isEmpty() ? DEFAULT_HEAD_POSE : new Rotations(local2_1_m700b2b45d4203d76));
      ListTag local3_4_m700b2b45d4203d76 = arg0_m700b2b45d4203d76.getList("Body", 5);
      this.setBodyPose(local3_4_m700b2b45d4203d76.isEmpty() ? DEFAULT_BODY_POSE : new Rotations(local3_4_m700b2b45d4203d76));
      ListTag local4_7_m700b2b45d4203d76 = arg0_m700b2b45d4203d76.getList("LeftArm", 5);
      this.setLeftArmPose(local4_7_m700b2b45d4203d76.isEmpty() ? DEFAULT_LEFT_ARM_POSE : new Rotations(local4_7_m700b2b45d4203d76));
      ListTag local5_10_m700b2b45d4203d76 = arg0_m700b2b45d4203d76.getList("RightArm", 5);
      this.setRightArmPose(local5_10_m700b2b45d4203d76.isEmpty() ? DEFAULT_RIGHT_ARM_POSE : new Rotations(local5_10_m700b2b45d4203d76));
      ListTag local6_13_m700b2b45d4203d76 = arg0_m700b2b45d4203d76.getList("LeftLeg", 5);
      this.setLeftLegPose(local6_13_m700b2b45d4203d76.isEmpty() ? DEFAULT_LEFT_LEG_POSE : new Rotations(local6_13_m700b2b45d4203d76));
      ListTag local7_16_m700b2b45d4203d76 = arg0_m700b2b45d4203d76.getList("RightLeg", 5);
      this.setRightLegPose(local7_16_m700b2b45d4203d76.isEmpty() ? DEFAULT_RIGHT_LEG_POSE : new Rotations(local7_16_m700b2b45d4203d76));
   }

   @Override
   public boolean attackable() {
      return false;
   }

   @Override
   public EntityDimensions getDefaultDimensions(Pose arg0_m11b12be64e8f36b5) {
      return this.getDimensionsMarker(this.isMarker());
   }

   public Rotations getHeadPose() {
      return this.headPose;
   }

   @Override
   public ItemStack getItemBySlot(EquipmentSlot arg0_me5e833693f5442a3) {
      switch (arg0_me5e833693f5442a3.getType()) {
         case HAND:
            return this.handItems.get(arg0_me5e833693f5442a3.getIndex());
         case HUMANOID_ARMOR:
            return this.armorItems.get(arg0_me5e833693f5442a3.getIndex());
         default:
            return ItemStack.EMPTY;
      }
   }

   public void setLeftArmPose(Rotations arg0_mf72deced26f84bf2) {
      this.leftArmPose = arg0_mf72deced26f84bf2;
      this.entityData.set(DATA_LEFT_ARM_POSE, arg0_mf72deced26f84bf2);
   }

   @Override
   public Iterable<ItemStack> getHandSlots() {
      return this.handItems;
   }

   @Override
   public Iterable<ItemStack> getArmorSlots() {
      return this.armorItems;
   }

   @Override
   public void kill(ServerLevel arg0_m413437dab987eef6) {
      this.remove(Entity.RemovalReason.KILLED);
      this.gameEvent(GameEvent.ENTITY_DIE);
   }

   @Override
   public PushReaction getPistonPushReaction() {
      return this.isMarker() ? PushReaction.IGNORE : super.getPistonPushReaction();
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_mab680b3b5d5116ad) {
      super.addAdditionalSaveData(arg0_mab680b3b5d5116ad);
      ListTag local2_1_mab680b3b5d5116ad = new ListTag();

      for (ItemStack local4_3_mab680b3b5d5116ad : this.armorItems) {
         local2_1_mab680b3b5d5116ad.add(local4_3_mab680b3b5d5116ad.saveOptional(this.registryAccess()));
      }

      arg0_mab680b3b5d5116ad.put("ArmorItems", local2_1_mab680b3b5d5116ad);
      ListTag local3_6_mab680b3b5d5116ad = new ListTag();

      for (ItemStack local5_8_mab680b3b5d5116ad : this.handItems) {
         local3_6_mab680b3b5d5116ad.add(local5_8_mab680b3b5d5116ad.saveOptional(this.registryAccess()));
      }

      arg0_mab680b3b5d5116ad.put("HandItems", local3_6_mab680b3b5d5116ad);
      arg0_mab680b3b5d5116ad.putBoolean("Invisible", this.isInvisible());
      arg0_mab680b3b5d5116ad.putBoolean("Small", this.isSmall());
      arg0_mab680b3b5d5116ad.putBoolean("ShowArms", this.showArms());
      arg0_mab680b3b5d5116ad.putInt("DisabledSlots", this.disabledSlots);
      arg0_mab680b3b5d5116ad.putBoolean("NoBasePlate", !this.showBasePlate());
      if (this.isMarker()) {
         arg0_mab680b3b5d5116ad.putBoolean("Marker", this.isMarker());
      }

      arg0_mab680b3b5d5116ad.put("Pose", this.writePose());
   }

   @Override
   public ItemStack getPickResult() {
      return new ItemStack(Items.ARMOR_STAND);
   }

   @Override
   public void tick() {
      super.tick();
      Rotations local1_1_mef2f85c5d1ca2dbd = this.entityData.get(DATA_HEAD_POSE);
      if (!this.headPose.equals(local1_1_mef2f85c5d1ca2dbd)) {
         this.setHeadPose(local1_1_mef2f85c5d1ca2dbd);
      }

      Rotations local2_3_mef2f85c5d1ca2dbd = this.entityData.get(DATA_BODY_POSE);
      if (!this.bodyPose.equals(local2_3_mef2f85c5d1ca2dbd)) {
         this.setBodyPose(local2_3_mef2f85c5d1ca2dbd);
      }

      Rotations local3_5_mef2f85c5d1ca2dbd = this.entityData.get(DATA_LEFT_ARM_POSE);
      if (!this.leftArmPose.equals(local3_5_mef2f85c5d1ca2dbd)) {
         this.setLeftArmPose(local3_5_mef2f85c5d1ca2dbd);
      }

      Rotations local4_7_mef2f85c5d1ca2dbd = this.entityData.get(DATA_RIGHT_ARM_POSE);
      if (!this.rightArmPose.equals(local4_7_mef2f85c5d1ca2dbd)) {
         this.setRightArmPose(local4_7_mef2f85c5d1ca2dbd);
      }

      Rotations local5_9_mef2f85c5d1ca2dbd = this.entityData.get(DATA_LEFT_LEG_POSE);
      if (!this.leftLegPose.equals(local5_9_mef2f85c5d1ca2dbd)) {
         this.setLeftLegPose(local5_9_mef2f85c5d1ca2dbd);
      }

      Rotations local6_11_mef2f85c5d1ca2dbd = this.entityData.get(DATA_RIGHT_LEG_POSE);
      if (!this.rightLegPose.equals(local6_11_mef2f85c5d1ca2dbd)) {
         this.setRightLegPose(local6_11_mef2f85c5d1ca2dbd);
      }
   }

   @Override
   public boolean ignoreExplosion(Explosion arg0_m09f11b76c27c8d05) {
      return arg0_m09f11b76c27c8d05.shouldAffectBlocklikeEntities() ? this.isInvisible() : true;
   }

   @Override
   protected float tickHeadTurn(float arg0_m1cb4e16187a63e82, float arg1_m1cb4e16187a63e82) {
      this.yBodyRotO = this.yRotO;
      this.yBodyRot = this.getYRot();
      return 0.0F;
   }

   @Override
   public boolean skipAttackInteraction(Entity arg0_m169553a8b79d8c0c) {
      return arg0_m169553a8b79d8c0c instanceof Player && !this.level().mayInteract((Player)arg0_m169553a8b79d8c0c, this.blockPosition());
   }

   public void setShowArms(boolean arg0_m977fc1c2eac6920f) {
      this.entityData.set(DATA_CLIENT_FLAGS, this.setBit(this.entityData.get(DATA_CLIENT_FLAGS), 4, arg0_m977fc1c2eac6920f));
   }

   public void setRightLegPose(Rotations arg0_mde9103ef361e005a) {
      this.rightLegPose = arg0_mde9103ef361e005a;
      this.entityData.set(DATA_RIGHT_LEG_POSE, arg0_mde9103ef361e005a);
   }

   @Override
   public void thunderHit(ServerLevel arg0_m0965808300a07958, LightningBolt arg1_m0965808300a07958) {
   }

   public void setHeadPose(Rotations arg0_m8d6a4e30d028fb34) {
      this.headPose = arg0_m8d6a4e30d028fb34;
      this.entityData.set(DATA_HEAD_POSE, arg0_m8d6a4e30d028fb34);
   }

   @Override
   public boolean isPickable() {
      return super.isPickable() && !this.isMarker();
   }

   public boolean showBasePlate() {
      return (this.entityData.get(DATA_CLIENT_FLAGS) & 8) == 0;
   }

   private boolean swapItem(
      Player arg0_m9e1b2437dac01ebc, EquipmentSlot arg1_m9e1b2437dac01ebc, ItemStack arg2_m9e1b2437dac01ebc, InteractionHand arg3_m9e1b2437dac01ebc
   ) {
      ItemStack local5_1_m9e1b2437dac01ebc = this.getItemBySlot(arg1_m9e1b2437dac01ebc);
      if (!local5_1_m9e1b2437dac01ebc.isEmpty() && (this.disabledSlots & 1 << arg1_m9e1b2437dac01ebc.getFilterBit(8)) != 0) {
         return false;
      }

      if (local5_1_m9e1b2437dac01ebc.isEmpty() && (this.disabledSlots & 1 << arg1_m9e1b2437dac01ebc.getFilterBit(16)) != 0) {
         return false;
      }

      if (arg0_m9e1b2437dac01ebc.hasInfiniteMaterials() && local5_1_m9e1b2437dac01ebc.isEmpty() && !arg2_m9e1b2437dac01ebc.isEmpty()) {
         this.setItemSlot(arg1_m9e1b2437dac01ebc, arg2_m9e1b2437dac01ebc.copyWithCount(1));
         return true;
      }

      if (arg2_m9e1b2437dac01ebc.isEmpty() || arg2_m9e1b2437dac01ebc.getCount() <= 1) {
         this.setItemSlot(arg1_m9e1b2437dac01ebc, arg2_m9e1b2437dac01ebc);
         arg0_m9e1b2437dac01ebc.setItemInHand(arg3_m9e1b2437dac01ebc, local5_1_m9e1b2437dac01ebc);
         return true;
      }

      if (!local5_1_m9e1b2437dac01ebc.isEmpty()) {
         return false;
      }

      this.setItemSlot(arg1_m9e1b2437dac01ebc, arg2_m9e1b2437dac01ebc.split(1));
      return true;
   }

   private EquipmentSlot getClickedSlot(Vec3 arg0_mafe5083ba2b2005e) {
      EquipmentSlot local2_1_mafe5083ba2b2005e = EquipmentSlot.MAINHAND;
      boolean local3_2_mafe5083ba2b2005e = this.isSmall();
      double local4_3_mafe5083ba2b2005e = arg0_mafe5083ba2b2005e.y / (this.getScale() * this.getAgeScale());
      EquipmentSlot local6_4_mafe5083ba2b2005e = EquipmentSlot.FEET;
      if (local4_3_mafe5083ba2b2005e >= 0.1
         && local4_3_mafe5083ba2b2005e < 0.1 + (local3_2_mafe5083ba2b2005e ? 0.8 : 0.45)
         && this.hasItemInSlot(local6_4_mafe5083ba2b2005e)) {
         local2_1_mafe5083ba2b2005e = EquipmentSlot.FEET;
      } else if (local4_3_mafe5083ba2b2005e >= 0.9 + (local3_2_mafe5083ba2b2005e ? 0.3 : 0.0)
         && local4_3_mafe5083ba2b2005e < 0.9 + (local3_2_mafe5083ba2b2005e ? 1.0 : 0.7)
         && this.hasItemInSlot(EquipmentSlot.CHEST)) {
         local2_1_mafe5083ba2b2005e = EquipmentSlot.CHEST;
      } else if (local4_3_mafe5083ba2b2005e >= 0.4
         && local4_3_mafe5083ba2b2005e < 0.4 + (local3_2_mafe5083ba2b2005e ? 1.0 : 0.8)
         && this.hasItemInSlot(EquipmentSlot.LEGS)) {
         local2_1_mafe5083ba2b2005e = EquipmentSlot.LEGS;
      } else if (local4_3_mafe5083ba2b2005e >= 1.6 && this.hasItemInSlot(EquipmentSlot.HEAD)) {
         local2_1_mafe5083ba2b2005e = EquipmentSlot.HEAD;
      } else if (!this.hasItemInSlot(EquipmentSlot.MAINHAND) && this.hasItemInSlot(EquipmentSlot.OFFHAND)) {
         local2_1_mafe5083ba2b2005e = EquipmentSlot.OFFHAND;
      }

      return local2_1_mafe5083ba2b2005e;
   }

   public void setNoBasePlate(boolean arg0_mfb2960dabc0c38ed) {
      this.entityData.set(DATA_CLIENT_FLAGS, this.setBit(this.entityData.get(DATA_CLIENT_FLAGS), 8, arg0_mfb2960dabc0c38ed));
   }

   private void causeDamage(ServerLevel arg0_m8119d2ee312d3270, DamageSource arg1_m8119d2ee312d3270, float arg2_m8119d2ee312d3270) {
      float local4_1_m8119d2ee312d3270 = this.getHealth();
      local4_1_m8119d2ee312d3270 -= arg2_m8119d2ee312d3270;
      if (local4_1_m8119d2ee312d3270 <= 0.5F) {
         this.brokenByAnything(arg0_m8119d2ee312d3270, arg1_m8119d2ee312d3270);
         this.kill(arg0_m8119d2ee312d3270);
      } else {
         this.setHealth(local4_1_m8119d2ee312d3270);
         this.gameEvent(GameEvent.ENTITY_DAMAGE, arg1_m8119d2ee312d3270.getEntity());
      }
   }

   @Override
   public Vec3 getLightProbePosition(float arg0_m859fdaf3a06673a0) {
      if (this.isMarker()) {
         AABB local2_1_m859fdaf3a06673a0 = this.getDimensionsMarker(false).makeBoundingBox(this.position());
         BlockPos local3_2_m859fdaf3a06673a0 = this.blockPosition();
         int local4_3_m859fdaf3a06673a0 = Integer.MIN_VALUE;

         for (BlockPos local6_5_m859fdaf3a06673a0 : BlockPos.betweenClosed(
            BlockPos.containing(local2_1_m859fdaf3a06673a0.minX, local2_1_m859fdaf3a06673a0.minY, local2_1_m859fdaf3a06673a0.minZ),
            BlockPos.containing(local2_1_m859fdaf3a06673a0.maxX, local2_1_m859fdaf3a06673a0.maxY, local2_1_m859fdaf3a06673a0.maxZ)
         )) {
            int local7_6_m859fdaf3a06673a0 = Math.max(
               this.level().getBrightness(LightLayer.BLOCK, local6_5_m859fdaf3a06673a0), this.level().getBrightness(LightLayer.SKY, local6_5_m859fdaf3a06673a0)
            );
            if (local7_6_m859fdaf3a06673a0 == 15) {
               return Vec3.atCenterOf(local6_5_m859fdaf3a06673a0);
            }

            if (local7_6_m859fdaf3a06673a0 > local4_3_m859fdaf3a06673a0) {
               local4_3_m859fdaf3a06673a0 = local7_6_m859fdaf3a06673a0;
               local3_2_m859fdaf3a06673a0 = local6_5_m859fdaf3a06673a0.immutable();
            }
         }

         return Vec3.atCenterOf(local3_2_m859fdaf3a06673a0);
      } else {
         return super.getLightProbePosition(arg0_m859fdaf3a06673a0);
      }
   }

   private void brokenByPlayer(ServerLevel arg0_m40e5b19151e98996, DamageSource arg1_m40e5b19151e98996) {
      ItemStack local3_1_m40e5b19151e98996 = new ItemStack(Items.ARMOR_STAND);
      local3_1_m40e5b19151e98996.set(DataComponents.CUSTOM_NAME, this.getCustomName());
      Block.popResource(this.level(), this.blockPosition(), local3_1_m40e5b19151e98996);
      this.brokenByAnything(arg0_m40e5b19151e98996, arg1_m40e5b19151e98996);
   }

   @Override
   public void setInvisible(boolean arg0_mfc9160b339cd0de0) {
      this.invisible = arg0_mfc9160b339cd0de0;
      super.setInvisible(arg0_mfc9160b339cd0de0);
   }

   public void setRightArmPose(Rotations arg0_ma1afa0831841ade9) {
      this.rightArmPose = arg0_ma1afa0831841ade9;
      this.entityData.set(DATA_RIGHT_ARM_POSE, arg0_ma1afa0831841ade9);
   }

   public Rotations getRightArmPose() {
      return this.rightArmPose;
   }

   @Override
   public void handleEntityEvent(byte arg0_m23f05681dc18276c) {
      if (arg0_m23f05681dc18276c == 32) {
         if (this.level().isClientSide) {
            this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.ARMOR_STAND_HIT, this.getSoundSource(), 0.3F, 1.0F, false);
            this.lastHit = this.level().getGameTime();
         }
      } else {
         super.handleEntityEvent(arg0_m23f05681dc18276c);
      }
   }

   @Override
   public boolean isBaby() {
      return this.isSmall();
   }

   @Override
   public InteractionResult interactAt(Player arg0_mfd5aa4c1a49c4b95, Vec3 arg1_mfd5aa4c1a49c4b95, InteractionHand arg2_mfd5aa4c1a49c4b95) {
      ItemStack local4_1_mfd5aa4c1a49c4b95 = arg0_mfd5aa4c1a49c4b95.getItemInHand(arg2_mfd5aa4c1a49c4b95);
      if (this.isMarker() || local4_1_mfd5aa4c1a49c4b95.is(Items.NAME_TAG)) {
         return InteractionResult.PASS;
      }

      if (arg0_mfd5aa4c1a49c4b95.isSpectator()) {
         return InteractionResult.SUCCESS;
      }

      if (arg0_mfd5aa4c1a49c4b95.level().isClientSide) {
         return InteractionResult.SUCCESS_SERVER;
      }

      EquipmentSlot local5_6_mfd5aa4c1a49c4b95 = this.getEquipmentSlotForItem(local4_1_mfd5aa4c1a49c4b95);
      if (local4_1_mfd5aa4c1a49c4b95.isEmpty()) {
         EquipmentSlot local6_7_mfd5aa4c1a49c4b95 = this.getClickedSlot(arg1_mfd5aa4c1a49c4b95);
         EquipmentSlot local7_10_mfd5aa4c1a49c4b95 = this.isDisabled(local6_7_mfd5aa4c1a49c4b95) ? local5_6_mfd5aa4c1a49c4b95 : local6_7_mfd5aa4c1a49c4b95;
         if (this.hasItemInSlot(local7_10_mfd5aa4c1a49c4b95)
            && this.swapItem(arg0_mfd5aa4c1a49c4b95, local7_10_mfd5aa4c1a49c4b95, local4_1_mfd5aa4c1a49c4b95, arg2_mfd5aa4c1a49c4b95)) {
            return InteractionResult.SUCCESS_SERVER;
         }
      } else {
         if (this.isDisabled(local5_6_mfd5aa4c1a49c4b95)) {
            return InteractionResult.FAIL;
         }

         if (local5_6_mfd5aa4c1a49c4b95.getType() == EquipmentSlot.Type.HAND && !this.showArms()) {
            return InteractionResult.FAIL;
         }

         if (this.swapItem(arg0_mfd5aa4c1a49c4b95, local5_6_mfd5aa4c1a49c4b95, local4_1_mfd5aa4c1a49c4b95, arg2_mfd5aa4c1a49c4b95)) {
            return InteractionResult.SUCCESS_SERVER;
         }
      }

      return InteractionResult.PASS;
   }

   @Override
   public boolean isPushable() {
      return false;
   }

   @Override
   public HumanoidArm getMainArm() {
      return HumanoidArm.RIGHT;
   }

   public ArmorStand(Level arg0_m3cb2d19bebc46760, double arg1_m3cb2d19bebc46760, double arg2_m3cb2d19bebc46760, double arg3_m3cb2d19bebc46760) {
      this(EntityType.ARMOR_STAND, arg0_m3cb2d19bebc46760);
      this.setPos(arg1_m3cb2d19bebc46760, arg2_m3cb2d19bebc46760, arg3_m3cb2d19bebc46760);
   }

   private void playBrokenSound() {
      this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ARMOR_STAND_BREAK, this.getSoundSource(), 1.0F, 1.0F);
   }

   private void showBreakingParticles() {
      if (this.level() instanceof ServerLevel) {
         ((ServerLevel)this.level())
            .sendParticles(
               new BlockParticleOption(ParticleTypes.BLOCK, Blocks.OAK_PLANKS.defaultBlockState()),
               this.getX(),
               this.getY(0.6666666666666666),
               this.getZ(),
               10,
               this.getBbWidth() / 4.0F,
               this.getBbHeight() / 4.0F,
               this.getBbWidth() / 4.0F,
               0.05
            );
      }
   }

   @Override
   public boolean canBeSeenByAnyone() {
      return !this.isInvisible() && !this.isMarker();
   }

   @Override
   public boolean isIgnoringBlockTriggers() {
      return this.isMarker();
   }

   public Rotations getLeftLegPose() {
      return this.leftLegPose;
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> arg0_md9dbe1d1db1fa5bf) {
      if (DATA_CLIENT_FLAGS.equals(arg0_md9dbe1d1db1fa5bf)) {
         this.refreshDimensions();
         this.blocksBuilding = !this.isMarker();
      }

      super.onSyncedDataUpdated(arg0_md9dbe1d1db1fa5bf);
   }

   @Override
   public LivingEntity.Fallsounds getFallSounds() {
      return new LivingEntity.Fallsounds(SoundEvents.ARMOR_STAND_FALL, SoundEvents.ARMOR_STAND_FALL);
   }

   public Rotations getLeftArmPose() {
      return this.leftArmPose;
   }

   public boolean showArms() {
      return (this.entityData.get(DATA_CLIENT_FLAGS) & 4) != 0;
   }

   private CompoundTag writePose() {
      CompoundTag local1_1_mfaa1542db1dbc5bb = new CompoundTag();
      if (!DEFAULT_HEAD_POSE.equals(this.headPose)) {
         local1_1_mfaa1542db1dbc5bb.put("Head", this.headPose.save());
      }

      if (!DEFAULT_BODY_POSE.equals(this.bodyPose)) {
         local1_1_mfaa1542db1dbc5bb.put("Body", this.bodyPose.save());
      }

      if (!DEFAULT_LEFT_ARM_POSE.equals(this.leftArmPose)) {
         local1_1_mfaa1542db1dbc5bb.put("LeftArm", this.leftArmPose.save());
      }

      if (!DEFAULT_RIGHT_ARM_POSE.equals(this.rightArmPose)) {
         local1_1_mfaa1542db1dbc5bb.put("RightArm", this.rightArmPose.save());
      }

      if (!DEFAULT_LEFT_LEG_POSE.equals(this.leftLegPose)) {
         local1_1_mfaa1542db1dbc5bb.put("LeftLeg", this.leftLegPose.save());
      }

      if (!DEFAULT_RIGHT_LEG_POSE.equals(this.rightLegPose)) {
         local1_1_mfaa1542db1dbc5bb.put("RightLeg", this.rightLegPose.save());
      }

      return local1_1_mfaa1542db1dbc5bb;
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m978e74cc923a9110) {
      super.readAdditionalSaveData(arg0_m978e74cc923a9110);
      if (arg0_m978e74cc923a9110.contains("ArmorItems", 9)) {
         ListTag local2_1_m978e74cc923a9110 = arg0_m978e74cc923a9110.getList("ArmorItems", 10);

         for (int local3_2_m978e74cc923a9110 = 0; local3_2_m978e74cc923a9110 < this.armorItems.size(); local3_2_m978e74cc923a9110++) {
            CompoundTag local4_3_m978e74cc923a9110 = local2_1_m978e74cc923a9110.getCompound(local3_2_m978e74cc923a9110);
            this.armorItems.set(local3_2_m978e74cc923a9110, ItemStack.parseOptional(this.registryAccess(), local4_3_m978e74cc923a9110));
         }
      }

      if (arg0_m978e74cc923a9110.contains("HandItems", 9)) {
         ListTag local2_6_m978e74cc923a9110 = arg0_m978e74cc923a9110.getList("HandItems", 10);

         for (int local3_7_m978e74cc923a9110 = 0; local3_7_m978e74cc923a9110 < this.handItems.size(); local3_7_m978e74cc923a9110++) {
            CompoundTag local4_8_m978e74cc923a9110 = local2_6_m978e74cc923a9110.getCompound(local3_7_m978e74cc923a9110);
            this.handItems.set(local3_7_m978e74cc923a9110, ItemStack.parseOptional(this.registryAccess(), local4_8_m978e74cc923a9110));
         }
      }

      this.setInvisible(arg0_m978e74cc923a9110.getBoolean("Invisible"));
      this.setSmall(arg0_m978e74cc923a9110.getBoolean("Small"));
      this.setShowArms(arg0_m978e74cc923a9110.getBoolean("ShowArms"));
      this.disabledSlots = arg0_m978e74cc923a9110.getInt("DisabledSlots");
      this.setNoBasePlate(arg0_m978e74cc923a9110.getBoolean("NoBasePlate"));
      this.setMarker(arg0_m978e74cc923a9110.getBoolean("Marker"));
      this.noPhysics = !this.hasPhysics();
      CompoundTag local2_13_m978e74cc923a9110 = arg0_m978e74cc923a9110.getCompound("Pose");
      this.readPose(local2_13_m978e74cc923a9110);
   }

   @Override
   public boolean shouldRenderAtSqrDistance(double arg0_m87c5e19d35356ae9) {
      double local3_1_m87c5e19d35356ae9 = this.getBoundingBox().getSize() * 4.0;
      if (Double.isNaN(local3_1_m87c5e19d35356ae9) || local3_1_m87c5e19d35356ae9 == 0.0) {
         local3_1_m87c5e19d35356ae9 = 4.0;
      }

      local3_1_m87c5e19d35356ae9 *= 64.0;
      return arg0_m87c5e19d35356ae9 < local3_1_m87c5e19d35356ae9 * local3_1_m87c5e19d35356ae9;
   }

   @Override
   protected void doPush(Entity arg0_m78ebe400eaf0e3bf) {
   }

   public ArmorStand(EntityType<? extends ArmorStand> arg0_md96da7f60c651425, Level arg1_md96da7f60c651425) {
      super(arg0_md96da7f60c651425, arg1_md96da7f60c651425);
   }

   @Override
   public void setYBodyRot(float arg0_m102a77ad66e82c1c) {
      this.yBodyRotO = this.yRotO = arg0_m102a77ad66e82c1c;
      this.yHeadRotO = this.yHeadRot = arg0_m102a77ad66e82c1c;
   }

   @Override
   public boolean isEffectiveAi() {
      return super.isEffectiveAi() && this.hasPhysics();
   }

   @Override
   protected void updateInvisibilityStatus() {
      this.setInvisible(this.invisible);
   }

   public void setLeftLegPose(Rotations arg0_md002267a907570bb) {
      this.leftLegPose = arg0_md002267a907570bb;
      this.entityData.set(DATA_LEFT_LEG_POSE, arg0_md002267a907570bb);
   }

   @Override
   public void refreshDimensions() {
      double local1_1_mfafe8b2c481b6b13 = this.getX();
      double local3_2_mfafe8b2c481b6b13 = this.getY();
      double local5_3_mfafe8b2c481b6b13 = this.getZ();
      super.refreshDimensions();
      this.setPos(local1_1_mfafe8b2c481b6b13, local3_2_mfafe8b2c481b6b13, local5_3_mfafe8b2c481b6b13);
   }

   private boolean isDisabled(EquipmentSlot arg0_m4cfa88ddca78e03a) {
      return (this.disabledSlots & 1 << arg0_m4cfa88ddca78e03a.getFilterBit(0)) != 0
         || arg0_m4cfa88ddca78e03a.getType() == EquipmentSlot.Type.HAND && !this.showArms();
   }

   public static AttributeSupplier.Builder createAttributes() {
      return createLivingAttributes().add(Attributes.STEP_HEIGHT, 0.0);
   }

   private EntityDimensions getDimensionsMarker(boolean arg0_mf163f639519f4a67) {
      if (arg0_mf163f639519f4a67) {
         return MARKER_DIMENSIONS;
      } else {
         return this.isBaby() ? BABY_DIMENSIONS : this.getType().getDimensions();
      }
   }

   @Override
   public boolean hurtServer(ServerLevel arg0_md2dc5801a46f46bf, DamageSource arg1_md2dc5801a46f46bf, float arg2_md2dc5801a46f46bf) {
      if (this.isRemoved()) {
         return false;
      }

      if (!arg0_md2dc5801a46f46bf.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING) && arg1_md2dc5801a46f46bf.getEntity() instanceof Mob) {
         return false;
      }

      if (arg1_md2dc5801a46f46bf.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         this.kill(arg0_md2dc5801a46f46bf);
         return false;
      }

      if (this.isInvulnerableTo(arg0_md2dc5801a46f46bf, arg1_md2dc5801a46f46bf) || this.invisible || this.isMarker()) {
         return false;
      }

      if (arg1_md2dc5801a46f46bf.is(DamageTypeTags.IS_EXPLOSION)) {
         this.brokenByAnything(arg0_md2dc5801a46f46bf, arg1_md2dc5801a46f46bf);
         this.kill(arg0_md2dc5801a46f46bf);
         return false;
      }

      if (arg1_md2dc5801a46f46bf.is(DamageTypeTags.IGNITES_ARMOR_STANDS)) {
         if (this.isOnFire()) {
            this.causeDamage(arg0_md2dc5801a46f46bf, arg1_md2dc5801a46f46bf, 0.15F);
         } else {
            this.igniteForSeconds(5.0F);
         }

         return false;
      } else if (arg1_md2dc5801a46f46bf.is(DamageTypeTags.BURNS_ARMOR_STANDS) && this.getHealth() > 0.5F) {
         this.causeDamage(arg0_md2dc5801a46f46bf, arg1_md2dc5801a46f46bf, 4.0F);
         return false;
      } else {
         boolean local4_11_md2dc5801a46f46bf = arg1_md2dc5801a46f46bf.is(DamageTypeTags.CAN_BREAK_ARMOR_STAND);
         boolean local5_12_md2dc5801a46f46bf = arg1_md2dc5801a46f46bf.is(DamageTypeTags.ALWAYS_KILLS_ARMOR_STANDS);
         if (!local4_11_md2dc5801a46f46bf && !local5_12_md2dc5801a46f46bf) {
            return false;
         } else if (arg1_md2dc5801a46f46bf.getEntity() instanceof Player local6_14_md2dc5801a46f46bf && !local6_14_md2dc5801a46f46bf.getAbilities().mayBuild) {
            return false;
         } else {
            if (arg1_md2dc5801a46f46bf.isCreativePlayer()) {
               this.playBrokenSound();
               this.showBreakingParticles();
               this.kill(arg0_md2dc5801a46f46bf);
               return true;
            }

            long local6_17_md2dc5801a46f46bf = arg0_md2dc5801a46f46bf.getGameTime();
            if (local6_17_md2dc5801a46f46bf - this.lastHit > 5L && !local5_12_md2dc5801a46f46bf) {
               arg0_md2dc5801a46f46bf.broadcastEntityEvent(this, (byte)32);
               this.gameEvent(GameEvent.ENTITY_DAMAGE, arg1_md2dc5801a46f46bf.getEntity());
               this.lastHit = local6_17_md2dc5801a46f46bf;
            } else {
               this.brokenByPlayer(arg0_md2dc5801a46f46bf, arg1_md2dc5801a46f46bf);
               this.showBreakingParticles();
               this.kill(arg0_md2dc5801a46f46bf);
            }

            return true;
         }
      }
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m8a7eddb18c3c5c4d) {
      super.defineSynchedData(arg0_m8a7eddb18c3c5c4d);
      arg0_m8a7eddb18c3c5c4d.define(DATA_CLIENT_FLAGS, (byte)0);
      arg0_m8a7eddb18c3c5c4d.define(DATA_HEAD_POSE, DEFAULT_HEAD_POSE);
      arg0_m8a7eddb18c3c5c4d.define(DATA_BODY_POSE, DEFAULT_BODY_POSE);
      arg0_m8a7eddb18c3c5c4d.define(DATA_LEFT_ARM_POSE, DEFAULT_LEFT_ARM_POSE);
      arg0_m8a7eddb18c3c5c4d.define(DATA_RIGHT_ARM_POSE, DEFAULT_RIGHT_ARM_POSE);
      arg0_m8a7eddb18c3c5c4d.define(DATA_LEFT_LEG_POSE, DEFAULT_LEFT_LEG_POSE);
      arg0_m8a7eddb18c3c5c4d.define(DATA_RIGHT_LEG_POSE, DEFAULT_RIGHT_LEG_POSE);
   }

   private void brokenByAnything(ServerLevel arg0_m9e86728ff75006fd, DamageSource arg1_m9e86728ff75006fd) {
      this.playBrokenSound();
      this.dropAllDeathLoot(arg0_m9e86728ff75006fd, arg1_m9e86728ff75006fd);

      for (int local3_1_m9e86728ff75006fd = 0; local3_1_m9e86728ff75006fd < this.handItems.size(); local3_1_m9e86728ff75006fd++) {
         ItemStack local4_2_m9e86728ff75006fd = this.handItems.get(local3_1_m9e86728ff75006fd);
         if (!local4_2_m9e86728ff75006fd.isEmpty()) {
            Block.popResource(this.level(), this.blockPosition().above(), local4_2_m9e86728ff75006fd);
            this.handItems.set(local3_1_m9e86728ff75006fd, ItemStack.EMPTY);
         }
      }

      for (int local3_5_m9e86728ff75006fd = 0; local3_5_m9e86728ff75006fd < this.armorItems.size(); local3_5_m9e86728ff75006fd++) {
         ItemStack local4_6_m9e86728ff75006fd = this.armorItems.get(local3_5_m9e86728ff75006fd);
         if (!local4_6_m9e86728ff75006fd.isEmpty()) {
            Block.popResource(this.level(), this.blockPosition().above(), local4_6_m9e86728ff75006fd);
            this.armorItems.set(local3_5_m9e86728ff75006fd, ItemStack.EMPTY);
         }
      }
   }

   public Rotations getRightLegPose() {
      return this.rightLegPose;
   }

   @Override
   public boolean canUseSlot(EquipmentSlot arg0_mba74023b3e601725) {
      return arg0_mba74023b3e601725 != EquipmentSlot.BODY && !this.isDisabled(arg0_mba74023b3e601725);
   }

   private byte setBit(byte arg0_m1deef9aedd8b7b8a, int arg1_m1deef9aedd8b7b8a, boolean arg2_m1deef9aedd8b7b8a) {
      if (arg2_m1deef9aedd8b7b8a) {
         arg0_m1deef9aedd8b7b8a = (byte)(arg0_m1deef9aedd8b7b8a | arg1_m1deef9aedd8b7b8a);
      } else {
         arg0_m1deef9aedd8b7b8a = (byte)(arg0_m1deef9aedd8b7b8a & ~arg1_m1deef9aedd8b7b8a);
      }

      return arg0_m1deef9aedd8b7b8a;
   }

   private void setMarker(boolean arg0_maf01ea89e84a72e6) {
      this.entityData.set(DATA_CLIENT_FLAGS, this.setBit(this.entityData.get(DATA_CLIENT_FLAGS), 16, arg0_maf01ea89e84a72e6));
   }

   @Nullable
   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.ARMOR_STAND_BREAK;
   }

   private void setSmall(boolean arg0_m09f96144f62e8c51) {
      this.entityData.set(DATA_CLIENT_FLAGS, this.setBit(this.entityData.get(DATA_CLIENT_FLAGS), 1, arg0_m09f96144f62e8c51));
   }

   @Override
   protected void pushEntities() {
      for (Entity local2_2_m6681d578f1e85ed5 : this.level().getEntities(this, this.getBoundingBox(), RIDABLE_MINECARTS)) {
         if (this.distanceToSqr(local2_2_m6681d578f1e85ed5) <= 0.2) {
            local2_2_m6681d578f1e85ed5.push(this);
         }
      }
   }

   public boolean isMarker() {
      return (this.entityData.get(DATA_CLIENT_FLAGS) & 16) != 0;
   }

   public boolean isSmall() {
      return (this.entityData.get(DATA_CLIENT_FLAGS) & 1) != 0;
   }

   @Override
   public void setItemSlot(EquipmentSlot arg0_m5510046f57474ed6, ItemStack arg1_m5510046f57474ed6) {
      this.verifyEquippedItem(arg1_m5510046f57474ed6);
      switch (arg0_m5510046f57474ed6.getType()) {
         case HAND:
            this.onEquipItem(arg0_m5510046f57474ed6, this.handItems.set(arg0_m5510046f57474ed6.getIndex(), arg1_m5510046f57474ed6), arg1_m5510046f57474ed6);
            break;
         case HUMANOID_ARMOR:
            this.onEquipItem(arg0_m5510046f57474ed6, this.armorItems.set(arg0_m5510046f57474ed6.getIndex(), arg1_m5510046f57474ed6), arg1_m5510046f57474ed6);
      }
   }

   private boolean hasPhysics() {
      return !this.isMarker() && !this.isNoGravity();
   }

   @Override
   public boolean isAffectedByPotions() {
      return false;
   }

   @Override
   public void setYHeadRot(float arg0_m820f7e85ed22c46a) {
      this.yBodyRotO = this.yRotO = arg0_m820f7e85ed22c46a;
      this.yHeadRotO = this.yHeadRot = arg0_m820f7e85ed22c46a;
   }
}
