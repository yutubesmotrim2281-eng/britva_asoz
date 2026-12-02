package sg;

import com.sun.jna.Callback;

public interface DiscordSpectateGameCallback extends Callback {
   void apply(String secret);
}
