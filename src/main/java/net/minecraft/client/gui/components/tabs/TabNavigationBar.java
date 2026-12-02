package net.minecraft.client.gui.components.tabs;

import com.google.common.collect.ImmutableList;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.TabButton;
import net.minecraft.client.gui.components.events.AbstractContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import sg.VanillaUiSkinRenderer;

@OnlyIn(Dist.CLIENT)
public class TabNavigationBar extends AbstractContainerEventHandler implements NarratableEntry, Renderable {
   private static final int NO_TAB = -1;
   private static final int MAX_WIDTH = 400;
   private static final int HEIGHT = 24;
   private static final int MARGIN = 14;
   private static final Component USAGE_NARRATION = Component.translatable("narration.tab_navigation.usage");
   private final LinearLayout layout = LinearLayout.horizontal();
   private int width;
   private final TabManager tabManager;
   private final ImmutableList<Tab> tabs;
   private final ImmutableList<TabButton> tabButtons;

   @Override
   public void updateNarration(NarrationElementOutput arg0_m008f6772c065b6f8) {
      Optional<TabButton> local2_1_m008f6772c065b6f8 = this.tabButtons
         .stream()
         .filter(AbstractWidget::isHovered)
         .findFirst()
         .or(() -> Optional.ofNullable(this.currentTabButton()));
      local2_1_m008f6772c065b6f8.ifPresent(arg1_me199882b0b5b720a -> {
         this.narrateListElementPosition(arg0_m008f6772c065b6f8.nest(), arg1_me199882b0b5b720a);
         arg1_me199882b0b5b720a.updateNarration(arg0_m008f6772c065b6f8);
      });
      if (this.isFocused()) {
         arg0_m008f6772c065b6f8.add(NarratedElementType.USAGE, USAGE_NARRATION);
      }
   }

   @Override
   public boolean isMouseOver(double arg0_m06c0b819228a19d4, double arg1_m06c0b819228a19d4) {
      return arg0_m06c0b819228a19d4 >= this.layout.getX()
         && arg1_m06c0b819228a19d4 >= this.layout.getY()
         && arg0_m06c0b819228a19d4 < this.layout.getX() + this.layout.getWidth()
         && arg1_m06c0b819228a19d4 < this.layout.getY() + this.layout.getHeight();
   }

   protected void narrateListElementPosition(NarrationElementOutput arg0_ma756afa26c67d799, TabButton arg1_ma756afa26c67d799) {
      if (this.tabs.size() > 1) {
         int local3_1_ma756afa26c67d799 = this.tabButtons.indexOf(arg1_ma756afa26c67d799);
         if (local3_1_ma756afa26c67d799 != -1) {
            arg0_ma756afa26c67d799.add(
               NarratedElementType.POSITION, Component.translatable("narrator.position.tab", local3_1_ma756afa26c67d799 + 1, this.tabs.size())
            );
         }
      }
   }

   @Override
   public ScreenRectangle getRectangle() {
      return this.layout.getRectangle();
   }

   @Override
   public void render(GuiGraphics arg0_mdb7f604308261bc7, int arg1_mdb7f604308261bc7, int arg2_mdb7f604308261bc7, float arg3_mdb7f604308261bc7) {
      if (sg.VanillaUiSkinRenderer.isActive()) {
         for (TabButton local6_2_mdb7f604308261bc7 : this.tabButtons) {
            local6_2_mdb7f604308261bc7.render(arg0_mdb7f604308261bc7, arg1_mdb7f604308261bc7, arg2_mdb7f604308261bc7, arg3_mdb7f604308261bc7);
         }
      } else {
         arg0_mdb7f604308261bc7.blit(
            RenderType::guiTextured,
            Screen.HEADER_SEPARATOR,
            0,
            this.layout.getY() + this.layout.getHeight() - 2,
            0.0F,
            0.0F,
            this.tabButtons.get(0).getX(),
            2,
            32,
            2
         );
         int local5_6_mdb7f604308261bc7 = this.tabButtons.get(this.tabButtons.size() - 1).getRight();
         arg0_mdb7f604308261bc7.blit(
            RenderType::guiTextured,
            Screen.HEADER_SEPARATOR,
            local5_6_mdb7f604308261bc7,
            this.layout.getY() + this.layout.getHeight() - 2,
            0.0F,
            0.0F,
            this.width,
            2,
            32,
            2
         );

         for (TabButton local7_8_mdb7f604308261bc7 : this.tabButtons) {
            local7_8_mdb7f604308261bc7.render(arg0_mdb7f604308261bc7, arg1_mdb7f604308261bc7, arg2_mdb7f604308261bc7, arg3_mdb7f604308261bc7);
         }
      }
   }

