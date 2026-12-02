package sg;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.util.Mth;

public final class FibonacciSphereMeshCache {
   public static final double RADIUS = 0.5;
   private static final int MAX_CACHE_ENTRIES = 8;
   private static final Map<Integer, sg.FibonacciSphereMeshCache.Mesh> meshes = new LinkedHashMap<>();
   private static final double GOLDEN_ANGLE_PI = Math.PI;
   private static final double GOLDEN_ANGLE_OFFSET = 3.0;
   private static final double GOLDEN_ANGLE_RADICAND = 5.0;
   private static final double UNIT_DIAMETER = 2.0;
   private static final double SAMPLE_MIDPOINT_OFFSET = 0.5;
   private static final double X_RADIUS = 0.5;
   private static final double Y_RADIUS = 0.5;
   private static final double Z_RADIUS = 0.5;
   private static final double INITIAL_VOLUME_EPSILON = 1.0E-9;
   private static final double FACE_VISIBILITY_EPSILON = 1.0E-12;
   private static final long EDGE_INDEX_MASK = 4294967295L;

   private static long packEdge(int from, int to) {
      return (long)from << 32 | to & EDGE_INDEX_MASK;
   }

   public static synchronized sg.FibonacciSphereMeshCache.Mesh get(int samples) {
      int sampleCount = Mth.clamp(samples, 12, 200);
      sg.FibonacciSphereMeshCache.Mesh cached = meshes.get(sampleCount);
      if (cached != null) {
         return cached;
      }

      sg.FibonacciSphereMeshCache.Mesh generated = generate(sampleCount);
      if (meshes.size() >= 8) {
         meshes.remove(meshes.keySet().iterator().next());
      }

      meshes.put(sampleCount, generated);
      return generated;
   }

   private static int[][] buildHullEdges(float[][] points) {
      int pointCount = points.length;
      List<int[]> faces = new ArrayList<>();
      float[] initialNormal = faceNormal(points[0], points[1], points[2]);
      int fourthPoint = -1;

      for (int candidateIndex = 3;
         candidateIndex < pointCount && fourthPoint < 0;
         candidateIndex++
      ) {
         if (Math.abs(signedPlaneDistance(initialNormal, points[0], points[candidateIndex])) > INITIAL_VOLUME_EPSILON) {
            fourthPoint = candidateIndex;
         }
      }

      if (fourthPoint < 0) {
         return new int[0][];
      }

      int[] tetrahedron = new int[]{0, 1, 2, fourthPoint};
      int[][] tetrahedronFaces = new int[][]{{0, 1, 2}, {0, 1, 3}, {0, 2, 3}, {1, 2, 3}};

      for (int[] initialFaceIndices : tetrahedronFaces) {
         int initialA = tetrahedron[initialFaceIndices[0]];
         int initialB = tetrahedron[initialFaceIndices[1]];
         int initialC = tetrahedron[initialFaceIndices[2]];
         int oppositePoint = tetrahedron[6
            - initialFaceIndices[0]
            - initialFaceIndices[1]
            - initialFaceIndices[2]];
         faces.add(
            signedPlaneDistance(
                     faceNormal(
                        points[initialA],
                        points[initialB],
                        points[initialC]
                     ),
                     points[initialA],
                     points[oppositePoint]
                  )
                  > 0.0
               ? new int[]{initialA, initialC, initialB}
               : new int[]{initialA, initialB, initialC}
         );
      }

      Set<Long> removedFaceEdges = new HashSet<>();
      List<int[]> nextFaces = new ArrayList<>();

      for (int pointIndex = 0; pointIndex < pointCount; pointIndex++) {
         if (pointIndex != 0
            && pointIndex != 1
            && pointIndex != 2
            && pointIndex != fourthPoint) {
            removedFaceEdges.clear();
            nextFaces.clear();

            for (int[] face : faces) {
               if (signedPlaneDistance(
                     faceNormal(
                        points[face[0]],
                        points[face[1]],
                        points[face[2]]
                     ),
                     points[face[0]],
                     points[pointIndex]
                  )
                  <= FACE_VISIBILITY_EPSILON) {
                  nextFaces.add(face);
               } else {
                  for (int edgeIndex = 0; edgeIndex < 3; edgeIndex++) {
                     removedFaceEdges.add(
                        packEdge(face[edgeIndex], face[(edgeIndex + 1) % 3])
                     );
                  }
               }
            }

            if (!removedFaceEdges.isEmpty()) {
               for (long packedEdge : removedFaceEdges) {
                  int from = (int)(packedEdge >> 32);
                  int to = (int)packedEdge;
                  if (!removedFaceEdges.contains(packEdge(to, from))) {
                     nextFaces.add(new int[]{from, to, pointIndex});
                  }
               }

               faces = new ArrayList<>(nextFaces);
            }
         }
      }

      Set<Long> uniqueEdges = new HashSet<>();
      List<int[]> edges = new ArrayList<>();

      for (int[] hullFace : faces) {
         for (int hullEdgeIndex = 0; hullEdgeIndex < 3; hullEdgeIndex++) {
            int edgeStart = Math.min(
               hullFace[hullEdgeIndex], hullFace[(hullEdgeIndex + 1) % 3]
            );
            int edgeEnd = Math.max(
               hullFace[hullEdgeIndex], hullFace[(hullEdgeIndex + 1) % 3]
            );
            if (uniqueEdges.add(packEdge(edgeStart, edgeEnd))) {
               edges.add(new int[]{edgeStart, edgeEnd});
            }
         }
      }

      return edges.toArray(new int[0][]);
   }

   private static float[] faceNormal(float[] a, float[] b, float[] c) {
      float edgeABX = b[0] - a[0];
      float edgeABY = b[1] - a[1];
      float edgeABZ = b[2] - a[2];
      float edgeACX = c[0] - a[0];
      float edgeACY = c[1] - a[1];
      float edgeACZ = c[2] - a[2];
      return new float[]{
         edgeABY * edgeACZ - edgeABZ * edgeACY,
         edgeABZ * edgeACX - edgeABX * edgeACZ,
         edgeABX * edgeACY - edgeABY * edgeACX
      };
   }

   private FibonacciSphereMeshCache() {
   }

   private static double signedPlaneDistance(float[] normal, float[] origin, float[] point) {
      return normal[0] * (point[0] - origin[0])
         + normal[1] * (point[1] - origin[1])
         + normal[2] * (point[2] - origin[2]);
   }

   private static sg.FibonacciSphereMeshCache.Mesh generate(int samples) {
      float[][] points = new float[samples][];
      double goldenAngle = GOLDEN_ANGLE_PI * (GOLDEN_ANGLE_OFFSET - Math.sqrt(GOLDEN_ANGLE_RADICAND));

      for (int index = 0; index < samples; index++) {
         double unitY = 1.0 - UNIT_DIAMETER * (index + SAMPLE_MIDPOINT_OFFSET) / samples;
         double horizontalRadius = Math.sqrt(Math.max(0.0, 1.0 - unitY * unitY));
         double angle = goldenAngle * index;
         points[index] = new float[]{
            (float)(Math.cos(angle) * horizontalRadius * X_RADIUS),
            (float)(unitY * Y_RADIUS),
            (float)(Math.sin(angle) * horizontalRadius * Z_RADIUS)
         };
      }

      return new sg.FibonacciSphereMeshCache.Mesh(points, buildHullEdges(points));
   }

   public record Mesh(float[][] points, int[][] edges) {
   }
}
