package net.minecraft.client.gui.screens.inventory;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.BrewingStandMenu;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BrewingStandScreen extends AbstractContainerScreen<BrewingStandMenu> {
   private static final ResourceLocation FUEL_LENGTH_SPRITE = ResourceLocation.withDefaultNamespace("container/brewing_stand/fuel_length");
   private static final ResourceLocation BREW_PROGRESS_SPRITE = ResourceLocation.withDefaultNamespace("container/brewing_stand/brew_progress");
   private static final ResourceLocation BUBBLES_SPRITE = ResourceLocation.withDefaultNamespace("container/brewing_stand/bubbles");
   private static final ResourceLocation BREWING_STAND_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/container/brewing_stand.png");
   private static final int[] BUBBLELENGTHS = new int[]{29, 24, 20, 16, 11, 6, 0};

   @Override
   protected void init() {
      super.init();
      this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
   }

   @Override
   public void render(GuiGraphics arg0_m9f20344851a5625d, int arg1_m9f20344851a5625d, int arg2_m9f20344851a5625d, float arg3_m9f20344851a5625d) {
      super.render(arg0_m9f20344851a5625d, arg1_m9f20344851a5625d, arg2_m9f20344851a5625d, arg3_m9f20344851a5625d);
      this.renderTooltip(arg0_m9f20344851a5625d, arg1_m9f20344851a5625d, arg2_m9f20344851a5625d);
   }

   public BrewingStandScreen(BrewingStandMenu arg0_m068af34082ba24ff, Inventory arg1_m068af34082ba24ff, Component arg2_m068af34082ba24ff) {
      super(arg0_m068af34082ba24ff, arg1_m068af34082ba24ff, arg2_m068af34082ba24ff);
   }

   @Override
   protected void renderBg(GuiGraphics arg0_m5c47bc07b9ad48f6, float arg1_m5c47bc07b9ad48f6, int arg2_m5c47bc07b9ad48f6, int arg3_m5c47bc07b9ad48f6) {
      int local5_1_m5c47bc07b9ad48f6 = (this.width - this.imageWidth) / 2;
      int local6_2_m5c47bc07b9ad48f6 = (this.height - this.imageHeight) / 2;
      arg0_m5c47bc07b9ad48f6.blit(
         RenderType::guiTextured,
         BREWING_STAND_LOCATION,
         local5_1_m5c47bc07b9ad48f6,
         local6_2_m5c47bc07b9ad48f6,
         0.0F,
         0.0F,
         this.imageWidth,
         this.imageHeight,
         256,
         256
      );
      int local7_3_m5c47bc07b9ad48f6 = this.menu.getFuel();
      int local8_4_m5c47bc07b9ad48f6 = Mth.clamp((18 * local7_3_m5c47bc07b9ad48f6 + 20 - 1) / 20, 0, 18);
      if (local8_4_m5c47bc07b9ad48f6 > 0) {
         arg0_m5c47bc07b9ad48f6.blitSprite(
            RenderType::guiTextured,
            FUEL_LENGTH_SPRITE,
            18,
            4,
            0,
            0,
            local5_1_m5c47bc07b9ad48f6 + 60,
            local6_2_m5c47bc07b9ad48f6 + 44,
            local8_4_m5c47bc07b9ad48f6,
            4
         );
      }

      int local9_6_m5c47bc07b9ad48f6 = this.menu.getBrewingTicks();
      if (local9_6_m5c47bc07b9ad48f6 > 0) {
         int local10_7_m5c47bc07b9ad48f6 = (int)(28.0F * (1.0F - local9_6_m5c47bc07b9ad48f6 / 400.0F));
         if (local10_7_m5c47bc07b9ad48f6 > 0) {
            arg0_m5c47bc07b9ad48f6.blitSprite(
               RenderType::guiTextured,
               BREW_PROGRESS_SPRITE,
               9,
               28,
               0,
               0,
               local5_1_m5c47bc07b9ad48f6 + 97,
               local6_2_m5c47bc07b9ad48f6 + 16,
               9,
               local10_7_m5c47bc07b9ad48f6
            );
         }

         local10_7_m5c47bc07b9ad48f6 = BUBBLELENGTHS[local9_6_m5c47bc07b9ad48f6 / 2 % 7];
         if (local10_7_m5c47bc07b9ad48f6 > 0) {
            arg0_m5c47bc07b9ad48f6.blitSprite(
               RenderType::guiTextured,
               BUBBLES_SPRITE,
               12,
               29,
               0,
               29 - local10_7_m5c47bc07b9ad48f6,
               local5_1_m5c47bc07b9ad48f6 + 63,
               local6_2_m5c47bc07b9ad48f6 + 14 + 29 - local10_7_m5c47bc07b9ad48f6,
               12,
               local10_7_m5c47bc07b9ad48f6
            );
         }
      }
   }
}
