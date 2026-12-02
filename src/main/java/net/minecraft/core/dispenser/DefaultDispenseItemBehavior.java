package net.minecraft.core.dispenser;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;

public class DefaultDispenseItemBehavior implements DispenseItemBehavior {
   private static final int DEFAULT_ACCURACY = 6;

   public static void spawnItem(
      Level arg0_m6eea66dced8d3f23,
      ItemStack arg1_m6eea66dced8d3f23,
      int arg2_m6eea66dced8d3f23,
      Direction arg3_m6eea66dced8d3f23,
      Position arg4_m6eea66dced8d3f23
   ) {
      double local5_1_m6eea66dced8d3f23 = arg4_m6eea66dced8d3f23.x();
      double local7_2_m6eea66dced8d3f23 = arg4_m6eea66dced8d3f23.y();
      double local9_3_m6eea66dced8d3f23 = arg4_m6eea66dced8d3f23.z();
      if (arg3_m6eea66dced8d3f23.getAxis() == Direction.Axis.Y) {
         local7_2_m6eea66dced8d3f23 -= 0.125;
      } else {
         local7_2_m6eea66dced8d3f23 -= 0.15625;
      }

      ItemEntity local11_6_m6eea66dced8d3f23 = new ItemEntity(
         arg0_m6eea66dced8d3f23, local5_1_m6eea66dced8d3f23, local7_2_m6eea66dced8d3f23, local9_3_m6eea66dced8d3f23, arg1_m6eea66dced8d3f23
      );
      double local12_7_m6eea66dced8d3f23 = arg0_m6eea66dced8d3f23.random.nextDouble() * 0.1 + 0.2;
      local11_6_m6eea66dced8d3f23.setDeltaMovement(
         arg0_m6eea66dced8d3f23.random.triangle(arg3_m6eea66dced8d3f23.getStepX() * local12_7_m6eea66dced8d3f23, 0.0172275 * arg2_m6eea66dced8d3f23),
         arg0_m6eea66dced8d3f23.random.triangle(0.2, 0.0172275 * arg2_m6eea66dced8d3f23),
         arg0_m6eea66dced8d3f23.random.triangle(arg3_m6eea66dced8d3f23.getStepZ() * local12_7_m6eea66dced8d3f23, 0.0172275 * arg2_m6eea66dced8d3f23)
      );
      arg0_m6eea66dced8d3f23.addFreshEntity(local11_6_m6eea66dced8d3f23);
   }

   private static void playDefaultSound(BlockSource arg0_m2594731addd3340d) {
      arg0_m2594731addd3340d.level().levelEvent(1000, arg0_m2594731addd3340d.pos(), 0);
   }

   private void addToInventoryOrDispense(BlockSource arg0_mdb1dc4b1e97cddd0, ItemStack arg1_mdb1dc4b1e97cddd0) {
      ItemStack local3_1_mdb1dc4b1e97cddd0 = arg0_mdb1dc4b1e97cddd0.blockEntity().insertItem(arg1_mdb1dc4b1e97cddd0);
      if (!local3_1_mdb1dc4b1e97cddd0.isEmpty()) {
         Direction local4_2_mdb1dc4b1e97cddd0 = arg0_mdb1dc4b1e97cddd0.state().getValue(DispenserBlock.FACING);
         spawnItem(
            arg0_mdb1dc4b1e97cddd0.level(),
            local3_1_mdb1dc4b1e97cddd0,
            6,
            local4_2_mdb1dc4b1e97cddd0,
            DispenserBlock.getDispensePosition(arg0_mdb1dc4b1e97cddd0)
         );
         playDefaultSound(arg0_mdb1dc4b1e97cddd0);
         playDefaultAnimation(arg0_mdb1dc4b1e97cddd0, local4_2_mdb1dc4b1e97cddd0);
      }
   }

   protected ItemStack consumeWithRemainder(BlockSource arg0_mbd55c6cad696ed76, ItemStack arg1_mbd55c6cad696ed76, ItemStack arg2_mbd55c6cad696ed76) {
      arg1_mbd55c6cad696ed76.shrink(1);
      if (arg1_mbd55c6cad696ed76.isEmpty()) {
         return arg2_mbd55c6cad696ed76;
      }

      this.addToInventoryOrDispense(arg0_mbd55c6cad696ed76, arg2_mbd55c6cad696ed76);
      return arg1_mbd55c6cad696ed76;
   }

   protected void playAnimation(BlockSource arg0_m9d6f0774a542b1b7, Direction arg1_m9d6f0774a542b1b7) {
      playDefaultAnimation(arg0_m9d6f0774a542b1b7, arg1_m9d6f0774a542b1b7);
   }

   protected void playSound(BlockSource arg0_m2f0ab55b2bde134c) {
      playDefaultSound(arg0_m2f0ab55b2bde134c);
   }

   private static void playDefaultAnimation(BlockSource arg0_m04d51f94b01ad8cf, Direction arg1_m04d51f94b01ad8cf) {
      arg0_m04d51f94b01ad8cf.level().levelEvent(2000, arg0_m04d51f94b01ad8cf.pos(), arg1_m04d51f94b01ad8cf.get3DDataValue());
   }

   @Override
   public final ItemStack dispense(BlockSource arg0_mb54445dffa38a75f, ItemStack arg1_mb54445dffa38a75f) {
      ItemStack local3_1_mb54445dffa38a75f = this.execute(arg0_mb54445dffa38a75f, arg1_mb54445dffa38a75f);
      this.playSound(arg0_mb54445dffa38a75f);
      this.playAnimation(arg0_mb54445dffa38a75f, arg0_mb54445dffa38a75f.state().getValue(DispenserBlock.FACING));
      return local3_1_mb54445dffa38a75f;
   }

   protected ItemStack execute(BlockSource arg0_m55d77e14be86cb47, ItemStack arg1_m55d77e14be86cb47) {
      Direction local3_1_m55d77e14be86cb47 = arg0_m55d77e14be86cb47.state().getValue(DispenserBlock.FACING);
      Position local4_2_m55d77e14be86cb47 = DispenserBlock.getDispensePosition(arg0_m55d77e14be86cb47);
      ItemStack local5_3_m55d77e14be86cb47 = arg1_m55d77e14be86cb47.split(1);
      spawnItem(arg0_m55d77e14be86cb47.level(), local5_3_m55d77e14be86cb47, 6, local3_1_m55d77e14be86cb47, local4_2_m55d77e14be86cb47);
      return arg1_m55d77e14be86cb47;
   }
}
