package net.minecraft.world.level.block.piston;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;

public class PistonStructureResolver {
   public static final int MAX_PUSH_DEPTH = 12;
   private final Level level;
   private final BlockPos pistonPos;
   private final boolean extending;
   private final BlockPos startPos;
   private final Direction pushDirection;
   private final List<BlockPos> toPush = Lists.newArrayList();
   private final List<BlockPos> toDestroy = Lists.newArrayList();
   private final Direction pistonDirection;

   private static boolean isSticky(BlockState arg0_mf48fcd33c9f047a5) {
      return arg0_mf48fcd33c9f047a5.is(Blocks.SLIME_BLOCK) || arg0_mf48fcd33c9f047a5.is(Blocks.HONEY_BLOCK);
   }

   private boolean addBlockLine(BlockPos arg0_m28f7af77b340ec53, Direction arg1_m28f7af77b340ec53) {
      BlockState local3_1_m28f7af77b340ec53 = this.level.getBlockState(arg0_m28f7af77b340ec53);
      if (local3_1_m28f7af77b340ec53.isAir()) {
         return true;
      }

      if (!PistonBaseBlock.isPushable(local3_1_m28f7af77b340ec53, this.level, arg0_m28f7af77b340ec53, this.pushDirection, false, arg1_m28f7af77b340ec53)) {
         return true;
      }

      if (arg0_m28f7af77b340ec53.equals(this.pistonPos)) {
         return true;
      }

      if (this.toPush.contains(arg0_m28f7af77b340ec53)) {
         return true;
      }

      int local4_6_m28f7af77b340ec53 = 1;
      if (local4_6_m28f7af77b340ec53 + this.toPush.size() > 12) {
         return false;
      }

      while (isSticky(local3_1_m28f7af77b340ec53)) {
         BlockPos local5_8_m28f7af77b340ec53 = arg0_m28f7af77b340ec53.relative(this.pushDirection.getOpposite(), local4_6_m28f7af77b340ec53);
         BlockState local6_9_m28f7af77b340ec53 = local3_1_m28f7af77b340ec53;
         local3_1_m28f7af77b340ec53 = this.level.getBlockState(local5_8_m28f7af77b340ec53);
         if (local3_1_m28f7af77b340ec53.isAir()
            || !canStickToEachOther(local6_9_m28f7af77b340ec53, local3_1_m28f7af77b340ec53)
            || !PistonBaseBlock.isPushable(
               local3_1_m28f7af77b340ec53, this.level, local5_8_m28f7af77b340ec53, this.pushDirection, false, this.pushDirection.getOpposite()
            )
            || local5_8_m28f7af77b340ec53.equals(this.pistonPos)) {
            break;
         }

         if (++local4_6_m28f7af77b340ec53 + this.toPush.size() > 12) {
            return false;
         }
      }

      int local5_13_m28f7af77b340ec53 = 0;

      for (int local6_14_m28f7af77b340ec53 = local4_6_m28f7af77b340ec53 - 1; local6_14_m28f7af77b340ec53 >= 0; local6_14_m28f7af77b340ec53--) {
         this.toPush.add(arg0_m28f7af77b340ec53.relative(this.pushDirection.getOpposite(), local6_14_m28f7af77b340ec53));
         local5_13_m28f7af77b340ec53++;
      }

      int local6_16_m28f7af77b340ec53 = 1;

      while (true) {
         BlockPos local7_17_m28f7af77b340ec53 = arg0_m28f7af77b340ec53.relative(this.pushDirection, local6_16_m28f7af77b340ec53);
         int local8_18_m28f7af77b340ec53 = this.toPush.indexOf(local7_17_m28f7af77b340ec53);
         if (local8_18_m28f7af77b340ec53 > -1) {
            this.reorderListAtCollision(local5_13_m28f7af77b340ec53, local8_18_m28f7af77b340ec53);

            for (int local9_19_m28f7af77b340ec53 = 0;
               local9_19_m28f7af77b340ec53 <= local8_18_m28f7af77b340ec53 + local5_13_m28f7af77b340ec53;
               local9_19_m28f7af77b340ec53++
            ) {
               BlockPos local10_20_m28f7af77b340ec53 = this.toPush.get(local9_19_m28f7af77b340ec53);
               if (isSticky(this.level.getBlockState(local10_20_m28f7af77b340ec53)) && !this.addBranchingBlocks(local10_20_m28f7af77b340ec53)) {
                  return false;
               }
            }

            return true;
         }

         local3_1_m28f7af77b340ec53 = this.level.getBlockState(local7_17_m28f7af77b340ec53);
         if (local3_1_m28f7af77b340ec53.isAir()) {
            return true;
         }

         if (!PistonBaseBlock.isPushable(local3_1_m28f7af77b340ec53, this.level, local7_17_m28f7af77b340ec53, this.pushDirection, true, this.pushDirection)
            || local7_17_m28f7af77b340ec53.equals(this.pistonPos)) {
            return false;
         }

         if (local3_1_m28f7af77b340ec53.getPistonPushReaction() == PushReaction.DESTROY) {
            this.toDestroy.add(local7_17_m28f7af77b340ec53);
            return true;
         }

         if (this.toPush.size() >= 12) {
            return false;
         }

         this.toPush.add(local7_17_m28f7af77b340ec53);
         local5_13_m28f7af77b340ec53++;
         local6_16_m28f7af77b340ec53++;
      }
   }

