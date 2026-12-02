package baritone.utils;

import baritone.Baritone;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.enchantment.effects.EnchantmentAttributeEffect;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class ToolSet {
   private final Map<Block, Double> breakStrengthCache = new HashMap<>();
   private final Function<Block, Double> backendCalculation;
   private final LocalPlayer player;
   private static final List<TagKey<Item>> materialTagsPriorityList = List.of(
      ItemTags.WOODEN_TOOL_MATERIALS,
      ItemTags.STONE_TOOL_MATERIALS,
      ItemTags.IRON_TOOL_MATERIALS,
      ItemTags.GOLD_TOOL_MATERIALS,
      ItemTags.DIAMOND_TOOL_MATERIALS,
      ItemTags.NETHERITE_TOOL_MATERIALS
   );

   private double potionAmplifier() {
      double local1_1_m38bfbe7db83fbde9 = 1.0;
      if (this.player.hasEffect(MobEffects.DIG_SPEED)) {
         local1_1_m38bfbe7db83fbde9 *= 1.0 + (this.player.getEffect(MobEffects.DIG_SPEED).getAmplifier() + 1) * 0.2;
      }

      if (this.player.hasEffect(MobEffects.DIG_SLOWDOWN)) {
         switch (this.player.getEffect(MobEffects.DIG_SLOWDOWN).getAmplifier()) {
            case 0:
               local1_1_m38bfbe7db83fbde9 *= 0.3;
               break;
            case 1:
               local1_1_m38bfbe7db83fbde9 *= 0.09;
               break;
            case 2:
               local1_1_m38bfbe7db83fbde9 *= 0.0027;
               break;
            default:
               local1_1_m38bfbe7db83fbde9 *= 8.1E-4;
         }
      }

      return local1_1_m38bfbe7db83fbde9;
   }

   private double avoidanceMultiplier(Block arg0_m3a0b4b8993629378) {
      return Baritone.settings().blocksToAvoidBreaking.value.contains(arg0_m3a0b4b8993629378) ? Baritone.settings().avoidBreakingMultiplier.value : 1.0;
   }

   public ToolSet(LocalPlayer arg0_mb6a43ec44a4c9001) {
      this.player = arg0_mb6a43ec44a4c9001;
      if (Baritone.settings().considerPotionEffects.value) {
         double local2_1_mb6a43ec44a4c9001 = this.potionAmplifier();
         Function<Double, Double> local4_2_mb6a43ec44a4c9001 = arg1_med31cf3e8b6d6611 -> local2_1_mb6a43ec44a4c9001 * arg1_med31cf3e8b6d6611;
         this.backendCalculation = local4_2_mb6a43ec44a4c9001.compose(this::getBestDestructionTime);
      } else {
         this.backendCalculation = this::getBestDestructionTime;
      }
   }

   private double getBestDestructionTime(Block arg0_md3d6716e538fda37) {
      ItemStack local2_1_md3d6716e538fda37 = this.player.getInventory().getItem(this.getBestSlot(arg0_md3d6716e538fda37, false, true));
      return calculateSpeedVsBlock(local2_1_md3d6716e538fda37, arg0_md3d6716e538fda37.defaultBlockState()) * this.avoidanceMultiplier(arg0_md3d6716e538fda37);
   }

   public int getBestSlot(Block arg0_m2916b996b2830130, boolean arg1_m2916b996b2830130, boolean arg2_m2916b996b2830130) {
      if (!Baritone.settings().autoTool.value && arg2_m2916b996b2830130) {
         return this.player.getInventory().selected;
      }

      int local4_2_m2916b996b2830130 = 0;
      double local5_3_m2916b996b2830130 = Double.NEGATIVE_INFINITY;
      int local7_4_m2916b996b2830130 = Integer.MIN_VALUE;
      boolean local8_5_m2916b996b2830130 = false;
      BlockState local9_6_m2916b996b2830130 = arg0_m2916b996b2830130.defaultBlockState();

      for (int local10_7_m2916b996b2830130 = 0; local10_7_m2916b996b2830130 < 9; local10_7_m2916b996b2830130++) {
         ItemStack local11_8_m2916b996b2830130 = this.player.getInventory().getItem(local10_7_m2916b996b2830130);
         if ((Baritone.settings().useSwordToMine.value || !(local11_8_m2916b996b2830130.getItem() instanceof SwordItem))
            && (
               !Baritone.settings().itemSaver.value
                  || local11_8_m2916b996b2830130.getDamageValue() + Baritone.settings().itemSaverThreshold.value < local11_8_m2916b996b2830130.getMaxDamage()
                  || local11_8_m2916b996b2830130.getMaxDamage() <= 1
            )) {
            double local12_11_m2916b996b2830130 = calculateSpeedVsBlock(local11_8_m2916b996b2830130, local9_6_m2916b996b2830130);
            boolean local14_12_m2916b996b2830130 = this.hasSilkTouch(local11_8_m2916b996b2830130);
            if (local12_11_m2916b996b2830130 > local5_3_m2916b996b2830130) {
               local5_3_m2916b996b2830130 = local12_11_m2916b996b2830130;
               local4_2_m2916b996b2830130 = local10_7_m2916b996b2830130;
               local7_4_m2916b996b2830130 = this.getMaterialCost(local11_8_m2916b996b2830130);
               local8_5_m2916b996b2830130 = local14_12_m2916b996b2830130;
            } else if (local12_11_m2916b996b2830130 == local5_3_m2916b996b2830130) {
               int local15_14_m2916b996b2830130 = this.getMaterialCost(local11_8_m2916b996b2830130);
               if (local15_14_m2916b996b2830130 < local7_4_m2916b996b2830130 && (local14_12_m2916b996b2830130 || !local8_5_m2916b996b2830130)
                  || arg1_m2916b996b2830130 && !local8_5_m2916b996b2830130 && local14_12_m2916b996b2830130) {
                  local5_3_m2916b996b2830130 = local12_11_m2916b996b2830130;
                  local4_2_m2916b996b2830130 = local10_7_m2916b996b2830130;
                  local7_4_m2916b996b2830130 = local15_14_m2916b996b2830130;
                  local8_5_m2916b996b2830130 = local14_12_m2916b996b2830130;
               }
            }
         }
      }

      return local4_2_m2916b996b2830130;
   }

   private int getMaterialCost(ItemStack arg0_m514deeb1f2d3738f) {
      for (int local2_1_m514deeb1f2d3738f = 0; local2_1_m514deeb1f2d3738f < materialTagsPriorityList.size(); local2_1_m514deeb1f2d3738f++) {
         TagKey<Item> local3_2_m514deeb1f2d3738f = materialTagsPriorityList.get(local2_1_m514deeb1f2d3738f);
         if (arg0_m514deeb1f2d3738f.is(local3_2_m514deeb1f2d3738f)) {
            return local2_1_m514deeb1f2d3738f;
         }
      }

      return -1;
   }

   public double getStrVsBlock(BlockState arg0_mcdbf302a113b1b5d) {
      return this.breakStrengthCache.computeIfAbsent(arg0_mcdbf302a113b1b5d.getBlock(), this.backendCalculation);
   }

   public boolean hasSilkTouch(ItemStack arg0_m250a79d13550a44d) {
      ItemEnchantments local2_1_m250a79d13550a44d = arg0_m250a79d13550a44d.getEnchantments();

      for (Holder<Enchantment> local4_3_m250a79d13550a44d : local2_1_m250a79d13550a44d.keySet()) {
         if (local4_3_m250a79d13550a44d.is(Enchantments.SILK_TOUCH) && local2_1_m250a79d13550a44d.getLevel(local4_3_m250a79d13550a44d) > 0) {
            return true;
         }
      }

      return false;
   }

   public int getBestSlot(Block arg0_m4568455cd5d2fb51, boolean arg1_m4568455cd5d2fb51) {
      return this.getBestSlot(arg0_m4568455cd5d2fb51, arg1_m4568455cd5d2fb51, false);
   }

   public static double calculateSpeedVsBlock(ItemStack arg0_m807e9bc063a8c7aa, BlockState arg1_m807e9bc063a8c7aa) {
      float local2_1_m807e9bc063a8c7aa;
      try {
         local2_1_m807e9bc063a8c7aa = arg1_m807e9bc063a8c7aa.getDestroySpeed(null, null);
      } catch (NullPointerException local3_3_m807e9bc063a8c7aa) {
         return -1.0;
      }

      if (local2_1_m807e9bc063a8c7aa < 0.0F) {
         return -1.0;
      }

      float local3_6_m807e9bc063a8c7aa = arg0_m807e9bc063a8c7aa.getDestroySpeed(arg1_m807e9bc063a8c7aa);
      if (local3_6_m807e9bc063a8c7aa > 1.0F) {
         ItemEnchantments local4_7_m807e9bc063a8c7aa = arg0_m807e9bc063a8c7aa.getEnchantments();

         label45:
         for (Holder<Enchantment> local6_9_m807e9bc063a8c7aa : local4_7_m807e9bc063a8c7aa.keySet()) {
            for (EnchantmentAttributeEffect local9_12_m807e9bc063a8c7aa : local6_9_m807e9bc063a8c7aa.value().getEffects(EnchantmentEffectComponents.ATTRIBUTES)) {
               if (local9_12_m807e9bc063a8c7aa.attribute().is(Attributes.MINING_EFFICIENCY.unwrapKey().get())) {
                  local3_6_m807e9bc063a8c7aa += local9_12_m807e9bc063a8c7aa.amount().calculate(local4_7_m807e9bc063a8c7aa.getLevel(local6_9_m807e9bc063a8c7aa));
                  break label45;
               }
            }
         }
      }

      local3_6_m807e9bc063a8c7aa /= local2_1_m807e9bc063a8c7aa;
      return arg1_m807e9bc063a8c7aa.requiresCorrectToolForDrops()
            && (arg0_m807e9bc063a8c7aa.isEmpty() || !arg0_m807e9bc063a8c7aa.isCorrectToolForDrops(arg1_m807e9bc063a8c7aa))
         ? local3_6_m807e9bc063a8c7aa / 100.0F
         : local3_6_m807e9bc063a8c7aa / 30.0F;
   }
}
