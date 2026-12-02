package net.minecraft.world.level.biome;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.ImmutableList.Builder;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.function.ToIntFunction;
import java.util.stream.Collectors;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.util.Graph;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import org.apache.commons.lang3.mutable.MutableInt;

public class FeatureSorter {
   public static <T> List<FeatureSorter.StepFeatureData> buildFeaturesPerStep(
      List<T> arg0_m723d9ffd5fa2ce7f, Function<T, List<HolderSet<PlacedFeature>>> arg1_m723d9ffd5fa2ce7f, boolean arg2_m723d9ffd5fa2ce7f
   ) {
      Object2IntMap<PlacedFeature> local3_1_m723d9ffd5fa2ce7f = new Object2IntOpenHashMap<>();
      MutableInt local4_2_m723d9ffd5fa2ce7f = new MutableInt(0);

      record FeatureData(int featureIndex, int step, PlacedFeature feature) {
      }

      Comparator<FeatureData> local5_3_m723d9ffd5fa2ce7f = Comparator.comparingInt(FeatureData::step).thenComparingInt(FeatureData::featureIndex);
      Map<FeatureData, Set<FeatureData>> local6_4_m723d9ffd5fa2ce7f = new TreeMap<>(local5_3_m723d9ffd5fa2ce7f);
      int local7_5_m723d9ffd5fa2ce7f = 0;

      for (T local9_7_m723d9ffd5fa2ce7f : arg0_m723d9ffd5fa2ce7f) {
         List<FeatureData> local10_8_m723d9ffd5fa2ce7f = Lists.newArrayList();
         List<HolderSet<PlacedFeature>> local11_9_m723d9ffd5fa2ce7f = arg1_m723d9ffd5fa2ce7f.apply(local9_7_m723d9ffd5fa2ce7f);
         local7_5_m723d9ffd5fa2ce7f = Math.max(local7_5_m723d9ffd5fa2ce7f, local11_9_m723d9ffd5fa2ce7f.size());

         for (int local12_10_m723d9ffd5fa2ce7f = 0; local12_10_m723d9ffd5fa2ce7f < local11_9_m723d9ffd5fa2ce7f.size(); local12_10_m723d9ffd5fa2ce7f++) {
            for (Holder<PlacedFeature> local14_12_m723d9ffd5fa2ce7f : local11_9_m723d9ffd5fa2ce7f.get(local12_10_m723d9ffd5fa2ce7f)) {
               PlacedFeature local15_13_m723d9ffd5fa2ce7f = local14_12_m723d9ffd5fa2ce7f.value();
               local10_8_m723d9ffd5fa2ce7f.add(
                  new FeatureData(
                     local3_1_m723d9ffd5fa2ce7f.computeIfAbsent(
                        local15_13_m723d9ffd5fa2ce7f, arg1_m1fe807f627dda582 -> local4_2_m723d9ffd5fa2ce7f.getAndIncrement()
                     ),
                     local12_10_m723d9ffd5fa2ce7f,
                     local15_13_m723d9ffd5fa2ce7f
                  )
               );
            }
         }

         for (int local12_17_m723d9ffd5fa2ce7f = 0; local12_17_m723d9ffd5fa2ce7f < local10_8_m723d9ffd5fa2ce7f.size(); local12_17_m723d9ffd5fa2ce7f++) {
            Set<FeatureData> local13_18_m723d9ffd5fa2ce7f = local6_4_m723d9ffd5fa2ce7f.computeIfAbsent(
               local10_8_m723d9ffd5fa2ce7f.get(local12_17_m723d9ffd5fa2ce7f), arg1_mce560d68016b74aa -> new TreeSet<>(local5_3_m723d9ffd5fa2ce7f)
            );
            if (local12_17_m723d9ffd5fa2ce7f < local10_8_m723d9ffd5fa2ce7f.size() - 1) {
               local13_18_m723d9ffd5fa2ce7f.add(local10_8_m723d9ffd5fa2ce7f.get(local12_17_m723d9ffd5fa2ce7f + 1));
            }
         }
      }

      Set<FeatureData> local8_22_m723d9ffd5fa2ce7f = new TreeSet<>(local5_3_m723d9ffd5fa2ce7f);
      Set<FeatureData> local9_23_m723d9ffd5fa2ce7f = new TreeSet<>(local5_3_m723d9ffd5fa2ce7f);
      List<FeatureData> local10_24_m723d9ffd5fa2ce7f = Lists.newArrayList();

      for (FeatureData local12_26_m723d9ffd5fa2ce7f : local6_4_m723d9ffd5fa2ce7f.keySet()) {
         if (!local9_23_m723d9ffd5fa2ce7f.isEmpty()) {
            throw new IllegalStateException("You somehow broke the universe; DFS bork (iteration finished with non-empty in-progress vertex set");
         }

         if (!local8_22_m723d9ffd5fa2ce7f.contains(local12_26_m723d9ffd5fa2ce7f)
            && Graph.depthFirstSearch(
               local6_4_m723d9ffd5fa2ce7f,
               local8_22_m723d9ffd5fa2ce7f,
               local9_23_m723d9ffd5fa2ce7f,
               local10_24_m723d9ffd5fa2ce7f::add,
               local12_26_m723d9ffd5fa2ce7f
            )) {
            if (!arg2_m723d9ffd5fa2ce7f) {
               throw new IllegalStateException("Feature order cycle found");
            }

            List<T> local13_29_m723d9ffd5fa2ce7f = new ArrayList<>(arg0_m723d9ffd5fa2ce7f);

            int local14_30_m723d9ffd5fa2ce7f;
            do {
               local14_30_m723d9ffd5fa2ce7f = local13_29_m723d9ffd5fa2ce7f.size();
               ListIterator<T> local15_31_m723d9ffd5fa2ce7f = local13_29_m723d9ffd5fa2ce7f.listIterator();

               while (local15_31_m723d9ffd5fa2ce7f.hasNext()) {
                  T local16_32_m723d9ffd5fa2ce7f = local15_31_m723d9ffd5fa2ce7f.next();
                  local15_31_m723d9ffd5fa2ce7f.remove();

                  try {
                     buildFeaturesPerStep(local13_29_m723d9ffd5fa2ce7f, arg1_m723d9ffd5fa2ce7f, false);
                  } catch (IllegalStateException local17_36_m723d9ffd5fa2ce7f) {
                     continue;
                  }

                  local15_31_m723d9ffd5fa2ce7f.add(local16_32_m723d9ffd5fa2ce7f);
               }
            } while (local14_30_m723d9ffd5fa2ce7f != local13_29_m723d9ffd5fa2ce7f.size());

            throw new IllegalStateException("Feature order cycle found, involved sources: " + local13_29_m723d9ffd5fa2ce7f);
         }
      }

      Collections.reverse(local10_24_m723d9ffd5fa2ce7f);
      Builder<FeatureSorter.StepFeatureData> local11_42_m723d9ffd5fa2ce7f = ImmutableList.builder();

      for (int local12_43_m723d9ffd5fa2ce7f = 0; local12_43_m723d9ffd5fa2ce7f < local7_5_m723d9ffd5fa2ce7f; local12_43_m723d9ffd5fa2ce7f++) {
         int local13_44_m723d9ffd5fa2ce7f = local12_43_m723d9ffd5fa2ce7f;
         List<PlacedFeature> local14_45_m723d9ffd5fa2ce7f = local10_24_m723d9ffd5fa2ce7f.stream()
            .filter(arg1_m5716b23167a77eb8 -> arg1_m5716b23167a77eb8.step() == local13_44_m723d9ffd5fa2ce7f)
            .map(FeatureData::feature)
            .collect(Collectors.toList());
         local11_42_m723d9ffd5fa2ce7f.add(new FeatureSorter.StepFeatureData(local14_45_m723d9ffd5fa2ce7f));
      }

      return local11_42_m723d9ffd5fa2ce7f.build();
   }

   public record StepFeatureData(List<PlacedFeature> features, ToIntFunction<PlacedFeature> indexMapping) {
      StepFeatureData(List<PlacedFeature> var1) {
         this(var1, Util.createIndexIdentityLookup(var1));
      }
   }
}
