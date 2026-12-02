package net.minecraft.world.level.block.state.pattern;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.MoreObjects;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.LevelReader;

public class BlockPattern {
   private final Predicate<BlockInWorld>[][][] pattern;
   private final int depth;
   private final int height;
   private final int width;

   @Nullable
   @VisibleForTesting
   public BlockPattern.BlockPatternMatch matches(
      LevelReader arg0_mf907ff5e248aa055, BlockPos arg1_mf907ff5e248aa055, Direction arg2_mf907ff5e248aa055, Direction arg3_mf907ff5e248aa055
   ) {
      LoadingCache<BlockPos, BlockInWorld> local5_1_mf907ff5e248aa055 = createLevelCache(arg0_mf907ff5e248aa055, false);
      return this.matches(arg1_mf907ff5e248aa055, arg2_mf907ff5e248aa055, arg3_mf907ff5e248aa055, local5_1_mf907ff5e248aa055);
   }

   public int getHeight() {
      return this.height;
   }

   @Nullable
   public BlockPattern.BlockPatternMatch find(LevelReader arg0_m7cc4533f7eac4715, BlockPos arg1_m7cc4533f7eac4715) {
      LoadingCache<BlockPos, BlockInWorld> local3_1_m7cc4533f7eac4715 = createLevelCache(arg0_m7cc4533f7eac4715, false);
      int local4_2_m7cc4533f7eac4715 = Math.max(Math.max(this.width, this.height), this.depth);

      for (BlockPos local6_4_m7cc4533f7eac4715 : BlockPos.betweenClosed(
         arg1_m7cc4533f7eac4715, arg1_m7cc4533f7eac4715.offset(local4_2_m7cc4533f7eac4715 - 1, local4_2_m7cc4533f7eac4715 - 1, local4_2_m7cc4533f7eac4715 - 1)
      )) {
         for (Direction local10_6_m7cc4533f7eac4715 : Direction.values()) {
            for (Direction local14_8_m7cc4533f7eac4715 : Direction.values()) {
               if (local14_8_m7cc4533f7eac4715 != local10_6_m7cc4533f7eac4715 && local14_8_m7cc4533f7eac4715 != local10_6_m7cc4533f7eac4715.getOpposite()) {
                  BlockPattern.BlockPatternMatch local15_9_m7cc4533f7eac4715 = this.matches(
                     local6_4_m7cc4533f7eac4715, local10_6_m7cc4533f7eac4715, local14_8_m7cc4533f7eac4715, local3_1_m7cc4533f7eac4715
                  );
                  if (local15_9_m7cc4533f7eac4715 != null) {
                     return local15_9_m7cc4533f7eac4715;
                  }
               }
            }
         }
      }

      return null;
   }

   @VisibleForTesting
   public Predicate<BlockInWorld>[][][] getPattern() {
      return this.pattern;
   }

   public int getWidth() {
      return this.width;
   }

   @Nullable
   private BlockPattern.BlockPatternMatch matches(
      BlockPos arg0_m45d6d97939dc2c7e,
      Direction arg1_m45d6d97939dc2c7e,
      Direction arg2_m45d6d97939dc2c7e,
      LoadingCache<BlockPos, BlockInWorld> arg3_m45d6d97939dc2c7e
   ) {
      for (int local5_1_m45d6d97939dc2c7e = 0; local5_1_m45d6d97939dc2c7e < this.width; local5_1_m45d6d97939dc2c7e++) {
         for (int local6_2_m45d6d97939dc2c7e = 0; local6_2_m45d6d97939dc2c7e < this.height; local6_2_m45d6d97939dc2c7e++) {
            for (int local7_3_m45d6d97939dc2c7e = 0; local7_3_m45d6d97939dc2c7e < this.depth; local7_3_m45d6d97939dc2c7e++) {
               if (!this.pattern[local7_3_m45d6d97939dc2c7e][local6_2_m45d6d97939dc2c7e][local5_1_m45d6d97939dc2c7e]
                  .test(
                     arg3_m45d6d97939dc2c7e.getUnchecked(
                        translateAndRotate(
                           arg0_m45d6d97939dc2c7e,
                           arg1_m45d6d97939dc2c7e,
                           arg2_m45d6d97939dc2c7e,
                           local5_1_m45d6d97939dc2c7e,
                           local6_2_m45d6d97939dc2c7e,
                           local7_3_m45d6d97939dc2c7e
                        )
                     )
                  )) {
                  return null;
               }
            }
         }
      }

      return new BlockPattern.BlockPatternMatch(
         arg0_m45d6d97939dc2c7e, arg1_m45d6d97939dc2c7e, arg2_m45d6d97939dc2c7e, arg3_m45d6d97939dc2c7e, this.width, this.height, this.depth
      );
   }

   public static LoadingCache<BlockPos, BlockInWorld> createLevelCache(LevelReader arg0_mfe1252c1caf1638e, boolean arg1_mfe1252c1caf1638e) {
      return CacheBuilder.newBuilder().build(new BlockPattern.BlockCacheLoader(arg0_mfe1252c1caf1638e, arg1_mfe1252c1caf1638e));
   }

   public BlockPattern(Predicate<BlockInWorld>[][][] arg0_m4697ae226e3fe507) {
      this.pattern = arg0_m4697ae226e3fe507;
      this.depth = arg0_m4697ae226e3fe507.length;
      if (this.depth > 0) {
         this.height = arg0_m4697ae226e3fe507[0].length;
         if (this.height > 0) {
            this.width = arg0_m4697ae226e3fe507[0][0].length;
         } else {
            this.width = 0;
         }
      } else {
         this.height = 0;
         this.width = 0;
      }
   }

