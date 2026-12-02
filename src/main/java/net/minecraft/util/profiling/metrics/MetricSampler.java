package net.minecraft.util.profiling.metrics;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufAllocator;
import it.unimi.dsi.fastutil.ints.Int2DoubleMap;
import it.unimi.dsi.fastutil.ints.Int2DoubleOpenHashMap;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.DoubleSupplier;
import java.util.function.ToDoubleFunction;
import javax.annotation.Nullable;

public class MetricSampler {
   private final String name;
   private final MetricCategory category;
   private final DoubleSupplier sampler;
   private final ByteBuf ticks;
   private final ByteBuf values;
   private volatile boolean isRunning;
   @Nullable
   private final Runnable beforeTick;
   @Nullable
   final MetricSampler.ThresholdTest thresholdTest;
   private double currentValue;

   public static <T> MetricSampler create(
      String arg0_m620e9245892dc35a, MetricCategory arg1_m620e9245892dc35a, T arg2_m620e9245892dc35a, ToDoubleFunction<T> arg3_m620e9245892dc35a
   ) {
      return builder(arg0_m620e9245892dc35a, arg1_m620e9245892dc35a, arg3_m620e9245892dc35a, arg2_m620e9245892dc35a).build();
   }

   @Override
   public boolean equals(Object arg0_mb121356fac8e7f9c) {
      if (this == arg0_mb121356fac8e7f9c) {
         return true;
      } else if (arg0_mb121356fac8e7f9c != null && this.getClass() == arg0_mb121356fac8e7f9c.getClass()) {
         MetricSampler local2_2_mb121356fac8e7f9c = (MetricSampler)arg0_mb121356fac8e7f9c;
         return this.name.equals(local2_2_mb121356fac8e7f9c.name) && this.category.equals(local2_2_mb121356fac8e7f9c.category);
      } else {
         return false;
      }
   }

   public static MetricSampler create(String arg0_m5fe6724fe8f3a693, MetricCategory arg1_m5fe6724fe8f3a693, DoubleSupplier arg2_m5fe6724fe8f3a693) {
      return new MetricSampler(arg0_m5fe6724fe8f3a693, arg1_m5fe6724fe8f3a693, arg2_m5fe6724fe8f3a693, null, null);
   }

   protected MetricSampler(
      String arg0_me3c46b06206f08d2,
      MetricCategory arg1_me3c46b06206f08d2,
      DoubleSupplier arg2_me3c46b06206f08d2,
      @Nullable Runnable arg3_me3c46b06206f08d2,
      @Nullable MetricSampler.ThresholdTest arg4_me3c46b06206f08d2
   ) {
      this.name = arg0_me3c46b06206f08d2;
      this.category = arg1_me3c46b06206f08d2;
      this.beforeTick = arg3_me3c46b06206f08d2;
      this.sampler = arg2_me3c46b06206f08d2;
      this.thresholdTest = arg4_me3c46b06206f08d2;
      this.values = ByteBufAllocator.DEFAULT.buffer();
      this.ticks = ByteBufAllocator.DEFAULT.buffer();
      this.isRunning = true;
   }

   public String getName() {
      return this.name;
   }

   public static <T> MetricSampler.MetricSamplerBuilder<T> builder(
      String arg0_m10fd4f41489e2f4e, MetricCategory arg1_m10fd4f41489e2f4e, ToDoubleFunction<T> arg2_m10fd4f41489e2f4e, T arg3_m10fd4f41489e2f4e
   ) {
      return new MetricSampler.MetricSamplerBuilder<>(arg0_m10fd4f41489e2f4e, arg1_m10fd4f41489e2f4e, arg2_m10fd4f41489e2f4e, arg3_m10fd4f41489e2f4e);
   }

   public void onFinished() {
      this.verifyRunning();
      this.values.release();
      this.ticks.release();
      this.isRunning = false;
   }

   public boolean triggersThreshold() {
      return this.thresholdTest != null && this.thresholdTest.test(this.currentValue);
   }

