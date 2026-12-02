package net.minecraft.world.level.block;

import java.util.function.BiPredicate;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

public class DoubleBlockCombiner {
   public static <S extends BlockEntity> DoubleBlockCombiner.NeighborCombineResult<S> combineWithNeigbour(
      BlockEntityType<S> arg0_m8581cadb8f43558e,
      Function<BlockState, DoubleBlockCombiner.BlockType> arg1_m8581cadb8f43558e,
      Function<BlockState, Direction> arg2_m8581cadb8f43558e,
      Property<Direction> arg3_m8581cadb8f43558e,
      BlockState arg4_m8581cadb8f43558e,
      LevelAccessor arg5_m8581cadb8f43558e,
      BlockPos arg6_m8581cadb8f43558e,
      BiPredicate<LevelAccessor, BlockPos> arg7_m8581cadb8f43558e
   ) {
      S local8_1_m8581cadb8f43558e = arg0_m8581cadb8f43558e.getBlockEntity(arg5_m8581cadb8f43558e, arg6_m8581cadb8f43558e);
      if (local8_1_m8581cadb8f43558e == null) {
         return DoubleBlockCombiner.Combiner::acceptNone;
      }

      if (arg7_m8581cadb8f43558e.test(arg5_m8581cadb8f43558e, arg6_m8581cadb8f43558e)) {
         return DoubleBlockCombiner.Combiner::acceptNone;
      }

      DoubleBlockCombiner.BlockType local9_4_m8581cadb8f43558e = arg1_m8581cadb8f43558e.apply(arg4_m8581cadb8f43558e);
      boolean local10_7_m8581cadb8f43558e = local9_4_m8581cadb8f43558e == DoubleBlockCombiner.BlockType.SINGLE;
      boolean local11_10_m8581cadb8f43558e = local9_4_m8581cadb8f43558e == DoubleBlockCombiner.BlockType.FIRST;
      if (local10_7_m8581cadb8f43558e) {
         return new DoubleBlockCombiner.NeighborCombineResult.Single<>(local8_1_m8581cadb8f43558e);
      }

      BlockPos local12_12_m8581cadb8f43558e = arg6_m8581cadb8f43558e.relative(arg2_m8581cadb8f43558e.apply(arg4_m8581cadb8f43558e));
      BlockState local13_13_m8581cadb8f43558e = arg5_m8581cadb8f43558e.getBlockState(local12_12_m8581cadb8f43558e);
      if (local13_13_m8581cadb8f43558e.is(arg4_m8581cadb8f43558e.getBlock())) {
         DoubleBlockCombiner.BlockType local14_14_m8581cadb8f43558e = arg1_m8581cadb8f43558e.apply(local13_13_m8581cadb8f43558e);
         if (local14_14_m8581cadb8f43558e != DoubleBlockCombiner.BlockType.SINGLE
            && local9_4_m8581cadb8f43558e != local14_14_m8581cadb8f43558e
            && local13_13_m8581cadb8f43558e.getValue(arg3_m8581cadb8f43558e) == arg4_m8581cadb8f43558e.getValue(arg3_m8581cadb8f43558e)) {
            if (arg7_m8581cadb8f43558e.test(arg5_m8581cadb8f43558e, local12_12_m8581cadb8f43558e)) {
               return DoubleBlockCombiner.Combiner::acceptNone;
            }

            S local15_16_m8581cadb8f43558e = arg0_m8581cadb8f43558e.getBlockEntity(arg5_m8581cadb8f43558e, local12_12_m8581cadb8f43558e);
            if (local15_16_m8581cadb8f43558e != null) {
               S local16_19_m8581cadb8f43558e = local11_10_m8581cadb8f43558e ? local8_1_m8581cadb8f43558e : local15_16_m8581cadb8f43558e;
               S local17_22_m8581cadb8f43558e = local11_10_m8581cadb8f43558e ? local15_16_m8581cadb8f43558e : local8_1_m8581cadb8f43558e;
               return new DoubleBlockCombiner.NeighborCombineResult.Double<>(local16_19_m8581cadb8f43558e, local17_22_m8581cadb8f43558e);
            }
         }
      }

      return new DoubleBlockCombiner.NeighborCombineResult.Single<>(local8_1_m8581cadb8f43558e);
   }

   public enum BlockType {
      SINGLE,
      FIRST,
      SECOND;
   }

   public interface Combiner<S, T> {
      T acceptNone();

      T acceptDouble(S var1, S var2);

      T acceptSingle(S var1);
   }

   public interface NeighborCombineResult<S> {
      <T> T apply(DoubleBlockCombiner.Combiner<? super S, T> var1);

      final class Double<S> implements DoubleBlockCombiner.NeighborCombineResult<S> {
         private final S first;
         private final S second;

         public Double(S var1, S var2) {
            this.first = (S)var1;
            this.second = (S)var2;
         }

         @Override
         public <T> T apply(DoubleBlockCombiner.Combiner<? super S, T> var1) {
            return (T)var1.acceptDouble(this.first, this.second);
         }
      }

      final class Single<S> implements DoubleBlockCombiner.NeighborCombineResult<S> {
         private final S single;

         @Override
         public <T> T apply(DoubleBlockCombiner.Combiner<? super S, T> var1) {
            return (T)var1.acceptSingle(this.single);
         }

         public Single(S var1) {
            this.single = (S)var1;
         }
      }
   }
}