   public static TabNavigationBar.Builder builder(TabManager arg0_m08bd70bb822d7c2a, int arg1_m08bd70bb822d7c2a) {
      return new TabNavigationBar.Builder(arg0_m08bd70bb822d7c2a, arg1_m08bd70bb822d7c2a);
   }

   public void setWidth(int arg0_mffe5d888c97f9b7b) {
      this.width = arg0_mffe5d888c97f9b7b;
   }

   TabNavigationBar(int arg0_m76d35bd9dd9eb46b, TabManager arg1_m76d35bd9dd9eb46b, Iterable<Tab> arg2_m76d35bd9dd9eb46b) {
      this.width = arg0_m76d35bd9dd9eb46b;
      this.tabManager = arg1_m76d35bd9dd9eb46b;
      this.tabs = ImmutableList.copyOf(arg2_m76d35bd9dd9eb46b);
      this.layout.defaultCellSetting().alignHorizontallyCenter();
      ImmutableList.Builder<TabButton> local4_1_m76d35bd9dd9eb46b = ImmutableList.builder();

      for (Tab local6_3_m76d35bd9dd9eb46b : arg2_m76d35bd9dd9eb46b) {
         local4_1_m76d35bd9dd9eb46b.add(this.layout.addChild(new TabButton(arg1_m76d35bd9dd9eb46b, local6_3_m76d35bd9dd9eb46b, 0, 24)));
      }

      this.tabButtons = local4_1_m76d35bd9dd9eb46b.build();
   }

   @Nullable
   private TabButton currentTabButton() {
      int local1_1_m93e2a2e01ed5520b = this.currentTabIndex();
      return local1_1_m93e2a2e01ed5520b != -1 ? this.tabButtons.get(local1_1_m93e2a2e01ed5520b) : null;
   }

   public boolean keyPressed(int arg0_mc0c914ce095cd441) {
      if (Screen.hasControlDown()) {
         int local2_1_mc0c914ce095cd441 = this.getNextTabIndex(arg0_mc0c914ce095cd441);
         if (local2_1_mc0c914ce095cd441 != -1) {
            this.selectTab(Mth.clamp(local2_1_mc0c914ce095cd441, 0, this.tabs.size() - 1), true);
            return true;
         }
      }

      return false;
   }

   @Nullable
   @Override
   public ComponentPath nextFocusPath(FocusNavigationEvent arg0_mecc1141c1848ebb4) {
      if (!this.isFocused()) {
         TabButton local2_1_mecc1141c1848ebb4 = this.currentTabButton();
         if (local2_1_mecc1141c1848ebb4 != null) {
            return ComponentPath.path(this, ComponentPath.leaf(local2_1_mecc1141c1848ebb4));
         }
      }

      return arg0_mecc1141c1848ebb4 instanceof FocusNavigationEvent.TabNavigation ? null : super.nextFocusPath(arg0_mecc1141c1848ebb4);
   }

