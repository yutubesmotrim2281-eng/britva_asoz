package net.minecraft.world.item;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Unit;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;

public abstract class ProjectileWeaponItem extends Item {
   public static final Predicate<ItemStack> ARROW_ONLY = arg0_mf04c65d25f63cd19 -> arg0_mf04c65d25f63cd19.is(ItemTags.ARROWS);
   public static final Predicate<ItemStack> ARROW_OR_FIREWORK = ARROW_ONLY.or(arg0_m505008e200b27484 -> arg0_m505008e200b27484.is(Items.FIREWORK_ROCKET));

   public static ItemStack getHeldProjectile(LivingEntity arg0_m8b91c011de7e116e, Predicate<ItemStack> arg1_m8b91c011de7e116e) {
      if (arg1_m8b91c011de7e116e.test(arg0_m8b91c011de7e116e.getItemInHand(InteractionHand.OFF_HAND))) {
         return arg0_m8b91c011de7e116e.getItemInHand(InteractionHand.OFF_HAND);
      } else {
         return arg1_m8b91c011de7e116e.test(arg0_m8b91c011de7e116e.getItemInHand(InteractionHand.MAIN_HAND))
            ? arg0_m8b91c011de7e116e.getItemInHand(InteractionHand.MAIN_HAND)
            : ItemStack.EMPTY;
      }
   }

   protected void shoot(
      ServerLevel arg0_m6a6f34090ccdf127,
      LivingEntity arg1_m6a6f34090ccdf127,
      InteractionHand arg2_m6a6f34090ccdf127,
      ItemStack arg3_m6a6f34090ccdf127,
      List<ItemStack> arg4_m6a6f34090ccdf127,
      float arg5_m6a6f34090ccdf127,
      float arg6_m6a6f34090ccdf127,
      boolean arg7_m6a6f34090ccdf127,
      @Nullable LivingEntity arg8_m6a6f34090ccdf127
   ) {
      float local10_1_m6a6f34090ccdf127 = EnchantmentHelper.processProjectileSpread(
         arg0_m6a6f34090ccdf127, arg3_m6a6f34090ccdf127, arg1_m6a6f34090ccdf127, 0.0F
      );
      float local11_4_m6a6f34090ccdf127 = arg4_m6a6f34090ccdf127.size() == 1 ? 0.0F : 2.0F * local10_1_m6a6f34090ccdf127 / (arg4_m6a6f34090ccdf127.size() - 1);
      float local12_5_m6a6f34090ccdf127 = (arg4_m6a6f34090ccdf127.size() - 1) % 2 * local11_4_m6a6f34090ccdf127 / 2.0F;
      float local13_6_m6a6f34090ccdf127 = 1.0F;

      for (int local14_7_m6a6f34090ccdf127 = 0; local14_7_m6a6f34090ccdf127 < arg4_m6a6f34090ccdf127.size(); local14_7_m6a6f34090ccdf127++) {
         ItemStack local15_8_m6a6f34090ccdf127 = arg4_m6a6f34090ccdf127.get(local14_7_m6a6f34090ccdf127);
         if (!local15_8_m6a6f34090ccdf127.isEmpty()) {
            float local16_9_m6a6f34090ccdf127 = local12_5_m6a6f34090ccdf127
               + local13_6_m6a6f34090ccdf127 * ((local14_7_m6a6f34090ccdf127 + 1) / 2) * local11_4_m6a6f34090ccdf127;
            local13_6_m6a6f34090ccdf127 = -local13_6_m6a6f34090ccdf127;
            int local17_10_m6a6f34090ccdf127 = local14_7_m6a6f34090ccdf127;
            Projectile.spawnProjectile(
               this.createProjectile(
                  arg0_m6a6f34090ccdf127, arg1_m6a6f34090ccdf127, arg3_m6a6f34090ccdf127, local15_8_m6a6f34090ccdf127, arg7_m6a6f34090ccdf127
               ),
               arg0_m6a6f34090ccdf127,
               local15_8_m6a6f34090ccdf127,
               arg6_m2e7955ce1af19247 -> this.shootProjectile(
                  arg1_m6a6f34090ccdf127,
                  arg6_m2e7955ce1af19247,
                  local17_10_m6a6f34090ccdf127,
                  arg5_m6a6f34090ccdf127,
                  arg6_m6a6f34090ccdf127,
                  local16_9_m6a6f34090ccdf127,
                  arg8_m6a6f34090ccdf127
               )
            );
            arg3_m6a6f34090ccdf127.hurtAndBreak(
               this.getDurabilityUse(local15_8_m6a6f34090ccdf127), arg1_m6a6f34090ccdf127, LivingEntity.getSlotForHand(arg2_m6a6f34090ccdf127)
            );
            if (arg3_m6a6f34090ccdf127.isEmpty()) {
               break;
            }
         }
      }
   }

   protected int getDurabilityUse(ItemStack arg0_m2067ecf87c5f1a1f) {
      return 1;
   }

   public abstract int getDefaultProjectileRange();

