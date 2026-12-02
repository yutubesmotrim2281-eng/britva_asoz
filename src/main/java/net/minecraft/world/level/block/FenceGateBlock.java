package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiConsumer;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class FenceGateBlock extends HorizontalDirectionalBlock {
   public static final MapCodec<FenceGateBlock> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m55bd4124689de142 -> arg0_m55bd4124689de142.group(
            WoodType.CODEC.fieldOf("wood_type").forGetter(arg0_mce43c7c5b48b9153 -> arg0_mce43c7c5b48b9153.type), propertiesCodec()
         )
         .apply(arg0_m55bd4124689de142, FenceGateBlock::new)
   );
   public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
   public static final BooleanProperty IN_WALL = BlockStateProperties.IN_WALL;
   protected static final VoxelShape Z_SHAPE = Block.box(0.0, 0.0, 6.0, 16.0, 16.0, 10.0);
   protected static final VoxelShape X_SHAPE = Block.box(6.0, 0.0, 0.0, 10.0, 16.0, 16.0);
   protected static final VoxelShape Z_SHAPE_LOW = Block.box(0.0, 0.0, 6.0, 16.0, 13.0, 10.0);
   protected static final VoxelShape X_SHAPE_LOW = Block.box(6.0, 0.0, 0.0, 10.0, 13.0, 16.0);
   protected static final VoxelShape Z_COLLISION_SHAPE = Block.box(0.0, 0.0, 6.0, 16.0, 24.0, 10.0);
   protected static final VoxelShape X_COLLISION_SHAPE = Block.box(6.0, 0.0, 0.0, 10.0, 24.0, 16.0);
   protected static final VoxelShape Z_SUPPORT_SHAPE = Block.box(0.0, 5.0, 6.0, 16.0, 24.0, 10.0);
   protected static final VoxelShape X_SUPPORT_SHAPE = Block.box(6.0, 5.0, 0.0, 10.0, 24.0, 16.0);
   protected static final VoxelShape Z_OCCLUSION_SHAPE = Shapes.or(Block.box(0.0, 5.0, 7.0, 2.0, 16.0, 9.0), Block.box(14.0, 5.0, 7.0, 16.0, 16.0, 9.0));
   protected static final VoxelShape X_OCCLUSION_SHAPE = Shapes.or(Block.box(7.0, 5.0, 0.0, 9.0, 16.0, 2.0), Block.box(7.0, 5.0, 14.0, 9.0, 16.0, 16.0));
   protected static final VoxelShape Z_OCCLUSION_SHAPE_LOW = Shapes.or(Block.box(0.0, 2.0, 7.0, 2.0, 13.0, 9.0), Block.box(14.0, 2.0, 7.0, 16.0, 13.0, 9.0));
   protected static final VoxelShape X_OCCLUSION_SHAPE_LOW = Shapes.or(Block.box(7.0, 2.0, 0.0, 9.0, 13.0, 2.0), Block.box(7.0, 2.0, 14.0, 9.0, 13.0, 16.0));
   private final WoodType type;

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_m55eeb895fa3d21d5,
      Level arg1_m55eeb895fa3d21d5,
      BlockPos arg2_m55eeb895fa3d21d5,
      Player arg3_m55eeb895fa3d21d5,
      BlockHitResult arg4_m55eeb895fa3d21d5
   ) {
      if (arg0_m55eeb895fa3d21d5.getValue(OPEN)) {
         arg0_m55eeb895fa3d21d5 = arg0_m55eeb895fa3d21d5.setValue(OPEN, false);
         arg1_m55eeb895fa3d21d5.setBlock(arg2_m55eeb895fa3d21d5, arg0_m55eeb895fa3d21d5, 10);
      } else {
         Direction local6_2_m55eeb895fa3d21d5 = arg3_m55eeb895fa3d21d5.getDirection();
         if (arg0_m55eeb895fa3d21d5.getValue(FACING) == local6_2_m55eeb895fa3d21d5.getOpposite()) {
            arg0_m55eeb895fa3d21d5 = arg0_m55eeb895fa3d21d5.setValue(FACING, local6_2_m55eeb895fa3d21d5);
         }

         arg0_m55eeb895fa3d21d5 = arg0_m55eeb895fa3d21d5.setValue(OPEN, true);
         arg1_m55eeb895fa3d21d5.setBlock(arg2_m55eeb895fa3d21d5, arg0_m55eeb895fa3d21d5, 10);
      }

      boolean local6_5_m55eeb895fa3d21d5 = arg0_m55eeb895fa3d21d5.getValue(OPEN);
      arg1_m55eeb895fa3d21d5.playSound(
         arg3_m55eeb895fa3d21d5,
         arg2_m55eeb895fa3d21d5,
         local6_5_m55eeb895fa3d21d5 ? this.type.fenceGateOpen() : this.type.fenceGateClose(),
         SoundSource.BLOCKS,
         1.0F,
         arg1_m55eeb895fa3d21d5.getRandom().nextFloat() * 0.1F + 0.9F
      );
      arg1_m55eeb895fa3d21d5.gameEvent(
         arg3_m55eeb895fa3d21d5, local6_5_m55eeb895fa3d21d5 ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, arg2_m55eeb895fa3d21d5
      );
      return InteractionResult.SUCCESS;
   }

   private boolean isWall(BlockState arg0_m8f5f365fb178cc3f) {
      return arg0_m8f5f365fb178cc3f.is(BlockTags.WALLS);
   }

   @Override
   protected void onExplosionHit(
      BlockState arg0_m9e31620e8d31052d,
      ServerLevel arg1_m9e31620e8d31052d,
      BlockPos arg2_m9e31620e8d31052d,
      Explosion arg3_m9e31620e8d31052d,
      BiConsumer<ItemStack, BlockPos> arg4_m9e31620e8d31052d
   ) {
      if (arg3_m9e31620e8d31052d.canTriggerBlocks() && !arg0_m9e31620e8d31052d.getValue(POWERED)) {
         boolean local6_1_m9e31620e8d31052d = arg0_m9e31620e8d31052d.getValue(OPEN);
         arg1_m9e31620e8d31052d.setBlockAndUpdate(arg2_m9e31620e8d31052d, arg0_m9e31620e8d31052d.setValue(OPEN, !local6_1_m9e31620e8d31052d));
         arg1_m9e31620e8d31052d.playSound(
            (Player)null,
            arg2_m9e31620e8d31052d,
            local6_1_m9e31620e8d31052d ? this.type.fenceGateClose() : this.type.fenceGateOpen(),
            SoundSource.BLOCKS,
            1.0F,
            arg1_m9e31620e8d31052d.getRandom().nextFloat() * 0.1F + 0.9F
         );
         arg1_m9e31620e8d31052d.gameEvent(
            local6_1_m9e31620e8d31052d ? GameEvent.BLOCK_CLOSE : GameEvent.BLOCK_OPEN, arg2_m9e31620e8d31052d, GameEvent.Context.of(arg0_m9e31620e8d31052d)
         );
      }

      super.onExplosionHit(arg0_m9e31620e8d31052d, arg1_m9e31620e8d31052d, arg2_m9e31620e8d31052d, arg3_m9e31620e8d31052d, arg4_m9e31620e8d31052d);
   }

   public FenceGateBlock(WoodType arg0_m97122168d537d85a, BlockBehaviour.Properties arg1_m97122168d537d85a) {
      super(arg1_m97122168d537d85a.sound(arg0_m97122168d537d85a.soundType()));
      this.type = arg0_m97122168d537d85a;
      this.registerDefaultState(this.stateDefinition.any().setValue(OPEN, false).setValue(POWERED, false).setValue(IN_WALL, false));
   }

   @Override
   protected VoxelShape getCollisionShape(
      BlockState arg0_mfdb7c73876aac8ff, BlockGetter arg1_mfdb7c73876aac8ff, BlockPos arg2_mfdb7c73876aac8ff, CollisionContext arg3_mfdb7c73876aac8ff
   ) {
      if (arg0_mfdb7c73876aac8ff.getValue(OPEN)) {
         return Shapes.empty();
      } else {
         return arg0_mfdb7c73876aac8ff.getValue(FACING).getAxis() == Direction.Axis.Z ? Z_COLLISION_SHAPE : X_COLLISION_SHAPE;
      }
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_mc69f2dff82632d73) {
      Level local2_1_mc69f2dff82632d73 = arg0_mc69f2dff82632d73.getLevel();
      BlockPos local3_2_mc69f2dff82632d73 = arg0_mc69f2dff82632d73.getClickedPos();
      boolean local4_3_mc69f2dff82632d73 = local2_1_mc69f2dff82632d73.hasNeighborSignal(local3_2_mc69f2dff82632d73);
      Direction local5_4_mc69f2dff82632d73 = arg0_mc69f2dff82632d73.getHorizontalDirection();
      Direction.Axis local6_5_mc69f2dff82632d73 = local5_4_mc69f2dff82632d73.getAxis();
      boolean local7_10_mc69f2dff82632d73 = local6_5_mc69f2dff82632d73 == Direction.Axis.Z
            && (
               this.isWall(local2_1_mc69f2dff82632d73.getBlockState(local3_2_mc69f2dff82632d73.west()))
                  || this.isWall(local2_1_mc69f2dff82632d73.getBlockState(local3_2_mc69f2dff82632d73.east()))
            )
         || local6_5_mc69f2dff82632d73 == Direction.Axis.X
            && (
               this.isWall(local2_1_mc69f2dff82632d73.getBlockState(local3_2_mc69f2dff82632d73.north()))
                  || this.isWall(local2_1_mc69f2dff82632d73.getBlockState(local3_2_mc69f2dff82632d73.south()))
            );
      return this.defaultBlockState()
         .setValue(FACING, local5_4_mc69f2dff82632d73)
         .setValue(OPEN, local4_3_mc69f2dff82632d73)
         .setValue(POWERED, local4_3_mc69f2dff82632d73)
         .setValue(IN_WALL, local7_10_mc69f2dff82632d73);
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m23676903cd1e02f4) {
      arg0_m23676903cd1e02f4.add(FACING, OPEN, POWERED, IN_WALL);
   }

   @Override
   protected VoxelShape getOcclusionShape(BlockState arg0_mced0290e2a43d87d) {
      if (arg0_mced0290e2a43d87d.getValue(IN_WALL)) {
         return arg0_mced0290e2a43d87d.getValue(FACING).getAxis() == Direction.Axis.X ? X_OCCLUSION_SHAPE_LOW : Z_OCCLUSION_SHAPE_LOW;
      } else {
         return arg0_mced0290e2a43d87d.getValue(FACING).getAxis() == Direction.Axis.X ? X_OCCLUSION_SHAPE : Z_OCCLUSION_SHAPE;
      }
   }

   @Override
   public MapCodec<FenceGateBlock> codec() {
      return CODEC;
   }

   @Override
   protected VoxelShape getBlockSupportShape(BlockState arg0_m9a18a6e9ea0f39df, BlockGetter arg1_m9a18a6e9ea0f39df, BlockPos arg2_m9a18a6e9ea0f39df) {
      if (arg0_m9a18a6e9ea0f39df.getValue(OPEN)) {
         return Shapes.empty();
      } else {
         return arg0_m9a18a6e9ea0f39df.getValue(FACING).getAxis() == Direction.Axis.Z ? Z_SUPPORT_SHAPE : X_SUPPORT_SHAPE;
      }
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_m76e052e0469a104f, PathComputationType arg1_m76e052e0469a104f) {
      switch (arg1_m76e052e0469a104f) {
         case LAND:
            return arg0_m76e052e0469a104f.getValue(OPEN);
         case WATER:
            return false;
         case AIR:
            return arg0_m76e052e0469a104f.getValue(OPEN);
         default:
            return false;
      }
   }

   @Override
   protected void neighborChanged(
      BlockState arg0_m2ee495808a7429e0,
      Level arg1_m2ee495808a7429e0,
      BlockPos arg2_m2ee495808a7429e0,
      Block arg3_m2ee495808a7429e0,
      @Nullable Orientation arg4_m2ee495808a7429e0,
      boolean arg5_m2ee495808a7429e0
   ) {
      if (!arg1_m2ee495808a7429e0.isClientSide) {
         boolean local7_1_m2ee495808a7429e0 = arg1_m2ee495808a7429e0.hasNeighborSignal(arg2_m2ee495808a7429e0);
         if (arg0_m2ee495808a7429e0.getValue(POWERED) != local7_1_m2ee495808a7429e0) {
            arg1_m2ee495808a7429e0.setBlock(
               arg2_m2ee495808a7429e0, arg0_m2ee495808a7429e0.setValue(POWERED, local7_1_m2ee495808a7429e0).setValue(OPEN, local7_1_m2ee495808a7429e0), 2
            );
            if (arg0_m2ee495808a7429e0.getValue(OPEN) != local7_1_m2ee495808a7429e0) {
               arg1_m2ee495808a7429e0.playSound(
                  (Player)null,
                  arg2_m2ee495808a7429e0,
                  local7_1_m2ee495808a7429e0 ? this.type.fenceGateOpen() : this.type.fenceGateClose(),
                  SoundSource.BLOCKS,
                  1.0F,
                  arg1_m2ee495808a7429e0.getRandom().nextFloat() * 0.1F + 0.9F
               );
               arg1_m2ee495808a7429e0.gameEvent(null, local7_1_m2ee495808a7429e0 ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, arg2_m2ee495808a7429e0);
            }
         }
      }
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_md5fdae40486702cb, BlockGetter arg1_md5fdae40486702cb, BlockPos arg2_md5fdae40486702cb, CollisionContext arg3_md5fdae40486702cb
   ) {
      if (arg0_md5fdae40486702cb.getValue(IN_WALL)) {
         return arg0_md5fdae40486702cb.getValue(FACING).getAxis() == Direction.Axis.X ? X_SHAPE_LOW : Z_SHAPE_LOW;
      } else {
         return arg0_md5fdae40486702cb.getValue(FACING).getAxis() == Direction.Axis.X ? X_SHAPE : Z_SHAPE;
      }
   }

   public static boolean connectsToDirection(BlockState arg0_m87d530f6ca839777, Direction arg1_m87d530f6ca839777) {
      return arg0_m87d530f6ca839777.getValue(FACING).getAxis() == arg1_m87d530f6ca839777.getClockWise().getAxis();
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_m635fd6b743c8b9af,
      LevelReader arg1_m635fd6b743c8b9af,
      ScheduledTickAccess arg2_m635fd6b743c8b9af,
      BlockPos arg3_m635fd6b743c8b9af,
      Direction arg4_m635fd6b743c8b9af,
      BlockPos arg5_m635fd6b743c8b9af,
      BlockState arg6_m635fd6b743c8b9af,
      RandomSource arg7_m635fd6b743c8b9af
   ) {
      Direction.Axis local9_1_m635fd6b743c8b9af = arg4_m635fd6b743c8b9af.getAxis();
      if (arg0_m635fd6b743c8b9af.getValue(FACING).getClockWise().getAxis() != local9_1_m635fd6b743c8b9af) {
         return super.updateShape(
            arg0_m635fd6b743c8b9af,
            arg1_m635fd6b743c8b9af,
            arg2_m635fd6b743c8b9af,
            arg3_m635fd6b743c8b9af,
            arg4_m635fd6b743c8b9af,
            arg5_m635fd6b743c8b9af,
            arg6_m635fd6b743c8b9af,
            arg7_m635fd6b743c8b9af
         );
      }

      boolean local10_6_m635fd6b743c8b9af = this.isWall(arg6_m635fd6b743c8b9af)
         || this.isWall(arg1_m635fd6b743c8b9af.getBlockState(arg3_m635fd6b743c8b9af.relative(arg4_m635fd6b743c8b9af.getOpposite())));
      return arg0_m635fd6b743c8b9af.setValue(IN_WALL, local10_6_m635fd6b743c8b9af);
   }
}
