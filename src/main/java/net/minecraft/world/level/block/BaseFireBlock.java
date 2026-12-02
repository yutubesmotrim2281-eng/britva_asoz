package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.PortalShape;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class BaseFireBlock extends Block {
   private static final int SECONDS_ON_FIRE = 8;
   private static final int MIN_FIRE_TICKS_TO_ADD = 1;
   private static final int MAX_FIRE_TICKS_TO_ADD = 3;
   private final float fireDamage;
   protected static final float AABB_OFFSET = 1.0F;
   protected static final VoxelShape DOWN_AABB = Block.box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0);

   protected abstract boolean canBurn(BlockState var1);

   public static BlockState getState(BlockGetter arg0_m7cfb022b652da1af, BlockPos arg1_m7cfb022b652da1af) {
      BlockPos local2_1_m7cfb022b652da1af = arg1_m7cfb022b652da1af.below();
      BlockState local3_2_m7cfb022b652da1af = arg0_m7cfb022b652da1af.getBlockState(local2_1_m7cfb022b652da1af);
      return SoulFireBlock.canSurviveOnBlock(local3_2_m7cfb022b652da1af)
         ? Blocks.SOUL_FIRE.defaultBlockState()
         : ((FireBlock)Blocks.FIRE).getStateForPlacement(arg0_m7cfb022b652da1af, arg1_m7cfb022b652da1af);
   }

   public BaseFireBlock(BlockBehaviour.Properties arg0_m6c1bd087ca2f2dec, float arg1_m6c1bd087ca2f2dec) {
      super(arg0_m6c1bd087ca2f2dec);
      this.fireDamage = arg1_m6c1bd087ca2f2dec;
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m846b09539120a562) {
      return getState(arg0_m846b09539120a562.getLevel(), arg0_m846b09539120a562.getClickedPos());
   }

   public static boolean canBePlacedAt(Level arg0_m68474ee6b6b12a0b, BlockPos arg1_m68474ee6b6b12a0b, Direction arg2_m68474ee6b6b12a0b) {
      BlockState local3_1_m68474ee6b6b12a0b = arg0_m68474ee6b6b12a0b.getBlockState(arg1_m68474ee6b6b12a0b);
      return !local3_1_m68474ee6b6b12a0b.isAir()
         ? false
         : getState(arg0_m68474ee6b6b12a0b, arg1_m68474ee6b6b12a0b).canSurvive(arg0_m68474ee6b6b12a0b, arg1_m68474ee6b6b12a0b)
            || isPortal(arg0_m68474ee6b6b12a0b, arg1_m68474ee6b6b12a0b, arg2_m68474ee6b6b12a0b);
   }

   @Override
   protected void onPlace(
      BlockState arg0_m135b80ac8476646a,
      Level arg1_m135b80ac8476646a,
      BlockPos arg2_m135b80ac8476646a,
      BlockState arg3_m135b80ac8476646a,
      boolean arg4_m135b80ac8476646a
   ) {
      if (!arg3_m135b80ac8476646a.is(arg0_m135b80ac8476646a.getBlock())) {
         if (inPortalDimension(arg1_m135b80ac8476646a)) {
            Optional<PortalShape> local6_1_m135b80ac8476646a = PortalShape.findEmptyPortalShape(
               arg1_m135b80ac8476646a, arg2_m135b80ac8476646a, Direction.Axis.X
            );
            if (local6_1_m135b80ac8476646a.isPresent()) {
               local6_1_m135b80ac8476646a.get().createPortalBlocks(arg1_m135b80ac8476646a);
               return;
            }
         }

         if (!arg0_m135b80ac8476646a.canSurvive(arg1_m135b80ac8476646a, arg2_m135b80ac8476646a)) {
            arg1_m135b80ac8476646a.removeBlock(arg2_m135b80ac8476646a, false);
         }
      }
   }

   private static boolean inPortalDimension(Level arg0_mf2929492fb29c731) {
      return arg0_mf2929492fb29c731.dimension() == Level.OVERWORLD || arg0_mf2929492fb29c731.dimension() == Level.NETHER;
   }

   @Override
   public void animateTick(
      BlockState arg0_m7ab69981c5407d59, Level arg1_m7ab69981c5407d59, BlockPos arg2_m7ab69981c5407d59, RandomSource arg3_m7ab69981c5407d59
   ) {
      if (arg3_m7ab69981c5407d59.nextInt(24) == 0) {
         arg1_m7ab69981c5407d59.playLocalSound(
            arg2_m7ab69981c5407d59.getX() + 0.5,
            arg2_m7ab69981c5407d59.getY() + 0.5,
            arg2_m7ab69981c5407d59.getZ() + 0.5,
            SoundEvents.FIRE_AMBIENT,
            SoundSource.BLOCKS,
            1.0F + arg3_m7ab69981c5407d59.nextFloat(),
            arg3_m7ab69981c5407d59.nextFloat() * 0.7F + 0.3F,
            false
         );
      }

      BlockPos local5_2_m7ab69981c5407d59 = arg2_m7ab69981c5407d59.below();
      BlockState local6_3_m7ab69981c5407d59 = arg1_m7ab69981c5407d59.getBlockState(local5_2_m7ab69981c5407d59);
      if (!this.canBurn(local6_3_m7ab69981c5407d59)
         && !local6_3_m7ab69981c5407d59.isFaceSturdy(arg1_m7ab69981c5407d59, local5_2_m7ab69981c5407d59, Direction.UP)) {
         if (this.canBurn(arg1_m7ab69981c5407d59.getBlockState(arg2_m7ab69981c5407d59.west()))) {
            for (int local7_4_m7ab69981c5407d59 = 0; local7_4_m7ab69981c5407d59 < 2; local7_4_m7ab69981c5407d59++) {
               double local8_5_m7ab69981c5407d59 = arg2_m7ab69981c5407d59.getX() + arg3_m7ab69981c5407d59.nextDouble() * 0.1F;
               double local10_6_m7ab69981c5407d59 = arg2_m7ab69981c5407d59.getY() + arg3_m7ab69981c5407d59.nextDouble();
               double local12_7_m7ab69981c5407d59 = arg2_m7ab69981c5407d59.getZ() + arg3_m7ab69981c5407d59.nextDouble();
               arg1_m7ab69981c5407d59.addParticle(
                  ParticleTypes.LARGE_SMOKE, local8_5_m7ab69981c5407d59, local10_6_m7ab69981c5407d59, local12_7_m7ab69981c5407d59, 0.0, 0.0, 0.0
               );
            }
         }

         if (this.canBurn(arg1_m7ab69981c5407d59.getBlockState(arg2_m7ab69981c5407d59.east()))) {
            for (int local7_10_m7ab69981c5407d59 = 0; local7_10_m7ab69981c5407d59 < 2; local7_10_m7ab69981c5407d59++) {
               double local8_11_m7ab69981c5407d59 = arg2_m7ab69981c5407d59.getX() + 1 - arg3_m7ab69981c5407d59.nextDouble() * 0.1F;
               double local10_12_m7ab69981c5407d59 = arg2_m7ab69981c5407d59.getY() + arg3_m7ab69981c5407d59.nextDouble();
               double local12_13_m7ab69981c5407d59 = arg2_m7ab69981c5407d59.getZ() + arg3_m7ab69981c5407d59.nextDouble();
               arg1_m7ab69981c5407d59.addParticle(
                  ParticleTypes.LARGE_SMOKE, local8_11_m7ab69981c5407d59, local10_12_m7ab69981c5407d59, local12_13_m7ab69981c5407d59, 0.0, 0.0, 0.0
               );
            }
         }

         if (this.canBurn(arg1_m7ab69981c5407d59.getBlockState(arg2_m7ab69981c5407d59.north()))) {
            for (int local7_16_m7ab69981c5407d59 = 0; local7_16_m7ab69981c5407d59 < 2; local7_16_m7ab69981c5407d59++) {
               double local8_17_m7ab69981c5407d59 = arg2_m7ab69981c5407d59.getX() + arg3_m7ab69981c5407d59.nextDouble();
               double local10_18_m7ab69981c5407d59 = arg2_m7ab69981c5407d59.getY() + arg3_m7ab69981c5407d59.nextDouble();
               double local12_19_m7ab69981c5407d59 = arg2_m7ab69981c5407d59.getZ() + arg3_m7ab69981c5407d59.nextDouble() * 0.1F;
               arg1_m7ab69981c5407d59.addParticle(
                  ParticleTypes.LARGE_SMOKE, local8_17_m7ab69981c5407d59, local10_18_m7ab69981c5407d59, local12_19_m7ab69981c5407d59, 0.0, 0.0, 0.0
               );
            }
         }

         if (this.canBurn(arg1_m7ab69981c5407d59.getBlockState(arg2_m7ab69981c5407d59.south()))) {
            for (int local7_22_m7ab69981c5407d59 = 0; local7_22_m7ab69981c5407d59 < 2; local7_22_m7ab69981c5407d59++) {
               double local8_23_m7ab69981c5407d59 = arg2_m7ab69981c5407d59.getX() + arg3_m7ab69981c5407d59.nextDouble();
               double local10_24_m7ab69981c5407d59 = arg2_m7ab69981c5407d59.getY() + arg3_m7ab69981c5407d59.nextDouble();
               double local12_25_m7ab69981c5407d59 = arg2_m7ab69981c5407d59.getZ() + 1 - arg3_m7ab69981c5407d59.nextDouble() * 0.1F;
               arg1_m7ab69981c5407d59.addParticle(
                  ParticleTypes.LARGE_SMOKE, local8_23_m7ab69981c5407d59, local10_24_m7ab69981c5407d59, local12_25_m7ab69981c5407d59, 0.0, 0.0, 0.0
               );
            }
         }

         if (this.canBurn(arg1_m7ab69981c5407d59.getBlockState(arg2_m7ab69981c5407d59.above()))) {
            for (int local7_28_m7ab69981c5407d59 = 0; local7_28_m7ab69981c5407d59 < 2; local7_28_m7ab69981c5407d59++) {
               double local8_29_m7ab69981c5407d59 = arg2_m7ab69981c5407d59.getX() + arg3_m7ab69981c5407d59.nextDouble();
               double local10_30_m7ab69981c5407d59 = arg2_m7ab69981c5407d59.getY() + 1 - arg3_m7ab69981c5407d59.nextDouble() * 0.1F;
               double local12_31_m7ab69981c5407d59 = arg2_m7ab69981c5407d59.getZ() + arg3_m7ab69981c5407d59.nextDouble();
               arg1_m7ab69981c5407d59.addParticle(
                  ParticleTypes.LARGE_SMOKE, local8_29_m7ab69981c5407d59, local10_30_m7ab69981c5407d59, local12_31_m7ab69981c5407d59, 0.0, 0.0, 0.0
               );
            }
         }
      } else {
         for (int local7_35_m7ab69981c5407d59 = 0; local7_35_m7ab69981c5407d59 < 3; local7_35_m7ab69981c5407d59++) {
            double local8_36_m7ab69981c5407d59 = arg2_m7ab69981c5407d59.getX() + arg3_m7ab69981c5407d59.nextDouble();
            double local10_37_m7ab69981c5407d59 = arg2_m7ab69981c5407d59.getY() + arg3_m7ab69981c5407d59.nextDouble() * 0.5 + 0.5;
            double local12_38_m7ab69981c5407d59 = arg2_m7ab69981c5407d59.getZ() + arg3_m7ab69981c5407d59.nextDouble();
            arg1_m7ab69981c5407d59.addParticle(
               ParticleTypes.LARGE_SMOKE, local8_36_m7ab69981c5407d59, local10_37_m7ab69981c5407d59, local12_38_m7ab69981c5407d59, 0.0, 0.0, 0.0
            );
         }
      }
   }

   @Override
   public BlockState playerWillDestroy(
      Level arg0_m5a5cb23733d03eec, BlockPos arg1_m5a5cb23733d03eec, BlockState arg2_m5a5cb23733d03eec, Player arg3_m5a5cb23733d03eec
   ) {
      if (!arg0_m5a5cb23733d03eec.isClientSide()) {
         arg0_m5a5cb23733d03eec.levelEvent(null, 1009, arg1_m5a5cb23733d03eec, 0);
      }

      return super.playerWillDestroy(arg0_m5a5cb23733d03eec, arg1_m5a5cb23733d03eec, arg2_m5a5cb23733d03eec, arg3_m5a5cb23733d03eec);
   }

   private static boolean isPortal(Level arg0_m8426e0f2b255a654, BlockPos arg1_m8426e0f2b255a654, Direction arg2_m8426e0f2b255a654) {
      if (!inPortalDimension(arg0_m8426e0f2b255a654)) {
         return false;
      }

      BlockPos.MutableBlockPos local3_2_m8426e0f2b255a654 = arg1_m8426e0f2b255a654.mutable();
      boolean local4_3_m8426e0f2b255a654 = false;

      for (Direction local8_5_m8426e0f2b255a654 : Direction.values()) {
         if (arg0_m8426e0f2b255a654.getBlockState(local3_2_m8426e0f2b255a654.set(arg1_m8426e0f2b255a654).move(local8_5_m8426e0f2b255a654)).is(Blocks.OBSIDIAN)) {
            local4_3_m8426e0f2b255a654 = true;
            break;
         }
      }

      if (!local4_3_m8426e0f2b255a654) {
         return false;
      }

      Direction.Axis local5_11_m8426e0f2b255a654 = arg2_m8426e0f2b255a654.getAxis().isHorizontal()
         ? arg2_m8426e0f2b255a654.getCounterClockWise().getAxis()
         : Direction.Plane.HORIZONTAL.getRandomAxis(arg0_m8426e0f2b255a654.random);
      return PortalShape.findEmptyPortalShape(arg0_m8426e0f2b255a654, arg1_m8426e0f2b255a654, local5_11_m8426e0f2b255a654).isPresent();
   }

   @Override
   protected void spawnDestroyParticles(
      Level arg0_m24163a8f29513951, Player arg1_m24163a8f29513951, BlockPos arg2_m24163a8f29513951, BlockState arg3_m24163a8f29513951
   ) {
   }

   @Override
   protected abstract MapCodec<? extends BaseFireBlock> codec();

   @Override
   protected void entityInside(BlockState arg0_m4beadf1149f9f2d3, Level arg1_m4beadf1149f9f2d3, BlockPos arg2_m4beadf1149f9f2d3, Entity arg3_m4beadf1149f9f2d3) {
      if (!arg3_m4beadf1149f9f2d3.fireImmune()) {
         if (arg3_m4beadf1149f9f2d3.getRemainingFireTicks() < 0) {
            arg3_m4beadf1149f9f2d3.setRemainingFireTicks(arg3_m4beadf1149f9f2d3.getRemainingFireTicks() + 1);
         } else if (arg3_m4beadf1149f9f2d3 instanceof ServerPlayer) {
            int local5_2_m4beadf1149f9f2d3 = arg1_m4beadf1149f9f2d3.getRandom().nextInt(1, 3);
            arg3_m4beadf1149f9f2d3.setRemainingFireTicks(arg3_m4beadf1149f9f2d3.getRemainingFireTicks() + local5_2_m4beadf1149f9f2d3);
         }

         if (arg3_m4beadf1149f9f2d3.getRemainingFireTicks() >= 0) {
            arg3_m4beadf1149f9f2d3.igniteForSeconds(8.0F);
         }
      }

      arg3_m4beadf1149f9f2d3.hurt(arg1_m4beadf1149f9f2d3.damageSources().inFire(), this.fireDamage);
      super.entityInside(arg0_m4beadf1149f9f2d3, arg1_m4beadf1149f9f2d3, arg2_m4beadf1149f9f2d3, arg3_m4beadf1149f9f2d3);
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_mb9f7cec99eb01054, BlockGetter arg1_mb9f7cec99eb01054, BlockPos arg2_mb9f7cec99eb01054, CollisionContext arg3_mb9f7cec99eb01054
   ) {
      return DOWN_AABB;
   }
}
