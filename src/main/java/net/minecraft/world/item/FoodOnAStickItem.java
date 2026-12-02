package net.minecraft.world.item;

import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ItemSteerable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class FoodOnAStickItem<T extends Entity & ItemSteerable> extends Item {
   private final EntityType<T> canInteractWith;
   private final int consumeItemDamage;

   @Override
   public InteractionResult use(Level arg0_m8fb89130559d921c, Player arg1_m8fb89130559d921c, InteractionHand arg2_m8fb89130559d921c) {
      ItemStack local4_1_m8fb89130559d921c = arg1_m8fb89130559d921c.getItemInHand(arg2_m8fb89130559d921c);
      if (arg0_m8fb89130559d921c.isClientSide) {
         return InteractionResult.PASS;
      } else {
         Entity local5_3_m8fb89130559d921c = arg1_m8fb89130559d921c.getControlledVehicle();
         if (arg1_m8fb89130559d921c.isPassenger()
            && local5_3_m8fb89130559d921c instanceof ItemSteerable local6_4_m8fb89130559d921c
            && local5_3_m8fb89130559d921c.getType() == this.canInteractWith
            && local6_4_m8fb89130559d921c.boost()) {
            EquipmentSlot local7_5_m8fb89130559d921c = LivingEntity.getSlotForHand(arg2_m8fb89130559d921c);
            ItemStack local8_6_m8fb89130559d921c = local4_1_m8fb89130559d921c.hurtAndConvertOnBreak(
               this.consumeItemDamage, Items.FISHING_ROD, arg1_m8fb89130559d921c, local7_5_m8fb89130559d921c
            );
            return InteractionResult.SUCCESS_SERVER.heldItemTransformedTo(local8_6_m8fb89130559d921c);
         } else {
            arg1_m8fb89130559d921c.awardStat(Stats.ITEM_USED.get(this));
            return InteractionResult.PASS;
         }
      }
   }

   public FoodOnAStickItem(EntityType<T> arg0_mf798b1c1f7a6a96c, int arg1_mf798b1c1f7a6a96c, Item.Properties arg2_mf798b1c1f7a6a96c) {
      super(arg2_mf798b1c1f7a6a96c);
      this.canInteractWith = arg0_mf798b1c1f7a6a96c;
      this.consumeItemDamage = arg1_mf798b1c1f7a6a96c;
   }
}
