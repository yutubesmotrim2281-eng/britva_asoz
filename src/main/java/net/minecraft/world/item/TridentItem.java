package net.minecraft.world.item;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Position;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class TridentItem extends Item implements ProjectileItem {
   public static final int THROW_THRESHOLD_TIME = 10;
   public static final float BASE_DAMAGE = 8.0F;
   public static final float PROJECTILE_SHOOT_POWER = 2.5F;

   @Override
   public ItemUseAnimation getUseAnimation(ItemStack arg0_m359d8920a30bb9f4) {
      return ItemUseAnimation.SPEAR;
   }

   @Override
   public Projectile asProjectile(
      Level arg0_mf325a2d12b6fc7d5, Position arg1_mf325a2d12b6fc7d5, ItemStack arg2_mf325a2d12b6fc7d5, Direction arg3_mf325a2d12b6fc7d5
   ) {
      ThrownTrident local5_1_mf325a2d12b6fc7d5 = new ThrownTrident(
         arg0_mf325a2d12b6fc7d5, arg1_mf325a2d12b6fc7d5.x(), arg1_mf325a2d12b6fc7d5.y(), arg1_mf325a2d12b6fc7d5.z(), arg2_mf325a2d12b6fc7d5.copyWithCount(1)
      );
      local5_1_mf325a2d12b6fc7d5.pickup = AbstractArrow.Pickup.ALLOWED;
      return local5_1_mf325a2d12b6fc7d5;
   }

   @Override
   public boolean releaseUsing(ItemStack arg0_m7d268f2eae286f9f, Level arg1_m7d268f2eae286f9f, LivingEntity arg2_m7d268f2eae286f9f, int arg3_m7d268f2eae286f9f) {
      if (arg2_m7d268f2eae286f9f instanceof Player local5_1_m7d268f2eae286f9f) {
         int local6_2_m7d268f2eae286f9f = this.getUseDuration(arg0_m7d268f2eae286f9f, arg2_m7d268f2eae286f9f) - arg3_m7d268f2eae286f9f;
         if (local6_2_m7d268f2eae286f9f < 10) {
            return false;
         }

         float local7_4_m7d268f2eae286f9f = EnchantmentHelper.getTridentSpinAttackStrength(arg0_m7d268f2eae286f9f, local5_1_m7d268f2eae286f9f);
         if (local7_4_m7d268f2eae286f9f > 0.0F && !local5_1_m7d268f2eae286f9f.isInWaterOrRain()) {
            return false;
         }

         if (arg0_m7d268f2eae286f9f.nextDamageWillBreak()) {
            return false;
         }

         Holder<SoundEvent> local8_7_m7d268f2eae286f9f = EnchantmentHelper.pickHighestLevel(arg0_m7d268f2eae286f9f, EnchantmentEffectComponents.TRIDENT_SOUND)
            .orElse(SoundEvents.TRIDENT_THROW);
         local5_1_m7d268f2eae286f9f.awardStat(Stats.ITEM_USED.get(this));
         if (arg1_m7d268f2eae286f9f instanceof ServerLevel local9_8_m7d268f2eae286f9f) {
            arg0_m7d268f2eae286f9f.hurtWithoutBreaking(1, local5_1_m7d268f2eae286f9f);
            if (local7_4_m7d268f2eae286f9f == 0.0F) {
               ThrownTrident local10_9_m7d268f2eae286f9f = Projectile.spawnProjectileFromRotation(
                  ThrownTrident::new, local9_8_m7d268f2eae286f9f, arg0_m7d268f2eae286f9f, local5_1_m7d268f2eae286f9f, 0.0F, 2.5F, 1.0F
               );
               if (local5_1_m7d268f2eae286f9f.hasInfiniteMaterials()) {
                  local10_9_m7d268f2eae286f9f.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
               } else {
                  local5_1_m7d268f2eae286f9f.getInventory().removeItem(arg0_m7d268f2eae286f9f);
               }

               arg1_m7d268f2eae286f9f.playSound(null, local10_9_m7d268f2eae286f9f, local8_7_m7d268f2eae286f9f.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
               return true;
            }
         }

         if (local7_4_m7d268f2eae286f9f > 0.0F) {
            float local9_13_m7d268f2eae286f9f = local5_1_m7d268f2eae286f9f.getYRot();
            float local10_14_m7d268f2eae286f9f = local5_1_m7d268f2eae286f9f.getXRot();
            float local11_15_m7d268f2eae286f9f = -Mth.sin(local9_13_m7d268f2eae286f9f * (float) (Math.PI / 180.0))
               * Mth.cos(local10_14_m7d268f2eae286f9f * (float) (Math.PI / 180.0));
            float local12_16_m7d268f2eae286f9f = -Mth.sin(local10_14_m7d268f2eae286f9f * (float) (Math.PI / 180.0));
            float local13_17_m7d268f2eae286f9f = Mth.cos(local9_13_m7d268f2eae286f9f * (float) (Math.PI / 180.0))
               * Mth.cos(local10_14_m7d268f2eae286f9f * (float) (Math.PI / 180.0));
            float local14_18_m7d268f2eae286f9f = Mth.sqrt(
               local11_15_m7d268f2eae286f9f * local11_15_m7d268f2eae286f9f
                  + local12_16_m7d268f2eae286f9f * local12_16_m7d268f2eae286f9f
                  + local13_17_m7d268f2eae286f9f * local13_17_m7d268f2eae286f9f
            );
            local11_15_m7d268f2eae286f9f *= local7_4_m7d268f2eae286f9f / local14_18_m7d268f2eae286f9f;
            local12_16_m7d268f2eae286f9f *= local7_4_m7d268f2eae286f9f / local14_18_m7d268f2eae286f9f;
            local13_17_m7d268f2eae286f9f *= local7_4_m7d268f2eae286f9f / local14_18_m7d268f2eae286f9f;
            local5_1_m7d268f2eae286f9f.push(local11_15_m7d268f2eae286f9f, local12_16_m7d268f2eae286f9f, local13_17_m7d268f2eae286f9f);
            local5_1_m7d268f2eae286f9f.startAutoSpinAttack(20, 8.0F, arg0_m7d268f2eae286f9f);
            if (local5_1_m7d268f2eae286f9f.onGround()) {
               float local15_19_m7d268f2eae286f9f = 1.1999999F;
               local5_1_m7d268f2eae286f9f.move(MoverType.SELF, new Vec3(0.0, 1.1999999F, 0.0));
            }

            arg1_m7d268f2eae286f9f.playSound(null, local5_1_m7d268f2eae286f9f, local8_7_m7d268f2eae286f9f.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public TridentItem(Item.Properties arg0_m1f8d15c292cf1bd8) {
      super(arg0_m1f8d15c292cf1bd8);
   }

   @Override
   public boolean hurtEnemy(ItemStack arg0_m0a65b8c3acaa8729, LivingEntity arg1_m0a65b8c3acaa8729, LivingEntity arg2_m0a65b8c3acaa8729) {
      return true;
   }

   @Override
   public boolean canAttackBlock(
      BlockState arg0_m51d23a7fb62deb97, Level arg1_m51d23a7fb62deb97, BlockPos arg2_m51d23a7fb62deb97, Player arg3_m51d23a7fb62deb97
   ) {
      return !arg3_m51d23a7fb62deb97.isCreative();
   }

   public static ItemAttributeModifiers createAttributes() {
      return ItemAttributeModifiers.builder()
         .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, 8.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
         .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, -2.9F, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
         .build();
   }

   @Override
   public int getUseDuration(ItemStack arg0_mc88df21828d23e71, LivingEntity arg1_mc88df21828d23e71) {
      return 72000;
   }

   @Override
   public void postHurtEnemy(ItemStack arg0_m5cc8f5183824016b, LivingEntity arg1_m5cc8f5183824016b, LivingEntity arg2_m5cc8f5183824016b) {
      arg0_m5cc8f5183824016b.hurtAndBreak(1, arg2_m5cc8f5183824016b, EquipmentSlot.MAINHAND);
   }

   @Override
   public InteractionResult use(Level arg0_m1e360fcec44ae239, Player arg1_m1e360fcec44ae239, InteractionHand arg2_m1e360fcec44ae239) {
      ItemStack local4_1_m1e360fcec44ae239 = arg1_m1e360fcec44ae239.getItemInHand(arg2_m1e360fcec44ae239);
      if (local4_1_m1e360fcec44ae239.nextDamageWillBreak()) {
         return InteractionResult.FAIL;
      }

      if (EnchantmentHelper.getTridentSpinAttackStrength(local4_1_m1e360fcec44ae239, arg1_m1e360fcec44ae239) > 0.0F
         && !arg1_m1e360fcec44ae239.isInWaterOrRain()) {
         return InteractionResult.FAIL;
      }

      arg1_m1e360fcec44ae239.startUsingItem(arg2_m1e360fcec44ae239);
      return InteractionResult.CONSUME;
   }

   public static Tool createToolProperties() {
      return new Tool(List.of(), 1.0F, 2);
   }
}
