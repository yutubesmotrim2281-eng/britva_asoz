package sg;

import java.io.Serializable;
import lombok.Generated;

public class DiscordPresenceButton implements Serializable {
   private final String url;
   private final String label;

   @Generated
   public String getUrl() {
      return this.url;
   }

   protected DiscordPresenceButton(String label, String url) {
      this.label = label;
      this.url = url;
   }

   @Generated
   public String getLabel() {
      return this.label;
   }

   public static sg.DiscordPresenceButton of(String label, String url) {
      label = label.substring(0, Math.min(label.length(), 31));
      return new sg.DiscordPresenceButton(label, url);
   }
}