   @Override
   public void setFocused(@Nullable GuiEventListener arg0_md620e199114dc3c9) {
      super.setFocused(arg0_md620e199114dc3c9);
      if (arg0_md620e199114dc3c9 instanceof TabButton local2_1_md620e199114dc3c9) {
         this.tabManager.setCurrentTab(local2_1_md620e199114dc3c9.tab(), true);
      }
   }

   public void selectTab(int arg0_m23d139a640de2767, boolean arg1_m23d139a640de2767) {
      if (this.isFocused()) {
         this.setFocused(this.tabButtons.get(arg0_m23d139a640de2767));
      } else {
         this.tabManager.setCurrentTab(this.tabs.get(arg0_m23d139a640de2767), arg1_m23d139a640de2767);
      }
   }

   @Override
   public NarratableEntry.NarrationPriority narrationPriority() {
      return this.tabButtons.stream().map(AbstractWidget::narrationPriority).max(Comparator.naturalOrder()).orElse(NarratableEntry.NarrationPriority.NONE);
   }

   private int getNextTabIndex(int arg0_m1f061017fc9af897) {
      if (arg0_m1f061017fc9af897 >= 49 && arg0_m1f061017fc9af897 <= 57) {
         return arg0_m1f061017fc9af897 - 49;
      }

      if (arg0_m1f061017fc9af897 == 258) {
         int local2_2_m1f061017fc9af897 = this.currentTabIndex();
         if (local2_2_m1f061017fc9af897 != -1) {
            int local3_5_m1f061017fc9af897 = Screen.hasShiftDown() ? local2_2_m1f061017fc9af897 - 1 : local2_2_m1f061017fc9af897 + 1;
            return Math.floorMod(local3_5_m1f061017fc9af897, this.tabs.size());
         }
      }

      return -1;
   }

   public void arrangeElements() {
      int local1_1_mcc0f12eeace44ed8 = Math.min(400, this.width) - 28;
      int local2_2_mcc0f12eeace44ed8 = Mth.roundToward(local1_1_mcc0f12eeace44ed8 / this.tabs.size(), 2);

      for (TabButton local4_4_mcc0f12eeace44ed8 : this.tabButtons) {
         local4_4_mcc0f12eeace44ed8.setWidth(local2_2_mcc0f12eeace44ed8);
      }

      this.layout.arrangeElements();
      this.layout.setX(Mth.roundToward((this.width - local1_1_mcc0f12eeace44ed8) / 2, 2));
      this.layout.setY(0);
   }

   @Override
   public void setFocused(boolean arg0_mc5febc69f9d09a7e) {
      super.setFocused(arg0_mc5febc69f9d09a7e);
      if (this.getFocused() != null) {
         this.getFocused().setFocused(arg0_mc5febc69f9d09a7e);
      }
   }

   private int currentTabIndex() {
      Tab local1_1_mca3bc697ab2b357a = this.tabManager.getCurrentTab();
      int local2_2_mca3bc697ab2b357a = this.tabs.indexOf(local1_1_mca3bc697ab2b357a);
      return local2_2_mca3bc697ab2b357a != -1 ? local2_2_mca3bc697ab2b357a : -1;
   }

   @Override
   public List<? extends GuiEventListener> children() {
      return this.tabButtons;
   }

   @OnlyIn(Dist.CLIENT)
   public static class Builder {
      private final int width;
      private final TabManager tabManager;
      private final List<Tab> tabs = new ArrayList<>();

      public TabNavigationBar build() {
         return new TabNavigationBar(this.width, this.tabManager, this.tabs);
      }

      public TabNavigationBar.Builder addTabs(Tab... arg0_m74f2c97791ea3403) {
         Collections.addAll(this.tabs, arg0_m74f2c97791ea3403);
         return this;
      }

      Builder(TabManager arg0_m6f0ecc494f84dc33, int arg1_m6f0ecc494f84dc33) {
         this.tabManager = arg0_m6f0ecc494f84dc33;
         this.width = arg1_m6f0ecc494f84dc33;
      }
   }
}
