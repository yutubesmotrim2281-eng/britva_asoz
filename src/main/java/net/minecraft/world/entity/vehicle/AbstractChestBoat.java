package net.minecraft.world.entity.vehicle;

import java.util.function.Supplier;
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
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.LootTable;

public abstract class AbstractChestBoat extends AbstractBoat implements ContainerEntity, HasCustomInventoryScreen {
   private static final int CONTAINER_SIZE = 27;
   private NonNullList<ItemStack> itemStacks = NonNullList.withSize(27, ItemStack.EMPTY);
   @Nullable
   private ResourceKey<LootTable> lootTable;
   private long lootTableSeed;

   @Override
   public InteractionResult interact(Player arg0_m45a0ddee7bd1702a, InteractionHand arg1_m45a0ddee7bd1702a) {
      if (!arg0_m45a0ddee7bd1702a.isSecondaryUseActive()) {
         InteractionResult local3_1_m45a0ddee7bd1702a = super.interact(arg0_m45a0ddee7bd1702a, arg1_m45a0ddee7bd1702a);
         if (local3_1_m45a0ddee7bd1702a != InteractionResult.PASS) {
            return local3_1_m45a0ddee7bd1702a;
         }
      }

      if (this.canAddPassenger(arg0_m45a0ddee7bd1702a) && !arg0_m45a0ddee7bd1702a.isSecondaryUseActive()) {
         return InteractionResult.PASS;
      }

      InteractionResult local3_4_m45a0ddee7bd1702a = this.interactWithContainerVehicle(arg0_m45a0ddee7bd1702a);
      if (local3_4_m45a0ddee7bd1702a.consumesAction() && arg0_m45a0ddee7bd1702a.level() instanceof ServerLevel local4_5_m45a0ddee7bd1702a) {
         this.gameEvent(GameEvent.CONTAINER_OPEN, arg0_m45a0ddee7bd1702a);
         PiglinAi.angerNearbyPiglins(local4_5_m45a0ddee7bd1702a, arg0_m45a0ddee7bd1702a, true);
      }

      return local3_4_m45a0ddee7bd1702a;
   }

   @Override
   public int getContainerSize() {
      return 27;
   }

   @Override
   public void openCustomInventoryScreen(Player arg0_m0eb6dd6af2e38ed6) {
      arg0_m0eb6dd6af2e38ed6.openMenu(this);
      if (arg0_m0eb6dd6af2e38ed6.level() instanceof ServerLevel local2_1_m0eb6dd6af2e38ed6) {
         this.gameEvent(GameEvent.CONTAINER_OPEN, arg0_m0eb6dd6af2e38ed6);
         PiglinAi.angerNearbyPiglins(local2_1_m0eb6dd6af2e38ed6, arg0_m0eb6dd6af2e38ed6, true);
      }
   }

   @Override
   public ItemStack getItem(int arg0_m4f5059212f68ff70) {
      return this.getChestVehicleItem(arg0_m4f5059212f68ff70);
   }

   @Override
   public ItemStack removeItem(int arg0_m4c7bb16f34637a5d, int arg1_m4c7bb16f34637a5d) {
      return this.removeChestVehicleItem(arg0_m4c7bb16f34637a5d, arg1_m4c7bb16f34637a5d);
   }

   @Override
   protected float getSinglePassengerXOffset() {
      return 0.15F;
   }

   @Nullable
   @Override
   public AbstractContainerMenu createMenu(int arg0_m04e8c413e6bf705f, Inventory arg1_m04e8c413e6bf705f, Player arg2_m04e8c413e6bf705f) {
      if (this.lootTable != null && arg2_m04e8c413e6bf705f.isSpectator()) {
         return null;
      }

      this.unpackLootTable(arg1_m04e8c413e6bf705f.player);
      return ChestMenu.threeRows(arg0_m04e8c413e6bf705f, arg1_m04e8c413e6bf705f, this);
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag arg0_m3d6286728de70c1b) {
      super.addAdditionalSaveData(arg0_m3d6286728de70c1b);
      this.addChestVehicleSaveData(arg0_m3d6286728de70c1b, this.registryAccess());
   }

   @Override
   public void setChanged() {
   }

   @Override
   public void remove(Entity.RemovalReason arg0_m99ccaf268cde1712) {
      if (!this.level().isClientSide && arg0_m99ccaf268cde1712.shouldDestroy()) {
         Containers.dropContents(this.level(), this, this);
      }

      super.remove(arg0_m99ccaf268cde1712);
   }

   @Override
   public SlotAccess getSlot(int arg0_mb778056abc483411) {
      return this.getChestVehicleSlot(arg0_mb778056abc483411);
   }

   @Override
   public void setContainerLootTableSeed(long arg0_md0dcd29b63f0d2ad) {
      this.lootTableSeed = arg0_md0dcd29b63f0d2ad;
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag arg0_m35030d44b517fdb3) {
      super.readAdditionalSaveData(arg0_m35030d44b517fdb3);
      this.readChestVehicleSaveData(arg0_m35030d44b517fdb3, this.registryAccess());
   }

   @Override
   public ItemStack removeItemNoUpdate(int arg0_m6e3646484bc780bd) {
      return this.removeChestVehicleItemNoUpdate(arg0_m6e3646484bc780bd);
   }

   @Override
   public void setItem(int arg0_mdc69ffece7534bad, ItemStack arg1_mdc69ffece7534bad) {
      this.setChestVehicleItem(arg0_mdc69ffece7534bad, arg1_mdc69ffece7534bad);
   }

   @Override
   protected int getMaxPassengers() {
      return 1;
   }

   @Override
   public boolean stillValid(Player arg0_m9d78af6b574a92df) {
      return this.isChestVehicleStillValid(arg0_m9d78af6b574a92df);
   }

   @Override
   public void destroy(ServerLevel arg0_m0e17bfbad97f96d6, DamageSource arg1_m0e17bfbad97f96d6) {
      this.destroy(arg0_m0e17bfbad97f96d6, this.getDropItem());
      this.chestVehicleDestroyed(arg1_m0e17bfbad97f96d6, arg0_m0e17bfbad97f96d6, this);
   }

   public AbstractChestBoat(EntityType<? extends AbstractChestBoat> arg0_m644d0b1f7ff79d97, Level arg1_m644d0b1f7ff79d97, Supplier<Item> arg2_m644d0b1f7ff79d97) {
      super(arg0_m644d0b1f7ff79d97, arg1_m644d0b1f7ff79d97, arg2_m644d0b1f7ff79d97);
   }

   @Override
   public void setContainerLootTable(@Nullable ResourceKey<LootTable> arg0_m483a002845a70f15) {
      this.lootTable = arg0_m483a002845a70f15;
   }

   @Override
   public void clearContent() {
      this.clearChestVehicleContent();
   }

   @Override
   public void stopOpen(Player arg0_m10eb7f73b75fbe1d) {
      this.level().gameEvent(GameEvent.CONTAINER_CLOSE, this.position(), GameEvent.Context.of(arg0_m10eb7f73b75fbe1d));
   }

   @Override
   public NonNullList<ItemStack> getItemStacks() {
      return this.itemStacks;
   }

   public void unpackLootTable(@Nullable Player arg0_m1618c4851b5aa250) {
      this.unpackChestVehicleLootTable(arg0_m1618c4851b5aa250);
   }

   @Nullable
   @Override
   public ResourceKey<LootTable> getContainerLootTable() {
      return this.lootTable;
   }

   @Override
   public long getContainerLootTableSeed() {
      return this.lootTableSeed;
   }

   @Override
   public void clearItemStacks() {
      this.itemStacks = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
   }
}
