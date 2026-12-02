package com.mojang.blaze3d.vertex;

import java.nio.ByteOrder;
import org.joml.Vector3f;

final class VertexConsumerScratch {
   static final boolean LITTLE_ENDIAN = ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN;
   static final float[] DEFAULT_BRIGHTNESS = new float[]{1.0F, 1.0F, 1.0F, 1.0F};
   private static final ThreadLocal<VertexConsumerScratch> LOCAL = ThreadLocal.withInitial(VertexConsumerScratch::new);
   final Vector3f bulkNormal = new Vector3f();
   final Vector3f bulkPosition = new Vector3f();
   final Vector3f vertexPosition = new Vector3f();
   final Vector3f vertexNormal = new Vector3f();

   static VertexConsumerScratch current() {
      return LOCAL.get();
   }

   private VertexConsumerScratch() {
   }
}
