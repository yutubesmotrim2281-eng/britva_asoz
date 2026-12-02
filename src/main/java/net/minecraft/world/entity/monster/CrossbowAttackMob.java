package net.minecraft.world.entity.monster;

import javax.annotation.Nullable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public interface CrossbowAttackMob extends RangedAttackMob {
   default void performCrossbowAttack(LivingEntity arg0_m697ec92d88fc086a, float arg1_m697ec92d88fc086a) {
      InteractionHand local3_1_m697ec92d88fc086a = ProjectileUtil.getWeaponHoldingHand(arg0_m697ec92d88fc086a, Items.CROSSBOW);
      ItemStack local4_2_m697ec92d88fc086a = arg0_m697ec92d88fc086a.getItemInHand(local3_1_m697ec92d88fc086a);
      if (local4_2_m697ec92d88fc086a.getItem() instanceof CrossbowItem local5_3_m697ec92d88fc086a) {
         local5_3_m697ec92d88fc086a.performShooting(
            arg0_m697ec92d88fc086a.level(),
            arg0_m697ec92d88fc086a,
            local3_1_m697ec92d88fc086a,
            local4_2_m697ec92d88fc086a,
            arg1_m697ec92d88fc086a,
            14 - arg0_m697ec92d88fc086a.level().getDifficulty().getId() * 4,
            this.getTarget()
         );
      }

      this.onCrossbowAttackPerformed();
   }

   @Nullable
   LivingEntity getTarget();

   void onCrossbowAttackPerformed();

   void setChargingCrossbow(boolean var1);
}