   public int getDepth() {
      return this.depth;
   }

   protected static BlockPos translateAndRotate(
      BlockPos arg0_m1c16df1415fde5d2,
      Direction arg1_m1c16df1415fde5d2,
      Direction arg2_m1c16df1415fde5d2,
      int arg3_m1c16df1415fde5d2,
      int arg4_m1c16df1415fde5d2,
      int arg5_m1c16df1415fde5d2
   ) {
      if (arg1_m1c16df1415fde5d2 != arg2_m1c16df1415fde5d2 && arg1_m1c16df1415fde5d2 != arg2_m1c16df1415fde5d2.getOpposite()) {
         Vec3i local6_1_m1c16df1415fde5d2 = new Vec3i(arg1_m1c16df1415fde5d2.getStepX(), arg1_m1c16df1415fde5d2.getStepY(), arg1_m1c16df1415fde5d2.getStepZ());
         Vec3i local7_2_m1c16df1415fde5d2 = new Vec3i(arg2_m1c16df1415fde5d2.getStepX(), arg2_m1c16df1415fde5d2.getStepY(), arg2_m1c16df1415fde5d2.getStepZ());
         Vec3i local8_3_m1c16df1415fde5d2 = local6_1_m1c16df1415fde5d2.cross(local7_2_m1c16df1415fde5d2);
         return arg0_m1c16df1415fde5d2.offset(
            local7_2_m1c16df1415fde5d2.getX() * -arg4_m1c16df1415fde5d2
               + local8_3_m1c16df1415fde5d2.getX() * arg3_m1c16df1415fde5d2
               + local6_1_m1c16df1415fde5d2.getX() * arg5_m1c16df1415fde5d2,
            local7_2_m1c16df1415fde5d2.getY() * -arg4_m1c16df1415fde5d2
               + local8_3_m1c16df1415fde5d2.getY() * arg3_m1c16df1415fde5d2
               + local6_1_m1c16df1415fde5d2.getY() * arg5_m1c16df1415fde5d2,
            local7_2_m1c16df1415fde5d2.getZ() * -arg4_m1c16df1415fde5d2
               + local8_3_m1c16df1415fde5d2.getZ() * arg3_m1c16df1415fde5d2
               + local6_1_m1c16df1415fde5d2.getZ() * arg5_m1c16df1415fde5d2
         );
      } else {
         throw new IllegalArgumentException("Invalid forwards & up combination");
      }
   }

   static class BlockCacheLoader extends CacheLoader<BlockPos, BlockInWorld> {
      private final LevelReader level;
      private final boolean loadChunks;

      public BlockInWorld load(BlockPos arg0_m5a979747fcd8ad69) {
         return new BlockInWorld(this.level, arg0_m5a979747fcd8ad69, this.loadChunks);
      }

      public BlockCacheLoader(LevelReader arg0_m8f51888bd96e48d8, boolean arg1_m8f51888bd96e48d8) {
         this.level = arg0_m8f51888bd96e48d8;
         this.loadChunks = arg1_m8f51888bd96e48d8;
      }
   }

   public static class BlockPatternMatch {
      private final BlockPos frontTopLeft;
      private final Direction forwards;
      private final Direction up;
      private final LoadingCache<BlockPos, BlockInWorld> cache;
      private final int width;
      private final int height;
      private final int depth;

      @Override
      public String toString() {
         return MoreObjects.toStringHelper(this).add("up", this.up).add("forwards", this.forwards).add("frontTopLeft", this.frontTopLeft).toString();
      }

      public BlockPatternMatch(
         BlockPos arg0_m2b4aead11f758267,
         Direction arg1_m2b4aead11f758267,
         Direction arg2_m2b4aead11f758267,
         LoadingCache<BlockPos, BlockInWorld> arg3_m2b4aead11f758267,
         int arg4_m2b4aead11f758267,
         int arg5_m2b4aead11f758267,
         int arg6_m2b4aead11f758267
      ) {
         this.frontTopLeft = arg0_m2b4aead11f758267;
         this.forwards = arg1_m2b4aead11f758267;
         this.up = arg2_m2b4aead11f758267;
         this.cache = arg3_m2b4aead11f758267;
         this.width = arg4_m2b4aead11f758267;
         this.height = arg5_m2b4aead11f758267;
         this.depth = arg6_m2b4aead11f758267;
      }

      public Direction getUp() {
         return this.up;
      }

      public int getDepth() {
         return this.depth;
      }

      public BlockInWorld getBlock(int arg0_m6dc97b29cdc0a9af, int arg1_m6dc97b29cdc0a9af, int arg2_m6dc97b29cdc0a9af) {
         return this.cache
            .getUnchecked(
               BlockPattern.translateAndRotate(
                  this.frontTopLeft, this.getForwards(), this.getUp(), arg0_m6dc97b29cdc0a9af, arg1_m6dc97b29cdc0a9af, arg2_m6dc97b29cdc0a9af
               )
            );
      }

      public BlockPos getFrontTopLeft() {
         return this.frontTopLeft;
      }

      public int getHeight() {
         return this.height;
      }

      public Direction getForwards() {
         return this.forwards;
      }

      public int getWidth() {
         return this.width;
      }
   }
}
