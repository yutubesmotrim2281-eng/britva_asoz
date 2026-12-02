package net.minecraft.client.gui.screens.advancements;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class AdvancementTab {
   private final Minecraft minecraft;
   private final AdvancementsScreen screen;
   private final AdvancementTabType type;
   private final int index;
   private final AdvancementNode rootNode;
   private final DisplayInfo display;
   private final ItemStack icon;
   private final Component title;
   private final AdvancementWidget root;
   private final Map<AdvancementHolder, AdvancementWidget> widgets = Maps.newLinkedHashMap();
   private double scrollX;
   private double scrollY;
   private int minX = Integer.MAX_VALUE;
   private int minY = Integer.MAX_VALUE;
   private int maxX = Integer.MIN_VALUE;
   private int maxY = Integer.MIN_VALUE;
   private float fade;
   private boolean centered;

   public DisplayInfo getDisplay() {
      return this.display;
   }

   public AdvancementsScreen getScreen() {
      return this.screen;
   }

   public int getIndex() {
      return this.index;
   }

   public void scroll(double arg0_m5c80006d3e2febdb, double arg1_m5c80006d3e2febdb) {
      if (this.maxX - this.minX > 234) {
         this.scrollX = Mth.clamp(this.scrollX + arg0_m5c80006d3e2febdb, -(this.maxX - 234), 0.0);
      }

      if (this.maxY - this.minY > 113) {
         this.scrollY = Mth.clamp(this.scrollY + arg1_m5c80006d3e2febdb, -(this.maxY - 113), 0.0);
      }
   }

   public AdvancementNode getRootNode() {
      return this.rootNode;
   }

   public Component getTitle() {
      return this.title;
   }

   @Nullable
   public AdvancementWidget getWidget(AdvancementHolder arg0_mc72802ef8c36e204) {
      return this.widgets.get(arg0_mc72802ef8c36e204);
   }

   public void drawTab(GuiGraphics arg0_m10db7989ebe09d32, int arg1_m10db7989ebe09d32, int arg2_m10db7989ebe09d32, boolean arg3_m10db7989ebe09d32) {
      this.type.draw(arg0_m10db7989ebe09d32, arg1_m10db7989ebe09d32, arg2_m10db7989ebe09d32, arg3_m10db7989ebe09d32, this.index);
   }

   public void drawTooltips(
      GuiGraphics arg0_mba7d31a3efdb5e60, int arg1_mba7d31a3efdb5e60, int arg2_mba7d31a3efdb5e60, int arg3_mba7d31a3efdb5e60, int arg4_mba7d31a3efdb5e60
   ) {
      arg0_mba7d31a3efdb5e60.pose().pushPose();
      arg0_mba7d31a3efdb5e60.pose().translate(0.0F, 0.0F, -200.0F);
      arg0_mba7d31a3efdb5e60.fill(0, 0, 234, 113, Mth.floor(this.fade * 255.0F) << 24);
      boolean local6_1_mba7d31a3efdb5e60 = false;
      int local7_2_mba7d31a3efdb5e60 = Mth.floor(this.scrollX);
      int local8_3_mba7d31a3efdb5e60 = Mth.floor(this.scrollY);
      if (arg1_mba7d31a3efdb5e60 > 0 && arg1_mba7d31a3efdb5e60 < 234 && arg2_mba7d31a3efdb5e60 > 0 && arg2_mba7d31a3efdb5e60 < 113) {
         for (AdvancementWidget local10_5_mba7d31a3efdb5e60 : this.widgets.values()) {
            if (local10_5_mba7d31a3efdb5e60.isMouseOver(local7_2_mba7d31a3efdb5e60, local8_3_mba7d31a3efdb5e60, arg1_mba7d31a3efdb5e60, arg2_mba7d31a3efdb5e60)
               )
             {
               local6_1_mba7d31a3efdb5e60 = true;
               local10_5_mba7d31a3efdb5e60.drawHover(
                  arg0_mba7d31a3efdb5e60, local7_2_mba7d31a3efdb5e60, local8_3_mba7d31a3efdb5e60, this.fade, arg3_mba7d31a3efdb5e60, arg4_mba7d31a3efdb5e60
               );
               break;
            }
         }
      }

      arg0_mba7d31a3efdb5e60.pose().popPose();
      if (local6_1_mba7d31a3efdb5e60) {
         this.fade = Mth.clamp(this.fade + 0.02F, 0.0F, 0.3F);
      } else {
         this.fade = Mth.clamp(this.fade - 0.04F, 0.0F, 1.0F);
      }
   }

   @Nullable
   public static AdvancementTab create(
      Minecraft arg0_mb3d40a4b6a7ca013, AdvancementsScreen arg1_mb3d40a4b6a7ca013, int arg2_mb3d40a4b6a7ca013, AdvancementNode arg3_mb3d40a4b6a7ca013
   ) {
      Optional<DisplayInfo> local4_1_mb3d40a4b6a7ca013 = arg3_mb3d40a4b6a7ca013.advancement().display();
      if (local4_1_mb3d40a4b6a7ca013.isEmpty()) {
         return null;
      }

      for (AdvancementTabType local8_4_mb3d40a4b6a7ca013 : AdvancementTabType.values()) {
         if (arg2_mb3d40a4b6a7ca013 < local8_4_mb3d40a4b6a7ca013.getMax()) {
            return new AdvancementTab(
               arg0_mb3d40a4b6a7ca013,
               arg1_mb3d40a4b6a7ca013,
               local8_4_mb3d40a4b6a7ca013,
               arg2_mb3d40a4b6a7ca013,
               arg3_mb3d40a4b6a7ca013,
               local4_1_mb3d40a4b6a7ca013.get()
            );
         }

         arg2_mb3d40a4b6a7ca013 -= local8_4_mb3d40a4b6a7ca013.getMax();
      }

      return null;
   }

   public void drawContents(GuiGraphics arg0_m4b2845768e636da7, int arg1_m4b2845768e636da7, int arg2_m4b2845768e636da7) {
      if (!this.centered) {
         this.scrollX = 117 - (this.maxX + this.minX) / 2;
         this.scrollY = 56 - (this.maxY + this.minY) / 2;
         this.centered = true;
      }

      arg0_m4b2845768e636da7.enableScissor(arg1_m4b2845768e636da7, arg2_m4b2845768e636da7, arg1_m4b2845768e636da7 + 234, arg2_m4b2845768e636da7 + 113);
      arg0_m4b2845768e636da7.pose().pushPose();
      arg0_m4b2845768e636da7.pose().translate(arg1_m4b2845768e636da7, arg2_m4b2845768e636da7, 0.0F);
      ResourceLocation local4_2_m4b2845768e636da7 = this.display.getBackground().orElse(TextureManager.INTENTIONAL_MISSING_TEXTURE);
      int local5_3_m4b2845768e636da7 = Mth.floor(this.scrollX);
      int local6_4_m4b2845768e636da7 = Mth.floor(this.scrollY);
      int local7_5_m4b2845768e636da7 = local5_3_m4b2845768e636da7 % 16;
      int local8_6_m4b2845768e636da7 = local6_4_m4b2845768e636da7 % 16;

      for (int local9_7_m4b2845768e636da7 = -1; local9_7_m4b2845768e636da7 <= 15; local9_7_m4b2845768e636da7++) {
         for (int local10_8_m4b2845768e636da7 = -1; local10_8_m4b2845768e636da7 <= 8; local10_8_m4b2845768e636da7++) {
            arg0_m4b2845768e636da7.blit(
               RenderType::guiTextured,
               local4_2_m4b2845768e636da7,
               local7_5_m4b2845768e636da7 + 16 * local9_7_m4b2845768e636da7,
               local8_6_m4b2845768e636da7 + 16 * local10_8_m4b2845768e636da7,
               0.0F,
               0.0F,
               16,
               16,
               16,
               16
            );
         }
      }

      this.root.drawConnectivity(arg0_m4b2845768e636da7, local5_3_m4b2845768e636da7, local6_4_m4b2845768e636da7, true);
      this.root.drawConnectivity(arg0_m4b2845768e636da7, local5_3_m4b2845768e636da7, local6_4_m4b2845768e636da7, false);
      this.root.draw(arg0_m4b2845768e636da7, local5_3_m4b2845768e636da7, local6_4_m4b2845768e636da7);
      arg0_m4b2845768e636da7.pose().popPose();
      arg0_m4b2845768e636da7.disableScissor();
   }

   private void addWidget(AdvancementWidget arg0_m189fa76f2e92f01a, AdvancementHolder arg1_m189fa76f2e92f01a) {
      this.widgets.put(arg1_m189fa76f2e92f01a, arg0_m189fa76f2e92f01a);
      int local3_1_m189fa76f2e92f01a = arg0_m189fa76f2e92f01a.getX();
      int local4_2_m189fa76f2e92f01a = local3_1_m189fa76f2e92f01a + 28;
      int local5_3_m189fa76f2e92f01a = arg0_m189fa76f2e92f01a.getY();
      int local6_4_m189fa76f2e92f01a = local5_3_m189fa76f2e92f01a + 27;
      this.minX = Math.min(this.minX, local3_1_m189fa76f2e92f01a);
      this.maxX = Math.max(this.maxX, local4_2_m189fa76f2e92f01a);
      this.minY = Math.min(this.minY, local5_3_m189fa76f2e92f01a);
      this.maxY = Math.max(this.maxY, local6_4_m189fa76f2e92f01a);

      for (AdvancementWidget local8_6_m189fa76f2e92f01a : this.widgets.values()) {
         local8_6_m189fa76f2e92f01a.attachToParent();
      }
   }

   public boolean isMouseOver(int arg0_m0dc4b4e7916a93dc, int arg1_m0dc4b4e7916a93dc, double arg2_m0dc4b4e7916a93dc, double arg3_m0dc4b4e7916a93dc) {
      return this.type.isMouseOver(arg0_m0dc4b4e7916a93dc, arg1_m0dc4b4e7916a93dc, this.index, arg2_m0dc4b4e7916a93dc, arg3_m0dc4b4e7916a93dc);
   }

   public void drawIcon(GuiGraphics arg0_m8017147bcca27907, int arg1_m8017147bcca27907, int arg2_m8017147bcca27907) {
      this.type.drawIcon(arg0_m8017147bcca27907, arg1_m8017147bcca27907, arg2_m8017147bcca27907, this.index, this.icon);
   }

   public AdvancementTab(
      Minecraft arg0_ma34a9696551c041f,
      AdvancementsScreen arg1_ma34a9696551c041f,
      AdvancementTabType arg2_ma34a9696551c041f,
      int arg3_ma34a9696551c041f,
      AdvancementNode arg4_ma34a9696551c041f,
      DisplayInfo arg5_ma34a9696551c041f
   ) {
      this.minecraft = arg0_ma34a9696551c041f;
      this.screen = arg1_ma34a9696551c041f;
      this.type = arg2_ma34a9696551c041f;
      this.index = arg3_ma34a9696551c041f;
      this.rootNode = arg4_ma34a9696551c041f;
      this.display = arg5_ma34a9696551c041f;
      this.icon = arg5_ma34a9696551c041f.getIcon();
      this.title = arg5_ma34a9696551c041f.getTitle();
      this.root = new AdvancementWidget(this, arg0_ma34a9696551c041f, arg4_ma34a9696551c041f, arg5_ma34a9696551c041f);
      this.addWidget(this.root, arg4_ma34a9696551c041f.holder());
   }

   public void addAdvancement(AdvancementNode arg0_mac7dc0870407c660) {
      Optional<DisplayInfo> local2_1_mac7dc0870407c660 = arg0_mac7dc0870407c660.advancement().display();
      if (!local2_1_mac7dc0870407c660.isEmpty()) {
         AdvancementWidget local3_2_mac7dc0870407c660 = new AdvancementWidget(this, this.minecraft, arg0_mac7dc0870407c660, local2_1_mac7dc0870407c660.get());
         this.addWidget(local3_2_mac7dc0870407c660, arg0_mac7dc0870407c660.holder());
      }
   }

   public AdvancementTabType getType() {
      return this.type;
   }
}
