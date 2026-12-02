package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.SculkShriekerBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SculkShriekerBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {
   public static final MapCodec<SculkShriekerBlock> CODEC = simpleCodec(SculkShriekerBlock::new);
   public static final BooleanProperty SHRIEKING = BlockStateProperties.SHRIEKING;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   public static final BooleanProperty CAN_SUMMON = BlockStateProperties.CAN_SUMMON;
   protected static final VoxelShape COLLIDER = Block.box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0);
   public static final double TOP_Y = COLLIDER.max(Direction.Axis.Y);

   @Override
   protected VoxelShape getCollisionShape(
      BlockState arg0_m09bd4f0d59644c23, BlockGetter arg1_m09bd4f0d59644c23, BlockPos arg2_m09bd4f0d59644c23, CollisionContext arg3_m09bd4f0d59644c23
   ) {
      return COLLIDER;
   }

   public SculkShriekerBlock(BlockBehaviour.Properties arg0_md3eda35ea97ee117) {
      super(arg0_md3eda35ea97ee117);
      this.registerDefaultState(this.stateDefinition.any().setValue(SHRIEKING, false).setValue(WATERLOGGED, false).setValue(CAN_SUMMON, false));
   }

   @Override
   protected void onRemove(
      BlockState arg0_m367d1efe5838bb6f,
      Level arg1_m367d1efe5838bb6f,
      BlockPos arg2_m367d1efe5838bb6f,
      BlockState arg3_m367d1efe5838bb6f,
      boolean arg4_m367d1efe5838bb6f
   ) {
      if (arg1_m367d1efe5838bb6f instanceof ServerLevel local6_1_m367d1efe5838bb6f
         && arg0_m367d1efe5838bb6f.getValue(SHRIEKING)
         && !arg0_m367d1efe5838bb6f.is(arg3_m367d1efe5838bb6f.getBlock())) {
         local6_1_m367d1efe5838bb6f.getBlockEntity(arg2_m367d1efe5838bb6f, BlockEntityType.SCULK_SHRIEKER)
            .ifPresent(arg1_m471a6cf21605fa81 -> arg1_m471a6cf21605fa81.tryRespond(local6_1_m367d1efe5838bb6f));
      }

      super.onRemove(arg0_m367d1efe5838bb6f, arg1_m367d1efe5838bb6f, arg2_m367d1efe5838bb6f, arg3_m367d1efe5838bb6f, arg4_m367d1efe5838bb6f);
   }

   @Override
   public MapCodec<SculkShriekerBlock> codec() {
      return CODEC;
   }

   @Override
   public void stepOn(Level arg0_me99e8dfbf9ef872e, BlockPos arg1_me99e8dfbf9ef872e, BlockState arg2_me99e8dfbf9ef872e, Entity arg3_me99e8dfbf9ef872e) {
      if (arg0_me99e8dfbf9ef872e instanceof ServerLevel local5_1_me99e8dfbf9ef872e) {
         ServerPlayer local6_2_me99e8dfbf9ef872e = SculkShriekerBlockEntity.tryGetPlayer(arg3_me99e8dfbf9ef872e);
         if (local6_2_me99e8dfbf9ef872e != null) {
            local5_1_me99e8dfbf9ef872e.getBlockEntity(arg1_me99e8dfbf9ef872e, BlockEntityType.SCULK_SHRIEKER)
               .ifPresent(arg2_mf6b5d15ae82358d7 -> arg2_mf6b5d15ae82358d7.tryShriek(local5_1_me99e8dfbf9ef872e, local6_2_me99e8dfbf9ef872e));
         }
      }

      super.stepOn(arg0_me99e8dfbf9ef872e, arg1_me99e8dfbf9ef872e, arg2_me99e8dfbf9ef872e, arg3_me99e8dfbf9ef872e);
   }

   @Override
   protected void spawnAfterBreak(
      BlockState arg0_macea419aacfd38b4,
      ServerLevel arg1_macea419aacfd38b4,
      BlockPos arg2_macea419aacfd38b4,
      ItemStack arg3_macea419aacfd38b4,
      boolean arg4_macea419aacfd38b4
   ) {
      super.spawnAfterBreak(arg0_macea419aacfd38b4, arg1_macea419aacfd38b4, arg2_macea419aacfd38b4, arg3_macea419aacfd38b4, arg4_macea419aacfd38b4);
      if (arg4_macea419aacfd38b4) {
         this.tryDropExperience(arg1_macea419aacfd38b4, arg2_macea419aacfd38b4, arg3_macea419aacfd38b4, ConstantInt.of(5));
      }
   }

   @Override
   protected boolean useShapeForLightOcclusion(BlockState arg0_m9ad22058db9e5885) {
      return true;
   }

   @Override
   protected VoxelShape getOcclusionShape(BlockState arg0_m7281d97c1e97c5e9) {
      return COLLIDER;
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_mcfd5769ebff64b9f,
      LevelReader arg1_mcfd5769ebff64b9f,
      ScheduledTickAccess arg2_mcfd5769ebff64b9f,
      BlockPos arg3_mcfd5769ebff64b9f,
      Direction arg4_mcfd5769ebff64b9f,
      BlockPos arg5_mcfd5769ebff64b9f,
      BlockState arg6_mcfd5769ebff64b9f,
      RandomSource arg7_mcfd5769ebff64b9f
   ) {
      if (arg0_mcfd5769ebff64b9f.getValue(WATERLOGGED)) {
         arg2_mcfd5769ebff64b9f.scheduleTick(arg3_mcfd5769ebff64b9f, Fluids.WATER, Fluids.WATER.getTickDelay(arg1_mcfd5769ebff64b9f));
      }

      return super.updateShape(
         arg0_mcfd5769ebff64b9f,
         arg1_mcfd5769ebff64b9f,
         arg2_mcfd5769ebff64b9f,
         arg3_mcfd5769ebff64b9f,
         arg4_mcfd5769ebff64b9f,
         arg5_mcfd5769ebff64b9f,
         arg6_mcfd5769ebff64b9f,
         arg7_mcfd5769ebff64b9f
      );
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m56030f4bb3f36fe2) {
      return this.defaultBlockState()
         .setValue(WATERLOGGED, arg0_m56030f4bb3f36fe2.getLevel().getFluidState(arg0_m56030f4bb3f36fe2.getClickedPos()).getType() == Fluids.WATER);
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_mbdaec2729ae7154f) {
      arg0_mbdaec2729ae7154f.add(SHRIEKING);
      arg0_mbdaec2729ae7154f.add(WATERLOGGED);
      arg0_mbdaec2729ae7154f.add(CAN_SUMMON);
   }

   @Override
   protected void tick(
      BlockState arg0_mbad37382af5827a9, ServerLevel arg1_mbad37382af5827a9, BlockPos arg2_mbad37382af5827a9, RandomSource arg3_mbad37382af5827a9
   ) {
      if (arg0_mbad37382af5827a9.getValue(SHRIEKING)) {
         arg1_mbad37382af5827a9.setBlock(arg2_mbad37382af5827a9, arg0_mbad37382af5827a9.setValue(SHRIEKING, false), 3);
         arg1_mbad37382af5827a9.getBlockEntity(arg2_mbad37382af5827a9, BlockEntityType.SCULK_SHRIEKER)
            .ifPresent(arg1_mcd2904c7b0268ea8 -> arg1_mcd2904c7b0268ea8.tryRespond(arg1_mbad37382af5827a9));
      }
   }

   @Nullable
   @Override
   public BlockEntity newBlockEntity(BlockPos arg0_m3a871cb348a9eaad, BlockState arg1_m3a871cb348a9eaad) {
      return new SculkShriekerBlockEntity(arg0_m3a871cb348a9eaad, arg1_m3a871cb348a9eaad);
   }

   @Override
   protected FluidState getFluidState(BlockState arg0_me53604c258d7f298) {
      return arg0_me53604c258d7f298.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(arg0_me53604c258d7f298);
   }

   @Nullable
   @Override
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
      Level arg0_m0ea4424fc7a5c18e, BlockState arg1_m0ea4424fc7a5c18e, BlockEntityType<T> arg2_m0ea4424fc7a5c18e
   ) {
      return !arg0_m0ea4424fc7a5c18e.isClientSide
         ? BaseEntityBlock.createTickerHelper(
            arg2_m0ea4424fc7a5c18e,
            BlockEntityType.SCULK_SHRIEKER,
            (arg0_m3bf04a8214ba3ae8, arg1_m3bf04a8214ba3ae8, arg2_m3bf04a8214ba3ae8, arg3_m3bf04a8214ba3ae8) -> VibrationSystem.Ticker.tick(
               arg0_m3bf04a8214ba3ae8, arg3_m3bf04a8214ba3ae8.getVibrationData(), arg3_m3bf04a8214ba3ae8.getVibrationUser()
            )
         )
         : null;
   }
}
