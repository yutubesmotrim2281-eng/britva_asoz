package net.minecraft.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class Containers {
   public static void dropContents(Level arg0_mcacf16d3548f214e, BlockPos arg1_mcacf16d3548f214e, Container arg2_mcacf16d3548f214e) {
      dropContents(arg0_mcacf16d3548f214e, arg1_mcacf16d3548f214e.getX(), arg1_mcacf16d3548f214e.getY(), arg1_mcacf16d3548f214e.getZ(), arg2_mcacf16d3548f214e);
   }

   public static void dropContents(Level arg0_m65443ee63d9d18ca, BlockPos arg1_m65443ee63d9d18ca, NonNullList<ItemStack> arg2_m65443ee63d9d18ca) {
      arg2_m65443ee63d9d18ca.forEach(
         arg2_mbd8ba045046408f9 -> dropItemStack(
            arg0_m65443ee63d9d18ca, arg1_m65443ee63d9d18ca.getX(), arg1_m65443ee63d9d18ca.getY(), arg1_m65443ee63d9d18ca.getZ(), arg2_mbd8ba045046408f9
         )
      );
   }

   public static void dropContentsOnDestroy(
      BlockState arg0_m11221485175c00bd, BlockState arg1_m11221485175c00bd, Level arg2_m11221485175c00bd, BlockPos arg3_m11221485175c00bd
   ) {
      if (!arg0_m11221485175c00bd.is(arg1_m11221485175c00bd.getBlock())
         && arg2_m11221485175c00bd.getBlockEntity(arg3_m11221485175c00bd) instanceof Container local4_1_m11221485175c00bd) {
         dropContents(arg2_m11221485175c00bd, arg3_m11221485175c00bd, local4_1_m11221485175c00bd);
         arg2_m11221485175c00bd.updateNeighbourForOutputSignal(arg3_m11221485175c00bd, arg0_m11221485175c00bd.getBlock());
      }
   }

   private static void dropContents(
      Level arg0_m8bf718a5dfb0716b,
      double arg1_m8bf718a5dfb0716b,
      double arg2_m8bf718a5dfb0716b,
      double arg3_m8bf718a5dfb0716b,
      Container arg4_m8bf718a5dfb0716b
   ) {
      for (int local8_1_m8bf718a5dfb0716b = 0; local8_1_m8bf718a5dfb0716b < arg4_m8bf718a5dfb0716b.getContainerSize(); local8_1_m8bf718a5dfb0716b++) {
         dropItemStack(
            arg0_m8bf718a5dfb0716b,
            arg1_m8bf718a5dfb0716b,
            arg2_m8bf718a5dfb0716b,
            arg3_m8bf718a5dfb0716b,
            arg4_m8bf718a5dfb0716b.getItem(local8_1_m8bf718a5dfb0716b)
         );
      }
   }

   public static void dropContents(Level arg0_m549722b58a3948be, Entity arg1_m549722b58a3948be, Container arg2_m549722b58a3948be) {
      dropContents(arg0_m549722b58a3948be, arg1_m549722b58a3948be.getX(), arg1_m549722b58a3948be.getY(), arg1_m549722b58a3948be.getZ(), arg2_m549722b58a3948be);
   }

   public static void dropItemStack(
      Level arg0_m917e2662134b97ca,
      double arg1_m917e2662134b97ca,
      double arg2_m917e2662134b97ca,
      double arg3_m917e2662134b97ca,
      ItemStack arg4_m917e2662134b97ca
   ) {
      double local8_1_m917e2662134b97ca = EntityType.ITEM.getWidth();
      double local10_2_m917e2662134b97ca = 1.0 - local8_1_m917e2662134b97ca;
      double local12_3_m917e2662134b97ca = local8_1_m917e2662134b97ca / 2.0;
      double local14_4_m917e2662134b97ca = Math.floor(arg1_m917e2662134b97ca)
         + arg0_m917e2662134b97ca.random.nextDouble() * local10_2_m917e2662134b97ca
         + local12_3_m917e2662134b97ca;
      double local16_5_m917e2662134b97ca = Math.floor(arg2_m917e2662134b97ca) + arg0_m917e2662134b97ca.random.nextDouble() * local10_2_m917e2662134b97ca;
      double local18_6_m917e2662134b97ca = Math.floor(arg3_m917e2662134b97ca)
         + arg0_m917e2662134b97ca.random.nextDouble() * local10_2_m917e2662134b97ca
         + local12_3_m917e2662134b97ca;

      while (!arg4_m917e2662134b97ca.isEmpty()) {
         ItemEntity local20_7_m917e2662134b97ca = new ItemEntity(
            arg0_m917e2662134b97ca,
            local14_4_m917e2662134b97ca,
            local16_5_m917e2662134b97ca,
            local18_6_m917e2662134b97ca,
            arg4_m917e2662134b97ca.split(arg0_m917e2662134b97ca.random.nextInt(21) + 10)
         );
         float local21_8_m917e2662134b97ca = 0.05F;
         local20_7_m917e2662134b97ca.setDeltaMovement(
            arg0_m917e2662134b97ca.random.triangle(0.0, 0.11485000171139836),
            arg0_m917e2662134b97ca.random.triangle(0.2, 0.11485000171139836),
            arg0_m917e2662134b97ca.random.triangle(0.0, 0.11485000171139836)
         );
         arg0_m917e2662134b97ca.addFreshEntity(local20_7_m917e2662134b97ca);
      }
   }
}
