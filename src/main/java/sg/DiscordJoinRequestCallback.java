package sg;

import britva.client.module.impl.utils.DiscordAll.utils.DiscordUser;
import com.sun.jna.Callback;

public interface DiscordJoinRequestCallback extends Callback {
   void apply(DiscordUser user);
}
