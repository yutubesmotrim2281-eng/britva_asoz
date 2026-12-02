package net.minecraft.world.level.block.entity;

import java.util.List;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ShulkerBoxBlockEntity extends RandomizableContainerBlockEntity implements WorldlyContainer {
   public static final int COLUMNS = 9;
   public static final int ROWS = 3;
   public static final int CONTAINER_SIZE = 27;
   public static final int EVENT_SET_OPEN_COUNT = 1;
   public static final int OPENING_TICK_LENGTH = 10;
   public static final float MAX_LID_HEIGHT = 0.5F;
   public static final float MAX_LID_ROTATION = 270.0F;
   private static final int[] SLOTS = IntStream.range(0, 27).toArray();
   private NonNullList<ItemStack> itemStacks = NonNullList.withSize(27, ItemStack.EMPTY);
   private int openCount;
   private ShulkerBoxBlockEntity.AnimationStatus animationStatus = ShulkerBoxBlockEntity.AnimationStatus.CLOSED;
   private float progress;
   private float progressOld;
   @Nullable
   private final DyeColor color;

   private void moveCollidedEntities(Level arg0_m56c11bb6e3c3c984, BlockPos arg1_m56c11bb6e3c3c984, BlockState arg2_m56c11bb6e3c3c984) {
      if (arg2_m56c11bb6e3c3c984.getBlock() instanceof ShulkerBoxBlock) {
         Direction local4_1_m56c11bb6e3c3c984 = arg2_m56c11bb6e3c3c984.getValue(ShulkerBoxBlock.FACING);
         AABB local5_2_m56c11bb6e3c3c984 = Shulker.getProgressDeltaAabb(
            1.0F, local4_1_m56c11bb6e3c3c984, this.progressOld, this.progress, arg1_m56c11bb6e3c3c984.getBottomCenter()
         );
         List<Entity> local6_3_m56c11bb6e3c3c984 = arg0_m56c11bb6e3c3c984.getEntities(null, local5_2_m56c11bb6e3c3c984);
         if (!local6_3_m56c11bb6e3c3c984.isEmpty()) {
            for (Entity local8_5_m56c11bb6e3c3c984 : local6_3_m56c11bb6e3c3c984) {
               if (local8_5_m56c11bb6e3c3c984.getPistonPushReaction() != PushReaction.IGNORE) {
                  local8_5_m56c11bb6e3c3c984.move(
                     MoverType.SHULKER_BOX,
                     new Vec3(
                        (local5_2_m56c11bb6e3c3c984.getXsize() + 0.01) * local4_1_m56c11bb6e3c3c984.getStepX(),
                        (local5_2_m56c11bb6e3c3c984.getYsize() + 0.01) * local4_1_m56c11bb6e3c3c984.getStepY(),
                        (local5_2_m56c11bb6e3c3c984.getZsize() + 0.01) * local4_1_m56c11bb6e3c3c984.getStepZ()
                     )
                  );
               }
            }
         }
      }
   }

   private void updateAnimation(Level arg0_mbf20acdc44534f7d, BlockPos arg1_mbf20acdc44534f7d, BlockState arg2_mbf20acdc44534f7d) {
      this.progressOld = this.progress;
      switch (this.animationStatus) {
         case CLOSED:
            this.progress = 0.0F;
            break;
         case OPENING:
            this.progress += 0.1F;
            if (this.progressOld == 0.0F) {
               doNeighborUpdates(arg0_mbf20acdc44534f7d, arg1_mbf20acdc44534f7d, arg2_mbf20acdc44534f7d);
            }

            if (this.progress >= 1.0F) {
               this.animationStatus = ShulkerBoxBlockEntity.AnimationStatus.OPENED;
               this.progress = 1.0F;
               doNeighborUpdates(arg0_mbf20acdc44534f7d, arg1_mbf20acdc44534f7d, arg2_mbf20acdc44534f7d);
            }

            this.moveCollidedEntities(arg0_mbf20acdc44534f7d, arg1_mbf20acdc44534f7d, arg2_mbf20acdc44534f7d);
            break;
         case OPENED:
            this.progress = 1.0F;
            break;
         case CLOSING:
            this.progress -= 0.1F;
            if (this.progressOld == 1.0F) {
               doNeighborUpdates(arg0_mbf20acdc44534f7d, arg1_mbf20acdc44534f7d, arg2_mbf20acdc44534f7d);
            }

            if (this.progress <= 0.0F) {
               this.animationStatus = ShulkerBoxBlockEntity.AnimationStatus.CLOSED;
               this.progress = 0.0F;
               doNeighborUpdates(arg0_mbf20acdc44534f7d, arg1_mbf20acdc44534f7d, arg2_mbf20acdc44534f7d);
            }
      }
   }

   @Override
   protected NonNullList<ItemStack> getItems() {
      return this.itemStacks;
   }

   @Override
   public void stopOpen(Player arg0_m036a26be558caab3) {
      if (!this.remove && !arg0_m036a26be558caab3.isSpectator()) {
         this.openCount--;
         this.level.blockEvent(this.worldPosition, this.getBlockState().getBlock(), 1, this.openCount);
         if (this.openCount <= 0) {
            this.level.gameEvent(arg0_m036a26be558caab3, GameEvent.CONTAINER_CLOSE, this.worldPosition);
            this.level
               .playSound(
                  (Player)null, this.worldPosition, SoundEvents.SHULKER_BOX_CLOSE, SoundSource.BLOCKS, 0.5F, this.level.random.nextFloat() * 0.1F + 0.9F
               );
         }
      }
   }

   public static void tick(
      Level arg0_m96533a5ddb263302, BlockPos arg1_m96533a5ddb263302, BlockState arg2_m96533a5ddb263302, ShulkerBoxBlockEntity arg3_m96533a5ddb263302
   ) {
      arg3_m96533a5ddb263302.updateAnimation(arg0_m96533a5ddb263302, arg1_m96533a5ddb263302, arg2_m96533a5ddb263302);
   }

   @Override
   public void startOpen(Player arg0_m9d44a32922c8a76e) {
      if (!this.remove && !arg0_m9d44a32922c8a76e.isSpectator()) {
         if (this.openCount < 0) {
            this.openCount = 0;
         }

         this.openCount++;
         this.level.blockEvent(this.worldPosition, this.getBlockState().getBlock(), 1, this.openCount);
         if (this.openCount == 1) {
            this.level.gameEvent(arg0_m9d44a32922c8a76e, GameEvent.CONTAINER_OPEN, this.worldPosition);
            this.level
               .playSound((Player)null, this.worldPosition, SoundEvents.SHULKER_BOX_OPEN, SoundSource.BLOCKS, 0.5F, this.level.random.nextFloat() * 0.1F + 0.9F);
         }
      }
   }

   public AABB getBoundingBox(BlockState arg0_m59672675d221a242) {
      Vec3 local2_1_m59672675d221a242 = new Vec3(0.5, 0.0, 0.5);
      return Shulker.getProgressAabb(1.0F, arg0_m59672675d221a242.getValue(ShulkerBoxBlock.FACING), 0.5F * this.getProgress(1.0F), local2_1_m59672675d221a242);
   }

   @Override
   public int getContainerSize() {
      return this.itemStacks.size();
   }

   @Override
   public int[] getSlotsForFace(Direction arg0_m16ef276f9def1847) {
      return SLOTS;
   }

   private static void doNeighborUpdates(Level arg0_m5238fb6800fd320f, BlockPos arg1_m5238fb6800fd320f, BlockState arg2_m5238fb6800fd320f) {
      arg2_m5238fb6800fd320f.updateNeighbourShapes(arg0_m5238fb6800fd320f, arg1_m5238fb6800fd320f, 3);
      arg0_m5238fb6800fd320f.updateNeighborsAt(arg1_m5238fb6800fd320f, arg2_m5238fb6800fd320f.getBlock());
   }

   @Override
   public boolean canPlaceItemThroughFace(int arg0_mc270ad6413d1bd97, ItemStack arg1_mc270ad6413d1bd97, @Nullable Direction arg2_mc270ad6413d1bd97) {
      return !(Block.byItem(arg1_mc270ad6413d1bd97.getItem()) instanceof ShulkerBoxBlock);
   }

   public ShulkerBoxBlockEntity(BlockPos arg0_mbeef0349730af904, BlockState arg1_mbeef0349730af904) {
      super(BlockEntityType.SHULKER_BOX, arg0_mbeef0349730af904, arg1_mbeef0349730af904);
      this.color = arg1_mbeef0349730af904.getBlock() instanceof ShulkerBoxBlock local3_1_mbeef0349730af904 ? local3_1_mbeef0349730af904.getColor() : null;
   }

   public boolean isClosed() {
      return this.animationStatus == ShulkerBoxBlockEntity.AnimationStatus.CLOSED;
   }

   public float getProgress(float arg0_m34c48bde99c426fa) {
      return Mth.lerp(arg0_m34c48bde99c426fa, this.progressOld, this.progress);
   }

   @Override
   public boolean canTakeItemThroughFace(int arg0_m1d837a2b6ed457e7, ItemStack arg1_m1d837a2b6ed457e7, Direction arg2_m1d837a2b6ed457e7) {
      return true;
   }

   @Override
   protected void saveAdditional(CompoundTag arg0_ma817b0bd5dd5184a, HolderLookup.Provider arg1_ma817b0bd5dd5184a) {
      super.saveAdditional(arg0_ma817b0bd5dd5184a, arg1_ma817b0bd5dd5184a);
      if (!this.trySaveLootTable(arg0_ma817b0bd5dd5184a)) {
         ContainerHelper.saveAllItems(arg0_ma817b0bd5dd5184a, this.itemStacks, false, arg1_ma817b0bd5dd5184a);
      }
   }

   @Override
   protected AbstractContainerMenu createMenu(int arg0_m9d892d064fc91f9a, Inventory arg1_m9d892d064fc91f9a) {
      return new ShulkerBoxMenu(arg0_m9d892d064fc91f9a, arg1_m9d892d064fc91f9a, this);
   }

   @Override
   protected void loadAdditional(CompoundTag arg0_m2eb866dfe17eed9b, HolderLookup.Provider arg1_m2eb866dfe17eed9b) {
      super.loadAdditional(arg0_m2eb866dfe17eed9b, arg1_m2eb866dfe17eed9b);
      this.loadFromTag(arg0_m2eb866dfe17eed9b, arg1_m2eb866dfe17eed9b);
   }

   @Override
   protected void setItems(NonNullList<ItemStack> arg0_m243a6acac2ca5014) {
      this.itemStacks = arg0_m243a6acac2ca5014;
   }

   @Override
   public boolean triggerEvent(int arg0_mfbddb9c3bebe0e24, int arg1_mfbddb9c3bebe0e24) {
      if (arg0_mfbddb9c3bebe0e24 == 1) {
         this.openCount = arg1_mfbddb9c3bebe0e24;
         if (arg1_mfbddb9c3bebe0e24 == 0) {
            this.animationStatus = ShulkerBoxBlockEntity.AnimationStatus.CLOSING;
         }

         if (arg1_mfbddb9c3bebe0e24 == 1) {
            this.animationStatus = ShulkerBoxBlockEntity.AnimationStatus.OPENING;
         }

         return true;
      } else {
         return super.triggerEvent(arg0_mfbddb9c3bebe0e24, arg1_mfbddb9c3bebe0e24);
      }
   }

   @Override
   protected Component getDefaultName() {
      return Component.translatable("container.shulkerBox");
   }

   @Nullable
   public DyeColor getColor() {
      return this.color;
   }

   public ShulkerBoxBlockEntity(@Nullable DyeColor arg0_mee563674caab4110, BlockPos arg1_mee563674caab4110, BlockState arg2_mee563674caab4110) {
      super(BlockEntityType.SHULKER_BOX, arg1_mee563674caab4110, arg2_mee563674caab4110);
      this.color = arg0_mee563674caab4110;
   }

   public void loadFromTag(CompoundTag arg0_mb68a88987afd39b9, HolderLookup.Provider arg1_mb68a88987afd39b9) {
      this.itemStacks = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
      if (!this.tryLoadLootTable(arg0_mb68a88987afd39b9) && arg0_mb68a88987afd39b9.contains("Items", 9)) {
         ContainerHelper.loadAllItems(arg0_mb68a88987afd39b9, this.itemStacks, arg1_mb68a88987afd39b9);
      }
   }

   public ShulkerBoxBlockEntity.AnimationStatus getAnimationStatus() {
      return this.animationStatus;
   }

   public enum AnimationStatus {
      CLOSED,
      OPENING,
      OPENED,
      CLOSING;
   }
}
