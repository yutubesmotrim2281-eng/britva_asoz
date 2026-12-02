package net.minecraft.client.gui.screens.inventory;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.screens.recipebook.FurnaceRecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class AbstractFurnaceScreen<T extends AbstractFurnaceMenu> extends AbstractRecipeBookScreen<T> {
   private final ResourceLocation texture;
   private final ResourceLocation litProgressSprite;
   private final ResourceLocation burnProgressSprite;

   public AbstractFurnaceScreen(
      T arg0_m195efec84788e567,
      Inventory arg1_m195efec84788e567,
      Component arg2_m195efec84788e567,
      Component arg3_m195efec84788e567,
      ResourceLocation arg4_m195efec84788e567,
      ResourceLocation arg5_m195efec84788e567,
      ResourceLocation arg6_m195efec84788e567,
      List<RecipeBookComponent.TabInfo> arg7_m195efec84788e567
   ) {
      super(
         arg0_m195efec84788e567,
         new FurnaceRecipeBookComponent(arg0_m195efec84788e567, arg3_m195efec84788e567, arg7_m195efec84788e567),
         arg1_m195efec84788e567,
         arg2_m195efec84788e567
      );
      this.texture = arg4_m195efec84788e567;
      this.litProgressSprite = arg5_m195efec84788e567;
      this.burnProgressSprite = arg6_m195efec84788e567;
   }

   @Override
   public void init() {
      super.init();
      this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
   }

   @Override
   protected void renderBg(GuiGraphics arg0_m9496120c0fe59c64, float arg1_m9496120c0fe59c64, int arg2_m9496120c0fe59c64, int arg3_m9496120c0fe59c64) {
      int local5_1_m9496120c0fe59c64 = this.leftPos;
      int local6_2_m9496120c0fe59c64 = this.topPos;
      arg0_m9496120c0fe59c64.blit(
         RenderType::guiTextured, this.texture, local5_1_m9496120c0fe59c64, local6_2_m9496120c0fe59c64, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256
      );
      if (this.menu.isLit()) {
         int local7_3_m9496120c0fe59c64 = 14;
         int local8_4_m9496120c0fe59c64 = Mth.ceil(this.menu.getLitProgress() * 13.0F) + 1;
         arg0_m9496120c0fe59c64.blitSprite(
            RenderType::guiTextured,
            this.litProgressSprite,
            14,
            14,
            0,
            14 - local8_4_m9496120c0fe59c64,
            local5_1_m9496120c0fe59c64 + 56,
            local6_2_m9496120c0fe59c64 + 36 + 14 - local8_4_m9496120c0fe59c64,
            14,
            local8_4_m9496120c0fe59c64
         );
      }

      int local7_6_m9496120c0fe59c64 = 24;
      int local8_7_m9496120c0fe59c64 = Mth.ceil(this.menu.getBurnProgress() * 24.0F);
      arg0_m9496120c0fe59c64.blitSprite(
         RenderType::guiTextured,
         this.burnProgressSprite,
         24,
         16,
         0,
         0,
         local5_1_m9496120c0fe59c64 + 79,
         local6_2_m9496120c0fe59c64 + 34,
         local8_7_m9496120c0fe59c64,
         16
      );
   }

   @Override
   protected ScreenPosition getRecipeBookButtonPosition() {
      return new ScreenPosition(this.leftPos + 20, this.height / 2 - 49);
   }
}
