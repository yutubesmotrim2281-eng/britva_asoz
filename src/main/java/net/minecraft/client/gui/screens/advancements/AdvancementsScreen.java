package net.minecraft.client.gui.screens.advancements;

import com.google.common.collect.Maps;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientAdvancements;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundSeenAdvancementsPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class AdvancementsScreen extends Screen implements ClientAdvancements.Listener {
   private static final ResourceLocation WINDOW_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/advancements/window.png");
   public static final int WINDOW_WIDTH = 252;
   public static final int WINDOW_HEIGHT = 140;
   private static final int WINDOW_INSIDE_X = 9;
   private static final int WINDOW_INSIDE_Y = 18;
   public static final int WINDOW_INSIDE_WIDTH = 234;
   public static final int WINDOW_INSIDE_HEIGHT = 113;
   private static final int WINDOW_TITLE_X = 8;
   private static final int WINDOW_TITLE_Y = 6;
   private static final int BACKGROUND_TEXTURE_WIDTH = 256;
   private static final int BACKGROUND_TEXTURE_HEIGHT = 256;
   public static final int BACKGROUND_TILE_WIDTH = 16;
   public static final int BACKGROUND_TILE_HEIGHT = 16;
   public static final int BACKGROUND_TILE_COUNT_X = 14;
   public static final int BACKGROUND_TILE_COUNT_Y = 7;
   private static final double SCROLL_SPEED = 16.0;
   private static final Component VERY_SAD_LABEL = Component.translatable("advancements.sad_label");
   private static final Component NO_ADVANCEMENTS_LABEL = Component.translatable("advancements.empty");
   private static final Component TITLE = Component.translatable("gui.advancements");
   private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
   @Nullable
   private final Screen lastScreen;
   private final ClientAdvancements advancements;
   private final Map<AdvancementHolder, AdvancementTab> tabs = Maps.newLinkedHashMap();
   @Nullable
   private AdvancementTab selectedTab;
   private boolean isScrolling;

   public void renderWindow(GuiGraphics arg0_m57962e1d267a4e5c, int arg1_m57962e1d267a4e5c, int arg2_m57962e1d267a4e5c) {
      arg0_m57962e1d267a4e5c.blit(RenderType::guiTextured, WINDOW_LOCATION, arg1_m57962e1d267a4e5c, arg2_m57962e1d267a4e5c, 0.0F, 0.0F, 252, 140, 256, 256);
      if (this.tabs.size() > 1) {
         for (AdvancementTab local5_2_m57962e1d267a4e5c : this.tabs.values()) {
            local5_2_m57962e1d267a4e5c.drawTab(
               arg0_m57962e1d267a4e5c, arg1_m57962e1d267a4e5c, arg2_m57962e1d267a4e5c, local5_2_m57962e1d267a4e5c == this.selectedTab
            );
         }

         for (AdvancementTab local5_8_m57962e1d267a4e5c : this.tabs.values()) {
            local5_8_m57962e1d267a4e5c.drawIcon(arg0_m57962e1d267a4e5c, arg1_m57962e1d267a4e5c, arg2_m57962e1d267a4e5c);
         }
      }

      arg0_m57962e1d267a4e5c.drawString(
         this.font, this.selectedTab != null ? this.selectedTab.getTitle() : TITLE, arg1_m57962e1d267a4e5c + 8, arg2_m57962e1d267a4e5c + 6, 4210752, false
      );
   }

   @Override
   public boolean mouseDragged(
      double arg0_mb42da69a7fe3a4dc, double arg1_mb42da69a7fe3a4dc, int arg2_mb42da69a7fe3a4dc, double arg3_mb42da69a7fe3a4dc, double arg4_mb42da69a7fe3a4dc
   ) {
      if (arg2_mb42da69a7fe3a4dc != 0) {
         this.isScrolling = false;
         return false;
      }

      if (!this.isScrolling) {
         this.isScrolling = true;
      } else if (this.selectedTab != null) {
         this.selectedTab.scroll(arg3_mb42da69a7fe3a4dc, arg4_mb42da69a7fe3a4dc);
      }

      return true;
   }

   @Override
   public void onRemoveAdvancementTask(AdvancementNode arg0_md0c314e350ad33fb) {
   }

   public AdvancementsScreen(ClientAdvancements arg0_m27d19caf5ecb9d90, @Nullable Screen arg1_m27d19caf5ecb9d90) {
      super(TITLE);
      this.advancements = arg0_m27d19caf5ecb9d90;
      this.lastScreen = arg1_m27d19caf5ecb9d90;
   }

   @Override
   public boolean mouseClicked(double arg0_m896babdc48ec5bba, double arg1_m896babdc48ec5bba, int arg2_m896babdc48ec5bba) {
      if (arg2_m896babdc48ec5bba == 0) {
         int local6_1_m896babdc48ec5bba = (this.width - 252) / 2;
         int local7_2_m896babdc48ec5bba = (this.height - 140) / 2;

         for (AdvancementTab local9_4_m896babdc48ec5bba : this.tabs.values()) {
            if (local9_4_m896babdc48ec5bba.isMouseOver(local6_1_m896babdc48ec5bba, local7_2_m896babdc48ec5bba, arg0_m896babdc48ec5bba, arg1_m896babdc48ec5bba)) {
               this.advancements.setSelectedTab(local9_4_m896babdc48ec5bba.getRootNode().holder(), true);
               break;
            }
         }
      }

      return super.mouseClicked(arg0_m896babdc48ec5bba, arg1_m896babdc48ec5bba, arg2_m896babdc48ec5bba);
   }

   @Nullable
   public AdvancementWidget getAdvancementWidget(AdvancementNode arg0_m7f631358f31583b8) {
      AdvancementTab local2_1_m7f631358f31583b8 = this.getTab(arg0_m7f631358f31583b8);
      return local2_1_m7f631358f31583b8 == null ? null : local2_1_m7f631358f31583b8.getWidget(arg0_m7f631358f31583b8.holder());
   }

   private void renderInside(
      GuiGraphics arg0_ma14536910d0ef070, int arg1_ma14536910d0ef070, int arg2_ma14536910d0ef070, int arg3_ma14536910d0ef070, int arg4_ma14536910d0ef070
   ) {
      AdvancementTab local6_1_ma14536910d0ef070 = this.selectedTab;
      if (local6_1_ma14536910d0ef070 == null) {
         arg0_ma14536910d0ef070.fill(
            arg3_ma14536910d0ef070 + 9, arg4_ma14536910d0ef070 + 18, arg3_ma14536910d0ef070 + 9 + 234, arg4_ma14536910d0ef070 + 18 + 113, -16777216
         );
         int local7_2_ma14536910d0ef070 = arg3_ma14536910d0ef070 + 9 + 117;
         arg0_ma14536910d0ef070.drawCenteredString(this.font, NO_ADVANCEMENTS_LABEL, local7_2_ma14536910d0ef070, arg4_ma14536910d0ef070 + 18 + 56 - 4, -1);
         arg0_ma14536910d0ef070.drawCenteredString(this.font, VERY_SAD_LABEL, local7_2_ma14536910d0ef070, arg4_ma14536910d0ef070 + 18 + 113 - 9, -1);
      } else {
         local6_1_ma14536910d0ef070.drawContents(arg0_ma14536910d0ef070, arg3_ma14536910d0ef070 + 9, arg4_ma14536910d0ef070 + 18);
      }
   }

   @Override
   protected void init() {
      this.layout.addTitleHeader(TITLE, this.font);
      this.tabs.clear();
      this.selectedTab = null;
      this.advancements.setListener(this);
      if (this.selectedTab == null && !this.tabs.isEmpty()) {
         AdvancementTab local1_1_m2a93b10ad42f81a9 = this.tabs.values().iterator().next();
         this.advancements.setSelectedTab(local1_1_m2a93b10ad42f81a9.getRootNode().holder(), true);
      } else {
         this.advancements.setSelectedTab(this.selectedTab == null ? null : this.selectedTab.getRootNode().holder(), true);
      }

      this.layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, arg0_mf2230f803ac9cf94 -> this.onClose()).width(200).build());
      this.layout.visitWidgets(arg0_m72e21aa7d3bbbe41 -> {
         AbstractWidget local2_1_m72e21aa7d3bbbe41 = this.addRenderableWidget(arg0_m72e21aa7d3bbbe41);
      });
      this.repositionElements();
   }

   @Override
   public void onAddAdvancementTask(AdvancementNode arg0_m762dfb1d2ce62254) {
      AdvancementTab local2_1_m762dfb1d2ce62254 = this.getTab(arg0_m762dfb1d2ce62254);
      if (local2_1_m762dfb1d2ce62254 != null) {
         local2_1_m762dfb1d2ce62254.addAdvancement(arg0_m762dfb1d2ce62254);
      }
   }

   @Override
   public void onSelectedTabChanged(@Nullable AdvancementHolder arg0_m6c5b90246be99b3b) {
      this.selectedTab = this.tabs.get(arg0_m6c5b90246be99b3b);
   }

   @Override
   public boolean keyPressed(int arg0_mc4194680c0ea9122, int arg1_mc4194680c0ea9122, int arg2_mc4194680c0ea9122) {
      if (this.minecraft.options.keyAdvancements.matches(arg0_mc4194680c0ea9122, arg1_mc4194680c0ea9122)) {
         this.minecraft.setScreen(null);
         this.minecraft.mouseHandler.grabMouse();
         return true;
      } else {
         return super.keyPressed(arg0_mc4194680c0ea9122, arg1_mc4194680c0ea9122, arg2_mc4194680c0ea9122);
      }
   }

   @Override
   public void onAddAdvancementRoot(AdvancementNode arg0_m641c9d2d682aa429) {
      AdvancementTab local2_1_m641c9d2d682aa429 = AdvancementTab.create(this.minecraft, this, this.tabs.size(), arg0_m641c9d2d682aa429);
      if (local2_1_m641c9d2d682aa429 != null) {
         this.tabs.put(arg0_m641c9d2d682aa429.holder(), local2_1_m641c9d2d682aa429);
      }
   }

   @Override
   protected void repositionElements() {
      this.layout.arrangeElements();
   }

   @Override
   public void removed() {
      this.advancements.setListener(null);
      ClientPacketListener local1_1_m414c1568e28f595c = this.minecraft.getConnection();
      if (local1_1_m414c1568e28f595c != null) {
         local1_1_m414c1568e28f595c.send(ServerboundSeenAdvancementsPacket.closedScreen());
      }
   }

   private void renderTooltips(
      GuiGraphics arg0_m1e5bb06295ff6140, int arg1_m1e5bb06295ff6140, int arg2_m1e5bb06295ff6140, int arg3_m1e5bb06295ff6140, int arg4_m1e5bb06295ff6140
   ) {
      if (this.selectedTab != null) {
         arg0_m1e5bb06295ff6140.pose().pushPose();
         arg0_m1e5bb06295ff6140.pose().translate(arg3_m1e5bb06295ff6140 + 9, arg4_m1e5bb06295ff6140 + 18, 400.0F);
         this.selectedTab
            .drawTooltips(
               arg0_m1e5bb06295ff6140,
               arg1_m1e5bb06295ff6140 - arg3_m1e5bb06295ff6140 - 9,
               arg2_m1e5bb06295ff6140 - arg4_m1e5bb06295ff6140 - 18,
               arg3_m1e5bb06295ff6140,
               arg4_m1e5bb06295ff6140
            );
         arg0_m1e5bb06295ff6140.pose().popPose();
      }

      if (this.tabs.size() > 1) {
         for (AdvancementTab local7_3_m1e5bb06295ff6140 : this.tabs.values()) {
            if (local7_3_m1e5bb06295ff6140.isMouseOver(arg3_m1e5bb06295ff6140, arg4_m1e5bb06295ff6140, arg1_m1e5bb06295ff6140, arg2_m1e5bb06295ff6140)) {
               arg0_m1e5bb06295ff6140.renderTooltip(this.font, local7_3_m1e5bb06295ff6140.getTitle(), arg1_m1e5bb06295ff6140, arg2_m1e5bb06295ff6140);
            }
         }
      }
   }

   @Override
   public boolean mouseScrolled(double arg0_m4c6bacbe4d3d029b, double arg1_m4c6bacbe4d3d029b, double arg2_m4c6bacbe4d3d029b, double arg3_m4c6bacbe4d3d029b) {
      if (this.selectedTab != null) {
         this.selectedTab.scroll(arg2_m4c6bacbe4d3d029b * 16.0, arg3_m4c6bacbe4d3d029b * 16.0);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void render(GuiGraphics arg0_m672c3d715286400d, int arg1_m672c3d715286400d, int arg2_m672c3d715286400d, float arg3_m672c3d715286400d) {
      super.render(arg0_m672c3d715286400d, arg1_m672c3d715286400d, arg2_m672c3d715286400d, arg3_m672c3d715286400d);
      int local5_1_m672c3d715286400d = (this.width - 252) / 2;
      int local6_2_m672c3d715286400d = (this.height - 140) / 2;
      this.renderInside(arg0_m672c3d715286400d, arg1_m672c3d715286400d, arg2_m672c3d715286400d, local5_1_m672c3d715286400d, local6_2_m672c3d715286400d);
      this.renderWindow(arg0_m672c3d715286400d, local5_1_m672c3d715286400d, local6_2_m672c3d715286400d);
      this.renderTooltips(arg0_m672c3d715286400d, arg1_m672c3d715286400d, arg2_m672c3d715286400d, local5_1_m672c3d715286400d, local6_2_m672c3d715286400d);
   }

   @Nullable
   private AdvancementTab getTab(AdvancementNode arg0_mb1fb1a305732f8cd) {
      AdvancementNode local2_1_mb1fb1a305732f8cd = arg0_mb1fb1a305732f8cd.root();
      return this.tabs.get(local2_1_mb1fb1a305732f8cd.holder());
   }

   @Override
   public void onRemoveAdvancementRoot(AdvancementNode arg0_ma4d496edc46956a5) {
   }

   @Override
   public void onAdvancementsCleared() {
      this.tabs.clear();
      this.selectedTab = null;
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.lastScreen);
   }

   public AdvancementsScreen(ClientAdvancements arg0_m672fe37e2c339976) {
      this(arg0_m672fe37e2c339976, null);
   }

   @Override
   public void onUpdateAdvancementProgress(AdvancementNode arg0_m8711d22194417be1, AdvancementProgress arg1_m8711d22194417be1) {
      AdvancementWidget local3_1_m8711d22194417be1 = this.getAdvancementWidget(arg0_m8711d22194417be1);
      if (local3_1_m8711d22194417be1 != null) {
         local3_1_m8711d22194417be1.setProgress(arg1_m8711d22194417be1);
      }
   }
}
