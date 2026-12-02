package net.minecraft.world;

import javax.annotation.Nullable;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

public interface RandomizableContainer extends Container {
   String LOOT_TABLE_TAG = "LootTable";
   String LOOT_TABLE_SEED_TAG = "LootTableSeed";

   void setLootTable(@Nullable ResourceKey<LootTable> var1);

   static void setBlockEntityLootTable(
      BlockGetter arg0_mf6a807195bb25ac8, RandomSource arg1_mf6a807195bb25ac8, BlockPos arg2_mf6a807195bb25ac8, ResourceKey<LootTable> arg3_mf6a807195bb25ac8
   ) {
      if (arg0_mf6a807195bb25ac8.getBlockEntity(arg2_mf6a807195bb25ac8) instanceof RandomizableContainer local4_1_mf6a807195bb25ac8) {
         local4_1_mf6a807195bb25ac8.setLootTable(arg3_mf6a807195bb25ac8, arg1_mf6a807195bb25ac8.nextLong());
      }
   }

   default void setLootTable(ResourceKey<LootTable> arg0_m2639bfd6408fdd05, long arg1_m2639bfd6408fdd05) {
      this.setLootTable(arg0_m2639bfd6408fdd05);
      this.setLootTableSeed(arg1_m2639bfd6408fdd05);
   }

   @Nullable
   ResourceKey<LootTable> getLootTable();

   BlockPos getBlockPos();

   default boolean tryLoadLootTable(CompoundTag arg0_m7aff979c37ef46bc) {
      if (arg0_m7aff979c37ef46bc.contains("LootTable", 8)) {
         this.setLootTable(ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.parse(arg0_m7aff979c37ef46bc.getString("LootTable"))));
         if (arg0_m7aff979c37ef46bc.contains("LootTableSeed", 4)) {
            this.setLootTableSeed(arg0_m7aff979c37ef46bc.getLong("LootTableSeed"));
         } else {
            this.setLootTableSeed(0L);
         }

         return true;
      } else {
         return false;
      }
   }

   @Nullable
   Level getLevel();

   long getLootTableSeed();

   default void unpackLootTable(@Nullable Player arg0_m4b51eae854c0f88c) {
      Level local2_1_m4b51eae854c0f88c = this.getLevel();
      BlockPos local3_2_m4b51eae854c0f88c = this.getBlockPos();
      ResourceKey<LootTable> local4_3_m4b51eae854c0f88c = this.getLootTable();
      if (local4_3_m4b51eae854c0f88c != null && local2_1_m4b51eae854c0f88c != null && local2_1_m4b51eae854c0f88c.getServer() != null) {
         LootTable local5_4_m4b51eae854c0f88c = local2_1_m4b51eae854c0f88c.getServer().reloadableRegistries().getLootTable(local4_3_m4b51eae854c0f88c);
         if (arg0_m4b51eae854c0f88c instanceof ServerPlayer) {
            CriteriaTriggers.GENERATE_LOOT.trigger((ServerPlayer)arg0_m4b51eae854c0f88c, local4_3_m4b51eae854c0f88c);
         }

         this.setLootTable(null);
         LootParams.Builder local6_6_m4b51eae854c0f88c = new LootParams.Builder((ServerLevel)local2_1_m4b51eae854c0f88c)
            .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(local3_2_m4b51eae854c0f88c));
         if (arg0_m4b51eae854c0f88c != null) {
            local6_6_m4b51eae854c0f88c.withLuck(arg0_m4b51eae854c0f88c.getLuck()).withParameter(LootContextParams.THIS_ENTITY, arg0_m4b51eae854c0f88c);
         }

         local5_4_m4b51eae854c0f88c.fill(this, local6_6_m4b51eae854c0f88c.create(LootContextParamSets.CHEST), this.getLootTableSeed());
      }
   }

   default boolean trySaveLootTable(CompoundTag arg0_mf859d2de64a62d01) {
      ResourceKey<LootTable> local2_1_mf859d2de64a62d01 = this.getLootTable();
      if (local2_1_mf859d2de64a62d01 == null) {
         return false;
      }

      arg0_mf859d2de64a62d01.putString("LootTable", local2_1_mf859d2de64a62d01.location().toString());
      long local3_3_mf859d2de64a62d01 = this.getLootTableSeed();
      if (local3_3_mf859d2de64a62d01 != 0L) {
         arg0_mf859d2de64a62d01.putLong("LootTableSeed", local3_3_mf859d2de64a62d01);
      }

      return true;
   }

   void setLootTableSeed(long var1);
}
