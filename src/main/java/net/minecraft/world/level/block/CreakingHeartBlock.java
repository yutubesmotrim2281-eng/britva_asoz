package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import java.util.function.BiConsumer;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.CreakingHeartBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;

public class CreakingHeartBlock extends BaseEntityBlock {
   public static final MapCodec<CreakingHeartBlock> CODEC = simpleCodec(CreakingHeartBlock::new);
   public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.AXIS;
   public static final BooleanProperty ACTIVE = BlockStateProperties.ACTIVE;
   public static final BooleanProperty NATURAL = BlockStateProperties.NATURAL;

   private static BlockState updateState(BlockState arg0_m6e3a5866808cc2a6, LevelReader arg1_m6e3a5866808cc2a6, BlockPos arg2_m6e3a5866808cc2a6) {
      boolean local3_1_m6e3a5866808cc2a6 = hasRequiredLogs(arg0_m6e3a5866808cc2a6, arg1_m6e3a5866808cc2a6, arg2_m6e3a5866808cc2a6);
      boolean local4_4_m6e3a5866808cc2a6 = !arg0_m6e3a5866808cc2a6.getValue(ACTIVE);
      return local3_1_m6e3a5866808cc2a6 && local4_4_m6e3a5866808cc2a6 ? arg0_m6e3a5866808cc2a6.setValue(ACTIVE, true) : arg0_m6e3a5866808cc2a6;
   }

   @Override
   public void animateTick(
      BlockState arg0_m52d81e3567057c3e, Level arg1_m52d81e3567057c3e, BlockPos arg2_m52d81e3567057c3e, RandomSource arg3_m52d81e3567057c3e
   ) {
      if (isNaturalNight(arg1_m52d81e3567057c3e)
         && arg0_m52d81e3567057c3e.getValue(ACTIVE)
         && arg3_m52d81e3567057c3e.nextInt(16) == 0
         && isSurroundedByLogs(arg1_m52d81e3567057c3e, arg2_m52d81e3567057c3e)) {
         arg1_m52d81e3567057c3e.playLocalSound(
            arg2_m52d81e3567057c3e.getX(),
            arg2_m52d81e3567057c3e.getY(),
            arg2_m52d81e3567057c3e.getZ(),
            SoundEvents.CREAKING_HEART_IDLE,
            SoundSource.BLOCKS,
            1.0F,
            1.0F,
            false
         );
      }
   }

   @Override
   protected int getAnalogOutputSignal(BlockState arg0_mf96a2114c56d94c6, Level arg1_mf96a2114c56d94c6, BlockPos arg2_mf96a2114c56d94c6) {
      if (!arg0_mf96a2114c56d94c6.getValue(ACTIVE)) {
         return 0;
      } else {
         return arg1_mf96a2114c56d94c6.getBlockEntity(arg2_mf96a2114c56d94c6) instanceof CreakingHeartBlockEntity local4_2_mf96a2114c56d94c6
            ? local4_2_mf96a2114c56d94c6.getAnalogOutputSignal()
            : 0;
      }
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m2a95510156af7de2) {
      arg0_m2a95510156af7de2.add(AXIS, ACTIVE, NATURAL);
   }

   @Override
   protected void onExplosionHit(
      BlockState arg0_mdd6e7c546e3eb9e8,
      ServerLevel arg1_mdd6e7c546e3eb9e8,
      BlockPos arg2_mdd6e7c546e3eb9e8,
      Explosion arg3_mdd6e7c546e3eb9e8,
      BiConsumer<ItemStack, BlockPos> arg4_mdd6e7c546e3eb9e8
   ) {
      if (arg1_mdd6e7c546e3eb9e8.getBlockEntity(arg2_mdd6e7c546e3eb9e8) instanceof CreakingHeartBlockEntity local6_1_mdd6e7c546e3eb9e8
         && arg3_mdd6e7c546e3eb9e8 instanceof ServerExplosion local7_2_mdd6e7c546e3eb9e8
         && arg3_mdd6e7c546e3eb9e8.getBlockInteraction().shouldAffectBlocklikeEntities()) {
         local6_1_mdd6e7c546e3eb9e8.removeProtector(local7_2_mdd6e7c546e3eb9e8.getDamageSource());
         if (arg3_mdd6e7c546e3eb9e8.getIndirectSourceEntity() instanceof Player local8_3_mdd6e7c546e3eb9e8
            && arg3_mdd6e7c546e3eb9e8.getBlockInteraction().shouldAffectBlocklikeEntities()) {
            this.tryAwardExperience(local8_3_mdd6e7c546e3eb9e8, arg0_mdd6e7c546e3eb9e8, arg1_mdd6e7c546e3eb9e8, arg2_mdd6e7c546e3eb9e8);
         }
      }

      super.onExplosionHit(arg0_mdd6e7c546e3eb9e8, arg1_mdd6e7c546e3eb9e8, arg2_mdd6e7c546e3eb9e8, arg3_mdd6e7c546e3eb9e8, arg4_mdd6e7c546e3eb9e8);
   }

