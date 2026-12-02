package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.redstone.Orientation;

public class SpongeBlock extends Block {
   public static final MapCodec<SpongeBlock> CODEC = simpleCodec(SpongeBlock::new);
   public static final int MAX_DEPTH = 6;
   public static final int MAX_COUNT = 64;
   private static final Direction[] ALL_DIRECTIONS = Direction.values();

   @Override
   protected void neighborChanged(
      BlockState arg0_mdeb9a5857483ee4e,
      Level arg1_mdeb9a5857483ee4e,
      BlockPos arg2_mdeb9a5857483ee4e,
      Block arg3_mdeb9a5857483ee4e,
      @Nullable Orientation arg4_mdeb9a5857483ee4e,
      boolean arg5_mdeb9a5857483ee4e
   ) {
      this.tryAbsorbWater(arg1_mdeb9a5857483ee4e, arg2_mdeb9a5857483ee4e);
      super.neighborChanged(
         arg0_mdeb9a5857483ee4e, arg1_mdeb9a5857483ee4e, arg2_mdeb9a5857483ee4e, arg3_mdeb9a5857483ee4e, arg4_mdeb9a5857483ee4e, arg5_mdeb9a5857483ee4e
      );
   }

   protected SpongeBlock(BlockBehaviour.Properties arg0_m6dc95bcbde245fc4) {
      super(arg0_m6dc95bcbde245fc4);
   }

   @Override
   protected void onPlace(
      BlockState arg0_me9fd859c5b25e78a,
      Level arg1_me9fd859c5b25e78a,
      BlockPos arg2_me9fd859c5b25e78a,
      BlockState arg3_me9fd859c5b25e78a,
      boolean arg4_me9fd859c5b25e78a
   ) {
      if (!arg3_me9fd859c5b25e78a.is(arg0_me9fd859c5b25e78a.getBlock())) {
         this.tryAbsorbWater(arg1_me9fd859c5b25e78a, arg2_me9fd859c5b25e78a);
      }
   }

   private boolean removeWaterBreadthFirstSearch(Level arg0_mad0af0fa5fddd718, BlockPos arg1_mad0af0fa5fddd718) {
      return BlockPos.breadthFirstTraversal(
            arg1_mad0af0fa5fddd718,
            6,
            65,
            (arg0_m9e47be198b4dea8f, arg1_m9e47be198b4dea8f) -> {
               for (Direction local5_2_m9e47be198b4dea8f : ALL_DIRECTIONS) {
                  arg1_m9e47be198b4dea8f.accept(arg0_m9e47be198b4dea8f.relative(local5_2_m9e47be198b4dea8f));
               }
            },
            arg2_m4a9f0882865c1004 -> {
               if (arg2_m4a9f0882865c1004.equals(arg1_mad0af0fa5fddd718)) {
                  return BlockPos.TraversalNodeStatus.ACCEPT;
               } else {
                  BlockState local3_2_m4a9f0882865c1004 = arg0_mad0af0fa5fddd718.getBlockState(arg2_m4a9f0882865c1004);
                  FluidState local4_3_m4a9f0882865c1004 = arg0_mad0af0fa5fddd718.getFluidState(arg2_m4a9f0882865c1004);
                  if (!local4_3_m4a9f0882865c1004.is(FluidTags.WATER)) {
                     return BlockPos.TraversalNodeStatus.SKIP;
                  } else if (local3_2_m4a9f0882865c1004.getBlock() instanceof BucketPickup local5_6_m4a9f0882865c1004
                     && !local5_6_m4a9f0882865c1004.pickupBlock(null, arg0_mad0af0fa5fddd718, arg2_m4a9f0882865c1004, local3_2_m4a9f0882865c1004).isEmpty()) {
                     return BlockPos.TraversalNodeStatus.ACCEPT;
                  } else {
                     if (local3_2_m4a9f0882865c1004.getBlock() instanceof LiquidBlock) {
                        arg0_mad0af0fa5fddd718.setBlock(arg2_m4a9f0882865c1004, Blocks.AIR.defaultBlockState(), 3);
                     } else {
                        if (!local3_2_m4a9f0882865c1004.is(Blocks.KELP)
                           && !local3_2_m4a9f0882865c1004.is(Blocks.KELP_PLANT)
                           && !local3_2_m4a9f0882865c1004.is(Blocks.SEAGRASS)
                           && !local3_2_m4a9f0882865c1004.is(Blocks.TALL_SEAGRASS)) {
                           return BlockPos.TraversalNodeStatus.SKIP;
                        }

                        BlockEntity local5_12_m4a9f0882865c1004 = local3_2_m4a9f0882865c1004.hasBlockEntity()
                           ? arg0_mad0af0fa5fddd718.getBlockEntity(arg2_m4a9f0882865c1004)
                           : null;
                        dropResources(local3_2_m4a9f0882865c1004, arg0_mad0af0fa5fddd718, arg2_m4a9f0882865c1004, local5_12_m4a9f0882865c1004);
                        arg0_mad0af0fa5fddd718.setBlock(arg2_m4a9f0882865c1004, Blocks.AIR.defaultBlockState(), 3);
                     }

                     return BlockPos.TraversalNodeStatus.ACCEPT;
                  }
               }
            }
         )
         > 1;
   }

   protected void tryAbsorbWater(Level arg0_m67642c3bd5fa8c7b, BlockPos arg1_m67642c3bd5fa8c7b) {
      if (this.removeWaterBreadthFirstSearch(arg0_m67642c3bd5fa8c7b, arg1_m67642c3bd5fa8c7b)) {
         arg0_m67642c3bd5fa8c7b.setBlock(arg1_m67642c3bd5fa8c7b, Blocks.WET_SPONGE.defaultBlockState(), 2);
         arg0_m67642c3bd5fa8c7b.playSound((Player)null, arg1_m67642c3bd5fa8c7b, SoundEvents.SPONGE_ABSORB, SoundSource.BLOCKS, 1.0F, 1.0F);
      }
   }

   @Override
   public MapCodec<SpongeBlock> codec() {
      return CODEC;
   }
}
