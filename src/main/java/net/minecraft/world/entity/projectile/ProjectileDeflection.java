package net.minecraft.world.entity.projectile;

import javax.annotation.Nullable;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

@FunctionalInterface
public interface ProjectileDeflection {
   ProjectileDeflection NONE = (arg0_m1f9466558ffdccb4, arg1_m1f9466558ffdccb4, arg2_m1f9466558ffdccb4) -> {};
   ProjectileDeflection REVERSE = (arg0_mea6fcf07df3abfce, arg1_mea6fcf07df3abfce, arg2_mea6fcf07df3abfce) -> {
      float local3_1_mea6fcf07df3abfce = 170.0F + arg2_mea6fcf07df3abfce.nextFloat() * 20.0F;
      arg0_mea6fcf07df3abfce.setDeltaMovement(arg0_mea6fcf07df3abfce.getDeltaMovement().scale(-0.5));
      arg0_mea6fcf07df3abfce.setYRot(arg0_mea6fcf07df3abfce.getYRot() + local3_1_mea6fcf07df3abfce);
      arg0_mea6fcf07df3abfce.yRotO += local3_1_mea6fcf07df3abfce;
      arg0_mea6fcf07df3abfce.hasImpulse = true;
   };
   ProjectileDeflection AIM_DEFLECT = (arg0_m2820445d9cbb8e05, arg1_m2820445d9cbb8e05, arg2_m2820445d9cbb8e05) -> {
      if (arg1_m2820445d9cbb8e05 != null) {
         Vec3 local3_1_m2820445d9cbb8e05 = arg1_m2820445d9cbb8e05.getLookAngle().normalize();
         arg0_m2820445d9cbb8e05.setDeltaMovement(local3_1_m2820445d9cbb8e05);
         arg0_m2820445d9cbb8e05.hasImpulse = true;
      }
   };
   ProjectileDeflection MOMENTUM_DEFLECT = (arg0_m184bfca45ac8a0f6, arg1_m184bfca45ac8a0f6, arg2_m184bfca45ac8a0f6) -> {
      if (arg1_m184bfca45ac8a0f6 != null) {
         Vec3 local3_1_m184bfca45ac8a0f6 = arg1_m184bfca45ac8a0f6.getDeltaMovement().normalize();
         arg0_m184bfca45ac8a0f6.setDeltaMovement(local3_1_m184bfca45ac8a0f6);
         arg0_m184bfca45ac8a0f6.hasImpulse = true;
      }
   };

   void deflect(Projectile var1, @Nullable Entity var2, RandomSource var3);
}
