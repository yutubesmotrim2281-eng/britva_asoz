package net.minecraft.util.profiling;

import java.nio.file.Path;
import java.util.List;

public interface ProfileResults {
   char PATH_SEPARATOR = '\u001e';

   String getProfilerResults();

   static String demanglePath(String var0) {
      return var0.replace('\u001e', '.');
   }

   int getEndTimeTicks();

   int getStartTimeTicks();

   boolean saveResults(Path var1);

   default int getTickDuration() {
      return this.getEndTimeTicks() - this.getStartTimeTicks();
   }

   long getStartTimeNano();

   List<ResultField> getTimes(String var1);

   long getEndTimeNano();

   default long getNanoDuration() {
      return this.getEndTimeNano() - this.getStartTimeNano();
   }
}
