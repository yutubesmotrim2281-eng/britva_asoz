package net.minecraft.client.gui.components;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.navigation.ScreenAxis;
import net.minecraft.client.gui.navigation.ScreenDirection;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class ContainerObjectSelectionList<E extends ContainerObjectSelectionList.Entry<E>> extends AbstractSelectionList<E> {
   @Override
   protected boolean isSelectedItem(int arg0_m77f62dc746e21792) {
      return false;
   }

   @Override
   public void updateWidgetNarration(NarrationElementOutput arg0_m5c8e0a5abaa76cf1) {
      E local2_1_m5c8e0a5abaa76cf1 = this.getHovered();
      if (local2_1_m5c8e0a5abaa76cf1 != null) {
         local2_1_m5c8e0a5abaa76cf1.updateNarration(arg0_m5c8e0a5abaa76cf1.nest());
         this.narrateListElementPosition(arg0_m5c8e0a5abaa76cf1, local2_1_m5c8e0a5abaa76cf1);
      } else {
         E local3_3_m5c8e0a5abaa76cf1 = this.getFocused();
         if (local3_3_m5c8e0a5abaa76cf1 != null) {
            local3_3_m5c8e0a5abaa76cf1.updateNarration(arg0_m5c8e0a5abaa76cf1.nest());
            this.narrateListElementPosition(arg0_m5c8e0a5abaa76cf1, local3_3_m5c8e0a5abaa76cf1);
         }
      }

      arg0_m5c8e0a5abaa76cf1.add(NarratedElementType.USAGE, Component.translatable("narration.component_list.usage"));
   }

   public ContainerObjectSelectionList(
      Minecraft arg0_mefcfc8797b094d26, int arg1_mefcfc8797b094d26, int arg2_mefcfc8797b094d26, int arg3_mefcfc8797b094d26, int arg4_mefcfc8797b094d26
   ) {
      super(arg0_mefcfc8797b094d26, arg1_mefcfc8797b094d26, arg2_mefcfc8797b094d26, arg3_mefcfc8797b094d26, arg4_mefcfc8797b094d26);
   }

   public ContainerObjectSelectionList(
      Minecraft arg0_m40ea6bf207aa51c3,
      int arg1_m40ea6bf207aa51c3,
      int arg2_m40ea6bf207aa51c3,
      int arg3_m40ea6bf207aa51c3,
      int arg4_m40ea6bf207aa51c3,
      int arg5_m40ea6bf207aa51c3
   ) {
      super(arg0_m40ea6bf207aa51c3, arg1_m40ea6bf207aa51c3, arg2_m40ea6bf207aa51c3, arg3_m40ea6bf207aa51c3, arg4_m40ea6bf207aa51c3, arg5_m40ea6bf207aa51c3);
   }

   @Override
   public NarratableEntry.NarrationPriority narrationPriority() {
      return this.isFocused() ? NarratableEntry.NarrationPriority.FOCUSED : super.narrationPriority();
   }

   @Override
   public void setFocused(@Nullable GuiEventListener arg0_m313c7687e008706b) {
      if (this.getFocused() != arg0_m313c7687e008706b) {
         super.setFocused(arg0_m313c7687e008706b);
         if (arg0_m313c7687e008706b == null) {
            this.setSelected(null);
         }
      }
   }

   @Nullable
   @Override
   public ComponentPath nextFocusPath(FocusNavigationEvent arg0_m444b20a45d97dfeb) {
      if (this.getItemCount() == 0) {
         return null;
      } else if (!(arg0_m444b20a45d97dfeb instanceof FocusNavigationEvent.ArrowNavigation local2_2_m444b20a45d97dfeb)) {
         return super.nextFocusPath(arg0_m444b20a45d97dfeb);
      } else {
         E local3_5_m444b20a45d97dfeb = this.getFocused();
         if (local2_2_m444b20a45d97dfeb.direction().getAxis() == ScreenAxis.HORIZONTAL && local3_5_m444b20a45d97dfeb != null) {
            return ComponentPath.path(this, local3_5_m444b20a45d97dfeb.nextFocusPath(arg0_m444b20a45d97dfeb));
         }

         int local4_7_m444b20a45d97dfeb = -1;
         ScreenDirection local5_8_m444b20a45d97dfeb = local2_2_m444b20a45d97dfeb.direction();
         if (local3_5_m444b20a45d97dfeb != null) {
            local4_7_m444b20a45d97dfeb = local3_5_m444b20a45d97dfeb.children().indexOf(local3_5_m444b20a45d97dfeb.getFocused());
         }

         if (local4_7_m444b20a45d97dfeb == -1) {
            switch (local5_8_m444b20a45d97dfeb) {
               case LEFT:
                  local4_7_m444b20a45d97dfeb = Integer.MAX_VALUE;
                  local5_8_m444b20a45d97dfeb = ScreenDirection.DOWN;
                  break;
               case RIGHT:
                  local4_7_m444b20a45d97dfeb = 0;
                  local5_8_m444b20a45d97dfeb = ScreenDirection.DOWN;
                  break;
               default:
                  local4_7_m444b20a45d97dfeb = 0;
            }
         }

         E local6_14_m444b20a45d97dfeb = (E)local3_5_m444b20a45d97dfeb;

         ComponentPath local7_16_m444b20a45d97dfeb;
         do {
            local6_14_m444b20a45d97dfeb = this.nextEntry(
               local5_8_m444b20a45d97dfeb, arg0_m89f62342826747e8 -> !arg0_m89f62342826747e8.children().isEmpty(), local6_14_m444b20a45d97dfeb
            );
            if (local6_14_m444b20a45d97dfeb == null) {
               return null;
            }

            local7_16_m444b20a45d97dfeb = local6_14_m444b20a45d97dfeb.focusPathAtIndex(local2_2_m444b20a45d97dfeb, local4_7_m444b20a45d97dfeb);
         } while (local7_16_m444b20a45d97dfeb == null);

         return ComponentPath.path(this, local7_16_m444b20a45d97dfeb);
      }
   }

   @OnlyIn(Dist.CLIENT)
   public abstract static class Entry<E extends ContainerObjectSelectionList.Entry<E>> extends AbstractSelectionList.Entry<E> implements ContainerEventHandler {
      @Nullable
      private GuiEventListener focused;
      @Nullable
      private NarratableEntry lastNarratable;
      private boolean dragging;

      void updateNarration(NarrationElementOutput arg0_mc158e6b32007344c) {
         List<? extends NarratableEntry> local2_1_mc158e6b32007344c = this.narratables();
         Screen.NarratableSearchResult local3_2_mc158e6b32007344c = Screen.findNarratableWidget(local2_1_mc158e6b32007344c, this.lastNarratable);
         if (local3_2_mc158e6b32007344c != null) {
            if (local3_2_mc158e6b32007344c.priority.isTerminal()) {
               this.lastNarratable = local3_2_mc158e6b32007344c.entry;
            }

            if (local2_1_mc158e6b32007344c.size() > 1) {
               arg0_mc158e6b32007344c.add(
                  NarratedElementType.POSITION,
                  Component.translatable("narrator.position.object_list", local3_2_mc158e6b32007344c.index + 1, local2_1_mc158e6b32007344c.size())
               );
               if (local3_2_mc158e6b32007344c.priority == NarratableEntry.NarrationPriority.FOCUSED) {
                  arg0_mc158e6b32007344c.add(NarratedElementType.USAGE, Component.translatable("narration.component_list.usage"));
               }
            }

            local3_2_mc158e6b32007344c.entry.updateNarration(arg0_mc158e6b32007344c.nest());
         }
      }

      @Override
      public void setFocused(@Nullable GuiEventListener arg0_m0574650e7743c4c7) {
         if (this.focused != null) {
            this.focused.setFocused(false);
         }

         if (arg0_m0574650e7743c4c7 != null) {
            arg0_m0574650e7743c4c7.setFocused(true);
         }

         this.focused = arg0_m0574650e7743c4c7;
      }

      public abstract List<? extends NarratableEntry> narratables();

      @Override
      public boolean mouseClicked(double arg0_m85977a624e07081b, double arg1_m85977a624e07081b, int arg2_m85977a624e07081b) {
         return ContainerEventHandler.super.mouseClicked(arg0_m85977a624e07081b, arg1_m85977a624e07081b, arg2_m85977a624e07081b);
      }

      @Override
      public void setDragging(boolean arg0_mfaebde61c20956f9) {
         this.dragging = arg0_mfaebde61c20956f9;
      }

      @Nullable
      @Override
      public GuiEventListener getFocused() {
         return this.focused;
      }

      @Nullable
      @Override
      public ComponentPath nextFocusPath(FocusNavigationEvent arg0_m93be2918b88f2824) {
         if (arg0_m93be2918b88f2824 instanceof FocusNavigationEvent.ArrowNavigation local2_1_m93be2918b88f2824) {
            int local3_7_m93be2918b88f2824 = switch (local2_1_m93be2918b88f2824.direction()) {
               case LEFT -> -1;
               case RIGHT -> 1;
               case UP, DOWN -> 0;
            };
            if (local3_7_m93be2918b88f2824 == 0) {
               return null;
            }

            int local4_9_m93be2918b88f2824 = Mth.clamp(local3_7_m93be2918b88f2824 + this.children().indexOf(this.getFocused()), 0, this.children().size() - 1);

            for (int local5_10_m93be2918b88f2824 = local4_9_m93be2918b88f2824;
               local5_10_m93be2918b88f2824 >= 0 && local5_10_m93be2918b88f2824 < this.children().size();
               local5_10_m93be2918b88f2824 += local3_7_m93be2918b88f2824
            ) {
               GuiEventListener local6_11_m93be2918b88f2824 = this.children().get(local5_10_m93be2918b88f2824);
               ComponentPath local7_12_m93be2918b88f2824 = local6_11_m93be2918b88f2824.nextFocusPath(arg0_m93be2918b88f2824);
               if (local7_12_m93be2918b88f2824 != null) {
                  return ComponentPath.path(this, local7_12_m93be2918b88f2824);
               }
            }
         }

         return ContainerEventHandler.super.nextFocusPath(arg0_m93be2918b88f2824);
      }

      @Override
      public boolean isDragging() {
         return this.dragging;
      }

      @Nullable
      public ComponentPath focusPathAtIndex(FocusNavigationEvent arg0_m8ae00a47a99a5b70, int arg1_m8ae00a47a99a5b70) {
         if (this.children().isEmpty()) {
            return null;
         }

         ComponentPath local3_2_m8ae00a47a99a5b70 = this.children()
            .get(Math.min(arg1_m8ae00a47a99a5b70, this.children().size() - 1))
            .nextFocusPath(arg0_m8ae00a47a99a5b70);
         return ComponentPath.path(this, local3_2_m8ae00a47a99a5b70);
      }
   }
}
