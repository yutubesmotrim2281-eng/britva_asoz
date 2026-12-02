package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class BasePressurePlateBlock extends Block {
   protected static final VoxelShape PRESSED_AABB = Block.box(1.0, 0.0, 1.0, 15.0, 0.5, 15.0);
   protected static final VoxelShape AABB = Block.box(1.0, 0.0, 1.0, 15.0, 1.0, 15.0);
   protected static final AABB TOUCH_AABB = new AABB(0.0625, 0.0, 0.0625, 0.9375, 0.25, 0.9375);
   protected final BlockSetType type;

   protected abstract int getSignalStrength(Level var1, BlockPos var2);

   @Override
   protected abstract MapCodec<? extends BasePressurePlateBlock> codec();

   @Override
   protected int getSignal(
      BlockState arg0_md9146469bb9ac563, BlockGetter arg1_md9146469bb9ac563, BlockPos arg2_md9146469bb9ac563, Direction arg3_md9146469bb9ac563
   ) {
      return this.getSignalForState(arg0_md9146469bb9ac563);
   }

   @Override
   protected boolean isSignalSource(BlockState arg0_m17a3a4008806fcc1) {
      return true;
   }

   @Override
   protected int getDirectSignal(
      BlockState arg0_mb2400c52a889c866, BlockGetter arg1_mb2400c52a889c866, BlockPos arg2_mb2400c52a889c866, Direction arg3_mb2400c52a889c866
   ) {
      return arg3_mb2400c52a889c866 == Direction.UP ? this.getSignalForState(arg0_mb2400c52a889c866) : 0;
   }

   @Override
   protected void tick(
      BlockState arg0_m9e55971b36f7a740, ServerLevel arg1_m9e55971b36f7a740, BlockPos arg2_m9e55971b36f7a740, RandomSource arg3_m9e55971b36f7a740
   ) {
      int local5_1_m9e55971b36f7a740 = this.getSignalForState(arg0_m9e55971b36f7a740);
      if (local5_1_m9e55971b36f7a740 > 0) {
         this.checkPressed(null, arg1_m9e55971b36f7a740, arg2_m9e55971b36f7a740, arg0_m9e55971b36f7a740, local5_1_m9e55971b36f7a740);
      }
   }

   protected void updateNeighbours(Level arg0_me87bad4672c2085c, BlockPos arg1_me87bad4672c2085c) {
      arg0_me87bad4672c2085c.updateNeighborsAt(arg1_me87bad4672c2085c, this);
      arg0_me87bad4672c2085c.updateNeighborsAt(arg1_me87bad4672c2085c.below(), this);
   }

   protected static int getEntityCount(Level arg0_m9c89da9c6abb53d5, AABB arg1_m9c89da9c6abb53d5, Class<? extends Entity> arg2_m9c89da9c6abb53d5) {
      return arg0_m9c89da9c6abb53d5.getEntitiesOfClass(
            arg2_m9c89da9c6abb53d5,
            arg1_m9c89da9c6abb53d5,
            EntitySelector.NO_SPECTATORS.and(arg0_m1336b9a090300f36 -> !arg0_m1336b9a090300f36.isIgnoringBlockTriggers())
         )
         .size();
   }

   @Override
   protected boolean canSurvive(BlockState arg0_m67c193a7223769d4, LevelReader arg1_m67c193a7223769d4, BlockPos arg2_m67c193a7223769d4) {
      BlockPos local4_1_m67c193a7223769d4 = arg2_m67c193a7223769d4.below();
      return canSupportRigidBlock(arg1_m67c193a7223769d4, local4_1_m67c193a7223769d4)
         || canSupportCenter(arg1_m67c193a7223769d4, local4_1_m67c193a7223769d4, Direction.UP);
   }

   protected int getPressedTime() {
      return 20;
   }

   protected abstract BlockState setSignalForState(BlockState var1, int var2);

   @Override
   protected BlockState updateShape(
      BlockState arg0_m71cd7c82b7d05d52,
      LevelReader arg1_m71cd7c82b7d05d52,
      ScheduledTickAccess arg2_m71cd7c82b7d05d52,
      BlockPos arg3_m71cd7c82b7d05d52,
      Direction arg4_m71cd7c82b7d05d52,
      BlockPos arg5_m71cd7c82b7d05d52,
      BlockState arg6_m71cd7c82b7d05d52,
      RandomSource arg7_m71cd7c82b7d05d52
   ) {
      return arg4_m71cd7c82b7d05d52 == Direction.DOWN && !arg0_m71cd7c82b7d05d52.canSurvive(arg1_m71cd7c82b7d05d52, arg3_m71cd7c82b7d05d52)
         ? Blocks.AIR.defaultBlockState()
         : super.updateShape(
            arg0_m71cd7c82b7d05d52,
            arg1_m71cd7c82b7d05d52,
            arg2_m71cd7c82b7d05d52,
            arg3_m71cd7c82b7d05d52,
            arg4_m71cd7c82b7d05d52,
            arg5_m71cd7c82b7d05d52,
            arg6_m71cd7c82b7d05d52,
            arg7_m71cd7c82b7d05d52
         );
   }

   @Override
   protected void entityInside(BlockState arg0_m38bcad15e4289597, Level arg1_m38bcad15e4289597, BlockPos arg2_m38bcad15e4289597, Entity arg3_m38bcad15e4289597) {
      if (!arg1_m38bcad15e4289597.isClientSide) {
         int local5_1_m38bcad15e4289597 = this.getSignalForState(arg0_m38bcad15e4289597);
         if (local5_1_m38bcad15e4289597 == 0) {
            this.checkPressed(arg3_m38bcad15e4289597, arg1_m38bcad15e4289597, arg2_m38bcad15e4289597, arg0_m38bcad15e4289597, local5_1_m38bcad15e4289597);
         }
      }
   }

   private void checkPressed(
      @Nullable Entity arg0_m2f48fc4283951410,
      Level arg1_m2f48fc4283951410,
      BlockPos arg2_m2f48fc4283951410,
      BlockState arg3_m2f48fc4283951410,
      int arg4_m2f48fc4283951410
   ) {
      int local6_1_m2f48fc4283951410 = this.getSignalStrength(arg1_m2f48fc4283951410, arg2_m2f48fc4283951410);
      boolean local7_4_m2f48fc4283951410 = arg4_m2f48fc4283951410 > 0;
      boolean local8_7_m2f48fc4283951410 = local6_1_m2f48fc4283951410 > 0;
      if (arg4_m2f48fc4283951410 != local6_1_m2f48fc4283951410) {
         BlockState local9_8_m2f48fc4283951410 = this.setSignalForState(arg3_m2f48fc4283951410, local6_1_m2f48fc4283951410);
         arg1_m2f48fc4283951410.setBlock(arg2_m2f48fc4283951410, local9_8_m2f48fc4283951410, 2);
         this.updateNeighbours(arg1_m2f48fc4283951410, arg2_m2f48fc4283951410);
         arg1_m2f48fc4283951410.setBlocksDirty(arg2_m2f48fc4283951410, arg3_m2f48fc4283951410, local9_8_m2f48fc4283951410);
      }

      if (!local8_7_m2f48fc4283951410 && local7_4_m2f48fc4283951410) {
         arg1_m2f48fc4283951410.playSound(null, arg2_m2f48fc4283951410, this.type.pressurePlateClickOff(), SoundSource.BLOCKS);
         arg1_m2f48fc4283951410.gameEvent(arg0_m2f48fc4283951410, GameEvent.BLOCK_DEACTIVATE, arg2_m2f48fc4283951410);
      } else if (local8_7_m2f48fc4283951410 && !local7_4_m2f48fc4283951410) {
         arg1_m2f48fc4283951410.playSound(null, arg2_m2f48fc4283951410, this.type.pressurePlateClickOn(), SoundSource.BLOCKS);
         arg1_m2f48fc4283951410.gameEvent(arg0_m2f48fc4283951410, GameEvent.BLOCK_ACTIVATE, arg2_m2f48fc4283951410);
      }

      if (local8_7_m2f48fc4283951410) {
         arg1_m2f48fc4283951410.scheduleTick(new BlockPos(arg2_m2f48fc4283951410), this, this.getPressedTime());
      }
   }

   protected abstract int getSignalForState(BlockState var1);

   @Override
   protected void onRemove(
      BlockState arg0_m08a1c2b40e51e143,
      Level arg1_m08a1c2b40e51e143,
      BlockPos arg2_m08a1c2b40e51e143,
      BlockState arg3_m08a1c2b40e51e143,
      boolean arg4_m08a1c2b40e51e143
   ) {
      if (!arg4_m08a1c2b40e51e143 && !arg0_m08a1c2b40e51e143.is(arg3_m08a1c2b40e51e143.getBlock())) {
         if (this.getSignalForState(arg0_m08a1c2b40e51e143) > 0) {
            this.updateNeighbours(arg1_m08a1c2b40e51e143, arg2_m08a1c2b40e51e143);
         }

         super.onRemove(arg0_m08a1c2b40e51e143, arg1_m08a1c2b40e51e143, arg2_m08a1c2b40e51e143, arg3_m08a1c2b40e51e143, arg4_m08a1c2b40e51e143);
      }
   }

   @Override
   public boolean isPossibleToRespawnInThis(BlockState arg0_m69edb2a560df32de) {
      return true;
   }

   protected BasePressurePlateBlock(BlockBehaviour.Properties arg0_m617cbd84c836c373, BlockSetType arg1_m617cbd84c836c373) {
      super(arg0_m617cbd84c836c373.sound(arg1_m617cbd84c836c373.soundType()));
      this.type = arg1_m617cbd84c836c373;
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m800e31bfd6f5da99, BlockGetter arg1_m800e31bfd6f5da99, BlockPos arg2_m800e31bfd6f5da99, CollisionContext arg3_m800e31bfd6f5da99
   ) {
      return this.getSignalForState(arg0_m800e31bfd6f5da99) > 0 ? PRESSED_AABB : AABB;
   }
}
