package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ChorusFlowerBlock extends Block {
   public static final MapCodec<ChorusFlowerBlock> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m5295b6f43db88d9e -> arg0_m5295b6f43db88d9e.group(
            BuiltInRegistries.BLOCK.byNameCodec().fieldOf("plant").forGetter(arg0_m255699d8d5fc63e0 -> arg0_m255699d8d5fc63e0.plant), propertiesCodec()
         )
         .apply(arg0_m5295b6f43db88d9e, ChorusFlowerBlock::new)
   );
   public static final int DEAD_AGE = 5;
   public static final IntegerProperty AGE = BlockStateProperties.AGE_5;
   protected static final VoxelShape BLOCK_SUPPORT_SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 15.0, 15.0);
   private final Block plant;

   private void placeGrownFlower(Level arg0_m79be5c1b362cd659, BlockPos arg1_m79be5c1b362cd659, int arg2_m79be5c1b362cd659) {
      arg0_m79be5c1b362cd659.setBlock(arg1_m79be5c1b362cd659, this.defaultBlockState().setValue(AGE, arg2_m79be5c1b362cd659), 2);
      arg0_m79be5c1b362cd659.levelEvent(1033, arg1_m79be5c1b362cd659, 0);
   }

   private static boolean allNeighborsEmpty(LevelReader arg0_m1fdf5c4ea9936780, BlockPos arg1_m1fdf5c4ea9936780, @Nullable Direction arg2_m1fdf5c4ea9936780) {
      for (Direction local4_2_m1fdf5c4ea9936780 : Direction.Plane.HORIZONTAL) {
         if (local4_2_m1fdf5c4ea9936780 != arg2_m1fdf5c4ea9936780
            && !arg0_m1fdf5c4ea9936780.isEmptyBlock(arg1_m1fdf5c4ea9936780.relative(local4_2_m1fdf5c4ea9936780))) {
            return false;
         }
      }

      return true;
   }

   private static void growTreeRecursive(
      LevelAccessor arg0_m4fa80f153db360ec,
      BlockPos arg1_m4fa80f153db360ec,
      RandomSource arg2_m4fa80f153db360ec,
      BlockPos arg3_m4fa80f153db360ec,
      int arg4_m4fa80f153db360ec,
      int arg5_m4fa80f153db360ec
   ) {
      Block local6_1_m4fa80f153db360ec = Blocks.CHORUS_PLANT;
      int local7_2_m4fa80f153db360ec = arg2_m4fa80f153db360ec.nextInt(4) + 1;
      if (arg5_m4fa80f153db360ec == 0) {
         local7_2_m4fa80f153db360ec++;
      }

      for (int local8_4_m4fa80f153db360ec = 0; local8_4_m4fa80f153db360ec < local7_2_m4fa80f153db360ec; local8_4_m4fa80f153db360ec++) {
         BlockPos local9_5_m4fa80f153db360ec = arg1_m4fa80f153db360ec.above(local8_4_m4fa80f153db360ec + 1);
         if (!allNeighborsEmpty(arg0_m4fa80f153db360ec, local9_5_m4fa80f153db360ec, null)) {
            return;
         }

         arg0_m4fa80f153db360ec.setBlock(
            local9_5_m4fa80f153db360ec,
            ChorusPlantBlock.getStateWithConnections(arg0_m4fa80f153db360ec, local9_5_m4fa80f153db360ec, local6_1_m4fa80f153db360ec.defaultBlockState()),
            2
         );
         arg0_m4fa80f153db360ec.setBlock(
            local9_5_m4fa80f153db360ec.below(),
            ChorusPlantBlock.getStateWithConnections(arg0_m4fa80f153db360ec, local9_5_m4fa80f153db360ec.below(), local6_1_m4fa80f153db360ec.defaultBlockState()),
            2
         );
      }

      boolean local8_9_m4fa80f153db360ec = false;
      if (arg5_m4fa80f153db360ec < 4) {
         int local9_10_m4fa80f153db360ec = arg2_m4fa80f153db360ec.nextInt(4);
         if (arg5_m4fa80f153db360ec == 0) {
            local9_10_m4fa80f153db360ec++;
         }

         for (int local10_12_m4fa80f153db360ec = 0; local10_12_m4fa80f153db360ec < local9_10_m4fa80f153db360ec; local10_12_m4fa80f153db360ec++) {
            Direction local11_13_m4fa80f153db360ec = Direction.Plane.HORIZONTAL.getRandomDirection(arg2_m4fa80f153db360ec);
            BlockPos local12_14_m4fa80f153db360ec = arg1_m4fa80f153db360ec.above(local7_2_m4fa80f153db360ec).relative(local11_13_m4fa80f153db360ec);
            if (Math.abs(local12_14_m4fa80f153db360ec.getX() - arg3_m4fa80f153db360ec.getX()) < arg4_m4fa80f153db360ec
               && Math.abs(local12_14_m4fa80f153db360ec.getZ() - arg3_m4fa80f153db360ec.getZ()) < arg4_m4fa80f153db360ec
               && arg0_m4fa80f153db360ec.isEmptyBlock(local12_14_m4fa80f153db360ec)
               && arg0_m4fa80f153db360ec.isEmptyBlock(local12_14_m4fa80f153db360ec.below())
               && allNeighborsEmpty(arg0_m4fa80f153db360ec, local12_14_m4fa80f153db360ec, local11_13_m4fa80f153db360ec.getOpposite())) {
               local8_9_m4fa80f153db360ec = true;
               arg0_m4fa80f153db360ec.setBlock(
                  local12_14_m4fa80f153db360ec,
                  ChorusPlantBlock.getStateWithConnections(arg0_m4fa80f153db360ec, local12_14_m4fa80f153db360ec, local6_1_m4fa80f153db360ec.defaultBlockState()),
                  2
               );
               arg0_m4fa80f153db360ec.setBlock(
                  local12_14_m4fa80f153db360ec.relative(local11_13_m4fa80f153db360ec.getOpposite()),
                  ChorusPlantBlock.getStateWithConnections(
                     arg0_m4fa80f153db360ec,
                     local12_14_m4fa80f153db360ec.relative(local11_13_m4fa80f153db360ec.getOpposite()),
                     local6_1_m4fa80f153db360ec.defaultBlockState()
                  ),
                  2
               );
               growTreeRecursive(
                  arg0_m4fa80f153db360ec,
                  local12_14_m4fa80f153db360ec,
                  arg2_m4fa80f153db360ec,
                  arg3_m4fa80f153db360ec,
                  arg4_m4fa80f153db360ec,
                  arg5_m4fa80f153db360ec + 1
               );
            }
         }
      }

      if (!local8_9_m4fa80f153db360ec) {
         arg0_m4fa80f153db360ec.setBlock(arg1_m4fa80f153db360ec.above(local7_2_m4fa80f153db360ec), Blocks.CHORUS_FLOWER.defaultBlockState().setValue(AGE, 5), 2);
      }
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_mb51046542ab7fabc) {
      arg0_mb51046542ab7fabc.add(AGE);
   }

   @Override
   protected void onProjectileHit(
      Level arg0_me13853b470d13401, BlockState arg1_me13853b470d13401, BlockHitResult arg2_me13853b470d13401, Projectile arg3_me13853b470d13401
   ) {
      BlockPos local5_1_me13853b470d13401 = arg2_me13853b470d13401.getBlockPos();
      if (arg0_me13853b470d13401 instanceof ServerLevel local6_2_me13853b470d13401
         && arg3_me13853b470d13401.mayInteract(local6_2_me13853b470d13401, local5_1_me13853b470d13401)
         && arg3_me13853b470d13401.mayBreak(local6_2_me13853b470d13401)) {
         arg0_me13853b470d13401.destroyBlock(local5_1_me13853b470d13401, true, arg3_me13853b470d13401);
      }
   }

   @Override
   protected boolean canSurvive(BlockState arg0_m77600a54af2e3ea7, LevelReader arg1_m77600a54af2e3ea7, BlockPos arg2_m77600a54af2e3ea7) {
      BlockState local4_1_m77600a54af2e3ea7 = arg1_m77600a54af2e3ea7.getBlockState(arg2_m77600a54af2e3ea7.below());
      if (!local4_1_m77600a54af2e3ea7.is(this.plant) && !local4_1_m77600a54af2e3ea7.is(Blocks.END_STONE)) {
         if (!local4_1_m77600a54af2e3ea7.isAir()) {
            return false;
         }

         boolean local5_3_m77600a54af2e3ea7 = false;

         for (Direction local7_5_m77600a54af2e3ea7 : Direction.Plane.HORIZONTAL) {
            BlockState local8_6_m77600a54af2e3ea7 = arg1_m77600a54af2e3ea7.getBlockState(arg2_m77600a54af2e3ea7.relative(local7_5_m77600a54af2e3ea7));
            if (local8_6_m77600a54af2e3ea7.is(this.plant)) {
               if (local5_3_m77600a54af2e3ea7) {
                  return false;
               }

               local5_3_m77600a54af2e3ea7 = true;
            } else if (!local8_6_m77600a54af2e3ea7.isAir()) {
               return false;
            }
         }

         return local5_3_m77600a54af2e3ea7;
      } else {
         return true;
      }
   }

   @Override
   public MapCodec<ChorusFlowerBlock> codec() {
      return CODEC;
   }

   @Override
   protected void randomTick(
      BlockState arg0_mb96af5b5b22c2fbb, ServerLevel arg1_mb96af5b5b22c2fbb, BlockPos arg2_mb96af5b5b22c2fbb, RandomSource arg3_mb96af5b5b22c2fbb
   ) {
      BlockPos local5_1_mb96af5b5b22c2fbb = arg2_mb96af5b5b22c2fbb.above();
      if (arg1_mb96af5b5b22c2fbb.isEmptyBlock(local5_1_mb96af5b5b22c2fbb) && local5_1_mb96af5b5b22c2fbb.getY() <= arg1_mb96af5b5b22c2fbb.getMaxY()) {
         int local6_2_mb96af5b5b22c2fbb = arg0_mb96af5b5b22c2fbb.getValue(AGE);
         if (local6_2_mb96af5b5b22c2fbb < 5) {
            boolean local7_3_mb96af5b5b22c2fbb = false;
            boolean local8_4_mb96af5b5b22c2fbb = false;
            BlockState local9_5_mb96af5b5b22c2fbb = arg1_mb96af5b5b22c2fbb.getBlockState(arg2_mb96af5b5b22c2fbb.below());
            if (local9_5_mb96af5b5b22c2fbb.is(Blocks.END_STONE)) {
               local7_3_mb96af5b5b22c2fbb = true;
            } else if (!local9_5_mb96af5b5b22c2fbb.is(this.plant)) {
               if (local9_5_mb96af5b5b22c2fbb.isAir()) {
                  local7_3_mb96af5b5b22c2fbb = true;
               }
            } else {
               int local10_7_mb96af5b5b22c2fbb = 1;

               for (int local11_8_mb96af5b5b22c2fbb = 0; local11_8_mb96af5b5b22c2fbb < 4; local11_8_mb96af5b5b22c2fbb++) {
                  BlockState local12_9_mb96af5b5b22c2fbb = arg1_mb96af5b5b22c2fbb.getBlockState(arg2_mb96af5b5b22c2fbb.below(local10_7_mb96af5b5b22c2fbb + 1));
                  if (!local12_9_mb96af5b5b22c2fbb.is(this.plant)) {
                     if (local12_9_mb96af5b5b22c2fbb.is(Blocks.END_STONE)) {
                        local8_4_mb96af5b5b22c2fbb = true;
                     }
                     break;
                  }

                  local10_7_mb96af5b5b22c2fbb++;
               }

               if (local10_7_mb96af5b5b22c2fbb < 2 || local10_7_mb96af5b5b22c2fbb <= arg3_mb96af5b5b22c2fbb.nextInt(local8_4_mb96af5b5b22c2fbb ? 5 : 4)) {
                  local7_3_mb96af5b5b22c2fbb = true;
               }
            }

            if (local7_3_mb96af5b5b22c2fbb
               && allNeighborsEmpty(arg1_mb96af5b5b22c2fbb, local5_1_mb96af5b5b22c2fbb, null)
               && arg1_mb96af5b5b22c2fbb.isEmptyBlock(arg2_mb96af5b5b22c2fbb.above(2))) {
               arg1_mb96af5b5b22c2fbb.setBlock(
                  arg2_mb96af5b5b22c2fbb,
                  ChorusPlantBlock.getStateWithConnections(arg1_mb96af5b5b22c2fbb, arg2_mb96af5b5b22c2fbb, this.plant.defaultBlockState()),
                  2
               );
               this.placeGrownFlower(arg1_mb96af5b5b22c2fbb, local5_1_mb96af5b5b22c2fbb, local6_2_mb96af5b5b22c2fbb);
            } else if (local6_2_mb96af5b5b22c2fbb < 4) {
               int local10_20_mb96af5b5b22c2fbb = arg3_mb96af5b5b22c2fbb.nextInt(4);
               if (local8_4_mb96af5b5b22c2fbb) {
                  local10_20_mb96af5b5b22c2fbb++;
               }

               boolean local11_22_mb96af5b5b22c2fbb = false;

               for (int local12_23_mb96af5b5b22c2fbb = 0; local12_23_mb96af5b5b22c2fbb < local10_20_mb96af5b5b22c2fbb; local12_23_mb96af5b5b22c2fbb++) {
                  Direction local13_24_mb96af5b5b22c2fbb = Direction.Plane.HORIZONTAL.getRandomDirection(arg3_mb96af5b5b22c2fbb);
                  BlockPos local14_25_mb96af5b5b22c2fbb = arg2_mb96af5b5b22c2fbb.relative(local13_24_mb96af5b5b22c2fbb);
                  if (arg1_mb96af5b5b22c2fbb.isEmptyBlock(local14_25_mb96af5b5b22c2fbb)
                     && arg1_mb96af5b5b22c2fbb.isEmptyBlock(local14_25_mb96af5b5b22c2fbb.below())
                     && allNeighborsEmpty(arg1_mb96af5b5b22c2fbb, local14_25_mb96af5b5b22c2fbb, local13_24_mb96af5b5b22c2fbb.getOpposite())) {
                     this.placeGrownFlower(arg1_mb96af5b5b22c2fbb, local14_25_mb96af5b5b22c2fbb, local6_2_mb96af5b5b22c2fbb + 1);
                     local11_22_mb96af5b5b22c2fbb = true;
                  }
               }

               if (local11_22_mb96af5b5b22c2fbb) {
                  arg1_mb96af5b5b22c2fbb.setBlock(
                     arg2_mb96af5b5b22c2fbb,
                     ChorusPlantBlock.getStateWithConnections(arg1_mb96af5b5b22c2fbb, arg2_mb96af5b5b22c2fbb, this.plant.defaultBlockState()),
                     2
                  );
               } else {
                  this.placeDeadFlower(arg1_mb96af5b5b22c2fbb, arg2_mb96af5b5b22c2fbb);
               }
            } else {
               this.placeDeadFlower(arg1_mb96af5b5b22c2fbb, arg2_mb96af5b5b22c2fbb);
            }
         }
      }
   }

   @Override
   public VoxelShape getBlockSupportShape(BlockState arg0_mbeda189ae297dfd1, BlockGetter arg1_mbeda189ae297dfd1, BlockPos arg2_mbeda189ae297dfd1) {
      return BLOCK_SUPPORT_SHAPE;
   }

   protected ChorusFlowerBlock(Block arg0_mdc73ac320464fe2d, BlockBehaviour.Properties arg1_mdc73ac320464fe2d) {
      super(arg1_mdc73ac320464fe2d);
      this.plant = arg0_mdc73ac320464fe2d;
      this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0));
   }

   private void placeDeadFlower(Level arg0_m8d396fc66a3f808f, BlockPos arg1_m8d396fc66a3f808f) {
      arg0_m8d396fc66a3f808f.setBlock(arg1_m8d396fc66a3f808f, this.defaultBlockState().setValue(AGE, 5), 2);
      arg0_m8d396fc66a3f808f.levelEvent(1034, arg1_m8d396fc66a3f808f, 0);
   }

   @Override
   protected boolean isRandomlyTicking(BlockState arg0_m90d9038eac3c6b2c) {
      return arg0_m90d9038eac3c6b2c.getValue(AGE) < 5;
   }

   @Override
   protected void tick(
      BlockState arg0_m477c6ef85158003d, ServerLevel arg1_m477c6ef85158003d, BlockPos arg2_m477c6ef85158003d, RandomSource arg3_m477c6ef85158003d
   ) {
      if (!arg0_m477c6ef85158003d.canSurvive(arg1_m477c6ef85158003d, arg2_m477c6ef85158003d)) {
         arg1_m477c6ef85158003d.destroyBlock(arg2_m477c6ef85158003d, true);
      }
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_me05d56bf8b2684c2,
      LevelReader arg1_me05d56bf8b2684c2,
      ScheduledTickAccess arg2_me05d56bf8b2684c2,
      BlockPos arg3_me05d56bf8b2684c2,
      Direction arg4_me05d56bf8b2684c2,
      BlockPos arg5_me05d56bf8b2684c2,
      BlockState arg6_me05d56bf8b2684c2,
      RandomSource arg7_me05d56bf8b2684c2
   ) {
      if (arg4_me05d56bf8b2684c2 != Direction.UP && !arg0_me05d56bf8b2684c2.canSurvive(arg1_me05d56bf8b2684c2, arg3_me05d56bf8b2684c2)) {
         arg2_me05d56bf8b2684c2.scheduleTick(arg3_me05d56bf8b2684c2, this, 1);
      }

      return super.updateShape(
         arg0_me05d56bf8b2684c2,
         arg1_me05d56bf8b2684c2,
         arg2_me05d56bf8b2684c2,
         arg3_me05d56bf8b2684c2,
         arg4_me05d56bf8b2684c2,
         arg5_me05d56bf8b2684c2,
         arg6_me05d56bf8b2684c2,
         arg7_me05d56bf8b2684c2
      );
   }

   public static void generatePlant(
      LevelAccessor arg0_m5cac82f4d4852483, BlockPos arg1_m5cac82f4d4852483, RandomSource arg2_m5cac82f4d4852483, int arg3_m5cac82f4d4852483
   ) {
      arg0_m5cac82f4d4852483.setBlock(
         arg1_m5cac82f4d4852483,
         ChorusPlantBlock.getStateWithConnections(arg0_m5cac82f4d4852483, arg1_m5cac82f4d4852483, Blocks.CHORUS_PLANT.defaultBlockState()),
         2
      );
      growTreeRecursive(arg0_m5cac82f4d4852483, arg1_m5cac82f4d4852483, arg2_m5cac82f4d4852483, arg1_m5cac82f4d4852483, arg3_m5cac82f4d4852483, 0);
   }
}
