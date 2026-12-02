package baritone.process;

import baritone.Baritone;
import baritone.api.BaritoneAPI;
import baritone.api.pathing.goals.Goal;
import baritone.api.pathing.goals.GoalBlock;
import baritone.api.pathing.goals.GoalComposite;
import baritone.api.pathing.goals.GoalGetToBlock;
import baritone.api.process.IFarmProcess;
import baritone.api.process.PathingCommand;
import baritone.api.process.PathingCommandType;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.RayTraceUtils;
import baritone.api.utils.Rotation;
import baritone.api.utils.RotationUtils;
import baritone.api.utils.input.Input;
import baritone.pathing.movement.MovementHelper;
import baritone.utils.BaritoneProcessHelper;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class FarmProcess extends BaritoneProcessHelper implements IFarmProcess {
   private final SmoothAim aim = new SmoothAim();
   private boolean active;
   private List<BlockPos> locations;
   private int tickCount;
   private int range;
   private BlockPos center;
   private static final List<Item> FARMLAND_PLANTABLE = Arrays.asList(
      Items.BEETROOT_SEEDS, Items.MELON_SEEDS, Items.WHEAT_SEEDS, Items.PUMPKIN_SEEDS, Items.POTATO, Items.CARROT
   );
   private static final List<Item> PICKUP_DROPPED = Arrays.asList(
      Items.BEETROOT_SEEDS,
      Items.BEETROOT,
      Items.MELON_SEEDS,
      Items.MELON_SLICE,
      Blocks.MELON.asItem(),
      Items.WHEAT_SEEDS,
      Items.WHEAT,
      Items.PUMPKIN_SEEDS,
      Blocks.PUMPKIN.asItem(),
      Items.POTATO,
      Items.CARROT,
      Items.NETHER_WART,
      Items.COCOA_BEANS,
      Blocks.SUGAR_CANE.asItem(),
      Blocks.BAMBOO.asItem(),
      Blocks.CACTUS.asItem()
   );

   @Override
   public void onLostControl() {
      this.active = false;
   }

   private boolean readyForHarvest(Level arg0_m1d4ddd1e3cac2bf5, BlockPos arg1_m1d4ddd1e3cac2bf5, BlockState arg2_m1d4ddd1e3cac2bf5) {
      for (FarmProcess.Harvest local7_2_m1d4ddd1e3cac2bf5 : FarmProcess.Harvest.values()) {
         if (local7_2_m1d4ddd1e3cac2bf5.block == arg2_m1d4ddd1e3cac2bf5.getBlock()) {
            return local7_2_m1d4ddd1e3cac2bf5.readyToHarvest(arg0_m1d4ddd1e3cac2bf5, arg1_m1d4ddd1e3cac2bf5, arg2_m1d4ddd1e3cac2bf5);
         }
      }

      return false;
   }

   @Override
   public boolean isActive() {
      return this.active;
   }

   private boolean isPlantable(ItemStack arg0_m48f698cf08636132) {
      return FARMLAND_PLANTABLE.contains(arg0_m48f698cf08636132.getItem());
   }

   private boolean isBoneMeal(ItemStack arg0_m5aad1cdc801168cf) {
      return !arg0_m5aad1cdc801168cf.isEmpty() && arg0_m5aad1cdc801168cf.getItem().equals(Items.BONE_MEAL);
   }

   private boolean isCocoa(ItemStack arg0_m34b1be2fb7f3a4d7) {
      return !arg0_m34b1be2fb7f3a4d7.isEmpty() && arg0_m34b1be2fb7f3a4d7.getItem().equals(Items.COCOA_BEANS);
   }

   @Override
   public PathingCommand onTick(boolean arg0_md8133c1acfc772ca, boolean arg1_md8133c1acfc772ca) {
      if (Baritone.settings().mineGoalUpdateInterval.value != 0 && this.tickCount++ % Baritone.settings().mineGoalUpdateInterval.value == 0) {
         ArrayList<Block> local3_1_md8133c1acfc772ca = new ArrayList<>();

         for (FarmProcess.Harvest local7_3_md8133c1acfc772ca : FarmProcess.Harvest.values()) {
            local3_1_md8133c1acfc772ca.add(local7_3_md8133c1acfc772ca.block);
         }

         if (Baritone.settings().replantCrops.value) {
            local3_1_md8133c1acfc772ca.add(Blocks.FARMLAND);
            local3_1_md8133c1acfc772ca.add(Blocks.JUNGLE_LOG);
            if (Baritone.settings().replantNetherWart.value) {
               local3_1_md8133c1acfc772ca.add(Blocks.SOUL_SAND);
            }
         }

         Baritone.getExecutor()
            .execute(
               () -> this.locations = BaritoneAPI.getProvider()
                  .getWorldScanner()
                  .scanChunkRadius(this.ctx, local3_1_md8133c1acfc772ca, Baritone.settings().farmMaxScanSize.value, 10, 10)
            );
      }

      if (this.locations == null) {
         return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
      }

      List<BlockPos> local3_9_md8133c1acfc772ca = new ArrayList<>();
      List<BlockPos> local4_10_md8133c1acfc772ca = new ArrayList<>();
      List<BlockPos> local5_11_md8133c1acfc772ca = new ArrayList<>();
      List<BlockPos> local6_12_md8133c1acfc772ca = new ArrayList<>();
      List<BlockPos> local7_13_md8133c1acfc772ca = new ArrayList<>();

      for (BlockPos local9_15_md8133c1acfc772ca : this.locations) {
         if (this.range == 0 || !(local9_15_md8133c1acfc772ca.distSqr(this.center) > this.range * this.range)) {
            BlockState local10_17_md8133c1acfc772ca = this.ctx.world().getBlockState(local9_15_md8133c1acfc772ca);
            boolean local11_18_md8133c1acfc772ca = this.ctx.world().getBlockState(local9_15_md8133c1acfc772ca.above()).getBlock() instanceof AirBlock;
            if (local10_17_md8133c1acfc772ca.getBlock() == Blocks.FARMLAND) {
               if (local11_18_md8133c1acfc772ca) {
                  local4_10_md8133c1acfc772ca.add(local9_15_md8133c1acfc772ca);
               }
            } else if (local10_17_md8133c1acfc772ca.getBlock() == Blocks.SOUL_SAND) {
               if (local11_18_md8133c1acfc772ca) {
                  local6_12_md8133c1acfc772ca.add(local9_15_md8133c1acfc772ca);
               }
            } else if (local10_17_md8133c1acfc772ca.getBlock() == Blocks.JUNGLE_LOG) {
               for (Direction local13_22_md8133c1acfc772ca : Direction.Plane.HORIZONTAL) {
                  if (this.ctx.world().getBlockState(local9_15_md8133c1acfc772ca.relative(local13_22_md8133c1acfc772ca)).getBlock() instanceof AirBlock) {
                     local7_13_md8133c1acfc772ca.add(local9_15_md8133c1acfc772ca);
                     break;
                  }
               }
            } else if (this.readyForHarvest(this.ctx.world(), local9_15_md8133c1acfc772ca, local10_17_md8133c1acfc772ca)) {
               local3_9_md8133c1acfc772ca.add(local9_15_md8133c1acfc772ca);
            } else if (local10_17_md8133c1acfc772ca.getBlock() instanceof BonemealableBlock) {
               BonemealableBlock local12_27_md8133c1acfc772ca = (BonemealableBlock)local10_17_md8133c1acfc772ca.getBlock();
               if (local12_27_md8133c1acfc772ca.isValidBonemealTarget(this.ctx.world(), local9_15_md8133c1acfc772ca, local10_17_md8133c1acfc772ca)
                  && local12_27_md8133c1acfc772ca.isBonemealSuccess(
                     this.ctx.world(), this.ctx.world().random, local9_15_md8133c1acfc772ca, local10_17_md8133c1acfc772ca
                  )) {
                  local5_11_md8133c1acfc772ca.add(local9_15_md8133c1acfc772ca);
               }
            }
         }
      }

      this.baritone.getInputOverrideHandler().clearAllKeys();
      BetterBlockPos local8_30_md8133c1acfc772ca = this.ctx.playerFeet();
      double local9_31_md8133c1acfc772ca = this.ctx.playerController().getBlockReachDistance();

      for (BlockPos local12_33_md8133c1acfc772ca : local3_9_md8133c1acfc772ca) {
         if (!(local8_30_md8133c1acfc772ca.distSqr(local12_33_md8133c1acfc772ca) > local9_31_md8133c1acfc772ca * local9_31_md8133c1acfc772ca)) {
            Optional<Rotation> local13_35_md8133c1acfc772ca = RotationUtils.reachable(this.ctx, local12_33_md8133c1acfc772ca);
            if (local13_35_md8133c1acfc772ca.isPresent() && arg1_md8133c1acfc772ca) {
               this.aim.aim(this.baritone, local13_35_md8133c1acfc772ca.get(), local12_33_md8133c1acfc772ca);
               MovementHelper.switchToBestToolFor(this.ctx, this.ctx.world().getBlockState(local12_33_md8133c1acfc772ca));
               if (this.ctx.isLookingAt(local12_33_md8133c1acfc772ca)) {
                  this.baritone.getInputOverrideHandler().setInputForceState(Input.CLICK_LEFT, true);
               }

               return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
            }
         }
      }

      ArrayList<BlockPos> local11_39_md8133c1acfc772ca = new ArrayList<>(local4_10_md8133c1acfc772ca);
      local11_39_md8133c1acfc772ca.addAll(local6_12_md8133c1acfc772ca);

      for (BlockPos local13_41_md8133c1acfc772ca : local11_39_md8133c1acfc772ca) {
         if (!(local8_30_md8133c1acfc772ca.distSqr(local13_41_md8133c1acfc772ca) > local9_31_md8133c1acfc772ca * local9_31_md8133c1acfc772ca)) {
            boolean local14_43_md8133c1acfc772ca = local6_12_md8133c1acfc772ca.contains(local13_41_md8133c1acfc772ca);
            Optional<Rotation> local15_44_md8133c1acfc772ca = RotationUtils.reachableOffset(
               this.ctx,
               local13_41_md8133c1acfc772ca,
               new Vec3(local13_41_md8133c1acfc772ca.getX() + 0.5, local13_41_md8133c1acfc772ca.getY() + 1, local13_41_md8133c1acfc772ca.getZ() + 0.5),
               local9_31_md8133c1acfc772ca,
               false
            );
            if (local15_44_md8133c1acfc772ca.isPresent()
               && arg1_md8133c1acfc772ca
               && this.baritone.getInventoryBehavior().throwaway(true, local14_43_md8133c1acfc772ca ? this::isNetherWart : this::isPlantable)) {
               HitResult local16_47_md8133c1acfc772ca = RayTraceUtils.rayTraceTowards(
                  this.ctx.player(), local15_44_md8133c1acfc772ca.get(), local9_31_md8133c1acfc772ca
               );
               if (local16_47_md8133c1acfc772ca instanceof BlockHitResult && ((BlockHitResult)local16_47_md8133c1acfc772ca).getDirection() == Direction.UP) {
                  this.aim.aim(this.baritone, local15_44_md8133c1acfc772ca.get(), local13_41_md8133c1acfc772ca);
                  if (this.ctx.isLookingAt(local13_41_md8133c1acfc772ca)) {
                     this.baritone.getInputOverrideHandler().setInputForceState(Input.CLICK_RIGHT, true);
                  }

                  return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
               }
            }
         }
      }

      for (BlockPos local13_52_md8133c1acfc772ca : local7_13_md8133c1acfc772ca) {
         if (!(local8_30_md8133c1acfc772ca.distSqr(local13_52_md8133c1acfc772ca) > local9_31_md8133c1acfc772ca * local9_31_md8133c1acfc772ca)) {
            for (Direction local15_55_md8133c1acfc772ca : Direction.Plane.HORIZONTAL) {
               if (this.ctx.world().getBlockState(local13_52_md8133c1acfc772ca.relative(local15_55_md8133c1acfc772ca)).getBlock() instanceof AirBlock) {
                  Vec3 local16_57_md8133c1acfc772ca = Vec3.atCenterOf(local13_52_md8133c1acfc772ca)
                     .add(Vec3.atLowerCornerOf(local15_55_md8133c1acfc772ca.getUnitVec3i()).scale(0.5));
                  Optional<Rotation> local17_58_md8133c1acfc772ca = RotationUtils.reachableOffset(
                     this.ctx, local13_52_md8133c1acfc772ca, local16_57_md8133c1acfc772ca, local9_31_md8133c1acfc772ca, false
                  );
                  if (local17_58_md8133c1acfc772ca.isPresent() && arg1_md8133c1acfc772ca && this.baritone.getInventoryBehavior().throwaway(true, this::isCocoa)
                     )
                   {
                     HitResult local18_59_md8133c1acfc772ca = RayTraceUtils.rayTraceTowards(
                        this.ctx.player(), local17_58_md8133c1acfc772ca.get(), local9_31_md8133c1acfc772ca
                     );
                     if (local18_59_md8133c1acfc772ca instanceof BlockHitResult
                        && ((BlockHitResult)local18_59_md8133c1acfc772ca).getDirection() == local15_55_md8133c1acfc772ca) {
                        this.aim.aim(this.baritone, local17_58_md8133c1acfc772ca.get(), local13_52_md8133c1acfc772ca);
                        if (this.ctx.isLookingAt(local13_52_md8133c1acfc772ca)) {
                           this.baritone.getInputOverrideHandler().setInputForceState(Input.CLICK_RIGHT, true);
                        }

                        return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
                     }
                  }
               }
            }
         }
      }

      for (BlockPos local13_65_md8133c1acfc772ca : local5_11_md8133c1acfc772ca) {
         if (!(local8_30_md8133c1acfc772ca.distSqr(local13_65_md8133c1acfc772ca) > local9_31_md8133c1acfc772ca * local9_31_md8133c1acfc772ca)) {
            Optional<Rotation> local14_67_md8133c1acfc772ca = RotationUtils.reachable(this.ctx, local13_65_md8133c1acfc772ca);
            if (local14_67_md8133c1acfc772ca.isPresent() && arg1_md8133c1acfc772ca && this.baritone.getInventoryBehavior().throwaway(true, this::isBoneMeal)) {
               this.aim.aim(this.baritone, local14_67_md8133c1acfc772ca.get(), local13_65_md8133c1acfc772ca);
               if (this.ctx.isLookingAt(local13_65_md8133c1acfc772ca)) {
                  this.baritone.getInputOverrideHandler().setInputForceState(Input.CLICK_RIGHT, true);
               }

               return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
            }
         }
      }

      if (arg0_md8133c1acfc772ca) {
         this.logDirect("Farm failed");
         if (Baritone.settings().notificationOnFarmFail.value) {
            this.logNotification("Farm failed", true);
         }

         this.onLostControl();
         return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
      } else {
         List<Goal> local12_73_md8133c1acfc772ca = new ArrayList<>();

         for (BlockPos local14_75_md8133c1acfc772ca : local3_9_md8133c1acfc772ca) {
            local12_73_md8133c1acfc772ca.add(new BuilderProcess.GoalBreak(local14_75_md8133c1acfc772ca));
         }

         if (this.baritone.getInventoryBehavior().throwaway(false, this::isPlantable)) {
            for (BlockPos local14_79_md8133c1acfc772ca : local4_10_md8133c1acfc772ca) {
               local12_73_md8133c1acfc772ca.add(new GoalBlock(local14_79_md8133c1acfc772ca.above()));
            }
         }

         if (this.baritone.getInventoryBehavior().throwaway(false, this::isNetherWart)) {
            for (BlockPos local14_83_md8133c1acfc772ca : local6_12_md8133c1acfc772ca) {
               local12_73_md8133c1acfc772ca.add(new GoalBlock(local14_83_md8133c1acfc772ca.above()));
            }
         }

         if (this.baritone.getInventoryBehavior().throwaway(false, this::isCocoa)) {
            for (BlockPos local14_87_md8133c1acfc772ca : local7_13_md8133c1acfc772ca) {
               for (Direction local16_89_md8133c1acfc772ca : Direction.Plane.HORIZONTAL) {
                  if (this.ctx.world().getBlockState(local14_87_md8133c1acfc772ca.relative(local16_89_md8133c1acfc772ca)).getBlock() instanceof AirBlock) {
                     local12_73_md8133c1acfc772ca.add(new GoalGetToBlock(local14_87_md8133c1acfc772ca.relative(local16_89_md8133c1acfc772ca)));
                  }
               }
            }
         }

         if (this.baritone.getInventoryBehavior().throwaway(false, this::isBoneMeal)) {
            for (BlockPos local14_94_md8133c1acfc772ca : local5_11_md8133c1acfc772ca) {
               local12_73_md8133c1acfc772ca.add(new GoalBlock(local14_94_md8133c1acfc772ca));
            }
         }

         for (Entity local14_98_md8133c1acfc772ca : this.ctx.entities()) {
            if (local14_98_md8133c1acfc772ca instanceof ItemEntity && local14_98_md8133c1acfc772ca.onGround()) {
               ItemEntity local15_99_md8133c1acfc772ca = (ItemEntity)local14_98_md8133c1acfc772ca;
               if (PICKUP_DROPPED.contains(local15_99_md8133c1acfc772ca.getItem().getItem())) {
                  local12_73_md8133c1acfc772ca.add(
                     new GoalBlock(
                        new BetterBlockPos(
                           local14_98_md8133c1acfc772ca.position().x,
                           local14_98_md8133c1acfc772ca.position().y + 0.1,
                           local14_98_md8133c1acfc772ca.position().z
                        )
                     )
                  );
               }
            }
         }

         if (local12_73_md8133c1acfc772ca.isEmpty()) {
            this.logDirect("Farm failed");
            if (Baritone.settings().notificationOnFarmFail.value) {
               this.logNotification("Farm failed", true);
            }

            this.onLostControl();
            return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
         } else {
            return new PathingCommand(new GoalComposite(local12_73_md8133c1acfc772ca.toArray(new Goal[0])), PathingCommandType.SET_GOAL_AND_PATH);
         }
      }
   }

   @Override
   public String displayName0() {
      return "Farming";
   }

   private boolean isNetherWart(ItemStack arg0_m8872a5904ff65bca) {
      return !arg0_m8872a5904ff65bca.isEmpty() && arg0_m8872a5904ff65bca.getItem().equals(Items.NETHER_WART);
   }

   @Override
   public void farm(int arg0_m630990bc138dde79, BlockPos arg1_m630990bc138dde79) {
      if (arg1_m630990bc138dde79 == null) {
         this.center = this.baritone.getPlayerContext().playerFeet();
      } else {
         this.center = arg1_m630990bc138dde79;
      }

      this.range = arg0_m630990bc138dde79;
      this.active = true;
      this.locations = null;
   }

   public FarmProcess(Baritone arg0_m6b83be1d2a168bf8) {
      super(arg0_m6b83be1d2a168bf8);
   }

   private enum Harvest {
      WHEAT((CropBlock)Blocks.WHEAT),
      CARROTS((CropBlock)Blocks.CARROTS),
      POTATOES((CropBlock)Blocks.POTATOES),
      BEETROOT((CropBlock)Blocks.BEETROOTS),
      PUMPKIN(Blocks.PUMPKIN, arg0_m5594371e39ac5fab -> true),
      MELON(Blocks.MELON, arg0_maa4208926fec61ad -> true),
      NETHERWART(Blocks.NETHER_WART, arg0_mf4ebd45f18673f70 -> arg0_mf4ebd45f18673f70.getValue(NetherWartBlock.AGE) >= 3),
      COCOA(Blocks.COCOA, arg0_m3b3d11a787d35402 -> arg0_m3b3d11a787d35402.getValue(CocoaBlock.AGE) >= 2),
      SUGARCANE(Blocks.SUGAR_CANE, null) {
         @Override
         public boolean readyToHarvest(Level arg0_m140576e2392bf5b4, BlockPos arg1_m140576e2392bf5b4, BlockState arg2_m140576e2392bf5b4) {
            return Baritone.settings().replantCrops.value
               ? arg0_m140576e2392bf5b4.getBlockState(arg1_m140576e2392bf5b4.below()).getBlock() instanceof SugarCaneBlock
               : true;
         }
      },
      BAMBOO(Blocks.BAMBOO, null) {
         @Override
         public boolean readyToHarvest(Level arg0_m9f6975aac355761a, BlockPos arg1_m9f6975aac355761a, BlockState arg2_m9f6975aac355761a) {
            return Baritone.settings().replantCrops.value
               ? arg0_m9f6975aac355761a.getBlockState(arg1_m9f6975aac355761a.below()).getBlock() instanceof BambooStalkBlock
               : true;
         }
      },
      CACTUS(Blocks.CACTUS, null) {
         @Override
         public boolean readyToHarvest(Level arg0_m0c2a3716422f3743, BlockPos arg1_m0c2a3716422f3743, BlockState arg2_m0c2a3716422f3743) {
            return Baritone.settings().replantCrops.value
               ? arg0_m0c2a3716422f3743.getBlockState(arg1_m0c2a3716422f3743.below()).getBlock() instanceof CactusBlock
               : true;
         }
      };

      public final Block block;
      public final Predicate<BlockState> readyToHarvest;

      Harvest(CropBlock arg2_mb6d925361a8b9bab) {
         this(arg2_mb6d925361a8b9bab, arg2_mb6d925361a8b9bab::isMaxAge);
      }

      Harvest(Block arg2_ma8ba6e9100e87d10, Predicate<BlockState> arg3_ma8ba6e9100e87d10) {
         this.block = arg2_ma8ba6e9100e87d10;
         this.readyToHarvest = arg3_ma8ba6e9100e87d10;
      }

      public boolean readyToHarvest(Level arg0_m7f0fbd15d5b279a7, BlockPos arg1_m7f0fbd15d5b279a7, BlockState arg2_m7f0fbd15d5b279a7) {
         return this.readyToHarvest.test(arg2_m7f0fbd15d5b279a7);
      }
   }
}
