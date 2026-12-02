package net.minecraft.world.level.block.entity;

import it.unimi.dsi.fastutil.objects.Object2IntLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntSortedMap;
import java.util.Collections;
import java.util.SequencedSet;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;

public class FuelValues {
   private final Object2IntSortedMap<Item> values;

   FuelValues(Object2IntSortedMap<Item> arg0_m7db2737af1a3c5e5) {
      this.values = arg0_m7db2737af1a3c5e5;
   }

   public static FuelValues vanillaBurnTimes(HolderLookup.Provider arg0_m90d84512b135166d, FeatureFlagSet arg1_m90d84512b135166d) {
      return vanillaBurnTimes(arg0_m90d84512b135166d, arg1_m90d84512b135166d, 200);
   }

   public int burnDuration(ItemStack arg0_m1160282e45d9637b) {
      return arg0_m1160282e45d9637b.isEmpty() ? 0 : this.values.getInt(arg0_m1160282e45d9637b.getItem());
   }

   public boolean isFuel(ItemStack arg0_m512f5f01493126b9) {
      return this.values.containsKey(arg0_m512f5f01493126b9.getItem());
   }

   public SequencedSet<Item> fuelItems() {
      return Collections.unmodifiableSequencedSet(this.values.keySet());
   }

   public static FuelValues vanillaBurnTimes(HolderLookup.Provider arg0_m08ac5cae15cb6c8d, FeatureFlagSet arg1_m08ac5cae15cb6c8d, int arg2_m08ac5cae15cb6c8d) {
      return new FuelValues.Builder(arg0_m08ac5cae15cb6c8d, arg1_m08ac5cae15cb6c8d)
         .add(Items.LAVA_BUCKET, arg2_m08ac5cae15cb6c8d * 100)
         .add(Blocks.COAL_BLOCK, arg2_m08ac5cae15cb6c8d * 8 * 10)
         .add(Items.BLAZE_ROD, arg2_m08ac5cae15cb6c8d * 12)
         .add(Items.COAL, arg2_m08ac5cae15cb6c8d * 8)
         .add(Items.CHARCOAL, arg2_m08ac5cae15cb6c8d * 8)
         .add(ItemTags.LOGS, arg2_m08ac5cae15cb6c8d * 3 / 2)
         .add(ItemTags.BAMBOO_BLOCKS, arg2_m08ac5cae15cb6c8d * 3 / 2)
         .add(ItemTags.PLANKS, arg2_m08ac5cae15cb6c8d * 3 / 2)
         .add(Blocks.BAMBOO_MOSAIC, arg2_m08ac5cae15cb6c8d * 3 / 2)
         .add(ItemTags.WOODEN_STAIRS, arg2_m08ac5cae15cb6c8d * 3 / 2)
         .add(Blocks.BAMBOO_MOSAIC_STAIRS, arg2_m08ac5cae15cb6c8d * 3 / 2)
         .add(ItemTags.WOODEN_SLABS, arg2_m08ac5cae15cb6c8d * 3 / 4)
         .add(Blocks.BAMBOO_MOSAIC_SLAB, arg2_m08ac5cae15cb6c8d * 3 / 4)
         .add(ItemTags.WOODEN_TRAPDOORS, arg2_m08ac5cae15cb6c8d * 3 / 2)
         .add(ItemTags.WOODEN_PRESSURE_PLATES, arg2_m08ac5cae15cb6c8d * 3 / 2)
         .add(ItemTags.WOODEN_FENCES, arg2_m08ac5cae15cb6c8d * 3 / 2)
         .add(ItemTags.FENCE_GATES, arg2_m08ac5cae15cb6c8d * 3 / 2)
         .add(Blocks.NOTE_BLOCK, arg2_m08ac5cae15cb6c8d * 3 / 2)
         .add(Blocks.BOOKSHELF, arg2_m08ac5cae15cb6c8d * 3 / 2)
         .add(Blocks.CHISELED_BOOKSHELF, arg2_m08ac5cae15cb6c8d * 3 / 2)
         .add(Blocks.LECTERN, arg2_m08ac5cae15cb6c8d * 3 / 2)
         .add(Blocks.JUKEBOX, arg2_m08ac5cae15cb6c8d * 3 / 2)
         .add(Blocks.CHEST, arg2_m08ac5cae15cb6c8d * 3 / 2)
         .add(Blocks.TRAPPED_CHEST, arg2_m08ac5cae15cb6c8d * 3 / 2)
         .add(Blocks.CRAFTING_TABLE, arg2_m08ac5cae15cb6c8d * 3 / 2)
         .add(Blocks.DAYLIGHT_DETECTOR, arg2_m08ac5cae15cb6c8d * 3 / 2)
         .add(ItemTags.BANNERS, arg2_m08ac5cae15cb6c8d * 3 / 2)
         .add(Items.BOW, arg2_m08ac5cae15cb6c8d * 3 / 2)
         .add(Items.FISHING_ROD, arg2_m08ac5cae15cb6c8d * 3 / 2)
         .add(Blocks.LADDER, arg2_m08ac5cae15cb6c8d * 3 / 2)
         .add(ItemTags.SIGNS, arg2_m08ac5cae15cb6c8d)
         .add(ItemTags.HANGING_SIGNS, arg2_m08ac5cae15cb6c8d * 4)
         .add(Items.WOODEN_SHOVEL, arg2_m08ac5cae15cb6c8d)
         .add(Items.WOODEN_SWORD, arg2_m08ac5cae15cb6c8d)
         .add(Items.WOODEN_HOE, arg2_m08ac5cae15cb6c8d)
         .add(Items.WOODEN_AXE, arg2_m08ac5cae15cb6c8d)
         .add(Items.WOODEN_PICKAXE, arg2_m08ac5cae15cb6c8d)
         .add(ItemTags.WOODEN_DOORS, arg2_m08ac5cae15cb6c8d)
         .add(ItemTags.BOATS, arg2_m08ac5cae15cb6c8d * 6)
         .add(ItemTags.WOOL, arg2_m08ac5cae15cb6c8d / 2)
         .add(ItemTags.WOODEN_BUTTONS, arg2_m08ac5cae15cb6c8d / 2)
         .add(Items.STICK, arg2_m08ac5cae15cb6c8d / 2)
         .add(ItemTags.SAPLINGS, arg2_m08ac5cae15cb6c8d / 2)
         .add(Items.BOWL, arg2_m08ac5cae15cb6c8d / 2)
         .add(ItemTags.WOOL_CARPETS, 1 + arg2_m08ac5cae15cb6c8d / 3)
         .add(Blocks.DRIED_KELP_BLOCK, 1 + arg2_m08ac5cae15cb6c8d * 20)
         .add(Items.CROSSBOW, arg2_m08ac5cae15cb6c8d * 3 / 2)
         .add(Blocks.BAMBOO, arg2_m08ac5cae15cb6c8d / 4)
         .add(Blocks.DEAD_BUSH, arg2_m08ac5cae15cb6c8d / 2)
         .add(Blocks.SCAFFOLDING, arg2_m08ac5cae15cb6c8d / 4)
         .add(Blocks.LOOM, arg2_m08ac5cae15cb6c8d * 3 / 2)
         .add(Blocks.BARREL, arg2_m08ac5cae15cb6c8d * 3 / 2)
         .add(Blocks.CARTOGRAPHY_TABLE, arg2_m08ac5cae15cb6c8d * 3 / 2)
         .add(Blocks.FLETCHING_TABLE, arg2_m08ac5cae15cb6c8d * 3 / 2)
         .add(Blocks.SMITHING_TABLE, arg2_m08ac5cae15cb6c8d * 3 / 2)
         .add(Blocks.COMPOSTER, arg2_m08ac5cae15cb6c8d * 3 / 2)
         .add(Blocks.AZALEA, arg2_m08ac5cae15cb6c8d / 2)
         .add(Blocks.FLOWERING_AZALEA, arg2_m08ac5cae15cb6c8d / 2)
         .add(Blocks.MANGROVE_ROOTS, arg2_m08ac5cae15cb6c8d * 3 / 2)
         .remove(ItemTags.NON_FLAMMABLE_WOOD)
         .build();
   }

