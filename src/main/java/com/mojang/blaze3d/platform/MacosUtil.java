package com.mojang.blaze3d.platform;

import ca.weblite.objc.Client;
import ca.weblite.objc.NSObject;
import com.sun.jna.Pointer;
import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.lwjgl.glfw.GLFWNativeCocoa;

@OnlyIn(Dist.CLIENT)
public class MacosUtil {
   public static final boolean IS_MACOS = System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("mac");
   private static final int NS_RESIZABLE_WINDOW_MASK = 8;
   private static final int NS_FULL_SCREEN_WINDOW_MASK = 16384;

   private static Optional<NSObject> getNsWindow(long arg0_m5dd9c7ab95bee8fb) {
      long local2_1_m5dd9c7ab95bee8fb = GLFWNativeCocoa.glfwGetCocoaWindow(arg0_m5dd9c7ab95bee8fb);
      return local2_1_m5dd9c7ab95bee8fb != 0L ? Optional.of(new NSObject(new Pointer(local2_1_m5dd9c7ab95bee8fb))) : Optional.empty();
   }

   private static long getStyleMask(NSObject arg0_m2791b9b3fa9cbba3) {
      return (Long)arg0_m2791b9b3fa9cbba3.sendRaw("styleMask");
   }

   public static void exitNativeFullscreen(long arg0_m014d292ef05c988a) {
      getNsWindow(arg0_m014d292ef05c988a).filter(MacosUtil::isInNativeFullscreen).ifPresent(MacosUtil::toggleNativeFullscreen);
   }

   private static boolean isInNativeFullscreen(NSObject arg0_m0a1f73d720fba4b9) {
      return (getStyleMask(arg0_m0a1f73d720fba4b9) & 16384L) != 0L;
   }

   public static void clearResizableBit(long arg0_m6018bfdde7e34689) {
      getNsWindow(arg0_m6018bfdde7e34689).ifPresent(arg0_m744eed3ad9befc98 -> {
         long local1_1_m744eed3ad9befc98 = getStyleMask(arg0_m744eed3ad9befc98);
         arg0_m744eed3ad9befc98.send("setStyleMask:", local1_1_m744eed3ad9befc98 & -9L);
      });
   }

   private static void toggleNativeFullscreen(NSObject arg0_m893a877c4d4a51cf) {
      arg0_m893a877c4d4a51cf.send("toggleFullScreen:", Pointer.NULL);
   }

   public static void loadIcon(IoSupplier<InputStream> arg0_mb40df269d713875e) throws IOException {
      try (InputStream local1_1_mb40df269d713875e = arg0_mb40df269d713875e.get()) {
         String local2_2_mb40df269d713875e = Base64.getEncoder().encodeToString(local1_1_mb40df269d713875e.readAllBytes());
         Client local3_3_mb40df269d713875e = Client.getInstance();
         Object local4_4_mb40df269d713875e = local3_3_mb40df269d713875e.sendProxy("NSData", "alloc")
            .send("initWithBase64Encoding:", local2_2_mb40df269d713875e);
         Object local5_5_mb40df269d713875e = local3_3_mb40df269d713875e.sendProxy("NSImage", "alloc").send("initWithData:", local4_4_mb40df269d713875e);
         local3_3_mb40df269d713875e.sendProxy("NSApplication", "sharedApplication").send("setApplicationIconImage:", local5_5_mb40df269d713875e);
      }
   }
}
