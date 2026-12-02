package net.minecraft.util.profiling;

import com.google.common.collect.ImmutableSet;
import java.util.Set;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.util.profiling.metrics.MetricCategory;
import org.apache.commons.lang3.tuple.Pair;

public class InactiveProfiler implements ProfileCollector {
   public static final InactiveProfiler INSTANCE = new InactiveProfiler();

   @Override
   public Set<Pair<String, MetricCategory>> getChartedPaths() {
      return ImmutableSet.of();
   }

   @Override
   public void startTick() {
   }

   @Override
   public Zone zone(Supplier<String> arg0_m438189e617d88b4e) {
      return Zone.INACTIVE;
   }

   @Override
   public Zone zone(String arg0_md12a53b5dff42636) {
      return Zone.INACTIVE;
   }

   @Override
   public void pop() {
   }

   @Override
   public void push(Supplier<String> arg0_m49a05d7ebb65e335) {
   }

   @Override
   public void popPush(String arg0_m44d5a87b18570a32) {
   }

   @Override
   public void popPush(Supplier<String> arg0_m8206a139ce8797f2) {
   }

   @Override
   public void endTick() {
   }

   @Override
   public ProfileResults getResults() {
      return EmptyProfileResults.EMPTY;
   }

   private InactiveProfiler() {
   }

   @Override
   public void push(String arg0_m0bf0e1e8d1e03b04) {
   }

   @Override
   public void incrementCounter(Supplier<String> arg0_m867c013358deb7cb, int arg1_m867c013358deb7cb) {
   }

   @Nullable
   @Override
   public ActiveProfiler.PathEntry getEntry(String arg0_m5d9a34af27745635) {
      return null;
   }

   @Override
   public void incrementCounter(String arg0_m74fada044ac7e282, int arg1_m74fada044ac7e282) {
   }

   @Override
   public void markForCharting(MetricCategory arg0_m4ca34bda4af47cc7) {
   }
}
