package net.minecraft.util.profiling;

import com.mojang.jtracy.Plot;
import com.mojang.jtracy.TracyClient;
import com.mojang.logging.LogUtils;
import java.lang.StackWalker.Option;
import java.lang.StackWalker.StackFrame;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.SharedConstants;
import net.minecraft.util.profiling.metrics.MetricCategory;
import org.slf4j.Logger;

public class TracyZoneFiller implements ProfilerFiller {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final StackWalker STACK_WALKER = StackWalker.getInstance(Set.of(Option.RETAIN_CLASS_REFERENCE), 5);
   private final List<com.mojang.jtracy.Zone> activeZones = new ArrayList<>();
   private final Map<String, TracyZoneFiller.PlotAndValue> plots = new HashMap<>();
   private final String name = Thread.currentThread().getName();

   @Override
   public void addZoneText(String arg0_ma6c4464f754696ef) {
      this.activeZone().addText(arg0_ma6c4464f754696ef);
   }

   @Override
   public void popPush(Supplier<String> arg0_m4a219fc8657f1028) {
      this.pop();
      this.push(arg0_m4a219fc8657f1028.get());
   }

   @Override
   public void incrementCounter(Supplier<String> arg0_mb53ad60dd5f6be61, int arg1_mb53ad60dd5f6be61) {
      this.incrementCounter(arg0_mb53ad60dd5f6be61.get(), arg1_mb53ad60dd5f6be61);
   }

   @Override
   public void setZoneColor(int arg0_m0477c8f57991f2f7) {
      this.activeZone().setColor(arg0_m0477c8f57991f2f7);
   }

   @Override
   public void addZoneValue(long arg0_ma6cc161d523df6b0) {
      this.activeZone().addValue(arg0_ma6cc161d523df6b0);
   }

   @Override
   public void popPush(String arg0_maac8e661bf7871ac) {
      this.pop();
      this.push(arg0_maac8e661bf7871ac);
   }

   @Override
   public void push(String arg0_me126422af66c4dbc) {
      String local2_1_me126422af66c4dbc = "";
      String local3_2_me126422af66c4dbc = "";
      int local4_3_me126422af66c4dbc = 0;
      if (SharedConstants.IS_RUNNING_IN_IDE) {
         Optional<StackFrame> local5_4_me126422af66c4dbc = STACK_WALKER.walk(
            arg0_m642bfc8442a01bdd -> arg0_m642bfc8442a01bdd.filter(
                  arg0_m747aa78bcffc9be1 -> arg0_m747aa78bcffc9be1.getDeclaringClass() != TracyZoneFiller.class
                     && arg0_m747aa78bcffc9be1.getDeclaringClass() != ProfilerFiller.CombinedProfileFiller.class
               )
               .findFirst()
         );
         if (local5_4_me126422af66c4dbc.isPresent()) {
            StackFrame local6_5_me126422af66c4dbc = local5_4_me126422af66c4dbc.get();
            local2_1_me126422af66c4dbc = local6_5_me126422af66c4dbc.getMethodName();
            local3_2_me126422af66c4dbc = local6_5_me126422af66c4dbc.getFileName();
            local4_3_me126422af66c4dbc = local6_5_me126422af66c4dbc.getLineNumber();
         }
      }

      com.mojang.jtracy.Zone local5_7_me126422af66c4dbc = TracyClient.beginZone(
         arg0_me126422af66c4dbc, local2_1_me126422af66c4dbc, local3_2_me126422af66c4dbc, local4_3_me126422af66c4dbc
      );
      this.activeZones.add(local5_7_me126422af66c4dbc);
   }

   @Override
   public void startTick() {
   }

   @Override
   public void push(Supplier<String> arg0_ma0784b3799febb98) {
      this.push(arg0_ma0784b3799febb98.get());
   }

   @Override
   public void endTick() {
      for (TracyZoneFiller.PlotAndValue local2_2_md3865c4d91074f4d : this.plots.values()) {
         local2_2_md3865c4d91074f4d.set(0);
      }
   }

   @Override
   public void markForCharting(MetricCategory arg0_me4a31c7bea7ba2b9) {
   }

   @Override
   public void incrementCounter(String arg0_m270a0ef37d5c4f28, int arg1_m270a0ef37d5c4f28) {
      this.plots
         .computeIfAbsent(arg0_m270a0ef37d5c4f28, arg1_m6e6f810aff442135 -> new TracyZoneFiller.PlotAndValue(this.name + " " + arg0_m270a0ef37d5c4f28))
         .add(arg1_m270a0ef37d5c4f28);
   }

   private com.mojang.jtracy.Zone activeZone() {
      return this.activeZones.getLast();
   }

   @Override
   public void pop() {
      if (this.activeZones.isEmpty()) {
         LOGGER.error("Tried to pop one too many times! Mismatched push() and pop()?");
      } else {
         com.mojang.jtracy.Zone local1_2_me2fb9b6b4cfba999 = this.activeZones.removeLast();
         local1_2_me2fb9b6b4cfba999.close();
      }
   }

   static final class PlotAndValue {
      private final Plot plot;
      private int value;

      void set(int arg0_m50d31b778f5f0eb0) {
         this.value = arg0_m50d31b778f5f0eb0;
         this.plot.setValue(arg0_m50d31b778f5f0eb0);
      }

      void add(int arg0_m7fa473297cf7ffef) {
         this.set(this.value + arg0_m7fa473297cf7ffef);
      }

      PlotAndValue(String arg0_mcb310dd86fddcf4d) {
         this.plot = TracyClient.createPlot(arg0_mcb310dd86fddcf4d);
         this.value = 0;
      }
   }
}
