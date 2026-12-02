package baritone.pathing.movement.movements;

import baritone.Baritone;
import baritone.api.IBaritone;
import baritone.api.pathing.movement.MovementStatus;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.input.Input;
import baritone.pathing.movement.CalculationContext;
import baritone.pathing.movement.Movement;
import baritone.pathing.movement.MovementHelper;
import baritone.pathing.movement.MovementState;
import baritone.utils.BlockStateInterface;
import baritone.utils.pathing.MutableMoveResult;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.WaterFluid;

public class MovementParkour extends Movement {
   private static final BetterBlockPos[] EMPTY = new BetterBlockPos[0];
   private final Direction direction;
   private final int dist;
   private final boolean ascend;

   private static double costFromJumpDistance(int arg0_m189e7d6f99f13f6d) {
      switch (arg0_m189e7d6f99f13f6d) {
         case 2:
            return 9.26569376882094;
         case 3:
            return 13.89854065323141;
         case 4:
            return 14.255167498218103;
         default:
            throw new IllegalStateException("LOL " + arg0_m189e7d6f99f13f6d);
      }
   }

   @Override
   public boolean safeToCancel(MovementState arg0_m3b04b5c73967f3ff) {
      return arg0_m3b04b5c73967f3ff.getStatus() != MovementStatus.RUNNING;
   }

   public static MovementParkour cost(CalculationContext arg0_m16cde3eed8b474c9, BetterBlockPos arg1_m16cde3eed8b474c9, Direction arg2_m16cde3eed8b474c9) {
      MutableMoveResult local3_1_m16cde3eed8b474c9 = new MutableMoveResult();
      cost(
         arg0_m16cde3eed8b474c9,
         arg1_m16cde3eed8b474c9.x,
         arg1_m16cde3eed8b474c9.y,
         arg1_m16cde3eed8b474c9.z,
         arg2_m16cde3eed8b474c9,
         local3_1_m16cde3eed8b474c9
      );
      int local4_2_m16cde3eed8b474c9 = Math.abs(local3_1_m16cde3eed8b474c9.x - arg1_m16cde3eed8b474c9.x)
         + Math.abs(local3_1_m16cde3eed8b474c9.z - arg1_m16cde3eed8b474c9.z);
      return new MovementParkour(
         arg0_m16cde3eed8b474c9.getBaritone(),
         arg1_m16cde3eed8b474c9,
         local4_2_m16cde3eed8b474c9,
         arg2_m16cde3eed8b474c9,
         local3_1_m16cde3eed8b474c9.y > arg1_m16cde3eed8b474c9.y
      );
   }

