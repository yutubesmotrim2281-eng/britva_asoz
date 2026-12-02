package baritone.pathing.movement;

import baritone.Baritone;
import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.pathing.movement.ActionCosts;
import baritone.api.pathing.movement.MovementStatus;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.Helper;
import baritone.api.utils.HumanGaze;
import baritone.api.utils.HumanMotion;
import baritone.api.utils.IPlayerContext;
import baritone.api.utils.MoveGeom;
import baritone.api.utils.RayTraceUtils;
import baritone.api.utils.Rotation;
import baritone.api.utils.RotationUtils;
import baritone.api.utils.VecUtils;
import baritone.api.utils.Voxels;
import baritone.api.utils.input.Input;
import baritone.pathing.precompute.Ternary;
import baritone.utils.BlockStateInterface;
import baritone.utils.ToolSet;
import baritone.utils.WalkHumanizer;
import baritone.utils.WorldVoxels;
import britva.client.module.impl.player.MineBaritone;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.AzaleaBlock;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.CauldronBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.EndPortalBlock;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.FrostedIceBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.InfestedBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.ScaffoldingBlock;
import net.minecraft.world.level.block.SculkSensorBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.StainedGlassBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WaterlilyBlock;
import net.minecraft.world.level.block.piston.MovingPistonBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.WaterFluid;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;

public interface MovementHelper extends Helper, ActionCosts {
   float STEER_YAW_ERROR_DEG = 25.0F;
   boolean LAND_CELL = !"false".equals(System.getProperty("move.landCell"));
   double AIM_DEAD_ZONE = 0.45;
   double AIR_AIM_HOLD = 1.2;
   int SWIM_LAYERS = 4;

   static boolean stepAheadJumpable(IPlayerContext arg0_m18857a03d43ca44d, float arg1_m18857a03d43ca44d) {
      return arg0_m18857a03d43ca44d.player() != null
         && MoveGeom.stepAheadJumpable(
            voxels(arg0_m18857a03d43ca44d),
            arg0_m18857a03d43ca44d.player().getX(),
            arg0_m18857a03d43ca44d.player().getY(),
            arg0_m18857a03d43ca44d.player().getZ(),
            arg1_m18857a03d43ca44d
         );
   }

   static void moveTowardsWithoutRotation(IPlayerContext arg0_m272b65675c1b1f25, MovementState arg1_m272b65675c1b1f25, float arg2_m272b65675c1b1f25) {
      MovementOption.getOptions(
            Mth.sin(arg0_m272b65675c1b1f25.playerRotations().getYaw() * (float) (Math.PI / 180.0)),
            Mth.cos(arg0_m272b65675c1b1f25.playerRotations().getYaw() * (float) (Math.PI / 180.0)),
            Baritone.settings().allowSprint.value
         )
         .min(
            Comparator.comparing(
               arg1_mc1583a33a6b36a68 -> arg1_mc1583a33a6b36a68.distanceToSq(
                  Mth.sin(arg2_m272b65675c1b1f25 * (float) (Math.PI / 180.0)), Mth.cos(arg2_m272b65675c1b1f25 * (float) (Math.PI / 180.0))
               )
            )
         )
         .ifPresent(arg1_mc44912c1a879b968 -> arg1_mc44912c1a879b968.setInputs(arg1_m272b65675c1b1f25));
   }

   static boolean isLiquid(IPlayerContext arg0_ma99c3ddc805a6358, BlockPos arg1_ma99c3ddc805a6358) {
      return isLiquid(BlockStateInterface.get(arg0_ma99c3ddc805a6358, arg1_ma99c3ddc805a6358));
   }