   private static boolean isSurroundedByLogs(LevelAccessor arg0_m4448a816ba8a74ef, BlockPos arg1_m4448a816ba8a74ef) {
      for (Direction local5_2_m4448a816ba8a74ef : Direction.values()) {
         BlockPos local6_3_m4448a816ba8a74ef = arg1_m4448a816ba8a74ef.relative(local5_2_m4448a816ba8a74ef);
         BlockState local7_4_m4448a816ba8a74ef = arg0_m4448a816ba8a74ef.getBlockState(local6_3_m4448a816ba8a74ef);
         if (!local7_4_m4448a816ba8a74ef.is(BlockTags.PALE_OAK_LOGS)) {
            return false;
         }
      }

      return true;
   }

   public static boolean isNaturalNight(Level arg0_mce0d3442054aeb53) {
      return arg0_mce0d3442054aeb53.dimensionType().natural() && arg0_mce0d3442054aeb53.isNight();
   }

   @Override
   protected boolean hasAnalogOutputSignal(BlockState arg0_m1fb3c2201bd2acb0) {
      return true;
   }

   @Override
   protected BlockState rotate(BlockState arg0_m2fefcb536eebf7c5, Rotation arg1_m2fefcb536eebf7c5) {
      return RotatedPillarBlock.rotatePillar(arg0_m2fefcb536eebf7c5, arg1_m2fefcb536eebf7c5);
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_mf0c52ad3bd224372) {
      return updateState(
         this.defaultBlockState().setValue(AXIS, arg0_mf0c52ad3bd224372.getClickedFace().getAxis()),
         arg0_mf0c52ad3bd224372.getLevel(),
         arg0_mf0c52ad3bd224372.getClickedPos()
      );
   }

   public static boolean hasRequiredLogs(BlockState arg0_m3179eaa5b95c73e8, LevelReader arg1_m3179eaa5b95c73e8, BlockPos arg2_m3179eaa5b95c73e8) {
      Direction.Axis local3_1_m3179eaa5b95c73e8 = arg0_m3179eaa5b95c73e8.getValue(AXIS);

      for (Direction local7_3_m3179eaa5b95c73e8 : local3_1_m3179eaa5b95c73e8.getDirections()) {
         BlockState local8_4_m3179eaa5b95c73e8 = arg1_m3179eaa5b95c73e8.getBlockState(arg2_m3179eaa5b95c73e8.relative(local7_3_m3179eaa5b95c73e8));
         if (!local8_4_m3179eaa5b95c73e8.is(BlockTags.PALE_OAK_LOGS) || local8_4_m3179eaa5b95c73e8.getValue(AXIS) != local3_1_m3179eaa5b95c73e8) {
            return false;
         }
      }

      return true;
   }

   private void tryAwardExperience(
      Player arg0_md14a611ff0ef62a0, BlockState arg1_md14a611ff0ef62a0, Level arg2_md14a611ff0ef62a0, BlockPos arg3_md14a611ff0ef62a0
   ) {
      if (!arg0_md14a611ff0ef62a0.isCreative()
         && !arg0_md14a611ff0ef62a0.isSpectator()
         && arg1_md14a611ff0ef62a0.getValue(NATURAL)
         && arg2_md14a611ff0ef62a0 instanceof ServerLevel local5_1_md14a611ff0ef62a0) {
         this.popExperience(local5_1_md14a611ff0ef62a0, arg3_md14a611ff0ef62a0, arg2_md14a611ff0ef62a0.random.nextIntBetweenInclusive(20, 24));
      }
   }

