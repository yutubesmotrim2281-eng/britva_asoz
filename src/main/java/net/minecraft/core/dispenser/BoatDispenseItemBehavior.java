package net.minecraft.core.dispenser;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.AbstractBoat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.Vec3;

public class BoatDispenseItemBehavior extends DefaultDispenseItemBehavior {
   private final DefaultDispenseItemBehavior defaultDispenseItemBehavior = new DefaultDispenseItemBehavior();
   private final EntityType<? extends AbstractBoat> type;

   public BoatDispenseItemBehavior(EntityType<? extends AbstractBoat> arg0_me58ed946a5a6f55d) {
      this.type = arg0_me58ed946a5a6f55d;
   }

   @Override
   protected void playSound(BlockSource arg0_m16b26ac7506390cf) {
      arg0_m16b26ac7506390cf.level().levelEvent(1000, arg0_m16b26ac7506390cf.pos(), 0);
   }

   @Override
   public ItemStack execute(BlockSource arg0_m807eb8b523b101c5, ItemStack arg1_m807eb8b523b101c5) {
      Direction local3_1_m807eb8b523b101c5 = arg0_m807eb8b523b101c5.state().getValue(DispenserBlock.FACING);
      ServerLevel local4_2_m807eb8b523b101c5 = arg0_m807eb8b523b101c5.level();
      Vec3 local5_3_m807eb8b523b101c5 = arg0_m807eb8b523b101c5.center();
      double local6_4_m807eb8b523b101c5 = 0.5625 + this.type.getWidth() / 2.0;
      double local8_5_m807eb8b523b101c5 = local5_3_m807eb8b523b101c5.x() + local3_1_m807eb8b523b101c5.getStepX() * local6_4_m807eb8b523b101c5;
      double local10_6_m807eb8b523b101c5 = local5_3_m807eb8b523b101c5.y() + local3_1_m807eb8b523b101c5.getStepY() * 1.125F;
      double local12_7_m807eb8b523b101c5 = local5_3_m807eb8b523b101c5.z() + local3_1_m807eb8b523b101c5.getStepZ() * local6_4_m807eb8b523b101c5;
      BlockPos local14_8_m807eb8b523b101c5 = arg0_m807eb8b523b101c5.pos().relative(local3_1_m807eb8b523b101c5);
      double local15_9_m807eb8b523b101c5;
      if (local4_2_m807eb8b523b101c5.getFluidState(local14_8_m807eb8b523b101c5).is(FluidTags.WATER)) {
         local15_9_m807eb8b523b101c5 = 1.0;
      } else {
         if (!local4_2_m807eb8b523b101c5.getBlockState(local14_8_m807eb8b523b101c5).isAir()
            || !local4_2_m807eb8b523b101c5.getFluidState(local14_8_m807eb8b523b101c5.below()).is(FluidTags.WATER)) {
            return this.defaultDispenseItemBehavior.dispense(arg0_m807eb8b523b101c5, arg1_m807eb8b523b101c5);
         }

         local15_9_m807eb8b523b101c5 = 0.0;
      }

      AbstractBoat local17_14_m807eb8b523b101c5 = this.type.create(local4_2_m807eb8b523b101c5, EntitySpawnReason.DISPENSER);
      if (local17_14_m807eb8b523b101c5 != null) {
         local17_14_m807eb8b523b101c5.setInitialPos(
            local8_5_m807eb8b523b101c5, local10_6_m807eb8b523b101c5 + local15_9_m807eb8b523b101c5, local12_7_m807eb8b523b101c5
         );
         EntityType.<AbstractBoat>createDefaultStackConfig(local4_2_m807eb8b523b101c5, arg1_m807eb8b523b101c5, null).accept(local17_14_m807eb8b523b101c5);
         local17_14_m807eb8b523b101c5.setYRot(local3_1_m807eb8b523b101c5.toYRot());
         local4_2_m807eb8b523b101c5.addFreshEntity(local17_14_m807eb8b523b101c5);
         arg1_m807eb8b523b101c5.shrink(1);
      }

      return arg1_m807eb8b523b101c5;
   }
}
