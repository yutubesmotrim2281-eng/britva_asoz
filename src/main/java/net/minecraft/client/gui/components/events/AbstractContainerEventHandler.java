package net.minecraft.client.gui.components.events;

import javax.annotation.Nullable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class AbstractContainerEventHandler implements ContainerEventHandler {
   @Nullable
   private GuiEventListener focused;
   private boolean isDragging;

   @Override
   public void setFocused(@Nullable GuiEventListener arg0_mad7650dd116c7dfd) {
      if (this.focused != null) {
         this.focused.setFocused(false);
      }

      if (arg0_mad7650dd116c7dfd != null) {
         arg0_mad7650dd116c7dfd.setFocused(true);
      }

      this.focused = arg0_mad7650dd116c7dfd;
   }

   @Nullable
   @Override
   public GuiEventListener getFocused() {
      return this.focused;
   }

   @Override
   public final void setDragging(boolean arg0_m14cb713f0b7ba5f5) {
      this.isDragging = arg0_m14cb713f0b7ba5f5;
   }

   @Override
   public final boolean isDragging() {
      return this.isDragging;
   }
}
