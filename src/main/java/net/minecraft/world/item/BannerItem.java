package net.minecraft.world.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.AbstractBannerBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import org.apache.commons.lang3.Validate;

public class BannerItem extends StandingAndWallBlockItem {
   public BannerItem(Block arg0_m8bfb504b299cb6b1, Block arg1_m8bfb504b299cb6b1, Item.Properties arg2_m8bfb504b299cb6b1) {
      super(arg0_m8bfb504b299cb6b1, arg1_m8bfb504b299cb6b1, Direction.DOWN, arg2_m8bfb504b299cb6b1);
      Validate.isInstanceOf(AbstractBannerBlock.class, arg0_m8bfb504b299cb6b1);
      Validate.isInstanceOf(AbstractBannerBlock.class, arg1_m8bfb504b299cb6b1);
   }

   public DyeColor getColor() {
      return ((AbstractBannerBlock)this.getBlock()).getColor();
   }

   @Override
   public void appendHoverText(
      ItemStack arg0_m3fb548033c5e3575, Item.TooltipContext arg1_m3fb548033c5e3575, List<Component> arg2_m3fb548033c5e3575, TooltipFlag arg3_m3fb548033c5e3575
   ) {
      appendHoverTextFromBannerBlockEntityTag(arg0_m3fb548033c5e3575, arg2_m3fb548033c5e3575);
   }

   public static void appendHoverTextFromBannerBlockEntityTag(ItemStack arg0_m9ef047160adcae2e, List<Component> arg1_m9ef047160adcae2e) {
      BannerPatternLayers local2_1_m9ef047160adcae2e = arg0_m9ef047160adcae2e.get(DataComponents.BANNER_PATTERNS);
      if (local2_1_m9ef047160adcae2e != null) {
         for (int local3_2_m9ef047160adcae2e = 0;
            local3_2_m9ef047160adcae2e < Math.min(local2_1_m9ef047160adcae2e.layers().size(), 6);
            local3_2_m9ef047160adcae2e++
         ) {
            BannerPatternLayers.Layer local4_3_m9ef047160adcae2e = local2_1_m9ef047160adcae2e.layers().get(local3_2_m9ef047160adcae2e);
            arg1_m9ef047160adcae2e.add(local4_3_m9ef047160adcae2e.description().withStyle(ChatFormatting.GRAY));
         }
      }
   }
}
