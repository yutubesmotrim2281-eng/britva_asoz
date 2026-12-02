package net.minecraft.world.level.block;

import com.google.common.collect.Lists;
import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.world.level.redstone.Orientation;

public class RedstoneTorchBlock extends BaseTorchBlock {
   public static final MapCodec<RedstoneTorchBlock> CODEC = simpleCodec(RedstoneTorchBlock::new);
   public static final BooleanProperty LIT = BlockStateProperties.LIT;
   private static final Map<BlockGetter, List<RedstoneTorchBlock.Toggle>> RECENT_TOGGLES = new WeakHashMap<>();
   public static final int RECENT_TOGGLE_TIMER = 60;
   public static final int MAX_RECENT_TOGGLES = 8;
   public static final int RESTART_DELAY = 160;
   private static final int TOGGLE_DELAY = 2;

   protected boolean hasNeighborSignal(Level arg0_m75d5bee25990a35b, BlockPos arg1_m75d5bee25990a35b, BlockState arg2_m75d5bee25990a35b) {
      return arg0_m75d5bee25990a35b.hasSignal(arg1_m75d5bee25990a35b.below(), Direction.DOWN);
   }

   protected RedstoneTorchBlock(BlockBehaviour.Properties arg0_mced31a797246c693) {
      super(arg0_mced31a797246c693);
      this.registerDefaultState(this.stateDefinition.any().setValue(LIT, true));
   }

   @Override
   protected void onRemove(
      BlockState arg0_mdf9d63c58265a94c,
      Level arg1_mdf9d63c58265a94c,
      BlockPos arg2_mdf9d63c58265a94c,
      BlockState arg3_mdf9d63c58265a94c,
      boolean arg4_mdf9d63c58265a94c
   ) {
      if (!arg4_mdf9d63c58265a94c) {
         this.notifyNeighbors(arg1_mdf9d63c58265a94c, arg2_mdf9d63c58265a94c, arg0_mdf9d63c58265a94c);
      }
   }

   @Nullable
   protected Orientation randomOrientation(Level arg0_mab67b3b337a0f60f, BlockState arg1_mab67b3b337a0f60f) {
      return ExperimentalRedstoneUtils.initialOrientation(arg0_mab67b3b337a0f60f, null, Direction.UP);
   }

   @Override
   public void animateTick(
      BlockState arg0_mb6eecb082b4db958, Level arg1_mb6eecb082b4db958, BlockPos arg2_mb6eecb082b4db958, RandomSource arg3_mb6eecb082b4db958
   ) {
      if (arg0_mb6eecb082b4db958.getValue(LIT)) {
         double local5_1_mb6eecb082b4db958 = arg2_mb6eecb082b4db958.getX() + 0.5 + (arg3_mb6eecb082b4db958.nextDouble() - 0.5) * 0.2;
         double local7_2_mb6eecb082b4db958 = arg2_mb6eecb082b4db958.getY() + 0.7 + (arg3_mb6eecb082b4db958.nextDouble() - 0.5) * 0.2;
         double local9_3_mb6eecb082b4db958 = arg2_mb6eecb082b4db958.getZ() + 0.5 + (arg3_mb6eecb082b4db958.nextDouble() - 0.5) * 0.2;
         arg1_mb6eecb082b4db958.addParticle(
            DustParticleOptions.REDSTONE, local5_1_mb6eecb082b4db958, local7_2_mb6eecb082b4db958, local9_3_mb6eecb082b4db958, 0.0, 0.0, 0.0
         );
      }
   }

   @Override
   protected void tick(
      BlockState arg0_mf8fc8d51d4a58240, ServerLevel arg1_mf8fc8d51d4a58240, BlockPos arg2_mf8fc8d51d4a58240, RandomSource arg3_mf8fc8d51d4a58240
   ) {
      boolean local5_1_mf8fc8d51d4a58240 = this.hasNeighborSignal(arg1_mf8fc8d51d4a58240, arg2_mf8fc8d51d4a58240, arg0_mf8fc8d51d4a58240);
      List<RedstoneTorchBlock.Toggle> local6_2_mf8fc8d51d4a58240 = RECENT_TOGGLES.get(arg1_mf8fc8d51d4a58240);

      while (
         local6_2_mf8fc8d51d4a58240 != null
            && !local6_2_mf8fc8d51d4a58240.isEmpty()
            && arg1_mf8fc8d51d4a58240.getGameTime() - local6_2_mf8fc8d51d4a58240.get(0).when > 60L
      ) {
         local6_2_mf8fc8d51d4a58240.remove(0);
      }

      if (arg0_mf8fc8d51d4a58240.getValue(LIT)) {
         if (local5_1_mf8fc8d51d4a58240) {
            arg1_mf8fc8d51d4a58240.setBlock(arg2_mf8fc8d51d4a58240, arg0_mf8fc8d51d4a58240.setValue(LIT, false), 3);
            if (isToggledTooFrequently(arg1_mf8fc8d51d4a58240, arg2_mf8fc8d51d4a58240, true)) {
               arg1_mf8fc8d51d4a58240.levelEvent(1502, arg2_mf8fc8d51d4a58240, 0);
               arg1_mf8fc8d51d4a58240.scheduleTick(arg2_mf8fc8d51d4a58240, arg1_mf8fc8d51d4a58240.getBlockState(arg2_mf8fc8d51d4a58240).getBlock(), 160);
            }
         }
      } else if (!local5_1_mf8fc8d51d4a58240 && !isToggledTooFrequently(arg1_mf8fc8d51d4a58240, arg2_mf8fc8d51d4a58240, false)) {
         arg1_mf8fc8d51d4a58240.setBlock(arg2_mf8fc8d51d4a58240, arg0_mf8fc8d51d4a58240.setValue(LIT, true), 3);
      }
   }

