package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class TripWireBlock extends Block {
   public static final MapCodec<TripWireBlock> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m92e69e7a275c3ec0 -> arg0_m92e69e7a275c3ec0.group(
            BuiltInRegistries.BLOCK.byNameCodec().fieldOf("hook").forGetter(arg0_m72a3f1850c388c11 -> arg0_m72a3f1850c388c11.hook), propertiesCodec()
         )
         .apply(arg0_m92e69e7a275c3ec0, TripWireBlock::new)
   );
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
   public static final BooleanProperty ATTACHED = BlockStateProperties.ATTACHED;
   public static final BooleanProperty DISARMED = BlockStateProperties.DISARMED;
   public static final BooleanProperty NORTH = PipeBlock.NORTH;
   public static final BooleanProperty EAST = PipeBlock.EAST;
   public static final BooleanProperty SOUTH = PipeBlock.SOUTH;
   public static final BooleanProperty WEST = PipeBlock.WEST;
   private static final Map<Direction, BooleanProperty> PROPERTY_BY_DIRECTION = CrossCollisionBlock.PROPERTY_BY_DIRECTION;
   protected static final VoxelShape AABB = Block.box(0.0, 1.0, 0.0, 16.0, 2.5, 16.0);
   protected static final VoxelShape NOT_ATTACHED_AABB = Block.box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0);
   private static final int RECHECK_PERIOD = 10;
   private final Block hook;

   public TripWireBlock(Block arg0_mb08eea4381c152cc, BlockBehaviour.Properties arg1_mb08eea4381c152cc) {
      super(arg1_mb08eea4381c152cc);
      this.registerDefaultState(
         this.stateDefinition
            .any()
            .setValue(POWERED, false)
            .setValue(ATTACHED, false)
            .setValue(DISARMED, false)
            .setValue(NORTH, false)
            .setValue(EAST, false)
            .setValue(SOUTH, false)
            .setValue(WEST, false)
      );
      this.hook = arg0_mb08eea4381c152cc;
   }

   @Override
   protected VoxelShape getEntityInsideCollisionShape(BlockState arg0_m683f42e767f6555c, Level arg1_m683f42e767f6555c, BlockPos arg2_m683f42e767f6555c) {
      return arg0_m683f42e767f6555c.getShape(arg1_m683f42e767f6555c, arg2_m683f42e767f6555c);
   }

   @Override
   protected BlockState mirror(BlockState arg0_m2125e67c1c4673a6, Mirror arg1_m2125e67c1c4673a6) {
      switch (arg1_m2125e67c1c4673a6) {
         case LEFT_RIGHT:
            return arg0_m2125e67c1c4673a6.setValue(NORTH, arg0_m2125e67c1c4673a6.getValue(SOUTH)).setValue(SOUTH, arg0_m2125e67c1c4673a6.getValue(NORTH));
         case FRONT_BACK:
            return arg0_m2125e67c1c4673a6.setValue(EAST, arg0_m2125e67c1c4673a6.getValue(WEST)).setValue(WEST, arg0_m2125e67c1c4673a6.getValue(EAST));
         default:
            return super.mirror(arg0_m2125e67c1c4673a6, arg1_m2125e67c1c4673a6);
      }
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_ma96d04c366b32624,
      LevelReader arg1_ma96d04c366b32624,
      ScheduledTickAccess arg2_ma96d04c366b32624,
      BlockPos arg3_ma96d04c366b32624,
      Direction arg4_ma96d04c366b32624,
      BlockPos arg5_ma96d04c366b32624,
      BlockState arg6_ma96d04c366b32624,
      RandomSource arg7_ma96d04c366b32624
   ) {
      return arg4_ma96d04c366b32624.getAxis().isHorizontal()
         ? arg0_ma96d04c366b32624.setValue(
            PROPERTY_BY_DIRECTION.get(arg4_ma96d04c366b32624), this.shouldConnectTo(arg6_ma96d04c366b32624, arg4_ma96d04c366b32624)
         )
         : super.updateShape(
            arg0_ma96d04c366b32624,
            arg1_ma96d04c366b32624,
            arg2_ma96d04c366b32624,
            arg3_ma96d04c366b32624,
            arg4_ma96d04c366b32624,
            arg5_ma96d04c366b32624,
            arg6_ma96d04c366b32624,
            arg7_ma96d04c366b32624
         );
   }

   private void updateSource(Level arg0_m0182f2c7b2f731d3, BlockPos arg1_m0182f2c7b2f731d3, BlockState arg2_m0182f2c7b2f731d3) {
      for (Direction local7_2_m0182f2c7b2f731d3 : new Direction[]{Direction.SOUTH, Direction.WEST}) {
         for (int local8_3_m0182f2c7b2f731d3 = 1; local8_3_m0182f2c7b2f731d3 < 42; local8_3_m0182f2c7b2f731d3++) {
            BlockPos local9_4_m0182f2c7b2f731d3 = arg1_m0182f2c7b2f731d3.relative(local7_2_m0182f2c7b2f731d3, local8_3_m0182f2c7b2f731d3);
            BlockState local10_5_m0182f2c7b2f731d3 = arg0_m0182f2c7b2f731d3.getBlockState(local9_4_m0182f2c7b2f731d3);
            if (local10_5_m0182f2c7b2f731d3.is(this.hook)) {
               if (local10_5_m0182f2c7b2f731d3.getValue(TripWireHookBlock.FACING) == local7_2_m0182f2c7b2f731d3.getOpposite()) {
                  TripWireHookBlock.calculateState(
                     arg0_m0182f2c7b2f731d3,
                     local9_4_m0182f2c7b2f731d3,
                     local10_5_m0182f2c7b2f731d3,
                     false,
                     true,
                     local8_3_m0182f2c7b2f731d3,
                     arg2_m0182f2c7b2f731d3
                  );
               }
               break;
            }

            if (!local10_5_m0182f2c7b2f731d3.is(this)) {
               break;
            }
         }
      }
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m9321c74b499361a0) {
      BlockGetter local2_1_m9321c74b499361a0 = arg0_m9321c74b499361a0.getLevel();
      BlockPos local3_2_m9321c74b499361a0 = arg0_m9321c74b499361a0.getClickedPos();
      return this.defaultBlockState()
         .setValue(NORTH, this.shouldConnectTo(local2_1_m9321c74b499361a0.getBlockState(local3_2_m9321c74b499361a0.north()), Direction.NORTH))
         .setValue(EAST, this.shouldConnectTo(local2_1_m9321c74b499361a0.getBlockState(local3_2_m9321c74b499361a0.east()), Direction.EAST))
         .setValue(SOUTH, this.shouldConnectTo(local2_1_m9321c74b499361a0.getBlockState(local3_2_m9321c74b499361a0.south()), Direction.SOUTH))
         .setValue(WEST, this.shouldConnectTo(local2_1_m9321c74b499361a0.getBlockState(local3_2_m9321c74b499361a0.west()), Direction.WEST));
   }

   @Override
   protected void entityInside(BlockState arg0_md659f8e264f783e7, Level arg1_md659f8e264f783e7, BlockPos arg2_md659f8e264f783e7, Entity arg3_md659f8e264f783e7) {
      if (!arg1_md659f8e264f783e7.isClientSide && !arg0_md659f8e264f783e7.getValue(POWERED)) {
         this.checkPressed(arg1_md659f8e264f783e7, arg2_md659f8e264f783e7, List.of(arg3_md659f8e264f783e7));
      }
   }

   @Override
   protected void tick(
      BlockState arg0_mea6e69ebf8f70ef4, ServerLevel arg1_mea6e69ebf8f70ef4, BlockPos arg2_mea6e69ebf8f70ef4, RandomSource arg3_mea6e69ebf8f70ef4
   ) {
      if (arg1_mea6e69ebf8f70ef4.getBlockState(arg2_mea6e69ebf8f70ef4).getValue(POWERED)) {
         this.checkPressed(arg1_mea6e69ebf8f70ef4, arg2_mea6e69ebf8f70ef4);
      }
   }

   @Override
   public BlockState playerWillDestroy(
      Level arg0_m65563c1a2fd83a9a, BlockPos arg1_m65563c1a2fd83a9a, BlockState arg2_m65563c1a2fd83a9a, Player arg3_m65563c1a2fd83a9a
   ) {
      if (!arg0_m65563c1a2fd83a9a.isClientSide
         && !arg3_m65563c1a2fd83a9a.getMainHandItem().isEmpty()
         && arg3_m65563c1a2fd83a9a.getMainHandItem().is(Items.SHEARS)) {
         arg0_m65563c1a2fd83a9a.setBlock(arg1_m65563c1a2fd83a9a, arg2_m65563c1a2fd83a9a.setValue(DISARMED, true), 4);
         arg0_m65563c1a2fd83a9a.gameEvent(arg3_m65563c1a2fd83a9a, GameEvent.SHEAR, arg1_m65563c1a2fd83a9a);
      }

      return super.playerWillDestroy(arg0_m65563c1a2fd83a9a, arg1_m65563c1a2fd83a9a, arg2_m65563c1a2fd83a9a, arg3_m65563c1a2fd83a9a);
   }

   @Override
   public MapCodec<TripWireBlock> codec() {
      return CODEC;
   }

   @Override
   protected BlockState rotate(BlockState arg0_m6925231a5d201b96, Rotation arg1_m6925231a5d201b96) {
      switch (arg1_m6925231a5d201b96) {
         case CLOCKWISE_180:
            return arg0_m6925231a5d201b96.setValue(NORTH, arg0_m6925231a5d201b96.getValue(SOUTH))
               .setValue(EAST, arg0_m6925231a5d201b96.getValue(WEST))
               .setValue(SOUTH, arg0_m6925231a5d201b96.getValue(NORTH))
               .setValue(WEST, arg0_m6925231a5d201b96.getValue(EAST));
         case COUNTERCLOCKWISE_90:
            return arg0_m6925231a5d201b96.setValue(NORTH, arg0_m6925231a5d201b96.getValue(EAST))
               .setValue(EAST, arg0_m6925231a5d201b96.getValue(SOUTH))
               .setValue(SOUTH, arg0_m6925231a5d201b96.getValue(WEST))
               .setValue(WEST, arg0_m6925231a5d201b96.getValue(NORTH));
         case CLOCKWISE_90:
            return arg0_m6925231a5d201b96.setValue(NORTH, arg0_m6925231a5d201b96.getValue(WEST))
               .setValue(EAST, arg0_m6925231a5d201b96.getValue(NORTH))
               .setValue(SOUTH, arg0_m6925231a5d201b96.getValue(EAST))
               .setValue(WEST, arg0_m6925231a5d201b96.getValue(SOUTH));
         default:
            return arg0_m6925231a5d201b96;
      }
   }

   private void checkPressed(Level arg0_m05d9340c21ca7407, BlockPos arg1_m05d9340c21ca7407, List<? extends Entity> arg2_m05d9340c21ca7407) {
      BlockState local4_1_m05d9340c21ca7407 = arg0_m05d9340c21ca7407.getBlockState(arg1_m05d9340c21ca7407);
      boolean local5_2_m05d9340c21ca7407 = local4_1_m05d9340c21ca7407.getValue(POWERED);
      boolean local6_3_m05d9340c21ca7407 = false;
      if (!arg2_m05d9340c21ca7407.isEmpty()) {
         for (Entity local8_5_m05d9340c21ca7407 : arg2_m05d9340c21ca7407) {
            if (!local8_5_m05d9340c21ca7407.isIgnoringBlockTriggers()) {
               local6_3_m05d9340c21ca7407 = true;
               break;
            }
         }
      }

      if (local6_3_m05d9340c21ca7407 != local5_2_m05d9340c21ca7407) {
         local4_1_m05d9340c21ca7407 = local4_1_m05d9340c21ca7407.setValue(POWERED, local6_3_m05d9340c21ca7407);
         arg0_m05d9340c21ca7407.setBlock(arg1_m05d9340c21ca7407, local4_1_m05d9340c21ca7407, 3);
         this.updateSource(arg0_m05d9340c21ca7407, arg1_m05d9340c21ca7407, local4_1_m05d9340c21ca7407);
      }

      if (local6_3_m05d9340c21ca7407) {
         arg0_m05d9340c21ca7407.scheduleTick(new BlockPos(arg1_m05d9340c21ca7407), this, 10);
      }
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m42f3df27cfad8204, BlockGetter arg1_m42f3df27cfad8204, BlockPos arg2_m42f3df27cfad8204, CollisionContext arg3_m42f3df27cfad8204
   ) {
      return arg0_m42f3df27cfad8204.getValue(ATTACHED) ? AABB : NOT_ATTACHED_AABB;
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_mda2316bf91dd31c9) {
      arg0_mda2316bf91dd31c9.add(POWERED, ATTACHED, DISARMED, NORTH, EAST, WEST, SOUTH);
   }

   private void checkPressed(Level arg0_m8553ca53d9fc7cc4, BlockPos arg1_m8553ca53d9fc7cc4) {
      BlockState local3_1_m8553ca53d9fc7cc4 = arg0_m8553ca53d9fc7cc4.getBlockState(arg1_m8553ca53d9fc7cc4);
      List<? extends Entity> local4_2_m8553ca53d9fc7cc4 = arg0_m8553ca53d9fc7cc4.getEntities(
         null, local3_1_m8553ca53d9fc7cc4.getShape(arg0_m8553ca53d9fc7cc4, arg1_m8553ca53d9fc7cc4).bounds().move(arg1_m8553ca53d9fc7cc4)
      );
      this.checkPressed(arg0_m8553ca53d9fc7cc4, arg1_m8553ca53d9fc7cc4, local4_2_m8553ca53d9fc7cc4);
   }

   @Override
   protected void onRemove(
      BlockState arg0_mb1f2b8955aec552e,
      Level arg1_mb1f2b8955aec552e,
      BlockPos arg2_mb1f2b8955aec552e,
      BlockState arg3_mb1f2b8955aec552e,
      boolean arg4_mb1f2b8955aec552e
   ) {
      if (!arg4_mb1f2b8955aec552e && !arg0_mb1f2b8955aec552e.is(arg3_mb1f2b8955aec552e.getBlock())) {
         this.updateSource(arg1_mb1f2b8955aec552e, arg2_mb1f2b8955aec552e, arg0_mb1f2b8955aec552e.setValue(POWERED, true));
      }
   }

   @Override
   protected void onPlace(
      BlockState arg0_m8e4c1192278c3d6f,
      Level arg1_m8e4c1192278c3d6f,
      BlockPos arg2_m8e4c1192278c3d6f,
      BlockState arg3_m8e4c1192278c3d6f,
      boolean arg4_m8e4c1192278c3d6f
   ) {
      if (!arg3_m8e4c1192278c3d6f.is(arg0_m8e4c1192278c3d6f.getBlock())) {
         this.updateSource(arg1_m8e4c1192278c3d6f, arg2_m8e4c1192278c3d6f, arg0_m8e4c1192278c3d6f);
      }
   }

   public boolean shouldConnectTo(BlockState arg0_md827c5e8ef8b61c0, Direction arg1_md827c5e8ef8b61c0) {
      return arg0_md827c5e8ef8b61c0.is(this.hook)
         ? arg0_md827c5e8ef8b61c0.getValue(TripWireHookBlock.FACING) == arg1_md827c5e8ef8b61c0.getOpposite()
         : arg0_md827c5e8ef8b61c0.is(this);
   }
}
