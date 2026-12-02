package net.minecraft.util.profiling;

import java.util.function.Supplier;
import net.minecraft.util.profiling.metrics.MetricCategory;

public interface ProfilerFiller {
   String ROOT = "root";

   void incrementCounter(Supplier<String> var1, int var2);

   void incrementCounter(String var1, int var2);

   void startTick();

   default void incrementCounter(Supplier<String> arg0_m05122ee68e16f037) {
      this.incrementCounter(arg0_m05122ee68e16f037, 1);
   }

   void markForCharting(MetricCategory var1);

   void push(Supplier<String> var1);

   static ProfilerFiller combine(ProfilerFiller arg0_m0379dcedb40ad40b, ProfilerFiller arg1_m0379dcedb40ad40b) {
      if (arg0_m0379dcedb40ad40b == InactiveProfiler.INSTANCE) {
         return arg1_m0379dcedb40ad40b;
      } else {
         return arg1_m0379dcedb40ad40b == InactiveProfiler.INSTANCE
            ? arg0_m0379dcedb40ad40b
            : new ProfilerFiller.CombinedProfileFiller(arg0_m0379dcedb40ad40b, arg1_m0379dcedb40ad40b);
      }
   }

   default void incrementCounter(String arg0_m736fd07b337e2419) {
      this.incrementCounter(arg0_m736fd07b337e2419, 1);
   }

   void popPush(String var1);

   void popPush(Supplier<String> var1);

   void pop();

   default Zone zone(String arg0_m979e931c164eb2da) {
      this.push(arg0_m979e931c164eb2da);
      return new Zone(this);
   }

   void endTick();

   default void setZoneColor(int arg0_mff107db65c2b8fb0) {
   }

   default void addZoneValue(long arg0_m9ca08a116b13060f) {
   }

   default Zone zone(Supplier<String> arg0_m4e8c361981881423) {
      this.push(arg0_m4e8c361981881423);
      return new Zone(this);
   }

   void push(String var1);

   default void addZoneText(String arg0_m6d3b48e840e5f7ce) {
   }

   class CombinedProfileFiller implements ProfilerFiller {
      private final ProfilerFiller first;
      private final ProfilerFiller second;

      @Override
      public void popPush(String arg0_mbb531033a310e115) {
         this.first.popPush(arg0_mbb531033a310e115);
         this.second.popPush(arg0_mbb531033a310e115);
      }

      @Override
      public void addZoneText(String arg0_ma373bb2a04ba2546) {
         this.first.addZoneText(arg0_ma373bb2a04ba2546);
         this.second.addZoneText(arg0_ma373bb2a04ba2546);
      }

      @Override
      public void popPush(Supplier<String> arg0_mf78c81256a630af0) {
         this.first.popPush(arg0_mf78c81256a630af0);
         this.second.popPush(arg0_mf78c81256a630af0);
      }

      @Override
      public void incrementCounter(Supplier<String> arg0_mbc0bd2a9fb095bde, int arg1_mbc0bd2a9fb095bde) {
         this.first.incrementCounter(arg0_mbc0bd2a9fb095bde, arg1_mbc0bd2a9fb095bde);
         this.second.incrementCounter(arg0_mbc0bd2a9fb095bde, arg1_mbc0bd2a9fb095bde);
      }

      @Override
      public void startTick() {
         this.first.startTick();
         this.second.startTick();
      }

      @Override
      public void incrementCounter(String arg0_m58327b72347b8465, int arg1_m58327b72347b8465) {
         this.first.incrementCounter(arg0_m58327b72347b8465, arg1_m58327b72347b8465);
         this.second.incrementCounter(arg0_m58327b72347b8465, arg1_m58327b72347b8465);
      }

      @Override
      public void push(Supplier<String> arg0_ma732f6f10640b373) {
         this.first.push(arg0_ma732f6f10640b373);
         this.second.push(arg0_ma732f6f10640b373);
      }

      @Override
      public void pop() {
         this.first.pop();
         this.second.pop();
      }

      @Override
      public void markForCharting(MetricCategory arg0_m83fb9a2e7a2c80fb) {
         this.first.markForCharting(arg0_m83fb9a2e7a2c80fb);
         this.second.markForCharting(arg0_m83fb9a2e7a2c80fb);
      }

      public CombinedProfileFiller(ProfilerFiller arg0_mcc97b330741f9201, ProfilerFiller arg1_mcc97b330741f9201) {
         this.first = arg0_mcc97b330741f9201;
         this.second = arg1_mcc97b330741f9201;
      }

      @Override
      public void addZoneValue(long arg0_ma03b63a1f31c165d) {
         this.first.addZoneValue(arg0_ma03b63a1f31c165d);
         this.second.addZoneValue(arg0_ma03b63a1f31c165d);
      }

      @Override
      public void push(String arg0_m1efda08b84a95025) {
         this.first.push(arg0_m1efda08b84a95025);
         this.second.push(arg0_m1efda08b84a95025);
      }

      @Override
      public void endTick() {
         this.first.endTick();
         this.second.endTick();
      }

      @Override
      public void setZoneColor(int arg0_mbb53a6b21ea59eb3) {
         this.first.setZoneColor(arg0_mbb53a6b21ea59eb3);
         this.second.setZoneColor(arg0_mbb53a6b21ea59eb3);
      }
   }
}
