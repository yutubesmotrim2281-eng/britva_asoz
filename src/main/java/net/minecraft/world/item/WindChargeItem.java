package net.minecraft.world.item;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.windcharge.WindCharge;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.Vec3;

public class WindChargeItem extends Item implements ProjectileItem {
   public static float PROJECTILE_SHOOT_POWER = 1.5F;

   @Override
   public InteractionResult use(Level arg0_m629ad5c532ae7f55, Player arg1_m629ad5c532ae7f55, InteractionHand arg2_m629ad5c532ae7f55) {
      ItemStack local4_1_m629ad5c532ae7f55 = arg1_m629ad5c532ae7f55.getItemInHand(arg2_m629ad5c532ae7f55);
      if (arg0_m629ad5c532ae7f55 instanceof ServerLevel local5_2_m629ad5c532ae7f55) {
         Projectile.spawnProjectileFromRotation(
            (arg2_mb5aa7b7a6613e327, arg3_mb5aa7b7a6613e327, arg4_mb5aa7b7a6613e327) -> new WindCharge(
               arg1_m629ad5c532ae7f55,
               arg0_m629ad5c532ae7f55,
               arg1_m629ad5c532ae7f55.position().x(),
               arg1_m629ad5c532ae7f55.getEyePosition().y(),
               arg1_m629ad5c532ae7f55.position().z()
            ),
            local5_2_m629ad5c532ae7f55,
            local4_1_m629ad5c532ae7f55,
            arg1_m629ad5c532ae7f55,
            0.0F,
            PROJECTILE_SHOOT_POWER,
            1.0F
         );
      }

      arg0_m629ad5c532ae7f55.playSound(
         null,
         arg1_m629ad5c532ae7f55.getX(),
         arg1_m629ad5c532ae7f55.getY(),
         arg1_m629ad5c532ae7f55.getZ(),
         SoundEvents.WIND_CHARGE_THROW,
         SoundSource.NEUTRAL,
         0.5F,
         0.4F / (arg0_m629ad5c532ae7f55.getRandom().nextFloat() * 0.4F + 0.8F)
      );
      arg1_m629ad5c532ae7f55.awardStat(Stats.ITEM_USED.get(this));
      local4_1_m629ad5c532ae7f55.consume(1, arg1_m629ad5c532ae7f55);
      return InteractionResult.SUCCESS;
   }

   @Override
   public Projectile asProjectile(
      Level arg0_md16693a6097aca64, Position arg1_md16693a6097aca64, ItemStack arg2_md16693a6097aca64, Direction arg3_md16693a6097aca64
   ) {
      RandomSource local5_1_md16693a6097aca64 = arg0_md16693a6097aca64.getRandom();
      double local6_2_md16693a6097aca64 = local5_1_md16693a6097aca64.triangle(arg3_md16693a6097aca64.getStepX(), 0.11485000000000001);
      double local8_3_md16693a6097aca64 = local5_1_md16693a6097aca64.triangle(arg3_md16693a6097aca64.getStepY(), 0.11485000000000001);
      double local10_4_md16693a6097aca64 = local5_1_md16693a6097aca64.triangle(arg3_md16693a6097aca64.getStepZ(), 0.11485000000000001);
      Vec3 local12_5_md16693a6097aca64 = new Vec3(local6_2_md16693a6097aca64, local8_3_md16693a6097aca64, local10_4_md16693a6097aca64);
      WindCharge local13_6_md16693a6097aca64 = new WindCharge(
         arg0_md16693a6097aca64, arg1_md16693a6097aca64.x(), arg1_md16693a6097aca64.y(), arg1_md16693a6097aca64.z(), local12_5_md16693a6097aca64
      );
      local13_6_md16693a6097aca64.setDeltaMovement(local12_5_md16693a6097aca64);
      return local13_6_md16693a6097aca64;
   }

   public WindChargeItem(Item.Properties arg0_m32759ab779c381c7) {
      super(arg0_m32759ab779c381c7);
   }

   @Override
   public ProjectileItem.DispenseConfig createDispenseConfig() {
      return ProjectileItem.DispenseConfig.builder()
         .positionFunction((arg0_m4c8ba0a9391c3241, arg1_m4c8ba0a9391c3241) -> DispenserBlock.getDispensePosition(arg0_m4c8ba0a9391c3241, 1.0, Vec3.ZERO))
         .uncertainty(6.6666665F)
         .power(1.0F)
         .overrideDispenseEvent(1051)
         .build();
   }

   @Override
   public void shoot(
      Projectile arg0_m9942f36616b2ec81,
      double arg1_m9942f36616b2ec81,
      double arg2_m9942f36616b2ec81,
      double arg3_m9942f36616b2ec81,
      float arg4_m9942f36616b2ec81,
      float arg5_m9942f36616b2ec81
   ) {
   }
}
