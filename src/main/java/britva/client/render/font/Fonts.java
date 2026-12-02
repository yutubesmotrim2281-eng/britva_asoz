package britva.client.render.font;

import java.util.HashMap;
import java.util.Map;
import lombok.Generated;
import net.minecraft.client.Minecraft;

public enum Fonts {
   ICONS("icons.ttf"),
   V8("v8.ttf"),
   ICON("icon.ttf"),
   ICONS_NEW("brticon.ttf"),
   SUS_MEDIUM("susMedium.ttf"),
   JOST_REGULAR("jost_reg.ttf"),
   SIM("SIM.ttf"),
   SUS_REGULAR("susRegular.ttf");

   public final String resourceName;
   public final Map<Float, FontRenderer> sizes = new HashMap<>();
   private float lastGuiScale = -1.0F;

   public static float getGuiScale() {
      float guiScale = 2.0F;

      try {
         guiScale = (float)Minecraft.getInstance().getWindow().getGuiScale();
      } catch (Throwable unavailableWindow) {
      }

      if (guiScale <= 0.0F) {
         guiScale = 2.0F;
      }

      return Math.max(2.0F, guiScale);
   }

   public static float roundSize(float size) {
      return Math.round(size * 10.0F) / 10.0F;
   }

   public FontRenderer get(float size) {
      float guiScale = getGuiScale();
      if (guiScale != this.lastGuiScale) {
         this.sizes.clear();
         this.lastGuiScale = guiScale;
      }

      float roundedSize = roundSize(size);
      return this.sizes
         .computeIfAbsent(
            roundedSize, cachedFontSize -> new FontRenderer(this.resourceName, cachedFontSize, guiScale)
         );
   }

   @Generated
   Fonts(String resourceName) {
      this.resourceName = resourceName;
   }
}
