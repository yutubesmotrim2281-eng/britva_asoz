package net.minecraft.world.inventory;

import java.util.List;
import java.util.Optional;
import net.minecraft.Util;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.IdMap;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EnchantingTableBlock;

public class EnchantmentMenu extends AbstractContainerMenu {
   static final ResourceLocation EMPTY_SLOT_LAPIS_LAZULI = ResourceLocation.withDefaultNamespace("container/slot/lapis_lazuli");
   private final Container enchantSlots = new SimpleContainer(2) {
      @Override
      public void setChanged() {
         super.setChanged();
         EnchantmentMenu.this.slotsChanged(this);
      }
   };
   private final ContainerLevelAccess access;
   private final RandomSource random = RandomSource.create();
   private final DataSlot enchantmentSeed = DataSlot.standalone();
   public final int[] costs = new int[3];
   public final int[] enchantClue = new int[]{-1, -1, -1};
   public final int[] levelClue = new int[]{-1, -1, -1};

   @Override
   public void slotsChanged(Container arg0_mb37de504ad499c0c) {
      if (arg0_mb37de504ad499c0c == this.enchantSlots) {
         ItemStack local2_1_mb37de504ad499c0c = arg0_mb37de504ad499c0c.getItem(0);
         if (!local2_1_mb37de504ad499c0c.isEmpty() && local2_1_mb37de504ad499c0c.isEnchantable()) {
            this.access
               .execute(
                  (arg1_m6a53b1b9296744df, arg2_m6a53b1b9296744df) -> {
                     IdMap<Holder<Enchantment>> local4_1_m6a53b1b9296744df = arg1_m6a53b1b9296744df.registryAccess()
                        .lookupOrThrow(Registries.ENCHANTMENT)
                        .asHolderIdMap();
                     int local5_2_m6a53b1b9296744df = 0;

                     for (BlockPos local7_4_m6a53b1b9296744df : EnchantingTableBlock.BOOKSHELF_OFFSETS) {
                        if (EnchantingTableBlock.isValidBookShelf(arg1_m6a53b1b9296744df, arg2_m6a53b1b9296744df, local7_4_m6a53b1b9296744df)) {
                           local5_2_m6a53b1b9296744df++;
                        }
                     }

                     this.random.setSeed(this.enchantmentSeed.get());

                     for (int local6_7_m6a53b1b9296744df = 0; local6_7_m6a53b1b9296744df < 3; local6_7_m6a53b1b9296744df++) {
                        this.costs[local6_7_m6a53b1b9296744df] = EnchantmentHelper.getEnchantmentCost(
                           this.random, local6_7_m6a53b1b9296744df, local5_2_m6a53b1b9296744df, local2_1_mb37de504ad499c0c
                        );
                        this.enchantClue[local6_7_m6a53b1b9296744df] = -1;
                        this.levelClue[local6_7_m6a53b1b9296744df] = -1;
                        if (this.costs[local6_7_m6a53b1b9296744df] < local6_7_m6a53b1b9296744df + 1) {
                           this.costs[local6_7_m6a53b1b9296744df] = 0;
                        }
                     }

                     for (int local6_10_m6a53b1b9296744df = 0; local6_10_m6a53b1b9296744df < 3; local6_10_m6a53b1b9296744df++) {
                        if (this.costs[local6_10_m6a53b1b9296744df] > 0) {
                           List<EnchantmentInstance> local7_11_m6a53b1b9296744df = this.getEnchantmentList(
                              arg1_m6a53b1b9296744df.registryAccess(),
                              local2_1_mb37de504ad499c0c,
                              local6_10_m6a53b1b9296744df,
                              this.costs[local6_10_m6a53b1b9296744df]
                           );
                           if (local7_11_m6a53b1b9296744df != null && !local7_11_m6a53b1b9296744df.isEmpty()) {
                              EnchantmentInstance local8_12_m6a53b1b9296744df = local7_11_m6a53b1b9296744df.get(
                                 this.random.nextInt(local7_11_m6a53b1b9296744df.size())
                              );
                              this.enchantClue[local6_10_m6a53b1b9296744df] = local4_1_m6a53b1b9296744df.getId(local8_12_m6a53b1b9296744df.enchantment);
                              this.levelClue[local6_10_m6a53b1b9296744df] = local8_12_m6a53b1b9296744df.level;
                           }
                        }
                     }

                     this.broadcastChanges();
                  }
               );
         } else {
            for (int local3_3_mb37de504ad499c0c = 0; local3_3_mb37de504ad499c0c < 3; local3_3_mb37de504ad499c0c++) {
               this.costs[local3_3_mb37de504ad499c0c] = 0;
               this.enchantClue[local3_3_mb37de504ad499c0c] = -1;
               this.levelClue[local3_3_mb37de504ad499c0c] = -1;
            }
         }
      }
   }

