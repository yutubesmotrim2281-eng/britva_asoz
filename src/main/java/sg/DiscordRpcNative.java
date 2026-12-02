package sg;

import britva.client.module.impl.utils.DiscordAll.utils.DiscordEventHandlers;
import britva.client.module.impl.utils.DiscordAll.utils.DiscordRichPresence;
import com.sun.jna.Library;
import com.sun.jna.Native;

public interface DiscordRpcNative extends Library {
   sg.DiscordRpcNative INSTANCE = Native.loadLibrary("discord-rpc", sg.DiscordRpcNative.class);

   void Discord_RunCallbacks();

   void Discord_Register(String var1, String var2);

   void Discord_Shutdown();

   void Discord_UpdateHandlers(DiscordEventHandlers var1);

   void Discord_UpdateConnection();

   void Discord_Initialize(String var1, DiscordEventHandlers var2, boolean var3, String var4);

   void Discord_UpdatePresence(DiscordRichPresence var1);

   void Discord_RegisterSteamGame(String var1, String var2);

   void Discord_ClearPresence();

   void Discord_Respond(String var1, int var2);

   enum DiscordReply {
      NO(0),
      IGNORE(2),
      YES(1);

      public final int code;

      DiscordReply(int code) {
         this.code = code;
      }

      private static sg.DiscordRpcNative.DiscordReply[] createValues() {
         return new sg.DiscordRpcNative.DiscordReply[]{NO, YES, IGNORE};
      }
   }
}
