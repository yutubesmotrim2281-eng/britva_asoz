package britva.client.module.impl.utils.DiscordAll.utils;

import com.sun.jna.Structure;
import java.util.Arrays;
import java.util.List;
import sg.DiscordJoinRequestCallback;
import sg.DiscordDisconnectedCallback;
import sg.DiscordErrorCallback;
import sg.DiscordJoinGameCallback;
import sg.DiscordSpectateGameCallback;
import sg.DiscordReadyCallback;

public class DiscordEventHandlers extends Structure {
   public sg.DiscordDisconnectedCallback disconnected;
   public sg.DiscordJoinRequestCallback joinRequest;
   public sg.DiscordSpectateGameCallback spectateGame;
   public sg.DiscordReadyCallback ready;
   public sg.DiscordErrorCallback errored;
   public sg.DiscordJoinGameCallback joinGame;

   @Override
   protected List<String> getFieldOrder() {
      return Arrays.asList("ready", "disconnected", "errored", "joinGame", "spectateGame", "joinRequest");
   }

   public static class Builder {
      private final DiscordEventHandlers handlers = new DiscordEventHandlers();

      public DiscordEventHandlers.Builder setJoinGame(sg.DiscordJoinGameCallback callback) {
         this.handlers.joinGame = callback;
         return this;
      }

      public DiscordEventHandlers.Builder setJoinRequest(sg.DiscordJoinRequestCallback callback) {
         this.handlers.joinRequest = callback;
         return this;
      }

      public DiscordEventHandlers.Builder setReady(sg.DiscordReadyCallback callback) {
         this.handlers.ready = callback;
         return this;
      }

      public DiscordEventHandlers.Builder setSpectateGame(sg.DiscordSpectateGameCallback callback) {
         this.handlers.spectateGame = callback;
         return this;
      }

      public DiscordEventHandlers build() {
         return this.handlers;
      }

      public DiscordEventHandlers.Builder setErrored(sg.DiscordErrorCallback callback) {
         this.handlers.errored = callback;
         return this;
      }

      public DiscordEventHandlers.Builder setDisconnected(sg.DiscordDisconnectedCallback callback) {
         this.handlers.disconnected = callback;
         return this;
      }
   }
}