   @Override
   public MovementState updateState(MovementState arg0_m31d88f1d2dcdb5e1) {
      super.updateState(arg0_m31d88f1d2dcdb5e1);
      if (arg0_m31d88f1d2dcdb5e1.getStatus() != MovementStatus.RUNNING) {
         return arg0_m31d88f1d2dcdb5e1;
      }

      if (this.ctx.playerFeet().y < this.src.y) {
         this.logDebug("sorry");
         return arg0_m31d88f1d2dcdb5e1.setStatus(MovementStatus.UNREACHABLE);
      }

      if (this.dist >= 4 || this.ascend) {
         arg0_m31d88f1d2dcdb5e1.setInput(Input.SPRINT, true);
      }

      MovementHelper.moveTowards(this.ctx, arg0_m31d88f1d2dcdb5e1, this.dest);
      if (this.ctx.playerFeet().equals(this.dest)) {
         Block local2_5_m31d88f1d2dcdb5e1 = BlockStateInterface.getBlock(this.ctx, this.dest);
         if (local2_5_m31d88f1d2dcdb5e1 == Blocks.VINE || local2_5_m31d88f1d2dcdb5e1 == Blocks.LADDER) {
            return arg0_m31d88f1d2dcdb5e1.setStatus(MovementStatus.SUCCESS);
         }

         if (this.ctx.player().position().y - this.ctx.playerFeet().getY() < 0.094) {
            arg0_m31d88f1d2dcdb5e1.setStatus(MovementStatus.SUCCESS);
         }
      } else if (!this.ctx.playerFeet().equals(this.src)) {
         if (!this.ctx.playerFeet().equals(this.src.relative(this.direction)) && !(this.ctx.player().position().y - this.src.y > 1.0E-4)) {
            if (!this.ctx.playerFeet().equals(this.dest.relative(this.direction, -1))) {
               arg0_m31d88f1d2dcdb5e1.setInput(Input.SPRINT, false);
               if (this.ctx.playerFeet().equals(this.src.relative(this.direction, -1))) {
                  MovementHelper.moveTowards(this.ctx, arg0_m31d88f1d2dcdb5e1, this.src);
               } else {
                  MovementHelper.moveTowards(this.ctx, arg0_m31d88f1d2dcdb5e1, this.src.relative(this.direction, -1));
               }
            }
         } else {
            if (Baritone.settings().allowPlace.value
               && ((Baritone)this.baritone).getInventoryBehavior().hasGenericThrowaway()
               && !MovementHelper.canWalkOn(this.ctx, this.dest.below())
               && !this.ctx.player().onGround()
               && MovementHelper.attemptToPlaceABlock(arg0_m31d88f1d2dcdb5e1, this.baritone, this.dest.below(), true, false)
                  == MovementHelper.PlaceResult.READY_TO_PLACE) {
               arg0_m31d88f1d2dcdb5e1.setInput(Input.CLICK_RIGHT, true);
            }

            if (this.dist == 3 && !this.ascend) {
               double local2_12_m31d88f1d2dcdb5e1 = this.src.x + 0.5 - this.ctx.player().position().x;
               double local4_13_m31d88f1d2dcdb5e1 = this.src.z + 0.5 - this.ctx.player().position().z;
               double local6_14_m31d88f1d2dcdb5e1 = Math.max(Math.abs(local2_12_m31d88f1d2dcdb5e1), Math.abs(local4_13_m31d88f1d2dcdb5e1));
               if (local6_14_m31d88f1d2dcdb5e1 < 0.7) {
                  return arg0_m31d88f1d2dcdb5e1;
               }
            }

            arg0_m31d88f1d2dcdb5e1.setInput(Input.JUMP, true);
         }
      }

      return arg0_m31d88f1d2dcdb5e1;
   }

