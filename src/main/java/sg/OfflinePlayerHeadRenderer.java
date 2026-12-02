package sg;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.DefaultPlayerSkin;

public final class OfflinePlayerHeadRenderer {
   private static final float FACE_U_MIN = 0.125F;
   private static final float FACE_V_MIN = 0.125F;
   private static final float FACE_U_MAX = 0.25F;
   private static final float FACE_V_MAX = 0.25F;
   private static final float HAT_U_MIN = 0.625F;
   private static final float HAT_V_MIN = 0.125F;
   private static final float HAT_U_MAX = 0.75F;
   private static final float HAT_V_MAX = 0.25F;

   private OfflinePlayerHeadRenderer() {
   }

   public static void draw(
      String name,
      float x,
      float y,
      float size,
      float radius,
      float alpha
   ) {
      if (!(alpha <= 0.0F)) {
         UUID offlineUuid = UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8));
         int skinTextureId = Minecraft.getInstance()
            .getTextureManager()
            .getTexture(DefaultPlayerSkin.get(offlineUuid).texture())
            .getId();
         sg.CornerRadii cornerRadii = sg.CornerRadii.all(radius);
         sg.UiRenderer.drawImageRegion(
            skinTextureId,
            x,
            y,
            size,
            size,
            cornerRadii,
            alpha,
            FACE_U_MIN,
            FACE_V_MIN,
            FACE_U_MAX,
            FACE_V_MAX,
            true
         );
         sg.UiRenderer.drawImageRegion(
            skinTextureId,
            x,
            y,
            size,
            size,
            cornerRadii,
            alpha,
            HAT_U_MIN,
            HAT_V_MIN,
            HAT_U_MAX,
            HAT_V_MAX,
            true
         );
      }
   }
}
