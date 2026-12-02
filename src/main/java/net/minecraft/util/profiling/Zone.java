package net.minecraft.util.profiling;

import java.util.function.Supplier;
import javax.annotation.Nullable;

public class Zone implements AutoCloseable {
   public static final Zone INACTIVE = new Zone(null);
   @Nullable
   private final ProfilerFiller profiler;

   public Zone setColor(int arg0_maa651d8dee5933f6) {
      if (this.profiler != null) {
         this.profiler.setZoneColor(arg0_maa651d8dee5933f6);
      }

      return this;
   }

   Zone(@Nullable ProfilerFiller arg0_mced0e933e9a73e4c) {
      this.profiler = arg0_mced0e933e9a73e4c;
   }

   public Zone addValue(long arg0_mbcec6da758c9b7fb) {
      if (this.profiler != null) {
         this.profiler.addZoneValue(arg0_mbcec6da758c9b7fb);
      }

      return this;
   }

   public Zone addText(Supplier<String> arg0_m8914fe177620147b) {
      if (this.profiler != null) {
         this.profiler.addZoneText(arg0_m8914fe177620147b.get());
      }

      return this;
   }

   public Zone addText(String arg0_m370770c6a8f1128e) {
      if (this.profiler != null) {
         this.profiler.addZoneText(arg0_m370770c6a8f1128e);
      }

      return this;
   }

   @Override
   public void close() {
      if (this.profiler != null) {
         this.profiler.pop();
      }
   }
}
