package net.minecraft.client.gui.components;

import com.google.common.collect.ImmutableList;
import java.util.Collection;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import sg.CycleButtonDropdown;
import sg.UiStyleMath;
import sg.VanillaUiSkinRenderer;

@OnlyIn(Dist.CLIENT)
public class CycleButton<T> extends AbstractButton {
   public static final BooleanSupplier DEFAULT_ALT_LIST_SELECTOR = Screen::hasAltDown;
   private static final List<Boolean> BOOLEAN_OPTIONS = ImmutableList.of(Boolean.TRUE, Boolean.FALSE);
   private final Component name;
   private int index;
   private T value;
   private final CycleButton.ValueListSupplier<T> values;
   private final Function<T, Component> valueStringifier;
   private final Function<CycleButton<T>, MutableComponent> narrationProvider;
   private final CycleButton.OnValueChange<T> onValueChange;
   private final boolean displayOnlyValue;
   private final OptionInstance.TooltipSupplier<T> tooltipSupplier;

   private void cycleValue(int arg0_mb2fa14740dde9178) {
      List<T> local2_1_mb2fa14740dde9178 = this.values.getSelectedList();
      this.index = Mth.positiveModulo(this.index + arg0_mb2fa14740dde9178, local2_1_mb2fa14740dde9178.size());
      T local3_2_mb2fa14740dde9178 = local2_1_mb2fa14740dde9178.get(this.index);
      this.updateValue(local3_2_mb2fa14740dde9178);
      this.onValueChange.onValueChange(this, local3_2_mb2fa14740dde9178);
   }

   public void setValue(T arg0_mc41d261ccd549729) {
      List<T> local2_1_mc41d261ccd549729 = this.values.getSelectedList();
      int local3_2_mc41d261ccd549729 = local2_1_mc41d261ccd549729.indexOf(arg0_mc41d261ccd549729);
      if (local3_2_mc41d261ccd549729 != -1) {
         this.index = local3_2_mc41d261ccd549729;
      }

      this.updateValue(arg0_mc41d261ccd549729);
   }

   public static <T> CycleButton.Builder<T> builder(Function<T, Component> arg0_m645310f7e01945f8) {
      return new CycleButton.Builder<>(arg0_m645310f7e01945f8);
   }

   @Override
   public void renderString(GuiGraphics arg0_m205eb924b1b582aa, Font arg1_m205eb924b1b582aa, int arg2_m205eb924b1b582aa) {
      if (sg.VanillaUiSkinRenderer.isActive() && this.britvaRow != 0) {
         if (this.value instanceof Boolean local4_1_m205eb924b1b582aa) {
            sg.VanillaUiSkinRenderer.drawToggleRow(this, this.name, local4_1_m205eb924b1b582aa);
         } else {
            sg.VanillaUiSkinRenderer.drawValueRow(this, this.name, this.valueStringifier.apply(this.value));
         }
      } else if (sg.VanillaUiSkinRenderer.isActive() && !this.displayOnlyValue && this.width >= 90) {
         sg.VanillaUiSkinRenderer.drawLabelValue(
            this.name,
            this.valueStringifier.apply(this.value),
            this.getX(),
            this.getY(),
            this.width,
            this.height,
            sg.UiStyleMath.scaleAlpha(-3551014, this.alpha),
            arg2_m205eb924b1b582aa
         );
      } else {
         super.renderString(arg0_m205eb924b1b582aa, arg1_m205eb924b1b582aa, arg2_m205eb924b1b582aa);
      }
   }

   public static CycleButton.Builder<Boolean> onOffBuilder(boolean arg0_m936def521462cb1e) {
      return onOffBuilder().withInitialValue(arg0_m936def521462cb1e);
   }

   private void updateValue(T arg0_m98086a1221d7a249) {
      Component local2_1_m98086a1221d7a249 = this.createLabelForValue(arg0_m98086a1221d7a249);
      this.setMessage(local2_1_m98086a1221d7a249);
      this.value = arg0_m98086a1221d7a249;
      this.updateTooltip();
   }

   public Component britvaLabel(T arg0_mc0f8c7aaa18e7ed4) {
      return this.valueStringifier.apply(arg0_mc0f8c7aaa18e7ed4);
   }