   public EnchantmentMenu(int arg0_m9996306595cc9e7c, Inventory arg1_m9996306595cc9e7c, ContainerLevelAccess arg2_m9996306595cc9e7c) {
      super(MenuType.ENCHANTMENT, arg0_m9996306595cc9e7c);
      this.access = arg2_m9996306595cc9e7c;
      this.addSlot(new Slot(this.enchantSlots, 0, 15, 47) {
         @Override
         public int getMaxStackSize() {
            return 1;
         }
      });
      this.addSlot(new Slot(this.enchantSlots, 1, 35, 47) {
         @Override
         public ResourceLocation getNoItemIcon() {
            return EnchantmentMenu.EMPTY_SLOT_LAPIS_LAZULI;
         }

         @Override
         public boolean mayPlace(ItemStack arg0_md82e109ecf595877) {
            return arg0_md82e109ecf595877.is(Items.LAPIS_LAZULI);
         }
      });
      this.addStandardInventorySlots(arg1_m9996306595cc9e7c, 8, 84);
      this.addDataSlot(DataSlot.shared(this.costs, 0));
      this.addDataSlot(DataSlot.shared(this.costs, 1));
      this.addDataSlot(DataSlot.shared(this.costs, 2));
      this.addDataSlot(this.enchantmentSeed).set(arg1_m9996306595cc9e7c.player.getEnchantmentSeed());
      this.addDataSlot(DataSlot.shared(this.enchantClue, 0));
      this.addDataSlot(DataSlot.shared(this.enchantClue, 1));
      this.addDataSlot(DataSlot.shared(this.enchantClue, 2));
      this.addDataSlot(DataSlot.shared(this.levelClue, 0));
      this.addDataSlot(DataSlot.shared(this.levelClue, 1));
      this.addDataSlot(DataSlot.shared(this.levelClue, 2));
   }

   @Override
   public boolean stillValid(Player arg0_m4209d03f37e102f2) {
      return stillValid(this.access, arg0_m4209d03f37e102f2, Blocks.ENCHANTING_TABLE);
   }

