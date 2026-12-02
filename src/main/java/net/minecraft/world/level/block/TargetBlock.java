package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class TargetBlock extends Block {
   public static final MapCodec<TargetBlock> CODEC = simpleCodec(TargetBlock::new);
   private static final IntegerProperty OUTPUT_POWER = BlockStateProperties.POWER;
   private static final int ACTIVATION_TICKS_ARROWS = 20;
   private static final int ACTIVATION_TICKS_OTHER = 8;

   @Override
   protected void onProjectileHit(
      Level arg0_m92dd442043601867, BlockState arg1_m92dd442043601867, BlockHitResult arg2_m92dd442043601867, Projectile arg3_m92dd442043601867
   ) {
      int local5_1_m92dd442043601867 = updateRedstoneOutput(arg0_m92dd442043601867, arg1_m92dd442043601867, arg2_m92dd442043601867, arg3_m92dd442043601867);
      if (arg3_m92dd442043601867.getOwner() instanceof ServerPlayer local6_2_m92dd442043601867) {
         local6_2_m92dd442043601867.awardStat(Stats.TARGET_HIT);
         CriteriaTriggers.TARGET_BLOCK_HIT
            .trigger(local6_2_m92dd442043601867, arg3_m92dd442043601867, arg2_m92dd442043601867.getLocation(), local5_1_m92dd442043601867);
      }
   }

   private static void setOutputPower(
      LevelAccessor arg0_m31ef83228e8b704e,
      BlockState arg1_m31ef83228e8b704e,
      int arg2_m31ef83228e8b704e,
      BlockPos arg3_m31ef83228e8b704e,
      int arg4_m31ef83228e8b704e
   ) {
      arg0_m31ef83228e8b704e.setBlock(arg3_m31ef83228e8b704e, arg1_m31ef83228e8b704e.setValue(OUTPUT_POWER, arg2_m31ef83228e8b704e), 3);
      arg0_m31ef83228e8b704e.scheduleTick(arg3_m31ef83228e8b704e, arg1_m31ef83228e8b704e.getBlock(), arg4_m31ef83228e8b704e);
   }

   @Override
   protected int getSignal(
      BlockState arg0_m4a34da365263bd7a, BlockGetter arg1_m4a34da365263bd7a, BlockPos arg2_m4a34da365263bd7a, Direction arg3_m4a34da365263bd7a
   ) {
      return arg0_m4a34da365263bd7a.getValue(OUTPUT_POWER);
   }

   @Override
   protected void tick(
      BlockState arg0_m4bbcf62ebea28141, ServerLevel arg1_m4bbcf62ebea28141, BlockPos arg2_m4bbcf62ebea28141, RandomSource arg3_m4bbcf62ebea28141
   ) {
      if (arg0_m4bbcf62ebea28141.getValue(OUTPUT_POWER) != 0) {
         arg1_m4bbcf62ebea28141.setBlock(arg2_m4bbcf62ebea28141, arg0_m4bbcf62ebea28141.setValue(OUTPUT_POWER, 0), 3);
      }
   }

   public TargetBlock(BlockBehaviour.Properties arg0_m9712d378776b00d4) {
      super(arg0_m9712d378776b00d4);
      this.registerDefaultState(this.stateDefinition.any().setValue(OUTPUT_POWER, 0));
   }

   @Override
   protected boolean isSignalSource(BlockState arg0_m95ffb6c32a6feca0) {
      return true;
   }

   @Override
   protected void onPlace(
      BlockState arg0_mc574fdde54dfea2c,
      Level arg1_mc574fdde54dfea2c,
      BlockPos arg2_mc574fdde54dfea2c,
      BlockState arg3_mc574fdde54dfea2c,
      boolean arg4_mc574fdde54dfea2c
   ) {
      if (!arg1_mc574fdde54dfea2c.isClientSide()
         && !arg0_mc574fdde54dfea2c.is(arg3_mc574fdde54dfea2c.getBlock())
         && arg0_mc574fdde54dfea2c.getValue(OUTPUT_POWER) > 0
         && !arg1_mc574fdde54dfea2c.getBlockTicks().hasScheduledTick(arg2_mc574fdde54dfea2c, this)) {
         arg1_mc574fdde54dfea2c.setBlock(arg2_mc574fdde54dfea2c, arg0_mc574fdde54dfea2c.setValue(OUTPUT_POWER, 0), 18);
      }
   }

   private static int getRedstoneStrength(BlockHitResult arg0_mfd80a7339b44e1e5, Vec3 arg1_mfd80a7339b44e1e5) {
      Direction local2_1_mfd80a7339b44e1e5 = arg0_mfd80a7339b44e1e5.getDirection();
      double local3_2_mfd80a7339b44e1e5 = Math.abs(Mth.frac(arg1_mfd80a7339b44e1e5.x) - 0.5);
      double local5_3_mfd80a7339b44e1e5 = Math.abs(Mth.frac(arg1_mfd80a7339b44e1e5.y) - 0.5);
      double local7_4_mfd80a7339b44e1e5 = Math.abs(Mth.frac(arg1_mfd80a7339b44e1e5.z) - 0.5);
      Direction.Axis local9_5_mfd80a7339b44e1e5 = local2_1_mfd80a7339b44e1e5.getAxis();
      double local10_6_mfd80a7339b44e1e5;
      if (local9_5_mfd80a7339b44e1e5 == Direction.Axis.Y) {
         local10_6_mfd80a7339b44e1e5 = Math.max(local3_2_mfd80a7339b44e1e5, local7_4_mfd80a7339b44e1e5);
      } else if (local9_5_mfd80a7339b44e1e5 == Direction.Axis.Z) {
         local10_6_mfd80a7339b44e1e5 = Math.max(local3_2_mfd80a7339b44e1e5, local5_3_mfd80a7339b44e1e5);
      } else {
         local10_6_mfd80a7339b44e1e5 = Math.max(local5_3_mfd80a7339b44e1e5, local7_4_mfd80a7339b44e1e5);
      }

      return Math.max(1, Mth.ceil(15.0 * Mth.clamp((0.5 - local10_6_mfd80a7339b44e1e5) / 0.5, 0.0, 1.0)));
   }

   @Override
   public MapCodec<TargetBlock> codec() {
      return CODEC;
   }

   private static int updateRedstoneOutput(
      LevelAccessor arg0_mc8b40e362d893db0, BlockState arg1_mc8b40e362d893db0, BlockHitResult arg2_mc8b40e362d893db0, Entity arg3_mc8b40e362d893db0
   ) {
      int local4_1_mc8b40e362d893db0 = getRedstoneStrength(arg2_mc8b40e362d893db0, arg2_mc8b40e362d893db0.getLocation());
      int local5_4_mc8b40e362d893db0 = arg3_mc8b40e362d893db0 instanceof AbstractArrow ? 20 : 8;
      if (!arg0_mc8b40e362d893db0.getBlockTicks().hasScheduledTick(arg2_mc8b40e362d893db0.getBlockPos(), arg1_mc8b40e362d893db0.getBlock())) {
         setOutputPower(
            arg0_mc8b40e362d893db0, arg1_mc8b40e362d893db0, local4_1_mc8b40e362d893db0, arg2_mc8b40e362d893db0.getBlockPos(), local5_4_mc8b40e362d893db0
         );
      }

      return local4_1_mc8b40e362d893db0;
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_ma3ae358455121f99) {
      arg0_ma3ae358455121f99.add(OUTPUT_POWER);
   }
}