   @Override
   public boolean mouseScrolled(double arg0_ma7690b7da92a8a52, double arg1_ma7690b7da92a8a52, double arg2_ma7690b7da92a8a52, double arg3_ma7690b7da92a8a52) {
      if (arg3_ma7690b7da92a8a52 > 0.0) {
         this.cycleValue(-1);
      } else if (arg3_ma7690b7da92a8a52 < 0.0) {
         this.cycleValue(1);
      }

      return true;
   }

   public static CycleButton.Builder<Boolean> booleanBuilder(Component arg0_m8cd52402aa299107, Component arg1_m8cd52402aa299107) {
      return new CycleButton.Builder<Boolean>(arg2_m9a3fa37c41f49bb3 -> arg2_m9a3fa37c41f49bb3 ? arg0_m8cd52402aa299107 : arg1_m8cd52402aa299107)
         .withValues(BOOLEAN_OPTIONS);
   }

   public MutableComponent createDefaultNarrationMessage() {
      return wrapDefaultNarrationMessage(this.displayOnlyValue ? this.createFullName(this.value) : this.getMessage());
   }

   public static CycleButton.Builder<Boolean> onOffBuilder() {
      return new CycleButton.Builder<Boolean>(arg0_m2ecb4fcaab0f2427 -> arg0_m2ecb4fcaab0f2427 ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF)
         .withValues(BOOLEAN_OPTIONS);
   }

   CycleButton(
      int arg0_m00ccecf685e95153,
      int arg1_m00ccecf685e95153,
      int arg2_m00ccecf685e95153,
      int arg3_m00ccecf685e95153,
      Component arg4_m00ccecf685e95153,
      Component arg5_m00ccecf685e95153,
      int arg6_m00ccecf685e95153,
      T arg7_m00ccecf685e95153,
      CycleButton.ValueListSupplier<T> arg8_m00ccecf685e95153,
      Function<T, Component> arg9_m00ccecf685e95153,
      Function<CycleButton<T>, MutableComponent> arg10_m00ccecf685e95153,
      CycleButton.OnValueChange<T> arg11_m00ccecf685e95153,
      OptionInstance.TooltipSupplier<T> arg12_m00ccecf685e95153,
      boolean arg13_m00ccecf685e95153
   ) {
      super(arg0_m00ccecf685e95153, arg1_m00ccecf685e95153, arg2_m00ccecf685e95153, arg3_m00ccecf685e95153, arg4_m00ccecf685e95153);
      this.name = arg5_m00ccecf685e95153;
      this.index = arg6_m00ccecf685e95153;
      this.value = arg7_m00ccecf685e95153;
      this.values = arg8_m00ccecf685e95153;
      this.valueStringifier = arg9_m00ccecf685e95153;
      this.narrationProvider = arg10_m00ccecf685e95153;
      this.onValueChange = arg11_m00ccecf685e95153;
      this.displayOnlyValue = arg13_m00ccecf685e95153;
      this.tooltipSupplier = arg12_m00ccecf685e95153;
      this.updateTooltip();
   }

   private MutableComponent createFullName(T arg0_m79b6ca79bd5e3a92) {
      return CommonComponents.optionNameValue(this.name, this.valueStringifier.apply(arg0_m79b6ca79bd5e3a92));
   }

   @Override
   protected MutableComponent createNarrationMessage() {
      return this.narrationProvider.apply(this);
   }

   public T getValue() {
      return this.value;
   }

   @Override
   public void onPress() {
      if (this.britvaRow == 0 || this.value instanceof Boolean || !sg.CycleButtonDropdown.queue(this)) {
         if (Screen.hasShiftDown()) {
            this.cycleValue(-1);
         } else {
            this.cycleValue(1);
         }
      }
   }

   private Component createLabelForValue(T arg0_m4383c70535d85206) {
      return this.displayOnlyValue ? this.valueStringifier.apply(arg0_m4383c70535d85206) : this.createFullName(arg0_m4383c70535d85206);
   }

   private void updateTooltip() {
      this.setTooltip(this.tooltipSupplier.apply(this.value));
   }

