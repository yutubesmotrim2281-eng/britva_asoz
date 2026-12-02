package net.minecraft.world.level.levelgen.feature;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class EndPodiumFeature extends Feature<NoneFeatureConfiguration> {
   public static final int PODIUM_RADIUS = 4;
   public static final int PODIUM_PILLAR_HEIGHT = 4;
   public static final int RIM_RADIUS = 1;
   public static final float CORNER_ROUNDING = 0.5F;
   private static final BlockPos END_PODIUM_LOCATION = BlockPos.ZERO;
   private final boolean active;

   public static BlockPos getLocation(BlockPos arg0_m6147d4bb6afaaa17) {
      return END_PODIUM_LOCATION.offset(arg0_m6147d4bb6afaaa17);
   }

   @Override
   public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> arg0_m2359e1c27307d02a) {
      BlockPos local2_1_m2359e1c27307d02a = arg0_m2359e1c27307d02a.origin();
      WorldGenLevel local3_2_m2359e1c27307d02a = arg0_m2359e1c27307d02a.level();

      for (BlockPos local5_4_m2359e1c27307d02a : BlockPos.betweenClosed(
         new BlockPos(local2_1_m2359e1c27307d02a.getX() - 4, local2_1_m2359e1c27307d02a.getY() - 1, local2_1_m2359e1c27307d02a.getZ() - 4),
         new BlockPos(local2_1_m2359e1c27307d02a.getX() + 4, local2_1_m2359e1c27307d02a.getY() + 32, local2_1_m2359e1c27307d02a.getZ() + 4)
      )) {
         boolean local6_5_m2359e1c27307d02a = local5_4_m2359e1c27307d02a.closerThan(local2_1_m2359e1c27307d02a, 2.5);
         if (local6_5_m2359e1c27307d02a || local5_4_m2359e1c27307d02a.closerThan(local2_1_m2359e1c27307d02a, 3.5)) {
            if (local5_4_m2359e1c27307d02a.getY() < local2_1_m2359e1c27307d02a.getY()) {
               if (local6_5_m2359e1c27307d02a) {
                  this.setBlock(local3_2_m2359e1c27307d02a, local5_4_m2359e1c27307d02a, Blocks.BEDROCK.defaultBlockState());
               } else if (local5_4_m2359e1c27307d02a.getY() < local2_1_m2359e1c27307d02a.getY()) {
                  this.setBlock(local3_2_m2359e1c27307d02a, local5_4_m2359e1c27307d02a, Blocks.END_STONE.defaultBlockState());
               }
            } else if (local5_4_m2359e1c27307d02a.getY() > local2_1_m2359e1c27307d02a.getY()) {
               this.setBlock(local3_2_m2359e1c27307d02a, local5_4_m2359e1c27307d02a, Blocks.AIR.defaultBlockState());
            } else if (!local6_5_m2359e1c27307d02a) {
               this.setBlock(local3_2_m2359e1c27307d02a, local5_4_m2359e1c27307d02a, Blocks.BEDROCK.defaultBlockState());
            } else if (this.active) {
               this.setBlock(local3_2_m2359e1c27307d02a, new BlockPos(local5_4_m2359e1c27307d02a), Blocks.END_PORTAL.defaultBlockState());
            } else {
               this.setBlock(local3_2_m2359e1c27307d02a, new BlockPos(local5_4_m2359e1c27307d02a), Blocks.AIR.defaultBlockState());
            }
         }
      }

      for (int local4_14_m2359e1c27307d02a = 0; local4_14_m2359e1c27307d02a < 4; local4_14_m2359e1c27307d02a++) {
         this.setBlock(local3_2_m2359e1c27307d02a, local2_1_m2359e1c27307d02a.above(local4_14_m2359e1c27307d02a), Blocks.BEDROCK.defaultBlockState());
      }

      BlockPos local4_16_m2359e1c27307d02a = local2_1_m2359e1c27307d02a.above(2);

      for (Direction local6_18_m2359e1c27307d02a : Direction.Plane.HORIZONTAL) {
         this.setBlock(
            local3_2_m2359e1c27307d02a,
            local4_16_m2359e1c27307d02a.relative(local6_18_m2359e1c27307d02a),
            Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, local6_18_m2359e1c27307d02a)
         );
      }

      return true;
   }

   public EndPodiumFeature(boolean arg0_m3587646b69bc1747) {
      super(NoneFeatureConfiguration.CODEC);
      this.active = arg0_m3587646b69bc1747;
   }
}
