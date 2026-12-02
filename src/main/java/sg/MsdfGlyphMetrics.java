package sg;

public final class MsdfGlyphMetrics {
   public final int codePoint;
   public final float atlasX;
   public final float atlasY;
   public final float width;
   public final float height;
   public final float offsetX;
   public final float offsetY;
   public final float advance;
   public final float u0;
   public final float v0;
   public final float u1;
   public final float v1;

   public MsdfGlyphMetrics(
      int codePoint,
      float atlasX,
      float atlasY,
      float width,
      float height,
      float offsetX,
      float offsetY,
      float advance,
      float atlasWidth,
      float atlasHeight
   ) {
      this.codePoint = codePoint;
      this.atlasX = atlasX;
      this.atlasY = atlasY;
      this.width = width;
      this.height = height;
      this.offsetX = offsetX;
      this.offsetY = offsetY;
      this.advance = advance;
      this.u0 = atlasX / atlasWidth;
      this.v0 = atlasY / atlasHeight;
      this.u1 = (atlasX + width) / atlasWidth;
      this.v1 = (atlasY + height) / atlasHeight;
   }
}
