package net.minecraft.world.entity.vehicle;

import javax.annotation.Nullable;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public interface ContainerEntity extends Container, MenuProvider {
   NonNullList<ItemStack> getItemStacks();

   void setContainerLootTable(@Nullable ResourceKey<LootTable> var1);

   default SlotAccess getChestVehicleSlot(final int arg0_m1872a0c3e41721bf) {
      return arg0_m1872a0c3e41721bf >= 0 && arg0_m1872a0c3e41721bf < this.getContainerSize() ? new SlotAccess() {
         @Override
         public ItemStack get() {
            return ContainerEntity.this.getChestVehicleItem(arg0_m1872a0c3e41721bf);
         }

         @Override
         public boolean set(ItemStack var1) {
            ContainerEntity.this.setChestVehicleItem(arg0_m1872a0c3e41721bf, var1);
            return true;
         }
      } : SlotAccess.NULL;
   }

   default ItemStack getChestVehicleItem(int arg0_m308b4ddc5a753c15) {
      this.unpackChestVehicleLootTable(null);
      return this.getItemStacks().get(arg0_m308b4ddc5a753c15);
   }

   default void addChestVehicleSaveData(CompoundTag arg0_m53232d3c373863ea, HolderLookup.Provider arg1_m53232d3c373863ea) {
      if (this.getContainerLootTable() != null) {
         arg0_m53232d3c373863ea.putString("LootTable", this.getContainerLootTable().location().toString());
         if (this.getContainerLootTableSeed() != 0L) {
            arg0_m53232d3c373863ea.putLong("LootTableSeed", this.getContainerLootTableSeed());
         }
      } else {
         ContainerHelper.saveAllItems(arg0_m53232d3c373863ea, this.getItemStacks(), arg1_m53232d3c373863ea);
      }
   }

   Level level();

   default void setChestVehicleItem(int arg0_m2fa7ba3253c46b69, ItemStack arg1_m2fa7ba3253c46b69) {
      this.unpackChestVehicleLootTable(null);
      this.getItemStacks().set(arg0_m2fa7ba3253c46b69, arg1_m2fa7ba3253c46b69);
      arg1_m2fa7ba3253c46b69.limitSize(this.getMaxStackSize(arg1_m2fa7ba3253c46b69));
   }

   default void unpackChestVehicleLootTable(@Nullable Player arg0_m618f6cb2a07ed608) {
      MinecraftServer local2_1_m618f6cb2a07ed608 = this.level().getServer();
      if (this.getContainerLootTable() != null && local2_1_m618f6cb2a07ed608 != null) {
         LootTable local3_2_m618f6cb2a07ed608 = local2_1_m618f6cb2a07ed608.reloadableRegistries().getLootTable(this.getContainerLootTable());
         if (arg0_m618f6cb2a07ed608 != null) {
            CriteriaTriggers.GENERATE_LOOT.trigger((ServerPlayer)arg0_m618f6cb2a07ed608, this.getContainerLootTable());
         }

         this.setContainerLootTable(null);
         LootParams.Builder local4_4_m618f6cb2a07ed608 = new LootParams.Builder((ServerLevel)this.level())
            .withParameter(LootContextParams.ORIGIN, this.position());
         if (arg0_m618f6cb2a07ed608 != null) {
            local4_4_m618f6cb2a07ed608.withLuck(arg0_m618f6cb2a07ed608.getLuck()).withParameter(LootContextParams.THIS_ENTITY, arg0_m618f6cb2a07ed608);
         }

         local3_2_m618f6cb2a07ed608.fill(this, local4_4_m618f6cb2a07ed608.create(LootContextParamSets.CHEST), this.getContainerLootTableSeed());
      }
   }

   void setContainerLootTableSeed(long var1);

   AABB getBoundingBox();

   default void chestVehicleDestroyed(DamageSource arg0_me04d90a787623335, ServerLevel arg1_me04d90a787623335, Entity arg2_me04d90a787623335) {
      if (arg1_me04d90a787623335.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
         Containers.dropContents(arg1_me04d90a787623335, arg2_me04d90a787623335, this);
         Entity local4_1_me04d90a787623335 = arg0_me04d90a787623335.getDirectEntity();
         if (local4_1_me04d90a787623335 != null && local4_1_me04d90a787623335.getType() == EntityType.PLAYER) {
            PiglinAi.angerNearbyPiglins(arg1_me04d90a787623335, (Player)local4_1_me04d90a787623335, true);
         }
      }
   }

   @Override
   default boolean isEmpty() {
      return this.isChestVehicleEmpty();
   }

   long getContainerLootTableSeed();

   void clearItemStacks();

   boolean isRemoved();

   default InteractionResult interactWithContainerVehicle(Player arg0_mba91f582d8c13148) {
      arg0_mba91f582d8c13148.openMenu(this);
      return InteractionResult.SUCCESS;
   }

   default boolean isChestVehicleStillValid(Player arg0_m0264177dd150d78e) {
      return !this.isRemoved() && arg0_m0264177dd150d78e.canInteractWithEntity(this.getBoundingBox(), 4.0);
   }

   default ItemStack removeChestVehicleItemNoUpdate(int arg0_m034647d6569be683) {
      this.unpackChestVehicleLootTable(null);
      ItemStack local2_1_m034647d6569be683 = this.getItemStacks().get(arg0_m034647d6569be683);
      if (local2_1_m034647d6569be683.isEmpty()) {
         return ItemStack.EMPTY;
      }

      this.getItemStacks().set(arg0_m034647d6569be683, ItemStack.EMPTY);
      return local2_1_m034647d6569be683;
   }

   default boolean isChestVehicleEmpty() {
      for (ItemStack local2_2_m1eec4338b96f3bdf : this.getItemStacks()) {
         if (!local2_2_m1eec4338b96f3bdf.isEmpty()) {
            return false;
         }
      }

      return true;
   }

   Vec3 position();

   default ItemStack removeChestVehicleItem(int arg0_mc0addd8e2065b853, int arg1_mc0addd8e2065b853) {
      this.unpackChestVehicleLootTable(null);
      return ContainerHelper.removeItem(this.getItemStacks(), arg0_mc0addd8e2065b853, arg1_mc0addd8e2065b853);
   }

   default void clearChestVehicleContent() {
      this.unpackChestVehicleLootTable(null);
      this.getItemStacks().clear();
   }

   @Nullable
   ResourceKey<LootTable> getContainerLootTable();

   default void readChestVehicleSaveData(CompoundTag arg0_m3bf2af3daedae9fe, HolderLookup.Provider arg1_m3bf2af3daedae9fe) {
      this.clearItemStacks();
      if (arg0_m3bf2af3daedae9fe.contains("LootTable", 8)) {
         this.setContainerLootTable(ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.parse(arg0_m3bf2af3daedae9fe.getString("LootTable"))));
         this.setContainerLootTableSeed(arg0_m3bf2af3daedae9fe.getLong("LootTableSeed"));
      } else {
         ContainerHelper.loadAllItems(arg0_m3bf2af3daedae9fe, this.getItemStacks(), arg1_m3bf2af3daedae9fe);
      }
   }
}
