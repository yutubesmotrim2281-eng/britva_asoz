package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

public class RedStoneOreBlock extends Block {
   public static final MapCodec<RedStoneOreBlock> CODEC = simpleCodec(RedStoneOreBlock::new);
   public static final BooleanProperty LIT = RedstoneTorchBlock.LIT;

   private static void interact(BlockState arg0_mb62dc068924f8518, Level arg1_mb62dc068924f8518, BlockPos arg2_mb62dc068924f8518) {
      spawnParticles(arg1_mb62dc068924f8518, arg2_mb62dc068924f8518);
      if (!arg0_mb62dc068924f8518.getValue(LIT)) {
         arg1_mb62dc068924f8518.setBlock(arg2_mb62dc068924f8518, arg0_mb62dc068924f8518.setValue(LIT, true), 3);
      }
   }

   private static void spawnParticles(Level arg0_m26ad4a4c1e04ab55, BlockPos arg1_m26ad4a4c1e04ab55) {
      double local2_1_m26ad4a4c1e04ab55 = 0.5625;
      RandomSource local4_2_m26ad4a4c1e04ab55 = arg0_m26ad4a4c1e04ab55.random;

      for (Direction local8_4_m26ad4a4c1e04ab55 : Direction.values()) {
         BlockPos local9_5_m26ad4a4c1e04ab55 = arg1_m26ad4a4c1e04ab55.relative(local8_4_m26ad4a4c1e04ab55);
         if (!arg0_m26ad4a4c1e04ab55.getBlockState(local9_5_m26ad4a4c1e04ab55).isSolidRender()) {
            Direction.Axis local10_6_m26ad4a4c1e04ab55 = local8_4_m26ad4a4c1e04ab55.getAxis();
            double local11_9_m26ad4a4c1e04ab55 = local10_6_m26ad4a4c1e04ab55 == Direction.Axis.X
               ? 0.5 + 0.5625 * local8_4_m26ad4a4c1e04ab55.getStepX()
               : local4_2_m26ad4a4c1e04ab55.nextFloat();
            double local13_12_m26ad4a4c1e04ab55 = local10_6_m26ad4a4c1e04ab55 == Direction.Axis.Y
               ? 0.5 + 0.5625 * local8_4_m26ad4a4c1e04ab55.getStepY()
               : local4_2_m26ad4a4c1e04ab55.nextFloat();
            double local15_15_m26ad4a4c1e04ab55 = local10_6_m26ad4a4c1e04ab55 == Direction.Axis.Z
               ? 0.5 + 0.5625 * local8_4_m26ad4a4c1e04ab55.getStepZ()
               : local4_2_m26ad4a4c1e04ab55.nextFloat();
            arg0_m26ad4a4c1e04ab55.addParticle(
               DustParticleOptions.REDSTONE,
               arg1_m26ad4a4c1e04ab55.getX() + local11_9_m26ad4a4c1e04ab55,
               arg1_m26ad4a4c1e04ab55.getY() + local13_12_m26ad4a4c1e04ab55,
               arg1_m26ad4a4c1e04ab55.getZ() + local15_15_m26ad4a4c1e04ab55,
               0.0,
               0.0,
               0.0
            );
         }
      }
   }

   @Override
   public void stepOn(Level arg0_mf4a4db5c56166751, BlockPos arg1_mf4a4db5c56166751, BlockState arg2_mf4a4db5c56166751, Entity arg3_mf4a4db5c56166751) {
      if (!arg3_mf4a4db5c56166751.isSteppingCarefully()) {
         interact(arg2_mf4a4db5c56166751, arg0_mf4a4db5c56166751, arg1_mf4a4db5c56166751);
      }

      super.stepOn(arg0_mf4a4db5c56166751, arg1_mf4a4db5c56166751, arg2_mf4a4db5c56166751, arg3_mf4a4db5c56166751);
   }

   @Override
   public void animateTick(
      BlockState arg0_m1bb4f04879d43df5, Level arg1_m1bb4f04879d43df5, BlockPos arg2_m1bb4f04879d43df5, RandomSource arg3_m1bb4f04879d43df5
   ) {
      if (arg0_m1bb4f04879d43df5.getValue(LIT)) {
         spawnParticles(arg1_m1bb4f04879d43df5, arg2_m1bb4f04879d43df5);
      }
   }

