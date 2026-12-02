package sg;

import com.sun.jna.Callback;

public interface DiscordErrorCallback extends Callback {
   void apply(int code, String message);
}
