package britva.client.module.impl.utils.DiscordAll.utils;

import com.sun.jna.Structure;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import sg.DiscordPresenceButton;

public class DiscordRichPresence extends Structure {
   public String largeImageKey;
   public String largeImageText;
   public String smallImageText;
   public String partyPrivacy;
   public long startTimestamp;
   public int instance;
   public String partyId;
   public int partySize;
   public long endTimestamp;
   public String details;
   public String joinSecret;
   public String spectateSecret;
   public String smallImageKey;
   public String matchSecret;
   public String state;
   public int partyMax;
   public String button_url_1;
   public String button_label_1;
   public String button_url_2;
   public String button_label_2;

   public DiscordRichPresence() {
      this.setStringEncoding("UTF-8");
   }

   @Override
   protected List<String> getFieldOrder() {
      return Arrays.asList(
         "state",
         "details",
         "startTimestamp",
         "endTimestamp",
         "largeImageKey",
         "largeImageText",
         "smallImageKey",
         "smallImageText",
         "partyId",
         "partySize",
         "partyMax",
         "partyPrivacy",
         "matchSecret",
         "joinSecret",
         "spectateSecret",
         "button_label_1",
         "button_url_1",
         "button_label_2",
         "button_url_2",
         "instance"
      );
   }

   public static class Builder {
      private final DiscordRichPresence presence = new DiscordRichPresence();

      public DiscordRichPresence.Builder setSmallImage(String key, String text) {
         this.presence.smallImageKey = key;
         this.presence.smallImageText = text;
         return this;
      }

      public DiscordRichPresence.Builder setEndTime(OffsetDateTime time) {
         this.presence.endTimestamp = time.toEpochSecond();
         return this;
      }

      public DiscordRichPresence.Builder setJoinAndSpectateSecrets(String joinSecret, String spectateSecret) {
         if ((this.presence.button_label_1 == null || !this.presence.button_label_1.isEmpty()) && (this.presence.button_label_2 == null || !this.presence.button_label_2.isEmpty())) {
            this.presence.joinSecret = joinSecret;
            this.presence.spectateSecret = spectateSecret;
         }

         return this;
      }

      public DiscordRichPresence.Builder setStartTime(OffsetDateTime time) {
         this.presence.startTimestamp = time.toEpochSecond();
         return this;
      }

      public DiscordRichPresence.Builder setInstance(boolean instance) {
         if ((this.presence.button_label_1 == null || !this.presence.button_label_1.isEmpty()) && (this.presence.button_label_2 == null || !this.presence.button_label_2.isEmpty())) {
            this.presence.instance = instance ? 1 : 0;
         }

         return this;
      }

      public DiscordRichPresence.Builder setParty(String id, int size, int maximum) {
         if ((this.presence.button_label_1 == null || !this.presence.button_label_1.isEmpty()) && (this.presence.button_label_2 == null || !this.presence.button_label_2.isEmpty())) {
            this.presence.partyId = id;
            this.presence.partySize = size;
            this.presence.partyMax = maximum;
         }

         return this;
      }

      public DiscordRichPresence.Builder setButtons(List<sg.DiscordPresenceButton> buttons) {
         if (buttons != null && !buttons.isEmpty()) {
            int buttonCount = Math.min(buttons.size(), 2);
            this.presence.button_label_1 = buttons.get(0).getLabel();
            this.presence.button_url_1 = buttons.get(0).getUrl();
            if (buttonCount == 2) {
               this.presence.button_label_2 = buttons.get(1).getLabel();
               this.presence.button_url_2 = buttons.get(1).getUrl();
            }
         }

         return this;
      }

      public DiscordRichPresence.Builder setLargeImageKey(String key) {
         return this.setLargeImage(key, "");
      }

      public DiscordRichPresence.Builder setState(String state) {
         if (state != null && !state.isEmpty()) {
            this.presence.state = state.substring(0, Math.min(state.length(), 128));
         }

         return this;
      }

      public DiscordRichPresence build() {
         return this.presence;
      }

      public DiscordRichPresence.Builder setLargeImage(String key, String text) {
         this.presence.largeImageKey = key;
         this.presence.largeImageText = text;
         return this;
      }

      public DiscordRichPresence.Builder setSecrets(String matchSecret, String joinSecret, String spectateSecret) {
         if ((this.presence.button_label_1 == null || !this.presence.button_label_1.isEmpty()) && (this.presence.button_label_2 == null || !this.presence.button_label_2.isEmpty())) {
            this.presence.matchSecret = matchSecret;
            this.presence.joinSecret = joinSecret;
            this.presence.spectateSecret = spectateSecret;
         }

         return this;
      }

      public DiscordRichPresence.Builder setEndTimestamp(long timestamp) {
         this.presence.endTimestamp = timestamp;
         return this;
      }

      public DiscordRichPresence.Builder setDetails(String details) {
         if (details != null && !details.isEmpty()) {
            this.presence.details = details.substring(0, Math.min(details.length(), 128));
         }

         return this;
      }

      public DiscordRichPresence.Builder setButton(sg.DiscordPresenceButton button) {
         return this.setButtons(Collections.singletonList(button));
      }

      public DiscordRichPresence.Builder setSmallImageKey(String key) {
         return this.setSmallImage(key, "");
      }

      public void setStartTimestamp(long timestamp) {
         this.presence.startTimestamp = timestamp;
      }

      public void setTwoButtons(sg.DiscordPresenceButton first, sg.DiscordPresenceButton second) {
         this.setButtons(Arrays.asList(first, second));
      }
   }
}