   static boolean mustBeSolidToWalkOn(
      CalculationContext arg0_mbe18704a873db0bd,
      int arg1_mbe18704a873db0bd,
      int arg2_mbe18704a873db0bd,
      int arg3_mbe18704a873db0bd,
      BlockState arg4_mbe18704a873db0bd
   ) {
      Block local5_1_mbe18704a873db0bd = arg4_mbe18704a873db0bd.getBlock();
      if (local5_1_mbe18704a873db0bd != Blocks.LADDER && local5_1_mbe18704a873db0bd != Blocks.VINE) {
         if (!arg4_mbe18704a873db0bd.getFluidState().isEmpty()) {
            if (local5_1_mbe18704a873db0bd instanceof SlabBlock) {
               if (arg4_mbe18704a873db0bd.getValue(SlabBlock.TYPE) != SlabType.BOTTOM) {
                  return true;
               }
            } else if (local5_1_mbe18704a873db0bd instanceof StairBlock) {
               if (arg4_mbe18704a873db0bd.getValue(StairBlock.HALF) == Half.TOP) {
                  return true;
               }

               StairsShape local6_6_mbe18704a873db0bd = arg4_mbe18704a873db0bd.getValue(StairBlock.SHAPE);
               if (local6_6_mbe18704a873db0bd == StairsShape.INNER_LEFT || local6_6_mbe18704a873db0bd == StairsShape.INNER_RIGHT) {
                  return true;
               }
            } else if (local5_1_mbe18704a873db0bd instanceof TrapDoorBlock) {
               if (!arg4_mbe18704a873db0bd.getValue(TrapDoorBlock.OPEN) && arg4_mbe18704a873db0bd.getValue(TrapDoorBlock.HALF) == Half.TOP) {
                  return true;
               }
            } else {
               if (local5_1_mbe18704a873db0bd == Blocks.SCAFFOLDING) {
                  return true;
               }

               if (local5_1_mbe18704a873db0bd instanceof LeavesBlock) {
                  return true;
               }
            }

            if (arg0_mbe18704a873db0bd.assumeWalkOnWater) {
               return false;
            }

            Block local6_14_mbe18704a873db0bd = arg0_mbe18704a873db0bd.getBlock(arg1_mbe18704a873db0bd, arg2_mbe18704a873db0bd + 1, arg3_mbe18704a873db0bd);
            if (local6_14_mbe18704a873db0bd instanceof LiquidBlock) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   static boolean canWalkThrough(BlockStateInterface arg0_ma954443225a21517, int arg1_ma954443225a21517, int arg2_ma954443225a21517, int arg3_ma954443225a21517) {
      return canWalkThrough(
         arg0_ma954443225a21517,
         arg1_ma954443225a21517,
         arg2_ma954443225a21517,
         arg3_ma954443225a21517,
         arg0_ma954443225a21517.get0(arg1_ma954443225a21517, arg2_ma954443225a21517, arg3_ma954443225a21517)
      );
   }

   static void moveTowardsPoint(IPlayerContext arg0_m947cb641dec9c17b, MovementState arg1_m947cb641dec9c17b, Vec3 arg2_m947cb641dec9c17b) {
      moveTowardsPoint(arg0_m947cb641dec9c17b, arg1_m947cb641dec9c17b, arg2_m947cb641dec9c17b, false);
   }

   static boolean canWalkOn(CalculationContext arg0_mcae95f4613aff2db, int arg1_mcae95f4613aff2db, int arg2_mcae95f4613aff2db, int arg3_mcae95f4613aff2db) {
      return canWalkOn(
         arg0_mcae95f4613aff2db,
         arg1_mcae95f4613aff2db,
         arg2_mcae95f4613aff2db,
         arg3_mcae95f4613aff2db,
         arg0_mcae95f4613aff2db.get(arg1_mcae95f4613aff2db, arg2_mcae95f4613aff2db, arg3_mcae95f4613aff2db)
      );
   }

   static boolean fullyPassable(IPlayerContext arg0_m110af6410762e2c2, BlockPos arg1_m110af6410762e2c2) {
      BlockState local2_1_m110af6410762e2c2 = arg0_m110af6410762e2c2.world().getBlockState(arg1_m110af6410762e2c2);
      Ternary local3_2_m110af6410762e2c2 = fullyPassableBlockState(local2_1_m110af6410762e2c2);
      if (local3_2_m110af6410762e2c2 == Ternary.YES) {
         return true;
      } else {
         return local3_2_m110af6410762e2c2 == Ternary.NO ? false : local2_1_m110af6410762e2c2.isPathfindable(PathComputationType.LAND);
      }
   }

   static boolean jumpUrgent(IPlayerContext arg0_mbb3fc9b725e9fb2d) {
      LocalPlayer local1_1_mbb3fc9b725e9fb2d = arg0_mbb3fc9b725e9fb2d.player();
      return local1_1_mbb3fc9b725e9fb2d != null
         && local1_1_mbb3fc9b725e9fb2d.onGround()
         && (local1_1_mbb3fc9b725e9fb2d.horizontalCollision || leavingSupport(arg0_mbb3fc9b725e9fb2d));
   }

   @Deprecated
   static boolean isReplacable(
      int arg0_m470d159cac3a2196,
      int arg1_m470d159cac3a2196,
      int arg2_m470d159cac3a2196,
      BlockState arg3_m470d159cac3a2196,
      BlockStateInterface arg4_m470d159cac3a2196
   ) {
      return isReplaceable(arg0_m470d159cac3a2196, arg1_m470d159cac3a2196, arg2_m470d159cac3a2196, arg3_m470d159cac3a2196, arg4_m470d159cac3a2196);
   }

   static boolean avoidAdjacentBreaking(
      BlockStateInterface arg0_m852a793966458da2,
      int arg1_m852a793966458da2,
      int arg2_m852a793966458da2,
      int arg3_m852a793966458da2,
      boolean arg4_m852a793966458da2
   ) {
      BlockState local5_1_m852a793966458da2 = arg0_m852a793966458da2.get0(arg1_m852a793966458da2, arg2_m852a793966458da2, arg3_m852a793966458da2);
      Block local6_2_m852a793966458da2 = local5_1_m852a793966458da2.getBlock();
      if (!arg4_m852a793966458da2
         && local6_2_m852a793966458da2 instanceof FallingBlock
         && Baritone.settings().avoidUpdatingFallingBlocks.value
         && FallingBlock.isFree(arg0_m852a793966458da2.get0(arg1_m852a793966458da2, arg2_m852a793966458da2 - 1, arg3_m852a793966458da2))) {
         return true;
      }

      if (local6_2_m852a793966458da2 instanceof LiquidBlock) {
         if (!arg4_m852a793966458da2 && !Baritone.settings().strictLiquidCheck.value) {
            int local7_6_m852a793966458da2 = local5_1_m852a793966458da2.getValue(LiquidBlock.LEVEL);
            return local7_6_m852a793966458da2 == 0
               ? true
               : !(arg0_m852a793966458da2.get0(arg1_m852a793966458da2, arg2_m852a793966458da2 - 1, arg3_m852a793966458da2).getBlock() instanceof LiquidBlock);
         } else {
            return true;
         }
      } else {
         return !local5_1_m852a793966458da2.getFluidState().isEmpty();
      }
   }

   static boolean canWalkThrough(
      BlockStateInterface arg0_m22baf0f26e6b8276,
      int arg1_m22baf0f26e6b8276,
      int arg2_m22baf0f26e6b8276,
      int arg3_m22baf0f26e6b8276,
      BlockState arg4_m22baf0f26e6b8276
   ) {
      Ternary local5_1_m22baf0f26e6b8276 = canWalkThroughBlockState(arg4_m22baf0f26e6b8276);
      if (local5_1_m22baf0f26e6b8276 == Ternary.YES) {
         return true;
      } else {
         return local5_1_m22baf0f26e6b8276 == Ternary.NO
            ? false
            : canWalkThroughPosition(arg0_m22baf0f26e6b8276, arg1_m22baf0f26e6b8276, arg2_m22baf0f26e6b8276, arg3_m22baf0f26e6b8276, arg4_m22baf0f26e6b8276);
      }
   }

   static boolean canWalkOn(IPlayerContext arg0_m5cb93d532393b4a1, BetterBlockPos arg1_m5cb93d532393b4a1, BlockState arg2_m5cb93d532393b4a1) {
      return canWalkOn(
         new BlockStateInterface(arg0_m5cb93d532393b4a1), arg1_m5cb93d532393b4a1.x, arg1_m5cb93d532393b4a1.y, arg1_m5cb93d532393b4a1.z, arg2_m5cb93d532393b4a1
      );
   }

   static boolean isWater(IPlayerContext arg0_m58f0c44bfb6f89f2, BlockPos arg1_m58f0c44bfb6f89f2) {
      return isWater(BlockStateInterface.get(arg0_m58f0c44bfb6f89f2, arg1_m58f0c44bfb6f89f2));
   }

   static double stepClearanceMin(IPlayerContext arg0_m4e3f18a94ead3a0b) {
      LocalPlayer local1_1_m4e3f18a94ead3a0b = arg0_m4e3f18a94ead3a0b.player();
      if (local1_1_m4e3f18a94ead3a0b == null) {
         return 0.7;
      }

      Vec3 local2_3_m4e3f18a94ead3a0b = local1_1_m4e3f18a94ead3a0b.getDeltaMovement();
      double local3_4_m4e3f18a94ead3a0b = local1_1_m4e3f18a94ead3a0b.getAttributeValue(Attributes.MOVEMENT_SPEED) * 0.98;
      double local5_5_m4e3f18a94ead3a0b = Math.max(
         Math.sqrt(local2_3_m4e3f18a94ead3a0b.x * local2_3_m4e3f18a94ead3a0b.x + local2_3_m4e3f18a94ead3a0b.z * local2_3_m4e3f18a94ead3a0b.z),
         local3_4_m4e3f18a94ead3a0b * 0.546 / 0.454
      );
      return stepClearance(arg0_m4e3f18a94ead3a0b) - (local5_5_m4e3f18a94ead3a0b + local3_4_m4e3f18a94ead3a0b);
   }

   static boolean canWalkOn(
      BlockStateInterface arg0_me28733ba24ca4ddf,
      int arg1_me28733ba24ca4ddf,
      int arg2_me28733ba24ca4ddf,
      int arg3_me28733ba24ca4ddf,
      BlockState arg4_me28733ba24ca4ddf
   ) {
      Ternary local5_1_me28733ba24ca4ddf = canWalkOnBlockState(arg4_me28733ba24ca4ddf);
      if (local5_1_me28733ba24ca4ddf == Ternary.YES) {
         return true;
      } else {
         return local5_1_me28733ba24ca4ddf == Ternary.NO
            ? false
            : canWalkOnPosition(arg0_me28733ba24ca4ddf, arg1_me28733ba24ca4ddf, arg2_me28733ba24ca4ddf, arg3_me28733ba24ca4ddf, arg4_me28733ba24ca4ddf);
      }
   }

   static void sinkInto(IPlayerContext arg0_m24a040119c535b91, MovementState arg1_m24a040119c535b91, BlockPos arg2_m24a040119c535b91) {
      Vec3 local3_1_m24a040119c535b91 = arg0_m24a040119c535b91.player().position();
      double local4_2_m24a040119c535b91 = arg2_m24a040119c535b91.getX() + 0.5;
      double local6_3_m24a040119c535b91 = arg2_m24a040119c535b91.getZ() + 0.5;
      WalkHumanizer local8_4_m24a040119c535b91 = WalkHumanizer.of(arg0_m24a040119c535b91);
      float local9_7_m24a040119c535b91 = local8_4_m24a040119c535b91 != null
         ? local8_4_m24a040119c535b91.pitchTarget(arg0_m24a040119c535b91.playerRotations().getPitch())
         : arg0_m24a040119c535b91.playerRotations().getPitch();
      arg1_m24a040119c535b91.ownSwim();
      if (Math.abs(local3_1_m24a040119c535b91.x - local4_2_m24a040119c535b91) <= 0.2
         && Math.abs(local3_1_m24a040119c535b91.z - local6_3_m24a040119c535b91) <= 0.2) {
         arg1_m24a040119c535b91.setTarget(
            new MovementState.MovementTarget(new Rotation(arg0_m24a040119c535b91.playerRotations().getYaw(), local9_7_m24a040119c535b91), false)
         );
         arg1_m24a040119c535b91.setInput(Input.SNEAK, true);
      } else {
         double local10_9_m24a040119c535b91 = Math.hypot(
            local4_2_m24a040119c535b91 - local3_1_m24a040119c535b91.x, local6_3_m24a040119c535b91 - local3_1_m24a040119c535b91.z
         );
         Rotation local12_10_m24a040119c535b91 = RotationUtils.calcRotationFromVec3d(
               arg0_m24a040119c535b91.playerHead(),
               new Vec3(local4_2_m24a040119c535b91, arg2_m24a040119c535b91.getY(), local6_3_m24a040119c535b91),
               arg0_m24a040119c535b91.playerRotations()
            )
            .withPitch(local9_7_m24a040119c535b91);
         arg1_m24a040119c535b91.setTarget(
            new MovementState.MovementTarget(
               local10_9_m24a040119c535b91 < 0.45
                  ? new Rotation(arg0_m24a040119c535b91.playerRotations().getYaw(), local9_7_m24a040119c535b91)
                  : local12_10_m24a040119c535b91,
               false
            )
         );
         float local13_14_m24a040119c535b91 = Mth.wrapDegrees(local12_10_m24a040119c535b91.getYaw() - arg0_m24a040119c535b91.playerRotations().getYaw());
         if (local8_4_m24a040119c535b91 != null) {
            local8_4_m24a040119c535b91.steerInputs(arg1_m24a040119c535b91, local13_14_m24a040119c535b91, true);
         }

         arg1_m24a040119c535b91.setInput(Input.MOVE_FORWARD, true);
         if (local8_4_m24a040119c535b91 == null && Math.abs(local13_14_m24a040119c535b91) > 27.0F) {
            arg1_m24a040119c535b91.setInput(local13_14_m24a040119c535b91 < 0.0F ? Input.MOVE_LEFT : Input.MOVE_RIGHT, true);
         }
      }
   }

   static boolean swimNear(IPlayerContext arg0_mb4d607eb42f952be, BlockPos arg1_mb4d607eb42f952be, BlockPos arg2_mb4d607eb42f952be) {
      int local3_1_mb4d607eb42f952be = arg2_mb4d607eb42f952be.getY() - arg1_mb4d607eb42f952be.getY();
      if (Math.abs(arg1_mb4d607eb42f952be.getX() - arg2_mb4d607eb42f952be.getX()) <= 1
         && Math.abs(arg1_mb4d607eb42f952be.getZ() - arg2_mb4d607eb42f952be.getZ()) <= 1
         && Math.abs(local3_1_mb4d607eb42f952be) <= 4
         && Baritone.settings().humanSwim.value
         && isWater(arg0_mb4d607eb42f952be, arg1_mb4d607eb42f952be)
         && isWater(arg0_mb4d607eb42f952be, arg2_mb4d607eb42f952be)) {
         for (int local4_4_mb4d607eb42f952be = 1; local4_4_mb4d607eb42f952be <= Math.abs(local3_1_mb4d607eb42f952be); local4_4_mb4d607eb42f952be++) {
            if (!isWater(
               arg0_mb4d607eb42f952be, arg1_mb4d607eb42f952be.above(local3_1_mb4d607eb42f952be > 0 ? local4_4_mb4d607eb42f952be : -local4_4_mb4d607eb42f952be)
            )) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   static boolean isReplaceable(
      int arg0_m8753d3a0ed8b91fb,
      int arg1_m8753d3a0ed8b91fb,
      int arg2_m8753d3a0ed8b91fb,
      BlockState arg3_m8753d3a0ed8b91fb,
      BlockStateInterface arg4_m8753d3a0ed8b91fb
   ) {
      Block local5_1_m8753d3a0ed8b91fb = arg3_m8753d3a0ed8b91fb.getBlock();
      if (local5_1_m8753d3a0ed8b91fb instanceof AirBlock) {
         return true;
      } else if (local5_1_m8753d3a0ed8b91fb instanceof SnowLayerBlock) {
         return !arg4_m8753d3a0ed8b91fb.worldContainsLoadedChunk(arg0_m8753d3a0ed8b91fb, arg2_m8753d3a0ed8b91fb)
            ? true
            : arg3_m8753d3a0ed8b91fb.getValue(SnowLayerBlock.LAYERS) == 1;
      } else {
         return local5_1_m8753d3a0ed8b91fb != Blocks.LARGE_FERN && local5_1_m8753d3a0ed8b91fb != Blocks.TALL_GRASS
            ? arg3_m8753d3a0ed8b91fb.canBeReplaced()
            : true;
      }
   }

   static boolean placementBlockedByEntity(IPlayerContext arg0_mf68ea4df312012f6, BlockPos arg1_mf68ea4df312012f6) {
      return arg0_mf68ea4df312012f6.world() == null
         ? false
         : !arg0_mf68ea4df312012f6.world()
            .isUnobstructed(
               arg0_mf68ea4df312012f6.player(),
               Shapes.block().move(arg1_mf68ea4df312012f6.getX(), arg1_mf68ea4df312012f6.getY(), arg1_mf68ea4df312012f6.getZ())
            );
   }

   static boolean isBlockNormalCube(BlockState arg0_m689dfe20df3562e1) {
      Block local1_1_m689dfe20df3562e1 = arg0_m689dfe20df3562e1.getBlock();
      if (!(local1_1_m689dfe20df3562e1 instanceof BambooStalkBlock)
         && !(local1_1_m689dfe20df3562e1 instanceof MovingPistonBlock)
         && !(local1_1_m689dfe20df3562e1 instanceof ScaffoldingBlock)
         && !(local1_1_m689dfe20df3562e1 instanceof ShulkerBoxBlock)
         && !(local1_1_m689dfe20df3562e1 instanceof PointedDripstoneBlock)
         && !(local1_1_m689dfe20df3562e1 instanceof AmethystClusterBlock)) {
         try {
            return Block.isShapeFullBlock(arg0_m689dfe20df3562e1.getCollisionShape(null, null));
         } catch (Exception var3) {
            return false;
         }
      } else {
         return false;
      }
   }

   static boolean canWalkOnPosition(
      BlockStateInterface arg0_m44efacb5a2cf2ff2,
      int arg1_m44efacb5a2cf2ff2,
      int arg2_m44efacb5a2cf2ff2,
      int arg3_m44efacb5a2cf2ff2,
      BlockState arg4_m44efacb5a2cf2ff2
   ) {
      Block local5_1_m44efacb5a2cf2ff2 = arg4_m44efacb5a2cf2ff2.getBlock();
      if (!isWater(arg4_m44efacb5a2cf2ff2)) {
         return isLava(arg4_m44efacb5a2cf2ff2)
            && !isFlowing(arg1_m44efacb5a2cf2ff2, arg2_m44efacb5a2cf2ff2, arg3_m44efacb5a2cf2ff2, arg4_m44efacb5a2cf2ff2, arg0_m44efacb5a2cf2ff2)
            && Baritone.settings().assumeWalkOnLava.value;
      } else {
         BlockState local6_2_m44efacb5a2cf2ff2 = arg0_m44efacb5a2cf2ff2.get0(arg1_m44efacb5a2cf2ff2, arg2_m44efacb5a2cf2ff2 + 1, arg3_m44efacb5a2cf2ff2);
         Block local7_3_m44efacb5a2cf2ff2 = local6_2_m44efacb5a2cf2ff2.getBlock();
         if (local7_3_m44efacb5a2cf2ff2 != Blocks.LILY_PAD && !(local7_3_m44efacb5a2cf2ff2 instanceof CarpetBlock)) {
            return !isFlowing(arg1_m44efacb5a2cf2ff2, arg2_m44efacb5a2cf2ff2, arg3_m44efacb5a2cf2ff2, arg4_m44efacb5a2cf2ff2, arg0_m44efacb5a2cf2ff2)
                  && local6_2_m44efacb5a2cf2ff2.getFluidState().getType() != Fluids.FLOWING_WATER
               ? isWater(local6_2_m44efacb5a2cf2ff2) ^ Baritone.settings().assumeWalkOnWater.value
               : isWater(local6_2_m44efacb5a2cf2ff2) && !Baritone.settings().assumeWalkOnWater.value;
         } else {
            return true;
         }
      }
   }

   static boolean canWalkOn(IPlayerContext arg0_mc40fdc5639c09aae, BlockPos arg1_mc40fdc5639c09aae) {
      return canWalkOn(
         new BlockStateInterface(arg0_mc40fdc5639c09aae), arg1_mc40fdc5639c09aae.getX(), arg1_mc40fdc5639c09aae.getY(), arg1_mc40fdc5639c09aae.getZ()
      );
   }

   static boolean isBottomSlab(BlockState arg0_m94ba11096e842d1c) {
      return arg0_m94ba11096e842d1c.getBlock() instanceof SlabBlock && arg0_m94ba11096e842d1c.getValue(SlabBlock.TYPE) == SlabType.BOTTOM;
   }

   static boolean canWalkThrough(CalculationContext arg0_m2cafcb0c473c8aa7, int arg1_m2cafcb0c473c8aa7, int arg2_m2cafcb0c473c8aa7, int arg3_m2cafcb0c473c8aa7) {
      return !arg0_m2cafcb0c473c8aa7.inMineBounds(arg1_m2cafcb0c473c8aa7, arg2_m2cafcb0c473c8aa7, arg3_m2cafcb0c473c8aa7)
         ? false
         : arg0_m2cafcb0c473c8aa7.precomputedData
            .canWalkThrough(
               arg0_m2cafcb0c473c8aa7.bsi,
               arg1_m2cafcb0c473c8aa7,
               arg2_m2cafcb0c473c8aa7,
               arg3_m2cafcb0c473c8aa7,
               arg0_m2cafcb0c473c8aa7.get(arg1_m2cafcb0c473c8aa7, arg2_m2cafcb0c473c8aa7, arg3_m2cafcb0c473c8aa7)
            );
   }

   static Ternary canWalkThroughBlockState(BlockState arg0_m236db6508e786b3e) {
      Block local1_1_m236db6508e786b3e = arg0_m236db6508e786b3e.getBlock();
      if (local1_1_m236db6508e786b3e instanceof AirBlock) {
         return Ternary.YES;
      }

      if (local1_1_m236db6508e786b3e instanceof BaseFireBlock
         || local1_1_m236db6508e786b3e == Blocks.COBWEB
         || local1_1_m236db6508e786b3e == Blocks.END_PORTAL
         || local1_1_m236db6508e786b3e == Blocks.COCOA
         || local1_1_m236db6508e786b3e instanceof AbstractSkullBlock
         || local1_1_m236db6508e786b3e == Blocks.BUBBLE_COLUMN
         || local1_1_m236db6508e786b3e instanceof ShulkerBoxBlock
         || local1_1_m236db6508e786b3e instanceof SlabBlock
         || local1_1_m236db6508e786b3e instanceof TrapDoorBlock
         || local1_1_m236db6508e786b3e == Blocks.HONEY_BLOCK
         || local1_1_m236db6508e786b3e == Blocks.END_ROD
         || local1_1_m236db6508e786b3e == Blocks.SWEET_BERRY_BUSH
         || local1_1_m236db6508e786b3e == Blocks.POINTED_DRIPSTONE
         || local1_1_m236db6508e786b3e instanceof AmethystClusterBlock
         || local1_1_m236db6508e786b3e instanceof AzaleaBlock) {
         return Ternary.NO;
      }

      if (local1_1_m236db6508e786b3e == Blocks.BIG_DRIPLEAF) {
         return Ternary.NO;
      }

      if (local1_1_m236db6508e786b3e instanceof SculkSensorBlock) {
         return Ternary.NO;
      }

      if (local1_1_m236db6508e786b3e == Blocks.POWDER_SNOW) {
         return Ternary.NO;
      }

      if (Baritone.settings().blocksToAvoid.value.contains(local1_1_m236db6508e786b3e)) {
         return Ternary.NO;
      }

      if (!(local1_1_m236db6508e786b3e instanceof DoorBlock) && !(local1_1_m236db6508e786b3e instanceof FenceGateBlock)) {
         if (local1_1_m236db6508e786b3e instanceof CarpetBlock) {
            return Ternary.MAYBE;
         } else if (local1_1_m236db6508e786b3e instanceof SnowLayerBlock) {
            return Ternary.MAYBE;
         } else {
            FluidState local2_14_m236db6508e786b3e = arg0_m236db6508e786b3e.getFluidState();
            if (!local2_14_m236db6508e786b3e.isEmpty()) {
               return local2_14_m236db6508e786b3e.getType().getAmount(local2_14_m236db6508e786b3e) != 8 ? Ternary.NO : Ternary.MAYBE;
            } else if (local1_1_m236db6508e786b3e instanceof CauldronBlock) {
               return Ternary.NO;
            } else {
               return arg0_m236db6508e786b3e.isPathfindable(PathComputationType.LAND) ? Ternary.YES : Ternary.NO;
            }
         }
      } else {
         return local1_1_m236db6508e786b3e == Blocks.IRON_DOOR ? Ternary.NO : Ternary.YES;
      }
   }

   static boolean isLava(BlockState arg0_m6ce8382d20ef8b5c) {
      Fluid local1_1_m6ce8382d20ef8b5c = arg0_m6ce8382d20ef8b5c.getFluidState().getType();
      return local1_1_m6ce8382d20ef8b5c == Fluids.LAVA || local1_1_m6ce8382d20ef8b5c == Fluids.FLOWING_LAVA;
   }

   static double stepClearance(IPlayerContext arg0_mba00c7369ca859b9) {
      LocalPlayer local1_1_mba00c7369ca859b9 = arg0_mba00c7369ca859b9.player();
      if (local1_1_mba00c7369ca859b9 == null) {
         return 1.0;
      }

      Vec3 local2_3_mba00c7369ca859b9 = local1_1_mba00c7369ca859b9.getDeltaMovement();
      double local3_4_mba00c7369ca859b9 = local1_1_mba00c7369ca859b9.getAttributeValue(Attributes.MOVEMENT_SPEED) * 0.98;
      double local5_5_mba00c7369ca859b9 = Math.max(
         Math.sqrt(local2_3_mba00c7369ca859b9.x * local2_3_mba00c7369ca859b9.x + local2_3_mba00c7369ca859b9.z * local2_3_mba00c7369ca859b9.z),
         local3_4_mba00c7369ca859b9 * 0.546 / 0.454
      );
      boolean local7_6_mba00c7369ca859b9 = local1_1_mba00c7369ca859b9.isSprinting();
      double local8_9_mba00c7369ca859b9 = local5_5_mba00c7369ca859b9 + local3_4_mba00c7369ca859b9 + (local7_6_mba00c7369ca859b9 ? 0.2 : 0.0);
      double local10_12_mba00c7369ca859b9 = local8_9_mba00c7369ca859b9 * 0.546 + (local7_6_mba00c7369ca859b9 ? 0.026 : 0.02) * 0.98;
      return local8_9_mba00c7369ca859b9 + local10_12_mba00c7369ca859b9 + (local5_5_mba00c7369ca859b9 + local3_4_mba00c7369ca859b9);
   }

   static boolean canPlaceAgainst(IPlayerContext arg0_m7b331b291e0ce4fa, BlockPos arg1_m7b331b291e0ce4fa) {
      return canPlaceAgainst(new BlockStateInterface(arg0_m7b331b291e0ce4fa), arg1_m7b331b291e0ce4fa);
   }

   static boolean canWalkOn(IPlayerContext arg0_me6a34f417c3de42e, BetterBlockPos arg1_me6a34f417c3de42e) {
      return canWalkOn(new BlockStateInterface(arg0_me6a34f417c3de42e), arg1_me6a34f417c3de42e.x, arg1_me6a34f417c3de42e.y, arg1_me6a34f417c3de42e.z);
   }

   static boolean canWalkThroughPosition(
      BlockStateInterface arg0_m117e87f7ed65ffce,
      int arg1_m117e87f7ed65ffce,
      int arg2_m117e87f7ed65ffce,
      int arg3_m117e87f7ed65ffce,
      BlockState arg4_m117e87f7ed65ffce
   ) {
      Block local5_1_m117e87f7ed65ffce = arg4_m117e87f7ed65ffce.getBlock();
      if (local5_1_m117e87f7ed65ffce instanceof CarpetBlock) {
         return canWalkOn(arg0_m117e87f7ed65ffce, arg1_m117e87f7ed65ffce, arg2_m117e87f7ed65ffce - 1, arg3_m117e87f7ed65ffce);
      }

      if (local5_1_m117e87f7ed65ffce instanceof SnowLayerBlock) {
         if (!arg0_m117e87f7ed65ffce.worldContainsLoadedChunk(arg1_m117e87f7ed65ffce, arg3_m117e87f7ed65ffce)) {
            return true;
         } else {
            return arg4_m117e87f7ed65ffce.getValue(SnowLayerBlock.LAYERS) >= 3
               ? false
               : canWalkOn(arg0_m117e87f7ed65ffce, arg1_m117e87f7ed65ffce, arg2_m117e87f7ed65ffce - 1, arg3_m117e87f7ed65ffce);
         }
      } else {
         FluidState local6_6_m117e87f7ed65ffce = arg4_m117e87f7ed65ffce.getFluidState();
         if (!local6_6_m117e87f7ed65ffce.isEmpty()) {
            if (isFlowing(arg1_m117e87f7ed65ffce, arg2_m117e87f7ed65ffce, arg3_m117e87f7ed65ffce, arg4_m117e87f7ed65ffce, arg0_m117e87f7ed65ffce)) {
               return false;
            }

            if (Baritone.settings().assumeWalkOnWater.value) {
               return false;
            }

            BlockState local7_9_m117e87f7ed65ffce = arg0_m117e87f7ed65ffce.get0(arg1_m117e87f7ed65ffce, arg2_m117e87f7ed65ffce + 1, arg3_m117e87f7ed65ffce);
            return local7_9_m117e87f7ed65ffce.getFluidState().isEmpty() && !(local7_9_m117e87f7ed65ffce.getBlock() instanceof WaterlilyBlock)
               ? local6_6_m117e87f7ed65ffce.getType() instanceof WaterFluid
               : false;
         } else {
            return arg4_m117e87f7ed65ffce.isPathfindable(PathComputationType.LAND);
         }
      }
   }

   static boolean avoidWalkingInto(BlockState arg0_m97675a59949c45cf) {
      Block local1_1_m97675a59949c45cf = arg0_m97675a59949c45cf.getBlock();
      return !arg0_m97675a59949c45cf.getFluidState().isEmpty()
         || local1_1_m97675a59949c45cf == Blocks.MAGMA_BLOCK && !Baritone.settings().allowWalkOnMagmaBlocks.value
         || local1_1_m97675a59949c45cf == Blocks.CACTUS
         || local1_1_m97675a59949c45cf == Blocks.SWEET_BERRY_BUSH
         || local1_1_m97675a59949c45cf instanceof BaseFireBlock
         || local1_1_m97675a59949c45cf == Blocks.END_PORTAL
         || local1_1_m97675a59949c45cf == Blocks.COBWEB
         || local1_1_m97675a59949c45cf == Blocks.BUBBLE_COLUMN;
   }

   static BlockPos softObstacleTowards(IPlayerContext arg0_m110f7c283d82ec66, BlockPos arg1_m110f7c283d82ec66) {
      Vec3 local2_1_m110f7c283d82ec66 = arg0_m110f7c283d82ec66.player().getEyePosition();
      Vec3 local3_2_m110f7c283d82ec66 = Vec3.atCenterOf(arg1_m110f7c283d82ec66);
      BlockHitResult local4_3_m110f7c283d82ec66 = arg0_m110f7c283d82ec66.world()
         .clip(
            new ClipContext(
               local2_1_m110f7c283d82ec66, local3_2_m110f7c283d82ec66, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, arg0_m110f7c283d82ec66.player()
            )
         );
      if (local4_3_m110f7c283d82ec66.getType() != HitResult.Type.BLOCK) {
         return null;
      } else {
         BlockPos local5_5_m110f7c283d82ec66 = local4_3_m110f7c283d82ec66.getBlockPos();
         if (local5_5_m110f7c283d82ec66.equals(arg1_m110f7c283d82ec66)) {
            return null;
         } else {
            BlockState local6_7_m110f7c283d82ec66 = arg0_m110f7c283d82ec66.world().getBlockState(local5_5_m110f7c283d82ec66);
            if (!local6_7_m110f7c283d82ec66.getCollisionShape(arg0_m110f7c283d82ec66.world(), local5_5_m110f7c283d82ec66).isEmpty()) {
               return null;
            } else {
               return local6_7_m110f7c283d82ec66.getFluidState().isEmpty() ? local5_5_m110f7c283d82ec66 : null;
            }
         }
      }
   }

   static boolean swimInColumn(IPlayerContext arg0_m3a4982de8b12aad8, BlockPos arg1_m3a4982de8b12aad8, BlockPos arg2_m3a4982de8b12aad8) {
      return arg1_m3a4982de8b12aad8.getX() == arg2_m3a4982de8b12aad8.getX()
         && arg1_m3a4982de8b12aad8.getZ() == arg2_m3a4982de8b12aad8.getZ()
         && swimOffLayer(arg0_m3a4982de8b12aad8, arg1_m3a4982de8b12aad8, arg2_m3a4982de8b12aad8);
   }

   static MovementHelper.PlaceResult attemptToPlaceABlock(
      MovementState arg0_mfa38461d937cb3f0,
      IBaritone arg1_mfa38461d937cb3f0,
      BlockPos arg2_mfa38461d937cb3f0,
      boolean arg3_mfa38461d937cb3f0,
      boolean arg4_mfa38461d937cb3f0
   ) {
      IPlayerContext local5_1_mfa38461d937cb3f0 = arg1_mfa38461d937cb3f0.getPlayerContext();
      if (placementBlockedBySelf(local5_1_mfa38461d937cb3f0, arg2_mfa38461d937cb3f0)) {
         return MovementHelper.PlaceResult.NO_OPTION;
      }

      if (placementBlockedByEntity(local5_1_mfa38461d937cb3f0, arg2_mfa38461d937cb3f0)) {
         ((Baritone)arg1_mfa38461d937cb3f0).getBlockedPlacements().block(arg2_mfa38461d937cb3f0);
         return MovementHelper.PlaceResult.NO_OPTION;
      }

      Optional<Rotation> local6_4_mfa38461d937cb3f0 = RotationUtils.reachable(local5_1_mfa38461d937cb3f0, arg2_mfa38461d937cb3f0, arg4_mfa38461d937cb3f0);
      boolean local7_5_mfa38461d937cb3f0 = false;
      if (local6_4_mfa38461d937cb3f0.isPresent()) {
         arg0_mfa38461d937cb3f0.setTarget(new MovementState.MovementTarget(local6_4_mfa38461d937cb3f0.get(), true));
         local7_5_mfa38461d937cb3f0 = true;
      }

      int local8_7_mfa38461d937cb3f0 = 0;

      while (true) {
         label91: {
            if (local8_7_mfa38461d937cb3f0 < 5) {
               BlockPos local9_8_mfa38461d937cb3f0 = arg2_mfa38461d937cb3f0.relative(
                  Movement.HORIZONTALS_BUT_ALSO_DOWN_____SO_EVERY_DIRECTION_EXCEPT_UP[local8_7_mfa38461d937cb3f0]
               );
               if (!canPlaceAgainst(local5_1_mfa38461d937cb3f0, local9_8_mfa38461d937cb3f0)) {
                  break label91;
               }

               if (!((Baritone)arg1_mfa38461d937cb3f0)
                  .getInventoryBehavior()
                  .selectThrowawayForLocation(false, arg2_mfa38461d937cb3f0.getX(), arg2_mfa38461d937cb3f0.getY(), arg2_mfa38461d937cb3f0.getZ())) {
                  Helper.HELPER.logDebug("bb pls get me some blocks. dirt, netherrack, cobble");
                  arg0_mfa38461d937cb3f0.setStatus(MovementStatus.UNREACHABLE);
                  return MovementHelper.PlaceResult.NO_OPTION;
               }

               double local10_10_mfa38461d937cb3f0 = (arg2_mfa38461d937cb3f0.getX() + local9_8_mfa38461d937cb3f0.getX() + 1.0) * 0.5;
               double local12_11_mfa38461d937cb3f0 = (arg2_mfa38461d937cb3f0.getY() + local9_8_mfa38461d937cb3f0.getY() + 0.5) * 0.5;
               double local14_12_mfa38461d937cb3f0 = (arg2_mfa38461d937cb3f0.getZ() + local9_8_mfa38461d937cb3f0.getZ() + 1.0) * 0.5;
               Rotation local16_15_mfa38461d937cb3f0 = RotationUtils.calcRotationFromVec3d(
                  arg4_mfa38461d937cb3f0
                     ? RayTraceUtils.inferSneakingEyePosition(local5_1_mfa38461d937cb3f0.player())
                     : local5_1_mfa38461d937cb3f0.playerHead(),
                  new Vec3(local10_10_mfa38461d937cb3f0, local12_11_mfa38461d937cb3f0, local14_12_mfa38461d937cb3f0),
                  local5_1_mfa38461d937cb3f0.playerRotations()
               );
               Rotation local17_16_mfa38461d937cb3f0 = arg1_mfa38461d937cb3f0.getLookBehavior().getAimProcessor().peekRotation(local16_15_mfa38461d937cb3f0);
               HitResult local18_17_mfa38461d937cb3f0 = RayTraceUtils.rayTraceTowards(
                  local5_1_mfa38461d937cb3f0.player(),
                  local17_16_mfa38461d937cb3f0,
                  local5_1_mfa38461d937cb3f0.playerController().getBlockReachDistance(),
                  arg4_mfa38461d937cb3f0
               );
               if (local18_17_mfa38461d937cb3f0 == null
                  || local18_17_mfa38461d937cb3f0.getType() != HitResult.Type.BLOCK
                  || !((BlockHitResult)local18_17_mfa38461d937cb3f0).getBlockPos().equals(local9_8_mfa38461d937cb3f0)
                  || !((BlockHitResult)local18_17_mfa38461d937cb3f0)
                     .getBlockPos()
                     .relative(((BlockHitResult)local18_17_mfa38461d937cb3f0).getDirection())
                     .equals(arg2_mfa38461d937cb3f0)) {
                  break label91;
               }

               arg0_mfa38461d937cb3f0.setTarget(new MovementState.MovementTarget(local16_15_mfa38461d937cb3f0, true));
               local7_5_mfa38461d937cb3f0 = true;
               if (arg3_mfa38461d937cb3f0) {
                  break label91;
               }
            }

            if (local5_1_mfa38461d937cb3f0.getSelectedBlock().isPresent()) {
               BlockPos local8_20_mfa38461d937cb3f0 = local5_1_mfa38461d937cb3f0.getSelectedBlock().get();
               Direction local9_21_mfa38461d937cb3f0 = ((BlockHitResult)local5_1_mfa38461d937cb3f0.objectMouseOver()).getDirection();
               if (local8_20_mfa38461d937cb3f0.equals(arg2_mfa38461d937cb3f0)
                  || canPlaceAgainst(local5_1_mfa38461d937cb3f0, local8_20_mfa38461d937cb3f0)
                     && local8_20_mfa38461d937cb3f0.relative(local9_21_mfa38461d937cb3f0).equals(arg2_mfa38461d937cb3f0)) {
                  if (arg4_mfa38461d937cb3f0) {
                     arg0_mfa38461d937cb3f0.setInput(Input.SNEAK, true);
                  }

                  ((Baritone)arg1_mfa38461d937cb3f0)
                     .getInventoryBehavior()
                     .selectThrowawayForLocation(true, arg2_mfa38461d937cb3f0.getX(), arg2_mfa38461d937cb3f0.getY(), arg2_mfa38461d937cb3f0.getZ());
                  return MovementHelper.PlaceResult.READY_TO_PLACE;
               }
            }

            if (local7_5_mfa38461d937cb3f0) {
               if (arg4_mfa38461d937cb3f0) {
                  arg0_mfa38461d937cb3f0.setInput(Input.SNEAK, true);
               }

               ((Baritone)arg1_mfa38461d937cb3f0)
                  .getInventoryBehavior()
                  .selectThrowawayForLocation(true, arg2_mfa38461d937cb3f0.getX(), arg2_mfa38461d937cb3f0.getY(), arg2_mfa38461d937cb3f0.getZ());
               return MovementHelper.PlaceResult.ATTEMPTING;
            }

            return MovementHelper.PlaceResult.NO_OPTION;
         }

         local8_7_mfa38461d937cb3f0++;
      }
   }

   static boolean canWalkThrough(
      CalculationContext arg0_mf902d1b8589678fe,
      int arg1_mf902d1b8589678fe,
      int arg2_mf902d1b8589678fe,
      int arg3_mf902d1b8589678fe,
      BlockState arg4_mf902d1b8589678fe
   ) {
      return !arg0_mf902d1b8589678fe.inMineBounds(arg1_mf902d1b8589678fe, arg2_mf902d1b8589678fe, arg3_mf902d1b8589678fe)
         ? false
         : arg0_mf902d1b8589678fe.precomputedData
            .canWalkThrough(arg0_mf902d1b8589678fe.bsi, arg1_mf902d1b8589678fe, arg2_mf902d1b8589678fe, arg3_mf902d1b8589678fe, arg4_mf902d1b8589678fe);
   }

   static boolean isFlowing(
      int arg0_mf20063dee811871d,
      int arg1_mf20063dee811871d,
      int arg2_mf20063dee811871d,
      BlockState arg3_mf20063dee811871d,
      BlockStateInterface arg4_mf20063dee811871d
   ) {
      FluidState local5_1_mf20063dee811871d = arg3_mf20063dee811871d.getFluidState();
      if (!(local5_1_mf20063dee811871d.getType() instanceof FlowingFluid)) {
         return false;
      } else {
         return local5_1_mf20063dee811871d.getType().getAmount(local5_1_mf20063dee811871d) != 8
            ? true
            : possiblyFlowing(arg4_mf20063dee811871d.get0(arg0_mf20063dee811871d + 1, arg1_mf20063dee811871d, arg2_mf20063dee811871d))
               || possiblyFlowing(arg4_mf20063dee811871d.get0(arg0_mf20063dee811871d - 1, arg1_mf20063dee811871d, arg2_mf20063dee811871d))
               || possiblyFlowing(arg4_mf20063dee811871d.get0(arg0_mf20063dee811871d, arg1_mf20063dee811871d, arg2_mf20063dee811871d + 1))
               || possiblyFlowing(arg4_mf20063dee811871d.get0(arg0_mf20063dee811871d, arg1_mf20063dee811871d, arg2_mf20063dee811871d - 1));
      }
   }

   static void moveTowardsPoint(
      IPlayerContext arg0_m27f2ec352cbfeadd, MovementState arg1_m27f2ec352cbfeadd, Vec3 arg2_m27f2ec352cbfeadd, boolean arg3_m27f2ec352cbfeadd
   ) {
      WalkHumanizer local4_1_m27f2ec352cbfeadd = WalkHumanizer.of(arg0_m27f2ec352cbfeadd);
      float local5_4_m27f2ec352cbfeadd = local4_1_m27f2ec352cbfeadd != null
         ? local4_1_m27f2ec352cbfeadd.pitchTarget(arg0_m27f2ec352cbfeadd.playerRotations().getPitch())
         : arg0_m27f2ec352cbfeadd.playerRotations().getPitch();
      if (local4_1_m27f2ec352cbfeadd != null && arg0_m27f2ec352cbfeadd.player().isSwimming()) {
         double local6_5_m27f2ec352cbfeadd = local4_1_m27f2ec352cbfeadd.waterDepth();
         local5_4_m27f2ec352cbfeadd = MoveGeom.swimPitch(
            local6_5_m27f2ec352cbfeadd,
            arg0_m27f2ec352cbfeadd.player().getDeltaMovement().y,
            MoveGeom.swimTarget(local4_1_m27f2ec352cbfeadd.swimToSurface(), local4_1_m27f2ec352cbfeadd.swimColumn())
         );
      }

      float local6_9_m27f2ec352cbfeadd = local4_1_m27f2ec352cbfeadd != null ? local4_1_m27f2ec352cbfeadd.steerDeg() : 25.0F;
      if (local4_1_m27f2ec352cbfeadd != null
         && arg0_m27f2ec352cbfeadd.player().isInWater()
         && arg2_m27f2ec352cbfeadd.y > arg0_m27f2ec352cbfeadd.player().position().y - 0.5) {
         BlockPos local7_10_m27f2ec352cbfeadd = BlockPos.containing(arg2_m27f2ec352cbfeadd.x, arg2_m27f2ec352cbfeadd.y + 0.01, arg2_m27f2ec352cbfeadd.z);
         if (arg0_m27f2ec352cbfeadd.world().getFluidState(local7_10_m27f2ec352cbfeadd).isEmpty()
            && arg0_m27f2ec352cbfeadd.world().getFluidState(local7_10_m27f2ec352cbfeadd.below()).isEmpty()) {
            Vec3 local8_11_m27f2ec352cbfeadd = new Vec3(
               local7_10_m27f2ec352cbfeadd.getX() + 0.5, arg2_m27f2ec352cbfeadd.y, local7_10_m27f2ec352cbfeadd.getZ() + 0.5
            );
            Rotation local9_12_m27f2ec352cbfeadd = RotationUtils.calcRotationFromVec3d(
                  arg0_m27f2ec352cbfeadd.playerHead(), local8_11_m27f2ec352cbfeadd, arg0_m27f2ec352cbfeadd.playerRotations()
               )
               .withPitch(local5_4_m27f2ec352cbfeadd);
            arg1_m27f2ec352cbfeadd.setTarget(new MovementState.MovementTarget(local9_12_m27f2ec352cbfeadd, false));
            int local10_13_m27f2ec352cbfeadd = MoveGeom.waterExitKeys(
               arg0_m27f2ec352cbfeadd.player().position().x,
               arg0_m27f2ec352cbfeadd.player().position().z,
               arg0_m27f2ec352cbfeadd.playerRotations().getYaw(),
               local7_10_m27f2ec352cbfeadd.getX(),
               local7_10_m27f2ec352cbfeadd.getZ()
            );
            arg1_m27f2ec352cbfeadd.setInput(Input.MOVE_FORWARD, (local10_13_m27f2ec352cbfeadd & 1) != 0);
            arg1_m27f2ec352cbfeadd.setInput(Input.MOVE_LEFT, (local10_13_m27f2ec352cbfeadd & 2) != 0);
            arg1_m27f2ec352cbfeadd.setInput(Input.MOVE_RIGHT, (local10_13_m27f2ec352cbfeadd & 4) != 0);
            arg1_m27f2ec352cbfeadd.setInput(Input.JUMP, true);
            return;
         }
      }

      double local7_21_m27f2ec352cbfeadd = arg2_m27f2ec352cbfeadd.x - arg0_m27f2ec352cbfeadd.player().position().x;
      double local9_22_m27f2ec352cbfeadd = arg2_m27f2ec352cbfeadd.z - arg0_m27f2ec352cbfeadd.player().position().z;
      boolean local11_26_m27f2ec352cbfeadd = arg0_m27f2ec352cbfeadd.player().onGround() || arg0_m27f2ec352cbfeadd.player().isInWater();
      double local12_27_m27f2ec352cbfeadd = local7_21_m27f2ec352cbfeadd * local7_21_m27f2ec352cbfeadd
         + local9_22_m27f2ec352cbfeadd * local9_22_m27f2ec352cbfeadd;
      if (local4_1_m27f2ec352cbfeadd != null && !local11_26_m27f2ec352cbfeadd && local12_27_m27f2ec352cbfeadd < 1.44) {
         arg1_m27f2ec352cbfeadd.setTarget(
            new MovementState.MovementTarget(new Rotation(arg0_m27f2ec352cbfeadd.playerRotations().getYaw(), local5_4_m27f2ec352cbfeadd), false)
         );
         float local14_28_m27f2ec352cbfeadd = (float)Math.toDegrees(Math.atan2(-local7_21_m27f2ec352cbfeadd, local9_22_m27f2ec352cbfeadd));
         int local15_29_m27f2ec352cbfeadd = MoveGeom.airHoldKeys(
            Mth.wrapDegrees(local14_28_m27f2ec352cbfeadd - arg0_m27f2ec352cbfeadd.playerRotations().getYaw())
         );
         if ((local15_29_m27f2ec352cbfeadd & 1) != 0) {
            arg1_m27f2ec352cbfeadd.setInput(Input.MOVE_FORWARD, true);
         }

         if ((local15_29_m27f2ec352cbfeadd & 2) != 0) {
            arg1_m27f2ec352cbfeadd.setInput(Input.MOVE_LEFT, true);
         }

         if ((local15_29_m27f2ec352cbfeadd & 4) != 0) {
            arg1_m27f2ec352cbfeadd.setInput(Input.MOVE_RIGHT, true);
         }
      } else {
         boolean local14_36_m27f2ec352cbfeadd = LAND_CELL
            && arg3_m27f2ec352cbfeadd
            && arg0_m27f2ec352cbfeadd.player().onGround()
            && !arg0_m27f2ec352cbfeadd.player().isInWater();
         if (local4_1_m27f2ec352cbfeadd == null
            || !local11_26_m27f2ec352cbfeadd
            || !(local12_27_m27f2ec352cbfeadd < 0.2025)
            || !arg0_m27f2ec352cbfeadd.player().isSwimming()
               && (!Baritone.settings().wadeToCell.value || !arg0_m27f2ec352cbfeadd.player().isInWater())
               && !local14_36_m27f2ec352cbfeadd
            || arg0_m27f2ec352cbfeadd.playerFeet().getX() == Mth.floor(arg2_m27f2ec352cbfeadd.x)
               && arg0_m27f2ec352cbfeadd.playerFeet().getZ() == Mth.floor(arg2_m27f2ec352cbfeadd.z)) {
            if (local4_1_m27f2ec352cbfeadd != null && local11_26_m27f2ec352cbfeadd && local12_27_m27f2ec352cbfeadd < 0.2025) {
               arg1_m27f2ec352cbfeadd.setTarget(
                  new MovementState.MovementTarget(new Rotation(arg0_m27f2ec352cbfeadd.playerRotations().getYaw(), local5_4_m27f2ec352cbfeadd), false)
               );
               boolean local15_45_m27f2ec352cbfeadd = arg0_m27f2ec352cbfeadd.player().isInWater() && local4_1_m27f2ec352cbfeadd.deepWater();
               if (arg0_m27f2ec352cbfeadd.player().onGround() && !arg0_m27f2ec352cbfeadd.player().isInWater()
                  || arg0_m27f2ec352cbfeadd.player().isSwimming()
                  || local15_45_m27f2ec352cbfeadd) {
                  arg1_m27f2ec352cbfeadd.setInput(Input.MOVE_FORWARD, true);
               }
            } else {
               Rotation local15_50_m27f2ec352cbfeadd = RotationUtils.calcRotationFromVec3d(
                     arg0_m27f2ec352cbfeadd.playerHead(), arg2_m27f2ec352cbfeadd, arg0_m27f2ec352cbfeadd.playerRotations()
                  )
                  .withPitch(local5_4_m27f2ec352cbfeadd);
               arg1_m27f2ec352cbfeadd.setTarget(new MovementState.MovementTarget(local15_50_m27f2ec352cbfeadd, false));
               float local16_51_m27f2ec352cbfeadd = Mth.wrapDegrees(local15_50_m27f2ec352cbfeadd.getYaw() - arg0_m27f2ec352cbfeadd.playerRotations().getYaw());
               if (local4_1_m27f2ec352cbfeadd != null && arg0_m27f2ec352cbfeadd.player().isSwimming() && local4_1_m27f2ec352cbfeadd.swimGazeFree()) {
                  arg1_m27f2ec352cbfeadd.gaze(HumanGaze.Mode.SWIM);
               }

               if (local4_1_m27f2ec352cbfeadd != null) {
                  local4_1_m27f2ec352cbfeadd.steerInputs(arg1_m27f2ec352cbfeadd, local16_51_m27f2ec352cbfeadd, local11_26_m27f2ec352cbfeadd);
               } else if (Math.abs(local16_51_m27f2ec352cbfeadd) > local6_9_m27f2ec352cbfeadd) {
                  moveTowardsWithoutRotation(arg0_m27f2ec352cbfeadd, arg1_m27f2ec352cbfeadd, local15_50_m27f2ec352cbfeadd.getYaw());
               } else {
                  arg1_m27f2ec352cbfeadd.setInput(Input.MOVE_FORWARD, true);
               }
            }
         } else {
            Vec3 local15_40_m27f2ec352cbfeadd = new Vec3(
               Mth.floor(arg2_m27f2ec352cbfeadd.x) + 0.5, arg2_m27f2ec352cbfeadd.y, Mth.floor(arg2_m27f2ec352cbfeadd.z) + 0.5
            );
            Rotation local16_41_m27f2ec352cbfeadd = RotationUtils.calcRotationFromVec3d(
                  arg0_m27f2ec352cbfeadd.playerHead(), local15_40_m27f2ec352cbfeadd, arg0_m27f2ec352cbfeadd.playerRotations()
               )
               .withPitch(local5_4_m27f2ec352cbfeadd);
            arg1_m27f2ec352cbfeadd.setTarget(new MovementState.MovementTarget(local16_41_m27f2ec352cbfeadd, false));
            local4_1_m27f2ec352cbfeadd.steerInputs(
               arg1_m27f2ec352cbfeadd, Mth.wrapDegrees(local16_41_m27f2ec352cbfeadd.getYaw() - arg0_m27f2ec352cbfeadd.playerRotations().getYaw()), true
            );
         }
      }
   }

   static BetterBlockPos landingCell(IPlayerContext arg0_m3368cb21fce5de49, BetterBlockPos arg1_m3368cb21fce5de49) {
      BetterBlockPos local2_1_m3368cb21fce5de49 = arg1_m3368cb21fce5de49.below();
      return !canWalkOn(arg0_m3368cb21fce5de49, local2_1_m3368cb21fce5de49)
            && canWalkThrough(arg0_m3368cb21fce5de49, local2_1_m3368cb21fce5de49)
            && !isLiquid(arg0_m3368cb21fce5de49, local2_1_m3368cb21fce5de49)
            && canWalkOn(arg0_m3368cb21fce5de49, local2_1_m3368cb21fce5de49.below())
         ? local2_1_m3368cb21fce5de49
         : null;
   }

   static boolean fullyPassable(CalculationContext arg0_mefb79a5bbb5fa3a4, int arg1_mefb79a5bbb5fa3a4, int arg2_mefb79a5bbb5fa3a4, int arg3_mefb79a5bbb5fa3a4) {
      return fullyPassable(
         arg0_mefb79a5bbb5fa3a4,
         arg1_mefb79a5bbb5fa3a4,
         arg2_mefb79a5bbb5fa3a4,
         arg3_mefb79a5bbb5fa3a4,
         arg0_mefb79a5bbb5fa3a4.get(arg1_mefb79a5bbb5fa3a4, arg2_mefb79a5bbb5fa3a4, arg3_mefb79a5bbb5fa3a4)
      );
   }

   static Vec3 humanStepPoint(IPlayerContext arg0_mffa9107245ed0529, BlockPos arg1_mffa9107245ed0529) {
      WalkHumanizer local2_1_mffa9107245ed0529 = WalkHumanizer.of(arg0_mffa9107245ed0529);
      if (local2_1_mffa9107245ed0529 != null) {
         return local2_1_mffa9107245ed0529.stepPoint(arg1_mffa9107245ed0529);
      }

      double local3_3_mffa9107245ed0529 = Baritone.settings().humanWalkOffset.value;
      Vec3 local5_4_mffa9107245ed0529 = VecUtils.getBlockPosCenter(arg1_mffa9107245ed0529);
      if (local3_3_mffa9107245ed0529 <= 0.0) {
         return local5_4_mffa9107245ed0529;
      }

      double local6_6_mffa9107245ed0529 = HumanMotion.blockOffset(arg1_mffa9107245ed0529, 1) * local3_3_mffa9107245ed0529;
      double local8_7_mffa9107245ed0529 = HumanMotion.blockOffset(arg1_mffa9107245ed0529, 2) * local3_3_mffa9107245ed0529;
      if (Baritone.settings().stepPointWall.value) {
         double[] local10_8_mffa9107245ed0529 = MoveGeom.stepOffset(
            voxels(arg0_mffa9107245ed0529),
            arg1_mffa9107245ed0529.getX(),
            arg1_mffa9107245ed0529.getY(),
            arg1_mffa9107245ed0529.getZ(),
            local6_6_mffa9107245ed0529,
            local8_7_mffa9107245ed0529
         );
         local6_6_mffa9107245ed0529 = local10_8_mffa9107245ed0529[0];
         local8_7_mffa9107245ed0529 = local10_8_mffa9107245ed0529[1];
      }

      return local5_4_mffa9107245ed0529.add(local6_6_mffa9107245ed0529, 0.0, local8_7_mffa9107245ed0529);
   }

   static void keepCourse(IPlayerContext arg0_m6ecdd69cb87777f0, MovementState arg1_m6ecdd69cb87777f0, float arg2_m6ecdd69cb87777f0) {
      Optional<Rotation> local3_1_m6ecdd69cb87777f0 = arg1_m6ecdd69cb87777f0.getTarget().getRotation();
      if (!local3_1_m6ecdd69cb87777f0.isEmpty()) {
         float local4_3_m6ecdd69cb87777f0 = Math.abs(
            Mth.wrapDegrees(local3_1_m6ecdd69cb87777f0.get().getYaw() - arg0_m6ecdd69cb87777f0.playerRotations().getYaw())
         );
         if (local4_3_m6ecdd69cb87777f0 > arg2_m6ecdd69cb87777f0) {
            arg1_m6ecdd69cb87777f0.needPreciseGaze();
            arg1_m6ecdd69cb87777f0.setInput(Input.MOVE_FORWARD, false);
            arg1_m6ecdd69cb87777f0.setInput(Input.MOVE_LEFT, false);
            arg1_m6ecdd69cb87777f0.setInput(Input.MOVE_RIGHT, false);
            arg1_m6ecdd69cb87777f0.setInput(Input.SPRINT, false);
         }
      }
   }

   static boolean placementBlockedBySelf(IPlayerContext arg0_mfeb19afdfe5ea88c, BlockPos arg1_mfeb19afdfe5ea88c) {
      return arg0_mfeb19afdfe5ea88c.player() != null && new AABB(arg1_mfeb19afdfe5ea88c).intersects(arg0_mfeb19afdfe5ea88c.player().getBoundingBox());
   }

   static boolean canWalkOn(BlockStateInterface arg0_m4d8c5c89ef3f6902, int arg1_m4d8c5c89ef3f6902, int arg2_m4d8c5c89ef3f6902, int arg3_m4d8c5c89ef3f6902) {
      return canWalkOn(
         arg0_m4d8c5c89ef3f6902,
         arg1_m4d8c5c89ef3f6902,
         arg2_m4d8c5c89ef3f6902,
         arg3_m4d8c5c89ef3f6902,
         arg0_m4d8c5c89ef3f6902.get0(arg1_m4d8c5c89ef3f6902, arg2_m4d8c5c89ef3f6902, arg3_m4d8c5c89ef3f6902)
      );
   }

   static boolean canUseFrostWalker(CalculationContext arg0_m25b8906eb94085b5, BlockState arg1_m25b8906eb94085b5) {
      return arg0_m25b8906eb94085b5.frostWalker != 0
         && arg1_m25b8906eb94085b5 == FrostedIceBlock.meltsInto()
         && arg1_m25b8906eb94085b5.getValue(LiquidBlock.LEVEL) == 0;
   }

   static boolean leavingSupport(IPlayerContext arg0_mc84e10b326e65249) {
      LocalPlayer local1_1_mc84e10b326e65249 = arg0_mc84e10b326e65249.player();
      if (local1_1_mc84e10b326e65249 != null && local1_1_mc84e10b326e65249.onGround()) {
         Vec3 local2_4_mc84e10b326e65249 = local1_1_mc84e10b326e65249.getDeltaMovement();
         double local3_5_mc84e10b326e65249 = local1_1_mc84e10b326e65249.getX() + local2_4_mc84e10b326e65249.x * 1.6;
         double local5_6_mc84e10b326e65249 = local1_1_mc84e10b326e65249.getZ() + local2_4_mc84e10b326e65249.z * 1.6;
         AABB local7_7_mc84e10b326e65249 = new AABB(
            local3_5_mc84e10b326e65249 - 0.3,
            local1_1_mc84e10b326e65249.getY() - 0.25,
            local5_6_mc84e10b326e65249 - 0.3,
            local3_5_mc84e10b326e65249 + 0.3,
            local1_1_mc84e10b326e65249.getY() - 0.001,
            local5_6_mc84e10b326e65249 + 0.3
         );
         return arg0_mc84e10b326e65249.world().noBlockCollision(local1_1_mc84e10b326e65249, local7_7_mc84e10b326e65249);
      } else {
         return false;
      }
   }

   static boolean fullyPassablePosition(
      BlockStateInterface arg0_mbdfaabc09c73e1d2,
      int arg1_mbdfaabc09c73e1d2,
      int arg2_mbdfaabc09c73e1d2,
      int arg3_mbdfaabc09c73e1d2,
      BlockState arg4_mbdfaabc09c73e1d2
   ) {
      return arg4_mbdfaabc09c73e1d2.isPathfindable(PathComputationType.LAND);
   }

   static boolean fullyPassable(
      CalculationContext arg0_m1cd449b0b811b453,
      int arg1_m1cd449b0b811b453,
      int arg2_m1cd449b0b811b453,
      int arg3_m1cd449b0b811b453,
      BlockState arg4_m1cd449b0b811b453
   ) {
      return arg0_m1cd449b0b811b453.precomputedData
         .fullyPassable(arg0_m1cd449b0b811b453.bsi, arg1_m1cd449b0b811b453, arg2_m1cd449b0b811b453, arg3_m1cd449b0b811b453, arg4_m1cd449b0b811b453);
   }

   static Voxels voxels(IPlayerContext arg0_m692f766d5647f007) {
      return new WorldVoxels(arg0_m692f766d5647f007.world(), arg0_m692f766d5647f007.player());
   }

   static double getMiningDurationTicks(
      CalculationContext arg0_m4e8f27139c6fc902,
      int arg1_m4e8f27139c6fc902,
      int arg2_m4e8f27139c6fc902,
      int arg3_m4e8f27139c6fc902,
      boolean arg4_m4e8f27139c6fc902
   ) {
      return getMiningDurationTicks(
         arg0_m4e8f27139c6fc902,
         arg1_m4e8f27139c6fc902,
         arg2_m4e8f27139c6fc902,
         arg3_m4e8f27139c6fc902,
         arg0_m4e8f27139c6fc902.get(arg1_m4e8f27139c6fc902, arg2_m4e8f27139c6fc902, arg3_m4e8f27139c6fc902),
         arg4_m4e8f27139c6fc902
      );
   }

   static boolean isHorizontalBlockPassable(
      BlockPos arg0_mded9ffc5c0ef73eb, BlockState arg1_mded9ffc5c0ef73eb, BlockPos arg2_mded9ffc5c0ef73eb, BooleanProperty arg3_mded9ffc5c0ef73eb
   ) {
      if (arg2_mded9ffc5c0ef73eb.equals(arg0_mded9ffc5c0ef73eb)) {
         return false;
      }

      Direction.Axis local4_2_mded9ffc5c0ef73eb = arg1_mded9ffc5c0ef73eb.getValue(HorizontalDirectionalBlock.FACING).getAxis();
      boolean local5_3_mded9ffc5c0ef73eb = arg1_mded9ffc5c0ef73eb.getValue(arg3_mded9ffc5c0ef73eb);
      Direction.Axis local6_8_mded9ffc5c0ef73eb;
      if (!arg2_mded9ffc5c0ef73eb.north().equals(arg0_mded9ffc5c0ef73eb) && !arg2_mded9ffc5c0ef73eb.south().equals(arg0_mded9ffc5c0ef73eb)) {
         if (!arg2_mded9ffc5c0ef73eb.east().equals(arg0_mded9ffc5c0ef73eb) && !arg2_mded9ffc5c0ef73eb.west().equals(arg0_mded9ffc5c0ef73eb)) {
            return true;
         }

         local6_8_mded9ffc5c0ef73eb = Direction.Axis.X;
      } else {
         local6_8_mded9ffc5c0ef73eb = Direction.Axis.Z;
      }

      return local4_2_mded9ffc5c0ef73eb == local6_8_mded9ffc5c0ef73eb == local5_3_mded9ffc5c0ef73eb;
   }

   static boolean canUseFrostWalker(IPlayerContext arg0_mb1d1467bf90e155e, BlockPos arg1_mb1d1467bf90e155e) {
      boolean local2_1_mb1d1467bf90e155e = false;

      label32:
      for (EquipmentSlot local6_3_mb1d1467bf90e155e : EquipmentSlot.values()) {
         ItemEnchantments local7_4_mb1d1467bf90e155e = arg0_mb1d1467bf90e155e.player().getItemBySlot(local6_3_mb1d1467bf90e155e).getEnchantments();

         for (Holder<Enchantment> local9_6_mb1d1467bf90e155e : local7_4_mb1d1467bf90e155e.keySet()) {
            if (local9_6_mb1d1467bf90e155e.is(Enchantments.FROST_WALKER)) {
               local2_1_mb1d1467bf90e155e = true;
               break label32;
            }
         }
      }

      BlockState local3_10_mb1d1467bf90e155e = BlockStateInterface.get(arg0_mb1d1467bf90e155e, arg1_mb1d1467bf90e155e);
      return local2_1_mb1d1467bf90e155e
         && local3_10_mb1d1467bf90e155e == FrostedIceBlock.meltsInto()
         && local3_10_mb1d1467bf90e155e.getValue(LiquidBlock.LEVEL) == 0;
   }

   static Ternary fullyPassableBlockState(BlockState arg0_m0eca752b668ac9f7) {
      Block local1_1_m0eca752b668ac9f7 = arg0_m0eca752b668ac9f7.getBlock();
      if (local1_1_m0eca752b668ac9f7 instanceof AirBlock) {
         return Ternary.YES;
      } else if (local1_1_m0eca752b668ac9f7 instanceof BaseFireBlock
         || local1_1_m0eca752b668ac9f7 == Blocks.TRIPWIRE
         || local1_1_m0eca752b668ac9f7 == Blocks.COBWEB
         || local1_1_m0eca752b668ac9f7 == Blocks.VINE
         || local1_1_m0eca752b668ac9f7 == Blocks.LADDER
         || local1_1_m0eca752b668ac9f7 == Blocks.COCOA
         || local1_1_m0eca752b668ac9f7 instanceof AzaleaBlock
         || local1_1_m0eca752b668ac9f7 instanceof DoorBlock
         || local1_1_m0eca752b668ac9f7 instanceof FenceGateBlock
         || local1_1_m0eca752b668ac9f7 instanceof SnowLayerBlock
         || !arg0_m0eca752b668ac9f7.getFluidState().isEmpty()
         || local1_1_m0eca752b668ac9f7 instanceof TrapDoorBlock
         || local1_1_m0eca752b668ac9f7 instanceof EndPortalBlock
         || local1_1_m0eca752b668ac9f7 instanceof SkullBlock
         || local1_1_m0eca752b668ac9f7 instanceof ShulkerBoxBlock) {
         return Ternary.NO;
      } else {
         return arg0_m0eca752b668ac9f7.isPathfindable(PathComputationType.LAND) ? Ternary.YES : Ternary.NO;
      }
   }

   static void moveTowardsWithSlightRotation(IPlayerContext arg0_m5a23f9fce0cf72da, MovementState arg1_m5a23f9fce0cf72da, BlockPos arg2_m5a23f9fce0cf72da) {
      float local3_1_m5a23f9fce0cf72da = RotationUtils.calcRotationFromVec3d(
            arg0_m5a23f9fce0cf72da.playerHead(), humanStepPoint(arg0_m5a23f9fce0cf72da, arg2_m5a23f9fce0cf72da), arg0_m5a23f9fce0cf72da.playerRotations()
         )
         .getYaw();
      float local4_2_m5a23f9fce0cf72da = Rotation.yawDistanceFromOffset(arg0_m5a23f9fce0cf72da.playerRotations().getYaw(), local3_1_m5a23f9fce0cf72da) % 45.0F;
      float local5_7_m5a23f9fce0cf72da = local4_2_m5a23f9fce0cf72da > 0.0F
         ? (local4_2_m5a23f9fce0cf72da > 22.5F ? local4_2_m5a23f9fce0cf72da - 45.0F : local4_2_m5a23f9fce0cf72da)
         : (local4_2_m5a23f9fce0cf72da < -22.5F ? local4_2_m5a23f9fce0cf72da + 45.0F : local4_2_m5a23f9fce0cf72da);
      arg1_m5a23f9fce0cf72da.setTarget(
         new MovementState.MovementTarget(
            new Rotation(arg0_m5a23f9fce0cf72da.playerRotations().getYaw() - local5_7_m5a23f9fce0cf72da, arg0_m5a23f9fce0cf72da.playerRotations().getPitch()),
            true
         )
      );
      moveTowardsWithoutRotation(arg0_m5a23f9fce0cf72da, arg1_m5a23f9fce0cf72da, local3_1_m5a23f9fce0cf72da);
   }

   static boolean canPlaceAgainst(BlockStateInterface arg0_m7e68491edecd3b02, BlockPos arg1_m7e68491edecd3b02) {
      return canPlaceAgainst(arg0_m7e68491edecd3b02, arg1_m7e68491edecd3b02.getX(), arg1_m7e68491edecd3b02.getY(), arg1_m7e68491edecd3b02.getZ());
   }

   static void moveTowardsWithoutRotation(IPlayerContext arg0_m4c2727cd4d75ed61, MovementState arg1_m4c2727cd4d75ed61, BlockPos arg2_m4c2727cd4d75ed61) {
      float local3_1_m4c2727cd4d75ed61 = RotationUtils.calcRotationFromVec3d(
            arg0_m4c2727cd4d75ed61.playerHead(), humanStepPoint(arg0_m4c2727cd4d75ed61, arg2_m4c2727cd4d75ed61), arg0_m4c2727cd4d75ed61.playerRotations()
         )
         .getYaw();
      moveTowardsWithoutRotation(arg0_m4c2727cd4d75ed61, arg1_m4c2727cd4d75ed61, local3_1_m4c2727cd4d75ed61);
   }

   static Ternary canWalkOnBlockState(BlockState arg0_md86087003aed371c) {
      Block local1_1_md86087003aed371c = arg0_md86087003aed371c.getBlock();
      if (isBlockNormalCube(arg0_md86087003aed371c)
         && (local1_1_md86087003aed371c != Blocks.MAGMA_BLOCK || Baritone.settings().allowWalkOnMagmaBlocks.value)
         && local1_1_md86087003aed371c != Blocks.BUBBLE_COLUMN
         && local1_1_md86087003aed371c != Blocks.HONEY_BLOCK) {
         return Ternary.YES;
      }

      if (local1_1_md86087003aed371c instanceof AzaleaBlock) {
         return Ternary.YES;
      }

      if (local1_1_md86087003aed371c != Blocks.LADDER && (local1_1_md86087003aed371c != Blocks.VINE || !Baritone.settings().allowVines.value)) {
         if (local1_1_md86087003aed371c == Blocks.FARMLAND || local1_1_md86087003aed371c == Blocks.DIRT_PATH || local1_1_md86087003aed371c == Blocks.SOUL_SAND) {
            return Ternary.YES;
         } else if (local1_1_md86087003aed371c == Blocks.ENDER_CHEST
            || local1_1_md86087003aed371c == Blocks.CHEST
            || local1_1_md86087003aed371c == Blocks.TRAPPED_CHEST) {
            return Baritone.settings().allowWalkOnChests.value ? Ternary.YES : Ternary.NO;
         } else if (local1_1_md86087003aed371c == Blocks.GLASS || local1_1_md86087003aed371c instanceof StainedGlassBlock) {
            return Ternary.YES;
         } else if (local1_1_md86087003aed371c instanceof StairBlock) {
            return Ternary.YES;
         } else if (isWater(arg0_md86087003aed371c)) {
            return Ternary.MAYBE;
         } else if (isLava(arg0_md86087003aed371c) && Baritone.settings().assumeWalkOnLava.value) {
            return Ternary.MAYBE;
         } else if (local1_1_md86087003aed371c instanceof SculkSensorBlock) {
            return Ternary.YES;
         } else if (!(local1_1_md86087003aed371c instanceof SlabBlock)) {
            return Ternary.NO;
         } else if (Baritone.settings().allowWalkOnBottomSlab.value) {
            return Ternary.YES;
         } else {
            return arg0_md86087003aed371c.getValue(SlabBlock.TYPE) != SlabType.BOTTOM ? Ternary.YES : Ternary.NO;
         }
      } else {
         return Ternary.YES;
      }
   }

   static double stepFaceAlong(
      IPlayerContext arg0_ma5726e3ccddeaa18,
      double arg1_ma5726e3ccddeaa18,
      double arg2_ma5726e3ccddeaa18,
      double arg3_ma5726e3ccddeaa18,
      double arg4_ma5726e3ccddeaa18
   ) {
      LocalPlayer local9_1_ma5726e3ccddeaa18 = arg0_ma5726e3ccddeaa18.player();
      return local9_1_ma5726e3ccddeaa18 != null && local9_1_ma5726e3ccddeaa18.onGround()
         ? MoveGeom.stepFaceAlong(
            voxels(arg0_ma5726e3ccddeaa18),
            local9_1_ma5726e3ccddeaa18.getX(),
            local9_1_ma5726e3ccddeaa18.getY(),
            local9_1_ma5726e3ccddeaa18.getZ(),
            arg1_ma5726e3ccddeaa18,
            arg2_ma5726e3ccddeaa18,
            arg3_ma5726e3ccddeaa18,
            arg4_ma5726e3ccddeaa18
         )
         : -1.0;
   }

   static boolean swimOffLayer(IPlayerContext arg0_m80ba868ec3874bd2, BlockPos arg1_m80ba868ec3874bd2, BlockPos arg2_m80ba868ec3874bd2) {
      int local3_1_m80ba868ec3874bd2 = arg2_m80ba868ec3874bd2.getY() - arg1_m80ba868ec3874bd2.getY();
      if (local3_1_m80ba868ec3874bd2 != 0
         && Math.abs(local3_1_m80ba868ec3874bd2) <= 4
         && Baritone.settings().humanSwim.value
         && isWater(arg0_m80ba868ec3874bd2, arg1_m80ba868ec3874bd2)
         && isWater(arg0_m80ba868ec3874bd2, arg2_m80ba868ec3874bd2)) {
         for (int local4_4_m80ba868ec3874bd2 = 1; local4_4_m80ba868ec3874bd2 < Math.abs(local3_1_m80ba868ec3874bd2); local4_4_m80ba868ec3874bd2++) {
            if (!isWater(
               arg0_m80ba868ec3874bd2, arg1_m80ba868ec3874bd2.above(local3_1_m80ba868ec3874bd2 > 0 ? local4_4_m80ba868ec3874bd2 : -local4_4_m80ba868ec3874bd2)
            )) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   static boolean avoidBreaking(
      BlockStateInterface arg0_m26305751eded29b6,
      int arg1_m26305751eded29b6,
      int arg2_m26305751eded29b6,
      int arg3_m26305751eded29b6,
      BlockState arg4_m26305751eded29b6
   ) {
      if (!arg0_m26305751eded29b6.worldBorder.canPlaceAt(arg1_m26305751eded29b6, arg3_m26305751eded29b6)) {
         return true;
      }

      if (MineBaritone.isOutsideRestrictedMineBounds(arg1_m26305751eded29b6, arg2_m26305751eded29b6, arg3_m26305751eded29b6)) {
         return true;
      }

      Block local5_3_m26305751eded29b6 = arg4_m26305751eded29b6.getBlock();
      return Baritone.settings().blocksToDisallowBreaking.value.contains(local5_3_m26305751eded29b6)
         || local5_3_m26305751eded29b6 == Blocks.ICE
         || local5_3_m26305751eded29b6 instanceof InfestedBlock
         || avoidAdjacentBreaking(arg0_m26305751eded29b6, arg1_m26305751eded29b6, arg2_m26305751eded29b6 + 1, arg3_m26305751eded29b6, true)
         || avoidAdjacentBreaking(arg0_m26305751eded29b6, arg1_m26305751eded29b6 + 1, arg2_m26305751eded29b6, arg3_m26305751eded29b6, false)
         || avoidAdjacentBreaking(arg0_m26305751eded29b6, arg1_m26305751eded29b6 - 1, arg2_m26305751eded29b6, arg3_m26305751eded29b6, false)
         || avoidAdjacentBreaking(arg0_m26305751eded29b6, arg1_m26305751eded29b6, arg2_m26305751eded29b6, arg3_m26305751eded29b6 + 1, false)
         || avoidAdjacentBreaking(arg0_m26305751eded29b6, arg1_m26305751eded29b6, arg2_m26305751eded29b6, arg3_m26305751eded29b6 - 1, false);
   }

   static boolean canWalkOn(
      CalculationContext arg0_m12637178b914334b,
      int arg1_m12637178b914334b,
      int arg2_m12637178b914334b,
      int arg3_m12637178b914334b,
      BlockState arg4_m12637178b914334b
   ) {
      return arg0_m12637178b914334b.precomputedData
         .canWalkOn(arg0_m12637178b914334b.bsi, arg1_m12637178b914334b, arg2_m12637178b914334b, arg3_m12637178b914334b, arg4_m12637178b914334b);
   }

   static double stepFaceAlong(
      IPlayerContext arg0_m41d70b76757fa79e, double arg1_m41d70b76757fa79e, double arg2_m41d70b76757fa79e, double arg3_m41d70b76757fa79e
   ) {
      return stepFaceAlong(arg0_m41d70b76757fa79e, arg1_m41d70b76757fa79e, arg2_m41d70b76757fa79e, arg3_m41d70b76757fa79e, 0.3);
   }

   static boolean isGatePassable(IPlayerContext arg0_mcf33b853a5c2800e, BlockPos arg1_mcf33b853a5c2800e, BlockPos arg2_mcf33b853a5c2800e) {
      if (arg2_mcf33b853a5c2800e.equals(arg1_mcf33b853a5c2800e)) {
         return false;
      }

      BlockState local3_2_mcf33b853a5c2800e = BlockStateInterface.get(arg0_mcf33b853a5c2800e, arg1_mcf33b853a5c2800e);
      return !(local3_2_mcf33b853a5c2800e.getBlock() instanceof FenceGateBlock) ? true : local3_2_mcf33b853a5c2800e.getValue(FenceGateBlock.OPEN);
   }

   static void moveTowards(IPlayerContext arg0_mc8d6ef07eb5897a8, MovementState arg1_mc8d6ef07eb5897a8, BlockPos arg2_mc8d6ef07eb5897a8) {
      moveTowardsPoint(arg0_mc8d6ef07eb5897a8, arg1_mc8d6ef07eb5897a8, humanStepPoint(arg0_mc8d6ef07eb5897a8, arg2_mc8d6ef07eb5897a8), true);
   }

   static boolean canPlaceAgainst(
      BlockStateInterface arg0_m2fa06e4a00d8f38d, int arg1_m2fa06e4a00d8f38d, int arg2_m2fa06e4a00d8f38d, int arg3_m2fa06e4a00d8f38d
   ) {
      return canPlaceAgainst(
         arg0_m2fa06e4a00d8f38d,
         arg1_m2fa06e4a00d8f38d,
         arg2_m2fa06e4a00d8f38d,
         arg3_m2fa06e4a00d8f38d,
         arg0_m2fa06e4a00d8f38d.get0(arg1_m2fa06e4a00d8f38d, arg2_m2fa06e4a00d8f38d, arg3_m2fa06e4a00d8f38d)
      );
   }

   static void switchToBestToolFor(IPlayerContext arg0_m97a6950aaf83d132, BlockState arg1_m97a6950aaf83d132) {
      switchToBestToolFor(
         arg0_m97a6950aaf83d132, arg1_m97a6950aaf83d132, new ToolSet(arg0_m97a6950aaf83d132.player()), BaritoneAPI.getSettings().preferSilkTouch.value
      );
   }

   static boolean canWalkThrough(IPlayerContext arg0_maf6dc3a137d087b3, BetterBlockPos arg1_maf6dc3a137d087b3) {
      return canWalkThrough(new BlockStateInterface(arg0_maf6dc3a137d087b3), arg1_maf6dc3a137d087b3.x, arg1_maf6dc3a137d087b3.y, arg1_maf6dc3a137d087b3.z);
   }

   static boolean isLiquid(BlockState arg0_mdbbdb3f7829be84f) {
      return !arg0_mdbbdb3f7829be84f.getFluidState().isEmpty();
   }

   static boolean isDoorPassable(IPlayerContext arg0_m582df21484d76b7a, BlockPos arg1_m582df21484d76b7a, BlockPos arg2_m582df21484d76b7a) {
      if (arg2_m582df21484d76b7a.equals(arg1_m582df21484d76b7a)) {
         return false;
      }

      BlockState local3_2_m582df21484d76b7a = BlockStateInterface.get(arg0_m582df21484d76b7a, arg1_m582df21484d76b7a);
      return !(local3_2_m582df21484d76b7a.getBlock() instanceof DoorBlock)
         ? true
         : isHorizontalBlockPassable(arg1_m582df21484d76b7a, local3_2_m582df21484d76b7a, arg2_m582df21484d76b7a, DoorBlock.OPEN);
   }

   static void switchToBestToolFor(
      IPlayerContext arg0_m396a825faf39c154, BlockState arg1_m396a825faf39c154, ToolSet arg2_m396a825faf39c154, boolean arg3_m396a825faf39c154
   ) {
      if (Baritone.settings().autoTool.value && !Baritone.settings().assumeExternalAutoTool.value) {
         int local4_1_m396a825faf39c154 = arg2_m396a825faf39c154.getBestSlot(arg1_m396a825faf39c154.getBlock(), arg3_m396a825faf39c154);
         ItemStack local5_2_m396a825faf39c154 = arg0_m396a825faf39c154.player().getInventory().getItem(local4_1_m396a825faf39c154);
         if (!(local5_2_m396a825faf39c154.getItem() instanceof DiggerItem)
            && BaritoneAPI.getProvider().getBaritoneForPlayer(arg0_m396a825faf39c154.player()) instanceof Baritone local6_3_m396a825faf39c154
            && local6_3_m396a825faf39c154.isCreativeFlyMode()) {
            for (int local7_4_m396a825faf39c154 = 0; local7_4_m396a825faf39c154 < 9; local7_4_m396a825faf39c154++) {
               if (arg0_m396a825faf39c154.player().getInventory().getItem(local7_4_m396a825faf39c154).getItem() instanceof DiggerItem) {
                  local4_1_m396a825faf39c154 = local7_4_m396a825faf39c154;
                  break;
               }
            }
         }

         arg0_m396a825faf39c154.player().getInventory().selected = local4_1_m396a825faf39c154;
      }
   }

   static boolean canPlaceAgainst(
      BlockStateInterface arg0_ma5bedb58500295d5,
      int arg1_ma5bedb58500295d5,
      int arg2_ma5bedb58500295d5,
      int arg3_ma5bedb58500295d5,
      BlockState arg4_ma5bedb58500295d5
   ) {
      return !arg0_ma5bedb58500295d5.worldBorder.canPlaceAt(arg1_ma5bedb58500295d5, arg3_ma5bedb58500295d5)
         ? false
         : isBlockNormalCube(arg4_ma5bedb58500295d5)
            || arg4_ma5bedb58500295d5.getBlock() == Blocks.GLASS
            || arg4_ma5bedb58500295d5.getBlock() instanceof StainedGlassBlock;
   }

   static List<BetterBlockPos> steppingOnBlocks(IPlayerContext arg0_m170f8ebce16d0ced) {
      List<BetterBlockPos> local1_1_m170f8ebce16d0ced = new ArrayList<>();

      for (byte local2_2_m170f8ebce16d0ced = -1; local2_2_m170f8ebce16d0ced <= 1; local2_2_m170f8ebce16d0ced++) {
         for (byte local3_3_m170f8ebce16d0ced = -1; local3_3_m170f8ebce16d0ced <= 1; local3_3_m170f8ebce16d0ced++) {
            if (arg0_m170f8ebce16d0ced.player()
               .getBoundingBox()
               .intersects(
                  Vec3.atLowerCornerOf(arg0_m170f8ebce16d0ced.player().blockPosition()).add(local2_2_m170f8ebce16d0ced, 0.0, local3_3_m170f8ebce16d0ced),
                  Vec3.atLowerCornerOf(arg0_m170f8ebce16d0ced.player().blockPosition())
                     .add(local2_2_m170f8ebce16d0ced + 1, 1.0, local3_3_m170f8ebce16d0ced + 1)
               )) {
               local1_1_m170f8ebce16d0ced.add(
                  new BetterBlockPos(
                     arg0_m170f8ebce16d0ced.player().getBlockX() + local2_2_m170f8ebce16d0ced,
                     arg0_m170f8ebce16d0ced.player().getBlockY() - 1,
                     arg0_m170f8ebce16d0ced.player().getBlockZ() + local3_3_m170f8ebce16d0ced
                  )
               );
            }
         }
      }

      return local1_1_m170f8ebce16d0ced;
   }

   static boolean possiblyFlowing(BlockState arg0_mb322220b24796000) {
      FluidState local1_1_mb322220b24796000 = arg0_mb322220b24796000.getFluidState();
      return local1_1_mb322220b24796000.getType() instanceof FlowingFluid && local1_1_mb322220b24796000.getType().getAmount(local1_1_mb322220b24796000) != 8;
   }

   static boolean isTransparent(Block arg0_m1b35068a324987bf) {
      return arg0_m1b35068a324987bf instanceof AirBlock || arg0_m1b35068a324987bf == Blocks.LAVA || arg0_m1b35068a324987bf == Blocks.WATER;
   }

   static double getMiningDurationTicks(
      CalculationContext arg0_md762333b29c475aa,
      int arg1_md762333b29c475aa,
      int arg2_md762333b29c475aa,
      int arg3_md762333b29c475aa,
      BlockState arg4_md762333b29c475aa,
      boolean arg5_md762333b29c475aa
   ) {
      if (!arg0_md762333b29c475aa.inMineBoundsStrict(arg1_md762333b29c475aa, arg2_md762333b29c475aa, arg3_md762333b29c475aa)) {
         return 1000000.0;
      }

      Block local6_2_md762333b29c475aa = arg4_md762333b29c475aa.getBlock();
      if (canWalkThrough(arg0_md762333b29c475aa, arg1_md762333b29c475aa, arg2_md762333b29c475aa, arg3_md762333b29c475aa, arg4_md762333b29c475aa)) {
         return 0.0;
      }

      if (!arg4_md762333b29c475aa.getFluidState().isEmpty()) {
         return 1000000.0;
      }

      double local7_4_md762333b29c475aa = arg0_md762333b29c475aa.breakCostMultiplierAt(
         arg1_md762333b29c475aa, arg2_md762333b29c475aa, arg3_md762333b29c475aa, arg4_md762333b29c475aa
      );
      if (local7_4_md762333b29c475aa >= 1000000.0) {
         return 1000000.0;
      }

      if (avoidBreaking(arg0_md762333b29c475aa.bsi, arg1_md762333b29c475aa, arg2_md762333b29c475aa, arg3_md762333b29c475aa, arg4_md762333b29c475aa)) {
         boolean local9_9_md762333b29c475aa = arg0_md762333b29c475aa.flyLavaMining
            && (arg4_md762333b29c475aa.getBlock() == Blocks.ANCIENT_DEBRIS || arg0_md762333b29c475aa.flyLavaBreakAll);
         if (!local9_9_md762333b29c475aa) {
            return 1000000.0;
         }
      }

      double local9_11_md762333b29c475aa = arg0_md762333b29c475aa.toolSet.getStrVsBlock(arg4_md762333b29c475aa);
      if (local9_11_md762333b29c475aa <= 0.0) {
         return 1000000.0;
      }

      double local11_13_md762333b29c475aa = 1.0 / local9_11_md762333b29c475aa;
      local11_13_md762333b29c475aa += arg0_md762333b29c475aa.breakBlockAdditionalCost;
      local11_13_md762333b29c475aa *= local7_4_md762333b29c475aa;
      if (arg5_md762333b29c475aa) {
         BlockState local13_14_md762333b29c475aa = arg0_md762333b29c475aa.get(arg1_md762333b29c475aa, arg2_md762333b29c475aa + 1, arg3_md762333b29c475aa);
         if (local13_14_md762333b29c475aa.getBlock() instanceof FallingBlock) {
            local11_13_md762333b29c475aa += getMiningDurationTicks(
               arg0_md762333b29c475aa, arg1_md762333b29c475aa, arg2_md762333b29c475aa + 1, arg3_md762333b29c475aa, local13_14_md762333b29c475aa, true
            );
         }
      }

      return local11_13_md762333b29c475aa;
   }

   static boolean isWater(BlockState arg0_m2554c17f2e48c278) {
      Fluid local1_1_m2554c17f2e48c278 = arg0_m2554c17f2e48c278.getFluidState().getType();
      return local1_1_m2554c17f2e48c278 == Fluids.WATER || local1_1_m2554c17f2e48c278 == Fluids.FLOWING_WATER;
   }

   static double stepFaceDistance(IPlayerContext arg0_meba0fecf66e7f25b, double arg1_meba0fecf66e7f25b) {
      LocalPlayer local3_1_meba0fecf66e7f25b = arg0_meba0fecf66e7f25b.player();
      if (local3_1_meba0fecf66e7f25b != null && local3_1_meba0fecf66e7f25b.onGround()) {
         Vec3 local4_4_meba0fecf66e7f25b = local3_1_meba0fecf66e7f25b.getDeltaMovement();
         double local5_5_meba0fecf66e7f25b = Math.sqrt(
            local4_4_meba0fecf66e7f25b.x * local4_4_meba0fecf66e7f25b.x + local4_4_meba0fecf66e7f25b.z * local4_4_meba0fecf66e7f25b.z
         );
         return local5_5_meba0fecf66e7f25b < 0.07
            ? -1.0
            : stepFaceAlong(
               arg0_meba0fecf66e7f25b,
               local4_4_meba0fecf66e7f25b.x / local5_5_meba0fecf66e7f25b,
               local4_4_meba0fecf66e7f25b.z / local5_5_meba0fecf66e7f25b,
               arg1_meba0fecf66e7f25b
            );
      } else {
         return -1.0;
      }
   }

   enum PlaceResult {
      READY_TO_PLACE,
      ATTEMPTING,
      NO_OPTION;
   }
}
