package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import java.util.function.BiConsumer;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class LeverBlock extends FaceAttachedHorizontalDirectionalBlock {
   public static final MapCodec<LeverBlock> CODEC = simpleCodec(LeverBlock::new);
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
   protected static final int DEPTH = 6;
   protected static final int WIDTH = 6;
   protected static final int HEIGHT = 8;
   protected static final VoxelShape NORTH_AABB = Block.box(5.0, 4.0, 10.0, 11.0, 12.0, 16.0);
   protected static final VoxelShape SOUTH_AABB = Block.box(5.0, 4.0, 0.0, 11.0, 12.0, 6.0);
   protected static final VoxelShape WEST_AABB = Block.box(10.0, 4.0, 5.0, 16.0, 12.0, 11.0);
   protected static final VoxelShape EAST_AABB = Block.box(0.0, 4.0, 5.0, 6.0, 12.0, 11.0);
   protected static final VoxelShape UP_AABB_Z = Block.box(5.0, 0.0, 4.0, 11.0, 6.0, 12.0);
   protected static final VoxelShape UP_AABB_X = Block.box(4.0, 0.0, 5.0, 12.0, 6.0, 11.0);
   protected static final VoxelShape DOWN_AABB_Z = Block.box(5.0, 10.0, 4.0, 11.0, 16.0, 12.0);
   protected static final VoxelShape DOWN_AABB_X = Block.box(4.0, 10.0, 5.0, 12.0, 16.0, 11.0);

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m5f590cf08620f89d) {
      arg0_m5f590cf08620f89d.add(FACE, FACING, POWERED);
   }

   @Override
   protected int getDirectSignal(
      BlockState arg0_mb5a5def59b3fc615, BlockGetter arg1_mb5a5def59b3fc615, BlockPos arg2_mb5a5def59b3fc615, Direction arg3_mb5a5def59b3fc615
   ) {
      return arg0_mb5a5def59b3fc615.getValue(POWERED) && getConnectedDirection(arg0_mb5a5def59b3fc615) == arg3_mb5a5def59b3fc615 ? 15 : 0;
   }

   public void pull(BlockState arg0_m96a00a7e0b09a1fb, Level arg1_m96a00a7e0b09a1fb, BlockPos arg2_m96a00a7e0b09a1fb, @Nullable Player arg3_m96a00a7e0b09a1fb) {
      arg0_m96a00a7e0b09a1fb = arg0_m96a00a7e0b09a1fb.cycle(POWERED);
      arg1_m96a00a7e0b09a1fb.setBlock(arg2_m96a00a7e0b09a1fb, arg0_m96a00a7e0b09a1fb, 3);
      this.updateNeighbours(arg0_m96a00a7e0b09a1fb, arg1_m96a00a7e0b09a1fb, arg2_m96a00a7e0b09a1fb);
      playSound(arg3_m96a00a7e0b09a1fb, arg1_m96a00a7e0b09a1fb, arg2_m96a00a7e0b09a1fb, arg0_m96a00a7e0b09a1fb);
      arg1_m96a00a7e0b09a1fb.gameEvent(
         arg3_m96a00a7e0b09a1fb, arg0_m96a00a7e0b09a1fb.getValue(POWERED) ? GameEvent.BLOCK_ACTIVATE : GameEvent.BLOCK_DEACTIVATE, arg2_m96a00a7e0b09a1fb
      );
   }

   private void updateNeighbours(BlockState arg0_m1e91e41fe6c06350, Level arg1_m1e91e41fe6c06350, BlockPos arg2_m1e91e41fe6c06350) {
      Direction local4_1_m1e91e41fe6c06350 = getConnectedDirection(arg0_m1e91e41fe6c06350).getOpposite();
      Orientation local5_4_m1e91e41fe6c06350 = ExperimentalRedstoneUtils.initialOrientation(
         arg1_m1e91e41fe6c06350,
         local4_1_m1e91e41fe6c06350,
         local4_1_m1e91e41fe6c06350.getAxis().isHorizontal() ? Direction.UP : arg0_m1e91e41fe6c06350.getValue(FACING)
      );
      arg1_m1e91e41fe6c06350.updateNeighborsAt(arg2_m1e91e41fe6c06350, this, local5_4_m1e91e41fe6c06350);
      arg1_m1e91e41fe6c06350.updateNeighborsAt(arg2_m1e91e41fe6c06350.relative(local4_1_m1e91e41fe6c06350), this, local5_4_m1e91e41fe6c06350);
   }

   @Override
   protected boolean isSignalSource(BlockState arg0_m183cda6cd238ecbc) {
      return true;
   }

   @Override
   protected int getSignal(
      BlockState arg0_m5fa4f42ccc3bcd14, BlockGetter arg1_m5fa4f42ccc3bcd14, BlockPos arg2_m5fa4f42ccc3bcd14, Direction arg3_m5fa4f42ccc3bcd14
   ) {
      return arg0_m5fa4f42ccc3bcd14.getValue(POWERED) ? 15 : 0;
   }

   @Override
   protected void onRemove(
      BlockState arg0_m2b08b4bfa5f75636,
      Level arg1_m2b08b4bfa5f75636,
      BlockPos arg2_m2b08b4bfa5f75636,
      BlockState arg3_m2b08b4bfa5f75636,
      boolean arg4_m2b08b4bfa5f75636
   ) {
      if (!arg4_m2b08b4bfa5f75636 && !arg0_m2b08b4bfa5f75636.is(arg3_m2b08b4bfa5f75636.getBlock())) {
         if (arg0_m2b08b4bfa5f75636.getValue(POWERED)) {
            this.updateNeighbours(arg0_m2b08b4bfa5f75636, arg1_m2b08b4bfa5f75636, arg2_m2b08b4bfa5f75636);
         }

         super.onRemove(arg0_m2b08b4bfa5f75636, arg1_m2b08b4bfa5f75636, arg2_m2b08b4bfa5f75636, arg3_m2b08b4bfa5f75636, arg4_m2b08b4bfa5f75636);
      }
   }

   protected static void playSound(
      @Nullable Player arg0_m86b54ab506b53460, LevelAccessor arg1_m86b54ab506b53460, BlockPos arg2_m86b54ab506b53460, BlockState arg3_m86b54ab506b53460
   ) {
      float local4_3_m86b54ab506b53460 = arg3_m86b54ab506b53460.getValue(POWERED) ? 0.6F : 0.5F;
      arg1_m86b54ab506b53460.playSound(
         arg0_m86b54ab506b53460, arg2_m86b54ab506b53460, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.3F, local4_3_m86b54ab506b53460
      );
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_m25cb010087d87b31,
      Level arg1_m25cb010087d87b31,
      BlockPos arg2_m25cb010087d87b31,
      Player arg3_m25cb010087d87b31,
      BlockHitResult arg4_m25cb010087d87b31
   ) {
      if (arg1_m25cb010087d87b31.isClientSide) {
         BlockState local6_1_m25cb010087d87b31 = arg0_m25cb010087d87b31.cycle(POWERED);
         if (local6_1_m25cb010087d87b31.getValue(POWERED)) {
            makeParticle(local6_1_m25cb010087d87b31, arg1_m25cb010087d87b31, arg2_m25cb010087d87b31, 1.0F);
         }
      } else {
         this.pull(arg0_m25cb010087d87b31, arg1_m25cb010087d87b31, arg2_m25cb010087d87b31, null);
      }

      return InteractionResult.SUCCESS;
   }

   @Override
   protected void onExplosionHit(
      BlockState arg0_m46095fc9c83518f6,
      ServerLevel arg1_m46095fc9c83518f6,
      BlockPos arg2_m46095fc9c83518f6,
      Explosion arg3_m46095fc9c83518f6,
      BiConsumer<ItemStack, BlockPos> arg4_m46095fc9c83518f6
   ) {
      if (arg3_m46095fc9c83518f6.canTriggerBlocks()) {
         this.pull(arg0_m46095fc9c83518f6, arg1_m46095fc9c83518f6, arg2_m46095fc9c83518f6, null);
      }

      super.onExplosionHit(arg0_m46095fc9c83518f6, arg1_m46095fc9c83518f6, arg2_m46095fc9c83518f6, arg3_m46095fc9c83518f6, arg4_m46095fc9c83518f6);
   }

   private static void makeParticle(
      BlockState arg0_mfb03e9ebc64ef01b, LevelAccessor arg1_mfb03e9ebc64ef01b, BlockPos arg2_mfb03e9ebc64ef01b, float arg3_mfb03e9ebc64ef01b
   ) {
      Direction local4_1_mfb03e9ebc64ef01b = arg0_mfb03e9ebc64ef01b.getValue(FACING).getOpposite();
      Direction local5_2_mfb03e9ebc64ef01b = getConnectedDirection(arg0_mfb03e9ebc64ef01b).getOpposite();
      double local6_3_mfb03e9ebc64ef01b = arg2_mfb03e9ebc64ef01b.getX()
         + 0.5
         + 0.1 * local4_1_mfb03e9ebc64ef01b.getStepX()
         + 0.2 * local5_2_mfb03e9ebc64ef01b.getStepX();
      double local8_4_mfb03e9ebc64ef01b = arg2_mfb03e9ebc64ef01b.getY()
         + 0.5
         + 0.1 * local4_1_mfb03e9ebc64ef01b.getStepY()
         + 0.2 * local5_2_mfb03e9ebc64ef01b.getStepY();
      double local10_5_mfb03e9ebc64ef01b = arg2_mfb03e9ebc64ef01b.getZ()
         + 0.5
         + 0.1 * local4_1_mfb03e9ebc64ef01b.getStepZ()
         + 0.2 * local5_2_mfb03e9ebc64ef01b.getStepZ();
      arg1_mfb03e9ebc64ef01b.addParticle(
         new DustParticleOptions(16711680, arg3_mfb03e9ebc64ef01b),
         local6_3_mfb03e9ebc64ef01b,
         local8_4_mfb03e9ebc64ef01b,
         local10_5_mfb03e9ebc64ef01b,
         0.0,
         0.0,
         0.0
      );
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_mb833aa548def92d5, BlockGetter arg1_mb833aa548def92d5, BlockPos arg2_mb833aa548def92d5, CollisionContext arg3_mb833aa548def92d5
   ) {
      switch ((AttachFace)arg0_mb833aa548def92d5.getValue(FACE)) {
         case FLOOR:
            switch (arg0_mb833aa548def92d5.getValue(FACING).getAxis()) {
               case X:
                  return UP_AABB_X;
               case Z:
               default:
                  return UP_AABB_Z;
            }
         case WALL:
            switch ((Direction)arg0_mb833aa548def92d5.getValue(FACING)) {
               case EAST:
                  return EAST_AABB;
               case WEST:
                  return WEST_AABB;
               case SOUTH:
                  return SOUTH_AABB;
               case NORTH:
               default:
                  return NORTH_AABB;
            }
         case CEILING:
         default:
            switch (arg0_mb833aa548def92d5.getValue(FACING).getAxis()) {
               case X:
                  return DOWN_AABB_X;
               case Z:
               default:
                  return DOWN_AABB_Z;
            }
      }
   }

   protected LeverBlock(BlockBehaviour.Properties arg0_m0f3e794cd3f51213) {
      super(arg0_m0f3e794cd3f51213);
      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(POWERED, false).setValue(FACE, AttachFace.WALL));
   }

   @Override
   public void animateTick(
      BlockState arg0_me09f5725379554f0, Level arg1_me09f5725379554f0, BlockPos arg2_me09f5725379554f0, RandomSource arg3_me09f5725379554f0
   ) {
      if (arg0_me09f5725379554f0.getValue(POWERED) && arg3_me09f5725379554f0.nextFloat() < 0.25F) {
         makeParticle(arg0_me09f5725379554f0, arg1_me09f5725379554f0, arg2_me09f5725379554f0, 0.5F);
      }
   }

   @Override
   public MapCodec<LeverBlock> codec() {
      return CODEC;
   }
}
