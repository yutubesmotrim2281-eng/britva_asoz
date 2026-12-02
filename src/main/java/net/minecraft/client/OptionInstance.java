package net.minecraft.client;

import com.google.common.collect.ImmutableList;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleFunction;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import java.util.function.ToDoubleFunction;
import java.util.function.ToIntFunction;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractOptionSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.OptionEnum;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public final class OptionInstance<T> {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final OptionInstance.Enum<Boolean> BOOLEAN_VALUES = new OptionInstance.Enum<>(ImmutableList.of(Boolean.TRUE, Boolean.FALSE), Codec.BOOL);
   public static final OptionInstance.CaptionBasedToString<Boolean> BOOLEAN_TO_STRING = (arg0_m5be44c07d0ae21ca, arg1_m5be44c07d0ae21ca) -> arg1_m5be44c07d0ae21ca
      ? CommonComponents.OPTION_ON
      : CommonComponents.OPTION_OFF;
   private final OptionInstance.TooltipSupplier<T> tooltip;
   final Function<T, Component> toString;
   private final OptionInstance.ValueSet<T> values;
   private final Codec<T> codec;
   private final T initialValue;
   private final Consumer<T> onValueUpdate;
   final Component caption;
   T value;

   public static <T> OptionInstance.TooltipSupplier<T> noTooltip() {
      return arg0_ma9333a4869369d4a -> null;
   }

   public static <T extends OptionEnum> OptionInstance.CaptionBasedToString<T> forOptionEnum() {
      return (arg0_mf39812dcaa1efebc, arg1_mf39812dcaa1efebc) -> arg1_mf39812dcaa1efebc.getCaption();
   }

   public T get() {
      return this.value;
   }

   public static OptionInstance<Boolean> createBoolean(
      String arg0_m12f49aa1237c164f,
      OptionInstance.TooltipSupplier<Boolean> arg1_m12f49aa1237c164f,
      OptionInstance.CaptionBasedToString<Boolean> arg2_m12f49aa1237c164f,
      boolean arg3_m12f49aa1237c164f,
      Consumer<Boolean> arg4_m12f49aa1237c164f
   ) {
      return new OptionInstance<>(
         arg0_m12f49aa1237c164f, arg1_m12f49aa1237c164f, arg2_m12f49aa1237c164f, BOOLEAN_VALUES, arg3_m12f49aa1237c164f, arg4_m12f49aa1237c164f
      );
   }

   @Override
   public String toString() {
      return this.caption.getString();
   }

   public static OptionInstance<Boolean> createBoolean(
      String arg0_m84dfc34814cd818b,
      OptionInstance.TooltipSupplier<Boolean> arg1_m84dfc34814cd818b,
      boolean arg2_m84dfc34814cd818b,
      Consumer<Boolean> arg3_m84dfc34814cd818b
   ) {
      return createBoolean(arg0_m84dfc34814cd818b, arg1_m84dfc34814cd818b, BOOLEAN_TO_STRING, arg2_m84dfc34814cd818b, arg3_m84dfc34814cd818b);
   }

   public void set(T arg0_m630d97063e784648) {
      T local2_1_m630d97063e784648 = this.values.validateValue(arg0_m630d97063e784648).orElseGet(() -> {
         LOGGER.error("Illegal option value " + arg0_m630d97063e784648 + " for " + this.caption);
         return this.initialValue;
      });
      if (!Minecraft.getInstance().isRunning()) {
         this.value = local2_1_m630d97063e784648;
      } else if (!Objects.equals(this.value, local2_1_m630d97063e784648)) {
         this.value = local2_1_m630d97063e784648;
         this.onValueUpdate.accept(this.value);
      }
   }

   public AbstractWidget createButton(
      Options arg0_m51526e45f2a29d3e, int arg1_m51526e45f2a29d3e, int arg2_m51526e45f2a29d3e, int arg3_m51526e45f2a29d3e, Consumer<T> arg4_m51526e45f2a29d3e
   ) {
      return this.values
         .createButton(this.tooltip, arg0_m51526e45f2a29d3e, arg1_m51526e45f2a29d3e, arg2_m51526e45f2a29d3e, arg3_m51526e45f2a29d3e, arg4_m51526e45f2a29d3e)
         .apply(this);
   }

   public static OptionInstance<Boolean> createBoolean(String arg0_m9eb28a0ea16572cc, boolean arg1_m9eb28a0ea16572cc) {
      return createBoolean(arg0_m9eb28a0ea16572cc, noTooltip(), arg1_m9eb28a0ea16572cc, arg0_m10d6752a3640dc5d -> {});
   }

   public Codec<T> codec() {
      return this.codec;
   }

   public static OptionInstance<Boolean> createBoolean(String arg0_mc60e4bc393b71c4b, boolean arg1_mc60e4bc393b71c4b, Consumer<Boolean> arg2_mc60e4bc393b71c4b) {
      return createBoolean(arg0_mc60e4bc393b71c4b, noTooltip(), arg1_mc60e4bc393b71c4b, arg2_mc60e4bc393b71c4b);
   }

   public OptionInstance.ValueSet<T> values() {
      return this.values;
   }

   public static <T> OptionInstance.TooltipSupplier<T> cachedConstantTooltip(Component arg0_m4169cedc4828621b) {
      return arg1_mfafbd7e062129bac -> Tooltip.create(arg0_m4169cedc4828621b);
   }

   public AbstractWidget createButton(Options arg0_m8278d88d1b360e3c, int arg1_m8278d88d1b360e3c, int arg2_m8278d88d1b360e3c, int arg3_m8278d88d1b360e3c) {
      return this.createButton(arg0_m8278d88d1b360e3c, arg1_m8278d88d1b360e3c, arg2_m8278d88d1b360e3c, arg3_m8278d88d1b360e3c, arg0_mf458fc71d6626613 -> {});
   }

   public OptionInstance(
      String arg0_m5ca7ed1e24dbef77,
      OptionInstance.TooltipSupplier<T> arg1_m5ca7ed1e24dbef77,
      OptionInstance.CaptionBasedToString<T> arg2_m5ca7ed1e24dbef77,
      OptionInstance.ValueSet<T> arg3_m5ca7ed1e24dbef77,
      T arg4_m5ca7ed1e24dbef77,
      Consumer<T> arg5_m5ca7ed1e24dbef77
   ) {
      this(
         arg0_m5ca7ed1e24dbef77,
         arg1_m5ca7ed1e24dbef77,
         arg2_m5ca7ed1e24dbef77,
         arg3_m5ca7ed1e24dbef77,
         arg3_m5ca7ed1e24dbef77.codec(),
         arg4_m5ca7ed1e24dbef77,
         arg5_m5ca7ed1e24dbef77
      );
   }

   public static OptionInstance<Boolean> createBoolean(
      String arg0_m5b98e4f62d3e8aa3, OptionInstance.TooltipSupplier<Boolean> arg1_m5b98e4f62d3e8aa3, boolean arg2_m5b98e4f62d3e8aa3
   ) {
      return createBoolean(arg0_m5b98e4f62d3e8aa3, arg1_m5b98e4f62d3e8aa3, arg2_m5b98e4f62d3e8aa3, arg0_me0975bd9aa7db6ae -> {});
   }

   public AbstractWidget createButton(Options arg0_m4f033400ba9ce9a5) {
      return this.createButton(arg0_m4f033400ba9ce9a5, 0, 0, 150);
   }

   public OptionInstance(
      String arg0_md9aef08758a1dcbd,
      OptionInstance.TooltipSupplier<T> arg1_md9aef08758a1dcbd,
      OptionInstance.CaptionBasedToString<T> arg2_md9aef08758a1dcbd,
      OptionInstance.ValueSet<T> arg3_md9aef08758a1dcbd,
      Codec<T> arg4_md9aef08758a1dcbd,
      T arg5_md9aef08758a1dcbd,
      Consumer<T> arg6_md9aef08758a1dcbd
   ) {
      this.caption = Component.translatable(arg0_md9aef08758a1dcbd);
      this.tooltip = arg1_md9aef08758a1dcbd;
      this.toString = arg1_mfad992b56bd253d3 -> arg2_md9aef08758a1dcbd.toString(this.caption, arg1_mfad992b56bd253d3);
      this.values = arg3_md9aef08758a1dcbd;
      this.codec = arg4_md9aef08758a1dcbd;
      this.initialValue = arg5_md9aef08758a1dcbd;
      this.onValueUpdate = arg6_md9aef08758a1dcbd;
      this.value = this.initialValue;
   }

   @OnlyIn(Dist.CLIENT)
   public record AltEnum<T>(
      List<T> values, List<T> altValues, BooleanSupplier altCondition, OptionInstance.CycleableValueSet.ValueSetter<T> valueSetter, Codec<T> codec
   ) implements OptionInstance.CycleableValueSet<T> {
      @Override
      public CycleButton.ValueListSupplier<T> valueListSupplier() {
         return CycleButton.ValueListSupplier.create(this.altCondition, this.values, this.altValues);
      }

      @Override
      public Optional<T> validateValue(T var1) {
         return (this.altCondition.getAsBoolean() ? this.altValues : this.values).contains(var1) ? Optional.of((T)var1) : Optional.empty();
      }
   }

   @OnlyIn(Dist.CLIENT)
   public interface CaptionBasedToString<T> {
      Component toString(Component var1, T var2);
   }

   @OnlyIn(Dist.CLIENT)
   public record ClampingLazyMaxIntRange(int minInclusive, IntSupplier maxSupplier, int encodableMaxInclusive)
      implements OptionInstance.IntRangeBase,
      OptionInstance.SliderableOrCyclableValueSet<Integer> {
      @Override
      public boolean createCycleButton() {
         return true;
      }

      public Optional<Integer> validateValue(Integer arg0_m04e7072b0c31e61f) {
         return Optional.of(Mth.clamp(arg0_m04e7072b0c31e61f, this.minInclusive(), this.maxInclusive()));
      }

      @Override
      public Codec<Integer> codec() {
         return Codec.INT
            .validate(
               arg0_mce9a643e9f245f26 -> {
                  int local2_1_mce9a643e9f245f26 = this.encodableMaxInclusive + 1;
                  return arg0_mce9a643e9f245f26.compareTo(this.minInclusive) >= 0 && arg0_mce9a643e9f245f26.compareTo(local2_1_mce9a643e9f245f26) <= 0
                     ? DataResult.success(arg0_mce9a643e9f245f26)
                     : DataResult.error(
                        () -> "Value " + arg0_mce9a643e9f245f26 + " outside of range [" + this.minInclusive + ":" + local2_1_mce9a643e9f245f26 + "]",
                        arg0_mce9a643e9f245f26
                     );
               }
            );
      }

      @Override
      public int maxInclusive() {
         return this.maxSupplier.getAsInt();
      }

      @Override
      public CycleButton.ValueListSupplier<Integer> valueListSupplier() {
         return CycleButton.ValueListSupplier.create(IntStream.range(this.minInclusive, this.maxInclusive() + 1).boxed().toList());
      }
   }

   @OnlyIn(Dist.CLIENT)
   interface CycleableValueSet<T> extends OptionInstance.ValueSet<T> {
      CycleButton.ValueListSupplier<T> valueListSupplier();

      default OptionInstance.CycleableValueSet.ValueSetter<T> valueSetter() {
         return OptionInstance::set;
      }

      @Override
      default Function<OptionInstance<T>, AbstractWidget> createButton(
         OptionInstance.TooltipSupplier<T> arg0_md89c54ee7e65643f,
         Options arg1_md89c54ee7e65643f,
         int arg2_md89c54ee7e65643f,
         int arg3_md89c54ee7e65643f,
         int arg4_md89c54ee7e65643f,
         Consumer<T> arg5_md89c54ee7e65643f
      ) {
         return arg6_mbdffa31b638a2293 -> CycleButton.builder(arg6_mbdffa31b638a2293.toString)
            .withValues(this.valueListSupplier())
            .withTooltip(arg0_md89c54ee7e65643f)
            .withInitialValue(arg6_mbdffa31b638a2293.value)
            .create(
               arg2_md89c54ee7e65643f,
               arg3_md89c54ee7e65643f,
               arg4_md89c54ee7e65643f,
               20,
               arg6_mbdffa31b638a2293.caption,
               (arg3_m4e027fce31a991ea, arg4_m4e027fce31a991ea) -> {
                  this.valueSetter().set(arg6_mbdffa31b638a2293, arg4_m4e027fce31a991ea);
                  arg1_md89c54ee7e65643f.save();
                  arg5_md89c54ee7e65643f.accept(arg4_m4e027fce31a991ea);
               }
            );
      }

      @OnlyIn(Dist.CLIENT)
      interface ValueSetter<T> {
         void set(OptionInstance<T> var1, T var2);
      }
   }

   @OnlyIn(Dist.CLIENT)
   public record Enum<T>(List<T> values, Codec<T> codec) implements OptionInstance.CycleableValueSet<T> {
      @Override
      public Optional<T> validateValue(T var1) {
         return this.values.contains(var1) ? Optional.of((T)var1) : Optional.empty();
      }

      @Override
      public CycleButton.ValueListSupplier<T> valueListSupplier() {
         return CycleButton.ValueListSupplier.create(this.values);
      }
   }

   @OnlyIn(Dist.CLIENT)
   public record IntRange(int minInclusive, int maxInclusive, boolean applyValueImmediately) implements OptionInstance.IntRangeBase {
      public IntRange(int arg0_m79673ce65bc0a08a, int arg1_m79673ce65bc0a08a) {
         this(arg0_m79673ce65bc0a08a, arg1_m79673ce65bc0a08a, true);
      }

      @Override
      public Codec<Integer> codec() {
         return Codec.intRange(this.minInclusive, this.maxInclusive + 1);
      }

      public Optional<Integer> validateValue(Integer arg0_m85c3c43406df21d1) {
         return arg0_m85c3c43406df21d1.compareTo(this.minInclusive()) >= 0 && arg0_m85c3c43406df21d1.compareTo(this.maxInclusive()) <= 0
            ? Optional.of(arg0_m85c3c43406df21d1)
            : Optional.empty();
      }
   }

   @OnlyIn(Dist.CLIENT)
   interface IntRangeBase extends OptionInstance.SliderableValueSet<Integer> {
      int maxInclusive();

      default double toSliderValue(Integer arg0_m4812a0ec985e24cf) {
         if (arg0_m4812a0ec985e24cf == this.minInclusive()) {
            return 0.0;
         } else {
            return arg0_m4812a0ec985e24cf == this.maxInclusive()
               ? 1.0
               : Mth.map(arg0_m4812a0ec985e24cf.intValue() + 0.5, this.minInclusive(), this.maxInclusive() + 1.0, 0.0, 1.0);
         }
      }

      default <R> OptionInstance.SliderableValueSet<R> xmap(
         final IntFunction<? extends R> arg0_m1bce985d537d30fb, final ToIntFunction<? super R> arg1_m1bce985d537d30fb
      ) {
         return new OptionInstance.SliderableValueSet<R>() {
            @Override
            public Optional<R> validateValue(R arg0_mdf6130e41de4a68c) {
               return IntRangeBase.this.validateValue(arg1_m1bce985d537d30fb.applyAsInt(arg0_mdf6130e41de4a68c)).map(arg0_m1bce985d537d30fb::apply);
            }

            @Override
            public R fromSliderValue(double arg0_m7460500e219d721b) {
               return (R)arg0_m1bce985d537d30fb.apply(IntRangeBase.this.fromSliderValue(arg0_m7460500e219d721b));
            }

            @Override
            public Codec<R> codec() {
               return IntRangeBase.this.codec().xmap(arg0_m1bce985d537d30fb::apply, arg1_m1bce985d537d30fb::applyAsInt);
            }

            @Override
            public double toSliderValue(R arg0_md11b9ac8246084b8) {
               return IntRangeBase.this.toSliderValue(arg1_m1bce985d537d30fb.applyAsInt(arg0_md11b9ac8246084b8));
            }
         };
      }

      int minInclusive();

      default Integer fromSliderValue(double arg0_m58ac482a11468fea) {
         if (arg0_m58ac482a11468fea >= 1.0) {
            arg0_m58ac482a11468fea = 0.99999F;
         }

         return Mth.floor(Mth.map(arg0_m58ac482a11468fea, 0.0, 1.0, this.minInclusive(), this.maxInclusive() + 1.0));
      }
   }

   @OnlyIn(Dist.CLIENT)
   public record LazyEnum<T>(Supplier<List<T>> values, Function<T, Optional<T>> validateValue, Codec<T> codec) implements OptionInstance.CycleableValueSet<T> {
      @Override
      public CycleButton.ValueListSupplier<T> valueListSupplier() {
         return CycleButton.ValueListSupplier.create(this.values.get());
      }

      @Override
      public Optional<T> validateValue(T var1) {
         return this.validateValue.apply((T)var1);
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static final class OptionInstanceSliderButton<N> extends AbstractOptionSliderButton {
      private final OptionInstance<N> instance;
      private final OptionInstance.SliderableValueSet<N> values;
      private final OptionInstance.TooltipSupplier<N> tooltipSupplier;
      private final Consumer<N> onValueChanged;
      @Nullable
      private Long delayedApplyAt;
      private final boolean applyValueImmediately;

      @Override
      protected void applyValue() {
         if (this.applyValueImmediately) {
            this.applyUnsavedValue();
         } else {
            this.delayedApplyAt = Util.getMillis() + 600L;
         }
      }

      @Override
      public void updateMessage() {
         this.setMessage(this.instance.toString.apply(this.values.fromSliderValue(this.value)));
         this.setTooltip(this.tooltipSupplier.apply(this.values.fromSliderValue(this.value)));
      }

      @Override
      public void renderWidget(GuiGraphics arg0_m06a241aec687a7d4, int arg1_m06a241aec687a7d4, int arg2_m06a241aec687a7d4, float arg3_m06a241aec687a7d4) {
         super.renderWidget(arg0_m06a241aec687a7d4, arg1_m06a241aec687a7d4, arg2_m06a241aec687a7d4, arg3_m06a241aec687a7d4);
         if (this.delayedApplyAt != null && Util.getMillis() >= this.delayedApplyAt) {
            this.delayedApplyAt = null;
            this.applyUnsavedValue();
         }
      }

      OptionInstanceSliderButton(
         Options arg0_m257989bfb95438f4,
         int arg1_m257989bfb95438f4,
         int arg2_m257989bfb95438f4,
         int arg3_m257989bfb95438f4,
         int arg4_m257989bfb95438f4,
         OptionInstance<N> arg5_m257989bfb95438f4,
         OptionInstance.SliderableValueSet<N> arg6_m257989bfb95438f4,
         OptionInstance.TooltipSupplier<N> arg7_m257989bfb95438f4,
         Consumer<N> arg8_m257989bfb95438f4,
         boolean arg9_m257989bfb95438f4
      ) {
         super(
            arg0_m257989bfb95438f4,
            arg1_m257989bfb95438f4,
            arg2_m257989bfb95438f4,
            arg3_m257989bfb95438f4,
            arg4_m257989bfb95438f4,
            arg6_m257989bfb95438f4.toSliderValue(arg5_m257989bfb95438f4.get())
         );
         this.instance = arg5_m257989bfb95438f4;
         this.values = arg6_m257989bfb95438f4;
         this.tooltipSupplier = arg7_m257989bfb95438f4;
         this.onValueChanged = arg8_m257989bfb95438f4;
         this.applyValueImmediately = arg9_m257989bfb95438f4;
         this.updateMessage();
      }

      public void applyUnsavedValue() {
         N local1_1_m62eb1f385c7a2fb9 = this.values.fromSliderValue(this.value);
         if (!Objects.equals(local1_1_m62eb1f385c7a2fb9, this.instance.get())) {
            this.instance.set(local1_1_m62eb1f385c7a2fb9);
            this.onValueChanged.accept(this.instance.get());
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   interface SliderableOrCyclableValueSet<T> extends OptionInstance.SliderableValueSet<T>, OptionInstance.CycleableValueSet<T> {
      @Override
      default Function<OptionInstance<T>, AbstractWidget> createButton(
         OptionInstance.TooltipSupplier<T> arg0_mc2a4bf7462d5e16f,
         Options arg1_mc2a4bf7462d5e16f,
         int arg2_mc2a4bf7462d5e16f,
         int arg3_mc2a4bf7462d5e16f,
         int arg4_mc2a4bf7462d5e16f,
         Consumer<T> arg5_mc2a4bf7462d5e16f
      ) {
         return this.createCycleButton()
            ? OptionInstance.CycleableValueSet.super.createButton(
               arg0_mc2a4bf7462d5e16f, arg1_mc2a4bf7462d5e16f, arg2_mc2a4bf7462d5e16f, arg3_mc2a4bf7462d5e16f, arg4_mc2a4bf7462d5e16f, arg5_mc2a4bf7462d5e16f
            )
            : OptionInstance.SliderableValueSet.super.createButton(
               arg0_mc2a4bf7462d5e16f, arg1_mc2a4bf7462d5e16f, arg2_mc2a4bf7462d5e16f, arg3_mc2a4bf7462d5e16f, arg4_mc2a4bf7462d5e16f, arg5_mc2a4bf7462d5e16f
            );
      }

      boolean createCycleButton();
   }

   @OnlyIn(Dist.CLIENT)
   interface SliderableValueSet<T> extends OptionInstance.ValueSet<T> {
      T fromSliderValue(double var1);

      double toSliderValue(T var1);

      default boolean applyValueImmediately() {
         return true;
      }

      @Override
      default Function<OptionInstance<T>, AbstractWidget> createButton(
         OptionInstance.TooltipSupplier<T> arg0_mfeb35da3e0deacda,
         Options arg1_mfeb35da3e0deacda,
         int arg2_mfeb35da3e0deacda,
         int arg3_mfeb35da3e0deacda,
         int arg4_mfeb35da3e0deacda,
         Consumer<T> arg5_mfeb35da3e0deacda
      ) {
         return arg6_mc0e41b95de660bd7 -> new OptionInstance.OptionInstanceSliderButton<>(
            arg1_mfeb35da3e0deacda,
            arg2_mfeb35da3e0deacda,
            arg3_mfeb35da3e0deacda,
            arg4_mfeb35da3e0deacda,
            20,
            arg6_mc0e41b95de660bd7,
            this,
            arg0_mfeb35da3e0deacda,
            arg5_mfeb35da3e0deacda,
            this.applyValueImmediately()
         );
      }
   }

   @OnlyIn(Dist.CLIENT)
   @FunctionalInterface
   public interface TooltipSupplier<T> {
      @Nullable
      Tooltip apply(T var1);
   }

   @OnlyIn(Dist.CLIENT)
   public enum UnitDouble implements OptionInstance.SliderableValueSet<Double> {
      INSTANCE;

      public Optional<Double> validateValue(Double arg0_mb72a156f1d0314c0) {
         return arg0_mb72a156f1d0314c0 >= 0.0 && arg0_mb72a156f1d0314c0 <= 1.0 ? Optional.of(arg0_mb72a156f1d0314c0) : Optional.empty();
      }

      public double toSliderValue(Double arg0_mfb0e73a6c9ee9d7f) {
         return arg0_mfb0e73a6c9ee9d7f;
      }

      public Double fromSliderValue(double arg0_m8524f91da3d1fb1a) {
         return arg0_m8524f91da3d1fb1a;
      }

      public <R> OptionInstance.SliderableValueSet<R> xmap(
         final DoubleFunction<? extends R> arg0_mf203259f9436d64e, final ToDoubleFunction<? super R> arg1_mf203259f9436d64e
      ) {
         return new OptionInstance.SliderableValueSet<R>() {
            @Override
            public double toSliderValue(R arg0_m5064f6cd1d3ef8ec) {
               return UnitDouble.this.toSliderValue(arg1_mf203259f9436d64e.applyAsDouble(arg0_m5064f6cd1d3ef8ec));
            }

            @Override
            public R fromSliderValue(double arg0_mac9ff238424cfb1b) {
               return (R)arg0_mf203259f9436d64e.apply(UnitDouble.this.fromSliderValue(arg0_mac9ff238424cfb1b));
            }

            @Override
            public Optional<R> validateValue(R arg0_m2cfc55c85b427ccc) {
               return UnitDouble.this.validateValue(arg1_mf203259f9436d64e.applyAsDouble(arg0_m2cfc55c85b427ccc)).map(arg0_mf203259f9436d64e::apply);
            }

            @Override
            public Codec<R> codec() {
               return UnitDouble.this.codec().xmap(arg0_mf203259f9436d64e::apply, arg1_mf203259f9436d64e::applyAsDouble);
            }
         };
      }

      @Override
      public Codec<Double> codec() {
         return Codec.withAlternative(Codec.doubleRange(0.0, 1.0), Codec.BOOL, arg0_m352256d9a3628abf -> arg0_m352256d9a3628abf ? 1.0 : 0.0);
      }
   }

   @OnlyIn(Dist.CLIENT)
   interface ValueSet<T> {
      Function<OptionInstance<T>, AbstractWidget> createButton(
         OptionInstance.TooltipSupplier<T> var1, Options var2, int var3, int var4, int var5, Consumer<T> var6
      );

      Optional<T> validateValue(T var1);

      Codec<T> codec();
   }
}
