package britva.client.module.api;

import lombok.Generated;

public enum Category {
   Combat("b"),
   Movement("h"),
   Render("k"),
   Player("i"),
   Utils("d");

   private final String iconGlyph;

   Category(String iconGlyph) {
      this.iconGlyph = iconGlyph;
   }

   @Generated
   public String getIconGlyph() {
      return this.iconGlyph;
   }
}
