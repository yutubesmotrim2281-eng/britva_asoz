package net.minecraft.world.entity.projectile;

import java.util.Optional;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class ProjectileUtil {
   private static final float DEFAULT_ENTITY_HIT_RESULT_MARGIN = 0.3F;

   @Nullable
   public static EntityHitResult getEntityHitResult(
      Level arg0_mc9144c216a2e9794,
      Entity arg1_mc9144c216a2e9794,
      Vec3 arg2_mc9144c216a2e9794,
      Vec3 arg3_mc9144c216a2e9794,
      AABB arg4_mc9144c216a2e9794,
      Predicate<Entity> arg5_mc9144c216a2e9794,
      float arg6_mc9144c216a2e9794
   ) {
      double local7_1_mc9144c216a2e9794 = Double.MAX_VALUE;
      Optional<Vec3> local9_2_mc9144c216a2e9794 = Optional.empty();
      Entity local10_3_mc9144c216a2e9794 = null;

      for (Entity local12_5_mc9144c216a2e9794 : arg0_mc9144c216a2e9794.getEntities(arg1_mc9144c216a2e9794, arg4_mc9144c216a2e9794, arg5_mc9144c216a2e9794)) {
         AABB local13_6_mc9144c216a2e9794 = local12_5_mc9144c216a2e9794.getBoundingBox().inflate(arg6_mc9144c216a2e9794);
         Optional<Vec3> local14_7_mc9144c216a2e9794 = local13_6_mc9144c216a2e9794.clip(arg2_mc9144c216a2e9794, arg3_mc9144c216a2e9794);
         if (local14_7_mc9144c216a2e9794.isPresent()) {
            double local15_8_mc9144c216a2e9794 = arg2_mc9144c216a2e9794.distanceToSqr(local14_7_mc9144c216a2e9794.get());
            if (local15_8_mc9144c216a2e9794 < local7_1_mc9144c216a2e9794) {
               local10_3_mc9144c216a2e9794 = local12_5_mc9144c216a2e9794;
               local7_1_mc9144c216a2e9794 = local15_8_mc9144c216a2e9794;
               local9_2_mc9144c216a2e9794 = local14_7_mc9144c216a2e9794;
            }
         }
      }

      return local10_3_mc9144c216a2e9794 == null ? null : new EntityHitResult(local10_3_mc9144c216a2e9794, local9_2_mc9144c216a2e9794.get());
   }

   public static HitResult getHitResultOnViewVector(Entity arg0_m36362c1e9514b9f9, Predicate<Entity> arg1_m36362c1e9514b9f9, double arg2_m36362c1e9514b9f9) {
      Vec3 local4_1_m36362c1e9514b9f9 = arg0_m36362c1e9514b9f9.getViewVector(0.0F).scale(arg2_m36362c1e9514b9f9);
      Level local5_2_m36362c1e9514b9f9 = arg0_m36362c1e9514b9f9.level();
      Vec3 local6_3_m36362c1e9514b9f9 = arg0_m36362c1e9514b9f9.getEyePosition();
      return getHitResult(
         local6_3_m36362c1e9514b9f9,
         arg0_m36362c1e9514b9f9,
         arg1_m36362c1e9514b9f9,
         local4_1_m36362c1e9514b9f9,
         local5_2_m36362c1e9514b9f9,
         0.0F,
         ClipContext.Block.COLLIDER
      );
   }

   public static InteractionHand getWeaponHoldingHand(LivingEntity arg0_mc40392ff159e892e, Item arg1_mc40392ff159e892e) {
      return arg0_mc40392ff159e892e.getMainHandItem().is(arg1_mc40392ff159e892e) ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
   }

   public static AbstractArrow getMobArrow(
      LivingEntity arg0_m1e705dd952aa8619, ItemStack arg1_m1e705dd952aa8619, float arg2_m1e705dd952aa8619, @Nullable ItemStack arg3_m1e705dd952aa8619
   ) {
      ArrowItem local4_3_m1e705dd952aa8619 = (ArrowItem)(arg1_m1e705dd952aa8619.getItem() instanceof ArrowItem ? arg1_m1e705dd952aa8619.getItem() : Items.ARROW);
      AbstractArrow local5_4_m1e705dd952aa8619 = local4_3_m1e705dd952aa8619.createArrow(
         arg0_m1e705dd952aa8619.level(), arg1_m1e705dd952aa8619, arg0_m1e705dd952aa8619, arg3_m1e705dd952aa8619
      );
      local5_4_m1e705dd952aa8619.setBaseDamageFromMob(arg2_m1e705dd952aa8619);
      return local5_4_m1e705dd952aa8619;
   }

   public static void rotateTowardsMovement(Entity arg0_m3e8ede6df7b5d6bf, float arg1_m3e8ede6df7b5d6bf) {
      Vec3 local2_1_m3e8ede6df7b5d6bf = arg0_m3e8ede6df7b5d6bf.getDeltaMovement();
      if (local2_1_m3e8ede6df7b5d6bf.lengthSqr() != 0.0) {
         double local3_2_m3e8ede6df7b5d6bf = local2_1_m3e8ede6df7b5d6bf.horizontalDistance();
         arg0_m3e8ede6df7b5d6bf.setYRot((float)(Mth.atan2(local2_1_m3e8ede6df7b5d6bf.z, local2_1_m3e8ede6df7b5d6bf.x) * 180.0 / (float) Math.PI) + 90.0F);
         arg0_m3e8ede6df7b5d6bf.setXRot((float)(Mth.atan2(local3_2_m3e8ede6df7b5d6bf, local2_1_m3e8ede6df7b5d6bf.y) * 180.0 / (float) Math.PI) - 90.0F);

         while (arg0_m3e8ede6df7b5d6bf.getXRot() - arg0_m3e8ede6df7b5d6bf.xRotO < -180.0F) {
            arg0_m3e8ede6df7b5d6bf.xRotO -= 360.0F;
         }

         while (arg0_m3e8ede6df7b5d6bf.getXRot() - arg0_m3e8ede6df7b5d6bf.xRotO >= 180.0F) {
            arg0_m3e8ede6df7b5d6bf.xRotO += 360.0F;
         }

         while (arg0_m3e8ede6df7b5d6bf.getYRot() - arg0_m3e8ede6df7b5d6bf.yRotO < -180.0F) {
            arg0_m3e8ede6df7b5d6bf.yRotO -= 360.0F;
         }

         while (arg0_m3e8ede6df7b5d6bf.getYRot() - arg0_m3e8ede6df7b5d6bf.yRotO >= 180.0F) {
            arg0_m3e8ede6df7b5d6bf.yRotO += 360.0F;
         }

         arg0_m3e8ede6df7b5d6bf.setXRot(Mth.lerp(arg1_m3e8ede6df7b5d6bf, arg0_m3e8ede6df7b5d6bf.xRotO, arg0_m3e8ede6df7b5d6bf.getXRot()));
         arg0_m3e8ede6df7b5d6bf.setYRot(Mth.lerp(arg1_m3e8ede6df7b5d6bf, arg0_m3e8ede6df7b5d6bf.yRotO, arg0_m3e8ede6df7b5d6bf.getYRot()));
      }
   }

   private static HitResult getHitResult(
      Vec3 arg0_m07bbb22bae195140,
      Entity arg1_m07bbb22bae195140,
      Predicate<Entity> arg2_m07bbb22bae195140,
      Vec3 arg3_m07bbb22bae195140,
      Level arg4_m07bbb22bae195140,
      float arg5_m07bbb22bae195140,
      ClipContext.Block arg6_m07bbb22bae195140
   ) {
      Vec3 local7_1_m07bbb22bae195140 = arg0_m07bbb22bae195140.add(arg3_m07bbb22bae195140);
      HitResult local8_2_m07bbb22bae195140 = arg4_m07bbb22bae195140.clipIncludingBorder(
         new ClipContext(arg0_m07bbb22bae195140, local7_1_m07bbb22bae195140, arg6_m07bbb22bae195140, ClipContext.Fluid.NONE, arg1_m07bbb22bae195140)
      );
      if (local8_2_m07bbb22bae195140.getType() != HitResult.Type.MISS) {
         local7_1_m07bbb22bae195140 = local8_2_m07bbb22bae195140.getLocation();
      }

      HitResult local9_4_m07bbb22bae195140 = getEntityHitResult(
         arg4_m07bbb22bae195140,
         arg1_m07bbb22bae195140,
         arg0_m07bbb22bae195140,
         local7_1_m07bbb22bae195140,
         arg1_m07bbb22bae195140.getBoundingBox().expandTowards(arg3_m07bbb22bae195140).inflate(1.0),
         arg2_m07bbb22bae195140,
         arg5_m07bbb22bae195140
      );
      if (local9_4_m07bbb22bae195140 != null) {
         local8_2_m07bbb22bae195140 = local9_4_m07bbb22bae195140;
      }

      return local8_2_m07bbb22bae195140;
   }

   @Nullable
   public static EntityHitResult getEntityHitResult(
      Entity arg0_m98a275544d3ce32b,
      Vec3 arg1_m98a275544d3ce32b,
      Vec3 arg2_m98a275544d3ce32b,
      AABB arg3_m98a275544d3ce32b,
      Predicate<Entity> arg4_m98a275544d3ce32b,
      double arg5_m98a275544d3ce32b
   ) {
      Level local7_1_m98a275544d3ce32b = arg0_m98a275544d3ce32b.level();
      double local8_2_m98a275544d3ce32b = arg5_m98a275544d3ce32b;
      Entity local10_3_m98a275544d3ce32b = null;
      Vec3 local11_4_m98a275544d3ce32b = null;

      for (Entity local13_6_m98a275544d3ce32b : local7_1_m98a275544d3ce32b.getEntities(arg0_m98a275544d3ce32b, arg3_m98a275544d3ce32b, arg4_m98a275544d3ce32b)) {
         AABB local14_7_m98a275544d3ce32b = local13_6_m98a275544d3ce32b.getBoundingBox().inflate(local13_6_m98a275544d3ce32b.getPickRadius());
         Optional<Vec3> local15_8_m98a275544d3ce32b = local14_7_m98a275544d3ce32b.clip(arg1_m98a275544d3ce32b, arg2_m98a275544d3ce32b);
         if (local14_7_m98a275544d3ce32b.contains(arg1_m98a275544d3ce32b)) {
            if (local8_2_m98a275544d3ce32b >= 0.0) {
               local10_3_m98a275544d3ce32b = local13_6_m98a275544d3ce32b;
               local11_4_m98a275544d3ce32b = local15_8_m98a275544d3ce32b.orElse(arg1_m98a275544d3ce32b);
               local8_2_m98a275544d3ce32b = 0.0;
            }
         } else if (local15_8_m98a275544d3ce32b.isPresent()) {
            Vec3 local16_10_m98a275544d3ce32b = local15_8_m98a275544d3ce32b.get();
            double local17_11_m98a275544d3ce32b = arg1_m98a275544d3ce32b.distanceToSqr(local16_10_m98a275544d3ce32b);
            if (local17_11_m98a275544d3ce32b < local8_2_m98a275544d3ce32b || local8_2_m98a275544d3ce32b == 0.0) {
               if (local13_6_m98a275544d3ce32b.getRootVehicle() == arg0_m98a275544d3ce32b.getRootVehicle()) {
                  if (local8_2_m98a275544d3ce32b == 0.0) {
                     local10_3_m98a275544d3ce32b = local13_6_m98a275544d3ce32b;
                     local11_4_m98a275544d3ce32b = local16_10_m98a275544d3ce32b;
                  }
               } else {
                  local10_3_m98a275544d3ce32b = local13_6_m98a275544d3ce32b;
                  local11_4_m98a275544d3ce32b = local16_10_m98a275544d3ce32b;
                  local8_2_m98a275544d3ce32b = local17_11_m98a275544d3ce32b;
               }
            }
         }
      }

      return local10_3_m98a275544d3ce32b == null ? null : new EntityHitResult(local10_3_m98a275544d3ce32b, local11_4_m98a275544d3ce32b);
   }

   public static HitResult getHitResultOnMoveVector(Entity arg0_m305a9034b236fdbc, Predicate<Entity> arg1_m305a9034b236fdbc) {
      Vec3 local2_1_m305a9034b236fdbc = arg0_m305a9034b236fdbc.getDeltaMovement();
      Level local3_2_m305a9034b236fdbc = arg0_m305a9034b236fdbc.level();
      Vec3 local4_3_m305a9034b236fdbc = arg0_m305a9034b236fdbc.position();
      return getHitResult(
         local4_3_m305a9034b236fdbc,
         arg0_m305a9034b236fdbc,
         arg1_m305a9034b236fdbc,
         local2_1_m305a9034b236fdbc,
         local3_2_m305a9034b236fdbc,
         0.3F,
         ClipContext.Block.COLLIDER
      );
   }

   @Nullable
   public static EntityHitResult getEntityHitResult(
      Level arg0_m7464721801ef4bcb,
      Entity arg1_m7464721801ef4bcb,
      Vec3 arg2_m7464721801ef4bcb,
      Vec3 arg3_m7464721801ef4bcb,
      AABB arg4_m7464721801ef4bcb,
      Predicate<Entity> arg5_m7464721801ef4bcb
   ) {
      return getEntityHitResult(
         arg0_m7464721801ef4bcb, arg1_m7464721801ef4bcb, arg2_m7464721801ef4bcb, arg3_m7464721801ef4bcb, arg4_m7464721801ef4bcb, arg5_m7464721801ef4bcb, 0.3F
      );
   }

   public static HitResult getHitResultOnMoveVector(
      Entity arg0_maebf238eedd0f242, Predicate<Entity> arg1_maebf238eedd0f242, ClipContext.Block arg2_maebf238eedd0f242
   ) {
      Vec3 local3_1_maebf238eedd0f242 = arg0_maebf238eedd0f242.getDeltaMovement();
      Level local4_2_maebf238eedd0f242 = arg0_maebf238eedd0f242.level();
      Vec3 local5_3_maebf238eedd0f242 = arg0_maebf238eedd0f242.position();
      return getHitResult(
         local5_3_maebf238eedd0f242,
         arg0_maebf238eedd0f242,
         arg1_maebf238eedd0f242,
         local3_1_maebf238eedd0f242,
         local4_2_maebf238eedd0f242,
         0.3F,
         arg2_maebf238eedd0f242
      );
   }
}
