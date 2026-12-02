package net.minecraft.world.level.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;

public class ChestBlockEntity extends RandomizableContainerBlockEntity implements LidBlockEntity {
   private static final int EVENT_SET_OPEN_COUNT = 1;
   private NonNullList<ItemStack> items = NonNullList.withSize(27, ItemStack.EMPTY);
   private final ContainerOpenersCounter openersCounter = new ContainerOpenersCounter() {
      @Override
      protected void openerCountChanged(
         Level arg0_mbe930a29cfb4b677,
         BlockPos arg1_mbe930a29cfb4b677,
         BlockState arg2_mbe930a29cfb4b677,
         int arg3_mbe930a29cfb4b677,
         int arg4_mbe930a29cfb4b677
      ) {
         ChestBlockEntity.this.signalOpenCount(
            arg0_mbe930a29cfb4b677, arg1_mbe930a29cfb4b677, arg2_mbe930a29cfb4b677, arg3_mbe930a29cfb4b677, arg4_mbe930a29cfb4b677
         );
      }

      @Override
      protected boolean isOwnContainer(Player arg0_m32a86161584cbdb3) {
         if (!(arg0_m32a86161584cbdb3.containerMenu instanceof ChestMenu)) {
            return false;
         }

         Container local2_2_m32a86161584cbdb3 = ((ChestMenu)arg0_m32a86161584cbdb3.containerMenu).getContainer();
         return local2_2_m32a86161584cbdb3 == ChestBlockEntity.this
            || local2_2_m32a86161584cbdb3 instanceof CompoundContainer && ((CompoundContainer)local2_2_m32a86161584cbdb3).contains(ChestBlockEntity.this);
      }

      @Override
      protected void onClose(Level arg0_m1d0f4031780ecfdb, BlockPos arg1_m1d0f4031780ecfdb, BlockState arg2_m1d0f4031780ecfdb) {
         ChestBlockEntity.playSound(arg0_m1d0f4031780ecfdb, arg1_m1d0f4031780ecfdb, arg2_m1d0f4031780ecfdb, SoundEvents.CHEST_CLOSE);
      }

      @Override
      protected void onOpen(Level arg0_m1fc8546ff6c6d756, BlockPos arg1_m1fc8546ff6c6d756, BlockState arg2_m1fc8546ff6c6d756) {
         ChestBlockEntity.playSound(arg0_m1fc8546ff6c6d756, arg1_m1fc8546ff6c6d756, arg2_m1fc8546ff6c6d756, SoundEvents.CHEST_OPEN);
      }
   };
   private final ChestLidController chestLidController = new ChestLidController();

   @Override
   protected void saveAdditional(CompoundTag arg0_m7d99ca5fe3b790ab, HolderLookup.Provider arg1_m7d99ca5fe3b790ab) {
      super.saveAdditional(arg0_m7d99ca5fe3b790ab, arg1_m7d99ca5fe3b790ab);
      if (!this.trySaveLootTable(arg0_m7d99ca5fe3b790ab)) {
         ContainerHelper.saveAllItems(arg0_m7d99ca5fe3b790ab, this.items, arg1_m7d99ca5fe3b790ab);
      }
   }

   public void recheckOpen() {
      if (!this.remove) {
         this.openersCounter.recheckOpeners(this.getLevel(), this.getBlockPos(), this.getBlockState());
      }
   }

   @Override
   public int getContainerSize() {
      return 27;
   }

   static void playSound(Level arg0_mc9a0fd60a3bcbb9f, BlockPos arg1_mc9a0fd60a3bcbb9f, BlockState arg2_mc9a0fd60a3bcbb9f, SoundEvent arg3_mc9a0fd60a3bcbb9f) {
      ChestType local4_1_mc9a0fd60a3bcbb9f = arg2_mc9a0fd60a3bcbb9f.getValue(ChestBlock.TYPE);
      if (local4_1_mc9a0fd60a3bcbb9f != ChestType.LEFT) {
         double local5_2_mc9a0fd60a3bcbb9f = arg1_mc9a0fd60a3bcbb9f.getX() + 0.5;
         double local7_3_mc9a0fd60a3bcbb9f = arg1_mc9a0fd60a3bcbb9f.getY() + 0.5;
         double local9_4_mc9a0fd60a3bcbb9f = arg1_mc9a0fd60a3bcbb9f.getZ() + 0.5;
         if (local4_1_mc9a0fd60a3bcbb9f == ChestType.RIGHT) {
            Direction local11_5_mc9a0fd60a3bcbb9f = ChestBlock.getConnectedDirection(arg2_mc9a0fd60a3bcbb9f);
            local5_2_mc9a0fd60a3bcbb9f += local11_5_mc9a0fd60a3bcbb9f.getStepX() * 0.5;
            local9_4_mc9a0fd60a3bcbb9f += local11_5_mc9a0fd60a3bcbb9f.getStepZ() * 0.5;
         }

         arg0_mc9a0fd60a3bcbb9f.playSound(
            null,
            local5_2_mc9a0fd60a3bcbb9f,
            local7_3_mc9a0fd60a3bcbb9f,
            local9_4_mc9a0fd60a3bcbb9f,
            arg3_mc9a0fd60a3bcbb9f,
            SoundSource.BLOCKS,
            0.5F,
            arg0_mc9a0fd60a3bcbb9f.random.nextFloat() * 0.1F + 0.9F
         );
      }
   }

