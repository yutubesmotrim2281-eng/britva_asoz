package sg;

import com.sun.jna.Callback;

public interface DiscordJoinGameCallback extends Callback {
   void apply(String secret);
}
