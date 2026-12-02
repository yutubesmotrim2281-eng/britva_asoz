package net.minecraft.client.gui.screens.advancements;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
enum AdvancementTabType {
   ABOVE(
      new AdvancementTabType.Sprites(
         ResourceLocation.withDefaultNamespace("advancements/tab_above_left_selected"),
         ResourceLocation.withDefaultNamespace("advancements/tab_above_middle_selected"),
         ResourceLocation.withDefaultNamespace("advancements/tab_above_right_selected")
      ),
      new AdvancementTabType.Sprites(
         ResourceLocation.withDefaultNamespace("advancements/tab_above_left"),
         ResourceLocation.withDefaultNamespace("advancements/tab_above_middle"),
         ResourceLocation.withDefaultNamespace("advancements/tab_above_right")
      ),
      28,
      32,
      8
   ),
   BELOW(
      new AdvancementTabType.Sprites(
         ResourceLocation.withDefaultNamespace("advancements/tab_below_left_selected"),
         ResourceLocation.withDefaultNamespace("advancements/tab_below_middle_selected"),
         ResourceLocation.withDefaultNamespace("advancements/tab_below_right_selected")
      ),
      new AdvancementTabType.Sprites(
         ResourceLocation.withDefaultNamespace("advancements/tab_below_left"),
         ResourceLocation.withDefaultNamespace("advancements/tab_below_middle"),
         ResourceLocation.withDefaultNamespace("advancements/tab_below_right")
      ),
      28,
      32,
      8
   ),
   LEFT(
      new AdvancementTabType.Sprites(
         ResourceLocation.withDefaultNamespace("advancements/tab_left_top_selected"),
         ResourceLocation.withDefaultNamespace("advancements/tab_left_middle_selected"),
         ResourceLocation.withDefaultNamespace("advancements/tab_left_bottom_selected")
      ),
      new AdvancementTabType.Sprites(
         ResourceLocation.withDefaultNamespace("advancements/tab_left_top"),
         ResourceLocation.withDefaultNamespace("advancements/tab_left_middle"),
         ResourceLocation.withDefaultNamespace("advancements/tab_left_bottom")
      ),
      32,
      28,
      5
   ),
   RIGHT(
      new AdvancementTabType.Sprites(
         ResourceLocation.withDefaultNamespace("advancements/tab_right_top_selected"),
         ResourceLocation.withDefaultNamespace("advancements/tab_right_middle_selected"),
         ResourceLocation.withDefaultNamespace("advancements/tab_right_bottom_selected")
      ),
      new AdvancementTabType.Sprites(
         ResourceLocation.withDefaultNamespace("advancements/tab_right_top"),
         ResourceLocation.withDefaultNamespace("advancements/tab_right_middle"),
         ResourceLocation.withDefaultNamespace("advancements/tab_right_bottom")
      ),
      32,
      28,
      5
   );

   private final AdvancementTabType.Sprites selectedSprites;
   private final AdvancementTabType.Sprites unselectedSprites;
   private final int width;
   private final int height;
   private final int max;

   AdvancementTabType(
      AdvancementTabType.Sprites arg2_m8876db840ed76e48,
      AdvancementTabType.Sprites arg3_m8876db840ed76e48,
      int arg4_m8876db840ed76e48,
      int arg5_m8876db840ed76e48,
      int arg6_m8876db840ed76e48
   ) {
      this.selectedSprites = arg2_m8876db840ed76e48;
      this.unselectedSprites = arg3_m8876db840ed76e48;
      this.width = arg4_m8876db840ed76e48;
      this.height = arg5_m8876db840ed76e48;
      this.max = arg6_m8876db840ed76e48;
   }

   public int getMax() {
      return this.max;
   }

