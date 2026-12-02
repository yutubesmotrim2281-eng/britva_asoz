package net.minecraft.world.entity.projectile;

import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class ThrownEgg extends ThrowableItemProjectile {
   private static final EntityDimensions ZERO_SIZED_DIMENSIONS = EntityDimensions.fixed(0.0F, 0.0F);

   @Override
   protected void onHit(HitResult arg0_m458671f45a55ac5e) {
      super.onHit(arg0_m458671f45a55ac5e);
      if (!this.level().isClientSide) {
         if (this.random.nextInt(8) == 0) {
            int local2_1_m458671f45a55ac5e = 1;
            if (this.random.nextInt(32) == 0) {
               local2_1_m458671f45a55ac5e = 4;
            }

            for (int local3_3_m458671f45a55ac5e = 0; local3_3_m458671f45a55ac5e < local2_1_m458671f45a55ac5e; local3_3_m458671f45a55ac5e++) {
               Chicken local4_4_m458671f45a55ac5e = EntityType.CHICKEN.create(this.level(), EntitySpawnReason.TRIGGERED);
               if (local4_4_m458671f45a55ac5e != null) {
                  local4_4_m458671f45a55ac5e.setAge(-24000);
                  local4_4_m458671f45a55ac5e.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);
                  if (!local4_4_m458671f45a55ac5e.fudgePositionAfterSizeChange(ZERO_SIZED_DIMENSIONS)) {
                     break;
                  }

                  this.level().addFreshEntity(local4_4_m458671f45a55ac5e);
               }
            }
         }

         this.level().broadcastEntityEvent(this, (byte)3);
         this.discard();
      }
   }

   public ThrownEgg(Level arg0_mfefd87af93fa2db0, LivingEntity arg1_mfefd87af93fa2db0, ItemStack arg2_mfefd87af93fa2db0) {
      super(EntityType.EGG, arg1_mfefd87af93fa2db0, arg0_mfefd87af93fa2db0, arg2_mfefd87af93fa2db0);
   }

   @Override
   protected void onHitEntity(EntityHitResult arg0_m277b5f0a7439e5c3) {
      super.onHitEntity(arg0_m277b5f0a7439e5c3);
      arg0_m277b5f0a7439e5c3.getEntity().hurt(this.damageSources().thrown(this, this.getOwner()), 0.0F);
   }

   public ThrownEgg(EntityType<? extends ThrownEgg> arg0_m9d56ea07a573b4b9, Level arg1_m9d56ea07a573b4b9) {
      super(arg0_m9d56ea07a573b4b9, arg1_m9d56ea07a573b4b9);
   }

   public ThrownEgg(
      Level arg0_md92f1746fa6cb347,
      double arg1_md92f1746fa6cb347,
      double arg2_md92f1746fa6cb347,
      double arg3_md92f1746fa6cb347,
      ItemStack arg4_md92f1746fa6cb347
   ) {
      super(EntityType.EGG, arg1_md92f1746fa6cb347, arg2_md92f1746fa6cb347, arg3_md92f1746fa6cb347, arg0_md92f1746fa6cb347, arg4_md92f1746fa6cb347);
   }

   @Override
   protected Item getDefaultItem() {
      return Items.EGG;
   }

   @Override
   public void handleEntityEvent(byte arg0_m7fdfe2d79abfa20f) {
      if (arg0_m7fdfe2d79abfa20f == 3) {
         double local2_1_m7fdfe2d79abfa20f = 0.08;

         for (int local4_2_m7fdfe2d79abfa20f = 0; local4_2_m7fdfe2d79abfa20f < 8; local4_2_m7fdfe2d79abfa20f++) {
            this.level()
               .addParticle(
                  new ItemParticleOption(ParticleTypes.ITEM, this.getItem()),
                  this.getX(),
                  this.getY(),
                  this.getZ(),
                  (this.random.nextFloat() - 0.5) * 0.08,
                  (this.random.nextFloat() - 0.5) * 0.08,
                  (this.random.nextFloat() - 0.5) * 0.08
               );
         }
      }
   }
}
