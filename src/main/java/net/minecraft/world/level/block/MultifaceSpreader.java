package net.minecraft.world.level.block;

import com.google.common.annotations.VisibleForTesting;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

public class MultifaceSpreader {
   public static final MultifaceSpreader.SpreadType[] DEFAULT_SPREAD_ORDER = new MultifaceSpreader.SpreadType[]{
      MultifaceSpreader.SpreadType.SAME_POSITION, MultifaceSpreader.SpreadType.SAME_PLANE, MultifaceSpreader.SpreadType.WRAP_AROUND
   };
   private final MultifaceSpreader.SpreadConfig config;

   public boolean canSpreadInAnyDirection(
      BlockState arg0_m5b93e1f564ef5c37, BlockGetter arg1_m5b93e1f564ef5c37, BlockPos arg2_m5b93e1f564ef5c37, Direction arg3_m5b93e1f564ef5c37
   ) {
      return Direction.stream()
         .anyMatch(
            arg4_m892512aa4afa4b65 -> this.getSpreadFromFaceTowardDirection(
                  arg0_m5b93e1f564ef5c37,
                  arg1_m5b93e1f564ef5c37,
                  arg2_m5b93e1f564ef5c37,
                  arg3_m5b93e1f564ef5c37,
                  arg4_m892512aa4afa4b65,
                  this.config::canSpreadInto
               )
               .isPresent()
         );
   }

   public Optional<MultifaceSpreader.SpreadPos> spreadFromFaceTowardRandomDirection(
      BlockState arg0_m7f5786fd44427df6,
      LevelAccessor arg1_m7f5786fd44427df6,
      BlockPos arg2_m7f5786fd44427df6,
      Direction arg3_m7f5786fd44427df6,
      RandomSource arg4_m7f5786fd44427df6,
      boolean arg5_m7f5786fd44427df6
   ) {
      return Direction.allShuffled(arg4_m7f5786fd44427df6)
         .stream()
         .map(
            arg5_mff9c381f18e91716 -> this.spreadFromFaceTowardDirection(
               arg0_m7f5786fd44427df6, arg1_m7f5786fd44427df6, arg2_m7f5786fd44427df6, arg3_m7f5786fd44427df6, arg5_mff9c381f18e91716, arg5_m7f5786fd44427df6
            )
         )
         .filter(Optional::isPresent)
         .findFirst()
         .orElse(Optional.empty());
   }

   public MultifaceSpreader(MultifaceSpreader.SpreadConfig arg0_m9b5c08729e8d2137) {
      this.config = arg0_m9b5c08729e8d2137;
   }

   private long spreadFromFaceTowardAllDirections(
      BlockState arg0_m431a61819b624e97,
      LevelAccessor arg1_m431a61819b624e97,
      BlockPos arg2_m431a61819b624e97,
      Direction arg3_m431a61819b624e97,
      boolean arg4_m431a61819b624e97
   ) {
      return Direction.stream()
         .map(
            arg5_madd008cb654f572b -> this.spreadFromFaceTowardDirection(
               arg0_m431a61819b624e97, arg1_m431a61819b624e97, arg2_m431a61819b624e97, arg3_m431a61819b624e97, arg5_madd008cb654f572b, arg4_m431a61819b624e97
            )
         )
         .filter(Optional::isPresent)
         .count();
   }

   public Optional<MultifaceSpreader.SpreadPos> spreadToFace(
      LevelAccessor arg0_m1fc84d7b116c09d7, MultifaceSpreader.SpreadPos arg1_m1fc84d7b116c09d7, boolean arg2_m1fc84d7b116c09d7
   ) {
      BlockState local4_1_m1fc84d7b116c09d7 = arg0_m1fc84d7b116c09d7.getBlockState(arg1_m1fc84d7b116c09d7.pos());
      return this.config.placeBlock(arg0_m1fc84d7b116c09d7, arg1_m1fc84d7b116c09d7, local4_1_m1fc84d7b116c09d7, arg2_m1fc84d7b116c09d7)
         ? Optional.of(arg1_m1fc84d7b116c09d7)
         : Optional.empty();
   }

