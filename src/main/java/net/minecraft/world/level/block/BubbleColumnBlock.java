package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BubbleColumnBlock extends Block implements BucketPickup {
   public static final MapCodec<BubbleColumnBlock> CODEC = simpleCodec(BubbleColumnBlock::new);
   public static final BooleanProperty DRAG_DOWN = BlockStateProperties.DRAG;
   private static final int CHECK_PERIOD = 5;

   private static boolean canExistIn(BlockState arg0_mf84480ccdfd1ad8b) {
      return arg0_mf84480ccdfd1ad8b.is(Blocks.BUBBLE_COLUMN)
         || arg0_mf84480ccdfd1ad8b.is(Blocks.WATER)
            && arg0_mf84480ccdfd1ad8b.getFluidState().getAmount() >= 8
            && arg0_mf84480ccdfd1ad8b.getFluidState().isSource();
   }

   private static BlockState getColumnState(BlockState arg0_mfceb4114d7c1d5a6) {
      if (arg0_mfceb4114d7c1d5a6.is(Blocks.BUBBLE_COLUMN)) {
         return arg0_mfceb4114d7c1d5a6;
      } else if (arg0_mfceb4114d7c1d5a6.is(Blocks.SOUL_SAND)) {
         return Blocks.BUBBLE_COLUMN.defaultBlockState().setValue(DRAG_DOWN, false);
      } else {
         return arg0_mfceb4114d7c1d5a6.is(Blocks.MAGMA_BLOCK)
            ? Blocks.BUBBLE_COLUMN.defaultBlockState().setValue(DRAG_DOWN, true)
            : Blocks.WATER.defaultBlockState();
      }
   }

   @Override
   protected RenderShape getRenderShape(BlockState arg0_mdd9199b039f51685) {
      return RenderShape.INVISIBLE;
   }

   @Override
   protected FluidState getFluidState(BlockState arg0_m1086c02054064c09) {
      return Fluids.WATER.getSource(false);
   }

   @Override
   protected void entityInside(BlockState arg0_me2a7796059bbf1c4, Level arg1_me2a7796059bbf1c4, BlockPos arg2_me2a7796059bbf1c4, Entity arg3_me2a7796059bbf1c4) {
      BlockState local5_1_me2a7796059bbf1c4 = arg1_me2a7796059bbf1c4.getBlockState(arg2_me2a7796059bbf1c4.above());
      if (local5_1_me2a7796059bbf1c4.isAir()) {
         arg3_me2a7796059bbf1c4.onAboveBubbleCol(arg0_me2a7796059bbf1c4.getValue(DRAG_DOWN));
         if (!arg1_me2a7796059bbf1c4.isClientSide) {
            ServerLevel local6_2_me2a7796059bbf1c4 = (ServerLevel)arg1_me2a7796059bbf1c4;

            for (int local7_3_me2a7796059bbf1c4 = 0; local7_3_me2a7796059bbf1c4 < 2; local7_3_me2a7796059bbf1c4++) {
               local6_2_me2a7796059bbf1c4.sendParticles(
                  ParticleTypes.SPLASH,
                  arg2_me2a7796059bbf1c4.getX() + arg1_me2a7796059bbf1c4.random.nextDouble(),
                  arg2_me2a7796059bbf1c4.getY() + 1,
                  arg2_me2a7796059bbf1c4.getZ() + arg1_me2a7796059bbf1c4.random.nextDouble(),
                  1,
                  0.0,
                  0.0,
                  0.0,
                  1.0
               );
               local6_2_me2a7796059bbf1c4.sendParticles(
                  ParticleTypes.BUBBLE,
                  arg2_me2a7796059bbf1c4.getX() + arg1_me2a7796059bbf1c4.random.nextDouble(),
                  arg2_me2a7796059bbf1c4.getY() + 1,
                  arg2_me2a7796059bbf1c4.getZ() + arg1_me2a7796059bbf1c4.random.nextDouble(),
                  1,
                  0.0,
                  0.01,
                  0.0,
                  0.2
               );
            }
         }
      } else {
         arg3_me2a7796059bbf1c4.onInsideBubbleColumn(arg0_me2a7796059bbf1c4.getValue(DRAG_DOWN));
      }
   }

   @Override
   public MapCodec<BubbleColumnBlock> codec() {
      return CODEC;
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m8a7d9c886fb80b62) {
      arg0_m8a7d9c886fb80b62.add(DRAG_DOWN);
   }

   @Override
   protected boolean canSurvive(BlockState arg0_m7118ba9ff415fcfd, LevelReader arg1_m7118ba9ff415fcfd, BlockPos arg2_m7118ba9ff415fcfd) {
      BlockState local4_1_m7118ba9ff415fcfd = arg1_m7118ba9ff415fcfd.getBlockState(arg2_m7118ba9ff415fcfd.below());
      return local4_1_m7118ba9ff415fcfd.is(Blocks.BUBBLE_COLUMN)
         || local4_1_m7118ba9ff415fcfd.is(Blocks.MAGMA_BLOCK)
         || local4_1_m7118ba9ff415fcfd.is(Blocks.SOUL_SAND);
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_m58b89a06e26b37dd,
      LevelReader arg1_m58b89a06e26b37dd,
      ScheduledTickAccess arg2_m58b89a06e26b37dd,
      BlockPos arg3_m58b89a06e26b37dd,
      Direction arg4_m58b89a06e26b37dd,
      BlockPos arg5_m58b89a06e26b37dd,
      BlockState arg6_m58b89a06e26b37dd,
      RandomSource arg7_m58b89a06e26b37dd
   ) {
      arg2_m58b89a06e26b37dd.scheduleTick(arg3_m58b89a06e26b37dd, Fluids.WATER, Fluids.WATER.getTickDelay(arg1_m58b89a06e26b37dd));
      if (!arg0_m58b89a06e26b37dd.canSurvive(arg1_m58b89a06e26b37dd, arg3_m58b89a06e26b37dd)
         || arg4_m58b89a06e26b37dd == Direction.DOWN
         || arg4_m58b89a06e26b37dd == Direction.UP && !arg6_m58b89a06e26b37dd.is(Blocks.BUBBLE_COLUMN) && canExistIn(arg6_m58b89a06e26b37dd)) {
         arg2_m58b89a06e26b37dd.scheduleTick(arg3_m58b89a06e26b37dd, this, 5);
      }

      return super.updateShape(
         arg0_m58b89a06e26b37dd,
         arg1_m58b89a06e26b37dd,
         arg2_m58b89a06e26b37dd,
         arg3_m58b89a06e26b37dd,
         arg4_m58b89a06e26b37dd,
         arg5_m58b89a06e26b37dd,
         arg6_m58b89a06e26b37dd,
         arg7_m58b89a06e26b37dd
      );
   }

   @Override
   public Optional<SoundEvent> getPickupSound() {
      return Fluids.WATER.getPickupSound();
   }

   public static void updateColumn(LevelAccessor arg0_m8754a2c91cd58f31, BlockPos arg1_m8754a2c91cd58f31, BlockState arg2_m8754a2c91cd58f31) {
      updateColumn(arg0_m8754a2c91cd58f31, arg1_m8754a2c91cd58f31, arg0_m8754a2c91cd58f31.getBlockState(arg1_m8754a2c91cd58f31), arg2_m8754a2c91cd58f31);
   }

   public BubbleColumnBlock(BlockBehaviour.Properties arg0_mc5a10ee31b6f768b) {
      super(arg0_mc5a10ee31b6f768b);
      this.registerDefaultState(this.stateDefinition.any().setValue(DRAG_DOWN, true));
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m87dd2e392a3a3509, BlockGetter arg1_m87dd2e392a3a3509, BlockPos arg2_m87dd2e392a3a3509, CollisionContext arg3_m87dd2e392a3a3509
   ) {
      return Shapes.empty();
   }

   @Override
   public void animateTick(
      BlockState arg0_m920971d5ff3534cf, Level arg1_m920971d5ff3534cf, BlockPos arg2_m920971d5ff3534cf, RandomSource arg3_m920971d5ff3534cf
   ) {
      double local5_1_m920971d5ff3534cf = arg2_m920971d5ff3534cf.getX();
      double local7_2_m920971d5ff3534cf = arg2_m920971d5ff3534cf.getY();
      double local9_3_m920971d5ff3534cf = arg2_m920971d5ff3534cf.getZ();
      if (arg0_m920971d5ff3534cf.getValue(DRAG_DOWN)) {
         arg1_m920971d5ff3534cf.addAlwaysVisibleParticle(
            ParticleTypes.CURRENT_DOWN, local5_1_m920971d5ff3534cf + 0.5, local7_2_m920971d5ff3534cf + 0.8, local9_3_m920971d5ff3534cf, 0.0, 0.0, 0.0
         );
         if (arg3_m920971d5ff3534cf.nextInt(200) == 0) {
            arg1_m920971d5ff3534cf.playLocalSound(
               local5_1_m920971d5ff3534cf,
               local7_2_m920971d5ff3534cf,
               local9_3_m920971d5ff3534cf,
               SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_AMBIENT,
               SoundSource.BLOCKS,
               0.2F + arg3_m920971d5ff3534cf.nextFloat() * 0.2F,
               0.9F + arg3_m920971d5ff3534cf.nextFloat() * 0.15F,
               false
            );
         }
      } else {
         arg1_m920971d5ff3534cf.addAlwaysVisibleParticle(
            ParticleTypes.BUBBLE_COLUMN_UP, local5_1_m920971d5ff3534cf + 0.5, local7_2_m920971d5ff3534cf, local9_3_m920971d5ff3534cf + 0.5, 0.0, 0.04, 0.0
         );
         arg1_m920971d5ff3534cf.addAlwaysVisibleParticle(
            ParticleTypes.BUBBLE_COLUMN_UP,
            local5_1_m920971d5ff3534cf + arg3_m920971d5ff3534cf.nextFloat(),
            local7_2_m920971d5ff3534cf + arg3_m920971d5ff3534cf.nextFloat(),
            local9_3_m920971d5ff3534cf + arg3_m920971d5ff3534cf.nextFloat(),
            0.0,
            0.04,
            0.0
         );
         if (arg3_m920971d5ff3534cf.nextInt(200) == 0) {
            arg1_m920971d5ff3534cf.playLocalSound(
               local5_1_m920971d5ff3534cf,
               local7_2_m920971d5ff3534cf,
               local9_3_m920971d5ff3534cf,
               SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT,
               SoundSource.BLOCKS,
               0.2F + arg3_m920971d5ff3534cf.nextFloat() * 0.2F,
               0.9F + arg3_m920971d5ff3534cf.nextFloat() * 0.15F,
               false
            );
         }
      }
   }

   public static void updateColumn(
      LevelAccessor arg0_m0ff94b61b1e3d2d8, BlockPos arg1_m0ff94b61b1e3d2d8, BlockState arg2_m0ff94b61b1e3d2d8, BlockState arg3_m0ff94b61b1e3d2d8
   ) {
      if (canExistIn(arg2_m0ff94b61b1e3d2d8)) {
         BlockState local4_1_m0ff94b61b1e3d2d8 = getColumnState(arg3_m0ff94b61b1e3d2d8);
         arg0_m0ff94b61b1e3d2d8.setBlock(arg1_m0ff94b61b1e3d2d8, local4_1_m0ff94b61b1e3d2d8, 2);
         BlockPos.MutableBlockPos local5_2_m0ff94b61b1e3d2d8 = arg1_m0ff94b61b1e3d2d8.mutable().move(Direction.UP);

         while (canExistIn(arg0_m0ff94b61b1e3d2d8.getBlockState(local5_2_m0ff94b61b1e3d2d8))) {
            if (!arg0_m0ff94b61b1e3d2d8.setBlock(local5_2_m0ff94b61b1e3d2d8, local4_1_m0ff94b61b1e3d2d8, 2)) {
               return;
            }

            local5_2_m0ff94b61b1e3d2d8.move(Direction.UP);
         }
      }
   }

   @Override
   protected void tick(
      BlockState arg0_mc61216c533881d9c, ServerLevel arg1_mc61216c533881d9c, BlockPos arg2_mc61216c533881d9c, RandomSource arg3_mc61216c533881d9c
   ) {
      updateColumn(arg1_mc61216c533881d9c, arg2_mc61216c533881d9c, arg0_mc61216c533881d9c, arg1_mc61216c533881d9c.getBlockState(arg2_mc61216c533881d9c.below()));
   }

   @Override
   public ItemStack pickupBlock(
      @Nullable Player arg0_m264365ae7d8da199, LevelAccessor arg1_m264365ae7d8da199, BlockPos arg2_m264365ae7d8da199, BlockState arg3_m264365ae7d8da199
   ) {
      arg1_m264365ae7d8da199.setBlock(arg2_m264365ae7d8da199, Blocks.AIR.defaultBlockState(), 11);
      return new ItemStack(Items.WATER_BUCKET);
   }
}
