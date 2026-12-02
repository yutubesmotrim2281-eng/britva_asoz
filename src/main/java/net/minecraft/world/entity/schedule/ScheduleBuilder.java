package net.minecraft.world.entity.schedule;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.stream.Collectors;

public class ScheduleBuilder {
   private final Schedule schedule;
   private final List<ScheduleBuilder.ActivityTransition> transitions = Lists.newArrayList();

   public Schedule build() {
      this.transitions
         .stream()
         .map(ScheduleBuilder.ActivityTransition::getActivity)
         .collect(Collectors.toSet())
         .forEach(this.schedule::ensureTimelineExistsFor);
      this.transitions
         .forEach(
            arg0_m3dc3751973c02024 -> {
               Activity local2_1_m3dc3751973c02024 = arg0_m3dc3751973c02024.getActivity();
               this.schedule
                  .getAllTimelinesExceptFor(local2_1_m3dc3751973c02024)
                  .forEach(arg1_meae447fbd72e91d9 -> arg1_meae447fbd72e91d9.addKeyframe(arg0_m3dc3751973c02024.getTime(), 0.0F));
               this.schedule.getTimelineFor(local2_1_m3dc3751973c02024).addKeyframe(arg0_m3dc3751973c02024.getTime(), 1.0F);
            }
         );
      return this.schedule;
   }

   public ScheduleBuilder changeActivityAt(int arg0_mc4b5cfcc1f140fda, Activity arg1_mc4b5cfcc1f140fda) {
      this.transitions.add(new ScheduleBuilder.ActivityTransition(arg0_mc4b5cfcc1f140fda, arg1_mc4b5cfcc1f140fda));
      return this;
   }

   public ScheduleBuilder(Schedule arg0_me405f46c4b3c540d) {
      this.schedule = arg0_me405f46c4b3c540d;
   }

   static class ActivityTransition {
      private final int time;
      private final Activity activity;

      public ActivityTransition(int arg0_m459dcd51420589dc, Activity arg1_m459dcd51420589dc) {
         this.time = arg0_m459dcd51420589dc;
         this.activity = arg1_m459dcd51420589dc;
      }

      public Activity getActivity() {
         return this.activity;
      }

      public int getTime() {
         return this.time;
      }
   }
}
