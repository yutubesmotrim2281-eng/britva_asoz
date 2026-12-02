package sg;

import net.minecraft.client.gui.components.Button;

public class ProxyState {
   public static boolean enabled = false;
   public static sg.ProxyConfig selectedProxy = new sg.ProxyConfig();
   public static sg.ProxyConfig connectedProxy = new sg.ProxyConfig();
   public static Button proxyButton;
   private static final String NO_PROXY_LABEL = "none";

   public static String getConnectedHostLabel() {
      return connectedProxy.address.isEmpty() ? NO_PROXY_LABEL : connectedProxy.getHost();
   }
}
