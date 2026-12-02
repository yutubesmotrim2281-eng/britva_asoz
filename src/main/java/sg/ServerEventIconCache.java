package sg;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.texture.DynamicTexture;

public final class ServerEventIconCache {
   private static final Map<String, Integer> textureIds = new HashMap<>();
   private static int remainingLoads;

   public static void beginFrame() {
      remainingLoads = 1;
   }

   private ServerEventIconCache() {
   }

   public static int getTextureId(sg.ServerEventKind kind) {
      if (kind == null) {
         return 0;
      }

      Integer cachedId = textureIds.get(kind.getIconFilename());
      if (cachedId != null) {
         return cachedId;
      }

      if (remainingLoads <= 0) {
         return 0;
      }

      remainingLoads--;
      DynamicTexture texture = sg.ClientTextureCache.get("events/" + kind.getIconFilename());
      int textureId = texture == null ? 0 : texture.getId();
      textureIds.put(kind.getIconFilename(), textureId);
      return textureId;
   }
}
