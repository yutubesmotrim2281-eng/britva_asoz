package net.minecraft.world.level.levelgen.feature.treedecorators;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public class AttachedToLeavesDecorator extends TreeDecorator {
   public static final MapCodec<AttachedToLeavesDecorator> CODEC = RecordCodecBuilder.mapCodec(
      arg0_mcf7aaaa6990aaac9 -> arg0_mcf7aaaa6990aaac9.group(
            Codec.floatRange(0.0F, 1.0F).fieldOf("probability").forGetter(arg0_m51b5478264ed2f66 -> arg0_m51b5478264ed2f66.probability),
            Codec.intRange(0, 16).fieldOf("exclusion_radius_xz").forGetter(arg0_mfef99b47eb10a2e6 -> arg0_mfef99b47eb10a2e6.exclusionRadiusXZ),
            Codec.intRange(0, 16).fieldOf("exclusion_radius_y").forGetter(arg0_m0f151373f452f0dd -> arg0_m0f151373f452f0dd.exclusionRadiusY),
            BlockStateProvider.CODEC.fieldOf("block_provider").forGetter(arg0_mf2cb97ff3da62b20 -> arg0_mf2cb97ff3da62b20.blockProvider),
            Codec.intRange(1, 16).fieldOf("required_empty_blocks").forGetter(arg0_mc4e0a01006268d09 -> arg0_mc4e0a01006268d09.requiredEmptyBlocks),
            ExtraCodecs.nonEmptyList(Direction.CODEC.listOf()).fieldOf("directions").forGetter(arg0_ma7dca6cd6ba57b5c -> arg0_ma7dca6cd6ba57b5c.directions)
         )
         .apply(arg0_mcf7aaaa6990aaac9, AttachedToLeavesDecorator::new)
   );
   protected final float probability;
   protected final int exclusionRadiusXZ;
   protected final int exclusionRadiusY;
   protected final BlockStateProvider blockProvider;
   protected final int requiredEmptyBlocks;
   protected final List<Direction> directions;

   @Override
   public void place(TreeDecorator.Context arg0_mdac4adb80c8e47b2) {
      Set<BlockPos> local2_1_mdac4adb80c8e47b2 = new HashSet<>();
      RandomSource local3_2_mdac4adb80c8e47b2 = arg0_mdac4adb80c8e47b2.random();

      for (BlockPos local5_4_mdac4adb80c8e47b2 : Util.shuffledCopy(arg0_mdac4adb80c8e47b2.leaves(), local3_2_mdac4adb80c8e47b2)) {
         Direction local6_5_mdac4adb80c8e47b2 = Util.getRandom(this.directions, local3_2_mdac4adb80c8e47b2);
         BlockPos local7_6_mdac4adb80c8e47b2 = local5_4_mdac4adb80c8e47b2.relative(local6_5_mdac4adb80c8e47b2);
         if (!local2_1_mdac4adb80c8e47b2.contains(local7_6_mdac4adb80c8e47b2)
            && local3_2_mdac4adb80c8e47b2.nextFloat() < this.probability
            && this.hasRequiredEmptyBlocks(arg0_mdac4adb80c8e47b2, local5_4_mdac4adb80c8e47b2, local6_5_mdac4adb80c8e47b2)) {
            BlockPos local8_7_mdac4adb80c8e47b2 = local7_6_mdac4adb80c8e47b2.offset(-this.exclusionRadiusXZ, -this.exclusionRadiusY, -this.exclusionRadiusXZ);
            BlockPos local9_8_mdac4adb80c8e47b2 = local7_6_mdac4adb80c8e47b2.offset(this.exclusionRadiusXZ, this.exclusionRadiusY, this.exclusionRadiusXZ);

            for (BlockPos local11_10_mdac4adb80c8e47b2 : BlockPos.betweenClosed(local8_7_mdac4adb80c8e47b2, local9_8_mdac4adb80c8e47b2)) {
               local2_1_mdac4adb80c8e47b2.add(local11_10_mdac4adb80c8e47b2.immutable());
            }

            arg0_mdac4adb80c8e47b2.setBlock(local7_6_mdac4adb80c8e47b2, this.blockProvider.getState(local3_2_mdac4adb80c8e47b2, local7_6_mdac4adb80c8e47b2));
         }
      }
   }

   @Override
   protected TreeDecoratorType<?> type() {
      return TreeDecoratorType.ATTACHED_TO_LEAVES;
   }

   public AttachedToLeavesDecorator(
      float arg0_md49efb7c7ec12bce,
      int arg1_md49efb7c7ec12bce,
      int arg2_md49efb7c7ec12bce,
      BlockStateProvider arg3_md49efb7c7ec12bce,
      int arg4_md49efb7c7ec12bce,
      List<Direction> arg5_md49efb7c7ec12bce
   ) {
      this.probability = arg0_md49efb7c7ec12bce;
      this.exclusionRadiusXZ = arg1_md49efb7c7ec12bce;
      this.exclusionRadiusY = arg2_md49efb7c7ec12bce;
      this.blockProvider = arg3_md49efb7c7ec12bce;
      this.requiredEmptyBlocks = arg4_md49efb7c7ec12bce;
      this.directions = arg5_md49efb7c7ec12bce;
   }

   private boolean hasRequiredEmptyBlocks(TreeDecorator.Context arg0_mb7c972986389b3ac, BlockPos arg1_mb7c972986389b3ac, Direction arg2_mb7c972986389b3ac) {
      for (int local4_1_mb7c972986389b3ac = 1; local4_1_mb7c972986389b3ac <= this.requiredEmptyBlocks; local4_1_mb7c972986389b3ac++) {
         BlockPos local5_2_mb7c972986389b3ac = arg1_mb7c972986389b3ac.relative(arg2_mb7c972986389b3ac, local4_1_mb7c972986389b3ac);
         if (!arg0_mb7c972986389b3ac.isAir(local5_2_mb7c972986389b3ac)) {
            return false;
         }
      }

      return true;
   }
}