   @Override
   protected void onPlace(
      BlockState arg0_m046a8b74e18b54e0,
      Level arg1_m046a8b74e18b54e0,
      BlockPos arg2_m046a8b74e18b54e0,
      BlockState arg3_m046a8b74e18b54e0,
      boolean arg4_m046a8b74e18b54e0
   ) {
      this.notifyNeighbors(arg1_m046a8b74e18b54e0, arg2_m046a8b74e18b54e0, arg0_m046a8b74e18b54e0);
   }

   @Override
   protected void neighborChanged(
      BlockState arg0_m55509b96cef5baf0,
      Level arg1_m55509b96cef5baf0,
      BlockPos arg2_m55509b96cef5baf0,
      Block arg3_m55509b96cef5baf0,
      @Nullable Orientation arg4_m55509b96cef5baf0,
      boolean arg5_m55509b96cef5baf0
   ) {
      if (arg0_m55509b96cef5baf0.getValue(LIT) == this.hasNeighborSignal(arg1_m55509b96cef5baf0, arg2_m55509b96cef5baf0, arg0_m55509b96cef5baf0)
         && !arg1_m55509b96cef5baf0.getBlockTicks().willTickThisTick(arg2_m55509b96cef5baf0, this)) {
         arg1_m55509b96cef5baf0.scheduleTick(arg2_m55509b96cef5baf0, this, 2);
      }
   }

   @Override
   protected int getDirectSignal(
      BlockState arg0_m66c27b0f2529fd52, BlockGetter arg1_m66c27b0f2529fd52, BlockPos arg2_m66c27b0f2529fd52, Direction arg3_m66c27b0f2529fd52
   ) {
      return arg3_m66c27b0f2529fd52 == Direction.DOWN
         ? arg0_m66c27b0f2529fd52.getSignal(arg1_m66c27b0f2529fd52, arg2_m66c27b0f2529fd52, arg3_m66c27b0f2529fd52)
         : 0;
   }

   private void notifyNeighbors(Level arg0_mccc88af361229c2a, BlockPos arg1_mccc88af361229c2a, BlockState arg2_mccc88af361229c2a) {
      Orientation local4_1_mccc88af361229c2a = this.randomOrientation(arg0_mccc88af361229c2a, arg2_mccc88af361229c2a);

      for (Direction local8_3_mccc88af361229c2a : Direction.values()) {
         arg0_mccc88af361229c2a.updateNeighborsAt(
            arg1_mccc88af361229c2a.relative(local8_3_mccc88af361229c2a),
            this,
            ExperimentalRedstoneUtils.withFront(local4_1_mccc88af361229c2a, local8_3_mccc88af361229c2a)
         );
      }
   }

   private static boolean isToggledTooFrequently(Level arg0_m3e0ffc46cdefcc16, BlockPos arg1_m3e0ffc46cdefcc16, boolean arg2_m3e0ffc46cdefcc16) {
      List<RedstoneTorchBlock.Toggle> local3_1_m3e0ffc46cdefcc16 = RECENT_TOGGLES.computeIfAbsent(
         arg0_m3e0ffc46cdefcc16, arg0_m50f657d04c623854 -> Lists.newArrayList()
      );
      if (arg2_m3e0ffc46cdefcc16) {
         local3_1_m3e0ffc46cdefcc16.add(new RedstoneTorchBlock.Toggle(arg1_m3e0ffc46cdefcc16.immutable(), arg0_m3e0ffc46cdefcc16.getGameTime()));
      }

      int local4_3_m3e0ffc46cdefcc16 = 0;

      for (RedstoneTorchBlock.Toggle local6_5_m3e0ffc46cdefcc16 : local3_1_m3e0ffc46cdefcc16) {
         if (local6_5_m3e0ffc46cdefcc16.pos.equals(arg1_m3e0ffc46cdefcc16)) {
            if (++local4_3_m3e0ffc46cdefcc16 >= 8) {
               return true;
            }
         }
      }

      return false;
   }

   @Override
   public MapCodec<? extends RedstoneTorchBlock> codec() {
      return CODEC;
   }

   @Override
   protected boolean isSignalSource(BlockState arg0_mc57a2c24096c1fab) {
      return true;
   }

   @Override
   protected int getSignal(
      BlockState arg0_m57deb661ddde81b8, BlockGetter arg1_m57deb661ddde81b8, BlockPos arg2_m57deb661ddde81b8, Direction arg3_m57deb661ddde81b8
   ) {
      return arg0_m57deb661ddde81b8.getValue(LIT) && Direction.UP != arg3_m57deb661ddde81b8 ? 15 : 0;
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_mc33e5c7a9b487354) {
      arg0_mc33e5c7a9b487354.add(LIT);
   }

   public static class Toggle {
      final BlockPos pos;
      final long when;

      public Toggle(BlockPos arg0_m37918a12409e5ae2, long arg1_m37918a12409e5ae2) {
         this.pos = arg0_m37918a12409e5ae2;
         this.when = arg1_m37918a12409e5ae2;
      }
   }
}
