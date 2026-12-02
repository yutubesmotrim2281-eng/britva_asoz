package net.minecraft.world.level.block.entity;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.ticks.ContainerSingleItem;

public class DecoratedPotBlockEntity extends BlockEntity implements RandomizableContainer, ContainerSingleItem.BlockContainerSingleItem {
   public static final String TAG_SHERDS = "sherds";
   public static final String TAG_ITEM = "item";
   public static final int EVENT_POT_WOBBLES = 1;
   public long wobbleStartedAtTick;
   @Nullable
   public DecoratedPotBlockEntity.WobbleStyle lastWobbleStyle;
   private PotDecorations decorations;
   private ItemStack item = ItemStack.EMPTY;
   @Nullable
   protected ResourceKey<LootTable> lootTable;
   protected long lootTableSeed;

   @Override
   public BlockEntity getContainerBlockEntity() {
      return this;
   }

   public DecoratedPotBlockEntity(BlockPos arg0_m63ac27c02d274343, BlockState arg1_m63ac27c02d274343) {
      super(BlockEntityType.DECORATED_POT, arg0_m63ac27c02d274343, arg1_m63ac27c02d274343);
      this.decorations = PotDecorations.EMPTY;
   }

   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   public static ItemStack createDecoratedPotItem(PotDecorations arg0_mee618b236df85192) {
      ItemStack local1_1_mee618b236df85192 = Items.DECORATED_POT.getDefaultInstance();
      local1_1_mee618b236df85192.set(DataComponents.POT_DECORATIONS, arg0_mee618b236df85192);
      return local1_1_mee618b236df85192;
   }

   @Override
   public ItemStack getTheItem() {
      this.unpackLootTable(null);
      return this.item;
   }

   @Override
   public ItemStack splitTheItem(int arg0_m80c41a1d9f6f6a19) {
      this.unpackLootTable(null);
      ItemStack local2_1_m80c41a1d9f6f6a19 = this.item.split(arg0_m80c41a1d9f6f6a19);
      if (this.item.isEmpty()) {
         this.item = ItemStack.EMPTY;
      }

      return local2_1_m80c41a1d9f6f6a19;
   }

   @Override
   public void setLootTableSeed(long arg0_mfc5ccf9bbea789e4) {
      this.lootTableSeed = arg0_mfc5ccf9bbea789e4;
   }

   public void wobble(DecoratedPotBlockEntity.WobbleStyle arg0_mdaac7505e52431de) {
      if (this.level != null && !this.level.isClientSide()) {
         this.level.blockEvent(this.getBlockPos(), this.getBlockState().getBlock(), 1, arg0_mdaac7505e52431de.ordinal());
      }
   }

   @Override
   public void removeComponentsFromTag(CompoundTag arg0_m9f2ed62c8babb0d1) {
      super.removeComponentsFromTag(arg0_m9f2ed62c8babb0d1);
      arg0_m9f2ed62c8babb0d1.remove("sherds");
      arg0_m9f2ed62c8babb0d1.remove("item");
   }

   @Override
   public void setTheItem(ItemStack arg0_m52c2c30cc630a782) {
      this.unpackLootTable(null);
      this.item = arg0_m52c2c30cc630a782;
   }

   @Override
   public long getLootTableSeed() {
      return this.lootTableSeed;
   }

   @Override
   public void setLootTable(@Nullable ResourceKey<LootTable> arg0_m50dddeb2761a7553) {
      this.lootTable = arg0_m50dddeb2761a7553;
   }

   @Override
   protected void saveAdditional(CompoundTag arg0_mb97204f1b2acc565, HolderLookup.Provider arg1_mb97204f1b2acc565) {
      super.saveAdditional(arg0_mb97204f1b2acc565, arg1_mb97204f1b2acc565);
      this.decorations.save(arg0_mb97204f1b2acc565);
      if (!this.trySaveLootTable(arg0_mb97204f1b2acc565) && !this.item.isEmpty()) {
         arg0_mb97204f1b2acc565.put("item", this.item.save(arg1_mb97204f1b2acc565));
      }
   }

   @Override
   public CompoundTag getUpdateTag(HolderLookup.Provider arg0_m6562b04fd4474f36) {
      return this.saveCustomOnly(arg0_m6562b04fd4474f36);
   }

   @Override
   protected void applyImplicitComponents(BlockEntity.DataComponentInput arg0_m0dfe21cd3ebd4b51) {
      super.applyImplicitComponents(arg0_m0dfe21cd3ebd4b51);
      this.decorations = arg0_m0dfe21cd3ebd4b51.getOrDefault(DataComponents.POT_DECORATIONS, PotDecorations.EMPTY);
      this.item = arg0_m0dfe21cd3ebd4b51.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyOne();
   }

   public Direction getDirection() {
      return this.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
   }

   @Override
   public boolean triggerEvent(int arg0_mb667b05ebcd0185a, int arg1_mb667b05ebcd0185a) {
      if (this.level != null
         && arg0_mb667b05ebcd0185a == 1
         && arg1_mb667b05ebcd0185a >= 0
         && arg1_mb667b05ebcd0185a < DecoratedPotBlockEntity.WobbleStyle.values().length) {
         this.wobbleStartedAtTick = this.level.getGameTime();
         this.lastWobbleStyle = DecoratedPotBlockEntity.WobbleStyle.values()[arg1_mb667b05ebcd0185a];
         return true;
      } else {
         return super.triggerEvent(arg0_mb667b05ebcd0185a, arg1_mb667b05ebcd0185a);
      }
   }

   public PotDecorations getDecorations() {
      return this.decorations;
   }

   @Nullable
   @Override
   public ResourceKey<LootTable> getLootTable() {
      return this.lootTable;
   }

   @Override
   protected void loadAdditional(CompoundTag arg0_md4db27261f922fd6, HolderLookup.Provider arg1_md4db27261f922fd6) {
      super.loadAdditional(arg0_md4db27261f922fd6, arg1_md4db27261f922fd6);
      this.decorations = PotDecorations.load(arg0_md4db27261f922fd6);
      if (!this.tryLoadLootTable(arg0_md4db27261f922fd6)) {
         if (arg0_md4db27261f922fd6.contains("item", 10)) {
            this.item = ItemStack.parse(arg1_md4db27261f922fd6, arg0_md4db27261f922fd6.getCompound("item")).orElse(ItemStack.EMPTY);
         } else {
            this.item = ItemStack.EMPTY;
         }
      }
   }

   @Override
   protected void collectImplicitComponents(DataComponentMap.Builder arg0_mcd30e3177373bc6d) {
      super.collectImplicitComponents(arg0_mcd30e3177373bc6d);
      arg0_mcd30e3177373bc6d.set(DataComponents.POT_DECORATIONS, this.decorations);
      arg0_mcd30e3177373bc6d.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(this.item)));
   }

   public enum WobbleStyle {
      POSITIVE(7),
      NEGATIVE(10);

      public final int duration;

      WobbleStyle(int arg2_mb8a24ae0e2b72f59) {
         this.duration = arg2_mb8a24ae0e2b72f59;
      }
   }
}
