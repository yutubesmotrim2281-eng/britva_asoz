package net.minecraft.world.entity.projectile;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import java.util.List;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.Unit;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.OminousItemSpawner;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class AbstractArrow extends Projectile {
   private static final double ARROW_BASE_DAMAGE = 2.0;
   private static final int SHAKE_TIME = 7;
   private static final float WATER_INERTIA = 0.6F;
   private static final float INERTIA = 0.99F;
   private static final EntityDataAccessor<Byte> ID_FLAGS = SynchedEntityData.defineId(AbstractArrow.class, EntityDataSerializers.BYTE);
   private static final EntityDataAccessor<Byte> PIERCE_LEVEL = SynchedEntityData.defineId(AbstractArrow.class, EntityDataSerializers.BYTE);
   private static final EntityDataAccessor<Boolean> IN_GROUND = SynchedEntityData.defineId(AbstractArrow.class, EntityDataSerializers.BOOLEAN);
   private static final int FLAG_CRIT = 1;
   private static final int FLAG_NOPHYSICS = 2;
   @Nullable
   private BlockState lastState;
   protected int inGroundTime;
   public AbstractArrow.Pickup pickup = AbstractArrow.Pickup.DISALLOWED;
   public int shakeTime;
   private int life;
   private double baseDamage = 2.0;
   private SoundEvent soundEvent = this.getDefaultHitGroundSoundEvent();
   @Nullable
   private IntOpenHashSet piercingIgnoreEntityIds;
   @Nullable
   private List<Entity> piercedAndKilledEntities;
   private ItemStack pickupItemStack = this.getDefaultPickupItem();
   @Nullable
   private ItemStack firedFromWeapon = null;

   private void resetPiercedEntities() {
      if (this.piercedAndKilledEntities != null) {
         this.piercedAndKilledEntities.clear();
      }

      if (this.piercingIgnoreEntityIds != null) {
         this.piercingIgnoreEntityIds.clear();
      }
   }

   protected ItemStack getPickupItem() {
      return this.pickupItemStack.copy();
   }

   private void applyInertia(float arg0_m3713156abbf816aa) {
      Vec3 local2_1_m3713156abbf816aa = this.getDeltaMovement();
      this.setDeltaMovement(local2_1_m3713156abbf816aa.scale(arg0_m3713156abbf816aa));
   }

   @Override
   public void tick() {
      boolean local1_3_m9288ba3031920de7 = !this.isNoPhysics();
      Vec3 local2_4_m9288ba3031920de7 = this.getDeltaMovement();
      BlockPos local3_5_m9288ba3031920de7 = this.blockPosition();
      BlockState local4_6_m9288ba3031920de7 = this.level().getBlockState(local3_5_m9288ba3031920de7);
      if (!local4_6_m9288ba3031920de7.isAir() && local1_3_m9288ba3031920de7) {
         VoxelShape local5_7_m9288ba3031920de7 = local4_6_m9288ba3031920de7.getCollisionShape(this.level(), local3_5_m9288ba3031920de7);
         if (!local5_7_m9288ba3031920de7.isEmpty()) {
            Vec3 local6_8_m9288ba3031920de7 = this.position();

            for (AABB local8_10_m9288ba3031920de7 : local5_7_m9288ba3031920de7.toAabbs()) {
               if (local8_10_m9288ba3031920de7.move(local3_5_m9288ba3031920de7).contains(local6_8_m9288ba3031920de7)) {
                  this.setInGround(true);
                  break;
               }
            }
         }
      }

      if (this.shakeTime > 0) {
         this.shakeTime--;
      }

      if (this.isInWaterOrRain() || local4_6_m9288ba3031920de7.is(Blocks.POWDER_SNOW)) {
         this.clearFire();
      }

      if (this.isInGround() && local1_3_m9288ba3031920de7) {
         if (!this.level().isClientSide()) {
            if (this.lastState != local4_6_m9288ba3031920de7 && this.shouldFall()) {
               this.startFalling();
            } else {
               this.tickDespawn();
            }
         }

         this.inGroundTime++;
         if (this.isAlive()) {
            this.applyEffectsFromBlocks();
         }
      } else {
         this.inGroundTime = 0;
         Vec3 local5_19_m9288ba3031920de7 = this.position();
         if (this.isInWater()) {
            this.applyInertia(this.getWaterInertia());
            this.addBubbleParticles(local5_19_m9288ba3031920de7);
         }

         if (this.isCritArrow()) {
            for (int local6_21_m9288ba3031920de7 = 0; local6_21_m9288ba3031920de7 < 4; local6_21_m9288ba3031920de7++) {
               this.level()
                  .addParticle(
                     ParticleTypes.CRIT,
                     local5_19_m9288ba3031920de7.x + local2_4_m9288ba3031920de7.x * local6_21_m9288ba3031920de7 / 4.0,
                     local5_19_m9288ba3031920de7.y + local2_4_m9288ba3031920de7.y * local6_21_m9288ba3031920de7 / 4.0,
                     local5_19_m9288ba3031920de7.z + local2_4_m9288ba3031920de7.z * local6_21_m9288ba3031920de7 / 4.0,
                     -local2_4_m9288ba3031920de7.x,
                     -local2_4_m9288ba3031920de7.y + 0.2,
                     -local2_4_m9288ba3031920de7.z
                  );
            }
         }

         float local6_23_m9288ba3031920de7;
         if (!local1_3_m9288ba3031920de7) {
            local6_23_m9288ba3031920de7 = (float)(Mth.atan2(-local2_4_m9288ba3031920de7.x, -local2_4_m9288ba3031920de7.z) * 180.0 / (float) Math.PI);
         } else {
            local6_23_m9288ba3031920de7 = (float)(Mth.atan2(local2_4_m9288ba3031920de7.x, local2_4_m9288ba3031920de7.z) * 180.0 / (float) Math.PI);
         }

         float local7_26_m9288ba3031920de7 = (float)(
            Mth.atan2(local2_4_m9288ba3031920de7.y, local2_4_m9288ba3031920de7.horizontalDistance()) * 180.0 / (float) Math.PI
         );
         this.setXRot(lerpRotation(this.getXRot(), local7_26_m9288ba3031920de7));
         this.setYRot(lerpRotation(this.getYRot(), local6_23_m9288ba3031920de7));
         if (local1_3_m9288ba3031920de7) {
            BlockHitResult local8_27_m9288ba3031920de7 = this.level()
               .clipIncludingBorder(
                  new ClipContext(
                     local5_19_m9288ba3031920de7,
                     local5_19_m9288ba3031920de7.add(local2_4_m9288ba3031920de7),
                     ClipContext.Block.COLLIDER,
                     ClipContext.Fluid.NONE,
                     this
                  )
               );
            this.stepMoveAndHit(local8_27_m9288ba3031920de7);
         } else {
            this.setPos(local5_19_m9288ba3031920de7.add(local2_4_m9288ba3031920de7));
            this.applyEffectsFromBlocks();
         }

         if (!this.isInWater()) {
            this.applyInertia(0.99F);
         }

         if (local1_3_m9288ba3031920de7 && !this.isInGround()) {
            this.applyGravity();
         }

         super.tick();
      }
   }

   protected boolean isInGround() {
      return this.entityData.get(IN_GROUND);
   }

   protected AbstractArrow(
      EntityType<? extends AbstractArrow> arg0_m210af9960fb56fb7,
      LivingEntity arg1_m210af9960fb56fb7,
      Level arg2_m210af9960fb56fb7,
      ItemStack arg3_m210af9960fb56fb7,
      @Nullable ItemStack arg4_m210af9960fb56fb7
   ) {
      this(
         arg0_m210af9960fb56fb7,
         arg1_m210af9960fb56fb7.getX(),
         arg1_m210af9960fb56fb7.getEyeY() - 0.1F,
         arg1_m210af9960fb56fb7.getZ(),
         arg2_m210af9960fb56fb7,
         arg3_m210af9960fb56fb7,
         arg4_m210af9960fb56fb7
      );
      this.setOwner(arg1_m210af9960fb56fb7);
   }

   private void addBubbleParticles(Vec3 arg0_mbc8e4bd30847b3e6) {
      Vec3 local2_1_mbc8e4bd30847b3e6 = this.getDeltaMovement();

      for (int local3_2_mbc8e4bd30847b3e6 = 0; local3_2_mbc8e4bd30847b3e6 < 4; local3_2_mbc8e4bd30847b3e6++) {
         float local4_3_mbc8e4bd30847b3e6 = 0.25F;
         this.level()
            .addParticle(
               ParticleTypes.BUBBLE,
               arg0_mbc8e4bd30847b3e6.x - local2_1_mbc8e4bd30847b3e6.x * 0.25,
               arg0_mbc8e4bd30847b3e6.y - local2_1_mbc8e4bd30847b3e6.y * 0.25,
               arg0_mbc8e4bd30847b3e6.z - local2_1_mbc8e4bd30847b3e6.z * 0.25,
               local2_1_mbc8e4bd30847b3e6.x,
               local2_1_mbc8e4bd30847b3e6.y,
               local2_1_mbc8e4bd30847b3e6.z
            );
      }
   }

   protected final SoundEvent getHitGroundSoundEvent() {
      return this.soundEvent;
   }

   private void setFlag(int arg0_meff54491acddbf37, boolean arg1_meff54491acddbf37) {
      byte local3_1_meff54491acddbf37 = this.entityData.get(ID_FLAGS);
      if (arg1_meff54491acddbf37) {
         this.entityData.set(ID_FLAGS, (byte)(local3_1_meff54491acddbf37 | arg0_meff54491acddbf37));
      } else {
         this.entityData.set(ID_FLAGS, (byte)(local3_1_meff54491acddbf37 & ~arg0_meff54491acddbf37));
      }
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_mfafb4d7cb10fd887) {
      super.readAdditionalSaveData(arg0_mfafb4d7cb10fd887);
      this.life = arg0_mfafb4d7cb10fd887.getShort("life");
      if (arg0_mfafb4d7cb10fd887.contains("inBlockState", 10)) {
         this.lastState = NbtUtils.readBlockState(this.level().holderLookup(Registries.BLOCK), arg0_mfafb4d7cb10fd887.getCompound("inBlockState"));
      }

      this.shakeTime = arg0_mfafb4d7cb10fd887.getByte("shake") & 255;
      this.setInGround(arg0_mfafb4d7cb10fd887.getBoolean("inGround"));
      if (arg0_mfafb4d7cb10fd887.contains("damage", 99)) {
         this.baseDamage = arg0_mfafb4d7cb10fd887.getDouble("damage");
      }

      this.pickup = AbstractArrow.Pickup.byOrdinal(arg0_mfafb4d7cb10fd887.getByte("pickup"));
      this.setCritArrow(arg0_mfafb4d7cb10fd887.getBoolean("crit"));
      this.setPierceLevel(arg0_mfafb4d7cb10fd887.getByte("PierceLevel"));
      if (arg0_mfafb4d7cb10fd887.contains("SoundEvent", 8)) {
         this.soundEvent = BuiltInRegistries.SOUND_EVENT
            .getOptional(ResourceLocation.parse(arg0_mfafb4d7cb10fd887.getString("SoundEvent")))
            .orElse(this.getDefaultHitGroundSoundEvent());
      }

      if (arg0_mfafb4d7cb10fd887.contains("item", 10)) {
         this.setPickupItemStack(ItemStack.parse(this.registryAccess(), arg0_mfafb4d7cb10fd887.getCompound("item")).orElse(this.getDefaultPickupItem()));
      } else {
         this.setPickupItemStack(this.getDefaultPickupItem());
      }

      if (arg0_mfafb4d7cb10fd887.contains("weapon", 10)) {
         this.firedFromWeapon = ItemStack.parse(this.registryAccess(), arg0_mfafb4d7cb10fd887.getCompound("weapon")).orElse(null);
      } else {
         this.firedFromWeapon = null;
      }
   }

   protected SoundEvent getDefaultHitGroundSoundEvent() {
      return SoundEvents.ARROW_HIT;
   }

   @Override
   public ItemStack getWeaponItem() {
      return this.firedFromWeapon;
   }

   @Override
   public void shoot(
      double arg0_me9db75e65d95ae67, double arg1_me9db75e65d95ae67, double arg2_me9db75e65d95ae67, float arg3_me9db75e65d95ae67, float arg4_me9db75e65d95ae67
   ) {
      super.shoot(arg0_me9db75e65d95ae67, arg1_me9db75e65d95ae67, arg2_me9db75e65d95ae67, arg3_me9db75e65d95ae67, arg4_me9db75e65d95ae67);
      this.life = 0;
   }

   public void setBaseDamageFromMob(float arg0_me1034b033d67f72d) {
      this.setBaseDamage(arg0_me1034b033d67f72d * 2.0F + this.random.triangle(this.level().getDifficulty().getId() * 0.11, 0.57425));
   }

   protected AbstractArrow(
      EntityType<? extends AbstractArrow> arg0_m0dbea5e5e78bb53c,
      double arg1_m0dbea5e5e78bb53c,
      double arg2_m0dbea5e5e78bb53c,
      double arg3_m0dbea5e5e78bb53c,
      Level arg4_m0dbea5e5e78bb53c,
      ItemStack arg5_m0dbea5e5e78bb53c,
      @Nullable ItemStack arg6_m0dbea5e5e78bb53c
   ) {
      this(arg0_m0dbea5e5e78bb53c, arg4_m0dbea5e5e78bb53c);
      this.pickupItemStack = arg5_m0dbea5e5e78bb53c.copy();
      this.setCustomName(arg5_m0dbea5e5e78bb53c.get(DataComponents.CUSTOM_NAME));
      Unit local11_1_m0dbea5e5e78bb53c = arg5_m0dbea5e5e78bb53c.remove(DataComponents.INTANGIBLE_PROJECTILE);
      if (local11_1_m0dbea5e5e78bb53c != null) {
         this.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
      }

      this.setPos(arg1_m0dbea5e5e78bb53c, arg2_m0dbea5e5e78bb53c, arg3_m0dbea5e5e78bb53c);
      if (arg6_m0dbea5e5e78bb53c != null && arg4_m0dbea5e5e78bb53c instanceof ServerLevel local12_3_m0dbea5e5e78bb53c) {
         if (arg6_m0dbea5e5e78bb53c.isEmpty()) {
            throw new IllegalArgumentException("Invalid weapon firing an arrow");
         }

         this.firedFromWeapon = arg6_m0dbea5e5e78bb53c.copy();
         int local13_5_m0dbea5e5e78bb53c = EnchantmentHelper.getPiercingCount(local12_3_m0dbea5e5e78bb53c, arg6_m0dbea5e5e78bb53c, this.pickupItemStack);
         if (local13_5_m0dbea5e5e78bb53c > 0) {
            this.setPierceLevel((byte)local13_5_m0dbea5e5e78bb53c);
         }
      }
   }

   @Override
   public void lerpMotion(double arg0_m385861ca117d20af, double arg1_m385861ca117d20af, double arg2_m385861ca117d20af) {
      super.lerpMotion(arg0_m385861ca117d20af, arg1_m385861ca117d20af, arg2_m385861ca117d20af);
      this.life = 0;
      if (this.isInGround() && Mth.lengthSquared(arg0_m385861ca117d20af, arg1_m385861ca117d20af, arg2_m385861ca117d20af) > 0.0) {
         this.setInGround(false);
      }
   }

   protected boolean tryPickup(Player arg0_m778997776b2d2feb) {
      return switch (this.pickup) {
         case DISALLOWED -> false;
         case ALLOWED -> arg0_m778997776b2d2feb.getInventory().add(this.getPickupItem());
         case CREATIVE_ONLY -> arg0_m778997776b2d2feb.hasInfiniteMaterials();
      };
   }

   @Override
   public void onInsideBubbleColumn(boolean arg0_m36647fd90e9d32c2) {
      if (!this.isInGround()) {
         super.onInsideBubbleColumn(arg0_m36647fd90e9d32c2);
      }
   }

   @Nullable
   protected EntityHitResult findHitEntity(Vec3 arg0_m9e649e17193e9b06, Vec3 arg1_m9e649e17193e9b06) {
      return ProjectileUtil.getEntityHitResult(
         this.level(),
         this,
         arg0_m9e649e17193e9b06,
         arg1_m9e649e17193e9b06,
         this.getBoundingBox().expandTowards(this.getDeltaMovement()).inflate(1.0),
         this::canHitEntity
      );
   }

   protected void setInGround(boolean arg0_mb0fb031ac818c0fc) {
      this.entityData.set(IN_GROUND, arg0_mb0fb031ac818c0fc);
   }

   public boolean isCritArrow() {
      byte local1_1_m2bcc25f8e3e249e0 = this.entityData.get(ID_FLAGS);
      return (local1_1_m2bcc25f8e3e249e0 & 1) != 0;
   }

   public byte getPierceLevel() {
      return this.entityData.get(PIERCE_LEVEL);
   }

   @Override
   protected void onHitBlock(BlockHitResult arg0_m318b72e30ca21e25) {
      this.lastState = this.level().getBlockState(arg0_m318b72e30ca21e25.getBlockPos());
      super.onHitBlock(arg0_m318b72e30ca21e25);
      ItemStack local2_1_m318b72e30ca21e25 = this.getWeaponItem();
      if (this.level() instanceof ServerLevel local3_2_m318b72e30ca21e25 && local2_1_m318b72e30ca21e25 != null) {
         this.hitBlockEnchantmentEffects(local3_2_m318b72e30ca21e25, arg0_m318b72e30ca21e25, local2_1_m318b72e30ca21e25);
      }

      Vec3 local3_4_m318b72e30ca21e25 = this.getDeltaMovement();
      Vec3 local4_5_m318b72e30ca21e25 = new Vec3(
         Math.signum(local3_4_m318b72e30ca21e25.x), Math.signum(local3_4_m318b72e30ca21e25.y), Math.signum(local3_4_m318b72e30ca21e25.z)
      );
      Vec3 local5_6_m318b72e30ca21e25 = local4_5_m318b72e30ca21e25.scale(0.05F);
      this.setPos(this.position().subtract(local5_6_m318b72e30ca21e25));
      this.setDeltaMovement(Vec3.ZERO);
      this.playSound(this.getHitGroundSoundEvent(), 1.0F, 1.2F / (this.random.nextFloat() * 0.2F + 0.9F));
      this.setInGround(true);
      this.shakeTime = 7;
      this.setCritArrow(false);
      this.setPierceLevel((byte)0);
      this.setSoundEvent(SoundEvents.ARROW_HIT);
      this.resetPiercedEntities();
   }

   @Override
   protected double getDefaultGravity() {
      return 0.05;
   }

   protected void doKnockback(LivingEntity arg0_mb5a79ddf99643d0c, DamageSource arg1_mb5a79ddf99643d0c) {
      double local3_4_mb5a79ddf99643d0c = this.firedFromWeapon != null && this.level() instanceof ServerLevel local5_1_mb5a79ddf99643d0c
         ? EnchantmentHelper.modifyKnockback(local5_1_mb5a79ddf99643d0c, this.firedFromWeapon, arg0_mb5a79ddf99643d0c, arg1_mb5a79ddf99643d0c, 0.0F)
         : 0.0F;
      if (local3_4_mb5a79ddf99643d0c > 0.0) {
         double local5_5_mb5a79ddf99643d0c = Math.max(0.0, 1.0 - arg0_mb5a79ddf99643d0c.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
         Vec3 local7_6_mb5a79ddf99643d0c = this.getDeltaMovement()
            .multiply(1.0, 0.0, 1.0)
            .normalize()
            .scale(local3_4_mb5a79ddf99643d0c * 0.6 * local5_5_mb5a79ddf99643d0c);
         if (local7_6_mb5a79ddf99643d0c.lengthSqr() > 0.0) {
            arg0_mb5a79ddf99643d0c.push(local7_6_mb5a79ddf99643d0c.x, 0.1, local7_6_mb5a79ddf99643d0c.z);
         }
      }
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m57428cd2639421b0) {
      arg0_m57428cd2639421b0.define(ID_FLAGS, (byte)0);
      arg0_m57428cd2639421b0.define(PIERCE_LEVEL, (byte)0);
      arg0_m57428cd2639421b0.define(IN_GROUND, false);
   }

   protected abstract ItemStack getDefaultPickupItem();

   protected void tickDespawn() {
      this.life++;
      if (this.life >= 1200) {
         this.discard();
      }
   }

   @Override
   protected void onHitEntity(EntityHitResult arg0_m726a41a18194f2a0) {
      super.onHitEntity(arg0_m726a41a18194f2a0);
      Entity local2_1_m726a41a18194f2a0 = arg0_m726a41a18194f2a0.getEntity();
      float local3_2_m726a41a18194f2a0 = (float)this.getDeltaMovement().length();
      double local4_3_m726a41a18194f2a0 = this.baseDamage;
      Entity local6_4_m726a41a18194f2a0 = this.getOwner();
      DamageSource local7_7_m726a41a18194f2a0 = this.damageSources().arrow(this, local6_4_m726a41a18194f2a0 != null ? local6_4_m726a41a18194f2a0 : this);
      if (this.getWeaponItem() != null && this.level() instanceof ServerLevel local8_8_m726a41a18194f2a0) {
         local4_3_m726a41a18194f2a0 = EnchantmentHelper.modifyDamage(
            local8_8_m726a41a18194f2a0, this.getWeaponItem(), local2_1_m726a41a18194f2a0, local7_7_m726a41a18194f2a0, (float)local4_3_m726a41a18194f2a0
         );
      }

      int local8_10_m726a41a18194f2a0 = Mth.ceil(Mth.clamp(local3_2_m726a41a18194f2a0 * local4_3_m726a41a18194f2a0, 0.0, 2.147483647E9));
      if (this.getPierceLevel() > 0) {
         if (this.piercingIgnoreEntityIds == null) {
            this.piercingIgnoreEntityIds = new IntOpenHashSet(5);
         }

         if (this.piercedAndKilledEntities == null) {
            this.piercedAndKilledEntities = Lists.newArrayListWithCapacity(5);
         }

         if (this.piercingIgnoreEntityIds.size() >= this.getPierceLevel() + 1) {
            this.discard();
            return;
         }

         this.piercingIgnoreEntityIds.add(local2_1_m726a41a18194f2a0.getId());
      }

      if (this.isCritArrow()) {
         long local9_15_m726a41a18194f2a0 = this.random.nextInt(local8_10_m726a41a18194f2a0 / 2 + 2);
         local8_10_m726a41a18194f2a0 = (int)Math.min(local9_15_m726a41a18194f2a0 + local8_10_m726a41a18194f2a0, 2147483647L);
      }

      if (local6_4_m726a41a18194f2a0 instanceof LivingEntity local9_17_m726a41a18194f2a0) {
         local9_17_m726a41a18194f2a0.setLastHurtMob(local2_1_m726a41a18194f2a0);
      }

      boolean local9_21_m726a41a18194f2a0 = local2_1_m726a41a18194f2a0.getType() == EntityType.ENDERMAN;
      int local10_22_m726a41a18194f2a0 = local2_1_m726a41a18194f2a0.getRemainingFireTicks();
      if (this.isOnFire() && !local9_21_m726a41a18194f2a0) {
         local2_1_m726a41a18194f2a0.igniteForSeconds(5.0F);
      }

      if (local2_1_m726a41a18194f2a0.hurtOrSimulate(local7_7_m726a41a18194f2a0, local8_10_m726a41a18194f2a0)) {
         if (local9_21_m726a41a18194f2a0) {
            return;
         }

         if (local2_1_m726a41a18194f2a0 instanceof LivingEntity local11_25_m726a41a18194f2a0) {
            if (!this.level().isClientSide && this.getPierceLevel() <= 0) {
               local11_25_m726a41a18194f2a0.setArrowCount(local11_25_m726a41a18194f2a0.getArrowCount() + 1);
            }

            this.doKnockback(local11_25_m726a41a18194f2a0, local7_7_m726a41a18194f2a0);
            if (this.level() instanceof ServerLevel local12_27_m726a41a18194f2a0) {
               EnchantmentHelper.doPostAttackEffectsWithItemSource(
                  local12_27_m726a41a18194f2a0, local11_25_m726a41a18194f2a0, local7_7_m726a41a18194f2a0, this.getWeaponItem()
               );
            }

            this.doPostHurtEffects(local11_25_m726a41a18194f2a0);
            if (local11_25_m726a41a18194f2a0 != local6_4_m726a41a18194f2a0
               && local11_25_m726a41a18194f2a0 instanceof Player
               && local6_4_m726a41a18194f2a0 instanceof ServerPlayer
               && !this.isSilent()) {
               ((ServerPlayer)local6_4_m726a41a18194f2a0).connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.ARROW_HIT_PLAYER, 0.0F));
            }

            if (!local2_1_m726a41a18194f2a0.isAlive() && this.piercedAndKilledEntities != null) {
               this.piercedAndKilledEntities.add(local11_25_m726a41a18194f2a0);
            }

            if (!this.level().isClientSide && local6_4_m726a41a18194f2a0 instanceof ServerPlayer local12_31_m726a41a18194f2a0) {
               if (this.piercedAndKilledEntities != null) {
                  CriteriaTriggers.KILLED_BY_ARROW.trigger(local12_31_m726a41a18194f2a0, this.piercedAndKilledEntities, this.firedFromWeapon);
               } else if (!local2_1_m726a41a18194f2a0.isAlive()) {
                  CriteriaTriggers.KILLED_BY_ARROW.trigger(local12_31_m726a41a18194f2a0, List.of(local2_1_m726a41a18194f2a0), this.firedFromWeapon);
               }
            }
         }

         this.playSound(this.soundEvent, 1.0F, 1.2F / (this.random.nextFloat() * 0.2F + 0.9F));
         if (this.getPierceLevel() <= 0) {
            this.discard();
         }
      } else {
         local2_1_m726a41a18194f2a0.setRemainingFireTicks(local10_22_m726a41a18194f2a0);
         this.deflect(ProjectileDeflection.REVERSE, local2_1_m726a41a18194f2a0, this.getOwner(), false);
         this.setDeltaMovement(this.getDeltaMovement().scale(0.2));
         if (this.level() instanceof ServerLevel local11_35_m726a41a18194f2a0 && this.getDeltaMovement().lengthSqr() < 1.0E-7) {
            if (this.pickup == AbstractArrow.Pickup.ALLOWED) {
               this.spawnAtLocation(local11_35_m726a41a18194f2a0, this.getPickupItem(), (float)0.1F);
            }

            this.discard();
         }
      }
   }

   protected float getWaterInertia() {
      return 0.6F;
   }

   public boolean isNoPhysics() {
      return !this.level().isClientSide ? this.noPhysics : (this.entityData.get(ID_FLAGS) & 2) != 0;
   }

   @Override
   public boolean isPickable() {
      return super.isPickable() && !this.isInGround();
   }

   @Override
   public boolean shouldRenderAtSqrDistance(double arg0_ma6834fd9c3fae372) {
      double local3_1_ma6834fd9c3fae372 = this.getBoundingBox().getSize() * 10.0;
      if (Double.isNaN(local3_1_ma6834fd9c3fae372)) {
         local3_1_ma6834fd9c3fae372 = 1.0;
      }

      local3_1_ma6834fd9c3fae372 *= 64.0 * getViewScale();
      return arg0_ma6834fd9c3fae372 < local3_1_ma6834fd9c3fae372 * local3_1_ma6834fd9c3fae372;
   }

   private void setPierceLevel(byte arg0_m1435cbc13b7a7ffa) {
      this.entityData.set(PIERCE_LEVEL, arg0_m1435cbc13b7a7ffa);
   }

   private void stepMoveAndHit(BlockHitResult arg0_mbc8428fb81754a0b) {
      while (this.isAlive()) {
         Vec3 local2_1_mbc8428fb81754a0b = this.position();
         EntityHitResult local3_2_mbc8428fb81754a0b = this.findHitEntity(local2_1_mbc8428fb81754a0b, arg0_mbc8428fb81754a0b.getLocation());
         Vec3 local4_3_mbc8428fb81754a0b = Objects.requireNonNullElse(local3_2_mbc8428fb81754a0b, arg0_mbc8428fb81754a0b).getLocation();
         this.setPos(local4_3_mbc8428fb81754a0b);
         this.applyEffectsFromBlocks(local2_1_mbc8428fb81754a0b, local4_3_mbc8428fb81754a0b);
         if (this.portalProcess != null && this.portalProcess.isInsidePortalThisTick()) {
            this.handlePortal();
         }

         if (local3_2_mbc8428fb81754a0b == null) {
            if (this.isAlive() && arg0_mbc8428fb81754a0b.getType() != HitResult.Type.MISS) {
               this.hitTargetOrDeflectSelf(arg0_mbc8428fb81754a0b);
               this.hasImpulse = true;
            }
            break;
         } else if (this.isAlive() && !this.noPhysics) {
            ProjectileDeflection local5_6_mbc8428fb81754a0b = this.hitTargetOrDeflectSelf(local3_2_mbc8428fb81754a0b);
            this.hasImpulse = true;
            if (this.getPierceLevel() > 0 && local5_6_mbc8428fb81754a0b == ProjectileDeflection.NONE) {
               continue;
            }
            break;
         }
      }
   }

   public void setBaseDamage(double arg0_m2634827b12dddbff) {
      this.baseDamage = arg0_m2634827b12dddbff;
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> arg0_md8f2a8080c66a4d6) {
      super.onSyncedDataUpdated(arg0_md8f2a8080c66a4d6);
      if (!this.firstTick && this.shakeTime <= 0 && arg0_md8f2a8080c66a4d6.equals(IN_GROUND) && this.isInGround()) {
         this.shakeTime = 7;
      }
   }

   public void setNoPhysics(boolean arg0_m551c1b9a7c44238a) {
      this.noPhysics = arg0_m551c1b9a7c44238a;
      this.setFlag(2, arg0_m551c1b9a7c44238a);
   }

   protected void setPickupItemStack(ItemStack arg0_m3e2ed6562fbf343c) {
      if (!arg0_m3e2ed6562fbf343c.isEmpty()) {
         this.pickupItemStack = arg0_m3e2ed6562fbf343c;
      } else {
         this.pickupItemStack = this.getDefaultPickupItem();
      }
   }

   @Override
   public void setOwner(@Nullable Entity arg0_m158cfdef25975ffb) {
      super.setOwner(arg0_m158cfdef25975ffb);

      this.pickup = switch (arg0_m158cfdef25975ffb) {
         case Player local4_3_m158cfdef25975ffb when this.pickup == AbstractArrow.Pickup.DISALLOWED -> AbstractArrow.Pickup.ALLOWED;
         case OminousItemSpawner local5_6_m158cfdef25975ffb -> AbstractArrow.Pickup.DISALLOWED;
         case null, default -> this.pickup;
      };
   }

   @Override
   protected void onItemBreak(Item arg0_mebac8253692e5ecf) {
      this.firedFromWeapon = null;
   }

   @Override
   public void playerTouch(Player arg0_mbc3f5c6683185652) {
      if (!this.level().isClientSide && (this.isInGround() || this.isNoPhysics()) && this.shakeTime <= 0 && this.tryPickup(arg0_mbc3f5c6683185652)) {
         arg0_mbc3f5c6683185652.take(this, 1);
         this.discard();
      }
   }

   protected AbstractArrow(EntityType<? extends AbstractArrow> arg0_m28b55f44437c6751, Level arg1_m28b55f44437c6751) {
      super(arg0_m28b55f44437c6751, arg1_m28b55f44437c6751);
   }

   protected void hitBlockEnchantmentEffects(ServerLevel arg0_md97bb831735dbfaf, BlockHitResult arg1_md97bb831735dbfaf, ItemStack arg2_md97bb831735dbfaf) {
      Vec3 local4_1_md97bb831735dbfaf = arg1_md97bb831735dbfaf.getBlockPos().clampLocationWithin(arg1_md97bb831735dbfaf.getLocation());
      EnchantmentHelper.onHitBlock(
         arg0_md97bb831735dbfaf,
         arg2_md97bb831735dbfaf,
         this.getOwner() instanceof LivingEntity local5_2_md97bb831735dbfaf ? local5_2_md97bb831735dbfaf : null,
         this,
         null,
         local4_1_md97bb831735dbfaf,
         arg0_md97bb831735dbfaf.getBlockState(arg1_md97bb831735dbfaf.getBlockPos()),
         arg0_m886340c211515e83 -> this.firedFromWeapon = null
      );
   }

   @Override
   public SlotAccess getSlot(int arg0_m44bb44202c770a7f) {
      return arg0_m44bb44202c770a7f == 0 ? SlotAccess.of(this::getPickupItemStackOrigin, this::setPickupItemStack) : super.getSlot(arg0_m44bb44202c770a7f);
   }

   @Override
   public void lerpTo(
      double arg0_m56ef19f7936cf0da,
      double arg1_m56ef19f7936cf0da,
      double arg2_m56ef19f7936cf0da,
      float arg3_m56ef19f7936cf0da,
      float arg4_m56ef19f7936cf0da,
      int arg5_m56ef19f7936cf0da
   ) {
      this.setPos(arg0_m56ef19f7936cf0da, arg1_m56ef19f7936cf0da, arg2_m56ef19f7936cf0da);
      this.setRot(arg3_m56ef19f7936cf0da, arg4_m56ef19f7936cf0da);
   }

   private boolean shouldFall() {
      return this.isInGround() && this.level().noCollision(new AABB(this.position(), this.position()).inflate(0.06));
   }

   private void startFalling() {
      this.setInGround(false);
      Vec3 local1_1_mada7700e56a5f366 = this.getDeltaMovement();
      this.setDeltaMovement(local1_1_mada7700e56a5f366.multiply(this.random.nextFloat() * 0.2F, this.random.nextFloat() * 0.2F, this.random.nextFloat() * 0.2F));
      this.life = 0;
   }

   @Override
   public void move(MoverType arg0_m2cdb9880c469278b, Vec3 arg1_m2cdb9880c469278b) {
      super.move(arg0_m2cdb9880c469278b, arg1_m2cdb9880c469278b);
      if (arg0_m2cdb9880c469278b != MoverType.SELF && this.shouldFall()) {
         this.startFalling();
      }
   }

   public ItemStack getPickupItemStackOrigin() {
      return this.pickupItemStack;
   }

   @Override
   protected boolean shouldBounceOnWorldBorder() {
      return true;
   }

   public double getBaseDamage() {
      return this.baseDamage;
   }

   @Override
   protected boolean canHitEntity(Entity arg0_m6fc6bb827ae17600) {
      return arg0_m6fc6bb827ae17600 instanceof Player
            && this.getOwner() instanceof Player local2_1_m6fc6bb827ae17600
            && !local2_1_m6fc6bb827ae17600.canHarmPlayer((Player)arg0_m6fc6bb827ae17600)
         ? false
         : super.canHitEntity(arg0_m6fc6bb827ae17600)
            && (this.piercingIgnoreEntityIds == null || !this.piercingIgnoreEntityIds.contains(arg0_m6fc6bb827ae17600.getId()));
   }

   @Override
   protected Entity.MovementEmission getMovementEmission() {
      return Entity.MovementEmission.NONE;
   }

   public void setSoundEvent(SoundEvent arg0_m9b5a9eff066eb95e) {
      this.soundEvent = arg0_m9b5a9eff066eb95e;
   }

   protected void doPostHurtEffects(LivingEntity arg0_m34490731dadb805a) {
   }

   @Override
   public void push(double arg0_m3ad788a4b181b66a, double arg1_m3ad788a4b181b66a, double arg2_m3ad788a4b181b66a) {
      if (!this.isInGround()) {
         super.push(arg0_m3ad788a4b181b66a, arg1_m3ad788a4b181b66a, arg2_m3ad788a4b181b66a);
      }
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_mc5f780281445e982) {
      super.addAdditionalSaveData(arg0_mc5f780281445e982);
      arg0_mc5f780281445e982.putShort("life", (short)this.life);
      if (this.lastState != null) {
         arg0_mc5f780281445e982.put("inBlockState", NbtUtils.writeBlockState(this.lastState));
      }

      arg0_mc5f780281445e982.putByte("shake", (byte)this.shakeTime);
      arg0_mc5f780281445e982.putBoolean("inGround", this.isInGround());
      arg0_mc5f780281445e982.putByte("pickup", (byte)this.pickup.ordinal());
      arg0_mc5f780281445e982.putDouble("damage", this.baseDamage);
      arg0_mc5f780281445e982.putBoolean("crit", this.isCritArrow());
      arg0_mc5f780281445e982.putByte("PierceLevel", this.getPierceLevel());
      arg0_mc5f780281445e982.putString("SoundEvent", BuiltInRegistries.SOUND_EVENT.getKey(this.soundEvent).toString());
      arg0_mc5f780281445e982.put("item", this.pickupItemStack.save(this.registryAccess()));
      if (this.firedFromWeapon != null) {
         arg0_mc5f780281445e982.put("weapon", this.firedFromWeapon.save(this.registryAccess(), new CompoundTag()));
      }
   }

   public void setCritArrow(boolean arg0_m40407b4e25442426) {
      this.setFlag(1, arg0_m40407b4e25442426);
   }

   @Override
   public boolean isAttackable() {
      return this.getType().is(EntityTypeTags.REDIRECTABLE_PROJECTILE);
   }

   public enum Pickup {
      DISALLOWED,
      ALLOWED,
      CREATIVE_ONLY;

      public static AbstractArrow.Pickup byOrdinal(int arg0_m2397fd6599822e33) {
         if (arg0_m2397fd6599822e33 < 0 || arg0_m2397fd6599822e33 > values().length) {
            arg0_m2397fd6599822e33 = 0;
         }

         return values()[arg0_m2397fd6599822e33];
      }
   }
}
