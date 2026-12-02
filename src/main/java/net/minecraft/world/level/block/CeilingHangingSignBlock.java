package net.minecraft.world.level.block;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.HangingSignBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CeilingHangingSignBlock extends SignBlock {
   public static final MapCodec<CeilingHangingSignBlock> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m6350312a4b2aab4c -> arg0_m6350312a4b2aab4c.group(WoodType.CODEC.fieldOf("wood_type").forGetter(SignBlock::type), propertiesCodec())
         .apply(arg0_m6350312a4b2aab4c, CeilingHangingSignBlock::new)
   );
   public static final IntegerProperty ROTATION = BlockStateProperties.ROTATION_16;
   public static final BooleanProperty ATTACHED = BlockStateProperties.ATTACHED;
   protected static final float AABB_OFFSET = 5.0F;
   protected static final VoxelShape SHAPE = Block.box(3.0, 0.0, 3.0, 13.0, 16.0, 13.0);
   private static final Map<Integer, VoxelShape> AABBS = Maps.newHashMap(
      ImmutableMap.of(
         0,
         Block.box(1.0, 0.0, 7.0, 15.0, 10.0, 9.0),
         4,
         Block.box(7.0, 0.0, 1.0, 9.0, 10.0, 15.0),
         8,
         Block.box(1.0, 0.0, 7.0, 15.0, 10.0, 9.0),
         12,
         Block.box(7.0, 0.0, 1.0, 9.0, 10.0, 15.0)
      )
   );

   @Override
   protected BlockState updateShape(
      BlockState arg0_m61c759ee4cc2c2d0,
      LevelReader arg1_m61c759ee4cc2c2d0,
      ScheduledTickAccess arg2_m61c759ee4cc2c2d0,
      BlockPos arg3_m61c759ee4cc2c2d0,
      Direction arg4_m61c759ee4cc2c2d0,
      BlockPos arg5_m61c759ee4cc2c2d0,
      BlockState arg6_m61c759ee4cc2c2d0,
      RandomSource arg7_m61c759ee4cc2c2d0
   ) {
      return arg4_m61c759ee4cc2c2d0 == Direction.UP && !this.canSurvive(arg0_m61c759ee4cc2c2d0, arg1_m61c759ee4cc2c2d0, arg3_m61c759ee4cc2c2d0)
         ? Blocks.AIR.defaultBlockState()
         : super.updateShape(
            arg0_m61c759ee4cc2c2d0,
            arg1_m61c759ee4cc2c2d0,
            arg2_m61c759ee4cc2c2d0,
            arg3_m61c759ee4cc2c2d0,
            arg4_m61c759ee4cc2c2d0,
            arg5_m61c759ee4cc2c2d0,
            arg6_m61c759ee4cc2c2d0,
            arg7_m61c759ee4cc2c2d0
         );
   }

   @Nullable
   @Override
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
      Level arg0_m193abefd3a92174c, BlockState arg1_m193abefd3a92174c, BlockEntityType<T> arg2_m193abefd3a92174c
   ) {
      return createTickerHelper(arg2_m193abefd3a92174c, BlockEntityType.HANGING_SIGN, SignBlockEntity::tick);
   }

   @Override
   public MapCodec<CeilingHangingSignBlock> codec() {
      return CODEC;
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m3079ed485dc8e0ea) {
      Level local2_1_m3079ed485dc8e0ea = arg0_m3079ed485dc8e0ea.getLevel();
      FluidState local3_2_m3079ed485dc8e0ea = local2_1_m3079ed485dc8e0ea.getFluidState(arg0_m3079ed485dc8e0ea.getClickedPos());
      BlockPos local4_3_m3079ed485dc8e0ea = arg0_m3079ed485dc8e0ea.getClickedPos().above();
      BlockState local5_4_m3079ed485dc8e0ea = local2_1_m3079ed485dc8e0ea.getBlockState(local4_3_m3079ed485dc8e0ea);
      boolean local6_5_m3079ed485dc8e0ea = local5_4_m3079ed485dc8e0ea.is(BlockTags.ALL_HANGING_SIGNS);
      Direction local7_6_m3079ed485dc8e0ea = Direction.fromYRot(arg0_m3079ed485dc8e0ea.getRotation());
      boolean local8_10_m3079ed485dc8e0ea = !Block.isFaceFull(
            local5_4_m3079ed485dc8e0ea.getCollisionShape(local2_1_m3079ed485dc8e0ea, local4_3_m3079ed485dc8e0ea), Direction.DOWN
         )
         || arg0_m3079ed485dc8e0ea.isSecondaryUseActive();
      if (local6_5_m3079ed485dc8e0ea && !arg0_m3079ed485dc8e0ea.isSecondaryUseActive()) {
         if (local5_4_m3079ed485dc8e0ea.hasProperty(WallHangingSignBlock.FACING)) {
            Direction local9_11_m3079ed485dc8e0ea = local5_4_m3079ed485dc8e0ea.getValue(WallHangingSignBlock.FACING);
            if (local9_11_m3079ed485dc8e0ea.getAxis().test(local7_6_m3079ed485dc8e0ea)) {
               local8_10_m3079ed485dc8e0ea = false;
            }
         } else if (local5_4_m3079ed485dc8e0ea.hasProperty(ROTATION)) {
            Optional<Direction> local9_14_m3079ed485dc8e0ea = RotationSegment.convertToDirection(local5_4_m3079ed485dc8e0ea.getValue(ROTATION));
            if (local9_14_m3079ed485dc8e0ea.isPresent() && local9_14_m3079ed485dc8e0ea.get().getAxis().test(local7_6_m3079ed485dc8e0ea)) {
               local8_10_m3079ed485dc8e0ea = false;
            }
         }
      }

      int local9_18_m3079ed485dc8e0ea = !local8_10_m3079ed485dc8e0ea
         ? RotationSegment.convertToSegment(local7_6_m3079ed485dc8e0ea.getOpposite())
         : RotationSegment.convertToSegment(arg0_m3079ed485dc8e0ea.getRotation() + 180.0F);
      return this.defaultBlockState()
         .setValue(ATTACHED, local8_10_m3079ed485dc8e0ea)
         .setValue(ROTATION, local9_18_m3079ed485dc8e0ea)
         .setValue(WATERLOGGED, local3_2_m3079ed485dc8e0ea.getType() == Fluids.WATER);
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m01b4b8849eb9cc14, BlockGetter arg1_m01b4b8849eb9cc14, BlockPos arg2_m01b4b8849eb9cc14, CollisionContext arg3_m01b4b8849eb9cc14
   ) {
      VoxelShape local5_1_m01b4b8849eb9cc14 = AABBS.get(arg0_m01b4b8849eb9cc14.getValue(ROTATION));
      return local5_1_m01b4b8849eb9cc14 == null ? SHAPE : local5_1_m01b4b8849eb9cc14;
   }

   public CeilingHangingSignBlock(WoodType arg0_m831631b4e9264cc8, BlockBehaviour.Properties arg1_m831631b4e9264cc8) {
      super(arg0_m831631b4e9264cc8, arg1_m831631b4e9264cc8.sound(arg0_m831631b4e9264cc8.hangingSignSoundType()));
      this.registerDefaultState(this.stateDefinition.any().setValue(ROTATION, 0).setValue(ATTACHED, false).setValue(WATERLOGGED, false));
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m48068164ba763760) {
      arg0_m48068164ba763760.add(ROTATION, ATTACHED, WATERLOGGED);
   }

   @Override
   protected BlockState mirror(BlockState arg0_m371df51e45d0ed80, Mirror arg1_m371df51e45d0ed80) {
      return arg0_m371df51e45d0ed80.setValue(ROTATION, arg1_m371df51e45d0ed80.mirror(arg0_m371df51e45d0ed80.getValue(ROTATION), 16));
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos arg0_m2a26669cebf567a0, BlockState arg1_m2a26669cebf567a0) {
      return new HangingSignBlockEntity(arg0_m2a26669cebf567a0, arg1_m2a26669cebf567a0);
   }

   @Override
   protected InteractionResult useItemOn(
      ItemStack arg0_m10197be2454e1a4a,
      BlockState arg1_m10197be2454e1a4a,
      Level arg2_m10197be2454e1a4a,
      BlockPos arg3_m10197be2454e1a4a,
      Player arg4_m10197be2454e1a4a,
      InteractionHand arg5_m10197be2454e1a4a,
      BlockHitResult arg6_m10197be2454e1a4a
   ) {
      return arg2_m10197be2454e1a4a.getBlockEntity(arg3_m10197be2454e1a4a) instanceof SignBlockEntity local8_1_m10197be2454e1a4a
            && this.shouldTryToChainAnotherHangingSign(arg4_m10197be2454e1a4a, arg6_m10197be2454e1a4a, local8_1_m10197be2454e1a4a, arg0_m10197be2454e1a4a)
         ? InteractionResult.PASS
         : super.useItemOn(
            arg0_m10197be2454e1a4a,
            arg1_m10197be2454e1a4a,
            arg2_m10197be2454e1a4a,
            arg3_m10197be2454e1a4a,
            arg4_m10197be2454e1a4a,
            arg5_m10197be2454e1a4a,
            arg6_m10197be2454e1a4a
         );
   }

   @Override
   protected BlockState rotate(BlockState arg0_ma391e7deec12a50d, Rotation arg1_ma391e7deec12a50d) {
      return arg0_ma391e7deec12a50d.setValue(ROTATION, arg1_ma391e7deec12a50d.rotate(arg0_ma391e7deec12a50d.getValue(ROTATION), 16));
   }

   private boolean shouldTryToChainAnotherHangingSign(
      Player arg0_ma0496ae8b04e9ace, BlockHitResult arg1_ma0496ae8b04e9ace, SignBlockEntity arg2_ma0496ae8b04e9ace, ItemStack arg3_ma0496ae8b04e9ace
   ) {
      return !arg2_ma0496ae8b04e9ace.canExecuteClickCommands(arg2_ma0496ae8b04e9ace.isFacingFrontText(arg0_ma0496ae8b04e9ace), arg0_ma0496ae8b04e9ace)
         && arg3_ma0496ae8b04e9ace.getItem() instanceof HangingSignItem
         && arg1_ma0496ae8b04e9ace.getDirection().equals(Direction.DOWN);
   }

   @Override
   protected VoxelShape getBlockSupportShape(BlockState arg0_mfc4749fffccad08b, BlockGetter arg1_mfc4749fffccad08b, BlockPos arg2_mfc4749fffccad08b) {
      return this.getShape(arg0_mfc4749fffccad08b, arg1_mfc4749fffccad08b, arg2_mfc4749fffccad08b, CollisionContext.empty());
   }

   @Override
   protected boolean canSurvive(BlockState arg0_m567e2d2bb4c17f67, LevelReader arg1_m567e2d2bb4c17f67, BlockPos arg2_m567e2d2bb4c17f67) {
      return arg1_m567e2d2bb4c17f67.getBlockState(arg2_m567e2d2bb4c17f67.above())
         .isFaceSturdy(arg1_m567e2d2bb4c17f67, arg2_m567e2d2bb4c17f67.above(), Direction.DOWN, SupportType.CENTER);
   }

   @Override
   public float getYRotationDegrees(BlockState arg0_m3563a3208e6ab8e6) {
      return RotationSegment.convertToDegrees(arg0_m3563a3208e6ab8e6.getValue(ROTATION));
   }
}
