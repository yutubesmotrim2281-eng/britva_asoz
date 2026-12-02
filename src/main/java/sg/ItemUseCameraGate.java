package sg;

import britva.client.module.impl.combat.AutoSwap;
import britva.client.module.impl.utils.FTHelper;
import britva.client.module.impl.utils.SplashHelper;

public final class ItemUseCameraGate {
   private static boolean isSplashHelperActive() {
      try {
         SplashHelper splashHelper = SplashHelper.INSTANCE;
         return splashHelper != null && splashHelper.isBusy();
      } catch (Throwable splashStatusFailure) {
         return false;
      }
   }

   public static boolean shouldFollowCamera() {
      return isFunTimeHelperActive() || isSplashHelperActive() || isAutoSwapActive();
   }

   private static boolean isFunTimeHelperActive() {
      try {
         FTHelper funTimeHelper = FTHelper.INSTANCE;
         return funTimeHelper != null && funTimeHelper.isBusy();
      } catch (Throwable funTimeStatusFailure) {
         return false;
      }
   }

   private static boolean isAutoSwapActive() {
      try {
         AutoSwap autoSwap = AutoSwap.INSTANCE.get();
         return autoSwap != null && autoSwap.isSwapActive();
      } catch (Throwable autoSwapStatusFailure) {
         return false;
      }
   }

   private ItemUseCameraGate() {
   }
}
