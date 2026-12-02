package sg;

import britva.client.bot.BotSession;
import britva.client.bot.BotSessionManager;

public final class SessionResourcePackState {
   public static void setAccepted(boolean accepted) {
      if (BotSessionManager.getInstance().getCurrentOwnerKey() instanceof BotSession session) {
         session.setResourcePackAccepted(accepted);
      }
   }

   public static boolean isAccepted() {
      if (BotSessionManager.getInstance().getCurrentOwnerKey() instanceof BotSession session) {
         Boolean accepted = session.getResourcePackAccepted();
         if (accepted != null) {
            return accepted;
         }
      }

      return BotSessionManager.hasServerResourcePack();
   }

   private SessionResourcePackState() {
   }
}