   @Override
   public BlockState playerWillDestroy(
      Level arg0_m6ac4f9432d2f4a75, BlockPos arg1_m6ac4f9432d2f4a75, BlockState arg2_m6ac4f9432d2f4a75, Player arg3_m6ac4f9432d2f4a75
   ) {
      if (arg0_m6ac4f9432d2f4a75.getBlockEntity(arg1_m6ac4f9432d2f4a75) instanceof CreakingHeartBlockEntity local5_1_m6ac4f9432d2f4a75) {
         local5_1_m6ac4f9432d2f4a75.removeProtector(arg3_m6ac4f9432d2f4a75.damageSources().playerAttack(arg3_m6ac4f9432d2f4a75));
         this.tryAwardExperience(arg3_m6ac4f9432d2f4a75, arg2_m6ac4f9432d2f4a75, arg0_m6ac4f9432d2f4a75, arg1_m6ac4f9432d2f4a75);
      }

      return super.playerWillDestroy(arg0_m6ac4f9432d2f4a75, arg1_m6ac4f9432d2f4a75, arg2_m6ac4f9432d2f4a75, arg3_m6ac4f9432d2f4a75);
   }

   @Override
   protected void onRemove(
      BlockState arg0_maa9227bbde4e0c8a,
      Level arg1_maa9227bbde4e0c8a,
      BlockPos arg2_maa9227bbde4e0c8a,
      BlockState arg3_maa9227bbde4e0c8a,
      boolean arg4_maa9227bbde4e0c8a
   ) {
      if (arg1_maa9227bbde4e0c8a.getBlockEntity(arg2_maa9227bbde4e0c8a) instanceof CreakingHeartBlockEntity local6_1_maa9227bbde4e0c8a) {
         local6_1_maa9227bbde4e0c8a.removeProtector(null);
      }

      super.onRemove(arg0_maa9227bbde4e0c8a, arg1_maa9227bbde4e0c8a, arg2_maa9227bbde4e0c8a, arg3_maa9227bbde4e0c8a, arg4_maa9227bbde4e0c8a);
   }

   protected CreakingHeartBlock(BlockBehaviour.Properties arg0_m198662c1393768bb) {
      super(arg0_m198662c1393768bb);
      this.registerDefaultState(this.defaultBlockState().setValue(AXIS, Direction.Axis.Y).setValue(ACTIVE, false).setValue(NATURAL, false));
   }

   @Nullable
   @Override
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
      Level arg0_m5dc71819644bcdbb, BlockState arg1_m5dc71819644bcdbb, BlockEntityType<T> arg2_m5dc71819644bcdbb
   ) {
      if (arg0_m5dc71819644bcdbb.isClientSide) {
         return null;
      } else {
         return arg1_m5dc71819644bcdbb.getValue(ACTIVE)
            ? createTickerHelper(arg2_m5dc71819644bcdbb, BlockEntityType.CREAKING_HEART, CreakingHeartBlockEntity::serverTick)
            : null;
      }
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_m0fe3a952dbe84074,
      LevelReader arg1_m0fe3a952dbe84074,
      ScheduledTickAccess arg2_m0fe3a952dbe84074,
      BlockPos arg3_m0fe3a952dbe84074,
      Direction arg4_m0fe3a952dbe84074,
      BlockPos arg5_m0fe3a952dbe84074,
      BlockState arg6_m0fe3a952dbe84074,
      RandomSource arg7_m0fe3a952dbe84074
   ) {
      BlockState local9_1_m0fe3a952dbe84074 = super.updateShape(
         arg0_m0fe3a952dbe84074,
         arg1_m0fe3a952dbe84074,
         arg2_m0fe3a952dbe84074,
         arg3_m0fe3a952dbe84074,
         arg4_m0fe3a952dbe84074,
         arg5_m0fe3a952dbe84074,
         arg6_m0fe3a952dbe84074,
         arg7_m0fe3a952dbe84074
      );
      return updateState(local9_1_m0fe3a952dbe84074, arg1_m0fe3a952dbe84074, arg3_m0fe3a952dbe84074);
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos arg0_m914f80873e85fc47, BlockState arg1_m914f80873e85fc47) {
      return new CreakingHeartBlockEntity(arg0_m914f80873e85fc47, arg1_m914f80873e85fc47);
   }

   @Override
   public MapCodec<CreakingHeartBlock> codec() {
      return CODEC;
   }
}
