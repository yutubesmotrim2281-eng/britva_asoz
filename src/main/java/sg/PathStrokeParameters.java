package sg;

public record PathStrokeParameters(
   float width, float dash, float gap, int color, int mode, float zoom, float chroma, float edge, float band, float shadow, float sheen, float highlight
) {
   public static final int CLASSIC = 0;
   public static final int CAPSULE = 1;
   public static final int HALO = 2;
   public static final int CLEAN = 3;
}
