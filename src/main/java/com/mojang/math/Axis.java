package com.mojang.math;

import org.joml.Quaternionf;
import org.joml.Vector3f;

@FunctionalInterface
public interface Axis {
   com.mojang.math.Axis XN = arg0_mf75d6b2c1c6422a0 -> new Quaternionf().rotationX(-arg0_mf75d6b2c1c6422a0);
   com.mojang.math.Axis XP = arg0_md8227a26147f63bb -> new Quaternionf().rotationX(arg0_md8227a26147f63bb);
   com.mojang.math.Axis YN = arg0_m2090128e7c39296a -> new Quaternionf().rotationY(-arg0_m2090128e7c39296a);
   com.mojang.math.Axis YP = arg0_mb1fc41ae577e2e87 -> new Quaternionf().rotationY(arg0_mb1fc41ae577e2e87);
   com.mojang.math.Axis ZN = arg0_me85f5f1862581cb2 -> new Quaternionf().rotationZ(-arg0_me85f5f1862581cb2);
   com.mojang.math.Axis ZP = arg0_mbd396d35f6bbc6b7 -> new Quaternionf().rotationZ(arg0_mbd396d35f6bbc6b7);

   static com.mojang.math.Axis of(Vector3f arg0_ma8574ff0be8d765a) {
      return arg1_mf41b5ea9e73d8e5b -> new Quaternionf().rotationAxis(arg1_mf41b5ea9e73d8e5b, arg0_ma8574ff0be8d765a);
   }

   default Quaternionf rotationDegrees(float arg0_m4b1542324d474858) {
      return this.rotation(arg0_m4b1542324d474858 * (float) (Math.PI / 180.0));
   }

   Quaternionf rotation(float var1);
}
