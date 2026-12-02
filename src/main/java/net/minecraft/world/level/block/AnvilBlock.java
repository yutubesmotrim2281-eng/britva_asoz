package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class AnvilBlock extends FallingBlock {
   public static final MapCodec<AnvilBlock> CODEC = simpleCodec(AnvilBlock::new);
   public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
   private static final VoxelShape BASE = Block.box(2.0, 0.0, 2.0, 14.0, 4.0, 14.0);
   private static final VoxelShape X_LEG1 = Block.box(3.0, 4.0, 4.0, 13.0, 5.0, 12.0);
   private static final VoxelShape X_LEG2 = Block.box(4.0, 5.0, 6.0, 12.0, 10.0, 10.0);
   private static final VoxelShape X_TOP = Block.box(0.0, 10.0, 3.0, 16.0, 16.0, 13.0);
   private static final VoxelShape Z_LEG1 = Block.box(4.0, 4.0, 3.0, 12.0, 5.0, 13.0);
   private static final VoxelShape Z_LEG2 = Block.box(6.0, 5.0, 4.0, 10.0, 10.0, 12.0);
   private static final VoxelShape Z_TOP = Block.box(3.0, 10.0, 0.0, 13.0, 16.0, 16.0);
   private static final VoxelShape X_AXIS_AABB = Shapes.or(BASE, X_LEG1, X_LEG2, X_TOP);
   private static final VoxelShape Z_AXIS_AABB = Shapes.or(BASE, Z_LEG1, Z_LEG2, Z_TOP);
   private static final Component CONTAINER_TITLE = Component.translatable("container.repair");
   private static final float FALL_DAMAGE_PER_DISTANCE = 2.0F;
   private static final int FALL_DAMAGE_MAX = 40;

   @Override
   public DamageSource getFallDamageSource(Entity arg0_m9d8b5832973793fa) {
      return arg0_m9d8b5832973793fa.damageSources().anvil(arg0_m9d8b5832973793fa);
   }

   @Override
   public MapCodec<AnvilBlock> codec() {
      return CODEC;
   }

   @Override
   protected void falling(FallingBlockEntity arg0_med850c1679fa3a52) {
      arg0_med850c1679fa3a52.setHurtsEntities(2.0F, 40);
   }

   @Override
   protected BlockState rotate(BlockState arg0_m964df60ebe6a7aa0, Rotation arg1_m964df60ebe6a7aa0) {
      return arg0_m964df60ebe6a7aa0.setValue(FACING, arg1_m964df60ebe6a7aa0.rotate(arg0_m964df60ebe6a7aa0.getValue(FACING)));
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_m77a03228d5f2dbab,
      Level arg1_m77a03228d5f2dbab,
      BlockPos arg2_m77a03228d5f2dbab,
      Player arg3_m77a03228d5f2dbab,
      BlockHitResult arg4_m77a03228d5f2dbab
   ) {
      if (!arg1_m77a03228d5f2dbab.isClientSide) {
         arg3_m77a03228d5f2dbab.openMenu(arg0_m77a03228d5f2dbab.getMenuProvider(arg1_m77a03228d5f2dbab, arg2_m77a03228d5f2dbab));
         arg3_m77a03228d5f2dbab.awardStat(Stats.INTERACT_WITH_ANVIL);
      }

      return InteractionResult.SUCCESS;
   }

   public AnvilBlock(BlockBehaviour.Properties arg0_mc4a668862c4884cc) {
      super(arg0_mc4a668862c4884cc);
      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
   }

   @Override
   public void onBrokenAfterFall(Level arg0_mfa5976a9a0ca6690, BlockPos arg1_mfa5976a9a0ca6690, FallingBlockEntity arg2_mfa5976a9a0ca6690) {
      if (!arg2_mfa5976a9a0ca6690.isSilent()) {
         arg0_mfa5976a9a0ca6690.levelEvent(1029, arg1_mfa5976a9a0ca6690, 0);
      }
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_m794b8563ed071d2f, PathComputationType arg1_m794b8563ed071d2f) {
      return false;
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m70f75530fb50786b) {
      arg0_m70f75530fb50786b.add(FACING);
   }

   @Override
   public void onLand(
      Level arg0_mf53933cadd53abc3,
      BlockPos arg1_mf53933cadd53abc3,
      BlockState arg2_mf53933cadd53abc3,
      BlockState arg3_mf53933cadd53abc3,
      FallingBlockEntity arg4_mf53933cadd53abc3
   ) {
      if (!arg4_mf53933cadd53abc3.isSilent()) {
         arg0_mf53933cadd53abc3.levelEvent(1031, arg1_mf53933cadd53abc3, 0);
      }
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_mf9f578e92b45495b) {
      return this.defaultBlockState().setValue(FACING, arg0_mf9f578e92b45495b.getHorizontalDirection().getClockWise());
   }

   @Nullable
   @Override
   protected MenuProvider getMenuProvider(BlockState arg0_m957e530ddc69ecd2, Level arg1_m957e530ddc69ecd2, BlockPos arg2_m957e530ddc69ecd2) {
      return new SimpleMenuProvider(
         (arg2_m910d5c13163c413a, arg3_m910d5c13163c413a, arg4_m910d5c13163c413a) -> new AnvilMenu(
            arg2_m910d5c13163c413a, arg3_m910d5c13163c413a, ContainerLevelAccess.create(arg1_m957e530ddc69ecd2, arg2_m957e530ddc69ecd2)
         ),
         CONTAINER_TITLE
      );
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_mdb62eb66744478f1, BlockGetter arg1_mdb62eb66744478f1, BlockPos arg2_mdb62eb66744478f1, CollisionContext arg3_mdb62eb66744478f1
   ) {
      Direction local5_1_mdb62eb66744478f1 = arg0_mdb62eb66744478f1.getValue(FACING);
      return local5_1_mdb62eb66744478f1.getAxis() == Direction.Axis.X ? X_AXIS_AABB : Z_AXIS_AABB;
   }

   @Nullable
   public static BlockState damage(BlockState arg0_mba92a31eb0124be0) {
      if (arg0_mba92a31eb0124be0.is(Blocks.ANVIL)) {
         return Blocks.CHIPPED_ANVIL.defaultBlockState().setValue(FACING, arg0_mba92a31eb0124be0.getValue(FACING));
      } else {
         return arg0_mba92a31eb0124be0.is(Blocks.CHIPPED_ANVIL)
            ? Blocks.DAMAGED_ANVIL.defaultBlockState().setValue(FACING, arg0_mba92a31eb0124be0.getValue(FACING))
            : null;
      }
   }

   @Override
   public int getDustColor(BlockState arg0_mcee12b928d618584, BlockGetter arg1_mcee12b928d618584, BlockPos arg2_mcee12b928d618584) {
      return arg0_mcee12b928d618584.getMapColor(arg1_mcee12b928d618584, arg2_mcee12b928d618584).col;
   }
}
