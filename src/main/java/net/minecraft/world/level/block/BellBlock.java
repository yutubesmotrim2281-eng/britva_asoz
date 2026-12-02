package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import java.util.function.BiConsumer;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.entity.BellBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BellAttachType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BellBlock extends BaseEntityBlock {
   public static final MapCodec<BellBlock> CODEC = simpleCodec(BellBlock::new);
   public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
   public static final EnumProperty<BellAttachType> ATTACHMENT = BlockStateProperties.BELL_ATTACHMENT;
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
   private static final VoxelShape NORTH_SOUTH_FLOOR_SHAPE = Block.box(0.0, 0.0, 4.0, 16.0, 16.0, 12.0);
   private static final VoxelShape EAST_WEST_FLOOR_SHAPE = Block.box(4.0, 0.0, 0.0, 12.0, 16.0, 16.0);
   private static final VoxelShape BELL_TOP_SHAPE = Block.box(5.0, 6.0, 5.0, 11.0, 13.0, 11.0);
   private static final VoxelShape BELL_BOTTOM_SHAPE = Block.box(4.0, 4.0, 4.0, 12.0, 6.0, 12.0);
   private static final VoxelShape BELL_SHAPE = Shapes.or(BELL_BOTTOM_SHAPE, BELL_TOP_SHAPE);
   private static final VoxelShape NORTH_SOUTH_BETWEEN = Shapes.or(BELL_SHAPE, Block.box(7.0, 13.0, 0.0, 9.0, 15.0, 16.0));
   private static final VoxelShape EAST_WEST_BETWEEN = Shapes.or(BELL_SHAPE, Block.box(0.0, 13.0, 7.0, 16.0, 15.0, 9.0));
   private static final VoxelShape TO_WEST = Shapes.or(BELL_SHAPE, Block.box(0.0, 13.0, 7.0, 13.0, 15.0, 9.0));
   private static final VoxelShape TO_EAST = Shapes.or(BELL_SHAPE, Block.box(3.0, 13.0, 7.0, 16.0, 15.0, 9.0));
   private static final VoxelShape TO_NORTH = Shapes.or(BELL_SHAPE, Block.box(7.0, 13.0, 0.0, 9.0, 15.0, 13.0));
   private static final VoxelShape TO_SOUTH = Shapes.or(BELL_SHAPE, Block.box(7.0, 13.0, 3.0, 9.0, 15.0, 16.0));
   private static final VoxelShape CEILING_SHAPE = Shapes.or(BELL_SHAPE, Block.box(7.0, 13.0, 7.0, 9.0, 16.0, 9.0));
   public static final int EVENT_BELL_RING = 1;

   @Nullable
   @Override
   public BlockEntity newBlockEntity(BlockPos arg0_m6c949ba90bfb11f1, BlockState arg1_m6c949ba90bfb11f1) {
      return new BellBlockEntity(arg0_m6c949ba90bfb11f1, arg1_m6c949ba90bfb11f1);
   }

   private boolean isProperHit(BlockState arg0_m44289a9a913e8f78, Direction arg1_m44289a9a913e8f78, double arg2_m44289a9a913e8f78) {
      if (arg1_m44289a9a913e8f78.getAxis() != Direction.Axis.Y && !(arg2_m44289a9a913e8f78 > 0.8124F)) {
         Direction local5_1_m44289a9a913e8f78 = arg0_m44289a9a913e8f78.getValue(FACING);
         BellAttachType local6_2_m44289a9a913e8f78 = arg0_m44289a9a913e8f78.getValue(ATTACHMENT);
         switch (local6_2_m44289a9a913e8f78) {
            case FLOOR:
               return local5_1_m44289a9a913e8f78.getAxis() == arg1_m44289a9a913e8f78.getAxis();
            case SINGLE_WALL:
            case DOUBLE_WALL:
               return local5_1_m44289a9a913e8f78.getAxis() != arg1_m44289a9a913e8f78.getAxis();
            case CEILING:
               return true;
            default:
               return false;
         }
      } else {
         return false;
      }
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_m659825cd8861a659,
      Level arg1_m659825cd8861a659,
      BlockPos arg2_m659825cd8861a659,
      Player arg3_m659825cd8861a659,
      BlockHitResult arg4_m659825cd8861a659
   ) {
      return (InteractionResult)(
         this.onHit(arg1_m659825cd8861a659, arg0_m659825cd8861a659, arg4_m659825cd8861a659, arg3_m659825cd8861a659, true)
            ? InteractionResult.SUCCESS
            : InteractionResult.PASS
      );
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_mcc209d4ef01c43e9,
      LevelReader arg1_mcc209d4ef01c43e9,
      ScheduledTickAccess arg2_mcc209d4ef01c43e9,
      BlockPos arg3_mcc209d4ef01c43e9,
      Direction arg4_mcc209d4ef01c43e9,
      BlockPos arg5_mcc209d4ef01c43e9,
      BlockState arg6_mcc209d4ef01c43e9,
      RandomSource arg7_mcc209d4ef01c43e9
   ) {
      BellAttachType local9_1_mcc209d4ef01c43e9 = arg0_mcc209d4ef01c43e9.getValue(ATTACHMENT);
      Direction local10_2_mcc209d4ef01c43e9 = getConnectedDirection(arg0_mcc209d4ef01c43e9).getOpposite();
      if (local10_2_mcc209d4ef01c43e9 == arg4_mcc209d4ef01c43e9
         && !arg0_mcc209d4ef01c43e9.canSurvive(arg1_mcc209d4ef01c43e9, arg3_mcc209d4ef01c43e9)
         && local9_1_mcc209d4ef01c43e9 != BellAttachType.DOUBLE_WALL) {
         return Blocks.AIR.defaultBlockState();
      }

      if (arg4_mcc209d4ef01c43e9.getAxis() == arg0_mcc209d4ef01c43e9.getValue(FACING).getAxis()) {
         if (local9_1_mcc209d4ef01c43e9 == BellAttachType.DOUBLE_WALL
            && !arg6_mcc209d4ef01c43e9.isFaceSturdy(arg1_mcc209d4ef01c43e9, arg5_mcc209d4ef01c43e9, arg4_mcc209d4ef01c43e9)) {
            return arg0_mcc209d4ef01c43e9.setValue(ATTACHMENT, BellAttachType.SINGLE_WALL).setValue(FACING, arg4_mcc209d4ef01c43e9.getOpposite());
         }

         if (local9_1_mcc209d4ef01c43e9 == BellAttachType.SINGLE_WALL
            && local10_2_mcc209d4ef01c43e9.getOpposite() == arg4_mcc209d4ef01c43e9
            && arg6_mcc209d4ef01c43e9.isFaceSturdy(arg1_mcc209d4ef01c43e9, arg5_mcc209d4ef01c43e9, arg0_mcc209d4ef01c43e9.getValue(FACING))) {
            return arg0_mcc209d4ef01c43e9.setValue(ATTACHMENT, BellAttachType.DOUBLE_WALL);
         }
      }

      return super.updateShape(
         arg0_mcc209d4ef01c43e9,
         arg1_mcc209d4ef01c43e9,
         arg2_mcc209d4ef01c43e9,
         arg3_mcc209d4ef01c43e9,
         arg4_mcc209d4ef01c43e9,
         arg5_mcc209d4ef01c43e9,
         arg6_mcc209d4ef01c43e9,
         arg7_mcc209d4ef01c43e9
      );
   }

   @Override
   protected VoxelShape getCollisionShape(
      BlockState arg0_m08ee6c32b44e3943, BlockGetter arg1_m08ee6c32b44e3943, BlockPos arg2_m08ee6c32b44e3943, CollisionContext arg3_m08ee6c32b44e3943
   ) {
      return this.getVoxelShape(arg0_m08ee6c32b44e3943);
   }

   @Nullable
   @Override
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
      Level arg0_ma390ee502cde2cea, BlockState arg1_ma390ee502cde2cea, BlockEntityType<T> arg2_ma390ee502cde2cea
   ) {
      return createTickerHelper(
         arg2_ma390ee502cde2cea, BlockEntityType.BELL, arg0_ma390ee502cde2cea.isClientSide ? BellBlockEntity::clientTick : BellBlockEntity::serverTick
      );
   }

   @Override
   protected void onProjectileHit(
      Level arg0_m622035268102f81f, BlockState arg1_m622035268102f81f, BlockHitResult arg2_m622035268102f81f, Projectile arg3_m622035268102f81f
   ) {
      Entity local5_1_m622035268102f81f = arg3_m622035268102f81f.getOwner();
      Player local6_4_m622035268102f81f = local5_1_m622035268102f81f instanceof Player ? (Player)local5_1_m622035268102f81f : null;
      this.onHit(arg0_m622035268102f81f, arg1_m622035268102f81f, arg2_m622035268102f81f, local6_4_m622035268102f81f, true);
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m015e01d83bcd5698) {
      Direction local2_1_m015e01d83bcd5698 = arg0_m015e01d83bcd5698.getClickedFace();
      BlockPos local3_2_m015e01d83bcd5698 = arg0_m015e01d83bcd5698.getClickedPos();
      Level local4_3_m015e01d83bcd5698 = arg0_m015e01d83bcd5698.getLevel();
      Direction.Axis local5_4_m015e01d83bcd5698 = local2_1_m015e01d83bcd5698.getAxis();
      if (local5_4_m015e01d83bcd5698 == Direction.Axis.Y) {
         BlockState local6_7_m015e01d83bcd5698 = this.defaultBlockState()
            .setValue(ATTACHMENT, local2_1_m015e01d83bcd5698 == Direction.DOWN ? BellAttachType.CEILING : BellAttachType.FLOOR)
            .setValue(FACING, arg0_m015e01d83bcd5698.getHorizontalDirection());
         if (local6_7_m015e01d83bcd5698.canSurvive(arg0_m015e01d83bcd5698.getLevel(), local3_2_m015e01d83bcd5698)) {
            return local6_7_m015e01d83bcd5698;
         }
      } else {
         boolean local6_14_m015e01d83bcd5698 = local5_4_m015e01d83bcd5698 == Direction.Axis.X
               && local4_3_m015e01d83bcd5698.getBlockState(local3_2_m015e01d83bcd5698.west())
                  .isFaceSturdy(local4_3_m015e01d83bcd5698, local3_2_m015e01d83bcd5698.west(), Direction.EAST)
               && local4_3_m015e01d83bcd5698.getBlockState(local3_2_m015e01d83bcd5698.east())
                  .isFaceSturdy(local4_3_m015e01d83bcd5698, local3_2_m015e01d83bcd5698.east(), Direction.WEST)
            || local5_4_m015e01d83bcd5698 == Direction.Axis.Z
               && local4_3_m015e01d83bcd5698.getBlockState(local3_2_m015e01d83bcd5698.north())
                  .isFaceSturdy(local4_3_m015e01d83bcd5698, local3_2_m015e01d83bcd5698.north(), Direction.SOUTH)
               && local4_3_m015e01d83bcd5698.getBlockState(local3_2_m015e01d83bcd5698.south())
                  .isFaceSturdy(local4_3_m015e01d83bcd5698, local3_2_m015e01d83bcd5698.south(), Direction.NORTH);
         BlockState local7_17_m015e01d83bcd5698 = this.defaultBlockState()
            .setValue(FACING, local2_1_m015e01d83bcd5698.getOpposite())
            .setValue(ATTACHMENT, local6_14_m015e01d83bcd5698 ? BellAttachType.DOUBLE_WALL : BellAttachType.SINGLE_WALL);
         if (local7_17_m015e01d83bcd5698.canSurvive(arg0_m015e01d83bcd5698.getLevel(), arg0_m015e01d83bcd5698.getClickedPos())) {
            return local7_17_m015e01d83bcd5698;
         }

         boolean local8_19_m015e01d83bcd5698 = local4_3_m015e01d83bcd5698.getBlockState(local3_2_m015e01d83bcd5698.below())
            .isFaceSturdy(local4_3_m015e01d83bcd5698, local3_2_m015e01d83bcd5698.below(), Direction.UP);
         local7_17_m015e01d83bcd5698 = local7_17_m015e01d83bcd5698.setValue(
            ATTACHMENT, local8_19_m015e01d83bcd5698 ? BellAttachType.FLOOR : BellAttachType.CEILING
         );
         if (local7_17_m015e01d83bcd5698.canSurvive(arg0_m015e01d83bcd5698.getLevel(), arg0_m015e01d83bcd5698.getClickedPos())) {
            return local7_17_m015e01d83bcd5698;
         }
      }

      return null;
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_m22dd209a08c06eee, PathComputationType arg1_m22dd209a08c06eee) {
      return false;
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_mf2000634d8c0a3b8) {
      arg0_mf2000634d8c0a3b8.add(FACING, ATTACHMENT, POWERED);
   }

   @Override
   protected boolean canSurvive(BlockState arg0_m758af148a9032820, LevelReader arg1_m758af148a9032820, BlockPos arg2_m758af148a9032820) {
      Direction local4_1_m758af148a9032820 = getConnectedDirection(arg0_m758af148a9032820).getOpposite();
      return local4_1_m758af148a9032820 == Direction.UP
         ? Block.canSupportCenter(arg1_m758af148a9032820, arg2_m758af148a9032820.above(), Direction.DOWN)
         : FaceAttachedHorizontalDirectionalBlock.canAttach(arg1_m758af148a9032820, arg2_m758af148a9032820, local4_1_m758af148a9032820);
   }

   private VoxelShape getVoxelShape(BlockState arg0_m2c1cac85452b788e) {
      Direction local2_1_m2c1cac85452b788e = arg0_m2c1cac85452b788e.getValue(FACING);
      BellAttachType local3_2_m2c1cac85452b788e = arg0_m2c1cac85452b788e.getValue(ATTACHMENT);
      if (local3_2_m2c1cac85452b788e == BellAttachType.FLOOR) {
         return local2_1_m2c1cac85452b788e != Direction.NORTH && local2_1_m2c1cac85452b788e != Direction.SOUTH
            ? EAST_WEST_FLOOR_SHAPE
            : NORTH_SOUTH_FLOOR_SHAPE;
      }

      if (local3_2_m2c1cac85452b788e == BellAttachType.CEILING) {
         return CEILING_SHAPE;
      }

      if (local3_2_m2c1cac85452b788e != BellAttachType.DOUBLE_WALL) {
         if (local2_1_m2c1cac85452b788e == Direction.NORTH) {
            return TO_NORTH;
         } else if (local2_1_m2c1cac85452b788e == Direction.SOUTH) {
            return TO_SOUTH;
         } else {
            return local2_1_m2c1cac85452b788e == Direction.EAST ? TO_EAST : TO_WEST;
         }
      } else {
         return local2_1_m2c1cac85452b788e != Direction.NORTH && local2_1_m2c1cac85452b788e != Direction.SOUTH ? EAST_WEST_BETWEEN : NORTH_SOUTH_BETWEEN;
      }
   }

   public BellBlock(BlockBehaviour.Properties arg0_ma9409414845e49d1) {
      super(arg0_ma9409414845e49d1);
      this.registerDefaultState(
         this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(ATTACHMENT, BellAttachType.FLOOR).setValue(POWERED, false)
      );
   }

   @Override
   public BlockState rotate(BlockState arg0_md1c5bd3ff1da53f7, Rotation arg1_md1c5bd3ff1da53f7) {
      return arg0_md1c5bd3ff1da53f7.setValue(FACING, arg1_md1c5bd3ff1da53f7.rotate(arg0_md1c5bd3ff1da53f7.getValue(FACING)));
   }

   @Override
   protected void neighborChanged(
      BlockState arg0_m350ebd8ef30baddf,
      Level arg1_m350ebd8ef30baddf,
      BlockPos arg2_m350ebd8ef30baddf,
      Block arg3_m350ebd8ef30baddf,
      @Nullable Orientation arg4_m350ebd8ef30baddf,
      boolean arg5_m350ebd8ef30baddf
   ) {
      boolean local7_1_m350ebd8ef30baddf = arg1_m350ebd8ef30baddf.hasNeighborSignal(arg2_m350ebd8ef30baddf);
      if (local7_1_m350ebd8ef30baddf != arg0_m350ebd8ef30baddf.getValue(POWERED)) {
         if (local7_1_m350ebd8ef30baddf) {
            this.attemptToRing(arg1_m350ebd8ef30baddf, arg2_m350ebd8ef30baddf, null);
         }

         arg1_m350ebd8ef30baddf.setBlock(arg2_m350ebd8ef30baddf, arg0_m350ebd8ef30baddf.setValue(POWERED, local7_1_m350ebd8ef30baddf), 3);
      }
   }

   @Override
   protected void onExplosionHit(
      BlockState arg0_m15582ab07a803e59,
      ServerLevel arg1_m15582ab07a803e59,
      BlockPos arg2_m15582ab07a803e59,
      Explosion arg3_m15582ab07a803e59,
      BiConsumer<ItemStack, BlockPos> arg4_m15582ab07a803e59
   ) {
      if (arg3_m15582ab07a803e59.canTriggerBlocks()) {
         this.attemptToRing(arg1_m15582ab07a803e59, arg2_m15582ab07a803e59, null);
      }

      super.onExplosionHit(arg0_m15582ab07a803e59, arg1_m15582ab07a803e59, arg2_m15582ab07a803e59, arg3_m15582ab07a803e59, arg4_m15582ab07a803e59);
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m89343b5ef221ade4, BlockGetter arg1_m89343b5ef221ade4, BlockPos arg2_m89343b5ef221ade4, CollisionContext arg3_m89343b5ef221ade4
   ) {
      return this.getVoxelShape(arg0_m89343b5ef221ade4);
   }

   public boolean onHit(
      Level arg0_m9aae60cb86f46018,
      BlockState arg1_m9aae60cb86f46018,
      BlockHitResult arg2_m9aae60cb86f46018,
      @Nullable Player arg3_m9aae60cb86f46018,
      boolean arg4_m9aae60cb86f46018
   ) {
      Direction local6_1_m9aae60cb86f46018 = arg2_m9aae60cb86f46018.getDirection();
      BlockPos local7_2_m9aae60cb86f46018 = arg2_m9aae60cb86f46018.getBlockPos();
      boolean local8_6_m9aae60cb86f46018 = !arg4_m9aae60cb86f46018
         || this.isProperHit(arg1_m9aae60cb86f46018, local6_1_m9aae60cb86f46018, arg2_m9aae60cb86f46018.getLocation().y - local7_2_m9aae60cb86f46018.getY());
      if (local8_6_m9aae60cb86f46018) {
         boolean local9_7_m9aae60cb86f46018 = this.attemptToRing(
            arg3_m9aae60cb86f46018, arg0_m9aae60cb86f46018, local7_2_m9aae60cb86f46018, local6_1_m9aae60cb86f46018
         );
         if (local9_7_m9aae60cb86f46018 && arg3_m9aae60cb86f46018 != null) {
            arg3_m9aae60cb86f46018.awardStat(Stats.BELL_RING);
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public MapCodec<BellBlock> codec() {
      return CODEC;
   }

   public boolean attemptToRing(
      @Nullable Entity arg0_m0ff1079bfee19890, Level arg1_m0ff1079bfee19890, BlockPos arg2_m0ff1079bfee19890, @Nullable Direction arg3_m0ff1079bfee19890
   ) {
      BlockEntity local5_1_m0ff1079bfee19890 = arg1_m0ff1079bfee19890.getBlockEntity(arg2_m0ff1079bfee19890);
      if (!arg1_m0ff1079bfee19890.isClientSide && local5_1_m0ff1079bfee19890 instanceof BellBlockEntity) {
         if (arg3_m0ff1079bfee19890 == null) {
            arg3_m0ff1079bfee19890 = arg1_m0ff1079bfee19890.getBlockState(arg2_m0ff1079bfee19890).getValue(FACING);
         }

         ((BellBlockEntity)local5_1_m0ff1079bfee19890).onHit(arg3_m0ff1079bfee19890);
         arg1_m0ff1079bfee19890.playSound((Player)null, arg2_m0ff1079bfee19890, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 2.0F, 1.0F);
         arg1_m0ff1079bfee19890.gameEvent(arg0_m0ff1079bfee19890, GameEvent.BLOCK_CHANGE, arg2_m0ff1079bfee19890);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public BlockState mirror(BlockState arg0_m50b44a45152e0292, Mirror arg1_m50b44a45152e0292) {
      return arg0_m50b44a45152e0292.rotate(arg1_m50b44a45152e0292.getRotation(arg0_m50b44a45152e0292.getValue(FACING)));
   }

   public boolean attemptToRing(Level arg0_m349ed8c8ae890454, BlockPos arg1_m349ed8c8ae890454, @Nullable Direction arg2_m349ed8c8ae890454) {
      return this.attemptToRing(null, arg0_m349ed8c8ae890454, arg1_m349ed8c8ae890454, arg2_m349ed8c8ae890454);
   }

   private static Direction getConnectedDirection(BlockState arg0_mc66c5ce527e81787) {
      switch ((BellAttachType)arg0_mc66c5ce527e81787.getValue(ATTACHMENT)) {
         case FLOOR:
            return Direction.UP;
         case CEILING:
            return Direction.DOWN;
         default:
            return arg0_mc66c5ce527e81787.getValue(FACING).getOpposite();
      }
   }
}