   public void draw(
      GuiGraphics arg0_ma629ad731b04af84, int arg1_ma629ad731b04af84, int arg2_ma629ad731b04af84, boolean arg3_ma629ad731b04af84, int arg4_ma629ad731b04af84
   ) {
      AdvancementTabType.Sprites local6_3_ma629ad731b04af84 = arg3_ma629ad731b04af84 ? this.selectedSprites : this.unselectedSprites;
      ResourceLocation local7_4_ma629ad731b04af84;
      if (arg4_ma629ad731b04af84 == 0) {
         local7_4_ma629ad731b04af84 = local6_3_ma629ad731b04af84.first();
      } else if (arg4_ma629ad731b04af84 == this.max - 1) {
         local7_4_ma629ad731b04af84 = local6_3_ma629ad731b04af84.last();
      } else {
         local7_4_ma629ad731b04af84 = local6_3_ma629ad731b04af84.middle();
      }

      arg0_ma629ad731b04af84.blitSprite(
         RenderType::guiTextured,
         local7_4_ma629ad731b04af84,
         arg1_ma629ad731b04af84 + this.getX(arg4_ma629ad731b04af84),
         arg2_ma629ad731b04af84 + this.getY(arg4_ma629ad731b04af84),
         this.width,
         this.height
      );
   }

   public void drawIcon(
      GuiGraphics arg0_m5c675d4621130a92, int arg1_m5c675d4621130a92, int arg2_m5c675d4621130a92, int arg3_m5c675d4621130a92, ItemStack arg4_m5c675d4621130a92
   ) {
      int local6_1_m5c675d4621130a92 = arg1_m5c675d4621130a92 + this.getX(arg3_m5c675d4621130a92);
      int local7_2_m5c675d4621130a92 = arg2_m5c675d4621130a92 + this.getY(arg3_m5c675d4621130a92);
      switch (this) {
         case ABOVE:
            local6_1_m5c675d4621130a92 += 6;
            local7_2_m5c675d4621130a92 += 9;
            break;
         case BELOW:
            local6_1_m5c675d4621130a92 += 6;
            local7_2_m5c675d4621130a92 += 6;
            break;
         case LEFT:
            local6_1_m5c675d4621130a92 += 10;
            local7_2_m5c675d4621130a92 += 5;
            break;
         case RIGHT:
            local6_1_m5c675d4621130a92 += 6;
            local7_2_m5c675d4621130a92 += 5;
      }

      arg0_m5c675d4621130a92.renderFakeItem(arg4_m5c675d4621130a92, local6_1_m5c675d4621130a92, local7_2_m5c675d4621130a92);
   }

   public int getX(int arg0_m99bd722dab14a145) {
      switch (this) {
         case ABOVE:
            return (this.width + 4) * arg0_m99bd722dab14a145;
         case BELOW:
            return (this.width + 4) * arg0_m99bd722dab14a145;
         case LEFT:
            return -this.width + 4;
         case RIGHT:
            return 248;
         default:
            throw new UnsupportedOperationException("Don't know what this tab type is!" + this);
      }
   }

   public int getY(int arg0_mf9b2c2ab71b01c8b) {
      switch (this) {
         case ABOVE:
            return -this.height + 4;
         case BELOW:
            return 136;
         case LEFT:
            return this.height * arg0_mf9b2c2ab71b01c8b;
         case RIGHT:
            return this.height * arg0_mf9b2c2ab71b01c8b;
         default:
            throw new UnsupportedOperationException("Don't know what this tab type is!" + this);
      }
   }

   public boolean isMouseOver(
      int arg0_m4306f6e48908b4a7, int arg1_m4306f6e48908b4a7, int arg2_m4306f6e48908b4a7, double arg3_m4306f6e48908b4a7, double arg4_m4306f6e48908b4a7
   ) {
      int local8_1_m4306f6e48908b4a7 = arg0_m4306f6e48908b4a7 + this.getX(arg2_m4306f6e48908b4a7);
      int local9_2_m4306f6e48908b4a7 = arg1_m4306f6e48908b4a7 + this.getY(arg2_m4306f6e48908b4a7);
      return arg3_m4306f6e48908b4a7 > local8_1_m4306f6e48908b4a7
         && arg3_m4306f6e48908b4a7 < local8_1_m4306f6e48908b4a7 + this.width
         && arg4_m4306f6e48908b4a7 > local9_2_m4306f6e48908b4a7
         && arg4_m4306f6e48908b4a7 < local9_2_m4306f6e48908b4a7 + this.height;
   }

   @OnlyIn(Dist.CLIENT)
   record Sprites(ResourceLocation first, ResourceLocation middle, ResourceLocation last) {
   }
}
