package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.LeadItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class FenceBlock extends CrossCollisionBlock {
   public static final MapCodec<FenceBlock> CODEC = simpleCodec(FenceBlock::new);
   private final VoxelShape[] occlusionByIndex;

   public boolean connectsTo(BlockState arg0_m5c47a04fc6a6b54d, boolean arg1_m5c47a04fc6a6b54d, Direction arg2_m5c47a04fc6a6b54d) {
      Block local4_1_m5c47a04fc6a6b54d = arg0_m5c47a04fc6a6b54d.getBlock();
      boolean local5_2_m5c47a04fc6a6b54d = this.isSameFence(arg0_m5c47a04fc6a6b54d);
      boolean local6_5_m5c47a04fc6a6b54d = local4_1_m5c47a04fc6a6b54d instanceof FenceGateBlock
         && FenceGateBlock.connectsToDirection(arg0_m5c47a04fc6a6b54d, arg2_m5c47a04fc6a6b54d);
      return !isExceptionForConnection(arg0_m5c47a04fc6a6b54d) && arg1_m5c47a04fc6a6b54d || local5_2_m5c47a04fc6a6b54d || local6_5_m5c47a04fc6a6b54d;
   }

   private boolean isSameFence(BlockState arg0_m199015f865141d62) {
      return arg0_m199015f865141d62.is(BlockTags.FENCES)
         && arg0_m199015f865141d62.is(BlockTags.WOODEN_FENCES) == this.defaultBlockState().is(BlockTags.WOODEN_FENCES);
   }

   @Override
   protected VoxelShape getVisualShape(
      BlockState arg0_m973d9a3ca77caefb, BlockGetter arg1_m973d9a3ca77caefb, BlockPos arg2_m973d9a3ca77caefb, CollisionContext arg3_m973d9a3ca77caefb
   ) {
      return this.getShape(arg0_m973d9a3ca77caefb, arg1_m973d9a3ca77caefb, arg2_m973d9a3ca77caefb, arg3_m973d9a3ca77caefb);
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_m68269b414e2fcf21,
      LevelReader arg1_m68269b414e2fcf21,
      ScheduledTickAccess arg2_m68269b414e2fcf21,
      BlockPos arg3_m68269b414e2fcf21,
      Direction arg4_m68269b414e2fcf21,
      BlockPos arg5_m68269b414e2fcf21,
      BlockState arg6_m68269b414e2fcf21,
      RandomSource arg7_m68269b414e2fcf21
   ) {
      if (arg0_m68269b414e2fcf21.getValue(WATERLOGGED)) {
         arg2_m68269b414e2fcf21.scheduleTick(arg3_m68269b414e2fcf21, Fluids.WATER, Fluids.WATER.getTickDelay(arg1_m68269b414e2fcf21));
      }

      return arg4_m68269b414e2fcf21.getAxis().isHorizontal()
         ? arg0_m68269b414e2fcf21.setValue(
            PROPERTY_BY_DIRECTION.get(arg4_m68269b414e2fcf21),
            this.connectsTo(
               arg6_m68269b414e2fcf21,
               arg6_m68269b414e2fcf21.isFaceSturdy(arg1_m68269b414e2fcf21, arg5_m68269b414e2fcf21, arg4_m68269b414e2fcf21.getOpposite()),
               arg4_m68269b414e2fcf21.getOpposite()
            )
         )
         : super.updateShape(
            arg0_m68269b414e2fcf21,
            arg1_m68269b414e2fcf21,
            arg2_m68269b414e2fcf21,
            arg3_m68269b414e2fcf21,
            arg4_m68269b414e2fcf21,
            arg5_m68269b414e2fcf21,
            arg6_m68269b414e2fcf21,
            arg7_m68269b414e2fcf21
         );
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_m8a8344c46579493c, PathComputationType arg1_m8a8344c46579493c) {
      return false;
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_mec6f592a54192d00,
      Level arg1_mec6f592a54192d00,
      BlockPos arg2_mec6f592a54192d00,
      Player arg3_mec6f592a54192d00,
      BlockHitResult arg4_mec6f592a54192d00
   ) {
      return !arg1_mec6f592a54192d00.isClientSide()
         ? LeadItem.bindPlayerMobs(arg3_mec6f592a54192d00, arg1_mec6f592a54192d00, arg2_mec6f592a54192d00)
         : InteractionResult.PASS;
   }

   @Override
   public MapCodec<FenceBlock> codec() {
      return CODEC;
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_meca67511db79d7f1) {
      arg0_meca67511db79d7f1.add(NORTH, EAST, WEST, SOUTH, WATERLOGGED);
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m6b196a09b9a2e6f8) {
      BlockGetter local2_1_m6b196a09b9a2e6f8 = arg0_m6b196a09b9a2e6f8.getLevel();
      BlockPos local3_2_m6b196a09b9a2e6f8 = arg0_m6b196a09b9a2e6f8.getClickedPos();
      FluidState local4_3_m6b196a09b9a2e6f8 = arg0_m6b196a09b9a2e6f8.getLevel().getFluidState(arg0_m6b196a09b9a2e6f8.getClickedPos());
      BlockPos local5_4_m6b196a09b9a2e6f8 = local3_2_m6b196a09b9a2e6f8.north();
      BlockPos local6_5_m6b196a09b9a2e6f8 = local3_2_m6b196a09b9a2e6f8.east();
      BlockPos local7_6_m6b196a09b9a2e6f8 = local3_2_m6b196a09b9a2e6f8.south();
      BlockPos local8_7_m6b196a09b9a2e6f8 = local3_2_m6b196a09b9a2e6f8.west();
      BlockState local9_8_m6b196a09b9a2e6f8 = local2_1_m6b196a09b9a2e6f8.getBlockState(local5_4_m6b196a09b9a2e6f8);
      BlockState local10_9_m6b196a09b9a2e6f8 = local2_1_m6b196a09b9a2e6f8.getBlockState(local6_5_m6b196a09b9a2e6f8);
      BlockState local11_10_m6b196a09b9a2e6f8 = local2_1_m6b196a09b9a2e6f8.getBlockState(local7_6_m6b196a09b9a2e6f8);
      BlockState local12_11_m6b196a09b9a2e6f8 = local2_1_m6b196a09b9a2e6f8.getBlockState(local8_7_m6b196a09b9a2e6f8);
      return super.getStateForPlacement(arg0_m6b196a09b9a2e6f8)
         .setValue(
            NORTH,
            this.connectsTo(
               local9_8_m6b196a09b9a2e6f8,
               local9_8_m6b196a09b9a2e6f8.isFaceSturdy(local2_1_m6b196a09b9a2e6f8, local5_4_m6b196a09b9a2e6f8, Direction.SOUTH),
               Direction.SOUTH
            )
         )
         .setValue(
            EAST,
            this.connectsTo(
               local10_9_m6b196a09b9a2e6f8,
               local10_9_m6b196a09b9a2e6f8.isFaceSturdy(local2_1_m6b196a09b9a2e6f8, local6_5_m6b196a09b9a2e6f8, Direction.WEST),
               Direction.WEST
            )
         )
         .setValue(
            SOUTH,
            this.connectsTo(
               local11_10_m6b196a09b9a2e6f8,
               local11_10_m6b196a09b9a2e6f8.isFaceSturdy(local2_1_m6b196a09b9a2e6f8, local7_6_m6b196a09b9a2e6f8, Direction.NORTH),
               Direction.NORTH
            )
         )
         .setValue(
            WEST,
            this.connectsTo(
               local12_11_m6b196a09b9a2e6f8,
               local12_11_m6b196a09b9a2e6f8.isFaceSturdy(local2_1_m6b196a09b9a2e6f8, local8_7_m6b196a09b9a2e6f8, Direction.EAST),
               Direction.EAST
            )
         )
         .setValue(WATERLOGGED, local4_3_m6b196a09b9a2e6f8.getType() == Fluids.WATER);
   }

   @Override
   protected VoxelShape getOcclusionShape(BlockState arg0_m41b9cfc55ef126ae) {
      return this.occlusionByIndex[this.getAABBIndex(arg0_m41b9cfc55ef126ae)];
   }

   public FenceBlock(BlockBehaviour.Properties arg0_m60622f9514d061b5) {
      super(2.0F, 2.0F, 16.0F, 16.0F, 24.0F, arg0_m60622f9514d061b5);
      this.registerDefaultState(
         this.stateDefinition.any().setValue(NORTH, false).setValue(EAST, false).setValue(SOUTH, false).setValue(WEST, false).setValue(WATERLOGGED, false)
      );
      this.occlusionByIndex = this.makeShapes(2.0F, 1.0F, 16.0F, 6.0F, 15.0F);
   }
}
