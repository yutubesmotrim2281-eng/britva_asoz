package net.minecraft.world.entity.vehicle;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.Hopper;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;

public class MinecartHopper extends AbstractMinecartContainer implements Hopper {
   private boolean enabled = true;
   private boolean consumedItemThisFrame = false;

   private void tryConsumeItems() {
      if (!this.level().isClientSide && this.isAlive() && this.isEnabled() && !this.consumedItemThisFrame && this.suckInItems()) {
         this.consumedItemThisFrame = true;
         this.setChanged();
      }
   }

   @Override
   public boolean isGridAligned() {
      return false;
   }

   public MinecartHopper(EntityType<? extends MinecartHopper> arg0_m0feb563b737717b8, Level arg1_m0feb563b737717b8) {
      super(arg0_m0feb563b737717b8, arg1_m0feb563b737717b8);
   }

   @Override
   public double getLevelY() {
      return this.getY() + 0.5;
   }

   @Override
   public ItemStack getPickResult() {
      return new ItemStack(Items.HOPPER_MINECART);
   }

   @Override
   public void activateMinecart(int arg0_m6d1b923ae4002314, int arg1_m6d1b923ae4002314, int arg2_m6d1b923ae4002314, boolean arg3_m6d1b923ae4002314) {
      boolean local5_3_m6d1b923ae4002314 = !arg3_m6d1b923ae4002314;
      if (local5_3_m6d1b923ae4002314 != this.isEnabled()) {
         this.setEnabled(local5_3_m6d1b923ae4002314);
      }
   }

   @Override
   public AbstractContainerMenu createMenu(int arg0_m8c1976ac9756ee5a, Inventory arg1_m8c1976ac9756ee5a) {
      return new HopperMenu(arg0_m8c1976ac9756ee5a, arg1_m8c1976ac9756ee5a, this);
   }

   @Override
   public double getLevelZ() {
      return this.getZ();
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag arg0_m501bfcd97b0b41b4) {
      super.addAdditionalSaveData(arg0_m501bfcd97b0b41b4);
      arg0_m501bfcd97b0b41b4.putBoolean("Enabled", this.enabled);
   }

   public void setEnabled(boolean arg0_m4a0c237aed31a33c) {
      this.enabled = arg0_m4a0c237aed31a33c;
   }

   @Override
   public BlockState getDefaultDisplayBlockState() {
      return Blocks.HOPPER.defaultBlockState();
   }

   @Override
   public int getDefaultDisplayOffset() {
      return 1;
   }

   @Override
   protected Item getDropItem() {
      return Items.HOPPER_MINECART;
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   @Override
   public void tick() {
      this.consumedItemThisFrame = false;
      super.tick();
      this.tryConsumeItems();
   }

   @Override
   public int getContainerSize() {
      return 5;
   }

   @Override
   public double getLevelX() {
      return this.getX();
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag arg0_m2480d2413e39202f) {
      super.readAdditionalSaveData(arg0_m2480d2413e39202f);
      this.enabled = arg0_m2480d2413e39202f.contains("Enabled") ? arg0_m2480d2413e39202f.getBoolean("Enabled") : true;
   }

   @Override
   protected double makeStepAlongTrack(BlockPos arg0_m9ae0d96bc79dacbd, RailShape arg1_m9ae0d96bc79dacbd, double arg2_m9ae0d96bc79dacbd) {
      double local5_1_m9ae0d96bc79dacbd = super.makeStepAlongTrack(arg0_m9ae0d96bc79dacbd, arg1_m9ae0d96bc79dacbd, arg2_m9ae0d96bc79dacbd);
      this.tryConsumeItems();
      return local5_1_m9ae0d96bc79dacbd;
   }

   public boolean suckInItems() {
      if (HopperBlockEntity.suckInItems(this.level(), this)) {
         return true;
      }

      for (ItemEntity local2_3_m0d8b1a6880661fd3 : this.level()
         .getEntitiesOfClass(ItemEntity.class, this.getBoundingBox().inflate(0.25, 0.0, 0.25), EntitySelector.ENTITY_STILL_ALIVE)) {
         if (HopperBlockEntity.addItem(this, local2_3_m0d8b1a6880661fd3)) {
            return true;
         }
      }

      return false;
   }
}
