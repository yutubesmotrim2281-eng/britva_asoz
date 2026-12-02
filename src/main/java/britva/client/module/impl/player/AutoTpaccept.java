package britva.client.module.impl.player;

import britva.client.BritvaClient;
import britva.client.bot.BotSessionManager;
import britva.client.event.Subscribe;
import britva.client.event.impl.EventPacket;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.setting.BooleanSetting;
import britva.client.util.time.Stopwatch;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;

public class AutoTpaccept extends Module {
   public final BooleanSetting friendsOnly;
   private static final String[] REQUEST_MARKERS = new String[]{AutoTpaccept.REQUEST_MARKER_ENGLISH, AutoTpaccept.REQUEST_MARKER_RUSSIAN, AutoTpaccept.REQUEST_TO_YOU_MARKER, AutoTpaccept.REQUEST_TO_YOU_ALTERNATE_MARKER};
   private final Stopwatch acceptTimer;
   private static final String MODULE_NAME = "AutoTpaccept";
   private static final String DESCRIPTION = "Автоматически принимает тп";
   private static final String FRIENDS_ONLY_LABEL = "Только друзья";
   private static final double ACCEPT_DELAY_MILLIS = 2000.0;
   private static final String ACCEPT_COMMAND = "tpaccept";
   private static final String REQUEST_MARKER_ENGLISH = "has requested teleport";
   private static final String REQUEST_MARKER_RUSSIAN = "просит телепортироваться";
   private static final String REQUEST_TO_YOU_MARKER = "хочет телепортироваться к вам";
   private static final String REQUEST_TO_YOU_ALTERNATE_MARKER = "просит к вам телепортироваться";

   private boolean containsFriendName(String message) {
      for (String friend : BritvaClient.getInstance().getFriendManager().getFriends()) {
         if (message.contains(friend.toLowerCase(Locale.ROOT))) {
            return true;
         }
      }

      return false;
   }

   public AutoTpaccept() {
      super(MODULE_NAME, Category.Player, -1, DESCRIPTION);
      this.friendsOnly = new BooleanSetting(FRIENDS_ONLY_LABEL, true);
      this.acceptTimer = new Stopwatch();
      this.addSettings(this.friendsOnly);
   }

   @Subscribe
   public void onPacket(EventPacket event) {
      if (event.getPacket() instanceof ClientboundSystemChatPacket packet) {
         Component content = packet.content();
         String message = content.getString().toLowerCase().trim();
         if (this.isTeleportRequest(message)) {
            BotSessionManager.getInstance().executeInCurrentSessionContext(() -> {
               if (mc.player != null && mc.level != null) {
                  if (!this.friendsOnly.getValue() || this.containsFriendName(message)) {
                     if (this.acceptTimer.hasElapsed(ACCEPT_DELAY_MILLIS, true)) {
                        mc.player.connection.sendCommand(ACCEPT_COMMAND);
                     }
                  }
               }
            });
         }
      }
   }

   private boolean isTeleportRequest(String message) {
      for (String marker : REQUEST_MARKERS) {
         if (message.contains(marker)) {
            return true;
         }
      }

      return false;
   }
}
