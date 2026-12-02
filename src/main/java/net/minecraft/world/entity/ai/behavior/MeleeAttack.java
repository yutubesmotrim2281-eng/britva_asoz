package net.minecraft.world.entity.ai.behavior;

import java.util.function.Predicate;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ProjectileWeaponItem;

public class MeleeAttack {
   public static <T extends Mob> OneShot<T> create(int arg0_m752629445db3c4be) {
      return create(arg0_mcaa03bd1173d76e7 -> true, arg0_m752629445db3c4be);
   }

   public static <T extends Mob> OneShot<T> create(Predicate<T> arg0_mfa5668cc0dda6dc6, int arg1_mfa5668cc0dda6dc6) {
      return BehaviorBuilder.create(
         arg2_mcaddb9f54f0b9541 -> arg2_mcaddb9f54f0b9541.group(
               arg2_mcaddb9f54f0b9541.registered(MemoryModuleType.LOOK_TARGET),
               arg2_mcaddb9f54f0b9541.present(MemoryModuleType.ATTACK_TARGET),
               arg2_mcaddb9f54f0b9541.absent(MemoryModuleType.ATTACK_COOLING_DOWN),
               arg2_mcaddb9f54f0b9541.present(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
            )
            .apply(
               arg2_mcaddb9f54f0b9541,
               (arg3_m720bdd53cf768bc8, arg4_m720bdd53cf768bc8, arg5_m720bdd53cf768bc8, arg6_m720bdd53cf768bc8) -> (arg7_mc58ea935add790b3, arg8_mc58ea935add790b3, arg9_mc58ea935add790b3) -> {
                  LivingEntity local11_1_mc58ea935add790b3 = arg2_mcaddb9f54f0b9541.get(arg4_m720bdd53cf768bc8);
                  if (arg0_mfa5668cc0dda6dc6.test(arg8_mc58ea935add790b3)
                     && !isHoldingUsableProjectileWeapon(arg8_mc58ea935add790b3)
                     && arg8_mc58ea935add790b3.isWithinMeleeAttackRange(local11_1_mc58ea935add790b3)
                     && arg2_mcaddb9f54f0b9541.<NearestVisibleLivingEntities>get(arg6_m720bdd53cf768bc8).contains(local11_1_mc58ea935add790b3)) {
                     arg3_m720bdd53cf768bc8.set(new EntityTracker(local11_1_mc58ea935add790b3, true));
                     arg8_mc58ea935add790b3.swing(InteractionHand.MAIN_HAND);
                     arg8_mc58ea935add790b3.doHurtTarget(arg7_mc58ea935add790b3, local11_1_mc58ea935add790b3);
                     arg5_m720bdd53cf768bc8.setWithExpiry(true, arg1_mfa5668cc0dda6dc6);
                     return true;
                  } else {
                     return false;
                  }
               }
            )
      );
   }

   private static boolean isHoldingUsableProjectileWeapon(Mob arg0_m288e7207f1165591) {
      return arg0_m288e7207f1165591.isHolding(
         arg1_mbcdf003e7d05696f -> {
            Item local2_1_mbcdf003e7d05696f = arg1_mbcdf003e7d05696f.getItem();
            return local2_1_mbcdf003e7d05696f instanceof ProjectileWeaponItem
               && arg0_m288e7207f1165591.canFireProjectileWeapon((ProjectileWeaponItem)local2_1_mbcdf003e7d05696f);
         }
      );
   }
}
