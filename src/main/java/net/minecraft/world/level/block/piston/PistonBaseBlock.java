package net.minecraft.world.level.block.piston;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SignalGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.PistonType;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class PistonBaseBlock extends DirectionalBlock {
   public static final MapCodec<PistonBaseBlock> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m86ca8949e4eb07fa -> arg0_m86ca8949e4eb07fa.group(
            Codec.BOOL.fieldOf("sticky").forGetter(arg0_m2606f6d4926e7328 -> arg0_m2606f6d4926e7328.isSticky), propertiesCodec()
         )
         .apply(arg0_m86ca8949e4eb07fa, PistonBaseBlock::new)
   );
   public static final BooleanProperty EXTENDED = BlockStateProperties.EXTENDED;
   public static final int TRIGGER_EXTEND = 0;
   public static final int TRIGGER_CONTRACT = 1;
   public static final int TRIGGER_DROP = 2;
   public static final float PLATFORM_THICKNESS = 4.0F;
   protected static final VoxelShape EAST_AABB = Block.box(0.0, 0.0, 0.0, 12.0, 16.0, 16.0);
   protected static final VoxelShape WEST_AABB = Block.box(4.0, 0.0, 0.0, 16.0, 16.0, 16.0);
   protected static final VoxelShape SOUTH_AABB = Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 12.0);
   protected static final VoxelShape NORTH_AABB = Block.box(0.0, 0.0, 4.0, 16.0, 16.0, 16.0);
   protected static final VoxelShape UP_AABB = Block.box(0.0, 0.0, 0.0, 16.0, 12.0, 16.0);
   protected static final VoxelShape DOWN_AABB = Block.box(0.0, 4.0, 0.0, 16.0, 16.0, 16.0);
   private final boolean isSticky;

   @Override
   protected boolean useShapeForLightOcclusion(BlockState arg0_mf3a71876d1c6ff7c) {
      return arg0_mf3a71876d1c6ff7c.getValue(EXTENDED);
   }

   @Override
   protected boolean triggerEvent(
      BlockState arg0_mac3d2d017570a39e, Level arg1_mac3d2d017570a39e, BlockPos arg2_mac3d2d017570a39e, int arg3_mac3d2d017570a39e, int arg4_mac3d2d017570a39e
   ) {
      Direction local6_1_mac3d2d017570a39e = arg0_mac3d2d017570a39e.getValue(FACING);
      BlockState local7_2_mac3d2d017570a39e = arg0_mac3d2d017570a39e.setValue(EXTENDED, true);
      if (!arg1_mac3d2d017570a39e.isClientSide) {
         boolean local8_3_mac3d2d017570a39e = this.getNeighborSignal(arg1_mac3d2d017570a39e, arg2_mac3d2d017570a39e, local6_1_mac3d2d017570a39e);
         if (local8_3_mac3d2d017570a39e && (arg3_mac3d2d017570a39e == 1 || arg3_mac3d2d017570a39e == 2)) {
            arg1_mac3d2d017570a39e.setBlock(arg2_mac3d2d017570a39e, local7_2_mac3d2d017570a39e, 2);
            return false;
         }

         if (!local8_3_mac3d2d017570a39e && arg3_mac3d2d017570a39e == 0) {
            return false;
         }
      }

      if (arg3_mac3d2d017570a39e == 0) {
         if (!this.moveBlocks(arg1_mac3d2d017570a39e, arg2_mac3d2d017570a39e, local6_1_mac3d2d017570a39e, true)) {
            return false;
         }

         arg1_mac3d2d017570a39e.setBlock(arg2_mac3d2d017570a39e, local7_2_mac3d2d017570a39e, 67);
         arg1_mac3d2d017570a39e.playSound(
            (Player)null, arg2_mac3d2d017570a39e, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.5F, arg1_mac3d2d017570a39e.random.nextFloat() * 0.25F + 0.6F
         );
         arg1_mac3d2d017570a39e.gameEvent(GameEvent.BLOCK_ACTIVATE, arg2_mac3d2d017570a39e, GameEvent.Context.of(local7_2_mac3d2d017570a39e));
      } else if (arg3_mac3d2d017570a39e == 1 || arg3_mac3d2d017570a39e == 2) {
         BlockEntity local8_10_mac3d2d017570a39e = arg1_mac3d2d017570a39e.getBlockEntity(arg2_mac3d2d017570a39e.relative(local6_1_mac3d2d017570a39e));
         if (local8_10_mac3d2d017570a39e instanceof PistonMovingBlockEntity) {
            ((PistonMovingBlockEntity)local8_10_mac3d2d017570a39e).finalTick();
         }

         BlockState local9_14_mac3d2d017570a39e = Blocks.MOVING_PISTON
            .defaultBlockState()
            .setValue(MovingPistonBlock.FACING, local6_1_mac3d2d017570a39e)
            .setValue(MovingPistonBlock.TYPE, this.isSticky ? PistonType.STICKY : PistonType.DEFAULT);
         arg1_mac3d2d017570a39e.setBlock(arg2_mac3d2d017570a39e, local9_14_mac3d2d017570a39e, 20);
         arg1_mac3d2d017570a39e.setBlockEntity(
            MovingPistonBlock.newMovingBlockEntity(
               arg2_mac3d2d017570a39e,
               local9_14_mac3d2d017570a39e,
               this.defaultBlockState().setValue(FACING, Direction.from3DDataValue(arg4_mac3d2d017570a39e & 7)),
               local6_1_mac3d2d017570a39e,
               false,
               true
            )
         );
         arg1_mac3d2d017570a39e.blockUpdated(arg2_mac3d2d017570a39e, local9_14_mac3d2d017570a39e.getBlock());
         local9_14_mac3d2d017570a39e.updateNeighbourShapes(arg1_mac3d2d017570a39e, arg2_mac3d2d017570a39e, 2);
         if (this.isSticky) {
            BlockPos local10_15_mac3d2d017570a39e = arg2_mac3d2d017570a39e.offset(
               local6_1_mac3d2d017570a39e.getStepX() * 2, local6_1_mac3d2d017570a39e.getStepY() * 2, local6_1_mac3d2d017570a39e.getStepZ() * 2
            );
            BlockState local11_16_mac3d2d017570a39e = arg1_mac3d2d017570a39e.getBlockState(local10_15_mac3d2d017570a39e);
            boolean local12_17_mac3d2d017570a39e = false;
            if (local11_16_mac3d2d017570a39e.is(Blocks.MOVING_PISTON)
               && arg1_mac3d2d017570a39e.getBlockEntity(local10_15_mac3d2d017570a39e) instanceof PistonMovingBlockEntity local13_18_mac3d2d017570a39e
               && local13_18_mac3d2d017570a39e.getDirection() == local6_1_mac3d2d017570a39e
               && local13_18_mac3d2d017570a39e.isExtending()) {
               local13_18_mac3d2d017570a39e.finalTick();
               local12_17_mac3d2d017570a39e = true;
            }

            if (!local12_17_mac3d2d017570a39e) {
               if (arg3_mac3d2d017570a39e == 1
                  && !local11_16_mac3d2d017570a39e.isAir()
                  && isPushable(
                     local11_16_mac3d2d017570a39e,
                     arg1_mac3d2d017570a39e,
                     local10_15_mac3d2d017570a39e,
                     local6_1_mac3d2d017570a39e.getOpposite(),
                     false,
                     local6_1_mac3d2d017570a39e
                  )
                  && (
                     local11_16_mac3d2d017570a39e.getPistonPushReaction() == PushReaction.NORMAL
                        || local11_16_mac3d2d017570a39e.is(Blocks.PISTON)
                        || local11_16_mac3d2d017570a39e.is(Blocks.STICKY_PISTON)
                  )) {
                  this.moveBlocks(arg1_mac3d2d017570a39e, arg2_mac3d2d017570a39e, local6_1_mac3d2d017570a39e, false);
               } else {
                  arg1_mac3d2d017570a39e.removeBlock(arg2_mac3d2d017570a39e.relative(local6_1_mac3d2d017570a39e), false);
               }
            }
         } else {
            arg1_mac3d2d017570a39e.removeBlock(arg2_mac3d2d017570a39e.relative(local6_1_mac3d2d017570a39e), false);
         }

         arg1_mac3d2d017570a39e.playSound(
            (Player)null,
            arg2_mac3d2d017570a39e,
            SoundEvents.PISTON_CONTRACT,
            SoundSource.BLOCKS,
            0.5F,
            arg1_mac3d2d017570a39e.random.nextFloat() * 0.15F + 0.6F
         );
         arg1_mac3d2d017570a39e.gameEvent(GameEvent.BLOCK_DEACTIVATE, arg2_mac3d2d017570a39e, GameEvent.Context.of(local9_14_mac3d2d017570a39e));
      }

      return true;
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_med4d8349c4a632e0) {
      return this.defaultBlockState().setValue(FACING, arg0_med4d8349c4a632e0.getNearestLookingDirection().getOpposite()).setValue(EXTENDED, false);
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m4543ec45754b829f, BlockGetter arg1_m4543ec45754b829f, BlockPos arg2_m4543ec45754b829f, CollisionContext arg3_m4543ec45754b829f
   ) {
      if (arg0_m4543ec45754b829f.getValue(EXTENDED)) {
         switch ((Direction)arg0_m4543ec45754b829f.getValue(FACING)) {
            case DOWN:
               return DOWN_AABB;
            case UP:
            default:
               return UP_AABB;
            case NORTH:
               return NORTH_AABB;
            case SOUTH:
               return SOUTH_AABB;
            case WEST:
               return WEST_AABB;
            case EAST:
               return EAST_AABB;
         }
      } else {
         return Shapes.block();
      }
   }

   @Override
   protected void neighborChanged(
      BlockState arg0_m5cd48db34b5d091a,
      Level arg1_m5cd48db34b5d091a,
      BlockPos arg2_m5cd48db34b5d091a,
      Block arg3_m5cd48db34b5d091a,
      @Nullable Orientation arg4_m5cd48db34b5d091a,
      boolean arg5_m5cd48db34b5d091a
   ) {
      if (!arg1_m5cd48db34b5d091a.isClientSide) {
         this.checkIfExtend(arg1_m5cd48db34b5d091a, arg2_m5cd48db34b5d091a, arg0_m5cd48db34b5d091a);
      }
   }

   private void checkIfExtend(Level arg0_m0cdc5452b519f1fb, BlockPos arg1_m0cdc5452b519f1fb, BlockState arg2_m0cdc5452b519f1fb) {
      Direction local4_1_m0cdc5452b519f1fb = arg2_m0cdc5452b519f1fb.getValue(FACING);
      boolean local5_2_m0cdc5452b519f1fb = this.getNeighborSignal(arg0_m0cdc5452b519f1fb, arg1_m0cdc5452b519f1fb, local4_1_m0cdc5452b519f1fb);
      if (local5_2_m0cdc5452b519f1fb && !arg2_m0cdc5452b519f1fb.getValue(EXTENDED)) {
         if (new PistonStructureResolver(arg0_m0cdc5452b519f1fb, arg1_m0cdc5452b519f1fb, local4_1_m0cdc5452b519f1fb, true).resolve()) {
            arg0_m0cdc5452b519f1fb.blockEvent(arg1_m0cdc5452b519f1fb, this, 0, local4_1_m0cdc5452b519f1fb.get3DDataValue());
         }
      } else if (!local5_2_m0cdc5452b519f1fb && arg2_m0cdc5452b519f1fb.getValue(EXTENDED)) {
         BlockPos local6_4_m0cdc5452b519f1fb = arg1_m0cdc5452b519f1fb.relative(local4_1_m0cdc5452b519f1fb, 2);
         BlockState local7_5_m0cdc5452b519f1fb = arg0_m0cdc5452b519f1fb.getBlockState(local6_4_m0cdc5452b519f1fb);
         int local8_6_m0cdc5452b519f1fb = 1;
         if (local7_5_m0cdc5452b519f1fb.is(Blocks.MOVING_PISTON)
            && local7_5_m0cdc5452b519f1fb.getValue(FACING) == local4_1_m0cdc5452b519f1fb
            && arg0_m0cdc5452b519f1fb.getBlockEntity(local6_4_m0cdc5452b519f1fb) instanceof PistonMovingBlockEntity local9_7_m0cdc5452b519f1fb
            && local9_7_m0cdc5452b519f1fb.isExtending()
            && (
               local9_7_m0cdc5452b519f1fb.getProgress(0.0F) < 0.5F
                  || arg0_m0cdc5452b519f1fb.getGameTime() == local9_7_m0cdc5452b519f1fb.getLastTicked()
                  || ((ServerLevel)arg0_m0cdc5452b519f1fb).isHandlingTick()
            )) {
            local8_6_m0cdc5452b519f1fb = 2;
         }

         arg0_m0cdc5452b519f1fb.blockEvent(arg1_m0cdc5452b519f1fb, this, local8_6_m0cdc5452b519f1fb, local4_1_m0cdc5452b519f1fb.get3DDataValue());
      }
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_m216677206c130a0f, PathComputationType arg1_m216677206c130a0f) {
      return false;
   }

   @Override
   protected BlockState rotate(BlockState arg0_m1924d89b2e13b8a0, Rotation arg1_m1924d89b2e13b8a0) {
      return arg0_m1924d89b2e13b8a0.setValue(FACING, arg1_m1924d89b2e13b8a0.rotate(arg0_m1924d89b2e13b8a0.getValue(FACING)));
   }

   public PistonBaseBlock(boolean arg0_m6e72a9090716f530, BlockBehaviour.Properties arg1_m6e72a9090716f530) {
      super(arg1_m6e72a9090716f530);
      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(EXTENDED, false));
      this.isSticky = arg0_m6e72a9090716f530;
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_mb1d10a3b6d412abd) {
      arg0_mb1d10a3b6d412abd.add(FACING, EXTENDED);
   }

   @Override
   public void setPlacedBy(
      Level arg0_ma7c922477f415b8b,
      BlockPos arg1_ma7c922477f415b8b,
      BlockState arg2_ma7c922477f415b8b,
      LivingEntity arg3_ma7c922477f415b8b,
      ItemStack arg4_ma7c922477f415b8b
   ) {
      if (!arg0_ma7c922477f415b8b.isClientSide) {
         this.checkIfExtend(arg0_ma7c922477f415b8b, arg1_ma7c922477f415b8b, arg2_ma7c922477f415b8b);
      }
   }

   @Override
   public MapCodec<PistonBaseBlock> codec() {
      return CODEC;
   }

   public static boolean isPushable(
      BlockState arg0_mc6044eace43cd48b,
      Level arg1_mc6044eace43cd48b,
      BlockPos arg2_mc6044eace43cd48b,
      Direction arg3_mc6044eace43cd48b,
      boolean arg4_mc6044eace43cd48b,
      Direction arg5_mc6044eace43cd48b
   ) {
      if (arg2_mc6044eace43cd48b.getY() < arg1_mc6044eace43cd48b.getMinY()
         || arg2_mc6044eace43cd48b.getY() > arg1_mc6044eace43cd48b.getMaxY()
         || !arg1_mc6044eace43cd48b.getWorldBorder().isWithinBounds(arg2_mc6044eace43cd48b)) {
         return false;
      }

      if (arg0_mc6044eace43cd48b.isAir()) {
         return true;
      }

      if (arg0_mc6044eace43cd48b.is(Blocks.OBSIDIAN)
         || arg0_mc6044eace43cd48b.is(Blocks.CRYING_OBSIDIAN)
         || arg0_mc6044eace43cd48b.is(Blocks.RESPAWN_ANCHOR)
         || arg0_mc6044eace43cd48b.is(Blocks.REINFORCED_DEEPSLATE)) {
         return false;
      }

      if (arg3_mc6044eace43cd48b == Direction.DOWN && arg2_mc6044eace43cd48b.getY() == arg1_mc6044eace43cd48b.getMinY()) {
         return false;
      }

      if (arg3_mc6044eace43cd48b == Direction.UP && arg2_mc6044eace43cd48b.getY() == arg1_mc6044eace43cd48b.getMaxY()) {
         return false;
      }

      if (!arg0_mc6044eace43cd48b.is(Blocks.PISTON) && !arg0_mc6044eace43cd48b.is(Blocks.STICKY_PISTON)) {
         if (arg0_mc6044eace43cd48b.getDestroySpeed(arg1_mc6044eace43cd48b, arg2_mc6044eace43cd48b) == -1.0F) {
            return false;
         }

         switch (arg0_mc6044eace43cd48b.getPistonPushReaction()) {
            case BLOCK:
               return false;
            case DESTROY:
               return arg4_mc6044eace43cd48b;
            case PUSH_ONLY:
               return arg3_mc6044eace43cd48b == arg5_mc6044eace43cd48b;
         }
      } else if (arg0_mc6044eace43cd48b.getValue(EXTENDED)) {
         return false;
      }

      return !arg0_mc6044eace43cd48b.hasBlockEntity();
   }

   private boolean getNeighborSignal(SignalGetter arg0_m1d16f4272e1b5ff8, BlockPos arg1_m1d16f4272e1b5ff8, Direction arg2_m1d16f4272e1b5ff8) {
      for (Direction local7_2_m1d16f4272e1b5ff8 : Direction.values()) {
         if (local7_2_m1d16f4272e1b5ff8 != arg2_m1d16f4272e1b5ff8
            && arg0_m1d16f4272e1b5ff8.hasSignal(arg1_m1d16f4272e1b5ff8.relative(local7_2_m1d16f4272e1b5ff8), local7_2_m1d16f4272e1b5ff8)) {
            return true;
         }
      }

      if (arg0_m1d16f4272e1b5ff8.hasSignal(arg1_m1d16f4272e1b5ff8, Direction.DOWN)) {
         return true;
      }

      BlockPos local4_6_m1d16f4272e1b5ff8 = arg1_m1d16f4272e1b5ff8.above();

      for (Direction local8_8_m1d16f4272e1b5ff8 : Direction.values()) {
         if (local8_8_m1d16f4272e1b5ff8 != Direction.DOWN
            && arg0_m1d16f4272e1b5ff8.hasSignal(local4_6_m1d16f4272e1b5ff8.relative(local8_8_m1d16f4272e1b5ff8), local8_8_m1d16f4272e1b5ff8)) {
            return true;
         }
      }

      return false;
   }

   private boolean moveBlocks(Level arg0_mea63a659aabb2291, BlockPos arg1_mea63a659aabb2291, Direction arg2_mea63a659aabb2291, boolean arg3_mea63a659aabb2291) {
      BlockPos local5_1_mea63a659aabb2291 = arg1_mea63a659aabb2291.relative(arg2_mea63a659aabb2291);
      if (!arg3_mea63a659aabb2291 && arg0_mea63a659aabb2291.getBlockState(local5_1_mea63a659aabb2291).is(Blocks.PISTON_HEAD)) {
         arg0_mea63a659aabb2291.setBlock(local5_1_mea63a659aabb2291, Blocks.AIR.defaultBlockState(), 20);
      }

      PistonStructureResolver local6_3_mea63a659aabb2291 = new PistonStructureResolver(
         arg0_mea63a659aabb2291, arg1_mea63a659aabb2291, arg2_mea63a659aabb2291, arg3_mea63a659aabb2291
      );
      if (!local6_3_mea63a659aabb2291.resolve()) {
         return false;
      }

      Map<BlockPos, BlockState> local7_5_mea63a659aabb2291 = Maps.newHashMap();
      List<BlockPos> local8_6_mea63a659aabb2291 = local6_3_mea63a659aabb2291.getToPush();
      List<BlockState> local9_7_mea63a659aabb2291 = Lists.newArrayList();

      for (BlockPos local11_9_mea63a659aabb2291 : local8_6_mea63a659aabb2291) {
         BlockState local12_10_mea63a659aabb2291 = arg0_mea63a659aabb2291.getBlockState(local11_9_mea63a659aabb2291);
         local9_7_mea63a659aabb2291.add(local12_10_mea63a659aabb2291);
         local7_5_mea63a659aabb2291.put(local11_9_mea63a659aabb2291, local12_10_mea63a659aabb2291);
      }

      List<BlockPos> local10_13_mea63a659aabb2291 = local6_3_mea63a659aabb2291.getToDestroy();
      BlockState[] local11_14_mea63a659aabb2291 = new BlockState[local8_6_mea63a659aabb2291.size() + local10_13_mea63a659aabb2291.size()];
      Direction local12_17_mea63a659aabb2291 = arg3_mea63a659aabb2291 ? arg2_mea63a659aabb2291 : arg2_mea63a659aabb2291.getOpposite();
      int local13_18_mea63a659aabb2291 = 0;

      for (int local14_19_mea63a659aabb2291 = local10_13_mea63a659aabb2291.size() - 1; local14_19_mea63a659aabb2291 >= 0; local14_19_mea63a659aabb2291--) {
         BlockPos local15_20_mea63a659aabb2291 = local10_13_mea63a659aabb2291.get(local14_19_mea63a659aabb2291);
         BlockState local16_21_mea63a659aabb2291 = arg0_mea63a659aabb2291.getBlockState(local15_20_mea63a659aabb2291);
         BlockEntity local17_24_mea63a659aabb2291 = local16_21_mea63a659aabb2291.hasBlockEntity()
            ? arg0_mea63a659aabb2291.getBlockEntity(local15_20_mea63a659aabb2291)
            : null;
         dropResources(local16_21_mea63a659aabb2291, arg0_mea63a659aabb2291, local15_20_mea63a659aabb2291, local17_24_mea63a659aabb2291);
         arg0_mea63a659aabb2291.setBlock(local15_20_mea63a659aabb2291, Blocks.AIR.defaultBlockState(), 18);
         arg0_mea63a659aabb2291.gameEvent(GameEvent.BLOCK_DESTROY, local15_20_mea63a659aabb2291, GameEvent.Context.of(local16_21_mea63a659aabb2291));
         if (!local16_21_mea63a659aabb2291.is(BlockTags.FIRE)) {
            arg0_mea63a659aabb2291.addDestroyBlockEffect(local15_20_mea63a659aabb2291, local16_21_mea63a659aabb2291);
         }

         local11_14_mea63a659aabb2291[local13_18_mea63a659aabb2291++] = local16_21_mea63a659aabb2291;
      }

      for (int local14_28_mea63a659aabb2291 = local8_6_mea63a659aabb2291.size() - 1; local14_28_mea63a659aabb2291 >= 0; local14_28_mea63a659aabb2291--) {
         BlockPos local15_29_mea63a659aabb2291 = local8_6_mea63a659aabb2291.get(local14_28_mea63a659aabb2291);
         BlockState local16_30_mea63a659aabb2291 = arg0_mea63a659aabb2291.getBlockState(local15_29_mea63a659aabb2291);
         local15_29_mea63a659aabb2291 = local15_29_mea63a659aabb2291.relative(local12_17_mea63a659aabb2291);
         local7_5_mea63a659aabb2291.remove(local15_29_mea63a659aabb2291);
         BlockState local17_31_mea63a659aabb2291 = Blocks.MOVING_PISTON.defaultBlockState().setValue(FACING, arg2_mea63a659aabb2291);
         arg0_mea63a659aabb2291.setBlock(local15_29_mea63a659aabb2291, local17_31_mea63a659aabb2291, 68);
         arg0_mea63a659aabb2291.setBlockEntity(
            MovingPistonBlock.newMovingBlockEntity(
               local15_29_mea63a659aabb2291,
               local17_31_mea63a659aabb2291,
               local9_7_mea63a659aabb2291.get(local14_28_mea63a659aabb2291),
               arg2_mea63a659aabb2291,
               arg3_mea63a659aabb2291,
               false
            )
         );
         local11_14_mea63a659aabb2291[local13_18_mea63a659aabb2291++] = local16_30_mea63a659aabb2291;
      }

      if (arg3_mea63a659aabb2291) {
         PistonType local14_36_mea63a659aabb2291 = this.isSticky ? PistonType.STICKY : PistonType.DEFAULT;
         BlockState local15_37_mea63a659aabb2291 = Blocks.PISTON_HEAD
            .defaultBlockState()
            .setValue(PistonHeadBlock.FACING, arg2_mea63a659aabb2291)
            .setValue(PistonHeadBlock.TYPE, local14_36_mea63a659aabb2291);
         BlockState local16_40_mea63a659aabb2291 = Blocks.MOVING_PISTON
            .defaultBlockState()
            .setValue(MovingPistonBlock.FACING, arg2_mea63a659aabb2291)
            .setValue(MovingPistonBlock.TYPE, this.isSticky ? PistonType.STICKY : PistonType.DEFAULT);
         local7_5_mea63a659aabb2291.remove(local5_1_mea63a659aabb2291);
         arg0_mea63a659aabb2291.setBlock(local5_1_mea63a659aabb2291, local16_40_mea63a659aabb2291, 68);
         arg0_mea63a659aabb2291.setBlockEntity(
            MovingPistonBlock.newMovingBlockEntity(
               local5_1_mea63a659aabb2291, local16_40_mea63a659aabb2291, local15_37_mea63a659aabb2291, arg2_mea63a659aabb2291, true, true
            )
         );
      }

      BlockState local14_42_mea63a659aabb2291 = Blocks.AIR.defaultBlockState();

      for (BlockPos local16_44_mea63a659aabb2291 : local7_5_mea63a659aabb2291.keySet()) {
         arg0_mea63a659aabb2291.setBlock(local16_44_mea63a659aabb2291, local14_42_mea63a659aabb2291, 82);
      }

      for (Entry<BlockPos, BlockState> local16_48_mea63a659aabb2291 : local7_5_mea63a659aabb2291.entrySet()) {
         BlockPos local17_49_mea63a659aabb2291 = local16_48_mea63a659aabb2291.getKey();
         BlockState local18_50_mea63a659aabb2291 = local16_48_mea63a659aabb2291.getValue();
         local18_50_mea63a659aabb2291.updateIndirectNeighbourShapes(arg0_mea63a659aabb2291, local17_49_mea63a659aabb2291, 2);
         local14_42_mea63a659aabb2291.updateNeighbourShapes(arg0_mea63a659aabb2291, local17_49_mea63a659aabb2291, 2);
         local14_42_mea63a659aabb2291.updateIndirectNeighbourShapes(arg0_mea63a659aabb2291, local17_49_mea63a659aabb2291, 2);
      }

      Orientation local15_53_mea63a659aabb2291 = ExperimentalRedstoneUtils.initialOrientation(
         arg0_mea63a659aabb2291, local6_3_mea63a659aabb2291.getPushDirection(), null
      );
      local13_18_mea63a659aabb2291 = 0;

      for (int local16_54_mea63a659aabb2291 = local10_13_mea63a659aabb2291.size() - 1; local16_54_mea63a659aabb2291 >= 0; local16_54_mea63a659aabb2291--) {
         BlockState local17_55_mea63a659aabb2291 = local11_14_mea63a659aabb2291[local13_18_mea63a659aabb2291++];
         BlockPos local18_56_mea63a659aabb2291 = local10_13_mea63a659aabb2291.get(local16_54_mea63a659aabb2291);
         local17_55_mea63a659aabb2291.updateIndirectNeighbourShapes(arg0_mea63a659aabb2291, local18_56_mea63a659aabb2291, 2);
         arg0_mea63a659aabb2291.updateNeighborsAt(local18_56_mea63a659aabb2291, local17_55_mea63a659aabb2291.getBlock(), local15_53_mea63a659aabb2291);
      }

      for (int local16_59_mea63a659aabb2291 = local8_6_mea63a659aabb2291.size() - 1; local16_59_mea63a659aabb2291 >= 0; local16_59_mea63a659aabb2291--) {
         arg0_mea63a659aabb2291.updateNeighborsAt(
            local8_6_mea63a659aabb2291.get(local16_59_mea63a659aabb2291),
            local11_14_mea63a659aabb2291[local13_18_mea63a659aabb2291++].getBlock(),
            local15_53_mea63a659aabb2291
         );
      }

      if (arg3_mea63a659aabb2291) {
         arg0_mea63a659aabb2291.updateNeighborsAt(local5_1_mea63a659aabb2291, Blocks.PISTON_HEAD, local15_53_mea63a659aabb2291);
      }

      return true;
   }

   @Override
   protected void onPlace(
      BlockState arg0_m05e1b9315b862f76,
      Level arg1_m05e1b9315b862f76,
      BlockPos arg2_m05e1b9315b862f76,
      BlockState arg3_m05e1b9315b862f76,
      boolean arg4_m05e1b9315b862f76
   ) {
      if (!arg3_m05e1b9315b862f76.is(arg0_m05e1b9315b862f76.getBlock())
         && !arg1_m05e1b9315b862f76.isClientSide
         && arg1_m05e1b9315b862f76.getBlockEntity(arg2_m05e1b9315b862f76) == null) {
         this.checkIfExtend(arg1_m05e1b9315b862f76, arg2_m05e1b9315b862f76, arg0_m05e1b9315b862f76);
      }
   }

   @Override
   protected BlockState mirror(BlockState arg0_m53ae3399ba1e12b0, Mirror arg1_m53ae3399ba1e12b0) {
      return arg0_m53ae3399ba1e12b0.rotate(arg1_m53ae3399ba1e12b0.getRotation(arg0_m53ae3399ba1e12b0.getValue(FACING)));
   }
}
