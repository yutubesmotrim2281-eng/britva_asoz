package net.minecraft.world.level.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.state.BlockState;

public class BarrelBlockEntity extends RandomizableContainerBlockEntity {
   private NonNullList<ItemStack> items = NonNullList.withSize(27, ItemStack.EMPTY);
   private final ContainerOpenersCounter openersCounter = new ContainerOpenersCounter() {
      @Override
      protected void onOpen(Level arg0_m245f0cb15444fc5e, BlockPos arg1_m245f0cb15444fc5e, BlockState arg2_m245f0cb15444fc5e) {
         BarrelBlockEntity.this.playSound(arg2_m245f0cb15444fc5e, SoundEvents.BARREL_OPEN);
         BarrelBlockEntity.this.updateBlockState(arg2_m245f0cb15444fc5e, true);
      }

      @Override
      protected void onClose(Level arg0_m8d00c574ade8c3f8, BlockPos arg1_m8d00c574ade8c3f8, BlockState arg2_m8d00c574ade8c3f8) {
         BarrelBlockEntity.this.playSound(arg2_m8d00c574ade8c3f8, SoundEvents.BARREL_CLOSE);
         BarrelBlockEntity.this.updateBlockState(arg2_m8d00c574ade8c3f8, false);
      }

      @Override
      protected void openerCountChanged(
         Level arg0_me711d3a1f4e9d80f,
         BlockPos arg1_me711d3a1f4e9d80f,
         BlockState arg2_me711d3a1f4e9d80f,
         int arg3_me711d3a1f4e9d80f,
         int arg4_me711d3a1f4e9d80f
      ) {
      }

      @Override
      protected boolean isOwnContainer(Player arg0_m96a324c1651ff465) {
         if (arg0_m96a324c1651ff465.containerMenu instanceof ChestMenu) {
            Container local2_1_m96a324c1651ff465 = ((ChestMenu)arg0_m96a324c1651ff465.containerMenu).getContainer();
            return local2_1_m96a324c1651ff465 == BarrelBlockEntity.this;
         } else {
            return false;
         }
      }
   };

   @Override
   protected void loadAdditional(CompoundTag arg0_mee30ee47f2aa506f, HolderLookup.Provider arg1_mee30ee47f2aa506f) {
      super.loadAdditional(arg0_mee30ee47f2aa506f, arg1_mee30ee47f2aa506f);
      this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
      if (!this.tryLoadLootTable(arg0_mee30ee47f2aa506f)) {
         ContainerHelper.loadAllItems(arg0_mee30ee47f2aa506f, this.items, arg1_mee30ee47f2aa506f);
      }
   }

   @Override
   protected void saveAdditional(CompoundTag arg0_mf48c50bdb950d36d, HolderLookup.Provider arg1_mf48c50bdb950d36d) {
      super.saveAdditional(arg0_mf48c50bdb950d36d, arg1_mf48c50bdb950d36d);
      if (!this.trySaveLootTable(arg0_mf48c50bdb950d36d)) {
         ContainerHelper.saveAllItems(arg0_mf48c50bdb950d36d, this.items, arg1_mf48c50bdb950d36d);
      }
   }

   @Override
   protected void setItems(NonNullList<ItemStack> arg0_md7398305805e6e2b) {
      this.items = arg0_md7398305805e6e2b;
   }

   @Override
   public int getContainerSize() {
      return 27;
   }

   public BarrelBlockEntity(BlockPos arg0_m975401a49e03e8b3, BlockState arg1_m975401a49e03e8b3) {
      super(BlockEntityType.BARREL, arg0_m975401a49e03e8b3, arg1_m975401a49e03e8b3);
   }

   @Override
   public void stopOpen(Player arg0_m65eea343ceee98a7) {
      if (!this.remove && !arg0_m65eea343ceee98a7.isSpectator()) {
         this.openersCounter.decrementOpeners(arg0_m65eea343ceee98a7, this.getLevel(), this.getBlockPos(), this.getBlockState());
      }
   }

   @Override
   protected AbstractContainerMenu createMenu(int arg0_mb4c901220cf12945, Inventory arg1_mb4c901220cf12945) {
      return ChestMenu.threeRows(arg0_mb4c901220cf12945, arg1_mb4c901220cf12945, this);
   }

   public void recheckOpen() {
      if (!this.remove) {
         this.openersCounter.recheckOpeners(this.getLevel(), this.getBlockPos(), this.getBlockState());
      }
   }

   @Override
   protected Component getDefaultName() {
      return Component.translatable("container.barrel");
   }

   @Override
   protected NonNullList<ItemStack> getItems() {
      return this.items;
   }

   void playSound(BlockState arg0_mc7810b242ed11522, SoundEvent arg1_mc7810b242ed11522) {
      Vec3i local3_1_mc7810b242ed11522 = arg0_mc7810b242ed11522.getValue(BarrelBlock.FACING).getUnitVec3i();
      double local4_2_mc7810b242ed11522 = this.worldPosition.getX() + 0.5 + local3_1_mc7810b242ed11522.getX() / 2.0;
      double local6_3_mc7810b242ed11522 = this.worldPosition.getY() + 0.5 + local3_1_mc7810b242ed11522.getY() / 2.0;
      double local8_4_mc7810b242ed11522 = this.worldPosition.getZ() + 0.5 + local3_1_mc7810b242ed11522.getZ() / 2.0;
      this.level
         .playSound(
            null,
            local4_2_mc7810b242ed11522,
            local6_3_mc7810b242ed11522,
            local8_4_mc7810b242ed11522,
            arg1_mc7810b242ed11522,
            SoundSource.BLOCKS,
            0.5F,
            this.level.random.nextFloat() * 0.1F + 0.9F
         );
   }

   @Override
   public void startOpen(Player arg0_m88dc09498f750a8b) {
      if (!this.remove && !arg0_m88dc09498f750a8b.isSpectator()) {
         this.openersCounter.incrementOpeners(arg0_m88dc09498f750a8b, this.getLevel(), this.getBlockPos(), this.getBlockState());
      }
   }

   void updateBlockState(BlockState arg0_m8b639121b772681f, boolean arg1_m8b639121b772681f) {
      this.level.setBlock(this.getBlockPos(), arg0_m8b639121b772681f.setValue(BarrelBlock.OPEN, arg1_m8b639121b772681f), 3);
   }
}
