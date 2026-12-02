package britva.client.util.math;

public class MutableVec2 {
   public static final MutableVec2 ZERO = new MutableVec2(0.0F, 0.0F);
   public static final MutableVec2 ONE = new MutableVec2(1.0F, 1.0F);
   public static final MutableVec2 UNIT_X = new MutableVec2(1.0F, 0.0F);
   public static final MutableVec2 NEG_UNIT_X = new MutableVec2(MutableVec2.NEGATIVE_UNIT_X, 0.0F);
   public static final MutableVec2 UNIT_Y = new MutableVec2(0.0F, 1.0F);
   public static final MutableVec2 NEG_UNIT_Y = new MutableVec2(0.0F, MutableVec2.NEGATIVE_UNIT_Y);
   public static final MutableVec2 MAX = new MutableVec2(MutableVec2.MAX_X, MutableVec2.MAX_Y);
   public static final MutableVec2 MIN = new MutableVec2(MutableVec2.MIN_X, MutableVec2.MIN_Y);
   public float x;
   public float y;
   private static final float NEGATIVE_UNIT_X = -1.0F;
   private static final float NEGATIVE_UNIT_Y = -1.0F;
   private static final float MAX_X = Float.MAX_VALUE;
   private static final float MAX_Y = Float.MAX_VALUE;
   private static final float MIN_X = Float.MIN_VALUE;
   private static final float MIN_Y = Float.MIN_VALUE;

   public boolean equals(MutableVec2 other) {
      return this.x == other.x && this.y == other.y;
   }

   public MutableVec2(float x, float y) {
      this.x = x;
      this.y = y;
   }

   public void set(float x, float y) {
      this.x = x;
      this.y = y;
   }
}
