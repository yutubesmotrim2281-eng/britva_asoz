package net.minecraft.world.level.block;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class RespawnAnchorBlock extends Block {
   public static final MapCodec<RespawnAnchorBlock> CODEC = simpleCodec(RespawnAnchorBlock::new);
   public static final int MIN_CHARGES = 0;
   public static final int MAX_CHARGES = 4;
   public static final IntegerProperty CHARGE = BlockStateProperties.RESPAWN_ANCHOR_CHARGES;
   private static final ImmutableList<Vec3i> RESPAWN_HORIZONTAL_OFFSETS = ImmutableList.of(
      new Vec3i(0, 0, -1),
      new Vec3i(-1, 0, 0),
      new Vec3i(0, 0, 1),
      new Vec3i(1, 0, 0),
      new Vec3i(-1, 0, -1),
      new Vec3i(1, 0, -1),
      new Vec3i(-1, 0, 1),
      new Vec3i(1, 0, 1)
   );
   private static final ImmutableList<Vec3i> RESPAWN_OFFSETS = new Builder<Vec3i>()
      .addAll(RESPAWN_HORIZONTAL_OFFSETS)
      .addAll(RESPAWN_HORIZONTAL_OFFSETS.stream().map(Vec3i::below).iterator())
      .addAll(RESPAWN_HORIZONTAL_OFFSETS.stream().map(Vec3i::above).iterator())
      .add(new Vec3i(0, 1, 0))
      .build();

   @Override
   public MapCodec<RespawnAnchorBlock> codec() {
      return CODEC;
   }

   public static int getScaledChargeLevel(BlockState arg0_m3d92dd6a3909c5aa, int arg1_m3d92dd6a3909c5aa) {
      return Mth.floor((arg0_m3d92dd6a3909c5aa.getValue(CHARGE) - 0) / 4.0F * arg1_m3d92dd6a3909c5aa);
   }

   public static Optional<Vec3> findStandUpPosition(
      EntityType<?> arg0_m045865bd58b13885, CollisionGetter arg1_m045865bd58b13885, BlockPos arg2_m045865bd58b13885
   ) {
      Optional<Vec3> local3_1_m045865bd58b13885 = findStandUpPosition(arg0_m045865bd58b13885, arg1_m045865bd58b13885, arg2_m045865bd58b13885, true);
      return local3_1_m045865bd58b13885.isPresent()
         ? local3_1_m045865bd58b13885
         : findStandUpPosition(arg0_m045865bd58b13885, arg1_m045865bd58b13885, arg2_m045865bd58b13885, false);
   }

   private static Optional<Vec3> findStandUpPosition(
      EntityType<?> arg0_m5639ee4c3bb8defb, CollisionGetter arg1_m5639ee4c3bb8defb, BlockPos arg2_m5639ee4c3bb8defb, boolean arg3_m5639ee4c3bb8defb
   ) {
      BlockPos.MutableBlockPos local4_1_m5639ee4c3bb8defb = new BlockPos.MutableBlockPos();

      for (Vec3i local6_3_m5639ee4c3bb8defb : RESPAWN_OFFSETS) {
         local4_1_m5639ee4c3bb8defb.set(arg2_m5639ee4c3bb8defb).move(local6_3_m5639ee4c3bb8defb);
         Vec3 local7_4_m5639ee4c3bb8defb = DismountHelper.findSafeDismountLocation(
            arg0_m5639ee4c3bb8defb, arg1_m5639ee4c3bb8defb, local4_1_m5639ee4c3bb8defb, arg3_m5639ee4c3bb8defb
         );
         if (local7_4_m5639ee4c3bb8defb != null) {
            return Optional.of(local7_4_m5639ee4c3bb8defb);
         }
      }

      return Optional.empty();
   }

   private static boolean isRespawnFuel(ItemStack arg0_m345704df7cc1e9ba) {
      return arg0_m345704df7cc1e9ba.is(Items.GLOWSTONE);
   }

   public RespawnAnchorBlock(BlockBehaviour.Properties arg0_ma2ec7ce0433efc6b) {
      super(arg0_ma2ec7ce0433efc6b);
      this.registerDefaultState(this.stateDefinition.any().setValue(CHARGE, 0));
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m33d9d61feb7240b0) {
      arg0_m33d9d61feb7240b0.add(CHARGE);
   }

   private void explode(BlockState arg0_mc691945792f4c00a, Level arg1_mc691945792f4c00a, final BlockPos arg2_mc691945792f4c00a) {
      arg1_mc691945792f4c00a.removeBlock(arg2_mc691945792f4c00a, false);
      boolean local4_1_mc691945792f4c00a = Direction.Plane.HORIZONTAL
         .stream()
         .map(arg2_mc691945792f4c00a::relative)
         .anyMatch(arg1_m212d38ef711d8ddd -> isWaterThatWouldFlow(arg1_m212d38ef711d8ddd, arg1_mc691945792f4c00a));
      final boolean local5_5_mc691945792f4c00a = local4_1_mc691945792f4c00a
         || arg1_mc691945792f4c00a.getFluidState(arg2_mc691945792f4c00a.above()).is(FluidTags.WATER);
      ExplosionDamageCalculator local6_6_mc691945792f4c00a = new ExplosionDamageCalculator() {
         @Override
         public Optional<Float> getBlockExplosionResistance(Explosion var1, BlockGetter var2, BlockPos var3, BlockState var4, FluidState var5) {
            return var3.equals(arg2_mc691945792f4c00a) && local5_5_mc691945792f4c00a
               ? Optional.of(Blocks.WATER.getExplosionResistance())
               : super.getBlockExplosionResistance(var1, var2, var3, var4, var5);
         }
      };
      Vec3 local7_7_mc691945792f4c00a = arg2_mc691945792f4c00a.getCenter();
      arg1_mc691945792f4c00a.explode(
         null,
         arg1_mc691945792f4c00a.damageSources().badRespawnPointExplosion(local7_7_mc691945792f4c00a),
         local6_6_mc691945792f4c00a,
         local7_7_mc691945792f4c00a,
         5.0F,
         true,
         Level.ExplosionInteraction.BLOCK
      );
   }

   @Override
   protected InteractionResult useItemOn(
      ItemStack arg0_m4ceb3299b0e04a36,
      BlockState arg1_m4ceb3299b0e04a36,
      Level arg2_m4ceb3299b0e04a36,
      BlockPos arg3_m4ceb3299b0e04a36,
      Player arg4_m4ceb3299b0e04a36,
      InteractionHand arg5_m4ceb3299b0e04a36,
      BlockHitResult arg6_m4ceb3299b0e04a36
   ) {
      if (isRespawnFuel(arg0_m4ceb3299b0e04a36) && canBeCharged(arg1_m4ceb3299b0e04a36)) {
         charge(arg4_m4ceb3299b0e04a36, arg2_m4ceb3299b0e04a36, arg3_m4ceb3299b0e04a36, arg1_m4ceb3299b0e04a36);
         arg0_m4ceb3299b0e04a36.consume(1, arg4_m4ceb3299b0e04a36);
         return InteractionResult.SUCCESS;
      } else {
         return (InteractionResult)(
            arg5_m4ceb3299b0e04a36 == InteractionHand.MAIN_HAND
                  && isRespawnFuel(arg4_m4ceb3299b0e04a36.getItemInHand(InteractionHand.OFF_HAND))
                  && canBeCharged(arg1_m4ceb3299b0e04a36)
               ? InteractionResult.PASS
               : InteractionResult.TRY_WITH_EMPTY_HAND
         );
      }
   }

   @Override
   protected int getAnalogOutputSignal(BlockState arg0_m9e3ae001cc5c44d3, Level arg1_m9e3ae001cc5c44d3, BlockPos arg2_m9e3ae001cc5c44d3) {
      return getScaledChargeLevel(arg0_m9e3ae001cc5c44d3, 15);
   }

   public static boolean canSetSpawn(Level arg0_m0b830ed1520207b4) {
      return arg0_m0b830ed1520207b4.dimensionType().respawnAnchorWorks();
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_mb23c64ee21f0cb55,
      Level arg1_mb23c64ee21f0cb55,
      BlockPos arg2_mb23c64ee21f0cb55,
      Player arg3_mb23c64ee21f0cb55,
      BlockHitResult arg4_mb23c64ee21f0cb55
   ) {
      if (arg0_mb23c64ee21f0cb55.getValue(CHARGE) == 0) {
         return InteractionResult.PASS;
      }

      if (!canSetSpawn(arg1_mb23c64ee21f0cb55)) {
         if (!arg1_mb23c64ee21f0cb55.isClientSide) {
            this.explode(arg0_mb23c64ee21f0cb55, arg1_mb23c64ee21f0cb55, arg2_mb23c64ee21f0cb55);
         }

         return InteractionResult.SUCCESS;
      } else {
         if (!arg1_mb23c64ee21f0cb55.isClientSide) {
            ServerPlayer local6_4_mb23c64ee21f0cb55 = (ServerPlayer)arg3_mb23c64ee21f0cb55;
            if (local6_4_mb23c64ee21f0cb55.getRespawnDimension() != arg1_mb23c64ee21f0cb55.dimension()
               || !arg2_mb23c64ee21f0cb55.equals(local6_4_mb23c64ee21f0cb55.getRespawnPosition())) {
               local6_4_mb23c64ee21f0cb55.setRespawnPosition(arg1_mb23c64ee21f0cb55.dimension(), arg2_mb23c64ee21f0cb55, 0.0F, false, true);
               arg1_mb23c64ee21f0cb55.playSound(
                  null,
                  arg2_mb23c64ee21f0cb55.getX() + 0.5,
                  arg2_mb23c64ee21f0cb55.getY() + 0.5,
                  arg2_mb23c64ee21f0cb55.getZ() + 0.5,
                  SoundEvents.RESPAWN_ANCHOR_SET_SPAWN,
                  SoundSource.BLOCKS,
                  1.0F,
                  1.0F
               );
               return InteractionResult.SUCCESS_SERVER;
            }
         }

         return InteractionResult.CONSUME;
      }
   }

   private static boolean isWaterThatWouldFlow(BlockPos arg0_m4c3e2919851eb8b3, Level arg1_m4c3e2919851eb8b3) {
      FluidState local2_1_m4c3e2919851eb8b3 = arg1_m4c3e2919851eb8b3.getFluidState(arg0_m4c3e2919851eb8b3);
      if (!local2_1_m4c3e2919851eb8b3.is(FluidTags.WATER)) {
         return false;
      }

      if (local2_1_m4c3e2919851eb8b3.isSource()) {
         return true;
      }

      float local3_4_m4c3e2919851eb8b3 = local2_1_m4c3e2919851eb8b3.getAmount();
      if (local3_4_m4c3e2919851eb8b3 < 2.0F) {
         return false;
      }

      FluidState local4_6_m4c3e2919851eb8b3 = arg1_m4c3e2919851eb8b3.getFluidState(arg0_m4c3e2919851eb8b3.below());
      return !local4_6_m4c3e2919851eb8b3.is(FluidTags.WATER);
   }

   @Override
   public void animateTick(
      BlockState arg0_m01e7f4fb389c4d79, Level arg1_m01e7f4fb389c4d79, BlockPos arg2_m01e7f4fb389c4d79, RandomSource arg3_m01e7f4fb389c4d79
   ) {
      if (arg0_m01e7f4fb389c4d79.getValue(CHARGE) != 0) {
         if (arg3_m01e7f4fb389c4d79.nextInt(100) == 0) {
            arg1_m01e7f4fb389c4d79.playLocalSound(arg2_m01e7f4fb389c4d79, SoundEvents.RESPAWN_ANCHOR_AMBIENT, SoundSource.BLOCKS, 1.0F, 1.0F, false);
         }

         double local5_2_m01e7f4fb389c4d79 = arg2_m01e7f4fb389c4d79.getX() + 0.5 + (0.5 - arg3_m01e7f4fb389c4d79.nextDouble());
         double local7_3_m01e7f4fb389c4d79 = arg2_m01e7f4fb389c4d79.getY() + 1.0;
         double local9_4_m01e7f4fb389c4d79 = arg2_m01e7f4fb389c4d79.getZ() + 0.5 + (0.5 - arg3_m01e7f4fb389c4d79.nextDouble());
         double local11_5_m01e7f4fb389c4d79 = arg3_m01e7f4fb389c4d79.nextFloat() * 0.04;
         arg1_m01e7f4fb389c4d79.addParticle(
            ParticleTypes.REVERSE_PORTAL,
            local5_2_m01e7f4fb389c4d79,
            local7_3_m01e7f4fb389c4d79,
            local9_4_m01e7f4fb389c4d79,
            0.0,
            local11_5_m01e7f4fb389c4d79,
            0.0
         );
      }
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_mf9dc1f4093139a74, PathComputationType arg1_mf9dc1f4093139a74) {
      return false;
   }

   private static boolean canBeCharged(BlockState arg0_mf0bfbaf5106f2189) {
      return arg0_mf0bfbaf5106f2189.getValue(CHARGE) < 4;
   }

   public static void charge(
      @Nullable Entity arg0_mea1d675754f9a776, Level arg1_mea1d675754f9a776, BlockPos arg2_mea1d675754f9a776, BlockState arg3_mea1d675754f9a776
   ) {
      BlockState local4_1_mea1d675754f9a776 = arg3_mea1d675754f9a776.setValue(CHARGE, arg3_mea1d675754f9a776.getValue(CHARGE) + 1);
      arg1_mea1d675754f9a776.setBlock(arg2_mea1d675754f9a776, local4_1_mea1d675754f9a776, 3);
      arg1_mea1d675754f9a776.gameEvent(GameEvent.BLOCK_CHANGE, arg2_mea1d675754f9a776, GameEvent.Context.of(arg0_mea1d675754f9a776, local4_1_mea1d675754f9a776));
      arg1_mea1d675754f9a776.playSound(
         null,
         arg2_mea1d675754f9a776.getX() + 0.5,
         arg2_mea1d675754f9a776.getY() + 0.5,
         arg2_mea1d675754f9a776.getZ() + 0.5,
         SoundEvents.RESPAWN_ANCHOR_CHARGE,
         SoundSource.BLOCKS,
         1.0F,
         1.0F
      );
   }

   @Override
   protected boolean hasAnalogOutputSignal(BlockState arg0_m1664ba066b363129) {
      return true;
   }
}
