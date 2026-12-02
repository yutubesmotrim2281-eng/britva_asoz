package net.minecraft.world.level.block;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.SculkSensorBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.SculkSensorPhase;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SculkSensorBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {
   public static final MapCodec<SculkSensorBlock> CODEC = simpleCodec(SculkSensorBlock::new);
   public static final int ACTIVE_TICKS = 30;
   public static final int COOLDOWN_TICKS = 10;
   public static final EnumProperty<SculkSensorPhase> PHASE = BlockStateProperties.SCULK_SENSOR_PHASE;
   public static final IntegerProperty POWER = BlockStateProperties.POWER;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   protected static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0);
   private static final float[] RESONANCE_PITCH_BEND = Util.make(new float[16], arg0_ma2089914269fe47f -> {
      int[] local1_1_ma2089914269fe47f = new int[]{0, 0, 2, 4, 6, 7, 9, 10, 12, 14, 15, 18, 19, 21, 22, 24};

      for (int local2_2_ma2089914269fe47f = 0; local2_2_ma2089914269fe47f < 16; local2_2_ma2089914269fe47f++) {
         arg0_ma2089914269fe47f[local2_2_ma2089914269fe47f] = NoteBlock.getPitchFromNote(local1_1_ma2089914269fe47f[local2_2_ma2089914269fe47f]);
      }
   });

   @Override
   protected FluidState getFluidState(BlockState arg0_m5bd69cacefd4b008) {
      return arg0_m5bd69cacefd4b008.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(arg0_m5bd69cacefd4b008);
   }

   @Override
   public void stepOn(Level arg0_m3088903c9cd0031a, BlockPos arg1_m3088903c9cd0031a, BlockState arg2_m3088903c9cd0031a, Entity arg3_m3088903c9cd0031a) {
      if (!arg0_m3088903c9cd0031a.isClientSide()
         && canActivate(arg2_m3088903c9cd0031a)
         && arg3_m3088903c9cd0031a.getType() != EntityType.WARDEN
         && arg0_m3088903c9cd0031a.getBlockEntity(arg1_m3088903c9cd0031a) instanceof SculkSensorBlockEntity local5_1_m3088903c9cd0031a
         && arg0_m3088903c9cd0031a instanceof ServerLevel local6_2_m3088903c9cd0031a
         && local5_1_m3088903c9cd0031a.getVibrationUser()
            .canReceiveVibration(local6_2_m3088903c9cd0031a, arg1_m3088903c9cd0031a, GameEvent.STEP, GameEvent.Context.of(arg2_m3088903c9cd0031a))) {
         local5_1_m3088903c9cd0031a.getListener()
            .forceScheduleVibration(local6_2_m3088903c9cd0031a, GameEvent.STEP, GameEvent.Context.of(arg3_m3088903c9cd0031a), arg3_m3088903c9cd0031a.position());
      }

      super.stepOn(arg0_m3088903c9cd0031a, arg1_m3088903c9cd0031a, arg2_m3088903c9cd0031a, arg3_m3088903c9cd0031a);
   }

   public void activate(
      @Nullable Entity arg0_m1a954c413b214ce0,
      Level arg1_m1a954c413b214ce0,
      BlockPos arg2_m1a954c413b214ce0,
      BlockState arg3_m1a954c413b214ce0,
      int arg4_m1a954c413b214ce0,
      int arg5_m1a954c413b214ce0
   ) {
      arg1_m1a954c413b214ce0.setBlock(
         arg2_m1a954c413b214ce0, arg3_m1a954c413b214ce0.setValue(PHASE, SculkSensorPhase.ACTIVE).setValue(POWER, arg4_m1a954c413b214ce0), 3
      );
      arg1_m1a954c413b214ce0.scheduleTick(arg2_m1a954c413b214ce0, arg3_m1a954c413b214ce0.getBlock(), this.getActiveTicks());
      updateNeighbours(arg1_m1a954c413b214ce0, arg2_m1a954c413b214ce0, arg3_m1a954c413b214ce0);
      tryResonateVibration(arg0_m1a954c413b214ce0, arg1_m1a954c413b214ce0, arg2_m1a954c413b214ce0, arg5_m1a954c413b214ce0);
      arg1_m1a954c413b214ce0.gameEvent(arg0_m1a954c413b214ce0, GameEvent.SCULK_SENSOR_TENDRILS_CLICKING, arg2_m1a954c413b214ce0);
      if (!arg3_m1a954c413b214ce0.getValue(WATERLOGGED)) {
         arg1_m1a954c413b214ce0.playSound(
            null,
            arg2_m1a954c413b214ce0.getX() + 0.5,
            arg2_m1a954c413b214ce0.getY() + 0.5,
            arg2_m1a954c413b214ce0.getZ() + 0.5,
            SoundEvents.SCULK_CLICKING,
            SoundSource.BLOCKS,
            1.0F,
            arg1_m1a954c413b214ce0.random.nextFloat() * 0.2F + 0.8F
         );
      }
   }

   @Nullable
   @Override
   public BlockEntity newBlockEntity(BlockPos arg0_m20d97cbef630e591, BlockState arg1_m20d97cbef630e591) {
      return new SculkSensorBlockEntity(arg0_m20d97cbef630e591, arg1_m20d97cbef630e591);
   }

   @Override
   protected void spawnAfterBreak(
      BlockState arg0_mf0f67e60d3af1748,
      ServerLevel arg1_mf0f67e60d3af1748,
      BlockPos arg2_mf0f67e60d3af1748,
      ItemStack arg3_mf0f67e60d3af1748,
      boolean arg4_mf0f67e60d3af1748
   ) {
      super.spawnAfterBreak(arg0_mf0f67e60d3af1748, arg1_mf0f67e60d3af1748, arg2_mf0f67e60d3af1748, arg3_mf0f67e60d3af1748, arg4_mf0f67e60d3af1748);
      if (arg4_mf0f67e60d3af1748) {
         this.tryDropExperience(arg1_mf0f67e60d3af1748, arg2_mf0f67e60d3af1748, arg3_mf0f67e60d3af1748, ConstantInt.of(5));
      }
   }

   private static void updateNeighbours(Level arg0_m883e38b6de1d09b8, BlockPos arg1_m883e38b6de1d09b8, BlockState arg2_m883e38b6de1d09b8) {
      Block local3_1_m883e38b6de1d09b8 = arg2_m883e38b6de1d09b8.getBlock();
      arg0_m883e38b6de1d09b8.updateNeighborsAt(arg1_m883e38b6de1d09b8, local3_1_m883e38b6de1d09b8);
      arg0_m883e38b6de1d09b8.updateNeighborsAt(arg1_m883e38b6de1d09b8.below(), local3_1_m883e38b6de1d09b8);
   }

   @Override
   protected boolean hasAnalogOutputSignal(BlockState arg0_ma052f88fe71e53b8) {
      return true;
   }

   public static void tryResonateVibration(
      @Nullable Entity arg0_m6f6415b1f9fe8caf, Level arg1_m6f6415b1f9fe8caf, BlockPos arg2_m6f6415b1f9fe8caf, int arg3_m6f6415b1f9fe8caf
   ) {
      for (Direction local7_2_m6f6415b1f9fe8caf : Direction.values()) {
         BlockPos local8_3_m6f6415b1f9fe8caf = arg2_m6f6415b1f9fe8caf.relative(local7_2_m6f6415b1f9fe8caf);
         BlockState local9_4_m6f6415b1f9fe8caf = arg1_m6f6415b1f9fe8caf.getBlockState(local8_3_m6f6415b1f9fe8caf);
         if (local9_4_m6f6415b1f9fe8caf.is(BlockTags.VIBRATION_RESONATORS)) {
            arg1_m6f6415b1f9fe8caf.gameEvent(
               VibrationSystem.getResonanceEventByFrequency(arg3_m6f6415b1f9fe8caf),
               local8_3_m6f6415b1f9fe8caf,
               GameEvent.Context.of(arg0_m6f6415b1f9fe8caf, local9_4_m6f6415b1f9fe8caf)
            );
            float local10_5_m6f6415b1f9fe8caf = RESONANCE_PITCH_BEND[arg3_m6f6415b1f9fe8caf];
            arg1_m6f6415b1f9fe8caf.playSound(
               (Player)null, local8_3_m6f6415b1f9fe8caf, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 1.0F, local10_5_m6f6415b1f9fe8caf
            );
         }
      }
   }

   public static boolean canActivate(BlockState arg0_m3bbfe4cc414e8ebb) {
      return getPhase(arg0_m3bbfe4cc414e8ebb) == SculkSensorPhase.INACTIVE;
   }

   @Override
   protected void onPlace(
      BlockState arg0_m4b61c1f236088a59,
      Level arg1_m4b61c1f236088a59,
      BlockPos arg2_m4b61c1f236088a59,
      BlockState arg3_m4b61c1f236088a59,
      boolean arg4_m4b61c1f236088a59
   ) {
      if (!arg1_m4b61c1f236088a59.isClientSide()
         && !arg0_m4b61c1f236088a59.is(arg3_m4b61c1f236088a59.getBlock())
         && arg0_m4b61c1f236088a59.getValue(POWER) > 0
         && !arg1_m4b61c1f236088a59.getBlockTicks().hasScheduledTick(arg2_m4b61c1f236088a59, this)) {
         arg1_m4b61c1f236088a59.setBlock(arg2_m4b61c1f236088a59, arg0_m4b61c1f236088a59.setValue(POWER, 0), 18);
      }
   }

   @Override
   protected void onRemove(
      BlockState arg0_m5b18e455ce11c201,
      Level arg1_m5b18e455ce11c201,
      BlockPos arg2_m5b18e455ce11c201,
      BlockState arg3_m5b18e455ce11c201,
      boolean arg4_m5b18e455ce11c201
   ) {
      if (!arg0_m5b18e455ce11c201.is(arg3_m5b18e455ce11c201.getBlock())) {
         super.onRemove(arg0_m5b18e455ce11c201, arg1_m5b18e455ce11c201, arg2_m5b18e455ce11c201, arg3_m5b18e455ce11c201, arg4_m5b18e455ce11c201);
         if (getPhase(arg0_m5b18e455ce11c201) == SculkSensorPhase.ACTIVE) {
            updateNeighbours(arg1_m5b18e455ce11c201, arg2_m5b18e455ce11c201, arg0_m5b18e455ce11c201);
         }
      }
   }

   public static SculkSensorPhase getPhase(BlockState arg0_mea4f7c83ebb1bb98) {
      return arg0_mea4f7c83ebb1bb98.getValue(PHASE);
   }

   @Override
   protected int getAnalogOutputSignal(BlockState arg0_m46f17aa8447c4d68, Level arg1_m46f17aa8447c4d68, BlockPos arg2_m46f17aa8447c4d68) {
      if (arg1_m46f17aa8447c4d68.getBlockEntity(arg2_m46f17aa8447c4d68) instanceof SculkSensorBlockEntity local4_1_m46f17aa8447c4d68) {
         return getPhase(arg0_m46f17aa8447c4d68) == SculkSensorPhase.ACTIVE ? local4_1_m46f17aa8447c4d68.getLastVibrationFrequency() : 0;
      } else {
         return 0;
      }
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m43b635ec1fe58de1) {
      arg0_m43b635ec1fe58de1.add(PHASE, POWER, WATERLOGGED);
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_md5f6fc94596c3de4, PathComputationType arg1_md5f6fc94596c3de4) {
      return false;
   }

   @VisibleForTesting
   public int getActiveTicks() {
      return 30;
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_mf77206d82258c7c3, BlockGetter arg1_mf77206d82258c7c3, BlockPos arg2_mf77206d82258c7c3, CollisionContext arg3_mf77206d82258c7c3
   ) {
      return SHAPE;
   }

   @Override
   protected boolean useShapeForLightOcclusion(BlockState arg0_m7990534db5e4fea1) {
      return true;
   }

   @Override
   public int getDirectSignal(
      BlockState arg0_me102a61fc638ff18, BlockGetter arg1_me102a61fc638ff18, BlockPos arg2_me102a61fc638ff18, Direction arg3_me102a61fc638ff18
   ) {
      return arg3_me102a61fc638ff18 == Direction.UP
         ? arg0_me102a61fc638ff18.getSignal(arg1_me102a61fc638ff18, arg2_me102a61fc638ff18, arg3_me102a61fc638ff18)
         : 0;
   }

   @Override
   protected boolean isSignalSource(BlockState arg0_m6543a95f20d159a7) {
      return true;
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m0eb6b4370244c86b) {
      BlockPos local2_1_m0eb6b4370244c86b = arg0_m0eb6b4370244c86b.getClickedPos();
      FluidState local3_2_m0eb6b4370244c86b = arg0_m0eb6b4370244c86b.getLevel().getFluidState(local2_1_m0eb6b4370244c86b);
      return this.defaultBlockState().setValue(WATERLOGGED, local3_2_m0eb6b4370244c86b.getType() == Fluids.WATER);
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_md1ecd4ac41c67eb7,
      LevelReader arg1_md1ecd4ac41c67eb7,
      ScheduledTickAccess arg2_md1ecd4ac41c67eb7,
      BlockPos arg3_md1ecd4ac41c67eb7,
      Direction arg4_md1ecd4ac41c67eb7,
      BlockPos arg5_md1ecd4ac41c67eb7,
      BlockState arg6_md1ecd4ac41c67eb7,
      RandomSource arg7_md1ecd4ac41c67eb7
   ) {
      if (arg0_md1ecd4ac41c67eb7.getValue(WATERLOGGED)) {
         arg2_md1ecd4ac41c67eb7.scheduleTick(arg3_md1ecd4ac41c67eb7, Fluids.WATER, Fluids.WATER.getTickDelay(arg1_md1ecd4ac41c67eb7));
      }

      return super.updateShape(
         arg0_md1ecd4ac41c67eb7,
         arg1_md1ecd4ac41c67eb7,
         arg2_md1ecd4ac41c67eb7,
         arg3_md1ecd4ac41c67eb7,
         arg4_md1ecd4ac41c67eb7,
         arg5_md1ecd4ac41c67eb7,
         arg6_md1ecd4ac41c67eb7,
         arg7_md1ecd4ac41c67eb7
      );
   }

   @Override
   protected void tick(
      BlockState arg0_ma2ee682d734e0b0c, ServerLevel arg1_ma2ee682d734e0b0c, BlockPos arg2_ma2ee682d734e0b0c, RandomSource arg3_ma2ee682d734e0b0c
   ) {
      if (getPhase(arg0_ma2ee682d734e0b0c) != SculkSensorPhase.ACTIVE) {
         if (getPhase(arg0_ma2ee682d734e0b0c) == SculkSensorPhase.COOLDOWN) {
            arg1_ma2ee682d734e0b0c.setBlock(arg2_ma2ee682d734e0b0c, arg0_ma2ee682d734e0b0c.setValue(PHASE, SculkSensorPhase.INACTIVE), 3);
            if (!arg0_ma2ee682d734e0b0c.getValue(WATERLOGGED)) {
               arg1_ma2ee682d734e0b0c.playSound(
                  (Player)null,
                  arg2_ma2ee682d734e0b0c,
                  SoundEvents.SCULK_CLICKING_STOP,
                  SoundSource.BLOCKS,
                  1.0F,
                  arg1_ma2ee682d734e0b0c.random.nextFloat() * 0.2F + 0.8F
               );
            }
         }
      } else {
         deactivate(arg1_ma2ee682d734e0b0c, arg2_ma2ee682d734e0b0c, arg0_ma2ee682d734e0b0c);
      }
   }

   public static void deactivate(Level arg0_m05c063266e663e19, BlockPos arg1_m05c063266e663e19, BlockState arg2_m05c063266e663e19) {
      arg0_m05c063266e663e19.setBlock(arg1_m05c063266e663e19, arg2_m05c063266e663e19.setValue(PHASE, SculkSensorPhase.COOLDOWN).setValue(POWER, 0), 3);
      arg0_m05c063266e663e19.scheduleTick(arg1_m05c063266e663e19, arg2_m05c063266e663e19.getBlock(), 10);
      updateNeighbours(arg0_m05c063266e663e19, arg1_m05c063266e663e19, arg2_m05c063266e663e19);
   }

   @Override
   public void animateTick(
      BlockState arg0_m7818729f0183b3cf, Level arg1_m7818729f0183b3cf, BlockPos arg2_m7818729f0183b3cf, RandomSource arg3_m7818729f0183b3cf
   ) {
      if (getPhase(arg0_m7818729f0183b3cf) == SculkSensorPhase.ACTIVE) {
         Direction local5_1_m7818729f0183b3cf = Direction.getRandom(arg3_m7818729f0183b3cf);
         if (local5_1_m7818729f0183b3cf != Direction.UP && local5_1_m7818729f0183b3cf != Direction.DOWN) {
            double local6_4_m7818729f0183b3cf = arg2_m7818729f0183b3cf.getX()
               + 0.5
               + (local5_1_m7818729f0183b3cf.getStepX() == 0 ? 0.5 - arg3_m7818729f0183b3cf.nextDouble() : local5_1_m7818729f0183b3cf.getStepX() * 0.6);
            double local8_5_m7818729f0183b3cf = arg2_m7818729f0183b3cf.getY() + 0.25;
            double local10_8_m7818729f0183b3cf = arg2_m7818729f0183b3cf.getZ()
               + 0.5
               + (local5_1_m7818729f0183b3cf.getStepZ() == 0 ? 0.5 - arg3_m7818729f0183b3cf.nextDouble() : local5_1_m7818729f0183b3cf.getStepZ() * 0.6);
            double local12_9_m7818729f0183b3cf = arg3_m7818729f0183b3cf.nextFloat() * 0.04;
            arg1_m7818729f0183b3cf.addParticle(
               DustColorTransitionOptions.SCULK_TO_REDSTONE,
               local6_4_m7818729f0183b3cf,
               local8_5_m7818729f0183b3cf,
               local10_8_m7818729f0183b3cf,
               0.0,
               local12_9_m7818729f0183b3cf,
               0.0
            );
         }
      }
   }

   public SculkSensorBlock(BlockBehaviour.Properties arg0_m258085e0342f9bde) {
      super(arg0_m258085e0342f9bde);
      this.registerDefaultState(this.stateDefinition.any().setValue(PHASE, SculkSensorPhase.INACTIVE).setValue(POWER, 0).setValue(WATERLOGGED, false));
   }

   @Override
   protected int getSignal(
      BlockState arg0_m2f313eadd133c222, BlockGetter arg1_m2f313eadd133c222, BlockPos arg2_m2f313eadd133c222, Direction arg3_m2f313eadd133c222
   ) {
      return arg0_m2f313eadd133c222.getValue(POWER);
   }

   @Nullable
   @Override
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
      Level arg0_m2782726d16e12c8e, BlockState arg1_m2782726d16e12c8e, BlockEntityType<T> arg2_m2782726d16e12c8e
   ) {
      return !arg0_m2782726d16e12c8e.isClientSide
         ? createTickerHelper(
            arg2_m2782726d16e12c8e,
            BlockEntityType.SCULK_SENSOR,
            (arg0_m1f726e97c5a3e727, arg1_m1f726e97c5a3e727, arg2_m1f726e97c5a3e727, arg3_m1f726e97c5a3e727) -> VibrationSystem.Ticker.tick(
               arg0_m1f726e97c5a3e727, arg3_m1f726e97c5a3e727.getVibrationData(), arg3_m1f726e97c5a3e727.getVibrationUser()
            )
         )
         : null;
   }

   @Override
   public MapCodec<? extends SculkSensorBlock> codec() {
      return CODEC;
   }
}
