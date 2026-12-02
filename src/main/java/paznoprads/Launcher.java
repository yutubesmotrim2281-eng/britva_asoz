package paznoprads;

import java.lang.reflect.InvocationTargetException;

public final class Launcher {
   public static void main(String[] arguments) {
      System.setProperty("minecraft.launcher.brand", "cracked by @paznoprads");

      try {
         Class mainClass = Class.forName("net.minecraft.client.main.Main");
         mainClass.getMethod("main", String[].class).invoke(null, (Object) arguments);
      } catch (Throwable launchFailure) {
         Throwable reportedFailure = launchFailure;
         if (launchFailure instanceof InvocationTargetException && launchFailure.getCause() != null) {
            reportedFailure = launchFailure.getCause();
         }

         System.err.println("Клиент не запущен: " + reportedFailure);
         reportedFailure.printStackTrace();
         System.exit(1);
      }
   }
}
