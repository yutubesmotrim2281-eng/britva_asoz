package net.minecraft.world.level.levelgen.feature.treedecorators;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public class LeaveVineDecorator extends TreeDecorator {
   public static final MapCodec<LeaveVineDecorator> CODEC = Codec.floatRange(0.0F, 1.0F)
      .fieldOf("probability")
      .xmap(LeaveVineDecorator::new, arg0_m94774975b0639aef -> arg0_m94774975b0639aef.probability);
   private final float probability;

   @Override
   public void place(TreeDecorator.Context arg0_m38d46074c2b07f51) {
      RandomSource local2_1_m38d46074c2b07f51 = arg0_m38d46074c2b07f51.random();
      arg0_m38d46074c2b07f51.leaves().forEach(arg2_m9e1973c72265ed9b -> {
         if (local2_1_m38d46074c2b07f51.nextFloat() < this.probability) {
            BlockPos local4_1_m9e1973c72265ed9b = arg2_m9e1973c72265ed9b.west();
            if (arg0_m38d46074c2b07f51.isAir(local4_1_m9e1973c72265ed9b)) {
               addHangingVine(local4_1_m9e1973c72265ed9b, VineBlock.EAST, arg0_m38d46074c2b07f51);
            }
         }

         if (local2_1_m38d46074c2b07f51.nextFloat() < this.probability) {
            BlockPos local4_3_m9e1973c72265ed9b = arg2_m9e1973c72265ed9b.east();
            if (arg0_m38d46074c2b07f51.isAir(local4_3_m9e1973c72265ed9b)) {
               addHangingVine(local4_3_m9e1973c72265ed9b, VineBlock.WEST, arg0_m38d46074c2b07f51);
            }
         }

         if (local2_1_m38d46074c2b07f51.nextFloat() < this.probability) {
            BlockPos local4_5_m9e1973c72265ed9b = arg2_m9e1973c72265ed9b.north();
            if (arg0_m38d46074c2b07f51.isAir(local4_5_m9e1973c72265ed9b)) {
               addHangingVine(local4_5_m9e1973c72265ed9b, VineBlock.SOUTH, arg0_m38d46074c2b07f51);
            }
         }

         if (local2_1_m38d46074c2b07f51.nextFloat() < this.probability) {
            BlockPos local4_7_m9e1973c72265ed9b = arg2_m9e1973c72265ed9b.south();
            if (arg0_m38d46074c2b07f51.isAir(local4_7_m9e1973c72265ed9b)) {
               addHangingVine(local4_7_m9e1973c72265ed9b, VineBlock.NORTH, arg0_m38d46074c2b07f51);
            }
         }
      });
   }

   public LeaveVineDecorator(float arg0_mf41f4f50120c838e) {
      this.probability = arg0_mf41f4f50120c838e;
   }

   private static void addHangingVine(BlockPos arg0_m231c68137f19622b, BooleanProperty arg1_m231c68137f19622b, TreeDecorator.Context arg2_m231c68137f19622b) {
      arg2_m231c68137f19622b.placeVine(arg0_m231c68137f19622b, arg1_m231c68137f19622b);
      int local3_1_m231c68137f19622b = 4;

      for (BlockPos local4_2_m231c68137f19622b = arg0_m231c68137f19622b.below();
         arg2_m231c68137f19622b.isAir(local4_2_m231c68137f19622b) && local3_1_m231c68137f19622b > 0;
         local3_1_m231c68137f19622b--
      ) {
         arg2_m231c68137f19622b.placeVine(local4_2_m231c68137f19622b, arg1_m231c68137f19622b);
         local4_2_m231c68137f19622b = local4_2_m231c68137f19622b.below();
      }
   }

   @Override
   protected TreeDecoratorType<?> type() {
      return TreeDecoratorType.LEAVE_VINE;
   }
}
