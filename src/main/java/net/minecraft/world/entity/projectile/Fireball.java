package net.minecraft.world.entity.projectile;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public abstract class Fireball extends AbstractHurtingProjectile implements ItemSupplier {
   private static final float MIN_CAMERA_DISTANCE_SQUARED = 12.25F;
   private static final EntityDataAccessor<ItemStack> DATA_ITEM_STACK = SynchedEntityData.defineId(Fireball.class, EntityDataSerializers.ITEM_STACK);

   public Fireball(EntityType<? extends Fireball> arg0_m13ae7283da2acab0, Level arg1_m13ae7283da2acab0) {
      super(arg0_m13ae7283da2acab0, arg1_m13ae7283da2acab0);
   }

   public Fireball(
      EntityType<? extends Fireball> arg0_me34e23d2637ed489,
      double arg1_me34e23d2637ed489,
      double arg2_me34e23d2637ed489,
      double arg3_me34e23d2637ed489,
      Vec3 arg4_me34e23d2637ed489,
      Level arg5_me34e23d2637ed489
   ) {
      super(arg0_me34e23d2637ed489, arg1_me34e23d2637ed489, arg2_me34e23d2637ed489, arg3_me34e23d2637ed489, arg4_me34e23d2637ed489, arg5_me34e23d2637ed489);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m44f8a91c0c587285) {
      super.addAdditionalSaveData(arg0_m44f8a91c0c587285);
      arg0_m44f8a91c0c587285.put("Item", this.getItem().save(this.registryAccess()));
   }

   @Override
   protected void playEntityOnFireExtinguishedSound() {
   }

   private ItemStack getDefaultItem() {
      return new ItemStack(Items.FIRE_CHARGE);
   }

   @Override
   public ItemStack getItem() {
      return this.getEntityData().get(DATA_ITEM_STACK);
   }

   @Override
   public SlotAccess getSlot(int arg0_m7350f1ac717b9409) {
      return arg0_m7350f1ac717b9409 == 0 ? SlotAccess.of(this::getItem, this::setItem) : super.getSlot(arg0_m7350f1ac717b9409);
   }

   public void setItem(ItemStack arg0_m615e40605de1c318) {
      if (arg0_m615e40605de1c318.isEmpty()) {
         this.getEntityData().set(DATA_ITEM_STACK, this.getDefaultItem());
      } else {
         this.getEntityData().set(DATA_ITEM_STACK, arg0_m615e40605de1c318.copyWithCount(1));
      }
   }

   public Fireball(
      EntityType<? extends Fireball> arg0_m3143356f9485a175, LivingEntity arg1_m3143356f9485a175, Vec3 arg2_m3143356f9485a175, Level arg3_m3143356f9485a175
   ) {
      super(arg0_m3143356f9485a175, arg1_m3143356f9485a175, arg2_m3143356f9485a175, arg3_m3143356f9485a175);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_ma4ced33a151b62e7) {
      arg0_ma4ced33a151b62e7.define(DATA_ITEM_STACK, this.getDefaultItem());
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m28272398b736ef45) {
      super.readAdditionalSaveData(arg0_m28272398b736ef45);
      if (arg0_m28272398b736ef45.contains("Item", 10)) {
         this.setItem(ItemStack.parse(this.registryAccess(), arg0_m28272398b736ef45.getCompound("Item")).orElse(this.getDefaultItem()));
      } else {
         this.setItem(this.getDefaultItem());
      }
   }

   @Override
   public boolean shouldRenderAtSqrDistance(double arg0_mf0ba5fbe7169b006) {
      return this.tickCount < 2 && arg0_mf0ba5fbe7169b006 < 12.25 ? false : super.shouldRenderAtSqrDistance(arg0_mf0ba5fbe7169b006);
   }
}
