package net.minecraft.world.entity.vehicle;

import javax.annotation.Nullable;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.Vec3;

public abstract class AbstractMinecartContainer extends AbstractMinecart implements ContainerEntity {
   private NonNullList<ItemStack> itemStacks = NonNullList.withSize(36, ItemStack.EMPTY);
   @Nullable
   private ResourceKey<LootTable> lootTable;
   private long lootTableSeed;

   @Override
   public ItemStack removeItem(int arg0_m84db0383a3e43231, int arg1_m84db0383a3e43231) {
      return this.removeChestVehicleItem(arg0_m84db0383a3e43231, arg1_m84db0383a3e43231);
   }

   @Override
   public long getContainerLootTableSeed() {
      return this.lootTableSeed;
   }

   protected AbstractMinecartContainer(EntityType<?> arg0_ma6c8a1e6efbe955e, Level arg1_ma6c8a1e6efbe955e) {
      super(arg0_ma6c8a1e6efbe955e, arg1_ma6c8a1e6efbe955e);
   }

   @Override
   public void setChanged() {
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag arg0_mce96c9b096728591) {
      super.addAdditionalSaveData(arg0_mce96c9b096728591);
      this.addChestVehicleSaveData(arg0_mce96c9b096728591, this.registryAccess());
   }

   @Override
   public void clearItemStacks() {
      this.itemStacks = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
   }

   @Override
   public void remove(Entity.RemovalReason arg0_m274c96c2a0b76d1c) {
      if (!this.level().isClientSide && arg0_m274c96c2a0b76d1c.shouldDestroy()) {
         Containers.dropContents(this.level(), this, this);
      }

      super.remove(arg0_m274c96c2a0b76d1c);
   }

   @Override
   public void setItem(int arg0_m3fd388481a7dcdd4, ItemStack arg1_m3fd388481a7dcdd4) {
      this.setChestVehicleItem(arg0_m3fd388481a7dcdd4, arg1_m3fd388481a7dcdd4);
   }

   @Nullable
   @Override
   public ResourceKey<LootTable> getContainerLootTable() {
      return this.lootTable;
   }

   @Override
   public void setContainerLootTableSeed(long arg0_m82bac4ec626cf67f) {
      this.lootTableSeed = arg0_m82bac4ec626cf67f;
   }

   public void setLootTable(ResourceKey<LootTable> arg0_mbc57b85a5b2898da, long arg1_mbc57b85a5b2898da) {
      this.lootTable = arg0_mbc57b85a5b2898da;
      this.lootTableSeed = arg1_mbc57b85a5b2898da;
   }

   @Override
   protected Vec3 applyNaturalSlowdown(Vec3 arg0_m4bd13e568d878548) {
      float local2_1_m4bd13e568d878548 = 0.98F;
      if (this.lootTable == null) {
         int local3_2_m4bd13e568d878548 = 15 - AbstractContainerMenu.getRedstoneSignalFromContainer(this);
         local2_1_m4bd13e568d878548 += local3_2_m4bd13e568d878548 * 0.001F;
      }

      if (this.isInWater()) {
         local2_1_m4bd13e568d878548 *= 0.95F;
      }

      return arg0_m4bd13e568d878548.multiply(local2_1_m4bd13e568d878548, 0.0, local2_1_m4bd13e568d878548);
   }

   protected abstract AbstractContainerMenu createMenu(int var1, Inventory var2);

   @Override
   public ItemStack getItem(int arg0_m594c553a22494481) {
      return this.getChestVehicleItem(arg0_m594c553a22494481);
   }

   @Nullable
   @Override
   public AbstractContainerMenu createMenu(int arg0_mb7b3eef65d30b7a7, Inventory arg1_mb7b3eef65d30b7a7, Player arg2_mb7b3eef65d30b7a7) {
      if (this.lootTable != null && arg2_mb7b3eef65d30b7a7.isSpectator()) {
         return null;
      }

      this.unpackChestVehicleLootTable(arg1_mb7b3eef65d30b7a7.player);
      return this.createMenu(arg0_mb7b3eef65d30b7a7, arg1_mb7b3eef65d30b7a7);
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag arg0_m3db3f5bb546f7dcc) {
      super.readAdditionalSaveData(arg0_m3db3f5bb546f7dcc);
      this.readChestVehicleSaveData(arg0_m3db3f5bb546f7dcc, this.registryAccess());
   }

   @Override
   public ItemStack removeItemNoUpdate(int arg0_mfe0fa61ccfac0910) {
      return this.removeChestVehicleItemNoUpdate(arg0_mfe0fa61ccfac0910);
   }

   @Override
   public SlotAccess getSlot(int arg0_m8d95488749f33587) {
      return this.getChestVehicleSlot(arg0_m8d95488749f33587);
   }

   @Override
   public void clearContent() {
      this.clearChestVehicleContent();
   }

   @Override
   public void destroy(ServerLevel arg0_m147ef318d4ab61f9, DamageSource arg1_m147ef318d4ab61f9) {
      super.destroy(arg0_m147ef318d4ab61f9, arg1_m147ef318d4ab61f9);
      this.chestVehicleDestroyed(arg1_m147ef318d4ab61f9, arg0_m147ef318d4ab61f9, this);
   }

   @Override
   public boolean stillValid(Player arg0_mee218ac0b05cfab1) {
      return this.isChestVehicleStillValid(arg0_mee218ac0b05cfab1);
   }

   @Override
   public InteractionResult interact(Player arg0_m63b3fb6808b0f835, InteractionHand arg1_m63b3fb6808b0f835) {
      return this.interactWithContainerVehicle(arg0_m63b3fb6808b0f835);
   }

   @Override
   public NonNullList<ItemStack> getItemStacks() {
      return this.itemStacks;
   }

   @Override
   public void setContainerLootTable(@Nullable ResourceKey<LootTable> arg0_m96ba9e04fd360910) {
      this.lootTable = arg0_m96ba9e04fd360910;
   }
}
