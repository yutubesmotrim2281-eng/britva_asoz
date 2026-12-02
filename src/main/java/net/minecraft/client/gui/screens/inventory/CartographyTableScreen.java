package net.minecraft.client.gui.screens.inventory;

import javax.annotation.Nullable;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MapRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.CartographyTableMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CartographyTableScreen extends AbstractContainerScreen<CartographyTableMenu> {
   private static final ResourceLocation ERROR_SPRITE = ResourceLocation.withDefaultNamespace("container/cartography_table/error");
   private static final ResourceLocation SCALED_MAP_SPRITE = ResourceLocation.withDefaultNamespace("container/cartography_table/scaled_map");
   private static final ResourceLocation DUPLICATED_MAP_SPRITE = ResourceLocation.withDefaultNamespace("container/cartography_table/duplicated_map");
   private static final ResourceLocation MAP_SPRITE = ResourceLocation.withDefaultNamespace("container/cartography_table/map");
   private static final ResourceLocation LOCKED_SPRITE = ResourceLocation.withDefaultNamespace("container/cartography_table/locked");
   private static final ResourceLocation BG_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/container/cartography_table.png");
   private final MapRenderState mapRenderState = new MapRenderState();

   private void renderResultingMap(
      GuiGraphics arg0_ma0308044d1137f86,
      @Nullable MapId arg1_ma0308044d1137f86,
      @Nullable MapItemSavedData arg2_ma0308044d1137f86,
      boolean arg3_ma0308044d1137f86,
      boolean arg4_ma0308044d1137f86,
      boolean arg5_ma0308044d1137f86,
      boolean arg6_ma0308044d1137f86
   ) {
      int local8_1_ma0308044d1137f86 = this.leftPos;
      int local9_2_ma0308044d1137f86 = this.topPos;
      if (arg4_ma0308044d1137f86 && !arg6_ma0308044d1137f86) {
         arg0_ma0308044d1137f86.blitSprite(RenderType::guiTextured, SCALED_MAP_SPRITE, local8_1_ma0308044d1137f86 + 67, local9_2_ma0308044d1137f86 + 13, 66, 66);
         this.renderMap(
            arg0_ma0308044d1137f86, arg1_ma0308044d1137f86, arg2_ma0308044d1137f86, local8_1_ma0308044d1137f86 + 85, local9_2_ma0308044d1137f86 + 31, 0.226F
         );
      } else if (arg3_ma0308044d1137f86) {
         arg0_ma0308044d1137f86.blitSprite(
            RenderType::guiTextured, DUPLICATED_MAP_SPRITE, local8_1_ma0308044d1137f86 + 67 + 16, local9_2_ma0308044d1137f86 + 13, 50, 66
         );
         this.renderMap(
            arg0_ma0308044d1137f86, arg1_ma0308044d1137f86, arg2_ma0308044d1137f86, local8_1_ma0308044d1137f86 + 86, local9_2_ma0308044d1137f86 + 16, 0.34F
         );
         arg0_ma0308044d1137f86.pose().pushPose();
         arg0_ma0308044d1137f86.pose().translate(0.0F, 0.0F, 1.0F);
         arg0_ma0308044d1137f86.blitSprite(
            RenderType::guiTextured, DUPLICATED_MAP_SPRITE, local8_1_ma0308044d1137f86 + 67, local9_2_ma0308044d1137f86 + 13 + 16, 50, 66
         );
         this.renderMap(
            arg0_ma0308044d1137f86, arg1_ma0308044d1137f86, arg2_ma0308044d1137f86, local8_1_ma0308044d1137f86 + 70, local9_2_ma0308044d1137f86 + 32, 0.34F
         );
         arg0_ma0308044d1137f86.pose().popPose();
      } else if (arg5_ma0308044d1137f86) {
         arg0_ma0308044d1137f86.blitSprite(RenderType::guiTextured, MAP_SPRITE, local8_1_ma0308044d1137f86 + 67, local9_2_ma0308044d1137f86 + 13, 66, 66);
         this.renderMap(
            arg0_ma0308044d1137f86, arg1_ma0308044d1137f86, arg2_ma0308044d1137f86, local8_1_ma0308044d1137f86 + 71, local9_2_ma0308044d1137f86 + 17, 0.45F
         );
         arg0_ma0308044d1137f86.pose().pushPose();
         arg0_ma0308044d1137f86.pose().translate(0.0F, 0.0F, 1.0F);
         arg0_ma0308044d1137f86.blitSprite(RenderType::guiTextured, LOCKED_SPRITE, local8_1_ma0308044d1137f86 + 118, local9_2_ma0308044d1137f86 + 60, 10, 14);
         arg0_ma0308044d1137f86.pose().popPose();
      } else {
         arg0_ma0308044d1137f86.blitSprite(RenderType::guiTextured, MAP_SPRITE, local8_1_ma0308044d1137f86 + 67, local9_2_ma0308044d1137f86 + 13, 66, 66);
         this.renderMap(
            arg0_ma0308044d1137f86, arg1_ma0308044d1137f86, arg2_ma0308044d1137f86, local8_1_ma0308044d1137f86 + 71, local9_2_ma0308044d1137f86 + 17, 0.45F
         );
      }
   }

   private void renderMap(
      GuiGraphics arg0_m3cd6118d7764d1c1,
      @Nullable MapId arg1_m3cd6118d7764d1c1,
      @Nullable MapItemSavedData arg2_m3cd6118d7764d1c1,
      int arg3_m3cd6118d7764d1c1,
      int arg4_m3cd6118d7764d1c1,
      float arg5_m3cd6118d7764d1c1
   ) {
      if (arg1_m3cd6118d7764d1c1 != null && arg2_m3cd6118d7764d1c1 != null) {
         arg0_m3cd6118d7764d1c1.pose().pushPose();
         arg0_m3cd6118d7764d1c1.pose().translate(arg3_m3cd6118d7764d1c1, arg4_m3cd6118d7764d1c1, 1.0F);
         arg0_m3cd6118d7764d1c1.pose().scale(arg5_m3cd6118d7764d1c1, arg5_m3cd6118d7764d1c1, 1.0F);
         MapRenderer local7_1_m3cd6118d7764d1c1 = this.minecraft.getMapRenderer();
         local7_1_m3cd6118d7764d1c1.extractRenderState(arg1_m3cd6118d7764d1c1, arg2_m3cd6118d7764d1c1, this.mapRenderState);
         arg0_m3cd6118d7764d1c1.drawSpecial(
            arg2_mf621a35c840e9863 -> local7_1_m3cd6118d7764d1c1.render(
               this.mapRenderState, arg0_m3cd6118d7764d1c1.pose(), arg2_mf621a35c840e9863, true, 15728880
            )
         );
         arg0_m3cd6118d7764d1c1.pose().popPose();
      }
   }

   @Override
   protected void renderBg(GuiGraphics arg0_ma58bbfb171923aae, float arg1_ma58bbfb171923aae, int arg2_ma58bbfb171923aae, int arg3_ma58bbfb171923aae) {
      int local5_1_ma58bbfb171923aae = this.leftPos;
      int local6_2_ma58bbfb171923aae = this.topPos;
      arg0_ma58bbfb171923aae.blit(
         RenderType::guiTextured, BG_LOCATION, local5_1_ma58bbfb171923aae, local6_2_ma58bbfb171923aae, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256
      );
      ItemStack local7_3_ma58bbfb171923aae = this.menu.getSlot(1).getItem();
      boolean local8_4_ma58bbfb171923aae = local7_3_ma58bbfb171923aae.is(Items.MAP);
      boolean local9_5_ma58bbfb171923aae = local7_3_ma58bbfb171923aae.is(Items.PAPER);
      boolean local10_6_ma58bbfb171923aae = local7_3_ma58bbfb171923aae.is(Items.GLASS_PANE);
      ItemStack local11_7_ma58bbfb171923aae = this.menu.getSlot(0).getItem();
      MapId local12_8_ma58bbfb171923aae = local11_7_ma58bbfb171923aae.get(DataComponents.MAP_ID);
      boolean local13_9_ma58bbfb171923aae = false;
      MapItemSavedData local14_10_ma58bbfb171923aae;
      if (local12_8_ma58bbfb171923aae != null) {
         local14_10_ma58bbfb171923aae = MapItem.getSavedData(local12_8_ma58bbfb171923aae, this.minecraft.level);
         if (local14_10_ma58bbfb171923aae != null) {
            if (local14_10_ma58bbfb171923aae.locked) {
               local13_9_ma58bbfb171923aae = true;
               if (local9_5_ma58bbfb171923aae || local10_6_ma58bbfb171923aae) {
                  arg0_ma58bbfb171923aae.blitSprite(
                     RenderType::guiTextured, ERROR_SPRITE, local5_1_ma58bbfb171923aae + 35, local6_2_ma58bbfb171923aae + 31, 28, 21
                  );
               }
            }

            if (local9_5_ma58bbfb171923aae && local14_10_ma58bbfb171923aae.scale >= 4) {
               local13_9_ma58bbfb171923aae = true;
               arg0_ma58bbfb171923aae.blitSprite(
                  RenderType::guiTextured, ERROR_SPRITE, local5_1_ma58bbfb171923aae + 35, local6_2_ma58bbfb171923aae + 31, 28, 21
               );
            }
         }
      } else {
         local14_10_ma58bbfb171923aae = null;
      }

      this.renderResultingMap(
         arg0_ma58bbfb171923aae,
         local12_8_ma58bbfb171923aae,
         local14_10_ma58bbfb171923aae,
         local8_4_ma58bbfb171923aae,
         local9_5_ma58bbfb171923aae,
         local10_6_ma58bbfb171923aae,
         local13_9_ma58bbfb171923aae
      );
   }

   @Override
   public void render(GuiGraphics arg0_m9d6fefa39195d6a0, int arg1_m9d6fefa39195d6a0, int arg2_m9d6fefa39195d6a0, float arg3_m9d6fefa39195d6a0) {
      super.render(arg0_m9d6fefa39195d6a0, arg1_m9d6fefa39195d6a0, arg2_m9d6fefa39195d6a0, arg3_m9d6fefa39195d6a0);
      this.renderTooltip(arg0_m9d6fefa39195d6a0, arg1_m9d6fefa39195d6a0, arg2_m9d6fefa39195d6a0);
   }

   public CartographyTableScreen(CartographyTableMenu arg0_md7e93e6d0673d306, Inventory arg1_md7e93e6d0673d306, Component arg2_md7e93e6d0673d306) {
      super(arg0_md7e93e6d0673d306, arg1_md7e93e6d0673d306, arg2_md7e93e6d0673d306);
      this.titleLabelY -= 2;
   }
}
