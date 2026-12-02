package baritone.api.utils;

import java.awt.Image;
import java.awt.SystemTray;
import java.awt.Toolkit;
import java.awt.TrayIcon;
import java.awt.TrayIcon.MessageType;
import java.io.IOException;
import org.apache.commons.lang3.SystemUtils;

public class NotificationHelper {
   private static TrayIcon trayIcon;

   private static void windows(String arg0_m839dfd91f4d72d3d, boolean arg1_m839dfd91f4d72d3d) {
      if (SystemTray.isSupported()) {
         try {
            if (trayIcon == null) {
               SystemTray local2_2_m839dfd91f4d72d3d = SystemTray.getSystemTray();
               Image local3_3_m839dfd91f4d72d3d = Toolkit.getDefaultToolkit().createImage("");
               trayIcon = new TrayIcon(local3_3_m839dfd91f4d72d3d, "Baritone");
               trayIcon.setImageAutoSize(true);
               trayIcon.setToolTip("Baritone");
               local2_2_m839dfd91f4d72d3d.add(trayIcon);
            }

            trayIcon.displayMessage("Baritone", arg0_m839dfd91f4d72d3d, arg1_m839dfd91f4d72d3d ? MessageType.ERROR : MessageType.INFO);
         } catch (Exception local2_9_m839dfd91f4d72d3d) {
            local2_9_m839dfd91f4d72d3d.printStackTrace();
         }
      } else {
         System.out.println("SystemTray is not supported");
      }
   }

   private static void mac(String arg0_m1f305ab8e5541084) {
      ProcessBuilder local1_1_m1f305ab8e5541084 = new ProcessBuilder();
      local1_1_m1f305ab8e5541084.command("osascript", "-e", "display notification \"" + arg0_m1f305ab8e5541084 + "\" with title \"Baritone\"");

      try {
         local1_1_m1f305ab8e5541084.start();
      } catch (IOException local2_5_m1f305ab8e5541084) {
         local2_5_m1f305ab8e5541084.printStackTrace();
      }
   }

   private static void linux(String arg0_me9549502eb0aa7f6) {
      ProcessBuilder local1_1_me9549502eb0aa7f6 = new ProcessBuilder();
      local1_1_me9549502eb0aa7f6.command("notify-send", "-a", "Baritone", arg0_me9549502eb0aa7f6);

      try {
         local1_1_me9549502eb0aa7f6.start();
      } catch (IOException local2_5_me9549502eb0aa7f6) {
         local2_5_me9549502eb0aa7f6.printStackTrace();
      }
   }

   public static void notify(String arg0_mbccf3da7e8535645, boolean arg1_mbccf3da7e8535645) {
      if (SystemUtils.IS_OS_WINDOWS) {
         windows(arg0_mbccf3da7e8535645, arg1_mbccf3da7e8535645);
      } else if (SystemUtils.IS_OS_MAC_OSX) {
         mac(arg0_mbccf3da7e8535645);
      } else if (SystemUtils.IS_OS_LINUX) {
         linux(arg0_mbccf3da7e8535645);
      }
   }
}