   private T getCycledValue(int arg0_m76772886c97e3bf5) {
      List<T> local2_1_m76772886c97e3bf5 = this.values.getSelectedList();
      return local2_1_m76772886c97e3bf5.get(Mth.positiveModulo(this.index + arg0_m76772886c97e3bf5, local2_1_m76772886c97e3bf5.size()));
   }

   public List<T> britvaValues() {
      return this.values.getSelectedList();
   }

   public void britvaChoose(T arg0_m7d8b62bac8231124) {
      this.setValue(arg0_m7d8b62bac8231124);
      this.onValueChange.onValueChange(this, arg0_m7d8b62bac8231124);
   }

   @Override
   public void updateWidgetNarration(NarrationElementOutput arg0_mddcf0df3195d648d) {
      arg0_mddcf0df3195d648d.add(NarratedElementType.TITLE, this.createNarrationMessage());
      if (this.active) {
         T local2_1_mddcf0df3195d648d = this.getCycledValue(1);
         Component local3_2_mddcf0df3195d648d = this.createLabelForValue(local2_1_mddcf0df3195d648d);
         if (this.isFocused()) {
            arg0_mddcf0df3195d648d.add(NarratedElementType.USAGE, Component.translatable("narration.cycle_button.usage.focused", local3_2_mddcf0df3195d648d));
         } else {
            arg0_mddcf0df3195d648d.add(NarratedElementType.USAGE, Component.translatable("narration.cycle_button.usage.hovered", local3_2_mddcf0df3195d648d));
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class Builder<T> {
      private int initialIndex;
      @Nullable
      private T initialValue;
      private final Function<T, Component> valueStringifier;
      private OptionInstance.TooltipSupplier<T> tooltipSupplier = arg0_m06a1584fee8890c0 -> null;
      private Function<CycleButton<T>, MutableComponent> narrationProvider = CycleButton::createDefaultNarrationMessage;
      private CycleButton.ValueListSupplier<T> values = CycleButton.ValueListSupplier.create(ImmutableList.of());
      private boolean displayOnlyValue;

      public CycleButton<T> create(
         int arg0_mb39a77e61475820b,
         int arg1_mb39a77e61475820b,
         int arg2_mb39a77e61475820b,
         int arg3_mb39a77e61475820b,
         Component arg4_mb39a77e61475820b,
         CycleButton.OnValueChange<T> arg5_mb39a77e61475820b
      ) {
         List<T> local7_1_mb39a77e61475820b = this.values.getDefaultList();
         if (local7_1_mb39a77e61475820b.isEmpty()) {
            throw new IllegalStateException("No values for cycle button");
         }

         T local8_5_mb39a77e61475820b = this.initialValue != null ? this.initialValue : local7_1_mb39a77e61475820b.get(this.initialIndex);
         Component local9_6_mb39a77e61475820b = this.valueStringifier.apply(local8_5_mb39a77e61475820b);
         Component local10_9_mb39a77e61475820b = this.displayOnlyValue
            ? local9_6_mb39a77e61475820b
            : CommonComponents.optionNameValue(arg4_mb39a77e61475820b, local9_6_mb39a77e61475820b);
         return new CycleButton<>(
            arg0_mb39a77e61475820b,
            arg1_mb39a77e61475820b,
            arg2_mb39a77e61475820b,
            arg3_mb39a77e61475820b,
            local10_9_mb39a77e61475820b,
            arg4_mb39a77e61475820b,
            this.initialIndex,
            local8_5_mb39a77e61475820b,
            this.values,
            this.valueStringifier,
            this.narrationProvider,
            arg5_mb39a77e61475820b,
            this.tooltipSupplier,
            this.displayOnlyValue
         );
      }

      public CycleButton.Builder<T> withTooltip(OptionInstance.TooltipSupplier<T> arg0_mea7ad0aa5cc485d1) {
         this.tooltipSupplier = arg0_mea7ad0aa5cc485d1;
         return this;
      }

      @SafeVarargs
      public final CycleButton.Builder<T> withValues(T... arg0_mfaa1dac22010ed7d) {
         return this.withValues(ImmutableList.copyOf(arg0_mfaa1dac22010ed7d));
      }

      public CycleButton.Builder<T> displayOnlyValue() {
         this.displayOnlyValue = true;
         return this;
      }

      public CycleButton<T> create(Component arg0_m79aa10678391d457, CycleButton.OnValueChange<T> arg1_m79aa10678391d457) {
         return this.create(0, 0, 150, 20, arg0_m79aa10678391d457, arg1_m79aa10678391d457);
      }

      public CycleButton.Builder<T> withValues(BooleanSupplier arg0_md18449145d6ae095, List<T> arg1_md18449145d6ae095, List<T> arg2_md18449145d6ae095) {
         return this.withValues(CycleButton.ValueListSupplier.create(arg0_md18449145d6ae095, arg1_md18449145d6ae095, arg2_md18449145d6ae095));
      }

      public CycleButton.Builder<T> withCustomNarration(Function<CycleButton<T>, MutableComponent> arg0_mb66517b3111540ae) {
         this.narrationProvider = arg0_mb66517b3111540ae;
         return this;
      }

      public CycleButton<T> create(
         int arg0_m14fea6078d83a7d5, int arg1_m14fea6078d83a7d5, int arg2_m14fea6078d83a7d5, int arg3_m14fea6078d83a7d5, Component arg4_m14fea6078d83a7d5
      ) {
         return this.create(
            arg0_m14fea6078d83a7d5,
            arg1_m14fea6078d83a7d5,
            arg2_m14fea6078d83a7d5,
            arg3_m14fea6078d83a7d5,
            arg4_m14fea6078d83a7d5,
            (arg0_m8eb866148363d38e, arg1_m8eb866148363d38e) -> {}
         );
      }

      public CycleButton.Builder<T> withValues(List<T> arg0_me23618a5d7cb0ccc, List<T> arg1_me23618a5d7cb0ccc) {
         return this.withValues(CycleButton.ValueListSupplier.create(CycleButton.DEFAULT_ALT_LIST_SELECTOR, arg0_me23618a5d7cb0ccc, arg1_me23618a5d7cb0ccc));
      }

      public CycleButton.Builder<T> withValues(Collection<T> arg0_m80954e7cb51b11ea) {
         return this.withValues(CycleButton.ValueListSupplier.create(arg0_m80954e7cb51b11ea));
      }

      public Builder(Function<T, Component> arg0_m259906b6a31d7535) {
         this.valueStringifier = arg0_m259906b6a31d7535;
      }

      public CycleButton.Builder<T> withValues(CycleButton.ValueListSupplier<T> arg0_m8ca731ce118cda2a) {
         this.values = arg0_m8ca731ce118cda2a;
         return this;
      }

      public CycleButton.Builder<T> withInitialValue(T arg0_m4559c7594d8e5e79) {
         this.initialValue = arg0_m4559c7594d8e5e79;
         int local2_1_m4559c7594d8e5e79 = this.values.getDefaultList().indexOf(arg0_m4559c7594d8e5e79);
         if (local2_1_m4559c7594d8e5e79 != -1) {
            this.initialIndex = local2_1_m4559c7594d8e5e79;
         }

         return this;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public interface OnValueChange<T> {
      void onValueChange(CycleButton<T> var1, T var2);
   }

   @OnlyIn(Dist.CLIENT)
   public interface ValueListSupplier<T> {
      List<T> getSelectedList();

      static <T> CycleButton.ValueListSupplier<T> create(final BooleanSupplier var0, List<T> var1, List<T> var2) {
         final com.google.common.collect.ImmutableList<T> var3 = ImmutableList.copyOf(var1);
         final com.google.common.collect.ImmutableList<T> var4 = ImmutableList.copyOf(var2);
         return new CycleButton.ValueListSupplier<T>() {
            @Override
            public List<T> getDefaultList() {
               return var3;
            }

            @Override
            public List<T> getSelectedList() {
               return var0.getAsBoolean() ? var4 : var3;
            }
         };
      }

      List<T> getDefaultList();

      static <T> CycleButton.ValueListSupplier<T> create(Collection<T> var0) {
         final com.google.common.collect.ImmutableList<T> var1 = ImmutableList.copyOf(var0);
         return new CycleButton.ValueListSupplier<T>() {
            @Override
            public List<T> getDefaultList() {
               return var1;
            }

            @Override
            public List<T> getSelectedList() {
               return var1;
            }
         };
      }
   }
}