   public PistonStructureResolver(
      Level arg0_mf7aa732274d50278, BlockPos arg1_mf7aa732274d50278, Direction arg2_mf7aa732274d50278, boolean arg3_mf7aa732274d50278
   ) {
      this.level = arg0_mf7aa732274d50278;
      this.pistonPos = arg1_mf7aa732274d50278;
      this.pistonDirection = arg2_mf7aa732274d50278;
      this.extending = arg3_mf7aa732274d50278;
      if (arg3_mf7aa732274d50278) {
         this.pushDirection = arg2_mf7aa732274d50278;
         this.startPos = arg1_mf7aa732274d50278.relative(arg2_mf7aa732274d50278);
      } else {
         this.pushDirection = arg2_mf7aa732274d50278.getOpposite();
         this.startPos = arg1_mf7aa732274d50278.relative(arg2_mf7aa732274d50278, 2);
      }
   }

   private boolean addBranchingBlocks(BlockPos arg0_mc083806c3e1821ec) {
      BlockState local2_1_mc083806c3e1821ec = this.level.getBlockState(arg0_mc083806c3e1821ec);

      for (Direction local6_3_mc083806c3e1821ec : Direction.values()) {
         if (local6_3_mc083806c3e1821ec.getAxis() != this.pushDirection.getAxis()) {
            BlockPos local7_4_mc083806c3e1821ec = arg0_mc083806c3e1821ec.relative(local6_3_mc083806c3e1821ec);
            BlockState local8_5_mc083806c3e1821ec = this.level.getBlockState(local7_4_mc083806c3e1821ec);
            if (canStickToEachOther(local8_5_mc083806c3e1821ec, local2_1_mc083806c3e1821ec)
               && !this.addBlockLine(local7_4_mc083806c3e1821ec, local6_3_mc083806c3e1821ec)) {
               return false;
            }
         }
      }

      return true;
   }

   public boolean resolve() {
      this.toPush.clear();
      this.toDestroy.clear();
      BlockState local1_1_m0f721422ed44d72d = this.level.getBlockState(this.startPos);
      if (!PistonBaseBlock.isPushable(local1_1_m0f721422ed44d72d, this.level, this.startPos, this.pushDirection, false, this.pistonDirection)) {
         if (this.extending && local1_1_m0f721422ed44d72d.getPistonPushReaction() == PushReaction.DESTROY) {
            this.toDestroy.add(this.startPos);
            return true;
         } else {
            return false;
         }
      } else {
         if (!this.addBlockLine(this.startPos, this.pushDirection)) {
            return false;
         }

         for (int local2_5_m0f721422ed44d72d = 0; local2_5_m0f721422ed44d72d < this.toPush.size(); local2_5_m0f721422ed44d72d++) {
            BlockPos local3_6_m0f721422ed44d72d = this.toPush.get(local2_5_m0f721422ed44d72d);
            if (isSticky(this.level.getBlockState(local3_6_m0f721422ed44d72d)) && !this.addBranchingBlocks(local3_6_m0f721422ed44d72d)) {
               return false;
            }
         }

         return true;
      }
   }

   private static boolean canStickToEachOther(BlockState arg0_m526c403898553acb, BlockState arg1_m526c403898553acb) {
      if (arg0_m526c403898553acb.is(Blocks.HONEY_BLOCK) && arg1_m526c403898553acb.is(Blocks.SLIME_BLOCK)) {
         return false;
      } else {
         return arg0_m526c403898553acb.is(Blocks.SLIME_BLOCK) && arg1_m526c403898553acb.is(Blocks.HONEY_BLOCK)
            ? false
            : isSticky(arg0_m526c403898553acb) || isSticky(arg1_m526c403898553acb);
      }
   }

   public List<BlockPos> getToDestroy() {
      return this.toDestroy;
   }

   public List<BlockPos> getToPush() {
      return this.toPush;
   }

   private void reorderListAtCollision(int arg0_mf4127eda95cac8a2, int arg1_mf4127eda95cac8a2) {
      List<BlockPos> local3_1_mf4127eda95cac8a2 = Lists.newArrayList();
      List<BlockPos> local4_2_mf4127eda95cac8a2 = Lists.newArrayList();
      List<BlockPos> local5_3_mf4127eda95cac8a2 = Lists.newArrayList();
      local3_1_mf4127eda95cac8a2.addAll(this.toPush.subList(0, arg1_mf4127eda95cac8a2));
      local4_2_mf4127eda95cac8a2.addAll(this.toPush.subList(this.toPush.size() - arg0_mf4127eda95cac8a2, this.toPush.size()));
      local5_3_mf4127eda95cac8a2.addAll(this.toPush.subList(arg1_mf4127eda95cac8a2, this.toPush.size() - arg0_mf4127eda95cac8a2));
      this.toPush.clear();
      this.toPush.addAll(local3_1_mf4127eda95cac8a2);
      this.toPush.addAll(local4_2_mf4127eda95cac8a2);
      this.toPush.addAll(local5_3_mf4127eda95cac8a2);
   }

   public Direction getPushDirection() {
      return this.pushDirection;
   }
}
