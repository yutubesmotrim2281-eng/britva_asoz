package net.minecraft.client.gui.components;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class OptionsList extends ContainerObjectSelectionList<OptionsList.Entry> {
   private static final int BIG_BUTTON_WIDTH = 310;
   private static final int DEFAULT_ITEM_HEIGHT = 25;
   private final OptionsSubScreen screen;

   public void applyUnsavedChanges() {
      for (OptionsList.Entry local2_2_m72e19721951831af : this.children()) {
         if (local2_2_m72e19721951831af instanceof OptionsList.OptionEntry local3_3_m72e19721951831af) {
            for (AbstractWidget local5_5_m72e19721951831af : local3_3_m72e19721951831af.options.values()) {
               if (local5_5_m72e19721951831af instanceof OptionInstance.OptionInstanceSliderButton<?> local6_6_m72e19721951831af) {
                  local6_6_m72e19721951831af.applyUnsavedValue();
               }
            }
         }
      }
   }

   @Override
   public int getRowWidth() {
      return 310;
   }

   public void addSmall(OptionInstance<?>... arg0_m0e2f90693dbdedc7) {
      for (int local2_1_m0e2f90693dbdedc7 = 0; local2_1_m0e2f90693dbdedc7 < arg0_m0e2f90693dbdedc7.length; local2_1_m0e2f90693dbdedc7 += 2) {
         OptionInstance<?> local3_4_m0e2f90693dbdedc7 = local2_1_m0e2f90693dbdedc7 < arg0_m0e2f90693dbdedc7.length - 1
            ? arg0_m0e2f90693dbdedc7[local2_1_m0e2f90693dbdedc7 + 1]
            : null;
         this.addEntry(
            OptionsList.OptionEntry.small(this.minecraft.options, arg0_m0e2f90693dbdedc7[local2_1_m0e2f90693dbdedc7], local3_4_m0e2f90693dbdedc7, this.screen)
         );
      }
   }

   public void addSmall(AbstractWidget arg0_m9e9a5a3698a831dd, @Nullable AbstractWidget arg1_m9e9a5a3698a831dd) {
      this.addEntry(OptionsList.Entry.small(arg0_m9e9a5a3698a831dd, arg1_m9e9a5a3698a831dd, this.screen));
   }

   public OptionsList(Minecraft arg0_m2529af5cc225d6d2, int arg1_m2529af5cc225d6d2, OptionsSubScreen arg2_m2529af5cc225d6d2) {
      super(
         arg0_m2529af5cc225d6d2, arg1_m2529af5cc225d6d2, arg2_m2529af5cc225d6d2.layout.getContentHeight(), arg2_m2529af5cc225d6d2.layout.getHeaderHeight(), 25
      );
      this.centerListVertically = false;
      this.screen = arg2_m2529af5cc225d6d2;
   }

   public void addBig(OptionInstance<?> arg0_m3881d25cce4cdfc7) {
      this.addEntry(OptionsList.OptionEntry.big(this.minecraft.options, arg0_m3881d25cce4cdfc7, this.screen));
   }

   @Nullable
   public AbstractWidget findOption(OptionInstance<?> arg0_me06df48e5a8cc5b4) {
      for (OptionsList.Entry local3_2_me06df48e5a8cc5b4 : this.children()) {
         if (local3_2_me06df48e5a8cc5b4 instanceof OptionsList.OptionEntry local4_3_me06df48e5a8cc5b4) {
            AbstractWidget local5_4_me06df48e5a8cc5b4 = local4_3_me06df48e5a8cc5b4.options.get(arg0_me06df48e5a8cc5b4);
            if (local5_4_me06df48e5a8cc5b4 != null) {
               return local5_4_me06df48e5a8cc5b4;
            }
         }
      }

      return null;
   }

   public Optional<GuiEventListener> getMouseOver(double arg0_md2aa3ea75e819a59, double arg1_md2aa3ea75e819a59) {
      for (OptionsList.Entry local6_2_md2aa3ea75e819a59 : this.children()) {
         for (GuiEventListener local8_4_md2aa3ea75e819a59 : local6_2_md2aa3ea75e819a59.children()) {
            if (local8_4_md2aa3ea75e819a59.isMouseOver(arg0_md2aa3ea75e819a59, arg1_md2aa3ea75e819a59)) {
               return Optional.of(local8_4_md2aa3ea75e819a59);
            }
         }
      }

      return Optional.empty();
   }

   public void addSmall(List<AbstractWidget> arg0_mcf34235f24d13971) {
      for (int local2_1_mcf34235f24d13971 = 0; local2_1_mcf34235f24d13971 < arg0_mcf34235f24d13971.size(); local2_1_mcf34235f24d13971 += 2) {
         this.addSmall(
            arg0_mcf34235f24d13971.get(local2_1_mcf34235f24d13971),
            local2_1_mcf34235f24d13971 < arg0_mcf34235f24d13971.size() - 1 ? arg0_mcf34235f24d13971.get(local2_1_mcf34235f24d13971 + 1) : null
         );
      }
   }

   @OnlyIn(Dist.CLIENT)
   protected static class Entry extends ContainerObjectSelectionList.Entry<OptionsList.Entry> {
      private final List<AbstractWidget> children;
      private final Screen screen;
      private static final int X_OFFSET = 160;

      Entry(List<AbstractWidget> arg0_mabb47f337b7a023c, Screen arg1_mabb47f337b7a023c) {
         this.children = ImmutableList.copyOf(arg0_mabb47f337b7a023c);
         this.screen = arg1_mabb47f337b7a023c;
      }

      @Override
      public void render(
         GuiGraphics arg0_mb0b3f57afa9a2a50,
         int arg1_mb0b3f57afa9a2a50,
         int arg2_mb0b3f57afa9a2a50,
         int arg3_mb0b3f57afa9a2a50,
         int arg4_mb0b3f57afa9a2a50,
         int arg5_mb0b3f57afa9a2a50,
         int arg6_mb0b3f57afa9a2a50,
         int arg7_mb0b3f57afa9a2a50,
         boolean arg8_mb0b3f57afa9a2a50,
         float arg9_mb0b3f57afa9a2a50
      ) {
         int local11_1_mb0b3f57afa9a2a50 = 0;
         int local12_2_mb0b3f57afa9a2a50 = this.screen.width / 2 - 155;

         for (AbstractWidget local14_4_mb0b3f57afa9a2a50 : this.children) {
            local14_4_mb0b3f57afa9a2a50.setPosition(local12_2_mb0b3f57afa9a2a50 + local11_1_mb0b3f57afa9a2a50, arg2_mb0b3f57afa9a2a50);
            local14_4_mb0b3f57afa9a2a50.render(arg0_mb0b3f57afa9a2a50, arg6_mb0b3f57afa9a2a50, arg7_mb0b3f57afa9a2a50, arg9_mb0b3f57afa9a2a50);
            local11_1_mb0b3f57afa9a2a50 += 160;
         }
      }

      @Override
      public List<? extends NarratableEntry> narratables() {
         return this.children;
      }

      @Override
      public List<? extends GuiEventListener> children() {
         return this.children;
      }

      public static OptionsList.Entry small(
         AbstractWidget arg0_ma5b1bf620abdf883, @Nullable AbstractWidget arg1_ma5b1bf620abdf883, Screen arg2_ma5b1bf620abdf883
      ) {
         return arg1_ma5b1bf620abdf883 == null
            ? new OptionsList.Entry(ImmutableList.of(arg0_ma5b1bf620abdf883), arg2_ma5b1bf620abdf883)
            : new OptionsList.Entry(ImmutableList.of(arg0_ma5b1bf620abdf883, arg1_ma5b1bf620abdf883), arg2_ma5b1bf620abdf883);
      }

      public static OptionsList.Entry big(List<AbstractWidget> arg0_m0e04d183c0c8e1f1, Screen arg1_m0e04d183c0c8e1f1) {
         return new OptionsList.Entry(arg0_m0e04d183c0c8e1f1, arg1_m0e04d183c0c8e1f1);
      }
   }

   @OnlyIn(Dist.CLIENT)
   protected static class OptionEntry extends OptionsList.Entry {
      final Map<OptionInstance<?>, AbstractWidget> options;

      public static OptionsList.OptionEntry small(Options var0, OptionInstance<?> var1, @Nullable OptionInstance<?> var2, OptionsSubScreen var3) {
         AbstractWidget var4 = var1.createButton(var0);
         return var2 == null
            ? new OptionsList.OptionEntry(ImmutableMap.of(var1, var4), var3)
            : new OptionsList.OptionEntry(ImmutableMap.of(var1, var4, var2, var2.createButton(var0)), var3);
      }

      private OptionEntry(Map<OptionInstance<?>, AbstractWidget> var1, OptionsSubScreen var2) {
         super(ImmutableList.copyOf(var1.values()), var2);
         this.options = var1;
      }

      public static OptionsList.OptionEntry big(Options var0, OptionInstance<?> var1, OptionsSubScreen var2) {
         return new OptionsList.OptionEntry(ImmutableMap.of(var1, var1.createButton(var0, 0, 0, 310)), var2);
      }
   }
}
