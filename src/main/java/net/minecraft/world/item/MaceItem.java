package net.minecraft.world.item;

import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class MaceItem extends Item {
   private static final int DEFAULT_ATTACK_DAMAGE = 5;
   private static final float DEFAULT_ATTACK_SPEED = -3.4F;
   public static final float SMASH_ATTACK_FALL_THRESHOLD = 1.5F;
   private static final float SMASH_ATTACK_HEAVY_THRESHOLD = 5.0F;
   public static final float SMASH_ATTACK_KNOCKBACK_RADIUS = 3.5F;
   private static final float SMASH_ATTACK_KNOCKBACK_POWER = 0.7F;

   private static double getKnockbackPower(Entity arg0_m192177d0c8162826, LivingEntity arg1_m192177d0c8162826, Vec3 arg2_m192177d0c8162826) {
      return (3.5 - arg2_m192177d0c8162826.length())
         * 0.7F
         * (arg0_m192177d0c8162826.fallDistance > 5.0F ? 2 : 1)
         * (1.0 - arg1_m192177d0c8162826.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
   }

   @Override
   public void postHurtEnemy(ItemStack arg0_me1f60d92d581465c, LivingEntity arg1_me1f60d92d581465c, LivingEntity arg2_me1f60d92d581465c) {
      arg0_me1f60d92d581465c.hurtAndBreak(1, arg2_me1f60d92d581465c, EquipmentSlot.MAINHAND);
      if (canSmashAttack(arg2_me1f60d92d581465c)) {
         arg2_me1f60d92d581465c.resetFallDistance();
      }
   }

   @Override
   public float getAttackDamageBonus(Entity arg0_mc937f21f32ad5631, float arg1_mc937f21f32ad5631, DamageSource arg2_mc937f21f32ad5631) {
      if (arg2_mc937f21f32ad5631.getDirectEntity() instanceof LivingEntity local4_1_mc937f21f32ad5631) {
         if (!canSmashAttack(local4_1_mc937f21f32ad5631)) {
            return 0.0F;
         }

         float local5_3_mc937f21f32ad5631 = 3.0F;
         float local6_4_mc937f21f32ad5631 = 8.0F;
         float local7_5_mc937f21f32ad5631 = local4_1_mc937f21f32ad5631.fallDistance;
         float local8_6_mc937f21f32ad5631;
         if (local7_5_mc937f21f32ad5631 <= 3.0F) {
            local8_6_mc937f21f32ad5631 = 4.0F * local7_5_mc937f21f32ad5631;
         } else if (local7_5_mc937f21f32ad5631 <= 8.0F) {
            local8_6_mc937f21f32ad5631 = 12.0F + 2.0F * (local7_5_mc937f21f32ad5631 - 3.0F);
         } else {
            local8_6_mc937f21f32ad5631 = 22.0F + local7_5_mc937f21f32ad5631 - 8.0F;
         }

         return local4_1_mc937f21f32ad5631.level() instanceof ServerLevel local9_11_mc937f21f32ad5631
            ? local8_6_mc937f21f32ad5631
               + EnchantmentHelper.modifyFallBasedDamage(
                     local9_11_mc937f21f32ad5631, local4_1_mc937f21f32ad5631.getWeaponItem(), arg0_mc937f21f32ad5631, arg2_mc937f21f32ad5631, 0.0F
                  )
                  * local7_5_mc937f21f32ad5631
            : local8_6_mc937f21f32ad5631;
      } else {
         return 0.0F;
      }
   }

   @Override
   public boolean canAttackBlock(
      BlockState arg0_ma466d673feb0739d, Level arg1_ma466d673feb0739d, BlockPos arg2_ma466d673feb0739d, Player arg3_ma466d673feb0739d
   ) {
      return !arg3_ma466d673feb0739d.isCreative();
   }

   private static Predicate<LivingEntity> knockbackPredicate(Entity arg0_m5275cc81a36b9cb7, Entity arg1_m5275cc81a36b9cb7) {
      return arg2_m4d00c82ae460b492 -> {
         boolean local3_3_m4d00c82ae460b492 = !arg2_m4d00c82ae460b492.isSpectator();
         boolean local4_6_m4d00c82ae460b492 = arg2_m4d00c82ae460b492 != arg0_m5275cc81a36b9cb7 && arg2_m4d00c82ae460b492 != arg1_m5275cc81a36b9cb7;
         boolean local5_9_m4d00c82ae460b492 = !arg0_m5275cc81a36b9cb7.isAlliedTo(arg2_m4d00c82ae460b492);
         boolean local6_11_m4d00c82ae460b492;
         if (arg2_m4d00c82ae460b492 instanceof TamableAnimal local7_10_m4d00c82ae460b492
            && local7_10_m4d00c82ae460b492.isTame()
            && arg0_m5275cc81a36b9cb7.getUUID().equals(local7_10_m4d00c82ae460b492.getOwnerUUID())) {
            local6_11_m4d00c82ae460b492 = true;
         } else {
            local6_11_m4d00c82ae460b492 = false;
         }

         boolean local7_16_m4d00c82ae460b492 = !local6_11_m4d00c82ae460b492;
         if (arg2_m4d00c82ae460b492 instanceof ArmorStand local8_17_m4d00c82ae460b492 && local8_17_m4d00c82ae460b492.isMarker()) {
            local6_11_m4d00c82ae460b492 = false;
         } else {
            local6_11_m4d00c82ae460b492 = true;
         }

         boolean local8_20_m4d00c82ae460b492 = local6_11_m4d00c82ae460b492;
         boolean local9_23_m4d00c82ae460b492 = arg1_m5275cc81a36b9cb7.distanceToSqr(arg2_m4d00c82ae460b492) <= Math.pow(3.5, 2.0);
         return local3_3_m4d00c82ae460b492
            && local4_6_m4d00c82ae460b492
            && local5_9_m4d00c82ae460b492
            && local7_16_m4d00c82ae460b492
            && local8_20_m4d00c82ae460b492
            && local9_23_m4d00c82ae460b492;
      };
   }

   private Vec3 calculateImpactPosition(ServerPlayer arg0_m2dd1e67e114105b5) {
      return arg0_m2dd1e67e114105b5.isIgnoringFallDamageFromCurrentImpulse()
            && arg0_m2dd1e67e114105b5.currentImpulseImpactPos != null
            && arg0_m2dd1e67e114105b5.currentImpulseImpactPos.y <= arg0_m2dd1e67e114105b5.position().y
         ? arg0_m2dd1e67e114105b5.currentImpulseImpactPos
         : arg0_m2dd1e67e114105b5.position();
   }

   private static void knockback(Level arg0_md850f81652f8afde, Entity arg1_md850f81652f8afde, Entity arg2_md850f81652f8afde) {
      arg0_md850f81652f8afde.levelEvent(2013, arg2_md850f81652f8afde.getOnPos(), 750);
      arg0_md850f81652f8afde.getEntitiesOfClass(
            LivingEntity.class, arg2_md850f81652f8afde.getBoundingBox().inflate(3.5), knockbackPredicate(arg1_md850f81652f8afde, arg2_md850f81652f8afde)
         )
         .forEach(arg2_mfa4702228076a4fc -> {
            Vec3 local3_1_mfa4702228076a4fc = arg2_mfa4702228076a4fc.position().subtract(arg2_md850f81652f8afde.position());
            double local4_2_mfa4702228076a4fc = getKnockbackPower(arg1_md850f81652f8afde, arg2_mfa4702228076a4fc, local3_1_mfa4702228076a4fc);
            Vec3 local6_3_mfa4702228076a4fc = local3_1_mfa4702228076a4fc.normalize().scale(local4_2_mfa4702228076a4fc);
            if (local4_2_mfa4702228076a4fc > 0.0) {
               arg2_mfa4702228076a4fc.push(local6_3_mfa4702228076a4fc.x, 0.7F, local6_3_mfa4702228076a4fc.z);
               if (arg2_mfa4702228076a4fc instanceof ServerPlayer local7_4_mfa4702228076a4fc) {
                  local7_4_mfa4702228076a4fc.connection.send(new ClientboundSetEntityMotionPacket(local7_4_mfa4702228076a4fc));
               }
            }
         });
   }

   public static Tool createToolProperties() {
      return new Tool(List.of(), 1.0F, 2);
   }

   @Override
   public boolean hurtEnemy(ItemStack arg0_mfb1c0156fb2c6b29, LivingEntity arg1_mfb1c0156fb2c6b29, LivingEntity arg2_mfb1c0156fb2c6b29) {
      if (canSmashAttack(arg2_mfb1c0156fb2c6b29)) {
         ServerLevel local4_1_mfb1c0156fb2c6b29 = (ServerLevel)arg2_mfb1c0156fb2c6b29.level();
         arg2_mfb1c0156fb2c6b29.setDeltaMovement(arg2_mfb1c0156fb2c6b29.getDeltaMovement().with(Direction.Axis.Y, 0.01F));
         if (arg2_mfb1c0156fb2c6b29 instanceof ServerPlayer local5_2_mfb1c0156fb2c6b29) {
            local5_2_mfb1c0156fb2c6b29.currentImpulseImpactPos = this.calculateImpactPosition(local5_2_mfb1c0156fb2c6b29);
            local5_2_mfb1c0156fb2c6b29.setIgnoreFallDamageFromCurrentImpulse(true);
            local5_2_mfb1c0156fb2c6b29.connection.send(new ClientboundSetEntityMotionPacket(local5_2_mfb1c0156fb2c6b29));
         }

         if (arg1_mfb1c0156fb2c6b29.onGround()) {
            if (arg2_mfb1c0156fb2c6b29 instanceof ServerPlayer local5_4_mfb1c0156fb2c6b29) {
               local5_4_mfb1c0156fb2c6b29.setSpawnExtraParticlesOnFall(true);
            }

            SoundEvent local5_8_mfb1c0156fb2c6b29 = arg2_mfb1c0156fb2c6b29.fallDistance > 5.0F
               ? SoundEvents.MACE_SMASH_GROUND_HEAVY
               : SoundEvents.MACE_SMASH_GROUND;
            local4_1_mfb1c0156fb2c6b29.playSound(
               null,
               arg2_mfb1c0156fb2c6b29.getX(),
               arg2_mfb1c0156fb2c6b29.getY(),
               arg2_mfb1c0156fb2c6b29.getZ(),
               local5_8_mfb1c0156fb2c6b29,
               arg2_mfb1c0156fb2c6b29.getSoundSource(),
               1.0F,
               1.0F
            );
         } else {
            local4_1_mfb1c0156fb2c6b29.playSound(
               null,
               arg2_mfb1c0156fb2c6b29.getX(),
               arg2_mfb1c0156fb2c6b29.getY(),
               arg2_mfb1c0156fb2c6b29.getZ(),
               SoundEvents.MACE_SMASH_AIR,
               arg2_mfb1c0156fb2c6b29.getSoundSource(),
               1.0F,
               1.0F
            );
         }

         knockback(local4_1_mfb1c0156fb2c6b29, arg2_mfb1c0156fb2c6b29, arg1_mfb1c0156fb2c6b29);
      }

      return true;
   }

   public static ItemAttributeModifiers createAttributes() {
      return ItemAttributeModifiers.builder()
         .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, 5.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
         .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, -3.4F, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
         .build();
   }

   @Nullable
   @Override
   public DamageSource getDamageSource(LivingEntity arg0_m8d5b471a9c5b9c90) {
      return canSmashAttack(arg0_m8d5b471a9c5b9c90)
         ? arg0_m8d5b471a9c5b9c90.damageSources().mace(arg0_m8d5b471a9c5b9c90)
         : super.getDamageSource(arg0_m8d5b471a9c5b9c90);
   }

   public static boolean canSmashAttack(LivingEntity arg0_m5e76a448be77b473) {
      return arg0_m5e76a448be77b473.fallDistance > 1.5F && !arg0_m5e76a448be77b473.isFallFlying();
   }

   public MaceItem(Item.Properties arg0_mea304d59f9328832) {
      super(arg0_mea304d59f9328832);
   }
}