   public MetricSampler.SamplerResult result() {
      Int2DoubleMap local1_1_mc1c15e1f10598d8a = new Int2DoubleOpenHashMap();
      int local2_2_mc1c15e1f10598d8a = Integer.MIN_VALUE;
      int local3_3_mc1c15e1f10598d8a = Integer.MIN_VALUE;

      while (this.values.isReadable(8)) {
         int local4_4_mc1c15e1f10598d8a = this.ticks.readInt();
         if (local2_2_mc1c15e1f10598d8a == Integer.MIN_VALUE) {
            local2_2_mc1c15e1f10598d8a = local4_4_mc1c15e1f10598d8a;
         }

         local1_1_mc1c15e1f10598d8a.put(local4_4_mc1c15e1f10598d8a, this.values.readDouble());
         local3_3_mc1c15e1f10598d8a = local4_4_mc1c15e1f10598d8a;
      }

      return new MetricSampler.SamplerResult(local2_2_mc1c15e1f10598d8a, local3_3_mc1c15e1f10598d8a, local1_1_mc1c15e1f10598d8a);
   }

   public void onStartTick() {
      if (!this.isRunning) {
         throw new IllegalStateException("Not running");
      }

      if (this.beforeTick != null) {
         this.beforeTick.run();
      }
   }

   public void onEndTick(int arg0_m9a663dfb8574db55) {
      this.verifyRunning();
      this.currentValue = this.sampler.getAsDouble();
      this.values.writeDouble(this.currentValue);
      this.ticks.writeInt(arg0_m9a663dfb8574db55);
   }

   public MetricCategory getCategory() {
      return this.category;
   }

   private void verifyRunning() {
      if (!this.isRunning) {
         throw new IllegalStateException(String.format(Locale.ROOT, "Sampler for metric %s not started!", this.name));
      }
   }

   DoubleSupplier getSampler() {
      return this.sampler;
   }

   @Override
   public int hashCode() {
      return this.name.hashCode();
   }

   public static class MetricSamplerBuilder<T> {
      private final String name;
      private final MetricCategory category;
      private final DoubleSupplier sampler;
      private final T context;
      @Nullable
      private Runnable beforeTick;
      @Nullable
      private MetricSampler.ThresholdTest thresholdTest;

      public MetricSampler.MetricSamplerBuilder<T> withThresholdAlert(MetricSampler.ThresholdTest var1) {
         this.thresholdTest = var1;
         return this;
      }

      public MetricSampler.MetricSamplerBuilder<T> withBeforeTick(Consumer<T> var1) {
         this.beforeTick = () -> var1.accept(this.context);
         return this;
      }

      public MetricSampler build() {
         return new MetricSampler(this.name, this.category, this.sampler, this.beforeTick, this.thresholdTest);
      }

      public MetricSamplerBuilder(String var1, MetricCategory var2, ToDoubleFunction<T> var3, T var4) {
         this.name = var1;
         this.category = var2;
         this.sampler = () -> var3.applyAsDouble(var4);
         this.context = (T)var4;
      }
   }

   public static class SamplerResult {
      private final Int2DoubleMap recording;
      private final int firstTick;
      private final int lastTick;

      public double valueAtTick(int arg0_m834b2b64d2e29de9) {
         return this.recording.get(arg0_m834b2b64d2e29de9);
      }

      public int getFirstTick() {
         return this.firstTick;
      }

      public int getLastTick() {
         return this.lastTick;
      }

      public SamplerResult(int arg0_m4525504a28f73d90, int arg1_m4525504a28f73d90, Int2DoubleMap arg2_m4525504a28f73d90) {
         this.firstTick = arg0_m4525504a28f73d90;
         this.lastTick = arg1_m4525504a28f73d90;
         this.recording = arg2_m4525504a28f73d90;
      }
   }

   public interface ThresholdTest {
      boolean test(double var1);
   }

   public static class ValueIncreasedByPercentage implements MetricSampler.ThresholdTest {
      private final float percentageIncreaseThreshold;
      private double previousValue = Double.MIN_VALUE;

      public ValueIncreasedByPercentage(float arg0_mb8643dca88430316) {
         this.percentageIncreaseThreshold = arg0_mb8643dca88430316;
      }

      @Override
      public boolean test(double arg0_mc9c517ef617b2d74) {
         boolean local3_3_mc9c517ef617b2d74;
         if (this.previousValue != Double.MIN_VALUE && !(arg0_mc9c517ef617b2d74 <= this.previousValue)) {
            local3_3_mc9c517ef617b2d74 = (arg0_mc9c517ef617b2d74 - this.previousValue) / this.previousValue >= this.percentageIncreaseThreshold;
         } else {
            local3_3_mc9c517ef617b2d74 = false;
         }

         this.previousValue = arg0_mc9c517ef617b2d74;
         return local3_3_mc9c517ef617b2d74;
      }
   }
}
