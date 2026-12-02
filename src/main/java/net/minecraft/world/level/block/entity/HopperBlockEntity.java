package net.minecraft.world.level.block.entity;

import java.util.List;
import java.util.function.BooleanSupplier;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.WorldlyContainerHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class HopperBlockEntity extends RandomizableContainerBlockEntity implements Hopper {
   public static final int MOVE_ITEM_SPEED = 8;
   public static final int HOPPER_CONTAINER_SIZE = 5;
   private static final int[][] CACHED_SLOTS = new int[54][];
   private NonNullList<ItemStack> items = NonNullList.withSize(5, ItemStack.EMPTY);
   private int cooldownTime = -1;
   private long tickedGameTime;
   private Direction facing;

   private static int[] getSlots(Container arg0_m2b57f084c96029ba, Direction arg1_m2b57f084c96029ba) {
      if (arg0_m2b57f084c96029ba instanceof WorldlyContainer local2_1_m2b57f084c96029ba) {
         return local2_1_m2b57f084c96029ba.getSlotsForFace(arg1_m2b57f084c96029ba);
      } else {
         int local3_3_m2b57f084c96029ba = arg0_m2b57f084c96029ba.getContainerSize();
         if (local3_3_m2b57f084c96029ba < CACHED_SLOTS.length) {
            int[] local4_4_m2b57f084c96029ba = CACHED_SLOTS[local3_3_m2b57f084c96029ba];
            if (local4_4_m2b57f084c96029ba != null) {
               return local4_4_m2b57f084c96029ba;
            }

            int[] local5_6_m2b57f084c96029ba = createFlatSlots(local3_3_m2b57f084c96029ba);
            CACHED_SLOTS[local3_3_m2b57f084c96029ba] = local5_6_m2b57f084c96029ba;
            return local5_6_m2b57f084c96029ba;
         } else {
            return createFlatSlots(local3_3_m2b57f084c96029ba);
         }
      }
   }

   @Nullable
   private static Container getContainerAt(
      Level arg0_me4e88e8147385bed,
      BlockPos arg1_me4e88e8147385bed,
      BlockState arg2_me4e88e8147385bed,
      double arg3_me4e88e8147385bed,
      double arg4_me4e88e8147385bed,
      double arg5_me4e88e8147385bed
   ) {
      Container local9_1_me4e88e8147385bed = getBlockContainer(arg0_me4e88e8147385bed, arg1_me4e88e8147385bed, arg2_me4e88e8147385bed);
      if (local9_1_me4e88e8147385bed == null) {
         local9_1_me4e88e8147385bed = getEntityContainer(arg0_me4e88e8147385bed, arg3_me4e88e8147385bed, arg4_me4e88e8147385bed, arg5_me4e88e8147385bed);
      }

      return local9_1_me4e88e8147385bed;
   }

   @Override
   public void setBlockState(BlockState arg0_mad3c3ea1c66e4588) {
      super.setBlockState(arg0_mad3c3ea1c66e4588);
      this.facing = arg0_mad3c3ea1c66e4588.getValue(HopperBlock.FACING);
   }

   private static ItemStack tryMoveInItem(
      @Nullable Container arg0_mcb9a30031fb0308f,
      Container arg1_mcb9a30031fb0308f,
      ItemStack arg2_mcb9a30031fb0308f,
      int arg3_mcb9a30031fb0308f,
      @Nullable Direction arg4_mcb9a30031fb0308f
   ) {
      ItemStack local5_1_mcb9a30031fb0308f = arg1_mcb9a30031fb0308f.getItem(arg3_mcb9a30031fb0308f);
      if (canPlaceItemInContainer(arg1_mcb9a30031fb0308f, arg2_mcb9a30031fb0308f, arg3_mcb9a30031fb0308f, arg4_mcb9a30031fb0308f)) {
         boolean local6_2_mcb9a30031fb0308f = false;
         boolean local7_3_mcb9a30031fb0308f = arg1_mcb9a30031fb0308f.isEmpty();
         if (local5_1_mcb9a30031fb0308f.isEmpty()) {
            arg1_mcb9a30031fb0308f.setItem(arg3_mcb9a30031fb0308f, arg2_mcb9a30031fb0308f);
            arg2_mcb9a30031fb0308f = ItemStack.EMPTY;
            local6_2_mcb9a30031fb0308f = true;
         } else if (canMergeItems(local5_1_mcb9a30031fb0308f, arg2_mcb9a30031fb0308f)) {
            int local8_5_mcb9a30031fb0308f = arg2_mcb9a30031fb0308f.getMaxStackSize() - local5_1_mcb9a30031fb0308f.getCount();
            int local9_6_mcb9a30031fb0308f = Math.min(arg2_mcb9a30031fb0308f.getCount(), local8_5_mcb9a30031fb0308f);
            arg2_mcb9a30031fb0308f.shrink(local9_6_mcb9a30031fb0308f);
            local5_1_mcb9a30031fb0308f.grow(local9_6_mcb9a30031fb0308f);
            local6_2_mcb9a30031fb0308f = local9_6_mcb9a30031fb0308f > 0;
         }

         if (local6_2_mcb9a30031fb0308f) {
            if (local7_3_mcb9a30031fb0308f
               && arg1_mcb9a30031fb0308f instanceof HopperBlockEntity local8_10_mcb9a30031fb0308f
               && !local8_10_mcb9a30031fb0308f.isOnCustomCooldown()) {
               int local9_11_mcb9a30031fb0308f = 0;
               if (arg0_mcb9a30031fb0308f instanceof HopperBlockEntity local10_12_mcb9a30031fb0308f
                  && local8_10_mcb9a30031fb0308f.tickedGameTime >= local10_12_mcb9a30031fb0308f.tickedGameTime) {
                  local9_11_mcb9a30031fb0308f = 1;
               }

               local8_10_mcb9a30031fb0308f.setCooldown(8 - local9_11_mcb9a30031fb0308f);
            }

            arg1_mcb9a30031fb0308f.setChanged();
         }
      }

      return arg2_mcb9a30031fb0308f;
   }

   private static int[] createFlatSlots(int arg0_m19bb0b1f03381026) {
      int[] local1_1_m19bb0b1f03381026 = new int[arg0_m19bb0b1f03381026];
      int local2_2_m19bb0b1f03381026 = 0;

      while (local2_2_m19bb0b1f03381026 < local1_1_m19bb0b1f03381026.length) {
         local1_1_m19bb0b1f03381026[local2_2_m19bb0b1f03381026] = local2_2_m19bb0b1f03381026++;
      }

      return local1_1_m19bb0b1f03381026;
   }

   private static boolean tryMoveItems(
      Level arg0_md0d3049a744c5b72,
      BlockPos arg1_md0d3049a744c5b72,
      BlockState arg2_md0d3049a744c5b72,
      HopperBlockEntity arg3_md0d3049a744c5b72,
      BooleanSupplier arg4_md0d3049a744c5b72
   ) {
      if (arg0_md0d3049a744c5b72.isClientSide) {
         return false;
      }

      if (!arg3_md0d3049a744c5b72.isOnCooldown() && arg2_md0d3049a744c5b72.getValue(HopperBlock.ENABLED)) {
         boolean local5_2_md0d3049a744c5b72 = false;
         if (!arg3_md0d3049a744c5b72.isEmpty()) {
            local5_2_md0d3049a744c5b72 = ejectItems(arg0_md0d3049a744c5b72, arg1_md0d3049a744c5b72, arg3_md0d3049a744c5b72);
         }

         if (!arg3_md0d3049a744c5b72.inventoryFull()) {
            local5_2_md0d3049a744c5b72 |= arg4_md0d3049a744c5b72.getAsBoolean();
         }

         if (local5_2_md0d3049a744c5b72) {
            arg3_md0d3049a744c5b72.setCooldown(8);
            setChanged(arg0_md0d3049a744c5b72, arg1_md0d3049a744c5b72, arg2_md0d3049a744c5b72);
            return true;
         }
      }

      return false;
   }

   @Override
   public void setItem(int arg0_m877b65b976de39a7, ItemStack arg1_m877b65b976de39a7) {
      this.unpackLootTable(null);
      this.getItems().set(arg0_m877b65b976de39a7, arg1_m877b65b976de39a7);
      arg1_m877b65b976de39a7.limitSize(this.getMaxStackSize(arg1_m877b65b976de39a7));
   }

   @Override
   protected void loadAdditional(CompoundTag arg0_m8e6ae189e99750a1, HolderLookup.Provider arg1_m8e6ae189e99750a1) {
      super.loadAdditional(arg0_m8e6ae189e99750a1, arg1_m8e6ae189e99750a1);
      this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
      if (!this.tryLoadLootTable(arg0_m8e6ae189e99750a1)) {
         ContainerHelper.loadAllItems(arg0_m8e6ae189e99750a1, this.items, arg1_m8e6ae189e99750a1);
      }

      this.cooldownTime = arg0_m8e6ae189e99750a1.getInt("TransferCooldown");
   }

   private static boolean canPlaceItemInContainer(
      Container arg0_m9f474fc400297b11, ItemStack arg1_m9f474fc400297b11, int arg2_m9f474fc400297b11, @Nullable Direction arg3_m9f474fc400297b11
   ) {
      return !arg0_m9f474fc400297b11.canPlaceItem(arg2_m9f474fc400297b11, arg1_m9f474fc400297b11)
         ? false
         : !(
            arg0_m9f474fc400297b11 instanceof WorldlyContainer local4_2_m9f474fc400297b11
               && !local4_2_m9f474fc400297b11.canPlaceItemThroughFace(arg2_m9f474fc400297b11, arg1_m9f474fc400297b11, arg3_m9f474fc400297b11)
         );
   }

   public HopperBlockEntity(BlockPos arg0_m7f04143e4f9795ed, BlockState arg1_m7f04143e4f9795ed) {
      super(BlockEntityType.HOPPER, arg0_m7f04143e4f9795ed, arg1_m7f04143e4f9795ed);
      this.facing = arg1_m7f04143e4f9795ed.getValue(HopperBlock.FACING);
   }

   @Override
   protected void setItems(NonNullList<ItemStack> arg0_me2b4fa6ef93d85a7) {
      this.items = arg0_me2b4fa6ef93d85a7;
   }

   private boolean isOnCustomCooldown() {
      return this.cooldownTime > 8;
   }

   public static ItemStack addItem(
      @Nullable Container arg0_me7f3b4943caa738f,
      Container arg1_me7f3b4943caa738f,
      ItemStack arg2_me7f3b4943caa738f,
      @Nullable Direction arg3_me7f3b4943caa738f
   ) {
      if (arg1_me7f3b4943caa738f instanceof WorldlyContainer local4_1_me7f3b4943caa738f && arg3_me7f3b4943caa738f != null) {
         int[] local5_2_me7f3b4943caa738f = local4_1_me7f3b4943caa738f.getSlotsForFace(arg3_me7f3b4943caa738f);

         for (int local6_3_me7f3b4943caa738f = 0;
            local6_3_me7f3b4943caa738f < local5_2_me7f3b4943caa738f.length && !arg2_me7f3b4943caa738f.isEmpty();
            local6_3_me7f3b4943caa738f++
         ) {
            arg2_me7f3b4943caa738f = tryMoveInItem(
               arg0_me7f3b4943caa738f,
               arg1_me7f3b4943caa738f,
               arg2_me7f3b4943caa738f,
               local5_2_me7f3b4943caa738f[local6_3_me7f3b4943caa738f],
               arg3_me7f3b4943caa738f
            );
         }

         return arg2_me7f3b4943caa738f;
      } else {
         int local4_6_me7f3b4943caa738f = arg1_me7f3b4943caa738f.getContainerSize();

         for (int local5_7_me7f3b4943caa738f = 0;
            local5_7_me7f3b4943caa738f < local4_6_me7f3b4943caa738f && !arg2_me7f3b4943caa738f.isEmpty();
            local5_7_me7f3b4943caa738f++
         ) {
            arg2_me7f3b4943caa738f = tryMoveInItem(
               arg0_me7f3b4943caa738f, arg1_me7f3b4943caa738f, arg2_me7f3b4943caa738f, local5_7_me7f3b4943caa738f, arg3_me7f3b4943caa738f
            );
         }

         return arg2_me7f3b4943caa738f;
      }
   }

   private static boolean canMergeItems(ItemStack arg0_m655d072d2f567b26, ItemStack arg1_m655d072d2f567b26) {
      return arg0_m655d072d2f567b26.getCount() <= arg0_m655d072d2f567b26.getMaxStackSize()
         && ItemStack.isSameItemSameComponents(arg0_m655d072d2f567b26, arg1_m655d072d2f567b26);
   }

   private boolean isOnCooldown() {
      return this.cooldownTime > 0;
   }

   @Override
   protected void saveAdditional(CompoundTag arg0_m286156585c2f8de5, HolderLookup.Provider arg1_m286156585c2f8de5) {
      super.saveAdditional(arg0_m286156585c2f8de5, arg1_m286156585c2f8de5);
      if (!this.trySaveLootTable(arg0_m286156585c2f8de5)) {
         ContainerHelper.saveAllItems(arg0_m286156585c2f8de5, this.items, arg1_m286156585c2f8de5);
      }

      arg0_m286156585c2f8de5.putInt("TransferCooldown", this.cooldownTime);
   }

   @Override
   public boolean isGridAligned() {
      return true;
   }

   public static void pushItemsTick(
      Level arg0_md9fb3507ee475934, BlockPos arg1_md9fb3507ee475934, BlockState arg2_md9fb3507ee475934, HopperBlockEntity arg3_md9fb3507ee475934
   ) {
      arg3_md9fb3507ee475934.cooldownTime--;
      arg3_md9fb3507ee475934.tickedGameTime = arg0_md9fb3507ee475934.getGameTime();
      if (!arg3_md9fb3507ee475934.isOnCooldown()) {
         arg3_md9fb3507ee475934.setCooldown(0);
         tryMoveItems(
            arg0_md9fb3507ee475934,
            arg1_md9fb3507ee475934,
            arg2_md9fb3507ee475934,
            arg3_md9fb3507ee475934,
            () -> suckInItems(arg0_md9fb3507ee475934, arg3_md9fb3507ee475934)
         );
      }
   }

   public static List<ItemEntity> getItemsAtAndAbove(Level arg0_m01735023a0ddaa2e, Hopper arg1_m01735023a0ddaa2e) {
      AABB local2_1_m01735023a0ddaa2e = arg1_m01735023a0ddaa2e.getSuckAabb()
         .move(arg1_m01735023a0ddaa2e.getLevelX() - 0.5, arg1_m01735023a0ddaa2e.getLevelY() - 0.5, arg1_m01735023a0ddaa2e.getLevelZ() - 0.5);
      return arg0_m01735023a0ddaa2e.getEntitiesOfClass(ItemEntity.class, local2_1_m01735023a0ddaa2e, EntitySelector.ENTITY_STILL_ALIVE);
   }

   @Override
   protected Component getDefaultName() {
      return Component.translatable("container.hopper");
   }

   @Nullable
   private static Container getBlockContainer(Level arg0_m4f76c7c112bf22d7, BlockPos arg1_m4f76c7c112bf22d7, BlockState arg2_m4f76c7c112bf22d7) {
      Block local3_1_m4f76c7c112bf22d7 = arg2_m4f76c7c112bf22d7.getBlock();
      if (local3_1_m4f76c7c112bf22d7 instanceof WorldlyContainerHolder) {
         return ((WorldlyContainerHolder)local3_1_m4f76c7c112bf22d7).getContainer(arg2_m4f76c7c112bf22d7, arg0_m4f76c7c112bf22d7, arg1_m4f76c7c112bf22d7);
      }

      if (arg2_m4f76c7c112bf22d7.hasBlockEntity()
         && arg0_m4f76c7c112bf22d7.getBlockEntity(arg1_m4f76c7c112bf22d7) instanceof Container local4_3_m4f76c7c112bf22d7) {
         if (local4_3_m4f76c7c112bf22d7 instanceof ChestBlockEntity && local3_1_m4f76c7c112bf22d7 instanceof ChestBlock) {
            local4_3_m4f76c7c112bf22d7 = ChestBlock.getContainer(
               (ChestBlock)local3_1_m4f76c7c112bf22d7, arg2_m4f76c7c112bf22d7, arg0_m4f76c7c112bf22d7, arg1_m4f76c7c112bf22d7, true
            );
         }

         return local4_3_m4f76c7c112bf22d7;
      } else {
         return null;
      }
   }

   private boolean inventoryFull() {
      for (ItemStack local2_2_m777e587f19349f65 : this.items) {
         if (local2_2_m777e587f19349f65.isEmpty() || local2_2_m777e587f19349f65.getCount() != local2_2_m777e587f19349f65.getMaxStackSize()) {
            return false;
         }
      }

      return true;
   }

   @Override
   public double getLevelY() {
      return this.worldPosition.getY() + 0.5;
   }

   @Override
   public int getContainerSize() {
      return this.items.size();
   }

   @Override
   protected AbstractContainerMenu createMenu(int arg0_m02fce845c5389a89, Inventory arg1_m02fce845c5389a89) {
      return new HopperMenu(arg0_m02fce845c5389a89, arg1_m02fce845c5389a89, this);
   }

   public static void entityInside(
      Level arg0_mdb9e83737e2adaf1,
      BlockPos arg1_mdb9e83737e2adaf1,
      BlockState arg2_mdb9e83737e2adaf1,
      Entity arg3_mdb9e83737e2adaf1,
      HopperBlockEntity arg4_mdb9e83737e2adaf1
   ) {
      if (arg3_mdb9e83737e2adaf1 instanceof ItemEntity local5_1_mdb9e83737e2adaf1
         && !local5_1_mdb9e83737e2adaf1.getItem().isEmpty()
         && arg3_mdb9e83737e2adaf1.getBoundingBox()
            .move(-arg1_mdb9e83737e2adaf1.getX(), -arg1_mdb9e83737e2adaf1.getY(), -arg1_mdb9e83737e2adaf1.getZ())
            .intersects(arg4_mdb9e83737e2adaf1.getSuckAabb())) {
         tryMoveItems(
            arg0_mdb9e83737e2adaf1,
            arg1_mdb9e83737e2adaf1,
            arg2_mdb9e83737e2adaf1,
            arg4_mdb9e83737e2adaf1,
            () -> addItem(arg4_mdb9e83737e2adaf1, local5_1_mdb9e83737e2adaf1)
         );
      }
   }

   private void setCooldown(int arg0_m338339f0abdfa778) {
      this.cooldownTime = arg0_m338339f0abdfa778;
   }

   private static boolean isFullContainer(Container arg0_m87b5d3cd83abd874, Direction arg1_m87b5d3cd83abd874) {
      int[] local2_1_m87b5d3cd83abd874 = getSlots(arg0_m87b5d3cd83abd874, arg1_m87b5d3cd83abd874);

      for (int local6_3_m87b5d3cd83abd874 : local2_1_m87b5d3cd83abd874) {
         ItemStack local7_4_m87b5d3cd83abd874 = arg0_m87b5d3cd83abd874.getItem(local6_3_m87b5d3cd83abd874);
         if (local7_4_m87b5d3cd83abd874.getCount() < local7_4_m87b5d3cd83abd874.getMaxStackSize()) {
            return false;
         }
      }

      return true;
   }

   @Nullable
   private static Container getEntityContainer(
      Level arg0_me6c95924fb63ce59, double arg1_me6c95924fb63ce59, double arg2_me6c95924fb63ce59, double arg3_me6c95924fb63ce59
   ) {
      List<Entity> local7_1_me6c95924fb63ce59 = arg0_me6c95924fb63ce59.getEntities(
         (Entity)null,
         new AABB(
            arg1_me6c95924fb63ce59 - 0.5,
            arg2_me6c95924fb63ce59 - 0.5,
            arg3_me6c95924fb63ce59 - 0.5,
            arg1_me6c95924fb63ce59 + 0.5,
            arg2_me6c95924fb63ce59 + 0.5,
            arg3_me6c95924fb63ce59 + 0.5
         ),
         EntitySelector.CONTAINER_ENTITY_SELECTOR
      );
      return !local7_1_me6c95924fb63ce59.isEmpty()
         ? (Container)local7_1_me6c95924fb63ce59.get(arg0_me6c95924fb63ce59.random.nextInt(local7_1_me6c95924fb63ce59.size()))
         : null;
   }

   @Override
   protected NonNullList<ItemStack> getItems() {
      return this.items;
   }

   @Nullable
   private static Container getAttachedContainer(Level arg0_m5fdac59824171ecd, BlockPos arg1_m5fdac59824171ecd, HopperBlockEntity arg2_m5fdac59824171ecd) {
      return getContainerAt(arg0_m5fdac59824171ecd, arg1_m5fdac59824171ecd.relative(arg2_m5fdac59824171ecd.facing));
   }

   @Nullable
   public static Container getContainerAt(Level arg0_mca6da94024187f2c, BlockPos arg1_mca6da94024187f2c) {
      return getContainerAt(
         arg0_mca6da94024187f2c,
         arg1_mca6da94024187f2c,
         arg0_mca6da94024187f2c.getBlockState(arg1_mca6da94024187f2c),
         arg1_mca6da94024187f2c.getX() + 0.5,
         arg1_mca6da94024187f2c.getY() + 0.5,
         arg1_mca6da94024187f2c.getZ() + 0.5
      );
   }

   private static boolean tryTakeInItemFromSlot(
      Hopper arg0_mbd7f89fe5ebcb84f, Container arg1_mbd7f89fe5ebcb84f, int arg2_mbd7f89fe5ebcb84f, Direction arg3_mbd7f89fe5ebcb84f
   ) {
      ItemStack local4_1_mbd7f89fe5ebcb84f = arg1_mbd7f89fe5ebcb84f.getItem(arg2_mbd7f89fe5ebcb84f);
      if (!local4_1_mbd7f89fe5ebcb84f.isEmpty()
         && canTakeItemFromContainer(arg0_mbd7f89fe5ebcb84f, arg1_mbd7f89fe5ebcb84f, local4_1_mbd7f89fe5ebcb84f, arg2_mbd7f89fe5ebcb84f, arg3_mbd7f89fe5ebcb84f)
         )
       {
         int local5_2_mbd7f89fe5ebcb84f = local4_1_mbd7f89fe5ebcb84f.getCount();
         ItemStack local6_3_mbd7f89fe5ebcb84f = addItem(
            arg1_mbd7f89fe5ebcb84f, arg0_mbd7f89fe5ebcb84f, arg1_mbd7f89fe5ebcb84f.removeItem(arg2_mbd7f89fe5ebcb84f, 1), null
         );
         if (local6_3_mbd7f89fe5ebcb84f.isEmpty()) {
            arg1_mbd7f89fe5ebcb84f.setChanged();
            return true;
         }

         local4_1_mbd7f89fe5ebcb84f.setCount(local5_2_mbd7f89fe5ebcb84f);
         if (local5_2_mbd7f89fe5ebcb84f == 1) {
            arg1_mbd7f89fe5ebcb84f.setItem(arg2_mbd7f89fe5ebcb84f, local4_1_mbd7f89fe5ebcb84f);
         }
      }

      return false;
   }

   private static boolean ejectItems(Level arg0_m339e4aafb39c778d, BlockPos arg1_m339e4aafb39c778d, HopperBlockEntity arg2_m339e4aafb39c778d) {
      Container local3_1_m339e4aafb39c778d = getAttachedContainer(arg0_m339e4aafb39c778d, arg1_m339e4aafb39c778d, arg2_m339e4aafb39c778d);
      if (local3_1_m339e4aafb39c778d == null) {
         return false;
      }

      Direction local4_3_m339e4aafb39c778d = arg2_m339e4aafb39c778d.facing.getOpposite();
      if (isFullContainer(local3_1_m339e4aafb39c778d, local4_3_m339e4aafb39c778d)) {
         return false;
      }

      for (int local5_5_m339e4aafb39c778d = 0; local5_5_m339e4aafb39c778d < arg2_m339e4aafb39c778d.getContainerSize(); local5_5_m339e4aafb39c778d++) {
         ItemStack local6_6_m339e4aafb39c778d = arg2_m339e4aafb39c778d.getItem(local5_5_m339e4aafb39c778d);
         if (!local6_6_m339e4aafb39c778d.isEmpty()) {
            int local7_7_m339e4aafb39c778d = local6_6_m339e4aafb39c778d.getCount();
            ItemStack local8_8_m339e4aafb39c778d = addItem(
               arg2_m339e4aafb39c778d, local3_1_m339e4aafb39c778d, arg2_m339e4aafb39c778d.removeItem(local5_5_m339e4aafb39c778d, 1), local4_3_m339e4aafb39c778d
            );
            if (local8_8_m339e4aafb39c778d.isEmpty()) {
               local3_1_m339e4aafb39c778d.setChanged();
               return true;
            }

            local6_6_m339e4aafb39c778d.setCount(local7_7_m339e4aafb39c778d);
            if (local7_7_m339e4aafb39c778d == 1) {
               arg2_m339e4aafb39c778d.setItem(local5_5_m339e4aafb39c778d, local6_6_m339e4aafb39c778d);
            }
         }
      }

      return false;
   }

   @Nullable
   private static Container getSourceContainer(
      Level arg0_ma6165fd070ea986a, Hopper arg1_ma6165fd070ea986a, BlockPos arg2_ma6165fd070ea986a, BlockState arg3_ma6165fd070ea986a
   ) {
      return getContainerAt(
         arg0_ma6165fd070ea986a,
         arg2_ma6165fd070ea986a,
         arg3_ma6165fd070ea986a,
         arg1_ma6165fd070ea986a.getLevelX(),
         arg1_ma6165fd070ea986a.getLevelY() + 1.0,
         arg1_ma6165fd070ea986a.getLevelZ()
      );
   }

   @Override
   public double getLevelZ() {
      return this.worldPosition.getZ() + 0.5;
   }

   @Override
   public ItemStack removeItem(int arg0_m3d914686eb4b4d3d, int arg1_m3d914686eb4b4d3d) {
      this.unpackLootTable(null);
      return ContainerHelper.removeItem(this.getItems(), arg0_m3d914686eb4b4d3d, arg1_m3d914686eb4b4d3d);
   }

   private static boolean canTakeItemFromContainer(
      Container arg0_mf9b94117894b44f1,
      Container arg1_mf9b94117894b44f1,
      ItemStack arg2_mf9b94117894b44f1,
      int arg3_mf9b94117894b44f1,
      Direction arg4_mf9b94117894b44f1
   ) {
      return !arg1_mf9b94117894b44f1.canTakeItem(arg0_mf9b94117894b44f1, arg3_mf9b94117894b44f1, arg2_mf9b94117894b44f1)
         ? false
         : !(
            arg1_mf9b94117894b44f1 instanceof WorldlyContainer local5_2_mf9b94117894b44f1
               && !local5_2_mf9b94117894b44f1.canTakeItemThroughFace(arg3_mf9b94117894b44f1, arg2_mf9b94117894b44f1, arg4_mf9b94117894b44f1)
         );
   }

   public static boolean addItem(Container arg0_m3cde7a00b907ce6c, ItemEntity arg1_m3cde7a00b907ce6c) {
      boolean local2_1_m3cde7a00b907ce6c = false;
      ItemStack local3_2_m3cde7a00b907ce6c = arg1_m3cde7a00b907ce6c.getItem().copy();
      ItemStack local4_3_m3cde7a00b907ce6c = addItem(null, arg0_m3cde7a00b907ce6c, local3_2_m3cde7a00b907ce6c, null);
      if (local4_3_m3cde7a00b907ce6c.isEmpty()) {
         local2_1_m3cde7a00b907ce6c = true;
         arg1_m3cde7a00b907ce6c.setItem(ItemStack.EMPTY);
         arg1_m3cde7a00b907ce6c.discard();
      } else {
         arg1_m3cde7a00b907ce6c.setItem(local4_3_m3cde7a00b907ce6c);
      }

      return local2_1_m3cde7a00b907ce6c;
   }

   @Override
   public double getLevelX() {
      return this.worldPosition.getX() + 0.5;
   }

   public static boolean suckInItems(Level arg0_m0207bb28ec82027b, Hopper arg1_m0207bb28ec82027b) {
      BlockPos local2_1_m0207bb28ec82027b = BlockPos.containing(
         arg1_m0207bb28ec82027b.getLevelX(), arg1_m0207bb28ec82027b.getLevelY() + 1.0, arg1_m0207bb28ec82027b.getLevelZ()
      );
      BlockState local3_2_m0207bb28ec82027b = arg0_m0207bb28ec82027b.getBlockState(local2_1_m0207bb28ec82027b);
      Container local4_3_m0207bb28ec82027b = getSourceContainer(
         arg0_m0207bb28ec82027b, arg1_m0207bb28ec82027b, local2_1_m0207bb28ec82027b, local3_2_m0207bb28ec82027b
      );
      if (local4_3_m0207bb28ec82027b != null) {
         Direction local5_4_m0207bb28ec82027b = Direction.DOWN;

         for (int local9_6_m0207bb28ec82027b : getSlots(local4_3_m0207bb28ec82027b, local5_4_m0207bb28ec82027b)) {
            if (tryTakeInItemFromSlot(arg1_m0207bb28ec82027b, local4_3_m0207bb28ec82027b, local9_6_m0207bb28ec82027b, local5_4_m0207bb28ec82027b)) {
               return true;
            }
         }

         return false;
      } else {
         boolean local5_12_m0207bb28ec82027b = arg1_m0207bb28ec82027b.isGridAligned()
            && local3_2_m0207bb28ec82027b.isCollisionShapeFullBlock(arg0_m0207bb28ec82027b, local2_1_m0207bb28ec82027b)
            && !local3_2_m0207bb28ec82027b.is(BlockTags.DOES_NOT_BLOCK_HOPPERS);
         if (!local5_12_m0207bb28ec82027b) {
            for (ItemEntity local7_14_m0207bb28ec82027b : getItemsAtAndAbove(arg0_m0207bb28ec82027b, arg1_m0207bb28ec82027b)) {
               if (addItem(arg1_m0207bb28ec82027b, local7_14_m0207bb28ec82027b)) {
                  return true;
               }
            }
         }

         return false;
      }
   }
}
