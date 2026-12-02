package sg;

public enum UiIcon {
   PIN('A'),
   PUZZLE('B'),
   EYE('C'),
   TRIANGLE('D'),
   GAMEPAD('E'),
   SWORD('F'),
   ACCOUNT('G'),
   KEYBOARD('H'),
   CHECK('I'),
   DOCUMENT('J'),
   CONTRAST('K'),
   COMPUTER('L'),
   SEARCH('M'),
   FOLDER('N'),
   PEOPLE('O'),
   CALENDAR('P'),
   PICKER('Q'),
   PALETTE('R'),
   MAGIC('S'),
   GLOBE('T'),
   TIMER('U'),
   TRASH('V'),
   WIFI('W'),
   DONE('X'),
   SPARKLES('Y'),
   CLOSE('Z'),
   CHEVRON('['),
   CLOUD('\\'),
   MONITOR(']'),
   SOUND('W', (float) (Math.PI / 2));

   private final int glyph;
   private final float rotationRadians;

   UiIcon(char glyph) {
      this(glyph, 0.0F);
   }

   UiIcon(char glyph, float rotationRadians) {
      this.glyph = glyph;
      this.rotationRadians = rotationRadians;
   }

   public void drawGlyph(float x, float y, float size, int color) {
      sg.UiRenderer.drawIcon(this.glyph, x, y, size, this.rotationRadians, color);
   }

   public void drawBadge(
      float x, float y, float size, int backgroundColor, int glyphColor
   ) {
      sg.UiRenderer.drawRoundedRect(
         x,
         y,
         size,
         size,
         sg.CornerRadii.all(size * 0.26F),
         backgroundColor
      );
      float glyphSize = size * 0.62F;
      this.drawGlyph(
         x + (size - glyphSize) / 2.0F,
         y + (size - glyphSize) / 2.0F,
         glyphSize,
         glyphColor
      );
   }
}
