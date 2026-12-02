package net.minecraft.world.inventory;

import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

class ArmorSlot extends Slot {
   private final LivingEntity owner;
   private final EquipmentSlot slot;
   @Nullable
   private final ResourceLocation emptyIcon;

   @Nullable
   @Override
   public ResourceLocation getNoItemIcon() {
      return this.emptyIcon;
   }

   @Override
   public int getMaxStackSize() {
      return 1;
   }

   @Override
   public boolean mayPickup(Player arg0_m180287072d78a1a0) {
      ItemStack local2_1_m180287072d78a1a0 = this.getItem();
      return !local2_1_m180287072d78a1a0.isEmpty()
            && !arg0_m180287072d78a1a0.isCreative()
            && EnchantmentHelper.has(local2_1_m180287072d78a1a0, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE)
         ? false
         : super.mayPickup(arg0_m180287072d78a1a0);
   }

   @Override
   public void setByPlayer(ItemStack arg0_m91908c3c30d4b2b0, ItemStack arg1_m91908c3c30d4b2b0) {
      this.owner.onEquipItem(this.slot, arg1_m91908c3c30d4b2b0, arg0_m91908c3c30d4b2b0);
      super.setByPlayer(arg0_m91908c3c30d4b2b0, arg1_m91908c3c30d4b2b0);
   }

   @Override
   public boolean mayPlace(ItemStack arg0_mdbe7bf3f40df04c9) {
      return this.slot == this.owner.getEquipmentSlotForItem(arg0_mdbe7bf3f40df04c9);
   }

   public ArmorSlot(
      Container arg0_maf2438ee5072be10,
      LivingEntity arg1_maf2438ee5072be10,
      EquipmentSlot arg2_maf2438ee5072be10,
      int arg3_maf2438ee5072be10,
      int arg4_maf2438ee5072be10,
      int arg5_maf2438ee5072be10,
      @Nullable ResourceLocation arg6_maf2438ee5072be10
   ) {
      super(arg0_maf2438ee5072be10, arg3_maf2438ee5072be10, arg4_maf2438ee5072be10, arg5_maf2438ee5072be10);
      this.owner = arg1_maf2438ee5072be10;
      this.slot = arg2_maf2438ee5072be10;
      this.emptyIcon = arg6_maf2438ee5072be10;
   }
}