   @Override
   public ItemStack quickMoveStack(Player arg0_m1ab5a0c0ba4b5968, int arg1_m1ab5a0c0ba4b5968) {
      ItemStack local3_1_m1ab5a0c0ba4b5968 = ItemStack.EMPTY;
      Slot local4_2_m1ab5a0c0ba4b5968 = this.slots.get(arg1_m1ab5a0c0ba4b5968);
      if (local4_2_m1ab5a0c0ba4b5968 != null && local4_2_m1ab5a0c0ba4b5968.hasItem()) {
         ItemStack local5_3_m1ab5a0c0ba4b5968 = local4_2_m1ab5a0c0ba4b5968.getItem();
         local3_1_m1ab5a0c0ba4b5968 = local5_3_m1ab5a0c0ba4b5968.copy();
         if (arg1_m1ab5a0c0ba4b5968 == 0) {
            if (!this.moveItemStackTo(local5_3_m1ab5a0c0ba4b5968, 2, 38, true)) {
               return ItemStack.EMPTY;
            }
         } else if (arg1_m1ab5a0c0ba4b5968 == 1) {
            if (!this.moveItemStackTo(local5_3_m1ab5a0c0ba4b5968, 2, 38, true)) {
               return ItemStack.EMPTY;
            }
         } else if (local5_3_m1ab5a0c0ba4b5968.is(Items.LAPIS_LAZULI)) {
            if (!this.moveItemStackTo(local5_3_m1ab5a0c0ba4b5968, 1, 2, true)) {
               return ItemStack.EMPTY;
            }
         } else {
            if (this.slots.get(0).hasItem() || !this.slots.get(0).mayPlace(local5_3_m1ab5a0c0ba4b5968)) {
               return ItemStack.EMPTY;
            }

            ItemStack local6_9_m1ab5a0c0ba4b5968 = local5_3_m1ab5a0c0ba4b5968.copyWithCount(1);
            local5_3_m1ab5a0c0ba4b5968.shrink(1);
            this.slots.get(0).setByPlayer(local6_9_m1ab5a0c0ba4b5968);
         }

         if (local5_3_m1ab5a0c0ba4b5968.isEmpty()) {
            local4_2_m1ab5a0c0ba4b5968.setByPlayer(ItemStack.EMPTY);
         } else {
            local4_2_m1ab5a0c0ba4b5968.setChanged();
         }

         if (local5_3_m1ab5a0c0ba4b5968.getCount() == local3_1_m1ab5a0c0ba4b5968.getCount()) {
            return ItemStack.EMPTY;
         }

         local4_2_m1ab5a0c0ba4b5968.onTake(arg0_m1ab5a0c0ba4b5968, local5_3_m1ab5a0c0ba4b5968);
      }

      return local3_1_m1ab5a0c0ba4b5968;
   }

   private List<EnchantmentInstance> getEnchantmentList(
      RegistryAccess arg0_mff6435651a0dcbd8, ItemStack arg1_mff6435651a0dcbd8, int arg2_mff6435651a0dcbd8, int arg3_mff6435651a0dcbd8
   ) {
      this.random.setSeed(this.enchantmentSeed.get() + arg2_mff6435651a0dcbd8);
      Optional<HolderSet.Named<Enchantment>> local5_1_mff6435651a0dcbd8 = arg0_mff6435651a0dcbd8.lookupOrThrow(Registries.ENCHANTMENT)
         .get(EnchantmentTags.IN_ENCHANTING_TABLE);
      if (local5_1_mff6435651a0dcbd8.isEmpty()) {
         return List.of();
      }

      List<EnchantmentInstance> local6_3_mff6435651a0dcbd8 = EnchantmentHelper.selectEnchantment(
         this.random, arg1_mff6435651a0dcbd8, arg3_mff6435651a0dcbd8, local5_1_mff6435651a0dcbd8.get().stream()
      );
      if (arg1_mff6435651a0dcbd8.is(Items.BOOK) && local6_3_mff6435651a0dcbd8.size() > 1) {
         local6_3_mff6435651a0dcbd8.remove(this.random.nextInt(local6_3_mff6435651a0dcbd8.size()));
      }

      return local6_3_mff6435651a0dcbd8;
   }

