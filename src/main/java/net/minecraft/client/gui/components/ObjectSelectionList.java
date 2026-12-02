package net.minecraft.client.gui.components;

import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarrationSupplier;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class ObjectSelectionList<E extends ObjectSelectionList.Entry<E>> extends AbstractSelectionList<E> {
   private static final Component USAGE_NARRATION = Component.translatable("narration.selection.usage");

   public ObjectSelectionList(
      Minecraft arg0_me520560eb703d5f6,
      int arg1_me520560eb703d5f6,
      int arg2_me520560eb703d5f6,
      int arg3_me520560eb703d5f6,
      int arg4_me520560eb703d5f6,
      int arg5_me520560eb703d5f6
   ) {
      super(arg0_me520560eb703d5f6, arg1_me520560eb703d5f6, arg2_me520560eb703d5f6, arg3_me520560eb703d5f6, arg4_me520560eb703d5f6, arg5_me520560eb703d5f6);
   }

   @Nullable
   @Override
   public ComponentPath nextFocusPath(FocusNavigationEvent arg0_mbf190022e27c8371) {
      if (this.getItemCount() == 0) {
         return null;
      }

      if (this.isFocused() && arg0_mbf190022e27c8371 instanceof FocusNavigationEvent.ArrowNavigation local2_2_mbf190022e27c8371) {
         E local3_3_mbf190022e27c8371 = this.nextEntry(local2_2_mbf190022e27c8371.direction());
         if (local3_3_mbf190022e27c8371 != null) {
            return ComponentPath.path(this, ComponentPath.leaf(local3_3_mbf190022e27c8371));
         }

         this.setSelected(null);
         return null;
      } else if (!this.isFocused()) {
         E local3_6_mbf190022e27c8371 = this.getSelected();
         if (local3_6_mbf190022e27c8371 == null) {
            local3_6_mbf190022e27c8371 = this.nextEntry(arg0_mbf190022e27c8371.getVerticalDirectionForInitialFocus());
         }

         return local3_6_mbf190022e27c8371 == null ? null : ComponentPath.path(this, ComponentPath.leaf(local3_6_mbf190022e27c8371));
      } else {
         return null;
      }
   }

   @Override
   public void updateWidgetNarration(NarrationElementOutput arg0_m4e1b41b3e97836b1) {
      E local2_1_m4e1b41b3e97836b1 = this.getHovered();
      if (local2_1_m4e1b41b3e97836b1 != null) {
         this.narrateListElementPosition(arg0_m4e1b41b3e97836b1.nest(), local2_1_m4e1b41b3e97836b1);
         local2_1_m4e1b41b3e97836b1.updateNarration(arg0_m4e1b41b3e97836b1);
      } else {
         E local3_3_m4e1b41b3e97836b1 = this.getSelected();
         if (local3_3_m4e1b41b3e97836b1 != null) {
            this.narrateListElementPosition(arg0_m4e1b41b3e97836b1.nest(), local3_3_m4e1b41b3e97836b1);
            local3_3_m4e1b41b3e97836b1.updateNarration(arg0_m4e1b41b3e97836b1);
         }
      }

      if (this.isFocused()) {
         arg0_m4e1b41b3e97836b1.add(NarratedElementType.USAGE, USAGE_NARRATION);
      }
   }

   public ObjectSelectionList(
      Minecraft arg0_m9a391ba106ff0654, int arg1_m9a391ba106ff0654, int arg2_m9a391ba106ff0654, int arg3_m9a391ba106ff0654, int arg4_m9a391ba106ff0654
   ) {
      super(arg0_m9a391ba106ff0654, arg1_m9a391ba106ff0654, arg2_m9a391ba106ff0654, arg3_m9a391ba106ff0654, arg4_m9a391ba106ff0654);
   }

   @OnlyIn(Dist.CLIENT)
   public abstract static class Entry<E extends ObjectSelectionList.Entry<E>> extends AbstractSelectionList.Entry<E> implements NarrationSupplier {
      @Override
      public boolean mouseClicked(double arg0_m79ad4e8e1e26ad4e, double arg1_m79ad4e8e1e26ad4e, int arg2_m79ad4e8e1e26ad4e) {
         return true;
      }

      public abstract Component getNarration();

      @Override
      public void updateNarration(NarrationElementOutput arg0_ma7753ee8fa47be0c) {
         arg0_ma7753ee8fa47be0c.add(NarratedElementType.TITLE, this.getNarration());
      }
   }
}
