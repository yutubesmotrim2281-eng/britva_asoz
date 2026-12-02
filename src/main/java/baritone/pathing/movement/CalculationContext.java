package baritone.pathing.movement;

import baritone.Baritone;
import baritone.api.IBaritone;
import baritone.cache.WorldData;
import baritone.pathing.precompute.PrecomputedData;
import baritone.utils.BlockStateInterface;
import baritone.utils.ToolSet;
import baritone.utils.pathing.BetterWorldBorder;
import baritone.utils.pathing.BlockedPlacements;
import britva.client.BritvaClient;
import britva.client.module.impl.player.MineBaritone;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.enchantment.effects.EnchantmentAttributeEffect;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class CalculationContext {
   private static final ItemStack STACK_BUCKET_WATER = new ItemStack(Items.WATER_BUCKET);
   public final boolean safeForThreadedUse;
   public final IBaritone baritone;
   public final BlockedPlacements blockedPlacements;
   public final Level world;
   public final WorldData worldData;
   public final BlockStateInterface bsi;
   public final ToolSet toolSet;
   public final boolean hasWaterBucket;
   public final boolean hasThrowaway;
   public final boolean canSprint;
   protected final double placeBlockCost;
   public final boolean allowBreak;
   public final List<Block> allowBreakAnyway;
   public final boolean allowParkour;
   public final boolean allowParkourPlace;
   public final boolean allowJumpAtBuildLimit;
   public final boolean allowParkourAscend;
   public final boolean assumeWalkOnWater;
   public boolean allowFallIntoLava;
   public final int frostWalker;
   public final boolean allowDiagonalDescend;
   public final boolean allowDiagonalAscend;
   public final boolean allowDownward;
   public final boolean allowFly;
   public final boolean allowFlyThroughLava;
   public final boolean allowFlyThroughWater;
   public final double flySpeed;
   public final double flyDigDetour;
   public final Set<Long> flyStuck;
   private static final double FLY_DIG_RELAXED = 3.0;
   public final boolean flyLavaMining;
   public final boolean flyLavaBreakAll;
   public int minFallHeight;
   public int maxFallHeightNoWater;
   public final int maxFallHeightBucket;
   public final double waterWalkSpeed;
   public final double breakBlockAdditionalCost;
   public double backtrackCostFavoringCoefficient;
   public double jumpPenalty;
   public final double walkOnWaterOnePenalty;
   public final boolean allowWalkOnMagmaBlocks;
   public final BetterWorldBorder worldBorder;
   public final PrecomputedData precomputedData;
   public final boolean mineBoundsActive;
   public final int mineX1;
   public final int mineX2;
   public final int mineY1;
   public final int mineY2;
   public final int mineZ1;
   public final int mineZ2;
   public final long routeNoiseSeed = ThreadLocalRandom.current().nextLong();
   public final Set<Long> failedEdges;
   public final Baritone.TrapCells trapCells;
   public final double waterAvoidCost;

   public double costOfPlacingAt(int arg0_m08369ffcac964474, int arg1_m08369ffcac964474, int arg2_m08369ffcac964474, BlockState arg3_m08369ffcac964474) {
      if (!this.hasThrowaway) {
         return 1000000.0;
      } else if (this.isPossiblyProtected(arg0_m08369ffcac964474, arg1_m08369ffcac964474, arg2_m08369ffcac964474)) {
         return 1000000.0;
      } else if (this.blockedPlacements.isBlocked(arg0_m08369ffcac964474, arg1_m08369ffcac964474, arg2_m08369ffcac964474)) {
         return 1000000.0;
      } else if (!this.worldBorder.canPlaceAt(arg0_m08369ffcac964474, arg2_m08369ffcac964474)) {
         return 1000000.0;
      } else if (!Baritone.settings().allowPlaceInFluidsSource.value && arg3_m08369ffcac964474.getFluidState().isSource()) {
         return 1000000.0;
      } else {
         return !Baritone.settings().allowPlaceInFluidsFlow.value
               && !arg3_m08369ffcac964474.getFluidState().isEmpty()
               && !arg3_m08369ffcac964474.getFluidState().isSource()
            ? 1000000.0
            : this.placeBlockCost;
      }
   }

   public boolean isLoaded(int arg0_m53eca4c44b679ded, int arg1_m53eca4c44b679ded) {
      return this.bsi.isLoaded(arg0_m53eca4c44b679ded, arg1_m53eca4c44b679ded);
   }

   public boolean inMineBoundsStrict(int arg0_mc24a880f535fda35, int arg1_mc24a880f535fda35, int arg2_mc24a880f535fda35) {
      return !this.mineBoundsActive
         ? true
         : arg0_mc24a880f535fda35 >= this.mineX1
            && arg0_mc24a880f535fda35 <= this.mineX2
            && arg1_mc24a880f535fda35 >= this.mineY1
            && arg1_mc24a880f535fda35 <= this.mineY2
            && arg2_mc24a880f535fda35 >= this.mineZ1
            && arg2_mc24a880f535fda35 <= this.mineZ2;
   }

   public Block getBlock(int arg0_mc2cfed1742962ecf, int arg1_mc2cfed1742962ecf, int arg2_mc2cfed1742962ecf) {
      return this.get(arg0_mc2cfed1742962ecf, arg1_mc2cfed1742962ecf, arg2_mc2cfed1742962ecf).getBlock();
   }

   public boolean isPossiblyProtected(int arg0_m1108fa0f11bfb1eb, int arg1_m1108fa0f11bfb1eb, int arg2_m1108fa0f11bfb1eb) {
      return false;
   }

   public boolean inMineBounds(int arg0_mec333fba2ca1a0b4, int arg1_mec333fba2ca1a0b4, int arg2_mec333fba2ca1a0b4) {
      return !this.mineBoundsActive
         ? true
         : arg0_mec333fba2ca1a0b4 >= this.mineX1
            && arg0_mec333fba2ca1a0b4 <= this.mineX2
            && arg1_mec333fba2ca1a0b4 >= this.mineY1 - 1
            && arg1_mec333fba2ca1a0b4 <= this.mineY2 + 2
            && arg2_mec333fba2ca1a0b4 >= this.mineZ1
            && arg2_mec333fba2ca1a0b4 <= this.mineZ2;
   }

   public BlockState get(BlockPos arg0_ma7b1cd33b2b00139) {
      return this.get(arg0_ma7b1cd33b2b00139.getX(), arg0_ma7b1cd33b2b00139.getY(), arg0_ma7b1cd33b2b00139.getZ());
   }

   public final IBaritone getBaritone() {
      return this.baritone;
   }

   public CalculationContext(IBaritone arg0_meeb74e4f122d90fb, boolean arg1_meeb74e4f122d90fb) {
      this.precomputedData = new PrecomputedData();
      this.safeForThreadedUse = arg1_meeb74e4f122d90fb;
      this.baritone = arg0_meeb74e4f122d90fb;
      this.blockedPlacements = ((Baritone)arg0_meeb74e4f122d90fb).getBlockedPlacements();
      this.failedEdges = ((Baritone)arg0_meeb74e4f122d90fb).failedEdgesSnapshot();
      this.trapCells = ((Baritone)arg0_meeb74e4f122d90fb).trapCellsNow();
      this.waterAvoidCost = ((Baritone)arg0_meeb74e4f122d90fb).waterAvoidCostNow();
      LocalPlayer local3_1_meeb74e4f122d90fb = arg0_meeb74e4f122d90fb.getPlayerContext().player();
      this.world = arg0_meeb74e4f122d90fb.getPlayerContext().world();
      this.worldData = (WorldData)arg0_meeb74e4f122d90fb.getPlayerContext().worldData();
      this.bsi = new BlockStateInterface(arg0_meeb74e4f122d90fb.getPlayerContext(), arg1_meeb74e4f122d90fb);
      this.toolSet = new ToolSet(local3_1_meeb74e4f122d90fb);
      this.hasThrowaway = Baritone.settings().allowPlace.value && ((Baritone)arg0_meeb74e4f122d90fb).getInventoryBehavior().hasGenericThrowaway();
      this.hasWaterBucket = Baritone.settings().allowWaterBucketFall.value
         && Inventory.isHotbarSlot(local3_1_meeb74e4f122d90fb.getInventory().findSlotMatchingItem(STACK_BUCKET_WATER))
         && this.world.dimension() != Level.NETHER;
      this.canSprint = Baritone.settings().allowSprint.value && local3_1_meeb74e4f122d90fb.getFoodData().getFoodLevel() > 6;
      boolean local4_11_meeb74e4f122d90fb = arg0_meeb74e4f122d90fb instanceof Baritone
         && ((Baritone)arg0_meeb74e4f122d90fb).isCreativeFlyAllowed()
         && (local3_1_meeb74e4f122d90fb.getAbilities().mayfly || local3_1_meeb74e4f122d90fb.isCreative() || local3_1_meeb74e4f122d90fb.isSpectator());
      boolean local5_14_meeb74e4f122d90fb = arg0_meeb74e4f122d90fb instanceof Baritone && ((Baritone)arg0_meeb74e4f122d90fb).isCreativeFlyMode();
      this.placeBlockCost = local5_14_meeb74e4f122d90fb ? 1000000.0 : Baritone.settings().blockPlacementPenalty.value;
      this.allowBreak = Baritone.allowBreak(arg0_meeb74e4f122d90fb);
      this.allowBreakAnyway = new ArrayList<>(Baritone.settings().allowBreakAnyway.value);
      this.allowParkour = Baritone.settings().allowParkour.value;
      this.allowParkourPlace = Baritone.settings().allowParkourPlace.value;
      this.allowJumpAtBuildLimit = Baritone.settings().allowJumpAtBuildLimit.value;
      this.allowParkourAscend = Baritone.settings().allowParkourAscend.value;
      this.assumeWalkOnWater = Baritone.settings().assumeWalkOnWater.value;
      this.allowFallIntoLava = false;
      int local6_17_meeb74e4f122d90fb = 0;

      for (EquipmentSlot local10_19_meeb74e4f122d90fb : EquipmentSlot.values()) {
         ItemEnchantments local11_20_meeb74e4f122d90fb = arg0_meeb74e4f122d90fb.getPlayerContext()
            .player()
            .getItemBySlot(local10_19_meeb74e4f122d90fb)
            .getEnchantments();

         for (Holder<Enchantment> local13_22_meeb74e4f122d90fb : local11_20_meeb74e4f122d90fb.keySet()) {
            if (local13_22_meeb74e4f122d90fb.is(Enchantments.FROST_WALKER)) {
               local6_17_meeb74e4f122d90fb = local11_20_meeb74e4f122d90fb.getLevel(local13_22_meeb74e4f122d90fb);
            }
         }
      }

      this.frostWalker = local6_17_meeb74e4f122d90fb;
      this.allowDiagonalDescend = Baritone.settings().allowDiagonalDescend.value;
      this.allowDiagonalAscend = Baritone.settings().allowDiagonalAscend.value;
      this.allowDownward = Baritone.settings().allowDownward.value;
      this.allowFly = local4_11_meeb74e4f122d90fb;
      this.flySpeed = arg0_meeb74e4f122d90fb instanceof Baritone ? ((Baritone)arg0_meeb74e4f122d90fb).getCreativeFlySpeed() : 0.545;
      boolean local7_30_meeb74e4f122d90fb = arg0_meeb74e4f122d90fb instanceof Baritone && ((Baritone)arg0_meeb74e4f122d90fb).isCreativeFlyRelaxed();
      this.flyDigDetour = !local5_14_meeb74e4f122d90fb
         ? 0.0
         : (
            local7_30_meeb74e4f122d90fb
               ? 3.0
               : (arg0_meeb74e4f122d90fb instanceof Baritone ? ((Baritone)arg0_meeb74e4f122d90fb).getCreativeFlyDigDetour() : 30.0)
         );
      this.flyStuck = this.allowFly && arg0_meeb74e4f122d90fb instanceof Baritone
         ? ((Baritone)arg0_meeb74e4f122d90fb).creativeFlyStuckSnapshot()
         : Collections.emptySet();
      this.flyLavaMining = arg0_meeb74e4f122d90fb instanceof Baritone
         && ((Baritone)arg0_meeb74e4f122d90fb).isCreativeFlyMode()
         && local3_1_meeb74e4f122d90fb.hasEffect(MobEffects.FIRE_RESISTANCE);
      boolean local8_41_meeb74e4f122d90fb = arg0_meeb74e4f122d90fb instanceof Baritone && ((Baritone)arg0_meeb74e4f122d90fb).isCreativeFlyLavaCareful();
      this.flyLavaBreakAll = this.flyLavaMining && (local7_30_meeb74e4f122d90fb || !local8_41_meeb74e4f122d90fb);
      this.allowFlyThroughLava = this.allowFly && local3_1_meeb74e4f122d90fb.hasEffect(MobEffects.FIRE_RESISTANCE);
      this.allowFlyThroughWater = this.allowFly;
      this.minFallHeight = 3;
      this.maxFallHeightNoWater = Baritone.settings().maxFallHeightNoWater.value;
      this.maxFallHeightBucket = Baritone.settings().maxFallHeightBucket.value;
      float local9_47_meeb74e4f122d90fb = 1.0F;

      label148:
      for (EquipmentSlot local13_49_meeb74e4f122d90fb : EquipmentSlot.values()) {
         ItemEnchantments local14_50_meeb74e4f122d90fb = arg0_meeb74e4f122d90fb.getPlayerContext()
            .player()
            .getItemBySlot(local13_49_meeb74e4f122d90fb)
            .getEnchantments();

         for (Holder<Enchantment> local16_52_meeb74e4f122d90fb : local14_50_meeb74e4f122d90fb.keySet()) {
            for (EnchantmentAttributeEffect local19_55_meeb74e4f122d90fb : local16_52_meeb74e4f122d90fb.value()
               .getEffects(EnchantmentEffectComponents.ATTRIBUTES)) {
               if (local19_55_meeb74e4f122d90fb.attribute().is(Attributes.WATER_MOVEMENT_EFFICIENCY.unwrapKey().get())) {
                  local9_47_meeb74e4f122d90fb = local19_55_meeb74e4f122d90fb.amount()
                     .calculate(local14_50_meeb74e4f122d90fb.getLevel(local16_52_meeb74e4f122d90fb));
                  break label148;
               }
            }
         }
      }

      double local10_60_meeb74e4f122d90fb = 9.09090909090909 * (1.0F - local9_47_meeb74e4f122d90fb) + 4.63284688441047 * local9_47_meeb74e4f122d90fb;
      this.waterWalkSpeed = Baritone.settings().humanSwim.value
         ? Math.min(local10_60_meeb74e4f122d90fb, Baritone.settings().humanSwimCost.value)
         : local10_60_meeb74e4f122d90fb;
      this.breakBlockAdditionalCost = Baritone.settings().blockBreakAdditionalPenalty.value;
      this.backtrackCostFavoringCoefficient = Baritone.settings().backtrackCostFavoringCoefficient.value;
      this.jumpPenalty = Baritone.settings().jumpPenalty.value;
      this.walkOnWaterOnePenalty = Baritone.settings().walkOnWaterOnePenalty.value;
      this.allowWalkOnMagmaBlocks = Baritone.settings().allowWalkOnMagmaBlocks.value;
      this.worldBorder = new BetterWorldBorder(this.world.getWorldBorder());

      boolean local12_64_meeb74e4f122d90fb;
      try {
         local12_64_meeb74e4f122d90fb = BritvaClient.getInstance().getModules().get(MineBaritone.class).isEnabled();
      } catch (Exception local13_66_meeb74e4f122d90fb) {
         local12_64_meeb74e4f122d90fb = false;
      }

      if (local12_64_meeb74e4f122d90fb) {
         try {
            BlockPos local13_69_meeb74e4f122d90fb = arg0_meeb74e4f122d90fb.getPlayerContext().playerFeet();
            boolean local14_72_meeb74e4f122d90fb = local13_69_meeb74e4f122d90fb.getX() >= -69
               && local13_69_meeb74e4f122d90fb.getX() <= -49
               && local13_69_meeb74e4f122d90fb.getY() >= 69
               && local13_69_meeb74e4f122d90fb.getY() <= 78
               && local13_69_meeb74e4f122d90fb.getZ() >= 24
               && local13_69_meeb74e4f122d90fb.getZ() <= 44;
            if (!local14_72_meeb74e4f122d90fb) {
               local12_64_meeb74e4f122d90fb = false;
            }
         } catch (Exception var21) {
         }
      }

      this.mineBoundsActive = local12_64_meeb74e4f122d90fb;
      this.mineX1 = -69;
      this.mineX2 = -49;
      this.mineY1 = 69;
      this.mineY2 = 78;
      this.mineZ1 = 24;
      this.mineZ2 = 44;
   }

   public double breakCostMultiplierAt(int arg0_m5b80cc1e694db299, int arg1_m5b80cc1e694db299, int arg2_m5b80cc1e694db299, BlockState arg3_m5b80cc1e694db299) {
      if (!this.allowBreak && !this.allowBreakAnyway.contains(arg3_m5b80cc1e694db299.getBlock())) {
         return 1000000.0;
      } else {
         return this.isPossiblyProtected(arg0_m5b80cc1e694db299, arg1_m5b80cc1e694db299, arg2_m5b80cc1e694db299) ? 1000000.0 : 1.0;
      }
   }

   public double placeBucketCost() {
      return this.placeBlockCost;
   }

   public BlockState get(int arg0_mf52596b27e988c83, int arg1_mf52596b27e988c83, int arg2_mf52596b27e988c83) {
      return this.bsi.get0(arg0_mf52596b27e988c83, arg1_mf52596b27e988c83, arg2_mf52596b27e988c83);
   }

   public CalculationContext(IBaritone arg0_m5215aee726f2f8f6) {
      this(arg0_m5215aee726f2f8f6, false);
   }
}
