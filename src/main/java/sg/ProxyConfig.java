package sg;

import com.google.gson.annotations.SerializedName;

public class ProxyConfig {
   @SerializedName("IP:PORT")
   public String address = "";
   @SerializedName("Ь")
   public sg.ProxyConfig.ProxyType type = sg.ProxyConfig.ProxyType.SOCKS5;
   @SerializedName("西х")
   public String username = "";
   @SerializedName("西Ы")
   public String password = "";
   private static final String PORT_SEPARATOR = ":";
   private static final String HOST_SEPARATOR = ":";

   public ProxyConfig(boolean socks4, String address, String username, String password) {
      this.type = socks4 ? sg.ProxyConfig.ProxyType.SOCKS4 : sg.ProxyConfig.ProxyType.SOCKS5;
      this.address = address;
      this.username = username;
      this.password = password;
   }

   public ProxyConfig() {
   }

   public int getPort() {
      return Integer.parseInt(this.address.split(PORT_SEPARATOR)[1]);
   }

   public String getHost() {
      return this.address.split(HOST_SEPARATOR)[0];
   }

   public enum ProxyType {
      SOCKS4,
      SOCKS5;
   }
}
