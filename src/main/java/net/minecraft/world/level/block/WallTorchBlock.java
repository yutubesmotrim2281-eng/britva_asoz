package net.minecraft.world.level.block;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class WallTorchBlock extends TorchBlock {
   public static final MapCodec<WallTorchBlock> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m192b7c03b0d40f3b -> arg0_m192b7c03b0d40f3b.group(
            PARTICLE_OPTIONS_FIELD.forGetter(arg0_me24fb72b16e34068 -> arg0_me24fb72b16e34068.flameParticle), propertiesCodec()
         )
         .apply(arg0_m192b7c03b0d40f3b, WallTorchBlock::new)
   );
   public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
   protected static final float AABB_OFFSET = 2.5F;
   private static final Map<Direction, VoxelShape> AABBS = Maps.newEnumMap(
      ImmutableMap.of(
         Direction.NORTH,
         Block.box(5.5, 3.0, 11.0, 10.5, 13.0, 16.0),
         Direction.SOUTH,
         Block.box(5.5, 3.0, 0.0, 10.5, 13.0, 5.0),
         Direction.WEST,
         Block.box(11.0, 3.0, 5.5, 16.0, 13.0, 10.5),
         Direction.EAST,
         Block.box(0.0, 3.0, 5.5, 5.0, 13.0, 10.5)
      )
   );

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m2e7204cb68b1c638) {
      BlockState local2_1_m2e7204cb68b1c638 = this.defaultBlockState();
      LevelReader local3_2_m2e7204cb68b1c638 = arg0_m2e7204cb68b1c638.getLevel();
      BlockPos local4_3_m2e7204cb68b1c638 = arg0_m2e7204cb68b1c638.getClickedPos();
      Direction[] local5_4_m2e7204cb68b1c638 = arg0_m2e7204cb68b1c638.getNearestLookingDirections();

      for (Direction local9_6_m2e7204cb68b1c638 : local5_4_m2e7204cb68b1c638) {
         if (local9_6_m2e7204cb68b1c638.getAxis().isHorizontal()) {
            Direction local10_7_m2e7204cb68b1c638 = local9_6_m2e7204cb68b1c638.getOpposite();
            local2_1_m2e7204cb68b1c638 = local2_1_m2e7204cb68b1c638.setValue(FACING, local10_7_m2e7204cb68b1c638);
            if (local2_1_m2e7204cb68b1c638.canSurvive(local3_2_m2e7204cb68b1c638, local4_3_m2e7204cb68b1c638)) {
               return local2_1_m2e7204cb68b1c638;
            }
         }
      }

      return null;
   }

   public static boolean canSurvive(LevelReader arg0_m3e71b1a268cddd76, BlockPos arg1_m3e71b1a268cddd76, Direction arg2_m3e71b1a268cddd76) {
      BlockPos local3_1_m3e71b1a268cddd76 = arg1_m3e71b1a268cddd76.relative(arg2_m3e71b1a268cddd76.getOpposite());
      BlockState local4_2_m3e71b1a268cddd76 = arg0_m3e71b1a268cddd76.getBlockState(local3_1_m3e71b1a268cddd76);
      return local4_2_m3e71b1a268cddd76.isFaceSturdy(arg0_m3e71b1a268cddd76, local3_1_m3e71b1a268cddd76, arg2_m3e71b1a268cddd76);
   }

   @Override
   protected boolean canSurvive(BlockState arg0_m8b4913e3a818e81a, LevelReader arg1_m8b4913e3a818e81a, BlockPos arg2_m8b4913e3a818e81a) {
      return canSurvive(arg1_m8b4913e3a818e81a, arg2_m8b4913e3a818e81a, arg0_m8b4913e3a818e81a.getValue(FACING));
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_ma539ffed08a07608, BlockGetter arg1_ma539ffed08a07608, BlockPos arg2_ma539ffed08a07608, CollisionContext arg3_ma539ffed08a07608
   ) {
      return getShape(arg0_ma539ffed08a07608);
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m502adb2511db51c8) {
      arg0_m502adb2511db51c8.add(FACING);
   }

   @Override
   public MapCodec<WallTorchBlock> codec() {
      return CODEC;
   }

   @Override
   protected BlockState rotate(BlockState arg0_m835ce4ca8f9f0ad0, Rotation arg1_m835ce4ca8f9f0ad0) {
      return arg0_m835ce4ca8f9f0ad0.setValue(FACING, arg1_m835ce4ca8f9f0ad0.rotate(arg0_m835ce4ca8f9f0ad0.getValue(FACING)));
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_m6b341e832b28ed4f,
      LevelReader arg1_m6b341e832b28ed4f,
      ScheduledTickAccess arg2_m6b341e832b28ed4f,
      BlockPos arg3_m6b341e832b28ed4f,
      Direction arg4_m6b341e832b28ed4f,
      BlockPos arg5_m6b341e832b28ed4f,
      BlockState arg6_m6b341e832b28ed4f,
      RandomSource arg7_m6b341e832b28ed4f
   ) {
      return arg4_m6b341e832b28ed4f.getOpposite() == arg0_m6b341e832b28ed4f.getValue(FACING)
            && !arg0_m6b341e832b28ed4f.canSurvive(arg1_m6b341e832b28ed4f, arg3_m6b341e832b28ed4f)
         ? Blocks.AIR.defaultBlockState()
         : arg0_m6b341e832b28ed4f;
   }

   protected WallTorchBlock(SimpleParticleType arg0_m147e54481325c334, BlockBehaviour.Properties arg1_m147e54481325c334) {
      super(arg0_m147e54481325c334, arg1_m147e54481325c334);
      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
   }

   @Override
   protected BlockState mirror(BlockState arg0_m0734fe83073ae437, Mirror arg1_m0734fe83073ae437) {
      return arg0_m0734fe83073ae437.rotate(arg1_m0734fe83073ae437.getRotation(arg0_m0734fe83073ae437.getValue(FACING)));
   }

   @Override
   public void animateTick(
      BlockState arg0_m87b5921d6af870b3, Level arg1_m87b5921d6af870b3, BlockPos arg2_m87b5921d6af870b3, RandomSource arg3_m87b5921d6af870b3
   ) {
      Direction local5_1_m87b5921d6af870b3 = arg0_m87b5921d6af870b3.getValue(FACING);
      double local6_2_m87b5921d6af870b3 = arg2_m87b5921d6af870b3.getX() + 0.5;
      double local8_3_m87b5921d6af870b3 = arg2_m87b5921d6af870b3.getY() + 0.7;
      double local10_4_m87b5921d6af870b3 = arg2_m87b5921d6af870b3.getZ() + 0.5;
      double local12_5_m87b5921d6af870b3 = 0.22;
      double local14_6_m87b5921d6af870b3 = 0.27;
      Direction local16_7_m87b5921d6af870b3 = local5_1_m87b5921d6af870b3.getOpposite();
      arg1_m87b5921d6af870b3.addParticle(
         ParticleTypes.SMOKE,
         local6_2_m87b5921d6af870b3 + 0.27 * local16_7_m87b5921d6af870b3.getStepX(),
         local8_3_m87b5921d6af870b3 + 0.22,
         local10_4_m87b5921d6af870b3 + 0.27 * local16_7_m87b5921d6af870b3.getStepZ(),
         0.0,
         0.0,
         0.0
      );
      arg1_m87b5921d6af870b3.addParticle(
         this.flameParticle,
         local6_2_m87b5921d6af870b3 + 0.27 * local16_7_m87b5921d6af870b3.getStepX(),
         local8_3_m87b5921d6af870b3 + 0.22,
         local10_4_m87b5921d6af870b3 + 0.27 * local16_7_m87b5921d6af870b3.getStepZ(),
         0.0,
         0.0,
         0.0
      );
   }

   public static VoxelShape getShape(BlockState arg0_md87c877290f84527) {
      return AABBS.get(arg0_md87c877290f84527.getValue(FACING));
   }
}
