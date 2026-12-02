package net.minecraft.client.gui;

import javax.annotation.Nullable;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public interface ComponentPath {
   static ComponentPath leaf(GuiEventListener var0) {
      return new ComponentPath.Leaf(var0);
   }

   void applyFocus(boolean var1);

   static ComponentPath path(GuiEventListener var0, ContainerEventHandler... var1) {
      ComponentPath var2 = leaf(var0);

      for (ContainerEventHandler var6 : var1) {
         var2 = path(var6, var2);
      }

      return var2;
   }

   @Nullable
   static ComponentPath path(ContainerEventHandler var0, @Nullable ComponentPath var1) {
      return var1 == null ? null : new ComponentPath.Path(var0, var1);
   }

   GuiEventListener component();

   @OnlyIn(Dist.CLIENT)
   record Leaf(GuiEventListener component) implements ComponentPath {
      @Override
      public void applyFocus(boolean arg0_m2126ea70cbd1efc2) {
         this.component.setFocused(arg0_m2126ea70cbd1efc2);
      }
   }

   @OnlyIn(Dist.CLIENT)
   record Path(ContainerEventHandler component, ComponentPath childPath) implements ComponentPath {
      @Override
      public void applyFocus(boolean arg0_mb6ca8d24706aaed2) {
         if (!arg0_mb6ca8d24706aaed2) {
            this.component.setFocused(null);
         } else {
            this.component.setFocused(this.childPath.component());
         }

         this.childPath.applyFocus(arg0_mb6ca8d24706aaed2);
      }
   }
}
