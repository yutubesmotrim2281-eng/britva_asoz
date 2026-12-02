package net.minecraft.world.item;

import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;

public class DiggerItem extends Item {
   @Override
   public boolean hurtEnemy(ItemStack arg0_m9170c2187957d238, LivingEntity arg1_m9170c2187957d238, LivingEntity arg2_m9170c2187957d238) {
      return true;
   }

   @Override
   public void postHurtEnemy(ItemStack arg0_mc43962fbf87edfd1, LivingEntity arg1_mc43962fbf87edfd1, LivingEntity arg2_mc43962fbf87edfd1) {
      arg0_mc43962fbf87edfd1.hurtAndBreak(2, arg2_mc43962fbf87edfd1, EquipmentSlot.MAINHAND);
   }

   protected DiggerItem(
      ToolMaterial arg0_m3743456c90247a7e,
      TagKey<Block> arg1_m3743456c90247a7e,
      float arg2_m3743456c90247a7e,
      float arg3_m3743456c90247a7e,
      Item.Properties arg4_m3743456c90247a7e
   ) {
      super(arg0_m3743456c90247a7e.applyToolProperties(arg4_m3743456c90247a7e, arg1_m3743456c90247a7e, arg2_m3743456c90247a7e, arg3_m3743456c90247a7e));
   }
}
