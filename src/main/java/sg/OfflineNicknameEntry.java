package sg;

import com.google.gson.annotations.SerializedName;

public class OfflineNicknameEntry {
   public static final String NICK_KEY = "nick";
   public static final String CURRENT_KEY = "current";
   public static final String TIME_KEY = "time";
   @SerializedName("nick")
   public String nickname;
   @SerializedName("current")
   public boolean current;
   @SerializedName("time")
   public long selectedAt;

   public OfflineNicknameEntry(String nickname, boolean current, long selectedAt) {
      this.nickname = nickname;
      this.current = current;
      this.selectedAt = selectedAt;
   }
}
