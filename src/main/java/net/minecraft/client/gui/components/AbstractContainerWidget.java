package net.minecraft.client.gui.components;

import javax.annotation.Nullable;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class AbstractContainerWidget extends AbstractScrollArea implements ContainerEventHandler {
   @Nullable
   private GuiEventListener focused;
   private boolean isDragging;

   @Override
   public final void setDragging(boolean arg0_mf9da12320bf440de) {
      this.isDragging = arg0_mf9da12320bf440de;
   }

   @Override
   public void setFocused(@Nullable GuiEventListener arg0_m5263cb9930a6e7cc) {
      if (this.focused != null) {
         this.focused.setFocused(false);
      }

      if (arg0_m5263cb9930a6e7cc != null) {
         arg0_m5263cb9930a6e7cc.setFocused(true);
      }

      this.focused = arg0_m5263cb9930a6e7cc;
   }

   @Override
   public boolean isFocused() {
      return ContainerEventHandler.super.isFocused();
   }

   public AbstractContainerWidget(
      int arg0_mb0c02ea0b54baba9, int arg1_mb0c02ea0b54baba9, int arg2_mb0c02ea0b54baba9, int arg3_mb0c02ea0b54baba9, Component arg4_mb0c02ea0b54baba9
   ) {
      super(arg0_mb0c02ea0b54baba9, arg1_mb0c02ea0b54baba9, arg2_mb0c02ea0b54baba9, arg3_mb0c02ea0b54baba9, arg4_mb0c02ea0b54baba9);
   }

   @Override
   public boolean mouseDragged(
      double arg0_md2f88acf5aeae2f6, double arg1_md2f88acf5aeae2f6, int arg2_md2f88acf5aeae2f6, double arg3_md2f88acf5aeae2f6, double arg4_md2f88acf5aeae2f6
   ) {
      super.mouseDragged(arg0_md2f88acf5aeae2f6, arg1_md2f88acf5aeae2f6, arg2_md2f88acf5aeae2f6, arg3_md2f88acf5aeae2f6, arg4_md2f88acf5aeae2f6);
      return ContainerEventHandler.super.mouseDragged(
         arg0_md2f88acf5aeae2f6, arg1_md2f88acf5aeae2f6, arg2_md2f88acf5aeae2f6, arg3_md2f88acf5aeae2f6, arg4_md2f88acf5aeae2f6
      );
   }

   @Nullable
   @Override
   public ComponentPath nextFocusPath(FocusNavigationEvent arg0_mbb94b696d0c74b8c) {
      return ContainerEventHandler.super.nextFocusPath(arg0_mbb94b696d0c74b8c);
   }

   @Override
   public boolean mouseReleased(double arg0_mf8be530f8c787a25, double arg1_mf8be530f8c787a25, int arg2_mf8be530f8c787a25) {
      super.mouseReleased(arg0_mf8be530f8c787a25, arg1_mf8be530f8c787a25, arg2_mf8be530f8c787a25);
      return ContainerEventHandler.super.mouseReleased(arg0_mf8be530f8c787a25, arg1_mf8be530f8c787a25, arg2_mf8be530f8c787a25);
   }

   @Override
   public final boolean isDragging() {
      return this.isDragging;
   }

   @Nullable
   @Override
   public GuiEventListener getFocused() {
      return this.focused;
   }

   @Override
   public boolean mouseClicked(double arg0_mee8e21a805041236, double arg1_mee8e21a805041236, int arg2_mee8e21a805041236) {
      boolean local6_1_mee8e21a805041236 = this.updateScrolling(arg0_mee8e21a805041236, arg1_mee8e21a805041236, arg2_mee8e21a805041236);
      return ContainerEventHandler.super.mouseClicked(arg0_mee8e21a805041236, arg1_mee8e21a805041236, arg2_mee8e21a805041236) || local6_1_mee8e21a805041236;
   }

   @Override
   public void setFocused(boolean arg0_mfa1ed7f4838db8bf) {
      ContainerEventHandler.super.setFocused(arg0_mfa1ed7f4838db8bf);
   }
}
