package net.minecraft.util.profiling.metrics;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.WeakHashMap;
import java.util.stream.Collectors;
import javax.annotation.Nullable;

public class MetricsRegistry {
   public static final MetricsRegistry INSTANCE = new MetricsRegistry();
   private final WeakHashMap<ProfilerMeasured, Void> measuredInstances = new WeakHashMap<>();

   public void add(ProfilerMeasured var1) {
      this.measuredInstances.put(var1, null);
   }

   private static List<MetricSampler> aggregateDuplicates(Map<String, List<MetricSampler>> var0) {
      return var0.entrySet().stream().map(var0x -> {
         String var1 = (String)var0x.getKey();
         List var2 = (List)var0x.getValue();
         return var2.size() > 1 ? new MetricsRegistry.AggregatedMetricSampler(var1, var2) : (MetricSampler)var2.get(0);
      }).collect(Collectors.toList());
   }

   public List<MetricSampler> getRegisteredSamplers() {
      java.util.Map<java.lang.String,java.util.List<net.minecraft.util.profiling.metrics.MetricSampler>> var1 = this.measuredInstances
         .keySet()
         .stream()
         .flatMap(var0 -> var0.profiledMetrics().stream())
         .collect(Collectors.groupingBy(MetricSampler::getName));
      return aggregateDuplicates(var1);
   }

   private MetricsRegistry() {
   }

   static class AggregatedMetricSampler extends MetricSampler {
      private final List<MetricSampler> delegates;

      @Override
      public int hashCode() {
         return Objects.hash(super.hashCode(), this.delegates);
      }

      @Override
      public boolean equals(@Nullable Object arg0_m9f050fd6e3c14b0d) {
         if (this == arg0_m9f050fd6e3c14b0d) {
            return true;
         }

         if (arg0_m9f050fd6e3c14b0d == null || this.getClass() != arg0_m9f050fd6e3c14b0d.getClass()) {
            return false;
         }

         if (!super.equals(arg0_m9f050fd6e3c14b0d)) {
            return false;
         }

         MetricsRegistry.AggregatedMetricSampler local2_5_m9f050fd6e3c14b0d = (MetricsRegistry.AggregatedMetricSampler)arg0_m9f050fd6e3c14b0d;
         return this.delegates.equals(local2_5_m9f050fd6e3c14b0d.delegates);
      }

      private static double averageValueFromDelegates(List<MetricSampler> arg0_me21b2f8bbf2e491f) {
         double local1_1_me21b2f8bbf2e491f = 0.0;

         for (MetricSampler local4_3_me21b2f8bbf2e491f : arg0_me21b2f8bbf2e491f) {
            local1_1_me21b2f8bbf2e491f += local4_3_me21b2f8bbf2e491f.getSampler().getAsDouble();
         }

         return local1_1_me21b2f8bbf2e491f / arg0_me21b2f8bbf2e491f.size();
      }

      private static MetricSampler.ThresholdTest thresholdTest(List<MetricSampler> arg0_m217548d24878c19d) {
         return arg1_m9cda40cc8d669890 -> arg0_m217548d24878c19d.stream()
            .anyMatch(
               arg1_md48b842ccc632934 -> arg1_md48b842ccc632934.thresholdTest != null
                  ? arg1_md48b842ccc632934.thresholdTest.test(arg1_m9cda40cc8d669890)
                  : false
            );
      }

      private static void beforeTick(List<MetricSampler> arg0_m943d9f30ec88c36c) {
         for (MetricSampler local2_2_m943d9f30ec88c36c : arg0_m943d9f30ec88c36c) {
            local2_2_m943d9f30ec88c36c.onStartTick();
         }
      }

      AggregatedMetricSampler(String arg0_m2809d5951df5f34b, List<MetricSampler> arg1_m2809d5951df5f34b) {
         super(
            arg0_m2809d5951df5f34b,
            arg1_m2809d5951df5f34b.get(0).getCategory(),
            () -> averageValueFromDelegates(arg1_m2809d5951df5f34b),
            () -> beforeTick(arg1_m2809d5951df5f34b),
            thresholdTest(arg1_m2809d5951df5f34b)
         );
         this.delegates = arg1_m2809d5951df5f34b;
      }
   }
}