   protected ChestBlockEntity(BlockEntityType<?> arg0_m590963bc052f9a6e, BlockPos arg1_m590963bc052f9a6e, BlockState arg2_m590963bc052f9a6e) {
      super(arg0_m590963bc052f9a6e, arg1_m590963bc052f9a6e, arg2_m590963bc052f9a6e);
   }

   @Override
   public float getOpenNess(float arg0_m7c153d5293162599) {
      return this.chestLidController.getOpenness(arg0_m7c153d5293162599);
   }

   public ChestBlockEntity(BlockPos arg0_m9a451fd2b1a019f6, BlockState arg1_m9a451fd2b1a019f6) {
      this(BlockEntityType.CHEST, arg0_m9a451fd2b1a019f6, arg1_m9a451fd2b1a019f6);
   }

   public static int getOpenCount(BlockGetter arg0_m8a09100d48d8293b, BlockPos arg1_m8a09100d48d8293b) {
      BlockState local2_1_m8a09100d48d8293b = arg0_m8a09100d48d8293b.getBlockState(arg1_m8a09100d48d8293b);
      if (local2_1_m8a09100d48d8293b.hasBlockEntity()) {
         BlockEntity local3_2_m8a09100d48d8293b = arg0_m8a09100d48d8293b.getBlockEntity(arg1_m8a09100d48d8293b);
         if (local3_2_m8a09100d48d8293b instanceof ChestBlockEntity) {
            return ((ChestBlockEntity)local3_2_m8a09100d48d8293b).openersCounter.getOpenerCount();
         }
      }

      return 0;
   }

   public static void lidAnimateTick(
      Level arg0_mf9db0ebba71d123d, BlockPos arg1_mf9db0ebba71d123d, BlockState arg2_mf9db0ebba71d123d, ChestBlockEntity arg3_mf9db0ebba71d123d
   ) {
      arg3_mf9db0ebba71d123d.chestLidController.tickLid();
   }

   @Override
   public void startOpen(Player arg0_m2a8a9985bb6a2337) {
      if (!this.remove && !arg0_m2a8a9985bb6a2337.isSpectator()) {
         this.openersCounter.incrementOpeners(arg0_m2a8a9985bb6a2337, this.getLevel(), this.getBlockPos(), this.getBlockState());
      }
   }

   @Override
   protected AbstractContainerMenu createMenu(int arg0_mcee7ae58d00407ec, Inventory arg1_mcee7ae58d00407ec) {
      return ChestMenu.threeRows(arg0_mcee7ae58d00407ec, arg1_mcee7ae58d00407ec, this);
   }

   @Override
   public boolean triggerEvent(int arg0_mb8a1a690f3d81fdf, int arg1_mb8a1a690f3d81fdf) {
      if (arg0_mb8a1a690f3d81fdf == 1) {
         this.chestLidController.shouldBeOpen(arg1_mb8a1a690f3d81fdf > 0);
         return true;
      } else {
         return super.triggerEvent(arg0_mb8a1a690f3d81fdf, arg1_mb8a1a690f3d81fdf);
      }
   }

   @Override
   protected Component getDefaultName() {
      return Component.translatable("container.chest");
   }

   @Override
   protected void loadAdditional(CompoundTag arg0_mba73a5dda384ba5e, HolderLookup.Provider arg1_mba73a5dda384ba5e) {
      super.loadAdditional(arg0_mba73a5dda384ba5e, arg1_mba73a5dda384ba5e);
      this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
      if (!this.tryLoadLootTable(arg0_mba73a5dda384ba5e)) {
         ContainerHelper.loadAllItems(arg0_mba73a5dda384ba5e, this.items, arg1_mba73a5dda384ba5e);
      }
   }

   public static void swapContents(ChestBlockEntity arg0_m710a992c2d59d3bb, ChestBlockEntity arg1_m710a992c2d59d3bb) {
      NonNullList<ItemStack> local2_1_m710a992c2d59d3bb = arg0_m710a992c2d59d3bb.getItems();
      arg0_m710a992c2d59d3bb.setItems(arg1_m710a992c2d59d3bb.getItems());
      arg1_m710a992c2d59d3bb.setItems(local2_1_m710a992c2d59d3bb);
   }

   protected void signalOpenCount(
      Level arg0_mc5c4cdab74084b16, BlockPos arg1_mc5c4cdab74084b16, BlockState arg2_mc5c4cdab74084b16, int arg3_mc5c4cdab74084b16, int arg4_mc5c4cdab74084b16
   ) {
      Block local6_1_mc5c4cdab74084b16 = arg2_mc5c4cdab74084b16.getBlock();
      arg0_mc5c4cdab74084b16.blockEvent(arg1_mc5c4cdab74084b16, local6_1_mc5c4cdab74084b16, 1, arg4_mc5c4cdab74084b16);
   }

   @Override
   protected NonNullList<ItemStack> getItems() {
      return this.items;
   }

   @Override
   public void stopOpen(Player arg0_m6892b90d18c7b60d) {
      if (!this.remove && !arg0_m6892b90d18c7b60d.isSpectator()) {
         this.openersCounter.decrementOpeners(arg0_m6892b90d18c7b60d, this.getLevel(), this.getBlockPos(), this.getBlockState());
      }
   }

   @Override
   protected void setItems(NonNullList<ItemStack> arg0_maf088bdc553a1818) {
      this.items = arg0_maf088bdc553a1818;
   }
}
