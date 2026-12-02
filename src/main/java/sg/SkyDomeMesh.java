package sg;

import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.util.Mth;

public final class SkyDomeMesh {
   private static final float чЩ = 100.0F;
   private static final int чМ = 8;
   private static final int чб = 32;
   private static final float чl = -0.1F;
   private static final float чВ = (float) (Math.PI * 2);
   private static VertexBuffer vertexBuffer;
   private static final float LONGITUDE_DIVISOR_START = 32.0F;
   private static final float LONGITUDE_TURN_START = (float) (Math.PI * 2);
   private static final float LONGITUDE_DIVISOR_END = 32.0F;
   private static final float LONGITUDE_TURN_END = (float) (Math.PI * 2);
   private static final float LATITUDE_DIVISOR = 8.0F;
   private static final float MIN_LATITUDE = -0.1F;
   private static final float MAX_LATITUDE = (float) (Math.PI / 2);
   private static final float HORIZONTAL_RADIUS = 100.0F;
   private static final float VERTICAL_RADIUS = 100.0F;

   private static void vertex(VertexConsumer consumer, float latitude, float longitude) {
      float horizontalRadius = Mth.cos(latitude) * HORIZONTAL_RADIUS;
      consumer.addVertex(
         Mth.cos(longitude) * horizontalRadius,
         Mth.sin(latitude) * VERTICAL_RADIUS,
         Mth.sin(longitude) * horizontalRadius
      );
   }

   private static void build(VertexConsumer consumer) {
      for (int latitudeIndex = 0; latitudeIndex < 8; latitudeIndex++) {
         float lowerLatitude = latitude(latitudeIndex);
         float upperLatitude = latitude(latitudeIndex + 1);

         for (int longitudeIndex = 0; longitudeIndex < 32; longitudeIndex++) {
            float startLongitude = longitudeIndex / LONGITUDE_DIVISOR_START * LONGITUDE_TURN_START;
            float endLongitude = (longitudeIndex + 1) / LONGITUDE_DIVISOR_END * LONGITUDE_TURN_END;
            vertex(consumer, lowerLatitude, startLongitude);
            vertex(consumer, upperLatitude, startLongitude);
            vertex(consumer, upperLatitude, endLongitude);
            vertex(consumer, lowerLatitude, endLongitude);
         }
      }
   }

   public static VertexBuffer get() {
      if (vertexBuffer == null) {
         vertexBuffer = VertexBuffer.uploadStatic(VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION, sg.SkyDomeMesh::build);
      }

      return vertexBuffer;
   }

   private static float latitude(int latitudeIndex) {
      return Mth.lerp(latitudeIndex / LATITUDE_DIVISOR, MIN_LATITUDE, MAX_LATITUDE);
   }
}
