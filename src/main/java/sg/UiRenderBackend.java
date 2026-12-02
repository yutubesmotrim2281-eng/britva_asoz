package sg;

public interface UiRenderBackend {
   void popTransform();

   default void setGlowTint(int color) {
   }

   default void setGlowStrength(float glowStrength) {
   }

   void setTextSlant(float textSlant);

   void drawEffectIcon(Object effect, float x, float y, float size, float alpha);

   void drawSkinFace(Object skin, float x, float y, float size, float cornerRadius, float alpha);

   default void setClip(
      float x, float y, float width, float height, float bottomFeather
   ) {
   }

   void drawRoundedStroke(float x, float y, float width, float height, float cornerRadius, float thickness, int color);

   void drawMaterialPanel(float x, float y, float width, float height, float cornerRadius);

   default void setUniformReveal(boolean uniformReveal) {
   }

   default void popTranslation() {
      this.popTransform();
      this.popTransform();
   }

   void drawBlurredRoundedRect(float x, float y, float width, float height, float cornerRadius, float blurRadius, int color);

   void drawTwoColorRoundedRect(float x, float y, float width, float height, float cornerRadius, int topColor, int bottomColor);

   default void drawText(
      String text, float x, float y, float fontSize, int color
   ) {
      this.drawText(text, x, y, fontSize, color, 0.0F);
   }

   default void drawPathStroke(
      sg.UiStrokePath path,
      sg.PathStrokeParameters parameters,
      float scale,
      float phase,
      float alpha
   ) {
   }

   default void setReveal(
      float progress, float x, float y, float width, float height
   ) {
      this.setAlpha(progress);
   }

   void drawIcon(int glyphId, float x, float y, float size, int color);

   default float revealProgress() {
      return 1.0F;
   }

   float textWidth(String text, float fontSize);

   void pushScale(float pivotX, float pivotY, float scale);

   default void drawAnimatedContour(
      sg.UiContourGeometry geometry,
      sg.ContourAnimationParameters parameters,
      float scale,
      float alpha,
      float bendFraction,
      float phase
   ) {
   }

   float blur();

   void drawMergedMaterialPanel(float x, float y, float width, float height, float cornerRadius, float mergeDistance);

   default float textWidth(String text, float fontSize, float letterSpacing) {
      return text != null && !text.isEmpty()
         ? this.textWidth(text, fontSize)
            + letterSpacing * (text.codePointCount(0, text.length()) - 1)
         : 0.0F;
   }

   void setBlur(float blurRadius);

   default void clearClip() {
   }

   void drawRoundedRect(float x, float y, float width, float height, float cornerRadius, int color);

   default void pushTranslation(float offsetX, float offsetY) {
      this.pushScale(-offsetX, -offsetY, 2.0F);
      this.pushScale(0.0F, 0.0F, 0.5F);
   }

   default void setPathMaskRectangles(float[] rectangles, int rectangleCount) {
   }

   void flush();

   void submitItems(sg.UiRenderBackend.ItemPass itemPass);

   float alpha();

   default Object itemKey(Object item) {
      return item;
   }

   void drawText(String text, float x, float y, float fontSize, int color, float letterSpacing);

   void drawCenteredCircle(float centerX, float centerY, float diameter, int color);

   float textSlant();

   default float glowStrength() {
      return 0.0F;
   }

   default void drawRoundedGlow(
      float x,
      float y,
      float width,
      float height,
      float cornerRadius,
      int color,
      float strength
   ) {
   }

   default void setRoundedClip(
      float x,
      float y,
      float width,
      float height,
      float topFeather,
      float bottomFeather
   ) {
      this.setClip(x, y, width, height, bottomFeather);
   }

   void setAlpha(float alpha);

   interface ItemPass {
      void collectItems(sg.UiRenderBackend.ItemSink sink);
   }

   interface ItemSink {
      void drawItem(Object item, float x, float y, float size, float alpha);
   }
}
