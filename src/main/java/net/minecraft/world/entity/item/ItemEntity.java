package net.minecraft.world.entity.item;

import java.util.Objects;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

public class ItemEntity extends Entity implements TraceableEntity {
   private static final EntityDataAccessor<ItemStack> DATA_ITEM = SynchedEntityData.defineId(ItemEntity.class, EntityDataSerializers.ITEM_STACK);
   private static final float FLOAT_HEIGHT = 0.1F;
   public static final float EYE_HEIGHT = 0.2125F;
   private static final int LIFETIME = 6000;
   private static final int INFINITE_PICKUP_DELAY = 32767;
   private static final int INFINITE_LIFETIME = -32768;
   private int age;
   private int pickupDelay;
   private int health = 5;
   @Nullable
   private UUID thrower;
   @Nullable
   private Entity cachedThrower;
   @Nullable
   private UUID target;
   public final float bobOffs;

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m5780f0a98b97cb3f) {
      this.health = arg0_m5780f0a98b97cb3f.getShort("Health");
      this.age = arg0_m5780f0a98b97cb3f.getShort("Age");
      if (arg0_m5780f0a98b97cb3f.contains("PickupDelay")) {
         this.pickupDelay = arg0_m5780f0a98b97cb3f.getShort("PickupDelay");
      }

      if (arg0_m5780f0a98b97cb3f.hasUUID("Owner")) {
         this.target = arg0_m5780f0a98b97cb3f.getUUID("Owner");
      }

      if (arg0_m5780f0a98b97cb3f.hasUUID("Thrower")) {
         this.thrower = arg0_m5780f0a98b97cb3f.getUUID("Thrower");
         this.cachedThrower = null;
      }

      if (arg0_m5780f0a98b97cb3f.contains("Item", 10)) {
         CompoundTag local2_4_m5780f0a98b97cb3f = arg0_m5780f0a98b97cb3f.getCompound("Item");
         this.setItem(ItemStack.parse(this.registryAccess(), local2_4_m5780f0a98b97cb3f).orElse(ItemStack.EMPTY));
      } else {
         this.setItem(ItemStack.EMPTY);
      }

      if (this.getItem().isEmpty()) {
         this.discard();
      }
   }

   @Override
   public boolean ignoreExplosion(Explosion arg0_m1aec3fa3dd5b1b31) {
      return arg0_m1aec3fa3dd5b1b31.shouldAffectBlocklikeEntities() ? super.ignoreExplosion(arg0_m1aec3fa3dd5b1b31) : true;
   }

   public void setTarget(@Nullable UUID arg0_m117b0d3095dccc1d) {
      this.target = arg0_m117b0d3095dccc1d;
   }

   private static void merge(ItemEntity arg0_m43b2b6a5b0c19fb9, ItemStack arg1_m43b2b6a5b0c19fb9, ItemStack arg2_m43b2b6a5b0c19fb9) {
      ItemStack local3_1_m43b2b6a5b0c19fb9 = merge(arg1_m43b2b6a5b0c19fb9, arg2_m43b2b6a5b0c19fb9, 64);
      arg0_m43b2b6a5b0c19fb9.setItem(local3_1_m43b2b6a5b0c19fb9);
   }

   @Override
   public boolean fireImmune() {
      return !this.getItem().canBeHurtBy(this.damageSources().inFire()) || super.fireImmune();
   }

   public int getAge() {
      return this.age;
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_mb9005b6ca9c78381) {
      arg0_mb9005b6ca9c78381.putShort("Health", (short)this.health);
      arg0_mb9005b6ca9c78381.putShort("Age", (short)this.age);
      arg0_mb9005b6ca9c78381.putShort("PickupDelay", (short)this.pickupDelay);
      if (this.thrower != null) {
         arg0_mb9005b6ca9c78381.putUUID("Thrower", this.thrower);
      }

      if (this.target != null) {
         arg0_mb9005b6ca9c78381.putUUID("Owner", this.target);
      }

      if (!this.getItem().isEmpty()) {
         arg0_mb9005b6ca9c78381.put("Item", this.getItem().save(this.registryAccess()));
      }
   }

   public void setItem(ItemStack arg0_m0a10198cea55a582) {
      this.getEntityData().set(DATA_ITEM, arg0_m0a10198cea55a582);
   }

   @Nullable
   @Override
   public Entity getOwner() {
      if (this.cachedThrower != null && !this.cachedThrower.isRemoved()) {
         return this.cachedThrower;
      } else if (this.thrower != null && this.level() instanceof ServerLevel local1_2_m735463dbc5a916bd) {
         this.cachedThrower = local1_2_m735463dbc5a916bd.getEntity(this.thrower);
         return this.cachedThrower;
      } else {
         return null;
      }
   }

   public void setExtendedLifetime() {
      this.age = -6000;
   }

   @Override
   public SoundSource getSoundSource() {
      return SoundSource.AMBIENT;
   }

   @Override
   protected Entity.MovementEmission getMovementEmission() {
      return Entity.MovementEmission.NONE;
   }

   public ItemEntity(
      Level arg0_md620a92bc31eb5b3,
      double arg1_md620a92bc31eb5b3,
      double arg2_md620a92bc31eb5b3,
      double arg3_md620a92bc31eb5b3,
      ItemStack arg4_md620a92bc31eb5b3,
      double arg5_md620a92bc31eb5b3,
      double arg6_md620a92bc31eb5b3,
      double arg7_md620a92bc31eb5b3
   ) {
      this(EntityType.ITEM, arg0_md620a92bc31eb5b3);
      this.setPos(arg1_md620a92bc31eb5b3, arg2_md620a92bc31eb5b3, arg3_md620a92bc31eb5b3);
      this.setDeltaMovement(arg5_md620a92bc31eb5b3, arg6_md620a92bc31eb5b3, arg7_md620a92bc31eb5b3);
      this.setItem(arg4_md620a92bc31eb5b3);
   }

   public static float getSpin(float arg0_me0a717b5c8aaa2c4, float arg1_me0a717b5c8aaa2c4) {
      return arg0_me0a717b5c8aaa2c4 / 20.0F + arg1_me0a717b5c8aaa2c4;
   }

   public static ItemStack merge(ItemStack arg0_m50623434c4568ce6, ItemStack arg1_m50623434c4568ce6, int arg2_m50623434c4568ce6) {
      int local3_1_m50623434c4568ce6 = Math.min(
         Math.min(arg0_m50623434c4568ce6.getMaxStackSize(), arg2_m50623434c4568ce6) - arg0_m50623434c4568ce6.getCount(), arg1_m50623434c4568ce6.getCount()
      );
      ItemStack local4_2_m50623434c4568ce6 = arg0_m50623434c4568ce6.copyWithCount(arg0_m50623434c4568ce6.getCount() + local3_1_m50623434c4568ce6);
      arg1_m50623434c4568ce6.shrink(local3_1_m50623434c4568ce6);
      return local4_2_m50623434c4568ce6;
   }

   private void setFluidMovement(double arg0_mdabb008cbbfa5079) {
      Vec3 local3_1_mdabb008cbbfa5079 = this.getDeltaMovement();
      this.setDeltaMovement(
         local3_1_mdabb008cbbfa5079.x * arg0_mdabb008cbbfa5079,
         local3_1_mdabb008cbbfa5079.y + (local3_1_mdabb008cbbfa5079.y < 0.06F ? 5.0E-4F : 0.0F),
         local3_1_mdabb008cbbfa5079.z * arg0_mdabb008cbbfa5079
      );
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m76cf3b569a2041e9) {
      arg0_m76cf3b569a2041e9.define(DATA_ITEM, ItemStack.EMPTY);
   }

   public ItemEntity(EntityType<? extends ItemEntity> arg0_m9fe1771e65fff432, Level arg1_m9fe1771e65fff432) {
      super(arg0_m9fe1771e65fff432, arg1_m9fe1771e65fff432);
      this.bobOffs = this.random.nextFloat() * (float) Math.PI * 2.0F;
      this.setYRot(this.random.nextFloat() * 360.0F);
   }

   @Override
   public SlotAccess getSlot(int arg0_m289f6455b3867765) {
      return arg0_m289f6455b3867765 == 0 ? SlotAccess.of(this::getItem, this::setItem) : super.getSlot(arg0_m289f6455b3867765);
   }

   @Override
   protected double getDefaultGravity() {
      return 0.04;
   }

   public void setThrower(Entity arg0_m1c07b629021407be) {
      this.thrower = arg0_m1c07b629021407be.getUUID();
      this.cachedThrower = arg0_m1c07b629021407be;
   }

   private boolean isMergable() {
      ItemStack local1_1_m0a07256ec70fb51a = this.getItem();
      return this.isAlive()
         && this.pickupDelay != 32767
         && this.age != -32768
         && this.age < 6000
         && local1_1_m0a07256ec70fb51a.getCount() < local1_1_m0a07256ec70fb51a.getMaxStackSize();
   }

   @Override
   protected boolean shouldPlayLavaHurtSound() {
      return this.health <= 0 ? true : this.tickCount % 10 == 0;
   }

   public void setNeverPickUp() {
      this.pickupDelay = 32767;
   }

   @Nullable
   @Override
   public Entity teleport(TeleportTransition arg0_m9293c18b40df67ac) {
      Entity local2_1_m9293c18b40df67ac = super.teleport(arg0_m9293c18b40df67ac);
      if (!this.level().isClientSide && local2_1_m9293c18b40df67ac instanceof ItemEntity local3_2_m9293c18b40df67ac) {
         local3_2_m9293c18b40df67ac.mergeWithNeighbours();
      }

      return local2_1_m9293c18b40df67ac;
   }

   public ItemStack getItem() {
      return this.getEntityData().get(DATA_ITEM);
   }

   public ItemEntity(
      Level arg0_m5f6533662956e5c5,
      double arg1_m5f6533662956e5c5,
      double arg2_m5f6533662956e5c5,
      double arg3_m5f6533662956e5c5,
      ItemStack arg4_m5f6533662956e5c5
   ) {
      this(
         arg0_m5f6533662956e5c5,
         arg1_m5f6533662956e5c5,
         arg2_m5f6533662956e5c5,
         arg3_m5f6533662956e5c5,
         arg4_m5f6533662956e5c5,
         arg0_m5f6533662956e5c5.random.nextDouble() * 0.2 - 0.1,
         0.2,
         arg0_m5f6533662956e5c5.random.nextDouble() * 0.2 - 0.1
      );
   }

   private ItemEntity(ItemEntity arg0_m3f7d202dc1d3773b) {
      super(arg0_m3f7d202dc1d3773b.getType(), arg0_m3f7d202dc1d3773b.level());
      this.setItem(arg0_m3f7d202dc1d3773b.getItem().copy());
      this.copyPosition(arg0_m3f7d202dc1d3773b);
      this.age = arg0_m3f7d202dc1d3773b.age;
      this.bobOffs = arg0_m3f7d202dc1d3773b.bobOffs;
   }

   public ItemEntity copy() {
      return new ItemEntity(this);
   }

   public void setPickUpDelay(int arg0_md806cc184af6a6e4) {
      this.pickupDelay = arg0_md806cc184af6a6e4;
   }

   @Override
   public void playerTouch(Player arg0_m282e41ea9642bb19) {
      if (!this.level().isClientSide) {
         ItemStack local2_1_m282e41ea9642bb19 = this.getItem();
         Item local3_2_m282e41ea9642bb19 = local2_1_m282e41ea9642bb19.getItem();
         int local4_3_m282e41ea9642bb19 = local2_1_m282e41ea9642bb19.getCount();
         if (this.pickupDelay == 0
            && (this.target == null || this.target.equals(arg0_m282e41ea9642bb19.getUUID()))
            && arg0_m282e41ea9642bb19.getInventory().add(local2_1_m282e41ea9642bb19)) {
            arg0_m282e41ea9642bb19.take(this, local4_3_m282e41ea9642bb19);
            if (local2_1_m282e41ea9642bb19.isEmpty()) {
               this.discard();
               local2_1_m282e41ea9642bb19.setCount(local4_3_m282e41ea9642bb19);
            }

            arg0_m282e41ea9642bb19.awardStat(Stats.ITEM_PICKED_UP.get(local3_2_m282e41ea9642bb19), local4_3_m282e41ea9642bb19);
            arg0_m282e41ea9642bb19.onItemPickup(this);
         }
      }
   }

   public void setNoPickUpDelay() {
      this.pickupDelay = 0;
   }

   @Override
   public void tick() {
      if (this.getItem().isEmpty()) {
         this.discard();
      } else {
         super.tick();
         if (this.pickupDelay > 0 && this.pickupDelay != 32767) {
            this.pickupDelay--;
         }

         this.xo = this.getX();
         this.yo = this.getY();
         this.zo = this.getZ();
         Vec3 local1_3_mc32750883c0141d3 = this.getDeltaMovement();
         if (this.isInWater() && this.getFluidHeight(FluidTags.WATER) > 0.1F) {
            this.setUnderwaterMovement();
         } else if (this.isInLava() && this.getFluidHeight(FluidTags.LAVA) > 0.1F) {
            this.setUnderLavaMovement();
         } else {
            this.applyGravity();
         }

         if (this.level().isClientSide) {
            this.noPhysics = false;
         } else {
            this.noPhysics = !this.level().noCollision(this, this.getBoundingBox().deflate(1.0E-7));
            if (this.noPhysics) {
               this.moveTowardsClosestSpace(this.getX(), (this.getBoundingBox().minY + this.getBoundingBox().maxY) / 2.0, this.getZ());
            }
         }

         if (!this.onGround() || this.getDeltaMovement().horizontalDistanceSqr() > 1.0E-5F || (this.tickCount + this.getId()) % 4 == 0) {
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.applyEffectsFromBlocks();
            float local2_12_mc32750883c0141d3 = 0.98F;
            if (this.onGround()) {
               local2_12_mc32750883c0141d3 = this.level().getBlockState(this.getBlockPosBelowThatAffectsMyMovement()).getBlock().getFriction() * 0.98F;
            }

            this.setDeltaMovement(this.getDeltaMovement().multiply(local2_12_mc32750883c0141d3, 0.98, local2_12_mc32750883c0141d3));
            if (this.onGround()) {
               Vec3 local3_14_mc32750883c0141d3 = this.getDeltaMovement();
               if (local3_14_mc32750883c0141d3.y < 0.0) {
                  this.setDeltaMovement(local3_14_mc32750883c0141d3.multiply(1.0, -0.5, 1.0));
               }
            }
         }

         boolean local2_19_mc32750883c0141d3 = Mth.floor(this.xo) != Mth.floor(this.getX())
            || Mth.floor(this.yo) != Mth.floor(this.getY())
            || Mth.floor(this.zo) != Mth.floor(this.getZ());
         int local3_22_mc32750883c0141d3 = local2_19_mc32750883c0141d3 ? 2 : 40;
         if (this.tickCount % local3_22_mc32750883c0141d3 == 0 && !this.level().isClientSide && this.isMergable()) {
            this.mergeWithNeighbours();
         }

         if (this.age != -32768) {
            this.age++;
         }

         this.hasImpulse = this.hasImpulse | this.updateInWaterStateAndDoFluidPushing();
         if (!this.level().isClientSide) {
            double local4_25_mc32750883c0141d3 = this.getDeltaMovement().subtract(local1_3_mc32750883c0141d3).lengthSqr();
            if (local4_25_mc32750883c0141d3 > 0.01) {
               this.hasImpulse = true;
            }
         }

         if (!this.level().isClientSide && this.age >= 6000) {
            this.discard();
         }
      }
   }

   @Override
   public final boolean hurtServer(ServerLevel arg0_md299a326c88e8a46, DamageSource arg1_md299a326c88e8a46, float arg2_md299a326c88e8a46) {
      if (this.isInvulnerableToBase(arg1_md299a326c88e8a46)) {
         return false;
      }

      if (!arg0_md299a326c88e8a46.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING) && arg1_md299a326c88e8a46.getEntity() instanceof Mob) {
         return false;
      }

      if (!this.getItem().canBeHurtBy(arg1_md299a326c88e8a46)) {
         return false;
      }

      this.markHurt();
      this.health = (int)(this.health - arg2_md299a326c88e8a46);
      this.gameEvent(GameEvent.ENTITY_DAMAGE, arg1_md299a326c88e8a46.getEntity());
      if (this.health <= 0) {
         this.getItem().onDestroyed(this);
         this.discard();
      }

      return true;
   }

   public void setUnlimitedLifetime() {
      this.age = -32768;
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> arg0_mb0030d20ef036793) {
      super.onSyncedDataUpdated(arg0_mb0030d20ef036793);
      if (DATA_ITEM.equals(arg0_mb0030d20ef036793)) {
         this.getItem().setEntityRepresentation(this);
      }
   }

   @Override
   public BlockPos getBlockPosBelowThatAffectsMyMovement() {
      return this.getOnPos(0.999999F);
   }

   private void tryToMerge(ItemEntity arg0_m79ab541ac7e4367b) {
      ItemStack local2_1_m79ab541ac7e4367b = this.getItem();
      ItemStack local3_2_m79ab541ac7e4367b = arg0_m79ab541ac7e4367b.getItem();
      if (Objects.equals(this.target, arg0_m79ab541ac7e4367b.target) && areMergable(local2_1_m79ab541ac7e4367b, local3_2_m79ab541ac7e4367b)) {
         if (local3_2_m79ab541ac7e4367b.getCount() < local2_1_m79ab541ac7e4367b.getCount()) {
            merge(this, local2_1_m79ab541ac7e4367b, arg0_m79ab541ac7e4367b, local3_2_m79ab541ac7e4367b);
         } else {
            merge(arg0_m79ab541ac7e4367b, local3_2_m79ab541ac7e4367b, this, local2_1_m79ab541ac7e4367b);
         }
      }
   }

   @Override
   public void restoreFrom(Entity arg0_m4895ec277b8e5abe) {
      super.restoreFrom(arg0_m4895ec277b8e5abe);
      if (arg0_m4895ec277b8e5abe instanceof ItemEntity local2_1_m4895ec277b8e5abe) {
         this.cachedThrower = local2_1_m4895ec277b8e5abe.cachedThrower;
      }
   }

   private void mergeWithNeighbours() {
      if (this.isMergable()) {
         for (ItemEntity local2_2_mb6cf9195b266e9fa : this.level()
            .getEntitiesOfClass(
               ItemEntity.class,
               this.getBoundingBox().inflate(0.5, 0.0, 0.5),
               arg0_me64583c1a21bfaac -> arg0_me64583c1a21bfaac != this && arg0_me64583c1a21bfaac.isMergable()
            )) {
            if (local2_2_mb6cf9195b266e9fa.isMergable()) {
               this.tryToMerge(local2_2_mb6cf9195b266e9fa);
               if (this.isRemoved()) {
                  break;
               }
            }
         }
      }
   }

   public void makeFakeItem() {
      this.setNeverPickUp();
      this.age = 5999;
   }

   @Override
   public boolean dampensVibrations() {
      return this.getItem().is(ItemTags.DAMPENS_VIBRATIONS);
   }

   @Override
   public boolean isAttackable() {
      return false;
   }

   public static boolean areMergable(ItemStack arg0_m4b26584566edf3dc, ItemStack arg1_m4b26584566edf3dc) {
      return arg1_m4b26584566edf3dc.getCount() + arg0_m4b26584566edf3dc.getCount() > arg1_m4b26584566edf3dc.getMaxStackSize()
         ? false
         : ItemStack.isSameItemSameComponents(arg0_m4b26584566edf3dc, arg1_m4b26584566edf3dc);
   }

   private void setUnderwaterMovement() {
      this.setFluidMovement(0.99F);
   }

   @Override
   public Component getName() {
      Component local1_1_mc2e858993a4c7007 = this.getCustomName();
      return local1_1_mc2e858993a4c7007 != null ? local1_1_mc2e858993a4c7007 : this.getItem().getItemName();
   }

   public void setDefaultPickUpDelay() {
      this.pickupDelay = 10;
   }

   @Override
   public final boolean hurtClient(DamageSource arg0_m7d418e4cad66fe15) {
      return this.isInvulnerableToBase(arg0_m7d418e4cad66fe15) ? false : this.getItem().canBeHurtBy(arg0_m7d418e4cad66fe15);
   }

   private static void merge(
      ItemEntity arg0_m5b881018d8d696a8, ItemStack arg1_m5b881018d8d696a8, ItemEntity arg2_m5b881018d8d696a8, ItemStack arg3_m5b881018d8d696a8
   ) {
      merge(arg0_m5b881018d8d696a8, arg1_m5b881018d8d696a8, arg3_m5b881018d8d696a8);
      arg0_m5b881018d8d696a8.pickupDelay = Math.max(arg0_m5b881018d8d696a8.pickupDelay, arg2_m5b881018d8d696a8.pickupDelay);
      arg0_m5b881018d8d696a8.age = Math.min(arg0_m5b881018d8d696a8.age, arg2_m5b881018d8d696a8.age);
      if (arg3_m5b881018d8d696a8.isEmpty()) {
         arg2_m5b881018d8d696a8.discard();
      }
   }

   @Override
   public float getVisualRotationYInDegrees() {
      return 180.0F - getSpin(this.getAge() + 0.5F, this.bobOffs) / (float) (Math.PI * 2) * 360.0F;
   }

   public boolean hasPickUpDelay() {
      return this.pickupDelay > 0;
   }

   private void setUnderLavaMovement() {
      this.setFluidMovement(0.95F);
   }
}
