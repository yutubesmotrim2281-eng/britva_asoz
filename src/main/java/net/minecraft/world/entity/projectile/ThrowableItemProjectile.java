package net.minecraft.world.entity.projectile;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public abstract class ThrowableItemProjectile extends ThrowableProjectile implements ItemSupplier {
   private static final EntityDataAccessor<ItemStack> DATA_ITEM_STACK = SynchedEntityData.defineId(
      ThrowableItemProjectile.class, EntityDataSerializers.ITEM_STACK
   );

   public ThrowableItemProjectile(
      EntityType<? extends ThrowableItemProjectile> arg0_m6b79969d2e187593,
      double arg1_m6b79969d2e187593,
      double arg2_m6b79969d2e187593,
      double arg3_m6b79969d2e187593,
      Level arg4_m6b79969d2e187593,
      ItemStack arg5_m6b79969d2e187593
   ) {
      super(arg0_m6b79969d2e187593, arg1_m6b79969d2e187593, arg2_m6b79969d2e187593, arg3_m6b79969d2e187593, arg4_m6b79969d2e187593);
      this.setItem(arg5_m6b79969d2e187593);
   }

   protected abstract Item getDefaultItem();

   public ThrowableItemProjectile(EntityType<? extends ThrowableItemProjectile> arg0_m392c0f9ecaecf308, Level arg1_m392c0f9ecaecf308) {
      super(arg0_m392c0f9ecaecf308, arg1_m392c0f9ecaecf308);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m83d707ecd98d8d82) {
      super.addAdditionalSaveData(arg0_m83d707ecd98d8d82);
      arg0_m83d707ecd98d8d82.put("Item", this.getItem().save(this.registryAccess()));
   }

   public void setItem(ItemStack arg0_m8ae36a32bf2a7e1e) {
      this.getEntityData().set(DATA_ITEM_STACK, arg0_m8ae36a32bf2a7e1e.copyWithCount(1));
   }

   public ThrowableItemProjectile(
      EntityType<? extends ThrowableItemProjectile> arg0_ma8593c7e3a098e6f,
      LivingEntity arg1_ma8593c7e3a098e6f,
      Level arg2_ma8593c7e3a098e6f,
      ItemStack arg3_ma8593c7e3a098e6f
   ) {
      this(
         arg0_ma8593c7e3a098e6f,
         arg1_ma8593c7e3a098e6f.getX(),
         arg1_ma8593c7e3a098e6f.getEyeY() - 0.1F,
         arg1_ma8593c7e3a098e6f.getZ(),
         arg2_ma8593c7e3a098e6f,
         arg3_ma8593c7e3a098e6f
      );
      this.setOwner(arg1_ma8593c7e3a098e6f);
   }

   @Override
   public ItemStack getItem() {
      return this.getEntityData().get(DATA_ITEM_STACK);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m11f55a44fc1ffb72) {
      super.readAdditionalSaveData(arg0_m11f55a44fc1ffb72);
      if (arg0_m11f55a44fc1ffb72.contains("Item", 10)) {
         this.setItem(ItemStack.parse(this.registryAccess(), arg0_m11f55a44fc1ffb72.getCompound("Item")).orElseGet(() -> new ItemStack(this.getDefaultItem())));
      } else {
         this.setItem(new ItemStack(this.getDefaultItem()));
      }
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m02fa6869f3fd3130) {
      arg0_m02fa6869f3fd3130.define(DATA_ITEM_STACK, new ItemStack(this.getDefaultItem()));
   }
}