   public static void cost(
      CalculationContext arg0_m6e0c66ab60c95c5e,
      int arg1_m6e0c66ab60c95c5e,
      int arg2_m6e0c66ab60c95c5e,
      int arg3_m6e0c66ab60c95c5e,
      Direction arg4_m6e0c66ab60c95c5e,
      MutableMoveResult arg5_m6e0c66ab60c95c5e
   ) {
      if (!arg0_m6e0c66ab60c95c5e.allowFly) {
         if (arg0_m6e0c66ab60c95c5e.allowParkour) {
            if (arg0_m6e0c66ab60c95c5e.allowJumpAtBuildLimit || arg2_m6e0c66ab60c95c5e < arg0_m6e0c66ab60c95c5e.world.getMaxY()) {
               int local6_4_m6e0c66ab60c95c5e = arg4_m6e0c66ab60c95c5e.getStepX();
               int local7_5_m6e0c66ab60c95c5e = arg4_m6e0c66ab60c95c5e.getStepZ();
               if (MovementHelper.fullyPassable(
                  arg0_m6e0c66ab60c95c5e,
                  arg1_m6e0c66ab60c95c5e + local6_4_m6e0c66ab60c95c5e,
                  arg2_m6e0c66ab60c95c5e,
                  arg3_m6e0c66ab60c95c5e + local7_5_m6e0c66ab60c95c5e
               )) {
                  BlockState local8_7_m6e0c66ab60c95c5e = arg0_m6e0c66ab60c95c5e.get(
                     arg1_m6e0c66ab60c95c5e + local6_4_m6e0c66ab60c95c5e, arg2_m6e0c66ab60c95c5e - 1, arg3_m6e0c66ab60c95c5e + local7_5_m6e0c66ab60c95c5e
                  );
                  if (!MovementHelper.canWalkOn(
                     arg0_m6e0c66ab60c95c5e,
                     arg1_m6e0c66ab60c95c5e + local6_4_m6e0c66ab60c95c5e,
                     arg2_m6e0c66ab60c95c5e - 1,
                     arg3_m6e0c66ab60c95c5e + local7_5_m6e0c66ab60c95c5e,
                     local8_7_m6e0c66ab60c95c5e
                  )) {
                     if (!MovementHelper.avoidWalkingInto(local8_7_m6e0c66ab60c95c5e)
                        || local8_7_m6e0c66ab60c95c5e.getFluidState().getType() instanceof WaterFluid) {
                        if (MovementHelper.fullyPassable(
                           arg0_m6e0c66ab60c95c5e,
                           arg1_m6e0c66ab60c95c5e + local6_4_m6e0c66ab60c95c5e,
                           arg2_m6e0c66ab60c95c5e + 1,
                           arg3_m6e0c66ab60c95c5e + local7_5_m6e0c66ab60c95c5e
                        )) {
                           if (MovementHelper.fullyPassable(
                              arg0_m6e0c66ab60c95c5e,
                              arg1_m6e0c66ab60c95c5e + local6_4_m6e0c66ab60c95c5e,
                              arg2_m6e0c66ab60c95c5e + 2,
                              arg3_m6e0c66ab60c95c5e + local7_5_m6e0c66ab60c95c5e
                           )) {
                              if (MovementHelper.fullyPassable(
                                 arg0_m6e0c66ab60c95c5e, arg1_m6e0c66ab60c95c5e, arg2_m6e0c66ab60c95c5e + 2, arg3_m6e0c66ab60c95c5e
                              )) {
                                 BlockState local9_13_m6e0c66ab60c95c5e = arg0_m6e0c66ab60c95c5e.get(
                                    arg1_m6e0c66ab60c95c5e, arg2_m6e0c66ab60c95c5e - 1, arg3_m6e0c66ab60c95c5e
                                 );
                                 if (local9_13_m6e0c66ab60c95c5e.getBlock() != Blocks.VINE
                                    && local9_13_m6e0c66ab60c95c5e.getBlock() != Blocks.LADDER
                                    && !(local9_13_m6e0c66ab60c95c5e.getBlock() instanceof StairBlock)
                                    && !MovementHelper.isBottomSlab(local9_13_m6e0c66ab60c95c5e)) {
                                    if (!arg0_m6e0c66ab60c95c5e.assumeWalkOnWater || local9_13_m6e0c66ab60c95c5e.getFluidState().isEmpty()) {
                                       if (arg0_m6e0c66ab60c95c5e.get(arg1_m6e0c66ab60c95c5e, arg2_m6e0c66ab60c95c5e, arg3_m6e0c66ab60c95c5e)
                                          .getFluidState()
                                          .isEmpty()) {
                                          int local10_18_m6e0c66ab60c95c5e;
                                          if (local9_13_m6e0c66ab60c95c5e.getBlock() == Blocks.SOUL_SAND) {
                                             local10_18_m6e0c66ab60c95c5e = 2;
                                          } else if (arg0_m6e0c66ab60c95c5e.canSprint) {
                                             local10_18_m6e0c66ab60c95c5e = 4;
                                          } else {
                                             local10_18_m6e0c66ab60c95c5e = 3;
                                          }

                                          int local11_23_m6e0c66ab60c95c5e = 1;

                                          for (int local12_24_m6e0c66ab60c95c5e = 2;
                                             local12_24_m6e0c66ab60c95c5e <= local10_18_m6e0c66ab60c95c5e;
                                             local11_23_m6e0c66ab60c95c5e = local12_24_m6e0c66ab60c95c5e++
                                          ) {
                                             int local13_25_m6e0c66ab60c95c5e = arg1_m6e0c66ab60c95c5e
                                                + local6_4_m6e0c66ab60c95c5e * local12_24_m6e0c66ab60c95c5e;
                                             int local14_26_m6e0c66ab60c95c5e = arg3_m6e0c66ab60c95c5e
                                                + local7_5_m6e0c66ab60c95c5e * local12_24_m6e0c66ab60c95c5e;
                                             if (!MovementHelper.fullyPassable(
                                                   arg0_m6e0c66ab60c95c5e,
                                                   local13_25_m6e0c66ab60c95c5e,
                                                   arg2_m6e0c66ab60c95c5e + 1,
                                                   local14_26_m6e0c66ab60c95c5e
                                                )
                                                || !MovementHelper.fullyPassable(
                                                   arg0_m6e0c66ab60c95c5e,
                                                   local13_25_m6e0c66ab60c95c5e,
                                                   arg2_m6e0c66ab60c95c5e + 2,
                                                   local14_26_m6e0c66ab60c95c5e
                                                )) {
                                                break;
                                             }

                                             BlockState local15_29_m6e0c66ab60c95c5e = arg0_m6e0c66ab60c95c5e.bsi
                                                .get0(local13_25_m6e0c66ab60c95c5e, arg2_m6e0c66ab60c95c5e, local14_26_m6e0c66ab60c95c5e);
                                             if (!MovementHelper.fullyPassable(
                                                arg0_m6e0c66ab60c95c5e,
                                                local13_25_m6e0c66ab60c95c5e,
                                                arg2_m6e0c66ab60c95c5e,
                                                local14_26_m6e0c66ab60c95c5e,
                                                local15_29_m6e0c66ab60c95c5e
                                             )) {
                                                if (local12_24_m6e0c66ab60c95c5e <= 3
                                                   && arg0_m6e0c66ab60c95c5e.allowParkourAscend
                                                   && arg0_m6e0c66ab60c95c5e.canSprint
                                                   && MovementHelper.canWalkOn(
                                                      arg0_m6e0c66ab60c95c5e,
                                                      local13_25_m6e0c66ab60c95c5e,
                                                      arg2_m6e0c66ab60c95c5e,
                                                      local14_26_m6e0c66ab60c95c5e,
                                                      local15_29_m6e0c66ab60c95c5e
                                                   )
                                                   && checkOvershootSafety(
                                                      arg0_m6e0c66ab60c95c5e.bsi,
                                                      local13_25_m6e0c66ab60c95c5e + local6_4_m6e0c66ab60c95c5e,
                                                      arg2_m6e0c66ab60c95c5e + 1,
                                                      local14_26_m6e0c66ab60c95c5e + local7_5_m6e0c66ab60c95c5e
                                                   )) {
                                                   arg5_m6e0c66ab60c95c5e.x = local13_25_m6e0c66ab60c95c5e;
                                                   arg5_m6e0c66ab60c95c5e.y = arg2_m6e0c66ab60c95c5e + 1;
                                                   arg5_m6e0c66ab60c95c5e.z = local14_26_m6e0c66ab60c95c5e;
                                                   arg5_m6e0c66ab60c95c5e.cost = local12_24_m6e0c66ab60c95c5e * 3.563791874554526
                                                      + arg0_m6e0c66ab60c95c5e.jumpPenalty;
                                                   return;
                                                }
                                                break;
                                             }

                                             BlockState local16_31_m6e0c66ab60c95c5e = arg0_m6e0c66ab60c95c5e.bsi
                                                .get0(local13_25_m6e0c66ab60c95c5e, arg2_m6e0c66ab60c95c5e - 1, local14_26_m6e0c66ab60c95c5e);
                                             if (local16_31_m6e0c66ab60c95c5e.getBlock() != Blocks.FARMLAND
                                                   && MovementHelper.canWalkOn(
                                                      arg0_m6e0c66ab60c95c5e,
                                                      local13_25_m6e0c66ab60c95c5e,
                                                      arg2_m6e0c66ab60c95c5e - 1,
                                                      local14_26_m6e0c66ab60c95c5e,
                                                      local16_31_m6e0c66ab60c95c5e
                                                   )
                                                || Math.min(16, arg0_m6e0c66ab60c95c5e.frostWalker + 2) >= local12_24_m6e0c66ab60c95c5e
                                                   && MovementHelper.canUseFrostWalker(arg0_m6e0c66ab60c95c5e, local16_31_m6e0c66ab60c95c5e)) {
                                                if (checkOvershootSafety(
                                                   arg0_m6e0c66ab60c95c5e.bsi,
                                                   local13_25_m6e0c66ab60c95c5e + local6_4_m6e0c66ab60c95c5e,
                                                   arg2_m6e0c66ab60c95c5e,
                                                   local14_26_m6e0c66ab60c95c5e + local7_5_m6e0c66ab60c95c5e
                                                )) {
                                                   arg5_m6e0c66ab60c95c5e.x = local13_25_m6e0c66ab60c95c5e;
                                                   arg5_m6e0c66ab60c95c5e.y = arg2_m6e0c66ab60c95c5e;
                                                   arg5_m6e0c66ab60c95c5e.z = local14_26_m6e0c66ab60c95c5e;
                                                   arg5_m6e0c66ab60c95c5e.cost = costFromJumpDistance(local12_24_m6e0c66ab60c95c5e)
                                                      + arg0_m6e0c66ab60c95c5e.jumpPenalty;
                                                   return;
                                                }
                                                break;
                                             }

                                             if (!MovementHelper.fullyPassable(
                                                arg0_m6e0c66ab60c95c5e, local13_25_m6e0c66ab60c95c5e, arg2_m6e0c66ab60c95c5e + 3, local14_26_m6e0c66ab60c95c5e
                                             )) {
                                                break;
                                             }
                                          }

                                          if (arg0_m6e0c66ab60c95c5e.allowParkourPlace) {
                                             for (int local12_39_m6e0c66ab60c95c5e = local11_23_m6e0c66ab60c95c5e;
                                                local12_39_m6e0c66ab60c95c5e > 1;
                                                local12_39_m6e0c66ab60c95c5e--
                                             ) {
                                                int local13_40_m6e0c66ab60c95c5e = arg1_m6e0c66ab60c95c5e
                                                   + local12_39_m6e0c66ab60c95c5e * local6_4_m6e0c66ab60c95c5e;
                                                int local14_41_m6e0c66ab60c95c5e = arg3_m6e0c66ab60c95c5e
                                                   + local12_39_m6e0c66ab60c95c5e * local7_5_m6e0c66ab60c95c5e;
                                                BlockState local15_42_m6e0c66ab60c95c5e = arg0_m6e0c66ab60c95c5e.get(
                                                   local13_40_m6e0c66ab60c95c5e, arg2_m6e0c66ab60c95c5e - 1, local14_41_m6e0c66ab60c95c5e
                                                );
                                                double local16_43_m6e0c66ab60c95c5e = arg0_m6e0c66ab60c95c5e.costOfPlacingAt(
                                                   local13_40_m6e0c66ab60c95c5e,
                                                   arg2_m6e0c66ab60c95c5e - 1,
                                                   local14_41_m6e0c66ab60c95c5e,
                                                   local15_42_m6e0c66ab60c95c5e
                                                );
                                                if (!(local16_43_m6e0c66ab60c95c5e >= 1000000.0)
                                                   && MovementHelper.isReplaceable(
                                                      local13_40_m6e0c66ab60c95c5e,
                                                      arg2_m6e0c66ab60c95c5e - 1,
                                                      local14_41_m6e0c66ab60c95c5e,
                                                      local15_42_m6e0c66ab60c95c5e,
                                                      arg0_m6e0c66ab60c95c5e.bsi
                                                   )
                                                   && checkOvershootSafety(
                                                      arg0_m6e0c66ab60c95c5e.bsi,
                                                      local13_40_m6e0c66ab60c95c5e + local6_4_m6e0c66ab60c95c5e,
                                                      arg2_m6e0c66ab60c95c5e,
                                                      local14_41_m6e0c66ab60c95c5e + local7_5_m6e0c66ab60c95c5e
                                                   )) {
                                                   for (int local18_47_m6e0c66ab60c95c5e = 0; local18_47_m6e0c66ab60c95c5e < 5; local18_47_m6e0c66ab60c95c5e++) {
                                                      int local19_48_m6e0c66ab60c95c5e = local13_40_m6e0c66ab60c95c5e
                                                         + HORIZONTALS_BUT_ALSO_DOWN_____SO_EVERY_DIRECTION_EXCEPT_UP[local18_47_m6e0c66ab60c95c5e].getStepX();
                                                      int local20_49_m6e0c66ab60c95c5e = arg2_m6e0c66ab60c95c5e
                                                         - 1
                                                         + HORIZONTALS_BUT_ALSO_DOWN_____SO_EVERY_DIRECTION_EXCEPT_UP[local18_47_m6e0c66ab60c95c5e].getStepY();
                                                      int local21_50_m6e0c66ab60c95c5e = local14_41_m6e0c66ab60c95c5e
                                                         + HORIZONTALS_BUT_ALSO_DOWN_____SO_EVERY_DIRECTION_EXCEPT_UP[local18_47_m6e0c66ab60c95c5e].getStepZ();
                                                      if ((
                                                            local19_48_m6e0c66ab60c95c5e != local13_40_m6e0c66ab60c95c5e - local6_4_m6e0c66ab60c95c5e
                                                               || local21_50_m6e0c66ab60c95c5e != local14_41_m6e0c66ab60c95c5e - local7_5_m6e0c66ab60c95c5e
                                                         )
                                                         && MovementHelper.canPlaceAgainst(
                                                            arg0_m6e0c66ab60c95c5e.bsi,
                                                            local19_48_m6e0c66ab60c95c5e,
                                                            local20_49_m6e0c66ab60c95c5e,
                                                            local21_50_m6e0c66ab60c95c5e
                                                         )) {
                                                         arg5_m6e0c66ab60c95c5e.x = local13_40_m6e0c66ab60c95c5e;
                                                         arg5_m6e0c66ab60c95c5e.y = arg2_m6e0c66ab60c95c5e;
                                                         arg5_m6e0c66ab60c95c5e.z = local14_41_m6e0c66ab60c95c5e;
                                                         arg5_m6e0c66ab60c95c5e.cost = costFromJumpDistance(local12_39_m6e0c66ab60c95c5e)
                                                            + local16_43_m6e0c66ab60c95c5e
                                                            + arg0_m6e0c66ab60c95c5e.jumpPenalty;
                                                         return;
                                                      }
                                                   }
                                                }
                                             }
                                          }
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private MovementParkour(
      IBaritone arg0_ma26acedaeff824fb,
      BetterBlockPos arg1_ma26acedaeff824fb,
      int arg2_ma26acedaeff824fb,
      Direction arg3_ma26acedaeff824fb,
      boolean arg4_ma26acedaeff824fb
   ) {
      super(
         arg0_ma26acedaeff824fb,
         arg1_ma26acedaeff824fb,
         arg1_ma26acedaeff824fb.relative(arg3_ma26acedaeff824fb, arg2_ma26acedaeff824fb).above(arg4_ma26acedaeff824fb ? 1 : 0),
         EMPTY,
         arg1_ma26acedaeff824fb.relative(arg3_ma26acedaeff824fb, arg2_ma26acedaeff824fb).below(arg4_ma26acedaeff824fb ? 0 : 1)
      );
      this.direction = arg3_ma26acedaeff824fb;
      this.dist = arg2_ma26acedaeff824fb;
      this.ascend = arg4_ma26acedaeff824fb;
   }

   @Override
   public double calculateCost(CalculationContext arg0_m119ec8eaaa42cfd6) {
      MutableMoveResult local2_1_m119ec8eaaa42cfd6 = new MutableMoveResult();
      cost(arg0_m119ec8eaaa42cfd6, this.src.x, this.src.y, this.src.z, this.direction, local2_1_m119ec8eaaa42cfd6);
      return local2_1_m119ec8eaaa42cfd6.x == this.dest.x && local2_1_m119ec8eaaa42cfd6.y == this.dest.y && local2_1_m119ec8eaaa42cfd6.z == this.dest.z
         ? local2_1_m119ec8eaaa42cfd6.cost
         : 1000000.0;
   }

   @Override
   protected Set<BetterBlockPos> calculateValidPositions() {
      Set<BetterBlockPos> local1_1_mee5d9df48bfff602 = new HashSet<>();

      for (int local2_2_mee5d9df48bfff602 = 0; local2_2_mee5d9df48bfff602 <= this.dist; local2_2_mee5d9df48bfff602++) {
         for (int local3_3_mee5d9df48bfff602 = 0; local3_3_mee5d9df48bfff602 < 2; local3_3_mee5d9df48bfff602++) {
            local1_1_mee5d9df48bfff602.add(this.src.relative(this.direction, local2_2_mee5d9df48bfff602).above(local3_3_mee5d9df48bfff602));
         }
      }

      return local1_1_mee5d9df48bfff602;
   }

   private static boolean checkOvershootSafety(
      BlockStateInterface arg0_mfdd9a94e77b6c910, int arg1_mfdd9a94e77b6c910, int arg2_mfdd9a94e77b6c910, int arg3_mfdd9a94e77b6c910
   ) {
      return !MovementHelper.avoidWalkingInto(arg0_mfdd9a94e77b6c910.get0(arg1_mfdd9a94e77b6c910, arg2_mfdd9a94e77b6c910, arg3_mfdd9a94e77b6c910))
         && !MovementHelper.avoidWalkingInto(arg0_mfdd9a94e77b6c910.get0(arg1_mfdd9a94e77b6c910, arg2_mfdd9a94e77b6c910 + 1, arg3_mfdd9a94e77b6c910));
   }
}
