package sg;

import com.sun.jna.Callback;

public interface DiscordDisconnectedCallback extends Callback {
   void apply(int code, String message);
}
