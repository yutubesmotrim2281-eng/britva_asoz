package net.minecraft.world.entity.schedule;

import com.google.common.collect.Maps;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public class Schedule {
   public static final int WORK_START_TIME = 2000;
   public static final int TOTAL_WORK_TIME = 7000;
   public static final Schedule EMPTY = register("empty").changeActivityAt(0, Activity.IDLE).build();
   public static final Schedule SIMPLE = register("simple").changeActivityAt(5000, Activity.WORK).changeActivityAt(11000, Activity.REST).build();
   public static final Schedule VILLAGER_BABY = register("villager_baby")
      .changeActivityAt(10, Activity.IDLE)
      .changeActivityAt(3000, Activity.PLAY)
      .changeActivityAt(6000, Activity.IDLE)
      .changeActivityAt(10000, Activity.PLAY)
      .changeActivityAt(12000, Activity.REST)
      .build();
   public static final Schedule VILLAGER_DEFAULT = register("villager_default")
      .changeActivityAt(10, Activity.IDLE)
      .changeActivityAt(2000, Activity.WORK)
      .changeActivityAt(9000, Activity.MEET)
      .changeActivityAt(11000, Activity.IDLE)
      .changeActivityAt(12000, Activity.REST)
      .build();
   private final Map<Activity, Timeline> timelines = Maps.newHashMap();

   protected List<Timeline> getAllTimelinesExceptFor(Activity arg0_m9a972588d28bb878) {
      return this.timelines
         .entrySet()
         .stream()
         .filter(arg1_m301a339a1047b9c4 -> arg1_m301a339a1047b9c4.getKey() != arg0_m9a972588d28bb878)
         .map(Entry::getValue)
         .collect(Collectors.toList());
   }

   public Activity getActivityAt(int arg0_mb46edc670f554b40) {
      return this.timelines
         .entrySet()
         .stream()
         .max(Comparator.comparingDouble(arg1_m1ea2db13275f3295 -> arg1_m1ea2db13275f3295.getValue().getValueAt(arg0_mb46edc670f554b40)))
         .map(Entry::getKey)
         .orElse(Activity.IDLE);
   }

   protected Timeline getTimelineFor(Activity arg0_m11eb1bab7ba6c08a) {
      return this.timelines.get(arg0_m11eb1bab7ba6c08a);
   }

   protected static ScheduleBuilder register(String arg0_m20005c9cab09a94b) {
      Schedule local1_1_m20005c9cab09a94b = Registry.register(BuiltInRegistries.SCHEDULE, arg0_m20005c9cab09a94b, new Schedule());
      return new ScheduleBuilder(local1_1_m20005c9cab09a94b);
   }

   protected void ensureTimelineExistsFor(Activity arg0_m60969cce5e342cc1) {
      if (!this.timelines.containsKey(arg0_m60969cce5e342cc1)) {
         this.timelines.put(arg0_m60969cce5e342cc1, new Timeline());
      }
   }
}