   public static class Builder {
      private final HolderLookup<Item> items;
      private final FeatureFlagSet enabledFeatures;
      private final Object2IntSortedMap<Item> values = new Object2IntLinkedOpenHashMap<>();

      public FuelValues build() {
         return new FuelValues(this.values);
      }

      public FuelValues.Builder add(ItemLike arg0_mf87387f0c4ed3043, int arg1_mf87387f0c4ed3043) {
         Item local3_1_mf87387f0c4ed3043 = arg0_mf87387f0c4ed3043.asItem();
         this.putInternal(arg1_mf87387f0c4ed3043, local3_1_mf87387f0c4ed3043);
         return this;
      }

      public FuelValues.Builder add(TagKey<Item> arg0_m05682805455162ff, int arg1_m05682805455162ff) {
         this.items.get(arg0_m05682805455162ff).ifPresent(arg1_m63a2c0dc696189ba -> {
            for (Holder<Item> local4_2_m63a2c0dc696189ba : arg1_m63a2c0dc696189ba) {
               this.putInternal(arg1_m05682805455162ff, local4_2_m63a2c0dc696189ba.value());
            }
         });
         return this;
      }

      private void putInternal(int arg0_mf7c737019e80d582, Item arg1_mf7c737019e80d582) {
         if (arg1_mf7c737019e80d582.isEnabled(this.enabledFeatures)) {
            this.values.put(arg1_mf7c737019e80d582, arg0_mf7c737019e80d582);
         }
      }

      public FuelValues.Builder remove(TagKey<Item> arg0_m7aa656c35565a409) {
         this.values.keySet().removeIf(arg1_m1af0b0c2036b399c -> arg1_m1af0b0c2036b399c.builtInRegistryHolder().is(arg0_m7aa656c35565a409));
         return this;
      }

      public Builder(HolderLookup.Provider arg0_m4fe4b6469a605f35, FeatureFlagSet arg1_m4fe4b6469a605f35) {
         this.items = arg0_m4fe4b6469a605f35.lookupOrThrow(Registries.ITEM);
         this.enabledFeatures = arg1_m4fe4b6469a605f35;
      }
   }
}
