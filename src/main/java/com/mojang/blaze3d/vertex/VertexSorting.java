package com.mojang.blaze3d.vertex;

import com.google.common.primitives.Floats;
import it.unimi.dsi.fastutil.ints.IntArrays;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
public interface VertexSorting {
   VertexSorting DISTANCE_TO_ORIGIN = byDistance(0.0F, 0.0F, 0.0F);
   VertexSorting ORTHOGRAPHIC_Z = byDistance(arg0_m60a51c60032c7f62 -> -arg0_m60a51c60032c7f62.z());

   int[] sort(Vector3f[] var1);

   static VertexSorting byDistance(float arg0_ma5964c8293e8754e, float arg1_ma5964c8293e8754e, float arg2_ma5964c8293e8754e) {
      return byDistance(new Vector3f(arg0_ma5964c8293e8754e, arg1_ma5964c8293e8754e, arg2_ma5964c8293e8754e));
   }

   static VertexSorting byDistance(Vector3f arg0_mfd774b3e4eb1534c) {
      return byDistance(arg0_mfd774b3e4eb1534c::distanceSquared);
   }

   static VertexSorting byDistance(VertexSorting.DistanceFunction arg0_m5eb5d5ef9bcbe3ad) {
      return arg1_m15ac1488cc4a3d85 -> {
         float[] local2_1_m15ac1488cc4a3d85 = new float[arg1_m15ac1488cc4a3d85.length];
         int[] local3_2_m15ac1488cc4a3d85 = new int[arg1_m15ac1488cc4a3d85.length];

         for (int local4_3_m15ac1488cc4a3d85 = 0;
            local4_3_m15ac1488cc4a3d85 < arg1_m15ac1488cc4a3d85.length;
            local3_2_m15ac1488cc4a3d85[local4_3_m15ac1488cc4a3d85] = local4_3_m15ac1488cc4a3d85++
         ) {
            local2_1_m15ac1488cc4a3d85[local4_3_m15ac1488cc4a3d85] = arg0_m5eb5d5ef9bcbe3ad.apply(arg1_m15ac1488cc4a3d85[local4_3_m15ac1488cc4a3d85]);
         }

         IntArrays.mergeSort(
            local3_2_m15ac1488cc4a3d85,
            (arg1_m1c75b963b30bf6a9, arg2_m1c75b963b30bf6a9) -> Floats.compare(
               local2_1_m15ac1488cc4a3d85[arg2_m1c75b963b30bf6a9], local2_1_m15ac1488cc4a3d85[arg1_m1c75b963b30bf6a9]
            )
         );
         return local3_2_m15ac1488cc4a3d85;
      };
   }

   @OnlyIn(Dist.CLIENT)
   interface DistanceFunction {
      float apply(Vector3f var1);
   }
}