   public Optional<MultifaceSpreader.SpreadPos> getSpreadFromFaceTowardDirection(
      BlockState arg0_ma8f9441497e791d3,
      BlockGetter arg1_ma8f9441497e791d3,
      BlockPos arg2_ma8f9441497e791d3,
      Direction arg3_ma8f9441497e791d3,
      Direction arg4_ma8f9441497e791d3,
      MultifaceSpreader.SpreadPredicate arg5_ma8f9441497e791d3
   ) {
      if (arg4_ma8f9441497e791d3.getAxis() == arg3_ma8f9441497e791d3.getAxis()) {
         return Optional.empty();
      }

      if (this.config.isOtherBlockValidAsSource(arg0_ma8f9441497e791d3)
         || this.config.hasFace(arg0_ma8f9441497e791d3, arg3_ma8f9441497e791d3) && !this.config.hasFace(arg0_ma8f9441497e791d3, arg4_ma8f9441497e791d3)) {
         for (MultifaceSpreader.SpreadType local10_4_ma8f9441497e791d3 : this.config.getSpreadTypes()) {
            MultifaceSpreader.SpreadPos local11_5_ma8f9441497e791d3 = local10_4_ma8f9441497e791d3.getSpreadPos(
               arg2_ma8f9441497e791d3, arg4_ma8f9441497e791d3, arg3_ma8f9441497e791d3
            );
            if (arg5_ma8f9441497e791d3.test(arg1_ma8f9441497e791d3, arg2_ma8f9441497e791d3, local11_5_ma8f9441497e791d3)) {
               return Optional.of(local11_5_ma8f9441497e791d3);
            }
         }

         return Optional.empty();
      } else {
         return Optional.empty();
      }
   }

   public MultifaceSpreader(MultifaceBlock arg0_m7b42fc9fdbaf86cd) {
      this(new MultifaceSpreader.DefaultSpreaderConfig(arg0_m7b42fc9fdbaf86cd));
   }

   @VisibleForTesting
   public Optional<MultifaceSpreader.SpreadPos> spreadFromFaceTowardDirection(
      BlockState arg0_m7b7caad766211ef0,
      LevelAccessor arg1_m7b7caad766211ef0,
      BlockPos arg2_m7b7caad766211ef0,
      Direction arg3_m7b7caad766211ef0,
      Direction arg4_m7b7caad766211ef0,
      boolean arg5_m7b7caad766211ef0
   ) {
      return this.getSpreadFromFaceTowardDirection(
            arg0_m7b7caad766211ef0, arg1_m7b7caad766211ef0, arg2_m7b7caad766211ef0, arg3_m7b7caad766211ef0, arg4_m7b7caad766211ef0, this.config::canSpreadInto
         )
         .flatMap(arg2_mae37073b3e21f017 -> this.spreadToFace(arg1_m7b7caad766211ef0, arg2_mae37073b3e21f017, arg5_m7b7caad766211ef0));
   }

   public long spreadAll(
      BlockState arg0_m218c7f48dd5f321c, LevelAccessor arg1_m218c7f48dd5f321c, BlockPos arg2_m218c7f48dd5f321c, boolean arg3_m218c7f48dd5f321c
   ) {
      return Direction.stream()
         .filter(arg1_m73ad6f903376e71f -> this.config.canSpreadFrom(arg0_m218c7f48dd5f321c, arg1_m73ad6f903376e71f))
         .map(
            arg4_m254797b7eb97f395 -> this.spreadFromFaceTowardAllDirections(
               arg0_m218c7f48dd5f321c, arg1_m218c7f48dd5f321c, arg2_m218c7f48dd5f321c, arg4_m254797b7eb97f395, arg3_m218c7f48dd5f321c
            )
         )
         .reduce(0L, Long::sum);
   }

   public Optional<MultifaceSpreader.SpreadPos> spreadFromRandomFaceTowardRandomDirection(
      BlockState arg0_mfc36751d8593a67f, LevelAccessor arg1_mfc36751d8593a67f, BlockPos arg2_mfc36751d8593a67f, RandomSource arg3_mfc36751d8593a67f
   ) {
      return Direction.allShuffled(arg3_mfc36751d8593a67f)
         .stream()
         .filter(arg1_m1fb08a43a86da76b -> this.config.canSpreadFrom(arg0_mfc36751d8593a67f, arg1_m1fb08a43a86da76b))
         .map(
            arg4_med75da87b701b54e -> this.spreadFromFaceTowardRandomDirection(
               arg0_mfc36751d8593a67f, arg1_mfc36751d8593a67f, arg2_mfc36751d8593a67f, arg4_med75da87b701b54e, arg3_mfc36751d8593a67f, false
            )
         )
         .filter(Optional::isPresent)
         .findFirst()
         .orElse(Optional.empty());
   }

   public static class DefaultSpreaderConfig implements MultifaceSpreader.SpreadConfig {
      protected MultifaceBlock block;

