package net.minecraft.core.dispenser;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.Vec3;

public class MinecartDispenseItemBehavior extends DefaultDispenseItemBehavior {
   private final DefaultDispenseItemBehavior defaultDispenseItemBehavior = new DefaultDispenseItemBehavior();
   private final EntityType<? extends AbstractMinecart> entityType;

   @Override
   public ItemStack execute(BlockSource arg0_mb91cad85ea6470ea, ItemStack arg1_mb91cad85ea6470ea) {
      Direction local3_1_mb91cad85ea6470ea = arg0_mb91cad85ea6470ea.state().getValue(DispenserBlock.FACING);
      ServerLevel local4_2_mb91cad85ea6470ea = arg0_mb91cad85ea6470ea.level();
      Vec3 local5_3_mb91cad85ea6470ea = arg0_mb91cad85ea6470ea.center();
      double local6_4_mb91cad85ea6470ea = local5_3_mb91cad85ea6470ea.x() + local3_1_mb91cad85ea6470ea.getStepX() * 1.125;
      double local8_5_mb91cad85ea6470ea = Math.floor(local5_3_mb91cad85ea6470ea.y()) + local3_1_mb91cad85ea6470ea.getStepY();
      double local10_6_mb91cad85ea6470ea = local5_3_mb91cad85ea6470ea.z() + local3_1_mb91cad85ea6470ea.getStepZ() * 1.125;
      BlockPos local12_7_mb91cad85ea6470ea = arg0_mb91cad85ea6470ea.pos().relative(local3_1_mb91cad85ea6470ea);
      BlockState local13_8_mb91cad85ea6470ea = local4_2_mb91cad85ea6470ea.getBlockState(local12_7_mb91cad85ea6470ea);
      double local14_9_mb91cad85ea6470ea;
      if (local13_8_mb91cad85ea6470ea.is(BlockTags.RAILS)) {
         if (getRailShape(local13_8_mb91cad85ea6470ea).isSlope()) {
            local14_9_mb91cad85ea6470ea = 0.6;
         } else {
            local14_9_mb91cad85ea6470ea = 0.1;
         }
      } else {
         if (!local13_8_mb91cad85ea6470ea.isAir()) {
            return this.defaultDispenseItemBehavior.dispense(arg0_mb91cad85ea6470ea, arg1_mb91cad85ea6470ea);
         }

         BlockState local16_14_mb91cad85ea6470ea = local4_2_mb91cad85ea6470ea.getBlockState(local12_7_mb91cad85ea6470ea.below());
         if (!local16_14_mb91cad85ea6470ea.is(BlockTags.RAILS)) {
            return this.defaultDispenseItemBehavior.dispense(arg0_mb91cad85ea6470ea, arg1_mb91cad85ea6470ea);
         }

         if (local3_1_mb91cad85ea6470ea != Direction.DOWN && getRailShape(local16_14_mb91cad85ea6470ea).isSlope()) {
            local14_9_mb91cad85ea6470ea = -0.4;
         } else {
            local14_9_mb91cad85ea6470ea = -0.9;
         }
      }

      Vec3 local16_19_mb91cad85ea6470ea = new Vec3(
         local6_4_mb91cad85ea6470ea, local8_5_mb91cad85ea6470ea + local14_9_mb91cad85ea6470ea, local10_6_mb91cad85ea6470ea
      );
      AbstractMinecart local17_20_mb91cad85ea6470ea = AbstractMinecart.createMinecart(
         local4_2_mb91cad85ea6470ea,
         local16_19_mb91cad85ea6470ea.x,
         local16_19_mb91cad85ea6470ea.y,
         local16_19_mb91cad85ea6470ea.z,
         this.entityType,
         EntitySpawnReason.DISPENSER,
         arg1_mb91cad85ea6470ea,
         null
      );
      if (local17_20_mb91cad85ea6470ea != null) {
         local4_2_mb91cad85ea6470ea.addFreshEntity(local17_20_mb91cad85ea6470ea);
         arg1_mb91cad85ea6470ea.shrink(1);
      }

      return arg1_mb91cad85ea6470ea;
   }

   @Override
   protected void playSound(BlockSource arg0_m3617b5549b853be4) {
      arg0_m3617b5549b853be4.level().levelEvent(1000, arg0_m3617b5549b853be4.pos(), 0);
   }

   public MinecartDispenseItemBehavior(EntityType<? extends AbstractMinecart> arg0_m310c8f26cde40bcf) {
      this.entityType = arg0_m310c8f26cde40bcf;
   }

   private static RailShape getRailShape(BlockState arg0_mf0d4d544d76ed42d) {
      return arg0_mf0d4d544d76ed42d.getBlock() instanceof BaseRailBlock local1_1_mf0d4d544d76ed42d
         ? arg0_mf0d4d544d76ed42d.getValue(local1_1_mf0d4d544d76ed42d.getShapeProperty())
         : RailShape.NORTH_SOUTH;
   }
}
