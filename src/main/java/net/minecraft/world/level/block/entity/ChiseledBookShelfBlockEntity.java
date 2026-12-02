package net.minecraft.world.level.block.entity;

import com.mojang.logging.LogUtils;
import java.util.Objects;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.ChiseledBookShelfBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import org.slf4j.Logger;

public class ChiseledBookShelfBlockEntity extends BlockEntity implements Container {
   public static final int MAX_BOOKS_IN_STORAGE = 6;
   private static final Logger LOGGER = LogUtils.getLogger();
   private final NonNullList<ItemStack> items = NonNullList.withSize(6, ItemStack.EMPTY);
   private int lastInteractedSlot = -1;

   @Override
   protected void saveAdditional(CompoundTag arg0_md35f052c4f606dea, HolderLookup.Provider arg1_md35f052c4f606dea) {
      super.saveAdditional(arg0_md35f052c4f606dea, arg1_md35f052c4f606dea);
      ContainerHelper.saveAllItems(arg0_md35f052c4f606dea, this.items, true, arg1_md35f052c4f606dea);
      arg0_md35f052c4f606dea.putInt("last_interacted_slot", this.lastInteractedSlot);
   }

   @Override
   public void setItem(int arg0_m46a598750eece2a6, ItemStack arg1_m46a598750eece2a6) {
      if (arg1_m46a598750eece2a6.is(ItemTags.BOOKSHELF_BOOKS)) {
         this.items.set(arg0_m46a598750eece2a6, arg1_m46a598750eece2a6);
         this.updateState(arg0_m46a598750eece2a6);
      } else if (arg1_m46a598750eece2a6.isEmpty()) {
         this.removeItem(arg0_m46a598750eece2a6, 1);
      }
   }

   @Override
   public boolean isEmpty() {
      return this.items.stream().allMatch(ItemStack::isEmpty);
   }

   @Override
   public ItemStack getItem(int arg0_m6f86ea1b06686b99) {
      return this.items.get(arg0_m6f86ea1b06686b99);
   }

   @Override
   public int getMaxStackSize() {
      return 1;
   }

   @Override
   public int getContainerSize() {
      return 6;
   }

   @Override
   protected void applyImplicitComponents(BlockEntity.DataComponentInput arg0_m52efffadf206c9c8) {
      super.applyImplicitComponents(arg0_m52efffadf206c9c8);
      arg0_m52efffadf206c9c8.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(this.items);
   }

   @Override
   protected void collectImplicitComponents(DataComponentMap.Builder arg0_md511e06723adf42c) {
      super.collectImplicitComponents(arg0_md511e06723adf42c);
      arg0_md511e06723adf42c.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(this.items));
   }

   @Override
   public boolean canPlaceItem(int arg0_mbea0a1670fa40936, ItemStack arg1_mbea0a1670fa40936) {
      return arg1_mbea0a1670fa40936.is(ItemTags.BOOKSHELF_BOOKS)
         && this.getItem(arg0_mbea0a1670fa40936).isEmpty()
         && arg1_mbea0a1670fa40936.getCount() == this.getMaxStackSize();
   }

   @Override
   protected void loadAdditional(CompoundTag arg0_mccf2c7f2c578a4bd, HolderLookup.Provider arg1_mccf2c7f2c578a4bd) {
      super.loadAdditional(arg0_mccf2c7f2c578a4bd, arg1_mccf2c7f2c578a4bd);
      this.items.clear();
      ContainerHelper.loadAllItems(arg0_mccf2c7f2c578a4bd, this.items, arg1_mccf2c7f2c578a4bd);
      this.lastInteractedSlot = arg0_mccf2c7f2c578a4bd.getInt("last_interacted_slot");
   }

   @Override
   public void clearContent() {
      this.items.clear();
   }

   private void updateState(int arg0_m1d813468b803ce76) {
      if (arg0_m1d813468b803ce76 >= 0 && arg0_m1d813468b803ce76 < 6) {
         this.lastInteractedSlot = arg0_m1d813468b803ce76;
         BlockState local2_1_m1d813468b803ce76 = this.getBlockState();

         for (int local3_2_m1d813468b803ce76 = 0;
            local3_2_m1d813468b803ce76 < ChiseledBookShelfBlock.SLOT_OCCUPIED_PROPERTIES.size();
            local3_2_m1d813468b803ce76++
         ) {
            boolean local4_5_m1d813468b803ce76 = !this.getItem(local3_2_m1d813468b803ce76).isEmpty();
            BooleanProperty local5_6_m1d813468b803ce76 = ChiseledBookShelfBlock.SLOT_OCCUPIED_PROPERTIES.get(local3_2_m1d813468b803ce76);
            local2_1_m1d813468b803ce76 = local2_1_m1d813468b803ce76.setValue(local5_6_m1d813468b803ce76, local4_5_m1d813468b803ce76);
         }

         Objects.requireNonNull(this.level).setBlock(this.worldPosition, local2_1_m1d813468b803ce76, 3);
         this.level.gameEvent(GameEvent.BLOCK_CHANGE, this.worldPosition, GameEvent.Context.of(local2_1_m1d813468b803ce76));
      } else {
         LOGGER.error("Expected slot 0-5, got {}", arg0_m1d813468b803ce76);
      }
   }

   @Override
   public ItemStack removeItem(int arg0_mab5bb44b963a8768, int arg1_mab5bb44b963a8768) {
      ItemStack local3_1_mab5bb44b963a8768 = Objects.requireNonNullElse(this.items.get(arg0_mab5bb44b963a8768), ItemStack.EMPTY);
      this.items.set(arg0_mab5bb44b963a8768, ItemStack.EMPTY);
      if (!local3_1_mab5bb44b963a8768.isEmpty()) {
         this.updateState(arg0_mab5bb44b963a8768);
      }

      return local3_1_mab5bb44b963a8768;
   }

   public int getLastInteractedSlot() {
      return this.lastInteractedSlot;
   }

   @Override
   public boolean canTakeItem(Container arg0_m2aec3806217fc941, int arg1_m2aec3806217fc941, ItemStack arg2_m2aec3806217fc941) {
      return arg0_m2aec3806217fc941.hasAnyMatching(
         arg2_m692b322a8c4cb4b6 -> arg2_m692b322a8c4cb4b6.isEmpty()
            ? true
            : ItemStack.isSameItemSameComponents(arg2_m2aec3806217fc941, arg2_m692b322a8c4cb4b6)
               && arg2_m692b322a8c4cb4b6.getCount() + arg2_m2aec3806217fc941.getCount() <= arg0_m2aec3806217fc941.getMaxStackSize(arg2_m692b322a8c4cb4b6)
      );
   }

   public int count() {
      return (int)this.items.stream().filter(Predicate.not(ItemStack::isEmpty)).count();
   }

   public ChiseledBookShelfBlockEntity(BlockPos arg0_ma3449448972644f3, BlockState arg1_ma3449448972644f3) {
      super(BlockEntityType.CHISELED_BOOKSHELF, arg0_ma3449448972644f3, arg1_ma3449448972644f3);
   }

   @Override
   public ItemStack removeItemNoUpdate(int arg0_ma53573ae4dd13db7) {
      return this.removeItem(arg0_ma53573ae4dd13db7, 1);
   }

   @Override
   public boolean stillValid(Player arg0_m11334da3beede2b4) {
      return Container.stillValidBlockEntity(this, arg0_m11334da3beede2b4);
   }

   @Override
   public void removeComponentsFromTag(CompoundTag arg0_m279be96ee4d4e427) {
      arg0_m279be96ee4d4e427.remove("Items");
   }
}
