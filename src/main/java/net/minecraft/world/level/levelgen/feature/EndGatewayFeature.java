package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity;
import net.minecraft.world.level.levelgen.feature.configurations.EndGatewayConfiguration;

public class EndGatewayFeature extends Feature<EndGatewayConfiguration> {
   @Override
   public boolean place(FeaturePlaceContext<EndGatewayConfiguration> arg0_m8b6a795a62f55566) {
      BlockPos local2_1_m8b6a795a62f55566 = arg0_m8b6a795a62f55566.origin();
      WorldGenLevel local3_2_m8b6a795a62f55566 = arg0_m8b6a795a62f55566.level();
      EndGatewayConfiguration local4_3_m8b6a795a62f55566 = arg0_m8b6a795a62f55566.config();

      for (BlockPos local6_5_m8b6a795a62f55566 : BlockPos.betweenClosed(
         local2_1_m8b6a795a62f55566.offset(-1, -2, -1), local2_1_m8b6a795a62f55566.offset(1, 2, 1)
      )) {
         boolean local7_8_m8b6a795a62f55566 = local6_5_m8b6a795a62f55566.getX() == local2_1_m8b6a795a62f55566.getX();
         boolean local8_11_m8b6a795a62f55566 = local6_5_m8b6a795a62f55566.getY() == local2_1_m8b6a795a62f55566.getY();
         boolean local9_14_m8b6a795a62f55566 = local6_5_m8b6a795a62f55566.getZ() == local2_1_m8b6a795a62f55566.getZ();
         boolean local10_17_m8b6a795a62f55566 = Math.abs(local6_5_m8b6a795a62f55566.getY() - local2_1_m8b6a795a62f55566.getY()) == 2;
         if (local7_8_m8b6a795a62f55566 && local8_11_m8b6a795a62f55566 && local9_14_m8b6a795a62f55566) {
            BlockPos local11_18_m8b6a795a62f55566 = local6_5_m8b6a795a62f55566.immutable();
            this.setBlock(local3_2_m8b6a795a62f55566, local11_18_m8b6a795a62f55566, Blocks.END_GATEWAY.defaultBlockState());
            local4_3_m8b6a795a62f55566.getExit().ifPresent(arg3_mc8cf5cdb0d42c68b -> {
               if (local3_2_m8b6a795a62f55566.getBlockEntity(local11_18_m8b6a795a62f55566) instanceof TheEndGatewayBlockEntity local4_2_mc8cf5cdb0d42c68b) {
                  local4_2_mc8cf5cdb0d42c68b.setExitPosition(arg3_mc8cf5cdb0d42c68b, local4_3_m8b6a795a62f55566.isExitExact());
               }
            });
         } else if (local8_11_m8b6a795a62f55566) {
            this.setBlock(local3_2_m8b6a795a62f55566, local6_5_m8b6a795a62f55566, Blocks.AIR.defaultBlockState());
         } else if (local10_17_m8b6a795a62f55566 && local7_8_m8b6a795a62f55566 && local9_14_m8b6a795a62f55566) {
            this.setBlock(local3_2_m8b6a795a62f55566, local6_5_m8b6a795a62f55566, Blocks.BEDROCK.defaultBlockState());
         } else if ((local7_8_m8b6a795a62f55566 || local9_14_m8b6a795a62f55566) && !local10_17_m8b6a795a62f55566) {
            this.setBlock(local3_2_m8b6a795a62f55566, local6_5_m8b6a795a62f55566, Blocks.BEDROCK.defaultBlockState());
         } else {
            this.setBlock(local3_2_m8b6a795a62f55566, local6_5_m8b6a795a62f55566, Blocks.AIR.defaultBlockState());
         }
      }

      return true;
   }

   public EndGatewayFeature(Codec<EndGatewayConfiguration> arg0_m251760665df17c1a) {
      super(arg0_m251760665df17c1a);
   }
}