   @Override
   protected InteractionResult useItemOn(
      ItemStack arg0_m66cbcd9a2b62e81a,
      BlockState arg1_m66cbcd9a2b62e81a,
      Level arg2_m66cbcd9a2b62e81a,
      BlockPos arg3_m66cbcd9a2b62e81a,
      Player arg4_m66cbcd9a2b62e81a,
      InteractionHand arg5_m66cbcd9a2b62e81a,
      BlockHitResult arg6_m66cbcd9a2b62e81a
   ) {
      if (arg2_m66cbcd9a2b62e81a.isClientSide) {
         spawnParticles(arg2_m66cbcd9a2b62e81a, arg3_m66cbcd9a2b62e81a);
      } else {
         interact(arg1_m66cbcd9a2b62e81a, arg2_m66cbcd9a2b62e81a, arg3_m66cbcd9a2b62e81a);
      }

      return (InteractionResult)(
         arg0_m66cbcd9a2b62e81a.getItem() instanceof BlockItem
               && new BlockPlaceContext(arg4_m66cbcd9a2b62e81a, arg5_m66cbcd9a2b62e81a, arg0_m66cbcd9a2b62e81a, arg6_m66cbcd9a2b62e81a).canPlace()
            ? InteractionResult.PASS
            : InteractionResult.SUCCESS
      );
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_me584e7fd85789157) {
      arg0_me584e7fd85789157.add(LIT);
   }

   @Override
   protected void attack(BlockState arg0_m724ac53b3960e20e, Level arg1_m724ac53b3960e20e, BlockPos arg2_m724ac53b3960e20e, Player arg3_m724ac53b3960e20e) {
      interact(arg0_m724ac53b3960e20e, arg1_m724ac53b3960e20e, arg2_m724ac53b3960e20e);
      super.attack(arg0_m724ac53b3960e20e, arg1_m724ac53b3960e20e, arg2_m724ac53b3960e20e, arg3_m724ac53b3960e20e);
   }

   @Override
   protected void spawnAfterBreak(
      BlockState arg0_mc4c1dd0ea3f034b2,
      ServerLevel arg1_mc4c1dd0ea3f034b2,
      BlockPos arg2_mc4c1dd0ea3f034b2,
      ItemStack arg3_mc4c1dd0ea3f034b2,
      boolean arg4_mc4c1dd0ea3f034b2
   ) {
      super.spawnAfterBreak(arg0_mc4c1dd0ea3f034b2, arg1_mc4c1dd0ea3f034b2, arg2_mc4c1dd0ea3f034b2, arg3_mc4c1dd0ea3f034b2, arg4_mc4c1dd0ea3f034b2);
      if (arg4_mc4c1dd0ea3f034b2) {
         this.tryDropExperience(arg1_mc4c1dd0ea3f034b2, arg2_mc4c1dd0ea3f034b2, arg3_mc4c1dd0ea3f034b2, UniformInt.of(1, 5));
      }
   }

   @Override
   protected boolean isRandomlyTicking(BlockState arg0_mcb498ae2153de80e) {
      return arg0_mcb498ae2153de80e.getValue(LIT);
   }

   @Override
   protected void randomTick(
      BlockState arg0_md130a018e0173c3e, ServerLevel arg1_md130a018e0173c3e, BlockPos arg2_md130a018e0173c3e, RandomSource arg3_md130a018e0173c3e
   ) {
      if (arg0_md130a018e0173c3e.getValue(LIT)) {
         arg1_md130a018e0173c3e.setBlock(arg2_md130a018e0173c3e, arg0_md130a018e0173c3e.setValue(LIT, false), 3);
      }
   }

   @Override
   public MapCodec<RedStoneOreBlock> codec() {
      return CODEC;
   }

   public RedStoneOreBlock(BlockBehaviour.Properties arg0_mf8ca208c65eb6dce) {
      super(arg0_mf8ca208c65eb6dce);
      this.registerDefaultState(this.defaultBlockState().setValue(LIT, false));
   }
}
