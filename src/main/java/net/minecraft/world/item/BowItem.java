package net.minecraft.world.item;

import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;

public class BowItem extends ProjectileWeaponItem {
   public static final int MAX_DRAW_DURATION = 20;
   public static final int DEFAULT_RANGE = 15;

   @Override
   public int getUseDuration(ItemStack arg0_me3db33ca41793d7e, LivingEntity arg1_me3db33ca41793d7e) {
      return 72000;
   }

   @Override
   public InteractionResult use(Level arg0_m7d780dd52b9cd127, Player arg1_m7d780dd52b9cd127, InteractionHand arg2_m7d780dd52b9cd127) {
      ItemStack local4_1_m7d780dd52b9cd127 = arg1_m7d780dd52b9cd127.getItemInHand(arg2_m7d780dd52b9cd127);
      boolean local5_4_m7d780dd52b9cd127 = !arg1_m7d780dd52b9cd127.getProjectile(local4_1_m7d780dd52b9cd127).isEmpty();
      if (!arg1_m7d780dd52b9cd127.hasInfiniteMaterials() && !local5_4_m7d780dd52b9cd127) {
         return InteractionResult.FAIL;
      }

      arg1_m7d780dd52b9cd127.startUsingItem(arg2_m7d780dd52b9cd127);
      return InteractionResult.CONSUME;
   }

   public static float getPowerForTime(int arg0_m72f9f6979e200fff) {
      float local1_1_m72f9f6979e200fff = arg0_m72f9f6979e200fff / 20.0F;
      local1_1_m72f9f6979e200fff = (local1_1_m72f9f6979e200fff * local1_1_m72f9f6979e200fff + local1_1_m72f9f6979e200fff * 2.0F) / 3.0F;
      if (local1_1_m72f9f6979e200fff > 1.0F) {
         local1_1_m72f9f6979e200fff = 1.0F;
      }

      return local1_1_m72f9f6979e200fff;
   }

   @Override
   public boolean releaseUsing(ItemStack arg0_m4e07b23433606e46, Level arg1_m4e07b23433606e46, LivingEntity arg2_m4e07b23433606e46, int arg3_m4e07b23433606e46) {
      if (arg2_m4e07b23433606e46 instanceof Player local5_1_m4e07b23433606e46) {
         ItemStack local6_4_m4e07b23433606e46 = local5_1_m4e07b23433606e46.getProjectile(arg0_m4e07b23433606e46);
         if (local6_4_m4e07b23433606e46.isEmpty()) {
            return false;
         }

         int local7_6_m4e07b23433606e46 = this.getUseDuration(arg0_m4e07b23433606e46, arg2_m4e07b23433606e46) - arg3_m4e07b23433606e46;
         float local8_7_m4e07b23433606e46 = getPowerForTime(local7_6_m4e07b23433606e46);
         if (local8_7_m4e07b23433606e46 < 0.1) {
            return false;
         }

         List<ItemStack> local9_9_m4e07b23433606e46 = draw(arg0_m4e07b23433606e46, local6_4_m4e07b23433606e46, local5_1_m4e07b23433606e46);
         if (arg1_m4e07b23433606e46 instanceof ServerLevel local10_10_m4e07b23433606e46 && !local9_9_m4e07b23433606e46.isEmpty()) {
            this.shoot(
               local10_10_m4e07b23433606e46,
               local5_1_m4e07b23433606e46,
               local5_1_m4e07b23433606e46.getUsedItemHand(),
               arg0_m4e07b23433606e46,
               local9_9_m4e07b23433606e46,
               local8_7_m4e07b23433606e46 * 3.0F,
               1.0F,
               local8_7_m4e07b23433606e46 == 1.0F,
               null
            );
         }

         arg1_m4e07b23433606e46.playSound(
            null,
            local5_1_m4e07b23433606e46.getX(),
            local5_1_m4e07b23433606e46.getY(),
            local5_1_m4e07b23433606e46.getZ(),
            SoundEvents.ARROW_SHOOT,
            SoundSource.PLAYERS,
            1.0F,
            1.0F / (arg1_m4e07b23433606e46.getRandom().nextFloat() * 0.4F + 1.2F) + local8_7_m4e07b23433606e46 * 0.5F
         );
         local5_1_m4e07b23433606e46.awardStat(Stats.ITEM_USED.get(this));
         return true;
      } else {
         return false;
      }
   }

   @Override
   public Predicate<ItemStack> getAllSupportedProjectiles() {
      return ARROW_ONLY;
   }

   @Override
   protected void shootProjectile(
      LivingEntity arg0_mf7903109128be358,
      Projectile arg1_mf7903109128be358,
      int arg2_mf7903109128be358,
      float arg3_mf7903109128be358,
      float arg4_mf7903109128be358,
      float arg5_mf7903109128be358,
      @Nullable LivingEntity arg6_mf7903109128be358
   ) {
      arg1_mf7903109128be358.shootFromRotation(
         arg0_mf7903109128be358,
         arg0_mf7903109128be358.getXRot(),
         arg0_mf7903109128be358.getYRot() + arg5_mf7903109128be358,
         0.0F,
         arg3_mf7903109128be358,
         arg4_mf7903109128be358
      );
   }

   @Override
   public ItemUseAnimation getUseAnimation(ItemStack arg0_mc8d1bdf6ae618f2d) {
      return ItemUseAnimation.BOW;
   }

   @Override
   public int getDefaultProjectileRange() {
      return 15;
   }

   public BowItem(Item.Properties arg0_m719d09428eb9c8a2) {
      super(arg0_m719d09428eb9c8a2);
   }
}
