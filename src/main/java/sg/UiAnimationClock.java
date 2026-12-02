package sg;

public final class UiAnimationClock {
   private static sg.UiAnimationClock.Source source = System::nanoTime;
   private static final long NANOS_PER_MILLISECOND = 1000000L;

   public static void setSource(sg.UiAnimationClock.Source clockSource) {
      source = clockSource == null ? System::nanoTime : clockSource;
   }

   public static long nanoTime() {
      return source.nanoTime();
   }

   private UiAnimationClock() {
   }

   public static long millis() {
      return nanoTime() / NANOS_PER_MILLISECOND;
   }

   public interface Source {
      long nanoTime();
   }
}