   protected static List<ItemStack> draw(ItemStack arg0_m5d0bdf4cf14a4f68, ItemStack arg1_m5d0bdf4cf14a4f68, LivingEntity arg2_m5d0bdf4cf14a4f68) {
      if (arg1_m5d0bdf4cf14a4f68.isEmpty()) {
         return List.of();
      }

      int local3_5_m5d0bdf4cf14a4f68 = arg2_m5d0bdf4cf14a4f68.level() instanceof ServerLevel local4_2_m5d0bdf4cf14a4f68
         ? EnchantmentHelper.processProjectileCount(local4_2_m5d0bdf4cf14a4f68, arg0_m5d0bdf4cf14a4f68, arg2_m5d0bdf4cf14a4f68, 1)
         : 1;
      List<ItemStack> local4_6_m5d0bdf4cf14a4f68 = new ArrayList<>(local3_5_m5d0bdf4cf14a4f68);
      ItemStack local5_7_m5d0bdf4cf14a4f68 = arg1_m5d0bdf4cf14a4f68.copy();

      for (int local6_8_m5d0bdf4cf14a4f68 = 0; local6_8_m5d0bdf4cf14a4f68 < local3_5_m5d0bdf4cf14a4f68; local6_8_m5d0bdf4cf14a4f68++) {
         ItemStack local7_13_m5d0bdf4cf14a4f68 = useAmmo(
            arg0_m5d0bdf4cf14a4f68,
            local6_8_m5d0bdf4cf14a4f68 == 0 ? arg1_m5d0bdf4cf14a4f68 : local5_7_m5d0bdf4cf14a4f68,
            arg2_m5d0bdf4cf14a4f68,
            local6_8_m5d0bdf4cf14a4f68 > 0
         );
         if (!local7_13_m5d0bdf4cf14a4f68.isEmpty()) {
            local4_6_m5d0bdf4cf14a4f68.add(local7_13_m5d0bdf4cf14a4f68);
         }
      }

      return local4_6_m5d0bdf4cf14a4f68;
   }

   public ProjectileWeaponItem(Item.Properties arg0_m2eff98c595dce7d8) {
      super(arg0_m2eff98c595dce7d8);
   }

   public Predicate<ItemStack> getSupportedHeldProjectiles() {
      return this.getAllSupportedProjectiles();
   }

   protected Projectile createProjectile(
      Level arg0_mcaec3bf0dd9a3a03,
      LivingEntity arg1_mcaec3bf0dd9a3a03,
      ItemStack arg2_mcaec3bf0dd9a3a03,
      ItemStack arg3_mcaec3bf0dd9a3a03,
      boolean arg4_mcaec3bf0dd9a3a03
   ) {
      ArrowItem local6_4_mcaec3bf0dd9a3a03 = arg3_mcaec3bf0dd9a3a03.getItem() instanceof ArrowItem local7_1_mcaec3bf0dd9a3a03
         ? local7_1_mcaec3bf0dd9a3a03
         : (ArrowItem)Items.ARROW;
      AbstractArrow local7_5_mcaec3bf0dd9a3a03 = local6_4_mcaec3bf0dd9a3a03.createArrow(
         arg0_mcaec3bf0dd9a3a03, arg3_mcaec3bf0dd9a3a03, arg1_mcaec3bf0dd9a3a03, arg2_mcaec3bf0dd9a3a03
      );
      if (arg4_mcaec3bf0dd9a3a03) {
         local7_5_mcaec3bf0dd9a3a03.setCritArrow(true);
      }

      return local7_5_mcaec3bf0dd9a3a03;
   }

   protected static ItemStack useAmmo(
      ItemStack arg0_m119dcc95ca3667a3, ItemStack arg1_m119dcc95ca3667a3, LivingEntity arg2_m119dcc95ca3667a3, boolean arg3_m119dcc95ca3667a3
   ) {
      int local4_4_m119dcc95ca3667a3 = !arg3_m119dcc95ca3667a3
            && !arg2_m119dcc95ca3667a3.hasInfiniteMaterials()
            && arg2_m119dcc95ca3667a3.level() instanceof ServerLevel local5_1_m119dcc95ca3667a3
         ? EnchantmentHelper.processAmmoUse(local5_1_m119dcc95ca3667a3, arg0_m119dcc95ca3667a3, arg1_m119dcc95ca3667a3, 1)
         : 0;
      if (local4_4_m119dcc95ca3667a3 > arg1_m119dcc95ca3667a3.getCount()) {
         return ItemStack.EMPTY;
      }

      if (local4_4_m119dcc95ca3667a3 == 0) {
         ItemStack local5_6_m119dcc95ca3667a3 = arg1_m119dcc95ca3667a3.copyWithCount(1);
         local5_6_m119dcc95ca3667a3.set(DataComponents.INTANGIBLE_PROJECTILE, Unit.INSTANCE);
         return local5_6_m119dcc95ca3667a3;
      }

      ItemStack local5_8_m119dcc95ca3667a3 = arg1_m119dcc95ca3667a3.split(local4_4_m119dcc95ca3667a3);
      if (arg1_m119dcc95ca3667a3.isEmpty() && arg2_m119dcc95ca3667a3 instanceof Player local6_9_m119dcc95ca3667a3) {
         local6_9_m119dcc95ca3667a3.getInventory().removeItem(arg1_m119dcc95ca3667a3);
      }

      return local5_8_m119dcc95ca3667a3;
   }

   public abstract Predicate<ItemStack> getAllSupportedProjectiles();

   protected abstract void shootProjectile(LivingEntity var1, Projectile var2, int var3, float var4, float var5, float var6, @Nullable LivingEntity var7);
}
