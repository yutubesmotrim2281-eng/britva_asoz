package net.minecraft.client.gui.components.tabs;

import java.util.Objects;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TabManager {
   private final Consumer<AbstractWidget> addWidget;
   private final Consumer<AbstractWidget> removeWidget;
   @Nullable
   private Tab currentTab;
   @Nullable
   private ScreenRectangle tabArea;

   public void setCurrentTab(Tab arg0_mb93afa61f0803276, boolean arg1_mb93afa61f0803276) {
      if (!Objects.equals(this.currentTab, arg0_mb93afa61f0803276)) {
         if (this.currentTab != null) {
            this.currentTab.visitChildren(this.removeWidget);
         }

         this.currentTab = arg0_mb93afa61f0803276;
         arg0_mb93afa61f0803276.visitChildren(this.addWidget);
         if (this.tabArea != null) {
            arg0_mb93afa61f0803276.doLayout(this.tabArea);
         }

         if (arg1_mb93afa61f0803276) {
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
         }
      }
   }

   public void setTabArea(ScreenRectangle arg0_md72a88a6ebdb1d27) {
      this.tabArea = arg0_md72a88a6ebdb1d27;
      Tab local2_1_md72a88a6ebdb1d27 = this.getCurrentTab();
      if (local2_1_md72a88a6ebdb1d27 != null) {
         local2_1_md72a88a6ebdb1d27.doLayout(arg0_md72a88a6ebdb1d27);
      }
   }

   public TabManager(Consumer<AbstractWidget> arg0_mc70ecfaca33bf7c5, Consumer<AbstractWidget> arg1_mc70ecfaca33bf7c5) {
      this.addWidget = arg0_mc70ecfaca33bf7c5;
      this.removeWidget = arg1_mc70ecfaca33bf7c5;
   }

   @Nullable
   public Tab getCurrentTab() {
      return this.currentTab;
   }
}