   @Override
   public boolean clickMenuButton(Player arg0_m949924be03c189f9, int arg1_m949924be03c189f9) {
      if (arg1_m949924be03c189f9 >= 0 && arg1_m949924be03c189f9 < this.costs.length) {
         ItemStack local3_1_m949924be03c189f9 = this.enchantSlots.getItem(0);
         ItemStack local4_2_m949924be03c189f9 = this.enchantSlots.getItem(1);
         int local5_3_m949924be03c189f9 = arg1_m949924be03c189f9 + 1;
         if ((local4_2_m949924be03c189f9.isEmpty() || local4_2_m949924be03c189f9.getCount() < local5_3_m949924be03c189f9)
            && !arg0_m949924be03c189f9.hasInfiniteMaterials()) {
            return false;
         } else if (this.costs[arg1_m949924be03c189f9] > 0
            && !local3_1_m949924be03c189f9.isEmpty()
            && (
               arg0_m949924be03c189f9.experienceLevel >= local5_3_m949924be03c189f9
                     && arg0_m949924be03c189f9.experienceLevel >= this.costs[arg1_m949924be03c189f9]
                  || arg0_m949924be03c189f9.getAbilities().instabuild
            )) {
            this.access
               .execute(
                  (arg5_m2e720586bf96b016, arg6_m2e720586bf96b016) -> {
                     ItemStack local8_1_m2e720586bf96b016 = local3_1_m949924be03c189f9;
                     List<EnchantmentInstance> local9_2_m2e720586bf96b016 = this.getEnchantmentList(
                        arg5_m2e720586bf96b016.registryAccess(), local3_1_m949924be03c189f9, arg1_m949924be03c189f9, this.costs[arg1_m949924be03c189f9]
                     );
                     if (!local9_2_m2e720586bf96b016.isEmpty()) {
                        arg0_m949924be03c189f9.onEnchantmentPerformed(local3_1_m949924be03c189f9, local5_3_m949924be03c189f9);
                        if (local3_1_m949924be03c189f9.is(Items.BOOK)) {
                           local8_1_m2e720586bf96b016 = local3_1_m949924be03c189f9.transmuteCopy(Items.ENCHANTED_BOOK);
                           this.enchantSlots.setItem(0, local8_1_m2e720586bf96b016);
                        }

                        for (EnchantmentInstance local11_5_m2e720586bf96b016 : local9_2_m2e720586bf96b016) {
                           local8_1_m2e720586bf96b016.enchant(local11_5_m2e720586bf96b016.enchantment, local11_5_m2e720586bf96b016.level);
                        }

                        local4_2_m949924be03c189f9.consume(local5_3_m949924be03c189f9, arg0_m949924be03c189f9);
                        if (local4_2_m949924be03c189f9.isEmpty()) {
                           this.enchantSlots.setItem(1, ItemStack.EMPTY);
                        }

                        arg0_m949924be03c189f9.awardStat(Stats.ENCHANT_ITEM);
                        if (arg0_m949924be03c189f9 instanceof ServerPlayer) {
                           CriteriaTriggers.ENCHANTED_ITEM
                              .trigger((ServerPlayer)arg0_m949924be03c189f9, local8_1_m2e720586bf96b016, local5_3_m949924be03c189f9);
                        }

                        this.enchantSlots.setChanged();
                        this.enchantmentSeed.set(arg0_m949924be03c189f9.getEnchantmentSeed());
                        this.slotsChanged(this.enchantSlots);
                        arg5_m2e720586bf96b016.playSound(
                           (Player)null,
                           arg6_m2e720586bf96b016,
                           SoundEvents.ENCHANTMENT_TABLE_USE,
                           SoundSource.BLOCKS,
                           1.0F,
                           arg5_m2e720586bf96b016.random.nextFloat() * 0.1F + 0.9F
                        );
                     }
                  }
               );
            return true;
         } else {
            return false;
         }
      } else {
         Util.logAndPauseIfInIde(arg0_m949924be03c189f9.getName() + " pressed invalid button id: " + arg1_m949924be03c189f9);
         return false;
      }
   }

   @Override
   public void removed(Player arg0_m10048c91bb2b916f) {
      super.removed(arg0_m10048c91bb2b916f);
      this.access.execute((arg1_me6fb49d6be653a63, arg2_me6fb49d6be653a63) -> this.clearContainer(arg0_m10048c91bb2b916f, this.enchantSlots));
   }

   public int getEnchantmentSeed() {
      return this.enchantmentSeed.get();
   }

   public int getGoldCount() {
      ItemStack local1_1_m4ddc935ef3508383 = this.enchantSlots.getItem(1);
      return local1_1_m4ddc935ef3508383.isEmpty() ? 0 : local1_1_m4ddc935ef3508383.getCount();
   }

   public EnchantmentMenu(int arg0_m21b1a1eb0782c743, Inventory arg1_m21b1a1eb0782c743) {
      this(arg0_m21b1a1eb0782c743, arg1_m21b1a1eb0782c743, ContainerLevelAccess.NULL);
   }
}
