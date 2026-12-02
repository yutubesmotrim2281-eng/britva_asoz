package net.minecraft.world.item;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class SwordItem extends Item {
   @Override
   public void postHurtEnemy(ItemStack arg0_m80ceec6211e79fe3, LivingEntity arg1_m80ceec6211e79fe3, LivingEntity arg2_m80ceec6211e79fe3) {
      arg0_m80ceec6211e79fe3.hurtAndBreak(1, arg2_m80ceec6211e79fe3, EquipmentSlot.MAINHAND);
   }

   @Override
   public boolean hurtEnemy(ItemStack arg0_md3dd9dc981aed8e3, LivingEntity arg1_md3dd9dc981aed8e3, LivingEntity arg2_md3dd9dc981aed8e3) {
      return true;
   }

   @Override
   public boolean canAttackBlock(
      BlockState arg0_mde17a676ec3b68a6, Level arg1_mde17a676ec3b68a6, BlockPos arg2_mde17a676ec3b68a6, Player arg3_mde17a676ec3b68a6
   ) {
      return !arg3_mde17a676ec3b68a6.isCreative();
   }

   public SwordItem(ToolMaterial arg0_m897b9757a8fcb04d, float arg1_m897b9757a8fcb04d, float arg2_m897b9757a8fcb04d, Item.Properties arg3_m897b9757a8fcb04d) {
      super(arg0_m897b9757a8fcb04d.applySwordProperties(arg3_m897b9757a8fcb04d, arg1_m897b9757a8fcb04d, arg2_m897b9757a8fcb04d));
   }
}
