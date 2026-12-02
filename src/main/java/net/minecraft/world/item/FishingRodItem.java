package net.minecraft.world.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;

public class FishingRodItem extends Item {
   @Override
   public InteractionResult use(Level arg0_md2508cd96dcf4c3e, Player arg1_md2508cd96dcf4c3e, InteractionHand arg2_md2508cd96dcf4c3e) {
      ItemStack local4_1_md2508cd96dcf4c3e = arg1_md2508cd96dcf4c3e.getItemInHand(arg2_md2508cd96dcf4c3e);
      if (arg1_md2508cd96dcf4c3e.fishing != null) {
         if (!arg0_md2508cd96dcf4c3e.isClientSide) {
            int local5_2_md2508cd96dcf4c3e = arg1_md2508cd96dcf4c3e.fishing.retrieve(local4_1_md2508cd96dcf4c3e);
            local4_1_md2508cd96dcf4c3e.hurtAndBreak(local5_2_md2508cd96dcf4c3e, arg1_md2508cd96dcf4c3e, LivingEntity.getSlotForHand(arg2_md2508cd96dcf4c3e));
         }

         arg0_md2508cd96dcf4c3e.playSound(
            null,
            arg1_md2508cd96dcf4c3e.getX(),
            arg1_md2508cd96dcf4c3e.getY(),
            arg1_md2508cd96dcf4c3e.getZ(),
            SoundEvents.FISHING_BOBBER_RETRIEVE,
            SoundSource.NEUTRAL,
            1.0F,
            0.4F / (arg0_md2508cd96dcf4c3e.getRandom().nextFloat() * 0.4F + 0.8F)
         );
         arg1_md2508cd96dcf4c3e.gameEvent(GameEvent.ITEM_INTERACT_FINISH);
      } else {
         arg0_md2508cd96dcf4c3e.playSound(
            null,
            arg1_md2508cd96dcf4c3e.getX(),
            arg1_md2508cd96dcf4c3e.getY(),
            arg1_md2508cd96dcf4c3e.getZ(),
            SoundEvents.FISHING_BOBBER_THROW,
            SoundSource.NEUTRAL,
            0.5F,
            0.4F / (arg0_md2508cd96dcf4c3e.getRandom().nextFloat() * 0.4F + 0.8F)
         );
         if (arg0_md2508cd96dcf4c3e instanceof ServerLevel local5_5_md2508cd96dcf4c3e) {
            int local6_6_md2508cd96dcf4c3e = (int)(
               EnchantmentHelper.getFishingTimeReduction(local5_5_md2508cd96dcf4c3e, local4_1_md2508cd96dcf4c3e, arg1_md2508cd96dcf4c3e) * 20.0F
            );
            int local7_7_md2508cd96dcf4c3e = EnchantmentHelper.getFishingLuckBonus(
               local5_5_md2508cd96dcf4c3e, local4_1_md2508cd96dcf4c3e, arg1_md2508cd96dcf4c3e
            );
            Projectile.spawnProjectile(
               new FishingHook(arg1_md2508cd96dcf4c3e, arg0_md2508cd96dcf4c3e, local7_7_md2508cd96dcf4c3e, local6_6_md2508cd96dcf4c3e),
               local5_5_md2508cd96dcf4c3e,
               local4_1_md2508cd96dcf4c3e
            );
         }

         arg1_md2508cd96dcf4c3e.awardStat(Stats.ITEM_USED.get(this));
         arg1_md2508cd96dcf4c3e.gameEvent(GameEvent.ITEM_INTERACT_START);
      }

      return InteractionResult.SUCCESS;
   }

   public FishingRodItem(Item.Properties arg0_m9c158ec6a742e88d) {
      super(arg0_m9c158ec6a742e88d);
   }
}