      @Override
      public boolean canSpreadInto(BlockGetter var1, BlockPos var2, MultifaceSpreader.SpreadPos var3) {
         BlockState var4 = var1.getBlockState(var3.pos());
         return this.stateCanBeReplaced(var1, var2, var3.pos(), var3.face(), var4) && this.block.isValidStateForPlacement(var1, var4, var3.pos(), var3.face());
      }

      @Nullable
      @Override
      public BlockState getStateForPlacement(BlockState var1, BlockGetter var2, BlockPos var3, Direction var4) {
         return this.block.getStateForPlacement(var1, var2, var3, var4);
      }

      protected boolean stateCanBeReplaced(BlockGetter var1, BlockPos var2, BlockPos var3, Direction var4, BlockState var5) {
         return var5.isAir() || var5.is(this.block) || var5.is(Blocks.WATER) && var5.getFluidState().isSource();
      }

      public DefaultSpreaderConfig(MultifaceBlock var1) {
         this.block = var1;
      }
   }

   public interface SpreadConfig {
      default MultifaceSpreader.SpreadType[] getSpreadTypes() {
         return MultifaceSpreader.DEFAULT_SPREAD_ORDER;
      }

      default boolean canSpreadFrom(BlockState arg0_m175ddff9111c31a2, Direction arg1_m175ddff9111c31a2) {
         return this.isOtherBlockValidAsSource(arg0_m175ddff9111c31a2) || this.hasFace(arg0_m175ddff9111c31a2, arg1_m175ddff9111c31a2);
      }

      @Nullable
      BlockState getStateForPlacement(BlockState var1, BlockGetter var2, BlockPos var3, Direction var4);

      default boolean hasFace(BlockState arg0_mc575ea253eae1ce2, Direction arg1_mc575ea253eae1ce2) {
         return MultifaceBlock.hasFace(arg0_mc575ea253eae1ce2, arg1_mc575ea253eae1ce2);
      }

      default boolean placeBlock(
         LevelAccessor arg0_mf17b6b89884de051,
         MultifaceSpreader.SpreadPos arg1_mf17b6b89884de051,
         BlockState arg2_mf17b6b89884de051,
         boolean arg3_mf17b6b89884de051
      ) {
         BlockState local5_1_mf17b6b89884de051 = this.getStateForPlacement(
            arg2_mf17b6b89884de051, arg0_mf17b6b89884de051, arg1_mf17b6b89884de051.pos(), arg1_mf17b6b89884de051.face()
         );
         if (local5_1_mf17b6b89884de051 != null) {
            if (arg3_mf17b6b89884de051) {
               arg0_mf17b6b89884de051.getChunk(arg1_mf17b6b89884de051.pos()).markPosForPostprocessing(arg1_mf17b6b89884de051.pos());
            }

            return arg0_mf17b6b89884de051.setBlock(arg1_mf17b6b89884de051.pos(), local5_1_mf17b6b89884de051, 2);
         } else {
            return false;
         }
      }

      default boolean isOtherBlockValidAsSource(BlockState arg0_md94cbcdf0ecfb1f0) {
         return false;
      }

      boolean canSpreadInto(BlockGetter var1, BlockPos var2, MultifaceSpreader.SpreadPos var3);
   }

   public record SpreadPos(BlockPos pos, Direction face) {
   }

   @FunctionalInterface
   public interface SpreadPredicate {
      boolean test(BlockGetter var1, BlockPos var2, MultifaceSpreader.SpreadPos var3);
   }

   public enum SpreadType {
      SAME_POSITION {
         @Override
         public MultifaceSpreader.SpreadPos getSpreadPos(BlockPos var1, Direction var2, Direction var3) {
            return new MultifaceSpreader.SpreadPos(var1, var2);
         }
      },
      SAME_PLANE {
         @Override
         public MultifaceSpreader.SpreadPos getSpreadPos(BlockPos var1, Direction var2, Direction var3) {
            return new MultifaceSpreader.SpreadPos(var1.relative(var2), var3);
         }
      },
      WRAP_AROUND {
         @Override
         public MultifaceSpreader.SpreadPos getSpreadPos(BlockPos var1, Direction var2, Direction var3) {
            return new MultifaceSpreader.SpreadPos(var1.relative(var2).relative(var3), var2.getOpposite());
         }
      };

      public abstract MultifaceSpreader.SpreadPos getSpreadPos(BlockPos var1, Direction var2, Direction var3);
   }
}
