package net.minecraft.world.level.block.entity;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.SeededContainerLoot;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootTable;

public abstract class RandomizableContainerBlockEntity extends BaseContainerBlockEntity implements RandomizableContainer {
   @Nullable
   protected ResourceKey<LootTable> lootTable;
   protected long lootTableSeed = 0L;

   @Override
   public ItemStack removeItem(int arg0_mc74c625dda77fbb4, int arg1_mc74c625dda77fbb4) {
      this.unpackLootTable(null);
      return super.removeItem(arg0_mc74c625dda77fbb4, arg1_mc74c625dda77fbb4);
   }

   @Nullable
   @Override
   public ResourceKey<LootTable> getLootTable() {
      return this.lootTable;
   }

   @Override
   public void setLootTable(@Nullable ResourceKey<LootTable> arg0_me93473aa0495bbba) {
      this.lootTable = arg0_me93473aa0495bbba;
   }

   @Nullable
   @Override
   public AbstractContainerMenu createMenu(int arg0_ma73d6f79c01b48a1, Inventory arg1_ma73d6f79c01b48a1, Player arg2_ma73d6f79c01b48a1) {
      if (this.canOpen(arg2_ma73d6f79c01b48a1)) {
         this.unpackLootTable(arg1_ma73d6f79c01b48a1.player);
         return this.createMenu(arg0_ma73d6f79c01b48a1, arg1_ma73d6f79c01b48a1);
      } else {
         return null;
      }
   }

   @Override
   public void setItem(int arg0_m5429ffb7e015bee1, ItemStack arg1_m5429ffb7e015bee1) {
      this.unpackLootTable(null);
      super.setItem(arg0_m5429ffb7e015bee1, arg1_m5429ffb7e015bee1);
   }

   protected RandomizableContainerBlockEntity(BlockEntityType<?> arg0_m0a4bc7682cd7d446, BlockPos arg1_m0a4bc7682cd7d446, BlockState arg2_m0a4bc7682cd7d446) {
      super(arg0_m0a4bc7682cd7d446, arg1_m0a4bc7682cd7d446, arg2_m0a4bc7682cd7d446);
   }

   @Override
   protected void collectImplicitComponents(DataComponentMap.Builder arg0_mf5868155db20b3e9) {
      super.collectImplicitComponents(arg0_mf5868155db20b3e9);
      if (this.lootTable != null) {
         arg0_mf5868155db20b3e9.set(DataComponents.CONTAINER_LOOT, new SeededContainerLoot(this.lootTable, this.lootTableSeed));
      }
   }

   @Override
   public void setLootTableSeed(long arg0_m1b4181bca19aa573) {
      this.lootTableSeed = arg0_m1b4181bca19aa573;
   }

   @Override
   public ItemStack removeItemNoUpdate(int arg0_mc6c9c78d2d0e4ef8) {
      this.unpackLootTable(null);
      return super.removeItemNoUpdate(arg0_mc6c9c78d2d0e4ef8);
   }

   @Override
   public long getLootTableSeed() {
      return this.lootTableSeed;
   }

   @Override
   public boolean canOpen(Player arg0_m1ca95e41dca6ae8f) {
      return super.canOpen(arg0_m1ca95e41dca6ae8f) && (this.lootTable == null || !arg0_m1ca95e41dca6ae8f.isSpectator());
   }

   @Override
   protected void applyImplicitComponents(BlockEntity.DataComponentInput arg0_m6e091726ce719d96) {
      super.applyImplicitComponents(arg0_m6e091726ce719d96);
      SeededContainerLoot local2_1_m6e091726ce719d96 = arg0_m6e091726ce719d96.get(DataComponents.CONTAINER_LOOT);
      if (local2_1_m6e091726ce719d96 != null) {
         this.lootTable = local2_1_m6e091726ce719d96.lootTable();
         this.lootTableSeed = local2_1_m6e091726ce719d96.seed();
      }
   }

   @Override
   public boolean isEmpty() {
      this.unpackLootTable(null);
      return super.isEmpty();
   }

   @Override
   public void removeComponentsFromTag(CompoundTag arg0_m5faaef67f2736c09) {
      super.removeComponentsFromTag(arg0_m5faaef67f2736c09);
      arg0_m5faaef67f2736c09.remove("LootTable");
      arg0_m5faaef67f2736c09.remove("LootTableSeed");
   }

   @Override
   public ItemStack getItem(int arg0_m803b5ce04ceab4c7) {
      this.unpackLootTable(null);
      return super.getItem(arg0_m803b5ce04ceab4c7);
   }
}
